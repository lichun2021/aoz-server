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
import json
import os
import re
import shutil
import sys
from pathlib import Path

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
CHAT_OVERLAY_FILES = ("system.conf", "log4j.properties")


def require(cond: bool, msg: str) -> None:
    if not cond:
        raise SystemExit(f"ENV_PREP_ERROR: {msg}")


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


def filter_deps_cp_entries(raw_cp: str, release_root: str = "") -> list:
    """Parse deps.cp and strip any doomsday-framework-*.jar so current/framework/target/classes
    always owns framework bytecode without shadowing.
    """
    sep = ";" if ";" in raw_cp and ":" not in raw_cp.split(";")[0] else ":"
    entries = [e.strip() for e in raw_cp.split(sep) if e.strip()]
    out = []
    for entry in entries:
        if BLOCKED_FRAMEWORK_JAR_RE.search(entry):
            continue
        out.append(entry)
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
ExecStartPre=/bin/bash -c 'for i in $(seq 1 30); do ss -tln | grep -q ":{p['sso_http']} " && exit 0; sleep 1; done'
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
    """Backup existing unit files (if any) into backup_dir with SHA-256 manifest, then write new units."""
    require(not unit_dir.is_symlink(), f"refusing symlink unit-dir: {unit_dir}")
    require(not backup_dir.is_symlink(), f"refusing symlink backup-dir: {backup_dir}")
    unit_dir.mkdir(parents=True, exist_ok=True)
    backup_dir.mkdir(parents=True, exist_ok=True)
    backed_up = {}
    for name in sorted(units):
        dst = unit_dir / name
        if dst.is_file() and not dst.is_symlink():
            bk = backup_dir / name
            shutil.copy2(dst, bk)
            backed_up[name] = sha256_file(bk)
    (backup_dir / "units_backup.json").write_text(
        json.dumps({"backed_up_units": backed_up}, indent=2) + "\n", encoding="utf-8"
    )
    installed = {}
    for name, content in sorted(units.items()):
        dst = unit_dir / name
        tmp = unit_dir / (name + ".tmp")
        tmp.write_text(content, encoding="utf-8", newline="\n")
        os.replace(tmp, dst)
        installed[name] = sha256_file(dst)
    return {"backed_up": backed_up, "installed": installed}


def rollback_units(unit_dir: Path, backup_dir: Path) -> dict:
    """Restore original systemd unit files from backup_dir and verify SHA-256."""
    meta_path = backup_dir / "units_backup.json"
    require(meta_path.is_file(), f"missing backup manifest: {meta_path}")
    meta = json.loads(meta_path.read_text(encoding="utf-8"))
    backed_up = meta.get("backed_up_units", {})
    restored = {}
    for name, expected_sha in sorted(backed_up.items()):
        src = backup_dir / name
        require(src.is_file(), f"missing backup unit: {src}")
        require(sha256_file(src) == expected_sha, f"backup SHA-256 mismatch for {name}")
        dst = unit_dir / name
        tmp = unit_dir / (name + ".tmp")
        shutil.copy2(src, tmp)
        os.replace(tmp, dst)
        restored[name] = sha256_file(dst)
    return {"restored": restored}


def host_ipdatacloud(src_dat: Path, shared_geoip_dir: Path, target_conf_dirs: list) -> dict:
    """Verify source ipdatacloud_cn_city.dat, stage it under shared_geoip_dir, and copy into target conf dirs."""
    meta = verify_ipdatacloud_dat(src_dat)
    shared_geoip_dir.mkdir(parents=True, exist_ok=True)
    hosted = shared_geoip_dir / "ipdatacloud_cn_city.dat"
    if src_dat.resolve() != hosted.resolve():
        shutil.copy2(src_dat, hosted)
    require(sha256_file(hosted) == meta["sha256"], "hosted ipdatacloud copy SHA-256 mismatch")
    deployed = []
    for d in target_conf_dirs:
        p = Path(d)
        p.mkdir(parents=True, exist_ok=True)
        dst = p / "ipdatacloud_cn_city.dat"
        shutil.copy2(hosted, dst)
        require(sha256_file(dst) == meta["sha256"], f"deployed ipdatacloud SHA-256 mismatch: {dst}")
        deployed.append(str(dst))
    return {"source": meta, "hosted": str(hosted), "deployed": deployed}


