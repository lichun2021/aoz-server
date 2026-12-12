package com.camelgames.doomsdayserver.configs.survivalwar;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.tools.RandomElementFactory;
import com.google.common.collect.Maps;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

public class SurvivalWarMonsterConfig {
    private int id;
    private String name;
    private int icon;
    private int soldierPop;
    private List<Integer> effects; // 开服时间>=540天
    private List<Integer> effects1; // 开服时间>=300天
    private List<Integer> effects2; // 开服时间>=150天
    private List<Integer> effects3; // 开服时间<150天

    private List<Integer> titans = new ArrayList<>();
    private int warplane;
    private Map<Integer, Integer> soldierProb = new HashMap<>();

    public void init(Row row) {
        id = row.getInt("id");
        name = row.getString("name");
        icon = row.getInt("picture");
        soldierPop = row.getInt("count");
        effects = GameUtility.convertStringToList(row.getString("effect"), Integer.class);
        effects1 = GameUtility.convertStringToList(row.getString("effect1"), Integer.class);
        effects2 = GameUtility.convertStringToList(row.getString("effect2"), Integer.class);
        effects3 = GameUtility.convertStringToList(row.getString("effect3"), Integer.class);
        titans = GameUtility.convertStringToList(row.getString("titan"), Integer.class);
        warplane = row.getInt("warPlane", 0);
        soldierProb = GameUtility.convertListStringToMap(row.getString("monster"));
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getIcon() {
        return icon;
    }

    public int getSoldierPop() {
        return soldierPop;
    }

    public List<Integer> getEffects(int openDay) {
        if (openDay >= 540) {
            return effects;
        } else if (openDay >= 300) {
            return effects1;
        } else if (openDay >= 150) {
            return effects2;
        } else {
            return effects3;
        }
    }

    public List<Integer> getEffects() {
        return effects;
    }

    public List<Integer> getEffects1() {
        return effects1;
    }

    public List<Integer> getEffects2() {
        return effects2;
    }

    public List<Integer> getEffects3() {
        return effects3;
    }

    public List<Integer> getTitans() {
        return Collections.unmodifiableList(titans);
    }

    public int getWarplane() {
        return warplane;
    }

    public Map<Integer, Integer> getSoldierProb() {
        return soldierProb;
    }

    public Map<Integer, Integer> randomSoldiers() {
        int interval = 100;
        Map<Integer, Float> soldiers = Maps.newHashMap();
        RandomElementFactory<Integer> fac = new RandomElementFactory<Integer>();
        for (Entry<Integer, Integer> entry : soldierProb.entrySet()) {
            fac.add(entry.getKey(), entry.getValue());
        }
        for (int i = 1; i <= soldierPop / interval; i += 1) {
            int gid = fac.get();
            float newCount = ((float) interval) / WarriorConfManager.getInstance().getWarriorConf(gid).getPopulation();
            if (soldiers.containsKey(gid)) {
                newCount += soldiers.get(gid);
            }
            soldiers.put(gid, newCount);
        }
        Map<Integer, Integer> r = Maps.newHashMap();
        for (Entry<Integer, Float> entry : soldiers.entrySet()) {
            r.put(entry.getKey(), (int) Math.ceil(entry.getValue()));
        }
        return r;
    }
}
