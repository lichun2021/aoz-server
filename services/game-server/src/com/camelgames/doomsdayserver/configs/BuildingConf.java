package com.camelgames.doomsdayserver.configs;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.msgpack.annotation.Message;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCErrorType;
import com.google.common.collect.Lists;

public class BuildingConf extends MessageBase {

    @Message
    public static class BuildingEffect extends MessageBase {
        int effectGid;
        int value;

        @MessageField(name = "eff")
        public int getEffectGid() {
            return effectGid;
        }

        @MessageField(name = "val")
        public int getValues() {
            return value;
        }
    }

    int gid;
    String name;
    boolean canMove;
    boolean canDestory;
    int buildPosition;
    String res;
    Float scale;
    List<BuildingLevelConf> levelConfs = new ArrayList<BuildingLevelConf>();
    int minLevel = 0; //最小等级，注意有一部分建筑刚出现的等级就比较大

    @Message
    public static class BuildingLevelConf extends MessageBase {
        int buildGid;
        int buildLv;
        List<Reward> preBuilding = new ArrayList<Reward>();
        List<Reward> preTech = new ArrayList<Reward>();
        List<Reward> buildCostRes = Lists.newArrayList();
        List<Reward> buildCostItem;
        List<BuildingEffect> effects;
        int destroyTime;
        int directComplete;
        int power;
        int useTime;

        public int getBuildGid() {
            return buildGid;
        }

        @MessageField(name = "lv")
        public int getBuildLv() {
            return buildLv;
        }

        public List<Reward> getPreBuilding() {
            return preBuilding;
        }
        
        public List<Reward> getPreTech(){
        	return preTech;
        }

        @MessageField(name = "preb")
        public List<Integer> getPreBuildingData() {
            return GameUtility.convertRewardTypeLevelList(preBuilding);
        }

        /**
         * Official 1.3.885 building.json preb1 projection (679/693 match preb; 14 overrides).
         */
        @MessageField(name = "preb1")
        public List<Integer> getPreBuilding1Data() {
            if (buildGid == 16842755) {
                if (buildLv == 2) return java.util.Arrays.asList(16842757, 1);
                if (buildLv == 3) return java.util.Arrays.asList(16842757, 2);
                if (buildLv == 4) return java.util.Arrays.asList(16842780, 3);
                if (buildLv == 5) return java.util.Arrays.asList(16842780, 4);
            } else if (buildGid == 16842757) {
                if (buildLv >= 1 && buildLv <= 5) return java.util.Arrays.asList(16842755, buildLv);
            } else if (buildGid == 16842759) {
                if (buildLv == 0) return java.util.Arrays.asList(16842755, 0);
                if (buildLv == 1) return java.util.Arrays.asList(16842755, 1);
            } else if (buildGid == 16842765) {
                if (buildLv >= 0 && buildLv <= 2) return java.util.Arrays.asList(16842755, buildLv);
            }
            return getPreBuildingData();
        }

        @MessageField(name = "pret")
        public List<Integer> getPreTechData() {
            return GameUtility.convertRewardTypeLevelList(preTech);
        }

        public List<Reward> getBuildCost() {
            if (this.buildCostItem == null)
                return this.buildCostRes;
            return RewardUtil.combine(buildCostRes, buildCostItem);
        }

        public List<Reward> getBuildCostRes() {
            return this.buildCostRes;
        }

        public List<Reward> getBuildCostItem() {
            return buildCostItem;
        }

        @MessageField(name = "bci")
        public List<Reward> getBuildCostItemData() {
            return buildCostItem;
        }

        @MessageField(name = "bc")
        public List<Integer> getBuildCostData() {
            return GameUtility.convertRewardTypeCountList(buildCostRes);
        }

        @MessageField(name = "effs")
        public List<BuildingEffect> getEffects() {
            return effects;
        }

        @MessageField(name = "dt")
        public int getDestroyTime() {
            return destroyTime;
        }

        @MessageField(name = "dc")
        public int getDirectComplete() {
            return directComplete;
        }

        @MessageField(name = "pwr")
        public int getPower() {
            return power;
        }

        @MessageField(name = "ut")
        public int getUseTime() {
            return useTime;
        }

        public BuildingLevelConf() {

        }

