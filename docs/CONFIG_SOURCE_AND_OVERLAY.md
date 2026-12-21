# 1.3.885 受控配置唯一真源、外置补件与旧策划仓归档边界

> **生效范围**：单服闭环 8 服务（`mysql`、`memcached`、`aoz-sso`、`aoz-payment`、`aoz-gameserver`、`aoz-chat`、`aoz-gmtool`、`aoz-cdn`）；不含 9 个独立跨服进程。  
> **对齐基线**：官方 1.3.885 提取真值（`server_config_json` 230 业务键）与 REQ-M3-01 审计核销基线。

---

## 一、唯一受控配置真源与装配门禁

游戏服运行期 `conf/` **必须且仅允许**通过 `deploy/scripts/assemble_conf.py` 由以下两层输入受控装配生成，严禁手工拷贝、跨服务抄表或以旧 `aoz-config` 覆盖：

1. **仓内主服基础配置（Authoritative Base）**：`services/game-server/conf/`
   - 包含 395 份主服 XML、119 份 JSON（含 `official_13885/` 15 份官方直拷 JSON、根层 9 份专用/组合 JSON、`alli_battle_map/` 88 份与 `trial_map/` 7 份）及 68 份运行/引导辅助文件（含 `guide/*.conf` 56 份）。
   - 其中 6 份核心主表被 `deploy/conf-overlay/manifest.json` 锁定为 **受保护仓库锚点（`protected_repo_anchors`）**，任何修改其字节的变更都会被 `assemble_conf.py` 直接拒绝；对这些锚点涉及的 1.3.885 增量补正（如 `item.xml` 的 `67240183` 缺失 4 碎片、`67240139` `s_ratio`、16 项新增 `q` 与 `67502365` `can_uip`，以及 `params.xml` 缺失 13 顶层键与 6 项代码默认值）统一在 Java 加载层/配置层（`XMLConfigLoader`、`ItemConf`、`GlobalConf`、`Phase2SocialAndCityService`、`Phase5MinigameService`）受控落地，确保受控锚点校验永久有效。
2. **受控外置启动补件层（Controlled Startup Overlay）**：`deploy/conf-overlay/game-server/`（精确 20 份）
   - 校验清单：`deploy/conf-overlay/manifest.json` 与 `deploy/conf-overlay/overlay.sha256`（由 `assemble_conf.py` 与 `release_switch.py` 强制逐文件 SHA-256、XML 根元素与子节点数三重门禁验证）。
   - 外部渠道支付敏感配置（`google_config.xml`、`cn_alipay_config.xml`）在 Git 中**仅保留 53 字节空 `<root/>` 占位**，绝不提交密钥；单服沙盒方案 A 下保持禁用，如需外挂真实凭证仅允许经审批的 `--external-secrets-dir` 挂载。
3. **官方 1.3.885 核验真值目录（Read-Only Reference）**：`official-apk/extracted/server_config_json/`（230 个业务表 + `_index.json`）
   - 仅作为离线核验、代码/静态表对齐与自动化测试对照的唯一真值依据，严禁杜撰任何无官证数值。

---

## 二、6 份受保护仓库锚点清单（严禁改字节）

定义于 `deploy/conf-overlay/manifest.json#protected_repo_anchors`：

| 相对路径（`services/game-server/conf/`） | 字节数 | SHA-256 | 保护目的 |
|---|---:|---|---|
| `item.xml` | 1,035,073 | `ec963d34edc20022491fbb79946fdfc11fbab87372a3e4c1d556df40ef8d05ab` | 防止旧 `aoz-config` 覆盖撤回 151 新增官方 GID 与 28 扩展 GID |
| `hero.xml` | 44,972 | `9f63f4dcef0ac4b3095fe0d9580c5dab6c30f12b7c80be68664bcf20719cfa80` | 防止撤回 4 名 1.3.885 新增英雄（`218103850–218103853`） |
| `warrior.xml` | 740,183 | `ff6a11acff887b1d9a07bc79d2462737587234cba863407d9fc40981528b73b2` | 防止撤回 60 个 1.3.885 新增兵种 |
| `params.xml` | 116,647 | `c5950b764b659ff6d3200975638c28b55e69dc41e502af22e17e77988749a975` | 防止撤回聊天与城内玩法门槛修订 |
| `fund_payment.xml` | 5,369 | `07e3d506806529b6eeebf1a22258ccb468dec70dc6aab47065372cdf80db5ada` | 锁定基金支付商品配置 |
| `mojo_payment.xml` | 58,291 | `0f3d94aa0b71d5ecc02de68d5d4b147b71fa93573ab4f9f5eecc974c7fd800d5` | 锁定金币支付商品配置 |

