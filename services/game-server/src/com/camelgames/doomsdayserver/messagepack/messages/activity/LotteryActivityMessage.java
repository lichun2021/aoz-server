package com.camelgames.doomsdayserver.messagepack.messages.activity;

import java.util.List;

import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class LotteryActivityMessage extends ItemActivityMessage {

    @MessageField(name = "data")
    public List<LotteryActivityDataMessage> data = Lists.newArrayList();
    @MessageField(name = "it_names")
    public List<CustomItemName> customItemNames = Lists.newArrayList();

}
