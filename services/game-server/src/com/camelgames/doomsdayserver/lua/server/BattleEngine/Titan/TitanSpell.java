package com.camelgames.doomsdayserver.lua.server.BattleEngine.Titan;

import com.camelgames.doomsdayserver.lua.server.BattleEngine.Army;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Army.TitanUserAttack;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.BaseSpell;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleGlobal.DWarriorType;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleHelper;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleManager;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleRandom;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.BattleConfig.WarriorPBConfig;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.BattleConfigManager;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.SoldierBuffConfig.SoldierBuff;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Configs.TitanTechConfigs.TitanTechBase;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Warrior;

import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.TreeMap;

public class TitanSpell extends BaseSpell {
    public int gid;
    public Warrior warrior;
    public WarriorPBConfig warriorConfig;
    public Army army;
    public Army targetArmy;
    public BattleManager battleManager;
    public TreeMap<Integer, ? extends TitanTechBase> levelConfigs;
    public BattleRandom battleRandom;
    public TreeMap<Long, Integer> player2Levels;
    public TreeMap<Long, Double> player2Rates;
    public SoldierBuff buffConfig = null;
    public int buffGid;
    public int buffLastFrame;
    public boolean isSpellLaunch;
    public int currentFrame;
    public int spellPrepareCD;
    public double totalCD;
    public double spellTotalTime;
    public double spellDoTime;
    public List<Integer> effectGids;
    public TreeMap<Integer, Double> effectValues;
    public TitanSpell_Plus plusSpell = null;
    public TitanSpell targetSpell = null;
    
    public SoldierBuff buffConfig2 = null;
    public int buffGid2;
    public List<Integer> effectGids2;
    public int buffLastFrame2;
    public TreeMap<Integer, Double> effectValues2;
    
    public TitanSpell_Equip equipSpell = null;
    public TitanSpell_Equip equipSpell2 = null;
    
    public TitanSpell(int gid, Warrior warrior) {
        this.gid = gid;
        this.warrior = warrior;
        this.warriorConfig = warrior.config;

        this.army = warrior.army;
        this.targetArmy = warrior.army.targetArmy;
        this.battleManager = warrior.battleManager;

        this.battleRandom = this.battleManager.battleRandom;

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
    
    //-- buff spell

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
            /* 直接翻译Lua的实现，相当于 一个  playerCount * effectGid Count的二维循环，在大规模战斗的时候playerCount远高于effectGid Count的数量，优化的时候把循环倒过来
            //--buff
            for (int gid: this.effectGids) {
                this.effectValues.put(gid,0d);
            }

            for (Entry<Long, Integer> entry : this.player2Levels.entrySet()) {
                long playerId = entry.getKey();
                int level = entry.getValue();

                double rate = popRate.get(playerId);
                for (int gid : this.effectGids) {
                    double data = this.buffConfig.effectValueArray.get(gid)[level] * this.player2Rates.get(playerId); //Lua下标从1开始
                    this.effectValues.put(gid, this.effectValues.get(gid) + data * rate);
                }
            }
             */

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
        this.RefreshByPopRate2(popRate);
    }
    
    //--buff spell extra
    public void ParseBuffConfig2(int buffGid) {
        this.buffConfig2 = BattleConfigManager.GetSoldierSkillBuffConfig(buffGid);
        this.buffGid2 = this.buffConfig2.gid;
        this.effectGids2 = this.buffConfig2.effectIdArray;
        this.buffLastFrame2 = (int) Math.round(this.buffConfig2.lastFrame);
        if (Math.abs(this.buffLastFrame2 - this.buffConfig2.lastFrame) > 1e-6) {
            throw new RuntimeException("buffGid=" + buffGid);
        }
        this.effectValues2 = new TreeMap<>();
    }
    
    public void RefreshByPopRate2(Map<Long, Double> popRate) {
        if (this.buffConfig2 != null) {
            for (int gid : this.effectGids2) {
                this.effectValues2.put(gid, 0d);
            }

            for (Entry<Long, Integer> entry : this.player2Levels.entrySet()) {
                long playerId = entry.getKey();
                int level = entry.getValue();
                double rate = popRate.get(playerId);
                for (int gid : this.effectGids2) {
                    double data = this.buffConfig2.effectValueArray.get(gid)[level] * this.player2Rates.get(playerId); //Lua下标从1开始
                    this.effectValues2.put(gid, this.effectValues2.get(gid) + data * rate);
                }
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
    
    //---@class TitanSpell_Default : TitanSpell
    public static class TitanSpell_Default extends TitanSpell {
        public TitanSpell_Default(int gid, Warrior warrior) {
            super(gid, warrior);
            this.levelConfigs = BattleConfigManager.GetTitanTechConfigByGid(this.gid).configs;
        }
    }
    
    //---@class TitanSpell_DefaultAttack : TitanSpell

    public static class TitanSpell_DefaultAttack extends TitanSpell_Default {

        public TitanSpell_DefaultAttack(int gid, Warrior warrior) {
            super(gid, warrior);
            this.damageRate = 0;
        }

        @Override
        public void RefreshByTitanCount() {
            this.damageRate = 0;
            TreeMap<DWarriorType, TreeMap<Long, TitanUserAttack>> titan2Attacks = this.army.GetTitanAttackRateData(this.player2Levels);
            for (Entry<Long, Integer> entry : this.player2Levels.entrySet()) {
                long userId = entry.getKey();
                int level = entry.getValue();
                double rate = titan2Attacks.get(this.warriorConfig.wtype).get(userId).rate;
                double data = (this.levelConfigs.get(level).effects.get(0) / 1000d) * this.player2Rates.get(userId); //Lua下标从1开始
                this.damageRate = this.damageRate + rate * data;
            }
        }
    }
}
