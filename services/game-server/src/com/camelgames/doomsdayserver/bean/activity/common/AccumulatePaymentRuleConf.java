package com.camelgames.doomsdayserver.bean.activity.common;

import java.util.Collections;
import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;

public class AccumulatePaymentRuleConf {
    private int mojo;
    private List<Reward> rewards;
    private String textId;

    public AccumulatePaymentRuleConf(Row row) {
        mojo = row.getInt("mojo");
        rewards = Collections.unmodifiableList(ConfUtil.parseRewardStr(row.getString("bonus_reward")));
        textId = row.getString("text_id");
    }

    public int getMojo() {
        return mojo;
    }

    public List<Reward> getRewards() {
        return rewards;
    }

    public String getTextId() {
        return textId;
    }
   
}
