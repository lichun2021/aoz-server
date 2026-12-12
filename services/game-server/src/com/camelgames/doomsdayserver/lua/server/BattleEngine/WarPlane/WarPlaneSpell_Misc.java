package com.camelgames.doomsdayserver.lua.server.BattleEngine.WarPlane;

import com.camelgames.doomsdayserver.lua.server.BattleEngine.Army.WarPlaneUserAttack;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleGlobal;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleGlobal.BuffEffectGid;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleGlobal.DWarriorType;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleGlobal.DamageType;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleGlobal.WarPlaneSpellType;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleHelper;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleHelper.WarriorData;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.BattleConfig.WarriorPBConfig;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.BattleConfigManager;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.WarPlane.WarPlaneSpell.WarPlaneSpell_Default;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Warrior;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Warrior.DamageData;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Warrior.DamageData.DamageExecute;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.TreeMap;

public class WarPlaneSpell_Misc {
    public static double GetBanSkillBuffFrame(Warrior target) {
        return (target.isTitan || target.isWarPlane) ?  3 * BattleHelper.FPS : 8  * BattleHelper.FPS;
    }

    public static class WarPlaneSpell_Robot extends WarPlaneSpell_Default {
        public WarriorData robotData;
        public WarriorPBConfig robotConfig;
        public int robotGid;
        public double rotCount;
        public double immeDeadFrame;

        public WarPlaneSpell_Robot(int gid, Warrior warrior) {
            super(gid, warrior);
            this.isAttackSide = this.army.isAttackSide;
            this.ParseCastData();
            this.robotConfig = BattleConfigManager.GetWarriorConfig(33620629);
            this.robotGid = this.levelConfigs.get(0).effects.get(0);
            this.immeDeadFrame = this.spellTotalTime;
        }

        public void RefreshByCount() {
            this.rotCount = 0;
            for (Entry<Long, Integer> entry : this.player2Levels.entrySet()) {
                long userId = entry.getKey();
                int level = entry.getValue();
                double count = this.levelConfigs.get(level).effects.get(1) * this.player2Rates.get(userId);
                this.rotCount = this.rotCount + count;
            }
        }

        public void AddPlayer(long playerID, int level, Integer rate) {
            if (this.initPlayerID == null) {
                this.initPlayerID = playerID;
            }
            super.AddPlayer(playerID, level, rate);
        }

        public void Update() {
            this.Update_Cast();
            if (this.waitFrame != null) {
                this.waitFrame = this.waitFrame - 1;

                if (this.waitFrame == 0) {
                    this.AddRobot();
                    this.waitFrame = null;
                }
            }
        }

        public boolean Execute() {
            if (this.rotCount <= 0) {
                return true;
            }
            double battleX = 0;
            double battleY = 0;
            boolean hasRobot = false;
            Integer curRow = null;
            Map<Integer, List<Double>> rowCount = new HashMap<>();
            for (Warrior v : this.army.warriors) {
                if (v.hp > 0) {
                    if (v.wtype == DWarriorType.WarPlane_Bot) {        //--robot in
                        hasRobot = true;
                        battleX = v.x;
                        battleY = v.y;
                        break;
                    }
                    if (curRow == null) {
                        curRow = v.battleRow;
                    }
                    double x = v.x;
                    double y = v.y;
                    if (this.isAttackSide) {
                        if (battleY == 0 || v.y > battleY) {
                            battleY = v.y;
                            curRow = v.battleRow;
                        }
                    } else {
                        if (battleY == 0 || v.y < battleY) {
                            battleY = v.y;
                            curRow = v.battleRow;
                        }
                    }
                    List<Double> lst = rowCount.computeIfAbsent(v.battleRow, k -> new ArrayList<>());
                    lst.add(x);
                }
            }

            if (!hasRobot) {
                double offsetX = 0.5;

                if (this.isAttackSide) {
                    battleY = battleY + 0.35;
                } else {
                    battleY = battleY - 0.35;
                    offsetX = -0.5;
                }

                int count = rowCount.get(curRow).size();
                for (double x : rowCount.get(curRow)) {
                    battleX = battleX + x;
                }
                battleX = battleX / count;

                if (count % 2 == 1) {
                    battleX = battleX + offsetX;
                }
            }

            this.waitFrame = this.spellDoTime;
            TreeMap<Integer, Double> soldiers = new TreeMap<>();
            soldiers.put(this.robotGid, this.rotCount);
            this.robotData = new WarriorData(this.initPlayerID, soldiers, this.rotCount, this.robotGid, this.robotConfig,
                    DWarriorType.WarPlane_Bot, battleX, battleY, immeDeadFrame, this.player2Rates);
            //--for client
            //--self.battleManager.onWarPlaneSpell_Launch:Handle(self, self.robotData)
            //--for client end

            return true;
        }

