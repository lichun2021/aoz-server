package com.camelgames.doomsdayserver.configs;

import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class TowerConf extends MessageBase {
    int level;
    int type;
    float scale;
    int gid;
    int price;
    int totalPrice;
    int sellPrice;
    List<Integer> targetType;
    List<Integer> preferTarget;
    float attackRange;
    List<Float> attackData;
    String attackShow;

    public TowerConf() {

    }

    public TowerConf(Row row) {
        this.type =  row.getCellByName("type").getInt();
        this.level = row.getCellByName("level").getInt();
        this.gid = row.getInt("gid");
        this.scale = row.getFloat("scale");

        this.price = row.getInt("price");
        this.sellPrice = row.getInt("sellPrice");
        this.targetType = GameUtility.splitAsIntegerList(row.getString("targetType", ""), ",");
        this.preferTarget = GameUtility.splitAsIntegerList(row.getString("preferTarget", ""), ",");
        this.attackRange = row.getFloat("attackRange");
        this.attackData = GameUtility.convertStringToList(row.getString("attackData"), Float.class);
        this.attackShow = row.getString("attackShow");
    }

    @MessageField(name = "lv")
    public int getLevel() {
        return level;
    }

    @MessageField(name = "t")
    public int getType() {
        return type;
    }

    @MessageField(name = "s")
    public float getScale() {
        return scale;
    }

    @MessageField(name = "gid")
    public int getGid() {
        return gid;
    }

    @MessageField(name = "p")
    public int getPrice() {
        return price;
    }

    @MessageField(name = "s_p")
    public int getSellPrice() {
        return sellPrice;
    }

    @MessageField(name = "target")
    public List<Integer> getTargetType() {
        return targetType;
    }

    @MessageField(name = "p_target")
    public List<Integer> getPreferTarget() {
        return preferTarget;
    }

    @MessageField(name = "a_r")
    public float getAttackRange() {
        return attackRange;
    }

    @MessageField(name = "a_d")
    public List<Float> getAttackData() {
        return attackData;
    }

    @MessageField(name = "a_s")
    public String getAttackShow() {
        return attackShow;
    }

    public int getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(int totalPrice) {
        this.totalPrice = totalPrice;
    }

}
