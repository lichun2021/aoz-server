package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMailAllianceAIInvite extends MessageBase {

    @MessageField(name = "aid")
    public Long allianceId;
    
    @MessageField(name = "afn")
    public String allianceFullName;

    @MessageField(name = "asn")
    public String allianceShortName;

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

    /**
     * 坐标, 要删除
     */
    @MessageField(name = "ax")
    public Integer allianceX;

    @MessageField(name = "ay")
    public Integer allianceY;
}
