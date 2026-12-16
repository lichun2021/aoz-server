-- ============================================================================
-- Classic Activities GM On-Demand Activation Templates (Reference Only)
--
-- DO NOT run blindly as a Flyway migration — pick the specific activity block
-- you want to activate via GM/MySQL, verify prerequisites, and execute it.
-- DoomsdayServer reloads doomsday_activity automatically every 60s via
-- LoadActivityEvent (or immediately after restart).
--
-- Total Templates: 23 (10 standalone local + 13 center-DB / cross-server)
-- Deterministic GM Template ID Range: 9100101..9100123 (no overlap with V011 9100001..9100099)
-- ============================================================================

-- Shared timestamp helpers (uncomment before running any block below):
-- SET @gm_now_ms   = UNIX_TIMESTAMP() * 1000;
-- SET @gm_begin_ms = (UNIX_TIMESTAMP() - 3600) * 1000;
-- SET @gm_end_ms   = (UNIX_TIMESTAMP() + 14 * 86400) * 1000;

-- ============================================================================
-- SECTION 1: Standalone Local Classic Activities (10 Ready-to-Run Templates)
-- ============================================================================

-- ----------------------------------------------------------------------------
-- Template [9100101] ActivityType=3043 — 城市等级BP
-- Prerequisites: 纯本服活动（doomsday_game1.user_maincity_bp_act_info，新建账号登录时由 AccountHandler 自动初始化；老账号需补建 user_maincity_bp_act_info 记录方可见）。
-- ----------------------------------------------------------------------------
/*
SET @gm_now_ms   = UNIX_TIMESTAMP() * 1000;
SET @gm_begin_ms = (UNIX_TIMESTAMP() - 3600) * 1000;
SET @gm_end_ms   = (UNIX_TIMESTAMP() + 14 * 86400) * 1000;
DELETE FROM doomsday_activity.activity_data   WHERE activity_id = 9100101;
DELETE FROM doomsday_activity.activity_server WHERE activity_id = 9100101;
DELETE FROM doomsday_activity.activity        WHERE id = 9100101;
INSERT INTO doomsday_activity.activity (id, type, name, description, begin_time, end_time, last_change_time, visible, ind, status, file_name, random_file_name, preview_time, endview_time, is_notice, scrap, recommend, recommend_begin_time, recommend_end_time) VALUES (9100101, 3043, '城市等级BP', '城市等级BP', @gm_begin_ms, @gm_end_ms, @gm_now_ms, 1, 40, 1, 'gm_3043.xlsx', 'gm_9100101', 0, 0, 0, 0, 0, 0, 0);
INSERT INTO doomsday_activity.activity_server (id, activity_id, server_id, enable) VALUES (9100101, 9100101, 1, 1);
INSERT INTO doomsday_activity.activity_data (activity_id, xml_data, last_change_time, enable) VALUES (9100101, _utf8mb4'<?xml version="1.0" encoding="UTF-8"?><root><text><item><id>1</id><zh_CN>城市等级战令</zh_CN><en_US>Main City Battle Pass</en_US></item><item><id>2</id><zh_CN>升级主城解锁海量免费与豪华战令奖励！</zh_CN><en_US>Upgrade your Main Hall to claim Free and Premium BP rewards!</en_US></item></text><base_image><item><icon>icon_cityBP</icon><bg>activity_goldqueueGift</bg><banner>activity_goldqueueGift</banner><duration>30</duration><specialshow_icon>67240179,1,5;67240220,2,2</specialshow_icon></item></base_image><daily_task_score><item><lv>1</lv><special>0</special><rank>0</rank><reward>67240022,2,1;67240110,4,1</reward></item><item><lv>1</lv><special>0</special><rank>1</rank><reward>67240179,1,2;67240022,2,3</reward></item><item><lv>2</lv><special>0</special><rank>0</rank><reward>67240022,2,1;67240110,4,1</reward></item><item><lv>2</lv><special>0</special><rank>1</rank><reward>67240179,1,2;67240022,2,3</reward></item><item><lv>3</lv><special>0</special><rank>0</rank><reward>67240022,2,1;67240110,4,1</reward></item><item><lv>3</lv><special>0</special><rank>1</rank><reward>67240179,1,2;67240022,2,3</reward></item><item><lv>4</lv><special>0</special><rank>0</rank><reward>67240022,2,1;67240110,4,1</reward></item><item><lv>4</lv><special>0</special><rank>1</rank><reward>67240179,1,2;67240022,2,3</reward></item><item><lv>5</lv><special>1</special><rank>0</rank><reward>67240022,2,1;67240110,4,1</reward></item><item><lv>5</lv><special>1</special><rank>1</rank><reward>67240179,1,2;67240022,2,3</reward></item><item><lv>6</lv><special>0</special><rank>0</rank><reward>67240022,2,1;67240110,4,1</reward></item><item><lv>6</lv><special>0</special><rank>1</rank><reward>67240179,1,2;67240022,2,3</reward></item><item><lv>7</lv><special>0</special><rank>0</rank><reward>67240022,2,1;67240110,4,1</reward></item><item><lv>7</lv><special>0</special><rank>1</rank><reward>67240179,1,2;67240022,2,3</reward></item><item><lv>8</lv><special>0</special><rank>0</rank><reward>67240022,2,1;67240110,4,1</reward></item><item><lv>8</lv><special>0</special><rank>1</rank><reward>67240179,1,2;67240022,2,3</reward></item><item><lv>9</lv><special>0</special><rank>0</rank><reward>67240022,2,1;67240110,4,1</reward></item><item><lv>9</lv><special>0</special><rank>1</rank><reward>67240179,1,2;67240022,2,3</reward></item><item><lv>10</lv><special>1</special><rank>0</rank><reward>67240022,2,1;67240110,4,1</reward></item><item><lv>10</lv><special>1</special><rank>1</rank><reward>67240179,1,2;67240022,2,3</reward></item><item><lv>11</lv><special>0</special><rank>0</rank><reward>67240022,2,1;67240110,4,1</reward></item><item><lv>11</lv><special>0</special><rank>1</rank><reward>67240179,1,2;67240022,2,3</reward></item><item><lv>12</lv><special>0</special><rank>0</rank><reward>67240022,2,1;67240110,4,1</reward></item><item><lv>12</lv><special>0</special><rank>1</rank><reward>67240179,1,2;67240022,2,3</reward></item><item><lv>13</lv><special>0</special><rank>0</rank><reward>67240022,2,1;67240110,4,1</reward></item><item><lv>13</lv><special>0</special><rank>1</rank><reward>67240179,1,2;67240022,2,3</reward></item><item><lv>14</lv><special>0</special><rank>0</rank><reward>67240022,2,1;67240110,4,1</reward></item><item><lv>14</lv><special>0</special><rank>1</rank><reward>67240179,1,2;67240022,2,3</reward></item><item><lv>15</lv><special>1</special><rank>0</rank><reward>67240022,2,1;67240110,4,1</reward></item><item><lv>15</lv><special>1</special><rank>1</rank><reward>67240179,1,2;67240022,2,3</reward></item><item><lv>16</lv><special>0</special><rank>0</rank><reward>67240022,2,1;67240110,4,1</reward></item><item><lv>16</lv><special>0</special><rank>1</rank><reward>67240179,1,2;67240022,2,3</reward></item><item><lv>17</lv><special>0</special><rank>0</rank><reward>67240022,2,1;67240110,4,1</reward></item><item><lv>17</lv><special>0</special><rank>1</rank><reward>67240179,1,2;67240022,2,3</reward></item><item><lv>18</lv><special>0</special><rank>0</rank><reward>67240022,2,1;67240110,4,1</reward></item><item><lv>18</lv><special>0</special><rank>1</rank><reward>67240179,1,2;67240022,2,3</reward></item><item><lv>19</lv><special>0</special><rank>0</rank><reward>67240022,2,1;67240110,4,1</reward></item><item><lv>19</lv><special>0</special><rank>1</rank><reward>67240179,1,2;67240022,2,3</reward></item><item><lv>20</lv><special>1</special><rank>0</rank><reward>67240022,2,1;67240110,4,1</reward></item><item><lv>20</lv><special>1</special><rank>1</rank><reward>67240179,1,2;67240022,2,3</reward></item></daily_task_score></root>', @gm_now_ms, 1);
*/

