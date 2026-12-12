package com.camelgames.doomsdayserver.configs;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.msgpack.annotation.Message;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class DefenceTowerConf extends MessageBase {

    int gid;
    int buildPosition;
    String res;
    Float scale;
    List<DefenceTowerLevelConf> levelConfs = new ArrayList<DefenceTowerLevelConf>();

    @Message
    public static class TowerSpellEffect extends MessageBase {
        int spellId;
        int spellLv;

        @MessageField(name = "gid")
        public int getSpellId() {
            return spellId;
        }

        @MessageField(name = "lv")
        public int getSpellLv() {
            return spellLv;
        }
    }

    @Message
    public static class DefenceTowerLevelConf extends MessageBase {
        int buildGid;
        int buildLv;
        List<Reward> preBuilding = new ArrayList<Reward>();
        List<Reward> buildCostRes = Lists.newArrayList();
        List<Reward> buildCostItem;
        List<TowerSpellEffect> effects;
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

        @MessageField(name = "preb")
        public List<Integer> getPreBuildingData() {
            return GameUtility.convertRewardTypeLevelList(preBuilding);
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
        public List<TowerSpellEffect> getEffects() {
            return effects;
        }

        public List<Integer> getEffectData() {
            List<Integer> r = new ArrayList<Integer>();
            for (TowerSpellEffect e : effects) {
                r.add(e.spellId);
                r.add(e.spellLv);
            }
            return r;
        }

        @MessageField(name = "pwr")
        public int getPower() {
            return power;
        }

        @MessageField(name = "ut")
        public int getUseTime() {
            return useTime;
        }

        public DefenceTowerLevelConf() {

        }

        public DefenceTowerLevelConf(Row row) {
            this.buildGid = row.getCellByName("gid").getInt();
            this.buildLv = ConfUtil.getDataLevel(row.getCellByName("level").getInt());
            this.power = row.getCellByName("fightPower").getInt(0);
            int costOil = row.getCellByName("costOil").getInt(0);
            int costIron = row.getCellByName("costIron").getInt(0);
            int costFood = row.getCellByName("costFood").getInt(0);
            int costRareEarth = row.getCellByName("costRareEarth").getInt(0);
            useTime = row.getCellByName("costTime").getInt();
            if (costOil > 0)
                buildCostRes.add(new Reward(GlobalType.oil.getId(), costOil));
            if (costFood > 0)
                buildCostRes.add(new Reward(GlobalType.food.getId(), costFood));
            if (costRareEarth > 0)
                buildCostRes.add(new Reward(GlobalType.rareEarth.getId(), costRareEarth));
            if (costIron > 0)
                buildCostRes.add(new Reward(GlobalType.iron.getId(), costIron));

            List<Reward> buildCostItemTemp = Lists.newArrayList();
            String costItems = row.getCellByName("costItems").getString();
            ConfUtil.parseReward(costItems, buildCostItemTemp);
            if (buildCostItemTemp.size() > 0) {
                this.buildCostItem = buildCostItemTemp;
            }

            String preBuildStr = row.getCellByName("preBuilding").getString();
            ConfUtil.parseRewardWithLevel(preBuildStr, preBuilding);
            preBuilding = Collections.unmodifiableList(preBuilding);
            effects = new ArrayList<TowerSpellEffect>();
            int effectIndex = 1;
            while (true) {
                String fieldName = "effect" + effectIndex + "Id";
                Cell typeCell = row.getCellByName(fieldName);
                if (typeCell == Cell.Null) {
                    break;
                }
                TowerSpellEffect effect = new TowerSpellEffect();
                effect.spellId = row.getCellByName("effect" + effectIndex + "Id").getInt();
                effect.spellLv = ConfUtil.getDataLevel(row.getCellByName("effect" + effectIndex + "Value").getInt());
                effects.add(effect);
                effectIndex++;
            }
            effects = Collections.unmodifiableList(effects);
        }
    }

    public void init(Row row) {
        gid = row.getCellByName("gid").getInt();
        buildPosition = row.getCellByName("buildPosition").getInt();
    }

    public void addLevelConf(Row row) {
        DefenceTowerLevelConf lvConf = new DefenceTowerLevelConf(row);
        levelConfs.add(lvConf);
    }

    @MessageField(name = "gid")
    public int getGid() {
        return gid;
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
    public List<DefenceTowerLevelConf> getLevelConfs() {
        return levelConfs;
    }

    @MessageField(name = "pos")
    public int getBuildPosition() {
        return buildPosition;
    }

    public DefenceTowerLevelConf getLevelConf(int level) {
        return levelConfs.get(level);
    }

    public void setRes(String res) {
        this.res = res;
    }

    public void setScale(Float scale) {
        this.scale = scale;
    }

    public List<Integer> getEffectData(int level) {
        return this.levelConfs.get(level).getEffectData();
    }

}
