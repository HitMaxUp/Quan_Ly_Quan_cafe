#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
RELEASE_DIR="$ROOT_DIR/release"
PACKAGE_NAME="BrewMaster-Windows-Test"
STAGING_DIR="$RELEASE_DIR/$PACKAGE_NAME"
ZIP_FILE="$RELEASE_DIR/$PACKAGE_NAME.zip"

rm -rf "$STAGING_DIR" "$ZIP_FILE"
mkdir -p "$STAGING_DIR"

rsync -a \
  --exclude '.git' \
  --exclude 'release' \
  --exclude 'target' \
  --exclude '*/target' \
  --exclude 'logs' \
  --exclude '.env' \
  --exclude '.DS_Store' \
  "$ROOT_DIR/" "$STAGING_DIR/"

cd "$RELEASE_DIR"
zip -qr "$ZIP_FILE" "$PACKAGE_NAME"

echo "Created $ZIP_FILE"
