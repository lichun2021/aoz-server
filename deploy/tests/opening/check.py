"""Use a private Windows named pipe or an unprivileged loopback-only Unix namespace."""
import argparse
import sys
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
SCRIPT = ROOT / 'deploy/scripts/migrations.py'
if not __debug__ or (os.name != 'nt' and (not os.getuid() or socket.if_nameindex() != [(1, 'lo')])):
    raise SystemExit('Require unprivileged isolated loopback namespace and enabled assertions')
assert not os.environ.get('MYSQL_PWD')
assert not os.environ.get('MYSQL_HOST')


def run_java(work, q, result):
    for key in [9100008,9100010,9100027,9100028,9100029]:
        xml=bytes.fromhex(q('select hex(xml_data) from doomsday_activity.activity_data where activity_id='+str(key)))
        (work/(str(key)+'.xml')).write_bytes(xml)
    q("""USE doomsday_game1;
    CREATE TABLE receipts(gid INT,qty INT);
    CREATE TABLE barrier(day_no INT);
    INSERT INTO user_info(id,name,language,stamina,mojo,free_mojo,create_time,server_id,login_channel,register_channel,device_id,device_model)
    VALUES(70001,'test',1,100,6000,4000,UNIX_TIMESTAMP()-3600,1,'camel_google','camel_google','test-device','test-model');
    CREATE DATABASE doomsday_payment;
    USE doomsday_payment;
    """+re.search(r'CREATE TABLE \x60success_record\x60 \(.*?\n\) ENGINE=.*?;',
        (ROOT/'services/payment-server/sql/create.sql').read_text(),re.S)[0]+"""
    CREATE TABLE success_record_flame(user_id BIGINT,payment_channel VARCHAR(45),user_channel VARCHAR(45),
        source_order_id VARCHAR(1000),create_time BIGINT,record_flame INT,record_free_flame INT,record_gm_flame INT,
        user_flame INT,user_free_flame INT,user_gm_flame INT,amount_new FLOAT,server_id INT,gid INT,game_order_id VARCHAR(45));
    CREATE TABLE google_voided_purchase(purchase_token VARCHAR(120),voided_time BIGINT);
    CREATE TABLE google_purchase_info(game_order_id VARCHAR(45),purchase_token VARCHAR(120));
    USE doomsday_activity;
    CREATE TABLE user_bind_giftcard(user_id BIGINT PRIMARY KEY, device_id VARCHAR(100), active_time INT, cash FLOAT,
        balance FLOAT, cumulative_consume FLOAT,group_id BIGINT);
    INSERT INTO user_bind_giftcard VALUES(70001,'test-device',UNIX_TIMESTAMP(),20,20,0,1);
    CREATE TABLE server_loop_close_time(server_id INT PRIMARY KEY,close_time BIGINT);
    CREATE TABLE welfares(id INT PRIMARY KEY);
    USE doomsday_cross_kingdom_war;
    CREATE TABLE super_cycle_war_user(id BIGINT PRIMARY KEY AUTO_INCREMENT,war_id BIGINT,user_id BIGINT,server_id INT,
        power_score BIGINT, recruit_score BIGINT,farm_score BIGINT,npc_score BIGINT,kill_score BIGINT,
        total_score BIGINT,user_name VARCHAR(100),carnival1_score BIGINT,
    """ + ','.join(f'{name}_box{i} TINYINT DEFAULT 0' for name in ['power','recruit','farm','npc','kill','carnival1'] for i in range(1,6))+""");
    CREATE TABLE super_cycle_war_alli(id BIGINT PRIMARY KEY AUTO_INCREMENT,war_id BIGINT,alliance_id BIGINT,server_id INT);
    """)
    cp=os.pathsep.join([os.environ['TEST_CP'],str(GAME/'target/classes')])
    opts=['-encoding','UTF-8','-XDignore.symbol.file','-cp',cp,'-d',str(work)]
    sp.run(['javac',*opts,*map(str,HERE.glob('*.java'))],check=True)
    env=dict(os.environ,AOZ_ENVIRONMENT='sandbox',AOZ_PAYMENT_MODE='standalone',OPENING_PIPE=result[1],OPENING_UUID=result[3])
    cmd=['java','-ea','-Dfile.encoding=UTF-8','-cp',str(work)+os.pathsep+cp,'OpeningTest',str(GAME/'conf/params.xml'),result[3]]
    run=sp.run(cmd,cwd=work,env=env,timeout=240)
    assert run.returncode==0,run.returncode
    audit=q("USE doomsday_game1;"+(ROOT/'deploy/scripts/reconcile_opening.sql').read_text())
    assert '70001\t1\t1\tsandbox-local' in audit and '70004\t9100028\t134219108\t4\tsandbox-local' in audit
    assert 'review-legacy-token' in audit and '75011\t9100028\t134219108\t4\treview-ambiguous' in audit
    print("readback 3100/1032 local sandbox classified separately; previous -3 quarantined")
    # No external provider calls. This process can only test the internal protocol in memory.
    cmd[-2]='protocol'
    protocol_env=dict(env,AOZ_ENVIRONMENT='offline-protocol',AOZ_PAYMENT_MODE='external')
    assert sp.run(cmd,cwd=work,env=protocol_env,timeout=75).returncode==0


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
                                   text=True, env=env).removesuffix('\n')

        result = q('SELECT @@datadir,@@socket,@@skip_networking,@@server_uuid,@@version').split('\t')
        assert result[:3] == [str(data)+'/', str(sock), '1']
        env['AOZ_INSTANCE_UUID'] = result[3]
        suite(stock, work, plain, q, env, result)
    finally:
        server.terminate()
        assert server.wait(timeout=40)==0


