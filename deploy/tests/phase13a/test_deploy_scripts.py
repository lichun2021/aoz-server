#!/usr/bin/env python3
"""Repeatable isolated regression suite for Phase 13-A Round 2 items 2.1, 2.2, 2.3, and 2.4.

Operates strictly inside a caller-specified or temporary isolated directory.
Never touches host systemd, live /opt/aoz-runtime, live DBs, or existing artifacts.
"""
import argparse
import hashlib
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
from pathlib import Path


def sha256_tree_snapshot(root: Path) -> dict:
    snap = {}
    root = Path(os.path.abspath(str(root)))
    for dp, dns, fns in os.walk(str(root), followlinks=False):
        dns.sort()
        for fn in sorted(fns):
            p = Path(dp) / fn
            rel = p.relative_to(root).as_posix()
            if p.is_symlink():
                snap[rel] = ("symlink", os.readlink(str(p)))
            else:
                snap[rel] = ("file", hashlib.sha256(p.read_bytes()).hexdigest())
    return snap


def snapshot_pointers(target_root: Path) -> dict:
    cur = target_root / "current"
    ptr = target_root / "current_release.json"
    return {
        "current_exists": cur.exists() or cur.is_symlink(),
        "current_is_symlink": cur.is_symlink(),
        "current_target": os.readlink(str(cur)) if cur.is_symlink() else (sha256_tree_snapshot(cur) if cur.is_dir() else None),
        "pointer_bytes": ptr.read_bytes() if ptr.is_file() else None,
    }


def run_py(script: Path, args: list, timeout: int = 120) -> subprocess.CompletedProcess:
    return subprocess.run(
        [sys.executable, str(script)] + [str(a) for a in args],
        stdout=subprocess.PIPE,
        stderr=subprocess.STDOUT,
        text=True,
        timeout=timeout,
    )


def pid_alive(pid: int) -> bool:
    if pid <= 0:
        return False
    if os.name == "nt":
        p = subprocess.run(["tasklist", "/FI", f"PID eq {pid}"], stdout=subprocess.PIPE, stderr=subprocess.STDOUT, text=True)
        return str(pid) in p.stdout
    try:
        os.kill(pid, 0)
        return True
    except ProcessLookupError:
        return False
    except PermissionError:
        return True


def _synthetic_builder_script(work_root: Path, jar_dir: Path) -> Path:
    """Write a deterministic synthetic clean-build helper executed strictly inside AOZ_CLEAN_BUILD_ROOT."""
    script = work_root / "synthetic_clean_builder.py"
    script.write_text(
        f"""#!/usr/bin/env python3
import hashlib, os
from pathlib import Path

root = Path(os.environ["AOZ_CLEAN_BUILD_ROOT"]).resolve()
jar_dir = Path({str(jar_dir)!r}).resolve()
mods = [
    "framework",
    "services/sso-server",
    "services/payment-server",
    "services/game-server",
    "services/chat-server",
    "services/ops/gm-tool",
    "services/cross/cross-kingdom-war",
]
runtime5 = {{
    "services/sso-server",
    "services/payment-server",
    "services/game-server",
    "services/chat-server",
    "services/ops/gm-tool",
}}
sep = ";" if os.name == "nt" else ":"
for m in mods:
    mdir = root / m
    # Deterministically derive compiled .class bytes strictly from module src + pom.xml in clean unpacked archive!
    src_bytes = (mdir / "pom.xml").read_bytes() + (mdir / "src" / "main" / "Dummy.java").read_bytes()
    digest = hashlib.sha256(src_bytes).hexdigest()
    cdir = mdir / "target" / "classes"
    cdir.mkdir(parents=True, exist_ok=True)
    (cdir / "Dummy.class").write_bytes(b"\\xca\\xfe\\xba\\xbe" + digest.encode("ascii"))
    if m in runtime5:
        tag = (mdir / "pom.xml").read_text(encoding="utf-8").split("<tag>")[1].split("</tag>")[0]
        jar_a = jar_dir / f"dep-common-{{tag}}.jar"
        jar_b = jar_dir / f"dep-extra-{{tag}}.jar"
        (mdir / "deps.cp").write_text(f"{{jar_a}}{{sep}}{{jar_b}}\\n", encoding="utf-8")
    if m == "services/ops/gm-tool":
        tag = (mdir / "pom.xml").read_text(encoding="utf-8").split("<tag>")[1].split("</tag>")[0]
        (mdir / "lib").mkdir(parents=True, exist_ok=True)
        (mdir / "lib" / "local-gm.jar").write_bytes(f"PK\\x03\\x04gm-{{tag}}".encode("utf-8"))
""",
        encoding="utf-8",
    )
    return script


def make_synthetic_build(
    work_root: Path,
    source_tree: Path,
    tag: str,
    commit: str,
    tree: str,
    jar_dir: Path,
    class_salt: str,
) -> tuple:
    """Create immutable source archive tar and produce a verified clean build + provenance via record-provenance."""
    src_stage = work_root / f"src_stage_{tag}"
    if src_stage.exists():
        shutil.rmtree(src_stage)
    src_stage.mkdir(parents=True)

    mods = [
        "framework",
        "services/sso-server",
        "services/payment-server",
        "services/game-server",
        "services/chat-server",
        "services/ops/gm-tool",
        "services/cross/cross-kingdom-war",
    ]

    jar_a = jar_dir / f"dep-common-{tag}.jar"
    jar_b = jar_dir / f"dep-extra-{tag}.jar"
    jar_a.write_bytes(f"PK\x03\x04synthetic-jar-a-{tag}".encode("utf-8"))
    jar_b.write_bytes(f"PK\x03\x04synthetic-jar-b-{tag}".encode("utf-8"))

    shutil.copytree(source_tree / "deploy", src_stage / "deploy")
    for rel in (
        "deploy/manage.sh",
        "deploy/scripts/manage.sh",
        "deploy/scripts/release_switch.sh",
        "deploy/scripts/run_migrations.sh",
    ):
        fp = src_stage / rel
        if os.name != "nt" and fp.is_file():
            fp.chmod(0o755)

    for m in mods:
        mdir = src_stage / m
        (mdir / "src" / "main").mkdir(parents=True, exist_ok=True)
        (mdir / "pom.xml").write_text(
            f"<project><artifactId>{m}-{tag}</artifactId><tag>{tag}</tag></project>\n", encoding="utf-8"
        )
        (mdir / "src" / "main" / "Dummy.java").write_text(
            f"// synthetic {m} {tag} {class_salt}\nclass Dummy {{}}\n", encoding="utf-8"
        )

    sa_tar = work_root / f"source_{tag}.tar"
    with tarfile.open(sa_tar, "w") as tf:
        for m in mods:
            tf.add(src_stage / m / "pom.xml", arcname=f"{m}/pom.xml")
            tf.add(src_stage / m / "src", arcname=f"{m}/src")
        tf.add(src_stage / "deploy", arcname="deploy")

    builder_py = _synthetic_builder_script(work_root, jar_dir)
    clean_cmd = f'"{sys.executable}" "{builder_py}"'
    broot = work_root / f"build_{tag}"
    if broot.exists():
        shutil.rmtree(broot)
    prov_path = work_root / f"provenance_{tag}.json"
    rs = source_tree / "deploy" / "scripts" / "release_switch.py"
    p = run_py(rs, [
        "record-provenance",
        "--source-archive", sa_tar,
        "--git-commit", commit,
        "--git-tree", tree,
        "--clean-build-cmd", clean_cmd,
        "--emit-build-root", broot,
        "--out", prov_path,
    ])
    assert p.returncode == 0, f"record-provenance failed for {tag}: {p.stdout}"
    return broot, sa_tar, prov_path, jar_a, jar_b, clean_cmd


