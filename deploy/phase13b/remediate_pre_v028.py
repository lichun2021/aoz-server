#!/usr/bin/env python3
"""Controlled, idempotent, pre-checked, backup-preserving Phase 13-B pre-V028 remediation tool.

Handles the 3 deterministic pre-V028 data blockers identified in Phase 13-B1 forensics:
  R1) item_info: 2 duplicate dev-test groups (gid 67240092 & 67240110, level=0) -> backs up all 4 rows
      into doomsday_game1.aoz_p13b_item_info_dup_backup and deletes ONLY the 2 excess duplicate rows
      (preserving canonical rows matching Batch2 entitlement sums; never blind-deletes or blindly sums).
  R2) 1087 unbound 0-participation war (war_id=9100029, 2 realms with all-zero scores & rewards,
      0 users, 0 alliances, 0 batch_operation rows) -> backs up war/realm/match rows into
      doomsday_cross_kingdom_war.aoz_p13b_1087_*_backup and removes ONLY the 0-participation war/realms
      (strictly refuses if any player score, reward flag, user, alliance, or backlog row is non-zero;
      NEVER fabricates settlement flags).
  R3) activity_data(9100029) legacy fixed-match XML -> backs up full original XML into
      doomsday_activity.aoz_p13b_activity_xml_backup and aligns xml_data to the exact signed-off V028 XML
      (verifies exact SHA-256 before/after; refuses unexpected XML variants).
  R4) doomsday_cross_kingdom_war.battle_chat_share.give_flower: real live DB has legacy
      varchar(512) NOT NULL DEFAULT '' (0 rows) vs signed-off V010 TEXT NULL; verifies 0 rows and exact
      column spec before lossless widening to TEXT NULL (100% reversible via --rollback).

Safety invariants:
  - Never defaults to live MySQL socket/host; requires explicit --socket (or Windows named pipe),
    --user, and --expected-uuid verified against SELECT @@server_uuid.
  - Conflict-abort: any unexpected row count, value mismatch, non-zero player score, or XML hash
    mismatch aborts immediately before mutating anything.
  - Fully idempotent on re-run and 100% restorable via --rollback from the backup tables.
"""
import argparse
import hashlib
import json
import os
import re
import subprocess
import sys
import uuid
from pathlib import Path

HERE = Path(__file__).resolve().parent
SQL_DIR = HERE.parent / "sql"
V028_PATH = SQL_DIR / "V028__align_opening_event_hall_activities.sql"

GAME = "doomsday_game1"
ACT = "doomsday_activity"
CROSS = "doomsday_cross_kingdom_war"
MIGRATION_LOCK_NAME = "aoz.doomsday_game1.migrations"
DEFAULT_LOCK_TIMEOUT = 30
R2_REWARD_MAIL_TABLES = ("mail_cross_war_reward", "mail_cross_kingdom_war_reward")

# Cryptographic SHA-256 fingerprints of the audited pristine snapshot rows (contains NO raw live PII/UIDs).
# Any mutation to row PK, user_id, gid, level, count, expire_time, or war/realm fields triggers CONFLICT_ABORT.
R1_SNAPSHOT_FINGERPRINT_SHA256 = "c8f215a7ed2540a16e24e11bb9334677c695474b32fc885b29f0df6ce84d05ef"
R2_SNAPSHOT_FINGERPRINT_SHA256 = "5330fee91d08e32a7b229814acc0408123778401208699e82a6b021e2209b936"
LEGACY_9100029_XML_SHA256 = "440d579e9e30e5e85aaa927d9346c4d0cb7381efef7ff8890e89e85fb5dfde9a"
EXPECTED_V028_9100029_XML_SHA256 = "359d02b21b15ead269e6c6137d7b6a5ad7c342a3ff57d63c6b952b14b4c7132e"


def require(cond: bool, msg: str) -> None:
    if not cond:
        raise SystemExit(f"CONFLICT_ABORT: {msg}")


def load_v028_9100029_xml() -> bytes:
    require(V028_PATH.is_file(), f"missing V028 SQL: {V028_PATH}")
    sql = V028_PATH.read_text(encoding="utf-8")
    m = re.search(
        r"INSERT INTO seed_activity_data \(activity_id, xml_data, last_change_time, enable\)\s*"
        r"VALUES \(9100029, _utf8mb4'(.*?)', @v028_now_ms, 1\);",
        sql,
        re.S,
    )
    require(m is not None, "failed to extract 9100029 XML from V028 SQL")
    xml_bytes = m.group(1).replace("''", "'").encode("utf-8")
    actual_sha = hashlib.sha256(xml_bytes).hexdigest()
    require(
        actual_sha == EXPECTED_V028_9100029_XML_SHA256,
        f"V028 9100029 XML SHA-256 mismatch: got {actual_sha}, expected {EXPECTED_V028_9100029_XML_SHA256}",
    )
    return xml_bytes


