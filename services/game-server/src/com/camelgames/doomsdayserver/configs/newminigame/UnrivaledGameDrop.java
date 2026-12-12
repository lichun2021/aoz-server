package com.camelgames.doomsdayserver.configs.newminigame;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.Row;
import com.google.common.collect.Maps;

import java.util.Map;

public class UnrivaledGameDrop {
    protected int id;
    protected int start;
    protected int end;
    protected Map<Integer, Integer> prob = Maps.newHashMap();

    public void init(Row row) {
        id = row.getInt("id");
        start = row.getInt("start");
        end = row.getInt("end");
        prob = GameUtility.convertStringToIntMap(row.getString("item"));
    }

    public int getId() {
        return id;
    }

    public int getStart() {
        return start;
    }

    public int getEnd() {
        return end;
    }

    public Map<Integer, Integer> getProb() {
        return prob;
    }
}
