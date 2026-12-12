package com.camelgames.doomsdayserver.configs;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang.StringUtils;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

public class NpcConf extends MessageBase {
    int gid;
    int level;
    int xp;
    int type;

    List<NpcReward> normalRewards = Lists.newArrayList();
    NpcReward territoryRewards;

    List<Reward> firstKillRewards = Lists.newArrayList();
    Integer fightCount;
    Integer fightItemGid;
    Map<Integer, Integer> soldiers = Maps.newHashMap();
    int soldierPower;
    int populationCount;

    public NpcConf() {
    }

    public NpcConf(Row row) {
        gid = row.getCellByName("gid").getInt();
        level = ConfUtil.getDataLevel(row.getCellByName("lv").getInt());
        xp = row.getCellByName("xp").getInt(0);
        type = row.getCellByName("type").getInt(1);

        for (int index = 1; index <= 10; index++) {
            String itemStr = row.getCellByName("normalReward" + index).getString();
            String countStr = row.getCellByName("Reward" + index + "Probability").getString();
            normalRewards.add(new NpcReward(itemStr, countStr));
        }

        String territoryRewardsItemStr = row.getCellByName("territoryReward").getString();
        String territoryRewardsCountStr = row.getCellByName("TerProbability").getString();
        territoryRewards = new NpcReward(territoryRewardsItemStr, territoryRewardsCountStr);

        String rewardStr = row.getCellByName("firstKillReward").getString();
        if (StringUtils.isNotBlank(rewardStr) && !rewardStr.equals("0")) {
            firstKillRewards = ConfUtil.parseRewardStr(row.getCellByName("firstKillReward").getString());
        }
        fightCount = row.getCellByName("fightCount").getInt(0);
        if (fightCount == 0) {
            fightCount = null;
        }
        fightItemGid = row.getCellByName("fightItemGid").getInt(0);
        if (fightItemGid == 0) {
            fightItemGid = null;
        }
        String soldierStr = row.getCellByName("soldiers").getString();
        if (StringUtils.isNotBlank(soldierStr) && !soldierStr.equals("0")) {
            soldiers = GameUtility.convertListStringToMap(soldierStr.replace(';', ','));
            soldiers = WarriorConfManager.getInstance().converPopToCountMap(soldiers);
            soldierPower = WarriorConfManager.getInstance().getWarriorPower(soldiers);
            populationCount = WarriorConfManager.getInstance().getWarriorPopulation(soldiers);
        }

        for (NpcReward temp : this.normalRewards) {
            this.normalRewardsForClient.addAll(temp.getAllRewards());
        }

        this.territoryRewardsForClient.addAll(territoryRewards.getAllRewards());
    }

    public int getGid() {
        return gid;
    }

    public int getLevel() {
        return level;
    }

    private List<Reward> territoryRewardsForClient = Lists.newArrayList();
    private List<Reward> normalRewardsForClient = Lists.newArrayList();

    // @MessageField(name = "rew")
    public List<Reward> getNormalRewards() {
        return Collections.unmodifiableList(this.normalRewardsForClient);
    }

    // @MessageField(name = "rew2")
    public List<Reward> getTerritoryRewards() {
        return Collections.unmodifiableList(this.territoryRewardsForClient) ;
    }

    // @MessageField(name = "f_rew")
    public List<Reward> getFirstKillRewards() {
        return Collections.unmodifiableList(this.firstKillRewards);
    }

    // @MessageField(name = "f_c")
    public Integer getFightCount() {
        return fightCount;
    }

    public int getFightItemGid() {
        return fightItemGid;
    }

    @MessageField(name = "s_pow")
    public int getSoldierPower() {
        return this.soldierPower;
    }

    @MessageField(name = "s_c")
    public int getPopulationCount() { //向上取整100对齐，主要就是显示方便，没有别的含义
        return ((this.populationCount - 1) / 100 + 1) * 100;
    }

    @MessageField(name = "xp")
    public int getXp() {
        return xp;
    }

    @MessageField(name = "nt")
    public int getType() {
        return this.type;
    }

    public Map<Integer, Integer> getSoldiers() {
        return Collections.unmodifiableMap(soldiers);
    }

    public List<Reward> getRandomNormalRewards() {
        List<Reward> ret = new ArrayList<Reward>();
        for (NpcReward temp : this.normalRewards) {
            ret.addAll(temp.randomReward());
        }
        return ret;
    }

    public List<Reward> getRandomTerritoryRewards() {
        return this.territoryRewards.randomReward();
    }

    public int getSoldierGid() {
        for (Integer key : soldiers.keySet()) {
            return key;
        }
        return -1;
    }

}
