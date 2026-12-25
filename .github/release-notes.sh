#!/usr/bin/env bash
# Prints the text of a release. Takes the apk, and NAME, BUILD and LAST from the environment.
set -euo pipefail
apk=$1
echo "## What's new"
echo
if [ -n "${LAST:-}" ]; then
  git log --no-merges --reverse --format='- %s' "$LAST..HEAD" -- android
else
  echo "First release. A tasbih you don't have to look at: beads you pull with your thumb, and vibration that tells you where you are."
fi
cat <<EOF

## Install

Download the APK below and open it on your phone. Android may ask you to allow installs from your browser. It updates over an older version and keeps your counts.

| | |
| --- | --- |
| Version | $NAME |
| Build | $BUILD |
| Needs | Android 8.0 or newer |
| Size | $(awk -v b="$(wc -c < "$apk")" 'BEGIN { printf "%.1f MB", b / 1000000 }') |
| SHA-256 | \`$(sha256sum "$apk" | cut -d' ' -f1)\` |
EOF
