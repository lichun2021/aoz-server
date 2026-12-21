# Phase 13-B2 现网单服安全切版与一键回滚 Runbook

> **适用范围**：单服闭环 8 服务（`mysql`、`memcached`、`aoz-sso`、`aoz-payment`、`aoz-gameserver`、`aoz-chat`、`aoz-gmtool`、`aoz-cdn`）；不含 9 个跨服进程。  
> **严禁在未经项目经理下达 Phase 13-B2 正式授权及完成全量备份前执行本 Runbook。**

---

## 0. 执行前置门禁（全部满足方可开始 B2）

1. **盲审签收**：Phase 13-B1 提交与复审包已获独立只读盲审 **`PASS`**。
2. **负责人拍板确认（4 项 + 遗留沙盒对账确认）**：
   - `R1`（`item_info` 2 组重复测试行清理：强制校验快照证据指纹 SHA-256 `c8f215a7ed2540a16e24e11bb9334677c695474b32fc885b29f0df6ce84d05ef`，留存 `aoz_p13b_item_info_dup_backup` 4 行备份，仅删 2 条多余行）；
   - `R2`（`1087` 0 玩家/0 积分/0 发奖残战 `war_id=9100029`：强制校验快照证据指纹 SHA-256 `5330fee91d08e32a7b229814acc0408123778401208699e82a6b021e2209b936`，备份后移除，不伪造结算标志）；
   - `R3`（`activity_data(9100029)` 原 XML 备份后对齐为 `V028` 签收 XML）；
   - `R4`（副本升级实测新检出的 V010 历史列差：`doomsday_cross_kingdom_war.battle_chat_share.give_flower` 现网为 `varchar(512) NOT NULL DEFAULT ''` 且 **0 行**，无损放宽对齐至签收 `V010` 的 `TEXT NULL`，可逆）；
   - `Item 6`（`payment_record` 全表 7 行均为 `sandbox_test`、前置 `:14–23` 过滤零命中；迁移后 `reconcile_opening.sql` 检出 5 条 V029/V031 前本地沙盒遗留记录：`U_002` `kaidi` 1 条 `review-unverified-flag` + `PO_PK_006` 1 条 `review-unbound` + `user_accl_task_act` 3 条 `review-unbound-task`，默认**保留原样不造假账本**，仅对账建档）；
   - **单服 1087 本期决策**：单服不部署 `cross-kingdom-war`，`R2` 清理后 `1087` 默认保持官方 `displayConfig` fail-closed（返回 `err=1650`）；若 B2 联调须立即显示 1087，须负责人另行书面授权单服 `NormalWar` 绑定方案。
3. **来源纯净**：发布包必须由 `release_switch.py record-provenance` + `package` 基于已签收 `HEAD` 的不可变 `git archive` 生成并通过 `verify`。

---

## 1. 停服与全量物理/逻辑备份（零损失底线）

```bash
# 1.1 按逆序停止 6 个业务服务（保留 mysql 与 memcached 以便一致快照备份）
for svc in aoz-cdn aoz-gmtool aoz-chat aoz-gameserver aoz-payment aoz-sso; do
  systemctl stop "$svc"
done

# 1.2 全量逻辑备份（独立备份目录，权限 0700/0600，绝不放进 Git）
BK_TS=$(date +%Y%m%dT%H%M%S)
BK_DIR="/var/backups/aoz-p13b2-${BK_TS}"
mkdir -p -m 700 "$BK_DIR"
mysqldump --defaults-file=/root/.aoz-b2.cnf \
  --single-transaction --skip-lock-tables --no-tablespaces --set-gtid-purged=OFF \
  --quick --hex-blob --routines --triggers \
  --databases doomsday_game1 doomsday_activity doomsday_cross_kingdom_war \
              doomsday_cross_kingdom_war_log doomsday_cross_alli_battle doomsday_cross_mine \
              doomsday_sso doomsday_payment doomsday_gmtool doomsday_log doomsday_report slg_activity \
  > "${BK_DIR}/full_live_pre_b2.sql"
chmod 600 "${BK_DIR}/full_live_pre_b2.sql"
sha256sum "${BK_DIR}/full_live_pre_b2.sql" > "${BK_DIR}/full_live_pre_b2.sql.sha256"

# 1.3 手工冷备原 systemd 单元与现网运行树元数据（独立冷备目录，勿与第 3.3 步受管备份目录混用）
mkdir -p -m 700 "${BK_DIR}/systemd-units-cold"
cp -a /etc/systemd/system/aoz-*.service "${BK_DIR}/systemd-units-cold/"
cp -a /opt/aoz-runtime/manage.sh "${BK_DIR}/manage.sh.orig"
```

---

## 2. 数据库受控处置、V027 建账与 V028–V033 顺序升级（严禁 `--fresh`！）

