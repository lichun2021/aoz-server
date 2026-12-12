package com.camelgames.doomsdayserver.messagepack.messages.activity;

import java.util.List;

import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class TurntableActivityMessage extends ItemActivityMessage {

    @MessageField(name = "data")
    public List<TurntableActivityDataMessage> data = Lists.newArrayList();

}
