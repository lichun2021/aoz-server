package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.google.common.collect.Lists;

public class ViewMailTransport extends MessageBase {

    @MessageField(name = "transporter")
    public ViewUserSimple transporter;

    @MessageField(name = "goods")
    public List<Integer> goods = Lists.newArrayList();

}
