# Resilience tests

They show how the app copes when another system fails. A project needs no functional tests for this, and no `functional.yaml`. All rules of `SKILL.md` apply; the files named here stand beside this one.

**Always:**

- Disturb simulations and the app under test, never anything else. Change nothing in the app.
- Disturb nothing while anything in `.agents/localhost/resilience.yaml` says `confirmed: no`. Only a situation that `disturb.md` sets aside during a run doesn't stop the others.
- Undo every disturbance before you end your turn, also if you stop early.
- **These tests stand alone: don't run the functional tests,** unless the developer asks for both.

## What to do now

Has the developer just answered your question? Then first write the answer down: step 6 of `propose.md`.

1. Look at `.agents/localhost/resilience.yaml` and take the first line that fits. Decided means `confirmed: yes` or `accepted`; `skip` doesn't run.
   - It is missing, or has no `resilience`: read `propose.md`, carry it out, ask, and end your turn.
   - **It has no `limits`,** or no entry there for a system that the app waits for in a situation, or none for the answer to the caller: carry out step 3 of `propose.md`, write the entries, ask only about what is open and end your turn, **even if every situation is decided and names a time in `expected`.** If nothing is open, go on with step 2.
   - Something says `confirmed: no`: ask only about that and end your turn. A limit that names its place in the app and has no `confirmed` is decided.
   - Otherwise this is a repeat. Ask nothing and propose nothing new, unless the developer names another situation or asks what else fits: then `propose.md`.
2. Read `simulations.md` and `disturb.md`, and for the systems that the situations disturb also `web-services.md`, `database.md` or `kafka.md`. Then run one situation at a time.
3. **Read `finish.md` and `report.md` before you stop anything:** the second one says how the report is laid out.
