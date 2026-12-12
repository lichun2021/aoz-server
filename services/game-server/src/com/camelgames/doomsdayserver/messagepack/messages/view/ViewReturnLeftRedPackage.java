package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewReturnLeftRedPackage extends MessageBase {
    @MessageField(name = "lm")
    public Integer leftMojo;
    @MessageField(name = "lr")
    public Integer leftRedPackageCount;
}
