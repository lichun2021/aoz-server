"""Run as an unprivileged user inside a fresh network namespace (loopback only)."""
import argparse
from collections import Counter
import hashlib
import shutil
import socket
import os
from pathlib import Path
import re
import subprocess as sp
import tempfile
import time
import xml.etree.ElementTree as ET

HERE = Path(__file__).resolve().parent
ROOT = HERE.parents[2]
GAME = ROOT / 'services/game-server'
SCRIPT = ROOT / 'deploy/scripts/run_migrations.sh'
if not __debug__ or not os.getuid() or socket.if_nameindex() != [(1, 'lo')]:
    raise SystemExit('Require unprivileged isolated loopback namespace and enabled assertions')
assert not os.environ.get('MYSQL_PWD')
assert not os.environ.get('MYSQL_HOST')


def run_java(work, q, result):
    for key in [9100008,9100010,9100027,9100028,9100029]:
        xml=bytes.fromhex(q('select hex(xml_data) from doomsday_activity.activity_data where activity_id='+str(key)))
        (work/(str(key)+'.xml')).write_bytes(xml)
    q('INSERT INTO doomsday_game1.user_info(id) VALUES(70001)')
    cp = str(GAME/'target/classes')+':'+os.environ['TEST_CP']
    sp.run(['javac','-XDignore.symbol.file','-cp',cp,'-d',str(work),str(HERE/'OpeningTest.java'),str(HERE/'ActivityTipService.java'),str(HERE/'LocalSocket.java')],check=True)
    sp.run(['java','-ea','-cp',str(work)+':'+cp,'OpeningTest',str(GAME/'conf/params.xml'),result[3]],cwd=work,env=dict(os.environ,AOZ_ENVIRONMENT='sandbox'),check=True,timeout=60)


