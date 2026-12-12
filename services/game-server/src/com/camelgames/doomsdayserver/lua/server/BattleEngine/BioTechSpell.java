package com.camelgames.doomsdayserver.lua.server.BattleEngine;

import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleGlobal.BuffEffectGid;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleGlobal.SoldierRow;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.BattleConfig.BioTechSpellConfig;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.BattleConfigManager;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Warrior.DamageData;

import java.util.Arrays;
import java.util.List;
import java.util.TreeMap;

public strictfp abstract class BioTechSpell {
    public Warrior warrior;
    public Army army;
    public Army targetArmy;
    public BattleManager battleManager;
    public double effectData;
    public BattleRandom battleRandom;
    public int spellGid;
    public BioTechSpellConfig config;
    public double cd;
    public int buffGid;
    public List<Integer> effectGids;
    public TreeMap<Integer, Double> effectValues;
    public Warrior target;

    public BioTechSpell(Warrior warrior) {
        this.warrior = warrior;
        this.army = warrior.army;
        this.targetArmy = this.army.targetArmy;
        this.battleManager = this.army.battleManager;
        this.effectData = 0;
        this.battleRandom = this.battleManager.battleRandom;
    }

    public void AddEffectData(double addEffectData, double addRate) {
        this.effectData = this.effectData * (1 - addRate) + addEffectData * addRate;
    }

    public abstract void Update();

    public static class BioTechSpell_Charge extends BioTechSpell {
        public boolean executed;

        public BioTechSpell_Charge(Warrior warrior) {
            super(warrior);
            
            this.spellGid = BattleGlobal.BioSpellGid_Charge;
            this.config = BattleConfigManager.GetBioTechSpellConfig(this.spellGid);
            this.buffGid = BattleGlobal.BioSpellCharge_BuffGid;
            this.effectGids = Arrays.asList(BuffEffectGid.AttackUp_Bio.id());
            this.effectValues = new TreeMap<>();
            this.effectValues.put(BuffEffectGid.AttackUp_Bio.id(), 0d);
            this.cd = this.config.effectValues.get(0) * BattleHelper.FPS; //Lua下标从1开始
        }

        @Override
        public void Update() {
            if (!this.executed) {
                if (!this.warrior.buff_banSkill) {
                    this.warrior.buffManager.AddBuffMix(BattleGlobal.BioSpellCharge_BuffGid, this.effectGids, this.effectValues, (int) this.cd, this.warrior);
                    this.warrior.onBioSpellAction.Handle(this.spellGid, true);
                }
                this.executed = true;
            } else if (this.cd > 0) {
                this.cd = this.cd - 1;
                if (this.cd <= 0) {
                    this.warrior.onBioSpellAction.Handle(this.spellGid, false);
                }
            }
        }
        
        @Override
        public void AddEffectData(double addEffectData, double addRate) {
            this.effectValues.put(BuffEffectGid.AttackUp_Bio.id(), this.effectValues.get(BuffEffectGid.AttackUp_Bio.id()) * (1 - addRate) + addEffectData * addRate * 0.25);
        }
    }

    public static class BioTechSpell_PowerAttack extends BioTechSpell {
        public double fireCD;
        public boolean launched;
        public BioTechSpell_PowerAttack(Warrior warrior) {
            super(warrior);
            
            this.spellGid = BattleGlobal.BioSpellGid_PowerAttack;
            this.config = BattleConfigManager.GetBioTechSpellConfig(this.spellGid);
            this.fireCD = this.config.effectValues.get(0) * BattleHelper.FPS; //Lua下标从1开始
            this.cd = this.fireCD;
            this.launched = false;

        }

        @Override
        public void Update() {
            this.cd = this.cd - 1;
            if (this.cd <= BattleHelper.FPS) {
                if (!this.launched) {
                    this.launched = true;
                    this.warrior.onBioSpellAction.Handle(this.spellGid, new OnBioSpellActionTempData(true));
                }
            }
            if (this.cd <= 0) {
                this.cd = this.fireCD;
                if (!this.warrior.buff_banSkill) {
                    this.Execute();
                }
                this.launched = false;
            }
        }

        private TreeMap<Integer, Integer> rowWeight = new TreeMap<Integer, Integer>() {
            {
                put(SoldierRow.Back.id(), 3);
                put(SoldierRow.End.id(), 2);
                put(SoldierRow.Tail.id(), 1);
                put(SoldierRow.Top.id(), 0);
                put(SoldierRow.Front.id(), 0);
                put(SoldierRow.Middle.id(), 0);
            }
        };

        public void Execute() {
            Warrior target = null;
            int targetCount = this.targetArmy.warriors.size();
            int curWeight = -1;
            for (Warrior warrior: this.targetArmy.warriors) {
                int weight = rowWeight.get(warrior.config.battleRow);
                if (curWeight < weight) {
                    curWeight = weight;
                    target = warrior;
                }
            }
            if (target != null) {
                double distance =  Math.abs(this.warrior.x - target.x) + Math.abs(this.warrior.y - target.y);
                double attackDelayTime = distance / (2d * this.warrior.config.weaponSpeed);
                /*
                local armorSkillBuff = self.warrior.armorSkillExtra and self.warrior.armorSkillExtra.value or 0
                local dmg = self.warrior:GetDamageData(target) * (self.effectData + armorSkillBuff / 1000)
                table.insert(target.damageData, {damage = dmg, delay = attackDelayTime * BattleHelper.FPS, source = self.warrior, attackerGidData = self.warrior:GetGidPlayerCopyData()})
                */

                double armorSkillBuff = this.warrior.armorSkillExtra != null ? this.warrior.armorSkillExtra.value : 0d;
                double dmg = this.warrior.GetDamageData(target) * (this.effectData + armorSkillBuff / 1000);
                DamageData d = new DamageData("BioTechSpell_PowerAttack", this.warrior.battleManager.frameCount);
                d.damage = dmg;
                d.delay = attackDelayTime * BattleHelper.FPS;
                d.source = this.warrior;
                d.attackerGidData = this.warrior.GetGidPlayerCopyData();
                target.damageData.add(d);
                this.warrior.onBioSpellAction.Handle(this.spellGid, new OnBioSpellActionTempData(target, attackDelayTime));
            }
        }
    }
    
    public static class BioTechSpell_ReduceTitanAttack extends BioTechSpell {
        public double fireCD;
        public int state;
        
        public BioTechSpell_ReduceTitanAttack(Warrior warrior) {
            super(warrior);
            
            this.spellGid = BattleGlobal.BioSpellGid_ReduceTitanAttack;
            this.effectGids = Arrays.asList(BuffEffectGid.DamageReduce_Titan.id());
            this.effectValues = new TreeMap<>();
            this.effectValues.put(BuffEffectGid.DamageReduce_Titan.id(), 0d);
            this.config = BattleConfigManager.GetBioTechSpellConfig(this.spellGid);
            this.fireCD = Math.floor(this.config.effectValues.get(0) * BattleHelper.FPS);
            this.buffGid = BattleGlobal.BioSpellReduceTitanAttack_BuffGid;
            this.state = 1;
            this.cd = 5 * BattleHelper.FPS;
        }
        
        @Override
        public void Update() {
            if (this.state == 1) {
                this.Update_Prepare();
            } else if (this.state == 2) {
                this.Update_Attack();
            }
        }
        
        public void ToPrepare() {
            this.state = 1;
            this.cd = this.fireCD;
        }
        

        public void Update_Prepare() {
            this.cd = this.cd - 1;
            if (this.cd <= 0) {
                this.target = this.GetTarget();
                if (this.target != null) {
                    this.ToAttack();
                } else {
                    this.ToPrepare();
                }
            }
        }
        

        public void ToAttack() {
            this.state = 2;
            double distance = Math.abs(this.warrior.x - this.target.x) + Math.abs(this.warrior.y - this.target.y);
            this.cd = Math.floor(distance / (2 * this.warrior.config.weaponSpeed) * BattleHelper.FPS);
            this.warrior.onBioSpellAction.Handle(this.spellGid, new OnBioSpellActionTempData(this.target, true));
        }
        

        public void Update_Attack() {
            this.cd = this.cd - 1;
            if (this.cd <= 0) {
                this.cd = 0;
                if (!this.warrior.buff_banSkill) {
                    this.target.buffManager.AddBuffMix(this.buffGid, this.effectGids, this.effectValues, 6 * BattleHelper.FPS, this.warrior);
                    this.warrior.onBioSpellAction.Handle(this.spellGid, new OnBioSpellActionTempData(this.target, true));
                }
                this.ToPrepare();
            }
        }
        
        @Override
        public void AddEffectData(double addEffectData, double addRate) {
            this.effectValues.put(BuffEffectGid.DamageReduce_Titan.id(), this.effectValues.get(BuffEffectGid.DamageReduce_Titan.id()) * (1 - addRate) + addEffectData * addRate);
        }

        int[] TitanTypes = new int[] {20, 21};
        public Warrior GetTarget() {
            int randomIndex = this.battleRandom.RandomInt(TitanTypes.length);
            int titanType = TitanTypes[randomIndex - 1];
            Warrior titan = this.targetArmy.type2Titan.get(titanType);
            if (titan == null) {
                randomIndex = TitanTypes.length + 1 - randomIndex;
                titanType = TitanTypes[randomIndex - 1];
                titan = this.targetArmy.type2Titan.get(titanType);
            }
            return titan;
        }
    }
    
    /**
     * 为了保证编译过临时弄的东西，估计这个回调服务器不需要使用
     * 
     * @author ocean
     *
     */
    public static class OnBioSpellActionTempData {
        public Warrior target;
        double delay;
        boolean launched;

        public OnBioSpellActionTempData(Warrior target, double attackDelayTime) {
            this.target = target;
            this.delay = attackDelayTime;
        }

        public OnBioSpellActionTempData(boolean launched) {
            this.launched = launched;
        }
        
        public OnBioSpellActionTempData(Warrior target, boolean launched) {
            this.target = target;
            this.launched = launched;
        }
    }

    public static BioTechSpell CreateSpell(int gid, Warrior warrior) {
        if (gid == BattleGlobal.BioSpellGid_Charge) {
            return new BioTechSpell_Charge(warrior);
        } else if (gid == BattleGlobal.BioSpellGid_PowerAttack) {
            return new BioTechSpell_PowerAttack(warrior);
        } else if (gid == BattleGlobal.BioSpellGid_ReduceTitanAttack) {
            return new BioTechSpell_ReduceTitanAttack(warrior);
        } else {
            throw new RuntimeException();
        }
    }

}
