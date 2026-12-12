package com.camelgames.doomsdayserver.lua.server.BattleEngine;

import java.util.ArrayList;
import java.util.List;

import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleGlobal.DamageType;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Warrior.DamageData;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.BattleConfig.SoldierUpdateSkillConfig;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.BattleConfigManager;

public class WarriorSpell {
    public static final int Type_Buff = 0;
    public static final int Type_Damage = 1;
    public static final int Type_DamageMulti = 4;

    public static class WarriorUpdateSpell {
        public Warrior owner;
        public Army army, targetArmy;
        public BattleManager battleManager;
        public int gid;
        public int level;
        public SoldierUpdateSkillConfig config;
        public int type;
        public int currentFrame;
        public boolean isLaunch;
        public List<Warrior> targetWarriors, warriors;
        public BattleRandom battleRandom;
        public int castLimit;
        public int buffGid;
        public double effectData;
        public double waitFrame;
        public double totalFrame;
        public double doFrame;
        public WarriorUpdateSpell(Warrior warrior, int gid, int level) {
            this.owner = warrior;
            this.army = warrior.army;
            this.targetArmy = this.army.targetArmy;
            this.battleManager = this.army.battleManager;

            this.gid = gid;
            this.level = level;
            this.config = BattleConfigManager.GetSoldierUpdateSkillConfig(this.gid);
            this.type = this.config.type;

            this.currentFrame = 0;
            this.isLaunch = false;

            this.targetWarriors = this.targetArmy.warriors;
            this.warriors = this.army.warriors;
            this.battleRandom = this.battleManager.battleRandom;

            this.castLimit = this.config.castLimit;

            if (this.type == Type_Buff) {
                this.buffGid = (int)Math.round(this.config.effectValues.get(this.level - 1)); // Lua 下标从1开始
            }else if (this.type == Type_Damage || this.type == Type_DamageMulti) {
                this.effectData = this.config.effectValues.get(0);
            }

            this.waitFrame = this.config.castWait * BattleHelper.FPS;
            this.totalFrame = this.config.castCD * BattleHelper.FPS;
            this.doFrame = this.config.doTime * BattleHelper.FPS;
        }

        public boolean Update() {
            if (!this.isLaunch) {
                if (this.currentFrame >= this.waitFrame) {
                    this.Execute();
                    this.isLaunch = true;
                } else {
                    this.currentFrame = this.currentFrame + 1;
                }
            } else {
                this.currentFrame = this.currentFrame + 1;
                if (this.currentFrame >= this.totalFrame) {
                    this.currentFrame = 0;
                    this.isLaunch = false;
                    if (this.castLimit == 0) {
                        return true;
                    }
                }
            }
            return false;
        }

        public void Execute() {
            if (this.type == Type_Buff) {
                this.owner.buffManager.AddBuff(this.buffGid, this.owner);
    
            } else if (this.type == Type_Damage || this.type == Type_DamageMulti) {
                if (Math.abs(this.effectData-(-1)) < 1e-6) {
                    for (Warrior target:this.targetWarriors) {
                        //--attack
                        DamageData damageData = new DamageData("WarriorSpell1", this.battleManager.frameCount);
                        damageData.damage = 1d;
                        damageData.delay = this.doFrame;
                        damageData.type = DamageType.DeathKill;
                        target.ReceiveDamage(this.owner, damageData);
                    }
                    this.owner.onDoUpdateSpell.Handle(this, this.targetWarriors);
                } else {
                    int targetCount = this.config.targetCount;
                    if (targetCount <= 0){ // -- all target
                        for (Warrior target:this.targetWarriors){
                            //--attack
                            DamageData damageData = new DamageData("WarriorSpell2", this.battleManager.frameCount);
                            damageData.damage = this.owner.GetDamageData(target) * this.effectData / 1000d;
                            damageData.delay = this.doFrame;
                            target.ReceiveDamage(this.owner, damageData);
                        }
                        this.owner.onDoUpdateSpell.Handle(this, this.targetWarriors);
                    } else {
                        List<Warrior> targets = new ArrayList<Warrior>();
                        int allTargetCount = this.targetWarriors.size();
                        if (this.type == Type_DamageMulti) {
                            while (targetCount > 0) { //target count
                                Warrior target = this.targetWarriors.get(this.battleRandom.RandomInt(allTargetCount) - 1); //Lua下标从1开始
                                targetCount = targetCount - 1;
                                DamageData damageData = new DamageData("WarriorSpell3", this.battleManager.frameCount);
                                damageData.damage = this.owner.GetDamageData(target) * this.effectData / 1000d;
                                damageData.delay = this.doFrame;
                                target.ReceiveDamage(this.owner, damageData);
                                targets.add(target);
                            }
                        } else {
                            int count = allTargetCount > targetCount ? targetCount : allTargetCount;
                            for (int i = 1; i <= count; ++i) {
                                Warrior target = this.targetWarriors.get(i - 1); //Lua下标从1开始

                                DamageData damageData = new DamageData("WarriorSpell4", this.battleManager.frameCount);
                                damageData.damage = this.owner.GetDamageData(target) * this.effectData / 1000d;
                                damageData.delay = this.doFrame;
                                target.ReceiveDamage(this.owner, damageData);
                                targets.add(target);
                            }
                        }
                        this.owner.onDoUpdateSpell.Handle(this, targets);
                    }
                }
            }
    
            if (this.castLimit != -1) {
                this.castLimit = this.castLimit - 1;
            }
        }

        public void Clear() {

        }

    }
}
