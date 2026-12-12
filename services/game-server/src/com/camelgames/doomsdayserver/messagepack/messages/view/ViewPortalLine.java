package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageAlias;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

@MessageAlias(name = "MapPortalLineData")
public class ViewPortalLine extends MessageBase {
    @MessageField(name = "id")
    public long id;
    @MessageField(name = "from_x")
    public int fromX;
    @MessageField(name = "from_y")
    public int fromY;
    @MessageField(name = "to_x")
    public int toX;
    @MessageField(name = "to_y")
    public int toY;
}