class MySQLClient:
    """Single persistent local MySQL CLI session supporting advisory locking across inspect->apply/rollback."""

    def __init__(self, socket: str, user: str, expected_uuid: str, defaults_file: str = None):
        self.socket = socket
        self.user = user
        self.expected_uuid = expected_uuid
        self.defaults_file = defaults_file
        self.windows = os.name == "nt"
        self._current_db = GAME
        self._lock_held = False
        self.client = None
        if not self.windows:
            require(Path(socket).is_socket(), f"socket does not exist or is not a Unix socket: {socket}")
        else:
            require(bool(re.fullmatch(r"[A-Za-z0-9_.-]+", socket)), f"invalid Windows pipe name: {socket}")
        env = dict(os.environ, MYSQL_TEST_LOGIN_FILE=os.devnull)
        self.client = subprocess.Popen(
            self._base_cmd(db=GAME),
            stdin=subprocess.PIPE,
            stdout=subprocess.PIPE,
            stderr=subprocess.STDOUT,
            encoding="utf-8",
            env=env,
        )
        try:
            actual_uuid = self.scalar("SELECT @@server_uuid")
            require(
                actual_uuid == expected_uuid,
                f"target server_uuid mismatch (refusing wrong instance): expected={expected_uuid[:8]}.., got={actual_uuid[:8]}..",
            )
            self.connection_id = self.scalar("SELECT CONNECTION_ID()")
        except BaseException:
            self.close()
            raise

    def __enter__(self):
        return self

    def __exit__(self, exc_type, exc, tb):
        self.close()
        return False

    def _base_cmd(self, db: str = GAME):
        cmd = ["mysql"]
        if self.defaults_file:
            cmd.append(f"--defaults-file={self.defaults_file}")
        else:
            cmd.append("--no-defaults")
        if self.windows:
            cmd.extend(["--protocol=PIPE", "--host=.", f"--socket={self.socket}"])
        else:
            cmd.extend(["--protocol=SOCKET", f"--socket={self.socket}"])
        cmd.extend([
            f"--user={self.user}",
            "--skip-reconnect",
            "--unbuffered",
            "--batch",
            "--default-character-set=utf8mb4",
        ])
        if db:
            cmd.append(db)
        return cmd

    def _run_lines(self, sql: str, db: str = GAME) -> list:
        require(self.client is not None and self.client.poll() is None, "mysql persistent session is closed")
        prefix = ""
        if db and db != self._current_db:
            require(bool(re.fullmatch(r"[A-Za-z0-9_]+", db)), f"invalid database identifier: {db}")
            prefix = f"USE `{db}`;\n"
        token = f"__AOZ_SENTINEL_{uuid.uuid4().hex}__"
        payload = prefix + sql.rstrip("; \r\n") + f";\nSELECT '{token}' AS __aoz_end__;\n"
        try:
            self.client.stdin.write(payload)
            self.client.stdin.flush()
        except (OSError, ValueError) as exc:
            raise SystemExit(f"mysql session write failed: {exc}")
        lines = []
        for raw_line in self.client.stdout:
            line = raw_line.rstrip("\r\n")
            if line == token:
                if lines and lines[-1] == "__aoz_end__":
                    lines.pop()
                if db:
                    self._current_db = db
                return lines
            if line.startswith("mysql: [Warning]"):
                continue
            if line.startswith("ERROR "):
                raise SystemExit(f"mysql error: {line[:400]}")
            lines.append(line)
        rc = self.client.wait()
        detail = "; ".join(lines[-3:])[:400] if lines else "connection closed"
        raise SystemExit(f"mysql connection lost rc={rc}: {detail}")

    def exec(self, sql: str, db: str = GAME, headers: bool = False) -> str:
        lines = self._run_lines(sql, db=db)
        if not headers and lines:
            lines = lines[1:]
        return ("\n".join(lines) + "\n") if lines else ""

    def scalar(self, sql: str, db: str = GAME) -> str:
        lines = self._run_lines(sql, db=db)
        return lines[1] if len(lines) >= 2 else ""

    def rows(self, sql: str, db: str = GAME) -> list:
        lines = self._run_lines(sql, db=db)
        if len(lines) < 2:
            return []
        cols = lines[0].split("\t")
        return [dict(zip(cols, line.split("\t"))) for line in lines[1:]]

    def table_exists(self, schema: str, table: str) -> bool:
        return self.scalar(
            f"SELECT COUNT(*) FROM information_schema.tables "
            f"WHERE table_schema='{schema}' AND table_name='{table}'"
        ) == "1"

    def acquire_lock(self, timeout: int = DEFAULT_LOCK_TIMEOUT) -> None:
        require(
            isinstance(timeout, int) and not isinstance(timeout, bool) and 0 <= timeout <= 300,
            f"invalid lock timeout: {timeout}",
        )
        got = self.scalar(f"SELECT GET_LOCK('{MIGRATION_LOCK_NAME}', {timeout})")
        require(
            got == "1",
            f"failed to acquire advisory lock '{MIGRATION_LOCK_NAME}' within {timeout}s (got={got!r})",
        )
        self._lock_held = True

    def release_lock(self) -> bool:
        if not self._lock_held:
            return False
        released = False
        try:
            if self.client is not None and self.client.poll() is None and self.client.stdin and not self.client.stdin.closed:
                self._run_lines("ROLLBACK", db=self._current_db)
                rel = self.scalar(f"SELECT RELEASE_LOCK('{MIGRATION_LOCK_NAME}')")
                released = rel == "1"
        except BaseException:
            released = False
        finally:
            self._lock_held = False
        return released

    def close(self) -> None:
        if self.client is None:
            return
        try:
            self.release_lock()
        finally:
            try:
                if self.client.stdin and not self.client.stdin.closed:
                    self.client.stdin.close()
            except OSError:
                pass
            try:
                self.client.wait(timeout=15)
            except subprocess.TimeoutExpired:
                self.client.terminate()
                try:
                    self.client.wait(timeout=10)
                except subprocess.TimeoutExpired:
                    self.client.kill()
                    self.client.wait()
            self.client = None


