package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.google.common.collect.Lists;

public class ViewMailReinforceFail extends MessageBase {

    @MessageField(name = "target")
    public ViewUserSimple target;

    @MessageField(name = "r")
    public Integer reason;

    @MessageField(name = "solider")
    public List<Integer> solider = Lists.newArrayList();

}
