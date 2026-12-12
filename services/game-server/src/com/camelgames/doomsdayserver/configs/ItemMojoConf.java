package com.camelgames.doomsdayserver.configs;

import com.camelgames.messages.MessageBase;

public class ItemMojoConf extends MessageBase {

    int gid;
    int level;
    float mojo;

    public void init(Row row) {
        gid = row.getCellByName("gid").getInt();
        level = ConfUtil.getDataLevel(row.getCellByName("level").getInt());
        mojo = row.getCellByName("mojo").getFloat(0);
    }

    public int getGid() {
        return gid;
    }

    public int getLevel() {
        return level;
    }

    public float getMojo() {
        return mojo;
    }

}
