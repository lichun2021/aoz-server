package com.camelgames.doomsdayserver.configs;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.TypeCount;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class VehicleTechConf extends MessageBase {
    int gid;
    int category;
    List<VehicleTechLevelConf> levelConfs;

    public static class VehicleTechLevelConf extends MessageBase {
        int atLv;
        int power;
        int needTime;
        int order;
        TypeCount effect;
        List<Reward> preBuildings = new ArrayList<Reward>();
        List<Reward> researchCost = new ArrayList<Reward>();

        @MessageField(name = "lv")
        public int getAtLv() {
            return atLv;
        }

        @MessageField(name = "power")
        public int getPower() {
            return power;
        }

        @MessageField(name = "tm")
        public int getNeedTime() {
            return needTime;
        }

        public List<Reward> getPreBuildings() {
            return preBuildings;
        }

        @MessageField(name = "pre_b")
        public List<Integer> getPerBuildingData() {
            return GameUtility.convertRewardTypeLevelList(preBuildings);
        }

        @MessageField(name = "eff")
        public TypeCount getEffect() {
            return effect;
        }

        @MessageField(name = "cost")
        public List<Reward> getResearchCost() {
            return researchCost;
        }

        @MessageField(name = "o")
        public int getOrder() {
            return order;
        }

        public VehicleTechLevelConf() {

        }

        public VehicleTechLevelConf(Row row) {
            this.atLv = ConfUtil.getDataLevel(row.getCellByName("level").getInt());
            this.power = row.getCellByName("fightPower").getInt(0);
            int costOil = row.getCellByName("costOil").getInt(0);
            int costIron = row.getCellByName("costIron").getInt(0);
            int costFood = row.getCellByName("costFood").getInt(0);
            int costRareEarth = row.getCellByName("costRareEarth").getInt(0);
            this.needTime = row.getCellByName("costTime").getInt(0);
            this.order = row.getCellByName("order").getInt(0);

            if (costOil > 0)
                researchCost.add(new Reward(GlobalType.oil.getId(), costOil));
            if (costFood > 0)
                researchCost.add(new Reward(GlobalType.food.getId(), costFood));
            if (costRareEarth > 0)
                researchCost.add(new Reward(GlobalType.rareEarth.getId(), costRareEarth));
            if (costIron > 0)
                researchCost.add(new Reward(GlobalType.iron.getId(), costIron));
            researchCost = Collections.unmodifiableList(researchCost);
            String preBuildStr = row.getCellByName("preBuilding").getString();
            ConfUtil.parseRewardWithLevel(preBuildStr, preBuildings);
            preBuildings = Collections.unmodifiableList(preBuildings);
            this.effect = ConfUtil.createTypeCount(row.getCellByName("effect").getString());
        }
    }

    public void init(Row row) {
        gid = row.getCellByName("gid").getInt();
        category = row.getCellByName("category").getInt(0);
    }

    public void addLvConf(Row row) {
        VehicleTechLevelConf lvConf = new VehicleTechLevelConf(row);
        if (levelConfs == null)
            levelConfs = new ArrayList<VehicleTechLevelConf>();
        levelConfs.add(lvConf);
    }

    @MessageField(name = "gid")
    public int getGid() {
        return gid;
    }

    @MessageField(name = "c")
    public int getTechCategory() {
        return category;
    }


    @MessageField(name = "lvs")
    public List<VehicleTechLevelConf> getLevelConfs() {
        return levelConfs;
    }

    public VehicleTechLevelConf getLevelConf(int level) {
        if (level >= 0 && level < levelConfs.size()) {
            return levelConfs.get(level);
        } else {
            return null;
        }
    }

}