-- ----------------------------------------------------------------------------
-- Template [9100102] ActivityType=3048 — 紧急特训
-- Prerequisites: 纯本服活动（依赖 conf/trial_map/ET_Map_1..7.json 与 conf/trial_*.xml，均已就绪；活动加载时由 EmergencyTrainingActivityService.checkActivityState 自动初始化 activity_et_state）。
-- ----------------------------------------------------------------------------
/*
SET @gm_now_ms   = UNIX_TIMESTAMP() * 1000;
SET @gm_begin_ms = (UNIX_TIMESTAMP() - 3600) * 1000;
SET @gm_end_ms   = (UNIX_TIMESTAMP() + 14 * 86400) * 1000;
DELETE FROM doomsday_activity.activity_data   WHERE activity_id = 9100102;
DELETE FROM doomsday_activity.activity_server WHERE activity_id = 9100102;
DELETE FROM doomsday_activity.activity        WHERE id = 9100102;
INSERT INTO doomsday_activity.activity (id, type, name, description, begin_time, end_time, last_change_time, visible, ind, status, file_name, random_file_name, preview_time, endview_time, is_notice, scrap, recommend, recommend_begin_time, recommend_end_time) VALUES (9100102, 3048, '紧急特训', '紧急特训', @gm_begin_ms, @gm_end_ms, @gm_now_ms, 1, 41, 1, 'gm_3048.xlsx', 'gm_9100102', 0, 0, 0, 0, 0, 0, 0);
INSERT INTO doomsday_activity.activity_server (id, activity_id, server_id, enable) VALUES (9100102, 9100102, 1, 1);
INSERT INTO doomsday_activity.activity_data (activity_id, xml_data, last_change_time, enable) VALUES (9100102, _utf8mb4'<?xml version="1.0" encoding="UTF-8"?><root><text><item><id>1</id><zh_CN>紧急特训</zh_CN><en_US>Emergency Training</en_US></item><item><id>2</id><zh_CN>指挥特训部队挑战7大关卡地图，完成特训任务赢取丰厚物资！</zh_CN><en_US>Command training squads across 7 tactical maps and complete missions for huge rewards!</en_US></item><item><id>101</id><zh_CN>击杀怪物</zh_CN><en_US>Slay Monsters</en_US></item><item><id>102</id><zh_CN>击杀世界地图丧尸</zh_CN><en_US>Slay monsters on the world map</en_US></item><item><id>103</id><zh_CN>使用加速</zh_CN><en_US>Use Speedups</en_US></item><item><id>104</id><zh_CN>使用建筑加速道具</zh_CN><en_US>Use building speedup items</en_US></item><item><id>105</id><zh_CN>联盟帮助</zh_CN><en_US>Alliance Help</en_US></item><item><id>106</id><zh_CN>完成联盟帮助</zh_CN><en_US>Help alliance members</en_US></item></text><base_image><item><icon>icon_ET</icon><bg>TSET_et_background_1</bg><banner>TSET_et_main_banner</banner></item></base_image><constant><item><cityLevel>1</cityLevel><task_autoRefreshInterval>3600</task_autoRefreshInterval><taskMaxNum>3</taskMaxNum><taskAmount>5</taskAmount><taskAmountPayment>3</taskAmountPayment><freeRefreshTime>3</freeRefreshTime><stageNum>7</stageNum><stage1>1</stage1><stage2>2</stage2><stage3>3</stage3><stage4>4</stage4><stage5>5</stage5><stage6>6</stage6><stage7>7</stage7><initialSoldier>33619981,500;33620012,500</initialSoldier><trialLostRate>200</trialLostRate><trialWoundRate>1000</trialWoundRate><cureCollectPopulation>1000</cureCollectPopulation><recruitWarriorTimeRate>200</recruitWarriorTimeRate><trialMirrorServer>0</trialMirrorServer><battleLimit>500</battleLimit><initialActionPower>20</initialActionPower><actionPowerCd>7200</actionPowerCd><powerRate>1200</powerRate></item></constant><pass_rewards><item><stageId>1</stageId><rewards>67240179,1,1;67240022,2,1</rewards></item><item><stageId>2</stageId><rewards>67240179,1,2;67240022,2,2</rewards></item><item><stageId>3</stageId><rewards>67240179,1,3;67240022,2,3</rewards></item><item><stageId>4</stageId><rewards>67240179,1,4;67240022,2,4</rewards></item><item><stageId>5</stageId><rewards>67240179,1,5;67240022,2,5</rewards></item><item><stageId>6</stageId><rewards>67240179,1,6;67240022,2,6</rewards></item><item><stageId>7</stageId><rewards>67240179,1,7;67240022,2,7</rewards></item></pass_rewards><trial_task_type><item><taskTypeID>slayMonsters</taskTypeID><text_taskType_id>101</text_taskType_id><text_taskDetail_id>102</text_taskDetail_id><icon>icon_killmonster</icon></item><item><taskTypeID>buildingSpeedUp</taskTypeID><text_taskType_id>103</text_taskType_id><text_taskDetail_id>104</text_taskDetail_id><icon>icon_speedup</icon></item><item><taskTypeID>allianceHelp</taskTypeID><text_taskType_id>105</text_taskType_id><text_taskDetail_id>106</text_taskDetail_id><icon>icon_help</icon></item></trial_task_type><trial_task><item><taskID>1</taskID><taskTypeID>slayMonsters</taskTypeID><starRating>1</starRating><requirement>3</requirement><rewards>67240022,2,1</rewards><weight>400</weight><completionLimit>10</completionLimit><time>-1</time><taskJumpID>1</taskJumpID></item><item><taskID>2</taskID><taskTypeID>buildingSpeedUp</taskTypeID><starRating>2</starRating><requirement>30</requirement><rewards>67240178,1,2</rewards><weight>300</weight><completionLimit>10</completionLimit><time>-1</time><taskJumpID>2</taskJumpID></item><item><taskID>3</taskID><taskTypeID>allianceHelp</taskTypeID><starRating>3</starRating><requirement>5</requirement><rewards>67240179,1,1</rewards><weight>300</weight><completionLimit>10</completionLimit><time>-1</time><taskJumpID>3</taskJumpID></item></trial_task><refresh_task><item><refreshNum>1</refreshNum><refreshPrice>50</refreshPrice><mustFresh1>1,2,3</mustFresh1></item><item><refreshNum>2</refreshNum><refreshPrice>100</refreshPrice><mustFresh1>1,2,3</mustFresh1></item></refresh_task><purchase_task><item><purchaseTaskNum>1</purchaseTaskNum><refreshPrice>200</refreshPrice></item><item><purchaseTaskNum>2</purchaseTaskNum><refreshPrice>400</refreshPrice></item><item><purchaseTaskNum>3</purchaseTaskNum><refreshPrice>600</refreshPrice></item></purchase_task></root>', @gm_now_ms, 1);
*/

-- ----------------------------------------------------------------------------
-- Template [9100103] ActivityType=3017 — 联盟寻宝
-- Prerequisites: 纯本服联盟活动（需玩家已加入联盟；数据表 doomsday_game1.alliance_treasure_* 已就绪）。
-- ----------------------------------------------------------------------------
/*
SET @gm_now_ms   = UNIX_TIMESTAMP() * 1000;
SET @gm_begin_ms = (UNIX_TIMESTAMP() - 3600) * 1000;
SET @gm_end_ms   = (UNIX_TIMESTAMP() + 14 * 86400) * 1000;
DELETE FROM doomsday_activity.activity_data   WHERE activity_id = 9100103;
DELETE FROM doomsday_activity.activity_server WHERE activity_id = 9100103;
DELETE FROM doomsday_activity.activity        WHERE id = 9100103;
INSERT INTO doomsday_activity.activity (id, type, name, description, begin_time, end_time, last_change_time, visible, ind, status, file_name, random_file_name, preview_time, endview_time, is_notice, scrap, recommend, recommend_begin_time, recommend_end_time) VALUES (9100103, 3017, '联盟寻宝', '联盟寻宝', @gm_begin_ms, @gm_end_ms, @gm_now_ms, 1, 42, 1, 'gm_3017.xlsx', 'gm_9100103', 0, 0, 0, 0, 0, 0, 0);
INSERT INTO doomsday_activity.activity_server (id, activity_id, server_id, enable) VALUES (9100103, 9100103, 1, 1);
INSERT INTO doomsday_activity.activity_data (activity_id, xml_data, last_change_time, enable) VALUES (9100103, _utf8mb4'<?xml version="1.0" encoding="UTF-8"?><root><text><item><id>1</id><zh_CN>联盟寻宝</zh_CN><en_US>Alliance Treasure Hunt</en_US></item><item><id>2</id><zh_CN>一场寻宝盛宴正等待着你和你的联盟！</zh_CN><en_US>A Treasure Hunt is waiting for you and your Alliance!</en_US></item><item><id>desc_quest_type_1</id><zh_CN>消灭世界怪物</zh_CN><en_US>Slay World Monsters</en_US></item><item><id>desc_quest_type_2</id><zh_CN>完成联盟捐献</zh_CN><en_US>Complete Alliance Donations</en_US></item></text><base_image><item><icon>icon_alliance_treasure</icon><bg>activity_alliance_treasure</bg><banner>activity_alliance_treasure</banner><new>0</new></item></base_image><constants><item><gold_score_exchangeRate>1</gold_score_exchangeRate><score_percentage_bonus>10</score_percentage_bonus><hallBoost_gid>68091906</hallBoost_gid><flagBoost_gid>68157442</flagBoost_gid><previewMail_cityLevel>5</previewMail_cityLevel><previewMail_active>7</previewMail_active></item></constants><preview_reward><item><previewRewardID>1</previewRewardID><previewReward>67240036,1,1;67240078,1,1;67240064,1,1;67240050,1,1</previewReward></item></preview_reward><quest_type><item><questTypeID>1</questTypeID><text_id>desc_quest_type_1</text_id></item><item><questTypeID>2</questTypeID><text_id>desc_quest_type_2</text_id></item></quest_type><quest_reward><item><questID>1</questID><questTypeID>1</questTypeID><questPoint>5</questPoint><scoreReward>500</scoreReward><questReward>67240008,1,1;67240064,1,5</questReward></item><item><questID>2</questID><questTypeID>2</questTypeID><questPoint>10</questPoint><scoreReward>500</scoreReward><questReward>67240013,1,1;67240050,1,5</questReward></item></quest_reward><personal_reward><item><personalRewardID>1</personalRewardID><mojo>150</mojo><personalReward>67240267,1,1</personalReward><new>0</new></item><item><personalRewardID>2</personalRewardID><mojo>1000</mojo><personalReward>67240179,1,2;67240022,2,3</personalReward><new>0</new></item><item><personalRewardID>3</personalRewardID><mojo>3000</mojo><personalReward>67240179,1,5;67436554,1,2</personalReward><new>0</new></item><item><personalRewardID>4</personalRewardID><mojo>10000</mojo><personalReward>67240179,1,12;67240220,2,2</personalReward><new>0</new></item></personal_reward><milestone_reward><item><milestoneID>1</milestoneID><milestoneType>0</milestoneType><milestoneScore>7000</milestoneScore><milestoneReward>67240195,1,2;67239999,1,1</milestoneReward></item><item><milestoneID>2</milestoneID><milestoneType>0</milestoneType><milestoneScore>15000</milestoneScore><milestoneReward>67240195,1,3;67240008,2,1</milestoneReward></item><item><milestoneID>3</milestoneID><milestoneType>1</milestoneType><milestoneScore>25000</milestoneScore><milestoneReward>67240179,1,4;67240022,2,4</milestoneReward></item><item><milestoneID>4</milestoneID><milestoneType>1</milestoneType><milestoneScore>100000</milestoneScore><milestoneReward>67240179,1,8;67436554,1,3</milestoneReward></item></milestone_reward></root>', @gm_now_ms, 1);
*/

