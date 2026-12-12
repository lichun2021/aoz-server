package com.camelgames.doomsdayserver.configs;

import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.messages.MessageBase;
import com.google.common.collect.Maps;

public class DrawGroupConf extends MessageBase {

    private int pool;
    private int type;
    private int needLevel;
    private int probability;
    private Map<Integer, List<Integer>> groupRateMap = Maps.newHashMap();

    public DrawGroupConf() {

    }

    public void init(Row row) {
        this.pool = row.getCellByName("pool").getInt();
        this.type = row.getCellByName("type").getInt();
        this.needLevel = ConfUtil.getDataLevel(row.getCellByName("needLevel").getInt());
        this.probability = row.getCellByName("probability").getInt();

        for (int i = 1; i <= 100; i++) {
            Cell cell = row.getCellByName("group" + i + "Rate");
            if (cell != Cell.Null) {
                String temp = cell.getString();
                if (!temp.trim().isEmpty()) {
                    List<Integer> list = GameUtility.convertStringToList(temp.replace(";", ","), Integer.class);
                    groupRateMap.put(i, list);
                }
            }
        }
    }

    public int getPool() {
        return pool;
    }

    public int getType() {
        return type;
    }

    public int getNeedLevel() {
        return needLevel;
    }

    public int getProbability() {
        return probability;
    }

    public Map<Integer, List<Integer>> getGroupRateMap() {
        return groupRateMap;
    }

}
