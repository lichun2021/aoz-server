package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class ViewKingdomMerge extends MessageBase {

    @MessageField(name = "s")
    public Integer serverId;

    @MessageField(name = "l")
    public List<ViewKingdomUser> list = Lists.newArrayList();

}
