# The app calls a web service

| Situation | How to do it |
|---|---|
| fails once | the call answers 503, the next one normally (WireMock: scenario states) |
| says "come back later" | the call answers 429 with `Retry-After: 5`; take that back five seconds after the first call |
| the answer has changed | for each field that the app reads, one request whose answer lacks it; then one with another status than agreed |
| the token no longer works | after the undisturbed run, without restarting the app, refuse the token that it has (401) and accept any new one; keep it so for step 7 of `references/resilience/disturb.md`, or a broken app passes |
| is slow | every try of this call is answered after 120 % of the limit, at least one second past it, in one piece; then once more after 80 %: that must work |
| does the work, but the answer is lost | the connection closes without an answer (WireMock: fault `EMPTY_RESPONSE`; the request is in its log) |
| is down for a while | stop the simulation before the case; start it again ten seconds after the app's first attempt |
| an error 500 | every try gets 500, and no work is done |
| a final no | every try gets 422, or the final no that its contract names |
| an error or a web page inside a success | 200 with `text/html` and a page; if its contract has an error inside a 200, then once more with that |
| a gateway gave up, the work may be done | the simulation does the work, but answers 504 |
| the answer is cut off or trickles in | once cut off (WireMock: fault `MALFORMED_RESPONSE_CHUNK`); once in small pieces, each well within the limit, all together past the limit for the caller (WireMock: `chunkedDribbleDelay`): the caller must still get an answer in time |
| only part of a list was accepted | only if the app sends a list: one entry is refused as the contract says, the others are accepted |
| "accepted", but the result never comes | the call says yes as always, but the result stays open at every question, or its message never comes. Wait past the app's own deadline; if that is longer than two minutes and has a setting, start the app with a shorter one, and name it in the report |
| the login server is away | restart the app, so that it holds no token, then stop the login's simulation. Hit: the app's log shows the failed login |
| the app's own secret or right is gone | restart the app; the login answers 401 `invalid_client` (a login that can't refuse: this half `not tested`); then once more with a good login, and the service answers 403 |
