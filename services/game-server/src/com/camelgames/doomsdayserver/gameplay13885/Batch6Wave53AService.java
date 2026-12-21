package com.camelgames.doomsdayserver.gameplay13885;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import javax.sql.DataSource;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.TransactionCallback;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionTemplate;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.camelgames.doomsdayserver.GameEnums.BattleFieldPosition;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.items.ItemInfo;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.ItemConfManager;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarInspireCostConf;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleData;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleTroopData;
import com.camelgames.doomsdayserver.service.activity.ActivityConfManager;
import com.camelgames.doomsdayserver.service.battle.TroopFormation;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ConfCampWarBattleStage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ConfCampWarBpTask;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ConfCampWarConnect;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ConfCampWarConstant;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ConfCampWarInspire;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ConfCampWarItem;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ConfCampWarKillPoint;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ConfCampWarNode;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ConfCampWarNodeLevel;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ConfCampWarPeerage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ConfDuelWar;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ConfDuelWarBuff;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ConfDuelWarBuffExtra;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ConfDuelWarConstant;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ConfDuelWarDailyReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ConfDuelWarLevel;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ConfDuelWarMonster;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ConfDuelWarPayReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ConfDuelWarPersonalRank;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ConfDuelWarServerRank;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ViewCampWarAllianceRecordItem;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ViewCampWarAllianceScore;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ViewCampWarBpItem;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ViewCampWarCampRecordEntry;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ViewCampWarExtraArmy;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ViewCampWarFightTime;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ViewCampWarInspireEffect;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ViewCampWarItemState;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ViewCampWarMapData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ViewCampWarMapMarch;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ViewCampWarMatchAlli;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ViewCampWarNode;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ViewCampWarPayStage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ViewCampWarPlaneState;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ViewCampWarRound;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ViewCampWarSingleReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ViewCampWarStage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ViewCampWarStageGoal;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ViewCampWarTitanState;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ViewCampWarTroop;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ViewCampWarUserArmy;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ViewCampWarUserRankBox;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ViewCampWarUserScore;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ViewCampWarWildTroop;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ViewDuelWarAccumulateReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ViewDuelWarBattleInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ViewDuelWarBattleUserInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ViewDuelWarBpTask;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ViewDuelWarBpTier;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ViewDuelWarBuffGrid;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ViewDuelWarBuffItem;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ViewDuelWarBuffUpgrade;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ViewDuelWarDailyRewardStatus;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ViewDuelWarEndView;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ViewDuelWarFinalInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ViewDuelWarGroupInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ViewDuelWarPreviewGroupInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ViewDuelWarPreviewInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ViewDuelWarScheduleInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ViewDuelWarScheduleServerInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ViewDuelWarServerInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ViewDuelWarServerRankEntry;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ViewDuelWarServerReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ViewDuelWarUserInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ViewWave53AAlliance;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ViewWave53AMailPvp;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ViewWave53AUser;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailBattleLocation;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailBattleUser;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.log.RewardLog.RewardLogRequestType;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailSolider;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.service.items.ItemService;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.ApplicationBeanFactory;

/**
 * AOZ 1.3.885 Phase 5 Wave 5.3A Service.
 * Single source of truth shared by:
 *   - Official MessagePack RPC Handler: Batch6Wave53AHandler (56 actions, 0 duplicates)
 *   - Static Conf Builders for Conf.java / ConfigManager.java:
 *       WorldDuel: getDuelWarConf() -> `dw_conf`
 *       CampaignFight (10 fields): getCampWarConstantConf() -> `camp_w_const`,
 *         getCampWarNodeConfs() -> `camp_w_n_c`, getCampWarConnectConfs() -> `cw_connects`,
 *         getCampWarPeerageConfs() -> `camp_w_ulr`, getCampWarKillPointConfs() -> `camp_w_kp`,
 *         getCampWarItemConfs() -> `camp_w_item`, getCampWarInspireConfs() -> `cw_inspire`,
 *         getCampWarBpTaskConfs() -> `camp_w_bp`, getCampWarNodeLevelConfs() -> `camp_w_node_lv`,
 *         getCampWarBattleStageConfs() -> `camp_w_stage`
 *   - HybridCLR / HTTP JSON Bridge Servlet: Gameplay13885Servlet (packWorldDuel / packCampaignFight)
 */
public class Batch6Wave53AService {

    // ==================== Default Activity IDs ====================
    public static final long DEFAULT_WORLD_DUEL_ACT_ID = 3087001L;
    public static final long DEFAULT_CAMPAIGN_FIGHT_ACT_ID = 3075001L;

    // ==================== Verified conf/item.xml GIDs (0-based data levels) ====================
    public static final int ITEM_RESOURCE_BOX = 67240142;      // xml level 1..4 -> dl 0..3
    public static final int ITEM_SPEEDUP_5M = 67240022;        // xml level 1..4 -> dl 0..3
    public static final int ITEM_HEAL_SPEEDUP = 67240050;      // xml level 1..4 -> dl 0..3
    public static final int ITEM_RECRUIT_NORMAL = 67240178;    // xml level 1 -> dl 0
    public static final int ITEM_RECRUIT_HIGH = 67240179;      // xml level 1 -> dl 0
    public static final int ITEM_LUCKY_CHEST = 67240195;       // xml level 1 -> dl 0
    public static final int ITEM_GOLD_MAGIC_BOX = 67240220;    // xml level 1..3 -> dl 0..2
    public static final int ITEM_HERO_EXP = 67240177;          // xml level 1..3 -> dl 0..2
    public static final int ITEM_ORE_BOX = 67240191;           // xml level 1..7 -> dl 0..6
    public static final int ITEM_PERIPHERAL_BOX = 67240205;    // xml level 1..6 -> dl 0..5
    public static final int ITEM_TITAN_ALLOY = 67240368;       // xml level 1 -> dl 0
    public static final int ITEM_MAT_CHEST = 67436553;         // xml level 1 -> dl 0
    public static final int ITEM_BLUEPRINT_A = 67240211;       // xml level 1 -> dl 0
    public static final int ITEM_BLUEPRINT_S = 67240214;       // xml level 1 -> dl 0
    public static final int ITEM_COLLECTION_NORMAL = 67240466; // xml level 0 -> dl 0
    public static final int ITEM_COLLECTION_HIGH = 67240467;   // xml level 0 -> dl 0

    // Verified CampaignFight item.xml GIDs (xml level 1 -> 0-based dl 0)
    public static final int ITEM_CF_COIN = 67240445;           // 单极磁石
    public static final int ITEM_CF_WORLD_RP = 67240447;       // 荒原对决荣耀红包
    public static final int ITEM_CF_ALLI_RP = 67240448;        // 荒原对决限定红包

    // Internal gameplay currency/item GIDs (tracked in JSON / DB, NOT passed as Reward unless in item.xml)
    public static final int DW_COIN_GID = 67240468;            // 世界对决代币 (internal balance)
    public static final int CF_ITEM_EXPANSION = 553648130;     // 扩编出击
    public static final int CF_ITEM_REINFORCE = 553648131;     // 据点加固
    public static final int CF_ITEM_DESTRUCTION = 553648132;   // 据点破坏
    public static final int CF_ITEM_PRISM = 553648133;         // 光棱打击
    public static final int CF_ITEM_WHALE = 553648134;         // 幻鲸降临
    public static final int CF_ITEM_AIRBORNE = 553648135;      // 空降
    public static final int[] CF_ALL_ITEM_GIDS = new int[] {
            CF_ITEM_EXPANSION, CF_ITEM_REINFORCE, CF_ITEM_DESTRUCTION,
            CF_ITEM_PRISM, CF_ITEM_WHALE, CF_ITEM_AIRBORNE
    };

    // Verified conf/warrior.xml GIDs
    public static final int WARRIOR_BRAVE_LV1 = 33619971;
    public static final int WARRIOR_GUNNER_LV1 = 33619982;
    public static final int WARRIOR_BRAVE_LV3 = 33619972;
    public static final int WARRIOR_GUNNER_LV3 = 33619983;

    // ==================== Module A: 3087 WorldDuel Constants ====================
    public static final int DW_DEFAULT_STATUS = 3; // DWState.GroupDay2 (active + yesterday report unlocked!)
    public static final int DW_MAX_GRID = 12;
    public static final int DW_ARMY_LIMIT = 50000;
    public static final int DW_ZOMBIE_LIMIT = 10000;
    public static final int DW_BP_LEVEL_COUNT = 10;
    public static final int DW_BP_EXP_STEP = 100;
    public static final int DW_MAX_PVE_MAILS = 20;

    // Official WorldDuel buff GIDs verified in string_zh_cn.txt
    private static final int[] DW_BUFF_GIDS = new int[] {
            419692558, // 士兵攻击 (PercentGid)
            419692564, // 士兵生命 (PercentGid)
            587202562, // 积分加成 (PercentGid)
            587202565, // 部队伤害 (PercentGid)
            587202566, // 部队免伤 (PercentGid)
            587202575  // 众志成城 (出征上限)
    };
    private static final int[] DW_BUFF_EFFECT_TARGETS = new int[] {
            50397254, 50397255, 587202562, 50397497, 50397528, 50462870
    };
    private static final int[] DW_BUFF_BASE_VALUES = new int[] {
            50, 50, 100, 40, 40, 1500
    };
    private static final String[] DW_BUFF_ICONS = new String[] {
            "ac_train_icon3", "ac_train_icon4", "ac_train_icon5",
            "ac_train_icon2", "ac_train_icon1", "ac_train_icon5"
    };
    private static final int[] DW_BUFF_SHOW_RATES = new int[] { 6000, 2500, 1200, 300 };

    // Official WorldDuel Extra Buff GIDs (level 4 affix) verified in string_zh_cn.txt
    private static final int[] DW_EXTRA_GIDS = new int[] {
            587202567, // 立场发生器 (isSkill=1, eff=[150], PercentGid)
            587202568, // 立场强化-进攻 (isSkill=0, eff1=[50397254, 120], PercentGid)
            587202569, // 立场强化-生命 (isSkill=0, eff1=[50397255, 120], PercentGid)
            587202570, // 立场发生器II (isSkill=1, eff=[2])
            587202571, // 天基粒子炮 (isSkill=1, eff=[80])
            587202572, // 天基强化-攻击 (isSkill=0, eff1=[50397254, 150], PercentGid)
            587202573, // 天基强化-生命 (isSkill=0, eff1=[50397255, 150], PercentGid)
            587202574  // 天基粒子炮II (isSkill=1, eff=[2])
    };
    private static final int[] DW_EXTRA_IS_SKILL = new int[] { 1, 0, 0, 1, 1, 0, 0, 1 };
    private static final int[] DW_EXTRA_VALS = new int[] { 150, 120, 120, 2, 80, 150, 150, 2 };
    private static final int[] DW_EXTRA_EFF_GIDS = new int[] {
            587202567, 50397254, 50397255, 587202570, 587202571, 50397254, 50397255, 587202574
    };
    private static final String[] DW_EXTRA_ICONS = new String[] {
            "ac_train_icon1", "ac_train_icon3", "ac_train_icon4", "ac_train_icon1",
            "ac_train_icon2", "ac_train_icon3", "ac_train_icon4", "ac_train_icon2"
    };

    private static final int[] DW_DAILY_SCORES = new int[] { 300, 800, 1500, 2500, 4000, 6000 };
    private static final int[] DW_ACC_SCORES = new int[] { 0, 100, 300, 600, 1200, 2500 };
    private static final int[] DW_BP_TASK_TARGETS = new int[] { 1, 1, 2, 1, 1 };
    private static final int[] DW_BP_TASK_SCORES = new int[] { 100, 120, 150, 120, 110 };
    private static final String[] DW_BP_TASK_DESCS = new String[] {
            "参与世界对决每日模拟战 ($0次)",
            "抽取世界对决战力强化 ($0次)",
            "合成升级世界对决强化 ($0次)",
            "配置世界对决出战部队 ($0次)",
            "领取世界对决每日积分奖励 ($0次)"
    };

    private static final long[] DW_SIM_UIDS = new long[] {
            9701001L, 9701002L, 9701003L, 9701004L, 9701005L, 9701006L, 9701007L, 9701008L
    };
    private static final String[] DW_SIM_NAMES = new String[] {
            "Ares_Vanguard", "Valkyrie_Zero", "Kronos_Blade", "Solar_Archon",
            "Frost_Sentinel", "Iron_Dominion", "Phantom_Striker", "Nova_Overlord"
    };
    private static final String[] DW_SIM_ALLI_SHORTS = new String[] {
            "AVG", "VLK", "KRN", "SLR", "FRS", "IRN", "PHT", "NOV"
    };
    private static final String[] DW_SIM_ALLI_NAMES = new String[] {
            "Ares Vanguard", "Valkyrie Zero", "Kronos Order", "Solar Guard",
            "Frost Empire", "Iron Dominion", "Phantom Legion", "Nova Corps"
    };
    private static final String[] DW_SIM_FLAGS = new String[] {
            "2,1,1", "3,2,1", "4,1,2", "5,3,1", "6,2,2", "1,4,1", "2,5,3", "3,4,2"
    };
    private static final int[] DW_SIM_SERVER_IDS = new int[] { 2, 3, 4, 5, 6, 7, 8, 9 };

    // ==================== Module B: 3075 CampaignFight Constants ====================
    // 动态运营默认值（官方无静态 JSON 表，待官服抓包校准）
    public static final int CF_MAX_GROUP_ID = 3;
    public static final int CF_MIN_CITY_LEVEL = 1;       // confs[1]: 最低参战城市等级（helpInfo_206 $4，待官服抓包校准，内测默认 1）
    public static final int CF_SEASON_ROUND_COUNT = 4;   // confs[2]: 每赛季总轮数（helpInfo_207 $0，与 buildCampWarSchedule 同源，待官服抓包校准）
    public static final int CF_WAITING_MATCH_DAYS = 1;   // confs[3]: 每轮设置参战时间天数（helpInfo_207 $1，与 buildCampWarRound Stage 1 同源，待官服抓包校准）
    public static final int CF_BP_LEVEL_COUNT = 10;      // 动态运营战令档位数（待官服抓包校准）
    public static final int CF_BP_SCORE_STEP = 100;      // 动态运营战令每级积分步长（待官服抓包校准）
    public static final int[] CF_STAGE_GOALS = new int[] { 300, 600, 1000, 1600, 2400 }; // 动态运营单场功绩档位（待官服抓包校准）
    public static final int[] CF_PAY_TARGETS = new int[] { 0, 100, 300, 600, 1200, 2500 }; // 动态运营累充档位（待官服抓包校准）

    // 官方 1.3.885 静态确定性常量（逐项对齐 camp_w_const / camp_w_bp / camp_w_n_c / cw_connects / cw_inspire_cost）
    public static final int CF_MAX_INSPIRE = 20;
    public static final int CF_BP_SCORE_PRICE = 40;       // camp_w_const.cw_bp_sp = 40（每 1 积分所需黄金）
    public static final int CF_BP_TASK_AUTO_SCORE = 50;   // camp_w_bp[1].s = 50
    public static final int CF_BP_TASK_PERSON_LIMIT = 200;// camp_w_bp[2].l = 200
    public static final int CF_SELF_BASE_NODE = 20;       // camp_w_const.all_bases = [20, 21] & camp_w_n_c id=20 (A8, ica=false, l=0)
    public static final int CF_ENEMY_BASE_NODE = 21;      // camp_w_const.all_bases = [20, 21] & camp_w_n_c id=21 (B8, ica=false, l=0)
    public static final int CF_NODE_COUNT = 21;
    public static final int CF_SPY_PRICE = 100;           // camp_w_const.inv_price = 100（黄金）
    public static final int CF_SPY_DURATION_SEC = 600;    // camp_w_const.inv_time = 600（秒，前端 /60 显示 10 分钟）
    public static final int CF_FIGHT_TIME_LEN_MIN = 50;   // camp_w_const.cw_fight_time_len = 50 & camp_w_stage = 5 + 45 = 50 分钟
    public static final long CF_FIGHT_DURATION_SEC = CF_FIGHT_TIME_LEN_MIN * 60L;
    public static final int CF_ITEM_BUFF_DURATION_SEC = 300; // camp_w_item[553648131/553648132].m = 5 分钟
    public static final int[] CF_RECALL_BACK_PRICES = new int[] { 0, 50 }; // camp_w_const.rbp = [0, 50]

    // 官方 20 档鼓舞费用与功绩表（cw_inspire_cost.json / sw_inspire_cost.json / civilization_inspire_cost.xml 完全一致）
    public static final int[] CF_INSPIRE_COSTS = new int[] {
            15, 18, 21, 25, 30, 36, 43, 51, 61, 73,
            87, 104, 124, 148, 176, 209, 249, 296, 352, 399
    };
    public static final int[] CF_INSPIRE_HONORS = new int[] {
            1500, 1800, 2100, 2500, 3000, 3600, 4300, 5100, 6100, 7300,
            8700, 10400, 12400, 14800, 17600, 20900, 24900, 29600, 35200, 39900
    };

    // 官方 1.3.885 camp_w_n_c.json 21 个据点/基地（1..19 可攻据点，20=A8 我方基地，21=B8 敌方基地）
    private static final String[][] CF_NODE_SPECS = new String[][] {
            // {id, canAttack(ica), level(l), name(n), coor}
            { "1",  "1", "1", "A1", "5,3.5" },
            { "2",  "1", "2", "A2", "5,6" },
            { "3",  "1", "1", "A3", "5,8.5" },
            { "4",  "1", "1", "A4", "7.5,2.5" },
            { "5",  "1", "1", "A5", "7.5,4.5" },
            { "6",  "1", "1", "A6", "7.5,7.5" },
            { "7",  "1", "1", "A7", "7.5,9.5" },
            { "8",  "1", "2", "C1", "10,1.5" },
            { "9",  "1", "1", "C2", "10,3.5" },
            { "10", "1", "3", "S1", "10,6" },
            { "11", "1", "1", "C3", "10,8.5" },
            { "12", "1", "2", "C4", "10,10.5" },
            { "13", "1", "1", "B4", "12.5,2.5" },
            { "14", "1", "1", "B5", "12.5,4.5" },
            { "15", "1", "1", "B6", "12.5,7.5" },
            { "16", "1", "1", "B7", "12.5,9.5" },
            { "17", "1", "1", "B1", "15,3.5" },
            { "18", "1", "2", "B2", "15,6" },
            { "19", "1", "1", "B3", "15,8.5" },
            { "20", "0", "0", "A8", "2.5,6" },
            { "21", "0", "0", "B8", "17.5,6" }
    };

    // 官方 1.3.885 cw_connects.json 30 条拓扑连接边：{lid, rid, d}
    private static final int[][] CF_CONNECT_SPECS = new int[][] {
            { 20, 3, 11 }, { 20, 2, 8 }, { 20, 1, 11 },
            { 3, 7, 8 }, { 3, 6, 8 }, { 2, 5, 9 }, { 1, 5, 8 }, { 1, 4, 8 },
            { 7, 12, 8 }, { 7, 11, 8 }, { 6, 10, 9 }, { 5, 10, 9 }, { 5, 9, 8 }, { 4, 9, 8 }, { 4, 8, 8 },
            { 12, 16, 8 }, { 11, 16, 8 }, { 11, 15, 8 }, { 10, 15, 9 }, { 10, 14, 9 }, { 9, 13, 8 }, { 8, 13, 8 },
            { 16, 19, 8 }, { 15, 19, 8 }, { 15, 18, 9 }, { 14, 17, 8 }, { 13, 17, 8 },
            { 19, 21, 11 }, { 18, 21, 8 }, { 17, 21, 11 }
    };

    private static final long[] CF_SIM_ALLI_IDS = new long[] {
            9801001L, 9801002L, 9801003L, 9801004L, 9801005L, 9801006L
    };
    private static final String[] CF_SIM_ALLI_SHORTS = new String[] {
            "SUN", "SKY", "TIT", "PHX", "OBS", "STR"
    };
    private static final String[] CF_SIM_ALLI_NAMES = new String[] {
            "Sun Empire Elite", "Sky League Guard", "Titan Citadel", "Phoenix Order",
            "Obsidian Legion", "Storm Vanguard"
    };
    private static final String[] CF_SIM_ALLI_FLAGS = new String[] {
            "3,2,1", "2,1,1", "4,1,2", "5,3,1", "6,2,2", "1,4,1"
    };
    private static final String[] CF_SIM_LEADERS = new String[] {
            "Emperor_Helios", "Admiral_Zephyr", "Marshal_Atlas", "Captain_Flare",
            "Warden_Onyx", "Lord_Tempest"
    };
    private static final long[] CF_SIM_UIDS = new long[] {
            9811001L, 9811002L, 9811003L, 9811004L, 9811005L, 9811006L, 9811007L
    };
    private static final String[] CF_SIM_USER_NAMES = new String[] {
            "Helios_Prime", "Zephyr_Wing", "Atlas_Shield", "Valkyrie_Nova",
            "Crimson_Lance", "Tempest_Fang", "Aegis_Sniper"
    };

    private static final Random RNG = new Random();

    // CRITICAL STATIC INIT ORDER: `instance` MUST stay BELOW ALL static final constants!
    public static final Batch6Wave53AService instance = new Batch6Wave53AService();

    // ==================== Shared Infrastructure ====================

    private JdbcTemplate jdbc() {
        return jdbcForUser(0L);
    }

