package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class ViewCustomItem extends MessageBase {

    @MessageField(name = "g")
    public Integer gid;

    @MessageField(name = "m")
    public Integer max;

    @MessageField(name = "l")
    public List<Integer> list = Lists.newArrayList();

}