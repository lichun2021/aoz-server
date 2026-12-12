package com.camelgames.doomsdayserver.configs;

import com.google.common.collect.Maps;

import java.util.List;
import java.util.Map;

public class PopularitySeasonConf {
    // 赛季id
    private int id;
    // 考虑赛季跨年的情况  2022:[11],2023:[0,1,2]
    private Map<Integer, List<Integer>> months = Maps.newConcurrentMap();
    private long begin;
    private long end;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Map<Integer, List<Integer>> getMonths() {
        return months;
    }

    public void setMonths(Map<Integer, List<Integer>> months) {
        this.months = months;
    }

    public long getBegin() {
        return begin;
    }

    public void setBegin(long begin) {
        this.begin = begin;
    }

    public long getEnd() {
        return end;
    }

    public void setEnd(long end) {
        this.end = end;
    }
}
