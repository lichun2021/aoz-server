#!/usr/bin/env python3
"""Controlled game-server conf assembly with SHA-256 verification and anchor protection.

Assembles clean game-server conf from:
  1. Repository conf (services/game-server/conf, preserving all 1.3.885 items & heroes)
  2. Controlled overlay (deploy/conf-overlay/game-server, 20 required startup XMLs)
  3. Optional external secrets dir (only for approved channel configs; never committed to Git)
"""
import argparse
import hashlib
import json
import shutil
import sys
import xml.etree.ElementTree as ET
from pathlib import Path


def sha256_file(path: Path) -> str:
    return hashlib.sha256(path.read_bytes()).hexdigest()


def verify_xml_root(path: Path, expected_root: str) -> int:
    root = ET.fromstring(path.read_bytes())
    if root.tag != expected_root:
        raise SystemExit(f"XML root mismatch for {path}: got <{root.tag}>, expected <{expected_root}>")
    return len(list(root))


def main() -> int:
    parser = argparse.ArgumentParser(description="Assemble controlled game-server conf directory")
    parser.add_argument("--repo-conf", required=True, help="Path to clean archive services/game-server/conf")
    parser.add_argument("--overlay", required=True, help="Path to deploy/conf-overlay/game-server")
    parser.add_argument("--manifest", required=True, help="Path to deploy/conf-overlay/manifest.json")
    parser.add_argument("--output", required=True, help="Output assembled conf directory (must be empty or new)")
    parser.add_argument("--external-secrets-dir", default=None, help="Optional approved external secret XML directory")
    parser.add_argument("--allow-nonempty-output", action="store_true", help="Allow overwriting existing output dir")
    args = parser.parse_args()

    repo_conf = Path(args.repo_conf).resolve()
    overlay_dir = Path(args.overlay).resolve()
    manifest_path = Path(args.manifest).resolve()
    output_dir = Path(args.output).resolve()

    if not repo_conf.is_dir():
        raise SystemExit(f"Missing repo-conf directory: {repo_conf}")
    if not overlay_dir.is_dir():
        raise SystemExit(f"Missing overlay directory: {overlay_dir}")
    if not manifest_path.is_file():
        raise SystemExit(f"Missing manifest file: {manifest_path}")

    manifest = json.loads(manifest_path.read_text(encoding="utf-8"))

    # 1. Verify protected repo anchors (guard against accidental legacy aoz-config overwrite)
    anchors = manifest.get("protected_repo_anchors", {})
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

    # 2. Verify all 20 overlay files against manifest SHA-256 and XML root validity
    overlays = manifest.get("required_startup_overlays", [])
    if len(overlays) != manifest.get("required_startup_overlay_count", 20):
        raise SystemExit("Manifest overlay count mismatch")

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

    # 3. Copy repo_conf -> output_dir
    if output_dir.exists():
        if not args.allow_nonempty_output and any(output_dir.iterdir()):
            raise SystemExit(f"Output directory is not empty: {output_dir}")
        shutil.rmtree(output_dir)
    shutil.copytree(repo_conf, output_dir)

    # 4. Copy controlled overlays (no overwrites allowed against repo_conf)
    for entry in overlays:
        rel = entry["rel_path"]
        dst = output_dir / rel
        if dst.exists():
            raise SystemExit(f"Refusing to overwrite repo file during overlay copy: {rel}")
        dst.parent.mkdir(parents=True, exist_ok=True)
        shutil.copy2(overlay_dir / rel, dst)

    # 5. Optional external secret channel configs (strictly whitelisted to secret_redacted_empty_root items)
    applied_external = []
    if args.external_secrets_dir:
        ext_dir = Path(args.external_secrets_dir).resolve()
        allowed_secret_rels = {
            e["rel_path"] for e in overlays if e.get("category") == "secret_redacted_empty_root"
        }
        for rel in sorted(allowed_secret_rels):
            cand = ext_dir / rel
            if cand.is_file():
                verify_xml_root(cand, "root")
                dst = output_dir / rel
                dst.parent.mkdir(parents=True, exist_ok=True)
                shutil.copy2(cand, dst)
                applied_external.append(rel)

    # 6. Write summary (hashes only, no secret content)
    all_files = sorted(p for p in output_dir.rglob("*") if p.is_file())
    summary = {
        "total_files": len(all_files),
        "repo_anchors_verified": sorted(anchors.keys()),
        "overlay_applied": len(overlays),
        "external_secrets_applied": applied_external,
    }
    print(json.dumps(summary, ensure_ascii=False))
    return 0


if __name__ == "__main__":
    sys.exit(main())
