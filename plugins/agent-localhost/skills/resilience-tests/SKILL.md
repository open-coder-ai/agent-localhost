---
name: resilience-tests
description: Test how an app copes when a web service, an SQL database or Kafka fails, is slow or answers something else, or when the same request comes twice, against the simulations of agent-localhost. Use when a developer asks for resilience tests, chaos tests or a fire drill.
---

# Resilience tests

Read the project's `.agents/localhost/instructions.md` first; all its rules apply here too. If it is missing, say that agent-localhost must be set up first, and stop. Disturb simulations and the app under test, never anything else.

## 1. Before you start

1. Run the functional tests as `instructions.md` says. If one fails, stop and report that.
2. Find in the code how the app uses each web service, SQL database and Kafka topic in `environment.yaml` (calls it, reads from it, sends to it), and the cases that change something, save in two tables or need two systems. Propose the three situations of part 4 that would do the most harm: something lost, done twice or let through without a check, then a false success, then a long wait. Name the others that fit; the developer may choose more.
3. For each, propose in one sentence that can be checked what the app should do then, and how soon the caller must have an answer. Not "asks again if it can": either it must ask again, or an error is enough. Only tests and the project's instructions for agents say what it should do; what only the code shows is a proposal. Say too what you will count for each id, such as payments and shipments.
4. Make up new ids for every run of a case, or the app rightly refuses it as done, and give the simulations their answers. Only "the same request comes twice" sends one id twice.
5. Write all this to `.agents/localhost/resilience.yaml`, show it as a table, ask, and end your turn. **Disturb nothing while an entry there says `confirmed: no`.** The answers mean the same as in `instructions.md`; decided entries keep their mark.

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

1. Start fresh: the same data as before every test run, and the app started again.
2. **Count first, undisturbed** (once for each case): run the case and note the answers to the caller, records, messages and calls that change something, also those that no case asked for.
3. Disturb only the call or message that the case itself triggers. If that would also hit a test's logins or preparation, prepare and send the request or message yourself.
4. Run the case with new ids. **Check that the disturbance hit:** a log or the topic shows the call or message refused, delayed, cut or repeated. Otherwise the result is `not tested`.
5. Undo the disturbance. Then wait longer than the app's longest pause between two attempts (from its settings or code), but no more than two minutes; ten seconds if it never tries again.
6. Count again, and answer the questions of part 3. Look into each error answer that the caller got: does it show internals, such as an address, SQL, a login or lines of the program? Note from the simulation's log how often the app tried and how long it waited in between. That is only a remark, unless `expected` names a limit or the app still tries after the wait of step 5.
7. Run the case once more with new ids, undisturbed and without restarting the app.
8. Save the logs of this situation and what you counted to a folder of its own in `last-run/`.

After about five minutes on a situation, write `can't tell` and why, and go on. The disturbed simulation may answer by the order of the calls; all others answer as always.

**Send the output of every program that you start to a file, also in your own scripts,** or your command hangs until its time limit.

Undo every disturbance before you end your turn, also if you stop early. At the very end, run the functional tests once more, but keep the folders of the situations in `last-run/`.

## 3. Has the app survived?

- **Is nothing lost?** Every request or message has its result, or is kept where it survives a restart (a dead letter topic, not memory or a log line), or the caller was told that it failed.
- **Was nothing done twice?** Compare with the undisturbed run, by id. Repeated calls with the same id count as one if the real system ignores repeated ids; if nobody knows that, say so.
- **Do two systems, or two tables, still fit together?** If only the first has done its part, it is undone, or the rest is kept where it survives a restart and is finished later. An error to the caller alone is not enough, unless `expected` says so.
- **Was nothing let through?** If a system that checks something is away or gives no clear answer, the app refuses or waits, unless `expected` says otherwise.
- **Was the caller told the truth, in time?** No success for something that failed, and an answer within the expected time. "Failed" or "unknown" for something that was done is right only if a second attempt can't do it twice. No time limit at all is a no, even if the answer came in the end.
- **Did the app recover by itself?** The undisturbed case of step 7 passes.

