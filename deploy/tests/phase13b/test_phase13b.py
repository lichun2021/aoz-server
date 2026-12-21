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
import threading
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
import remediate_pre_v028 as rem  # noqa: E402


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
        # Align synthetic legacy 9100029 XML for full R3 apply/verify/rollback coverage
        legacy_xml_bytes = b"<root><match><item id='legacy-9100029'/></match></root>"
        legacy_xml_sha = hashlib.sha256(legacy_xml_bytes).hexdigest()
        v028_xml = re.search(
            r"INSERT INTO seed_activity_data \(activity_id, xml_data, last_change_time, enable\)\s*VALUES \(9100029, _utf8mb4'(.*?)', @v028_now_ms, 1\);",
            (ROOT / "deploy/sql/V028__align_opening_event_hall_activities.sql").read_text(encoding="utf-8"),
            re.S,
        ).group(1).replace("''", "'").encode("utf-8")
        v028_xml_sha = hashlib.sha256(v028_xml).hexdigest()
        q(f"UPDATE doomsday_activity.activity_data SET xml_data=CONVERT(0x{legacy_xml_bytes.hex()} USING utf8mb4) WHERE activity_id=9100029;")
        # Default R3 legacy SHA must reject synthetic legacy XML
        bad_r3_default = sp.run(base_cmd + ["--dry-run"], capture_output=True, text=True)
        assert bad_r3_default.returncode != 0 and "unexpected 9100029 XML SHA-256" in bad_r3_default.stderr
        base_cmd = base_cmd + ["--r3-legacy-sha256", legacy_xml_sha]
        # Conflict 2b: mutating R1 row PK/count breaks fingerprint -> rejected
        q("UPDATE doomsday_game1.item_info SET count=7 WHERE id=55;")
        bad_r1_mut = sp.run(base_cmd + ["--dry-run"], capture_output=True, text=True)
        assert bad_r1_mut.returncode != 0 and "R1 snapshot evidence fingerprint mismatch" in bad_r1_mut.stderr
        q("UPDATE doomsday_game1.item_info SET count=6 WHERE id=55;")
        # Conflict 3: non-zero realm score rejected (and lock released after --apply conflict abort)
        q("UPDATE doomsday_cross_kingdom_war.super_cycle_war_realm SET power_score=10 WHERE server_id=1;")
        bad_score = sp.run(base_cmd + ["--apply"], capture_output=True, text=True)
        assert bad_score.returncode != 0 and "non-zero power_score" in bad_score.stderr
        assert q(f"SELECT IS_FREE_LOCK('{rem.MIGRATION_LOCK_NAME}')") == "1", "lock leaked after CONFLICT_ABORT"
        assert q("SELECT COUNT(*) FROM doomsday_game1.item_info WHERE user_id=70001") == "4"
        q("UPDATE doomsday_cross_kingdom_war.super_cycle_war_realm SET power_score=0 WHERE server_id=1;")
        # Conflict 4: non-zero super_cycle_war_user rejected
        q("INSERT INTO doomsday_cross_kingdom_war.super_cycle_war_user VALUES(1);")
        bad_user = sp.run(base_cmd + ["--dry-run"], capture_output=True, text=True)
        assert bad_user.returncode != 0 and "non-empty participation" in bad_user.stderr
        q("DELETE FROM doomsday_cross_kingdom_war.super_cycle_war_user;")
        # Conflict 4b (M1): cross-war reward mail tables (mail_cross_war_reward / mail_cross_kingdom_war_reward)
        # Tables absent -> dry-run passes; tables present and empty -> passes; either non-empty -> rejected
        q("""
            USE doomsday_game1;
            CREATE TABLE mail_cross_war_reward(id BIGINT PRIMARY KEY);
            CREATE TABLE mail_cross_kingdom_war_reward(id BIGINT PRIMARY KEY);
        """)
        q("INSERT INTO doomsday_game1.mail_cross_war_reward VALUES(1);")
        bad_mail1 = sp.run(base_cmd + ["--dry-run"], capture_output=True, text=True)
        assert bad_mail1.returncode != 0 and "mail_cross_war_reward" in bad_mail1.stderr
        q("DELETE FROM doomsday_game1.mail_cross_war_reward;")
        q("INSERT INTO doomsday_game1.mail_cross_kingdom_war_reward VALUES(1);")
        bad_mail2 = sp.run(base_cmd + ["--dry-run"], capture_output=True, text=True)
        assert bad_mail2.returncode != 0 and "mail_cross_kingdom_war_reward" in bad_mail2.stderr
        q("DELETE FROM doomsday_game1.mail_cross_kingdom_war_reward;")
        # Conflict 5: non-empty battle_chat_share rejected for R4
        q("INSERT INTO doomsday_cross_kingdom_war.battle_chat_share VALUES(1, 'x');")
        bad_r4 = sp.run(base_cmd + ["--dry-run"], capture_output=True, text=True)
        assert bad_r4.returncode != 0 and "battle_chat_share has 1 rows" in bad_r4.stderr
        q("DELETE FROM doomsday_cross_kingdom_war.battle_chat_share;")

        # M1: Persistent session + GET_LOCK same-connection ownership, contention, and release verification
        with rem.MySQLClient(env["DB_SOCKET"], env["DB_USER"], env["AOZ_INSTANCE_UUID"]) as holder:
            cid1 = holder.scalar("SELECT CONNECTION_ID()")
            cid2 = holder.scalar("SELECT CONNECTION_ID()")
            assert cid1 == cid2 == holder.connection_id, "MySQLClient must stay on one persistent connection"
            holder.acquire_lock(timeout=5)
            assert holder.scalar(f"SELECT IS_USED_LOCK('{rem.MIGRATION_LOCK_NAME}')") == holder.connection_id
            # Contention on --apply while lock is held -> must abort without mutating DB
            contend_apply = sp.run(base_cmd + ["--apply", "--lock-timeout", "1"], capture_output=True, text=True)
            assert contend_apply.returncode != 0 and "failed to acquire advisory lock" in contend_apply.stderr
            assert q("SELECT COUNT(*) FROM doomsday_game1.item_info WHERE user_id=70001") == "4"
            # Contention on --rollback while lock is held -> must abort without mutating DB
            contend_rb = sp.run(base_cmd + ["--rollback", "--lock-timeout", "1"], capture_output=True, text=True)
            assert contend_rb.returncode != 0 and "failed to acquire advisory lock" in contend_rb.stderr
            # Release after brief delay in background so waiting --apply acquires lock cleanly
            def _release_soon():
                time.sleep(0.5)
                holder.release_lock()
            t = threading.Thread(target=_release_soon, daemon=True)
            t.start()
            ap_waited = sp.run(base_cmd + ["--apply", "--lock-timeout", "5"], capture_output=True, text=True)
            t.join(timeout=5)
            assert ap_waited.returncode == 0, ap_waited.stderr
            ap1 = json.loads(ap_waited.stdout)
            assert all(r["action"] == "applied" for r in ap1["results"]), ap1
        assert q(f"SELECT IS_FREE_LOCK('{rem.MIGRATION_LOCK_NAME}')") == "1"

        # Verify R3 backup & alignment after real apply_r3
        r3_cur_hex = q("SELECT HEX(xml_data) FROM doomsday_activity.activity_data WHERE activity_id=9100029")
        assert hashlib.sha256(bytes.fromhex(r3_cur_hex)).hexdigest() == v028_xml_sha
        r3_bk_hex = q("SELECT HEX(xml_data) FROM doomsday_activity.aoz_p13b_activity_xml_backup WHERE activity_id=9100029")
        assert bytes.fromhex(r3_bk_hex) == legacy_xml_bytes
        assert q("SELECT xml_sha256 FROM doomsday_activity.aoz_p13b_activity_xml_backup WHERE activity_id=9100029") == legacy_xml_sha

        # Idempotent re-apply (all 4 skip, including R3) + verify
        ap2 = json.loads(sp.run(base_cmd + ["--apply"], capture_output=True, text=True, check=True).stdout)
        assert all(r["action"] == "skip" for r in ap2["results"]), ap2
        assert q("SELECT COUNT(*) FROM doomsday_activity.aoz_p13b_activity_xml_backup") == "1"
        vf = json.loads(sp.run(base_cmd + ["--verify"], capture_output=True, text=True, check=True).stdout)
        assert vf["ok"] is True and vf["R3_9100029_xml"]["backup_exists"] is True

        # Pre-V028 Rollback restores R1, R2, R3 (exact original legacy XML!), and R4
        rb = json.loads(sp.run(base_cmd + ["--rollback"], capture_output=True, text=True, check=True).stdout)
        assert all(r["action"] == "rolled_back" for r in rb["results"]), rb
        assert q("SELECT COUNT(*) FROM doomsday_game1.item_info WHERE user_id=70001") == "4"
        assert q("SELECT COUNT(*) FROM doomsday_cross_kingdom_war.super_cycle_war") == "1"
        assert q("SELECT COUNT(*) FROM doomsday_cross_kingdom_war.super_cycle_war_realm") == "2"
        r3_restored_hex = q("SELECT HEX(xml_data) FROM doomsday_activity.activity_data WHERE activity_id=9100029")
        assert bytes.fromhex(r3_restored_hex) == legacy_xml_bytes
        assert "varchar(512)" in q("SHOW COLUMNS FROM doomsday_cross_kingdom_war.battle_chat_share LIKE 'give_flower'")
        assert q(f"SELECT IS_FREE_LOCK('{rem.MIGRATION_LOCK_NAME}')") == "1"

        # Dry-run check on restored state (all 4 NEEDS_REMEDIATION)
        dr = sp.run(base_cmd + ["--dry-run"], capture_output=True, text=True, check=True)
        djson = json.loads(dr.stdout)
        assert djson["R1_item_info"]["status"] == "NEEDS_REMEDIATION"
        assert djson["R2_1087_war"]["status"] == "NEEDS_REMEDIATION"
        assert djson["R3_9100029_xml"]["status"] == "NEEDS_REMEDIATION"
        assert djson["R4_battle_chat_share_give_flower"]["status"] == "NEEDS_REMEDIATION"

        # M1: SQL error on locked persistent session must fail cleanly and release lock
        with rem.MySQLClient(env["DB_SOCKET"], env["DB_USER"], env["AOZ_INSTANCE_UUID"]) as c_err:
            c_err.acquire_lock(timeout=5)
            assert q(f"SELECT IS_FREE_LOCK('{rem.MIGRATION_LOCK_NAME}')") == "0"
            try:
                c_err.exec("SELECT * FROM doomsday_game1.nonexistent_table_for_lock_test")
                raise AssertionError("SQL error should raise SystemExit")
            except SystemExit as exc:
                assert "mysql error" in str(exc) or "connection lost" in str(exc)
        assert q(f"SELECT IS_FREE_LOCK('{rem.MIGRATION_LOCK_NAME}')") == "1"

        # M1: Direct apply_r1 / apply_r2 expected_fp forwarding check
        with rem.MySQLClient(env["DB_SOCKET"], env["DB_USER"], env["AOZ_INSTANCE_UUID"]) as c_fp:
            c_fp.acquire_lock(timeout=5)
            try:
                r1_info = rem.inspect_r1(c_fp, expected_fp=r1_test_fp)
                r2_info = rem.inspect_r2(c_fp, expected_fp=r2_test_fp)
                # Verify apply_r1 / apply_r2 forward expected_fp to post-check (synthetic fp passes cleanly)
                res_r1 = rem.apply_r1(c_fp, r1_info, expected_fp=r1_test_fp)
                res_r2 = rem.apply_r2(c_fp, r2_info, expected_fp=r2_test_fp)
                assert res_r1["action"] == "applied" and res_r2["action"] == "applied"
            finally:
                c_fp.release_lock()
        # Apply remaining R3 & R4 via CLI
        sp.run(base_cmd + ["--apply"], capture_output=True, text=True, check=True)

        # B1: Without aoz_migration_log, presence of 3-column V030 uq_item_stack(user_id,gid,level)
        # MUST reject --rollback BEFORE mutating R4/R3/R2/R1!
        q("DROP TABLE IF EXISTS doomsday_game1.aoz_migration_log;")
        q("ALTER TABLE doomsday_game1.item_info ADD UNIQUE KEY uq_item_stack(user_id, gid, level);")
        uq_stat_cnt = int(q(
            "SELECT COUNT(*) FROM information_schema.statistics "
            "WHERE table_schema='doomsday_game1' AND table_name='item_info' AND index_name='uq_item_stack'"
        ))
        assert uq_stat_cnt == 3, f"expected 3-col uq_item_stack, got {uq_stat_cnt}"
        bad_uq_rb = sp.run(base_cmd + ["--rollback"], capture_output=True, text=True)
        assert bad_uq_rb.returncode != 0 and "uq_item_stack" in bad_uq_rb.stderr and "restore full pre-B2 backup" in bad_uq_rb.stderr
        # Zero partial mutation check across R1/R2/R3/R4 + lock released
        assert q("SELECT COUNT(*) FROM doomsday_game1.item_info WHERE user_id=70001") == "2"
        assert q("SELECT COUNT(*) FROM doomsday_cross_kingdom_war.super_cycle_war") == "0"
        assert q("SELECT COUNT(*) FROM doomsday_cross_kingdom_war.super_cycle_war_realm") == "0"
        assert hashlib.sha256(bytes.fromhex(
            q("SELECT HEX(xml_data) FROM doomsday_activity.activity_data WHERE activity_id=9100029")
        )).hexdigest() == v028_xml_sha
        assert "text\tYES" in q("SHOW COLUMNS FROM doomsday_cross_kingdom_war.battle_chat_share LIKE 'give_flower'")
        assert q(f"SELECT IS_FREE_LOCK('{rem.MIGRATION_LOCK_NAME}')") == "1"

        # Conflict 6: once V028+ is logged (even without uq_item_stack), script --rollback MUST refuse with 0 mutations
        q("ALTER TABLE doomsday_game1.item_info DROP INDEX uq_item_stack;")
        q("USE doomsday_game1; CREATE TABLE IF NOT EXISTS aoz_migration_log(version VARCHAR(32) PRIMARY KEY); INSERT INTO aoz_migration_log VALUES('V028');")
        bad_post_rb = sp.run(base_cmd + ["--rollback"], capture_output=True, text=True)
        assert bad_post_rb.returncode != 0 and "restore full pre-B2 backup" in bad_post_rb.stderr
        assert "text\tYES" in q("SHOW COLUMNS FROM doomsday_cross_kingdom_war.battle_chat_share LIKE 'give_flower'")
        assert q(f"SELECT IS_FREE_LOCK('{rem.MIGRATION_LOCK_NAME}')") == "1"
    print("PASS: test_remediate_tool_lifecycle_and_conflicts (B1 3-col uq_item_stack + M1 persistent lock/R2 reward mails/R3 apply+rollback)")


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
        #    and enforces single compatible mina-core version (2.0.9)
        filtered = pre.filter_deps_cp_entries(
            "/root/.m2/repository/doomsday/doomsday-framework/0.0.1-SNAPSHOT/doomsday-framework-0.0.1-SNAPSHOT.jar:"
            "/root/.m2/repository/doomsday/doomsday-gameserver/0.0.1-SNAPSHOT/doomsday-gameserver-0.0.1-SNAPSHOT.jar:"
            "/root/.m2/repository/org/apache/mina/mina-core/2.0.9/mina-core-2.0.9.jar:"
            "/root/.m2/repository/org/springframework/spring/2.5.6/spring-2.5.6.jar"
        )
        assert len(filtered) == 2 and any("mina-core-2.0.9.jar" in e for e in filtered) and any("spring-2.5.6.jar" in e for e in filtered)
        for bad_mina_cp in (
            "/root/.m2/repository/org/apache/mina/mina-core/2.0.21/mina-core-2.0.21.jar:/tmp/spring.jar",
            "/root/.m2/repository/org/apache/mina/mina-core/2.0.9/mina-core-2.0.9.jar:/root/.m2/repository/org/apache/mina/mina-core/2.0.21/mina-core-2.0.21.jar",
        ):
            try:
                pre.filter_deps_cp_entries(bad_mina_cp)
                raise AssertionError(f"filter_deps_cp_entries must reject {bad_mina_cp}")
            except SystemExit as exc:
                assert "ENV_PREP_ERROR:" in str(exc) and "mina-core" in str(exc)

        # 2a. Release-level mina-core consistency gate rejects chat-server 2.0.21 vs game-server 2.0.9
        bad_mina_rel = root / "bad-mina-rel"
        for mod_rel in ("services/sso-server", "services/payment-server", "services/game-server", "services/chat-server", "services/ops/gm-tool"):
            (bad_mina_rel / mod_rel / "conf").mkdir(parents=True)
            (bad_mina_rel / mod_rel / "web").mkdir(parents=True)
            ver = "2.0.21" if mod_rel == "services/chat-server" else "2.0.9"
            (bad_mina_rel / mod_rel / "deps.cp").write_text(f"/m2/org/apache/mina/mina-core/{ver}/mina-core-{ver}.jar\n", encoding="utf-8")
        try:
            pre.prepare_service_dirs(root / "rt-bad-mina", release_current=bad_mina_rel, copy_web=True)
            raise AssertionError("prepare_service_dirs must reject incompatible chat-server mina-core 2.0.21")
        except SystemExit as exc:
            assert "ENV_PREP_ERROR:" in str(exc) and "mina-core" in str(exc)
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
        # M2: aoz-gameserver ExecStartPre MUST exit 1 on timeout
        assert "; done; exit 1'" in units["aoz-gameserver.service"]
        if os.name != "nt":
            m_pre = re.search(r"^ExecStartPre=/bin/bash -c '(.+)'$", units["aoz-gameserver.service"], re.M)
            assert m_pre is not None
            fake_bin = root / "fake_bin"
            fake_bin.mkdir()
            # Timeout case: ss returns empty -> must exit 1
            (fake_bin / "ss").write_text("#!/bin/sh\nexit 0\n", encoding="utf-8")
            (fake_bin / "ss").chmod(0o755)
            fast_pre = m_pre.group(1).replace("seq 1 30", "seq 1 1").replace("sleep 1", "sleep 0")
            p_to = sp.run(["/bin/bash", "-c", fast_pre], env=dict(os.environ, PATH=f"{fake_bin}:{os.environ['PATH']}"), capture_output=True, text=True)
            assert p_to.returncode == 1, f"ExecStartPre timeout must exit 1, got {p_to.returncode}"
            # Listening case: ss reports :9621 -> must exit 0
            (fake_bin / "ss").write_text("#!/bin/sh\necho 'LISTEN 0 128 127.0.0.1:9621 '\n", encoding="utf-8")
            p_ok = sp.run(["/bin/bash", "-c", fast_pre], env=dict(os.environ, PATH=f"{fake_bin}:{os.environ['PATH']}"), capture_output=True, text=True)
            assert p_ok.returncode == 0, f"ExecStartPre ready must exit 0, got {p_ok.returncode}"

        install_res = pre.backup_and_install_units(unit_dir, bk_dir, units)
        assert pre.sha256_file(unit_dir / "aoz-gameserver.service") != orig_sha
        assert len(install_res["created_units"]) == 5

        # B4: Second install-units reusing backup_dir with units_backup.json MUST be rejected without altering original backup
        bk_manifest_before = (bk_dir / "units_backup.json").read_bytes()
        bk_gs_before = (bk_dir / "aoz-gameserver.service").read_bytes()
        try:
            pre.backup_and_install_units(unit_dir, bk_dir, units)
            raise AssertionError("reusing backup_dir with units_backup.json should fail")
        except SystemExit as exc:
            assert "units_backup.json" in str(exc) or "overwrite existing unit backup" in str(exc)
        assert (bk_dir / "units_backup.json").read_bytes() == bk_manifest_before
        assert (bk_dir / "aoz-gameserver.service").read_bytes() == bk_gs_before
        # Also refuse non-empty cold backup directory (no units_backup.json)
        cold_bk = root / "cold-backup"
        cold_bk.mkdir()
        (cold_bk / "aoz-gameserver.service").write_text("# cold backup\n", encoding="utf-8")
        try:
            pre.backup_and_install_units(unit_dir, cold_bk, units)
            raise AssertionError("reusing non-empty cold backup_dir should fail")
        except SystemExit as exc:
            assert "non-empty backup-dir" in str(exc)

        # B4: Rollback restores original 1 unit AND removes all 5 newly created units
        rb_res = pre.rollback_units(unit_dir, bk_dir)
        assert pre.sha256_file(unit_dir / "aoz-gameserver.service") == orig_sha
        assert len(rb_res["removed_created"]) == 5
        assert sorted(p.name for p in unit_dir.glob("*.service")) == ["aoz-gameserver.service"]

        # B4: Original symlink unit preservation + mid-write failure auto-rollback
        ext_unit_target = root / "external_unit_target.service"
        ext_unit_target.write_text("# EXTERNAL SYMLINK UNIT TARGET\n", encoding="utf-8")
        ext_unit_bytes = ext_unit_target.read_bytes()
        unit_sym_dir = root / "systemd_sym"
        unit_sym_dir.mkdir()
        (unit_sym_dir / "aoz-cdn.service").write_text("# orig cdn regular unit\n", encoding="utf-8")
        orig_cdn_sha = pre.sha256_file(unit_sym_dir / "aoz-cdn.service")
        os.symlink(str(ext_unit_target), str(unit_sym_dir / "aoz-chat.service"))
        bk_sym_dir = root / "bk_sym"
        sym_res = pre.backup_and_install_units(unit_sym_dir, bk_sym_dir, units)
        assert ext_unit_target.read_bytes() == ext_unit_bytes, "symlink unit target file must never be overwritten"
        assert sym_res["backed_up_symlinks"]["aoz-chat.service"] == str(ext_unit_target)
        assert len(sym_res["created_units"]) == 4
        assert not (unit_sym_dir / "aoz-chat.service").is_symlink()
        rb_sym = pre.rollback_units(unit_sym_dir, bk_sym_dir)
        assert (unit_sym_dir / "aoz-chat.service").is_symlink()
        assert os.readlink(str(unit_sym_dir / "aoz-chat.service")) == str(ext_unit_target)
        assert pre.sha256_file(unit_sym_dir / "aoz-cdn.service") == orig_cdn_sha
        assert sorted(p.name for p in unit_sym_dir.glob("*.service")) == ["aoz-cdn.service", "aoz-chat.service"]
        assert ext_unit_target.read_bytes() == ext_unit_bytes
        assert len(rb_sym["removed_created"]) == 4

        # B4: Mid-write error auto-rollback (simulate OSError on 4th unit aoz-gmtool.service)
        bk_fail_dir = root / "bk_midfail"
        orig_atomic_write = pre._atomic_write_text
        write_calls = []

        def _failing_atomic_write(dst, content, allow_replace_symlink=False):
            write_calls.append(dst.name)
            if dst.name == "aoz-gmtool.service":
                raise OSError("simulated mid-write disk error")
            return orig_atomic_write(dst, content, allow_replace_symlink=allow_replace_symlink)

        pre._atomic_write_text = _failing_atomic_write
        try:
            try:
                pre.backup_and_install_units(unit_sym_dir, bk_fail_dir, units)
                raise AssertionError("mid-write failure should abort")
            except SystemExit as exc:
                assert "auto-rolled back" in str(exc)
        finally:
            pre._atomic_write_text = orig_atomic_write
        assert pre.sha256_file(unit_sym_dir / "aoz-cdn.service") == orig_cdn_sha
        assert (unit_sym_dir / "aoz-chat.service").is_symlink()
        assert os.readlink(str(unit_sym_dir / "aoz-chat.service")) == str(ext_unit_target)
        assert sorted(p.name for p in unit_sym_dir.iterdir()) == ["aoz-cdn.service", "aoz-chat.service"]
        assert ext_unit_target.read_bytes() == ext_unit_bytes

        # B2: 2-level ancestor symlink interception across all 4 filesystem functions + symlink file target rejection
        ext_victim = root / "external_victim_dir"
        ext_victim.mkdir()
        anc_link = root / "anc_link"
        os.symlink(str(ext_victim), str(anc_link))
        # 1) backup_and_install_units (unit_dir & backup_dir under 2-level symlink ancestor)
        for bad_u, bad_b in (
            (anc_link / "lvl1" / "systemd", root / "bk_b2_1"),
            (root / "u_b2_2", anc_link / "lvl1" / "bk"),
        ):
            try:
                pre.backup_and_install_units(bad_u, bad_b, units)
                raise AssertionError(f"2-level ancestor symlink should fail for {bad_u}, {bad_b}")
            except SystemExit as exc:
                assert "symlinked ancestor" in str(exc)
        assert list(ext_victim.iterdir()) == []
        # 2) rollback_units (unit_dir & backup_dir under 2-level symlink ancestor)
        for bad_u, bad_b in (
            (anc_link / "lvl1" / "systemd", bk_dir),
            (unit_dir, anc_link / "lvl1" / "bk"),
        ):
            try:
                pre.rollback_units(bad_u, bad_b)
                raise AssertionError(f"rollback_units 2-level ancestor symlink should fail for {bad_u}, {bad_b}")
            except SystemExit as exc:
                assert "symlinked ancestor" in str(exc)
        assert list(ext_victim.iterdir()) == []
        # 3) prepare_service_dirs under 2-level symlink ancestor
        try:
            pre.prepare_service_dirs(anc_link / "lvl1" / "rt", release_current=mock_rel)
            raise AssertionError("prepare_service_dirs 2-level ancestor symlink should fail")
        except SystemExit as exc:
            assert "symlinked ancestor" in str(exc)
        assert list(ext_victim.iterdir()) == []
        # 4) host_ipdatacloud under 2-level symlink ancestor (shared_geoip_dir & target_conf_dirs)
        clean_shared = root / "shared_b2_clean"
        try:
            pre.host_ipdatacloud(zero_dat, anc_link / "lvl1" / "shared", [root / "conf_b2_unused"])
            raise AssertionError("host_ipdatacloud shared 2-level ancestor symlink should fail")
        except SystemExit as exc:
            assert "symlinked ancestor" in str(exc)
        try:
            pre.host_ipdatacloud(zero_dat, clean_shared, [anc_link / "lvl1" / "conf"])
            raise AssertionError("host_ipdatacloud target 2-level ancestor symlink should fail")
        except SystemExit as exc:
            assert "symlinked ancestor" in str(exc)
        assert list(ext_victim.iterdir()) == []
        assert not clean_shared.exists(), "shared_geoip_dir must not be written when target precheck fails"
        # 5) host_ipdatacloud symlink target file rejection (external file bytes must remain 100% unchanged)
        victim_file = root / "victim_outside.dat"
        victim_file.write_bytes(b"ORIGINAL_SENSITIVE_BYTES_DO_NOT_TOUCH")
        sym_conf_dir = root / "conf_target_sym"
        sym_conf_dir.mkdir()
        os.symlink(str(victim_file), str(sym_conf_dir / "ipdatacloud_cn_city.dat"))
        try:
            pre.host_ipdatacloud(zero_dat, root / "shared_b2_file", [sym_conf_dir])
            raise AssertionError("host_ipdatacloud symlink target file should fail")
        except SystemExit as exc:
            assert "refusing symlink target ipdatacloud" in str(exc)
        assert victim_file.read_bytes() == b"ORIGINAL_SENSITIVE_BYTES_DO_NOT_TOUCH"
        assert not (root / "shared_b2_file").exists()
        # 5b) host_ipdatacloud symlink hosted file rejection
        sym_shared_dir = root / "shared_target_sym"
        sym_shared_dir.mkdir()
        os.symlink(str(victim_file), str(sym_shared_dir / "ipdatacloud_cn_city.dat"))
        try:
            pre.host_ipdatacloud(zero_dat, sym_shared_dir, [root / "conf_unused_b2"])
            raise AssertionError("host_ipdatacloud symlink hosted file should fail")
        except SystemExit as exc:
            assert "refusing symlink hosted ipdatacloud" in str(exc)
        assert victim_file.read_bytes() == b"ORIGINAL_SENSITIVE_BYTES_DO_NOT_TOUCH"

        # B4b: rollback_units pre-validates backup SHA-256 before modifying unit_dir
        tamper_bk = root / "bk_tamper"
        tamper_u = root / "u_tamper"
        tamper_u.mkdir()
        (tamper_u / "aoz-cdn.service").write_text("# orig cdn\n", encoding="utf-8")
        (tamper_u / "aoz-sso.service").write_text("# orig sso\n", encoding="utf-8")
        pre.backup_and_install_units(tamper_u, tamper_bk, units)
        cdn_installed_sha = pre.sha256_file(tamper_u / "aoz-cdn.service")
        (tamper_bk / "aoz-sso.service").write_text("# TAMPERED\n", encoding="utf-8")
        try:
            pre.rollback_units(tamper_u, tamper_bk)
            raise AssertionError("tampered backup unit should fail rollback")
        except SystemExit as exc:
            assert "backup SHA-256 mismatch" in str(exc)
        assert pre.sha256_file(tamper_u / "aoz-cdn.service") == cdn_installed_sha, "unit_dir must be untouched when backup precheck fails"

        # B3: prepare_service_dirs full pre-validation, unmanaged dir protection, relative runtime_root, re-run & mid-swap rollback
        b3_rel = root / "b3-rel-missing-chat"
        for mod_rel in ("services/sso-server", "services/payment-server", "services/game-server", "services/ops/gm-tool"):
            (b3_rel / mod_rel / "conf").mkdir(parents=True)
            (b3_rel / mod_rel / "web").mkdir(parents=True)
        # Intentionally omit 4th service services/chat-server/conf
        b3_rt = root / "b3-rt"
        (b3_rt / "env-conf" / "sso").mkdir(parents=True)
        precious = b3_rt / "env-conf" / "sso" / "precious.conf"
        precious.write_text("PRECIOUS_KEEP_100PCT\n", encoding="utf-8")
        os.symlink(str(b3_rel), str(b3_rt / "current"))
        try:
            pre.prepare_service_dirs(b3_rt)
            raise AssertionError("missing 4th service chat-server/conf should fail")
        except SystemExit as exc:
            assert "missing conf dir for chat" in str(exc)
        assert precious.is_file() and precious.read_text(encoding="utf-8") == "PRECIOUS_KEEP_100PCT\n"

        # Even when all 5 services exist, unmanaged non-empty env-conf/sso or real dir data/sso/{conf,web} MUST NOT be rmtree'd
        (b3_rel / "services/chat-server/conf").mkdir(parents=True)
        (b3_rel / "services/chat-server/web").mkdir(parents=True)
        try:
            pre.prepare_service_dirs(b3_rt)
            raise AssertionError("unmanaged non-empty env-conf/sso should fail")
        except SystemExit as exc:
            assert "unmanaged non-empty directory env-conf/sso" in str(exc)
        assert precious.is_file() and precious.read_text(encoding="utf-8") == "PRECIOUS_KEEP_100PCT\n"

        b3_unmanaged_data = root / "b3-unmanaged-data"
        (b3_unmanaged_data / "data/sso/conf").mkdir(parents=True)
        (b3_unmanaged_data / "data/sso/conf/keep.txt").write_text("KEEP_CONF\n", encoding="utf-8")
        os.symlink(str(mock_rel), str(b3_unmanaged_data / "current"))
        try:
            pre.prepare_service_dirs(b3_unmanaged_data)
            raise AssertionError("real dir data/sso/conf should fail")
        except SystemExit as exc:
            assert "non-symlink data/sso/conf" in str(exc)
        assert (b3_unmanaged_data / "data/sso/conf/keep.txt").read_text(encoding="utf-8") == "KEEP_CONF\n"

        b3_unmanaged_web = root / "b3-unmanaged-web"
        (b3_unmanaged_web / "data/sso/web").mkdir(parents=True)
        (b3_unmanaged_web / "data/sso/web/keep_web.txt").write_text("KEEP_WEB\n", encoding="utf-8")
        os.symlink(str(mock_rel), str(b3_unmanaged_web / "current"))
        for cw in (False, True):
            try:
                pre.prepare_service_dirs(b3_unmanaged_web, copy_web=cw)
                raise AssertionError(f"unmanaged real dir data/sso/web should fail (copy_web={cw})")
            except SystemExit as exc:
                assert "data/sso/web" in str(exc)
            assert (b3_unmanaged_web / "data/sso/web/keep_web.txt").read_text(encoding="utf-8") == "KEEP_WEB\n"

        # Relative runtime_root -> ALL conf & web symlinks must be valid absolute paths + lossless re-run + unrelated dir untouched
        rel_rt = root / "rel-rt-test"
        (rel_rt / "env-conf/unrelated_dir").mkdir(parents=True)
        (rel_rt / "env-conf/unrelated_dir/stay.txt").write_text("UNRELATED_OK\n", encoding="utf-8")
        os.symlink(str(mock_rel), str(rel_rt / "current"))
        old_cwd = os.getcwd()
        try:
            os.chdir(str(root))
            pre.prepare_service_dirs(Path("rel-rt-test"), copy_web=False)
        finally:
            os.chdir(old_cwd)
        assert (rel_rt / "env-conf/unrelated_dir/stay.txt").read_text(encoding="utf-8") == "UNRELATED_OK\n"
        for svc_k in ("sso", "payment", "gameserver", "chat", "gmtool"):
            for ln in ("conf", "web"):
                lp = rel_rt / "data" / svc_k / ln
                assert lp.is_symlink(), f"{lp} should be symlink"
                target_str = os.readlink(str(lp))
                assert Path(target_str).is_absolute(), f"{lp} symlink target must be absolute, got {target_str}"
                assert lp.is_dir(), f"{lp} symlink target must exist and be a dir: {target_str}"
        # Re-run idempotency (symlink mode) preserves persistent logs & unrelated dirs
        keep_log = rel_rt / "data/gameserver/logs/persist.log"
        keep_log.write_text("KEEP_LOG\n", encoding="utf-8")
        pre.prepare_service_dirs(rel_rt, copy_web=False)
        assert keep_log.read_text(encoding="utf-8") == "KEEP_LOG\n"
        assert (rel_rt / "env-conf/unrelated_dir/stay.txt").read_text(encoding="utf-8") == "UNRELATED_OK\n"
        # Mid-swap failure rollback on prepare_service_dirs
        (rel_rt / "env-conf/sso/system.conf").write_text("BEFORE_MIDFAIL=1\n", encoding="utf-8")
        orig_rename = os.rename
        rename_hits = {"n": 0}

        def _failing_rename(src, dst):
            if rename_hits["n"] == 0 and str(dst).endswith(os.sep + "gameserver") and "env-conf" in str(dst):
                rename_hits["n"] += 1
                raise OSError("simulated mid-swap rename error")
            return orig_rename(src, dst)

        os.rename = _failing_rename
        try:
            try:
                pre.prepare_service_dirs(rel_rt, copy_web=False)
                raise AssertionError("mid-swap failure should propagate")
            except OSError as exc:
                assert "simulated mid-swap rename error" in str(exc)
        finally:
            os.rename = orig_rename
        assert rename_hits["n"] == 1
        assert (rel_rt / "env-conf/sso/system.conf").read_text(encoding="utf-8") == "BEFORE_MIDFAIL=1\n"
        assert not list((rel_rt / "env-conf").glob(".staging-*"))
        assert not list((rel_rt / "env-conf").glob(".prev-*"))
        # Re-run idempotency with copy_web=True preserves persistent logs & unrelated dirs
        pre.prepare_service_dirs(rel_rt, copy_web=True)
        pre.prepare_service_dirs(rel_rt, copy_web=True)
        assert keep_log.read_text(encoding="utf-8") == "KEEP_LOG\n"
        assert (rel_rt / "env-conf/unrelated_dir/stay.txt").read_text(encoding="utf-8") == "UNRELATED_OK\n"
        assert (rel_rt / "data/sso/web").is_dir() and not (rel_rt / "data/sso/web").is_symlink()

        # B3 Round 3: Step-2 rename failure rollback (AFTER step-1 backup/unlink succeeds, BEFORE live_target lands)
        # Case 1: env-conf/gameserver step-2 rename failure (Path(dst) == live_target)
        b3_s2_conf_rt = root / "b3-step2-env-conf"
        b3_s2_conf_rt.mkdir(parents=True)
        os.symlink(str(mock_rel), str(b3_s2_conf_rt / "current"))
        pre.prepare_service_dirs(b3_s2_conf_rt, copy_web=False)
        sso_conf_orig = b"SSO_CONF_STEP2_ORIG_v1\n"
        gs_conf_orig = b"GS_CONF_STEP2_ORIG_v1\n"
        gs_extra_orig = b"GS_EXTRA_BYTES_0123456789\x00\xff\n"
        (b3_s2_conf_rt / "env-conf/sso/system.conf").write_bytes(sso_conf_orig)
        (b3_s2_conf_rt / "env-conf/gameserver/system.conf").write_bytes(gs_conf_orig)
        (b3_s2_conf_rt / "env-conf/gameserver/orig_payload.bin").write_bytes(gs_extra_orig)
        gs_conf_live = b3_s2_conf_rt.resolve() / "env-conf" / "gameserver"
        s2_conf_hits = {"n": 0, "step1_moved": False}

        def _fail_step2_env_conf(src, dst):
            if (
                s2_conf_hits["n"] == 0
                and Path(dst) == gs_conf_live
                and Path(src).parent.name.startswith(".staging-env-conf-")
            ):
                assert not gs_conf_live.exists() and not gs_conf_live.is_symlink()
                s2_conf_hits["step1_moved"] = True
                s2_conf_hits["n"] += 1
                raise OSError("simulated step-2 rename error on env-conf/gameserver")
            return orig_rename(src, dst)

        os.rename = _fail_step2_env_conf
        try:
            try:
                pre.prepare_service_dirs(b3_s2_conf_rt, copy_web=False)
                raise AssertionError("step-2 env-conf/gameserver rename failure should propagate")
            except OSError as exc:
                assert "simulated step-2 rename error on env-conf/gameserver" in str(exc)
        finally:
            os.rename = orig_rename
        assert s2_conf_hits["n"] == 1 and s2_conf_hits["step1_moved"] is True
        assert gs_conf_live.is_dir() and not gs_conf_live.is_symlink()
        assert (gs_conf_live / "system.conf").read_bytes() == gs_conf_orig
        assert (gs_conf_live / "orig_payload.bin").read_bytes() == gs_extra_orig
        assert (b3_s2_conf_rt / "env-conf/sso/system.conf").read_bytes() == sso_conf_orig
        assert not list((b3_s2_conf_rt / "env-conf").glob(".staging-*"))
        assert not list((b3_s2_conf_rt / "env-conf").glob(".prev-*"))
        # Subsequent clean retry must succeed
        pre.prepare_service_dirs(b3_s2_conf_rt, copy_web=False)
        assert (gs_conf_live / "system.conf").read_text(encoding="utf-8") == "mod=services/game-server\n"
        assert not (gs_conf_live / "orig_payload.bin").exists()

        # Case 2: copy_web=True data/gameserver/web directory step-2 rename failure (Path(dst) == live_target)
        b3_s2_web_rt = root / "b3-step2-web-dir"
        b3_s2_web_rt.mkdir(parents=True)
        os.symlink(str(mock_rel), str(b3_s2_web_rt / "current"))
        pre.prepare_service_dirs(b3_s2_web_rt, copy_web=True)
        sso_web_orig = b"SSO_WEB_DIR_ORIG_v1\n"
        gs_web_orig = b"GS_WEB_DIR_ORIG_v1\x00\xfe\n"
        gs_conf_w_orig = b"GS_CONF_BEFORE_WEB_DIR_FAIL=1\n"
        (b3_s2_web_rt / "data/sso/web/orig_sso_web.bin").write_bytes(sso_web_orig)
        (b3_s2_web_rt / "data/gameserver/web/orig_gs_web.bin").write_bytes(gs_web_orig)
        (b3_s2_web_rt / "env-conf/gameserver/system.conf").write_bytes(gs_conf_w_orig)
        gs_web_live = b3_s2_web_rt.resolve() / "data" / "gameserver" / "web"
        gs_web_marker_orig = (gs_web_live / pre.MANAGED_WEB_MARKER).read_bytes()
        s2_web_hits = {"n": 0, "step1_moved": False}

        def _fail_step2_web_dir(src, dst):
            if (
                s2_web_hits["n"] == 0
                and Path(dst) == gs_web_live
                and Path(src).parent.name.startswith(".staging-web-")
            ):
                assert not gs_web_live.exists() and not gs_web_live.is_symlink()
                s2_web_hits["step1_moved"] = True
                s2_web_hits["n"] += 1
                raise OSError("simulated step-2 rename error on data/gameserver/web dir")
            return orig_rename(src, dst)

        os.rename = _fail_step2_web_dir
        try:
            try:
                pre.prepare_service_dirs(b3_s2_web_rt, copy_web=True)
                raise AssertionError("step-2 data/gameserver/web dir rename failure should propagate")
            except OSError as exc:
                assert "simulated step-2 rename error on data/gameserver/web dir" in str(exc)
        finally:
            os.rename = orig_rename
        assert s2_web_hits["n"] == 1 and s2_web_hits["step1_moved"] is True
        assert gs_web_live.is_dir() and not gs_web_live.is_symlink()
        assert (gs_web_live / "orig_gs_web.bin").read_bytes() == gs_web_orig
        assert (gs_web_live / pre.MANAGED_WEB_MARKER).read_bytes() == gs_web_marker_orig
        assert (b3_s2_web_rt / "data/sso/web/orig_sso_web.bin").read_bytes() == sso_web_orig
        assert (b3_s2_web_rt / "env-conf/gameserver/system.conf").read_bytes() == gs_conf_w_orig
        assert not list((b3_s2_web_rt / "env-conf").glob(".staging-*"))
        assert not list((b3_s2_web_rt / "env-conf").glob(".prev-*"))
        assert not list((b3_s2_web_rt / "data").glob(".staging-web-*"))
        assert not list((b3_s2_web_rt / "data").glob(".prev-web-*"))
        # Subsequent clean retry must succeed
        pre.prepare_service_dirs(b3_s2_web_rt, copy_web=True)
        assert gs_web_live.is_dir() and not gs_web_live.is_symlink()
        assert (gs_web_live / pre.MANAGED_WEB_MARKER).is_file()
        assert not (gs_web_live / "orig_gs_web.bin").exists()

        # Case 3: web symlink -> copy_web=True directory: unlink succeeds, then step-2 rename fails
        b3_s2_sym_rt = root / "b3-step2-web-symlink"
        b3_s2_sym_rt.mkdir(parents=True)
        os.symlink(str(mock_rel), str(b3_s2_sym_rt / "current"))
        pre.prepare_service_dirs(b3_s2_sym_rt, copy_web=False)
        controlled_web_target = (root / "b3-controlled-web-target").resolve()
        controlled_web_target.mkdir(parents=True)
        target_sentinel_orig = b"<web>CONTROLLED_SYMLINK_TARGET_ORIG</web>\n"
        (controlled_web_target / "sentinel.xml").write_bytes(target_sentinel_orig)
        gs_sym_live = b3_s2_sym_rt.resolve() / "data" / "gameserver" / "web"
        gs_sym_live.unlink()
        expected_link_text = str(controlled_web_target)
        os.symlink(expected_link_text, str(gs_sym_live))
        sso_sym_before = os.readlink(str(b3_s2_sym_rt.resolve() / "data" / "sso" / "web"))
        gs_conf_sym_orig = b"GS_CONF_BEFORE_WEB_SYM_FAIL=1\n"
        (b3_s2_sym_rt / "env-conf/gameserver/system.conf").write_bytes(gs_conf_sym_orig)
        s2_sym_hits = {"n": 0, "step1_unlinked": False}

        def _fail_step2_web_symlink(src, dst):
            if (
                s2_sym_hits["n"] == 0
                and Path(dst) == gs_sym_live
                and Path(src).parent.name.startswith(".staging-web-")
            ):
                assert not gs_sym_live.exists() and not gs_sym_live.is_symlink()
                s2_sym_hits["step1_unlinked"] = True
                s2_sym_hits["n"] += 1
                raise OSError("simulated step-2 rename error after web symlink unlink")
            return orig_rename(src, dst)

        os.rename = _fail_step2_web_symlink
        try:
            try:
                pre.prepare_service_dirs(b3_s2_sym_rt, copy_web=True)
                raise AssertionError("step-2 web symlink->dir rename failure should propagate")
            except OSError as exc:
                assert "simulated step-2 rename error after web symlink unlink" in str(exc)
        finally:
            os.rename = orig_rename
        assert s2_sym_hits["n"] == 1 and s2_sym_hits["step1_unlinked"] is True
        assert gs_sym_live.is_symlink()
        assert os.readlink(str(gs_sym_live)) == expected_link_text
        assert gs_sym_live.resolve() == controlled_web_target
        assert (controlled_web_target / "sentinel.xml").read_bytes() == target_sentinel_orig
        assert (gs_sym_live / "sentinel.xml").read_bytes() == target_sentinel_orig
        assert (b3_s2_sym_rt.resolve() / "data" / "sso" / "web").is_symlink()
        assert os.readlink(str(b3_s2_sym_rt.resolve() / "data" / "sso" / "web")) == sso_sym_before
        assert (b3_s2_sym_rt / "env-conf/gameserver/system.conf").read_bytes() == gs_conf_sym_orig
        assert not list((b3_s2_sym_rt / "env-conf").glob(".staging-*"))
        assert not list((b3_s2_sym_rt / "env-conf").glob(".prev-*"))
        assert not list((b3_s2_sym_rt / "data").glob(".staging-web-*"))
        assert not list((b3_s2_sym_rt / "data").glob(".prev-web-*"))
        # Subsequent clean retry must succeed while keeping controlled symlink target untouched
        pre.prepare_service_dirs(b3_s2_sym_rt, copy_web=True)
        assert gs_sym_live.is_dir() and not gs_sym_live.is_symlink()
        assert (gs_sym_live / pre.MANAGED_WEB_MARKER).is_file()
        assert (controlled_web_target / "sentinel.xml").read_bytes() == target_sentinel_orig

        # 4. MuMu 12 (10.0.2.2) alignment SQL & system.conf patcher + M2 SQL injection whitelist rejection
        assert pre.DEFAULT_MUMU_CDN_URL == "http://10.0.2.2:8088/"
        sqls = pre.render_mumu_routing_sql()
        assert "bundle_url='http://10.0.2.2:8088/'" in sqls["apply_sql"]
        assert "http://10.0.2.2:8088/android/lz4/" not in sqls["apply_sql"]
        # Client BaseDefine.cs appends 'android/lz4/manifest_md5' -> verify strictly single layer
        client_manifest_url = pre.DEFAULT_MUMU_CDN_URL.rstrip("/") + "/android/lz4/manifest_md5"
        assert client_manifest_url == "http://10.0.2.2:8088/android/lz4/manifest_md5"
        assert client_manifest_url.count("android/lz4/") == 1
        assert "ip='10.0.2.2', tcp_port=9722, http_port=9721, internal_ip='127.0.0.1'" in sqls["apply_sql"]
        assert "extranet_ip='10.0.2.2', extranet_tcp_port=9802, extranet_http_port=9801," in sqls["apply_sql"]
        assert "intranet_ip='127.0.0.1', intranet_port=9802" in sqls["apply_sql"]
        # Valid https URL & valid IPv4/unscoped IPv6 target addresses accepted (offline parameter validation only)
        https_sqls = pre.render_mumu_routing_sql(cdn_url="https://cdn.example.com:8443/android/lz4/", ext_ip="10.0.2.2", loopback_ip="127.0.0.1")
        assert "https://cdn.example.com:8443/android/lz4/" in https_sqls["apply_sql"]
        ipv4_sqls = pre.render_mumu_routing_sql(ext_ip="192.0.2.10", loopback_ip="127.0.0.1")
        assert "ip='192.0.2.10'" in ipv4_sqls["apply_sql"] and "internal_ip='127.0.0.1'" in ipv4_sqls["apply_sql"]
        ipv6_sqls = pre.render_mumu_routing_sql(ext_ip="2001:db8::1", loopback_ip="::1")
        assert "ip='2001:db8::1'" in ipv6_sqls["apply_sql"] and "internal_ip='::1'" in ipv6_sqls["apply_sql"]
        # M2: Injection & malformed parameter rejections (including RFC 4007 IPv6 %scope_id bypasses)
        bad_sql_kwargs = [
            {"cdn_url": "http://10.0.2.2:8088/a'; DROP TABLE bundle_config; --"},
            {"cdn_url": 'http://10.0.2.2:8088/a"b/'},
            {"cdn_url": "http://10.0.2.2:8088/a;b/"},
            {"cdn_url": "http://10.0.2.2:8088/a b/"},
            {"cdn_url": "http://10.0.2.2:8088/a\nb/"},
            {"cdn_url": "http://10.0.2.2:8088/a--b/"},
            {"cdn_url": "ftp://10.0.2.2:8088/android/lz4/"},
            {"cdn_url": "http://10.0.2.2:8088/android/lz4/?q=1"},
            {"cdn_url": "http://10.0.2.2:99999/android/lz4/"},
            {"ext_ip": "10.0.2.2' OR '1'='1"},
            {"ext_ip": "10.0.2.2; DROP TABLE host_info;"},
            {"ext_ip": "not-an-ip.example.com"},
            {"ext_ip": " 10.0.2.2"},
            {"ext_ip": "fe80::1%eth0'; DROP TABLE host_info;--"},
            {"ext_ip": "fe80::1%eth0"},
            {"ext_ip": "fe80::1%1"},
            {"ext_ip": "::1%lo"},
            {"loopback_ip": "127.0.0.1';--"},
            {"loopback_ip": "999.0.0.1"},
            {"loopback_ip": "fe80::1%eth0'; DROP TABLE host_info;--"},
            {"loopback_ip": "fe80::1%eth0"},
            {"loopback_ip": "fe80::1%1"},
            {"loopback_ip": "::1%0"},
            {"gs_tcp_port": 0},
            {"gs_http_port": 70000},
            {"chat_tcp_port": True},
        ]
        for kw in bad_sql_kwargs:
            try:
                pre.render_mumu_routing_sql(**kw)
                raise AssertionError(f"render_mumu_routing_sql should reject {kw}")
            except SystemExit as exc:
                assert "ENV_PREP_ERROR:" in str(exc), f"expected ENV_PREP_ERROR for {kw}, got {exc}"
        patched = pre.update_system_conf_lines(
            "mysql_url=127.0.0.1:3306\nserver_url=192.0.2.10:9722\nsso_server_url=127.0.0.1:9621\n",
            {"server_url": "10.0.2.2:9722"},
        )
        assert "server_url=10.0.2.2:9722" in patched
        assert "mysql_url=127.0.0.1:3306" in patched
        assert "sso_server_url=127.0.0.1:9621" in patched
    print("PASS: test_prepare_runtime_env (B2/B3/B4/M2 all positive & adversarial negative cases)")


if __name__ == "__main__":
    test_prepare_runtime_env()
    test_game_uuid_fresh_and_negatives()
    test_game_uuid_stock_aoz15516_compat()
    test_remediate_tool_lifecycle_and_conflicts()
    print("ALL_PHASE13B_UNIT_TESTS_PASSED")
