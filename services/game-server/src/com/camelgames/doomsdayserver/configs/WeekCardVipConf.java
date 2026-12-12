package com.camelgames.doomsdayserver.configs;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.google.common.collect.Lists;

public class WeekCardVipConf {

    private int level;
    private int xp;
    private List<Reward> food = Lists.newArrayList();
    private List<Reward> wood = Lists.newArrayList();
    private List<Reward> stone = Lists.newArrayList();
    private List<Reward> iron = Lists.newArrayList();
    private List<Reward> speed = Lists.newArrayList();
    private List<Reward> magicCrystal = Lists.newArrayList();
    private int foodGems;
    private int woodGems;
    private int stoneGems;
    private int ironGems;
    private int speedGems;
    private int magicCrystalGems;
    private List<Reward> dailyRewards = Lists.newArrayList();
    private int autoKMGems;
    private List<Reward> autoKM = Lists.newArrayList();
    
    public WeekCardVipConf() {

    }

    public void init(Row row) {
        this.level = ConfUtil.getDataLevel(row.getCellByName("lvl").getInt(0));
        this.xp = row.getCellByName("xp").getInt();
        this.food = ConfUtil.parseRewardStr(row.getCellByName("food").getString());
        this.wood = ConfUtil.parseRewardStr(row.getCellByName("wood").getString());
        this.stone = ConfUtil.parseRewardStr(row.getCellByName("stone").getString());
        this.iron = ConfUtil.parseRewardStr(row.getCellByName("iron").getString());
        this.speed = ConfUtil.parseRewardStr(row.getCellByName("speed").getString());
        this.magicCrystal = ConfUtil.parseRewardStr(row.getCellByName("magicCrystal").getString());
        this.foodGems = row.getCellByName("foodGems").getInt();
        this.woodGems = row.getCellByName("woodGems").getInt();
        this.stoneGems = row.getCellByName("stoneGems").getInt();
        this.ironGems = row.getCellByName("ironGems").getInt();
        this.speedGems = row.getCellByName("speedGems").getInt();
        this.magicCrystalGems = row.getCellByName("magicCrystalGems").getInt();
        this.dailyRewards = ConfUtil.parseRewardStr(row.getCellByName("dailyRewards").getString());
        this.autoKMGems = row.getCellByName("autoKMGems").getInt();
        this.autoKM = ConfUtil.parseRewardStr(row.getCellByName("autoKM").getString());
    }

    public int getLevel() {
        return level;
    }

    public int getXp() {
        return xp;
    }

    public List<Reward> getFood() {
        return food;
    }

    public List<Reward> getWood() {
        return wood;
    }

    public List<Reward> getStone() {
        return stone;
    }

    public List<Reward> getIron() {
        return iron;
    }

    public List<Reward> getSpeed() {
        return speed;
    }

    public int getFoodGems() {
        return foodGems;
    }

    public int getWoodGems() {
        return woodGems;
    }

    public int getStoneGems() {
        return stoneGems;
    }

    public int getIronGems() {
        return ironGems;
    }

    public int getSpeedGems() {
        return speedGems;
    }

    public List<Reward> getDailyRewards() {
        return dailyRewards;
    }

    public List<Reward> getMagicCrystal() {
        return magicCrystal;
    }

    public int getMagicCrystalGems() {
        return magicCrystalGems;
    }

    public int getAutoKMGems() {
        return autoKMGems;
    }

    public List<Reward> getAutoKM() {
        return autoKM;
    }
}