def assert_pre_v028_rollback_allowed(db: MySQLClient) -> None:
    """Script-level rollback is ONLY valid before V028..V033 migrations have been applied.
    Once V028+ has mutated schema/indexes/ledgers, ONLY full pre-B2 logical/physical backup restore is permitted.
    """
    if db.table_exists(GAME, "aoz_migration_log"):
        post_v27 = int(db.scalar(f"SELECT COUNT(*) FROM {GAME}.aoz_migration_log WHERE version >= 'V028'") or 0)
        require(
            post_v27 == 0,
            f"post-migration state detected ({post_v27} versions >= V028 in aoz_migration_log); "
            "partial script rollback is forbidden — restore full pre-B2 backup instead",
        )
    has_uq = int(db.scalar(
        f"SELECT COUNT(*) FROM information_schema.statistics "
        f"WHERE table_schema='{GAME}' AND table_name='item_info' AND index_name='uq_item_stack'"
    ) or 0) > 0
    require(
        not has_uq,
        "V030 uq_item_stack is present on item_info; partial script rollback is forbidden — restore full pre-B2 backup instead",
    )


def inspect_r1(db: MySQLClient, expected_fp: str = R1_SNAPSHOT_FINGERPRINT_SHA256) -> dict:
    dups = db.rows(
        f"SELECT user_id, gid, level, COUNT(*) AS cnt FROM {GAME}.item_info "
        "GROUP BY user_id, gid, level HAVING COUNT(*)>1 ORDER BY user_id, gid, level"
    )
    backup_exists = db.table_exists(GAME, "aoz_p13b_item_info_dup_backup")
    backup_rows = int(db.scalar(f"SELECT COUNT(*) FROM {GAME}.aoz_p13b_item_info_dup_backup")) if backup_exists else 0
    if not dups:
        return {
            "status": "ALREADY_CLEAN" if backup_rows == 4 else "NO_DUPLICATES",
            "dup_groups": 0,
            "backup_exists": backup_exists,
            "backup_rows": backup_rows,
            "excess_ids": [],
            "keep_ids": [],
        }
    require(len(dups) == 2, f"R1 unexpected dup_groups count: {len(dups)} (expected 2)")
    users = {d["user_id"] for d in dups}
    require(len(users) == 1, f"R1 duplicates span multiple users ({len(users)}); manual review required")
    uid = next(iter(users))
    key_pairs = {(int(d["gid"]), int(d["level"]), int(d["cnt"])) for d in dups}
    require(
        key_pairs == {(67240092, 0, 2), (67240110, 0, 2)},
        f"R1 unexpected duplicate (gid,level,cnt) set: {sorted(key_pairs)}",
    )
    user_meta = db.rows(
        f"SELECT level, mojo, login_channel, register_channel FROM {GAME}.user_info WHERE id={int(uid)}"
    )
    require(len(user_meta) == 1, "R1 owner user_info missing")
    require(
        int(user_meta[0]["level"]) == 0 and int(user_meta[0]["mojo"]) == 0,
        f"R1 owner is not level=0/mojo=0 dev test account: {user_meta[0]}",
    )
    raw = db.rows(
        f"SELECT id, user_id, gid, level, count, expire_time FROM {GAME}.item_info "
        f"WHERE user_id={int(uid)} AND level=0 AND gid IN (67240092, 67240110) ORDER BY id"
    )
    require(len(raw) == 4, f"R1 expected 4 rows for duplicate groups, got {len(raw)}")
    # Exact cryptographic snapshot evidence fingerprint check (covers id, user_id, gid, level, count, expire_time)
    fp_payload = "".join(
        f"{r['id']}|{r['user_id']}|{r['gid']}|{r['level']}|{r['count']}|{r['expire_time']}\n"
        for r in raw
    )
    actual_fp = hashlib.sha256(fp_payload.encode("utf-8")).hexdigest()
    require(
        actual_fp == expected_fp,
        f"R1 snapshot evidence fingerprint mismatch (refusing any unverified row/PK/user/count drift): "
        f"got={actual_fp}, expected={expected_fp}",
    )
    by_gid = {67240092: [], 67240110: []}
    for r in raw:
        require(int(r["expire_time"]) == 0, f"R1 non-zero expire_time on row id={r['id']}")
        by_gid[int(r["gid"])].append(r)
    require(
        int(by_gid[67240110][0]["count"]) == 6 and int(by_gid[67240110][1]["count"]) == 2,
        f"R1 unexpected 67240110 counts: {[r['count'] for r in by_gid[67240110]]}",
    )
    require(
        int(by_gid[67240092][0]["count"]) == 2 and int(by_gid[67240092][1]["count"]) == 2,
        f"R1 unexpected 67240092 counts: {[r['count'] for r in by_gid[67240092]]}",
    )
    keep_ids = [int(by_gid[67240110][0]["id"]), int(by_gid[67240092][0]["id"])]
    excess_ids = [int(by_gid[67240110][1]["id"]), int(by_gid[67240092][1]["id"])]
    all_ids = sorted(keep_ids + excess_ids)
    return {
        "status": "NEEDS_REMEDIATION",
        "dup_groups": 2,
        "fingerprint_sha256": actual_fp,
        "backup_exists": backup_exists,
        "backup_rows": backup_rows,
        "keep_ids": keep_ids,
        "excess_ids": excess_ids,
        "all_ids": all_ids,
    }


