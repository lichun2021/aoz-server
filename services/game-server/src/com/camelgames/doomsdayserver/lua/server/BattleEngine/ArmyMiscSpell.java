package com.camelgames.doomsdayserver.lua.server.BattleEngine;

import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleGlobal.BuffEffectGid;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleGlobal.DWarriorType;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleGlobal.DamageType;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleGlobal.SoldierRow;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.BattleConfig.BattleGlobalConfig;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.BattleConfig.HeroSuperSpellConfig;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.BattleConfig.WarriorPBConfig;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.BattleConfigManager;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Warrior.DamageData;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Warrior.DamageData.DamageExecute;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Warrior.GidPlayerData;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.TreeMap;

import static com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleGlobal.ArmyMiscSpell_50397452_BuffGid;

public class ArmyMiscSpell {
    public static TreeMap<Integer, Boolean> GidArray= new TreeMap<Integer, Boolean>() {
        {
            put(50397347, true);           //--己方士兵$0%概率强力打击，打出1.5倍伤害
                    put(50397348, true);           //--技能使用后$0时间内，战斗开始己方近程士兵获得护盾，可承受士兵生命值*$0%伤害值
                    put(50462842, true);          //--作为进攻方时 召唤空军攻击全体敌人，攻击力为己方存活士兵单位数*$0，冷却时间$1秒
                    put(50462844, true);           //--作为进攻方时 向敌方阵地投射3组磁暴炸弹，攻击力为己方存活士兵单位数*$0，并有35%概率使目标哑火2秒，冷却时间$1秒
                    put(50462843, true);           //--作为进攻方时 火箭弹打击敌方单位数最多的兵种，攻击力为己方存活士兵单位数*$0，冷却时间$1秒
                    put(50397431, true);           //--单位数最多的2个兵种，普攻后有35%几率再次攻击，对随机目标造成$0%伤害,

                    put(50397440, true);          //--敌方人口2倍时 减攻击
                    put(50397448, true);          //--前20秒 增加自己对敌人除了泰坦外伤害
                    put(50397449, true);          //--士兵数最多的4个兵 受攻击时 有概率减伤
                    put(50397450, true); //--前20秒 增加己方攻击力
                    put(50397451, true);          //--前10秒  战斗开始己方人口最多的2个中远程士兵获得护盾，可承受士兵攻击值*$0%伤害值

                    put(50397452, true);			//--有概率触发 目标收到持续伤害
                    put(50397453, true);			//--降低目标伤害
                    put(50397454, true);		//--受到伤害增加
                    put(50397455, true);			//--触发概率增加
                    put(50397456, true);           //--近程存活时，除前排受伤-10%,前排受伤+5%
                    put(50397457, true);		//--攻击有护盾的单位时，伤害增加$0
                    put(50462916, true);			//--我方兵种攻击值额外提升
                    put(50397458, true);			//--中后排兵种攻击时，20%几率造成$0伤
                    put(50462920, true); 		    //--我方血量随战机数量增加
                    put(50397468, true);			//--战斗开始，泰坦、战机获得能量屏障，可抵挡$0生命的伤害，屏障持续10秒
                    put(50397469, true);			//--战前对敌军阵地进行轰炸，战斗前20s敌军全兵种攻击降低$0
                    put(50397493, true);			//--熊猫投射电磁脉冲弹，战斗前20s敌军全兵种生命和防御降低 N%
                    put(50397494, true);			//--单位数最高的2个兵种，攻击后有25%概率使目标陷入燃烧状态2秒，每秒30%燃烧伤害
                    put(50397495, true);			//--突破技能伤害+X%，且特效更换为黄金炸弹
                    put(50397497, true);			//--造成伤害提高+X%
        }
    };

    public static Map<Integer,Integer> HeroSpellEffect2Gid = new TreeMap<Integer, Integer>(){
        {
            put(50397347,100859975);
            put(50397348,100859981);
            put(50462842,100859982);
            put(50462844,100859984);
            put(50462843,100859986);
            put(50397431,100859990);
            put(50397449,100860000);
            put(50397458,100860004);
            put(50397494,100860006);
        }
    };

    public static Map<Integer, Double> Gid2SubRate = new TreeMap<Integer, Double>() {
        {
            put(50397440, 0.1d);
            put(50397448, 0.2d);
            put(50397450, 0.1d);
            put(50397451, 0.2d);
            put(50462916, 0.35d);
            put(50462920, 0.35d);
            put(50397469, 0.1);
            put(50397493, 0.1);
        }
    };
    public static Map<Integer, Integer> Gid2CD = new TreeMap<Integer, Integer>() {
        {
            put(50397448, 20);
            put(50397450, 20);
            put(50397451, 10);
            put(50397468, 10);
	        put(50397469, 20);
	        put(50397493, 20);
        }
    };

    public static Map<Integer, Integer> Gid2Div = new TreeMap<Integer, Integer>() {
        {
            put(50462842, 1);
            put(50462844, 1);
            put(50462843, 1);
            put(50462916, 1);
            put(50462920, 1);
        }
    };
    public static Map<Integer, Boolean> Gid2OneTime = new TreeMap<Integer, Boolean>() {
        {
            put(50397348, true);
            put(50397448, true);
            put(50397450, true);
            put(50397451, true);
            put(50397468, true);
	        put(50397469, true);
	        put(50397493, true);
        }
    };

