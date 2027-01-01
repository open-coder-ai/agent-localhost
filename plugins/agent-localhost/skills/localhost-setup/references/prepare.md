# Prepare

Don't run these tests during the setup: they may reach a real system.

Find every system that app and tests use.
Write two files in the project's skill `.agents/skills/localhost-tests` now, or complete them: `environment.yaml` beside its `SKILL.md`, and `references/functional/functional.yaml`. If no test needs another system, or the team removed the functional tests from the skill, leave `functional.yaml` out, and write `environment.yaml` from the app's code, for the resilience tests. **Put no script or program into the project, not even next to these files.**

Other agents and people use them too, so keep exactly these shapes, with no other keys. If a file has another shape, change it to this one and keep its content and marks.

`environment.yaml`: the tools, the systems that they stand in for, and how to start app and tests.

```yaml
tools:
  WireMock:
    version: the one you looked up
    licence: Apache 2.0
    source: Maven Central, org.wiremock:wiremock-standalone
    confirmed: no
systems:
  weather service:
    tool: WireMock
    used by: app and tests
    redirect: WEATHER_URL
    must do:
      - "answer GET /stations/{name} with the wind"
    traps:
      - "the app tries three times in all if a 503 comes"  # none known: traps: []
start:
  app: "python app.py"
  tests: "python -m pytest features"
```

`functional.yaml`, for the functional tests only: all that simulations hold or answer, and assumptions. Each kind of test has a file of its own, named after it, and never writes into another kind's; `environment.yaml` is for all. One entry per single value (number with unit), never one mark for a block; a record that lives in several systems is a block of such entries.

```yaml
wind at station north:
  value: 12 km/h
  from: expected result in weather.feature
  confirmed: no
wind at station south:
  value: 30 km/h
  from: my guess
  confirmed: no
keeper QA-K-EVA: # one record in several systems: one block, still one mark per value
  status (staff database):
    value: active
    from: my guess
    confirmed: no
  station (station service, found by keeper ID):
    value: north
    from: StationClient.java
    confirmed: no
```

- List what the simulated systems hold or answer, refusals too, not what the app itself answers: that is what the tests check. Propose what the refusing system itself would answer (such as 403), not what the app makes of it.
- Go through every test and look for values that it needs but no file names, such as the price of an item whose payment is declined. Propose one, with `from: my guess`. Also list values that a test only reads and compares, such as the standard price after a price list is restored: restoring is not setting.
- **Records that the app or a test reads, but no test creates, may exist in QA already. Never look there.** Look at the project's own seed scripts, the tests, the code and the schema, follow the links (IDs, keys), and propose the smallest set of records that fits together, one block per record, without data of real people, also not from seed scripts. Where a record can have several linked ones (accounts, cards), give two to one record for which no test expects exactly one, so that a test fails if the app takes the wrong one. Ask about a link only if neither tests nor code say how records in two systems belong together. Write a date that must lie before or after today as `today - 20 days`; the simulation works it out when it starts. If a setup service must share its data with other simulations and no agreed tool can do that, propose a small program of your own now, as a tool.
- A tool is one entry with one `confirmed`, also if it stands in for several systems. A program of your own that the developer asks for or allows is a tool too: list it under `tools` with `version: none`, `licence: none`, `source: own program, outside the project`.
- No marks for ports, folders, licences or start commands (no `port_confirmed`), and no entries for values that tests set themselves.
- A setting of the app that only one kind of test needs, such as a made-up time limit, goes into that kind's file, with the setting in the entry's name (`time limit for the bank (BANK_TIMEOUT)`), not under `start`, which every kind reads.
- Valid YAML: put text that contains a colon in quotes, and load the file to check (later, if no loader is installed).
- **Every new entry gets `confirmed: no`, without exception,** also for what stands in a test or the code; entries that are there keep their marks. Only a developer's answer changes them. For a value that the developer gave, or says they changed in the file, `from` says `developer` and `confirmed` is `yes`. For an accepted value, `from` stays as it was.

Tools: take those in `environment.yaml` (developers may change any), else what the team has (installed programs, build files), else those that the file on the app's language names, else the table under Tools: for Node.js, web and Python apps only if this computer has Java, else ask. For a system that a Java app uses too, take the table under Tools; but if the project's web app logs people in in the browser, take the login of the Node.js part, for the backend too.

- A tool must know every command and feature that the app uses; its data only has to cover the tests.
- Look up versions in the package repository, never from memory. For a new tool, propose the newest release that runs on the Java, Python or Node.js that will run it: no beta, milestone or release candidate, even if the repository calls that the release. If it doesn't answer, write `version: not looked up` and go on; don't search elsewhere. Always write the full version (3.13.3, not 3), and after a run the one that you used.
- If a developer names a tool, look up its version, licence and source yourself.

## Tools

