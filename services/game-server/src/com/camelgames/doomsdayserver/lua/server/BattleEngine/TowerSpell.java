package com.camelgames.doomsdayserver.lua.server.BattleEngine;

import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.BattleConfig.TowerSpellLevelConfig;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.BattleConfigManager;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Warrior.DamageData;

import java.util.List;
import java.util.TreeMap;

public strictfp class TowerSpell {

    public static TreeMap<Integer, Boolean> GidArray = new TreeMap<Integer, Boolean>() {
        {
            put(50397327, true);
            put(50397326, true);
            put(50397317, true);
            put(50397318, true);
            put(50397319, true);
            put(50397320, true);
            put(50397321, true);
            put(50397322, true);
            put(50397323, true);
            put(50397324, true);
        }
    };


    public Army army;
    public Army targetArmy;
    public BattleManager battleManager;
    public int gid;
    public int level;
    public TowerSpellLevelConfig config;

    public double doFrame;
    public double cd;
    public double currentCD;
    public double totalCD;

    public int resType1;
    public int resType2;

    public double restrainRatio;
    public double damage;

    public BattleRandom battleRandom;
    public Warrior target;
    public TowerSpell(Army army, int gid, int level) {
        this.army = army;
        this.targetArmy = army.targetArmy;
        this.battleManager = army.battleManager;
        this.gid = gid; 
        this.level = level;
        this.config = BattleConfigManager.GetTowerSpellConfig(this.gid).get(level); //Lua下标从1开始
        
        //--cd 
        this.doFrame = Math.floor(this.config.doTime * BattleHelper.FPS);
        this.cd = Math.floor(this.config.cd * BattleHelper.FPS);
        
        if (this.config.initCD != 0) { 
            this.currentCD = Math.floor(this.config.initCD * BattleHelper.FPS);
        } else {
            this.currentCD = this.cd;
        }
        this.totalCD = this.currentCD; 
        
        this.resType1 = this.config.resTypes.get(0); //Lua下标从1开始
        this.resType2 = this.config.resTypes.size() > 1?  this.config.resTypes.get(1) : this.config.resTypes.get(0); //Lua下标从1开始
        this.restrainRatio = 1 + this.config.restrainRatio / 1000d;
        this.damage = this.config.damage * (this.battleManager.isPve ? 1 + this.config.pveRatio / 1000d : 1);
        
        this.battleRandom = this.battleManager.battleRandom;
    }

    public void SetDamageScale(double scale) {
        this.damage = this.damage * (1 + scale);
    }

    public void SetCDScale(double scale) {
        this.cd = Math.floor(this.cd / (1 + scale));
        this.currentCD = Math.floor(this.currentCD / (1 + scale));
        this.totalCD = this.currentCD;
    }

    public void Update() {
        if (this.currentCD > 0) { 
            this.currentCD = this.currentCD - 1;
            if (this.currentCD == 0) { 
                this.battleManager.onTowerSpellReady.Handle(this);
                if (this.army.autoTowerSpell) { 
                    this.AutoExecute();
                }
            }
        }
    }

    public void AutoExecute() {
        for (Warrior warrior : this.targetArmy.warriors) {
            if (warrior.battleRow == this.resType1 || warrior.battleRow == this.resType2) {
                if (this.target == null || this.target.population < warrior.population) {
                    this.target = warrior;
                }
            }
        }

        if (this.target == null) { // --get random one 
            int index = this.battleRandom.RandomInt(this.targetArmy.warriors.size());
            this.target = this.targetArmy.warriors.get(index - 1); //Lua下标从1开始
        }

        this.PostExecute(Math.floor(this.target.x * BattleHelper.SpellPosScale), Math.floor(this.target.y * BattleHelper.SpellPosScale));
    }

    public double GetDamage(Warrior target) { 
        double damage = this.damage; 
        damage = 0.8d * (Math.pow(damage, 1.975d) / (damage + 1.6d * target.singleDefence));
        if (target.battleRow == this.resType1 || target.battleRow == this.resType2) { 
            damage = damage * this.restrainRatio;
        }
        return damage;
    }

    public void PostExecute(double x, double y) {
        this.army.PostSpellExecute(this, x, y);
    }
    
    public void Execute(double x, double y) {
        x = x / BattleHelper.SpellPosScale;
        y = y / BattleHelper.SpellPosScale;
        
        List<Warrior> targets = this.targetArmy.GetTargetsInRange(x, y, this.config.range, null);
    
        for (Warrior v : targets) {
            DamageData d = new DamageData("TowerSpell", this.battleManager.frameCount);
            d.damage = this.GetDamage(v);
            d.delay = this.doFrame;
            v.damageData.add(d);
        }
        
        this.currentCD = this.cd;
        this.totalCD = this.currentCD;
        
        this.target = null;
        
        this.battleManager.onTowerSpellExecute.Handle(this, x, y);
    }

    public double GetLeftProcess() {
        return this.currentCD / this.totalCD;
    }
}
