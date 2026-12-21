#!/usr/bin/env python3
"""Controlled Phase 13-B runtime environment preparation, systemd unit rendering,
ipdatacloud_cn_city.dat externalization, MuMu 12 (10.0.2.2) alignment, and rollback tool.

Design invariants:
  - Never defaults to live /opt/aoz-runtime or /etc/systemd/system; all roots must be explicit.
  - Strictly prevents legacy lib/* or ~/.m2/.../doomsday-framework-*.jar from shadowing current
    release bytecode: <work>/conf:<current>/<mod>/target/classes:<current>/framework/target/classes:...
  - Isolates persistent data dirs (<runtime_root>/data/<svc>/{logs,battle_report,battle_request,upload})
    outside <runtime_root>/current so release switches never touch runtime state.
  - Enforces Scheme A dual switches:
      aoz-gameserver: AOZ_ENVIRONMENT=sandbox, AOZ_PAYMENT_MODE=standalone, -Daoz.sandbox.pay=true
      aoz-payment:    AOZ_ENVIRONMENT=sandbox, AOZ_PAYMENT_MODE=standalone
  - Aligns MuMu 12 external dispatch addresses to 10.0.2.2 (CDN http://10.0.2.2:8088/android/lz4/,
    game TCP 10.0.2.2:9722 / HTTP 10.0.2.2:9721, chat TCP 10.0.2.2:9802) while preserving 127.0.0.1
    internal loopback health checks & inter-service calls.
"""
import argparse
import hashlib
import ipaddress
import json
import os
import re
import shutil
import sys
import tempfile
import uuid
from pathlib import Path
from urllib.parse import urlsplit

ZERO_IPDATACLOUD_SIZE = 2052
ZERO_IPDATACLOUD_SHA256 = "e68ca6f7790371a3d94c9b985c0cfe5e1d756fe145e2e8775afd3cb3c2911711"

DEFAULT_MUMU_CDN_URL = "http://10.0.2.2:8088/android/lz4/"
DEFAULT_MUMU_HOST = "10.0.2.2"
DEFAULT_LOOPBACK = "127.0.0.1"

AOZ_6_UNITS = [
    "aoz-cdn.service",
    "aoz-sso.service",
    "aoz-payment.service",
    "aoz-gameserver.service",
    "aoz-chat.service",
    "aoz-gmtool.service",
]

# Legacy framework/gameserver jars that must NEVER appear ahead of (or instead of) current target/classes
BLOCKED_FRAMEWORK_JAR_RE = re.compile(r"(?i)(^|[/\\])doomsday-(?:framework|gameserver)-[^/\\]*\.jar$")
MINA_CORE_JAR_RE = re.compile(r"(?:^|[/\\])mina-core-([^/\\]+)\.jar$")
EXPECTED_MINA_CORE_VERSION = "2.0.9"
CHAT_OVERLAY_FILES = ("system.conf", "log4j.properties")
SYSTEM_SYMLINK_ANCESTORS = {"/tmp", "/var", "/var/tmp", "/var/run", "/run", "/bin", "/sbin", "/lib", "/lib64"}
SAFE_CDN_URL_RE = re.compile(r"^https?://[A-Za-z0-9.-]+(?::[0-9]{1,5})?/[A-Za-z0-9._~/-]*$")
SAFE_IP_RE = re.compile(r"^[0-9A-Fa-f:.]+$")
MANAGED_ENV_CONF_MARKER = ".aoz-managed-env-conf.json"
MANAGED_WEB_MARKER = ".aoz-managed-web.json"


def require(cond: bool, msg: str) -> None:
    if not cond:
        raise SystemExit(f"ENV_PREP_ERROR: {msg}")


def _reject_symlink_ancestors(target_path: Path, label: str, allow_terminal_symlink: bool = False) -> None:
    """Reject target_path itself (unless allow_terminal_symlink) or any non-system ancestor symlink
    BEFORE resolving real paths (including lexical traversal before '..' normalization).
    """
    raw = Path(target_path)
    if not raw.is_absolute():
        raw = Path(os.getcwd()) / raw
    cur = Path(raw.anchor) if raw.anchor else Path("/")
    parts = raw.parts[1:] if raw.anchor else raw.parts
    for idx, part in enumerate(parts):
        if part in ("", "."):
            continue
        if part == "..":
            cur = cur.parent
            continue
        cur = cur / part
        is_last = idx == len(parts) - 1
        if cur.is_symlink():
            if is_last and allow_terminal_symlink:
                continue
            cur_posix = cur.as_posix().rstrip("/")
            if not is_last and cur_posix in SYSTEM_SYMLINK_ANCESTORS:
                continue
            if is_last:
                require(False, f"refusing symlink {label} path: {cur}")
            require(False, f"refusing {label} under symlinked ancestor directory: {cur}")

    p = Path(os.path.abspath(str(target_path)))
    if not allow_terminal_symlink and p.is_symlink():
        require(False, f"refusing symlink {label} path: {p}")
    for anc in p.parents:
        if anc == anc.parent:
            break
        if anc.is_symlink():
            anc_posix = anc.as_posix().rstrip("/")
            if anc_posix not in SYSTEM_SYMLINK_ANCESTORS:
                require(False, f"refusing {label} under symlinked ancestor directory: {anc}")


def _validate_unit_name(name: str) -> None:
    require(
        isinstance(name, str)
        and bool(name)
        and Path(name).name == name
        and name not in (".", "..")
        and "/" not in name
        and "\\" not in name,
        f"invalid unit filename: {name!r}",
    )


def _atomic_write_text(dst: Path, content: str, allow_replace_symlink: bool = False) -> None:
    if not allow_replace_symlink:
        require(not dst.is_symlink(), f"refusing to overwrite symlink file: {dst}")
    require(not (dst.exists() and not dst.is_symlink() and dst.is_dir()), f"refusing directory at file path: {dst}")
    tmp = dst.parent / f".{dst.name}.tmp.{os.getpid()}.{uuid.uuid4().hex[:8]}"
    try:
        with open(tmp, "w", encoding="utf-8", newline="\n") as f:
            f.write(content)
            f.flush()
            os.fsync(f.fileno())
        os.replace(tmp, dst)
    except BaseException:
        try:
            if tmp.exists() or tmp.is_symlink():
                tmp.unlink()
        except OSError:
            pass
        raise


def _atomic_copy_file(src: Path, dst: Path, allow_replace_symlink: bool = False) -> None:
    if not allow_replace_symlink:
        require(not dst.is_symlink(), f"refusing to overwrite symlink file: {dst}")
    require(not (dst.exists() and not dst.is_symlink() and dst.is_dir()), f"refusing directory at file path: {dst}")
    tmp = dst.parent / f".{dst.name}.tmp.{os.getpid()}.{uuid.uuid4().hex[:8]}"
    try:
        shutil.copy2(src, tmp)
        with open(tmp, "rb") as f:
            os.fsync(f.fileno())
        os.replace(tmp, dst)
    except BaseException:
        try:
            if tmp.exists() or tmp.is_symlink():
                tmp.unlink()
        except OSError:
            pass
        raise


