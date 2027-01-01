# Small helpers; bash 3.2, the one that macOS has.
HERE="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"; W="$(mktemp -d)"; OUT="${OUT:-$W/out}"; mkdir -p "$OUT"; FAILS=0
for v in JAVA_HOME_17_arm64 JAVA_HOME_17_X64; do [ -n "${!v:-}" ] && export JAVA_HOME="${!v}" && export PATH="$JAVA_HOME/bin:$PATH" && break; done
say(){ echo "$*"; echo "$*" >> "$OUT/result.txt"; }
# exactly three values, and never empty against empty: bash 3.2 can split a quoted {a,b} inside "$( )" into more words
check(){ if [ $# -eq 3 ] && [ -n "$3" ] && [ "$2" = "$3" ]; then say "ok    $1: $2"; else say "WRONG $1: got '$2', expected '$3'"; FAILS=$((FAILS+1)); fi; }
# one process for each port, found by the port, as the page asks
pid(){ lsof -nP -t -iTCP:"$1" -sTCP:LISTEN | head -1; }
up(){ for _ in $(seq 120); do [ -n "$(pid "$1")" ] && return 0; sleep 1; done; say "WRONG port $1 never opened"; FAILS=$((FAILS+1)); return 1; }
closed(){ for _ in $(seq 60); do [ -z "$(pid "$1")" ] && return 0; sleep 1; done; say "WRONG port $1 stays open"; FAILS=$((FAILS+1)); }
stop(){ for p in "$@"; do local n; n="$(pid "$p")"; [ -n "$n" ] && kill "$n"; done; for p in "$@"; do closed "$p"; done; }
local_only(){ lsof -nP -iTCP:"$1" -sTCP:LISTEN | awk 'NR>1{print $9}' | sort -u | tr '\n' ' ' | sed 's/ $//'; }
results(){ python3 - "$1" <<'P'
import glob,sys,xml.etree.ElementTree as E
t=f=0
for p in glob.glob(sys.argv[1]+'/*.xml'):
    r=E.parse(p).getroot(); t+=int(r.get('tests',0))-int(r.get('skipped',0)); f+=int(r.get('failures',0))+int(r.get('errors',0))
print(f"{t-f} of {t} passed")
P
}
finish(){ say "$1: $FAILS wrong"; if [ -n "${GITHUB_ACTIONS:-}" ]; then m="$(sed 's/%/%25/g' "$OUT/result.txt" | awk '{printf "%s%%0A",$0}')"; k=notice; [ "$FAILS" -gt 0 ] && k=error; echo "::$k title=$1::$m"; fi; [ "$FAILS" -eq 0 ]; }
