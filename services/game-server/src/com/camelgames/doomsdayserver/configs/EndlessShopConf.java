package com.camelgames.doomsdayserver.configs;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class EndlessShopConf extends MessageBase {

    int id;
    int gid;
    int show;
    int level;
    int count;
    int type;
    int price;


    public EndlessShopConf() {

    }

    public EndlessShopConf(Row row) {
        this.id = row.getCellByName("id").getInt();
        this.gid = row.getCellByName("gid").getInt();
        this.show = row.getCellByName("show").getInt();
        this.level = ConfUtil.getDataLevel(row.getCellByName("level").getInt());
        this.count = row.getCellByName("count").getInt();
        this.type =  row.getCellByName("type").getInt();
        this.price =  row.getCellByName("price").getInt();
    }

    @MessageField(name = "gid")
    public int getGid() {
        return gid;
    }

    public void setGid(int gid) {
        this.gid = gid;
    }
    
    
    @MessageField(name = "type")
    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }
    
    @MessageField(name = "lv")
    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }
    
    @MessageField(name = "id")
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    @MessageField(name = "count")
    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        this.count = count;
    }

    @MessageField(name = "price")
    public int getPrice() {
        return price;
    }

    public void setPrice(int price) {
        this.price = price;
    }

    @MessageField(name = "show")
    public int getShow() {
        return show;
    }

    public void setShow(int show) {
        this.show = show;
    }

}
