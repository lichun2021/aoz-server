package com.camelgames.doomsdayserver.royalwar.view;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.List;

public class ViewRWUserScoreTask extends MessageBase {
    @MessageField(name = "p")
    public Integer phase;

    @MessageField(name = "t", comments = "目标值 ")
    public Integer target;

    @MessageField(name = "s", comments = "状态 0未完成 1已完成2已领奖")
    public Integer status;

    @MessageField(name = "r")
    public List<Reward> rewards;
}
