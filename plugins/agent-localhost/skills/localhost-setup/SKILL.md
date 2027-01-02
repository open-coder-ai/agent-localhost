---
name: localhost-setup
description: Set up or update agent-localhost in a project, so that any coding agent runs the tests that need other systems against simulations, never against a real QA. Use when a developer asks to set up, install, refresh or update it, or when the app uses a new system.
---

# Set up agent-localhost in this project

Afterwards the project has one folder, the skill `.agents/skills/localhost-tests`, written for this app, with the instructions, the data and later the runs; and a line that points to it. Nobody else in the team needs this plugin to run the tests. During setup, don't run the tests and download no tools or packages; looking up versions is fine.

**If all this is there already, the setup isn't done: it may come from an older version, or the app has changed since. Carry out every step all the same.** If the developer has already said yes to writing, don't ask again: update, and keep the decisions. At the end, say what you changed.

**Before you read any file of the project, read `assets/localhost-tests/main.md` in this skill's folder: what it says under Isolation, When in doubt and Ask counts now too.** Then read `references/prepare.md` and the file for each language of app and tests: `java.md` (also Kotlin), `python.md`, `node.md` (Node.js, and web apps such as React). If there is none for a language, say so and go on without it.

**Before you write anything, ask one question that lists every file, such as: "May I write the folder `.agents/skills/localhost-tests/`, its data also later, with your answers and after runs, and `AGENTS.md`? The line in the start files also says that you approve building the simulations at each run, which takes time and tokens. OK?"** If the developer says no to that, leave that sentence out of the line. Name the start files that this project needs. Don't ask again for the data files. Show the changes of steps 2 to 5. Write only after a yes.

**What an older version left behind:**

All of it stands in `.agents/localhost/`. Name it in the question. After step 1, move it, with `git mv` if Git knows it:

- `environment.yaml` goes into `references/tools/` of the skill, and `resilience.yaml` into `references/resilience/`, with every decision.
- `test-data.yaml` becomes `references/functional/functional.yaml`. Change nothing in it but its name where `environment.yaml` mentions it. If there is a `functional.yaml` too, move neither: show where the two differ, and ask which one counts.
- `instructions.md` and `resilience.md`: the skill takes their place. Delete them, and say that the team's own changes in them are gone and that Git has them, if they were committed. If nothing is left in `.agents/localhost/`, delete the folder too.
- What is left there, such as `last-run/`, isn't used any more: say that the developer may delete the folder.

**If the data files are there already, add to that question: "Update them and keep your decisions, or set them up anew (I first copy them to `environment.old.yaml` and `functional.old.yaml`) and decide everything again?"** A plain yes or an unclear answer means update. Anew: first copy them to `environment.old.yaml` and `functional.old.yaml` beside them (not to be committed; the developer may delete them at the end). Then write both anew from the tests and the code, every entry with `confirmed: no`, and show the old value beside the new proposal. Take over no old decision by yourself.

1. **Copy the fixed part of the skill, with these commands, never by retyping.** `<here>` is this skill's folder. They leave the `.yaml` files, `runs/` and the first part of `references/procedure.md` alone. **Was the skill there before, without a folder for one kind of test? Then the team removed that kind, or it is new: ask before you add it.** If it stays away, leave it out of the commands and of every step below, and take its line out of `SKILL.md`.

   ```bash
   # Linux, macOS, Git Bash
   s="<here>/assets/localhost-tests"; t=.agents/skills/localhost-tests; p=$t/references/procedure.md; m='^<!-- From here on the same'
   if [ ! -f "$s/references/procedure.md" ]; then echo "STOP: no template in $s"
   elif [ -s $p ] && ! grep -q "$m" $p; then echo "STOP: $p has lost its line"
   else
     mkdir -p $t/references/tools; cp "$s/main.md" $t/SKILL.md; touch $p
     { sed "/$m/,\$d" $p; cat "$s/references/procedure.md"; } > $p.new && mv $p.new $p
     for k in functional resilience; do mkdir -p $t/references/$k; find $t/references/$k -name '*.md' -delete; cp "$s"/references/$k/*.md $t/references/$k/; done
   fi
   ```
   ```powershell
   # Windows (PowerShell)
   $s = "<here>\assets\localhost-tests"; $t = ".agents\skills\localhost-tests"; $p = "$t\references\procedure.md"; $own = @(); $line = $true
   if (Test-Path $p) { $line = $false; foreach ($l in [IO.File]::ReadAllLines((Resolve-Path $p))) { if ($l.StartsWith("<!-- From here on the same")) { $line = $true; break }; $own += $l } }
   if (!(Test-Path "$s\references\procedure.md")) { "STOP: no template in $s" } elseif (!$line) { "STOP: $p has lost its line" } else {
     New-Item -ItemType Directory -Force "$t\references\tools" | Out-Null; Copy-Item "$s\main.md" "$t\SKILL.md" -Force
     [IO.File]::WriteAllLines("$((Resolve-Path "$t\references").Path)\procedure.md", [string[]]($own + [IO.File]::ReadAllLines((Resolve-Path "$s\references\procedure.md"))))
     foreach ($k in "functional", "resilience") { New-Item -ItemType Directory -Force "$t\references\$k" | Out-Null; Remove-Item "$t\references\$k\*.md"; Copy-Item "$s\references\$k\*.md" "$t\references\$k" }
   }
   ```
   `STOP`? Nothing has been changed. No template: correct `<here>`. Lost its line: show the developer `procedure.md`, ask which part is theirs, and put the line back before you go on.

   Then delete in `references/resilience` those of `web-services.md`, `database.md` and `kafka.md` that fit no system of this app.