def suite(stock, work, plain, q, env, result):
    v10 = next((ROOT/'deploy/sql').glob('V010*')).read_text()
    env['AOZ_V010_DISABLED'] = ','.join(sorted({a+'.'+b for a,b in re.findall(
        r"^CALL aoz_add_col_if_missing\('(\w+)', '(\w+)'",v10,re.M) if a not in ('doomsday_game1','doomsday_activity')}))
    print('stock' if stock else 'new',result[4],time.strftime('%Y-%m-%d %H:%M:%S'))
    ddl = 'CREATE DATABASE doomsday_game1; CREATE DATABASE doomsday_activity; CREATE DATABASE doomsday_cross_kingdom_war;'
    ddl += (HERE/'base.sql').read_text() + 'USE doomsday_game1;\n'
    for table in ['user_flame_log','user_info','super_cycle_war_batch_operation','payment_order','payment_record','user_accl_line_data','user_accl_task_act','user_open_fund_activity','system_conf','item_info','user_hotsale']:
        ddl += re.search('CREATE TABLE \x60'+table+r'\x60 \(.*?\n\) ENGINE=.*?;', (GAME/'sql/create.sql').read_text(), re.S)[0]+'\n'
    # Legacy prefix used nullable owner/period keys.
    ddl = ddl.replace("user_id"+chr(96)+" bigint(20) NOT NULL DEFAULT '0'", "user_id"+chr(96)+" bigint(20) DEFAULT '0'")
    ddl = ddl.replace("activity_id"+chr(96)+" bigint(20) NOT NULL DEFAULT '0'", "activity_id"+chr(96)+" bigint(20) DEFAULT '0'")
    q(ddl+"""
    CREATE TABLE kingdom_log(war_id bigint PRIMARY KEY);
    CREATE TABLE user_info_ext(id bigint PRIMARY KEY,tutorial_index int);
    CREATE TABLE user_mini_game(id bigint PRIMARY KEY,game_type int);""")
    q("USE doomsday_activity; CREATE TABLE push_notify(id bigint primary key,name varchar(50),begin_time bigint,end_time bigint);"
      "CREATE TABLE broadcast_mail(id bigint primary key,mail_type int,send_time int,title bigint,content bigint)")
    env['AOZ_V010_DISABLED']=','.join(x for x in env['AOZ_V010_DISABLED'].split(',') if not x.startswith('doomsday_activity.'))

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
        tables={}
        for line in q("SELECT table_schema,table_name,column_name FROM information_schema.columns "
                      "WHERE table_schema LIKE 'doomsday%' ORDER BY table_schema,table_name,ordinal_position").splitlines():
            schema,name,col=line.split('\t')
            if not (name=='super_cycle_war' and col.startswith('opening_')):
                assert re.fullmatch(r'\w+',schema+name+col)
                tables.setdefault((schema,name),[]).append(col)
        selects=[]
        for (schema,name),cols in tables.items():
            expr=[f"IF(\x60{c}\x60 IS NULL,'N',CONCAT('V',HEX(CAST(\x60{c}\x60 AS BINARY))))" for c in cols]
            selects.append(f"SELECT '{schema}','{name}',{','.join(expr)} FROM {schema}.{name};")
        rows=Counter()
        for line in q('\n'.join(selects)).splitlines():
            schema,name,row=line.split('\t',2)
            rows[schema,name,row]+=1
        return rows
    def digest(rows):
        return sum(rows.values()),hashlib.sha256(repr(sorted(rows.items())).encode()).hexdigest()
    def runner(*args, ok=True, settings=env):
        result = sp.run([sys.executable,str(SCRIPT),*args],env=settings,capture_output=True,text=True,timeout=80)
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
    mismatch = sp.run([sys.executable, str(temp/'scripts/migrations.py')], env=env, capture_output=True, text=True)
    assert mismatch.returncode != 0 and 'checksum mismatch' in mismatch.stderr
    print('changed script rejected')
    runner(ok=False,settings=dict(env,AOZ_INSTANCE_UUID='wrong'))
    runner(ok=False,settings=dict(env,DB_NAME='doomsday_activity'))
    assert before==snapshot()
    def reject(reason,*args,settings=env):
        result=runner(*args,ok=False,settings=settings)
        assert reason in result.stderr,(reason,result.stderr)
    def writable(*mode):
        for name,col,typ in [('item_info','gid','INT'), ('item_info','count','INT'),
                             ('user_hotsale','bought_count','INT'), ('payment_record','type','INT'),
                             ('payment_record','source','VARCHAR(45)'),('user_accl_task_act','cur_stage','INT'),
                             ('user_accl_line_data','star_num','INT')]:
            q(f"USE doomsday_game1; RENAME TABLE {name} TO original_test_table; CREATE TABLE {name} LIKE original_test_table; "
              f"ALTER TABLE {name} MODIFY {col} {typ} GENERATED ALWAYS AS (1) STORED NOT NULL")
            reject(name+'.'+col+' type/writable',*mode)
            q(f"USE doomsday_game1; DROP TABLE {name}; RENAME TABLE original_test_table TO {name}")
        print('generated business fields blocked',mode or 'skip')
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
    reject("unrecognized disabled V010",settings=dict(env,AOZ_V010_DISABLED="doomsday_activity.push_notify"))
    for i,(priv,reason) in enumerate([('ALTER','missing migration privilege'),('UPDATE','missing migration privilege'),
                                      ('CREATE ROUTINE','missing routine privilege')]):
        user=f'limited{i}'
        privileges={'SELECT','INSERT','UPDATE','DELETE','CREATE','ALTER','CREATE TEMPORARY TABLES','CREATE ROUTINE','ALTER ROUTINE','EXECUTE'}
        q(f"CREATE USER '{user}'@'localhost'; GRANT {','.join(sorted(privileges-{priv}))} ON *.* TO '{user}'@'localhost'")
        reject(reason,settings=dict(env,DB_USER=user))
    assert snapshot()==before
    q("CREATE TABLE doomsday_game1.aoz_bootstrap(server_uuid CHAR(36) PRIMARY KEY)")
    for mode in [(),('--fresh',)]: reject('incomplete empty bootstrap',*mode)
    q("INSERT INTO doomsday_game1.aoz_bootstrap VALUES('other')")
    for mode in [(),('--fresh',)]: reject('invalid or incomplete bootstrap',*mode)
    reject("invalid or incomplete bootstrap","--recover-bootstrap")
    q("DROP TABLE doomsday_game1.aoz_bootstrap")
    reject("recovery requires bootstrap","--recover-bootstrap")
    ddl9=next((ROOT/'deploy/sql').glob('V009*')).read_text().split('INSERT IGNORE')[0]
    q("USE doomsday_game1;"+ddl9+"INSERT INTO user_first_purchase_kaidi VALUES(777,1,1,1,1)")
    reject("residual entitlement","--fresh")
    assert q("SELECT claimed_mask FROM doomsday_game1.user_first_purchase_kaidi")=='1'
    q("DROP TABLE doomsday_game1.user_first_purchase_kaidi")
    writable('--fresh')
    for table in ('payment_record','kingdom_log'):
        q(f"RENAME TABLE doomsday_game1.{table} TO doomsday_game1.missing")
        reject('missing or non-InnoDB')
        q(f"RENAME TABLE doomsday_game1.missing TO doomsday_game1.{table}")
    q("ALTER TABLE doomsday_game1.payment_order ADD game_uuid VARCHAR(5) DEFAULT ''")
    reject('game_uuid')
    q("ALTER TABLE doomsday_game1.payment_order DROP COLUMN game_uuid")
    reject('missing or non-InnoDB',settings=dict(env,AOZ_V010_DISABLED=''))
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
    for table,cols in [('item_info','user_id,gid,level'),('user_hotsale','user_id,gid,level,activity_id,item_id')]:
        vals='1,2,NULL' if table=='item_info' else '1,2,0,3,NULL'
        q(f"INSERT INTO doomsday_game1.{table}({cols}) VALUES({vals})")
        reject('null key')
        q(f"DELETE FROM doomsday_game1.{table}")
    q("CREATE TABLE doomsday_game1.bytes_probe(v VARBINARY(50)); INSERT INTO doomsday_game1.bytes_probe VALUES(NULL),('NULL'),(' x'),('x '),('x '),(0x000A)")
    sample=snapshot()
    assert len([k for k in sample if k[1]=='bytes_probe'])==5 and sum(n for k,n in sample.items() if k[1]=='bytes_probe')==6
    print('byte snapshot NULL, literal, trailing space, binary and multiplicity OK')
    q("ALTER TABLE doomsday_game1.item_info ADD UNIQUE KEY uq_item_stack(user_id,gid,level,((gid+1)))")
    reject('invalid key position','--fresh')
    q("ALTER TABLE doomsday_game1.item_info DROP KEY uq_item_stack")
    q("ALTER TABLE doomsday_game1.item_info MODIFY level INT NULL")
    q("INSERT INTO doomsday_game1.item_info(user_id,gid,level,count) VALUES(1,2,NULL,1)")
    reject('null key')
    q("DELETE FROM doomsday_game1.item_info")
    before=snapshot()
    if plain:
        assert runner('--fresh').stdout.count('apply ')==33
        after=snapshot()
        assert before <= after
        assert runner().stdout.count('skip ')==33
        final=snapshot()
        assert after==final
        print('uninterrupted',digest(before),digest(before & final),digest(after),digest(final))
        return
    q("""CREATE TRIGGER doomsday_activity.fail11 BEFORE INSERT ON doomsday_activity.activity_server
    FOR EACH ROW SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT='interrupted';""")
    q("CREATE TABLE doomsday_game1.aoz_bootstrap(server_uuid CHAR(36) PRIMARY KEY) ENGINE=InnoDB AS SELECT @@server_uuid AS server_uuid")
    for mode in [(),('--fresh',)]: reject('invalid or incomplete bootstrap',*mode)
    reject("1644","--recover-bootstrap")
    assert q("SELECT description LIKE 'recovered-before-V001 %' FROM doomsday_game1.schema_migrations WHERE version='V001'")=='1'
    reject("recovery requires bootstrap","--recover-bootstrap")
    print("verified pre-V001 recovery audited and non-repeatable")
    assert q("SELECT count(*) FROM doomsday_game1.schema_migrations WHERE version='V011'")=='0'
    assert q('SELECT count(*) FROM doomsday_activity.activity_type_weight')==('2' if stock else '0')
    # V009 exists but there is no V031 ledger at this point.
    q('USE doomsday_game1;'+(ROOT/'deploy/scripts/reconcile_preledger.sql').read_text())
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
    assert runner('--fresh').stdout.count('apply ')==6
    after = snapshot()
    print('protected',digest(before),digest(before & after),'all',digest(after))
    assert before <= after
    # No extra rows in runtime tables: the migration cannot schedule or settle a war.
    runtime = lambda data: Counter({r:n for r,n in data.items() if r[1].startswith(('super_cycle_', 'alliance_boss_'))})
    assert runtime(before) == runtime(after)
    print('runtime identical', digest(runtime(after)))
    runner()
    assert snapshot()==after
    assert q('SELECT count(*) FROM doomsday_game1.aoz_migration_log')=='33'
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
    writable()
    def alter(sql):
        q('USE doomsday_game1;'+sql)
    for table,key in [('user_accl_line_data','act_id'),('user_accl_task_act','act_id'),('user_open_fund_activity','activity_id')]:
        alter(f'ALTER TABLE {table} DROP KEY uq_opening_period, ADD UNIQUE uq_opening_period(user_id,{key},id)')
        reject('unique key mismatch')
        alter(f'ALTER TABLE {table} DROP KEY uq_opening_period, ADD UNIQUE uq_opening_period(user_id,{key})')
        runner()
    current=(work/'9100029.xml').read_bytes()
    historical=current.replace(b'<user_max_level>41',b'<user_max_level>40')
    wars='doomsday_cross_kingdom_war.super_cycle_war'
    for key,document in [(2001,historical),(2002,current),(2003,b'<bad/>'),(2004,current)]:
        alter(f"INSERT INTO {wars}(id,week_start_time,opening_activity_id,opening_config) VALUES({key},1,9100029,0x{document.hex()})")
        if key!=2004:
            alter(f"INSERT INTO {wars}_realm(war_id,server_id) VALUES({key},1)")
    captured=snapshot()
    logs=runner().stdout
    assert logs.count('review historical cycle')==2 and 'cycle 2003' in logs and 'cycle 2004' in logs
    assert snapshot()==captured
    print('historical upper 40/41 accepted, bad XML and no realm reviewed, no mutation')
    alter(f"DELETE FROM {wars}_realm WHERE war_id BETWEEN 2001 AND 2004; DELETE FROM {wars} WHERE id BETWEEN 2001 AND 2004")
    alter("ALTER TABLE item_info DROP INDEX uq_item_stack, ADD UNIQUE KEY uq_item_stack(user_id,gid,level,((gid+1)))")
    reject('invalid key position')
    alter("ALTER TABLE item_info DROP INDEX uq_item_stack, ADD UNIQUE KEY uq_item_stack(user_id,gid,level)")
    alter("ALTER TABLE doomsday_cross_kingdom_war.super_cycle_war DROP opening_config,ADD opening_config MEDIUMTEXT AS ('x') VIRTUAL")
    reject("incompatible war binding")
    alter("ALTER TABLE doomsday_cross_kingdom_war.super_cycle_war DROP opening_config,ADD opening_config MEDIUMTEXT NULL")
    alter("RENAME TABLE user_first_purchase_kaidi TO hidden_v009")
    reject('missing or non-InnoDB')
    alter("RENAME TABLE hidden_v009 TO user_first_purchase_kaidi")
    alter("RENAME TABLE opening_event_claim TO hidden_claim")
    reject('missing or non-InnoDB')
    alter("RENAME TABLE hidden_claim TO opening_event_claim")
    alter("RENAME TABLE opening_settlement_delivery TO hidden_delivery")
    reject('missing or non-InnoDB')
    alter("RENAME TABLE hidden_delivery TO opening_settlement_delivery")
    alter("ALTER TABLE opening_settlement_delivery DROP PRIMARY KEY,ADD z INT NOT NULL,ADD PRIMARY KEY(activity_type,period_id,recipient_id,reward_kind,tier,z)")
    reject('columns/unique')
    alter("ALTER TABLE opening_settlement_delivery DROP PRIMARY KEY,DROP z,ADD PRIMARY KEY(activity_type,period_id,recipient_id,reward_kind,tier)")
    alter("RENAME TABLE opening_settlement_stage TO hidden_stage")
    reject('missing or non-InnoDB')
    alter("RENAME TABLE hidden_stage TO opening_settlement_stage")
    alter("ALTER TABLE opening_settlement_stage MODIFY game_committed TINYINT NULL")
    reject('opening_settlement_stage.game_committed')
    alter("ALTER TABLE opening_settlement_stage MODIFY game_committed TINYINT NOT NULL DEFAULT 0")
    alter("RENAME TABLE doomsday_cross_kingdom_war.opening_cycle_batch_applied TO doomsday_cross_kingdom_war.hidden_cycle_batch")
    reject('missing or non-InnoDB')
    alter("RENAME TABLE doomsday_cross_kingdom_war.hidden_cycle_batch TO doomsday_cross_kingdom_war.opening_cycle_batch_applied")
    alter("ALTER TABLE doomsday_cross_kingdom_war.opening_cycle_batch_applied DROP PRIMARY KEY, ADD PRIMARY KEY(war_id,batch_key,server_id)")
    reject('invalid cycle batch key')
    alter("ALTER TABLE doomsday_cross_kingdom_war.opening_cycle_batch_applied DROP PRIMARY KEY, ADD PRIMARY KEY(war_id,batch_key)")
    alter("ALTER TABLE doomsday_cross_kingdom_war.opening_cycle_batch_applied MODIFY unlocked_mask INT NULL")
    reject('invalid cycle batch columns')
    alter("ALTER TABLE doomsday_cross_kingdom_war.opening_cycle_batch_applied MODIFY unlocked_mask INT NOT NULL DEFAULT 0")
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
    old = (ROOT/'deploy/scripts/f01.sha256').read_text().splitlines()
    for entry in old:
        digest_old,name=entry.split()
        alter(f"UPDATE aoz_migration_log SET checksum='{digest_old}' WHERE version='{name[:4]}'")
    pinned=snapshot()
    reject("recorded checksum mismatch")
    assert "verified historical checksum" in runner("--adopt-f01").stdout and pinned==snapshot()
    print("historical f01 checksum preserved",digest(pinned))
    q("UPDATE doomsday_game1.aoz_migration_log SET checksum='bad' WHERE version='V028'")
    reject('unrecognized historical prefix','--adopt-f01')
    runner(ok=False)
    q("""USE doomsday_game1; DROP TABLE aoz_bootstrap; DELETE FROM aoz_migration_log;
    DELETE FROM schema_migrations WHERE version IN ('V001','V028','V029','V030','V031','V032','V033');""")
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
    missing=re.sub(rb'<item><group_id>200</group_id><task_order>[^<]+</task_order></item>',b'',xml)
    for broken,msg in [(missing,'missing cycle order group'),
                       (xml.replace(b'<user_max_level>41',b'<user_max_level>40'),'incomplete group'),
                       (xml.replace(b'<match/>',b'<match><item/></match>'),'fixed matches'),
                       (xml.replace(b'<group_id>400</group_id><id>2',b'<group_id>400</group_id><id>9'),'unknown cycle task')]:
        alter(f"UPDATE {row} SET xml_data=0x{broken.hex()} WHERE activity_id=9100029")
        reject(msg,'--baseline','V028')
    alter(f"UPDATE {row} SET xml_data=0x{xml.hex()} WHERE activity_id=9100029")
    alter("ALTER TABLE item_info DROP INDEX uq_item_stack, ADD UNIQUE KEY uq_item_stack(user_id,gid,level,((gid+1)))")
    reject('invalid key position','--baseline','V028')
    alter("ALTER TABLE item_info DROP INDEX uq_item_stack, ADD UNIQUE KEY uq_item_stack(user_id,gid,level)")
    writable('--baseline','V028')
    runner('--baseline','V028')
    for version in ('V028','V029','V030'):
        alter("INSERT INTO super_cycle_war_batch_operation(war_id,user_id,alliance_id,server_id,city_lvl) VALUES(9000,1,0,1,1)")
        reject('unbound cycle backlog')
        alter("DELETE FROM super_cycle_war_batch_operation")
        alter("INSERT INTO doomsday_cross_kingdom_war.super_cycle_war(id,week_start_time) VALUES(9000,1)")
        reject('pending cycle settlement lacks original binding')
        alter("DELETE FROM doomsday_cross_kingdom_war.super_cycle_war WHERE id=9000")
        print("pending war and backlog blocked",version)
        if version!='V030':
            following='V029' if version=='V028' else 'V030'
            content=next((ROOT/'deploy/sql').glob(following+'__*')).read_text()
            alter(content)
            sha=hashlib.sha256(content.encode()).hexdigest()
            alter(f"INSERT INTO aoz_migration_log(version,checksum,baseline) VALUES('{following}','{sha}',0)")
    alter("DELETE FROM aoz_migration_log WHERE version IN ('V029','V030'); DELETE FROM schema_migrations WHERE version IN ('V029','V030')")

    assert q('SELECT game_type FROM doomsday_game1.user_mini_game')=='0'
    jobs=[sp.Popen([sys.executable,str(SCRIPT)],env=env,stdout=sp.PIPE,text=True) for _ in range(2)]
    counts=[j.communicate(timeout=80)[0].count('apply ') for j in jobs]
    assert sorted(counts)==[0,5] and all(j.returncode==0 for j in jobs)
    print('concurrent applies',counts)
    alter("INSERT INTO super_cycle_war_batch_operation(war_id,user_id,alliance_id,server_id,city_lvl) VALUES(999,1,0,1,1)")
    reject('unbound cycle backlog')
    alter("DELETE FROM super_cycle_war_batch_operation")
    audit=(ROOT/'deploy/scripts/reconcile_opening.sql').read_text()
    alter("INSERT INTO user_first_purchase_kaidi VALUES(951,1,1,3,1); INSERT INTO payment_order(user_id,gid,payment_type) VALUES(951,10001,133)")
    alter("""INSERT INTO user_first_purchase_kaidi VALUES(952,0,1,1,1);
    INSERT INTO payment_order(id,user_id,gid,order_id,payment_type,status,source,source_order_id,create_time) VALUES
        (952,952,10001,'p952',133,2,'google','rc952',1001),(953,953,700,'same',3,2,'google','rc953',1001),
        (954,953,700,'same',3,3,'giftcard','rc954',1001),(955,955,700,'p955',3,2,'google','rc955',1001),
        (956,956,134219108,'p956',3,2,'google','rc956',1001);
    UPDATE payment_order SET payment_channel='camel_google' WHERE id=956;
    INSERT INTO payment_record(user_id,gid,game_order_id,package_activity,source,source_order_id,type) VALUES
        (953,700,'same',0,'google','rc953',3),(955,700,'p955',45,'google','rc955',3),
        (956,134219108,'p956',46,'google','rc956',3),(952,10001,'p952',9100030,'google','rc952',133);
    UPDATE payment_record SET payment_channel='camel_google' WHERE user_id=956;
    INSERT INTO user_open_fund_activity(user_id,activity_id,gid,levels) VALUES(953,0,700,'4'),(955,45,700,'4'),(956,46,134219108,'4');
    INSERT INTO opening_event_claim VALUES(957,47,'fund',4),(956,46,'fund',4);
    INSERT INTO opening_event_order(order_pk,user_id,activity_id,gid,paid_at) VALUES
        (952,952,9100030,10001,1000),(958,958,48,700,1001),(956,956,46,134219108,1001);
    INSERT INTO opening_channel_receipt VALUES('rc956',956,'google');
    INSERT INTO opening_fund_receipt VALUES('rc956','google',956);
    INSERT INTO opening_fund_terms VALUES(956,956,46,1,5,'<fixture/>','store');""")
    alter("""INSERT INTO user_accl_line_data(user_id,act_id) VALUES(961,9100027);
    INSERT INTO user_accl_task_act(user_id,act_id) VALUES(962,9100027);
    INSERT INTO user_first_purchase_kaidi VALUES(963,0,33,0,1),(964,1,100,1,1);
    INSERT INTO payment_order(id,user_id,gid,order_id,payment_type,status,source,source_order_id,create_time,ammount,payment_channel) VALUES
    (964,964,10001,'local',133,3,'sandbox_test','sandbox_test_local',100000,0.99,'sandbox'),
    (965,965,700,'wrong',3,2,'google','receipt965',1002,2,'test'),
    (966,966,700,'no-terms',3,0,NULL,NULL,1000,2,'test'),
    (967,967,700,'wrong-period',3,0,NULL,NULL,1000,2,'test'),
    (968,968,700,'token',3,-3,'payflame','receipt968',1002,2,'test'),
    (969,969,700,'refunded',3,3,'giftcard','receipt969',1002,2,'test'),
    (970,970,700,'amount',3,3,'giftcard','receipt970',1002,2,'test'),
    (971,971,700,'wrong-user',3,3,'giftcard','receipt971',1002,2,'test'),
    (972,972,700,'wrong-server',3,3,'giftcard','receipt972',1002,2,'test');
    INSERT INTO payment_record(user_id,gid,type,game_order_id) VALUES(999,701,3,'wrong');
    INSERT INTO opening_event_order(order_pk,user_id,activity_id,gid,paid_at) VALUES(964,964,9100030,10001,100000),
        (966,966,46,700,NULL),(967,967,46,700,NULL);
    INSERT INTO opening_fund_terms VALUES(967,967,47,1,10,'<xml/>',NULL);
    INSERT INTO doomsday_activity.opening_gift_debit VALUES(1,969,969,1,2,1),(1,970,970,1,3,0),
      (1,971,999,1,2,0),(2,972,972,1,2,0),(1,973,973,1,2,0);""")
    snap=snapshot()
    legacy_audit=(ROOT/'deploy/scripts/reconcile_preledger.sql').read_text()
    pre=q('USE doomsday_game1;'+legacy_audit)
    assert 'review-unbound-flag' in pre and 'review-ambiguous-order-number' in pre
    resultset=q('USE doomsday_game1;'+audit)
    assert 'review-unverified-flag' in resultset and 'review-unbound' in resultset and snapshot()==snap
    assert 'review-unmatched-record' in resultset and 'review-owner-product' in pre
    for records in (pre,resultset):
        for tag in ['review-line-only','review-task-only','review-legacy-token','review-gift-debit','review-gift-order']:
            assert tag in records,tag
        assert records.count('review-gift-order')==5 and records.count('review-gift-debit')==4
        assert '963\t0\t' in records
    assert resultset.count('review-pending-period')==2 and '964\t1\t1\tsandbox-local' in resultset
    print("audit orphan line/task, time-only 3100, owner/product, legacy -3, pending periods, gifts both directions OK")
    assert resultset.count('preserve-evidence')==1 and '956\t46\t134219108\t4\tpreserve-evidence' in resultset,resultset
    assert '958\treview-orphan-binding' in resultset and '957\t47\t' in resultset
    assert '952\t0\t1\treview-unverified-flag' in resultset and '955\t45\t700\t4\treview-ambiguous' in resultset
    print('audit cases',resultset.replace('\n',' | '))
    alter("INSERT INTO payment_order(user_id,gid,payment_type,status,order_id) VALUES(956,134219108,3,3,'mixed')")
    assert 'preserve-evidence' not in q('USE doomsday_game1;'+audit)
    print("read-only audit identical",digest(snap))


parser=argparse.ArgumentParser()
parser.add_argument('--plain',action='store_true',help='two complete uninterrupted migration passes only')
parser.add_argument('--no-java',action='store_true')
parser.add_argument('--java-only',action='store_true')
args=parser.parse_args()
# Keep audit counterexamples intact until the temporary process exits. The real RPC
# harness starts on its own bootstrap, never sharing a database with these fixtures.
cases=[] if args.java_only else [(False,False),(True,False)]
if not args.no_java and not args.plain:
    cases.append((False,True))
for stock,java_only in cases:
    args.java_only=java_only
    if os.name == 'nt':
        from windows_mysql import instance
        with instance() as (work,env,q):
            suite(stock,work,args.plain,q,env,['',env['DB_SOCKET'],'',env['AOZ_INSTANCE_UUID'],'8.0.46'])
    else:
        with tempfile.TemporaryDirectory(dir='/tmp') as d:
            run_case(stock, Path(d), args.plain)
