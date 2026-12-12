package com.camelgames.doomsdayserver.messagepack.messages.activity;

import java.util.List;

import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class ExchangeActivityMessage extends ItemActivityMessage {

    @MessageField(name = "data")
    public List<ExchangeActivityDataMessage> data = Lists.newArrayList();

    @MessageField(name = "it_names")
    public List<CustomItemName> customItemNames = Lists.newArrayList();

    @MessageField(name = "jump", comments = "jump跳转相关的信息描述")
    public List<ExchangeJumpConfMessage> jumpConfs = Lists.newArrayList();

}
