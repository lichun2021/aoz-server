package com.camelgames.doomsdayserver.lua.server.BattleEngine;

import com.camelgames.GameEnum;
import com.camelgames.IdEnum;
import com.google.common.collect.ImmutableMap;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

strictfp public class BattleGlobal {

    public static Map<Integer, Integer> ListToTable(List<Integer> mp) {
        if (mp == null) {
            return null;
        }
        
        Map<Integer, Integer> result = new TreeMap<>();
        
        for (int i = 0; i < mp.size(); i += 2) { //Lua下标从1开始
            result.put(mp.get(i), mp.get(i + 1));
        }
        return result;
    }
    
    public static enum RoleState implements GameEnum {
        Idle(1),
        Move(2),
        Attack(3),
        Dead(4),
        Win(5),
        Skill(6);

        static {
            IdEnum.check(RoleState.class);
        }

        private final int id;

        private RoleState(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }
    }

    public static enum DWarriorType implements GameEnum {
        FootMan(1),
        GunMan(2),
        RocketMan(3),
        Sniper(4),
        FlameCar(5),
        Cannon(6),
        FightCar(7),
        Moto(8),
        ArmorMan(9),
        LaserGun(10),
        TeslaMan(11),
        ShieldCar(12),
        BioTech(70),
        Titan_Empress(20),
        Titan_Bison(21),
        Titan_Bison_Skin_68222979(68222979),
        Titan_Empress_Skin_68222978(68222978),
        Titan_Empress_Skin_68222981(68222981),
        Titan_Bison_Skin_68222982(68222982),
        WarPlane(66),
        WarPlane_Bot(67),
        WarPlane_Wingman(68),
        //                --enemy        
        Enemy_Creep(101),
        Enemy_Butcher(102),
        Enemy_Bear(103),
        Enemy_Eater(104),
        Enemy_Blade(105),
        Enemy_Mother(106),
        Enemy_Dog(107),
        Enemy_Zombie(108),
        Enemy_ZombieA(109),
        Enemy_ZombieAA(110),
        Enemy_ZombieB(111),
        Enemy_ZombieBB(112),
        Enemy_MiniExp(113),
        Enemy_BigEye(114),

        Boss_Worm(201),
        Boss_Dragon(202),
        Boss_Worm1(203),
        Boss_Worm2(204),
        Boss_Terr(205),
        Boss_TerrGroup(206),
        Boss_Worm3(207),
        Boss_Worm4(208),
        Boss_Alli(209),
        Boss_Buster(210),
        Boss_WildWorm(211),
        Boss_SelfExp(212),
        Boss_Uranium(213),

        Boss_World(500),
        Boss_WorldMan(501),
        Boss_WorldTurkey(502),
        Boss_ZombieKing(503),
        Boss_Dungeon_1(504),
        Boss_Dungeon_2(505),
        Boss_DungeonBio(506),
        Boss_SurvivalWorm(507),
        Dragon(510),
        Unicorn(520),

        Boss_AllianceDaily1(1001),
        Boss_AllianceDaily2(1002),
        Boss_AllianceDaily3(1003),
        Boss_AllianceDaily4(1004),

        TroopTrunk(10000),
        SpyCraft(11000),
        FarmTrunk(12000),
        CorePower(13000),
        ShieldTrunk(14000),
        OW_Car(15000),

        QMCannon(20000),
        QMDD_car(20001),
        QMFightCar(20002),
        QMFlameCar(20003),
        QMLaserGun(20004),
        QMShieldCar(20005),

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

        DE_MiniExp1(5401),
        DE_MiniExp2(5402),
        DE_MiniExp3(5403),
        DE_MiniExp4(5404),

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
        DE_BossAlli(6501),;
        static {
            IdEnum.check(DWarriorType.class);
        }

        private final int id;

        private DWarriorType(int id) {
            this.id = id;
        }


        @Override
        public int id() {
            return this.id;
        }

        public static boolean IsBoss(DWarriorType wtype) {
            if (IsBoss_Worm(wtype)) {
                return true;
            }
            switch (wtype) {
            case Enemy_Butcher:
            case Enemy_Bear:
            case Enemy_Eater:
            case Enemy_Blade:
            case Enemy_Mother:
            case Boss_Dragon:
            case Boss_Terr:
            case Boss_Alli:
            case Boss_Buster:
            case Boss_AllianceDaily1:
            case Boss_AllianceDaily2:
            case Boss_AllianceDaily3:
            case Boss_AllianceDaily4:
                return true;
            default:
                return false;
            }
        }

        public static boolean IsZombieFrame(DWarriorType wtype) {
            switch (wtype) {
            case Enemy_Dog:
            case Enemy_Zombie:
            case Enemy_ZombieA:
            case Enemy_ZombieAA:
            case Enemy_ZombieB:
            case Enemy_ZombieBB:
                return true;
            default:
                return false;
            }            
        }

        public static boolean IsBoss_Worm(DWarriorType wtype) {
            switch (wtype) {
            case Boss_Worm:
            case Boss_Worm1:
            case Boss_Worm2:
            case Boss_Worm3:
            case Boss_Worm4:
            case Boss_WildWorm:
            case Boss_SurvivalWorm:
                return true;
            default:
                return false;
            }
        }

        public static boolean IsBoss_Daily(DWarriorType wtype) {
            switch (wtype) {
            case Boss_AllianceDaily1:
            case Boss_AllianceDaily2:
            case Boss_AllianceDaily3:
            case Boss_AllianceDaily4:
                return true;
            default:
                return false;
            }
        }

        public static boolean IsBoss_Dungeon(DWarriorType wtype) {
            switch (wtype) {
            case Boss_Dungeon_1:
            case Boss_Dungeon_2:
            case Boss_DungeonBio:
                return true;
            default:
                return false;
            }
        }

        public static boolean IsWorldBoss(DWarriorType wtype) {
            switch (wtype) {
            case Boss_World:
            case Boss_WorldMan:
            case Boss_WorldTurkey:
            case Boss_DungeonBio:
                return true;
            default:
                return false;
            }
        }

        public static boolean IsTitan(DWarriorType wtype) {
            return wtype == DWarriorType.Titan_Empress || wtype == DWarriorType.Titan_Bison;
        }

        public static boolean IsWarPlane(DWarriorType wtype) {
            return wtype == DWarriorType.WarPlane;
        }

        public static boolean IsTitanOrWP(DWarriorType wtype) {
            return DWarriorType.IsTitan(wtype) || DWarriorType.IsWarPlane(wtype);
        }

        private static TreeMap<DWarriorType, Boolean> CommonWarriorTypes = new TreeMap<DWarriorType, Boolean>() {
            {
                put(DWarriorType.FootMan, true);
                put(DWarriorType.GunMan, true);
                put(DWarriorType.RocketMan, true);
                put(DWarriorType.Sniper, true);
                put(DWarriorType.FlameCar, true);
                put(DWarriorType.Cannon, true);
                put(DWarriorType.FightCar, true);
                put(DWarriorType.Moto, true);
                put(DWarriorType.ArmorMan, true);
                put(DWarriorType.LaserGun, true);
                put(DWarriorType.TeslaMan, true);
                put(DWarriorType.ShieldCar, true);
                put(DWarriorType.BioTech, true);
            }
        };

        public static boolean IsCommonWarrior(DWarriorType wtype) {
            return CommonWarriorTypes.getOrDefault(wtype, false);
        }
        
        public static TreeMap<DWarriorType, Double> CreateWarriorTypeMap_Normal(Double vv) {
            final Double v = (vv != null) ? vv : new Double(0); //Java closure需要用final，改了一下变量名
            return new TreeMap<DWarriorType, Double>() {
                {
                    put(DWarriorType.FootMan, v);
                    put(DWarriorType.GunMan, v);
                    put(DWarriorType.RocketMan, v);
                    put(DWarriorType.Sniper, v);
                    put(DWarriorType.FlameCar, v);
                    put(DWarriorType.Cannon, v);
                    put(DWarriorType.FightCar, v);
                    put(DWarriorType.Moto, v);
                    put(DWarriorType.ArmorMan, v);
                    put(DWarriorType.LaserGun, v);
                    put(DWarriorType.TeslaMan, v);
                    put(DWarriorType.ShieldCar, v);
                    put(DWarriorType.BioTech, v);
                }
            };
        }

        private static TreeMap<DWarriorType, Boolean> MissFront2WarPlaneTypes = new TreeMap<DWarriorType, Boolean>() {
            {
                put(DWarriorType.FootMan, true);
	            put(DWarriorType.FlameCar, true);
	            put(DWarriorType.FightCar, true);
	            put(DWarriorType.ArmorMan, true);
	            put(DWarriorType.WarPlane_Bot, true);
	            put(DWarriorType.Enemy_Creep, true);
	            put(DWarriorType.Enemy_Butcher, true);
	            put(DWarriorType.Enemy_Dog, true);
	            put(DWarriorType.Enemy_Zombie, true);
	            put(DWarriorType.Enemy_ZombieB, true);
            }
        };

        public static boolean IsMissFrontWarrior(DWarriorType wtype) {
            return MissFront2WarPlaneTypes.getOrDefault(wtype, false);
        }

    }

    public static enum SkillSideType implements GameEnum {
        All(0),
        Defend(1),
        Attack(2),;

        static {
            IdEnum.check(SkillSideType.class);
        }

        private final int id;

        private SkillSideType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }
    }

    public static enum SkillCastCondition implements GameEnum {
        Attacker(0),
        Attackee(1),;

        static {
            IdEnum.check(SkillCastCondition.class);
        }

        private final int id;

        private SkillCastCondition(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }
    }

    public static enum SkillCastType implements GameEnum {
        ByCount(0),
        ByChance(1),;

        static {
            IdEnum.check(SkillCastType.class);
        }

        private final int id;

        private SkillCastType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }
    }

    public static enum SkillEffectType implements GameEnum {
        Buff(0), //释放buff
        DoDamage(1), //伤害
        RefDamage(2), //反伤
        Block(3), //格挡
        CastAgent(4), //闪电链
        TotalDamage(5), //总伤害不变
        ;

        static {
            IdEnum.check(SkillEffectType.class);
        }

        private final int id;

        private SkillEffectType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }
    }

    public static enum SkillEffectTargetType implements GameEnum {
        Ally(0), //己方随机
        Enemy(1), //敌方随机
        Self(2), //自己伤
        Attackee(3), //自己攻击的对象
        Attacker(4), //攻击自己的对象
        EnemyAll(5),
        AllyAll(6),
        ;

        static {
            IdEnum.check(SkillEffectTargetType.class);
        }

        private final int id;

        private SkillEffectTargetType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }
    }

    /*
    -- 有些技能效果仅在攻击/被攻击时能触发
    -- 没有定义的说明没有上述限制
     */
    public static final Map<SkillEffectType, SkillCastCondition> SkillEffectValidSkillType = ImmutableMap.of(
            SkillEffectType.DoDamage, SkillCastCondition.Attacker,
            SkillEffectType.RefDamage, SkillCastCondition.Attackee,
            SkillEffectType.Block, SkillCastCondition.Attackee,
            SkillEffectType.CastAgent, SkillCastCondition.Attacker
            );

    public static SkillEffectTargetType GetTargetTypeByEffectTypeAndCount(SkillEffectType effectType, int count) {
        if (SkillEffectType.RefDamage == effectType || SkillEffectType.Block == effectType) {
            return SkillEffectTargetType.Attacker;
        }
        if (SkillEffectType.Buff == effectType) {
            if (0 == count) {
                return SkillEffectTargetType.Self;
            } else {
                return -1 == count ? SkillEffectTargetType.AllyAll : SkillEffectTargetType.Ally;
            }
        } else {
            if (0 == count) {
                return SkillEffectTargetType.Attackee;
            } else {
                return -1 == count ? SkillEffectTargetType.EnemyAll : SkillEffectTargetType.Enemy;
            }
        }
    }

    //buff
    public static enum BuffEffectGid implements GameEnum {
        SpeedUp(50462832), //攻速
        DamageResistUp(50462833), //免伤
        AddShield(50462834), //护盾值
        AddShieldOverlay(50397496),	//-- 额外护盾值
        Damage(50462872), //--持续伤害

        AttackUp(50397254), //-- 攻击力
        DefenceUp(50397279), //-- 防御
        HpUp(50397255), //--血量

        AttackUp_Bio(50397353), //-- 攻击力 生化兵
        HpUp_Bio(50397354), //-- HP 生化兵
        DefenceUp_Bio(50397355), //-- 防御 生化兵

        AttackUp_Titan(50397378), //-- 攻击力 泰坦
        DefenceUp_Titan(50397379), //-- 防御 泰坦
        HpUp_Titan(50397380), //-- HP 泰坦
        
        DamageReduce(50397446), // -- 伤害降低 全兵种
        DamageReduce_Titan(50397447), // -- 伤害降低 泰坦
        DamagedAdd(50397454),				// --收到伤害增加
        BanSkill(50397461),			//--技能禁止
        ;

        static {
            IdEnum.check(BuffEffectGid.class);
        }

        private final int id;

        private BuffEffectGid(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }
    }

    public static abstract class BuffGidConverter {
        public Integer EffectGid = null;
        public abstract boolean CheckValid(DWarriorType warriorType);
    }

    private static TreeMap<Integer, BuffGidConverter> BuffGidConvert = new TreeMap<Integer, BuffGidConverter>() {
        {
            {
                BuffGidConverter converter = new BuffGidConverter() {
                    @Override
                    public boolean CheckValid(DWarriorType warriorType) {
                        return !DWarriorType.IsTitanOrWP(warriorType);
                    }
                };
                converter.EffectGid = BuffEffectGid.AttackUp.id;
                put(BuffEffectGid.AttackUp.id, converter);
            }

            {
                BuffGidConverter converter = new BuffGidConverter() {
                    @Override
                    public boolean CheckValid(DWarriorType warriorType) {
                        return !DWarriorType.IsTitanOrWP(warriorType);
                    }
                };
                converter.EffectGid = BuffEffectGid.DefenceUp.id;
                put(BuffEffectGid.DefenceUp.id, converter);
            }

            {
                BuffGidConverter converter = new BuffGidConverter() {
                    @Override
                    public boolean CheckValid(DWarriorType warriorType) {
                        return !DWarriorType.IsTitanOrWP(warriorType);
                    }
                };
                converter.EffectGid = BuffEffectGid.HpUp.id;
                put(BuffEffectGid.HpUp.id, converter);
            }

            {
                BuffGidConverter converter = new BuffGidConverter() {
                    @Override
                    public boolean CheckValid(DWarriorType warriorType) {
                        return warriorType == DWarriorType.BioTech;
                    }
                };
                converter.EffectGid = BuffEffectGid.DefenceUp.id;
                put(BuffEffectGid.DefenceUp_Bio.id, converter);
            }

            {
                BuffGidConverter converter = new BuffGidConverter() {
                    @Override
                    public boolean CheckValid(DWarriorType warriorType) {
                        return warriorType == DWarriorType.BioTech;
                    }
                };
                converter.EffectGid = BuffEffectGid.HpUp.id;
                put(BuffEffectGid.HpUp_Bio.id, converter);
            }

            {
                BuffGidConverter converter = new BuffGidConverter() {
                    @Override
                    public boolean CheckValid(DWarriorType warriorType) {
                        return warriorType == DWarriorType.BioTech;
                    }
                };
                converter.EffectGid = BuffEffectGid.AttackUp.id;
                put(BuffEffectGid.AttackUp_Bio.id, converter);
            }

            {
                BuffGidConverter converter = new BuffGidConverter() {
                    @Override
                    public boolean CheckValid(DWarriorType warriorType) {
                        return DWarriorType.IsTitan(warriorType);
                    }
                };
                converter.EffectGid = BuffEffectGid.AttackUp.id;
                put(BuffEffectGid.AttackUp_Titan.id, converter);
            }

            {
                BuffGidConverter converter = new BuffGidConverter() {
                    @Override
                    public boolean CheckValid(DWarriorType warriorType) {
                        return DWarriorType.IsTitan(warriorType);
                    }
                };
                converter.EffectGid = BuffEffectGid.DefenceUp.id;
                put(BuffEffectGid.DefenceUp_Titan.id, converter);
            }

            {
                BuffGidConverter converter = new BuffGidConverter() {
                    @Override
                    public boolean CheckValid(DWarriorType warriorType) {
                        return DWarriorType.IsTitan(warriorType);
                    }
                };
                converter.EffectGid = BuffEffectGid.HpUp.id;
                put(BuffEffectGid.HpUp_Titan.id, converter);
            }
            
            {
                BuffGidConverter converter = new BuffGidConverter() {
                    @Override
                    public boolean CheckValid(DWarriorType warriorType) {
                        return DWarriorType.IsTitan(warriorType);
                    }
                };
                converter.EffectGid = BuffEffectGid.DamageReduce.id;
                put(BuffEffectGid.DamageReduce_Titan.id, converter);
            }
        }
    };

    public static Integer ConvertValidBuff(int effectGid, DWarriorType warriorType) {
        BuffGidConverter convert = BuffGidConvert.get(effectGid);
        if (convert != null) {
            return convert.CheckValid(warriorType) ? convert.EffectGid : null;
        } else {
            return effectGid;
        }
    }

    public static enum SoldierPropertyType implements GameEnum {
        HP(1),
        Attack(2),
        Defence(3),
        ShieldDamage(4),
        ;

        static {
            IdEnum.check(SoldierPropertyType.class);
        }

        private final int id;

        private SoldierPropertyType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }
    }

    public static enum SoldierRegion implements GameEnum {
        Human(1), //人形单位
        Machinery(2), //机械单位
        Technology(3),;//科技单位

        static {
            IdEnum.check(SoldierRegion.class);
        }

        private final int id;

        private SoldierRegion(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }
    }

    public static final Map<Integer, SoldierRegion> BuildingType2SoldierRegion = ImmutableMap.of(
            16842761, SoldierRegion.Human, //-- 人形单位
            16842782, SoldierRegion.Machinery, //-- 机械单位
            16842783, SoldierRegion.Technology //-- 机械单位
    );

    public static enum SoldierRow implements GameEnum {
        Top(0), //最前排
        Front(1), //前排
        Middle(2), //中排
        Back(3), //后排
        End(4), //泰坦排
        Tail(5),//-- 飞行排
        ;
        static {
            IdEnum.check(SoldierRow.class);
        }

        private final int id;

        private SoldierRow(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }
    }

    public static final Map<Integer, DWarriorType[]> SoldierRow2WarriorTypes = ImmutableMap.of(SoldierRow.Front.id,
            new DWarriorType[] { DWarriorType.FootMan, DWarriorType.FlameCar, DWarriorType.FightCar, DWarriorType.ArmorMan }, SoldierRow.Middle.id,
            new DWarriorType[] { DWarriorType.GunMan, DWarriorType.RocketMan, DWarriorType.Moto, DWarriorType.TeslaMan }, SoldierRow.Back.id,
            new DWarriorType[] { DWarriorType.Sniper, DWarriorType.Cannon, DWarriorType.LaserGun, DWarriorType.ShieldCar });

    public static final Map<Integer, SoldierPropertyType> SoldierPropertyEffect = ImmutableMap.of(

            50397254, SoldierPropertyType.Attack, //-- 攻击提高
            50397255, SoldierPropertyType.HP, //-- 血量提高 
            50397279, SoldierPropertyType.Defence, //-- 防御提高
            50397314, SoldierPropertyType.ShieldDamage //-- 对护盾值的伤害提高
    );

    public static final Map<Integer, SoldierPropertyType> SoldierAttackEffect = ImmutableMap.of(
            50397313, SoldierPropertyType.Defence //-- 防御提高
    );

    public static final Map<Integer, SoldierPropertyType> SoldierDefendEffect = ImmutableMap.of(

            50397267, SoldierPropertyType.Attack //-- 攻击提高
    );

    public static final Map<Integer, SoldierRegion> TargetRegionEffect = ImmutableMap.of(

            50397315, SoldierRegion.Human, // -- 对人形的伤害提高
            50397316, SoldierRegion.Machinery //-- 对机械的伤害提高
    );

    public static final Map<Integer, SoldierRow> TargetRowEffect = ImmutableMap.of(

            50397247, SoldierRow.Front, //-- 对前排的伤害提高
            50397246, SoldierRow.Middle, //-- 对中排的伤害提高
            50397245, SoldierRow.Back //-- 对后排的伤害提高
    );

    public static enum TowerSpellType implements GameEnum {
        MachineGun(100663338),
        Rocket(100663339),
        BoltBomb(100663340),
        Missile(100663341),;

        static {
            IdEnum.check(TowerSpellType.class);
        }

        private final int id;

        private TowerSpellType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }
    }

    public static enum TowerEffectGid implements GameEnum {
        TowerSpell_Attack(50397327),

        TowerSpell_CD(50397326),

        TowerRocket_Attack(50397317),
        TowerRocket_CD(50397318),

        TowerMissile_Attack(50397319),
        TowerMissile_CD(50397320),

        TowerBoltBomb_Attack(50397321),
        TowerBoltBomb_CD(50397322),

        TowerMachineGun_Attack(50397323),
        TowerMachineGun_CD(50397324),;

        static {
            IdEnum.check(TowerEffectGid.class);
        }

        private final int id;

        private TowerEffectGid(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }
    }

    public static final Map<Integer, int[]> TowerGid2EffectGids = ImmutableMap.of(

            TowerSpellType.Rocket.id, new int[] { TowerEffectGid.TowerRocket_Attack.id, TowerEffectGid.TowerRocket_CD.id },
            TowerSpellType.Missile.id, new int[] { TowerEffectGid.TowerMissile_Attack.id, TowerEffectGid.TowerMissile_CD.id },
            TowerSpellType.BoltBomb.id, new int[] { TowerEffectGid.TowerBoltBomb_Attack.id, TowerEffectGid.TowerBoltBomb_CD.id },
            TowerSpellType.MachineGun.id, new int[] { TowerEffectGid.TowerMachineGun_Attack.id, TowerEffectGid.TowerMachineGun_CD.id }
    );
    
    public static final Map<Integer, Integer> HeroSpellEffect2Gid = new TreeMap<Integer, Integer>() {
        {
            put(50397347, 100859975);
            put(50397348, 100859981);
            put(50462842, 100859982);
            put(50462844, 100859984);
            put(50462843, 100859986);
            put(50397431, 100859990);
            put(50397449, 100860000);
        }
    };

    public final static int BioSpellGid_Charge = 50397363;
    public final static int BioSpellGid_PowerAttack = 50397364;
    public final static int BioSpellGid_ReduceTitanAttack = 50397447;

    public final static int BioSpellCharge_BuffGid = 100;
    public final static int BioSpellReduceTitanAttack_BuffGid = 101;
    public final static int ArmyMiscSpell_50397452_BuffGid = 102;

    public final static int WarPlaneSpell_MS_BuffGid = 103;
    public final static int WarPlaneSpell_MS_SubAttack_BuffGid = 104;

    public final static int ArmyMiscSpell_50397493_BuffGid = 105;
    public final static int ArmyMiscSpell_50397494_BuffGid = 106;

    public static enum TitanSpellType implements GameEnum {
        Empress_DefaultAttack(100925442),

        Empress_AddBuff(100925443),
        Empress_Blood(100925444),
        Empress_Tail(100925445),

        Bison_DefaultAttack(100925446),
        Bison_Laser(100925447),
        Bison_Shield(100925448),
        Bison_Charge(100925449),

        //--buff spellGid
        Empress_AddBuff_Plus(100990978),
        Empress_Blood_Plus(100990979),
        Bison_Laser_Plus(100990980),
        Bison_Charge_Plus(100990981),
        
        //--equip spellGid
        Bison_RuinLighting_Equip(101384194),
        Bison_Thor_Equip(101384195),
        Bison_PowerReduce_Equip(101384196),

        Empress_FrontBlood_Equip(101384197),
        Empress_SubDamage_Equip(101384198),
        Empress_AddTail_Equip(101384199),
        ;

        static {
            IdEnum.check(TitanSpellType.class);
        }

        private final int id;

        private TitanSpellType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }

        public static boolean IsTitanSpell(int gid) {
            return gid == TitanSpellType.Empress_DefaultAttack.id
                    || gid == TitanSpellType.Empress_AddBuff.id
                    || gid == TitanSpellType.Empress_Blood.id
                    || gid == TitanSpellType.Empress_Tail.id
                    || gid == TitanSpellType.Bison_DefaultAttack.id
                    || gid == TitanSpellType.Bison_Laser.id
                    || gid == TitanSpellType.Bison_Shield.id
                    || gid == TitanSpellType.Bison_Charge.id
                    || gid == TitanSpellType.Empress_AddBuff_Plus.id
                    || gid == TitanSpellType.Empress_Blood_Plus.id
                    || gid == TitanSpellType.Bison_Laser_Plus.id
                    || gid == TitanSpellType.Bison_Charge_Plus.id
                    || gid == TitanSpellType.Bison_RuinLighting_Equip.id
                    || gid == TitanSpellType.Bison_Thor_Equip.id
                    || gid == TitanSpellType.Bison_PowerReduce_Equip.id
                    || gid == TitanSpellType.Empress_FrontBlood_Equip.id
                    || gid == TitanSpellType.Empress_SubDamage_Equip.id
                    || gid == TitanSpellType.Empress_AddTail_Equip.id;

        }
    }

    public static enum WarPlaneSpellType implements GameEnum {
        DefaultAttack(101449730),//		--攻击
        AttackTwoMore(101449731),//		--多余两次攻击
        Robot(101449732),//		--傀儡机器人
        AttackCrit(101449734),//			--攻击加暴击
        MSBomb(101449736),//					--电磁弹
        MSBomb_MSRate(101449735),//				--电磁干扰弹触发磁暴的概率提升$0
        MS_Master(101449740),//					--激光命中敌人后，有$0%概率附加磁暴
        MS_SubAttack(101449737),//				--处于磁暴干扰状态的敌人，攻击降低$0%
        LockLaser(101449738),//					--锁定敌方单位数最高的兵种，2秒内连续发射3束激光，每束$0%伤害
        LockLaser_OneMore(101449739),//			--$0%概率让超脉冲激光术额外+1
        MSCount_AddAttack(101449741),//			--每有1个敌人处于磁暴状态，我方战机攻击增加$0%
        ;
        static {
            IdEnum.check(WarPlaneSpellType.class);
        }

        private final int id;

        private WarPlaneSpellType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }

        public static int WarPlaneRobot_Gid = 33620629;

        public static boolean IsWarPlaneSpell(int gid) {
            return gid == WarPlaneSpellType.DefaultAttack.id
                    || gid == WarPlaneSpellType.AttackTwoMore.id
                    || gid == WarPlaneSpellType.Robot.id
                    || gid == WarPlaneSpellType.AttackCrit.id
//            || gid == WarPlaneSpellType.AttackCritAdd
                    || gid == WarPlaneSpellType.MSBomb.id
                    || gid == WarPlaneSpellType.MSBomb_MSRate.id
                    || gid == WarPlaneSpellType.MS_Master.id
                    || gid == WarPlaneSpellType.MS_SubAttack.id
                    || gid == WarPlaneSpellType.LockLaser.id
                    || gid == WarPlaneSpellType.LockLaser_OneMore.id
                    || gid == WarPlaneSpellType.MSCount_AddAttack.id;
        }
    }

    public static enum DamageType implements GameEnum {
        Critical(1),
        HeroSpell(2),
        TitanLaser(3),
        AttackCritical(4),
        AttackMiss(5),

        DeathKill(10),;

        static {
            IdEnum.check(DamageType.class);
        }

        private final int id;

        private DamageType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }
    }

    public static double SoliderAHDRate = 1200d / 1000d;

    public static enum ArmorSkillType implements GameEnum {
        FootMan_AddActive(101187591),

        FightCar_AddActive(101187597),

        FlameCar_DeathBomb(101187603),

        GunMan_AddActive(101187614),
        GunMan_AddOther(101187615),

        RocketMan_ExtraHit(101187621),

        Moto_LiveBuff(101187627),

        TeslaMan_AddActive(101187633),

        Sniper_AddActive(101187639),

        ShieldCar_AddActive(101187651),

        Laser_AddActive(101187657),

        BioTech_PowerAttackPlus(101187662),

        BioTech_TitanEffect(101187663),;

        static {
            IdEnum.check(ArmorSkillType.class);
        }

        private final int id;

        private ArmorSkillType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }

    }

    public static Map<DWarriorType, Integer> WarriorType2ArmorSkillType = new TreeMap<DWarriorType, Integer>() {
        {
            put(DWarriorType.FootMan, ArmorSkillType.FootMan_AddActive.id());

            put(DWarriorType.FightCar, ArmorSkillType.FightCar_AddActive.id());

            put(DWarriorType.FlameCar, ArmorSkillType.FlameCar_DeathBomb.id());

            put(DWarriorType.GunMan, ArmorSkillType.GunMan_AddOther.id());

            put(DWarriorType.RocketMan, ArmorSkillType.RocketMan_ExtraHit.id());

            put(DWarriorType.Moto, ArmorSkillType.Moto_LiveBuff.id());

            put(DWarriorType.TeslaMan, ArmorSkillType.TeslaMan_AddActive.id());

            put(DWarriorType.Sniper, ArmorSkillType.Sniper_AddActive.id());

            put(DWarriorType.ShieldCar, ArmorSkillType.ShieldCar_AddActive.id());

            put(DWarriorType.LaserGun, ArmorSkillType.Laser_AddActive.id());

            put(DWarriorType.BioTech, ArmorSkillType.BioTech_TitanEffect.id());
        }
    };

    public static enum TKSpellType implements GameEnum {
        Attack_ForDef(419561474),   //			--加攻击 守方
        FullUp_ForDef(419561475),   //			--全攻击全血量 守方
        Inherit_ForDef(419561477),  //			--全攻击全血量 守方
        AttBloodReduce(419561478),  //			--全攻击全血量降低 buff类
        GroupAdd_ForDef(419561479), //		    --全攻击全血量 守方
        AttackAllTime(419561480),   //			--增加全攻击，每N秒多增加百分之N
        DamageRebound(419561481),   //			--前N秒 反弹百分之N
        DamageImmunity(419561482),  //			--免疫所有伤害 持续N秒
        Mine(419561483),					//--一次性伤害
        Attack_ForAtt(419495938),   //			--加攻击 攻方
        FullUp_ForAtt(419495939),   //			--全攻击全血量 攻方
        FireBomb(419495940),        //		    --每秒死亡百分之N
        Feint(419495941),           //			--佯攻
        SuperPower(419495942),      //			--全士兵攻击N%，泰坦N%，攻击镜像部队全士兵加N%
        AttSpeedUp(419495943),      //			--N%的全攻击速度 buff类
        PowerStorm(419495944),      //		    --敌方部队沉默，并每秒阵亡N%的部队（伤害效果无视绝对防御）持续16+0秒在当日对战中,下次使用时持续时间+1秒（最高+10）
        DarkBuff(419495945),        //           --动态修改属性
        ;

        static {
            IdEnum.check(TKSpellType.class);
        }

        private final int id;

        private TKSpellType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }
    }

    public static enum GVGSpellType implements GameEnum {
        Attack_ForDef(352452610), //            --加攻击 守方
        Defence_ForDef(352452611), //           --加防御 守方
        DamageRebound(352452612), //            --前N秒 反弹
        Mine(352452613), //                 --一次性伤害
        AD_ForDef(352452614), //                --加攻防 守方
        OneLastEffect(352452615), //            --前N秒 受伤害  之后伤害降低
        SuperShield(352452616), //          --加护盾
        Attack_ForAtt(352387074), //            --加攻击 攻方
        Defence_ForAtt(352387075), //           --加防御 守方
        GasBomb(352387076), //              --前N秒每秒死亡百分之N
        Doping(352387077), //                   --造成伤害提高百分之N 战斗后自己全灭
        Feint(352387078), //                    --佯攻
        AD_ForAtt(352387079), //                --加攻防  攻方
        Anti_Middle(352387080), //          --中排伤害降低
        Anti_Back(352387081), //                --后排伤害降低
        FrozenEnemy(352387082), //          --前N秒 受伤害降低
        DarkBuff(352387083), //				--动态修改属性

        ;

        static {
            IdEnum.check(GVGSpellType.class);
        }

        private final int id;

        private GVGSpellType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }
    }

    public static enum SurvivalSpellType implements GameEnum {
        Attack_ForDef(453050375),			//--加攻击 守方
        Rebound_Damage(453050374),			//--反弹护甲 近程部队反弹伤害
        Hacker_Attack(453050372),			//--黑客攻击 目标城市伤害降低
        Nucleus_Attack(453050377),			//--核弹攻击
        ;

        static {
            IdEnum.check(SurvivalSpellType.class);
        }

        private final int id;

        private SurvivalSpellType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }
    }

    public static enum OccupiedWarSpellType implements GameEnum {
        NodeIntensive(503382020),	//--据点加强
        NodeWeaken(503382021),	//--据点弱化
        IcePiton(503382023),	//--冰锥炸弹
        FullArmy(503382024),	//--全面武装
        ;

        static {
            IdEnum.check(OccupiedWarSpellType.class);
        }

        private final int id;
        private OccupiedWarSpellType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }
    }

    public static class WarriorType2Map {
        public Map<DWarriorType, Double> type2Value;
        public Map<Integer, Double> row2Value;
        public Map<Integer, RowTypeUpdateFunction> rowType2Updates;

        public WarriorType2Map(boolean needRowValue) {
            this.type2Value = new HashMap<DWarriorType, Double>() {
                {
                    put(DWarriorType.FootMan, 0d);
                    put(DWarriorType.FlameCar, 0d);
                    put(DWarriorType.ArmorMan, 0d);
                    put(DWarriorType.FightCar, 0d);

                    put(DWarriorType.GunMan, 0d);
                    put(DWarriorType.RocketMan, 0d);
                    put(DWarriorType.Moto, 0d);
                    put(DWarriorType.TeslaMan, 0d);

                    put(DWarriorType.Sniper, 0d);
                    put(DWarriorType.Cannon, 0d);
                    put(DWarriorType.LaserGun, 0d);
                    put(DWarriorType.ShieldCar, 0d);

                    put(DWarriorType.BioTech, 0d);
                    put(DWarriorType.Titan_Empress, 0d);
                    put(DWarriorType.Titan_Bison, 0d);

                    put(DWarriorType.WarPlane, 0d);
                    put(DWarriorType.WarPlane_Bot, 0d);
                }
            };
            if (needRowValue) {
                this.row2Value = new HashMap<Integer, Double>() {
                    {
                        put(SoldierRow.Top.id(), 0d);
                        put(SoldierRow.Front.id(), 0d);
                        put(SoldierRow.Middle.id(), 0d);
                        put(SoldierRow.Back.id(), 0d);
                        put(SoldierRow.End.id(), 0d);
                        put(SoldierRow.Tail.id(), 0d);
                    }
                };
            }
        }

        public void Reset() {
            this.type2Value.put(DWarriorType.FootMan, 0d);
            this.type2Value.put(DWarriorType.FlameCar, 0d);
            this.type2Value.put(DWarriorType.ArmorMan, 0d);
            this.type2Value.put(DWarriorType.FightCar, 0d);

            this.type2Value.put(DWarriorType.GunMan, 0d);
            this.type2Value.put(DWarriorType.Moto, 0d);
            this.type2Value.put(DWarriorType.TeslaMan, 0d);
            this.type2Value.put(DWarriorType.RocketMan, 0d);

            this.type2Value.put(DWarriorType.ShieldCar, 0d);
            this.type2Value.put(DWarriorType.Cannon, 0d);
            this.type2Value.put(DWarriorType.Sniper, 0d);
            this.type2Value.put(DWarriorType.LaserGun, 0d);

            this.type2Value.put(DWarriorType.BioTech, 0d);
            this.type2Value.put(DWarriorType.Titan_Empress, 0d);
            this.type2Value.put(DWarriorType.Titan_Bison, 0d);
            this.type2Value.put(DWarriorType.WarPlane, 0d);
            this.type2Value.put(DWarriorType.WarPlane_Bot, 0d);

            if (this.row2Value != null) {
                this.row2Value.put(SoldierRow.Top.id(), 0d);
                this.row2Value.put(SoldierRow.Front.id(), 0d);
                this.row2Value.put(SoldierRow.Middle.id(), 0d);
                this.row2Value.put(SoldierRow.Back.id(), 0d);
                this.row2Value.put(SoldierRow.End.id(), 0d);
                this.row2Value.put(SoldierRow.Tail.id(), 0d);
            }
        }

        public void Update_Front(double v, WarriorTypeCalcValueFunction func) {
            this.type2Value.put(DWarriorType.FootMan, CalculateValue(this.type2Value.getOrDefault(DWarriorType.FootMan,0d), v, func));
            this.type2Value.put(DWarriorType.FlameCar, CalculateValue(this.type2Value.getOrDefault(DWarriorType.FlameCar,0d), v, func));
            this.type2Value.put(DWarriorType.ArmorMan, CalculateValue(this.type2Value.getOrDefault(DWarriorType.ArmorMan,0d), v, func));
            this.type2Value.put(DWarriorType.FightCar, CalculateValue(this.type2Value.getOrDefault(DWarriorType.FightCar,0d), v, func));
            this.type2Value.put(DWarriorType.WarPlane_Bot, CalculateValue(this.type2Value.getOrDefault(DWarriorType.WarPlane_Bot, 0d), v, func));
            if (this.row2Value != null) {
                this.row2Value.put(SoldierRow.Front.id(), CalculateValue(this.row2Value.getOrDefault(SoldierRow.Front, 0d), v, func));
            }
        }

        public void Update_Middle(double v, WarriorTypeCalcValueFunction func) {
            this.type2Value.put(DWarriorType.GunMan, CalculateValue(this.type2Value.getOrDefault(DWarriorType.GunMan,0d), v, func));
            this.type2Value.put(DWarriorType.Moto, CalculateValue(this.type2Value.getOrDefault(DWarriorType.Moto,0d), v, func));
            this.type2Value.put(DWarriorType.TeslaMan, CalculateValue(this.type2Value.getOrDefault(DWarriorType.TeslaMan,0d), v, func));
            this.type2Value.put(DWarriorType.RocketMan, CalculateValue(this.type2Value.getOrDefault(DWarriorType.RocketMan,0d), v, func));
            this.type2Value.put(DWarriorType.BioTech, CalculateValue(this.type2Value.getOrDefault(DWarriorType.BioTech,0d), v, func));
            if (this.row2Value != null) {
                this.row2Value.put(SoldierRow.Middle.id(), CalculateValue(this.row2Value.getOrDefault(SoldierRow.Middle, 0d), v, func));
            }
        }

        public void Update_Back(double v, WarriorTypeCalcValueFunction func) {
            this.type2Value.put(DWarriorType.ShieldCar, CalculateValue(this.type2Value.getOrDefault(DWarriorType.ShieldCar,0d), v, func));
            this.type2Value.put(DWarriorType.Cannon, CalculateValue(this.type2Value.getOrDefault(DWarriorType.Cannon,0d), v, func));
            this.type2Value.put(DWarriorType.Sniper, CalculateValue(this.type2Value.getOrDefault(DWarriorType.Sniper,0d), v, func));
            this.type2Value.put(DWarriorType.LaserGun, CalculateValue(this.type2Value.getOrDefault(DWarriorType.LaserGun,0d), v, func));
            if (this.row2Value != null) {
                this.row2Value.put(SoldierRow.Back.id(), CalculateValue(this.row2Value.getOrDefault(SoldierRow.Back, 0d), v, func));
            }
        }

        public static interface WarriorTypeCalcValueFunction {
            double execute(double oldV, double newV);
        }

        public double CalculateValue(double oldV, double newV, WarriorTypeCalcValueFunction func) {
            if (func != null) {
                return func.execute(oldV, newV);
            } else {
                return oldV + newV;
            }
        }

        public static interface RowTypeUpdateFunction {
            void execute(double v, WarriorTypeCalcValueFunction func);
        }

        public void Update_RowType(Integer rowType, double v, WarriorTypeCalcValueFunction func) {
            if (this.rowType2Updates == null) {
                final WarriorType2Map self = this;
                this.rowType2Updates = new TreeMap<Integer, RowTypeUpdateFunction>() {
                    {
                        put(SoldierRow.Front.id, new RowTypeUpdateFunction() {
                            @Override
                            public void execute(double v, WarriorTypeCalcValueFunction func) {
                                self.Update_Front(v, func);
                            }
                        });
                        put(SoldierRow.Middle.id, new RowTypeUpdateFunction() {
                            @Override
                            public void execute(double v, WarriorTypeCalcValueFunction func) {
                                self.Update_Middle(v, func);
                            }
                        });
                        put(SoldierRow.Back.id, new RowTypeUpdateFunction() {
                            @Override
                            public void execute(double v, WarriorTypeCalcValueFunction func) {
                                self.Update_Back(v, func);
                            }
                        });
                    }
                };
            }
            RowTypeUpdateFunction fun = null;
            if (rowType != null) {
                fun = this.rowType2Updates.get(rowType);
            }
            if (fun != null) {
                fun.execute(v, func);
            } else {
                this.rowType2Updates.get(SoldierRow.Front.id).execute(v, func);
                this.rowType2Updates.get(SoldierRow.Middle.id).execute(v, func);
                this.rowType2Updates.get(SoldierRow.Back.id).execute(v, func);
            }
        }

        public void Update_NoTitan(double v) {
            this.type2Value.put(DWarriorType.FootMan, this.type2Value.getOrDefault(DWarriorType.FootMan,0d) + v);
            this.type2Value.put(DWarriorType.FlameCar, this.type2Value.getOrDefault(DWarriorType.FlameCar,0d) + v);
            this.type2Value.put(DWarriorType.ArmorMan, this.type2Value.getOrDefault(DWarriorType.ArmorMan,0d) + v);
            this.type2Value.put(DWarriorType.FightCar, this.type2Value.getOrDefault(DWarriorType.FightCar,0d) + v);
            this.type2Value.put(DWarriorType.WarPlane_Bot, this.type2Value.getOrDefault(DWarriorType.WarPlane_Bot,0d) + v);

            this.type2Value.put(DWarriorType.GunMan, this.type2Value.getOrDefault(DWarriorType.GunMan,0d) + v);
            this.type2Value.put(DWarriorType.Moto, this.type2Value.getOrDefault(DWarriorType.Moto,0d) + v);
            this.type2Value.put(DWarriorType.TeslaMan, this.type2Value.getOrDefault(DWarriorType.TeslaMan,0d) + v);
            this.type2Value.put(DWarriorType.RocketMan, this.type2Value.getOrDefault(DWarriorType.RocketMan,0d) + v);

            this.type2Value.put(DWarriorType.ShieldCar, this.type2Value.getOrDefault(DWarriorType.ShieldCar,0d) + v);
            this.type2Value.put(DWarriorType.Cannon, this.type2Value.getOrDefault(DWarriorType.Cannon,0d) + v);
            this.type2Value.put(DWarriorType.Sniper, this.type2Value.getOrDefault(DWarriorType.Sniper,0d) + v);
            this.type2Value.put(DWarriorType.LaserGun, this.type2Value.getOrDefault(DWarriorType.LaserGun,0d) + v);


            this.type2Value.put(DWarriorType.BioTech, this.type2Value.getOrDefault(DWarriorType.BioTech,0d) + v);
        }

        public void Update_All(double v) {
            this.type2Value.put(DWarriorType.FootMan, this.type2Value.getOrDefault(DWarriorType.FootMan,0d) + v);
            this.type2Value.put(DWarriorType.FlameCar, this.type2Value.getOrDefault(DWarriorType.FlameCar,0d) + v);
            this.type2Value.put(DWarriorType.ArmorMan, this.type2Value.getOrDefault(DWarriorType.ArmorMan,0d) + v);
            this.type2Value.put(DWarriorType.FightCar, this.type2Value.getOrDefault(DWarriorType.FightCar,0d) + v);
            this.type2Value.put(DWarriorType.WarPlane_Bot, this.type2Value.getOrDefault(DWarriorType.WarPlane_Bot,0d) + v);

            this.type2Value.put(DWarriorType.GunMan, this.type2Value.getOrDefault(DWarriorType.GunMan,0d) + v);
            this.type2Value.put(DWarriorType.Moto, this.type2Value.getOrDefault(DWarriorType.Moto,0d) + v);
            this.type2Value.put(DWarriorType.TeslaMan, this.type2Value.getOrDefault(DWarriorType.TeslaMan,0d) + v);
            this.type2Value.put(DWarriorType.RocketMan, this.type2Value.getOrDefault(DWarriorType.RocketMan,0d) + v);

            this.type2Value.put(DWarriorType.ShieldCar, this.type2Value.getOrDefault(DWarriorType.ShieldCar,0d) + v);
            this.type2Value.put(DWarriorType.Cannon, this.type2Value.getOrDefault(DWarriorType.Cannon,0d) + v);
            this.type2Value.put(DWarriorType.Sniper, this.type2Value.getOrDefault(DWarriorType.Sniper,0d) + v);
            this.type2Value.put(DWarriorType.LaserGun, this.type2Value.getOrDefault(DWarriorType.LaserGun,0d) + v);


            this.type2Value.put(DWarriorType.BioTech, this.type2Value.getOrDefault(DWarriorType.BioTech,0d) + v);
            this.type2Value.put(DWarriorType.Titan_Empress, this.type2Value.getOrDefault(DWarriorType.Titan_Empress,0d) + v);
            this.type2Value.put(DWarriorType.Titan_Bison, this.type2Value.getOrDefault(DWarriorType.Titan_Bison,0d) + v);

            this.type2Value.put(DWarriorType.WarPlane, this.type2Value.getOrDefault(DWarriorType.WarPlane,0d) + v);
        }

        public void Update_Titan(double v) {
            this.type2Value.put(DWarriorType.Titan_Empress, this.type2Value.getOrDefault(DWarriorType.Titan_Empress,0d) + v);
            this.type2Value.put(DWarriorType.Titan_Bison, this.type2Value.getOrDefault(DWarriorType.Titan_Bison,0d) + v);
        }

        public void Update_WarPlane(double v) {
            this.type2Value.put(DWarriorType.WarPlane, this.type2Value.getOrDefault(DWarriorType.WarPlane, 0d) + v);
        }


        public double GetValue(DWarriorType warriorType, Integer rowType) {
            Double result = this.type2Value.getOrDefault(warriorType, null);
            if (result != null) {
                return result;
            }
            if (rowType != null && this.row2Value != null) {
                result = this.row2Value.getOrDefault(rowType, null);
            }
            return result != null ? result : 0d;
        }

        public void AddMap(double rate, WarriorType2Map addMap, double addRate) {
            for (DWarriorType t : this.type2Value.keySet()) {
                this.type2Value.put(t, this.type2Value.getOrDefault(t, 0d) * rate + addMap.type2Value.getOrDefault(t, 0d) * addRate);
            }

            if (this.row2Value != null) {
                for (int t : this.row2Value.keySet()) {
                    this.row2Value.put(t, this.row2Value.getOrDefault(t, 0d) * rate + addMap.row2Value.getOrDefault(t, 0d) * addRate);
                }
            }
        }

        public static interface WarriorCoverMapFunction {
            double execute(Double v);
        }

        public void CoverMap(WarriorType2Map otherMap, WarriorCoverMapFunction func) {

            WarriorCoverMapFunction calFun = func != null ? func : new WarriorCoverMapFunction() {
                @Override
                public double execute(Double v) {
                    return v;
                }
            };
            for (DWarriorType t : this.type2Value.keySet()) {
                this.type2Value.put(t, calFun.execute(otherMap.type2Value.getOrDefault(t, 0d)));
            }
            if (this.row2Value != null) {
                for (int t : this.row2Value.keySet()) {
                    this.row2Value.put(t, calFun.execute(otherMap.row2Value.getOrDefault(t, 0d)));
                }
            }
        }
    }

}