```bash
TARGET_UUID=$(mysql --defaults-file=/root/.aoz-b2.cnf -BN -e "SELECT @@server_uuid")
LIVE_SOCK="/var/run/mysqld/mysqld.sock"

# 2.1 预检 R1/R2/R3/R4（0 写入）
python3 /opt/aoz-release/current/deploy/phase13b/remediate_pre_v028.py \
  --socket "$LIVE_SOCK" --user "$DB_USER" --expected-uuid "$TARGET_UUID" \
  --defaults-file /root/.aoz-b2.cnf --dry-run

# 2.2 备份并执行 R1/R2/R3/R4（单持久会话持有迁移锁、幂等、冲突即停）
python3 /opt/aoz-release/current/deploy/phase13b/remediate_pre_v028.py \
  --socket "$LIVE_SOCK" --user "$DB_USER" --expected-uuid "$TARGET_UUID" \
  --defaults-file /root/.aoz-b2.cnf --apply
python3 /opt/aoz-release/current/deploy/phase13b/remediate_pre_v028.py \
  --socket "$LIVE_SOCK" --user "$DB_USER" --expected-uuid "$TARGET_UUID" \
  --defaults-file /root/.aoz-b2.cnf --verify

# 2.3 V027 存量建账 -> 顺序应用 V028..V033 -> 二次重入 33/33 跳过（严禁 --fresh！）
export DB_SOCKET="$LIVE_SOCK" DB_USER="$DB_USER" DB_NAME="doomsday_game1" AOZ_INSTANCE_UUID="$TARGET_UUID"
python3 /opt/aoz-release/current/deploy/scripts/migrations.py --baseline V027
python3 /opt/aoz-release/current/deploy/scripts/migrations.py
python3 /opt/aoz-release/current/deploy/scripts/migrations.py   # 必验 skip 33/33

# 2.4 校验 payment_order.game_uuid 保留 varchar(100) + idx_game_uuid
mysql --defaults-file=/root/.aoz-b2.cnf -e \
  "SHOW COLUMNS FROM doomsday_game1.payment_order LIKE 'game_uuid'; SHOW INDEX FROM doomsday_game1.payment_order WHERE Key_name='idx_game_uuid';"

# 2.5 全量只读对账（确认 0 未解释异常）
mysql --defaults-file=/root/.aoz-b2.cnf doomsday_game1 < /opt/aoz-release/current/deploy/scripts/reconcile_opening.sql
```

---

## 3. 三项运行环境闭环与原子切版

1. **受控目录与配置初始化（含 `aoz-chat` 固化配置基底+覆盖）**：
   ```bash
   python3 /opt/aoz-release/current/deploy/phase13b/prepare_runtime_env.py prepare-service-dirs \
     --runtime-root /opt/aoz-release
   ```
   - 该命令自动建立隔离持久目录 `/opt/aoz-release/data/{sso,payment,gameserver,chat,gmtool}`（含 `logs`、`battle_report`、`battle_request`、`upload`）及外置配置目录 `/opt/aoz-release/env-conf/<svc>`；
   - 其中 `env-conf/chat` 严格以已装配的 1.3.885 `services/game-server/conf` 为基底，仅覆盖 `services/chat-server/conf/{system.conf,log4j.properties}`，无需现场手调。
2. **外置 `ipdatacloud_cn_city.dat`**：
   ```bash
   python3 /opt/aoz-release/current/deploy/phase13b/prepare_runtime_env.py host-ipdatacloud \
     --source /opt/aoz-runtime/DoomsdayServer1.0/conf/ipdatacloud_cn_city.dat \
     --shared-dir /opt/aoz-release/shared/geoip \
     --target-conf /opt/aoz-release/env-conf/gameserver \
     --target-conf /opt/aoz-release/env-conf/chat
   ```
3. **受控 `systemd` 单元安装与 Classpath/Scheme A 隔离**：
   - 将受控 `release_switch.py` 目标根设为独立受控目录（如 `/opt/aoz-release`），保留原 `/opt/aoz-runtime` 原样不动以支持秒级一键回滚；
   - 使用独立且为空的受管备份目录 `${BK_DIR}/systemd-units-managed`（严禁复用第 1.3 步手工冷备目录 `${BK_DIR}/systemd-units-cold/`；脚本会拒绝覆盖已有 `units_backup.json` 或非空备份目录）安装 6 个受控单元：
     ```bash
     # CDN_DIR 为本地 AssetBundle 静态根目录（与现网 aoz-cdn 一致）
     python3 /opt/aoz-release/current/deploy/phase13b/prepare_runtime_env.py install-units \
       --runtime-root /opt/aoz-release \
       --cdn-dir "${CDN_DIR}" \
       --unit-dir /etc/systemd/system \
       --backup-dir "${BK_DIR}/systemd-units-managed"
     ```
   - `prepare_runtime_env.py install-units` 生成的 6 个 `systemd` 单元强制：
     - Classpath 顺序：`<env-conf>:<current>/<mod>/target/classes[:<current>/services/game-server/target/classes（仅 aoz-chat）]:<current>/framework/target/classes[:<current>/services/ops/gm-tool/lib/*（仅 aoz-gmtool）]:<过滤掉 doomsday-framework-*.jar 与 doomsday-gameserver-*.jar 的 deps.cp>`，彻底杜绝旧 `lib/*` 或 `/root/.m2/.../doomsday-{framework,gameserver}-*.jar` 抢先加载；
     - `-Djava.library.path=`（空值，强制纯 Java 战斗，禁加载原生 Lua `.so`）；
     - **Scheme A 双开关**：`aoz-gameserver` 强制 `AOZ_ENVIRONMENT=sandbox` + `AOZ_PAYMENT_MODE=standalone` + `-Daoz.sandbox.pay=true`；`aoz-payment` 强制 `AOZ_ENVIRONMENT=sandbox` + `AOZ_PAYMENT_MODE=standalone`（`external() == false`）；`aoz-gameserver` `ExecStartPre` 等待超时以非 `0`（`exit 1`）退出。
