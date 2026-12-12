package com.camelgames.doomsdayserver.configs;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.TechCategory;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.TypeCount;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class AcademyTechConf extends MessageBase {
    int gid;
    TechCategory techcategory;
    List<AcademyTechLevelConf> levelConfs;
    String icon;

    public static class AcademyTechLevelConf extends MessageBase {
        int atLv;
        int destroyTime;
        int power;
        int needTime;
        String uiIndex;
        int directComplete;
        TypeCount effect;
        List<Reward> preBuildings = new ArrayList<Reward>();
        List<Reward> preTechs = new ArrayList<Reward>();
        List<Reward> researchCost = new ArrayList<Reward>();
        int showPreTech;

        @MessageField(name = "lv")
        public int getAtLv() {
            return atLv;
        }

        @MessageField(name = "des_t")
        public int getDestroyTime() {
            return destroyTime;
        }

        @MessageField(name = "power")
        public int getPower() {
            return power;
        }

        @MessageField(name = "tm")
        public int getNeedTime() {
            return needTime;
        }

        @MessageField(name = "ui_i")
        public String getUiIndex() {
            return uiIndex;
        }

        @MessageField(name = "dir_c")
        public int getDirectComplete() {
            return directComplete;
        }

        public List<Reward> getPreBuildings() {
            return preBuildings;
        }

        @MessageField(name = "pre_b")
        public List<Integer> getPerBuildingData() {
            return GameUtility.convertRewardTypeLevelList(preBuildings);
        }

        public List<Reward> getPreTechs() {
            return preTechs;
        }

        @MessageField(name = "pre_t")
        public List<Integer> getPerTectData() {
            return GameUtility.convertRewardTypeLevelList(preTechs);
        }

        @MessageField(name = "s_pre_t")
        public Integer getShowPreTect() {
            return this.showPreTech != 0 ? new Integer(showPreTech) : null;
        }

        @MessageField(name = "eff")
        public TypeCount getEffect() {
            return effect;
        }

        public boolean hasEffect() {
            if (effect != null) {
                return effect.type != null && effect.count != null;
            }
            return false;
        }

        @MessageField(name = "cost")
        public List<Reward> getResearchCost() {
            return researchCost;
        }

        public AcademyTechLevelConf() {

        }

        public AcademyTechLevelConf(Row row) {
            this.atLv = ConfUtil.getDataLevel(row.getCellByName("level").getInt());
            this.directComplete = row.getCellByName("directComplete").getInt();
            this.power = row.getCellByName("fightPower").getInt(0);
            int costOil = row.getCellByName("costOil").getInt(0);
            int costRareEarth = row.getCellByName("costRareEarth").getInt(0);
            int costFood = row.getCellByName("costFood").getInt(0);
            int costIron = row.getCellByName("costIron").getInt(0);
            this.needTime = row.getCellByName("costTime").getInt(0);
            this.uiIndex = row.getCellByName("uiIndex").getString("");
            this.showPreTech = row.getCellByName("Showpretech").getInt(0);

            if (costOil > 0)
                researchCost.add(new Reward(GlobalType.oil.getId(), costOil));
            if (costFood > 0)
                researchCost.add(new Reward(GlobalType.food.getId(), costFood));
            if (costIron > 0)
                researchCost.add(new Reward(GlobalType.iron.getId(), costIron));
            if (costRareEarth > 0)
                researchCost.add(new Reward(GlobalType.rareEarth.getId(), costRareEarth));
            researchCost = Collections.unmodifiableList(researchCost);
            String preBuildStr = row.getCellByName("preBuilding").getString();
            ConfUtil.parseRewardWithLevel(preBuildStr, preBuildings);
            preBuildings = Collections.unmodifiableList(preBuildings);
            String preTechStr = row.getCellByName("preTech").getString();
            ConfUtil.parseRewardWithLevel(preTechStr, preTechs);
            preTechs = Collections.unmodifiableList(preTechs);
            this.effect = ConfUtil.createTypeCount(row.getCellByName("techEffect").getString());
        }
    }

    public void init(Row row) {
        gid = row.getCellByName("gid").getInt();
        icon = row.getCellByName("icon").getString();
        int intTC = row.getCellByName("techCategory").getInt();
        techcategory = IdEnum.get(TechCategory.class, intTC);
    }

    public void addAcademyTechLvConf(Row row) {
        AcademyTechLevelConf lvConf = new AcademyTechLevelConf(row);
        if (levelConfs == null)
            levelConfs = new ArrayList<AcademyTechLevelConf>();
        levelConfs.add(lvConf);
    }

    @MessageField(name = "gid")
    public int getGid() {
        return gid;
    }

    @MessageField(name = "tec_c")
    public int getTechCategory() {
        return techcategory.id();
    }

    @MessageField(name = "icon")
    public String getIcon() {
        return icon;
    }

    public TechCategory getServerTechCategory() {
        return techcategory;
    }

    @MessageField(name = "lvs")
    public List<AcademyTechLevelConf> getLevelConfs() {
        return levelConfs;
    }

}