-- ----------------------------------------------------------------------------
-- Template [9100104] ActivityType=1007 — 资源田额外产出
-- Prerequisites: 纯本服活动，收取城内资源田时按累计时长额外掉落加速与彩蛋。
-- ----------------------------------------------------------------------------
/*
SET @gm_now_ms   = UNIX_TIMESTAMP() * 1000;
SET @gm_begin_ms = (UNIX_TIMESTAMP() - 3600) * 1000;
SET @gm_end_ms   = (UNIX_TIMESTAMP() + 14 * 86400) * 1000;
DELETE FROM doomsday_activity.activity_data   WHERE activity_id = 9100104;
DELETE FROM doomsday_activity.activity_server WHERE activity_id = 9100104;
DELETE FROM doomsday_activity.activity        WHERE id = 9100104;
INSERT INTO doomsday_activity.activity (id, type, name, description, begin_time, end_time, last_change_time, visible, ind, status, file_name, random_file_name, preview_time, endview_time, is_notice, scrap, recommend, recommend_begin_time, recommend_end_time) VALUES (9100104, 1007, '资源田额外产出', '资源田额外产出', @gm_begin_ms, @gm_end_ms, @gm_now_ms, 1, 43, 1, 'gm_1007.xlsx', 'gm_9100104', 0, 0, 0, 0, 0, 0, 0);
INSERT INTO doomsday_activity.activity_server (id, activity_id, server_id, enable) VALUES (9100104, 9100104, 1, 1);
INSERT INTO doomsday_activity.activity_data (activity_id, xml_data, last_change_time, enable) VALUES (9100104, _utf8mb4'<?xml version="1.0" encoding="UTF-8"?><root><text><item><id>1</id><zh_CN>城内收获额外掉落</zh_CN><en_US>City Harvest Bonus Drops</en_US></item><item><id>2</id><zh_CN>收获城内资源田每满2小时额外掉落建筑加速与活动彩蛋！</zh_CN><en_US>Harvest city resources every 2 hours for bonus Speedups &amp; Eggs!</en_US></item></text><base_image><item><icon>icon_collect</icon><bg>activity_gift_res</bg><banner>activity_gift_res</banner></item></base_image><task><item><castle_lv>1</castle_lv><time_extra>2</time_extra><reward_extra>67240036,1,1;67502224,1,1</reward_extra></item><item><castle_lv>2</castle_lv><time_extra>2</time_extra><reward_extra>67240036,1,1;67502224,1,1</reward_extra></item><item><castle_lv>3</castle_lv><time_extra>2</time_extra><reward_extra>67240036,1,1;67502224,1,1</reward_extra></item><item><castle_lv>4</castle_lv><time_extra>2</time_extra><reward_extra>67240036,1,1;67502224,1,1</reward_extra></item><item><castle_lv>5</castle_lv><time_extra>2</time_extra><reward_extra>67240036,1,1;67502224,1,1</reward_extra></item><item><castle_lv>6</castle_lv><time_extra>2</time_extra><reward_extra>67240036,1,1;67502224,1,1</reward_extra></item><item><castle_lv>7</castle_lv><time_extra>2</time_extra><reward_extra>67240036,1,1;67502224,1,1</reward_extra></item><item><castle_lv>8</castle_lv><time_extra>2</time_extra><reward_extra>67240036,1,1;67502224,1,1</reward_extra></item><item><castle_lv>9</castle_lv><time_extra>2</time_extra><reward_extra>67240036,1,1;67502224,1,1</reward_extra></item><item><castle_lv>10</castle_lv><time_extra>2</time_extra><reward_extra>67240036,1,1;67502224,1,1</reward_extra></item><item><castle_lv>11</castle_lv><time_extra>2</time_extra><reward_extra>67240036,1,1;67502224,1,1</reward_extra></item><item><castle_lv>12</castle_lv><time_extra>2</time_extra><reward_extra>67240036,1,1;67502224,1,1</reward_extra></item><item><castle_lv>13</castle_lv><time_extra>2</time_extra><reward_extra>67240036,1,1;67502224,1,1</reward_extra></item><item><castle_lv>14</castle_lv><time_extra>2</time_extra><reward_extra>67240036,1,1;67502224,1,1</reward_extra></item><item><castle_lv>15</castle_lv><time_extra>2</time_extra><reward_extra>67240036,1,1;67502224,1,1</reward_extra></item><item><castle_lv>16</castle_lv><time_extra>2</time_extra><reward_extra>67240036,1,1;67502224,1,1</reward_extra></item><item><castle_lv>17</castle_lv><time_extra>2</time_extra><reward_extra>67240036,1,1;67502224,1,1</reward_extra></item><item><castle_lv>18</castle_lv><time_extra>2</time_extra><reward_extra>67240036,1,1;67502224,1,1</reward_extra></item><item><castle_lv>19</castle_lv><time_extra>2</time_extra><reward_extra>67240036,1,1;67502224,1,1</reward_extra></item><item><castle_lv>20</castle_lv><time_extra>2</time_extra><reward_extra>67240036,1,1;67502224,1,1</reward_extra></item><item><castle_lv>21</castle_lv><time_extra>2</time_extra><reward_extra>67240036,1,1;67502224,1,1</reward_extra></item><item><castle_lv>22</castle_lv><time_extra>2</time_extra><reward_extra>67240036,1,1;67502224,1,1</reward_extra></item><item><castle_lv>23</castle_lv><time_extra>2</time_extra><reward_extra>67240036,1,1;67502224,1,1</reward_extra></item><item><castle_lv>24</castle_lv><time_extra>2</time_extra><reward_extra>67240036,1,1;67502224,1,1</reward_extra></item><item><castle_lv>25</castle_lv><time_extra>2</time_extra><reward_extra>67240036,1,1;67502224,1,1</reward_extra></item><item><castle_lv>26</castle_lv><time_extra>2</time_extra><reward_extra>67240036,1,1;67502224,1,1</reward_extra></item><item><castle_lv>27</castle_lv><time_extra>2</time_extra><reward_extra>67240036,1,1;67502224,1,1</reward_extra></item><item><castle_lv>28</castle_lv><time_extra>2</time_extra><reward_extra>67240036,1,1;67502224,1,1</reward_extra></item><item><castle_lv>29</castle_lv><time_extra>2</time_extra><reward_extra>67240036,1,1;67502224,1,1</reward_extra></item><item><castle_lv>30</castle_lv><time_extra>2</time_extra><reward_extra>67240036,1,1;67502224,1,1</reward_extra></item><item><castle_lv>31</castle_lv><time_extra>2</time_extra><reward_extra>67240036,1,1;67502224,1,1</reward_extra></item><item><castle_lv>32</castle_lv><time_extra>2</time_extra><reward_extra>67240036,1,1;67502224,1,1</reward_extra></item><item><castle_lv>33</castle_lv><time_extra>2</time_extra><reward_extra>67240036,1,1;67502224,1,1</reward_extra></item><item><castle_lv>34</castle_lv><time_extra>2</time_extra><reward_extra>67240036,1,1;67502224,1,1</reward_extra></item><item><castle_lv>35</castle_lv><time_extra>2</time_extra><reward_extra>67240036,1,1;67502224,1,1</reward_extra></item><item><castle_lv>36</castle_lv><time_extra>2</time_extra><reward_extra>67240036,1,1;67502224,1,1</reward_extra></item><item><castle_lv>37</castle_lv><time_extra>2</time_extra><reward_extra>67240036,1,1;67502224,1,1</reward_extra></item><item><castle_lv>38</castle_lv><time_extra>2</time_extra><reward_extra>67240036,1,1;67502224,1,1</reward_extra></item></task></root>', @gm_now_ms, 1);
*/

-- ----------------------------------------------------------------------------
-- Template [9100105] ActivityType=1008 — 矿点采集额外产出
-- Prerequisites: 纯本服活动，世界地图采集返回时按采集量额外掉落奖励。
-- ----------------------------------------------------------------------------
/*
SET @gm_now_ms   = UNIX_TIMESTAMP() * 1000;
SET @gm_begin_ms = (UNIX_TIMESTAMP() - 3600) * 1000;
SET @gm_end_ms   = (UNIX_TIMESTAMP() + 14 * 86400) * 1000;
DELETE FROM doomsday_activity.activity_data   WHERE activity_id = 9100105;
DELETE FROM doomsday_activity.activity_server WHERE activity_id = 9100105;
DELETE FROM doomsday_activity.activity        WHERE id = 9100105;
INSERT INTO doomsday_activity.activity (id, type, name, description, begin_time, end_time, last_change_time, visible, ind, status, file_name, random_file_name, preview_time, endview_time, is_notice, scrap, recommend, recommend_begin_time, recommend_end_time) VALUES (9100105, 1008, '矿点采集额外产出', '矿点采集额外产出', @gm_begin_ms, @gm_end_ms, @gm_now_ms, 1, 44, 1, 'gm_1008.xlsx', 'gm_9100105', 0, 0, 0, 0, 0, 0, 0);
INSERT INTO doomsday_activity.activity_server (id, activity_id, server_id, enable) VALUES (9100105, 9100105, 1, 1);
INSERT INTO doomsday_activity.activity_data (activity_id, xml_data, last_change_time, enable) VALUES (9100105, _utf8mb4'<?xml version="1.0" encoding="UTF-8"?><root><text><item><id>1</id><zh_CN>野外采集额外掉落</zh_CN><en_US>Map Gathering Bonus Drops</en_US></item><item><id>2</id><zh_CN>世界地图矿点采集返回时，有几率获得额外加速与招募令！</zh_CN><en_US>Earn extra Speedups &amp; Recruit Orders when returning from map resource tiles!</en_US></item></text><base_image><item><icon>icon_collect</icon><bg>activity_Expedition_res</bg><banner>activity_Expedition_res</banner></item></base_image><task><item><min_count>10000</min_count><bonus_reward>67240036,1,1,5000;67240064,1,1,5000</bonus_reward><probability>1,6000;0,4000</probability></item><item><min_count>100000</min_count><bonus_reward>67240022,2,1,5000;67240178,1,1,5000</bonus_reward><probability>1,8000;2,2000</probability></item></task></root>', @gm_now_ms, 1);
*/

-- ----------------------------------------------------------------------------
-- Template [9100106] ActivityType=1032 — 开服成长基金
-- Prerequisites: 纯本服开服活动（适合新账号建号7天内，依赖 OpenFundActivityService 与 charge 支付项）。
-- ----------------------------------------------------------------------------
/*
SET @gm_now_ms   = UNIX_TIMESTAMP() * 1000;
SET @gm_begin_ms = (UNIX_TIMESTAMP() - 3600) * 1000;
SET @gm_end_ms   = (UNIX_TIMESTAMP() + 14 * 86400) * 1000;
DELETE FROM doomsday_activity.activity_data   WHERE activity_id = 9100106;
DELETE FROM doomsday_activity.activity_server WHERE activity_id = 9100106;
DELETE FROM doomsday_activity.activity        WHERE id = 9100106;
INSERT INTO doomsday_activity.activity (id, type, name, description, begin_time, end_time, last_change_time, visible, ind, status, file_name, random_file_name, preview_time, endview_time, is_notice, scrap, recommend, recommend_begin_time, recommend_end_time) VALUES (9100106, 1032, '开服成长基金', '开服成长基金', @gm_begin_ms, @gm_end_ms, @gm_now_ms, 1, 45, 1, 'gm_1032.xlsx', 'gm_9100106', 0, 0, 0, 0, 0, 0, 0);
INSERT INTO doomsday_activity.activity_server (id, activity_id, server_id, enable) VALUES (9100106, 9100106, 1, 1);
INSERT INTO doomsday_activity.activity_data (activity_id, xml_data, last_change_time, enable) VALUES (9100106, _utf8mb4'<?xml version="1.0" encoding="UTF-8"?><root><text><item><id>1</id><zh_CN>成长基金</zh_CN><en_US>Growth Fund</en_US></item><item><id>2</id><zh_CN>激活成长基金，主城每升至目标等级即可领取超值黄金与道具返利！</zh_CN><en_US>Activate Growth Fund to earn huge rebates at every Main Hall milestone!</en_US></item></text><base_image><item><icon>icon_pay_week</icon><bg>activity_growthfund</bg><banner>activity_growthfund</banner></item></base_image><time><item><time1>168</time1><time2>720</time2></item></time><rules><item><level>5</level><reward>67239980,6,1;67240022,2,2</reward></item><item><level>10</level><reward>67239980,6,2;67240179,1,2</reward></item><item><level>15</level><reward>67239980,6,3;67240179,1,3</reward></item><item><level>20</level><reward>67239980,6,5;67240179,1,5</reward></item><item><level>25</level><reward>67239980,6,8;67240179,1,10</reward></item></rules></root>', @gm_now_ms, 1);
*/

