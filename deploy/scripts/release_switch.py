#!/usr/bin/env python3
"""Controlled single-server release provenance, packaging, timestamped backup,
atomic switch, hard-timeout health-probe verification, and one-click rollback
with SHA-256, dependency JAR, 6-anchor/20-XML, 33-SQL & same-tree enforcement.

Designed for both isolated staging rehearsals (Phase 13-A) and controlled deployment (Phase 13-B).
Never defaults to live /opt/aoz-runtime; target root must always be explicitly passed.
"""
import argparse
import datetime
import hashlib
import io
import json
import os
import shutil
import signal
import stat
import subprocess
import sys
import tarfile
import tempfile
import time
import xml.etree.ElementTree as ET
from pathlib import Path

if os.name == "nt":
    import msvcrt
else:
    import fcntl

RELEASE_TOOL_ID = "aoz-release-switch"
PROVENANCE_TOOL_ID = "aoz-release-switch-provenance"
EXPECTED_MINA_CORE_VERSION = "2.0.9"

REQUIRED_SINGLE_SERVER_MODULES = [
    "framework",
    "services/sso-server",
    "services/payment-server",
    "services/game-server",
    "services/chat-server",
    "services/ops/gm-tool",
    "services/cross/cross-kingdom-war",
]

RUNTIME_JAVA_5_MODULES = [
    "services/sso-server",
    "services/payment-server",
    "services/game-server",
    "services/chat-server",
    "services/ops/gm-tool",
]

SINGLE_SERVER_8_SERVICES = [
    "mysql",
    "memcached",
    "aoz-sso",
    "aoz-payment",
    "aoz-gameserver",
    "aoz-chat",
    "aoz-gmtool",
    "aoz-cdn",
]

REQUIRED_EXECUTABLE_SCRIPTS = [
    "deploy/manage.sh",
    "deploy/scripts/manage.sh",
    "deploy/scripts/release_switch.sh",
    "deploy/scripts/run_migrations.sh",
]

REQUIRED_DEPLOY_ARTIFACTS = [
    "deploy/manage.sh",
    "deploy/scripts/manage.sh",
    "deploy/scripts/release_switch.sh",
    "deploy/scripts/run_migrations.sh",
    "deploy/scripts/migrations.py",
    "deploy/scripts/migrations.sha256",
    "deploy/scripts/f01.sha256",
    "deploy/scripts/reconcile_preledger.sql",
    "deploy/scripts/reconcile_opening.sql",
    "deploy/scripts/assemble_conf.py",
    "deploy/scripts/release_switch.py",
    "deploy/conf-overlay/manifest.json",
    "deploy/conf-overlay/overlay.sha256",
]

SINGLE_SERVER_DESCRIPTORS = {
    "scope": "single-server-8-services-only",
    "excluded_cross_server_processes": 9,
    "services": [
        {"name": "mysql", "kind": "infrastructure", "default_ports": [3306]},
        {"name": "memcached", "kind": "infrastructure", "default_ports": [11211]},
        {"name": "aoz-sso", "kind": "java", "module": "services/sso-server", "main_class": "com.camelgames.doomsdayserver.sso.Bootstrap", "default_ports": [9621]},
        {"name": "aoz-payment", "kind": "java", "module": "services/payment-server", "main_class": "com.camelgames.doomsdayserver.payment.Bootstrap", "default_ports": [9521]},
        {"name": "aoz-gameserver", "kind": "java", "module": "services/game-server", "main_class": "com.camelgames.doomsdayserver.Bootstrap", "default_ports": [9721, 9722]},
        {"name": "aoz-chat", "kind": "java", "module": "services/chat-server", "main_class": "com.camelgames.chatserver.Bootstrap", "default_ports": [9801, 9802]},
        {"name": "aoz-gmtool", "kind": "java", "module": "services/ops/gm-tool", "main_class": "com.camelgames.slg.gmtools.Bootstrap", "default_ports": [8080]},
        {"name": "aoz-cdn", "kind": "http-static", "default_ports": [8088]},
    ],
    "non_deployed_core_aligned_modules": [
        {"module": "framework", "role": "shared library compiled and loaded by game-server/payment-server/sso-server"},
        {"module": "services/cross/cross-kingdom-war", "role": "same-tree protocol/schema companion (NOT deployed as standalone cross-server process)"},
    ],
}


class _SwitchInterrupted(BaseException):
    """Raised on SIGTERM/SIGINT during critical switch/rollback so cleanup always runs."""


def _fs(path: Path) -> str:
    """Return OS-safe path string (uses \\\\?\\ prefix on Windows to avoid MAX_PATH 260 failures)."""
    s = os.path.abspath(str(path))
    if os.name == "nt" and not s.startswith("\\\\?\\"):
        if s.startswith("\\\\"):
            return "\\\\?\\UNC\\" + s[2:]
        return "\\\\?\\" + s
    return s


def _copytree(src: Path, dst: Path, ignore=None) -> None:
    shutil.copytree(_fs(src), _fs(dst), ignore=ignore)


def _rmtree(path: Path) -> None:
    if path.is_symlink():
        raise SystemExit(f"Refusing to rmtree symlink: {path}")
    if path.exists():
        shutil.rmtree(_fs(path))


def _paths_overlap(a: Path, b: Path) -> bool:
    ra = a.resolve()
    rb = b.resolve()
    return ra == rb or ra in rb.parents or rb in ra.parents


SYSTEM_SYMLINK_ANCESTORS = {"/tmp", "/var", "/var/tmp", "/var/run", "/run", "/bin", "/sbin", "/lib", "/lib64"}


def _reject_symlink_ancestors(target_path: Path, label: str) -> None:
    """Reject target_path itself or any non-system ancestor directory that is a symlink."""
    p = Path(os.path.abspath(str(target_path)))
    if p.is_symlink():
        raise SystemExit(f"Refusing symlink {label} path: {p}")
    for anc in p.parents:
        if anc == anc.parent:
            break
        if anc.is_symlink():
            anc_posix = anc.as_posix().rstrip("/")
            if anc_posix not in SYSTEM_SYMLINK_ANCESTORS:
                raise SystemExit(f"Refusing {label} under symlinked ancestor directory: {anc}")


def _reject_symlinks_in_tree(root: Path, label: str) -> None:
    if root.is_symlink():
        raise SystemExit(f"Refusing symlink for {label}: {root}")
    root_resolved = root.resolve()
    for dirpath, dirnames, filenames in os.walk(_fs(root), followlinks=False):
        for name in list(dirnames) + list(filenames):
            raw = os.path.join(dirpath, name)
            if raw.startswith("\\\\?\\"):
                raw = raw[4:]
            entry = Path(raw)
            if entry.is_symlink():
                target = os.readlink(str(entry))
                try:
                    resolved = entry.resolve()
                except Exception:
                    resolved = None
                if resolved is None or (resolved != root_resolved and root_resolved not in resolved.parents):
                    raise SystemExit(f"Refusing external symlink inside {label}: {entry} -> {target}")
                raise SystemExit(f"Refusing symlink inside {label}: {entry} -> {target}")


def sha256_bytes(data: bytes) -> str:
    return hashlib.sha256(data).hexdigest()


def sha256_file(path: Path) -> str:
    h = hashlib.sha256()
    with open(_fs(path), "rb") as f:
        for chunk in iter(lambda: f.read(65536), b""):
            h.update(chunk)
    return h.hexdigest()


def _canonical_json_bytes(obj: dict) -> bytes:
    return json.dumps(obj, sort_keys=True, separators=(",", ":"), ensure_ascii=False).encode("utf-8")


def compute_classes_manifest_sha256(classes_dir: Path) -> tuple:
    rel_pairs = []
    classes_resolved = classes_dir.resolve()
    for dp, dns, fns in os.walk(_fs(classes_resolved), followlinks=False):
        dns.sort()
        for fn in sorted(fns):
            if fn.endswith(".class"):
                raw_p = os.path.join(dp, fn)
                if raw_p.startswith("\\\\?\\"):
                    raw_p = raw_p[4:]
                cf = Path(raw_p)
                rel_pairs.append((cf.relative_to(classes_resolved).as_posix(), cf))
    # Sort strictly by POSIX relative path string for cross-OS determinism (Windows vs Linux)
    rel_pairs.sort(key=lambda pair: pair[0])
    lines = [f"{sha256_file(cf)}  {rel}" for rel, cf in rel_pairs]
    return len(rel_pairs), hashlib.sha256("\n".join(lines).encode("utf-8")).hexdigest()


def _compute_dir_source_manifest(mod_dir: Path) -> tuple:
    """Compute (file_count, sha256) over module pom.xml + src/** from a filesystem tree."""
    entries = {}
    pom = mod_dir / "pom.xml"
    if pom.is_file():
        entries["pom.xml"] = sha256_file(pom)
    src_dir = mod_dir / "src"
    if src_dir.is_dir():
        src_resolved = src_dir.resolve()
        for dp, dns, fns in os.walk(_fs(src_resolved), followlinks=False):
            dns.sort()
            for fn in sorted(fns):
                raw_p = os.path.join(dp, fn)
                if raw_p.startswith("\\\\?\\"):
                    raw_p = raw_p[4:]
                fp = Path(raw_p)
                rel = "src/" + fp.relative_to(src_resolved).as_posix()
                entries[rel] = sha256_file(fp)
    lines = [f"{entries[k]}  {k}" for k in sorted(entries)]
    return len(entries), hashlib.sha256("\n".join(lines).encode("utf-8")).hexdigest()


def _compute_dir_deploy_manifest(deploy_dir: Path) -> tuple:
    """Compute (file_count, sha256) over deploy/** using exact key format of _compute_archive_digests."""
    entries = {}
    deploy_resolved = deploy_dir.resolve()
    for dp, dns, fns in os.walk(_fs(deploy_resolved), followlinks=False):
        dns.sort()
        for fn in sorted(fns):
            raw_p = os.path.join(dp, fn)
            if raw_p.startswith("\\\\?\\"):
                raw_p = raw_p[4:]
            fp = Path(raw_p)
            if fp.is_symlink():
                raise SystemExit(f"Refusing symlink inside deploy directory: {fp}")
            rel = "deploy/" + fp.relative_to(deploy_resolved).as_posix()
            entries[rel] = sha256_file(fp)
    lines = [f"{entries[k]}  {k}" for k in sorted(entries)]
    return len(entries), hashlib.sha256("\n".join(lines).encode("utf-8")).hexdigest()


