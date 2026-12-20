-- ============================================================================
-- V028: Align All 8 Official 1.3.885 Opening / Event Hall Activities
--
-- Official 1.3.885 Event Hall Activities Aligned (idempotent):
--   1. [3075] 荒原对决第9赛季第4轮 (CampaignFight — already active in Batch6Wave53AService, weight=105)
--   2. [3035] 幸存挑战 (NewbieActivitiesLink / AcClActivityManager, id=9100027, icon_newbieLink, theme=9)
--   3. [1055] 限定特供 (ContinuePay / DailyPay, id=9100010, icon_dailypay — align official title/desc)
--   4. [1021] 周末资源热卖 (HotSale, id=9100008, icon_hotsale — align official title/desc)
--   5. [1032] 成长基金 (OpenFund / OpenFundActivityManager, id=9100028, icon=mojoicon_1, bg=activity_growthfund)
--   6. [3100] 新指挥官礼包-凯蒂 (KaiDiNew / FirstPurchaseKaidiService, id=9100030, icon_novicepack_1, weight=100)
--   7. [1011] 生化暴动 (AllianceBoss / territoryBoss — seed active current-week alliance_boss_global_state)
--   8. [1087] 最强时空指挥官 (SuperCycle / SuperCycleActivityManager, id=9100029, icon_crossserver +
--             doomsday_cross_kingdom_war.super_cycle_time / super_cycle_war / super_cycle_war_realm SpaceWar preview)
-- ============================================================================

SET NAMES utf8mb4;

SET @v028_now_ms      = UNIX_TIMESTAMP() * 1000;
SET @v028_begin_ms    = (UNIX_TIMESTAMP() - 86400) * 1000;
SET @v028_end_ms      = (UNIX_TIMESTAMP() + 365 * 86400) * 1000;
SET @v028_cur_mon_ms  = UNIX_TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL WEEKDAY(CURDATE()) DAY)) * 1000;
SET @v028_next_mon_ms = UNIX_TIMESTAMP(DATE_ADD(DATE_SUB(CURDATE(), INTERVAL WEEKDAY(CURDATE()) DAY), INTERVAL 7 DAY)) * 1000;

-- ============================================================================
-- 1. Align activity_type_weight to official Event Hall display ordering
-- ============================================================================
INSERT INTO doomsday_activity.activity_type_weight (type_id, name, weight) VALUES
  (3075, '荒原对决',         105),
  (3035, '幸存挑战',         104),
  (1055, '限定特供',         103),
  (1021, '周末资源热卖',     102),
  (1032, '成长基金',         101),
  (3100, '新指挥官礼包-凯蒂', 100),
  (1011, '生化暴动',          99),
  (1087, '最强时空指挥官',    98)
ON DUPLICATE KEY UPDATE name = VALUES(name), weight = VALUES(weight);

-- ============================================================================
-- 2. Align #3 [1055] 限定特供 (id=9100010) official CN/EN title & description
-- ============================================================================
UPDATE doomsday_activity.activity
   SET name = '限定特供',
       description = '天天领豪礼，为繁荣发展助力',
       last_change_time = @v028_now_ms
 WHERE id = 9100010 AND type = 1055;

UPDATE doomsday_activity.activity_data
   SET xml_data = _utf8mb4'<?xml version="1.0" encoding="UTF-8"?><root><text><item><id>1</id><zh_CN>限定特供</zh_CN><zh_TW>限定特供</zh_TW><en_US>Limited Special Offer</en_US></item><item><id>2</id><zh_CN>天天领豪礼，为繁荣发展助力</zh_CN><zh_TW>天天領豪禮，為繁榮發展助力</zh_TW><en_US>Claim daily rewards to boost your city''s prosperity!</en_US></item><item><id>3</id><zh_CN>每日充值满300黄金即可解锁当日奖励。</zh_CN><zh_TW>每日儲值滿300黃金即可解鎖當日獎勵。</zh_TW><en_US>Recharge 300 Gold daily to unlock each day''s reward.</en_US></item><item><id>4</id><zh_CN>累计充值满$0黄金可领取全部超值奖励！</zh_CN><zh_TW>累計儲值滿$0黃金可領取全部超值獎勵！</zh_TW><en_US>Recharge $0 Gold in total to unlock all bonus rewards!</en_US></item><item><id>6</id><zh_CN>5</zh_CN><zh_TW>5</zh_TW><en_US>5</en_US></item><item><id>101</id><zh_CN>第1天充值达标奖励</zh_CN><en_US>Day 1 Recharge Reward</en_US></item><item><id>102</id><zh_CN>第2天充值达标奖励</zh_CN><en_US>Day 2 Recharge Reward</en_US></item><item><id>103</id><zh_CN>第3天充值达标奖励</zh_CN><en_US>Day 3 Recharge Reward</en_US></item><item><id>104</id><zh_CN>第4天充值达标奖励</zh_CN><en_US>Day 4 Recharge Reward</en_US></item><item><id>105</id><zh_CN>第5天充值达标奖励</zh_CN><en_US>Day 5 Recharge Reward</en_US></item><item><id>106</id><zh_CN>第6天充值达标奖励</zh_CN><en_US>Day 6 Recharge Reward</en_US></item><item><id>107</id><zh_CN>第7天充值达标奖励</zh_CN><en_US>Day 7 Recharge Reward</en_US></item><item><id>201</id><zh_CN>累计充值1档奖励</zh_CN><en_US>Total Tier 1 Reward</en_US></item><item><id>202</id><zh_CN>累计充值2档奖励</zh_CN><en_US>Total Tier 2 Reward</en_US></item><item><id>203</id><zh_CN>累计充值3档奖励</zh_CN><en_US>Total Tier 3 Reward</en_US></item><item><id>204</id><zh_CN>累计充值4档奖励</zh_CN><en_US>Total Tier 4 Reward</en_US></item></text><base_image><item><icon>icon_dailypay</icon><bg>dailypay_new</bg><banner>dailypay_new</banner></item></base_image><constants><item><ifcontinue>1</ifcontinue><ifclose>0</ifclose></item></constants><task><item><day>1</day><pay>300</pay><reward>67240178,1,3;67240022,2,2</reward><text_id>101</text_id><effect>0</effect></item><item><day>2</day><pay>300</pay><reward>67240179,1,1;67240022,2,3</reward><text_id>102</text_id><effect>0</effect></item><item><day>3</day><pay>300</pay><reward>67240179,1,2;67240195,1,2</reward><text_id>103</text_id><effect>1</effect></item><item><day>4</day><pay>300</pay><reward>67240179,1,2;67240022,3,2</reward><text_id>104</text_id><effect>0</effect></item><item><day>5</day><pay>300</pay><reward>67240179,1,3;67436554,1,1</reward><text_id>105</text_id><effect>0</effect></item><item><day>6</day><pay>300</pay><reward>67240179,1,3;67240220,1,2</reward><text_id>106</text_id><effect>0</effect></item><item><day>7</day><pay>300</pay><reward>67240179,1,5;67240220,2,2;67240233,1,2</reward><text_id>107</text_id><effect>1</effect></item></task><task_2><item><rank>1</rank><pay>1000</pay><reward>67240179,1,3;67240022,2,5</reward><text_id>201</text_id><effect>0</effect></item><item><rank>2</rank><pay>3000</pay><reward>67240179,1,6;67436554,1,2</reward><text_id>202</text_id><effect>0</effect></item><item><rank>3</rank><pay>8000</pay><reward>67240179,1,12;67240220,2,3</reward><text_id>203</text_id><effect>1</effect></item><item><rank>4</rank><pay>20000</pay><reward>67240179,1,25;67240233,2,4</reward><text_id>204</text_id><effect>1</effect></item></task_2></root>',
       last_change_time = @v028_now_ms
 WHERE activity_id = 9100010;

