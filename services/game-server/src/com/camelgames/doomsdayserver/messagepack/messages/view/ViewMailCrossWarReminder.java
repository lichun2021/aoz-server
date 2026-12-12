package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMailCrossWarReminder extends MessageBase {
    @MessageField(name = "server_id")
    public Integer serverId;

    @MessageField(name = "a_s_name")
    public String allianceShortName;

    @MessageField(name = "aname")
    public String allianceName;
    
    @MessageField(name = "d_id")
    public Long declareId;

}
