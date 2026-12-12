package com.camelgames.doomsdayserver.configs;

import com.camelgames.GameEnum;
import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameUtility;
import com.google.common.collect.Lists;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public enum TechEffectType implements GameEnum {
    allianceFlagLimit(50462770), //
    allianceMemberLimit(50462765), //

    //所有战斗都加的战斗效果
    battleAtt(50397254), //
    battleDef(50397279), //
    battleHp(50397255), //

    //进攻其他人城市的加成效果
    battleAttackerAtt(50397332), //
    battleAttackerDef(50397313),
    battleAttackerHp(50397333),

    //防守自己城市加的效果
    battleDefenderAtt(50397267), //
    battleDefenderHp(50397262), //
    battleCityDefence(50397325),

    battleTowerSpellCD(50397326), 
    battleTowerSpellAttack(50397327), 
    battleTowerRocketAttack(50397317),
    battleTowerRocketCD(50397318),
    battleTowerMissileAttack(50397319),
    battleTowerMissileCD(50397320),
    battleTowerBoltBombAttack(50397321), 
    battleTowerBoltBombCD(50397322),
    battleTowerMachineGunAttack(50397323),
    battleTowerMachineGunCD(50397324),

    battleAttackFront(50397213), 
    battleAttackMiddle(50397215), 
    battleAttackBack(50397217),

    battleDefenceFront(50397275), 
    battleDefenceMiddle(50397276), 
    battleDefenceBack(50397277),

    battleHpFront(50397214),
    battleHpMiddle(50397216),
    battleHpBack(50397218),
    
    crossBattleAttackFront(50397369), //跨服近程攻击加成
    crossBattleDefenceFront(50397370), //跨服近程防御加成
    crossBattleHpFront(50397371), //跨服近程血量加成

    crossBattleAttackMiddle(50397372),
    crossBattleDefenceMiddle(50397373),
    crossBattleHpMiddle(50397374),

    crossBattleAttackBack(50397375),
    crossBattleDefenceBack(50397376),
    crossBattleHpBack(50397377),

    crossBattleBuff(50397406), //和50397341逻辑类似，同时加跨服的攻击、防御和生命 

    battleAddDamageToFar(50397245),
    battleAddDamageToMiddle(50397246),
    battleAddDamageToNear(50397247),

    battleSubDamageFromFar(50397335),
    battleSubDamageFromMiddle(50397336),
    battleSubDamageFromNear(50397337),

    battleEvadeFront(50397394), // --近程闪避
    battleEvadeMiddle(50397395), // --中程闪避
    battleEvadeBack(50397396), //--远程闪避
    battleCriticalFront(50397398), //--近程暴击
    battleCriticalMiddle(50397399), // --中程暴击
    battleCriticalBack(50397400), //--远程暴击
    battleAccuracyFront(50397402), //--近程命中
    battleAccuracyMiddle(50397403), //--中程命中
    battleAccuracyBack(50397404), //--远程命中
    battleBioTechEvade(50397397), //--丧尸闪避
    battleBioTechCritical(50397401), //--丧尸暴击
    battleBioTechAccuracy(50397405), //--丧尸命中    

    constructionSpeed(50397203), //
    cureSpeed(50397207), //
    farmFoodSpeed(50397270), //
    farmRareEarthSpeed(50397273), //
    farmMojoSpeed(50397274), //
    farmSpeed(50397244), //
    farmIronSpeed(50397272), //
    farmOilSpeed(50397271), //
    //    battleIncreaseDamageInAB(50397316), // 提高部队巅峰战役时的伤害
//    battleDecreaseDamageInAB(50397317), // 降低部队巅峰战役时受到的伤害
    baseFarmSpeed(50397328), //基础采集速率，如果为0那么按照1000计算
    foodConsumption(50397191), //
    foodProduction(50462729), // 建筑单独计算
    foodProductionPercent(50397201), // 百分比效果值,不需要单独计算
    foodProtection(50462743), //
    foodStock(50462753), //农场容量上限提升
    forgingTime(50397264), //
    freeAccelerationTime(50462760), //
    helpNumber(50462761), //
    helpTime(50462762), //
    rareEarthProduction(50462727), // 建筑单独计算
    rareEarthProductionPercent(50397199), // 百分比效果值,不需要单独计算
    rareEarthProtection(50462741), //
    rareEarthStock(50462751), //
    marchSpeed(50397221), //
    puppetLimit(50462745), //
    puppetRecruitmentSpeed(50397281), //
    puppetAdd(50462810), // 傀儡补充(技能)
    pveMarchSpeed(50397283), //
    reinforceCityMarchSpeed(50397329), // 协防盟友个人城市    
    rallySoldierCount(50462805), //
    rallyTroopCount(50462806), //
    recruitLimit(50462735), //
    recruitmentSpeed(50397205), // 建筑单独计算
    reforcementCapacity(50462807), //
    reforcementCapacityAddRate(50397330), //城内驻军上限比例
    researchSpeed(50397209), //
    resProductionRate(50397284), //全部资源的产量提升
    staminaAdd(50462803), //
    staminaAddSpeed(50397268), //
    ironProduction(50462725), // 建筑单独计算
    ironProductionPercent(50397197), // 百分比效果值,不需要单独计算
    ironProtection(50462739), //
    ironStock(50462749), //
    storeCapacity(50397282), //
    taxScoreRatio(50397237), //
    toQueue(50462763), //
    transportRate(50397226), //
    troopLoad(50397212), //
    troopSoldierLimit(50462802), // 出兵队伍上线数量
    troopSoldierLimitPercent(50397286), // 出兵队伍上线百分比
    wallHpLimit(50462755), //
    oilProduction(50462723), // 建筑单独计算
    oilProductionPercent(50397195), // 百分比效果值,不需要单独计算
    oilProtection(50462737), //
    oilStock(50462747), //
    woundedCapacity(50462733), //伤兵基础容量
    woundedCapacityRate(50397285), // 伤兵容量比例增加
    woundedExtraCapacity(50462873), //伤兵额外容量
    woundedConsumption(50397211), //
    woundedRate(50397269), //
    battleFieldFirstAdd(50462811), // 战场急救
    battleMassacre(50397312), // 消灭伤兵    
    itemMagicCrystalProduction(50462813), // 魔晶石产量
    itemMagicCrystalProductionPercent(50397287), // 魔晶石产量百分比效果值
    itemMagicCrystalStock(50462814), // 魔晶石产量上限
    
    
    battleAngelHp(50397290), // 天使生命
    battleAngelAtt(50397291), // 天使攻击
    battleAngelDef(50397292), // 天使防御
    
   
    holyFlame(50397294), // 圣焰术
    angleLimit(50462852),// 丧尸兵拥有上限
    undeadConvertRate(50397295), //亡灵转换预提
    soulsHall(50462818), // 英灵殿
    resetSuperResourceNode(50462819), // 矿产重置
    petStaminaRecovery(50397300), // 活力之星
    killMonsterXP(50397301), // 升级帮手，杀怪经验
    recruitmentDescSpeed(50397302), // 招募时间减少,最大效果值800
    engineerConstructionSpeed(50397303), // 工程师独有的建筑效果
    spyMarchSpeed(50397331),//侦查速度效果
    hieronCannon(50462824), // 联盟大炮
    hieronProtect(50462825), // 神之守护
//    heroGovernorCount(50462827), //内政英雄数量
//    heroResourceCount(50462828), //资源英雄数量
//    heroStrategyCount(50462829), //战略英雄数量
//    heroFightCount(50462830), //战斗英雄数量
    refugeeCount(50462831), //难民数量上限
    attackWorldBoss(50397334), //攻击世界boss的加成
    reduceFoodAmount(50462838), // 粮食消耗减少指定值,比如10000
    reduceOilAmount(50462839), // 油消耗减少指定值,比如10000
    reduceIronAmount(50462840), // 铁消耗减少指定值,比如10000
    reduceRareEarthAmount(50462841), // 稀土消耗减少指定值,比如10000
    
    tqtb(50397339), // 进攻己方城市的部队伤害降低$0%
    rallySizeAdd(50397340),//集结士兵单位上限提升$0%
    alliBattleBuff(50397341),//秘境/巅峰中，攻击、防御、血量提升$0%
    recoverWound(50397342), // 每次战斗结束后立即恢复$0%伤兵
    weak(50397343), // 选择一个城市，使其所有守城部队的伤害降低$0%，持续$1，效果不可叠加  主动 
    defenceWeak(50397344),//选择一个城市，使其所有守城部队受到伤害提升$0%，持续$1，效果不可叠加  主动 
    deadToWound(50397345),//技能使用后$0时间内，战斗死兵$1%转化为伤兵  主动
    killSolider(50397346),//技能使用后$0时间内，单人进攻战斗，将敌方伤兵的$1%转化为死兵（攻打指挥官城市生效） 主动 
    crit(50397347), // 己方士兵$0%概率暴击，打出双倍伤害
    airForce(50462842),//召唤空军攻击全体敌人，攻击力为己方存活士兵单位数*$0，冷却时间$1秒
    battleShield(50397348),//技能使用后$0时间内，战斗开始己方近程士兵获得护盾，可承受$0伤害值    主动 
    hitMaxArmy(50462843),//战术核弹打击敌方单位数最多的兵种，攻击力为己方存活士兵单位数*$0，冷却时间$1秒
    muteEnemy(50462844),//向敌方阵地投射3组磁暴炸弹，攻击力为己方存活士兵单位数*$0，并有35%概率使目标哑火2秒，冷却时间$1秒
    doubleStrike(50397431), // 迅猛打击
    tacticsBlocking(50397449), // 战术走位

    
    
    troopSoldierExtraLimit(50462870), //额外部队士兵单位上限
    crossTroopSoldierExtraLimit(50462871), //跨服额外部队士兵单位上限
    specialTroopSoldierExtraLimit(50462874), //特殊的额外部队士兵单位上限，本服全上，跨服1.5倍

    deadToZombieHospitalRate(50397350),//"死亡士兵转化比例+$0%"
    angelRecruitmentSpeed(50397351), // 丧尸兵招募速度
    guardianConvertRate(50397352), // 守护转换

    dungeonAttackAdd(50397359), // 地牢攻击加成
    dungeonHpAdd(50397360), // 地牢加血加成
    
    guardianLimit(50462848), // 守护上限
    
    ZombiePetExploreCount(50462847),//僵尸宝宝探索次数
    ZombieHospitalCapacity(50462849), //生化医院上限
    ZombieHospitalFluid(50462853), //生化医院培养液属性
    ZombieFluidRecoverSpeed(50462854),//生化医院培养液恢复速度属性
    ZombieSoliderAttack(50397353),//"丧尸兵攻击+$0%",
    ZombieSoliderHP(50397354),//"丧尸兵血量+$0%",
    ZombieSoliderDef(50397355),//"丧尸兵防御+$0%",
    angelRecruimentLimit(50462850), // 天使招募上限
    ZombieSoliderMarchMax(50462851),// "丧尸兵出兵上限+$0",

    crossZombieSoliderAttack(50397381), //"跨服丧尸兵攻击+$0%",
    crossZombieSoliderDef(50397382), //"跨服丧尸兵防御+$0%",    
    crossZombieSoliderHP(50397383), //"跨服丧尸兵血量+$0%",
    
    ZombieSkill1(50397362),
    ZombieSkill2(50397363),
    ZombieSkill3(50397364),
    

    TitanPassiveEffect1(84017154),
    TitanPassiveEffect2(84017155),
    TitanPassiveEffect3(84017156),
    TitanPassiveEffect4(84017157),
    TitanPassiveEffect5(84017158),
    TitanPassiveEffect6(84017159),
    TitanPassiveEffect7(84017160),
    TitanPassiveEffect8(84017161),
    
    TitanHp1(50462864),//源神生命
    TitanAttack1(50462865),//源神攻击
    TitanDefence1(50462866),//源神防御
    
    TitanHp2(50462867),//源神生命
    TitanAttack2(50462868),//源神攻击
    TitanDefence2(50462869),//源神防御
    
    TitanAttackSub(50397385),
    TitanDefenceSub(50397386),
    TitanHpSub(50397387),
    
    Titan1Atteck(50397388),//源神攻击 +$0%
    Titan1Defence(50397389),//源神防御+$0%
    Titan1Hp(50397390 ),//源神血量+$0%
    Titan2Atteck(50397391),//女皇攻击+$0%
    Titan2Defence(50397392),//女皇防御+$0%
    Titan2Hp(50397393),//女皇血量+$0%

    WarPlaneAttack(50397462),
    WarPlaneDefence(50397463),
    WarPlaneHp(50397464),

    
    TitanAllAttack(50397378), // 泰坦攻击+%
    TitanAllDefend(50397379), // 泰坦防御+%
    TitanAllHp(50397380), // 泰坦血量+%
    
    //给泰坦技能增加效果的gid 特殊处理
    TitanSkillAddEffect1(100925443),
    TitanSkillAddEffect2(100925444),
    TitanSkillAddEffect3(100925445),
    TitanSkillAddEffect4(100925447),
    TitanSkillAddEffect5(100925448),
    TitanSkillAddEffect6(100925449),

    // 给战机技能增加效果的gid 特殊处理
    FighterSkillAddEffect1(101449730),
    FighterSkillAddEffect2(101449736),
    
    //军备给单独士兵加的属性
    SoliderEffect1(50462875), //勇士攻击+3
    SoliderEffect2(50462876), //勇士防御+1
    SoliderEffect3(50462877), //勇士血量+20
    SoliderEffect4(50462878), //决斗者攻击提升$0
    SoliderEffect5(50462879), //决斗者防御提升$0
    SoliderEffect6(50462880), //决斗者生命提升$0
    SoliderEffect7(50462881), //喷火车攻击提升$0
    SoliderEffect8(50462882), //喷火车防御提升$0
    SoliderEffect9(50462883), //喷火车生命提升$0
    SoliderEffect10(50462884), //装甲兵攻击提升$0
    SoliderEffect11(50462885), //装甲兵防御提升$0
    SoliderEffect12(50462886), //装甲兵生命提升$0
    SoliderEffect13(50397413), //装甲兵的生命提升10%
    SoliderEffect14(50397407), //装甲兵受到的伤害降低10%（科技效果）
    SoliderEffect15(50462887), //机枪兵攻击提升$0
    SoliderEffect16(50462888), //机枪兵防御提升$0
    SoliderEffect17(50462889), //机枪兵生命提升$0
    SoliderEffect18(50462890), //火箭炮兵攻击提升$0
    SoliderEffect19(50462891), //火箭炮兵防御提升$0
    SoliderEffect20(50462892), //火箭炮兵生命提升$0
    SoliderEffect21(50397414), //火箭炮兵受到的伤害降低$0
    SoliderEffect22(50462893), //摩托车攻击提升$0
    SoliderEffect23(50462894), //摩托车防御提升$0
    SoliderEffect24(50462895), //摩托车生命提升$0
    SoliderEffect25(50462896), //磁暴兵攻击提升$0
    SoliderEffect26(50462897), //磁暴兵防御提升$0
    SoliderEffect27(50462898), //磁暴兵生命提升$0
    SoliderEffect28(50397416), //磁暴兵能受到电场庇护，有$0的概率闪避敌人攻击
    SoliderEffect29(50462899), //狙击手攻击提升$0
    SoliderEffect30(50462900), //狙击手防御提升$0
    SoliderEffect31(50462901), //狙击手生命提升$0
    SoliderEffect32(50462902), //迫击炮攻击提升$0
    SoliderEffect33(50462903), //迫击炮防御提升$0
    SoliderEffect34(50462904), //迫击炮生命提升$0
    SoliderEffect35(50397415), //迫击炮受到的伤害降低$0
    SoliderEffect36(50397408), //迫击炮造成伤害提升$0
    SoliderEffect37(50462905), //护盾车攻击提升$0
    SoliderEffect38(50462906), //护盾车防御提升$0
    SoliderEffect39(50462907), //护盾车生命提升$0
    SoliderEffect40(50462908), //电磁炮攻击提升$0
    SoliderEffect41(50462909), //电磁炮防御提升$0
    SoliderEffect42(50462910), //电磁炮生命提升$0
    SoliderEffect43(50397417), //电磁炮能受到电场庇护，有$0的概率闪避敌人攻击
    SoliderEffect44(50462911), //生化丧尸攻击提升$0
    SoliderEffect45(50462912), //生化丧尸防御提升$0
    SoliderEffect46(50462913), //生化丧尸生命提升$0
    SoliderEffect47(50397384), //近程单位受到的伤害降低X%
    SoliderEffect48(50397409), //决斗者攻击提升10%
    SoliderEffect49(50397410), //决斗者生命提升10%
    SoliderEffect50(50397411), //喷火车攻击提升10%
    SoliderEffect51(50397412), //喷火车生命提升10%

    

    armamentEffect1(50397418),//有近程部队在战斗内存活时，所有单位受到的伤害降低$0（该效果为最终伤害累乘）
    armamentEffect2(50397421),//部队在战斗中移动时，受到的伤害降低$0
    
    battleAttReduce(50397430), // 全兵种攻击减少
    battleAttReduceTroop(50397440), // 敌方兵力大于我方2倍时，敌方全兵种攻击降低 
    battleAttackFrontAdd(50397422), // 对近战攻击提升
    battleAttackMiddleAdd(50397423), // 对中程攻击提升
    battleAttackBackAdd(50397424), // 对远程攻击提升
    battleAttackZombieAdd(50397425), // 对丧尸攻击提示
    battleDefendFrontAdd(50397432), // 对近战防御提升
    battleDefendMiddleAdd(50397433), // 对中程防御提升
    battleDefendBackAdd(50397434), // 对远程防御提升
    battleDefendZombieAdd(50397435), // 对丧尸防御提升
    battleEnemyFrontAttackReduce(50397426), // 敌方近程攻击降低
    battleEnemyMiddleAttackReduce(50397427), // 敌方中程攻击降低
    battleEnemyBackAttackReduce(50397428), // 敌方远程攻击降低
    battleEnemyZombieAttackReduce(50397429), // 敌方丧尸攻击降低
    battleEnemyFrontDefendReduce(50397436), // 敌方近程防御降低
    battleEnemyMiddleDefendReduce(50397437), // 敌方中程防御降低
    battleEnemyBackDefendReduce(50397438), // 敌方远程防御降低
    battleEnemyZombieDefendReduce(50397439), // 敌方丧尸防御降低
    
    enemyDefendReduce(50397448), // 破甲  战斗前10S，敌方防御降低
    titanAttackReduce(50397447), // 腐蚀毒雾  随机降低敌方1个泰坦伤害
    
    battleAddShield(50397451), // 获得【守护】特技，战斗前10s，单位数最高的2个中后排兵种获得自身攻击值*$0的护盾
    battleBeginAddAtk(50397450), // 开战前20秒 攻击加成
    addInductiveState(50397452), // 中远程兵种里单位数最高的2个兵种，攻击时有$0几率使目标进入感电状态，额外受到每秒$1的感电伤害
    inductiveAttackReduce(50397453), // 遭受感电的敌人造成的伤害降低
    inductiveRaiseDamaged(50397454), // 遭受感电的敌人受到的伤害提升
    raiseInductProb(50397455), // 释放感电的几率提升
    tankGlory(50397456), // 获得【近卫荣耀】特技，近程生命提升$0%，且近程兵种会替其他兵种和泰坦分担$1%伤害
    breakShield(50397457), // 获得破盾特技，攻击有护盾的单位时，伤害增加$0
    superCritical(50397458), // 弱点突击， 中后排20%概率打出2倍伤害
    attValuePlus(50462916), // 鹰眼侦破，士兵攻击绝对值额外提升
    airstrike(50397469), // 空袭，战斗前20s，敌军全兵种攻击降低26%
    energyBarrier(50397468), // 战斗开始，泰坦、战机获得能量屏障，可抵挡自身生命值*15%的伤害，屏障持续10秒
    empWave(50397493), // 电磁脉冲波  战斗前20s，敌方全兵种生命、防御降低
    energyAmmo(50397494), // 高能弹药 单位数最高的2个兵种，攻击后有30%概率使目标陷入燃烧状态2秒，每秒造成$0伤害

    airSupport(50397495), // 蒂法原本的突破技能【空中支援】伤害提升
    magneticShield(50397498), // 依恩原本的突破技能【磁流体护盾】效果提升

    energyConfinement(50462929), // 能量禁锢
    ;

    private final int id;

    private TechEffectType(int gid) {
        this.id = gid;
    }

    @Override
    public int id() {
        return this.id;
    }

    static {
        IdEnum.check(TechEffectType.class);
    }

    public int getId() {
        return id;
    }

    public static TechEffectType get(Integer key) {
        return IdEnum.get(TechEffectType.class, key);
    }

    public static List<TechEffectType> BuildingSperateTech = Lists.newArrayList(TechEffectType.recruitmentSpeed, TechEffectType.foodProduction, TechEffectType.oilProduction,
            TechEffectType.ironProduction, TechEffectType.rareEarthProduction);

    public static final TechEffectType[] battleEffectTypes = new TechEffectType[] { TechEffectType.battleAttackFront, TechEffectType.battleAttackMiddle,
            TechEffectType.battleAttackBack, TechEffectType.battleDefenceFront, TechEffectType.battleDefenceMiddle, TechEffectType.battleDefenceBack,
            TechEffectType.battleHpFront, TechEffectType.battleHpMiddle, TechEffectType.battleHpBack, TechEffectType.crit , TechEffectType.airForce,TechEffectType.battleShield,TechEffectType.hitMaxArmy,TechEffectType.muteEnemy
            ,TechEffectType.ZombieSoliderAttack,TechEffectType.ZombieSoliderHP, TechEffectType.ZombieSoliderDef, TechEffectType.recoverWound,TechEffectType.doubleStrike,TechEffectType.tacticsBlocking,
            ZombieSkill1,ZombieSkill2,ZombieSkill3,
            TitanPassiveEffect1,TitanPassiveEffect2,TitanPassiveEffect3,TitanPassiveEffect4,TitanPassiveEffect5,TitanPassiveEffect6,TitanPassiveEffect7,TitanPassiveEffect8,
            TitanHp1,TitanAttack1,TitanDefence1,TitanHp2,TitanAttack2,TitanDefence2,
            Titan1Atteck, Titan1Defence, Titan1Hp, Titan2Atteck, Titan2Defence, Titan2Hp,
            WarPlaneAttack, WarPlaneDefence, WarPlaneHp,
            battleEvadeFront, battleEvadeMiddle, battleEvadeBack, 
            battleCriticalFront, battleCriticalMiddle, battleCriticalBack,
            battleAccuracyFront, battleAccuracyMiddle, battleAccuracyBack,
            battleBioTechEvade, battleBioTechCritical, battleBioTechAccuracy,
            SoliderEffect1,SoliderEffect2,SoliderEffect3,SoliderEffect4,SoliderEffect5,SoliderEffect6,
            SoliderEffect7,SoliderEffect8,SoliderEffect9,SoliderEffect10,SoliderEffect11,SoliderEffect12,
            SoliderEffect13,SoliderEffect14,SoliderEffect15,SoliderEffect16,SoliderEffect17,SoliderEffect18,
            SoliderEffect19,SoliderEffect20,SoliderEffect21,SoliderEffect22,SoliderEffect23,SoliderEffect24,
            SoliderEffect25,SoliderEffect26,SoliderEffect27,SoliderEffect28,SoliderEffect29,SoliderEffect30,
            SoliderEffect31,SoliderEffect32,SoliderEffect33,SoliderEffect34,SoliderEffect35,SoliderEffect36,
            SoliderEffect37,SoliderEffect38,SoliderEffect39,SoliderEffect40,SoliderEffect41,SoliderEffect42,
            SoliderEffect43,SoliderEffect44,SoliderEffect45,SoliderEffect46,armamentEffect1,armamentEffect2,
            SoliderEffect47,SoliderEffect48,SoliderEffect49,SoliderEffect50,SoliderEffect51, battleAttackFrontAdd, battleAttackMiddleAdd,
            battleAttackBackAdd, battleAttackZombieAdd, battleDefendFrontAdd, battleDefendMiddleAdd, battleDefendBackAdd, battleDefendZombieAdd,
            battleEnemyFrontAttackReduce, battleEnemyMiddleAttackReduce, battleEnemyBackAttackReduce, battleEnemyZombieAttackReduce,
            battleEnemyFrontDefendReduce, battleEnemyMiddleDefendReduce, battleEnemyBackDefendReduce, battleEnemyZombieDefendReduce,
            battleAddShield, battleBeginAddAtk, addInductiveState, inductiveAttackReduce, inductiveRaiseDamaged, raiseInductProb, tankGlory, breakShield, superCritical,
            attValuePlus, airstrike, energyBarrier, empWave, energyAmmo, airSupport, magneticShield
    };
    
    public static final TechEffectType[] titanSpecialEffectTypes = new TechEffectType[] { 
    		TitanSkillAddEffect1,TitanSkillAddEffect2,TitanSkillAddEffect3,TitanSkillAddEffect4,TitanSkillAddEffect5,TitanSkillAddEffect6
    };

    // 战机的和泰坦有点区别，上了哪个战机才对哪个战机生效，所以加到fighterService.getFighterEffects里面，这里记录一下
    public static final TechEffectType[] fighterSpecialEffectTyps = new TechEffectType[] {
            FighterSkillAddEffect1, FighterSkillAddEffect2
    };
    
    public static final TechEffectType[] attTypes = new TechEffectType[] { TechEffectType.battleAttackFront, TechEffectType.battleAttackMiddle,
            TechEffectType.battleAttackBack, TechEffectType.ZombieSoliderAttack };

    public static final TechEffectType[] defTypes = new TechEffectType[] { TechEffectType.battleDefenceFront, TechEffectType.battleDefenceMiddle,
            TechEffectType.battleDefenceBack, TechEffectType.ZombieSoliderDef };

    public static final TechEffectType[] hpTypes = new TechEffectType[] { TechEffectType.battleHpFront, TechEffectType.battleHpMiddle,
            TechEffectType.battleHpBack, TechEffectType.ZombieSoliderHP };
    
    public static final TechEffectType[] reduceAttTypes = new TechEffectType[] { battleEnemyFrontAttackReduce, battleEnemyMiddleAttackReduce, 
            battleEnemyBackAttackReduce, battleEnemyZombieAttackReduce };
    
    public static final TechEffectType[] reduceDefTypes = new TechEffectType[] { battleEnemyFrontDefendReduce, battleEnemyMiddleDefendReduce, 
            battleEnemyBackDefendReduce, battleEnemyZombieDefendReduce };
    
    
    public static final TechEffectType[] titanAttTypes = new TechEffectType[] { Titan1Atteck, Titan2Atteck };
    public static final TechEffectType[] titanDefTypes = new TechEffectType[] { Titan1Defence, Titan2Defence };
    public static final TechEffectType[] titanHpTypes = new TechEffectType[] { Titan1Hp, Titan2Hp };
    

    public static final TechEffectType[] crossBattleEffectTypes = new TechEffectType[] { TechEffectType.crossBattleAttackFront,

            TechEffectType.crossBattleDefenceFront,

            TechEffectType.crossBattleHpFront,

            TechEffectType.crossBattleAttackMiddle,

            TechEffectType.crossBattleDefenceMiddle,

            TechEffectType.crossBattleHpMiddle,

            TechEffectType.crossBattleAttackBack,

            TechEffectType.crossBattleDefenceBack,

            TechEffectType.crossBattleHpBack,

            TechEffectType.crossZombieSoliderAttack,

            TechEffectType.crossZombieSoliderDef,

            TechEffectType.crossZombieSoliderHP,

            TechEffectType.crossBattleBuff,
    };

    public static final Map<TechEffectType, TechEffectType> crossBattleEffectMap = new HashMap<TechEffectType, TechEffectType>() {
        {
            put(TechEffectType.crossBattleAttackFront, TechEffectType.battleAttackFront);
            put(TechEffectType.crossBattleDefenceFront, TechEffectType.battleDefenceFront);
            put(TechEffectType.crossBattleHpFront, TechEffectType.battleHpFront);
            put(TechEffectType.crossBattleAttackMiddle, TechEffectType.battleAttackMiddle);
            put(TechEffectType.crossBattleDefenceMiddle, TechEffectType.battleDefenceMiddle);
            put(TechEffectType.crossBattleHpMiddle, TechEffectType.battleHpMiddle);
            put(TechEffectType.crossBattleAttackBack, TechEffectType.battleAttackBack);
            put(TechEffectType.crossBattleDefenceBack, TechEffectType.battleDefenceBack);
            put(TechEffectType.crossBattleHpBack, TechEffectType.battleHpBack);
            put(TechEffectType.crossZombieSoliderAttack, TechEffectType.ZombieSoliderAttack);
            put(TechEffectType.crossZombieSoliderDef, TechEffectType.ZombieSoliderDef);
            put(TechEffectType.crossZombieSoliderHP, TechEffectType.ZombieSoliderHP);

        }
    };
    public static boolean isBattleType(int gid) {
        for (TechEffectType t : attTypes) {
            if (t.id == gid) {
                return true;
            }
        }

        for (TechEffectType t : defTypes) {
            if (t.id == gid) {
                return true;
            }
        }

        for (TechEffectType t : hpTypes) {
            if (t.id == gid) {
                return true;
            }
        }
        return false;
    }
    public static final TechEffectType[] pvpBattleEffectTypes = new TechEffectType[] { TechEffectType.battleAddDamageToFar,
            TechEffectType.battleAddDamageToMiddle, TechEffectType.battleAddDamageToNear, TechEffectType.battleSubDamageFromFar,
            TechEffectType.battleSubDamageFromMiddle, TechEffectType.battleSubDamageFromNear, TechEffectType.enemyDefendReduce, 
            TechEffectType.titanAttackReduce, TechEffectType.energyConfinement};

    private static final Map<Integer, TechEffectType[]> convertValueMap = new HashMap<Integer, TechEffectType[]>() {
        {
            put(TechEffectType.battleAtt.id(), TechEffectType.attTypes);
            put(TechEffectType.battleDef.id(), TechEffectType.defTypes);
            put(TechEffectType.battleHp.id(), TechEffectType.hpTypes);
            put(TechEffectType.TitanAllAttack.id(), TechEffectType.titanAttTypes);
            put(TechEffectType.TitanAllDefend.id(), TechEffectType.titanDefTypes);
            put(TechEffectType.TitanAllHp.id(), TechEffectType.titanHpTypes);
            put(TechEffectType.battleAttReduce.id(), TechEffectType.titanAttTypes);
            put(TechEffectType.battleAttReduceTroop.id(), TechEffectType.reduceAttTypes);
        }
    };

    public static Map<Integer, Integer> convertGlobalEffects(Map<Integer, Integer> effects) {
        Map<Integer, Integer> newEffects = new HashMap<>();
        for (Map.Entry<Integer, Integer> entry : effects.entrySet()) {
            if (convertValueMap.containsKey(entry.getKey())) {
                TechEffectType[] types = convertValueMap.get(entry.getKey());
                for (TechEffectType type : types) {
                    GameUtility.add(newEffects, type.id(), entry.getValue());
                }
            } else {
                GameUtility.add(newEffects, entry.getKey(), entry.getValue());
            }
        }
        return newEffects;
    }
}