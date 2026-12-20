#!/usr/bin/env python3
"""Phase 13-B automated regression suite:
1. migrations.py payment_order.game_uuid compatibility matrix:
   - Fresh DB (V001..V033): creates varchar(64), idempotent re-run passes.
   - Stock AOZ-15516 DB (varchar(100) NULL + KEY idx_game_uuid): upgrades V027..V033,
     preserves varchar(100) width & idx_game_uuid, idempotent re-run skips 33/33.
   - 10 negative cases: varchar(63), varchar(5) DEFAULT '', int, char(100), NOT NULL,
     DEFAULT '', STORED GENERATED, UNIQUE KEY(game_uuid), composite UNIQUE KEY(game_uuid,id),
     and missing game_uuid after V029 -> ALL rejected with 'unexpected game_uuid definition'.
2. remediate_pre_v028.py:
   - dry-run, apply, idempotent re-apply, verify, rollback, and conflict-abort negative cases.
3. prepare_runtime_env.py:
   - ipdatacloud_cn_city.dat validation (2052 all-zero, valid non-zero, corrupt/short rejection).
   - systemd unit rendering & classpath isolation (no legacy paths, no doomsday-framework-*.jar,
     current/framework/target/classes ahead of lib/* & deps.cp, Scheme A dual switches).
   - unit backup & rollback with SHA-256 verification.
   - MuMu 12 (10.0.2.2) system.conf & SQL rendering (preserves 127.0.0.1 loopback).
"""
import hashlib
import json
import os
import re
import shutil
import subprocess as sp
import sys
import tempfile
import time
from pathlib import Path

HERE = Path(__file__).resolve().parent
ROOT = HERE.parents[2]
MIGRATIONS = ROOT / "deploy/scripts/migrations.py"
REMEDIATE = ROOT / "deploy/phase13b/remediate_pre_v028.py"
PREP_ENV = ROOT / "deploy/phase13b/prepare_runtime_env.py"
OPENING_DIR = ROOT / "deploy/tests/opening"
GAME_SQL = ROOT / "services/game-server/sql/create.sql"

sys.path.insert(0, str(ROOT / "deploy/phase13b"))
import prepare_runtime_env as pre  # noqa: E402


def start_mysql_instance(work: Path):
    if os.name == "nt":
        sys.path.insert(0, str(OPENING_DIR))
        from windows_mysql import instance
        return instance()
    raise RuntimeError("Linux helper handled below")


class LinuxMySQL:
    def __init__(self, work: Path):
        self.work = work
        self.data = work / "data"
        self.sock = work / "m.sock"
        self.pid = work / "m.pid"
        self.proc = None

    def __enter__(self):
        self.data.mkdir(parents=True, exist_ok=True)
        opts = [
            "mysqld", "--no-defaults",
            f"--datadir={self.data}", f"--socket={self.sock}",
            f"--pid-file={self.pid}", f"--log-error={self.work / 'db.log'}",
            "--skip-networking", "--mysqlx=0", "--skip-log-bin",
            "--secure-file-priv=NULL", "--innodb-buffer-pool-size=48M",
            "--default-authentication-plugin=mysql_native_password",
        ]
        if os.geteuid() == 0:
            subprocess_chown = sp.run(["chown", "-R", "mysql:mysql", str(self.work)], check=True)
            opts.insert(2, "--user=mysql")
        sp.run(opts + ["--initialize-insecure"], check=True, capture_output=True)
        self.proc = sp.Popen(opts, stdout=sp.DEVNULL, stderr=sp.DEVNULL)
        for _ in range(300):
            if self.pid.exists() and self.sock.is_socket():
                break
            assert self.proc.poll() is None, (self.work / "db.log").read_text(errors="replace")[-400:]
            time.sleep(0.1)
        assert self.sock.is_socket()
        env = dict(
            os.environ,
            DB_SOCKET=str(self.sock),
            DB_USER="root",
            DB_NAME="doomsday_game1",
            LANG="C.UTF-8",
        )
        env.pop("MYSQL_PWD", None)
        env.pop("MYSQL_HOST", None)

        def q(sql):
            return sp.check_output(
                ["mysql", "--no-defaults", "--protocol=SOCKET", f"--socket={self.sock}",
                 "--user=root", "--default-character-set=utf8mb4", "-BN"],
                input=sql, text=True, env=env,
            ).removesuffix("\n")

        uuid = q("SELECT @@server_uuid")
        env["AOZ_INSTANCE_UUID"] = uuid
        return self.work, env, q

    def __exit__(self, exc_type, exc, tb):
        if self.proc is not None:
            self.proc.terminate()
            self.proc.wait(timeout=40)


