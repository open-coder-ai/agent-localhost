# Resilience tests

Follow this page when the developer asks for resilience tests; chaos tests and a fire drill mean the same. They show how the app copes when a web service or Kafka misbehaves, or when somebody sends the same request twice. All rules of `instructions.md` apply here too; this page only adds to them. Disturb simulations and the app under test, never anything else.

## 1. Before you start

1. Run the functional tests as `instructions.md` says. If one fails, stop and report that: resilience tests on an app that fails anyway show nothing.
2. Find out from the code how the app uses each web service and Kafka topic in `environment.yaml`: it calls it, reads from it or sends to it. Find the cases that change something, and those that need two systems. List the situations of part 4 that fit, and propose at most five, the worst first: something lost, done twice or let through without a check, then a false success, then a long wait. Name the others.
3. For each, propose in one sentence that can be checked what the app should do then, and how soon the caller must have an answer. Not "asks again if it can": either it must ask again, or an error to the caller is enough. Only tests and the project's instructions for agents say what it should do; what you see only in the code is what it does, so it is a proposal. Say too what you will count, for each id: such as payments, refunds and shipments.
4. A case needs new ids each time that it runs, or the app rightly refuses it as done already. Make them up, and give the simulations what they must answer for them. Only "the same request comes twice" sends one id twice.
5. Write all this to `.agents/localhost/resilience.yaml`, show it as a table, ask, and end your turn. **Disturb nothing while an entry there says `confirmed: no`.** The answers mean the same as in `instructions.md`: confirmed, accepted, skip. Decided entries keep their mark in later runs.

```yaml
resilience:
  - situation: web service fails once
    system: customs
    case: "Staff with the right role release a parcel"
    expected: "the app asks again; the caller gets 200 within 10 seconds"
    count: "calls to customs and clearances for this parcel"
    source: proposal   # or the test or file that says so
    ids: QA-P-901 to QA-P-904, cleared like QA-P-100
    confirmed: no
```

## 2. One situation at a time