def apply_r1(db: MySQLClient, info: dict, expected_fp: str = R1_SNAPSHOT_FINGERPRINT_SHA256) -> dict:
    if info["status"] != "NEEDS_REMEDIATION":
        return {"step": "R1_item_info", "action": "skip", "status": info["status"]}
    all_csv = ",".join(str(i) for i in info["all_ids"])
    exc_csv = ",".join(str(i) for i in info["excess_ids"])
    db.exec(f"""
        CREATE TABLE IF NOT EXISTS {GAME}.aoz_p13b_item_info_dup_backup (
            id BIGINT NOT NULL PRIMARY KEY,
            user_id BIGINT NULL,
            gid INT NULL,
            level INT NULL,
            count INT NULL,
            expire_time INT NULL,
            role VARCHAR(16) NOT NULL,
            backed_up_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
        ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
    """)
    keep_csv = ",".join(str(i) for i in info["keep_ids"])
    db.exec(f"""
        START TRANSACTION;
        INSERT IGNORE INTO {GAME}.aoz_p13b_item_info_dup_backup (id, user_id, gid, level, count, expire_time, role)
        SELECT id, user_id, gid, level, count, expire_time,
               CASE WHEN id IN ({keep_csv}) THEN 'canonical' ELSE 'excess_deleted' END
        FROM {GAME}.item_info WHERE id IN ({all_csv});
        DELETE FROM {GAME}.item_info WHERE id IN ({exc_csv});
        COMMIT;
    """)
    post = inspect_r1(db, expected_fp=expected_fp)
    require(post["dup_groups"] == 0 and post["backup_rows"] == 4, f"R1 post-check failed: {post}")
    return {"step": "R1_item_info", "action": "applied", "deleted_rows": 2, "backup_rows": 4}


def rollback_r1(db: MySQLClient, expected_fp: str = R1_SNAPSHOT_FINGERPRINT_SHA256) -> dict:
    if not db.table_exists(GAME, "aoz_p13b_item_info_dup_backup"):
        return {"step": "R1_item_info", "action": "skip_no_backup"}
    assert_pre_v028_rollback_allowed(db)
    db.exec(f"""
        START TRANSACTION;
        INSERT IGNORE INTO {GAME}.item_info (id, user_id, gid, level, count, expire_time)
        SELECT id, user_id, gid, level, count, expire_time
        FROM {GAME}.aoz_p13b_item_info_dup_backup WHERE role='excess_deleted';
        COMMIT;
    """)
    post = inspect_r1(db, expected_fp=expected_fp)
    require(post["status"] == "NEEDS_REMEDIATION" and post["fingerprint_sha256"] == expected_fp,
            f"R1 rollback fingerprint mismatch: {post}")
    return {"step": "R1_item_info", "action": "rolled_back", "restored_dup_groups": 2, "restored_fingerprint_sha256": post["fingerprint_sha256"]}


