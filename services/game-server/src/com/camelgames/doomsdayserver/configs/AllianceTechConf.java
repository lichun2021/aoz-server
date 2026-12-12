package com.camelgames.doomsdayserver.configs;

import java.util.List;

import org.msgpack.annotation.Message;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class AllianceTechConf extends MessageBase {
    int gid;
    int buildGid;
    String icon;
    List<AllianceTechLevelConf> levelConfs;

    public void init(Row row) {
        gid = row.getCellByName("gid").getInt();
        buildGid = row.getCellByName("buildGid").getInt();
        icon = row.getCellByName("icon").getString();
    }

    public void addAllianceTechLvConf(Row row) {
        AllianceTechLevelConf conf = new AllianceTechLevelConf(row);
        if (levelConfs == null)
            levelConfs = Lists.newArrayList();
        levelConfs.add(conf);
    }

    @Message
    public static class AllianceTechLevelConf extends MessageBase {

        int level;
        int xp;
        int needResourceGid;
        int singleDonateRes;
        int singleDonateMojo;
        int effGid;
        int effValue;
        int minDonateLevel;

        public AllianceTechLevelConf() {

        }

        public AllianceTechLevelConf(Row row) {
            this.level = ConfUtil.getDataLevel(row.getCellByName("level").getInt());
            this.xp = row.getCellByName("xp").getInt(0);
            this.needResourceGid = row.getCellByName("needResource").getInt(0);
            this.singleDonateRes = row.getCellByName("singleDonateRes").getInt(0);
            this.singleDonateMojo = row.getCellByName("singleDonateMojo").getInt(0);
            this.effGid = row.getCellByName("effGid").getInt(0);
            this.effValue = row.getCellByName("effValue").getInt(0);
            this.minDonateLevel = row.getCellByName("minDonateLevel").getInt(0);
        }

        @MessageField(name = "lvl")
        public int getLevel() {
            return this.level;
        }

        @MessageField(name = "xp")
        public int getXp() {
            return xp;
        }

        @MessageField(name = "nr")
        public int getNeedResourceGid() {
            return needResourceGid;
        }

        @MessageField(name = "sdr")
        public int getSingleDonateRes() {
            return singleDonateRes;
        }

        @MessageField(name = "sdm")
        public int getSingleDonateMojo() {
            return singleDonateMojo;
        }

        @MessageField(name = "eg")
        public int getEffGid() {
            return effGid;
        }

        @MessageField(name = "ev")
        public int getEffValue() {
            return effValue;
        }

        @MessageField(name = "mdl")
        public int getMinDonateLevel() {
            return minDonateLevel;
        }

    }

    @MessageField(name = "gid")
    public int getGid() {
        return gid;
    }

    @MessageField(name = "bg")
    public int getBuildGid() {
        return buildGid;
    }

    @MessageField(name = "lcf")
    public List<AllianceTechLevelConf> getLevelConfs() {
        return levelConfs;
    }

    public AllianceTechLevelConf getLevelConf(int level) {
        if (level >= 0 && level < levelConfs.size()) {
            return levelConfs.get(level);
        } else {
            return null;
        }
    }

    @MessageField(name = "icon")
    public String getIcon() {
        return icon;
    }

}