def open_mysql():
    if os.name == "nt":
        sys.path.insert(0, str(OPENING_DIR))
        from windows_mysql import instance
        return instance()
    td = tempfile.TemporaryDirectory(prefix="aoz-p13b-test-", dir="/tmp")

    class _Wrap:
        def __enter__(self):
            self.inner = LinuxMySQL(Path(td.name))
            return self.inner.__enter__()

        def __exit__(self, *a):
            try:
                return self.inner.__exit__(*a)
            finally:
                td.cleanup()

    return _Wrap()


def seed_minimal_base(q, env):
    v10 = next((ROOT / "deploy/sql").glob("V010*")).read_text(encoding="utf-8")
    env["AOZ_V010_DISABLED"] = ",".join(sorted({
        f"{a}.{b}" for a, b in re.findall(r"^CALL aoz_add_col_if_missing\('(\w+)', '(\w+)'", v10, re.M)
        if a not in ("doomsday_game1", "doomsday_activity")
    }))
    ddl = "CREATE DATABASE doomsday_game1; CREATE DATABASE doomsday_activity; CREATE DATABASE doomsday_cross_kingdom_war;\n"
    ddl += (OPENING_DIR / "base.sql").read_text(encoding="utf-8") + "\nUSE doomsday_game1;\n"
    create_sql = GAME_SQL.read_text(encoding="utf-8")
    for table in [
        "user_flame_log", "user_info", "super_cycle_war_batch_operation",
        "payment_order", "payment_record", "user_accl_line_data",
        "user_accl_task_act", "user_open_fund_activity", "system_conf",
        "item_info", "user_hotsale",
    ]:
        ddl += re.search(r"CREATE TABLE `" + table + r"` \(.*?\n\) ENGINE=.*?;", create_sql, re.S)[0] + "\n"
    q(ddl + """
        CREATE TABLE kingdom_log(war_id bigint PRIMARY KEY);
        CREATE TABLE user_info_ext(id bigint PRIMARY KEY,tutorial_index int);
        CREATE TABLE user_mini_game(id bigint PRIMARY KEY,game_type int);
        USE doomsday_activity;
        CREATE TABLE push_notify(id bigint primary key,name varchar(50),begin_time bigint,end_time bigint);
        CREATE TABLE broadcast_mail(id bigint primary key,mail_type int,send_time int,title bigint,content bigint);
    """)


def run_mig(env, *args, expect_ok=True, expect_err=None):
    p = sp.run([sys.executable, str(MIGRATIONS), *args], env=env, capture_output=True, text=True, timeout=90)
    assert "Traceback" not in p.stderr, p.stderr
    if expect_ok:
        assert p.returncode == 0, f"expected rc=0, got {p.returncode}: {p.stderr}"
    else:
        assert p.returncode != 0, f"expected failure for {args}, got rc=0: {p.stdout}"
        if expect_err:
            assert expect_err in p.stderr, f"expected '{expect_err}' in stderr, got: {p.stderr}"
    return p


