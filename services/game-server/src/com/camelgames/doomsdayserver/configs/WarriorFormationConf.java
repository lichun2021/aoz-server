package com.camelgames.doomsdayserver.configs;

import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class WarriorFormationConf extends MessageBase {
    int wtype;
    List<Float> groupConfig;

    public void init(Row row) {
        wtype = row.getCellByName("warriorModelType").getInt(0);
        groupConfig = GameUtility.convertStringToList(row.getCellByName("groupConfig").getString(), Float.class);
    }

    @MessageField(name = "wty")
    public int getWtype() {
        return wtype;
    }

    @MessageField(name = "gc")
    public List<Float> getGroupConfig() {
        return groupConfig;
    }
}
