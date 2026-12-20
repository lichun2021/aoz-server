#!/usr/bin/env bash
# Authoritative Single-Server 8-Service Management Script for AOZ (aoz-server).
# Scope: Single-server closed loop ONLY (excludes the 9 out-of-scope cross-server processes).
# Services (8): mysql, memcached, aoz-sso, aoz-payment, aoz-gameserver, aoz-chat, aoz-gmtool, aoz-cdn.
set -euo pipefail

SYSTEMCTL_BIN="${AOZ_SYSTEMCTL_BIN:-systemctl}"
SS_BIN="${AOZ_SS_BIN:-ss}"
SERVICES=(mysql memcached aoz-sso aoz-payment aoz-gameserver aoz-chat aoz-gmtool aoz-cdn)
PORT_PATTERN='3306|11211|8080|8088|9521|9621|9721|9722|9801|9802'

do_start() {
  for svc in "${SERVICES[@]}"; do
    echo "Starting $svc..."
    "$SYSTEMCTL_BIN" start "$svc"
  done
}

do_stop() {
  for (( idx=${#SERVICES[@]}-1 ; idx>=0 ; idx-- )) ; do
    svc="${SERVICES[idx]}"
    echo "Stopping $svc..."
    "$SYSTEMCTL_BIN" stop "$svc"
  done
}

do_restart() {
  do_stop
  sleep "${AOZ_RESTART_SLEEP:-2}"
  do_start
}

do_status() {
  local rc=0
  local state=""
  for svc in "${SERVICES[@]}"; do
    if state="$("$SYSTEMCTL_BIN" is-active "$svc" 2>/dev/null)"; then
      :
    else
      rc=1
    fi
    if [[ "$state" != "active" ]]; then
      rc=1
      if [[ -z "$state" ]]; then
        state="inactive"
      fi
    fi
    printf "%-18s %s\n" "$svc" "$state"
  done
  echo "--- Listening Ports ---"
  "$SS_BIN" -tlnp 2>/dev/null | grep -E "$PORT_PATTERN" || true
  return "$rc"
}

case "${1:-status}" in
  start)
    do_start
    ;;
  stop)
    do_stop
    ;;
  restart)
    do_restart
    ;;
  status)
    do_status
    ;;
  list-services)
    printf "%s\n" "${SERVICES[@]}"
    ;;
  *)
    echo "Usage: $0 {start|stop|restart|status|list-services}"
    exit 1
    ;;
esac
