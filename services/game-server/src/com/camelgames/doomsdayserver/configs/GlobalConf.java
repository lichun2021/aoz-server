package com.camelgames.doomsdayserver.configs;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.DecorateBuilding;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.activity.dungeonexplorer.DungeonExplorerCellObject.RefreshBuffType;
import com.camelgames.doomsdayserver.configs.dungeonexplorer.DungeonExplorerZombieMonsterDamageRewardConf;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.activity.ActivityConfManager;
import com.camelgames.doomsdayserver.spacewar.SpaceWarTimeManager;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.RandomElementFactory;
import com.camelgames.tools.Time;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Range;
import com.google.common.collect.RangeMap;
import com.google.common.collect.TreeRangeMap;
import org.apache.commons.lang.StringUtils;
import org.msgpack.annotation.Message;

import java.text.SimpleDateFormat;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;

@Message
public class GlobalConf extends MessageBase {

    private List<Integer> attackAllianceBuildingSoldierPowerList = Lists.newArrayList();//攻击联盟建筑部队战力限制
    private List<Integer> attackAllianceBuildingCityLevels = Lists.newArrayList();//攻击联盟建筑部队战力限制
    private int maxCityLvNeedCheck = 20;
    private int miniGameTipsUnlock = 30000036; // 治疗士兵的那步引导
    int teleportCost;
    int recallCost;
    int shieldCost;
    int shieldTime;
    int initMojo;
    List<Integer> outCityOpenBlock = new ArrayList<Integer>();
    int constructFreeTime;
    int recruitWarriorBaseCount;
    int cureConsumPercent;
    int burningTime;
    int reduceCityDefence;
    int returnOfResources;
    int cureTimePercent;
    int defaultBuildQueue;
    int defaultMarchingQueue;
    int buildingHpRecoverSpeed = 5;
    int transportMarchSpeed = 5;
    List<Integer> initBuild = new ArrayList<Integer>();// gid,lv,position
    int allianceHelpCount = 10;
    int allianceHelpTime = 60;
    public static GlobalConf instance = new GlobalConf();
    private final Map<String, Row> rowMap = new HashMap<String, Row>();
    private final int crownMarchSpeed = 60;
    private int spyMarchSpeed;

    private int initTroopMax;
    private int allianceDonateProduceCD;
    private int allianceNotToDonateProduceCD;
    private int battlegroundSoliderGroupCount;
    private int troopSoliderTypeNum;
    private int transportRate;
    private int loginCodeErrNum = 6;

    private String initAllianceFlag; // 联盟旗帜初始值
    private int debuffAllianceBuildingDestroy;
    private int increaseFarmSpeedInAllianceTerritory;
    private int increaseWoundedRateInAllianceTerritory;
    private int createAllianceCost;
    private int allianceInitMemberCount;
    private int resToAllianceTechExp;
    private int resToAllianceDonate;
    private int attackNPCStamina; // 攻击NPC消耗体力
    private int staminaRecoverCD;
    private int initStamina; // 初始体力,最大体力
    private int mojoToAllianceExp;
    private int mojoToAllianceDonate;
    private int wallOutfireMojo;
    private int initRallyTroopCount;
    private int resourceToAllianceScore;
    private int mojoToAllianceScore;
    private int allianceFlagCount;
    private final int minUserEquipRank = 0; // 装备最小品质 , ConfUtil.getDataLevel(1)
    private final int maxUserEquipRank = 4; // 装备最大品质, ConfUtil.getDataLevel(5)
    private int loginChatMsgNum = 1; // 登录时下发消息数量
    private final int refreshChatMsgNum = 10; // 每次刷新下发消息数目
    private final int maxCommonRankInfoNum = 100; // 通用排行榜最大排名数量
    int wallBurnSpeed;
    int findNodeMinVipLevel;
    private float blacklandSpeedRate;
    private List<Integer> allianceRankInitSize = Lists.newArrayList();
    private List<Integer> allianceRankGrowSize = Lists.newArrayList();
    private int resourceNodeLifeTime;
    private int monsterNodeLifeTime;
    private List<Reward> allianceTerritoryBaseReward;
    private List<Float> allianceTerritoryRankCoefficient;
    private List<Integer> allianceDepotMinResource = Lists.newArrayList();
    private final Map<Integer, Integer> resChangeRateMap = Maps.newHashMap();
    private final Map<Integer, Integer> resLoadMap = Maps.newHashMap();

    private List<Reward> initResource = Lists.newArrayList();
    private List<Reward> initSolider = Lists.newArrayList();
    private List<Reward> initWoundSoldier = Lists.newArrayList();
    private List<Reward> initItem = Lists.newArrayList();
    private List<Reward> joinOrCreateAllianceReward = Lists.newArrayList();
    private List<Reward> joinOrCreateAllianceReward1 = Lists.newArrayList();

    private int stoneMineUnlockLvl;
    private int ironMineUnlockLvl;
    private int attackRelicsCount;
    private int transportLimit;
    private int transportToMax;
    private int transportFromMax;
    private Map<Integer, Integer> equipRankWeight = Maps.newHashMap(); // 装备合成时各个品质所占的权重
    private final Map<Integer, Integer> decomposeEquipLevelMap = Maps.newHashMap();
    private final long noviceProtectTime = 3 * Time.Day; // 新手保护时间
    private int noviceProtectCityLevel = ConfUtil.getDataLevel(7); // 新手保护玩家主城等级
    private List<Reward> initUserCityBuff = Lists.newArrayList(); // 创建玩家时就会生效的城市增益buff

    // 欢迎邮件配置
    private final int welcomeMailCityLevel = ConfUtil.getDataLevel(2); // 当玩家主城达到2级时,发送欢迎邮件
    private int welcomeMail1TextID;
    private List<Reward> welcomeMail1Reward = Lists.newArrayList();
    private int welcomeMail2TextID;
    private List<Reward> welcomeMail2Reward = Lists.newArrayList();
    private int welcomeMail1TaiQiTextID;
    private List<Reward> welcomeMail1TaiQiReward = Lists.newArrayList();
    private int welcomeMail2TaiQiTextID;
    private List<Reward> welcomeMail2TaiQiReward = Lists.newArrayList();
    private int blacklandLimitLevel;
    private int changeAllianceNameCost;
    private int setFlagcost; // 修改联盟旗帜价格（单位：钻石）
    private int setCustomFlagCost = 500; // 上传自定义联盟旗帜bug
    private int initTaxRate = 50;

    private int systemNoticePlayCD;
    private int transferResourceLimit = 1000000;
    private int transferResourceLimitNoPaid = 2000000;
    private int marchTimeSpeedRatio = 30;
    private int transferServerLevelLimit = ConfUtil.getDataLevel(4);
    private int initAllianceDonateCD = (int) (4 * Time.Hour / 1000); // 新加入联盟时初始CD默认为4小时。
    private int portalGateCostMojo = 100;
    private int flagInitCostMojo = 100;
    private int flagAddCostMojo = 30;
    private int flagMaxCostMojo = 4000;
    private int flagMojoToScore = 5;
    private int allianceScoreOutfireRatio = 5; // 联盟灭火道具， 积分Mojo兑换比例
    private final int puppetLevelCount = 10; // 傀儡每次建造上限
    private final int puppetBuildingLevel = 9; // 傀儡每次建造建筑级别
    private final int maxWorshipAllianceFlagTime = 1;
    private int maxUserTagNum = 30;
    private int changeKingdomMemberCD = 4 * 3600; // 修改国王成员职位CD
    private int chaggeKingdomNameCD = 4 * 3600; // 修改国王名称CD
    private int changeKingdomResourceCD = 4 * 3600; // 修改王国资源CD
    private final float changeKingdomResourceProb = 1.5f; // 国王修改资源权重
    private final int allianceDonateTimes = 15;
    private final int allianceDonateResetMojo = 400;
    private final List<Integer> initBuild2 = Lists.newArrayList();// gid,lv,position

    private int kingdomWarAlliancePointUnit = 10;
    private int kingdomWarAlliancePointMax = 500;
    private int kingdomWarResourceUnit = 350;
    private int kingdomWarResourceMax = 1200000;
    private int viceCityWarAlliancePointUnit = 10;
    private int viceCityWarAlliancePointMax = 500;
    private int viceCityWarResourceUnit = 350;
    private int viceCityWarResourceMax = 1200000;
    private int maxTopicFollowNum = 30;
    private final int territoryNormalResourceSpeedAdd = 100;
    private int chatFrequency = 3;
    private int commentFrequency = 10;
    private int allianceChiefExpireDay = 3;
    private int allianceMemberExpireDay = 2;
    private int familyNum = 3;
    private final int maxAllianceRelationRequestNum = 5;
    private final float allyTaxRate = 0.5f;
    private List<Integer> rallyDurationList = Lists.newArrayList(1, 10, 30);
    private List<Integer> artifactBossRallyDurationList = Lists.newArrayList(3, 5, 10);
    private int maxReportTimes = 40;
    private long seaShopRefreshInterval = 8 * Time.Hour;
    private long seaShopRefreshInterval2 = 8 * Time.Hour;
    private long endlessShopRefreshInterval = 72 * Time.Hour;
    private final int seaShopMaxBuyItems = 8;
    private int changeKingdomNameMojo = 200;
    private int transferServerTime = 2 * 24 * 3600;
    private int maxReportAllianceTimes = 10;
    private int minMoveCityInTerritorySize = 500;
    private int puppetWoundRate = 500;
    private int alliancePortalGateBuildingTime = 8 * 3600;
    private int alliancePortalGateHpDownSpeed = 120;
    private int alliancePortalGateAttackDamage = 30;
    private List<Integer> seaShopResetMojo = Lists.newArrayList();
    private List<Integer> seaShopResetMojo2 = Lists.newArrayList();
    private final int maxAllianceDonateExp = 20;

    private int towerScore = 10;
    private int kingdomScore = 15;
    private int crownFightDuration = 3600;
    private int crownGuardDuration = 3600;
    private int viceCityWarDuration = 10800;

    private int viceCityScore = 5;
    private int viceCityScore2 = 10;
    private int viceCityScore3 = 20;

    private final int outfireAllianceBuildingLevel = ConfUtil.getDataLevel(10);
    private final int outfireAllianceBuildingCD = (int) (Time.Day / 1000);
    private final int allianceRelationRejectCD = (int) (24 * Time.Day / 1000);
    private int allianceBossStartTime = 7; // 联盟boss活动，开服后第几个大循环后

    private final int minAttackAllianceBuildingCityLevel = ConfUtil.getDataLevel(10);
    private int drawCityLevel = ConfUtil.getDataLevel(10);
    private int drawLuckResetMojo = 100;
    private String PropsExpireReward = "67174409,1000,500;67174403,1000,500;"; // 过期包裹随机奖励

    private final int drawLuckSize = 16;
    private final int drawDivineSize = 9;
    private int retreatAbleTime = 8; // 撤兵按钮几秒后生效
    private int allianceBossCd = 180;
    private int allianceBossAttackFlagDamage = 10;
    private int allianceBossTerritoryLimit = 500;
    private int allianceBossFlagMonsterTimeMin = 5 * 60 * 1000;
    private int allianceBossFlagMonsterTimeMax = 7 * 60 * 1000;
    private int redFarmUnlockLevel = ConfUtil.getDataLevel(9);
    private int redFarmProductionSpeedRate = 30;
    private int redFarmLevel1ProduceTime = 1 * 3600;
    private int redFarmLevel2ProduceTime = 5 * redFarmLevel1ProduceTime;
    private float allianceBossMarchRate = 2f;
    private int allianceBossIncreaseWave = -1;
    private int allianceBossIncreasePercentage = 0;
    private TreeMap<Integer, Integer> allianceBossIncreaseRateMap = new TreeMap<>();

    private List<Integer> allianceBossCloseDays = Lists.newArrayList();

    private int crossWarMinAlliancePower = 35000000;
    private int serverLoopOpenTimeNotTranslate = 3;
    private int bindChannelMojoReward = 200;
    private int bindChannelMojoReward2 = 200;
    private int eventMonsterCost = 10;
    private int remKillCost = 10;
    private int minChatLevel = ConfUtil.getDataLevel(8);
    private int minActivityChatLevel = ConfUtil.getDataLevel(10);
    private String worldChatCityLevel = "0,2,5;2,4,6;4,7,7;7,10,8;10,14,9;14,99999,10";
    private String mailChatCityLevel = "0,2,5;2,4,6;4,7,7;7,10,8;10,14,9;14,99999,10";
    private final RangeMap<Integer, Integer> worldChatCityLevelMap = TreeRangeMap.create();
    private final RangeMap<Integer, Integer> mailChatCityLevelMap = TreeRangeMap.create();

    private int crossWarTruceInterval = 12;

    private int firstCrossWarScore = 200;
    private int minDonateMojoLevel = ConfUtil.getDataLevel(10);
    private int maxChangeRelationTimes = 6;
    private int allianceBuildingBurnTimeRatio = 30; // 联盟建筑燃烧系数
    private int allianceBuildingMinBurnTime = 30; // 联盟建筑燃烧最小时间
    private int joinAlliBattleTime = 5;
    private int buildAllianceMajoCityCost = 2000;
    private int alliBattleOpenCondition = 12; // 默认开服后第N周开启盟战
    private int maxAlliBattleTimes = 1; // 每周先改成1场进攻1场防御
    private int finishAlliBattleTime = 30; // 盟战持续时间, 单位分钟
    private int allianceMemberJoinAlliBattleTimeLimit = 7 * 24 * 60 * 60; // 加入联盟一周后才可以参加盟战单位分钟
    private int maxAttackAlliBattleTimes = 2;// 进攻宣战的数量上限改成2场
    private int alliBattleLostRate = 1000;
    private int alliBattleWoundRate = 1000;
    private int alliBattleCureRate = 500; // 盟战中治疗消耗比正常治疗的比率(包括资源和时间), 千分比
    
    private float pveMarchtimeRate = 1.5f;

    private int alliBattleRewardRatio1 = 3000; // 盟战奖励系数1
    private int alliBattleRewardRatio2 = 50; // 盟战奖励系数2
    private int alliBattleMinCityLevel = ConfUtil.getDataLevel(12);

    private int alliRaidMinTerritory = 500; // 联盟副本开启最小领地面积
    private int alliRaidTimesPerWeek = 3; // 每周联盟副本开启次数
    private int alliRaidFinishTime = 30; // 单次副本持续时间（分钟)
    private int allianceMemberJoinAlliRaidTimeLimit = 1; // 加入联盟N天后才可以参加联盟副本,单位天
    private int alliRaidMinCityLevel = ConfUtil.getDataLevel(10); // 城堡等级达到$0才能参战
    private int alliRaidLostRate = 1000; // 联盟副本中损兵率
    private int alliRaidWoundRate = 1000; // 联盟副本中伤兵率
    private int alliRaidCureRate = 500; // 联盟副本中治疗消耗比正常治疗的比率（包括资源和时间）
    private double alliRaidPersonalScoreRatio1 = 10; // 联盟副本个人贡献值计算参数1
    private double alliRaidPersonalScoreRatio2 = 1; // 联盟副本个人贡献值计算参数2
    private double alliRaidPersonalScoreRatio3 = 300000; // 联盟副本个人贡献值计算参数3
    private int alliRaidOpenTime = 30; // 副本开启后的N（分钟)进入战斗
    private int alliRaidBuffRefreshTime = 30;// 联盟副本buff全局刷新时间间隔(秒)
    private int alliRaidOpenCondition = 3; // 默认开服后第N周开启联盟副本
    private double alliRaidRewardRatio1 = 10;// 联盟副本浮动奖励系数1
    private double alliRaidRewardRatio2 = 100;// 联盟副本浮动奖励系数2
    private int allianceActiveDays = 3;
    private int allianceActiveMembers = 6;
    
    private int seaShopOpenCityLevel = ConfUtil.getDataLevel(10);
    private int seaShopOpenCityLevel2 = ConfUtil.getDataLevel(10);
    private int seaShopRefreshTimeLimit = 20;
    private int zCoinShopRefreshTimeLimit = 20;
    private int drawLuckResetTimeLimit = 20;

    private int challengeRelicsCount = 1; // 每日王者挑战次数
    private int magicCrystalOreOpenLimit = ConfUtil.getDataLevel(30);
    private final List<Integer> initInactiveBuilds = new ArrayList<Integer>();// gid,lv,position

    private float initGuardianConvertRate = 1.0f;
    private int initGuardianLimit = 1000;
    private float resourceNodeKillScoreRate = 1.0f; // 资源点杀敌大循环积分打折
    private final Map<Integer, Integer> initGuardianSolider = Maps.newHashMap();
    private int alliVsAlliancePowerLimit = 10;
    private final int alliVsTeamSizeLimit = 10;
    private List<Integer> alliVsBetList = Lists.newArrayList(50, 100, 200, 500);
    private double alliVsBetRatio1 = 0.1d;
    private double alliVsBetRatio2 = 1.5d;
    private double alliVsBetRatio3 = 5;
    private int alliVsBetCancelRatio = 10;
    private int alliVsBetCityLevel = ConfUtil.getDataLevel(10);

    private int alliBattleRetBaseMojo = 100;
    private int alliHieronOpenTechLevel = 80;
    private int prayerCardDonateRewardRatio = 1;
    private float alliHealCostRatio = 0.1f;

    private int kingdomCrossWarOpenWeek = 20;// 服务器已经开启X周后开启跨服王城战
    private int kingdomCrossWarAlliNum = 5; // 王国的前5联盟总战力确定初始势力值
    private int kingdomCrossWarGroupNum = 6; // 跨服王城战大池子分组
    private List<Integer> kingdomCrossWarDelcareWeekDay = Lists.newArrayList(2, 3, 4, 5); // 周一周二周三周四为宣战期，默认为周日为一周第一天
    private double kingdomCrossWarXpRatio1 = 4000;
    private double kingdomCrossWarXpRatio2 = 600;
    private double kingdomCrossWarRewardRatio1 = 1;
    private double kingdomCrossWarRewardRatio2 = 1;
    private double kingdomCrossWarRewardRatio3 = 1;
    private List<Reward> kingdomCrossWarRewardWin = Lists.newArrayList();
    private List<Reward> kingdomCrossWarRewardLose = Lists.newArrayList();
    private long kingdomCrossWarPreviewTime = 8 * Time.Hour; // 跨服王战开始前预览
    private long kingdomCrossWarClearBlackLandTime = 30 * Time.Minute;// 跨服王战清空黑土地时间
    private long kingdomCrossWarMoveCityTime = 5 * Time.Minute;// 跨服王战可传送时间
    private long kingdomCrossWarFightTime = 5 * Time.Hour; // 跨服王战战斗持续时间
    private long kingdomCrossWarEndViewTime = Time.Hour;// 跨服王战结束后预览时间
    private int kingdomCrossWarMinCityLevel = ConfUtil.getDataLevel(20);// 参加跨服王战的最小主城等级
    private int kingdomCrossWarKingdomNodeScore = 15;// 跨服王战王城积分/分钟
    private int kingdomCrossWarKingdomTowerScore = 5;// 跨服王战守护塔积分/分钟
    private List<Reward> kingdomCrossWarAlliWinNotJoinReward = Lists.newArrayList();
    private List<Reward> kingdomCrossWarAlliLoseNotJoinReward = Lists.newArrayList();
    private List<Reward> kingdomCrossWarAttackBaseReward = Lists.newArrayList();
    private List<Reward> kingdomCrossWarDefenceBaseReward = Lists.newArrayList();

    private int randomTaskOpenLevel = 11;// 城堡等级显示，满足后可触发任务
    private int randomTaskrepeatedLimit = 4;// 同一任务不能连续出现几次
    private Integer[] randomTaskProportion = new Integer[] { 1, 3, 1 };// 控制各难度任务抓取数量
    private int randomTaskCycle = 96 * 3600; // 任务周期长度小时
    private int randomTaskTriggerInterval = 72 * 3600;// 生成触发时间点区间 小时

    private int dayDonatePrayerCount = 3000;// 生成触发时间点区间 小时

    private int soldierToUndeadBaseRate = 0;// 士兵死亡后转换为亡魂的初始比例，

    private int alliTaskAlliBuildTime = 7;
//    private int alliTaskFlagNum = 10;
    private int alliTaskKillZombieNum = 10;
    private List<Reward> alliTaskReward1 = Lists.newArrayList();
    private List<Reward> alliTaskReward2 = Lists.newArrayList();
    private List<Reward> alliTaskReward3 = Lists.newArrayList();
    private int alliTaskAlliScore = 2000;
    private final int alliTaskCityNum = 1;
    private int petOpenLevel = ConfUtil.getDataLevel(1); // 神兽开放等级
    private int petIncubateTime = 3600; // 神兽孵化时间
    private int petChangeMojo = 1000; // 换神兽消耗
    private int petChangeNameMojo = 1000; // 换神兽名称消耗
    private int petStaminaMax = 1000; // 神兽体力上限
    private float petXPStaminaRate = 0.1f; // 神兽经验体力转换
    private int petStaminaRecoverCD = 1;// 神兽每点体力恢复时间
    private int petAttackStaminaCost = 10;// 神兽出战体力消耗
    private int petPveAttackStaminaCost = 10;// 神兽pve体力消耗
    private int prayerCardDonateJoinAllianceCD = 86400; //
    private int remKillOpenLevel = ConfUtil.getDataLevel(5);
    private int remKillTimes = 3;
    private int badgeCityLevel = ConfUtil.getDataLevel(15);
    private int minTowerLevel = ConfUtil.getDataLevel(15);
    private int maxTowerPower = 100000;
    private int kingdomMemberRequestCityLevel = ConfUtil.getDataLevel(15);
    private int kingdomMemberRequestDailyLimit = 30;
    private int stWarCityLevel = ConfUtil.getDataLevel(20);
    private int stWarTopNAlli = 10;
    private long stWarFightTime = 24 * Time.Hour; // 时空之战战斗持续时间
    private int stWarOpenWeek = 20;
    private int stWarIntervalWeek = 3; // 时空之战开启周期
    private int stWarPrepareStartTime = 5; // 时空之战匹配时间
    private List<Reward> stWarWinReward = Lists.newArrayList();
    private List<Reward> stWarLoseReward = Lists.newArrayList();
    private int stWarMinRewradCityLevelLimit = ConfUtil.getDataLevel(10);
    private int alliMissionRandomNum = 2;
    private int alliMissionCD = (int) (24 * Time.Hour / 1000);
    private int alliMissionOpen = 3;
    private int summonMonsterCityLevel = ConfUtil.getDataLevel(15);
    private int summonMonsterJoinAlliTime = 604800;
    private int summonMonsterExpireTime = 86400;
    private int summonMonsterCountLimit = 10;
    private int summonMonsterRallyMemberCount = 5;
    private List<Reward> summonMonsterWeight = Lists.newArrayList();
    private int redPackageTime = 3600 * 24;
    private int marchSpeedPackageTime = 3600 * 8;
    private int redPackageMinCount = 5;

    private int questionPoolRate = 80;

    private List<Integer> treasureMineNodeRandom = Lists.newArrayList();
    private int treasureMineJoinAlliTime = 604800;
    private int treasureMineCityLevel = ConfUtil.getDataLevel(5);
    private int treasureMineTimesPerDay = 10;
    private int treasuerMineExpireTime = 604800;

    private int monthCardUserTagNum = 50;
    private int monthCardRefreshTime = 28800;
    private int monthCardShopItems = 4;

    private int shareLinkTime = 0;
    private List<Reward> shareLinkRewards = Lists.newArrayList();
    private int chatOnTop = ConfUtil.getDataLevel(10);
    private int visitFbLevel = ConfUtil.getDataLevel(10);
    private int pveOpenLevel = ConfUtil.getDataLevel(3);
    private int pveCloseTime = 30;
    private List<Integer> expiredProps = Lists.newArrayList();
    private final int pveChapterNodeExpireTime = 86400 * 3;

    private int shopinOpenLevel = ConfUtil.getDataLevel(8);
    private int shopinBuyLimit = 200;
    private int shopinMojo = 2;
    private int shopinRisingRangeMinMojo = 30;
    private int shopinRisingRangeMaxMojo = 60;
    private int shopinRisingRangeMinFree = 10;
    private int shopinRisingRangeMaxFree = 30;
    private int shopinRisingHighEnergeOreValue = 1;
    private List<Integer> shopinCritFree = Lists.newArrayList();
    private List<Integer> shopinCritMojo = Lists.newArrayList();
    private List<Integer> shopinCritExtra = Lists.newArrayList();
    private List<Integer> shopinCritExtraReward = Lists.newArrayList();
    private List<Integer> bindIDCardTimeLimit = Lists.newArrayList();
    private int IDCardBindDailyLimit = 3;

    // key: 副官类型 val: 超凡结晶的gid
    private Map<Integer, Integer> heroSuperQualityItem = Maps.newHashMap();
    // 重塑返还的超凡结晶数量=重塑消耗碎片的数量*ratio
    private double heroSuperQualityItemRatio = 1.0D;
    // key: tag(5:SSS,4:SS,3:S) val:消耗超凡结晶的数量
    private Map<Integer, Integer> heroSuperQualityItemCostMap = Maps.newHashMap();

    private List<Integer> heroStarNeedLevel = Lists.newArrayList();
    //英雄位置开启对应的主角级别
    private final Map<Integer, List<Integer>> heroNumNeedLevel = Maps.newHashMap();
    //英雄位置开启对应的主角级别
    private List<Integer> heroNumNeedLevelForClient = Lists.newArrayList();
    //英雄开启附加技能1、2、3需要的级别
    private List<Integer> heroSkillNeedStar = Lists.newArrayList();
    //英雄1星、2星、3星、4星、5星最高升到的级别
//    private List<Integer> heroStarLimitLevel = Lists.newArrayList();
    private int heroMaxLevel = 50;
    //英雄1星、2星、3星、4星、5星最高升到的技能级别
    private List<Integer> heroStarLimitSkillLevel = Lists.newArrayList();
    //副官超凡属性洗练消耗碎片数，分别对应锁定0、1、2、3、4条属性时的消耗
    private List<Integer> heroSuperAttributeNeedPiece = Lists.newArrayList();
    private float heroExpToSuperAttributeExp;
    private float heroSkillExpToSuperAttributeExp;
    private float heroPieceReturn;
    private float heroExpReturn;
    private float heroSkillExpReturn;
    private List<Reward> heroSkilldestroyReturns = Lists.newArrayList();

    private int heroHighRecruitC, heroHighRecruitD, heroHighRecruitE;
    private int commonRecruitCost, seniorRecruitCost;
    private List<Integer> firstCommonRecruitGids;
    private final int multiRecruitCount = 10;
    private final int freeCommonRecruitCount = 3;
    private final int freeCommonRecruitCD = 300;
    private int maxAlliTowerPower = 100000;

    private int alliShopReplenishmentTime = 300;

    private int maxWearAchieveNum = 4;

    private int rallyRuinsOfflineLimit = 3;

    private int alliBattleLiveMaxServer = 15;
    
    private int marchesNumberDisplayLimit;
    private int marchesNumberDisplayLimit2;
    private int marchesNumberDisplayLimit3;
    private List<Integer> rankingOrderMarchingArms = Lists.newArrayList();

    public List<Integer> getExpiredProps() {
        return expiredProps;
    }

    private List<Reward> crossWarGuaranteeRewards = Lists.newArrayList();
    private int atkAlliBuildMinNum = 1000;

    private float refugeeLossRatioA = 0.55f;
    private float refugeeLossRatioB = 16f;
    private float refugeeCoverRatio = 0.2f;

    private int alliancewallOutfireMojo = 100;
    private float alliancewallDamageRecoverMojo = 10;
    
    private int buffBuildingsNumberLimit = 5;
    
    private int refugeeOpenLevel;

    private int oreCountToOreCount2Stage = ConfUtil.getDataLevel(2);
    
    private List<Integer> stageTaskCondition = Lists.newArrayList();

    private int weekCardLeftDay = 21;
    private int weekCardVipMonthScore = 100;
    private int weekCardVipWeekScore = 20;
    private int weekCardCheckDay = 7;
    private int weekCardDescScore = 100;
    private int weekCardMaxXp = 1000;
    private int phaseTaskOpenlevel = 3;
    private int extraBuildQueueTipLevel = 8;
    private float remKillSpeedRate = 1.0f;

    private int alliFlyCityCenterDistance = 20;
    private int alliFlyCityOwnerDistance = 20;

    private List<Float> killPointRatio = null;
    private int assistDefenseMinTroops = 5000;

    private int highEnergeOreOpenLevel = 4;
    private int highEnergeOreFarmTime = 14400;
    private int godRewardsNum;
    private int godRewardsMax;
    private List<Reward> godRewards = Lists.newArrayList();
    private List<Integer> diligencePackageGifts = Lists.newArrayList();
    private List<Integer> godRewardsZcoin = Lists.newArrayList();
    private List<Integer> activityNpcDays = Lists.newArrayList();
    private int shareEquipMojo = 100;
    private int acceptHelpCount = 100;
    private int shareHeroMojo = 100;
    private int shareAssessedPowerMojo = 10;

    private int worldBossAttackCount = 10;
    private int worldBossAttackMarchTime = 60;
    private int visitNpcMarchTime = 60;
    private List<int[]> worldBossPos = Lists.newArrayList();
    private int drillFieldMaxNum = 3000;
    private WorldBossDamageRewardConf worldBossDamageRewardConf;
    private WorldBossDamageRewardConf worldBossNewDamageRewardConf;

    private DungeonExplorerZombieMonsterDamageRewardConf dungeonExplorerZombieMonsterDamageRewardConf;

    private int warriorUpgradeCityLevel = 6;
    private float worldBossWoundRate = 0.8f;

    private int agendaOfflineMsgTime = 300;
    private int agendaMinTime = 600;
    private int agendaTitleLength = 20;
    private int agendaContentLength = 300;
    private int agendaMaxNum = 10;

    private int bigIronMineRefRefreshReductionLevel = 15;//铁矿
    private List<Integer> bigIronMineRefRefreshReductionPeople = Lists.newArrayList();
    private List<Float> bigIronMineRefRefreshReductionratio = Lists.newArrayList();
    
    private int bigStoneMineRefRefreshReductionLevel = 20;//稀土矿
    private List<Integer> bigStoneMineRefRefreshReductionPeople = Lists.newArrayList();
    private List<Float> bigStoneMineRefRefreshReductionratio = Lists.newArrayList();
    private int allianceDailyBossAttackCount = 2;
    private int maxAllianceDailyBossDamageRewardCount = 10;
    private int maxAllianceDailyBossDamageRandomRewardCount = 50;
    private int dailyBossAllianceCityLevel = 2;
    
    private int alliBattleLiveCNCNNum = 4;
    private int alliBattleLiveCNUSNum = 4;
    private int alliBattleLiveUSUSNum = 4;
    private float alliBattleMatchPowerA = 0.75f;
    private float alliBattleMatchPowerB = 1.5f;
    private int alliBattleMatchFighterN = 10;
    private int alliBattleMatchFighterM = 20;
    private int alliBattleMatchRankUp = 50;
    private int alliBattleMatchRankDown = 20;
    private int alliBattleDeclareTimeLimit = 2;
    private long alliBattleLiveDelay = Time.Minute;
    
    private float freeLapaRate = 1.0f;
    private int fadeCardVipScore = 10;
    private int fadeCardUserTagNum = 25;
    private int fadeCardRedFarmSpeedRate = 30;
    private int alliRaidCityLevel = 1;
    private int giftPopLevel = 6;
    private int alliBattleBarrageTime = 3;
    private float crossChallengerRate = 0.2f;
    private int alliBattleLiveNum = 12;
    private int alliBattleMatchDay = 120;
    private int battleChatTopic = 1000;
    private int battleChatComment = 200;
    private int battleChatShare = 500;
    private int battleChatAlliBattle = 1000;
    private float alliBattlePowerLimit = 0.7f;
    private int recruitmentRestrictionAlliCityLevel;

    private int emailMaxNum = 2;
    private List<Reward> emailFirstReward = Lists.newArrayList();
    private List<Reward> rankBoardDailyReward = Lists.newArrayList();
    private int emailBindCD = 600;
    private int emailUpgradeToLvl = ConfUtil.getDataLevel(10);
    private int emailGreaterThanLvl = ConfUtil.getDataLevel(15);
    private int emailActiveCD = 3600 * 24;

    private float slaughterCarnivalCureTimePercent = 0.03f;
    private int slaughterCarnivalCureTime = 30;
    private float slaughterCarnivalDefenceScorePercent = 1f;
    private List<Integer> peripheralPaperToPcoin = Lists.newArrayList();
    private float alliBattlePcoinRate = 0.55f;
    private float alliBattleMedalRate = 0.2f;
    private int peripheralOpenCityLevel = 0;
    private long activityMonsterRefreshTimeInMills = 120 * Time.Minute;
    private String peripheralOpenMailReward;
    private int alliBattlePcoinMax = 0;
    private int alliBattleMedalMax = 0;
    private int stRevengeTime = (int) (Time.Day * 2 / Time.Second);
    private List<Integer> tdOpenLevelInfo = Lists.newArrayList();
    private List<Integer> tdOpenLevelInfoB = Lists.newArrayList(); // ABTest使用配置
    private int endlessRefreshCostBase = 100;
    private int endlessRefreshCostAdd = 100;
    private int endlessCoinThreshold = 30000;
    private float[] endlessCoinFun1 = new float[] { 0.45f, 2 };
    private float[] endlessCoinFun2 = new float[]{0.1f, 2};
    private int endlessBattleTime = 1;
    private float endlessAutoRate = 0.9f;
    private List<Reward> endlessInitItem = Lists.newArrayList();
    List<Integer> cureTimePercentList = new ArrayList<Integer>();
    private int serverBindPhoneLimit = 5;
    //private int weekCardXpRatio = 10; TODO:周卡商店暂不移植，暂无weekcard_shop.xml配置

    private int combineRealmBuildFlagLimitTime = 432000;
    private int combineRealmBuildFlagCDTime = 7200;
    private final Map<Integer, Integer> comebackPushTimeMap = Maps.newLinkedHashMap();
    private final Map<Integer, Integer> comebackRewardPushTimeMap = Maps.newLinkedHashMap();//有回归奖励的推送
    private final RangeMap<Float, String> aihelpLabelMap = TreeRangeMap.create();
    private final RangeMap<Float, String> aihelpLabelPay30Map = TreeRangeMap.create();
    private final RangeMap<Float, String> aihelpLabelServerMap = TreeRangeMap.create();

    private int zombiePetHealthFreeTimes = 5;
    private int zombiePetHealthFreeCd = 600;
    private int intimacyFreeCd = 600;
    private int zombiePetHealthGoldTimes = 10;
    private List<Integer> zombiePetHealthGoldCost = Lists.newArrayList();
    private int zombiePetHealthGoldUpvalue = 10;
    private int zombiePetHealthFreeUpvalue = 10;//免费治疗涨的康复度经验值
    private int zombiePetIntimacyFreeUpvalue = 10;//免费剧情涨的亲密度经验值
    private int zombiePetIntimacyFreeTimes = 10;//生化研究所感染者每天免费剧情次数
    private int zombiePetSearchOpenLevel = 2;//探索开启等级
    private int zombiePetSearchInitTimes = 2;//初始探索次数
    private int zombiePetSearchRefreshTime = 3600;//探索物资自动刷新时间
    private int zombiePetSearchRefreshFreeTimes = 3;//探索物资免费刷新次数
    private int zombiePetSearchRefreshGoldTimes = 3;//探索物资黄金刷新次数
    private int initRecoverFluidSpeed = 1;//生化医院培养液恢复速度基础值
    private int zombieHospitalFluidMax = 99999;//生化医院培养液恢复速度基础值
    private int goldToFluidN = 10;//一金币对应培养液数值
    List<Integer> zombiePetSearchRefreshGoldCost = new ArrayList<Integer>();//黄金刷新消耗
    private int intimacyNeedHealthLv = 12;//僵尸宝宝开启亲密度需要的康复阶段等级
    private int bioTechnologyResetCost = 1000; //僵尸科技重置消耗黄金 
    private int zombieHospitalNeedHealthLv = 1;
    private int zombieCampNeedHealthLv = 1;
    private Map<Integer, Integer> bioSoldierNeedIntimacySumLvMap = Maps.newHashMap();
    private int zombiePetHealFreecdCount;
    private int touchFeeling;
    private List<Integer> zombiePetSearchRewards2 = Lists.newArrayList();
    private List<Integer> zombiePetSearchRewards3 = Lists.newArrayList();
    private List<Integer> zombiePetSearchRewards4 = Lists.newArrayList();
    private int zombiePetHealthToFluidN;

    private int zombiePet2OpenLevel; //2号宝宝开启的时候需要的1号宝宝的健康等级

    private int intimacyExp;//每积累X点好感度，积累一次约会
    private int dateTimes;//每日约会次数上限
    private int dateEXP;//约会增加好感度
    private List<Integer> zombiePetIntimacyCd = Lists.newArrayList();
    private int zombiePetSoundDownload;
    
    private long alliRecomFilterStartTime = 240 * Time.Minute;//联盟假邀请-服务器当天检测时间点（小时:分钟）
    private int alliRecomFilterCreateTime = 86400;//联盟假邀请-筛选联盟-创建时长（单位：秒）
    private int alliRecomFilterExistingMemberNum = 10;//联盟假邀请-筛选联盟-成员数量不能＜n
    private int alliRecomFilterPlayerDailytaskScore = 120;//联盟假邀请-当前联盟内成员，当天个人日常任务积分平均值
    private int alliRecomFilterMemberNum = 5;//联盟假邀请-联盟预留人的空位
    private int alliRecomFilterPlayerLoginTime = 172800;//联盟假邀请-筛选玩家-上次登录时间（单位：秒）
    private int alliRecomFilterPlayerCityLevel = 6;//联盟假邀请-筛选玩家-城市等级（单位：级）
    private int alliRecomFilterPlayerInviteNum = 3;//联盟假邀请-玩家可分别收取，n个不同联盟的假邀请邮件（单位：个）
    private int alliRecomFilterIntervalTime = 43200;//联盟假邀请-筛选匹配执行的间隔时间（单位：秒）
    private int allianceRecomFilterRatio1 = 200;//联盟假邀请-筛选后抓取的区间系数-同语种（单位：百分比）
    private int allianceRecomFilterRatio2 = 200;//联盟假邀请-筛选后抓取的区间系数-不同语种（单位：百分比）
    private int allianceRecomFilterRepeatRecommend = 259200;//联盟假邀请-n天内不再推荐重复联盟给玩家（单位：秒）（259200秒=72小时=3天）
    private final Map<Integer, Integer> inCityWarTimeMap = Maps.newLinkedHashMap();//城内玩法的冷却时间（分钟，每次递增，增加到最大之后不再递增，第一次开启就要倒计时）
    private int inCityWarOpenLevel = 2;//城内玩法的开启需要的城堡级别
    private int inCityWarABTestOpenLevel = 5; //城内玩法开启A/B test后双号需要的城堡级别
    private int inCityWarShowLevel = 7;//只有≤X级会显示倒计时，之后只有倒计时结束才会显示（前端）
    private int inCityWarShareGold = 30;//城内战斗分享到世界所需黄金
    private int inCityWarABTestShareLevel = 9; //城内玩法开启A/B test后分享需要的等级
    private int inCityWarMinScore = 500;
    private Integer inCityWarActivityBuyCost = 30;
    private final int inCityWarActivityFreeCount = 1;
    private float[] inCityWarActivityRefundParams = new float[]{0.5f, 1f};

