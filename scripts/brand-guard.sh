#!/usr/bin/env bash
# The brand guard. The product name may be typed in only one place:
# android/gradle.properties (see docs/brand.md). This script fails if the name
# appears anywhere else under android/, in any mix of capital and small letters.
# It reads the name from gradle.properties, so it keeps working after a rename.
set -euo pipefail
cd "$(dirname "$0")/.."

name="$(sed -n 's/^brand\.name=//p' android/gradle.properties | head -n 1)"
if [ -z "$name" ]; then
  echo "::error::brand.name is missing from android/gradle.properties."
  exit 1
fi

# git grep searches only files that git tracks, so build output is never checked.
if git grep -n -i -I -F -e "$name" -- android ':(exclude)android/gradle.properties'; then
  echo "::error::The product name \"$name\" is typed in the files above. Use" \
    "@string/app_name, @string/brand_name or a %1\$s argument instead (see docs/brand.md)."
  exit 1
fi

echo "Brand guard passed: \"$name\" appears only in android/gradle.properties."
