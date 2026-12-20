#!/usr/bin/env python3
"""Controlled single-server release packaging, timestamped backup, atomic switch,
health-probe verification, and one-click rollback with SHA-256 & same-version enforcement.

Designed for both isolated staging rehearsals (Phase 13-A) and controlled deployment (Phase 13-B).
Never defaults to live /opt/aoz-runtime; target root must always be explicitly passed.
"""
import argparse
import datetime
import hashlib
import json
import os
import shutil
import subprocess
import sys
from pathlib import Path

REQUIRED_SINGLE_SERVER_MODULES = [
    "framework",
    "services/sso-server",
    "services/payment-server",
    "services/game-server",
    "services/chat-server",
    "services/ops/gm-tool",
    "services/cross/cross-kingdom-war",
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


def _fs(path: Path) -> str:
    """Return OS-safe path string (uses \\\\?\\ prefix on Windows to avoid MAX_PATH 260 failures)."""
    s = str(path.resolve())
    if os.name == "nt" and not s.startswith("\\\\?\\"):
        if s.startswith("\\\\"):
            return "\\\\?\\UNC\\" + s[2:]
        return "\\\\?\\" + s
    return s


def _copytree(src: Path, dst: Path) -> None:
    shutil.copytree(_fs(src), _fs(dst))


def _rmtree(path: Path) -> None:
    if path.exists():
        shutil.rmtree(_fs(path))


def sha256_file(path: Path) -> str:
    h = hashlib.sha256()
    with open(_fs(path), "rb") as f:
        for chunk in iter(lambda: f.read(65536), b""):
            h.update(chunk)
    return h.hexdigest()


def hash_tree(root: Path) -> dict:
    hashes = {}
    root_resolved = root.resolve()
    for dirpath, dirnames, filenames in os.walk(_fs(root_resolved)):
        dirnames.sort()
        for fn in sorted(filenames):
            full = Path(dirpath) / fn
            # Strip \\?\ prefix for relative_to calculation
            raw_full = str(full)
            if raw_full.startswith("\\\\?\\"):
                raw_full = raw_full[4:]
            rel = Path(raw_full).relative_to(root_resolved).as_posix()
            if rel in ("release-manifest.json", "backup.sha256"):
                continue
            hashes[rel] = sha256_file(Path(raw_full))
    return hashes


def write_sha256sums(path: Path, hashes: dict) -> None:
    lines = [f"{hashes[k]}  {k}" for k in sorted(hashes)]
    path.write_text("\n".join(lines) + ("\n" if lines else ""), encoding="utf-8")


def verify_sha256sums(root: Path, sums_file: Path) -> tuple:
    expected = {}
    for line in sums_file.read_text(encoding="utf-8").splitlines():
        if not line.strip():
            continue
        digest, rel = line.split("  ", 1)
        expected[rel] = digest
    actual = hash_tree(root)
    if set(actual.keys()) != set(expected.keys()):
        missing = sorted(set(expected) - set(actual))
        extra = sorted(set(actual) - set(expected))
        return False, f"file set mismatch: missing={missing[:5]}, extra={extra[:5]}"
    for rel, digest in expected.items():
        if actual[rel] != digest:
            return False, f"checksum mismatch: {rel}"
    return True, f"verified {len(expected)} files"


def verify_release_bundle(bundle_dir: Path) -> dict:
    manifest_fp = bundle_dir / "release-manifest.json"
    if not manifest_fp.is_file():
        raise SystemExit(f"Release manifest missing: {manifest_fp}")
    manifest = json.loads(manifest_fp.read_text(encoding="utf-8"))
    commit = manifest.get("git_commit", "")
    tree = manifest.get("git_tree", "")
    if not commit or not tree:
        raise SystemExit("Release manifest missing git_commit or git_tree")
    # Anti-mixed-version gate: every required single-server module must match the same commit & tree and have >0 classes
    mods = manifest.get("modules", {})
    for m in REQUIRED_SINGLE_SERVER_MODULES:
        info = mods.get(m)
        if not info:
            raise SystemExit(f"Anti-mix-version gate failed: missing module {m}")
        if info.get("git_commit") != commit or info.get("git_tree") != tree:
            raise SystemExit(f"Anti-mix-version gate failed: module {m} commit/tree mismatch")
        if int(info.get("class_count", 0)) <= 0:
            raise SystemExit(f"Anti-empty-compile gate failed: module {m} has 0 classes")
    expected_files = manifest.get("file_hashes", {})
    actual_files = hash_tree(bundle_dir)
    if actual_files != expected_files:
        missing = sorted(set(expected_files) - set(actual_files))
        extra = sorted(set(actual_files) - set(expected_files))
        changed = sorted(k for k in set(expected_files) & set(actual_files) if expected_files[k] != actual_files[k])
        raise SystemExit(
            f"Release integrity verification failed: missing={len(missing)}, extra={len(extra)}, changed={len(changed)}"
        )
    return manifest


def atomic_swap_current(target_root: Path, new_release_dir: Path) -> None:
    """Atomically swap <target_root>/current to point at new_release_dir."""
    current_link = target_root / "current"
    pointer_tmp = target_root / ".current_release.json.tmp"
    pointer_final = target_root / "current_release.json"

    if os.name != "nt":
        tmp_link = target_root / ".current.tmp"
        if tmp_link.exists() or tmp_link.is_symlink():
            tmp_link.unlink()
        os.symlink(str(new_release_dir), str(tmp_link))
        os.replace(str(tmp_link), str(current_link))
    else:
        # On Windows without symlink privilege, swap directory atomically via rename dance + atomic pointer file
        old_tmp = target_root / ".current.old"
        staging_copy = target_root / ".current.new"
        _rmtree(staging_copy)
        _rmtree(old_tmp)
        _copytree(new_release_dir, staging_copy)
        if current_link.exists():
            os.rename(_fs(current_link), _fs(old_tmp))
        try:
            os.rename(_fs(staging_copy), _fs(current_link))
        except Exception:
            if old_tmp.exists() and not current_link.exists():
                os.rename(_fs(old_tmp), _fs(current_link))
            raise
        _rmtree(old_tmp)

    manifest = json.loads((new_release_dir / "release-manifest.json").read_text(encoding="utf-8"))
    pointer_tmp.write_text(
        json.dumps(
            {
                "release_dir": str(new_release_dir),
                "git_commit": manifest["git_commit"],
                "git_tree": manifest["git_tree"],
                "switched_at": datetime.datetime.now().astimezone().isoformat(timespec="seconds"),
            },
            indent=2,
        )
        + "\n",
        encoding="utf-8",
    )
    os.replace(str(pointer_tmp), str(pointer_final))


def resolve_current_dir(target_root: Path) -> Path:
    current = target_root / "current"
    if current.is_symlink():
        return current.resolve()
    return current


def create_timestamped_backup(target_root: Path) -> Path:
    current_dir = resolve_current_dir(target_root)
    if not current_dir.exists():
        raise SystemExit(f"No current release found under {target_root} to back up")
    ts = datetime.datetime.now().astimezone().strftime("%Y%m%dT%H%M%S_%f")
    backups_root = target_root / "backups"
    backups_root.mkdir(parents=True, exist_ok=True)
    backup_dir = backups_root / f"backup-{ts}"
    _copytree(current_dir, backup_dir)
    hashes = hash_tree(backup_dir)
    write_sha256sums(backup_dir / "backup.sha256", hashes)
    ok, msg = verify_sha256sums(backup_dir, backup_dir / "backup.sha256")
    if not ok:
        raise SystemExit(f"Backup verification failed: {msg}")
    return backup_dir


def cmd_package(args) -> int:
    src_root = Path(args.build_root).resolve()
    out_dir = Path(args.out_release).resolve()
    _rmtree(out_dir)
    out_dir.mkdir(parents=True, exist_ok=True)

    modules_meta = {}
    for mod in REQUIRED_SINGLE_SERVER_MODULES:
        mod_src = src_root / mod
        classes_dir = mod_src / "target" / "classes"
        if not classes_dir.is_dir():
            raise SystemExit(f"Missing compiled classes for {mod}: {classes_dir}")
        class_files = []
        for dp, dns, fns in os.walk(_fs(classes_dir)):
            dns.sort()
            for fn in sorted(fns):
                if fn.endswith(".class"):
                    raw_p = os.path.join(dp, fn)
                    if raw_p.startswith("\\\\?\\"):
                        raw_p = raw_p[4:]
                    class_files.append(Path(raw_p))
        if not class_files:
            raise SystemExit(f"Zero compiled classes for {mod}; refusing empty-compile artifact")
        mod_dst = out_dir / mod
        _copytree(classes_dir, mod_dst / "target" / "classes")
        if (mod_src / "pom.xml").is_file():
            shutil.copy2(_fs(mod_src / "pom.xml"), _fs(mod_dst / "pom.xml"))
        if (mod_src / "web").is_dir():
            _copytree(mod_src / "web", mod_dst / "web")
        if mod == "services/ops/gm-tool" and (mod_src / "lib").is_dir():
            _copytree(mod_src / "lib", mod_dst / "lib")
        class_hash_lines = [
            f"{sha256_file(cf)}  {cf.relative_to(classes_dir).as_posix()}" for cf in class_files
        ]
        modules_meta[mod] = {
            "git_commit": args.git_commit,
            "git_tree": args.git_tree,
            "class_count": len(class_files),
            "classes_manifest_sha256": hashlib.sha256("\n".join(class_hash_lines).encode("utf-8")).hexdigest(),
        }

    # Copy assembled controlled game-server conf
    conf_src = Path(args.assembled_conf).resolve()
    if not conf_src.is_dir():
        raise SystemExit(f"Missing assembled conf dir: {conf_src}")
    _copytree(conf_src, out_dir / "services/game-server/conf")

    # Copy deploy directory (V001-V033, migrations.py, migrations.sha256, reconcile_*.sql, manage.sh, conf-overlay)
    deploy_src = src_root / "deploy"
    if not deploy_src.is_dir():
        raise SystemExit(f"Missing deploy dir: {deploy_src}")
    _copytree(deploy_src, out_dir / "deploy")

    file_hashes = hash_tree(out_dir)
    manifest = {
        "schema_version": 1,
        "git_commit": args.git_commit,
        "git_tree": args.git_tree,
        "built_at": datetime.datetime.now().astimezone().isoformat(timespec="seconds"),
        "single_server_services": SINGLE_SERVER_8_SERVICES,
        "modules": modules_meta,
        "file_count": len(file_hashes),
        "file_hashes": file_hashes,
    }
    (out_dir / "release-manifest.json").write_text(json.dumps(manifest, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
    print(json.dumps({"action": "package", "release_dir": str(out_dir), "git_commit": args.git_commit, "file_count": len(file_hashes)}))
    return 0


def cmd_switch(args) -> int:
    target_root = Path(args.target_root).resolve()
    release_dir = Path(args.release_dir).resolve()
    new_manifest = verify_release_bundle(release_dir)

    backup_dir = None
    had_current = (target_root / "current").exists() or (target_root / "current").is_symlink()
    if had_current:
        backup_dir = create_timestamped_backup(target_root)

    # Copy release into target_root/releases/<id> so symlink/pointer stays self-contained inside target_root
    releases_root = target_root / "releases"
    releases_root.mkdir(parents=True, exist_ok=True)
    ts = datetime.datetime.now().astimezone().strftime("%Y%m%dT%H%M%S_%f")
    staged_release = releases_root / f"rel-{new_manifest['git_commit'][:12]}-{ts}"
    _copytree(release_dir, staged_release)
    verify_release_bundle(staged_release)

    atomic_swap_current(target_root, staged_release)

    # Run health probe if provided
    probe_rc = 0
    probe_output = ""
    if args.health_cmd:
        env = dict(os.environ, AOZ_CURRENT_RELEASE=str(resolve_current_dir(target_root)))
        proc = subprocess.run(args.health_cmd, shell=True, env=env, stdout=subprocess.PIPE, stderr=subprocess.STDOUT, text=True)
        probe_rc = proc.returncode
        probe_output = proc.stdout.strip()

    if probe_rc != 0:
        if backup_dir is not None:
            atomic_swap_current(target_root, backup_dir)
            ok, verify_msg = verify_sha256sums(resolve_current_dir(target_root), backup_dir / "backup.sha256")
            restored_manifest = json.loads((resolve_current_dir(target_root) / "release-manifest.json").read_text(encoding="utf-8"))
            print(json.dumps({
                "action": "switch_failed_auto_rollback",
                "probe_rc": probe_rc,
                "probe_output": probe_output[:400],
                "backup_dir": str(backup_dir),
                "rollback_verified": ok,
                "rollback_verify_msg": verify_msg,
                "active_commit_after_rollback": restored_manifest["git_commit"],
            }, ensure_ascii=False))
            return 2 if ok else 3
        print(json.dumps({"action": "switch_failed_no_backup", "probe_rc": probe_rc, "probe_output": probe_output[:400]}))
        return 2

    print(json.dumps({
        "action": "switch_ok",
        "active_commit": new_manifest["git_commit"],
        "active_tree": new_manifest["git_tree"],
        "backup_dir": str(backup_dir) if backup_dir else None,
        "probe_rc": probe_rc,
        "probe_output": probe_output[:400],
    }, ensure_ascii=False))
    return 0


def cmd_rollback(args) -> int:
    target_root = Path(args.target_root).resolve()
    if args.backup_dir:
        backup_dir = Path(args.backup_dir).resolve()
    else:
        backups = sorted((target_root / "backups").glob("backup-*"))
        if not backups:
            raise SystemExit(f"No backup directories found under {target_root / 'backups'}")
        backup_dir = backups[-1]

    ok, msg = verify_sha256sums(backup_dir, backup_dir / "backup.sha256")
    if not ok:
        raise SystemExit(f"Refusing rollback to corrupted backup {backup_dir}: {msg}")

    atomic_swap_current(target_root, backup_dir)
    ok_after, msg_after = verify_sha256sums(resolve_current_dir(target_root), backup_dir / "backup.sha256")
    if not ok_after:
        raise SystemExit(f"Post-rollback verification failed: {msg_after}")

    restored_manifest = json.loads((resolve_current_dir(target_root) / "release-manifest.json").read_text(encoding="utf-8"))
    print(json.dumps({
        "action": "rollback_ok",
        "backup_dir": str(backup_dir),
        "active_commit": restored_manifest["git_commit"],
        "active_tree": restored_manifest["git_tree"],
        "verify_msg": msg_after,
    }, ensure_ascii=False))
    return 0


def main() -> int:
    parser = argparse.ArgumentParser(description="AOZ single-server atomic release switch & rollback tool")
    sub = parser.add_subparsers(dest="cmd", required=True)

    p_pkg = sub.add_parser("package", help="Assemble verified same-version single-server release bundle")
    p_pkg.add_argument("--build-root", required=True)
    p_pkg.add_argument("--assembled-conf", required=True)
    p_pkg.add_argument("--out-release", required=True)
    p_pkg.add_argument("--git-commit", required=True)
    p_pkg.add_argument("--git-tree", required=True)
    p_pkg.set_defaults(func=cmd_package)

    p_sw = sub.add_parser("switch", help="Timestamped backup, atomic switch, health probe, auto-rollback on failure")
    p_sw.add_argument("--target-root", required=True)
    p_sw.add_argument("--release-dir", required=True)
    p_sw.add_argument("--health-cmd", default=None)
    p_sw.set_defaults(func=cmd_switch)

    p_rb = sub.add_parser("rollback", help="One-click rollback to latest or specified timestamped backup")
    p_rb.add_argument("--target-root", required=True)
    p_rb.add_argument("--backup-dir", default=None)
    p_rb.set_defaults(func=cmd_rollback)

    args = parser.parse_args()
    return args.func(args)


if __name__ == "__main__":
    sys.exit(main())
