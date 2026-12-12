package com.camelgames.doomsdayserver.configs.threekingdom;

import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.Row;
import com.google.common.collect.Lists;

public class TKGVGInspireConf {
    private int id;
    private int type;
    private List<Integer> effect = Lists.newArrayList();
    private int lvValue;
    private int lv;
    private int heavy;
    private String text;
    private String resource;
    private String name;
    
    public TKGVGInspireConf(Row row) {
        id = row.getCellByName("id").getInt();
        type = row.getCellByName("type").getInt();
        effect = GameUtility.splitAsIntegerList(row.getCellByName("effect").getString(), ",");
        lvValue = row.getCellByName("lvValue").getInt();
        lv = row.getCellByName("lv").getInt();
        heavy = row.getCellByName("heavy").getInt();
        text = row.getCellByName("text").getString();
        resource = row.getCellByName("resource").getString();
        name = row.getCellByName("name").getString();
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
    
    public String getResource() {
        return resource;
    }
    
    public String getName() {
        return name;
    }
}
