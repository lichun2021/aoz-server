package com.camelgames.doomsdayserver.configs;

import com.camelgames.messages.MessageBase;

public class VipXpConf extends MessageBase {

    private int id;
    private int xp;

    public void init(Row row) {
        this.id = row.getCellByName("id").getInt();
        this.xp = row.getCellByName("xp").getInt();
    }

    public int getId() {
        return id;
    }

    public int getXp() {
        return xp;
    }

}
