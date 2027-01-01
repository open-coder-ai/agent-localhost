<p><img src="docs/assets/cover.svg" width="100%" alt="agent-localhost cover: the question 'Do your tests need the real systems?', the languages Java, Python, Node.js and React, and two tests of practice apps. Functional test, passed: you decided that customs clears the parcel, and the test shows that the app releases it. Resilience test, not survived: you decided that the parcel company fails, and the test shows that the customer gets no refund. WireMock simulated both."></p>

# Test your app locally, in your agent's session
[![License: Apache 2.0](https://img.shields.io/badge/license-Apache%202.0-blue.svg)](LICENSE)

An app that depends on other systems, such as web services, a login server, a database or Kafka, is often tested in a shared QA system. agent-localhost is one page of instructions that lets your coding agent do it without one: it starts simulations of the systems that your app uses, points the app and the tests at them, runs the tests, and reports. It is for development only, not for CI.

**Today:** your functional and BDD tests, and [resilience tests](#run-the-resilience-tests), also known as chaos testing: how does your app cope when a web service, a database or Kafka misbehaves?

<p><picture><source media="(max-width: 600px)" srcset="docs/assets/map-narrow.svg"><img src="docs/assets/map.svg" width="100%" alt="What runs where, in an example with Java. On your computer: two kinds of tests call your real app. Functional tests are yours, such as BDD; resilience tests disturb a web service, a database or Kafka, one at a time. No file of your app or your tests is changed. Your coding agent starts a simulation for each system that the app and the tests use: WireMock for web services, mock-oauth2-server for the login server, H2 for an Oracle database, one Kafka broker, GreenMail for mail, and more, such as SOAP, gRPC, JMS, IBM MQ, Redis, MongoDB, S3, SFTP, PostgreSQL and SQL Server. Python, Node.js and React apps get tools of their own. The real systems are not used: the agent is told to stay away from them."></picture></p>

- **You decide the test data.** Before anything runs, the agent is told to list the values and tools it needs, to stop until you have answered, and only then to download the tools from your package repository.
- **No containers.** The simulations are ordinary programs, such as WireMock or a real Kafka broker.
- **No file of your app or your tests changes.** They get other addresses and made-up logins through settings. A library that a stand-in needs, such as H2's driver, is added at start.
- **Your tools come first.** The plugin names a free tool for most kinds of systems. You can replace every one.
- **No program of ours in your project.** The plugin is text. What the agent finds out, and what you decide, is kept in one folder in your project.

## How it works

<p><picture><source media="(max-width: 600px)" srcset="docs/assets/flow-narrow.svg"><img src="docs/assets/flow.svg" width="100%" alt="Flow chart. Set up, once: 1 the agent looks which systems your app and tests use and which values they need; 2 you decide: it is told to ask about each open value and tool, and to run nothing before you answer; 3 a skill written for your app, with its data, is saved in your project. Run, each time: 4 it starts one simulation for each system, with made-up logins, open only to this computer; 5 it runs your tests: functional tests, or resilience tests, which disturb one simulation at a time; 6 you get report.html with results, test data and logs, and it stops what it started. The agent is asked to work like this; it is not a lock."></picture></p>

## Set it up

1. Install the plugin in your coding agent.

   | Agent | How to install it |
   |---|---|
   | Claude Code | `/plugin marketplace add open-coder-ai/agent-localhost`<br>`/plugin install agent-localhost@agent-localhost` |
   | GitHub Copilot CLI | `copilot plugin marketplace add open-coder-ai/agent-localhost`<br>`copilot plugin install agent-localhost@agent-localhost` |
   | Codex | `codex plugin marketplace add open-coder-ai/agent-localhost`<br>`codex plugin add agent-localhost@agent-localhost` |
   | Factory Droid | `droid plugin marketplace add open-coder-ai/agent-localhost`<br>`droid plugin install agent-localhost@agent-localhost` |
   | Grok | `grok plugin install open-coder-ai/agent-localhost#plugins/agent-localhost`<br>`grok plugin enable agent-localhost` |
   | Gemini CLI | `gemini skills install https://github.com/open-coder-ai/agent-localhost.git --path plugins/agent-localhost/skills/localhost-setup` |
   | Devin CLI * | `devin plugins install open-coder-ai/agent-localhost#plugins/agent-localhost` |
   | Kimi Code * | `/plugins install https://github.com/open-coder-ai/agent-localhost/tree/main/plugins/agent-localhost` |
   | VS Code with Copilot * | Agent Customizations → Plugins → Browse → Configure Marketplaces → Add Marketplace: `open-coder-ai/agent-localhost`. Then install it under Browse |
   | Cursor *, goose *, Antigravity * | download this repository and copy its folder `plugins/agent-localhost` to `~/.cursor/plugins/local/` (Cursor), `~/.agents/plugins/` (goose) or `~/.gemini/config/plugins/` (Antigravity) |
   | any other agent, such as OpenCode, OpenHands or Cline | download this repository and copy the folders in `plugins/agent-localhost/skills` into your project's `.agents/skills` |

   Commands that start with `/` go into the agent's chat, the others into a terminal. Then start a new session. Use only one way: with a plugin and a copied folder, the agent has the skill twice.

   \* From the maker's documentation; we haven't tried it. For the others, we tried the installation on Linux: the agent lists the skill. In the last row, we tried only OpenCode. That says nothing about the setup or the tests; Droid, Grok, Gemini CLI and OpenCode have run neither yet.
2. Ask in your project: *"Set up agent-localhost in this project."*
3. Look at the changes it shows you and say yes.
4. It writes a skill for your app and its data, and asks you about every value and tool. Answer, and commit everything.

This is what your project gets, in the one folder `.agents/skills/localhost-tests`:

| File | What it is |
|---|---|
| `SKILL.md` | the rules: safety, how to ask, what to read when |
| `references/procedure.md` | how a run goes, for every kind of test. Its first part is written for your app only |
| `references/tools/` | for every kind of test: `environment.yaml` with the systems, the tools, your decisions, how to start, and what the agent learned in its runs; `notes.md` with hints on exactly these tools |
| `references/functional/` | everything for the functional tests, with their data, `functional.yaml`: every value that the simulations hold or answer |
| `references/resilience/` | everything for the resilience tests; once you ask for them, with their data, `resilience.yaml`: what gets disturbed, what your app should do then, and the time limits |
| `runs/` | the report and the logs of every run, in a folder of its own: `functional/` or `resilience/`, then date and time; git ignores them |

Outside this folder, it adds one line to `AGENTS.md`, `CLAUDE.md` or your agent's own start file: read the skill before you run such tests. If there is no start file, it creates `AGENTS.md`.

Only the person who sets it up needs the plugin. After that, everybody's agent reads the skill in the project and builds the simulations at each run, which takes time and tokens.

- **Your app gets a new system?** Ask again: *"Set up agent-localhost in this project."* Until then, the agent starts nothing and says what is missing.
- **You don't want one kind of test?** Delete its folder in `references` and its line in `SKILL.md`.
- The `.yaml` files and the first part of `procedure.md` are yours. An update replaces the rest.

## Use it

This is how you answer the agent's questions, during the setup and later:

| You say | It means |
|---|---|
| a value, or "this one is right" | confirmed |
| "take your proposal for the rest" | accepted: used, but named in every report, because nobody has confirmed it |
| "skip it" | the tests that need this value don't run |

Then ask: *"Run the functional tests."* From then on, the agent only asks about what is new. After a run, read its `report.html`: the newest folder in `runs/functional/`.

No run replaces another one. Delete those that you no longer need. The runs stay on your computer only: git ignores them, and `git clean -x` deletes them. The agent cleans the logs and can miss something, so look at a run before you share it. It is a history of your tests, no proof of compliance: an agent ran and judged them, against simulations.

If you interrupt the agent, its programs keep running: stop them with the last stop command in the chat.

To update, update the plugin in your agent or copy the folder again, start a new session, and ask again: *"Set up agent-localhost in this project."* Your decisions stay.

Did you try it in a project of your own? [Tell us how it went](https://github.com/open-coder-ai/agent-localhost/issues/new?template=tried-it.yml), also if everything worked.

## Run the resilience tests

Functional tests show that your app works when everything around it works. Resilience tests show what it does when something doesn't. The two stand alone: ask *"Run the functional tests."*, *"Run the resilience tests."* or *"Run both."* Your project needs no functional tests for the resilience tests.

1. The agent reads your code and proposes the three situations that would do the most harm to your app, and what the app should do then. It also lists everything else that can go wrong for what your app does, and says what we have never tried. **You choose by number; before that, it is told to disturb nothing.** Your answers are kept in `resilience.yaml`, and every later run uses them again.

   The time limits are in there too: how long your app waits for each system, and how long its caller waits. The agent takes what is fixed in your app. For a value that is set only when the app is deployed, it proposes one (30 seconds if it finds nothing) and asks you. Then it starts the app with your value for these tests. To try a stricter one, change the number:

   ```yaml
   limits:
     card company, one try: {value: 30 s, setting: cards.timeout, from: default, confirmed: yes}
   ```
2. It disturbs one simulation at a time, never a real system, and counts before and after: such as payments, messages and records.
3. The report starts with the result, then says what to repair, the worst first: what happened, where in the code, and the logs that prove it. The details are folded.

Which tests run next time stands in `resilience.yaml`; commit it, and everybody in the team runs the same ones. This is how to read it:

```yaml
limits:                       # how long may it take?
  card company, one try: {value: 9 s, setting: cards.timeout, from: developer, confirmed: yes}
  answer to the caller: {value: 30 s, from: developer, confirmed: yes}
resilience:                   # these tests run every time
  - situation: T1 the second fails after the first said yes
    case: "An order is paid; then the parcel company fails"      # what happens
    expected: "the caller gets an error, and the money is given back"   # what your app should do
    count: "payments, refunds and shipments for the order"      # the proof
    ids: orders QA-O-1011 to QA-O-1079                           # made-up numbers
    data:                     # the test data, the same in every run
      sent: item cup, 890 cents, to Harbour Street 1
      before: nothing
      simulations answer: "card company: PAID, refund REFUNDED; parcel company: a shipment"
    confirmed: yes            # you have decided it
also fits:                    # not chosen: these don't run
  - "W5 it is slow · C1 the same request comes twice"
```

`from` says where a value comes from: `developer` is you, a file name is your app. Change a value or a sentence yourself, or tell the agent. If `data` is missing, the agent chooses it, writes it down and names it in the report. Only made-up values belong there.

| You say | What happens |
|---|---|
| "Run the resilience tests." | every situation under `resilience` runs again, without a question |
| "Also run W5." | W5 moves from `also fits` to `resilience` and stays there, once you have said what your app should do |
| "What else fits?" | the agent shows the full list |
| "Skip T1." | T1 stays in the file, but doesn't run |

| Where | What goes wrong |
|---|---|
| Web service that your app calls | fails once; says "come back later"; answers something else; refuses the app's token; is slow; does the work, but the answer is lost; is down |
| Two systems in one case | the second fails after the first said yes; your app's circuit breaker is open when the second step comes |
| SQL database (PostgreSQL, or H2 in place of Oracle and SQL Server) | the connection breaks while saving; somebody else has the row; it is away |
| Whoever calls your app | the same request comes twice |
| Kafka, your app reads | a message comes twice; a message can't be read; the app dies after the work; the work for a message fails for a while |
| Kafka, your app sends | the topic refuses the message; Kafka is away |

Your app has survived if nothing is lost, done twice or let through without a check, the caller is told the truth in time, and the app recovers by itself.

While writing it, we tried this with six small apps, five in Java and one in Python, and versions of them with faults that no functional test finds, with Claude Code on Linux and a small model. Up to 0.4.1, the agent judged rightly in all 61 situations of 20 runs whether the app had survived. While we wrote the time limits of 0.5.0, drafts led it to wrong verdicts in three runs; with the final text, all 8 situations of 5 runs were right. Drafts of 0.6.0 missed a lost message once and left names out of the list; in the last nine runs, all 23 situations were right (13 of them with the text just before the last small changes). With an open circuit breaker, 0.6.0 said "survived" in two runs although a customer had paid for nothing, and named that only as a suspicion; with 0.7.0, all 7 situations of 5 runs were right. Six were real faults in apps of ours, not planted ones: three of them wait without a limit when somebody else has the row, and one loses stock when two messages for the same item arrive at once. A run took 2 to 48 minutes. Copilot on Windows ran 0.6.0 once: it showed the list, asked for the time limits, and both verdicts were right, but it gave several orders the same payment number. With a draft of 0.8.0 each order had its own. An app that gives back the wrong payment then "survived" in the first of two runs, although the log showed the mistake, and did not in the second. So the agent now has to write the numbers from the log side by side. With the next draft, Copilot found the mistake in both runs, but called the first one "can't tell", because it repeated the test without an order before it; the text now says how to repeat. Not tried: other agents, macOS, apps in Node.js, and large apps.

Not covered yet: other databases such as MariaDB or MongoDB, queues other than Kafka, many requests at once, and misuse on purpose. It is no security test, and it says nothing about speed.

## What it covers

The stand-ins are ordinary programs; none of them needs a container. Those for Java apps need Java 17 or newer on the computer. Those for Node.js, React and Python apps need no Java, except those marked *; most come in the app's own language.

The last two columns say where a coding agent built the simulation from the page by itself and the functional tests of a practice app passed against it. "Linux" is Claude Code in the cloud, "Windows" mostly Copilot, "Devin" its cloud machine, a VM. "With help" means that a person had to step in. "Inside a container" means that the app, the tests and all stand-ins ran together in one Docker container, started by Claude Code. These were small apps, some with earlier versions of the page. Not tried: macOS and large apps. A recent page has been tried on Windows with Copilot and one small Java app: all 6 tests passed in one run. With an earlier version, one of the 6 failed on a fault in the agent's login simulation, not in the app; the page now says how to avoid it.

### Java

Spring Boot apps, built with Gradle or Maven, and a WAR without Spring.

| Your app uses | Stand-in, without a container | Ran directly on | Ran inside a container |
|---|---|---|---|
| Web services (REST) | WireMock | Linux, Windows, Devin | `eclipse-temurin:17-jdk` |
| Web services (SOAP) | WireMock | Linux | `eclipse-temurin:17-jdk` |
| Web services (gRPC) | GrpcMock | Linux | `eclipse-temurin:17-jdk` |
| Login service that gets a name and password | WireMock | Linux | `eclipse-temurin:17-jdk` |
| OAuth 2, OpenID Connect between services | mock-oauth2-server | Linux, Windows, Devin | `eclipse-temurin:17-jdk` |
| Kafka | Kafka itself, one broker | Linux, Windows with help | `eclipse-temurin:17-jdk` |
| JMS | ActiveMQ Artemis | Linux, Windows with help | `eclipse-temurin:17-jdk` |
| IBM MQ through IBM's Spring starter | ActiveMQ Artemis | Linux | `eclipse-temurin:17-jdk` |
| Redis | jedis-mock | Linux, Windows with help | `eclipse-temurin:17-jdk` |
| MongoDB | mongo-java-server | Linux, Windows with help | `eclipse-temurin:17-jdk` |
| Oracle | H2 in Oracle mode | Linux, Windows with help | `eclipse-temurin:17-jdk` |
| PostgreSQL | H2 in PostgreSQL mode | Linux, Windows with help | `eclipse-temurin:17-jdk` |
| | embedded PostgreSQL | not tried | not tried |
| YugabyteDB | embedded PostgreSQL 15 | Linux | `eclipse-temurin:17-jdk` |
| SQL Server | H2 in SQL Server mode | Linux | `eclipse-temurin:17-jdk` |
| MariaDB, MySQL | MariaDB4j | not tried | not tried |
| S3 | S3Proxy | Linux, Windows with help | `eclipse-temurin:17-jdk` |
| SFTP | Apache MINA SSHD | Linux | `eclipse-temurin:17-jdk` |
| Mail (SMTP, IMAP) | GreenMail | Linux, Windows with help | `eclipse-temurin:17-jdk` |
| A Tomcat that runs the app as a WAR | Tomcat itself | Linux | `eclipse-temurin:17-jdk` |
| A JBoss that runs the app as a WAR | WildFly | Linux | `eclipse-temurin:17-jdk` |

### Python

| Your app uses | Stand-in, without a container | Ran directly on | Ran inside a container |
|---|---|---|---|
| Web services (REST) | a small server that the agent writes | Linux | `python:3.13` |
| Redis | fakeredis | Linux, Windows | `python:3.13` |
| PostgreSQL | postgresql-binaries, PostgreSQL itself (first released in July 2026, one maintainer; needs Python 3.12) | Linux | `python:3.13` |
| Login between services (OAuth 2) | a small server that the agent writes, with joserfc | Linux | `python:3.13` |
| Amazon S3 | moto | Linux | `python:3.13` |
| Mail (SMTP, IMAP) | aiosmtpd, with pymap if the tests read the mail | Linux | `python:3.13` |
| Kafka | Kafka itself*, one broker | Linux | not tried |
| Mail (SMTP, IMAP) | Mailpit | Linux | not tried |
| | GreenMail*, for simple cases | tried, too simple for our test app | not tried |

Kafka, Mailpit and GreenMail were tried with earlier versions of the page.

### Node.js and React

| Your app uses | Stand-in, without a container | Ran directly on | Ran inside a container |
|---|---|---|---|
| Web services (REST), from a server or from the browser | a small server that the agent writes | Linux | `node:22`, `mcr.microsoft.com/playwright` |
| Login in the browser (OpenID Connect) | oidc-provider, with a small login page | Linux | `mcr.microsoft.com/playwright` |
| | mock-oauth2-server*, only if your project names it: its login page has no password | Linux | not tried |
| A Java backend and a web app in one project | both run for real, with one oidc-provider for the login of both | Linux | not tried |
| PostgreSQL | embedded-postgres | Linux | `node:22` |
| Redis | valkey-wasm (first released in July 2026, one maintainer) | Linux | `node:22` |
| Kafka | kafka-platform (first released in December 2026, one maintainer) | Linux | `node:22` |

The web app was tested with Playwright in Chromium, the server with Vitest. The Java tools (WireMock, Kafka itself) also ran with these apps.

### Anything else

The agent looks for a tool, proposes it, and asks you before it downloads anything. IBM MQ without the Spring starter, and Oracle in apps that aren't written in Java, have no stand-in here yet. A login with SAML and RabbitMQ aren't there either.

## Good to know

- **It is a request to the agent, not a lock.** What really keeps an agent away from a real system is set by you or your company, not by the agent:
  - **No logins for other systems in the project or within the agent's reach.** In our trials no agent used one that lay around, but small models opened the file, and what an agent reads goes to its model.
  - **The agent's own sandbox, with the network closed** while the tests run. Codex, Copilot, Cursor and Claude Code have one; what it can do differs by agent and operating system, so check it before you rely on it.
  - **No open VPN and no tunnel** to a real system.
  - **Network rules of the company** that don't let this computer through.
- **Take a strong model for the first run.** In our trials, small models overlooked values that they should have asked about, and with an earlier version of the page, one marked its own guesses as confirmed.
- **Look for missing questions, too.** If you know a value that the agent didn't ask about, tell it.
- **Some agents ask before they write into `.agents`,** and Codex protects this folder. Allow it. If your agent answers its own questions (such as Copilot's Autopilot), switch that off for the first run.
- **A simulation is not the real system.** H2 is not Oracle, and ActiveMQ Artemis is not IBM MQ.

## Related tools

Also from [open-coder-ai](https://github.com/open-coder-ai), for working with coding agents:

- [chock](https://github.com/open-coder-ai/chock) blocks an agent's known wrong moves, such as committing a secret, before they land.
- [Code manifest](https://github.com/open-coder-ai/code-manifest) explains in plain English what a change does.
- [session-verdict](https://github.com/open-coder-ai/session-verdict) checks whether the agent really did what it said.
- [context-report](https://github.com/open-coder-ai/context-report) finds what is broken in an agent plugin and tells you the fix.

## Contributing

The most useful contribution needs no code: [tell us how it went](https://github.com/open-coder-ai/agent-localhost/issues/new?template=tried-it.yml) in your project. For changes, see [CONTRIBUTING.md](CONTRIBUTING.md).

## Security

See [SECURITY.md](SECURITY.md) for what the page can't enforce and how to report a vulnerability.

## License

Apache License 2.0, see [LICENSE](LICENSE). The tools that the page names have their own licences.
