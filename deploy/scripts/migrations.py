"""One local MySQL session owns the advisory lock and each version's DML transaction."""
import argparse
import hashlib
import os
from pathlib import Path
import re
import subprocess
import sys
import uuid
import xml.etree.ElementTree as ET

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


CROSS = 'doomsday_cross_kingdom_war'
LOCK_KEYS = {
    'user_open_fund_activity': ('uq_opening_period', 'user_id,activity_id'),
    'user_accl_task_act': ('uq_opening_period', 'user_id,act_id'),
    'user_accl_line_data': ('uq_opening_period', 'user_id,act_id'),
    'item_info': ('uq_item_stack', 'user_id,gid,level'),
    'user_hotsale': ('uq_user_hotsale', 'user_id,activity_id,item_id')
}


def exists(db, table, schema=GAME):
    return db.run(f"SELECT 1 FROM information_schema.tables WHERE table_schema='{schema}' AND table_name='{table}'") == ['1']


def columns(db, schema, table):
    db.check(f"EXISTS(SELECT 1 FROM information_schema.tables WHERE table_schema='{schema}' "
             f"AND table_name='{table}' AND engine='InnoDB' AND table_type='BASE TABLE')",
             'missing or non-InnoDB: ' + schema + '.' + table)
    db.run(f'SELECT * FROM {schema}.{table} LIMIT 0')
    return {a[0]: a[1:] for a in (r.split('\t') for r in db.run(f'SHOW COLUMNS FROM {schema}.{table}'))}


def keys(db, table):
    return {r.split('\t')[0]: r.split('\t')[1] for r in db.run(
        "SELECT index_name,GROUP_CONCAT(IF(sub_part IS NULL,column_name,'prefix') ORDER BY seq_in_index) "
        "FROM information_schema.statistics WHERE table_schema=DATABASE() AND non_unique=0 "
        f"AND table_name='{table}' GROUP BY index_name")}


def check_fences(db, version):
    for name, (index, names) in LOCK_KEYS.items():
        required = version >= (29 if index == 'uq_opening_period' else 30)
        fields = columns(db, GAME, name)
        for col in names.split(','):
            expected = 'int' if col in ('level','gid','item_id') else 'bigint'
            require(fields.get(col, [''])[0] == expected, name + '.' + col + ' type')
            if index == 'uq_opening_period' and (required or name != 'user_open_fund_activity'):
                require(fields[col][1] == 'NO', name + '.' + col + ' nullable')
        unique = keys(db, name)
        if required or index in unique:
            require(unique.get(index) == names, name + ' unique key mismatch')
        if not required:
            nulls = ' OR '.join(c + ' IS NULL' for c in names.split(','))
            db.check(f'NOT EXISTS(SELECT 1 FROM {name} WHERE {nulls})', name + ' null key')
            db.check(f'NOT EXISTS(SELECT 1 FROM {name} GROUP BY {names} HAVING COUNT(*)>1)', name + ' duplicate key')
    for name, v, expected, indexes in [
        ('opening_event_claim', 29, {'user_id':'bigint','activity_id':'bigint','tier':'int','reward_kind':'varchar(16)'},
         {'PRIMARY':'user_id,activity_id,reward_kind,tier'}),
        ('opening_event_order', 29, {'order_pk':'bigint','user_id':'bigint','activity_id':'bigint','gid':'int',
                                     'paid_at':'bigint','settled':'tinyint'},
         {'PRIMARY':'order_pk','paid_once':'user_id,activity_id,settled'}),
        ('opening_fund_receipt', 30, {'source_order':'varbinary(1000)','source':'varchar(45)','order_pk':'bigint'},
         {'PRIMARY':'source_order','one_receipt':'order_pk'}),
        ('opening_link_period', 30, {'activity_id':'bigint','begin_sec':'int','end_sec':'int','config_xml':'mediumtext'},
         {'PRIMARY':'activity_id'})]:
        if version < v and not exists(db, name):
            continue
        actual = columns(db, GAME, name)
        require(keys(db, name) == indexes and actual.keys() == expected.keys(), name + ' columns/unique mismatch')
        for col, typ in expected.items():
            nullable = 'YES' if col in ('paid_at','settled') else 'NO'
            require(actual[col][:2] == [typ, nullable] and actual[col][3] == 'NULL'
                    and actual[col][4] == ('STORED GENERATED' if col == 'settled' else ''), name + '.' + col)
        if name == 'opening_event_order':
            expr, = db.run("SELECT generation_expression FROM information_schema.columns WHERE table_schema=DATABASE() "
                           "AND table_name='opening_event_order' AND column_name='settled'")
            require(re.sub(r'[\s\x60()]', '', expr.lower()) == 'ifpaid_atisnull,null,1', 'settled expression mismatch')
    war = columns(db, CROSS, 'super_cycle_war')
    for col, typ in [('opening_activity_id','bigint'),('opening_config','mediumtext')]:
        if version >= 30 or col in war:
            require(war.get(col,[])[:2] == [typ,'YES'], 'incompatible war binding')