    public static List<Integer> Gid2NotUpdate = Arrays.asList(
            50397431,			//--单位数最多的2个兵种，普攻后有35%几率再次攻击，对随机目标造成$0%伤害,
            50397449,			//--士兵数最多的4个兵 受攻击时 有概率减伤

            50397452,			//--单位数最多的中后排 有概率触发 目标收到持续伤害
            50397453,			//--50397452附加
            50397454,			//--50397452附加
            50397455			//--50397452附加
    );

    public static double Rate_50397449 = 0.25;

    //--50397452	士兵数最多的2个中后排 攻击时有概率
    public static int Duration_50397452 = 4;
    public static double Rate_50397452 = 0.25;
    public static double Rate_50397456 = 0.3;

    public static Map<Integer, Double> Gid2EffectData = new TreeMap<Integer, Double>() {
        {
            put(50397455, Rate_50397452);
            put(50397458, 1d);
        }
    };


    public static interface Gid2ValidCheckFunction {
        public boolean check(BattleManager battleManager, Army army);
    }

    public static Map<Integer, Gid2ValidCheckFunction> Gid2ValidCheck = new TreeMap<Integer, Gid2ValidCheckFunction>() {
        {
            put(50462842, new Gid2ValidCheckFunction() {
                public boolean check(BattleManager battleManger, Army army) {
                    return battleManger.isMine || (battleManger.isPvp && army == battleManger.attackArmy);
                }
            });
            put(50462844, new Gid2ValidCheckFunction() {
                public boolean check(BattleManager battleManger, Army army) {
                    return battleManger.isMine || (battleManger.isPvp && army == battleManger.attackArmy);
                }
            }
            );

            put(50462843, new Gid2ValidCheckFunction() {
                public boolean check(BattleManager battleManger, Army army) {
                    return battleManger.isMine || (battleManger.isPvp && army == battleManger.attackArmy);
                }
            });

            put(50397440, new Gid2ValidCheckFunction() {
                public boolean check(BattleManager battleManger, Army army) {
                    return battleManger.isPvp;
                }
            });

            put(50397448, new Gid2ValidCheckFunction() {
                public boolean check(BattleManager battleManger, Army army) {
                    return battleManger.isPvp;
                }
            });

            put(50397493, new Gid2ValidCheckFunction() {
                public boolean check(BattleManager battleManger, Army army) {
                    return battleManger.isPvp;
                }
            });
        }
    };

    public static boolean CheckSpellValid(int gid, Army army) {
        if (Gid2ValidCheck.containsKey(gid)) {
            return Gid2ValidCheck.get(gid).check(army.battleManager, army);
        } else {
            return true;
        }
    }

    public static boolean IsOneTimeSpell(int gid) {
        return Gid2OneTime.getOrDefault(gid, false);
    }

    public static boolean IsUpdateAble(int gid) {
        return !Gid2NotUpdate.contains(gid);
    }

    public Army army, targetArmy;
    public BattleManager battleManager;
    public int effectGid;
    public double effectData;
    public BattleRandom battleRandom;
    public double subRate;
    public double cd, totalCD;

    public double div;

    public HeroSuperSpellConfig config;
    public int gid;

    public Map<Warrior, Double> target2Shields;

    public boolean executed = false;
    public Integer prePlayerCount;
    public Double preEffectData;
    public Integer checkCD;
    public int random_attackCount;
    public int random_rateExecuteCount;
    public int random_totalExecuteCount;
    public ArmyMiscSpell targetSpell;
    public ArmyMiscSpell plusSpell;

    public ArmyMiscSpell(int effectGid, Army army) {
        this.army = army;
        this.targetArmy = army.targetArmy;
        this.battleManager = army.battleManager;
        this.effectGid = effectGid;
        this.effectData = 0;
        this.battleRandom = army.battleManager.battleRandom;

        this.subRate = Gid2SubRate.getOrDefault(this.effectGid, 1d);

        this.cd = 0;
        this.totalCD = 0;
        this.div = Gid2Div.getOrDefault(this.effectGid, 1000);

        if (effectGid == 50397431) {
            army.miscSpell_TwoAttack = this;
        } else if (effectGid == 50397449) {
            army.miscSpell_4SubDamage = this;
        } else if (effectGid == 50397452) {
            army.miscSpell_50397452 = this;
        } else if (effectGid == 50397456) {
            army.miscSpell_50397456 = this;
        } else if (effectGid == 50397457) {
            army.miscSpell_50397457 = this;
        } else if (effectGid == 50462916) {
            army.miscSpell_50462916 = this;
        } else if (effectGid == 50397458) {
            army.miscSpell_50397458 = this;
        } else if (effectGid == 50462920) {
            army.miscSpell_50462920 = this;
        } else if (effectGid == 50397494) {
            army.miscSpell_50397494 = this;
        } else if (effectGid == 50397495) {
            this.targetSpell = army.miscSpells != null ? army.miscSpells.get(50462842) : null;
            if (this.targetSpell != null) {
                this.targetSpell.plusSpell = this;
            }
        }
        //--effect data
        this.effectData = Gid2EffectData.getOrDefault(this.effectGid, 0d);

        //--if is hero spell
        if (HeroSpellEffect2Gid.containsKey(this.effectGid)) {
            this.config = BattleConfigManager.GetHeroSpellConfig(HeroSpellEffect2Gid.get(this.effectGid));
            this.gid = this.config.gid;
            this.totalCD = this.config.battleCD * BattleHelper.FPS;
            this.cd = 0;
        } else {
            if (Gid2CD.containsKey(this.effectGid)) {
                this.totalCD = Gid2CD.get(this.effectGid) * BattleHelper.FPS;
                this.cd = 0;
                if (Gid2OneTime.getOrDefault(this.effectGid, false)) {
                    this.cd = this.battleManager.frameCount - BattleHelper.PrepareCount;
                    if (this.cd <= 0) {
                        this.cd = 0;
                    }
                }
            }
        }
    }

