package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;

public class ViewMailDestroyAllianceBuilding extends MessageBase {
    @MessageField(name = "pbid")
    public Long playBackId;
    @MessageField(name = "sn")
    public String shortName;
    @MessageField(name = "g")
    public Integer gid;
    @MessageField(name = "l")
    public Integer level;
    @MessageField(name = "x")
    public Integer x;
    @MessageField(name = "y")
    public Integer y;
    @MessageField(name = "attacker")
    public ViewUserSimple attacker;
}