def check_optional(db, sql, applied):
    declarations = re.findall(r"^CALL aoz_add_col_if_missing\('(\w+)', '(\w+)', '(\w+)', '([^']+)", sql, re.M)
    disabled = set(filter(None, os.environ.get('AOZ_V010_DISABLED','').split(',')))
    optional = {s+'.'+t for s,t,_,_ in declarations if s != GAME}
    require(disabled <= optional, 'unrecognized disabled V010 module')
    for full in sorted(disabled):
        print('V010 disabled by operator:', full, 'install base DDL then explicitly repair before enabling')
    db.run("SET @aoz_disabled='" + ','.join(sorted(disabled)) + "'")
    if not applied:
        db.check("NOT EXISTS(SELECT 1 FROM information_schema.routines WHERE routine_schema=DATABASE() "
                 "AND routine_name='aoz_add_col_if_missing')", 'V010 helper name occupied')
    loaded = {}
    for schema, table, col, definition in declarations:
        if schema+'.'+table in disabled:
            continue
        if table not in loaded:
            loaded[table] = columns(db, schema, table)
            require(any(v[2]=='PRI' for v in loaded[table].values()), 'V010 missing primary key: '+table)
            mandatory = {'broadcast_mail': {'id','mail_type','send_time','title','content'},
                         'push_notify': {'id','name','begin_time','end_time'},
                         'kingdom_log': {'war_id'}}.get(table, set())
            require(mandatory <= loaded[table].keys(), 'V010 base mismatch: '+table)
        if applied or col in loaded[table]:
            typ = definition.lower().split()[0].replace('tinyint(1)','tinyint')
            row = loaded[table].get(col)
            require(row and row[0].replace('tinyint(1)','tinyint') == typ and
                    row[1] == ('NO' if 'NOT NULL' in definition else 'YES') and
                    row[3] == ('0' if 'DEFAULT 0' in definition else '' if 'DEFAULT' in definition else 'NULL'),
                    'V010 column mismatch: '+table+'.'+col)


def check_cycle(db):
    rows = db.run("SELECT HEX(d.xml_data) FROM doomsday_activity.activity a "
                  "JOIN doomsday_activity.activity_data d ON a.id=d.activity_id WHERE a.type=1087")
    for row in rows:
        try:
            root = ET.fromstring(bytes.fromhex(row))
        except (ValueError, ET.ParseError):
            raise SystemExit('invalid cycle XML')
        require(root.find('match/item') is None, 'reconcile legacy fixed matches')
        order = [i.findtext('task_order','').split(',') for i in root.findall('rule_order/item')
                 if i.findtext('group_id') == '400']
        require(order and all(sorted(ids) == ['1','2','4','5','6'] for ids in order), 'incomplete group 400 order')
        for task in ('1','2','4','5','6'):
            scores = [i for i in root.findall('point/item') if i.findtext('group_id')=='400' and i.findtext('task_id')==task]
            levels = sorted((int(i.findtext('user_min_level')),int(i.findtext('user_max_level')))
                            for i in root.findall('task/item') if i.findtext('group_id')=='400' and i.findtext('id')==task)
            require(scores and all(int(i.findtext('count','0')) > 0 for i in scores) and levels
                    and levels[0][0]==1 and levels[-1][1]>=40 and all(a<=b for a,b in levels)
                    and all(a[1]+1==b[0] for a,b in zip(levels,levels[1:])), 'incomplete group 400: '+task)


