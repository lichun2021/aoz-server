package com.camelgames.doomsdayserver.lua.server.BattleEngine.Titan;

import com.camelgames.doomsdayserver.lua.server.BattleEngine.Army;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Army.OnWarriorChangeHandle;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Army.TitanUserAttack;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleGlobal.DWarriorType;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleGlobal.DamageType;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleGlobal.SoldierRow;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleGlobal.TitanSpellType;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.BattleConfigManager;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Warrior;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Warrior.DamageData;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Warrior.DamageData.KillExecute;

import java.util.ArrayList;
import java.util.List;
import java.util.Map.Entry;
import java.util.TreeMap;

public class TitanSpell_Equip extends TitanSpell {

    public TitanSpell_Equip(int gid, Warrior warrior) {
        super(gid, warrior);
        this.levelConfigs = BattleConfigManager.GetTitanEquipSpellConfigByGid(this.gid).configs;
    }
    
    public boolean HasFrontSoldier(List<Warrior> warriors) {
        boolean hasSoldier = false;
        if (warriors != null) {
            for (Warrior warrior : warriors) {
                if (warrior.battleRow == SoldierRow.Front.id() && warrior.IsFighting()) {
                    hasSoldier = true;
                    break;
                }
            }
        }
        return hasSoldier;
    }
    
    public double GetPlusRate() {
        throw new RuntimeException("unsupport method!gid=" + this.gid);
    }
    
    public void AddBuffExtra() {
        throw new RuntimeException("unsupport method!gid=" + this.gid);
    }
    
    public void AddBuff(Warrior warrior) {
        throw new RuntimeException("unsupport method!gid=" + this.gid);
    }
    
    public void AddBuff() {
        throw new RuntimeException("unsupport method!gid=" + this.gid);
    }
    
    public static class TitanSpell_EmpressFrontBlood_Equip extends TitanSpell_Equip {
        public TitanSpell_EmpressFrontBlood_Equip(int gid, Warrior warrior) {
            super(gid, warrior);
            this.ParseBuffConfig(this.levelConfigs.get(0).effects.get(0));
            this.ParseCastData();
        }
        
        @Override
        public boolean Execute() {
            for (Warrior warrior : this.army.warriors) {
                if (warrior.battleRow == SoldierRow.Front.id()) {
                    warrior.buffManager.AddBuffMix(this.buffGid, this.effectGids, this.effectValues, this.buffLastFrame, this.warrior);
                }
            }
            return true;
        }
        
        @Override
        public void Update() {
            this.Update_Cast();
        }
        
        public void RemoveBuff(Warrior warrior) {
            warrior.buffManager.RemoveBuffMix(this.buffGid);
        }
    }
    
    public static class TitanSpell_EmpressSubDamage_Equip extends TitanSpell_Equip {
        public OnWarriorChangeHandle onWarriorChangeHandle;
        public double subDamageRate;
        
        public TitanSpell_EmpressSubDamage_Equip(int gid, Warrior warrior) {
            super(gid, warrior);
    
            this.subDamageRate = 0;
            TitanSpell_EmpressSubDamage_Equip instance = this;
            this.onWarriorChangeHandle = this.army.AddWarriorHandles(new OnWarriorChangeHandle() {

                @Override
                public void execute(Warrior warrior) {
                    instance.SetSubDamageRate(false);
                }
                
            });
        }

        @Override
        public void RefreshByTitanCount() {
            this.subDamageRate = 0;
            TreeMap<DWarriorType, TreeMap<Long, TitanUserAttack>> titan2Attacks = this.army.GetTitanAttackRateData(this.player2Levels);
            for (Entry<Long, Integer> entrySet : this.player2Levels.entrySet()) {
                long userId = entrySet.getKey();
                int level = entrySet.getValue();
                double rate = titan2Attacks.get(this.warriorConfig.wtype).get(userId).rate;
                double data = (this.levelConfigs.get(level).effects.get(0) / 1000d) * this.player2Rates.get(userId);
                this.subDamageRate = this.subDamageRate + rate * data;
            }
        }

        public double SetSubDamageRate(boolean clear) {
            if (this.HasFrontSoldier(this.army.warriors) && !clear) {
                this.SetSubDamageRateNoFront(this.army, this.subDamageRate);
            } else {
                this.SetSubDamageRateNoFront(this.army, 0);
            }
            return 0;
        }

