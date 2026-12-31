---
name: resilience-tests
description: Test how an app copes when a web service, an SQL database or Kafka fails, is slow or answers something else, or when the same request comes twice, against the simulations of agent-localhost. Use when a developer asks for resilience tests, chaos tests or a fire drill.
---

# Resilience tests

Read the project's `.agents/localhost/instructions.md` first; all its rules apply here too. If it is missing, say that agent-localhost must be set up first, and stop.

**Always:**

- Disturb simulations and the app under test, never anything else. Change nothing in the app.
- Disturb nothing while anything in `.agents/localhost/resilience.yaml` says `confirmed: no`.
- Undo every disturbance before you end your turn, also if you stop early.

## What to do now

1. Run the functional tests as `instructions.md` says. If one fails, stop and report that.
2. Look at `.agents/localhost/resilience.yaml` and take the first line that fits. Decided means `confirmed: yes` or `accepted`.
   - It is missing, or has no `resilience`: read `references/propose.md`, carry it out, ask, and end your turn.
   - A limit is missing, for a system that the app waits for in a situation or for its caller: step 3 of `references/propose.md`, then ask only about what is open and end your turn, even if every situation is decided. If nothing is open, go on.
   - Something says `confirmed: no`: ask only about that and end your turn.
   - Otherwise this is a repeat. Ask nothing and propose nothing new.
3. Read `references/run.md`, and for the systems that the situations disturb also `references/web-services.md`, `references/database.md` or `references/kafka.md`. Then run one situation at a time.
4. Read `references/report.md` and write the report.