    public void AddEffectData(double addEffectData, double addRate) {
        this.effectData = this.effectData * (1d - addRate) + (this.subRate * addEffectData / this.div) * addRate;
        this.ResetRandomData();
    }

    public void ResetRandomData() {
        this.random_attackCount = 0;//-- 累计攻击次数
        this.random_rateExecuteCount = 0;//-- 理论触发次数
        this.random_totalExecuteCount = 0;//-- 累计触发次数
    }

    public static interface SpellUpdateFunction {
        public boolean update(ArmyMiscSpell spell);
    }

    //--50397440 敌方人口2倍时 减攻击    
    public static SpellUpdateFunction Update_50397440 = new SpellUpdateFunction() {
        @Override
        public boolean update(ArmyMiscSpell spell) {
            Army army = spell.army;
            double effectData = spell.effectData;
            if (effectData > 0) {
                double pop = army.population;
                double targetPop = army.targetArmy.population;

                if (targetPop > 2 * pop) {
                    army.subEnemyAttackForNT = army.subEnemyAttackForNT + spell.effectData;
                }
            }

            return false; //Lua没有返回的默认是false
        }
    };

    //--50397448 前20秒 增加自己对敌人除了泰坦外伤害
    public static SpellUpdateFunction Update_50397448 = new SpellUpdateFunction() {
        @Override
        public boolean update(ArmyMiscSpell spell) {
            Army army = spell.army;
            double effectData = spell.effectData;

            spell.cd = spell.cd + 1d;
            if (spell.cd >= spell.totalCD) {
                spell.army.miscSpellsDone.put(spell.effectGid, true);
                return true;
            } else {
                army.addDamageToForNT = army.addDamageToForNT + effectData;
            }
            return false; //Lua没有返回的默认fasle
        }
    };

    //--前20秒 前20秒 增加除了泰坦外 攻击力
    public static SpellUpdateFunction Update_50397450 = new SpellUpdateFunction() {
        @Override
        public boolean update(ArmyMiscSpell spell) {
            Army army = spell.army;
            double effectData = spell.effectData;

            spell.cd = spell.cd + 1d;
            if (spell.cd >= spell.totalCD) {
                spell.army.miscSpellsDone.put(spell.effectGid, true);
                return true;
            } else {
                /*
                --for client
                --if not spell.executed then
                    --spell.executed = true
                    --spell.battleManager.onHeroSpellExecute:Handle(spell, spell.army)
                --end
                --for client end
                */
                army.addAttackRate2Type.Update_NoTitan(effectData);
            }
            return false; //Lua没有返回的默认fasle
        }
    };

    //--50462842  召唤空军攻击全体敌人，攻击力为己方存活士兵单位数*$0，冷却时间$1秒
    public static SpellUpdateFunction Update_50462842 = new SpellUpdateFunction() {
        @Override
        public boolean update(ArmyMiscSpell spell) {
            spell.cd = spell.cd + 1;
            if (spell.cd >= spell.totalCD) {
                Army army = spell.army;

                double plusEffectData = 0;
                spell.plusSpell = army.miscSpells != null ? army.miscSpells.get(50397495) : null;
                if (spell.plusSpell != null) {
                    spell.plusSpell.targetSpell = spell;
                    plusEffectData = spell.plusSpell.effectData;
                }

                Army targetArmy = spell.targetArmy;
                double effectData = spell.effectData;

                double dmg = army.population * (effectData + plusEffectData);
                int count = Math.min(6, targetArmy.warriors.size());
                for (int i = 0; i < count; ++i) { //Lua下标从1开始
                    Warrior target = targetArmy.warriors.get(i);
                    //table.insert(target.damageData, {damage = dmg, delay = 2 * BattleHelper.FPS, heroSpell = self, type = DamageType.HeroSpell})
                    DamageData d = new DamageData("Update_50462842", spell.battleManager.frameCount);
                    d.damage = dmg;
                    d.delay = 2d * BattleHelper.FPS;
                    d.heroSpell = spell;
                    d.type = DamageType.HeroSpell;
                    target.damageData.add(d);
                }

                spell.battleManager.onHeroSpellExecute.Handle(spell, plusEffectData > 0);
                spell.cd = 0;
            }
            return false; //Lua没有返回的默认fasle
        }
    };

