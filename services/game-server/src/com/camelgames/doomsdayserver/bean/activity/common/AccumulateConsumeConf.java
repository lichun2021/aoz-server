package com.camelgames.doomsdayserver.bean.activity.common;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;

public class AccumulateConsumeConf extends CommonActivityConf {
    List<AccumulateConsumeRuleConf> ruleList = new ArrayList<AccumulateConsumeRuleConf>();

    public List<AccumulateConsumeRuleConf> getRuleList() {
        return ruleList;
    }

    public void setRuleList(List<AccumulateConsumeRuleConf> ruleList) {
        this.ruleList = ruleList;
    }

    @Override
    public void init() {

    }

    public static class AccumulateConsumeRuleConf {
        private int mojo;
        private List<Reward> rewards;
        private String textId;

        public AccumulateConsumeRuleConf(Row row) {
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

    public AccumulateConsumeRuleConf getRuleConf(int mojo) {
        for (AccumulateConsumeRuleConf conf : ruleList) {
            if (conf.getMojo() == mojo) {
                return conf;
            }
        }
        return null;
    }

}