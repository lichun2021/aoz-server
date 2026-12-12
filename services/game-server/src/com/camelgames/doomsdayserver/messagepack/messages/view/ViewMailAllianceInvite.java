package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMailAllianceInvite extends MessageBase {

    @MessageField(name = "aicon")
    public String allianceIcon;

    @MessageField(name = "alan")
    public Integer allianceLanguage;

    @MessageField(name = "memc")
    public Integer memberCount;

    @MessageField(name = "max_c")
    public Integer maxMemberCount;

    @MessageField(name = "cname")
    public String cheifName;

    @MessageField(name = "apower")
    public Long alliancePower;

}