    //--50462844  向敌方阵地投射3组磁暴炸弹，攻击力为己方存活士兵单位数*$0，并有35%概率使目标哑火2秒，冷却时间$1秒
    public static SpellUpdateFunction Update_50462844 = new SpellUpdateFunction() {
        @Override
        public boolean update(ArmyMiscSpell spell) {
            spell.cd = spell.cd + 1;
            if (spell.cd >= spell.totalCD) {
                double dmg = spell.army.population * spell.effectData;
                if (spell.targetArmy.warriors.size() > 3) {
                    int randomIndex = spell.battleRandom.RandomInt(spell.targetArmy.warriors.size());
                    for (int i = 1; i <=3; ++i ) {
                        int index = randomIndex + i;
                        if (index > spell.targetArmy.warriors.size()) {
                            index = index - spell.targetArmy.warriors.size();
                        }
                        Warrior target = spell.targetArmy.warriors.get(index - 1); //Lua下标从1开始
                        //table.insert(target.damageData, {damage = dmg, delay = 0.5 * BattleHelper.FPS, heroSpell = spell, type = DamageType.HeroSpell})
                        DamageData d = new DamageData("Update_50462844_1", spell.battleManager.frameCount);
                        d.damage = dmg;
                        d.delay = 0.5d * BattleHelper.FPS;
                        d.heroSpell = spell;
                        d.type = DamageType.HeroSpell;
                        target.damageData.add(d);
                        /*
                        --for client
                        --spell.battleManager.onHeroSpellExecute:Handle(spell, target)
                        --for client end
                        */
                    }
                } else {
                    for (Warrior v : spell.targetArmy.warriors) {
                        //table.insert(v.damageData, {damage = dmg, delay = 0.5 * BattleHelper.FPS, heroSpell = spell, type = DamageType.HeroSpell})
                        DamageData d = new DamageData("Update_50462844_2", spell.battleManager.frameCount);
                        d.damage = dmg;
                        d.delay = 0.5d * BattleHelper.FPS;
                        d.heroSpell = spell;
                        d.type = DamageType.HeroSpell;
                        v.damageData.add(d);

                        spell.battleManager.onHeroSpellExecute.Handle(spell, v);
                    }
                }

                spell.cd = 0;
            }
            return false; //Lua没有返回的默认fasle
        }
    };

    //--50462843  火箭弹打击敌方单位数最多的兵种，攻击力为己方存活士兵单位数*$0，冷却时间$1秒
    public static SpellUpdateFunction Update_50462843 = new SpellUpdateFunction() {
        @Override
        public boolean update(ArmyMiscSpell spell) {
            spell.cd = spell.cd + 1;
            if (spell.cd >= spell.totalCD) {
                Warrior target = spell.targetArmy.sorter.getPopArray(1);
                if (target != null) {
                    //table.insert(target.damageData, {damage = spell.army.population * spell.effectData, delay = 0.5 * BattleHelper.FPS, heroSpell = spell, type = DamageType.HeroSpell})
                    DamageData d = new DamageData("Update_50462843", spell.battleManager.frameCount);
                    d.damage = spell.army.population * spell.effectData;
                    d.delay = 0.5d * BattleHelper.FPS;
                    d.heroSpell = spell;
                    d.type = DamageType.HeroSpell;
                    target.damageData.add(d);
                    spell.battleManager.onHeroSpellExecute.Handle(spell, target);
                }

                spell.cd = 0;
            }
            return false; //Lua没有返回的默认fasle
        }
    };

    //--50397347  己方士兵$0%概率强力打击，打出1.5倍伤害
    public static SpellUpdateFunction Update_50397347 = new SpellUpdateFunction() {
        @Override
        public boolean update(ArmyMiscSpell spell) {
            spell.army.criticalRate = spell.army.criticalRate + spell.effectData;
            return false; //Lua没有返回的默认fasle
        }
    };
    
    //--50397451  前10秒  战斗开始己方人口最多的2个中远程士兵获得护盾，可承受士兵攻击值*$0%伤害值
    

    public static SpellUpdateFunction Update_50397451 = new SpellUpdateFunction() {
        public void Start_50397451(ArmyMiscSpell spell) {
            spell.target2Shields = new HashMap<Warrior, Double>();
            int count = 2;
            List<Warrior> popArray = spell.army.sorter.popArray;
            for (int i = 0; i < popArray.size(); i++) { // lua table下标从1开始
                Warrior warrior = popArray.get(i);
                if (warrior.battleRow == SoldierRow.Middle.id() || warrior.battleRow == SoldierRow.Back.id()) {
                    count = count - 1;
                    double addShield = warrior.attack * spell.effectData;
                    warrior.shield = addShield;
                    warrior.onBuffAdd.Handle(BuffEffectGid.AddShield);
                    spell.target2Shields.put(warrior, addShield);
                    if (count == 0) {
                        return;
                    }
                }
            }
        }

        public void End_50397451(ArmyMiscSpell spell) {
            spell.target2Shields.forEach((v, shield) -> {
                if (v.IsFighting()) {
                    if (v.shield > 0) {
                        v.shield = v.shield - shield;
                        if (v.shield <= 0) {
                            v.shield = 0;
                            v.onBuffRemove.Handle(BuffEffectGid.AddShield);
                        }
                    }
                }
            });
            spell.army.miscSpellsDone.put(spell.effectGid, true);
        }
        
        @Override
        public boolean update(ArmyMiscSpell spell) {
            if (!spell.executed) {
                spell.executed = true;
                Start_50397451(spell);
            } else {
                spell.cd = spell.cd + 1;
                if (spell.cd >= spell.totalCD) {
                    End_50397451(spell);
                    return true;
                }
            }
            return false; //Lua没有返回的默认fasle
        }
    };

