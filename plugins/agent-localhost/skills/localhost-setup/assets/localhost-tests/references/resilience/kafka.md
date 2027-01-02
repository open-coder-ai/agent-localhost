# The app uses Kafka

## It reads

| Situation | How to do it |
|---|---|
| a message comes twice | send the same message again: same key, same id, same partition |
| a message can't be read | send half of a good message, then a good one to the same partition |
| the app dies after the work | once the result is there and the offset is committed, end the app hard: by the number of the process that listens on its port, never one found by name. Wait until its consumer group is inactive (up to a minute), move the group back by one message on that partition (Kafka's consumer-groups tool, class `org.apache.kafka.tools.consumer.group.ConsumerGroupCommand` in `kafka-tools`: `--group <group> --topic <topic>:<partition> --reset-offsets --shift-by -1 --execute`), and start the app again |
| the work for a message fails for a while | make every write of this work fail at once: a small program of your own renames the table (a web service: 503). **Don't close the database or lock the table instead:** then every try waits, and an app that gives up after a few quick tries passes. Send a good message **while it fails.** It has hit only if the app's log shows the error at once. Undo it after 30 seconds (the program names the table back after two minutes at the latest), and send one more good message. If the code tries again only after some errors, and this is none of them: `can't tell` |
| Kafka is away | stop Kafka for 30 seconds, start it with its old data, then send a message: it must be handled without a restart of the app |
| a field is missing, or the message is empty | for each field that the app reads, one message without it; one with zero bytes; one without a value (`null`); then a good one, all to the same partition |
| the app dies during the work | only if its data outlives it. A web service that the work needs answers late, **but within its limit** (or lock a row that it changes); as soon as its log shows the request, or the app waits for the row (watch and end in one script), end the app hard, as above: past the limit, it may only be pausing between two tries. Undo, restart, and wait until its group is active again (up to a minute) |
| the work takes too long, and the message comes again | start the app with a `max.poll.interval.ms` of ten seconds, and slow the work down so that the messages that it takes at once need clearly more than that together. Hit: the log shows that the app left the group or got the message again |
| another copy joins or leaves | only with two partitions or more: slow the work down to a second, send 50 messages, start a second copy on another port, and end it hard after ten seconds; then one more message for each thing that it handled. Hit: it handled some |
| another order, or hours late | the later event of one thing before the earlier one; then one with an old time in it |
| deleted before it was read | stop the app, send a message, delete it (class `org.apache.kafka.tools.DeleteRecordsCommand`), send another one, start the app. The deleted one is gone for any app and doesn't count as lost; the second must be handled |
| the dead letter topic refuses too | set `max.message.bytes=1` for it, send a message that can't be read, then a good one; take it back after 30 seconds. Hit: the log shows the refusal |

## It sends

| Situation | How to do it |
|---|---|
| the topic refuses | set `max.message.bytes=1` for the topic, run the case, take it back after five seconds. Not for an app that sends in transactions: `not tested` |
| too few copies | only for an app that sends with `acks=all`. Start a second broker beside the first (role `broker` only), give the topic two copies and `min.insync.replicas=2`, and stop the second broker for 30 seconds: with one broker alone the setting does nothing. Hit: a log says `NotEnoughReplicas` or that the message wasn't taken in time |
| the topic doesn't exist | start the broker with `auto.create.topics.enable=false`; delete the topic, run the case, create it again after 30 seconds with the same partitions |
| Kafka is away | only for a case that doesn't start with a message. After the undisturbed run, stop Kafka for at least 30 seconds and until the caller has an answer; if that was a success, end the app hard before Kafka is back. Start Kafka with its old data, without formatting. **Start the app only if you ended it; else leave it running:** it may still send something. Look at the topic after the wait of step 5 in `references/resilience/disturb.md` |
