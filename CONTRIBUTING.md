# Contributing

Thanks for helping. Did you try it? [Tell us how it went](https://github.com/open-coder-ai/agent-localhost/issues/new?template=tried-it.yml): that helps most, and it needs no code.

## Where things are

In `plugins/agent-localhost/skills/localhost-setup`, `SKILL.md` sets a project up. The folder `references` is for the setup only: what to prepare, the tools, and one file per language. The folder `assets/localhost-tests` is what every project gets, word for word, and laid out the same: `main.md` becomes its `SKILL.md`, `references/procedure.md` is what every kind of test needs (start, finish), and `references` has a folder for each kind with everything of its own. The setup then writes the first part of `procedure.md` for the app, and copies into `references/tools/notes.md` only the lines on the tools that it uses. `plugins/agent-localhost/skills/resilience-tests` only points to the project's skill.

Another kind of test needs a folder in `assets/localhost-tests/references`, a line in `main.md`, and its name in the copy commands. The other files only tell each coding agent where to find the skill.

## What stays as it is

- Keep it simple. Plain prose first; code only if prose can't do it. Don't add what an agent can do by itself.
- The developers write and approve the tests. The agent only simulates the other systems and runs the tests.
- A project holds instructions and data, never scripts.
- Only simulations. The page never sends an agent to a real system.
- No containers. Development only, never in CI. The app and its tests are not changed.
- Libraries come only through the ways that a company has set up.
- What the team already has comes first, and developers can change every tool.
- Each language gets tools of its own: Java apps need Java 17 or newer; Node.js, React and Python apps need no Java. A Java tool for them only where their language has none, or as the other choice.
- Nothing runs before a developer has decided on every value and tool. They can confirm, accept or skip.
- Functional tests and resilience tests stand alone: neither starts the other, unless the developer asks for both. The situations come from the skill, what the app should do then from the developer.

## Pull requests

- Sign off your commits (`git commit -s`), as in every repository of [open-coder-ai](https://github.com/open-coder-ai/.github/blob/main/CONTRIBUTING.md). No links to private sessions.
- Try a new wording in fresh agent sessions, and say in the pull request which agent, which system and how many runs. Many of the rules are there because an agent did it wrong without them.
- A new situation needs its row, its name and number in `propose.md` (step 5 counts them), and trials with an app that copes and with the same app and a planted fault.
- Say only what was seen working. The README marks what comes from a maker's documentation.
- No names of people, companies or machines from your work, and no logins.
- Each feature has a branch of its own, such as `feature/resilience-tests`, and stays there until it is tested. `main` holds only released versions: when a feature is ready, raise the version in every manifest and in `assets/localhost-tests/references/procedure.md` (Start, step 1), add it to `CHANGELOG.md`, bring the documents up to date, and merge. There are no tags: the version in the manifests is the only one.
- **The documents change with the code, in the same pull request:** the README (text, tables, pictures, what was tried and what wasn't), `CHANGELOG.md`, `SECURITY.md`, this page, the issue form, and the description in every manifest. Say in the pull request which ones you checked.
- One plugin folder serves every agent, because it is only text. `plugin.json` follows the open Agent Plugins format, for Copilot, VS Code, goose and Antigravity; keep its `$schema` at 1.0.0, which VS Code expects. The other agents have a manifest of their own. After a change there, install the plugin in each agent's program with an empty profile.
- The pictures in the README are drawn by a script: edit `cover.json`, `map.json` or `flow.json` in `docs/assets`, then run `node docs/assets/render.mjs cover` (or `map`, `flow`). Change the description in the README too.