    private int allianceBossJumpMinWave;

    private int maxAntiBotCaptchaDayCount = 3;

    private long antiBotCaptchaCountDown = 300 * Time.Second;
    private long antiBotCaptchaRefreshCD = 1 * Time.Second;

    private int antiBotAttackAllianceNodeCount = 30;

    private int invitationlimit = 10;//单日联盟发送邀请邮件（玩家邀请）数量上限
    private final Map<Integer, Integer> endlessEshopResetPrice = Maps.newHashMap();//刷新军械商店花费
    private String endlessEshopResetPriceStr = "80,160,240";//
    private List<Reward> presidentPackageItem = Lists.newArrayList();//总统红包道具
    private int presidentPackageSurvivalTime = 24;//总统红包时效

    private long harassTimeInMillSecond; //新服私人聊天的提示时间

    private List<String> harassChannels = Lists.newArrayList(); //新服私人聊天包含的channelNames

    private int fireworkLimit = 5;

    private List<Integer> legendWarCityLevel = Lists.newArrayList();
    private int legendWarFightTime = 90 * 60;
    private int legendWarWaitTime = 270 * 60;
    private int legendWarTowerScore = 5;
    private int legendWarInitTaskNum = 2;
    private int legendWarTowerProtectTime = 900;
    private int legendWarCityProtectTime = 300;
    private float legendWarWinRatio = 1.0f;
    private float legendWarLoseRatio = 1.0f;
    private int legendWarTicker = 15;
    private int legendWarRefreshNodeTime = 600;
    private int legendWarBurnHp = 500;
    
    private List<Float> legendKillPointAtkRatio = Lists.newArrayList(); // 蛮荒攻击同个玩家城堡多次后，获取的积分递减
    private List<Float> legendKillPointDefRatio = Lists.newArrayList();// 蛮荒自己城堡防守同个玩家多次后，获取的积分递减
    private float pveSpeedRate1 = 0.0f;
    private List<Integer> noviceBPNotifyTaskCounts = Lists.newArrayList();
    
    private int autoPveMaxSearchCount = 30;
    public List<int[]> uraniumMonsterPos = Lists.newArrayList();
    private Reward uraniumMonsterCost;
	private int uraniumMonsterCityLevel = 28;
	private int uraniumMonsterMoveTime = 10;

	/**
     * key: 时间，单位是分钟
     * 
     * value:
     * 
     * list[0] range : 搜索的最大范围
     * 
     * list[1] searchCount: 每一个等级最大次数
     */
    private Map<Integer, List<Integer>> autoPveParamMap = new TreeMap<>();

    private int expeditionWarFightTime = 180 * 60;
    private int expeditionWarWaitTime = 300 * 60;
    private int expeditionWarMatchTime = 3600 * 24 * 60;
    private int expeditionWarBurnHp = 500;
    private List<Integer> expeditionWarCityLevel = Lists.newArrayList();
    private int expeditionWarBaseProtectTime = 900;
    private int expeditionWarTowerProtectTime = 300;
    private int expeditionWarBetTime = 3600 * 24 * 4; // 新远征第一场战斗开始前10小时可以下注
    private List<Integer> expeditionWarBetMojos = Lists.newArrayList(100, 200, 500);
    private double expeditionWarBetRatio1 = 0.1d;
    private double expeditionWarBetRatio2 = 1.5d;
    private double expeditionWarBetRatio3 = 5;
    private int expeditionWarMaxPpl = 300;
    private List<Integer> expeditionWarScoreConfs = Lists.newArrayList();
    private float expeditionWarBlacklandSpeedRate = 0.05f;
    private int expeditionWarKillScoreRatio1;
    private int expeditionWarKillScoreRatio2;
    private int expeditionWarCityProtectTime;
    private int expeditionWarBetLevel = ConfUtil.getDataLevel(20);
    private int expeditionWarPointRefreshTime;//矿点刷新时间

    private List<Float> expeditionKillPointAtkRatio = Lists.newArrayList(); // 新远征攻击同个玩家城堡多次后，获取的积分递减
    private List<Float> expeditionKillPointDefRatio = Lists.newArrayList();// 新远征自己城堡防守同个玩家多次后，获取的积分递减
    private int dungeonLostRate = 200;//地牢探索战斗折损率
    private int dungeonWoundRate = 1000;//地牢探索战斗伤兵率
    private int dungeonCureGold = 100;//地牢探索环境治疗需要的黄金
    private int dungeonZombiesRate = 5;//保存编队时，丧尸的出战上限提高到x倍
    private int dungeonClearCost = 40;//扫荡一次的花费
    private int dungeonCureRate = 15;//地牢治疗,伤兵人口*本rate>=活兵人口时检查是不是置成可治疗状态
    private Map<Integer, List<Integer>> dungeonFreshCosts = Maps.newHashMap();//刷新buff的花费
    private List<Integer> partRateMax = Lists.newArrayList();//地牢拾取部件buff的上限
    private List<Double> dungeonDamageRatios = Lists.newArrayList();//十九层伤害转换道具系数
    private int dungeonCureTimesLimit = 3;//地牢可治疗次数限制
    private int dungeonFightBossTimesLimit = 3;//地牢终极boss战斗次数限制
    private long takeAllianceValidTimeDuration = 86400;//玩家可以领取奖励的有效时长,单位:秒
    private long takeAllianceOutOfDateDuration = 172800;//玩家联盟礼物过期时长,单位:秒
    private final List<Reward> zombieGeneReward = Lists.newArrayList();//基因的视频教程的奖励物品列表
    private List<Integer> zombieSoldierChange = Lists.newArrayList();//生化丧尸属性调整，等级,旧血，增值，旧攻，增值

    private int allianceInviteMailExpireCD = 3600 * 48;
    private int monthCardBannerCityLvMin = 6;// 建筑物详情界面，月卡宣传banner，玩家最小可见等级（低于该等级玩家不可见）
    private int monthCardBannerCityLvMax = 16;// 建筑物详情界面，月卡宣传banner，玩家最大可见等级（超过该等级玩家不可见）
    private List<Integer> monthCardBannerNeedResourcesNum = Lists.newArrayList();//当前建筑升级所需粮食/石油/铁矿≤N时，建筑物详情界面，显示月卡宣传banner（1.3M=130万，80.K=8万）
    private int incityWarResetEnhanceLevelCostMojo = 300;

    private int titanChangeNameMojo = 1000; // 换泰坦名称消耗
    private int titanStaminaMax = 1000; // 泰坦体力上限
    private List<Integer> titanMarchingNum = Lists.newArrayList();
    private int titanStaminaRecoverCD = 1;// 泰坦每点体力恢复时间
    private int titanMarchingStaminaMin = 30;
    private List<Integer> titanStaminaCost = Lists.newArrayList();//泰坦体力X黄金/50点活力
	private int titanStaminaBuyCount = 5;//单个泰坦体力黄金购买日次数上限
	private float titanSkillReturn = 0.8f;//泰坦技能返还比例
    private List<Integer> titanOpen = Lists.newArrayList(); //泰坦开启的顺序
    private List<Reward> titanOpenCost; //引导里面泰坦激活倒计时的消耗    
    private int titanStaminaRatio = 10;//泰坦体力最低消耗
    private int titanDefendSoldierLimit;

    private int pvpDamageRate = 300;
    private double attackRangeRate = 0;
    private String dateMaxRewards;
    private int tutorialTimes;//泰坦皮肤弹窗弹出最大次数

    /**
     * 联盟旗帜】黄金修旗限制
     * Description	1.城堡等级>=X级
     * 2.进盟天数>=Y
     * 两个配置走全局变量
     */
    private int useMojoOutfireMainCityLevelMin;
    private int useMojoOutfireJoinAllianceDaysMin;
    //越南货币兑换黄金比例
    private int vnUPayExcahangeRate = 12000;
    //玩家上次地牢层数可以挑战基础地牢层数
    private int dungeonCanClearOutBaseValue = 9;
    //玩家上次地牢剩余活动道具转换材料系数
    private int dungeonItemExchangeMaterialsRate = 600;
    //主城低于3时，使用加速招募结束时需要玩家主动收兵。主城大于等于3级时，使用加速招募结束时自动收兵
    private int newguideRecruit = 3;

    /**
     * 为泰坦新增的世界boss掉落
     */
    private String worldBossReward1ForTitan;
    private String worldBossReward2ForTitan;
    private String newWorldBossReward1ForTitan;
    private String newWorldBossReward2ForTitan;
    RandomElementFactory<Reward> worldBossRandomReward1ForTitan;
    RandomElementFactory<Reward> worldBossRandomReward2ForTitan;
    RandomElementFactory<Reward> newWorldBossRandomReward1ForTitan;
    RandomElementFactory<Reward> newWorldBossRandomReward2ForTitan;
    
    private List<Integer> titanBattleLimit;
    private double titanPve1, titanPve2;
    
    private int firstSuperCycleWeek = 20;
    private List<Reward> stWarFreeTicket = Lists.newArrayList();
    private int superCarnivalWarCityLevel = ConfUtil.getDataLevel(20);
    private List<Reward> superCarnivalWarFreeTicket = Lists.newArrayList();
    private List<Float> killPointIpRatio = Lists.newArrayList(); // 大循环杀敌IP积分递减
    private List<Float> killPointDeviceIdRatio = Lists.newArrayList();// 大循环杀敌DeviceId积分递减
    
    private int equipDetailShareLevel = 2;
    private int equipDetailShareRank = 1;
    
    private int armamentMonthTimes;//每月累计开启高级宝箱X次可获得随机金色军备

    private int initialPic = 12;
    
    private long expeditionWarMaxRealmScore = 55000;
    
    // 小地图引导 
    private int miniMapGuideLevel;
    
    private List<Integer> gvgShopResetPrice = Lists.newArrayList();
    
    private int gvgAutoDefense;
	private int gvgSpyScore;
    private int gvgRankHonour;
    private int newGvgRankHonour;
    
    private int newgvgReviseNumber;//100（m的值）
	private int newgvgReviseLimit;//200（修正上限值，计算出来的xyz的值最高不超过200，千分比）
	
	private int gvgReviseNumber;//105（m的值）
	private int gvgReviseLimit;//250（修正上限值，计算出来的xyz的值最高不超过250，千分比）

	// 联盟pvp召集信息的分享冷却时间，单位秒
    private int massInviteCd = 300;
    
    private int uraniumMineCardProtect = 4;
    private int uraniumMineCardSaveMax = 40;
    private int uraniumMineCardShowlv = 27;
    private int uraniumMineProtectTime = 2;

    private String abtestClientVersion = null;

    private Map<Integer, Integer> titanBattleReduceMap = Maps.newHashMap();
    private List<Integer> titanPopReduce = Lists.newArrayList();
    private String allianceBuildingHonourRank;

    private int decorateMapWidth = 18;
    private int decorateMapHeight = 18;
    private final Map<Integer, Integer> decorateInitItems = Maps.newHashMap();
    private final Map<Integer, List<Integer>> decorateInitBuildings = Maps.newHashMap();
    private int decorateUnlockLv;
    private float decorateSpeed;
    private float decorateMoveSpeed;
    private float decorateDeceleration;
    
    private int mailFavoriteFull;

	//独立跨服激战正式匹配起始的星期
    private long superCarnivalIndependentBaseWeek;

    private int minCityLevelCanShareAllianceGift = 8;
    
    private int tkGVGInspireCount = 3;
    private int tkGVGSpyScoreRate = 300;
    
    private int tkLuckDiceRefreshCount = 7;
	private int tkUserOpenDiceLimit = 10;
    private int destroyIosTimeDay15 = 15 * 3600 * 24;
    private int tkGVGAreaDefneceLimit = 10;
    private int newGVGAnnounceParam1=12000000;
    private int newGVGAnnounceParam2=10;
    private int cnGlobalRankRewardNeedLevel = 26;

    private List<Integer> heroSuperQualityTipId = Lists.newArrayList();

    private int spaceWarHospitalDuration = 7;
    private int spaceWarHospitalCapacity = 200000;
    private double spaceWarHospitalRate = 0.3;
    private List<Reward> spaceWarHospitalReward;
    private List<Integer> spaceWarHospitalCost = Lists.newArrayList();
    
    private float attackAmountRate = 0.5f;//50462916攻击增加绝对值生效阈值系数
    private List<Integer> fighterOpenLevel = Lists.newArrayList();
    private List<Reward> fighterRewards = Lists.newArrayList();
    private int fighterDefendSoldierLimit;
    // 攻击方的战力低于这个值, 则被攻击方收不到提醒
    private int noticeAttackerPower = 1000000;
    private int fighterResetCD;
    private float fighterResetRate;
    private int fighterChangeNameMojo;
    private Map<Integer, Integer> fighterBattleReduceMap = Maps.newHashMap();
    private int fighterBattleLimit;
    private double fighterPve1, fighterPve2;
    private int keRankNumber;
    private int alliPopularityCd;
    private int armyLimit;
    private int trailMapCount;
    private int minTrustDeviceXp = 300;
    private int kedayRank = 5;
	private Map<Integer, Integer> keDayMaxPointMap = Maps.newHashMap();
    private int keDayBattleTime;
    private float keDayPointReduction;
    // 热门帖子得分规则: 赞得n0分, 参与玩家评论得n1分, 评论数得n2分, n3个字符得n4分
    private List<Integer> topicScore = Lists.newArrayList();
    private int hotTopicNum = 50;
    private int sendflowerBanLevel;
    private int resProtectCityLv = 9;
    private int mowDayCutinMaxPerf;
    private List<Integer> mapMaincityView = Lists.newArrayList();
    