1. Start fresh: the same data as before every test run, and the app started again. A simulation can keep running if its data is still right.
2. **Count first, undisturbed** (once for each case is enough): run the case and note what it leaves behind: answers to the caller, records, messages, calls that change something, also payments, records or messages that no case asked for. This is what you compare with.
3. Disturb only the call or message that the case itself triggers, not its logins or preparation. A test that runs as one command can't be stopped halfway: if the disturbance would hit its preparation too, prepare and send the request or message yourself.
4. Run the case with new ids. **Check that the disturbance hit:** the simulation's log, the app's log or the topic shows a call or message that was refused, delayed, cut or repeated. If nothing shows it, the result is `not tested`.
5. Undo the disturbance. Then wait longer than the app's longest pause between two attempts (from its settings or code), but no more than two minutes. If code and settings show that it never tries again, ten seconds are enough.
6. Count again, and answer the questions of part 3. Write down too how often the app tried and how long it waited in between, from the simulation's log. That is only a remark, unless `expected` names a limit or the app still tries after the wait of step 5.
7. Run the case once more with new ids, undisturbed and without restarting the app.
8. Save the logs of this situation and what you counted (answers, rows, the topic's messages) to a folder of its own in `last-run/`: a count that nobody can look up proves nothing.

Spend no more than about five minutes on a situation. After that, write `can't tell` and why, and go on. In these tests, the disturbed simulation may answer by the order of the calls ("the first one fails, the next one works"); all others answer as always.

**Send the output of every program that you start to a file, also in a script of your own.** A program that holds on to your command's output keeps the command waiting until its time limit; that has cost ten minutes.

Undo every disturbance before you end your turn, also if you stop early. At the very end, run the functional tests once more.

## 3. Has the app survived?

- **Is nothing lost?** Every request or message has its result, or it is kept where it survives a restart (such as a dead letter topic; memory or a log line doesn't count), or the caller was told that it failed.
- **Was nothing done twice?** Compare with the undisturbed run, by id. Repeated calls with the same id count as one if the real system ignores repeated ids; if nobody knows that, say so.
- **Do two systems still fit together?** If the first has done its part and the second hasn't, the first is undone, or the rest is kept where it survives a restart and is finished later. An error to the caller alone is not enough, unless `expected` says so.
- **Was the caller told the truth, in time?** No success for something that failed, and an answer within the expected time. "Failed" or "unknown" for something that was done is right only if a second attempt can't do it twice. No time limit at all is a no, even if the answer came in the end.
- **Was nothing let through?** If a system that checks something is away or gives no clear answer, the app refuses or waits, unless `expected` says otherwise.
- **Did the app recover by itself?** The undisturbed case of step 7 passes.

`survived`: yes to all that apply. `not survived`: a no that you can show with counts or log lines. Repeat this situation alone from a fresh start before you write it; if it doesn't happen again, write `can't tell`, with both counts. If all are yes but `expected` says something else than what the app did, write `survived, but not as expected`, and what it did. Read every error answer that the caller got: it must not show internal addresses, SQL, logins or lines of the program. If it does, write that as a remark. A failed test alone proves nothing: while a system is down, an error to the caller can be exactly right.

## 4. Situations

| System | Situation | How to do it | The usual mistake |
|---|---|---|---|
| Web service | fails once | the call answers 503, the next one normally (WireMock: scenario states) | gives up at once, or ignores the status |
| Web service | says "come back later" | the call answers 429 with `Retry-After: 5`; take that back five seconds after the first call | asks again at once, or without end |
| Web service | the answer has changed | a field that the app reads is missing, or the status is another one than agreed | reports success, or crashes |
| Web service | the token no longer works | after the undisturbed run and without restarting the app, refuse the token that it has (401) from now on, and accept any new one | keeps the old token until it runs out |
| Web service | is slow | the answer takes longer than the app's time limit; if you find none, 30 seconds | has no time limit; repeats the call and does it twice |
| Web service | does the work, but the answer is lost | the connection closes without an answer (WireMock: fault `EMPTY_RESPONSE`; the request is in its log) | repeats without the same id, or reports a failure |
| Web service | is down for a while | stop the simulation before the case and start it again ten seconds after the app's first attempt | gives up, or doesn't connect again; goes on without it, although it checks rights, fraud or credit |
| Two systems in one case | the second fails after the first said yes | the first answers as always, the second answers 503 to every call of this case | the first stays done, and nobody undoes or finishes it |
| The app's caller | the same request comes twice | only for a case that changes something and carries an id: delay a web service by three seconds, less than the app's time limit; send the request, and the same one again after one second | does the work twice |
| Kafka, the app reads | a message comes twice | send the same message again: same key, same id, same partition | doesn't check whether it has handled the id |
| Kafka, the app reads | a message can't be read | send half of a good message, then a good one to the same partition | stops there for ever, or drops it without a trace |
| Kafka, the app reads | the app dies after the work | once the result is there and the offset is committed, end the app hard: by the number of the process that listens on its port, never one found by name. Wait until its consumer group is inactive (up to a minute), move the group back by one message on that partition (Kafka's consumer-groups tool, class `org.apache.kafka.tools.consumer.group.ConsumerGroupCommand` in `kafka-tools`: `--group <group> --topic <topic>:<partition> --reset-offsets --shift-by -1 --execute`), and start the app again | remembers handled ids only in memory |
| Kafka, the app sends | the topic refuses | set `max.message.bytes=1` for the topic, run the case, take it back after five seconds. Not for an app that sends in transactions: `not tested` | doesn't look at the result of sending |

## 5. Report

As in `instructions.md`, plus one table: situation, system, how you disturbed it, the log line that shows that it hit, the counts undisturbed and disturbed, what was expected, what happened, and the result. For each `not survived`: what was lost, doubled or wrongly reported, the log lines and the place in the code. For each system, list the situations that you tested, that fit but weren't tested, and that can't be caused here. Say that databases and many requests at once are not part of these tests yet. Propose repairs in words; change nothing in the app.
