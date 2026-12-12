package com.camelgames.doomsdayserver.configs.valleywar;

import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.Row;
import com.google.common.collect.Lists;

public class GvgInspireConf {
    private int id;
    private int type;
    private List<Integer> effect = Lists.newArrayList();
    private int lvValue;
    private int lv;
    private int heavy;
    private String text;
    
    public GvgInspireConf(Row row) {
        id = row.getCellByName("id").getInt();
        type = row.getCellByName("type").getInt();
        effect = GameUtility.splitAsIntegerList(row.getCellByName("effect").getString(), ",");
        lvValue = row.getCellByName("lvValue").getInt();
        lv = row.getCellByName("lv").getInt();
        heavy = row.getCellByName("heavy").getInt();
        text = row.getCellByName("text").getString();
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

    public int getLv() {
        return lv;
    }

    public int getHeavy() {
        return heavy;
    }
    
    public String getText() {
        return text;
    }
    
}