	public void init(Sheet sheet) {
        List<Row> list = sheet.getRows();
        for (Row row : list) {
            rowMap.put(row.getCellByName("name").getString(), row);
        }
        Row miniGameTipsUnlockRow = rowMap.get("miniGameTipsUnlock");
        miniGameTipsUnlock = miniGameTipsUnlockRow !=null?miniGameTipsUnlockRow.getCellByName("value").getInt(30000032):30000032;
        maxCityLvNeedCheck = ConfUtil.getDataLevel(getCellValue("maxCityLvNeedCheck").getInt(20));

        teleportCost = rowMap.get("teleportCost").getCellByName("value").getInt();
        recallCost = rowMap.get("recallCost").getCellByName("value").getInt();
        shieldCost = rowMap.get("shieldCost").getCellByName("value").getInt();
        shieldTime = rowMap.get("shieldTime").getCellByName("value").getInt();
        initMojo = getCellValue("initMojo").getInt(1);
        constructFreeTime = getCellValue("constructFreeTime").getInt(1);
        recruitWarriorBaseCount = getCellValue("recruitWarriorBaseCount").getInt(1);
        cureConsumPercent = getCellValue("cureConsumPercent").getInt(1);
        reduceCityDefence = getCellValue("reduceCityDefence").getInt(1);
        burningTime = getCellValue("burningTime").getInt(3600);
        returnOfResources = getCellValue("returnOfResources").getInt(1);
        cureTimePercent = getCellValue("cureTimePercent").getInt(1);
        defaultBuildQueue = getCellValue("defaultBuildQueue").getInt(1);
        defaultMarchingQueue = getCellValue("defaultMarchingQueue").getInt(1);
        buildingHpRecoverSpeed = getCellValue("buildingHpRecoverSpeed").getInt(1);
        transportMarchSpeed = getCellValue("transportMarchSpeed").getInt(1);
        parseOpenBlock(getCellValue("outCityOpenBlock").getString());
        parseInitBuilding(getCellValue("initBuild").getString());
        allianceHelpCount = rowMap.get("allianceHelpCount").getCellByName("value").getInt();
        allianceHelpTime = rowMap.get("allianceHelpTime").getCellByName("value").getInt();
        spyMarchSpeed = rowMap.get("spyMarchSpeed").getCellByName("value").getInt();
        initTroopMax = rowMap.get("initTroopMax").getCellByName("value").getInt();
        allianceDonateProduceCD = rowMap.get("allianceDonateProduceCD").getCellByName("value").getInt();
        allianceNotToDonateProduceCD = rowMap.get("allianceNotToDonateProduceCD").getCellByName("value").getInt();
        battlegroundSoliderGroupCount = rowMap.get("battlegroundSoliderGroupCount").getCellByName("value").getInt();
        troopSoliderTypeNum = rowMap.get("troopSoliderTypeNum").getCellByName("value").getInt();
        stoneMineUnlockLvl = ConfUtil.getDataLevel(rowMap.get("stoneMineUnlockLvl").getCellByName("value").getInt());
        ironMineUnlockLvl = ConfUtil.getDataLevel(rowMap.get("ironMineUnlockLvl").getCellByName("value").getInt());
        transportRate = rowMap.get("transportRate").getCellByName("value").getInt();
        setFlagcost = rowMap.get("setFlagcost").getCellByName("value").getInt();
        initAllianceFlag = rowMap.get("initAllianceFlag").getCellByName("value").getString();
        increaseFarmSpeedInAllianceTerritory = rowMap.get("increaseFarmSpeedInAllianceTerritory").getCellByName("value").getInt();
        increaseWoundedRateInAllianceTerritory = rowMap.get("increaseWoundedRateInAllianceTerritory").getCellByName("value").getInt();
        createAllianceCost = rowMap.get("createAllianceCost").getCellByName("value").getInt();
        allianceInitMemberCount = rowMap.get("allianceInitMemberCount").getCellByName("value").getInt();
        resToAllianceTechExp = rowMap.get("resToAllianceTechExp").getCellByName("value").getInt();
        resToAllianceDonate = rowMap.get("resToAllianceDonate").getCellByName("value").getInt();
        attackNPCStamina = rowMap.get("physicalOutput").getCellByName("value").getInt();
        staminaRecoverCD = rowMap.get("staminaRecoverCD").getCellByName("value").getInt();
        initStamina = rowMap.get("initStamina").getCellByName("value").getInt();
        mojoToAllianceExp = rowMap.get("mojoToAllianceExp").getCellByName("value").getInt();
        mojoToAllianceDonate = rowMap.get("mojoToAllianceDonate").getCellByName("value").getInt();
        wallOutfireMojo = rowMap.get("wallOutfireMojo").getCellByName("value").getInt();
        initRallyTroopCount = rowMap.get("initRallyTroopCount").getCellByName("value").getInt();
        debuffAllianceBuildingDestroy = rowMap.get("debuffAllianceBuildingDestroy").getCellByName("value").getInt();
        resourceToAllianceScore = rowMap.get("resourceToAllianceScore").getCellByName("value").getInt();
        mojoToAllianceScore = rowMap.get("mojoToAllianceScore").getCellByName("value").getInt();
        refugeeOpenLevel = ConfUtil.getDataLevel(rowMap.get("RefugeeOpenLevel").getCellByName("value").getInt());
        findNodeMinVipLevel = ConfUtil.getDataLevel(rowMap.get("findNodeMinVipLevel").getCellByName("value").getInt());
        blacklandSpeedRate = rowMap.get("blackland_speed_rate").getCellByName("value").getFloat(0f);
        if (rowMap.containsKey("portalGateCostMojo")) {
            portalGateCostMojo = rowMap.get("portalGateCostMojo").getCellByName("value").getInt(1000);
        }
        allianceRankInitSize = GameUtility.convertStringToList(rowMap.get("allianceRankInitSize").getCellByName("value").getString(), Integer.class);
        allianceRankGrowSize = GameUtility.convertStringToList(rowMap.get("allianceRankGrowSize").getCellByName("value").getString(), Integer.class);
        resourceNodeLifeTime = rowMap.get("resourceNodeLifeTime").getCellByName("value").getInt(0);
        monsterNodeLifeTime = rowMap.get("monsterNodeLifeTime").getCellByName("value").getInt(0);
        if (rowMap.containsKey("alliancePortalGateBuildingTime")) {
            alliancePortalGateBuildingTime = rowMap.get("alliancePortalGateBuildingTime").getCellByName("value").getInt(300);
        }
        if (rowMap.containsKey("alliancePortalGateHpDownSpeed")) {
            alliancePortalGateHpDownSpeed = rowMap.get("alliancePortalGateHpDownSpeed").getCellByName("value").getInt(120);
        }
        if (rowMap.containsKey("alliancePortalGateAttackDamage")) {
            alliancePortalGateAttackDamage = rowMap.get("alliancePortalGateAttackDamage").getCellByName("value").getInt(30);
        }
        allianceTerritoryBaseReward = ConfUtil.parseRewardStrWithCount(rowMap.get("allianceTerritoryBaseReward").getCellByName("value").getString(), null);
        allianceTerritoryRankCoefficient = GameUtility.convertStringToList(rowMap.get("allianceTerritoryRankCoefficient").getCellByName("value").getString(), Float.class);
        allianceFlagCount = rowMap.get("allianceFlagCount").getCellByName("value").getInt(0);
        String resChangeRate = rowMap.get("resChangeRate").getCellByName("value").getString();
        initResChangeRateMap(resChangeRate);
        initResource = ConfUtil.parseRewardStrWithCount(rowMap.get("initResource").getCellByName("value").getString(), this.initResource);
        initSolider = ConfUtil.parseRewardStr(rowMap.get("initSolider").getCellByName("value").getString().trim());
        initWoundSoldier = ConfUtil.parseRewardStr(getCell("initPercentWound").getString("").trim());

        initItem = ConfUtil.parseRewardStr(rowMap.get("initItem").getCellByName("value").getString());

        allianceDepotMinResource = GameUtility.convertStringToList(rowMap.get("allianceDepotMinResource").getCellByName("value").getString(), Integer.class);
        attackRelicsCount = rowMap.get("attackRelicsCount").getCellByName("value").getInt();
        transportLimit = rowMap.get("transportLimit").getCellByName("value").getInt();
        transportToMax = rowMap.get("transportToMax").getCellByName("value").getInt();
        transportFromMax = rowMap.get("transportFromMax").getCellByName("value").getInt();

        joinOrCreateAllianceReward = ConfUtil.parseRewardStr(rowMap.get("joinOrCreateAllianceReward").getCellByName("value").getString());
        joinOrCreateAllianceReward1 = ConfUtil.parseRewardStr(rowMap.get("joinOrCreateAllianceReward1").getCellByName("value").getString());

        initEquipRankWeight();

        initUserCityBuff = ConfUtil.parseRewardStr(rowMap.get("initUserCityBuff").getCellByName("value").getString());
        welcomeMail1TextID = rowMap.get("welcomeMail1TextID").getCellByName("value").getInt();
        welcomeMail1Reward = ConfUtil.parseRewardStr(rowMap.get("welcomeMail1Reward").getCellByName("value").getString());
        welcomeMail2TextID = rowMap.get("welcomeMail2TextID").getCellByName("value").getInt();
        welcomeMail2Reward = ConfUtil.parseRewardStr(rowMap.get("welcomeMail2Reward").getCellByName("value").getString());
        welcomeMail1TaiQiTextID = rowMap.get("welcomeMail1TextID_taiqi").getCellByName("value").getInt();
        welcomeMail1TaiQiReward = ConfUtil.parseRewardStr(rowMap.get("welcomeMail1Reward_taiqi").getCellByName("value").getString());
        welcomeMail2TaiQiTextID = rowMap.get("welcomeMail2TextID_taiqi").getCellByName("value").getInt();
        welcomeMail2TaiQiReward = ConfUtil.parseRewardStr(rowMap.get("welcomeMail2Reward_taiqi").getCellByName("value").getString());
        blacklandLimitLevel = ConfUtil.getDataLevel(rowMap.get("blackland_Limit_Level").getCellByName("value").getInt());
        allianceBossCd = rowMap.get("allianceBossCD").getCellByName("value").getInt();
        allianceBossAttackFlagDamage = rowMap.get("BossAttackFlagDamage").getCellByName("value").getInt();
        allianceBossTerritoryLimit = rowMap.get("allianceBossTerritoryLimit").getCellByName("value").getInt(500);
        allianceBossMarchRate = rowMap.get("allianceBossMarchTimeRate").getCellByName("value").getFloat(0);

        allianceBossIncreaseWave = getCell("allianceBossIncreaseWave").getInt(-1);
        if (allianceBossIncreaseWave > 0) {
            allianceBossIncreaseWave = ConfUtil.getDataLevel(allianceBossIncreaseWave);
        }
        allianceBossIncreasePercentage = getCell("allianceBossIncreasePercentage").getInt(0);
        {
            String allianceBossIncreaseRateStr = getCell("allianceBossIncreaseRate").getString("");
            this.allianceBossIncreaseRateMap = new TreeMap<>();
            List<Integer> rateList = GameUtility.splitAsIntegerList(allianceBossIncreaseRateStr.replaceAll(";", ","), ",");
            for (int i = 0; i < rateList.size(); i += 2) {
                this.allianceBossIncreaseRateMap.put(rateList.get(i), rateList.get(i + 1));
            }
        }

        allianceInviteMailExpireCD = rowMap.get("allianceInviteMailExpireCD").getCellByName("value").getInt(3600 * 48);

        Row allianceBossMonsterMoveTimeLimitRow = rowMap.get("allianceBossMonsterMoveTimeLimit");
        if (allianceBossMonsterMoveTimeLimitRow != null) {
            Integer[] array = GameUtility.splitAsIntegerArray(allianceBossMonsterMoveTimeLimitRow.getCellByName("value").getString(), ",");
            allianceBossFlagMonsterTimeMin = array[0] * 60 * 1000;
            allianceBossFlagMonsterTimeMax = array[1] * 60 * 1000;
        }

        allianceBossCloseDays = GameUtility.splitAsIntegerList(this.getCell("zombieUprisingCloseTime").getString("2,4"), ",");
        allianceBossCloseDays = Collections.unmodifiableList(allianceBossCloseDays);

        Row changeAllianceNameCostStr = rowMap.get("changeAllianceNameCost");
        if (changeAllianceNameCostStr != null) {
            changeAllianceNameCost = changeAllianceNameCostStr.getCellByName("value").getInt(200);
        }

        Row setCustomFlagCostStr = rowMap.get("setCustomFlagCost");
        if (setCustomFlagCostStr != null) {
            setCustomFlagCost = setCustomFlagCostStr.getCellByName("value").getInt(500);
        }

        Row initTaxRateStr = rowMap.get("initTaxRate");
        if (initTaxRateStr != null) {
            initTaxRate = initTaxRateStr.getCellByName("value").getInt(50);
        }

        systemNoticePlayCD = rowMap.get("systemNoticePlayCD").getCellByName("value").getInt();
        transferResourceLimit = rowMap.get("TransferResourceLimit").getCellByName("value").getInt(1000000);

        Row marchTimeSpeedRatioStr = rowMap.get("marchTimeSpeedRatio");
        if (marchTimeSpeedRatioStr != null) {
            marchTimeSpeedRatio = marchTimeSpeedRatioStr.getCellByName("value").getInt(30);
        }

        Row transferServerLevelLimitStr = rowMap.get("transferServerLevelLimit");
        if (transferServerLevelLimitStr != null) {
            transferServerLevelLimit = ConfUtil.getDataLevel(transferServerLevelLimitStr.getCellByName("value").getInt(4));
        }

        Row loginCodeErrNumStr = rowMap.get("loginCodeErrNum");
        if (loginCodeErrNumStr != null) {
            loginCodeErrNum = loginCodeErrNumStr.getCellByName("value").getInt(6);
        }

        Row initAllianceDonateCDStr = rowMap.get("initAllianceDonateCD");
        if (initAllianceDonateCDStr != null) {
            initAllianceDonateCD = initAllianceDonateCDStr.getCellByName("value").getInt(0);
        }

        Row flagInitCostMojoStr = rowMap.get("flagInitCostMojo");
        if (flagInitCostMojoStr != null) {
            flagInitCostMojo = flagInitCostMojoStr.getCellByName("value").getInt(100);
        }

        Row flagAddCostMojoStr = rowMap.get("flagAddCostMojo");
        if (flagAddCostMojoStr != null) {
            flagAddCostMojo = flagAddCostMojoStr.getCellByName("value").getInt(30);
        }

        Row flagMaxCostMojoStr = rowMap.get("flagMaxCostMojo");
        if (flagMaxCostMojoStr != null) {
            flagMaxCostMojo = flagMaxCostMojoStr.getCellByName("value").getInt(4000);
        }

        Row flagMojoToScoreStr = rowMap.get("flagMojoToScore");
        if (flagMojoToScoreStr != null)
            flagMojoToScore = flagMojoToScoreStr.getCellByName("value").getInt(5);

        Row allianceScoreOutfireRatioStr = rowMap.get("allianceScoreOutfireRatio");
        if (allianceScoreOutfireRatioStr != null)
            allianceScoreOutfireRatio = allianceScoreOutfireRatioStr.getCellByName("value").getInt(5);

        Row maxUserTagNumStr = rowMap.get("maxUserTagNum");
        if (maxUserTagNumStr != null)
            maxUserTagNum = maxUserTagNumStr.getCellByName("value").getInt(30);

        Row initBuild2Str = rowMap.get("initBuild2");
        if (initBuild2Str != null)
            parseInitBuilding2(initBuild2Str.getCellByName("value").getString());

        Row loginChatMsgNumStr = rowMap.get("loginChatMsgNum");
        if (loginChatMsgNumStr != null)
            loginChatMsgNum = loginChatMsgNumStr.getCellByName("value").getInt(1);

        Row maxTopicFollowNumStr = rowMap.get("maxTopicFollowNum");
        if (maxTopicFollowNumStr != null)
            maxTopicFollowNum = maxTopicFollowNumStr.getCellByName("value").getInt(30);

        Row noviceProtectCityLevelStr = rowMap.get("newbie_protec_gone");
        if (noviceProtectCityLevelStr != null) {
            noviceProtectCityLevel = ConfUtil.getDataLevel(noviceProtectCityLevelStr.getCellByName("value").getInt(7));
        }

        Row chatFrequencyStr = rowMap.get("chatFrequency");
        if (chatFrequencyStr != null) {
            chatFrequency = chatFrequencyStr.getCellByName("value").getInt(3);
        }

        Row allianceChiefExpireDayStr = rowMap.get("allianceChiefExpireDay");
        if (allianceChiefExpireDayStr != null) {
            allianceChiefExpireDay = allianceChiefExpireDayStr.getCellByName("value").getInt(3);
        }

        Row allianceMemberExpireDayStr = rowMap.get("allianceMemberExpireDay");
        if (allianceMemberExpireDayStr != null) {
            allianceMemberExpireDay = allianceMemberExpireDayStr.getCellByName("value").getInt(2);
        }

        Row familyNumStr = rowMap.get("familyNum");
        if (familyNumStr != null) {
            familyNum = familyNumStr.getCellByName("value").getInt(3);
        }

        Row rallyDurationListStr = rowMap.get("rallyDurationList");
        if (rallyDurationListStr != null) {
            rallyDurationList = GameUtility.convertStringToList(rallyDurationListStr.getCellByName("value").getString(), Integer.class);
        }

        Row artifactBossRallyDurationListStr = rowMap.get("dinosaurRallyDurationList");
        if (artifactBossRallyDurationListStr != null) {
            artifactBossRallyDurationList = GameUtility.convertStringToList(artifactBossRallyDurationListStr.getCellByName("value").getString(), Integer.class);
        }

        Row maxReportTimesStr = rowMap.get("maxReportTimes");
        if (maxReportTimesStr != null) {
            maxReportTimes = maxReportTimesStr.getCellByName("value").getInt(40);
        }

        Row seaShopRefreshIntervalStr = rowMap.get("seaShopRefreshTime");
        if (seaShopRefreshIntervalStr != null) {
            seaShopRefreshInterval = seaShopRefreshIntervalStr.getCellByName("value").getInt(8) * Time.Hour;
        }
        
        Row seaShopRefreshIntervalStr2 = rowMap.get("ZCoinShopRefreshTime");
        if (seaShopRefreshIntervalStr2 != null) {
            seaShopRefreshInterval2 = seaShopRefreshIntervalStr2.getCellByName("value").getInt(8) * Time.Hour;
        }
        
        Row endlessShopRefreshIntervalStr = rowMap.get("endless_shop_time");
        if (endlessShopRefreshIntervalStr != null) {
            endlessShopRefreshInterval = endlessShopRefreshIntervalStr.getCellByName("value").getInt() * Time.Hour;
        }

        Row changeKingdomMemberCDStr = rowMap.get("changeKingdomMemberCD");
        if (changeKingdomMemberCDStr != null) {
            changeKingdomMemberCD = changeKingdomMemberCDStr.getCellByName("value").getInt(4 * 3600);
        }

        Row chaggeKingdomNameCDStr = rowMap.get("chaggeKingdomNameCD");
        if (chaggeKingdomNameCDStr != null) {
            chaggeKingdomNameCD = chaggeKingdomNameCDStr.getCellByName("value").getInt(4 * 3600);
        }

        Row changeKingdomResourceCDStr = rowMap.get("changeKingdomResourceCD");
        if (changeKingdomResourceCDStr != null) {
            changeKingdomResourceCD = changeKingdomResourceCDStr.getCellByName("value").getInt(4 * 3600);
        }

        Row changeKingdomNameMojoStr = rowMap.get("changeKingdomNameMojo");
        if (changeKingdomNameMojoStr != null) {
            changeKingdomNameMojo = changeKingdomNameMojoStr.getCellByName("value").getInt(200);
        }

        Row maxReportAllianceTimesStr = rowMap.get("maxReportAllianceTimes");
        if (maxReportAllianceTimesStr != null) {
            maxReportAllianceTimes = maxReportAllianceTimesStr.getCellByName("value").getInt(10);
        }
        
        Row rallyRuinsOfflineLimitStr = rowMap.get("rallyRuinsOfflineLimit");
        if (rallyRuinsOfflineLimitStr != null) {
            rallyRuinsOfflineLimit = rallyRuinsOfflineLimitStr.getCellByName("value").getInt(3);
        }

        Row minMoveCityInTerritorySizeStr = rowMap.get("minMoveCityInTerritorySize");
        if (minMoveCityInTerritorySizeStr != null)
            minMoveCityInTerritorySize = minMoveCityInTerritorySizeStr.getCellByName("value").getInt(500);

        Row puppetWoundRateRow = rowMap.get("puppetWoundRate");
        if (puppetWoundRateRow != null)
            puppetWoundRate = puppetWoundRateRow.getCellByName("value").getInt(500);

        Row seaShopResetMojoStr = rowMap.get("seaShopResetMojo");
        if (seaShopResetMojoStr != null) {
            seaShopResetMojo = GameUtility.convertStringToList(seaShopResetMojoStr.getCellByName("value").getString(), Integer.class);
        }
        
        Row seaShopResetMojoStr2 = rowMap.get("ZCoinShopResetMojo");
        if (seaShopResetMojoStr2 != null) {
            seaShopResetMojo2 = GameUtility.convertStringToList(seaShopResetMojoStr2.getCellByName("value").getString(), Integer.class);
        }

        towerScore = rowMap.get("towerScore").getCellByName("value").getInt(5);
        kingdomScore = rowMap.get("kingdomScore").getCellByName("value").getInt(15);
        crownFightDuration = rowMap.get("crownFightDuration").getCellByName("value").getInt(3600);
        crownGuardDuration = rowMap.get("crownGuardDuration").getCellByName("value").getInt(3600);
        bindChannelMojoReward = rowMap.get("bindRewards").getCellByName("value").getInt(200);
        bindChannelMojoReward2 = rowMap.get("bindRewards2").getCellByName("value").getInt(200);
        eventMonsterCost = rowMap.get("eventMonsterCost").getCellByName("value").getInt(10);
        
        viceCityScore = rowMap.get("cityScore").getCellByName("value").getInt(5);
        viceCityScore2 = rowMap.get("cityScore2").getCellByName("value").getInt(10);
        viceCityScore3 = rowMap.get("cityScore3").getCellByName("value").getInt(20);
        viceCityWarDuration = rowMap.get("CityWarDuration").getCellByName("value").getInt(10800);

        Row transferServerTimeStr = rowMap.get("transferServerTime");
        if (transferServerTimeStr != null) {
            transferServerTime = transferServerTimeStr.getCellByName("value").getInt(2 * 24 * 3600);
        }

        Row kingdomWarAlliancePointUnitStr = rowMap.get("kingdomWarAlliancePointUnit");
        if (kingdomWarAlliancePointUnitStr != null)
            kingdomWarAlliancePointUnit = kingdomWarAlliancePointUnitStr.getCellByName("value").getInt(10);

        Row kingdomWarAlliancePointMaxStr = rowMap.get("kingdomWarAlliancePointMax");
        if (kingdomWarAlliancePointMaxStr != null)
            kingdomWarAlliancePointMax = kingdomWarAlliancePointMaxStr.getCellByName("value").getInt(500);

        Row kingdomWarResourceUnitStr = rowMap.get("kingdomWarResourceUnit");
        if (kingdomWarResourceUnitStr != null)
            kingdomWarResourceUnit = kingdomWarResourceUnitStr.getCellByName("value").getInt(350);

        Row kingdomWarResourceMaxStr = rowMap.get("kingdomWarResourceMax");
        if (kingdomWarResourceMaxStr != null)
            kingdomWarResourceMax = kingdomWarResourceMaxStr.getCellByName("value").getInt(1200000);
        
        
        Row viceCityWarAlliancePointUnitStr = rowMap.get("CityWarWarAlliancePointUnit");
        if (kingdomWarAlliancePointUnitStr != null)
            viceCityWarAlliancePointUnit = viceCityWarAlliancePointUnitStr.getCellByName("value").getInt(10);

        Row viceCityWarAlliancePointMaxStr = rowMap.get("CityWarWarAlliancePointMax");
        if (kingdomWarAlliancePointMaxStr != null)
            viceCityWarAlliancePointMax = viceCityWarAlliancePointMaxStr.getCellByName("value").getInt(500);

        Row viceCityWarResourceUnitStr = rowMap.get("CityWarWarResourceUnit");
        if (kingdomWarResourceUnitStr != null)
            viceCityWarResourceUnit = viceCityWarResourceUnitStr.getCellByName("value").getInt(350);

        Row viceCityWarResourceMaxStr = rowMap.get("CityWarWarResourceMax");
        if (kingdomWarResourceMaxStr != null)
            viceCityWarResourceMax = viceCityWarResourceMaxStr.getCellByName("value").getInt(1200000);

        Row allianceBossStartTimeStr = rowMap.get("allianceBossStartWeek");
        if (allianceBossStartTimeStr != null)
            allianceBossStartTime = allianceBossStartTimeStr.getCellByName("value").getInt(7);

        Row drawCityLevelStr = rowMap.get("drawCityLevel");
        if (drawCityLevelStr != null)
            drawCityLevel = ConfUtil.getDataLevel(drawCityLevelStr.getCellByName("value").getInt(10));

        Row drawLuckResetMojoStr = rowMap.get("drawLuckResetMojo");
        if (drawLuckResetMojoStr != null)
            drawLuckResetMojo = drawLuckResetMojoStr.getCellByName("value").getInt(100);

        Row PropsExpireRewardStr = rowMap.get("PropsExpireReward");
        if (PropsExpireRewardStr != null)
            PropsExpireReward = PropsExpireRewardStr.getCellByName("value").getString();

        Row retreatAbleTimeStr = rowMap.get("retreatAbleTime");
        if (retreatAbleTimeStr != null)
            retreatAbleTime = retreatAbleTimeStr.getCellByName("value").getInt(8);

        Row redFarmUnlockLevelStr = rowMap.get("redFarmUnlockLevel");
        if (redFarmUnlockLevelStr != null)
            redFarmUnlockLevel = ConfUtil.getDataLevel(redFarmUnlockLevelStr.getCellByName("value").getInt(9));

        Row redFarmProductionSpeedRateStr = rowMap.get("redFarmProductionSpeedRate");
        if (redFarmProductionSpeedRateStr != null)
            redFarmProductionSpeedRate = redFarmProductionSpeedRateStr.getCellByName("value").getInt(30);

        Row redFarmLevel1ProduceTimeStr = rowMap.get("redFarmLevel1ProduceTime");
        if (redFarmLevel1ProduceTimeStr != null)
            redFarmLevel1ProduceTime = redFarmLevel1ProduceTimeStr.getCellByName("value").getInt(3600);

        Row redFarmLevel2ProduceTimeStr = rowMap.get("redFarmLevel2ProduceTime");
        if (redFarmLevel2ProduceTimeStr != null)
            redFarmLevel2ProduceTime = redFarmLevel2ProduceTimeStr.getCellByName("value").getInt(3600 * 5);

        Row crossWarMinAlliancePowerStr = rowMap.get("crossWarMinAlliancePower");
        if (crossWarMinAlliancePowerStr != null)
            crossWarMinAlliancePower = crossWarMinAlliancePowerStr.getCellByName("value").getInt(35000000);

        Row serverLoopOpenTimeNotTranslateStr = rowMap.get("serverLoopOpenTimeNotTranslate");
        if (serverLoopOpenTimeNotTranslateStr != null)
            serverLoopOpenTimeNotTranslate = serverLoopOpenTimeNotTranslateStr.getCellByName("value").getInt(3);

        Row minChatLevelStr = rowMap.get("minChatLevel");
        if (minChatLevelStr != null)
            minChatLevel = ConfUtil.getDataLevel(minChatLevelStr.getCellByName("value").getInt(8));

        Row minActivityChatLevelStr = rowMap.get("minActivityChatLevel");
        if (minActivityChatLevelStr != null) {
            minActivityChatLevel = ConfUtil.getDataLevel(minActivityChatLevelStr.getCellByName("value").getInt(10));
        }

        Row transferResourceLimitNoPaidStr = rowMap.get("transferResourceLimitNoPaid");
        if (transferResourceLimitNoPaidStr != null)
            transferResourceLimitNoPaid = transferResourceLimitNoPaidStr.getCellByName("value").getInt(2000000);

        Row firstCrossWarScoreStr = rowMap.get("firstCrossWarScore");
        if (firstCrossWarScoreStr != null)
            firstCrossWarScore = firstCrossWarScoreStr.getCellByName("value").getInt(200);

        Row crossWarTruceIntervalStr = rowMap.get("crossWarTruceInterval");
        if (crossWarTruceIntervalStr != null)
            crossWarTruceInterval = crossWarTruceIntervalStr.getCellByName("value").getInt(12);

        Row minDonateMojoLevelStr = rowMap.get("minDonateMojoLevel");
        if (minDonateMojoLevelStr != null)
            minDonateMojoLevel = ConfUtil.getDataLevel(minDonateMojoLevelStr.getCellByName("value").getInt(10));

        Row maxChangeRelationTimesStr = rowMap.get("maxChangeRelationTimes");
        if (maxChangeRelationTimesStr != null)
            maxChangeRelationTimes = maxChangeRelationTimesStr.getCellByName("value").getInt(6);

        Row allianceBuildingBurnTimeRatioStr = rowMap.get("allianceBuildingBurnTimeRatio");
        if (allianceBuildingBurnTimeRatioStr != null)
            allianceBuildingBurnTimeRatio = allianceBuildingBurnTimeRatioStr.getCellByName("value").getInt(30);

        Row allianceBuildingMinBurnTimeStr = rowMap.get("allianceBuildingMinBurnTime");
        if (allianceBuildingMinBurnTimeStr != null)
            allianceBuildingMinBurnTime = allianceBuildingMinBurnTimeStr.getCellByName("value").getInt(30);

        Row joinAlliBattleTimeStr = rowMap.get("joinAlliBattleTime");
        if (joinAlliBattleTimeStr != null)
            joinAlliBattleTime = joinAlliBattleTimeStr.getCellByName("value").getInt(5);

        Row buildAllianceMajoCityCostStr = rowMap.get("buildAllianceMajoCityCost");
        if (buildAllianceMajoCityCostStr != null)
            buildAllianceMajoCityCost = buildAllianceMajoCityCostStr.getCellByName("value").getInt(2000);

        Row alliBattleOpenConditionStr = rowMap.get("alliBattleOpenCondition");
        if (alliBattleOpenConditionStr != null)
            alliBattleOpenCondition = alliBattleOpenConditionStr.getCellByName("value").getInt(12);

        Row maxAlliBattleTimesStr = rowMap.get("maxAlliBattleTimes");
        if (maxAlliBattleTimesStr != null)
            maxAlliBattleTimes = maxAlliBattleTimesStr.getCellByName("value").getInt(2);

        Row finishAlliBattleTimeStr = rowMap.get("finishAlliBattleTime");
        if (finishAlliBattleTimeStr != null)
            finishAlliBattleTime = finishAlliBattleTimeStr.getCellByName("value").getInt(30);

        Row alliBattleJoinTimeLimitStr = rowMap.get("allianceMemberJoinAlliBattleTimeLimit");
        if (alliBattleJoinTimeLimitStr != null)
            allianceMemberJoinAlliBattleTimeLimit = alliBattleJoinTimeLimitStr.getCellByName("value").getInt(7 * 24 * 60) * 60;

        Row maxAttackAlliBattleTimesStr = rowMap.get("maxAttackAlliBattleTimes");
        if (maxAttackAlliBattleTimesStr != null)
            maxAttackAlliBattleTimes = maxAttackAlliBattleTimesStr.getCellByName("value").getInt(2);

        Row AlliBattleLostRateStr = rowMap.get("AlliBattleLostRate");
        if (AlliBattleLostRateStr != null)
            alliBattleLostRate = AlliBattleLostRateStr.getCellByName("value").getInt(1000);

        Row AlliBattleWoundRateStr = rowMap.get("AlliBattleWoundRate");
        if (AlliBattleWoundRateStr != null)
            alliBattleWoundRate = AlliBattleWoundRateStr.getCellByName("value").getInt(1000);

        Row alliBattleCureRateStr = rowMap.get("AlliBattleCureRate");
        if (alliBattleCureRateStr != null)
            alliBattleCureRate = alliBattleCureRateStr.getCellByName("value").getInt(500);
        
        Row pveMarchtimeRateStr = rowMap.get("pve_marchtime_rate");
        if (pveMarchtimeRateStr != null)
            pveMarchtimeRate = pveMarchtimeRateStr.getCellByName("value").getFloat(1.5f);
        

        Row alliBattleRewardRatio1Str = rowMap.get("alliBattleRewardRatio1");
        if (alliBattleRewardRatio1Str != null)
            alliBattleRewardRatio1 = alliBattleRewardRatio1Str.getCellByName("value").getInt(3000);

        Row alliBattleRewardRatio2Str = rowMap.get("alliBattleRewardRatio2");
        if (alliBattleRewardRatio2Str != null)
            alliBattleRewardRatio2 = alliBattleRewardRatio2Str.getCellByName("value").getInt(50);

        Row alliBattleMinCityLevelStr = rowMap.get("alliBattleMinCityLevel");
        if (alliBattleMinCityLevelStr != null)
            alliBattleMinCityLevel = ConfUtil.getDataLevel(alliBattleMinCityLevelStr.getCellByName("value").getInt(12));

        alliRaidMinTerritory = rowMap.get("alliRaidMinTerritory").getCellByName("value").getInt(500);
        alliRaidTimesPerWeek = rowMap.get("alliRaidTimesPerWeek").getCellByName("value").getInt(3);
        alliRaidFinishTime = rowMap.get("alliRaidFinishTime").getCellByName("value").getInt(30);
        allianceMemberJoinAlliRaidTimeLimit = rowMap.get("allianceMemberJoinAlliRaidTimeLimit").getCellByName("value").getInt(1);
        alliRaidMinCityLevel = ConfUtil.getDataLevel(rowMap.get("alliRaidMinCityLevel").getCellByName("value").getInt(10));
        alliRaidLostRate = rowMap.get("alliRaidLostRate").getCellByName("value").getInt(1000);
        alliRaidWoundRate = rowMap.get("alliRaidWoundRate").getCellByName("value").getInt(1000);
        alliRaidCureRate = rowMap.get("alliRaidCureRate").getCellByName("value").getInt(500);
        alliRaidPersonalScoreRatio1 = rowMap.get("alliRaidPersonalScoreRatio1").getCellByName("value").getDouble(10);
        alliRaidPersonalScoreRatio2 = rowMap.get("alliRaidPersonalScoreRatio2").getCellByName("value").getDouble(1);
        alliRaidPersonalScoreRatio3 = rowMap.get("alliRaidPersonalScoreRatio3").getCellByName("value").getDouble(300000);
        alliRaidOpenTime = rowMap.get("alliRaidOpenTime").getCellByName("value").getInt(30);
        alliRaidBuffRefreshTime = rowMap.get("alliRaidBuffRefreshTime").getCellByName("value").getInt(30);
        alliRaidOpenCondition = rowMap.get("alliRaidOpenCondition").getCellByName("value").getInt(3);

        Row seaShopOpenCityLevelStr = rowMap.get("seaShopOpenCityLevel");
        if (seaShopOpenCityLevelStr != null)
            seaShopOpenCityLevel = ConfUtil.getDataLevel(seaShopOpenCityLevelStr.getCellByName("value").getInt(10));
        
        Row seaShopOpenCityLevelStr2 = rowMap.get("ZCoinShopOpenCityLevel");
        if (seaShopOpenCityLevelStr2 != null)
            seaShopOpenCityLevel2 = ConfUtil.getDataLevel(seaShopOpenCityLevelStr2.getCellByName("value").getInt(10));

        Row seaShopRefreshTimeLimitStr = rowMap.get("seaShopRefreshTimeLimit");
        if (seaShopRefreshTimeLimitStr != null)
            seaShopRefreshTimeLimit = seaShopRefreshTimeLimitStr.getCellByName("value").getInt(20);
        
        Row zCoinShopRefreshTimeLimitStr = rowMap.get("ZCoinShopRefreshTimeLimit");
        if (zCoinShopRefreshTimeLimitStr != null)
            zCoinShopRefreshTimeLimit = zCoinShopRefreshTimeLimitStr.getCellByName("value").getInt(20);

        Row drawLuckResetTimeLimitStr = rowMap.get("drawLuckResetTimeLimit");
        if (drawLuckResetTimeLimitStr != null)
            drawLuckResetTimeLimit = drawLuckResetTimeLimitStr.getCellByName("value").getInt(20);

        Row alliRaidRewardRatio1Str = rowMap.get("alliRaidRewardRatio1");
        if (alliRaidRewardRatio1Str != null)
            alliRaidRewardRatio1 = alliRaidRewardRatio1Str.getCellByName("value").getDouble(10);

        Row alliRaidRewardRatio2Str = rowMap.get("alliRaidRewardRatio2");
        if (alliRaidRewardRatio2Str != null)
            alliRaidRewardRatio2 = alliRaidRewardRatio2Str.getCellByName("value").getDouble(100);

        Row challengeRelicsCountStr = rowMap.get("challengeRelicsCount");
        if (challengeRelicsCountStr != null)
            challengeRelicsCount = challengeRelicsCountStr.getCellByName("value").getInt(1);
        Row magicCrystalOreOpenLimitStr = rowMap.get("magicCrystalOreOpenLimit");
        if (magicCrystalOreOpenLimitStr != null) {
            magicCrystalOreOpenLimit = ConfUtil.getDataLevel(magicCrystalOreOpenLimitStr.getCellByName("value").getInt(30));
        }
        Row initInactiveBuildsStr = rowMap.get("initInactiveBuilds");
        if (initInactiveBuildsStr != null)
            parseInitInactiveBuildings(initInactiveBuildsStr.getCellByName("value").getString());

        Row initGuardianConvertRateStr = rowMap.get("initGuardianConvertRate");
        if (initGuardianConvertRateStr != null) {
            initGuardianConvertRate = initGuardianConvertRateStr.getCellByName("value").getFloat(1.0f);
        }

        Row initGuardianLimitStr = rowMap.get("initGuardianLimit");
        if (initGuardianLimitStr != null) {
            initGuardianLimit = initGuardianLimitStr.getCellByName("value").getInt(1000);
        }

        Row initGuardianSoliderStr = rowMap.get("initGuardianSolider");
        if (initGuardianSoliderStr != null) {
            List<Integer> temp = GameUtility.convertStringToList(initGuardianSoliderStr.getCellByName("value").getString().replace(";", ","), Integer.class);
            for (int index = 0; index < temp.size(); index += 2) {
                int level = ConfUtil.getDataLevel(temp.get(index));
                int count = temp.get(index + 1);
                initGuardianSolider.put(level, count);
            }
        }

        Row resourceNodeKillRateRow = rowMap.get("resourceNodeKillScoreRate");
        if (resourceNodeKillRateRow != null) {
            resourceNodeKillScoreRate = resourceNodeKillRateRow.getCellByName("value").getFloat(1.0f);
        }

        Row alliVsAlliancePowerLimitStr = rowMap.get("alliVsAlliancePowerLimit");
        if (alliVsAlliancePowerLimitStr != null) {
            alliVsAlliancePowerLimit = alliVsAlliancePowerLimitStr.getCellByName("value").getInt(10);
        }

        Row alliVsBetListStr = rowMap.get("alliVsBetList");
        if (alliVsBetListStr != null) {
            alliVsBetList = GameUtility.convertStringToList(alliVsBetListStr.getCellByName("value").getString(), Integer.class);
        }

        Row alliVsBetRatio1Str = rowMap.get("alliVsBetRatio1");
        if (alliVsBetRatio1Str != null) {
            alliVsBetRatio1 = alliVsBetRatio1Str.getCellByName("value").getDouble();
        }

        Row alliVsBetRatio2Str = rowMap.get("alliVsBetRatio2");
        if (alliVsBetRatio2Str != null) {
            alliVsBetRatio2 = alliVsBetRatio2Str.getCellByName("value").getDouble();
        }

        Row alliVsBetRatio3Str = rowMap.get("alliVsBetRatio3");
        if (alliVsBetRatio3Str != null) {
            alliVsBetRatio3 = alliVsBetRatio3Str.getCellByName("value").getDouble();
        }

        Row alliVsBetCancelRatioStr = rowMap.get("alliVsBetCancelRatio");
        if (alliVsBetCancelRatioStr != null) {
            alliVsBetCancelRatio = alliVsBetCancelRatioStr.getCellByName("value").getInt(10);
        }

        Row alliBattleRetBaseMojoStr = rowMap.get("alliBattleRetBaseMojo");
        if (alliBattleRetBaseMojoStr != null) {
            alliBattleRetBaseMojo = alliBattleRetBaseMojoStr.getCellByName("value").getInt(100);
        }
        Row alliHieronOpenTechLevelStr = rowMap.get("alliHieronOpenTechLevel");
        if (alliHieronOpenTechLevelStr != null) {
            alliHieronOpenTechLevel = alliHieronOpenTechLevelStr.getCellByName("value").getInt(80);
        }

        Row prayerCardDonateRewardRatioStr = rowMap.get("prayerCardDonateRewardRatio");
        if (prayerCardDonateRewardRatioStr != null) {
            prayerCardDonateRewardRatio = prayerCardDonateRewardRatioStr.getCellByName("value").getInt(1);
        }

        Row alliVsBetCityLevelStr = rowMap.get("alliVsBetCityLevel");
        if (alliVsBetCityLevelStr != null) {
            alliVsBetCityLevel = ConfUtil.getDataLevel(alliVsBetCityLevelStr.getCellByName("value").getInt(10));
        }

        Row alliHealCostRatioStr = rowMap.get("alliHealCostRatio");
        if (alliHealCostRatioStr != null) {
            alliHealCostRatio = alliHealCostRatioStr.getCellByName("value").getFloat(0.1f);
        }

        Row kingdomCrossWarOpenWeekStr = rowMap.get("kingdomCrossWarOpenWeek");
        if (kingdomCrossWarOpenWeekStr != null) {
            kingdomCrossWarOpenWeek = kingdomCrossWarOpenWeekStr.getCellByName("value").getInt(20);
        }

        Row kingdomCrossWarAlliNumStr = rowMap.get("kingdomCrossWarAlliNum");
        if (kingdomCrossWarAlliNumStr != null) {
            kingdomCrossWarAlliNum = kingdomCrossWarAlliNumStr.getCellByName("value").getInt(5);
        }

        Row kingdomCrossWarGroupNumStr = rowMap.get("kingdomCrossWarGroupNum");
        if (kingdomCrossWarGroupNumStr != null) {
            kingdomCrossWarGroupNum = kingdomCrossWarGroupNumStr.getCellByName("value").getInt(6);
        }

        Row kingdomCrossWarDelcareWeekDayStr = rowMap.get("kingdomCrossWarDelcareWeekDay");
        if (kingdomCrossWarDelcareWeekDayStr != null) {
            kingdomCrossWarDelcareWeekDay = GameUtility.convertStringToList(kingdomCrossWarDelcareWeekDayStr.getCellByName("value").getString(), Integer.class);
        }

        Row randomTaskOpenLevelStr = rowMap.get("randomTaskOpenLevel");
        if (randomTaskOpenLevelStr != null) {
            randomTaskOpenLevel = ConfUtil.getDataLevel(randomTaskOpenLevelStr.getCellByName("value").getInt(12));
        }

        Row randomTaskrepeatedLimitStr = rowMap.get("randomTaskrepeatedLimit");
        if (randomTaskrepeatedLimitStr != null) {
            randomTaskrepeatedLimit = randomTaskrepeatedLimitStr.getCellByName("value").getInt(3);
        }

        Row randomTaskProportionStr = rowMap.get("randomTaskProportion");
        if (randomTaskProportionStr != null) {
            randomTaskProportion = GameUtility.convertStringToList(randomTaskProportionStr.getCellByName("value").getString(), Integer.class).toArray(new Integer[] {});
        }

        Row randomTaskCycleStr = rowMap.get("randomTaskCycle");
        if (randomTaskCycleStr != null) {
            randomTaskCycle = (int) (randomTaskCycleStr.getCellByName("value").getFloat(96.0f) * 3600);
        }

        Row randomTaskTriggerIntervalStr = rowMap.get("randomTaskTriggerInterval");
        if (randomTaskTriggerIntervalStr != null) {
            randomTaskTriggerInterval = (int) (randomTaskTriggerIntervalStr.getCellByName("value").getFloat(72.0f) * 3600);
        }

        Row kingdomCrossWarXpRatio1Str = rowMap.get("kingdomCrossWarXpRatio1");
        if (kingdomCrossWarXpRatio1Str != null) {
            kingdomCrossWarXpRatio1 = kingdomCrossWarXpRatio1Str.getCellByName("value").getDouble(4000);
        }
        Row kingdomCrossWarXpRatio2Str = rowMap.get("kingdomCrossWarXpRatio2");
        if (kingdomCrossWarXpRatio2Str != null) {
            kingdomCrossWarXpRatio2 = kingdomCrossWarXpRatio2Str.getCellByName("value").getDouble(600);
        }
        Row kingdomCrossWarRewardRatio1Str = rowMap.get("kingdomCrossWarRewardRatio1");
        if (kingdomCrossWarRewardRatio1Str != null) {
            kingdomCrossWarRewardRatio1 = kingdomCrossWarRewardRatio1Str.getCellByName("value").getDouble(1);
        }
        Row kingdomCrossWarRewardRatio2Str = rowMap.get("kingdomCrossWarRewardRatio2");
        if (kingdomCrossWarRewardRatio2Str != null) {
            kingdomCrossWarRewardRatio2 = kingdomCrossWarRewardRatio2Str.getCellByName("value").getDouble(1);
        }
        Row kingdomCrossWarRewardRatio3Str = rowMap.get("kingdomCrossWarRewardRatio3");
        if (kingdomCrossWarRewardRatio3Str != null) {
            kingdomCrossWarRewardRatio3 = kingdomCrossWarRewardRatio3Str.getCellByName("value").getDouble(1);
        }
        Row kingdomCrossWarRewardWinStr = rowMap.get("kingdomCrossWarRewardWin");
        if (kingdomCrossWarRewardWinStr != null) {
            kingdomCrossWarRewardWin = ConfUtil.parseRewardStr(kingdomCrossWarRewardWinStr.getCellByName("value").getString());
        }
        Row kingdomCrossWarRewardLoseStr = rowMap.get("kingdomCrossWarRewardLose");
        if (kingdomCrossWarRewardLoseStr != null) {
            kingdomCrossWarRewardLose = ConfUtil.parseRewardStr(kingdomCrossWarRewardLoseStr.getCellByName("value").getString());
        }

        Row dayDonatePrayerCountStr = rowMap.get("dayDonatePrayerCount");
        if (dayDonatePrayerCountStr != null) {
            dayDonatePrayerCount = dayDonatePrayerCountStr.getCellByName("value").getInt();
        }

        Row kingdomCrossWarPreviewTimeStr = rowMap.get("kingdomCrossWarPreviewTime");
        if (kingdomCrossWarPreviewTimeStr != null) {
            kingdomCrossWarPreviewTime = kingdomCrossWarPreviewTimeStr.getCellByName("value").getLong() * Time.Second;
        }
        Row kingdomCrossWarClearBlackLandTimeStr = rowMap.get("kingdomCrossWarClearBlackLandTime");
        if (kingdomCrossWarClearBlackLandTimeStr != null) {
            kingdomCrossWarClearBlackLandTime = kingdomCrossWarClearBlackLandTimeStr.getCellByName("value").getLong() * Time.Second;
        }
        Row kingdomCrossWarMoveCityTimeStr = rowMap.get("kingdomCrossWarMoveCityTime");
        if (kingdomCrossWarMoveCityTimeStr != null) {
            kingdomCrossWarMoveCityTime = kingdomCrossWarMoveCityTimeStr.getCellByName("value").getLong() * Time.Second;
        }
        Row kingdomCrossWarFightTimeStr = rowMap.get("kingdomCrossWarFightTime");
        if (kingdomCrossWarFightTimeStr != null) {
            kingdomCrossWarFightTime = kingdomCrossWarFightTimeStr.getCellByName("value").getLong() * Time.Second;
        }
        Row kingdomCrossWarEndViewTimeStr = rowMap.get("kingdomCrossWarEndViewTime");
        if (kingdomCrossWarEndViewTimeStr != null) {
            kingdomCrossWarEndViewTime = kingdomCrossWarEndViewTimeStr.getCellByName("value").getLong() * Time.Second;
        }

        Row kingdomCrossWarMinCityLevelStr = rowMap.get("kingdomCrossWarMinCityLevel");
        if (kingdomCrossWarMinCityLevelStr != null) {
            kingdomCrossWarMinCityLevel = ConfUtil.getDataLevel(kingdomCrossWarMinCityLevelStr.getCellByName("value").getInt());
        }

        Row soldierToUndeadBaseRateStr = rowMap.get("soldierToUndeadBaseRate");
        if (soldierToUndeadBaseRateStr != null) {
            soldierToUndeadBaseRate = soldierToUndeadBaseRateStr.getCellByName("value").getInt();
        }

        Row kingdomCrossWarKingdomNodeScoreStr = rowMap.get("kingdomCrossWarKingdomNodeScore");
        if (kingdomCrossWarKingdomNodeScoreStr != null) {
            kingdomCrossWarKingdomNodeScore = kingdomCrossWarKingdomNodeScoreStr.getCellByName("value").getInt(15);
        }

        Row kingdomCrossWarKingdomTowerScoreStr = rowMap.get("kingdomCrossWarKingdomTowerScore");
        if (kingdomCrossWarKingdomTowerScoreStr != null) {
            kingdomCrossWarKingdomTowerScore = kingdomCrossWarKingdomTowerScoreStr.getCellByName("value").getInt(5);
        }

        Row kingdomCrossWarAlliWinNotJoinRewardStr = rowMap.get("kingdomCrossWarAlliWinNotJoinReward");
        if (kingdomCrossWarAlliWinNotJoinRewardStr != null) {
            kingdomCrossWarAlliWinNotJoinReward = ConfUtil.parseRewardStr(kingdomCrossWarAlliWinNotJoinRewardStr.getCellByName("value").getString());
        }
        Row kingdomCrossWarAlliLoseNotJoinRewardStr = rowMap.get("kingdomCrossWarAlliLoseNotJoinReward");
        if (kingdomCrossWarAlliLoseNotJoinRewardStr != null) {
            kingdomCrossWarAlliLoseNotJoinReward = ConfUtil.parseRewardStr(kingdomCrossWarAlliLoseNotJoinRewardStr.getCellByName("value").getString());
        }

        Row alliTaskAlliBuildTimeStr = rowMap.get("alliTaskAlliBuildTime");
        if (alliTaskAlliBuildTimeStr != null) {
            alliTaskAlliBuildTime = alliTaskAlliBuildTimeStr.getCellByName("value").getInt(7);
        }

        Row alliTaskKillZombieNumStr = rowMap.get("alliTaskKillZombieNum");
        if (alliTaskKillZombieNumStr != null) {
            alliTaskKillZombieNum = alliTaskKillZombieNumStr.getCellByName("value").getInt(10);
        }

        Row alliTaskReward1Str = rowMap.get("alliTaskReward1");
        if (alliTaskReward1Str != null) {
            alliTaskReward1 = ConfUtil.parseRewardStr(alliTaskReward1Str.getCellByName("value").getString());
        }
        Row alliTaskReward2Str = rowMap.get("alliTaskReward2");
        if (alliTaskReward2Str != null) {
            alliTaskReward2 = ConfUtil.parseRewardStr(alliTaskReward2Str.getCellByName("value").getString());
        }
        Row alliTaskReward3Str = rowMap.get("alliTaskReward3");
        if (alliTaskReward3Str != null) {
            alliTaskReward3 = ConfUtil.parseRewardStr(alliTaskReward3Str.getCellByName("value").getString());
        }
        Row alliTaskAlliScoreStr = rowMap.get("alliTaskAlliScore");
        if (alliTaskAlliScoreStr != null) {
            alliTaskAlliScore = alliTaskAlliScoreStr.getCellByName("value").getInt(2000);
        }

        Row petOpenLevelStr = rowMap.get("petOpenLevel");
        if (petOpenLevelStr != null) {
            petOpenLevel = ConfUtil.getDataLevel(petOpenLevelStr.getCellByName("value").getInt(1));
        }

        Row petIncubateTimeStr = rowMap.get("petIncubateTime");
        if (petIncubateTimeStr != null) {
            petIncubateTime = petIncubateTimeStr.getCellByName("value").getInt();
        }

        Row petChangeMojoStr = rowMap.get("petChangeMojo");
        if (petChangeMojoStr != null) {
            petChangeMojo = petChangeMojoStr.getCellByName("value").getInt();
        }

        Row petChangeNameMojoStr = rowMap.get("petChangeNameMojo");
        if (petChangeNameMojoStr != null) {
            petChangeNameMojo = petChangeNameMojoStr.getCellByName("value").getInt();
        }

        Row petStaminaMaxStr = rowMap.get("petStaminaMax");
        if (petStaminaMaxStr != null) {
            petStaminaMax = petStaminaMaxStr.getCellByName("value").getInt();
        }

        Row petXPStaminaRateStr = rowMap.get("petXPStaminaRate");
        if (petXPStaminaRateStr != null) {
            petXPStaminaRate = petXPStaminaRateStr.getCellByName("value").getFloat();
        }

        Row petStaminaRecoverCDStr = rowMap.get("petStaminaRecoverCD");
        if (petStaminaRecoverCDStr != null) {
            petStaminaRecoverCD = petStaminaRecoverCDStr.getCellByName("value").getInt();
        }

        Row kingdomCrossWarAttackBaseRewardStr = rowMap.get("kingdomCrossWarAttackBaseReward");
        if (kingdomCrossWarAttackBaseRewardStr != null) {
            kingdomCrossWarAttackBaseReward = ConfUtil.parseRewardStr(kingdomCrossWarAttackBaseRewardStr.getCellByName("value").getString());
        }

        Row kingdomCrossWarDefenceBaseRewardStr = rowMap.get("kingdomCrossWarDefenceBaseReward");
        if (kingdomCrossWarDefenceBaseRewardStr != null) {
            kingdomCrossWarDefenceBaseReward = ConfUtil.parseRewardStr(kingdomCrossWarDefenceBaseRewardStr.getCellByName("value").getString());
        }

        Row petAttackStaminaCostStr = rowMap.get("petAttackStaminaCost");
        if (petAttackStaminaCostStr != null) {
            petAttackStaminaCost = petAttackStaminaCostStr.getCellByName("value").getInt(10);
        }

        Row petPveAttackStaminaCostStr = rowMap.get("petPveAttackStaminaCost");
        if (petPveAttackStaminaCostStr != null) {
            petPveAttackStaminaCost = petPveAttackStaminaCostStr.getCellByName("value").getInt(10);
        }

        Row prayerCardDonateJoinAllianceCDStr = rowMap.get("prayerCardDonateJoinAllianceCD");
        if (prayerCardDonateJoinAllianceCDStr != null) {
            prayerCardDonateJoinAllianceCD = prayerCardDonateJoinAllianceCDStr.getCellByName("value").getInt(10);
        }

        Row remKillOpenLevelStr = rowMap.get("remKillOpenLevel");
        if (remKillOpenLevelStr != null) {
            remKillOpenLevel = ConfUtil.getDataLevel(remKillOpenLevelStr.getCellByName("value").getInt(5));
        }

        Row remKillTimesStr = rowMap.get("remKillTimes");
        if (remKillTimesStr != null) {
            remKillTimes = remKillTimesStr.getCellByName("value").getInt(3);
        }

        Row badgeCityLevelStr = rowMap.get("badgeCityLevel");
        if (badgeCityLevelStr != null) {
            badgeCityLevel = ConfUtil.getDataLevel(badgeCityLevelStr.getCellByName("value").getInt(15));
        }

        Row minTowerLevelStr = rowMap.get("minTowerLevel");
        if (minTowerLevelStr != null) {
            minTowerLevel = ConfUtil.getDataLevel(minTowerLevelStr.getCellByName("value").getInt(15));
        }

        Row maxTowerPowerStr = rowMap.get("maxTowerPower");
        if (maxTowerPowerStr != null) {
            maxTowerPower = maxTowerPowerStr.getCellByName("value").getInt(100000);
        }

        Row maxAlliTowerPowerStr = rowMap.get("maxTowerPower1");
        if (maxAlliTowerPowerStr != null) {
            maxAlliTowerPower = maxAlliTowerPowerStr.getCellByName("value").getInt(1000000);
        }

        Row kingdomMemberRequestCityLevelStr = rowMap.get("kingdomMemberRequestCityLevel");
        if (kingdomMemberRequestCityLevelStr != null) {
            kingdomMemberRequestCityLevel = ConfUtil.getDataLevel(kingdomMemberRequestCityLevelStr.getCellByName("value").getInt(15));
        }
        Row kingdomMemberRequestDailyLimitStr = rowMap.get("kingdomMemberRequestDailyLimit");
        if (kingdomMemberRequestDailyLimitStr != null) {
            kingdomMemberRequestDailyLimit = kingdomMemberRequestDailyLimitStr.getCellByName("value").getInt(30);
        }

        Row spaceWarCityLevelStr = rowMap.get("stWarCityLevel");
        if (spaceWarCityLevelStr != null) {
            stWarCityLevel = ConfUtil.getDataLevel(spaceWarCityLevelStr.getCellByName("value").getInt(20));
        }
        Row spaceWarTopNAlliStr = rowMap.get("stWarTopNAlli");
        if (spaceWarTopNAlliStr != null) {
            stWarTopNAlli = spaceWarTopNAlliStr.getCellByName("value").getInt(10);
        }
        Row spaceWarFightTimeStr = rowMap.get("stWarFightTime");
        if (spaceWarFightTimeStr != null) {
            stWarFightTime = spaceWarFightTimeStr.getCellByName("value").getLong(86400) * Time.Second;
        }

        Row spaceWarOpenWeekStr = rowMap.get("stWarOpenWeek");
        if (spaceWarOpenWeekStr != null) {
            stWarOpenWeek = spaceWarOpenWeekStr.getCellByName("value").getInt(20);
        }

        Row stWarIntervalWeekStr = rowMap.get("stWarIntervalWeek");
        if (stWarIntervalWeekStr != null) {
            stWarIntervalWeek = stWarIntervalWeekStr.getCellByName("value").getInt(3);
        }

        Row stWarPrepareStartTimeStr = rowMap.get("stWarPrepareStartTime");
        if (stWarPrepareStartTimeStr != null) {
            stWarPrepareStartTime = stWarPrepareStartTimeStr.getCellByName("value").getInt(5);
        }

        Row stWarWinRewardStr = rowMap.get("stWarWinReward");
        if (stWarWinRewardStr != null) {
            stWarWinReward = ConfUtil.parseRewardStr(stWarWinRewardStr.getCellByName("value").getString());
        }

        Row stWarLoseRewardStr = rowMap.get("stWarLoseReward");
        if (stWarLoseRewardStr != null) {
            stWarLoseReward = ConfUtil.parseRewardStr(stWarLoseRewardStr.getCellByName("value").getString());
        }

        Row stWarMinRewradCityLevelLimitStr = rowMap.get("stWarMinRewradCityLevelLimit");
        if (stWarMinRewradCityLevelLimitStr != null) {
            stWarMinRewradCityLevelLimit = ConfUtil.getDataLevel(stWarMinRewradCityLevelLimitStr.getCellByName("value").getInt(10));
        }

        Row alliMissionRandomNumStr = rowMap.get("alliMissionRandomNum");
        if (alliMissionRandomNumStr != null) {
            alliMissionRandomNum = alliMissionRandomNumStr.getCellByName("value").getInt(2);
        }

        Row alliMissionCDStr = rowMap.get("alliMissionCD");
        if (alliMissionCDStr != null) {
            alliMissionCD = alliMissionCDStr.getCellByName("value").getInt(0);
        }

        Row alliMissionOpenStr = rowMap.get("alliMissionOpen");
        if (alliMissionOpenStr != null) {
            alliMissionOpen = alliMissionOpenStr.getCellByName("value").getInt(3);
        }

        Row summonMonsterCityLevelStr = rowMap.get("summonMonsterCityLevel");
        if (summonMonsterCityLevelStr != null) {
            summonMonsterCityLevel = ConfUtil.getDataLevel(summonMonsterCityLevelStr.getCellByName("value").getInt(15));
        }

        Row summonMonsterJoinAlliTimeStr = rowMap.get("summonMonsterJoinAlliTime");
        if (summonMonsterJoinAlliTimeStr != null) {
            summonMonsterJoinAlliTime = summonMonsterJoinAlliTimeStr.getCellByName("value").getInt(604800);
        }

        Row summonMonsterLiveTimeStr = rowMap.get("summonMonsterExpireTime");
        if (summonMonsterLiveTimeStr != null) {
            summonMonsterExpireTime = summonMonsterLiveTimeStr.getCellByName("value").getInt(86400);
        }

        Row summonMonsterCountLimitStr = rowMap.get("summonMonsterCountLimit");
        if (summonMonsterCountLimitStr != null) {
            summonMonsterCountLimit = summonMonsterCountLimitStr.getCellByName("value").getInt(10);
        }

        summonMonsterRallyMemberCount = getCell("summonMonsterAttackerLimit").getInt(5);

        Row summonMonsterWeightStr = rowMap.get("summonMonsterWeight");
        if (summonMonsterWeightStr != null) {
            summonMonsterWeight = ConfUtil.parseRewardStr(summonMonsterWeightStr.getCellByName("value").getString());
        }

        Row questionPoolRateStr = rowMap.get("questionPoolRate");
        if (questionPoolRateStr != null) {
            questionPoolRate = questionPoolRateStr.getCellByName("value").getInt();
        }
        Row redPackageTimeStr = rowMap.get("redPackageTime");
        if (redPackageTimeStr != null) {
            redPackageTime = redPackageTimeStr.getCellByName("value").getInt();
        }
        Row marchSpeedPackageTimeStr = rowMap.get("marchSpeedPackageTime");
        if (marchSpeedPackageTimeStr != null) {
            marchSpeedPackageTime = redPackageTimeStr.getCellByName("value").getInt();
        }
        Row redPackageMinCountStr = rowMap.get("redPackageMinCount");
        if (redPackageMinCountStr != null) {
            redPackageMinCount = redPackageMinCountStr.getCellByName("value").getInt();
        }

        treasureMineNodeRandom = Lists.newArrayList();

        Row treasureMineNodeRandomStr = rowMap.get("treasureMineNodeRandom");
        if (treasureMineNodeRandomStr != null) {
            treasureMineNodeRandom = GameUtility.convertStringToList(treasureMineNodeRandomStr.getCellByName("value").getString().replaceAll(";", ","), Integer.class);
        }
        Row treasureMineJoinAlliTimeStr = rowMap.get("treasureMineJoinAlliTime");
        if (treasureMineJoinAlliTimeStr != null) {
            treasureMineJoinAlliTime = treasureMineJoinAlliTimeStr.getCellByName("value").getInt(604800);
        }
        Row treasureMineCityLevelStr = rowMap.get("treasureMineCityLevel");
        if (treasureMineCityLevelStr != null) {
            treasureMineCityLevel = ConfUtil.getDataLevel(treasureMineCityLevelStr.getCellByName("value").getInt(5));
        }
        Row treasureMineTimesPerDayStr = rowMap.get("treasureMineTimesPerDay");
        if (treasureMineTimesPerDayStr != null) {
            treasureMineTimesPerDay = treasureMineTimesPerDayStr.getCellByName("value").getInt(10);
        }
        Row treasuerMineExpireTimeStr = rowMap.get("treasuerMineExpireTime");
        if (treasuerMineExpireTimeStr != null) {
            treasuerMineExpireTime = treasuerMineExpireTimeStr.getCellByName("value").getInt(604800);
        }

        Row monthCardUserTagNumStr = rowMap.get("monthCardUserTagNum");
        if (monthCardUserTagNumStr != null) {
            monthCardUserTagNum = monthCardUserTagNumStr.getCellByName("value").getInt(50);
        }

        Row monthCardRefreshTimeStr = rowMap.get("monthCardRefreshTime");
        if (monthCardRefreshTimeStr != null) {
            monthCardRefreshTime = monthCardRefreshTimeStr.getCellByName("value").getInt(28800);
        }

        Row monthCardShopItemsStr = rowMap.get("monthCardShopItems");
        if (monthCardShopItemsStr != null) {
            monthCardShopItems = monthCardShopItemsStr.getCellByName("value").getInt(4);
        }

        Row commentFrequencyStr = rowMap.get("commentFrequency");
        if (commentFrequencyStr != null) {
            commentFrequency = commentFrequencyStr.getCellByName("value").getInt(10);
        }

        Row shareLinkRewardsStr = rowMap.get("shareLinkRewards");
        if (shareLinkRewardsStr != null) {
            shareLinkRewards = ConfUtil.parseRewardStr(shareLinkRewardsStr.getCellByName("value").getString());
        }
        Row shareLinkTimeStr = rowMap.get("shareLinkTime");
        if (shareLinkTimeStr != null) {
            shareLinkTime = shareLinkTimeStr.getCellByName("value").getInt(28800);
        }
        Row chatOnTopStr = rowMap.get("chatOnTop");
        if (chatOnTopStr != null) {
            chatOnTop = ConfUtil.getDataLevel(chatOnTopStr.getCellByName("value").getInt(10));
        }

        Row visitFbLevelStr = rowMap.get("visitFbLevel");
        if (visitFbLevelStr != null) {
            visitFbLevel = ConfUtil.getDataLevel(visitFbLevelStr.getCellByName("value").getInt(10));
        }

        Row pveOpenLevelStr = rowMap.get("pveOpenLevel");
        if (pveOpenLevelStr != null) {
            pveOpenLevel = ConfUtil.getDataLevel(pveOpenLevelStr.getCellByName("value").getInt(10));
        }

        Row pveCloseTimeStr = rowMap.get("pveCloseTime");
        if (pveCloseTimeStr != null) {
            pveCloseTime = pveCloseTimeStr.getCellByName("value").getInt(30);
        }

        Row expiredPropsStr = rowMap.get("expiredProps");
        if (expiredPropsStr != null) {
            this.expiredProps = GameUtility.convertStringToList(expiredPropsStr.getCellByName("value").getString(), Integer.class);
        }

        Row specialShopOpenLevelStr = rowMap.get("shopinOpenLevel");
        if (specialShopOpenLevelStr != null) {
            this.shopinOpenLevel = ConfUtil.getDataLevel(specialShopOpenLevelStr.getCellByName("value").getInt(8));
        }

        Row shopinBuyLimitStr = rowMap.get("shopinBuyLimit");
        if (shopinBuyLimitStr != null) {
            this.shopinBuyLimit = shopinBuyLimitStr.getCellByName("value").getInt(200);
        }
        Row shopinMojoStr = rowMap.get("shopinMojo");
        if (shopinMojoStr != null) {
            this.shopinMojo = shopinMojoStr.getCellByName("value").getInt(2);
        }
        Row shopinRisingRangeMinMojoStr = rowMap.get("shopinRisingRangeMinMojo");
        if (shopinRisingRangeMinMojoStr != null) {
            shopinRisingRangeMinMojo = shopinRisingRangeMinMojoStr.getCellByName("value").getInt(30);
        }
        Row shopinRisingRangeMaxMojoStr = rowMap.get("shopinRisingRangeMaxMojo");
        if (shopinRisingRangeMaxMojoStr != null) {
            shopinRisingRangeMaxMojo = shopinRisingRangeMaxMojoStr.getCellByName("value").getInt(60);
        }

        Row shopinRisingRangeMinFreeStr = rowMap.get("shopinRisingRangeMinFree");
        if (shopinRisingRangeMinFreeStr != null) {
            shopinRisingRangeMinFree = shopinRisingRangeMinFreeStr.getCellByName("value").getInt(10);
        }
        Row shopinRisingRangeMaxFreeStr = rowMap.get("shopinRisingRangeMaxFree");
        if (shopinRisingRangeMaxFreeStr != null) {
            shopinRisingRangeMaxFree = shopinRisingRangeMaxFreeStr.getCellByName("value").getInt(30);
        }
        Row shopinRisingHighEnergeOreValueStr = rowMap.get("shopinRisingHighEnergeOreValue");
        if (shopinRisingHighEnergeOreValueStr != null) {
            shopinRisingHighEnergeOreValue = shopinRisingHighEnergeOreValueStr.getCellByName("value").getInt(1);
        }
        
        Row shopinCritFreeStr = rowMap.get("shopinCritFree");
        if (shopinCritFreeStr != null) {
            shopinCritFree = GameUtility.convertStringToList(shopinCritFreeStr.getCellByName("value").getString().replaceAll(";", ","), Integer.class);
        }
        Row shopinCritMojoStr = rowMap.get("shopinCritMojo");
        if (shopinCritMojoStr != null) {
            shopinCritMojo = GameUtility.convertStringToList(shopinCritMojoStr.getCellByName("value").getString().replaceAll(";", ","), Integer.class);
        }
        Row shopinCritExtraStr = rowMap.get("shopinCritExtra");
        if (shopinCritExtraStr != null) {
            shopinCritExtra = GameUtility.convertStringToList(shopinCritExtraStr.getCellByName("value").getString().replaceAll(";", ","), Integer.class);
        }
        Row shopinCritExtraRewardStr = rowMap.get("shopinCritExtraReward");
        if (shopinCritExtraRewardStr != null) {
            shopinCritExtraReward = GameUtility.convertStringToList(shopinCritExtraRewardStr.getCellByName("value").getString().replaceAll(";", ","), Integer.class);
        }

        Row bindIDCardTimeLimitRow = rowMap.get("bindIDCardTimeLimit");
        if (bindIDCardTimeLimitRow != null) {
            String bindIDCardTimeLimitStr = bindIDCardTimeLimitRow.getCellByName("value").getString("");
            if (!bindIDCardTimeLimitStr.equals("")) {
                bindIDCardTimeLimit = GameUtility.convertStringToList(bindIDCardTimeLimitStr, Integer.class);
            }
        }
        Row IDCardBindDailyLimitRow = rowMap.get("IDCardBindCountDailyLimit");
        if (IDCardBindDailyLimitRow != null) {
            IDCardBindDailyLimit = IDCardBindDailyLimitRow.getCellByName("value").getInt();
        }

        Row crossWarGuaranteeRewardsStr = rowMap.get("crossWarGuaranteeRewards");
        if (crossWarGuaranteeRewardsStr != null) {
            crossWarGuaranteeRewards = ConfUtil.parseRewardStr(crossWarGuaranteeRewardsStr.getCellByName("value").getString());
        }

        Row atkAlliBuildMinNumStr = rowMap.get("atkAlliBuildMinNum");
        if (atkAlliBuildMinNumStr != null) {
            atkAlliBuildMinNum = atkAlliBuildMinNumStr.getCellByName("value").getInt(1000);
        }
        
        Row stageTaskConditionStr = rowMap.get("stageTaskCondition");
        if (stageTaskConditionStr != null) {
            stageTaskCondition = GameUtility.convertStringToList(stageTaskConditionStr.getCellByName("value").getString(), Integer.class);
        }
        
        Row rankingOrderMarchingArmsStr = rowMap.get("rankingOrderMarchingArms");
        if (rankingOrderMarchingArmsStr != null) {
            rankingOrderMarchingArms = GameUtility.convertStringToList(rankingOrderMarchingArmsStr.getCellByName("value").getString(), Integer.class);
        }
        Row alliShopReplenishmentTimeStr = rowMap.get("alliShopReplenishmentTime");
        if (alliShopReplenishmentTimeStr != null) {
            alliShopReplenishmentTime = alliShopReplenishmentTimeStr.getCellByName("value").getInt(300);
        }

        Row maxWearAchieveNumStr = rowMap.get("maxWearAchieveNum");
        if (maxWearAchieveNumStr != null) {
            maxWearAchieveNum = maxWearAchieveNumStr.getCellByName("value").getInt(4);
        }

        Map<Integer, Integer> heroQuaItemGidMap = Maps.newHashMap();
        GameUtility.convertStringToIntMap(rowMap.get("heroSuperQualityItem").getCellByName("value").getString()).forEach((gid, rank) -> {
            heroQuaItemGidMap.put(rank, gid);
        });
        heroSuperQualityItem = heroQuaItemGidMap;

        heroSuperQualityItemRatio = rowMap.get("heroSuperQualityItemRatio").getCellByName("value").getDouble(1.0D);
        List<Integer> costNumList = GameUtility.splitAsIntegerList(rowMap.get("heroSuperQualityItemCost").getCellByName("value").getString(), ",");
        Collections.sort(costNumList);
        heroSuperQualityItemCostMap.put(GameEnums.HeroSuperAttriTag.T3_S.id(), costNumList.get(0));
        heroSuperQualityItemCostMap.put(GameEnums.HeroSuperAttriTag.T4_SS.id(), costNumList.get(1));
        heroSuperQualityItemCostMap.put(GameEnums.HeroSuperAttriTag.T5_SSS.id(), costNumList.get(2));

        heroPieceReturn = rowMap.get("heroPieceReturn").getCellByName("value").getFloat(0.5f);
        heroExpReturn = rowMap.get("heroExpReturn").getCellByName("value").getFloat(0.85f);
        heroSkillExpReturn = rowMap.get("heroSkillExpReturn").getCellByName("value").getFloat(0.85f);
        
        Row heroSkilldestroyReturnsStr = rowMap.get("heroSkilldestroyReturn");
        if(heroSkilldestroyReturnsStr != null){
            heroSkilldestroyReturns = ConfUtil.parseRewardStr(heroSkilldestroyReturnsStr.getCellByName("value").getString());
        }
        heroStarNeedLevel = GameUtility.splitAsIntegerList(rowMap.get("heroStarNeedLevel").getCellByName("value").getString(), ",");
        for (int i = 0; i < heroStarNeedLevel.size(); ++i) {
            int v = heroStarNeedLevel.get(i);
            v = ConfUtil.getDataLevel(v);
            heroStarNeedLevel.set(i, v);
        }
        String heroNumNeedLevelStr = rowMap.get("heroNumNeedLevel").getCellByName("value").getString();
        if (heroNumNeedLevelStr != null) {
            String[] typeStr = StringUtils.split(heroNumNeedLevelStr, ";");
            for (int i = 0; i < typeStr.length; i++) {
                List<Integer> lvs = GameUtility.splitAsIntegerList(typeStr[i], ",");
                for (int j = 0; j < lvs.size(); j++) {
                    int v = lvs.get(j);
                    if (v >= 0) {
                        v = ConfUtil.getDataLevel(v);
                    }
                    lvs.set(j, v);
                }
                heroNumNeedLevel.put(i + 1, lvs);
            }
        }
        heroNumNeedLevelForClient = GameUtility.splitAsIntegerList(rowMap.get("heroNumNeedLevel").getCellByName("value").getString().replace(";", ","), ",");
        for(int i = 0; i < heroNumNeedLevelForClient.size();++i){
            int v = heroNumNeedLevelForClient.get(i);
            if (v >= 0) {
                v = ConfUtil.getDataLevel(v);
            }
            heroNumNeedLevelForClient.set(i, v);
        }
        
        heroSkillNeedStar = GameUtility.splitAsIntegerList(rowMap.get("heroSkillNeedStar").getCellByName("value").getString(), ",");
//        for(int i = 0; i < heroSkillNeedStar.size();++i){
//            int v = heroSkillNeedStar.get(i);
//            v = ConfUtil.getDataLevel(v);
//            heroSkillNeedStar.set(i, v);
//        }
        
//        heroStarLimitLevel = GameUtility.splitAsIntegerList(rowMap.get("heroStarLimitLevel").getCellByName("value").getString(), ",");
//        for(int i = 0; i < heroStarLimitLevel.size();++i){
//            int v = heroStarLimitLevel.get(i);
//            v = ConfUtil.getDataLevel(v);
//            heroStarLimitLevel.set(i, v);
//        }
        heroMaxLevel = rowMap.get("heroMaxLevel").getCellByName("value").getInt();
        
        heroStarLimitSkillLevel = GameUtility.splitAsIntegerList(rowMap.get("heroStarLimitSkillLevel").getCellByName("value").getString(), ",");
        for(int i = 0; i < heroStarLimitSkillLevel.size();++i){
            int v = heroStarLimitSkillLevel.get(i);
            v = ConfUtil.getDataLevel(v);
            heroStarLimitSkillLevel.set(i, v);
        }
        heroSuperAttributeNeedPiece = GameUtility.splitAsIntegerList(rowMap.get("heroSuperQualityNeedPiece").getCellByName("value").getString(), ",");
        for (int i = 0; i < heroSuperAttributeNeedPiece.size(); i++) {
            int v = heroSuperAttributeNeedPiece.get(i);
            heroSuperAttributeNeedPiece.set(i, v);
        }
        heroExpToSuperAttributeExp = rowMap.get("heroExpToSuperQualityExp").getCellByName("value").getFloat();
        heroSkillExpToSuperAttributeExp = rowMap.get("heroSkillExpToSuperQualityExp").getCellByName("value").getFloat();
        heroHighRecruitC = rowMap.get("heroHighRecruitC").getCellByName("value").getInt();
        heroHighRecruitD = rowMap.get("heroHighRecruitD").getCellByName("value").getInt();
        heroHighRecruitE = rowMap.get("heroHighRecruitE").getCellByName("value").getInt();
        commonRecruitCost = rowMap.get("commonRecruitCost").getCellByName("value").getInt();
        seniorRecruitCost = rowMap.get("seniorRecruitCost").getCellByName("value").getInt();
        refugeeCoverRatio = rowMap.get("RefugeeCover").getCellByName("value").getFloat();
        String commonRecruitFirst = rowMap.get("commonRecruit_First").getCellByName("Value").getString();
        if (!StringUtils.isEmpty(commonRecruitFirst)) {
            firstCommonRecruitGids = GameUtility.convertStringArrayToIntegerList(commonRecruitFirst.split(";"));
        }
        buffBuildingsNumberLimit = rowMap.get("BUFFBuildingsNumberLimit").getCellByName("value").getInt(5);
        String refugeeLossRatioStr = rowMap.get("RefugeeLoss").getCellByName("value").getString();
        if (refugeeLossRatioStr.endsWith(";")) {
            refugeeLossRatioStr = refugeeLossRatioStr.substring(0, refugeeLossRatioStr.length() - 1);
        }
        {
            String[] parts = refugeeLossRatioStr.split(",");
            refugeeLossRatioA = Float.parseFloat(parts[0]);
            refugeeLossRatioB = Float.parseFloat(parts[1]);
        }

        alliancewallOutfireMojo = rowMap.get("alliancewallOutfireMojo").getCellByName("value").getInt();
        alliancewallDamageRecoverMojo = rowMap.get("alliancewallDamageRecoverMojo").getCellByName("value").getFloat();
        oreCountToOreCount2Stage = ConfUtil.getDataLevel(rowMap.get("oreCountToOreCount2").getCellByName("value").getInt());

        Row weekCardLeftDayStr = rowMap.get("weekCardLeftDay");
        if (weekCardLeftDayStr != null) {
            weekCardLeftDay = weekCardLeftDayStr.getCellByName("value").getInt(27);
        }
        Row weekCardVipMonthScoreStr = rowMap.get("weekCardVipMonthScore");
        if (weekCardVipMonthScoreStr != null) {
            weekCardVipMonthScore = weekCardVipMonthScoreStr.getCellByName("value").getInt(100);
        }
        Row weekCardVipWeekScoreStr = rowMap.get("weekCardVipWeekScore");
        if (weekCardVipWeekScoreStr != null) {
            weekCardVipWeekScore = weekCardVipWeekScoreStr.getCellByName("value").getInt(20);
        }
        Row weekCardCheckDayStr = rowMap.get("weekCardCheckDay");
        if (weekCardCheckDayStr != null) {
            weekCardCheckDay = weekCardCheckDayStr.getCellByName("value").getInt(7);
        }
        Row weekCardDescScoreStr = rowMap.get("weekCardDescScore");
        if (weekCardDescScoreStr != null) {
            weekCardDescScore = weekCardDescScoreStr.getCellByName("value").getInt(100);
        }

        Row weekCardMaxXpStr = rowMap.get("weekCardMaxXp");
        if (weekCardMaxXpStr != null) {
            weekCardMaxXp = weekCardMaxXpStr.getCellByName("value").getInt(1000);
        }
        
        Row phaseTaskOpenlevelStr = rowMap.get("phase_task_openlevel");
        if (phaseTaskOpenlevelStr != null) {
            phaseTaskOpenlevel = phaseTaskOpenlevelStr.getCellByName("value").getInt();
        }
        
        Row extraBuildQueueTipLevelStr = rowMap.get("extraBuildQueueTipLevel");
        if (extraBuildQueueTipLevelStr != null) {
            extraBuildQueueTipLevel = extraBuildQueueTipLevelStr.getCellByName("value").getInt();
        }

        Row remkillSpeedRateRow = rowMap.get("remKill_speed_rate");
        if (remkillSpeedRateRow != null) {
            remKillSpeedRate = remkillSpeedRateRow.getCellByName("value").getFloat();
        }

        Row alliFlyCityCenterRow = rowMap.get("alli_flyCity_center");
        if (alliFlyCityCenterRow != null) {
            alliFlyCityCenterDistance = alliFlyCityCenterRow.getCellByName("value").getInt();
        }

        Row alliFlyCityOwnerRow = rowMap.get("alli_flyCity_owner");
        if (alliFlyCityOwnerRow != null) {
            alliFlyCityOwnerDistance = alliFlyCityOwnerRow.getCellByName("value").getInt();
        }

        Row killPointRatioStr = rowMap.get("killPointRatio");
        if (killPointRatioStr != null) {
            String values = killPointRatioStr.getCellByName("value").getString();
            if (!StringUtils.isEmpty(values)) {
                String[] arr = values.split(";");
                List<Float> fList = new ArrayList<Float>();
                for (String ar : arr) {
                    if (!StringUtils.isEmpty(ar)) {
                        fList.add(Float.valueOf(ar));
                    }
                }
                killPointRatio = fList;
            }
        }

        Row assistDefenseMinTroopsStr = rowMap.get("assistDefenseMinTroops");
        if (assistDefenseMinTroopsStr != null) {
            assistDefenseMinTroops = assistDefenseMinTroopsStr.getCellByName("value").getInt(5000);
        }

        Row highEnergeOreOpenLevelRow = rowMap.get("SuperMineUnlockLvl");
        if (highEnergeOreOpenLevelRow != null) {
            highEnergeOreOpenLevel = ConfUtil.getDataLevel(highEnergeOreOpenLevelRow.getCellByName("value").getInt(5));
        }

        Row highEnergeOreFarmTimeRow = rowMap.get("SuperMineTime");
        if (highEnergeOreFarmTimeRow != null) {
            highEnergeOreFarmTime = highEnergeOreFarmTimeRow.getCellByName("value").getInt(0);
        }
        
        Row god_rewards_numRow = rowMap.get("god_rewards_num");
        if (god_rewards_numRow != null) {
            godRewardsNum = god_rewards_numRow.getCellByName("value").getInt(0);
        }
        
        Row god_rewards_maxRow = rowMap.get("god_rewards_max");
        if (god_rewards_maxRow != null) {
            godRewardsMax = god_rewards_maxRow.getCellByName("value").getInt(0);
        }
        
        Row godRewardsStr = rowMap.get("god_rewards");
        if (godRewardsStr != null) {
            godRewards = ConfUtil.parseRewardStr(godRewardsStr.getCellByName("value").getString());
        }
        
        Row diligencePackageGiftsStr = rowMap.get("god_rewards_ally");
        if (diligencePackageGiftsStr != null) {
            diligencePackageGifts = GameUtility.convertStringToList(diligencePackageGiftsStr.getCellByName("value").getString().replace(";", ","), Integer.class);
        }
        
        Row godRewardsZcoinStr = rowMap.get("god_rewards_zcoin");
        if (godRewardsZcoinStr != null) {
            godRewardsZcoin = GameUtility.convertStringToList(godRewardsZcoinStr.getCellByName("value").getString().replace(";", ","),Integer.class);
        }


        Row activityNpcDayStr = rowMap.get("ActivityNpcDay");
        if (activityNpcDayStr != null) {
            this.activityNpcDays = GameUtility.splitAsIntegerList(activityNpcDayStr.getCellByName("value").getString(), ";");
        }
        
        Row shareEquipMojoStr = rowMap.get("shareEquipMojo");
        if (shareEquipMojoStr != null) {
            shareEquipMojo = shareEquipMojoStr.getCellByName("value").getInt(100);
        }
        
        Row shareHeroMojoStr = rowMap.get("shareHeroMojo");
        if (shareHeroMojoStr != null) {
            shareHeroMojo = shareHeroMojoStr.getCellByName("value").getInt(100);
        }
        
        Row shareAssessedPowerMojoStr = rowMap.get("shareStrengthMojo");
        if (shareAssessedPowerMojoStr != null) {
            shareAssessedPowerMojo = shareAssessedPowerMojoStr.getCellByName("value").getInt(10);
        }
        
        Row acceptHelpCountStr = rowMap.get("acceptHelpCount");
        if (acceptHelpCountStr != null) {
            acceptHelpCount = acceptHelpCountStr.getCellByName("value").getInt(10);
        }

        Row worldBossAttackCountRow = rowMap.get("queen_attack_times");
        if (worldBossAttackCountRow != null) {
            worldBossAttackCount = worldBossAttackCountRow.getCellByName("value").getInt(10);
        }

        Row worldBossAttackMarchTimeRow = rowMap.get("queen_move_time");
        if (worldBossAttackMarchTimeRow != null) {
            worldBossAttackMarchTime = worldBossAttackMarchTimeRow.getCellByName("value").getInt(60);
        }
        
        Row visitNpcMarchTimeRow = rowMap.get("visitNpc_move_time");
        if (visitNpcMarchTimeRow != null) {
            visitNpcMarchTime = visitNpcMarchTimeRow.getCellByName("value").getInt(60);
        }

        Row worldBossPosRow = rowMap.get("queen_coordinate");
        if (worldBossPosRow != null) {
            Integer[] array = GameUtility.splitAsIntegerArray(worldBossPosRow.getCellByName("value").getString().replaceAll(";", ","), ",");
            worldBossPos = new ArrayList<int[]>();
            for (int i = 0; i < array.length; i += 2) {
                int x = array[i];
                int y = array[i + 1];
                worldBossPos.add(new int[] { x, y });
            }
        }

        Row remKillCostRow = rowMap.get("dailyCounterpartCost");
        if (remKillCostRow != null) {
            remKillCost = remKillCostRow.getCellByName("value").getInt(10);
        }
        
        Row drillFieldMaxNumStr = rowMap.get("drillFieldMaxNum");
        if (drillFieldMaxNumStr != null) {
            drillFieldMaxNum = drillFieldMaxNumStr.getCellByName("value").getInt(3000);
        }

        this.worldBossDamageRewardConf = new WorldBossDamageRewardConf(rowMap.get("queen_demage_rewards1").getCellByName("value").getString(),
                rowMap.get("queen_demage_rewards2").getCellByName("value").getString(), rowMap.get("queen_demage_rewards3").getCellByName("value").getString());

        this.worldBossNewDamageRewardConf = new WorldBossDamageRewardConf(rowMap.get("queen_demage1_rewards1").getCellByName("value").getString(),
                rowMap.get("queen_demage1_rewards2").getCellByName("value").getString(),
                rowMap.get("queen_demage1_rewards3").getCellByName("value").getString());

        this.dungeonExplorerZombieMonsterDamageRewardConf = new DungeonExplorerZombieMonsterDamageRewardConf(rowMap.get("zombieMonster_demage_rewards1").getCellByName("value").getString(),
                rowMap.get("zombieMonster_demage_rewards2").getCellByName("value").getString(),
                rowMap.get("zombieMonster_demage_rewards3").getCellByName("value").getString());

        Row warriorUpgradeCityLevelStr = rowMap.get("warriorUpgradeCityLevel");
        if (warriorUpgradeCityLevelStr != null) {
            this.warriorUpgradeCityLevel = ConfUtil.getDataLevel(warriorUpgradeCityLevelStr.getCellByName("value").getInt());
        }

        Row worldBossWoundRateStr = rowMap.get("queen_wounded_rate");
        if (worldBossWoundRateStr != null) {
            this.worldBossWoundRate = worldBossWoundRateStr.getCellByName("value").getFloat();
        }
        
        Row bigIronMineRefRefreshReductionLevelStr = rowMap.get("BigIronMineRefRefreshReductionLevel");
        if (bigIronMineRefRefreshReductionLevelStr != null) {
            this.bigIronMineRefRefreshReductionLevel = ConfUtil.getDataLevel(bigIronMineRefRefreshReductionLevelStr.getCellByName("value").getInt());
        }
        
        Row bigIronMineRefRefreshReductionPeopleStr = rowMap.get("BigIronMineRefRefreshReductionPeople");
        if (bigIronMineRefRefreshReductionPeopleStr != null) {
            bigIronMineRefRefreshReductionPeople = GameUtility.convertStringToList(bigIronMineRefRefreshReductionPeopleStr.getCellByName("value").getString(),Integer.class);
        }
       
        
        Row bigIronMineRefRefreshReductionratioStr = rowMap.get("BigIronMineRefRefreshReductionratio");
        if (bigIronMineRefRefreshReductionratioStr != null) {
            bigIronMineRefRefreshReductionratio = GameUtility.convertStringToList(bigIronMineRefRefreshReductionratioStr.getCellByName("value").getString(),Float.class);
        }
        
        Row bigStoneMineRefRefreshReductionLevelStr = rowMap.get("BigStoneMineRefRefreshReductionLevel");
        if (bigStoneMineRefRefreshReductionLevelStr != null) {
            this.bigStoneMineRefRefreshReductionLevel = ConfUtil.getDataLevel(bigStoneMineRefRefreshReductionLevelStr.getCellByName("value").getInt());
        }
        
        Row bigStoneMineRefRefreshReductionPeopleStr = rowMap.get("BigStoneMineRefRefreshReductionPeople");
        if (bigStoneMineRefRefreshReductionPeopleStr != null) {
            bigStoneMineRefRefreshReductionPeople = GameUtility.convertStringToList(bigStoneMineRefRefreshReductionPeopleStr.getCellByName("value").getString(),Integer.class);
        }
        
        Row bigStoneMineRefRefreshReductionratioStr = rowMap.get("BigStoneMineRefRefreshReductionratio");
        if (bigStoneMineRefRefreshReductionratioStr != null) {
            bigStoneMineRefRefreshReductionratio = GameUtility.convertStringToList(bigStoneMineRefRefreshReductionratioStr.getCellByName("value").getString(),Float.class);
        }

        agendaOfflineMsgTime = getCell("agenda_offline_msg_time").getInt(300);
        agendaMinTime = getCell("agenda_min_time").getInt(600);
        agendaTitleLength = getCell("agenda_title_length").getInt(20);
        agendaContentLength = getCell("agenda_content_length").getInt(300);
        agendaMaxNum = getCell("agenda_max_num").getInt(10);

        allianceDailyBossAttackCount = getCell("dailyBossAttackTimes").getInt(2);
        maxAllianceDailyBossDamageRewardCount = getCell("maxDailyBossRewards").getInt(10);
        maxAllianceDailyBossDamageRandomRewardCount = getCell("maxDailyBossRandomRewards").getInt(50);
        dailyBossAllianceCityLevel = ConfUtil.getDataLevel(getCell("dailyBossNeedAlliLv").getInt(2));
        this.giftPopLevel = ConfUtil.getDataLevel(getCell("giftPopLevel").getInt(6));
        
        Row alliBattleLiveCNCNNumStr = rowMap.get("alliBattleLiveCNCNNum");
        if (alliBattleLiveCNCNNumStr != null) {
            alliBattleLiveCNCNNum = alliBattleLiveCNCNNumStr.getCellByName("value").getInt(4);
        }
        Row alliBattleLiveCNUSNumStr = rowMap.get("alliBattleLiveCNUSNum");
        if (alliBattleLiveCNUSNumStr != null) {
            alliBattleLiveCNUSNum = alliBattleLiveCNUSNumStr.getCellByName("value").getInt(4);
        }
        Row alliBattleLiveUSUSNumStr = rowMap.get("alliBattleLiveUSUSNum");
        if (alliBattleLiveUSUSNumStr != null) {
            alliBattleLiveUSUSNum = alliBattleLiveUSUSNumStr.getCellByName("value").getInt(4);
        }
        Row alliBattleMatchPowerAStr = rowMap.get("alliBattleMatchPowerA");
        if (alliBattleMatchPowerAStr != null) {
            alliBattleMatchPowerA = alliBattleMatchPowerAStr.getCellByName("value").getFloat(0.75f);
        }
        Row alliBattleMatchPowerBStr = rowMap.get("alliBattleMatchPowerB");
        if (alliBattleMatchPowerBStr != null) {
            alliBattleMatchPowerB = alliBattleMatchPowerBStr.getCellByName("value").getFloat(1.5f);
        }
        Row alliBattleMatchFighterNStr = rowMap.get("alliBattleMatchFighterN");
        if (alliBattleMatchFighterNStr != null) {
            alliBattleMatchFighterN = alliBattleMatchFighterNStr.getCellByName("value").getInt(10);
        }
        Row alliBattleMatchFighterMStr = rowMap.get("alliBattleMatchFighterM");
        if (alliBattleMatchFighterMStr != null) {
            alliBattleMatchFighterM = alliBattleMatchFighterMStr.getCellByName("value").getInt(20);
        }
        Row alliBattleMatchRankUpStr = rowMap.get("alliBattleMatchRankUp");
        if (alliBattleMatchRankUpStr != null) {
            alliBattleMatchRankUp = alliBattleMatchRankUpStr.getCellByName("value").getInt(50);
        }
        Row alliBattleMatchRankDownStr = rowMap.get("alliBattleMatchRankdown");
        if (alliBattleMatchRankDownStr != null) {
            alliBattleMatchRankDown = alliBattleMatchRankDownStr.getCellByName("value").getInt(20);
        }
        
        Row alliBattleDeclareTimeLimitStr = rowMap.get("alliBattleDeclareTimeLimit");
        if (alliBattleDeclareTimeLimitStr != null) {
            alliBattleDeclareTimeLimit = alliBattleDeclareTimeLimitStr.getCellByName("value").getInt(2);
        }
        
        Row alliBattleLiveDelayStr = rowMap.get("alliBattleLiveDelay");
        if (alliBattleLiveDelayStr != null) {
            alliBattleLiveDelay = alliBattleLiveDelayStr.getCellByName("value").getInt(60) * Time.Second;
        }
        
        freeLapaRate = getCell("freeLapaRate").getFloat(1.0f);

        Row fadeCardVipScoreStr = rowMap.get("fadeCardVipScore");
        if (fadeCardVipScoreStr != null) {
            fadeCardVipScore = fadeCardVipScoreStr.getCellByName("value").getInt(10);
        }
        Row fadeCardUserTagNumStr = rowMap.get("fadeCardUserTagNum");
        if (fadeCardUserTagNumStr != null) {
            fadeCardUserTagNum = fadeCardUserTagNumStr.getCellByName("value").getInt(25);
        }
        Row fadeCardRedFarmSpeedRateStr = rowMap.get("fadeCardRedFarmSpeedRate");
        if (fadeCardRedFarmSpeedRateStr != null) {
            fadeCardRedFarmSpeedRate = fadeCardRedFarmSpeedRateStr.getCellByName("value").getInt(10);
        }
        
        Row alliRaidCityLevelStr = rowMap.get("alliRaidCityLevel");
        if (alliRaidCityLevelStr != null) {
            alliRaidCityLevel = alliRaidCityLevelStr.getCellByName("value").getInt();
        }
        
        Row marchesNumberDisplayLimitStr = rowMap.get("marchesNumberDisplayLimit");
        if (marchesNumberDisplayLimitStr != null) {
            marchesNumberDisplayLimit = marchesNumberDisplayLimitStr.getCellByName("value").getInt();
        }
        
        Row marchesNumberDisplayLimitStr2 = rowMap.get("marchesNumberDisplayLimit2");
        if (marchesNumberDisplayLimitStr2 != null) {
            marchesNumberDisplayLimit2 = marchesNumberDisplayLimitStr2.getCellByName("value").getInt();
        }
        
        Row marchesNumberDisplayLimitStr3 = rowMap.get("marchesNumberDisplayLimit3");
        if (marchesNumberDisplayLimitStr3 != null) {
            marchesNumberDisplayLimit3 = marchesNumberDisplayLimitStr3.getCellByName("value").getInt();
        }
        
        Row alliBattleLiveMaxServerStr = rowMap.get("alliBattleLiveMaxServer");
        if (alliBattleLiveMaxServerStr != null) {
            alliBattleLiveMaxServer = alliBattleLiveMaxServerStr.getCellByName("value").getInt(15);
        }
        
        Row alliBattleBarrageTimeStr = rowMap.get("alliBattleBarrageTime");
        if (alliBattleBarrageTimeStr != null) {
            alliBattleBarrageTime = alliBattleBarrageTimeStr.getCellByName("value").getInt(3);
        }
        
        Row crossChallengerRateStr = rowMap.get("crossChallengerRate");
        if (crossChallengerRateStr != null) {
            crossChallengerRate = crossChallengerRateStr.getCellByName("value").getFloat(0.2f);
        }
        
        Row alliBattleLiveNumStr = rowMap.get("alliBattleLiveNum");
        if (alliBattleLiveNumStr != null) {
            alliBattleLiveNum = alliBattleLiveNumStr.getCellByName("value").getInt(12);
        }
        
        Row alliBattleMatchDayStr = rowMap.get("alliBattleMatchDay");
        if (alliBattleMatchDayStr != null) {
            alliBattleMatchDay = alliBattleMatchDayStr.getCellByName("value").getInt(120);
        }
        
        Row battleChatTopicStr = rowMap.get("battleChatTopic");
        if (battleChatTopicStr != null) {
            battleChatTopic = battleChatTopicStr.getCellByName("value").getInt(1000);
        }
        Row battleChatCommentStr = rowMap.get("battleChatComment");
        if (battleChatCommentStr != null) {
            battleChatComment = battleChatCommentStr.getCellByName("value").getInt(200);
        }
        Row battleChatShareStr = rowMap.get("battleChatShare");
        if (battleChatShareStr != null) {
            battleChatShare = battleChatShareStr.getCellByName("value").getInt(500);
        }
        
        Row battleChatAlliBattleStr = rowMap.get("battleChatAlliBattle");
        if (battleChatAlliBattleStr != null) {
            battleChatAlliBattle = battleChatAlliBattleStr.getCellByName("value").getInt(1000);
        }
        
        Row peripheralPaperToPcoinStr = rowMap.get("peripheralPaperToPcoin");
        if (peripheralPaperToPcoinStr != null) {
            peripheralPaperToPcoin = GameUtility.convertStringToList(peripheralPaperToPcoinStr.getCellByName("value").getString(),Integer.class);
        }
        
        Row cureTimePercentListStr = rowMap.get("cureTimePercent");
        if (cureTimePercentListStr != null) {
            cureTimePercentList = GameUtility.convertStringToList(cureTimePercentListStr.getCellByName("value").getString(),Integer.class);
        }
        
        alliBattlePowerLimit = rowMap.get("alliBattlePowerLimit").getCellByName("value").getFloat(0.7f);
        recruitmentRestrictionAlliCityLevel = rowMap.get("recruitmentRestrictionAlliCityLevel").getCellByName("value").getInt();

        emailMaxNum = getCell("emailMaxNum").getInt(2);
        emailFirstReward = ConfUtil.parseRewardStr(getCell("emailFirstReward").getString(""));
        rankBoardDailyReward = ConfUtil.parseRewardStr(getCell("ranklist_dailyrewards").getString(""));
        emailBindCD = getCell("emailBindCD").getInt(600);
        emailUpgradeToLvl = ConfUtil.getDataLevel(getCell("emailUpgradeToLvl").getInt(10));
        emailGreaterThanLvl = ConfUtil.getDataLevel(getCell("emailGreaterThanLvl").getInt(15));
        emailActiveCD = getCell("emailActiveCD").getInt(3600 * 24);

        //weekCardXpRatio = rowMap.get("weekCardXpRatio").getCellByName("value").getInt(10);
        slaughterCarnivalCureTime = getCell("killActivityCureTimePercent").getInt(30);
        slaughterCarnivalCureTimePercent = slaughterCarnivalCureTime / 1000f;
        slaughterCarnivalDefenceScorePercent = getCell("killActivityDefencePercent").getInt(1000) / 1000f;
        alliBattlePcoinRate = rowMap.get("alliBattlePcoinRate").getCellByName("value").getFloat();
        alliBattleMedalRate = rowMap.get("alliBattleMedalRate").getCellByName("value").getFloat();
        peripheralOpenCityLevel = rowMap.get("peripheralOpenCityLevel").getCellByName("value").getInt();
        activityMonsterRefreshTimeInMills = getCell("activityMonsterRefreshTime").getInt(120) * Time.Minute;
        peripheralOpenMailReward = rowMap.get("peripheralOpenMailReward").getCellByName("value").getString();
        alliBattlePcoinMax = rowMap.get("alliBattlePcoinMax").getCellByName("value").getInt();
        alliBattleMedalMax = rowMap.get("alliBattleMedalMax").getCellByName("value").getInt();
        stRevengeTime = getCell("stRevengeTime").getInt((int) (Time.Day * 2 / Time.Second));
        this.tdOpenLevelInfo = GameUtility.splitAsIntegerList(getCell("TDOpenLevel").getString("16842769,4"), ",");
        if (tdOpenLevelInfo.size() != 2) {
            throw new RuntimeException("tdOpenLevel config error!");
        } else {
            int level = tdOpenLevelInfo.get(1);
            tdOpenLevelInfo.set(1, ConfUtil.getDataLevel(level));
        }
        this.tdOpenLevelInfoB = GameUtility.splitAsIntegerList(getCell("TDOpenLevelB").getString("16842755,10"), ",");
        if (tdOpenLevelInfoB.size() != 2) {
            throw new RuntimeException("tdOpenLevelB config error!");
        } else {
            int level = tdOpenLevelInfoB.get(1);
            tdOpenLevelInfoB.set(1, ConfUtil.getDataLevel(level));
        }

        String endlessRefreshRewardCost = getCell("endless_reward_change").getString();
        if (!StringUtils.isEmpty(endlessRefreshRewardCost)) {
            List<Integer> baseAndAdd = GameUtility.splitAsIntegerList(endlessRefreshRewardCost, ",");
            endlessRefreshCostBase = baseAndAdd.get(0);
            endlessRefreshCostAdd = baseAndAdd.get(1);
        }

        this.endlessCoinThreshold = getCell("endless_point_rewards3").getInt(30000);
        this.endlessCoinFun1 = getEndlessCoinFunParams("endless_point_rewards1", this.endlessCoinFun1);
        this.endlessCoinFun2 = getEndlessCoinFunParams("endless_point_rewards2", this.endlessCoinFun2);
        this.endlessBattleTime = getCell("endless_battle_times").getInt(1);
        this.endlessAutoRate = getCell("endless_auto_rate").getFloat(0.9f);
        this.endlessInitItem = ConfUtil.parseRewardStr(rowMap.get("endless_initItem").getCellByName("value").getString());
        
        serverBindPhoneLimit = getCell("serverBindPhoneLimit").getInt(5);
        combineRealmBuildFlagCDTime = getCell("combineRealmBuildFlagCDTime").getInt(7200);
        combineRealmBuildFlagLimitTime = getCell("combineRealmBuildFlagLimitTime").getInt(432000);
        String comebackPushTime = getCell("come_back_push_time").getString();
        if (!StringUtils.isEmpty(comebackPushTime)) {
        	parseComebackPushTime(comebackPushTime);
        }
        String comebackRewardPushTime = getCell("comebackGameGift_Quitgame_time").getString();
        if (!StringUtils.isEmpty(comebackRewardPushTime)) {
            parseComebackRewardPushTime(comebackRewardPushTime);
        }

        String str = getCell("attackAllianceBuildingSoldierPower").getString();
        if (!StringUtils.isEmpty(str)) {
            parseAttackAllianceBuildingSoldierPowerMap(str);
        }

        String cityLvLimitStr = getCell("attackAllianceBuildingCityLevel").getString();
        if (!StringUtils.isEmpty(cityLvLimitStr)) {
            parseAttackAllianceBuildingCityLvs(cityLvLimitStr);
        }
        
        parseAiHelpLabel(getCell("payDanGrading").getString(null), aihelpLabelMap, "Y");
        parseAiHelpLabel(getCell("pay30DanGrading").getString(null), aihelpLabelPay30Map, "Q");
        parseAiHelpLabel(getCell("newServer").getString(null), aihelpLabelServerMap, "Server_O");

        zombiePetHealthFreeTimes = getCell("zombie_pet_health_free_times").getInt();
        zombiePetHealthFreeCd = getCell("zombie_pet_health_free_cd").getInt();
        intimacyFreeCd = getCell("intimacyFreeCd").getInt();
        zombiePetHealthGoldTimes = getCell("zombie_pet_health_gold_times").getInt();
        zombiePetHealthGoldUpvalue = getCell("zombie_pet_health_gold_upvalue").getInt();
        zombiePetHealthFreeUpvalue = getCell("zombiePetHealthFreeUpvalue").getInt();
        zombiePetIntimacyFreeUpvalue = getCell("zombiePetIntimacyFreeUpvalue").getInt();
        zombiePetIntimacyFreeTimes = getCell("zombie_pet_intimacy_free_times").getInt();
        zombiePetSearchRefreshTime = getCell("zombie_pet_search_refresh_time").getInt();
        zombiePetSearchRefreshFreeTimes = getCell("zombie_pet_search_refresh_free_times").getInt();
        zombiePetSearchRefreshGoldTimes = getCell("zombie_pet_search_refresh_gold_times").getInt();
        initRecoverFluidSpeed = getCell("initRecoverFluidSpeed").getInt();
        zombieHospitalFluidMax = getCell("zombieHospitalFluidMax").getInt();
        goldToFluidN = getCell("goldToFluidN").getInt();
        zombiePetSearchInitTimes = getCell("zombie_pet_search_times").getInt();
        bioTechnologyResetCost = getCell("bioTechnologyResetCost").getInt();
        zombiePetSearchOpenLevel = ConfUtil.getDataLevel( getCell("zombie_pet_search_open_level").getInt());
        intimacyNeedHealthLv = ConfUtil.getDataLevel( getCell("intimacyNeedHealthLv").getInt());
        zombieHospitalNeedHealthLv = ConfUtil.getDataLevel( getCell("zombieHospitalNeedHealthLv").getInt());
        zombieCampNeedHealthLv = ConfUtil.getDataLevel( getCell("zombieCampNeedHealthLv").getInt());
        zombiePetHealFreecdCount = getCell("zombie_pet_health_free_cd_null_num").getInt();
        touchFeeling = getCell("touchFeeling").getInt();
        zombiePetHealthToFluidN = getCell("zombiePetHealthToFluidN").getInt();
        zombiePet2OpenLevel = getCell("zombie_pet2_openNeedpet1LV").getInt();
        intimacyExp = getCell("intimacyExp").getInt();
        dateTimes = getCell("date_times").getInt();
        dateEXP = getCell("dateEXP").getInt();
        zombiePetIntimacyCd = GameUtility.convertStringToList(getCell("zombie_pet_intimacyCd").getString(), Integer.class);
        zombiePetSoundDownload = getCell("zombie_pet_soundDownload").getInt();
        Row zombiePetHealthGoldCostStr = rowMap.get("zombie_pet_health_gold_cost");
        if (zombiePetHealthGoldCostStr != null) {
            zombiePetHealthGoldCost = GameUtility.convertStringToList(zombiePetHealthGoldCostStr.getCellByName("value").getString(),Integer.class);
        }
        
        Row zombiePetSearchRewards2Str = rowMap.get("zombie_pet_search_rewards2");
        if (zombiePetSearchRewards2Str != null) {
            zombiePetSearchRewards2 = GameUtility.convertStringToList(zombiePetSearchRewards2Str.getCellByName("value").getString(),Integer.class);
        }
        
        Row zombiePetSearchRewards3Str = rowMap.get("zombie_pet_search_rewards3");
        if (zombiePetSearchRewards3Str != null) {
            zombiePetSearchRewards3 = GameUtility.convertStringToList(zombiePetSearchRewards3Str.getCellByName("value").getString(),Integer.class);
        }
        
        Row zombiePetSearchRewards4Str = rowMap.get("zombie_pet_search_rewards4");
        if (zombiePetSearchRewards4Str != null) {
            zombiePetSearchRewards4 = GameUtility.convertStringToList(zombiePetSearchRewards4Str.getCellByName("value").getString(),Integer.class);
        }
        
        
        Row zombiePetSearchRefreshGoldCostStr = rowMap.get("zombie_pet_search_refresh_gold_cost");
        if (zombiePetSearchRefreshGoldCostStr != null) {
            zombiePetSearchRefreshGoldCost = GameUtility.convertStringToList(zombiePetSearchRefreshGoldCostStr.getCellByName("value").getString(),Integer.class);
        }
        
        Row bioSoldierNeedIntimacySumLvMapStr = rowMap.get("bioSoldierNeedIntimacySumLv");
        if (bioSoldierNeedIntimacySumLvMapStr != null) {
            bioSoldierNeedIntimacySumLvMap = GameUtility.convertListStringToMap(bioSoldierNeedIntimacySumLvMapStr.getCellByName("value").getString());
        }
        
        String alliRecomFilterStartTimeStr = getCell("allianceRecom_filter_start_time").getString();
        if (!StringUtils.isEmpty(alliRecomFilterStartTimeStr)) {
            parseAlliRecomFilterStartTime(alliRecomFilterStartTimeStr);
        }
        alliRecomFilterCreateTime = getCell("allianceRecom_filter_create_time").getInt();
        alliRecomFilterExistingMemberNum = getCell("allianceRecom_filter_existingmembers_num").getInt();
        alliRecomFilterPlayerDailytaskScore = getCell("allianceRecom_filter_playerdailytask_Score").getInt();
        alliRecomFilterMemberNum = getCell("allianceRecom_filter_member_num").getInt();
        alliRecomFilterPlayerLoginTime = getCell("allianceRecom_filter_playerlogin_time").getInt();
        alliRecomFilterPlayerCityLevel = ConfUtil.getDataLevel( getCell("allianceRecom_filter_playercity_level").getInt());
        alliRecomFilterPlayerInviteNum = getCell("allianceRecom_filter_playerinvite_num").getInt();
        alliRecomFilterIntervalTime = getCell("allianceRecom_filter_interval_time").getInt();
        allianceRecomFilterRatio1 = getCell("allianceRecom_filter_Ratio1").getInt();
        allianceRecomFilterRatio2 = getCell("allianceRecom_filter_Ratio2").getInt();
        allianceRecomFilterRepeatRecommend = getCell("allianceRecom_filter_repeat_recommend").getInt();
        String inCityWarTime = getCell("inCityWar_time").getString();
        if (!StringUtils.isEmpty(inCityWarTime)) {
            parseInCityWarTime(inCityWarTime);
        }
        inCityWarOpenLevel = ConfUtil.getDataLevel(getCell("inCityWar_open_level").getInt());
        inCityWarABTestOpenLevel = ConfUtil.getDataLevel(getCell("inCityWar_open_level2").getInt(6));
        inCityWarABTestShareLevel = ConfUtil.getDataLevel(getCell("inCityWar_share_level").getInt(10));
        inCityWarShowLevel = ConfUtil.getDataLevel(getCell("inCityWar_show_level").getInt());
        inCityWarShareGold = getCell("inCityWar_share_gold").getInt();
        inCityWarMinScore = getCell("inCityWar_min_score").getInt();
        inCityWarActivityBuyCost = getCell("inCityNewTD_times_cost").getInt(30);
        {
            String[] parts = getCell("inCityNewTD_cell_nums").getString("0.5,1").split(",");
            inCityWarActivityRefundParams = new float[2];
            inCityWarActivityRefundParams[0] = Float.parseFloat(parts[0]);
            inCityWarActivityRefundParams[1] = Float.parseFloat(parts[1]);
        }
        
        maxAntiBotCaptchaDayCount = getCell("securityCode_MainIconHide_num").getInt(3);
        antiBotCaptchaCountDown = getCell("securityCode_MainIcon_time").getInt(300) * Time.Second;
        antiBotCaptchaRefreshCD = getCell("securityCode_PopUp_time").getInt(1) * Time.Second;
        antiBotAttackAllianceNodeCount = getCell("securityCode_AttackAllianceBuilding_num").getInt(30);

        allianceBossJumpMinWave = getCell("allianceBossJumpMinWave").getInt(6);

        String worldChatCityLevelStr = getCell("worldChatCityLevel").getString();
        if(!StringUtils.isEmpty(worldChatCityLevelStr)){
            parseWorldChatCityLevel(worldChatCityLevelStr);
        }
        worldChatCityLevel = worldChatCityLevelStr;
        
        String mailChatCityLevelStr = getCell("mailChatCityLevel").getString();
        if(!StringUtils.isEmpty(mailChatCityLevelStr)){
            parseMailChatCityLevel(mailChatCityLevelStr);
        }
        mailChatCityLevel = mailChatCityLevelStr;
        
        invitationlimit = getCell("invitationlimit").getInt();
        
        String endlessEshopResetPrice = getCell("endless_Eshop_reset_price").getString();
        if (!StringUtils.isEmpty(endlessEshopResetPrice)) {
            endlessEshopResetPriceStr = endlessEshopResetPrice;
            parseEndlessEshopResetPrice(endlessEshopResetPrice);
        }
        
        this.noviceBPNotifyTaskCounts = GameUtility.splitAsIntegerList(getCell("BPNovice_finishtask_num").getString(""), ",");

        this.autoPveMaxSearchCount = getCell("auto_pve_time2").getInt(30);
        {
            this.autoPveParamMap = new TreeMap<>();
            String s = getCell("auto_pve_time1").getString("");
            if (!StringUtils.isEmpty(s)) {
                String[] parts = s.split(";");
                for (String p : parts) {
                    List<Integer> intList = GameUtility.splitAsIntegerList(p, ",");
                    this.autoPveParamMap.put(intList.get(0), intList.subList(1, intList.size()));
                }
            }
        }

        presidentPackageItem = ConfUtil.parseRewardStr(rowMap.get("kingRedpacketMailReward").getCellByName("value").getString());
        presidentPackageSurvivalTime = getCell("kingRedpacketSurvivalTime").getInt();
        
        Row legendWarCityLevelStr = rowMap.get("legendWarCityLevel");
        if (legendWarCityLevelStr != null) {
            legendWarCityLevel = GameUtility.convertStringToList(legendWarCityLevelStr.getCellByName("value").getString(), Integer.class);
        }
        Row legendWarFightTimeStr = rowMap.get("legendWarFightTime");
        if (legendWarFightTimeStr != null) {
            legendWarFightTime = legendWarFightTimeStr.getCellByName("value").getInt(90 * 60);
        }
        Row legendWarWaitTimeStr = rowMap.get("legendWarWaitTime");
        if (legendWarWaitTimeStr != null) {
            legendWarWaitTime = legendWarWaitTimeStr.getCellByName("value").getInt(270 * 60);
        }
        Row legendWarTowerScoreStr = rowMap.get("legendWarTowerScore");
        if (legendWarWaitTimeStr != null) {
            legendWarTowerScore = legendWarTowerScoreStr.getCellByName("value").getInt();
        }
        Row legendWarInitTaskNumStr = rowMap.get("legendWarInitTaskNum");
        if (legendWarInitTaskNumStr != null) {
            legendWarInitTaskNum = legendWarInitTaskNumStr.getCellByName("value").getInt();
        }
        Row legendWarTowerProtectTimeStr = rowMap.get("legendWarTowerProtectTime");
        if (legendWarTowerProtectTimeStr != null) {
            legendWarTowerProtectTime = legendWarTowerProtectTimeStr.getCellByName("value").getInt(900);
        }
        Row legendWarCityProtectTimeStr = rowMap.get("legendWarCityProtectTime");
        if (legendWarCityProtectTimeStr != null) {
            legendWarCityProtectTime = legendWarCityProtectTimeStr.getCellByName("value").getInt(300);
        }
        Row legendWarWinRatioStr = rowMap.get("legendWarWinRatio");
        if (legendWarWinRatioStr != null) {
            legendWarWinRatio = legendWarWinRatioStr.getCellByName("value").getFloat(1.0f);
        }
        Row legendWarLoseRatioStr = rowMap.get("legendWarLoseRatio");
        if (legendWarLoseRatioStr != null) {
            legendWarLoseRatio = legendWarLoseRatioStr.getCellByName("value").getFloat(1.0f);
        }
        Row legendWarTickerStr = rowMap.get("legendWarTicker");
        if (legendWarTickerStr != null) {
            legendWarTicker = legendWarTickerStr.getCellByName("value").getInt(15);
        }
        Row legendWarRefreshNodeTimeStr = rowMap.get("legendWarRefreshNodeTime");
        if (legendWarRefreshNodeTimeStr != null) {
            legendWarRefreshNodeTime = legendWarRefreshNodeTimeStr.getCellByName("value").getInt(600);
        }
        Row legendWarBurnHpStr = rowMap.get("legendWarBurnHp");
        if (legendWarBurnHpStr != null) {
            legendWarBurnHp = legendWarBurnHpStr.getCellByName("value").getInt(500);
        }

        this.fireworkLimit = getCell("fireworkLimit").getInt(5);

        this.harassTimeInMillSecond = getCell("harassWarningDays").getInt(3) * Time.Day;
        this.harassChannels = Lists.newArrayList(getCell("harassWarningChannelName").getString("").split(","));

        legendKillPointAtkRatio = GameUtility.convertStringToList(rowMap.get("legendKillPointAtkRatio").getCellByName("value").getString().replaceAll(";", ","), Float.class);
        legendKillPointDefRatio = GameUtility.convertStringToList(rowMap.get("legendKillPointDefRatio").getCellByName("value").getString().replaceAll(";", ","), Float.class);
        pveSpeedRate1 = rowMap.get("pveSpeedRate1").getCellByName("value").getFloat(0.5f);
        
        
        Row expeditionWarFightTimeStr = rowMap.get("expeditionWarFightTime");
        if (expeditionWarFightTimeStr != null) {
            expeditionWarFightTime = expeditionWarFightTimeStr.getCellByName("value").getInt(180 * 60);
        }
        Row expeditionWarWaitTimeStr = rowMap.get("expeditionWarWaitTime");
        if (expeditionWarWaitTimeStr != null) {
            expeditionWarWaitTime = expeditionWarWaitTimeStr.getCellByName("value").getInt(300 * 60);
        }
        Row expeditionWarMatchTimeStr = rowMap.get("expeditionWarMatchTime");
        if (expeditionWarMatchTimeStr != null) {
            expeditionWarMatchTime = expeditionWarMatchTimeStr.getCellByName("value").getInt(3600 * 24 * 60);
        }
        Row expeditionWarBurnHpStr = rowMap.get("expeditionWarBurnHp");
        if (expeditionWarBurnHpStr != null) {
            expeditionWarBurnHp = expeditionWarBurnHpStr.getCellByName("value").getInt(500);
        }
        Row expeditionWarCityLevelStr = rowMap.get("expeditionWarCityLevel");
        if (expeditionWarCityLevelStr != null) {
            expeditionWarCityLevel = GameUtility.convertStringToList(expeditionWarCityLevelStr.getCellByName("value").getString(), Integer.class);;
        }
        Row expeditionWarBaseProtectTimeStr = rowMap.get("expeditionWarBaseProtectTime");
        if (expeditionWarBaseProtectTimeStr != null) {
            expeditionWarBaseProtectTime = expeditionWarBaseProtectTimeStr.getCellByName("value").getInt(900);
        }
        Row expeditionWarTowerProtectTimeStr = rowMap.get("expeditionWarTowerProtectTime");
        if (expeditionWarTowerProtectTimeStr != null) {
            expeditionWarTowerProtectTime = expeditionWarTowerProtectTimeStr.getCellByName("value").getInt(300);
        }
        Row expeditionWarBetTimeStr = rowMap.get("expeditionWarBetTime");
        if (expeditionWarBetTimeStr != null) {
            expeditionWarBetTime = expeditionWarBetTimeStr.getCellByName("value").getInt(3600 * 24 * 4);
        }
        Row expeditionWarBetMojosStr = rowMap.get("expeditionWarBetMojos");
        if (expeditionWarBetMojosStr != null) {
            expeditionWarBetMojos = GameUtility.convertStringToList(expeditionWarBetMojosStr.getCellByName("value").getString(), Integer.class);
        }
        Row expeditionWarBetRatio1Str = rowMap.get("expeditionWarBetRatio1");
        if (expeditionWarBetRatio1Str != null) {
            expeditionWarBetRatio1 = expeditionWarBetRatio1Str.getCellByName("value").getDouble();
        }
        Row expeditionWarBetRatio2Str = rowMap.get("expeditionWarBetRatio2");
        if (expeditionWarBetRatio2Str != null) {
            expeditionWarBetRatio2 = expeditionWarBetRatio2Str.getCellByName("value").getDouble();
        }
        Row expeditionWarBetRatio3Str = rowMap.get("expeditionWarBetRatio3");
        if (expeditionWarBetRatio3Str != null) {
            expeditionWarBetRatio3 = expeditionWarBetRatio3Str.getCellByName("value").getDouble();
        }
        Row expeditionWarMaxPplStr = rowMap.get("expeditionWarMaxPpl");
        if (expeditionWarMaxPplStr != null) {
            expeditionWarMaxPpl = expeditionWarMaxPplStr.getCellByName("value").getInt(300);
        }
        Row expeditionWarBlacklandSpeedRateStr = rowMap.get("expeditionWarBlacklandSpeedRate");
        if (expeditionWarBlacklandSpeedRateStr != null) {
            expeditionWarBlacklandSpeedRate = expeditionWarBlacklandSpeedRateStr.getCellByName("value").getFloat(0.05f);
        }
        Row expeditionWarKillScoreRatio1Str = rowMap.get("expeditionWarKillScoreRatio1");
        if (expeditionWarKillScoreRatio1Str != null) {
            expeditionWarKillScoreRatio1 = expeditionWarKillScoreRatio1Str.getCellByName("value").getInt(100);
        }
        Row expeditionWarKillScoreRatio2Str = rowMap.get("expeditionWarKillScoreRatio2");
        if (expeditionWarKillScoreRatio2Str != null) {
            expeditionWarKillScoreRatio2 = expeditionWarKillScoreRatio2Str.getCellByName("value").getInt(30);
        }
        Row expeditionWarCityProtectTimeStr = rowMap.get("expeditionWarCityProtectTime");
        if (expeditionWarCityProtectTimeStr != null) {
            expeditionWarCityProtectTime = expeditionWarCityProtectTimeStr.getCellByName("value").getInt(240);
        }
        
        Row expeditionWarPointRefreshTimeStr = rowMap.get("expeditionWarPointRefreshTime");
        if (expeditionWarPointRefreshTimeStr != null) {
        	expeditionWarPointRefreshTime = expeditionWarPointRefreshTimeStr.getCellByName("value").getInt(1800);
        }
        
        Row expeditionWarBetLevelStr = rowMap.get("expeditionWarBetLevel");
        if (expeditionWarBetLevelStr != null) {
            expeditionWarBetLevel = ConfUtil.getDataLevel(expeditionWarBetLevelStr.getCellByName("value").getInt(20));
        }
        
        Row expeditionKillPointAtkRatioRow = rowMap.get("expeditionKillPointAtkRatio");
        if (expeditionKillPointAtkRatioRow != null) {
            expeditionKillPointAtkRatio = GameUtility.convertStringToList(expeditionKillPointAtkRatioRow.getCellByName("value").getString().replaceAll(";", ","), Float.class);
        }
        Row expeditionKillPointDefRatioRow = rowMap.get("expeditionKillPointDefRatio");
        if (expeditionKillPointDefRatioRow != null) {
            expeditionKillPointDefRatio = GameUtility.convertStringToList(expeditionKillPointDefRatioRow.getCellByName("value").getString().replaceAll(";", ","), Float.class);
        }

        dungeonWoundRate = getCell("dungeon_woundRate").getInt(1000);
        dungeonLostRate = getCell("dungeon_lostRate").getInt(200);
        dungeonCureGold = getCell("dungeon_cure_gold").getInt(1000);
        dungeonZombiesRate = getCell("dungeon_zombies_rate").getInt();
        dungeonCanClearOutBaseValue = getCell("dungeon_auto_floor").getInt();
        dungeonClearCost = getCell("dungeon_auto_gold").getInt();
        dungeonDamageRatios = GameUtility.convertStringToList(getCell("dungeon_boss_ratio").getString(), Double.class);
        dungeonCureTimesLimit = getCell("dungeon_cure_times_limit").getInt();
        dungeonFightBossTimesLimit = getCell("dungeon_fight_boss_times_limit").getInt();
        dungeonCureRate = getCell("dungeon_cure_rate").getInt();
        dungeonFreshCosts.put(RefreshBuffType.PACKAGES.id(), GameUtility.convertStringToList(getCell("DungeonFreshCost").getString(), Integer.class));
        dungeonFreshCosts.put(RefreshBuffType.DICE_1.id(), GameUtility.convertStringToList(getCell("DnRefNormal").getString(), Integer.class));
        dungeonFreshCosts.put(RefreshBuffType.DICE_2.id(), GameUtility.convertStringToList(getCell("DnRefGolden").getString(), Integer.class));
        partRateMax = GameUtility.convertStringToList(getCell("PartRateMax").getString(), Integer.class);
        dungeonItemExchangeMaterialsRate = getCell("Item_Exchange_Materials").getInt(600);

        takeAllianceOutOfDateDuration = getCell("allianceGift_delete").getLong();
        takeAllianceValidTimeDuration = getCell("allianceGift_effect").getLong();

        monthCardBannerCityLvMin = getCell("monthCardBanner_CityLvMin").getInt(6);
        monthCardBannerCityLvMax = getCell("monthCardBanner_CityLvMax").getInt(16);
        monthCardBannerNeedResourcesNum = GameUtility.convertStringToList(getCell("monthCardBanner_NeedResources_Num").getString(""), Integer.class);
        incityWarResetEnhanceLevelCostMojo = getCell("inCityNewTD_reset_gold").getInt();

        useMojoOutfireMainCityLevelMin = getCell("useMojoOutfireMainCityLevelMin").getInt(10);
        useMojoOutfireJoinAllianceDaysMin = getCell("useMojoOutfireJoinAllianceDaysMin").getInt(3);
        vnUPayExcahangeRate = getCell("vn_upay_exchange_rate").getInt(20000);
        newguideRecruit = ConfUtil.getDataLevel(getCell("newguide_recruit").getInt(3));

        String redStr = getCell("zombie_gene_tutorial_reward").getString("");
        List<Integer> rwds = GameUtility.convertStringToList(redStr, Integer.class);
        int size = rwds.size();
        for (int i = 0; i < size; i += 3) {
            zombieGeneReward.add(new Reward(rwds.get(i), ConfUtil.getDataLevel(rwds.get(i + 1)), rwds.get(i + 2)));
        }

        zombieSoldierChange = GameUtility.convertStringToList(getCell("zombie_soldier_change").getString(""), Integer.class);


        Row titanChangeNameMojoStr = rowMap.get("titanChangeNameMojo");
        if (titanChangeNameMojoStr != null) {
            titanChangeNameMojo = titanChangeNameMojoStr.getCellByName("value").getInt();
        }

        Row titanStaminaMaxStr = rowMap.get("titanStaminaMax");
        if (titanStaminaMaxStr != null) {
            titanStaminaMax = titanStaminaMaxStr.getCellByName("value").getInt();
        }

        Row titanStaminaRecoverCDStr = rowMap.get("titanStaminaRecoverCD");
        if (titanStaminaRecoverCDStr != null) {
            titanStaminaRecoverCD = titanStaminaRecoverCDStr.getCellByName("value").getInt();
        }
        
        Row titanMarchingStaminaMinStr = rowMap.get("titanMarchingStaminaMin");
        if (titanMarchingStaminaMinStr != null) {
        	titanMarchingStaminaMin = titanMarchingStaminaMinStr.getCellByName("value").getInt(10);
        }
        
        Row titanStaminaCostStr = rowMap.get("titanStaminaCost");
        if (titanStaminaCostStr != null) {
        	titanStaminaCost = GameUtility.convertStringToList(titanStaminaCostStr.getCellByName("value").getString(), Integer.class);
        }
        
        Row titanStaminaBuyCountStr = rowMap.get("titanStaminaBuyCount");
        if (titanStaminaBuyCountStr != null) {
        	titanStaminaBuyCount = titanStaminaBuyCountStr.getCellByName("value").getInt(10);
        }
        
        Row titanMarchingNumStr = rowMap.get("titanMarchingNum");
        if (titanMarchingNumStr != null) {
        	titanMarchingNum = GameUtility.convertStringToList(titanMarchingNumStr.getCellByName("value").getString(), Integer.class);
        }
        
        Row titanSkillReturnStr = rowMap.get("titanSkillReturn");
        if (titanSkillReturnStr != null) {
        	titanSkillReturn = titanSkillReturnStr.getCellByName("value").getFloat(0.8f);
        }
        
        Row titanOpenStr = rowMap.get("titanOpen");
        if (titanOpenStr != null) {
        	titanOpen = GameUtility.convertStringToList(titanOpenStr.getCellByName("value").getString(), Integer.class);
        }
        
        Row titanStaminaRatioStr = rowMap.get("titanStaminaRatio");
        if (titanStaminaRatioStr != null) {
        	titanStaminaRatio = titanStaminaRatioStr.getCellByName("value").getInt(10);
        }
        
        Row titanBattleLimitStr = rowMap.get("titanBattleLimit");
        if (titanBattleLimitStr != null) {
        	titanBattleLimit = GameUtility.convertStringToList(titanBattleLimitStr.getCellByName("value").getString(), Integer.class) ;
        }

        Row titanDefendSoldierLimitStr = rowMap.get("titanDefendSoldierLimit");
        if (titanDefendSoldierLimitStr != null) {
            titanDefendSoldierLimit = titanDefendSoldierLimitStr.getCellByName("value").getInt();
        }
        
        Row dateMaxRewardsStr = rowMap.get("dateMaxRewards");
        if (dateMaxRewardsStr != null) {
        	dateMaxRewards = dateMaxRewardsStr.getCellByName("value").getString();
        }
        
        Row uraniumMonsterPosRow = rowMap.get("UraniumMonsterCoordinate");
        if (uraniumMonsterPosRow != null) {
            Integer[] array = GameUtility.splitAsIntegerArray(uraniumMonsterPosRow.getCellByName("value").getString().replaceAll(";", ","), ",");
            uraniumMonsterPos = new ArrayList<int[]>();
            for (int i = 0; i < array.length; i += 2) {
                int x = array[i];
                int y = array[i + 1];
                uraniumMonsterPos.add(new int[] { x, y });
            }
        }
        this.uraniumMonsterCityLevel = getCell("UraniumMonsterCityLevel").getInt(28);
        this.uraniumMonsterMoveTime = getCell("uraniumMonsterMoveTime").getInt(10);
        List<Integer> uraniumMonsterCostList = GameUtility.convertStringToList(getCell("UraniumMonsterCost").getString(), Integer.class);
        this.uraniumMonsterCost = new Reward(uraniumMonsterCostList.get(0),uraniumMonsterCostList.get(1)-1,uraniumMonsterCostList.get(2));
        
        this.titanPve1 = getCell("titanPve1").getDouble(1d);
        this.titanPve2 = getCell("titanPve2").getDouble(1d);
        this.pvpDamageRate = getCell("pvpDamageRate").getInt(300);
        this.attackRangeRate = getCell("queen_attack_range").getDouble(0d);
        
        tutorialTimes = getCell("tutorial_times").getInt(300);
        
        worldBossReward1ForTitan = getCell("queen_attack_rewards").getString();
        worldBossReward2ForTitan = getCell("queen_attack_rewards2").getString();
        newWorldBossReward1ForTitan = getCell("queen_attack1_rewards").getString();
        newWorldBossReward2ForTitan = getCell("queen_attack1_rewards2").getString();
        worldBossRandomReward1ForTitan = parseWorldBossRewardForTitan(worldBossReward1ForTitan);
        worldBossRandomReward2ForTitan = parseWorldBossRewardForTitan(worldBossReward2ForTitan);
        newWorldBossRandomReward1ForTitan = parseWorldBossRewardForTitan(newWorldBossReward1ForTitan);
        newWorldBossRandomReward2ForTitan = parseWorldBossRewardForTitan(newWorldBossReward2ForTitan);

        firstSuperCycleWeek = getCell("firstSuperCycleWeek").getInt(20);
        stWarFreeTicket = Collections.unmodifiableList(ConfUtil.parseRewardStr(getCell("stWarFreeTicket").getString("")));
        superCarnivalWarCityLevel = ConfUtil.getDataLevel(getCell("superCarnivalWarCityLevel").getInt(26));
        superCarnivalWarFreeTicket = Collections.unmodifiableList(ConfUtil.parseRewardStr(getCell("superCarnivalWarFreeTicket").getString("")));
        {
            String superCarnivalStartWeekStr = getCell("superCarnivalStartWeek").getString("20220404");
            try {
                this.superCarnivalIndependentBaseWeek = SpaceWarTimeManager.monday(new SimpleDateFormat("yyyyMMdd").parse(superCarnivalStartWeekStr).getTime());
                LoggerService.debug("init superCarnivalWarIndependent start week: {} ", new Date(this.superCarnivalIndependentBaseWeek).toString());
            } catch (Exception e) {
                throw new RuntimeException("superCarnivalStartWeek date format error!current value=" + superCarnivalStartWeekStr);
            }
        }
        killPointIpRatio = Collections
                .unmodifiableList(GameUtility.convertStringToList(getCell("killPointIpRatio").getString("").replaceAll(";", ","), Float.class));
        killPointDeviceIdRatio = Collections
                .unmodifiableList(GameUtility.convertStringToList(getCell("killPointDeviceIdRatio").getString("").replaceAll(";", ","), Float.class));
        
        Row shareEquipLevelRank = rowMap.get("shareEquipLevelRank");
        if (shareEquipLevelRank != null) {
            List<Integer> levelRank = GameUtility.convertStringToList(shareEquipLevelRank.getCellByName("value").getString(), Integer.class);
            equipDetailShareLevel = levelRank.get(0);
            equipDetailShareRank = levelRank.get(1);
        }
        
        miniMapGuideLevel = getCell("mapGuideCityLevel").getInt();
        List<Integer> act = GameUtility.convertStringToList(getCell("allianceIsActive").getString("3,6"), Integer.class);
        allianceActiveDays = act.get(0);
        allianceActiveMembers = act.get(1);
        
        Row armamentMonthTimesStr = rowMap.get("armament_month_times");
        if (armamentMonthTimesStr != null) {
        	armamentMonthTimes = armamentMonthTimesStr.getCellByName("value").getInt(40);
        }
        initialPic = getCell("Initial_pic").getInt(12);
        gvgShopResetPrice = GameUtility.convertStringToList(getCell("GVG_shop_reset_price").getString(), Integer.class);
        gvgSpyScore = getCell("GVG_investigate_honour").getInt(500);
        gvgRankHonour = getCell("GVG_rank_honour").getInt(500);
        newGvgRankHonour = getCell("newgvg_rankHonour").getInt(500);
        newgvgReviseNumber = getCell("newgvgReviseNumber").getInt(100);
        newgvgReviseLimit = getCell("newgvgReviseLimit").getInt(200);
        gvgReviseNumber = getCell("gvgReviseNumber").getInt(105);
        gvgReviseLimit = getCell("gvgReviseLimit").getInt(250);
        gvgAutoDefense = getCell("gvg_autoDefense").getInt(50);
           
        expeditionWarMaxRealmScore = rowMap.get("expeditionWorldScoreMax").getCellByName("value").getInt(55000);
        
        massInviteCd = getCell("MassInvite_CD").getInt(300);
        uraniumMineCardProtect = getCell("uraniumMineCard_protect").getInt(4);
        uraniumMineCardSaveMax = getCell("uraniumMineCard_saveMax").getInt(40);
        uraniumMineCardShowlv = ConfUtil.getDataLevel(getCell("uraniumAdv_lv").getInt(28));
        uraniumMineProtectTime = getCell("uraniumMineProtectTime").getInt(2);
        titanBattleReduceMap = GameUtility.convertListStringToMap(getCell("titan_battle_reduce").getString());
        titanPopReduce = GameUtility.convertStringToList(getCell("titan_population_reduce").getString(), Integer.class);
        allianceBuildingHonourRank = getCell("alli_building_honour_rank").getString();
        this.abtestClientVersion = getCell("abtest_client_version").getString(null);
        {
            List<Integer> intlist = GameUtility.splitAsIntegerList(getCell("titan_open_tools").getString(""), ",");
            this.titanOpenCost = new ArrayList<>();
            for (int i = 0; i < intlist.size(); i += 2) {
                this.titanOpenCost.add(new Reward(intlist.get(i), intlist.get(i + 1)));
            }
            this.titanOpenCost = Collections.unmodifiableList(this.titanOpenCost);
        }
        decorateMapWidth = getCell("decorate_map_broadwise").getInt(18);
        decorateMapHeight = getCell("decorate_map_endwise").getInt(18);
        {
            List<Integer> intList = GameUtility.convertStringToList(getCell("decorate_map_initial_backpack").getString().replaceAll(";", ","), Integer.class);
            for (int i = 0; i < intList.size(); i += 2) {
                this.decorateInitItems.put(intList.get(i), intList.get(i + 1));
            }
        }
        {
            String decorateInitBuildingStr = getCell("decorate_map_initial_put").getString().trim();
            if (!Strings.isNullOrEmpty(decorateInitBuildingStr)) {
                String[] decorateInitBuildingArr = decorateInitBuildingStr.split(";");
                for (int i = 0; i < decorateInitBuildingArr.length; i++) {
                    List<Integer> intList = GameUtility.convertStringToList(decorateInitBuildingArr[i], Integer.class);
                    int gid = intList.get(0);
                    List<Integer> nodes = Lists.newArrayList();
                    for (int j = 1; j < intList.size(); j += 2) {
                        nodes.add(DecorateBuilding.toId(intList.get(j), intList.get(j + 1)));
                    }
                    this.decorateInitBuildings.put(gid, nodes);
                }
            }
            
        }
        decorateUnlockLv = ConfUtil.getDataLevel(getCell("decorateUnlockLv").getInt());
        decorateSpeed = getCell("decorate_speed").getFloat();
        decorateMoveSpeed = getCell("decorate_movespeed").getFloat();
        decorateDeceleration = getCell("decorate_deceleration").getFloat();
        minCityLevelCanShareAllianceGift = ConfUtil.getDataLevel(getCell("min_city_level_can_share_alliance_gift").getInt(11));
        this.mailFavoriteFull = getCell("mail_favorite_full").getInt(100);
        this.tkGVGInspireCount = getCell("newgvg_recharge_times").getInt(3);
        this.tkGVGSpyScoreRate = getCell("newgvg_scoutPoint").getInt(300);
        this.tkLuckDiceRefreshCount = getCell("newgvg_refresh_count").getInt(7);
        this.tkUserOpenDiceLimit = getCell("newgvg_open_limit").getInt(10);
        this.tkGVGAreaDefneceLimit = getCell("newgvg_AreaDefence_limit").getInt(10);
        this.newGVGAnnounceParam1 = getCell("newgvg_annouceParm1").getInt(12000000);
        this.newGVGAnnounceParam2 = getCell("newgvg_annouceParm2").getInt(10);
        this.destroyIosTimeDay15 = getCell("destroyIosTimeDay15").getInt(15 * 3600 * 24);
        heroSuperQualityTipId = GameUtility.convertStringToList(getCell("heroSuperQualityTipId").getString(), Integer.class);
        cnGlobalRankRewardNeedLevel = ConfUtil.getDataLevel(getCell("cnGlobalRankRewardNeedLevel").getInt(26));
        spaceWarHospitalDuration = getCell("stWarHospitalDay").getInt(7);
        spaceWarHospitalCapacity = getCell("stWarHospitalMax").getInt(200000);
        spaceWarHospitalRate = getCell("stWarHospitalRatio").getDouble(0.3);
        spaceWarHospitalCost = GameUtility.convertStringToList(getCell("stWarHospitalCost").getString(), Integer.class);
        spaceWarHospitalReward = ConfUtil.parseRewardStr(getCell("stWarHospitalGift").getString());
        attackAmountRate = getCell("attackAmountRate").getFloat();
        fighterOpenLevel = GameUtility.convertStringToList(getCell("fighterOpenLevel").getString(), Integer.class);
        fighterRewards = ConfUtil.parseRewardStr(getCell("fighterRewards").getString());
        fighterDefendSoldierLimit = getCell("fighterDefendSoldierLimit").getInt();
        this.noticeAttackerPower = getCell("notice_attacker_power").getInt(this.noticeAttackerPower);
        fighterResetCD = getCell("fighterResetCD").getInt();
        fighterResetRate = getCell("fighterResetRate").getFloat();
        fighterChangeNameMojo = getCell("fighterChangeNameMojo").getInt();
        fighterBattleReduceMap = GameUtility.convertListStringToMap(getCell("fighter_battle_reduce").getString());
        fighterBattleLimit = getCell("fighterBattleLimit").getInt();
        fighterPve1 = getCell("fighterPve1").getDouble(1L);
        fighterPve2 = getCell("fighterPve2").getDouble(1L);
        keRankNumber = getCell("KERankNumber").getInt();
        alliPopularityCd = getCell("alli_renown_cd").getInt();
        armyLimit = getCell("army_limit").getInt();
        trailMapCount = getCell("trialMapCount").getInt();
        minTrustDeviceXp = getCell("minTrustDeviceXp").getInt(300);
        kedayRank = getCell("KE_day_rank").getInt(5);
        keDayMaxPointMap = GameUtility.convertListStringToMap(getCell("KE_day_maxpoint").getString());
        keDayBattleTime = getCell("KE_day_battletime").getInt(16);
        keDayPointReduction = getCell("KE_day_pointReduction").getFloat(0.5f);
        topicScore = GameUtility.convertStringToList(getCell("hotTopic").getString(), Integer.TYPE);
        hotTopicNum = getCell("hotTopicNum").getInt(50);
        sendflowerBanLevel = getCell("sendflowerBAN").getInt(0);
        resProtectCityLv = ConfUtil.getDataLevel(getCell("resProtectCityLv").getInt(10));
        mowDayCutinMaxPerf = getCell("mowDayCutinMaxPerf").getInt();

        Row mapMaincityViewStr = rowMap.get("mapMaincityView");
        if (mapMaincityViewStr != null) {
            mapMaincityView = GameUtility.convertStringToList(mapMaincityViewStr.getCellByName("value").getString("30,10"), Integer.class);
        }
    }

