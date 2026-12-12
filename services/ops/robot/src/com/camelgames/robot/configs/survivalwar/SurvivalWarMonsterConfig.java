package com.camelgames.robot.configs.survivalwar;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.robot.configs.Row;
import com.camelgames.robot.configs.WarriorConfManager;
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
    private List<Integer> effects;
    private List<Integer> titans = new ArrayList<>();
    private int warplane;
    private Map<Integer, Integer> soldierProb = new HashMap<>();

    public void init(Row row) {
        id = row.getInt("id");
        name = row.getString("name");
        icon = row.getInt("picture");
        soldierPop = row.getInt("count");
        effects = GameUtility.convertStringToList(row.getString("effect"), Integer.class);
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

    public List<Integer> getEffects() {
        return effects;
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
