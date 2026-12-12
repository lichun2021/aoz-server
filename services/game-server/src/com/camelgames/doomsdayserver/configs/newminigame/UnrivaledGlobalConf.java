package com.camelgames.doomsdayserver.configs.newminigame;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.doomsdayserver.configs.Sheet;
import com.google.common.collect.Lists;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class UnrivaledGlobalConf {
    private final Map<String, Row> rowMap = new HashMap<String, Row>();
    private int teamLifeFactor = 1000;

    private List<Integer> radioQuestTimesGet = Lists.newArrayList();

    private int radioQuestTimesReset;
    private int itemIntoBattle;

    public void init(Sheet sheet) {
        List<Row> list = sheet.getRows();
        for (Row row : list) {
            rowMap.put(row.getCellByName("name").getString(), row);
        }
        teamLifeFactor = rowMap.get("teamLifeFactor").getInt("value", 1000);
        radioQuestTimesGet = GameUtility.convertStringToList(rowMap.get("radioQuestTimesGet").getString("value"), Integer.class);
        radioQuestTimesReset = rowMap.get("radioQuestTimesReset").getInt("value", 1);
        itemIntoBattle = rowMap.get("itemIntoBattle").getInt("value");
    }

    public int getTeamLifeFactor() {
        return teamLifeFactor;
    }

    public List<Integer> getRadioQuestTimesGet() {
        return radioQuestTimesGet;
    }

    public int getRadioQuestTimesReset() {
        return radioQuestTimesReset;
    }

    public int getItemIntoBattle() {
        return itemIntoBattle;
    }
}
