#!/usr/bin/env bash
# Smoke test for a running test network (docker compose up). It checks, without a Minecraft client, that
#   - the proxy and all three backends are healthy,
#   - every backend serves at least one pack over HTTP and answers 404 for an unknown hash,
#   - lobby and survival serve the same base pack file (identical SHA-1),
#   - the Relay started on the proxy (log line).
# It only proves what it checks; it does not prove that a client accepts the packs.
set -euo pipefail
cd "$(dirname "$0")"
fail() { echo "FAIL: $*" >&2; exit 1; }

declare -A port=( [lobby]=8081 [survival]=8082 [test]=8083 )

for s in velocity lobby survival test; do
  state=$(docker compose ps --format '{{.Health}}' "$s" 2>/dev/null | head -n1 || true)
  [ "$state" = healthy ] || fail "$s is not healthy (state: '${state:-unknown}')"
done

hashes_of() { # service -> SHA-1 of every retained build zip
  docker compose exec -T "$1" sh -c 'for f in /data/plugins/Packsmith/generated/resourcepacks/*.zip; do sha1sum "$f" | cut -d" " -f1; done' || true
}

declare -A served
for s in lobby survival test; do
  # The log is read into a variable first: with `set -o pipefail`, `grep -q` ending the pipe early could fail the whole pipeline.
  log=$(docker compose logs --no-color "$s" 2>/dev/null || true)
  grep -q 'Resource pack server listening' <<<"$log" || fail "$s did not start the pack server"
  ok=0
  for h in $(hashes_of "$s"); do
    code=$(curl -s -o /dev/null -w '%{http_code}' "http://127.0.0.1:${port[$s]}/packs/$h.zip" || true)
    # Only the current packs are published; older retained builds answer 404 by design.
    if [ "$code" = 200 ]; then ok=$((ok + 1)); served[$s]+="$h "; fi
  done
  [ "$ok" -ge 1 ] || fail "$s serves none of its pack files"
  code=$(curl -s -o /dev/null -w '%{http_code}' "http://127.0.0.1:${port[$s]}/packs/0000000000000000000000000000000000000000.zip" || true)
  [ "$code" = 404 ] || fail "$s answered $code for an unknown pack hash instead of 404"
done

common=$(comm -12 <(tr ' ' '\n' <<<"${served[lobby]}" | sort -u | sed '/^$/d') <(tr ' ' '\n' <<<"${served[survival]}" | sort -u | sed '/^$/d') | wc -l)
[ "$common" -ge 1 ] || fail "lobby and survival serve no identical pack file; the base layer differs"

log=$(docker compose logs --no-color velocity 2>/dev/null || true)
grep -qi 'packsmith' <<<"$log" || fail "the proxy log does not mention Packsmith Relay"
echo "OK: proxy and backends healthy, packs served, lobby/survival share $common identical pack file(s)."
