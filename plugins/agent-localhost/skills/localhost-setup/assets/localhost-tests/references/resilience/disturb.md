# Disturb

## Before the first situation

- Start the simulations and the app as Start in `references/procedure.md` says.
- Read the limits in the app again and update what came from it. If one has changed there, or differs from a decided value, say so in the report.
- Make up new ids for every run of a case, and give the simulations their answers. Each new request gets a payment, shipment or other number of its own; only a repeat of the same request or idempotency key gets the same one again.
- Send and answer every other value exactly as the situation's `data` says.
  - No `data`, or the app needs one more value: choose, don't ask; you write it down at the end.
  - A value no longer fits the app (customs must now answer `RELEASED`, `data` says `CLEARED`): don't disturb this situation. Write the new value with `# was CLEARED` behind it, set the situation to `confirmed: no`, run the others, then show old and new and ask.

## One situation at a time

1. Start fresh: restart each simulation whose data an earlier run changed, and the app with each decided value in its `setting` (Spring: as a start argument, `--warehouse.timeout=30s`, since variables miss some names). Check in a log or by time that it arrived, else write `not applied`. An app with an H2 file of its own: add `;WRITE_DELAY=0;REUSE_SPACE=FALSE` to its database address, in quotes, or a hard end loses saved rows and the verdict is wrong. Say in the report: without these settings, a crash in production can lose them too.
2. **Count first, undisturbed, after step 1 every time,** also in a later situation and in a repeat, since some faults need an earlier request: run the case and note the answers to the caller, records, messages and calls that change something, also those that no case asked for. **The case works only if** the answer and every record, message and call that it should cause are there, and no simulation's log shows a request that it refused or didn't know (unless that is harmless). If it doesn't work, disturb nothing: repair the simulation if that is wrong; else the result is `not tested`, because the app already fails undisturbed.
3. Disturb only the call or message that the case itself triggers. If that would also hit a test's logins or preparation, prepare and send the request or message yourself. The disturbed simulation may answer by the order of the calls; all others answer as always.
4. Run the case with new ids. **Check that the disturbance hit:** a log or the topic shows the call or message refused, delayed, cut or repeated. Otherwise the result is `not tested`.
5. Undo the disturbance. Then wait longer than the app's longest pause between two attempts (an open circuit breaker is one too), but no more than two minutes; ten seconds if it never tries again.
6. Count again. **For each request or message of this situation, copy from the logs of the simulations and the app the number of everything it did or undid (payment, booking, refund, cancellation, row, message), and write them side by side,** such as `QA-O-12: charged PAY-7, refunded PAY-6`. Never write one from memory. This example is a no: the refund undid another order's payment, and PAY-7 stays charged. Then answer the questions below. Check each error answer for internals: an address, SQL, a login, lines of the program. Note how often the app tried and how long it waited in between: only a remark, unless a question below asks about it.
7. **Recovery, not a repeat:** run the case once more with new ids, undisturbed and without restarting the app.
8. Save the logs of this situation and what you counted to a folder of its own in the run's folder, a repeat to another one.

If your own slip spoils a step (a malformed request, for example), do it again with new ids. If it stays undone, the result is `can't tell`, unless you can show a no. Send request bodies from a file: shells can change quotes.

After about five minutes on a situation (a repeat has its own five), write `can't tell` and why, and go on.

**Send the output of every program that you start to a file, also in your own scripts,** or your command hangs.

## For every kind of app

An entry marked `mine`: disturb, check and undo as its `how` says. Every other: as the tables say, whatever stands in its entry. **An answer that you hold up still comes within the app's limit for that call,** unless the row says otherwise: past it, the app gives up, and you test something else.

