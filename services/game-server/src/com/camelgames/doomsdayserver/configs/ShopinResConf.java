package com.camelgames.doomsdayserver.configs;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ShopinResConf extends MessageBase {

    private int level;
    private int freeTimes;
    private int food;
    private int wood;
    private int stone;
    private int iron;
    private int highEnergeOre;

    public void init(Row row) throws Exception {
        this.level = ConfUtil.getDataLevel(row.getCellByName("level").getInt());
        this.freeTimes = row.getCellByName("freeTimes").getInt();
        this.food = row.getCellByName("food").getInt();
        this.wood = row.getCellByName("wood").getInt();
        this.stone = row.getCellByName("stone").getInt();
        this.iron = row.getCellByName("iron").getInt();
        this.highEnergeOre = row.getCellByName("highEnergeOre").getInt();
    }

    @MessageField(name = "l")
    public int getLevel() {
        return level;
    }

    @MessageField(name = "t")
    public int getFreeTimes() {
        return freeTimes;
    }

    @MessageField(name = "f")
    public int getFood() {
        return food;
    }

    @MessageField(name = "w")
    public int getWood() {
        return wood;
    }

    @MessageField(name = "s")
    public int getStone() {
        return stone;
    }

    @MessageField(name = "r")
    public int getIron() {
        return iron;
    }
    
    @MessageField(name = "h_o")
    public int getHighEnergeOre() {
        return highEnergeOre;
    }

}