def _compute_archive_digests(tar_bytes: bytes) -> dict:
    """Independently hash module sources (pom.xml + src/**) and deploy/** from an immutable git archive tar."""
    mod_entries = {m: {} for m in REQUIRED_SINGLE_SERVER_MODULES}
    deploy_entries = {}
    with tarfile.open(fileobj=io.BytesIO(tar_bytes), mode="r:*") as tf:
        for member in tf.getmembers():
            if not member.isfile():
                continue
            name = member.name.lstrip("./")
            fobj = tf.extractfile(member)
            if fobj is None:
                continue
            digest = sha256_bytes(fobj.read())
            if name.startswith("deploy/"):
                deploy_entries[name] = digest
            for m in REQUIRED_SINGLE_SERVER_MODULES:
                prefix = m + "/"
                if name.startswith(prefix):
                    sub = name[len(prefix):]
                    if sub == "pom.xml" or sub.startswith("src/"):
                        mod_entries[m][sub] = digest
                    break
    modules_out = {}
    for m in REQUIRED_SINGLE_SERVER_MODULES:
        ent = mod_entries[m]
        lines = [f"{ent[k]}  {k}" for k in sorted(ent)]
        modules_out[m] = {
            "source_file_count": len(ent),
            "source_manifest_sha256": hashlib.sha256("\n".join(lines).encode("utf-8")).hexdigest(),
            "pom_sha256": ent.get("pom.xml", ""),
        }
    d_lines = [f"{deploy_entries[k]}  {k}" for k in sorted(deploy_entries)]
    return {
        "source_archive_sha256": sha256_bytes(tar_bytes),
        "modules": modules_out,
        "deploy_file_count": len(deploy_entries),
        "deploy_source_manifest_sha256": hashlib.sha256("\n".join(d_lines).encode("utf-8")).hexdigest(),
        "migrations_sha256_file_digest": deploy_entries.get("deploy/scripts/migrations.sha256", ""),
    }


def _parse_deps_cp(deps_cp_path: Path) -> list:
    raw = deps_cp_path.read_text(encoding="utf-8").strip()
    if not raw:
        raise SystemExit(f"Empty dependency classpath manifest: {deps_cp_path}")
    # Handle Windows ';' or POSIX ':' classpath lists cleanly
    if ";" in raw:
        parts = [p.strip() for p in raw.split(";") if p.strip()]
    else:
        parts = [p.strip() for p in raw.split(":") if p.strip()]
    if not parts:
        raise SystemExit(f"No dependency entries found in: {deps_cp_path}")
    return parts


def _collect_and_verify_module_deps(mod: str, mod_dir: Path, expected_deps: dict = None) -> dict:
    """Verify deps.cp (and gm-tool/lib/*.jar) exist on disk and compute/verify portable SHA-256 digests."""
    deps_cp = mod_dir / "deps.cp"
    if not deps_cp.is_file():
        raise SystemExit(f"Missing required service dependency manifest deps.cp for {mod}")
    entries = _parse_deps_cp(deps_cp)
    jar_digests = {}
    for entry in entries:
        jar_path = Path(entry)
        if not jar_path.is_file() and mod == "services/ops/gm-tool":
            norm_entry = entry.replace("\\", "/")
            if "/services/ops/gm-tool/lib/" in norm_entry:
                cand_lib = mod_dir / "lib" / jar_path.name
                if cand_lib.is_file():
                    jar_path = cand_lib
        if not jar_path.is_file():
            raise SystemExit(f"Missing dependency JAR for {mod}: {entry}")
        if jar_path.stat().st_size <= 0:
            raise SystemExit(f"Empty dependency JAR for {mod}: {entry}")
        jname = jar_path.name
        # Intra-repo Maven-installed JARs (doomsday-*.jar) carry zip mtimes; their bytecode is verified
        # directly via module classes_manifest_sha256. External third-party JARs are pinned by exact SHA-256.
        if jname.startswith("doomsday-"):
            continue
        jar_digests[jname] = sha256_file(jar_path)
    if not jar_digests:
        raise SystemExit(f"No third-party dependency JARs found in deps.cp for {mod}")

    # Enforce single compatible mina-core version matching framework AbstractPollingIoProcessor ABI
    mina_versions = sorted({
        jname[len("mina-core-"):-len(".jar")]
        for jname in jar_digests
        if jname.startswith("mina-core-") and jname.endswith(".jar")
    })
    if len(mina_versions) > 1:
        raise SystemExit(f"Multiple mina-core versions found in deps.cp for {mod}: {mina_versions}")
    if mina_versions and mina_versions[0] != EXPECTED_MINA_CORE_VERSION:
        raise SystemExit(
            f"Incompatible mina-core version in deps.cp for {mod}: {mina_versions[0]} "
            f"(expected {EXPECTED_MINA_CORE_VERSION} for framework ABI)"
        )

    # For gm-tool, also hash all bundled lib/*.jar
    bundled_lib_hashes = {}
    if mod == "services/ops/gm-tool":
        lib_dir = mod_dir / "lib"
        if not lib_dir.is_dir():
            raise SystemExit(f"Missing required lib directory for {mod}")
        jars = sorted(p for p in lib_dir.rglob("*.jar") if p.is_file())
        if not jars:
            raise SystemExit(f"No bundled JARs found in {lib_dir}")
        for jp in jars:
            rel = jp.relative_to(mod_dir).as_posix()
            bundled_lib_hashes[rel] = sha256_file(jp)

    lines = [f"{jar_digests[k]}  jar/{k}" for k in sorted(jar_digests)]
    lines += [f"{bundled_lib_hashes[k]}  {k}" for k in sorted(bundled_lib_hashes)]
    deps_manifest_sha = hashlib.sha256("\n".join(lines).encode("utf-8")).hexdigest()

    if expected_deps is not None:
        exp_jars = expected_deps.get("deps_jar_hashes", {})
        exp_lib = expected_deps.get("bundled_lib_hashes", {})
        if jar_digests != exp_jars:
            missing = sorted(set(exp_jars) - set(jar_digests))
            extra = sorted(set(jar_digests) - set(exp_jars))
            changed = sorted(k for k in set(exp_jars) & set(jar_digests) if exp_jars[k] != jar_digests[k])
            raise SystemExit(
                f"Dependency JAR mismatch for {mod}: missing={missing[:3]}, extra={extra[:3]}, changed={changed[:3]}"
            )
        if bundled_lib_hashes != exp_lib:
            raise SystemExit(f"Bundled lib JAR mismatch for {mod}")
        if deps_manifest_sha != expected_deps.get("deps_manifest_sha256"):
            raise SystemExit(f"Dependency manifest digest mismatch for {mod}")

    return {
        "deps_jar_count": len(jar_digests),
        "deps_jar_hashes": jar_digests,
        "bundled_lib_hashes": bundled_lib_hashes,
        "deps_manifest_sha256": deps_manifest_sha,
    }


def _verify_sql_migrations(deploy_dir: Path, expected_sha_file_digest: str = None) -> dict:
    """Verify all 33 V001-V033 SQL migration files individually against deploy/scripts/migrations.sha256."""
    sha_file = deploy_dir / "scripts" / "migrations.sha256"
    sql_dir = deploy_dir / "sql"
    if not sha_file.is_file():
        raise SystemExit(f"Missing migrations.sha256: {sha_file}")
    if not sql_dir.is_dir():
        raise SystemExit(f"Missing deploy/sql directory: {sql_dir}")
    actual_sha_file_digest = sha256_file(sha_file)
    if expected_sha_file_digest and actual_sha_file_digest != expected_sha_file_digest:
        raise SystemExit(
            f"migrations.sha256 tamper detected: actual={actual_sha_file_digest}, expected={expected_sha_file_digest}"
        )
    expected = {}
    for line in sha_file.read_text(encoding="utf-8").splitlines():
        if not line.strip():
            continue
        parts = line.split("  ", 1)
        if len(parts) != 2 or len(parts[0]) != 64:
            raise SystemExit(f"Malformed line in migrations.sha256: {line!r}")
        expected[parts[1].strip()] = parts[0].strip()
    if len(expected) != 33:
        raise SystemExit(f"Expected 33 entries in migrations.sha256, found {len(expected)}")
    actual_files = sorted(p.name for p in sql_dir.glob("V*.sql") if p.is_file())
    if set(actual_files) != set(expected.keys()):
        missing = sorted(set(expected) - set(actual_files))
        extra = sorted(set(actual_files) - set(expected))
        raise SystemExit(f"SQL migration file set mismatch: missing={missing[:5]}, extra={extra[:5]}")
    for fname, exp_digest in sorted(expected.items()):
        actual_digest = sha256_file(sql_dir / fname)
        if actual_digest != exp_digest:
            raise SystemExit(
                f"SQL migration content checksum mismatch for {fname}: actual={actual_digest}, expected={exp_digest}"
            )
    return {
        "count": len(expected),
        "migrations_sha256_file_digest": actual_sha_file_digest,
    }


def _verify_conf_anchors_and_20_xmls(conf_dir: Path, deploy_dir: Path) -> dict:
    """Verify 6 protected repo anchors, 20 required startup XMLs, and overlay.sha256."""
    manifest_fp = deploy_dir / "conf-overlay" / "manifest.json"
    overlay_sha_fp = deploy_dir / "conf-overlay" / "overlay.sha256"
    overlay_root = deploy_dir / "conf-overlay"
    if not manifest_fp.is_file():
        raise SystemExit(f"Missing conf-overlay manifest.json: {manifest_fp}")
    if not overlay_sha_fp.is_file():
        raise SystemExit(f"Missing conf-overlay overlay.sha256: {overlay_sha_fp}")
    if not conf_dir.is_dir():
        raise SystemExit(f"Missing game-server conf directory: {conf_dir}")

    manifest = json.loads(manifest_fp.read_text(encoding="utf-8"))
    anchors = manifest.get("protected_repo_anchors", {})
    if len(anchors) < 6:
        raise SystemExit(f"Expected at least 6 protected repo anchors, found {len(anchors)}")
    for rel, spec in sorted(anchors.items()):
        fp = conf_dir / rel
        if not fp.is_file():
            raise SystemExit(f"Protected conf anchor missing in game-server/conf: {rel}")
        actual = sha256_file(fp)
        if actual != spec["sha256"]:
            raise SystemExit(f"Protected conf anchor SHA-256 mismatch for {rel}: actual={actual}, expected={spec['sha256']}")
        try:
            ET.fromstring(Path(_fs(fp)).read_bytes())
        except Exception as e:
            raise SystemExit(f"Protected conf anchor invalid XML {rel}: {e}")

    overlays = manifest.get("required_startup_overlays", [])
    expected_cnt = manifest.get("required_startup_overlay_count", 20)
    if len(overlays) != expected_cnt or expected_cnt != 20:
        raise SystemExit(f"Expected 20 required startup overlays, found {len(overlays)}/{expected_cnt}")

    for entry in overlays:
        rel = entry["rel_path"]
        fp = conf_dir / rel
        if not fp.is_file():
            raise SystemExit(f"Missing required startup XML in game-server/conf: {rel}")
        try:
            root = ET.fromstring(Path(_fs(fp)).read_bytes())
        except Exception as e:
            raise SystemExit(f"Corrupted required startup XML in game-server/conf ({rel}): {e}")
        if root.tag != entry["overlay_xml_root"]:
            raise SystemExit(f"XML root mismatch for {rel}: got <{root.tag}>, expected <{entry['overlay_xml_root']}>")
        if entry.get("category") != "secret_redacted_empty_root":
            actual_sha = sha256_file(fp)
            if actual_sha != entry["overlay_sha256"]:
                raise SystemExit(f"Required startup XML SHA-256 mismatch for {rel}: actual={actual_sha}, expected={entry['overlay_sha256']}")
            if len(list(root)) != entry["overlay_xml_children"]:
                raise SystemExit(f"Required startup XML child count mismatch for {rel}")

    # Also verify deploy/conf-overlay files match overlay.sha256
    for line in overlay_sha_fp.read_text(encoding="utf-8").splitlines():
        if not line.strip():
            continue
        exp_sha, rel = line.split("  ", 1)
        ov_fp = overlay_root / rel.strip()
        if not ov_fp.is_file():
            raise SystemExit(f"Missing controlled overlay source file: {rel}")
        if sha256_file(ov_fp) != exp_sha.strip():
            raise SystemExit(f"Controlled overlay source SHA-256 mismatch: {rel}")

    return {"anchors_verified": len(anchors), "required_xmls_verified": len(overlays)}


