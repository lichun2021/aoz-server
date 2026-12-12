package com.camelgames.doomsdayserver.configs;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.google.common.collect.Lists;

public class AllianceStoreConf extends MessageBase {

    int gid;
    List<AllianceStoreLevelConf> levelConfs = Lists.newArrayList();

    public static class AllianceStoreLevelConf extends MessageBase {
        int lvl;
        int xp; // 联盟荣誉
        int score;// 联盟积分

        public void init(Row row) {
            lvl = ConfUtil.getDataLevel(row.getCellByName("level").getInt());
            xp = row.getCellByName("xp").getInt(0);
            score = row.getCellByName("score").getInt(0);
        }

        public int getLvl() {
            return lvl;
        }

        public int getXp() {
            return xp;
        }

        public int getScore() {
            return score;
        }

    }

    public void init(Row row) {
        gid = row.getCellByName("gid").getInt();
    }

    public int getGid() {
        return gid;
    }

    public List<AllianceStoreLevelConf> getLevelConfs() {
        return levelConfs;
    }

    public void addLevelConf(Row row) {
        AllianceStoreLevelConf lvlConf = new AllianceStoreLevelConf();
        lvlConf.init(row);
        this.levelConfs.add(lvlConf);
    }

    public AllianceStoreLevelConf getByLevel(int level) {
        for (AllianceStoreLevelConf conf : this.levelConfs) {
            if (conf.lvl == level)
                return conf;
        }
        return null;
    }

}
