package com.camelgames.doomsdayserver.configs;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.utils.StringUtil;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class InviteConf extends MessageBase {

    private int id;
    private int type;
    private int targetCount;
    private List<Reward> rewards = Lists.newArrayList();

    public void init(Row row) {
        this.id = row.getCellByName("id").getInt(0);
        this.type = row.getCellByName("type").getInt(0);
        if (this.type == 1) { // 表示数量
            this.targetCount = row.getCellByName("targetCount").getInt(0);
        } else if (this.type == 2) { // 表示等级
            this.targetCount = ConfUtil.getDataLevel(row.getCellByName("targetCount").getInt(0));
        } else if (this.type == 3) {// 被邀请者等级奖励
            this.targetCount = row.getCellByName("targetCount").getInt(0);
        }
        String rewardStr = row.getCellByName("rewards").getString();
        if (!StringUtil.isNullOrTrimEmpty(rewardStr)) {
            ConfUtil.parseReward(rewardStr, rewards);
        }
    }

    @MessageField(name = "id")
    public int getId() {
        return id;
    }

    @MessageField(name = "t")
    public int getType() {
        return type;
    }

    @MessageField(name = "tc")
    public int getTargetCount() {
        return targetCount;
    }

    @MessageField(name = "r")
    public List<Reward> getRewards() {
        return rewards;
    }

}
