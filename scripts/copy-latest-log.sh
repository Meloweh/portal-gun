#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
SOURCE_LOG="$ROOT_DIR/run/logs/latest.log"
DEST_LOG="${1:-$ROOT_DIR/temp/latest.log}"

if [[ ! -f "$SOURCE_LOG" ]]; then
  echo "Missing log: $SOURCE_LOG" >&2
  exit 1
fi

mkdir -p "$(dirname "$DEST_LOG")"
cp "$SOURCE_LOG" "$DEST_LOG"
echo "Copied $SOURCE_LOG to $DEST_LOG"
