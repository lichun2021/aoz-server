package com.camelgames.doomsdayserver.configs;

import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.GameUtility;
import com.google.common.collect.Maps;

public class SeaGroupConf2 {

    private Map<Integer, List<Integer>> groupRateMap = Maps.newHashMap();

    public void init(Row row) throws Exception {
        for (int i = 1; i <= 10; i++) {
            Cell cell = row.getCellByName("group" + i + "Rate");
            if (cell != Cell.Null) {
                List<Integer> list = GameUtility.convertStringToList(cell.getString().replace(";", ","), Integer.class);
                groupRateMap.put(i, list);
            }
        }
    }

    public Map<Integer, List<Integer>> getGroupRateMap() {
        return groupRateMap;
    }

}
