package com.camelgames.doomsdayserver.configs;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.utils.StringUtil;
import com.camelgames.messages.MessageBase;
import com.google.common.collect.Lists;

public class ComebackGameRewardConf extends MessageBase {

    private int cityLevel;
    private int leaveGameTime;
    private List<Reward> rewards = Lists.newArrayList();

    public void init(Row row) {
        this.cityLevel = ConfUtil.getDataLevel(row.getCellByName("citylevel").getInt());
        this.leaveGameTime = row.getCellByName("leavegametime").getInt();
        String rewardStr = row.getCellByName("rewards").getString();
        if (!StringUtil.isNullOrTrimEmpty(rewardStr)) {
            ConfUtil.parseReward(rewardStr, rewards);
        }
    }

    public int getCityLevel() {
        return cityLevel;
    }
    
    public List<Reward> getRewards() {
        return rewards;
    }

    public int getLeaveGameTime() {
        return leaveGameTime;
    }

}
