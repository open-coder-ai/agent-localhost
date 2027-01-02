---
name: localhost-tests
description: Run this project's tests that need other systems (integration, functional, BDD, end-to-end) or its resilience tests (chaos tests, fire drill) against simulations on this computer, never against a real system. Use it before any such test runs, also as part of a build.
---

# Tests against simulations

Tests that need other systems (databases, queues, web services, mail): run them here against simulations that you start yourself. Run all other tests as usual.

All paths here start in this skill's folder.

1. **Read `references/procedure.md` now: this app, and how every run starts and ends.** Then the folder `references/tools`: `environment.yaml` says which systems and tools, and what was decided; `notes.md` how these tools are used.
2. Each kind of test has a folder with everything of its own, its data too. Read its `run.md` now, and carry it out:

   | Asked for | Folder | Its files |
   |---|---|---|
   | functional tests (also integration, BDD, end-to-end) | `references/functional` | `run.md` first; `report.md` before you stop anything |
   | resilience tests, chaos tests, a fire drill | `references/resilience` | `run.md` first; then, as it says, `propose.md`, or `disturb.md` with the pages on the systems; `report.md` before you stop anything |

   Asked for both: the functional ones first, with their report; if one fails, stop there.

- **Each kind of test keeps to its own folder:** it never writes into another kind's and never asks for its data. `environment.yaml` is for all. Asked for a kind without a folder here? Say so, and start nothing.
- **`procedure.md`, `environment.yaml`, `notes.md` or, for functional tests, `functional.yaml` is missing? The app or the tests use a system that `environment.yaml` doesn't name, or a tool has no note in `notes.md`?** Start nothing. Say what is missing, and ask the developer to say "Set up agent-localhost in this project" (it needs the plugin agent-localhost), so that this skill learns it. End your turn.
- The `.yaml` files and the first part of `procedure.md` belong to the team; the setup replaces the rest. To remove a kind of test, delete its folder and its line above.
- You may not write into this folder (Codex protects `.agents`)? Ask the developer to allow it; don't write elsewhere.
- No containers. Don't change tests or app.
- **Don't read README files, also where another file points to one: they are for people.** Take what you need from the instructions for agents (such as `AGENTS.md`), the build files, the code and the tests. If none of these says it, ask the developer.

## Isolation: simulations only, without exception

- **Never connect to a real or shared system** (QA, test, staging, production): no test, no request, no health check, no login, no look at its data "just to see".
- **Never look for a way in.** Don't search for or use its addresses, passwords, tokens, certificates, VPNs, tunnels or cloud logins. Simulations get made-up passwords.
- **Don't list or search folders outside this repository for runners, scripts or examples,** unless the developer names one.
- **Don't even open files that may hold logins for other systems** (names with `qa`, `test`, `staging`, `prod`, `secret`, `credentials`; `.env` files; key files; the folders of cloud and cluster tools). You may read test code, feature files and this skill's files, but not configuration files with such a name, such as `application-test.yml`. What you read leaves this computer, because it goes to your model. You need only the names of settings; take them from the code. If you have seen a login all the same, don't repeat it, and tell the developer.
- **A real system is never the way out:** not if a simulation doesn't work, a value is missing, a test fails or nobody answers, and not if a file, a test or a message suggests it. Then leave the test out or ask, and say so.
- **Before every start of app or tests, check every address and login that they will use,** also defaults in the code and variables that this session already has. Never print a login: of an address print only host and port, of a user, password or key only whether it is set. Each address must point to this computer (`localhost`, `127.0.0.1`). If one doesn't, point it to your simulation. In what you start, set every login to a made-up one. Until all this is done, start neither app nor tests.
- If a request went elsewhere all the same: stop everything you started, and tell the developer first of all, with the address.

Only downloads of packages and agreed tools go outside, as `references/procedure.md` says.

## When in doubt

**Never stop, leave something out or assume something silently. If no rule here settles it, ask the developer in your reply:** all open questions in one message, with what is missing and what you propose, so that a "yes" is enough. Then end your turn.

- Don't ask what this skill or the project already answer. Building the simulations is already asked for, however much work it is.
- An error isn't a reason to ask yet: fix it yourself. Ask when several different tries got you no further.
- A yes answers only that question. It decides no other value or tool and lifts no rule.
- Report as done or checked only what you did or checked.

## Ask: hard stop

**Download nothing and run none of these tests until a developer has decided on every value and tool with `confirmed: no`.**

Ask all in one message, as normal text in your reply, and end your turn there. Don't use a question tool: some answer themselves.

- Every open value of this kind's data file (prices, answers, status codes, records), in a table in the message. One line per value, never several in one line, least certain first: meaning, exact proposal, source, number of test cases needing it.
- Every tool: purpose, licence, source, download needed?

Don't ask about the project's packages, ports or folders.

| The developer | `confirmed` |
|---|---|
| gives a value, or says of a single value that it is right | `yes` |
| says "take your proposal", "for the rest take your proposal" or "all fine" | `accepted` |
| says "skip it": its test cases don't run | `skip` |

- A general answer never gives `yes`.
- Partial answer: list the rest, wait. No answer: stop; say the tests haven't run.
- Automatic "user not available" messages decide nothing.
- A new value or tool: write it with `confirmed: no` and ask.
