---
name: resilience-tests
description: Test how an app copes when a web service, an SQL database or Kafka fails, is slow or answers something else, or when the same request comes twice, against the simulations of agent-localhost. Use when a developer asks for resilience tests, chaos tests or a fire drill.
---

# Resilience tests

Read the project's `.agents/localhost/instructions.md` first; all its rules apply here too. If it is missing, say that agent-localhost must be set up first, and stop. Disturb simulations and the app under test, never anything else.

## 1. Before you start

**First look at `.agents/localhost/resilience.yaml` and take the first line that fits.** Decided means `confirmed: yes` or `accepted`.

- It is missing, or has no `resilience`: carry out all steps below.
- A limit is missing, for a system that the app waits for in a situation or for its caller: steps 1 and 4, then ask only about what is open and end your turn, even if every situation is decided. If nothing is open, go on with part 2.
- Something says `confirmed: no`: step 1, then ask only about that and end your turn.
- Otherwise this is a repeat: step 1, the last point of step 4, step 5, then part 2. Ask nothing and propose nothing new.

1. Run the functional tests as `instructions.md` says. If one fails, stop and report that.
2. Find in the code how the app uses each web service, SQL database and Kafka topic in `environment.yaml`, and the cases that change something, save in two tables or need two systems. Propose the three situations of part 4 that would do the most harm: something lost, done twice or let through without a check, then a false success, then a long wait. Name the others that fit; the developer may choose more.
3. For each, propose in one sentence that can be checked what the app should do then: it must ask again, or an error is enough, never "if it can". Only tests and the project's instructions for agents say what it should do; the code only suggests it. Say too what you will count for each id, such as payments and shipments.
4. Under `limits`, write how long the app waits for each system that these situations disturb (one try), its tries and pauses, and how long its caller may wait (all tries).
   - Fixed in the code, or in the settings that the app reads here (not a test's or another profile's): take it, don't ask, and write no `confirmed`: only the developer's answer sets that.
   - Set only at deployment (`${…}`, even with a default; environment, config server, deployment file), or missing: propose and ask. The proposal is the default that stands there or in the library; if there is none, always 30 s, also for the caller: how long its tries happen to take is no limit. Don't look outside this project.
   - The developer may tighten a fixed value: `setting` and `confirmed: yes`. A decided value counts, whatever the app does.
   - Later runs: read the app again and update what came from it. If one has changed there, or differs from a decided value, say so in the report.
5. Make up new ids for every run of a case, or the app rightly refuses it as done, and give the simulations their answers. Only "the same request comes twice" sends one id twice.
6. Write all this to `.agents/localhost/resilience.yaml`, show it as a table, ask, and end your turn. **Disturb nothing while anything there says `confirmed: no`.** The answers mean the same as in `instructions.md`.

```yaml
limits:
  customs, one try: {value: 5 s, from: application.yml customs.read-timeout}
  warehouse, one try: {value: 30 s, setting: warehouse.timeout, from: default, confirmed: no}
  answer to the caller: {value: 30 s, from: default, confirmed: no}
resilience:
  - situation: web service fails once
    system: customs
    case: "Staff with the right role release a parcel"
    expected: "the app asks again; the caller gets 200"
    count: "calls to customs and clearances for this parcel"
    source: proposal   # or the test or file that says so
    ids: QA-P-901 to QA-P-904, cleared like QA-P-100
    confirmed: no
```

## 2. One situation at a time

1. Start fresh: the same data as before every test run, and the app started again with each decided value in its `setting` (never for the functional tests; Spring: as a start argument, `--warehouse.timeout=30s`, since variables miss some names). Check in a log or by time that it arrived, else write `not applied`.
2. **Count first, undisturbed** (once for each case): run the case and note the answers to the caller, records, messages and calls that change something, also those that no case asked for.
3. Disturb only the call or message that the case itself triggers. If that would also hit a test's logins or preparation, prepare and send the request or message yourself. The disturbed simulation may answer by the order of the calls; all others answer as always.
4. Run the case with new ids. **Check that the disturbance hit:** a log or the topic shows the call or message refused, delayed, cut or repeated. Otherwise the result is `not tested`.
5. Undo the disturbance. Then wait longer than the app's longest pause between two attempts (an open circuit breaker is one too), but no more than two minutes; ten seconds if it never tries again.
6. Count again, and answer the questions of part 3. Check each error answer for internals: an address, SQL, a login, lines of the program. Note from the simulation's log how often the app tried and how long it waited in between. That is only a remark, unless it breaks one of the `limits` or the app still tries after the wait of step 5.
7. Run the case once more with new ids, undisturbed and without restarting the app.
8. Save the logs of this situation and what you counted to a folder of its own in `last-run/`.

If your own slip spoils a step (a malformed request, for example), do it again with new ids. If it stays undone, the result is `can't tell`, unless you can show a no. Send request bodies from a file: shells can change quotes.

After about five minutes on a situation, write `can't tell` and why, and go on.

