package com.camelgames.doomsdayserver.configs;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class PowerTargetConf extends MessageBase {
    int cityLevel;
    int powerScore;
    int buildingScore;
    int equipScore;
    int titanScore;
    int zombieScore;
    int heroScore;
    int fighterScore;
    
    public void init(Row row) {
        cityLevel = row.getCellByName("cityLevel").getInt();
        powerScore = row.getCellByName("powerScore").getInt();
        buildingScore = row.getCellByName("buildingScore").getInt();
        equipScore = row.getCellByName("equipScore").getInt();
        titanScore = row.getCellByName("titanScore").getInt();
        zombieScore = row.getCellByName("zombieScore").getInt();
        heroScore = row.getCellByName("heroScore").getInt();
        fighterScore = row.getCellByName("fighterScore").getInt();
    }
    
    @MessageField(name = "lv")
    public int getPowerLevel() {
        return cityLevel;
    }
    
    @MessageField(name = "po")
    public int getPowerScore() {
        return powerScore;
    }
    
    @MessageField(name = "bu")
    public int getBuildingScore() {
        return buildingScore;
    }
    
    @MessageField(name = "eq")
    public int getEquipScore() {
        return equipScore;
    }
    
    @MessageField(name = "ti")
    public int getTitanScore() {
        return titanScore;
    }
    
    @MessageField(name = "zo")
    public int getZombieScore() {
        return zombieScore;
    }
    
    @MessageField(name = "he")
    public int getHeroScore() {
        return heroScore;
    }

    @MessageField(name = "fs")
    public int getFighterScore() {
        return fighterScore;
    }
}

