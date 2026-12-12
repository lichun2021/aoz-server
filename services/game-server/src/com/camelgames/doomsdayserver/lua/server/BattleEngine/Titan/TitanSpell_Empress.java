package com.camelgames.doomsdayserver.lua.server.BattleEngine.Titan;

import com.camelgames.doomsdayserver.lua.server.BattleEngine.Army;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Army.TitanUserAttack;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleGlobal.DWarriorType;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleHelper;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Titan.TitanSpell.TitanSpell_Default;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Warrior;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Warrior.DamageData;

import java.util.ArrayList;
import java.util.List;
import java.util.Map.Entry;
import java.util.TreeMap;

public class TitanSpell_Empress {
    public static class TitanSpell_EmpressAddBuff extends TitanSpell_Default {
        public TitanSpell_EmpressAddBuff(int gid, Warrior warrior) {
            super(gid, warrior);

            this.ParseBuffConfig(this.levelConfigs.get(0).effects.get(0)); //Lua下标从1开始

            this.ParseCastData();
        }

        @Override
        public boolean Execute() {
            for (Warrior warrior : this.army.warriors) {
                warrior.buffManager.AddBuffMix(this.buffGid, this.effectGids, this.effectValues, this.buffLastFrame, this.warrior);
                if (this.plusSpell != null) {
                    this.plusSpell.AddBuff(warrior);
                }
            }
            /*
            --for client
            --this.battleManager.onTitanSpell_Launch:Handle(self)
            --for client end
            */

            return true;
        }

        @Override
        public void Update() {
            this.Update_Cast();
        }
    }

    public static class TitanSpell_EmpressBlood extends TitanSpell_Default {
        public int damageTargetData;
        public int buffTargetData;
        public List<Warrior> damageTargets;
        public List<Warrior> buffTargets;
        public Integer buffDelayFrame = null;
        public TitanSpell_EmpressBlood(int gid, Warrior warrior) {
            super(gid, warrior);
    
            List<Integer> effectData = this.levelConfigs.get(0).effects;
            this.ParseBuffConfig(effectData.get(2)); //Lua下标从1开始
    
            this.damageTargetData = effectData.get(1); //Lua下标从1开始
            this.buffTargetData = effectData.get(3); //Lua下标从1开始
    
            this.damageRate = 0;
    
            this.ParseCastData();
        }

        @Override
        public void RefreshByTitanCount() {
            this.damageRate = 0;
            TreeMap<DWarriorType, TreeMap<Long, TitanUserAttack>> titan2Attacks = this.army.GetTitanAttackRateData(this.player2Levels);
            for (Entry<Long, Integer> entry: this.player2Levels.entrySet()) {
                long userId = entry.getKey();
                int level = entry.getValue();
                double rate = titan2Attacks.get(this.warriorConfig.wtype).get(userId).rate;
                double data = (this.levelConfigs.get(level).effects.get(0) / 1000d) * this.player2Rates.get(userId); //Lua下标从1开始
                this.damageRate = this.damageRate + rate * data;
            }
        }

        public List<Warrior> GetTargets(int targetData, Army army) {
            int preferType = (int)Math.floor(targetData / 100d);
            int targetCount = targetData % 100;
    
            List<Warrior> preferTargets = new ArrayList<Warrior>();
            for (Warrior warrior :army.warriors) {
                if (warrior.config.battleRow == preferType) {
                    preferTargets.add(warrior);
                    if (preferTargets.size() == targetCount) {
                        break;
                    }
                }
            }
    
            targetCount = targetCount - preferTargets.size();
            while (targetCount > 0) {
                int randomIndex = this.battleRandom.RandomInt(army.warriors.size());
                preferTargets.add(army.warriors.get(randomIndex - 1)); //Lua下标从1开始，所以这里要-1
                targetCount = targetCount - 1;
            }
    
            return preferTargets;
        }

        @Override
        public boolean Execute() {
            this.damageTargets = this.GetTargets(this.damageTargetData, this.targetArmy);
            for (Warrior target:this.damageTargets) {
                DamageData d = new DamageData("TitanSpell_EmpressBlood", target.battleManager.frameCount);
                d.damage = this.warrior.GetDamageData(target) * this.damageRate;
                d.delay = 20d;
                target.ReceiveDamage(this.warrior, d);
            }

            //--get buff targets
            this.buffTargets = this.GetTargets(this.buffTargetData, this.army);
            this.buffDelayFrame = 75;
            /*
            --for client
            --this.battleManager.onTitanSpell_Launch:Handle(self)
            --for client end
            */
            return true;        
        }

