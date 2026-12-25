#!/usr/bin/env bash
# Prints the next version. The number in gradle.properties wins when it is ahead of the last tag.
set -euo pipefail
wanted=$(sed -n 's/^khafi.version=//p' android/gradle.properties)
last=$(git tag -l 'v[0-9]*' --sort=-v:refname | head -n 1)
name=$wanted
if [ -n "$last" ]; then
  newest=$(printf '%s\n%s\n' "$wanted" "${last#v}" | sort -V | tail -n 1)
  if [ "$newest" = "${last#v}" ]; then
    name="${newest%.*}.$((${newest##*.} + 1))"
  fi
fi
echo "name=$name"
echo "build=$(($(git tag -l 'v[0-9]*' | wc -l) + 1))"
echo "last=$last"
