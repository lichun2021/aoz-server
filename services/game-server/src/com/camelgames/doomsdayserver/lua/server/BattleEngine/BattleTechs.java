package com.camelgames.doomsdayserver.lua.server.BattleEngine;

import com.camelgames.GameEnum;
import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleGlobal.DWarriorType;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleGlobal.SoldierRow;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleGlobal.WarriorType2Map.WarriorCoverMapFunction;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleGlobal.WarriorType2Map.WarriorTypeCalcValueFunction;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Warrior.TechData;

import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.TreeMap;

public strictfp class BattleTechs {
    public static enum BattleEffectGid implements GameEnum {
        //---
        AddDefence_Defence(50397325),
        AddHp_Defence(50397262),
        AddAttack_Defence(50397267),

        //--
        AddAttack_Attack(50397332),
        AddHp_Attack(50397333),
        AddDefence_Attack(50397313),

        //---
        AddAttack_Front(50397213),
        AddAttack_Middle(50397215),
        AddAttack_Back(50397217),

        AddDefence_Front(50397275),
        AddDefence_Middle(50397276),
        AddDefence_Back(50397277),

        AddHp_Front(50397214),
        AddHp_Middle(50397216),
        AddHp_Back(50397218),

        //--
        AddDefence_All(50397279),
        AddAttack_All(50397254),
        AddHp_All(50397255),

        //--
        AddDamageToFar(50397245),
        AddDamageToMiddle(50397246),
        AddDamageToNear(50397247),
        
        Evade_Front(50397394), //--近程闪避
        Evade_Middle(50397395), //--中程闪避
        Evade_Back(50397396), //--远程闪避
        Critical_Front(50397398), //--近程暴击
        Critical_Middle(50397399), //--中程暴击
        Critical_Back(50397400), //--远程暴击
        Accuracy_Front(50397402), //--近程命中
        Accuracy_Middle(50397403), //--中程命中
        Accuracy_Back(50397404), //--远程命中
        Evade_FromMiddle(50397465),	//--闪避来自中程所有伤害
        Evade_FromFar(50397466),	//--闪避来自远程所有伤害
        Evade_FromFront(50397467),	//--闪避来自近程所有伤害

        SubDamageFromFar(50397335),
        SubDamageFromMiddle(50397336),
        SubDamageFromNear(50397337),

        AddAttack_FightCar(50397409),
        AddHp_FightCar(50397410),

        AddAttack_Flame(50397411),
        AddHp_Flame(50397412),

        AddHp_ArmorMan(50397413),

        SubDamageFromAll_ArmorMan(50397407),
        AddDamageToAll_Cannon(50397408),

        SubDamageFromAll_RocketMan(50397414),
        SubDamageFromAll_Cannon(50397415),

        Evade_TeslaMan(50397416),
        Evade_LaserGun(50397417),

        SubDamage_WhenMove(50397421),

        SubDamage_ForNear(50397384),

        //--
        AddAttack_ToNear(50397422),
        AddAttack_ToMiddle(50397423),
        AddAttack_ToFar(50397424),
        AddAttack_ToBio(50397425),
        //--
        SubAttack_ToNear(50397426),
        SubAttack_ToMiddle(50397427),
        SubAttack_ToFar(50397428),
        SubAttack_ToBio(50397429),

        SubAttack_ToAll(50397430),

        //--
        AddDefence_ToNear(50397432),
        AddDefence_ToMiddle(50397433),
        AddDefence_ToFar(50397434),
        AddDefence_ToBio(50397435),
        //--
        SubDefence_ToNear(50397436),
        SubDefence_ToMiddle(50397437),
        SubDefence_ToFar(50397438),
        SubDefence_ToBio(50397439),

        //--
        ReduceDamageAsDefence(50397343),
        SubDamageFromAsDefence(50397339),
        AddDamageFromAsDefence(50397344),

        BioTech_AddAttack(50397353),
        BioTech_AddHp(50397354),
        BioTech_AddDefence(50397355),
        BioTech_SubDamage(50397362),

        BioTech_Evade(50397397), //--丧尸闪避
        BioTech_Critical(50397401), //--丧尸暴击
        BioTech_Accuracy(50397405), //--丧尸命中


        //--titan
        Titan_Attack(50397378),
        Titan_Defence(50397379),
        Titan_Hp(50397380),

        Titan_Bison_Hp(50462864),
        Titan_Bison_Attack(50462865),
        Titan_Bison_Defence(50462866),

        Titan_Empress_Hp(50462867),
        Titan_Empress_Attack(50462868),
        Titan_Empress_Defence(50462869),

        Titan_Attack_Sub(50397385),
        Titan_Defence_Sub(50397386),
        Titan_Hp_Sub(50397387),

        Titan_Bison_AttackRate(50397388),
        Titan_Bison_DefenceRate(50397389),
        Titan_Bison_HpRate(50397390),

        Titan_Empress_AttackRate(50397391),
        Titan_Empress_DefenceRate(50397392),
        Titan_Empress_HpRate(50397393),

        Titan_Bison_AddDamageToMiddle(50397441),
        Titan_Empress_AddDamageToFar(50397442),
        
        AddAttack_Amount_FootMan(50462875),
        AddDefence_Amount_FootMan(50462876),
        AddHp_Amount_FootMan(50462877),

        AddAttack_Amount_Fighter(50462878),
        AddDefence_Amount_Fighter(50462879),
        AddHp_Amount_Fighter(50462880),

        AddAttack_Amount_Fire(50462881),
        AddDefence_Amount_Fire(50462882),
        AddHp_Amount_Fire(50462883),

        AddAttack_Amount_ArmorMan(50462884),
        AddDefence_Amount_ArmorMan(50462885),
        AddHp_Amount_ArmorMan(50462886),

        AddAttack_Amount_GunMan(50462887),
        AddDefence_Amount_GunMan(50462888),
        AddHp_Amount_GunMan(50462889),

        AddAttack_Amount_RocketMan(50462890),
        AddDefence_Amount_RocketMan(50462891),
        AddHp_Amount_RocketMan(50462892),

        AddAttack_Amount_Moto(50462893),
        AddDefence_Amount_Moto(50462894),
        AddHp_Amount_Moto(50462895),

        AddAttack_Amount_TeslaMan(50462896),
        AddDefence_Amount_TeslaMan(50462897),
        AddHp_Amount_TeslaMan(50462898),

        AddAttack_Amount_Sniper(50462899),
        AddDefence_Amount_Sniper(50462900),
        AddHp_Amount_Sniper(50462901),

        AddAttack_Amount_Cannon(50462902),
        AddDefence_Amount_Cannon(50462903),
        AddHp_Amount_Cannon(50462904),

        AddAttack_Amount_ShieldCar(50462905),
        AddDefence_Amount_ShieldCar(50462906),
        AddHp_Amount_ShieldCar(50462907),

        AddAttack_Amount_Laser(50462908),
        AddDefence_Amount_Laser(50462909),
        AddHp_Amount_Laser(50462910),

        AddAttack_Amount_BioTech(50462911),
        AddDefence_Amount_BioTech(50462912),
        AddHp_Amount_BioTech(50462913),

        AddDamageTo_Titan(50397459),
        SubDamageFrom_Titan(50397460),

        //--war plane
        WarPlane_AttackRate(50397462),
        WarPlane_HpRate(50397463),
        WarPlane_DefenceRate(50397464),

        WarPlane_Attack(50462917),
        WarPlane_Hp(50462918),
        WarPlane_Defence(50462919),
        ;

        static {
            IdEnum.check(BattleEffectGid.class);
        }

        private final int id;

        private BattleEffectGid(int id) {
                this.id = id;
        }

        public static boolean IsTitanSubTech(int gid) {
            return gid == BattleEffectGid.Titan_Attack_Sub.id || gid == BattleEffectGid.Titan_Defence_Sub.id || gid == BattleEffectGid.Titan_Hp_Sub.id;
        }

        @Override
        public int id() {
            return this.id;
        }
    }

    public static interface TechModifier {
        public void AddTech(TechData tech, double data, Integer rowType, double count);
    }

    public static interface TechChecker {
        public boolean CheckTech(TechData tech);
    }

    public static TechModifier BattleTechsAddAttack = new TechModifier () {
        public void AddTech(TechData tech, double data, Integer rowType, double count) {
            if (rowType == null || tech.rowType == rowType) {
                tech.attackScale = tech.attackScale + data;
            }
        }
    };

    public static TechModifier BattleTechsAddHp = new TechModifier() {
        public void AddTech(TechData tech, double data, Integer rowType, double count) {
            if (rowType == null || tech.rowType == rowType) {
                tech.hpScale = tech.hpScale + data;
            }
        }
    };

    public static TechModifier BattleTechsAddDefence = new TechModifier() {
        public void AddTech(TechData tech, double data, Integer rowType, double count) {
            if (rowType == null || tech.rowType == rowType) {
                tech.defenceScale = tech.defenceScale + data;
            }
        }
    };

    public static TechModifier BattleTechsAddHpAmount = new TechModifier() {
        public void AddTech(TechData tech, double data, Integer rowType, double count) {
            tech.hp = tech.hp + data;
        }
    };

    public static TechModifier BattleTechsAddDefenceAmount = new TechModifier() {
        public void AddTech(TechData tech, double data, Integer rowType, double count) {
            tech.defence = tech.defence + data;
        }
    };

    public static TechModifier BattleTechsAddAttackAmount = new TechModifier() {
        public void AddTech(TechData tech, double data, Integer rowType, double count) {
            tech.attack = tech.attack + data;
        }
    };

    public static TechModifier BattleTechsAddEvade = new TechModifier() {
        public void AddTech(TechData tech, double data, Integer rowType, double count) {
            if (rowType == null || tech.rowType == rowType) {
                WarriorTypeCalcValueFunction func = new WarriorTypeCalcValueFunction() {
                    @Override
                    public double execute(double evadeValue, double newV) {
                        evadeValue = evadeValue + newV;
                        if (0 > evadeValue) {
                            evadeValue = 0;
                        }
                        if (0 < evadeValue) {
                            double factor = count * BattleHelper.EvadeCountLimitFactor;
                            if (1 > factor) {
                                evadeValue = evadeValue * Math.sqrt(factor);
                            }
                        }
                        return evadeValue;
                    }
                };
                tech.evadeValueToMap.Update_RowType(SoldierRow.Front.id(), data, func);
                tech.evadeValueToMap.Update_RowType(SoldierRow.Middle.id(), data, func);
                tech.evadeValueToMap.Update_RowType(SoldierRow.Back.id(), data, func);
                tech.evadeToMap.CoverMap(tech.evadeValueToMap, new WarriorCoverMapFunction() {
                    @Override
                    public double execute(Double evadeValue) {
                        if (evadeValue != null) {
                            return evadeValue / (evadeValue + 1);
                        }
                        return 0;
                    }
                });
            }
        }
    };

    public static TechModifier BattleTechsAddEvadeByRow = new TechModifier() {
        @Override
        public void AddTech(TechData tech, double data, Integer rowType, double count) {
            tech.evadeValueToMap.Update_RowType(rowType, data, null);
            tech.evadeToMap.CoverMap(tech.evadeValueToMap, new WarriorCoverMapFunction() {
                @Override
                public double execute(Double evadeValue) {
                    if (evadeValue != null) {
                        return evadeValue / (evadeValue + 1);
                    }
                    return 0;
                }
            });
        }
    };

    public static TechModifier BattleTechsAddAccuracy = new TechModifier() {
        public void AddTech(TechData tech, double data, Integer rowType, double count) {
            if (rowType == null || tech.rowType == rowType) {
                tech.accuracy = tech.accuracy + data;
            }
        }
    };

    public static TechModifier BattleTechsAddCritical = new TechModifier() {
        public void AddTech(TechData tech, double data, Integer rowType, double count) {
            if (rowType == null || tech.rowType == rowType) {
                tech.critical = tech.critical + data;
            }
        }
    };

    public static TechChecker BattleTechsCheckFrontRow = new TechChecker() {
        public boolean CheckTech(TechData tech) {
            return tech.rowType == SoldierRow.Front.id();
        }
    };

    public static TechChecker BattleTechsCheckAttackSide = new TechChecker() {
        public boolean CheckTech(TechData tech) {
            return tech.isAttackSide != null && tech.isAttackSide == true;
        }
    };

    public static TechChecker BattleTechsCheckDefenceSide = new TechChecker() {
        public boolean CheckTech(TechData tech) {
            return tech.isAttackSide != null && tech.isAttackSide == false;
        }
    };

    public static TechChecker BattleTechsCheckTitan = new TechChecker() {
        public boolean CheckTech(TechData tech) {
            return DWarriorType.IsTitan(tech.warriorType);
        }
    };

    /*
    --- check warriorType
    function BattleTechs.CheckWarriorType(tech, wType)
        return wType == tech.warriorType
    end
    */
    
    public static TechModifier BattleTechsAddDamageTo_ByRow = new TechModifier() {
        public void AddTech(TechData tech, double data, Integer rowType, double count) {
            tech.damageToMap.Update_RowType(rowType, data, null);
        }
    };

    public static TechModifier BattleTechsSubDamageTo_ByRow = new TechModifier() {
        public void AddTech(TechData tech, double data, Integer rowType, double count) {
            tech.damageToMap.Update_RowType(rowType, -data, null);
        }
    };

    public static TechModifier BattleTechsAddDamageTo_ForTitan = new TechModifier() {
        public void AddTech(TechData tech, double data, Integer rowType, double count) {
            tech.damageToMap.Update_Titan(data);
        }
    };
    
    public static TechModifier BattleTechsSubDamageFrom_ByRow = new TechModifier() {
        public void AddTech(TechData tech, double data, Integer rowType, double count) {
            tech.damageFromMap.Update_RowType(rowType, data, null);
        }
    };
    
    public static TechModifier BattleTechsAddDamageFrom_ByRow = new TechModifier() {
        public void AddTech(TechData tech, double data, Integer rowType, double count) {
            tech.damageFromMap.Update_RowType(rowType, -data, null);
        }
    };
    
    public static TechModifier BattleTechsSub_DamageFrom_Moving = new TechModifier() {
        public void AddTech(TechData tech, double data, Integer rowType, double count) {
            tech.damageFromRate_Moving = tech.damageFromRate_Moving + data;
        }
    };

    public static TechModifier BattleTechsSubDamageFrom_ForTitan = new TechModifier() {
        public void AddTech(TechData tech, double data, Integer rowType, double count) {
            tech.damageFromMap.Update_Titan(data);
        }
    };

    public static TechModifier BattleTechsAdd_AttackToRow = new TechModifier() {
        public void AddTech(TechData tech, double data, Integer rowType, double count) {
            TreeMap<DWarriorType, Double> attackScale2Types = tech.GetAttackScale2Types();
            if (rowType == null ) {
                for (DWarriorType warriorType: attackScale2Types.keySet()){ //      --all warrior types
                    attackScale2Types.put(warriorType, attackScale2Types.get(warriorType) + data);
                }
            } else {
                DWarriorType[] types = BattleGlobal.SoldierRow2WarriorTypes.get(rowType);
                for (DWarriorType type:types) {
    BattleTechsAdd_AttackToWarriorType.AddTech(tech,data,type.id(),0);
                }
            }
        }
    };

    public static TechModifier BattleTechsAdd_AttackToWarriorType = new TechModifier() {
        public void AddTech(TechData tech, double data, Integer type, double count) {
            TreeMap<DWarriorType, Double> attackScale2Types = tech.GetAttackScale2Types();
            DWarriorType warriorType = IdEnum.get(DWarriorType.class, type); //Java语言的限制某些变量名略有不同
            attackScale2Types.put(warriorType, attackScale2Types.get(warriorType) + data);
        }
    };

    public static TechModifier BattleTechsSub_AttackerToRow = new TechModifier() {
        public void AddTech(TechData tech, double data, Integer rowType, double count) {
            TreeMap<DWarriorType, Double> subAttacker2Types = tech.GetSubAttacker2Types();
            if (rowType == null) {
                for (DWarriorType warriorType: subAttacker2Types.keySet()) {//       --all warrior types
                    subAttacker2Types.put(warriorType,subAttacker2Types.get(warriorType) + data);
                }
            } else {
                DWarriorType[] types = BattleGlobal.SoldierRow2WarriorTypes.get(rowType);
                for (DWarriorType type: types) {
                    BattleTechsSub_AttackerToWarriorType.AddTech(tech, data, type.id(), 0);
                }
            }
        }
    };

    public static TechModifier BattleTechsSub_AttackerToWarriorType = new TechModifier() {
        public void AddTech(TechData tech, double data, Integer type, double count) {
            TreeMap<DWarriorType, Double> subAttacker2Types = tech.GetSubAttacker2Types();
            DWarriorType warriorType = IdEnum.get(DWarriorType.class, type); //Java语言的限制某些变量名略有不同            
            subAttacker2Types.put(warriorType, subAttacker2Types.get(warriorType) + data);
        }
    };

    public static TechModifier BattleTechsAdd_DefenceToRow = new TechModifier() {
        public void AddTech(TechData tech, double data, Integer rowType, double count) {
            TreeMap<DWarriorType, Double> defenceScale2Types = tech.GetDefenceScale2Types();
            if (rowType == null) {
                for (DWarriorType warriorType: defenceScale2Types.keySet())  { //do      --all warrior types
                    tech.defenceScale2Types.put(warriorType, defenceScale2Types.get(warriorType) + data);
                }
            } else {
                DWarriorType [] types = BattleGlobal.SoldierRow2WarriorTypes.get(rowType);
                for (DWarriorType type:types) {
                    BattleTechsAdd_DefenceToWarriorType.AddTech(tech, data, type.id(), 0);
                }
            }
        }
    };

    public static TechModifier BattleTechsAdd_DefenceToWarriorType = new TechModifier() {
        public void AddTech(TechData tech, double data, Integer type, double count) {
            TreeMap<DWarriorType, Double> defenceScale2Types = tech.GetDefenceScale2Types();
            DWarriorType warriorType = IdEnum.get(DWarriorType.class, type); //Java语言的限制某些变量名略有不同            
            defenceScale2Types.put(warriorType, defenceScale2Types.get(warriorType) + data);
        }
    };

    public static TechModifier BattleTechsSub_DefenderToRow = new TechModifier() {
        public void AddTech(TechData tech, double data, Integer rowType, double count) {
            TreeMap<DWarriorType, Double> subDefender2Types = tech.GetSubDefender2Types();
            if (rowType == null) {
                for (DWarriorType warriorType: subDefender2Types.keySet()) { // do       --all warrior types
                    tech.subDefender2Types.put(warriorType,subDefender2Types.get(warriorType) + data);
                }
            } else {
                DWarriorType [] types = BattleGlobal.SoldierRow2WarriorTypes.get(rowType);
                for (DWarriorType type: types) {
                    BattleTechsSub_DefenderToWarriorType.AddTech(tech, data, type.id(), 0);
                }
            }
        }
    };
    
    public static TechModifier BattleTechsSub_DefenderToWarriorType = new TechModifier() {
        public void AddTech(TechData tech, double data, Integer type, double count) {
            TreeMap<DWarriorType, Double> subDefender2Types = tech.GetSubDefender2Types();
            DWarriorType warriorType = IdEnum.get(DWarriorType.class, type); //Java语言的限制某些变量名略有不同            
            subDefender2Types.put(warriorType, subDefender2Types.get(warriorType) + data);
        }
    };

    public static final TreeMap<Integer, Integer> BattleEffect_RowType = new TreeMap<Integer, Integer>() {
        {
            put(BattleEffectGid.AddAttack_Front.id, SoldierRow.Front.id());
            put(BattleEffectGid.AddAttack_Middle.id, SoldierRow.Middle.id());
            put(BattleEffectGid.AddAttack_Back.id, SoldierRow.Back.id());

            put(BattleEffectGid.AddDefence_Front.id, SoldierRow.Front.id());
            put(BattleEffectGid.AddDefence_Middle.id, SoldierRow.Middle.id());
            put(BattleEffectGid.AddDefence_Back.id, SoldierRow.Back.id());

            put(BattleEffectGid.AddHp_Front.id, SoldierRow.Front.id());
            put(BattleEffectGid.AddHp_Middle.id, SoldierRow.Middle.id());
            put(BattleEffectGid.AddHp_Back.id, SoldierRow.Back.id());

            put(BattleEffectGid.AddDamageToFar.id, SoldierRow.Back.id());
            put(BattleEffectGid.AddDamageToMiddle.id, SoldierRow.Middle.id());
            put(BattleEffectGid.AddDamageToNear.id, SoldierRow.Front.id());

            put(BattleEffectGid.SubDamageFromFar.id, SoldierRow.Back.id());
            put(BattleEffectGid.SubDamageFromMiddle.id, SoldierRow.Middle.id());
            put(BattleEffectGid.SubDamageFromNear.id, SoldierRow.Front.id());
            
            put(BattleEffectGid.Evade_Front.id, SoldierRow.Front.id());
            put(BattleEffectGid.Evade_Middle.id, SoldierRow.Middle.id());
            put(BattleEffectGid.Evade_Back.id, SoldierRow.Back.id());

            put(BattleEffectGid.Evade_FromFront.id, SoldierRow.Front.id());
	        put(BattleEffectGid.Evade_FromMiddle.id, SoldierRow.Middle.id());
	        put(BattleEffectGid.Evade_FromFar.id, SoldierRow.Back.id());

            put(BattleEffectGid.Accuracy_Front.id, SoldierRow.Front.id());
            put(BattleEffectGid.Accuracy_Middle.id, SoldierRow.Middle.id());
            put(BattleEffectGid.Accuracy_Back.id, SoldierRow.Back.id());
            
            put(BattleEffectGid.Critical_Front.id, SoldierRow.Front.id());
            put(BattleEffectGid.Critical_Middle.id, SoldierRow.Middle.id());
            put(BattleEffectGid.Critical_Back.id, SoldierRow.Back.id());

            put(BattleEffectGid.AddAttack_ToNear.id, SoldierRow.Front.id());
            put(BattleEffectGid.AddAttack_ToMiddle.id, SoldierRow.Middle.id());
            put(BattleEffectGid.AddAttack_ToFar.id, SoldierRow.Back.id());
            put(BattleEffectGid.AddAttack_ToBio.id, DWarriorType.BioTech.id());

            put(BattleEffectGid.SubAttack_ToNear.id, SoldierRow.Front.id());
            put(BattleEffectGid.SubAttack_ToMiddle.id, SoldierRow.Middle.id());
            put(BattleEffectGid.SubAttack_ToFar.id, SoldierRow.Back.id());
            put(BattleEffectGid.SubAttack_ToBio.id, DWarriorType.BioTech.id());

            put(BattleEffectGid.AddDefence_ToNear.id, SoldierRow.Front.id());
            put(BattleEffectGid.AddDefence_ToMiddle.id, SoldierRow.Middle.id());
            put(BattleEffectGid.AddDefence_ToFar.id, SoldierRow.Back.id());
            put(BattleEffectGid.AddDefence_ToBio.id, DWarriorType.BioTech.id());

            put(BattleEffectGid.SubDefence_ToNear.id, SoldierRow.Front.id());
            put(BattleEffectGid.SubDefence_ToMiddle.id, SoldierRow.Middle.id());
            put(BattleEffectGid.SubDefence_ToFar.id, SoldierRow.Back.id());
            put(BattleEffectGid.SubDefence_ToBio.id, DWarriorType.BioTech.id());
            
            put(BattleEffectGid.Titan_Bison_AddDamageToMiddle.id, SoldierRow.Middle.id());
            put(BattleEffectGid.Titan_Empress_AddDamageToFar.id, SoldierRow.Back.id());
    }};

    public static final Map<Integer, TechChecker> BattleEffect_Condition = new HashMap<Integer, TechChecker>(16) {
        {
            put(BattleEffectGid.AddHp_Defence.id(), BattleTechsCheckDefenceSide);
            put(BattleEffectGid.AddAttack_Defence.id(), BattleTechsCheckDefenceSide);
            put(BattleEffectGid.AddDefence_Defence.id(), BattleTechsCheckDefenceSide);
            
            put(BattleEffectGid.AddHp_Attack.id(), BattleTechsCheckAttackSide);
            put(BattleEffectGid.AddAttack_Attack.id(), BattleTechsCheckAttackSide);
            put(BattleEffectGid.AddDefence_Attack.id(), BattleTechsCheckAttackSide);

            put(BattleEffectGid.ReduceDamageAsDefence.id(), BattleTechsCheckDefenceSide);
            put(BattleEffectGid.SubDamageFromAsDefence.id(), BattleTechsCheckDefenceSide);
            put(BattleEffectGid.AddDamageFromAsDefence.id(), BattleTechsCheckDefenceSide);

            put(BattleEffectGid.SubDamage_ForNear.id(), BattleTechsCheckFrontRow);
        }
    };

    public static final Map<Integer, Object> TechGid2WarriorTypes = new HashMap<Integer, Object>(256) {
        {
            put(BattleEffectGid.Titan_Attack.id(),new DWarriorType[]{DWarriorType.Titan_Bison, DWarriorType.Titan_Empress});
            put(BattleEffectGid.Titan_Defence.id(),new DWarriorType[]{DWarriorType.Titan_Bison,DWarriorType.Titan_Empress});
            put(BattleEffectGid.Titan_Hp.id(),new DWarriorType[]{DWarriorType.Titan_Bison, DWarriorType.Titan_Empress});


            put(BattleEffectGid.Titan_Bison_Hp.id(),DWarriorType.Titan_Bison);
            put(BattleEffectGid.Titan_Bison_Attack.id(),DWarriorType.Titan_Bison);
            put(BattleEffectGid.Titan_Bison_Defence.id(),DWarriorType.Titan_Bison);

            put(BattleEffectGid.Titan_Empress_Hp.id(),DWarriorType.Titan_Empress);
            put(BattleEffectGid.Titan_Empress_Attack.id(),DWarriorType.Titan_Empress);
            put(BattleEffectGid.Titan_Empress_Defence.id(),DWarriorType.Titan_Empress);


            put(BattleEffectGid.Titan_Bison_HpRate.id(),DWarriorType.Titan_Bison);
            put(BattleEffectGid.Titan_Bison_AttackRate.id(),DWarriorType.Titan_Bison);
            put(BattleEffectGid.Titan_Bison_DefenceRate.id(),DWarriorType.Titan_Bison);

            put(BattleEffectGid.Titan_Empress_HpRate.id(),DWarriorType.Titan_Empress);
            put(BattleEffectGid.Titan_Empress_AttackRate.id(),DWarriorType.Titan_Empress);
            put(BattleEffectGid.Titan_Empress_DefenceRate.id(), DWarriorType.Titan_Empress);

            //--
            put(BattleEffectGid.AddAttack_Amount_FootMan.id(),DWarriorType.FootMan);
            put(BattleEffectGid.AddDefence_Amount_FootMan.id(),DWarriorType.FootMan);
            put(BattleEffectGid.AddHp_Amount_FootMan.id(),DWarriorType.FootMan);


            put(BattleEffectGid.AddAttack_Amount_Fire.id(),DWarriorType.FlameCar);
            put(BattleEffectGid.AddDefence_Amount_Fire.id(),DWarriorType.FlameCar);
            put(BattleEffectGid.AddHp_Amount_Fire.id(),DWarriorType.FlameCar);

            put(BattleEffectGid.AddAttack_Amount_ArmorMan.id(),DWarriorType.ArmorMan);           //    --??
            put(BattleEffectGid.AddDefence_Amount_ArmorMan.id(),DWarriorType.ArmorMan);          //     --??
            put(BattleEffectGid.AddHp_Amount_ArmorMan.id(),DWarriorType.ArmorMan);               //--??]

            put(BattleEffectGid.AddAttack_Amount_GunMan.id(),DWarriorType.GunMan);               //--??
            put(BattleEffectGid.AddDefence_Amount_GunMan.id(),DWarriorType.GunMan);              // --??
            put(BattleEffectGid.AddHp_Amount_GunMan.id(),DWarriorType.GunMan);               //--??]


            put(BattleEffectGid.AddAttack_Amount_RocketMan.id(),DWarriorType.RocketMan);         //      --??
            put(BattleEffectGid.AddDefence_Amount_RocketMan.id(),DWarriorType.RocketMan);        //       --??
            put(BattleEffectGid.AddHp_Amount_RocketMan.id(),DWarriorType.RocketMan);             //  --??]

            put(BattleEffectGid.AddAttack_Amount_Moto.id(),DWarriorType.Moto);               //--??
            put(BattleEffectGid.AddDefence_Amount_Moto.id(),DWarriorType.Moto);              // --??
            put(BattleEffectGid.AddHp_Amount_Moto.id(),DWarriorType.Moto);               //--??]


            put(BattleEffectGid.AddAttack_Amount_TeslaMan.id(),DWarriorType.TeslaMan);       //        --??
            put(BattleEffectGid.AddDefence_Amount_TeslaMan.id(),DWarriorType.TeslaMan);      //         --??
            put(BattleEffectGid.AddHp_Amount_TeslaMan.id(),DWarriorType.TeslaMan);           //    --??]


            put(BattleEffectGid.AddAttack_Amount_Sniper.id(),DWarriorType.Sniper);           //    --??
            put(BattleEffectGid.AddDefence_Amount_Sniper.id(),DWarriorType.Sniper);          //     --??
            put(BattleEffectGid.AddHp_Amount_Sniper.id(),DWarriorType.Sniper);               //--??]

            put(BattleEffectGid.AddAttack_Amount_Cannon.id(),DWarriorType.Cannon);             //  --??
            put(BattleEffectGid.AddDefence_Amount_Cannon.id(),DWarriorType.Cannon);            //   --??
            put(BattleEffectGid.AddHp_Amount_Cannon.id(),DWarriorType.Cannon);               //--??]

            put(BattleEffectGid.AddAttack_Amount_ShieldCar.id(),DWarriorType.ShieldCar);       //        --??
            put(BattleEffectGid.AddDefence_Amount_ShieldCar.id(),DWarriorType.ShieldCar);      //         --??
            put(BattleEffectGid.AddHp_Amount_ShieldCar.id(),DWarriorType.ShieldCar);           //    --??]

            put(BattleEffectGid.AddAttack_Amount_Laser.id(),DWarriorType.LaserGun);              // --??
            put(BattleEffectGid.AddDefence_Amount_Laser.id(),DWarriorType.LaserGun);             //  --??
            put(BattleEffectGid.AddHp_Amount_Laser.id(),DWarriorType.LaserGun);               //--??]

            put(BattleEffectGid.AddAttack_Amount_BioTech.id(),DWarriorType.BioTech);            //   --??
            put(BattleEffectGid.AddDefence_Amount_BioTech.id(),DWarriorType.BioTech);           //    --??
            put(BattleEffectGid.AddHp_Amount_BioTech.id(),DWarriorType.BioTech);               //--??]

            put(BattleEffectGid.SubDamageFromAll_ArmorMan.id(),DWarriorType.ArmorMan);           //    --??
            put(BattleEffectGid.AddDamageToAll_Cannon.id(),DWarriorType.Cannon);               //--??]

            put(BattleEffectGid.SubDamageFromAll_RocketMan.id(),DWarriorType.ArmorMan);          //     --??
            put(BattleEffectGid.SubDamageFromAll_Cannon.id(),DWarriorType.Cannon);               //--??]


            put(BattleEffectGid.AddAttack_FightCar.id(),DWarriorType.FightCar);
            put(BattleEffectGid.AddHp_FightCar.id(),DWarriorType.FightCar);

            put(BattleEffectGid.AddAttack_Flame.id(),DWarriorType.FlameCar);
            put(BattleEffectGid.AddHp_Flame.id(),DWarriorType.FlameCar);

            put(BattleEffectGid.AddHp_ArmorMan.id(),DWarriorType.ArmorMan);

            put(BattleEffectGid.Evade_TeslaMan.id(),DWarriorType.TeslaMan);
            put(BattleEffectGid.Evade_LaserGun.id(),DWarriorType.LaserGun);


            put(BattleEffectGid.WarPlane_Attack.id(), DWarriorType.WarPlane);
	        put(BattleEffectGid.WarPlane_Defence.id(), DWarriorType.WarPlane);
	        put(BattleEffectGid.WarPlane_Hp.id(), DWarriorType.WarPlane);
	        put(BattleEffectGid.WarPlane_AttackRate.id(), DWarriorType.WarPlane);
	        put(BattleEffectGid.WarPlane_DefenceRate.id(), DWarriorType.WarPlane);
	        put(BattleEffectGid.WarPlane_HpRate.id(), DWarriorType.WarPlane);
	        put(BattleEffectGid.Evade_FromMiddle.id(), DWarriorType.WarPlane);
	        put(BattleEffectGid.Evade_FromFar.id(), DWarriorType.WarPlane);
	        put(BattleEffectGid.Evade_FromFront.id(), DWarriorType.WarPlane);
        }
    };

    public static final Map<Integer, TechModifier> BattleEffect_ExecuteFunctions = new HashMap<Integer, TechModifier>(256) {
        {
            put(BattleEffectGid.AddDefence_Defence.id(), BattleTechsAddDefence);
            put(BattleEffectGid.AddHp_Defence.id(), BattleTechsAddHp);
            put(BattleEffectGid.AddAttack_Defence.id(), BattleTechsAddAttack);

            put(BattleEffectGid.AddDefence_Attack.id(), BattleTechsAddDefence);
            put(BattleEffectGid.AddHp_Attack.id(), BattleTechsAddHp);
            put(BattleEffectGid.AddAttack_Attack.id(), BattleTechsAddAttack);

            put(BattleEffectGid.AddAttack_Front.id(), BattleTechsAddAttack);
            put(BattleEffectGid.AddAttack_Middle.id(), BattleTechsAddAttack);
            put(BattleEffectGid.AddAttack_Back.id(), BattleTechsAddAttack);

            put(BattleEffectGid.AddDefence_Front.id(), BattleTechsAddDefence);
            put(BattleEffectGid.AddDefence_Middle.id(), BattleTechsAddDefence);
            put(BattleEffectGid.AddDefence_Back.id(), BattleTechsAddDefence);

            put(BattleEffectGid.AddHp_Front.id(), BattleTechsAddHp);
            put(BattleEffectGid.AddHp_Middle.id(), BattleTechsAddHp);
            put(BattleEffectGid.AddHp_Back.id(), BattleTechsAddHp);

            put(BattleEffectGid.AddDefence_All.id(), BattleTechsAddDefence);
            put(BattleEffectGid.AddAttack_All.id(), BattleTechsAddAttack);
            put(BattleEffectGid.AddHp_All.id(), BattleTechsAddHp);

            put(BattleEffectGid.AddAttack_FightCar.id(), BattleTechsAddAttack);
            put(BattleEffectGid.AddHp_FightCar.id(), BattleTechsAddHp);

            put(BattleEffectGid.AddAttack_Flame.id(), BattleTechsAddAttack);
            put(BattleEffectGid.AddHp_Flame.id(), BattleTechsAddHp);

            put(BattleEffectGid.AddHp_ArmorMan.id(), BattleTechsAddHp);

            put(BattleEffectGid.Evade_Front.id(), BattleTechsAddEvade);
            put(BattleEffectGid.Evade_Middle.id(), BattleTechsAddEvade);
            put(BattleEffectGid.Evade_Back.id(), BattleTechsAddEvade);

            put(BattleEffectGid.Evade_FromMiddle.id(), BattleTechsAddEvadeByRow);
            put(BattleEffectGid.Evade_FromFar.id(), BattleTechsAddEvadeByRow);
            put(BattleEffectGid.Evade_FromFront.id(), BattleTechsAddEvadeByRow);

            put(BattleEffectGid.Accuracy_Front.id(), BattleTechsAddAccuracy);
            put(BattleEffectGid.Accuracy_Middle.id(), BattleTechsAddAccuracy);
            put(BattleEffectGid.Accuracy_Back.id(), BattleTechsAddAccuracy);

            put(BattleEffectGid.Critical_Front.id(), BattleTechsAddCritical);
            put(BattleEffectGid.Critical_Middle.id(), BattleTechsAddCritical);
            put(BattleEffectGid.Critical_Back.id(), BattleTechsAddCritical);

            put(BattleEffectGid.AddDamageToFar.id(), BattleTechsAddDamageTo_ByRow);
            put(BattleEffectGid.AddDamageToMiddle.id(), BattleTechsAddDamageTo_ByRow);
            put(BattleEffectGid.AddDamageToNear.id(), BattleTechsAddDamageTo_ByRow);

            put(BattleEffectGid.SubDamageFromFar.id(), BattleTechsSubDamageFrom_ByRow);
            put(BattleEffectGid.SubDamageFromMiddle.id(), BattleTechsSubDamageFrom_ByRow);
            put(BattleEffectGid.SubDamageFromNear.id(), BattleTechsSubDamageFrom_ByRow);

            put(BattleEffectGid.ReduceDamageAsDefence.id(), BattleTechsSubDamageTo_ByRow);
            put(BattleEffectGid.SubDamageFromAsDefence.id(), BattleTechsSubDamageFrom_ByRow);
            put(BattleEffectGid.AddDamageFromAsDefence.id(), BattleTechsAddDamageFrom_ByRow);

            put(BattleEffectGid.SubDamage_ForNear.id(), BattleTechsSubDamageFrom_ByRow);

            put(BattleEffectGid.AddDamageTo_Titan.id(), BattleTechsAddDamageTo_ForTitan);
	        put(BattleEffectGid.SubDamageFrom_Titan.id(), BattleTechsSubDamageFrom_ForTitan);

            put(BattleEffectGid.Evade_TeslaMan.id(), BattleTechsAddEvade); //               --??
            put(BattleEffectGid.Evade_LaserGun.id(), BattleTechsAddEvade);//               --??]

            put(BattleEffectGid.SubDamageFromAll_ArmorMan.id(), BattleTechsSubDamageFrom_ByRow);//               --??
            put(BattleEffectGid.AddDamageToAll_Cannon.id(), BattleTechsAddDamageTo_ByRow); //               --??]
            put(BattleEffectGid.SubDamageFromAll_RocketMan.id(), BattleTechsSubDamageFrom_ByRow);//               --??
            put(BattleEffectGid.SubDamageFromAll_Cannon.id(), BattleTechsSubDamageFrom_ByRow); //               --??]

            put(BattleEffectGid.BioTech_AddDefence.id(), BattleTechsAddDefence);
            put(BattleEffectGid.BioTech_AddAttack.id(), BattleTechsAddAttack);
            put(BattleEffectGid.BioTech_AddHp.id(), BattleTechsAddHp);
            put(BattleEffectGid.BioTech_SubDamage.id(), BattleTechsSubDamageFrom_ByRow);
            put(BattleEffectGid.BioTech_Evade.id(), BattleTechsAddEvade);
            put(BattleEffectGid.BioTech_Accuracy.id(), BattleTechsAddAccuracy);
            put(BattleEffectGid.BioTech_Critical.id(), BattleTechsAddCritical);

            put(BattleEffectGid.Titan_Defence.id(), BattleTechsAddDefenceAmount);
            put(BattleEffectGid.Titan_Attack.id(), BattleTechsAddAttackAmount);
            put(BattleEffectGid.Titan_Hp.id(), BattleTechsAddHpAmount);

            put(BattleEffectGid.Titan_Bison_Hp.id(), BattleTechsAddHpAmount);
            put(BattleEffectGid.Titan_Bison_Attack.id(), BattleTechsAddAttackAmount);
            put(BattleEffectGid.Titan_Bison_Defence.id(), BattleTechsAddDefenceAmount);

            put(BattleEffectGid.Titan_Empress_Hp.id(), BattleTechsAddHpAmount);
            put(BattleEffectGid.Titan_Empress_Attack.id(), BattleTechsAddAttackAmount);
            put(BattleEffectGid.Titan_Empress_Defence.id(), BattleTechsAddDefenceAmount);

            put(BattleEffectGid.Titan_Bison_HpRate.id(), BattleTechsAddHp);
            put(BattleEffectGid.Titan_Bison_AttackRate.id(), BattleTechsAddAttack);
            put(BattleEffectGid.Titan_Bison_DefenceRate.id(), BattleTechsAddDefence);

            put(BattleEffectGid.Titan_Empress_HpRate.id(), BattleTechsAddHp);
            put(BattleEffectGid.Titan_Empress_AttackRate.id(), BattleTechsAddAttack);
            put(BattleEffectGid.Titan_Empress_DefenceRate.id(), BattleTechsAddDefence);
            
            put(BattleEffectGid.Titan_Bison_AddDamageToMiddle.id(), BattleTechsAddDamageTo_ByRow);
            put(BattleEffectGid.Titan_Empress_AddDamageToFar.id(), BattleTechsAddDamageTo_ByRow);

            put(BattleEffectGid.WarPlane_Attack.id(), BattleTechsAddAttackAmount);
	        put(BattleEffectGid.WarPlane_Defence.id(), BattleTechsAddDefenceAmount);
	        put(BattleEffectGid.WarPlane_Hp.id(), BattleTechsAddHpAmount);
	        put(BattleEffectGid.WarPlane_AttackRate.id(), BattleTechsAddAttack);
	        put(BattleEffectGid.WarPlane_DefenceRate.id(), BattleTechsAddDefence);
	        put(BattleEffectGid.WarPlane_HpRate.id(), BattleTechsAddHp);
            

            put(BattleEffectGid.AddAttack_Amount_FootMan.id(),BattleTechsAddAttackAmount);
            put(BattleEffectGid.AddDefence_Amount_FootMan.id(),BattleTechsAddDefenceAmount);
            put(BattleEffectGid.AddHp_Amount_FootMan.id(),BattleTechsAddHpAmount);


            put(BattleEffectGid.AddAttack_Amount_Fighter.id(),BattleTechsAddAttackAmount);
            put(BattleEffectGid.AddDefence_Amount_Fighter.id(),BattleTechsAddDefenceAmount);
            put(BattleEffectGid.AddHp_Amount_Fighter.id(),BattleTechsAddHpAmount);

            put(BattleEffectGid.AddAttack_Amount_Fire.id(),BattleTechsAddAttackAmount);
            put(BattleEffectGid.AddDefence_Amount_Fire.id(),BattleTechsAddDefenceAmount);
            put(BattleEffectGid.AddHp_Amount_Fire.id(),BattleTechsAddHpAmount);

            put(BattleEffectGid.AddAttack_Amount_ArmorMan.id(),BattleTechsAddAttackAmount);
            put(BattleEffectGid.AddDefence_Amount_ArmorMan.id(),BattleTechsAddDefenceAmount);
            put(BattleEffectGid.AddHp_Amount_ArmorMan.id(),BattleTechsAddHpAmount);

            put(BattleEffectGid.AddAttack_Amount_GunMan.id(),BattleTechsAddAttackAmount);
            put(BattleEffectGid.AddDefence_Amount_GunMan.id(),BattleTechsAddDefenceAmount);
            put(BattleEffectGid.AddHp_Amount_GunMan.id(),BattleTechsAddHpAmount);

            put(BattleEffectGid.AddAttack_Amount_RocketMan.id(),BattleTechsAddAttackAmount);
            put(BattleEffectGid.AddDefence_Amount_RocketMan.id(),BattleTechsAddDefenceAmount);
            put(BattleEffectGid.AddHp_Amount_RocketMan.id(),BattleTechsAddHpAmount);

            put(BattleEffectGid.AddAttack_Amount_Moto.id(),BattleTechsAddAttackAmount);
            put(BattleEffectGid.AddDefence_Amount_Moto.id(),BattleTechsAddDefenceAmount);
            put(BattleEffectGid.AddHp_Amount_Moto.id(),BattleTechsAddHpAmount);

            put(BattleEffectGid.AddAttack_Amount_TeslaMan.id(),BattleTechsAddAttackAmount);
            put(BattleEffectGid.AddDefence_Amount_TeslaMan.id(),BattleTechsAddDefenceAmount);
            put(BattleEffectGid.AddHp_Amount_TeslaMan.id(),BattleTechsAddHpAmount);

            put(BattleEffectGid.AddAttack_Amount_Sniper.id(),BattleTechsAddAttackAmount);
            put(BattleEffectGid.AddDefence_Amount_Sniper.id(),BattleTechsAddDefenceAmount);
            put(BattleEffectGid.AddHp_Amount_Sniper.id(),BattleTechsAddHpAmount);

            put(BattleEffectGid.AddAttack_Amount_Cannon.id(),BattleTechsAddAttackAmount);
            put(BattleEffectGid.AddDefence_Amount_Cannon.id(),BattleTechsAddDefenceAmount);
            put(BattleEffectGid.AddHp_Amount_Cannon.id(),BattleTechsAddHpAmount);

            put(BattleEffectGid.AddAttack_Amount_ShieldCar.id(),BattleTechsAddAttackAmount);
            put(BattleEffectGid.AddDefence_Amount_ShieldCar.id(),BattleTechsAddDefenceAmount);
            put(BattleEffectGid.AddHp_Amount_ShieldCar.id(),BattleTechsAddHpAmount);

            put(BattleEffectGid.AddAttack_Amount_Laser.id(),BattleTechsAddAttackAmount);
            put(BattleEffectGid.AddDefence_Amount_Laser.id(),BattleTechsAddDefenceAmount);
            put(BattleEffectGid.AddHp_Amount_Laser.id(),BattleTechsAddHpAmount);

            put(BattleEffectGid.AddAttack_Amount_BioTech.id(),BattleTechsAddAttackAmount);
            put(BattleEffectGid.AddDefence_Amount_BioTech.id(),BattleTechsAddDefenceAmount);
            put(BattleEffectGid.AddHp_Amount_BioTech.id(),BattleTechsAddHpAmount);


            put(BattleEffectGid.SubDamage_WhenMove.id(), BattleTechsSub_DamageFrom_Moving); // --??
            
            put(BattleEffectGid.AddAttack_ToNear.id(), BattleTechsAdd_AttackToRow);
            put(BattleEffectGid.AddAttack_ToMiddle.id(), BattleTechsAdd_AttackToRow);
            put(BattleEffectGid.AddAttack_ToFar.id(), BattleTechsAdd_AttackToRow);
            put(BattleEffectGid.AddAttack_ToBio.id(), BattleTechsAdd_AttackToWarriorType);

            put(BattleEffectGid.SubAttack_ToNear.id(), BattleTechsSub_AttackerToRow);
            put(BattleEffectGid.SubAttack_ToMiddle.id(), BattleTechsSub_AttackerToRow);
            put(BattleEffectGid.SubAttack_ToFar.id(), BattleTechsSub_AttackerToRow);
            put(BattleEffectGid.SubAttack_ToAll.id(), BattleTechsSub_AttackerToRow);
            put(BattleEffectGid.SubAttack_ToBio.id(), BattleTechsSub_AttackerToWarriorType);


            put(BattleEffectGid.AddDefence_ToNear.id(), BattleTechsAdd_DefenceToRow);
            put(BattleEffectGid.AddDefence_ToMiddle.id(), BattleTechsAdd_DefenceToRow);
            put(BattleEffectGid.AddDefence_ToFar.id(), BattleTechsAdd_DefenceToRow);
            put(BattleEffectGid.AddDefence_ToBio.id(), BattleTechsAdd_DefenceToWarriorType);


            put(BattleEffectGid.SubDefence_ToNear.id(), BattleTechsSub_DefenderToRow);
            put(BattleEffectGid.SubDefence_ToMiddle.id(), BattleTechsSub_DefenderToRow);
            put(BattleEffectGid.SubDefence_ToFar.id(), BattleTechsSub_DefenderToRow);
            put(BattleEffectGid.SubDefence_ToBio.id(), BattleTechsSub_DefenderToWarriorType);
        }
    };
    /*
    local FullRateTech = {
    [50397245] = 1,
    [50397246] = 1,
    [50397247] = 1,
    
    [50397335] = 1,
    [50397336] = 1,
    [50397337] = 1,
    
    [50397343] = 1,
    [50397344] = 1,
    [50397339] = 1,
    }
     
     */
    public static double ConvertAHD(double data, boolean IsPvp) {
        data = data * 1000d;
        if (IsPvp) {
            if (data < 1500) {
                data = 0.5d * data;
            } else if (data < 2500) {
                data = 0.4d * (data - 1500d) + 1500d * 0.5d;
            } else if (data < 3500) {
                data = 0.3d * (data - 2500d) + 0.4d * 1000d + 1500d * 0.5d;
            } else {
                data = 0.25d * (data - 3500d) + 0.3d * 1000d + 0.4d * 1000d + 0.5d * 1500d;
            }
        } else {
            data = 0.5d * data;
        }
        return data / 1000d;
    }

    public static double ConvertSubADRate(double data) {
        data = data * 1000d;
        if (data < 500d) {
            data = 0.2d * data;
        } else if (data < 1000d) {
            data = 0.15d * (data - 500d) + 500d * 0.2d;
        } else {
            data = 0.1d * (data - 1000d) + 500d * 0.15d + 500d * 0.2d;
        }

        return data / 1000d;
    }

    private static final Map<Integer, Boolean> NoForBioTech = new HashMap<Integer, Boolean>(32) {
        {
            put(50397214, true);
            put(50397216, true);
            put(50397218, true);
            put(50397275, true);
            put(50397276, true);
            put(50397277, true);
            put(50397213, true);
            put(50397215, true);
            put(50397217, true);

            put(BattleEffectGid.Evade_Front.id(), true);
            put(BattleEffectGid.Evade_Middle.id(), true);
            put(BattleEffectGid.Evade_Back.id(), true);
            put(BattleEffectGid.Critical_Front.id(), true);
            put(BattleEffectGid.Critical_Middle.id(), true);
            put(BattleEffectGid.Critical_Back.id(), true);
            put(BattleEffectGid.Accuracy_Front.id(), true);
            put(BattleEffectGid.Accuracy_Middle.id(), true);
            put(BattleEffectGid.Accuracy_Back.id(), true);

        }
    };

    private static final Map<Integer, Boolean> BioOnlyTech = new HashMap<Integer, Boolean>(16) {
        {
            put(BattleEffectGid.BioTech_AddAttack.id(), true);
            put(BattleEffectGid.BioTech_AddHp.id(), true);
            put(BattleEffectGid.BioTech_AddDefence.id(), true);
            put(BattleEffectGid.BioTech_SubDamage.id(), true);
            put(BattleEffectGid.BioTech_Evade.id(), true);
            put(BattleEffectGid.BioTech_Critical.id(), true);
            put(BattleEffectGid.BioTech_Accuracy.id(), true);
        }
    };

    private static final Map<Integer, Boolean> TitanOnlyTech = new HashMap<Integer, Boolean>(32) {
        {
            put(BattleEffectGid.Titan_Attack.id(), true);
            put(BattleEffectGid.Titan_Defence.id(), true);
            put(BattleEffectGid.Titan_Hp.id(), true);

            put(BattleEffectGid.Titan_Bison_Hp.id(), true);
            put(BattleEffectGid.Titan_Bison_Attack.id(), true);
            put(BattleEffectGid.Titan_Bison_Defence.id(), true);

            put(BattleEffectGid.Titan_Empress_Hp.id(), true);
            put(BattleEffectGid.Titan_Empress_Attack.id(), true);
            put(BattleEffectGid.Titan_Empress_Defence.id(), true);

            put(BattleEffectGid.Titan_Empress_HpRate.id(), true);
            put(BattleEffectGid.Titan_Empress_AttackRate.id(), true);
            put(BattleEffectGid.Titan_Empress_DefenceRate.id(), true);

            put(BattleEffectGid.Titan_Bison_HpRate.id(), true);
            put(BattleEffectGid.Titan_Bison_AttackRate.id(), true);
            put(BattleEffectGid.Titan_Bison_DefenceRate.id(), true);

            put(BattleEffectGid.SubAttack_ToAll.id(), true);
            
            put(BattleEffectGid.Titan_Bison_AddDamageToMiddle.id(), true);
            put(BattleEffectGid.Titan_Empress_AddDamageToFar.id(), true);
        }
    };

    private static final Map<Integer, Boolean> WarPlaneOnlyTech = new HashMap<Integer, Boolean>() {
        {
            put(BattleEffectGid.WarPlane_Defence.id(), true);
	        put(BattleEffectGid.WarPlane_AttackRate.id(), true);
	        put(BattleEffectGid.WarPlane_HpRate.id(), true);
	        put(BattleEffectGid.WarPlane_DefenceRate.id(), true);

	        put(BattleEffectGid.WarPlane_Attack.id(), true);
	        put(BattleEffectGid.WarPlane_Hp.id(), true);
	        put(BattleEffectGid.WarPlane_Defence.id(), true);

	        put(BattleEffectGid.Evade_FromMiddle.id(), true);
	        put(BattleEffectGid.Evade_FromFar.id(), true);
	        put(BattleEffectGid.Evade_FromFront.id(), true);
        }
    };

    private static final Map<Integer, Boolean> OnlyNormaWarriorTechs = new HashMap<Integer, Boolean>(32) {
        {
            put(BattleEffectGid.AddAttack_ToNear.id(), true);
            put(BattleEffectGid.AddAttack_ToMiddle.id(), true);
            put(BattleEffectGid.AddAttack_ToFar.id(), true);
            put(BattleEffectGid.AddAttack_ToBio.id(), true); //--
            put(BattleEffectGid.SubAttack_ToNear.id(), true);
            put(BattleEffectGid.SubAttack_ToMiddle.id(), true);
            put(BattleEffectGid.SubAttack_ToFar.id(), true);
            put(BattleEffectGid.SubAttack_ToBio.id(), true);
            put(BattleEffectGid.SubAttack_ToAll.id(), true);

            put(BattleEffectGid.AddDefence_ToNear.id(), true);
            put(BattleEffectGid.AddDefence_ToMiddle.id(), true);
            put(BattleEffectGid.AddDefence_ToFar.id(), true);
            put(BattleEffectGid.AddDefence_ToBio.id(), true);

            put(BattleEffectGid.SubDefence_ToNear.id(), true);
            put(BattleEffectGid.SubDefence_ToMiddle.id(), true);
            put(BattleEffectGid.SubDefence_ToFar.id(), true);
            put(BattleEffectGid.SubDefence_ToBio.id(), true);
        }
    };


    private static boolean IsAmountTech(int gid) {
        TechModifier fun = BattleEffect_ExecuteFunctions.get(gid);
        return fun == BattleTechsAddAttackAmount || fun == BattleTechsAddDefenceAmount || fun == BattleTechsAddHpAmount;
    }

    private static boolean IsAmountTechJava(TechModifier fun) {
        return fun == BattleTechsAddAttackAmount || fun == BattleTechsAddDefenceAmount || fun == BattleTechsAddHpAmount;
    }

    public static void Affect(int gid, double data, TechData tech, double count) {
        TechModifier techModifier = BattleEffect_ExecuteFunctions.get(gid);
        if (techModifier == null) {
            return;
        }

        if (DWarriorType.IsTitan(tech.warriorType) && !TitanOnlyTech.getOrDefault(gid, false)) {
            return;
        }

        if (DWarriorType.IsWarPlane(tech.warriorType) && !WarPlaneOnlyTech.getOrDefault(gid, false)) {  //--飞机只能由飞机科技加成
            return;
        }
    
        if (tech.warriorType == DWarriorType.BioTech && NoForBioTech.getOrDefault(gid, false)){
            return;
        }
    
        if (tech.warriorType != DWarriorType.BioTech && BioOnlyTech.getOrDefault(gid, false)) {
            return;
        }
    
        if (OnlyNormaWarriorTechs.getOrDefault(gid, false) && !DWarriorType.IsCommonWarrior(tech.warriorType)) {
            return;
        }

        boolean check = true;

        Object checkWarriors = TechGid2WarriorTypes.get(gid);
        if (checkWarriors != null) {
            check = false;
            if (checkWarriors instanceof DWarriorType[] && ((DWarriorType[])checkWarriors).length > 0) {
                for (DWarriorType v: (DWarriorType[])checkWarriors) {
                    if (v == tech.warriorType) {
                        check = true;
                        break;
                    }
                }
            } else {
                check = tech.warriorType == (DWarriorType)checkWarriors;
            }
        } else {
            TechChecker techChecker = BattleEffect_Condition.get(gid);
            if (techChecker != null) {
                check = techChecker.CheckTech(tech);
            }
        }
        
    
        if (check) {
            double techData = IsAmountTechJava(techModifier) ? data : data / 1000d;
            BattleEffect_ExecuteFunctions.get(gid).AddTech(tech, techData, BattleEffect_RowType.get(gid), count);
        }
    }

    public static double[] SubTechForTitan(double attack, double defence, double hp, TreeMap<Integer, Integer> subTechs) {
        for (Entry<Integer, Integer> entry : subTechs.entrySet()) {
            int gid = entry.getKey();
            double value = entry.getValue().doubleValue();
            double rate = 1d - value / 1000d;
            if (gid == BattleEffectGid.Titan_Attack_Sub.id) {
                attack = attack * rate;
            } else if (gid == BattleEffectGid.Titan_Defence_Sub.id) {
                defence = defence * rate;
            } else if (gid == BattleEffectGid.Titan_Hp_Sub.id) {
                hp = hp * rate;
            }
        }
    
        return new double []{attack, defence, hp};
    }
}