        public void AddRobot() {
            this.army.AddWarriorData(this.robotData);
            this.robotData = null;
        }
    }

    public static class WarPlaneSpell_MSBomb extends WarPlaneSpell_Default {
        public int msCount;
        public List<Integer> buffGids;
        public TreeMap<Integer, Double> buffValues;
        public double msRate;

        public double buffFrames;
        public TreeMap<DWarriorType, Boolean> banTargets;

        public WarPlaneSpell_MSBomb(int gid, Warrior warrior) {
            super(gid, warrior);
            this.ParseCastData();
            this.msCount = 3;
            this.damageRate = 0;
            this.buffGids = Arrays.asList(50397461);
            this.buffValues = new TreeMap<Integer, Double>();
            this.buffValues.put(50397461, 1d);
            this.banTargets = new TreeMap<>();
            this.msRate = 0.25;
            this.msRatePlus = 0;
        }

        public void Update() {
            this.Update_Cast();
        }

        public boolean Execute() {
            this.targets = this.GetTargetByCount(this.msCount);
            final WarPlaneSpell_MSBomb self = this;
            for (Warrior target : this.targets) {
                DamageData d = new DamageData("WarPlaneSpell_MSBomb", target.battleManager.frameCount);
                d.damage = this.warrior.GetDamageData(target, true) * this.damageRate;
                d.delay = 0.5 * BattleHelper.FPS;
                d.damageExecute = new DamageExecute() {
                    @Override
                    public void execute() {
                        if (self.battleRandom.Random(self.msRate + self.msRatePlus)) {
                            self.banTargets.put(target.wtype, true);
                            self.buffFrames = GetBanSkillBuffFrame(target);
                            target.buffManager.AddBuffMix(BattleGlobal.WarPlaneSpell_MS_BuffGid, self.buffGids, self.buffValues, (int) self.buffFrames, null);
                            if (self.warrior.msSubAttackSpell != null) {           //--磁暴减攻击
                                self.warrior.msSubAttackSpell.AddBuff(target, self.buffFrames);
                            }
                        }
                    }
                };
                target.ReceiveDamage(this.warrior, d);


            }
//                    --for client
//                    --self.battleManager.onWarPlaneSpell_Launch:Handle(self)
//                    --for client end
            return true;
        }

        public List<Warrior> GetTargetByCount(int count) {
            List<Warrior> result = new ArrayList<>();
            int warriorCount = this.targetArmy.warriors.size();

            if (warriorCount <= count) {
                for (Warrior v : this.targetArmy.warriors) {
                    result.add(v);
                }
            } else {
                List<Warrior> norWtypes = new ArrayList<>();
                List<Warrior> titanTypes = new ArrayList<>();
                List<Warrior> remainPool = new ArrayList<>();
                TreeMap<DWarriorType, Boolean> preBanWtypes = new TreeMap<>(this.banTargets);
                this.banTargets = new TreeMap<>();
                for (Warrior v : this.targetArmy.warriors) {
                    if (DWarriorType.IsTitan(v.wtype)) {
                        titanTypes.add(v);
                    } else if (!DWarriorType.IsWarPlane(v.wtype)) {
                        norWtypes.add(v);
                    }
                    remainPool.add(v);
                }

                List<Warrior> targets = this.GetRandomTargets(1, titanTypes, preBanWtypes);
                result = this.MergeTable(result, targets);
                targets = this.GetRandomTargets(1, norWtypes, preBanWtypes);
                result = this.MergeTable(result, targets);

                for (Warrior v : result) {
                    remainPool.remove(v);
                }

                count = count - result.size();
                if (count > 0) {
                    targets = this.GetRandomTargets(count, remainPool, preBanWtypes);
                    result = this.MergeTable(result, targets);
                }
            }
            return result;
        }

