package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMailCrossWarDeclare extends MessageBase {
    @MessageField(name = "att")
    public boolean attack;

    @MessageField(name = "server_id")
    public Integer serverId;

    @MessageField(name = "a_s_name")
    public String allianceShortName;

    @MessageField(name = "aname")
    public String allianceName;

    @MessageField(name = "time")
    public Integer declareTime;
}