| Situation | How to do it |
|---|---|
| the second fails after the first said yes | the first answers as always, the second answers 503 to every call of this case (a database: break its connection as in `references/resilience/database.md`) |
| the app's circuit breaker is open when the second step comes | only if the call to the second system has one, and that system is a web service. Let it answer 503, and send the case, each time with new ids, until one no longer reaches its simulation: **that one counts.** Ask the questions below about the calls before it too. It has hit only if the first system did its part and the second got no request. If something else refused the case (a rate limit, another breaker), or the breaker never opens: `not tested`. If more than 20 calls are needed, start the app with a smaller number for this situation, and name both numbers in the report. Keep enough ids for a repeat |
| the same request comes twice | only for a case that changes something and carries an id: delay a web service by three seconds, less than the app's time limit; send the same request again after one second |
| the undo fails too | the second says a final no, so that the app undoes the first; the undo (refund, cancellation) gets 503 for one minute |
| the app dies between the two | only if the app's data outlives it. The second answers late, but within its limit; as soon as its log shows the request (watch and end in one script), end the app hard, by the number of the process that listens on its port, and start it again |
| a less important system holds up the important one | only if the code or the developer says which one it is: it doesn't answer at all; the rest must be done in time |
| the same number with other content | the case, then the same id with another value that matters (amount, date): the first stays, and no answer says that the second was done |
| the caller gives up | delay a web service by three seconds, end the caller's connection after one, and send the same request again at once |
| two requests change the same thing at once | only where not all can win (the last seat, a credit). Undisturbed: one request alone. Disturbed: hold ten requests with different ids back (a slow web service, a locked row) until all of them wait, then let them go together |
| an answer sent later comes twice or too late | only if another system calls the app back: its message twice, then once more after the case was closed |
| more requests at once than the app admits, or its rate limit is reached | only if it has such a limit. Undisturbed: one request alone. Disturbed: start it with a small limit, slow a web service by three seconds, and send five more than that at once (a limit per time: without slowing). Hit: some were refused. Never more than the limit are at work at once (the web service's log), and the next case passes |

## Has the app survived?

Answer from what happened, not from what `expected` says; that comes last.

- **Is nothing lost?** Every request or message has its result, or is kept where it survives a restart (a dead letter topic, not memory or a log line), or the caller was told that it failed.
- **Was nothing done twice?** Compare with the undisturbed run, by id. Repeated calls with the same id count as one if the real system ignores repeated ids; if nobody knows that, say so.
- **Is nothing half done?** What one system or table has done (a card is charged) fits what the others and the app know, even if it came too late; or it is undone (a refund or cancellation of this very payment or booking, by its id or key, that the simulation accepted counts); or the rest is kept where it survives a restart and is finished later. An error to the caller alone is not enough, even if sending it again is safe, unless `expected` says that this may stay.
- **Was nothing let through?** If a system that checks something is away or gives no clear answer, the app refuses or waits, unless `expected` says otherwise.
- **Was the caller told the truth, in time?** No success for something that failed, and an answer within the limit for the caller (a time in a decided `expected` counts for its case); an honest error in time is a yes. "Failed" or "unknown" for something that was done is right only if a second attempt can't do it twice. Waiting for a system with no time limit at all is a no, even if the answer came in the end.
- **Were the limits kept?** Waiting longer for a system, still using a later answer, failing when the answer comes after 80 %, or still trying after the wait of step 5 is a no. Half a second more is the computer.
- **Did the app recover by itself?** The undisturbed case of step 7 passes.

Write down the answer to every question for every situation, with the count or log line that shows it. Then decide in this order:

1. A no that you can show: `not survived`. Repeat only such a situation, alone: **steps 1 to 8 again, from the restart to a second disturbance.** If it doesn't happen again, write `can't tell`, with both counts.
2. All yes, but not what `expected` says: `survived, but not as expected`, and what it did.
3. All yes and as expected: `survived`.

## Last situation done?

Is every `not survived` repeated, with a second disturbance? If not, do it now. Then:

1. **Write the test data down: the normal answers, never the disturbance (such as a 503).** Add to the `data` of each situation that ran, in `resilience.yaml`, what is missing: what you sent, and what every simulated web service answers when all is well. The next run uses it; `ids` and `functional.yaml` don't replace it. Only these three lines, without notes, ids, logins or tokens; never the app's own answers (only Kafka or a database: `simulations answer: none`):
   ```yaml
   data:
     sent: 2 kg, to Harbour Street 1
     before: the parcel is registered
     simulations answer: "booking: OK; customs: CLEARED"
   ```
2. **Carry out Finish in `references/procedure.md` to the end:** add traps, copy the logs, stop everything that you started, clean the logs.
3. Read `references/resilience/report.md` and write the report.