        public List<Warrior> MergeTable(List<Warrior> tableA, List<Warrior> tableB) {
            for (Warrior v : tableB) {
                tableA.add(v);
            }
            return tableA;
        }

//---@param count number 需随机的目标数量
//---@param typePool table<number, warrior> 备选池
//---@param banPool table<number, DWarriorType> 被ban的type
//---@param allPool table<number, warrior> 总的备选池
        public List<Warrior> GetRandomTargets(int count, List<Warrior> typePool, TreeMap<DWarriorType, Boolean> banPool) {
            List<Warrior> noChooseW = new ArrayList<>();
            List<Warrior> choosedW = new ArrayList<>();
            List<Warrior> result = new ArrayList<>();
            for (Warrior warrior : typePool) {
                if (banPool.getOrDefault(warrior.wtype, false)) {
                    choosedW.add(warrior);
                } else {
                    noChooseW.add(warrior);
                }
            }
            int noChooseCount = noChooseW.size();
            if (noChooseCount <= count) { //-- 未被沉默全上
                count = count - noChooseCount;
                result = noChooseW;
            } else {
                result = this.RandomByCount(count, noChooseW, result);
                count = count - result.size();
            }

            if (count > 0) { //-- 从被沉默中选人
                result = this.RandomByCount(count, choosedW, result);
            }

            return result;
        }

        public List<Warrior> RandomByCount(int count, List<Warrior> warriors, List<Warrior> result) {
            int warriorCount = warriors.size();
            Double index = null;
            double margin = (double) warriorCount / count;
            if (warriorCount > 0) {
                for (int i = 1; i <= count; i++) {
                    if (index == null) {
                        index = (double) this.battleManager.battleRandom.RandomInt(warriorCount);
                    } else {
                        index = index + margin;
                        if (index >= warriorCount + 1) {
                            index = index - warriorCount;
                        }
                    }
                    Warrior target = warriors.get(index.intValue() - 1); //Lua下标从1开始，Java这边需要-1
                    result.add(target);
                }
            }
            return result;
        }

    }

    public static class WarPlaneSpell_MSBomb_MSRate extends WarPlaneSpell_Default {

        public WarPlaneSpell_MSBomb_MSRate(int gid, Warrior warrior) {
            super(gid, warrior);
        }

        public void RefreshByCount() {
            double rateValue = 0;
            TreeMap<Long, WarPlaneUserAttack> user2Attack = this.army.GetWarPlaneAttackRateData(this.player2Levels);
            for (Entry<Long, Integer> entry : this.player2Levels.entrySet()) {
                long userId = entry.getKey();
                int level = entry.getValue();
                double rate = user2Attack.get(userId).rate;
                double data = (this.levelConfigs.get(level).effects.get(0) / 1000d) * this.player2Rates.get(userId);
                rateValue += rate * data;
            }
            this.warrior.warPlaneSpells.get(WarPlaneSpellType.MSBomb.id()).msRatePlus = rateValue;
        }
    }

    public static class WarPlaneSpell_MS_SubAttack extends WarPlaneSpell_Default {
        public double effectValue;