def inspect_r2(db: MySQLClient, expected_fp: str = R2_SNAPSHOT_FINGERPRINT_SHA256) -> dict:
    wars = db.rows(
        f"SELECT id, week_start_time, power_st, power_et, recruit_st, recruit_et, "
        f"farm_st, farm_et, npc_st, npc_et, kill_st, kill_et, carnival1_st, carnival1_et "
        f"FROM {CROSS}.super_cycle_war ORDER BY id"
    )
    realms = db.rows(
        f"SELECT id, war_id, server_id, power_score, power_reward, recruit_score, recruit_reward, "
        f"farm_score, farm_reward, npc_score, npc_reward, kill_score, kill_reward, "
        f"total_score, total_reward, carnival1_score, carnival1_reward "
        f"FROM {CROSS}.super_cycle_war_realm ORDER BY id"
    )
    users_cnt = int(db.scalar(f"SELECT COUNT(*) FROM {CROSS}.super_cycle_war_user"))
    alli_cnt = int(db.scalar(f"SELECT COUNT(*) FROM {CROSS}.super_cycle_war_alli"))
    batch_cnt = int(db.scalar(f"SELECT COUNT(*) FROM {GAME}.super_cycle_war_batch_operation"))
    reward_mail_counts = {}
    for tbl in R2_REWARD_MAIL_TABLES:
        if db.table_exists(GAME, tbl):
            reward_mail_counts[tbl] = int(db.scalar(f"SELECT COUNT(*) FROM {GAME}.{tbl}"))
        else:
            reward_mail_counts[tbl] = None
    bk_war = db.table_exists(CROSS, "aoz_p13b_1087_war_backup")
    bk_war_cnt = int(db.scalar(f"SELECT COUNT(*) FROM {CROSS}.aoz_p13b_1087_war_backup")) if bk_war else 0
    if not wars and not realms:
        return {
            "status": "ALREADY_CLEAN" if bk_war_cnt == 1 else "NO_WARS",
            "wars": 0,
            "realms": 0,
            "backup_wars": bk_war_cnt,
            "reward_mail_counts": reward_mail_counts,
        }
    require(len(wars) == 1 and int(wars[0]["id"]) == 9100029, f"R2 unexpected wars: {wars}")
    require(len(realms) == 2, f"R2 unexpected realms count: {len(realms)}")
    require({int(r["war_id"]) for r in realms} == {9100029}, "R2 realm war_id mismatch")
    require({int(r["server_id"]) for r in realms} == {1, 2}, "R2 realm server_id mismatch")
    require(users_cnt == 0 and alli_cnt == 0 and batch_cnt == 0,
            f"R2 non-empty participation (users={users_cnt}, alli={alli_cnt}, batch={batch_cnt}); refusing auto-removal")
    for tbl, cnt in reward_mail_counts.items():
        if cnt is not None:
            require(
                cnt == 0,
                f"R2 non-empty cross-war reward mail table {GAME}.{tbl} (rows={cnt}); refusing auto-removal",
            )
    for r in realms:
        for col in (
            "power_score", "power_reward", "recruit_score", "recruit_reward",
            "farm_score", "farm_reward", "npc_score", "npc_reward",
            "kill_score", "kill_reward", "total_score", "total_reward",
            "carnival1_score", "carnival1_reward",
        ):
            require(int(r[col]) == 0, f"R2 non-zero {col}={r[col]} on realm id={r['id']}; refusing auto-removal")
    war_lines = "".join(
        "|".join(str(w[c]) for c in (
            "id", "week_start_time", "power_st", "power_et", "recruit_st", "recruit_et",
            "farm_st", "farm_et", "npc_st", "npc_et", "kill_st", "kill_et", "carnival1_st", "carnival1_et",
        )) + "\n" for w in wars
    )
    realm_lines = "".join(
        "|".join(str(r[c]) for c in (
            "id", "war_id", "server_id", "power_score", "power_reward", "recruit_score", "recruit_reward",
            "farm_score", "farm_reward", "npc_score", "npc_reward", "kill_score", "kill_reward",
            "total_score", "total_reward", "carnival1_score", "carnival1_reward",
        )) + "\n" for r in realms
    )
    actual_r2_fp = hashlib.sha256((war_lines + "---REALMS---\n" + realm_lines).encode("utf-8")).hexdigest()
    require(
        actual_r2_fp == expected_fp,
        f"R2 snapshot evidence fingerprint mismatch: got={actual_r2_fp}, expected={expected_fp}",
    )
    return {
        "status": "NEEDS_REMEDIATION",
        "war_id": 9100029,
        "fingerprint_sha256": actual_r2_fp,
        "wars": len(wars),
        "realms": len(realms),
        "users": users_cnt,
        "alliances": alli_cnt,
        "batch_ops": batch_cnt,
        "reward_mail_counts": reward_mail_counts,
    }


