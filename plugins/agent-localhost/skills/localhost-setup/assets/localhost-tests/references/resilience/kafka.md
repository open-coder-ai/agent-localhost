# The app uses Kafka

## It reads

| Situation | How to do it |
|---|---|
| a message comes twice | send the same message again: same key, same id, same partition |
| a message can't be read | send half of a good message, then a good one to the same partition |
| the app dies after the work | once the result is there and the offset is committed, end the app hard: by the number of the process that listens on its port, never one found by name. Wait until its consumer group is inactive (up to a minute), move the group back by one message on that partition (Kafka's consumer-groups tool, class `org.apache.kafka.tools.consumer.group.ConsumerGroupCommand` in `kafka-tools`: `--group <group> --topic <topic>:<partition> --reset-offsets --shift-by -1 --execute`), and start the app again |
| the work for a message fails for a while | make every write of this work fail at once: a small program of your own renames the table (a web service: 503). **Don't close the database or lock the table instead:** then every try waits, and an app that gives up after a few quick tries passes. Send a good message **while it fails.** It has hit only if the app's log shows the error at once. Undo it after 30 seconds (the program names the table back after two minutes at the latest), and send one more good message. If the code tries again only after some errors, and this is none of them: `can't tell` |

## It sends

| Situation | How to do it |
|---|---|
| the topic refuses | set `max.message.bytes=1` for the topic, run the case, take it back after five seconds. Not for an app that sends in transactions: `not tested` |
| Kafka is away | only for a case that doesn't start with a message. After the undisturbed run, stop Kafka for at least 30 seconds and until the caller has an answer; if that was a success, end the app hard before Kafka is back. Start Kafka with its old data, without formatting. **Start the app only if you ended it; else leave it running:** it may still send something. Look at the topic after the wait of step 5 in `references/resilience/disturb.md` |
