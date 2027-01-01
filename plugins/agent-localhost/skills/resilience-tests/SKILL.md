---
name: resilience-tests
description: Test how an app copes when a web service, an SQL database or Kafka fails, is slow or answers something else, or when the same request comes twice, against the simulations of agent-localhost. Use when a developer asks for resilience tests, chaos tests or a fire drill.
---

# Resilience tests

Read the project's `.agents/localhost/instructions.md` first; all its rules apply here too. If it is missing, say that agent-localhost must be set up first, and stop. If it still names `last-run/`, it is older than this skill: ask the developer to say "Set up agent-localhost in this project" first, which keeps their decisions, and stop. A project needs no functional tests for this: if `environment.yaml` or `test-data.yaml` is missing, or lacks a system that the app uses, first carry out parts 1 and 2 of `instructions.md`, and take from the app's code what tests would have shown.

**Always:**

- Disturb simulations and the app under test, never anything else. Change nothing in the app.
- Disturb nothing while anything in `.agents/localhost/resilience.yaml` says `confirmed: no`.
- Undo every disturbance before you end your turn, also if you stop early.
- **These tests stand alone: don't run the functional tests,** unless the developer asks for both; then run those first, and stop if one fails.

## What to do now

Has the developer just answered your question? Then first write the answer down: step 6 of `references/propose.md`.

1. Look at `.agents/localhost/resilience.yaml` and take the first line that fits. Decided means `confirmed: yes` or `accepted`; `skip` doesn't run.
   - It is missing, or has no `resilience`: read `references/propose.md`, carry it out, ask, and end your turn.
   - **It has no `limits`,** or no entry there for a system that the app waits for in a situation, or none for the answer to the caller: carry out step 3 of `references/propose.md`, write the entries, ask only about what is open and end your turn, **even if every situation is decided and names a time in `expected`.** If nothing is open, go on with step 2.
   - Something says `confirmed: no`: ask only about that and end your turn. A limit that names its place in the app and has no `confirmed` is decided.
   - Otherwise this is a repeat. Ask nothing and propose nothing new, unless the developer names another situation or asks what else fits: then `references/propose.md`.
2. Read `references/run.md`, and for the systems that the situations disturb also `references/web-services.md`, `references/database.md` or `references/kafka.md`. Then run one situation at a time.
3. **Read `references/report.md` before you write a word of the report:** its layout counts; part 4 of `instructions.md` leaves that open.
