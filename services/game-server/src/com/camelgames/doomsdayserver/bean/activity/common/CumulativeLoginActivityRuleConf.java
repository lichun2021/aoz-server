package com.camelgames.doomsdayserver.bean.activity.common;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;

import java.util.Collections;
import java.util.List;

public class CumulativeLoginActivityRuleConf {
    private int day;
    private List<Reward> rewards;
    private String textId;

    public CumulativeLoginActivityRuleConf(Row row) {
        day = row.getInt("day");
        rewards = Collections.unmodifiableList(ConfUtil.parseRewardStr(row.getString("reward")));
        textId = row.getString("text_id");
    }

    public int getDay() {
        return day;
    }

    public List<Reward> getRewards() {
        return rewards;
    }

    public String getTextId() {
        return textId;
    }
   
}