-- ----------------------------------------------------------------------------
-- Template [9100107] ActivityType=1033 — 黄金许愿池
-- Prerequisites: 纯本服开服活动（投入黄金保底暴赚更多黄金，适合开服/节日开放）。
-- ----------------------------------------------------------------------------
/*
SET @gm_now_ms   = UNIX_TIMESTAMP() * 1000;
SET @gm_begin_ms = (UNIX_TIMESTAMP() - 3600) * 1000;
SET @gm_end_ms   = (UNIX_TIMESTAMP() + 14 * 86400) * 1000;
DELETE FROM doomsday_activity.activity_data   WHERE activity_id = 9100107;
DELETE FROM doomsday_activity.activity_server WHERE activity_id = 9100107;
DELETE FROM doomsday_activity.activity        WHERE id = 9100107;
INSERT INTO doomsday_activity.activity (id, type, name, description, begin_time, end_time, last_change_time, visible, ind, status, file_name, random_file_name, preview_time, endview_time, is_notice, scrap, recommend, recommend_begin_time, recommend_end_time) VALUES (9100107, 1033, '黄金许愿池', '黄金许愿池', @gm_begin_ms, @gm_end_ms, @gm_now_ms, 1, 46, 1, 'gm_1033.xlsx', 'gm_9100107', 0, 0, 0, 0, 0, 0, 0);
INSERT INTO doomsday_activity.activity_server (id, activity_id, server_id, enable) VALUES (9100107, 9100107, 1, 1);
INSERT INTO doomsday_activity.activity_data (activity_id, xml_data, last_change_time, enable) VALUES (9100107, _utf8mb4'<?xml version="1.0" encoding="UTF-8"?><root><text><item><id>1</id><zh_CN>黄金许愿池</zh_CN><en_US>Gold Wishing Pool</en_US></item><item><id>2</id><zh_CN>投入黄金向许愿池许愿，稳赚不赔赢取翻倍黄金返还！</zh_CN><en_US>Toss Gold into the Wishing Pool for a guaranteed Gold profit!</en_US></item><item><id>4</id><zh_CN>许愿池奖励</zh_CN><en_US>Wishing Pool Reward</en_US></item><item><id>5</id><zh_CN>恭喜您在黄金许愿池获得丰厚黄金返利！</zh_CN><en_US>Congrats on your Gold Wishing Pool payout!</en_US></item></text><base_image><item><icon>icon_goldhit</icon><bg>activity_goldqueueGift</bg><banner>activity_goldqueueGift</banner></item></base_image><time><item><time1>99999</time1><time2>99999</time2><time3>24</time3></item></time><rules><item><level>1</level><cost>100</cost><reward>120,4000;150,4000;200,2000</reward></item><item><level>2</level><cost>500</cost><reward>600,4000;750,4000;1000,2000</reward></item><item><level>3</level><cost>2000</cost><reward>2400,4000;3000,4000;4000,2000</reward></item><item><level>4</level><cost>5000</cost><reward>6000,4000;7500,4000;10000,2000</reward></item></rules></root>', @gm_now_ms, 1);
*/

-- ----------------------------------------------------------------------------
-- Template [9100108] ActivityType=1051 — 多档挑战任务
-- Prerequisites: 纯本服活动（RealmTaskType 1001=击杀怪物/1002=采集资源/1007=招募士兵/1009=使用加速/1011=联盟捐献）。
-- ----------------------------------------------------------------------------
/*
SET @gm_now_ms   = UNIX_TIMESTAMP() * 1000;
SET @gm_begin_ms = (UNIX_TIMESTAMP() - 3600) * 1000;
SET @gm_end_ms   = (UNIX_TIMESTAMP() + 14 * 86400) * 1000;
DELETE FROM doomsday_activity.activity_data   WHERE activity_id = 9100108;
DELETE FROM doomsday_activity.activity_server WHERE activity_id = 9100108;
DELETE FROM doomsday_activity.activity        WHERE id = 9100108;
INSERT INTO doomsday_activity.activity (id, type, name, description, begin_time, end_time, last_change_time, visible, ind, status, file_name, random_file_name, preview_time, endview_time, is_notice, scrap, recommend, recommend_begin_time, recommend_end_time) VALUES (9100108, 1051, '多档挑战任务', '多档挑战任务', @gm_begin_ms, @gm_end_ms, @gm_now_ms, 1, 47, 1, 'gm_1051.xlsx', 'gm_9100108', 0, 0, 0, 0, 0, 0, 0);
INSERT INTO doomsday_activity.activity_server (id, activity_id, server_id, enable) VALUES (9100108, 9100108, 1, 1);
INSERT INTO doomsday_activity.activity_data (activity_id, xml_data, last_change_time, enable) VALUES (9100108, _utf8mb4'<?xml version="1.0" encoding="UTF-8"?><root><text><item><id>1</id><zh_CN>多档挑战任务</zh_CN><en_US>Multi-Tier Challenge</en_US></item><item><id>2</id><zh_CN>完成每日多档成长挑战任务，赢取丰厚加速与招募令！</zh_CN><en_US>Complete multi-tier challenges to win Speedups and Recruit Orders!</en_US></item><item><id>1001</id><zh_CN>击杀世界地图丧尸</zh_CN><en_US>Slay World Monsters</en_US></item><item><id>1002</id><zh_CN>采集世界地图资源</zh_CN><en_US>Gather World Resources</en_US></item><item><id>1007</id><zh_CN>招募部队士兵</zh_CN><en_US>Recruit Troops</en_US></item><item><id>1009</id><zh_CN>使用加速道具</zh_CN><en_US>Use Speedup Items</en_US></item><item><id>1011</id><zh_CN>进行联盟捐献</zh_CN><en_US>Alliance Donations</en_US></item></text><base_image><item><icon>icon_activity</icon><bg>activity_gift_alliance</bg><banner>activity_gift_alliance</banner></item></base_image><task><item><idx>1</idx><min_lvl>1</min_lvl><max_lvl>40</max_lvl><target_type>1001</target_type><target_lvl>1</target_lvl><target_count>5</target_count><reward>67240022,2,2;67240178,1,2</reward><min_days>0</min_days><max_days>9999</max_days><reset_cd>86400</reset_cd><image>icon_killmonster</image><taskJumpID>1</taskJumpID></item><item><idx>2</idx><min_lvl>1</min_lvl><max_lvl>40</max_lvl><target_type>1002</target_type><target_lvl>1</target_lvl><target_count>50000</target_count><reward>67240110,4,2;67240092,4,2</reward><min_days>0</min_days><max_days>9999</max_days><reset_cd>86400</reset_cd><image>icon_collect</image><taskJumpID>2</taskJumpID></item><item><idx>3</idx><min_lvl>1</min_lvl><max_lvl>40</max_lvl><target_type>1007</target_type><target_lvl>1</target_lvl><target_count>500</target_count><reward>67240064,2,2;67240178,1,3</reward><min_days>0</min_days><max_days>9999</max_days><reset_cd>86400</reset_cd><image>icon_train</image><taskJumpID>3</taskJumpID></item><item><idx>4</idx><min_lvl>1</min_lvl><max_lvl>40</max_lvl><target_type>1009</target_type><target_lvl>1</target_lvl><target_count>60</target_count><reward>67240022,2,3;67240179,1,1</reward><min_days>0</min_days><max_days>9999</max_days><reset_cd>86400</reset_cd><image>icon_speedup</image><taskJumpID>4</taskJumpID></item><item><idx>5</idx><min_lvl>1</min_lvl><max_lvl>40</max_lvl><target_type>1011</target_type><target_lvl>1</target_lvl><target_count>10</target_count><reward>67240195,1,2;67240179,1,1</reward><min_days>0</min_days><max_days>9999</max_days><reset_cd>86400</reset_cd><image>icon_help</image><taskJumpID>5</taskJumpID></item></task></root>', @gm_now_ms, 1);
*/

-- ----------------------------------------------------------------------------
-- Template [9100109] ActivityType=3004 — 战斗狂欢（杀敌活动）
-- Prerequisites: 纯本服PVP活动（活动结束后8小时自动返还部分伤兵；建议周末定时开启）。
-- ----------------------------------------------------------------------------
/*
SET @gm_now_ms   = UNIX_TIMESTAMP() * 1000;
SET @gm_begin_ms = (UNIX_TIMESTAMP() - 3600) * 1000;
SET @gm_end_ms   = (UNIX_TIMESTAMP() + 14 * 86400) * 1000;
DELETE FROM doomsday_activity.activity_data   WHERE activity_id = 9100109;
DELETE FROM doomsday_activity.activity_server WHERE activity_id = 9100109;
DELETE FROM doomsday_activity.activity        WHERE id = 9100109;
INSERT INTO doomsday_activity.activity (id, type, name, description, begin_time, end_time, last_change_time, visible, ind, status, file_name, random_file_name, preview_time, endview_time, is_notice, scrap, recommend, recommend_begin_time, recommend_end_time) VALUES (9100109, 3004, '战斗狂欢（杀敌活动）', '战斗狂欢（杀敌活动）', @gm_begin_ms, @gm_end_ms, @gm_now_ms, 1, 48, 1, 'gm_3004.xlsx', 'gm_9100109', 0, 0, 0, 0, 0, 0, 0);
INSERT INTO doomsday_activity.activity_server (id, activity_id, server_id, enable) VALUES (9100109, 9100109, 1, 1);
INSERT INTO doomsday_activity.activity_data (activity_id, xml_data, last_change_time, enable) VALUES (9100109, _utf8mb4'<?xml version="1.0" encoding="UTF-8"?><root><text><item><id>1</id><zh_CN>战斗狂欢</zh_CN><en_US>Void / Slaughter Carnival</en_US></item><item><id>2</id><zh_CN>全服PVP杀敌狂欢！消灭敌军士兵赢取积分阶段与排名豪礼，战后自动返还部分伤兵！</zh_CN><en_US>Defeat enemy troops in PvP to claim milestone and ranking prizes with post-event soldier recovery!</en_US></item><item><id>4</id><zh_CN>战斗狂欢积分奖励</zh_CN><en_US>Slaughter Carnival Stage Reward</en_US></item><item><id>5</id><zh_CN>恭喜达成战斗狂欢积分阶段！</zh_CN><en_US>You reached a Slaughter Carnival milestone!</en_US></item><item><id>6</id><zh_CN>战斗狂欢排名奖励</zh_CN><en_US>Slaughter Carnival Rank Reward</en_US></item><item><id>7</id><zh_CN>恭喜您在战斗狂欢中名列前茅！</zh_CN><en_US>Congrats on your Slaughter Carnival ranking!</en_US></item><item><id>8</id><zh_CN>战斗狂欢圆满落幕，恭喜以下指挥官登顶！</zh_CN><en_US>Slaughter Carnival ended! Congrats to the top commanders!</en_US></item><item><id>9</id><zh_CN>战斗狂欢榜单揭晓</zh_CN><en_US>Slaughter Carnival Rankings</en_US></item><item><id>10</id><zh_CN>战斗狂欢伤兵返还</zh_CN><en_US>Slaughter Carnival Troop Recovery</en_US></item><item><id>11</id><zh_CN>您的战损士兵已返还，请前往部队查看！</zh_CN><en_US>Your recovered troops have returned!</en_US></item></text><base_image><item><icon>icon_kill</icon><bg>activity_freebattle</bg><banner>banner_carnival</banner><showDays>1</showDays></item></base_image><score><item><lv1>100</lv1><lv2>200</lv2><lv3>300</lv3><lv4>400</lv4><lv5>500</lv5><lv6>600</lv6><lv7>700</lv7><lv8>800</lv8><lv9>900</lv9><lv10>1000</lv10><lv11>1100</lv11><lv12>1200</lv12><lv98>500</lv98><lv99>500</lv99></item></score><task_rewards><item><task_level>1</task_level><user_min_level>1</user_min_level><user_max_level>40</user_max_level><target1>10000</target1><reward1>67240050,2,2;67240022,2,1</reward1><target2>50000</target2><reward2>67240050,2,5;67240178,1,3</reward2><target3>200000</target3><reward3>67240179,1,3;67240220,1,2</reward3></item></task_rewards><rank_rewards><item><ind>1,1</ind><reward>67240179,1,10;67240220,3,2</reward></item><item><ind>2,3</ind><reward>67240179,1,6;67240220,2,2</reward></item><item><ind>4,10</ind><reward>67240179,1,3;67240022,3,3</reward></item><item><ind>11,50</ind><reward>67240178,1,5;67240022,2,3</reward></item></rank_rewards></root>', @gm_now_ms, 1);
*/

