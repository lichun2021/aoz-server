package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.doomsdayserver.GameEnums.KingdomWarStatus;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewKingdomWar extends MessageBase {
    @MessageField(name = "s")
    public KingdomWarStatus status;
    @MessageField(name = "tf")
    public int timeLeft;
    @MessageField(name = "a_name")
    public String allianceShortName; // v1
    @MessageField(name = "a_f_name")
    public String allianceFullName; // v1
    @MessageField(name = "x")
    public int x;
    @MessageField(name = "y")
    public int y;
    @MessageField(name = "a_flag")
    public String allianceFlag; // v2
    @MessageField(name = "a_id")
    public Long allianceId; // v3
    @MessageField(name = "asid")
    public Integer allianceServerId;// 联盟serverId
}
