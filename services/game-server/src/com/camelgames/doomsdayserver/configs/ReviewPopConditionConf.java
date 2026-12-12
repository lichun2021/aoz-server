package com.camelgames.doomsdayserver.configs;

import com.camelgames.messages.MessageBase;

public class ReviewPopConditionConf extends MessageBase {
    int id;
    boolean open;
    int param;
    int dailyCount;
    int totalCount;
    String conditionAction;

    public void init(Row row) {
        id = row.getCellByName("id").getInt(0);
        open = row.getCellByName("switch").getInt(0) == 1;
        conditionAction = row.getCellByName("action").getString();
        param = row.getCellByName("param").getInt(0);
        dailyCount = row.getCellByName("dailyCount").getInt(0);
        totalCount = row.getCellByName("totalCount").getInt(0);
    }

    public int getId() {
        return id;
    }

    public boolean isOpen() {
        return open;
    }

    public int getParam() {
        return param;
    }

    public int getDailyCount() {
        return dailyCount;
    }

    public int getTotalCount() {
        return totalCount;
    }

    public String getConditionAction() {
        return conditionAction;
    }

}