        public WarPlaneSpell_MS_SubAttack(int gid, Warrior warrior) {
            super(gid, warrior);
            this.effectValue = 0;
            this.buffGid = BattleGlobal.WarPlaneSpell_MS_SubAttack_BuffGid;
            this.effectGids = Arrays.asList(BuffEffectGid.AttackUp.id(), BuffEffectGid.AttackUp_Titan.id());
            final List<Integer> effectGids1 = effectGids;
            this.effectValues = new TreeMap<Integer, Double>() {
                {
                    put(effectGids1.get(0), 0d);
                    put(effectGids1.get(1), 0d);
                }
            };
        }

        public void RefreshByCount() {
            double effectValue = 0;
            TreeMap<Long, WarPlaneUserAttack> user2Attack = this.army.GetWarPlaneAttackRateData(this.player2Levels);
            for (Entry<Long, Integer> entry : this.player2Levels.entrySet()) {
                long userId = entry.getKey();
                int level = entry.getValue();
                double rate = user2Attack.get(userId).rate;
                double data = (this.levelConfigs.get(level).effects.get(0) / 1000d) * this.player2Rates.get(userId);
                effectValue += rate * data;
            }
            this.effectValues.put(this.effectGids.get(0), -effectValue);
            this.effectValues.put(this.effectGids.get(1), -effectValue);
        }

        public void AddBuff(Warrior target, double lastFrame) {
            target.buffManager.RemoveBuffMix(this.buffGid);
            target.buffManager.AddBuffMix(this.buffGid, this.effectGids, this.effectValues, (int) lastFrame, null, false);
        }
    }

    public static class WarPlaneSpell_LockLaser extends WarPlaneSpell_Default {
        public double delay;
        public Integer attackCount;
        public double attackMarginFrame;
        public Warrior target;
        public WarPlaneSpell_LockLaser_OneMore oneMoreLaser;

        public WarPlaneSpell_LockLaser(int gid, Warrior warrior) {
            super(gid, warrior);
            this.ParseCastData();
            this.damageRate = 0;

            this.delay = 0.2;
        }

        public void Update() {
            if (this.attackCount != null) {
                this.attackMarginFrame = this.attackMarginFrame - 1;
                if (this.attackMarginFrame <= 0) {
                    final WarPlaneSpell_LockLaser self = this;
                    DamageData d = new DamageData("WarPlaneSpell_LockLaser", target.battleManager.frameCount);
                    d.damage = this.warrior.GetDamageData(this.target, true) * this.damageRate;
                    d.delay = this.delay * BattleHelper.FPS;
                    d.damageExecute = this.warrior.msMasterSpell != null ? this.warrior.msMasterSpell.GetHitEffectCallBack(this.target, false) : null;
                    d.type = DamageType.TitanLaser;
                    this.target.ReceiveDamage(this.warrior, d);

                    this.attackCount = this.attackCount - 1;
                    if (this.attackCount <= 0) {
                        this.attackCount = null;
                    } else {
                        this.attackMarginFrame = BattleHelper.FPS * 0.5;
                    }

//                    --for client
//                    --self.battleManager.onWarPlaneSpell_Launch:Handle(self, self.attackCount)
//                    --for client end
                }
            }
            this.Update_Cast();
        }

        public boolean Execute() {
            this.target = this.targetArmy.sorter.popArray.get(0);

            if (this.target != null) {
                if (this.oneMoreLaser == null) {
                    this.oneMoreLaser = (WarPlaneSpell_LockLaser_OneMore) this.warrior.warPlaneSpells.get(WarPlaneSpellType.LockLaser_OneMore.id());
                }
                this.attackCount = 3;
                if (this.oneMoreLaser != null && this.battleRandom.Random(this.oneMoreLaser.oneMoreRate)) {
                    this.attackCount = this.attackCount + 1;
                }
                this.attackMarginFrame = BattleHelper.FPS * 0.5;
//                    --for client
//                    --self.battleManager.onWarPlaneSpell_Execute:Handle(self)
//                    --for client end
            }

            return true;
        }
    }

