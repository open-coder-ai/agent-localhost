# The app calls a web service

| Situation | How to do it |
|---|---|
| fails once | the call answers 503, the next one normally (WireMock: scenario states) |
| says "come back later" | the call answers 429 with `Retry-After: 5`; take that back five seconds after the first call |
| the answer has changed | a field that the app reads is missing, or the status is another one than agreed |
| the token no longer works | after the undisturbed run, without restarting the app, refuse the token that it has (401) and accept any new one; keep it so for step 7 of `references/resilience/disturb.md`, or a broken app passes |
| is slow | every try of this call is answered after 120 % of the limit, at least one second past it, in one piece; then once more after 80 %: that must work |
| does the work, but the answer is lost | the connection closes without an answer (WireMock: fault `EMPTY_RESPONSE`; the request is in its log) |
| is down for a while | stop the simulation before the case; start it again ten seconds after the app's first attempt |
