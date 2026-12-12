package com.camelgames.doomsdayserver.configs;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class PowerDivisorConf extends MessageBase {
    int building;
    int equip;
    int titan;
    int zombie;
    int hero;
    int fighter;
    
    public void init(Row row) {
        building = row.getCellByName("building").getInt();
        equip = row.getCellByName("equip").getInt();
        titan = row.getCellByName("titan").getInt();
        zombie = row.getCellByName("zombie").getInt();
        hero = row.getCellByName("hero").getInt();
        fighter = row.getCellByName("fighter").getInt();
    }

    @MessageField(name = "b")
    public int getBuilding() {
        return building;
    }
    
    @MessageField(name = "e")
    public int getEquip() {
        return equip;
    }
    
    @MessageField(name = "t")
    public int getTitan() {
        return titan;
    }
    
    @MessageField(name = "z")
    public int getZombie() {
        return zombie;
    }
    
    @MessageField(name = "h")
    public int getHero() {
        return hero;
    }

    @MessageField(name = "f")
    public int getFighter() { return fighter; }
}