        @Override
        public void Update() {
            if (this.buffDelayFrame != null) {
                this.buffDelayFrame = this.buffDelayFrame - 1;
    
                if (this.buffDelayFrame == 0) {
                    this.buffDelayFrame = null;
    
                    for (Warrior target : this.buffTargets) {
                        target.buffManager.AddBuffMix(this.buffGid, this.effectGids, this.effectValues, this.buffLastFrame, this.warrior);
                        if (this.plusSpell != null) {
                            this.plusSpell.Execute(target);
                        }
                    }
                }
            }
            this.Update_Cast();
        }
    }

    public static class TitanSpell_EmpressTail extends TitanSpell_Default {
        public double attackRange;
        public int totalFrame;
        public int doFrame;
        public boolean isSpellDone;
        public double tailDelay;
        public Warrior tailTarget;
        public double extraDamageRate;

        public TitanSpell_EmpressTail(int gid, Warrior warrior) {
            super(gid, warrior);
    
            this.damageRate = 0;
            this.attackRange = this.warrior.attackRange * 2;
    
            List<Double> castData = this.levelConfigs.get(0).castData;
    
            this.totalFrame = (int) Math.floor(castData.get(0) * BattleHelper.FPS);//Lua下标从1开始
            this.doFrame = (int) Math.floor(castData.get(1) * BattleHelper.FPS);//Lua下标从1开始

            this.isSpellDone = false;
            this.currentFrame = 0;
        }

        @Override
        public void RefreshByTitanCount() {
            this.damageRate = 0;
            TreeMap<DWarriorType, TreeMap<Long, TitanUserAttack>> titan2Attacks = this.army.GetTitanAttackRateData(this.player2Levels);
            for (Entry<Long, Integer> entry : this.player2Levels.entrySet()) {
                long userId = entry.getKey();
                int level = entry.getValue();
                double rate = titan2Attacks.get(this.warriorConfig.wtype).get(userId).rate;
                double data = (this.levelConfigs.get(level).effects.get(0) / 1000d) * this.player2Rates.get(userId);//Lua下标从1开始
                this.damageRate = this.damageRate + rate * data;
            }
            if (this.equipSpell != null) {
                this.equipSpell.RefreshByTitanCount();
            }
        }

        @Override
        public boolean Execute() {
            Warrior currentTarget = this.warrior.IsAttacking() ? this.warrior.target :null;
            double distance = -1;
            Warrior result = null;
    
            for (Warrior target:this.targetArmy.warriors) {
                if (this.warrior.IsTargetValid(target, this.attackRange) && (currentTarget != target)) {
                    double disX, disY;
                    {
                        double [] xy = this.warrior.GetDistance(target);
                        disX = xy[0];
                        disY = xy[1];
                    }
                    if (distance == -1 || disX + disY < distance) {
                        result = target;
                        distance = disX + disY;
                    }
                }
            }
    
            if (result == null) {
                result = currentTarget;
            }
    
            if (result != null) {
                double distance1 = Math.abs(this.warrior.x - result.x) + Math.abs(this.warrior.y - result.y); //Java在同一个方法里面的变量不能重名
                this.tailDelay = distance1 / this.warriorConfig.weaponSpeed;
                this.tailTarget = result;
                
                this.extraDamageRate = 0;
                if (this.equipSpell != null) {
                    this.extraDamageRate = this.equipSpell.GetPlusRate();
                }
                
                DamageData d = new DamageData("TitanSpell_EmpressTail", result.battleManager.frameCount);
                d.damage = this.warrior.GetDamageData(result) * this.damageRate * (1 + this.extraDamageRate);
                d.delay = Math.floor(this.tailDelay * BattleHelper.FPS);
                this.tailTarget.ReceiveDamage(this.warrior, d);
                /*
                --for client
                --this.battleManager.onTitanSpell_Launch:Handle(self)
                --for client end
                */
            }
            return false;
        }

        @Override
        public void Update() {
            this.currentFrame = this.currentFrame + 1;
    
            if (!this.isSpellDone) {
                if (this.currentFrame >= this.doFrame) {
                    this.Execute();
                    this.isSpellDone = true;
                }
            } else {
                if (this.currentFrame >= this.totalFrame) {
                    this.currentFrame = 0;
                    this.isSpellDone = false;
                }
            }
        }
    }
}
