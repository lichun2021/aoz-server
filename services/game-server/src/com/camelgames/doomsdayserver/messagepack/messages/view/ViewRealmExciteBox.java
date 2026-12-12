package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class ViewRealmExciteBox extends MessageBase {

    @MessageField(name = "bid")
    public Integer boxId;

    @MessageField(name = "s")
    public Long score;

    @MessageField(name = "st")
    public Integer status; // 0:未领取 1:可以领取 2:已经领取

    @MessageField(name = "r")
    public List<Reward> rewards = Lists.newArrayList();

}
