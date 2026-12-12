package com.camelgames.doomsdayserver.configs;

import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.google.common.collect.Lists;

public class CustomPaymentConf extends PaymentConf {

    List<Integer> rewards = Lists.newArrayList();
    int max;

    public CustomPaymentConf(Row row, int index) {
        super(row, index);
        List<Integer> list = GameUtility.convertStringToList(row.getCellByName("rewards").getString().replaceAll(";", ","), Integer.class);

        List<Integer> rewards = Lists.newArrayList();
        for (int idx = 0; idx < list.size(); idx += 4) {
            int g = list.get(idx);
            int l = ConfUtil.getDataLevel(list.get(idx + 1));
            int c = list.get(idx + 2);
            int m = list.get(idx + 3);
            rewards.add(g);
            rewards.add(l);
            rewards.add(c);
            rewards.add(m);
        }
        this.rewards = rewards;
        max = row.getCellByName("max").getInt();
    }

    public List<Integer> getRewards() {
        return rewards;
    }

    public int getMax() {
        return max;
    }

}