def test_item_2_1(source_tree: Path, work: Path) -> None:
    asm = source_tree / "deploy" / "scripts" / "assemble_conf.py"
    rs = source_tree / "deploy" / "scripts" / "release_switch.py"
    repo_conf = source_tree / "services" / "game-server" / "conf"
    overlay_dir = source_tree / "deploy" / "conf-overlay" / "game-server"
    manifest = source_tree / "deploy" / "conf-overlay" / "manifest.json"

    tdir = work / "item_2_1"
    tdir.mkdir(parents=True)

    # Pre-existing victim directory whose bytes MUST remain 100% unchanged across all negative cases
    victim = tdir / "victim_nonempty"
    victim.mkdir()
    (victim / "important.txt").write_text("DO_NOT_DELETE_13A_R2\n", encoding="utf-8")
    (victim / "nested").mkdir()
    (victim / "nested" / "keep.bin").write_bytes(b"\x00\x01\x02keep-bytes\xff")
    victim_snap = sha256_tree_snapshot(victim)

    # 2.1a: Non-empty unowned output rejected (default AND even with --allow-nonempty-output)
    for extra in ([], ["--allow-nonempty-output"]):
        p = run_py(asm, [
            "--repo-conf", repo_conf, "--overlay", overlay_dir, "--manifest", manifest,
            "--output", victim,
        ] + extra)
        assert p.returncode != 0, f"Expected non-empty unowned output rejection: {p.stdout}"
        assert sha256_tree_snapshot(victim) == victim_snap, "victim_nonempty mutated!"

    # 2.1b: Wrong input (missing repo-conf) must leave victim untouched
    p = run_py(asm, [
        "--repo-conf", tdir / "no_such_conf", "--overlay", overlay_dir, "--manifest", manifest,
        "--output", victim,
    ])
    assert p.returncode != 0
    assert sha256_tree_snapshot(victim) == victim_snap

    # 2.1c: Symlink output pointing to external victim directory (POSIX & capable Windows)
    sym_out = tdir / "symlink_to_victim"
    symlink_tested = False
    try:
        os.symlink(str(victim), str(sym_out))
        symlink_tested = True
    except OSError:
        symlink_tested = False
    if symlink_tested:
        p = run_py(asm, [
            "--repo-conf", repo_conf, "--overlay", overlay_dir, "--manifest", manifest,
            "--output", sym_out, "--allow-nonempty-output",
        ])
        assert p.returncode != 0, f"Expected symlink output rejection: {p.stdout}"
        assert sym_out.is_symlink(), "Symlink itself should not be deleted"
        assert sha256_tree_snapshot(victim) == victim_snap, "External symlink target mutated!"

        # 2.1c2: Multi-level non-system ancestor symlinks (1-level, 2-level, 3-level) MUST be rejected before mkdir/write!
        victim_entries_before = sorted(p.name for p in victim.iterdir())
        for nested_rel in ("new_conf", "sub/new_conf", "a/b/new_conf"):
            nested_out = sym_out / nested_rel
            p_anc = run_py(asm, [
                "--repo-conf", repo_conf, "--overlay", overlay_dir, "--manifest", manifest,
                "--output", nested_out,
            ])
            assert p_anc.returncode != 0 and "symlinked ancestor" in p_anc.stdout, \
                f"Expected ancestor symlink rejection for {nested_out}: {p_anc.stdout}"
            assert sha256_tree_snapshot(victim) == victim_snap, f"Victim mutated via ancestor symlink {nested_out}!"
            assert sorted(p.name for p in victim.iterdir()) == victim_entries_before, \
                f"Unexpected subdir created inside victim via ancestor symlink {nested_out}!"

    # 2.1d: Source/destination path overlap (same dir, child dir, parent dir)
    repo_copy = tdir / "repo_copy"
    shutil.copytree(repo_conf, repo_copy)
    repo_copy_snap = sha256_tree_snapshot(repo_copy)
    for bad_out in (repo_copy, repo_copy / "sub_out", tdir):
        p = run_py(asm, [
            "--repo-conf", repo_copy, "--overlay", overlay_dir, "--manifest", manifest,
            "--output", bad_out, "--allow-nonempty-output",
        ])
        assert p.returncode != 0, f"Expected path overlap rejection for {bad_out}: {p.stdout}"
        assert sha256_tree_snapshot(repo_copy) == repo_copy_snap, "Overlapping source mutated!"

    # 2.1e: Valid assembly into owned output, then corrupted external-secrets XML must leave owned output 100% byte-unchanged!
    good_out = tdir / "assembled_owned"
    p_ok = run_py(asm, [
        "--repo-conf", repo_conf, "--overlay", overlay_dir, "--manifest", manifest,
        "--output", good_out,
    ])
    assert p_ok.returncode == 0, f"Valid assemble_conf failed: {p_ok.stdout}"
    good_snap = sha256_tree_snapshot(good_out)

    bad_ext = tdir / "bad_secrets"
    bad_ext.mkdir()
    (bad_ext / "google_config.xml").write_text("<root><broken", encoding="utf-8")
    p_bad_xml = run_py(asm, [
        "--repo-conf", repo_conf, "--overlay", overlay_dir, "--manifest", manifest,
        "--output", good_out, "--external-secrets-dir", bad_ext, "--allow-nonempty-output",
    ])
    assert p_bad_xml.returncode != 0, f"Corrupted external XML should fail: {p_bad_xml.stdout}"
    assert sha256_tree_snapshot(good_out) == good_snap, "Owned output mutated on corrupted XML!"

    # Also test corrupted XML inside repo_conf
    bad_repo = tdir / "bad_repo_conf"
    shutil.copytree(repo_conf, bad_repo)
    (bad_repo / "corrupt_test.xml").write_text("<root><unclosed>", encoding="utf-8")
    p_bad_repo = run_py(asm, [
        "--repo-conf", bad_repo, "--overlay", overlay_dir, "--manifest", manifest,
        "--output", good_out, "--allow-nonempty-output",
    ])
    assert p_bad_repo.returncode != 0, f"Corrupted repo XML should fail: {p_bad_repo.stdout}"
    assert sha256_tree_snapshot(good_out) == good_snap, "Owned output mutated on corrupted repo XML!"

    # 2.1f: release_switch.py package anti-accidental-deletion (wrong input, non-empty victim, symlink, overlap)
    jar_dir = tdir / "jars"
    jar_dir.mkdir()
    broot, sa_tar, prov, _, _, _ = make_synthetic_build(
        tdir, source_tree, "v1", "1111111111111111111111111111111111111111",
        "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", jar_dir, "s1"
    )
    for bad_args in (
        ["--build-root", tdir / "missing_build", "--assembled-conf", good_out, "--build-provenance", prov, "--out-release", victim],
        ["--build-root", broot, "--assembled-conf", good_out, "--build-provenance", prov, "--out-release", victim],
        ["--build-root", broot, "--assembled-conf", good_out, "--build-provenance", prov, "--out-release", victim, "--replace-owned-release"],
        ["--build-root", broot, "--assembled-conf", good_out, "--build-provenance", prov, "--out-release", broot / "nested_out"],
    ):
        p = run_py(rs, ["package"] + bad_args)
        assert p.returncode != 0, f"Expected package rejection for {bad_args}: {p.stdout}"
        assert sha256_tree_snapshot(victim) == victim_snap, "release_switch package mutated victim!"

    if symlink_tested:
        victim_entries_before = sorted(p.name for p in victim.iterdir())
        p = run_py(rs, [
            "package", "--build-root", broot, "--assembled-conf", good_out,
            "--build-provenance", prov, "--out-release", sym_out, "--replace-owned-release",
        ])
        assert p.returncode != 0
        assert sha256_tree_snapshot(victim) == victim_snap

        # Multi-level non-system ancestor symlinks for package, record-provenance, switch, rollback
        for nested_rel in ("new_rel", "sub/new_rel", "a/b/new_rel"):
            p_pkg_anc = run_py(rs, [
                "package", "--build-root", broot, "--assembled-conf", good_out,
                "--build-provenance", prov, "--out-release", sym_out / nested_rel,
            ])
            assert p_pkg_anc.returncode != 0 and "symlinked ancestor" in p_pkg_anc.stdout, \
                f"Expected package ancestor symlink rejection for {nested_rel}: {p_pkg_anc.stdout}"
            assert sha256_tree_snapshot(victim) == victim_snap
            assert sorted(p.name for p in victim.iterdir()) == victim_entries_before

        p_prov_anc = run_py(rs, [
            "record-provenance", "--source-archive", sa_tar,
            "--git-commit", "1111111111111111111111111111111111111111",
            "--git-tree", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa",
            "--clean-build-cmd", "true",
            "--emit-build-root", sym_out / "sub" / "emit_build",
            "--out", sym_out / "sub" / "prov.json",
        ])
        assert p_prov_anc.returncode != 0 and "symlinked ancestor" in p_prov_anc.stdout, p_prov_anc.stdout
        assert sha256_tree_snapshot(victim) == victim_snap
        assert sorted(p.name for p in victim.iterdir()) == victim_entries_before

        for cmd_name, extra_args in (
            ("switch", ["--release-dir", good_out, "--no-health-probe"]),
            ("rollback", ["--backup-dir", good_out]),
        ):
            p_tr_anc = run_py(rs, [cmd_name, "--target-root", sym_out / "sub" / "target_root"] + extra_args)
            assert p_tr_anc.returncode != 0 and "symlinked ancestor" in p_tr_anc.stdout, p_tr_anc.stdout
            assert sha256_tree_snapshot(victim) == victim_snap
            assert sorted(p.name for p in victim.iterdir()) == victim_entries_before

        assert sha256_tree_snapshot(good_out) == good_snap, "Existing owned assembled_conf mutated!"

    print(f"OK item_2_1: all anti-accidental-deletion negative cases rejected with 100% byte-identical targets (symlink_tested={symlink_tested})")