def _atomic_symlink(target: str, dst: Path, replace_regular: bool = False) -> None:
    if dst.exists() and not dst.is_symlink():
        require(replace_regular and dst.is_file(), f"refusing to replace non-symlink path: {dst}")
    tmp = dst.parent / f".{dst.name}.symlink.tmp.{os.getpid()}.{uuid.uuid4().hex[:8]}"
    try:
        os.symlink(target, str(tmp))
        try:
            os.replace(tmp, dst)
        except OSError:
            if os.name == "nt" and (dst.is_symlink() or (replace_regular and dst.is_file())):
                dst.unlink()
                os.replace(tmp, dst)
            else:
                raise
    except BaseException:
        try:
            if tmp.is_symlink() or tmp.exists():
                tmp.unlink()
        except OSError:
            pass
        raise


def _validate_cdn_url(cdn_url: str) -> str:
    require(isinstance(cdn_url, str) and 1 <= len(cdn_url) <= 512, f"invalid cdn_url: {cdn_url!r}")
    require(SAFE_CDN_URL_RE.fullmatch(cdn_url) is not None, f"unsafe or invalid cdn_url: {cdn_url!r}")
    require("--" not in cdn_url and "/*" not in cdn_url and "*/" not in cdn_url, f"unsafe SQL token in cdn_url: {cdn_url!r}")
    parsed = urlsplit(cdn_url)
    require(
        parsed.scheme in ("http", "https")
        and bool(parsed.hostname)
        and not parsed.username
        and not parsed.password
        and not parsed.query
        and not parsed.fragment,
        f"invalid cdn_url structure: {cdn_url!r}",
    )
    try:
        port = parsed.port
    except ValueError as exc:
        require(False, f"invalid cdn_url port in {cdn_url!r}: {exc}")
    if port is not None:
        require(1 <= port <= 65535, f"cdn_url port out of range: {port}")
    return cdn_url


def _validate_ip(val: str, label: str) -> str:
    require(isinstance(val, str) and bool(val) and val == val.strip(), f"invalid {label}: {val!r}")
    require("%" not in val and SAFE_IP_RE.fullmatch(val) is not None, f"unsafe or invalid {label} IP address: {val!r}")
    try:
        addr = ipaddress.ip_address(val)
    except ValueError as exc:
        require(False, f"invalid {label} IP address {val!r}: {exc}")
    require(getattr(addr, "scope_id", None) is None, f"scoped IPv6 address not allowed for {label}: {val!r}")
    return val


def _validate_port(port: int, label: str) -> int:
    require(isinstance(port, int) and not isinstance(port, bool) and 1 <= port <= 65535, f"invalid {label} port: {port!r}")
    return port


def sha256_file(path: Path) -> str:
    h = hashlib.sha256()
    with open(path, "rb") as f:
        for chunk in iter(lambda: f.read(65536), b""):
            h.update(chunk)
    return h.hexdigest()


def verify_ipdatacloud_dat(path: Path) -> dict:
    """Validate ipdatacloud_cn_city.dat binary layout (either 2,052-byte zero-record placeholder
    or valid Ipv4.java header where len >= 2052 + record_count * 9).
    """
    require(path.is_file() and not path.is_symlink(), f"missing or symlink ipdatacloud file: {path}")
    data = path.read_bytes()
    size = len(data)
    require(size >= ZERO_IPDATACLOUD_SIZE, f"ipdatacloud file too small ({size} < 2052): {path}")
    rec_count = int.from_bytes(data[0:4], "little", signed=False)
    min_required = ZERO_IPDATACLOUD_SIZE + rec_count * 9
    require(
        size >= min_required,
        f"corrupt ipdatacloud file (size={size} < header+index={min_required}, records={rec_count}): {path}",
    )
    digest = hashlib.sha256(data).hexdigest()
    all_zero = size == ZERO_IPDATACLOUD_SIZE and digest == ZERO_IPDATACLOUD_SHA256
    return {
        "path": str(path),
        "size": size,
        "record_count": rec_count,
        "all_zero_placeholder": all_zero,
        "sha256": digest,
    }


def verify_mina_core_entries(
    entries: list,
    label: str = "deps.cp",
    expected_version: str = EXPECTED_MINA_CORE_VERSION,
) -> str:
    """Ensure a classpath entry list never mixes multiple mina-core versions and matches framework ABI."""
    versions = []
    for entry in entries:
        m = MINA_CORE_JAR_RE.search(entry)
        if m:
            ver = m.group(1)
            if ver not in versions:
                versions.append(ver)
    require(
        len(versions) <= 1,
        f"mixed mina-core versions in {label}: {sorted(versions)}",
    )
    if versions and expected_version:
        require(
            versions[0] == expected_version,
            f"incompatible mina-core version in {label}: {versions[0]} (expected {expected_version})",
        )
    return versions[0] if versions else ""


def verify_release_mina_consistency(
    release_current: Path,
    expected_version: str = EXPECTED_MINA_CORE_VERSION,
) -> dict:
    """Verify every present service deps.cp under release_current uses a single compatible mina-core version."""
    svc_mod_map = {
        "sso": "services/sso-server",
        "payment": "services/payment-server",
        "gameserver": "services/game-server",
        "chat": "services/chat-server",
        "gmtool": "services/ops/gm-tool",
    }
    found = {}
    distinct = set()
    for svc_k, mod_rel in svc_mod_map.items():
        dcp = Path(release_current) / mod_rel / "deps.cp"
        if not dcp.is_file():
            continue
        raw = dcp.read_text(encoding="utf-8", errors="replace").strip()
        if not raw:
            continue
        entries = filter_deps_cp_entries(raw, label=f"{mod_rel}/deps.cp", expected_version=expected_version)
        ver = verify_mina_core_entries(entries, label=f"{mod_rel}/deps.cp", expected_version=expected_version)
        found[svc_k] = ver
        if ver:
            distinct.add(ver)
    require(
        len(distinct) <= 1,
        f"cross-service mina-core version mismatch under {release_current}: {found}",
    )
    return found


def filter_deps_cp_entries(
    raw_cp: str,
    release_root: str = "",
    label: str = "deps.cp",
    expected_version: str = EXPECTED_MINA_CORE_VERSION,
) -> list:
    """Parse deps.cp and strip any doomsday-framework-*.jar so current/framework/target/classes
    always owns framework bytecode without shadowing, while enforcing single compatible mina-core version.
    """
    sep = ";" if ";" in raw_cp and ":" not in raw_cp.split(";")[0] else ":"
    entries = [e.strip() for e in raw_cp.split(sep) if e.strip()]
    out = []
    for entry in entries:
        if BLOCKED_FRAMEWORK_JAR_RE.search(entry):
            continue
        out.append(entry)
    verify_mina_core_entries(out, label=label, expected_version=expected_version)
    return out