    public int getMiniGameTipsUnlock() {
        return miniGameTipsUnlock;
    }

    public int getMaxCityLvNeedCheck() {
        return maxCityLvNeedCheck;
    }

    private RandomElementFactory<Reward> parseWorldBossRewardForTitan(String rewardStr) {
        RandomElementFactory<Reward> randomRewards = new  RandomElementFactory<Reward>();
        List<Integer> list = GameUtility.convertStringToList(rewardStr.replaceAll(";", ","), Integer.class);
        for (int index = 0; index < list.size(); index += 4) {
            int gid = list.get(index);
            int level = ConfUtil.getDataLevel(list.get(index+1));
            int count = list.get(index+2);
            int weight = list.get(index+3);
            randomRewards.add(new Reward(gid, level, count), weight);
        }
        return randomRewards;
    }
    
    public Reward getWorldBossReward1ForTitan() {
        return worldBossRandomReward1ForTitan.get();
    }
    
    public Reward getWorldBossReward2ForTitan() {
        return worldBossRandomReward2ForTitan.get();
    }
    
    public Reward getNewWorldBossReward1ForTitan() {
        return newWorldBossRandomReward1ForTitan.get();
    }
    
    public Reward getNewWorldBossReward2ForTitan() {
        return newWorldBossRandomReward2ForTitan.get();
    }
    