    //--50397348  技能使用后$0时间内，战斗开始己方近程士兵获得护盾，可承受士兵生命值*$0%伤害值
    public static SpellUpdateFunction Update_50397348 = new SpellUpdateFunction() {
        double RefreshPopulation(double population, double rate) {
            if (population < 300000d * rate) {
                return population;
            } else if (population < 600000d * rate) {
                return 300000d * rate + (population - 300000d * rate) * 0.6d;
            } else if (population < 1000000d * rate) {
                return 300000d * rate + (600000d - 300000d) * rate * 0.6d + (population - 600000d * rate) * 0.4d;
            } else if (population < 1500000d * rate) {
                return 300000d * rate + (600000d - 300000d) * rate * 0.6d + (1000000d - 600000d) * rate * 0.4d + (population - 1000000d * rate) * 0.2d;
            } else {
                return 300000d * rate + (600000d - 300000d) * rate * 0.6d + (1000000d - 600000d) * rate * 0.4d + (1500000d - 1000000d) * rate * 0.2d
                        + (population - 1500000d * rate) * 0.1d;
            }
        }

        public void Start_50397348(ArmyMiscSpell spell) {
            spell.target2Shields = new HashMap<Warrior, Double>();
    
            List<Warrior> nearWarriors = new ArrayList<Warrior>();
            Map<DWarriorType, Double> wType2Pop = new TreeMap<>();         //--兵种护盾值
    
            Map<Long, Double> player2TotalPop = new TreeMap<>();
            Map<Long, Map<DWarriorType, Double>> player2WTypePop = new TreeMap<>(); //--每个玩家
    
            for (Warrior warrior: spell.army.warriors) {
                if (warrior.config.battleRow == SoldierRow.Front.id()) {
                    Map<Long, Double> player2Count = new TreeMap<>();
                    wType2Pop.put(warrior.config.wtype, 0d);
                    for (GidPlayerData playerData : warrior.gidPlayerDatas) {
                        playerData.datas.forEach((sourceId, count) -> {
                            if (!player2Count.containsKey(sourceId)) {
                                player2Count.put(sourceId, 0d);
                            }
                            player2Count.put(sourceId, player2Count.get(sourceId) + count);
                        });
                    }
                    nearWarriors.add(warrior);
    
                    player2Count.forEach((sourceId, count) -> {
                        if (!player2WTypePop.containsKey(sourceId)) {
                            player2WTypePop.put(sourceId, new TreeMap<>());
                        }
                        if (!player2TotalPop.containsKey(sourceId)) {
                            player2TotalPop.put(sourceId, 0d);
                        }
    
                        double playerPop = count * warrior.config.population;
                        player2WTypePop.get(sourceId).put(warrior.config.wtype, playerPop);
                        player2TotalPop.put(sourceId, player2TotalPop.get(sourceId) + playerPop);
                    });
                }
            }
    
            player2WTypePop.forEach((sourceId, v) -> {
                v.forEach((wType, pop) -> {
                    double rate = pop / player2TotalPop.get(sourceId);
                    wType2Pop.put(wType, wType2Pop.get(wType) + RefreshPopulation(pop, rate)); // --这里面是人口
                });
            });
    
            for (Warrior warrior : nearWarriors) {
                double addShield = (wType2Pop.get(warrior.wtype) / warrior.config.population) * warrior.singleHp * spell.effectData;
                //--logYellow("add shield : " .. warrior.wtype .. " , " .. addShield)
                warrior.shield = addShield;
                warrior.onBuffAdd.Handle(BuffEffectGid.AddShield);
                spell.target2Shields.put(warrior, addShield);
            }
        }
        
        public void End_50397348(ArmyMiscSpell spell) {
            spell.target2Shields.forEach((v, shield) -> {
                if (v.IsFighting()) {
                    if (v.shield > 0) {
                        v.shield = v.shield - shield;
                        if (v.shield <= 0) {
                            v.shield = 0d;
                            v.onBuffRemove.Handle(BuffEffectGid.AddShield);
                        }
                    }
                }
            });
            spell.army.miscSpellsDone.put(spell.effectGid, true);
        }

        @Override
        public boolean update(ArmyMiscSpell spell) {
            if (!spell.executed) {
                spell.executed = true;
                Start_50397348(spell);
            } else {
                spell.cd = spell.cd + 1d;
                if (spell.cd >= spell.totalCD) {
                    End_50397348(spell);
                    return true;
                }
            }
            return false; //Lua没有返回的默认fasle
        }
    };

