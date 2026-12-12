package com.camelgames.doomsdayserver.configs;

import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import com.google.common.collect.Lists;

public class IntervalConfManager {

    public static List<Integer> convertToResourceInterval(Map<Integer, Integer> map) {
        List<Integer> list = Lists.newArrayList();
        for (Entry<Integer, Integer> ent : map.entrySet()) {
            list.add(ent.getKey());
            list.add(toResourceInterval(ent.getValue()));
        }
        return list;
    }

    public static int toResourceInterval(int num) {
        int index = 1;
        for (IntervalConf conf : ConfigManager.getInstance().getResourceIntervalConfMap().values()) {
            if (conf.getMin() <= num && conf.getMax() >= num) {
                return conf.getId();
            }
        }
        return index;
    }

    public static List<Integer> convertToTroopInterval(Map<Integer, Integer> map) {
        List<Integer> list = Lists.newArrayList();
        for (Entry<Integer, Integer> ent : map.entrySet()) {
            list.add(ent.getKey());
            list.add(toTroopInterval(ent.getValue()));
        }
        return list;
    }

    public static int toTroopInterval(int num) {
        int index = 1;
        if (num > 0) {
            for (IntervalConf conf : ConfigManager.getInstance().getTroopIntervalConfMap().values()) {
                if (conf.getMin() <= num && conf.getMax() >= num) {
                    return conf.getId();
                }
            }
        }
        return index;
    }

}
