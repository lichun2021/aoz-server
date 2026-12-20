"""Private process only; no TCP, no service registration, no credentials from option files."""
import ctypes
import hashlib
import os
import re
import shutil
import subprocess as sp
import tempfile
import time
import uuid
from contextlib import contextmanager
from pathlib import Path

@contextmanager
def instance():
    if os.name != 'nt' or not __debug__:
        raise SystemExit('Windows with assertions required')
    from ctypes import wintypes as w
    base = Path(shutil.which('mysqld.exe')).parent.parent
    mysql = base/'bin/mysql.exe'
    mysqld = base/'bin/mysqld.exe'
    assert '8.0.46' in sp.check_output([mysqld,'--no-defaults','--version'],text=True)
    with tempfile.TemporaryDirectory(prefix='isolated-', dir=os.environ['AOZ_TEST_TMP']) as tmp:
        root=Path(tmp)
        sock='opening_'+uuid.uuid4().hex
        data=root/'data'
        pid=root/'test.pid'
        env={k:os.environ[k] for k in ('SystemRoot','PATH','JAVA_HOME','TEMP','TMP') if k in os.environ}
        env.update(MYSQL_TEST_LOGIN_FILE=str(root/'empty'),DB_SOCKET=sock,DB_NAME='doomsday_game1',
                   DB_USER='root',PYTHONUTF8='1',AOZ_TEST_TMP=tmp)
        opts=[mysqld,'--no-defaults','--no-monitor','--basedir='+str(base),'--datadir='+str(data),'--pid-file='+str(pid),
              '--named-pipe','--socket='+sock,'--skip-networking','--mysqlx=OFF','--skip-log-bin',
              '--secure-file-priv=NULL','--log-error='+str(root/'mysql.log'),'--innodb-buffer-pool-size=64M',
              '--default-authentication-plugin=mysql_native_password']
        sp.run(opts+['--initialize-insecure'],env=env,check=True,timeout=90)
        proc=sp.Popen(opts,env=env,stdout=sp.DEVNULL,stderr=sp.DEVNULL)
        try:
            k=ctypes.WinDLL('kernel32',use_last_error=True)
            pipe='\\\\.\\pipe\\'+sock
            def identify():
                for _ in range(400):
                    assert proc.poll() is None
                    if pid.exists() and k.WaitNamedPipeW(pipe,100):
                        break
                    time.sleep(.05)
                assert pid.exists() and int(pid.read_text())==proc.pid and proc.poll() is None
                k.CreateFileW.restype=w.HANDLE
                handle=k.CreateFileW(pipe,0x80000000|0x40000000,0,None,3,0,None)
                assert handle!=w.HANDLE(-1).value,ctypes.get_last_error()
                owner=w.ULONG()
                try:
                    assert k.GetNamedPipeServerProcessId(w.HANDLE(handle),ctypes.byref(owner)) and owner.value==proc.pid
                finally:
                    k.CloseHandle(w.HANDLE(handle))
                # Closing the owner probe can briefly remove the only named-pipe instance.
                started=time.monotonic()
                stable=started
                while time.monotonic()-stable < .18:
                    assert proc.poll() is None and time.monotonic()-started < 3
                    if not k.WaitNamedPipeW(pipe,1):
                        stable=time.monotonic()
                    time.sleep(.005)
                assert int(pid.read_text())==proc.pid and proc.poll() is None
                print("verified process and named pipe owner",proc.pid)

            cli=[mysql,'--no-defaults','--protocol=PIPE','--host=.','--socket='+sock,'--user=root','--default-character-set=utf8mb4','-BN']
            def query(sql):
                out=sp.run(cli,input=sql.encode('utf8'),capture_output=True,env=env,timeout=40)
                if out.returncode:
                    err=re.search(rb'ERROR ([0-9]+)',out.stderr)
                    code=err[1].decode() if err else 'unknown'
                    win=re.search(rb'\((\d+)\)\s*$',out.stderr)
                    raise RuntimeError('mysql failed '+code+(' win32='+win[1].decode() if win else ''))
                return out.stdout.decode('utf8').replace('\r\n','\n').removesuffix('\n')

            for attempt in range(1,4):
                identify()
                try:
                    version,dbpath,pipeid,server,tcp,port=query(
                        'SELECT @@version,@@datadir,@@socket,@@server_uuid,@@skip_networking,@@port').split('\t')
                    break
                except RuntimeError as failure:
                    print('initial read-only handshake', attempt, str(failure))
                    if str(failure) not in ('mysql failed 2016 win32=2','mysql failed 2016 win32=121','mysql failed 2016 win32=231') or attempt==3:
                        raise
                    time.sleep(.1*attempt)
            assert version.startswith('8.0.46') and Path(dbpath).resolve()==data.resolve() and pipeid==sock and tcp=='1' and port=='0'
            assert str(uuid.UUID(server))==server
            env['AOZ_INSTANCE_UUID']=server
            print('private MySQL',version,'pid and pipe owner',proc.pid,'datadir match, TCP off, UUID digest',hashlib.sha256(server.encode()).hexdigest()[:16])
            yield root,env,query
        finally:
            if proc.poll() is None:
                if 'AOZ_INSTANCE_UUID' in env:
                    query('SHUTDOWN')
                else:
                    proc.terminate()
            print('test process exit',proc.wait(timeout=45))

if __name__=='__main__':
    with instance() as (_,env,q):print(q('SELECT 1'))
