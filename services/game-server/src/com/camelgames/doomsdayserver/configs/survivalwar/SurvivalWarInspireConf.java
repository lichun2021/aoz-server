package com.camelgames.doomsdayserver.configs.survivalwar;

import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class SurvivalWarInspireConf extends MessageBase{
    private int id;
    private int type;
    private List<Integer> effect = Lists.newArrayList();
    private int lvValue;
    private String text;
    
    public void init(Row row) {
        id = row.getCellByName("id").getInt();
        type = row.getCellByName("type").getInt();
        effect = GameUtility.splitAsIntegerList(row.getCellByName("effect").getString(), ",");
        lvValue = row.getCellByName("lvValue").getInt();
        text = row.getCellByName("text").getString();
    }

    @MessageField(name = "id")
    public int getId() {
        return id;
    }

    @MessageField(name = "t")
    public int getType() {
        return type;
    }

    @MessageField(name = "e")
    public List<Integer> getEffect() {
        return effect;
    }

    @MessageField(name = "lv_value")
    public int getLvValue() {
        return lvValue;
    }
    
    @MessageField(name = "text")
    public String getText() {
        return text;
    }
    
}