def run_case(stock, work, plain):
    data = work / 'data'
    sock = work / 'test.sock'
    pid = work / 'mysql.pid'
    opts = ['mysqld', '--no-defaults', '--datadir='+str(data), '--socket='+str(sock),
            '--pid-file='+str(pid), '--log-error='+str(work/'db.log'), '--skip-networking', '--mysqlx=0', '--skip-log-bin', '--secure-file-priv=NULL',
            '--innodb-buffer-pool-size=48M', '--default-authentication-plugin=mysql_native_password']
    sp.run(opts+['--initialize-insecure'], check=True)
    server = sp.Popen(opts)
    try:
        for _ in range(200):
            if pid.exists() and sock.is_socket():
                break
            assert server.poll() is None
            time.sleep(.1)
        assert int(pid.read_text()) == server.pid and sock.is_socket()
        env = dict(PATH='/usr/bin:/bin', HOME=str(work), DB_SOCKET=str(sock),
                   DB_USER='root', DB_NAME='doomsday_game1', LANG='C.UTF-8')

        def q(sql):
            return sp.check_output(['mysql','--no-defaults','--protocol=SOCKET','--socket='+str(sock),
                                    '--user=root','--default-character-set=utf8mb4','-BN'], input=sql,
                                   text=True, env=env).strip()

        result = q('SELECT @@datadir,@@socket,@@skip_networking,@@server_uuid,@@version').split('\t')
        assert result[:3] == [str(data)+'/', str(sock), '1']
        env['AOZ_INSTANCE_UUID'] = result[3]
        v10 = next((ROOT/'deploy/sql').glob('V010*')).read_text()
        env['AOZ_V010_DISABLED'] = ','.join(sorted({a+'.'+b for a,b in re.findall(
            r"^CALL aoz_add_col_if_missing\('(\w+)', '(\w+)'",v10,re.M) if a!='doomsday_game1'}))
        print('stock' if stock else 'new',result[4],time.strftime('%F %T'))
        ddl = 'CREATE DATABASE doomsday_game1; CREATE DATABASE doomsday_activity; CREATE DATABASE doomsday_cross_kingdom_war;'
        ddl += (HERE/'base.sql').read_text() + 'USE doomsday_game1;\n'
        for table in ['payment_order','payment_record','user_accl_line_data','user_accl_task_act','user_open_fund_activity','system_conf','item_info','user_hotsale']:
            ddl += re.search('CREATE TABLE \x60'+table+r'\x60 \(.*?\n\) ENGINE=.*?;', (GAME/'sql/create.sql').read_text(), re.S)[0]+'\n'
        # Legacy prefix used nullable owner/period keys.
        ddl = ddl.replace("user_id"+chr(96)+" bigint(20) NOT NULL DEFAULT '0'", "user_id"+chr(96)+" bigint(20) DEFAULT '0'")
        ddl = ddl.replace("activity_id"+chr(96)+" bigint(20) NOT NULL DEFAULT '0'", "activity_id"+chr(96)+" bigint(20) DEFAULT '0'")
        q(ddl+"""CREATE TABLE user_info(id bigint PRIMARY KEY,mojo int default 10000,stamina int default 100);
        CREATE TABLE kingdom_log(war_id bigint PRIMARY KEY);
        CREATE TABLE user_info_ext(id bigint PRIMARY KEY,tutorial_index int);
        CREATE TABLE user_mini_game(id bigint PRIMARY KEY,game_type int);""")
        if stock:
            q("""USE doomsday_game1;
            INSERT INTO user_info_ext VALUES(1,2),(2,0);
            INSERT INTO user_mini_game VALUES(1,0);
            INSERT INTO system_conf(name,int_value1) VALUES('is_city_war_open',0);
            INSERT INTO alliance_boss_global_state(start_time,end_time,reward_time,send_reward) VALUES(1,2,3,1);
            USE doomsday_cross_kingdom_war;
            INSERT INTO super_cycle_time VALUES(1,123,456);
            INSERT INTO super_cycle_war(id,week_start_time) VALUES(9100029,999);
            INSERT INTO super_cycle_war_realm(war_id,server_id,power_score,total_score,total_reward)
              VALUES(9100029,1,77,87654,1),(9100029,2,8,88,1),(9100029,3,9,99,1);
            USE doomsday_activity;
            INSERT INTO activity_type_weight VALUES(3075,'custom',7),(3035,'off',0);
            INSERT INTO server_loop_open_time VALUES(1,0);
            """ + ''.join(f"""INSERT INTO activity(id,type,name,begin_time,end_time,visible,status)
            VALUES({a},{typ},'edited',10,20,0,0);
            INSERT INTO activity_data VALUES({a},'<custom/>',0,0);
            INSERT INTO activity_server VALUES({a},{a},1,0),({a+1000},{a},2,1),({a+2000},{a},3,0);
            """ for a,typ in [(9100010,1055),(9100026,3059),(9100027,3035),(9100028,1032)]+[(i,9900) for i in range(9100030,9100100)]))

        def snapshot():
            tables = q("SELECT table_schema,table_name FROM information_schema.tables WHERE table_schema LIKE 'doomsday%'").splitlines()
            rows = Counter()
            for line in tables:
                schema, name = line.split('\t')
                cols='*'
                if name=='super_cycle_war':
                    # The two newly added, nullable snapshot columns cannot be populated retroactively.
                    cols=','.join(c.split('\t')[0] for c in q(f'SHOW COLUMNS FROM {schema}.{name}').splitlines()
                                  if not c.startswith('opening_'))
                for row in q(f'SELECT {cols} FROM {schema}.{name}').splitlines():
                    rows[schema,name,row]+=1
            return rows

        def digest(rows):
            return sum(rows.values()),hashlib.sha256(repr(sorted(rows.items())).encode()).hexdigest()

        def runner(*args, ok=True, settings=env):
            result = sp.run(['bash',str(SCRIPT),*args],env=settings,capture_output=True,text=True,timeout=80)
            print('runner',result.returncode,'apply',result.stdout.count('apply '),'skip',result.stdout.count('skip '),
                  result.stdout.splitlines()[-1:],result.stderr[-130:])
            assert (result.returncode==0)==ok and 'Traceback' not in result.stderr
            return result

        if args.java_only:
            runner('--fresh')
            run_java(work, q, result)
            return
        before = snapshot()
        temp = work / 'deploy'
        shutil.copytree(ROOT / 'deploy/scripts', temp / 'scripts')
        shutil.copytree(ROOT / 'deploy/sql', temp / 'sql')
        with next((temp / 'sql').glob('V028__*')).open('a') as changed:
            changed.write('-- modified')
        mismatch = sp.run(['bash', str(temp/'scripts/run_migrations.sh')], env=env, capture_output=True, text=True)
        assert mismatch.returncode != 0 and 'checksum mismatch' in mismatch.stderr
        print('changed script rejected')
        runner(ok=False,settings=dict(env,AOZ_INSTANCE_UUID='wrong'))
        runner(ok=False,settings=dict(env,DB_NAME='doomsday_activity'))
        assert before==snapshot()
        def reject(reason,*args,settings=env):
            result=runner(*args,ok=False,settings=settings)
            assert reason in result.stderr,(reason,result.stderr)
        if stock:
            reject('missing or non-InnoDB',settings=dict(env,AOZ_V010_DISABLED=''))
            reject("nonempty","--fresh")
            q("UPDATE doomsday_cross_kingdom_war.super_cycle_war_realm SET total_reward=0 WHERE server_id=1")
            reject('pending cycle')
            q("UPDATE doomsday_cross_kingdom_war.super_cycle_war_realm SET total_reward=1 WHERE server_id=1")
            q("UPDATE doomsday_activity.activity SET type=9990 WHERE id=9100010")
            reject('period/type conflict')
            q("UPDATE doomsday_activity.activity SET type=1055 WHERE id=9100010")
            q("INSERT INTO doomsday_activity.activity(id,type,name,begin_time,end_time,status) VALUES(9280000,1087,'other',1,2,1)")
            reject('period/type conflict')
            q("DELETE FROM doomsday_activity.activity WHERE id=9280000")
            assert snapshot()==before
            if not plain:
                # Construct a pre-ledger V001..007 prefix from actual DDL and omit the historical V001 marker.
                def read_sql(n):
                    return next((ROOT/'deploy/sql').glob('V%03d__*'%n)).read_text()
                q('USE doomsday_game1;\n'+read_sql(1).split('INSERT IGNORE INTO schema_migrations')[0])
                for version in range(2,8):
                    q('USE doomsday_game1;\n'+read_sql(version))
                reject('legacy or inconsistent')
                runner('--baseline','V007')
                assert q('SELECT game_type FROM doomsday_game1.user_mini_game')=='0'
                assert q('SELECT count(*) FROM doomsday_game1.aoz_migration_log WHERE baseline=1')=='7'
                print('legacy prefix V007 adopted; zero minigame state preserved')
            applied=runner()
            assert 'seed group V028 9100029 1087 not installed' in applied.stdout
            for reason in applied.stdout.splitlines():
                if reason.startswith('seed group'):print(reason)
            print('stock groups skipped',applied.stdout.count('not installed: preserve'))
            assert q("SELECT count(*) FROM doomsday_activity.activity WHERE id IN(9100029,9100008)")== '0'
            after=snapshot()
            assert before<=after
            runner()
            assert after==snapshot()
            assert q('SELECT count(*) FROM doomsday_cross_kingdom_war.super_cycle_war WHERE opening_config IS NOT NULL OR opening_activity_id IS NOT NULL')=='0'
            print('stock protected',digest(before),digest(before & after),digest(after))
            return

        for table in ('payment_record','kingdom_log'):
            q(f"RENAME TABLE doomsday_game1.{table} TO doomsday_game1.missing")
            reject('missing or non-InnoDB')
            q(f"RENAME TABLE doomsday_game1.missing TO doomsday_game1.{table}")
        q("ALTER TABLE doomsday_game1.payment_order ADD game_uuid VARCHAR(5) DEFAULT ''")
        reject('game_uuid')
        q("ALTER TABLE doomsday_game1.payment_order DROP COLUMN game_uuid")
        reject('missing or non-InnoDB',settings=dict(env,AOZ_V010_DISABLED=''))
        q("USE doomsday_activity; CREATE TABLE push_notify(id bigint primary key,name varchar(50),begin_time bigint,end_time bigint);"
          "CREATE TABLE broadcast_mail(id bigint primary key,mail_type int,send_time int,title bigint,content bigint)")
        env['AOZ_V010_DISABLED']=','.join(x for x in env['AOZ_V010_DISABLED'].split(',') if not x.startswith('doomsday_activity.'))
        q("ALTER TABLE doomsday_activity.push_notify ADD target_country VARCHAR(3)")
        reject("V010 column mismatch")
        q("ALTER TABLE doomsday_activity.push_notify DROP target_country")
        q("CREATE PROCEDURE doomsday_game1.aoz_add_col_if_missing() SELECT 1")
        reject('occupied')
        q("DROP PROCEDURE doomsday_game1.aoz_add_col_if_missing")
        for name,key in [('user_accl_task_act','act_id'),('user_accl_line_data','act_id'),('user_open_fund_activity','activity_id')]:
            q(f"INSERT INTO doomsday_game1.{name}(user_id,{key}) VALUES(1,2),(1,2)")
            reject('duplicate key')
            assert q(f"SELECT count(*) FROM doomsday_game1.{name}")=='2'
            q(f"DELETE FROM doomsday_game1.{name}")
        q("INSERT INTO doomsday_game1.user_open_fund_activity(user_id,activity_id) VALUES(NULL,1),(2,NULL)")
        reject('null key')
        q("DELETE FROM doomsday_game1.user_open_fund_activity")
        assert not q("SHOW TABLES FROM doomsday_game1 LIKE 'schema_migrations'")
        before=snapshot()
        if plain:
            assert runner('--fresh').stdout.count('apply ')==30
            after=snapshot()
            assert before <= after
            assert runner().stdout.count('skip ')==30
            final=snapshot()
            assert after==final
            print('uninterrupted',digest(before),digest(before & final),digest(after),digest(final))
            return
        q("""CREATE TRIGGER doomsday_activity.fail11 BEFORE INSERT ON doomsday_activity.activity_server
        FOR EACH ROW SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT='interrupted';""")
        reject("1644","--fresh")
        assert q("SELECT count(*) FROM doomsday_game1.schema_migrations WHERE version='V011'")=='0'
        assert q('SELECT count(*) FROM doomsday_activity.activity_type_weight')==('2' if stock else '0')
        q('DROP TRIGGER doomsday_activity.fail11')
        for version in ('V016','V028'):
            q(f"""USE doomsday_game1;
            DELIMITER //
            CREATE TRIGGER stop_version BEFORE INSERT ON schema_migrations FOR EACH ROW
            BEGIN
              IF NEW.version='{version}' THEN SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT='interrupt'; END IF;
            END //
            DELIMITER ;
            """)
            reject("1644","--fresh")
            assert q(f"SELECT count(*) FROM doomsday_game1.schema_migrations WHERE version='{version}'")=='0'
            assert q(f"SELECT count(*) FROM doomsday_game1.aoz_migration_log WHERE version='{version}'")=='0'
            if not stock:
                aid=9100026 if version=='V016' else 9100027
                assert q(f"SELECT count(*) FROM doomsday_activity.activity WHERE id={aid}")=='0'
            assert before <= snapshot()
            q('DROP TRIGGER doomsday_game1.stop_version')
        assert runner('--fresh').stdout.count('apply ')==3
        after = snapshot()
        print('protected',digest(before),digest(before & after),'all',digest(after))
        assert before <= after
        # No extra rows in runtime tables: the migration cannot schedule or settle a war.
        runtime = lambda data: Counter({r:n for r,n in data.items() if r[1].startswith(('super_cycle_', 'alliance_boss_'))})
        assert runtime(before) == runtime(after)
        print('runtime identical', digest(runtime(after)))
        runner()
        assert snapshot()==after
        assert q('SELECT count(*) FROM doomsday_game1.aoz_migration_log')=='30'
        for v in [11,16,28]:
            q('USE doomsday_game1;\n'+next((ROOT/'deploy/sql').glob('V%03d__*'%v)).read_text())
        final=snapshot()
        print('second and direct SQL replay',digest(final))
        assert final==after
        assert q('SELECT count(*) FROM doomsday_activity.activity')=='29'
        for key in [9100008,9100010,9100027,9100028,9100029]:
            xml=bytes.fromhex(q('select hex(xml_data) from doomsday_activity.activity_data where activity_id='+str(key)))
            ET.fromstring(xml)
            (work/(str(key)+'.xml')).write_bytes(xml)
        def alter(sql):
            q('USE doomsday_game1;'+sql)
        for table,key in [('user_accl_line_data','act_id'),('user_accl_task_act','act_id'),('user_open_fund_activity','activity_id')]:
            alter(f'ALTER TABLE {table} DROP KEY uq_opening_period, ADD UNIQUE uq_opening_period(user_id,{key},id)')
            reject('unique key mismatch')
            alter(f'ALTER TABLE {table} DROP KEY uq_opening_period, ADD UNIQUE uq_opening_period(user_id,{key})')
            runner()
        alter("RENAME TABLE opening_event_claim TO hidden_claim")
        reject('missing or non-InnoDB')
        alter("RENAME TABLE hidden_claim TO opening_event_claim")
        alter("ALTER TABLE opening_event_claim DROP PRIMARY KEY,ADD z INT NOT NULL,ADD PRIMARY KEY(user_id,activity_id,reward_kind,tier,z)")
        reject('columns/unique')
        alter("ALTER TABLE opening_event_claim DROP PRIMARY KEY,DROP z,ADD PRIMARY KEY(user_id,activity_id,reward_kind,tier)")
        alter("ALTER TABLE opening_event_order DROP KEY paid_once, ADD UNIQUE paid_once(user_id,activity_id,settled,gid)")
        reject('columns/unique')
        for kind,err in [('TINYINT NULL','settled'),('TINYINT AS (IF(paid_at IS NULL,NULL,1)) VIRTUAL','settled'),
                         ('TINYINT AS (IF(paid_at IS NULL,NULL,2)) STORED','expression')]:
            alter(f"ALTER TABLE opening_event_order DROP KEY paid_once,DROP settled,ADD settled {kind},ADD UNIQUE paid_once(user_id,activity_id,settled)")
            reject(err)
        alter("ALTER TABLE opening_event_order DROP KEY paid_once,DROP settled,ADD settled TINYINT AS (IF(paid_at IS NULL,NULL,1)) STORED,ADD UNIQUE paid_once(user_id,activity_id,settled)")
        alter("INSERT INTO user_mini_game VALUES (11,0)")
        runner()
        q("UPDATE doomsday_game1.aoz_migration_log SET checksum='bad' WHERE version='V028'")
        runner(ok=False)
        q("""USE doomsday_game1; DELETE FROM aoz_migration_log;
        DELETE FROM schema_migrations WHERE version IN ('V001','V028','V029','V030');""")
        assert "legacy or inconsistent" in runner(ok=False).stderr
        q("RENAME TABLE doomsday_game1.user_superhuman TO doomsday_game1.incomplete")
        runner('--baseline','V028',ok=False)
        assert not q("SELECT * FROM doomsday_game1.aoz_migration_log")
        q("RENAME TABLE doomsday_game1.incomplete TO doomsday_game1.user_superhuman")
        q("UPDATE doomsday_activity.activity SET type=9990 WHERE id=9100029")
        reject('period/type conflict','--baseline','V028')
        assert not q("SELECT * FROM doomsday_game1.aoz_migration_log")
        q("UPDATE doomsday_activity.activity SET type=1087 WHERE id=9100029")
        row="doomsday_activity.activity_data"
        xml=(work/'9100029.xml').read_bytes()
        for broken,msg in [(xml.replace(b'<match/>',b'<match><item/></match>'),'fixed matches'),
                           (xml.replace(b'<group_id>400</group_id><id>2',b'<group_id>400</group_id><id>9'),'incomplete group')]:
            alter(f"UPDATE {row} SET xml_data=0x{broken.hex()} WHERE activity_id=9100029")
            reject(msg,'--baseline','V028')
        alter(f"UPDATE {row} SET xml_data=0x{xml.hex()} WHERE activity_id=9100029")
        runner('--baseline','V028')
        assert q('SELECT game_type FROM doomsday_game1.user_mini_game')=='0'
        jobs=[sp.Popen(['bash',str(SCRIPT)],env=env,stdout=sp.PIPE,text=True) for _ in range(2)]
        counts=[j.communicate(timeout=80)[0].count('apply ') for j in jobs]
        assert sorted(counts)==[0,2] and all(j.returncode==0 for j in jobs)
        print('concurrent applies',counts)
        audit=(ROOT/'deploy/scripts/reconcile_opening.sql').read_text()
        alter("INSERT INTO user_first_purchase_kaidi VALUES(951,1,1,3,1); INSERT INTO payment_order(user_id,gid,payment_type) VALUES(951,10001,133)")
        snap=snapshot()
        legacy_audit=(ROOT/'deploy/scripts/reconcile_preledger.sql').read_text()
        assert 'review-unbound-flag' in q('USE doomsday_game1;'+legacy_audit)
        resultset=q('USE doomsday_game1;'+audit)
        assert 'review-unverified-flag' in resultset and 'review-unbound' in resultset and snapshot()==snap
        alter("DELETE FROM user_first_purchase_kaidi WHERE user_id=951; DELETE FROM payment_order WHERE user_id=951")
        print("read-only audit identical",digest(snap))
        if not args.no_java:
            run_java(work, q, result)
    finally:
        server.terminate()
        assert server.wait(timeout=40)==0


parser=argparse.ArgumentParser()
parser.add_argument('--plain',action='store_true',help='two complete uninterrupted migration passes only')
parser.add_argument('--no-java',action='store_true')
parser.add_argument('--java-only',action='store_true')
args=parser.parse_args()
for stock in ((False,) if args.java_only else (False, True)):
    with tempfile.TemporaryDirectory(dir='/tmp') as d:
        run_case(stock, Path(d), args.plain)
