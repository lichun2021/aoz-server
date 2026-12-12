package com.camelgames.doomsdayserver.bean.activity.dungeonexplorer;

/**
 * @ClassName DungeonExplorerShopItemData
 * @BelongPackage com.camelgames.doomsdayserver.bean.activity.dungeonexplorer
 * @Description: 用户的商店的物品
 * @Copyright 2020 CamelGame
 * @Author: ChenYongcun@camel4u.com
 * @Date: 2020/7/31
 * @Version V1.1.0
 */
public class DungeonExplorerShopItemData {
    private int gid;
    private int level;
    private int count;
    private int discount;
    private int buyNum;
    private double eachPrice;
    private int actualEachNum;//每个对应的实际道具个数



    public int getGid() {
        return gid;
    }

    public void setGid(int gid) {
        this.gid = gid;
    }

    public int getDiscount() {
        return discount;
    }

    public void setDiscount(int discount) {
        this.discount = discount;
    }

    public int getBuyNum() {
        return buyNum;
    }

    public void setBuyNum(int buyNum) {
        this.buyNum = buyNum;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        this.count = count;
    }

    public double getEachPrice() {
        return eachPrice;
    }

    public void setEachPrice(double eachPrice) {
        this.eachPrice = eachPrice;
    }

    public int getActualEachNum() {
        return actualEachNum;
    }

    public void setActualEachNum(int actualEachNum) {
        this.actualEachNum = actualEachNum;
    }

    @Override
    public String toString() {
        return gid + ";" + discount + ";" + buyNum + ";" + level + ";" + count +";" + eachPrice+";"+actualEachNum;
    }
}
