package com.camelgames.doomsdayserver.configs;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.List;

public class AllianceBuildingHonourConf extends MessageBase {
    private int gid;
    private int serie;
    private List<Integer> effect;
    private int duration;
    private String text;
    private int priority;
    
    public void init(Row row) {
        gid = row.getCellByName("gid").getInt();
        serie = row.getCellByName("serie").getInt();
        effect = GameUtility.convertStringToList(row.getCellByName("effect").getString().replace(";", ","), Integer.class);
        duration = row.getCellByName("duration").getInt();
        text = row.getCellByName("text").getString();
        priority = row.getCellByName("priority").getInt();
    }

    @MessageField(name = "g")
    public int getGid() {
        return gid;
    }

    @MessageField(name = "s")
    public int getSerie() {
        return serie;
    }

    @MessageField(name = "e")
    public List<Integer> getEffect() {
        return effect;
    }

    @MessageField(name = "d")
    public int getDuration() {
        return duration;
    }
    
    @MessageField(name = "t")
    public String getText() {
        return text;
    }

    public int getPriority() {
        return priority;
    }
    
}