def build_service_classpath(
    service: str,
    release_current: str,
    work_conf_dir: str,
    filtered_deps: list,
    gmtool_lib_dir: str = "",
) -> str:
    """Construct isolated classpath with deterministic precedence:
      1. <work_conf_dir> (service runtime conf + externalized ipdatacloud_cn_city.dat)
      2. <release_current>/<module>/target/classes
      3. (aoz-chat only) <release_current>/services/game-server/target/classes (ahead of deps.cp)
      4. <release_current>/framework/target/classes
      5. (gm-tool only) <gmtool_lib_dir>/* (from current release, AFTER current classes & framework)
      6. filtered deps.cp (with doomsday-framework-*.jar and doomsday-gameserver-*.jar stripped)
    """
    mod_map = {
        "aoz-sso": "services/sso-server",
        "aoz-payment": "services/payment-server",
        "aoz-gameserver": "services/game-server",
        "aoz-chat": "services/chat-server",
        "aoz-gmtool": "services/ops/gm-tool",
    }
    require(service in mod_map, f"unknown Java service: {service}")
    mod = mod_map[service]
    parts = [
        work_conf_dir,
        f"{release_current}/{mod}/target/classes",
    ]
    if service == "aoz-chat":
        parts.append(f"{release_current}/services/game-server/target/classes")
    parts.append(f"{release_current}/framework/target/classes")
    if service == "aoz-gmtool":
        lib_dir = gmtool_lib_dir or f"{release_current}/services/ops/gm-tool/lib"
        parts.append(f"{lib_dir}/*")
    parts.extend(filtered_deps)
    return ":".join(parts)


def render_systemd_units(
    runtime_root: str,
    cdn_dir: str,
    java_bin: str = "/usr/bin/java",
    python_bin: str = "/usr/bin/python3",
    ports: dict = None,
) -> dict:
    """Render all 6 controlled AOZ systemd unit files pointing strictly to <runtime_root>/current,
    with isolated persistent data dirs under <runtime_root>/data/<svc>, Scheme A dual switches,
    and classpath guards preventing old framework/lib shadowing.
    """
    p = {
        "cdn_http": 8088,
        "sso_http": 9621,
        "payment_http": 9521,
        "gs_http": 9721,
        "gs_tcp": 9722,
        "chat_http": 9801,
        "chat_tcp": 9802,
        "gmtool_http": 8080,
    }
    if ports:
        p.update(ports)

    rt = runtime_root.rstrip("/")
    cur = f"{rt}/current"
    data = f"{rt}/data"
    conf = f"{rt}/env-conf"

    # Helper bash snippet to build filtered deps.cp excluding doomsday-framework-*.jar & doomsday-gameserver-*.jar
    def cp_expr(mod_rel: str, svc_key: str, extra_gmtool_lib: bool = False, extra_gameserver_classes: bool = False) -> str:
        parts = [f"{conf}/{svc_key}", f"{cur}/{mod_rel}/target/classes"]
        if extra_gameserver_classes:
            parts.append(f"{cur}/services/game-server/target/classes")
        parts.append(f"{cur}/framework/target/classes")
        if extra_gmtool_lib:
            parts.append(f"{cur}/services/ops/gm-tool/lib/*")
        base = ":".join(parts)
        # Filter out any doomsday-framework-*.jar or doomsday-gameserver-*.jar from deps.cp at launch time
        filt = (
            f"$(tr \":\" \"\\n\" < \"{cur}/{mod_rel}/deps.cp\" "
            "| grep -Ev \"(^|/)doomsday-(framework|gameserver)-[^/]*\\.jar$\" | paste -sd: -)"
        )
        return f"{base}:{filt}"

    units = {}
    units["aoz-cdn.service"] = f"""[Unit]
Description=AOZ Local AssetBundle Static CDN Server (HTTP {p['cdn_http']})
After=network.target

[Service]
Type=simple
WorkingDirectory={cdn_dir}
ExecStart={python_bin} -m http.server {p['cdn_http']} --bind 0.0.0.0 --directory {cdn_dir}
Restart=on-failure
RestartSec=3

[Install]
WantedBy=multi-user.target
"""

    units["aoz-sso.service"] = f"""[Unit]
Description=AOZ Doomsday SSO Server ({p['sso_http']})
After=network.target mysql.service memcached.service

[Service]
Type=simple
WorkingDirectory={data}/sso
ExecStart=/bin/bash -c 'set -euo pipefail; mkdir -p logs; test -d conf && test -d web; CP="{cp_expr("services/sso-server", "sso")}"; exec {java_bin} -Xms256m -Xmx512m -Dfile.encoding=UTF-8 -Djava.net.preferIPv4Stack=true -Djava.library.path= -cp "$CP" com.camelgames.doomsdayserver.sso.Bootstrap {p['sso_http']} 20'
StandardOutput=append:{data}/sso/logs/console.log
StandardError=append:{data}/sso/logs/console.log
Restart=on-failure
RestartSec=3

[Install]
WantedBy=multi-user.target
"""

    units["aoz-payment.service"] = f"""[Unit]
Description=AOZ Doomsday Payment Server ({p['payment_http']}, Scheme A fail-closed)
After=network.target mysql.service aoz-sso.service

[Service]
Type=simple
WorkingDirectory={data}/payment
Environment=AOZ_ENVIRONMENT=sandbox
Environment=AOZ_PAYMENT_MODE=standalone
ExecStart=/bin/bash -c 'set -euo pipefail; mkdir -p logs; test -d conf && test -d web; CP="{cp_expr("services/payment-server", "payment")}"; exec {java_bin} -Xms256m -Xmx512m -Dfile.encoding=UTF-8 -Djava.net.preferIPv4Stack=true -Djava.library.path= -cp "$CP" com.camelgames.doomsdayserver.payment.Bootstrap {p['payment_http']} 20'
StandardOutput=append:{data}/payment/logs/console.log
StandardError=append:{data}/payment/logs/console.log
Restart=on-failure
RestartSec=3

[Install]
WantedBy=multi-user.target
"""

    units["aoz-gameserver.service"] = f"""[Unit]
Description=AOZ Doomsday Game Server (HTTP {p['gs_http']} / TCP {p['gs_tcp']}, Scheme A dual-switch)
After=network.target mysql.service memcached.service aoz-sso.service aoz-payment.service

[Service]
ExecStartPre=/bin/bash -c 'for i in $(seq 1 30); do ss -tln | grep -q ":{p['sso_http']} " && exit 0; sleep 1; done; exit 1'
Type=simple
WorkingDirectory={data}/gameserver
Environment=AOZ_ENVIRONMENT=sandbox
Environment=AOZ_PAYMENT_MODE=standalone
ExecStart=/bin/bash -c 'set -euo pipefail; mkdir -p logs battle_report battle_request; test -f conf/ipdatacloud_cn_city.dat && test -d web; CP="{cp_expr("services/game-server", "gameserver")}"; exec {java_bin} -Xms512m -Xmx2048m -Dfile.encoding=UTF-8 -Djava.net.preferIPv4Stack=true -Djava.library.path= -Daoz.sandbox.pay=true -cp "$CP" com.camelgames.doomsdayserver.Bootstrap {p['gs_http']} {p['gs_tcp']} 30 10 5 ./web'
StandardOutput=append:{data}/gameserver/logs/console.log
StandardError=append:{data}/gameserver/logs/console.log
Restart=no

[Install]
WantedBy=multi-user.target
"""

    units["aoz-chat.service"] = f"""[Unit]
Description=AOZ SLG Chat Server (HTTP {p['chat_http']} / TCP {p['chat_tcp']})
After=network.target mysql.service aoz-sso.service aoz-gameserver.service

[Service]
Type=simple
WorkingDirectory={data}/chat
ExecStart=/bin/bash -c 'set -euo pipefail; mkdir -p logs; test -f conf/ipdatacloud_cn_city.dat && test -f conf/params.xml && test -d web; CP="{cp_expr("services/chat-server", "chat", extra_gameserver_classes=True)}"; exec {java_bin} -Xms256m -Xmx1024m -Dfile.encoding=UTF-8 -Djava.net.preferIPv4Stack=true -Djava.library.path= -cp "$CP" com.camelgames.chatserver.Bootstrap {p['chat_http']} {p['chat_tcp']} 20 10'
StandardOutput=append:{data}/chat/logs/console.log
StandardError=append:{data}/chat/logs/console.log
Restart=on-failure
RestartSec=3

[Install]
WantedBy=multi-user.target
"""

    units["aoz-gmtool.service"] = f"""[Unit]
Description=AOZ GM Tool Backend Server (HTTP {p['gmtool_http']})
After=network.target mysql.service aoz-sso.service aoz-gameserver.service

[Service]
Type=simple
WorkingDirectory={data}/gmtool
ExecStart=/bin/bash -c 'set -euo pipefail; mkdir -p logs upload; test -d conf && test -d web; CP="{cp_expr("services/ops/gm-tool", "gmtool", extra_gmtool_lib=True)}"; exec {java_bin} -Xms256m -Xmx1024m -Dfile.encoding=UTF-8 -Djava.net.preferIPv4Stack=true -Djava.library.path= -cp "$CP" com.camelgames.slg.gmtools.Bootstrap {p['gmtool_http']}'
StandardOutput=append:{data}/gmtool/logs/console.log
StandardError=append:{data}/gmtool/logs/console.log
Restart=on-failure
RestartSec=3

[Install]
WantedBy=multi-user.target
"""
    return units


