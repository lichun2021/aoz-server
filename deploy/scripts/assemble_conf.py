#!/usr/bin/env python3
"""Controlled game-server conf assembly with SHA-256 verification, anchor protection,
symlink/overlap guards, and independent staging + atomic publish.

Assembles clean game-server conf from:
  1. Repository conf (services/game-server/conf, preserving all 1.3.885 items & heroes)
  2. Controlled overlay (deploy/conf-overlay/game-server, 20 required startup XMLs)
  3. Optional external secrets dir (only for approved channel configs; never committed to Git)
"""
import argparse
import datetime
import hashlib
import json
import os
import shutil
import sys
import tempfile
import xml.etree.ElementTree as ET
from pathlib import Path

OWNER_MARKER = ".aoz-assembled-conf.json"
OWNER_TOOL_ID = "aoz-assemble-conf"


def _fs(path: Path) -> str:
    """Return OS-safe path string (uses \\\\?\\ prefix on Windows to avoid MAX_PATH 260 failures)."""
    s = os.path.abspath(str(path))
    if os.name == "nt" and not s.startswith("\\\\?\\"):
        if s.startswith("\\\\"):
            return "\\\\?\\UNC\\" + s[2:]
        return "\\\\?\\" + s
    return s


def _rmtree(path: Path) -> None:
    if path.is_symlink():
        raise SystemExit(f"Refusing to rmtree symlink: {path}")
    if path.exists():
        shutil.rmtree(_fs(path))


def sha256_file(path: Path) -> str:
    h = hashlib.sha256()
    with open(_fs(path), "rb") as f:
        for chunk in iter(lambda: f.read(65536), b""):
            h.update(chunk)
    return h.hexdigest()


def verify_xml_wellformed(path: Path) -> ET.Element:
    try:
        return ET.fromstring(Path(_fs(path)).read_bytes())
    except Exception as e:
        raise SystemExit(f"Corrupted XML file {path}: {e}")


def verify_xml_root(path: Path, expected_root: str) -> int:
    root = verify_xml_wellformed(path)
    if root.tag != expected_root:
        raise SystemExit(f"XML root mismatch for {path}: got <{root.tag}>, expected <{expected_root}>")
    return len(list(root))


def _paths_overlap(a: Path, b: Path) -> bool:
    ra = a.resolve()
    rb = b.resolve()
    return ra == rb or ra in rb.parents or rb in ra.parents


def _reject_symlinks_in_tree(root: Path, label: str) -> None:
    """Reject any symlink inside a directory tree (prevents external-dir escape)."""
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


SYSTEM_SYMLINK_ANCESTORS = {"/tmp", "/var", "/var/tmp", "/var/run", "/run", "/bin", "/sbin", "/lib", "/lib64"}


def _reject_symlink_ancestors(target_path: Path, label: str) -> None:
    """Reject target_path itself or any non-system ancestor directory that is a symlink."""
    p = Path(os.path.abspath(str(target_path)))
    if p.is_symlink():
        raise SystemExit(f"Refusing symlink {label} path (possible external directory target): {p}")
    for anc in p.parents:
        if anc == anc.parent:
            break
        if anc.is_symlink():
            anc_posix = anc.as_posix().rstrip("/")
            if anc_posix not in SYSTEM_SYMLINK_ANCESTORS:
                raise SystemExit(f"Refusing {label} under symlinked ancestor directory: {anc}")


def _check_output_target(output_raw: Path, allow_nonempty_output: bool) -> str:
    """Validate output path without deleting or modifying anything.
    Returns one of: 'new', 'empty', 'owned_nonempty'.
    """
    _reject_symlink_ancestors(output_raw, "output")
    if output_raw.exists():
        if not output_raw.is_dir():
            raise SystemExit(f"Output path exists and is not a directory: {output_raw}")
        _reject_symlinks_in_tree(output_raw, "output")
        has_entries = any(output_raw.iterdir())
        if not has_entries:
            return "empty"
        if not allow_nonempty_output:
            raise SystemExit(f"Refusing to overwrite non-empty output directory: {output_raw}")
        marker = output_raw / OWNER_MARKER
        if not marker.is_file() or marker.is_symlink():
            raise SystemExit(
                f"Refusing to overwrite non-empty output directory not owned by {OWNER_TOOL_ID}: {output_raw}"
            )
        try:
            meta = json.loads(marker.read_text(encoding="utf-8"))
        except Exception as e:
            raise SystemExit(f"Invalid ownership marker in {output_raw}: {e}")
        if meta.get("tool") != OWNER_TOOL_ID:
            raise SystemExit(f"Output directory ownership mismatch in {output_raw}: tool={meta.get('tool')}")
        return "owned_nonempty"
    return "new"


