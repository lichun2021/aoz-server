package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class ViewEWBet extends MessageBase {

    @MessageField(name = "wid")
    public long warId;

    @MessageField(name = "rl")
    public List<ViewEWServerSimple> realmList = Lists.newArrayList();

}
