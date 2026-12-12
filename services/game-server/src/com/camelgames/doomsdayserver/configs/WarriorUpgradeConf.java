package com.camelgames.doomsdayserver.configs;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class WarriorUpgradeConf extends MessageBase {

    private int gid;
    private int upgradeGid;
    private int level;
    private List<Reward> costs = Lists.newArrayList();
    private int recruitTime;
    private List<Reward> preBuildings = Lists.newArrayList();
    private int intimacySumLv;

    public WarriorUpgradeConf() {

    }

    public void init(Row row) {
        this.gid = row.getCellByName("gid").getInt();
        this.upgradeGid = row.getCellByName("upgradeGid").getInt(0);
        this.level = ConfUtil.getDataLevel(row.getCellByName("level").getInt());
        int glory = row.getCellByName("costGlory").getInt(0);
        if (glory > 0) {
            this.costs.add(new Reward(GlobalType.guardianXp.getId(), glory));
        }
        int food = row.getCellByName("costFood").getInt(0);
        if (food > 0) {
            this.costs.add(new Reward(GlobalType.food.id(), food));
        }
        int oil = row.getCellByName("costOil").getInt(0);
        if (oil > 0) {
            this.costs.add(new Reward(GlobalType.oil.id(), oil));
        }
        int iron = row.getCellByName("costIron").getInt(0);
        if (iron > 0) {
            this.costs.add(new Reward(GlobalType.iron.id(), iron));
        }
        int rareEarth = row.getCellByName("costRareEarth").getInt(0);
        if (rareEarth > 0) {
            this.costs.add(new Reward(GlobalType.rareEarth.id(), rareEarth));
        }
        this.recruitTime = row.getCellByName("recruitTime").getInt(0);
        int recruitBuilding = row.getCellByName("recruitBuilding").getInt(0);
        int recruitLevel = ConfUtil.getDataLevel(row.getCellByName("buildingLevel").getInt(0));
        if (recruitBuilding > 0) {
            preBuildings.add(new Reward(recruitBuilding, recruitLevel, 0));
        }
        this.intimacySumLv = row.getCellByName("IntimacySumLv").getInt(0);
    }

    @MessageField(name = "g")
    public int getGid() {
        return gid;
    }

    @MessageField(name = "ug")
    public int getUpgradeGid() {
        return upgradeGid;
    }

    public int getLevel() {
        return level;
    }

    @MessageField(name = "c")
    public List<Reward> getCosts() {
        return costs;
    }

    @MessageField(name = "rt")
    public int getRecruitTime() {
        return recruitTime;
    }

    @MessageField(name = "p")
    public List<Reward> getPreBuildings() {
        return preBuildings;
    }
    
    @MessageField(name = "inti_s_l")
    public int getIntimacySumLv() {
        return intimacySumLv;
    }


}
