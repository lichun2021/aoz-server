package com.camelgames.doomsdayserver.configs.blackfriday;

import java.util.Collections;
import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;

public class CumuLoginRuleConf {
    private int day;
    private List<Reward> rewards;

    public void init(Row row) {
        day = row.getInt("days");
        rewards = Collections.unmodifiableList(ConfUtil.parseRewardStr(row.getString("rewards")));
    }

    public int getDay() {
        return day;
    }

    public List<Reward> getRewards() {
        return rewards;
    }


}
