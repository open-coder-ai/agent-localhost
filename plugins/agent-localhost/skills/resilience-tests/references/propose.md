# Propose and ask

Start nothing for this: reading the project is enough.

1. Find in the code what the app does: which headings of the list below fit, for the systems in `environment.yaml`, and which of its cases change something, save in two tables or need two systems. Then choose:
   - **the three situations that would do the most harm:** something lost, done twice or let through without a check, then a false success, then a long wait;
   - **every other name under these headings that fits this app,** also those that were never tried, and what else you see in the code, marked `mine`.
2. For each of the three, propose in one sentence that can be checked what the app should do then: it must ask again, or an error is enough, never "if it can". Only tests and the project's instructions for agents say what it should do; the code only suggests it. Say too what you will count for each id, such as payments and shipments.
3. Under `limits`, write how long the app waits for each system that these situations disturb (one try), its tries and pauses, and how long its caller may wait (all tries).
   - Fixed in the code, or in the settings that the app reads here (not a test's or another profile's): take it, don't ask, and write no `confirmed`: only the developer's answer sets that.
   - Set only at deployment (`${…}`, even with a default; environment, config server, deployment file), or missing: propose and ask. The proposal is the default that stands there or in the library; if there is none, always 30 s, also for the caller: how long its tries happen to take is no limit. Don't look outside this project.
   - The developer may tighten a fixed value: `setting` and `confirmed: yes`. A decided value counts, whatever the app does.
4. Write the three, the limits and the names of all others that fit to `.agents/localhost/resilience.yaml`, as below. Make up ids for every run of a case; only "the same request comes twice" sends one id twice.
5. **End your turn with this message,** with every name that fits:

   > **I propose these three:** 1. … 2. … 3. … (each with why, and what the app should do then)
   > **These fit too:** 4. … · 5. … (never tried) · 6. … (mine) …
   > **Doesn't apply:** … (each heading that doesn't fit, and why, in a few words)
   > **Limits:** … (value and source; which ones are open)
   > Which ones shall I run, and are the limits right? For example: "1, 2 and 6, limits as proposed".

6. **When the answer comes,** write it down; the words mean the same as in `instructions.md`:
   - A chosen situation gets `confirmed: accepted`, or `yes` if the developer said what the app should do.
   - A proposed one that wasn't chosen: remove its entry and add its name to `also fits`.
   - One chosen from the others: take its name out of `also fits`, write an entry for it as in steps 2 to 4, and ask once more, only about these.

   Nothing open any more? Go on with step 2 of `SKILL.md`.

```yaml
limits:
  customs, one try: {value: 5 s, from: application.yml customs.read-timeout}
  warehouse, one try: {value: 30 s, setting: warehouse.timeout, from: default, confirmed: no}
  answer to the caller: {value: 30 s, from: default, confirmed: no}
resilience:
  - situation: web service fails once
    system: customs
    case: "Staff with the right role release a parcel"
    expected: "the app asks again; the caller gets 200"
    count: "calls to customs and clearances for this parcel"
    source: proposal   # or the test or file that says so
    ids: QA-P-901 to QA-P-904, cleared like QA-P-100
    confirmed: no
also fits:   # not chosen, for the report
  - web service is slow
  - "web service: a final no (never tried)"
```

## What can go wrong

**The app calls a web service**
- it fails once · it says "come back later" · its answer has changed · the token no longer works · it is slow · it does the work, but the answer is lost · it is down for a while
- never tried: an error 500 · a final no (400, 404, 409, 422) · an error or a web page inside a success · a gateway gave up, the work may be done (504) · the answer is cut off or trickles in · only part of a list was accepted · "accepted", but the result never comes · the login server is away · the app's own secret or right is gone · its certificate has expired

**The app needs two systems**
- the second fails after the first said yes
- never tried: the undo fails too · the app dies between the two · a less important system holds up the important one

**The app saves in an SQL database**
- the connection breaks while saving · somebody else has the row · it is away
- never tried: the confirmation is lost · a deadlock · two users change the same row · a slow query · the table is blocked · only reading is allowed · too many connections · the database was restarted · the password was changed · the row exists already, or the one it refers to is gone

**The app is called**
- the same request comes twice
- never tried: the same number with other content · the caller gives up · two requests change the same thing at once · an answer sent later comes twice or too late

**The app reads from Kafka**
- a message comes twice · a message can't be read · the app dies after the work · the work for a message fails for a while
- never tried: Kafka is away · a field is missing · an empty message · the app dies during the work · the work takes too long, and another copy gets the message · another copy joins or leaves · another order, or hours late · deleted before it was read · the dead letter topic refuses too

**The app sends to Kafka**
- the topic refuses · Kafka is away
- never tried: the confirmation is lost · too few copies · the topic doesn't exist · the right to send is gone

If the developer chooses one that was never tried or is marked `mine`, say first how you will disturb it, how you will see that it hit and how you will undo it, write that as `how` in its entry, and ask. If you can't say all three: `not tested`.
