package com.camelgames.doomsdayserver.configs.newminigame;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.Row;
import com.google.common.collect.Lists;

import java.util.List;

public class UnrivaledGameMonster {
    private int id;
    private List<Integer> items = Lists.newArrayList();

    public void init(Row row) {
        id = row.getInt("id");
        String itemStr = row.getString("item");
        if (itemStr != null) {
            items = GameUtility.convertStringToList(itemStr, Integer.class);
        }
    }

    public int getId() {
        return id;
    }

    public List<Integer> getItems() {
        return items;
    }
}