    public static class WarPlaneSpell_LockLaser_OneMore extends WarPlaneSpell_Default {
        public double oneMoreRate;
        public WarPlaneSpell_LockLaser_OneMore(int gid, Warrior warrior) {
            super(gid, warrior);
            this.oneMoreRate = 0;
        }

        public void RefreshByCount() {
            this.oneMoreRate = 0;
            TreeMap<Long, WarPlaneUserAttack> user2Attack = this.army.GetWarPlaneAttackRateData(this.player2Levels);
            for (Entry<Long, Integer> entry : this.player2Levels.entrySet()) {
                long userId = entry.getKey();
                int level = entry.getValue();
                double rate = user2Attack.get(userId).rate;
                double data = (this.levelConfigs.get(level).effects.get(0) / 1000d) * this.player2Rates.get(userId);
                oneMoreRate += rate * data;
            }
        }
    }

    public static class WarPlaneSpell_MS_Master extends WarPlaneSpell_Default {
        public double msRateSub;
        public double msRate;
        public List<Integer> buffGids;
        public TreeMap<Integer, Double> buffValues;
        public WarPlaneSpell_MS_Master(int gid, Warrior warrior) {
            super(gid, warrior);

            this.msRateSub = 0.75;
            this.msRate = 0;
            this.buffGids = Arrays.asList(50397461);
            this.buffValues = new TreeMap<>();
            this.buffValues.put(50397461, 1d);
        }

        public void RefreshByCount() {
            this.msRate = 0;
            TreeMap<Long, WarPlaneUserAttack> user2Attack = this.army.GetWarPlaneAttackRateData(this.player2Levels);
            for (Entry<Long, Integer> entry : this.player2Levels.entrySet()) {
                long userId = entry.getKey();
                int level = entry.getValue();
                double rate = user2Attack.get(userId).rate;
                double data = (this.levelConfigs.get(level).effects.get(0) / 1000d) * this.player2Rates.get(userId);
                msRate += rate * data;
            }
        }

        public DamageExecute GetHitEffectCallBack(Warrior target, boolean needSub) {
            final WarPlaneSpell_MS_Master self = this;
            return new DamageExecute() {
                @Override
                public void execute() {
                    double msRateSub = needSub ? self.msRateSub : 1;
                    if (self.battleRandom.Random(self.msRate * msRateSub)) {
                        target.buffManager.AddBuffMix(BattleGlobal.WarPlaneSpell_MS_BuffGid, self.buffGids, self.buffValues, (int) GetBanSkillBuffFrame(target), null);
//                            --for client
//                            --self.battleManager.onWarPlaneSpell_Launch:Handle(self, target)
//                            --for client end
                    }
                }
            };
        }
    }

    public static class WarPlaneSpell_MSCount_PlaneAttack extends WarPlaneSpell_Default {
        public double addAttack;
        public double countAttack;

        public WarPlaneSpell_MSCount_PlaneAttack(int gid, Warrior warrior) {
            super(gid, warrior);
            this.addAttack = 0;
            this.countAttack = 0;
        }

        public void RefreshByCount() {
            this.addAttack = 0;
            this.countAttack = 0;

            for (Entry<Long, Integer> entry : this.player2Levels.entrySet()) {
                long userId = entry.getKey();
                int level = entry.getValue();
                double addAttack = this.levelConfigs.get(level).effects.get(0) * this.player2Rates.get(userId);
                this.addAttack = this.addAttack + addAttack;

                double countAttack = this.levelConfigs.get(level).effects.get(1) * this.player2Rates.get(userId);
                this.countAttack = this.countAttack + countAttack;
            }

            this.addAttack = this.addAttack / 1000;
            this.countAttack = this.countAttack / 1000;
        }

        public double GetAttackAdd() {
            return 1 + this.addAttack + this.targetArmy.sorter.buffBanSkillCount * this.countAttack;
        }
    }
}
