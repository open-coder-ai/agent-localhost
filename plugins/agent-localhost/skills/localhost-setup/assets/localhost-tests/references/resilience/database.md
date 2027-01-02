# The app saves in an SQL database

| Situation | How to do it |
|---|---|
| the connection breaks while saving | for a case that writes two rows or more: lock the one that it writes last; when the app waits for it, end the app's session, then unlock |
| somebody else has the row | lock it until the caller has an answer, at most ten seconds longer than the caller's limit; without a caller, 40 seconds |
| is away | let nobody in until the caller has an answer, at most 40 seconds; without a caller, 40 seconds |
| two users change the same row | two callers read the record, then both save, each another change; or change the row with your program while the app waits for a web service. No change may vanish without a word |
| a deadlock | PostgreSQL, a case that changes two rows. Before the app starts: `ALTER DATABASE <name> SET deadlock_timeout='2s'`; in your session `SET deadlock_timeout='60s'`. Lock the row that the app changes last; within one second after the app waits for it, change the one that it changed first. Hit: the app's log says `deadlock detected` |
| a slow query, or the table is blocked | PostgreSQL: `LOCK TABLE <table> IN ACCESS EXCLUSIVE MODE` past the limit for the caller. H2: `not tested`, the app's own time limits don't count there |
| too many connections | PostgreSQL: `ALTER ROLE <the app's login> CONNECTION LIMIT 1`, end its sessions and send five cases at once; `-1` undoes it. Hit: the log of the app or the database says `too many connections`. An administrator is never refused: then `not tested` |
| the database was restarted | end all sessions of the app while it does nothing |
| only reading is allowed | PostgreSQL: from the database `template1`, `ALTER DATABASE <name> SET default_transaction_read_only = on`, then end the app's sessions; undo it in the same way with `off` |
| the password was changed | `ALTER ROLE <login> PASSWORD '…'` (H2: `ALTER USER <login> SET PASSWORD '…'`), then end the app's sessions; later the old one. First try a wrong password: if PostgreSQL lets it in, put `scram-sha-256` in place of `trust` in its `pg_hba.conf` and run `SELECT pg_reload_conf()`. Hit: the log shows a refused login |
| the row exists already, or the one it refers to is gone | put a row with the same key there while the app is at work (it waits for a web service or a lock), or before the case if it never waits; once more with the other row deleted |

**Disturb a database,** only the simulated one, with a small program of your own, logged in as its administrator (H2: as the app). It undoes everything after two minutes at most. Don't stop the database: H2 would lose its data.

- **Lock:** `UPDATE <table> SET x = x WHERE …`, rolled back at the end. For a new row, insert one with the same unique value, or `LOCK TABLE <table> IN EXCLUSIVE MODE` (PostgreSQL). Not `SELECT … FOR UPDATE`: it can stop the app too early.
- **PostgreSQL:** waiting session: `pg_stat_activity`, `wait_event_type = 'Lock'`; end it: `pg_terminate_backend(pid)`. Let nobody in: from the database `template1`, `ALTER DATABASE <name> ALLOW_CONNECTIONS false`, then end its sessions; `true` undoes it.
- **H2:** add `;LOCK_TIMEOUT=60000` to the app's address, or H2 gives up after two seconds and a faulty app passes. Waiting session: `INFORMATION_SCHEMA.SESSIONS` (`SESSION_ID`, `EXECUTING_STATEMENT`); end it: `CALL ABORT_SESSION(<id>)`. Let nobody in: `SET EXCLUSIVE 2`, later `SET EXCLUSIVE 0`, same connection.
- Other databases: `not tested`.
