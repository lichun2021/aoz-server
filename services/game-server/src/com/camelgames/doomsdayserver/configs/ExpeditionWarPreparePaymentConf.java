package com.camelgames.doomsdayserver.configs;

import com.camelgames.doomsdayserver.bean.Reward;
import com.google.common.collect.Lists;
import org.apache.commons.lang.StringUtils;

import java.util.List;

public class ExpeditionWarPreparePaymentConf extends PaymentConf {

    private List<Reward> rewards = Lists.newArrayList();
    private int taskType;
    private int count;

    public ExpeditionWarPreparePaymentConf(Row row, int index) {
        super(row, index);
        String rewardStr = row.getCellByName("rewards").getString();
        if (StringUtils.isNotEmpty(rewardStr)) {
            rewards = ConfUtil.parseRewardStr(rewardStr);
        }
        this.taskType = row.getInt("task_type");
        this.count = row.getInt("cout");
    }

    public List<Reward> getRewards() {
        return rewards;
    }

    public int getCount() {
        return count;
    }

    public int getTaskType() {
        return taskType;
    }
}