def _ensure_executable_scripts(root: Path) -> None:
    if os.name == "nt":
        return
    for rel in REQUIRED_EXECUTABLE_SCRIPTS:
        fp = root / rel
        if fp.is_file():
            mode = fp.stat().st_mode
            fp.chmod(mode | stat.S_IXUSR | stat.S_IXGRP | stat.S_IXOTH | stat.S_IRUSR | stat.S_IRGRP | stat.S_IROTH)


def _verify_executable_scripts(root: Path) -> None:
    for rel in REQUIRED_EXECUTABLE_SCRIPTS:
        fp = root / rel
        if not fp.is_file():
            raise SystemExit(f"Missing required executable script: {rel}")
        if os.name != "nt":
            mode = fp.stat().st_mode
            if (mode & 0o111) != 0o111:
                raise SystemExit(f"Script lacks executable permissions (expected +x): {rel} mode={oct(mode & 0o777)}")


def hash_tree(root: Path, include_manifest: bool = False) -> dict:
    hashes = {}
    root_resolved = root.resolve()
    excluded = {"backup.sha256"} if include_manifest else {"release-manifest.json", "backup.sha256"}
    for dirpath, dirnames, filenames in os.walk(_fs(root_resolved), followlinks=False):
        dirnames.sort()
        for fn in sorted(filenames):
            raw_full = os.path.join(dirpath, fn)
            if raw_full.startswith("\\\\?\\"):
                raw_full = raw_full[4:]
            full = Path(raw_full)
            rel = full.relative_to(root_resolved).as_posix()
            if rel in excluded:
                continue
            hashes[rel] = sha256_file(full)
    return hashes


def write_sha256sums(path: Path, hashes: dict) -> None:
    lines = [f"{hashes[k]}  {k}" for k in sorted(hashes)]
    path.write_text("\n".join(lines) + ("\n" if lines else ""), encoding="utf-8")


def verify_sha256sums(root: Path, sums_file: Path, include_manifest: bool = True) -> tuple:
    if not sums_file.is_file():
        return False, f"checksum file missing: {sums_file}"
    expected = {}
    for line in sums_file.read_text(encoding="utf-8").splitlines():
        if not line.strip():
            continue
        parts = line.split("  ", 1)
        if len(parts) != 2 or len(parts[0]) != 64:
            return False, f"malformed checksum line: {line!r}"
        expected[parts[1]] = parts[0]
    if not expected:
        return False, "checksum file is empty"
    if include_manifest and "release-manifest.json" not in expected:
        return False, "backup.sha256 does not cover release-manifest.json"
    actual = hash_tree(root, include_manifest=include_manifest)
    if set(actual.keys()) != set(expected.keys()):
        missing = sorted(set(expected) - set(actual))
        extra = sorted(set(actual) - set(expected))
        return False, f"file set mismatch: missing={missing[:5]}, extra={extra[:5]}"
    for rel, digest in expected.items():
        if actual[rel] != digest:
            return False, f"checksum mismatch: {rel}"
    return True, f"verified {len(expected)} files"


def _verify_provenance_doc(prov_path: Path) -> dict:
    if prov_path.is_symlink() or not prov_path.is_file():
        raise SystemExit(f"Build provenance file missing or invalid: {prov_path}")
    try:
        prov = json.loads(prov_path.read_text(encoding="utf-8"))
    except Exception as e:
        raise SystemExit(f"Invalid build provenance JSON {prov_path}: {e}")
    if prov.get("tool") != PROVENANCE_TOOL_ID:
        raise SystemExit(f"Invalid build provenance tool id: {prov.get('tool')}")
    declared_sha = prov.get("provenance_sha256", "")
    body = {k: v for k, v in prov.items() if k != "provenance_sha256"}
    recomputed = sha256_bytes(_canonical_json_bytes(body))
    if not declared_sha or declared_sha != recomputed:
        raise SystemExit(
            f"Build provenance self-digest mismatch (tampered provenance): declared={declared_sha[:16]}, actual={recomputed[:16]}"
        )
    if prov.get("provenance_mode") != "controlled_clean_build_verified":
        raise SystemExit(
            f"Refusing unverified provenance_mode={prov.get('provenance_mode')!r}; "
            "must be 'controlled_clean_build_verified' produced from an isolated clean build of immutable source archive"
        )
    if not prov.get("git_commit") or not prov.get("git_tree") or not prov.get("source_archive_sha256"):
        raise SystemExit("Build provenance missing git_commit, git_tree, or source_archive_sha256")
    if not prov.get("deploy_source_manifest_sha256"):
        raise SystemExit("Build provenance missing deploy_source_manifest_sha256")
    return prov


def verify_release_bundle(bundle_dir: Path, expected_commit: str = None, expected_tree: str = None) -> dict:
    if bundle_dir.is_symlink() or not bundle_dir.is_dir():
        raise SystemExit(f"Invalid release bundle directory: {bundle_dir}")
    _reject_symlinks_in_tree(bundle_dir, "release_bundle")
    manifest_fp = bundle_dir / "release-manifest.json"
    if not manifest_fp.is_file():
        raise SystemExit(f"Release manifest missing: {manifest_fp}")
    try:
        manifest = json.loads(manifest_fp.read_text(encoding="utf-8"))
    except Exception as e:
        raise SystemExit(f"Corrupted release-manifest.json: {e}")

    if manifest.get("tool") != RELEASE_TOOL_ID:
        raise SystemExit(f"Invalid release manifest tool marker: {manifest.get('tool')}")
    commit = manifest.get("git_commit", "")
    tree = manifest.get("git_tree", "")
    if not commit or not tree:
        raise SystemExit("Release manifest missing git_commit or git_tree")
    if expected_commit and commit != expected_commit:
        raise SystemExit(f"Version mismatch: bundle git_commit={commit}, expected={expected_commit}")
    if expected_tree and tree != expected_tree:
        raise SystemExit(f"Tree mismatch: bundle git_tree={tree}, expected={expected_tree}")

    # Verify embedded build provenance document
    prov = _verify_provenance_doc(bundle_dir / "build-provenance.json")
    if prov["provenance_sha256"] != manifest.get("provenance_sha256"):
        raise SystemExit("Release manifest provenance_sha256 mismatch against build-provenance.json")
    if prov["git_commit"] != commit or prov["git_tree"] != tree:
        raise SystemExit("Release manifest commit/tree mismatch against build-provenance.json")
    if prov["source_archive_sha256"] != manifest.get("source_archive_sha256"):
        raise SystemExit("Release manifest source_archive_sha256 mismatch against build-provenance.json")
    if manifest.get("deploy_source_manifest_sha256") != prov["deploy_source_manifest_sha256"]:
        raise SystemExit("Release manifest deploy_source_manifest_sha256 mismatch against build-provenance.json")

    # Anti-mixed-version & single-module bytecode/deps tamper gate
    mods = manifest.get("modules", {})
    prov_mods = prov.get("modules", {})
    for m in REQUIRED_SINGLE_SERVER_MODULES:
        info = mods.get(m)
        pinfo = prov_mods.get(m)
        if not info or not pinfo:
            raise SystemExit(f"Anti-mix-version gate failed: missing module {m}")
        if info.get("git_commit") != commit or info.get("git_tree") != tree:
            raise SystemExit(f"Anti-mix-version gate failed: module {m} commit/tree mismatch")
        if info.get("source_manifest_sha256") != pinfo.get("source_manifest_sha256"):
            raise SystemExit(f"Anti-mix-version gate failed: module {m} source digest mismatch vs provenance")
        if int(info.get("class_count", 0)) <= 0:
            raise SystemExit(f"Anti-empty-compile gate failed: module {m} has 0 classes")
        cdir = bundle_dir / m / "target" / "classes"
        if not cdir.is_dir():
            raise SystemExit(f"Single-module integrity gate failed: missing classes dir for {m}")
        actual_cnt, actual_cls_sha = compute_classes_manifest_sha256(cdir)
        if (
            actual_cnt != int(info["class_count"])
            or actual_cls_sha != info.get("classes_manifest_sha256")
            or actual_cnt != int(pinfo["class_count"])
            or actual_cls_sha != pinfo.get("classes_manifest_sha256")
        ):
            raise SystemExit(
                f"Single-module bytecode tamper/mix detected in {m}: "
                f"actual=({actual_cnt},{actual_cls_sha[:16]}), "
                f"manifest=({info['class_count']},{str(info.get('classes_manifest_sha256'))[:16]}), "
                f"prov=({pinfo['class_count']},{str(pinfo.get('classes_manifest_sha256'))[:16]})"
            )
        pom_fp = bundle_dir / m / "pom.xml"
        if not pom_fp.is_file() or sha256_file(pom_fp) != pinfo.get("pom_sha256"):
            raise SystemExit(f"Module pom.xml missing or mismatched for {m}")
        if m in RUNTIME_JAVA_5_MODULES:
            _collect_and_verify_module_deps(m, bundle_dir / m, expected_deps=pinfo.get("dependencies"))

    # Verify required deploy artifacts & script executable bits
    for req_rel in REQUIRED_DEPLOY_ARTIFACTS:
        if not (bundle_dir / req_rel).is_file():
            raise SystemExit(f"Required deploy artifact missing in release bundle: {req_rel}")
    _verify_executable_scripts(bundle_dir)

    # Verify all 33 SQL migration files individually against migrations.sha256 & provenance
    _verify_sql_migrations(bundle_dir / "deploy", expected_sha_file_digest=prov.get("migrations_sha256_file_digest"))

    # Verify 6 config anchors and all 20 required startup XMLs in game-server/conf
    _verify_conf_anchors_and_20_xmls(bundle_dir / "services" / "game-server" / "conf", bundle_dir / "deploy")

    # Verify entire deploy/** tree strictly matches independent build provenance digest
    deploy_dir = bundle_dir / "deploy"
    if not deploy_dir.is_dir():
        raise SystemExit(f"Required deploy directory missing in release bundle: {deploy_dir}")
    actual_dep_cnt, actual_dep_sha = _compute_dir_deploy_manifest(deploy_dir)
    expected_dep_sha = prov.get("deploy_source_manifest_sha256", "")
    if not expected_dep_sha or actual_dep_sha != expected_dep_sha:
        raise SystemExit(
            f"Deploy directory tamper/mismatch vs build provenance: "
            f"actual=({actual_dep_cnt},{actual_dep_sha[:16]}), provenance={expected_dep_sha[:16]}"
        )
    if prov.get("deploy_file_count") is not None and actual_dep_cnt != int(prov["deploy_file_count"]):
        raise SystemExit(
            f"Deploy file count mismatch vs build provenance: "
            f"actual={actual_dep_cnt}, provenance={prov['deploy_file_count']}"
        )

    # Verify every single file hash in bundle
    expected_files = manifest.get("file_hashes", {})
    if not expected_files:
        raise SystemExit("Release manifest has empty file_hashes")
    actual_files = hash_tree(bundle_dir, include_manifest=False)
    if actual_files != expected_files:
        missing = sorted(set(expected_files) - set(actual_files))
        extra = sorted(set(actual_files) - set(expected_files))
        changed = sorted(k for k in set(expected_files) & set(actual_files) if expected_files[k] != actual_files[k])
        raise SystemExit(
            f"Release integrity verification failed: missing={len(missing)}, extra={len(extra)}, changed={len(changed)}, sample={changed[:3]}"
        )
    return manifest


