package com.camelgames.doomsdayserver;

import com.camelgames.GameEnum;
import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.rpc.RPCExceptions;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.function.BooleanSupplier;

public class GameEnums {

    public enum BuildingOperationType implements GameEnum {

        create(0), upgrade(1), speed_up(2), cancel(3), demolish(4), move(5), outfire(6), active(7), restoreHp(8), speed_up_item(9);

        static {
            IdEnum.check(BuildingOperationType.class);
        }

        private final int id;

        BuildingOperationType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }
    }

    public enum BattleFieldPosition implements GameEnum {

        top(0), right(1), bottom(2), left(3);

        static {
            IdEnum.check(BattleFieldPosition.class);
        }

        private final int id;

        BattleFieldPosition(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }
    }

    public enum AllianceRelationType implements GameEnum {

        neutral(0), // 中立

        ally(1), // 友好

        enemy(2), // 敌对

        family(3), // 家族
        ;

        static {
            IdEnum.check(AllianceRelationType.class);
        }

        private final int id;

        AllianceRelationType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }
    }

    public enum TroopStatus implements GameEnum {

        marching(1), stay(2), battle(3), rallying(4), waitingAttack(5);

        static {
            IdEnum.check(TroopStatus.class);
        }

        private final int id;

        TroopStatus(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }
    }

    public enum AlliBattleUserStatus implements GameEnum {

        noarmy(0), // 没有军队
        marching(1), stay(2), battle(3), // troopStatus的
        waitBattleEnd(4), // 撤退了灯带战斗结束

        ;

        static {
            IdEnum.check(AlliBattleUserStatus.class);
        }

        private final int id;

        AlliBattleUserStatus(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }
    }

    public enum MarchType implements GameEnum {

        attack(0), defence(1), farm(2), reinforce(3), transport(4), autoTransport(5), spy(6), sendback(7), rally(8), npc(9), joinRally(10), crownMarch(11), //
        allianceNpc(12), // 联盟boss主动攻击
        attackAllianceNpc(13), // 玩家主动攻击联盟boss
        attackActMonster(14), // 攻击活动怪物
        challengeNpc4(15), // 王者挑战
        visitNpc(16), // 访问NPC
        attackWaterMonster(17), // 攻击水怪
        attackNpc6(18), // 个人杀怪
        remKill(19), // 个人遗迹
        attackSummonMonster(20), // 攻击联盟召唤的怪物，现在要去掉，因为联盟召唤怪物变成了集结攻击
        treasure(21), // 采集藏宝图
        attackPveChapter(22), // 打pve副本
        unlockHighEnergeOre(23), //解锁高能矿等级
        farmHighEnergeOre(24), //采集高能矿
        attackWorldBoss(25), //进攻世界boss行军
        allianceNpcCity(26), //联盟boss主动攻击玩家城市
        attackWorldBossNew(27), //进攻新的世界boss行军
        attackRoyalMonster(28), // 打吃鸡怪物
        attackLegendMonster(29), // 打蛮荒怪物
        // 50-60
        move(50), goHome(51), // 回主城
        battle_field_transport(52), // 传送门
        UraniumMonster(53),//铀矿怪
        ;

        static {
            IdEnum.check(MarchType.class);
        }

        private final int id;

        MarchType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }

    }

    public enum TechCategory implements GameEnum {

        main(0), military(1), construction(2), growth(3), defense(4), angel(5);

        static {
            IdEnum.check(TechCategory.class);
        }

        private final int id;

        TechCategory(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }

    }

    public enum BuildingStatus implements GameEnum {

        idle(0), // 空闲
        construct(1), // 建造过程
        producing(2), // 生产
        harvest(3), // 收获
        upgrading(4), // 升级
        demolishing(5), // 拆除
        inactive(6), // 未激活
        ;

        static {
            IdEnum.check(BuildingStatus.class);
        }

        private final int id;

        BuildingStatus(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }
    }

    public enum WarriorType implements GameEnum {

        warrior(0), knight(1), archer(2), mage(3), chariot(4), defense(5), temp6(6), temp7(7), temp8(8), //temp是用来临时占位的
        pet(9), monster1(10), monster2(11), monster3(12), monster4(13), monster5(14), monster6(15), //
        allianceBoss1(16),
        allianceBoss2(17),
        allianceBoss3(18),
        allianceBoss4(19),
        Empress(20),
        Balrog(21),
        activityNpc(50), //
        flight(66),
        flightBot(67),
        flightWingman(68),
        enemyCreep(101), enemyButcher(102), enemyBear(103), enemyEater(104), enemyBlade(105), enemyMother(106),
        enemyDog(107),
        enemyZombie(108),
        enemyZombieA(109),
        enemyZombieAA(110),
        enemyZombieB(111),
        enemyZombieBB(112),
        enemyMiniExp(113),
        enemyBigEye(114),
        bossWorm(201),
        bossDragon(202),
        bossWarm1(203),
        bossWorm2(204),
        bossTerr(205),
        bossTerrGroup(206),
        bossWorm3(207),
        bossWorm4(208),
        bossAlli(209),
        bossBuster(210),
        Boss_WildWorm(211),
        Boss_Uranium(213),
        boss_allianceDaily1(1001),
        boss_allianceDaily2(1002),
        boss_allianceDaily3(1003),
        boss_allianceDaily4(1004),
        waterMonster(60),
        angel(70),
        SantaClaus(80),
        SummonMonster(90),
        zombieNormal(100),
        titan(200),
        Panda(500),
        Dragon(510),
        Unicorn(520),
        Boss_WorldMan(501),
        Boss_WorldTurkey(502),
        Boss_ZombieKing(503),
        Boss_Dungeon_1(504),
        Boss_Dungeon_2(505),
        Dungeon_Zombie_Monster(506),//地牢丧尸怪
        RoyalMonster(507), 

        DE_Zombie1(5001),
        DE_Zombie2(5002),
        DE_Zombie3(5003),
        DE_Zombie4(5004),

        DE_ZombieA1(5101),
        DE_ZombieA2(5102),
        DE_ZombieA3(5103),
        DE_ZombieA4(5104),

        DE_Dog1(5201),
        DE_Dog2(5202),
        DE_Dog3(5203),
        DE_Dog4(5204),

        DE_Creep1(5301),
        DE_Creep2(5302),
        DE_Creep3(5303),
        DE_Creep4(5304),

        DE_SmallWorm1(5401),
        DE_SmallWorm2(5402),
        DE_SmallWorm3(5403),
        DE_SmallWorm4(5404),

        DE_Butcher1(5501),
        DE_Butcher2(5502),
        DE_Butcher3(5503),
        DE_Butcher4(5504),

        DE_BossBear(5601),
        DE_BossEater(5701),
        DE_BossBlade(5801),
        DE_BossSelfExp(5901),
        DE_BossBuster(6001),
        DE_BossWorm(6101),
        DE_BossDragon(6201),
        DE_BossQueen(6301),
        DE_BossWorldMan(6401),
        DE_BossAlli(6501),

        ;

        static {
            IdEnum.check(WarriorType.class);
        }

        private final int id;

        WarriorType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }

        public static boolean isTitan(WarriorType type) {
            return type == WarriorType.Empress || type == WarriorType.Balrog;
        }
    }

    public enum SoldierStatus implements GameEnum {

        army(0), wounded(1), zombieHospitalWounded(2), STWarHospital(3);

        static {
            IdEnum.check(SoldierStatus.class);
        }

        private final int id;

        SoldierStatus(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }
    }

    public enum TaskStatus implements GameEnum {
        unknown(-1),
        unActive(0), // 未激活
        active(1), // 激活
        unRewarded(2), // 已激活，已完成，未领取
        rewarded(3), // 已激活，已完成，已领取
        ;

        static {
            IdEnum.check(TaskStatus.class);
        }

        private final int id;

        TaskStatus(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return id;
        }

        public static TaskStatus get(int id) {
            return Arrays.stream(values()).filter(taskStatus -> taskStatus.id() == id).findAny().orElse(null);
        }
    }

    public enum AllianceRequestStatus implements GameEnum {
        selfAlliance(0), canJoin(1), canRequest(2), requesting(3);

        static {
            IdEnum.check(AllianceRequestStatus.class);
        }

        private final int id;

        AllianceRequestStatus(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return id;
        }
    }

    public enum AllianceRequestOperationType implements GameEnum {
        join(0), apply(1), rejectApply(2), allowApply(3), rejectAll(4);

        static {
            IdEnum.check(AllianceRequestOperationType.class);
        }

        private final int id;

        AllianceRequestOperationType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return id;
        }
    }

    public enum AttackCityFailedType implements GameEnum {

        Protect(0),

        MoveCity(1),

        SameAlliance(2);

        private final int id;

        AttackCityFailedType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }

    }

    public enum ReinforceFailType implements GameEnum {

        NoEmbassy(0),

        ReforcementCapacityNotEnough(1),

        EnemyNode(2);

        private final int id;

        ReinforceFailType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }

    }

    public enum MailType implements GameEnum {

        SysAnno(100), // 系统公告, SysMail
        UpdateAnno(101), // 更新公告, SysMail
        ActivityAnno(102), // 活动公告, SysMail
        Welcome(103), // 新手邮件,客户端取翻译的文本
        Comment(104), // 系统公告, 评论
        ChangeNameSys(105), // 跳服姓名重复邮件
        RecycleResource(106), // 系统回收资源

        SingleChat(200), // 单人聊天,ChatMail
        GroupChat(202), // 组聊天

        Farm(300), // 资源采集

        Pve(400), Pvp(401), // 战报
        AttackCityFail(402), // 城市被保护
        ReinforceFail(403), // 协防失败
        Npc4Success(404), // 攻打NPC4成功
        AllianceBossPve(405), // 联盟boss

        CityMove(500), // 城市迁移, WorldMail

        SpyPassive(700), // 被动侦查科技
        SpyActive(701), // 主动侦查科技

        AllianceInvite(800), // 联盟邀请
        AllianceBuildingDestroy(900), // 联盟建筑被摧毁
        AllianceKickout(903), // 被剔出联盟

        AuditFailed(899), // 用户的个人签名/联盟宣言/联盟日程审核失败
        UserIcon(901), // 用户头像相关邮件
        UploadAllianceFlag(902), // 联盟头像上传

        AllianceTerritory(904), // 联盟领地每日奖励
        AllianceDepot(905), // 联盟发放仓库奖励邮件

        Transport(906), // 资源援助
        JoinOrCreateAlliance(907), // 加入或创建联盟时的奖励
        HospitalFull(908), // 达到医院最大容量
        AlliancePackagePayment(909), // 联盟礼包,玩家主动领取
        AllianceChangeName(910), // 联盟改名
        ReplaceAllianceChief(911), // 更换联盟盟主

        UserProtect(912), // 保护邮件
        WorshipAllianceFlag(913), // 访问旗帜

        AllianceRelation(914), // 联盟关系邮件
        
        Achieve(967), // 个人成就
        Welfare(986), // 福利账号邮件

        KingdomCrown(1000), // 遗落王冠
        KingdomWarReward(1001), // 王城战奖励邮件
        KingdomGift(1002), // 国王赏赐礼包
        KingdomMember(1003), // 王国成员
        InviteRewardMail(1010), //

        ModChat(1011), // mod邮件
        AllianceBossRank(1012), // 联盟boss联盟奖励
        AllianceBossUserRank(1013), // 联盟boss个人奖励
        AllianceBossOpen(1014), // boss战开启
        AllianceBossPVPProtected(1015), // boss战开启保护
        InviteeLevelReward(1016), // 被邀请者等级礼包
        AllianceBossUserScore(1017), // boss积分邮件
        ActivityMonsterScore(1018), // 活动怪物邮件
        ActivityMonsterKilled(1019), // 击杀怪物
        ActivityMonsterShare(1020), // 活动怪物坐标分享
        UserChannelBindReward(1021), // 渠道绑定奖励
        ModChatSync(1022), // sync类邮件
        ArtifactBossAllianceStage(2001), //神器boss击杀数到一定阶段以后的奖励
        RallyFailed(2002), //集结失败邮件

        ViceCityWarReward(1023), // 城市争夺战奖励邮件
        ViceCityGift(1024),//市长赏赐礼包
        ViceCitySetChief(1025),//市长赏赐礼包
        KingdomWarOpen(1026),//王城战即将开战
        ViceCityWarOpen(1027),//城市战即将开战

        ReportBad(915), // 举报邮件
        PaymentRecord(916), // 支付邮件
        PaymentDuplicate(919), // 重复订单邮件
        AllianceBuildingConstruct(917), // 建造联盟建筑
        AllianceFlagCreate(918), // 建造联盟旗帜
        AllianceHonourBuilding(981),

        CrossWarDeclare(920), // 跨服盟战通知
        CrossWarReminder(921), // 跨服盟战提前5分钟提醒
        CrossWarReward(923), // 跨服盟战奖励
        CrossWarStart(924), // 跨服盟战开启
        CrossWarGuarantee(968), // 盟战保底奖励

        AllianceRaidOpen(925), // 联盟副本开启
        AllianceRaidReward(926), // 联盟副本奖励
        AllianceRaidStart(927), // 联盟副本开启的通知

        VisitNpc(928), // 万圣节失败邮件
        WaterMonster(929), // 水怪

        AlliVsInfo(930), // 堡垒争霸赛,开启,取消,公布结果邮件
        AlliVsApply(931), // 堡垒争霸赛报名
        AlliVsStage(932), // 堡垒争霸赛晋级,淘汰,冠亚军
        AlliVsBet(933, false), // 堡垒争霸赛押注
        AlliVsKick(934), // 被遣返
        RecallUndeads(935), // 找回英灵
        AlliSkillAct(936), // 联盟技能激活

        CrossKingdomWarDeclare(937), // 跨服王战宣战
        CrossKingdomWarRemind(938), // 跨服王战开启前5分钟的通知邮件
        CrossKingdomWarReward(939), // 跨服王战奖励
        CrossKingdomWarOccupyEnd(940), // 跨服王战占领状态结束
        CrossKingdomWarKickoutBlackland(941), // 跨服王战清除黑土

        RandomTask(950), SoldierToUndead(951), // 死士兵转成英灵邮件
        AlliTask(952), // 联盟目标
        OpenServer(953), // 开服活动
        RemKillRemind(954), // 个人遗迹提醒邮件
        STWar(942), // 时空之战

        ReturnLeftRedPackage(960), // 返回没领完的红包邮件
        ShareLink(961), // facebook/wechat分享
        VisitFb(962), // 关注官方邮件
        BadgeOpen(963), // 开启纹章
        LegendWar(964), // 蛮荒大陆
        AllianceAppointmentOffice(966),// 任命官职
        OpenPower(976), // 开服战力
        ExpeditionWar(979), // 新远征
        WeekCardVip(980), // 福利VIP
        RealmExcite(987), // 联盟活跃活动

        BindEmail(995), // 绑定邮箱
        AllianceSeasonPopularity(997), // 联盟声望赛季邮件
        SuperCarnivalWarTicket(998), // 跨服激战门票        
        AlliancePopularity(999), // 联盟声望邮件
        
        ValleyWar(1089), // 勇者峡谷
        ThreeKingdom(1090), // 三国争霸
        WorldMissionFinishedWithReward(1101), //世界任务完成，玩家有资格获得奖励
        WorldMissionFinishedWithoutReward(1102), //世界任务完成，玩家没有资格获得奖励
        WorldStageForceFinish(1103),
        WorldStageFinish(1104),
        ProsperLevelChange(1105),
        HighEnergeOreMineOpen(1106),
        PveWorldBoss(1107),
        WorldBossRankReward(1108),
        AllianceLevelUp(1109), // 联盟升级
        AllianceDailyBossUserRank(1110), // 联盟日常boss个人奖励
        AllianceStageTaskFinish(1111), // 联盟阶段任务达成
        AllianceDailyBossWin(1112), //击败联盟日常Boss以后给联盟成员发的邮件
        RankIconBox(1113), //排行榜玩家头像
        AlliBattleAppointment(969), // 巅峰预约提醒邮件
        AccumulatePaymentItemReward(1115), //累充返道具活动邮件
        EquipDiamondOpen(1116), //开启装置外设
        AuctionDeal(1117), //拍卖成交
        AuctionReturn(1118),//拍卖返还
        UserReparation(1119), // 补偿邮件
        AllianceAIInvite(1120),//联盟假邀请邮件
        PresidentPackage(1121), //总统红包
        CrossMineFarm(1122), //铀矿争夺收获
        CrossMineOccupyEmpty(1123), //铀矿争夺占领空矿
        CrossMineRobBattle(1124), //铀矿争夺掠夺
        CrossMineOccupyBattle(1125), //铀矿争夺占领

        DungeonRankReward(1126),//地牢探索排名奖励
        AllianceDailyBigBoss(1127), // 联盟日常终极boss
        ReplaceTeamRacingReward(1128),//组队竞赛不发赛车等级奖励
        DungeonUnusedItem(1129),//地牢探索未使用道具兑换奖励
        ActCollectionItem(1130),//新手活动合集未领取道具
        AcClReward(1131),//新手活动合集连线子活动未领取道具

        ReplaceBanAllianceChief(1201), // 更换被ban的联盟盟主
        InCitywarActivityDailyReward(1202), //城内战活动每天的积分奖励邮件
        InCitywarActivityFinalRank(1203), //城内战活动最后排名奖励结算
        InCityWarActivityRefund(1204), //城内战活动根据上次活动数据返还元件
        InCityWarActivityLevelReward(1205),//城内战活动补发未领取的奖励
        InCityWarActivityTop10(1206),//城内战活动top10公告

        AllianceTreasurePreview(1301), // 预告邮件
        AllianceTreasurePersonalReward(1302), // 未领取的个人奖励的邮件
        AllianceTreasureAllianceReward(1303), // 未领取的联盟奖励的邮件
        AllianceTreasureQuestReward(1304), // 未领取的任务奖励的邮件
        AllianceTreasureTopReward(1305), // 得到联盟buff大奖的邮件
        AllianceBossFinishFinalWave(1306), //丧尸暴动，本周第一次有联盟击败了最后一波，功能已经废弃
        BuildingQueueRecycle(1307), //购买永久队列以后黄金队列回收的邮件
        AllianceBossIncreaseRate(1308), //丧尸暴动本周的加成值提醒邮件

        newLotteryBoxReward(1309), // 新转盘未领取的宝箱奖励邮件
        newLotteryLocalRankReward(1310), // 新转盘本服排行榜奖励邮件
        newLotteryCrossRankReward(1311), // 新转盘跨服排行榜奖励邮件
        newLotteryTop10Mail(1320), // 新转盘top10公告邮件

        AllianceBountyPreview(1312), // 联盟赏金预告邮件
        AllianceBountyPersonalReward(1313), // 未领取的个人奖励邮件
        AllianceBountyAllianceReward(1314), // 联盟竞赛排名奖励邮件
        AllianceBountyStarRankReward(1315), // 星球排行榜奖励邮件
        AllianceBountyTop10Mail(1316), // 前10公告邮件
        TeamRacingTop10Mail(1317), //组队竞赛top10邮件
        TeamRacingRankingRewardMail(1318), //组队竞赛排名奖励邮件
        TeamRacingUntakeReward(1319),//组队竞赛未领取邮件类型

        BigHitAutoGetReward(1321),//黑五暴击未领取邮件类型
        ConnectLineAutoGetReward(1322),//黑五连线未领取邮件类型
        UserTeamRacingRankRewardMail(1323), //用户组队竞赛个人积分排名奖励邮件
        UserTeamRacingTop10Mail(1324), //用户组队竞赛top10邮件
        
        UserUpdateVersionUnreceived(1330),//版本更新好礼活动补发奖励
        
        CatchFishRankReward(1331),//捕鱼活动排名奖励
        CatchFishAchieveReward(1332),//补发-捕鱼活动成就奖励
        CatchFishLevelReward(1333),//补发-捕鱼活动等级奖励
        CatchFishTop10(1334),//捕鱼活动top10公告
        CatchFishConnectLineAutoGetReward(1335),//捕鱼活动配套的黑五连线未领取邮件类型

        HeroSuperAttriCrystal(1340), // 补发自选属性所需的道具

        OpenPowerImprovePersonalReward(1401), // 开服战力冲榜个人未领奖补发
        OpenPowerImproveRankReward(1402), // 开服战力冲榜排名奖励邮件
        OpenPowerImproveTop10Mail(1403), // 开服战力排名top10邮件

        GroupPurchasing(1501),
        GroupPurchasingBroadcast(1502),
        GroupPurchasingBuffBroadcast(1503),

        BuildActivity(1601),
        MonopolyActivity(1602),
        MainCityBP(1603),
        CollectHeroReward(1604),
        RoyalWar(1605),
        EmergencyTrainingStageReward(1606),
        FifthAnniversaryGiveFlowerReward(1701),
        UraniumWishCardReward(1702),
        HeroLotteryReward(1703),
        HeroLotteryStageReward(1704),

        SurpriseBoxRewardMail(1705),
        FifthAnniversaryFlowerReward(1706),
        FifthAnniversaryFlowerTop10(1707),
        FifthAnniversaryFlowerEndReward(1708),
        SurvivalWar(1709),
        SurvivalWarSeasonStartBroadcast(1710),
        SurvivalWarPayRewardMail(1711),
        SurpriseBoxRewardNewMail(1712),

        UnrivaledMonthlyActivityTop10(1713),
        UnrivaledMonthlyActivityRank(1714),
        UnrivaledMonthlyActivityEndReward(1715),

        ExpeditionWarPrepare(1716),
        ;

        static {
            IdEnum.check(MailType.class);
        }

        private final int id;
        private boolean isInActivity = true;

        MailType(int id) {
            this.id = id;
        }

        MailType(int id, boolean isInActivity) {
            this.id = id;
            this.isInActivity = isInActivity;
        }

        @Override
        public int id() {
            return this.id;
        }

        public boolean isInActivity() {
            return isInActivity;
        }

        public boolean isMultiLanguageMail() {
            return this == MailType.SysAnno || this == MailType.UpdateAnno || this == MailType.Comment ||
                    this == MailType.newLotteryTop10Mail || this == MailType.CatchFishTop10;
        }
    }

    public enum AllianceHonourBuildingMailType implements GameEnum {
        Reward(0), Destory(1);

        static {
            IdEnum.check(AllianceHonourBuildingMailType.class);
        }

        private final int id;

        AllianceHonourBuildingMailType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }

    }

    public enum BattleCharacter implements GameEnum {

        attack(0), defence(1), help_defence(2), alliance_boss_defence(3);

        static {
            IdEnum.check(BattleCharacter.class);
        }

        private final int id;

        BattleCharacter(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }
    }

    public enum HelpRequestType implements GameEnum {

        construct(0), upgrade(1), tech(2), heal(3), synthEquip(4), demolishing(5), zombieExploing(6);

        static {
            IdEnum.check(HelpRequestType.class);
        }

        private final int id;

        HelpRequestType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }
    }

    public enum AllianceLogCategory implements GameEnum {

        battle(0), event(1), message(2);

        static {
            IdEnum.check(AllianceLogCategory.class);
        }

        private final int id;

        AllianceLogCategory(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }
    }

    public enum AllianceLogType implements GameEnum {
        /** battleAttack, battleDefence */
        /** int1 = x */
        /** int2 = y */
        /** int3 = mapnode type */
        /** int4 = 己方赢 */
        /** long1 = 进攻玩家userid */
        /** long2 = 防守玩家userid, exists if mapnode is not alliance building */
        /** string1 = 进攻玩家名称 */
        /** string2 = 进攻玩家联盟缩写, exists if attacker is in some alliance */
        /** string3 = 防守玩家名称, exists if mapnode is not alliance building */
        /** string4 = 防守玩家联盟缩写, exists if defencer is in some alliance */
        /**
         * boolValue1 = 联盟建筑是否被摧毁，exists if the building is destroied, or not is
         * damaged
         */
        battleAttack(0), //
        battleDefence(1), //

        /** eventAllianceJoin */
        /** string1 = 玩家名称 */
        /** long1 = 玩家id */
        eventAllianceJoin(2), //

        /** eventAllianceLeave */
        /** string1 = 玩家名称 */
        /** long1 = 玩家id */
        eventAllianceLeave(3),

        /** eventAllianceKick */
        /** string1 = 管理员玩家名称 */
        /** long1 = 管理员玩家id */
        /** string2 = 被踢玩家名称 */
        /** long2 = 被踢玩家id */
        eventAllianceKick(4),

        /** eventAllianceChiefChange */
        /** string1 = 玩家名称 */
        /** long1 = 玩家id */
        eventAllianceChiefChange(5), //

        /** eventAllianceRankChange */
        /** string1 = 管理员玩家名称 */
        /** long1 = 管理员玩家id */
        /** string2 = 目标玩家名称 */
        /** long2 = 目标玩家id */
        /** int1 = 级别 */
        /** int2 = 上升1 下降0 */
        eventAllianceRankChange(6), //

        /** eventAllianceBuildingDemolish */
        /** int1 = 建筑gid */
        eventAllianceBuildingDemolish(7), //

        /** eventAllianceBuildingUpgrade */
        /** string1 = 玩家名称 */
        /** long1 = 玩家id */
        eventAllianceBuildingUpgrade(8), //

        /** eventAllianceBuildingConstruct */
        /** string1 = 玩家名称 */
        /** long1 = 玩家id */
        eventAllianceBuildingConstruct(9), //

        /** message */
        /** string1 = 玩家名称 */
        /** long1 = 玩家id */
        /** string2 = 信息文本 */
        message(10),

        // TODO 新增日志记录类型
        /** 创建联盟 */
        /** string1 = 玩家名称 */
        /** long1 = 玩家id */
        eventAllianceCreate(11),

        /** 添加联盟关系 */
        /** string1 = 玩家名称 */
        /** string2 = 目标联盟缩写 */
        /** string3 = 目标联盟全称 */
        /** long1 = 玩家id */
        /** long2 = 目标联盟id */
        /** int1 = 关系 */
        eventAllianceSetRelationship(12),

        /** 开始建造传送门 */
        eventStartPortableGateConstruct(13),

        /** 完成创建传送门 */
        eventFinishPortableGateConstruct(14),

        /** 传送门消失 */
        eventDemolishPortableGate(15),

        /** 传送塔防守失败 */
        eventDefencePortableTowerFailed(16),

        /** 传送塔防守失败 */
        activeAllianceSkill(17),
        eventAppointmentAllianceOffice(18), // 任命联盟官员

        eventBuyInAlliShop(19), // 联盟商店购买
        ;

        public AllianceLogCategory getCategory() {
            for (AllianceLogCategory category : AllianceLogCategory.values()) {
                if (this.name().startsWith(category.name())) {
                    return category;
                }
            }
            throw RPCExceptions.unknow();
        }

        static {
            IdEnum.check(AllianceLogType.class);
        }

        private final int id;

        AllianceLogType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }

    }

    /**
     * 注意: 添加一种新语言，需要维护的东西: 5.sql文件修改:AllianceChatText, MailText,
     * TopicCommentText, TopicContentText, TopicTitleText
     *
     * 特别注意所有继承TransBasic并且重写getEntryColunms,getEntryColunmValues的类
     *
     * 6.同步create.sql
     *
     * 7.维护的Excel文档:112-推送文本.xlsm, 循环活动表.xlsx
     *
     */
    public enum GameLanguage implements GameEnum {

        zh_CN(1, Locale.CHINA, com.google.api.translate.Language.CHINESE_SIMPLIFIED, com.memetix.mst.language.Language.CHINESE_SIMPLIFIED, "zh-Hans"), //
        zh_TW(2, Locale.TAIWAN, com.google.api.translate.Language.CHINESE_TRADITIONAL, com.memetix.mst.language.Language.CHINESE_TRADITIONAL, "zh-Hant"), //
        en_US(3, Locale.US, com.google.api.translate.Language.ENGLISH, com.memetix.mst.language.Language.ENGLISH, "en"), //
        zh_HK(4, Locale.TRADITIONAL_CHINESE, com.google.api.translate.Language.CHINESE_TRADITIONAL, com.memetix.mst.language.Language.CHINESE_TRADITIONAL, "zh-Hant"), //
        jp_JP(5, Locale.JAPAN, com.google.api.translate.Language.JAPANESE, com.memetix.mst.language.Language.JAPANESE, "ja"), //
        ko_KR(6, Locale.KOREA, com.google.api.translate.Language.KOREAN, com.memetix.mst.language.Language.KOREAN, "ko"), //
        ar(7, new Locale("ar"), com.google.api.translate.Language.ARABIC, com.memetix.mst.language.Language.ARABIC, "ar"), //
        de(8, Locale.GERMAN, com.google.api.translate.Language.GERMAN, com.memetix.mst.language.Language.GERMAN, "de"), //
        nl(9, new Locale("nl"), com.google.api.translate.Language.DUTCH, com.memetix.mst.language.Language.DUTCH, "nl"), //
        fr(10, Locale.FRENCH, com.google.api.translate.Language.FRENCH, com.memetix.mst.language.Language.FRENCH, "fr"), //
        es(11, new Locale("es"), com.google.api.translate.Language.SPANISH, com.memetix.mst.language.Language.SPANISH, "es"), //
        pt(12, new Locale("pt"), com.google.api.translate.Language.PORTUGUESE, com.memetix.mst.language.Language.PORTUGUESE, "pt"), //
        ru(13, new Locale("ru"), com.google.api.translate.Language.RUSSIAN, com.memetix.mst.language.Language.RUSSIAN, "ru"), //
        indo(14, new Locale("indo"), com.google.api.translate.Language.INDONESIAN, com.memetix.mst.language.Language.INDONESIAN, "id"), //
        th(15, new Locale("tai"), com.google.api.translate.Language.THAI, com.memetix.mst.language.Language.THAI, "th"), //
        vn(16, new Locale("vn"), com.google.api.translate.Language.VIETNAMESE, com.memetix.mst.language.Language.VIETNAMESE, "vi"), //
        it(17, Locale.ITALY, com.google.api.translate.Language.ITALIAN, com.memetix.mst.language.Language.ITALIAN, "it"), //
        tr(18, new Locale("tr"), com.google.api.translate.Language.TURKISH, com.memetix.mst.language.Language.TURKISH, "tr"), //
        se(19, new Locale("se"), com.google.api.translate.Language.SWEDISH, com.memetix.mst.language.Language.SWEDISH, "sv"), //
        heb(20, new Locale("heb"), com.google.api.translate.Language.HEBREW, com.memetix.mst.language.Language.HEBREW, "he"), //
        my(21, new Locale("my"), com.google.api.translate.Language.MALAY, com.memetix.mst.language.Language.MALAY, "ml"), //
        po(22, new Locale("po"), com.google.api.translate.Language.POLISH, com.memetix.mst.language.Language.POLISH, "pl"), //
        ;
        private final com.google.api.translate.Language google;
        private final com.memetix.mst.language.Language microsoft;
        private final String microsoftCloudCode;

        static {
            IdEnum.check(GameLanguage.class);
        }

        private final int id;
        private final Locale locale;

        public static boolean isZh(GameLanguage lan) {
            return lan == GameLanguage.zh_CN;
        }

        GameLanguage(int id, Locale locale, com.google.api.translate.Language google, com.memetix.mst.language.Language microsoft, String microsoftCloudCode) {
            this.id = id;
            this.locale = locale;
            this.google = google;
            this.microsoft = microsoft;
            this.microsoftCloudCode = microsoftCloudCode;
        }

        @Override
        public int id() {
            return this.id;
        }

        public Locale locale() {
            return this.locale;
        }

        public com.google.api.translate.Language google() {
            return google;
        }

        public com.memetix.mst.language.Language microsoft() {
            return microsoft;
        }

        public static List<Integer> getIds() {
            List<Integer> ret = new ArrayList<Integer>();
            for (GameLanguage lan : GameLanguage.values()) {
                ret.add(lan.id);
            }
            return ret;
        }

        public String getMicrosoftCloudCode() {
            return microsoftCloudCode;
        }
    }

    public enum BattleType implements GameEnum {

        normal(0), rally(1), allianceBoss(2), activityMonster(3), WaterMonster(4), SummonMonster(5), PveChapter(6),
        legendMonster(7), RoyalMonster(15),SurvivalMonster(16),
        // 100-110 跨服战斗
        allianceWar(100), //
        ;

        static {
            IdEnum.check(BattleType.class);
        }

        private final int id;

        BattleType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return id;
        }
    }

    public enum EngineBattleType implements GameEnum {
        normal(0), //默认战斗类型

        crossMine(1), //抢矿战斗，英雄部分科技对进攻防守都生效
        ;

        static {
            IdEnum.check(EngineBattleType.class);
        }

        private final int id;

        EngineBattleType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return id;
        }
    }

    /**
     * 活动处理类型
     */
    public enum ActivityType implements GameEnum {
        None(0), //
        cycleGroup(1002), // 大循环
        cycleGroupView(10020), // 大循环显示项
        paymentPackage(1003), // 礼包
        cityMineAdd(1004), // 资源田产出增益
        mapMineAdd(1005), // 矿点采集增益
        killMonsterAdd(1006), // 打怪经验增益
        cityMineExtra(1007), // 资源田额外产出
        mapMineExtra(1008), // 资源田收获额外产出
        killMonsterExtra(1009), // 打怪额外掉落
        accumulatePayment(1010), // 累计充值
        allianceBoss(1011), // 联盟boss
        itemLotto(1012), // 道具抽奖
        itemExchange(1013), // 兑换活动
        inviteDisplay(1014), // 邀请活动参数
        turntable(1015), // 转盘活动
        activityMonster(1016), // 活动野怪
        TextActivity(1017), // 文本活动
        RuinsExtra(1018), // 远古遗迹额外掉落
        loginReward(1019), // 登录奖励
        halloween(1020), // 万圣节
        HotSale(1021), // 热卖
        Consume(1022), // 消耗活动
        WaterMonster(1023), // 水怪
        accumulateConsume(1024), // 累计消耗
        AllianceRace(1025), // 堡垒争霸赛
        Laba(1026), // 拉霸
        OpenServer(1027), // 开服活动
        Npc6(1028), // 个人杀怪
        STWar(1029), // 跨服杀敌
        QuestionSurvey(1030), // 问答活动
        UserPromoteActiveTask(1031), // 促进活跃度任务活动
        OpenFund(1032), // 成长基金
        OpenWish(1033), // 许愿池
        LoopPayment(1034), // 循环充值
        LoopConsume(1035), // 循环消耗
        LegendWar(1036), // 蛮荒大陆-aoz游戏内叫无主之地
        OpenCustom(1037), // 定制礼包
        OpenPower(1044), // 开服战力活动
        ExpeditionWar(1048), // 新远征玩法-aoz游戏内叫全球争霸
        RealmTask(1051), // 多档任务
        ContinuePay(1055), // 连续充值
        FirstPay(1058), // 首充礼包
        ArtifactBoss(1064), // 神器怪物-aoz游戏内名称：暴龙入侵，策划叫：恐龙活动
        RealmExcite(1066), // 联盟活跃活动
        FollowCamel(1073), // 关注壳木
        ImageText(1074), // 图文活动
        LongTermGoal(1078), // 多日活跃
        CrossLaba(1079), // 跨服拉霸
        EcorateChrisTree(1088), // 喂养圣诞树-组合活动
        SuperCycle(1087), // 跨服大循环        
        SuperCarnival(1090), // 跨服战斗狂欢活动,全服唯一
        SuperCycleText(1095), // 跨服大循环战力切换文本活动
        ExpeditionWarPrepare(1096), // 全球争霸备战活动

        WorldBoss(3001), //世界boss活动
        CastleUpgrade(1069), // 城堡升级
        luckyDraw(3002), //aoz这边添加的抽奖活动
        accumulatePaymentItem(3003), // 累充返道具
        SlaughterCarnival(3004), //战斗狂欢活动
        Auction(3005), // 拍卖行
        Lottery10(3006), // 小转盘
        SurveyQueAns(3007), // 调查问卷
        WorldBossNew(3008),//新的世界boss活动
        BattlePass(3010), //新的Battle Pass活动
        ChristmasGift(3011), //圣诞老人的礼物
        AllianceGiftGiving(3012), //联盟馈礼
        NewBattlePass(3013), //新手BP
        CumulativeLogin(3014),//玩家累积登录活动
        DungeonExplorer(3015), //地牢探索活动

        InCityWar(3016), //城内战斗活动
        AllianceTreasure(3017), //联盟寻宝
        NewLottery(3018), // 新转盘
        AllianceBounty(3019), // 联盟赏金
        FeedBox(1072), //培养宝箱相关
        TeamRacing(3020),//组队竞赛
        OpenPowerImprove(3021), // 开服战力冲榜
        ThirdAnniversary(3022), // 三周年
        ValleyWar(3023), // GVG 主宰对决
        FestivalOrnament(3024), // 节日装饰活动
        BlackFridayConnect(3025),//黑五连线
        BlackFridayCumuLogin(3026),//黑五累登 付费签到
        BlackFridayMojiHit(3027),//黑五暴击
        GroupPurchasing(3028), // 团购活动
        SuperCarnivalIndependent(3029),//独立跨服激战活动
        PopPanel(3030),//装饰宣传弹板
        ThreeKingdom(3031),//新的GVG-三国争霸-决战三角洲
        UpdateVersion(3032),//版本更新好礼活动
        CatchFish(3033),//捕鱼活动
        ActCollectionForNewUser(3034),//新手活动合集
        ConnectLineForActCollections(3035),//新手集合连线
        CumuLoginForActCollections(3036),//新手集合累登
        Build(3037), // 盖楼活动
        FourthAnniversaryAnnals(3038), // 四周年庆活动-年报
        FourthAnniversaryBP(3039), // 四周年庆活动-限定BP
        AnniversaryCake(3040), // 周年蛋糕活动
        Monopoly(3041), // 大富翁
        CollectHero(3042), // 特别行动
        MainCityBP(3043), // 城市等级BP
        WebPayBonus(3044),
        RoyalWar(3045), // 吃鸡游戏-铁血战场
        PopPanelSuit(3046),//装饰套装宣传弹板
        Community(3047),//社区活动
        EmergencyTraining(3048),// 紧急特训
        ExpireNotification(3049),// 过期提醒
        AccumulateWebPayment(3050),// 网页支付累充
        FifthAnniversaryBP(3051), // 五周年签到BP
        UraniumWishCard(3052), // 铀矿许愿卡
        HeroLottery(3053), // 副官转盘
        FifthAnniversaryGiveFlower(3054), // 五周年送花
        SurpriseBox(3055), // 惊喜宝箱
        CommonPopPanel(3056),
        SurvivalWar(3057), // 地格争夺战

        WebPoster(3058), // 网页海报
        UnrivaledMonthly(3059), // 割草月度活动
        SurpriseBoxNew(3060), // 网页支付新活动（每日任务）

        WebPaymentMonthly(3061), // 网页支付月度活动
        WebPaymentInvitation(3062), // 网页支付老带新

        WebPaymentLottery(3063), // 网页支付转盘活动
        WebPaymentPack(3064), // 网页支付礼包活动
        WebPaymentWelfareCenter(3065), // 网页支付福利中心
        DigTreasure(3066), // 挖宝活动
        WebPaymentCoupon(3067), // 网页支付优惠券
        CampaignFight(3075), // 荒原对决(阵营对抗)
        KaiDiNew(3100), // 新指挥官礼包-凯蒂(3日首充)
        ;

        static {
            IdEnum.check(ActivityType.class);
        }

        private final int id;

        ActivityType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return id;
        }

        public static ActivityType get(int id) {
            for (ActivityType ty : ActivityType.values()) {
                if (ty.id() == id) {
                    return ty;
                }
            }
            return null;
        }

        public static boolean isOpenServerActivity(ActivityType type) {
            switch (type) {
            case TextActivity:
            case activityMonster:
            case killMonsterExtra:
            case itemLotto:
            case accumulatePayment:
            case itemExchange:
            case ContinuePay:
            case SurveyQueAns:
            case luckyDraw:
            case Lottery10:
            case accumulatePaymentItem:
            case accumulateConsume:
            case RealmTask:
            case InCityWar:
            case OpenPowerImprove:
                return true;
            default:
                return false;
            }
        }
    }

    public enum ActivityLeftProcessValue implements GameEnum {
        HaveLeft(1),//活动有可参加次数，对于其他有多余剩余次数的部分可能数值是真实数目
        ActNoOpenOrNoExist(0), // 活动不存在或者没有开放
        Unsupport(-1), // 活动不支持剩余次数
        NoManager(-2), // 活动没有管理类
        SysError(-3), // 获取剩余活动参与次数出现了系统错误
        NoLeft(-5), // 活动已经不剩次数了
        ;

        static {
            IdEnum.check(ActivityLeftProcessValue.class);
        }

        private final int id;

        ActivityLeftProcessValue(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }

    }

    public enum BuildQueueType implements GameEnum {

        None(0), // 没有队列

        NormalQueue(1), // 普通队列

        GoldQueue(2) // 黄金队列

        ;

        static {
            IdEnum.check(BuildQueueType.class);
        }

        private final int id;

        BuildQueueType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }

    }

    public enum RankInfoType implements GameEnum {

        // 联盟排行榜
        AlliancePower(1), AllianceKillEnemy(2), AllianceTerritory(3),
        //联盟超级矿 联盟buff建筑
        AllianceSuperResource(4), AllianceBuffBuilding(5),
        // 联盟捐献排行榜
        AllianceDonateDaily(6), AllianceDonateWeek(7), AllianceDonateHistory(8),
        AllianceFlagRankHistory(9),

        AllianceFlagRankDaily(10),

        AllianceBossRank(11), // 联盟boss联盟排行榜
        AllianceBossUserRank(12), // 联盟boss用户排行榜
        AlliancePrayerDonate(13), // 祈愿牌捐献
        AllianceDailyBoss(14), //联盟日常boss联盟排行榜
        AlliancePeak(15),//
        AlliancePopularity(17),//联盟声望排行榜(客户端那边说16被占用了)


        // 玩家排行榜
        UserPower(21), UserKillEnemy(22),

        UserMajorCityLevel(23), // 玩家主城排行榜

        UserLevel(24), // 玩家等级排行榜
        UserMilitary(25), // 领主功勋榜
        HeroPower(26),//副官战力榜
        UserDecorate(27), // 装饰排行榜
        titanPower(28),//泰坦战力
        UserPopularity(29),//个人声望

        fighterPower(30),//飞行单位

        EndlessTDWeekRank(31), //无尽塔防每周的排行
//        heroSkin(32), // 副官皮肤排行


        // 活动排行榜
        CycleGroupActivityRank(100),
        WorldBossDamageRank(101),
        LuckyDrawActivityRank(102),
        SlaughterCarnivalActivityRank(103),
        AllianceTreasureRank(105), //联盟寻宝活动的贡献排行
        OpenPowerImproveRank(106), // 开服战力冲榜排行
        CatchFishRank(107),// 捕鱼排行榜
        RoyalWarRank(108),
        RoyalWarBattleField(109), // 吃鸡战场内排行榜
        SurvivalWarAlliRank(110), // 地格争夺战场内排行榜
        SurvivalWarUserRank(111), // 地格争夺战场内排行榜
        UnrivaledMonthly(112),
        ExpeditionWarPrepare(113), // 远征备战活动排行榜

        /* 星球榜 **/
        StarAlliancePower(1001), // 星球联盟战力榜
        StarUserPower(1002), // 星球领主战力榜
        StarAllianceKillEnemy(1003), // 星球联盟杀敌榜
        StarUserKillEnemy(1004), // 星球领主杀敌榜
        StarUserMajorCityLevel(1005), // 星球领主城堡榜
        StarUserLevel(1006),// 星球领主等级榜
        StarUserDecorate(1007), // 星球装饰排行榜
        StarUserPopularity(1008), // 星球玩家声望排行榜
        StarAlliancePopularity(1009), // 星球联盟声望排行榜
        /* 星球榜 **/
        ;
        static {
            IdEnum.check(RankInfoType.class);
        }

        private final int id;

        RankInfoType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }

        public static boolean isUserRank(RankInfoType rankType) {
            return rankType == RankInfoType.UserKillEnemy || rankType == RankInfoType.UserMajorCityLevel || rankType == RankInfoType.UserPower || rankType == RankInfoType.UserLevel
                    || rankType == RankInfoType.UserMilitary || rankType == RankInfoType.HeroPower || rankType == RankInfoType.OpenPowerImproveRank || rankType == RankInfoType.UserDecorate || rankType == RankInfoType.titanPower
                    || rankType == RankInfoType.fighterPower || rankType == RankInfoType.UserPopularity;
        }

        public static boolean isAllianceRank(RankInfoType rankType) {
            return rankType == RankInfoType.AllianceKillEnemy || rankType == RankInfoType.AlliancePower || rankType == RankInfoType.AllianceTerritory
                    || rankType == RankInfoType.AllianceSuperResource || rankType == RankInfoType.AllianceBuffBuilding
                    || rankType == RankInfoType.AllianceDailyBoss || rankType == RankInfoType.AlliancePopularity;
        }

        public static boolean isCycleGroupActivityRank(RankInfoType rankType) {
            return rankType == RankInfoType.CycleGroupActivityRank;
        }

        public static boolean isAllianceDonateRank(RankInfoType rankType) {
            return rankType == RankInfoType.AllianceDonateDaily || rankType == RankInfoType.AllianceDonateWeek || rankType == RankInfoType.AllianceDonateHistory;
        }

        public static boolean isAllianceFlagRank(RankInfoType rankType) {
            return rankType == RankInfoType.AllianceFlagRankHistory || rankType == RankInfoType.AllianceFlagRankDaily;
        }

        public static boolean isAlliancePrayerDonate(RankInfoType rankType) {
            return rankType == RankInfoType.AlliancePrayerDonate;
        }

        public static boolean isLuckyDrawActivity(RankInfoType rankType) {
            return rankType == RankInfoType.LuckyDrawActivityRank;
        }

        public static boolean isSlaughterCarnivalActivity(RankInfoType rankType) {
            return rankType == RankInfoType.SlaughterCarnivalActivityRank;
        }

        public static boolean isEndlessTDWeekRank(RankInfoType rankType) {
            return rankType == RankInfoType.EndlessTDWeekRank;
        }
    }

    public enum RankBoardRewardType implements GameEnum {
        StarBoard(1),
        WorldBoard(2),
        ;

        static {
            IdEnum.check(RankBoardRewardType.class);
        }

        private final int id;

        RankBoardRewardType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }
    }

    public enum StoreType implements GameEnum {

        AllianceStore(1), // 联盟商店,

        AllianceStoreItem(3), // 联盟商店-物品列表, 只有R4,R5才可以购买

        ;

        static {
            IdEnum.check(StoreType.class);
        }

        private final int id;

        StoreType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }

    }

    public enum BattleReportShareType implements GameEnum {

        BeingAttacked(1), AttackOther(2), SpyOther(3), SpyAlliBattle(7);

        static {
            IdEnum.check(BattleReportShareType.class);
        }

        private final int id;

        BattleReportShareType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }

    }

    public enum ViewChatType implements GameEnum {

        Message(1), // 联盟聊天

        Log(2), // 联盟日志

        Share(3), // 分享

        Ruins(5), // 远古遗迹

        AlliBattle(6), // 联盟跨服战

        AlliBattleSpy(7), // 联盟跨服战侦查

        JoinAlliance(8), // 加入联盟

        ShareAlliBattle(9), // 分享跨服战录像

        AlliSkill(10), // 联盟技能

        CrossKingdomWarMessage(11), // 跨服王战聊天

        CrossKingdomWarMessageShare(12), // 跨服王战分享

        SummonMonster(13), // 召唤联盟BOSS

        AllianceRedPacakage(14), // 联盟红包

        AllianceGetRedPacakage(15), // 领取联盟红包

        SharePosition(16), // 分享坐标
        DismissEnemyRally(17), // 目标飞城,集结解散
        Equip(18), // 分享装备
        NeedAlliShop(19), // 联盟商店
        RallyArtifactBoss(20), //集结神器怪物
        AlliBattleCommand(24), // 联盟跨服战
        CrossAlliBattle(25), // 巅峰跨服聊天
        ShareHero(27), // 分享英雄
        ShareCityWar(28), // 分享城内战斗

        AllianceMarchSpeedPacakage(29), // 联盟行军加速礼包

        AlliancGeteMarchSpeedPacakage(30), // 领取联盟行军加速礼包
        KingdomPresidentPackage(31),//总统红包

        AllianceMoveCityPacakage(32), // 联盟高级迁城礼包

        AlliancGetMoveCityPacakage(33), // 领取联盟高级迁城礼包
        AllianceBossNext(34), // 开启下一轮领地boss
        ShareCrossMine(35), // 分享铀矿争夺的矿点
        ShareTitan(36),//分享泰坦

        AllianceExpeditionGift(37), // 远征限定红包
        AllianceCarnivalGift(38), // 激战限定红包
        AllianceSpaceGift(39), // 时空限定红包
        AllianceLegendWarGift(40), // 无主之地限定红包
        AllianceChrisTreeGift(41), // 节日荣耀限定红包
        AllianceInCityGift(42), // 巨炮守卫战限定红包

        AllianceGetExpeditionGift(43), // 远征限定红包
        AllianceGetCarnivalGift(44), // 激战限定红包
        AllianceGetSpaceGift(45), // 时空限定红包
        AllianceGetLegendWarGift(46), // 无主之地限定红包
        AllianceGetChrisTreeGift(47), // 节日荣耀限定红包
        AllianceGetInCityGift(48), // 巨炮守卫战限定红包
        ShareTitanSkin(49),//分享泰坦皮肤


        EquipDetail(50), // 分享装备详细信息

        TeamRacing(51),//组队竞赛

        PvpRallyShare(52), // 联盟聊天分享的pvp集结信息
        powerAssessShare(53), // 战力评价的分享
        TeamRacingTeamShare(54), // 组队分享的队伍信息
        valleyWar(55),//勇者峡谷节点信息
        Emoji(56), // 表情


        AllianceValleyWarGift(57),
        AllianceGetValleyWarGift(58), // GVG红包
        AllianceValleyWarGift1(59),
        AllianceGetValleyWarGift1(60), // GVG红包1
        BigHitShare(61),//黄金暴击分享
        ShareValleyNodePos(62),//勇者峡谷节点信息
        TkWar(63),//海岛节点信息
        TkShareNodePos(64),//勇者峡谷节点信息
        AllianceTkWarGift(65),
        AllianceGetTkWarGift(66),
        AllianceTkWarGift2(67),
        AllianceGetTkWarGift2(68),
        DecorateDock(69),//分享码头
        DecorateBuilding(70),//分享装饰
        Fighter(71),//飞行单位
        AllianceRWGift(72), // 无主之地限定红包
        AllianceGetRWGift(73), // 无主之地限定红包

        GiveFlower(74), // 送花
        UraniumWishCard(75), // 铀矿许愿卡
        SurvivalWar(76), // 地格争夺战
        SurvivalWarCommand(77),//地格争夺战指挥
        SurvivalWarReplay(78),
        SurvivalWarInspire(79),//地格争夺鼓舞
        SurvivalWarSpy(80),//地格争夺侦察
        ShareSurvivalNodePos(81),//地格节点信息
        UnrivaledMonthly(82), //割草月度活动
        AllianceSWGift(83), // 地格 极地远征 限定红包 发红包
        AllianceGetSWGift(84), // 地格 极地远征 限定红包 收红包
        SurvivalWarUseItem1(85),//地格争夺使用强化道具给自己盟发聊天
        SurvivalWarUseItem2(86),//地格争夺被敌方使用强化道具给自己盟发聊天
        UnrivaledMonthlyGift(87), // 割草红包
        UnrivaledMonthlyGetGift(88), // 割草收红包
        ExpeditionWarPrepareUseSkill(89), // 远征备战使用技能
        ;

        static {
            IdEnum.check(ViewChatType.class);
        }

        private final int id;

        ViewChatType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }

    }

    public enum SpyResult implements GameEnum {

        Success(1), Battle(2), Fog(3), Protect(4), EnemyLeave(5), NodeEmpty(6);

        private final int id;

        SpyResult(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }
    }

    /**
     * 头像状态
     */
    public enum IconStatus implements GameEnum {

        /**
         * 待审核, 上传成功
         */
        WaittingApprove(1),

        /**
         * 审核成功
         */
        ApproveSuccess(2),

        /**
         * 审核失败
         */
        ApproveFailed(3),

        ;

        private final int id;

        IconStatus(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }

    }

    public enum PaymentType implements GameEnum {
        mojo(0), pack(1), monthcard(2), fund(3), custom(4), weekcard(5), fadeCard(9),
        battlePass(32), newBattlePass(33),
        handOfMidas1(42), handOfMidas2(43), vn_upay_mojo(44), blackFridayCumuLogin(45), blackFridayBigHit(46),  valleyWar(47),threeKingdomWar(48), tkHuntTreasure(49),
        aozCoin(50), cumuLoginForNu(51), stWarHospital(52), mainCityBP(53), buildActivity(56), allianceBounty(58), titanActive(59),
        collectHero(60), luckyDraw(61), unrivaledTalent(62), groupPurchasingAlliance(66), groupPurchasingServer(67),uraniumcard(68), royalWar(69),
        emergencyTraining(70),survivalWar(71), unrivaledMonthly(72), webPayPack(73), expeditionPrepare(78),
        webPay(80), uraniumWishCard(81), heroLottery(82), fifthAnniversaryBp(83), fourthAnniversaryBP(85), catchFishFood(86), catchFish(87), newLotteryTicket(88), monopoly(89), fifthAnniversaryGiveFlower(90), Dr_BuLangPack(91),
        TreasureDiggingGame(92), FightBossAct_Pay(94), FightBossAct_BoxPay(95), DigOresGift(96), DigOresBp(97),
        risingSunStore(99), aozCoinEx(100), actSheep(101), AUBp1(102), AUBp2(103), HeroBonds(104), HurrOpBP(105), HurrOpLottery(106),
        worldDuelPay(107), worldDuelBPPay(108), AllianceDuelPay(109), ClaimAllWeekCard(110), RedPacket(111), CollectionCard(112), blindBoxCoin(113), redEnvelope(114),
        MagicWorkBP(115), leagueWar(116), leagueWarBp(117), inCityWar(118), OneWeekSignIn(120), campaignFight(121),
        soloFight(126), soloFightBp(127), matchWar(128), matchWarBp(129),
        MonthPayRetro(130), MonthPayPack(131), ShootTarget(132), KaiDiNew(133), TitanPlan(134),
        towerDefenceArenaItem(135), towerDefenceArenaBP(136), DoubleBp(137),
        pinballPay(141), pinballBPPay(142), collectionLimitGift(143)
        ;
        /** Client PaySuccessType.UnchartedTalent(62) alias mapped to unrivaledTalent(62) without duplicating IdEnum id=62. */
        public static final PaymentType UnchartedTalent = unrivaledTalent;
        int id;

        PaymentType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return id;
        }

        public static PaymentType getPaymentTypeById(int id) {
            for (PaymentType pt : PaymentType.values()) {
                if (id == pt.id) {
                    return pt;
                }
            }
            return null;
        }
    }

    public enum ActivityStatus implements GameEnum {

        Invalid(0), Valid(1);

        private final int id;

        ActivityStatus(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }

    }

    /**
     * 活动处理类型
     */
    public enum CycleGroupActivityTaskType implements GameEnum {

        KillSolider(1100),

        ProduceSolider(1101),

        CollectResource(1102),

        EnhancePower(1103),

        killMonster(1104),

        ;

        static {
            IdEnum.check(CycleGroupActivityTaskType.class);
        }

        private final int id;

        CycleGroupActivityTaskType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return id;
        }

        public static CycleGroupActivityTaskType get(int id) {
            for (CycleGroupActivityTaskType ty : CycleGroupActivityTaskType.values()) {
                if (ty.id() == id) {
                    return ty;
                }
            }
            return null;
        }
    }

    public enum TickerNoticeType implements GameEnum {
        Maintain(1), // 维护
        System(2), // 系统运营通知
        ResourceOpen(3), // 开放资源点
        KillMonster(4), // 杀怪
        ActiviceStart(5), // 活动通知
        Kingdom(6), // 攻占王城
        ServerMerge(7), // 合服
        ActiviceEnd(8), // 活动通知
        MonsterOpen(9), // 杀怪
        KingdomWarPrepare(10), // 王冠争夺战将于xx小时后开启，请各位领主做好准备
        KingdomWarStart(11), // 王冠争夺战已经打响，谁将获得王冠，问鼎国王宝座
        KingdomWarFinishCrownFight(12), // 经过激烈的战斗，联盟$name获得了尊贵的王冠
        KingdomWarStartCrownGuard(13), // 王冠守护战打响，联盟$name开始守护王冠
        KingdomWarChangeCrownOwner(14), // 联盟$name的主殿被摧毁，王冠被联盟$1获得
        KingdomWarNewKing(15), // 恭喜$playername成为了新的国王
        KingdomWarChangeKingdomName(16), // 国王$playername将王国名修改为“XXXX”
        KingdomWarChangeFlag(17), // 国王$playername修改了联盟旗帜
        KingdomResourceChange(18), // 资源变化
        KingdomOfficerGood(20), // 好官员
        KingdomOfficerBad(21), // 坏官员
        ChampionStart(22), // 第$0季的联盟争霸赛已经开启，请各位满足条件的盟主/副盟主前往活动中心进行报名!
        ChampionMatch(23), // 联盟争霸赛的$0即将展开，快去为你支持的队伍加油助威吧！
        ChampionEnd(24), // 第$0季联盟争霸赛圆满结束，恭喜$1最终获得了比赛的冠军，成为最强联盟！
        CkWarStart(25), // 远征开始前通知
        LabaGemAward(26), // 拉霸宝石大奖
        STWarStart(27), // 时空之战开始前的通知
        MaxWish(28), // 许愿池最大奖励
        TickerItem(29), // 跑马灯道具
        ViceCityWarPrepare(30), // 城市争夺战将于xx小时后开启，请各位领主做好准备
        ViceCityWarStart(31), // 城市争夺战开始
        ViceCityWarEnd(32),     //城市争夺战结束
        ViceCitySetChief(33),     //城市任命总督
        WorldBossDamageRank(34), //世界boss最高伤害广播
        WorldBossTopOneChange(35), //世界boss伤害排名最高的人变化
        LuckyDrawActivity(36), //大转盘抽奖活动通知
        STWarFinish(37), //时空之战结束前的通知

        LegendWarWin(38), // 蛮荒大陆连胜
        LegendWarStart(39), // 蛮荒大陆开启
        LegendWarEnd(40), // 蛮荒大陆开启
        LegendWarFight(41), // 蛮荒大陆战斗中

        EWBuffChange(43), // 新远征buff建筑易主
        EWBet(44), // 新远征投票
        EWPrepareStart(45), // 王国远征第$0场战斗将在15分钟后开始，请集结部队做好准备，我们将在未知的大陆迎战来自其他王国的领主
        EWFight5(46), // 各位领主，战斗即将全面打响，为了王国荣誉，进攻！
        EWFight10(47), // 各位领主，争夺最高荣誉的时刻即将来临！
        EWWillEnd(48), // 开战120分钟
        EWStart(49), // 战斗开始
        EWMineRefresh(50), // 远征小据点刷新
        EWPrepareUseSkill(51), // 远征使用备战技能


        DecorateChrisTree(61), // 恭喜领主$0在活动中使用物品$1，获得了$2！
        AllianceTreasureTopReward(62), // 恭喜xx联盟在联盟寻宝活动中得到顶级大奖
        InCityWarTicker(63),//城内战玩家广播
        DungeonExplorerBroadcast(64),//地牢探索广播
        AllianceBossFinalWave(65), //丧尸暴动击败最后一波怪物
        NewLotteryBigReward(66), // 新转盘活动中了大奖
        SuperCarnivalWarWillEnd(67), // 领主大人，活动即将结束，在倒计时结束后发生或结束的战斗，系统将按正常战斗处理，为避免不必要的损失，请谨慎出兵！
        TeamRacingCatch(68),//抽到赛车广播
        TeamRacingPrepar(69),//竞赛提示广播

        ValleyWarScore(70),
        ValleyWarSkill(71),

        GroupPurchasingUser(72),
        GroupPurchasingAlliance(73),
        GroupPurchasingServer(74),

        TeamRacingActivityNotice(75),//组队活动面板广播

        TkStart(76), // 海盗争霸活动开启
        TkScore(77),
        TkWarKill(78),

        BuildActRank(79), // 盖楼活动排行榜前3
        ValleyWarStart(80), // 勇者峡谷活动开启

        RWStart(81),
        RWFight(82),
        RWEnd(83),

        SWPreFight(84), // 地块活动 还有5分钟开始
        SWFight(85), // 地块活动 战斗开始
        SWWillFinish(86), // 即将结束
        
        GiveFlower(90),
        
        SWUserScoreFirst(91),//玩家首次达到第一
        SWUserScoreFirst5Min(92),//玩家首次在个人排行第一保持5分钟
        SWAlliScoreFirst(93),//联盟首次成为联盟积分第一名
        SWAlliScoreFirst5Min(94),//联盟首次在联盟积分第一名的位置上保持5分钟
        SWAlliFirstOccupyNode(95),//联盟首次占领lv等级的节点
        SWBigBattleAttackWin(96),//大规模战斗进攻胜利
        SWBigBattleDefendWin(97),//大规模战斗防守胜利
        ;

        static {
            IdEnum.check(TickerNoticeType.class);
        }

        private final int id;

        TickerNoticeType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }

    }

    public enum KingdomWarStatus implements GameEnum {
        waitingFirst(0), // 跨服王战:未开始
        crownFight(1), // 跨服王战:战斗中
        // crownMarching(2), // 跨服王战:状态不存在
        // crownGuard(3), // 跨服王战:状态不存在
        waitingNext(4), // 跨服王战:战斗结束 等待下一次

        ;
        private final int id;

        @Override
        public int id() {
            return id;
        }

        KingdomWarStatus(int id) {
            this.id = id;
        }
    }

    public enum ViceCityWarStatus implements GameEnum {
        waitingFirst(0), // 城市争夺:未开始
        Fighting(1),    //正在争夺
        waitingNext(2), // 城市争夺:战斗结束
        ;
        private final int id;

        @Override
        public int id() {
            return id;
        }

        ViceCityWarStatus(int id) {
            this.id = id;
        }
    }

    public enum BanUserOperationType implements GameEnum {

        unban(-1), banuser(0), banchat(1);

        static {
            IdEnum.check(BanUserOperationType.class);
        }

        private final int id;

        BanUserOperationType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }
    }

    public enum SkillStatus implements GameEnum {

        unlearned(0), // 尚未开启

        learned(1), // 已经开启, 但是未使用

        inBuff(2), // 技能生效中

        inCD(3), // 技能CD中

        ;

        static {
            IdEnum.check(SkillStatus.class);
        }

        private final int id;

        SkillStatus(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }
    }

    public enum AllianceRelationOperationType implements GameEnum {

        ingoreAll(0), apply(1), allowApply(2), rejectApply(3), rejectAll(4), abort(5);

        static {
            IdEnum.check(AllianceRelationOperationType.class);
        }

        private final int id;

        AllianceRelationOperationType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return id;
        }
    }

    public enum BanChatType implements GameEnum {

        none(-1),
        All(0), // 全部禁言

        AllianceChat(1), // 联盟聊天禁言

        Mail(2), // 邮件禁言

        Topic(3), // 世界聊天禁言

        ExpeditionWar(4), // 远征聊天禁言
        ;

        static {
            IdEnum.check(BanChatType.class);
        }

        private final int id;

        BanChatType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }
    }

    public enum AllianceBossCloseType implements GameEnum {
        failed_close(0), // 战败关闭
        pass_all(1), // 通关关闭
        main_city_destroy(2), // 主殿销毁关闭
        ;

        static {
            IdEnum.check(AllianceBossCloseType.class);
        }

        private final int id;

        @Override
        public int id() {
            return id;
        }

        AllianceBossCloseType(int id) {
            this.id = id;

        }

    }

    public enum AllianceBossStateType implements GameEnum {
        not_open(0), // 没有开启
        open(1), // 开启
        complete(2), // 活动已经完成(被打败)
        can_not_fight(3), // 触发了强制关闭boss战的时间(主殿被烧毁)
        ;

        static {
            IdEnum.check(AllianceBossStateType.class);
        }

        private final int id;

        @Override
        public int id() {
            return id;
        }

        AllianceBossStateType(int id) {
            this.id = id;
        }
    }

    public enum AllianceBossNpcState implements GameEnum {
        incage(0), // 没有初始化到地图上
        killed(1), //
        alive(2), // 在地图上活着
        ;

        static {
            IdEnum.check(AllianceBossNpcState.class);
        }

        private final int id;

        AllianceBossNpcState(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return id;
        }

    }

    /**
     * 国家旗帜
     */
    public enum GameCountryFlag implements GameEnum {
        CN(1), // 中国
        TW(2), // 台湾
        US(3), // 美国
        HK(4), // 香港
        JP(5), // 日本
        KR(6), // 韩国
        SA(7), // 沙特阿拉伯, Saudi Arabia, ARABIC
        DE(8), // 德国, GERMAN
        NL(9), // 荷兰, Netherlands, DUTCH
        FR(10), // 法国, France, FRENCH
        ES(11), // 西班牙, Spain, SPANISH
        PT(12), // 葡萄牙, Portugal , PORTUGUESE
        RU(13), // 俄罗斯, Russia , RUSSIAN
        ID(14), // 印度尼西亚, INDONESIAN
        TH(15), // 泰国, Thailand, THAI
        GB(16), // 英国, United Kingdom
        BR(17), // 巴西,Brazil
        AU(18), // 澳大利亚,Australia
        PL(19), // 波兰,Poland
        DK(20), // 丹麦,Denmark
        CA(21), // 加拿大,Canada
        CH(22), // 瑞士,Switzerland
        IT(23), // 意大利,Italy
        AE(24), // 阿拉伯联合酋长国, United Arab Emirates
        FI(25), // 芬兰, Finland
        NO(26), // 挪威,Norway
        AT(27), // 奥地利,Austria
        BE(28), // 比利时,Belgium
        SE(29), // 瑞典,Sweden
        SK(30), // 斯洛伐克,Slovakia
        GR(31), // 希腊,Greece
        SG(32), // 新加坡,Singapore
        PH(33), // 菲律宾
        NZ(34), // 新西兰
        TR(35), // 土耳其
        RO(36), // 罗马尼亚
        MY(37), // 马来西亚
        IL(38), // 以色列
        VN(39), // 越南
        UY(40), // 乌拉圭
        UA(41), // 乌克兰
        CZ(42), // 捷克
        CL(43), // 智利
        IE(44), // 爱尔兰
        UN(45), // 联合国
        QR(46), // 卡塔尔
        ;

        static {
            IdEnum.check(GameCountryFlag.class);
        }

        private final int id;

        GameCountryFlag(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }

    }

    public enum DrawType implements GameEnum {
        Boom(0), // 炸弹
        Lucky(1), // 幸运
        FreeDivine(2), // 免费占卜
        CostDivine(3), // 付费占卜
        ;

        static {
            IdEnum.check(DrawType.class);
        }

        private final int id;

        DrawType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }

    }

    public enum ItemViewType implements GameEnum {
        None(0), //
        exchange(1), // 兑换
        lottery(2), // 抽奖
        oldPackage(3), // 过期
        invalidPackage(4), //
        unknownItem(5), //
        turntable(6), // 转盘
        Laba(7), // 许愿活动
        consume(8),
        LuckyDrawActivity(9), //转盘抽奖活动
        Lottery10(10), // 小转盘
        feedBox(11), // 培养宝箱

        ecorateChrisTree(17),//组合活动
        InCityWar(18), //城内战活动
        AllianceTreasure(19), // 联盟寻宝
        TeamRacing(20),//组队付费
        ValleyWar(21), // GVG
        GroupPurchasing(22), // 团购活动
        ThreeKingdomWar(23),//三国争霸
        CatchFishFood(24),//捕鱼活动饵料
        BuildActivity(25),// 盖楼活动
        Monopoly(26),

        GiveFlower(27),
        UnrivaledMonthly(28),
        DigTreasure(29),
        ;

        static {
            IdEnum.check(ItemViewType.class);
        }

        private final int id;

        ItemViewType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return id;
        }

    }

    public enum CrossWarStatus implements GameEnum {

        waiting(0), fight(1), finish(2), settlement(3), exception(4);

        static {
            IdEnum.check(CrossWarStatus.class);
        }

        private final int id;

        CrossWarStatus(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return id;
        }
    }

    public enum CrossWarResultType implements GameEnum {

        AttackWinHeadquarters(1), DefendWinHeadquarters(2),

        AttackMoreTower(3), DefendTower(4),

        SameTowerAttackLose(5), SameTowerDefendWin(6);

        static {
            IdEnum.check(CrossWarResultType.class);
        }

        private final int id;

        CrossWarResultType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return id;
        }

    }

    public enum UpdateAlliBattleAction implements GameEnum {
        AddTroop(1), // {troop = troop, id = node.id,}
        RemoveTroop(2), // {id = node.id, tid = troop.id}
        StartBattle(3), // {id = node.id, bid = node.bid, sin = selfInBattle}
        EndBattle(4), // {id = node.id, troops = troops, sin = selfInBattle,brs
        // = battleReports}
        AddMarch(5), // march
        RemoveMarch(6), // {id = march.id}
        UpdateMarch(7), // march
        GameOver(8), // {aid = win aid, ty = 0/1/2}, 0: 攻破对方大本营; 1: time out,
        // 占领据点多获胜; 2: time out, 据点一样多，守方胜
        ShowBuff(9), // 显示buff
        HideBuff(10), // 隐藏bufff
        PlayerDead(11), // 玩家挂求了{id=node.id,losers=deadusers, dt=类型}
        AddBuff(12), // 玩家获得了buff{id=node.id,user=user,ty=buff类型,va=buff数值}
        JoinBattle(13), // 玩家加入战斗{id = node.id, bid = node.bid}
        SpeedUpMarch(14),// 行军加速
        ;

        static {
            IdEnum.check(UpdateAlliBattleAction.class);
        }

        private final int id;

        UpdateAlliBattleAction(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return id;
        }

    }

    public enum AllianceWarWinType implements GameEnum {
        completeWin(0), // {troop = troop, id = node.id,}
        timeoutDraw(2), // {id = node.id, tid = troop.id}
        timeoutWin(1), // {id = node.id, bid = node.bid, sin = selfInBattle}
        ;

        static {
            IdEnum.check(AllianceWarWinType.class);
        }

        private final int id;

        AllianceWarWinType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return id;
        }

    }

    public enum AllianceBattleRequestOrderType implements GameEnum {
        gameServerComplete(0), // gameServer完成
        alliBattleConfirm(1), // 盟战服确认
        gameServerConfirm(2), // gameServer确认
        ;

        static {
            IdEnum.check(AllianceBattleRequestOrderType.class);
        }

        private final int id;

        AllianceBattleRequestOrderType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return id;
        }

    }

    public enum SimWhiteUserType implements GameEnum {
        all(0), android(1), ios(2);

        static {
            IdEnum.check(SimWhiteUserType.class);
        }

        private final int id;

        SimWhiteUserType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }
    }

    public enum GmWhiteUserType implements GameEnum {

        chat(0), moveCity(1);

        static {
            IdEnum.check(GmWhiteUserType.class);
        }

        private final int id;

        GmWhiteUserType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }
    }

    public enum AlliBattleCostStatus implements GameEnum {

        cost(0), success(1), failed(2),
        ;

        static {
            IdEnum.check(AlliBattleCostStatus.class);
        }

        private final int id;

        AlliBattleCostStatus(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }

    }

    public enum AllianceRaidStatus implements GameEnum {

        waiting(0), fight(1), finish(2), exception(4);

        static {
            IdEnum.check(AllianceRaidStatus.class);
        }

        private final int id;

        AllianceRaidStatus(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return id;
        }
    }

    public enum BattleFieldTroopType implements GameEnum {
        user(0), //
        pve_npc(2), // 联盟副本的npc

        ;

        private final int id;

        @Override
        public int id() {
            return id;
        }

        BattleFieldTroopType(int id) {
            this.id = id;
        }

    }

    public enum BattleFieldPlayerDeadType implements GameEnum {
        Battle(1), // 战死
        Bomb(2), // 炸死

        ;

        private final int id;

        @Override
        public int id() {
            return id;
        }

        BattleFieldPlayerDeadType(int id) {
            this.id = id;
        }
    }

    public enum BattleFieldBuffType implements GameEnum {
        Hp(1), // 加血，减血
        Attack(2), // 加攻击，减攻击
        RandomGood(7), // 正向随机
        RandomBad(8), // 负向随机
        Random(9), // 随机
        Bomb(10), // 炸弹（全部阵亡）
        NPCEnemyAuto(11), // 敌方npc部队（实际上是该节点的地方出兵规则，不用向客户端传buff）
        Tranfer(12);// 传送门

        private final int id;

        @Override
        public int id() {
            return id;
        }

        BattleFieldBuffType(int id) {
            this.id = id;
        }
    }

    public enum AlliRaidNpcAiType implements GameEnum {
        none(0), // 不动

        shortest_path(1), // 最短路径

        random(2), // 随机路径

        ;

        static {
            IdEnum.check(AlliRaidNpcAiType.class);
        }

        private final int id;

        AlliRaidNpcAiType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return id;
        }
    }

    public enum AlliBattleSyncType implements GameEnum {

        battle(0), // 跨服战

        raid(1), // 联盟副本

        None(1000), // 没有参加跨服战，联盟副本

        ;

        static {
            IdEnum.check(AlliBattleSyncType.class);
        }

        private final int id;

        AlliBattleSyncType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return id;
        }
    }

    public enum NpcConfType implements GameEnum {

        DefaultType(1), // 默认类型1,如果是NPC4, 表示集结

        challenge(2), // 如果是NPC4,表示王者挑战

        ;

        static {
            IdEnum.check(NpcConfType.class);
        }

        private final int id;

        NpcConfType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return id;
        }
    }

    public enum AlliRaceWarStatus implements GameEnum {

        Apply(1), // 报名参加,更换队伍

        Fight32(3), // 选出32强，确定16强战斗顺序

        Prepare16(4), // 投注,更换队伍
        Fight16(5), // 选出16强，确定8强战斗顺序

        Prepare8(6), // 投注,更换队伍
        Fight8(7), // 选出8强，确定4强战斗顺序

        Prepare4(8), // 投注,更换队伍
        Fight4(9), // 选出4强，确定2强战斗顺序

        Prepare2(10), // 投注,更换队伍
        Fight2(11), // 选出2强，确定1强战斗顺序

        Prepare1(12), // 投注,更换队伍
        Fight1(13), // 确定冠军

        Finished(14), // 结束

        Cancel(15), // 取消
        ;

        private final int id;

        AlliRaceWarStatus(final int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }

    }

    public enum ChampionStatus implements GameEnum {

        champion_statu_0(0), // 活动开始前预览
        champion_statu_1(1), // 顶尖联盟之间实力与智慧的对决，赶快来报名参加吧。
        champion_statu_2(2), // 预选赛正在进行中,等待32强联盟的诞生
        champion_statu_3(3), // 分组赛正在进行中,等待16强联盟的诞生,参与押注赢取海量宝石！
        champion_statu_4(4), // 分组赛正在进行中,等待8强联盟的诞生,参与押注赢取海量宝石！
        champion_statu_5(5), // 分组赛正在进行中,等待4强联盟的诞生,参与押注赢取海量宝石！
        champion_statu_6(6), // 半决赛正在进行中,等待2强联盟的诞生,参与押注赢取海量宝石！
        champion_statu_7(7), // 决赛正在进行中,最强联盟即将诞生,参与押注赢取海量宝石！
        champion_statu_8(8), // 恭喜 $0 联盟成为最强联盟

        ;

        private final int id;

        ChampionStatus(final int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }

    }

    public enum AlliVsFight implements GameEnum {

        wait(0), fight(1), finish(2), bet(3), next(4);

        private final int id;

        AlliVsFight(final int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }

    }

    public enum AlliVsBetStatus implements GameEnum {

        wait(0), cancel(1), win(4), lose(5);

        private final int id;

        AlliVsBetStatus(final int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }

    }

    public enum AlliVsRoundLoop implements GameEnum {

        first(1), second(2), third(3);

        private final int id;

        AlliVsRoundLoop(final int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }

    }

    public enum AllianceSkillStatus implements GameEnum {
        idle(0), // 空闲
        active(1), // 激活
        cd(2), // cd
        ;

        static {
            IdEnum.check(AllianceSkillStatus.class);
        }

        private final int id;

        AllianceSkillStatus(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }
    }

    public enum AllianceSkillType implements GameEnum {

        active(1), // 主动
        reactive(2), // 被动
        ;

        static {
            IdEnum.check(AllianceSkillType.class);
        }

        private final int id;

        AllianceSkillType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }
    }

    public enum RandomTaskType implements GameEnum {

        collectionFood(117440532), // 采集粮食
        collectionOil(117440529), // 采集木材
        collectionIron(117440533), // 采集铁矿
        collectionRareEarth(117440534), // 采集稀土
        recruitInfantry(117440525), // 招募步兵
        recruitCavalry(117440526), // 招募骑兵
        recruitArcher(117440527), // 招募弓兵
        //        recruitMage(117440528), // 招募法师
        plunder(117440562), // 掠夺
        killSoldier(117440520), // 杀敌
        power(117440563), // 累计提升战力
        exploreRuins(117440564), // 探索遗迹次数
        synthesis(117440565), // 合成材料
        luckDraw(117440567), // 完成5次幸运抽奖
        productionFoodDouble(117440556), // 产量翻倍
        productionOilDouble(117440557), // 产量翻倍
        productionIronDouble(117440558), // 产量翻倍
        productionRareEarthDouble(117440559), // 产量翻倍
        sellInSeaShop(117440568), // 在海外商人处出售
        buyInSeaShop(117440569), // 在海外商人处购买
        attackNpcWin(117440517), // 攻击NPC胜利
        attackCityWin(117440519), // 攻击玩家主城胜利
        ;

        static {
            IdEnum.check(RandomTaskType.class);
        }

        private final int id;

        RandomTaskType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }
    }

    public enum RandomTaskStatus implements GameEnum {
        wait(-1), // 等待
        unfinished(0), // 未完成
        finished(1), // 完成
        reward(2);// G'lo

        static {
            IdEnum.check(RandomTaskStatus.class);
        }

        private final int id;

        RandomTaskStatus(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }
    }

    public enum CrossKingdomWarDisplayType implements GameEnum {

        declare(1), // 宣战期
        prepare(2), // 战斗准备
        fight(3), // 战斗中
        normal(4), // 常规
        truce(5), // 休战期

        ;

        static {
            IdEnum.check(CrossKingdomWarDisplayType.class);
        }

        private final int id;

        CrossKingdomWarDisplayType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }
    }

    public enum AlliTaskType implements GameEnum {
        donate(1), alliCity(2), killZombie(3);

        static {
            IdEnum.check(AlliTaskType.class);
        }

        private final int id;

        AlliTaskType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }
    }

    public enum AllianceTaskType implements GameEnum {
        allianceCityLv(117440636),
        createFlag(117440637),
        superResource(117440638),
        DonateScore(117440572), // 联盟成员捐献获得联盟总积分;
        HelpReq(117440588),// 联盟成员帮助次数
        KillMonster(117440577),// 联盟累计击杀怪物数量
        RemAttack(117440639); //集结废墟探索;

        static {
            IdEnum.check(AllianceTaskType.class);
        }

        private final int id;

        AllianceTaskType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }
    }

    public enum PetStatus implements GameEnum {

        dormant(0), incubate(1), active(2);

        static {
            IdEnum.check(PetStatus.class);
        }

        private final int id;

        PetStatus(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }
    }

    public enum PetSkillType implements GameEnum {

        active(1), passive(2);

        static {
            IdEnum.check(PetSkillType.class);
        }

        private final int id;

        PetSkillType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }
    }

    public enum TitanSkillType implements GameEnum {

        active(1), passive(2);

        static {
            IdEnum.check(TitanSkillType.class);
        }

        private final int id;

        TitanSkillType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }
    }

    public enum CrossKingdomWarResult implements GameEnum {

        Waitting(0),

        AtkWin(1), // 占领防守方

        DefWin(2), // 进攻方积分最高的获胜，防守方积分最高的获胜

        ;

        private final int id;

        CrossKingdomWarResult(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }

    }

    public enum OpenServerActType implements GameEnum {

        CityLevel(201326710),

        DefeatMonstersandRuins(201326711),

        TopUpAndGiftpacks(201326712),

        ActivateVIPAndMonthlyCard(201326713),

        GatherResource(201326714),

        AllianceHelpAndDonation(201326715),

        Hero(201326716),

        ;

        private final int id;

        OpenServerActType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }

    }

    public enum OpenServerStarType implements GameEnum {

        One(1),

        Two(2),

        Three(3),

        ;

        private final int id;

        OpenServerStarType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }

    }

    public enum SpaceWarStatus implements GameEnum {

        Waitting(0),

        Fight(1),

        Finish(2),

        ;

        private final int id;

        SpaceWarStatus(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }

    }

    public enum SpaceWarResult implements GameEnum {

        Waitting(0),

        AtkWin(1),

        DefWin(2),

        ;

        private final int id;

        SpaceWarResult(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }

    }

    public enum SpaceWarNoticeType implements GameEnum {

        Declare(0),

        Remind(1),

        RelamRank(2), // 王国排名

        UserRank(3), // 个人排名

        AlliRank(4), // 联盟排名

        RevengeTip(5), // 复仇提醒

        RevengeAttack(6), // 复仇申请方

        RevengeDefend(7), // 复仇防守方

        FreeTicket(8), // 免费高迁        
        ;

        private final int id;

        SpaceWarNoticeType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }

    }

    public enum STWarDisplayType implements GameEnum {

        /**
         * 等待期 上次活动结束----活动开启当周的周五0:00 活动之间的间歇期
         */
        Waitting(0),

        /**
         * 准备期 活动开启当周的周五0:00到周日0:00 服务器匹配并向玩家进行展示
         */
        Prepare(1),

        /**
         * 活动开启 活动开启当周的周日0:00---周一0:00 玩家传送到对方服务器进行战斗等玩法
         */
        Fight(2),

        /**
         * 复仇阶段
         */
        Revenge(3),

        /**
         * 战斗已经完成，处于战斗后查看阶段
         */
        Finish(4),

        ;

        private final int id;

        STWarDisplayType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }

    }

    public enum UserPromoteActiveTaskType implements GameEnum {
        power(1), // 提升自升战力获得积分
        killPower(2), // 消灭敌方战力获得积分
        syntheticMaterial(3), // 合成材料获得积分
        AllianceRaid(4), // 参加联盟副本获得积分
        alliancewar(5), // 参加巅峰战役获得积分
        buyMojo(6), // 充值钻石获得积分
        payMojo(7), // 消耗钻石获得积分
        remKill(8), // 剿灭叛军获得积分
        allianceDonate(9), // 联盟捐献获得积分
        allianceSkillDonate(10), // 神庙捐献获得积分
        ruins(11), // 参与遗迹获得积分
        ;

        static {
            IdEnum.check(UserPromoteActiveTaskType.class);
        }

        private final int id;

        UserPromoteActiveTaskType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }
    }

    public enum PveBoxStatus implements GameEnum {
        Wait(1), // 未开启
        Fight(2), // 正在进行
        Finish(3), // 已完成
        ;

        static {
            IdEnum.check(PveBoxStatus.class);
        }

        private final int id;

        PveBoxStatus(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }
    }

    public enum AllianceOfficer implements GameEnum {

        none(0),
        Command(167772162),//指挥官
        Diplomacy(167772163), // 外交
        Plan(167772164), // 规划
        Recruit(167772165);

        static {
            IdEnum.check(AllianceOfficer.class);
        }

        private final int id;

        AllianceOfficer(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }
    }

    public enum IdentityStatus implements GameEnum {

        none(0),
        agePass(167772162),//年龄大于18岁
        ageNoPass(167772163),// 年龄小于18岁
        ;

        static {
            IdEnum.check(IdentityStatus.class);
        }

        private final int id;

        IdentityStatus(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }
    }

    public enum HeroType implements GameEnum {
        governor(1), strategy(2), fight(3), training(4);

        static {
            IdEnum.check(HeroType.class);
        }

        private final int id;

        HeroType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }
    }

    // 英雄\副官的星级
    public enum HeroStar implements GameEnum {

        LV_1(1),
        LV_2(2),
        LV_3(3),
        LV_4(4),
        LV_5(5),
        LV_6(6)
        ;
        static {
            IdEnum.check(HeroStar.class);
        }

        private final int id;

        HeroStar(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }
    }

    public enum HeroSuperAttriTag implements GameEnum {
        // 英雄超凡属性的品质(rank)
        // rank:3
        T0(0),
        // rank:4
        T1_A(1),
        T2_AA(2),
        // rank:5
        T3_S(3),
        T4_SS(4),
        T5_SSS(5),
        ;

        static {
            IdEnum.check(HeroSuperAttriTag.class);
        }

        private final int id;

        HeroSuperAttriTag(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }
    }

    public enum MapBlockType implements GameEnum {
        eEmpty(0), eDeco(1), eRoad(2), eBlock(3);

        static {
            IdEnum.check(MapBlockType.class);
        }

        private final int id;

        MapBlockType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }
    }


    public enum StageTaskType implements GameEnum {

        UpgradeBuilding(117440514), // 升级建筑 v1为建筑GID, v2为建筑最大等级
        HaveBuilding(117440515), // 拥有某建筑数量 v1为建筑物GID，v2为该建筑物数量
        RecruitSoldier(117440522), // 累计招募士兵 v1无意义, v2为新增士兵数量,需累加
        AttackCityWin(117440519), // 攻克其他玩家城市次数 v1无意义, v2为当前攻克其他玩家城市数目，需累加
        ActiveUserTech(117440607), // 增强实力：激活任何$0个角色技能
        ActiveAcademyTech(117440615), // 增强实力：激活任何$0个学院科技
        JoinAlliance(117440609), // 结交盟友：加入联盟
        AllianceHelp(117440614), // 帮组您的盟友$0次
        RallyRunis(117440618), // 遗迹探险：完成$0波遗迹探险
        RecruitSpecifySolider(117440521), // 招募指定士兵 v1为招募士兵的GID,v2为招募的该类型士兵人口,累加
        KillSpecifyLevelCountMonster(117440604), // 击杀10个LV.3的怪物


        Power(117440523), // 战力达到X
        TotalRecruitInfantry(117440525), // 勇士营地招募   ---
        TotalRecruitCavalry(117440526), //机械工厂招募 -------
        TotalRecruitArcher(117440527), // 科技车间招募-------
        OilProduction(117440530), // 石油产量达到X
        FoodProduction(117440531), // 粮食产量达到X
        FarmIron(117440533), // 采集石料（铁）
        FarmRareEarth(117440534), // 采集（稀土）
        IronProduction(117440535), // 石料产量
        CureWounded(117440538), // 伤兵治疗

        GatherResources(117440594),//累计采集资源X

        UpgradeHeroLevel(117440606),//培养英雄
        BuildGSJQTower(117440608),//建造一个高速机枪防御塔
        AllianceBuild(117440617),//联盟建设
        ActiveVehicleSecond(117440621),//在车厂中解锁第二个行军车队
        ActiveVehicleThird(117440624),//在车厂中解锁第三个行军车队
        ProsperLevelUpgrade(117440626),//繁荣度等级达到$0
        DefenceTowerLevel(117440627),//防御塔等级
        MaterialCompound(117440645),//材料合成
        ProduceEquip(117440650),//开始制造一个超级装置

        TDEndless(117440670), // 塔防无尽模式

        DefenceTower(117440675),//通过防御塔守卫战关卡 普通
        UseHeroNum(117440676),//$0名副官在指挥中心上任
        UpStarHero(117440677),//提升一次副官星级（升阶即判定任务完成）
        PetExplore(117440679),//进行$0次感染者探索
        PetCureLevel(117440680),//将感染者的治疗阶段提升到$0
        RuinsResidentExplore(117440684),//进行一次废墟探索（居民区）
        BuildingTargetLevelUp(117440685),//建筑开始进行$0等级的升级

        StartUpgradeTech(117440686),//升级科技，点一下就完成
        RuinsTechnologyExplore(117440687),//进行一次废墟探索（科研区）
        RuinsHallExplore(117440688),//进行一次废墟探索（市政区）
        StartVehicleTech(117440689),//开始在车厂研究采集装置1级
        BuildingPower(117440690),//建筑总战力达50k
        HeroPower(117440691),//副官总战力达24k
        TechnologyPower(117440692),//科技总战力达3k
        EquipPower(117440693),//装置总战力达10k
        StartUpgradeTechForGuide(117440694),//特殊的升级科技  逻辑和117440686一样，引导不一样
        RecruitCommonHero(117440695),//进行$0次普通招募
        RecruitSeniorHero(117440696),//进行$0次高级招募
        ZombieSoldierRecruit(117440718), // 累计在生化车间招募$0单位生化丧尸
        ActiveTitan(117440719),//激活泰坦：$0（不是一定要激活行为为条件，接任务前已经激活了也算）
        UpgradeTitanLevel(117440720),//任意泰坦等级提升到$0级（等级大于等于即可）
        MiniGameLevel(117440752), // mini小游戏关卡
        NewMiniGameLevel(117440767), // 新小游戏关卡
        TLOUSLevel(117440779), // 1.3.885 TLOUS打桶关卡
        TLOZBlock(117440782), // 1.3.885 TLOZ清理街区NO.$0
        ;

        static {
            IdEnum.check(StageTaskType.class);
        }

        private final int id;

        StageTaskType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return id;
        }

    }

    public enum DiligenceType implements GameEnum {
        AllianceHelp(1),//联盟帮助
        AllianceDonate(2),//联盟捐献
        RallyRunis(3),//废墟攻坚战
        CostStamina(4),//消耗体力
        BlackShopAction(5),//黑市交易
        PayGetMojo(6);//支付获得钻石

        static {
            IdEnum.check(DiligenceType.class);
        }

        private final int id;

        DiligenceType(int id) {
            this.id = id;
        }

        public static DiligenceType valueOf(int value){
            switch (value) {
            case 1:
                return AllianceHelp;
            case 2:
                return AllianceDonate;
            case 3:
                return RallyRunis;
            case 4:
                return CostStamina;
            case 5:
                return BlackShopAction;
            default:
                return null;
            }
        }

        @Override
        public int id() {
            return id;
        }
    }


    public enum OpenPowerCategory implements GameEnum {

        Task(1), Rank(2), Top10(3);

        static {
            IdEnum.check(OpenPowerCategory.class);
        }

        private final int id;

        OpenPowerCategory(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }
    }

    public enum RealmTaskType implements GameEnum {

        KillNpc(1001),
        FarmRes(1002),
        SeaShop(1003),
        BuyMojo(1004),
        KillSoldier(1005),
        LoseSoldier(1006),
        RecruitSoldier(1007),
        UseMojo(1008),
        SpeedUp(1009),
        PowerUp(1010),
        AllianceDonate(1011), //联盟捐献
        AllianceHelp(1012), //联盟帮助
        SeniorHeroRecruit(1013), //高级副官招募
        UseHeroXp(1014), //使用了副官的经验
        UsePowerOre(1015), //消耗高能矿石
        UseTitanXp(1016), //使用Titan经验(变异肉块)
        UseZombiePetIntimacyItem(1017), //消耗宝宝亲密道具经验
        UseExtensionComponents(1018), //消耗外设元件        
        UseHeroSkillXp(1019), //使用了副官技能经验
        UsePurpleHeroFragment(1020), //使用紫色副官碎片
        UpgradeMaterials(1021), //材料加工次数
        UseTitanSkillXP(1022), //泰坦技能经验(生物改造液)
        UseTitanEvolveMaterial(1023), //使用泰坦进化材料(储能罐)
        PurchasePack(1024), //累计购买礼包中包含的黄金数量
        UseTitanEquipMaterial(1025),//消耗$0个泰坦装备合金（gid：67240368）
        UseTitanEquipChip(1026),//消耗$0个泰坦装备芯片（gid：67240369）
        ;

        static {
            IdEnum.check(RealmTaskType.class);
        }

        private final int id;

        RealmTaskType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }

    }

    public enum AchieveRank implements GameEnum {
        One(1), Two(2), Three(3), Four(4), Five(5);

        static {
            IdEnum.check(AchieveRank.class);
        }

        private final int id;

        AchieveRank(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }
    }

    public enum AchieveCate implements GameEnum {

        UpgradeCity(67829762), // 建筑工人,升级城堡到$0
        UpgradeVip(67829763), // 大富豪,VIP等级达到$0
        FarmRes(67829764), // 勤劳的农民,采集资源总量达到$0
        KillSoldier(67829766), // 战争机器,击杀敌军数量达到$0
        AccLogin(67829767), // 坚持不懈,累计登录游戏$天
        ResearchAcademy(67829768), // 科学怪人,完成科技$0
        AttackCityWin(67829769), // 大军阀,进攻其他领主胜利$0
        KillMonster(67829770), // 猎人,击杀怪物数量达到$0
        RecruitSoldier(67829771), // 钢铁雄狮,累计招募士兵$0名
        RobRes(67829772), // 资源搬运工,累计抢夺资源$0
        HaveHeroCount(67829774), //猛将如云 获得英雄数量
        Have5StarHeroCount(67829775),//绝世无双 拥有5星英雄数量

        GodOfExWar(67829782), // 全球争霸个人排名达到目标$0次数$1
        GodOfGVG(67829783), // 主宰对决个人排名达到目标$0次数$1
        GodOfTkWar(67829784), // 决战三角洲个人排名达到目标$0次数$1
        GoldIsland(67829789), // 海岛豪华度达到$0

        GodOfRwWar(67829785), // 铁血战场个人排名达到目标$0次数$1
        GodOfSpWar(67829786), // 时空指挥官个人排名达到目标$0次数$1
        GodOfScWar(67829787), // 激战个人排名达到目标$0次数$1
        GodOfSuWar(67829797), // 极地远征赛季个人总积分$1分达到$0次
        SilverIsland(67829788), // 海岛豪华度达到$0

        SilverGodOfExWar(67829790), // 全球争霸个人排名达到目标$0次数$1
        SilverGodOfGVG(67829791), // 主宰对决个人排名达到目标$0次数$1
        SilverGodOfTkWar(67829792), // 决战三角洲个人排名达到目标$0次数$1

        SilverGodOfRwWar(67829793), // 铁血战场个人排名达到目标$0次数$1
        SilverGodOfSpWar(67829794), // 时空指挥官个人排名达到目标$0次数$1
        SilverGodOfScWar(67829795), // 激战个人排名达到目标$0次数$1
        SilverGodOfSuWar(67829796), // 极地远征单场战斗个人积分$1分达到$0次
        ;

        static {
            IdEnum.check(AchieveCate.class);
        }

        private final int id;

        AchieveCate(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }
    }

    public enum CityBattleRole implements GameEnum {

        none(0), attacker(1), defenceSelf(2), attackWorldBoss(3);

        static {
            IdEnum.check(CityBattleRole.class);
        }

        private final int id;

        CityBattleRole(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }
    }

    public enum OperateBattleType implements GameEnum {

        Pvp(0),
        FastPvp(1),
        Pve(2),
        GatherFood(3),
        GatherOil(4),
        GatherRareEarth(5),
        GatherIron(6),
        GatherMojo(7),
        Ruins(8),
        Challenge(9),
        Rebel(10),
        territoryDef(11),
        EliteWar(12),
        EliteAdvanture(13),
        KingdomWar(14),
        CrossKingdomWar(15),
        SpaceWar(16),
        LegendWar(17),
        Allivs(18),
        AllivsBet(19),
        AttackAllianceDailyBoss(20),
        KillAllianceDailyBoss(21),

        GatherHighEnergeOre(101),

        RoyalWar(22),

        ;

        static {
            IdEnum.check(OperateBattleType.class);
        }

        private final int id;

        OperateBattleType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return id;
        }

    }


    public enum UserPackageGiftType implements GameEnum {
        Payment(1),//购买礼包
        Diligence(2),//天道酬勤
        UseItem(3),//使用道具
        ;

        static {
            IdEnum.check(UserPackageGiftType.class);
        }

        private final int id;

        UserPackageGiftType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return id;
        }
    }

    public enum RealmExciteCate implements GameEnum {

        startTip(0), userRankReward(1), userRankNoReward(2), alliRankReward(3), alliRankNoReward(4), topAlli(5), topUser(6), alliRankNoReward2(7);

        static {
            IdEnum.check(RealmExciteCate.class);
        }

        private final int id;

        RealmExciteCate(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }
    }

    public enum ExciteType implements GameEnum {

        Farm(1001), // 采集资源
        SpaceWarKill(1002), // 时空击杀敌军
        challengeNpc4(1003), // 王者挑战
        RallyRuins(1004), // 遗迹探索
        KillArtifactBoss(1005), // 击杀神器怪
        KillMonster(1006), // 击杀怪物
        RecruitPowerUp(1007), // 招募提升战力
        AllianceTechDonate(1008), // 联盟科技捐献
        PrayerCardDonate(1009), // 联盟神庙捐献
        AllianceHelp(1010), // 联盟帮助$1次
        SeaShopBuy(1011), // 海外商人购买$0次
        BuyAlliancePackage(1012), // 购买联盟礼包
        ResearchPowerUp(1013), // 研究提升战力$0
        UseMojo(1014), // 花费$0宝石
        SynthMaterial(1015), // 合成$0个$1材料
        RemKill(1016), // 完成剿灭叛军$0次
        BuildPowerUp(1017),// 建造提升战力$0
        ;

        static {
            IdEnum.check(ExciteType.class);
        }

        private final int id;

        ExciteType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }
    }

    public enum TowerDefenceEffectType implements GameEnum {

        Resource(1),
        ResourceRate(2),
        BaseHp(3),
        TowerAdd1(4),
        TowerAdd2(5),
        TowerAdd3(6),
        TowerAdd4(7),
        TowerAddAll(8),
        SelectCountAdd(9),
        LevelAdd(10),
        Bomb1(11),
        Bomb2(12),
        Bomb3(13),
        Bomb4(14),
        Bomb5(15);

        static {
            IdEnum.check(TowerDefenceEffectType.class);
        }

        private final int id;

        TowerDefenceEffectType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }

        public static boolean isEffectValueInt(TowerDefenceEffectType type) {
            switch (type) {
            case Bomb1:
            case Bomb2:
            case Bomb3:
            case Bomb4:
            case Bomb5:
                return false;
            default:
                return true;
            }
        }

    }

    public enum UserBatchOperationType implements GameEnum {

        IncUserXp(1), AttackWorldBossItemLog(3), DungeonAddHpItemLog(4), DungeonAddAttackItemLog(5);

        static {
            IdEnum.check(UserBatchOperationType.class);
        }

        private final int id;

        UserBatchOperationType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }

    }

    public enum AllianceBatchOperationType implements GameEnum {

        AllianceBoss(2);

        static {
            IdEnum.check(AllianceBatchOperationType.class);
        }

        private final int id;

        AllianceBatchOperationType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }

    }

    public enum HeroSkillStatus implements GameEnum {

        unlearned(0), // 尚未开启

        learned(1), // 已经开启, 但是未使用

        inBuff(2), // 技能生效中

        inCD(3), // 技能CD中

        ;

        static {
            IdEnum.check(HeroSkillStatus.class);
        }

        private final int id;

        HeroSkillStatus(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }
    }

    public enum TroopScene implements GameEnum {
        LegendWar(1), ExpeditionWar(2),RoyalWar(3),SurvivalWar(4)
        ;

        static {
            IdEnum.check(TroopScene.class);
        }

        private final int id;

        TroopScene(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }
    }

    public enum HeroSkillType implements GameEnum {

        crit(100859975), // 己方士兵$0%概率暴击，打出双倍伤害
        tqtb(100859976), // 进攻己方城市的部队伤害降低$0%
        weak(100859977), // 选择一个城市，使其所有守城部队的伤害降低$0%，持续$1，效果不可叠加                                                           主动
        recoverWound(100859978), // 每次战斗结束后立即恢复$0%伤兵
        alliBattleBuff(100859979),//秘境/巅峰中，攻击、防御、血量提升$0%
        rallySizeAdd(100859980),//集结士兵单位上限提升$0%
        battleShield(100859981),//技能使用后$0时间内，战斗开始己方近程士兵获得护盾，可承受$0伤害值                                              主动
        airForce(100859982),//召唤空军攻击全体敌人，攻击力为己方存活士兵单位数*$0，冷却时间$1秒
        killSolider(100859983),//技能使用后$0时间内，单人进攻战斗，将敌方伤兵的$1%转化为死兵（攻打指挥官城市生效）              主动
        muteEnemy(100859984),//向敌方阵地投射3组磁暴炸弹，攻击力为己方存活士兵单位数*$0，并有35%概率使目标哑火2秒，冷却时间$1秒
        defenceWeak(100859985),//选择一个城市，使其所有守城部队受到伤害提升$0%，持续$1，效果不可叠加                                          主动
        hitMaxArmy(100859986),//战术核弹打击敌方单位数最多的兵种，攻击力为己方存活士兵单位数*$0，冷却时间$1秒
        firstAid(100859987),//技能使用后$0时间内，战斗死兵$1%转化为伤兵                                                                                                       主动
        crossAddBuff(100859989),//跨服战增加属性  被动
        doubleStrike(100859990), // 迅猛打击 单位数最多的方阵，普攻后35%几率再次攻击，对目标造成50%伤害 
        tacticsBlocking(100860000), // 战术走位

        superCritical(100860004), // 弱点突击
        energyAmmo(100860006), // 高能弹药
        energyConfinement(100860007), // 能量禁锢
        ;

        static {
            IdEnum.check(HeroSkillType.class);
        }

        private final int id;

        HeroSkillType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }
    }

    public enum ActivityItemState implements GameEnum {

        ExpiredTime(-1), // 过期
        None(0), // 未启用
        Active(1), // 有效的
        ;

        static {
            IdEnum.check(ActivityItemState.class);
        }

        private final int id;

        ActivityItemState(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }
    }


    public enum LegendWarStatus implements GameEnum {

        Wait1(0), Fight1(1), Wait2(2), Fight2(3), Wait3(4), Fight3(5), Wait4(6), Fight4(7), WaitFinish(8), Finish(9), Cancel(10);

        static {
            IdEnum.check(LegendWarStatus.class);
        }

        private final int id;

        LegendWarStatus(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }

        public boolean inFight() {
            return Fight1 == this || Fight2 == this || Fight3 == this || Fight4 == this;
        }

    }

    public enum LegendWarCategory implements GameEnum {

        Active(0), // 激活邮件
        Score(2), // 单个阶段玩家积分邮件
        UserReward(3), // 个人奖励
        AlliReward(4), // 联盟奖励
        RelamReward(5), // 王国奖励
        FinishedUnrewardTask(1),
        UserNoReward(6),//玩家没有奖励的邮件
        AlliNoReward(7),//联盟没有奖励的邮件


        ;

        static {
            IdEnum.check(LegendWarCategory.class);
        }

        private final int id;

        LegendWarCategory(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }
    }

    public enum LegendWarTaskType implements GameEnum {

        Task1(0), Task2(1), Task3(2),

        ;

        static {
            IdEnum.check(LegendWarTaskType.class);
        }

        private final int id;

        LegendWarTaskType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }
    }

    public enum OperateMailType implements GameEnum {

        SpaceWarRelam(1001), // 时空王国
        SpaceWarAlli(1002), // 时空联盟
        SpaceWarUser(1003), // 时空个人
        CrossKingdomWar(2001), // 远征
        KingdomWar(3001), // 本服王战
        EliteWar(4001), // 巅峰
        LegendWarRelam(5001), // 蛮荒王国
        LegendWarAlli(5002), // 蛮荒联盟
        LegendWarUser(5003), // 蛮荒个人
        TerritoryDefAlli(6001), // 领地守卫联盟
        TerritoryDefUser(6002), // 领地守卫个人
        EliteAdvanture(7001), // 秘境

        ;

        static {
            IdEnum.check(OperateMailType.class);
        }

        private final int id;

        OperateMailType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return id;
        }

    }

    public enum CrossMineBattleResult implements GameEnum {
        BattleFailed(0), AttackWin(1), AttackLose(2);

        private final int id;

        CrossMineBattleResult(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return id;
        }
    }


    public enum CrossMineActionFailedType implements GameEnum {
        Unknown(-1), //未知错误
        TargetFighting(0), //目标正在战斗
        TargetProtect(1), //目标处于保护阶段
        TargetChange(2), //目标已经改变
        TargetSameAlliance(3), //目标和进攻者属于同一联盟
        TargetAttackCountLimit(4), //目标达到当日攻击次数上限
        TargetAttackUserLimit(5); //目标达到被同一玩家攻击次数上限

        private final int id;

        static {
            IdEnum.check(CrossMineActionFailedType.class);
        }

        CrossMineActionFailedType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return id;
        }
    }

    public enum CrossMineMaintainceType implements GameEnum {
        NormalUpdate(0), //正常的每周停服维护
        MergeServer(1), //合服的停服维护
        TemporaryUpdate(2); //紧急的临时维护
        private final int id;

        static {
            IdEnum.check(CrossMineMaintainceType.class);
        }

        CrossMineMaintainceType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return id;
        }
    }

    public enum MessageAuditCheckType implements GameEnum {
        NoCheck(0), //没有任何检查
        AllPass(1), //所有的检查都通过，这个主要是测试检查流程的代码
        AllForbidden(2), //所有的都禁止，这个主要是测试检查流程的代码
        ZlbClever(3); //智滤宝检查
        private final int id;

        static {
            IdEnum.check(MessageAuditCheckType.class);
        }

        MessageAuditCheckType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return id;
        }
    }

    public enum ManualAuditType implements GameEnum {
        Signature(1), // 个人签名
        AllianceInfo(2), //联盟介绍
        AllianceAgenda(3); //联盟日程（包括标题和内容）
        private final int id;

        static {
            IdEnum.check(ManualAuditType.class);
        }

        ManualAuditType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return id;
        }
    }

    public enum AllianceAgendaType implements GameEnum {
        Create(0),
        Update(1);
        private final int id;

        static {
            IdEnum.check(AllianceAgendaType.class);
        }

        AllianceAgendaType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return id;
        }
    }

    public enum ResSlot implements GameEnum {

        First(0), Second(1);

        static {
            IdEnum.check(ResSlot.class);
        }

        private final int id;

        ResSlot(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }

        public static long getResLimit() {
            long max = ConstantConfig.resourceLimit;
            return max * ResSlot.values().length;
        }

    }

    public enum AutomaticKillMonsterEnum implements GameEnum {
        end(0), // 正常结束
        start(1), // 正常开始
        spirit(2), // 体力不足
        skill(3), // 使用技能全军召回
        moveCity1(4), // 使用道具XX迁城
        moveCity2(5), // 使用道具XX迁城
        JoinActivityAlliPeak(6), // 参加巅峰战役
        JoinActivityAlliRaid(7), // 参加联盟秘境
        JoinActivitySTWar(8), // 参加时空之战
        JoinActivityWildWord(9), // 参加蛮荒大陆
        JoinActivitySurvialWar(10), // 参加堡垒争夺战
        JoinActivityExpedition(11), // 参加新远征
        offline(12), // 用户离线
        weekCardEndtime(13), // 周卡到期
        QueueLock(14), // 队列不足
        KillNpcFailed(15), // 战斗失败
        KillNpcSuccess(16), // 战斗成功
        usedItem(17), // 使用道具
        noMonster(18),// 地图上暂时无相应等级的怪可打
        ;

        static {
            IdEnum.check(AutomaticKillMonsterEnum.class);
        }
        private final int id;

        AutomaticKillMonsterEnum(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }
    }

    public enum DungeonLifeExtensionState implements GameEnum {

        None(0),//无需续命
        NeedCure(1),//需要续命
        CureDone(2),//完成续命
        ;

        private final int id;

        DungeonLifeExtensionState(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }

    }

    public enum WeekCardConfType implements GameEnum {
        food(25),
        wood(26),
        stone(27),
        iron(28),
        speed(29),
        crystal(30),
        autoKM(41),
        ;

        static {
            IdEnum.check(WeekCardConfType.class);
        }
        private final int id;

        WeekCardConfType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }
    }

    public enum ZombiePetSkillType implements GameEnum {
        GainBioMaterial(50462859), //获取生物材料
        BioSoldierEffect(50397368), //被动增加生化士兵属性
        AddBioSoldier(50462861), //增加生化士兵数量
        Creator(50462958), //1.3.885 造物主合并技能: 同时获取生化材料与最高等级生化士兵
        ;

        static {
            IdEnum.check(ZombiePetSkillType.class);
        }

        private final int id;

        ZombiePetSkillType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }

        public static boolean isSkill(int gid) {
            for (ZombiePetSkillType s : ZombiePetSkillType.values()) {
                if (s.id == gid) {
                    return true;
                }
            }
            return false;
        }

        public static boolean isPermanetSkill(int gid) {
            return gid == BioSoldierEffect.id;
        }

    }

    public enum ZombiePetSkillStatus implements GameEnum {

        permanent(0), // 永久生效

        available(1), // 已经开启, 但是未使用

        inCD(2), // 技能生效中
        ;

        static {
            IdEnum.check(ZombiePetSkillStatus.class);
        }

        private final int id;

        ZombiePetSkillStatus(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }
    }


    public enum TitanStatus implements GameEnum {

        inactive(0), active(1),
        waitCountdown(-2), activeCountdown(-1); // 用于type21的泰坦激活倒计时下发，数据库不会有这俩值

        static {
            IdEnum.check(TitanStatus.class);
        }

        private final int id;

        TitanStatus(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }
    }

    public enum RewardStatus implements GameEnum {
        expired(-1),
        // 未解锁
        locked(0),
        // 可领取
        notReceived(1),
        // 已领取
        received(2),
        giveUp(3),
        ;

        static {
            IdEnum.check(RewardStatus.class);
        }

        private final int id;

        RewardStatus(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return id;
        }
        public static RewardStatus get(int id) {
            for (RewardStatus st : RewardStatus.values()) {
                if (st.id() == id) {
                    return st;
                }
            }
            return null;
        }
    }

    public enum NewLotteryRankType implements GameEnum {
        local(0),
        cross(1),
        ;

        static {
            IdEnum.check(NewLotteryRankType.class);
        }

        private final int id;

        NewLotteryRankType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return id;
        }
    }

    public enum allianceBountyTaskType implements GameEnum {
        notFound(-1),
        getFood(1),
        getOil(2),
        slayMonsters(3),
        allianceContribute(4),
        allianceHelp(5),
        getSteel(6),
        getMineral(7),
        buildingSpeedUp(8),
        recruitmentSpeedUp(9),
        researchSpeedUp(10),
        healingSpeedUp(11),
        meldMaterials(12),
        increaseVIPPoints(13),
        useFleetSpeedUp(14),
        useBlueOfficerFragment(15),
        eliteRecruit(16),
        spendGold(17),
        useOfficerXP(18),
        useOfficerSkillXPBook(19),
        purchasePack(20),
        usePurpleOfficerFragment(21),
        usePowerOre(22),
        useTitanXP(23),
        useExtensionComponents(24),
        useTitanSkillXP(25),
        useTitanEvolveMaterial(26),
        uesBabyIntimacyItem(27),
        useTitanEquipMaterial(28),
        useTitanEquipChip(29),
        useWarplaneEnergySource(30),
        useWarplaneAlloy(31),
        useWarplaneBlueprint(32),
        useWarplaneComponent(33),
        useWarplaneDataModule(34),
        ;
        static {
            IdEnum.check(allianceBountyTaskType.class);
        }

        private final int id;

        allianceBountyTaskType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return id;
        }

        public static allianceBountyTaskType get(int id) {
            for (allianceBountyTaskType st : allianceBountyTaskType.values()) {
                if (st.id() == id) {
                    return st;
                }
            }
            return null;
        }
    }

    public enum AllianceBountyMatchStatus implements GameEnum {
        failed(-1),
        matching(0),
        matched(1),
        ;

        static {
            IdEnum.check(AllianceBountyMatchStatus.class);
        }

        private final int id;

        AllianceBountyMatchStatus(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return id;
        }

        public static AllianceBountyMatchStatus get(int id) {
            for (AllianceBountyMatchStatus st : AllianceBountyMatchStatus.values()) {
                if (st.id() == id) {
                    return st;
                }
            }
            return null;
        }
    }

    public enum AllianceBountyMissionStatus implements GameEnum {
        waiting(0),
        accepted(1),
        completed(2),
        overtime(3),
        waived(4), //放弃状态，当前仅在数据统计时使用，业务逻辑上被放弃的任务会立即刷新一条，变为waiting状态
        ;

        static {
            IdEnum.check(AllianceBountyMissionStatus.class);
        }

        private final int id;

        AllianceBountyMissionStatus(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return id;
        }
    }

    public enum AllianceBountyRewardTips implements GameEnum {
        noReward(0),
        personalReward(1),
        missionReward(2),
        both(3),
        ;

        static {
            IdEnum.check(AllianceBountyRewardTips.class);
        }

        private final int id;

        AllianceBountyRewardTips(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return id;
        }
    }

    public enum AllianceBountyMissionProcessType implements GameEnum {
        missionError(-4),
        activityClosed(-3),
        allianceBoundStatusError(-2),
        countExceeded(-1),
        success(0),
        ;

        static {
            IdEnum.check(AllianceBountyMissionProcessType.class);
        }

        private final int id;

        AllianceBountyMissionProcessType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return id;
        }
    }

    public enum AllianceBountyBoundStatus implements GameEnum {
        noAlliance(-1),
        success(0),
        quitAlliance(1),
        notInBoundAlliance(2);

        static {
            IdEnum.check(AllianceBountyBoundStatus.class);
        }

        private final int id;

        AllianceBountyBoundStatus(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return id;
        }
    }

    public enum BigHitTakeState implements GameEnum {
        notTake(0),
        taked(1),
        ;

        static {
            IdEnum.check(BigHitTakeState.class);
        }

        private final int id;

        BigHitTakeState(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return id;
        }
    }

    public enum ConnectLineTypeEnum implements GameEnum {
        Star(1),//星星模式
        NorMal(2),//普通模式
        ;

        static {
            IdEnum.check(ConnectLineTypeEnum.class);
        }

        private final int id;

        ConnectLineTypeEnum(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return id;
        }
    }

    public enum BlackFridayBuyState implements GameEnum {
        refund(-1), // 已退款
        notBuy(0),
        alreadyBuy(1),
        ;

        static {
            IdEnum.check(BlackFridayBuyState.class);
        }

        private final int id;

        BlackFridayBuyState(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return id;
        }
    }

    public enum BlackFridayTaskStateEnum implements GameEnum {

        UN_FINISH(0),//未完成
        COMPLETE(1),//完成未领奖
        GET_REWARD(2),//已经领奖

        ;

        private final int id;

        BlackFridayTaskStateEnum(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return id;
        }
    }

    public enum AllianceBountyTakeRewardReturnType implements GameEnum {
        success(0),
        unavailable(1),
        unpaid(2), // 未付费玩家不能领付费奖励
        took(3), // 已领取过
        ;

        static {
            IdEnum.check(AllianceBountyTakeRewardReturnType.class);
        }

        private final int id;

        AllianceBountyTakeRewardReturnType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return id;
        }
    }

    public enum AllianceBountyPurchaseType implements GameEnum {
        activityClosed(-1),
        success(0),
        insufficient(1),
        maxCount(2),
        ;

        static {
            IdEnum.check(AllianceBountyPurchaseType.class);
        }

        private final int id;

        AllianceBountyPurchaseType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return id;
        }
    }

    public enum AllianceBountyTaskDecayType implements GameEnum {
        decay(0),
        remove(1),
        ;

        static {
            IdEnum.check(AllianceBountyTaskDecayType.class);
        }

        private final int id;

        AllianceBountyTaskDecayType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return id;
        }
        public static AllianceBountyTaskDecayType get(int id) {
            for (AllianceBountyTaskDecayType st : AllianceBountyTaskDecayType.values()) {
                if (st.id() == id) {
                    return st;
                }
            }
            return null;
        }
    }

    public enum CarnivalWarStatus implements GameEnum {

        Waitting(0),

        Fight(1),

        Finish(2),

        ;

        private final int id;

        CarnivalWarStatus(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }

    }

    public enum TranslatorTextType implements GameEnum {
        Topic(1),

        TopicComment(2),

        AllianceChat(3),

        AllianceAgenda(4),

        Mail(5),

        GroupMail(6),

        Signature(7),;

        private final int id;

        TranslatorTextType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }

    }

    public enum BuildActivityMailType implements GameEnum {
        PersonalRank(1),
        PersonalTask(2);

        private final int id;

        BuildActivityMailType(final int id) {
            this.id = id;
        }
        @Override
        public int id() {
            return this.id;
        }
    }

    public enum MonopolyMailType implements GameEnum {
        Settle(1),
        ;
        private final int id;

        MonopolyMailType(final int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }
    }

    public enum GroupPurchasingMailType implements GameEnum {
        PersonalRank(1),
        AllianceRank(2),
        ServerRank(3),
        PersonalScore(4),
        LotteryReward(5),
        AllianceBuff(6),
        ServerBuff(7),
        ;
        private final int id;

        GroupPurchasingMailType(final int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }
    }

    public enum GroupStageDay implements GameEnum {
        DAY1(1), DAY2(2), DAY3(3), DAY4(4), DAY5(5);

        private final int id;

        GroupStageDay(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }

        static {
            IdEnum.check(GroupStageDay.class);
        }

        public int getDay() {
            return id;
        }
    }

    public enum FinalStageDay implements GameEnum {
        TOP32PREPARE(1), TOP32(2),
        TOP16PREPARE(3), TOP16(4),
        TOP8PREPARE(5), TOP8(6),
        TOP4PREPARE(7), TOP4(8),
        TOP2PREPARE(9), TOP2(10);
        private final int id;

        FinalStageDay(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }

        static {
            IdEnum.check(FinalStageDay.class);
        }
    }

    public enum ValleyActStatus implements GameEnum {

        PREVIEW(1),//初赛展示
        GROUP1(2), GROUP2(3), GROUP3(4), GROUP4(5), GROUP5(6),//小组赛 1 2 3 4 5天
        TOP32PREPARE(7),//32强准备
        TOP32(8),//32强
        TOP16PREPARE(9),//16强准备
        TOP16(10),//32强
        TOP8PREPARE(11),// 8强准备
        TOP8(12),//8强
        TOP4PREPARE(13),//4强准备
        TOP4(14),//4强
        TOP2PREPARE(15),//决赛准备
        TOP2(16),//决赛
        RESULT(17),//结果展示
        FINISH(18),;//结束

        private final int id;

        ValleyActStatus(final int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }

    }

    public enum ValleyActAlliGrade implements GameEnum {

        Group(1), // 小组赛
        Top32(2), // 32强
        Top16(3), // 16强
        Top8(4), // 8强
        Top4(5), // 4强
        Top2(6), // 2强
        Champion(7),
        ;// 冠军
        private final int id;

        ValleyActAlliGrade(final int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }

    }

    public enum OperateValleyWarLogType implements GameEnum {
        Score(1), AllianceScore(2), DonateReward(3), Pay(4), Inspire(5), ItemBuy(6), ShopRefresh(7),
        AttackItem(8), DefendItem(9), ComposeItem(10), DefendItemScore(11), InspireScore(12), SpyScore(13),
        AttackItemScore(14), AttackBreakItemScore(15), KillScore(16);

        private final int id;

        OperateValleyWarLogType(final int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }
    }

    public enum ValleyWarlog implements GameEnum {

        Set(1), Move(2), Retreat(3), useItem(4),Exchange(5),ChiefRetreat(6),ExchangeNode(7),RetreatItem(8);

        private final int id;

        ValleyWarlog(final int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }

    }

    public enum ValleyWarMail implements GameEnum {

        Open(1), // 开启邮件 活跃玩家
        PreAllis(2), // 初赛队伍 发给参与初赛的联盟
        PreReward(3), // 初赛排名奖励 发给参与初赛的联盟（进初赛）
        Group32(4), // 32强联盟诞生 活跃玩家
        Promotion(5), // 决赛联盟晋级 活跃玩家
        Champion(6), // 冠军邮件 活跃玩家
        Success32(7), // 32强战斗晋级 胜利方
        Success16(8), // 16强战斗晋级 胜利方
        Success8(9), // 8强战斗晋级 胜利方
        Success4(10), // 4强 战斗晋级 胜利方
        Fail32(11), // 32强战斗晋级失败邮件 失败方
        Fail16(12), // 16强战斗失败邮件 失败方
        Fail8(13), // 8强战斗失败邮件 失败方
        Fail4(14), // 4强战斗失败邮件 失败方
        Fail2(15), // 决赛战斗失败邮件 失败方
        ChampionReward(16), // 冠军邮件 冠军
        Repatriate(17), // 遣返
        PreRewardOther(18), // 初赛排名奖励 发给参与初赛的联盟（没进初赛）
        RepatriateItem1(19), // 返回道具 （别人覆盖我的）
        RepatriateItem2(20), // 返回道具 （别人遣返）
        RepatriateItem3(21), // 返回道具 （自己覆盖自己的）
        RepatriateItem4(22), // 返回道具（自己撤回）
        RepatriateItem5(23), // 返回道具（自己给别人使用的道具被别人覆盖了）
        ItemTakeEffect(24),// 道具在准备阶段结束第二天的时候生效并得分
        Donate(25), // 结算领奖
        PersonalScore(26), // 个人积分邮件
        PhaseScore(27), // 主宰点卷累积奖励邮件
        ;
        private final int id;

        ValleyWarMail(final int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }

    }

    public enum EmojiChatType implements GameEnum {
        Topic(1), TopicComment(2), Alliance(3), SingleChat(4), Group(5), AllianceMail(6);

        private final int id;
        EmojiChatType(final int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return id;
        }
    }

    public enum GroupPurchasingLotteryType implements GameEnum {
        FirstPrize(1), SecondPrize(2), ThirdPrize(3), NONE(4);
        private final int id;
        GroupPurchasingLotteryType(final int id) {
            this.id = id;
        }
        @Override
        public int id() {
            return id;
        }
    }

    public enum OperateTkWarLogType implements GameEnum {
        Score(1),
        AllianceScore(2),
        HuntTreasure(3),
        Pay(4),
        Inspire(5),
        ItemBuy(6),
        ShopRefresh(7),
        AttackItem(8),
        DefendItem(9),
        ComposeItem(10),
        DefendItemScore(11),
        InspireScore(12),
        SpyScore(13),
        AttackItemScore(14),
        AttackBreakItemScore(15),
        KillScore(16),
        BuyLuckyCoin(17),
        RefreshLuckyCoin(18),
        BuyGoldCoin(19),
        RefreshGoldCoin(20),
        Break(21),
        BeBreak(22),
        TurnNodeScore(23),
        OpenDiceScore(24),
        RefreshDiceScore(25),
        InspireNum(26),
        hurtTreasureGetStamsNum(27),
        ;

        private final int id;

        OperateTkWarLogType(final int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }
    }

    public enum ThreeKingdomStatus implements GameEnum {

        PREVIEW(1),//初赛展示
        GROUP1(2), GROUP2(3), GROUP3(4), GROUP4(5), GROUP5(6),//小组赛 1 2 3 4 5天
        FINAL1PREPARE(7),  // 积分赛第1轮准备阶段
        FINAL1FIGHT(8),     // 积分赛第1轮战斗阶段
        FINAL2PREPARE(9),  // 积分赛第2轮准备阶段
        FINAL2FIGHT(10),    // 积分赛第2轮战斗阶段
        FINAL3PREPARE(11), // 积分赛第3轮准备阶段
        FINAL3FIGHT(12),    // 积分赛第3轮战斗阶段


        RESULT(13),//结果展示
        FINISH(14),;//结束

        private final int id;

        ThreeKingdomStatus(final int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }

    }

    public enum ThreeKingdomActAlliGrade implements GameEnum {

        Group(1), // 小组赛

        Point(2),//积分赛
        ;
        private final int id;

        ThreeKingdomActAlliGrade(final int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }

    }

    public enum ThreeKingdomMailType implements GameEnum {

        Open(1), // 开启邮件 活跃玩家
        PreAllis(2), // 初赛队伍 发给参与初赛的联盟
        GroupReward(3), // 初赛排名奖励 发给参与初赛的联盟（进初赛）
        FinalAlliChooses(4),//积分赛选中的联盟
        FinalReward(5), // 积分奖励
        FinalResult(6), // 冠军邮件 活跃玩家
        Repatriate(7), // 遣返
        RepatriateItem1(8), // 返回道具 （别人覆盖我的）
        RepatriateItem2(9), // 返回道具 （别人遣返）
        RepatriateItem3(10), // 返回道具 （自己覆盖自己的）
        RepatriateItem4(11), // 返回道具（自己撤回）
        RepatriateItem5(12), // 返回道具（自己给别人使用的道具被别人覆盖了）
        ItemTakeEffect(13),// 道具在准备阶段结束第二天的时候生效并得分
        PersonalScore(14), // 个人积分邮件
        PhaseScore(15), // 主宰点卷累积奖励邮件
        AutoHuntTreasure(16),//自动探宝奖励邮件
        ;
        private final int id;

        ThreeKingdomMailType(final int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }

    }

    public enum ThreeKingdomWarlog implements GameEnum {

        SetDefFormation(1),
        SetPrepareNode(2),
        Move(3),
        MoveIsland(4),
        Retreat(5),
        useItem(6),
        Exchange(7),
        ChiefRetreat(8),
        RetreatItem(9);

        private final int id;

        ThreeKingdomWarlog(final int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }

    }

    public enum ThreeKingdomAlliGrade implements GameEnum {

        Group(1), // 小组赛
        Final(2),//积分赛
        ;
        private final int id;

        ThreeKingdomAlliGrade(final int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }

    }

    public enum TkFinalStageDay implements GameEnum {
        FINAL1PREPARED(1), FINAL1DEFPREPARED(2),
        FINAL2PREPARED(3), FINAL2DEFPREPARED(4),
        FINAL3PREPARED(5), FINAL3DEFPREPARED(6),
        ;
        private final int id;

        TkFinalStageDay(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }

        static {
            IdEnum.check(TkFinalStageDay.class);
        }
    }

    public enum MiniTipState implements GameEnum {
        None(0),
        HasReward(1),
        HasLevelOpen(2),
        NoPassGuide(3),
        ;
        private final int id;

        MiniTipState(int id){
            this.id = id;
        }
        public int id(){return this.id;}
        static {
            IdEnum.check(MiniTipState.class);
        }
    }
    
    public enum VersionActState implements GameEnum {
        // 未升级
        NotUpdate(0),
        // 已升级但未领奖
        UpdateNotReward(1),
        // 已领取奖励
        RewardReceived(2)
        ;

        static {
            IdEnum.check(VersionActState.class);
        }
        
        public static VersionActState valueOf(int id) {
            Optional<VersionActState> state = Arrays.stream(values()).filter(v -> v.id == id).findFirst();
            if (state.isPresent()) {
                return state.get();
            } else {
                return NotUpdate;
            }
        }
        
        private final int id;
        
        VersionActState(final int id) {
            this.id = id;
        }
        
        @Override
        public int id() {
            return this.id;
        }
    }
    
    public enum Lottery implements GameEnum {
        // 抽1次
        NUM_1(1),
        // 抽10次
        NUM_10(10),
        ;

        static {
            IdEnum.check(Lottery.class);
        }
        private final int id;

        Lottery(final int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }
    }
    
    public enum CatchFishTip implements GameEnum {
        // 有成就奖励可领取
        achieveReward(1),
        // 有等级奖励可领取
        levelReward(2),
        // 有挑战奖励可领取\有新完成的挑战任务
        challengeReward(3),
        // 有未使用的饵料
        fishFoodNotUse(4),
        // 有未使用的捞网
        stealMapNotUse(5),
        // 图鉴红点
        collection(6),
        ;
        
        static {
            IdEnum.check(CatchFishTip.class);
        }
        
        private final int id;
        
        CatchFishTip(final int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return id;
        }
        
    }
    
    // 红点的形状
    public enum TipShape implements GameEnum {
        // 点
        point(0),
        // 宝箱
        box(1),
        // 叹号
        excPoint(2),
        ;
        
        static {
            IdEnum.check(TipShape.class);
        }
        
        private final int id;
        
        TipShape(final int id) {
            this.id = id;
        }
        
        @Override
        public int id() {
            return id;
        }
    }
    
    public enum CatchFishAch implements GameEnum {
        // 累计捕获$0种鱼
        Total1001(1001),
        // 累计捕获$0条鱼
        Total1002(1002),
        // 累计捕获$0星的鱼$1条
        Total1003(1003),
        // 单次捕鱼$0条
        Single1004(1004),
        // 累计偷鱼$0条
        Total1005(1005),
        // 历史捕获$0种鱼
        Total1006(1006),
        ;

        static {
            IdEnum.check(CatchFishAch.class);
        }
        
        private final int id;
        
        CatchFishAch(final int id) {
            this.id = id;
        }
        
        @Override
        public int id() {
            return this.id;
        }
    }
    
    public enum CatchFish implements GameEnum {
        // 普通单抽
        CatchType1(1),
        // 普通十连
        CatchType2(2),
        // 高级单抽
        CatchType3(3),
        // 高级十连
        CatchType4(4),
        ;

        static {
            IdEnum.check(CatchFish.class);
        }
        
        private final int id;
        
        CatchFish(final int id) {
            this.id = id;
        }
        
        @Override
        public int id() {
            return this.id;
        }
    }

    public enum FourthAnniversaryBpTask implements GameEnum {
        // 登录游戏
        Login(1001),
        // 阅读并分享年报
        ShareReport(1002),
        // 领取$0次掉落奖励
        TakeDropReward(1003),
        // 在大富翁里扔$0次骰子
        Roll(1004),
        // 购买$0次礼包
        BuyGiftBox(1005),
        // 购买付费签到(3026)
        Act3026SignIn(1006),
        // 在组合活动中获得$0积分(1088)
        Act1088Score(1007),
        // 获得$0庆典纪念币(3041)
        Act3041Coin(1008),
        // 在连线挑战中达成$0条连线(3025)
        Act3025LineCount(1009),
        ;

        static {
            IdEnum.check(FourthAnniversaryBpTask.class);
        }

        private final int id;

        FourthAnniversaryBpTask(final int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }
    }

    public enum AnniversaryReport implements GameEnum {
        // 征途开启-v0名字`v1注册时间
        Start(10001),
        // 辉煌战绩-v0城堡等级`v1历史最高战力
        Record(10002),
        // 攻城掠地-v0杀敌数`v1攻城次数
        Attack(10003),
        // 传奇副官-v0当前战力最高的副官
        Hero(10004),
        // 泰坦降临-v0名称`v1进化等级`v2皮肤星级`v3皮肤名字
        Titan(10005),
        // 神器降世-v0当前品质最高的装置名称
        Device(10006),
        // 建设海岛-v0装饰数量`v1豪华度
        Island(10007),
        // 生死与共-v0联盟名称`v1成立时长
        Alliance(10008),
        // 决战巅峰-v0参与巅峰的次数
        AlliBattle(10009),
        // 胜者为王-v0当总统的次数
        President(10010),
        // 王国新征程-v0参与远征的次数`v1最高名次
        Expedition(10011),
        // 踏平蛮荒-v0参与蛮荒的次数`v1单次最高积分
        LegendWar(10012),
        // 时空之门-v0参与时空之门的次数`v1最高积分
        SpaceWar(10013),
        // 感恩遇见-v0注册天数
        Thanks(10014),
        // 来晚啦
        None(10015),
        // 超能战机-v0战机名字`v1改造等级`v2等级
        Fighter(10016),
        // 主宰对决-v0参加次数`v1联盟名次`v2个人名次
        ValleyWar(10017),
        // 决战三角洲-v0参加次数`v1个人名次`v2联盟名次
        ThreeKingdom(10018),
        // 铁血战场-v0参加次数`v1积分`v2名次
        RoyalWar(10019),
        ;

        static {
            IdEnum.check(AnniversaryReport.class);
        }

        private final int id;

        AnniversaryReport(final int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }
    }

    public enum CollectHeroTask implements GameEnum {
        // 收集全部英雄
        RECORD(1),
        // 完成所有行动计划
        ACTION(2),
        // 养成任意内政副官至2星 governor(1),
        STAR_2_2001(2001),
        // 养成任意战略或者特训副官至2星 strategy(2), , training(4);
        STAR_2_2002(2002),
        // 养成任意战斗副官至2星 fight(3)
        STAR_2_2003(2003),
        ;

        static {
            IdEnum.check(CollectHeroTask.class);
        }

        private final int id;

        private CollectHeroTask(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return id;
        }
    }

    public enum DestroyIosState implements GameEnum {

        /**
         * 0:正常状态
         */
        None(0),

        /**
         * 1:等待注销
         */
        WaitDestroy(1),

        /**
         * 2:已注销(只能新建账号)
         */
        FinishDestroy(2),

        ;

        private final int id;

        private DestroyIosState(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }

    }

    public enum ActCollectionRwdState implements GameEnum {
        UnComplete(0),

        CanGetRwd(1),
        Complete(2),
        ;

        static {
            IdEnum.check(ActCollectionRwdState.class);
        }

        private final int id;

        ActCollectionRwdState(final int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }
    }

    public enum ActCollectionType implements GameEnum {
        OpenFund(1032),
        GoldQueue(1000),
        CumuLoginForNu(3036),
        ConnectLineForNu(3035),

        ;

        static {
            IdEnum.check(ActCollectionType.class);
        }

        private final int id;

        ActCollectionType(final int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }

        public static ActCollectionType getByType(int id){
            for(ActCollectionType actT:values()){
                if(actT.id() == id){
                    return actT;
                }
            }
            return ActCollectionType.ConnectLineForNu;
        }
    }
    
    public enum PopularityLogType implements GameEnum {
        user(1),
        alliance(2),
        ;

        static {
            IdEnum.check(PopularityLogType.class);
        }

        private final int id;

        PopularityLogType(final int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }
    }
    
    public enum PopularityLogSource implements GameEnum {
        expeditionWar(1),//全球争霸
        legendWar(2),// 蛮荒
        dungeon(3),//地牢
        slaughter(4),//激战
        valleyWar(5),//主宰对决
        threekingdomWar(6),//三角洲
        superCarnival(7),//跨服激战
        IndependentSuperCarnival(8),//跨服独立激战
        cycleGroup(9),//普通大循环
        superCycle(10),//跨服大循环
        ;

        static {
            IdEnum.check(PopularityLogSource.class);
        }

        private final int id;

        PopularityLogSource(final int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }
    }

    public static enum RoyalWarStatus implements GameEnum {
        Preview(-1),
        Wait1(0), // 等待第一场开启
        Fight1S1(1), // 第一场第一阶段开启
        Fight1S2(2), //
        Fight1S3(3),

        Wait2(4), Fight2S1(5), // 第二场第一阶段开启
        Fight2S2(6), //
        Fight2S3(7),

        Wait3(8), Fight3S1(9), // 第二场第一阶段开启
        Fight3S2(10), //
        Fight3S3(11),

        Finish(12);

        private final int id;

        private RoyalWarStatus(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }

        public static final Map<RoyalWarStatus, String> ScoreNameSingleMap = ImmutableMap.<RoyalWarStatus, String> builder()//
                .put(Fight1S1, "fight1_score1")//
                .put(Fight1S2, "fight1_score2")//
                .put(Fight1S3, "fight1_score3+occupy_score")//
                .put(Wait2, "fight1_score3+occupy_score")//
                .put(Fight2S1, "fight2_score1")//
                .put(Fight2S2, "fight2_score2")//
                .put(Fight2S3, "fight2_score3+occupy_score2")//
                .put(Wait3, "fight2_score3+occupy_score2")//
                .put(Fight3S1, "fight3_score1")//
                .put(Fight3S2, "fight3_score2")//
                .put(Fight3S3, "fight3_score3+occupy_score3").put(Finish, "fight3_score3+occupy_score3").build();

        public static final Map<RoyalWarStatus, String> FightPassMap = ImmutableMap.<RoyalWarStatus, String> builder()//
                .put(Fight1S1, "fight1_pass") //
                .put(Fight1S2, "fight1_pass")//
                .put(Fight1S3, "fight1_pass")//
                .put(Wait2, "fight1_pass") //
                .put(Fight2S1, "fight2_pass")//
                .put(Fight2S2, "fight2_pass")//
                .put(Fight2S3, "fight2_pass")//
                .put(Wait3, "fight2_pass") //
                .put(Fight3S1, "fight3_pass")//
                .put(Fight3S2, "fight3_pass")//
                .put(Fight3S3, "fight3_pass").put(Finish, "fight3_pass").build();

        public static final Map<RoyalWarStatus, String> UpScoreMap = ImmutableMap.<RoyalWarStatus, String> builder()//
                .put(Fight1S2, "fight1_score1")//
                .put(Fight2S2, "fight2_score1")//
                .put(Fight3S2, "fight3_score1")//
                .put(Fight1S3, "fight1_score1+fight1_score2")//
                .put(Fight2S3, "fight2_score1+fight2_score2")//
                .put(Fight3S3, "fight3_score1+fight3_score2")
                .put(Wait2, "fight1_score1+fight1_score2+fight1_score3")
                .put(Wait3, "fight2_score1+fight2_score2+fight2_score3")
                .put(Finish, "fight3_score1+fight3_score2+fight3_score3").build();

        public static Map<RoyalWarStatus, Integer> UpRankMap() {
            return ImmutableMap.<RoyalWarStatus, Integer> builder()
                    .put(Fight1S2, ConfigManager.getInstance().getRoyalWarStageConfs().get(0).getRank())
                    .put(Fight2S2, ConfigManager.getInstance().getRoyalWarStageConfs().get(0).getRank())
                    .put(Fight3S2, ConfigManager.getInstance().getRoyalWarStageConfs().get(0).getRank())
                    .put(Fight1S3, ConfigManager.getInstance().getRoyalWarStageConfs().get(1).getRank())
                    .put(Fight2S3, ConfigManager.getInstance().getRoyalWarStageConfs().get(1).getRank())
                    .put(Fight3S3, ConfigManager.getInstance().getRoyalWarStageConfs().get(1).getRank()).build();
        }

        public static Map<RoyalWarStatus, Long> UpScoreMap() {
            return ImmutableMap.<RoyalWarStatus, Long> builder()
                    .put(Fight1S2, ConfigManager.getInstance().getRoyalWarStageConfs().get(0).getScore())
                    .put(Fight2S2, ConfigManager.getInstance().getRoyalWarStageConfs().get(0).getScore())
                    .put(Fight3S2, ConfigManager.getInstance().getRoyalWarStageConfs().get(0).getScore())
                    .put(Fight1S3, ConfigManager.getInstance().getRoyalWarStageConfs().get(1).getScore())
                    .put(Fight2S3, ConfigManager.getInstance().getRoyalWarStageConfs().get(1).getScore())
                    .put(Fight3S3, ConfigManager.getInstance().getRoyalWarStageConfs().get(1).getScore()).build();
        }

        public static Map<RoyalWarStatus, List<Integer>> RefreshBattleField() {
            return ImmutableMap.<RoyalWarStatus, List<Integer>> builder()
                    .put(Fight1S1, Lists.newArrayList(1, 2, 3, 4))
                    .put(Fight2S1, Lists.newArrayList(1, 2, 3, 4))
                    .put(Fight3S1, Lists.newArrayList(1, 2, 3, 4))
                    .put(Fight1S2, Lists.newArrayList(5, 6))
                    .put(Fight2S2, Lists.newArrayList(5, 6))
                    .put(Fight3S2, Lists.newArrayList(5, 6))
                    .put(Fight1S3, Lists.newArrayList(7))
                    .put(Fight2S3, Lists.newArrayList(7))
                    .put(Fight3S3, Lists.newArrayList(7)).build();
        }

        public static Map<Integer, Integer> UpBattleField() {
            return ImmutableMap.<Integer, Integer> builder()
                    .put(1, 5).put(2, 5).put(3, 6).put(4, 6).put(5, 7).put(6, 7).build();
        }

//        public static Map<RoyaleWarStatus, Float> getTroopSoliderAainMap() {
//            return ImmutableMap.<RoyaleWarStatus, Float> builder()//
//                    .put(Fight1S1, (float) ConfigManager.getInstance().getRoyaleWarConstantConf().getRoyaleStageAain1())//
//                    .put(Fight1S2, (float) ConfigManager.getInstance().getRoyaleWarConstantConf().getRoyaleStageAain2())//
//                    .put(Fight1S3, (float) ConfigManager.getInstance().getRoyaleWarConstantConf().getRoyaleStageAain3())//
//                    .put(Fight2S1, (float) ConfigManager.getInstance().getRoyaleWarConstantConf().getRoyaleStageAain1())//
//                    .put(Fight2S2, (float) ConfigManager.getInstance().getRoyaleWarConstantConf().getRoyaleStageAain2())//
//                    .put(Fight2S3, (float) ConfigManager.getInstance().getRoyaleWarConstantConf().getRoyaleStageAain3())//
//                    .put(Fight3S1, (float) ConfigManager.getInstance().getRoyaleWarConstantConf().getRoyaleStageAain1())//
//                    .put(Fight3S2, (float) ConfigManager.getInstance().getRoyaleWarConstantConf().getRoyaleStageAain2())//
//                    .put(Fight3S3, (float) ConfigManager.getInstance().getRoyaleWarConstantConf().getRoyaleStageAain3()).build();
//        }
//
        public static Map<RoyalWarStatus, Integer> protectTimeMap() {
            return ImmutableMap.<RoyalWarStatus, Integer> builder()//
                    .put(Fight1S1, ConfigManager.getInstance().getRoyalWarStageConfs().get(0).getShieldDuration())
                    .put(Fight1S2, ConfigManager.getInstance().getRoyalWarStageConfs().get(1).getShieldDuration())
                    .put(Fight1S3, ConfigManager.getInstance().getRoyalWarStageConfs().get(2).getShieldDuration())
                    .put(Fight2S1, ConfigManager.getInstance().getRoyalWarStageConfs().get(0).getShieldDuration())
                    .put(Fight2S2, ConfigManager.getInstance().getRoyalWarStageConfs().get(1).getShieldDuration())
                    .put(Fight2S3, ConfigManager.getInstance().getRoyalWarStageConfs().get(2).getShieldDuration())
                    .put(Fight3S1, ConfigManager.getInstance().getRoyalWarStageConfs().get(0).getShieldDuration())
                    .put(Fight3S2, ConfigManager.getInstance().getRoyalWarStageConfs().get(1).getShieldDuration())
                    .put(Fight3S3, ConfigManager.getInstance().getRoyalWarStageConfs().get(2).getShieldDuration()).build();
        }

        public static boolean needRWEndTip(RoyalWarStatus status) {
            return status == RoyalWarStatus.Fight1S2 || status == RoyalWarStatus.Fight1S3 || status == RoyalWarStatus.Wait2 || status == RoyalWarStatus.Fight2S2
                    || status == RoyalWarStatus.Fight2S3 || status == RoyalWarStatus.Wait3 || status == RoyalWarStatus.Fight3S2 || status == RoyalWarStatus.Fight3S3
                    || status == RoyalWarStatus.Finish;
        }

        public static boolean needRWStageSettleMail(RoyalWarStatus status) {
            return inFightStage2(status) || inFightStage3(status);
        }

        public static boolean inWait(RoyalWarStatus status) {
            return status == RoyalWarStatus.Wait1 || status == RoyalWarStatus.Wait2 || status == RoyalWarStatus.Wait3;
        }

        public static boolean needSendUserReward(RoyalWarStatus status) {
            return status == RoyalWarStatus.Wait2 || status == RoyalWarStatus.Wait3 || status == RoyalWarStatus.Finish;
        }

        public static boolean inFightStatus(RoyalWarStatus status) {
            return inFight1Status(status) || inFight2Status(status) || inFight3Status(status);
        }

        public static int getFight(RoyalWarStatus status) {
            if (RoyalWarStatus.inFight1Status(status)) {
                return 1;
            }
            if (RoyalWarStatus.inFight2Status(status)) {
                return 2;
            }
            if (RoyalWarStatus.inFight3Status(status)) {
                return 3;
            }
            return 0;
        }

        public static int getFightStage(RoyalWarStatus status) {
            if (RoyalWarStatus.inFightStage1(status)) {
                return 1;
            }
            if (RoyalWarStatus.inFightStage2(status)) {
                return 2;
            }
            if (RoyalWarStatus.inFightStage3(status)) {
                return 3;
            }
            return 0;
        }

        public static boolean inFight1Status(RoyalWarStatus status) {
            return status == RoyalWarStatus.Fight1S1 || status == RoyalWarStatus.Fight1S2 || status == RoyalWarStatus.Fight1S3;
        }

        public static boolean inFight2Status(RoyalWarStatus status) {
            return status == RoyalWarStatus.Fight2S1 || status == RoyalWarStatus.Fight2S2 || status == RoyalWarStatus.Fight2S3;
        }

        public static boolean inFight3Status(RoyalWarStatus status) {
            return status == RoyalWarStatus.Fight3S1 || status == RoyalWarStatus.Fight3S2 || status == RoyalWarStatus.Fight3S3;
        }

        public static boolean inFightStage1(RoyalWarStatus status) {
            return status == RoyalWarStatus.Fight1S1 || status == RoyalWarStatus.Fight2S1 || status == RoyalWarStatus.Fight3S1;
        }

        public static boolean inFightStage2(RoyalWarStatus status) {
            return status == RoyalWarStatus.Fight1S2 || status == RoyalWarStatus.Fight2S2 || status == RoyalWarStatus.Fight3S2;
        }

        public static boolean inFightStage3(RoyalWarStatus status) {
            return status == RoyalWarStatus.Fight1S3 || status == RoyalWarStatus.Fight2S3 || status == RoyalWarStatus.Fight3S3;
        }

    }

    public static enum RoyalWarStagePassOut implements GameEnum {

        NotJoin(0), // 未参加
        Join1(1), // 进入第一阶段
        Join2(2), // 进入第二阶段
        Join3(3), // 进入第三阶段
        ;

        private final int id;

        private RoyalWarStagePassOut(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }

        public static final Map<RoyalWarStatus, RoyalWarStagePassOut> UpJoinMap = ImmutableMap.<RoyalWarStatus, RoyalWarStagePassOut> builder()//
                .put(RoyalWarStatus.Fight1S2, Join1).put(RoyalWarStatus.Fight2S2, Join1).put(RoyalWarStatus.Fight3S2, Join1)//
                .put(RoyalWarStatus.Fight1S3, Join2).put(RoyalWarStatus.Fight2S3, Join2).put(RoyalWarStatus.Fight3S3, Join2).build();

        public static final Map<RoyalWarStatus, RoyalWarStagePassOut> PreJoinMap = ImmutableMap.<RoyalWarStatus, RoyalWarStagePassOut> builder()//
                .put(RoyalWarStatus.Fight1S1, Join1).put(RoyalWarStatus.Fight2S1, Join1).put(RoyalWarStatus.Fight3S1, Join1)//
                .put(RoyalWarStatus.Fight1S2, Join2).put(RoyalWarStatus.Fight2S2, Join2).put(RoyalWarStatus.Fight3S2, Join2)
                .put(RoyalWarStatus.Fight1S3, Join3).put(RoyalWarStatus.Fight2S3, Join3).put(RoyalWarStatus.Fight3S3, Join3).build();

    }

    public static enum RoyalWarCategory implements GameEnum {
        Prepare(1), // 准备期邮件
        FightStart(2), // 战斗首次开启
        UpGrade(3), // 阶段首次晋级成功
        UpGradeWithoutReward(4), // 晋级成功 无奖励
        Out(5), // 淘汰邮件
        FinishedUnrewardTask(6), // 任务未领取奖励
        UserTop10(7), // 个人前十告知邮件
        JoinReward(8), // 参与奖励
        RankReward(9), // 排名奖励
        ReturnItem(10), // 返回道具
        StageEnd(11), // 单场结束
        ;

        private final int id;

        private RoyalWarCategory(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }
    }

    public enum FighterStatus implements GameEnum {
        inactive(0),
        active(1);

        static {
            IdEnum.check(FighterStatus.class);
        }

        private final int id;

        FighterStatus(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return id;
        }
    }

    public enum FighterSkillType implements GameEnum {
        active(1),
        passive(2);

        static {
            IdEnum.check(FighterSkillType.class);
        }

        private final int id;

        FighterSkillType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return id;
        }
    }

    public enum NewMiniGameUnlockType implements GameEnum {
        finishBeforeLevel(0),
        cityReachLevel(1), // 主城等级达到XX

        passSpecialLevel(2), // 通过特定id关卡
        enhanceReachLevel(5), // 割草活动强化等级
        // 泰坦战力达到X
        titanPower(7), 
        // 装置战力达到X
        equipPower(8),
        // 战机战力达到X
        fighterPower(9),
        ;

        private final int id;

        NewMiniGameUnlockType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return id;
        }
    }

    public enum PanelType implements GameEnum {
        Decorate(1),
        Suit(2),
        Community(3),
        // 新主城新兵种宣传
        City(4),
        Celebration(5),
        HeroSkin(6),
        ;

        private final int id;

        PanelType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return id;
        }

        static {
            IdEnum.check(PanelType.class);
        }
    }

    public enum EmergencyTrainingLog implements GameEnum {
        REFRESH_TASK(1),
        ACCEPT_TASK(2),
        COMPLETE_TASK(3),
        EXPIRE_TASK(4),
        GIVE_UP_TASK(5),
        USE_ITEM(6),
        UPGRADE_WARPLANE(7),
        UPGRADE_TITAN(8),
        KILL_MONSTER(9),
        ;

        private final int id;
        
        EmergencyTrainingLog(int id) {
            this.id = id;
        }
        
        @Override
        public int id() {
            return id;
        }
        
        static {
            IdEnum.check(EmergencyTrainingLog.class);
        }
    }

    public enum EmergencyTrainingItemType implements GameEnum {
        BOMB(1), // 秒杀一个镜像
        BUFF(2), // (骰子)随机3个BUFF分组给玩家三选一
        SOLDIER_INCREASE(3), // 兵力扩编
        SOLDIER_REDUCTION(4), // 多镜像杀手
        BUFF_ENHANCE_FORCE(6), // (强化针剂)在下场战斗中,增加全军攻击力
        BUFF2(7), // (弹药箱)随机一个BUFF分组并自动使用
        SOLDIER_INCREASE_PREFERENCE(8), // 按成长偏好扩编
        ;
        
        private final int id;
        
        @Override
        public int id() {
            return id;
        }
        
        EmergencyTrainingItemType(int id) {
            this.id = id;
        }
        
        static {
            IdEnum.check(EmergencyTrainingItemType.class);
        }
    }

    public enum EmergencyTrainingTip implements GameEnum {
        // 有未领取的任务奖励
        taskRewards(1),
        ;

        static {
            IdEnum.check(EmergencyTrainingTip.class);
        }

        private final int id;

        EmergencyTrainingTip(final int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return id;
        }
    }

    public enum EmergencyTrainingEventType implements GameEnum {
        UNKNOWN(-1),
        // 副官技能
        HERO_SKILL(1),
        // 道具
        ITEM(2),
        // 兵力增加总单位数/随机分配
        SOLDIER_INCREASE(3),
        // 兵力降低总单位数/随机分配,
        SOLDIER_REDUCTION(4),
        // 地图扩充
        EXPANDED_MAP(5),
        ;
        static {
            IdEnum.check(EmergencyTrainingEventType.class);
        }

        private final int id;

        EmergencyTrainingEventType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return id;
        }

        public static EmergencyTrainingEventType get(int id) {
            return Arrays.stream(values()).filter(t -> t.id == id).findAny().orElse(null);
        }
    }

    public enum EmergencyTrainingTaskType implements GameEnum {
        notFound(-1),
        getFood(1),
        getOil(2),
        slayMonsters(3),
        allianceContribute(4),
        allianceHelp(5),
        getSteel(6),
        getMineral(7),
        buildingSpeedUp(8),
        recruitmentSpeedUp(9),
        researchSpeedUp(10),
        healingSpeedUp(11),
        meldMaterials(12),
        increaseVIPPoints(13),
        useFleetSpeedUp(14),
        useBlueOfficerFragment(15),
        eliteRecruit(16),
        spendGold(17),
        useOfficerXP(18),
        useOfficerSkillXPBook(19),
        purchasePack(20),
        usePurpleOfficerFragment(21),
        usePowerOre(22),
        useTitanXP(23),
        useExtensionComponents(24),
        useTitanSkillXP(25),
        useTitanEvolveMaterial(26),
        uesBabyIntimacyItem(27),
        useTitanEquipMaterial(28),
        useTitanEquipChip(29),
        useWarplaneEnergySource(30),
        useWarplaneAlloy(31),
        useWarplaneBlueprint(32),
        useWarplaneComponent(33),
        useWarplaneDataModule(34),
        ;
        static {
            IdEnum.check(EmergencyTrainingTaskType.class);
        }

        private final int id;

        EmergencyTrainingTaskType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return id;
        }

        public static EmergencyTrainingTaskType get(int id) {
            return Arrays.stream(values()).filter(t -> t.id == id).findAny().orElse(null);
        }
    }

    public enum EmergencyTrainingNodeType implements GameEnum {
        DEFAULT(-1), NULL(0), // 未选择类型
        MONSTER(1), BUFF(2), ENLARGE_TROOP(3), HOSPITAL(4),
        TITAN_UPGRADE(5), WARPLANE_UPGRADE(6),
        RANDOM_EFFECT(7), // 从1-6中随机
        SHOP(8), TREASURE(9),
        RANDOM_EVENT(10), // 区别于7，可能是后续新增的一些对话选项之类的随机事件

        ;

        private final int id;

        EmergencyTrainingNodeType(int id) {
            this.id = id;
        }
        @Override
        public int id() {
            return id;
        }
    }

    public enum EmergencyTrainingGraphType implements GameEnum {
        DEFAULT(0), START(1), END(2)
        ;

        private final int id;
        EmergencyTrainingGraphType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return id;
        }
    }

    public enum EmergencyTrainingMapStatus implements GameEnum {
        CLOSE(0), OPEN(1), INIT(2), REWARDED(3)
        ;
        private final int id;
        EmergencyTrainingMapStatus(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return id;
        }
    }
    
    public enum SuperCarnivalBuildingStatus implements GameEnum {
        canAttack(0),//可进攻
        truce(1),//休战中
        scoreZero(2),//已攻破
        occupy(3) // 占领中
        ;

        private final int id;
        SuperCarnivalBuildingStatus(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return id;
        }
    }

    public static enum DeviceXpType implements GameEnum {

        RallyRuins(1), RemKill(2), Donate(3);

        static {
            IdEnum.check(DeviceXpType.class);
        }

        private final int id;

        private DeviceXpType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }

        public static int getDeviceXp(DeviceXpType type) {
            switch (type) {
                case RallyRuins:
                    return 10;
                case RemKill:
                    return 5;
                case Donate:
                    return 1;
            }
            return 0;
        }

    }

    public enum ExpireNotificationType implements GameEnum {
        ActivityExpireNotification(1),
        ItemExpireNitification(2);

        private final int id;
        ExpireNotificationType(int id) { this.id = id; }

        @Override
        public int id() {
            return id;
        }
    }

    public enum RoyalWarScoreType implements GameEnum {

        PvpAttack(1),
        PvpDefend(2),
        npc(3),
        ItemRw6(4);

        private final int id;
        RoyalWarScoreType(int id) { this.id = id; }

        @Override
        public int id() {
            return id;
        }

    }

    public enum ShareToType implements GameEnum {

        World(1),
        Alliance(2),
        GiveFlower(3);

        private final int id;
        ShareToType(int id) { this.id = id; }

        @Override
        public int id() {
            return id;
        }
    }

    public enum ActivityTaskStatus implements GameEnum {

        unfinished(1),
        finished(2),
        rewarded(3);

        private final int id;
        ActivityTaskStatus(int id) { this.id = id; }

        @Override
        public int id() {
            return id;
        }
    }

    public enum GiveFlowerTipType implements GameEnum {

        MileStone(1),
        Record(2),
        Charm(3),
        MileStoneNew(4),
        CharmNew(5);

        private final int id;
        GiveFlowerTipType(int id) { this.id = id; }

        @Override
        public int id() {
            return id;
        }
    }

    public enum GiveFlowerNoticeType implements GameEnum {

        Normal(0),

        Special(1),
        SuperSpecial(2);

        static {
            IdEnum.check(GiveFlowerNoticeType.class);
        }

        private final int id;
        GiveFlowerNoticeType(int id) { this.id = id;}

        @Override
        public int id() {
            return id;
        }
    }

    public enum SurvivalWarLog implements GameEnum {
        buyItem(0),
        useItem(1),
        // 侦查
        spy(2),
        // 空投
        airDrop(3),
        // 治疗
        healHospital(4),
        // 治疗加速
        healSpeedUp(5),
        // 行军加速
        marchSpeedUp(6),
        // 召回
        recall(7),
        alliLadderScore(8),
        userLadderScore(9),
        // 鼓舞 充能
        inspire(10),
        // 返还道具
        restitution(11),
        ;

        private final int id;

        SurvivalWarLog(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return id;
        }

        static {
            IdEnum.check(SurvivalWarLog.class);
        }
    }
    
    public enum SurvivalWarBuyLog implements GameEnum {
        forFree(0),
        // 本轮aoz币总消耗
        costAozCoin(1),
        // 本轮金条总消耗
        costMojo(2),
        // 本轮代币总消耗
        costCoin(3),
        // 购买侦查次数
        spy(4),
        airDrop(5),
        marchSpeedUp(6),
        ;

        private final int id;

        SurvivalWarBuyLog(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return id;
        }

        static {
            IdEnum.check(SurvivalWarBuyLog.class);
        }
    }

    public enum SurvivalWarRoundStage implements GameEnum {
        unknown(0),
        // 调时阶段
        chooseTime(1),
        // 准备阶段-匹配中
        prepare(2),
        // 准备阶段-准备中(匹配结果已出)
        standby(3),
        // 比赛阶段
        fight(4),
        // 展示阶段
        show(5),
        // 所有轮次结束
        end(6),
        ;

        static {
            IdEnum.check(SurvivalWarRoundStage.class);
        }

        private final int id;

        SurvivalWarRoundStage(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return id;
        }

        public boolean isInStage(BooleanSupplier condition) {
            return condition.getAsBoolean();
        }
    }

    public static enum SurvivalWarStatus implements GameEnum {
        Wait(0), Fight(1),waitFinish(2),Finish(3);

        static {
            IdEnum.check(SurvivalWarStatus.class);
        }

        private final int id;

        private SurvivalWarStatus(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }

    }
    
    public static enum SurvivalTaskStatus implements GameEnum {

        Init(0), Finish(1), Reward(2);

        static {
            IdEnum.check(SurvivalTaskStatus.class);
        }

        private final int id;

        private SurvivalTaskStatus(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }

    }

    public static enum SurvivalMailCate implements GameEnum {

        SeasonStart(0), // 赛季开始
        SeasonStartRank(1), // 赛季初始段位
        MatchSucc(2), // 匹配成功
        MatchFail(3), // 匹配失败
        WarPreFight(4), // 战斗前30分钟准备邮件
        WarFight(5), // 战斗开始后的邮件
        AlliRank(6), // 联盟排名奖励
        UserRank(7), // 个人排名奖励
        UnrewardTask(8), // 发送已经完成但是没有领取的奖励
        LadderRank(9), // 赛季排名
        StarUpgrade(10), // 升星升段
        ReturnItem(11),//返还道具
        AlliLadderReward(12),//联盟段位奖励
        UserLadderReward(13),//玩家段位奖励
        RecycleS0Item(14),// 回收先锋赛季的部分道具
        UserRankNew(15), // 新个人排名奖励
        UserScoreReward(16),//玩家积分奖励
        ;

        static {
            IdEnum.check(SurvivalMailCate.class);
        }

        private final int id;

        private SurvivalMailCate(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }

    }

    public enum UnrivaledEmergencyEventStatus implements GameEnum {

        HaveEvent(1),

        Activate(2),

        Completed(3),

        WaitingNext(4),

        AllFinished(5);

        static {
            IdEnum.check(UnrivaledEmergencyEventStatus.class);
        }

        private final int id;
        UnrivaledEmergencyEventStatus(int id) { this.id = id; }

        @Override
        public int id() {
            return id;
        }
    }

    public enum UnrivaledEmergencyRewardStatus implements GameEnum {

        CanNotReward(1),

        CanReward(2),

        HaveRewarded(3);

        static {
            IdEnum.check(UnrivaledEmergencyRewardStatus.class);
        }

        private final int id;
        UnrivaledEmergencyRewardStatus(int id) { this.id = id; }

        @Override
        public int id() {
            return id;
        }
    }

    public enum NewMiniGameLevelType implements GameEnum {

        Normal(0),

        Boss(1),

        Quest(2),

        MonthlyActivity(3),
        // 主题关卡
        Theme(4),
        ;
        static {
            IdEnum.check(NewMiniGameLevelType.class);
        }

        private final int id;
        NewMiniGameLevelType(int id) { this.id = id; }

        @Override
        public int id() {
            return id;
        }
    }

    public enum UnrivaledMonthlyRewardStatus implements GameEnum {

        NotComplete(0),

        Complete(1),

        Reward(2);

        static {
            IdEnum.check(UnrivaledMonthlyRewardStatus.class);
        }

        private final int id;
        UnrivaledMonthlyRewardStatus(int id) { this.id = id; }

        @Override
        public int id() {
            return id;
        }
    }

    public enum UnrivaledMonthlyLogType implements GameEnum {

        BuyActivityCoin(1), // 购买活动币
        BuyActivityItemUseCoin(2), // 使用活动币购买道具
        BuyActivityItemUseGold(3), // 使用金币购买道具
        EnhanceUseCoin(4), // 使用活动币强化
        BuyBattleCountUseGold(5), // 使用金币购买挑战次数
        BuyExtraPosition(6), // 使用活动币购买额外上阵位置
        Rank(7), // 结束时积分排名打点
        UseItem(8), // 使用道具
        Battle(9), // 战斗结束

        RecordScoreError(10); // 记录分数超过配置

        static {
            IdEnum.check(UnrivaledMonthlyLogType.class);
        }

        private final int id;
        UnrivaledMonthlyLogType(int id) { this.id = id; }

        @Override
        public int id() {
            return id;
        }
    }
    
    public enum BattleChatCate implements GameEnum {

        ExpeditionTop16(1), // 远征跨服聊天16强
        ExpeditionTop4(2), // 远征跨服聊天4强
        ExpeditionTop1(3); // 远征跨服聊天第一
        

        static {
            IdEnum.check(BattleChatCate.class);
        }

        private final int id;
        BattleChatCate(int id) { this.id = id; }

        @Override
        public int id() {
            return id;
        }
    }

    public enum ExpeditionSyncBuffType implements GameEnum {

        PrepareAllianceBuff(1), // 远征备战buff
        PrepareAllianceSkill(2); // 远征备战技能


        static {
            IdEnum.check(ExpeditionSyncBuffType.class);
        }

        private final int id;
        ExpeditionSyncBuffType(int id) { this.id = id; }

        @Override
        public int id() {
            return id;
        }
    }

    public enum ExpeditionWarPrepareSkillStatus implements GameEnum {

        NoSkill(1),
        CanUseSkill(2),
        InUseSkill(3);


        static {
            IdEnum.check(ExpeditionWarPrepareSkillStatus.class);
        }

        private final int id;
        ExpeditionWarPrepareSkillStatus(int id) { this.id = id; }

        @Override
        public int id() {
            return id;
        }
    }

    public enum ExpeditionWarPrepareJumpType implements GameEnum {

        InGame(1),
        Web(2),
        ;


        static {
            IdEnum.check(ExpeditionWarPrepareJumpType.class);
        }

        private final int id;
        ExpeditionWarPrepareJumpType(int id) { this.id = id; }

        @Override
        public int id() {
            return id;
        }
    }
}
