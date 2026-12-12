package com.camelgames.doomsdayserver.configs;

import com.camelgames.messages.MessageBase;

public class ExpeditionSuitConf extends MessageBase {

    int gid;
    int level;
    int count;
    int p1;
    int p2;

    public ExpeditionSuitConf() {

    }

    public void init(Row row) {
        this.gid = row.getCellByName("gid").getInt();
        this.level = ConfUtil.getDataLevel(row.getCellByName("level").getInt());
        this.count = row.getCellByName("count").getInt();
        this.p1 = row.getCellByName("p1").getInt(0);
        this.p2 = row.getCellByName("p2").getInt(0);
    }

    public int getGid() {
        return gid;
    }

    public int getLevel() {
        return level;
    }

    public int getCount() {
        return count;
    }

    public int getP1() {
        return p1;
    }

    public int getP2() {
        return p2;
    }

}
