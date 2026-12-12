package com.camelgames.doomsdayserver.configs;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class KingdomMemberConf extends MessageBase {

    private int id;
    private int type;
    private List<Integer> effects = Lists.newArrayList();

    public void init(Row row) {
        this.id = row.getCellByName("id").getInt();
        this.type = row.getCellByName("type").getInt();

        String data = row.getCellByName("effect").getString();
        effects = GameUtility.convertStringToList(data.replace(";", ","), Integer.class);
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
    public List<Integer> getEffects() {
        return effects;
    }

    public int getEffect(int gid) {
        int value = 0;
        for (int i = 0; i < this.effects.size(); i += 2) {
            if (gid == this.effects.get(i)) {
                value += this.effects.get(i + 1);
            }
        }
        return value;
    }

    public Map<Integer, Integer> getEffectMap() {
        Map<Integer, Integer> map = new HashMap<Integer, Integer>();
        for (int i = 0; i < this.effects.size(); i += 2) {
            GameUtility.addAnyValue(map, effects.get(i), effects.get(i + 1));
        }
        return map;
    }

}