4. **MuMu 12（`10.0.2.2`）对外地址对齐 + `127.0.0.1` 回环保留**：
   - 使用 `prepare_runtime_env.py render-mumu-sql` 生成 `mumu_10_0_2_2_apply.sql` 与 `mumu_10_0_2_2_rollback.sql` 并执行前向 SQL（更新 `bundle_config.bundle_url='http://10.0.2.2:8088/'`、`host_info(ip='10.0.2.2', tcp_port=9722, http_port=9721, internal_ip='127.0.0.1')`、`battlechat_server_config(extranet_ip='10.0.2.2', extranet_tcp_port=9802, extranet_http_port=9801, intranet_ip='127.0.0.1', intranet_port=9802)`）；
   - 将 `/opt/aoz-release/env-conf/gameserver/system.conf` 的 `server_url` 设为 `10.0.2.2:9722`，`/opt/aoz-release/env-conf/chat/system.conf` 的 `server_url` 设为 `10.0.2.2:9802`，其余内网依赖（`mysql_url`、`memcached_server`、`sso_server_url`、`payment_server_url`）严格保持 `127.0.0.1`。
5. **切版与启动验证**：
   ```bash
   systemctl daemon-reload
   /opt/aoz-release/current/deploy/manage.sh start
   /opt/aoz-release/current/deploy/manage.sh status   # 8/8 active 且返回码 0
   ```
   - 核对 `ps -ef` 中 5 个 Java 进程的 `-cp` 均指向 `/opt/aoz-release/current/...` 且零 `/opt/aoz-runtime/` 引用、零 `doomsday-framework-*.jar`、零 `doomsday-gameserver-*.jar`；
   - 探活 `http://127.0.0.1:9721/gameplay_13885?op=status` 返回 `200` `ok:true`；
   - 探活外网回调（`/vn_pay`、`/camel_pay`、`/douyin_pay`、`/api2/getGooglePayOrder`、`/alipay_notify`、`/wechatpay_notify`、`/taiqi_pay` 等 10 项）均返回 `503`；
   - 探活 SSO `/api2/ssoGetServerList` 精确返回 `bd_url=http://10.0.2.2:8088/`（客户端 `BaseDefine.cs` 自动拼接单层 `android/lz4/`）、`s_url=10.0.2.2:9722`、`s_h_url=http://10.0.2.2:9721/api2`，且日志无 `SyncAppsflyerInfoEvent` SQL 异常栈。

---

## 4. 失败一键回滚（明确脚本回滚与全量备份回滚边界）

> **数据库回滚边界硬规**：
> - **仅在尚未执行 `V028–V033` 迁移前**，允许使用 `remediate_pre_v028.py --rollback` 精确回滚 `R1–R4`；
> - **一旦执行过 `V028–V033`（例如已创建 `V030` `uq_item_stack`、修改表结构或产生切版后业务写入）**，`remediate_pre_v028.py --rollback` 会自动拒绝，**必须使用 `full_live_pre_b2.sql` 全量备份完整还原数据库**！

```bash
# 4.1 停止 6 个业务服务
for svc in aoz-cdn aoz-gmtool aoz-chat aoz-gameserver aoz-payment aoz-sso; do
  systemctl stop "$svc" || true
done

# 4.2 恢复原 systemd 单元（精确指向第 3.3 步受管备份目录：带 SHA-256 校验还原原文件/软链并清除本次新建单元）并 reload
python3 /opt/aoz-release/current/deploy/phase13b/prepare_runtime_env.py rollback-units \
  --unit-dir /etc/systemd/system --backup-dir "${BK_DIR}/systemd-units-managed"
systemctl daemon-reload

# 4.3 若仅回滚应用与路由（未需回退 DB schema）：执行 mumu_10_0_2_2_rollback.sql
# 若需完整回退 DB 至升级前原状：先验全量备份 SHA-256，再全量还原 full_live_pre_b2.sql
sha256sum -c "${BK_DIR}/full_live_pre_b2.sql.sha256"
mysql --defaults-file=/root/.aoz-b2.cnf < "${BK_DIR}/full_live_pre_b2.sql"

# 4.4 用原现网 manage.sh 恢复原 8 服务启停集合并核验
/opt/aoz-runtime/manage.sh start
/opt/aoz-runtime/manage.sh status
```
