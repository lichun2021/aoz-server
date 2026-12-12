package com.camelgames.doomsdayserver.configs;

import com.google.common.collect.Lists;

import java.util.List;

public class RoyalWarMapBuildingConf {
    private int gid;
    private List<Integer> count = Lists.newArrayList();
    private int distance = 0;

    public void init(Row row) {
        gid = row.getInt("gid");
        for (int i = 1; i <= 3; i++) {
            count.add(row.getInt("map" + i));
        }
        distance = row.getInt("minimumdistance", 0);
    }

    public int getGid() {
        return gid;
    }

    public List<Integer> getCount() {
        return count;
    }

    public int getDistance() {
        return distance;
    }
}
