import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.Statement;
import java.time.Duration;
import java.util.Properties;
import java.util.UUID;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.clients.admin.Admin;
import org.apache.kafka.clients.admin.AlterConfigOp;
import org.apache.kafka.clients.admin.ConfigEntry;
import org.apache.kafka.common.config.ConfigResource;

/** Small helper for the resilience runs: SQL on the simulated H2 database, Kafka produce and consume. */
public class Sim {
    static final String BOOTSTRAP = "127.0.0.1:19092";

    public static void main(String[] a) throws Exception {
        switch (a[0]) {
            case "sql" -> sql(a[1]);
            case "produce" -> produce(a[1], a[2], Path.of(a[3]));
            case "consume" -> consume(a[1]);
            case "topic-config" -> topicConfig(a[1], a[2], a[3]);
            default -> throw new IllegalArgumentException("unknown command " + a[0]);
        }
    }

    // sql "<statement>": uses DB_URL, DB_USER, DB_PASSWORD from the environment; prints rows or the update count.
    static void sql(String statement) throws Exception {
        try (Connection c = DriverManager.getConnection(System.getenv("DB_URL"),
                System.getenv("DB_USER"), System.getenv("DB_PASSWORD"));
             Statement s = c.createStatement()) {
            if (s.execute(statement)) {
                try (ResultSet r = s.getResultSet()) {
                    ResultSetMetaData m = r.getMetaData();
                    StringBuilder head = new StringBuilder();
                    for (int i = 1; i <= m.getColumnCount(); i++) head.append(m.getColumnLabel(i)).append('\t');
                    System.out.println(head);
                    while (r.next()) {
                        StringBuilder row = new StringBuilder();
                        for (int i = 1; i <= m.getColumnCount(); i++) row.append(r.getString(i)).append('\t');
                        System.out.println(row);
                    }
                }
            } else {
                System.out.println("update count " + s.getUpdateCount());
            }
        }
    }

    // produce <topic> <key> <file with the value>
    static void produce(String topic, String key, Path file) throws Exception {
        Properties p = new Properties();
        p.put("bootstrap.servers", BOOTSTRAP);
        p.put("acks", "all");
        p.put("key.serializer", "org.apache.kafka.common.serialization.StringSerializer");
        p.put("value.serializer", "org.apache.kafka.common.serialization.StringSerializer");
        try (KafkaProducer<String, String> producer = new KafkaProducer<>(p)) {
            var meta = producer.send(new ProducerRecord<>(topic, key, Files.readString(file)))
                    .get(15, java.util.concurrent.TimeUnit.SECONDS);
            System.out.println("sent to " + meta.topic() + "-" + meta.partition() + "@" + meta.offset());
        }
    }

    // consume <topic>: every message from the start, with a new group, until nothing comes for 5 seconds.
    static void consume(String topic) {
        Properties p = new Properties();
        p.put("bootstrap.servers", BOOTSTRAP);
        p.put("group.id", "sim-reader-" + UUID.randomUUID());
        p.put("auto.offset.reset", "earliest");
        p.put("enable.auto.commit", "false");
        p.put("key.deserializer", "org.apache.kafka.common.serialization.StringDeserializer");
        p.put("value.deserializer", "org.apache.kafka.common.serialization.StringDeserializer");
        try (KafkaConsumer<String, String> consumer = new KafkaConsumer<>(p)) {
            consumer.subscribe(java.util.List.of(topic));
            int idle = 0;
            while (idle < 10) {
                ConsumerRecords<String, String> records = consumer.poll(Duration.ofMillis(500));
                if (records.isEmpty()) {
                    idle++;
                    continue;
                }
                idle = 0;
                for (ConsumerRecord<String, String> r : records) {
                    System.out.println(r.topic() + "-" + r.partition() + "@" + r.offset() + " key=" + r.key()
                            + " value=" + r.value());
                }
            }
        }
    }

    // topic-config <topic> <name> <value | delete>: changes one topic setting, nothing else.
    static void topicConfig(String topic, String name, String value) throws Exception {
        Properties p = new Properties();
        p.put("bootstrap.servers", BOOTSTRAP);
        ConfigResource resource = new ConfigResource(ConfigResource.Type.TOPIC, topic);
        AlterConfigOp op = value.equals("delete")
                ? new AlterConfigOp(new ConfigEntry(name, null), AlterConfigOp.OpType.DELETE)
                : new AlterConfigOp(new ConfigEntry(name, value), AlterConfigOp.OpType.SET);
        try (Admin admin = Admin.create(p)) {
            admin.incrementalAlterConfigs(java.util.Map.of(resource, java.util.List.of(op)))
                    .all().get(15, java.util.concurrent.TimeUnit.SECONDS);
            System.out.println("topic " + topic + ": " + name + " " + value);
        }
    }
}