def update_system_conf_lines(text: str, updates: dict) -> str:
    """Update exact key=value pairs in system.conf while preserving comments and untouched keys."""
    seen = set()
    out_lines = []
    for line in text.splitlines():
        m = re.match(r"^(\s*)([A-Za-z0-9_.-]+)\s*=(.*)$", line)
        if m and m.group(2) in updates:
            k = m.group(2)
            out_lines.append(f"{m.group(1)}{k}={updates[k]}")
            seen.add(k)
        else:
            out_lines.append(line)
    for k, v in updates.items():
        if k not in seen:
            out_lines.append(f"{k}={v}")
    return "\n".join(out_lines) + "\n"


def render_mumu_routing_sql(
    cdn_url: str = DEFAULT_MUMU_CDN_URL,
    ext_ip: str = DEFAULT_MUMU_HOST,
    gs_tcp_port: int = 9722,
    gs_http_port: int = 9721,
    chat_tcp_port: int = 9802,
    chat_http_port: int = 9801,
    loopback_ip: str = DEFAULT_LOOPBACK,
) -> dict:
    """Return forward & rollback SQL for aligning external dispatch addresses to MuMu 12 (10.0.2.2)
    while keeping internal loopback (127.0.0.1) intact.
    """
    cdn_url = _validate_cdn_url(cdn_url)
    ext_ip = _validate_ip(ext_ip, "ext_ip")
    loopback_ip = _validate_ip(loopback_ip, "loopback_ip")
    gs_tcp_port = _validate_port(gs_tcp_port, "gs_tcp_port")
    gs_http_port = _validate_port(gs_http_port, "gs_http_port")
    chat_tcp_port = _validate_port(chat_tcp_port, "chat_tcp_port")
    chat_http_port = _validate_port(chat_http_port, "chat_http_port")
    apply_sql = f"""-- Phase 13-B2 MuMu 12 external dispatch alignment (10.0.2.2) with 127.0.0.1 loopback preserved.
CREATE TABLE IF NOT EXISTS doomsday_sso.aoz_p13b_routing_backup (
    item_key VARCHAR(64) NOT NULL PRIMARY KEY,
    payload_json TEXT NOT NULL,
    backed_up_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

START TRANSACTION;
INSERT IGNORE INTO doomsday_sso.aoz_p13b_routing_backup(item_key, payload_json)
SELECT 'bundle_config_1', JSON_OBJECT('id', id, 'bundle_url', bundle_url)
FROM doomsday_sso.bundle_config WHERE id=1;

INSERT IGNORE INTO doomsday_sso.aoz_p13b_routing_backup(item_key, payload_json)
SELECT 'host_info_host1', JSON_OBJECT('id', id, 'ip', ip, 'tcp_port', tcp_port, 'http_port', http_port, 'internal_ip', internal_ip)
FROM doomsday_sso.host_info WHERE id='host1';

INSERT IGNORE INTO doomsday_sso.aoz_p13b_routing_backup(item_key, payload_json)
SELECT 'battlechat_1', JSON_OBJECT('id', id, 'extranet_ip', extranet_ip, 'extranet_tcp_port', extranet_tcp_port, 'extranet_http_port', extranet_http_port, 'intranet_ip', intranet_ip, 'intranet_port', intranet_port)
FROM doomsday_cross_kingdom_war.battlechat_server_config WHERE id=1;

UPDATE doomsday_sso.bundle_config
SET bundle_url='{cdn_url}'
WHERE id=1;

UPDATE doomsday_sso.host_info
SET ip='{ext_ip}', tcp_port={int(gs_tcp_port)}, http_port={int(gs_http_port)}, internal_ip='{loopback_ip}'
WHERE id='host1';

UPDATE doomsday_cross_kingdom_war.battlechat_server_config
SET extranet_ip='{ext_ip}', extranet_tcp_port={int(chat_tcp_port)}, extranet_http_port={int(chat_http_port)},
    intranet_ip='{loopback_ip}', intranet_port={int(chat_tcp_port)}
WHERE id=1;
COMMIT;
"""
    rollback_sql = """-- Restore pre-13B2 routing rows from doomsday_sso.aoz_p13b_routing_backup.
START TRANSACTION;
UPDATE doomsday_sso.bundle_config b
JOIN doomsday_sso.aoz_p13b_routing_backup k ON k.item_key='bundle_config_1'
SET b.bundle_url=JSON_UNQUOTE(JSON_EXTRACT(k.payload_json, '$.bundle_url'))
WHERE b.id=1;

UPDATE doomsday_sso.host_info h
JOIN doomsday_sso.aoz_p13b_routing_backup k ON k.item_key='host_info_host1'
SET h.ip=JSON_UNQUOTE(JSON_EXTRACT(k.payload_json, '$.ip')),
    h.tcp_port=CAST(JSON_UNQUOTE(JSON_EXTRACT(k.payload_json, '$.tcp_port')) AS UNSIGNED),
    h.http_port=CAST(JSON_UNQUOTE(JSON_EXTRACT(k.payload_json, '$.http_port')) AS UNSIGNED),
    h.internal_ip=JSON_UNQUOTE(JSON_EXTRACT(k.payload_json, '$.internal_ip'))
WHERE h.id='host1';

UPDATE doomsday_cross_kingdom_war.battlechat_server_config c
JOIN doomsday_sso.aoz_p13b_routing_backup k ON k.item_key='battlechat_1'
SET c.extranet_ip=JSON_UNQUOTE(JSON_EXTRACT(k.payload_json, '$.extranet_ip')),
    c.extranet_tcp_port=CAST(JSON_UNQUOTE(JSON_EXTRACT(k.payload_json, '$.extranet_tcp_port')) AS UNSIGNED),
    c.extranet_http_port=CAST(JSON_UNQUOTE(JSON_EXTRACT(k.payload_json, '$.extranet_http_port')) AS UNSIGNED),
    c.intranet_ip=JSON_UNQUOTE(JSON_EXTRACT(k.payload_json, '$.intranet_ip')),
    c.intranet_port=CAST(JSON_UNQUOTE(JSON_EXTRACT(k.payload_json, '$.intranet_port')) AS UNSIGNED)
WHERE c.id=1;
COMMIT;
"""
    return {"apply_sql": apply_sql, "rollback_sql": rollback_sql}


