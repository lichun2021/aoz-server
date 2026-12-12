package com.camelgames.doomsdayserver.configs;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.messages.MessageBase;
import com.camelgames.tools.RandomElementFactory;
import com.google.common.collect.Maps;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

public class TrailSoldierConf extends MessageBase {
    int id;
    int soldiersPop;
    List<Map<Integer, Integer>> soldierProb = new ArrayList<>();

    public void init(Row row) {
        id = row.getInt("id");
        soldiersPop = row.getInt("count");
        for (int i = 1; i <= 3; i++) {
            Map<Integer, Integer> prob = GameUtility.convertListStringToMap(row.getString("soilder" + i));
            soldierProb.add(prob);
        }
    }

    public int getId() {
        return id;
    }

    public int getSoldiersPop() {
        return soldiersPop;
    }

    public List<Map<Integer, Integer>> getSoldierProb() {
        return soldierProb;
    }

    public Map<Integer, Integer> randomSoldiers(int index) {
        return randomSoldiers(index, soldiersPop);
    }

    public Map<Integer, Integer> randomSoldiers(int index, int count) {
        int interval = 100;
        Map<Integer, Float> soldiers = Maps.newHashMap();

        //        LoggerService.debug("TrailSoldierConf randomSoldiers start {}", id);
        RandomElementFactory<Integer> fac = new RandomElementFactory<Integer>();
        Map<Integer, Integer> prob = soldierProb.get(index);
        for (Entry<Integer, Integer> entry : prob.entrySet()) {
            fac.add(entry.getKey(), entry.getValue());
        }
        float total = 0;
        for (int i = 1; i <= count / interval; i += 1) {
            int gid = fac.get();
            float newCount = ((float) interval) / WarriorConfManager.getInstance().getWarriorConf(gid).getPopulation();
            //            LoggerService.debug("TrailSoldierConf randomSoldiers random {} gid {} count {}", i, gid, newCount);
            if (soldiers.containsKey(gid)) {
                newCount += soldiers.get(gid);
            }
            soldiers.put(gid, newCount);
        }
        //        LoggerService.debug("TrailSoldierConf randomSoldiers end {}", soldiers.toString());
        Map<Integer, Integer> r = Maps.newHashMap();
        for (Entry<Integer, Float> entry : soldiers.entrySet()) {
            r.put(entry.getKey(), (int) Math.ceil(entry.getValue()));
        }
        return r;
    }
}
