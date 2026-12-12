package com.camelgames.doomsdayserver;

import com.camelgames.GameEnum;
import com.camelgames.IdEnum;

/**
 * 服务器端枚举类型，不需要下发给客户端
 * 
 * @author xiewenjie
 * 
 */
public class ServerEnums {
    
    
    public enum TutorialType implements GameEnum {
        /**
         *  1.XX街区关卡通关
            2.XX建筑达到N级
            3.勇士营地招募XX人口士兵
            4.招募英雄X次
            5.采集粮食XX
         */
        STREET_LEVEL_PASS(1, true, true, false),
        UPGRADE_BUILDING(2,true, true, false),
        TotalRecruitInfantry(3,false, false, false),
        RecruitHero(4,false,false,true),
        FarmFood(5,false,false,true),
        UseItem(6,true,true,false),
        ;
        static {
            IdEnum.check(TutorialType.class);
        }
        private final int id;

        private final boolean needCumulative;

        private final boolean useV1;

        private final boolean v1IsGid;

        private TutorialType(int id, boolean useV1, boolean v1IsGid, boolean needCumulative) {
            this.id = id;
            this.needCumulative = needCumulative;
            this.useV1 = useV1;
            this.v1IsGid = v1IsGid;
        }

        @Override
        public int id() {
            return this.id;
        }

        public boolean needCumulative() {
            return this.needCumulative;
        }

        public boolean useV1() {
            return this.useV1;
        }

        public boolean v1IsGid() {
            return this.v1IsGid;
        }

        public static TutorialType getById(int id) {
            for (TutorialType res : TutorialType.values()) {
                if (res.id() == id) {
                    return res;
                }
            }
            return null;
        }
    }

    public static enum CityMoveType implements GameEnum {

        RandomMove(2), // 随机迁城
        AdvanceMove(3), // 高级迁城
        BurnToMove(4), // 被攻打次数过多而迁城
        TerritoryMove(5), // 领地迁城
        CrossKingdomWarKickoutBlankland(6), // 跨服王战清空黑土
        HieronCannon(7), // 联盟大炮
        AllianceMove(8), //联盟迁城，迁到联盟主堡或者盟主附近
        Bootstrap(9), //启动的时候因为冲突迁城
        Login(10), //登录的时候冲突
        BanDeleteCityNode(11),//被ban删除node
        RoyalStageMove(13), // GVG突出重围阶段迁城
        ;

        static {
            IdEnum.check(CityMoveType.class);
        }

        private final int id;

