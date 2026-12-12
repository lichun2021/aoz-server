package com.camelgames.doomsdayserver.configs;

public class TransportLimitConf {

    private int level;
    private int fromMax;
    private int toMax;
    
    public TransportLimitConf() {
        
    }
    
    public void init(Row row) {
        this.level = row.getCellByName("lvl").getInt(0);
        this.fromMax = row.getCellByName("fromMax").getInt(0);
        this.toMax = row.getCellByName("toMax").getInt(0);
    }

    public int getLevel() {
        return level;
    }

    public int getFromMax() {
        return fromMax;
    }

    public int getToMax() {
        return toMax;
    }
    
    
}
