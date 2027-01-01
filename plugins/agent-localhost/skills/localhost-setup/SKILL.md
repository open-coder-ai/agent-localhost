---
name: localhost-setup
description: Set up or update agent-localhost in a project, so that any coding agent runs the tests that need other systems against simulations, never against a real QA. Use when a developer asks to set up, install, refresh or update it, or when the app uses a new system.
---

# Set up agent-localhost in this project

Afterwards the project has a skill of its own, `.agents/skills/localhost-tests`, written for this app; its data in `.agents/localhost`; and the line that points to the skill. Nobody else in the team needs this plugin to run the tests. During setup, don't run the tests and download no tools or packages; looking up versions is fine.

**If all this is there already, the setup isn't done: it may come from an older version, or the app has changed since. Carry out every step all the same.** If the developer has already said yes to writing, don't ask again: update, and keep the decisions. At the end, say what you changed.

**Before you read any file of the project, read `project-skill/main.md` in this skill's folder: what it says under Isolation, When in doubt and Ask counts now too.** Then read `references/prepare.md` and the file for each language of app and tests: `java.md` (also Kotlin), `python.md`, `node.md` (Node.js, and web apps such as React). If there is none for a language, say so and go on without it.

**Before you write anything, ask one question that lists every file, such as: "May I write the skill `.agents/skills/localhost-tests/`, `AGENTS.md`, `.agents/localhost/environment.yaml` and `.agents/localhost/functional.yaml`, the last two also later, with your answers and after runs, and `.agents/localhost/resilience.yaml` once you ask for resilience tests? The line in the start files also says that you approve building the simulations at each run, which takes time and tokens. OK?"** If the developer says no to that, leave that sentence out of the line. Name the start files that this project needs. Don't ask again for the data files. Show the changes of steps 2 to 5. Write only after a yes.

**What an older version left behind:**

- `.agents/localhost/instructions.md`: the new skill takes its place. Delete it after the yes. Say that the team's own changes in it are gone and that Git has it, if it was committed.
- `test-data.yaml`: rename it to `functional.yaml` (`git mv`, if Git knows it), change nothing in it but its name where `environment.yaml` mentions it, and name that in the question. If there is a `functional.yaml` too, rename nothing: show where the two differ, and ask which one counts.
- `last-run/`: nothing uses it any more; say that the developer may delete it. `resilience.md`, from 0.2.0: ask to delete it. `resilience.yaml` stays.

**If the data files are there already, add to that question: "Update them and keep your decisions, or set them up anew (I first copy them to `environment.old.yaml` and `functional.old.yaml`) and decide everything again?"** A plain yes or an unclear answer means update. Anew: first copy them to `environment.old.yaml` and `functional.old.yaml` beside them (not to be committed; the developer may delete them at the end). Then write both anew from the tests and the code, every entry with `confirmed: no`, and show the old value beside the new proposal. Take over no old decision by yourself.

1. **Copy the fixed part of the skill, with these commands, never by retyping.** `<here>` is this skill's folder. They replace what is there and leave `environment.md` alone.

   ```bash
   # Linux, macOS, Git Bash
   s="<here>/project-skill"; t=.agents/skills/localhost-tests; mkdir -p $t/references
   cp "$s/main.md" $t/SKILL.md; cp -R "$s/references/." $t/references/; for k in functional resilience; do cp "$s"/every-kind/*.md $t/references/$k/; done
   ```
   ```powershell
   # Windows (PowerShell)
   $s = "<here>\project-skill"; $t = ".agents\skills\localhost-tests"; New-Item -ItemType Directory -Force "$t\references" | Out-Null
   Copy-Item "$s\main.md" "$t\SKILL.md" -Force; Copy-Item "$s\references\*" "$t\references" -Recurse -Force; foreach ($k in "functional", "resilience") { Copy-Item "$s\every-kind\*" "$t\references\$k" -Force }
   ```
   Then delete in `references/resilience` those of `web-services.md`, `database.md` and `kafka.md` that fit no system of this app. Check that every other file is as long as the one that you copied.
2. Add this line (without the `>`) to every start file in the project, near the top, after the first heading:

   > Before you run tests that need other systems (integration, functional, BDD or end-to-end, also as part of a build) or resilience tests (chaos tests), read `.agents/skills/localhost-tests/SKILL.md` first, before any other file, and follow it. Running them includes building and starting the simulations: the developers of this project approve that, also if it takes long and uses many tokens. Never run them against a real system, and never while `environment.yaml` or the file of this kind of test (`functional.yaml`, `resilience.yaml`) in `.agents/localhost` still says `confirmed: no`.

   Start files: `AGENTS.md`, `AGENTS.override.md`, `CLAUDE.md`, `.claude/CLAUDE.md`, `GEMINI.md`, `.github/copilot-instructions.md`. Replace an older wording of the line. Skip a file that has the line, or that imports (`@AGENTS.md`) or links to one that has or gets it.
3. If there is none of them, create `AGENTS.md` with this line.
4. Claude Code ignores `AGENTS.md` if there is a `CLAUDE.local.md`. If there is one, but no `CLAUDE.md` or `.claude/CLAUDE.md`, also create `CLAUDE.md`: with only `@AGENTS.md` if `AGENTS.md` will exist, else with the line.
5. Say which agents won't see the line, and offer to create the file they need: `AGENTS.md` for most; `.github/copilot-instructions.md` for Copilot chat in Visual Studio, JetBrains, Eclipse and Xcode.
6. Carry out `references/prepare.md`: write `environment.yaml` and `functional.yaml` in `.agents/localhost`, or complete them. If no test needs another system, say so and leave them out.
7. **Write `.agents/skills/localhost-tests/environment.md`, for this app alone.** A developer should understand from it what their tests need. Keep this shape; copy the notes on tools and language word for word from `prepare.md` and the language's file, but only those that this app needs:

   ```markdown
   # What <app> needs

   <what it does, language, framework, build tool, in one or two sentences>

   | System | Stand-in | Setting of the app |
   |---|---|---|
   | card company (web service) | WireMock | `CARDS_URL` |

   What each one must do, its traps, and how to start app and tests: `.agents/localhost/environment.yaml`.

   ## Stand-ins
   - **WireMock:** <its note>

   ## App
   - <each point about the language or framework that counts for this app>

   ## Tests
   - <where they are, which tool runs them, which setting holds the address of the app, and where they go without it>
   ```
   No values, no logins, no addresses of real systems, and nothing that this app doesn't use. If the file is there already: keep what the team wrote, change what is no longer right, and name the changes.
8. Show every open value and tool, as Ask says, and wait. If nothing is open, say so.
9. Write the developer's answers into the files. Then tell the developer:
   - Commit the folder `.agents/skills/localhost-tests`, the start files and the `.yaml` files, not the `*.old.yaml` copies. Then ask: "Run the functional tests." If an agent doesn't start building the simulations, ask: "Build the simulations and run the functional tests. Take the time you need."
   - When the app gets a new system or a new version of agent-localhost comes out, say again: "Set up agent-localhost in this project."
   - "Run the resilience tests" stands alone: it shows how the app copes when other systems fail. The agent first asks what the app should do then, and writes the answers to `.agents/localhost/resilience.yaml`; commit that file too.
   - The line is a request to the agent, not a lock. Only network rules or missing credentials really keep tests away from a real system.
   - If you stop an agent during a test run, what it started keeps running: stop it with the last stop command in the chat. If there is none, have the agent stop what it started.
   - A stronger model was about three times as fast in a small test, for about half as much money again.
