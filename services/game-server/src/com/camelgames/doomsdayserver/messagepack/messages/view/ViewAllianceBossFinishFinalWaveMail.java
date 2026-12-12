package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewAllianceBossFinishFinalWaveMail extends MessageBase {
    @MessageField(name = "name", comments = "联盟全称")
    public String allianceName;
    
    @MessageField(name = "s_name", comments = "联盟简称")
    public String allianceShortName;
}
