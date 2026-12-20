"""Windows-only initial-client fault injection. No substitutes for the PID, pipe or server identity checks."""
import os
import subprocess
from unittest.mock import patch
import windows_mysql


def challenge(code, failures, limit):
    original = subprocess.run
    calls = 0

    def attempt(command, *args, **kwargs):
        nonlocal calls
        if '--protocol=PIPE' in command and kwargs.get('input', b'').startswith(b'SELECT @@version,'):
            calls += 1
            if calls <= failures:
                return subprocess.CompletedProcess(command, 1, b'', f'ERROR {code} (HY000): transient (2)'.encode())
        return original(command, *args, **kwargs)

    with patch.object(subprocess, 'run', attempt):
        try:
            with windows_mysql.instance() as (_, env, query):
                assert failures < limit and query('SELECT @@server_uuid') == env['AOZ_INSTANCE_UUID']
                # A client failure outside the initial read is not retried.
                with patch.object(subprocess, 'run', return_value=subprocess.CompletedProcess(
                        [], 1, b'', b'ERROR 2016 (HY000): transient (2)')) as failed:
                    try:
                        query('SELECT 1')
                        raise AssertionError('unexpected success')
                    except RuntimeError as ex:
                        assert '2016' in str(ex) and failed.call_count == 1
        except RuntimeError as ex:
            assert failures >= limit and str(code) in str(ex)
    assert calls == limit
    print('handshake injected', code, 'failures', failures, 'attempts', calls, 'passed')


if __name__ == '__main__':
    assert os.name == 'nt' and __debug__
    challenge(2016, 2, 3)
    challenge(2016, 3, 3)
    challenge(1045, 1, 1)
