# Changes

## 0.37.3
The first public version. The page of instructions and the setup are the same as in 0.37.1.
- The short description no longer promises that nothing runs against a real QA system: the page tells the agent so, but can't enforce it.
- README: 0.37.1 on Windows, with Copilot: all 6 tests of one Java app passed in one run.
- README: pictures of what runs where and of the steps.

## 0.37.2
The page of instructions and the setup are the same as in 0.37.1; projects need no update.
- The README says how to install the plugin in each coding agent, not only in Claude Code. We tried the installation in Claude Code, Copilot CLI, Codex, Droid, Grok and Gemini CLI; for the others, it comes from the makers' documentation.
- A new `plugin.json` in the open Agent Plugins format is for goose and Antigravity (from their documentation, not tried). Copilot uses it too, so its own file is gone.
- A form on GitHub, "I tried it", for telling us how it went.

## 0.37.1
From a test with Copilot on Windows. The update to 0.36.2 worked there.
- The report links to the logs and no longer shows them in frames. Norton had put a report with frames into quarantine as suspicious, although it held no script and opened no address. The agent is told to quote one important log line of each simulation as text. The new report hasn't been tried with an antivirus program yet.
- If the report is gone at the end, the agent is told to say so.
- Login tokens of another issuer: the instructions now say exactly how the login simulation makes one, and that the agent checks a token of every client before the tests. One test had failed, and the agent had blamed the app. With the token made the right way, the same app gives the expected answer.
- WireMock: the instructions name the right jar and its start command.

## 0.37.0
- New: a project with a backend and a web app, such as Spring Boot and React. Both run for real; the agent simulates only what belongs to others. One login simulation serves the page and the backend. Until now, the page led to a tool whose login page has no password.
- The login simulation refuses the backend's own request for a token if the scope is missing. Otherwise, a broken app could pass.
- The list for the login simulation now names two points that cost agents failed attempts: how the logout works without a click, and the type of token that Spring accepts. It also names the settings of the backend's own login.
- If your project names mock-oauth2-server and passes with it, it stays.
- Not tried yet: a Python or Node.js backend behind a web app, a container, Windows and macOS.

Versions before 0.37.3 weren't public.
