# Changes

## 0.2.0
- New: resilience tests, also known as chaos testing. Ask "Run the resilience tests", and the agent shows how your app copes when a web service fails, is slow, loses its answer or is down, and when a Kafka message comes twice, can't be read or is refused, or the app dies after the work. You decide first what the app should do then.
- The setup copies the page for it, `resilience.md`, into your project. Run the setup again to get it; your decisions stay. The line in your start files now names them too.
- Databases and many requests at once are not part of them yet.

## 0.1.0
The first public version.
- One page of instructions and a skill that sets it up. A coding agent runs a project's functional tests on the developer's own computer, against simulations of the other systems.
- Instructions for Java, Python, Node.js and React, and for a backend and a web app in one project.
- A plugin for Claude Code, GitHub Copilot, Codex, Cursor, Devin, Droid, Grok, Gemini CLI, Kimi Code, goose and Antigravity. The README says which installations we tried.

It was developed in private until then, so the README also names tests with earlier versions.
