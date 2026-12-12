package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class ViewEWBuff extends MessageBase {

    @MessageField(name = "g")
    public Integer gid;

    @MessageField(name = "b")
    public List<Integer> buffs = Lists.newArrayList();

}
