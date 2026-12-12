package com.camelgames.doomsdayserver.configs;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

import java.util.List;

public class DecorateConf extends MessageBase {
    int gid;
    int quality;
    String res;
    int width;
    int height;
    int limit;
    boolean aroundput;
    int buildLimit;
    List<Reward> cost;
    List<DecorateLevelupConf> levels = Lists.newArrayList();
    String text;

    int suitGid = NOT_SUIT; // 套装gid，非套装为0
    boolean suitBase;
    int suitBaseGid; // 套装底座
    List<Integer> units = Lists.newArrayList();

    List<DecorateSuitConf> suits = Lists.newArrayList();


    public final static int NOT_SUIT = 0;
    
    public void init(Row row) {
        gid = row.getCellByName("gid").getInt();
        quality = row.getCellByName("quality").getInt();
        res = row.getCellByName("res").getString();
        width = row.getCellByName("broadwise").getInt();
        height = row.getCellByName("endwise").getInt();
        limit = row.getCellByName("limit").getInt(0);
        aroundput = row.getCellByName("aroundput").getInt(0) == 1;
        buildLimit = row.getCellByName("poselimit").getInt(0);
        cost = ConfUtil.parseRewardStr(row.getCellByName("cost").getString());
        text = row.getCellByName("text").getString();
        suitGid = row.getInt("suitgid", 0);
        suitBase = row.getInt("suitbase", 0) == 1;
    }

    @MessageField(name = "g")
    public int getGid() {
        return gid;
    }

    @MessageField(name = "q")
    public int getQuality() {
        return quality;
    }

    @MessageField(name = "res")
    public String getRes() {
        return res;
    }

    @MessageField(name = "w")
    public int getWidth() {
        return width;
    }

    @MessageField(name = "h")
    public int getHeight() {
        return height;
    }

    @MessageField(name = "l")
    public int getLimit() {
        return limit;
    }

    @MessageField(name = "a_p")
    public boolean isAroundput() {
        return aroundput;
    }

    @MessageField(name = "t")
    public String getText() {
        return text;
    }
    
    public boolean canLevelup() {
        return limit > 0;
    }
    
    @MessageField(name = "lv")
    public List<DecorateLevelupConf> getLevels() {
        return levels;
    }

    public void addLevelupConf(DecorateLevelupConf conf) {
        levels.add(conf);
    }
    
    public int getMaxLevel() {
        if (levels == null) {
            return 0;
        }
        return levels.size() - 1;
    }

    @MessageField(name = "bl")
    public int getBuildLimit() {
        return buildLimit;
    }

    @MessageField(name = "c")
    public List<Reward> getCost() {
        return cost;
    }
    
    public boolean isLimitBuilding() {
        return buildLimit > 0;
    }

    public boolean isSuit() {
        return suitGid != NOT_SUIT;
    }

    @MessageField(name = "s_g")
    public int getSuitGid() {
        return suitGid;
    }

    public boolean isSuitBase() {
        return suitBase;
    }

    @MessageField(name = "s_b_g")
    public int getSuitBaseGid() {
        return suitBaseGid;
    }

    public void setSuitBaseGid(int suitBaseGid) {
        this.suitBaseGid = suitBaseGid;
    }

    @MessageField(name = "s")
    public List<DecorateSuitConf> getSuits() {
        return suits;
    }

    public void addSuit(DecorateSuitConf conf) {
        this.suits.add(conf);
    }

    public void addUnit(int gid) {
        this.units.add(gid);
    }

    public List<Integer> getUnits() {
        return units;
    }
}