def test_game_uuid_fresh_and_negatives():
    with open_mysql() as (work, env, q):
        seed_minimal_base(q, env)
        # 1. Negative pre-V029 game_uuid definitions (minimal AOZ-15516 compatibility strictly rejects arbitrary widths/indexes!)
        bad_defs = [
            ("narrow_63", "ADD COLUMN game_uuid VARCHAR(63) NULL", None),
            ("unverified_width_80", "ADD COLUMN game_uuid VARCHAR(80) NULL", None),
            ("unverified_width_128", "ADD COLUMN game_uuid VARCHAR(128) NULL", None),
            ("unverified_width_1024", "ADD COLUMN game_uuid VARCHAR(1024) NULL", None),
            ("narrow_5_default", "ADD COLUMN game_uuid VARCHAR(5) DEFAULT ''", None),
            ("wrong_type_int", "ADD COLUMN game_uuid INT NULL", None),
            ("wrong_type_char100", "ADD COLUMN game_uuid CHAR(100) NULL", None),
            ("not_null", "ADD COLUMN game_uuid VARCHAR(100) NOT NULL", None),
            ("non_null_default", "ADD COLUMN game_uuid VARCHAR(100) NULL DEFAULT ''", None),
            ("generated_stored", "ADD COLUMN game_uuid VARCHAR(100) GENERATED ALWAYS AS ('x') STORED", None),
            ("unique_key", "ADD COLUMN game_uuid VARCHAR(100) NULL, ADD UNIQUE KEY idx_game_uuid(game_uuid)", "idx_game_uuid"),
            ("composite_unique", "ADD COLUMN game_uuid VARCHAR(100) NULL, ADD UNIQUE KEY uq_guuid_id(game_uuid, id)", "uq_guuid_id"),
            ("arbitrary_index_name", "ADD COLUMN game_uuid VARCHAR(100) NULL, ADD KEY idx_random_guuid(game_uuid)", "idx_random_guuid"),
            ("composite_non_unique", "ADD COLUMN game_uuid VARCHAR(100) NULL, ADD KEY idx_game_uuid(game_uuid, user_id)", "idx_game_uuid"),
            ("prefix_index", "ADD COLUMN game_uuid VARCHAR(100) NULL, ADD KEY idx_game_uuid(game_uuid(32))", "idx_game_uuid"),
            ("v029_64_with_index", "ADD COLUMN game_uuid VARCHAR(64) NULL, ADD KEY idx_game_uuid(game_uuid)", "idx_game_uuid"),
        ]
        for label, alter_sql, drop_idx in bad_defs:
            q(f"ALTER TABLE doomsday_game1.payment_order {alter_sql};")
            run_mig(env, "--fresh", expect_ok=False, expect_err="unexpected game_uuid definition")
            if drop_idx:
                q(f"ALTER TABLE doomsday_game1.payment_order DROP INDEX {drop_idx}, DROP COLUMN game_uuid;")
            else:
                q("ALTER TABLE doomsday_game1.payment_order DROP COLUMN game_uuid;")
        # 2. Fresh V001..V033 creates varchar(64) NULL and passes idempotent re-run
        r1 = run_mig(env, "--fresh")
        assert r1.stdout.count("apply ") == 33
        col = q("SHOW COLUMNS FROM doomsday_game1.payment_order LIKE 'game_uuid'").split("\t")
        assert col[1] == "varchar(64)" and col[2] == "YES" and col[3] == "", col
        r2 = run_mig(env)
        assert r2.stdout.count("skip ") == 33
        # 3. Missing game_uuid after V029 must still be rejected
        q("ALTER TABLE doomsday_game1.payment_order DROP COLUMN game_uuid;")
        run_mig(env, expect_ok=False, expect_err="unexpected game_uuid definition")
        q("ALTER TABLE doomsday_game1.payment_order ADD COLUMN game_uuid VARCHAR(64) NULL;")
        run_mig(env)
    print("PASS: test_game_uuid_fresh_and_negatives (16 pre-V029 + 1 post-V029 negatives + fresh 33/33)")


