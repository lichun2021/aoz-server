package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewDismissEnemyRally extends MessageBase {

    @MessageField(name = "n")
    public String name;

    @MessageField(name = "x")
    public int x;

    @MessageField(name = "y")
    public int y;

}
