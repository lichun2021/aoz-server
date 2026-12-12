package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.List;

public class ViewStageReward extends MessageBase {
    @MessageField(name = "s_id")
    public Integer stageId;
    @MessageField(name = "p")
    public Integer point;
    @MessageField(name = "s", comments = "状态用枚举RewardStatus")
    public Integer state;
    @MessageField(name = "r")
    public List<Reward> rewards;
    @MessageField(name = "un")
    public Integer unlock;
}