    // --50397468 战斗开始，泰坦、战机获得能量屏障，可抵挡$0生命的伤害，屏障持续10秒
    public static SpellUpdateFunction Update_50397468 = new SpellUpdateFunction() {

        public void Start_50397468(ArmyMiscSpell spell) {
            spell.target2Shields = new HashMap<Warrior, Double>();
            for (Warrior warrior : spell.army.warriors) {
                if (DWarriorType.IsTitanOrWP(warrior.wtype)) {
                    double addShield = warrior.totalHp * spell.effectData;
                    warrior.shield = addShield;
                    warrior.onBuffAdd.Handle(BuffEffectGid.AddShield);
                    spell.target2Shields.put(warrior, addShield);
                }
            }
        }

        public void End_50397468(ArmyMiscSpell spell) {
            for (Entry<Warrior, Double> entry : spell.target2Shields.entrySet()) {
                Warrior v = entry.getKey();
                double shield = entry.getValue();
                if (v.IsFighting()) {
                    if (v.shield > 0) {
                        v.shield = v.shield - shield;
                        if (v.shield <= 0) {
                            v.shield = 0;
                            v.onBuffRemove.Handle(BuffEffectGid.AddShield);
                        }
                    }
                }
            }
            spell.army.miscSpellsDone.put(spell.effectGid, true);
        }


        @Override
        public boolean update(ArmyMiscSpell spell) {
            if (!spell.executed) {
                spell.executed = true;
                Start_50397468(spell);
            } else {
                spell.cd = spell.cd + 1;
                if (spell.cd >= spell.totalCD) {
                    End_50397468(spell);
                    return true;
                }
            }
            return false;
        }
    };

    //--50397469  战前对敌军阵地进行轰炸，战斗前20s敌军全兵种攻击降低$0
    public static SpellUpdateFunction Update_50397469 = new SpellUpdateFunction() {

        @Override
        public boolean update(ArmyMiscSpell spell) {
            Army army = spell.targetArmy;
            double effectData = spell.effectData > 0 ? -spell.effectData : spell.effectData;

            spell.cd = spell.cd + 1;
            if (spell.cd >= spell.totalCD) {
                spell.army.miscSpellsDone.put(spell.effectGid, true);
                return true;
            } else {
                //--for client
                // --if not spell.executed then
                //--spell.executed = true
                //--spell.battleManager.onMiscSpell_Execute:Handle(spell)
                //--end
                // --for client end
                army.addAttackRate2Type.Update_NoTitan(effectData);
            }
            return false;
        }
    };

    // --region 50397493 熊猫投射电磁脉冲弹，战斗前20s敌军全兵种生命和防御降低 N%
    public static SpellUpdateFunction Update_50397493 = new SpellUpdateFunction() {

        public void Start_50397493(ArmyMiscSpell spell) {
            double rate = 1;
            if (spell.targetArmy.userCount > 1) {
                double n = spell.targetArmy.population / spell.army.population;
                if (n > 2 && n <= 5) {
                    rate = 0.8;
                } else if (n > 5 && n <=8){
                    rate = 0.65;
                } else if (n > 8) {
                    rate = 0.5;
                } else {
                    rate = 1;
                }
            }
            List<Integer> effectGidArray = Arrays.asList(
                    BuffEffectGid.HpUp.id(),
                    BuffEffectGid.DefenceUp.id()
            );

            final double rate1 = rate;
            TreeMap<Integer, Double> effectDataArray = new TreeMap<Integer, Double>() {
                {
                    put(BuffEffectGid.HpUp.id(), -spell.effectData * rate1);
                    put(BuffEffectGid.DefenceUp.id(), -spell.effectData * rate1);
                }
            };

            for (Warrior warrior : spell.targetArmy.warriors) {
                if (!DWarriorType.IsTitanOrWP(warrior.wtype)) {
                    warrior.buffManager.RemoveBuffMix(BattleGlobal.ArmyMiscSpell_50397493_BuffGid);
                    warrior.buffManager.AddBuffMix(BattleGlobal.ArmyMiscSpell_50397493_BuffGid, effectGidArray, effectDataArray, (int) (spell.totalCD - spell.cd), null, true);
                }
            }

            //--for client
            //--if not spell.preEffectData then
            //--spell.battleManager.onHeroSpellExecute:Handle(spell)
            //--end
            //--for client end

            spell.prePlayerCount = spell.targetArmy.userCount;
            spell.preEffectData = spell.effectData;
        }

        int check_duration_50397493 = 2 * BattleHelper.FPS;

        @Override
        public boolean update(ArmyMiscSpell spell) {
            spell.cd = spell.cd + 1;
            if (spell.cd < spell.totalCD) {
                if (spell.checkCD == null) {
                    spell.checkCD = 0;
                }
                spell.checkCD = spell.checkCD + 1;

                if (spell.checkCD >= check_duration_50397493) {
                    spell.checkCD = 0;
                    if (spell.prePlayerCount == null) {
                        spell.prePlayerCount = spell.targetArmy.userCount;
                    }
                    if (spell.prePlayerCount != spell.targetArmy.userCount) {
                        spell.executed = false;
                    }
                }

                if (spell.preEffectData == null || spell.preEffectData != spell.effectData) {
                    spell.executed = false;
                }
                if (! spell.executed) {
                    spell.executed = true;
                    Start_50397493(spell);
                }
            } else {
                spell.army.miscSpellsDone.put(spell.effectGid, true);
                return true;
            }
            return false;
        }
    };
    // --endregion

