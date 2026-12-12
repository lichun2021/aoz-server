package com.camelgames.doomsdayserver.lua.server.BattleEngine.WarPlane;

import com.camelgames.doomsdayserver.lua.server.BattleEngine.Army;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Army.WarPlaneUserAttack;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.BaseSpell;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleHelper;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleManager;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleRandom;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.BattleConfig.WarriorPBConfig;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.BattleConfigManager;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.SoldierBuffConfig.SoldierBuff;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.WarPlaneTechConfigs.WarPlaneTechLevelConfig;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Warrior;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Warrior.DamageData;

import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.TreeMap;

public class WarPlaneSpell extends BaseSpell {
    public int gid;
    public Warrior warrior;
    public WarriorPBConfig warriorConfig;
    public Army army;
    public Army targetArmy;
    public BattleManager battleManager;
    public BattleRandom battleRandom;

    public TreeMap<Long, Integer> player2Levels;
    public TreeMap<Long, Double> player2Rates;

    public SoldierBuff buffConfig = null;
    public int buffGid;
    public int buffLastFrame;
    public List<Integer> effectGids;
    public TreeMap<Integer, Double> effectValues;

    public TreeMap<Integer, ? extends WarPlaneTechLevelConfig> levelConfigs;
    public double totalCD;
    public double spellTotalTime;
    public double spellDoTime;
    public boolean isSpellLaunch;
    public int currentFrame;
    public int spellPrepareCD;
    public double rate;
    public double randomRate;
    public int fightCount;
    public List<Warrior> targets;
    public boolean isAttackSide;
    public Long initPlayerID;
    public Double waitFrame;
    public double msRatePlus;


    public WarPlaneSpell(int gid, Warrior warrior) {
        this.gid = gid;
        this.warrior = warrior;
        this.warriorConfig = warrior.config;
        this.army = warrior.army;
        this.targetArmy = warrior.army.targetArmy;
        this.battleManager = warrior.battleManager;
        this.battleRandom = this.warrior.battleRandom;

        //--player id
        //--spell level
        this.player2Levels = new TreeMap<>();
        this.player2Rates = new TreeMap<>();
    }

    public void AddPlayer(long playerID, int level, Integer rate) {
        this.player2Levels.put(playerID, level);
        this.player2Rates.put(playerID, rate != null ? (1d + rate.doubleValue() / 1000d) : 1d);
    }

    public void RemovePlayer(long playerID) {
        this.player2Levels.remove(playerID);
    }

    public void RefreshByTitanCount() {
    }

    public void Update() {

    }

    public boolean Execute() {
        return false;
    }

    public void Clear() {

    }

    public void RefreshByCount() {

    }


    public void ParseBuffConfig(int buffGid) {
        this.buffConfig = BattleConfigManager.GetSoldierSkillBuffConfig(buffGid);
        this.buffGid = this.buffConfig.gid;
        this.effectGids = this.buffConfig.effectIdArray;
        this.buffLastFrame = (int) Math.round(this.buffConfig.lastFrame);
        if (Math.abs(this.buffLastFrame - this.buffConfig.lastFrame) > 1e-6) {
            throw new RuntimeException("buffGid=" + buffGid);
        }
        this.effectValues = new TreeMap<>();
    }

    public void RefreshByPopRate(Map<Long, Double> popRate) {
        if (this.buffConfig != null) {

            for (int gid: this.effectGids) {
                double effectValue = 0d;
                double [] buffConfighValueArray = this.buffConfig.effectValueArray.get(gid);
                for (Entry<Long, Integer> entry : this.player2Levels.entrySet()) {
                    long playerId = entry.getKey();
                    int level = entry.getValue();
                    double rate = popRate.get(playerId);
                    double data = buffConfighValueArray[level] * this.player2Rates.get(playerId); //Lua下标从1开始
                    effectValue += data * rate;
                }
                this.effectValues.put(gid, effectValue);
            }
        }
    }