	private void parseAiHelpLabel(String s, RangeMap<Float, String> map, String defaultLabel) {
        if (StringUtils.isEmpty(s)) {
            Range<Float> range = Range.all();
            map.put(range, defaultLabel);
        } else {
            String[] rangeStrList = s.split(";");
            for (int i = 0; i < rangeStrList.length; ++i) {
                String[] parts = rangeStrList[i].split(",");
                float lower = Float.parseFloat(parts[0]);
                if (lower == 0) {
                    lower = -1000f;
                }
                float upper = Float.parseFloat(parts[1]);
                String label = parts[2];
                map.put(Range.closedOpen(lower, upper), label);
            }
        }
    }

    public String getAiHelpLabel(float ammount) {
        String label = aihelpLabelMap.get(ammount);
        return label != null ? label : "Y";
    }

    public String getAiHelpPay30Label(float ammount) {
        String label = aihelpLabelPay30Map.get(ammount);
        return label != null ? label : "Q";
    }

    public String getAiHelpServerLabel(int serverOpenDay) {
        String label = aihelpLabelServerMap.get((float) serverOpenDay);
        return label != null ? label : "Server_O";
    }


    public int getLoginCodeErrNum() {
        return loginCodeErrNum;
    }

    private float[] getEndlessCoinFunParams(String key, float[] defaultValue) {
        String s = getCell(key).getString(null);
        if (StringUtils.isEmpty(s)) {
            return defaultValue;
        } else {
            String[] parts = s.split(",");
            return new float[]{Float.parseFloat(parts[0]), Float.parseFloat(parts[1])};
        }
    }

