package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewReinforceTroop extends MessageBase {
    @MessageField(name = "id")
    public long id;
    @MessageField(name = "uid")
    public long userId;
    @MessageField(name = "uname")
    public String userName;
    @MessageField(name = "soldiers")
    public List<Integer> soldiers;
}