        public void SetSubDamageRateNoFront(Army army, double value) {
            for (Warrior warrior : army.warriors) {
                if (warrior.battleRow == SoldierRow.Front.id()) {
                    army.subDamageRate2Warrior.put(warrior.wtype.id(), 0d);
                } else {
                    army.subDamageRate2Warrior.put(warrior.wtype.id(), value);
                }
            }
        }

        @Override
        public void Clear() {
            this.SetSubDamageRate(true);
            if (this.onWarriorChangeHandle != null) {
                this.army.RemoveWarriorHandles(this.onWarriorChangeHandle);
            }
        }
    }
    
    public static class TitanSpell_EmpressAddTail_Equip extends TitanSpell_Equip {
        
        public TitanSpell_EmpressAddTail_Equip(int gid, Warrior warrior) {
            super(gid, warrior);
            this.damageRate = 0d;
            this.targetSpell = this.warrior.titanSpells.get(TitanSpellType.Empress_Tail.id());
            if (this.targetSpell != null) {
                this.targetSpell.equipSpell = this;
            }
        }
        
        @Override
        public void RefreshByTitanCount() {
            this.damageRate = 0d;
            TreeMap<DWarriorType, TreeMap<Long, TitanUserAttack>> titan2Attacks = this.army.GetTitanAttackRateData(this.player2Levels);
            for (Entry<Long, Integer> entrySet : this.player2Levels.entrySet()) {
                long userId = entrySet.getKey();
                int level = entrySet.getValue();
                double rate = titan2Attacks.get(this.warriorConfig.wtype).get(userId).rate;
                double data = (this.levelConfigs.get(level).effects.get(1) / 1000d) * this.player2Rates.get(userId);
                this.damageRate = this.damageRate + rate * data;
            }
        }

        @Override
        public double GetPlusRate() {
            if (this.HasFrontSoldier(this.army.warriors)) {
                return this.damageRate;
            }
            return 0;
        }
    }
    
    public static class TitanSpell_BisonRuinLightingEquip extends TitanSpell_Equip {
        public int targetCount;
        public Integer waitFrame;
        public List<TitanSpell_BisonRuinLightingEquip_ExecuteFunc> executeFunc;
        public int hasFightedCount;
        public int killedCount;
        
        public static interface TitanSpell_BisonRuinLightingEquip_ExecuteFunc {
            void execute();
        }
        
        public TitanSpell_BisonRuinLightingEquip(int gid, Warrior warrior) {
            super(gid, warrior);
            this.damageRate = 0;
            this.targetCount = 0;
            this.ParseCastData();
        }
        
        @Override
        public void RefreshByTitanCount() {
            this.damageRate = 0;
            this.targetCount = 0;
            TreeMap<DWarriorType, TreeMap<Long, TitanUserAttack>> titan2Attacks = this.army.GetTitanAttackRateData(this.player2Levels);
            for (Entry<Long, Integer> entrySet : this.player2Levels.entrySet()) {
                long userId = entrySet.getKey();
                int level = entrySet.getValue();
                double rate = titan2Attacks.get(this.warriorConfig.wtype).get(userId).rate;
                double data = (this.levelConfigs.get(level).effects.get(0) * 
                        this.levelConfigs.get(level).effects.get(1) / 1000d) * this.player2Rates.get(userId);
                this.damageRate = this.damageRate + rate * data;
                if (this.targetCount < this.levelConfigs.get(level).effects.get(1)) {
                    this.targetCount = this.levelConfigs.get(level).effects.get(1);
                }                        
            }
        }
        
