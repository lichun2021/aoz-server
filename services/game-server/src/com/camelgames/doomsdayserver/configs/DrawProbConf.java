package com.camelgames.doomsdayserver.configs;

import java.util.List;
import java.util.Map;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

public class DrawProbConf  {

    private int type;
    private List<DrawProbTimesConf> timesList = Lists.newArrayList();

    public static class DrawProbTimesConf {

        private int count;
        private Map<Integer, Integer> groupRateMap = Maps.newHashMap();

        public DrawProbTimesConf(Row row) {
            this.count = row.getCellByName("count").getInt();

            for (int i = 0; i <= 100; i++) {
                Cell cell = row.getCellByName("group" + i);
                if (cell != Cell.Null) {
                    String temp = cell.getString();
                    if (!temp.trim().isEmpty()) {
                        groupRateMap.put(i, cell.getInt());
                    }
                }
            }
        }

        public int getCount() {
            return count;
        }

        public Map<Integer, Integer> getGroupRateMap() {
            return groupRateMap;
        }

    }

    public DrawProbConf() {

    }

    public void init(Row row) {
        this.type = row.getCellByName("type").getInt();
    }

    public void addDrawProbTimeConf(Row row) {
        DrawProbTimesConf conf = new DrawProbTimesConf(row);
        this.timesList.add(conf);
    }

    public int getType() {
        return type;
    }

    public List<DrawProbTimesConf> getTimesList() {
        return timesList;
    }

    public DrawProbTimesConf find(int times) {
        for (DrawProbTimesConf conf : this.timesList) {
            if (conf.getCount() == times)
                return conf;
        }
        return null;
    }

}