def apply_r2(db: MySQLClient, info: dict, expected_fp: str = R2_SNAPSHOT_FINGERPRINT_SHA256) -> dict:
    if info["status"] != "NEEDS_REMEDIATION":
        return {"step": "R2_1087_war", "action": "skip", "status": info["status"]}
    db.exec(f"""
        CREATE TABLE IF NOT EXISTS {CROSS}.aoz_p13b_1087_war_backup LIKE {CROSS}.super_cycle_war;
        CREATE TABLE IF NOT EXISTS {CROSS}.aoz_p13b_1087_realm_backup LIKE {CROSS}.super_cycle_war_realm;
        CREATE TABLE IF NOT EXISTS {CROSS}.aoz_p13b_1087_match_backup LIKE {CROSS}.super_cycle_match;
    """, db=CROSS)
    db.exec(f"""
        START TRANSACTION;
        INSERT IGNORE INTO {CROSS}.aoz_p13b_1087_war_backup SELECT * FROM {CROSS}.super_cycle_war WHERE id=9100029;
        INSERT IGNORE INTO {CROSS}.aoz_p13b_1087_realm_backup SELECT * FROM {CROSS}.super_cycle_war_realm WHERE war_id=9100029;
        INSERT IGNORE INTO {CROSS}.aoz_p13b_1087_match_backup SELECT * FROM {CROSS}.super_cycle_match;
        DELETE FROM {CROSS}.super_cycle_war_realm WHERE war_id=9100029;
        DELETE FROM {CROSS}.super_cycle_war WHERE id=9100029;
        COMMIT;
    """, db=CROSS)
    post = inspect_r2(db, expected_fp=expected_fp)
    require(post["wars"] == 0 and post["realms"] == 0 and post["backup_wars"] == 1, f"R2 post-check failed: {post}")
    return {"step": "R2_1087_war", "action": "applied", "removed_wars": 1, "removed_realms": 2, "backup_wars": 1}


def rollback_r2(db: MySQLClient, expected_fp: str = R2_SNAPSHOT_FINGERPRINT_SHA256) -> dict:
    if not db.table_exists(CROSS, "aoz_p13b_1087_war_backup"):
        return {"step": "R2_1087_war", "action": "skip_no_backup"}
    assert_pre_v028_rollback_allowed(db)
    db.exec(f"""
        START TRANSACTION;
        INSERT IGNORE INTO {CROSS}.super_cycle_war SELECT * FROM {CROSS}.aoz_p13b_1087_war_backup WHERE id=9100029;
        INSERT IGNORE INTO {CROSS}.super_cycle_war_realm SELECT * FROM {CROSS}.aoz_p13b_1087_realm_backup WHERE war_id=9100029;
        COMMIT;
    """, db=CROSS)
    post = inspect_r2(db, expected_fp=expected_fp)
    require(post["wars"] == 1 and post["realms"] == 2 and post["fingerprint_sha256"] == expected_fp,
            f"R2 rollback fingerprint mismatch: {post}")
    return {"step": "R2_1087_war", "action": "rolled_back", "restored_wars": 1, "restored_realms": 2, "restored_fingerprint_sha256": post["fingerprint_sha256"]}


def inspect_r3(db: MySQLClient, target_xml: bytes, expected_legacy_sha: str = LEGACY_9100029_XML_SHA256) -> dict:
    row = db.rows(f"SELECT activity_id, HEX(xml_data) AS xml_hex, last_change_time, enable FROM {ACT}.activity_data WHERE activity_id=9100029")
    require(len(row) == 1, f"R3 expected 1 row in activity_data for 9100029, got {len(row)}")
    cur_bytes = bytes.fromhex(row[0]["xml_hex"])
    cur_sha = hashlib.sha256(cur_bytes).hexdigest()
    target_sha = hashlib.sha256(target_xml).hexdigest()
    bk_exists = db.table_exists(ACT, "aoz_p13b_activity_xml_backup")
    if cur_sha == target_sha:
        return {
            "status": "ALREADY_ALIGNED",
            "current_sha256": cur_sha,
            "target_sha256": target_sha,
            "backup_exists": bk_exists,
        }
    require(
        cur_sha == expected_legacy_sha,
        f"R3 unexpected 9100029 XML SHA-256: got {cur_sha}, expected legacy {expected_legacy_sha}",
    )
    return {
        "status": "NEEDS_REMEDIATION",
        "current_sha256": cur_sha,
        "current_size": len(cur_bytes),
        "target_sha256": target_sha,
        "target_size": len(target_xml),
        "backup_exists": bk_exists,
    }


def apply_r3(db: MySQLClient, info: dict, target_xml: bytes, expected_legacy_sha: str = LEGACY_9100029_XML_SHA256) -> dict:
    if info["status"] != "NEEDS_REMEDIATION":
        return {"step": "R3_9100029_xml", "action": "skip", "status": info["status"]}
    require(bool(re.fullmatch(r"[0-9a-f]{64}", expected_legacy_sha)), f"R3 invalid expected_legacy_sha: {expected_legacy_sha!r}")
    db.exec(f"""
        CREATE TABLE IF NOT EXISTS {ACT}.aoz_p13b_activity_xml_backup (
            activity_id BIGINT NOT NULL PRIMARY KEY,
            xml_sha256 CHAR(64) NOT NULL,
            xml_data MEDIUMBLOB NOT NULL,
            last_change_time BIGINT NULL,
            enable INT NULL,
            backed_up_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
        ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
    """, db=ACT)
    hex_xml = target_xml.hex()
    db.exec(f"""
        START TRANSACTION;
        INSERT IGNORE INTO {ACT}.aoz_p13b_activity_xml_backup (activity_id, xml_sha256, xml_data, last_change_time, enable)
        SELECT activity_id, '{expected_legacy_sha}', xml_data, last_change_time, enable
        FROM {ACT}.activity_data WHERE activity_id=9100029;
        UPDATE {ACT}.activity_data SET xml_data=CONVERT(0x{hex_xml} USING utf8mb4) WHERE activity_id=9100029;
        COMMIT;
    """, db=ACT)
    post = inspect_r3(db, target_xml, expected_legacy_sha=expected_legacy_sha)
    require(post["status"] == "ALREADY_ALIGNED", f"R3 post-check failed: {post}")
    return {
        "step": "R3_9100029_xml",
        "action": "applied",
        "before_sha256": expected_legacy_sha,
        "after_sha256": post["current_sha256"],
    }


