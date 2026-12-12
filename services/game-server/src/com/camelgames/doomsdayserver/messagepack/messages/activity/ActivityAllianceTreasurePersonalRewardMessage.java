package com.camelgames.doomsdayserver.messagepack.messages.activity;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.List;

public class ActivityAllianceTreasurePersonalRewardMessage extends MessageBase {

    @MessageField(name = "mj")
    public Long mojo;
    
    @MessageField(name = "re")
    public List<Reward> rewards; // 奖励
    
    @MessageField(name = "st")
    public Integer status; // 0 未完成   1 完成可领奖  2 领完

    @MessageField(name = "i_n")
    public Boolean isNew;
}
