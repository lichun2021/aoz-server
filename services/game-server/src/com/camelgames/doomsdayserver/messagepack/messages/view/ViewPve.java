package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewPve extends MessageBase {

    @MessageField(name = "data")
    public List<Integer> data;

    @MessageField(name = "isf")
    public Integer pveTip;

}
