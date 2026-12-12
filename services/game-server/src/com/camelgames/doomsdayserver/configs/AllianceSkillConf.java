package com.camelgames.doomsdayserver.configs;

import java.util.List;

import org.msgpack.annotation.Message;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class AllianceSkillConf extends MessageBase {
    int gid;
    int skillType;
    List<AllianceSkillLevelConf> levelConfs;

    public void init(Row row) {
        gid = row.getCellByName("gid").getInt();
        skillType = row.getCellByName("skillType").getInt();
    }

    public void addAllianceSkillLevelConf(Row row) {
        AllianceSkillLevelConf conf = new AllianceSkillLevelConf(row);
        if (levelConfs == null)
            levelConfs = Lists.newArrayList();
        levelConfs.add(conf);
    }

    @MessageField(name = "gid")
    public int getGid() {
        return gid;
    }

    @MessageField(name = "lcf")
    public List<AllianceSkillLevelConf> getLevelConfs() {
        return levelConfs;
    }

    @MessageField(name = "t")
    public int getSkillType() {
        return skillType;
    }

    public AllianceSkillLevelConf getLevelConf(int level) {
        if (level >= 0 && level < levelConfs.size()) {
            return levelConfs.get(level);
        } else {
            return null;
        }
    }

    public int getMaxLevel() {
        return levelConfs.size() - 1;
    }

    @Message
    public static class AllianceSkillLevelConf extends MessageBase {

        int level;
        int effectId;
        int effectValue;
        int effectTime;
        int coolDown;
        int costPoints;
        int xp;

        public AllianceSkillLevelConf() {

        }

        public AllianceSkillLevelConf(Row row) {
            level = ConfUtil.getDataLevel(row.getCellByName("level").getInt());
            xp = row.getCellByName("xp").getInt(0);
            effectId = row.getCellByName("effectId").getInt(0);
            effectValue = row.getCellByName("effectValue").getInt(0);
            effectTime = row.getCellByName("effectTime").getInt();
            coolDown = row.getCellByName("coolDown").getInt();
            costPoints = row.getCellByName("costPoints").getInt();
            xp = row.getCellByName("xp").getInt();
        }

        @MessageField(name = "l")
        public int getLevel() {
            return level;
        }

        @MessageField(name = "eid")
        public int getEffectId() {
            return effectId;
        }

        @MessageField(name = "ev")
        public int getEffectValue() {
            return effectValue;
        }

        @MessageField(name = "et")
        public int getEffectTime() {
            return effectTime;
        }

        @MessageField(name = "cd")
        public int getCoolDown() {
            return coolDown;
        }

        @MessageField(name = "cp")
        public int getCostPoints() {
            return costPoints;
        }

        @MessageField(name = "xp")
        public int getXp() {
            return xp;
        }

        public int getEffectSecond() {
            return effectTime * 60;
        }

        public int getCoolDownSecond() {
            return coolDown * 60;
        }
    }

    public AllianceSkillLevelConf getLevelConfig(int level) {
        for (AllianceSkillLevelConf lc : this.levelConfs) {
            if (lc.level == level) {
                return lc;
            }
        }
        return null;
    }
}
