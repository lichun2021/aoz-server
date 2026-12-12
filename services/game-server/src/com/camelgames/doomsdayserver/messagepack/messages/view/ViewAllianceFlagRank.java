package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;

public class ViewAllianceFlagRank extends MessageBase {
    @MessageField(name = "u")
    public ViewUserSimple user;
    @MessageField(name = "c")
    public int count;
}