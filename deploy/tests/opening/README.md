# Opening event regression (MySQL 8.0 and JDK 8)

Use a disposable copy of framework, game-server, payment-server and cross-kingdom-war
sources and POMs with the game base SQL, params.xml, deploy scripts, SQL and tests.
Build offline as an ordinary user in a private work directory. No live configuration
is required. Use matching private cache and offline mirror metadata.

~~~bash
set -eu
cache=$(mktemp -d)
cp -a "$MAVEN_CACHE/." "$cache/"
build() {
    project=$1
    shift
    mvn -o -s "$OFFLINE_SETTINGS" -Dmaven.repo.local="$cache" -DskipTests -f "$project/pom.xml" "$@"
}
build framework install
build services/game-server install dependency:build-classpath -Dmdep.outputFile="$cache/game.cp"
build services/payment-server compile dependency:build-classpath -Dmdep.outputFile="$cache/pay.cp"
build services/cross/cross-kingdom-war compile
cp="$PWD/services/payment-server/target/classes:$PWD/services/cross/cross-kingdom-war/target/classes:$(cat "$cache/game.cp"):$(cat "$cache/pay.cp")"
sudo unshare -n -- runuser -u "$(id -un)" -- env TEST_CP="$cp" python3 -u deploy/tests/opening/check.py
~~~

Use --plain for uninterrupted replay, --no-java for SQL only, or --java-only for
the JVM tests on an isolated bootstrap. The harness checks the network namespace,
PID, server UUID, private Unix socket and data directory with TCP disabled. LocalSocket
only transports Connector/J over the private socket on JDK 8. It needs Python 3.

The two-JVM inventory regression calls the real reward, item and storage code for
the shared item and sale item. It reads back item_info and user_hotsale. Other
rewards, user and wallet fixtures, external effects, mail delivery, unrelated
tips and SDK endpoints are isolated. The recovery probe uses independent
connections and an injected committed success record. It does not exercise
a payment network or simulate a user transaction on a service installation.

## Migration contract

Only --fresh explicitly authorizes V011/V016/V028 seed insertion on an empty
installation. Reuse that option only to resume that recorded bootstrap. Routine
runs preserve withdrawals and never install activity sets. Do not infer a new
installation from an empty history. An old war without its original snapshot
requires reconciliation. Never adopt the current XML for an earlier war.

All V010 targets are required unless explicitly named in AOZ_V010_DISABLED
(comma-separated schema.table, optional modules only). For re-enablement install
the corresponding base DDL and reconcile missing columns under separate review
before removing the exclusion. A conflicting helper routine stops the runner.
Use the preledger SELECT script on V009+ installations without opening_event_order
and reconcile_opening.sql on later schemas with a SELECT-only account. Keep the
export restricted. Neither script changes orders, rewards or claim flags.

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
Unbound old pending orders need separate reconciliation. VN/UPay fund sales are
blocked. Deploy compatible framework and payment-server code together with the game
changes under separate authorization. Remote duplicate confirmation requires the
same receipt, source, user, product and order. A legacy checksum disagreement always
stops execution. Do not overwrite an earlier checksum to force adoption.
