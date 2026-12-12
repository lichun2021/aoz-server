package com.camelgames.doomsdayserver.configs;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.List;

public class DecorateSuitConf extends MessageBase {
    int id;
    int level;
    List<Integer> effect;

    public void init(Row row) {
        id = row.getInt("suitgid");
        level = ConfUtil.getDataLevel(row.getInt("level"));
        effect = GameUtility.convertStringToList(row.getString("effect"), Integer.class);
    }

    public int getId() {
        return id;
    }

    @MessageField(name = "lv")
    public int getLevel() {
        return level;
    }

    @MessageField(name = "e")
    public List<Integer> getEffect() {
        return effect;
    }
}
