package com.camelgames.doomsdayserver.configs;

import java.util.List;

import org.apache.commons.lang.StringUtils;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class TowerDefenceLevelConf extends MessageBase {
    int level;
    int type;
    int cityLevel;
    boolean needAlliance;
    String mapName;
    int hp;
    int startMoney;
    List<Integer> showMonster;
    float bloodAdd;
    int attackAddMax;
    List<Integer> towerLevels;
    List<Reward> normalRewards;
    List<Reward> firstRewards;
    List<Integer> starHps;
    List<List<Reward>> starRewards;
    int preLevel;

    public TowerDefenceLevelConf() {

    }

    public TowerDefenceLevelConf(Row row) {
        this.type =  row.getCellByName("type").getInt();
        this.level = row.getCellByName("lv").getInt();
        this.cityLevel = ConfUtil.getDataLevel(row.getCellByName("cityLv").getInt());
        this.mapName = row.getString("mapName");
        this.hp = row.getInt("hp");
        this.startMoney = row.getInt("money");
        towerLevels = GameUtility.splitAsIntegerList(row.getString("towerLv"), ",");
        firstRewards = ConfUtil.parseRewardStr(row.getString("firstReward"));
        normalRewards = ConfUtil.parseRewardStr(row.getString("normalReward"));
        starHps = GameUtility.splitAsIntegerList(row.getString("starRequirement"), ",");
        this.showMonster = GameUtility.splitAsIntegerList(row.getString("showMonster"), ",");
        this.bloodAdd = row.getFloat("bloodAdd");
        this.attackAddMax = row.getInt("attackAddMax");
        this.preLevel = row.getInt("needlv");
        
        starRewards = Lists.newArrayList();
        for (int index = 1;; index++) {
            String rewardStr = row.getString("star" + index + "Reward", null);
            if (StringUtils.isEmpty(rewardStr)) {
                break;
            }
            starRewards.add(ConfUtil.parseRewardStr(rewardStr));
        }
        this.needAlliance = row.getCellByName("alliance").getInt(0) == 1;
    }

    @MessageField(name = "lv")
    public int getLevel() {
        return level;
    }

    @MessageField(name = "t")
    public int getType() {
        return type;
    }

    @MessageField(name = "c_lv")
    public int getCityLevel() {
        return cityLevel;
    }

    @MessageField(name = "name")
    public String getMapName() {
        return mapName;
    }

    @MessageField(name = "hp")
    public int getHp() {
        return hp;
    }

    @MessageField(name = "money")
    public int getStartMoney() {
        return startMoney;
    }

    @MessageField(name = "t_lvs")
    public List<Integer> getTowerLevels() {
        return towerLevels;
    }

    @MessageField(name = "n_r")
    public List<Reward> getNormalRewards() {
        return normalRewards;
    }

    @MessageField(name = "f_r")
    public List<Reward> getFirstRewards() {
        return firstRewards;
    }

    @MessageField(name = "hps")
    public List<Integer> getStarHps() {
        return starHps;
    }

    @MessageField(name = "s_m")
    public List<Integer> getShowMonster() {
        return showMonster;
    }

    @MessageField(name = "b_a")
    public float getBloodAdd() {
        return bloodAdd;
    }

    @MessageField(name = "a_a")
    public int getAttackAddMax() {
        return attackAddMax;
    }

    @MessageField(name = "s1_r")
    public List<Reward> getStar1Rewards() {
        return getStarRewards(1);
    }

    @MessageField(name = "s2_r")
    public List<Reward> getStar2Rewards() {
        return getStarRewards(2);
    }

    @MessageField(name = "s3_r")
    public List<Reward> getStar3Rewards() {
        return getStarRewards(3);
    }

    public List<Reward> getStarRewards(int star) {
        int index = ConfUtil.getDataLevel(star);
        return index < this.starRewards.size() ? starRewards.get(index) : null;
    }

    @MessageField(name = "p_lv")
    public int getPreLevel() {
        return preLevel;
    }

    @MessageField(name = "n_a")
    public boolean isNeedAlliance() {
        return needAlliance;
    }

    public boolean isEndless() {
        return level >= 1000;
    }
}
