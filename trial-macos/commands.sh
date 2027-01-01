#!/bin/bash
# The cleaning command and copy-and-compare, exactly as they stand in the page.
. "$(dirname "$0")/lib.sh"
say "$(uname -srm), bash $BASH_VERSION, $(java -version 2>&1 | grep -v 'Picked' | head -1), perl $(perl -e 'print $^V')"
sizes(){ (cd "$1" && find . -type f -exec wc -c {} + | sort); }
P="$W/p"; L="$P/.agents/localhost/last-run"; mkdir -p "$L/sub folder"; U="$(whoami)"; H="$(basename "$HOME")"
python3 - "$HERE/../plugins/agent-localhost/skills/localhost-setup/references/instructions.md" "$W/clean.sh" <<'P'
import re,sys
t=open(sys.argv[1],encoding='utf-8').read(); open(sys.argv[2],'w').write(re.search(r'```bash\n(# Linux, macOS.*?)```',t,re.S)[1])
P
printf 'app.jar started by %s in %s/app\nGET /api/Users/4711 200\n-Dhttp.proxyHost=10.1.2.3 -Dx=1\nIdempotency-Key: QA-O-12\nh\303\244tte\n' "$U" "$HOME" > "$L/app.txt"
printf '{"env":{"https_proxy":"http://10.1.2.3:80","orderId":"QA-O-1"},"path":"/Users/%s/x"}' "$H" > "$L/sub folder/one line.json"; : > "$L/empty.log"
(cd "$P" && bash "$W/clean.sh"); check "exit of the command" "$?" 0
check "user's name hidden" "$(grep -rc "/$H/" "$L" | awk -F: '{s+=$NF} END{print s}')" 0
check "start line" "$(head -1 "$L/app.txt")" "app.jar started by *** in $(dirname "$HOME")/***/app"
check "id in an address stays" "$(grep -c '/api/Users/4711' "$L/app.txt")" 1
check "proxy address hidden" "$(grep -rc '10.1.2.3' "$L" | awk -F: '{s+=$NF} END{print s}')" 0
check "one-line file stays" "$(cat "$L/sub folder/one line.json")" '{"env":{"https_proxy":"***","orderId":"QA-O-1"},"path":"/Users/***/x"}'
check "lines kept" "$(wc -l < "$L/app.txt" | tr -d ' ')" 5
mkdir -p "$P/.agents/localhost/runs"; cp -R "$L" "$P/.agents/localhost/runs/2027-01-01-120000"
check "copy has as many files of the same size" "$([ -n "$(sizes "$L")" ] && [ "$(sizes "$P/.agents/localhost/runs/2027-01-01-120000")" = "$(sizes "$L")" ] && echo yes)" yes
finish "Commands of the page on $(uname -s)"