-- ----------------------------------------------------------------------------
-- Template [9100110] ActivityType=3006 — 幸运小转盘
-- Prerequisites: 纯本服活动（消耗小丑抽奖券 67240217 或黄金抽奖，含每日免费次数与奖池刷新）。
-- ----------------------------------------------------------------------------
/*
SET @gm_now_ms   = UNIX_TIMESTAMP() * 1000;
SET @gm_begin_ms = (UNIX_TIMESTAMP() - 3600) * 1000;
SET @gm_end_ms   = (UNIX_TIMESTAMP() + 14 * 86400) * 1000;
DELETE FROM doomsday_activity.activity_data   WHERE activity_id = 9100110;
DELETE FROM doomsday_activity.activity_server WHERE activity_id = 9100110;
DELETE FROM doomsday_activity.activity        WHERE id = 9100110;
INSERT INTO doomsday_activity.activity (id, type, name, description, begin_time, end_time, last_change_time, visible, ind, status, file_name, random_file_name, preview_time, endview_time, is_notice, scrap, recommend, recommend_begin_time, recommend_end_time) VALUES (9100110, 3006, '幸运小转盘', '幸运小转盘', @gm_begin_ms, @gm_end_ms, @gm_now_ms, 1, 49, 1, 'gm_3006.xlsx', 'gm_9100110', 0, 0, 0, 0, 0, 0, 0);
INSERT INTO doomsday_activity.activity_server (id, activity_id, server_id, enable) VALUES (9100110, 9100110, 1, 1);
INSERT INTO doomsday_activity.activity_data (activity_id, xml_data, last_change_time, enable) VALUES (9100110, _utf8mb4'<?xml version="1.0" encoding="UTF-8"?><root><text><item><id>1</id><zh_CN>幸运小转盘</zh_CN><en_US>Mini Lucky Wheel</en_US></item><item><id>2</id><zh_CN>每日免费抽奖，使用小丑抽奖券或黄金刷新奖池赢取惊喜大礼！</zh_CN><en_US>Enjoy daily free draws and refresh prize pools for awesome rewards!</en_US></item><item><id>101</id><zh_CN>前往获取抽奖券</zh_CN><en_US>Get Lottery Tickets</en_US></item></text><base_image><item><icon>icon_LotteryDraw_ds2</icon><bg>banner_wheelS</bg><banner>banner_wheelS</banner><freeNum>1</freeNum><maxRefresh>10</maxRefresh><refreshMojo>50</refreshMojo><lotteryMojo>100</lotteryMojo><goldmaxLottery>20</goldmaxLottery><lotteryItem>67240217,1,1</lotteryItem><eventID>0</eventID></item></base_image><lottery_conf><item><ID>1</ID><prob>5000</prob><Reward>67240179,1,1,1500;67240022,2,2,2500;67240110,4,2,3000;67240092,4,2,3000</Reward></item><item><ID>2</ID><prob>5000</prob><Reward>67240220,1,1,1500;67436554,1,1,2500;67240178,1,3,3000;67240177,2,2,3000</Reward></item></lottery_conf><jump_conf><item><ID>101</ID><jump>1</jump></item></jump_conf></root>', @gm_now_ms, 1);
*/

-- ============================================================================
-- SECTION 2 & 3: Center-DB & Cross-Server Classic Activities (13 Templates)
--   Includes DungeonExplorer(3015), AllianceBounty(3019), CatchFish(3033),
--   Build(3037), GVG/ValleyWar(3023), ThreeKingdom(3031), RoyalWar(3045),
--   LegendWar(1036), ExpeditionWar(1048), STWar(1029), SuperCycle(1087),
--   SuperCarnival(1090), SurvivalWar(3057).
--   IMPORTANT: Satisfy the listed cross-service & center-DB prerequisites BEFORE
--   enabling in activity_server, and populate the full XML sheets listed below.
-- ============================================================================

-- ----------------------------------------------------------------------------
-- Template [9100111] ActivityType=3015 — 地牢探索 (DungeonExplorer)
-- Required Cross-Service / Center-DB Tables: doomsday_cross_mine.dungeon_explorer_server_group + dungeon_explorer_global_score
-- Required XML Sheets (verified in *ActivityConf.java): base_image, base_conf, stage_reward, rank_reward, match_groups
-- Prerequisites & Notes: 需在 doomsday_cross_mine.dungeon_explorer_server_group 为 server_id=1 分配 group_id，并配置 conf/dungeon_*.xml 对应关卡。
-- ----------------------------------------------------------------------------
/*
SET @gm_now_ms   = UNIX_TIMESTAMP() * 1000;
SET @gm_begin_ms = (UNIX_TIMESTAMP() - 3600) * 1000;
SET @gm_end_ms   = (UNIX_TIMESTAMP() + 7 * 86400) * 1000;
DELETE FROM doomsday_activity.activity_data   WHERE activity_id = 9100111;
DELETE FROM doomsday_activity.activity_server WHERE activity_id = 9100111;
DELETE FROM doomsday_activity.activity        WHERE id = 9100111;
INSERT INTO doomsday_activity.activity (id, type, name, description, begin_time, end_time, last_change_time, visible, ind, status, file_name, random_file_name, preview_time, endview_time, is_notice, scrap, recommend, recommend_begin_time, recommend_end_time) VALUES (9100111, 3015, '地牢探索 (DungeonExplorer)', '需在 doomsday_cross_mine.dungeon_explorer_server_group 为 server_id=1 分配 group_id，并配置 conf/dungeon_*.xml 对应关卡。', @gm_begin_ms, @gm_end_ms, @gm_now_ms, 1, 90, 1, 'gm_3015.xlsx', 'gm_9100111', 0, 0, 0, 0, 0, 0, 0);
INSERT INTO doomsday_activity.activity_server (id, activity_id, server_id, enable) VALUES (9100111, 9100111, 1, 0); -- Flip enable=1 AFTER seeding full XML & center-DB tables!
-- Replace stub XML below with full GM-exported XML containing sheets: base_image, base_conf, stage_reward, rank_reward, match_groups
INSERT INTO doomsday_activity.activity_data (activity_id, xml_data, last_change_time, enable) VALUES (9100111, _utf8mb4'<?xml version="1.0" encoding="UTF-8"?><root><text><item><id>1</id><zh_CN>地牢探索</zh_CN><en_US>地牢探索 (DungeonExplorer)</en_US></item><item><id>2</id><zh_CN>地牢探索 (DungeonExplorer)跨服活动，请按需补全配置表后启用。</zh_CN><en_US>地牢探索 (DungeonExplorer) cross-server event. Complete required XML sheets before enabling.</en_US></item></text><base_image><item><icon>icon_dungeon</icon><bg>banner_bioExplore</bg><banner>banner_bioExplore</banner></item></base_image></root>', @gm_now_ms, 1);
*/

-- ----------------------------------------------------------------------------
-- Template [9100112] ActivityType=3019 — 联盟赏金 (AllianceBounty)
-- Required Cross-Service / Center-DB Tables: doomsday_cross_kingdom_war.cross_alli_bounty_match + cross_alli_bounty_server + cross_alli_bounty
-- Required XML Sheets (verified in *ActivityConf.java): base_image, constant, task_type, task, personal_reward, alliance_reward, globeRanking, match_groups
-- Prerequisites & Notes: 需在 doomsday_cross_kingdom_war.cross_alli_bounty_match 创建跨服匹配分组并确保 server_loop_open_time 已配置。
-- ----------------------------------------------------------------------------
/*
SET @gm_now_ms   = UNIX_TIMESTAMP() * 1000;
SET @gm_begin_ms = (UNIX_TIMESTAMP() - 3600) * 1000;
SET @gm_end_ms   = (UNIX_TIMESTAMP() + 7 * 86400) * 1000;
DELETE FROM doomsday_activity.activity_data   WHERE activity_id = 9100112;
DELETE FROM doomsday_activity.activity_server WHERE activity_id = 9100112;
DELETE FROM doomsday_activity.activity        WHERE id = 9100112;
INSERT INTO doomsday_activity.activity (id, type, name, description, begin_time, end_time, last_change_time, visible, ind, status, file_name, random_file_name, preview_time, endview_time, is_notice, scrap, recommend, recommend_begin_time, recommend_end_time) VALUES (9100112, 3019, '联盟赏金 (AllianceBounty)', '需在 doomsday_cross_kingdom_war.cross_alli_bounty_match 创建跨服匹配分组并确保 server_loop_open_time 已配置。', @gm_begin_ms, @gm_end_ms, @gm_now_ms, 1, 90, 1, 'gm_3019.xlsx', 'gm_9100112', 0, 0, 0, 0, 0, 0, 0);
INSERT INTO doomsday_activity.activity_server (id, activity_id, server_id, enable) VALUES (9100112, 9100112, 1, 0); -- Flip enable=1 AFTER seeding full XML & center-DB tables!
-- Replace stub XML below with full GM-exported XML containing sheets: base_image, constant, task_type, task, personal_reward, alliance_reward, globeRanking, match_groups
INSERT INTO doomsday_activity.activity_data (activity_id, xml_data, last_change_time, enable) VALUES (9100112, _utf8mb4'<?xml version="1.0" encoding="UTF-8"?><root><text><item><id>1</id><zh_CN>联盟赏金</zh_CN><en_US>联盟赏金 (AllianceBounty)</en_US></item><item><id>2</id><zh_CN>联盟赏金 (AllianceBounty)跨服活动，请按需补全配置表后启用。</zh_CN><en_US>联盟赏金 (AllianceBounty) cross-server event. Complete required XML sheets before enabling.</en_US></item></text><base_image><item><icon>icon_AllianceBounty</icon><bg>activity_alliance_Bounty</bg><banner>activity_alliance_Bounty</banner></item></base_image></root>', @gm_now_ms, 1);
*/