def test_item_2_2_and_2_3(source_tree: Path, work: Path) -> None:
    asm = source_tree / "deploy" / "scripts" / "assemble_conf.py"
    rs = source_tree / "deploy" / "scripts" / "release_switch.py"
    repo_conf = source_tree / "services" / "game-server" / "conf"
    overlay_dir = source_tree / "deploy" / "conf-overlay" / "game-server"
    manifest = source_tree / "deploy" / "conf-overlay" / "manifest.json"

    tdir = work / "item_2_2_2_3"
    tdir.mkdir(parents=True)
    jar_dir = tdir / "jars"
    jar_dir.mkdir()

    assembled_conf = tdir / "assembled_conf"
    p_asm = run_py(asm, [
        "--repo-conf", repo_conf, "--overlay", overlay_dir, "--manifest", manifest,
        "--output", assembled_conf,
    ])
    assert p_asm.returncode == 0, p_asm.stdout

    c1, t1 = "1111111111111111111111111111111111111111", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"
    c2, t2 = "2222222222222222222222222222222222222222", "bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb"
    c3, t3 = "3333333333333333333333333333333333333333", "cccccccccccccccccccccccccccccccccccccccc"

    b1, sa1, p1, jar1a, _, clean_cmd1 = make_synthetic_build(tdir, source_tree, "v1", c1, t1, jar_dir, "salt-v1")
    b2, sa2, p2, jar2a, _, clean_cmd2 = make_synthetic_build(tdir, source_tree, "v2", c2, t2, jar_dir, "salt-v2")
    b3, sa3, p3, jar3a, _, clean_cmd3 = make_synthetic_build(tdir, source_tree, "v3", c3, t3, jar_dir, "salt-v3")

    # === Item 2.3 negative tests: Stage A (pre-provenance), Stage B (pre-package), Stage C (pre-switch) ===
    # 2.3-StageA0: Calling record-provenance blindly on pre-existing target/classes without clean build MUST be rejected!
    prov_blind = tdir / "prov_blind_fail.json"
    p_blind = run_py(rs, [
        "record-provenance", "--build-root", b2, "--source-archive", sa2,
        "--git-commit", c2, "--git-tree", t2, "--out", prov_blind,
    ])
    assert p_blind.returncode != 0 and "Refusing to record provenance" in p_blind.stdout, p_blind.stdout
    assert not prov_blind.exists()

    # 2.3-StageA: Mix old v1 payment-server classes into v2 build BEFORE record-provenance -> MUST be rejected!
    b2_stage_a = tdir / "build_v2_stage_a_mixed"
    shutil.copytree(b2, b2_stage_a)
    shutil.rmtree(b2_stage_a / "services" / "payment-server" / "target" / "classes")
    shutil.copytree(b1 / "services" / "payment-server" / "target" / "classes",
                    b2_stage_a / "services" / "payment-server" / "target" / "classes")
    prov_stage_a = tdir / "prov_stage_a_fail.json"
    p_sa = run_py(rs, [
        "record-provenance", "--build-root", b2_stage_a, "--source-archive", sa2,
        "--git-commit", c2, "--git-tree", t2, "--clean-build-cmd", clean_cmd2,
        "--out", prov_stage_a,
    ])
    assert p_sa.returncode != 0 and "Stage-A anti-mix-version gate failed" in p_sa.stdout, f"Stage A should fail: {p_sa.stdout}"
    assert not prov_stage_a.exists()

    # 2.3-StageB: Mixed old single-module compiled artifact AFTER provenance, BEFORE package
    b2_mixed = tdir / "build_v2_mixed"
    shutil.copytree(b2, b2_mixed)
    shutil.rmtree(b2_mixed / "services" / "payment-server" / "target" / "classes")
    shutil.copytree(b1 / "services" / "payment-server" / "target" / "classes",
                    b2_mixed / "services" / "payment-server" / "target" / "classes")
    p_mix = run_py(rs, [
        "package", "--build-root", b2_mixed, "--assembled-conf", assembled_conf,
        "--build-provenance", p2, "--source-archive", sa2, "--out-release", tdir / "rel_mix_fail",
    ])
    assert p_mix.returncode != 0 and "Anti-mix-version" in p_mix.stdout, f"Mixed module should fail: {p_mix.stdout}"
    assert not (tdir / "rel_mix_fail").exists()

    # 2.3b: Exhaustive 20-of-20 missing required XMLs at package stage
    manifest_doc = json.loads(manifest.read_text(encoding="utf-8"))
    overlays_list = manifest_doc["required_startup_overlays"]
    assert len(overlays_list) == 20
    for idx, entry in enumerate(overlays_list, 1):
        rel_xml = entry["rel_path"]
        conf_no_xml = tdir / f"conf_missing_xml_{idx:02d}"
        shutil.copytree(assembled_conf, conf_no_xml)
        (conf_no_xml / rel_xml).unlink()
        out_noxml = tdir / f"rel_noxml_fail_{idx:02d}"
        p_noxml = run_py(rs, [
            "package", "--build-root", b2, "--assembled-conf", conf_no_xml,
            "--build-provenance", p2, "--out-release", out_noxml,
        ])
        shutil.rmtree(conf_no_xml)
        assert p_noxml.returncode != 0 and rel_xml in p_noxml.stdout and not out_noxml.exists(), \
            f"Missing XML {rel_xml} should fail at package: {p_noxml.stdout}"

    # 2.3c: Missing dependency JAR referenced in deps.cp
    b2_nojar = tdir / "build_v2_nojar"
    shutil.copytree(b2, b2_nojar)
    (b2_nojar / "services" / "game-server" / "deps.cp").write_text(str(jar_dir / "missing_dep.jar"), encoding="utf-8")
    p_nojar = run_py(rs, [
        "package", "--build-root", b2_nojar, "--assembled-conf", assembled_conf,
        "--build-provenance", p2, "--out-release", tdir / "rel_nojar_fail",
    ])
    assert p_nojar.returncode != 0 and "Missing dependency JAR" in p_nojar.stdout, f"Missing JAR should fail: {p_nojar.stdout}"

    # 2.3c2: Incompatible or mixed mina-core JARs in deps.cp must be rejected at package
    mina_209 = jar_dir / "mina-core-2.0.9.jar"
    mina_2021 = jar_dir / "mina-core-2.0.21.jar"
    mina_209.write_bytes(b"PK\x05\x06" + b"\x00" * 18)
    mina_2021.write_bytes(b"PK\x05\x06" + b"\x00" * 18 + b"21")
    for tag, cp_text, exp_msg in [
        ("incompat", str(mina_2021), "Incompatible mina-core version"),
        ("mixed", f"{mina_209}{os.pathsep}{mina_2021}", "Multiple mina-core versions"),
    ]:
        b2_mina = tdir / f"build_v2_mina_{tag}"
        shutil.copytree(b2, b2_mina)
        (b2_mina / "services" / "chat-server" / "deps.cp").write_text(cp_text, encoding="utf-8")
        p_mina = run_py(rs, [
            "package", "--build-root", b2_mina, "--assembled-conf", assembled_conf,
            "--build-provenance", p2, "--out-release", tdir / f"rel_mina_{tag}_fail",
        ])
        assert p_mina.returncode != 0 and exp_msg in p_mina.stdout, f"MINA {tag} should fail: {p_mina.stdout}"

    # 2.3d: Keep 33 SQL file count intact, tamper 1 byte in V015 SQL content
    b2_badsql = tdir / "build_v2_badsql"
    shutil.copytree(b2, b2_badsql)
    v15 = b2_badsql / "deploy" / "sql" / "V015__13885_batch4_quick_activities.sql"
    v15.write_bytes(v15.read_bytes() + b"\n-- tamper\n")
    p_badsql = run_py(rs, [
        "package", "--build-root", b2_badsql, "--assembled-conf", assembled_conf,
        "--build-provenance", p2, "--out-release", tdir / "rel_badsql_fail",
    ])
    assert p_badsql.returncode != 0 and "SQL migration content checksum mismatch" in p_badsql.stdout, f"Tampered SQL should fail: {p_badsql.stdout}"

    # 2.3e: Tampered deploy/manage.sh in build-root BEFORE record-provenance & BEFORE package MUST be rejected!
    b2_bad_deploy = tdir / "build_v2_bad_deploy"
    shutil.copytree(b2, b2_bad_deploy)
    dm = b2_bad_deploy / "deploy" / "manage.sh"
    dm.write_bytes(dm.read_bytes() + b"\n# tamper_pre_package\n")
    if os.name != "nt":
        dm.chmod(0o755)
    prov_bad_dep = tdir / "prov_bad_deploy.json"
    p_rp_bad_dep = run_py(rs, [
        "record-provenance", "--build-root", b2_bad_deploy, "--source-archive", sa2,
        "--git-commit", c2, "--git-tree", t2, "--clean-build-cmd", clean_cmd2,
        "--out", prov_bad_dep,
    ])
    assert p_rp_bad_dep.returncode != 0 and "Deploy directory mismatch" in p_rp_bad_dep.stdout, \
        f"Tampered deploy/ should fail record-provenance: {p_rp_bad_dep.stdout}"
    assert not prov_bad_dep.exists()

    out_bad_dep = tdir / "rel_bad_deploy_fail"
    p_pkg_bad_dep = run_py(rs, [
        "package", "--build-root", b2_bad_deploy, "--assembled-conf", assembled_conf,
        "--build-provenance", p2, "--out-release", out_bad_dep,
    ])
    assert p_pkg_bad_dep.returncode != 0 and "Deploy directory tamper/mismatch" in p_pkg_bad_dep.stdout, \
        f"Tampered deploy/manage.sh should fail package: {p_pkg_bad_dep.stdout}"
    assert not out_bad_dep.exists()

    # Package clean v1, v2, v3 bundles
    rel1, rel2, rel3 = tdir / "rel_v1", tdir / "rel_v2", tdir / "rel_v3"
    for broot, sa, prov, out in ((b1, sa1, p1, rel1), (b2, sa2, p2, rel2), (b3, sa3, p3, rel3)):
        pr = run_py(rs, [
            "package", "--build-root", broot, "--assembled-conf", assembled_conf,
            "--build-provenance", prov, "--source-archive", sa, "--out-release", out,
        ])
        assert pr.returncode == 0, f"Clean package failed for {out.name}: {pr.stdout}"
        pv = run_py(rs, ["verify", "--release-dir", out])
        assert pv.returncode == 0, f"Clean verify failed for {out.name}: {pv.stdout}"

    # Helper to forge release-manifest.json file_hashes after tampering deploy/**
    def _forge_release_manifest(bundle_dir: Path) -> None:
        mf_path = bundle_dir / "release-manifest.json"
        mf = json.loads(mf_path.read_text(encoding="utf-8"))
        hashes = {}
        b_res = bundle_dir.resolve()
        for dp, dns, fns in os.walk(str(b_res), followlinks=False):
            dns.sort()
            for fn in sorted(fns):
                fp = Path(dp) / fn
                rel = fp.relative_to(b_res).as_posix()
                if rel in ("release-manifest.json", "backup.sha256"):
                    continue
                hashes[rel] = hashlib.sha256(fp.read_bytes()).hexdigest()
        mf["file_hashes"] = hashes
        mf["file_count"] = len(hashes)
        mf_path.write_text(json.dumps(mf, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")

    # Also verify switch-stage rejection for 2.3: Stage C1/C2 mixed module, deploy tamper + forged manifest, all 20/20 missing XMLs, missing JAR, tampered SQL
    target_root = tdir / "target_root"
    target_root.mkdir()
    empty_ptrs = snapshot_pointers(target_root)

    # 2.3f: Tamper deploy/manage.sh inside packaged bundle AND recompute release-manifest.json -> verify & switch MUST reject!
    rel2_bad_msh = tdir / "rel2_tamper_manage_sh"
    shutil.copytree(rel2, rel2_bad_msh)
    msh_b = rel2_bad_msh / "deploy" / "manage.sh"
    msh_b.write_bytes(msh_b.read_bytes() + b"\n# TAMPERED_MANAGE_SH_FORGED\n")
    if os.name != "nt":
        msh_b.chmod(0o755)
    _forge_release_manifest(rel2_bad_msh)
    p_ver_msh = run_py(rs, ["verify", "--release-dir", rel2_bad_msh])
    assert p_ver_msh.returncode != 0 and "Deploy directory tamper/mismatch" in p_ver_msh.stdout, \
        f"Tampered deploy/manage.sh + forged manifest MUST fail verify: {p_ver_msh.stdout}"
    p_sw_msh = run_py(rs, ["switch", "--target-root", target_root, "--release-dir", rel2_bad_msh, "--no-health-probe"])
    assert p_sw_msh.returncode != 0 and "Deploy directory tamper/mismatch" in p_sw_msh.stdout, \
        f"Tampered deploy/manage.sh + forged manifest MUST fail switch: {p_sw_msh.stdout}"
    assert snapshot_pointers(target_root) == empty_ptrs

    # 2.3g: Tamper deploy/conf-overlay/manifest.json + overlay.sha256 AND recompute release-manifest.json -> verify & switch MUST reject!
    rel2_bad_ov = tdir / "rel2_tamper_overlay_meta"
    shutil.copytree(rel2, rel2_bad_ov)
    ov_mf_b = rel2_bad_ov / "deploy" / "conf-overlay" / "manifest.json"
    ov_doc = json.loads(ov_mf_b.read_text(encoding="utf-8"))
    ov_doc["_tampered_overlay_meta"] = "forged"
    ov_mf_b.write_text(json.dumps(ov_doc, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
    ov_sha_b = rel2_bad_ov / "deploy" / "conf-overlay" / "overlay.sha256"
    ov_sha_b.write_text(ov_sha_b.read_text(encoding="utf-8") + "\n", encoding="utf-8")
    _forge_release_manifest(rel2_bad_ov)
    p_ver_ov = run_py(rs, ["verify", "--release-dir", rel2_bad_ov])
    assert p_ver_ov.returncode != 0 and "Deploy directory tamper/mismatch" in p_ver_ov.stdout, \
        f"Tampered overlay manifest+sha256 + forged manifest MUST fail verify: {p_ver_ov.stdout}"
    p_sw_ov = run_py(rs, ["switch", "--target-root", target_root, "--release-dir", rel2_bad_ov, "--no-health-probe"])
    assert p_sw_ov.returncode != 0 and "Deploy directory tamper/mismatch" in p_sw_ov.stdout, \
        f"Tampered overlay manifest+sha256 + forged manifest MUST fail switch: {p_sw_ov.stdout}"
    assert snapshot_pointers(target_root) == empty_ptrs

    # Stage C1: replace payment-server classes inside packaged rel2 with v1 classes -> rejected before switch
    rel2_c1 = tdir / "rel2_stage_c1_mixed"
    shutil.copytree(rel2, rel2_c1)
    shutil.rmtree(rel2_c1 / "services" / "payment-server" / "target" / "classes")
    shutil.copytree(b1 / "services" / "payment-server" / "target" / "classes",
                    rel2_c1 / "services" / "payment-server" / "target" / "classes")
    p_sw_c1 = run_py(rs, ["switch", "--target-root", target_root, "--release-dir", rel2_c1, "--no-health-probe"])
    assert p_sw_c1.returncode != 0 and "Single-module bytecode tamper/mix detected" in p_sw_c1.stdout
    assert snapshot_pointers(target_root) == empty_ptrs

    # Tampered SQL inside bundle rejected before switch
    rel2_badsql = tdir / "rel2_badsql"
    shutil.copytree(rel2, rel2_badsql)
    v15_b = rel2_badsql / "deploy" / "sql" / "V015__13885_batch4_quick_activities.sql"
    v15_b.write_bytes(v15_b.read_bytes() + b" ")
    p_sw_sql = run_py(rs, ["switch", "--target-root", target_root, "--release-dir", rel2_badsql, "--no-health-probe"])
    assert p_sw_sql.returncode != 0 and "checksum mismatch" in p_sw_sql.stdout
    assert snapshot_pointers(target_root) == empty_ptrs

    # Exhaustive 20-of-20 missing XML inside bundle rejected before switch
    for idx, entry in enumerate(overlays_list, 1):
        rel_xml = entry["rel_path"]
        rel2_noxml = tdir / f"rel2_noxml_{idx:02d}"
        shutil.copytree(rel2, rel2_noxml)
        (rel2_noxml / "services" / "game-server" / "conf" / rel_xml).unlink()
        p_sw_xml = run_py(rs, ["switch", "--target-root", target_root, "--release-dir", rel2_noxml, "--no-health-probe"])
        shutil.rmtree(rel2_noxml)
        assert p_sw_xml.returncode != 0 and rel_xml in p_sw_xml.stdout, \
            f"Missing XML {rel_xml} should fail at switch: {p_sw_xml.stdout}"
        assert snapshot_pointers(target_root) == empty_ptrs

    # Missing JAR referenced by bundle deps.cp rejected before switch
    rel2_nojar = tdir / "rel2_nojar"
    shutil.copytree(rel2, rel2_nojar)
    (rel2_nojar / "services" / "game-server" / "deps.cp").write_text(str(jar_dir / "gone.jar"), encoding="utf-8")
    p_sw_jar = run_py(rs, ["switch", "--target-root", target_root, "--release-dir", rel2_nojar, "--no-health-probe"])
    assert p_sw_jar.returncode != 0 and "Missing dependency JAR" in p_sw_jar.stdout

    print("OK item_2_3: mixed-module, missing-XML, missing-JAR, and 33-SQL content tamper all rejected at package & switch")

    # === Item 2.2 negative & positive tests ===
    # 2.2a: Omitting both --health-cmd and --no-health-probe MUST be rejected (no default-pass!)
    p_noprobe = run_py(rs, ["switch", "--target-root", target_root, "--release-dir", rel1])
    assert p_noprobe.returncode != 0 and "default-pass" in p_noprobe.stdout

    # 2.2b: First release (no prior backup) with failing probe -> BOTH pointers cleaned (strictly absent!)
    pre_empty = snapshot_pointers(target_root)
    assert not pre_empty["current_exists"] and pre_empty["pointer_bytes"] is None
    p_first_fail = run_py(rs, [
        "switch", "--target-root", target_root, "--release-dir", rel1,
        "--health-cmd", f'"{sys.executable}" -c "import sys; sys.exit(9)"',
    ])
    assert p_first_fail.returncode == 2, f"Expected rc=2 on first-release probe fail: {p_first_fail.stdout}"
    assert snapshot_pointers(target_root) == pre_empty, "First-release failure left residual pointer!"

    # 2.2c: First release hard timeout + zero orphan grandchild process
    child_pid_file = tdir / "orphan_child_first.pid"
    spawn_cmd = (
        f'"{sys.executable}" -c '
        f'"import subprocess, sys, time; '
        f'p = subprocess.Popen([sys.executable, \'-c\', \'import time; time.sleep(60)\']); '
        f'open(r\'{child_pid_file}\', \'w\').write(str(p.pid)); '
        f'time.sleep(60)"'
    )
    p_timeout = run_py(rs, [
        "switch", "--target-root", target_root, "--release-dir", rel1,
        "--health-cmd", spawn_cmd, "--health-timeout", "1.5",
    ])
    assert p_timeout.returncode == 2 and '"probe_timed_out": true' in p_timeout.stdout, p_timeout.stdout
    assert snapshot_pointers(target_root) == pre_empty, "First-release timeout left residual pointer!"
    time.sleep(0.3)
    if child_pid_file.is_file():
        cpid = int(child_pid_file.read_text(encoding="utf-8").strip())
        assert not pid_alive(cpid), f"Orphan child process {cpid} survived hard probe timeout!"

    # 2.2d: Clean first release v1 -> then upgrade v1 -> v2 (creates verified backup of v1)
    p_ok1 = run_py(rs, [
        "switch", "--target-root", target_root, "--release-dir", rel1,
        "--health-cmd", f'"{sys.executable}" -c "print(\'v1_ok\')"',
    ])
    assert p_ok1.returncode == 0, p_ok1.stdout
    ptr_v1 = snapshot_pointers(target_root)

    p_ok2 = run_py(rs, [
        "switch", "--target-root", target_root, "--release-dir", rel2,
        "--health-cmd", f'"{sys.executable}" -c "print(\'v2_ok\')"',
    ])
    assert p_ok2.returncode == 0, p_ok2.stdout
    sw2_json = json.loads(p_ok2.stdout.strip().splitlines()[-1])
    backup_v1 = Path(sw2_json["backup_dir"])
    assert (backup_v1 / "backup.sha256").is_file()
    assert "release-manifest.json" in (backup_v1 / "backup.sha256").read_text(encoding="utf-8"), \
        "backup.sha256 MUST include release-manifest.json!"
    backup_v1_snap = sha256_tree_snapshot(backup_v1)
    ptr_v2 = snapshot_pointers(target_root)

    # 2.2e: Upgrade v2 -> v3 with probe failure -> auto-rollback; BOTH pointers strictly equal pre-op v2!
    p_fail3 = run_py(rs, [
        "switch", "--target-root", target_root, "--release-dir", rel3,
        "--health-cmd", f'"{sys.executable}" -c "import sys; sys.exit(7)"',
    ])
    assert p_fail3.returncode == 2 and '"action": "switch_failed_auto_rollback"' in p_fail3.stdout, p_fail3.stdout
    assert snapshot_pointers(target_root) == ptr_v2, "Failed switch did not restore exact pre-op v2 pointers!"

    # 2.2f: Upgrade v2 -> v3 with hard timeout -> auto-rollback + zero orphan child!
    child_pid_file2 = tdir / "orphan_child_v3.pid"
    spawn_cmd2 = (
        f'"{sys.executable}" -c '
        f'"import subprocess, sys, time; '
        f'p = subprocess.Popen([sys.executable, \'-c\', \'import time; time.sleep(60)\']); '
        f'open(r\'{child_pid_file2}\', \'w\').write(str(p.pid)); '
        f'time.sleep(60)"'
    )
    p_to3 = run_py(rs, [
        "switch", "--target-root", target_root, "--release-dir", rel3,
        "--health-cmd", spawn_cmd2, "--health-timeout", "1.5",
    ])
    assert p_to3.returncode == 2 and '"probe_timed_out": true' in p_to3.stdout, p_to3.stdout
    assert snapshot_pointers(target_root) == ptr_v2, "Timed-out switch did not restore exact pre-op v2 pointers!"
    time.sleep(0.3)
    if child_pid_file2.is_file():
        cpid2 = int(child_pid_file2.read_text(encoding="utf-8").strip())
        assert not pid_alive(cpid2), f"Orphan child process {cpid2} survived v3 hard timeout!"

    # 2.2g: Interrupted switch (SIGTERM mid-probe on POSIX) -> restores exact pre-op v2 pointers + zero orphans!
    if os.name != "nt":
        ready_marker = tdir / "probe_running.flag"
        child_pid_int = tdir / "orphan_child_int.pid"
        int_cmd = (
            f'"{sys.executable}" -c '
            f'"import subprocess, sys, time; '
            f'p = subprocess.Popen([sys.executable, \'-c\', \'import time; time.sleep(60)\']); '
            f'open(r\'{child_pid_int}\', \'w\').write(str(p.pid)); '
            f'open(r\'{ready_marker}\', \'w\').write(\'1\'); '
            f'time.sleep(60)"'
        )
        proc_int = subprocess.Popen(
            [sys.executable, str(rs), "switch", "--target-root", str(target_root),
             "--release-dir", str(rel3), "--health-cmd", int_cmd, "--health-timeout", "30"],
            stdout=subprocess.PIPE, stderr=subprocess.STDOUT, text=True,
        )
        deadline = time.time() + 15
        while not ready_marker.is_file() and time.time() < deadline:
            time.sleep(0.05)
        assert ready_marker.is_file(), "Interrupt probe never started"
        proc_int.send_signal(signal.SIGTERM)
        out_int, _ = proc_int.communicate(timeout=15)
        assert proc_int.returncode != 0 and "switch_interrupted_reverted" in out_int, out_int
        assert snapshot_pointers(target_root) == ptr_v2, "Interrupted switch did not restore exact pre-op v2 pointers!"
        time.sleep(0.3)
        cpid_int = int(child_pid_int.read_text(encoding="utf-8").strip())
        assert not pid_alive(cpid_int), f"Orphan child {cpid_int} survived SIGTERM!"

    # 2.2h: Concurrent switch lock contention -> second caller rejected while first runs, first finishes cleanly
    lock_ready = tdir / "lock_probe_running.flag"
    lock_cmd = (
        f'"{sys.executable}" -c '
        f'"import time; open(r\'{lock_ready}\', \'w\').write(\'1\'); time.sleep(2.5)"'
    )
    proc_first = subprocess.Popen(
        [sys.executable, str(rs), "switch", "--target-root", str(target_root),
         "--release-dir", str(rel3), "--health-cmd", lock_cmd, "--health-timeout", "30"],
        stdout=subprocess.PIPE, stderr=subprocess.STDOUT, text=True,
    )
    deadline = time.time() + 15
    while not lock_ready.is_file() and time.time() < deadline:
        time.sleep(0.05)
    assert lock_ready.is_file(), "Primary lock-test switch probe never started"
    p_concurrent = run_py(rs, [
        "switch", "--target-root", target_root, "--release-dir", rel1,
        "--no-health-probe", "--lock-timeout", "0",
    ])
    assert p_concurrent.returncode != 0 and "Concurrent release operation in progress" in p_concurrent.stdout, p_concurrent.stdout
    out_first, _ = proc_first.communicate(timeout=20)
    assert proc_first.returncode == 0, out_first
    sw3_json = json.loads(out_first.strip().splitlines()[-1])
    backup_v2 = Path(sw3_json["backup_dir"])
    backup_v2_snap = sha256_tree_snapshot(backup_v2)
    ptr_v3 = snapshot_pointers(target_root)

    # 2.2i: Rollback negative tests (missing manifest, corrupted manifest, wrong expected-commit, empty backup)
    # -> all MUST fail BEFORE touching current/current_release.json!
    bad_bk_empty = tdir / "bad_bk_empty"
    bad_bk_empty.mkdir()
    bad_bk_nomanifest = tdir / "bad_bk_nomanifest"
    shutil.copytree(backup_v1, bad_bk_nomanifest)
    (bad_bk_nomanifest / "release-manifest.json").unlink()
    bad_bk_tamper_mf = tdir / "bad_bk_tamper_mf"
    shutil.copytree(backup_v1, bad_bk_tamper_mf)
    mf_txt = (bad_bk_tamper_mf / "release-manifest.json").read_text(encoding="utf-8")
    (bad_bk_tamper_mf / "release-manifest.json").write_text(mf_txt + "\n", encoding="utf-8")

    for bad_rb_args in (
        ["--backup-dir", bad_bk_empty],
        ["--backup-dir", bad_bk_nomanifest],
        ["--backup-dir", bad_bk_tamper_mf],
        ["--backup-dir", backup_v1, "--expected-commit", c2],
    ):
        p_bad_rb = run_py(rs, ["rollback", "--target-root", target_root] + bad_rb_args)
        assert p_bad_rb.returncode != 0, f"Expected rollback rejection for {bad_rb_args}: {p_bad_rb.stdout}"
        assert snapshot_pointers(target_root) == ptr_v3, f"Failed rollback mutated pointers for {bad_rb_args}!"

    # 2.2j: Consecutive multiple valid rollbacks (v3 -> v2 -> v1 -> v2)
    # Must restore into new releases/rollback-* dirs (NEVER pointing at backup_dir) and leave backups immutable!
    for bk, exp_c, exp_t in ((backup_v2, c2, t2), (backup_v1, c1, t1), (backup_v2, c2, t2)):
        p_rb = run_py(rs, [
            "rollback", "--target-root", target_root,
            "--backup-dir", bk, "--expected-commit", exp_c, "--expected-tree", exp_t,
        ])
        assert p_rb.returncode == 0, f"Rollback to {bk} failed: {p_rb.stdout}"
        rb_json = json.loads(p_rb.stdout.strip().splitlines()[-1])
        restored_dir = Path(rb_json["restored_release_dir"]).resolve()
        assert restored_dir != bk.resolve(), "Rollback MUST restore into versioned releases/ dir, NOT point directly at backup_dir!"
        ptr_doc = json.loads((target_root / "current_release.json").read_text(encoding="utf-8"))
        assert ptr_doc["git_commit"] == exp_c and ptr_doc["git_tree"] == exp_t
        assert Path(ptr_doc["release_dir"]).resolve() == restored_dir
        if os.name != "nt":
            assert (target_root / "current").resolve() == restored_dir
        cur_mf = json.loads(((target_root / "current") / "release-manifest.json").read_text(encoding="utf-8"))
        assert cur_mf["git_commit"] == exp_c and cur_mf["git_tree"] == exp_t

    # Verify backups remained 100% immutable after consecutive rollbacks
    assert sha256_tree_snapshot(backup_v1) == backup_v1_snap, "backup_v1 was modified during rollback!"
    assert sha256_tree_snapshot(backup_v2) == backup_v2_snap, "backup_v2 was modified during rollback!"

    print("OK item_2_2: locking, probe-required, hard timeout (0 orphans), interrupt recovery, first-release cleanup, backup manifest integrity, and consecutive rollbacks all PASSED")


def test_item_2_4(source_tree: Path, work: Path, git_repo: Path = None, git_commit: str = None) -> None:
    if os.name == "nt":
        print("SKIP item_2_4 bash/ext4 execution on Windows (will run in WSL Linux)")
        return

    tdir = work / "item_2_4"
    tdir.mkdir(parents=True)

    # Verify git archive executable bits when git_repo is provided
    if git_repo and git_commit:
        arch_tar = tdir / "archive_check.tar"
        subprocess.run(
            ["git", "-C", str(git_repo), "archive", "--format=tar", "-o", str(arch_tar), git_commit],
            check=True,
        )
        with tarfile.open(arch_tar, "r") as tf:
            for rel in (
                "deploy/manage.sh",
                "deploy/scripts/manage.sh",
                "deploy/scripts/release_switch.sh",
                "deploy/scripts/run_migrations.sh",
            ):
                m = tf.getmember(rel)
                assert (m.mode & 0o111) == 0o111, f"git archive lacks +x on {rel}: mode={oct(m.mode)}"
        print("OK item_2_4_git_archive: all 4 deploy .sh entrypoints carry 0755 executable bits in git archive")

    # Copy deploy scripts and explicitly STRIP +x (0644) to test ext4 no-exec-bit resilience!
    noexec_deploy = tdir / "noexec_deploy"
    shutil.copytree(source_tree / "deploy", noexec_deploy)
    manage_main = noexec_deploy / "manage.sh"
    manage_wrap = noexec_deploy / "scripts" / "manage.sh"
    manage_main.chmod(0o644)
    manage_wrap.chmod(0o644)
    assert (manage_main.stat().st_mode & 0o111) == 0
    assert (manage_wrap.stat().st_mode & 0o111) == 0

    # Create mock systemctl & mock ss (NEVER touches host systemd!)
    state_dir = tdir / "mock_state"
    state_dir.mkdir()
    call_log = tdir / "systemctl_calls.log"
    mock_systemctl = tdir / "mock_systemctl"
    mock_systemctl.write_text(
        f"""#!/usr/bin/env bash
set -euo pipefail
STATE_DIR="{state_dir}"
LOG="{call_log}"
cmd="$1"
svc="$2"
echo "$cmd $svc" >> "$LOG"
case "$cmd" in
  start)
    echo "active" > "$STATE_DIR/$svc"
    ;;
  stop)
    echo "inactive" > "$STATE_DIR/$svc"
    ;;
  is-active)
    if [[ -f "$STATE_DIR/$svc" ]]; then
      st="$(cat "$STATE_DIR/$svc")"
      echo "$st"
      [[ "$st" == "active" ]] && exit 0 || exit 3
    else
      echo "inactive"
      exit 3
    fi
    ;;
  *)
    exit 1
    ;;
esac
""",
        encoding="utf-8",
    )
    mock_systemctl.chmod(0o755)

    mock_ss = tdir / "mock_ss"
    mock_ss.write_text("#!/usr/bin/env bash\necho 'LISTEN 0 128 127.0.0.1:29721'\n", encoding="utf-8")
    mock_ss.chmod(0o755)

    env = dict(
        os.environ,
        AOZ_SYSTEMCTL_BIN=str(mock_systemctl),
        AOZ_SS_BIN=str(mock_ss),
        AOZ_RESTART_SLEEP="0",
    )

    for script_label, script_path in (("deploy/manage.sh", manage_main), ("deploy/scripts/manage.sh", manage_wrap)):
        call_log.write_text("", encoding="utf-8")
        # Before start -> status must return non-zero (not 0 and not 126!)
        p_st0 = subprocess.run(["bash", str(script_path), "status"], env=env, stdout=subprocess.PIPE, stderr=subprocess.STDOUT, text=True)
        assert p_st0.returncode != 0 and p_st0.returncode != 126, f"{script_label} initial status rc={p_st0.returncode}: {p_st0.stdout}"

        # start -> all 8 active -> status returns 0
        p_start = subprocess.run(["bash", str(script_path), "start"], env=env, stdout=subprocess.PIPE, stderr=subprocess.STDOUT, text=True)
        assert p_start.returncode == 0, f"{script_label} start failed rc={p_start.returncode}: {p_start.stdout}"
        p_st1 = subprocess.run(["bash", str(script_path), "status"], env=env, stdout=subprocess.PIPE, stderr=subprocess.STDOUT, text=True)
        assert p_st1.returncode == 0, f"{script_label} all-active status failed rc={p_st1.returncode}: {p_st1.stdout}"

        # restart on 0644 (no +x) MUST succeed with rc=0 (NEVER exit 126!)
        p_rst = subprocess.run(["bash", str(script_path), "restart"], env=env, stdout=subprocess.PIPE, stderr=subprocess.STDOUT, text=True)
        assert p_rst.returncode == 0, f"{script_label} restart failed rc={p_rst.returncode}: {p_rst.stdout}"

        # Stop a single service -> status MUST return non-zero!
        (state_dir / "aoz-chat").write_text("inactive\n", encoding="utf-8")
        p_st_deg = subprocess.run(["bash", str(script_path), "status"], env=env, stdout=subprocess.PIPE, stderr=subprocess.STDOUT, text=True)
        assert p_st_deg.returncode != 0 and p_st_deg.returncode != 126, \
            f"{script_label} degraded status should be non-zero, got rc={p_st_deg.returncode}"

        # stop -> all 8 stopped
        p_stop = subprocess.run(["bash", str(script_path), "stop"], env=env, stdout=subprocess.PIPE, stderr=subprocess.STDOUT, text=True)
        assert p_stop.returncode == 0, f"{script_label} stop failed rc={p_stop.returncode}: {p_stop.stdout}"
        p_st2 = subprocess.run(["bash", str(script_path), "status"], env=env, stdout=subprocess.PIPE, stderr=subprocess.STDOUT, text=True)
        assert p_st2.returncode != 0 and p_st2.returncode != 126

    print("OK item_2_4_manage_sh: 0644 no-exec-bit bash start/stop/restart/status (0 when 8/8 active, non-zero when any stopped, zero exit 126) PASSED")


def main() -> int:
    parser = argparse.ArgumentParser(description="Isolated regression test suite for Phase 13-A deploy scripts")
    parser.add_argument("--source-tree", required=True, help="Unpacked archive or repo root containing deploy/ & services/game-server/conf")
    parser.add_argument("--work-dir", default=None, help="Optional isolated work dir (defaults to fresh tempdir)")
    parser.add_argument("--git-repo", default=None, help="Optional git repo path for git archive mode check")
    parser.add_argument("--git-commit", default=None, help="Optional git commit for git archive mode check")
    args = parser.parse_args()

    source_tree = Path(args.source_tree).resolve()
    cleanup = False
    if args.work_dir:
        work = Path(args.work_dir).resolve()
        work.mkdir(parents=True, exist_ok=True)
    else:
        work = Path(tempfile.mkdtemp(prefix="aoz-p13a-deploy-test-"))
        cleanup = True

    try:
        test_item_2_1(source_tree, work)
        test_item_2_2_and_2_3(source_tree, work)
        test_item_2_4(
            source_tree,
            work,
            git_repo=Path(args.git_repo).resolve() if args.git_repo else None,
            git_commit=args.git_commit,
        )
        print("ALL_DEPLOY_SCRIPT_TESTS_PASSED")
        return 0
    finally:
        if cleanup and work.exists():
            shutil.rmtree(work, ignore_errors=True)


if __name__ == "__main__":
    sys.exit(main())
