# Finish: save, stop, clean, report

**First, the `traps` in `environment.yaml`:** did this run show how the app uses a system, so that the next run would build its simulation wrong or misread a result without knowing it (such as: it tries three times in all if a 503 comes)? Add it to the traps of that system, if it isn't there yet, also in other words, and name it in the report. Most runs add nothing. Does one that is there say something else than the app did (it says two tries, you counted three)? Never change or delete it, but name both in the report. Only what the app did belongs here: your simulation shows nothing about the real system. No slips of yours, no ids or logins, and nothing that may be a fault of the app. **A trap excuses nothing:** report a fault all the same.

Before you stop anything, copy into the run's folder, with commands: the reports of the test and build tool, the app's log, the simulations' request logs, the tests' output, and each `.yaml` file of this skill that has changed since the start. Logs end in `.txt`. Leave out start files, lists of environment variables, and debug logs that show no requests.

**Then stop everything that you started** (`simulations.md`, last points), and check that its ports are closed: Windows can't change a file that a program still writes.

**Then clean every file in the run's folder.** Once the last log is copied, run this command in the project's folder, with the run's folder, such as `functional/2027-01-31-140509`, for `<run>`. The last line that it prints belongs in the report; `cleaned: 0 files` means the wrong folder. It hides the user's name and proxy addresses; on Windows it also rewrites UTF-16 as UTF-8, or no search finds anything in it. If it fails, clean by hand, as below:

```powershell
# Windows: always PowerShell
$n = (@($env:USERNAME, (Split-Path $HOME -Leaf)) | Where-Object { $_ } | ForEach-Object { [regex]::Escape($_) }) -join '|'
$a = @(Get-ChildItem '.agents/skills/localhost-tests/runs/<run>' -Recurse -File -Include *.txt,*.log,*.out,*.json,*.xml,*.html,*.yaml)
$a | ForEach-Object { $f = $_.FullName; try { [IO.File]::WriteAllLines($f, [string[]](@([IO.File]::ReadAllLines($f)) -replace "([\\/]Users[\\/]+|/home/)($n)(?![\w-])", '$1***' -replace "started by ($n) in ", 'started by *** in ' -replace '((proxyHosts?|proxyPort|https?_proxy)["'']?\s*[=:]\s*["'']?)[^\s"'',;}<]+', '$1***')) } catch { "NOT CLEANED: $f" } }
"cleaned: $($a.Count) files, paths with the name: $(@($a | Select-String "[\\/]Users[\\/]+($n)(?![\w-])|started by ($n) in ").Count)"
```
```bash
# Linux, macOS
export N="$(whoami)|$(basename "$HOME")"; f() { find '.agents/skills/localhost-tests/runs/<run>' -type f \( -name '*.txt' -o -name '*.log' -o -name '*.out' -o -name '*.json' -o -name '*.xml' -o -name '*.html' -o -name '*.yaml' \) "$@"; }
f -exec perl -i -pe 's#([\\/]Users[\\/]+|/home/)($ENV{N})(?![\w-])#$1***#gi; s#started by ($ENV{N}) in #started by *** in #g; s#((proxyHosts?|proxyPort|https?_proxy)["\x27]?\s*[=:]\s*["\x27]?)[^\s"\x27,;}<]+#$1***#gi' {} +
echo "cleaned: $(f | wc -l) files, paths with the name: $(f -exec grep -hiE "(/home/|[\\/]Users[\\/]+)($N)([^[:alnum:]_-]|$)|started by ($N) in " {} + | wc -l)"
```

Then search all files, ignoring case, for `proxy`, `password`, `secret`, `token`, `key`, the addresses of package repositories, and the user's name (`whoami`, the part after `\`):

- Delete every line with the address of a package repository, or a real password, access token or secret key.
- Put `***` for the user's name where it names the account (`started by …`) or the folder, not in other words.
- Leave made-up logins and tokens, and every `Idempotency-Key`.
- If a file can't be cleaned that way, leave it out and say so.

Then write `report.html` there, without scripts, for a developer who wants to understand how this was tested and what is left to test in the real environment. **`report.md` beside this file says what it tells for this kind of test and how it is laid out: read it now.** Every report tells also:

- what `run.txt` holds, the line that the cleaning command printed (`cleaned: N files, paths with the name: N`), and this sentence: "An agent ran and judged this on one computer, against simulations; it is no proof of compliance."
- which tool stood in for which system, what it did, and what was therefore not tested; which libraries or drivers of the app you swapped; that real addresses, logins, certificates, network and load were never tested
- how you checked that every request stayed on this computer, whether other computers could reach the app, and whatever else this skill tells you to say
- links to the test tool's report and to every log; never retype them. Quote one decisive line per stand-in as escaped text, also when every test is green. No `<iframe>`, `<object>` or `<embed>`: an antivirus program may remove the page. If `report.html` is gone at the end, say so

Say each thing once. Write only what you saw in the files or did yourself. Don't explain what no file shows: write `not checked`. Say what is missing, which logs hold calls of your own, and that the logs count wherever the page differs from them. In your own text, show logins and tokens as `***`. **At the very end, search `report.html` and every file again, as above.**

Your answer is the short version: the result, one line per stand-in ("<tool> instead of <system>; <system> itself was not tested"), every `accepted` value by its name, failures, suspected app faults, and where each `report.html` is, with its line about the cleaning. The original logs belong to the report: name the whole folder, not only the page. In a cloud session, also zip its contents to a file in it and attach that to your answer to the developer, nowhere else (not to a pull request or issue). Say that it holds the made-up logins and tokens.
