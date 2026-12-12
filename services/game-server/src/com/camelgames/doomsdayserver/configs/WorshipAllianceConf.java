package com.camelgames.doomsdayserver.configs;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class WorshipAllianceConf extends MessageBase {
    private int id;
    private int alliancePoint;

    public void init(Row row) {
        this.id = row.getCellByName("id").getInt(0);
        this.alliancePoint = row.getCellByName("alliance_point").getInt(0);
    }

    @MessageField(name = "id")
    public int getId() {
        return id;
    }

    @MessageField(name = "ap")
    public int getAlliancePoint() {
        return alliancePoint;
    }

}
