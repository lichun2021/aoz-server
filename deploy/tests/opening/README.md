# Opening event regression (MySQL 8.0 and JDK 8)

Use a disposable copy of framework and game-server sources, the game SQL base schema,
params.xml, deploy/scripts, deploy/sql and this test directory. The Maven cache must
already contain the private dependencies. Use offline settings matching that cache.
Run from the copy's root as an ordinary user on Linux with network namespace support.

~~~bash
set -eu
cache=$(mktemp -d)
cp -a "$MAVEN_CACHE/." "$cache/"
mvn -o -s "$OFFLINE_SETTINGS" -Dmaven.repo.local="$cache" -DskipTests -f framework/pom.xml install
mvn -o -s "$OFFLINE_SETTINGS" -Dmaven.repo.local="$cache" -DskipTests -f services/game-server/pom.xml compile dependency:build-classpath -Dmdep.outputFile="$cache/test.cp"
sudo unshare -n -- bash -c 'ip link set lo up && exec runuser -u "$1" -- env TEST_CP="$2" python3 -u deploy/tests/opening/check.py' _ "$(id -un)" "$(cat "$cache/test.cp")"
~~~

Append --plain after check.py to repeat just two uninterrupted full passes for both fixtures.
The harness verifies an isolated loopback interface, starts private mysqld processes
in disposable directories and checks the socket, PID, data directory and UUID.
It tests retries, concurrent migrators, historical adoption, DML failure and replay.
The Java probe uses the real GameMysqlProvider, JDBC transactions, product and activity
logic, and two additional JVMs. RewardService writes only test receipts. Account,
city level, payment initialization, unrelated activity tips and external side effects
are isolated. The test does not validate SDK purchases, inventory, mail or live servers.

## Migration contract

The runner requires an explicit DB_SOCKET, DB_USER, DB_NAME=doomsday_game1 and
an independently verified AOZ_INSTANCE_UUID. It accepts no SQL directory override.
Use a protected credential provider if authentication is required. V010 can add columns
in the existing activity, cross-kingdom, cross-alliance and cross-mine databases on
that same instance. Verify all targets. Do not run against a service installation
as part of the test.

The reviewed list is deploy/scripts/migrations.sha256. Apply history is a continuous
prefix. Schema DDL is restartable, not transactionally reversible. Each version's DML,
legacy marker and checksum commit together. On failure inspect the reported version,
resolve conflicts without discarding rows and rerun. Never clear the history to retry.

On a legacy installation independently confirm the exact deployed prefix using release
records and a backup. The runner's --baseline VNNN mode validates that prefix, checks
tables, columns, keys, seed identities and historical markers, records the reviewed
equivalent version hashes with baseline=1, then exits. V001 and V028 are the only
allowed missing markers. Baseline does not prove historical SQL bytes or overwrite
custom XML. If a check fails, reconcile manually before adopting. V029 stops on
duplicate user/period profiles. Never auto-merge rewards or reclassify old purchases.

## Payment boundary

Scheme A requires both AOZ_ENVIRONMENT=sandbox and -Daoz.sandbox.pay=true.
The integration test provides these only to its isolated JVMs. Production 133 is
not enabled by this change. Its future server-side verifier must bind the order
to the user, product, price and period at creation and verify the provider receipt
and unique channel order before activating and settling in the same user transaction.
Neither an unverified historical buy flag nor the claim RPC can perform activation.
Unbound old pending orders need separate reconciliation. No real payment or grant
is part of this regression.
