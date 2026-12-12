package com.camelgames.doomsdayserver.messagepack.messages.view.blackfriday;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewStarLvlRwd extends MessageBase {

    @MessageField(name = "l", comments = "等级")
    public int lvl;

    /*@MessageField(name = "r", comments = "奖励")
    public List<Reward> rwds = Lists.newArrayList();*/

    @MessageField(name = "s", comments = "状态:0表示未领取 1:表示可以领取 2:表示已经领取")
    public int status;

}