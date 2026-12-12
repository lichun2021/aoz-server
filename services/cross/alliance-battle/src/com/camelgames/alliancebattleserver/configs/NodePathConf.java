package com.camelgames.alliancebattleserver.configs;

import com.camelgames.doomsdayserver.configs.Row;

public class NodePathConf {
    private int id1;
    private int id2;

    public NodePathConf(Row row) {
        this.id1 = row.getInt("id1");
        this.id2 = row.getInt("id2");
    }

    public int getId1() {
        return id1;
    }

    public int getId2() {
        return id2;
    }

}