def test_game_uuid_stock_aoz15516_compat():
    with open_mysql() as (work, env, q):
        seed_minimal_base(q, env)
        # Simulate AOZ-15516 stock schema: game_uuid varchar(100) NULL + non-unique idx_game_uuid
        q("ALTER TABLE doomsday_game1.payment_order ADD COLUMN game_uuid VARCHAR(100) NULL, ADD KEY idx_game_uuid(game_uuid);")
        q("INSERT INTO doomsday_game1.payment_order(id,user_id,order_id,payment_type,source,source_order_id,gid,payment_channel,status,create_time,ammount,game_uuid) "
          "VALUES(1,100,'ord1',1,'sandbox_test','sandbox_test_ord1',10001,'sandbox',3,1797564041735,0.99,'12345678-1234-1234-1234-123456789012');")
        # Simulate V001..V027 applied in legacy schema_migrations
        q("""USE doomsday_game1;
            CREATE TABLE IF NOT EXISTS schema_migrations (
                version VARCHAR(32) PRIMARY KEY, description VARCHAR(255) NOT NULL,
                applied_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
            ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
        """)
        for n in range(1, 28):
            sql = next((ROOT / "deploy/sql").glob(f"V{n:03d}__*")).read_text(encoding="utf-8")
            if n == 10:
                q("USE doomsday_game1; SET @aoz_disabled='" + env["AOZ_V010_DISABLED"] + "';\n" + sql)
            elif n in (11, 16):
                q("USE doomsday_game1; SET @aoz_seed=1;\n" + sql)
            else:
                q("USE doomsday_game1;\n" + sql)
        # Legacy V011 originally seeded 9100008 (1021) and 9100010 (1055) before they moved to V028
        q("""USE doomsday_activity;
            INSERT IGNORE INTO activity(id,type,name,description,begin_time,end_time,status,visible,scrap)
            VALUES(9100008,1021,'s1021','d',1,2,1,1,0),(9100010,1055,'s1055','d',1,2,1,1,0);
            INSERT IGNORE INTO activity_server(id,activity_id,server_id,enable)
            VALUES(9100008,9100008,1,1),(9100010,9100010,1,1);
            INSERT IGNORE INTO activity_data(activity_id,xml_data,last_change_time,enable)
            VALUES(9100008,'<root/>',1,1),(9100010,'<root/>',1,1);
        """)
        # Baseline V027 -> apply V028..V033 -> idempotent skip 33/33
        run_mig(env, "--baseline", "V027")
        r_up = run_mig(env)
        assert r_up.stdout.count("apply ") == 6 and r_up.stdout.count("skip ") == 27, r_up.stdout
        r_idem = run_mig(env)
        assert r_idem.stdout.count("skip ") == 33 and r_idem.stdout.count("apply ") == 0
        # Verify varchar(100) width, idx_game_uuid, and existing row are 100% preserved!
        col = q("SHOW COLUMNS FROM doomsday_game1.payment_order LIKE 'game_uuid'").split("\t")
        assert col[1] == "varchar(100)" and col[2] == "YES" and col[3] == "MUL", col
        idx = q("SHOW INDEX FROM doomsday_game1.payment_order WHERE Key_name='idx_game_uuid'")
        assert "idx_game_uuid" in idx and "\t1\t" in idx, idx
        val = q("SELECT game_uuid FROM doomsday_game1.payment_order WHERE id=1")
        assert val == "12345678-1234-1234-1234-123456789012"
        # Also verify official AOZ-15516 SQL index name 'game_uuid' is accepted, while arbitrary/unique/composite/prefix are rejected
        q("ALTER TABLE doomsday_game1.payment_order DROP INDEX idx_game_uuid, ADD KEY game_uuid(game_uuid);")
        run_mig(env)
        q("ALTER TABLE doomsday_game1.payment_order DROP INDEX game_uuid, ADD UNIQUE KEY idx_game_uuid(game_uuid);")
        run_mig(env, expect_ok=False, expect_err="unexpected game_uuid definition")
        q("ALTER TABLE doomsday_game1.payment_order DROP INDEX idx_game_uuid, ADD KEY idx_other_name(game_uuid);")
        run_mig(env, expect_ok=False, expect_err="unexpected game_uuid definition")
    print("PASS: test_game_uuid_stock_aoz15516_compat (V027->V033 preserves varchar(100)+idx_game_uuid/game_uuid & rejects anomalies)")