-- ----------------------------------------------------------------------------
-- Template [9100113] ActivityType=3033 — 深海捕鱼 (CatchFish)
-- Required Cross-Service / Center-DB Tables: doomsday_cross_kingdom_war.catch_fish_act + catch_fish_server + catch_fish_server_config
-- Required XML Sheets (verified in *ActivityConf.java): text, base_image, fish_pond, fish_random, steal_random, fish_level, fish_levelReward, fish_achievement, fish_rankReward, fish_group
-- Prerequisites & Notes: 需在 doomsday_cross_kingdom_war.catch_fish_act 与 catch_fish_server 插入活动调度与服分组记录，否则 CatchFishDataManager.getCurrentAct() 返回 null。
-- ----------------------------------------------------------------------------
/*
SET @gm_now_ms   = UNIX_TIMESTAMP() * 1000;
SET @gm_begin_ms = (UNIX_TIMESTAMP() - 3600) * 1000;
SET @gm_end_ms   = (UNIX_TIMESTAMP() + 7 * 86400) * 1000;
DELETE FROM doomsday_activity.activity_data   WHERE activity_id = 9100113;
DELETE FROM doomsday_activity.activity_server WHERE activity_id = 9100113;
DELETE FROM doomsday_activity.activity        WHERE id = 9100113;
INSERT INTO doomsday_activity.activity (id, type, name, description, begin_time, end_time, last_change_time, visible, ind, status, file_name, random_file_name, preview_time, endview_time, is_notice, scrap, recommend, recommend_begin_time, recommend_end_time) VALUES (9100113, 3033, '深海捕鱼 (CatchFish)', '需在 doomsday_cross_kingdom_war.catch_fish_act 与 catch_fish_server 插入活动调度与服分组记录，否则 CatchFishDataManager.getCurrentAct() 返回 null。', @gm_begin_ms, @gm_end_ms, @gm_now_ms, 1, 90, 1, 'gm_3033.xlsx', 'gm_9100113', 0, 0, 0, 0, 0, 0, 0);
INSERT INTO doomsday_activity.activity_server (id, activity_id, server_id, enable) VALUES (9100113, 9100113, 1, 0); -- Flip enable=1 AFTER seeding full XML & center-DB tables!
-- Replace stub XML below with full GM-exported XML containing sheets: text, base_image, fish_pond, fish_random, steal_random, fish_level, fish_levelReward, fish_achievement, fish_rankReward, fish_group
INSERT INTO doomsday_activity.activity_data (activity_id, xml_data, last_change_time, enable) VALUES (9100113, _utf8mb4'<?xml version="1.0" encoding="UTF-8"?><root><text><item><id>1</id><zh_CN>深海捕鱼</zh_CN><en_US>深海捕鱼 (CatchFish)</en_US></item><item><id>2</id><zh_CN>深海捕鱼 (CatchFish)跨服活动，请按需补全配置表后启用。</zh_CN><en_US>深海捕鱼 (CatchFish) cross-server event. Complete required XML sheets before enabling.</en_US></item></text><base_image><item><icon>icon_goldFish</icon><bg>banner_goldFish</bg><banner>banner_goldFish</banner></item></base_image></root>', @gm_now_ms, 1);
*/

-- ----------------------------------------------------------------------------
-- Template [9100114] ActivityType=3037 — 欢乐盖楼 (Build)
-- Required Cross-Service / Center-DB Tables: doomsday_cross_kingdom_war.build_act + build_act_server + build_act_building
-- Required XML Sheets (verified in *ActivityConf.java): text, base_image, score_rewards, floor_rewards, shop, tasks, rank_rewards, match_groups
-- Prerequisites & Notes: 需在 doomsday_cross_kingdom_war.build_act 与 build_act_server 插入活动期次与服分组记录，否则 BuildActivityDataManager.getCurAct() 返回 null。
-- ----------------------------------------------------------------------------
/*
SET @gm_now_ms   = UNIX_TIMESTAMP() * 1000;
SET @gm_begin_ms = (UNIX_TIMESTAMP() - 3600) * 1000;
SET @gm_end_ms   = (UNIX_TIMESTAMP() + 7 * 86400) * 1000;
DELETE FROM doomsday_activity.activity_data   WHERE activity_id = 9100114;
DELETE FROM doomsday_activity.activity_server WHERE activity_id = 9100114;
DELETE FROM doomsday_activity.activity        WHERE id = 9100114;
INSERT INTO doomsday_activity.activity (id, type, name, description, begin_time, end_time, last_change_time, visible, ind, status, file_name, random_file_name, preview_time, endview_time, is_notice, scrap, recommend, recommend_begin_time, recommend_end_time) VALUES (9100114, 3037, '欢乐盖楼 (Build)', '需在 doomsday_cross_kingdom_war.build_act 与 build_act_server 插入活动期次与服分组记录，否则 BuildActivityDataManager.getCurAct() 返回 null。', @gm_begin_ms, @gm_end_ms, @gm_now_ms, 1, 90, 1, 'gm_3037.xlsx', 'gm_9100114', 0, 0, 0, 0, 0, 0, 0);
INSERT INTO doomsday_activity.activity_server (id, activity_id, server_id, enable) VALUES (9100114, 9100114, 1, 0); -- Flip enable=1 AFTER seeding full XML & center-DB tables!
-- Replace stub XML below with full GM-exported XML containing sheets: text, base_image, score_rewards, floor_rewards, shop, tasks, rank_rewards, match_groups
INSERT INTO doomsday_activity.activity_data (activity_id, xml_data, last_change_time, enable) VALUES (9100114, _utf8mb4'<?xml version="1.0" encoding="UTF-8"?><root><text><item><id>1</id><zh_CN>欢乐盖楼</zh_CN><en_US>欢乐盖楼 (Build)</en_US></item><item><id>2</id><zh_CN>欢乐盖楼 (Build)跨服活动，请按需补全配置表后启用。</zh_CN><en_US>欢乐盖楼 (Build) cross-server event. Complete required XML sheets before enabling.</en_US></item></text><base_image><item><icon>icon_climbbuilding</icon><bg>activity_climbbuilding</bg><banner>activity_climbbuilding</banner></item></base_image></root>', @gm_now_ms, 1);
*/

-- ----------------------------------------------------------------------------
-- Template [9100115] ActivityType=3023 — GVG 主宰对决 (ValleyWar)
-- Required Cross-Service / Center-DB Tables: 跨服服务 services/cross/valley-war + doomsday_cross_kingdom_war.valley_act / valley_act_server / valley_server_config
-- Required XML Sheets (verified in *ActivityConf.java): text, base_image, constant, server_group, pre_group, donate, points, point_conf, phase_reward, personal_reward, alliance_reward, finals_reward
-- Prerequisites & Notes: 必须启动 valley-war 跨服进程并在 valley_server_config / valley_act / valley_act_server 注册服地址与赛季期次。
-- ----------------------------------------------------------------------------
/*
SET @gm_now_ms   = UNIX_TIMESTAMP() * 1000;
SET @gm_begin_ms = (UNIX_TIMESTAMP() - 3600) * 1000;
SET @gm_end_ms   = (UNIX_TIMESTAMP() + 7 * 86400) * 1000;
DELETE FROM doomsday_activity.activity_data   WHERE activity_id = 9100115;
DELETE FROM doomsday_activity.activity_server WHERE activity_id = 9100115;
DELETE FROM doomsday_activity.activity        WHERE id = 9100115;
INSERT INTO doomsday_activity.activity (id, type, name, description, begin_time, end_time, last_change_time, visible, ind, status, file_name, random_file_name, preview_time, endview_time, is_notice, scrap, recommend, recommend_begin_time, recommend_end_time) VALUES (9100115, 3023, 'GVG 主宰对决 (ValleyWar)', '必须启动 valley-war 跨服进程并在 valley_server_config / valley_act / valley_act_server 注册服地址与赛季期次。', @gm_begin_ms, @gm_end_ms, @gm_now_ms, 1, 90, 1, 'gm_3023.xlsx', 'gm_9100115', 0, 0, 0, 0, 0, 0, 0);
INSERT INTO doomsday_activity.activity_server (id, activity_id, server_id, enable) VALUES (9100115, 9100115, 1, 0); -- Flip enable=1 AFTER seeding full XML & center-DB tables!
-- Replace stub XML below with full GM-exported XML containing sheets: text, base_image, constant, server_group, pre_group, donate, points, point_conf, phase_reward, personal_reward, alliance_reward, finals_reward
INSERT INTO doomsday_activity.activity_data (activity_id, xml_data, last_change_time, enable) VALUES (9100115, _utf8mb4'<?xml version="1.0" encoding="UTF-8"?><root><text><item><id>1</id><zh_CN>GVG</zh_CN><en_US>GVG 主宰对决 (ValleyWar)</en_US></item><item><id>2</id><zh_CN>GVG 主宰对决 (ValleyWar)跨服活动，请按需补全配置表后启用。</zh_CN><en_US>GVG 主宰对决 (ValleyWar) cross-server event. Complete required XML sheets before enabling.</en_US></item></text><base_image><item><icon>icon_GVG</icon><bg>banner_gvgActivity</bg><banner>banner_gvgActivity</banner></item></base_image></root>', @gm_now_ms, 1);
*/

-- ----------------------------------------------------------------------------
-- Template [9100116] ActivityType=3031 — 决战三角洲 / 三国争霸 (ThreeKingdom)
-- Required Cross-Service / Center-DB Tables: 跨服服务 services/cross/valley-war (ThreeKingdom模块) + doomsday_cross_kingdom_war.three_kingdom_act / three_kingdom_act_server / three_kingdom_server_config
-- Required XML Sheets (verified in *ActivityConf.java): text, base_image, constant, server_group, hunt_treasure, phase_reward, personal_reward, alliance_reward, rank_reward
-- Prerequisites & Notes: 必须启动对应跨服服务并在 three_kingdom_server_config / three_kingdom_act / three_kingdom_act_server 配置赛季匹配。
-- ----------------------------------------------------------------------------
/*
SET @gm_now_ms   = UNIX_TIMESTAMP() * 1000;
SET @gm_begin_ms = (UNIX_TIMESTAMP() - 3600) * 1000;
SET @gm_end_ms   = (UNIX_TIMESTAMP() + 7 * 86400) * 1000;
DELETE FROM doomsday_activity.activity_data   WHERE activity_id = 9100116;
DELETE FROM doomsday_activity.activity_server WHERE activity_id = 9100116;
DELETE FROM doomsday_activity.activity        WHERE id = 9100116;
INSERT INTO doomsday_activity.activity (id, type, name, description, begin_time, end_time, last_change_time, visible, ind, status, file_name, random_file_name, preview_time, endview_time, is_notice, scrap, recommend, recommend_begin_time, recommend_end_time) VALUES (9100116, 3031, '决战三角洲 / 三国争霸 (ThreeKingdom)', '必须启动对应跨服服务并在 three_kingdom_server_config / three_kingdom_act / three_kingdom_act_server 配置赛季匹配。', @gm_begin_ms, @gm_end_ms, @gm_now_ms, 1, 90, 1, 'gm_3031.xlsx', 'gm_9100116', 0, 0, 0, 0, 0, 0, 0);
INSERT INTO doomsday_activity.activity_server (id, activity_id, server_id, enable) VALUES (9100116, 9100116, 1, 0); -- Flip enable=1 AFTER seeding full XML & center-DB tables!
-- Replace stub XML below with full GM-exported XML containing sheets: text, base_image, constant, server_group, hunt_treasure, phase_reward, personal_reward, alliance_reward, rank_reward
INSERT INTO doomsday_activity.activity_data (activity_id, xml_data, last_change_time, enable) VALUES (9100116, _utf8mb4'<?xml version="1.0" encoding="UTF-8"?><root><text><item><id>1</id><zh_CN>决战三角洲</zh_CN><en_US>决战三角洲 / 三国争霸 (ThreeKingdom)</en_US></item><item><id>2</id><zh_CN>决战三角洲 / 三国争霸 (ThreeKingdom)跨服活动，请按需补全配置表后启用。</zh_CN><en_US>决战三角洲 / 三国争霸 (ThreeKingdom) cross-server event. Complete required XML sheets before enabling.</en_US></item></text><base_image><item><icon>icon_activityTK</icon><bg>banner_trianglewar</bg><banner>banner_trianglewar</banner></item></base_image></root>', @gm_now_ms, 1);
*/