    // --region 50397497 造成伤害提高+X%
    public static SpellUpdateFunction Update_50397497 = new SpellUpdateFunction() {

        public void Start_50397497(ArmyMiscSpell spell) {
            spell.army.damageToRate = spell.army.damageToRate + spell.effectData;
        }

        @Override
        public boolean update(ArmyMiscSpell spell) {
            if (!spell.executed) {
                spell.executed = true;
                Start_50397497(spell);
            }
            return false;
        }
    };
    // --endregion

    public static Map<Integer, SpellUpdateFunction> UpdateFunctions = new TreeMap<Integer, SpellUpdateFunction>() {
        {
            put(50397440, Update_50397440);
            put(50397448, Update_50397448);
            put(50397450, Update_50397450);

            put(50462842, Update_50462842);
            put(50462844, Update_50462844);
            put(50462843, Update_50462843);

            put(50397347, Update_50397347);
            put(50397348, Update_50397348);
            
            put(50397451, Update_50397451);
            put(50397468, Update_50397468);
	        put(50397469, Update_50397469);
	        put(50397493, Update_50397493);
	        put(50397497, Update_50397497);
        }
    };

    public boolean Update() {
        SpellUpdateFunction update = UpdateFunctions.get(this.effectGid);
        if (update != null) {
            return update.update(this);
        }
        return false;
    }

    //--50397431  士兵数最多的两个兵  在普通攻击之后 有概率再攻击一次
    public void Check_AttackOneMore(Warrior warrior) {
        if (warrior == this.army.sorter.getPopArray(1) || warrior == this.army.sorter.getPopArray(2)) {
            double rate = warrior.buff_speed > 1 ? 0.25d : 0.35d;
            if (this.battleRandom.SpellRandom(rate, this)) {
                double factor = 1.6;
                if (warrior.battleRow == SoldierRow.Middle.id()) {
                    factor = 2.3;
                }
                Warrior target = warrior.army.GetAttRangeRandom(warrior, factor);
                double damage = warrior.GetDamageData(target) * this.effectData;
                /*
                --for client
                --table.insert(target.damageData, {source = warrior, damage = damage, delay = BattleHelper.FPS, spellGid = self.gid })
                --for client end
                */
                //--for server
                //table.insert(target.damageData, {source = warrior, damage = damage, delay = BattleHelper.FPS, spellGid = self.gid, attackerGidData = warrior:GetGidPlayerCopyData()})
                DamageData d = new DamageData("Check_AttackOneMore", this.battleManager.frameCount);
                d.source = warrior;
                d.damage = damage;
                d.delay = Double.valueOf(BattleHelper.FPS);
                d.spellGid = this.gid;
                d.attackerGidData = warrior.GetGidPlayerCopyData();
                target.damageData.add(d);
                //--for server end

                this.battleManager.onHeroSpellExecute.Handle(this, new Warrior[] { warrior, target });
            }
        }
    }

    //--50397449  士兵数最多的4个兵 受攻击时 有概率减伤
    public double Check_FourSubDamage(Warrior warrior) {
        double result = 0;
        if (warrior == this.army.sorter.getPopArray(1) || warrior == this.army.sorter.getPopArray(2) || warrior == this.army.sorter.getPopArray(3)
                || warrior == this.army.sorter.getPopArray(4)) {
            double rate = Rate_50397449;

            if (warrior.battleRow == SoldierRow.Front.id()) {
                double nearPopRate = this.army.sorter.row2Pop.get(SoldierRow.Front.id()) / this.army.population;
                if (nearPopRate > 0.5) {
                    if (nearPopRate <= 0.8) {
                        rate = rate * 0.8;
                    } else {
                        rate = rate * 0.6;
                    }
                }
            }

            if (this.battleRandom.SpellRandom(rate, this)) {
                result = this.effectData;

                this.battleManager.onHeroSpellExecute.Handle(this, warrior);
            }
        }
        return result;
    }

    // --50397452	士兵数最多的2个中后排 攻击时有概率
    public DamageExecute Check_50397452(Warrior warrior, Warrior target) {
        if (warrior.battleRow != SoldierRow.Middle.id() && warrior.battleRow != SoldierRow.Back.id()) {
            return null;
        }

        int index = this.army.sorter.popArray.indexOf(warrior);

        int count = 2;
        for (int i = 0; i < index; i++) {
            int row = this.army.sorter.popArray.get(i).battleRow;
            if (row == SoldierRow.Middle.id() || row == SoldierRow.Back.id()) {
                count = count - 1;
                if (count <= 0) {
                    break;
                }
            }
        }

        if (count <= 0) {
            return null;
        }

        double rate = this.army.miscSpells.containsKey(50397455) ? this.army.miscSpells.get(50397455).effectData + Rate_50397452 : Rate_50397452;

        if (warrior.wtype == DWarriorType.Moto || warrior.wtype == DWarriorType.GunMan) {
            rate = rate * 0.6;
        }

        if (this.battleRandom.SpellRandom(rate, this)) {
            final ArmyMiscSpell self = this;
            final Warrior target1 = target;

            return new DamageExecute() {
                @Override
                public void execute() {
                    Warrior target = target1;
                    List<Integer> effectGidArray = Arrays.asList(
                            BuffEffectGid.Damage.id(),
                            BuffEffectGid.DamageReduce.id(),
                            BuffEffectGid.DamagedAdd.id()
                    );

                    TreeMap<Integer, Double> effectDataArray = new TreeMap<Integer, Double>() {
                        {
                            put(BuffEffectGid.Damage.id(), self.effectData);
                            put(BuffEffectGid.DamageReduce.id(), self.army.miscSpells.containsKey(50397453) ? self.army.miscSpells.get(50397453).effectData : 0d);
                            put(BuffEffectGid.DamagedAdd.id(), self.army.miscSpells.containsKey(50397454) ? self.army.miscSpells.get(50397454).effectData : 0d);
                        }
                    };

                    target.buffManager.AddBuffMix(ArmyMiscSpell_50397452_BuffGid, effectGidArray, effectDataArray, Duration_50397452 * BattleHelper.FPS, warrior, true);
                }
            };
        }
        return null;
    }

