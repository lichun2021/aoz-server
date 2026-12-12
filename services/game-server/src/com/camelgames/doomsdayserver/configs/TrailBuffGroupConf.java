package com.camelgames.doomsdayserver.configs;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.ArrayList;
import java.util.List;

public class TrailBuffGroupConf extends MessageBase {
    int id;
    List<Integer> effect = new ArrayList<>();
    String icon;
    int rank;

    public void init(Row row) {
        id = row.getInt("id");
        effect = GameUtility.convertStringToList(row.getString("effect"), Integer.class);
        icon = row.getString("icon");
        rank = row.getInt("rank");
    }

    @MessageField(name = "i")
    public int getId() {
        return id;
    }

    @MessageField(name = "eff")
    public List<Integer> getEffect() {
        return effect;
    }

    @MessageField(name = "ic")
    public String getIcon() {
        return icon;
    }

    @MessageField(name = "r")
    public int getRank() {
        return rank;
    }
}
