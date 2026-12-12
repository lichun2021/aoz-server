package com.camelgames.doomsdayserver.configs;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.utils.StringUtil;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class ViceCityPackageConf extends MessageBase {

    private int gid;
    private int count;
    private List<Reward> rewards = Lists.newArrayList();

    public void init(Row row) {
        this.gid = row.getCellByName("gid").getInt();
        this.count = row.getCellByName("count").getInt();

        String rewardStr = row.getCellByName("items").getString();
        if (!StringUtil.isNullOrTrimEmpty(rewardStr)) {
            ConfUtil.parseReward(rewardStr, rewards);
        }
    }

    @MessageField(name = "gid")
    public int getGid() {
        return gid;
    }

    @MessageField(name = "c")
    public int getCount() {
        return count;
    }

    @MessageField(name = "r")
    public List<Reward> getRewards() {
        return rewards;
    }

}