    // --50397456	近程外兵种受伤降低，近程受伤增加
    public double Check_50397456(Warrior warrior) {
        if (warrior.army.sorter.row2Pop.getOrDefault(SoldierRow.Front.id(), 0d) > 0) {
            if (warrior.battleRow == SoldierRow.Front.id()) {
                return -this.effectData * Rate_50397456;
            } else {
                return this.effectData;
            }
        }
        return 0;
    }

    // --50397457 有护盾的目标 伤害值增加
    public double Check_50397457(Warrior warrior) {
        return (warrior.shield > 0 || warrior.overlayShield > 0) ? this.effectData : 0;
    }


    // --50462916	我方兵种攻击值额外提升
    public double Check_50462916(Warrior warrior, WarriorPBConfig config) {
        double rate = 1;
        if (warrior.wtype == DWarriorType.BioTech) {
            rate = 1.8;
        } else if (warrior.battleRow == SoldierRow.Front.id()) {
            rate = 0.5;
        } else if (warrior.battleRow == SoldierRow.Middle.id()) {
            rate = 1;
        } else if (warrior.battleRow == SoldierRow.Back.id()) {
            rate = 1.15;
        }
        BattleGlobalConfig globalConf = BattleConfigManager.GetGlobalConfig();
        double value = globalConf != null ? globalConf.attackAmountRate : 1;

        return Math.min(this.effectData * rate * config.population, config.attack * value);
    }

    // --50397458	中后排兵种攻击时，20%几率造成$0伤害
    public boolean Check_50397458(Warrior warrior) {
        if (warrior.battleRow == SoldierRow.Middle.id() || warrior.battleRow == SoldierRow.Back.id()) {
            return this.battleRandom.SpellRandom(0.18, this);
        }
        return false;
    }

    public double Execute_50397458(Warrior warrior) {
        return this.effectData;
    }

    public double Check_50462920(Warrior warrior, WarriorPBConfig config) {
        double rate = 1;
        if (warrior.wtype == DWarriorType.BioTech) {
            rate = 1.86;
        } else if (warrior.battleRow == SoldierRow.Front.id()) {
            rate = 1.36;
        } else if (warrior.battleRow == SoldierRow.Middle.id()) {
            rate = 1;
        } else if (warrior.battleRow == SoldierRow.Back.id()) {
            rate = 0.74;
        }
        BattleGlobalConfig globalConf = BattleConfigManager.GetGlobalConfig();

        double value = globalConf != null ? globalConf.attackAmountRate : 1;
        return Math.min(this.effectData * rate * config.population, config.hp * value);
    }

    // --region 50397494	单位数最高的2个兵种，攻击后有25%概率使目标陷入燃烧状态2秒，每秒30%燃烧伤害
    double Rate_50397494 = 0.3;
    int Duration_50397494 = 2;
    public DamageExecute Check_50397494(Warrior warrior, Warrior target) {
        int index = this.army.sorter.popArray.indexOf(warrior);

        if (index > 1) { //-- 单位数最多的2个兵种
            return null;
        }
        double rate = Rate_50397494;
        if (warrior.wtype == DWarriorType.Moto || warrior.wtype == DWarriorType.GunMan) {
            rate = rate * 0.6;
        }

        if (this.battleRandom.SpellRandom(rate, this)) {
//            --for client
//            --self.battleManager.onHeroSpellExecute:Handle(self, { source = warrior, target = target })
//            --for client end

            final ArmyMiscSpell self = this;
            final Warrior target1 = target;
            return new DamageExecute() {
                @Override
                public void execute() {
                    Warrior target = target1;
                    List<Integer> effectGidArray = Arrays.asList(
                            BuffEffectGid.Damage.id()
                    );

                    TreeMap<Integer, Double> effectDataArray = new TreeMap<Integer, Double>() {
                        {
                            put(BuffEffectGid.Damage.id(), self.effectData);
                        }
                    };

                    target.buffManager.AddBuffMix(BattleGlobal.ArmyMiscSpell_50397494_BuffGid, effectGidArray, effectDataArray, Duration_50397494 * BattleHelper.FPS, warrior,
                            true);
                }
            };
        }
        return null;
    }
    // --endregion

}
