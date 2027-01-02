# Functional tests

Their data: `references/functional/functional.yaml`.

## Before you start anything

**First learn from the test cases, anew at every run:** which setup calls come first, what each system holds after them, who reads it, what is reset and when. Don't write these flows into `functional.yaml`.

**Then compare the tests with `functional.yaml` and `environment.yaml`, because tests change:**

- A test needs a simulated system to hold or answer something else than `functional.yaml` says, or something that isn't there (except as in the third and fourth points): write the new value as a proposal with `confirmed: no`, also over a decided one, and show the developer the old value, the new one and the test. Don't decide who is right: the system may have changed, or the test may be wrong. What the app itself works out, such as a total price, is no value: don't add it or ask. What it passes on from a simulated system, such as a reservation number, is one. For a new record, propose its whole block with its links: one entry for each value.
- A test sets a value itself, also in its Background or an earlier step: nothing to ask; the simulation must cope with the value that stands in the test now.
- A value that no test reads or compares and that can't change a test result (such as the format of an invoice number): if it isn't in the file, don't add it or ask; pick one for the simulation and say so in the report. If it is there, leave it in. A value of a simulated system that a test reads or compares without setting it is never such a value: if it isn't in the file, propose it and ask. Exception, also in the setup: logins and e-mail addresses that app and tests take from settings and that neither a test nor `functional.yaml` states. Make up your own for the simulations (such as `name@localhost.test`), set app and tests to them, never use the configured ones, and don't ask about them or add them to the file.
- If a test expects a web service not to know something, don't ask. Give the simulation an entry of its own for it (a pattern, if the name varies) that answers 404, unless `functional.yaml`, a test or the app's code needs another status, and say it in the report. The request must hit this entry: the tool's own answer to unmatched requests doesn't count here. A refusal, such as a blocked customer or a declined payment, is a value: if it isn't in the file, propose it and ask.
- A new system or address that `environment.yaml` doesn't name: stop, as `SKILL.md` says.

What hasn't changed keeps its mark; don't ask about it again.

**An entry in `functional.yaml`,** one for each single value:

```yaml
wind at station north:
  value: 12 km/h
  from: my guess
  confirmed: no
```

- **Every new entry gets `confirmed: no`, without exception,** also for what stands in a test or the code; entries that are there keep their marks. Only a developer's answer changes them. For a value that the developer gave, or says they changed in the file, `from` says `developer` and `confirmed` is `yes`. For an accepted value, `from` stays as it was.
- A record: one block with one mark for each value, made up, never data of real people. Write a date that must lie before or after today as `today - 20 days`; the simulation works it out when it starts.
- Valid YAML: put text that contains a colon in quotes, and load the file to check (later, if no loader is installed).

**Now search `environment.yaml` and `functional.yaml` for `confirmed: no`. If there is a single one, start nothing: no download, no simulation, no test. Ask, as `SKILL.md` says, and end your turn.** A result on values that nobody has decided on is worthless, even if every test passes.

## Run

1. Carry out Start in `references/procedure.md`.
2. **Before the first run, choose the test cases: leave out every one that needs a value marked `skip`,** even if it would pass: nobody knows whether that value is right.
3. Run the tests, with the test tool's own report as HTML if a setting does it. Compiling, unit tests or only some of the systems don't replace them. If no report comes, say so; don't change the project for it, and don't run the tests again only to get a log or a report.
4. **Before you stop anything, read Finish in `references/procedure.md` once more, and `references/functional/report.md`,** and carry both out to the end.

- **A case that skips itself because a setting is missing runs too, if your simulations can give what it asks for:** set it to them, with made-up values. If it needs the app with other settings (a wrong password, a system that is down), start a second copy of the app on a free port; if that copy would take the first one's messages or jobs, ask. A case that needs a real system or a value marked `skip`, or that the team switched off on purpose, stays skipped: say which and why.
- If the tests call another team's setup service, its simulation stores what it gets, and every simulated system that shares this data in reality answers from it. A reset call of the tests brings back the start data in every system that it resets in reality; if neither tests nor code say which, or whether it also clears the app's own data, ask, and write the answer into `functional.yaml` as an entry.
- **Every test run starts with the same data:** before another run, restart the simulations whose data the tests changed (and an app that keeps such data in memory), and load `functional.yaml` again.
- If a test fails, compare the simulation with `functional.yaml` first, then check the app. Never change a value to pass.