    protected JdbcTemplate jdbcForUser(long userId) {
        try {
            GameStorageManager storage = GameStorageManager.getInstance();
            if (storage != null) {
                JdbcDBTool tool = (userId > 0L) ? storage.getDbToolByUserId(userId) : storage.getDbTool();
                if (tool != null && tool.getJdbcTemplate() != null) {
                    DataSource ds = tool.getJdbcTemplate().getDataSource();
                    if (ds != null && TransactionSynchronizationManager.hasResource(ds)) {
                        return tool.getJdbcTemplate();
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        try {
            JdbcTemplate tpl = (JdbcTemplate) ApplicationBeanFactory.getBean("jdbcTemplate");
            if (tpl != null) {
                return tpl;
            }
        } catch (Throwable ignored) {
        }
        try {
            GameStorageManager storage = GameStorageManager.getInstance();
            if (storage != null) {
                JdbcDBTool tool = (userId > 0L) ? storage.getDbToolByUserId(userId) : storage.getDbTool();
                if (tool != null && tool.getJdbcTemplate() != null) {
                    return tool.getJdbcTemplate();
                }
            }
        } catch (Throwable ignored) {
        }
        throw new IllegalStateException("Spring bean 'jdbcTemplate' is not initialized");
    }

    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> queryRows(String sql, Object... args) {
        return (List<Map<String, Object>>) (List<?>) jdbc().queryForList(sql, args);
    }

    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> queryRowsForUser(long userId, String sql, Object... args) {
        return (List<Map<String, Object>>) (List<?>) jdbcForUser(userId).queryForList(sql, args);
    }

    private int execUpdate(String sql, Object... args) {
        return jdbc().update(sql, args);
    }

    private int execUpdateForUser(long userId, String sql, Object... args) {
        return jdbcForUser(userId).update(sql, args);
    }

    private Object lockFor(long userId) {
        return Batch2GameplayService.instance.lockFor(userId);
    }

    protected long currentTimeSec() {
        return nowSec();
    }

    public static long nowSec() {
        return System.currentTimeMillis() / 1000L;
    }

    public static long nowMs() {
        return System.currentTimeMillis();
    }

    public static int serverId() {
        try {
            return ConstantConfig.server_id > 0 ? ConstantConfig.server_id : 1;
        } catch (Throwable ignored) {
            return 1;
        }
    }

    // TINYINT(1)-safe conversion helpers (NEVER raw-cast JDBC columns to Number!)
    public static boolean asBool(Object v) {
        if (v == null) return false;
        if (v instanceof Boolean) return ((Boolean) v).booleanValue();
        if (v instanceof Number) return ((Number) v).intValue() != 0;
        String s = String.valueOf(v).trim();
        return "1".equals(s) || "true".equalsIgnoreCase(s);
    }

    public static int asInt(Object v) {
        if (v == null) return 0;
        if (v instanceof Number) return ((Number) v).intValue();
        if (v instanceof Boolean) return ((Boolean) v).booleanValue() ? 1 : 0;
        try {
            return Integer.parseInt(String.valueOf(v).trim());
        } catch (Exception ignored) {
            return 0;
        }
    }

    public static long asLong(Object v) {
        if (v == null) return 0L;
        if (v instanceof Number) return ((Number) v).longValue();
        if (v instanceof Boolean) return ((Boolean) v).booleanValue() ? 1L : 0L;
        try {
            return Long.parseLong(String.valueOf(v).trim());
        } catch (Exception ignored) {
            return 0L;
        }
    }

    public static String asStr(Object v, String defVal) {
        if (v == null) return defVal;
        String s = String.valueOf(v);
        return s.isEmpty() ? defVal : s;
    }

    public static String normalizeCommaFlag(String flag) {
        if (flag == null || flag.trim().isEmpty()) return "1,1,1";
        String f = flag.trim().replace('_', ',');
        if (!f.contains(",")) return "1,1,1";
        return f;
    }

    private static boolean isCurrencyGid(int gid) {
        return gid == GlobalType.mojo.id()
                || gid == GlobalType.freeMojo.id()
                || gid == GlobalType.food.id()
                || gid == GlobalType.oil.id()
                || gid == GlobalType.iron.id()
                || gid == GlobalType.rareEarth.id();
    }

    private static boolean isItemRegistered(int itemGid) {
        if (itemGid <= 0) return false;
        try {
            return ConfigManager.getInstance() != null
                    && ConfigManager.getInstance().getItemConfMap() != null
                    && ConfigManager.getInstance().getItemConfMap().containsKey(itemGid);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean isRewardValidForService(Reward r) {
        if (r == null || r.getId() <= 0 || r.getCount() <= 0) return false;
        if (isCurrencyGid(r.getId())) return true;
        try {
            if (ConfigManager.getInstance() == null || ConfigManager.getInstance().getItemConfMap() == null) {
                return true;
            }
            return ItemConfManager.getInstance().getItemLevelConf(r.getId(), r.getLevel()) != null;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private void safeGiveRewards(UserInfo user, List<Reward> rewards) {
        if (user == null || rewards == null || rewards.isEmpty()) return;
        List<Reward> valid = new ArrayList<Reward>();
        for (Reward r : rewards) {
            if (isRewardValidForService(r)) {
                valid.add(r);
            }
        }
        if (!valid.isEmpty() && RewardService.getInstance() != null) {
            RewardService.getInstance().giveRewards(user, Reward.getCombineRewards(valid));
        }
    }

    private int getTotalOwnedItemCount(long userId, int itemGid) {
        if (ItemService.instance == null || itemGid <= 0) return 0;
        try {
            List<ItemInfo> items = ItemService.instance.getItems(userId, itemGid);
            if (items == null || items.isEmpty()) return 0;
            int total = 0;
            for (ItemInfo item : items) {
                if (item != null && item.getCount() > 0 && !item.isExpireTime()) {
                    total += item.getCount();
                }
            }
            return total;
        } catch (Throwable ignored) {
            return 0;
        }
    }

    private boolean consumeOwnedItem(UserInfo user, int itemGid, int needCount) {
        if (user == null || itemGid <= 0 || needCount <= 0 || !isItemRegistered(itemGid)) return false;
        int owned = getTotalOwnedItemCount(user.getId(), itemGid);
        if (owned < needCount) return false;
        List<ItemInfo> items = ItemService.instance.getItems(user.getId(), itemGid);
        int remain = needCount;
        if (items != null) {
            for (ItemInfo item : items) {
                if (remain <= 0) break;
                if (item == null || item.getCount() <= 0 || item.isExpireTime()) continue;
                int take = Math.min(remain, item.getCount());
                RewardService.getInstance().pay(user, itemGid, take, item.getLevel());
                remain -= take;
            }
        }
        return remain == 0;
    }

    private String payMojo(UserInfo user, int mojoCost, String sceneLabel) {
        if (mojoCost <= 0) return null;
        if (user.getMojoAndFreeMojo() < mojoCost) {
            return sceneLabel + " 金币不足（需要 " + mojoCost + " 金币）";
        }
        if (RewardService.getInstance() != null) {
            RewardService.getInstance().pay(user, GlobalType.mojo.id(), mojoCost);
        } else {
            int freeUsed = Math.min(Math.max(0, user.getFreeMojo()), mojoCost);
            int paidUsed = mojoCost - freeUsed;
            user.setFreeMojo(user.getFreeMojo() - freeUsed);
            user.setMojo(user.getMojo() - paidUsed);
            if (AccountService.instance != null) {
                AccountService.instance.update(user);
            }
        }
        return null;
    }

    private void restoreMojoAfterFailure(UserInfo user, int prevMojo, int prevFreeMojo, boolean managedByInnerTx) {
        user.setMojo(prevMojo);
        user.setFreeMojo(prevFreeMojo);
        try {
            CommonResponse.getUpdate(user.getId()).mojo = user.getMojoAndFreeMojo();
        } catch (Throwable ignored) {
        }
        if (!managedByInnerTx && AccountService.instance != null) {
            try {
                AccountService.instance.update(user);
            } catch (Throwable ignored) {
            }
        }
    }

    private interface CampWarTxBody {
        CampaignFightResult execute(TransactionStatus txStatus);
    }

    private CampaignFightResult runInCampWarTx(long userId, final CampWarTxBody body) {
        JdbcTemplate tpl = jdbcForUser(userId);
        DataSource ds = (tpl != null) ? tpl.getDataSource() : null;
        boolean insideExistingTx = (ds != null && TransactionSynchronizationManager.hasResource(ds));
        if (ds != null && !insideExistingTx) {
            TransactionTemplate tx = new TransactionTemplate(new DataSourceTransactionManager(ds));
            return (CampaignFightResult) tx.execute(new TransactionCallback() {
                @Override
                public Object doInTransaction(TransactionStatus status) {
                    return body.execute(status);
                }
            });
        }
        return body.execute(null);
    }

    private String executeCampWarChargedAction(final UserInfo user, final int mojoCost, final String sceneLabel,
                                               final TransactionStatus txStatus,
                                               final Runnable mutateAndSave, final Runnable restoreState) {
        if (mojoCost <= 0) {
            mutateAndSave.run();
            return null;
        }
        final int prevMojo = user.getMojo();
        final int prevFreeMojo = user.getFreeMojo();
        JdbcTemplate tpl = jdbcForUser(user.getId());
        if (tpl != null) {
            List<Map<String, Object>> balRows = tpl.queryForList(
                    "SELECT mojo, free_mojo FROM doomsday_game1.user_info WHERE id=? FOR UPDATE",
                    new Object[] { Long.valueOf(user.getId()) });
            if (balRows != null && !balRows.isEmpty()) {
                Map<String, Object> bal = balRows.get(0);
                int dbPaid = ((Number) bal.get("mojo")).intValue();
                int dbFree = ((Number) bal.get("free_mojo")).intValue();
                int paid = dbPaid;
                int free = dbFree;
                Object[] old = user.getOldColumnValue();
                List<String> columns = Arrays.asList(user.getEntryColunms());
                int mIdx = columns.indexOf("mojo");
                int fIdx = columns.indexOf("free_mojo");
                Object prevOldM = (old != null && mIdx >= 0) ? old[mIdx] : null;
                Object prevOldF = (old != null && fIdx >= 0) ? old[fIdx] : null;
                if (old != null && mIdx >= 0 && fIdx >= 0
                        && prevOldM instanceof Number && prevOldF instanceof Number) {
                    paid = Math.addExact(paid, user.getMojo() - ((Number) prevOldM).intValue());
                    free = Math.addExact(free, user.getFreeMojo() - ((Number) prevOldF).intValue());
                }
                if (paid < 0 || free < 0 || (long) paid + (long) free < (long) mojoCost) {
                    return sceneLabel + " 金币不足（需要 " + mojoCost + " 金币）";
                }
                int freeUsed = Math.min(free, mojoCost);
                int paidUsed = mojoCost - freeUsed;
                int newPaid = paid - paidUsed;
                int newFree = free - freeUsed;
                int updated = tpl.update(
                        "UPDATE doomsday_game1.user_info SET mojo=?, free_mojo=? WHERE id=? AND mojo=? AND free_mojo=?",
                        new Object[] { Integer.valueOf(newPaid), Integer.valueOf(newFree),
                                Long.valueOf(user.getId()), Integer.valueOf(dbPaid), Integer.valueOf(dbFree) });
                if (updated != 1) {
                    return sceneLabel + " 余额已变更，请重试";
                }
                user.setMojo(newPaid);
                user.setFreeMojo(newFree);
                if (old != null && mIdx >= 0 && fIdx >= 0) {
                    old[mIdx] = Integer.valueOf(newPaid);
                    old[fIdx] = Integer.valueOf(newFree);
                }
                try {
                    mutateAndSave.run();
                } catch (Throwable t) {
                    if (txStatus != null) {
                        txStatus.setRollbackOnly();
                    } else {
                        try {
                            tpl.update(
                                    "UPDATE doomsday_game1.user_info SET mojo=?, free_mojo=? WHERE id=?",
                                    new Object[] { Integer.valueOf(dbPaid), Integer.valueOf(dbFree),
                                            Long.valueOf(user.getId()) });
                        } catch (Throwable ignored) {
                        }
                    }
                    if (restoreState != null) {
                        restoreState.run();
                    }
                    user.setMojo(prevMojo);
                    user.setFreeMojo(prevFreeMojo);
                    if (old != null && mIdx >= 0 && fIdx >= 0) {
                        old[mIdx] = prevOldM;
                        old[fIdx] = prevOldF;
                    }
                    try {
                        CommonResponse.getUpdate(user.getId()).mojo = user.getMojoAndFreeMojo();
                    } catch (Throwable ignored) {
                    }
                    return sceneLabel + " 保存失败，已回滚扣款";
                }
                try {
                    if (paidUsed > 0) {
                        RequestContext.addRewardLog(user.getId(), new RewardLog(
                                GlobalType.mojo.id(), -paidUsed, RewardLogRequestType.DeltaReward, String.valueOf(newPaid)));
                    }
                    if (freeUsed > 0) {
                        RequestContext.addRewardLog(user.getId(), new RewardLog(
                                GlobalType.freeMojo.id(), -freeUsed, RewardLogRequestType.DeltaReward, String.valueOf(newFree)));
                    }
                    CommonResponse.getUpdate(user.getId()).mojo = user.getMojoAndFreeMojo();
                } catch (Throwable ignored) {
                }
                return null;
            }
        }
        String err = payMojo(user, mojoCost, sceneLabel);
        if (err != null) {
            if (txStatus != null) {
                txStatus.setRollbackOnly();
            }
            return err;
        }
        try {
            mutateAndSave.run();
            return null;
        } catch (Throwable t) {
            if (txStatus != null) {
                txStatus.setRollbackOnly();
            }
            if (restoreState != null) {
                restoreState.run();
            }
            restoreMojoAfterFailure(user, prevMojo, prevFreeMojo, txStatus != null);
            return sceneLabel + " 保存失败，已回滚扣款";
        }
    }

    public static class AllianceIdentity {
        public long allianceId;
        public String name;
        public String shortName;
        public String flag; // ALWAYS comma-separated e.g. "1,1,1"
        public int serverId;
        public long power;
        public int memberCount;
    }

    public AllianceIdentity resolveUserAlliance(UserInfo user) {
        AllianceIdentity id = new AllianceIdentity();
        id.serverId = serverId();
        id.flag = "1,1,1";
        id.power = 58000000L;
        id.memberCount = 36;
        long realAid = (user != null && user.hasAlliance()) ? user.getAllianceId() : 0L;
        if (realAid > 0L) {
            id.allianceId = realAid;
            try {
                if (WorldAllianceManager.getInstance() != null) {
                    WorldAlliance wa = WorldAllianceManager.getInstance().getAllianceRead(realAid);
                    if (wa != null) {
                        id.name = (wa.getName() != null && !wa.getName().isEmpty()) ? wa.getName() : ("Alliance#" + realAid);
                        id.shortName = (wa.getShortName() != null && !wa.getShortName().isEmpty()) ? wa.getShortName() : "ALY";
                        id.flag = normalizeCommaFlag(wa.getFlag());
                        id.power = wa.getPower() > 0L ? wa.getPower() : 58000000L;
                        id.memberCount = wa.getMemberCount() > 0 ? wa.getMemberCount() : 36;
                        return id;
                    }
                }
            } catch (Throwable ignored) {
            }
            id.name = "Alliance#" + realAid;
            id.shortName = "ALY";
            return id;
        }
        long uid = (user != null) ? user.getId() : 1L;
        id.allianceId = 820000L + (uid % 100000L);
        id.name = "Sky Vanguard";
        id.shortName = "SKY";
        return id;
    }

    public ViewWave53AUser buildWave53AUser(long uid, String fallbackName, int srvId,
                                            long alliId, String alliShort, String alliFull,
                                            String alliFlag, int power, int rankIndex,
                                            long rankScore, long cwLadderScore) {
        ViewWave53AUser out = new ViewWave53AUser();
        ViewUserSimple base = null;
        try {
            if (ViewService.instance != null && uid > 0L && uid < 9000000L) {
                base = ViewService.instance.createSimplestUserInfoView(uid);
            }
        } catch (Throwable ignored) {
            base = null;
        }
        if (base != null) {
            out.id = base.id;
            out.level = base.level;
            out.cityLevel = base.cityLevel;
            out.name = base.name;
            out.power = base.power;
            out.allianceId = base.allianceId;
            out.allianceFullName = base.allianceFullName;
            out.allianceShortName = base.allianceShortName;
            out.allianceFlag = base.allianceFlag != null ? normalizeCommaFlag(base.allianceFlag) : null;
            out.vip = base.vip;
            out.icon = base.icon;
            out.customIcon = base.customIcon;
            out.serverId = base.serverId;
            out.x = base.x;
            out.y = base.y;
            out.iconBox = base.iconBox;
            out.battleTechs = base.battleTechs;
        }
        if (out.id == null) out.id = Long.valueOf(uid);
        if (out.level == null || out.level.intValue() <= 0) out.level = Integer.valueOf(30);
        if (out.cityLevel == null || out.cityLevel.intValue() <= 0) out.cityLevel = Integer.valueOf(30);
        if (out.name == null || out.name.isEmpty()) {
            out.name = (fallbackName != null && !fallbackName.isEmpty()) ? fallbackName : ("Commander#" + uid);
        }
        if (out.power == null || out.power.intValue() <= 0) {
            out.power = Integer.valueOf(power > 0 ? power : 5500000);
        }
        if (out.allianceId == null || out.allianceId.longValue() <= 0L) {
            out.allianceId = Long.valueOf(alliId);
        }
        if (out.allianceShortName == null || out.allianceShortName.isEmpty()) {
            out.allianceShortName = alliShort != null ? alliShort : "SKY";
        }
        if (out.allianceFullName == null || out.allianceFullName.isEmpty()) {
            out.allianceFullName = alliFull != null ? alliFull : "Sky Vanguard";
        }
        if (out.allianceFlag == null || out.allianceFlag.isEmpty()) {
            out.allianceFlag = normalizeCommaFlag(alliFlag);
        }
        if (out.icon == null) out.icon = Long.valueOf(1L + (Math.abs(uid) % 6L));
        if (out.customIcon == null) out.customIcon = Long.valueOf(-1L);
        if (out.iconBox == null) out.iconBox = Integer.valueOf(0);
        if (out.vip == null) out.vip = Integer.valueOf(10);
        if (srvId > 0) {
            out.serverId = Integer.valueOf(srvId);
        } else if (out.serverId == null || out.serverId.intValue() <= 0) {
            out.serverId = Integer.valueOf(serverId());
        }
        if (out.x == null) out.x = Integer.valueOf(500);
        if (out.y == null) out.y = Integer.valueOf(500);
        out.commonRankIndex = Integer.valueOf(Math.max(1, rankIndex));
        out.commnRankScore = Long.valueOf(Math.max(0L, rankScore));
        out.rankScore = Integer.valueOf((int) Math.min(Integer.MAX_VALUE, Math.max(0L, rankScore)));
        out.cwLadderScore = Long.valueOf(Math.max(0L, cwLadderScore > 0L ? cwLadderScore : rankScore));
        out.nicknameEffect = Integer.valueOf(0);
        if (out.battleTechs == null || out.battleTechs.isEmpty()) {
            out.battleTechs = defaultTechAttrs();
        }
        return out;
    }

    public ViewWave53AAlliance buildWave53AAlliance(long alliId, String shortName, String name, String flag,
                                                    int srvId, long power, int memberCount,
                                                    int rankIndex, long rankScore, String leaderName) {
        ViewWave53AAlliance a = new ViewWave53AAlliance();
        a.id = alliId;
        a.shortName = (shortName != null && !shortName.isEmpty()) ? shortName : "ALY";
        a.name = (name != null && !name.isEmpty()) ? name : ("Alliance#" + alliId);
        a.flag = normalizeCommaFlag(flag);
        a.serverId = Integer.valueOf(srvId > 0 ? srvId : serverId());
        a.power = Long.valueOf(power > 0L ? power : 50000000L);
        a.memberCount = Integer.valueOf(memberCount > 0 ? memberCount : 36);
        a.maxMemberCount = Integer.valueOf(100);
        a.rank = Integer.valueOf(rankIndex);
        a.commonRankIndex = Integer.valueOf(rankIndex);
        a.commnRankScore = Long.valueOf(Math.max(0L, rankScore));
        a.swLadderXp = Integer.valueOf((int) Math.min(Integer.MAX_VALUE, Math.max(1000L, rankScore)));
        ViewWave53AUser chief = buildWave53AUser(
                9900000L + (Math.abs(alliId) % 90000L),
                (leaderName != null && !leaderName.isEmpty()) ? leaderName : ("Leader_" + a.shortName),
                a.serverId.intValue(), alliId, a.shortName, a.name, a.flag, 6200000, 1, rankScore, rankScore);
        a.chiefInfo = chief;
        return a;
    }

    public static List<Integer> defaultTechAttrs() {
        return new ArrayList<Integer>(Arrays.asList(
                50397213, 350, 50397214, 320, 50397215, 340,
                50397216, 310, 50397217, 380, 50397218, 300,
                50397254, 420, 50397255, 390, 50397279, 280));
    }

    public static Map<Integer, Integer> defaultMirrorArmy() {
        Map<Integer, Integer> m = new LinkedHashMap<Integer, Integer>();
        m.put(WARRIOR_BRAVE_LV1, 600);
        m.put(WARRIOR_GUNNER_LV1, 600);
        m.put(WARRIOR_BRAVE_LV3, 400);
        m.put(WARRIOR_GUNNER_LV3, 400);
        return m;
    }

    public static List<Integer> soldierMapToFlatList(Map<Integer, Integer> map) {
        List<Integer> out = new ArrayList<Integer>();
        if (map != null) {
            for (Map.Entry<Integer, Integer> e : map.entrySet()) {
                if (e.getKey() != null && e.getValue() != null && e.getValue().intValue() > 0) {
                    out.add(e.getKey());
                    out.add(e.getValue());
                }
            }
        }
        return out;
    }

    public static Map<Integer, Integer> flatListToSoldierMap(List<Integer> flat) {
        Map<Integer, Integer> map = new LinkedHashMap<Integer, Integer>();
        if (flat != null) {
            for (int i = 0; i + 1 < flat.size(); i += 2) {
                Integer gid = flat.get(i);
                Integer cnt = flat.get(i + 1);
                if (gid != null && cnt != null && gid.intValue() > 0 && cnt.intValue() > 0) {
                    int prev = map.containsKey(gid) ? map.get(gid).intValue() : 0;
                    map.put(gid, Integer.valueOf(prev + cnt.intValue()));
                }
            }
        }
        return map;
    }

    public static int sumSoldierCount(Map<Integer, Integer> map) {
        int total = 0;
        if (map != null) {
            for (Integer v : map.values()) {
                if (v != null && v.intValue() > 0) total += v.intValue();
            }
        }
        return total;
    }

    private static Map<Integer, Integer> parseIntIntMapJson(String json) {
        Map<Integer, Integer> out = new LinkedHashMap<Integer, Integer>();
        if (json == null || json.trim().isEmpty()) return out;
        try {
            JSONObject obj = JSON.parseObject(json);
            if (obj != null) {
                for (String key : obj.keySet()) {
                    try {
                        out.put(Integer.valueOf(Integer.parseInt(key)), Integer.valueOf(obj.getIntValue(key)));
                    } catch (Exception ignored) {
                    }
                }
            }
        } catch (Exception ignored) {
        }
        return out;
    }

    private static List<Integer> parseIntListJson(String json) {
        List<Integer> out = new ArrayList<Integer>();
        if (json == null || json.trim().isEmpty()) return out;
        try {
            JSONArray arr = JSON.parseArray(json);
            if (arr != null) {
                for (int i = 0; i < arr.size(); i++) {
                    out.add(Integer.valueOf(arr.getIntValue(i)));
                }
            }
        } catch (Exception ignored) {
        }
        return out;
    }

    private static String toKeyMapJson(Map<?, ?> map) {
        Map<String, Object> out = new LinkedHashMap<String, Object>();
        if (map != null) {
            for (Map.Entry<?, ?> e : map.entrySet()) {
                out.put(String.valueOf(e.getKey()), e.getValue());
            }
        }
        return JSON.toJSONString(out);
    }

    private static Map<String, Integer> toStringKeyIntMap(Map<Integer, Integer> src) {
        Map<String, Integer> out = new LinkedHashMap<String, Integer>();
        if (src != null) {
            for (Map.Entry<Integer, Integer> e : src.entrySet()) {
                out.put(String.valueOf(e.getKey()), e.getValue());
            }
        }
        return out;
    }

    private static List<Map<String, Object>> packRewards(List<Reward> rewards) {
        List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
        if (rewards != null) {
            for (Reward r : rewards) {
                if (r == null) continue;
                Map<String, Object> m = new LinkedHashMap<String, Object>();
                m.put("gid", r.getId());
                m.put("level", r.getLevel());
                m.put("count", r.getCount());
                list.add(m);
            }
        }
        return list;
    }

    public BattleData buildSimulatedBattleData(long battleId, ViewWave53AUser atk, ViewWave53AUser def, boolean atkWin) {
        return buildSimulatedBattleData(battleId, atk, def, defaultMirrorArmy(), atkWin);
    }

    public BattleData buildSimulatedBattleData(long battleId, ViewWave53AUser atk, ViewWave53AUser def,
                                               Map<Integer, Integer> atkArmy, boolean atkWin) {
        BattleData bd = new BattleData();
        bd.id = battleId > 0L ? battleId : (nowMs() / 10L);
        long atkId = (atk != null && atk.id != null) ? atk.id.longValue() : 1L;
        long defId = (def != null && def.id != null) ? def.id.longValue() : 9701001L;
        long atkSourceId = atkId;
        long defSourceId = (defId != atkId) ? defId : (defId + 1L);

        bd.attacker = atkId;
        bd.defender = defId;
        bd.attackArmySourceId = Long.valueOf(atkSourceId);
        bd.defenceArmySourceId = Long.valueOf(defSourceId);
        bd.attackerWin = Boolean.valueOf(atkWin);
        bd.maxWarriorInBattle = 2000;
        bd.skipFrame = 0;
        bd.randomSeed = Integer.valueOf(3087);

        // Sanitize attacker soldiers against WarriorConfManager; fall back to defaultMirrorArmy if empty
        Map<Integer, Integer> validAtk = new LinkedHashMap<Integer, Integer>();
        if (atkArmy != null) {
            for (Map.Entry<Integer, Integer> e : atkArmy.entrySet()) {
                if (e.getKey() != null && e.getValue() != null && e.getValue().intValue() > 0) {
                    if (WarriorConfManager.getInstance() == null
                            || WarriorConfManager.getInstance().getWarriorConf(e.getKey().intValue()) != null) {
                        validAtk.put(e.getKey(), Math.min(2000, e.getValue().intValue()));
                    }
                }
            }
        }
        if (validAtk.isEmpty()) {
            validAtk = new LinkedHashMap<Integer, Integer>(defaultMirrorArmy());
        }

        // Build defender army scaled so the 3D battle plays out vividly (~6-12s) with expected winner
        Map<Integer, Integer> validDef = new LinkedHashMap<Integer, Integer>();
        for (Map.Entry<Integer, Integer> e : validAtk.entrySet()) {
            int cnt = e.getValue().intValue();
            int scaled = atkWin ? Math.max(20, (cnt * 35) / 100) : Math.max(80, (cnt * 180) / 100);
            validDef.put(e.getKey(), Math.min(2000, scaled));
        }

        if (atk != null) {
            atk.armySourceId = Long.valueOf(atkSourceId);
            bd.users.put(Long.valueOf(atkId), atk);
        }
        if (def != null) {
            def.armySourceId = Long.valueOf(defSourceId);
            bd.users.put(Long.valueOf(defId), def);
        }

        if (atk != null && def != null && WarriorConfManager.getInstance() != null) {
            BattleTroopData atkTroop = new BattleTroopData();
            atkTroop.troopId = atkId;
            atkTroop.userId = Long.valueOf(atkId);
            atkTroop.armyId = Integer.valueOf(-1);
            atkTroop.armySourceId = Long.valueOf(atkSourceId);
            atkTroop.arriveTime = 0L;
            atkTroop.arriveFrame = 0;
            atkTroop.isAttack = Boolean.TRUE;
            atkTroop.userView = atk;
            new TroopFormation(atkId, validAtk).buildData(atkTroop, BattleFieldPosition.top);

            BattleTroopData defTroop = new BattleTroopData();
            defTroop.troopId = -Math.abs(defId == 0L ? 9701001L : defId);
            defTroop.userId = Long.valueOf(defId);
            defTroop.armyId = Integer.valueOf(-1);
            defTroop.armySourceId = Long.valueOf(defSourceId);
            defTroop.arriveTime = 0L;
            defTroop.arriveFrame = 0;
            defTroop.isAttack = Boolean.FALSE;
            defTroop.userView = def;
            new TroopFormation(defId, validDef).buildData(defTroop, BattleFieldPosition.bottom);

            bd.marchingTroops.add(atkTroop);
            bd.marchingTroops.add(defTroop);
        }
        return bd;
    }

    private ViewMailBattleUser buildMailBattleUser(ViewWave53AUser user, Map<Integer, Integer> army, boolean winner) {
        ViewMailBattleUser u = new ViewMailBattleUser();
        u.user = user;
        u.powerLose = Integer.valueOf(winner ? 10500 : 46000);
        u.resource = new ArrayList<Integer>();
        u.soliders = new ArrayList<ViewMailSolider>();
        u.effs = defaultTechAttrs();
        u.petLevel = 0;
        u.titanStaminaCost = new ArrayList<Integer>();
        Map<Integer, Integer> src = (army != null && !army.isEmpty()) ? army : defaultMirrorArmy();
        for (Map.Entry<Integer, Integer> e : src.entrySet()) {
            int cnt = e.getValue() != null ? e.getValue().intValue() : 0;
            if (cnt <= 0) continue;
            ViewMailSolider ms = new ViewMailSolider(e.getKey().intValue());
            int injury = winner ? Math.max(1, cnt / 14) : Math.max(1, cnt * 2 / 3);
            ms.survival = Integer.valueOf(Math.max(0, cnt - injury));
            ms.injury = Integer.valueOf(injury);
            ms.death = Integer.valueOf(0);
            ms.kill = Integer.valueOf(winner ? Math.max(12, cnt / 2) : Math.max(5, cnt / 5));
            ms.killPop = ms.kill;
            u.soliders.add(ms);
        }
        return u;
    }

    public ViewWave53AMailPvp buildDuelWarMailPvp(long mailId, ViewWave53AUser atk, ViewWave53AUser def,
                                                  Map<Integer, Integer> atkArmy, boolean atkWin, int waveScore) {
        ViewWave53AMailPvp mail = new ViewWave53AMailPvp();
        mail.playBackId = Long.valueOf(mailId > 0L ? mailId : 9711001L);
        mail.atkVictory = Boolean.valueOf(atkWin);
        mail.quickFight = Boolean.FALSE;
        mail.massacre = Boolean.FALSE;
        mail.heroWoundToDeath = Boolean.FALSE;
        mail.duelWarId = Long.valueOf(DEFAULT_WORLD_DUEL_ACT_ID);
        mail.v4 = Integer.valueOf((int) nowSec());
        mail.v7 = Integer.valueOf(Math.max(1, waveScore));
        ViewMailBattleLocation loc = new ViewMailBattleLocation();
        loc.gid = Integer.valueOf(17039433);
        loc.x = Integer.valueOf(500);
        loc.y = Integer.valueOf(500);
        mail.location = loc;
        mail.totalRes = new ArrayList<Integer>();
        mail.attackers = new ArrayList<ViewMailBattleUser>();
        mail.attackers.add(buildMailBattleUser(atk, atkArmy, atkWin));
        mail.defenders = new ArrayList<ViewMailBattleUser>();
        mail.defenders.add(buildMailBattleUser(def, defaultMirrorArmy(), !atkWin));
        return mail;
    }

    // =========================================================================
    // MODULE A: 3087 WorldDuel / DW (15 RPCs: 971180 - 971195)
    // =========================================================================

    public static class WorldDuelState {
        public long userId;
        public long actId;
        public int status = DW_DEFAULT_STATUS;
        public boolean qualify = true;
        public boolean needGuide = false;
        public long myScore = 2400L;
        public int todayMaxScore = 1200;
        public int wave = 2;
        public int pveFightCount = 0;
        public long fighterId = 0L;
        public Map<Integer, Integer> soldiers = new LinkedHashMap<Integer, Integer>();
        public JSONArray buffGrids = new JSONArray();
        public int buffDrawCount = 0;
        public int buffFreeDrawCount = 3;
        public int coins = 500;
        public int dailyClaimedMask = 0;
        public int winRewardStatus = 1;
        public int loseRewardStatus = 0;
        public int chargeItemCount = 300;
        public int accClaimedMask = 0;
        public int bpExp = 250;
        public boolean bpUnlocked = true;
        public long bpClaimedMask = 0L;
        public Map<Integer, Integer> bpTaskProgress = new LinkedHashMap<Integer, Integer>();
        public int bpTaskClaimedMask = 0;
        public int bpGachaLeft = 2;
        public JSONArray pveMails = new JSONArray();
    }

    public static class WorldDuelResult {
        public boolean ok;
        public String message;
        public long actId;
        public WorldDuelState state;
        public AllianceIdentity myAlliance;
        public List<Reward> grantedRewards = new ArrayList<Reward>();
        public Integer newBuffId;
        public List<ViewDuelWarBuffUpgrade> buffUpgrades = new ArrayList<ViewDuelWarBuffUpgrade>();
        public long lastPlayBackId;
        public int lastBaseScore;
        public int lastWaveScore;
        public int lastWaveRatio;
        public int lastAddScore;
        public int lastAddScoreRatio;
        public int lastTotalBattleScore;
        public int lastFreeBuffCount;
        public int lastFreeGridCount;
        public long detailTargetUid;
        public BattleData battleReport;
        public ViewWave53AMailPvp pvpMail;
        public ViewDuelWarBattleInfo yesterdayBattleInfo;
    }

    private JSONArray buildDefaultWorldDuelBuffGrids() {
        JSONArray arr = new JSONArray();
        long now = nowMs();
        // 12 slots: 0..2 occupied with starter lv1 buffs (2x id=1 Attack + 1x id=5 HP so Blend works immediately!),
        // 3..6 empty unlocked, 7 unlockable hint (lockType=3), 8 BP lock (lockType=1),
        // 9 PVE lock (lockType=4), 10..11 time lock (lockType=2)
        int[] starterBuffIds = new int[] { 1, 1, 5 };
        for (int idx = 0; idx < DW_MAX_GRID; idx++) {
            JSONObject g = new JSONObject();
            g.put("idx", idx + 1);
            if (idx < starterBuffIds.length) {
                g.put("lock", false);
                g.put("l_t", 0);
                g.put("b_id", starterBuffIds[idx]);
                g.put("e_g", 0);
                g.put("c_t", now - (10000L * (idx + 1)));
            } else if (idx < 7) {
                g.put("lock", false);
                g.put("l_t", 0);
                g.put("b_id", 0);
                g.put("e_g", 0);
                g.put("c_t", 0L);
            } else if (idx == 7) {
                g.put("lock", true);
                g.put("l_t", 3); // unlockable hint
                g.put("b_id", 0);
                g.put("e_g", 0);
                g.put("c_t", 0L);
            } else if (idx == 8) {
                g.put("lock", true);
                g.put("l_t", 1); // BP lock
                g.put("b_id", 0);
                g.put("e_g", 0);
                g.put("c_t", 0L);
            } else if (idx == 9) {
                g.put("lock", true);
                g.put("l_t", 4); // PVE lock
                g.put("b_id", 0);
                g.put("e_g", 0);
                g.put("c_t", 0L);
            } else {
                g.put("lock", true);
                g.put("l_t", 2); // time lock
                g.put("u_l_t", now + (long) (idx - 9) * 3600000L);
                g.put("b_id", 0);
                g.put("e_g", 0);
                g.put("c_t", 0L);
            }
            arr.add(g);
        }
        return arr;
    }

    private JSONArray buildDefaultWorldDuelPveMails() {
        JSONArray arr = new JSONArray();
        JSONObject m = new JSONObject();
        m.put("pbid", 97115001L);
        m.put("enemyIdx", 0);
        m.put("win", true);
        m.put("score", 1200);
        m.put("wave", 2);
        m.put("time", nowSec() - 1800L);
        arr.add(m);
        return arr;
    }

    private WorldDuelState loadOrInitWorldDuel(long userId, long actId) {
        long aid = actId > 0L ? actId : DEFAULT_WORLD_DUEL_ACT_ID;
        List<Map<String, Object>> rows = queryRows(
                "SELECT * FROM doomsday_game1.user_world_duel WHERE user_id=? AND act_id=? LIMIT 1",
                userId, aid);
        if (rows != null && !rows.isEmpty()) {
            Map<String, Object> r = rows.get(0);
            WorldDuelState s = new WorldDuelState();
            s.userId = userId;
            s.actId = aid;
            s.status = asInt(r.get("status"));
            if (s.status < 1 || s.status > 12) s.status = DW_DEFAULT_STATUS;
            s.qualify = asBool(r.get("qualify"));
            s.needGuide = asBool(r.get("need_guide"));
            s.myScore = asLong(r.get("my_score"));
            s.todayMaxScore = asInt(r.get("today_max_score"));
            s.wave = asInt(r.get("wave"));
            s.pveFightCount = asInt(r.get("pve_fight_count"));
            s.fighterId = asLong(r.get("fighter_id"));
            s.soldiers = parseIntIntMapJson(asStr(r.get("soldiers_json"), "{}"));
            if (s.soldiers.isEmpty()) s.soldiers = defaultMirrorArmy();
            try {
                JSONArray bg = JSON.parseArray(asStr(r.get("buff_grids_json"), "[]"));
                s.buffGrids = (bg != null && bg.size() == DW_MAX_GRID) ? bg : buildDefaultWorldDuelBuffGrids();
            } catch (Exception ignored) {
                s.buffGrids = buildDefaultWorldDuelBuffGrids();
            }
            s.buffDrawCount = asInt(r.get("buff_draw_count"));
            s.buffFreeDrawCount = asInt(r.get("buff_free_draw_count"));
            s.coins = asInt(r.get("coins"));
            s.dailyClaimedMask = asInt(r.get("daily_claimed_mask"));
            s.winRewardStatus = asInt(r.get("win_reward_status"));
            s.loseRewardStatus = asInt(r.get("lose_reward_status"));
            s.chargeItemCount = asInt(r.get("charge_item_count"));
            s.accClaimedMask = asInt(r.get("acc_claimed_mask"));
            s.bpExp = asInt(r.get("bp_exp"));
            s.bpUnlocked = asBool(r.get("bp_unlocked"));
            s.bpClaimedMask = asLong(r.get("bp_claimed_mask"));
            s.bpTaskProgress = parseIntIntMapJson(asStr(r.get("bp_task_progress_json"), "{}"));
            s.bpTaskClaimedMask = asInt(r.get("bp_task_claimed_mask"));
            s.bpGachaLeft = asInt(r.get("bp_gacha_left"));
            try {
                JSONArray pm = JSON.parseArray(asStr(r.get("pve_mails_json"), "[]"));
                s.pveMails = (pm != null && !pm.isEmpty()) ? pm : buildDefaultWorldDuelPveMails();
            } catch (Exception ignored) {
                s.pveMails = buildDefaultWorldDuelPveMails();
            }
            return s;
        }
        WorldDuelState s = new WorldDuelState();
        s.userId = userId;
        s.actId = aid;
        s.soldiers = defaultMirrorArmy();
        s.buffGrids = buildDefaultWorldDuelBuffGrids();
        s.bpTaskProgress.put(Integer.valueOf(1), Integer.valueOf(1));
        s.bpTaskProgress.put(Integer.valueOf(2), Integer.valueOf(1));
        s.pveMails = buildDefaultWorldDuelPveMails();
        saveWorldDuel(s);
        return s;
    }

    private void saveWorldDuel(WorldDuelState s) {
        execUpdate(
                "INSERT INTO doomsday_game1.user_world_duel ("
                        + "user_id, act_id, status, qualify, need_guide, my_score, today_max_score, wave, "
                        + "pve_fight_count, fighter_id, soldiers_json, buff_grids_json, buff_draw_count, "
                        + "buff_free_draw_count, coins, daily_claimed_mask, win_reward_status, lose_reward_status, "
                        + "charge_item_count, acc_claimed_mask, bp_exp, bp_unlocked, bp_claimed_mask, "
                        + "bp_task_progress_json, bp_task_claimed_mask, bp_gacha_left, pve_mails_json"
                        + ") VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?) "
                        + "ON DUPLICATE KEY UPDATE "
                        + "status=VALUES(status), qualify=VALUES(qualify), need_guide=VALUES(need_guide), "
                        + "my_score=VALUES(my_score), today_max_score=VALUES(today_max_score), wave=VALUES(wave), "
                        + "pve_fight_count=VALUES(pve_fight_count), fighter_id=VALUES(fighter_id), "
                        + "soldiers_json=VALUES(soldiers_json), buff_grids_json=VALUES(buff_grids_json), "
                        + "buff_draw_count=VALUES(buff_draw_count), buff_free_draw_count=VALUES(buff_free_draw_count), "
                        + "coins=VALUES(coins), daily_claimed_mask=VALUES(daily_claimed_mask), "
                        + "win_reward_status=VALUES(win_reward_status), lose_reward_status=VALUES(lose_reward_status), "
                        + "charge_item_count=VALUES(charge_item_count), acc_claimed_mask=VALUES(acc_claimed_mask), "
                        + "bp_exp=VALUES(bp_exp), bp_unlocked=VALUES(bp_unlocked), bp_claimed_mask=VALUES(bp_claimed_mask), "
                        + "bp_task_progress_json=VALUES(bp_task_progress_json), "
                        + "bp_task_claimed_mask=VALUES(bp_task_claimed_mask), bp_gacha_left=VALUES(bp_gacha_left), "
                        + "pve_mails_json=VALUES(pve_mails_json)",
                s.userId, s.actId, s.status, s.qualify ? 1 : 0, s.needGuide ? 1 : 0,
                s.myScore, s.todayMaxScore, s.wave, s.pveFightCount, s.fighterId,
                toKeyMapJson(s.soldiers), s.buffGrids.toJSONString(), s.buffDrawCount,
                s.buffFreeDrawCount, s.coins, s.dailyClaimedMask, s.winRewardStatus, s.loseRewardStatus,
                s.chargeItemCount, s.accClaimedMask, s.bpExp, s.bpUnlocked ? 1 : 0, s.bpClaimedMask,
                toKeyMapJson(s.bpTaskProgress), s.bpTaskClaimedMask, s.bpGachaLeft, s.pveMails.toJSONString());
    }

    private void bumpWorldDuelBpTask(WorldDuelState s, int taskId, int delta) {
        if (taskId < 1 || taskId > DW_BP_TASK_TARGETS.length || delta <= 0) return;
        int cur = s.bpTaskProgress.containsKey(taskId) ? s.bpTaskProgress.get(taskId).intValue() : 0;
        s.bpTaskProgress.put(Integer.valueOf(taskId), Integer.valueOf(Math.min(DW_BP_TASK_TARGETS[taskId - 1], cur + delta)));
    }

    public boolean hasWorldDuelRewardRedDot(WorldDuelState s) {
        for (int i = 0; i < DW_DAILY_SCORES.length; i++) {
            if (s.todayMaxScore >= DW_DAILY_SCORES[i] && ((s.dailyClaimedMask & (1 << i)) == 0)) return true;
        }
        return s.winRewardStatus == 1 || s.loseRewardStatus == 1;
    }

    public boolean hasWorldDuelBpRedDot(WorldDuelState s) {
        int reached = Math.min(DW_BP_LEVEL_COUNT, s.bpExp / DW_BP_EXP_STEP);
        for (int lv = 1; lv <= reached; lv++) {
            if ((s.bpClaimedMask & (1L << (lv - 1))) == 0L) return true;
        }
        for (int i = 0; i < DW_BP_TASK_TARGETS.length; i++) {
            int tid = i + 1;
            int cur = s.bpTaskProgress.containsKey(tid) ? s.bpTaskProgress.get(tid).intValue() : 0;
            if (cur >= DW_BP_TASK_TARGETS[i] && ((s.bpTaskClaimedMask & (1 << i)) == 0)) return true;
        }
        return s.bpGachaLeft > 0;
    }

    public boolean hasWorldDuelBuffRedDot(WorldDuelState s) {
        return s.buffFreeDrawCount > 0 || s.buffDrawCount == 0;
    }

    public ViewWave53AUser buildSimWorldDuelUser(int idx, int srvId, int rankIndex, long score) {
        int i = Math.abs(idx) % DW_SIM_NAMES.length;
        int actualSrv = srvId > 0 ? srvId : DW_SIM_SERVER_IDS[i];
        return buildWave53AUser(
                DW_SIM_UIDS[i], DW_SIM_NAMES[i], actualSrv,
                9710000L + i, DW_SIM_ALLI_SHORTS[i], DW_SIM_ALLI_NAMES[i],
                DW_SIM_FLAGS[i], 7600000 - i * 420000, rankIndex, score, score);
    }

    public ViewDuelWarServerInfo buildDuelWarServerInfo(int srvId, int flag, long score) {
        ViewDuelWarServerInfo si = new ViewDuelWarServerInfo();
        si.serverId = Integer.valueOf(srvId);
        si.serverFlag = Integer.valueOf(flag);
        si.serverScore = Long.valueOf(score);
        return si;
    }

    public ViewDuelWarPreviewInfo buildDuelWarPreviewInfo() {
        ViewDuelWarPreviewInfo p = new ViewDuelWarPreviewInfo();
        p.countDownTimestamp = Long.valueOf((nowSec() + 7200L) * 1000L);
        int mySrv = serverId();
        for (int g = 1; g <= 4; g++) {
            ViewDuelWarPreviewGroupInfo pg = new ViewDuelWarPreviewGroupInfo();
            pg.groupId = Integer.valueOf(g);
            for (int k = 0; k < 6; k++) {
                int sId = (g == 1 && k == 0) ? mySrv : (g * 10 + k + 1);
                pg.groupServers.add(Integer.valueOf(sId));
            }
            p.previewGroup.add(pg);
        }
        return p;
    }

    public ViewDuelWarGroupInfo buildDuelWarGroupInfo(UserInfo user, WorldDuelState s, AllianceIdentity myAlli) {
        ViewDuelWarGroupInfo gi = new ViewDuelWarGroupInfo();
        int mySrv = myAlli.serverId;
        int enemySrv = mySrv == 1 ? 2 : 1;
        gi.atkServer = buildDuelWarServerInfo(mySrv, 1, s.myScore + 46200L);
        gi.defServer = buildDuelWarServerInfo(enemySrv, 2, 41800L);

        ViewWave53AUser selfU = buildWave53AUser(
                user.getId(), user.getName(), mySrv, myAlli.allianceId,
                myAlli.shortName, myAlli.name, myAlli.flag, 6800000, 1, s.myScore, s.myScore);
        ViewWave53AUser rival0 = buildSimWorldDuelUser(0, enemySrv, 2, 2150L);

        ViewDuelWarUserInfo myDuel = new ViewDuelWarUserInfo();
        myDuel.attacker = selfU;
        myDuel.atkScore = Long.valueOf(s.myScore);
        myDuel.atkWinInfo = Arrays.asList(Integer.valueOf(1), Integer.valueOf(1));
        myDuel.defender = rival0;
        myDuel.defScore = Long.valueOf(2150L);
        myDuel.defWinInfo = Arrays.asList(Integer.valueOf(1), Integer.valueOf(0));
        gi.myDuel = myDuel;
        gi.userDuels.add(myDuel);

        for (int i = 1; i <= 5; i++) {
            ViewDuelWarUserInfo pair = new ViewDuelWarUserInfo();
            pair.attacker = buildSimWorldDuelUser(i, mySrv, i + 1, 2000L - i * 180L);
            pair.attacker.id = Long.valueOf(9702000L + i);
            pair.atkScore = Long.valueOf(2000L - i * 180L);
            pair.atkWinInfo = Arrays.asList(Integer.valueOf(i % 2), Integer.valueOf(1));
            pair.defender = buildSimWorldDuelUser((i + 2) % DW_SIM_NAMES.length, enemySrv, i + 2, 1880L - i * 160L);
            pair.defender.id = Long.valueOf(9703000L + i);
            pair.defScore = Long.valueOf(1880L - i * 160L);
            pair.defWinInfo = Arrays.asList(Integer.valueOf(1), Integer.valueOf((i + 1) % 2));
            gi.userDuels.add(pair);
        }
        return gi;
    }

    public ViewDuelWarFinalInfo buildDuelWarFinalInfo(UserInfo user, WorldDuelState s, AllianceIdentity myAlli) {
        ViewDuelWarGroupInfo gi = buildDuelWarGroupInfo(user, s, myAlli);
        ViewDuelWarFinalInfo fi = new ViewDuelWarFinalInfo();
        fi.atkServer = gi.atkServer;
        fi.defServer = gi.defServer;
        fi.myDuel = gi.myDuel;
        fi.rank = Integer.valueOf(1);
        fi.scoreBonus = Integer.valueOf(300);
        fi.userDuels = gi.userDuels;
        return fi;
    }

    public List<ViewDuelWarScheduleInfo> buildDuelWarSchedules(WorldDuelState s, AllianceIdentity myAlli) {
        List<ViewDuelWarScheduleInfo> list = new ArrayList<ViewDuelWarScheduleInfo>();
        int mySrv = myAlli.serverId;
        // 5 GroupDays (st=2..6); client auto-appends DWState.Break (7) as day 6
        for (int day = 0; day < 5; day++) {
            int dayStatus = 2 + day;
            ViewDuelWarScheduleInfo sch = new ViewDuelWarScheduleInfo();
            sch.status = Integer.valueOf(dayStatus);
            // CRITICAL: wd_seasoninfomodule.txt:540 checks win == -1 for status >= current status
            sch.win = Integer.valueOf(dayStatus < s.status ? 1 : -1);
            for (int group = 1; group <= 4; group++) {
                for (int pair = 0; pair < 3; pair++) {
                    ViewDuelWarScheduleServerInfo ss = new ViewDuelWarScheduleServerInfo();
                    ss.group = Integer.valueOf(group);
                    ss.rank = Integer.valueOf(pair + 1);
                    int s1 = (group == 1 && pair == 0) ? mySrv : (group * 10 + pair * 2 + 1);
                    int s2 = (group == 1 && pair == 0) ? (mySrv == 1 ? (2 + day) : (1 + day)) : (group * 10 + pair * 2 + 2);
                    if (s2 == s1) s2 = s1 + 10;
                    ss.atkServer = buildDuelWarServerInfo(s1, (s1 % 6) + 1, 45000L + day * 1200L - pair * 2500L);
                    ss.defServer = buildDuelWarServerInfo(s2, (s2 % 6) + 1, 41000L + day * 900L - pair * 2200L);
                    sch.serverDuels.add(ss);
                }
            }
            list.add(sch);
        }
        return list;
    }

    public ViewDuelWarEndView buildDuelWarEndView(UserInfo user, WorldDuelState s, AllianceIdentity myAlli) {
        ViewDuelWarEndView ev = new ViewDuelWarEndView();
        ev.topServer = buildDuelWarServerInfo(myAlli.serverId, 1, s.myScore + 48000L);
        ev.topUsers.add(buildWave53AUser(
                user.getId(), user.getName(), myAlli.serverId, myAlli.allianceId,
                myAlli.shortName, myAlli.name, myAlli.flag, 6800000, 1, s.myScore, s.myScore));
        ev.topUsers.add(buildSimWorldDuelUser(0, 2, 2, Math.max(1000L, s.myScore - 220L)));
        ev.topUsers.add(buildSimWorldDuelUser(1, 3, 3, Math.max(800L, s.myScore - 480L)));
        return ev;
    }

    public List<ViewDuelWarBuffGrid> toDuelWarBuffGridViews(WorldDuelState s) {
        List<ViewDuelWarBuffGrid> out = new ArrayList<ViewDuelWarBuffGrid>();
        for (int i = 0; i < s.buffGrids.size(); i++) {
            JSONObject obj = s.buffGrids.getJSONObject(i);
            ViewDuelWarBuffGrid g = new ViewDuelWarBuffGrid();
            boolean locked = obj.getBooleanValue("lock");
            g.lock = Boolean.valueOf(locked);
            g.lockType = Integer.valueOf(obj.getIntValue("l_t"));
            if (locked && g.lockType.intValue() == 2) {
                long ult = obj.getLongValue("u_l_t");
                if (ult <= 0L) ult = nowMs() + 3600000L;
                g.unlockTime = Long.valueOf(ult);
            }
            int bId = obj.getIntValue("b_id");
            if (!locked && bId > 0) {
                ViewDuelWarBuffItem item = new ViewDuelWarBuffItem();
                item.buffId = Integer.valueOf(bId);
                item.extraGid = Integer.valueOf(obj.getIntValue("e_g"));
                item.createTime = Long.valueOf(obj.getLongValue("c_t"));
                item.index = Integer.valueOf(obj.getIntValue("idx"));
                g.item = item;
            }
            out.add(g);
        }
        return out;
    }

    public List<ViewDuelWarBpTier> buildWorldDuelBpTiers(WorldDuelState s) {
        List<ViewDuelWarBpTier> tiers = new ArrayList<ViewDuelWarBpTier>();
        for (int lv = 1; lv <= DW_BP_LEVEL_COUNT; lv++) {
            ViewDuelWarBpTier t = new ViewDuelWarBpTier();
            int needExp = lv * DW_BP_EXP_STEP;
            t.exp = Integer.valueOf(needExp);
            t.gachaReward = Integer.valueOf(lv == DW_BP_LEVEL_COUNT ? 1 : 0);
            t.rewards.add(new Reward(ITEM_RESOURCE_BOX, Math.min(3, (lv - 1) / 3), 2 + lv));
            t.rewards.add(new Reward(ITEM_SPEEDUP_5M, Math.min(3, lv / 4), 3 + lv));
            t.advancedRewards.add(new Reward(ITEM_RECRUIT_HIGH, 0, 1 + (lv / 3)));
            t.advancedRewards.add(new Reward(ITEM_GOLD_MAGIC_BOX, Math.min(2, lv / 4), 1 + (lv / 4)));
            boolean claimed = (s.bpClaimedMask & (1L << (lv - 1))) != 0L;
            if (claimed) {
                t.status = Integer.valueOf(2);
            } else if (s.bpExp >= needExp) {
                t.status = Integer.valueOf(1);
            } else {
                t.status = Integer.valueOf(0);
            }
            tiers.add(t);
        }
        return tiers;
    }

    public List<ViewDuelWarBpTask> buildWorldDuelBpTasks(WorldDuelState s) {
        List<ViewDuelWarBpTask> list = new ArrayList<ViewDuelWarBpTask>();
        for (int i = 0; i < DW_BP_TASK_TARGETS.length; i++) {
            int tid = i + 1;
            ViewDuelWarBpTask task = new ViewDuelWarBpTask();
            task.taskId = Integer.valueOf(tid);
            task.taskType = Integer.valueOf(1081);
            task.targetCount = Integer.valueOf(DW_BP_TASK_TARGETS[i]);
            task.targetLvl = Integer.valueOf(1);
            task.desc = DW_BP_TASK_DESCS[i];
            int cur = s.bpTaskProgress.containsKey(tid) ? s.bpTaskProgress.get(tid).intValue() : 0;
            task.curCount = Integer.valueOf(cur);
            task.jumpId = Integer.valueOf(0);
            task.rewardScore = Integer.valueOf(DW_BP_TASK_SCORES[i]);
            task.rewards.add(new Reward(ITEM_RESOURCE_BOX, 0, 2));
            boolean claimed = (s.bpTaskClaimedMask & (1 << i)) != 0;
            if (claimed) {
                task.status = Integer.valueOf(2);
            } else if (cur >= DW_BP_TASK_TARGETS[i]) {
                task.status = Integer.valueOf(1);
            } else {
                task.status = Integer.valueOf(0);
            }
            list.add(task);
        }
        return list;
    }

    public List<Reward> buildWorldDuelBpSpecialShow() {
        return Arrays.asList(
                new Reward(ITEM_COLLECTION_HIGH, 0, 2),
                new Reward(ITEM_BLUEPRINT_S, 0, 1),
                new Reward(ITEM_TITAN_ALLOY, 0, 10));
    }

    public List<Reward> buildWorldDuelBpGachaPool() {
        return Arrays.asList(
                new Reward(ITEM_RECRUIT_HIGH, 0, 2),
                new Reward(ITEM_GOLD_MAGIC_BOX, 1, 2),
                new Reward(ITEM_TITAN_ALLOY, 0, 6),
                new Reward(ITEM_MAT_CHEST, 0, 3));
    }

    public List<ViewDuelWarDailyRewardStatus> buildWorldDuelDailyStatuses(WorldDuelState s) {
        List<ViewDuelWarDailyRewardStatus> list = new ArrayList<ViewDuelWarDailyRewardStatus>();
        for (int i = 0; i < DW_DAILY_SCORES.length; i++) {
            ViewDuelWarDailyRewardStatus st = new ViewDuelWarDailyRewardStatus();
            st.score = Integer.valueOf(DW_DAILY_SCORES[i]);
            boolean claimed = (s.dailyClaimedMask & (1 << i)) != 0;
            if (claimed) {
                st.status = Integer.valueOf(2);
            } else if (s.todayMaxScore >= DW_DAILY_SCORES[i]) {
                st.status = Integer.valueOf(1);
            } else {
                st.status = Integer.valueOf(0);
            }
            list.add(st);
        }
        return list;
    }

    public ViewDuelWarServerReward buildWorldDuelServerReward(WorldDuelState s) {
        ViewDuelWarServerReward sr = new ViewDuelWarServerReward();
        sr.winRewardStatus = Integer.valueOf(s.winRewardStatus);
        sr.loseRewardStatus = Integer.valueOf(s.loseRewardStatus);
        sr.winServerRewards = Arrays.asList(
                new Reward(ITEM_RECRUIT_HIGH, 0, 3),
                new Reward(ITEM_TITAN_ALLOY, 0, 10),
                new Reward(ITEM_GOLD_MAGIC_BOX, 2, 2));
        sr.loseServerRewards = Arrays.asList(
                new Reward(ITEM_RECRUIT_NORMAL, 0, 3),
                new Reward(ITEM_RESOURCE_BOX, 1, 3),
                new Reward(ITEM_SPEEDUP_5M, 1, 5));
        return sr;
    }

    public List<ViewDuelWarAccumulateReward> buildWorldDuelAccumulateRewards(WorldDuelState s) {
        List<ViewDuelWarAccumulateReward> list = new ArrayList<ViewDuelWarAccumulateReward>();
        for (int i = 0; i < DW_ACC_SCORES.length; i++) {
            ViewDuelWarAccumulateReward ar = new ViewDuelWarAccumulateReward();
            ar.id = Integer.valueOf(i + 1);
            ar.requireScore = Integer.valueOf(DW_ACC_SCORES[i]);
            boolean claimed = (s.accClaimedMask & (1 << i)) != 0;
            if (claimed) {
                ar.rewardStatus = Integer.valueOf(2);
            } else if (s.chargeItemCount >= DW_ACC_SCORES[i]) {
                ar.rewardStatus = Integer.valueOf(1);
            } else {
                ar.rewardStatus = Integer.valueOf(0);
            }
            ar.rewards.add(new Reward(ITEM_GOLD_MAGIC_BOX, Math.min(2, i / 2), 1 + i));
            ar.rewards.add(new Reward(ITEM_RECRUIT_HIGH, 0, 1 + i));
            ar.rewards.add(new Reward(ITEM_TITAN_ALLOY, 0, 2 + i * 2));
            list.add(ar);
        }
        return list;
    }

    private List<Reward> buildDailyTierRewards(int tierIdx) {
        int mult = tierIdx + 1;
        return Arrays.asList(
                new Reward(ITEM_RESOURCE_BOX, Math.min(3, tierIdx / 2), mult * 2),
                new Reward(ITEM_SPEEDUP_5M, Math.min(3, tierIdx / 2), mult * 3),
                new Reward(ITEM_HERO_EXP, Math.min(2, tierIdx / 2), mult));
    }

    // --- WorldDuel Business Operations (all 15 RPCs) ---

    public WorldDuelResult queryWorldDuelPanel(UserInfo user, long actId) {
        WorldDuelResult res = new WorldDuelResult();
        if (user == null) {
            res.message = "用户未登录";
            return res;
        }
        synchronized (lockFor(user.getId())) {
            WorldDuelState s = loadOrInitWorldDuel(user.getId(), actId);
            res.ok = true;
            res.message = "ok";
            res.actId = s.actId;
            res.state = s;
            res.myAlliance = resolveUserAlliance(user);
            return res;
        }
    }

    public void populateWorldDuelRankResponse(UserInfo user, WorldDuelState s, AllianceIdentity myAlli,
                                              int rankType, RPCBatch6Wave53A.DWRankResponse resp) {
        // Personal rank (r_t == 1 or always populate both for safety)
        List<ViewWave53AUser> pList = new ArrayList<ViewWave53AUser>();
        ViewWave53AUser selfU = buildWave53AUser(
                user.getId(), user.getName(), myAlli.serverId, myAlli.allianceId,
                myAlli.shortName, myAlli.name, myAlli.flag, 6800000, 1, s.myScore, s.myScore);
        pList.add(selfU);
        long[] scores = new long[] { 3450L, 2980L, 2650L, 2120L, 1850L, 1520L, 1180L };
        for (int i = 0; i < scores.length; i++) {
            pList.add(buildSimWorldDuelUser(i, DW_SIM_SERVER_IDS[i], i + 2, scores[i]));
        }
        Collections.sort(pList, new Comparator<ViewWave53AUser>() {
            @Override
            public int compare(ViewWave53AUser a, ViewWave53AUser b) {
                return Long.compare(b.commnRankScore.longValue(), a.commnRankScore.longValue());
            }
        });
        for (int i = 0; i < pList.size(); i++) {
            pList.get(i).commonRankIndex = Integer.valueOf(i + 1);
        }
        resp.myRank = selfU;
        resp.rankList = pList;

        // World/Server rank (r_t == 2)
        List<ViewDuelWarServerRankEntry> sList = new ArrayList<ViewDuelWarServerRankEntry>();
        ViewDuelWarServerRankEntry selfSrv = new ViewDuelWarServerRankEntry();
        selfSrv.serverId = Integer.valueOf(myAlli.serverId);
        selfSrv.serverFlag = Integer.valueOf(1);
        selfSrv.score = Long.valueOf(s.myScore + 46200L);
        sList.add(selfSrv);
        long[] srvScores = new long[] { 54000L, 47800L, 43200L, 39500L, 36200L, 32900L, 28400L };
        for (int i = 0; i < srvScores.length; i++) {
            int sid = DW_SIM_SERVER_IDS[i];
            if (sid == myAlli.serverId) sid = 20 + i;
            ViewDuelWarServerRankEntry e = new ViewDuelWarServerRankEntry();
            e.serverId = Integer.valueOf(sid);
            e.serverFlag = Integer.valueOf((i % 6) + 2);
            e.score = Long.valueOf(srvScores[i]);
            sList.add(e);
        }
        Collections.sort(sList, new Comparator<ViewDuelWarServerRankEntry>() {
            @Override
            public int compare(ViewDuelWarServerRankEntry a, ViewDuelWarServerRankEntry b) {
                return Long.compare(b.score.longValue(), a.score.longValue());
            }
        });
        for (int i = 0; i < sList.size(); i++) {
            sList.get(i).rank = Integer.valueOf(i + 1);
        }
        resp.myServerRank = selfSrv;
        resp.serverRankList = sList;
    }

    public WorldDuelResult handleWorldDuelBp(UserInfo user, long actId, int opType, int target) {
        WorldDuelResult res = new WorldDuelResult();
        if (user == null) {
            res.message = "用户未登录";
            return res;
        }
        synchronized (lockFor(user.getId())) {
            WorldDuelState s = loadOrInitWorldDuel(user.getId(), actId);
            List<Reward> granted = new ArrayList<Reward>();
            if (opType == 1) {
                // Claim all claimable BP level rewards
                List<ViewDuelWarBpTier> tiers = buildWorldDuelBpTiers(s);
                for (int lv = 1; lv <= tiers.size(); lv++) {
                    ViewDuelWarBpTier t = tiers.get(lv - 1);
                    if (t.status.intValue() == 1) {
                        s.bpClaimedMask |= (1L << (lv - 1));
                        granted.addAll(t.rewards);
                        if (s.bpUnlocked) granted.addAll(t.advancedRewards);
                    }
                }
                if (!granted.isEmpty()) {
                    safeGiveRewards(user, granted);
                    saveWorldDuel(s);
                }
            } else if (opType == 2) {
                if (s.bpGachaLeft <= 0) {
                    res.message = "没有可抽取的战令宝箱次数";
                    res.state = s;
                    res.actId = s.actId;
                    return res;
                }
                s.bpGachaLeft--;
                List<Reward> pool = buildWorldDuelBpGachaPool();
                Reward pick = pool.get(RNG.nextInt(pool.size()));
                granted.add(new Reward(pick.getId(), pick.getLevel(), pick.getCount()));
                safeGiveRewards(user, granted);
                saveWorldDuel(s);
            } else if (opType == 3) {
                int idx = target - 1;
                if (idx >= 0 && idx < DW_BP_TASK_TARGETS.length) {
                    int cur = s.bpTaskProgress.containsKey(target) ? s.bpTaskProgress.get(target).intValue() : 0;
                    boolean claimed = (s.bpTaskClaimedMask & (1 << idx)) != 0;
                    if (!claimed && cur >= DW_BP_TASK_TARGETS[idx]) {
                        s.bpTaskClaimedMask |= (1 << idx);
                        s.bpExp += DW_BP_TASK_SCORES[idx];
                        if (s.bpExp >= DW_BP_LEVEL_COUNT * DW_BP_EXP_STEP) {
                            s.bpGachaLeft++;
                        }
                        granted.add(new Reward(ITEM_RESOURCE_BOX, 0, 2));
                        safeGiveRewards(user, granted);
                        saveWorldDuel(s);
                    }
                }
            }
            res.ok = true;
            res.message = "ok";
            res.actId = s.actId;
            res.state = s;
            res.grantedRewards = granted;
            res.myAlliance = resolveUserAlliance(user);
            return res;
        }
    }

    public WorldDuelResult operateWorldDuelBuff(UserInfo user, long actId, int opType, List<Integer> preserveIndices) {
        WorldDuelResult res = new WorldDuelResult();
        if (user == null) {
            res.message = "用户未登录";
            return res;
        }
        synchronized (lockFor(user.getId())) {
            WorldDuelState s = loadOrInitWorldDuel(user.getId(), actId);
            if (opType == 2) {
                // GetBuff: unlock any lockType=3 slot first, then find an empty unlocked slot
                int emptySlot = -1;
                for (int i = 0; i < s.buffGrids.size(); i++) {
                    JSONObject g = s.buffGrids.getJSONObject(i);
                    if (g.getBooleanValue("lock") && g.getIntValue("l_t") == 3) {
                        g.put("lock", false);
                        g.put("l_t", 0);
                    }
                    if (!g.getBooleanValue("lock") && g.getIntValue("b_id") <= 0 && emptySlot < 0) {
                        emptySlot = i;
                    }
                }
                if (emptySlot < 0) {
                    res.message = "强化格已满，请先合成或删除强化";
                    res.state = s;
                    res.actId = s.actId;
                    return res;
                }
                if (s.buffFreeDrawCount > 0) {
                    s.buffFreeDrawCount--;
                } else {
                    int cost = s.buffDrawCount == 0 ? 0 : Math.min(80, 20 + s.buffDrawCount * 10);
                    if (cost > 0) {
                        if (s.coins >= cost) {
                            s.coins -= cost;
                        } else {
                            String err = payMojo(user, cost, "世界对决抽取强化");
                            if (err != null) {
                                res.message = err;
                                res.state = s;
                                res.actId = s.actId;
                                return res;
                            }
                        }
                    }
                }
                s.buffDrawCount++;
                int gidIdx = RNG.nextInt(DW_BUFF_GIDS.length);
                int roll = RNG.nextInt(100);
                int lv = roll < 65 ? 1 : (roll < 90 ? 2 : 3);
                int buffId = gidIdx * 4 + lv;
                JSONObject slot = s.buffGrids.getJSONObject(emptySlot);
                slot.put("b_id", buffId);
                slot.put("e_g", 0);
                slot.put("c_t", nowMs());
                res.newBuffId = Integer.valueOf(buffId);
                bumpWorldDuelBpTask(s, 2, 1);
                saveWorldDuel(s);
            } else if (opType == 3) {
                // Blend: repeatedly combine any 2 identical buffs of level 1..3 into level+1 (lv4 rolls extraGid)
                boolean mergedAny = true;
                while (mergedAny) {
                    mergedAny = false;
                    for (int lv = 1; lv <= 3 && !mergedAny; lv++) {
                        for (int gIdx = 0; gIdx < DW_BUFF_GIDS.length && !mergedAny; gIdx++) {
                            int targetBuffId = gIdx * 4 + lv;
                            int firstSlot = -1;
                            int secondSlot = -1;
                            for (int i = 0; i < s.buffGrids.size(); i++) {
                                JSONObject g = s.buffGrids.getJSONObject(i);
                                if (!g.getBooleanValue("lock") && g.getIntValue("b_id") == targetBuffId) {
                                    if (firstSlot < 0) firstSlot = i;
                                    else {
                                        secondSlot = i;
                                        break;
                                    }
                                }
                            }
                            if (firstSlot >= 0 && secondSlot >= 0) {
                                JSONObject g1 = s.buffGrids.getJSONObject(firstSlot);
                                JSONObject g2 = s.buffGrids.getJSONObject(secondSlot);
                                int nextBuffId = gIdx * 4 + (lv + 1);
                                int extraGid = (lv + 1 >= 4) ? DW_EXTRA_GIDS[RNG.nextInt(DW_EXTRA_GIDS.length)] : 0;

                                ViewDuelWarBuffUpgrade up = new ViewDuelWarBuffUpgrade();
                                ViewDuelWarBuffItem c1 = new ViewDuelWarBuffItem();
                                c1.buffId = Integer.valueOf(targetBuffId);
                                c1.index = Integer.valueOf(g1.getIntValue("idx"));
                                c1.createTime = Long.valueOf(g1.getLongValue("c_t"));
                                ViewDuelWarBuffItem c2 = new ViewDuelWarBuffItem();
                                c2.buffId = Integer.valueOf(targetBuffId);
                                c2.index = Integer.valueOf(g2.getIntValue("idx"));
                                c2.createTime = Long.valueOf(g2.getLongValue("c_t"));
                                up.costItems.add(c1);
                                up.costItems.add(c2);

                                long ts = nowMs();
                                g1.put("b_id", nextBuffId);
                                g1.put("e_g", extraGid);
                                g1.put("c_t", ts);
                                g2.put("b_id", 0);
                                g2.put("e_g", 0);
                                g2.put("c_t", 0L);

                                ViewDuelWarBuffItem ob = new ViewDuelWarBuffItem();
                                ob.buffId = Integer.valueOf(nextBuffId);
                                ob.extraGid = Integer.valueOf(extraGid);
                                ob.index = Integer.valueOf(g1.getIntValue("idx"));
                                ob.createTime = Long.valueOf(ts);
                                up.obtainItem.add(ob);
                                res.buffUpgrades.add(up);
                                mergedAny = true;
                            }
                        }
                    }
                }
                if (!res.buffUpgrades.isEmpty()) {
                    bumpWorldDuelBpTask(s, 3, res.buffUpgrades.size());
                    saveWorldDuel(s);
                }
            } else if (opType == 4) {
                // Save: keep buffs whose index is in preserveIndices
                if (preserveIndices != null && !preserveIndices.isEmpty()) {
                    for (int i = 0; i < s.buffGrids.size(); i++) {
                        JSONObject g = s.buffGrids.getJSONObject(i);
                        int idx = g.getIntValue("idx");
                        if (!g.getBooleanValue("lock") && g.getIntValue("b_id") > 0 && !preserveIndices.contains(Integer.valueOf(idx))) {
                            g.put("b_id", 0);
                            g.put("e_g", 0);
                            g.put("c_t", 0L);
                        }
                    }
                    saveWorldDuel(s);
                }
            } else if (opType == 5) {
                // Delete: remove buffs whose index is in preserveIndices
                if (preserveIndices != null && !preserveIndices.isEmpty()) {
                    for (int i = 0; i < s.buffGrids.size(); i++) {
                        JSONObject g = s.buffGrids.getJSONObject(i);
                        int idx = g.getIntValue("idx");
                        if (!g.getBooleanValue("lock") && preserveIndices.contains(Integer.valueOf(idx))) {
                            g.put("b_id", 0);
                            g.put("e_g", 0);
                            g.put("c_t", 0L);
                        }
                    }
                    saveWorldDuel(s);
                }
            } else if (opType == 6) {
                // Unlock: convert all lockType==3 slots into open empty slots
                boolean changed = false;
                for (int i = 0; i < s.buffGrids.size(); i++) {
                    JSONObject g = s.buffGrids.getJSONObject(i);
                    if (g.getBooleanValue("lock") && g.getIntValue("l_t") == 3) {
                        g.put("lock", false);
                        g.put("l_t", 0);
                        changed = true;
                    }
                }
                if (changed) saveWorldDuel(s);
            }
            res.ok = true;
            res.message = "ok";
            res.actId = s.actId;
            res.state = s;
            res.myAlliance = resolveUserAlliance(user);
            return res;
        }
    }

    public WorldDuelResult setWorldDuelTroops(UserInfo user, long actId, List<Integer> soldiers, long fighterId) {
        WorldDuelResult res = new WorldDuelResult();
        if (user == null) {
            res.message = "用户未登录";
            return res;
        }
        synchronized (lockFor(user.getId())) {
            WorldDuelState s = loadOrInitWorldDuel(user.getId(), actId);
            Map<Integer, Integer> parsed = flatListToSoldierMap(soldiers);
            if (!parsed.isEmpty()) {
                s.soldiers = parsed;
            }
            if (fighterId >= 0L) {
                s.fighterId = fighterId;
            }
            bumpWorldDuelBpTask(s, 4, 1);
            saveWorldDuel(s);
            res.ok = true;
            res.message = "ok";
            res.actId = s.actId;
            res.state = s;
            res.myAlliance = resolveUserAlliance(user);
            return res;
        }
    }

    public WorldDuelResult executeWorldDuelPve(UserInfo user, long actId, int clientStatus, int opType) {
        WorldDuelResult res = new WorldDuelResult();
        if (user == null) {
            res.message = "用户未登录";
            return res;
        }
        synchronized (lockFor(user.getId())) {
            WorldDuelState s = loadOrInitWorldDuel(user.getId(), actId);
            AllianceIdentity myAlli = resolveUserAlliance(user);
            if (opType == 2) {
                int cost = s.pveFightCount == 0 ? 0 : Math.min(200, s.pveFightCount * 50);
                if (cost > 0) {
                    String err = payMojo(user, cost, "世界对决模拟战斗");
                    if (err != null) {
                        res.message = err;
                        res.state = s;
                        res.actId = s.actId;
                        return res;
                    }
                }
                s.pveFightCount++;
                int newWave = Math.min(5, Math.max(3, s.wave + 1));
                s.wave = newWave;
                int baseScore = 800 + newWave * 280;
                int waveRatio = newWave * 100; // permille
                int waveScore = (baseScore * waveRatio) / 1000;
                int addRatio = 150; // 15%
                int addScore = (baseScore * addRatio) / 1000;
                int total = baseScore + waveScore + addScore;
                if (total > s.todayMaxScore) {
                    s.todayMaxScore = total;
                }
                s.myScore += total;

                int freeGridUnlocked = 0;
                for (int i = 0; i < s.buffGrids.size(); i++) {
                    JSONObject g = s.buffGrids.getJSONObject(i);
                    if (g.getBooleanValue("lock") && g.getIntValue("l_t") == 4) {
                        g.put("l_t", 3); // ready to unlock!
                        freeGridUnlocked = 1;
                        break;
                    }
                }
                int freeBuff = 1;
                s.buffFreeDrawCount += freeBuff;

                long pbid = 97116000L + (nowSec() % 100000L);
                JSONObject mailRec = new JSONObject();
                mailRec.put("pbid", pbid);
                mailRec.put("enemyIdx", newWave % DW_SIM_NAMES.length);
                mailRec.put("win", true);
                mailRec.put("score", total);
                mailRec.put("wave", newWave);
                mailRec.put("time", nowSec());
                s.pveMails.add(0, mailRec);
                while (s.pveMails.size() > DW_MAX_PVE_MAILS) {
                    s.pveMails.remove(s.pveMails.size() - 1);
                }

                bumpWorldDuelBpTask(s, 1, 1);
                saveWorldDuel(s);

                res.lastPlayBackId = pbid;
                res.lastBaseScore = baseScore;
                res.lastWaveScore = waveScore;
                res.lastWaveRatio = waveRatio;
                res.lastAddScore = addScore;
                res.lastAddScoreRatio = addRatio;
                res.lastTotalBattleScore = total;
                res.lastFreeBuffCount = freeBuff;
                res.lastFreeGridCount = freeGridUnlocked;
            }
            res.ok = true;
            res.message = "ok";
            res.actId = s.actId;
            res.state = s;
            res.myAlliance = myAlli;
            return res;
        }
    }

    public WorldDuelResult queryWorldDuelTroopDetail(UserInfo user, long actId, int status, long targetUid) {
        WorldDuelResult res = new WorldDuelResult();
        if (user == null) {
            res.message = "用户未登录";
            return res;
        }
        synchronized (lockFor(user.getId())) {
            WorldDuelState s = loadOrInitWorldDuel(user.getId(), actId);
            res.ok = true;
            res.message = "ok";
            res.actId = s.actId;
            res.state = s;
            res.myAlliance = resolveUserAlliance(user);
            res.detailTargetUid = targetUid > 0L ? targetUid : user.getId();
            return res;
        }
    }

    public WorldDuelResult queryWorldDuelYesterdayReport(UserInfo user, long actId, int srvId, int status) {
        WorldDuelResult res = new WorldDuelResult();
        if (user == null) {
            res.message = "用户未登录";
            return res;
        }
        synchronized (lockFor(user.getId())) {
            WorldDuelState s = loadOrInitWorldDuel(user.getId(), actId);
            AllianceIdentity myAlli = resolveUserAlliance(user);
            int leftSrv = srvId > 0 ? srvId : myAlli.serverId;
            int rightSrv = leftSrv == myAlli.serverId ? (myAlli.serverId == 1 ? 2 : 1) : (leftSrv + 1);
            ViewDuelWarBattleInfo bi = new ViewDuelWarBattleInfo();
            bi.atkServer = buildDuelWarServerInfo(leftSrv, 1, 44200L);
            bi.defServer = buildDuelWarServerInfo(rightSrv, 2, 39600L);
            bi.winServer = Integer.valueOf(leftSrv);

            ViewWave53AUser selfU = buildWave53AUser(
                    user.getId(), user.getName(), leftSrv, myAlli.allianceId,
                    myAlli.shortName, myAlli.name, myAlli.flag, 6800000, 1, s.myScore, s.myScore);
            ViewDuelWarBattleUserInfo first = new ViewDuelWarBattleUserInfo();
            first.attacker = selfU;
            first.atkScore = Long.valueOf(s.myScore);
            first.atkWinInfo = Arrays.asList(Integer.valueOf(1));
            first.defender = buildSimWorldDuelUser(0, rightSrv, 2, 2080L);
            first.defScore = Long.valueOf(2080L);
            first.defWinInfo = Arrays.asList(Integer.valueOf(0));
            first.battleReportId = Long.valueOf(97119001L);
            first.winUserId = Long.valueOf(user.getId());
            bi.userBattleList.add(first);

            for (int i = 1; i <= 4; i++) {
                ViewDuelWarBattleUserInfo bu = new ViewDuelWarBattleUserInfo();
                bu.attacker = buildSimWorldDuelUser(i, leftSrv, i + 1, 1950L - i * 150L);
                bu.atkScore = Long.valueOf(1950L - i * 150L);
                bu.atkWinInfo = Arrays.asList(Integer.valueOf(1));
                bu.defender = buildSimWorldDuelUser((i + 3) % DW_SIM_NAMES.length, rightSrv, i + 2, 1750L - i * 140L);
                bu.defScore = Long.valueOf(1750L - i * 140L);
                bu.defWinInfo = Arrays.asList(Integer.valueOf(0));
                bu.battleReportId = Long.valueOf(97119001L + i);
                bu.winUserId = bu.attacker.id;
                bi.userBattleList.add(bu);
            }

            res.ok = true;
            res.message = "ok";
            res.actId = s.actId;
            res.state = s;
            res.myAlliance = myAlli;
            res.yesterdayBattleInfo = bi;
            return res;
        }
    }

    public WorldDuelResult queryWorldDuelBattleReport(UserInfo user, long actId, long reportId) {
        WorldDuelResult res = new WorldDuelResult();
        if (user == null) {
            res.message = "用户未登录";
            return res;
        }
        synchronized (lockFor(user.getId())) {
            WorldDuelState s = loadOrInitWorldDuel(user.getId(), actId);
            AllianceIdentity myAlli = resolveUserAlliance(user);
            ViewWave53AUser selfU = buildWave53AUser(
                    user.getId(), user.getName(), myAlli.serverId, myAlli.allianceId,
                    myAlli.shortName, myAlli.name, myAlli.flag, 6800000, 1, s.myScore, s.myScore);
            ViewWave53AUser enemy = buildSimWorldDuelUser((int) Math.abs(reportId % DW_SIM_NAMES.length), 2, 2, 2050L);
            res.ok = true;
            res.message = "ok";
            res.actId = s.actId;
            res.state = s;
            res.myAlliance = myAlli;
            res.battleReport = buildSimulatedBattleData(reportId > 0L ? reportId : 97119001L, selfU, enemy, s.soldiers, true);
            res.pvpMail = buildDuelWarMailPvp(reportId > 0L ? reportId : 97119001L, selfU, enemy, s.soldiers, true, s.todayMaxScore);
            return res;
        }
    }

    public WorldDuelResult handleWorldDuelStatusReward(UserInfo user, long actId, int opType, int param) {
        WorldDuelResult res = new WorldDuelResult();
        if (user == null) {
            res.message = "用户未登录";
            return res;
        }
        synchronized (lockFor(user.getId())) {
            WorldDuelState s = loadOrInitWorldDuel(user.getId(), actId);
            List<Reward> granted = new ArrayList<Reward>();
            if (opType == 1) {
                for (int i = 0; i < DW_DAILY_SCORES.length; i++) {
                    if (DW_DAILY_SCORES[i] == param || (param <= 0 && s.todayMaxScore >= DW_DAILY_SCORES[i] && (s.dailyClaimedMask & (1 << i)) == 0)) {
                        if (s.todayMaxScore >= DW_DAILY_SCORES[i] && (s.dailyClaimedMask & (1 << i)) == 0) {
                            s.dailyClaimedMask |= (1 << i);
                            granted.addAll(buildDailyTierRewards(i));
                        }
                        if (param > 0) break;
                    }
                }
                if (!granted.isEmpty()) {
                    bumpWorldDuelBpTask(s, 5, 1);
                    safeGiveRewards(user, granted);
                    saveWorldDuel(s);
                }
            } else if (opType == 2) {
                ViewDuelWarServerReward sr = buildWorldDuelServerReward(s);
                if (param == 1 && s.winRewardStatus == 1) {
                    s.winRewardStatus = 2;
                    granted.addAll(sr.winServerRewards);
                    safeGiveRewards(user, granted);
                    saveWorldDuel(s);
                } else if (param == 2 && s.loseRewardStatus == 1) {
                    s.loseRewardStatus = 2;
                    granted.addAll(sr.loseServerRewards);
                    safeGiveRewards(user, granted);
                    saveWorldDuel(s);
                }
            }
            res.ok = true;
            res.message = "ok";
            res.actId = s.actId;
            res.state = s;
            res.grantedRewards = granted;
            res.myAlliance = resolveUserAlliance(user);
            return res;
        }
    }

    public WorldDuelResult handleWorldDuelAccumulateReward(UserInfo user, long actId, int opType, int tierId) {
        WorldDuelResult res = new WorldDuelResult();
        if (user == null) {
            res.message = "用户未登录";
            return res;
        }
        synchronized (lockFor(user.getId())) {
            WorldDuelState s = loadOrInitWorldDuel(user.getId(), actId);
            List<Reward> granted = new ArrayList<Reward>();
            if (opType == 2) {
                int idx = tierId - 1;
                if (idx >= 0 && idx < DW_ACC_SCORES.length) {
                    boolean claimed = (s.accClaimedMask & (1 << idx)) != 0;
                    if (!claimed && s.chargeItemCount >= DW_ACC_SCORES[idx]) {
                        s.accClaimedMask |= (1 << idx);
                        List<ViewDuelWarAccumulateReward> all = buildWorldDuelAccumulateRewards(s);
                        granted.addAll(all.get(idx).rewards);
                        safeGiveRewards(user, granted);
                        saveWorldDuel(s);
                    }
                }
            }
            res.ok = true;
            res.message = "ok";
            res.actId = s.actId;
            res.state = s;
            res.grantedRewards = granted;
            res.myAlliance = resolveUserAlliance(user);
            return res;
        }
    }

    public WorldDuelResult finishWorldDuelGuide(UserInfo user, long actId) {
        WorldDuelResult res = new WorldDuelResult();
        if (user == null) {
            res.message = "用户未登录";
            return res;
        }
        synchronized (lockFor(user.getId())) {
            WorldDuelState s = loadOrInitWorldDuel(user.getId(), actId);
            s.needGuide = false;
            saveWorldDuel(s);
            res.ok = true;
            res.message = "ok";
            res.actId = s.actId;
            res.state = s;
            res.myAlliance = resolveUserAlliance(user);
            return res;
        }
    }

    public List<ViewWave53AMailPvp> toWorldDuelPveMails(UserInfo user, WorldDuelState s, AllianceIdentity myAlli) {
        List<ViewWave53AMailPvp> list = new ArrayList<ViewWave53AMailPvp>();
        ViewWave53AUser selfU = buildWave53AUser(
                user.getId(), user.getName(), myAlli.serverId, myAlli.allianceId,
                myAlli.shortName, myAlli.name, myAlli.flag, 6800000, 1, s.myScore, s.myScore);
        for (int i = 0; i < s.pveMails.size(); i++) {
            JSONObject obj = s.pveMails.getJSONObject(i);
            long pbid = obj.getLongValue("pbid");
            int enemyIdx = obj.getIntValue("enemyIdx");
            boolean win = obj.getBooleanValue("win");
            int sc = obj.getIntValue("score");
            long ts = obj.getLongValue("time");
            ViewWave53AUser enemy = buildSimWorldDuelUser(enemyIdx, 2, enemyIdx + 1, 1800L);
            ViewWave53AMailPvp m = buildDuelWarMailPvp(pbid, selfU, enemy, s.soldiers, win, sc);
            m.v4 = Integer.valueOf((int) (ts > 0L ? ts : nowSec()));
            list.add(m);
        }
        return list;
    }

    public Map<String, Object> packWorldDuel(WorldDuelResult r) {
        Map<String, Object> m = new LinkedHashMap<String, Object>();
        if (r == null) return m;
        m.put("ok", r.ok);
        m.put("message", r.message);
        m.put("actId", r.actId);
        m.put("grantedRewards", packRewards(r.grantedRewards));
        if (r.newBuffId != null) m.put("newBuffId", r.newBuffId);
        if (r.lastPlayBackId > 0L) {
            m.put("lastPlayBackId", r.lastPlayBackId);
            m.put("lastTotalBattleScore", r.lastTotalBattleScore);
        }
        if (r.state != null) {
            WorldDuelState s = r.state;
            m.put("status", s.status);
            m.put("qualify", s.qualify);
            m.put("needGuide", s.needGuide);
            m.put("myScore", s.myScore);
            m.put("todayMaxScore", s.todayMaxScore);
            m.put("wave", s.wave);
            m.put("pveFightCount", s.pveFightCount);
            m.put("fighterId", s.fighterId);
            m.put("soldiers", toStringKeyIntMap(s.soldiers));
            m.put("soldiersTotal", sumSoldierCount(s.soldiers));
            m.put("buffGridCount", s.buffGrids != null ? s.buffGrids.size() : 0);
            m.put("buffDrawCount", s.buffDrawCount);
            m.put("buffFreeDrawCount", s.buffFreeDrawCount);
            m.put("coins", s.coins);
            m.put("dailyClaimedMask", s.dailyClaimedMask);
            m.put("winRewardStatus", s.winRewardStatus);
            m.put("loseRewardStatus", s.loseRewardStatus);
            m.put("chargeItemCount", s.chargeItemCount);
            m.put("accClaimedMask", s.accClaimedMask);
            m.put("bpExp", s.bpExp);
            m.put("bpUnlocked", s.bpUnlocked);
            m.put("bpClaimedMask", s.bpClaimedMask);
            m.put("bpGachaLeft", s.bpGachaLeft);
            m.put("pveMailCount", s.pveMails != null ? s.pveMails.size() : 0);
            m.put("rewardRedDot", hasWorldDuelRewardRedDot(s));
            m.put("bpRedDot", hasWorldDuelBpRedDot(s));
            m.put("buffRedDot", hasWorldDuelBuffRedDot(s));
        }
        return m;
    }

    // =========================================================================
    // MODULE B: 3075 CampaignFight / CW (41 RPCs: 930440 - 930498)
    // =========================================================================

    public static class CampaignFightState {
        public long userId;
        public long actId;
        public long allianceId;
        public int seasonId = 1;
        public int roundId = 2;
        public int campId = 1; // 1=SkyLeague, 2=SunEmpire
        public int groupId = 1;
        public boolean joined = false;
        public boolean inBattlefield = false;
        public boolean firstTimeChoose = false;
        public int chooseTime1 = 0;
        public int chooseTime2 = 1;
        public boolean allocateTip = false;
        public int curNodeId = CF_SELF_BASE_NODE;
        public int fromNodeId = CF_SELF_BASE_NODE;
        public int troopState = 2; // 2=InNode
        public long troopMarchEndTime = 0L;
        public long troopId = 0L;
        public long fighterId = 0L;
        public List<Integer> troopItems = new ArrayList<Integer>();
        public Map<Integer, Integer> allSoldiers = new LinkedHashMap<Integer, Integer>();
        public Map<Integer, Integer> curSoldiers = new LinkedHashMap<Integer, Integer>();
        public Map<Integer, Integer> wounded = new LinkedHashMap<Integer, Integer>();
        public Map<Integer, Integer> treating = new LinkedHashMap<Integer, Integer>();
        public long treatEndTime = 0L;
        public JSONArray nodesState = new JSONArray();
        public JSONObject itemBag = new JSONObject(); // {"gid":{"c":cnt,"b":buyCnt,"u":useCnt}}
        public int coins = 500;
        public int inspireCount = 2;
        public String inspireRecord = "";
        public int itemScore = 420;
        public int killScore = 1180;
        public int inspireScore = 300;
        public int totalScore = 1900;
        public int battleScore = 1500;
        public int stageClaimedMask = 0;
        public int payScore = 300;
        public int payClaimedMask = 0;
        public int bpStagePay = 2;
        public int bpScore = 350;
        public long bpClaimedFreeMask = 0L;
        public long bpClaimedP1Mask = 0L;
        public long bpClaimedP2Mask = 0L;
        public int backHomeCount = 0;
    }

    public static class CampaignFightResult {
        public boolean ok;
        public String message;
        public long actId;
        public CampaignFightState state;
        public AllianceIdentity myAlliance;
        public List<Reward> grantedRewards = new ArrayList<Reward>();
        public List<ViewCampWarItemState> updatedItems = new ArrayList<ViewCampWarItemState>();
        public ViewCampWarNode spiedNode;
        public List<ViewCampWarTroop> defenceTroops = new ArrayList<ViewCampWarTroop>();
        public List<ViewCampWarWildTroop> wildTroops = new ArrayList<ViewCampWarWildTroop>();
        public int queryGroupId = 1;
        public int queryCampId = 1;
        public long queryWarId = 3075001L;
        public int queryLimit = 30;
        public String commandMessage = "";
        public int commandType = 0;
        public int endAllianceResult = 1;
        public int endPersonRank = 1;
        public int endPersonBeforeScore = 1400;
    }

    private JSONArray buildDefaultCampNodesState(long myAlliId, long enemyAlliId) {
        JSONArray arr = new JSONArray();
        for (int i = 0; i < CF_NODE_SPECS.length; i++) {
            int id = Integer.parseInt(CF_NODE_SPECS[i][0]);
            int lv = Integer.parseInt(CF_NODE_SPECS[i][2]);
            JSONObject n = new JSONObject();
            n.put("id", id);
            n.put("lv", lv);
            // 官方拓扑：20(A8) 为我方基地连接 1..3，21(B8) 为敌方基地连接 17..19，4..16 为中立据点
            if (id == CF_SELF_BASE_NODE || (id >= 1 && id <= 3)) {
                n.put("alli", myAlliId);
                n.put("def", id == CF_SELF_BASE_NODE ? 3 : 2);
            } else if (id == CF_ENEMY_BASE_NODE || (id >= 17 && id <= 19)) {
                n.put("alli", enemyAlliId);
                n.put("def", id == CF_ENEMY_BASE_NODE ? 3 : 2);
            } else {
                n.put("alli", -1L);
                n.put("def", 1);
            }
            n.put("s_t", 0L);
            n.put("buffs", new JSONArray());
            arr.add(n);
        }
        return arr;
    }

    private JSONObject buildDefaultCampItemBag() {
        JSONObject bag = new JSONObject();
        for (int gid : CF_ALL_ITEM_GIDS) {
            JSONObject entry = new JSONObject();
            entry.put("c", 3);
            entry.put("b", 0);
            entry.put("u", 0);
            bag.put(String.valueOf(gid), entry);
        }
        return bag;
    }

    private CampaignFightState loadOrInitCampaignFight(UserInfo user, long actId, AllianceIdentity myAlli) {
        return loadOrInitCampaignFight(user, actId, myAlli, false);
    }

    private CampaignFightState loadOrInitCampaignFight(UserInfo user, long actId, AllianceIdentity myAlli,
                                                       boolean lockForUpdate) {
        long userId = user.getId();
        long aid = actId > 0L ? actId : DEFAULT_CAMPAIGN_FIGHT_ACT_ID;
        long enemyAlliId = CF_SIM_ALLI_IDS[0];
        String sql = lockForUpdate
                ? "SELECT * FROM doomsday_game1.user_campaign_fight WHERE user_id=? AND act_id=? LIMIT 1 FOR UPDATE"
                : "SELECT * FROM doomsday_game1.user_campaign_fight WHERE user_id=? AND act_id=? LIMIT 1";
        List<Map<String, Object>> rows = queryRowsForUser(userId, sql, userId, aid);
        if (rows != null && !rows.isEmpty()) {
            Map<String, Object> r = rows.get(0);
            CampaignFightState s = new CampaignFightState();
            s.userId = userId;
            s.actId = aid;
            s.allianceId = asLong(r.get("alliance_id"));
            if (s.allianceId <= 0L) s.allianceId = myAlli.allianceId;
            s.seasonId = Math.max(1, asInt(r.get("season_id")));
            s.roundId = Math.max(1, asInt(r.get("round_id")));
            s.campId = asInt(r.get("camp_id")) == 2 ? 2 : 1;
            s.groupId = Math.max(1, Math.min(CF_MAX_GROUP_ID, asInt(r.get("group_id"))));
            s.joined = asBool(r.get("joined"));
            s.inBattlefield = asBool(r.get("in_battlefield"));
            s.firstTimeChoose = asBool(r.get("first_time_choose"));
            s.chooseTime1 = Math.max(0, Math.min(2, asInt(r.get("choose_time_1"))));
            s.chooseTime2 = Math.max(0, Math.min(2, asInt(r.get("choose_time_2"))));
            s.allocateTip = asBool(r.get("allocate_tip"));
            s.curNodeId = Math.max(1, Math.min(CF_NODE_COUNT, asInt(r.get("cur_node_id"))));
            s.fromNodeId = Math.max(1, Math.min(CF_NODE_COUNT, asInt(r.get("from_node_id"))));
            s.troopState = asInt(r.get("troop_state"));
            s.troopMarchEndTime = asLong(r.get("troop_march_end_time"));
            s.troopId = asLong(r.get("troop_id"));
            if (s.troopId <= 0L) s.troopId = 7500000L + (userId % 100000L);
            s.fighterId = asLong(r.get("fighter_id"));
            s.troopItems = parseIntListJson(asStr(r.get("troop_items_json"), "[]"));
            s.allSoldiers = parseIntIntMapJson(asStr(r.get("all_soldiers_json"), "{}"));
            if (s.allSoldiers.isEmpty()) s.allSoldiers = defaultMirrorArmy();
            s.curSoldiers = parseIntIntMapJson(asStr(r.get("cur_soldiers_json"), "{}"));
            if (s.curSoldiers.isEmpty()) s.curSoldiers = new LinkedHashMap<Integer, Integer>(s.allSoldiers);
            s.wounded = parseIntIntMapJson(asStr(r.get("wounded_json"), "{}"));
            s.treating = parseIntIntMapJson(asStr(r.get("treating_json"), "{}"));
            s.treatEndTime = asLong(r.get("treat_end_time"));
            try {
                JSONArray ns = JSON.parseArray(asStr(r.get("nodes_state_json"), "[]"));
                boolean validTopology = (ns != null && ns.size() == CF_NODE_COUNT
                        && ns.getJSONObject(CF_SELF_BASE_NODE - 1) != null
                        && ns.getJSONObject(CF_SELF_BASE_NODE - 1).getIntValue("lv") == 0
                        && ns.getJSONObject(0) != null
                        && ns.getJSONObject(0).getIntValue("lv") != 0);
                s.nodesState = validTopology ? ns : buildDefaultCampNodesState(myAlli.allianceId, enemyAlliId);
            } catch (Exception ignored) {
                s.nodesState = buildDefaultCampNodesState(myAlli.allianceId, enemyAlliId);
            }
            try {
                JSONObject ib = JSON.parseObject(asStr(r.get("item_bag_json"), "{}"));
                s.itemBag = (ib != null && !ib.isEmpty()) ? ib : buildDefaultCampItemBag();
            } catch (Exception ignored) {
                s.itemBag = buildDefaultCampItemBag();
            }
            s.coins = asInt(r.get("coins"));
            s.inspireCount = Math.max(0, Math.min(CF_MAX_INSPIRE, asInt(r.get("inspire_count"))));
            s.inspireRecord = asStr(r.get("inspire_record"), "");
            s.itemScore = asInt(r.get("item_score"));
            s.killScore = asInt(r.get("kill_score"));
            s.inspireScore = asInt(r.get("inspire_score"));
            s.totalScore = asInt(r.get("total_score"));
            s.battleScore = asInt(r.get("battle_score"));
            s.stageClaimedMask = asInt(r.get("stage_claimed_mask"));
            s.payScore = asInt(r.get("pay_score"));
            s.payClaimedMask = asInt(r.get("pay_claimed_mask"));
            s.bpStagePay = asInt(r.get("bp_stage_pay"));
            s.bpScore = asInt(r.get("bp_score"));
            s.bpClaimedFreeMask = asLong(r.get("bp_claimed_free_mask"));
            s.bpClaimedP1Mask = asLong(r.get("bp_claimed_p1_mask"));
            s.bpClaimedP2Mask = asLong(r.get("bp_claimed_p2_mask"));
            s.backHomeCount = asInt(r.get("back_home_count"));
            if (settleCampTimedEvents(s)) {
                saveCampaignFight(s);
            }
            return s;
        }
        CampaignFightState s = new CampaignFightState();
        s.userId = userId;
        s.actId = aid;
        s.allianceId = myAlli.allianceId;
        s.troopId = 7500000L + (userId % 100000L);
        s.allSoldiers = defaultMirrorArmy();
        s.curSoldiers = new LinkedHashMap<Integer, Integer>(s.allSoldiers);
        s.wounded.put(Integer.valueOf(WARRIOR_BRAVE_LV1), Integer.valueOf(80));
        s.wounded.put(Integer.valueOf(WARRIOR_GUNNER_LV1), Integer.valueOf(60));
        s.nodesState = buildDefaultCampNodesState(myAlli.allianceId, enemyAlliId);
        s.itemBag = buildDefaultCampItemBag();
        String uName = (user.getName() != null && !user.getName().isEmpty()) ? user.getName() : ("Commander#" + userId);
        s.inspireRecord = uName + ",15,Marshal_Atlas,18";
        saveCampaignFight(s);
        return s;
    }

    private boolean settleCampTimedEvents(CampaignFightState s) {
        long now = currentTimeSec();
        boolean changed = false;
        if (s.troopState == 1 && s.troopMarchEndTime > 0L && now >= s.troopMarchEndTime) {
            s.troopState = 2; // arrived InNode
            s.troopMarchEndTime = 0L;
            changed = true;
        }
        if (s.treatEndTime > 0L && now >= s.treatEndTime && !s.treating.isEmpty()) {
            for (Map.Entry<Integer, Integer> e : s.treating.entrySet()) {
                int gid = e.getKey().intValue();
                int cnt = e.getValue().intValue();
                if (cnt > 0) {
                    int prev = s.curSoldiers.containsKey(gid) ? s.curSoldiers.get(gid).intValue() : 0;
                    s.curSoldiers.put(Integer.valueOf(gid), Integer.valueOf(prev + cnt));
                }
            }
            s.treating.clear();
            s.treatEndTime = 0L;
            changed = true;
        }
        return changed;
    }

    protected void saveCampaignFight(CampaignFightState s) {
        execUpdateForUser(s.userId,
                "INSERT INTO doomsday_game1.user_campaign_fight ("
                        + "user_id, act_id, alliance_id, season_id, round_id, camp_id, group_id, joined, "
                        + "in_battlefield, first_time_choose, choose_time_1, choose_time_2, allocate_tip, "
                        + "cur_node_id, from_node_id, troop_state, troop_march_end_time, troop_id, fighter_id, "
                        + "troop_items_json, all_soldiers_json, cur_soldiers_json, wounded_json, treating_json, "
                        + "treat_end_time, nodes_state_json, item_bag_json, coins, inspire_count, inspire_record, "
                        + "item_score, kill_score, inspire_score, total_score, battle_score, stage_claimed_mask, "
                        + "pay_score, pay_claimed_mask, bp_stage_pay, bp_score, bp_claimed_free_mask, "
                        + "bp_claimed_p1_mask, bp_claimed_p2_mask, back_home_count"
                        + ") VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?) "
                        + "ON DUPLICATE KEY UPDATE "
                        + "alliance_id=VALUES(alliance_id), season_id=VALUES(season_id), round_id=VALUES(round_id), "
                        + "camp_id=VALUES(camp_id), group_id=VALUES(group_id), joined=VALUES(joined), "
                        + "in_battlefield=VALUES(in_battlefield), first_time_choose=VALUES(first_time_choose), "
                        + "choose_time_1=VALUES(choose_time_1), choose_time_2=VALUES(choose_time_2), "
                        + "allocate_tip=VALUES(allocate_tip), cur_node_id=VALUES(cur_node_id), "
                        + "from_node_id=VALUES(from_node_id), troop_state=VALUES(troop_state), "
                        + "troop_march_end_time=VALUES(troop_march_end_time), troop_id=VALUES(troop_id), "
                        + "fighter_id=VALUES(fighter_id), troop_items_json=VALUES(troop_items_json), "
                        + "all_soldiers_json=VALUES(all_soldiers_json), cur_soldiers_json=VALUES(cur_soldiers_json), "
                        + "wounded_json=VALUES(wounded_json), treating_json=VALUES(treating_json), "
                        + "treat_end_time=VALUES(treat_end_time), nodes_state_json=VALUES(nodes_state_json), "
                        + "item_bag_json=VALUES(item_bag_json), coins=VALUES(coins), "
                        + "inspire_count=VALUES(inspire_count), inspire_record=VALUES(inspire_record), "
                        + "item_score=VALUES(item_score), kill_score=VALUES(kill_score), "
                        + "inspire_score=VALUES(inspire_score), total_score=VALUES(total_score), "
                        + "battle_score=VALUES(battle_score), stage_claimed_mask=VALUES(stage_claimed_mask), "
                        + "pay_score=VALUES(pay_score), pay_claimed_mask=VALUES(pay_claimed_mask), "
                        + "bp_stage_pay=VALUES(bp_stage_pay), bp_score=VALUES(bp_score), "
                        + "bp_claimed_free_mask=VALUES(bp_claimed_free_mask), "
                        + "bp_claimed_p1_mask=VALUES(bp_claimed_p1_mask), "
                        + "bp_claimed_p2_mask=VALUES(bp_claimed_p2_mask), back_home_count=VALUES(back_home_count)",
                s.userId, s.actId, s.allianceId, s.seasonId, s.roundId, s.campId, s.groupId,
                s.joined ? 1 : 0, s.inBattlefield ? 1 : 0, s.firstTimeChoose ? 1 : 0,
                s.chooseTime1, s.chooseTime2, s.allocateTip ? 1 : 0,
                s.curNodeId, s.fromNodeId, s.troopState, s.troopMarchEndTime, s.troopId, s.fighterId,
                JSON.toJSONString(s.troopItems), toKeyMapJson(s.allSoldiers), toKeyMapJson(s.curSoldiers),
                toKeyMapJson(s.wounded), toKeyMapJson(s.treating), s.treatEndTime,
                s.nodesState.toJSONString(), s.itemBag.toJSONString(), s.coins,
                s.inspireCount, s.inspireRecord, s.itemScore, s.killScore, s.inspireScore,
                s.totalScore, s.battleScore, s.stageClaimedMask, s.payScore, s.payClaimedMask,
                s.bpStagePay, s.bpScore, s.bpClaimedFreeMask, s.bpClaimedP1Mask, s.bpClaimedP2Mask,
                s.backHomeCount);
    }

    private JSONObject getItemBagEntry(CampaignFightState s, int gid) {
        String k = String.valueOf(gid);
        JSONObject e = s.itemBag.getJSONObject(k);
        if (e == null) {
            e = new JSONObject();
            e.put("c", 0);
            e.put("b", 0);
            e.put("u", 0);
            s.itemBag.put(k, e);
        }
        return e;
    }

    public List<ViewCampWarItemState> buildCampWarItemStates(CampaignFightState s) {
        List<ViewCampWarItemState> list = new ArrayList<ViewCampWarItemState>();
        for (int gid : CF_ALL_ITEM_GIDS) {
            JSONObject e = getItemBagEntry(s, gid);
            ViewCampWarItemState st = new ViewCampWarItemState();
            st.gid = Integer.valueOf(gid);
            st.count = Integer.valueOf(e.getIntValue("c"));
            st.buyCount = Integer.valueOf(e.getIntValue("b"));
            st.useCount = Integer.valueOf(e.getIntValue("u"));
            list.add(st);
        }
        return list;
    }

    private ViewCampWarItemState buildSingleCampWarItemState(CampaignFightState s, int gid) {
        JSONObject e = getItemBagEntry(s, gid);
        ViewCampWarItemState st = new ViewCampWarItemState();
        st.gid = Integer.valueOf(gid);
        st.count = Integer.valueOf(e.getIntValue("c"));
        st.buyCount = Integer.valueOf(e.getIntValue("b"));
        st.useCount = Integer.valueOf(e.getIntValue("u"));
        return st;
    }

    public List<ViewCampWarFightTime> buildCampWarFightTimes(CampaignFightState s) {
        List<ViewCampWarFightTime> list = new ArrayList<ViewCampWarFightTime>();
        long base = nowSec() - 600L;
        for (int i = 0; i < 3; i++) {
            ViewCampWarFightTime ft = new ViewCampWarFightTime();
            ft.id = Integer.valueOf(i);
            int sel = 0;
            if (s.chooseTime1 == i) sel = 1;
            else if (s.chooseTime2 == i) sel = 2;
            ft.selectType = Integer.valueOf(sel);
            long t = base + (long) i * 14400L;
            ft.startTime = Long.valueOf(t);
            ft.serverTime = Long.valueOf(t);
            list.add(ft);
        }
        return list;
    }

    public List<Integer> getCampWarRuleConfigs() {
        // confs[1..3] (Lua 1-based):
        //   [1] = 最低参战城市等级 (helpInfo_206 $4, cf_statefight/cf_stateprepare 校验)
        //   [2] = 每赛季总轮数 (helpInfo_207 $0, 与 buildCampWarSchedule 同源)
        //   [3] = 每轮设置参战时间天数 (helpInfo_207 $1, 与 buildCampWarRound Stage 1 同源)
        return Arrays.asList(
                Integer.valueOf(CF_MIN_CITY_LEVEL),
                Integer.valueOf(CF_SEASON_ROUND_COUNT),
                Integer.valueOf(CF_WAITING_MATCH_DAYS));
    }

    public int getCampWarBackHomeCost(int backHomeCount) {
        if (backHomeCount <= 0) {
            return CF_RECALL_BACK_PRICES[0];
        }
        return CF_RECALL_BACK_PRICES[Math.min(backHomeCount, CF_RECALL_BACK_PRICES.length - 1)];
    }

    public int getCampWarItemAddPoints(int gid) {
        if (gid == CF_ITEM_EXPANSION) return 2500;
        if (gid == CF_ITEM_REINFORCE) return 6000;
        if (gid == CF_ITEM_DESTRUCTION) return 6000;
        if (gid == CF_ITEM_PRISM) return 3000;
        if (gid == CF_ITEM_WHALE) return 18000;
        if (gid == CF_ITEM_AIRBORNE) return 5000;
        return 0;
    }

    public ViewCampWarRound buildCampWarRound(int seasonId, int roundId, long baseSec) {
        ViewCampWarRound rd = new ViewCampWarRound();
        rd.id = Integer.valueOf(roundId);
        rd.currentSeason = Integer.valueOf(seasonId);
        rd.currentStage = Integer.valueOf(4); // Battling
        long fightStartTime = baseSec - 600L;
        long fightEndTime = fightStartTime + CF_FIGHT_DURATION_SEC; // 精确 50 分钟 (cw_fight_time_len=50)
        long stage1Start = baseSec - 3L * 86400L;
        long stage1End = stage1Start + CF_WAITING_MATCH_DAYS * 86400L; // 与 confs[3] 同源
        long stage2End = baseSec - 86400L;
        if (stage2End <= stage1End) {
            stage2End = stage1End + 43200L;
        }
        long[][] spans = new long[][] {
                { 1, stage1Start,     stage1End,        0L, 0L },
                { 2, stage1End,       stage2End,        0L, 0L },
                { 3, stage2End,       baseSec - 1800L,  0L, 0L },
                { 4, baseSec - 1800L, baseSec + 86400L, fightStartTime, fightEndTime },
                { 5, baseSec + 86400L, stage1Start + 604800L, 0L, 0L } // 整轮精确 7 天 (604800s)
        };
        for (long[] sp : spans) {
            ViewCampWarStage st = new ViewCampWarStage();
            st.id = Integer.valueOf((int) sp[0]);
            st.startTime = Long.valueOf(sp[1]);
            st.endTime = Long.valueOf(sp[2]);
            if (sp[3] > 0L) {
                st.startFightTime = Long.valueOf(sp[3]);
                st.endFightTime = Long.valueOf(sp[4]);
            }
            rd.stageList.add(st);
        }
        return rd;
    }

    public List<ViewCampWarRound> buildCampWarSchedule(CampaignFightState s) {
        List<ViewCampWarRound> list = new ArrayList<ViewCampWarRound>();
        long now = currentTimeSec();
        for (int r = 1; r <= CF_SEASON_ROUND_COUNT; r++) {
            long offset = (long) (r - s.roundId) * 604800L;
            list.add(buildCampWarRound(s.seasonId, r, now + offset));
        }
        return list;
    }

    public List<ViewCampWarMatchAlli> buildCampWarMatchAllis(CampaignFightState s, AllianceIdentity myAlli) {
        List<ViewCampWarMatchAlli> list = new ArrayList<ViewCampWarMatchAlli>();
        ViewCampWarMatchAlli a1 = new ViewCampWarMatchAlli();
        a1.orderId = Integer.valueOf(1);
        a1.alliance = buildWave53AAlliance(
                myAlli.allianceId, myAlli.shortName, myAlli.name, myAlli.flag,
                myAlli.serverId, myAlli.power, myAlli.memberCount, 0, 18500L + s.battleScore, "Commander");
        a1.winCount = Integer.valueOf(12);
        list.add(a1);

        ViewCampWarMatchAlli a2 = new ViewCampWarMatchAlli();
        a2.orderId = Integer.valueOf(2);
        a2.alliance = buildWave53AAlliance(
                CF_SIM_ALLI_IDS[0], CF_SIM_ALLI_SHORTS[0], CF_SIM_ALLI_NAMES[0], CF_SIM_ALLI_FLAGS[0],
                myAlli.serverId == 1 ? 2 : 1, 56000000L, 42, 0, 17200L, CF_SIM_LEADERS[0]);
        a2.winCount = Integer.valueOf(10);
        list.add(a2);
        return list;
    }

    public List<ViewCampWarSingleReward> buildCampWarSingleRewards() {
        List<ViewCampWarSingleReward> list = new ArrayList<ViewCampWarSingleReward>();
        for (int i = 0; i < CF_STAGE_GOALS.length; i++) {
            ViewCampWarSingleReward sr = new ViewCampWarSingleReward();
            sr.targetScore = Integer.valueOf(CF_STAGE_GOALS[i]);
            sr.rewards.add(new Reward(ITEM_CF_COIN, 0, 15 + i * 10));
            sr.rewards.add(new Reward(ITEM_RESOURCE_BOX, Math.min(3, i / 2), 2 + i));
            sr.rewards.add(new Reward(ITEM_SPEEDUP_5M, Math.min(3, i / 2), 3 + i * 2));
            list.add(sr);
        }
        return list;
    }

    public ViewCampWarTroop buildCampWarSelfTroop(UserInfo user, CampaignFightState s, AllianceIdentity myAlli) {
        ViewCampWarTroop tr = new ViewCampWarTroop();
        tr.id = Long.valueOf(s.troopId > 0L ? s.troopId : (7500000L + (user.getId() % 100000L)));
        tr.marchType = Integer.valueOf(1);
        tr.items = new ArrayList<Integer>(s.troopItems);
        tr.fromUser = buildWave53AUser(
                user.getId(), user.getName(), myAlli.serverId, myAlli.allianceId,
                myAlli.shortName, myAlli.name, myAlli.flag, 6800000, 1, s.battleScore, s.totalScore);
        tr.state = Integer.valueOf(s.troopState);
        tr.soldiers = soldierMapToFlatList(s.curSoldiers);
        long now = nowSec();
        int left = (s.troopState == 1 && s.troopMarchEndTime > now) ? (int) (s.troopMarchEndTime - now) : 0;
        tr.timeLeft = Integer.valueOf(left);
        tr.totalTime = Integer.valueOf(left > 0 ? Math.max(left, 15) : 0);
        tr.power = Long.valueOf(Math.max(100000L, (long) sumSoldierCount(s.curSoldiers) * 180L));
        tr.toNode = Integer.valueOf(s.curNodeId);
        tr.fromNode = Integer.valueOf(s.fromNodeId);
        tr.withDraw = Boolean.FALSE;
        tr.fighterId = Long.valueOf(s.fighterId);
        tr.stayTime = Integer.valueOf(0);
        return tr;
    }

    public ViewCampWarUserArmy buildCampWarUserArmy(UserInfo user, CampaignFightState s, AllianceIdentity myAlli) {
        ViewCampWarUserArmy ua = new ViewCampWarUserArmy();
        ua.army = soldierMapToFlatList(s.curSoldiers);
        ua.wounded = soldierMapToFlatList(s.wounded);
        ua.treatment = soldierMapToFlatList(s.treating);
        long now = nowSec();
        int treatLeft = (s.treatEndTime > now) ? (int) (s.treatEndTime - now) : 0;
        ua.treatTime = Integer.valueOf(treatLeft);
        ua.allArmy = soldierMapToFlatList(s.allSoldiers);
        ua.inspireAddLimit = Integer.valueOf(s.inspireCount * 6000);
        ua.battleScoreRed = Boolean.valueOf(hasCampWarStageRedDot(s));
        ua.battleScoreAllRewarded = Boolean.valueOf(areAllCampWarStagesClaimed(s));
        ua.troop = buildCampWarSelfTroop(user, s, myAlli);
        ua.titanStates = new ArrayList<ViewCampWarTitanState>();
        ua.warplaneStates = new ArrayList<ViewCampWarPlaneState>();
        ua.backHomeCost = Integer.valueOf(getCampWarBackHomeCost(s.backHomeCount));
        ua.inspireTime = Integer.valueOf(s.inspireCount);
        ua.personalScoreRank = Integer.valueOf(1);
        return ua;
    }

    public ViewCampWarMapData buildCampWarMapData(UserInfo user, CampaignFightState s, AllianceIdentity myAlli) {
        ViewCampWarMapData md = new ViewCampWarMapData();
        md.id = Long.valueOf(s.actId);
        long now = currentTimeSec();
        for (int i = 0; i < s.nodesState.size(); i++) {
            JSONObject obj = s.nodesState.getJSONObject(i);
            ViewCampWarNode n = toCampWarNodeView(obj, s, user, myAlli, now);
            md.nodes.add(n);
        }
        if (s.troopState == 1 && s.troopMarchEndTime > now) {
            ViewCampWarMapMarch march = new ViewCampWarMapMarch();
            march.id = Long.valueOf(s.troopId);
            march.fromAllianceId = Long.valueOf(myAlli.allianceId);
            march.fromUserId = Long.valueOf(user.getId());
            march.toAllianceId = Long.valueOf(CF_SIM_ALLI_IDS[0]);
            march.toUserId = Long.valueOf(0L);
            march.fromUserName = user.getName() != null ? user.getName() : ("Commander#" + user.getId());
            march.fromNode = Integer.valueOf(s.fromNodeId);
            march.toNode = Integer.valueOf(s.curNodeId);
            int left = (int) (s.troopMarchEndTime - now);
            march.timeLeft = Integer.valueOf(left);
            march.totalTime = Integer.valueOf(Math.max(left, 15));
            march.withDraw = Boolean.FALSE;
            march.marchType = Integer.valueOf(1);
            march.itemGids = new ArrayList<Integer>(s.troopItems);
            march.power = Long.valueOf((long) sumSoldierCount(s.curSoldiers) * 180L);
            md.marches.add(march);
        }
        return md;
    }

    private ViewCampWarNode toCampWarNodeView(JSONObject obj, CampaignFightState s, UserInfo user,
                                              AllianceIdentity myAlli, long now) {
        ViewCampWarNode n = new ViewCampWarNode();
        int id = obj.getIntValue("id");
        n.id = Integer.valueOf(id);
        n.allianceId = Long.valueOf(obj.getLongValue("alli"));
        n.level = Integer.valueOf(obj.getIntValue("lv"));
        n.inBattle = Boolean.FALSE;
        n.marchCountAttack = Integer.valueOf(0);
        n.marchCountDefence = Integer.valueOf(Math.max(0, obj.getIntValue("def")));
        n.defenders = Integer.valueOf(Math.max(0, obj.getIntValue("def")));
        n.isPlayerIn = Boolean.valueOf(s.troopState == 2 && s.curNodeId == id);
        long st = obj.getLongValue("s_t");
        if (st > now) {
            n.spyTime = Long.valueOf(st);
        }
        n.allianceInBattle = Boolean.FALSE;
        JSONArray buffs = obj.getJSONArray("buffs");
        if (buffs != null) {
            for (int k = 0; k + 1 < buffs.size(); k += 2) {
                long gid = buffs.getLongValue(k);
                long exp = buffs.getLongValue(k + 1);
                if (exp > now) {
                    n.buff.add(Long.valueOf(gid));
                    n.buff.add(Long.valueOf(exp));
                }
            }
        }
        // Official CWSyncMapData omits node.troops (defenders queried via CWDefenceInfo 930449; self troop is in userData.troop).
        return n;
    }

    public List<ViewCampWarAllianceScore> buildCampWarAllianceScores(CampaignFightState s, AllianceIdentity myAlli) {
        int myNodes = 0;
        int enemyNodes = 0;
        for (int i = 0; i < s.nodesState.size(); i++) {
            JSONObject obj = s.nodesState.getJSONObject(i);
            long aid = obj.getLongValue("alli");
            if (aid == myAlli.allianceId) myNodes++;
            else if (aid == CF_SIM_ALLI_IDS[0]) enemyNodes++;
        }
        ViewCampWarAllianceScore s1 = new ViewCampWarAllianceScore();
        s1.id = Long.valueOf(myAlli.allianceId);
        s1.score = Long.valueOf(18500L + s.battleScore + myNodes * 400L);
        s1.nodeCount = Integer.valueOf(myNodes);
        s1.scorePerMin = Integer.valueOf(Math.max(60, myNodes * 45));

        ViewCampWarAllianceScore s2 = new ViewCampWarAllianceScore();
        s2.id = Long.valueOf(CF_SIM_ALLI_IDS[0]);
        s2.score = Long.valueOf(16800L + enemyNodes * 350L);
        s2.nodeCount = Integer.valueOf(enemyNodes);
        s2.scorePerMin = Integer.valueOf(Math.max(50, enemyNodes * 40));
        return Arrays.asList(s1, s2);
    }

    public List<ViewWave53AUser> buildCampWarTop3Users(UserInfo user, CampaignFightState s, AllianceIdentity myAlli) {
        List<ViewWave53AUser> list = new ArrayList<ViewWave53AUser>();
        list.add(buildWave53AUser(
                user.getId(), user.getName(), myAlli.serverId, myAlli.allianceId,
                myAlli.shortName, myAlli.name, myAlli.flag, 6800000, 1, s.battleScore, s.totalScore));
        list.add(buildWave53AUser(
                CF_SIM_UIDS[0], CF_SIM_USER_NAMES[0], myAlli.serverId, myAlli.allianceId,
                myAlli.shortName, myAlli.name, myAlli.flag, 6400000, 2, Math.max(900, s.battleScore - 180), 1750L));
        list.add(buildWave53AUser(
                CF_SIM_UIDS[1], CF_SIM_USER_NAMES[1], myAlli.serverId == 1 ? 2 : 1, CF_SIM_ALLI_IDS[0],
                CF_SIM_ALLI_SHORTS[0], CF_SIM_ALLI_NAMES[0], CF_SIM_ALLI_FLAGS[0], 6100000, 3, Math.max(700, s.battleScore - 360), 1620L));
        return list;
    }

    public List<ViewWave53AAlliance> buildCampWarBattleAlliances(CampaignFightState s, AllianceIdentity myAlli) {
        ViewWave53AAlliance a1 = buildWave53AAlliance(
                myAlli.allianceId, myAlli.shortName, myAlli.name, myAlli.flag,
                myAlli.serverId, myAlli.power, myAlli.memberCount, 1, 18500L + s.battleScore, "Commander");
        ViewWave53AAlliance a2 = buildWave53AAlliance(
                CF_SIM_ALLI_IDS[0], CF_SIM_ALLI_SHORTS[0], CF_SIM_ALLI_NAMES[0], CF_SIM_ALLI_FLAGS[0],
                myAlli.serverId == 1 ? 2 : 1, 56000000L, 42, 2, 16800L, CF_SIM_LEADERS[0]);
        return Arrays.asList(a1, a2);
    }

    public List<Long> buildCampWarAlliCityInfo(AllianceIdentity myAlli) {
        return Arrays.asList(
                Long.valueOf(myAlli.allianceId), Long.valueOf(30L), Long.valueOf(0L), Long.valueOf(CF_SELF_BASE_NODE),
                Long.valueOf(CF_SIM_ALLI_IDS[0]), Long.valueOf(30L), Long.valueOf(0L), Long.valueOf(CF_ENEMY_BASE_NODE));
    }

    public boolean hasCampWarStageRedDot(CampaignFightState s) {
        for (int i = 0; i < CF_STAGE_GOALS.length; i++) {
            if (s.battleScore >= CF_STAGE_GOALS[i] && ((s.stageClaimedMask & (1 << i)) == 0)) return true;
        }
        return false;
    }

    public boolean areAllCampWarStagesClaimed(CampaignFightState s) {
        for (int i = 0; i < CF_STAGE_GOALS.length; i++) {
            if ((s.stageClaimedMask & (1 << i)) == 0) return false;
        }
        return true;
    }

    public boolean hasCampWarPayRedDot(CampaignFightState s) {
        for (int i = 0; i < CF_PAY_TARGETS.length; i++) {
            if (s.payScore >= CF_PAY_TARGETS[i] && ((s.payClaimedMask & (1 << i)) == 0)) return true;
        }
        return false;
    }

    public boolean hasCampWarBpRedDot(CampaignFightState s) {
        for (int lv = 1; lv <= CF_BP_LEVEL_COUNT; lv++) {
            if (s.bpScore < lv * CF_BP_SCORE_STEP) break;
            long bit = 1L << (lv - 1);
            if ((s.bpClaimedFreeMask & bit) == 0L) return true;
            if (s.bpStagePay >= 1 && (s.bpClaimedP1Mask & bit) == 0L) return true;
            if (s.bpStagePay >= 2 && (s.bpClaimedP2Mask & bit) == 0L) return true;
        }
        return false;
    }

    public List<ViewCampWarStageGoal> buildCampWarStageGoals(CampaignFightState s) {
        List<ViewCampWarStageGoal> list = new ArrayList<ViewCampWarStageGoal>();
        for (int i = 0; i < CF_STAGE_GOALS.length; i++) {
            ViewCampWarStageGoal g = new ViewCampWarStageGoal();
            g.index = Integer.valueOf(i + 1);
            g.maxScore = Integer.valueOf(CF_STAGE_GOALS[i]);
            g.currentScore = Integer.valueOf(s.battleScore);
            boolean claimed = (s.stageClaimedMask & (1 << i)) != 0;
            if (claimed) {
                g.status = Integer.valueOf(2);
            } else if (s.battleScore >= CF_STAGE_GOALS[i]) {
                g.status = Integer.valueOf(1);
            } else {
                g.status = Integer.valueOf(0);
            }
            g.rewards.add(new Reward(ITEM_CF_COIN, 0, 15 + i * 10));
            g.rewards.add(new Reward(ITEM_RESOURCE_BOX, Math.min(3, i / 2), 2 + i));
            g.rewards.add(new Reward(ITEM_SPEEDUP_5M, Math.min(3, i / 2), 3 + i * 2));
            list.add(g);
        }
        return list;
    }

    public List<ViewCampWarPayStage> buildCampWarPayStages(CampaignFightState s) {
        List<ViewCampWarPayStage> list = new ArrayList<ViewCampWarPayStage>();
        for (int i = 0; i < CF_PAY_TARGETS.length; i++) {
            ViewCampWarPayStage ps = new ViewCampWarPayStage();
            ps.stageId = Integer.valueOf(i + 1);
            ps.target = Integer.valueOf(CF_PAY_TARGETS[i]);
            boolean claimed = (s.payClaimedMask & (1 << i)) != 0;
            if (claimed) {
                ps.state = Integer.valueOf(2);
                ps.locked = Integer.valueOf(0);
            } else if (s.payScore >= CF_PAY_TARGETS[i]) {
                ps.state = Integer.valueOf(1);
                ps.locked = Integer.valueOf(0);
            } else {
                ps.state = Integer.valueOf(0);
                ps.locked = Integer.valueOf(0);
            }
            ps.rewards.add(new Reward(ITEM_CF_COIN, 0, 20 + i * 15));
            ps.rewards.add(new Reward(ITEM_GOLD_MAGIC_BOX, Math.min(2, i / 2), 1 + i));
            ps.rewards.add(new Reward(ITEM_TITAN_ALLOY, 0, 2 + i * 2));
            list.add(ps);
        }
        return list;
    }

    public List<ViewCampWarBpItem> buildCampWarBpItems(CampaignFightState s) {
        List<ViewCampWarBpItem> list = new ArrayList<ViewCampWarBpItem>();
        for (int lv = 1; lv <= CF_BP_LEVEL_COUNT; lv++) {
            ViewCampWarBpItem item = new ViewCampWarBpItem();
            int need = lv * CF_BP_SCORE_STEP;
            long bit = 1L << (lv - 1);
            boolean reached = s.bpScore >= need;
            item.level = Integer.valueOf(lv);
            item.scoreNeed = Integer.valueOf(need);
            item.freeSpecial = Boolean.valueOf(lv % 5 == 0);
            item.freeRewards.add(new Reward(ITEM_CF_COIN, 0, 10 + lv * 2));
            item.freeState = Integer.valueOf((s.bpClaimedFreeMask & bit) != 0L ? 2 : (reached ? 1 : 0));

            item.p1Special = Boolean.valueOf(lv % 5 == 0);
            item.p1Rewards.add(new Reward(ITEM_RECRUIT_HIGH, 0, 1 + (lv / 4)));
            item.p1Rewards.add(new Reward(ITEM_SPEEDUP_5M, Math.min(3, lv / 4), 2 + lv));
            item.p1State = Integer.valueOf((s.bpClaimedP1Mask & bit) != 0L ? 2 : (reached && s.bpStagePay >= 1 ? 1 : 0));

            item.p2Special = Boolean.valueOf(lv % 5 == 0);
            item.p2Rewards.add(new Reward(ITEM_TITAN_ALLOY, 0, 2 + lv));
            item.p2Rewards.add(new Reward(ITEM_GOLD_MAGIC_BOX, Math.min(2, lv / 4), 1 + (lv / 3)));
            item.p2State = Integer.valueOf((s.bpClaimedP2Mask & bit) != 0L ? 2 : (reached && s.bpStagePay >= 2 ? 1 : 0));
            list.add(item);
        }
        return list;
    }

    public List<ViewCampWarInspireEffect> buildCampWarInspireEffects(CampaignFightState s) {
        ViewCampWarInspireEffect e1 = new ViewCampWarInspireEffect();
        e1.msg = "pubg_E_text17";
        e1.value = Integer.valueOf(s.inspireCount * 6000);
        e1.level = Integer.valueOf(s.inspireCount);

        ViewCampWarInspireEffect e2 = new ViewCampWarInspireEffect();
        e2.msg = "civilization_text6";
        e2.value = Integer.valueOf(s.inspireCount * 30);
        e2.level = Integer.valueOf(s.inspireCount);
        return Arrays.asList(e1, e2);
    }

    public int getNextCampWarInspireCost(int curCount) {
        int nextTimes = Math.max(0, curCount) + 1;
        if (nextTimes > CF_MAX_INSPIRE) {
            return 0;
        }
        try {
            if (ConfigManager.getInstance() != null && ConfigManager.getInstance().getSurvivalWarInspireCostConfMap() != null) {
                SurvivalWarInspireCostConf conf = ConfigManager.getInstance().getSurvivalWarInspireCostConfMap().get(Integer.valueOf(nextTimes));
                if (conf != null) {
                    return conf.getCost();
                }
            }
        } catch (Throwable ignored) {
        }
        return CF_INSPIRE_COSTS[nextTimes - 1];
    }

    public int getNextCampWarInspireHonor(int curCount) {
        int nextTimes = Math.max(0, curCount) + 1;
        if (nextTimes > CF_MAX_INSPIRE) {
            return 0;
        }
        try {
            if (ConfigManager.getInstance() != null && ConfigManager.getInstance().getSurvivalWarInspireCostConfMap() != null) {
                SurvivalWarInspireCostConf conf = ConfigManager.getInstance().getSurvivalWarInspireCostConfMap().get(Integer.valueOf(nextTimes));
                if (conf != null) {
                    return conf.getHonor();
                }
            }
        } catch (Throwable ignored) {
        }
        return CF_INSPIRE_HONORS[nextTimes - 1];
    }

    /**
     * Build official 1.3.885 ActivityExhibitionItem for CampaignFight (GActivityType.CampaignFight = 3075, 荒原对决).
     * Field contract verified from official-apk/extracted/lua/data/activitydatas.txt (lines 101-110, 385-416, 952-985)
     * and SurvivalWarActivityConf.java (lines 155-188).
     */
    public ActivityExhibitionItem buildCampaignFightExhibitionItem(UserInfo user) {
        if (user == null) {
            return null;
        }
        int seasonId = 1;
        int roundId = 2;
        try {
            List<Map<String, Object>> rows = queryRows(
                    "SELECT season_id, round_id FROM doomsday_game1.user_campaign_fight WHERE user_id=? AND act_id=? LIMIT 1",
                    Long.valueOf(user.getId()), Long.valueOf(DEFAULT_CAMPAIGN_FIGHT_ACT_ID));
            if (rows != null && !rows.isEmpty()) {
                Map<String, Object> r = rows.get(0);
                seasonId = Math.max(1, asInt(r.get("season_id")));
                roundId = Math.max(1, asInt(r.get("round_id")));
            }
        } catch (Throwable ignored) {
        }

        long now = nowSec();
        ActivityExhibitionItem item = new ActivityExhibitionItem();
        item.id = DEFAULT_CAMPAIGN_FIGHT_ACT_ID;
        item.type = 3075;
        item.icon = "icon_campaign";
        item.startTime = now - 86400L;
        item.endTime = now + 86400L * 7L;

        GameLanguage lang = user.getLanguage();
        if (lang == GameLanguage.zh_TW || lang == GameLanguage.zh_HK) {
            item.title = "荒原對決";
            item.desc = "天空聯盟VS聖輝帝國，勝場之巔，誰主沉浮？";
        } else if (lang == null || lang == GameLanguage.zh_CN) {
            item.title = "荒原对决";
            item.desc = "天空联盟VS圣辉帝国，胜场之巅，谁主沉浮？";
        } else {
            item.title = "Wasteland Showdown";
            item.desc = "Sky Alliance VS Sacred Light Empire - who will claim the peak of victory?";
        }

        item.cwSeasonId = Integer.valueOf(seasonId);
        item.cwRoundId = Integer.valueOf(roundId);
        item.cwStageId = Integer.valueOf(4); // Battling (matches buildCampWarRound)
        item.cwEndTime = Integer.valueOf((int) (now + 86400L));
        item.cwFightStartTime = Integer.valueOf((int) (now - 600L));
        item.cwFightEndTime = Integer.valueOf((int) (now - 600L + CF_FIGHT_DURATION_SEC));
        item.cwRoundEndTime = Integer.valueOf(86400); // remaining seconds in round
        item.cwJoin = Boolean.valueOf(user.hasAlliance());

        Integer w = (ActivityConfManager.instance != null)
                ? ActivityConfManager.instance.getActivityWeight(3075)
                : null;
        item.weight = (w != null) ? w : Integer.valueOf(105);
        return item;
    }

    /**
     * Return [actId, count] red-dot tip pair for ActivityTipService.getTips when CampaignFight has claimable rewards.
     */
    public List<Long> getCampaignFightActTips(long userId) {
        if (userId <= 0L) {
            return Collections.emptyList();
        }
        try {
            CampaignFightState probe = new CampaignFightState();
            List<Map<String, Object>> rows = queryRows(
                    "SELECT battle_score, stage_claimed_mask, pay_score, pay_claimed_mask, bp_score, bp_stage_pay, "
                            + "bp_claimed_free_mask, bp_claimed_p1_mask, bp_claimed_p2_mask "
                            + "FROM doomsday_game1.user_campaign_fight WHERE user_id=? AND act_id=? LIMIT 1",
                    Long.valueOf(userId), Long.valueOf(DEFAULT_CAMPAIGN_FIGHT_ACT_ID));
            if (rows != null && !rows.isEmpty()) {
                Map<String, Object> r = rows.get(0);
                probe.battleScore = asInt(r.get("battle_score"));
                probe.stageClaimedMask = asInt(r.get("stage_claimed_mask"));
                probe.payScore = asInt(r.get("pay_score"));
                probe.payClaimedMask = asInt(r.get("pay_claimed_mask"));
                probe.bpScore = asInt(r.get("bp_score"));
                probe.bpStagePay = asInt(r.get("bp_stage_pay"));
                probe.bpClaimedFreeMask = asLong(r.get("bp_claimed_free_mask"));
                probe.bpClaimedP1Mask = asLong(r.get("bp_claimed_p1_mask"));
                probe.bpClaimedP2Mask = asLong(r.get("bp_claimed_p2_mask"));
            }
            long count = 0L;
            if (hasCampWarStageRedDot(probe)) count++;
            if (hasCampWarPayRedDot(probe)) count++;
            if (hasCampWarBpRedDot(probe)) count++;
            if (count > 0L) {
                return Arrays.asList(Long.valueOf(DEFAULT_CAMPAIGN_FIGHT_ACT_ID), Long.valueOf(count));
            }
        } catch (Throwable ignored) {
        }
        return Collections.emptyList();
    }

    // --- CampaignFight Business Operations (all 41 RPCs) ---

    public CampaignFightResult queryCampaignFightInfo(UserInfo user, long actId) {
        CampaignFightResult res = new CampaignFightResult();
        if (user == null) {
            res.message = "用户未登录";
            return res;
        }
        synchronized (lockFor(user.getId())) {
            AllianceIdentity myAlli = resolveUserAlliance(user);
            CampaignFightState s = loadOrInitCampaignFight(user, actId, myAlli);
            res.ok = true;
            res.message = "ok";
            res.actId = s.actId;
            res.state = s;
            res.myAlliance = myAlli;
            return res;
        }
    }

    public CampaignFightResult chooseCampaignFightTime(UserInfo user, long actId, List<Integer> timeIdx) {
        CampaignFightResult res = new CampaignFightResult();
        if (user == null) {
            res.message = "用户未登录";
            return res;
        }
        synchronized (lockFor(user.getId())) {
            AllianceIdentity myAlli = resolveUserAlliance(user);
            CampaignFightState s = loadOrInitCampaignFight(user, actId, myAlli);
            if (timeIdx != null && timeIdx.size() >= 2) {
                s.chooseTime1 = Math.max(0, Math.min(2, timeIdx.get(0).intValue()));
                s.chooseTime2 = Math.max(0, Math.min(2, timeIdx.get(1).intValue()));
                if (s.chooseTime1 == s.chooseTime2) {
                    s.chooseTime2 = (s.chooseTime1 + 1) % 3;
                }
            }
            s.firstTimeChoose = true;
            saveCampaignFight(s);
            res.ok = true;
            res.message = "ok";
            res.actId = s.actId;
            res.state = s;
            res.myAlliance = myAlli;
            return res;
        }
    }

    public CampaignFightResult joinCampaignFight(UserInfo user, long actId, List<Integer> soldiers) {
        CampaignFightResult res = new CampaignFightResult();
        if (user == null) {
            res.message = "用户未登录";
            return res;
        }
        synchronized (lockFor(user.getId())) {
            AllianceIdentity myAlli = resolveUserAlliance(user);
            CampaignFightState s = loadOrInitCampaignFight(user, actId, myAlli);
            Map<Integer, Integer> parsed = flatListToSoldierMap(soldiers);
            if (!parsed.isEmpty()) {
                s.allSoldiers = parsed;
                s.curSoldiers = new LinkedHashMap<Integer, Integer>(parsed);
            }
            s.joined = true;
            s.inBattlefield = true;
            if (s.curNodeId < 1 || s.curNodeId > CF_NODE_COUNT) s.curNodeId = CF_SELF_BASE_NODE;
            if (s.troopState == 0) s.troopState = 2;
            saveCampaignFight(s);
            res.ok = true;
            res.message = "ok";
            res.actId = s.actId;
            res.state = s;
            res.myAlliance = myAlli;
            return res;
        }
    }

    public CampaignFightResult enterCampaignFight(UserInfo user, long actId) {
        return joinCampaignFight(user, actId, null);
    }

    public CampaignFightResult leaveCampaignFight(UserInfo user, long actId, boolean fullLeave) {
        CampaignFightResult res = new CampaignFightResult();
        if (user == null) {
            res.message = "用户未登录";
            return res;
        }
        synchronized (lockFor(user.getId())) {
            AllianceIdentity myAlli = resolveUserAlliance(user);
            CampaignFightState s = loadOrInitCampaignFight(user, actId, myAlli);
            s.inBattlefield = false;
            if (fullLeave) {
                s.joined = false;
                s.curNodeId = CF_SELF_BASE_NODE;
                s.fromNodeId = CF_SELF_BASE_NODE;
                s.troopState = 2;
                s.troopMarchEndTime = 0L;
            }
            saveCampaignFight(s);
            res.ok = true;
            res.message = "ok";
            res.actId = s.actId;
            res.state = s;
            res.myAlliance = myAlli;
            return res;
        }
    }

    public CampaignFightResult moveCampaignFightTroop(UserInfo user, long actId, int toNodeId) {
        CampaignFightResult res = new CampaignFightResult();
        if (user == null) {
            res.message = "用户未登录";
            return res;
        }
        synchronized (lockFor(user.getId())) {
            AllianceIdentity myAlli = resolveUserAlliance(user);
            CampaignFightState s = loadOrInitCampaignFight(user, actId, myAlli);
            int target = Math.max(1, Math.min(CF_NODE_COUNT, toNodeId));
            s.fromNodeId = s.curNodeId;
            s.curNodeId = target;
            s.troopState = 2; // immediate arrival for responsive single-server closed loop
            s.troopMarchEndTime = 0L;
            JSONObject nodeObj = s.nodesState.getJSONObject(target - 1);
            if (nodeObj != null && target != CF_ENEMY_BASE_NODE && target != CF_SELF_BASE_NODE) {
                long prevOwner = nodeObj.getLongValue("alli");
                if (prevOwner != myAlli.allianceId) {
                    nodeObj.put("alli", myAlli.allianceId);
                    nodeObj.put("def", 1);
                    int gain = 180 + nodeObj.getIntValue("lv") * 80;
                    s.killScore += gain;
                    s.battleScore += gain;
                    s.totalScore += gain;
                    s.bpScore += 25;
                    // Add small wound count so hospital heal/speedup/harvest loop is testable
                    int prevW = s.wounded.containsKey(WARRIOR_BRAVE_LV1) ? s.wounded.get(WARRIOR_BRAVE_LV1).intValue() : 0;
                    s.wounded.put(Integer.valueOf(WARRIOR_BRAVE_LV1), Integer.valueOf(Math.min(500, prevW + 25)));
                }
            }
            saveCampaignFight(s);
            res.ok = true;
            res.message = "ok";
            res.actId = s.actId;
            res.state = s;
            res.myAlliance = myAlli;
            return res;
        }
    }

    public CampaignFightResult backHomeCampaignFight(UserInfo user, long actId) {
        CampaignFightResult res = new CampaignFightResult();
        if (user == null) {
            res.message = "用户未登录";
            return res;
        }
        synchronized (lockFor(user.getId())) {
            AllianceIdentity myAlli = resolveUserAlliance(user);
            CampaignFightState s = loadOrInitCampaignFight(user, actId, myAlli);
            int cost = getCampWarBackHomeCost(s.backHomeCount);
            if (cost > 0) {
                String err = payMojo(user, cost, "荒原对决返回基地");
                if (err != null) {
                    res.message = err;
                    res.state = s;
                    res.actId = s.actId;
                    return res;
                }
            }
            s.backHomeCount++;
            s.fromNodeId = s.curNodeId;
            s.curNodeId = CF_SELF_BASE_NODE;
            s.troopState = 2;
            s.troopMarchEndTime = 0L;
            saveCampaignFight(s);
            res.ok = true;
            res.message = "ok";
            res.actId = s.actId;
            res.state = s;
            res.myAlliance = myAlli;
            return res;
        }
    }

    public CampaignFightResult setCampaignFightTroop(UserInfo user, long actId, List<Integer> soldiers,
                                                     long fighterId, List<Integer> itemGids) {
        CampaignFightResult res = new CampaignFightResult();
        if (user == null) {
            res.message = "用户未登录";
            return res;
        }
        synchronized (lockFor(user.getId())) {
            AllianceIdentity myAlli = resolveUserAlliance(user);
            CampaignFightState s = loadOrInitCampaignFight(user, actId, myAlli);
            Map<Integer, Integer> parsed = flatListToSoldierMap(soldiers);
            if (!parsed.isEmpty()) {
                s.curSoldiers = parsed;
                if (sumSoldierCount(parsed) > sumSoldierCount(s.allSoldiers)) {
                    s.allSoldiers = new LinkedHashMap<Integer, Integer>(parsed);
                }
            }
            if (fighterId >= 0L) s.fighterId = fighterId;
            if (itemGids != null) {
                s.troopItems = new ArrayList<Integer>(itemGids);
            }
            if (s.troopState == 0) s.troopState = 2;
            saveCampaignFight(s);
            res.ok = true;
            res.message = "ok";
            res.actId = s.actId;
            res.state = s;
            res.myAlliance = myAlli;
            return res;
        }
    }

    public CampaignFightResult setCampaignFightTroopItem(UserInfo user, long actId, List<Integer> itemGids) {
        CampaignFightResult res = new CampaignFightResult();
        if (user == null) {
            res.message = "用户未登录";
            return res;
        }
        synchronized (lockFor(user.getId())) {
            AllianceIdentity myAlli = resolveUserAlliance(user);
            CampaignFightState s = loadOrInitCampaignFight(user, actId, myAlli);
            s.troopItems = itemGids != null ? new ArrayList<Integer>(itemGids) : new ArrayList<Integer>();
            saveCampaignFight(s);
            res.ok = true;
            res.message = "ok";
            res.actId = s.actId;
            res.state = s;
            res.myAlliance = myAlli;
            return res;
        }
    }

    public CampaignFightResult spyCampaignFightNode(final UserInfo user, final long actId, final int nodeId) {
        final CampaignFightResult res = new CampaignFightResult();
        if (user == null) {
            res.message = "用户未登录";
            return res;
        }
        if (nodeId < 1 || nodeId > CF_NODE_COUNT) {
            res.message = "无效的侦查据点 ID: " + nodeId;
            return res;
        }
        if (nodeId == CF_SELF_BASE_NODE || nodeId == CF_ENEMY_BASE_NODE) {
            res.message = "联盟基地不可侦查";
            return res;
        }
        synchronized (lockFor(user.getId())) {
            return runInCampWarTx(user.getId(), new CampWarTxBody() {
                @Override
                public CampaignFightResult execute(TransactionStatus txStatus) {
                    final AllianceIdentity myAlli = resolveUserAlliance(user);
                    final CampaignFightState s = loadOrInitCampaignFight(user, actId, myAlli, true);
                    final JSONObject obj = s.nodesState.getJSONObject(nodeId - 1);
                    if (obj == null) {
                        res.message = "据点数据不存在: " + nodeId;
                        return res;
                    }
                    if (obj.getLongValue("alli") == myAlli.allianceId) {
                        res.message = "不可侦查己方联盟已占领据点";
                        return res;
                    }
                    final long now = currentTimeSec();
                    final long prevSpyTime = obj.getLongValue("s_t");
                    if (prevSpyTime > now) {
                        res.message = "该据点侦查仍在有效/冷却期内（剩余 " + (prevSpyTime - now) + " 秒）";
                        return res;
                    }
                    final long newSpyTime = now + CF_SPY_DURATION_SEC;
                    String chargeErr = executeCampWarChargedAction(
                            user,
                            CF_SPY_PRICE,
                            "荒原对决侦查据点",
                            txStatus,
                            new Runnable() {
                                @Override
                                public void run() {
                                    obj.put("s_t", newSpyTime);
                                    saveCampaignFight(s);
                                }
                            },
                            new Runnable() {
                                @Override
                                public void run() {
                                    obj.put("s_t", prevSpyTime);
                                }
                            });
                    if (chargeErr != null) {
                        // 拒绝/失败时绝不返回任何侦查情报
                        res.ok = false;
                        res.message = chargeErr;
                        res.actId = s.actId;
                        res.state = s;
                        res.myAlliance = myAlli;
                        res.spiedNode = null;
                        res.defenceTroops.clear();
                        res.wildTroops.clear();
                        return res;
                    }
                    res.spiedNode = toCampWarNodeView(obj, s, user, myAlli, now);
                    populateNodeDefenceLists(user, s, myAlli, nodeId, res.defenceTroops, res.wildTroops);
                    res.ok = true;
                    res.message = "ok";
                    res.actId = s.actId;
                    res.state = s;
                    res.myAlliance = myAlli;
                    return res;
                }
            });
        }
    }

    public CampaignFightResult getCampaignFightDefenceInfo(UserInfo user, long actId, int nodeId) {
        CampaignFightResult res = new CampaignFightResult();
        if (user == null) {
            res.message = "用户未登录";
            return res;
        }
        if (nodeId < 1 || nodeId > CF_NODE_COUNT || nodeId == CF_ENEMY_BASE_NODE) {
            res.message = "无效的据点 ID: " + nodeId;
            return res;
        }
        synchronized (lockFor(user.getId())) {
            AllianceIdentity myAlli = resolveUserAlliance(user);
            CampaignFightState s = loadOrInitCampaignFight(user, actId, myAlli);
            JSONObject obj = s.nodesState.getJSONObject(nodeId - 1);
            if (obj == null) {
                res.message = "据点数据不存在: " + nodeId;
                return res;
            }
            long owner = obj.getLongValue("alli");
            long now = currentTimeSec();
            if (owner != myAlli.allianceId && obj.getLongValue("s_t") <= now) {
                res.message = "据点未侦查或侦查已过期，请先侦查";
                res.actId = s.actId;
                res.state = s;
                res.myAlliance = myAlli;
                return res;
            }
            populateNodeDefenceLists(user, s, myAlli, nodeId, res.defenceTroops, res.wildTroops);
            res.ok = true;
            res.message = "ok";
            res.actId = s.actId;
            res.state = s;
            res.myAlliance = myAlli;
            return res;
        }
    }

    private void populateNodeDefenceLists(UserInfo user, CampaignFightState s, AllianceIdentity myAlli, int nodeId,
                                          List<ViewCampWarTroop> outUserTroops, List<ViewCampWarWildTroop> outWildTroops) {
        JSONObject obj = s.nodesState.getJSONObject(nodeId - 1);
        long owner = obj != null ? obj.getLongValue("alli") : -1L;
        if (owner == myAlli.allianceId) {
            outUserTroops.add(buildCampWarSelfTroop(user, s, myAlli));
        } else if (owner > 0L) {
            ViewCampWarTroop enemyTr = new ViewCampWarTroop();
            enemyTr.id = Long.valueOf(7600000L + nodeId);
            enemyTr.marchType = Integer.valueOf(1);
            enemyTr.fromUser = buildWave53AUser(
                    CF_SIM_UIDS[0], CF_SIM_USER_NAMES[0], myAlli.serverId == 1 ? 2 : 1,
                    CF_SIM_ALLI_IDS[0], CF_SIM_ALLI_SHORTS[0], CF_SIM_ALLI_NAMES[0],
                    CF_SIM_ALLI_FLAGS[0], 5400000, 2, 1200L, 1450L);
            enemyTr.state = Integer.valueOf(2);
            enemyTr.soldiers = soldierMapToFlatList(defaultMirrorArmy());
            enemyTr.power = Long.valueOf(360000L);
            enemyTr.toNode = Integer.valueOf(nodeId);
            enemyTr.fromNode = Integer.valueOf(CF_ENEMY_BASE_NODE);
            enemyTr.stayTime = Integer.valueOf(0);
            outUserTroops.add(enemyTr);
        } else {
            ViewCampWarWildTroop wt = new ViewCampWarWildTroop();
            wt.id = Long.valueOf(7700000L + nodeId);
            wt.name = "n201326604";
            wt.icon = Long.valueOf(1L);
            wt.soldiers = Arrays.asList(
                    Integer.valueOf(WARRIOR_BRAVE_LV1), Integer.valueOf(500),
                    Integer.valueOf(WARRIOR_GUNNER_LV1), Integer.valueOf(500));
            outWildTroops.add(wt);
        }
    }

    /**
     * Find official 1.3.885 camp_w_item config entry by gid (null if unknown).
     */
    public ConfCampWarItem findCampWarItemConf(int gid) {
        for (ConfCampWarItem it : getCampWarItemConfs()) {
            if (it != null && it.gid != null && it.gid.intValue() == gid) {
                return it;
            }
        }
        return null;
    }

    /**
     * Official tiered camp-war coin price formula (aligned with camp_w_item.json & SurvivalWarItemConf.getPrice):
     * skips initial gold tiers (if g_sold), then sums p[min(coinBuyIdx, p.size()-1)] across count units.
     */
    public long calculateCampWarItemCoinPrice(ConfCampWarItem conf, int buyCount, int count) {
        if (conf == null || conf.price == null || conf.price.isEmpty() || count <= 0) {
            return -1L;
        }
        int goldSize = (conf.goldList != null) ? conf.goldList.size() : 0;
        int coinBuyCount = Math.max(0, buyCount - goldSize);
        int pLen = conf.price.size();
        long total = 0L;
        for (int i = 1; i <= count; i++) {
            int c = coinBuyCount + i;
            int unit = (pLen <= c) ? conf.price.get(pLen - 1).intValue() : conf.price.get(c - 1).intValue();
            if (unit < 0) {
                return -1L;
            }
            total += (long) unit;
        }
        return total;
    }

    public CampaignFightResult buyCampaignFightItem(final UserInfo user, final long actId, final int gid, final int count) {
        final CampaignFightResult res = new CampaignFightResult();
        if (user == null) {
            res.message = "用户未登录";
            return res;
        }
        if (count < 1 || count > 10) {
            res.message = "无效的购买数量: " + count;
            return res;
        }
        final ConfCampWarItem itemConf = findCampWarItemConf(gid);
        if (itemConf == null || !Boolean.TRUE.equals(itemConf.isSold)) {
            res.message = "不可购买的荒原对决道具: " + gid;
            return res;
        }
        synchronized (lockFor(user.getId())) {
            return runInCampWarTx(user.getId(), new CampWarTxBody() {
                @Override
                public CampaignFightResult execute(TransactionStatus txStatus) {
                    final AllianceIdentity myAlli = resolveUserAlliance(user);
                    final CampaignFightState s = loadOrInitCampaignFight(user, actId, myAlli, true);
                    final JSONObject entry = getItemBagEntry(s, gid);
                    final int prevCount = entry.getIntValue("c");
                    final int prevBought = entry.getIntValue("b");
                    boolean inGoldTier = Boolean.TRUE.equals(itemConf.isGold)
                            && itemConf.goldList != null
                            && prevBought < itemConf.goldList.size();
                    if (inGoldTier) {
                        if (count != 1) {
                            res.message = "金币档位道具仅支持单次购买";
                            res.state = s;
                            res.actId = s.actId;
                            res.myAlliance = myAlli;
                            return res;
                        }
                        int goldCost = itemConf.goldList.get(prevBought).intValue();
                        String chargeErr = executeCampWarChargedAction(
                                user,
                                goldCost,
                                "购买荒原对决道具",
                                txStatus,
                                new Runnable() {
                                    @Override
                                    public void run() {
                                        entry.put("c", prevCount + 1);
                                        entry.put("b", prevBought + 1);
                                        saveCampaignFight(s);
                                    }
                                },
                                new Runnable() {
                                    @Override
                                    public void run() {
                                        entry.put("c", prevCount);
                                        entry.put("b", prevBought);
                                    }
                                });
                        if (chargeErr != null) {
                            res.ok = false;
                            res.message = chargeErr;
                            res.state = s;
                            res.actId = s.actId;
                            res.myAlliance = myAlli;
                            return res;
                        }
                    } else {
                        long coinCostLong = calculateCampWarItemCoinPrice(itemConf, prevBought, count);
                        if (coinCostLong <= 0L || coinCostLong > Integer.MAX_VALUE) {
                            res.message = "荒原对决道具定价异常";
                            res.state = s;
                            res.actId = s.actId;
                            res.myAlliance = myAlli;
                            return res;
                        }
                        int coinCost = (int) coinCostLong;
                        int prevCoins = s.coins;
                        boolean paidByBagItem = consumeOwnedItem(user, ITEM_CF_COIN, coinCost);
                        if (!paidByBagItem) {
                            if (s.coins < coinCost) {
                                res.message = "荒原对决战术币不足（需要 " + coinCost + "）";
                                res.state = s;
                                res.actId = s.actId;
                                res.myAlliance = myAlli;
                                return res;
                            }
                            s.coins -= coinCost;
                        }
                        try {
                            entry.put("c", prevCount + count);
                            entry.put("b", prevBought + count);
                            saveCampaignFight(s);
                        } catch (Throwable t) {
                            if (txStatus != null) {
                                txStatus.setRollbackOnly();
                            } else if (paidByBagItem) {
                                try {
                                    RewardService.getInstance().giveReward(user, ITEM_CF_COIN, coinCost);
                                } catch (Throwable ignored) {
                                }
                            }
                            s.coins = prevCoins;
                            entry.put("c", prevCount);
                            entry.put("b", prevBought);
                            res.ok = false;
                            res.message = "购买荒原对决道具保存失败，已回滚扣费";
                            res.state = s;
                            res.actId = s.actId;
                            res.myAlliance = myAlli;
                            return res;
                        }
                    }
                    res.ok = true;
                    res.message = "ok";
                    res.actId = s.actId;
                    res.state = s;
                    res.myAlliance = myAlli;
                    res.updatedItems.add(buildSingleCampWarItemState(s, gid));
                    return res;
                }
            });
        }
    }

    public CampaignFightResult useCampaignFightItem(final UserInfo user, final long actId, final boolean useMojo,
                                                    final int gid, final int count, final int targetNodeId) {
        final CampaignFightResult res = new CampaignFightResult();
        if (user == null) {
            res.message = "用户未登录";
            return res;
        }
        if (count < 1 || count > 20) {
            res.message = "无效的道具使用数量: " + count;
            return res;
        }
        final ConfCampWarItem itemConf = findCampWarItemConf(gid);
        if (itemConf == null) {
            res.message = "无效的荒原对决道具: " + gid;
            return res;
        }
        synchronized (lockFor(user.getId())) {
            return runInCampWarTx(user.getId(), new CampWarTxBody() {
                @Override
                public CampaignFightResult execute(TransactionStatus txStatus) {
                    final AllianceIdentity myAlli = resolveUserAlliance(user);
                    final CampaignFightState s = loadOrInitCampaignFight(user, actId, myAlli, true);
                    final JSONObject entry = getItemBagEntry(s, gid);
                    final int prevCount = entry.getIntValue("c");
                    final int prevBought = entry.getIntValue("b");
                    final int prevUsed = entry.getIntValue("u");
                    int useLimit = (itemConf.useLimit != null && itemConf.useLimit.intValue() > 0)
                            ? itemConf.useLimit.intValue() : 999;
                    if (prevUsed + count > useLimit) {
                        res.message = "超过单场道具使用上限（上限 " + useLimit + "）";
                        res.state = s;
                        res.actId = s.actId;
                        res.myAlliance = myAlli;
                        return res;
                    }
                    final int needBuy = Math.max(0, count - prevCount);
                    if (needBuy > 0 && !Boolean.TRUE.equals(itemConf.isSold)) {
                        res.message = "道具库存不足且不可购买";
                        res.state = s;
                        res.actId = s.actId;
                        res.myAlliance = myAlli;
                        return res;
                    }

                    // Snapshot mutable battle state for rollback on persistence failure
                    final int prevCoins = s.coins;
                    final int prevFromNodeId = s.fromNodeId;
                    final int prevCurNodeId = s.curNodeId;
                    final int prevTroopState = s.troopState;
                    final long prevTroopMarchEndTime = s.troopMarchEndTime;
                    final List<Integer> prevTroopItems = new ArrayList<Integer>(s.troopItems);
                    final String prevNodesJson = (s.nodesState != null) ? s.nodesState.toJSONString() : "[]";
                    final int prevItemScore = s.itemScore;
                    final int prevBattleScore = s.battleScore;
                    final int prevTotalScore = s.totalScore;
                    final int prevBpScore = s.bpScore;
                    final long now = currentTimeSec();

                    final Runnable applyItemEffectsAndSave = new Runnable() {
                        @Override
                        public void run() {
                            entry.put("c", Math.max(0, prevCount - count));
                            if (needBuy > 0) {
                                entry.put("b", prevBought + needBuy);
                            }
                            entry.put("u", prevUsed + count);
                            if ((gid == CF_ITEM_REINFORCE || gid == CF_ITEM_DESTRUCTION)
                                    && targetNodeId >= 1 && targetNodeId <= CF_NODE_COUNT) {
                                JSONObject nodeObj = s.nodesState.getJSONObject(targetNodeId - 1);
                                if (nodeObj != null) {
                                    JSONArray buffs = nodeObj.getJSONArray("buffs");
                                    if (buffs == null) {
                                        buffs = new JSONArray();
                                        nodeObj.put("buffs", buffs);
                                    }
                                    buffs.add(Long.valueOf(gid));
                                    buffs.add(Long.valueOf(now + CF_ITEM_BUFF_DURATION_SEC));
                                }
                            } else if (gid == CF_ITEM_AIRBORNE && targetNodeId >= 1 && targetNodeId <= CF_NODE_COUNT) {
                                s.fromNodeId = s.curNodeId;
                                s.curNodeId = targetNodeId;
                                s.troopState = 2;
                                s.troopMarchEndTime = 0L;
                            } else if (gid == CF_ITEM_EXPANSION || gid == CF_ITEM_PRISM || gid == CF_ITEM_WHALE) {
                                if (!s.troopItems.contains(Integer.valueOf(gid))) {
                                    s.troopItems.add(Integer.valueOf(gid));
                                }
                            }
                            int addPoints = getCampWarItemAddPoints(gid) * count;
                            s.itemScore += addPoints;
                            s.battleScore += addPoints;
                            s.totalScore += addPoints;
                            s.bpScore += 20 * count;
                            saveCampaignFight(s);
                        }
                    };
                    final Runnable restoreAll = new Runnable() {
                        @Override
                        public void run() {
                            s.coins = prevCoins;
                            entry.put("c", prevCount);
                            entry.put("b", prevBought);
                            entry.put("u", prevUsed);
                            s.fromNodeId = prevFromNodeId;
                            s.curNodeId = prevCurNodeId;
                            s.troopState = prevTroopState;
                            s.troopMarchEndTime = prevTroopMarchEndTime;
                            s.troopItems = new ArrayList<Integer>(prevTroopItems);
                            s.nodesState = JSON.parseArray(prevNodesJson);
                            s.itemScore = prevItemScore;
                            s.battleScore = prevBattleScore;
                            s.totalScore = prevTotalScore;
                            s.bpScore = prevBpScore;
                        }
                    };

                    if (needBuy == 0) {
                        try {
                            applyItemEffectsAndSave.run();
                        } catch (Throwable t) {
                            if (txStatus != null) {
                                txStatus.setRollbackOnly();
                            }
                            restoreAll.run();
                            res.ok = false;
                            res.message = "使用荒原对决道具保存失败";
                            res.state = s;
                            res.actId = s.actId;
                            res.myAlliance = myAlli;
                            return res;
                        }
                    } else {
                        boolean inGoldTier = Boolean.TRUE.equals(itemConf.isGold)
                                && itemConf.goldList != null
                                && prevBought < itemConf.goldList.size();
                        if (inGoldTier) {
                            if (!useMojo || needBuy != 1) {
                                res.message = "金币档位道具需开启金币直购且单次使用";
                                res.state = s;
                                res.actId = s.actId;
                                res.myAlliance = myAlli;
                                return res;
                            }
                            int goldCost = itemConf.goldList.get(prevBought).intValue();
                            String chargeErr = executeCampWarChargedAction(
                                    user,
                                    goldCost,
                                    "使用荒原对决道具",
                                    txStatus,
                                    applyItemEffectsAndSave,
                                    restoreAll);
                            if (chargeErr != null) {
                                res.ok = false;
                                res.message = chargeErr;
                                res.state = s;
                                res.actId = s.actId;
                                res.myAlliance = myAlli;
                                return res;
                            }
                        } else {
                            long coinCostLong = calculateCampWarItemCoinPrice(itemConf, prevBought, needBuy);
                            if (coinCostLong <= 0L || coinCostLong > Integer.MAX_VALUE) {
                                res.message = "荒原对决道具定价异常";
                                res.state = s;
                                res.actId = s.actId;
                                res.myAlliance = myAlli;
                                return res;
                            }
                            int coinCost = (int) coinCostLong;
                            boolean paidByBagItem = consumeOwnedItem(user, ITEM_CF_COIN, coinCost);
                            if (!paidByBagItem) {
                                if (s.coins < coinCost) {
                                    res.message = "道具库存与战术币均不足（需要 " + coinCost + " 战术币）";
                                    res.state = s;
                                    res.actId = s.actId;
                                    res.myAlliance = myAlli;
                                    return res;
                                }
                                s.coins -= coinCost;
                            }
                            try {
                                applyItemEffectsAndSave.run();
                            } catch (Throwable t) {
                                if (txStatus != null) {
                                    txStatus.setRollbackOnly();
                                } else if (paidByBagItem) {
                                    try {
                                        RewardService.getInstance().giveReward(user, ITEM_CF_COIN, coinCost);
                                    } catch (Throwable ignored) {
                                    }
                                }
                                restoreAll.run();
                                res.ok = false;
                                res.message = "使用荒原对决道具保存失败，已回滚扣费";
                                res.state = s;
                                res.actId = s.actId;
                                res.myAlliance = myAlli;
                                return res;
                            }
                        }
                    }

                    res.ok = true;
                    res.message = "ok";
                    res.actId = s.actId;
                    res.state = s;
                    res.myAlliance = myAlli;
                    res.updatedItems.add(buildSingleCampWarItemState(s, gid));
                    return res;
                }
            });
        }
    }

    public CampaignFightResult doCampaignFightInspire(UserInfo user, long actId) {
        CampaignFightResult res = new CampaignFightResult();
        if (user == null) {
            res.message = "用户未登录";
            return res;
        }
        synchronized (lockFor(user.getId())) {
            AllianceIdentity myAlli = resolveUserAlliance(user);
            CampaignFightState s = loadOrInitCampaignFight(user, actId, myAlli);
            if (s.inspireCount >= CF_MAX_INSPIRE) {
                res.ok = true;
                res.message = "鼓舞已满级";
                res.actId = s.actId;
                res.state = s;
                res.myAlliance = myAlli;
                return res;
            }
            int prevCount = s.inspireCount;
            int cost = getNextCampWarInspireCost(prevCount);
            if (!consumeOwnedItem(user, ITEM_CF_COIN, cost)) {
                if (s.coins >= cost) {
                    s.coins -= cost;
                } else {
                    String err = payMojo(user, cost, "荒原对决鼓舞");
                    if (err != null) {
                        res.message = err;
                        res.state = s;
                        res.actId = s.actId;
                        return res;
                    }
                }
            }
            s.inspireCount++;
            int gain = getNextCampWarInspireHonor(prevCount);
            s.inspireScore += gain;
            s.battleScore += gain;
            s.totalScore += gain;
            s.bpScore += 30;
            String uName = (user.getName() != null && !user.getName().isEmpty())
                    ? user.getName().replace(",", "_") : ("Commander#" + user.getId());
            String entry = uName + "," + cost;
            s.inspireRecord = (s.inspireRecord == null || s.inspireRecord.isEmpty())
                    ? entry : (s.inspireRecord + "," + entry);
            if (s.inspireRecord.length() > 1800) {
                s.inspireRecord = s.inspireRecord.substring(s.inspireRecord.length() - 1200);
            }
            saveCampaignFight(s);
            res.ok = true;
            res.message = "ok";
            res.actId = s.actId;
            res.state = s;
            res.myAlliance = myAlli;
            return res;
        }
    }

    public CampaignFightResult healCampaignFightHospital(UserInfo user, long actId, List<Integer> soldiers,
                                                         boolean directComplete, boolean useMojo) {
        CampaignFightResult res = new CampaignFightResult();
        if (user == null) {
            res.message = "用户未登录";
            return res;
        }
        synchronized (lockFor(user.getId())) {
            AllianceIdentity myAlli = resolveUserAlliance(user);
            CampaignFightState s = loadOrInitCampaignFight(user, actId, myAlli);
            Map<Integer, Integer> toHeal = flatListToSoldierMap(soldiers);
            if (toHeal.isEmpty()) {
                toHeal = new LinkedHashMap<Integer, Integer>(s.wounded);
            }
            if (directComplete || useMojo) {
                for (Map.Entry<Integer, Integer> e : toHeal.entrySet()) {
                    int gid = e.getKey().intValue();
                    int haveW = s.wounded.containsKey(gid) ? s.wounded.get(gid).intValue() : 0;
                    int take = Math.min(haveW, e.getValue().intValue());
                    if (take > 0) {
                        if (haveW - take > 0) s.wounded.put(Integer.valueOf(gid), Integer.valueOf(haveW - take));
                        else s.wounded.remove(Integer.valueOf(gid));
                        int prev = s.curSoldiers.containsKey(gid) ? s.curSoldiers.get(gid).intValue() : 0;
                        s.curSoldiers.put(Integer.valueOf(gid), Integer.valueOf(prev + take));
                    }
                }
                s.treatEndTime = 0L;
            } else {
                int totalMoving = 0;
                for (Map.Entry<Integer, Integer> e : toHeal.entrySet()) {
                    int gid = e.getKey().intValue();
                    int haveW = s.wounded.containsKey(gid) ? s.wounded.get(gid).intValue() : 0;
                    int take = Math.min(haveW, e.getValue().intValue());
                    if (take > 0) {
                        if (haveW - take > 0) s.wounded.put(Integer.valueOf(gid), Integer.valueOf(haveW - take));
                        else s.wounded.remove(Integer.valueOf(gid));
                        int prevT = s.treating.containsKey(gid) ? s.treating.get(gid).intValue() : 0;
                        s.treating.put(Integer.valueOf(gid), Integer.valueOf(prevT + take));
                        totalMoving += take;
                    }
                }
                if (totalMoving > 0) {
                    s.treatEndTime = nowSec() + Math.max(30L, Math.min(600L, totalMoving));
                }
            }
            saveCampaignFight(s);
            res.ok = true;
            res.message = "ok";
            res.actId = s.actId;
            res.state = s;
            res.myAlliance = myAlli;
            return res;
        }
    }

    public CampaignFightResult harvestOrSpeedUpCampHospital(UserInfo user, long actId, boolean forceComplete) {
        CampaignFightResult res = new CampaignFightResult();
        if (user == null) {
            res.message = "用户未登录";
            return res;
        }
        synchronized (lockFor(user.getId())) {
            AllianceIdentity myAlli = resolveUserAlliance(user);
            CampaignFightState s = loadOrInitCampaignFight(user, actId, myAlli);
            if (forceComplete || s.treatEndTime <= nowSec()) {
                for (Map.Entry<Integer, Integer> e : s.treating.entrySet()) {
                    int gid = e.getKey().intValue();
                    int cnt = e.getValue().intValue();
                    if (cnt > 0) {
                        int prev = s.curSoldiers.containsKey(gid) ? s.curSoldiers.get(gid).intValue() : 0;
                        s.curSoldiers.put(Integer.valueOf(gid), Integer.valueOf(prev + cnt));
                    }
                }
                s.treating.clear();
                s.treatEndTime = 0L;
                saveCampaignFight(s);
            }
            res.ok = true;
            res.message = "ok";
            res.actId = s.actId;
            res.state = s;
            res.myAlliance = myAlli;
            return res;
        }
    }

    public CampaignFightResult claimCampaignFightStage(UserInfo user, long actId, int goalScore) {
        CampaignFightResult res = new CampaignFightResult();
        if (user == null) {
            res.message = "用户未登录";
            return res;
        }
        synchronized (lockFor(user.getId())) {
            AllianceIdentity myAlli = resolveUserAlliance(user);
            CampaignFightState s = loadOrInitCampaignFight(user, actId, myAlli);
            List<ViewCampWarStageGoal> goals = buildCampWarStageGoals(s);
            List<Reward> granted = new ArrayList<Reward>();
            for (int i = 0; i < CF_STAGE_GOALS.length; i++) {
                if (CF_STAGE_GOALS[i] == goalScore || (goalScore <= 0 && goals.get(i).status.intValue() == 1)) {
                    if (s.battleScore >= CF_STAGE_GOALS[i] && (s.stageClaimedMask & (1 << i)) == 0) {
                        s.stageClaimedMask |= (1 << i);
                        granted.addAll(goals.get(i).rewards);
                    }
                    if (goalScore > 0) break;
                }
            }
            if (!granted.isEmpty()) {
                safeGiveRewards(user, granted);
                saveCampaignFight(s);
            }
            res.ok = true;
            res.message = "ok";
            res.actId = s.actId;
            res.state = s;
            res.grantedRewards = granted;
            res.myAlliance = myAlli;
            return res;
        }
    }

    public CampaignFightResult claimCampaignFightPayScore(UserInfo user, long actId, int stageId) {
        CampaignFightResult res = new CampaignFightResult();
        if (user == null) {
            res.message = "用户未登录";
            return res;
        }
        synchronized (lockFor(user.getId())) {
            AllianceIdentity myAlli = resolveUserAlliance(user);
            CampaignFightState s = loadOrInitCampaignFight(user, actId, myAlli);
            List<ViewCampWarPayStage> stages = buildCampWarPayStages(s);
            List<Reward> granted = new ArrayList<Reward>();
            int idx = stageId - 1;
            if (idx >= 0 && idx < CF_PAY_TARGETS.length) {
                if (s.payScore >= CF_PAY_TARGETS[idx] && (s.payClaimedMask & (1 << idx)) == 0) {
                    s.payClaimedMask |= (1 << idx);
                    granted.addAll(stages.get(idx).rewards);
                    safeGiveRewards(user, granted);
                    saveCampaignFight(s);
                }
            }
            res.ok = true;
            res.message = "ok";
            res.actId = s.actId;
            res.state = s;
            res.grantedRewards = granted;
            res.myAlliance = myAlli;
            return res;
        }
    }

    public CampaignFightResult claimCampaignFightUserBp(UserInfo user, long actId) {
        CampaignFightResult res = new CampaignFightResult();
        if (user == null) {
            res.message = "用户未登录";
            return res;
        }
        synchronized (lockFor(user.getId())) {
            AllianceIdentity myAlli = resolveUserAlliance(user);
            CampaignFightState s = loadOrInitCampaignFight(user, actId, myAlli);
            List<ViewCampWarBpItem> items = buildCampWarBpItems(s);
            List<Reward> granted = new ArrayList<Reward>();
            for (int lv = 1; lv <= items.size(); lv++) {
                ViewCampWarBpItem it = items.get(lv - 1);
                long bit = 1L << (lv - 1);
                if (it.freeState.intValue() == 1) {
                    s.bpClaimedFreeMask |= bit;
                    granted.addAll(it.freeRewards);
                }
                if (it.p1State.intValue() == 1) {
                    s.bpClaimedP1Mask |= bit;
                    granted.addAll(it.p1Rewards);
                }
                if (it.p2State.intValue() == 1) {
                    s.bpClaimedP2Mask |= bit;
                    granted.addAll(it.p2Rewards);
                }
            }
            if (!granted.isEmpty()) {
                safeGiveRewards(user, granted);
                saveCampaignFight(s);
            }
            res.ok = true;
            res.message = "ok";
            res.actId = s.actId;
            res.state = s;
            res.grantedRewards = granted;
            res.myAlliance = myAlli;
            return res;
        }
    }

    /**
     * 与前端 DD_MB_CF_BpPayScore:Refresh (dd_mb_cf_bppayscore.txt:41-42) 完全同源的战令买分扣费公式:
     *   totalScore = itemData[selectLevel].scoreNeed - curScore
     *   costGold   = scorePrice * totalScore  (scorePrice == cw_bp_sp == CF_BP_SCORE_PRICE == 40)
     */
    public long calculateCampWarBpBuyScoreCost(int currentScore, int targetLevel) {
        if (targetLevel < 1 || targetLevel > CF_BP_LEVEL_COUNT) {
            return -1L;
        }
        int targetScoreNeed = targetLevel * CF_BP_SCORE_STEP;
        int needScore = targetScoreNeed - currentScore;
        if (needScore <= 0) {
            return -1L;
        }
        return (long) needScore * (long) CF_BP_SCORE_PRICE;
    }

    public CampaignFightResult buyCampaignFightBpScore(final UserInfo user, final long actId, final int targetLevel) {
        final CampaignFightResult res = new CampaignFightResult();
        if (user == null) {
            res.message = "用户未登录";
            return res;
        }
        if (targetLevel < 1 || targetLevel > CF_BP_LEVEL_COUNT) {
            res.message = "无效的战令目标等级: " + targetLevel;
            return res;
        }
        synchronized (lockFor(user.getId())) {
            return runInCampWarTx(user.getId(), new CampWarTxBody() {
                @Override
                public CampaignFightResult execute(TransactionStatus txStatus) {
                    final AllianceIdentity myAlli = resolveUserAlliance(user);
                    final CampaignFightState s = loadOrInitCampaignFight(user, actId, myAlli, true);
                    int curLv = Math.min(CF_BP_LEVEL_COUNT, Math.max(0, s.bpScore) / CF_BP_SCORE_STEP);
                    if (curLv >= CF_BP_LEVEL_COUNT) {
                        res.message = "战令已满级";
                        res.state = s;
                        res.actId = s.actId;
                        res.myAlliance = myAlli;
                        return res;
                    }
                    if (targetLevel <= curLv) {
                        res.message = "目标战令等级必须高于当前等级（当前 Lv." + curLv + "，请求 Lv." + targetLevel + "）";
                        res.state = s;
                        res.actId = s.actId;
                        res.myAlliance = myAlli;
                        return res;
                    }
                    final int targetScoreNeed = targetLevel * CF_BP_SCORE_STEP;
                    long costLong = calculateCampWarBpBuyScoreCost(s.bpScore, targetLevel);
                    if (costLong <= 0L || costLong > Integer.MAX_VALUE) {
                        res.message = "战令买分计算异常";
                        res.state = s;
                        res.actId = s.actId;
                        res.myAlliance = myAlli;
                        return res;
                    }
                    final int mojoCost = (int) costLong;
                    final int prevBpScore = s.bpScore;
                    String chargeErr = executeCampWarChargedAction(
                            user,
                            mojoCost,
                            "购买荒原对决战令等级",
                            txStatus,
                            new Runnable() {
                                @Override
                                public void run() {
                                    s.bpScore = targetScoreNeed;
                                    saveCampaignFight(s);
                                }
                            },
                            new Runnable() {
                                @Override
                                public void run() {
                                    s.bpScore = prevBpScore;
                                }
                            });
                    if (chargeErr != null) {
                        res.ok = false;
                        res.message = chargeErr;
                        res.state = s;
                        res.actId = s.actId;
                        res.myAlliance = myAlli;
                        return res;
                    }
                    res.ok = true;
                    res.message = "ok";
                    res.actId = s.actId;
                    res.state = s;
                    res.myAlliance = myAlli;
                    return res;
                }
            });
        }
    }

    public CampaignFightResult clearCampaignFightTip(UserInfo user, long actId) {
        CampaignFightResult res = new CampaignFightResult();
        if (user == null) {
            res.message = "用户未登录";
            return res;
        }
        synchronized (lockFor(user.getId())) {
            AllianceIdentity myAlli = resolveUserAlliance(user);
            CampaignFightState s = loadOrInitCampaignFight(user, actId, myAlli);
            s.allocateTip = false;
            saveCampaignFight(s);
            res.ok = true;
            res.message = "ok";
            res.actId = s.actId;
            res.state = s;
            res.myAlliance = myAlli;
            return res;
        }
    }

    public CampaignFightResult endCampaignFight(UserInfo user, long actId) {
        CampaignFightResult res = new CampaignFightResult();
        if (user == null) {
            res.message = "用户未登录";
            return res;
        }
        synchronized (lockFor(user.getId())) {
            AllianceIdentity myAlli = resolveUserAlliance(user);
            CampaignFightState s = loadOrInitCampaignFight(user, actId, myAlli);
            int beforeScore = Math.max(0, s.totalScore - 400);
            s.inBattlefield = false;
            saveCampaignFight(s);
            res.ok = true;
            res.message = "ok";
            res.actId = s.actId;
            res.state = s;
            res.myAlliance = myAlli;
            res.endAllianceResult = 1;
            res.endPersonRank = 1;
            res.endPersonBeforeScore = beforeScore;
            return res;
        }
    }

    public ViewCampWarUserRankBox buildCampWarUserRankBox(UserInfo user, CampaignFightState s, AllianceIdentity myAlli) {
        ViewCampWarUserRankBox box = new ViewCampWarUserRankBox();
        ViewWave53AUser selfU = buildWave53AUser(
                user.getId(), user.getName(), myAlli.serverId, myAlli.allianceId,
                myAlli.shortName, myAlli.name, myAlli.flag, 6800000, 1, s.battleScore, s.totalScore);
        box.rankList.add(selfU);
        int[] scores = new int[] { 2100, 1780, 1420, 1150, 920, 680, 450 };
        for (int i = 0; i < scores.length; i++) {
            int srv = (i % 2 == 0) ? myAlli.serverId : (myAlli.serverId == 1 ? 2 : 1);
            long aid = (i % 2 == 0) ? myAlli.allianceId : CF_SIM_ALLI_IDS[0];
            String sn = (i % 2 == 0) ? myAlli.shortName : CF_SIM_ALLI_SHORTS[0];
            String fn = (i % 2 == 0) ? myAlli.name : CF_SIM_ALLI_NAMES[0];
            String fl = (i % 2 == 0) ? myAlli.flag : CF_SIM_ALLI_FLAGS[0];
            box.rankList.add(buildWave53AUser(
                    CF_SIM_UIDS[i], CF_SIM_USER_NAMES[i], srv, aid, sn, fn, fl,
                    6400000 - i * 350000, i + 2, scores[i], scores[i] + 400L));
        }
        Collections.sort(box.rankList, new Comparator<ViewWave53AUser>() {
            @Override
            public int compare(ViewWave53AUser a, ViewWave53AUser b) {
                return Long.compare(b.commnRankScore.longValue(), a.commnRankScore.longValue());
            }
        });
        for (int i = 0; i < box.rankList.size(); i++) {
            box.rankList.get(i).commonRankIndex = Integer.valueOf(i + 1);
        }
        box.selfRank = selfU;
        return box;
    }

    public List<ViewWave53AAlliance> buildCampWarAlliRankList(CampaignFightState s, AllianceIdentity myAlli) {
        List<ViewWave53AAlliance> list = new ArrayList<ViewWave53AAlliance>();
        list.add(buildWave53AAlliance(
                myAlli.allianceId, myAlli.shortName, myAlli.name, myAlli.flag,
                myAlli.serverId, myAlli.power, myAlli.memberCount, 1, 18500L + s.battleScore, "Commander"));
        for (int i = 0; i < CF_SIM_ALLI_IDS.length; i++) {
            list.add(buildWave53AAlliance(
                    CF_SIM_ALLI_IDS[i], CF_SIM_ALLI_SHORTS[i], CF_SIM_ALLI_NAMES[i], CF_SIM_ALLI_FLAGS[i],
                    i + 2, 56000000L - i * 3000000L, 42 - i * 2, i + 2, 17500L - i * 1400L, CF_SIM_LEADERS[i]));
        }
        return list;
    }

    public List<ViewCampWarAllianceRecordItem> buildCampWarAllianceRecords(CampaignFightState s, AllianceIdentity myAlli) {
        List<ViewCampWarAllianceRecordItem> list = new ArrayList<ViewCampWarAllianceRecordItem>();
        long nowM = nowMs();
        for (int r = 1; r <= 3; r++) {
            ViewCampWarAllianceRecordItem rec = new ViewCampWarAllianceRecordItem();
            rec.season = Integer.valueOf(s.seasonId);
            rec.round = Integer.valueOf(r);
            rec.warId = Long.valueOf(3075100L + r);
            rec.startTime = Long.valueOf(nowM - (long) (4 - r) * 86400000L);
            boolean win = (r != 2);
            rec.atkAlliance = buildWave53AAlliance(
                    myAlli.allianceId, myAlli.shortName, myAlli.name, myAlli.flag,
                    myAlli.serverId, myAlli.power, myAlli.memberCount, win ? 1 : 0, 21500L - r * 800L, "Commander");
            int idx = (r - 1) % CF_SIM_ALLI_IDS.length;
            rec.defAlliance = buildWave53AAlliance(
                    CF_SIM_ALLI_IDS[idx], CF_SIM_ALLI_SHORTS[idx], CF_SIM_ALLI_NAMES[idx], CF_SIM_ALLI_FLAGS[idx],
                    idx + 2, 52000000L, 38, win ? 0 : 1, 18400L - r * 500L, CF_SIM_LEADERS[idx]);
            list.add(rec);
        }
        return list;
    }

    public List<ViewCampWarCampRecordEntry> buildCampWarCampRecords(CampaignFightState s, AllianceIdentity myAlli,
                                                                    int groupId, int campId) {
        List<ViewCampWarCampRecordEntry> list = new ArrayList<ViewCampWarCampRecordEntry>();
        ViewCampWarCampRecordEntry e0 = new ViewCampWarCampRecordEntry();
        e0.winCount = Integer.valueOf(4);
        e0.score = Long.valueOf(24500L + s.battleScore);
        e0.alliance = buildWave53AAlliance(
                myAlli.allianceId, myAlli.shortName, myAlli.name, myAlli.flag,
                myAlli.serverId, myAlli.power, myAlli.memberCount, 1, e0.score.longValue(), "Commander");
        list.add(e0);
        for (int i = 0; i < CF_SIM_ALLI_IDS.length; i++) {
            ViewCampWarCampRecordEntry e = new ViewCampWarCampRecordEntry();
            e.winCount = Integer.valueOf(Math.max(1, 4 - (i / 2)));
            e.score = Long.valueOf(22800L - i * 1600L + (long) groupId * 200L);
            e.alliance = buildWave53AAlliance(
                    CF_SIM_ALLI_IDS[i], CF_SIM_ALLI_SHORTS[i], CF_SIM_ALLI_NAMES[i], CF_SIM_ALLI_FLAGS[i],
                    (groupId - 1) * 10 + i + 2, 54000000L - i * 2500000L, 40 - i, i + 2, e.score.longValue(), CF_SIM_LEADERS[i]);
            list.add(e);
        }
        return list;
    }

    public Map<String, Object> packCampaignFight(CampaignFightResult r) {
        Map<String, Object> m = new LinkedHashMap<String, Object>();
        if (r == null) return m;
        m.put("ok", r.ok);
        m.put("message", r.message);
        m.put("actId", r.actId);
        m.put("grantedRewards", packRewards(r.grantedRewards));
        if (r.state != null) {
            CampaignFightState s = r.state;
            m.put("allianceId", s.allianceId);
            m.put("seasonId", s.seasonId);
            m.put("roundId", s.roundId);
            m.put("campId", s.campId);
            m.put("groupId", s.groupId);
            m.put("joined", s.joined);
            m.put("inBattlefield", s.inBattlefield);
            m.put("firstTimeChoose", s.firstTimeChoose);
            m.put("chooseTime1", s.chooseTime1);
            m.put("chooseTime2", s.chooseTime2);
            m.put("allocateTip", s.allocateTip);
            m.put("curNodeId", s.curNodeId);
            m.put("fromNodeId", s.fromNodeId);
            m.put("troopState", s.troopState);
            m.put("troopId", s.troopId);
            m.put("fighterId", s.fighterId);
            m.put("troopItems", new ArrayList<Integer>(s.troopItems));
            m.put("allSoldiersTotal", sumSoldierCount(s.allSoldiers));
            m.put("curSoldiersTotal", sumSoldierCount(s.curSoldiers));
            m.put("woundedTotal", sumSoldierCount(s.wounded));
            m.put("treatingTotal", sumSoldierCount(s.treating));
            m.put("treatEndTime", s.treatEndTime);
            m.put("coins", s.coins);
            m.put("inspireCount", s.inspireCount);
            m.put("itemScore", s.itemScore);
            m.put("killScore", s.killScore);
            m.put("inspireScore", s.inspireScore);
            m.put("totalScore", s.totalScore);
            m.put("battleScore", s.battleScore);
            m.put("stageClaimedMask", s.stageClaimedMask);
            m.put("payScore", s.payScore);
            m.put("payClaimedMask", s.payClaimedMask);
            m.put("bpStagePay", s.bpStagePay);
            m.put("bpScore", s.bpScore);
            m.put("bpClaimedFreeMask", s.bpClaimedFreeMask);
            m.put("bpClaimedP1Mask", s.bpClaimedP1Mask);
            m.put("bpClaimedP2Mask", s.bpClaimedP2Mask);
            m.put("backHomeCount", s.backHomeCount);
            m.put("stageRedDot", hasCampWarStageRedDot(s));
            m.put("payRedDot", hasCampWarPayRedDot(s));
            m.put("bpRedDot", hasCampWarBpRedDot(s));
            Map<String, Integer> itemCounts = new LinkedHashMap<String, Integer>();
            for (int gid : CF_ALL_ITEM_GIDS) {
                itemCounts.put(String.valueOf(gid), Integer.valueOf(getItemBagEntry(s, gid).getIntValue("c")));
            }
            m.put("itemBagCounts", itemCounts);
        }
        return m;
    }

    // =========================================================================
    // Static Conf Builders for Conf.java / ConfigManager.java
    //   A. WorldDuel: `dw_conf` -> getDuelWarConf()
    //   B. CampaignFight (10 fields): `camp_w_const`, `camp_w_n_c`, `cw_connects`,
    //      `camp_w_ulr`, `camp_w_kp`, `camp_w_item`, `cw_inspire`, `camp_w_bp`,
    //      `camp_w_node_lv`, `camp_w_stage`
    //      (Note: `sw_inspire_cost` already exists in Conf.java and is populated by ConfigManager)
    // =========================================================================

    /**
     * Static Conf builder for Conf.java field `dw_conf` (3087 WorldDuel: DuelWarConf + DuelWarBuffExtraConfigs).
     */
    public ConfDuelWar getDuelWarConf() {
        ConfDuelWar conf = new ConfDuelWar();

        // 1. bf_confs: 6 official GIDs x 4 levels = 24 entries; id 1..4 are lv 1..4 so dd_mb_wd_buffrate works!
        int id = 1;
        for (int gIdx = 0; gIdx < DW_BUFF_GIDS.length; gIdx++) {
            int gid = DW_BUFF_GIDS[gIdx];
            int effTarget = DW_BUFF_EFFECT_TARGETS[gIdx];
            int baseVal = DW_BUFF_BASE_VALUES[gIdx];
            String icon = DW_BUFF_ICONS[gIdx];
            for (int lv = 1; lv <= 4; lv++) {
                ConfDuelWarBuff b = new ConfDuelWarBuff();
                b.id = Integer.valueOf(id++);
                b.gid = Integer.valueOf(gid);
                b.level = Integer.valueOf(lv);
                b.icon = icon;
                b.effect = Arrays.asList(Integer.valueOf(effTarget), Integer.valueOf(baseVal * lv));
                b.pool0 = Integer.valueOf(lv == 1 ? 100 : 0);
                b.pool1 = Integer.valueOf(lv <= 2 ? 100 : 20);
                b.pool2 = Integer.valueOf(lv <= 3 ? 80 : 10);
                b.pool3 = Integer.valueOf(50);
                b.show = Integer.valueOf(DW_BUFF_SHOW_RATES[lv - 1]);
                conf.buffConfs.add(b);
            }
        }

        // 2. bfe_confs: 8 official extra affixes for DuelWarBuffExtraConfigs:FromMp(data.dw_conf.bfe_confs)
        for (int i = 0; i < DW_EXTRA_GIDS.length; i++) {
            ConfDuelWarBuffExtra ex = new ConfDuelWarBuffExtra();
            ex.gid = Integer.valueOf(DW_EXTRA_GIDS[i]);
            ex.isSkill = Integer.valueOf(DW_EXTRA_IS_SKILL[i]);
            ex.count = Integer.valueOf(3);
            if (DW_EXTRA_IS_SKILL[i] == 1) {
                ex.effect = Arrays.asList(Integer.valueOf(DW_EXTRA_VALS[i]));
                ex.effect1 = new ArrayList<Integer>();
            } else {
                ex.effect = new ArrayList<Integer>();
                ex.effect1 = Arrays.asList(Integer.valueOf(DW_EXTRA_EFF_GIDS[i]), Integer.valueOf(DW_EXTRA_VALS[i]));
            }
            ex.special = Integer.valueOf(DW_EXTRA_IS_SKILL[i]);
            ex.useLimit = Integer.valueOf(2);
            ex.weight = Integer.valueOf(125);
            ex.icon = DW_EXTRA_ICONS[i];
            ex.show = Integer.valueOf(1250);
            ex.order = Integer.valueOf(i + 1);
            conf.buffExtraConfs.add(ex);
        }

        // 3. co_confs: ConfDuelWarConstant
        ConfDuelWarConstant c = new ConfDuelWarConstant();
        c.armyLimit = Integer.valueOf(DW_ARMY_LIMIT);
        c.buffCost = Arrays.asList(
                Integer.valueOf(1), Integer.valueOf(0),
                Integer.valueOf(2), Integer.valueOf(20),
                Integer.valueOf(5), Integer.valueOf(40),
                Integer.valueOf(10), Integer.valueOf(60));
        c.bpGrid = Integer.valueOf(2);
        c.cityLevel = Arrays.asList(Integer.valueOf(1), Integer.valueOf(1));
        c.matchCoefficient = Arrays.asList(Integer.valueOf(100), Integer.valueOf(120), Integer.valueOf(150));
        c.finalAdd = Arrays.asList(
                Integer.valueOf(1), Integer.valueOf(300),
                Integer.valueOf(2), Integer.valueOf(250),
                Integer.valueOf(3), Integer.valueOf(200),
                Integer.valueOf(4), Integer.valueOf(150),
                Integer.valueOf(5), Integer.valueOf(100),
                Integer.valueOf(6), Integer.valueOf(50));
        c.winReward = Arrays.asList(
                new Reward(ITEM_RECRUIT_HIGH, 0, 3),
                new Reward(ITEM_TITAN_ALLOY, 0, 10),
                new Reward(ITEM_GOLD_MAGIC_BOX, 2, 2));
        c.loseReward = Arrays.asList(
                new Reward(ITEM_RECRUIT_NORMAL, 0, 3),
                new Reward(ITEM_RESOURCE_BOX, 1, 3),
                new Reward(ITEM_SPEEDUP_5M, 1, 5));
        c.maxGrid = Integer.valueOf(DW_MAX_GRID);
        c.pool2 = Integer.valueOf(3);
        c.pool3 = Integer.valueOf(6);
        c.pvpAdd = Integer.valueOf(200); // 20%
        c.pvpBye = Integer.valueOf(100);
        c.pveCost = Arrays.asList(Integer.valueOf(0), Integer.valueOf(50), Integer.valueOf(100), Integer.valueOf(200));
        c.pveGrid = Arrays.asList(Integer.valueOf(1), Integer.valueOf(2), Integer.valueOf(3));
        c.pveGridInherit = Arrays.asList(Integer.valueOf(3), Integer.valueOf(4), Integer.valueOf(5));
        c.pveRange = Integer.valueOf(5);
        c.pveRangeExtra = Integer.valueOf(2);
        c.pveRangeExtra2 = Integer.valueOf(2);
        c.pveScore = Arrays.asList(Integer.valueOf(200), Integer.valueOf(400), Integer.valueOf(600), Integer.valueOf(900), Integer.valueOf(1200));
        c.pveTime = Integer.valueOf(30); // 30 minutes before daily settlement
        c.secureExtra = Integer.valueOf(10);
        c.secureLvFour = Integer.valueOf(8);
        c.serverRewardThreshold = Integer.valueOf(500);
        c.systemSoldiers = Arrays.asList(
                Integer.valueOf(WARRIOR_BRAVE_LV1), Integer.valueOf(500),
                Integer.valueOf(WARRIOR_GUNNER_LV1), Integer.valueOf(500));
        c.secureThree1 = Arrays.asList(Integer.valueOf(5), Integer.valueOf(10));
        c.secureLvThree2 = Arrays.asList(Integer.valueOf(8), Integer.valueOf(15));
        c.duelPlayerCount = Integer.valueOf(20);
        c.zombieLimit = Integer.valueOf(DW_ZOMBIE_LIMIT);
        conf.constantConf = c;

        // 4. dr_confs: Daily score rewards
        for (int i = 0; i < DW_DAILY_SCORES.length; i++) {
            ConfDuelWarDailyReward dr = new ConfDuelWarDailyReward();
            dr.score = Integer.valueOf(DW_DAILY_SCORES[i]);
            dr.rewards = new ArrayList<Reward>(buildDailyTierRewards(i));
            conf.dailyRewardConfs.add(dr);
        }

        // 5. lv_confs: 5 PVE wave level configs
        for (int lv = 1; lv <= 5; lv++) {
            ConfDuelWarLevel dl = new ConfDuelWarLevel();
            dl.gid = Integer.valueOf(1000 + lv);
            dl.coeff = Integer.valueOf(100 + lv * 20);
            dl.effect = Arrays.asList(Integer.valueOf(50397254), Integer.valueOf(lv * 30));
            dl.freeBuff = Integer.valueOf(1);
            dl.freeGrid = Integer.valueOf(lv == 3 ? 1 : 0);
            dl.gap = Integer.valueOf(100);
            dl.scoreAdd = Integer.valueOf(lv * 100);
            dl.soldiers = Integer.valueOf(1000 * lv);
            conf.levelConfs.add(dl);
        }

        // 6. mo_confs: 5 monster templates
        for (int i = 1; i <= 5; i++) {
            ConfDuelWarMonster dm = new ConfDuelWarMonster();
            dm.gid = Integer.valueOf(2000 + i);
            dm.soldier = Arrays.asList(
                    Integer.valueOf(WARRIOR_BRAVE_LV1), Integer.valueOf(300 * i),
                    Integer.valueOf(WARRIOR_GUNNER_LV1), Integer.valueOf(300 * i));
            conf.monsterConfs.add(dm);
        }

        // 7. pa_r_confs: 6 cumulative recharge tiers
        for (int i = 0; i < DW_ACC_SCORES.length; i++) {
            ConfDuelWarPayReward pr = new ConfDuelWarPayReward();
            pr.index = Integer.valueOf(i + 1);
            pr.point = Integer.valueOf(DW_ACC_SCORES[i]);
            pr.unlock = Integer.valueOf(0);
            pr.rewards = Arrays.asList(
                    new Reward(ITEM_GOLD_MAGIC_BOX, Math.min(2, i / 2), 1 + i),
                    new Reward(ITEM_RECRUIT_HIGH, 0, 1 + i));
            conf.payRewardConfs.add(pr);
        }

        // 8. pe_r_confs: Personal rank rewards
        int[][] pRanks = new int[][] { { 1, 1 }, { 2, 2 }, { 3, 3 }, { 4, 10 }, { 11, 50 }, { 51, 200 } };
        for (int i = 0; i < pRanks.length; i++) {
            ConfDuelWarPersonalRank pr = new ConfDuelWarPersonalRank();
            pr.rankMin = Integer.valueOf(pRanks[i][0]);
            pr.rankMax = Integer.valueOf(pRanks[i][1]);
            int mult = Math.max(1, 6 - i);
            pr.rewards = Arrays.asList(
                    new Reward(ITEM_COLLECTION_HIGH, 0, mult),
                    new Reward(ITEM_TITAN_ALLOY, 0, mult * 5),
                    new Reward(ITEM_GOLD_MAGIC_BOX, Math.min(2, mult / 2), mult));
            conf.personalRankConfs.add(pr);
        }

        // 9. sr_confs: Server rank rewards (top 3 include specialReward 1..3 + valid buildingBuff Reward)
        int[][] sRanks = new int[][] { { 1, 1 }, { 2, 2 }, { 3, 3 }, { 4, 8 }, { 9, 16 }, { 17, 24 } };
        for (int i = 0; i < sRanks.length; i++) {
            ConfDuelWarServerRank sr = new ConfDuelWarServerRank();
            sr.rankMin = Integer.valueOf(sRanks[i][0]);
            sr.rankMax = Integer.valueOf(sRanks[i][1]);
            sr.specialReward = Integer.valueOf(i < 3 ? (i + 1) : 0);
            sr.buildingBuff = new Reward(ITEM_GOLD_MAGIC_BOX, Math.min(2, Math.max(0, 2 - i)), 1);
            int mult = Math.max(1, 6 - i);
            sr.reward = Arrays.asList(
                    new Reward(ITEM_RECRUIT_HIGH, 0, mult * 2),
                    new Reward(ITEM_TITAN_ALLOY, 0, mult * 4),
                    new Reward(ITEM_ORE_BOX, Math.min(6, mult), mult));
            conf.serverRankConfs.add(sr);
        }
        return conf;
    }

    /** 1. Conf.java field `camp_w_const` -> CFWarConfig:FromMp (100% aligned with official 1.3.885 camp_w_const.json) */
    public ConfCampWarConstant getCampWarConstantConf() {
        ConfCampWarConstant c = new ConfCampWarConstant();
        c.allianceRankLimit = Integer.valueOf(4);
        c.allianceRankLimit1 = Arrays.asList(Integer.valueOf(4), Integer.valueOf(2));
        c.kickAlliNum = Integer.valueOf(4);
        c.soliderMax = Integer.valueOf(2000000);
        c.queueNum = Integer.valueOf(1);
        c.marchSpeedRate = Arrays.asList(Double.valueOf(1.21), Double.valueOf(3.0));
        c.cureTimePercent = Integer.valueOf(70);
        c.spyPrice = Integer.valueOf(CF_SPY_PRICE);
        c.spyValidTime = Integer.valueOf(CF_SPY_DURATION_SEC);
        c.everyBattleDuration = Integer.valueOf(CF_FIGHT_TIME_LEN_MIN);
        c.npcAppearTime = Arrays.asList(Integer.valueOf(10), Integer.valueOf(20), Integer.valueOf(30), Integer.valueOf(40));
        c.iconShowTime = Integer.valueOf(60);
        c.joinLimitNum = Integer.valueOf(100);
        c.baseIds = Arrays.asList(Integer.valueOf(CF_SELF_BASE_NODE), Integer.valueOf(CF_ENEMY_BASE_NODE));
        // Left 7 (1..7) + Center 5 (8..12) = 12 nodes
        c.selfAreaIds = Arrays.asList(
                Integer.valueOf(1), Integer.valueOf(2), Integer.valueOf(3), Integer.valueOf(4),
                Integer.valueOf(5), Integer.valueOf(6), Integer.valueOf(7), Integer.valueOf(8),
                Integer.valueOf(9), Integer.valueOf(10), Integer.valueOf(11), Integer.valueOf(12));
        // Center 5 (8..12) + Right 7 (13..19) = 12 nodes
        c.enemyAreaIds = Arrays.asList(
                Integer.valueOf(8), Integer.valueOf(9), Integer.valueOf(10), Integer.valueOf(11),
                Integer.valueOf(12), Integer.valueOf(13), Integer.valueOf(14), Integer.valueOf(15),
                Integer.valueOf(16), Integer.valueOf(17), Integer.valueOf(18), Integer.valueOf(19));
        c.bpCost = Integer.valueOf(CF_BP_SCORE_PRICE);
        c.recallBackPrices = Arrays.asList(Integer.valueOf(CF_RECALL_BACK_PRICES[0]), Integer.valueOf(CF_RECALL_BACK_PRICES[1]));
        c.alliWinRwd = Arrays.asList(
                new Reward(67240142, 3, 1),
                new Reward(67436553, 0, 1),
                new Reward(67240022, 0, 6),
                new Reward(67240064, 0, 3));
        c.alliFailRwd = Arrays.asList(
                new Reward(67240142, 1, 1),
                new Reward(67436553, 0, 1),
                new Reward(67240064, 0, 5));
        c.teamWinRwd = Arrays.asList(
                new Reward(67174428, 0, 500),
                new Reward(67239980, 7, 1),
                new Reward(67239999, 1, 1),
                new Reward(67240064, 1, 2),
                new Reward(67240050, 1, 2));
        c.teamFailRwd = Arrays.asList(
                new Reward(67174428, 0, 300),
                new Reward(67239980, 6, 1),
                new Reward(67239999, 0, 1),
                new Reward(67240064, 1, 1),
                new Reward(67240050, 1, 1));
        c.bp1ShowRwd = Arrays.asList(
                new Reward(67240437, 0, 100),
                new Reward(67240179, 0, 5),
                new Reward(67239999, 1, 14),
                new Reward(67240050, 2, 19),
                new Reward(67240050, 3, 11),
                new Reward(67239999, 0, 3),
                new Reward(67240008, 1, 1),
                new Reward(67240013, 1, 1),
                new Reward(67240128, 0, 1),
                new Reward(67240389, 0, 4),
                new Reward(67240438, 0, 6),
                new Reward(67240233, 0, 2));
        c.bp2ShowRwd = Arrays.asList(
                new Reward(67240164, 0, 1),
                new Reward(67240165, 0, 1),
                new Reward(67240437, 0, 100),
                new Reward(67240389, 0, 6),
                new Reward(67240388, 0, 30),
                new Reward(67239999, 1, 21),
                new Reward(67240050, 2, 6),
                new Reward(67240050, 3, 22),
                new Reward(67240438, 0, 10),
                new Reward(67240177, 2, 2),
                new Reward(67240008, 2, 1),
                new Reward(67240013, 2, 1));
        return c;
    }

    /** 2. Conf.java field `camp_w_n_c` -> CFWarConfig:FromMapMp(camp_w_n_c, cw_connects) (official 1.3.885 camp_w_n_c.json) */
    public List<ConfCampWarNode> getCampWarNodeConfs() {
        List<ConfCampWarNode> list = new ArrayList<ConfCampWarNode>();
        for (String[] sp : CF_NODE_SPECS) {
            ConfCampWarNode n = new ConfCampWarNode();
            n.id = Integer.valueOf(Integer.parseInt(sp[0]));
            n.canAttack = Boolean.valueOf("1".equals(sp[1]));
            n.level = Integer.valueOf(Integer.parseInt(sp[2]));
            n.name = sp[3];
            n.coordinate = sp[4];
            n.type = null; // camp_w_n_c.json omits `t`
            list.add(n);
        }
        return list;
    }

    /** 3. Conf.java field `cw_connects` -> CFWarConfig:FromMapMp(camp_w_n_c, cw_connects) (official 1.3.885 cw_connects.json, 30 edges) */
    public List<ConfCampWarConnect> getCampWarConnectConfs() {
        List<ConfCampWarConnect> list = new ArrayList<ConfCampWarConnect>();
        for (int[] sp : CF_CONNECT_SPECS) {
            ConfCampWarConnect c = new ConfCampWarConnect();
            c.leftId = Integer.valueOf(sp[0]);
            c.rightId = Integer.valueOf(sp[1]);
            c.distance = Integer.valueOf(sp[2]);
            list.add(c);
        }
        return list;
    }

    private static ConfCampWarPeerage makePeerageTier(int rank, int br, int st, int minScore, int maxScore, Reward... rewards) {
        ConfCampWarPeerage p = new ConfCampWarPeerage();
        p.rank = Integer.valueOf(rank);
        p.bigRank = Integer.valueOf(br);
        p.star = Integer.valueOf(st);
        p.minScoreRange = Integer.valueOf(minScore);
        p.maxScoreRange = Integer.valueOf(maxScore);
        p.rewards = Arrays.asList(rewards);
        return p;
    }

    /** 4. Conf.java field `camp_w_ulr` -> CFWarConfig:FromMpPeerage (official 1.3.885 camp_w_ulr.json: 15 tiers, 61 rewards) */
    public List<ConfCampWarPeerage> getCampWarPeerageConfs() {
        List<ConfCampWarPeerage> list = new ArrayList<ConfCampWarPeerage>(15);
        list.add(makePeerageTier(15, 5, 3, 2250000, 999999999,
                new Reward(67240447, 0, 1), new Reward(67174428, 0, 3000), new Reward(67174448, 0, 15000),
                new Reward(67240228, 3, 1), new Reward(67240022, 3, 8)));
        list.add(makePeerageTier(14, 5, 2, 1912500, 2249999,
                new Reward(67240448, 0, 1), new Reward(67174428, 0, 2700), new Reward(67174448, 0, 13000),
                new Reward(67240228, 3, 1), new Reward(67240022, 3, 7)));
        list.add(makePeerageTier(13, 5, 1, 1687500, 1912499,
                new Reward(67240448, 0, 1), new Reward(67174428, 0, 2300), new Reward(67174448, 0, 11000),
                new Reward(67240228, 3, 1), new Reward(67240022, 3, 6)));
        list.add(makePeerageTier(12, 4, 3, 1462500, 1687499,
                new Reward(67174428, 0, 2000), new Reward(67174448, 0, 9000),
                new Reward(67240228, 2, 1), new Reward(67240022, 3, 5)));
        list.add(makePeerageTier(11, 4, 2, 1237500, 1462499,
                new Reward(67174428, 0, 1800), new Reward(67174448, 0, 8000),
                new Reward(67240228, 1, 1), new Reward(67240022, 3, 4)));
        list.add(makePeerageTier(10, 4, 1, 1125000, 1237499,
                new Reward(67174428, 0, 1600), new Reward(67174448, 0, 7000),
                new Reward(67240228, 1, 1), new Reward(67240022, 3, 3)));
        list.add(makePeerageTier(9, 3, 3, 1012500, 1124999,
                new Reward(67174428, 0, 1400), new Reward(67174448, 0, 5000),
                new Reward(67239999, 1, 10), new Reward(67240022, 2, 10)));
        list.add(makePeerageTier(8, 3, 2, 900000, 1012499,
                new Reward(67174428, 0, 1200), new Reward(67174448, 0, 4000),
                new Reward(67239999, 1, 8), new Reward(67240022, 2, 8)));
        list.add(makePeerageTier(7, 3, 1, 787500, 899999,
                new Reward(67174428, 0, 1000), new Reward(67174448, 0, 3000),
                new Reward(67239999, 1, 6), new Reward(67240022, 2, 6)));
        list.add(makePeerageTier(6, 2, 3, 675000, 787499,
                new Reward(67174428, 0, 800), new Reward(67174448, 0, 2000),
                new Reward(67239999, 1, 5), new Reward(67240022, 2, 5)));
        list.add(makePeerageTier(5, 2, 2, 540000, 674999,
                new Reward(67174428, 0, 700), new Reward(67174448, 0, 1500),
                new Reward(67239999, 1, 4), new Reward(67240022, 2, 4)));
        list.add(makePeerageTier(4, 2, 1, 405000, 539999,
                new Reward(67174428, 0, 600), new Reward(67174448, 0, 1000),
                new Reward(67239999, 1, 3), new Reward(67240022, 2, 3)));
        list.add(makePeerageTier(3, 1, 3, 270000, 404999,
                new Reward(67174428, 0, 500), new Reward(67174448, 0, 500),
                new Reward(67239999, 1, 2), new Reward(67240022, 1, 4)));
        list.add(makePeerageTier(2, 1, 2, 180000, 269999,
                new Reward(67174428, 0, 400), new Reward(67239999, 1, 1),
                new Reward(67240022, 1, 3)));
        list.add(makePeerageTier(1, 1, 1, 112500, 179999,
                new Reward(67174428, 0, 300), new Reward(67239999, 1, 1),
                new Reward(67240022, 1, 2)));
        return list;
    }

    /** 5. Conf.java field `camp_w_kp` -> CFWarConfig:FromMpKillConfigs (official 1.3.885 camp_w_kp.json: lv 0..12) */
    public List<ConfCampWarKillPoint> getCampWarKillPointConfs() {
        float[] scores = new float[] {
                0.001f, 0.001f, 0.002f, 0.003f, 0.003f, 0.004f, 0.004f,
                0.005f, 0.006f, 0.007f, 0.009f, 0.012f, 0.015f
        };
        List<ConfCampWarKillPoint> list = new ArrayList<ConfCampWarKillPoint>(scores.length);
        for (int lv = 0; lv < scores.length; lv++) {
            ConfCampWarKillPoint kp = new ConfCampWarKillPoint();
            kp.level = Integer.valueOf(lv);
            kp.score = Double.valueOf((double) scores[lv]);
            list.add(kp);
        }
        return list;
    }

    private static ConfCampWarItem makeCampWarItem(int gid, int q, List<Integer> p, int s, List<Integer> e,
                                                   int t, boolean gSold, List<Integer> gold, int m,
                                                   int addP, int ul, boolean sold) {
        ConfCampWarItem it = new ConfCampWarItem();
        it.gid = Integer.valueOf(gid);
        it.quality = Integer.valueOf(q);
        it.price = new ArrayList<Integer>(p);
        it.sort = Integer.valueOf(s);
        it.effects = (e != null) ? new ArrayList<Integer>(e) : null;
        it.effects1 = null; // camp_w_item.json omits `e1`
        it.type = Integer.valueOf(t);
        it.isGold = Boolean.valueOf(gSold);
        it.goldList = new ArrayList<Integer>(gold);
        it.duration = Integer.valueOf(m);
        it.addPoints = Integer.valueOf(addP);
        it.useLimit = Integer.valueOf(ul);
        it.isSold = Boolean.valueOf(sold);
        return it;
    }

    /** 6. Conf.java field `camp_w_item` -> CFWarConfig:FromItemConfigs & CFWarConfig:FromMpItems (official 1.3.885 camp_w_item.json) */
    public List<ConfCampWarItem> getCampWarItemConfs() {
        List<ConfCampWarItem> list = new ArrayList<ConfCampWarItem>(6);
        list.add(makeCampWarItem(CF_ITEM_EXPANSION, 3,
                Arrays.asList(Integer.valueOf(20), Integer.valueOf(25), Integer.valueOf(30), Integer.valueOf(35), Integer.valueOf(40)),
                30, Arrays.asList(Integer.valueOf(120000)), 2, true,
                Arrays.asList(Integer.valueOf(500)), 0, 2500, 999, true));
        list.add(makeCampWarItem(CF_ITEM_REINFORCE, 3,
                Arrays.asList(Integer.valueOf(60)),
                20, Arrays.asList(Integer.valueOf(100), Integer.valueOf(3)), 3, false,
                Collections.<Integer>emptyList(), 5, 6000, 15, true));
        list.add(makeCampWarItem(CF_ITEM_DESTRUCTION, 3,
                Arrays.asList(Integer.valueOf(60)),
                10, Arrays.asList(Integer.valueOf(100), Integer.valueOf(3)), 3, false,
                Collections.<Integer>emptyList(), 5, 6000, 15, true));
        list.add(makeCampWarItem(CF_ITEM_PRISM, 3,
                Arrays.asList(Integer.valueOf(30)),
                25, Arrays.asList(Integer.valueOf(3), Integer.valueOf(370)), 1, false,
                Collections.<Integer>emptyList(), 0, 3000, 999, true));
        list.add(makeCampWarItem(CF_ITEM_WHALE, 4,
                Arrays.asList(Integer.valueOf(180)),
                4, Arrays.asList(Integer.valueOf(2), Integer.valueOf(330)), 1, false,
                Collections.<Integer>emptyList(), 0, 18000, 999, true));
        list.add(makeCampWarItem(CF_ITEM_AIRBORNE, 3,
                Arrays.asList(Integer.valueOf(50)),
                8, null, 3, false,
                Collections.<Integer>emptyList(), 0, 5000, 40, true));
        return list;
    }

    /** 7. Conf.java field `cw_inspire` -> CFWarConfig:FromMpInspire (official 1.3.885 cw_inspire.json) */
    public List<ConfCampWarInspire> getCampWarInspireConfs() {
        ConfCampWarInspire i1 = new ConfCampWarInspire();
        i1.id = Integer.valueOf(1);
        i1.type = Integer.valueOf(0);
        i1.effects = Arrays.asList(Integer.valueOf(50462870));
        i1.levelValue = Integer.valueOf(6000);
        i1.text = "pubg_E_text17";

        ConfCampWarInspire i2 = new ConfCampWarInspire();
        i2.id = Integer.valueOf(2);
        i2.type = Integer.valueOf(0);
        i2.effects = Arrays.asList(
                Integer.valueOf(50397378), Integer.valueOf(50397380),
                Integer.valueOf(50397462), Integer.valueOf(50397463));
        i2.levelValue = Integer.valueOf(30);
        i2.text = "civilization_text6";
        return Arrays.asList(i1, i2);
    }

    /** 8. Conf.java field `camp_w_bp` -> CFWarConfig:FromMpBpTask (official 1.3.885 camp_w_bp.json) */
    public List<ConfCampWarBpTask> getCampWarBpTaskConfs() {
        List<ConfCampWarBpTask> list = new ArrayList<ConfCampWarBpTask>(3);
        int[][] tasks = new int[][] {
                // {id, t(target), s(score), l(scoreLimit)}
                { 1, 1,   CF_BP_TASK_AUTO_SCORE, 0 },
                { 2, 200, 1,                     CF_BP_TASK_PERSON_LIMIT },
                { 3, 20,  1,                     0 }
        };
        for (int[] sp : tasks) {
            ConfCampWarBpTask t = new ConfCampWarBpTask();
            t.id = Integer.valueOf(sp[0]);
            t.target = Integer.valueOf(sp[1]);
            t.score = Integer.valueOf(sp[2]);
            t.scoreLimit = Integer.valueOf(sp[3]);
            list.add(t);
        }
        return list;
    }

    /** 9. Conf.java field `camp_w_node_lv` -> CFWarConfig:FromMpNodeInfo (official 1.3.885 camp_w_node_lv.json: lv 1, 2, 3) */
    public List<ConfCampWarNodeLevel> getCampWarNodeLevelConfs() {
        List<ConfCampWarNodeLevel> list = new ArrayList<ConfCampWarNodeLevel>(3);
        ConfCampWarNodeLevel lv1 = new ConfCampWarNodeLevel();
        lv1.level = Integer.valueOf(1);
        lv1.timePoints = Integer.valueOf(10);
        lv1.firstPoints = Integer.valueOf(50);
        lv1.extraPoints = Integer.valueOf(0);
        lv1.soldiers = Arrays.asList(Integer.valueOf(1101), Integer.valueOf(1102));
        list.add(lv1);

        ConfCampWarNodeLevel lv2 = new ConfCampWarNodeLevel();
        lv2.level = Integer.valueOf(2);
        lv2.timePoints = Integer.valueOf(15);
        lv2.firstPoints = Integer.valueOf(75);
        lv2.extraPoints = Integer.valueOf(0);
        lv2.soldiers = Arrays.asList(Integer.valueOf(1101), Integer.valueOf(1101), Integer.valueOf(1102));
        list.add(lv2);

        ConfCampWarNodeLevel lv3 = new ConfCampWarNodeLevel();
        lv3.level = Integer.valueOf(3);
        lv3.timePoints = Integer.valueOf(20);
        lv3.firstPoints = Integer.valueOf(100);
        lv3.extraPoints = Integer.valueOf(1500);
        lv3.soldiers = Arrays.asList(Integer.valueOf(1105), Integer.valueOf(1103), Integer.valueOf(1102), Integer.valueOf(1102));
        list.add(lv3);
        return list;
    }

    /** 10. Conf.java field `camp_w_stage` -> CFWarConfig:FromMpBattleStage (official 1.3.885 camp_w_stage.json: 2 stages, 5+45=50m) */
    public List<ConfCampWarBattleStage> getCampWarBattleStageConfs() {
        List<ConfCampWarBattleStage> list = new ArrayList<ConfCampWarBattleStage>(2);
        int[][] specs = new int[][] {
                // {stage, o_lv, dur(min)}
                { 1, 0, 5 },
                { 2, 3, 45 }
        };
        for (int[] sp : specs) {
            ConfCampWarBattleStage st = new ConfCampWarBattleStage();
            st.stage = Integer.valueOf(sp[0]);
            st.openLevel = Integer.valueOf(sp[1]);
            st.duration = Integer.valueOf(sp[2]);
            list.add(st);
        }
        return list;
    }
}
