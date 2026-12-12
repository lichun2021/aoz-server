package com.camelgames.doomsdayserver.configs;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import org.apache.commons.lang.StringUtils;

import java.util.List;

public class DecorateLevelupConf extends MessageBase {
    int gid;
    int level;
    int cost;
    List<Integer> effect;
    int power;
    int luxury;
    List<Integer> effect1;
    String des;
    
    public void init(Row row) {
        gid = row.getCellByName("gid").getInt();
        level = ConfUtil.getDataLevel(row.getCellByName("level").getInt());
        cost = row.getCellByName("levelup").getInt();
        effect = GameUtility.convertStringToList(row.getCellByName("effect").getString(), Integer.class);
        power = row.getCellByName("fightPower").getInt();
        luxury = row.getCellByName("luxury").getInt();
        String effStr = row.getCellByName("effect1").getString(null);
        if (!StringUtils.isEmpty(effStr)) {
            effect1 = GameUtility.convertStringToList(effStr, Integer.class);
        }
        des = row.getString("des");
    }

    public int getGid() {
        return gid;
    }

    @MessageField(name = "lv")
    public int getLevel() {
        return level;
    }

    @MessageField(name = "c")
    public int getCost() {
        return cost;
    }

    @MessageField(name = "e")
    public List<Integer> getEffect() {
        return effect;
    }

    @MessageField(name = "p")
    public int getPower() {
        return power;
    }

    @MessageField(name = "l")
    public int getLuxury() {
        return luxury;
    }
    
    @MessageField(name = "e1")
    public List<Integer> getEffect1() {
        return effect1;
    }

    @MessageField(name = "d")
    public String getDes() {
        return des;
    }
}
