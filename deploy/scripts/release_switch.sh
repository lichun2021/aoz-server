#!/usr/bin/env bash
# Shell entrypoint for controlled single-server atomic release switch & rollback.
set -euo pipefail
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
exec python3 "$SCRIPT_DIR/release_switch.py" "$@"
