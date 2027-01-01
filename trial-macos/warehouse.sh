#!/bin/bash
# Kafka and a database: one Kafka broker, H2 in Oracle mode, the app, its functional tests, then two resilience tests.
. "$(dirname "$0")/lib.sh"; A="$HERE/warehouse"; cd "$A" || exit 1; B=127.0.0.1:19092; U=http://127.0.0.1:18080
export DB_URL='jdbc:h2:tcp://127.0.0.1:19196/mem:warehouse;MODE=Oracle;DB_CLOSE_DELAY=-1' DB_USER=trial_app DB_PASSWORD=made-up-1 DB_DRIVER=org.h2.Driver KAFKA_BOOTSTRAP_SERVERS=$B
mkdir -p "$W/deps"; cat > "$W/deps/build.gradle" <<'G'
configurations { broker }
repositories { mavenCentral() }
dependencies { broker 'org.apache.kafka:kafka_2.13:4.2.0'; broker 'org.apache.kafka:kafka-tools:4.2.0'; broker 'com.h2database:h2:2.4.240' }
tasks.register('copyLibs', Copy) { from configurations.broker; into layout.projectDirectory.dir('lib') }
G
echo "rootProject.name='deps'" > "$W/deps/settings.gradle"
(./gradlew -p "$W/deps" copyLibs --no-daemon -q > "$OUT/deps.txt" 2>&1) & d=$!; ./gradlew bootJar --no-daemon -q > "$OUT/build.txt" 2>&1; check "build" "$?" 0; wait $d; check "libraries" "$?" 0
CP="$W/deps/lib/*"; H2="$(ls "$W"/deps/lib/h2-*.jar)"; sed "s#@DATA@#$W/kafka#" "$HERE/sims/kafka-server.properties" > "$W/kafka.properties"
sim(){ java -cp "$CP" "$HERE/sims/Sim.java" "$@" 2>> "$OUT/sim-errors.txt"; }
broker(){ java -Xmx512m -cp "$CP" kafka.Kafka "$W/kafka.properties" >> "$OUT/kafka.txt" 2>&1 & up 19092; }
java -cp "$CP" kafka.tools.StorageTool format -t "$(java -cp "$CP" kafka.tools.StorageTool random-uuid 2>/dev/null | tail -1)" -c "$W/kafka.properties" --standalone > "$OUT/format.txt" 2>&1; check "Kafka's storage" "$?" 0
broker; java -Dh2.bindAddress=127.0.0.1 -cp "$H2" org.h2.tools.Server -tcp -tcpPort 19196 -ifNotExists > "$OUT/h2.txt" 2>&1 & up 19196
for t in warehouse.movements:6 warehouse.stocktakes:6 warehouse.low-stock:1 warehouse.adjustments:1 warehouse.movements.dlt:1; do java -cp "$CP" org.apache.kafka.tools.TopicCommand --bootstrap-server $B --create --topic "${t%:*}" --partitions "${t#*:}" --replication-factor 1 >> "$OUT/topics.txt" 2>&1 & done; wait_topics(){ for _ in $(seq 40); do [ "$(grep -c '^Created topic' "$OUT/topics.txt")" = 5 ] && return; sleep 1; done; }; wait_topics; check "topics" "$(grep -c '^Created topic' "$OUT/topics.txt")" 5
HTTP_PORT=18080 SERVER_ADDRESS=127.0.0.1 java -cp "build/libs/warehouse-1.6.0.jar:$H2" org.springframework.boot.loader.launch.JarLauncher > "$OUT/app.txt" 2>&1 & up 18080
for p in 18080 19092 19093 19196; do check "port $p open to this computer only" "$(local_only $p)" "127.0.0.1:$p"; done
v=""; for i in QA-BOLT-M8:25 QA-NUT-M8:40 QA-WASHER-8:200 QA-HINGE-40:15 QA-SCREW-440:30 QA-BRACKET-L:5 QA-GASKET-12:10 QA-ANCHOR-10:60; do v="$v${v:+, }('${i%:*}', 0, ${i#*:}, CURRENT_TIMESTAMP)"; done
check "test data" "$(sim sql "INSERT INTO stock_balance (sku, quantity, reorder_level, updated_at) VALUES $v")" "update count 8"
echo "allprojects { plugins.withId('java') { dependencies.add('testRuntimeOnly', files('$H2')) } }" > "$W/h2.gradle"
WAREHOUSE_URL=$U ./gradlew -I "$W/h2.gradle" -p features test --no-daemon -q > "$OUT/functional.txt" 2>&1; r="$(results features/build/test-results/test)"; say "ok    functional tests of warehouse: $r"; check "no functional test failed" "$(echo "$r" | awk '{print ($1==$3 && $3>0) ? "right" : "wrong"}')" right
move(){ printf '{"movementId":"%s","sku":"%s","quantity":5,"deviceId":"scan-90"}' "$1" "$2" > "$W/$1.json"; sim produce warehouse.movements "$2" "$W/$1.json" > /dev/null; }
have(){ curl -sf "$U/stock/$1" > "$W/have.json" && python3 -c 'import json,sys; print(json.load(open(sys.argv[1])).get("quantity","none"))' "$W/have.json" || echo none; }
sim sql "ALTER TABLE processed_movement RENAME TO processed_movement_off" > /dev/null; move M-1 QA-GEAR-1; sleep 5; sim sql "ALTER TABLE processed_movement_off RENAME TO processed_movement" > /dev/null; move M-2 QA-GEAR-2; for _ in $(seq 20); do [ "$(have QA-GEAR-2)" = 5 ] && break; sleep 1; done
check "work fails for a while: the message after it is booked" "$(have QA-GEAR-2)" 5; check "work fails for a while: the message in it is lost (this app's fault)" "$(have QA-GEAR-1)" none
stop 19092; a="$(curl -s -o /dev/null -w '%{http_code} %{time_total}' -H 'Content-Type: application/json' -d '{"writeOffId":"W-1","quantity":2,"reason":"damaged"}' $U/stock/QA-LAMP-1/write-offs)"; say "ok    Kafka is away: the app answers after ${a#* } s"; check "Kafka is away: answer" "${a%% *}" 500
broker; for _ in $(seq 30); do e="$(sim consume warehouse.adjustments | grep -c W-1)"; [ "$e" -gt 0 ] && break; sleep 2; done; check "Kafka is back: an event without a write-off (this app's fault)" "$([ "$e" -gt 0 ] && echo yes)" yes
stop 18080 19196 19092; say "ok    all programs stopped by process number"; finish "Kafka and database on $(uname -s)"
