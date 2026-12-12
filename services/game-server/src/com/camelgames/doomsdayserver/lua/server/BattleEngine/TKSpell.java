package com.camelgames.doomsdayserver.lua.server.BattleEngine;

import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleGlobal.TKSpellType;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.BattleConfig.TKItemConfigs;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.BattleConfigManager;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.SoldierBuffConfig.SoldierBuff;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Warrior.DamageData;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public strictfp class TKSpell {

    public abstract static strictfp class TKSpellBase {
        public Army army, targetArmy;
        public BattleManager battleManager;
        public int gid;
        public List<Integer> effects;
        public boolean started = false;
        public boolean finished = false;
        public SoldierBuff buffConfig;
        public int buffGid;
        public List<Integer> effectGids;
        public int buffLastFrame;
        public TreeMap<Integer, Double> effectValues;

        public TKSpellBase(Army army, int gid, List<Integer> effects) {
            this.army = army;
            this.targetArmy = army.targetArmy;
            this.battleManager = army.battleManager;
            this.gid = gid;
            this.effects = effects;
        }

        public void ParseBuffConfig(int buffGid) {
            this.buffConfig = BattleConfigManager.GetSoldierSkillBuffConfig(buffGid);
            this.buffGid = this.buffConfig.gid;
            this.effectGids = this.buffConfig.effectIdArray;
            this.buffLastFrame = (int) this.buffConfig.lastFrame;
            this.effectValues = new TreeMap<>();

            for (int gid : this.effectGids) {
                this.effectValues.put(gid, this.buffConfig.effectValueArray.get(gid)[0]);
            }
        }

        public abstract void Update();

        public void Finish() {

        }
    }

    public static strictfp class TK_BraveFight extends TKSpellBase {
        public double addAttackCurRate;
        public double cdValue;
        public double cd;
        public double rateChange;

        public TK_BraveFight(Army army, int gid, List<Integer> effects) {
            super(army, gid, effects);
            this.addAttackCurRate = this.effects.get(0) / 1000d;
            this.cdValue = this.effects.get(1) * BattleHelper.FPS;
            this.cd = this.cdValue;
            this.rateChange = this.effects.get(2) / 1000d;
        }

        public void OnStart() {
//            --for client
//            --self.battleManager.onTKSpellExecute:Handle(self.gid, self.army)
//            --for client end
        }

        @Override
        public void Update() {
            if (!this.started) {
                this.started = true;
                this.OnStart();
            }
            this.army.addAttackRate2Type.Update_All(this.addAttackCurRate);

            this.cd = this.cd - 1;
            if (this.cd <= 0) {
                this.cd = this.cdValue;
                this.addAttackCurRate = this.addAttackCurRate + this.rateChange;

//              -- for client
//              -- self.battleManager.onTKSpellExecute:Handle(self.gid, self.army)
//              -- for client end
            }
        }
    }

    public static strictfp class TK_DamageRebound extends TKSpellBase {
        public double cd;
        public double refDamageRate;
        public boolean executed = false;
        public TK_DamageRebound(Army army, int gid, List<Integer> effects) {
            super(army, gid, effects);

            this.cd = this.effects.get(0) * BattleHelper.FPS;
            this.refDamageRate = this.effects.get(1) / 1000d;
        }

        @Override
        public void Update() {
            if (!this.executed) {
                this.executed = true;
            }
            this.army.single_refDamageRate = this.army.single_refDamageRate + this.refDamageRate;
            this.cd = this.cd - 1;
            if (this.cd <= 0) {
                this.Finish();
            }
        }

        @Override
        public void Finish() {
            this.finished = true;
        }
    }

    public static strictfp class TK_DamageImmunity extends TKSpellBase {
        public double cd;
        public boolean executed = false;

        public TK_DamageImmunity(Army army, int gid, List<Integer> effects) {
            super(army, gid, effects);
            this.cd = this.effects.get(0) * BattleHelper.FPS;
        }

        @Override
        public void Update() {
            if (!this.executed) {
                this.battleManager.onTKSpellExecute.Handle(this.gid, this.army);
                this.executed = true;
            }
            this.army.single_damageImmunityRate = this.army.single_damageImmunityRate + 1;
            this.cd = this.cd - 1;
            if (this.cd <= 0) {
                this.Finish();
            }
        }

        @Override
        public void Finish() {
            this.finished = true;
        }
    }

    public static strictfp class TK_Mine extends TKSpellBase {
        public double killCountRate;
        public TK_Mine(Army army, int gid, List<Integer> effects) {
            super(army, gid, effects);
            this.killCountRate = this.effects.get(0) / 1000d;
        }

        public void OnStart() {
            for (Warrior target : this.targetArmy.warriors) {

                DamageData d = new DamageData("TK_Mine", this.battleManager.frameCount);
                d.damage = target.hp * this.killCountRate;
                d.delay = BattleHelper.FPS / 2d;
                d.minKillCount = 1;
                d.spellGid = this.gid;
                target.damageData.add(d);
            }
            this.battleManager.onTKSpellExecute.Handle(this.gid, this.targetArmy);
            this.finished = true;
        }

        @Override
        public void Update() {
            if (!this.started) {
                this.started = true;
                this.OnStart();
            }
        }
    }

    public static strictfp class TK_AttBloodReduce extends TKSpellBase {

        public TK_AttBloodReduce(Army army, int gid, List<Integer> effects) {
            super(army, gid, effects);
            this.army.isMirrorArmy = true;
            this.ParseBuffConfig(this.effects.get(0));
        }

        @Override
        public void Update() {
            if (!this.started) {
                this.started = true;
                this.OnStart();
            }
        }

        public void OnStart() {
            for (Warrior warrior : this.army.warriors) {
                warrior.buffManager.AddBuffMix(this.buffGid, this.effectGids, this.effectValues, this.buffLastFrame, null);
            }
        }
    }

    public static strictfp class TK_FireBomb extends TKSpellBase {
        public double cd;
        public double exeCD;
        public double killCountRate;

        public TK_FireBomb(Army army, int gid, List<Integer> effects) {
            super(army, gid, effects);
            this.exeCD = BattleHelper.FPS;
            this.cd = this.effects.get(0) * BattleHelper.FPS;
            this.killCountRate = this.effects.get(1) / 1000d;
        }

        public void OnStart() {
            this.battleManager.onTKSpellExecute.Handle(this.gid, this.targetArmy, 1);
        }

        @Override
        public void Update() {
            if (!this.started) {
                this.started = true;
                this.OnStart();
            } else {
                this.exeCD = this.exeCD - 1;
                if (this.exeCD <= 0) {
                    this.exeCD = BattleHelper.FPS;
                    for (Warrior target : this.targetArmy.warriors) {
                        DamageData d = new DamageData("TK_FireBomb", this.battleManager.frameCount);
                        d.damage = target.hp * this.killCountRate;
                        d.delay = 1d;
                        d.minKillCount = 1;
                        target.damageData.add(d);
                    }
                }

                this.cd = this.cd - 1;
                if (this.cd <= 0) {
                    this.Finish();
                }
            }
        }

        @Override
        public void Finish() {
            this.finished = true;
            this.battleManager.onTKSpellExecute.Handle(this.gid, this.targetArmy, 2);
        }
    }

    public static strictfp class TK_SuperPower extends TKSpellBase {
        public double normalAtkRate;
        public double titanAtkRate;
        public double mirrorAtkRate;

        public TK_SuperPower(Army army, int gid, List<Integer> effects) {
            super(army, gid, effects);
            this.normalAtkRate = this.effects.get(0) / 1000d;
            this.titanAtkRate = this.effects.get(1) / 1000d;
            this.mirrorAtkRate = this.effects.get(2) / 1000d;
        }

        @Override
        public void Update() {
            if (!this.started) {
                this.started = true;
                this.OnStart();
            }

            double normalRate = this.normalAtkRate;
            if (this.targetArmy.isMirrorArmy) {
                normalRate = normalRate + this.mirrorAtkRate;
            }
            this.army.addAttackRate2Type.Update_NoTitan(normalRate);
            this.army.addAttackRate2Type.Update_Titan(this.titanAtkRate);
            this.army.addAttackRate2Type.Update_WarPlane(this.titanAtkRate);
        }

        public void OnStart() {
            this.battleManager.onTKSpellExecute.Handle(this.gid, this.army);
        }
    }

    public static strictfp class TK_AttSpeedUp extends TKSpellBase {

        public TK_AttSpeedUp(Army army, int gid, List<Integer> effects) {
            super(army, gid, effects);
            this.ParseBuffConfig(this.effects.get(0));
        }

        @Override
        public void Update() {
            if (!this.started) {
                this.started = true;
                this.OnStart();
            }
        }

        public void OnStart() {
            for (Warrior warrior : this.army.warriors) {
                warrior.buffManager.AddBuffMix(this.buffGid, this.effectGids, this.effectValues, this.buffLastFrame, null);
            }
        }

    }

    public static strictfp class TK_PowerStorm extends TKSpellBase {
        public double exeCD;
        public double cd;
        public double killCountRate;
        public double extraCd;
        public double extraMax;

        public TK_PowerStorm(Army army, int gid, List<Integer> effects) {
            super(army, gid, effects);
            this.exeCD = BattleHelper.FPS;
            this.killCountRate = this.effects.get(0) / 1000d;
            this.cd = this.effects.get(1) * BattleHelper.FPS;
            this.extraCd = this.effects.get(2) * BattleHelper.FPS * this.army.stormItemCount;
            this.extraMax = this.effects.get(3) * BattleHelper.FPS;

            this.cd = this.cd + Math.min(this.extraCd, this.extraMax);
            this.targetArmy.silenceSpell = true;

//                    --for client
//                    --self.effectCd = self.cd - 2 * BattleHelper.FPS
//                    --for client end
        }

        public void OnStart() {
            this.battleManager.onTKSpellExecute.Handle(this.gid, this.targetArmy, 1);
        }

        @Override
        public void Update() {
            if (!this.started) {
                this.started = true;
                this.OnStart();
            } else {
                this.exeCD = this.exeCD - 1;
                if (this.exeCD <= 0) {
                    this.exeCD = BattleHelper.FPS;
                    for (Warrior target : this.targetArmy.warriors) {
                        DamageData d = new DamageData("TK_PowerStorm", this.battleManager.frameCount);
                        d.damage = target.hp * this.killCountRate;
                        d.delay = 1d;
                        d.minKillCount = 1;
                        d.ignoreImmunityRate = true;
                        target.damageData.add(d);
                    }
                }

                this.cd = this.cd - 1;
                if (this.cd <= 0) {
                    this.Finish();
                }

//              --for client
//              --if self.effectCd then
//                  --self.effectCd = self.effectCd - 1
//                  --if self.effectCd <= 0 then
//                      --self.battleManager.onTKSpellExecute:Handle(self.gid, self.targetArmy, 2)
//                      --self.effectCd = nil
//                  --end
//              --end
//              --for client end
            }
        }

        @Override
        public void Finish() {
            this.finished = true;
            this.targetArmy.silenceSpell = false;
            this.battleManager.onTKSpellExecute.Handle(this.gid, this.targetArmy, 3);
        }
    }

    public static strictfp class TK_DarkBuff extends TKSpellBase {
        public TK_DarkBuff(Army army, int gid, List<Integer> effects, Integer spcialValue) {
            super(army, gid, effects);
            this.ParseBuffConfig(this.effects.get(0));
            for (int gid1 : this.effectValues.keySet()) {
                this.effectValues.put(gid1, spcialValue / 1000d);
            }
        }

        @Override
        public void Update() {
            if (!this.started) {
                this.started = true;
                this.OnStart();
            }
        }

        public void OnStart() {
            for (Warrior warrior : this.army.warriors) {
                warrior.buffManager.AddBuffMix(this.buffGid, this.effectGids, this.effectValues, this.buffLastFrame, null);
            }
        }
    }

    public static TreeMap<Integer, Boolean> TKTechSpells = new TreeMap<Integer, Boolean>() {
        {
            put(TKSpellType.Attack_ForDef.id(), true);
            put(TKSpellType.FullUp_ForDef.id(), true);
            put(TKSpellType.Inherit_ForDef.id(), true);
            put(TKSpellType.GroupAdd_ForDef.id(), true);
            put(TKSpellType.Attack_ForAtt.id(), true);
            put(TKSpellType.FullUp_ForAtt.id(), true);
        }
    };

//    local Gid2TKSpell = {
//            [TKSpellType.AttackAllTime] = TK_BraveFight,
//    [TKSpellType.DamageRebound] = TK_DamageRebound,
//            [TKSpellType.DamageImmunity] = TK_DamageImmunity,
//            [TKSpellType.FireBomb] = TK_FireBomb,
//            [TKSpellType.SuperPower] = TK_SuperPower,
//            [TKSpellType.AttBloodReduce] = TK_AttBloodReduce,
//            [TKSpellType.AttSpeedUp] = TK_AttSpeedUp,
//            [TKSpellType.PowerStorm] = TK_PowerStorm,
//  }

    public static TreeMap<Integer, Boolean> Gid2Extra = new TreeMap<Integer, Boolean>() {
        {
            put(TKSpellType.Inherit_ForDef.id(), true);
            put(TKSpellType.GroupAdd_ForDef.id(), true);
        }
    };

    public static List<TKSpellBase> CreateTKSpells(List<Integer> gidArray, long sourceId, Army army, TKItemConfigs spellConfigs, int spcialValue) {
        List<TKSpellBase> result = new ArrayList<>();
        BattleManager battleManager = army.battleManager;
        for (int gid : gidArray) {
            List<Integer> effects = spellConfigs.GetItemConfig(gid).effects;
            if (TKTechSpells.containsKey(gid)) {
                Map<Integer, Integer> userTech = battleManager.user2Techs.get(sourceId);
                for (int i = 0; i < effects.size(); i += 2) {
                    int techGid = effects.get(i);
                    int techValue = effects.get(i + 1);
                    if (!userTech.containsKey(techGid)) {
                        userTech.put(techGid, 0);
                    }
                    userTech.put(techGid, userTech.get(techGid) + techValue);
                }
                if (Gid2Extra.containsKey(gid)) {
                    List<Integer> effects1 = spellConfigs.GetItemConfig(gid).effects1;
                    for (int i = 0; i < effects1.size(); i += 2) {
                        int techGid = effects1.get(i);
                        int techValue = effects1.get(i + 1);
                        if (!userTech.containsKey(techGid)) {
                            userTech.put(techGid, 0);
                        }
                        int rate = 1;
                        if (gid == TKSpellType.Inherit_ForDef.id()) {
                            rate = army.inheritCount;
                        } else if (gid == TKSpellType.GroupAdd_ForDef.id()) {
                            rate = army.focusCount;
                        }
                        userTech.put(techGid, userTech.get(techGid) + techValue * rate);
                    }
                }

                battleManager.onTKSpellExecute.Handle(gid, army);
            } else{
                if (gid == TKSpellType.AttackAllTime.id()) {
                    result.add(new TK_BraveFight(army, gid, effects));
                } else if (gid == TKSpellType.DamageRebound.id()) {
                    result.add(new TK_DamageRebound(army, gid, effects));
                } else if (gid == TKSpellType.DamageImmunity.id()) {
                    result.add(new TK_DamageImmunity(army, gid, effects));
                } else if (gid == TKSpellType.Mine.id()) {
                    result.add(new TK_Mine(army, gid, effects));
                } else if (gid == TKSpellType.FireBomb.id()) {
                    result.add(new TK_FireBomb(army, gid, effects));
                } else if (gid == TKSpellType.SuperPower.id()) {
                    result.add(new TK_SuperPower(army, gid, effects));
                } else if (gid == TKSpellType.AttBloodReduce.id()) {
                    result.add(new TK_AttBloodReduce(army, gid, effects));
                } else if (gid == TKSpellType.AttSpeedUp.id()) {
                    result.add(new TK_AttSpeedUp(army, gid, effects));
                } else if (gid == TKSpellType.PowerStorm.id()) {
                    result.add(new TK_PowerStorm(army, gid, effects));
                } else if (gid == TKSpellType.DarkBuff.id()) {
                    result.add(new TK_DarkBuff(army, gid, effects, spcialValue));
                }
            }
        }
        return result;
    }

}



