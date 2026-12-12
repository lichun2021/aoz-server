package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.List;

public class ViewDecorateBuilding extends MessageBase {
    @MessageField(name = "id")
    public Long id;
    @MessageField(name = "g")
    public Integer gid;
    @MessageField(name = "l")
    public Integer level;
    @MessageField(name = "x")
    public Integer x;
    @MessageField(name = "y")
    public Integer y;
    @MessageField(name = "units")
    public List<Long> units;
    @MessageField(name = "bg")
    public Long baseId;
}
