package com.camelgames.doomsdayserver.configs;

import java.util.List;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class RemKillBaseConf extends MessageBase {

    private int gid;
    private int levelMin;
    private int levelMax;
    private int count;
    private List<Reward> displayRewards = Lists.newArrayList();

    private List<RemKillLevelConf> levelConfs = Lists.newArrayList();

    public RemKillBaseConf() {


    }
    public void init(Row row) {
        this.gid = row.getCellByName("id").getInt(0);
        this.levelMin = ConfUtil.getDataLevel(row.getInt("levelMin"));
        this.levelMax = ConfUtil.getDataLevel(row.getInt("levelMax"));
        this.count = row.getInt("times");
        ConfUtil.parseRewardWithLevel(row.getString("reward"), this.displayRewards);
    }

    public void addLevelConf(RemKillLevelConf conf) {
        Assertion.isTrue(levelConfs.size() == conf.getStage(), "instance level conf error!instance=%d, stage=%d", gid, conf.getStage());
        levelConfs.add(conf);
    }


    @MessageField(name = "gid")
    public int getGid() {
        return gid;
    }

    @MessageField(name = "c")
    public int getCount() {
        return count;
    }

    @MessageField(name = "m_lv")
    public int getLevelMin() {
        return levelMin;
    }

    public int getLevelMax() {
        return levelMax;
    }

    @MessageField(name = "r")
    public List<Reward> getDisplayRewards() {
        return displayRewards;
    }

    @MessageField(name = "lvs")
    public List<RemKillLevelConf> getLevelConfs() {
        return levelConfs;
    }
}