| For: tool (licence) | Note |
|-|-|
| Web services: WireMock 3 (Apache 2.0) | The jar `wiremock-standalone`, not `wiremock`: `java -jar` (main class `wiremock.Run`) with `--bind-address 127.0.0.1`. It doesn't remember what is sent to it: use scenarios with the values that the tests set; what was sent changes the state, not the number of calls. Creates folders where it starts: give it a `--root-dir` outside the project. `jsonBody` sends no `Content-Type`: add `application/json`, or the app may not read it |
| SOAP: WireMock 3 (Apache 2.0) | Match the request with the WSDL's namespaces (`matchesXPath` with `xPathNamespaces`), never with `local-name()`: else the simulation accepts what the real service refuses |
| gRPC: GrpcMock* (`org.grpcmock:grpcmock-core`, Apache 2.0) | Start it with `grpcMock(NettyServerBuilder.forAddress(new InetSocketAddress("127.0.0.1", port)))`: else it listens on all networks. Name in each stub the metadata (`withHeader`) and the request (`withRequest`) that it expects: else it accepts everything. It then also refuses fields that a real server would ignore: report that, don't change the app. Generate its classes outside the project from the service's own `.proto`; if there is only the app's copy, say in the report that a mistake in it stays unseen. If `protoc` is blocked, stop and ask |
| OAuth 2/OpenID Connect without browser login: mock-oauth2-server (MIT) | Write no program for it, even if `environment.yaml` lists a launcher. Run its class `no.nav.security.mock.oauth2.StandaloneMockOAuth2ServerKt` with all its jars, `SERVER_HOSTNAME=127.0.0.1` (else it listens on all networks), a free `SERVER_PORT` and `JSON_CONFIG_PATH`, a file like `{"tokenCallbacks":[{"issuerId":"abc","tokenExpiry":3600,"requestMappings":[{"requestParam":"client_id","match":"<client>","claims":{"sub":"…","aud":["…"],"roles":["…"]}}]}]}` with one mapping per client. `issuerId` is the whole path of the token address before `/token` (for a bare `/token`: `token`); if it is wrong, these claims are silently missing. Claims are test data (`functional.yaml`). Expired token: `iat` and `exp` in the past; another issuer: a claim `"iss":"http://other.example.test"` in the same entry, with the same key; no second `issuerId`, unless the tests ask another token address: its claims would be silently missing. Before the tests, check one token's claims for every client, `iss` too, without printing the token. To log its requests, add `slf4j-simple` (needs no decision) and `-Dorg.slf4j.simpleLogger.defaultLogLevel=debug`. It accepts any secret and any password: say so in the report; if a test expects a wrong one to be refused, ask. Never switch off the app's token checks |
| Login service that the app sends a name and password to, or asks whether a token is valid: WireMock 3 (Apache 2.0) | Not mock-oauth2-server: it accepts any password, and a revoked token stays valid. One stub per user and answer that the tests need (right, wrong password, locked, second factor, token no longer active), with the fields that the app reads, and `exp`. The HTTP status of each refusal is a value of its own (a real service may say "locked" with 200): propose it. Passwords and tokens that no test states don't go into `functional.yaml`: make up your own and set them for tests and simulation. Check client name, client secret and password in the request. Set every address of the login service, also those for checking and revoking tokens |
| Kafka: its own broker (Apache 2.0) | weak on Windows |
| JMS: ActiveMQ Artemis (Apache 2.0) | not for IBM's client |
| Mail: GreenMail (Apache 2.0) | can't refuse addresses or keep all mail in one mailbox; Mailpit can (MIT, GitHub: ask; POP3: 100 mails) |
| PostgreSQL: zonky embedded-postgres* (Apache 2.0) | unpacks programs that Windows or company rules may block: then stop and ask. For Java apps see also H2 below |
| MariaDB, MySQL: MariaDB4j* (Apache 2.0) | ask: server licence differs |
| S3: S3Proxy (Apache 2.0) | `jclouds.provider=transient` keeps all in memory |
| SFTP: Apache MINA SSHD* (`org.apache.sshd:sshd-core` and `sshd-sftp`, Apache 2.0) | Three settings: SFTP version 3, as most real servers have (`SftpModuleProperties.SFTP_VERSION`); a UTF-8 locale; for a Java app an empty folder as `user.home`, else the developer's own key logs in. Give the app's setting for known hosts a file with the stand-in's key (`[127.0.0.1]:<port> <type> <key>`); never allow unknown keys; if there is no such setting, ask. If the tests check what others see of an upload, keep what the file holds at the moment when its final name appears (`SftpEventListener`; opened for writing: still nothing; renamed: the whole file) and don't update it later; never look into the folder again and again: else a broken app passes, and a right one fails now and then. If no test checks it, look in the stand-in's log whether files are uploaded straight under their final name, and report that |
| MongoDB: mongo-java-server* (BSD 3) | no transactions |
| Redis: jedis-mock* (Apache 2.0) | without all dependencies, EVAL fails silently; for `127.0.0.1` only: `newRedisServer(port, InetAddress)` |
| IBM MQ, Oracle: only as the part on the language says | else ask |

Unless noted: needs Java 17 or newer, comes from Maven Central, works for apps in any language over the network. If the project itself uses neither Maven nor Gradle, fetch the jars with an installed one and its repositories. If this computer has no such Java or neither of the two, say so and ask. *Library: write a small start program outside the project.
