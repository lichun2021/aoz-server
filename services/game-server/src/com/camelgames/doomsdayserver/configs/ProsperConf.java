package com.camelgames.doomsdayserver.configs;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.camelgames.Assertion;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ProsperConf extends MessageBase {
    int level;
    int refugeeCount;
    int fightPower;

    Map<Integer, Integer> effectMap;
    List<Integer> effects;

    public void init(Row row) {
        level = row.getInt("ProsperLevel");
        refugeeCount = row.getInt("RefugeeNumber");
        fightPower = row.getInt("fightPower");
        effectMap = new HashMap<Integer, Integer>();
        effects = new ArrayList<Integer>();
        for (int index = 1;; index++) {
            int gid = row.getInt("ProsperEffect" + index, 0);
            if (gid == 0) {
                break;
            }
            int addValue = row.getInt("ProsperEffect" + index + "Add");
            int totalValue = row.getInt("ProsperEffect" + index + "Total");
            effects.add(gid);
            effects.add(addValue);
            effects.add(totalValue);
            Assertion.isFalse(effectMap.containsKey(gid), "prosper conf contain same effect gid!!!level=%d, effect gid=%d", level, gid);
            effectMap.put(gid, totalValue);
        }
        effectMap = Collections.unmodifiableMap(effectMap);
        effects = Collections.unmodifiableList(effects);
    }

    @MessageField(name = "lv")
    public int getLevel() {
        return level;
    }

    @MessageField(name = "c")
    public int getRefugeeCount() {
        return refugeeCount;
    }

    @MessageField(name = "fp")
    public int getFightPower() {
        return fightPower;
    }

    public Map<Integer, Integer> getEffectMap() {
        return effectMap;
    }

    @MessageField(name = "effs")
    public List<Integer> getEffects() {
        return effects;
    }

}