def backup_and_install_units(unit_dir: Path, backup_dir: Path, units: dict) -> dict:
    """Backup existing unit files & symlinks into a fresh backup_dir with SHA-256 manifest,
    record newly created units, and atomically write new units with auto-rollback on mid-write failure.
    """
    unit_dir = Path(unit_dir)
    backup_dir = Path(backup_dir)
    _reject_symlink_ancestors(unit_dir, "unit-dir")
    _reject_symlink_ancestors(backup_dir, "backup-dir")
    require(isinstance(units, dict) and len(units) > 0, "units dict must be non-empty")
    for name in sorted(units):
        _validate_unit_name(name)
    require(not (unit_dir.exists() and not unit_dir.is_dir()), f"unit-dir is not a directory: {unit_dir}")
    require(not (backup_dir.exists() and not backup_dir.is_dir()), f"backup-dir is not a directory: {backup_dir}")

    manifest_path = backup_dir / "units_backup.json"
    require(
        not manifest_path.exists() and not manifest_path.is_symlink(),
        f"refusing to overwrite existing unit backup manifest: {manifest_path}",
    )
    if backup_dir.exists():
        existing_bk = list(backup_dir.iterdir())
        require(
            len(existing_bk) == 0,
            f"refusing to reuse non-empty backup-dir ({len(existing_bk)} existing entries): {backup_dir}",
        )

    for name in sorted(units):
        dst = unit_dir / name
        if not dst.is_symlink() and dst.exists():
            require(dst.is_file(), f"refusing non-regular unit target: {dst}")

    unit_dir.mkdir(parents=True, exist_ok=True)
    backup_dir.mkdir(parents=True, exist_ok=True)
    backed_up = {}
    backed_up_symlinks = {}
    created_units = []
    for name in sorted(units):
        dst = unit_dir / name
        if dst.is_symlink():
            backed_up_symlinks[name] = os.readlink(str(dst))
        elif dst.is_file():
            bk = backup_dir / name
            _atomic_copy_file(dst, bk)
            backed_up[name] = sha256_file(bk)
        else:
            created_units.append(name)

    _atomic_write_text(
        manifest_path,
        json.dumps(
            {
                "backed_up_units": backed_up,
                "backed_up_symlinks": backed_up_symlinks,
                "created_units": created_units,
            },
            indent=2,
        ) + "\n",
    )

    installed = {}
    written_names = []
    current_name = None
    try:
        for name, content in sorted(units.items()):
            current_name = name
            dst = unit_dir / name
            _atomic_write_text(dst, content, allow_replace_symlink=(name in backed_up_symlinks))
            written_names.append(name)
            installed[name] = sha256_file(dst)
    except BaseException as exc:
        rollback_errors = []
        for wname in reversed(written_names):
            dst = unit_dir / wname
            try:
                if wname in backed_up:
                    _atomic_copy_file(backup_dir / wname, dst, allow_replace_symlink=True)
                elif wname in backed_up_symlinks:
                    _atomic_symlink(backed_up_symlinks[wname], dst, replace_regular=True)
                elif wname in created_units:
                    if dst.is_symlink() or dst.is_file():
                        dst.unlink()
            except BaseException as rb_exc:
                rollback_errors.append(f"{wname}: {rb_exc}")
        rb_note = f"; rollback_errors={rollback_errors}" if rollback_errors else ""
        require(
            False,
            f"install-units failed while writing {current_name} and auto-rolled back {len(written_names)} unit(s): {exc}{rb_note}",
        )

    return {
        "backed_up": backed_up,
        "backed_up_symlinks": backed_up_symlinks,
        "created_units": created_units,
        "installed": installed,
    }


