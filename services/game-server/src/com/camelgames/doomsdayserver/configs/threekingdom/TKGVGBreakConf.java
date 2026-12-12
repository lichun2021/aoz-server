package com.camelgames.doomsdayserver.configs.threekingdom;

import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.Row;
import com.google.common.collect.Lists;

public class TKGVGBreakConf {
    private int id;
    private int type;
    private List<Integer> effect = Lists.newArrayList();
    private int lvValue;
    private int heavy;
    
    public TKGVGBreakConf(Row row) {
        id = row.getCellByName("id").getInt();
        type = row.getCellByName("type").getInt();
        effect = GameUtility.splitAsIntegerList(row.getCellByName("effect").getString(), ",");
        lvValue = row.getCellByName("lvValue").getInt();
        heavy = row.getCellByName("heavy").getInt();
    }

    public int getId() {
        return id;
    }

    public int getType() {
        return type;
    }

    public List<Integer> getEffect() {
        return effect;
    }

    public int getLvValue() {
        return lvValue;
    }

    public int getHeavy() {
        return heavy;
    }
}
