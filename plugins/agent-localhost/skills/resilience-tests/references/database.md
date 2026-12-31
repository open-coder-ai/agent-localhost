# The app saves in an SQL database

| Situation | How to do it |
|---|---|
| the connection breaks while saving | for a case that writes two rows or more: lock the one that it writes last; when the app waits for it, end the app's session, then unlock |
| somebody else has the row | lock it until the caller has an answer, at most ten seconds longer than the caller's limit; without a caller, 40 seconds |
| is away | let nobody in until the caller has an answer, at most 40 seconds; without a caller, 40 seconds |

**Disturb a database,** only the simulated one, with a small program of your own, logged in as its administrator (H2: as the app). It undoes everything after two minutes at most. Don't stop the database: H2 would lose its data.

- **Lock:** `UPDATE <table> SET x = x WHERE …`, rolled back at the end. For a new row, insert one with the same unique value, or `LOCK TABLE <table> IN EXCLUSIVE MODE` (PostgreSQL). Not `SELECT … FOR UPDATE`: it can stop the app too early.
- **PostgreSQL:** waiting session: `pg_stat_activity`, `wait_event_type = 'Lock'`; end it: `pg_terminate_backend(pid)`. Let nobody in: from the database `template1`, `ALTER DATABASE <name> ALLOW_CONNECTIONS false`, then end its sessions; `true` undoes it.
- **H2:** add `;LOCK_TIMEOUT=60000` to the app's address, or H2 gives up after two seconds and a faulty app passes. Waiting session: `INFORMATION_SCHEMA.SESSIONS` (`SESSION_ID`, `EXECUTING_STATEMENT`); end it: `CALL ABORT_SESSION(<id>)`. Let nobody in: `SET EXCLUSIVE 2`, later `SET EXCLUSIVE 0`, same connection.
- Other databases: `not tested`.
