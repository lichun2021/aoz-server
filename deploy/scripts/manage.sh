#!/usr/bin/env bash
# Unified thin wrapper delegating to authoritative single-server 8-service deploy/manage.sh.
set -euo pipefail
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
exec bash "$SCRIPT_DIR/../manage.sh" "$@"