        private CityMoveType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }

    }

    public enum UserTaskProcessType implements GameEnum {

        UpgradeBuilding(117440514, false), // 升级建筑 v1为建筑GID, v2为建筑最大等级
        UpgradeTech(117440516, false), // 升级科技 v1为科技GID, v2为该科技最大等级
        HaveBuilding(117440515, false), // 拥有某建筑数量 v1为建筑物GID，v2为该建筑物数量
        AttackNpcWin(117440517), // 攻击营寨胜利次数 v1无意义, v2为当前攻击 龙穴,营寨,监牢 胜利次数，需累加
        AttackCityWin(117440519), // 攻克其他玩家城市次数 v1无意义, v2为当前攻克其他玩家城市数目，需累加
        KillOtherSolider(117440520), // 消灭其他玩家士兵人口 v1无意义, v2为当前消灭其他玩家士兵人口，需累加
        RecruitSpecifySolider(117440521), // 招募指定士兵 v1为招募士兵的GID,v2为招募的该类型士兵数量,累加
        HaveSolider(117440522), // 拥有士兵 v1无意义, v2为新增士兵数量,需累加
        Power(117440523, false), // 战力 v1无意义, v2为战力值
        TotalRecruitInfantry(117440525), // 勇士营地招募   ---
        TotalRecruitCavalry(117440526), //机械工厂招募 ------- 
        TotalRecruitArcher(117440527), // 科技车间招募-------
//        TotalRecruitMage(117440528), // 累计招募法师
        FarmOil(117440529), // 采集油 v1无意义, v2为数量,需累加
        FarmFood(117440532), // 采集粮食
        FarmIron(117440533), // 采集石料（铁）
        FarmRareEarth(117440534), // 采集（稀土）
        OilProduction(117440530, false), // 木材产量 主城内的产量, v1无意义, v2为产量最大值,记录最大值
        FoodProduction(117440531, false), // 粮食产量
        IronProduction(117440535, false), // 石料产量
        RareEarthProduction(117440536, false),// 铁矿产量
        
        KillZombie(117440604),//消灭僵尸
        DefenceTowerLevel(117440627,false),//防御塔等级
        ZombieSoldierRecruit(117440718), // 累计在生化车间招募$0单位生化丧尸
       
//        JoinAlliance(117440609),//加入一个联盟
//        TransTroops(117440610),//运输部队
//        
//        
//        AllianceDonate(117440613),//联盟捐献
//        AllianceHelp(117440614),//联盟帮助
//        DevelopTech(117440615),//发展科技
//        ExploreCityRuins(117440616),//探索城市废墟
        
        
        ;

        static {
            IdEnum.check(UserTaskProcessType.class);
        }

        private final int id;

        private final boolean needCumulative;

        private UserTaskProcessType(int id) {
            this.id = id;
            this.needCumulative = true;
        }

        private UserTaskProcessType(int id, boolean needCumulative) {
            this.id = id;
            this.needCumulative = needCumulative;
        }

        public boolean isNeedCumulative() {
            return needCumulative;
        }

        @Override
        public int id() {
            return this.id;
        }

    }

    public enum NoticeType implements GameEnum {
        
        AllianceChat(1), // 联盟聊天
        AllianceMail(2), // 联盟邮件
        FinishNormalQueue(3), // 建造队列完成
        FinishGoldQueue(4), // 付费队列结束
        BuildQueueIdle(5), // 建造队列荒废
        TechQueueFinish(6), // 科技升级完成
        TechQueueIdle(7), // 科技队列荒废
        FinishRecurit(8), // 招募完成
        SynthesisSoul(9), // 魂魄合成
        SynthesisEquip(10), // 装备合成
        FarmTroopReturnCity(11), // 部队回城
        SpyTroopReturnCity(12), // 侦察兵回城
        BeSpyed(13), // 被侦查
        AttackBegin(14), // 敌袭开始
        AttackEnd(15), // 敌袭结束
        BeReforcend(16), // 被援助
        NewMail(17), // 新邮件
        NewActivity(18), // 新活动
        RssExplosion(19), // 资源爆仓
        OnlineReward(20), // 在线奖励
        SysNotice(21), // 系统推送
        PeaceShieldWillExpire(22), // 和平守护即将到期
        PeaceShieldExpired(23), // 和平守护已经到期
        AllianceBossOpen(24), // 联盟boss活动开启
        AlliBattleReminder(25), // 盟战提醒
        AlliRaidReminder(26), // 联盟副本提醒
        AttackReturn(27), // 掠夺回城
        AlliVsOpen(28), // 争霸赛开启
        CkWarStart(29), // 远征开始前通知
        AlliancePrivateMsg(30), // 私信通知
        STWarStart(31), // 时空之战
        KWWarStart(32), // 普通王战开启
        AlliBattleReminder15(33), // 巅峰战役开战前15分钟
        CKWarDeclare(34), // 跨服王战宣战成功
        CKWarWin(35), // 跨服王战战斗胜利推送
        LWStart(36), // 蛮荒大陆开启
        UserStaminaFull(37), // user 体力恢复
//        PetStaminaFull(38), // 宠物 体力恢复
        RedPackageSend(39), // 有红包发送
        FogWillExpire(40), // 迷雾即将到期
        FogExpired(41), // 迷雾已经到期
        FoodProductionAddWillExpire(42), // 粮食增产已经到期
        IronProductionAddWillExpire(43), // 铁矿增产已经到期
        StoneProductionAddWillExpire(44), // 石料增产已经到期
        WoodProductionAddWillExpire(45), // 木材增产已经到期
        FarmSpeedWillExpire(46), // 采集加速已经到期
        SeashopRefresh(47), // 海商刷新
        AlliBattleAppointment(48), // 巅峰预约通知
        StartRallyRuins(49), // 盟友召唤遗迹活动
        CallBackOnedayLose(50), CallBackThreedayLose(51), CallBackOtherdayLose(52), Custom(53),
        Coach(55), // 贸易马车
        AlliVoteBegin(56), // 联盟投票开始
        AlliVoteWillEnd(57), // 联盟投票即将关闭
        AttackFarmBegin(58), // 敌袭资源田开始
        AttackFarmEnd(59), // 敌袭资源田结束
        AttackAlliBuildBegin(60), // 敌袭联盟建筑开始
        AttackAlliBuildEnd(61), // 敌袭联盟建筑开始
        WarriorUpgrade(62), // 士兵升级完成
        
        WarriorTreatment(63), // 伤兵治疗完成
        RecruitingHeroes(64), // 英雄招募免费次数刷新
        OpenWorld(66), // 大世界阶段变化
        OpenWorldMission(67), // 大世界任务完成
        DefenseTower(68), // 防御塔升级完成
        CarFactory(69), // 车厂科技研究完成
        AllianceAgenda(71), //联盟日程离线消息
        ComebackPush(72), //离线召回
        InCityWar(73),//城内战斗CD到
        
        ZombiePetExploreFinish(74), // 僵尸宝宝探索完成
        MarchSpeedPackageSend(75), // 有联盟加速礼包发送
        ComebackRewardPush(76), //回归奖励
        autoSMOffLineNotice(77), // 自动打野离线

        SuperCarnivalWarStart(78), //跨服激战
        crossMineRobed(79),
        crossMineOccupy(80),
        valleyOpen(81), // 峡谷活动开启
        ThreeKingdomOpen(82),//三国争霸开始
        RWStart(83),
        SWPreFight(84), // 跑马圈地还有5分钟开始
        ;
        static {
            IdEnum.check(NoticeType.class);
        }

        private final int id;

        private NoticeType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }

        public static boolean isSystemNoticeType(int type) {
            if (type == CallBackOnedayLose.id || type == CallBackThreedayLose.id || type == CallBackOtherdayLose.id || type == Custom.id) {
                return true;
            } else {
                return false;
    }
        }
    }

    public enum MailTextType implements GameEnum {

        Title(1), Content(2);

        static {
            IdEnum.check(MailTextType.class);
        }

        private final int id;

        private MailTextType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }

    }

    public enum DailyTaskType implements GameEnum {

        DailySignIn(117440537), // 每日签到
        CureWounded(117440538), // 伤兵治疗
        AllianceDonate(117440539), // 联盟捐献
        AllianceHelp(117440540), // 联盟帮助
        UpgradeAcademyTech(117440541), // 科技研究
        AttackMonster(117440542), // 挑战怪物
//        SynthMaterial(117440543), // 材料合成
        RecruitHero(117440543),//招募英雄
//        SynthEquip(117440544), // 装备锻造
        UpgradeHeroXP(117440544),//提升一名英雄经验
        UpgradeBuild(117440545), // 建筑升级

        TransportResource(117440546), // 资源援助
        ReinforceSolider(117440547), // 士兵援助
        RecruitWarrior(117440548), // 勇士营地招募   ---
        RecruitArcher(117440549), // 机械工厂招募 ------- 
        RecruitKnight(117440550), // 科技车间招募-------
        
        FarmFood(117440552), // 粮食采集
        FarmOil(117440553), // 木头采集
        FarmIron(117440554), // 石料采集
        FarmRareEarth(117440555), // 铁矿采集

        // 暂时不上
        // FoodProduce(117440556), // 农田产量提升
        // WoodProduce(117440557), // 木材产量提升
        // StoneProduce(117440558), // 石料产量提升
        // IronProduce(117440559), // 铁矿产量提升
        WorshipAllianceFlag(117440560), // 参拜旗帜
        PetAttack(117440589), // 神兽出征
        RemAttack(117440590), // 剿灭叛军
        HieronDonate(117440591), // 神庙捐献
        HighEnergeOreFarm(117440640),//高能矿采集
        AllianceDailyBoss(117440641),//挑战超级丧失
        UpgradeSolider(117440642),//士兵升级
        ZcoinBusiness(117440643),//Z币交易
        SeaShopBusiness(117440644),//黑市交易
        MaterialCompound(117440645),//材料合成
        VisitIsland(117440748),//材料合成

        ;

        static {
            IdEnum.check(DailyTaskType.class);
        }

        private final int id;

        private DailyTaskType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }

    }

    public enum SkillType implements GameEnum {

        RichHarvest(83886360), // 丰收
        StaminaRecover(83886361), // 体力恢复
        FarmSpeedUp(83886362), // 采集增速
        RecallAllTroop(83886363), // 全军召回
        ExpansionTeam(83886364), // 急速扩编
        BattleFieldFirstAid(83886366), // 战场急救
        Massacre(83886396), // 消灭伤兵, 屠戮    
        ;

        static {
            IdEnum.check(SkillType.class);
        }

        private final int id;

        private SkillType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }

        public static boolean isSkill(int gid) {
            for (SkillType s : SkillType.values()) {
                if (s.id == gid) {
                    return true;
                }
            }
            return false;
        }

    }

    public enum MarchTimeType implements GameEnum {

        Calc(1), // 普通行军
        Second_3(2), // 三秒行军
        Now(3), // 立即到
        Reparation(4), // 补偿行军 低于60s
        Second_VideoTest_60(5), Second_VideoTest_65(6), Second_VideoTest_70(7), Second_VideoTest_75(8),;
        ;

        static {
            IdEnum.check(MarchTimeType.class);
        }

        private final int id;

        private MarchTimeType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }

    }

    public enum ReviewPopAction implements GameEnum {
        FirstKillMonster(201326682), // 打怪首杀
        CityLevelUp(201326683), // 城堡等级提升
        AttackVictory(201326684), // 攻城胜利
        DefenceVictory(201326685), // 防守胜利
        ;

        static {
            IdEnum.check(ReviewPopAction.class);
        }

        private final int id;

        private ReviewPopAction(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }

    }

    public enum ReviewPopType implements GameEnum {
        None(0), // 无
        Reject(1), // 拒绝
        RejectTemp(2), // 暂时关闭
        Vote(3), // 已评论
        ;

        static {
            IdEnum.check(ReviewPopType.class);
        }

        private final int id;

        private ReviewPopType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }

    }

    public enum ReviewPopPoint implements GameEnum {
        Resource(1), // 资源积分
        SoliderLevel(4), // 士兵积分
        ;

        static {
            IdEnum.check(ReviewPopPoint.class);
        }

        private final int id;

        private ReviewPopPoint(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }

    }

    public enum ReportType implements GameEnum {
        Topic(0), // 帖子
        TopicComment(1), // 评论
        AllianceChat(2), // 联盟聊天
        SingleMail(3), // 私信
        GroupMail(4), // 联盟组聊
        UserIcon(5), // 头像
        AllianceFlag(6), // 联盟旗帜
        UserName(7), // 举报玩家名字
        UserSignature(8), // 举报玩家签名
        allianceName(9), 
        allianceShortName(10),
        allianceAnnouncement(11); //联盟公告板

        static {
            IdEnum.check(ReportType.class);
        }

        private final int id;

        private ReportType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }

    }

    public enum AlliMissionType implements GameEnum {
        SignIn(117440571), // 联盟成员登录人数
        DonateScore(117440572), // 联盟成员捐献获得联盟总积分
        FarmFood(117440573), // 联盟累计采集粮食总量
        FarmOil(117440574), // 联盟累计采集木材总量
        FarmIron(117440575), // 联盟累计采集铁总量
        FarmRareEarth(117440576), // 联盟累计采集稀土总量
        KillMonster(117440577), // 联盟累计击杀怪物数量
        KillEnemy(117440578), // 联盟累计击杀敌军数量
        RobFood(117440579), // 联盟累计掠夺粮食总量
        RobOil(117440580), // 联盟累计掠夺木材总量
        RobIron(117440581), // 联盟累计掠夺铁总量
        RobRareEarth(117440582), // 联盟累计掠夺稀土总量
        RecruitInfantry(117440583), // 联盟累计勇士营地招募数量
        RecruitCavalry(117440584), // 联盟累计机械工厂招募数量
        RecruitArcher(117440585), // 联盟累科技兵营计招兵数量
        PowerUp(117440587), // 联盟总战力提升
        HelpReq(117440588),// 联盟成员帮助次数
        ;

        static {
            IdEnum.check(AlliMissionType.class);
        }

        private final int id;

        private AlliMissionType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }

    }

    public enum WorldMissionType implements GameEnum {
        //zombieKill(1), // 杀僵尸数量
        cityLevel10Count(2, 8), // 8级主城玩家数量
        cityLevel13Count(3, 10), // 10级主城玩家数量
        cityLevel16Count(4, 12), // 12级主城玩家数量
        cityLevel18Count(5, 15), // 15级主城玩家数量
        allianceTerritory(6), // 联盟领地大小
        refugeeRescue(7), // 援救的难民数量        
        completeStageTask(8,6),//全服完成阶段任务
        recruitSolider(9),//全服招募士兵人口数
        farmResource(10),//采集资源数量  粮、油1：1，铁1：5，稀土1：10
        zombieKill3(11,3),//杀3级僵尸数量
        zombieKill6(12,6),//杀6级僵尸数量
        zombieKill10(13,15),//杀15级僵尸数量
        ;

        static {
            IdEnum.check(WorldMissionType.class);
        }

        private final int id;
        private final int count;

        private WorldMissionType(int id) {
            this.id = id;
            this.count = 0;
        }

        private WorldMissionType(int id, int count) {
            this.id = id;
//            this.count = ConfUtil.getDataLevel(count);
            this.count = count;
        }

        @Override
        public int id() {
            return this.id;
        }

        public int getLevel() {
            return count;
        }

    }

    public enum BattlePassTaskType implements GameEnum {
        ComposeDiamond(117440648),//合成宝石  
        UpgradeDiamond(117440649),//升级宝石   
        ProduceEquip(117440650),//研发装置 
        KilledEnemy(117440651),// 完成$单位兵种杀敌
        AllianceBoss(117440652),//联盟boss 参与 次   超级丧尸
        AllianceRaid(117440653),//末世战场
        AllianceSettle(117440654),//巅峰
        AttackCity(117440655),//攻击敌方城市  次
        MapWorldBossNew(117440656),//末世女王
        AllianceNPC(117440657),////丧尸暴动
        AllianceShop(117440658),//联盟商店 购买 次
        WorldChat(117440659),//世界发言  次
        Pay(117440660), //充值多少黄金
        RecruitHero(117440661),//副官招募  次
        MarchSpeedUp(117440663),//行军加速 次
        DailyTaskScore(117440665), // 日常积分
        TDEndless(117440670), // 塔防无尽模式
        TDShop(117440671), // 无尽模式兑换商店采购
        InviteFriend(117440672),//邀请好友
        ResourceSale(117440673),//购买n次资源特卖
        DungeonExplorer(117440674),//参与地宫探索杀怪
        ;

        static {
            IdEnum.check(BattlePassTaskType.class);
        }

        private final int id;

        private BattlePassTaskType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }

    }

    public enum NewBattlePassTaskType implements GameEnum {
        HeroUpLevel(117440697),//副官升级
        HeroUpStar(117440698),//副官升星
        RecruitHero(117440699),//副官招募  次  不限制初级和高级
        ComposeHeroSkill(117440700),//副官技能合成
        EquipHeroSkill(117440701),//副官技能装备
        ActiveVIP(117440702),//激活vip
        UpLevelVIP(117440703),//升级vip
        OpenGoldQueue(117440704),//开启黄金队列
        BindAccount(117440705),//绑定账号
        ChangeName(117440706),//改名
        DiligenceScore(117440707),//勤政累积积分
        DailyTaskScore(117440708),//日常积分
        UseSkill(117440709),//使用技能
        UseOneKeySpeedUp(117440710),//使用一键加速
        ExchangeGood(117440711),//兑换商店兑换物资
        RallyRunis(117440712), // 和盟友集结废墟
        AllianceHelp(117440713),//联盟帮助
        AllianceDonate(117440714),//联盟捐献
        AllianceGarrison(117440715),//盟友驻防
        AllianceTransResources(117440716),//给盟友运送资源 次
        ;

        static {
            IdEnum.check(NewBattlePassTaskType.class);
        }

        private final int id;

        private NewBattlePassTaskType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }

    }
    
}
