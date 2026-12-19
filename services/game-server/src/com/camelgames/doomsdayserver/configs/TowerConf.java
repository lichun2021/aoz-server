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

    /**
     * Build a TowerDefence 2.0 skin-enhanced tower variant (td_t2) from a base td_t TowerConf.
     */
    public static TowerConf createSkinVariant(TowerConf src, float boost) {
        TowerConf copy = new TowerConf();
        copy.level = src.level;
        copy.type = src.type;
        copy.scale = src.scale;
        copy.gid = src.gid;
        copy.price = src.price;
        copy.totalPrice = src.totalPrice;
        copy.sellPrice = src.sellPrice;
        copy.targetType = src.targetType != null ? new java.util.ArrayList<Integer>(src.targetType) : new java.util.ArrayList<Integer>();
        copy.preferTarget = src.preferTarget != null ? new java.util.ArrayList<Integer>(src.preferTarget) : new java.util.ArrayList<Integer>();
        copy.attackRange = src.attackRange;
        copy.attackData = new java.util.ArrayList<Float>();
        if (src.attackData != null) {
            for (int i = 0; i < src.attackData.size(); i++) {
                Float v = src.attackData.get(i);
                if (v == null) {
                    copy.attackData.add(0f);
                } else if (i == 2) {
                    // Index 2 is base damage in td_tower.xml attackData (cooldown, speed, damage, ...)
                    copy.attackData.add(Float.valueOf(Math.round(v.floatValue() * boost * 100f) / 100f));
                } else {
                    copy.attackData.add(v);
                }
            }
        }
        if (src.attackShow != null && !src.attackShow.isEmpty()) {
            String[] parts = src.attackShow.split("-");
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < parts.length; i++) {
                if (i > 0) sb.append("-");
                try {
                    double dv = Double.parseDouble(parts[i].trim());
                    sb.append(Math.round(dv * boost));
                } catch (Exception e) {
                    sb.append(parts[i]);
                }
            }
            copy.attackShow = sb.toString();
        } else {
            copy.attackShow = src.attackShow;
        }
        return copy;
    }

}