    public void ParseCastData() {
        List<Double> castData = this.levelConfigs.get(0).castData; //配置下标是从0开始的,从策划配置看每一级的castData好像都一样
        this.totalCD = castData.get(0) * BattleHelper.FPS; //Lua下标从1开始
        double spellPrepareCDDouble = castData.get(1) * BattleHelper.FPS;//Lua下标从1开始
        this.spellPrepareCD = (int) Math.round(spellPrepareCDDouble);
        if (Math.abs(this.spellPrepareCD - spellPrepareCDDouble) > 1e-5) { //后面有this.currentFrame==this.spellPrepareCD的判断，为了减少浮点误差，所以做强转
            throw new RuntimeException("TitanSpell init error! gid=" + this.gid);
        }
        this.spellTotalTime = castData.get(2) * BattleHelper.FPS; //Lua下标从1开始
        this.spellDoTime = castData.get(3) * BattleHelper.FPS; //Lua下标从1开始

        this.currentFrame = 0;
        this.isSpellLaunch = false;
    }

    public void Update_Cast() {
        if (!this.isSpellLaunch) {
            if (this.currentFrame >= this.spellPrepareCD) {
                //--launch spell
                this.isSpellLaunch = this.warrior.buff_banSkill ? true : this.Execute();
            } else {
                this.currentFrame = this.currentFrame + 1;
            }
        } else {
            this.currentFrame = this.currentFrame + 1;
            if (this.currentFrame >= this.totalCD) {
                this.currentFrame = 0;
                this.isSpellLaunch = false;
            }
        }
    }

    public static class WarPlaneSpell_Default extends WarPlaneSpell {

        public WarPlaneSpell_Default(int gid, Warrior warrior) {
            super(gid, warrior);
            this.levelConfigs = BattleConfigManager.GetWarPlaneTechConfigByGid(this.gid).configs;
        }

        public void RefreshByCount() {
            this.damageRate = 0;
            TreeMap<Long, WarPlaneUserAttack> user2Attack = this.army.GetWarPlaneAttackRateData(this.player2Levels);
            for (Entry<Long, Integer> entry : this.player2Levels.entrySet()) {
                long userId = entry.getKey();
                int level = entry.getValue();
                double rate = user2Attack.get(userId).rate;
                double data = (this.levelConfigs.get(level).effects.get(0) / 1000d) * this.player2Rates.get(userId);
                this.damageRate += rate * data;
            }
        }
    }

    public static class WarPlaneSpell_DefaultAttack extends WarPlaneSpell_Default {

        public WarPlaneSpell_DefaultAttack(int gid, Warrior warrior) {
            super(gid, warrior);
            this.damageRate = 0;
        }
    }

    public static class WarPlaneSpell_AttackTwoMore extends WarPlaneSpell_Default {

        public WarPlaneSpell_AttackTwoMore(int gid, Warrior warrior) {
            super(gid, warrior);
            this.damageRate = 0;
            this.rate = 0.3;
            this.fightCount = 2;
        }

        public boolean Execute() {
            this.fightCount--;
            if (this.fightCount <= 0) {
                this.fightCount = 2;
                if (this.battleRandom.Random(this.rate)) {
                    this.targets = this.targetArmy.GetRandomTargetByCount(2, false);

                    for (Warrior target : this.targets) {
                        DamageData d = new DamageData("WarPlaneSpell_AttackTwoMore", target.battleManager.frameCount);
                        d.damage = this.warrior.GetDamageData(target, true) * this.damageRate;
                        d.delay = 0.5 * BattleHelper.FPS;
                        target.ReceiveDamage(this.warrior, d);
                        // -- for client
                        // -- self.battleManager.onWarPlaneSpell_Launch:Handle(self)
                        // -- for client
                    }
                }
            }
            return false;
        }
    }

    public static class WarPlaneSpell_AttackCrit extends WarPlaneSpell_Default {

        public WarPlaneSpell_AttackCrit(int gid, Warrior warrior) {
            super(gid, warrior);
            this.randomRate = 0;
        }

        @Override
        public void RefreshByCount() {
            this.randomRate = 0;
            TreeMap<Long, WarPlaneUserAttack> user2Attack = this.army.GetWarPlaneAttackRateData(this.player2Levels);
            for (Entry<Long, Integer> entry : this.player2Levels.entrySet()) {
                long userId = entry.getKey();
                int level = entry.getValue();
                double rate = user2Attack.get(userId).rate;
                double data = (this.levelConfigs.get(level).effects.get(0) / 1000d) * this.player2Rates.get(userId);
                this.randomRate += rate * data;
            }
        }
    }

}
