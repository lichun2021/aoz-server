"""One local MySQL session owns the advisory lock and each version's DML transaction."""
import argparse
import hashlib
import os
from pathlib import Path
import re
import subprocess
import sys
import uuid

HERE = Path(__file__).resolve().parent
GAME = 'doomsday_game1'
ACT = 'doomsday_activity'
SEEDS = {11, 16, 28}
TABLE = re.compile(r'(?im)^CREATE TABLE IF NOT EXISTS (?:\x60?doomsday_game1\x60?\.)?\x60?(\w+)\x60?\s*(\(.*?^\) ENGINE=[^;]+;)', re.S)


def require(ok, why):
    if not ok:
        raise SystemExit(why)


def plan():
    scripts = {}
    manifest = (HERE / 'migrations.sha256').read_text().splitlines()
    paths = sorted((HERE.parent / 'sql').glob('V*.sql'))
    require(paths and len(paths) == len(manifest), 'migration set changed')
    for i, (path, entry) in enumerate(zip(paths, manifest), 1):
        version = 'V%03d' % i
        sql = path.read_text(encoding='utf-8')
        digest = hashlib.sha256(sql.encode()).hexdigest()
        require(path.name.startswith(version + '__') and entry == digest + '  ' + path.name,
                version + ' missing or checksum mismatch')
        scripts[version] = (sql, digest)
    return scripts


class Session:
    def __init__(self):
        sock = os.environ.get('DB_SOCKET', '')
        user = os.environ.get('DB_USER', '')
        require(user and Path(sock).is_socket() and os.environ.get('DB_NAME') == GAME
                and os.environ.get('AOZ_INSTANCE_UUID'), 'set DB_USER, DB_SOCKET, DB_NAME and AOZ_INSTANCE_UUID')
        self.client = subprocess.Popen([
            'mysql', '--no-defaults', '--protocol=SOCKET', '--socket=' + sock, '--user=' + user,
            '--skip-reconnect', '--unbuffered', '--batch', '--silent', '--skip-column-names',
            '--default-character-set=utf8mb4', GAME], stdin=subprocess.PIPE, stdout=subprocess.PIPE,
            stderr=subprocess.STDOUT, encoding='utf-8', env=dict(os.environ, MYSQL_TEST_LOGIN_FILE='/dev/null'))

    def run(self, sql):
        token = uuid.uuid4().hex
        self.client.stdin.write(sql.rstrip('; \n') + ";\nSELECT '" + token + "';\n")
        self.client.stdin.flush()
        rows = []
        for line in self.client.stdout:
            if line.rstrip() == token:
                return rows
            if line.startswith('ERROR '):
                raise SystemExit('mysql failed: ' + line.split(' ', 2)[1])
            rows.append(line.rstrip('\n'))
        raise SystemExit('mysql connection lost')

    def check(self, expr, why):
        require(self.run('SELECT IF((' + expr + '),1,0)') == ['1'], why)

    def close(self):
        # EOF releases GET_LOCK and rolls back pending DML, including an interrupted ledger write.
        try:
            self.client.stdin.close()
        finally:
            self.client.wait()


def check_tables(db, sql):
    # Compare actual columns and keys to the engine's own interpretation of the version DDL.
    for name, ddl in TABLE.findall(sql):
        if name == 'schema_migrations':
            continue
        db.run('CREATE TEMPORARY TABLE expected ' + ddl)
        for kind in ('COLUMNS', 'INDEX'):
            def describe(table):
                rows = db.run('SHOW ' + kind + ' FROM ' + table)
                return {tuple(r.split('\t')[1:5] if kind == 'INDEX' else r.split('\t')[:3]) for r in rows}
            require(describe('expected') <= describe(name), name + ' schema mismatch')
        db.run('DROP TEMPORARY TABLE expected')
        db.check("EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema=DATABASE() "
                 "AND table_name='%s' AND engine='InnoDB')" % name, name + ' not transactional')