def verify_backup(backup_dir: Path, expected_commit: str = None, expected_tree: str = None) -> dict:
    if backup_dir.is_symlink() or not backup_dir.is_dir():
        raise SystemExit(f"Invalid backup directory: {backup_dir}")
    _reject_symlinks_in_tree(backup_dir, "backup")
    if not any(backup_dir.iterdir()):
        raise SystemExit(f"Refusing empty backup directory: {backup_dir}")
    ok, msg = verify_sha256sums(backup_dir, backup_dir / "backup.sha256", include_manifest=True)
    if not ok:
        raise SystemExit(f"Backup checksum verification failed for {backup_dir}: {msg}")
    manifest = verify_release_bundle(backup_dir, expected_commit=expected_commit, expected_tree=expected_tree)
    return manifest


class _TargetRootLock:
    """Exclusive cross-platform lock serializing switch/rollback operations on a target_root."""

    def __init__(self, target_root: Path, action: str, timeout: float = 0.0):
        self.target_root = target_root
        self.action = action
        self.timeout = max(0.0, float(timeout))
        self.lock_path = target_root / ".release_switch.lock"
        self._fd = None

    def __enter__(self):
        self.target_root.mkdir(parents=True, exist_ok=True)
        deadline = time.monotonic() + self.timeout
        fd = os.open(_fs(self.lock_path), os.O_CREAT | os.O_RDWR, 0o644)
        acquired = False
        try:
            while True:
                try:
                    if os.name == "nt":
                        os.lseek(fd, 0, os.SEEK_SET)
                        msvcrt.locking(fd, msvcrt.LK_NBLCK, 1)
                    else:
                        fcntl.flock(fd, fcntl.LOCK_EX | fcntl.LOCK_NB)
                    acquired = True
                    break
                except OSError:
                    if time.monotonic() >= deadline:
                        raise SystemExit(
                            f"Concurrent release operation in progress on {self.target_root} (lock busy: {self.lock_path})"
                        )
                    time.sleep(0.05)
            self._fd = fd
            info = json.dumps({
                "pid": os.getpid(),
                "action": self.action,
                "acquired_at": datetime.datetime.now().astimezone().isoformat(timespec="seconds"),
            }).encode("utf-8")
            os.ftruncate(fd, 0)
            os.lseek(fd, 0, os.SEEK_SET)
            os.write(fd, info)
            return self
        except BaseException:
            if not acquired:
                os.close(fd)
            raise

    def __exit__(self, exc_type, exc_val, exc_tb):
        if self._fd is not None:
            try:
                if os.name == "nt":
                    os.lseek(self._fd, 0, os.SEEK_SET)
                    msvcrt.locking(self._fd, msvcrt.LK_UNLCK, 1)
                else:
                    fcntl.flock(self._fd, fcntl.LOCK_UN)
            finally:
                os.close(self._fd)
                self._fd = None


def resolve_current_dir(target_root: Path) -> Path:
    current = target_root / "current"
    if current.is_symlink():
        return current.resolve()
    return current


def _capture_pointer_state(target_root: Path) -> dict:
    current = target_root / "current"
    pointer_final = target_root / "current_release.json"
    is_sym = current.is_symlink()
    exists = current.exists() or is_sym
    symlink_target = os.readlink(str(current)) if is_sym else None
    pointer_bytes = pointer_final.read_bytes() if pointer_final.is_file() else None
    return {
        "had_current": exists,
        "is_symlink": is_sym,
        "symlink_target": symlink_target,
        "pointer_bytes": pointer_bytes,
    }


def _atomic_write_bytes(path: Path, data: bytes) -> None:
    tmp = path.parent / f".{path.name}.tmp.{os.getpid()}"
    try:
        with open(_fs(tmp), "wb") as f:
            f.write(data)
            f.flush()
            os.fsync(f.fileno())
        os.replace(_fs(tmp), _fs(path))
    finally:
        if tmp.exists():
            try:
                os.unlink(_fs(tmp))
            except OSError:
                pass


def atomic_swap_current(target_root: Path, new_release_dir: Path, restored_from_backup: Path = None) -> None:
    """Atomically swap <target_root>/current and <target_root>/current_release.json together."""
    current_link = target_root / "current"
    pointer_final = target_root / "current_release.json"
    prev_state = _capture_pointer_state(target_root)

    manifest = json.loads((new_release_dir / "release-manifest.json").read_text(encoding="utf-8"))
    pointer_obj = {
        "release_dir": str(new_release_dir),
        "git_commit": manifest["git_commit"],
        "git_tree": manifest["git_tree"],
        "switched_at": datetime.datetime.now().astimezone().isoformat(timespec="seconds"),
    }
    if restored_from_backup is not None:
        pointer_obj["restored_from_backup"] = str(restored_from_backup)
    pointer_bytes = (json.dumps(pointer_obj, indent=2) + "\n").encode("utf-8")

    if os.name != "nt":
        tmp_link = target_root / f".current.tmp.{os.getpid()}"
        if tmp_link.exists() or tmp_link.is_symlink():
            tmp_link.unlink()
        os.symlink(str(new_release_dir), str(tmp_link))
        os.replace(str(tmp_link), str(current_link))
        try:
            _atomic_write_bytes(pointer_final, pointer_bytes)
        except BaseException:
            # Revert symlink immediately if pointer update failed
            if prev_state["had_current"] and prev_state["is_symlink"]:
                os.symlink(prev_state["symlink_target"], str(tmp_link))
                os.replace(str(tmp_link), str(current_link))
            elif not prev_state["had_current"] and (current_link.exists() or current_link.is_symlink()):
                current_link.unlink()
            raise
    else:
        old_tmp = target_root / f".current.old.{os.getpid()}"
        staging_copy = target_root / f".current.new.{os.getpid()}"
        _rmtree(staging_copy)
        _rmtree(old_tmp)
        _copytree(new_release_dir, staging_copy)
        moved_old = False
        if current_link.exists():
            os.rename(_fs(current_link), _fs(old_tmp))
            moved_old = True
        try:
            os.rename(_fs(staging_copy), _fs(current_link))
            _atomic_write_bytes(pointer_final, pointer_bytes)
        except BaseException:
            if current_link.exists() and not moved_old:
                _rmtree(current_link)
            elif moved_old and old_tmp.exists():
                if current_link.exists():
                    _rmtree(current_link)
                os.rename(_fs(old_tmp), _fs(current_link))
            if staging_copy.exists():
                _rmtree(staging_copy)
            raise
        if old_tmp.exists():
            _rmtree(old_tmp)


def _restore_exact_pre_op_state(target_root: Path, prev_state: dict, backup_dir: Path = None) -> tuple:
    """Restore BOTH current and current_release.json strictly to pre-operation state after failure/interrupt."""
    current_link = target_root / "current"
    pointer_final = target_root / "current_release.json"

    if not prev_state["had_current"]:
        if current_link.is_symlink():
            current_link.unlink()
        elif current_link.exists():
            _rmtree(current_link)
        if pointer_final.exists() or pointer_final.is_symlink():
            os.unlink(_fs(pointer_final))
        clean = (
            not current_link.exists()
            and not current_link.is_symlink()
            and not pointer_final.exists()
            and not pointer_final.is_symlink()
        )
        return clean, "cleared initial half-built pointers cleanly"

    # Had previous current release
    if os.name != "nt" and prev_state["is_symlink"] and prev_state["symlink_target"]:
        prev_target = Path(prev_state["symlink_target"])
        if prev_target.is_dir():
            ok_prev = True
            if backup_dir is not None and (backup_dir / "backup.sha256").is_file():
                ok_prev, _ = verify_sha256sums(prev_target, backup_dir / "backup.sha256", include_manifest=True)
            if ok_prev:
                tmp_link = target_root / f".current.restore.{os.getpid()}"
                if tmp_link.exists() or tmp_link.is_symlink():
                    tmp_link.unlink()
                os.symlink(prev_state["symlink_target"], str(tmp_link))
                os.replace(str(tmp_link), str(current_link))
                if prev_state["pointer_bytes"] is not None:
                    _atomic_write_bytes(pointer_final, prev_state["pointer_bytes"])
                elif pointer_final.exists():
                    os.unlink(_fs(pointer_final))
                return True, "restored exact pre-operation symlink and current_release.json"

    # Fallback (Windows copy mode or missing previous target): restore verified files from backup_dir
    if backup_dir is None:
        return False, "no backup available to restore previous current"
    restored_rel = restore_backup_to_release_dir(target_root, backup_dir)
    if os.name != "nt":
        tmp_link = target_root / f".current.restore.{os.getpid()}"
        if tmp_link.exists() or tmp_link.is_symlink():
            tmp_link.unlink()
        os.symlink(str(restored_rel), str(tmp_link))
        os.replace(str(tmp_link), str(current_link))
        # Update pointer to restored_rel
        m = json.loads((restored_rel / "release-manifest.json").read_text(encoding="utf-8"))
        ptr = (json.dumps({
            "release_dir": str(restored_rel),
            "git_commit": m["git_commit"],
            "git_tree": m["git_tree"],
            "restored_from_backup": str(backup_dir),
            "switched_at": datetime.datetime.now().astimezone().isoformat(timespec="seconds"),
        }, indent=2) + "\n").encode("utf-8")
        _atomic_write_bytes(pointer_final, ptr)
    else:
        staging_copy = target_root / f".current.restore.{os.getpid()}"
        old_tmp = target_root / f".current.failold.{os.getpid()}"
        _rmtree(staging_copy)
        _rmtree(old_tmp)
        _copytree(restored_rel, staging_copy)
        if current_link.exists():
            os.rename(_fs(current_link), _fs(old_tmp))
        os.rename(_fs(staging_copy), _fs(current_link))
        if prev_state["pointer_bytes"] is not None:
            _atomic_write_bytes(pointer_final, prev_state["pointer_bytes"])
        elif pointer_final.exists():
            os.unlink(_fs(pointer_final))
        if old_tmp.exists():
            _rmtree(old_tmp)
    ok_after, verify_msg = verify_sha256sums(resolve_current_dir(target_root), backup_dir / "backup.sha256", include_manifest=True)
    return ok_after, verify_msg


