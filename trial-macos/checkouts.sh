#!/bin/bash
# Web services: two WireMocks, the app, its functional tests, then the resilience test T1 with the right and the faulty app.
. "$(dirname "$0")/lib.sh"; A="$HERE/checkouts"; cd "$A" || exit 1; C=http://127.0.0.1:18081; S=http://127.0.0.1:18082
curl -sSfL -o "$W/wiremock.jar" https://repo1.maven.org/maven2/org/wiremock/wiremock-standalone/3.13.3/wiremock-standalone-3.13.3.jar || exit 1
mkdir -p "$W/card" "$W/parcel"; cp -R "$HERE/sims/card-company/mappings" "$W/card/"; cp -R "$HERE/sims/parcel-company/mappings" "$W/parcel/"
sims(){ java -jar "$W/wiremock.jar" --port 18081 --bind-address 127.0.0.1 --root-dir "$W/card" --disable-banner > "$OUT/card.txt" 2>&1 & java -jar "$W/wiremock.jar" --port 18082 --bind-address 127.0.0.1 --root-dir "$W/parcel" --disable-banner > "$OUT/parcel.txt" 2>&1 & up 18081; up 18082; }
app(){ CARDS_URL=$C CARDS_TIMEOUT=5s SHIPPING_URL=$S HTTP_PORT=18080 SERVER_ADDRESS=127.0.0.1 java -jar "$1" > "$OUT/app-$2.txt" 2>&1 & up 18080; }
./gradlew bootJar --no-daemon -q > "$OUT/build.txt" 2>&1; check "build" "$?" 0; cp build/libs/checkouts-1.0.0.jar "$W/right.jar"
cp src/main/java/com/example/checkouts/Checkout.java "$W/Checkout.java"; cp "$HERE/checkouts-faulty/Checkout.java" src/main/java/com/example/checkouts/; ./gradlew bootJar --no-daemon -q >> "$OUT/build.txt" 2>&1; cp build/libs/checkouts-1.0.0.jar "$W/faulty.jar"; cp "$W/Checkout.java" src/main/java/com/example/checkouts/
sims; app "$W/right.jar" right
for p in 18080 18081 18082; do check "port $p open to this computer only" "$(local_only $p)" "127.0.0.1:$p"; done
(cd features && CHECKOUTS_URL=http://127.0.0.1:18080 ../gradlew test --no-daemon -q > "$OUT/functional.txt" 2>&1); say "ok    functional tests of checkouts: $(results features/build/test-results/test)"; check "no functional test failed" "$(results features/build/test-results/test | awk '{print ($1==$3 && $3>0) ? "right" : "wrong"}')" right
stub(){ curl -sf -o /dev/null -X POST "$1/__admin/mappings" -d "$2"; }
t1(){ for o in "$1"-1 "$1"-2 "$1"-3; do stub $C "{\"request\":{\"method\":\"POST\",\"url\":\"/payments\",\"bodyPatterns\":[{\"matchesJsonPath\":\"\$[?(@.orderId == '$o')]\"}]},\"response\":{\"status\":200,\"headers\":{\"Content-Type\":\"application/json\"},\"jsonBody\":{\"paymentId\":\"PAY-$o\",\"status\":\"PAID\"}}}"; k=201; [ "$o" = "$1-2" ] && k=503; stub $S "{\"request\":{\"method\":\"POST\",\"url\":\"/shipments\",\"bodyPatterns\":[{\"matchesJsonPath\":\"\$[?(@.orderId == '$o')]\"}]},\"response\":{\"status\":$k,\"headers\":{\"Content-Type\":\"application/json\"},\"jsonBody\":{\"shipmentId\":\"SHIP-$o\"}}}"; done
  stub $C "{\"request\":{\"method\":\"POST\",\"urlPathPattern\":\"/payments/PAY-.*/refund\"},\"response\":{\"status\":200,\"headers\":{\"Content-Type\":\"application/json\"},\"jsonBody\":{\"status\":\"REFUNDED\"}}}"
  a=""; for o in "$1"-1 "$1"-2 "$1"-3; do a="$a$(curl -s -o /dev/null -w '%{http_code}' -H 'Content-Type: application/json' -d "{\"orderId\":\"$o\",\"item\":\"cup\",\"cents\":890,\"address\":\"Harbour Street 1\"}" http://127.0.0.1:18080/orders) "; done
  check "T1, $2 app: answers" "$a" "201 503 201 "
  q="{\"method\":\"POST\",\"urlPathPattern\":\"/payments/PAY-$1-.*/refund\"}"; curl -s -X POST $C/__admin/requests/find -d "$q" > "$W/refunds.json"
  check "T1, $2 app: refunded payment" "$(python3 -c 'import json,sys; print(" ".join(r["url"] for r in json.load(open(sys.argv[1]))["requests"]))' "$W/refunds.json")" "/payments/PAY-$1-$3/refund"; }
t1 R right 2; stop 18080; app "$W/faulty.jar" faulty; t1 F faulty 1
stop 18080 18081 18082; say "ok    all three programs stopped by process number"; finish "Web services on $(uname -s)"
