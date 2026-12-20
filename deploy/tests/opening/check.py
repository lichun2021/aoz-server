"""Run as an unprivileged user inside a fresh network namespace (loopback only)."""
import argparse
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


def run_case(stock, work, plain):
    data = work / 'data'
    sock = work / 'mysql.sock'
    pid = work / 'mysql.pid'
    opts = ['mysqld', '--no-defaults', '--datadir='+str(data), '--socket='+str(sock),
            '--pid-file='+str(pid), '--log-error='+str(work/'db.log'), '--bind-address=127.0.0.1',
            '--port=33917', '--mysqlx=0', '--skip-log-bin', '--secure-file-priv=NULL',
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

        result = q('SELECT @@datadir,@@socket,@@port,@@server_uuid,@@version').split('\t')
        assert result[:3] == [str(data)+'/', str(sock), '33917']
        env['AOZ_INSTANCE_UUID'] = result[3]
        print('stock' if stock else 'new',result[4],time.strftime('%F %T'))
        ddl = 'CREATE DATABASE doomsday_game1; CREATE DATABASE doomsday_activity; CREATE DATABASE doomsday_cross_kingdom_war;'
        ddl += (HERE/'base.sql').read_text() + 'USE doomsday_game1;\n'
        for table in ['payment_order','payment_record','user_accl_line_data','user_accl_task_act','user_open_fund_activity','system_conf']:
            ddl += re.search('CREATE TABLE \x60'+table+r'\x60 \(.*?\n\) ENGINE=.*?;', (GAME/'sql/create.sql').read_text(), re.S)[0]+'\n'
        q(ddl+"""CREATE TABLE kingdom_log(id bigint PRIMARY KEY);
        CREATE TABLE user_info_ext(id bigint PRIMARY KEY,tutorial_index int);
        CREATE TABLE user_mini_game(id bigint PRIMARY KEY,game_type int);""")
        if stock:
            q("""USE doomsday_game1;
            INSERT INTO user_info_ext VALUES(1,2),(2,0);
            INSERT INTO user_mini_game VALUES(1,7);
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
            """ for a,typ in [(9100008,9990),(9100010,1055),(9100026,3059),(9100027,3035),(9100028,1032),(9100029,1087)]+[(i,9900) for i in range(9100030,9100100)]))

        def snapshot():
            tables = q("SELECT table_schema,table_name FROM information_schema.tables WHERE table_schema LIKE 'doomsday%'").splitlines()
            rows = set()
            for line in tables:
                schema, name = line.split('\t')
                for row in q(f'SELECT * FROM {schema}.{name}').splitlines():
                    rows.add((schema,name,row))
            return rows

        def digest(rows):
            return len(rows),hashlib.sha256(repr(sorted(rows)).encode()).hexdigest()

        def runner(*args, ok=True, settings=env):
            result = sp.run(['bash',str(SCRIPT),*args],env=settings,capture_output=True,text=True,timeout=80)
            print('runner',result.returncode,'apply',result.stdout.count('apply '),'skip',result.stdout.count('skip '),
                  result.stdout.splitlines()[-1:],result.stderr[-130:])
            assert (result.returncode==0)==ok and 'Traceback' not in result.stderr
            return result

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
        if plain:
            assert runner().stdout.count('apply ')==29
            after=snapshot()
            assert before <= after
            assert runner().stdout.count('skip ')==29
            final=snapshot()
            assert after==final
            print('uninterrupted',digest(before),digest(before & final),digest(after),digest(final))
            return
        q("""CREATE TRIGGER doomsday_activity.fail11 BEFORE INSERT ON doomsday_activity.activity_server
        FOR EACH ROW SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT='interrupted';""")
        runner(ok=False)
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
            assert "1644" in runner(ok=False).stderr
            assert q(f"SELECT count(*) FROM doomsday_game1.schema_migrations WHERE version='{version}'")=='0'
            assert q(f"SELECT count(*) FROM doomsday_game1.aoz_migration_log WHERE version='{version}'")=='0'
            if not stock:
                aid=9100026 if version=='V016' else 9100027
                assert q(f"SELECT count(*) FROM doomsday_activity.activity WHERE id={aid}")=='0'
            assert before <= snapshot()
            q('DROP TRIGGER doomsday_game1.stop_version')
        # Existing duplicate profiles must stop DDL, never be silently deduplicated.
        q("INSERT INTO doomsday_game1.user_accl_task_act(user_id,act_id) VALUES(10,90),(10,90)")
        assert '1062' in runner(ok=False).stderr
        assert q("SELECT count(*) FROM doomsday_game1.user_accl_task_act WHERE user_id=10")=='2'
        assert q("SELECT count(*) FROM doomsday_game1.schema_migrations WHERE version='V029'")=='0'
        q("DELETE FROM doomsday_game1.user_accl_task_act WHERE user_id=10")
        jobs=[sp.Popen(['bash',str(SCRIPT)],env=env,stdout=sp.PIPE,text=True) for _ in range(2)]
        counts=[j.communicate(timeout=80)[0].count('apply ') for j in jobs]
        assert sorted(counts)==[0,1] and all(j.returncode==0 for j in jobs)
        print('concurrent retry applies',counts)
        after = snapshot()
        print('protected',digest(before),digest(before & after),'all',digest(after))
        assert before <= after
        # No extra rows in runtime tables: the migration cannot schedule or settle a war.
        runtime = lambda data: {r for r in data if r[1].startswith(('super_cycle_', 'alliance_boss_'))}
        assert runtime(before) == runtime(after)
        print('runtime identical', digest(runtime(after)))
        runner()
        assert snapshot()==after
        assert q('SELECT count(*) FROM doomsday_game1.aoz_migration_log')=='29'
        for v in [11,16,28]:
            q('USE doomsday_game1;\n'+next((ROOT/'deploy/sql').glob('V%03d__*'%v)).read_text())
        final=snapshot()
        print('second and direct SQL replay',digest(final))
        assert final==after
        if stock:
            return
        assert q('SELECT count(*) FROM doomsday_activity.activity')=='29'
        for key in [9100008,9100010,9100027,9100028,9100029]:
            xml=bytes.fromhex(q('select hex(xml_data) from doomsday_activity.activity_data where activity_id='+str(key)))
            ET.fromstring(xml)
            (work/(str(key)+'.xml')).write_bytes(xml)
        q("UPDATE doomsday_game1.aoz_migration_log SET checksum='bad' WHERE version='V028'")
        runner(ok=False)
        q("""USE doomsday_game1; DELETE FROM aoz_migration_log;
        DELETE FROM schema_migrations WHERE version IN ('V001','V028','V029');""")
        assert "legacy or inconsistent" in runner(ok=False).stderr
        q("RENAME TABLE doomsday_game1.user_superhuman TO doomsday_game1.incomplete")
        runner('--baseline','V028',ok=False)
        assert not q("SELECT * FROM doomsday_game1.aoz_migration_log")
        q("RENAME TABLE doomsday_game1.incomplete TO doomsday_game1.user_superhuman")
        q("UPDATE doomsday_activity.activity SET type=9990 WHERE id=9100029")
        assert 'verify activity 9100029' in runner('--baseline','V028',ok=False).stderr
        assert not q("SELECT * FROM doomsday_game1.aoz_migration_log")
        q("UPDATE doomsday_activity.activity SET type=1087 WHERE id=9100029")
        runner('--baseline','V028')
        jobs=[sp.Popen(['bash',str(SCRIPT)],env=env,stdout=sp.PIPE,text=True) for _ in range(2)]
        counts=[j.communicate(timeout=80)[0].count('apply ') for j in jobs]
        assert sorted(counts)==[0,1] and all(j.returncode==0 for j in jobs)
        print('concurrent applies',counts)
        if not stock:
            cp = str(GAME/'target/classes')+':'+os.environ['TEST_CP']
            sp.run(['javac','-XDignore.symbol.file','-cp',cp,'-d',str(work),str(HERE/'OpeningTest.java'),str(HERE/'ActivityTipService.java')],check=True)
            sp.run(['java','-ea','-cp',str(work)+':'+cp,'OpeningTest',str(GAME/'conf/params.xml'),result[3]],cwd=work,env=dict(os.environ,AOZ_ENVIRONMENT='sandbox'),check=True,timeout=60)
    finally:
        server.terminate()
        assert server.wait(timeout=40)==0


parser=argparse.ArgumentParser()
parser.add_argument('--plain',action='store_true',help='two complete uninterrupted migration passes only')
args=parser.parse_args()
for stock in (False, True):
    with tempfile.TemporaryDirectory(dir='/tmp') as d:
        run_case(stock, Path(d), args.plain)