---

## 三、20 份必经外置补件登记表（`deploy/conf-overlay/game-server/`）

`XMLConfigLoader`（19 份必经）与 `PaymentConfManager`（1 份必经）共 20 份冷启动必读 XML，全部受 `manifest.json` 与 `overlay.sha256` 锁定：

| # | 相对路径 | 加载读点 | 分类 | 子节点数 | Overlay SHA-256 | 处置说明 |
|---:|---|---|---|---:|---|---|
| 1 | `energy_unlock.xml` | `XMLConfigLoader:1017` | `gameplay_data` | 9 | `2fb0de3d1dc188a24da3e735af2f2c04159b9b3454aac0771cdd60712174c1d3` | 非敏玩法数据，逐字节锁定 |
| 2 | `energy.xml` | `XMLConfigLoader:1024` | `gameplay_data` | 540 | `8a9036c50c37fa8e4c5107653b4d1233c5d6bae20344914d0ac5eb2774d06932` | 非敏玩法数据，逐字节锁定 |
| 3 | `review_pop_url.xml` | `XMLConfigLoader:1478` | `gameplay_data` | 4 | `4c256b9b4200c91417a0e5292e1902be8920b4b1000fb66fc793c27dda40c172` | 非敏评分弹窗配置，逐字节锁定 |
| 4 | `google_config.xml` | `XMLConfigLoader:2436` | `secret_redacted_empty_root` | 0 | `8f80de7a0a4c445a348c9764279c6b6f725941e2877b6d7d25d4961c96c2f92b` | 脱敏 53B 空根占位；禁入库密钥 |
| 5 | `cn_alipay_config.xml` | `XMLConfigLoader:2443` | `secret_redacted_empty_root` | 0 | `8f80de7a0a4c445a348c9764279c6b6f725941e2877b6d7d25d4961c96c2f92b` | 脱敏 53B 空根占位；禁入库密钥 |
| 6 | `cn_wxpay_config.xml` | `XMLConfigLoader:2450` | `live_empty_root` | 0 | `8f80de7a0a4c445a348c9764279c6b6f725941e2877b6d7d25d4961c96c2f92b` | 53B 空根，不杜撰数据 |
| 7 | `expedition_prepare_item.xml` | `XMLConfigLoader:3140` | `live_empty_root` | 0 | `8f80de7a0a4c445a348c9764279c6b6f725941e2877b6d7d25d4961c96c2f92b` | 53B 空根（`e_w_item_c` 缺服务端真源） |
| 8 | `armament_achievement.xml` | `XMLConfigLoader:3283` | `gameplay_data` | 9 | `02eb28cb682467f86d7a1104f54c034bd0aff960e64bb09eb9c1bdd9b8b524b1` | 非敏军备成就表，逐字节锁定 |
| 9 | `armament_box.xml` | `XMLConfigLoader:3294` | `gameplay_data` | 52 | `e7798ae2e377a151f290e0521123e80f4dc6f0a184e6f7d867a136cbbf15a9c1` | 非敏军备宝箱表，逐字节锁定 |
| 10 | `armament_box_certain.xml` | `XMLConfigLoader:3304` | `gameplay_data` | 12 | `7da99b97a2d52b3ff50b0e191129d79718d332277b2590ec3dcb068ba106a0be` | 非敏军备保底表，逐字节锁定 |
| 11 | `armament_details.xml` | `XMLConfigLoader:3312` | `gameplay_data` | 52 | `f23458f59b68c52b981c4e03e11ad0cc67686014784a5084d0801189bf7f8a62` | 非敏军备详情表，逐字节锁定 |
| 12 | `armament_skill.xml` | `XMLConfigLoader:3319` | `gameplay_data` | 78 | `f504780083700f602202dd5ade656ab8e26aac3728a42c8d444c0c11eaa2210e` | 非敏军备技能表，逐字节锁定 |
| 13 | `newminigame/levelUnlockChallenge.xml` | `XMLConfigLoader:3590` | `live_empty_root` | 0 | `8f80de7a0a4c445a348c9764279c6b6f725941e2877b6d7d25d4961c96c2f92b` | 53B 空根，不杜撰数据 |
| 14 | `newminigame/challengeGroup.xml` | `XMLConfigLoader:3597` | `live_empty_root` | 0 | `8f80de7a0a4c445a348c9764279c6b6f725941e2877b6d7d25d4961c96c2f92b` | 53B 空根，不杜撰数据 |
| 15 | `newminigame/emergencyReward.xml` | `XMLConfigLoader:3604` | `live_empty_root` | 0 | `8f80de7a0a4c445a348c9764279c6b6f725941e2877b6d7d25d4961c96c2f92b` | 53B 空根，不杜撰数据 |
| 16 | `newminigame/global.xml` | `XMLConfigLoader:3659` | `gameplay_data` | 4 | `5feb2818d63cea026f42a6a0e0006a032d775ae2d2530d6b2cecdaf601fd08ea` | 非敏小游戏全局配置，逐字节锁定 |
| 17 | `newminigame/actBossEnhanceLevel.xml` | `XMLConfigLoader:3995` | `live_empty_root` | 0 | `8f80de7a0a4c445a348c9764279c6b6f725941e2877b6d7d25d4961c96c2f92b` | 53B 空根（`u_m_e_l_c` 缺服务端真源） |
| 18 | `newminigame/actBossEnhanceSkill.xml` | `XMLConfigLoader:4003` | `live_empty_root` | 0 | `8f80de7a0a4c445a348c9764279c6b6f725941e2877b6d7d25d4961c96c2f92b` | 53B 空根（`u_m_e_c` 缺服务端真源） |
| 19 | `newminigame/item.xml` | `XMLConfigLoader:4011` | `live_empty_root` | 0 | `8f80de7a0a4c445a348c9764279c6b6f725941e2877b6d7d25d4961c96c2f92b` | 53B 空根（`u_m_i_c` 缺服务端真源） |
| 20 | `expeditionPrepare_pay.xml` | `PaymentConfManager:742` | `live_empty_root` | 0 | `8f80de7a0a4c445a348c9764279c6b6f725941e2877b6d7d25d4961c96c2f92b` | 53B 空根，满足支付配置构造必经读点 |

