#!/usr/bin/env bash
set -e
case "${1:-status}" in
    start)
        systemctl start mysql memcached
        systemctl start aoz-sso
        sleep 3
        systemctl start aoz-payment
        sleep 2
        systemctl start aoz-gameserver
        ;;
    stop)
        systemctl stop aoz-gameserver aoz-payment aoz-sso || true
        ;;
    restart)
        systemctl stop aoz-gameserver aoz-payment aoz-sso || true
        sleep 1
        systemctl start mysql memcached aoz-sso
        sleep 3
        systemctl start aoz-payment
        sleep 2
        systemctl start aoz-gameserver
        ;;
    status)
        for s in mysql memcached aoz-sso aoz-payment aoz-gameserver; do
            printf "%-16s %s\n" "$s" "$(systemctl is-active $s 2>/dev/null || true)"
        done
        echo "--- Listening Ports ---"
        ss -tlnp | grep -E '3306|11211|9621|9521|9721|9722' || true
        ;;
    *)
        echo "Usage: $0 {start|stop|restart|status}"
        exit 1
        ;;
esac