def rollback_r3(db: MySQLClient, target_xml: bytes, expected_legacy_sha: str = LEGACY_9100029_XML_SHA256) -> dict:
    if not db.table_exists(ACT, "aoz_p13b_activity_xml_backup"):
        return {"step": "R3_9100029_xml", "action": "skip_no_backup"}
    assert_pre_v028_rollback_allowed(db)
    db.exec(f"""
        START TRANSACTION;
        UPDATE {ACT}.activity_data d
        JOIN {ACT}.aoz_p13b_activity_xml_backup b ON b.activity_id=d.activity_id
        SET d.xml_data=b.xml_data
        WHERE d.activity_id=9100029;
        COMMIT;
    """, db=ACT)
    post = inspect_r3(db, target_xml, expected_legacy_sha=expected_legacy_sha)
    require(post["status"] == "NEEDS_REMEDIATION" and post["current_sha256"] == expected_legacy_sha,
            f"R3 rollback failed: {post}")
    return {"step": "R3_9100029_xml", "action": "rolled_back", "restored_sha256": post["current_sha256"]}


def inspect_r4(db: MySQLClient) -> dict:
    if not db.table_exists(CROSS, "battle_chat_share"):
        return {"status": "TABLE_ABSENT", "rows": 0}
    cols = db.rows(f"SHOW COLUMNS FROM {CROSS}.battle_chat_share LIKE 'give_flower'", db=CROSS)
    require(len(cols) == 1, "R4 battle_chat_share.give_flower missing")
    c = cols[0]
    actual = [c["Type"], c["Null"], c["Key"], c["Default"], c["Extra"]]
    cnt = int(db.scalar(f"SELECT COUNT(*) FROM {CROSS}.battle_chat_share", db=CROSS))
    if actual == ["text", "YES", "", "NULL", ""]:
        return {"status": "ALREADY_ALIGNED", "rows": cnt, "actual": actual}
    require(
        actual == ["varchar(512)", "NO", "", "", ""],
        f"R4 unexpected battle_chat_share.give_flower def: {actual}",
    )
    require(cnt == 0, f"R4 battle_chat_share has {cnt} rows (expected 0); manual review required")
    return {"status": "NEEDS_REMEDIATION", "rows": cnt, "actual": actual}


def apply_r4(db: MySQLClient, info: dict) -> dict:
    if info["status"] != "NEEDS_REMEDIATION":
        return {"step": "R4_battle_chat_share_give_flower", "action": "skip", "status": info["status"]}
    db.exec(
        f"ALTER TABLE {CROSS}.battle_chat_share MODIFY COLUMN give_flower TEXT NULL;",
        db=CROSS,
    )
    post = inspect_r4(db)
    require(post["status"] == "ALREADY_ALIGNED", f"R4 post-check failed: {post}")
    return {"step": "R4_battle_chat_share_give_flower", "action": "applied", "before": "varchar(512) NOT NULL DEFAULT ''", "after": "TEXT NULL"}


def rollback_r4(db: MySQLClient) -> dict:
    if not db.table_exists(CROSS, "battle_chat_share"):
        return {"step": "R4_battle_chat_share_give_flower", "action": "skip_table_absent"}
    assert_pre_v028_rollback_allowed(db)
    cnt = int(db.scalar(f"SELECT COUNT(*) FROM {CROSS}.battle_chat_share", db=CROSS))
    require(cnt == 0, f"R4 rollback refuses non-empty battle_chat_share (rows={cnt})")
    db.exec(
        f"ALTER TABLE {CROSS}.battle_chat_share MODIFY COLUMN give_flower VARCHAR(512) NOT NULL DEFAULT '';",
        db=CROSS,
    )
    post = inspect_r4(db)
    require(post["status"] == "NEEDS_REMEDIATION", f"R4 rollback failed: {post}")
    return {"step": "R4_battle_chat_share_give_flower", "action": "rolled_back", "restored": "varchar(512) NOT NULL DEFAULT ''"}