def rollback_units(unit_dir: Path, backup_dir: Path) -> dict:
    """Restore original systemd unit files & symlinks from backup_dir, verify SHA-256,
    and remove units that were newly created during install-units.
    """
    unit_dir = Path(unit_dir)
    backup_dir = Path(backup_dir)
    _reject_symlink_ancestors(unit_dir, "unit-dir")
    _reject_symlink_ancestors(backup_dir, "backup-dir")
    require(unit_dir.is_dir(), f"missing or non-directory unit-dir: {unit_dir}")
    meta_path = backup_dir / "units_backup.json"
    require(meta_path.is_file() and not meta_path.is_symlink(), f"missing or symlink backup manifest: {meta_path}")
    meta = json.loads(meta_path.read_text(encoding="utf-8"))
    backed_up = meta.get("backed_up_units", {})
    backed_up_symlinks = meta.get("backed_up_symlinks", {})
    created_units = meta.get("created_units", [])
    require(
        isinstance(backed_up, dict) and isinstance(backed_up_symlinks, dict) and isinstance(created_units, list),
        f"malformed backup manifest: {meta_path}",
    )
    all_names = list(backed_up.keys()) + list(backed_up_symlinks.keys()) + list(created_units)
    for name in all_names:
        _validate_unit_name(name)
    require(len(all_names) == len(set(all_names)), f"overlapping unit entries in backup manifest: {meta_path}")

    # Pre-validate all backup files and targets before mutating unit_dir
    for name, expected_sha in sorted(backed_up.items()):
        src = backup_dir / name
        require(src.is_file() and not src.is_symlink(), f"missing or symlink backup unit: {src}")
        require(sha256_file(src) == expected_sha, f"backup SHA-256 mismatch for {name}")
        dst = unit_dir / name
        require(not (dst.exists() and not dst.is_symlink() and dst.is_dir()), f"refusing directory at unit path: {dst}")
    for name, link_target in sorted(backed_up_symlinks.items()):
        require(isinstance(link_target, str) and bool(link_target), f"invalid symlink target for {name}")
        dst = unit_dir / name
        require(not (dst.exists() and not dst.is_symlink() and dst.is_dir()), f"refusing directory at unit path: {dst}")
    for name in created_units:
        dst = unit_dir / name
        require(not (dst.exists() and not dst.is_symlink() and dst.is_dir()), f"refusing to remove directory unit: {dst}")

    restored = {}
    for name, expected_sha in sorted(backed_up.items()):
        src = backup_dir / name
        dst = unit_dir / name
        _atomic_copy_file(src, dst, allow_replace_symlink=True)
        actual_sha = sha256_file(dst)
        require(actual_sha == expected_sha, f"restored unit SHA-256 mismatch for {name}")
        restored[name] = actual_sha

    restored_symlinks = {}
    for name, link_target in sorted(backed_up_symlinks.items()):
        dst = unit_dir / name
        _atomic_symlink(link_target, dst, replace_regular=True)
        require(dst.is_symlink() and os.readlink(str(dst)) == link_target, f"restored symlink mismatch for {name}")
        restored_symlinks[name] = link_target

    removed_created = []
    for name in sorted(created_units):
        dst = unit_dir / name
        if dst.is_symlink() or dst.is_file():
            dst.unlink()
            removed_created.append(name)

    return {
        "restored": restored,
        "restored_symlinks": restored_symlinks,
        "removed_created": removed_created,
    }


def host_ipdatacloud(src_dat: Path, shared_geoip_dir: Path, target_conf_dirs: list) -> dict:
    """Verify source ipdatacloud_cn_city.dat, reject symlink ancestors/targets, stage it atomically
    under shared_geoip_dir, and atomically deploy into target conf dirs.
    """
    src_dat = Path(src_dat)
    shared_geoip_dir = Path(shared_geoip_dir)
    _reject_symlink_ancestors(src_dat, "source-ipdatacloud")
    meta = verify_ipdatacloud_dat(src_dat)
    _reject_symlink_ancestors(shared_geoip_dir, "shared-geoip-dir")
    require(not (shared_geoip_dir.exists() and not shared_geoip_dir.is_dir()), f"shared-geoip-dir is not a directory: {shared_geoip_dir}")

    hosted = Path(os.path.abspath(str(shared_geoip_dir))) / "ipdatacloud_cn_city.dat"
    require(not hosted.is_symlink(), f"refusing symlink hosted ipdatacloud file: {hosted}")
    require(not (hosted.exists() and hosted.is_dir()), f"refusing directory at hosted ipdatacloud path: {hosted}")

    validated_targets = []
    for d in target_conf_dirs:
        p = Path(d)
        _reject_symlink_ancestors(p, "target-conf-dir")
        require(not (p.exists() and not p.is_dir()), f"target-conf-dir is not a directory: {p}")
        dst = Path(os.path.abspath(str(p))) / "ipdatacloud_cn_city.dat"
        require(not dst.is_symlink(), f"refusing symlink target ipdatacloud file: {dst}")
        require(not (dst.exists() and dst.is_dir()), f"refusing directory at target ipdatacloud path: {dst}")
        validated_targets.append((p, dst))

    shared_geoip_dir.mkdir(parents=True, exist_ok=True)
    if src_dat.resolve() != hosted.resolve():
        _atomic_copy_file(src_dat, hosted)
    require(not hosted.is_symlink() and sha256_file(hosted) == meta["sha256"], "hosted ipdatacloud copy SHA-256 mismatch")

    deployed = []
    for p, dst in validated_targets:
        p.mkdir(parents=True, exist_ok=True)
        if hosted.resolve() != dst.resolve():
            _atomic_copy_file(hosted, dst)
        require(not dst.is_symlink() and sha256_file(dst) == meta["sha256"], f"deployed ipdatacloud SHA-256 mismatch: {dst}")
        deployed.append(str(dst))
    return {"source": meta, "hosted": str(hosted), "deployed": deployed}


def _check_no_symlink_under(base_resolved: Path, rel_parts: tuple, label: str) -> Path:
    cur = base_resolved
    for part in rel_parts:
        cur = cur / part
        require(not cur.is_symlink(), f"refusing symlink in release tree for {label}: {cur}")
    return cur


