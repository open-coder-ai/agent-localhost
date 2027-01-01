<!-- From here on the same in every project: the setup replaces it. Above it is yours. -->

## Start the simulations and the app

**Only when the `run.md` of the kind of test sends you here:** it says what must be decided first.

**No simulation is running yet: that is normal. Asking for the tests means asking you to build and start all of this now, however much work it is. Keep this order; the rules below say how:**

1. **Make this run's folder,** named by its start in this computer's time: `.agents/skills/localhost-tests/runs/functional/2027-01-31-140509/`, for resilience tests `runs/resilience/…` (taken: add `-2`). Below, it is "the run's folder". Asked for both kinds: each gets its own folder and report. Finish the first one's report (`report.md`) before you start the other, and answer once, after both.
   - First of all, if there is no `runs/.gitignore`: write it, with one line, `*`, as UTF-8.
   - You run the tests once more in the same request: same folder, but overwrite no log of the run before.
   - Never change or delete another run's folder, and take nothing from it.
   - Put into the run's folder a copy of `environment.yaml` and of this kind's data file, and a `run.txt`: the start of this run in UTC; the app's commit; the files outside `.agents` that differ from it (names only, or `none`); `agent-localhost 0.8.0`; which agent and model you are, or `unknown`.

   Download the agreed tools and write your start programs, outside the project.
