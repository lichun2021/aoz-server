package com.camelgames.doomsdayserver.configs;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class SeaBuyConf2 extends MessageBase {

    private int id;
    private int gid;
    private int level;
    private int count;
    private int priceGid;
    private int curPrice;
    private int oldPrice;
    private int group;
    private int weight;

    public SeaBuyConf2() {

    }

    public void init(Row row) throws Exception {
        this.id = row.getCellByName("id").getInt();
        this.gid = row.getCellByName("gid").getInt();
        this.level = ConfUtil.getDataLevel(row.getCellByName("level").getInt());
        this.count = row.getCellByName("count").getInt();
        this.weight = row.getCellByName("weight").getInt(100);

        int type = row.getCellByName("type").getInt(1);
        this.priceGid = type == 1 ? GlobalType.zcoin.id() : GlobalType.mojo.id();

        if (type == 1) {
            this.priceGid = GlobalType.zcoin.id();
            this.curPrice = row.getCellByName("zcoin").getInt(0);
        } else if (type == 2) {
            this.priceGid = GlobalType.mojo.id();
            this.oldPrice = row.getCellByName("Price").getInt(0);
            this.curPrice = row.getCellByName("newPrice").getInt(0);
        } else {
            throw new Exception("sea buy conf error");
        }
        this.group = row.getCellByName("group").getInt(0);
    }

    @MessageField(name = "id")
    public int getId() {
        return id;
    }

    @MessageField(name = "g")
    public int getGid() {
        return gid;
    }

    @MessageField(name = "l")
    public int getLevel() {
        return level;
    }

    @MessageField(name = "c")
    public int getCount() {
        return count;
    }

    @MessageField(name = "pg")
    public int getPriceGid() {
        return priceGid;
    }

    @MessageField(name = "cp")
    public int getCurPrice() {
        return curPrice;
    }

    @MessageField(name = "op")
    public int getOldPrice() {
        return oldPrice;
    }

    @MessageField(name = "grp")
    public int getGroup() {
        return group;
    }
    
    public int getWeight(){
        return weight;
    }

}
