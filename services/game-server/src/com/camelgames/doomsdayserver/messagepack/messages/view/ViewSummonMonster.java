package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewSummonMonster extends MessageBase {

    @MessageField(name = "g")
    public int gid;

    @MessageField(name = "l")
    public int level;

    @MessageField(name = "x")
    public int x;

    @MessageField(name = "y")
    public int y;

}
