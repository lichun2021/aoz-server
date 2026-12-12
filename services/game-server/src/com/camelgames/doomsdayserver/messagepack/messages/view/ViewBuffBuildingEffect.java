package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewBuffBuildingEffect extends MessageBase {
    @MessageField(name = "t")
    public int type;
    @MessageField(name = "v")
    public float value;
    @MessageField(name = "co_l")
    public boolean isCountLimit = false;
}