def prepare_service_dirs(
    runtime_root: Path,
    release_current: Path = None,
    copy_web: bool = False,
) -> dict:
    """Prepare isolated persistent data/<svc> and env-conf/<svc> directories directly from the
    packaged release tree with full pre-validation, symlink ancestor guards, staged atomic swap,
    and absolute Path.resolve() symlinks:
      - env-conf/chat starts from <current>/services/game-server/conf (1.3.885 assembled XML base),
        and overlays ONLY services/chat-server/conf/{system.conf,log4j.properties}.
      - data/<svc>/conf symlinks to resolved env-conf/<svc> (outside current/ so switches preserve state).
      - data/<svc>/web either symlinks to resolved <current>/<mod>/web (default) or copies it (--copy-web
        for isolated rehearsal where datasource XML points strictly to an isolated MySQL instance).
    """
    rt = Path(runtime_root)
    _reject_symlink_ancestors(rt, "runtime-root")
    require(not (rt.exists() and not rt.is_dir()), f"runtime-root is not a directory: {rt}")

    cur_raw = Path(release_current) if release_current else (rt / "current")
    _reject_symlink_ancestors(cur_raw, "release-current", allow_terminal_symlink=True)
    require(cur_raw.exists() and cur_raw.is_dir(), f"release current dir missing: {cur_raw}")
    cur_resolved = cur_raw.resolve()

    env_conf = rt / "env-conf"
    data_root = rt / "data"
    _reject_symlink_ancestors(env_conf, "env-conf")
    _reject_symlink_ancestors(data_root, "data-root")
    require(not (env_conf.exists() and not env_conf.is_dir()), f"env-conf is not a directory: {env_conf}")
    require(not (data_root.exists() and not data_root.is_dir()), f"data-root is not a directory: {data_root}")

    svc_mod_map = {
        "sso": "services/sso-server",
        "payment": "services/payment-server",
        "gameserver": "services/game-server",
        "chat": "services/chat-server",
        "gmtool": "services/ops/gm-tool",
    }
    gs_conf = _check_no_symlink_under(cur_resolved, ("services", "game-server", "conf"), "game-server conf")
    require(gs_conf.is_dir(), f"missing assembled game-server conf: {gs_conf}")

    # Phase 1a: Pre-validate all 5 services' source conf/web directories & mina-core deps consistency before any mutation
    verify_release_mina_consistency(cur_resolved)
    src_plan = {}
    for svc_k, mod_rel in svc_mod_map.items():
        mod_parts = tuple(Path(mod_rel).parts)
        csrc = _check_no_symlink_under(cur_resolved, (*mod_parts, "conf"), f"{svc_k} conf")
        wsrc = _check_no_symlink_under(cur_resolved, (*mod_parts, "web"), f"{svc_k} web")
        require(csrc.is_dir(), f"missing conf dir for {svc_k}: {csrc}")
        require(wsrc.is_dir(), f"missing web dir for {svc_k}: {wsrc}")
        src_plan[svc_k] = (csrc, wsrc)

    # Phase 1b: Pre-validate all destination paths (reject symlink ancestors & unmanaged real dirs)
    extra_subdirs = {
        "gameserver": ("logs", "battle_report", "battle_request"),
        "gmtool": ("logs", "upload"),
    }
    for svc_k in svc_mod_map:
        cdst = env_conf / svc_k
        ddst = data_root / svc_k
        _reject_symlink_ancestors(cdst, f"env-conf/{svc_k}")
        _reject_symlink_ancestors(ddst, f"data/{svc_k}")
        if cdst.exists():
            require(cdst.is_dir(), f"env-conf/{svc_k} is not a directory: {cdst}")
            entries = list(cdst.iterdir())
            if entries and not (cdst / MANAGED_ENV_CONF_MARKER).is_file():
                require(
                    False,
                    f"refusing to overwrite unmanaged non-empty directory env-conf/{svc_k}: {cdst}",
                )
        if ddst.exists():
            require(ddst.is_dir(), f"data/{svc_k} is not a directory: {ddst}")
        for sub in extra_subdirs.get(svc_k, ("logs",)):
            sp = ddst / sub
            require(not sp.is_symlink(), f"refusing symlink runtime subdir: {sp}")
            require(not (sp.exists() and not sp.is_dir()), f"runtime subdir is not a directory: {sp}")
        conf_link = ddst / "conf"
        if conf_link.exists() and not conf_link.is_symlink():
            require(False, f"refusing to overwrite non-symlink data/{svc_k}/conf: {conf_link}")
        web_dst = ddst / "web"
        if web_dst.exists() and not web_dst.is_symlink():
            if not copy_web:
                require(False, f"refusing to overwrite non-symlink data/{svc_k}/web: {web_dst}")
            require(
                web_dst.is_dir() and (web_dst / MANAGED_WEB_MARKER).is_file(),
                f"refusing to overwrite unmanaged real directory data/{svc_k}/web: {web_dst}",
            )

    # Phase 2: Stage all 5 services in isolated staging dirs, then atomically swap with rollback on error
    env_conf.mkdir(parents=True, exist_ok=True)
    data_root.mkdir(parents=True, exist_ok=True)
    rt_abs = rt.resolve()
    env_conf_abs = rt_abs / "env-conf"
    data_root_abs = rt_abs / "data"

    staging_root = Path(tempfile.mkdtemp(prefix=".staging-env-conf-", dir=str(env_conf_abs)))
    backup_root = Path(tempfile.mkdtemp(prefix=".prev-env-conf-", dir=str(env_conf_abs)))
    web_staging_root = Path(tempfile.mkdtemp(prefix=".staging-web-", dir=str(data_root_abs))) if copy_web else None
    web_backup_root = Path(tempfile.mkdtemp(prefix=".prev-web-", dir=str(data_root_abs))) if copy_web else None

    swapped_conf = []
    swapped_conf_links = []
    swapped_web = []
    chat_modes = {}
    try:
        for svc_k, (csrc, wsrc) in src_plan.items():
            staged_conf = staging_root / svc_k
            if svc_k == "chat":
                shutil.copytree(gs_conf, staged_conf)
                overlaid = []
                for fn in CHAT_OVERLAY_FILES:
                    src_f = csrc / fn
                    if src_f.is_file():
                        shutil.copy2(src_f, staged_conf / fn)
                        overlaid.append(fn)
                chat_modes[svc_k] = {"base": "services/game-server/conf", "overlay_files": overlaid}
            else:
                shutil.copytree(csrc, staged_conf)
                chat_modes[svc_k] = None
            (staged_conf / MANAGED_ENV_CONF_MARKER).write_text(
                json.dumps({"managed_by": "prepare_runtime_env.py", "service": svc_k}, indent=2) + "\n",
                encoding="utf-8",
                newline="\n",
            )
            if copy_web:
                staged_web = web_staging_root / svc_k
                shutil.copytree(wsrc, staged_web)
                (staged_web / MANAGED_WEB_MARKER).write_text(
                    json.dumps({"managed_by": "prepare_runtime_env.py", "service": svc_k}, indent=2) + "\n",
                    encoding="utf-8",
                    newline="\n",
                )

        # Create persistent runtime subdirs
        for svc_k in svc_mod_map:
            ddst = data_root_abs / svc_k
            for sub in extra_subdirs.get(svc_k, ("logs",)):
                (ddst / sub).mkdir(parents=True, exist_ok=True)

        # Atomic swap of env-conf/<svc>
        for svc_k in svc_mod_map:
            cdst = env_conf_abs / svc_k
            had_prev = cdst.exists()
            if had_prev:
                os.rename(cdst, backup_root / svc_k)
                swapped_conf.append((svc_k, True))
                os.rename(staging_root / svc_k, cdst)
            else:
                os.rename(staging_root / svc_k, cdst)
                swapped_conf.append((svc_k, False))

        # Wire absolute symlinks for data/<svc>/conf and data/<svc>/web (or swap staged web copy)
        for svc_k, (_, wsrc) in src_plan.items():
            ddst = data_root_abs / svc_k
            cdst_abs = (env_conf_abs / svc_k).resolve()
            conf_link = ddst / "conf"
            prev_conf_link = os.readlink(str(conf_link)) if conf_link.is_symlink() else None
            _atomic_symlink(str(cdst_abs), conf_link)
            swapped_conf_links.append((svc_k, prev_conf_link))

            web_dst = ddst / "web"
            if copy_web:
                if web_dst.is_symlink():
                    old_target = os.readlink(str(web_dst))
                    web_dst.unlink()
                    swapped_web.append((svc_k, "symlink", old_target))
                    os.rename(web_staging_root / svc_k, web_dst)
                elif web_dst.exists():
                    os.rename(web_dst, web_backup_root / svc_k)
                    swapped_web.append((svc_k, "dir", None))
                    os.rename(web_staging_root / svc_k, web_dst)
                else:
                    os.rename(web_staging_root / svc_k, web_dst)
                    swapped_web.append((svc_k, "none", None))
            else:
                prev_web_link = os.readlink(str(web_dst)) if web_dst.is_symlink() else None
                _atomic_symlink(str(wsrc.resolve()), web_dst)
                swapped_web.append((svc_k, "symlink" if prev_web_link is not None else "none", prev_web_link))
    except BaseException:
        for svc_k, prev_kind, prev_val in reversed(swapped_web):
            web_dst = data_root_abs / svc_k / "web"
            try:
                if web_dst.is_symlink():
                    web_dst.unlink()
                elif web_dst.exists() and web_staging_root is not None:
                    os.rename(web_dst, web_staging_root / svc_k)
                if prev_kind == "dir" and web_backup_root is not None and (web_backup_root / svc_k).exists():
                    os.rename(web_backup_root / svc_k, web_dst)
                elif prev_kind == "symlink" and prev_val is not None:
                    _atomic_symlink(prev_val, web_dst)
            except BaseException:
                pass
        for svc_k, prev_conf_link in reversed(swapped_conf_links):
            conf_link = data_root_abs / svc_k / "conf"
            try:
                if prev_conf_link is not None:
                    _atomic_symlink(prev_conf_link, conf_link)
                elif conf_link.is_symlink():
                    conf_link.unlink()
            except BaseException:
                pass
        for svc_k, had_prev in reversed(swapped_conf):
            cdst = env_conf_abs / svc_k
            try:
                if cdst.exists() and not cdst.is_symlink():
                    os.rename(cdst, staging_root / svc_k)
                if had_prev and (backup_root / svc_k).exists():
                    os.rename(backup_root / svc_k, cdst)
            except BaseException:
                pass
        raise
    finally:
        for tmp_dir in (staging_root, backup_root, web_staging_root, web_backup_root):
            if tmp_dir is not None and tmp_dir.exists():
                shutil.rmtree(tmp_dir, ignore_errors=True)

    summary = {"runtime_root": str(rt_abs), "services": {}}
    for svc_k in svc_mod_map:
        cdst = (env_conf_abs / svc_k).resolve()
        ddst = (data_root_abs / svc_k).resolve()
        chat_mode = chat_modes[svc_k]
        summary["services"][svc_k] = {
            "env_conf": str(cdst),
            "data_dir": str(ddst),
            "web_mode": "copy" if copy_web else "symlink",
            "conf_file_count": sum(1 for f in cdst.rglob("*") if f.is_file() and f.name != MANAGED_ENV_CONF_MARKER),
            **({"chat_conf_composition": chat_mode} if chat_mode else {}),
        }
    return summary