-- ============================================================================
-- 3. Align #4 [1021] 周末资源热卖 (id=9100008) official CN/EN title & desc
-- ============================================================================
UPDATE doomsday_activity.activity
   SET name = '周末资源热卖',
       description = '特惠末日物资，助你加固堡垒',
       last_change_time = @v028_now_ms
 WHERE id = 9100008 AND type = 1021;

UPDATE doomsday_activity.activity_data
   SET xml_data = _utf8mb4'<?xml version="1.0" encoding="UTF-8"?><root><text><item><id>1</id><zh_CN>周末资源热卖</zh_CN><zh_TW>週末資源熱賣</zh_TW><en_US>Weekend Resource Sale</en_US></item><item><id>2</id><zh_CN>特惠末日物资，助你加固堡垒</zh_CN><zh_TW>特惠末日物資，助你加固堡壘</zh_TW><en_US>Discounted doomsday supplies to fortify your stronghold!</en_US></item><item><id>3</id><zh_CN>点击购买心仪折扣道具，每项道具限购指定次数。</zh_CN><zh_TW>點擊購買心儀折扣道具，每項道具限購指定次數。</zh_TW><en_US>Grab discounted supplies before purchase limits run out.</en_US></item></text><base_image><item><icon>icon_hotsale</icon><bg>activity_equiptgift</bg><banner>activity_equiptgift</banner></item></base_image><shop><item><item_id>1</item_id><item>67240179,1,1</item><max>20</max><original>1000</original><price>500</price><min_lvl>1</min_lvl><max_lvl>40</max_lvl><special_item>1</special_item></item><item><item_id>2</item_id><item>67240178,1,5</item><max>30</max><original>500</original><price>200</price><min_lvl>1</min_lvl><max_lvl>40</max_lvl><special_item>0</special_item></item><item><item_id>3</item_id><item>67240022,2,5</item><max>30</max><original>600</original><price>250</price><min_lvl>1</min_lvl><max_lvl>40</max_lvl><special_item>0</special_item></item><item><item_id>4</item_id><item>67240001,3,1</item><max>10</max><original>1000</original><price>500</price><min_lvl>1</min_lvl><max_lvl>40</max_lvl><special_item>0</special_item></item><item><item_id>5</item_id><item>67240008,3,1</item><max>15</max><original>800</original><price>350</price><min_lvl>1</min_lvl><max_lvl>40</max_lvl><special_item>0</special_item></item><item><item_id>6</item_id><item>67240110,6,2</item><max>30</max><original>500</original><price>200</price><min_lvl>1</min_lvl><max_lvl>40</max_lvl><special_item>0</special_item></item><item><item_id>7</item_id><item>67240092,6,2</item><max>30</max><original>500</original><price>200</price><min_lvl>1</min_lvl><max_lvl>40</max_lvl><special_item>0</special_item></item><item><item_id>8</item_id><item>67436554,1,2</item><max>15</max><original>1200</original><price>600</price><min_lvl>1</min_lvl><max_lvl>40</max_lvl><special_item>1</special_item></item></shop></root>',
       last_change_time = @v028_now_ms
 WHERE activity_id = 9100008;

-- ============================================================================
-- 4. Clean deterministic V028 activity IDs (9100027..9100029) before re-insert
-- ============================================================================
DELETE FROM doomsday_activity.activity_data   WHERE activity_id IN (9100027, 9100028, 9100029);
DELETE FROM doomsday_activity.activity_server WHERE activity_id IN (9100027, 9100028, 9100029);
DELETE FROM doomsday_activity.activity        WHERE id          IN (9100027, 9100028, 9100029);