        public BuildingLevelConf(Row row) {
            this.buildGid = row.getCellByName("gid").getInt();
            this.buildLv = ConfUtil.getDataLevel(row.getCellByName("level").getInt());
            this.destroyTime = row.getCellByName("destroyTime").getInt();
            this.directComplete = row.getCellByName("directComplete").getInt();
            this.power = row.getCellByName("fightPower").getInt(0);
            int costOil = row.getCellByName("costOil").getInt(0);
            int costIron = row.getCellByName("costIron").getInt(0);
            int costFood = row.getCellByName("costFood").getInt(0);
            int costRareEarth = row.getCellByName("costRareEarth").getInt(0);
            int costMagicCrystal = row.getCellByName("costMagicCrystal").getInt(0);
            useTime = row.getCellByName("costTime").getInt();
            if (costOil > 0)
                buildCostRes.add(new Reward(GlobalType.oil.getId(), costOil));
            if (costFood > 0)
                buildCostRes.add(new Reward(GlobalType.food.getId(), costFood));
            if (costRareEarth > 0)
                buildCostRes.add(new Reward(GlobalType.rareEarth.getId(), costRareEarth));
            if (costIron > 0)
                buildCostRes.add(new Reward(GlobalType.iron.getId(), costIron));
            if (costMagicCrystal > 0)
                buildCostRes.add(new Reward(GlobalType.itemMagicCrystal.getId(), costMagicCrystal));

            List<Reward> buildCostItemTemp = Lists.newArrayList();
            String costItems = row.getCellByName("costItems").getString();
            ConfUtil.parseReward(costItems, buildCostItemTemp);
            if (buildCostItemTemp.size() > 0) {
                this.buildCostItem = buildCostItemTemp;
            }

            String preBuildStr = row.getCellByName("preBuilding").getString();
            ConfUtil.parseRewardWithLevel(preBuildStr, preBuilding);
            preBuilding = Collections.unmodifiableList(preBuilding);

            ConfUtil.parseRewardWithLevel(row.getCellByName("preTech").getString(), preTech);
            preTech = Collections.unmodifiableList(preTech);
            effects = new ArrayList<BuildingEffect>();
            int effectIndex = 1;
            while (true) {
                String fieldName = "effect" + effectIndex + "Id";
                Cell typeCell = row.getCellByName(fieldName);
                if (typeCell == Cell.Null) {
                    break;
                }
                BuildingEffect effect = new BuildingEffect();
                effect.effectGid = row.getCellByName("effect" + effectIndex + "Id").getInt();
                effect.value = row.getCellByName("effect" + effectIndex + "TotalValue").getInt();
                effects.add(effect);
                effectIndex++;
            }
            effects = Collections.unmodifiableList(effects);
        }
    }

    public void init(Row row) {
        gid = row.getCellByName("gid").getInt();
        name = row.getCellByName("name").getString();
        canMove = ConfUtil.getDataBoolean(row.getCellByName("canMove").getInt());
        canDestory = ConfUtil.getDataBoolean(row.getCellByName("canDestory").getInt());
        buildPosition = row.getCellByName("buildPosition").getInt();
    }

    public void addLevelConf(Row row) {
        BuildingLevelConf lvConf = new BuildingLevelConf(row);
        if (levelConfs.size() == 0) {
            this.minLevel = lvConf.getBuildLv();
        } else if (minLevel > lvConf.getBuildLv()) {
            minLevel = lvConf.getBuildLv();
        }
        levelConfs.add(lvConf);
    }

    @MessageField(name = "gid")
    public int getGid() {
        return gid;
    }

    @MessageField(name = "can_m")
    public boolean isCanMove() {
        return canMove;
    }

    @MessageField(name = "can_d")
    public boolean isCanDestory() {
        return canDestory;
    }

    @MessageField(name = "rd_res")
    public String getRes() {
        return res;
    }

    @MessageField(name = "rd_scl")
    public Float getScale() {
        return scale;
    }

    @MessageField(name = "lvs")
    public List<BuildingLevelConf> getLevelConfs() {
        return levelConfs;
    }

    @MessageField(name = "pos")
    public int getBuildPosition() {
        return buildPosition;
    }

    public String getName() {
        return name;
    }

    public void checkPos(int pos) {
        int innerOrOuter = this.getBuildPosition();
        Assertion.isTrue((innerOrOuter == 1 && pos < 100) || (innerOrOuter == 2 && pos >= 100 && pos < 200) || (innerOrOuter == 3 && pos > 200),
                RPCErrorType.ErrorDataError, "CityService.checkBuildingPosition innerOrOuter=%d, pos=%d, gid=%d", innerOrOuter, pos, gid);
    }

    public int getMinLevel() {
        return minLevel;
    }

}
