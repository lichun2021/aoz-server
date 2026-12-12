package com.camelgames.doomsdayserver.configs;

import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class DiamondConf extends MessageBase {

    int gid;
    int rank;
    int group;
    int type;
    int level;
    int upgradeGid;
    List<Integer> effects = Lists.newArrayList();
    List<Integer> upgradeCost = Lists.newArrayList();
    List<Integer> returnList = Lists.newArrayList();
    List<Reward> composeCost = Lists.newArrayList();

    int fightPower;

    public DiamondConf() {

    }

    public DiamondConf(Row row) {
        this.gid = row.getCellByName("gid").getInt();
        this.rank = ConfUtil.getDataLevel(row.getCellByName("rank").getInt());
        this.group =  row.getCellByName("group").getInt();
        this.type =  row.getCellByName("type").getInt();
        this.level = ConfUtil.getDataLevel(row.getCellByName("level").getInt());
        this.upgradeGid = row.getCellByName("upgradeGid").getInt();
        for (int i = 1; i <= 3; i++) {
            List<Integer> effList = GameUtility.convertStringToList(row.getCellByName("eff" + i).getString(), Integer.class);
            if (effList.size() > 0 && effList.get(0) != 0)
                this.effects.addAll(effList);
        }
        this.upgradeCost = GameUtility.convertStringToList(row.getCellByName("upgradeCost").getString(),Integer.class);
        this.returnList = GameUtility.convertStringToList(row.getCellByName("return").getString(),Integer.class);
        this.composeCost = ConfUtil.parseRewardStr(row.getCellByName("composeCost").getString());
        this.fightPower = row.getCellByName("fightPower").getInt(0);
    }

    @MessageField(name = "gid")
    public int getGid() {
        return gid;
    }

    public void setGid(int gid) {
        this.gid = gid;
    }
    
    @MessageField(name = "rank")
    public int getRank() {
        return rank;
    }

    public void setRank(int rank) {
        this.rank = rank;
    }
    
    @MessageField(name = "gr")
    public int getGroup() {
        return group;
    }

    public void setGroup(int group) {
        this.group = group;
    }
    
    @MessageField(name = "type")
    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }
    
    @MessageField(name = "lv")
    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }
    
    @MessageField(name = "up_gid")
    public int getUpgradeGid() {
        return upgradeGid;
    }

    public void setUpgradeGid(int upgradeGid) {
        this.upgradeGid = upgradeGid;
    }
    
    @MessageField(name = "effs")
    public List<Integer> getEffects() {
        return effects;
    }

    public void setEffects(List<Integer> effects) {
        this.effects = effects;
    }
    
    @MessageField(name = "up_cost")
    public List<Integer> getUpgradeCost() {
        return upgradeCost;
    }

    public void setUpgradeCost(List<Integer> upgradeCost) {
        this.upgradeCost = upgradeCost;
    }
    
    @MessageField(name = "re")
    public List<Integer> getReturnList() {
        return returnList;
    }

    public void setReturnList(List<Integer> returnList) {
        this.returnList = returnList;
    }

    @MessageField(name = "f_p")
    public int getFightPower() {
        return fightPower;
    }

    public void setFightPower(int fightPower) {
        this.fightPower = fightPower;
    }
    
    @MessageField(name = "co_c")
    public List<Reward> getComposeCost() {
        return composeCost;
    }

    public void setComposeCost(List<Reward> composeCost) {
        this.composeCost = composeCost;
    }

}