def test_remediate_tool_lifecycle_and_conflicts():
    with open_mysql() as (work, env, q):
        seed_minimal_base(q, env)
        q("""
            USE doomsday_game1;
            INSERT INTO user_info(id,name,language,stamina,level,mojo,free_mojo,create_time,server_id,login_channel,register_channel)
            VALUES(70001,'devtest',1,100,0,0,420,1797197349,0,'camel_google_dev','camel_google_dev');
            INSERT INTO item_info(id,user_id,gid,level,count,expire_time)
            VALUES(55,70001,67240110,0,6,0),(56,70001,67240092,0,2,0),
                  (63,70001,67240110,0,2,0),(64,70001,67240092,0,2,0);
            USE doomsday_cross_kingdom_war;
            CREATE TABLE IF NOT EXISTS super_cycle_war_user(id BIGINT PRIMARY KEY);
            CREATE TABLE IF NOT EXISTS super_cycle_war_alli(id BIGINT PRIMARY KEY);
            CREATE TABLE IF NOT EXISTS super_cycle_match(id BIGINT PRIMARY KEY);
            CREATE TABLE IF NOT EXISTS battle_chat_share(id BIGINT PRIMARY KEY, give_flower VARCHAR(512) NOT NULL DEFAULT '');
            INSERT INTO super_cycle_war(id,week_start_time,power_et) VALUES(9100029,1797782400000,1797868800000);
            INSERT INTO super_cycle_war_realm(war_id,server_id,power_score,power_reward,recruit_score,recruit_reward,
              farm_score,farm_reward,npc_score,npc_reward,kill_score,kill_reward,total_score,total_reward,
              carnival1_score,carnival1_reward)
            VALUES(9100029,1,0,0,0,0,0,0,0,0,0,0,0,0,0,0),(9100029,2,0,0,0,0,0,0,0,0,0,0,0,0,0,0);
            INSERT INTO super_cycle_match VALUES(1);
        """)
        # Build test fixture fingerprints explicitly (default production fingerprints must reject synthetic fixture!)
        r1_fp_payload = "55|70001|67240110|0|6|0\n56|70001|67240092|0|2|0\n63|70001|67240110|0|2|0\n64|70001|67240092|0|2|0\n"
        r1_test_fp = hashlib.sha256(r1_fp_payload.encode("utf-8")).hexdigest()
        r2_war_row = q("SELECT CONCAT_WS('|', id, week_start_time, power_st, power_et, recruit_st, recruit_et, farm_st, farm_et, npc_st, npc_et, kill_st, kill_et, carnival1_st, carnival1_et) FROM doomsday_cross_kingdom_war.super_cycle_war ORDER BY id;")
        r2_realm_rows = q("SELECT CONCAT_WS('|', id, war_id, server_id, power_score, power_reward, recruit_score, recruit_reward, farm_score, farm_reward, npc_score, npc_reward, kill_score, kill_reward, total_score, total_reward, carnival1_score, carnival1_reward) FROM doomsday_cross_kingdom_war.super_cycle_war_realm ORDER BY id;")
        r2_test_fp = hashlib.sha256((r2_war_row + "\n---REALMS---\n" + r2_realm_rows + "\n").encode("utf-8")).hexdigest()
        q("INSERT INTO doomsday_activity.activity_data(activity_id,xml_data,last_change_time,enable) VALUES(9100029,'<unexpected/>',1,1);")
        default_cmd = [sys.executable, str(REMEDIATE), "--socket", env["DB_SOCKET"], "--user", env["DB_USER"], "--expected-uuid", env["AOZ_INSTANCE_UUID"]]
        base_cmd = default_cmd + ["--r1-fingerprint", r1_test_fp, "--r2-fingerprint", r2_test_fp]
        # Conflict 0: default snapshot evidence fingerprint MUST reject synthetic test rows (never auto-deletes by count/order alone!)
        bad_fp_default = sp.run(default_cmd + ["--dry-run"], capture_output=True, text=True)
        assert bad_fp_default.returncode != 0 and "R1 snapshot evidence fingerprint mismatch" in bad_fp_default.stderr
        # Conflict 1: wrong UUID rejected
        bad_uuid = sp.run([sys.executable, str(REMEDIATE), "--socket", env["DB_SOCKET"], "--user", env["DB_USER"], "--expected-uuid", "00000000-0000-0000-0000-000000000000", "--dry-run"], capture_output=True, text=True)
        assert bad_uuid.returncode != 0 and "server_uuid mismatch" in bad_uuid.stderr
        # Conflict 2: unexpected XML SHA-256 rejected
        bad_xml = sp.run(base_cmd + ["--dry-run"], capture_output=True, text=True)
        assert bad_xml.returncode != 0 and "unexpected 9100029 XML SHA-256" in bad_xml.stderr
        # Align 9100029 XML to V028 so we can test R1/R2/R4 mutation conflicts
        v028_xml = re.search(
            r"INSERT INTO seed_activity_data \(activity_id, xml_data, last_change_time, enable\)\s*VALUES \(9100029, _utf8mb4'(.*?)', @v028_now_ms, 1\);",
            (ROOT / "deploy/sql/V028__align_opening_event_hall_activities.sql").read_text(encoding="utf-8"),
            re.S,
        ).group(1).replace("''", "'").encode("utf-8")
        q(f"UPDATE doomsday_activity.activity_data SET xml_data=CONVERT(0x{v028_xml.hex()} USING utf8mb4) WHERE activity_id=9100029;")
        # Conflict 2b: mutating R1 row PK/count breaks fingerprint -> rejected
        q("UPDATE doomsday_game1.item_info SET count=7 WHERE id=55;")
        bad_r1_mut = sp.run(base_cmd + ["--dry-run"], capture_output=True, text=True)
        assert bad_r1_mut.returncode != 0 and "R1 snapshot evidence fingerprint mismatch" in bad_r1_mut.stderr
        q("UPDATE doomsday_game1.item_info SET count=6 WHERE id=55;")
        # Conflict 3: non-zero realm score rejected
        q("UPDATE doomsday_cross_kingdom_war.super_cycle_war_realm SET power_score=10 WHERE server_id=1;")
        bad_score = sp.run(base_cmd + ["--dry-run"], capture_output=True, text=True)
        assert bad_score.returncode != 0 and "non-zero power_score" in bad_score.stderr
        q("UPDATE doomsday_cross_kingdom_war.super_cycle_war_realm SET power_score=0 WHERE server_id=1;")
        # Conflict 4: non-zero super_cycle_war_user rejected
        q("INSERT INTO doomsday_cross_kingdom_war.super_cycle_war_user VALUES(1);")
        bad_user = sp.run(base_cmd + ["--dry-run"], capture_output=True, text=True)
        assert bad_user.returncode != 0 and "non-empty participation" in bad_user.stderr
        q("DELETE FROM doomsday_cross_kingdom_war.super_cycle_war_user;")
        # Conflict 5: non-empty battle_chat_share rejected for R4
        q("INSERT INTO doomsday_cross_kingdom_war.battle_chat_share VALUES(1, 'x');")
        bad_r4 = sp.run(base_cmd + ["--dry-run"], capture_output=True, text=True)
        assert bad_r4.returncode != 0 and "battle_chat_share has 1 rows" in bad_r4.stderr
        q("DELETE FROM doomsday_cross_kingdom_war.battle_chat_share;")
        # Dry-run -> Apply -> Idempotent re-apply -> Verify -> Pre-V028 Rollback -> Post-V028 Rollback Refusal
        dr = sp.run(base_cmd + ["--dry-run"], capture_output=True, text=True, check=True)
        djson = json.loads(dr.stdout)
        assert djson["R1_item_info"]["status"] == "NEEDS_REMEDIATION"
        assert djson["R2_1087_war"]["status"] == "NEEDS_REMEDIATION"
        assert djson["R3_9100029_xml"]["status"] == "ALREADY_ALIGNED"
        assert djson["R4_battle_chat_share_give_flower"]["status"] == "NEEDS_REMEDIATION"
        ap1 = json.loads(sp.run(base_cmd + ["--apply"], capture_output=True, text=True, check=True).stdout)
        assert ap1["results"][0]["action"] == "applied" and ap1["results"][1]["action"] == "applied" and ap1["results"][3]["action"] == "applied"
        ap2 = json.loads(sp.run(base_cmd + ["--apply"], capture_output=True, text=True, check=True).stdout)
        assert all(r["action"] == "skip" for r in ap2["results"])
        vf = json.loads(sp.run(base_cmd + ["--verify"], capture_output=True, text=True, check=True).stdout)
        assert vf["ok"] is True
        rb = json.loads(sp.run(base_cmd + ["--rollback"], capture_output=True, text=True, check=True).stdout)
        assert q("SELECT COUNT(*) FROM doomsday_game1.item_info WHERE user_id=70001") == "4"
        assert q("SELECT COUNT(*) FROM doomsday_cross_kingdom_war.super_cycle_war") == "1"
        assert q("SELECT COUNT(*) FROM doomsday_cross_kingdom_war.super_cycle_war_realm") == "2"
        assert "varchar(512)" in q("SHOW COLUMNS FROM doomsday_cross_kingdom_war.battle_chat_share LIKE 'give_flower'")
        # Conflict 6: once V028+ is logged, script --rollback MUST refuse and mandate full backup restore
        sp.run(base_cmd + ["--apply"], capture_output=True, text=True, check=True)
        q("USE doomsday_game1; CREATE TABLE IF NOT EXISTS aoz_migration_log(version VARCHAR(32) PRIMARY KEY); INSERT INTO aoz_migration_log VALUES('V028');")
        bad_post_rb = sp.run(base_cmd + ["--rollback"], capture_output=True, text=True)
        assert bad_post_rb.returncode != 0 and "restore full pre-B2 backup" in bad_post_rb.stderr
    print("PASS: test_remediate_tool_lifecycle_and_conflicts")