---

## 四、`official_13885/` 直拷 JSON 清单（15 份）

位于 `services/game-server/conf/official_13885/`，全部与官方 1.3.885 `server_config_json/` 逐字节一致：
- 引导与阶段任务（7 份）：`tutorials2.json`、`tutorials3.json`、`tutorials4.json`、`stage_task_c2.json`、`stage_task_c3.json`、`stage_task_c4.json`、`stage_task_c5.json`
- 英雄与地块（2 份）：`heros.json`、`block1.json`
- 小游戏 UI 开放（4 份）：`m_u_o_c.json`、`m_u_o_c_1.json`、`m_u_o_c_2.json`、`m_u_o_c_3.json`
- 混合模式关卡（Item 25 新增 2 份）：`g_l_c.json`（47 行：`-1, 1..46`）、`g_l_c1.json`（47 行：`-1, 1..46`）

---

## 五、旧策划仓 `aoz-config` 归档边界（严禁回灌）

1. **`aoz-config` 冻结归档**：`aoz-config`（`main` `dc133f85d94a5b4b2a1803c8b61bc2520d7d95e5`，对应 2024.04.18 历史快照）已冻结为**只读历史归档**，停止从 `aoz-config/excel` 或 `aoz-config/xml` 向 `aoz-server` 回灌或镜像覆盖。
2. **禁止回灌原因（REQ-M3-01 实证）**：
   - 直接覆盖同名 XML 会撤回 1.3.885 全部新增与修订（包含 151 个官方新增物品 GID、28 个现服扩展物品 GID、4 名新英雄、60 个新兵种、聊天与城内门槛修订、联盟技能/科技 130 级补齐、地块 `gid=30`、剧情 `639–690`、`SameGid`、`deco_block`、`stage_task1` 与 `map_building` 补齐）；
   - 目录镜像还会误删 45+ 份仅服务端存在的 XML/JSON/运行期配置文件；
   - `resource_interval.xml` 对应工作簿存在 8 行 vs 4 行版本分歧，未经仲裁不得重新导出。
3. **后续若需恢复 Excel 工作簿维护入口**：须另开隔离分支先将主服全部增量与冲突回填仲裁并经过三方清单与 SHA-256 校验通过后，方可切换维护入口；在此之前，**`aoz-server/services/game-server/conf` + `deploy/conf-overlay/game-server` 为唯一权威发布真源**。