def create_timestamped_backup(target_root: Path) -> Path:
    current_dir = resolve_current_dir(target_root)
    if not current_dir.exists() or not current_dir.is_dir():
        raise SystemExit(f"No current release found under {target_root} to back up")
    # Verify current release integrity before taking backup
    verify_release_bundle(current_dir)

    ts = datetime.datetime.now().astimezone().strftime("%Y%m%dT%H%M%S_%f")
    backups_root = target_root / "backups"
    backups_root.mkdir(parents=True, exist_ok=True)
    tmp_backup = Path(tempfile.mkdtemp(prefix=f".tmp-backup-{ts}-", dir=str(backups_root)))
    backup_dir = backups_root / f"backup-{ts}"
    try:
        shutil.copytree(_fs(current_dir), _fs(tmp_backup), dirs_exist_ok=True)
        _ensure_executable_scripts(tmp_backup)
        # Include release-manifest.json in backup.sha256!
        hashes = hash_tree(tmp_backup, include_manifest=True)
        if "release-manifest.json" not in hashes:
            raise SystemExit("Backup missing release-manifest.json")
        write_sha256sums(tmp_backup / "backup.sha256", hashes)
        verify_backup(tmp_backup)
        os.rename(_fs(tmp_backup), _fs(backup_dir))
        return backup_dir
    finally:
        if tmp_backup.exists():
            _rmtree(tmp_backup)


def restore_backup_to_release_dir(
    target_root: Path,
    backup_dir: Path,
    expected_commit: str = None,
    expected_tree: str = None,
) -> Path:
    """Verify backup_dir and copy it into a new versioned directory under target_root/releases/
    (never points current directly at backup_dir and never modifies backup_dir).
    """
    manifest = verify_backup(backup_dir, expected_commit=expected_commit, expected_tree=expected_tree)
    releases_root = target_root / "releases"
    releases_root.mkdir(parents=True, exist_ok=True)
    ts = datetime.datetime.now().astimezone().strftime("%Y%m%dT%H%M%S_%f")
    tmp_rel = Path(tempfile.mkdtemp(prefix=f".tmp-rollback-{ts}-", dir=str(releases_root)))
    final_rel = releases_root / f"rollback-{manifest['git_commit'][:12]}-{ts}"
    try:
        def _norm_p(s: str) -> str:
            if s.startswith("\\\\?\\"):
                s = s[4:]
            return str(Path(s).resolve())

        bk_norm = _norm_p(str(backup_dir))

        def _ignore_backup_sha(dirpath, names):
            if _norm_p(dirpath) == bk_norm and "backup.sha256" in names:
                return ["backup.sha256"]
            return []

        shutil.copytree(_fs(backup_dir), _fs(tmp_rel), dirs_exist_ok=True, ignore=_ignore_backup_sha)
        _ensure_executable_scripts(tmp_rel)
        verify_release_bundle(tmp_rel, expected_commit=manifest["git_commit"], expected_tree=manifest["git_tree"])
        ok, msg = verify_sha256sums(tmp_rel, backup_dir / "backup.sha256", include_manifest=True)
        if not ok:
            raise SystemExit(f"Staged rollback release failed backup checksum match: {msg}")
        os.rename(_fs(tmp_rel), _fs(final_rel))
        return final_rel
    finally:
        if tmp_rel.exists():
            _rmtree(tmp_rel)


def _kill_process_tree(proc: subprocess.Popen) -> None:
    if proc.poll() is not None:
        return
    if os.name == "nt":
        try:
            subprocess.run(
                ["taskkill", "/F", "/T", "/PID", str(proc.pid)],
                stdout=subprocess.DEVNULL,
                stderr=subprocess.DEVNULL,
                timeout=10,
            )
        except Exception:
            try:
                proc.kill()
            except Exception:
                pass
    else:
        try:
            os.killpg(proc.pid, signal.SIGTERM)
        except ProcessLookupError:
            pass
        except Exception:
            try:
                proc.terminate()
            except Exception:
                pass
        try:
            proc.wait(timeout=1.0)
            return
        except subprocess.TimeoutExpired:
            pass
        try:
            os.killpg(proc.pid, signal.SIGKILL)
        except ProcessLookupError:
            pass
        except Exception:
            try:
                proc.kill()
            except Exception:
                pass
    try:
        proc.wait(timeout=5.0)
    except Exception:
        pass


def run_health_probe(cmd: str, env: dict, timeout_sec: float) -> tuple:
    """Execute health probe with hard timeout and guaranteed process-tree cleanup (zero orphans)."""
    popen_kwargs = {
        "shell": True,
        "env": env,
        "stdout": subprocess.PIPE,
        "stderr": subprocess.STDOUT,
        "text": True,
    }
    if os.name == "nt":
        popen_kwargs["creationflags"] = subprocess.CREATE_NEW_PROCESS_GROUP
    else:
        popen_kwargs["start_new_session"] = True

    proc = subprocess.Popen(cmd, **popen_kwargs)
    try:
        out, _ = proc.communicate(timeout=timeout_sec)
        return proc.returncode, (out or "").strip(), False
    except subprocess.TimeoutExpired as e:
        _kill_process_tree(proc)
        partial = e.output or ""
        if isinstance(partial, bytes):
            partial = partial.decode("utf-8", errors="replace")
        return 124, f"HEALTH_PROBE_TIMEOUT after {timeout_sec}s; {partial}".strip(), True
    except BaseException:
        _kill_process_tree(proc)
        raise


CLEAN_MAVEN_BUILD_ORDER = [
    ("framework", ["install"]),
    ("services/game-server", ["install"]),
    ("services/payment-server", ["compile"]),
    ("services/sso-server", ["compile"]),
    ("services/chat-server", ["compile"]),
    ("services/ops/gm-tool", ["compile"]),
    ("services/cross/cross-kingdom-war", ["compile"]),
]


def _run_controlled_clean_build(
    clean_dir: Path,
    mvn_bin: str = None,
    mvn_settings: str = None,
    mvn_repo_local: str = None,
    java_home: str = None,
    clean_build_cmd: str = None,
) -> str:
    """Execute a controlled clean offline build strictly inside a fresh unpacked source_archive directory."""
    if clean_build_cmd:
        env = dict(os.environ, AOZ_CLEAN_BUILD_ROOT=str(clean_dir))
        if java_home:
            env["JAVA_HOME"] = java_home
            env["PATH"] = os.path.join(java_home, "bin") + os.pathsep + env.get("PATH", "")
        proc = subprocess.run(
            clean_build_cmd,
            shell=True,
            cwd=str(clean_dir),
            env=env,
            stdout=subprocess.PIPE,
            stderr=subprocess.STDOUT,
            text=True,
            encoding="utf-8",
            errors="replace",
        )
        if proc.returncode != 0:
            raise SystemExit(f"Controlled clean-build-cmd failed rc={proc.returncode}:\n{proc.stdout[-2000:]}")
        return "custom_clean_build_cmd"

    if not mvn_bin:
        raise SystemExit(
            "Refusing to record provenance from unverified pre-existing target/classes without a controlled clean build "
            "from immutable source archive (specify --mvn-bin or --clean-build-cmd)"
        )
    env = dict(os.environ)
    env.setdefault("MAVEN_OPTS", "-Xmx3g -Dfile.encoding=UTF-8 -Duser.language=en -Duser.country=US")
    if java_home:
        env["JAVA_HOME"] = java_home
        env["PATH"] = os.path.join(java_home, "bin") + os.pathsep + env.get("PATH", "")

    for mod, base_goals in CLEAN_MAVEN_BUILD_ORDER:
        mdir = clean_dir / mod
        if not (mdir / "pom.xml").is_file():
            raise SystemExit(f"Missing pom.xml in clean unpacked archive for {mod}")
        goals = list(base_goals)
        if mod in RUNTIME_JAVA_5_MODULES:
            goals += [
                "org.apache.maven.plugins:maven-dependency-plugin:3.6.1:build-classpath",
                "-Dmdep.outputFile=" + str(mdir / "deps.cp"),
            ]
        cmd = [
            mvn_bin, "-B", "-ntp", "-o",
            "-Dproject.build.sourceEncoding=UTF-8",
            "-DskipTests",
            "-Dstyle.color=never",
        ]
        if mvn_settings:
            cmd += ["-s", str(Path(mvn_settings).resolve())]
        if mvn_repo_local:
            cmd += [f"-Dmaven.repo.local={Path(mvn_repo_local).resolve()}"]
        cmd += goals
        proc = subprocess.run(
            cmd,
            cwd=str(mdir),
            env=env,
            stdout=subprocess.PIPE,
            stderr=subprocess.STDOUT,
            text=True,
            encoding="utf-8",
            errors="replace",
        )
        if proc.returncode != 0:
            raise SystemExit(f"Controlled offline Maven clean build failed for {mod} (rc={proc.returncode}):\n{proc.stdout[-2000:]}")
    return "maven_offline"


def _extract_archive_clean(tar_bytes: bytes, dst_dir: Path) -> None:
    dst_root = dst_dir.resolve()
    with tarfile.open(fileobj=io.BytesIO(tar_bytes), mode="r:*") as tf:
        for member in tf.getmembers():
            if member.issym() or member.islnk():
                raise SystemExit(f"Refusing symlink/hardlink member in source archive: {member.name}")
            parts = [p for p in member.name.replace("\\", "/").split("/") if p not in ("", ".")]
            if member.name.startswith("/") or member.name.startswith("\\") or any(p == ".." for p in parts):
                raise SystemExit(f"Refusing unsafe archive member path: {member.name}")
            if not parts:
                continue
            target = dst_root.joinpath(*parts)
            if member.isdir():
                os.makedirs(_fs(target), exist_ok=True)
            elif member.isfile():
                os.makedirs(_fs(target.parent), exist_ok=True)
                fobj = tf.extractfile(member)
                if fobj is None:
                    raise SystemExit(f"Unable to read archive member: {member.name}")
                with fobj, open(_fs(target), "wb") as out:
                    shutil.copyfileobj(fobj, out)
                if os.name != "nt":
                    os.chmod(_fs(target), member.mode & 0o777)
            else:
                raise SystemExit(f"Refusing non-regular archive member: {member.name}")