def test_prepare_runtime_env():
    with tempfile.TemporaryDirectory() as td:
        root = Path(td)
        # 1. ipdatacloud_cn_city.dat validation
        zero_dat = root / "ipdatacloud_cn_city.dat"
        zero_dat.write_bytes(b"\x00" * 2052)
        meta = pre.verify_ipdatacloud_dat(zero_dat)
        assert meta["all_zero_placeholder"] is True and meta["record_count"] == 0
        short_dat = root / "short.dat"
        short_dat.write_bytes(b"\x00" * 100)
        try:
            pre.verify_ipdatacloud_dat(short_dat)
            raise AssertionError("short dat should fail")
        except SystemExit:
            pass
        corrupt_dat = root / "corrupt.dat"
        corrupt_dat.write_bytes((5).to_bytes(4, "little") + b"\x00" * 2048)
        try:
            pre.verify_ipdatacloud_dat(corrupt_dat)
            raise AssertionError("corrupt dat with 5 records and 0 body should fail")
        except SystemExit:
            pass
        # Host ipdatacloud
        hosted = pre.host_ipdatacloud(zero_dat, root / "shared/geoip", [root / "conf/gs", root / "conf/chat"])
        assert len(hosted["deployed"]) == 2
        assert all(Path(p).read_bytes() == b"\x00" * 2052 for p in hosted["deployed"])

        # 2. Classpath filtering strips BOTH doomsday-framework-*.jar AND doomsday-gameserver-*.jar
        filtered = pre.filter_deps_cp_entries(
            "/root/.m2/repository/doomsday/doomsday-framework/0.0.1-SNAPSHOT/doomsday-framework-0.0.1-SNAPSHOT.jar:"
            "/root/.m2/repository/doomsday/doomsday-gameserver/0.0.1-SNAPSHOT/doomsday-gameserver-0.0.1-SNAPSHOT.jar:"
            "/root/.m2/repository/org/springframework/spring/2.5.6/spring-2.5.6.jar"
        )
        assert len(filtered) == 1 and "spring-2.5.6.jar" in filtered[0]
        cp_gm = pre.build_service_classpath("aoz-gmtool", "/opt/aoz-release/current", "/opt/aoz-release/env-conf/gmtool", filtered)
        parts = cp_gm.split(":")
        assert parts[0] == "/opt/aoz-release/env-conf/gmtool"
        assert parts[1] == "/opt/aoz-release/current/services/ops/gm-tool/target/classes"
        assert parts[2] == "/opt/aoz-release/current/framework/target/classes"
        assert parts[3] == "/opt/aoz-release/current/services/ops/gm-tool/lib/*"
        # aoz-chat MUST place chat-server/target/classes & game-server/target/classes & framework/target/classes ahead of deps.cp
        cp_chat = pre.build_service_classpath("aoz-chat", "/opt/aoz-release/current", "/opt/aoz-release/env-conf/chat", filtered)
        cparts = cp_chat.split(":")
        assert cparts[0] == "/opt/aoz-release/env-conf/chat"
        assert cparts[1] == "/opt/aoz-release/current/services/chat-server/target/classes"
        assert cparts[2] == "/opt/aoz-release/current/services/game-server/target/classes"
        assert cparts[3] == "/opt/aoz-release/current/framework/target/classes"

        # 2b. prepare_service_dirs composes env-conf/chat from game-server/conf base + chat {system.conf,log4j.properties} overlay
        mock_rel = root / "mock-rel"
        for mod_rel in ("services/sso-server", "services/payment-server", "services/game-server", "services/chat-server", "services/ops/gm-tool"):
            (mock_rel / mod_rel / "conf").mkdir(parents=True)
            (mock_rel / mod_rel / "web").mkdir(parents=True)
            (mock_rel / mod_rel / "conf/system.conf").write_text(f"mod={mod_rel}\n", encoding="utf-8")
        (mock_rel / "services/game-server/conf/params.xml").write_text("<params version='1.3.885'/>\n", encoding="utf-8")
        (mock_rel / "services/chat-server/conf/params.xml").write_text("<params version='OLD_STALE'/>\n", encoding="utf-8")
        (mock_rel / "services/chat-server/conf/log4j.properties").write_text("log=chat\n", encoding="utf-8")
        rt_mock = root / "rt-mock"
        rt_mock.mkdir()
        os.symlink(str(mock_rel), str(rt_mock / "current"))
        prep_res = pre.prepare_service_dirs(rt_mock, copy_web=True)
        assert "1.3.885" in (rt_mock / "env-conf/chat/params.xml").read_text(encoding="utf-8")
        assert "services/chat-server" in (rt_mock / "env-conf/chat/system.conf").read_text(encoding="utf-8")
        assert "log=chat" in (rt_mock / "env-conf/chat/log4j.properties").read_text(encoding="utf-8")
        assert (rt_mock / "data/chat/conf").is_symlink() and (rt_mock / "data/chat/logs").is_dir()
        assert prep_res["services"]["chat"]["chat_conf_composition"]["base"] == "services/game-server/conf"

        # 3. systemd unit rendering + backup/install/rollback
        unit_dir = root / "systemd"
        bk_dir = root / "backup"
        unit_dir.mkdir()
        (unit_dir / "aoz-gameserver.service").write_text("# orig gs unit\n", encoding="utf-8")
        orig_sha = pre.sha256_file(unit_dir / "aoz-gameserver.service")
        units = pre.render_systemd_units("/opt/aoz-release", "/mnt/d/projects/aoo/local-ab-repo-2022")
        assert set(units.keys()) == set(pre.AOZ_6_UNITS)
        for name, txt in units.items():
            assert "/opt/aoz-runtime" not in txt, f"legacy runtime ref in {name}"
        assert "Environment=AOZ_ENVIRONMENT=sandbox" in units["aoz-gameserver.service"]
        assert "Environment=AOZ_PAYMENT_MODE=standalone" in units["aoz-gameserver.service"]
        assert "-Daoz.sandbox.pay=true" in units["aoz-gameserver.service"]
        assert "-Djava.library.path=" in units["aoz-gameserver.service"]
        assert "Environment=AOZ_ENVIRONMENT=sandbox" in units["aoz-payment.service"]
        assert "Environment=AOZ_PAYMENT_MODE=standalone" in units["aoz-payment.service"]
        assert "doomsday-(framework|gameserver)-" in units["aoz-gameserver.service"]
        assert "/opt/aoz-release/current/services/chat-server/target/classes:/opt/aoz-release/current/services/game-server/target/classes:/opt/aoz-release/current/framework/target/classes" in units["aoz-chat.service"]
        assert "test -f conf/ipdatacloud_cn_city.dat && test -f conf/params.xml" in units["aoz-chat.service"]
        assert "doomsday-(framework|gameserver)-" in units["aoz-chat.service"]
        pre.backup_and_install_units(unit_dir, bk_dir, units)
        assert pre.sha256_file(unit_dir / "aoz-gameserver.service") != orig_sha
        pre.rollback_units(unit_dir, bk_dir)
        assert pre.sha256_file(unit_dir / "aoz-gameserver.service") == orig_sha

        # 4. MuMu 12 (10.0.2.2) alignment SQL & system.conf patcher
        sqls = pre.render_mumu_routing_sql()
        assert "http://10.0.2.2:8088/android/lz4/" in sqls["apply_sql"]
        assert "internal_ip='127.0.0.1'" in sqls["apply_sql"]
        assert "extranet_ip='10.0.2.2'" in sqls["apply_sql"]
        assert "intranet_ip='127.0.0.1'" in sqls["apply_sql"]
        patched = pre.update_system_conf_lines(
            "mysql_url=127.0.0.1:3306\nserver_url=192.0.2.10:9722\nsso_server_url=127.0.0.1:9621\n",
            {"server_url": "10.0.2.2:9722"},
        )
        assert "server_url=10.0.2.2:9722" in patched
        assert "mysql_url=127.0.0.1:3306" in patched
        assert "sso_server_url=127.0.0.1:9621" in patched
    print("PASS: test_prepare_runtime_env")


if __name__ == "__main__":
    test_prepare_runtime_env()
    test_game_uuid_fresh_and_negatives()
    test_game_uuid_stock_aoz15516_compat()
    test_remediate_tool_lifecycle_and_conflicts()
    print("ALL_PHASE13B_UNIT_TESTS_PASSED")
