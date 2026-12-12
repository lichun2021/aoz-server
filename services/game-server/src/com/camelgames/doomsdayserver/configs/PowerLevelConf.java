package com.camelgames.doomsdayserver.configs;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class PowerLevelConf extends MessageBase {
    int powerLevel;
    int powerScore;
    public void init(Row row) {
        powerLevel = row.getCellByName("powerLevel").getInt();
        powerScore = row.getCellByName("powerScore").getInt();
    }
    
    @MessageField(name = "lv")
    public int getPowerLevel() {
        return powerLevel;
    }
    
    @MessageField(name = "sc")
    public int getPowerScore() {
        return powerScore;
    }
}