def cmd_record_provenance(args) -> int:
    if bool(args.mvn_bin) == bool(args.clean_build_cmd):
        raise SystemExit(
            "Refusing to record provenance from unverified pre-existing target/classes: "
            "specify exactly one of --mvn-bin or --clean-build-cmd to perform a controlled clean build from immutable source archive"
        )
    if not args.build_root and not args.emit_build_root:
        raise SystemExit("Specify --build-root (to verify against clean rebuild) and/or --emit-build-root (to emit verified clean build)")

    out_raw = Path(os.path.abspath(args.out))
    _reject_symlink_ancestors(out_raw, "provenance output")

    ext_build_root = None
    if args.build_root:
        build_root_raw = Path(args.build_root)
        if build_root_raw.is_symlink() or not build_root_raw.is_dir():
            raise SystemExit(f"Invalid build-root: {build_root_raw}")
        ext_build_root = build_root_raw.resolve()
        _reject_symlinks_in_tree(ext_build_root, "build-root")

    emit_raw = None
    emit_state = None
    if args.emit_build_root:
        emit_raw = Path(os.path.abspath(args.emit_build_root))
        _reject_symlink_ancestors(emit_raw, "emit-build-root")
        if emit_raw.exists():
            if not emit_raw.is_dir():
                raise SystemExit(f"emit-build-root exists and is not a directory: {emit_raw}")
            if any(emit_raw.iterdir()):
                raise SystemExit(f"Refusing to overwrite non-empty emit-build-root: {emit_raw}")
            emit_state = "empty"
        else:
            emit_state = "new"
        if ext_build_root is not None and _paths_overlap(emit_raw, ext_build_root):
            raise SystemExit("Path overlap rejected between emit-build-root and build-root")

    if bool(args.source_archive) == bool(args.git_repo):
        raise SystemExit("Specify exactly one of --source-archive or --git-repo")

    if args.source_archive:
        sa = Path(args.source_archive)
        if sa.is_symlink() or not sa.is_file():
            raise SystemExit(f"Invalid source-archive: {sa}")
        tar_bytes = sa.read_bytes()
        git_commit = args.git_commit
        git_tree = args.git_tree
        if not git_commit or not git_tree:
            raise SystemExit("--git-commit and --git-tree are required with --source-archive")
        source_kind = "git_archive"
    else:
        repo = Path(args.git_repo).resolve()
        if not args.git_commit:
            raise SystemExit("--git-commit is required with --git-repo")
        git_commit = subprocess.check_output(
            ["git", "-C", str(repo), "rev-parse", "--verify", f"{args.git_commit}^{{commit}}"], text=True
        ).strip()
        git_tree = subprocess.check_output(
            ["git", "-C", str(repo), "rev-parse", "--verify", f"{git_commit}^{{tree}}"], text=True
        ).strip()
        if args.git_tree and args.git_tree != git_tree:
            raise SystemExit(f"--git-tree mismatch vs git repo: arg={args.git_tree}, repo={git_tree}")
        tar_bytes = subprocess.check_output(
            ["git", "-C", str(repo), "archive", "--format=tar", git_commit]
        )
        source_kind = "git_repo"

    arch_info = _compute_archive_digests(tar_bytes)

    # Create a brand-new empty isolated clean-build workspace and compile strictly from immutable tar_bytes
    stage_parent = emit_raw.parent if emit_raw is not None else out_raw.parent
    stage_parent.mkdir(parents=True, exist_ok=True)
    clean_dir = Path(tempfile.mkdtemp(prefix=".aoz-clean-build-", dir=str(stage_parent)))
    try:
        _extract_archive_clean(tar_bytes, clean_dir)
        _ensure_executable_scripts(clean_dir)
        # Verify clean archive deploy/scripts/migrations.sha256 & all 33 SQLs
        mig_info = _verify_sql_migrations(
            clean_dir / "deploy",
            expected_sha_file_digest=arch_info["migrations_sha256_file_digest"] or None,
        )
        if ext_build_root is not None:
            ext_deploy_dir = ext_build_root / "deploy"
            if not ext_deploy_dir.is_dir():
                raise SystemExit(f"Missing deploy dir in build-root: {ext_deploy_dir}")
            ext_dep_cnt, ext_dep_sha = _compute_dir_deploy_manifest(ext_deploy_dir)
            if ext_dep_cnt != arch_info["deploy_file_count"] or ext_dep_sha != arch_info["deploy_source_manifest_sha256"]:
                raise SystemExit(
                    f"Deploy directory mismatch between build-root and immutable source archive: "
                    f"build=({ext_dep_cnt},{ext_dep_sha[:16]}), "
                    f"archive=({arch_info['deploy_file_count']},{arch_info['deploy_source_manifest_sha256'][:16]})"
                )
            _verify_sql_migrations(
                ext_build_root / "deploy",
                expected_sha_file_digest=arch_info["migrations_sha256_file_digest"] or None,
            )

        clean_engine = _run_controlled_clean_build(
            clean_dir=clean_dir,
            mvn_bin=args.mvn_bin,
            mvn_settings=args.mvn_settings,
            mvn_repo_local=args.mvn_repo_local,
            java_home=args.java_home,
            clean_build_cmd=args.clean_build_cmd,
        )

        modules_meta = {}
        for mod in REQUIRED_SINGLE_SERVER_MODULES:
            clean_mod_dir = clean_dir / mod
            clean_classes_dir = clean_mod_dir / "target" / "classes"
            if not clean_classes_dir.is_dir():
                raise SystemExit(f"Clean build produced no classes dir for {mod}: {clean_classes_dir}")
            arch_mod = arch_info["modules"][mod]
            clean_cls_cnt, clean_cls_sha = compute_classes_manifest_sha256(clean_classes_dir)
            if clean_cls_cnt <= 0:
                raise SystemExit(f"Clean build produced 0 compiled classes for {mod}")

            # Verify external build_root (if provided) strictly against BOTH immutable source archive AND clean rebuild bytecode!
            if ext_build_root is not None:
                ext_mod_dir = ext_build_root / mod
                ext_classes_dir = ext_mod_dir / "target" / "classes"
                if not ext_classes_dir.is_dir():
                    raise SystemExit(f"Missing compiled classes in build-root for {mod}: {ext_classes_dir}")
                if (ext_mod_dir / "src").is_dir():
                    src_cnt, src_sha = _compute_dir_source_manifest(ext_mod_dir)
                    if src_cnt != arch_mod["source_file_count"] or src_sha != arch_mod["source_manifest_sha256"]:
                        raise SystemExit(
                            f"Source mismatch between build-root and immutable source archive for {mod}: "
                            f"build=({src_cnt},{src_sha[:16]}), archive=({arch_mod['source_file_count']},{arch_mod['source_manifest_sha256'][:16]})"
                        )
                ext_pom = ext_mod_dir / "pom.xml"
                if not ext_pom.is_file() or sha256_file(ext_pom) != arch_mod["pom_sha256"]:
                    raise SystemExit(f"pom.xml mismatch between build-root and immutable source archive for {mod}")

                ext_cls_cnt, ext_cls_sha = compute_classes_manifest_sha256(ext_classes_dir)
                if ext_cls_cnt != clean_cls_cnt or ext_cls_sha != clean_cls_sha:
                    raise SystemExit(
                        f"Stage-A anti-mix-version gate failed for {mod}: pre-existing build-root classes "
                        f"({ext_cls_cnt}/{ext_cls_sha[:16]}) do not match clean rebuild from immutable source archive "
                        f"({clean_cls_cnt}/{clean_cls_sha[:16]})"
                    )

            rec = {
                "git_commit": git_commit,
                "git_tree": git_tree,
                "source_file_count": arch_mod["source_file_count"],
                "source_manifest_sha256": arch_mod["source_manifest_sha256"],
                "pom_sha256": arch_mod["pom_sha256"],
                "class_count": clean_cls_cnt,
                "classes_manifest_sha256": clean_cls_sha,
            }
            if mod in RUNTIME_JAVA_5_MODULES:
                clean_deps = _collect_and_verify_module_deps(mod, clean_mod_dir)
                if ext_build_root is not None:
                    _collect_and_verify_module_deps(mod, ext_build_root / mod, expected_deps=clean_deps)
                rec["dependencies"] = clean_deps
            modules_meta[mod] = rec

        body = {
            "tool": PROVENANCE_TOOL_ID,
            "schema_version": 3,
            "provenance_mode": "controlled_clean_build_verified",
            "clean_build_engine": clean_engine,
            "verified_external_build_root": ext_build_root is not None,
            "source_input_kind": source_kind,
            "source_archive_sha256": arch_info["source_archive_sha256"],
            "git_commit": git_commit,
            "git_tree": git_tree,
            "deploy_file_count": arch_info["deploy_file_count"],
            "deploy_source_manifest_sha256": arch_info["deploy_source_manifest_sha256"],
            "migrations_sha256_file_digest": mig_info["migrations_sha256_file_digest"],
            "recorded_at": datetime.datetime.now().astimezone().isoformat(timespec="seconds"),
            "modules": modules_meta,
        }
        prov_sha = sha256_bytes(_canonical_json_bytes(body))
        doc = dict(body, provenance_sha256=prov_sha)
        out_raw.parent.mkdir(parents=True, exist_ok=True)
        _atomic_write_bytes(out_raw, (json.dumps(doc, indent=2, ensure_ascii=False) + "\n").encode("utf-8"))

        if emit_raw is not None:
            clean_res = str(clean_dir.resolve())
            clean_raw_s = str(clean_dir)
            emit_res = str(emit_raw.resolve()) if emit_raw.exists() else os.path.abspath(str(emit_raw))
            for mod in RUNTIME_JAVA_5_MODULES:
                dcp = clean_dir / mod / "deps.cp"
                if dcp.is_file():
                    txt = dcp.read_text(encoding="utf-8")
                    new_txt = txt.replace(clean_res, emit_res).replace(clean_raw_s, emit_res)
                    if new_txt != txt:
                        dcp.write_text(new_txt, encoding="utf-8")
            if emit_state == "empty":
                os.rmdir(_fs(emit_raw))
            os.rename(_fs(clean_dir), _fs(emit_raw))

        print(json.dumps({
            "action": "record_provenance",
            "provenance_mode": "controlled_clean_build_verified",
            "clean_build_engine": clean_engine,
            "verified_external_build_root": ext_build_root is not None,
            "out": str(out_raw),
            "emit_build_root": str(emit_raw) if emit_raw is not None else None,
            "git_commit": git_commit,
            "git_tree": git_tree,
            "source_archive_sha256": arch_info["source_archive_sha256"],
            "provenance_sha256": prov_sha,
        }, ensure_ascii=False))
        return 0
    finally:
        if clean_dir.exists():
            _rmtree(clean_dir)


def _check_package_output_dir(out_raw: Path, replace_owned: bool) -> str:
    _reject_symlink_ancestors(out_raw, "out-release")
    if out_raw.exists():
        if not out_raw.is_dir():
            raise SystemExit(f"out-release exists and is not a directory: {out_raw}")
        _reject_symlinks_in_tree(out_raw, "out-release")
        if not any(out_raw.iterdir()):
            return "empty"
        if not replace_owned:
            raise SystemExit(f"Refusing to overwrite non-empty out-release directory: {out_raw}")
        mf = out_raw / "release-manifest.json"
        if not mf.is_file() or mf.is_symlink():
            raise SystemExit(f"Refusing to overwrite non-empty out-release not owned by {RELEASE_TOOL_ID}: {out_raw}")
        try:
            m = json.loads(mf.read_text(encoding="utf-8"))
        except Exception as e:
            raise SystemExit(f"Invalid release-manifest.json in existing out-release: {e}")
        if m.get("tool") != RELEASE_TOOL_ID:
            raise SystemExit(f"Existing out-release is not owned by {RELEASE_TOOL_ID}: tool={m.get('tool')}")
        return "owned_nonempty"
    return "new"


