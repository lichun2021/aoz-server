package com.camelgames.doomsdayserver.lua.server.BattleEngine.Titan;

import com.camelgames.doomsdayserver.lua.server.BattleEngine.Army.TitanUserAttack;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleGlobal.DWarriorType;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleGlobal.DamageType;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleHelper;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.TitanTechConfigs.TitanTechLevelConfig;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Titan.TitanSpell.TitanSpell_Default;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Warrior;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Warrior.DamageData;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.TreeMap;

public class TitanSpell_Bison {
    public static class TitanSpell_BisonLaser extends TitanSpell_Default {
        public double laserLength;
        public double laserSize;

        public double posX, posY, forwardX, forwardY, targetX, targetY, startX, startY, endX, endY;
        public Integer waitFrame = null;
        public Warrior laserTarget = null;

        public TitanSpell_BisonLaser(int gid, Warrior warrior) {
            super(gid, warrior);
    
            this.damageRate = 0;
            this.laserLength = this.levelConfigs.get(0).effects.get(1) / 10d; //Lua下标从1开始
            this.laserSize = this.levelConfigs.get(0).effects.get(2) / 10d + 0.5d; //Lua下标从1开始
    
            this.laserSize = this.laserSize * this.laserSize;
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

        @Override
        public boolean Execute() {
            this.laserTarget = null;
            if (this.warrior.target != null) {
                this.laserTarget = this.warrior.target;
                this.waitFrame = BattleHelper.FPS;
                /*
                --for client
                --self.battleManager.onTitanSpell_Launch:Handle(self)
                --for client end
                */
                return true;
            }
            return false;
        }

        @Override
        public void Update() {
            if (this.waitFrame != null) {
                this.waitFrame = this.waitFrame - 1;
                if (this.waitFrame.intValue() == 0) {
                    this.HitTargets();
                    this.waitFrame = null;
                }
            }
    
            this.Update_Cast();
        }

        public void HitTargets() {
            if (!this.warrior.IsFighting()) {
                this.battleManager.onTitanSpell_Cancel.Handle(this);
            } else {
                Warrior targetWarrior = this.laserTarget;
                this.startX = this.warrior.x;
                this.startY = this.warrior.y;
                this.forwardX = targetWarrior.x - this.warrior.x;
                this.forwardY = targetWarrior.y - this.warrior.y;

                if (this.forwardX == 0) {
                    this.endX = this.warrior.x;
                    this.endY = this.warrior.y + (this.warrior.isAttackSide ? this.laserLength : -this.laserLength);
                } else {
                    double rate = Math.abs(this.forwardY / this.forwardX);

                    double disY = (rate * this.laserLength) / (1d + rate);
                    double disX = this.laserLength - disY;

                    this.endX = this.forwardX > 0 ? this.startX + disX : this.startX - disX;
                    this.endY = this.forwardY > 0 ? this.startY + disY : this.startY - disY;
                }

                /*
                --for client
                --this.battleManager.onTitanSpell_Execute:Handle(self)
                --for client end
                */
                for (Warrior target : this.targetArmy.warriors) {
                    if (!target.isWarPlane && this.IsInRange(target)) {
                        DamageData d = new DamageData("TitanSpell_BisonLaser", target.battleManager.frameCount);
                        d.damage = this.warrior.GetDamageData(target) * this.damageRate;
                        d.delay = 10d;
                        d.type = DamageType.TitanLaser;
                        target.ReceiveDamage(this.warrior, d);
                        //target:ReceiveDamage(this.warrior, {damage = this.warrior:GetDamageData(target) * this.damageRate, delay = 10, type = DamageType.TitanLaser} )
                        if (this.plusSpell != null) {
                            this.plusSpell.Execute(target);
                        }
                    }
                }
            }
        }

        public boolean IsInRange(Warrior warrior) {
            double centerX = warrior.x; double centerY = warrior.y;
            double fromX= this.startX;double fromY = this.startY;
            double toX = this.endX; double toY = this.endY;
            double range = this.laserSize;

            double x1 = centerX - fromX;
            double y1 = centerY - fromY;
            double length = x1 * x1 + y1 * y1;
            if (range > length) {
                return true;
            }

            double x3 = toX - fromX;
            double y3 = toY - fromY;
            if (0 >= x1 * x3 + y1 * y3) {
                return false;
            }

            double x2 = centerX - toX;
            double y2 = centerY - toY;
            if (range > (x2 * x2 + y2 * y2)) {
                return true;
            }

            x3 = -x3;
            y3 = -y3;
            if (0 >= x2 * x3 + y2 * y3) {
                return false;
            }

            double m = x1 * x3 + y1 * y3;
            double n = x3 * x3 + y3 * y3;
            if (range * n < (length * n - m * m)) {
                return false;
            }
            return true;
        }
    }