    private Cell getCell(String name) {
        Row row = rowMap.get(name);
        return row != null ? row.getCellByName("value") : Cell.Null;
    }

    private void initEquipRankWeight() {
        List<Integer> weight = Lists.newArrayList(160, 120, 80, 40, 10);
        equipRankWeight = new ConcurrentHashMap<Integer, Integer>();
        for (int rank = this.minUserEquipRank; rank <= this.maxUserEquipRank; rank++) {
            equipRankWeight.put(rank, weight.get(rank));
        }

//        decomposeEquipLevelMap.put(ConfUtil.getDataLevel(30), 18);
//        decomposeEquipLevelMap.put(ConfUtil.getDataLevel(25), 13);
        decomposeEquipLevelMap.put(ConfUtil.getDataLevel(5), 6);
        decomposeEquipLevelMap.put(ConfUtil.getDataLevel(4), 5);
        decomposeEquipLevelMap.put(ConfUtil.getDataLevel(3), 4);
        decomposeEquipLevelMap.put(ConfUtil.getDataLevel(2), 3);
        decomposeEquipLevelMap.put(ConfUtil.getDataLevel(1), 2);
    }

    private void initResChangeRateMap(String resChangeRate) {
        List<GlobalType> gt = Lists.newArrayList(GlobalType.food, GlobalType.oil, GlobalType.iron, GlobalType.rareEarth, GlobalType.mojo,
                GlobalType.itemTreasureMapBox, GlobalType.highEnergeOre);
        List<Integer> resChangeRateList = GameUtility.convertStringToList(resChangeRate, Integer.class);
        for (int index = 0; index < Math.min(gt.size(), resChangeRateList.size()); index++) {
            resChangeRateMap.put(gt.get(index).id(), resChangeRateList.get(index));
            resLoadMap.put(gt.get(index).id(), resChangeRateList.get(index));
        }

        if (resChangeRateList.size() != gt.size()) {
            LoggerService.error("init global conf res change rate error! resChangeRate={}, globalType={}", resChangeRate, JsonUtils.toString(gt));
        }
    }

    public void parseInitBuilding(String bStr) {
        String[] buildArr = bStr.split(";");
        for (String str : buildArr) {
            String[] strArr = str.split(",");
            if (strArr.length != 3) {
                continue;
            }
            initBuild.add(Integer.parseInt(strArr[0]));
            initBuild.add(ConfUtil.getDataLevel(Integer.parseInt(strArr[1])));
            initBuild.add(Integer.parseInt(strArr[2]));
        }
    }

    public void parseInitBuilding2(String bStr) {
        String[] buildArr = bStr.split(";");
        for (String str : buildArr) {
            String[] strArr = str.split(",");
            if (strArr.length != 3) {
                continue;
            }
            initBuild2.add(Integer.parseInt(strArr[0]));
            initBuild2.add(ConfUtil.getDataLevel(Integer.parseInt(strArr[1])));
            initBuild2.add(Integer.parseInt(strArr[2]));
        }
    }

    public void parseInitInactiveBuildings(String bStr) {
        String[] buildArr = bStr.split(";");
        for (String str : buildArr) {
            String[] strArr = str.split(",");
            if (strArr.length != 3) {
                continue;
            }
            initInactiveBuilds.add(Integer.parseInt(strArr[0]));
            initInactiveBuilds.add(ConfUtil.getDataLevel(Integer.parseInt(strArr[1])));
            initInactiveBuilds.add(Integer.parseInt(strArr[2]));
        }
    }

    public void parseOpenBlock(String openStr) {
        String[] openArr = openStr.split(";");
        for (String str : openArr) {
            String[] strArr = str.split(",");
            if (strArr.length != 2) {
                continue;
            }
            outCityOpenBlock.add(Integer.parseInt(strArr[0]));
            outCityOpenBlock.add(Integer.parseInt(strArr[1]));
        }
    }

    public void parseComebackPushTime(String comebackPushTimeStr) {
        String[] comebackPushTimeArr = comebackPushTimeStr.split(";");
        for (String str : comebackPushTimeArr) {
            String[] strArr = str.split(",");
            if (strArr.length != 2) {
                continue;
            }
            comebackPushTimeMap.put(Integer.parseInt(strArr[0]), ConfUtil.getDataLevel(Integer.parseInt(strArr[1])));
        }
    }
    public void parseComebackRewardPushTime(String comebackRewardPushTimeStr) {
        String[] comebackRewardPushTimeArr = comebackRewardPushTimeStr.split(";");
        for (String str : comebackRewardPushTimeArr) {
            String[] strArr = str.split(",");
            if (strArr.length != 2) {
                continue;
            }
            comebackRewardPushTimeMap.put(Integer.parseInt(strArr[0]), ConfUtil.getDataLevel(Integer.parseInt(strArr[1])));
        }
    }

    public void parseAttackAllianceBuildingSoldierPowerMap(String str) {
        attackAllianceBuildingSoldierPowerList = GameUtility.convertStringToList(str, Integer.class);
    }

    public void parseAttackAllianceBuildingCityLvs(String str) {
        attackAllianceBuildingCityLevels = GameUtility.convertStringToList(str, Integer.class);
    }

    public int getMiniPowerCanAttackBuilding() {
        int serverOpenTime = ActivityConfManager.instance.getServerLoopOpenTime();
        Instant instant = Instant.ofEpochMilli(serverOpenTime * 1000L);
        LocalDateTime openServerDateTime = LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
        Duration duration = Duration.between(openServerDateTime, LocalDateTime.now());
        long originalDuraDays = duration.toDays();
        List<Integer> limitList = GlobalConf.instance.getAttackAllianceBuildingSoldierPowerList();
        int limitSoldierPower = 0;
        int size = limitList.size();
        for (int i = 0; i < size; i += 3) {
            if (originalDuraDays >= limitList.get(i) && originalDuraDays <= limitList.get(i + 1)) {
                limitSoldierPower = limitList.get(i + 2);
                break;
            }

        }
        LoggerService.debug("getMiniPowerCanAttackBuilding openServerDateTime:{}, now:{}, final originalDuraDays :{}, limitSoldierPower:{}", openServerDateTime, LocalDateTime.now(), originalDuraDays, limitSoldierPower);

        return limitSoldierPower;
    }

    public int getMiniCityLvCanAttackBuilding() {
        int serverOpenTime = ActivityConfManager.instance.getServerLoopOpenTime();
        Instant instant = Instant.ofEpochMilli(serverOpenTime * 1000L);
        LocalDateTime openServerDateTime = LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
        Duration duration = Duration.between(openServerDateTime, LocalDateTime.now());
        long originalDuraDays = duration.toDays();
        List<Integer> limitList = GlobalConf.instance.getAttackAllianceBuildingCityLevel();
        int limitCityLv = 0;
        int size = limitList.size();
        for (int i = 0; i < size; i += 3) {
            if (originalDuraDays >= limitList.get(i) && originalDuraDays <= limitList.get(i + 1)) {
                limitCityLv = ConfUtil.getDataLevel(limitList.get(i + 2));
                break;
            }

        }
        LoggerService.debug("get min citylv openServerDateTime:{}, now:{}, final originalDuraDays :{}, cityLv:{}", openServerDateTime, LocalDateTime.now(), originalDuraDays, limitCityLv);

        return limitCityLv;
    }
    
    public void parseInCityWarTime(String inCityWarTime) {
        String[] inCityWarTimeArr = inCityWarTime.split(",");
        for (int i=0;i<inCityWarTimeArr.length;i++) {
            int value = Integer.parseInt(inCityWarTimeArr[i]);
            inCityWarTimeMap.put(i, value);
        }
    }
    
    public void parseEndlessEshopResetPrice(String endlessEshopResetPriceStr) {
        String[] endlessEshopResetPriceArr = endlessEshopResetPriceStr.split(",");
        for (int i=0;i<endlessEshopResetPriceArr.length;i++) {
            int value = Integer.parseInt(endlessEshopResetPriceArr[i]);
            endlessEshopResetPrice.put(i, value);
        }
    }
    
    public int getInCityWarTime(int count) {
        if(count >= inCityWarTimeMap.size()){
            return inCityWarTimeMap.get(inCityWarTimeMap.size()-1);
        }
        return inCityWarTimeMap.get(count);
    }
    
    public void parseAlliRecomFilterStartTime(String alliRecomFilterStartTimeStr) {
        String[] strArr = alliRecomFilterStartTimeStr.split(":");
        if (strArr.length == 2) {
            int hour = Integer.parseInt(strArr[0]);
            int miute = Integer.parseInt(strArr[1]);
            if(miute > 59 || miute < 0){
                LoggerService.error("init global conf allianceRecom_filter_start_time error! allianceRecom_filter_start_time={}", alliRecomFilterStartTimeStr);
            }
            if(hour > 23 || hour < 0){
                LoggerService.error("init global conf allianceRecom_filter_start_time error! allianceRecom_filter_start_time={}", alliRecomFilterStartTimeStr);
            }
            Calendar calendar = Calendar.getInstance();
            calendar.set(calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH),hour, miute, 59);
            alliRecomFilterStartTime = calendar.getTime().getTime();
            
        }
    }
    
    public long getAlliRecomEventStartTime(){
        long now = Time.nowLong();
        if(now > alliRecomFilterStartTime){
            return alliRecomFilterStartTime + 24*Time.Hour - now;
        }
        return alliRecomFilterStartTime - now;
    }
    
    /**
     * 选择在0点执行，按天保留数据
     * @return
     */
    public long getClearInCityWarLogDelayTime(){
        Calendar calendar = Calendar.getInstance();
        calendar.set(calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH),23, 59, 59);
        long time = calendar.getTime().getTime();
        long delay = time - Time.nowLong();
        return delay;
    }
    
    public void parseWorldChatCityLevel(String worldChatCityLevelStr) {
        String[] worldChatCityLevelArr = worldChatCityLevelStr.split(";");
        for (int i=0;i<worldChatCityLevelArr.length;i++) {
            String value = worldChatCityLevelArr[i];
            String[] arr = value.split(",");
            if(arr.length != 3){
                LoggerService.error("init global conf minChatCityLevel lenght error!");
                continue;
            }
            int min = Integer.parseInt(arr[0]);
            int max = Integer.parseInt(arr[1]);
            int level = ConfUtil.getDataLevel(Integer.parseInt(arr[2]));
            this.worldChatCityLevelMap.put(Range.closedOpen(min, max), level);
        }
    }
    
    public void parseMailChatCityLevel(String mailChatCityLevelStr) {
        String[] mailChatCityLevelArr = mailChatCityLevelStr.split(";");
        for (int i=0;i<mailChatCityLevelArr.length;i++) {
            String value = mailChatCityLevelArr[i];
            String[] arr = value.split(",");
            if(arr.length != 3){
                LoggerService.error("init global conf minChatCityLevel lenght error!");
                continue;
            }
            int min = Integer.parseInt(arr[0]);
            int max = Integer.parseInt(arr[1]);
            int level = ConfUtil.getDataLevel(Integer.parseInt(arr[2]));
            this.mailChatCityLevelMap.put(Range.closedOpen(min, max), level);
        }
    }
    
    private Cell getCellValue(String attributeName) {
        return rowMap.get(attributeName).getCellByName("value");
    }

    @MessageField(name = "tel_cst")
    public int getTeleportCost() {
        return teleportCost;
    }

    @MessageField(name = "rc_cst")
    public int getRecallCost() {
        return recallCost;
    }

    @MessageField(name = "sh_cst")
    public int getShieldCost() {
        return shieldCost;
    }

    @MessageField(name = "sh_t")
    public int getShieldTime() {
        return shieldTime;
    }

    @MessageField(name = "init_mojo")
    public int getInitMojo() {
        return initMojo;
    }

    @MessageField(name = "cst_free_time")
    public int getConstructFreeTime() {
        return constructFreeTime;
    }

    @MessageField(name = "rec_bs_cont")
    public int getRecruitWarriorBaseCount() {
        return recruitWarriorBaseCount;
    }

    @MessageField(name = "cure_consm")
    public int getCureConsumPercent() {
        return cureConsumPercent;
    }

    @MessageField(name = "rdc_def")
    public int getBuildingHpBurnSpeed() {
        return reduceCityDefence;
    }

    @MessageField(name = "burn")
    public int getBurningTime() {
        return burningTime;
    }

    @MessageField(name = "ret_res")
    public int getReturnOfResources() {
        return returnOfResources;
    }

    @MessageField(name = "b_hp_rs")
    public int getBuildingHpRecoverSpeed() {
        return buildingHpRecoverSpeed;
    }

    @MessageField(name = "cure_time_pre")
    public int getCureTimePercent() {
        return cureTimePercent;
    }
    
    @MessageField(name = "cure_time_pre_list")
    public List<Integer> getCureTimePercentList() {
        return cureTimePercentList;
    }

    @MessageField(name = "def_build_qu")
    public int getDefaultBuildQueue() {
        return defaultBuildQueue;
    }

    @MessageField(name = "def_march_qu")
    public int getDefaultMarchingQueue() {
        return defaultMarchingQueue;
    }

    @MessageField(name = "trns_spd")
    public int getTransportMarchSpeed() {
        return transportMarchSpeed;
    }

    @MessageField(name = "out_open")
    public List<Integer> getOutCityOpenBlock() {
        return outCityOpenBlock;
    }

    @MessageField(name = "spy_spd")
    public int getSpyMarchSpeed() {
        return spyMarchSpeed;
    }

    @MessageField(name = "rcd")
    public int getReduceCityDefence() {
        return reduceCityDefence;
    }

    @MessageField(name = "itm")
    public int getInitTroopMax() {
        return initTroopMax;
    }

    @MessageField(name = "adpcd")
    public int getAllianceDonateProduceCD() {
        return allianceDonateProduceCD;
    }

    @MessageField(name = "antdpcd")
    public int getAllianceNotToDonateProduceCD() {
        return allianceNotToDonateProduceCD;
    }

    @MessageField(name = "bsgc")
    public int getBattlegroundSoliderGroupCount() {
        return battlegroundSoliderGroupCount;
    }

    @MessageField(name = "tstn")
    public int getTroopSoliderTypeNum() {
        return troopSoliderTypeNum;
    }

    @MessageField(name = "stone_lvl")
    public int getStoneMineUnlockLvl() {
        return stoneMineUnlockLvl;
    }

    @MessageField(name = "iron_lvl")
    public int getIronMineUnlockLvl() {
        return ironMineUnlockLvl;
    }

    @MessageField(name = "trans_rate")
    public int getTransportRate() {
        return transportRate;
    }

    @MessageField(name = "sfc")
    public int getSetFlagcost() {
        return setFlagcost;
    }

    @MessageField(name = "iaf")
    public String getInitAllianceFlag() {
        return initAllianceFlag;
    }

    @MessageField(name = "ifsint")
    public int getIncreaseFarmSpeedInAllianceTerritory() {
        return increaseFarmSpeedInAllianceTerritory;
    }

    @MessageField(name = "iwrint")
    public int getIncreaseWoundedRateInAllianceTerritory() {
        return increaseWoundedRateInAllianceTerritory;
    }

    @MessageField(name = "cac")
    public int getCreateAllianceCost() {
        return createAllianceCost;
    }

    @MessageField(name = "tate")
    public int getResToAllianceTechExp() {
        return resToAllianceTechExp;
    }

    @MessageField(name = "rad")
    public int getResToAllianceDonate() {
        return resToAllianceDonate;
    }

    @MessageField(name = "po")
    public int getAttackNPCStamina() {
        return attackNPCStamina;
    }

    @MessageField(name = "srcd")
    public int getStaminaRecoverCD() {
        return staminaRecoverCD;
    }

    @MessageField(name = "ista")
    public int getInitStamina() {
        return initStamina;
    }

    @MessageField(name = "mae")
    public int getMojoToAllianceExp() {
        return mojoToAllianceExp;
    }

    @MessageField(name = "mad")
    public int getMojoToAllianceDonate() {
        return mojoToAllianceDonate;
    }

    @MessageField(name = "wofm")
    public int getWallOutfireMojo() {
        return wallOutfireMojo;
    }

    @MessageField(name = "deb_abd")
    public int getDebuffAllianceBuildingDestroy() {
        return debuffAllianceBuildingDestroy;
    }

    @MessageField(name = "rtas")
    public int getResourceToAllianceScore() {
        return resourceToAllianceScore;
    }

    @MessageField(name = "mtas")
    public int getMojoToAllianceScore() {
        return mojoToAllianceScore;
    }

    @MessageField(name = "fnmvl")
    public int getFindNodeMinVipLevel() {
        return findNodeMinVipLevel;
    }

    public int getWallBurnSpeed() {
        return wallBurnSpeed;
    }

    public List<Integer> getInitBuild() {
        return initBuild;
    }

    @MessageField(name = "blll")
    public int getBlacklandLimitLevel() {
        return blacklandLimitLevel;
    }

    @MessageField(name = "ahc")
    public int getAllianceHelpCount() {
        return allianceHelpCount;
    }

    public int getAllianceHelpTime() {
        return allianceHelpTime;
    }

    public int getMinUserEquipRank() {
        return minUserEquipRank;
    }

    public int getMaxUserEquipRank() {
        return maxUserEquipRank;
    }

    public int getLoginChatMsgNum() {
        return loginChatMsgNum;
    }

    public int getRefreshChatMsgNum() {
        return refreshChatMsgNum;
    }
    
    @MessageField(name = "alli_in_m_c")
    public int getAllianceInitMemberCount() {
        return allianceInitMemberCount;
    }

    public int getMaxCommonRankInfoNum() {
        return maxCommonRankInfoNum;
    }

    public int getInitRallyTroopCount() {
        return initRallyTroopCount;
    }

    @MessageField(name = "black_speed")
    public float getBlacklandSpeedRate() {
        return blacklandSpeedRate;
    }

    @MessageField(name = "aris")
    public List<Integer> getAllianceRankInitSize() {
        return allianceRankInitSize;
    }

    @MessageField(name = "args")
    public List<Integer> getAllianceRankGrowSize() {
        return allianceRankGrowSize;
    }

    public int getMonsterNodeLifeTime() {
        return monsterNodeLifeTime;
    }

    public int getResourceNodeLifeTime() {
        return resourceNodeLifeTime;
    }

    @MessageField(name = "atbr")
    public List<Reward> getAllianceTerritoryBaseReward() {
        return allianceTerritoryBaseReward;
    }

    @MessageField(name = "arc")
    public List<Float> getAllianceTerritoryRankCoefficient() {
        return allianceTerritoryRankCoefficient;
    }

    @MessageField(name = "admr")
    public List<Integer> getAllianceDepotMinResource() {
        return allianceDepotMinResource;
    }

    @MessageField(name = "afc")
    public int getAllianceFlagCount() {
        return allianceFlagCount;
    }

    @MessageField(name = "rcr")
    public String getResChangeRate() {
        return GameUtility.parseTypeCountMapToString(this.resChangeRateMap);
    }

    @MessageField(name = "tran_l")
    public int getTransportLimit() {
        return transportLimit;
    }

    @MessageField(name = "tran_to_max")
    public int getTransportToMax() {
        return transportToMax;
    }

    @MessageField(name = "tran_from_max")
    public int getTransportFromMax() {
        return transportFromMax;
    }

    @MessageField(name = "res_l")
    public Map<Integer, Integer> getResLoadMap() {
        return this.resLoadMap;
    }

    public Map<Integer, Integer> getEquipRankWeight() {
        return equipRankWeight;
    }

    public Map<Integer, Integer> getDecomposeEquipLevelMap() {
        return decomposeEquipLevelMap;
    }

    public Map<String, Row> getRowMap() {
        return rowMap;
    }

    public List<Reward> getInitItem() {
        return initItem;
    }

    @MessageField(name = "jocar")
    public List<Reward> getJoinOrCreateAllianceReward() {
        return joinOrCreateAllianceReward;
    }
    
    public List<Reward> getJoinOrCreateAllianceReward1() {
        return joinOrCreateAllianceReward1;
    }

    @MessageField(name = "canc")
    public int getChangeAllianceNameCost() {
        return changeAllianceNameCost;
    }

    @MessageField(name = "scfc")
    public int getSetCustomFlagCost() {
        return setCustomFlagCost;
    }

    @MessageField(name = "snpcd")
    public int getSystemNoticePlayCD() {
        return systemNoticePlayCD;
    }

    public int getAttackRelicsCount() {
        return attackRelicsCount;
    }

    @MessageField(name = "trans_res")
    public int getTransferResourceLimit() {
        return transferResourceLimit;
    }

    public Map<Integer, Integer> getResChangeRateMap() {
        return resChangeRateMap;
    }

    public List<Reward> getInitResource() {
        return initResource;
    }

    public List<Reward> getInitSolider() {
        return initSolider;
    }

    public List<Reward> getInitWoundSoldier() {
        return initWoundSoldier;
    }

    public long getNoviceProtectTime() {
        return noviceProtectTime;
    }

    @MessageField(name = "npcl")
    public int getNoviceProtectCityLevel() {
        return noviceProtectCityLevel;
    }

    @MessageField(name = "tsll")
    public int getTransferServerLevelLimit() {
        return transferServerLevelLimit;
    }

    public List<Reward> getInitUserCityBuff() {
        return initUserCityBuff;
    }

    public int getWelcomeMail1TextID() {
        return welcomeMail1TextID;
    }

    public int getWelcomeMail2TextID() {
        return welcomeMail2TextID;
    }

    public List<Reward> getWelcomeMail2Reward() {
        return welcomeMail2Reward;
    }

    public List<Reward> getWelcomeMail1Reward() {
        return welcomeMail1Reward;
    }
    
    public int getWelcomeMail1TaiQiTextID() {
        return welcomeMail1TaiQiTextID;
    }

    public int getWelcomeMail2TaiQiTextID() {
        return welcomeMail2TaiQiTextID;
    }

    public List<Reward> getWelcomeMail2TaiQiReward() {
        return welcomeMail2TaiQiReward;
    }

    public List<Reward> getWelcomeMail1TaiQiReward() {
        return welcomeMail1TaiQiReward;
    }

    @MessageField(name = "itr")
    public int getInitTaxRate() {
        return initTaxRate;
    }

    @MessageField(name = "mtsr")
    public int getMarchTimeSpeedRatio() {
        return marchTimeSpeedRatio;
    }

    public int getWelcomeMailCityLevel() {
        return welcomeMailCityLevel;
    }

    @MessageField(name = "iancd")
    public int getInitAllianceDonateCD() {
        return initAllianceDonateCD;
    }

    @MessageField(name = "ficm")
    public int getFlagInitCostMojo() {
        return flagInitCostMojo;
    }

    @MessageField(name = "fmacm")
    public int getFlagAddCostMojo() {
        return flagAddCostMojo;
    }

    @MessageField(name = "fmcm")
    public int getFlagMaxCostMojo() {
        return flagMaxCostMojo;
    }

    @MessageField(name = "fmts")
    public int getFlagMojoToScore() {
        return flagMojoToScore;
    }

    @MessageField(name = "asor")
    public int getAllianceScoreOutfireRatio() {
        return allianceScoreOutfireRatio;
    }

    public int getAllianceDepotMinResourceByGid(int gid) {
        int count = 0;
        for (int index = 0; index < GlobalConf.instance.getAllianceDepotMinResource().size(); index += 2) {
            if (this.allianceDepotMinResource.get(index) == gid) {
                count = this.allianceDepotMinResource.get(index + 1);
                break;
            }
        }
        return count;
    }

    public int getInitResource(int gid) {
        for (Reward r : this.initResource) {
            if (r.getId() == gid)
                return r.getCount();
        }
        return 0;
    }

    @MessageField(name = "cr_spd")
    public int getCrownMarchSpeed() {
        return crownMarchSpeed;
    }

    @MessageField(name = "pu_lc")
    public int getPuppetLevelCount() {
        return puppetLevelCount;
    }

    @MessageField(name = "pu_bl")
    public int getPuppetBuildingLevel() {
        return puppetBuildingLevel;
    }

    public int getMaxWorshipAllianceFlagTime() {
        return maxWorshipAllianceFlagTime;
    }

    @MessageField(name = "mutn")
    public int getMaxUserTagNum() {
        return maxUserTagNum;
    }

    @MessageField(name = "ckmcd")
    public int getChangeKingdomMemberCD() {
        return changeKingdomMemberCD;
    }

    @MessageField(name = "cdkncd")
    public int getChaggeKingdomNameCD() {
        return chaggeKingdomNameCD;
    }

    @MessageField(name = "ckrcd")
    public int getChangeKingdomResourceCD() {
        return changeKingdomResourceCD;
    }

    @MessageField(name = "adt")
    public int getAllianceDonateTimes() {
        return allianceDonateTimes;
    }

    @MessageField(name = "adrm")
    public int getAllianceDonateResetMojo() {
        return allianceDonateResetMojo;
    }

    public List<Integer> getInitBuild2() {
        return initBuild2;
    }

    public int getKingdomWarAlliancePointUnit() {
        return kingdomWarAlliancePointUnit;
    }
    
    public int getViceCityWarAlliancePointUnit() {
        return viceCityWarAlliancePointUnit;
    }
    
    public int getViceCityWarAlliancePointMax() {
        return viceCityWarAlliancePointMax;
    }

    public int getKingdomWarAlliancePointMax() {
        return kingdomWarAlliancePointMax;
    }

    public int getKingdomWarResourceUnit() {
        return kingdomWarResourceUnit;
    }

    public int getKingdomWarResourceMax() {
        return kingdomWarResourceMax;
    }
    
    public int getViceCityWarResourceUnit() {
        return viceCityWarResourceUnit;
    }

    public int getViceCityWarResourceMax() {
        return viceCityWarResourceMax;
    }

    public float getChangeKingdomResourceProb() {
        return changeKingdomResourceProb;
    }

    @MessageField(name = "mtfn")
    public int getMaxTopicFollowNum() {
        return maxTopicFollowNum;
    }

    @MessageField(name = "tnrs")
    public int getTerritoryNormalResourceSpeedAdd() {
        return territoryNormalResourceSpeedAdd;
    }

    public int getChatFrequency() {
        return chatFrequency;
    }

    public int getAllianceChiefExpireDay() {
        return allianceChiefExpireDay;
    }

    public int getAllianceMemberExpireDay() {
        return allianceMemberExpireDay;
    }

    @MessageField(name = "fn")
    public int getFamilyNum() {
        return familyNum;
    }

    public int getMaxAllianceRelationRequestNum() {
        return maxAllianceRelationRequestNum;
    }

    public float getAllyTaxRate() {
        return allyTaxRate;
    }

    @MessageField(name = "rdl")
    public List<Integer> getRallyDurationList() {
        return rallyDurationList;
    }

    public int[] getRallyDurations() {
        int[] arrs = new int[this.rallyDurationList.size()];
        for (int i = 0; i < this.rallyDurationList.size(); i++) {
            arrs[i] = 60 * 1000 * this.rallyDurationList.get(i);
        }
        return arrs;
    }

    @MessageField(name = "ab_rdl")
    public List<Integer> getArtifactBossRallyDurationList() {
        return artifactBossRallyDurationList;
    }

    public int[] getArtifactBossRallyDurations() {
        int[] arrs = new int[this.artifactBossRallyDurationList.size()];
        for (int i = 0; i < this.artifactBossRallyDurationList.size(); i++) {
            arrs[i] = 60 * 1000 * this.artifactBossRallyDurationList.get(i);
        }
        return arrs;
    }

    public int getMaxReportTimes() {
        return maxReportTimes;
    }

    public long getSeaShopRefreshInterval() {
        return seaShopRefreshInterval;
    }
    
    public long getSeaShopRefreshInterval2() {
        return seaShopRefreshInterval2;
    }
    
    public long getEndlessShopRefreshInterval() {
        return endlessShopRefreshInterval;
    }


    public int getSeaShopMaxBuyItems() {
        return seaShopMaxBuyItems;
    }

    @MessageField(name = "cknm")
    public int getChangeKingdomNameMojo() {
        return changeKingdomNameMojo;
    }

    @MessageField(name = "tst")
    public int getTransferServerTime() {
        return transferServerTime;
    }

    public int getMaxReportAllianceTimes() {
        return maxReportAllianceTimes;
    }

    @MessageField(name = "mmcits")
    public int getMinMoveCityInTerritorySize() {
        return minMoveCityInTerritorySize;
    }

    public int getPuppetWoundRate() {
        return puppetWoundRate;
    }

    @MessageField(name = "apgbt")
    public int getAlliancePortalGateBuildingTime() {
        return alliancePortalGateBuildingTime;
    }

    @MessageField(name = "apghds")
    public int getAlliancePortalGateHpDownSpeed() {
        return alliancePortalGateHpDownSpeed;
    }

    @MessageField(name = "apgad")
    public int getAlliancePortalGateAttackDamage() {
        return alliancePortalGateAttackDamage;
    }

    public List<Integer> getSeaShopResetMojo() {
        return seaShopResetMojo;
    }
    
    public List<Integer> getSeaShopResetMojo2() {
        return seaShopResetMojo2;
    }

    @MessageField(name = "madexp")
    public int getMaxAllianceDonateExp() {
        return maxAllianceDonateExp;
    }

    public int getTowerScore() {
        return towerScore;
    }

    public int getKingdomScore() {
        return kingdomScore;
    }
    
    @MessageField(name = "v_c_s1")
    public int getViceCityScore() {
        return viceCityScore;
    }
    @MessageField(name = "v_c_s2")
    public int getViceCityScore2() {
        return viceCityScore2;
    }
    @MessageField(name = "v_c_s3")
    public int getViceCityScore3() {
        return viceCityScore3;
    }

    public int getCrownFightDuration() {
        return crownFightDuration;
    }

    public int getCrownGuardDuration() {
        return crownGuardDuration;
    }
    
    public int getViceCityWarDuration() {
        return viceCityWarDuration;
    }

    @MessageField(name = "pgcm")
    public int getPortalGateCostMojo() {
        return portalGateCostMojo;
    }

    public int getOutfireAllianceBuildingLevel() {
        return outfireAllianceBuildingLevel;
    }

    public int getOutfireAllianceBuildingCD() {
        return outfireAllianceBuildingCD;
    }

    public int getAllianceRelationRejectCD() {
        return allianceRelationRejectCD;
    }

    public int getAllianceBossStartTime() {
        return allianceBossStartTime;
    }

    @MessageField(name = "maabcl")
    public int getMinAttackAllianceBuildingCityLevel() {
        return minAttackAllianceBuildingCityLevel;
    }

    @MessageField(name = "dcl")
    public int getDrawCityLevel() {
        return drawCityLevel;
    }

    @MessageField(name = "dlrm")
    public int getDrawLuckResetMojo() {
        return drawLuckResetMojo;
    }

    public int getAllianceBossFlagBurningInterval() {
        return 5;
    }

    public String getPropsExpireReward() {
        return PropsExpireReward;
    }

    public int getDrawLuckSize() {
        return drawLuckSize;
    }

    public int getDrawDivineSize() {
        return drawDivineSize;
    }

    @MessageField(name = "rat")
    public int getRetreatAbleTime() {
        return retreatAbleTime;
    }

    public long getRetreatAbleTimeLong() {
        return retreatAbleTime * Time.Second;
    }

    public int getAllianceBossCd() {
        return allianceBossCd;
    }

    public int getAllianceBossAttackFlagDamagePerHour() {
        return allianceBossAttackFlagDamage / 5 * 3600;
    }

    // 每次攻击减少血量
    @MessageField(name = "ab_afd")
    public int getBossAttackFlagDamage() {
        return allianceBossAttackFlagDamage;
    }

    @MessageField(name = "rful")
    public int getRedFarmUnlockLevel() {
        return redFarmUnlockLevel;
    }

    @MessageField(name = "rfpsr")
    public int getRedFarmProductionSpeedRate() {
        return redFarmProductionSpeedRate;
    }

    public int getRedFarmLevel1ProduceTime() {
        return redFarmLevel1ProduceTime;
    }

    public int getRedFarmLevel2ProduceTime() {
        return redFarmLevel2ProduceTime;
    }

    public Map<Integer, Integer> getRedFarmProduceTimeMap() {
        Map<Integer, Integer> map = Maps.newHashMap();
        map.put(ConfUtil.getDataLevel(1), this.redFarmLevel1ProduceTime);
        map.put(ConfUtil.getDataLevel(2), this.redFarmLevel2ProduceTime);
        return map;
    }

    @MessageField(name = "rfptl")
    public List<Integer> getRedFarmProduceTimeList() {
        Map<Integer, Integer> map = this.getRedFarmProduceTimeMap();
        return GameUtility.convertMapToIntList(map);
    }

    @MessageField(name = "ab_size")
    public int getAllianceBossTerritoryLimit() {
        return allianceBossTerritoryLimit;
    }

    public void testSetAllianceBossTerritoryLimit() {
        this.allianceBossTerritoryLimit = 150; //这是一个测试函数，150能够保证联盟领土至少有一面旗帜
    }

    @MessageField(name = "ab_mr")
    public float getAllianceBossMarchRate() {
        return allianceBossMarchRate;
    }

    public int getAllianceBossIncreaseWave() {
        return allianceBossIncreaseWave;
    }

    public int getAllianceBossIncreasePercentage() {
        return allianceBossIncreasePercentage;
    }

    public int computeAllianceBossIncreaseRate(int allianceCount) {
        int increateRate = 0;
        for (Entry<Integer, Integer> entry : this.allianceBossIncreaseRateMap.entrySet()) {
            if (allianceCount >= entry.getKey()) {//TreeMap保证了key是按照从大到小排列
                increateRate = entry.getValue();
            }
        }
        return increateRate;
    }

    public int getAllianceBossFlagMonsterTimeMin() {
        return allianceBossFlagMonsterTimeMin;
    }

    public int getAllianceBossFlagMonsterTimeMax() {
        return allianceBossFlagMonsterTimeMax;
    }

    public List<Integer> getAllianceBossCloseDays() {
        return allianceBossCloseDays;
    }

    @MessageField(name = "bind_c_rs")
    public int getBindChannelMojoReward() {
        return bindChannelMojoReward;
    }
    
    @MessageField(name = "bind_c_rs2")
    public int getBindChannelMojoReward2() {
        return bindChannelMojoReward2;
    }

    @MessageField(name = "e_m_cost")
    public int getEventMonsterCost() {
        return eventMonsterCost;
    }

    @MessageField(name = "rem_cost")
    public int getRemKillCost() {
        return remKillCost;
    }

    @MessageField(name = "cwmap")
    public int getCrossWarMinAlliancePower() {
        return crossWarMinAlliancePower;
    }

    public int getServerLoopOpenTimeNotTranslate() {
        return serverLoopOpenTimeNotTranslate;
    }

    @MessageField(name = "mcl")
    public int getMinChatLevel() {
        return minChatLevel;
    }

    @MessageField(name = "macl")
    public int getMinActivityChatLevel() {
        return minActivityChatLevel;
    }

    @MessageField(name = "wccl")
    public String getWorldChatCityLevel() {
        return worldChatCityLevel;
    }

    @MessageField(name = "mccl")
    public String getMailChatCityLevel() {
        return mailChatCityLevel;
    }
    
    @MessageField(name = "trans_res_no_paid")
    public int getTransferResourceLimitNoPaid() {
        return transferResourceLimitNoPaid;
    }

    public int getFirstCrossWarScore() {
        return firstCrossWarScore;
    }

    @MessageField(name = "cwti")
    public int getCrossWarTruceInterval() {
        return crossWarTruceInterval;
    }

    @MessageField(name = "mdml")
    public int getMinDonateMojoLevel() {
        return minDonateMojoLevel;
    }

    public int getCrossWarTruceTime() {
        return (int) (crossWarTruceInterval * Time.Hour / 1000);
    }

    @MessageField(name = "mcrt")
    public int getMaxChangeRelationTimes() {
        return maxChangeRelationTimes;
    }

    public int getAllianceBuildingBurnTimeRatio() {
        return allianceBuildingBurnTimeRatio;
    }

    public int getAllianceBuildingMinBurnTime() {
        return allianceBuildingMinBurnTime;
    }

    @MessageField(name = "jab")
    public int getJoinAlliBattleTime() {
        return joinAlliBattleTime;
    }

    @MessageField(name = "bamcc")
    public int getBuildAllianceMajoCityCost() {
        return buildAllianceMajoCityCost;
    }

    @MessageField(name = "aboc")
    public int getAlliBattleOpenCondition() {
        return alliBattleOpenCondition;
    }

    @MessageField(name = "mabt")
    public int getMaxAlliBattleTimes() {
        return maxAlliBattleTimes;
    }

    @MessageField(name = "fabt")
    public int getFinishAlliBattleTime() {
        return finishAlliBattleTime;
    }

    public int getAllianceMemberJoinAlliBattleTimeLimit() {
        return allianceMemberJoinAlliBattleTimeLimit;
    }

    public int getMaxAttackAlliBattleTimes() {
        return maxAttackAlliBattleTimes;
    }

    public int getAlliBattleLostRate() {
        return alliBattleLostRate;
    }

    public int getAlliBattleWoundRate() {
        return alliBattleWoundRate;
    }

    @MessageField(name = "abcr")
    public int getAlliBattleCureRate() {
        return alliBattleCureRate;
    }
    
    @MessageField(name = "p_m_r")
    public float getPveMarchtimeRate(){
        return pveMarchtimeRate; 
    }

    public int getAlliBattleRewardRatio1() {
        return alliBattleRewardRatio1;
    }

    public int getAlliBattleRewardRatio2() {
        return alliBattleRewardRatio2;
    }

    @MessageField(name = "abmcl")
    public int getAlliBattleMinCityLevel() {
        return alliBattleMinCityLevel;
    }

    @MessageField(name = "armt")
    public int getAlliRaidMinTerritory() {
        return alliRaidMinTerritory;
    }

    @MessageField(name = "artpw")
    public int getAlliRaidTimesPerWeek() {
        return alliRaidTimesPerWeek;
    }

    @MessageField(name = "arft")
    public int getAlliRaidFinishTime() {
        return alliRaidFinishTime;
    }

    @MessageField(name = "amjartl")
    public int getAllianceMemberJoinAlliRaidTimeLimit() {
        return allianceMemberJoinAlliRaidTimeLimit;
    }

    @MessageField(name = "armcl")
    public int getAlliRaidMinCityLevel() {
        return alliRaidMinCityLevel;
    }

    public int getAlliRaidLostRate() {
        return alliRaidLostRate;
    }

    public int getAlliRaidWoundRate() {
        return alliRaidWoundRate;
    }

    public int getAlliRaidCureRate() {
        return alliRaidCureRate;
    }

    public double getAlliRaidPersonalScoreRatio1() {
        return alliRaidPersonalScoreRatio1;
    }

    public double getAlliRaidPersonalScoreRatio2() {
        return alliRaidPersonalScoreRatio2;
    }

    public double getAlliRaidPersonalScoreRatio3() {
        return alliRaidPersonalScoreRatio3;
    }

    @MessageField(name = "arot")
    public int getAlliRaidOpenTime() {
        return alliRaidOpenTime;
    }

    public int getAlliRaidBuffRefreshTime() {
        return alliRaidBuffRefreshTime;
    }

    public int getAlliRaidOpenCondition() {
        return alliRaidOpenCondition;
    }

    @MessageField(name = "ssocl")
    public int getSeaShopOpenCityLevel() {
        return seaShopOpenCityLevel;
    }
    
    @MessageField(name = "ssocl2")
    public int getSeaShopOpenCityLevel2() {
        return seaShopOpenCityLevel2;
    }

    @MessageField(name = "ssrtl")
    public int getSeaShopRefreshTimeLimit() {
        return seaShopRefreshTimeLimit;
    }
    
    @MessageField(name = "zcsrtl")
    public int getZCoinShopRefreshTimeLimit() {
        return zCoinShopRefreshTimeLimit;
    }

    @MessageField(name = "dlrtl")
    public int getDrawLuckResetTimeLimit() {
        return drawLuckResetTimeLimit;
    }

    public double getAlliRaidRewardRatio1() {
        return alliRaidRewardRatio1;
    }

    public double getAlliRaidRewardRatio2() {
        return alliRaidRewardRatio2;
    }

    @MessageField(name = "crc")
    public int getChallengeRelicsCount() {
        return challengeRelicsCount;
    }

    @MessageField(name = "mcoo")
    public int getMagicCrystalOreOpenLimit() {
        return magicCrystalOreOpenLimit;
    }

    public List<Integer> getInitInactiveBuilds() {
        return initInactiveBuilds;
    }

    public float getInitGuardianConvertRate() {
        return initGuardianConvertRate;
    }

    @MessageField(name = "igl")
    public int getInitGuardianLimit() {
        return initGuardianLimit;
    }

    @MessageField(name = "rnkr")
    public float getResourceNodeKillScoreRate() {
        return resourceNodeKillScoreRate;
    }

    public Map<Integer, Integer> getInitGuardianSolider() {
        return initGuardianSolider;
    }

    @MessageField(name = "avapl")
    public int getAlliVsAlliancePowerLimit() {
        return alliVsAlliancePowerLimit;
    }

    public int getAlliVsTeamSizeLimit() {
        return alliVsTeamSizeLimit;
    }

    @MessageField(name = "avbl")
    public List<Integer> getAlliVsBetList() {
        return alliVsBetList;
    }

    @MessageField(name = "avbr1")
    public double getAlliVsBetRatio1() {
        return alliVsBetRatio1;
    }

    public double getAlliVsBetRatio2() {
        return alliVsBetRatio2;
    }

    @MessageField(name = "avbr3")
    public double getAlliVsBetRatio3() {
        return alliVsBetRatio3;
    }

    @MessageField(name = "avbcr")
    public int getAlliVsBetCancelRatio() {
        return alliVsBetCancelRatio;
    }

    @MessageField(name = "abrbm")
    public int getAlliBattleRetBaseMojo() {
        return alliBattleRetBaseMojo;
    }

    @MessageField(name = "alhotl")
    public int getAlliHieronOpenTechLevel() {
        return alliHieronOpenTechLevel;
    }

    @MessageField(name = "pray_r")
    public int getPrayerCardDonateRewardRatio() {
        return prayerCardDonateRewardRatio;
    }

    @MessageField(name = "avbcl")
    public int getAlliVsBetCityLevel() {
        return alliVsBetCityLevel;
    }

    @MessageField(name = "ahcr")
    public float getAlliHealCostRatio() {
        return alliHealCostRatio;
    }

    public int getKingdomCrossWarOpenWeek() {
        return kingdomCrossWarOpenWeek;
    }

    public int getKingdomCrossWarAlliNum() {
        return kingdomCrossWarAlliNum;
    }

    public int getKingdomCrossWarGroupNum() {
        return kingdomCrossWarGroupNum;
    }

    public List<Integer> getKingdomCrossWarDelcareWeekDay() {
        return kingdomCrossWarDelcareWeekDay;
    }

    public int getRandomTaskOpenLevel() {
        return randomTaskOpenLevel;
    }

    public int getRandomTaskrepeatedLimit() {
        return randomTaskrepeatedLimit;
    }

    public Integer[] getRandomTaskProportion() {
        return randomTaskProportion;
    }

    public int getRandomTaskCycle() {
        return randomTaskCycle;
    }

    public int getRandomTaskTriggerInterval() {
        return randomTaskTriggerInterval;
    }

    /**
     * 随机任务有效时间，
     **/
    public int getRandomTaskInterval() {
        return 24 * 3600;
    }

    public double getKingdomCrossWarXpRatio1() {
        return kingdomCrossWarXpRatio1;
    }

    public double getKingdomCrossWarXpRatio2() {
        return kingdomCrossWarXpRatio2;
    }

    public double getKingdomCrossWarRewardRatio1() {
        return kingdomCrossWarRewardRatio1;
    }

    public double getKingdomCrossWarRewardRatio2() {
        return kingdomCrossWarRewardRatio2;
    }

    public double getKingdomCrossWarRewardRatio3() {
        return kingdomCrossWarRewardRatio3;
    }

    public List<Reward> getKingdomCrossWarRewardWin() {
        return kingdomCrossWarRewardWin;
    }

    public List<Reward> getKingdomCrossWarRewardLose() {
        return kingdomCrossWarRewardLose;
    }

    @MessageField(name = "ddpc")
    public int getDayDonatePrayerCount() {
        return dayDonatePrayerCount;
    }

    public long getKingdomCrossWarPreviewTime() {
        return kingdomCrossWarPreviewTime;
    }

    @MessageField(name = "kcwcblt")
    public int getKingdomCrossWarClearBlackLandTimeInt() {
        return (int) (kingdomCrossWarClearBlackLandTime / Time.Second);
    }

    public long getKingdomCrossWarClearBlackLandTime() {
        return kingdomCrossWarClearBlackLandTime;
    }

    @MessageField(name = "kcwcmct")
    public int getKingdomCrossWarMoveCityTimeInt() {
        return (int) (kingdomCrossWarMoveCityTime / Time.Second);
    }

    public long getKingdomCrossWarMoveCityTime() {
        return kingdomCrossWarMoveCityTime;
    }

    @MessageField(name = "kcwcft")
    public int getKingdomCrossWarFightTimeInt() {
        return (int) (kingdomCrossWarFightTime / Time.Second);
    }

    public long getKingdomCrossWarFightTime() {
        return kingdomCrossWarFightTime;
    }

    public long getKingdomCrossWarEndViewTime() {
        return kingdomCrossWarEndViewTime;
    }

    @MessageField(name = "kcwmcl")
    public int getKingdomCrossWarMinCityLevel() {
        return kingdomCrossWarMinCityLevel;
    }

    @MessageField(name = "stubr")
    public int getSoldierToUndeadBaseRate() {
        return soldierToUndeadBaseRate;
    }

    @MessageField(name = "kcwns")
    public int getKingdomCrossWarKingdomNodeScore() {
        return kingdomCrossWarKingdomNodeScore;
    }

    @MessageField(name = "kcwts")
    public int getKingdomCrossWarKingdomTowerScore() {
        return kingdomCrossWarKingdomTowerScore;
    }

    public List<Reward> getKingdomCrossWarAlliWinNotJoinReward() {
        return kingdomCrossWarAlliWinNotJoinReward;
    }

    public List<Reward> getKingdomCrossWarAlliLoseNotJoinReward() {
        return kingdomCrossWarAlliLoseNotJoinReward;
    }

    public int getAlliTaskAlliBuildTime() {
        return alliTaskAlliBuildTime;
    }

