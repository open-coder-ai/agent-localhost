# Changes

## 0.10.0
- The agent learns from its runs: what it finds out about a system or your app that lasts, and that your code and tests don't show, goes into `traps` in `environment.yaml`, for every kind of test. It corrects or deletes what proved wrong, and names each change in the report: check and commit it.
- One more hint for WireMock: a JSON answer needs its `Content-Type`. In one of our runs, three of five tests failed first because of this.
- To update, update the plugin, start a new session, and ask: "Set up agent-localhost in this project." Your decisions stay.

## 0.9.0
- Each kind of test has a file of its own, and no run writes into the file of another kind: `functional.yaml` (until now `test-data.yaml`) and `resilience.yaml`. `environment.yaml` is for all of them. The setup renames the old file; your values and decisions stay. Resilience tests no longer need the file of the functional tests. New setups put an app setting that only one kind of test needs, such as a made-up time limit, into its file; agents had taken such a value from `environment.yaml` for a limit in the resilience tests.
- Each resilience test keeps its test data in `resilience.yaml`, under `data`: what is sent, what must be there before, and what the simulations answer. Every later run uses the same values, so you can compare the runs. In our trials, nine runs of the same test without it had sent four different sets of made-up values; five new sessions with it sent exactly the stored ones.
- The agent shows the data with its proposals. In an older file, it chooses the values at the next run without asking, writes them also into tests that you have decided, and names them in the report: check and commit them.
- If a value no longer fits your app, that test waits until you have decided; the others run.
- Only made-up values belong there: no logins, no tokens, no data of real people.
- To update, update the plugin, start a new session, and ask: "Set up agent-localhost in this project." Everybody in the team who has the plugin should update it: an older one looks for `test-data.yaml` and writes it anew.

## 0.8.0
- Every run gets a new folder, named by date and time: `.agents/localhost/runs/functional/2027-01-31-140509/`, or `runs/resilience/…`. No run replaces or deletes another one, and functional and resilience tests no longer share a folder. Ask for both, and each gets its own report. It holds the report, the logs, the test data, the app's commit, and which agent and model judged. Until now, each run emptied `last-run/`, also that of the other kind.
- Git ignores the runs; they stay on your computer, and you decide what to delete. `git clean -x` deletes them all. Nothing uses an old `last-run/` any more; you can delete it.
- The resilience tests repeat a failed situation with the undisturbed case first. Copilot had sent the disturbed request right after the restart; the app's fault needs an earlier order, so it wasn't seen again, and the result was "can't tell" instead of "not survived".
- The runs are a history, no audit trail: an agent ran and judged the tests, against simulations. Every report now says that it is no proof of compliance.
- The report shows, for each disturbed request, the numbers from the logs side by side: what was charged, booked, refunded or cancelled. Copilot had called an app "survived" that gave back another customer's payment, although the log showed it.
- The logs are cleaned with a fixed command that hides the name of the computer's user and proxy addresses, also in files that Windows PowerShell wrote. The programs are stopped first. The command prints what it did, and the report repeats it: Copilot had once left the cleaning out. The agent still has to search for real logins itself and can miss something: look at a run before you share it.
- The resilience tests no longer ask about a time limit that is fixed in your app.
- To update, update the plugin, start a new session, and ask: "Set up agent-localhost in this project." Your decisions stay. Until then, a project uses `last-run/` as before.

## 0.7.1
- In the resilience tests, a simulation gives each new request a payment, shipment or other number of its own. In one run with Copilot on Windows, several orders got the same payment number; an app that gives back the wrong payment would have passed. In our trials with Claude Code and a small model, such an app was found with and without this change.
- The README, the security page, the issue form and the plugin's description are up to date again: some places left out the resilience tests and their file `resilience.yaml`. The pictures show them too. From now on, the documents change together with the code.
- To update, update the plugin. The files in your project stay as they are.

