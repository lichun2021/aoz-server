package com.camelgames.doomsdayserver.configs;

import com.camelgames.GameEnum;
import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.service.HeroService;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public enum GlobalType implements GameEnum {

    // city buidling
    // -------------------------------------------------------------------------------------
    cityOilMine(16908291), // 伐木场
    cityIronMine(16908293), // 采石场
    cityRareEarthMine(16908295), // 采矿场
    cityFoodMine(16908297), // 农场
    cityMajorCity(16842755), // 城主府
    cityHospital(16842757), // 医院
    cityAcademy(16842759), // 学院
    cityBarracks(16842761), // 勇士营地兵营
    cityEmbassy(16842765), // 大使馆
    cityStore(16842767), // 地窖
    cityWall(16842769), // 城墙
    cityTrainField(16908299), // 训练场
    cityFirstAid(16908301), // 急救帐篷
    citySoulForge(16842770), // 灵魂熔炉
    cityWarHall(16842772), // 军事大厅
    cityDrillField(16842791), // 战争广场
    cityVehicleFactory(16842780), //车场
    cityCommandCenter(16842781), //指挥部
    cityMachineBarrack(16842782), // 机械兵营
    cityHightechBarrack(16842783), //高科技兵营
    cityDwelling(16908304), //民居
    cityDistributionCenter(16842789), //集散中心
    titanBuilding(16842796),//泰坦建筑

    cityTower(16842774), // 侦查塔
    cityActivityHall(16842775), // 活动殿堂
    cityRedFarm(16908302), // 红土地
    cityMagicCrystalOre(16908303), // 魔晶矿
    zombiePetBuilding(16842794), // 生化研究所
    cityPetDen(16842778), // 神兽巢穴
    cityBlackMarket(16842788),//黑市
    
    DefenceTower1(16842784),//高速机枪
    DefenceTower2(16842785),//火箭炮塔
    DefenceTower3(16842786),//高能炮塔
    DefenceTower4(16842787),//发射架
    citySoliderWeapon(16842797),//士兵装备建筑
    
//    zombiePetBuilding(16842794), //生化研究所
    // resource or
    // --------------------------------------------------------------------------------------------------
    mojo(67174411), // 金币
    freeMojo(67174413), // 绑定金币
    aozCoin(67174445), 
    freeAozCoin(67174446),
    gmAozCoin(67174447),
    food(67174409), // 粮草
    oil(67174403), // 油
    iron(67174405), // 铁
    rareEarth(67174407), // 稀土
    highEnergeOre(67174437), //高能矿石
    wallHp(67174417), // 城防值
    fightPower(67174421), // 战斗力
    stamina(67174423), // 体力
    allianceScore(67240116), // 联盟贡献, 玩家个人的
    xp(67174424), // 玩家经验
    alliancePoint(67240127), // 联盟积分, 记录到联盟
    beck(67240129), // 贝壳
    luckCoin(67174426), // 幸运币
    crystalCoin(67174427), // 水晶币
    militaryXp(67174428), // 军衔经验
    guardianXp(67174429), // 守护之力
    prayerCard(67174430), // 祈愿牌
    petXp(67174431), // 宠物经验
    petStamina(67174432), // 宠物体力
    refugee(67174434), //难民
    zcoin(67240192), // zcoin
    pcoin(67174438),//装置外设原件
    medal(67502263),//末日勋章
    zombieHospitalFluid(67174440), // 生化医院营养液
    endlessCoin(67240218), //无尽币
    
    titanXp(67240272),//泰坦经验道具
    titanEvolveItem(67240276),// 泰坦进化用的储能罐
    titanLiquid(67240278), // 生物改造液，用于改造泰坦躯体
//    itemCastleUpgradePack(67240213), // 城堡礼包

    fighterXp(67240387), // 飞行单位经验道具
    fighterAlloy(67240388), // 飞行单位改装材料
    fighterBluePrint(67240389), // 飞行单位改装材料
    fighterComponent(67240390), // 飞行单位技能升级材料
    // fighterDataModule(67240391), // 飞行单位技能升级材料

    boom(201326689), // 炸弹
    crystalBall(201326690), // 水晶球
    critRate2(201326691), // 暴击倍率*2
    critRate3(201326692), // 暴击倍率*3
    critRate5(201326693), // 暴击倍率*5
    critRate8(201326694), // 暴击倍率*8
    critRate10(201326695), // 暴击倍率*10
    critRate15(201326696), // 暴击倍率*15
    critRate20(201326697), // 暴击倍率*20

    // map building
    // --------------------------------------------------------------------------------------------------
    mapFoodMine(17039363), // 农场
    mapOilMine(17039365), // 伐木场
    mapRareEarthMine(17039367), // 精炼场
    mapIronMine(17039369), // 储石场
    mapMojoMine(17039371), // 宝石矿洞

    mapAdvanceFoodMine(17039373), // 超级农庄
    mapAdvanceOilMine(17039375), // 超级油田
    mapAdvanceRareEarthMine(17039377), // 超级稀土矿场
    mapAdvanceIronMine(17039379), // 超级铁矿场
    mapAdvanceMojoMine(17039381), // 超级宝石矿洞

    mapHighEnergeOreMine(17039428), //高能矿石洞

    mapBuffBuildingJGC(17039423),//军工厂
    mapBuffBuildingJQ(17039424),//军区
    mapBuffBuildingSWSYS(17039425),//生物实验室
    mapBuffBuildingSCCJ(17039426),//生产车间

    mapAllianceCity(16973827), // 联盟主城
    mapAllianceStronghold(16973829), // 联盟要塞
    mapAllianceTechBuilding1(16973831), // 战神殿堂
    mapAllianceTechBuilding2(16973833), // 精灵古树
    mapAllianceTechBuilding3(16973835), // 知识之塔
    mapAllianceFlag(16973837), // 联盟旗帜
    mapAllianceCarnivalCity(16973847),//激战争夺殿
    
    mapNpc1(17039383), // 营寨-aoz:丧尸
    mapNpc4(17039382), // 远古遗迹-aoz:城市废墟
    mapNpc5(17039390), // 水怪-aoz:废弃
    mapNpc5_1(17039392), // 水怪2-aoz:废弃
    mapNpc5_2(17039393), // 水怪3-aoz:废弃
    mapWorldBoss(17039431), //世界Boss
    mapWorldBossNew(17039441), //新的世界boss
    mapCity(17104904), // 玩家城市
    mapKingdom(17170434), // 王城
    mapKingdomTower(17039387), // 王城守护塔
    mapAlliAltar(17039388), // 联盟雕像
    mapActivityNpc(17039389),//活动野怪
    mapActivityNpc_1(17039429), //活动野怪1
    mapActivityNpc_2(17039430), //活动野怪2
    mapActivityNpc_3(17039432),
    mapActivityNpc_4(17039433),
    mapNpc6_1(17039394), // 个人杀怪,单怪物
    mapNpc6_2(17039395), // 个人杀怪,建筑+多部队
    mapNpc7_1(17039434), // 联盟召唤Boss
    mapNpc7_2(170393970), // 联盟召唤Boss,狮鹫
    mapNpc7_3(17039435),
    mapNpc7_4(17039436),
    mapNpc7_5(17039437),
    mapNpc7_6(17039438),
    mapNpcArtifact1(17039397), // 神器怪1
    //    mapNpcArtifact2(17039425), // 神器怪2
    //    mapNpcArtifact3(17039426), // 神器怪3
    //    mapNpcArtifact4(17039427), // 神器怪4
    //    mapNpcArtifact5(17039428), // 神器怪5
    //    mapNpcArtifact6(17039429), // 神器怪6
    mapTreasureMine(17039398), // 藏宝图
    mapNpc8(17039399), // pve剧情
    mapNpc9(17039400), //
    mapViceCityYD(17170435),//副城-永动城
    mapViceCityHJ(17170436),//副城-合金城
    mapViceCityWS(17170437),//副城-沃森城
    mapVisitNPC(17039391), //访问npc
    
    mapExpeditionBaseTower(17170438), // 跨服远征王城
    mapExpeditionBuffTower(17039442), // 跨服远征buff塔
    mapExpeditionWatchTower(17039443), // 跨服远征哨塔
    mapExpeditionMine(17039444), // 跨服远征资源矿

    mapAlliancePortalTower(16973838), // 联盟传送门A
    mapAlliancePortalGate(16973839), // 联盟传送门B
    mapAllianceHieron(16973840), // 联盟神庙/联盟科研所
    mapAllianceHonourGVGBronze(16973841), // GVG青铜像
    mapAllianceHonourGVGSilver(16973842), // GVG白银像
    mapAllianceHonourGVGGolden(16973843), // GVG黄金像

    mapAllianceHonourTkBronze(16973844), // 三国青铜像
    mapAllianceHonourTkSilver(16973845), // 三国白银像
    mapAllianceHonourTkGolden(16973846), // 三国黄金像
    mapAllianceHonourSW1(16973848),
    mapAllianceHonourSW2(16973849),
    mapAllianceHonourSW3(16973850),
    mapAllianceHonourSW4(16973851),
    mapAllianceHonourSW5(16973852),

    mapUraniumMonster(17039445),//铀矿怪

    mapRWNode1(17039447),
    mapRWNode2(17039448),
    mapRWNode3(17039449),
    mapRWNode4(17039450),
    mapRWNode5(17039451),
    mapRWNode6(17039452),
    mapRWNode7(17039453),
    mapRWNode8(17039454),
    mapRWNode9(17039455),
    mapRWNode10(17039456),
    mapRWNode11(17039457),
    mapRWNode12(17039458),
    mapRWNode13(17039459),
    mapRWNode14(17039460),
    mapRWNode15(17039463),
    warriorPupplet(33685506),

    zombiePet1(201326762), //1号宝宝gid
    zombiePet2(201326792), //2号宝宝gid

    lowTrapInTeamRacing(67502303), // 普通绳套
    higTrapInTeamRacing(67502302), // 高级绳套
    foodTeamRacing(67502304), // 雷鸟粮食
    oilTeamRacing(67174439), // 赛车油量
    //speedTunderBird(67174440), // 宠物速度
    scoreTeamRacing(67174443), // 赛车竞技积分

    // item
    // TODO item*ProductionAdd, effect*ProductionAdd, item*Pack这几个变量名千万不能改
    // -----------------------------------------------------------------------------------------------------
    itemFoodProductionAdd(67239955), // 粮食产量加成(天)
    itemRareEarthProductionAdd(67239950), // 稀土矿产量加成(天)
    itemIronProductionAdd(67239945), // 铁产量加成(天)
    itemOilProductionAdd(67239940), // 石油木材产量加成(天)

    itemAttackPlus(67240008), // 攻击加成(天)

    itemBattleNpcAttAsAttacker(67240020), // 攻击药水(分钟) . 需删除
    itemBattleNpcHpAsAttacker(67239997), // NPC血量加成(分钟) 需删除

    itemBuildQueue(67239979), // 建筑队列Buff的id
    itemBuildPermanentQueue(67240299), //永久建筑队列道具Id
    itemFarmSpeed(67239960), // 采集速度加成(天)
    itemVipActive(67239971), // VIP效果激活
    itemFoodConsumptionOff(67239988), // 消耗降低(小时)
    itemHpPlus(67240013), // 血量加成(小时)
    itemFog(67240004), // 战争迷雾(小时)
    itemProtect(67240001), // 和平守护(小时)

    itemMoveCityAdvance(67239983), // 高级迁城
    itemMoveCityRandom(67239982), // 随机迁城
    itemMoveCityAlliance(67240190), //联盟迁移道具
    
    itemSpaceWarTicket(67240302), // 时空迁城门票    
    itemSuperCarnivalWarTicket(67240303), //激战迁城门票 

    itemEWProtect(67240247), // 远征保护
    itemEWFog(67240246), // 远征迷雾
    itemEWAttackScore(536870917), // 战意沸腾 攻击部队造成的伤害提高20%，且获得的个人积分提高10%
    ewAllianceSkill(536870918),//无畏战意，联盟技能

    itemFoodPack(67240110), // 粮食包(基础)
    itemRareEarthPack(67240104), // 稀土矿包(基础)
    itemMojoGiftPackage(67239980), // 金币礼包
    itemIronPack(67240098), // 铁矿包(基础)
    itemOilPack(67240092), // 木材包(基础)
    itemRefugeePack(67240180), // 难民包(基础)
    itemChipPack(67240188), //科技芯片礼包
    itemHighEnergeOrePack(67240191),//高能矿石箱
    pcoinPack(67240205),//外设原件箱

    itemBuildingSpeedup(67240036), // 建筑加速(分钟)
    itemCureSpeedUp(67240050), // 治疗加速(分钟)
    itemRecruitSpeedup(67240064), // 士兵招募加速(分钟)
    itemResearchSpeedup(67240078), // 科技研发加速(分钟)
    itemSpeedUp(67240022), // 通用城建加速
    
    
    itemLWRandomMove(67240167), // 蛮荒迁城
    itemLWExpansionTeam(67240168), // 蛮荒队伍扩编
    itemLWMarchSpeedUp(67240169), // 蛮荒加速
    itemLWTicket(67240170), // 蛮荒大陆门票
    itemLWAttackPlus(67240173), // 蛮荒攻击加成(30分钟)
    itemLWHpPlus(67240174), // 蛮荒血量加成
    
    itemLWProtect(67240175), // 蛮荒保护
    itemLWFog(67240176), // 蛮荒迷雾

    itemMoveInnerBuilding(67239995), // 移动建筑
    itemChangeUserAvatar(67239986), // 更换头像
    itemChangeUserName(67239984), // 领主改名
    itemMarchSpeepUp(67239999), // 行军加速
    itemRecall(67240019), // 行军召回
    itemSoliderCard(67436547), // 士兵卡
    itemZombieSoliderCard(67436564), // 生化士兵卡
    itemStaminaWater(67240118), // 体力药水
    itemResetUserTech(67239981), // 角色科技重置
    itemVipPoint(67239974), // VIP成长点
    itemWallHpRecoverCount(67239993), // 增加城防值
    itemWithdrawalCard(67240119), // 撤兵牌
    itemStopBurningThenRecoverHp(67240123), // 联盟建筑灭火并恢复最大值
    itemWarHorn(67240124), // 荣耀之剑, 用于升级军事大厅
    itemLuckyDraw(67240203), //大转盘活动抽奖道具
    itemRallyRecall(67240125), // 集结撤军
    itemUserXpCard(67240126), // 获得玩家经验
    itemHeroXpCard(67240177), // 英雄经验道具
    itemHeroCommonRecruit(67240178), //普通招募令 
    itemHeroSeniorRecruit(67240179), //高级招募令
    itemHeroSkillXpCard(67240181), // 英雄技能经验道具
    itemMaterialCard1(67436553), // 材料宝箱（优秀）
    itemMaterialCard2(67436554), // 材料宝箱（精良）
    itemExpansionTeam(67240128), // 队伍扩编
    itemExpansionTeam2(67240172), // 高级队伍扩编
    itemMoveCityInTerritory(67240130), // 领地迁城
    itemLuckyCoinPack(67240131), // 幸运币
    itemCrystalCoinPack(67240132), // 水晶币
    itemMutton(67240136), // 羊肉
    itemCookie(67240137), // 糕点
    itemFruit(67240138), // 水果
    itemExpiredBox(67240139), // 过期宝箱
    itemWarBroadcast(67240140), // 战争广播
    itemSpyEye(67240141), // 侦查之眼
    itemResBox(67240142), // 资源宝箱
    itemMagicCrystal(67174441), // 魔晶石 铀矿
    itemMagicCrystalProductionAdd(67240145), // 魔晶矿提升(1天)
    itemTowerParts(67240146), // 炮塔配件
    itemPetStaminaWater(67240147), // 神兽活力药水
    itemPetSkillXpCard(67240148), // 宠物经验丹
    itemPetSkillBox(67240149), // 宠物技能宝箱
    itemSummonMonster(67240193), // 召唤水晶
    itemTreasureMap(67240153), // 藏宝图召唤道具
    itemTreasureMapBox(67240154), // 藏宝图宝箱
    itemTreasureMapFrag(67698704), // 藏宝图召唤道具碎片
    itemCityLevel(67436561), //道具城市礼包
    audioVisualRestrictedGiftBag(67436562), //视听者限定礼包
    newPlayerLimitedGiftBox(67436563),//新玩家限定礼盒
    itemTitanStaminaWater(67240273), // 泰坦活力药水
    itemTitanBox(67240281),//泰坦神秘金属箱
    itemChooseBox(67240282),//自选道具
    itemTitanSkinChipBox(67240401), // 泰坦皮肤碎片宝箱
    itemHeroSkinBox(67240409), // 副官皮肤碎片宝箱

    itemUnrialedMonthlyCoin(67240410), // 割草月度活动coin
    itemResourceProtect(67240413), // 新号资源保护
    
    digTreasureNormalShovel(67240415), // 挖宝活动 银铲子
    digTreasureSeniorShovel(67240416), // 挖宝活动 金铲子

    itemBadgeBox(67240155), // 纹章宝箱
    itemFastNpc(67240156), // 狩猎急行军
    itemSuitBox1(67240157), // 冬季恋歌装饰套装
    itemSuitBox2(67240158), // 幽灵古堡装饰套装
    itemBubbleBox1(67240159), // 聊天气泡宝箱（小)
    itemBubbleBox2(67240160), // 聊天气泡宝箱（中）
    itemCityBox1(67240161), // 城堡特效宝箱（小）
    itemCityBox2(67240162), // 城堡特效宝箱（中）
    itemTextTicker(67240163), // 高音喇叭
    itemAttackPlus2(67240164), // 高级攻击加成(1小时)
    itemHpPlus2(67240165), // 高级血量加成(1小时)
    itemShopinFree(67240166), // 资源特卖祈福道具
    itemHeroSkillBox(67240182), //英雄节能宝箱
    itemHeroPieceBox(67240183), //英雄碎片宝箱
    itemBlueHeroPieceBox(67240244), //蓝色英雄碎片宝箱
    itemAttackWorldBoss(67240194), //攻击世界boss效果加成道具
    itemLuckyBox(67240195),//幸运宝箱
    itemAllianceGifts1(67240196),//小额礼包联盟礼物
    itemAllianceGifts2(67240197),//中额礼包联盟礼物
    itemAllianceGifts3(67240198),//大额联盟礼物
    itemLuckyBox2(67240199),//幸运宝箱2
    itemLuckyBox3(67240200),//幸运宝箱3
    itemLuckyBox4(67240202),//变异蠕虫血清道具
    fireworksCard(67240253),//烟花卡使用后随机给道具
    diamondBox1(67240208), // 装置外设宝箱1
    diamondBox2(67240209), // 装置外设宝箱2
    diamondBox3(67240210), // 装置外设宝箱3
    diamondBox4(67240211), // 装置外设宝箱4
    diamondBox5(67240212), // 装置外设宝箱5
    diamondBox6(67240213), // 装置外设宝箱6
    diamondBox7(67240214), // 装置外设宝箱7
    diamondBox8(67240215), // 装置外设宝箱8
    diamondBox9(67240216), // 装置外设宝箱9
    badgeBox1(67240347),
    badgeBox2(67240348),
    badgeBox3(67240349),
    badgeBox4(67240350),
    
    
    lottery10Coin(67240217),//小丑抽奖券
    itemLuckyBoxGold(67240220),//随机黄金宝箱
    itemLuckyBoxMagicCrystal(67240233),//随机魔晶矿
    
    itemZombiePetHeal(67240221),//治疗僵尸宝宝的生化仪器
    
    itemCrossLaba(67240222), //跨服拉霸道具

    itemZombiePetIntimacy1(67240223),//治疗僵尸宝宝的生化仪器
    itemZombiePetIntimacy2(67240224),//治疗僵尸宝宝的生化仪器
    itemZombiePetIntimacy3(67240225),//治疗僵尸宝宝的生化仪器
    itemZombiePetIntimacy4(67240226),//治疗僵尸宝宝的生化仪器
    itemZombiePetIntimacy5(67240227),//治疗僵尸宝宝的生化仪器

    itemDecorateChrisTree1(67240237),//组合活动道具1
    itemDecorateChrisTree2(67240238),//组合活动道具2
    itemDecorateChrisTree3(67240239),//组合活动道具3
    itemDecorateChrisTree4(67240240),//组合活动道具4
    itemDecorateChrisTree5(67240292),//组合活动道具5
    itemDecorateChrisTree6(67240293),//组合活动道具6
    itemDecorateChrisTree7(67240294),//组合活动道具7
    itemDecorateChrisTree8(67240296),//组合活动道具8
    itemDecorateChrisTree9(67240297),//组合活动道具9
    itemDecorateChrisTree10(67240298),//组合活动道具10
    itemDecorateChrisTree11(67240321),//组合活动道具11
    itemDecorateChrisTree12(67240322),//组合活动道具12
    itemDecorateChrisTree13(67240323),//组合活动道具13
    itemDecorateChrisTree14(67240325),//组合活动道具14
    itemDecorateChrisTree15(67240326),//组合活动道具15
    itemDecorateChrisTree16(67240327),//组合活动道具16
    itemDecorateChrisTree17(67240330),//组合活动道具17 船锚
    itemDecorateChrisTree18(67240331),//组合活动道具18 船舵
    itemDecorateChrisTree19(67240332),//组合活动道具19  罗盘
    itemDecorateChrisTree20(67240336),//组合活动道具20 精灵马
    itemDecorateChrisTree21(67240338),//组合活动道具21   提灯
    itemDecorateChrisTree22(67240337),//组合活动道具22  魂火
    itemDecorateChrisTree23(67240339),//束能炮
    itemDecorateChrisTree24(67240340),//感应器
    itemDecorateChrisTree25(67240341),//魂石
    itemDecorateChrisTree26(67240344),//羽毛 
    itemDecorateChrisTree27(67240345),//南瓜
    itemDecorateChrisTree28(67240346),//烤火鸡
    itemDecorateChrisTree29(67240352),//冬青花环
    itemDecorateChrisTree30(67240353),//圣诞袜 
    itemDecorateChrisTree31(67240354),//礼盒
    itemDecorateChrisTree32(67240360),// 爱心气球
    itemDecorateChrisTree33(67240361),// 爱心蛋糕
    itemDecorateChrisTree34(67240362),// 玫瑰花
    itemDecorateChrisTree35(67240363),// 水壶 
    itemDecorateChrisTree36(67240364),// 急救箱 
    itemDecorateChrisTree37(67240365),// 指南针
    itemDecorateChrisTree38(67240393),// 粒子炮
    itemDecorateChrisTree39(67240394),// 振金护罩
    itemDecorateChrisTree40(67240395),// 推进器
    
    itemHalloween1(67240405), // 糖果
    itemHalloween2(67240406), // 眼球巧克力
    itemHalloween3(67240407), // 蝙蝠饼干
    
    // 城堡特效道具
    itemCityEffect1(67567618),
    itemCityEffect2(67567619),
    itemCityEffect3(67567621),
    itemCityEffect4(67567622),
    itemCityEffect5(67567623),
    itemCityEffect6(67567625),
    itemCityEffect7(67567626),
    itemCityEffect8(67567627),
    itemCityEffect9(67567628),
    itemCityEffect10(67567629),//67567629城堡icon-侏罗纪乐园
    itemCityEffect11(67567630), //致命环礁
    itemCityEffect12(67567631), //bp赛季8 城堡icon-缤纷夏日
    itemCityEffect13(67567632), //bp赛季9 城堡icon-辉煌之翼
    itemCityEffect14(67567633),//城堡icon-枫武者
    itemCityEffect15(67567635), // 21年bp赛季03 城堡icon-废土燃炉
    itemCityEffect16(67567634), // 新转盘大奖，城市皮肤：不夜城
    itemCityEffect17(67567638), 
    itemCityEffect18(67567639), // 21年-BP赛季09三周年 城堡icon-钢铁雄鹰
    itemCityEffect19(67567640), // 团购活动主城皮肤
    itemCityEffect20(67567641),
    itemCityEffect21(67567642), //四周年城堡皮肤
    itemCityEffect22(67567643), // 吃鸡城堡皮肤
    itemCityEffect23(67567644), // 紧急特训城堡皮肤
    itemCityEffect25(67567645), // 送花活动城堡
    itemCityEffect24(67567646), // 五周年城堡
    // 红包
    itemRegPackage(67240152),

    // 挂饰
    itemCityDecoration1Auto(68485122),
    itemCityDecoration3(68485123),
    itemCityDecoration2(68485124),
    itemCityDecoration4(68485125),
    
    // 头像框
    itemIconBoxEffect1(67240201),
    itemIconBoxEffect2(67240219),
    itemIconBoxEffect3(67240231),
    itemIconBoxEffect4(67240234),
    itemIconBoxEffect5(67240235),
    itemIconBoxEffect6(67240241),
    itemIconBoxEffect7(67240243),
    itemIconBoxEffect8(67240245),
    itemIconBoxEffect9(67240252),
    itemIconBoxEffect10(67240254), //bp赛季8 头像框icon
    itemIconBoxEffect11(67240260), //bp赛季9 头像框icon
    itemIconBoxEffect12(67240265), //bp赛季10 头像框icon
    itemIconBoxEffect13(67240268), //红叶头像框
    itemIconBoxEffect14(67240269),
    itemIconBoxEffect15(67240301), // 21年bp赛季03 头像框icon
    itemIconBoxEffect16(67240304), // 新转盘活动，大奖头像框
    itemIconBoxEffect17(67240335), // 开拓者头像框
    itemIconBoxEffect18(67240333), // 21年-BP赛季09三周年 头像框icon
    itemIconBoxEffect19(67240334), // 组队赛车 头像框icon
    itemIconBoxEffect20(67240351), // GVG 个人积分头像框icon
    itemIconBoxEffect21(67240366), // 团购活动 个人排行榜头像框
    itemIconBoxEffect22(67240386), // 四周年头像框
    itemIconBoxEffect23Auto(67829781), // 网页支付头像框
    itemIconBoxEffect24(67240404), // 五周年头像框
    //烟花
    itemFireworkEffect1(67240248),
    itemFireworkEffect2(67240249),
    itemFireworkEffect3(67240250),
    itemFireworkEffect4(67240251),
    itemFireworkEffect5(67240255),
    itemFireworkEffect6(67240256),
    itemFireworkEffect7(67240261),
    itemFireworkEffect8(67240262),
    itemFireworkEffect9(67240270),
    itemFireworkEffect10(67240271),
    itemFireworkEffect11(67240295),
    itemFireworkEffect12(67240367),

    //泰坦装备合金
    titanEquipmentMetal(67240368),
    titanEquipmentChip(67240369),

    //联盟主城皮肤
    itemAllianceCityEffect1(68091906),

    //联盟旗帜皮肤    
    itemAllianceFlagEffect1(68157442),
    
    //联盟旗帜特效
    itemAllianceFlagIcon1(68419592),
    itemAllianceFlagIcon2(68419593),
    itemAllianceFlagIcon3(68419594),
    itemAllianceFlagIcon4(68419595),
    
    // 联盟主城特效
    itemAllianceCityEffectSkin1(68419586),
    itemAllianceCityEffectSkin2(68419588),
    itemAllianceCityEffectSkin3(68419590),
    
    // 服务器首都特效
    itemServerEffectSkin1(68419587),
    itemServerEffectSkin2(68419589),
    itemServerEffectSkin3(68419591),

    //地牢探索攻击加成道具
    itemAttackDungeonMonster(67240263),
    itemAddDungeonHp(67240264),
    itemDungeonPack2(134221085),

    itemInCityWarActivityItem1(67240259), //城内战活动道具巨炮合金gid
    itemInCityWarActivityItem2(67240266), //城内战活动道具巨炮原件gid
    
    // 联盟寻宝道具
    itemAllianceTreasureMap(67240267), // 联盟寻宝的藏宝图
    
    // 打怪额外掉落道具
    itemDetectorFragment(67698693), // 侦测仪碎片
    
    // 聊天特效道具
    itemChatEffect1(67633154), itemChatEffect2(67633155), itemChatEffect3(67633156), itemChatEffect4(67633157), itemChatEffect5(67633164), itemChatEffect6(67633165), itemChatEffect7(67633167), itemChatEffect8(
            67633166), itemChatEffect9(67633158), itemChatEffect10(67633159), itemChatEffect11(67633161), itemChatEffect12(67633163),
    itemChatEffect13(67633168),itemChatEffect14(67633169),itemChatEffect15(67633170),itemChatEffect16(67633171),itemChatEffect17(67633172),
    itemChatEffect18(67633173),
    itemChatEffect19(67633174),
    itemChatEffect20(67633175), //bp赛季8 气泡窗icon
    itemChatEffect21(67633176), //bp赛季9 气泡窗icon
    itemChatEffect22(67633177), //bp赛季10 气泡窗icon
    itemChatEffect23(67633178), //红叶气泡窗
    itemChatEffect24(67633179), 
    itemChatEffect25(67633180), // 21年bp赛季03 气泡窗icon
    itemChatEffect26(67633181), // 21年-BP赛季09三周年 气泡窗icon
    itemChatEffect27(67633182), // 团购活动聊天气泡
    itemChatEffect28(67633184), // 四周年聊天气泡
    itemChatEffect29Auto(67633185), // 网页支付聊天气泡
    itemChatEffect30(67633186), // 五周年聊天气泡
    
    // 称号特效道具
    itemTitlePresident(67960834),
    itemTitleGovernor(67960835),
    itemTitleStrongCommander(67960836),
    itemTitleEliteCommander(67960837),
    itemTitleSuitEffect1(67960838),// 战神
    itemTitleSuitEffect2(67960839), //星主
    itemTitleSuitEffect3(67960840), //末日征服者
    itemTitleSuitEffect4(68288517), 
    itemTitleSuitEffect5(67960845),//先锋指挥官

    itemTitleSpaceWarStrongCommander(67960841), //跨服时空大循环 时空霸主
    itemTitleSuperCarnivalStrongCommander(67960842), //跨服激战大循环 激战之王
    itemTitleSpaceWarEliteCommander(67960843), //跨服时空大循环 时空勇士
    itemTitleSuperCarnivalEliteCommander(67960844), //跨服激战大循环 激战勇士
    itemTitleCatchFish(67960846), // 捕鱼铭牌
    itemTitleInCityWar(67960847), // 城内战 末日炮手
    itemTitleReceiveFlower(67960848), // 收花称号
    itemTitleGiveFlower(67960849), // 送花称号

    //行军皮肤道具
    itemMarchSkin1(68026370),
    itemMarchSkin2(68026371),
    itemMarchSkin3(68026372),
    itemMarchSkin4(68026373),
    itemMarchSkin5(68026374),
    itemMarchSkin6(68026375),
    itemMarchSkin7(68026376),
    itemMarchSkin8(68026377), //小咬牙
    itemMarchSkin9(68026378), //bp赛季8 车队icon-逐浪
    itemMarchSkin10(68026379),//bp赛季9 车队icon-黄金旗舰
    itemMarchSkin11(68026380),//bp赛季10 车队icon-地狱火
    itemMarchSkin12(68026381),//大吉丸
    itemMarchSkin13(68026382),//绯红铃鹿
    itemMarchSkin14(68026384), // 21年bp赛季03 车队icon-见证者
    itemMarchSkin15(68026383), // 新转盘活动大奖，行军皮肤：豪车
    itemMarchSkin16(68026387), //【联盟赏金】车队添加
    itemMarchSkin17(68026388), //21年-BP赛季09三周年 车队icon-自由之翼
    itemMarchSkin18(68026389), //赛车奖励头像框
    itemMarchSkin19(68026390), // 团购活动车队皮肤
    itemMarchSkin20(68026391),
    itemMarchSkin21(68026392),//四周年车队皮肤
    itemMarchSkin22(68026393), // 吃鸡行军队列皮肤
    itemMarchSkin23(68026394), // 紧急特训车队皮肤
    itemMarchSkin25(68026395), // 送花皮肤
    itemMarchSkin24(68026396), // 五周年车队

    ChallengerBox(67240232),//挑战者宝箱
    ChallengerBox1(67240236), //挑战者宝箱

    // 联盟红包 start
    AllianceMarchSpeedGift(67240228),//行军加速红包
    AllianceMoveCityGift(67240242),//高级迁城红包
    AllianceExpeditionGift(67240315), // 远征限定红包
    AllianceCarnivalGift(67240316), // 激战限定红包
    AllianceSpaceGift(67240317), // 时空限定红包
    AllianceLegendWarGift(67240318), // 无主之地限定红包
    AllianceChrisTreeGift(67240319), // 节日荣耀限定红包
    AllianceInCityGift(67240320), // 巨炮守卫战限定红包
    AllianceValleyWarGift(67240355), // 
    AllianceValleyWarGift1(67240359),
    AllianceTkWarGift(67240375), //海岛争霸红包
    AllianceTkWarGift2(67240376), //海岛争霸红包2
    AllianceRWGift(67240397), // 吃鸡限定红包
    AllianceSWGift1(67240412), // 地格 极地远征 限定红包
    AllianceUnrivaledMonthlyGift(67240414), // 割草红包
    // 联盟红包 end

    
    // 用户开关
    switchAllianceAndChat(201326654), // 联盟与聊天
    switchTrainingAndUpgrade(201326655), // 训练与升级
    switchMailNotify(201326657), // 邮件提醒
    switchActivityNotify(201326658), // 活动提醒
    switchResourceProduce(201326659), // 资源产生
    switchRewardNotify(201326660), // 奖励提醒
    switchGmPush(201326661), // 系统管理员推送
    labaGemAward(201326709), // 拉霸宝石大奖
    switchBattleOrActivity(201326728), // 战役和活动
    
    
    
    switchTroopAndBattle(201326656), // 部队与战斗
    switchTroopAndBattle2(201326827), // 部队与战斗-被攻击
    switchProtect(201326680), // 和平守护提醒
    switchAlliancePrivateMsg(201326721), // 私信通知
    switchAdd1(201326733), //建造队列完成
    switchAdd2(201326734), //招募完成
    switchAdd3(201326735), //科技升级完成,防御塔升级完成,车场科技研究完成
    switchAdd4(201326736), //玩家体力恢复
    switchAdd5(201326737), //增产到期
    switchAdd6(201326738), //海外商人刷新
    switchAdd7(201326739), //采集资源回城
    switchAdd8(201326740), //收到红包
    switchAdd9(201326745), //伤兵治疗完成
    switchAdd10(201326746),//英雄招募免费次数刷新
    switchAdd11(201326747),//大世界阶段变化
    switchAllianceAgenda(201326756), //联盟日程
    switchRuin(201326840), // 探索废墟
    
    

    // 联盟科技
    allianceTechExpand(83886146), // 联盟扩张

    // 国王官员
    kingdomKing(150994946), // 国王
    kingdomArchDuke(150994947), // 大公爵
    kingdomQuaestor(150994948), // 财政管
    kingdomQuartermaster(150994949), // 军需官
    kingdomEngineer(150994950), // 工程师
    kingdomKnight(150994951), // 骑士
    kingdomCommander(150994952), // 指挥官
    kingdomBaron(150994953), // 男爵
    kingdomScholar(150994954), // 学者
    kingdomSlave(150994955), // 叛军
    kingdomMaid(150994956), // 女仆
    kingdomPirate(150994957), // 强盗
    kingdomPrisoner(150994958), // 囚犯
    kingdomThief(150994959), // 小偷
    kingdomClown(150994960), // 小丑
    kingdomFool(150994961), // 傻瓜
    kingdomTramp(150994962), // 流浪汉
    kingdomHelper(150994963), // 总统助手
    
    blueHeroUniversalPieceGid(67240185), //蓝色英雄通用碎片
    universalPieceGid(67240186),//紫色英雄万能碎片

    superAttriCrystal1(67240378), // 超凡结晶·内政
    superAttriCrystal2(67240379), // 超凡结晶·战略
    superAttriCrystal4(67240380), // 超凡结晶·特训
    superAttriCrystal3(67240381), // 超凡结晶·战斗


    weak(50397343), // 选择一个城市，使其所有守城部队的伤害降低$0%，持续$1，效果不可叠加  主动 
    defenceWeak(50397344),//选择一个城市，使其所有守城部队受到伤害提升$0%，持续$1，效果不可叠加  主动 
    
    HeroPanda(218103838),//熊猫杰克
    ZombieSolider1(33620365),//丧尸兵
    ZombieSolider2(33620368),//丧尸兵
    ZombieSolider3(33620369),//丧尸兵
    ZombieSolider4(33620370),//丧尸兵
    ZombieSolider5(33620371),//丧尸兵
    ZombieSolider6(33620372),//丧尸兵
    ZombieSolider7(33620373),//丧尸兵
    
    ZombieSolider8(33620449),//丧尸兵 新增 4级
    ZombieSolider9(33620556),//丧尸兵12级
    ZombieSolider10(33620557),//丧尸兵 13级


    lwScore(67174433), // 蛮荒大陆积分
    lwCoupons(67240171), // 蛮荒点券
    mapLegendNpc(17039407), // 蛮荒巨人

    armamentBox(67240328), // 普通军备箱
    armamentSeniorBox(67240329), // 高级军备箱
    armamentExchangeBox(67436565),//军备兑换卡
    TeamRacingNormalKey(67502330),//组队赛车普通钥匙
    TeamRacingPackageKey(67502331),//组队赛车高级钥匙
    TeamRacingExpItem(67502332),//组队赛车经验道具
    
    itemCatchFishFood(67502341), // 捕鱼活动饵料
    itemCatchFishStealMap(67502342), // 捕鱼活动捞网
    
    mapValleyEmpty(17039461), // 勇者峡谷空点
    mapValleyBase(17039462), // 勇者峡谷堡垒
    
    valleyWarPvpItem1(352387077),//勇者峡谷兴奋剂道具
    ValleyWarShopCoin(67240343), // GVG道具商店货币
    valleyWarPvpItem2(352387078),//佯攻道具
    
    groupPurchasingTicket(67502339), // 团购活动个人彩票
    tkHuntTreasureKey(67502340), // 三国争霸探宝key
    tkWarShopCoin(67240373), // 新GVG道具商店货币
    fifthAnniversaryFlower(67502349), // 五周年鲜花
    fifthAnniversaryRocket(67502352), // 五周年火箭
    fifthAnniversaryLove(67502354), // 五周年爱心
    
    
    //三国争霸道具
    tkMirrorItem(419561478),//镜像部队道具
    tkMineItem(419561476),//三国争霸地雷道具
    tkInheritItem(419561477),//三国争霸传承之力道具
    tkFocusItem(419561479),//三国争霸集群战术道具
    tkStormItem(419495944),//三国争霸能量风暴道具
    tkReviveItem(419627010),//三国争霸复活币
    tkFeintItem(419495941),//佯攻道具
    mgItemSoliderCard(67436567), // 过门小游戏士兵卡
    tkBloodItem(419495943),//三国争霸嗜血道具
    
    tkWarAdjust(419495945),//三国争霸暗改效果
    valleyWarAdjust(352387083),//主宰对决暗改效果
    
    //三国争霸幸运骰子特殊buff
    tkDiceBuff1(419692570),//紧急治疗
    tkDiceBuff2(419692571),//紧急治疗
    tkDiceBuff3(419692572),//紧急治疗
    
    tkDiceBuff4(419692573),//众志成城
    tkDiceBuff5(419692574),//众志成城
    tkDiceBuff6(419692575),//众志成城

    decorateDockCost(67240371), // 装饰码头耗材

    decorateDock(402653205),
    decorateLighthouse(402653206),
    decoratePark(402653207),
    decorateShip(402653208),

    buildActivityShopCoin(67240383), // 盖楼活动商店代币
    buildActivityCoin(67240382), // 盖楼活动支付项代币

    monopolyMultiScore(67502343), // 大富翁多倍积分
    monopolyMultiReward(67502344), // 大富翁多倍奖励
    monopolyNormalDice(67502345), // 大富翁普通骰子
    monopolySeniorDice(67502348),
    monopolyScore(67502346), // 大富翁积分

    spaceWarHospitalItem(67240385), // 时空医院复活道具

    anniversaryGift1(1342262581),
    anniversaryGift2(1342262582),
    anniversaryGift3(1342262583),
    
    userPopularity(67174448),//个人声望

    rwScore(67174450), // 吃鸡积分
    itemRWProtect(453050370), // 吃鸡保护
    itemRWFog(453050371), // 吃鸡迷雾
    itemRWCoin(67240392), // 吃鸡活动币
    itemRW1(453050372), // 黑客攻击
    itemRW2(453050373), // 穿透护照
    itemRW3(453050374), // 尖刺护甲
    itemRW4(453050375), // 攻击强化
    itemRW5(453050376), // 全军出击
    itemRW6(453050377), // 核弹
    mapRoyalWarNpc(17039446), // 蛮荒巨人
    
    royalAirdropFreeGid(453115906),//免费空投gid
    royalAirdropMidGid(453115907),//中排空投gid
    royalAirdropBackGid(453115908),//后排空投gid

    itemChildrensDay1(67240398), // 儿童节组合活动道具
    itemChildrensDay2(67240399),
    itemChildrensDay3(67240400),

    UnrivaledTalent(67174451), // 新前期天赋点
    
    etEnhanceEffect(469827593), // 紧急特训活动 强化针剂
    
    itemHeroLotteryCoin(67502350), // 副官转盘活动硬币

    itemSurpriseBoxKey(67502351), // 惊喜宝箱钥匙
    itemETActionPower(469827594),// 紧急特训行动力
    
    survivalCoupons(67240408), // 跑马圈地点券 代币
    survivalScore(671744351), // 跑马圈地积分
    
    mapSurvivalNode(17039464), // 地格争夺节点
    
    itemSurvivalTroopBack(503382018),//瞬间回城
    itemSurvivalTroopExpend(503382019),//扩编出击
    itemSurvivalTroopExpend1(503382022),//扩编出击
    itemSurvivalNodeStrengthen(503382020),//地格强化
    itemSurvivalNodeWeak(503382021),//地格弱化
    
    survivalAirdropFreeGid(503447554),//免费空投gid
    survivalAirdropMidGid(503447555),//中排空投gid
    survivalAirdropBackGid(503447556),//后排空投gid
    
    survivalDomain(50397497),//地格自己领地战斗加成

    expeditionWarAlliancePrepareScore(536870914), // 远征备战活动增加的备战积分
    itemExpeditionTroopExpend(536870915),//扩编出击
    ;
    private final int id;

    GlobalType(int gid) {
        this.id = gid;
    }

    @Override
    public int id() {
        return this.id;
    }

    static {
        IdEnum.check(GlobalType.class);
    }

    public int getId() {
        return id;
    }

    public static boolean isBuilding(int gid) {
        int type = (byte) (gid >> 24) & 0xFF;
        return type == 1;
    }

    public static boolean isAllianceBuilding(int gid) {
        return getBuildingType(gid) == 3;
    }

    public static boolean isAllianceTechBuilding(int gid) {
        return mapAllianceTechBuilding1.id() == gid || mapAllianceTechBuilding2.id() == gid || mapAllianceTechBuilding3.id() == gid;
    }

    public static boolean isBarracks(int gid) {
        return gid == GlobalType.cityBarracks.id() || gid == GlobalType.cityMachineBarrack.id() || gid == GlobalType.cityHightechBarrack.id();
    }

    public static boolean isWarrior(int gid) {
        int type = (byte) (gid >> 24) & 0xFF;
        return type == 2;
    }

    public static boolean isTech(int gid) {
        int type = (byte) (gid >> 24) & 0xFF;
        return type == 3;
    }

    public static boolean isProperty(int gid) {
        int type = (byte) (gid >> 24) & 0xFF;
        return type == 4;
    }

    public static int getCategory(int gid) {
        return (byte) (gid >> 24) & 0xFF;
    }

    public static boolean isHero(int gid) {
        int type = (byte) (gid >> 24) & 0xFF;
        return type == 13;
    }

    public static boolean isNpc(int gid) {
        return gid == GlobalType.mapNpc1.id || gid == GlobalType.mapNpc4.id;
    }

    public static boolean isCityResourceBuilding(int gid) {
        boolean result = false;
        // 4 种资源田
        if (gid == GlobalType.cityFoodMine.id || gid == GlobalType.cityRareEarthMine.id || gid == GlobalType.cityOilMine.id || gid == GlobalType.cityIronMine.id)
            result = true;
        return result;
    }

    public static boolean isCityMagicCrystalOre(int gid) {
        return gid == GlobalType.cityMagicCrystalOre.id;
    }

    public static GlobalType get(Integer key) {
        return IdEnum.get(GlobalType.class, key);
    }

    public static GlobalType tryGet(int key) {
        GameEnum e = IdEnum.tryGet(GlobalType.class, key);
        return e instanceof GlobalType ? (GlobalType) e : null;
    }

    public static boolean canProduceSoldier(int gid) {
        return gid == cityBarracks.getId() || gid == cityWall.getId() || gid == cityHospital.getId();
    }

    /**
     * InnerCityBuilding = 1,// 城内， OutsideCityBuilding = 2, // 城外
     * AllianceBuilding = 3, // 联盟 NPCBuilding = 4, // 系统产生 MapBuilding = 5, //
     * 玩家建筑
     */
    public static int getBuildingType(int gid) {
        if (isBuilding(gid)) {
            return (byte) (gid >> 16) & 0xFF;
        } else {
            int type = (byte) (gid >> 24) & 0xFF;
            throw RPCExceptions.error(RPCErrorType.ErrorInvokeError, "GlobalType.getBuildingType error , notBuildingGid gid:" + gid + " buildingType==1 input type=" + type);
        }
    }

    public static GlobalType getResourceTypeByNodeType(GlobalType nodeType) {
        switch (nodeType) {
        case mapFoodMine:
        case mapAdvanceFoodMine:
            return food;
        case mapOilMine:
        case mapAdvanceOilMine:
            return oil;
        case mapRareEarthMine:
        case mapAdvanceRareEarthMine:
            return rareEarth;
        case mapIronMine:
        case mapAdvanceIronMine:
            return iron;
        case mapMojoMine:
        case mapAdvanceMojoMine:
            return freeMojo;
        case mapTreasureMine:
            return itemTreasureMapBox;
        default:
            return null;
        }
    }

    public static boolean isNormalResourceNode(int nodeType) {
        return nodeType == mapFoodMine.id || nodeType == mapOilMine.id || nodeType == mapRareEarthMine.id || nodeType == mapIronMine.id || nodeType == mapMojoMine.id;
    }

    public static List<Integer> getAllNormalResourceGids() {
        return Lists.newArrayList(mapFoodMine.id, mapOilMine.id, mapRareEarthMine.id, mapIronMine.id, mapMojoMine.id);
    }

    public static boolean isSuperResourceNode(int nodeType) {
        return nodeType == mapAdvanceFoodMine.id || nodeType == mapAdvanceOilMine.id || nodeType == mapAdvanceRareEarthMine.id || nodeType == mapAdvanceIronMine.id || nodeType == mapAdvanceMojoMine.id;
    }

    public static List<Integer> getAllSuperResourceGids() {
        return Lists.newArrayList(mapAdvanceFoodMine.id, mapAdvanceOilMine.id, mapAdvanceRareEarthMine.id, mapAdvanceIronMine.id, mapAdvanceMojoMine.id);
    }

    public static boolean isActivityNpc(int gid) {
        return gid == GlobalType.mapActivityNpc.id() || gid == GlobalType.mapActivityNpc_1.id() || gid == GlobalType.mapActivityNpc_2.id()
                || gid == GlobalType.mapActivityNpc_3.id() || gid == GlobalType.mapActivityNpc_4.id();
    }

    public static GlobalType getResourceTypeByBuildingType(GlobalType buildingType) {
        switch (buildingType) {
        case cityFoodMine:
            return GlobalType.food;
        case cityOilMine:
            return GlobalType.oil;
        case cityIronMine:
            return GlobalType.iron;
        case cityRareEarthMine:
            return GlobalType.rareEarth;
        case cityMagicCrystalOre:
            return GlobalType.itemMagicCrystal;
        default:
            return null;
        }
    }

    public static List<GlobalType> getSwitchTypeList() {
        return Lists.newArrayList(switchAllianceAndChat, switchTrainingAndUpgrade, switchTroopAndBattle, switchTroopAndBattle2, switchMailNotify, switchActivityNotify, switchResourceProduce, switchRewardNotify,
                switchGmPush, switchProtect, switchAlliancePrivateMsg, switchBattleOrActivity, switchAdd1, switchAdd2, switchAdd3, switchAdd4, switchAdd5, switchAdd6, switchAdd7, switchAdd8,
                switchAdd9, switchAdd10, switchAdd11, switchAllianceAgenda, switchRuin);
    }

    public static boolean isSwitch(int id) {
        GlobalType gt = GlobalType.get(id);
        return getSwitchTypeList().contains(gt);
    }
    
    public static boolean isUserSwitch(int id) {
        List<Integer> list = Lists.newArrayList(switchTrainingAndUpgrade.id(), switchTroopAndBattle.id(), switchTroopAndBattle2.id(), switchProtect.id(), switchAlliancePrivateMsg.id(),
                switchBattleOrActivity.id(), switchAdd1.id(), switchAdd2.id(), switchAdd3.id(), switchAdd4.id(), switchAdd5.id(), switchAdd6.id(),
                switchAdd7.id(), switchAdd8.id(), switchAdd9.id(), switchAdd10.id(), switchAdd11.id(), switchAllianceAgenda.id(), switchRuin.id());
        return list.contains(id);
    }

    public static boolean isKing(int gid) {
        return GlobalType.kingdomKing.id == gid;
    }

    public static boolean isOfficer(int gid) {
        return GlobalType.kingdomArchDuke.id == gid || GlobalType.kingdomQuaestor.id == gid || GlobalType.kingdomQuartermaster.id == gid || GlobalType.kingdomEngineer.id == gid
                || GlobalType.kingdomKnight.id == gid || GlobalType.kingdomCommander.id == gid || GlobalType.kingdomBaron.id == gid || GlobalType.kingdomScholar.id == gid
                || GlobalType.kingdomSlave.id == gid || GlobalType.kingdomMaid.id == gid || GlobalType.kingdomPirate.id == gid || GlobalType.kingdomPrisoner.id == gid
                || GlobalType.kingdomThief.id == gid || GlobalType.kingdomClown.id == gid || GlobalType.kingdomFool.id == gid || GlobalType.kingdomTramp.id == gid;
    }

    public static boolean isGoodOfficer(int gid) {
        return GlobalType.kingdomArchDuke.id == gid || GlobalType.kingdomQuaestor.id == gid || GlobalType.kingdomQuartermaster.id == gid || GlobalType.kingdomEngineer.id == gid
                || GlobalType.kingdomKnight.id == gid || GlobalType.kingdomCommander.id == gid || GlobalType.kingdomBaron.id == gid || GlobalType.kingdomScholar.id == gid || GlobalType.kingdomHelper.id == gid;
    }

    public static boolean isBadOfficer(int gid) {
        return GlobalType.kingdomSlave.id == gid || GlobalType.kingdomMaid.id == gid || GlobalType.kingdomPirate.id == gid || GlobalType.kingdomPrisoner.id == gid || GlobalType.kingdomThief.id == gid
                || GlobalType.kingdomClown.id == gid || GlobalType.kingdomFool.id == gid || GlobalType.kingdomTramp.id == gid;
    }

    public boolean isResource() {
        return this == GlobalType.food || this == GlobalType.oil || this == GlobalType.iron || this == GlobalType.rareEarth;
    }

    public static boolean isCritRate(int gid) {
        return GlobalType.critRate2.id == gid || GlobalType.critRate3.id == gid || GlobalType.critRate5.id == gid || GlobalType.critRate8.id == gid || GlobalType.critRate10.id == gid
                || GlobalType.critRate15.id == gid || GlobalType.critRate20.id == gid;
    }

    public static int getCritRate(int gid) {
        if (GlobalType.critRate2.id == gid)
            return 2;
        else if (GlobalType.critRate3.id == gid)
            return 3;
        else if (GlobalType.critRate5.id == gid)
            return 5;
        else if (GlobalType.critRate8.id == gid)
            return 8;
        else if (GlobalType.critRate10.id == gid)
            return 10;
        else if (GlobalType.critRate15.id == gid)
            return 15;
        else if (GlobalType.critRate20.id == gid)
            return 20;
        return 0;
    }

    public static boolean isActivityItem(int gid) {
        if ((gid >> 24) == 4 && ((gid >> 16) & 0xff) == 6) {
            return true;
        }
        return gid == GlobalType.itemLuckyDraw.id || gid == GlobalType.lottery10Coin.id || gid == GlobalType.itemCrossLaba.id
                || gid == GlobalType.itemDecorateChrisTree1.id || gid == GlobalType.itemDecorateChrisTree2.id
                || gid == GlobalType.itemDecorateChrisTree3.id || gid == GlobalType.itemDecorateChrisTree4.id
                || gid == GlobalType.itemDecorateChrisTree5.id || gid == GlobalType.itemDecorateChrisTree6.id || gid == GlobalType.itemDecorateChrisTree7.id
                || gid == GlobalType.itemDecorateChrisTree8.id || gid == GlobalType.itemDecorateChrisTree9.id || gid == GlobalType.itemDecorateChrisTree10.id
                || gid == GlobalType.itemInCityWarActivityItem1.id || gid == GlobalType.itemAllianceTreasureMap.id
                || gid == GlobalType.itemDetectorFragment.id || gid == GlobalType.itemDecorateChrisTree11.id || gid == GlobalType.itemDecorateChrisTree12.id || gid == GlobalType.itemDecorateChrisTree13.id
                || gid == GlobalType.itemDecorateChrisTree14.id || gid == GlobalType.itemDecorateChrisTree15.id || gid == GlobalType.itemDecorateChrisTree16.id
                || gid == GlobalType.itemDecorateChrisTree17.id || gid == GlobalType.itemDecorateChrisTree18.id || gid == GlobalType.itemDecorateChrisTree19.id
                || gid == GlobalType.itemDecorateChrisTree20.id || gid == GlobalType.itemDecorateChrisTree21.id || gid == GlobalType.itemDecorateChrisTree22.id
                || gid == GlobalType.TeamRacingExpItem.id || gid == GlobalType.itemDecorateChrisTree23.id || gid == GlobalType.itemDecorateChrisTree24.id || gid == GlobalType.itemDecorateChrisTree25.id
                || gid == GlobalType.itemDecorateChrisTree26.id || gid == GlobalType.itemDecorateChrisTree27.id || gid == GlobalType.itemDecorateChrisTree28.id
                || gid == GlobalType.TeamRacingPackageKey.id || gid == GlobalType.TeamRacingNormalKey.id || gid == GlobalType.itemDecorateChrisTree29.id || gid == GlobalType.itemDecorateChrisTree30.id || gid == GlobalType.itemDecorateChrisTree31.id
                || gid == GlobalType.itemDecorateChrisTree32.id || gid == GlobalType.itemDecorateChrisTree33.id || gid == GlobalType.itemDecorateChrisTree34.id
                || gid == GlobalType.itemDecorateChrisTree35.id || gid == GlobalType.itemDecorateChrisTree36.id || gid == GlobalType.itemDecorateChrisTree37.id
                || gid == GlobalType.itemDecorateChrisTree38.id || gid == GlobalType.itemDecorateChrisTree39.id || gid == GlobalType.itemDecorateChrisTree40.id
                || gid == GlobalType.itemCatchFishFood.id || gid == GlobalType.itemCatchFishStealMap.id || gid == GlobalType.buildActivityShopCoin.id
                || gid == GlobalType.buildActivityCoin.id || gid == GlobalType.itemChildrensDay1.id || gid == GlobalType.itemChildrensDay2.id || gid == GlobalType.itemChildrensDay3.id
                || gid == GlobalType.itemHeroLotteryCoin.id || gid == GlobalType.itemHalloween1.id || gid == GlobalType.itemHalloween2.id || gid == GlobalType.itemHalloween3.id
                || gid == GlobalType.fifthAnniversaryFlower.id() || gid == GlobalType.fifthAnniversaryLove.id() || gid == GlobalType.itemUnrialedMonthlyCoin.id();
    }

    public static boolean isNpc5(int gid) {
        return gid == GlobalType.mapNpc5.id() || gid == GlobalType.mapNpc5_1.id() || gid == GlobalType.mapNpc5_2.id();
    }
    
    public static boolean isIconBoxSkin(int gid) {
        return gid == GlobalType.itemIconBoxEffect1.id() || gid == GlobalType.itemIconBoxEffect2.id() || gid == GlobalType.itemIconBoxEffect3.id()
                || gid == GlobalType.itemIconBoxEffect4.id() || gid == GlobalType.itemIconBoxEffect5.id() || gid == GlobalType.itemIconBoxEffect6.id()
                || gid == GlobalType.itemIconBoxEffect7.id() || gid == GlobalType.itemIconBoxEffect8.id() || gid == GlobalType.itemIconBoxEffect9.id()
                || gid == GlobalType.itemIconBoxEffect10.id() || gid == GlobalType.itemIconBoxEffect11.id() || gid == GlobalType.itemIconBoxEffect12.id()
                || gid == GlobalType.itemIconBoxEffect13.id() || gid == GlobalType.itemIconBoxEffect14.id() || gid == GlobalType.itemIconBoxEffect15.id()
                || gid == GlobalType.itemIconBoxEffect16.id() || gid == GlobalType.itemIconBoxEffect17.id() || gid == GlobalType.itemIconBoxEffect18.id()
                || gid == GlobalType.itemIconBoxEffect19.id() || gid == GlobalType.itemIconBoxEffect20.id() || gid == GlobalType.itemIconBoxEffect21.id()
                || gid == GlobalType.itemIconBoxEffect22.id() || gid == GlobalType.itemIconBoxEffect23Auto.id() || gid == GlobalType.itemIconBoxEffect24.id();
    }

    public static boolean isIconBoxSkinAutoUse(int gid) {
        return gid == GlobalType.itemIconBoxEffect23Auto.id();
    }
    
    public static List<Integer> getAllIconBoxSkin() {
        List<Integer> result = new ArrayList<>();
        result.add(itemIconBoxEffect1.id());
        result.add(itemIconBoxEffect2.id());
        result.add(itemIconBoxEffect3.id());
        result.add(itemIconBoxEffect4.id());
        result.add(itemIconBoxEffect5.id());
        result.add(itemIconBoxEffect6.id());
        result.add(itemIconBoxEffect7.id());
        result.add(itemIconBoxEffect8.id());
        result.add(itemIconBoxEffect9.id());
        result.add(itemIconBoxEffect10.id());
        result.add(itemIconBoxEffect11.id());
        result.add(itemIconBoxEffect12.id());
        result.add(itemIconBoxEffect13.id());
        result.add(itemIconBoxEffect14.id());
        result.add(itemIconBoxEffect15.id());
        result.add(itemIconBoxEffect16.id());
        result.add(itemIconBoxEffect17.id());
        result.add(itemIconBoxEffect18.id());
        result.add(itemIconBoxEffect19.id());
        result.add(itemIconBoxEffect20.id());
        result.add(itemIconBoxEffect21.id());
        result.add(itemIconBoxEffect22.id());
        result.add(itemIconBoxEffect23Auto.id());
        result.add(itemIconBoxEffect24.id());
        return result;
    }
    
    public static boolean isFireworkSkin(int gid) {
        return gid == GlobalType.itemFireworkEffect1.id() || gid == GlobalType.itemFireworkEffect2.id() || gid == GlobalType.itemFireworkEffect3.id()
                || gid == GlobalType.itemFireworkEffect4.id() || gid == GlobalType.itemFireworkEffect5.id() || gid == GlobalType.itemFireworkEffect6.id()
                || gid == GlobalType.itemFireworkEffect7.id() || gid == GlobalType.itemFireworkEffect8.id()
                || gid == GlobalType.itemFireworkEffect9.id() || gid == GlobalType.itemFireworkEffect10.id()
                || gid == GlobalType.itemFireworkEffect11.id() || gid == GlobalType.itemFireworkEffect12.id();
    }
    
    public static boolean isRwFireworkSkin(int gid) {
//        return gid == GlobalType.itemRW1.id() || gid == GlobalType.itemRW6.id();
    	return false;
    }

    public static boolean isHeroSkillCityBuff(int gid){
        List<Integer> heroBuffs = Lists.newArrayList(TechEffectType.weak.id(),TechEffectType.defenceWeak.id());
        return heroBuffs.contains(gid);
    }

    public static boolean isPet(int gid) {
        return gid >= 33620140 && gid <= 33620214;
    }
    
    public static boolean isTitan(int gid) {
    	return (gid >= 33620450 && gid <= 33620509) || (gid >= 33620511 && gid <= 33620530) || (gid >= 33620564 && gid <= 33620568) || (gid >= 33620559 && gid <= 33620563) ;
    }

    public static boolean isFighter(int gid) {
        return (gid >= 33620569 && gid <= 33620623);
    }

    public static boolean isSummonMonster(int gid) {
        return gid == GlobalType.mapNpc7_1.id() || gid == GlobalType.mapNpc7_2.id() || gid == GlobalType.mapNpc7_3.id() || gid == GlobalType.mapNpc7_4.id()
                || gid == GlobalType.mapNpc7_5.id() || gid == GlobalType.mapNpc7_6.id();
    }

    public static boolean isTreasureMine(int gid) {
        return gid == GlobalType.mapTreasureMine.id();
    }

    public static boolean isPveChapterNode(int gid) {
        return gid == GlobalType.mapNpc8.id;
    }
    
    public static boolean isArtifactBoss(int gid) {
        return gid == GlobalType.mapNpcArtifact1.id();
        //        List<Integer> gids = Lists.newArrayList(GlobalType.mapNpcArtifact1.id(), GlobalType.mapNpcArtifact2.id(), GlobalType.mapNpcArtifact3.id(),
        //                GlobalType.mapNpcArtifact4.id(), GlobalType.mapNpcArtifact5.id(), GlobalType.mapNpcArtifact6.id());
        //        return gids.contains(gid);
    }

    /**
     * 需要校验能否攻击的部队战力建筑类型
     * @param gid
     * @return
     */
    public static boolean isAttackLimitSoldierPower(int gid) {
        return gid == GlobalType.mapAllianceCity.id() || gid == GlobalType.mapAllianceFlag.id() || gid == GlobalType.mapAllianceHieron.id();
    }

    public static boolean isCitySkin(int gid) {
        List<Integer> skins = Lists.newArrayList(GlobalType.itemCityEffect1.id(), GlobalType.itemCityEffect2.id(), GlobalType.itemCityEffect3.id(),
                GlobalType.itemCityEffect4.id(),GlobalType.itemCityEffect5.id(),GlobalType.itemCityEffect6.id(),GlobalType.itemCityEffect7.id(),
                GlobalType.itemCityEffect8.id(), GlobalType.itemCityEffect9.id(), itemCityEffect10.id, itemCityEffect11.id, itemCityEffect12.id,
                itemCityEffect13.id,itemCityEffect14.id,itemCityEffect15.id, itemCityEffect16.id, itemCityEffect17.id, itemCityEffect18.id,
                itemCityEffect19.id(),itemCityEffect20.id(),itemCityEffect21.id(),itemCityEffect22.id() ,itemCityEffect23.id(), itemCityEffect24.id(), itemCityEffect25.id());
        return skins.contains(gid);
    }

    public static boolean isCityDecoration(int gid) {
        List<Integer> decorations = Lists.newArrayList(GlobalType.itemCityDecoration1Auto.id(), GlobalType.itemCityDecoration2.id, GlobalType.itemCityDecoration3.id, GlobalType.itemCityDecoration4.id);
        return decorations.contains(gid);
    }

    public static boolean isCityDecorationAutoUse(int gid) {
        return gid == GlobalType.itemCityDecoration1Auto.id();
    }
    
    public static boolean isChatSkin(int gid) {
        return gid == GlobalType.itemChatEffect1.id() || gid == GlobalType.itemChatEffect2.id() || gid == GlobalType.itemChatEffect3.id()
                || gid == GlobalType.itemChatEffect4.id() || gid == GlobalType.itemChatEffect5.id() || gid == GlobalType.itemChatEffect6.id()
                || gid == GlobalType.itemChatEffect7.id() || gid == GlobalType.itemChatEffect8.id() || gid == GlobalType.itemChatEffect9.id()
                || gid == GlobalType.itemChatEffect10.id() || gid == GlobalType.itemChatEffect11.id() || gid == GlobalType.itemChatEffect12.id()
                || gid == GlobalType.itemChatEffect13.id() || gid == GlobalType.itemChatEffect14.id()|| gid == GlobalType.itemChatEffect15.id()
                || gid == GlobalType.itemChatEffect16.id() || gid == GlobalType.itemChatEffect17.id() || gid == GlobalType.itemChatEffect18.id()
                || gid == GlobalType.itemChatEffect19.id() || gid == GlobalType.itemChatEffect20.id() || gid == GlobalType.itemChatEffect21.id()
        		|| gid == GlobalType.itemChatEffect22.id() || gid == GlobalType.itemChatEffect23.id() || gid == GlobalType.itemChatEffect24.id()
        		|| gid == GlobalType.itemChatEffect25.id() || gid == GlobalType.itemChatEffect26.id() || gid == GlobalType.itemChatEffect27.id()
        		|| gid == GlobalType.itemChatEffect28.id() || gid == GlobalType.itemChatEffect29Auto.id() || gid == GlobalType.itemChatEffect30.id();
    }
    
    // 所有在xml配置中的gid
    public static Set<Integer> getAllChatSkin() {
        Set<Integer> skinSet = Sets.newHashSet(
                GlobalType.itemChatEffect1.id()  , GlobalType.itemChatEffect2.id()  , GlobalType.itemChatEffect3.id()  ,
                //GlobalType.itemChatEffect4.id()  , GlobalType.itemChatEffect5.id()  , GlobalType.itemChatEffect6.id()  ,
                //GlobalType.itemChatEffect7.id()  , GlobalType.itemChatEffect8.id()  , GlobalType.itemChatEffect9.id()  ,
                //GlobalType.itemChatEffect10.id() , GlobalType.itemChatEffect11.id() , GlobalType.itemChatEffect12.id() ,
                GlobalType.itemChatEffect13.id() , GlobalType.itemChatEffect14.id() , GlobalType.itemChatEffect15.id() ,
                GlobalType.itemChatEffect16.id() , GlobalType.itemChatEffect17.id() , GlobalType.itemChatEffect18.id() ,
                GlobalType.itemChatEffect19.id() , GlobalType.itemChatEffect20.id() , GlobalType.itemChatEffect21.id() ,
                GlobalType.itemChatEffect22.id() , GlobalType.itemChatEffect23.id() , GlobalType.itemChatEffect24.id() ,
                GlobalType.itemChatEffect25.id() , GlobalType.itemChatEffect26.id() , GlobalType.itemChatEffect27.id(),
                GlobalType.itemChatEffect28.id() , GlobalType.itemChatEffect29Auto.id(), GlobalType.itemChatEffect30.id()
        );
        return skinSet;
    }

    public static boolean isChatSkinAutoUse(int gid) {
        return gid == GlobalType.itemChatEffect29Auto.id();
    }

    public static boolean isTitleSkin(int gid) {
        return gid == GlobalType.itemTitlePresident.id() || gid == GlobalType.itemTitleGovernor.id() || gid == GlobalType.itemTitleStrongCommander.id()
                || gid == GlobalType.itemTitleEliteCommander.id()
                || gid == GlobalType.itemTitleSuitEffect1.id() || gid == GlobalType.itemTitleSuitEffect2.id() || gid == GlobalType.itemTitleSuitEffect3.id()
                || gid == GlobalType.itemTitleSuitEffect4.id() || gid == GlobalType.itemTitleSuitEffect5.id()
                || gid == GlobalType.itemTitleSpaceWarStrongCommander.id() || gid == GlobalType.itemTitleSpaceWarEliteCommander.id()
                || gid == GlobalType.itemTitleSuperCarnivalStrongCommander.id() || gid == GlobalType.itemTitleSuperCarnivalEliteCommander.id()
                || gid == GlobalType.itemTitleSuitEffect5.id() || gid == GlobalType.itemTitleCatchFish.id() || gid == GlobalType.itemTitleInCityWar.id()
                || gid == GlobalType.itemTitleReceiveFlower.id() || gid == GlobalType.itemTitleGiveFlower.id();
    }

    public static boolean isTitleAutoUse(int gid) {
        return gid == GlobalType.itemTitleGiveFlower.id() || gid == GlobalType.itemTitleReceiveFlower.id();
    }

    public static boolean isMarchSkin(int gid) {
        List<Integer> skins = Lists.newArrayList(GlobalType.itemMarchSkin1.id(), GlobalType.itemMarchSkin2.id(), GlobalType.itemMarchSkin3.id(),
                GlobalType.itemMarchSkin4.id(), GlobalType.itemMarchSkin5.id(), GlobalType.itemMarchSkin6.id(), GlobalType.itemMarchSkin7.id(),
                GlobalType.itemMarchSkin8.id(), GlobalType.itemMarchSkin9.id(), GlobalType.itemMarchSkin10.id(), GlobalType.itemMarchSkin11.id(),
                GlobalType.itemMarchSkin12.id(), GlobalType.itemMarchSkin13.id(), GlobalType.itemMarchSkin14.id(), GlobalType.itemMarchSkin15.id(),
                GlobalType.itemMarchSkin16.id(), GlobalType.itemMarchSkin17.id(), GlobalType.itemMarchSkin18.id(), GlobalType.itemMarchSkin19.id(),
                GlobalType.itemMarchSkin20.id(),GlobalType.itemMarchSkin21.id(), GlobalType.itemMarchSkin22.id(), GlobalType.itemMarchSkin23.id(),
                GlobalType.itemMarchSkin24.id(), GlobalType.itemMarchSkin25.id());
        return skins.contains(gid);
    }

    public static boolean isZombiePetIntimancyGift(int gid) {
        return itemZombiePetIntimacy1.id() == gid || itemZombiePetIntimacy2.id() == gid || itemZombiePetIntimacy3.id() == gid || itemZombiePetIntimacy4.id() == gid || itemZombiePetIntimacy5.id() == gid;
    }

    public static boolean isZombieSolider(int gid) {
        return ZombieSolider1.id() == gid || ZombieSolider2.id() == gid || ZombieSolider3.id() == gid || ZombieSolider4.id() == gid || ZombieSolider5.id() == gid || ZombieSolider6.id() == gid || ZombieSolider7.id() == gid || ZombieSolider8.id() == gid
        		|| ZombieSolider9.id() == gid || ZombieSolider10.id() == gid;
    }

    /**
     * 为客户端提供排序数值依据,数字仅有大小属性意义
     *
     * @param gid
     * @return
     */
    public static int getSuperResourceSortValue(int gid) {
        if (GlobalType.mapAdvanceFoodMine.id == gid) {
            return 1;
        } else if (GlobalType.mapAdvanceOilMine.id == gid) {
            return 2;
        } else if (GlobalType.mapAdvanceIronMine.id == gid) {
            return 3;
        } else if (GlobalType.mapAdvanceRareEarthMine.id == gid) {
            return 4;
        } else if (GlobalType.mapAdvanceMojoMine.id == gid) {
            return 5;
        } else {
            return 0;
        }
    }


    public static boolean isAllianceGiftItem(int gid) {
        List<Integer> gids = Lists.newArrayList();
        gids.add(GlobalType.itemAllianceGifts1.id());
        gids.add(GlobalType.itemAllianceGifts2.id());
        gids.add(GlobalType.itemAllianceGifts3.id());
        return gids.contains(gid);
    }

    public static LinkedHashMap<GlobalType, Integer> getFoodWoodStoneIronGTMap() {
        LinkedHashMap<GlobalType, Integer> map = Maps.newLinkedHashMap();
        map.put(GlobalType.food, GlobalType.food.id());
        map.put(GlobalType.oil, GlobalType.oil.id());
        map.put(GlobalType.iron, GlobalType.iron.id());
        map.put(GlobalType.rareEarth, GlobalType.rareEarth.id());
        return map;
    }
    
    
    /**
     * 新远征赛季称号-雷神:个人排名第一的领主
     */
    public static boolean isThunderGodSuit(int gid) {
        return gid == GlobalType.itemTitleSuitEffect1.id();
    }

    /**
     * 新远征赛季称号-太阳神:王国第一名的首位新晋国王
     */
    public static boolean isSunGodSuit(int gid) {
        return gid == GlobalType.itemTitleSuitEffect2.id();
    }

    /**
     * 新远征赛季称号-雷霆骑士:个人排名第2-20名的领主
     */
    public static boolean isThunderKnightSuit(int gid) {
        return gid == GlobalType.itemTitleSuitEffect3.id();
    }

    /**
     * 新远征赛季称号-光明骑士:王国第一名的整个赛季参战场次需要大于10场的领主
     */
    public static boolean isSunKnightSuit(int gid) {
        return gid == GlobalType.itemTitleSuitEffect4.id();
    }
    
    /**
     * 是否是先锋指挥官
     * @param gid
     * @return
     */
    public static boolean isItemTitleSuitEffect5(int gid) {
    	return gid == GlobalType.itemTitleSuitEffect5.id();
    }

    public static boolean isCatchFishTitle(int gid) {
        return gid == GlobalType.itemTitleCatchFish.id();
    }
    
    public static boolean isInCityWarTitle(int gid) {
        return gid == GlobalType.itemTitleInCityWar.id();
    }
    
    public static boolean isAllianceCityEffectSkin(int gid) {
        return gid == GlobalType.itemAllianceCityEffectSkin1.id() || gid == GlobalType.itemAllianceCityEffectSkin2.id() || gid == GlobalType.itemAllianceCityEffectSkin3.id();
    }
    
    public static boolean isServerEffectSkin(int gid) {
        return gid == GlobalType.itemServerEffectSkin1.id() || gid == GlobalType.itemServerEffectSkin2.id() || gid == GlobalType.itemServerEffectSkin3.id();
    }

    public static boolean isAllianceCitySkin(int gid) {
        return gid == GlobalType.itemAllianceCityEffect1.id();
    }

    public static boolean isAllianceFlagSkin(int gid) {
        return gid == GlobalType.itemAllianceFlagEffect1.id();
    }
    
    public static boolean isAllianceFlagIconBox(int gid) {
    	return gid >= GlobalType.itemAllianceFlagIcon1.id() && gid <= GlobalType.itemAllianceFlagIcon4.id();
    }

    public static boolean isBlueHeroPiece(int gid) {
        Map<Integer, HeroConf> heroConfMap = ConfigManager.getInstance().getHeroConfMap();
        if (heroConfMap == null) {
            return false;
        }
        for (HeroConf heroConf : heroConfMap.values()) {
            if (heroConf.getRank() == HeroService.instance.getBlueHeroRank() && 
                    (gid == heroConf.getPieceId() || gid == heroConf.getUniversalPieceId())) {
                return true;
            }
        }
        return false;
    }
    
    public static boolean isPurpleHeroPiece(int gid) {
        Map<Integer, HeroConf> heroConfMap = ConfigManager.getInstance().getHeroConfMap();
        if (heroConfMap == null) {
            return false;
        }
        for (HeroConf heroConf : heroConfMap.values()) {
            if (heroConf.getRank() == HeroService.instance.getPurpleHeroRank() && 
                    (gid == heroConf.getPieceId() || gid == heroConf.getUniversalPieceId())) {
                return true;
            }
        }
        return false;
    }
    
    public static boolean isRecruitBuilding(int gid) {
        return gid == cityBarracks.id() ||
               gid == cityMachineBarrack.id() ||
               gid == cityHightechBarrack.id() ||
               gid == zombiePetBuilding.id();
    }
    
    public static boolean isResearchBuilding(int gid) {
        return gid == cityWall.id() ||
               gid == cityAcademy.id() ||
               gid == citySoulForge.id() ||
               gid == cityVehicleFactory.id();
    }
    
    public static boolean isHospitalBuilding(int gid) {
        return gid == cityHospital.id();
    }
    
    public static boolean isResource(int gid) {
        return gid == food.id() ||
               gid == oil.id() ||
               gid == iron.id() ||
               gid == rareEarth.getId();
    }
    
    public static boolean isTkDiceBuffHeal(int gid) {
    	return gid == tkDiceBuff1.id() || gid == tkDiceBuff2.id() || gid == tkDiceBuff3.id();
    }
    
    public static boolean isTkDiceBuffAdd(int gid) {
    	return gid == tkDiceBuff4.id() || gid == tkDiceBuff5.id() || gid == tkDiceBuff6.id();
    }

    public static boolean isMonopolyDiceItem(int gid) {
        return gid == monopolyNormalDice.id() || gid == monopolySeniorDice.id();
    }

    public static boolean isDigTreasureShovel(int gid) {
        return gid == digTreasureNormalShovel.id() || gid == digTreasureSeniorShovel.id();
    }

    public static boolean isAOZCoin(int gid) {
        return gid == aozCoin.id() || gid == freeAozCoin.id() || gid == gmAozCoin.id();
    }

    public static boolean isDecorateDock(int gid) {
        return gid == decorateDock.id() ||gid == decorateLighthouse.id() || gid == decoratePark.id() || gid== decorateShip.id();
    }

    public static boolean isAnniversaryGiftBox(int gid) {
        return gid == anniversaryGift1.id() || gid == anniversaryGift2.id() || gid == anniversaryGift3.id();
    }
    
    public static boolean isRoyalItem(int gid) {
        return gid == itemRW1.id() || gid == itemRW3.id() || gid == itemRW6.id() || gid == itemRWProtect.id() || gid == itemRWFog.id();
    }
    
    public static boolean isSurvivalItem(int gid) {
        return gid == itemSurvivalNodeStrengthen.id() || gid == itemSurvivalNodeWeak.id() || gid == itemSurvivalTroopBack.id();
    }

    public static boolean isSurvivalCanUseItem(int gid) {
        return isSurvivalItem(gid) || gid == itemMarchSpeepUp.id() || gid == itemRecall.id();
    }

    public static boolean isTitanSkillNotOpen(int gid) {
        return gid == 100990982 || gid == 101056516;
    }

    public static boolean isAutoUseETItem(int gid) {
        return gid == 469827592 || gid == 469827591;
    }
    
    public static boolean isKingHelper(int gid) {
        return GlobalType.kingdomHelper.id == gid;
    }

    public static boolean isCitySkinTitleEffect(int gid) {
        return gid == itemTitleSpaceWarStrongCommander.id() || gid == itemTitleSuperCarnivalStrongCommander.id() || gid == itemTitleSuitEffect1.id()
                || gid == itemTitleSuitEffect2.id();
    }
}