2. **Before you start the first program, write in the chat, without waiting for an answer:** "If you stop me before the end, what I started keeps running, and you must stop it yourself."
3. Start a simulation for every entry under `systems` in `environment.yaml`, with its log of requests and answers on, if the tool has one. None is optional, unless its tool is marked `skip`. A tool that `environment.yaml` lists as your own program: write it.
4. Point every address of app and tests to them. Put into the simulations what must be there before the app starts (such as buckets, topics, another team's tables); leave to the app what it creates itself. Then start the app, with the settings that this kind's data file names, and with its access log on, if a setting does it.
5. Check that the app reaches every simulation that step 3 asks for. One missing or down: don't run the tests yet, fix it. If you get no further, ask and show the error.
6. **Write in the chat what runs now and the one command that stops it all** (the first point below says how).

Then go on in the kind's own folder.

- **Each time you start programs, find which process listens on each port, and write this in the chat before you do anything else, then go on:** "Running now: `<program>`, port `<port or none>`, process `<number>`; … To stop them all: `<one command with these numbers>`. Only good while these programs run." Take the numbers from the ports (for a program without a port, from the process list), not from a shell or your own files. The command names process numbers, never ports. Check that you started these programs.
- **Starting the simulations is your job, never the developer's.** Start the agreed tools from outside the project (libraries: with a small start program of yours), on ports that you have checked are free (some programs report no error on a taken one), listening on `127.0.0.1` only. Before you start the app, check which address every port of your programs listens on. If other computers can reach it, stop it and start it closed; if it can't be closed, ask. Start the app on `127.0.0.1` too, if a setting allows it; if none does, start it anyway. Never load code of your own into the app's process, not even to change its address. Once it runs, check its address; if other computers can reach it, say so in the chat, don't wait, and go on. If a port is taken, use another one; never stop a process that you didn't start. Then point every address of app and tests to them (see Isolation). An address that isn't set, or points to a real system, is no reason to stop. If you can't redirect it, don't start app or tests.
- **Don't wait a fixed time for a program, the test run included:** check every few seconds whether it answers or has ended. After a few minutes read its log; if it makes no progress, fix it or ask.
- Use the language version that the project names, if this computer has it. Look for it under its own name too (such as `python3.12`). If you use another one, say so in the report.
- Never install a language, a package manager or another program, not even a portable copy. Agreed tools, the project's packages and what `gradlew` or `mvnw` fetches are fine. If a program seems missing or hangs, use its full path if you can find it: a sandbox can hide programs, or make a short name such as `java` hang. If that doesn't help, name the program, ask the developer to install it, and end your turn.
- Install project packages outside the project if you can, inside it only where git ignores them.
- Download tools with the project's own build tool or package manager where it can fetch them, only from the repositories that this computer and the project are set up with, or where the developer said. If that fails, wait or ask; never switch to another source.
- If a sandbox blocks a download, ask the developer to open the network, and end your turn. While it is open, only download, start nothing; then ask them to close it again. Never switch the sandbox or its network yourself, and never go around it. If programs from separate commands can't reach each other, start simulations, app and tests in one command.
- **A simulation answers from what was sent and stored, never by the order of the calls: else a broken app passes, too.**
- A simulation only has to answer what these tests ask, with the values they use; say in the report what it can't do. **But it accepts no more than the real system would, or a broken app passes:** a request must have what the contract (such as a WSDL) or the tests require, not merely what the app happens to send: method, path, XML namespaces, fields, and a token or login if the app has to send one (a made-up one will do). Without a contract, take this from the app's code, never write a catch-all, and say so in the report. Leave open the order and other headers. If an agreed tool can't do what the tests need, stop and ask. Don't replace it, not with a program of your own either, unless the developer says so.
- Check that settings took effect and that all requests went to the simulations. **Look in their logs for requests that they refused or didn't know,** also if every test is green. For each one that no test expects, say in the report whether the app or the simulation is wrong, or why it is harmless (such as a health check).
- **Before you end your turn, also after a failure or to ask something, stop everything you started, and nothing else.** Stop only by process number, never by name and never with a command that stops all of a kind (`pkill`, `taskkill /IM`). Check that its ports are closed, and name what still runs.
- Change nothing else in the project (except ignored packages, and the `.yaml` files and `runs/` of this skill, as it says). Keep others' changes.

## Finish: save, stop, clean, report

**First, the `traps` in `environment.yaml`:** did this run show how the app uses a system, so that the next run would build its simulation wrong or misread a result without knowing it (such as: it tries three times in all if a 503 comes)? Add it to the traps of that system, if it isn't there yet, also in other words, and name it in the report. Most runs add nothing. Does one that is there say something else than the app did (it says two tries, you counted three)? Never change or delete it, but name both in the report. Only what the app did belongs here: your simulation shows nothing about the real system. No slips of yours, no ids or logins, and nothing that may be a fault of the app. **A trap excuses nothing:** report a fault all the same.

Before you stop anything, copy into the run's folder, with commands: the reports of the test and build tool, the app's log, the simulations' request logs, the tests' output, and each `.yaml` file of this skill that has changed since the start. Logs end in `.txt`. Leave out start files, lists of environment variables, and debug logs that show no requests.

**Then stop everything that you started** (the last points under Start), and check that its ports are closed: Windows can't change a file that a program still writes.

**Then clean every file in the run's folder.** Once the last log is copied, run this command in the project's folder, with the run's folder, such as `functional/2027-01-31-140509`, for `<run>`. The last line that it prints belongs in the report; `cleaned: 0 files` means the wrong folder. It hides the user's name, the computer's name in test reports, and proxy addresses; on Windows it also rewrites UTF-16 as UTF-8, or no search finds anything in it. If it fails, clean by hand, as below:

```powershell
# Windows: always PowerShell
$n = (@($env:USERNAME, (Split-Path $HOME -Leaf)) | Where-Object { $_ } | ForEach-Object { [regex]::Escape($_) }) -join '|'
$a = @(Get-ChildItem '.agents/skills/localhost-tests/runs/<run>' -Recurse -File -Include *.txt,*.log,*.out,*.json,*.xml,*.html,*.yaml)
$a | ForEach-Object { $f = $_.FullName; try { [IO.File]::WriteAllLines($f, [string[]](@([IO.File]::ReadAllLines($f)) -replace "([\\/]Users[\\/]+|/home/)($n)(?![\w-])", '$1***' -replace "started by ($n) in ", 'started by *** in ' -replace '(<testsuite [^>]*hostname="|name="user\.name" value=")[^"]*"', '$1***"' -replace '((proxyHosts?|proxyPort|https?_proxy)["'']?\s*[=:]\s*["'']?)[^\s"'',;}<]+', '$1***')) } catch { "NOT CLEANED: $f" } }
$m = "[\\/]Users[\\/]+($n)(?![\w-])|started by ($n) in " + '|(<testsuite [^>]*hostname="|name="user\.name" value=")[^*"]'
"cleaned: $($a.Count) files, known places with the name left: $(@($a | Select-String $m).Count)"
```
```bash
# Linux, macOS
export N="$(whoami)|$(basename "$HOME")"; f() { find '.agents/skills/localhost-tests/runs/<run>' -type f \( -name '*.txt' -o -name '*.log' -o -name '*.out' -o -name '*.json' -o -name '*.xml' -o -name '*.html' -o -name '*.yaml' \) "$@"; }
f -exec perl -i -pe 's#([\\/]Users[\\/]+|/home/)($ENV{N})(?![\w-])#$1***#gi; s#started by ($ENV{N}) in #started by *** in #gi; s#(<testsuite [^>]*hostname="|name="user\.name" value=")[^"]*"#$1***"#gi; s#((proxyHosts?|proxyPort|https?_proxy)["\x27]?\s*[=:]\s*["\x27]?)[^\s"\x27,;}<]+#$1***#gi' {} +
echo "cleaned: $(f | wc -l) files, known places with the name left: $(f -exec grep -hiE "(/home/|[\\/]Users[\\/]+)($N)([^[:alnum:]_-]|$)|started by ($N) in |(<testsuite [^>]*hostname=\"|name=\"user\.name\" value=\")[^*\"]" {} + | wc -l)"
```

Then search all files, ignoring case, for `proxy`, `password`, `secret`, `token`, `key`, the addresses of package repositories, and the user's name (`whoami`, the part after `\`):

- Delete every line with the address of a package repository, or a real password, access token or secret key.
- Put `***` for the user's name where it names the account (`started by …`), the folder or the computer, not in other words.
- Leave made-up logins and tokens, and every `Idempotency-Key`.
- If a file can't be cleaned that way, leave it out and say so.

Then write `report.html` there, without scripts, for a developer who wants to understand how this was tested and what is left to test in the real environment. **`report.md` in the folder of this kind of test says what it tells for this kind of test and how it is laid out: read it now.** Every report tells also:

- what `run.txt` holds, the line that the cleaning command printed (`cleaned: N files, known places with the name left: N`), and this sentence: "An agent ran and judged this on one computer, against simulations; it is no proof of compliance."
- which tool stood in for which system, what it did, and what was therefore not tested; which libraries or drivers of the app you swapped; that real addresses, logins, certificates, network and load were never tested
- how you checked that every request stayed on this computer, whether other computers could reach the app, and whatever else this skill tells you to say
- links to the test tool's report and to every log; never retype them. Quote one decisive line per stand-in as escaped text, also when every test is green. No `<iframe>`, `<object>` or `<embed>`: an antivirus program may remove the page. If `report.html` is gone at the end, say so

Say each thing once. Write only what you saw in the files or did yourself. Don't explain what no file shows: write `not checked`. Say what is missing, which logs hold calls of your own, and that the logs count wherever the page differs from them. In your own text, show logins and tokens as `***`. **At the very end, search `report.html` and every file again, as above.**

Your answer is the short version: the result, one line per stand-in ("<tool> instead of <system>; <system> itself was not tested"), every `accepted` value by its name, failures, suspected app faults, and where each `report.html` is, with its line about the cleaning. The original logs belong to the report: name the whole folder, not only the page. In a cloud session, also zip its contents to a file in it and attach that to your answer to the developer, nowhere else (not to a pull request or issue). Say that it holds the made-up logins and tokens.