-- ============================================================================
-- 5. Seed #2 [3035] 幸存挑战 (id=9100027, NewbieActivitiesLink / AcClActivityConf)
-- ============================================================================
INSERT INTO doomsday_activity.activity (id, type, name, description, begin_time, end_time, last_change_time, visible, ind, status, file_name, random_file_name, preview_time, endview_time, is_notice, scrap, recommend, recommend_begin_time, recommend_end_time)
VALUES (9100027, 3035, '幸存挑战', '完成连线任务，获取丰厚奖励！', @v028_begin_ms, @v028_end_ms, @v028_now_ms, 1, 2, 1, 'v028_3035.xlsx', 'v028_9100027', 0, 0, 0, 0, 0, 0, 0);
INSERT INTO doomsday_activity.activity_server (id, activity_id, server_id, enable)
VALUES (9100027, 9100027, 1, 1);
INSERT INTO doomsday_activity.activity_data (activity_id, xml_data, last_change_time, enable)
VALUES (9100027, _utf8mb4'<?xml version="1.0" encoding="UTF-8"?><root>
<text>
  <item><id>1</id><zh_CN>幸存挑战</zh_CN><zh_TW>倖存挑戰</zh_TW><en_US>Survival Challenge</en_US></item>
  <item><id>2</id><zh_CN>完成连线任务，获取丰厚奖励！</zh_CN><zh_TW>完成連線任務，獲取豐厚獎勵！</zh_TW><en_US>Complete linked missions to earn great rewards!</en_US></item>
  <item><id>3</id><zh_CN>完成连线任务达成连线收集星星，领取海量奖励！</zh_CN><zh_TW>完成連線任務達成連線收集星星，領取海量獎勵！</zh_TW><en_US>Complete tasks in a line to collect stars and claim rewards!</en_US></item>
  <item><id>100</id><zh_CN>幸存挑战未领取奖励补发</zh_CN><en_US>Survival Challenge Unclaimed Rewards</en_US></item>
  <item><id>101</id><zh_CN>幸存挑战已结束，您未领取的星星进度奖励已通过邮件补发，请查收！</zh_CN><en_US>Survival Challenge has ended. Unclaimed star rewards are enclosed!</en_US></item>
  <item><id>1001_t</id><zh_CN>累计登录</zh_CN><en_US>Login</en_US></item>
  <item><id>1001_d</id><zh_CN>累计登录游戏$0天 ($1)</zh_CN><en_US>Log in for $0 day(s) ($1)</en_US></item>
  <item><id>1002_t</id><zh_CN>采集粮食</zh_CN><en_US>Gather Food</en_US></item>
  <item><id>1002_d</id><zh_CN>世界地图采集粮食$0 ($1)</zh_CN><en_US>Gather $0 Food on World Map ($1)</en_US></item>
  <item><id>1003_t</id><zh_CN>采集石油</zh_CN><en_US>Gather Oil</en_US></item>
  <item><id>1003_d</id><zh_CN>世界地图采集石油$0 ($1)</zh_CN><en_US>Gather $0 Oil on World Map ($1)</en_US></item>
  <item><id>1004_t</id><zh_CN>击杀丧尸</zh_CN><en_US>Kill Zombies</en_US></item>
  <item><id>1004_d</id><zh_CN>世界地图击杀丧尸$0次 ($1)</zh_CN><en_US>Kill $0 World Map zombies ($1)</en_US></item>
  <item><id>1005_t</id><zh_CN>使用加速</zh_CN><en_US>Use Speedups</en_US></item>
  <item><id>1005_d</id><zh_CN>累计使用加速$0分钟 ($1)</zh_CN><en_US>Use $0 min of Speedups ($1)</en_US></item>
  <item><id>1006_t</id><zh_CN>消耗黄金</zh_CN><en_US>Spend Gold</en_US></item>
  <item><id>1006_d</id><zh_CN>累计消耗$0黄金 ($1)</zh_CN><en_US>Spend $0 Gold ($1)</en_US></item>
  <item><id>1008_t</id><zh_CN>购买礼包</zh_CN><en_US>Buy Pack</en_US></item>
  <item><id>1008_d</id><zh_CN>购买任意礼包$0次 ($1)</zh_CN><en_US>Purchase any pack $0 time(s) ($1)</en_US></item>
  <item><id>1009_t</id><zh_CN>联盟帮助</zh_CN><en_US>Alliance Help</en_US></item>
  <item><id>1009_d</id><zh_CN>协助盟友$0次 ($1)</zh_CN><en_US>Help allies $0 time(s) ($1)</en_US></item>
  <item><id>1010_t</id><zh_CN>联盟捐献</zh_CN><en_US>Alliance Donate</en_US></item>
  <item><id>1010_d</id><zh_CN>联盟科技捐献$0次 ($1)</zh_CN><en_US>Donate to Alliance Tech $0 time(s) ($1)</en_US></item>
  <item><id>1011_t</id><zh_CN>高级招募</zh_CN><en_US>Elite Recruit</en_US></item>
  <item><id>1011_d</id><zh_CN>进行副官高级招募$0次 ($1)</zh_CN><en_US>Perform Elite Officer Recruit $0 time(s) ($1)</en_US></item>
  <item><id>1012_t</id><zh_CN>材料加工</zh_CN><en_US>Craft Materials</en_US></item>
  <item><id>1012_d</id><zh_CN>加工装备材料$0次 ($1)</zh_CN><en_US>Process equipment materials $0 time(s) ($1)</en_US></item>
  <item><id>1013_t</id><zh_CN>副官升级</zh_CN><en_US>Officer XP</en_US></item>
  <item><id>1013_d</id><zh_CN>消耗副官经验$0 ($1)</zh_CN><en_US>Use $0 Officer XP ($1)</en_US></item>
  <item><id>1018_t</id><zh_CN>废墟探索</zh_CN><en_US>Explore Ruins</en_US></item>
  <item><id>1018_d</id><zh_CN>进行废墟探索$0次 ($1)</zh_CN><en_US>Explore Ruins $0 time(s) ($1)</en_US></item>
  <item><id>1026_t</id><zh_CN>黄金队列</zh_CN><en_US>Gold Queue</en_US></item>
  <item><id>1026_d</id><zh_CN>激活永久黄金建造队列 ($1)</zh_CN><en_US>Activate Permanent Gold Build Queue ($1)</en_US></item>
  <item><id>1027_t</id><zh_CN>提升战力</zh_CN><en_US>Reach Power</en_US></item>
  <item><id>1027_d</id><zh_CN>总战力达到$0 ($1)</zh_CN><en_US>Reach $0 Total Battle Power ($1)</en_US></item>
  <item><id>1028_t</id><zh_CN>消耗体力</zh_CN><en_US>Use Stamina</en_US></item>
  <item><id>1028_d</id><zh_CN>累计消耗指挥官体力$0点 ($1)</zh_CN><en_US>Spend $0 Commander Stamina ($1)</en_US></item>
</text>
<base_image>
  <item><icon>icon_newbieLink</icon><bg>activity_newbie_line</bg><banner>activity_newbie_line</banner><type>1</type><theme>9</theme><hide>0</hide><minCityLv>1</minCityLv><durationDays>7</durationDays></item>
</base_image>
<tasks>
  <item><id>10001</id><type>1001</type><requirement>1</requirement><icon>icon_power</icon><location>0</location><jump>0</jump><rewards>67240022,1,3;67240110,3,2</rewards></item>
  <item><id>10002</id><type>1004</type><requirement>3</requirement><icon>icon_npc</icon><location>1</location><jump>0</jump><rewards>67240022,1,3;67240178,1,2</rewards></item>
  <item><id>10003</id><type>1009</type><requirement>5</requirement><icon>icon_201326626</icon><location>2</location><jump>0</jump><rewards>67240036,1,3;67240092,3,2</rewards></item>
  <item><id>10004</id><type>1010</type><requirement>5</requirement><icon>icon_201326679</icon><location>3</location><jump>0</jump><rewards>67240078,1,3;67240110,3,2</rewards></item>
  <item><id>10005</id><type>1002</type><requirement>50000</requirement><icon>icon_201326594</icon><location>4</location><jump>0</jump><rewards>67240110,4,2;67240022,1,3</rewards></item>
  <item><id>10006</id><type>1003</type><requirement>50000</requirement><icon>icon_201326598</icon><location>5</location><jump>0</jump><rewards>67240092,4,2;67240022,1,3</rewards></item>
  <item><id>10007</id><type>1005</type><requirement>60</requirement><icon>icon_50462777</icon><location>6</location><jump>0</jump><rewards>67240022,2,2;67240178,1,2</rewards></item>
  <item><id>10008</id><type>1011</type><requirement>3</requirement><icon>icon_67240179</icon><location>7</location><jump>0</jump><rewards>67240179,1,1;67240177,2,2</rewards></item>
  <item><id>10009</id><type>1027</type><requirement>10000</requirement><icon>icon_train</icon><location>8</location><jump>0</jump><rewards>67240064,2,2;67240178,1,2</rewards></item>
  <item><id>10010</id><type>1028</type><requirement>50</requirement><icon>icon_201326603</icon><location>9</location><jump>0</jump><rewards>67240022,2,2;67240110,4,2</rewards></item>
  <item><id>10011</id><type>1013</type><requirement>3000</requirement><icon>icon_67240177</icon><location>10</location><jump>0</jump><rewards>67240177,2,3;67240178,1,2</rewards></item>
  <item><id>10012</id><type>1012</type><requirement>5</requirement><icon>icon_trade</icon><location>11</location><jump>0</jump><rewards>67240195,1,2;67240022,1,3</rewards></item>
  <item><id>10013</id><type>1006</type><requirement>500</requirement><icon>icon_cost</icon><location>12</location><jump>0</jump><rewards>67174413,0,200;67240022,2,2</rewards></item>
  <item><id>10014</id><type>1018</type><requirement>2</requirement><icon>icon_kill</icon><location>13</location><jump>0</jump><rewards>67240178,1,3;67240092,4,2</rewards></item>
  <item><id>10015</id><type>1008</type><requirement>1</requirement><icon>icon_buy</icon><location>14</location><jump>0</jump><rewards>67240179,1,2;67240022,2,3</rewards></item>
  <item><id>10016</id><type>1026</type><requirement>1</requirement><icon>icon_newgold2</icon><location>15</location><jump>0</jump><rewards>67240179,1,2;67174413,0,300</rewards></item>
</tasks>
<line_rewards>
  <item><id>1</id><taskid>10001,10002,10003,10004</taskid><rewards>67240178,1,3</rewards></item>
  <item><id>2</id><taskid>10005,10006,10007,10008</taskid><rewards>67240178,1,3</rewards></item>
  <item><id>3</id><taskid>10009,10010,10011,10012</taskid><rewards>67240178,1,3</rewards></item>
  <item><id>4</id><taskid>10013,10014,10015,10016</taskid><rewards>67240178,1,3</rewards></item>
  <item><id>5</id><taskid>10001,10005,10009,10013</taskid><rewards>67240022,2,2</rewards></item>
  <item><id>6</id><taskid>10002,10006,10010,10014</taskid><rewards>67240022,2,2</rewards></item>
  <item><id>7</id><taskid>10003,10007,10011,10015</taskid><rewards>67240022,2,2</rewards></item>
  <item><id>8</id><taskid>10004,10008,10012,10016</taskid><rewards>67240022,2,2</rewards></item>
  <item><id>9</id><taskid>10001,10006,10011,10016</taskid><rewards>67240179,1,1</rewards></item>
  <item><id>10</id><taskid>10004,10007,10010,10013</taskid><rewards>67240179,1,1</rewards></item>
</line_rewards>
<progress_reward>
  <item><Number>2</Number><reward>67174413,0,500;67240179,1,2</reward></item>
  <item><Number>5</Number><reward>67174413,0,1000;67240179,1,5</reward></item>
  <item><Number>8</Number><reward>67174413,0,2000;67240179,1,8;67240220,2,2</reward></item>
  <item><Number>10</Number><reward>67174413,0,5000;67240179,1,15;67240220,3,3</reward></item>
</progress_reward>
</root>', @v028_now_ms, 1);

-- ============================================================================
-- 6. Seed #5 [1032] 成长基金 (id=9100028, OpenFund / OpenFundActivityConf)
-- ============================================================================
INSERT INTO doomsday_activity.activity (id, type, name, description, begin_time, end_time, last_change_time, visible, ind, status, file_name, random_file_name, preview_time, endview_time, is_notice, scrap, recommend, recommend_begin_time, recommend_end_time)
VALUES (9100028, 1032, '成长基金', '一次投入，伴随成长', @v028_begin_ms, @v028_end_ms, @v028_now_ms, 1, 5, 1, 'v028_1032.xlsx', 'v028_9100028', 0, 0, 0, 0, 0, 0, 0);
INSERT INTO doomsday_activity.activity_server (id, activity_id, server_id, enable)
VALUES (9100028, 9100028, 1, 1);
INSERT INTO doomsday_activity.activity_data (activity_id, xml_data, last_change_time, enable)
VALUES (9100028, _utf8mb4'<?xml version="1.0" encoding="UTF-8"?><root>
<text>
  <item><id>1</id><zh_CN>成长基金</zh_CN><zh_TW>成長基金</zh_TW><en_US>Growth Fund</en_US></item>
  <item><id>2</id><zh_CN>一次投入，伴随成长</zh_CN><zh_TW>一次投入，伴隨成長</zh_TW><en_US>Invest once, reap rewards as you grow!</en_US></item>
  <item><id>3</id><zh_CN>购买成长基金后，主城达到指定等级即可领取丰厚黄金返利！</zh_CN><zh_TW>購買成長基金後，主城達到指定等級即可領取豐厚黃金返利！</zh_TW><en_US>Purchase the Growth Fund and reach target City Levels to claim massive Gold rebates!</en_US></item>
</text>
<base_image>
  <item><icon>mojoicon_1</icon><bg>activity_growthfund</bg><banner>activity_growthfund</banner></item>
</base_image>
<time>
  <item><time1>0</time1><time2>720</time2></item>
</time>
<rules>
  <item><level>5</level><reward>67174413,0,1000</reward></item>
  <item><level>7</level><reward>67174413,0,1500</reward></item>
  <item><level>9</level><reward>67174413,0,2000</reward></item>
  <item><level>11</level><reward>67174413,0,3000</reward></item>
  <item><level>13</level><reward>67174413,0,4000</reward></item>
  <item><level>15</level><reward>67174413,0,5000</reward></item>
  <item><level>17</level><reward>67174413,0,6500</reward></item>
  <item><level>19</level><reward>67174413,0,8000</reward></item>
  <item><level>20</level><reward>67174413,0,10000</reward></item>
</rules>
</root>', @v028_now_ms, 1);

-- ============================================================================
-- 7. Seed #7 [1011] 生化暴动 (doomsday_game1.alliance_boss_global_state)
--    Official weekly schedule: Mon 00:00 -> Sun 18:00 (end_time = +7d - 6h),
--    reward_time = Mon 00:00 (+7d). If current week already past Sun 18:00,
--    align to next Monday's window so it is never expired.
-- ============================================================================
SET @v028_boss_start_ms = IF(@v028_now_ms >= (@v028_cur_mon_ms + 7 * 86400000 - 6 * 3600000), @v028_next_mon_ms, @v028_cur_mon_ms);
SET @v028_boss_end_ms   = @v028_boss_start_ms + 7 * 86400000 - 6 * 3600000;
SET @v028_boss_rwd_ms   = @v028_boss_start_ms + 7 * 86400000;

INSERT INTO doomsday_game1.alliance_boss_global_state
  (start_time, end_time, reward_time, send_reward, has_send_unopen_mail, final_wave_alliance, final_wave_time, final_wave_week_count, increase_rate)
SELECT @v028_boss_start_ms, @v028_boss_end_ms, @v028_boss_rwd_ms, 0, 0, 0, 0, 0, 0
  FROM DUAL
 WHERE NOT EXISTS (
   SELECT 1 FROM doomsday_game1.alliance_boss_global_state
    WHERE send_reward = 0 AND end_time > @v028_now_ms
 );

-- ============================================================================
-- 8. Seed #8 [1087] 最强时空指挥官 (id=9100029, SuperCycle / SuperCycleActivityConf)
--    + doomsday_cross_kingdom_war.super_cycle_time / super_cycle_war / super_cycle_war_realm
--    SpaceWar preview for next Monday 00:00 (matches official screenshot "后开启")
-- ============================================================================
INSERT INTO doomsday_activity.activity (id, type, name, description, begin_time, end_time, last_change_time, visible, ind, status, file_name, random_file_name, preview_time, endview_time, is_notice, scrap, recommend, recommend_begin_time, recommend_end_time)
VALUES (9100029, 1087, '最强时空指挥官', '完成活动目标，获取积分，争做最强时空指挥官', @v028_begin_ms, @v028_end_ms, @v028_now_ms, 1, 8, 1, 'v028_1087.xlsx', 'v028_9100029', 0, 0, 0, 0, 0, 0, 0);
INSERT INTO doomsday_activity.activity_server (id, activity_id, server_id, enable)
VALUES (9100029, 9100029, 1, 1);
INSERT INTO doomsday_activity.activity_data (activity_id, xml_data, last_change_time, enable)
VALUES (9100029, _utf8mb4'<?xml version="1.0" encoding="UTF-8"?><root>
<text>
  <item><id>1</id><zh_CN>最强时空指挥官</zh_CN><zh_TW>最強時空指揮官</zh_TW><en_US>Strongest Void Commander</en_US></item>
  <item><id>2</id><zh_CN>完成活动目标，获取积分，争做最强时空指挥官</zh_CN><zh_TW>完成活動目標，獲取積分，爭做最強時空指揮官</zh_TW><en_US>Complete event goals to earn points and become the Strongest Void Commander!</en_US></item>
  <item><id>3</id><zh_CN>最强时空指挥官跨服竞赛共分5个阶段，完成各阶段目标获取海量积分，争夺跨服个人、联盟与王国排行至高荣誉！</zh_CN><en_US>Compete across 5 stages against commanders from another world for Personal, Alliance, and Nation rankings!</en_US></item>
  <item><id>201</id><zh_CN>最强指挥官</zh_CN><en_US>Strongest Commander</en_US></item>
  <item><id>202</id><zh_CN>完成活动目标，获取积分，争做最强指挥官</zh_CN><en_US>Complete event goals to become the Strongest Commander!</en_US></item>
  <item><id>203</id><zh_CN>战力提升</zh_CN><en_US>Power Upgrade</en_US></item>
  <item><id>204</id><zh_CN>升级建筑与科技提升战力获取积分</zh_CN><en_US>Increase power via buildings and tech to earn points</en_US></item>
  <item><id>205</id><zh_CN>部队招募</zh_CN><en_US>Troop Recruitment</en_US></item>
  <item><id>206</id><zh_CN>训练各兵种士兵获取积分</zh_CN><en_US>Recruit soldiers to earn points</en_US></item>
  <item><id>207</id><zh_CN>击杀敌军</zh_CN><en_US>Kill Event</en_US></item>
  <item><id>208</id><zh_CN>消灭敌军士兵获取积分</zh_CN><en_US>Defeat enemy troops to earn points</en_US></item>
  <item><id>209</id><zh_CN>资源采集</zh_CN><en_US>Resource Gathering</en_US></item>
  <item><id>210</id><zh_CN>前往世界地图采集资源获取积分</zh_CN><en_US>Gather resources on the world map to earn points</en_US></item>
  <item><id>211</id><zh_CN>击杀丧尸</zh_CN><en_US>Zombie Hunting</en_US></item>
  <item><id>212</id><zh_CN>击杀世界地图丧尸获取积分</zh_CN><en_US>Kill world map zombies to earn points</en_US></item>
  <item><id>213</id><zh_CN>阶段</zh_CN><en_US>Stage</en_US></item>
  <item><id>215</id><zh_CN>恭喜在【{0}】阶段获得{1}积分，请查收阶段奖励！</zh_CN><en_US>You earned {1} pts in [{0}]. Claim your reward!</en_US></item>
  <item><id>216</id><zh_CN>最强指挥官排名奖励</zh_CN><en_US>Strongest Commander Rank Reward</en_US></item>
  <item><id>217</id><zh_CN>恭喜在【{0}】阶段排名第{1}名！</zh_CN><en_US>You ranked #{1} in [{0}]!</en_US></item>
  <item><id>218</id><zh_CN>恭喜在最强指挥官总榜排名第{0}名！</zh_CN><en_US>You ranked #{0} overall!</en_US></item>
  <item><id>219</id><zh_CN>本阶段前十名已揭晓</zh_CN><en_US>Stage Top 10 announced</en_US></item>
  <item><id>220</id><zh_CN>最终阶段前十名已揭晓</zh_CN><en_US>Final Stage Top 10 announced</en_US></item>
  <item><id>221</id><zh_CN>最强指挥官榜首</zh_CN><en_US>Strongest Commander Rankings</en_US></item>
  <item><id>222</id><zh_CN>总榜前十名已揭晓</zh_CN><en_US>Overall Top 10 announced</en_US></item>
  <item><id>223</id><zh_CN>完成活动目标，获取积分，争做最强指挥官！</zh_CN><en_US>Complete event goals to become the Strongest Commander!</en_US></item>
  <item><id>301</id><zh_CN>最强时空指挥官</zh_CN><zh_TW>最強時空指揮官</zh_TW><en_US>Strongest Void Commander</en_US></item>
  <item><id>302</id><zh_CN>完成活动目标，获取积分，争做最强时空指挥官</zh_CN><zh_TW>完成活動目標，獲取積分，爭做最強時空指揮官</zh_TW><en_US>Complete event goals to earn points and become the Strongest Void Commander</en_US></item>
  <item><id>303</id><zh_CN>战力提升</zh_CN><en_US>Power Upgrade</en_US></item>
  <item><id>304</id><zh_CN>升级建筑、科技与装备提升战力获取积分</zh_CN><en_US>Upgrade buildings, tech, and gear for points</en_US></item>
  <item><id>305</id><zh_CN>部队招募</zh_CN><en_US>Troop Recruitment</en_US></item>
  <item><id>306</id><zh_CN>训练士兵获取阶段积分</zh_CN><en_US>Recruit soldiers to earn stage points</en_US></item>
  <item><id>307</id><zh_CN>时空之门</zh_CN><en_US>Void War</en_US></item>
  <item><id>308</id><zh_CN>穿越时空之门消灭敌国部队获取海量积分</zh_CN><en_US>Cross the Void Portal and defeat enemy forces for massive points</en_US></item>
  <item><id>309</id><zh_CN>资源采集</zh_CN><en_US>Resource Gathering</en_US></item>
  <item><id>310</id><zh_CN>在世界地图采集资源获取积分</zh_CN><en_US>Gather resources on the world map for points</en_US></item>
  <item><id>311</id><zh_CN>击杀丧尸</zh_CN><en_US>Zombie Hunting</en_US></item>
  <item><id>312</id><zh_CN>击杀世界地图丧尸获取积分</zh_CN><en_US>Hunt zombies on the world map for points</en_US></item>
  <item><id>313</id><zh_CN>阶段</zh_CN><en_US>Stage</en_US></item>
  <item><id>315</id><zh_CN>恭喜在最强时空指挥官【{0}】获得{1}积分！</zh_CN><en_US>You earned {1} pts in Void Commander [{0}]!</en_US></item>
  <item><id>316</id><zh_CN>最强时空指挥官排名奖励</zh_CN><en_US>Strongest Void Commander Rank Reward</en_US></item>
  <item><id>317</id><zh_CN>恭喜在【{0}】阶段排名第{1}名！</zh_CN><en_US>You ranked #{1} in [{0}]!</en_US></item>
  <item><id>318</id><zh_CN>恭喜在最强时空指挥官总榜排名第{0}名！</zh_CN><en_US>You ranked #{0} overall in Void Commander!</en_US></item>
  <item><id>319</id><zh_CN>本阶段前十名已揭晓</zh_CN><en_US>Stage Top 10 announced</en_US></item>
  <item><id>320</id><zh_CN>最终阶段前十名已揭晓</zh_CN><en_US>Final Stage Top 10 announced</en_US></item>
  <item><id>321</id><zh_CN>最强时空指挥官总榜</zh_CN><en_US>Strongest Void Commander Rankings</en_US></item>
  <item><id>322</id><zh_CN>跨服总榜前十名已揭晓</zh_CN><en_US>Cross-Server Top 10 announced</en_US></item>
  <item><id>323</id><zh_CN>活动共持续7天，分多个阶段进行，你将与来自其他世界的指挥官进行跨服比拼，争夺“最强时空指挥官”的至高荣誉！</zh_CN><en_US>Lasts 7 days across multiple stages. Compete cross-server for the supreme title of Strongest Void Commander!</en_US></item>
  <item><id>324</id><zh_CN>最强时空指挥官联盟排名奖励</zh_CN><en_US>Void Commander Alliance Rank Reward</en_US></item>
  <item><id>325</id><zh_CN>恭喜联盟在最强时空指挥官排名第{0}名！</zh_CN><en_US>Your Alliance ranked #{0} in Void Commander!</en_US></item>
  <item><id>326</id><zh_CN>最强时空指挥官王国胜利奖励</zh_CN><en_US>Void Commander Nation Victory Reward</en_US></item>
  <item><id>327</id><zh_CN>恭喜我方王国在最强时空指挥官中胜出！</zh_CN><en_US>Our Nation won the Void Commander event!</en_US></item>
  <item><id>328</id><zh_CN>最强时空指挥官王国参与奖励</zh_CN><en_US>Void Commander Nation Participation Reward</en_US></item>
  <item><id>329</id><zh_CN>感谢参与最强时空指挥官跨服比拼！</zh_CN><en_US>Thank you for participating in Strongest Void Commander!</en_US></item>
  <item><id>330</id><zh_CN>最强时空指挥官</zh_CN><en_US>Strongest Void Commander</en_US></item>
  <item><id>331</id><zh_CN>本期最强时空指挥官已圆满结束</zh_CN><en_US>This round of Strongest Void Commander has ended</en_US></item>
  <item><id>401</id><zh_CN>最强激战指挥官</zh_CN><en_US>Strongest Frenzy Commander</en_US></item>
  <item><id>402</id><zh_CN>完成活动目标，获取积分，争做最强激战指挥官</zh_CN><en_US>Complete goals to become Strongest Frenzy Commander</en_US></item>
  <item><id>403</id><zh_CN>战力提升</zh_CN><en_US>Power Upgrade</en_US></item>
  <item><id>404</id><zh_CN>提升战力获取积分</zh_CN><en_US>Increase power for points</en_US></item>
  <item><id>405</id><zh_CN>部队招募</zh_CN><en_US>Troop Recruitment</en_US></item>
  <item><id>406</id><zh_CN>招募士兵获取积分</zh_CN><en_US>Recruit soldiers for points</en_US></item>
  <item><id>407</id><zh_CN>击杀敌军</zh_CN><en_US>Kill Event</en_US></item>
  <item><id>408</id><zh_CN>消灭敌军获取积分</zh_CN><en_US>Defeat enemies for points</en_US></item>
  <item><id>409</id><zh_CN>资源采集</zh_CN><en_US>Resource Gathering</en_US></item>
  <item><id>410</id><zh_CN>采集资源获取积分</zh_CN><en_US>Gather resources for points</en_US></item>
  <item><id>411</id><zh_CN>击杀丧尸</zh_CN><en_US>Zombie Hunting</en_US></item>
  <item><id>412</id><zh_CN>击杀丧尸获取积分</zh_CN><en_US>Kill zombies for points</en_US></item>
  <item><id>413</id><zh_CN>阶段</zh_CN><en_US>Stage</en_US></item>
  <item><id>415</id><zh_CN>恭喜获得阶段奖励</zh_CN><en_US>Stage reward earned</en_US></item>
  <item><id>416</id><zh_CN>最强激战指挥官排名奖励</zh_CN><en_US>Frenzy Commander Rank Reward</en_US></item>
  <item><id>417</id><zh_CN>阶段排名第{1}名</zh_CN><en_US>Stage Rank #{1}</en_US></item>
  <item><id>418</id><zh_CN>总榜排名第{0}名</zh_CN><en_US>Overall Rank #{0}</en_US></item>
  <item><id>419</id><zh_CN>阶段前十</zh_CN><en_US>Stage Top 10</en_US></item>
  <item><id>420</id><zh_CN>最终前十</zh_CN><en_US>Final Top 10</en_US></item>
  <item><id>421</id><zh_CN>最强激战指挥官总榜</zh_CN><en_US>Frenzy Commander Rankings</en_US></item>
  <item><id>422</id><zh_CN>总榜前十</zh_CN><en_US>Overall Top 10</en_US></item>
  <item><id>423</id><zh_CN>跨服激战大循环竞赛</zh_CN><en_US>Cross-Server Frenzy Event</en_US></item>
  <item><id>424</id><zh_CN>联盟排名奖励</zh_CN><en_US>Alliance Rank Reward</en_US></item>
  <item><id>425</id><zh_CN>联盟排名第{0}名</zh_CN><en_US>Alliance Rank #{0}</en_US></item>
  <item><id>426</id><zh_CN>王国胜利奖励</zh_CN><en_US>Nation Victory Reward</en_US></item>
  <item><id>427</id><zh_CN>王国胜出</zh_CN><en_US>Nation Victory</en_US></item>
  <item><id>428</id><zh_CN>王国参与奖励</zh_CN><en_US>Nation Participation Reward</en_US></item>
  <item><id>429</id><zh_CN>感谢参与</zh_CN><en_US>Thank you for joining</en_US></item>
  <item><id>430</id><zh_CN>跨服激战</zh_CN><en_US>Frenzy Battle</en_US></item>
  <item><id>431</id><zh_CN>跨服无损激战获取积分</zh_CN><en_US>Earn points in cross-server Frenzy Battle</en_US></item>
</text>
<base_image>
  <item><icon>icon_crossserver</icon><bg>banner_carnival</bg><banner>banner_carnival</banner></item>
</base_image>
<rule>
  <item><group_id>200</group_id><task_id>1</task_id><time>1</time></item>
  <item><group_id>200</group_id><task_id>2</task_id><time>1</time></item>
  <item><group_id>200</group_id><task_id>4</task_id><time>1</time></item>
  <item><group_id>200</group_id><task_id>5</task_id><time>1</time></item>
  <item><group_id>200</group_id><task_id>3</task_id><time>3</time></item>
  <item><group_id>300</group_id><task_id>1</task_id><time>1</time></item>
  <item><group_id>300</group_id><task_id>2</task_id><time>1</time></item>
  <item><group_id>300</group_id><task_id>4</task_id><time>1</time></item>
  <item><group_id>300</group_id><task_id>5</task_id><time>1</time></item>
  <item><group_id>300</group_id><task_id>3</task_id><time>3</time></item>
  <item><group_id>400</group_id><task_id>1</task_id><time>1</time></item>
  <item><group_id>400</group_id><task_id>2</task_id><time>1</time></item>
  <item><group_id>400</group_id><task_id>4</task_id><time>1</time></item>
  <item><group_id>400</group_id><task_id>5</task_id><time>1</time></item>
  <item><group_id>400</group_id><task_id>6</task_id><time>3</time></item>
</rule>
<rule_order>
  <item><group_id>200</group_id><task_order>1,2,4,5,3</task_order></item>
  <item><group_id>300</group_id><task_order>1,2,4,5,3</task_order></item>
  <item><group_id>400</group_id><task_order>1,2,4,5,6</task_order></item>
</rule_order>
<task>
  <item><group_id>200</group_id><id>1</id><user_min_level>1</user_min_level><user_max_level>40</user_max_level><target1>10000</target1><reward1>67240022,1,5;67240110,3,2</reward1><target2>50000</target2><reward2>67240022,2,3;67240178,1,3</reward2><target3>150000</target3><reward3>67240179,1,2;67174413,0,500</reward3><target4>300000</target4><reward4>67240179,1,3;67240220,2,1</reward4><target5>600000</target5><reward5>67240179,1,5;67174413,0,1000</reward5></item>
  <item><group_id>200</group_id><id>2</id><user_min_level>1</user_min_level><user_max_level>40</user_max_level><target1>10000</target1><reward1>67240022,1,5;67240110,3,2</reward1><target2>50000</target2><reward2>67240022,2,3;67240178,1,3</reward2><target3>150000</target3><reward3>67240179,1,2;67174413,0,500</reward3><target4>300000</target4><reward4>67240179,1,3;67240220,2,1</reward4><target5>600000</target5><reward5>67240179,1,5;67174413,0,1000</reward5></item>
  <item><group_id>200</group_id><id>3</id><user_min_level>1</user_min_level><user_max_level>40</user_max_level><target1>10000</target1><reward1>67240022,1,5;67240110,3,2</reward1><target2>50000</target2><reward2>67240022,2,3;67240178,1,3</reward2><target3>150000</target3><reward3>67240179,1,2;67174413,0,500</reward3><target4>300000</target4><reward4>67240179,1,3;67240220,2,1</reward4><target5>600000</target5><reward5>67240179,1,5;67174413,0,1000</reward5></item>
  <item><group_id>200</group_id><id>4</id><user_min_level>1</user_min_level><user_max_level>40</user_max_level><target1>10000</target1><reward1>67240022,1,5;67240110,3,2</reward1><target2>50000</target2><reward2>67240022,2,3;67240178,1,3</reward2><target3>150000</target3><reward3>67240179,1,2;67174413,0,500</reward3><target4>300000</target4><reward4>67240179,1,3;67240220,2,1</reward4><target5>600000</target5><reward5>67240179,1,5;67174413,0,1000</reward5></item>
  <item><group_id>200</group_id><id>5</id><user_min_level>1</user_min_level><user_max_level>40</user_max_level><target1>10000</target1><reward1>67240022,1,5;67240110,3,2</reward1><target2>50000</target2><reward2>67240022,2,3;67240178,1,3</reward2><target3>150000</target3><reward3>67240179,1,2;67174413,0,500</reward3><target4>300000</target4><reward4>67240179,1,3;67240220,2,1</reward4><target5>600000</target5><reward5>67240179,1,5;67174413,0,1000</reward5></item>
  <item><group_id>300</group_id><id>1</id><user_min_level>1</user_min_level><user_max_level>40</user_max_level><target1>10000</target1><reward1>67240022,1,5;67240110,3,2</reward1><target2>50000</target2><reward2>67240022,2,3;67240178,1,3</reward2><target3>150000</target3><reward3>67240179,1,2;67174413,0,500</reward3><target4>300000</target4><reward4>67240179,1,3;67240220,2,1</reward4><target5>600000</target5><reward5>67240179,1,5;67174413,0,1000</reward5></item>
  <item><group_id>300</group_id><id>2</id><user_min_level>1</user_min_level><user_max_level>40</user_max_level><target1>10000</target1><reward1>67240022,1,5;67240110,3,2</reward1><target2>50000</target2><reward2>67240022,2,3;67240178,1,3</reward2><target3>150000</target3><reward3>67240179,1,2;67174413,0,500</reward3><target4>300000</target4><reward4>67240179,1,3;67240220,2,1</reward4><target5>600000</target5><reward5>67240179,1,5;67174413,0,1000</reward5></item>
  <item><group_id>300</group_id><id>3</id><user_min_level>1</user_min_level><user_max_level>40</user_max_level><target1>10000</target1><reward1>67240022,1,5;67240110,3,2</reward1><target2>50000</target2><reward2>67240022,2,3;67240178,1,3</reward2><target3>150000</target3><reward3>67240179,1,2;67174413,0,500</reward3><target4>300000</target4><reward4>67240179,1,3;67240220,2,1</reward4><target5>600000</target5><reward5>67240179,1,5;67174413,0,1000</reward5></item>
  <item><group_id>300</group_id><id>4</id><user_min_level>1</user_min_level><user_max_level>40</user_max_level><target1>10000</target1><reward1>67240022,1,5;67240110,3,2</reward1><target2>50000</target2><reward2>67240022,2,3;67240178,1,3</reward2><target3>150000</target3><reward3>67240179,1,2;67174413,0,500</reward3><target4>300000</target4><reward4>67240179,1,3;67240220,2,1</reward4><target5>600000</target5><reward5>67240179,1,5;67174413,0,1000</reward5></item>
  <item><group_id>300</group_id><id>5</id><user_min_level>1</user_min_level><user_max_level>40</user_max_level><target1>10000</target1><reward1>67240022,1,5;67240110,3,2</reward1><target2>50000</target2><reward2>67240022,2,3;67240178,1,3</reward2><target3>150000</target3><reward3>67240179,1,2;67174413,0,500</reward3><target4>300000</target4><reward4>67240179,1,3;67240220,2,1</reward4><target5>600000</target5><reward5>67240179,1,5;67174413,0,1000</reward5></item>
  <item><group_id>400</group_id><id>1</id><user_min_level>1</user_min_level><user_max_level>40</user_max_level><target1>10000</target1><reward1>67240022,1,5</reward1><target2>50000</target2><reward2>67240022,2,3</reward2><target3>150000</target3><reward3>67240179,1,2</reward3><target4>300000</target4><reward4>67240179,1,3</reward4><target5>600000</target5><reward5>67240179,1,5</reward5></item>
  <item><group_id>400</group_id><id>6</id><user_min_level>1</user_min_level><user_max_level>40</user_max_level><target1>10000</target1><reward1>67240022,1,5</reward1><target2>50000</target2><reward2>67240022,2,3</reward2><target3>150000</target3><reward3>67240179,1,2</reward3><target4>300000</target4><reward4>67240179,1,3</reward4><target5>600000</target5><reward5>67240179,1,5</reward5></item>
</task>
<point>
  <item><group_id>200</group_id><task_id>1</task_id><count>1</count><level>1</level><gid>0</gid><score>10</score><score2>0</score2></item>
  <item><group_id>200</group_id><task_id>2</task_id><count>1</count><level>1</level><gid>0</gid><score>5</score><score2>0</score2></item>
  <item><group_id>200</group_id><task_id>3</task_id><count>1</count><level>1</level><gid>0</gid><score>10</score><score2>0</score2></item>
  <item><group_id>200</group_id><task_id>4</task_id><count>100</count><level>1</level><gid>67174403</gid><score>1</score><score2>0</score2></item>
  <item><group_id>200</group_id><task_id>5</task_id><count>1</count><level>1</level><gid>0</gid><score>500</score><score2>0</score2></item>
  <item><group_id>300</group_id><task_id>1</task_id><count>1</count><level>1</level><gid>0</gid><score>10</score><score2>0</score2></item>
  <item><group_id>300</group_id><task_id>2</task_id><count>1</count><level>1</level><gid>0</gid><score>5</score><score2>0</score2></item>
  <item><group_id>300</group_id><task_id>3</task_id><count>1</count><level>1</level><gid>0</gid><score>10</score><score2>0</score2></item>
  <item><group_id>300</group_id><task_id>4</task_id><count>100</count><level>1</level><gid>67174403</gid><score>1</score><score2>0</score2></item>
  <item><group_id>300</group_id><task_id>5</task_id><count>1</count><level>1</level><gid>0</gid><score>500</score><score2>0</score2></item>
  <item><group_id>400</group_id><task_id>1</task_id><count>1</count><level>1</level><gid>0</gid><score>10</score><score2>0</score2></item>
  <item><group_id>400</group_id><task_id>6</task_id><count>1</count><level>1</level><gid>0</gid><score>10</score><score2>5</score2></item>
</point>
<stage_reward>
  <item><group_id>200</group_id><task_id>1</task_id><ind>1,1</ind><reward>67174413,0,5000;67240179,1,10</reward></item>
  <item><group_id>200</group_id><task_id>1</task_id><ind>2,10</ind><reward>67174413,0,2000;67240179,1,5</reward></item>
  <item><group_id>300</group_id><task_id>1</task_id><ind>1,1</ind><reward>67174413,0,5000;67240179,1,10;67240220,3,2</reward></item>
  <item><group_id>300</group_id><task_id>1</task_id><ind>2,3</ind><reward>67174413,0,3000;67240179,1,6;67240220,2,2</reward></item>
  <item><group_id>300</group_id><task_id>1</task_id><ind>4,10</ind><reward>67174413,0,1500;67240179,1,3;67240022,2,5</reward></item>
  <item><group_id>300</group_id><task_id>1</task_id><ind>11,50</ind><reward>67174413,0,500;67240178,1,5</reward></item>
  <item><group_id>300</group_id><task_id>2</task_id><ind>1,1</ind><reward>67174413,0,5000;67240179,1,10</reward></item>
  <item><group_id>300</group_id><task_id>3</task_id><ind>1,1</ind><reward>67174413,0,8000;67240179,1,15</reward></item>
  <item><group_id>300</group_id><task_id>4</task_id><ind>1,1</ind><reward>67174413,0,5000;67240179,1,10</reward></item>
  <item><group_id>300</group_id><task_id>5</task_id><ind>1,1</ind><reward>67174413,0,5000;67240179,1,10</reward></item>
  <item><group_id>400</group_id><task_id>1</task_id><ind>1,1</ind><reward>67174413,0,5000;67240179,1,10</reward></item>
</stage_reward>
<user_reward>
  <item><group_id>200</group_id><task_id>0</task_id><ind>1,1</ind><reward>67174413,0,10000;67240179,1,20</reward></item>
  <item><group_id>300</group_id><task_id>0</task_id><ind>1,1</ind><reward>67174413,0,15000;67240179,1,30;67240220,3,5</reward></item>
  <item><group_id>300</group_id><task_id>0</task_id><ind>2,2</ind><reward>67174413,0,10000;67240179,1,20;67240220,3,3</reward></item>
  <item><group_id>300</group_id><task_id>0</task_id><ind>3,3</ind><reward>67174413,0,8000;67240179,1,15;67240220,2,3</reward></item>
  <item><group_id>300</group_id><task_id>0</task_id><ind>4,10</ind><reward>67174413,0,5000;67240179,1,10;67240022,3,5</reward></item>
  <item><group_id>300</group_id><task_id>0</task_id><ind>11,50</ind><reward>67174413,0,2000;67240179,1,5</reward></item>
  <item><group_id>300</group_id><task_id>0</task_id><ind>51,100</ind><reward>67174413,0,1000;67240178,1,5</reward></item>
  <item><group_id>400</group_id><task_id>0</task_id><ind>1,1</ind><reward>67174413,0,15000;67240179,1,30</reward></item>
</user_reward>
<alli_reward>
  <item><group_id>200</group_id><task_id>0</task_id><ind>1,1</ind><reward>67174413,0,5000;67240179,1,10</reward></item>
  <item><group_id>300</group_id><task_id>0</task_id><ind>1,1</ind><reward>67174413,0,8000;67240179,1,15;67240022,3,5</reward></item>
  <item><group_id>300</group_id><task_id>0</task_id><ind>2,3</ind><reward>67174413,0,5000;67240179,1,10;67240022,3,3</reward></item>
  <item><group_id>300</group_id><task_id>0</task_id><ind>4,10</ind><reward>67174413,0,2500;67240179,1,5;67240022,2,5</reward></item>
  <item><group_id>400</group_id><task_id>0</task_id><ind>1,1</ind><reward>67174413,0,8000;67240179,1,15</reward></item>
</alli_reward>
<realm_reward>
  <item><group_id>200</group_id><task_id>0</task_id><ind>1,1</ind><reward>67174413,0,3000;67240179,1,5</reward></item>
  <item><group_id>300</group_id><task_id>0</task_id><ind>1,1</ind><reward>67174413,0,5000;67240179,1,10;67240022,3,5</reward></item>
  <item><group_id>300</group_id><task_id>0</task_id><ind>2,2</ind><reward>67174413,0,2000;67240179,1,5;67240022,2,5</reward></item>
  <item><group_id>400</group_id><task_id>0</task_id><ind>1,1</ind><reward>67174413,0,5000;67240179,1,10</reward></item>
</realm_reward>
<match>
  <item><weekStartTime>2026-12-21</weekStartTime><serverIds>1,2</serverIds><type>0</type></item>
</match>
</root>', @v028_now_ms, 1);

-- Seed doomsday_cross_kingdom_war SuperCycle SpaceWar next-week preview for server_id = 1
INSERT INTO doomsday_cross_kingdom_war.super_cycle_time (server_id, next_time, adjust_reward_time)
VALUES (1, @v028_next_mon_ms, 0)
ON DUPLICATE KEY UPDATE next_time = VALUES(next_time), adjust_reward_time = VALUES(adjust_reward_time);

DELETE FROM doomsday_cross_kingdom_war.super_cycle_war_realm WHERE war_id = 9100029;
DELETE FROM doomsday_cross_kingdom_war.super_cycle_war       WHERE id     = 9100029;

INSERT INTO doomsday_cross_kingdom_war.super_cycle_war
  (id, week_start_time, power_st, power_et, recruit_st, recruit_et, farm_st, farm_et, npc_st, npc_et, kill_st, kill_et, carnival1_st, carnival1_et)
VALUES (
  9100029,
  @v028_next_mon_ms,
  @v028_next_mon_ms,
  @v028_next_mon_ms + 1 * 86400000,
  @v028_next_mon_ms + 1 * 86400000,
  @v028_next_mon_ms + 2 * 86400000,
  @v028_next_mon_ms + 2 * 86400000,
  @v028_next_mon_ms + 3 * 86400000,
  @v028_next_mon_ms + 3 * 86400000,
  @v028_next_mon_ms + 4 * 86400000,
  @v028_next_mon_ms + 4 * 86400000,
  @v028_next_mon_ms + 7 * 86400000,
  0,
  0
);

INSERT INTO doomsday_cross_kingdom_war.super_cycle_war_realm (war_id, server_id) VALUES
  (9100029, 1),
  (9100029, 2);