## 0.7.0
- A new situation for apps with a circuit breaker: it is open when the second step comes. In our practice app, the customer then paid and got neither the goods nor the money back, because the code gives the money back only for an error of the other system, not for a refusal by its own circuit breaker. Tried with Resilience4j only.
- Two more names in the list, never tried: more requests at once than the app admits (bulkhead), and the app's rate limit is reached.
- The report of the resilience tests keeps its layout. In our trials of 0.6.0 and of drafts, the agent ignored it in 4 of 14 reports; the verdicts were right.
- To update, update the plugin. Your decisions in `resilience.yaml` stay. Ask "What else fits?" to see the new names.

## 0.6.0
- Functional tests and resilience tests stand alone. "Run the resilience tests" no longer runs the functional tests; each case is run undisturbed first. Ask "Run both" if you want both. A project without functional tests can use the resilience tests too.
- The agent shows the full list of what can go wrong for what your app does, and recommends three. The list has 58 names, each with a number of its own, such as R4; you choose by number. The 40 that we never tried are marked, and what you don't choose is in the report.
- Two new situations for Kafka: the work for a message fails for a while (with the default of Spring Kafka, the message can be lost), and Kafka is away while your app sends (with older clients, a message can go out although the caller was told that it failed).
- The skill is slim: its instructions are in `references`, and an agent reads only what your app needs.
- To update, update the plugin. Your decisions in `resilience.yaml` stay.

## 0.5.0
- Time limits: `resilience.yaml` holds how long your app waits for each system and how long its caller waits. The agent takes what is fixed in your app, and asks about what is set only when the app is deployed. Without any value, it proposes 30 seconds.
- For these tests, the app is started with your values. An app that waits longer than its limit has not survived, and the report shows each limit and whether the test set it.
- A slow system is slow at every try, not only at the first, and just below the limit the app must still work.
- An open circuit breaker is no longer taken for an app that doesn't recover.
- The agent answers the same questions in writing for every situation and then decides in a fixed order. Money taken without an order has not survived, even if the caller got an honest error.
- Once everything is decided, a repeat runs without a question.
- To update, update the plugin. If your project has a `resilience.yaml`, the agent asks only about the limits; your decisions stay.

## 0.4.1
- The report of the resilience tests always has the same layout: the result, what to repair (the worst first), what was not tested, and the details folded. A developer sees about half of the words at once.
- To update, update the plugin. The files in your project stay as they are.

## 0.4.0
- The resilience tests cover SQL databases: the connection breaks while saving, somebody else has the row, and the database is away. They work with PostgreSQL, and with H2 in place of Oracle and SQL Server.
- To update, update the plugin. The files in your project stay as they are.

## 0.3.0
- The resilience tests are a skill of their own, `resilience-tests`. Nobody has to read them who doesn't use them. Whoever runs them needs the plugin, or a copy of the skill's folder.
- Five more situations: an answer has changed, the app's token no longer works, a service says "come back later", the second of two systems fails after the first said yes, and the same request comes twice.
- The report also says how often the app tried again, whether it went on without a check of rights or fraud, and whether an error message shows internals.
- Coming from 0.2.0: run the setup again. It asks to delete the old `resilience.md`; your decisions stay.

## 0.2.0
- New: resilience tests, also known as chaos testing. Ask "Run the resilience tests", and the agent shows how your app copes when a web service fails, is slow, loses its answer or is down, and when a Kafka message comes twice, can't be read or is refused, or the app dies after the work. You decide first what the app should do then.
- The setup copies the page for it, `resilience.md`, into your project. Run the setup again to get it; your decisions stay. The line in your start files now names them too.
- Databases and many requests at once are not part of them yet.

## 0.1.0
The first public version.
- One page of instructions and a skill that sets it up. A coding agent runs a project's functional tests on the developer's own computer, against simulations of the other systems.
- Instructions for Java, Python, Node.js and React, and for a backend and a web app in one project.
- A plugin for Claude Code, GitHub Copilot, Codex, Cursor, Devin, Droid, Grok, Gemini CLI, Kimi Code, goose and Antigravity. The README says which installations we tried.

It was developed in private until then, so the README also names tests with earlier versions.