//    public int getAlliTaskFlagNum() {
//        return alliTaskFlagNum;
//    }
    
    public int getAlliTaskKillZombieNum() {
        return alliTaskKillZombieNum;
    }

    public List<Reward> getAlliTaskReward1() {
        return alliTaskReward1;
    }

    public List<Reward> getAlliTaskReward2() {
        return alliTaskReward2;
    }

    public List<Reward> getAlliTaskReward3() {
        return alliTaskReward3;
    }

    public int getAlliTaskAlliScore() {
        return alliTaskAlliScore;
    }

    public int getAlliTaskCityNum() {
        return alliTaskCityNum;
    }

    @MessageField(name = "pet_ol")
    public int getPetOpenLevel() {
        return petOpenLevel;
    }

    @MessageField(name = "pet_i_t")
    public int getPetIncubateTime() {
        return petIncubateTime;
    }

    @MessageField(name = "pet_c_m")
    public int getPetChangeMojo() {
        return petChangeMojo;
    }

    @MessageField(name = "pet_cn_m")
    public int getPetChangeNameMojo() {
        return petChangeNameMojo;
    }

    @MessageField(name = "pet_s_m")
    public int getPetStaminaMax() {
        return petStaminaMax;
    }

    @MessageField(name = "pet_xp_r")
    public float getPetXPStaminaRate() {
        return petXPStaminaRate;
    }

    @MessageField(name = "pet_sr_cd")
    public int getPetStaminaRecoverCD() {
        return petStaminaRecoverCD;
    }

    public List<Reward> getKingdomCrossWarAttackBaseReward() {
        return kingdomCrossWarAttackBaseReward;
    }

    public List<Reward> getKingdomCrossWarDefenceBaseReward() {
        return kingdomCrossWarDefenceBaseReward;
    }

    @MessageField(name = "pet_att_c")
    public int getPetAttackStaminaCost() {
        return petAttackStaminaCost;
    }

    @MessageField(name = "pet_att_c_pve")
    public int getPetPveAttackStaminaCost() {
        return petPveAttackStaminaCost;
    }

    @MessageField(name = "pray_d_cd")
    public int getPrayerCardDonateJoinAllianceCD() {
        return prayerCardDonateJoinAllianceCD;
    }

    @MessageField(name = "rkop")
    public int getRemKillOpenLevel() {
        return remKillOpenLevel;
    }

    public int getRemKillTimes() {
        return remKillTimes;
    }

    @MessageField(name = "bcl")
    public int getBadgeCityLevel() {
        return badgeCityLevel;
    }

    @MessageField(name = "mtl")
    public int getMinTowerLevel() {
        return minTowerLevel;
    }

    @MessageField(name = "mtp")
    public int getMaxTowerPower() {
        return maxTowerPower;
    }

    @MessageField(name = "kmrcl")
    public int getKingdomMemberRequestCityLevel() {
        return kingdomMemberRequestCityLevel;
    }

    @MessageField(name = "kmrdl")
    public int getKingdomMemberRequestDailyLimit() {
        return kingdomMemberRequestDailyLimit;
    }

    @MessageField(name = "stcl")
    public int getStWarCityLevel() {
        return stWarCityLevel;
    }

    public int getStWarTopNAlli() {
        return stWarTopNAlli;
    }

    public long getStWarFightTime() {
        return stWarFightTime;
    }

    public int getStWarOpenWeek() {
        return stWarOpenWeek;
    }

    public List<Reward> getStWarWinReward() {
        return stWarWinReward;
    }

    public List<Reward> getStWarLoseReward() {
        return stWarLoseReward;
    }

    public int getStWarMinRewradCityLevelLimit() {
        return stWarMinRewradCityLevelLimit;
    }

    @MessageField(name = "stiw")
    public int getStWarIntervalWeek() {
        return stWarIntervalWeek;
    }

    public int getStWarPrepareStartTime() {
        return stWarPrepareStartTime;
    }

    public int getAlliMissionRandomNum() {
        return alliMissionRandomNum;
    }

    @MessageField(name = "amcd")
    public int getAlliMissionCD() {
        return alliMissionCD;
    }

    @MessageField(name = "amo")
    public int getAlliMissionOpen() {
        return alliMissionOpen;
    }

    @MessageField(name = "rpt")
    public int getRedPackageTime() {
        return redPackageTime;
    }
    
    @MessageField(name = "mspt")
    public int getMarchSpeedPackageTime() {
        return marchSpeedPackageTime;
    }

    @MessageField(name = "rpmc")
    public int getRedPackageMinCount() {
        return redPackageMinCount;
    }

    @MessageField(name = "smcl")
    public int getSummonMonsterCityLevel() {
        return summonMonsterCityLevel;
    }

    @MessageField(name = "smja")
    public int getSummonMonsterJoinAlliTime() {
        return summonMonsterJoinAlliTime;
    }

    @MessageField(name = "smet")
    public int getSummonMonsterExpireTime() {
        return summonMonsterExpireTime;
    }

    public int getSummonMonsterCountLimit() {
        return summonMonsterCountLimit;
    }

    @MessageField(name = "sm_rmc")
    public int getSummonMonsterRallyMemberCount() {
        return summonMonsterRallyMemberCount;
    }

    public List<Reward> getSummonMonsterWeight() {
        return summonMonsterWeight;
    }

    public int getQuestionPoolRate() {
        return questionPoolRate;
    }

    public List<Integer> getTreasureMineNodeRandom() {
        return treasureMineNodeRandom;
    }

    @MessageField(name = "tmja")
    public int getTreasureMineJoinAlliTime() {
        return treasureMineJoinAlliTime;
    }

    @MessageField(name = "tmcl")
    public int getTreasureMineCityLevel() {
        return treasureMineCityLevel;
    }

    @MessageField(name = "tmpd")
    public int getTreasureMineTimesPerDay() {
        return treasureMineTimesPerDay;
    }

    @MessageField(name = "tmet")
    public int getTreasuerMineExpireTime() {
        return treasuerMineExpireTime;
    }

    @MessageField(name = "mcutn")
    public int getMonthCardUserTagNum() {
        return monthCardUserTagNum;
    }

    public int getMonthCardRefreshTime() {
        return monthCardRefreshTime;
    }

    public int getMonthCardShopItems() {
        return monthCardShopItems;
    }

    public int getCommentFrequency() {
        return commentFrequency;
    }

    @MessageField(name = "slt")
    public int getShareLinkTime() {
        return shareLinkTime;
    }

    @MessageField(name = "slr")
    public List<Reward> getShareLinkRewards() {
        return shareLinkRewards;
    }

    public int getChatOnTop() {
        return chatOnTop;
    }
    
    @MessageField(name = "b_b_n_l")
    public int getBuffBuildingsNumberLimit() {
        return buffBuildingsNumberLimit;
    }

    public void setBuffBuildingsNumberLimit(int buffBuildingsNumberLimit) {
        this.buffBuildingsNumberLimit = buffBuildingsNumberLimit;
    }

    @MessageField(name = "vfl")
    public int getVisitFbLevel() {
        return visitFbLevel;
    }

    @MessageField(name = "pol")
    public int getPveOpenLevel() {
        return pveOpenLevel;
    }

    public int getPveCloseTime() {
        return pveCloseTime;
    }

    @MessageField(name = "pvt")
    public int getPveCloseTimeInt() {
        return (int) (pveCloseTime * Time.Day / Time.Second);
    }

    public int getPveChapterNodeExpireTime() {
        return pveChapterNodeExpireTime;
    }

    @MessageField(name = "sol")
    public int getShopinOpenLevel() {
        return shopinOpenLevel;
    }

    @MessageField(name = "sbl")
    public int getShopinBuyLimit() {
        return shopinBuyLimit;
    }

    public int getShopinMojo() {
        return shopinMojo;
    }

    public int getShopinRisingRangeMinMojo() {
        return shopinRisingRangeMinMojo;
    }

    public int getShopinRisingRangeMaxMojo() {
        return shopinRisingRangeMaxMojo;
    }

    public int getShopinRisingRangeMinFree() {
        return shopinRisingRangeMinFree;
    }

    public int getShopinRisingRangeMaxFree() {
        return shopinRisingRangeMaxFree;
    }
    
    public int getShopinRisingHighEnergeOreValue(){
        return shopinRisingHighEnergeOreValue;
    }

    public List<Integer> getShopinCritFree() {
        return shopinCritFree;
    }

    public List<Integer> getShopinCritMojo() {
        return shopinCritMojo;
    }

    public List<Integer> getShopinCritExtra() {
        return shopinCritExtra;
    }

    public List<Integer> getShopinCritExtraReward() {
        return shopinCritExtraReward;
    }

    public List<Integer> getBindIDCardTimeLimit() {
        return bindIDCardTimeLimit;
    }

    @MessageField(name = "idcbl")
    public int getIDCardBindDailyLimit() {
        return IDCardBindDailyLimit;
    }

    public List<Reward> getCrossWarGuaranteeRewards() {
        return crossWarGuaranteeRewards;
    }

    @MessageField(name = "aabmn")
    public int getAtkAlliBuildMinNum() {
        return atkAlliBuildMinNum;
    }

    @MessageField(name = "hero_s_q_item")
    public Map<Integer, Integer> getHeroSuperQualityItem() {
        return heroSuperQualityItem;
    }

    public Integer getHeroSuperQualityItemGid(int heroType) {
        return heroSuperQualityItem.get(heroType);
    }

    @MessageField(name = "hero_s_q_ratio")
    public double getHeroSuperQualityItemRatio() {
        return heroSuperQualityItemRatio;
    }

    public int getHeroSuperQualityItemNum(int piecesCount) {
        return (int) (piecesCount * heroSuperQualityItemRatio);
    }

    @MessageField(name = "hero_s_q_cost")
    public Map<Integer, Integer> getHeroSuperQualityItemCostMap() {
        return heroSuperQualityItemCostMap;
    }

    /**
     * tag:
     * 5:SSS; 4:SS; 3:S
     * @param tag
     * @return
     */
    public Integer getHeroSuperQualityItemCost(int tag) {
        return heroSuperQualityItemCostMap.get(tag);
    }

    @MessageField(name = "h_p_r")
    public float getHeroPieceReturn() {
        return heroPieceReturn;
    }

    @MessageField(name = "h_e_r")
    public float getHeroExpReturn() {
        return heroExpReturn;
    }
    
    @MessageField(name = "h_s_e_r")
    public float getHeroSkillExpReturn() {
        return heroSkillExpReturn;
    }
    
    @MessageField(name = "h_s_d_r")
    public List<Reward> getHeroSkilldestroyReturns(){
        return heroSkilldestroyReturns;
    }

    @MessageField(name = "h_s_lv")
    public List<Integer> getHeroStarNeedLevel() {
        return heroStarNeedLevel;
    }
    
    @MessageField(name = "h_n_lv")
    public List<Integer> getHeroNumNeedLevelForClient(){
        return heroNumNeedLevelForClient;
    }
    
    public Map<Integer, List<Integer>> getHeroNumNeedLevel(){
        return heroNumNeedLevel;
    }
    
    @MessageField(name = "h_skill_star")
    public List<Integer> getHeroSkillNeedStar(){
        return heroSkillNeedStar;
    }
    
