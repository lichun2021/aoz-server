package com.camelgames.doomsdayserver.configs;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

import java.util.List;

public class RoyalWarInspireCostConf extends MessageBase {
    int count;
    List<Integer> cost;

    public void init(Row row) {
        count = row.getInt("times");
        cost = Lists.newArrayList();
        for (int i = 1; i <= 3; i++) {
            int c = row.getInt("cost" + i);
            cost.add(c);
        }
    }

    @MessageField(name = "cnt")
    public int getCount() {
        return count;
    }

    @MessageField(name = "c")
    public List<Integer> getCost() {
        return cost;
    }
}
