# Opening event regression (MySQL 8.0 and JDK 8)

Use a disposable copy of framework, game-server, payment-server and cross-kingdom-war
sources and POMs with game and payment base SQL, params.xml, deploy scripts, SQL and tests.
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
cp="$PWD/framework/target/classes:$PWD/services/game-server/target/classes:$PWD/services/payment-server/target/classes:$PWD/services/cross/cross-kingdom-war/target/classes:$(cat "$cache/game.cp"):$(cat "$cache/pay.cp")"
sudo unshare -n -- runuser -u "$(id -un)" -- env TEST_CP="$cp" python3 -u deploy/tests/opening/check.py
~~~

On Windows use a private directory containing the verified 8.0.46 MySQL tools, JDK 8
and offline Maven 3.9.9. Build the four modules as above. Include the compiled
classes first on TEST_CP, followed by both dependency classpaths, with semicolons
as Windows path separators. Set AOZ_TEST_TMP to the private directory.
Run python -u deploy/tests/opening/check.py from the archive root with assertions enabled.
The runner starts its own mysqld with a fresh random pipe, proves PID and pipe ownership,
data directory and server UUID, and checks that TCP is disabled before loading data.
Never supply credentials or an existing socket.

Use --plain for uninterrupted SQL replay, --no-java for SQL only, or --java-only for
JVM tests on an isolated bootstrap. On Unix keep the private loopback-only namespace
and the LocalSocket relay. The JDK 8 test JVM rejects outgoing TCP connections.
The two-JVM tests use real MySQL storage, inventory and dual balances. External mail,
client pushes, unrelated tips and campaign notifications are isolated. The standalone
test fails on any attempt to call the payment server. A separate network-denied JVM
uses JSONUnpacker and the real internal 201/202 handlers for protocol checks only.
The internal ledger fixture is derived from an actual local purchase. No remote
success row is inserted by hand.

On Windows run python -u deploy/tests/opening/test_windows_handshake.py to inject
temporary initial-pipe errors and verify the retry limit. This test also asserts
that permission failures and later statements are never retried. The negative
cases terminate only the test server created by that test.

## Migration contract

Only --fresh explicitly authorizes V011/V016/V028 seed insertion on an empty
installation. Reuse that option only to resume a recorded bootstrap with V001 or later.
If the marker contains exactly the verified instance UUID but neither history has
V001, first confirm the interrupted installation. Run --recover-bootstrap alone
to repeat the fresh preflight, including residual entitlement and seed checks.
The V001 description records this recovery and UUID. An empty or foreign marker
always stops recovery. Routine
runs preserve withdrawals and never install activity sets. Do not infer a new
installation from an empty history. An old war without its original snapshot
requires reconciliation. Never adopt the current XML for an earlier war.

All V010 targets are required unless explicitly named in AOZ_V010_DISABLED
(comma-separated schema.table, optional modules only). For re-enablement install
the corresponding base DDL and reconcile missing columns under separate review
before removing the exclusion. A conflicting helper routine stops the runner.
Use the preledger SELECT script on V009+ installations without opening_event_order
and reconcile_opening.sql on V031 schemas with a SELECT-only account. Keep the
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
The standalone default denies external orders, gift cards, token purchases and
provider callbacks. Sandbox nodes always deny them, even with an inherited
AOZ_PAYMENT_MODE=external. The latter setting is reserved for a separate,
non-sandbox environment and does not authorize any release. For 201/202 version
5 requires an explicit capability_probe marker. A successful probe returns
100. Business status 1 requires a body and confirmed settlement.

Run the read-only audits before cutover. Reconcile old unbound orders,
orphan task/line profiles, mismatched receipts and status -3 manually.
Preserve prior purchases and claim bits. The gift debit audit scopes
order keys by the server suffix of the game database. A pre-ledger database
without the debit table produces an explicit pending gift list.

A checksum mismatch stops a normal run. The separate --adopt-f01 mode accepts only
the pinned f01 manifest alongside current digests on a verified continuous ledger.
Review the exact deployment and reconcile pending wars, incompatible old XML, nulls
and key definitions first. It rechecks changed versions and leaves old checksums
intact, so subsequent runs against the same historical prefix require this explicit mode.
Do not edit history or infer missing participation snapshots from another user.
