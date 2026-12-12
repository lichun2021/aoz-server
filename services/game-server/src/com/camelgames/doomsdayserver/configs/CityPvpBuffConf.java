package com.camelgames.doomsdayserver.configs;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;

public class CityPvpBuffConf {

    int level;
    List<Integer> effects;
    List<Integer> effectTitan = new ArrayList<>();

    public CityPvpBuffConf() {

    }

    public void init(Row row) {
        this.level = ConfUtil.getDataLevel(row.getCellByName("cityLv").getInt());
        String effectStr = row.getCellByName("effect").getString();
        effects = GameUtility.convertStringToList(effectStr.replace(';', ','), Integer.class);
        effects = Collections.unmodifiableList(effects);
        String effectTitanStr = row.getCellByName("effectTitan").getString(null);
        if (effectTitanStr != null) {
            effectTitan = GameUtility.convertStringToList(effectTitanStr.replace(';', ','), Integer.class);
        }
        effectTitan = Collections.unmodifiableList(effectTitan);
    }

    public int getLevel() {
        return level;
    }

    public List<Integer> getEffects() {
        return effects;
    }
    
    public List<Integer> getEffectTitan() {
        return effectTitan;
    }
    
}
