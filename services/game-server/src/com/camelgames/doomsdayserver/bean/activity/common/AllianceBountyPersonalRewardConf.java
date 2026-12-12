package com.camelgames.doomsdayserver.bean.activity.common;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class AllianceBountyPersonalRewardConf extends MessageBase {
    private int level;
    private int bounty;
    private List<Reward> freeRewards;
    private List<Reward> paidRewards;
    private int refundMojo;
    
    public AllianceBountyPersonalRewardConf() {}
    
    public AllianceBountyPersonalRewardConf(Row row) {
        level = row.getCellByName("personalRewardID").getInt();
        bounty = row.getCellByName("bounty").getInt();
        freeRewards = ConfUtil.parseRewardStr(row.getCellByName("freeReward").getString());
        paidRewards = ConfUtil.parseRewardStr(row.getCellByName("paidReward").getString());
        refundMojo = row.getCellByName("paidValue").getInt();
    }
    
    @MessageField(name = "lv", comments = "奖励的等级")
    public int getLevel() {
        return level;
    }
    
    @MessageField(name = "b", comments = "赏金要求")
    public int getBounty() {
        return bounty;
    }
    
    @MessageField(name = "free", comments = "免费里程碑奖励")
    public List<Reward> getFreeRewards() {
        return freeRewards;
    }
    
    @MessageField(name = "paid", comments = "付费里程碑奖励")
    public List<Reward> getPaidRewards() {
        return paidRewards;
    }
    
    public int getRefundMojo() {
        return refundMojo;
    }
}