2. Add this line (without the `>`) to every start file in the project, near the top, after the first heading:

   > Before you run tests that need other systems (integration, functional, BDD or end-to-end, also as part of a build) or resilience tests (chaos tests), read `.agents/skills/localhost-tests/SKILL.md` first, before any other file, and follow it. Running them includes building and starting the simulations: the developers of this project approve that, also if it takes long and uses many tokens. Never run them against a real system, and never while that skill's `environment.yaml` or the data file of this kind of test still says `confirmed: no`.

   Start files: `AGENTS.md`, `AGENTS.override.md`, `CLAUDE.md`, `.claude/CLAUDE.md`, `GEMINI.md`, `.github/copilot-instructions.md`. Replace an older wording of the line. Skip a file that has the line, or that imports (`@AGENTS.md`) or links to one that has or gets it.
3. If there is none of them, create `AGENTS.md` with this line.
4. Claude Code ignores `AGENTS.md` if there is a `CLAUDE.local.md`. If there is one, but no `CLAUDE.md` or `.claude/CLAUDE.md`, also create `CLAUDE.md`: with only `@AGENTS.md` if `AGENTS.md` will exist, else with the line.
5. Say which agents won't see the line, and offer to create the file they need: `AGENTS.md` for most; `.github/copilot-instructions.md` for Copilot chat in Visual Studio, JetBrains, Eclipse and Xcode.
6. Carry out `references/prepare.md`: write or complete `environment.yaml`, and `functional.yaml` if the functional tests have their folder and need another system.
7. **Write the first part of `references/procedure.md` in the project's skill, for this app alone,** above the line `<!-- From here on …`. A developer should understand from it how the tests of this app run. In this shape:

   ```markdown
   # How the tests of <app> run

   <what it does, language, framework, build tool, in one or two sentences>

   **Tests:** <where they are, which tool runs them, which setting holds the address of the app, and where they go without it>
   ```
   No values, no logins, no addresses of real systems, and nothing that stands in `environment.yaml`. If it is there already, keep what the team wrote, change what is no longer right, and name it.
8. **Make `references/tools/notes.md` anew, with commands, never by retyping:** from the tables in `prepare.md` and the language's file the lines for the tools that you propose, and from that file also the points that count for this app; nothing that it doesn't use. In bash, for example:

   ```bash
   n=.agents/skills/localhost-tests/references/tools/notes.md
   printf '%s\n' '# Notes on the tools and the language of this app' '' 'The setup copies them and replaces this file.' '' '| For: tool (licence) | Note |' '|-|-|' > $n
   grep -hF '| Web services: WireMock' "<here>/references/prepare.md" >> $n; echo >> $n
   grep -hF -e '- **Gradle:**' -e '- **App only on this computer' "<here>/references/java.md" >> $n
   ```
   In PowerShell, `Get-Content <file> -Encoding UTF8 | Where-Object { $_.Contains('<start of the line>') } | Add-Content <notes.md> -Encoding UTF8`.
9. Show every open value and tool, as Ask says, and wait. If nothing is open, say so.
10. Write the developer's answers into the files. Then tell the developer:
   - Commit the folder `.agents/skills/localhost-tests` and the start files, not the `*.old.yaml` copies. Then ask: "Run the functional tests." If an agent doesn't start building the simulations, ask: "Build the simulations and run the functional tests. Take the time you need."
   - When the app gets a new system or a new version of agent-localhost comes out, say again: "Set up agent-localhost in this project."
   - "Run the resilience tests" stands alone: it shows how the app copes when other systems fail. The agent first asks what the app should do then, and writes the answers to `references/resilience/resilience.yaml`.
   - The line is a request to the agent, not a lock. Only network rules or missing credentials really keep tests away from a real system.
   - If you stop an agent during a test run, what it started keeps running: stop it with the last stop command in the chat. If there is none, have the agent stop what it started.