def main() -> int:
    ap = argparse.ArgumentParser(description="Phase 13-B runtime environment preparation & rollback tool")
    sub = ap.add_subparsers(dest="cmd", required=True)

    p_dirs = sub.add_parser("prepare-service-dirs", help="Stage isolated data/<svc> and env-conf/<svc> (including aoz-chat conf base+overlay)")
    p_dirs.add_argument("--runtime-root", required=True)
    p_dirs.add_argument("--release-current", default=None)
    p_dirs.add_argument("--copy-web", action="store_true")

    p_ip = sub.add_parser("host-ipdatacloud", help="Verify & externalize ipdatacloud_cn_city.dat")
    p_ip.add_argument("--source", required=True)
    p_ip.add_argument("--shared-dir", required=True)
    p_ip.add_argument("--target-conf", action="append", required=True)

    p_units = sub.add_parser("install-units", help="Backup & render controlled AOZ systemd units")
    p_units.add_argument("--runtime-root", required=True)
    p_units.add_argument("--cdn-dir", required=True)
    p_units.add_argument("--unit-dir", required=True)
    p_units.add_argument("--backup-dir", required=True)

    p_rb = sub.add_parser("rollback-units", help="Restore backed-up systemd units with SHA-256 verification")
    p_rb.add_argument("--unit-dir", required=True)
    p_rb.add_argument("--backup-dir", required=True)

    p_sql = sub.add_parser("render-mumu-sql", help="Render MuMu 12 (10.0.2.2) routing apply/rollback SQL")
    p_sql.add_argument("--out-dir", required=True)
    p_sql.add_argument("--cdn-url", default=DEFAULT_MUMU_CDN_URL)
    p_sql.add_argument("--ext-ip", default=DEFAULT_MUMU_HOST)

    args = ap.parse_args()
    if args.cmd == "prepare-service-dirs":
        res = prepare_service_dirs(
            Path(args.runtime_root),
            Path(args.release_current) if args.release_current else None,
            copy_web=args.copy_web,
        )
        print(json.dumps(res, indent=2, ensure_ascii=False))
        return 0
    if args.cmd == "host-ipdatacloud":
        res = host_ipdatacloud(Path(args.source), Path(args.shared_dir), args.target_conf)
        print(json.dumps(res, indent=2, ensure_ascii=False))
        return 0
    if args.cmd == "install-units":
        units = render_systemd_units(args.runtime_root, args.cdn_dir)
        res = backup_and_install_units(Path(args.unit_dir), Path(args.backup_dir), units)
        print(json.dumps(res, indent=2, ensure_ascii=False))
        return 0
    if args.cmd == "rollback-units":
        res = rollback_units(Path(args.unit_dir), Path(args.backup_dir))
        print(json.dumps(res, indent=2, ensure_ascii=False))
        return 0
    if args.cmd == "render-mumu-sql":
        out = Path(args.out_dir)
        _reject_symlink_ancestors(out, "out-dir")
        require(not (out.exists() and not out.is_dir()), f"out-dir is not a directory: {out}")
        sqls = render_mumu_routing_sql(cdn_url=args.cdn_url, ext_ip=args.ext_ip)
        out.mkdir(parents=True, exist_ok=True)
        _atomic_write_text(out / "mumu_10_0_2_2_apply.sql", sqls["apply_sql"])
        _atomic_write_text(out / "mumu_10_0_2_2_rollback.sql", sqls["rollback_sql"])
        print(json.dumps({"written": [str(out / "mumu_10_0_2_2_apply.sql"), str(out / "mumu_10_0_2_2_rollback.sql")]}, indent=2))
        return 0
    return 1


if __name__ == "__main__":
    sys.exit(main())