def verify(db, n, sql, baseline=False):
    check_tables(db, sql)
    if n == 10:
        db.check("EXISTS(SELECT 1 FROM information_schema.columns WHERE table_schema=DATABASE() "
                 "AND table_name='kingdom_log' AND column_name='king_id')", 'missing V010 kingdom_log.king_id')
        for schema, table, col in re.findall(r"^CALL aoz_add_col_if_missing\('(\w+)', '(\w+)', '(\w+)'", sql, re.M):
            where = "table_schema='%s' AND table_name='%s'" % (schema, table)
            db.check("NOT EXISTS(SELECT 1 FROM information_schema.tables WHERE " + where +
                     ") OR EXISTS(SELECT 1 FROM information_schema.columns WHERE " + where +
                     " AND column_name='%s')" % col, 'missing V010 column ' + col)
    if n == 11:
        db.check("(SELECT COUNT(*) FROM information_schema.columns WHERE table_schema='doomsday_activity' "
                 "AND table_name='activity' AND column_name IN ('recommend','recommend_begin_time','recommend_end_time'))=3",
                 'incomplete V011 schema')
    if n == 29:
        db.check("(SELECT COUNT(*) FROM information_schema.columns WHERE table_schema=DATABASE() "
                 "AND table_name='payment_order' AND (column_name='game_uuid' OR "
                 "(column_name='payment_type' AND (data_type IN ('smallint','mediumint','int','bigint') "
                 "OR column_type LIKE 'tinyint%unsigned'))))=2", 'payment_order incompatible with type 133')
        for table, key in [('user_accl_line_data', 'act_id'), ('user_accl_task_act', 'act_id'),
                           ('user_open_fund_activity', 'activity_id')]:
            db.check("(SELECT GROUP_CONCAT(column_name ORDER BY seq_in_index) FROM information_schema.statistics "
                     "WHERE table_schema=DATABASE() AND table_name='%s' AND index_name='uq_opening_period' "
                     "AND non_unique=0)='user_id,%s'" % (table, key), 'invalid unique key ' + table)
    if n in SEEDS and not baseline:
        db.check('@expected=@inserted', 'incomplete activity set')
    if not baseline:
        return
    if n == 11:
        db.check("EXISTS(SELECT 1 FROM doomsday_activity.server_loop_open_time WHERE server_id=1)",
                 'missing V011 server mapping')
    if n == 7:
        db.check("NOT EXISTS(SELECT 1 FROM user_info_ext WHERE tutorial_index=0) "
                 "AND NOT EXISTS(SELECT 1 FROM user_mini_game WHERE game_type<>1)", 'verify V007 legacy data')
    if n == 6:
        db.check("EXISTS(SELECT 1 FROM system_conf WHERE name='is_city_war_open')", 'missing V006 seed')
    if n in SEEDS:
        pairs = re.findall(r'INSERT INTO seed_activity \(.*?\)\s*VALUES \((\d+), (\d+),', sql)
        require(len(pairs) == {11: 23, 16: 1, 28: 5}[n], 'seed manifest mismatch')
        if n == 11:
            pairs.extend([(9100008, 1021), (9100010, 1055)])  # originally seeded by V011
        for aid, typ in pairs:
            db.check(f"(SELECT COUNT(*) FROM {ACT}.activity a JOIN {ACT}.activity_data d ON d.activity_id=a.id "
                     f"JOIN {ACT}.activity_server m ON m.activity_id=a.id AND m.server_id=1 "
                     f"WHERE a.id={aid} AND a.type={typ} AND LENGTH(d.xml_data)>0)=1", 'verify activity ' + str(aid))
        if n == 28:
            db.check("(SELECT COUNT(DISTINCT type_id) FROM doomsday_activity.activity_type_weight "
                     "WHERE type_id IN (3075,3035,1055,1021,1032,3100,1011,1087))=8", 'missing V028 weights')


