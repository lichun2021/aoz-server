package com.camelgames.doomsdayserver.configs.newminigame;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.Row;

public class UnrivaledGameDropChallenge extends UnrivaledGameDrop {

    @Override
    public void init(Row row) {
        String idStr = row.getString("id");
        if (idStr.indexOf("_") == -1) {
            id = Integer.valueOf(idStr);
        } else {
            String[] level = idStr.split("_");
            int chapterId = Integer.valueOf(level[0]);
            int sectionId = Integer.valueOf(level[1]);
            id = getLevel(chapterId, sectionId);
        }
        start = row.getInt("start");
        end = row.getInt("end");
        prob = GameUtility.convertStringToIntMap(row.getString("item"));
    }

    public static int getLevel(int chapterId, int sectionId) {
        return (chapterId << 16) | sectionId;
    }
}