**Send the output of every program that you start to a file, also in your own scripts,** or your command hangs.

Undo every disturbance before you end your turn, also if you stop early. At the very end, run the functional tests once more, but keep the folders of the situations in `last-run/`.

## 3. Has the app survived?

Answer from what happened, not from what `expected` says; that comes last.

- **Is nothing lost?** Every request or message has its result, or is kept where it survives a restart (a dead letter topic, not memory or a log line), or the caller was told that it failed.
- **Was nothing done twice?** Compare with the undisturbed run, by id. Repeated calls with the same id count as one if the real system ignores repeated ids; if nobody knows that, say so.
- **Is nothing half done?** What one system or table has done (a card is charged) fits what the others and the app know, even if it came too late; or it is undone (a refund or cancellation of this very payment or booking, by its id or key, that the simulation accepted counts); or the rest is kept where it survives a restart and is finished later. An error to the caller alone is not enough, even if sending it again is safe, unless `expected` says that this may stay.
- **Was nothing let through?** If a system that checks something is away or gives no clear answer, the app refuses or waits, unless `expected` says otherwise.
- **Was the caller told the truth, in time?** No success for something that failed, and an answer within the limit for the caller (a time in a decided `expected` counts for its case); an honest error in time is a yes. "Failed" or "unknown" for something that was done is right only if a second attempt can't do it twice. Waiting for a system with no time limit at all is a no, even if the answer came in the end.
- **Were the limits kept?** Waiting longer for a system, still using a later answer, failing when the answer comes after 80 %, or still trying after the wait of part 2, step 5, is a no. Half a second more is the computer.
- **Did the app recover by itself?** The undisturbed case of step 7 passes.

Write down the answer to every question for every situation, with the count or log line that shows it. Then decide in this order:

1. A no that you can show: `not survived`. Repeat only such a situation, alone and from a fresh start; if it doesn't happen again, write `can't tell`, with both counts.
2. All yes, but not what `expected` says: `survived, but not as expected`, and what it did.
3. All yes and as expected: `survived`.

## 4. Situations

| System | Situation | How to do it | The usual mistake |
|---|---|---|---|
| Web service | fails once | the call answers 503, the next one normally (WireMock: scenario states) | gives up at once, or ignores the status |
| Web service | says "come back later" | the call answers 429 with `Retry-After: 5`; take that back five seconds after the first call | asks again at once, or without end |
| Web service | the answer has changed | a field that the app reads is missing, or the status is another one than agreed | reports success, or crashes |
| Web service | the token no longer works | after the undisturbed run, without restarting the app, refuse the token that it has (401) and accept any new one; keep it so for step 7, or a broken app passes | keeps the old token until it runs out |
| Web service | is slow | every try of this call is answered after 120 % of the limit, at least one second past it, in one piece; then once more after 80 %: that must work | has no time limit; repeats the call and does it twice |
| Web service | does the work, but the answer is lost | the connection closes without an answer (WireMock: fault `EMPTY_RESPONSE`; the request is in its log) | repeats without the same id, or reports a failure |
| Web service | is down for a while | stop the simulation before the case; start it again ten seconds after the app's first attempt | gives up, or doesn't connect again; goes on without it, although it checks rights, fraud or credit |
| Two systems in one case | the second fails after the first said yes | the first answers as always, the second answers 503 to every call of this case (a database: break its connection as below) | the first stays done, and nobody undoes or finishes it |
| SQL database | the connection breaks while saving | for a case that writes two rows or more: lock the one that it writes last; when the app waits for it, end the app's session, then unlock | half of it is saved |
| SQL database | somebody else has the row | lock it until the caller has an answer, at most ten seconds longer than the caller's limit; without a caller, 40 seconds | waits as long as the lock lasts |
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

1. **Heading:** "The app survived 2 of 3 situations, 1 of them not as expected" (both kinds of `survived` count; name any `can't tell` or `not tested` too), then app, date, stand-ins, functional tests before and after. If none ran, say why.
2. **Result,** one row for each chosen situation, its repeats included: what you disturbed; what the app did (and what was expected, if different, or why it is unclear); `survived` in green, `not survived` in red, any other result in amber. Below it, each limit: value, source, and whether the test set it (then the result holds only if production has the same).
3. **What to repair, the worst first,** a box for each cause: every `not survived`, every error answer that showed internals and every other suspected fault. What happened (ids, counts, seconds), where in the code (or `not found`), the repair in words: what the code should do instead, links to the logs that prove it. If there is nothing, say so.
4. **Not tested:** situations that fit but weren't chosen or can't be caused here; the real systems (they can lock and fail differently); many requests at once.
5. **Details,** everything else, in closed `<details>`: for each situation the answers to the questions of part 3, how you disturbed it, the log line that shows that it hit, the counts undisturbed and disturbed; all test runs; stand-ins and test data; how you checked that nothing left this computer; warnings and errors in the logs; your own slips; all files.

What the developer must act on is never only in `<details>`. Change nothing in the app.
