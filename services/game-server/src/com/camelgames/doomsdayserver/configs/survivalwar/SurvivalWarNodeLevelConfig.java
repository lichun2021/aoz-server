package com.camelgames.doomsdayserver.configs.survivalwar;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.List;

public class SurvivalWarNodeLevelConfig extends MessageBase {
    private int level;
    private int firstPoint;
    private int timePoint;
    private int garrison; // 驻防上限
    private List<Integer> soldiers;
    private int extraPoint;

    public void init(Row row) {
        level = row.getInt("lv");
        firstPoint = row.getInt("firstPoint");
        timePoint = row.getInt("timePoint");
        garrison = row.getInt("garrison");
        soldiers = GameUtility.convertStringToList(row.getString("soldiers"), Integer.class);
        extraPoint = row.getInt("extraPoint");
    }

    @MessageField(name = "lv")
    public int getLevel() {
        return level;
    }

    @MessageField(name = "first_p")
    public int getFirstPoint() {
        return firstPoint;
    }

    @MessageField(name = "time_p")
    public int getTimePoint() {
        return timePoint;
    }

    @MessageField(name = "gar")
    public int getGarrison() {
        return garrison;
    }

    @MessageField(name = "soldiers")
    public List<Integer> getSoldiers() {
        return soldiers;
    }

    @MessageField(name = "ext_p")
    public int getExtraPoint() {
        return extraPoint;
    }
}