`survived`: yes to all that apply. `not survived`: a no that you can show with counts or log lines. Repeat only such a situation, alone and from a fresh start; if it doesn't happen again, write `can't tell`, with both counts. All yes, but not what `expected` says: `survived, but not as expected`, and what it did. A failed test alone proves nothing: while a system is down, an error can be right.

## 4. Situations

| System | Situation | How to do it | The usual mistake |
|---|---|---|---|
| Web service | fails once | the call answers 503, the next one normally (WireMock: scenario states) | gives up at once, or ignores the status |
| Web service | says "come back later" | the call answers 429 with `Retry-After: 5`; take that back five seconds after the first call | asks again at once, or without end |
| Web service | the answer has changed | a field that the app reads is missing, or the status is another one than agreed | reports success, or crashes |
| Web service | the token no longer works | after the undisturbed run, without restarting the app, refuse the token that it has (401) and accept any new one; keep it so for step 7, or a broken app passes | keeps the old token until it runs out |
| Web service | is slow | the answer takes longer than the app's time limit; if you find none, 30 seconds | has no time limit; repeats the call and does it twice |
| Web service | does the work, but the answer is lost | the connection closes without an answer (WireMock: fault `EMPTY_RESPONSE`; the request is in its log) | repeats without the same id, or reports a failure |
| Web service | is down for a while | stop the simulation before the case; start it again ten seconds after the app's first attempt | gives up, or doesn't connect again; goes on without it, although it checks rights, fraud or credit |
| Two systems in one case | the second fails after the first said yes | the first answers as always, the second answers 503 to every call of this case (a database: break its connection as below) | the first stays done, and nobody undoes or finishes it |
| SQL database | the connection breaks while saving | for a case that writes two rows or more: lock the one that it writes last; when the app waits for it, end the app's session, then unlock | half of it is saved |
| SQL database | somebody else has the row | lock it for longer than the app's time limit; if you find none, 30 seconds | waits as long as the lock lasts |
| SQL database | is away | let nobody in until the caller has an answer, at most 40 seconds; without a caller, 40 seconds | says that it is saved; never connects again |
| The app's caller | the same request comes twice | only for a case that changes something and carries an id: delay a web service by three seconds, less than the app's time limit; send the same request again after one second | does the work twice |
| Kafka, the app reads | a message comes twice | send the same message again: same key, same id, same partition | doesn't check whether it has handled the id |
| Kafka, the app reads | a message can't be read | send half of a good message, then a good one to the same partition | stops there for ever, or drops it without a trace |
| Kafka, the app reads | the app dies after the work | once the result is there and the offset is committed, end the app hard: by the number of the process that listens on its port, never one found by name. Wait until its consumer group is inactive (up to a minute), move the group back by one message on that partition (Kafka's consumer-groups tool, class `org.apache.kafka.tools.consumer.group.ConsumerGroupCommand` in `kafka-tools`: `--group <group> --topic <topic>:<partition> --reset-offsets --shift-by -1 --execute`), and start the app again | remembers handled ids only in memory |
| Kafka, the app sends | the topic refuses | set `max.message.bytes=1` for the topic, run the case, take it back after five seconds. Not for an app that sends in transactions: `not tested` | doesn't look at the result of sending |

**Disturb a database,** only the simulated one, with a small program of your own, logged in as its administrator (H2: as the app). It undoes everything after two minutes at most. Don't stop the database: H2 would lose its data.

- **Lock:** `UPDATE <table> SET x = x WHERE …`, rolled back at the end. For a new row, insert one with the same unique value, or `LOCK TABLE <table> IN EXCLUSIVE MODE` (PostgreSQL). Not `SELECT … FOR UPDATE`: it can stop the app too early.
- **PostgreSQL:** waiting session: `pg_stat_activity`, `wait_event_type = 'Lock'`; end it: `pg_terminate_backend(pid)`. Let nobody in: from the database `template1`, `ALTER DATABASE <name> ALLOW_CONNECTIONS false`, then end its sessions; `true` undoes it.
- **H2:** add `;LOCK_TIMEOUT=60000` to the app's address, or H2 gives up after two seconds and a faulty app passes. Waiting session: `INFORMATION_SCHEMA.SESSIONS` (`SESSION_ID`, `EXECUTING_STATEMENT`); end it: `CALL ABORT_SESSION(<id>)`. Let nobody in: `SET EXCLUSIVE 2`, later `SET EXCLUSIVE 0`, same connection.
- Other databases: `not tested`.

## 5. Report

`report.html` holds all that part 4 of `instructions.md` asks for, in this order, in short sentences that a developer understands without this page. No table has more than four columns. Name only systems that the app uses, and their stand-ins.

1. **Heading:** "The app survived 1 of 3 situations", then app, date, stand-ins, functional tests before and after. If none ran, say why.
2. **Result,** one row for each chosen situation, its repeats included: what you disturbed; what the app did (and what was expected, if different, or why it is unclear); `survived` in green, `not survived` in red, any other result in amber.
3. **What to repair, the worst first,** a box for each cause: every `not survived`, every error answer that showed internals and every other suspected fault. What happened (ids, counts, seconds), where in the code (or `not found`), the repair in words, links to the logs that prove it. If there is nothing, say so.
4. **Not tested:** situations that fit but weren't chosen or can't be caused here; the real systems (they can lock and fail differently), their addresses, logins, certificates and network; many requests at once.
5. **Details,** everything else, in closed `<details>`: for each situation how you disturbed it, the log line that shows that it hit, the counts undisturbed and disturbed; all test runs; stand-ins and test data; how you checked that nothing left this computer; warnings and errors in the logs; your own slips; all files.

What the developer must act on is never only in `<details>`. Change nothing in the app.