def main() -> int:
    ap = argparse.ArgumentParser(description="Phase 13-B pre-V028 deterministic remediation tool")
    ap.add_argument("--socket", required=True, help="Explicit MySQL Unix socket path or Windows pipe name")
    ap.add_argument("--user", required=True, help="MySQL user")
    ap.add_argument("--expected-uuid", required=True, help="Expected @@server_uuid of target MySQL instance")
    ap.add_argument("--defaults-file", default=None, help="Optional chmod-600 MySQL defaults file")
    ap.add_argument("--r1-fingerprint", default=R1_SNAPSHOT_FINGERPRINT_SHA256, help="Expected SHA-256 fingerprint of audited R1 rows")
    ap.add_argument("--r2-fingerprint", default=R2_SNAPSHOT_FINGERPRINT_SHA256, help="Expected SHA-256 fingerprint of audited R2 war/realm rows")
    ap.add_argument("--r3-legacy-sha256", default=LEGACY_9100029_XML_SHA256, help="Expected SHA-256 of legacy 9100029 XML before V028 alignment")
    ap.add_argument("--lock-timeout", type=int, default=DEFAULT_LOCK_TIMEOUT, help="Advisory GET_LOCK timeout in seconds (default 30)")
    mode = ap.add_mutually_exclusive_group(required=True)
    mode.add_argument("--dry-run", action="store_true", help="Inspect preconditions only (0 writes)")
    mode.add_argument("--apply", action="store_true", help="Backup and apply R1/R2/R3/R4 idempotently")
    mode.add_argument("--verify", action="store_true", help="Assert R1/R2/R3/R4 are clean and backed up")
    mode.add_argument("--rollback", action="store_true", help="Restore R1/R2/R3/R4 from backup tables (pre-V028 ONLY)")
    args = ap.parse_args()

    target_xml = load_v028_9100029_xml()
    with MySQLClient(args.socket, args.user, args.expected_uuid, args.defaults_file) as db:
        if args.dry_run:
            res = {
                "mode": "dry-run",
                "target_uuid_sha256": hashlib.sha256(args.expected_uuid.encode()).hexdigest(),
                "R1_item_info": inspect_r1(db, expected_fp=args.r1_fingerprint),
                "R2_1087_war": inspect_r2(db, expected_fp=args.r2_fingerprint),
                "R3_9100029_xml": inspect_r3(db, target_xml, expected_legacy_sha=args.r3_legacy_sha256),
                "R4_battle_chat_share_give_flower": inspect_r4(db),
            }
            print(json.dumps(res, indent=2, ensure_ascii=False))
            return 0

        if args.apply:
            db.acquire_lock(timeout=args.lock_timeout)
            try:
                r1_pre = inspect_r1(db, expected_fp=args.r1_fingerprint)
                r2_pre = inspect_r2(db, expected_fp=args.r2_fingerprint)
                r3_pre = inspect_r3(db, target_xml, expected_legacy_sha=args.r3_legacy_sha256)
                r4_pre = inspect_r4(db)
                res = {
                    "mode": "apply",
                    "target_uuid_sha256": hashlib.sha256(args.expected_uuid.encode()).hexdigest(),
                    "results": [
                        apply_r1(db, r1_pre, expected_fp=args.r1_fingerprint),
                        apply_r2(db, r2_pre, expected_fp=args.r2_fingerprint),
                        apply_r3(db, r3_pre, target_xml, expected_legacy_sha=args.r3_legacy_sha256),
                        apply_r4(db, r4_pre),
                    ],
                }
                print(json.dumps(res, indent=2, ensure_ascii=False))
                return 0
            finally:
                db.release_lock()

        if args.verify:
            r1 = inspect_r1(db, expected_fp=args.r1_fingerprint)
            r2 = inspect_r2(db, expected_fp=args.r2_fingerprint)
            r3 = inspect_r3(db, target_xml, expected_legacy_sha=args.r3_legacy_sha256)
            r4 = inspect_r4(db)
            require(r1["dup_groups"] == 0, f"R1 not clean: {r1}")
            require(r2["wars"] == 0 and r2["realms"] == 0, f"R2 not clean: {r2}")
            require(r3["status"] == "ALREADY_ALIGNED", f"R3 not aligned: {r3}")
            require(r4["status"] in ("ALREADY_ALIGNED", "TABLE_ABSENT"), f"R4 not aligned: {r4}")
            res = {
                "mode": "verify",
                "ok": True,
                "R1_item_info": r1,
                "R2_1087_war": r2,
                "R3_9100029_xml": r3,
                "R4_battle_chat_share_give_flower": r4,
            }
            print(json.dumps(res, indent=2, ensure_ascii=False))
            return 0

        if args.rollback:
            db.acquire_lock(timeout=args.lock_timeout)
            try:
                assert_pre_v028_rollback_allowed(db)
                res = {
                    "mode": "rollback",
                    "results": [
                        rollback_r4(db),
                        rollback_r3(db, target_xml, expected_legacy_sha=args.r3_legacy_sha256),
                        rollback_r2(db, expected_fp=args.r2_fingerprint),
                        rollback_r1(db, expected_fp=args.r1_fingerprint),
                    ],
                }
                print(json.dumps(res, indent=2, ensure_ascii=False))
                return 0
            finally:
                db.release_lock()

    return 1


if __name__ == "__main__":
    sys.exit(main())
