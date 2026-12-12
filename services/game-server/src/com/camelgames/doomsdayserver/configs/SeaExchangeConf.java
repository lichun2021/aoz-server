package com.camelgames.doomsdayserver.configs;

import com.camelgames.doomsdayserver.bean.Reward;

public class SeaExchangeConf {
    private int id;
    private Reward targetItem;
    private Reward fromItem;
    private int weight;
    
    public void init(Row row) throws Exception {
        id = row.getCellByName("id").getInt();
        targetItem = new Reward(row.getCellByName("target").getInt(), ConfUtil.getDataLevel(row.getCellByName("level").getInt()), row.getCellByName("count").getInt());
        fromItem = new Reward(row.getCellByName("gid1").getInt(), ConfUtil.getDataLevel(row.getCellByName("level1").getInt()), row.getCellByName("count1").getInt());
        weight = row.getCellByName("weight").getInt();
    }

    public int getId() {
        return id;
    }
   
    public Reward getTargetItem() {
        return targetItem;
    }

    public void setTargetItem(Reward targetItem) {
        this.targetItem = targetItem;
    }

    public Reward getFromItem() {
        return fromItem;
    }

    public void setFromItem(Reward item) {
        this.fromItem = item;
    }

    public void setId(int id) {
        this.id = id;
    }
    
    public int getWeight() {
        return weight;
    }
}