//    @MessageField(name = "h_st_l_lv")
//    public List<Integer> getHeroStarLimitLevel(){
//        return heroStarLimitLevel;
//    }
    
    @MessageField(name = "h_m_lv")
    public int getHeroMaxLevel(){
        return heroMaxLevel;
    }
    
    @MessageField(name = "h_st_l_skill_lv")
    public List<Integer> getHeroStarLimitSkillLevel(){
        return heroStarLimitSkillLevel;
    }

    @MessageField(name = "h_e_l_l")
    public int getHeroEquipmentNeedLevel() {
        return com.camelgames.doomsdayserver.gameplay13885.HeroEquipmentService.HERO_EQUIP_NEED_CITY_LEVEL;
    }

    @MessageField(name = "h_e_a")
    public List<Integer> getHeroEquipmentLimitStar() {
        return com.camelgames.doomsdayserver.gameplay13885.HeroEquipmentService.HERO_EQUIP_LIMIT_STAR;
    }

    @MessageField(name = "h_e_re")
    public int getHeroEquipmentResetPercentage() {
        return com.camelgames.doomsdayserver.gameplay13885.HeroEquipmentService.HERO_EQUIP_RESET_PERCENT;
    }

    @MessageField(name = "h_e_a_s")
    public List<Integer> getHeroEquipmentPreShow() {
        return com.camelgames.doomsdayserver.gameplay13885.HeroEquipmentService.HERO_EQUIP_PRE_SHOW;
    }
    
    @MessageField(name="h_super_p")
    public List<Integer> getHeroSuperAttributeNeedPiece() {
        return heroSuperAttributeNeedPiece;
    }
    
    @MessageField(name="h_2_sp")
    public float getHeroExpToSuperAttributeExp() {
        return heroExpToSuperAttributeExp;
    }
    
    @MessageField(name="hs_2_sp")
    public float getHeroSkillExpToSuperAttributeExp() {
        return heroSkillExpToSuperAttributeExp;
    }
    
    @MessageField(name = "c_recruit")
    public int getCommonRecruitCost() {
        return commonRecruitCost;
    }

    @MessageField(name = "s_recruit")
    public int getSeniorRecruitCost() {
        return seniorRecruitCost;
    }

    public int getMultiRecruitCount() {
        return multiRecruitCount;
    }

    public int getHeroHighRecruitC() {
        return heroHighRecruitC;
    }

    public int getHeroHighRecruitD() {
        return heroHighRecruitD;
    }

    public int getHeroHighRecruitE() {
        return heroHighRecruitE;
    }

    public int getFreeCommonRecruitCount() {
        return freeCommonRecruitCount;
    }

    public int getFreeCommonRecruitCD() {
        return freeCommonRecruitCD;
    }

    public float getRefugeeLossRatioA() {
        return refugeeLossRatioA;
    }

    public float getRefugeeLossRatioB() {
        return refugeeLossRatioB;
    }

    public float getRefugeeCoverRatio() {
        return refugeeCoverRatio;
    }

    @MessageField(name = "a_outfire")
    public int getAlliancewallOutfireMojo() {
        return alliancewallOutfireMojo;
    }

    @MessageField(name = "a_recover")
    public float getAlliancewallDamageRecoverMojo() {
        return alliancewallDamageRecoverMojo;
    }
    
    @MessageField(name = "r_o_l")
    public int getRefugeeOpenLevel(){
        return refugeeOpenLevel;
    }

    public int getOreCountToOreCount2Stage() {
        return oreCountToOreCount2Stage;
    }
    
    public List<Integer> getStageTaskCondition() {
        return stageTaskCondition;
    }
    
    public int getAlliShopReplenishmentTime() {
        return alliShopReplenishmentTime;
    }

    public List<Integer> getFirstCommonRecruitGids() {
        return firstCommonRecruitGids;
    }
    
    @MessageField(name = "matp")
    public int getMaxAlliTowerPower() {
        return maxAlliTowerPower;
    }
    
    @MessageField(name = "mwan")
    public int getMaxWearAchieveNum() {
        return maxWearAchieveNum;
    }
    
    public int getRallyRuinsOfflineLimit() {
        return rallyRuinsOfflineLimit;
    }

    @MessageField(name = "wcld")
    public int getWeekCardLeftDay() {
        return weekCardLeftDay;
    }

    @MessageField(name = "wcvms")
    public int getWeekCardVipMonthScore() {
        return weekCardVipMonthScore;
    }

    @MessageField(name = "wcvws")
    public int getWeekCardVipWeekScore() {
        return weekCardVipWeekScore;
    }

    @MessageField(name = "wccd")
    public int getWeekCardCheckDay() {
        return weekCardCheckDay;
    }

    @MessageField(name = "wcds")
    public int getWeekCardDescScore() {
        return weekCardDescScore;
    }

    @MessageField(name = "wcmx")
    public int getWeekCardMaxXp() {
        return weekCardMaxXp;
    }
    
    @MessageField(name = "ptol")
    public int getPhaseTaskOpenlevel() {
        return phaseTaskOpenlevel;
    }
    
    @MessageField(name = "ebqtl")
    public int getExtraBuildQueueTipLevel() {
        return extraBuildQueueTipLevel;
    }

    @MessageField(name = "rk_speed")
    public float getRemKillSpeedRate() {
        return remKillSpeedRate;
    }

    @MessageField(name = "a_f_c")
    public int getAlliFlyCityCenterDistance() {
        return alliFlyCityCenterDistance;
    }

    @MessageField(name = "a_f_o")
    public int getAlliFlyCityOwnerDistance() {
        return alliFlyCityOwnerDistance;
    }

    @MessageField(name = "kpr")
    public List<Float> getKillPointRatio() {
        return killPointRatio;
    }

    @MessageField(name = "admt")
    public int getAssistDefenseMinTroops() {
        return assistDefenseMinTroops;
    }

    @MessageField(name = "h_o_lv")
    public int getHighEnergeOreOpenLevel() {
        return highEnergeOreOpenLevel;
    }

    public int getHighEnergeOreFarmTime() {
        return highEnergeOreFarmTime;
    }
    
    @MessageField(name = "g_r_n")
    public int getGodRewardsNum() {
        return godRewardsNum;
    }
    
    @MessageField(name = "g_r_m")
    public int getGodRewardsMax() {
        return godRewardsMax;
    }
    
    @MessageField(name = "g_r_r")
    public List<Reward> getGodRewards() {
        return godRewards;
    }
    
    @MessageField(name = "d_p_g")
    public List<Integer> getDiligencePackageGifts(){
        return diligencePackageGifts;
    }
    
    
    @MessageField(name = "g_r_r_z")
    public List<Integer> getGodRewardsZcoin() {
        return godRewardsZcoin;
    }

    public int getActivityNpcIndexSize() {
        return activityNpcDays.size() + 1;
    }
    public int getActivityNpcIndex(int openDay) {
        if (activityNpcDays.size() == 0) {
            return 0;
        } else {
            for (int i = 0; i < activityNpcDays.size(); ++i) {
                if (openDay <= activityNpcDays.get(i)) {
                    return i;
                }
            }
            return activityNpcDays.size();
        }
    }
    
    @MessageField(name = "sem")
    public int getShareEquipMojo() {
        return shareEquipMojo;
    }
    
    @MessageField(name = "shm")
    public int getShareHeroMojo() {
        return shareHeroMojo;
    }

    @MessageField(name = "sapm")
    public int getShareAssessedPowerMojo() {
        return shareAssessedPowerMojo;
    }
    
    public int getAcceptHelpCount() {
        return acceptHelpCount;
    }

    @MessageField(name = "wbac")
    public int getWorldBossAttackCount() {
        return worldBossAttackCount;
    }

    @MessageField(name = "wbam")
    public int getWorldBossAttackMarchTime() {
        return worldBossAttackMarchTime;
    }
    
    @MessageField(name = "vnmt")
    public int getVisitNpcMarchTime() {
        return visitNpcMarchTime;
    }

    
    @MessageField(name = "dfmn")
    public int getDrillFieldMaxNum() {
        return drillFieldMaxNum;
    }

    @MessageField(name = "adbc")
    public int getAllianceDailyBossAttackCount() {
        return allianceDailyBossAttackCount;
    }

    public int getMaxAllianceDailyBossDamageRewardCount() {
        return maxAllianceDailyBossDamageRewardCount;
    }

    public int getMaxAllianceDailyBossDamageRandomRewardCount() {
        return maxAllianceDailyBossDamageRandomRewardCount;
    }

    @MessageField(name = "db_ac_l")
    public int getDailyBossAllianceCityLevel() {
        return dailyBossAllianceCityLevel;
    }

    public long getWorldBossPos(int index) {
        int[] p;
        if (index >= 0 && index < worldBossPos.size()) {
            p = worldBossPos.get(index);
        } else {
            p = worldBossPos.get(0);
            LoggerService.debug("error world boss pos! index={}", index);
        }
        return MapNode.toId(p[0], p[1]);
    }

    public int getWorldBossPosNextIndex(int index) {
        int newIndex = index + 1;
        if (newIndex < 0 || newIndex >= worldBossPos.size()) {
            newIndex = 0;
        }
        return newIndex;
    }

    public int getWorldBossDamageReward(long damage) {
        return this.worldBossDamageRewardConf.getReward(damage);
    }

    public int getWorldBossNewDamageReward(long damage) {
        return this.worldBossNewDamageRewardConf.getReward(damage);
    }

    public int getDungeonExplorerZombieMonsterDamageRewardConf(long damage) {
        return this.dungeonExplorerZombieMonsterDamageRewardConf.getReward(damage);
    }

    @MessageField(name = "w_u_lv")
    public int getWarriorUpgradeCityLevel() {
        return warriorUpgradeCityLevel;
    }


    public int getBigIronMineRefRefreshReductionLevel() {
        return bigIronMineRefRefreshReductionLevel;
    }

    public float getWorldBossWoundRate() {
        return worldBossWoundRate;
    }
    public List<Integer> getBigIronMineRefRefreshReductionPeople() {
        return bigIronMineRefRefreshReductionPeople;
    }

    public List<Float> getBigIronMineRefRefreshReductionratio() {
        return bigIronMineRefRefreshReductionratio;
    }

    public int getBigStoneMineRefRefreshReductionLevel() {
        return bigStoneMineRefRefreshReductionLevel;
    }

    public List<Integer> getBigStoneMineRefRefreshReductionPeople() {
        return bigStoneMineRefRefreshReductionPeople;
    }

    public List<Float> getBigStoneMineRefRefreshReductionratio() {
        return bigStoneMineRefRefreshReductionratio;
    }
    
    public int getAlliBattleMatchRankUp() {
        return alliBattleMatchRankUp;
    }
    
    public int getAlliBattleMatchRankDown() {
        return alliBattleMatchRankDown;
    }
    
    @MessageField(name = "abdtl")
    public int getAlliBattleDeclareTimeLimit() {
        return alliBattleDeclareTimeLimit;
    }
    
    public long getAlliBattleLiveDelay() {
        return alliBattleLiveDelay;
    }

    public float getFreeLapaRate() {
        return freeLapaRate;
    }

    @MessageField(name = "abld")
    public int getAlliBattleLiveDelayInt() {
        return (int) (alliBattleLiveDelay / Time.Second);
    }

    public int getAlliBattleMatchFighterN() {
        return alliBattleMatchFighterN;
    }

    public int getAlliBattleMatchFighterM() {
        return alliBattleMatchFighterM;
    }
    
    public float getAlliBattleMatchPowerA() {
        return alliBattleMatchPowerA;
    }

    public float getAlliBattleMatchPowerB() {
        return alliBattleMatchPowerB;
    }
    
    public int getAlliBattleLiveCNCNNum() {
        return alliBattleLiveCNCNNum;
    }

    public int getAlliBattleLiveCNUSNum() {
        return alliBattleLiveCNUSNum;
    }

    public int getAlliBattleLiveUSUSNum() {
        return alliBattleLiveUSUSNum;
    }
    

    public int getFadeCardVipScore() {
        return fadeCardVipScore;
    }

    @MessageField(name = "fcutn")
    public int getFadeCardUserTagNum() {
        return fadeCardUserTagNum;
    }

    @MessageField(name = "fcrfsr")
    public int getFadeCardRedFarmSpeedRate() {
        return fadeCardRedFarmSpeedRate;
    }
    
    @MessageField(name = "racl")
    public int getAlliRaidCityLevel() {
        return alliRaidCityLevel;
    }
    
    @MessageField(name = "mndl")
    public int getMarchesNumberDisplayLimit(){
        return marchesNumberDisplayLimit;
    }
    
    @MessageField(name = "mndl2")
    public int getMarchesNumberDisplayLimit2(){
        return marchesNumberDisplayLimit2;
    }
    
    @MessageField(name = "mndl3")
    public int getMarchesNumberDisplayLimit3(){
        return marchesNumberDisplayLimit3;
    }
    
    @MessageField(name = "roma")
    public List<Integer> getRankingOrderMarchingArms() {
        return rankingOrderMarchingArms;
    }

    public int getGiftPopLevel() {
        return giftPopLevel;
    }

    @MessageField(name = "a_off_m_t")
    public int getAgendaOfflineMsgTime() {
        return agendaOfflineMsgTime;
    }

    @MessageField(name = "a_min_t")
    public int getAgendaMinTime() {
        return agendaMinTime;
    }

    @MessageField(name = "a_t_l")
    public int getAgendaTitleLength() {
        return agendaTitleLength;
    }

    public int getCheckAgendaTitleLength() { //实际服务器校验的日程标题长度，主要是考虑emoji字符
        return agendaTitleLength * 2;
    }

    @MessageField(name = "a_c_l")
    public int getAgendaContentLength() {
        return agendaContentLength;
    }

    public int getCheckAgendaContentLength() {
        return agendaContentLength * 2;
    }

    @MessageField(name = "a_max_n")
    public int getAgendaMaxNum() {
        return agendaMaxNum;
    }
    
    public int getAlliBattleLiveMaxServer() {
        return alliBattleLiveMaxServer;
    }

    public int getAlliBattleBarrageTime() {
        return alliBattleBarrageTime;
    }
    
    public float getCrossChallengerRate() {
        return crossChallengerRate;
    }
    
    public int getAlliBattleLiveNum() {
        return alliBattleLiveNum;
    }
    
    public int getAlliBattleMatchDay() {
        return alliBattleMatchDay;
    }
    
    @MessageField(name = "bct")
    public int getBattleChatTopic() {
        return battleChatTopic;
    }

    @MessageField(name = "bcc")
    public int getBattleChatComment() {
        return battleChatComment;
    }

    @MessageField(name = "bcs")
    public int getBattleChatShare() {
        return battleChatShare;
    }
    
    @MessageField(name = "bcab")
    public int getBattleChatAlliBattle() {
        return battleChatAlliBattle;
    }
    
    public float getAlliBattlePowerLimit() {
        return alliBattlePowerLimit;
    }
    
    public float getAlliBattleCureRateFloat() {
        return ((float) alliBattleCureRate) / ConstantConfig.base_percent_value;
    }
    
    @MessageField(name = "rracl")
    public int getRecruitmentRestrictionAlliCityLevel() {
        return recruitmentRestrictionAlliCityLevel;
    }

    @MessageField(name = "e_max", comments = "游戏服同一邮箱绑定数量限制")
    public int getEmailMaxNum() {
        return emailMaxNum;
    }

    @MessageField(name = "efr")
    public List<Reward> getEmailFirstReward() {
        return emailFirstReward;
    }
    
    public List<Reward> getRankBoardDailyReward() {
        return rankBoardDailyReward;
    }
    
    public int getEmailBindCD() {
        return emailBindCD;
    }

    public int getEmailUpgradeToLvl() {
        return emailUpgradeToLvl;
    }

    public int getEmailGreaterThanLvl() {
        return emailGreaterThanLvl;
    }

    public int getEmailActiveCD() {
        return emailActiveCD;
    }

    public float getSlaughterCarnivalCureTimePercent() {
        return slaughterCarnivalCureTimePercent;
    }

    public float getSlaughterCarnivalDefenceScorePercent() {
        return slaughterCarnivalDefenceScorePercent;
    }

    @MessageField(name = "sc_ctp")
    public int getSlaughterCarnivalCureTime() {
        return slaughterCarnivalCureTime;
    }
    
    @MessageField(name = "p_p_p")
    public List<Integer> getPeripheralPaperToPcoin() {
        return peripheralPaperToPcoin;
    }
    
    public float getAlliBattlePcoinRate() {
        return alliBattlePcoinRate;
    }
    
    public float getAlliBattleMedalRate() {
        return alliBattleMedalRate;
    }
    
    @MessageField(name = "p_o_c_l")
    public int getPeripheralOpenCityLevel() {
        return peripheralOpenCityLevel;
    }

    public long getActivityMonsterRefreshTimeInMills() {
        return activityMonsterRefreshTimeInMills;
    }
    
    public String getPeripheralOpenMailReward() {
        return peripheralOpenMailReward;
    }
    
    public int getAlliBattlePcoinMax() {
        return alliBattlePcoinMax;
    }
    
    public int getAlliBattleMedalMax() {
        return alliBattleMedalMax;
    }

    @MessageField(name = "stdt")
    public int getStRevengeTime() {
        return stRevengeTime;
    }

    @MessageField(name = "td_o_l")
    public List<Integer> getTdOpenLevelInfo() {
        return tdOpenLevelInfo;
    }
    @MessageField(name = "td_o_l_b")
    public List<Integer> getTdOpenLevelInfoNew() {
        return tdOpenLevelInfoB;
    }
    public int getEndlessRefreshCostBase() {
        return endlessRefreshCostBase;
    }

    public int getEndlessRefreshCostAdd() {
        return endlessRefreshCostAdd;
    }

    public int getEndlessCoinThreshold() {
        return endlessCoinThreshold;
    }

    public float[] getEndlessCoinFun1() {
        return endlessCoinFun1;
    }

    public float[] getEndlessCoinFun2() {
        return endlessCoinFun2;
    }

    public int getEndlessBattleTime() {
        return endlessBattleTime;
    }

    public float getEndlessAutoRate() {
        return endlessAutoRate;
    }

    public int getServerBindPhoneLimit() {
        return serverBindPhoneLimit;
    }

    public int getCombineRealmBuildFlagLimitTime() {
        return combineRealmBuildFlagLimitTime;
    }

    public int getCombineRealmBuildFlagCDTime() {
        return combineRealmBuildFlagCDTime;
    }
    
    public Map<Integer, Integer> getComebackPushTimeMap() {
		return comebackPushTimeMap;
	}
    
    public Map<Integer, Integer> getComebackRewardPushTimeMap() {
        return comebackRewardPushTimeMap;
    }

    public List<Integer> getAttackAllianceBuildingSoldierPowerList() {
        return attackAllianceBuildingSoldierPowerList;
    }

    public List<Integer> getAttackAllianceBuildingCityLevel(){
        return attackAllianceBuildingCityLevels;
    }

    @MessageField(name = "abjm")
    public int getAllianceBossJumpMinWave() {
        return allianceBossJumpMinWave;
    }

    @MessageField(name = "zp_hguv")
    public int getZombiePetHealthGoldUpvalue() {
        return zombiePetHealthGoldUpvalue;
    }
    
    @MessageField(name = "zp_h_f_upv")
    public int getZombiePetHealthFreeUpvalue() {
        return zombiePetHealthFreeUpvalue;
    }

    @MessageField(name = "zp_int_f_upv")
    public int getZombiePetIntimacyFreeUpvalue() {
        return zombiePetIntimacyFreeUpvalue;
    }

    @MessageField(name = "zph_ft")
    public int getZombiePetHealthFreeTimes() {
        return zombiePetHealthFreeTimes;
    }

    @MessageField(name = "zpg_fcd")
    public int getZombiePetHealthFreeCd() {
        return zombiePetHealthFreeCd;
    }
    
    @MessageField(name = "inti_free_cd")
    public int getIntimacyFreeCd(){
        return intimacyFreeCd;
    }

    @MessageField(name = "zph_gt")
    public int getZombiePetHealthGoldTimes() {
        return zombiePetHealthGoldTimes;
    }

    @MessageField(name = "zph_gcost")
    public List<Integer> getZombiePetHealthGoldCost() {
        return zombiePetHealthGoldCost;
    }
    
    @MessageField(name = "zp_s_r2")
    public List<Integer> getZombiePetSearchRewards2() {
        return zombiePetSearchRewards2;
    }
    
    @MessageField(name = "zp_s_r3")
    public List<Integer> getZombiePetSearchRewards3() {
        return zombiePetSearchRewards3;
    }
    
    @MessageField(name = "zp_s_r4")
    public List<Integer> getZombiePetSearchRewards4() {
        return zombiePetSearchRewards4;
    }

    @MessageField(name = "zph_ift")
    public int getZombiePetIntimacyFreeTimes() {
        return zombiePetIntimacyFreeTimes;
    }
    
    @MessageField(name = "zp_sol")
    public int getZombiePetSearchOpenLevel(){
        return zombiePetSearchOpenLevel;
    }
    
    @MessageField(name = "i_n_h_lv")
    public int getIntimacyNeedHealthLv(){
        return intimacyNeedHealthLv;
    }
    
    @MessageField(name = "z_hos_n_hlv")
    public int getZombieHospitalNeedHealthLv(){
        return zombieHospitalNeedHealthLv;
    }
    
    @MessageField(name = "z_cam_n_hlv")
    public int getZombieCampNeedHealthLv(){
        return zombieCampNeedHealthLv;
    }
    
    @MessageField(name = "zp_srt")
    public int getZombiePetSearchRefreshTime() {
        return zombiePetSearchRefreshTime;
    }
    
    @MessageField(name = "zps_rft")
    public int getZombiePetSearchRefreshFreeTimes() {
        return zombiePetSearchRefreshFreeTimes;
    }
    
    @MessageField(name = "zps_rgt")
    public int getZombiePetSearchRefreshGoldTimes() {
        return zombiePetSearchRefreshGoldTimes;
    }
    
    @MessageField(name = "in_re_f_s")
    public int getInitRecoverFluidSpeed(){
        return initRecoverFluidSpeed;
    }
    
    @MessageField(name = "z_h_f_m")
    public int getZombieHospitalFluidMax(){
        return zombieHospitalFluidMax;
    }

    @MessageField(name = "g_t_f_n")
    public int getGoldToFluidN(){
        return goldToFluidN;
    }

    @MessageField(name = "zp_srgc")
    public List<Integer> getZombiePetSearchRefreshGoldCost() {
        return zombiePetSearchRefreshGoldCost;
    }
    
    @MessageField(name = "zp_sit")
    public int getZombiePetSearchInitTimes() {
        return zombiePetSearchInitTimes;
    }
    
    @MessageField(name = "Bi_te_re_c")
    public int getBioTechnologyResetCost() {
        return bioTechnologyResetCost;
    }
    
    @MessageField(name = "zp_hfcd_c")
    public int getZombiePetHealFreecdCount() {
        return zombiePetHealFreecdCount;
    }
    
    @MessageField(name = "to_fe")
    public int getTouchFeeling(){
    	return touchFeeling;
    }
    
    
    @MessageField(name = "z_p_h_t_f")
    public int getZombiePetHealthToFluidN(){
    	return zombiePetHealthToFluidN;
    }
    
    @MessageField(name = "inti_exp")
    public int getIntimacyExp(){
    	return intimacyExp;
    }
    
    @MessageField(name = "date_times")
    public int getDateTimes(){
    	return dateTimes;
    }
    
    @MessageField(name = "date_exp")
    public int getDateEXP(){
    	return dateEXP;
    }
    
    public List<Integer> getZombiePetIntimacyCd(){
    	return zombiePetIntimacyCd;
    }

    @MessageField(name = "zombie_p2_lv")
    public int getZombiePet2OpenLevel() {
        return zombiePet2OpenLevel;
    }

    @MessageField(name = "zombie_p_s_d")
    public int getZombiePetSoundDownload() {
    	return zombiePetSoundDownload;
    }

    public int getAlliRecomFilterCreateTime() {
        return alliRecomFilterCreateTime;
    }

    public long getAlliRecomFilterStartTime() {
        return alliRecomFilterStartTime;
    }

    public int getAlliRecomFilterExistingMemberNum() {
        return alliRecomFilterExistingMemberNum;
    }

    public int getAlliRecomFilterPlayerDailytaskScore() {
        return alliRecomFilterPlayerDailytaskScore;
    }

    public int getAlliRecomFilterMemberNum() {
        return alliRecomFilterMemberNum;
    }

    public int getAlliRecomFilterPlayerLoginTime() {
        return alliRecomFilterPlayerLoginTime;
    }

    public int getAlliRecomFilterPlayerCityLevel() {
        return alliRecomFilterPlayerCityLevel;
    }

    public int getAlliRecomFilterPlayerInviteNum() {
        return alliRecomFilterPlayerInviteNum;
    }

    public int getAlliRecomFilterIntervalTime() {
        return alliRecomFilterIntervalTime;
    }

    public int getAllianceRecomFilterRatio1() {
        return allianceRecomFilterRatio1;
    }

    public int getAllianceRecomFilterRatio2() {
        return allianceRecomFilterRatio2;
    }

    public Map<Integer, Integer> getInCityWarTimeMap() {
        return inCityWarTimeMap;
    }

    public Map<Integer, Integer> getEndlessEshopResetPrice() {
        return endlessEshopResetPrice;
    }

    @MessageField(name = "e_e_shop_p")
    public String getEndlessEshopResetPriceStr() {
        return endlessEshopResetPriceStr;
    }
    
    public RangeMap<Integer, Integer> getWorldChatCityLevelMap() {
        return worldChatCityLevelMap;
    }

    public RangeMap<Integer, Integer> getMailChatCityLevelMap() {
        return mailChatCityLevelMap;
    }
    
    @MessageField(name = "city_war_o_l")
    public int getInCityWarOpenLevel() {
        return inCityWarOpenLevel;
    }

    @MessageField(name = "city_war_s_l")
    public int getInCityWarShowLevel() {
        return inCityWarShowLevel;
    }

    @MessageField(name = "city_war_s_g")
    public int getInCityWarShareGold() {
        return inCityWarShareGold;
    }

    @MessageField(name = "city_war_m_s")
    public int getInCityWarMinScore() {
        return inCityWarMinScore;
    }

    @MessageField(name = "city_war_a_b_c")
    public Integer getInCityWarActivityBuyCost() {
        return inCityWarActivityBuyCost;
    }

    public int getInCityWarActivityFreeCount() {
        return inCityWarActivityFreeCount;
    }

    public float[] getInCityWarActivityRefundParams() {
        return inCityWarActivityRefundParams;
    }

    public long getAntiBotCaptchaCountDown() {
        return antiBotCaptchaCountDown;
    }

    public long getAntiBotCaptchaRefreshCD() {
        return antiBotCaptchaRefreshCD;
    }

    public int getMaxAntiBotCaptchaDayCount() {
        return maxAntiBotCaptchaDayCount;
    }

    public int getAntiBotAttackAllianceNodeCount() {
        return antiBotAttackAllianceNodeCount;
    }

    public int getAntiBotMinLoginCountDownInSeconds() {
        return 60;
    }

    public int getInCityWarABTestOpenLevel(long userId) {
        return userId % 2 == 0 ? inCityWarABTestOpenLevel : inCityWarOpenLevel;
    }

    public int getInCityWarABTestShareLevel() {
        return inCityWarABTestShareLevel;
    }

    public int getAllianceRecomFilterRepeatRecommend() {
        return allianceRecomFilterRepeatRecommend;
    }

    public int getInvitationlimit() {
        return invitationlimit;
    }
    
    @MessageField(name = "b_s_n_in_s_l")
    public Map<Integer, Integer> getBioSoldierNeedIntimacySumLvMap() {
        return bioSoldierNeedIntimacySumLvMap;
    }

    public List<Reward> getEndlessInitItem() {
        return endlessInitItem;
    }

    public List<Reward> getPresidentPackageItem() {
        return presidentPackageItem;
    }

    @MessageField(name = "p_p_sv_t")
    public int getPresidentPackageSurvivalTime() {
        return presidentPackageSurvivalTime;
    }
    
    @MessageField(name = "lwcl")
    public List<Integer> getLegendWarCityLevel() {
        return legendWarCityLevel;
    }

    @MessageField(name = "lwft")
    public int getLegendWarFightTime() {
        return legendWarFightTime;
    }

    @MessageField(name = "lwwt")
    public int getLegendWarWaitTime() {
        return legendWarWaitTime;
    }

    @MessageField(name = "lwts")
    public int getLegendWarTowerScore() {
        return legendWarTowerScore;
    }

    public int getLegendWarInitTaskNum() {
        return legendWarInitTaskNum;
    }

    @MessageField(name = "lwtpt")
    public int getLegendWarTowerProtectTime() {
        return legendWarTowerProtectTime;
    }

    @MessageField(name = "lwis")
    public int getLegendWarCityProtectTime() {
        return legendWarCityProtectTime;
    }

    public float getLegendWarWinRatio() {
        return legendWarWinRatio;
    }

    public float getLegendWarLoseRatio() {
        return legendWarLoseRatio;
    }

    public int getLegendWarTicker() {
        return legendWarTicker;
    }
    
    public int getLegendWarRefreshNodeTime() {
        return legendWarRefreshNodeTime;
    }
    
    public int getLegendWarBurnHp() {
        return legendWarBurnHp;
    }
    
    
    public List<Float> getLegendKillPointAtkRatio() {
        return legendKillPointAtkRatio;
    }

    public List<Float> getLegendKillPointDefRatio() {
        return legendKillPointDefRatio;
    }

    @MessageField(name = "psr1")
    public float getPveSpeedRate1() {
        return pveSpeedRate1;
    }
    
    @MessageField(name = "ewft")
    public int getExpeditionWarFightTime() {
        return expeditionWarFightTime;
    }

    @MessageField(name = "ewwt")
    public int getExpeditionWarWaitTime() {
        return expeditionWarWaitTime;
    }

    public int getExpeditionWarMatchTime() {
        return expeditionWarMatchTime;
    }

    public int getExpeditionWarBurnHp() {
        return expeditionWarBurnHp;
    }

    @MessageField(name = "ewcl")
    public List<Integer> getExpeditionWarCityLevel() {
        return expeditionWarCityLevel;
    }

    @MessageField(name = "ewbpt")
    public int getExpeditionWarBaseProtectTime() {
        return expeditionWarBaseProtectTime;
    }

    @MessageField(name = "ewtpt")
    public int getExpeditionWarTowerProtectTime() {
        return expeditionWarTowerProtectTime;
    }

    public int getExpeditionWarBetTime() {
        return expeditionWarBetTime;
    }

    @MessageField(name = "ewbm")
    public List<Integer> getExpeditionWarBetMojos() {
        return expeditionWarBetMojos;
    }

    public double getExpeditionWarBetRatio1() {
        return expeditionWarBetRatio1;
    }

    public double getExpeditionWarBetRatio2() {
        return expeditionWarBetRatio2;
    }

    public double getExpeditionWarBetRatio3() {
        return expeditionWarBetRatio3;
    }

    public int getExpeditionWarMaxPpl() {
        return expeditionWarMaxPpl;
    }

    @MessageField(name = "ewsc")
    public List<Integer> getExpeditionWarScoreConfs() {
        return expeditionWarScoreConfs;
    }

    public void setExpeditionWarScoreConfs(List<Integer> expeditionWarScoreConfs) {
        this.expeditionWarScoreConfs = expeditionWarScoreConfs;
    }

    @MessageField(name = "ewbsr")
    public float getExpeditionWarBlacklandSpeedRate() {
        return expeditionWarBlacklandSpeedRate;
    }

    @MessageField(name = "ewksr1")
    public int getExpeditionWarKillScoreRatio1() {
        return expeditionWarKillScoreRatio1;
    }

    @MessageField(name = "ewksr2")
    public int getExpeditionWarKillScoreRatio2() {
        return expeditionWarKillScoreRatio2;
    }

    public int getExpeditionWarCityProtectTime() {
        return expeditionWarCityProtectTime;
    }
    
    @MessageField(name = "e_p_r_t")
    public int getExpeditionWarPointRefreshTime() {
        return expeditionWarPointRefreshTime;
    }

    @MessageField(name = "ewbl")
    public int getExpeditionWarBetLevel() {
        return expeditionWarBetLevel;
    }
    
    public List<Float> getExpeditionKillPointAtkRatio() {
        return expeditionKillPointAtkRatio;
    }

    public List<Float> getExpeditionKillPointDefRatio() {
        return expeditionKillPointDefRatio;
    }

    

    @MessageField(name = "cm_b_c")
    public List<Integer> getCrossMineBuyCosts() {
        return CrossMineGlobalConf.instance.getBuyCosts();
    }

    @MessageField(name = "cm_ratio")
    public float getCrossMineSnatchRatio() {
        return CrossMineGlobalConf.instance.getSnatchRatio();
    }

    public int getFireworkLimit() {
        return fireworkLimit;
    }

    public int computeNoviceBPNotifyTaskCount(int currentCount) {
        int notifyCount = -1;
        for (int c : this.noviceBPNotifyTaskCounts) {
            if (currentCount >= c) {
                notifyCount = c;
            } else {
                break;
            }
        }
        return notifyCount;
    }

    public int getAutoPveMaxSearchCount() {
        return autoPveMaxSearchCount;
    }

    public Map<Integer, List<Integer>> getAutoPveParamMap() {
        return autoPveParamMap;
    }

    @MessageField(name = "a_pve_t_l")
    public List<Integer> getAutoPveTimeLimit() {
        return new ArrayList<>(autoPveParamMap.keySet());
    }

    public boolean needHarassWarning(String channel) {
        return Time.nowLong() < ActivityConfManager.instance.getServerLoopOpenTime() * Time.Second + this.harassTimeInMillSecond
                && this.harassChannels.contains(channel);
    }

    public int getDungeonLostRate() {
        return dungeonLostRate;
    }

    public int getDungeonWoundRate() {
        return dungeonWoundRate;
    }

    public int getDungeonCureGold() {
        return dungeonCureGold;
    }

    public int getDungeonCureTimesLimit() {
        return dungeonCureTimesLimit;
    }

    public int getDungeonFightBossTimesLimit() {
        return dungeonFightBossTimesLimit;
    }

    @MessageField(name = "d_z_r")
    public int getDungeonZombiesRate() {
        return dungeonZombiesRate;
    }


    @MessageField(name = "m_c_b_cv_n")
    public int getMonthCardBannerCityLvMin() {
        return monthCardBannerCityLvMin;
    }

    @MessageField(name = "m_c_b_cv_x")
    public int getMonthCardBannerCityLvMax() {
        return monthCardBannerCityLvMax;
    }

    @MessageField(name="i_r_m", comments = "重置城内站强化等级的黄金数")
    public int getIncityWarResetEnhanceLevelCostMojo(){
        return incityWarResetEnhanceLevelCostMojo;
    }

    @MessageField(name="m_c_b_re_n")
    public List<Integer> getMonthCardBannerNeedResourcesNum(){
        return monthCardBannerNeedResourcesNum;
    }

    @MessageField(name = "umomclm")
    public int getUseMojoOutfireMainCityLevelMin() {
        return useMojoOutfireMainCityLevelMin;
    }

    @MessageField(name = "umojadm")
    public int getUseMojoOutfireJoinAllianceDaysMin() {
        return useMojoOutfireJoinAllianceDaysMin;
    }

    public int getVnUPayExcahangeRate() {
        return vnUPayExcahangeRate;
    }

    public int getDungeonCanClearOutBaseValue() {
        return dungeonCanClearOutBaseValue;
    }

    public int getDungeonClearCost() {
        return dungeonClearCost;
    }

    public int getDungeonCureRate() {
        return dungeonCureRate;
    }

    public List<Double> getDungeonDamageRatios() {
        return dungeonDamageRatios;
    }

    public List<Integer> getDungeonFreshCostList(RefreshBuffType type) {
        return dungeonFreshCosts.get(type.id());
    }

    @MessageField(name = "dn_p_r_max")
    public List<Integer> getPartRateMax() {
        return partRateMax;
    }

    public int getPartBuffRateMax(int buffId) {
        return getPartBuffRateMaxMap().getOrDefault(buffId, 0);
    }

    public Map<Integer, Integer> getPartBuffRateMaxMap() {
        return GameUtility.convertIntListToMap(this.partRateMax);
    }

    public long getTakeAllianceValidTimeDuration() {
        return takeAllianceValidTimeDuration;
    }

    public long getTakeAllianceOutOfDateDuration() {
        return takeAllianceOutOfDateDuration;
    }

    @MessageField(name = "aime")
    public int getAllianceInviteMailExpireCD() {
        return allianceInviteMailExpireCD;
    }

    @MessageField(name = "all_b_d_t")
    public int getAllianceBattleDeleteTime() {
        return 90;
    }

    @MessageField(name = "ti_c_n_m")
    public int getTitanChangeNameMojo() {
		return titanChangeNameMojo;
	}

    @MessageField(name = "t_s_m")
	public int getTitanStaminaMax() {
		return titanStaminaMax;
	}

    @MessageField(name = "t_m_n")
	public List<Integer> getTitanMarchingNum() {
		return titanMarchingNum;
	}

    @MessageField(name = "t_s_r_cd")
	public int getTitanStaminaRecoverCD() {
		return titanStaminaRecoverCD;
	}

    @MessageField(name = "t_m_s_m")
	public int getTitanMarchingStaminaMin() {
		return titanMarchingStaminaMin;
	}
    
    @MessageField(name = "t_s_c")
    public List<Integer> getTitanStaminaCost() {
		return titanStaminaCost;
	}

    @MessageField(name = "t_s_b_c")
	public int getTitanStaminaBuyCount() {
		return titanStaminaBuyCount;
	}
    
    @MessageField(name = "ti_s_re")
    public float getTitanSkillReturn() {
    	return titanSkillReturn;
    }
    
    @MessageField(name = "t_open", comments = "泰坦开启的顺序")
   	public List<Integer> getTitanOpen() {
   		return titanOpen;
   	}
    
    @MessageField(name = "t_open_cost", comments = "引导里面泰坦激活倒计时的消耗")
    public List<Reward> getTitanOpenCost() {
        return titanOpenCost;
    }

    @MessageField(name = "t_sta_r")
    public int getTitanStaminaRatio() {
		return titanStaminaRatio;
	}
    
    @MessageField(name = "ti_b_l")
    public List<Integer> getTitanBattleLimit() {
		return titanBattleLimit;
	}

    @MessageField(name = "ti_d_s_l")
    public int getTitanDefendSoldierLimit() {
        return titanDefendSoldierLimit;
    }
    
    public String getDateMaxRewards() {
    	return dateMaxRewards;
    }

    public int getPvpDamageRate() {
        return pvpDamageRate;
    }

    public double getTitanPve1() {
        return titanPve1;
    }

    public double getTitanPve2() {
        return titanPve2;
    }

    public int getFirstSuperCycleWeek() {
        return firstSuperCycleWeek;
    }

    public List<Reward> getStWarFreeTicket() {
        return stWarFreeTicket;
    }

    public List<Reward> getSuperCarnivalWarFreeTicket() {
        return superCarnivalWarFreeTicket;
    }

    public long getSuperCarnivalIndependentBaseWeek() {
        return superCarnivalIndependentBaseWeek;
    }

    public List<Float> getKillPointIpRatio() {
        return killPointIpRatio;
    }

    public List<Float> getKillPointDeviceIdRatio() {
        return killPointDeviceIdRatio;
    }

    @MessageField(name = "scwcl")
    public int getSuperCarnivalWarCityLevel() {
        return superCarnivalWarCityLevel;
    }

    public double getAttackRangeRate() {
        return attackRangeRate;
    }

    @MessageField(name = "z_g_r", comments = "丧尸基因优化宣传奖励数据列表")
    public List<Reward> getZombieGeneReward() {
        return zombieGeneReward;
    }

    @MessageField(name = "z_s_c", comments = "生化丧尸属性调整，等级,旧血，增值，旧攻，增值\n")
    public List<Integer> getZombieSoldierChange() {
        return zombieSoldierChange;
    }
    
    @MessageField(name = "t_t")
    public int getTutorialTimes() {
        return tutorialTimes;
    }

    @MessageField(name = "ed_s_l")
    public int getEquipDetailShareLevel() {
        return equipDetailShareLevel;
    }
    
    @MessageField(name = "ed_s_r")
    public int getEquipDetailShareRank() {
        return equipDetailShareRank;
    }
    
    @MessageField(name = "mm_g_l")
    public int getMiniMapGuideLevel() {
        return miniMapGuideLevel;
    }
    
    public int getAllianceActiveDays() {
        return allianceActiveDays;
    }
    
    public int getAllianceActiveMembers() {
        return allianceActiveMembers;
    }
    
    @MessageField(name = "um_cl")
    public int getUraniumMonsterCityLevel() {
		return uraniumMonsterCityLevel;
	}
    
    public long getUraniumMonsterPos(int index) {
        int[] p;
        if (index >= 0 && index < uraniumMonsterPos.size()) {
            p = uraniumMonsterPos.get(index);
        } else {
            p = uraniumMonsterPos.get(0);
            LoggerService.debug("error UraniumMonster pos! index={}", index);
        }
        return MapNode.toId(p[0], p[1]);
    }

    @MessageField(name = "u_m_c")
    public Reward getUraniumMonsterCost() {
        return uraniumMonsterCost;
    }

    @MessageField(name = "u_m_mt")
    public int getUraniumMonsterMoveTime() {
        return uraniumMonsterMoveTime;
    }

    @MessageField(name = "d_i_e_m_r")
    public int getDungeonItemExchangeMaterialsRate() {
        return dungeonItemExchangeMaterialsRate;
    }

    public int getNewguideRecruit() {
        return newguideRecruit;
    }

    @MessageField(name = "a_m_t")
    public int getArmamentMonthTimes() {
		return armamentMonthTimes;
	}
    public int getInitialPic() {
        return initialPic;
    }
    
    @MessageField(name = "ewmrs")
    public long getExpeditionWarMaxRealmScore() {
        return expeditionWarMaxRealmScore;
    }

    @MessageField(name = "micd")
    public int getMassInviteCd() {
        return massInviteCd;
    }

    @MessageField(name = "uc_pro")
    public int getUraniumMineCardProtect() {
        return uraniumMineCardProtect;
    }
    
    @MessageField(name = "u_pro")
    public int getUraniumMineProtectTime() {
        return uraniumMineProtectTime;
    }

    @MessageField(name = "uc_sm")
    public int getUraniumMineCardSaveMax() {
        return uraniumMineCardSaveMax;
    }

    @MessageField(name = "uc_s_lv")
    public int getUraniumMineCardShowlv() {
        return uraniumMineCardShowlv;
    }
    
    public List<Integer> getGvgShopResetPrice() {
        return gvgShopResetPrice;
    }
    
    public Map<Integer, Integer> getTitanBattleReduceMap() {
		return titanBattleReduceMap;
	}
    
    @MessageField(name = "gvg_spy_s")
    public int getGvgSpyScore() {
		return gvgSpyScore;
	}

    @MessageField(name = "gvg_a_def")
    public int getGvgAutoDefense() {
		return gvgAutoDefense;
	}
    
    @MessageField(name = "gvg_rank_ho")
    public int getGvgRankHonour() {
		return gvgRankHonour;
	}

    @MessageField(name = "n_gvg_rank_ho")
    public int getNewGvgRankHonour() {
        return newGvgRankHonour;
    }
    
    public int getNewgvgReviseNumber() {
		return newgvgReviseNumber;
	}

	public int getNewgvgReviseLimit() {
		return newgvgReviseLimit;
	}
	
	public int getGvgReviseNumber() {
		return gvgReviseNumber;
	}

	public int getGvgReviseLimit() {
		return gvgReviseLimit;
	}
    
    public String getAbtestClientVersion() {
        return abtestClientVersion;
    }

    @MessageField(name = "ali_b_h_r")
    public String getAllianceBuildingHonourRank() {
        return allianceBuildingHonourRank;
    }

    @MessageField(name = "d_m_width")
    public int getDecorateMapWidth() {
        return decorateMapWidth;
    }

    @MessageField(name = "d_m_height")
    public int getDecorateMapHeight() {
        return decorateMapHeight;
    }

    public Map<Integer, Integer> getDecorateInitItems() {
        return decorateInitItems;
    }

    public Map<Integer, List<Integer>> getDecorateInitBuildings() {
        return decorateInitBuildings;
    }

    @MessageField(name = "d_ulck_lv")
    public int getDecorateUnlockLv() {
        return decorateUnlockLv;
    }
    
    @MessageField(name = "d_spd")
    public float getDecorateSpeed() {
        return decorateSpeed;
    }
    
    @MessageField(name = "d_m_spd")
    public float getDecorateMoveSpeed() {
        return decorateMoveSpeed;
    }
    
    @MessageField(name = "d_dec")
    public float getDecorateDeceleration() {
        return decorateDeceleration;
    }

    @MessageField(name = "m_c_l_c_s_a_g", comments = "可以分配联盟资源的玩家最低主城等级")
    public float getMinCityLevelCanShareAllianceGift() {
        return minCityLevelCanShareAllianceGift;
    }
    
    @MessageField(name = "m_f_f",comments = "收藏邮件最大数量")
    public int getMailFavoriteFull() {
		return mailFavoriteFull;
	}

    @MessageField(name = "tk_gvg_i_c")
    public int getTKGVGInspireCount() {
        return tkGVGInspireCount;
    }

    @MessageField(name = "tk_gvg_s_r")
    public int getTKGVGSpyScoreRate() {
        return tkGVGSpyScoreRate;
    }

    @MessageField(name = "tk_gvg_ad_l")
    public int getTkGVGAreaDefneceLimit() {
        return tkGVGAreaDefneceLimit;
    }

    @MessageField(name = "tk_ann_param1")
    public int getNewGVGAnnounceParam1() {
        return newGVGAnnounceParam1;
    }

    public int getNewGVGAnnounceParam2() {
        return newGVGAnnounceParam2;
    }

    public int getTkLuckDiceRefreshCount() {
		return tkLuckDiceRefreshCount;
	}

    @MessageField(name = "tk_user_odl",comments = "每人每次战斗最多开启10次幸运骰子")
	public int getTkUserOpenDiceLimit() {
		return tkUserOpenDiceLimit;
	}

    public int getDestroyIosTimeDay15() {
        return destroyIosTimeDay15;
    }

    @MessageField(name = "h_sq_tid")
    public List<Integer> getHeroSuperQualityTipId() {
        return heroSuperQualityTipId;
    }

    @MessageField(name = "cn_grr_l")
    public int getCnGlobalRankRewardNeedLevel() {
        return cnGlobalRankRewardNeedLevel;
    }

    @MessageField(name = "st_h_d")
    public int getSpaceWarHospitalDuration() {
        return spaceWarHospitalDuration;
    }
    @MessageField(name = "st_h_c")
    public int getSpaceWarHospitalCapacity() {
        return spaceWarHospitalCapacity;
    }
    @MessageField(name = "st_h_rt")
    public double getSpaceWarHospitalRate() {
        return spaceWarHospitalRate;
    }
    @MessageField(name = "st_h_r")
    public List<Reward> getSpaceWarHospitalReward() {
        return spaceWarHospitalReward;
    }
    @MessageField(name = "st_h_cst")
    public List<Integer> getSpaceWarHospitalCost() {
        return spaceWarHospitalCost;
    }
    @MessageField(name = "a_a_r")
    public float getAttackAmountRate() {
		return attackAmountRate;
	}
    @MessageField(name = "f_o_lv")
    public List<Integer> getFighterOpenLevel() {
        return fighterOpenLevel;
    }
    @MessageField(name = "f_r")
    public List<Reward> getFighterRewards() {
        return fighterRewards;
    }
    @MessageField(name = "f_d_s_l")
    public int getFighterDefendSoldierLimit() {
        return fighterDefendSoldierLimit;
    }

    @MessageField(name = "n_a_p")
    public int getNoticeAttackerPower() {
        return noticeAttackerPower;
    }
    @MessageField(name = "f_r_cd")
    public int getFighterResetCD() {
        return fighterResetCD;
    }
    @MessageField(name = "f_r_ra")
    public float getFighterResetRate() {
        return fighterResetRate;
    }

    @MessageField(name = "f_cn_m")
    public int getFighterChangeNameMojo() {
        return fighterChangeNameMojo;
    }

    @MessageField(name = "f_b_l")
    public int getFighterBattleLimit() {
        return fighterBattleLimit;
    }

    public Map<Integer, Integer> getFighterBattleReduceMap() {
        return fighterBattleReduceMap;
    }

    public double getFighterPve1() {
        return fighterPve1;
    }

    public double getFighterPve2() {
        return fighterPve2;
    }

    public int getKeRankNumber() {
    	return keRankNumber;
    }

    @MessageField(name = "alli_popu_cd")
    public int getAlliPopularityCd() {
        return alliPopularityCd;
    }

    @MessageField(name = "army_l")
    public int getArmyLimit() {
        return armyLimit;
    }

    public int getTrailMapCount() {
        return trailMapCount;
    }

    public int getMinTrustDeviceXp() {
        return minTrustDeviceXp;
    }
    
    @MessageField(name = "ke_day_rank")
    public int getKedayRank() {
		return kedayRank;
	}
    @MessageField(name = "ke_day_max_p")
	public Map<Integer, Integer> getKeDayMaxPointMap() {
		return keDayMaxPointMap;
	}

    @MessageField(name = "ke_day_bt")
	public int getKeDayBattleTime() {
		return keDayBattleTime;
	}

    @MessageField(name = "ke_d_p_r")
    public float getKeDayPointReduction() {
    	return keDayPointReduction;
    }

    @MessageField(name = "t_score")
    public List<Integer> getTopicScore() {
        return topicScore;
    }

    // 赞得n0分
    public Integer getCommentLikeScore() {
        return getTopicScore().get(0);
    }

    // 参与玩家评论得n1分
    public Integer getCommentUserScore() {
        return getTopicScore().get(1);
    }

    // 帖子下的每一条评论得n2分
    public Integer getCommentNumScore() {
        return getTopicScore().get(2);
    }

    /**
     * n3个字符得n4分
     * @param commentCharLen 评论的字符数量
     */
    public Integer getCommentCharScore(Integer commentCharLen) {
        return commentCharLen / getTopicScore().get(3) * getTopicScore().get(4);
    }

    @MessageField(name = "h_t_num")
    public int getHotTopicNum() {
        return hotTopicNum;
    }

    @MessageField(name = "s_f_b_l")
    public int getSendflowerBanLevel() {
        return sendflowerBanLevel;
    }

    public List<Integer> getTitanPopReduce() {
        return titanPopReduce;
    }

    @MessageField(name = "r_p_cl")
    public int getResProtectCityLv() {
        return resProtectCityLv;
    }

    @MessageField(name = "m_d_c_m")
    public int getMowDayCutinMaxPerf() {
        return mowDayCutinMaxPerf;
    }

    public List<Integer> getMapMaincityView() {
        return mapMaincityView;
    }

    @MessageField(name = "wc_f_r")
    public List<Reward> getWeekCardFreeRewards() {
        return com.camelgames.doomsdayserver.gameplay13885.Phase2SocialAndCityService.instance.getDefaultWeekCardFreeRewards();
    }

    // AOZ 1.3.885 Phase 5: TLOZ / TLOUS combat formula parameters (configs/globalconfig.txt)
    @MessageField(name = "t_t_s1")
    public List<Integer> getTlozTitanSkill1Param() {
        return com.camelgames.doomsdayserver.gameplay13885.Phase5MinigameService.instance.getDefaultTlozTitanSkill1Param();
    }

    @MessageField(name = "t_h_a")
    public List<Float> getTlozHeroAttackPurple() {
        return com.camelgames.doomsdayserver.gameplay13885.Phase5MinigameService.instance.getDefaultTlozHeroAttackPurple();
    }

    @MessageField(name = "t_h_a1")
    public List<Float> getTlozHeroAttackGold() {
        return com.camelgames.doomsdayserver.gameplay13885.Phase5MinigameService.instance.getDefaultTlozHeroAttackGold();
    }

    @MessageField(name = "t_h_h")
    public List<Float> getTlozHeroHpPurple() {
        return com.camelgames.doomsdayserver.gameplay13885.Phase5MinigameService.instance.getDefaultTlozHeroHpPurple();
    }

    @MessageField(name = "t_h_h1")
    public List<Float> getTlozHeroHpGold() {
        return com.camelgames.doomsdayserver.gameplay13885.Phase5MinigameService.instance.getDefaultTlozHeroHpGold();
    }

    // AOZ 1.3.885 official global.json missing 13 top-level keys (params.xml is SHA-256 protected anchor)
    @MessageField(name = "ar_t")
    public int getAllianceRecallTime13885() {
        return getCell("ar_t").getInt(28800);
    }

    @MessageField(name = "fpp")
    public String getFirstPayPackageParam13885() {
        return getCell("fpp").getString("1,3,3;4,7,2;8,14,1;");
    }

    @MessageField(name = "hro")
    public int getHeroRecruitOpen13885() {
        return getCell("hro").getInt(60);
    }

    @MessageField(name = "m_wc_e")
    public List<Integer> getMonthlyWeekCardEffect13885() {
        return java.util.Arrays.asList(50462947, 100);
    }

    @MessageField(name = "ps_cd")
    public int getPresidentSkillCd13885() {
        return getCell("ps_cd").getInt(172800);
    }

    @MessageField(name = "ps_cll")
    public int getPresidentSkillCityLvLimit13885() {
        return getCell("ps_cll").getInt(18);
    }

    @MessageField(name = "ps_d")
    public int getPresidentSkillDuration13885() {
        return getCell("ps_d").getInt(10800);
    }

    @MessageField(name = "ps_e")
    public List<Integer> getPresidentSkillEffects13885() {
        return java.util.Arrays.asList(50397422, 80, 50397423, 80, 50397424, 80);
    }

    @MessageField(name = "s_h_bl")
    public int getSuperHumanBasicLimit13885() {
        return getCell("s_h_bl").getInt(500);
    }

    @MessageField(name = "s_h_ds_l")
    public int getSuperHumanDailyScoreLimit13885() {
        return getCell("s_h_ds_l").getInt(20000);
    }

    @MessageField(name = "sh_o_l")
    public List<Integer> getSuperHumanOpenLevel13885() {
        return Collections.singletonList(12);
    }

    @MessageField(name = "spcl")
    public int getSuperPlanCityLimit13885() {
        return getCell("spcl").getInt(10);
    }

    @MessageField(name = "u_f_s")
    public List<Integer> getUserFriendShareParam13885() {
        return java.util.Arrays.asList(2, 432000, 5);
    }
}