def preflight(db, scripts, fresh, baseline):
    for schema, table, required in [
        (GAME,'system_conf','name server_id long_value1 int_value1 string_value1 text_value1'),
        (GAME,'user_info','id'),(GAME,'kingdom_log',''),(GAME,'payment_record','id user_id game_order_id gid package_activity'),
        (GAME,'payment_order','id user_id order_id payment_type source source_order_id gid payment_channel status create_time'),
        (ACT,'activity','id type name description status visible scrap begin_time end_time'),
        (ACT,'activity_server','id activity_id server_id enable'),(ACT,'activity_data','activity_id xml_data enable'),
        (ACT,'activity_type_weight','type_id name weight'),(ACT,'server_loop_open_time','server_id open_time'),
        (CROSS,'super_cycle_war','id week_start_time'),(CROSS,'super_cycle_war_realm','war_id server_id total_reward')]:
        fields = columns(db,schema,table)
        require(set(required.split()) <= fields.keys(), table+' required columns missing')
    for table in ('schema_migrations','aoz_migration_log'):
        if exists(db, table):
            columns(db,GAME,table)
            require(keys(db,table).get('PRIMARY')=='version', 'invalid history PK')
    logged = db.run('SELECT version FROM aoz_migration_log ORDER BY version') if exists(db,'aoz_migration_log') else []
    history = db.run('SELECT version FROM schema_migrations ORDER BY version') if exists(db,'schema_migrations') else []
    for name, specs in {
        'payment_record': {'id':'bigint','user_id':'bigint','gid':'int','game_order_id':'varchar(45)',
                           'package_activity':'bigint','source_order_id':'varchar(1000)'},
        'user_open_fund_activity': {'levels':'varchar(1000)','gid':'int','enter_time':'bigint'},
        'user_accl_line_data': {'task_ids':'varchar(4000)','lvl_rwds':'varchar(256)'},
        'user_accl_task_act': {'tasks':'varchar(4000)','start':'int','end':'int'},
        'payment_order': {'id':'bigint','user_id':'bigint','gid':'int','payment_channel':'varchar(45)',
                          'status':'tinyint','create_time':'bigint','ammount':'float'}
    }.items():
        actual = columns(db,GAME,name)
        require(keys(db,name).get('PRIMARY')=='id',name+' primary key')
        for col,typ in specs.items():
            require(actual.get(col, [None])[0]==typ, name+'.'+col+' type')
    pay = columns(db,GAME,'payment_order')
    if 'game_uuid' in pay or 'V029' in logged:
        require(pay.get('game_uuid') == ['varchar(64)','YES','','NULL',''], 'unexpected game_uuid definition')
    allowed = ['smallint','tinyint unsigned'] + ([] if 'V029' in logged else ['tinyint'])
    require(pay['payment_type'][0] in allowed and pay['payment_type'][1:] == ['YES','','NULL',''], 'payment_type definition')
    for name, typ in [('order_id','varchar(45)'),('source_order_id','varchar(1000)'),('source','varchar(45)')]:
        require(pay[name][0] == typ and pay[name][3:] == ['NULL',''], name+' definition')
    check_optional(db,scripts['V010'][0], 'V010' in logged or (baseline and baseline >= 'V010'))
    check_fences(db,len(logged))
    # Explicit bootstrap authorization survives only a verified incomplete run on this UUID.
    resumable = exists(db,'aoz_bootstrap') and db.run('SELECT server_uuid FROM aoz_bootstrap') == [os.environ['AOZ_INSTANCE_UUID']]
    if fresh:
        require(not baseline and (resumable or (not logged and not history and not exists(db,'aoz_bootstrap'))),
                'fresh requires a new installation')
        for schema, name in [(GAME,'user_info'),(GAME,'payment_record'),(GAME,'payment_order'),(CROSS,'super_cycle_war'),
                             (CROSS,'super_cycle_war_realm'),(GAME,'user_open_fund_activity'),(GAME,'item_info'),
                             (GAME,'user_accl_task_act'),(GAME,'user_accl_line_data'),(GAME,'user_hotsale'),
                             (GAME,'alliance_boss_global_state'),(CROSS,'super_cycle_time')]:
            db.check(f'NOT EXISTS(SELECT 1 FROM {schema}.{name})','nonempty '+name)
        if not resumable:
            for name in ('activity','activity_data','activity_server','activity_type_weight','server_loop_open_time'):
                db.check(f'NOT EXISTS(SELECT 1 FROM {ACT}.{name})','fresh conflicts with '+name)
    else:
        require(not resumable,'incomplete bootstrap: verify before resuming')
    if 'V028' not in logged:
        check_cycle(db)
        pending = " OR ".join(f"(w.{stage}_et>0 AND COALESCE(r.{stage}_reward,0)=0)"
                              for stage in ('power','recruit','farm','npc','kill','carnival1'))
        db.check(f"NOT EXISTS(SELECT 1 FROM {CROSS}.super_cycle_war_realm r LEFT JOIN {CROSS}.super_cycle_war w "
                 f"ON w.id=r.war_id WHERE w.id IS NULL OR COALESCE(r.total_reward,0)=0 OR {pending}) "
                 f"AND NOT EXISTS(SELECT 1 FROM {CROSS}.super_cycle_war w LEFT JOIN {CROSS}.super_cycle_war_realm r "
                 "ON w.id=r.war_id WHERE r.war_id IS NULL)", 'pending cycle settlement')
        for n in sorted(SEEDS):
            for aid, typ in re.findall(r'INSERT INTO seed_activity \(.*?\)\s*VALUES \((\d+), (\d+),', scripts['V%03d'%n][0]):
                if 'V%03d'%n not in logged:
                    db.check(f"NOT EXISTS(SELECT 1 FROM {ACT}.activity WHERE (id={aid} AND type<>{typ}) "
                             f"OR (type={typ} AND id<>{aid}))", 'period/type conflict '+aid)
                    if fresh:
                        db.check(f"NOT EXISTS(SELECT 1 FROM {ACT}.activity WHERE id={aid}) AND "
                                 f"NOT EXISTS(SELECT 1 FROM {ACT}.activity_server WHERE activity_id={aid} OR id={aid}) AND "
                                 f"NOT EXISTS(SELECT 1 FROM {ACT}.activity_data WHERE activity_id={aid})",'bootstrap collision '+aid)
    return resumable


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
        check_optional(db,sql,True)
    if n >= 29:
        check_fences(db,n)
    if n == 11:
        db.check("(SELECT COUNT(*) FROM information_schema.columns WHERE table_schema='doomsday_activity' "
                 "AND table_name='activity' AND column_name IN ('recommend','recommend_begin_time','recommend_end_time'))=3",
                 'incomplete V011 schema')
    if n in SEEDS and not baseline:
        db.check('@expected=@inserted', 'incomplete activity set')
    if not baseline:
        return
    if n == 11:
        db.check("EXISTS(SELECT 1 FROM doomsday_activity.server_loop_open_time WHERE server_id=1)",
                 'missing V011 server mapping')
    # V007 has no persistent schema delta. Verify its historical marker, never rewrite or infer player state.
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


