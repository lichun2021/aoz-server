package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageAlias;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

@MessageAlias(name = "MapTroopData")
public class ViewMapDefenceTroop extends MessageBase {
    @MessageField(name = "id")
    public long id;
    @MessageField(name = "ct")
    public ViewMapCity city;
    @MessageField(name = "x")
    public int x;
    @MessageField(name = "y")
    public int y;
}
