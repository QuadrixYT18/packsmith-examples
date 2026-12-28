#!/usr/bin/env bash
# Prepares ./runtime for the test network: plugin jars, the Velocity forwarding secret, per-server Paper settings, .env and all folders.
#
#   ./prepare.sh                          takes Packsmith-Paper-*.jar and Packsmith-Velocity-*.jar from runtime/plugins
#   ./prepare.sh <paper.jar> <velocity.jar>   takes the two jars from the given paths
#
# The Packsmith jars are not part of this repository. The optional example plugin jar is read from ../api-plugin/build/libs.
set -euo pipefail
cd "$(dirname "$0")"

mkdir -p runtime/plugins runtime/lobby-plugins runtime/velocity/plugins/packsmith \
  runtime/lobby/data runtime/survival/data runtime/test/data extra-packs/1 extra-packs/2 extra-packs/3

newest() { ls -t "$@" 2>/dev/null | head -n1 || true; }

if [ "$#" -ge 2 ]; then
  paper_jar=$1
  velocity_jar=$2
else
  paper_jar=$(newest runtime/plugins/Packsmith-Paper-*.jar)
  velocity_jar=$(newest runtime/plugins/Packsmith-Velocity-*.jar runtime/velocity/plugins/Packsmith-Velocity-*.jar)
fi
if [ -z "$paper_jar" ] || [ -z "$velocity_jar" ] || [ ! -f "$paper_jar" ] || [ ! -f "$velocity_jar" ]; then
  echo "Put Packsmith-Paper-<version>.jar and Packsmith-Velocity-<version>.jar into runtime/plugins (or pass both paths), then run this again." >&2
  exit 1
fi

# Two Packsmith jars in one plugins folder would be a duplicate plugin name, so older ones are removed first.
# A copy of the jar is made first because the source may be one of the files that is removed.
tmp=$(mktemp -d)
cp "$paper_jar" "$tmp/paper.jar"
cp "$velocity_jar" "$tmp/velocity.jar"
paper_name=$(basename "$paper_jar")
velocity_name=$(basename "$velocity_jar")
rm -f runtime/plugins/Packsmith-*.jar runtime/lobby-plugins/Packsmith-*.jar runtime/velocity/plugins/Packsmith-*.jar
cp "$tmp/paper.jar" "runtime/plugins/$paper_name"
cp "$tmp/paper.jar" "runtime/lobby-plugins/$paper_name"
cp "$tmp/velocity.jar" "runtime/velocity/plugins/$velocity_name"
rm -rf "$tmp"

# The lobby has its own plugins folder: Packsmith plus the API example plugin, which only the lobby loads.
example_jar=$(newest ../api-plugin/build/libs/Packsmith-ApiExample-*.jar)
if [ -n "$example_jar" ]; then
  cp "$example_jar" runtime/lobby-plugins/
else
  echo "Note: ../api-plugin is not built, the lobby starts without the example plugin (see ../api-plugin/README.md)." >&2
fi

if [ ! -f runtime/forwarding.secret ]; then
  head -c 24 /dev/urandom | base64 | tr -d '/+=\n' > runtime/forwarding.secret
fi
secret=$(cat runtime/forwarding.secret)
cp runtime/forwarding.secret runtime/velocity/forwarding.secret
cp config/velocity/relay-config.yml runtime/velocity/plugins/packsmith/config.yml

for server in lobby survival test; do
  cat > "runtime/$server/paper-global.yml" <<EOF
proxies:
  velocity:
    enabled: true
    online-mode: false
    secret: "$secret"
EOF
done

if [ ! -f .env ]; then
  if [ -n "${MINECRAFT_EULA:-}" ]; then
    printf 'MINECRAFT_EULA=%s\n' "$MINECRAFT_EULA" > .env
    echo "Wrote .env from the environment variable MINECRAFT_EULA."
  else
    cp .env.example .env
    echo "Created .env. Read https://aka.ms/MinecraftEULA and set MINECRAFT_EULA=TRUE in it yourself."
  fi
fi
echo "Prepared. Next: 'docker compose up' (MINECRAFT_EULA must be set in .env)."