def migrate(db, scripts, baseline, fresh):
    require(db.run('SELECT @@server_uuid,DATABASE()') == [os.environ['AOZ_INSTANCE_UUID'] + '\t' + GAME],
            'unexpected server UUID or database')
    db.check("GET_LOCK('aoz.doomsday_game1.migrations',30)=1", 'migration busy')
    db.run("SET SESSION sql_mode=CONCAT_WS(',',@@sql_mode,'STRICT_ALL_TABLES')")
    resume = preflight(db, scripts, fresh, baseline)
    db.run('SET @aoz_seed=' + ('1' if fresh else '0'))
    if fresh and not resume:
        db.run('CREATE TABLE aoz_bootstrap(server_uuid CHAR(36) PRIMARY KEY) ENGINE=InnoDB; INSERT INTO aoz_bootstrap VALUES (@@server_uuid)')
    db.run("""CREATE TABLE IF NOT EXISTS schema_migrations (
        version VARCHAR(32) PRIMARY KEY, description VARCHAR(255) NOT NULL,
        applied_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
        CREATE TABLE IF NOT EXISTS aoz_migration_log (
        version CHAR(4) PRIMARY KEY, checksum CHAR(64) NOT NULL, baseline BOOLEAN NOT NULL,
        applied_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP) ENGINE=InnoDB""")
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
            if int(v[1:]) in SEEDS:
                print('seed group',v,'not installed: already recorded')
            print('skip', v)
            continue
        print('apply', v, flush=True)
        if int(v[1:]) in SEEDS:
            for aid, typ in re.findall(r'INSERT INTO seed_activity \(.*?\)\s*VALUES \((\d+), (\d+),',sql):
                print('seed group', v, aid, typ, 'fresh bootstrap' if fresh else 'not installed: preserve operator state/withdrawals')
        # Only restartable schema operations precede the first INSERT. MySQL temporary
        # tables used by activity scripts do not implicitly commit.
        cut = re.search(r'^INSERT ', sql, re.M).start()
        require(not re.search(r'^(?:ALTER|TRUNCATE|COMMIT|(?:CREATE|DROP) (?!TEMPORARY TABLE))', sql[cut:], re.I | re.M),
                v + ' non-transactional operation after DML')
        db.run(sql[:cut] + '\nSTART TRANSACTION;\n' + sql[cut:])
        verify(db, int(v[1:]), sql)
        db.check(f"(SELECT COUNT(*) FROM schema_migrations WHERE version='{v}')=1", v + ' marker missing')
        finish = 'DELETE FROM aoz_bootstrap WHERE server_uuid=@@server_uuid;' if fresh and v == versions[-1] else ''
        db.run(f"INSERT INTO aoz_migration_log(version,checksum,baseline) VALUES ('{v}','{digest}',0);\n{finish}\nCOMMIT")


if __name__ == '__main__':
    parser = argparse.ArgumentParser()
    parser.add_argument('--baseline', metavar='VNNN', help='verify an independently confirmed historical prefix, then stop')
    parser.add_argument('--fresh',action='store_true',help='explicitly bootstrap a verified empty installation')
    args = parser.parse_args()
    scripts = plan()
    db = Session()
    try:
        migrate(db, scripts, args.baseline, args.fresh)
    except (OSError, subprocess.SubprocessError):
        sys.exit('migration I/O failed')
    finally:
        db.close()
