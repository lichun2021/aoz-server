package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;

public class ViewStarMapData extends MessageBase {
    @MessageField(name = "star_id")
    public Integer starId;
    @MessageField(name = "sk")
    public Boolean starKing;
    @MessageField(name = "sn")
    public String starName;
    @MessageField(name = "sw")
    public ViewUserSimple starWinner;
    @MessageField(name = "rw")
    public int realmServerId = -1;
}