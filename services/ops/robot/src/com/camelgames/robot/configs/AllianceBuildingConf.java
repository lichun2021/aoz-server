package com.camelgames.robot.configs;

import java.util.ArrayList;
import java.util.List;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.configs.AllianceBuildingHonourConf;
import com.camelgames.doomsdayserver.configs.AllianceBuildingLevelConf;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class AllianceBuildingConf extends MessageBase {
    public static enum DestroyType {
        waitRecover, destory
    }

    int gid;
    int territoryRange;
    int functionRange;
    int hp;
    int recoverTime;
    int levelUpFactor;
    boolean canDemolish;

    List<AllianceBuildingLevelConf> levelConfs = null;
    
    AllianceBuildingHonourConf honourConf = null;

    public void init(Row row) {
        gid = row.getCellByName("gid").getInt();
        canDemolish = ConfUtil.getDataBoolean(row.getCellByName("canDemolish").getInt());
        functionRange = row.getCellByName("functionRange").getInt(0);
        territoryRange = row.getCellByName("territoryRange").getInt(0);
        if (functionRange == 0) {
            functionRange = territoryRange;
        } else {
            territoryRange = functionRange;
        }
        hp = row.getCellByName("hp").getInt();
        recoverTime = row.getCellByName("recoverTime").getInt(0);
        levelUpFactor = row.getCellByName("levelUpFactor").getInt(0);
    }

    public void addLevelConf(AllianceBuildingLevelConf conf) {
        if (levelConfs == null) {
            levelConfs = new ArrayList<AllianceBuildingLevelConf>();
        }
        Assertion.isTrue(levelConfs.size() == conf.getLevel(), "alliance building leve conf config error!gid=%d, level=%d", conf.getGid(), conf.getLevel());
        levelConfs.add(conf);
    }

    public boolean canDemolish() {
        return canDemolish;
    }

    public int getLevelUpFactor() {
        return levelUpFactor;
    }

    @MessageField(name = "gid")
    public int getGid() {
        return gid;
    }

    @MessageField(name = "terr_r")
    public int getTerritoryRange() {
        return territoryRange;
    }

    @MessageField(name = "func_r")
    public int getFunctionRange() {
        return functionRange;
    }

    @MessageField(name = "hp")
    public int getHp() {
        return hp;
    }

    @MessageField(name = "rec_t")
    public int getRecoverTime() {
        return recoverTime;
    }

    @MessageField(name = "lv_conf")
    public List<AllianceBuildingLevelConf> getLevelConfs() {
        return levelConfs;
    }

    public AllianceBuildingLevelConf getLevelConf(int level) {
        if (levelConfs != null && level >= 0 && level < levelConfs.size()) {
            return levelConfs.get(level);
        } else {
            return null;
        }
    }

    public int getMaxLevel() {
        return levelConfs != null && levelConfs.size() > 0 ? levelConfs.size() - 1 : 0;
    }
    
    @MessageField(name = "honour")
    public AllianceBuildingHonourConf getHonourConf() {
        return honourConf;
    }

    public void setHonourConf(AllianceBuildingHonourConf honourConf) {
        this.honourConf = honourConf;
    }
    
}
