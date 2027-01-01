# Report

Write one report, `.agents/localhost/last-run/report.html`, not one in a situation's folder. It holds all that part 4 of `instructions.md` asks for, in this order, in short sentences that a developer understands without this page. No table has more than four columns. Name only systems that the app uses, and their stand-ins.

1. **Heading:** "The app survived 2 of 3 situations, 1 of them not as expected" (both kinds of `survived` count; name any `can't tell` or `not tested` too), then app, stand-ins, what `run.txt` holds, and the sentence of part 4 about compliance. If no situation ran, say why. What part 4 says about test cases, test runs and the test tool's report counts only if the developer asked for both kinds of tests.
2. **Result,** one row for each chosen situation, its repeats included: what you disturbed; what the app did (and what was expected, if different, or why it is unclear); `survived` in green, `not survived` in red, any other result in amber. Below it, each limit: value, source, and whether the test set it (then the result holds only if production has the same).
3. **What to repair, the worst first,** a box for each cause: every `not survived`, every error answer that showed internals and every other suspected fault. What happened (ids, counts, seconds), where in the code (or `not found`), the repair in words: what the code should do instead, links to the logs that prove it. If there is nothing, say so.
4. **Not tested:** every name under `also fits` in `resilience.yaml` (if that is missing, say that nobody has looked for others), and what can't be caused here; the real systems (they can lock and fail differently); many requests at once.
5. **Details,** everything else, in closed `<details>`: for each situation the answers to the questions of `run.md`, how you disturbed it, the log line that shows that it hit, the counts undisturbed and disturbed; stand-ins and test data; how you checked that nothing left this computer; warnings and errors in the logs; your own slips; all files.

What the developer must act on is never only in `<details>`.
