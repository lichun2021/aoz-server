package com.camelgames.doomsdayserver.configs;

import java.util.List;
import java.util.Map;

import org.apache.commons.lang.StringUtils;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

public class PveConf extends MessageBase {

    private int level;
    private List<PveLevelConf> levelConfs = Lists.newArrayList();

    public PveConf() {

    }

    public void init(Row row) {
        this.level = row.getCellByName("gid").getInt() / 100;
    }

    public static class PveLevelConf extends MessageBase {

        private int gid;
        private int minLevel;
        private List<Integer> building = Lists.newArrayList();
        private int distance;
        private int aliveTime;
        private Map<Integer, Integer> soldiersPool = Maps.newHashMap();
        private List<Reward> rewrads = Lists.newArrayList();
        private int soldierPower;
        private int soldierCount;
        private List<Reward> totalRewards = Lists.newArrayList();

        public void init(Row row) {
            this.gid = row.getCellByName("gid").getInt();
            this.minLevel = ConfUtil.getDataLevel(row.getCellByName("minLevel").getInt());

            this.distance = row.getCellByName("distance").getInt();
            this.aliveTime = row.getCellByName("aliveTime").getInt();

            List<Integer> buildingList = GameUtility.convertStringToList(row.getCellByName("building").getString(), Integer.class);
            for (int index = 0; index < buildingList.size(); index += 2) {
                int gid = buildingList.get(index);
                int level = ConfUtil.getDataLevel(buildingList.get(index + 1));
                this.building.add(gid);
                this.building.add(level);
            }
            String soldierStr = row.getCellByName("soldiersPool").getString();
            if (StringUtils.isNotBlank(soldierStr) && !soldierStr.equals("0")) {
                soldiersPool = GameUtility.convertListStringToMap(soldierStr.replace(';', ','));
                soldierPower = WarriorConfManager.getInstance().getWarriorPower(soldiersPool);
                soldierCount = WarriorConfManager.getInstance().getWarriorCount(soldiersPool);
            }
            this.rewrads = ConfUtil.parseRewardStr(row.getCellByName("reward").getString());
            String totalRewardsStr = row.getCellByName("total_reward").getString();
            if (!StringUtils.isEmpty(totalRewardsStr)) {
                this.totalRewards = ConfUtil.parseRewardStr(totalRewardsStr);
            }
        }

        @MessageField(name = "g")
        public int getGid() {
            return gid;
        }

        @MessageField(name = "l")
        public int getMinLevel() {
            return minLevel;
        }

        public List<Integer> getBuilding() {
            return building;
        }

        public int getDistance() {
            return distance;
        }

        public int getAliveTime() {
            return aliveTime;
        }

        public Map<Integer, Integer> getSoldiersPool() {
            return soldiersPool;
        }

        @MessageField(name = "r")
        public List<Reward> getRewrads() {
            return rewrads;
        }

        @MessageField(name = "s_pow")
        public int getSoldierPower() {
            return soldierPower;
        }

        @MessageField(name = "s_c")
        public int getSoldierCount() {
            return soldierCount;
        }

        @MessageField(name = "tr")
        public List<Reward> getTotalRewards() {
            return this.totalRewards.size() == 0 ? null : totalRewards;
        }

        @MessageField(name = "s_o")
        public List<Integer> getSoliderStr() {
            return GameUtility.convertMapToIntList(this.soldiersPool);
        }

    }

    public void addLevelConf(Row row) {
        PveLevelConf lvConf = new PveLevelConf();
        lvConf.init(row);
        levelConfs.add(lvConf);
    }

    @MessageField(name = "l")
    public int getLevel() {
        return level;
    }

    @MessageField(name = "lvs")
    public List<PveLevelConf> getLevelConfs() {
        return levelConfs;
    }

}