def cmd_package(args) -> int:
    src_raw = Path(args.build_root)
    conf_raw = Path(args.assembled_conf)
    prov_raw = Path(args.build_provenance)
    out_raw = Path(os.path.abspath(args.out_release))

    # 0. Pre-flight output & input boundary checks BEFORE touching anything on disk
    out_state = _check_package_output_dir(out_raw, args.replace_owned_release)

    if src_raw.is_symlink() or not src_raw.is_dir():
        raise SystemExit(f"Invalid build-root directory: {src_raw}")
    if conf_raw.is_symlink() or not conf_raw.is_dir():
        raise SystemExit(f"Invalid assembled-conf directory: {conf_raw}")
    if prov_raw.is_symlink() or not prov_raw.is_file():
        raise SystemExit(f"Invalid build-provenance file: {prov_raw}")

    src_root = src_raw.resolve()
    conf_src = conf_raw.resolve()
    prov_path = prov_raw.resolve()

    # Path overlap protection
    for label, inp in [
        ("build-root", src_root),
        ("assembled-conf", conf_src),
        ("build-provenance", prov_path),
    ]:
        if _paths_overlap(out_raw, inp):
            raise SystemExit(f"Path overlap rejected between out-release ({out_raw}) and {label} ({inp})")
    if args.source_archive:
        sa_raw = Path(args.source_archive)
        if sa_raw.is_symlink() or not sa_raw.is_file():
            raise SystemExit(f"Invalid source-archive: {sa_raw}")
        if _paths_overlap(out_raw, sa_raw.resolve()):
            raise SystemExit(f"Path overlap rejected between out-release and source-archive")

    _reject_symlinks_in_tree(src_root, "build-root")
    _reject_symlinks_in_tree(conf_src, "assembled-conf")

    # 1. Verify independent build provenance (never trust bare CLI commit labels)
    prov = _verify_provenance_doc(prov_path)
    git_commit = prov["git_commit"]
    git_tree = prov["git_tree"]
    if args.git_commit and args.git_commit != git_commit:
        raise SystemExit(f"CLI --git-commit ({args.git_commit}) does not match build provenance ({git_commit})")
    if args.git_tree and args.git_tree != git_tree:
        raise SystemExit(f"CLI --git-tree ({args.git_tree}) does not match build provenance ({git_tree})")

    if args.source_archive:
        arch_info = _compute_archive_digests(Path(args.source_archive).read_bytes())
        if arch_info["source_archive_sha256"] != prov["source_archive_sha256"]:
            raise SystemExit("source-archive SHA-256 mismatch against build provenance")
        if arch_info["deploy_source_manifest_sha256"] != prov["deploy_source_manifest_sha256"]:
            raise SystemExit("source-archive deploy_source_manifest_sha256 mismatch against build provenance")
        for m in REQUIRED_SINGLE_SERVER_MODULES:
            if arch_info["modules"][m]["source_manifest_sha256"] != prov["modules"][m]["source_manifest_sha256"]:
                raise SystemExit(f"source-archive module digest mismatch for {m}")

    # 2. Pre-validate deploy dir provenance digest, 33 SQLs against migrations.sha256, and 6 anchors + 20 XMLs BEFORE staging
    deploy_src = src_root / "deploy"
    if not deploy_src.is_dir():
        raise SystemExit(f"Missing deploy dir: {deploy_src}")
    for req_rel in REQUIRED_DEPLOY_ARTIFACTS:
        if not (src_root / req_rel).is_file():
            raise SystemExit(f"Missing required deploy artifact in build-root: {req_rel}")
    _verify_sql_migrations(deploy_src, expected_sha_file_digest=prov.get("migrations_sha256_file_digest"))
    _verify_conf_anchors_and_20_xmls(conf_src, deploy_src)
    dep_cnt, dep_sha = _compute_dir_deploy_manifest(deploy_src)
    if dep_sha != prov["deploy_source_manifest_sha256"]:
        raise SystemExit(
            f"Deploy directory tamper/mismatch in build-root vs build provenance: "
            f"actual=({dep_cnt},{dep_sha[:16]}), provenance={prov['deploy_source_manifest_sha256'][:16]}"
        )
    if prov.get("deploy_file_count") is not None and dep_cnt != int(prov["deploy_file_count"]):
        raise SystemExit(
            f"Deploy file count mismatch in build-root vs build provenance: "
            f"actual={dep_cnt}, provenance={prov['deploy_file_count']}"
        )

    # 3. Pre-validate all 7 modules (classes digest, source digest if present, pom digest, and runtime deps JARs)
    prov_mods = prov.get("modules", {})
    prechecked_mods = {}
    for mod in REQUIRED_SINGLE_SERVER_MODULES:
        pinfo = prov_mods.get(mod)
        if not pinfo:
            raise SystemExit(f"Build provenance missing module {mod}")
        mod_src = src_root / mod
        classes_dir = mod_src / "target" / "classes"
        if not classes_dir.is_dir():
            raise SystemExit(f"Missing compiled classes for {mod}: {classes_dir}")
        pom_fp = mod_src / "pom.xml"
        if not pom_fp.is_file() or sha256_file(pom_fp) != pinfo.get("pom_sha256"):
            raise SystemExit(f"Module {mod} pom.xml mismatch against build provenance")
        if (mod_src / "src").is_dir():
            src_cnt, src_sha = _compute_dir_source_manifest(mod_src)
            if src_cnt != pinfo["source_file_count"] or src_sha != pinfo["source_manifest_sha256"]:
                raise SystemExit(f"Module {mod} source tree mismatch against build provenance (mixed tree rejected)")
        cls_cnt, cls_sha = compute_classes_manifest_sha256(classes_dir)
        if cls_cnt <= 0:
            raise SystemExit(f"Zero compiled classes for {mod}; refusing empty-compile artifact")
        if cls_cnt != int(pinfo["class_count"]) or cls_sha != pinfo.get("classes_manifest_sha256"):
            raise SystemExit(
                f"Anti-mix-version gate rejected {mod}: compiled classes do not match build provenance "
                f"(actual={cls_cnt}/{cls_sha[:16]}, provenance={pinfo['class_count']}/{str(pinfo.get('classes_manifest_sha256'))[:16]})"
            )
        deps_meta = None
        if mod in RUNTIME_JAVA_5_MODULES:
            deps_meta = _collect_and_verify_module_deps(mod, mod_src, expected_deps=pinfo.get("dependencies"))
        prechecked_mods[mod] = (cls_cnt, cls_sha, pinfo, deps_meta)

    # 4. Assemble in an independent sibling staging directory, verify fully, then atomically publish
    out_raw.parent.mkdir(parents=True, exist_ok=True)
    staging_dir = Path(tempfile.mkdtemp(prefix=".aoz-release-stage-", dir=str(out_raw.parent)))
    try:
        modules_meta = {}
        for mod in REQUIRED_SINGLE_SERVER_MODULES:
            cls_cnt, cls_sha, pinfo, deps_meta = prechecked_mods[mod]
            mod_src = src_root / mod
            mod_dst = staging_dir / mod
            _copytree(mod_src / "target" / "classes", mod_dst / "target" / "classes")
            shutil.copy2(_fs(mod_src / "pom.xml"), _fs(mod_dst / "pom.xml"))
            if (mod_src / "web").is_dir():
                _copytree(mod_src / "web", mod_dst / "web")
            if mod != "services/game-server" and (mod_src / "conf").is_dir():
                _copytree(mod_src / "conf", mod_dst / "conf")
            if (mod_src / "deps.cp").is_file():
                shutil.copy2(_fs(mod_src / "deps.cp"), _fs(mod_dst / "deps.cp"))
            if mod == "services/ops/gm-tool" and (mod_src / "lib").is_dir():
                _copytree(mod_src / "lib", mod_dst / "lib")
            modules_meta[mod] = {
                "git_commit": git_commit,
                "git_tree": git_tree,
                "source_file_count": pinfo["source_file_count"],
                "source_manifest_sha256": pinfo["source_manifest_sha256"],
                "pom_sha256": pinfo["pom_sha256"],
                "class_count": cls_cnt,
                "classes_manifest_sha256": cls_sha,
                "has_deps_manifest": (mod_dst / "deps.cp").is_file(),
                "dependencies": deps_meta,
            }

        _copytree(conf_src, staging_dir / "services" / "game-server" / "conf")
        _copytree(deploy_src, staging_dir / "deploy")
        _ensure_executable_scripts(staging_dir)

        shutil.copy2(_fs(prov_path), _fs(staging_dir / "build-provenance.json"))
        (staging_dir / "service-descriptors.json").write_text(
            json.dumps(SINGLE_SERVER_DESCRIPTORS, indent=2, ensure_ascii=False) + "\n", encoding="utf-8"
        )

        file_hashes = hash_tree(staging_dir, include_manifest=False)
        manifest = {
            "tool": RELEASE_TOOL_ID,
            "schema_version": 2,
            "git_commit": git_commit,
            "git_tree": git_tree,
            "source_archive_sha256": prov["source_archive_sha256"],
            "provenance_sha256": prov["provenance_sha256"],
            "deploy_file_count": dep_cnt,
            "deploy_source_manifest_sha256": prov["deploy_source_manifest_sha256"],
            "migrations_sha256_file_digest": prov["migrations_sha256_file_digest"],
            "built_at": datetime.datetime.now().astimezone().isoformat(timespec="seconds"),
            "single_server_services": SINGLE_SERVER_8_SERVICES,
            "executable_scripts": REQUIRED_EXECUTABLE_SCRIPTS,
            "modules": modules_meta,
            "file_count": len(file_hashes),
            "file_hashes": file_hashes,
        }
        (staging_dir / "release-manifest.json").write_text(
            json.dumps(manifest, indent=2, ensure_ascii=False) + "\n", encoding="utf-8"
        )

        # Full gate check on staged bundle BEFORE publishing
        verify_release_bundle(staging_dir, expected_commit=git_commit, expected_tree=git_tree)

        # Atomic publish staging_dir -> out_raw
        if out_state == "new":
            os.rename(_fs(staging_dir), _fs(out_raw))
        elif out_state == "empty":
            os.rmdir(_fs(out_raw))
            try:
                os.rename(_fs(staging_dir), _fs(out_raw))
            except BaseException:
                out_raw.mkdir(exist_ok=True)
                raise
        elif out_state == "owned_nonempty":
            old_tmp = Path(tempfile.mkdtemp(prefix=".aoz-release-old-", dir=str(out_raw.parent)))
            os.rmdir(_fs(old_tmp))
            os.rename(_fs(out_raw), _fs(old_tmp))
            try:
                os.rename(_fs(staging_dir), _fs(out_raw))
            except BaseException:
                if old_tmp.exists() and not out_raw.exists():
                    os.rename(_fs(old_tmp), _fs(out_raw))
                raise
            _rmtree(old_tmp)
    finally:
        if staging_dir.exists():
            _rmtree(staging_dir)

    print(json.dumps({
        "action": "package",
        "release_dir": str(out_raw),
        "git_commit": git_commit,
        "git_tree": git_tree,
        "provenance_sha256": prov["provenance_sha256"],
        "file_count": len(file_hashes),
    }, ensure_ascii=False))
    return 0


def cmd_verify(args) -> int:
    bundle_dir = Path(args.release_dir)
    manifest = verify_release_bundle(
        bundle_dir,
        expected_commit=args.expected_commit,
        expected_tree=args.expected_tree,
    )
    print(json.dumps({
        "action": "verify_ok",
        "release_dir": str(bundle_dir.resolve()),
        "git_commit": manifest["git_commit"],
        "git_tree": manifest["git_tree"],
        "file_count": manifest["file_count"],
    }, ensure_ascii=False))
    return 0