-- ----------------------------------------------------------------------------
-- Template [9100117] ActivityType=3045 — 铁血战场 / 吃鸡 (RoyalWar)
-- Required Cross-Service / Center-DB Tables: 跨服服务 services/cross/royale-war + doomsday_cross_kingdom_war.royal_war / royal_server_config
-- Required XML Sheets (verified in *ActivityConf.java): text, base_image, constant, server_group, stage_reward, rank_reward
-- Prerequisites & Notes: 必须启动 royale-war 跨服进程并在 royal_server_config 注册跨服地址与开战时间（同时依赖 conf/pubg_*.xml）。
-- ----------------------------------------------------------------------------
/*
SET @gm_now_ms   = UNIX_TIMESTAMP() * 1000;
SET @gm_begin_ms = (UNIX_TIMESTAMP() - 3600) * 1000;
SET @gm_end_ms   = (UNIX_TIMESTAMP() + 7 * 86400) * 1000;
DELETE FROM doomsday_activity.activity_data   WHERE activity_id = 9100117;
DELETE FROM doomsday_activity.activity_server WHERE activity_id = 9100117;
DELETE FROM doomsday_activity.activity        WHERE id = 9100117;
INSERT INTO doomsday_activity.activity (id, type, name, description, begin_time, end_time, last_change_time, visible, ind, status, file_name, random_file_name, preview_time, endview_time, is_notice, scrap, recommend, recommend_begin_time, recommend_end_time) VALUES (9100117, 3045, '铁血战场 / 吃鸡 (RoyalWar)', '必须启动 royale-war 跨服进程并在 royal_server_config 注册跨服地址与开战时间（同时依赖 conf/pubg_*.xml）。', @gm_begin_ms, @gm_end_ms, @gm_now_ms, 1, 90, 1, 'gm_3045.xlsx', 'gm_9100117', 0, 0, 0, 0, 0, 0, 0);
INSERT INTO doomsday_activity.activity_server (id, activity_id, server_id, enable) VALUES (9100117, 9100117, 1, 0); -- Flip enable=1 AFTER seeding full XML & center-DB tables!
-- Replace stub XML below with full GM-exported XML containing sheets: text, base_image, constant, server_group, stage_reward, rank_reward
INSERT INTO doomsday_activity.activity_data (activity_id, xml_data, last_change_time, enable) VALUES (9100117, _utf8mb4'<?xml version="1.0" encoding="UTF-8"?><root><text><item><id>1</id><zh_CN>铁血战场</zh_CN><en_US>铁血战场 / 吃鸡 (RoyalWar)</en_US></item><item><id>2</id><zh_CN>铁血战场 / 吃鸡 (RoyalWar)跨服活动，请按需补全配置表后启用。</zh_CN><en_US>铁血战场 / 吃鸡 (RoyalWar) cross-server event. Complete required XML sheets before enabling.</en_US></item></text><base_image><item><icon>icon_activitySurvival</icon><bg>banner_activitySurvival</bg><banner>banner_activitySurvival</banner></item></base_image></root>', @gm_now_ms, 1);
*/

-- ----------------------------------------------------------------------------
-- Template [9100118] ActivityType=1036 — 无主之地 / 蛮荒大陆 (LegendWar)
-- Required Cross-Service / Center-DB Tables: 跨服服务 services/cross/legend-war + doomsday_cross_kingdom_war.legend_war / legend_server_config
-- Required XML Sheets (verified in *ActivityConf.java): text, base_image, constant, server_group, personal_reward, alliance_reward, rank_reward
-- Prerequisites & Notes: 必须启动 legend-war 跨服进程并在 legend_server_config 注册跨服节点（依赖 conf/legend_*.xml）。
-- ----------------------------------------------------------------------------
/*
SET @gm_now_ms   = UNIX_TIMESTAMP() * 1000;
SET @gm_begin_ms = (UNIX_TIMESTAMP() - 3600) * 1000;
SET @gm_end_ms   = (UNIX_TIMESTAMP() + 7 * 86400) * 1000;
DELETE FROM doomsday_activity.activity_data   WHERE activity_id = 9100118;
DELETE FROM doomsday_activity.activity_server WHERE activity_id = 9100118;
DELETE FROM doomsday_activity.activity        WHERE id = 9100118;
INSERT INTO doomsday_activity.activity (id, type, name, description, begin_time, end_time, last_change_time, visible, ind, status, file_name, random_file_name, preview_time, endview_time, is_notice, scrap, recommend, recommend_begin_time, recommend_end_time) VALUES (9100118, 1036, '无主之地 / 蛮荒大陆 (LegendWar)', '必须启动 legend-war 跨服进程并在 legend_server_config 注册跨服节点（依赖 conf/legend_*.xml）。', @gm_begin_ms, @gm_end_ms, @gm_now_ms, 1, 90, 1, 'gm_1036.xlsx', 'gm_9100118', 0, 0, 0, 0, 0, 0, 0);
INSERT INTO doomsday_activity.activity_server (id, activity_id, server_id, enable) VALUES (9100118, 9100118, 1, 0); -- Flip enable=1 AFTER seeding full XML & center-DB tables!
-- Replace stub XML below with full GM-exported XML containing sheets: text, base_image, constant, server_group, personal_reward, alliance_reward, rank_reward
INSERT INTO doomsday_activity.activity_data (activity_id, xml_data, last_change_time, enable) VALUES (9100118, _utf8mb4'<?xml version="1.0" encoding="UTF-8"?><root><text><item><id>1</id><zh_CN>无主之地</zh_CN><en_US>无主之地 / 蛮荒大陆 (LegendWar)</en_US></item><item><id>2</id><zh_CN>无主之地 / 蛮荒大陆 (LegendWar)跨服活动，请按需补全配置表后启用。</zh_CN><en_US>无主之地 / 蛮荒大陆 (LegendWar) cross-server event. Complete required XML sheets before enabling.</en_US></item></text><base_image><item><icon>icon_wildWorld</icon><bg>banner_civilwar</bg><banner>banner_civilwar</banner></item></base_image></root>', @gm_now_ms, 1);
*/

-- ----------------------------------------------------------------------------
-- Template [9100119] ActivityType=1048 — 全球争霸 (ExpeditionWar)
-- Required Cross-Service / Center-DB Tables: 跨服服务 services/cross/expedition-war + doomsday_cross_kingdom_war.expedition_war / expedition_server_config
-- Required XML Sheets (verified in *ActivityConf.java): text, base_image, constant, server_group, phase_reward, personal_reward, alliance_reward, rank_reward
-- Prerequisites & Notes: 必须启动 expedition-war 跨服进程并在 expedition_server_config 注册跨服节点（依赖 conf/expedition_*.xml）。
-- ----------------------------------------------------------------------------
/*
SET @gm_now_ms   = UNIX_TIMESTAMP() * 1000;
SET @gm_begin_ms = (UNIX_TIMESTAMP() - 3600) * 1000;
SET @gm_end_ms   = (UNIX_TIMESTAMP() + 7 * 86400) * 1000;
DELETE FROM doomsday_activity.activity_data   WHERE activity_id = 9100119;
DELETE FROM doomsday_activity.activity_server WHERE activity_id = 9100119;
DELETE FROM doomsday_activity.activity        WHERE id = 9100119;
INSERT INTO doomsday_activity.activity (id, type, name, description, begin_time, end_time, last_change_time, visible, ind, status, file_name, random_file_name, preview_time, endview_time, is_notice, scrap, recommend, recommend_begin_time, recommend_end_time) VALUES (9100119, 1048, '全球争霸 (ExpeditionWar)', '必须启动 expedition-war 跨服进程并在 expedition_server_config 注册跨服节点（依赖 conf/expedition_*.xml）。', @gm_begin_ms, @gm_end_ms, @gm_now_ms, 1, 90, 1, 'gm_1048.xlsx', 'gm_9100119', 0, 0, 0, 0, 0, 0, 0);
INSERT INTO doomsday_activity.activity_server (id, activity_id, server_id, enable) VALUES (9100119, 9100119, 1, 0); -- Flip enable=1 AFTER seeding full XML & center-DB tables!
-- Replace stub XML below with full GM-exported XML containing sheets: text, base_image, constant, server_group, phase_reward, personal_reward, alliance_reward, rank_reward
INSERT INTO doomsday_activity.activity_data (activity_id, xml_data, last_change_time, enable) VALUES (9100119, _utf8mb4'<?xml version="1.0" encoding="UTF-8"?><root><text><item><id>1</id><zh_CN>全球争霸</zh_CN><en_US>全球争霸 (ExpeditionWar)</en_US></item><item><id>2</id><zh_CN>全球争霸 (ExpeditionWar)跨服活动，请按需补全配置表后启用。</zh_CN><en_US>全球争霸 (ExpeditionWar) cross-server event. Complete required XML sheets before enabling.</en_US></item></text><base_image><item><icon>icon_crossserver</icon><bg>expeditionrank_back</bg><banner>expeditionrank_back</banner></item></base_image></root>', @gm_now_ms, 1);
*/

-- ----------------------------------------------------------------------------
-- Template [9100120] ActivityType=1029 — 跨服杀敌 / 星际战 (STWar / SpaceWar)
-- Required Cross-Service / Center-DB Tables: 跨服服务 services/cross/cross-kingdom-war + doomsday_activity.server_open_space_war + doomsday_cross_kingdom_war.space_war / space_server
-- Required XML Sheets (verified in *ActivityConf.java): text, base_image, constant, rank_reward, score_reward
-- Prerequisites & Notes: 必须启动 cross-kingdom-war 跨服服务并在 server_open_space_war 与 space_server 配置匹配服（依赖 conf/stwar_*.xml）。
-- ----------------------------------------------------------------------------
/*
SET @gm_now_ms   = UNIX_TIMESTAMP() * 1000;
SET @gm_begin_ms = (UNIX_TIMESTAMP() - 3600) * 1000;
SET @gm_end_ms   = (UNIX_TIMESTAMP() + 7 * 86400) * 1000;
DELETE FROM doomsday_activity.activity_data   WHERE activity_id = 9100120;
DELETE FROM doomsday_activity.activity_server WHERE activity_id = 9100120;
DELETE FROM doomsday_activity.activity        WHERE id = 9100120;
INSERT INTO doomsday_activity.activity (id, type, name, description, begin_time, end_time, last_change_time, visible, ind, status, file_name, random_file_name, preview_time, endview_time, is_notice, scrap, recommend, recommend_begin_time, recommend_end_time) VALUES (9100120, 1029, '跨服杀敌 / 星际战 (STWar / SpaceWar)', '必须启动 cross-kingdom-war 跨服服务并在 server_open_space_war 与 space_server 配置匹配服（依赖 conf/stwar_*.xml）。', @gm_begin_ms, @gm_end_ms, @gm_now_ms, 1, 90, 1, 'gm_1029.xlsx', 'gm_9100120', 0, 0, 0, 0, 0, 0, 0);
INSERT INTO doomsday_activity.activity_server (id, activity_id, server_id, enable) VALUES (9100120, 9100120, 1, 0); -- Flip enable=1 AFTER seeding full XML & center-DB tables!
-- Replace stub XML below with full GM-exported XML containing sheets: text, base_image, constant, rank_reward, score_reward
INSERT INTO doomsday_activity.activity_data (activity_id, xml_data, last_change_time, enable) VALUES (9100120, _utf8mb4'<?xml version="1.0" encoding="UTF-8"?><root><text><item><id>1</id><zh_CN>跨服杀敌</zh_CN><en_US>跨服杀敌 / 星际战 (STWar / SpaceWar)</en_US></item><item><id>2</id><zh_CN>跨服杀敌 / 星际战 (STWar / SpaceWar)跨服活动，请按需补全配置表后启用。</zh_CN><en_US>跨服杀敌 / 星际战 (STWar / SpaceWar) cross-server event. Complete required XML sheets before enabling.</en_US></item></text><base_image><item><icon>icon_ckWar</icon><bg>banner_stwarhospital</bg><banner>banner_stwarhospital</banner></item></base_image></root>', @gm_now_ms, 1);
*/

