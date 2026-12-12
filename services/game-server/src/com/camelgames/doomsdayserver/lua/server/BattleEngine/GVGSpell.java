package com.camelgames.doomsdayserver.lua.server.BattleEngine;

import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleGlobal.BuffEffectGid;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleGlobal.GVGSpellType;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.BattleConfig.GVGItemConfigs;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.BattleConfigManager;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.SoldierBuffConfig.SoldierBuff;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Warrior.DamageData;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public strictfp class GVGSpell {
    public abstract static strictfp class GVGSpellBase {
        public Army army, targetArmy;
        public BattleManager battleManager;
        public int gid;
        public List<Integer> effects;
        public boolean started;
        public boolean finished = false;
        public SoldierBuff buffConfig;
        public int buffGid;
        public List<Integer> effectGids;
        public int buffLastFrame;
        public TreeMap<Integer, Double> effectValues;

        public GVGSpellBase(Army army, int gid, List<Integer> effects) {
            
            this.army = army;
            this.targetArmy = army.targetArmy;
            this.battleManager = army.battleManager;
            this.gid = gid;
            this.effects = effects;

            this.started = false;
        }

        // buff spell
        public void ParseBuffConfig(int buffGid) {
            this.buffConfig = BattleConfigManager.GetSoldierSkillBuffConfig(buffGid);
            this.buffGid = this.buffConfig.gid;
            this.effectGids = this.buffConfig.effectIdArray;
            this.buffLastFrame = (int) this.buffConfig.lastFrame;
            this.effectValues = new TreeMap<>();
            for (int gid : this.effectGids) {
                this.effectValues.put(gid, this.buffConfig.effectValueArray.get(gid)[0]); //Lua下标从1开始
            }
        }

        public abstract void Update();

        public void Finish() {

        }

        public void OnStart() {

        }
    }

    public static strictfp class GVG_DamageRebound extends GVGSpellBase {
        public double cd;
        public double refDamageRate;
        public boolean executed = false;

        public GVG_DamageRebound(Army army, int gid, List<Integer> effects) {
            super(army,  gid, effects);
    
            this.cd = this.effects.get(0) * BattleHelper.FPS; //Lua下标从1开始
            this.refDamageRate = this.effects.get(1) / 1000d; //Lua下标从1开始
        }
        
        @Override
        public void Update() {
            if (!this.executed) {
                this.battleManager.onGVGSpellExecute.Handle(this.gid, this.army);
                this.executed = true;
            }
            this.army.single_refDamageRate = this.army.single_refDamageRate + this.refDamageRate;
            this.cd = this.cd - 1d;
            if (this.cd <= 0) {
                this.Finish();
            }
        }
    
        @Override
        public void Finish() {
            this.finished = true;
        }
    }

    public static strictfp class GVG_Mine extends GVGSpellBase {
        public double killCountRate;
        public GVG_Mine(Army army, int gid, List<Integer> effects) {
            super(army,  gid, effects);
    
            this.killCountRate = this.effects.get(0) / 1000d; //Lua下标从1开始
        }

        @Override
        public void OnStart() {
            for (Warrior target:this.targetArmy.warriors) {
                //{damage = target.hp * self.killCountRate, delay = BattleHelper.FPS / 2, spellGid = self.gid,, minKillCount = 1  }
                DamageData d = new DamageData("GVG_Mine.OnStart", this.battleManager.frameCount);
                d.damage = target.hp * this.killCountRate;
                d.delay = BattleHelper.FPS / 2d;
                d.spellGid = this.gid;
                d.minKillCount = 1;
                target.damageData.add(d);
            }
            this.battleManager.onGVGSpellExecute.Handle(this.gid, this.targetArmy);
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
    
    public static strictfp class GVG_OneLastEffect extends GVGSpellBase {
        public double cd;
        public double damageRate1;
        public double damageRate2;
        public int state;
        public GVG_OneLastEffect(Army army, int gid, List<Integer> effects) {
            super(army,  gid, effects);

            this.cd = this.effects.get(0) * BattleHelper.FPS; //Lua下标从1开始
            this.damageRate1 = this.effects.get(1) / 1000d; //Lua下标从1开始
            this.damageRate2 = this.effects.get(2) / 1000d; //Lua下标从1开始
            this.state = 0;
        }

        @Override
        public void Update() {
            if (this.state == 0) {
                this.state = 1;
                this.battleManager.onGVGSpellExecute.Handle(this.gid, this.army, 1);
            } else if (this.state == 1) {
                this.cd = this.cd - 1;
                if (this.cd <= 0) {
                    this.state = 2;
                    this.battleManager.onGVGSpellExecute.Handle(this.gid, this.army, 2);
                }
            }

            this.army.single_addDamageRate = this.army.single_addDamageRate + (this.state == 2 ? this.damageRate2 : this.damageRate1);
        }
    }
    
    public static strictfp class GVG_SuperShield extends GVGSpellBase {    

        public double shieldRate;
        public int cd;
        public double refDamageRate;
        public GVG_SuperShield(Army army, int gid, List<Integer> effects) {
            super(army,  gid, effects);

            this.shieldRate = this.effects.get(0) / 1000d; //Lua下标从1开始
            this.cd = this.effects.get(1) * BattleHelper.FPS;
            this.refDamageRate = this.effects.get(2) / 1000d;
        }

        @Override
        public void OnStart() {
            for (Warrior warrior : this.army.warriors) {
                warrior.shield = warrior.shield + warrior.hp * this.shieldRate;
                warrior.onBuffAdd.Handle(BuffEffectGid.AddShield);
            }
            this.battleManager.onGVGSpellExecute.Handle(this.gid, this.army);
        }

        @Override
        public void Update() {
            if (!this.started) {
                this.started = true;
                this.OnStart();
            } else {
                this.army.single_refDamageRate = this.army.single_refDamageRate + this.refDamageRate;
                this.cd = this.cd - 1;
                if (this.cd <= 0) {
                    this.Finish();
                }
            }
        }

        @Override
        public void Finish() {
            this.finished = true;
        }
    }

    public static strictfp class GVG_GasBomb extends GVGSpellBase {
        public double cd;
        public double killCountRate;
        public int exeCD;

        public GVG_GasBomb(Army army, int gid, List<Integer> effects) {
            super(army, gid, effects);

            this.cd = this.effects.get(0) * BattleHelper.FPS; //Lua下标从1开始
            this.killCountRate = this.effects.get(1) / 1000d; //Lua下标从1开始
            this.exeCD = BattleHelper.FPS;
        }

        @Override
        public void OnStart() {
            this.battleManager.onGVGSpellExecute.Handle(this.gid, this.targetArmy, 1);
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
                    for (Warrior target:this.targetArmy.warriors) {
                        //{damage = target.hp * this.killCountRate, delay = 1, , minKillCount = 1}
                        DamageData d = new DamageData("GVG_GasBomb.Update", this.battleManager.frameCount);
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
            this.battleManager.onGVGSpellExecute.Handle(this.gid, this.targetArmy, 2);
        }
    }
    
    public static strictfp class GVG_FrozenEnemy extends GVGSpellBase {
        public int cd;
        public GVG_FrozenEnemy(Army army, int gid, List<Integer> effects) {
            super(army,  gid, effects);

            this.cd = this.effects.get(0) * BattleHelper.FPS; //Lua下标从1开始
        }

        @Override
        public void OnStart() {
            for (Warrior warrior:this.targetArmy.warriors) {
                warrior.frozenEnemy = true;
                warrior.StartFaint(this.cd);
            }
            this.battleManager.onGVGSpellExecute.Handle(this.gid, this.targetArmy, 1);
        }

        @Override
        public void Update() {
            if (!this.started) {
                this.started = true;
                this.OnStart();
            } else {
                this.cd = this.cd - 1;
                if (this.cd <= 0) {
                    this.Finish();
                }
            }
        }

        @Override
        public void Finish() {
            this.battleManager.onGVGSpellExecute.Handle(this.gid, this.targetArmy, 2);
            this.finished = true;
        }
    }

    public static strictfp class GVG_DarkBuff extends GVGSpellBase {
        public GVG_DarkBuff(Army army, int gid, List<Integer> effects, Integer spcialValue) {
            super(army, gid, effects);
            this.ParseBuffConfig(this.effects.get(0)); //Lua下标从1开始
            for (int eGid : this.effectValues.keySet()) {
                this.effectValues.put(eGid, spcialValue / 1000d);
            }
        }

        @Override
        public void Update() {
            if (!this.started) {
                this.started = true;
                this.OnStart();
            }
        }

        @Override
        public void OnStart() {
            for (Warrior warrior : this.army.warriors) {
                warrior.buffManager.AddBuffMix(this.buffGid, this.effectGids, this.effectValues, this.buffLastFrame, null);
            }
        }
    }

    public static Map<Integer, Boolean> GVGTechSpells = new TreeMap<Integer, Boolean>() {
        {
            put(GVGSpellType.Attack_ForDef.id(), true);
            put(GVGSpellType.Defence_ForDef.id(), true);
            put(GVGSpellType.AD_ForDef.id(), true);
            put(GVGSpellType.Attack_ForAtt.id(), true);
            put(GVGSpellType.Defence_ForAtt.id(), true);
            put(GVGSpellType.AD_ForAtt.id(), true);
            put(GVGSpellType.Anti_Middle.id(), true);
            put(GVGSpellType.Anti_Back.id(), true);
            put(GVGSpellType.Doping.id(), true);
        }
    };

    /*
    local Gid2GVGSpell = {
    [GVGSpellType.DamageRebound] = GVG_DamageRebound,
    [GVGSpellType.Mine] = GVG_Mine,
    [GVGSpellType.OneLastEffect] = GVG_OneLastEffect,
    [GVGSpellType.SuperShield] = GVG_SuperShield,
    
    [GVGSpellType.GasBomb] = GVG_GasBomb,
    
    [GVGSpellType.FrozenEnemy] = GVG_FrozenEnemy,
    }
    
    */
    /**
     * 代替 Gid2GVGSpell，不想去整反射了
     */
    public static GVGSpellBase CreateGVGSpell(Army army, int gid, List<Integer> effects, int spcialValue) {
        if (gid == GVGSpellType.DamageRebound.id()) {
            return new GVG_DamageRebound(army, gid, effects);
        } else if (gid == GVGSpellType.Mine.id()) {
            return new GVG_Mine(army, gid, effects);
        } else if (gid == GVGSpellType.OneLastEffect.id()) {
            return new GVG_OneLastEffect(army, gid, effects);
        } else if (gid == GVGSpellType.SuperShield.id()) {
            return new GVG_SuperShield(army, gid, effects);
        } else if (gid == GVGSpellType.GasBomb.id()) {
            return new GVG_GasBomb(army, gid, effects);
        } else if (gid == GVGSpellType.FrozenEnemy.id()) {
            return new GVG_FrozenEnemy(army, gid, effects);
        } else if (gid == GVGSpellType.DarkBuff.id()) {
            return new GVG_DarkBuff(army, gid, effects, spcialValue);
        } else {
            return null;
        }
    }
    
    public static List<GVGSpellBase> CreateGVGSpells(List<Integer> gidArray, long sourceId, Army army, GVGItemConfigs spellConfigs, int spcialValue) {
        List<GVGSpellBase> result = new ArrayList<GVGSpell.GVGSpellBase>();
        BattleManager battleManager = army.battleManager;
        for (int gid: gidArray) { //上层逻辑保证了gidArray不会为null
            List<Integer> effects = spellConfigs.GetItemConfig(gid).effects;
            if (GVGTechSpells.getOrDefault(gid, false)) {
                Map<Integer, Integer> userTech = battleManager.user2Techs.get(sourceId);
                for (int i = 0; i < effects.size(); i += 2) { //Lua下标从1开始
                    int techGid = effects.get(i);
                    int techValue = effects.get(i+1);
                    if (!userTech.containsKey(techGid)) {
                        userTech.put(techGid, 0);
                    }
                    userTech.put(techGid,userTech.get(techGid) + techValue);
                }
        
                if (gid == GVGSpellType.Doping.id()) {
                    army.endDeath = true;
                }
        
                battleManager.onGVGSpellExecute.Handle(gid, army);
            } else {
                GVGSpellBase spellBase = CreateGVGSpell(army, gid, effects, spcialValue);
                if (spellBase != null) { //这里的写法和Lua有一些区别，没有用反射实现，逻辑含义是一样的
                    result.add(spellBase);
                }
            }
        }
        
        return result;
    }

}
