package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class ViewMailViceCitySetChief extends MessageBase {

    @MessageField(name = "gid")
    public Integer gid;

    @MessageField(name = "buffs")
    public List<Integer> buffs = Lists.newArrayList();

}