-- ----------------------------------------------------------------------------
-- Template [9100121] ActivityType=1087 — 跨服大循环 (SuperCycle)
-- Required Cross-Service / Center-DB Tables: doomsday_cross_kingdom_war.super_cycle_match + super_cycle_time + super_cycle_war
-- Required XML Sheets (verified in *ActivityConf.java): text, base_image, open_time, task, task_rule, group_task, point, rank, total_rank, match_groups
-- Prerequisites & Notes: 需开服超过12周（GlobalConf.getFirstSuperCycleWeek）并在 super_cycle_match / super_cycle_time 写入跨服分组；开启后将替代本服1002大循环。
-- ----------------------------------------------------------------------------
/*
SET @gm_now_ms   = UNIX_TIMESTAMP() * 1000;
SET @gm_begin_ms = (UNIX_TIMESTAMP() - 3600) * 1000;
SET @gm_end_ms   = (UNIX_TIMESTAMP() + 7 * 86400) * 1000;
DELETE FROM doomsday_activity.activity_data   WHERE activity_id = 9100121;
DELETE FROM doomsday_activity.activity_server WHERE activity_id = 9100121;
DELETE FROM doomsday_activity.activity        WHERE id = 9100121;
INSERT INTO doomsday_activity.activity (id, type, name, description, begin_time, end_time, last_change_time, visible, ind, status, file_name, random_file_name, preview_time, endview_time, is_notice, scrap, recommend, recommend_begin_time, recommend_end_time) VALUES (9100121, 1087, '跨服大循环 (SuperCycle)', '需开服超过12周（GlobalConf.getFirstSuperCycleWeek）并在 super_cycle_match / super_cycle_time 写入跨服分组；开启后将替代本服1002大循环。', @gm_begin_ms, @gm_end_ms, @gm_now_ms, 1, 90, 1, 'gm_1087.xlsx', 'gm_9100121', 0, 0, 0, 0, 0, 0, 0);
INSERT INTO doomsday_activity.activity_server (id, activity_id, server_id, enable) VALUES (9100121, 9100121, 1, 0); -- Flip enable=1 AFTER seeding full XML & center-DB tables!
-- Replace stub XML below with full GM-exported XML containing sheets: text, base_image, open_time, task, task_rule, group_task, point, rank, total_rank, match_groups
INSERT INTO doomsday_activity.activity_data (activity_id, xml_data, last_change_time, enable) VALUES (9100121, _utf8mb4'<?xml version="1.0" encoding="UTF-8"?><root><text><item><id>1</id><zh_CN>跨服大循环</zh_CN><en_US>跨服大循环 (SuperCycle)</en_US></item><item><id>2</id><zh_CN>跨服大循环 (SuperCycle)跨服活动，请按需补全配置表后启用。</zh_CN><en_US>跨服大循环 (SuperCycle) cross-server event. Complete required XML sheets before enabling.</en_US></item></text><base_image><item><icon>icon_power</icon><bg>banner_carnival</bg><banner>banner_carnival</banner></item></base_image></root>', @gm_now_ms, 1);
*/

-- ----------------------------------------------------------------------------
-- Template [9100122] ActivityType=1090 — 跨服战斗狂欢 (SuperCarnival)
-- Required Cross-Service / Center-DB Tables: doomsday_cross_kingdom_war.super_carnival_match + super_carnival_war
-- Required XML Sheets (verified in *ActivityConf.java): text, base_image, score, task_rewards, rank_rewards, match_groups
-- Prerequisites & Notes: 需开服达到60天并在 super_carnival_match 配置跨服匹配对阵表（SuperCarnivalIndependentMatchEvent 自动检查开服天数）。
-- ----------------------------------------------------------------------------
/*
SET @gm_now_ms   = UNIX_TIMESTAMP() * 1000;
SET @gm_begin_ms = (UNIX_TIMESTAMP() - 3600) * 1000;
SET @gm_end_ms   = (UNIX_TIMESTAMP() + 7 * 86400) * 1000;
DELETE FROM doomsday_activity.activity_data   WHERE activity_id = 9100122;
DELETE FROM doomsday_activity.activity_server WHERE activity_id = 9100122;
DELETE FROM doomsday_activity.activity        WHERE id = 9100122;
INSERT INTO doomsday_activity.activity (id, type, name, description, begin_time, end_time, last_change_time, visible, ind, status, file_name, random_file_name, preview_time, endview_time, is_notice, scrap, recommend, recommend_begin_time, recommend_end_time) VALUES (9100122, 1090, '跨服战斗狂欢 (SuperCarnival)', '需开服达到60天并在 super_carnival_match 配置跨服匹配对阵表（SuperCarnivalIndependentMatchEvent 自动检查开服天数）。', @gm_begin_ms, @gm_end_ms, @gm_now_ms, 1, 90, 1, 'gm_1090.xlsx', 'gm_9100122', 0, 0, 0, 0, 0, 0, 0);
INSERT INTO doomsday_activity.activity_server (id, activity_id, server_id, enable) VALUES (9100122, 9100122, 1, 0); -- Flip enable=1 AFTER seeding full XML & center-DB tables!
-- Replace stub XML below with full GM-exported XML containing sheets: text, base_image, score, task_rewards, rank_rewards, match_groups
INSERT INTO doomsday_activity.activity_data (activity_id, xml_data, last_change_time, enable) VALUES (9100122, _utf8mb4'<?xml version="1.0" encoding="UTF-8"?><root><text><item><id>1</id><zh_CN>跨服战斗狂欢</zh_CN><en_US>跨服战斗狂欢 (SuperCarnival)</en_US></item><item><id>2</id><zh_CN>跨服战斗狂欢 (SuperCarnival)跨服活动，请按需补全配置表后启用。</zh_CN><en_US>跨服战斗狂欢 (SuperCarnival) cross-server event. Complete required XML sheets before enabling.</en_US></item></text><base_image><item><icon>icon_kill</icon><bg>banner_carnival</bg><banner>banner_carnival</banner></item></base_image></root>', @gm_now_ms, 1);
*/

-- ----------------------------------------------------------------------------
-- Template [9100123] ActivityType=3057 — 地格争夺战 (SurvivalWar)
-- Required Cross-Service / Center-DB Tables: 跨服服务 services/cross/survival-war + doomsday_cross_kingdom_war.survival_act / survival_act_server / survival_server_config
-- Required XML Sheets (verified in *ActivityConf.java): text, base_image, constant, server_group, stage_reward, personal_reward, alliance_reward
-- Prerequisites & Notes: 必须启动 survival-war 跨服进程并在 survival_server_config / survival_act / survival_act_server 配置赛季信息。
-- ----------------------------------------------------------------------------
/*
SET @gm_now_ms   = UNIX_TIMESTAMP() * 1000;
SET @gm_begin_ms = (UNIX_TIMESTAMP() - 3600) * 1000;
SET @gm_end_ms   = (UNIX_TIMESTAMP() + 7 * 86400) * 1000;
DELETE FROM doomsday_activity.activity_data   WHERE activity_id = 9100123;
DELETE FROM doomsday_activity.activity_server WHERE activity_id = 9100123;
DELETE FROM doomsday_activity.activity        WHERE id = 9100123;
INSERT INTO doomsday_activity.activity (id, type, name, description, begin_time, end_time, last_change_time, visible, ind, status, file_name, random_file_name, preview_time, endview_time, is_notice, scrap, recommend, recommend_begin_time, recommend_end_time) VALUES (9100123, 3057, '地格争夺战 (SurvivalWar)', '必须启动 survival-war 跨服进程并在 survival_server_config / survival_act / survival_act_server 配置赛季信息。', @gm_begin_ms, @gm_end_ms, @gm_now_ms, 1, 90, 1, 'gm_3057.xlsx', 'gm_9100123', 0, 0, 0, 0, 0, 0, 0);
INSERT INTO doomsday_activity.activity_server (id, activity_id, server_id, enable) VALUES (9100123, 9100123, 1, 0); -- Flip enable=1 AFTER seeding full XML & center-DB tables!
-- Replace stub XML below with full GM-exported XML containing sheets: text, base_image, constant, server_group, stage_reward, personal_reward, alliance_reward
INSERT INTO doomsday_activity.activity_data (activity_id, xml_data, last_change_time, enable) VALUES (9100123, _utf8mb4'<?xml version="1.0" encoding="UTF-8"?><root><text><item><id>1</id><zh_CN>地格争夺战</zh_CN><en_US>地格争夺战 (SurvivalWar)</en_US></item><item><id>2</id><zh_CN>地格争夺战 (SurvivalWar)跨服活动，请按需补全配置表后启用。</zh_CN><en_US>地格争夺战 (SurvivalWar) cross-server event. Complete required XML sheets before enabling.</en_US></item></text><base_image><item><icon>icon_activitySurvival</icon><bg>banner_activitySurvival</bg><banner>banner_activitySurvival</banner></item></base_image></root>', @gm_now_ms, 1);
*/

-- ============================================================================
-- SECTION 4: GM Operations Helper Snippets (Hot-Reload / Toggle / Inspect)
-- ============================================================================
/*
-- A. Inspect currently scheduled activities on server_id = 1:
SELECT a.id, a.type, a.name, a.status, s.enable, a.visible,
       FROM_UNIXTIME(a.begin_time/1000) AS begin_dt,
       FROM_UNIXTIME(a.end_time/1000)   AS end_dt,
       LENGTH(d.xml_data)               AS xml_bytes
  FROM doomsday_activity.activity a
  JOIN doomsday_activity.activity_server s ON s.activity_id = a.id AND s.server_id = 1
  LEFT JOIN doomsday_activity.activity_data d ON d.activity_id = a.id
 WHERE a.scrap = 0
 ORDER BY a.id;

-- B. Force DoomsdayServer to hot-reload a modified activity XML within 60s:
--    (ActivityConfManager compares activity.last_change_time)
UPDATE doomsday_activity.activity
   SET last_change_time = UNIX_TIMESTAMP() * 1000
 WHERE id = 9100001;

-- C. Temporarily disable an activity on server_id = 1 without deleting XML:
UPDATE doomsday_activity.activity_server SET enable = 0 WHERE activity_id = 9100001 AND server_id = 1;
UPDATE doomsday_activity.activity SET last_change_time = UNIX_TIMESTAMP() * 1000 WHERE id = 9100001;

-- D. Extend all V011 activities by another 365 days:
UPDATE doomsday_activity.activity
   SET end_time = (UNIX_TIMESTAMP() + 365 * 86400) * 1000,
       last_change_time = UNIX_TIMESTAMP() * 1000
 WHERE id BETWEEN 9100001 AND 9100099;
*/
