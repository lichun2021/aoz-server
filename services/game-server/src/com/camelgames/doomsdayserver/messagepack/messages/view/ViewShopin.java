package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class ViewShopin extends MessageBase {

    @MessageField(name = "f")
    public Integer freeTimes;

    @MessageField(name = "t")
    public Integer totalTimes;

    @MessageField(name = "r")
    public List<Integer> res = Lists.newArrayList();

}
