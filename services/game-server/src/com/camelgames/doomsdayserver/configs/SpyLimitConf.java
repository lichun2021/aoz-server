package com.camelgames.doomsdayserver.configs;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class SpyLimitConf extends MessageBase {
    int cityLevel;
    int spyCityLevel;

    public void init(Row row) {
        cityLevel = ConfUtil.getDataLevel(row.getCellByName("citylv").getInt());
        spyCityLevel = ConfUtil.getDataLevel(row.getCellByName("spycitylv").getInt());
    }

    @MessageField(name = "c_lv")
    public int getCityLevel() {
        return cityLevel;
    }

    @MessageField(name = "sc_lv")
    public int getSpyCityLevel() {
        return spyCityLevel;
    }
}
