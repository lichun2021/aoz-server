#!/usr/bin/env bash
set -e
SERVICES=(mysql memcached aoz-sso aoz-payment aoz-gameserver aoz-chat aoz-gmtool)
case "${1:-status}" in
  start)
    for svc in "${SERVICES[@]}"; do
      echo "Starting $svc..."
      systemctl start "$svc"
    done
    ;;
  stop)
    for (( idx=${#SERVICES[@]}-1 ; idx>=0 ; idx-- )) ; do
      svc="${SERVICES[idx]}"
      echo "Stopping $svc..."
      systemctl stop "$svc"
    done
    ;;
  restart)
    "$0" stop
    sleep 2
    "$0" start
    ;;
  status)
    for svc in "${SERVICES[@]}"; do
      printf "%-18s %s\n" "$svc" "$(systemctl is-active "$svc" 2>/dev/null || true)"
    done
    echo "--- Listening Ports ---"
    ss -tlnp | grep -E '3306|11211|8080|9521|9621|9721|9722|9801|9802' || true
    ;;
  *)
    echo "Usage: $0 {start|stop|restart|status}"
    exit 1
    ;;
esac
