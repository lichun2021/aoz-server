package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.List;

public class ViewNewLotteryBox extends MessageBase {
    @MessageField(name = "t", comments = "抽奖累计次数")
    public int times;

    @MessageField(name = "rwd", comments = "奖品")
    public List<Reward> rewards;

    @MessageField(name = "i_n", comments = "是否新增")
    public boolean isNew;
}