    public static class TitanSpell_BisonShield extends TitanSpell_Default {
        public double range;
        public int rangeTotalFrame;
        public double targetX, targetY;
        public Integer rangeFrame = null;
        public int rangeCheckFrame;
        public List<Warrior> targets; //TODO: 这个地方有可能有遍历顺序的风险
        public TitanSpell_BisonShield(int gid, Warrior warrior) {
            super(gid, warrior);
    
            TitanTechLevelConfig levelConfig = (TitanTechLevelConfig) this.levelConfigs.get(0);
    
            this.ParseBuffConfig(levelConfig.effects.get(0)); //Lua下标从1开始
            this.ParseCastData();
    
            this.range = levelConfig.effects.get(1) / 10d; //Lua下标从1开始
            this.rangeTotalFrame = levelConfig.effects.get(2) * BattleHelper.FPS; //Lua下标从1开始
            this.targets = new ArrayList<>();
        }

        @Override
        public boolean Execute() {
            this.targetX = 0;
            this.targetY = 0;
            int targetCount = this.army.warriors.size();
    
            for (Warrior warrior:this.army.warriors) {
                this.targetX = this.targetX + warrior.x;
                this.targetY = this.targetY + warrior.y;
            }
    
            this.targetX = this.targetX / targetCount;
            this.targetY = this.targetY / targetCount;
    
            this.rangeFrame = (this.plusSpell !=null)? this.rangeTotalFrame + this.plusSpell.rangeTotalFrame : this.rangeTotalFrame;
            this.rangeCheckFrame = BattleHelper.FPS;
            this.targets = new ArrayList<Warrior>();
            /*
            --for client
            --this.battleManager.onTitanSpell_Launch:Handle(self)
            --for client end
            */
            return true;
        }

        @Override
        public void Update() {
            if (this.rangeFrame != null) {
                this.rangeFrame = this.rangeFrame - 1;
                this.rangeCheckFrame = this.rangeCheckFrame - 1;
                if (this.rangeCheckFrame == 0) {
                    this.CheckTargetInRange();
                    this.rangeCheckFrame = 15;
                }
    
                if (this.rangeFrame == 0) {
                    this.Clear();
                }
            }
    
            this.Update_Cast();
        }

        public void CheckTargetInRange() {
            for (Warrior target:this.army.warriors) {
                boolean isInRange = target.IsFighting() && this.IsInRange(target.x, target.y);
                if (isInRange) {
                    if (!this.targets.contains(target)) {
                        this.targets.add(target);
                        target.buffManager.AddBuffMix(this.buffGid, this.effectGids, this.effectValues, -1, null);
    
                        if (this.plusSpell != null) {
                            this.plusSpell.AddBuff(target);
                        }
                    }
                } else {
                    if (this.targets.contains(target)) {
                        this.targets.remove(target);
                        target.buffManager.RemoveBuffMix(this.buffGid);
                        if (this.plusSpell != null) {
                            this.plusSpell.RemoveBuff(target);
                        }
                    }
                }
            }
        }

        public boolean IsInRange(double x, double y) {
            double disX = x - this.targetX;
            double disY = y - this.targetY;
            return disX * disX + disY * disY <= this.range * this.range;
        }

        @Override
        public void Clear() {
            this.rangeFrame = null;
            for (Warrior target : this.targets) {
                target.buffManager.RemoveBuffMix(this.buffGid);
            }
            this.targets = new ArrayList<>();
        }
    }

    public static class TitanSpell_BisonCharge extends TitanSpell_Default {

        public TitanSpell_BisonCharge(int gid, Warrior warrior) {
            super(gid, warrior);

            this.ParseBuffConfig(this.levelConfigs.get(0).effects.get(0)); //Lua下标从1开始
            this.ParseCastData();
        }

        @Override
        public void RefreshByTitanCount() {
            //--buff
            for (int gid :this.effectGids) {
                this.effectValues.put(gid, 0d);
            }
    
            for (int gid: this.effectGids) {
                for (Entry<Long, Integer> entry : this.player2Levels.entrySet()) {
                    long playerId = entry.getKey();
                    int level = entry.getValue();
                    double data = this.buffConfig.effectValueArray.get(gid)[level] * this.player2Rates.get(playerId); //Lua下标从1开始
                    this.effectValues.put(gid, this.effectValues.get(gid) + data);
                }
                this.effectValues.put(gid, this.effectValues.get(gid) / this.warrior.playerIds.size());
            }
        }
    
        @Override
        public void RefreshByPopRate(Map<Long, Double> popRate) {

        }

        @Override
        public boolean Execute() {
            this.warrior.buffManager.AddBuffMix(this.buffGid, this.effectGids, this.effectValues, this.buffLastFrame, null);
            /*
            --for client
            --self.battleManager.onTitanSpell_Launch:Handle(self)
            --for client end
            */
            return true;
        }

        @Override
        public void Update() {
            this.Update_Cast();
        }

    }
}
