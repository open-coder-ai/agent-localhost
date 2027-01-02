# Propose and ask

Start nothing for this: reading the project is enough.

1. Find in the code what the app does: which headings of the list below fit, for the systems in `environment.yaml`, and which of its cases change something, save in two tables or need two systems. Then go through **every number** under these headings, and look in the code how the app handles it. A name fits unless it can't happen in this app; in doubt, it fits. Add what else you see in the code, marked `mine`. Propose three **without a `*`,** those that would do the most harm: something lost, done twice or let through without a check, then a false success, then a long wait. **Those come first where you find nothing in the code that handles them.**
2. For each of the three, propose in one sentence that can be checked what the app should do then: it must ask again, or an error is enough, never "if it can". Only tests and the project's instructions for agents say what it should do; the code only suggests it. Say too what you will count for each id, such as payments and shipments.
3. Under `limits`, write how long the app waits for each system that these situations disturb (one try), its tries and pauses, and how long its caller may wait (all tries).
   - Fixed in the code, or in the settings that the app reads here (not a test's or another profile's): take it, don't ask, and write no `confirmed`: only the developer's answer sets that.
   - Set only at deployment (`${…}`, even with a default; environment, config server, deployment file), or missing: propose and ask. The proposal is the default that stands there or in the library; if there is none, 30 s. Don't look outside this project.
   - **The answer to the caller:** if the app has no setting for it, always propose 30 s. Don't compute it from its tries or time limits.
   - The developer may tighten a fixed value: `setting` and `confirmed: yes`. A decided value counts, whatever the app does.
4. Write the three and the limits to `resilience.yaml` beside this file, as below. **Then write `also fits`:** for each heading that fits, copy its whole line from the list below, numbers and names, and take out only the three and what doesn't fit. Make up a range of ids for each situation, enough for every run of its case and a repeat; only "the same request comes twice" sends one id twice. **Every other value goes under `data`, in the three lines of the example:** what is sent, what must be there before, and what the simulated web services answer **when all is well** (Kafka and databases: `none`). The delay, error or loss that you will cause never stands there: the situation's name says it, and every case first runs undisturbed with these answers. Take them from the tests or `functional.yaml` if something fits, else make them up: never a login, a token or real data of a person, also if a test holds some. No id or number in it that a run makes new: `PAY-<order id>`, not `PAY-601`. The situation's `confirmed` covers them. Put every text with a colon in quotes, or the file can't be read.
5. **End your turn with this message. Every number of the list below stands in it,** as a proposal, under "fits too" or under "doesn't fit" (a whole heading by its letter):

   > **I propose these three:** … · … · … (each with number, name, why, and what the app should do then)
   > **Test data:** W5: sent …; before …; the simulations answer … · C1: … (the `data` of each of the three)
   > **These fit too** (`*`: never tried):
   > (the lines of `also fits`, word for word: a number without its name tells the developer nothing)
   > What I see in the code: M1 … (also a danger behind a `*`, with its number)
   > **Doesn't fit:** <letter of a whole heading, or number>, because … · …
   > **Limits:** … (value and source; which ones are open)
   > Which ones shall I run, and are the limits right? For example: "W5, C1 and T3, limits as proposed".

6. **When the answer comes,** write it down; the words mean the same as in `SKILL.md`:
   - A chosen situation gets `confirmed: accepted`, or `yes` if the developer said what the app should do.
   - A proposed one that wasn't chosen: remove its entry and add its name to `also fits`.
   - One chosen from the others: take its name out of `also fits`, write an entry for it as in steps 2 to 4, and ask once more, only about these, each with its `data`.

   Nothing open any more? Go on with step 2 of `references/resilience/run.md`.

```yaml
limits:
  customs, one try: {value: 5 s, from: application.yml customs.read-timeout}
  warehouse, one try: {value: 30 s, setting: warehouse.timeout, from: default, confirmed: no}
  answer to the caller: {value: 30 s, from: default, confirmed: no}
resilience:
  - situation: W1 fails once
    system: customs
    case: "Staff with the right role release a parcel"
    expected: "the app asks again; the caller gets 200"
    count: "calls to customs and clearances for this parcel"
    source: proposal   # or the test or file that says so
    ids: QA-P-901 to QA-P-904
    data:
      sent: 2 kg, to Harbour Street 1
      before: the parcel is registered
      simulations answer: "customs: CLEARED"   # when all is well; that customs fails once stands in the name
    confirmed: no
also fits:   # not chosen, for the report; one line for each heading
  - "calls a web service: W2 it says come back later · W3 its answer has changed · …"
```

## What can go wrong

Each name has a number of its own. `*`: never tried with these tests.

**W, the app calls a web service:** W1 it fails once · W2 it says "come back later" · W3 its answer has changed · W4 the token no longer works · W5 it is slow · W6 it does the work, but the answer is lost · W7 it is down for a while · W8* an error 500 · W9* a final no (400, 404, 409, 422) · W10* an error or a web page inside a success · W11* a gateway gave up, the work may be done (504) · W12* the answer is cut off or trickles in · W13* only part of a list was accepted · W14* "accepted", but the result never comes · W15* the login server is away · W16* the app's own secret or right is gone · W17* its certificate has expired

**T, the app needs two systems:** T1 the second fails after the first said yes · T2* the undo fails too · T3* the app dies between the two · T4* a less important system holds up the important one · T5 the app's circuit breaker is open when the second step comes

**D, the app saves in an SQL database:** D1 the connection breaks while saving · D2 somebody else has the row · D3 it is away (for work that a message starts, take R4) · D4* the confirmation is lost · D5* a deadlock · D6* two users change the same row · D7* a slow query · D8* the table is blocked · D9* only reading is allowed · D10* too many connections · D11* the database was restarted · D12* the password was changed · D13* the row exists already, or the one it refers to is gone

**C, the app is called:** C1 the same request comes twice · C2* the same number with other content · C3* the caller gives up · C4* two requests change the same thing at once · C5* an answer sent later comes twice or too late · C6* more requests at once than the app admits (bulkhead) · C7* the app's rate limit is reached (rate limiter)

**R, the app reads from Kafka:** R1 a message comes twice · R2 a message can't be read · R3 the app dies after the work · R4 the work for a message fails for a while · R5* Kafka is away · R6* a field is missing · R7* an empty message · R8* the app dies during the work · R9* the work takes too long, and another copy gets the message · R10* another copy joins or leaves · R11* another order, or hours late · R12* deleted before it was read · R13* the dead letter topic refuses too

**S, the app sends to Kafka:** S1 the topic refuses · S2 Kafka is away · S3* the confirmation is lost · S4* too few copies · S5* the topic doesn't exist · S6* the right to send is gone

If the developer chooses one that was never tried or is marked `mine`, say first how you will disturb it, how you will see that it hit and how you will undo it, write that as `how` in its entry, and ask. If you can't say all three: `not tested`. **Only these get a `how`:** how to disturb all others stands in the tables of `references/resilience/web-services.md`, `references/resilience/database.md`, `references/resilience/kafka.md` and `references/resilience/disturb.md`.