        @Override
        public boolean Execute() {
            if (this.damageRate <= 0 || this.targetCount <= 0) {
                return false;
            }

            List<Warrior> sortTargets = this.targetArmy.sorter.hpArray;
            int maxTargetCount = Math.min(this.targetCount, sortTargets.size());
            double realRate = maxTargetCount > 0 ? this.damageRate / maxTargetCount : this.damageRate;

            this.waitFrame = 1;
            this.executeFunc = new ArrayList<>();
            this.targetCount = maxTargetCount;  //--攻击目标数量
            this.hasFightedCount = 0;    //--已经产生伤害的数量
            this.killedCount = 0;    //--已经击杀数量
            
            TitanSpell_BisonRuinLightingEquip instance = this;
            
            for (int i = 0; i < maxTargetCount; i++) {
                final Warrior target1 = sortTargets.get(i);
                TitanSpell_BisonRuinLightingEquip_ExecuteFunc func = new TitanSpell_BisonRuinLightingEquip_ExecuteFunc() {
                    @Override
                    public void execute() {
                        Warrior target = target1;
                        if (target.hp <= 0) {
                            instance.CountDieWarrior(false);
                        } else {
                            DamageData d = new DamageData("TitanSpell_BisonRuinLightingEquip", target.battleManager.frameCount);
                            d.damage = instance.warrior.GetDamageData(target) * realRate;
                            d.delay = 1d;
                            d.killExecute = new KillExecute() {

                                @Override
                                public void execute(Warrior dieWarrior) {
                                    if (dieWarrior != null) {
                                        if (instance != null && instance.damageRate > 0 && instance.equipSpell != null) {
                                            instance.equipSpell.AddBuffExtra();
                                        }
                                    }
                                    instance.CountDieWarrior(dieWarrior != null);
                                }
                            };
                            d.type = DamageType.TitanLaser;
                            target.ReceiveDamage(instance.warrior, d);
                        }
                        if (instance.equipSpell2 != null) {
                            instance.equipSpell2.AddBuff(target);
                        }
                    }
                };
                this.executeFunc.add(func);
//              --for client
//              --self.battleManager.onTitanSpell_Launch:Handle(self, {source = i ==1 and self.warrior or sortTargets[i-1], target = target})
//              --for client end
            }

            if (this.equipSpell != null) {
                this.equipSpell.AddBuff();
            }

            return true;
        }
        
        @Override
        public void Update() {
            if (this.waitFrame != null) {
                this.waitFrame = this.waitFrame - 1;
                if (this.waitFrame == 0) {
                    if (this.executeFunc.size() > 0) {
                        TitanSpell_BisonRuinLightingEquip_ExecuteFunc func = this.executeFunc.remove(0);
                        if (func != null) {
                            func.execute();
                        }
                    }
                    if (this.executeFunc.size() == 0) {
                        this.waitFrame = null;
                    } else {
                        this.waitFrame = 10;
                    }
                }
            }
            this.Update_Cast();
        }
        
        public void CountDieWarrior(boolean isDie) {
            if (this.equipSpell != null) {
                if (isDie) {
                    this.killedCount = this.killedCount + 1;
                }
                this.hasFightedCount = this.hasFightedCount + 1;
                if (this.killedCount > 0 && this.hasFightedCount >= this.targetCount) {
//                        --for client
//                        --self.battleManager.onTitanSpell_Launch:Handle(self.equipSpell)
//                        --for client end
                }
            }
        }
        
        @Override
        public void Clear() {
            // --self:CountDieWarrior()
        }
    }
    
    public static class TitanSpell_BisonThorEquip extends TitanSpell_Equip {

        public TitanSpell_BisonThorEquip(int gid, Warrior warrior) {
            super(gid, warrior);
            this.ParseBuffConfig(this.levelConfigs.get(0).effects.get(0));
            this.ParseBuffConfig2(this.levelConfigs.get(0).effects.get(1));
            this.targetSpell = this.warrior.titanSpells.get(TitanSpellType.Bison_RuinLighting_Equip.id());
            if (this.targetSpell != null) {
                this.targetSpell.equipSpell = this;
            }
        }
        
        @Override
        public void AddBuff() {
            for (Warrior warrior : this.army.warriors) {
                warrior.buffManager.AddBuffMix(this.buffGid, this.effectGids, this.effectValues, this.buffLastFrame, this.warrior);
            }
        }
        
        @Override
        public void AddBuffExtra() {
            for (Warrior warrior : this.army.warriors) {
                warrior.buffManager.AddBuffMix(this.buffGid2, this.effectGids2, this.effectValues2, this.buffLastFrame2, this.warrior);
            }
        }
        
    }
    
    public static class TitanSpell_BisonPowerReduceEquip extends TitanSpell_Equip {

        public TitanSpell_BisonPowerReduceEquip(int gid, Warrior warrior) {
            super(gid, warrior);
            this.ParseBuffConfig(this.levelConfigs.get(0).effects.get(0));
            
            this.targetSpell = this.warrior.titanSpells.get(TitanSpellType.Bison_RuinLighting_Equip.id());
            if (this.targetSpell != null) {
                this.targetSpell.equipSpell2 = this;
            }
        }
        
        @Override
        public void AddBuff(Warrior warrior) {
            warrior.buffManager.AddBuffMix(this.buffGid, this.effectGids, this.effectValues, this.buffLastFrame, this.warrior);

//            --for client
//            --self.battleManager.onTitanSpell_Launch:Handle(self, warrior)
//            --for client end
        }
        
    }
}
