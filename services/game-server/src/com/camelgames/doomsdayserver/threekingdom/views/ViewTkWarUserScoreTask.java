package com.camelgames.doomsdayserver.threekingdom.views;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewTkWarUserScoreTask extends MessageBase {
    @MessageField(name = "p")
    public Integer phase;
    
    @MessageField(name = "t", comments = "目标值 ")
    public Integer target;
    
    @MessageField(name = "s", comments = "状态 0未完成 1已完成2已领奖")
    public Integer status;
    
    @MessageField(name = "r")
    public List<Reward> rewards;
}