def prepare_service_dirs(
    runtime_root: Path,
    release_current: Path = None,
    copy_web: bool = False,
) -> dict:
    """Prepare isolated persistent data/<svc> and env-conf/<svc> directories directly from the
    packaged release tree, including the required aoz-chat conf layout:
      - env-conf/chat starts from <current>/services/game-server/conf (1.3.885 assembled XML base),
        and overlays ONLY services/chat-server/conf/{system.conf,log4j.properties}.
      - data/<svc>/conf symlinks to env-conf/<svc> (outside current/ so switches preserve state).
      - data/<svc>/web either symlinks to <current>/<mod>/web (default) or copies it (--copy-web
        for isolated rehearsal where datasource XML points strictly to an isolated MySQL instance).
    """
    rt = Path(runtime_root)
    cur = Path(release_current) if release_current else (rt / "current")
    require(cur.exists() and cur.is_dir(), f"release current dir missing: {cur}")
    env_conf = rt / "env-conf"
    data_root = rt / "data"
    svc_mod_map = {
        "sso": "services/sso-server",
        "payment": "services/payment-server",
        "gameserver": "services/game-server",
        "chat": "services/chat-server",
        "gmtool": "services/ops/gm-tool",
    }
    gs_conf = cur / "services/game-server/conf"
    require(gs_conf.is_dir(), f"missing assembled game-server conf: {gs_conf}")

    summary = {"runtime_root": str(rt), "services": {}}
    for svc_k, mod_rel in svc_mod_map.items():
        csrc = cur / mod_rel / "conf"
        wsrc = cur / mod_rel / "web"
        require(csrc.is_dir(), f"missing conf dir for {svc_k}: {csrc}")
        require(wsrc.is_dir(), f"missing web dir for {svc_k}: {wsrc}")

        cdst = env_conf / svc_k
        ddst = data_root / svc_k
        (ddst / "logs").mkdir(parents=True, exist_ok=True)
        if svc_k == "gameserver":
            (ddst / "battle_report").mkdir(parents=True, exist_ok=True)
            (ddst / "battle_request").mkdir(parents=True, exist_ok=True)
        elif svc_k == "gmtool":
            (ddst / "upload").mkdir(parents=True, exist_ok=True)

        if cdst.exists():
            shutil.rmtree(cdst)
        if svc_k == "chat":
            shutil.copytree(gs_conf, cdst)
            overlaid = []
            for fn in CHAT_OVERLAY_FILES:
                src_f = csrc / fn
                if src_f.is_file():
                    shutil.copy2(src_f, cdst / fn)
                    overlaid.append(fn)
            chat_mode = {"base": "services/game-server/conf", "overlay_files": overlaid}
        else:
            shutil.copytree(csrc, cdst)
            chat_mode = None

        conf_link = ddst / "conf"
        if conf_link.is_symlink() or conf_link.exists():
            if conf_link.is_symlink() or conf_link.is_file():
                conf_link.unlink()
            else:
                shutil.rmtree(conf_link)
        os.symlink(str(cdst), str(conf_link))

        web_dst = ddst / "web"
        if web_dst.is_symlink() or web_dst.exists():
            if web_dst.is_symlink() or web_dst.is_file():
                web_dst.unlink()
            else:
                shutil.rmtree(web_dst)
        if copy_web:
            shutil.copytree(wsrc, web_dst)
        else:
            os.symlink(str(wsrc), str(web_dst))

        summary["services"][svc_k] = {
            "env_conf": str(cdst),
            "data_dir": str(ddst),
            "web_mode": "copy" if copy_web else "symlink",
            "conf_file_count": sum(1 for _ in cdst.rglob("*") if _.is_file()),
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
        out.mkdir(parents=True, exist_ok=True)
        sqls = render_mumu_routing_sql(cdn_url=args.cdn_url, ext_ip=args.ext_ip)
        (out / "mumu_10_0_2_2_apply.sql").write_text(sqls["apply_sql"], encoding="utf-8", newline="\n")
        (out / "mumu_10_0_2_2_rollback.sql").write_text(sqls["rollback_sql"], encoding="utf-8", newline="\n")
        print(json.dumps({"written": [str(out / "mumu_10_0_2_2_apply.sql"), str(out / "mumu_10_0_2_2_rollback.sql")]}, indent=2))
        return 0
    return 1


if __name__ == "__main__":
    sys.exit(main())
