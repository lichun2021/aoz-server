package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMailCityMove extends MessageBase {

    @MessageField(name = "X")
    public int x;

    @MessageField(name = "Y")
    public int y;

    @MessageField(name = "dan")
    public String defAlliName;

}