def migrate(db, scripts, baseline):
    require(db.run('SELECT @@server_uuid,DATABASE()') == [os.environ['AOZ_INSTANCE_UUID'] + '\t' + GAME],
            'unexpected server UUID or database')
    db.check("GET_LOCK('aoz.doomsday_game1.migrations',30)=1", 'migration busy')
    db.run("SET SESSION sql_mode=CONCAT_WS(',',@@sql_mode,'STRICT_ALL_TABLES')")
    db.run("""CREATE TABLE IF NOT EXISTS schema_migrations (
        version VARCHAR(32) PRIMARY KEY, description VARCHAR(255) NOT NULL,
        applied_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
        CREATE TABLE IF NOT EXISTS aoz_migration_log (
        version CHAR(4) PRIMARY KEY, checksum CHAR(64) NOT NULL, baseline BOOLEAN NOT NULL,
        applied_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP) ENGINE=InnoDB""")
    db.check("""(SELECT COUNT(*) FROM information_schema.tables WHERE engine='InnoDB' AND
        ((table_schema=DATABASE() AND table_name IN ('schema_migrations','aoz_migration_log','system_conf',
        'payment_order','user_open_fund_activity','user_accl_task_act','user_accl_line_data'))
        OR (table_schema='doomsday_activity' AND table_name IN ('activity','activity_data','activity_server',
        'activity_type_weight','server_loop_open_time'))))=12""", 'required InnoDB base tables missing')
    for name in ('schema_migrations', 'aoz_migration_log'):
        db.check("(SELECT GROUP_CONCAT(column_name ORDER BY seq_in_index) FROM information_schema.statistics "
                 "WHERE table_schema=DATABASE() AND table_name='%s' AND index_name='PRIMARY')='version'" % name,
                 'history primary key mismatch')
    legacy = db.run('SELECT version FROM schema_migrations ORDER BY version')
    log = db.run('SELECT version,checksum FROM aoz_migration_log ORDER BY version')
    versions = list(scripts)
    if baseline:
        require(not log and baseline in versions[:28], 'baseline only for untracked legacy installations')
        prefix = versions[:versions.index(baseline)+1]
        require(len(legacy) == len(set(legacy)) and set(legacy) <= set(prefix)
                and set(prefix)-set(legacy) <= {'V001','V028'},
                'unverified legacy history or gaps')
        # Never infer the prefix from MAX(version). Legacy V001 / V028 lacked markers.
        db.run('START TRANSACTION')
        for v in prefix:
            sql, digest = scripts[v]
            verify(db, int(v[1:]), sql, True)
            if v not in legacy:
                db.run(f"INSERT INTO schema_migrations(version,description) VALUES ('{v}','Verified legacy baseline')")
            db.run(f"INSERT INTO aoz_migration_log(version,checksum,baseline) VALUES ('{v}','{digest}',1)")
        db.run('COMMIT')
        print('verified baseline through', baseline)
        return
    require(legacy == versions[:len(legacy)] and len(log) == len(legacy),
            'legacy or inconsistent history: verify before --baseline')
    for row, v in zip(log, legacy):
        require(row == v + '\t' + scripts[v][1], v + ' recorded checksum mismatch')
    for v, (sql, digest) in scripts.items():
        if v in legacy:
            print('skip', v)
            continue
        print('apply', v, flush=True)
        # Only restartable schema operations precede the first INSERT. MySQL temporary
        # tables used by activity scripts do not implicitly commit.
        cut = re.search(r'^INSERT ', sql, re.M).start()
        require(not re.search(r'^(?:ALTER|TRUNCATE|COMMIT|(?:CREATE|DROP) (?!TEMPORARY TABLE))', sql[cut:], re.I | re.M),
                v + ' non-transactional operation after DML')
        db.run(sql[:cut] + '\nSTART TRANSACTION;\n' + sql[cut:])
        verify(db, int(v[1:]), sql)
        db.check(f"(SELECT COUNT(*) FROM schema_migrations WHERE version='{v}')=1", v + ' marker missing')
        db.run(f"INSERT INTO aoz_migration_log(version,checksum,baseline) VALUES ('{v}','{digest}',0);\nCOMMIT")


if __name__ == '__main__':
    parser = argparse.ArgumentParser()
    parser.add_argument('--baseline', metavar='VNNN', help='verify an independently confirmed historical prefix, then stop')
    args = parser.parse_args()
    scripts = plan()
    db = Session()
    try:
        migrate(db, scripts, args.baseline)
    except (OSError, subprocess.SubprocessError):
        sys.exit('migration I/O failed')
    finally:
        db.close()
