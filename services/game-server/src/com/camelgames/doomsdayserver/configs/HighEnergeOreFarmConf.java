package com.camelgames.doomsdayserver.configs;

import java.util.Collections;
import java.util.Map;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class HighEnergeOreFarmConf extends MessageBase {
    int id;
    int levelMin;
    int levelMax;
    int power;
    int mineLevel;
    int speed;
    Map<Integer, Integer> soldiers;

    public void init(Row row) {
        id = row.getCellByName("id").getInt();
        levelMin = ConfUtil.getDataLevel(row.getCellByName("levelMin").getInt(1));
        levelMax = ConfUtil.getDataLevel(row.getCellByName("levelMax").getInt(1));
        mineLevel = ConfUtil.getDataLevel(row.getCellByName("minelevel").getInt(1));
        speed = row.getCellByName("mineEfficiency").getInt();
        String soldierStr = row.getCellByName("soldiers").getString();
        soldiers = GameUtility.convertListStringToMap(soldierStr.replace(';', ','));
        soldiers = WarriorConfManager.getInstance().converPopToCountMap(soldiers);
        soldiers = Collections.unmodifiableMap(soldiers);
        power = row.getCellByName("fightPower").getInt(0);
    }

    @MessageField(name = "id")
    public int getId() {
        return id;
    }

    @MessageField(name = "lv_min")
    public int getLevelMin() {
        return levelMin;
    }

    @MessageField(name = "lv_max")
    public int getLevelMax() {
        return levelMax;
    }

    @MessageField(name = "p")
    public int getPower() {
        return power;
    }

    @MessageField(name = "m_lv")
    public int getMineLevel() {
        return mineLevel;
    }

    @MessageField(name = "s")
    public int getSpeed() {
        return speed;
    }

    public Map<Integer, Integer> getSoldiers() {
        return soldiers;
    }

}