def cmd_switch(args) -> int:
    if bool(args.health_cmd) == bool(args.no_health_probe):
        raise SystemExit(
            "Must specify either --health-cmd <command> or explicit --no-health-probe (default-pass without probe is forbidden)"
        )
    if args.health_timeout <= 0:
        raise SystemExit(f"--health-timeout must be > 0, got {args.health_timeout}")

    target_root_raw = Path(os.path.abspath(args.target_root))
    _reject_symlink_ancestors(target_root_raw, "target-root")
    release_dir = Path(args.release_dir).resolve()

    with _TargetRootLock(target_root_raw, action="switch", timeout=args.lock_timeout):
        target_root = target_root_raw.resolve()
        # Validate release bundle strictly BEFORE taking backup or touching pointers
        new_manifest = verify_release_bundle(
            release_dir,
            expected_commit=args.expected_commit,
            expected_tree=args.expected_tree,
        )

        prev_state = _capture_pointer_state(target_root)
        backup_dir = None
        staged_release = None
        tmp_stage = None
        swapped = False

        prev_sigterm = signal.getsignal(signal.SIGTERM)
        prev_sigint = signal.getsignal(signal.SIGINT)

        def _handle_interrupt(signum, frame):
            raise _SwitchInterrupted(f"Received signal {signum} during switch")

        signal.signal(signal.SIGTERM, _handle_interrupt)
        signal.signal(signal.SIGINT, _handle_interrupt)
        try:
            if prev_state["had_current"]:
                backup_dir = create_timestamped_backup(target_root)

            releases_root = target_root / "releases"
            releases_root.mkdir(parents=True, exist_ok=True)
            ts = datetime.datetime.now().astimezone().strftime("%Y%m%dT%H%M%S_%f")
            tmp_stage = Path(tempfile.mkdtemp(prefix=f".tmp-rel-{ts}-", dir=str(releases_root)))
            staged_release = releases_root / f"rel-{new_manifest['git_commit'][:12]}-{ts}"
            shutil.copytree(_fs(release_dir), _fs(tmp_stage), dirs_exist_ok=True)
            _ensure_executable_scripts(tmp_stage)
            verify_release_bundle(tmp_stage, expected_commit=new_manifest["git_commit"], expected_tree=new_manifest["git_tree"])
            os.rename(_fs(tmp_stage), _fs(staged_release))
            tmp_stage = None

            atomic_swap_current(target_root, staged_release)
            swapped = True

            probe_rc = 0
            probe_output = ""
            probe_timed_out = False
            if args.health_cmd:
                env = dict(os.environ, AOZ_CURRENT_RELEASE=str(resolve_current_dir(target_root)))
                probe_rc, probe_output, probe_timed_out = run_health_probe(
                    args.health_cmd, env=env, timeout_sec=args.health_timeout
                )

            if probe_rc != 0:
                ok_restore, restore_msg = _restore_exact_pre_op_state(target_root, prev_state, backup_dir=backup_dir)
                action = "switch_failed_auto_rollback" if prev_state["had_current"] else "switch_failed_initial_cleaned"
                payload = {
                    "action": action,
                    "probe_rc": probe_rc,
                    "probe_timed_out": probe_timed_out,
                    "probe_output": probe_output[:400],
                    "backup_dir": str(backup_dir) if backup_dir else None,
                    "rollback_verified": ok_restore,
                    "rollback_verify_msg": restore_msg,
                }
                if prev_state["had_current"] and ok_restore:
                    restored_manifest = json.loads(
                        (resolve_current_dir(target_root) / "release-manifest.json").read_text(encoding="utf-8")
                    )
                    payload["active_commit_after_rollback"] = restored_manifest["git_commit"]
                print(json.dumps(payload, ensure_ascii=False))
                return 2 if ok_restore else 3

            print(json.dumps({
                "action": "switch_ok",
                "active_commit": new_manifest["git_commit"],
                "active_tree": new_manifest["git_tree"],
                "release_dir": str(staged_release),
                "backup_dir": str(backup_dir) if backup_dir else None,
                "probe_mode": "no_health_probe" if args.no_health_probe else "health_cmd",
                "probe_rc": probe_rc,
                "probe_output": probe_output[:400],
            }, ensure_ascii=False))
            return 0
        except BaseException as exc:
            if tmp_stage is not None and tmp_stage.exists():
                _rmtree(tmp_stage)
            if swapped:
                ok_restore, restore_msg = _restore_exact_pre_op_state(target_root, prev_state, backup_dir=backup_dir)
                print(json.dumps({
                    "action": "switch_interrupted_reverted",
                    "error": str(exc),
                    "rollback_verified": ok_restore,
                    "rollback_verify_msg": restore_msg,
                }, ensure_ascii=False))
                return 143 if isinstance(exc, _SwitchInterrupted) else 3
            raise
        finally:
            signal.signal(signal.SIGTERM, prev_sigterm)
            signal.signal(signal.SIGINT, prev_sigint)


def cmd_rollback(args) -> int:
    target_root_raw = Path(os.path.abspath(args.target_root))
    _reject_symlink_ancestors(target_root_raw, "target-root")

    with _TargetRootLock(target_root_raw, action="rollback", timeout=args.lock_timeout):
        target_root = target_root_raw.resolve()
        if args.backup_dir:
            backup_dir = Path(os.path.abspath(args.backup_dir))
            _reject_symlink_ancestors(backup_dir, "backup-dir")
        else:
            backups = sorted(p for p in (target_root / "backups").glob("backup-*") if p.is_dir() and not p.is_symlink())
            if not backups:
                raise SystemExit(f"No backup directories found under {target_root / 'backups'}")
            backup_dir = backups[-1]

        # Capture exact pre-op pointer state before touching anything
        prev_state = _capture_pointer_state(target_root)

        # Verify backup integrity & optional expected version BEFORE touching current
        expected_manifest = verify_backup(
            backup_dir,
            expected_commit=args.expected_commit,
            expected_tree=args.expected_tree,
        )

        # Restore into a new versioned directory under releases/ (never point current directly at backup_dir)
        restored_release = restore_backup_to_release_dir(
            target_root,
            backup_dir,
            expected_commit=expected_manifest["git_commit"],
            expected_tree=expected_manifest["git_tree"],
        )

        prev_sigterm = signal.getsignal(signal.SIGTERM)
        prev_sigint = signal.getsignal(signal.SIGINT)
        swapped = False

        def _handle_interrupt(signum, frame):
            raise _SwitchInterrupted(f"Received signal {signum} during rollback")

        signal.signal(signal.SIGTERM, _handle_interrupt)
        signal.signal(signal.SIGINT, _handle_interrupt)
        try:
            atomic_swap_current(target_root, restored_release, restored_from_backup=backup_dir)
            swapped = True

            ok_after, msg_after = verify_sha256sums(
                resolve_current_dir(target_root), backup_dir / "backup.sha256", include_manifest=True
            )
            if not ok_after:
                raise SystemExit(f"Post-rollback verification failed: {msg_after}")
            verify_release_bundle(
                resolve_current_dir(target_root),
                expected_commit=expected_manifest["git_commit"],
                expected_tree=expected_manifest["git_tree"],
            )

            print(json.dumps({
                "action": "rollback_ok",
                "backup_dir": str(backup_dir.resolve()),
                "restored_release_dir": str(restored_release),
                "active_commit": expected_manifest["git_commit"],
                "active_tree": expected_manifest["git_tree"],
                "verify_msg": msg_after,
            }, ensure_ascii=False))
            return 0
        except BaseException:
            if swapped:
                _restore_exact_pre_op_state(target_root, prev_state, backup_dir=None)
            raise
        finally:
            signal.signal(signal.SIGTERM, prev_sigterm)
            signal.signal(signal.SIGINT, prev_sigint)


def main() -> int:
    parser = argparse.ArgumentParser(description="AOZ single-server atomic release switch & rollback tool")
    sub = parser.add_subparsers(dest="cmd", required=True)

    p_prov = sub.add_parser("record-provenance", help="Build cleanly from immutable source archive & record verified provenance")
    p_prov.add_argument("--out", required=True)
    p_prov.add_argument("--build-root", default=None, help="Optional existing build root to cross-verify against clean rebuild")
    p_prov.add_argument("--emit-build-root", default=None, help="Optional output path to atomically emit the clean build tree")
    p_prov.add_argument("--source-archive", default=None)
    p_prov.add_argument("--git-repo", default=None)
    p_prov.add_argument("--git-commit", default=None)
    p_prov.add_argument("--git-tree", default=None)
    p_prov.add_argument("--mvn-bin", default=None, help="Maven binary for controlled offline clean build")
    p_prov.add_argument("--mvn-settings", default=None, help="Optional Maven settings.xml")
    p_prov.add_argument("--mvn-repo-local", default=None, help="Optional local Maven m2 repository")
    p_prov.add_argument("--java-home", default=None, help="Optional JAVA_HOME for controlled clean build")
    p_prov.add_argument("--clean-build-cmd", default=None, help="Custom clean build command executed in isolated unpacked archive")
    p_prov.set_defaults(func=cmd_record_provenance)

    p_pkg = sub.add_parser("package", help="Assemble verified same-version single-server release bundle")
    p_pkg.add_argument("--build-root", required=True)
    p_pkg.add_argument("--assembled-conf", required=True)
    p_pkg.add_argument("--out-release", required=True)
    p_pkg.add_argument("--build-provenance", required=True)
    p_pkg.add_argument("--source-archive", default=None)
    p_pkg.add_argument("--git-commit", default=None)
    p_pkg.add_argument("--git-tree", default=None)
    p_pkg.add_argument("--replace-owned-release", action="store_true")
    p_pkg.set_defaults(func=cmd_package)

    p_ver = sub.add_parser("verify", help="Verify release bundle provenance, bytecode, XML, SQL, and dependency JARs")
    p_ver.add_argument("--release-dir", required=True)
    p_ver.add_argument("--expected-commit", default=None)
    p_ver.add_argument("--expected-tree", default=None)
    p_ver.set_defaults(func=cmd_verify)

    p_sw = sub.add_parser("switch", help="Timestamped backup, atomic switch, hard-timeout health probe, auto-rollback")
    p_sw.add_argument("--target-root", required=True)
    p_sw.add_argument("--release-dir", required=True)
    p_sw.add_argument("--health-cmd", default=None)
    p_sw.add_argument("--no-health-probe", action="store_true")
    p_sw.add_argument("--health-timeout", type=float, default=60.0)
    p_sw.add_argument("--lock-timeout", type=float, default=0.0)
    p_sw.add_argument("--expected-commit", default=None)
    p_sw.add_argument("--expected-tree", default=None)
    p_sw.set_defaults(func=cmd_switch)

    p_rb = sub.add_parser("rollback", help="One-click verified rollback to latest or specified timestamped backup")
    p_rb.add_argument("--target-root", required=True)
    p_rb.add_argument("--backup-dir", default=None)
    p_rb.add_argument("--expected-commit", default=None)
    p_rb.add_argument("--expected-tree", default=None)
    p_rb.add_argument("--lock-timeout", type=float, default=0.0)
    p_rb.set_defaults(func=cmd_rollback)

    args = parser.parse_args()
    return args.func(args)


if __name__ == "__main__":
    sys.exit(main())
