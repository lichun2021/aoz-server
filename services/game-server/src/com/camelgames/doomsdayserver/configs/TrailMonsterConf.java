package com.camelgames.doomsdayserver.configs;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.messages.MessageBase;
import com.camelgames.tools.RandomElementFactory;
import com.google.common.collect.Maps;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

public class TrailMonsterConf extends MessageBase {
    int id;
    int soldiersPop;
    Map<Integer, Integer> monsterProb = new HashMap<>();
    Map<Integer, Integer> effect = new HashMap<>();
    List<Integer> titans;
    int warplane;
    int star;
    int power;

    public void init(Row row) {
        id = row.getInt("id");
        soldiersPop = row.getInt("count");
        monsterProb = GameUtility.convertListStringToMap(row.getString("monster"));
        effect = GameUtility.convertListStringToMap(row.getString("effect"));
        titans = GameUtility.convertStringToList(row.getString("titan"), Integer.class);
        warplane = row.getInt("warPlane", 0);
        star = row.getInt("star");
        power = row.getInt("power", 0);
    }

    public int getId() {
        return id;
    }

    public int getSoldiersPop() {
        return soldiersPop;
    }

    public Map<Integer, Integer> getMonsterProb() {
        return monsterProb;
    }

    public Map<Integer, Integer> getEffect() {
        return Collections.unmodifiableMap(effect);
    }

    public List<Integer> getTitans() {
        return Collections.unmodifiableList(titans);
    }

    public int getWarplane() {
        return warplane;
    }

    public Map<Integer, Integer> randomSoldiers() {
        int interval = 100;
        Map<Integer, Float> soldiers = Maps.newHashMap();
//        LoggerService.debug("TrailMonsterConf randomSoldiers start {}", id);
        RandomElementFactory<Integer> fac = new RandomElementFactory<Integer>();
        for (Entry<Integer, Integer> entry : monsterProb.entrySet()) {
            fac.add(entry.getKey(), entry.getValue());
        }
        for (int i = 1; i <= soldiersPop / interval; i += 1) {
            int gid = fac.get();
            float newCount = ((float) interval) / WarriorConfManager.getInstance().getWarriorConf(gid).getPopulation();
//            LoggerService.debug("TrailMonsterConf randomSoldiers random {} gid {} count {}", i, gid, newCount);
            if (soldiers.containsKey(gid)) {
                newCount += soldiers.get(gid);
            }
            soldiers.put(gid, newCount);
        }

//        LoggerService.debug("TrailMonsterConf randomSoldiers end {}", soldiers.toString());
        Map<Integer, Integer> r = Maps.newHashMap();
        for (Entry<Integer, Float> entry : soldiers.entrySet()) {
            r.put(entry.getKey(), (int) Math.ceil(entry.getValue()));
        }
        return r;
    }

    public int getStar() {
        return star;
    }

    public int getPower() {
        return power;
    }
}