def main() -> int:
    parser = argparse.ArgumentParser(description="Assemble controlled game-server conf directory")
    parser.add_argument("--repo-conf", required=True, help="Path to clean archive services/game-server/conf")
    parser.add_argument("--overlay", required=True, help="Path to deploy/conf-overlay/game-server")
    parser.add_argument("--manifest", required=True, help="Path to deploy/conf-overlay/manifest.json")
    parser.add_argument("--output", required=True, help="Output assembled conf directory (must be empty or new)")
    parser.add_argument("--external-secrets-dir", default=None, help="Optional approved external secret XML directory")
    parser.add_argument(
        "--allow-nonempty-output",
        action="store_true",
        help="Allow atomically replacing an existing output dir previously created by assemble_conf",
    )
    args = parser.parse_args()

    repo_conf_raw = Path(args.repo_conf)
    overlay_raw = Path(args.overlay)
    manifest_raw = Path(args.manifest)
    output_raw = Path(os.path.abspath(args.output))

    # 0. Pre-flight check of output path, symlink boundaries, and input paths BEFORE any write/delete
    output_state = _check_output_target(output_raw, args.allow_nonempty_output)

    if repo_conf_raw.is_symlink() or not repo_conf_raw.is_dir():
        raise SystemExit(f"Missing or invalid repo-conf directory: {repo_conf_raw}")
    if overlay_raw.is_symlink() or not overlay_raw.is_dir():
        raise SystemExit(f"Missing or invalid overlay directory: {overlay_raw}")
    if manifest_raw.is_symlink() or not manifest_raw.is_file():
        raise SystemExit(f"Missing or invalid manifest file: {manifest_raw}")

    repo_conf = repo_conf_raw.resolve()
    overlay_dir = overlay_raw.resolve()
    manifest_path = manifest_raw.resolve()

    ext_dir = None
    if args.external_secrets_dir is not None:
        ext_raw = Path(args.external_secrets_dir)
        if ext_raw.is_symlink() or not ext_raw.is_dir():
            raise SystemExit(f"Missing or invalid external-secrets-dir: {ext_raw}")
        ext_dir = ext_raw.resolve()

    # Check path overlaps (never allow output to overlap any input or manifest)
    for label, inp in [
        ("repo-conf", repo_conf),
        ("overlay", overlay_dir),
        ("manifest", manifest_path),
    ]:
        if _paths_overlap(output_raw, inp):
            raise SystemExit(f"Path overlap rejected between output ({output_raw}) and {label} ({inp})")
    if ext_dir is not None and _paths_overlap(output_raw, ext_dir):
        raise SystemExit(f"Path overlap rejected between output ({output_raw}) and external-secrets-dir ({ext_dir})")
    if _paths_overlap(repo_conf, overlay_dir):
        raise SystemExit(f"Path overlap rejected between repo-conf ({repo_conf}) and overlay ({overlay_dir})")

    # Reject any symlinks inside input trees
    _reject_symlinks_in_tree(repo_conf, "repo-conf")
    _reject_symlinks_in_tree(overlay_dir, "overlay")
    if ext_dir is not None:
        _reject_symlinks_in_tree(ext_dir, "external-secrets-dir")

    try:
        manifest = json.loads(manifest_path.read_text(encoding="utf-8"))
    except Exception as e:
        raise SystemExit(f"Invalid manifest JSON {manifest_path}: {e}")

    # 1. Verify protected repo anchors (guard against accidental legacy aoz-config overwrite)
    anchors = manifest.get("protected_repo_anchors", {})
    if not anchors:
        raise SystemExit("Manifest has empty protected_repo_anchors")
    for rel, spec in anchors.items():
        fp = repo_conf / rel
        if not fp.is_file():
            raise SystemExit(f"Protected repo anchor missing: {rel}")
        actual_sha = sha256_file(fp)
        if actual_sha != spec["sha256"]:
            raise SystemExit(
                f"Protected repo anchor mismatch for {rel}: actual={actual_sha}, expected={spec['sha256']}. "
                "Refusing to assemble (possible legacy aoz-config regression)."
            )
        verify_xml_wellformed(fp)

    # 1b. Validate XML well-formedness for all repo-conf XML files before staging
    for xml_fp in sorted(repo_conf.rglob("*.xml")):
        if xml_fp.is_file():
            verify_xml_wellformed(xml_fp)

    # 2. Verify all 20 overlay files against manifest SHA-256 and XML root validity
    overlays = manifest.get("required_startup_overlays", [])
    expected_count = manifest.get("required_startup_overlay_count", 20)
    if len(overlays) != expected_count:
        raise SystemExit(f"Manifest overlay count mismatch: len={len(overlays)}, expected={expected_count}")

    for entry in overlays:
        rel = entry["rel_path"]
        ov_fp = overlay_dir / rel
        if not ov_fp.is_file():
            raise SystemExit(f"Missing controlled overlay file: {ov_fp}")
        if (repo_conf / rel).exists():
            raise SystemExit(f"Overlay collision with existing repo-conf file: {rel}")
        actual_sha = sha256_file(ov_fp)
        if actual_sha != entry["overlay_sha256"]:
            raise SystemExit(
                f"Overlay SHA-256 mismatch for {rel}: actual={actual_sha}, expected={entry['overlay_sha256']}"
            )
        children = verify_xml_root(ov_fp, entry["overlay_xml_root"])
        if children != entry["overlay_xml_children"]:
            raise SystemExit(
                f"Overlay XML child count mismatch for {rel}: actual={children}, expected={entry['overlay_xml_children']}"
            )

    # 2b. Pre-validate optional external secret XMLs before any staging/publish
    allowed_secret_rels = {
        e["rel_path"] for e in overlays if e.get("category") == "secret_redacted_empty_root"
    }
    validated_external = []
    if ext_dir is not None:
        for xml_fp in sorted(ext_dir.rglob("*.xml")):
            if xml_fp.is_file():
                rel = xml_fp.relative_to(ext_dir).as_posix()
                if rel not in allowed_secret_rels:
                    raise SystemExit(f"Unapproved XML in external-secrets-dir: {rel}")
                verify_xml_root(xml_fp, "root")
                validated_external.append(rel)

    # 3. Assemble into an independent sibling staging directory; never mutate output_raw before verification
    output_raw.parent.mkdir(parents=True, exist_ok=True)
    staging_dir = Path(tempfile.mkdtemp(prefix=".aoz-conf-stage-", dir=str(output_raw.parent)))
    old_backup = None
    try:
        # Copy repo_conf -> staging_dir
        shutil.copytree(_fs(repo_conf), _fs(staging_dir), dirs_exist_ok=True)

        # Copy controlled overlays (no overwrites allowed against repo_conf)
        for entry in overlays:
            rel = entry["rel_path"]
            dst = staging_dir / rel
            if dst.exists():
                raise SystemExit(f"Refusing to overwrite repo file during overlay copy: {rel}")
            dst.parent.mkdir(parents=True, exist_ok=True)
            shutil.copy2(_fs(overlay_dir / rel), _fs(dst))

        # Copy validated external secrets
        for rel in validated_external:
            cand = ext_dir / rel
            dst = staging_dir / rel
            dst.parent.mkdir(parents=True, exist_ok=True)
            shutil.copy2(_fs(cand), _fs(dst))

        # Post-staging verification of all anchors and overlays inside staging_dir
        for rel, spec in anchors.items():
            if sha256_file(staging_dir / rel) != spec["sha256"]:
                raise SystemExit(f"Post-staging anchor verification failed: {rel}")
        for entry in overlays:
            rel = entry["rel_path"]
            dst = staging_dir / rel
            if not dst.is_file():
                raise SystemExit(f"Post-staging overlay missing: {rel}")
            if rel in validated_external:
                verify_xml_root(dst, "root")
            else:
                if sha256_file(dst) != entry["overlay_sha256"]:
                    raise SystemExit(f"Post-staging overlay SHA-256 mismatch: {rel}")
                if verify_xml_root(dst, entry["overlay_xml_root"]) != entry["overlay_xml_children"]:
                    raise SystemExit(f"Post-staging overlay XML child mismatch: {rel}")

        all_files = sorted(
            p for p in staging_dir.rglob("*") if p.is_file() and p.name != OWNER_MARKER
        )
        marker_payload = {
            "tool": OWNER_TOOL_ID,
            "schema_version": 2,
            "assembled_at": datetime.datetime.now().astimezone().isoformat(timespec="seconds"),
            "total_files": len(all_files),
            "repo_anchors_verified": sorted(anchors.keys()),
            "overlay_applied": len(overlays),
            "external_secrets_applied": validated_external,
        }
        (staging_dir / OWNER_MARKER).write_text(
            json.dumps(marker_payload, indent=2, ensure_ascii=False) + "\n",
            encoding="utf-8",
        )

        # 4. Atomic publish staging_dir -> output_raw
        if output_state == "new":
            os.rename(_fs(staging_dir), _fs(output_raw))
        elif output_state == "empty":
            os.rmdir(_fs(output_raw))
            try:
                os.rename(_fs(staging_dir), _fs(output_raw))
            except Exception:
                output_raw.mkdir(exist_ok=True)
                raise
        elif output_state == "owned_nonempty":
            old_backup = Path(tempfile.mkdtemp(prefix=".aoz-conf-old-", dir=str(output_raw.parent)))
            os.rmdir(_fs(old_backup))
            os.rename(_fs(output_raw), _fs(old_backup))
            try:
                os.rename(_fs(staging_dir), _fs(output_raw))
            except Exception:
                if old_backup.exists() and not output_raw.exists():
                    os.rename(_fs(old_backup), _fs(output_raw))
                raise
            _rmtree(old_backup)
            old_backup = None
    finally:
        if staging_dir.exists():
            _rmtree(staging_dir)

    summary = {
        "total_files": len(all_files),
        "repo_anchors_verified": sorted(anchors.keys()),
        "overlay_applied": len(overlays),
        "external_secrets_applied": validated_external,
        "owner_marker": OWNER_MARKER,
    }
    print(json.dumps(summary, ensure_ascii=False))
    return 0


if __name__ == "__main__":
    sys.exit(main())
