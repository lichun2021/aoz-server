package com.camelgames.doomsdayserver.configs;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.TowerDefenceEffectType;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class TowerDefenceItemConf extends MessageBase {
    int id;
    int gid;
    int level;
    int sort;
    int weight;
    int type;
    int effectGid;
    TowerDefenceEffectType effectType;
    int limit;
    String effectValueStr;
    int effectValueInt;

    int price;
    String shopWeight;
    String shopDiscount;
    
    public TowerDefenceItemConf() {
        
    }

    public TowerDefenceItemConf(Row row) {
        this.id =  row.getCellByName("id").getInt();
        this.type =  row.getCellByName("type").getInt();
        this.level = ConfUtil.getDataLevel(row.getCellByName("level").getInt());
        this.sort = row.getCellByName("sort").getInt(0);
        this.gid = row.getCellByName("gid").getInt();
        this.weight = row.getCellByName("weight").getInt();
        this.effectGid = row.getCellByName("effectGid").getInt();
        effectType = IdEnum.get(TowerDefenceEffectType.class, effectGid);
        this.limit = row.getCellByName("limit").getInt();
        this.effectValueStr = row.getCellByName("effectVAlue").getString();
        if (TowerDefenceEffectType.isEffectValueInt(effectType)) {
            effectValueInt = Integer.parseInt(effectValueStr);
        }
        
        this.price =  row.getCellByName("price").getInt();
        this.shopWeight = row.getCellByName("shopWeight").getString();
        this.shopDiscount = row.getCellByName("shopDiscount").getString();
    }

    @MessageField(name = "id")
    public int getId() {
        return id;
    }

    @MessageField(name = "lv")
    public int getLevel() {
        return level;
    }

    @MessageField(name = "t")
    public int getType() {
        return type;
    }

    @MessageField(name = "gid")
    public int getGid() {
        return gid;
    }

    @MessageField(name = "w")
    public int getWeight() {
        return weight;
    }

    @MessageField(name = "e_g")
    public int getEffectGid() {
        return effectGid;
    }

    public TowerDefenceEffectType getEffectType() {
        return effectType;
    }

    @MessageField(name = "l")
    public int getLimit() {
        return limit;
    }

    @MessageField(name = "e_v")
    public String getEffectValueStr() {
        return effectValueStr;
    }

    @MessageField(name = "s")
    public int getSort() {
        return sort;
    }

    public int getEffectValueInt() {
        return effectValueInt;
    }

    @MessageField(name = "p")
    public int getPrice() {
        return price;
    }

    public String getShopWeight() {
        return shopWeight;
    }

    public String getShopDiscount() {
        return shopDiscount;
    }

}
