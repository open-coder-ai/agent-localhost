# Report of the functional tests

How you write and lay it out is up to you. Beside what Finish in `references/procedure.md` asks for, it tells:

- how many cases ran, passed, failed and were skipped (and why), in every test run, and what you changed in between
- the test data: every entry of `functional.yaml` and what else you gave a stand-in, with the value that it loaded, its source, `yes`, `accepted`, `skip` or your own choice, and the cases that use it
- for each failed case what was expected, what came, the log lines and the place in the code; warnings and errors in the app's log (search it for them); suspected app faults
- for every case, passed ones too: does each refund or cancellation in the simulations' logs belong to its own order? The app's messages can be wrong. If not, it is a suspected app fault
