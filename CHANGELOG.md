# Changes

## 0.4.1
- The report of the resilience tests always has the same layout: the result, what to repair (the worst first), what was not tested, and the details folded. A developer sees about half of the words at once.
- To update, update the plugin. The files in your project stay as they are.

## 0.4.0
- The resilience tests cover SQL databases: the connection breaks while saving, somebody else has the row, and the database is away. They work with PostgreSQL, and with H2 in place of Oracle and SQL Server.
- To update, update the plugin. The files in your project stay as they are.

## 0.3.0
- The resilience tests are a skill of their own, `resilience-tests`. Nobody has to read them who doesn't use them. Whoever runs them needs the plugin, or a copy of the skill's folder.
- Five more situations: an answer has changed, the app's token no longer works, a service says "come back later", the second of two systems fails after the first said yes, and the same request comes twice.
- The report also says how often the app tried again, whether it went on without a check of rights or fraud, and whether an error message shows internals.
- Coming from 0.2.0: run the setup again. It asks to delete the old `resilience.md`; your decisions stay.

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
