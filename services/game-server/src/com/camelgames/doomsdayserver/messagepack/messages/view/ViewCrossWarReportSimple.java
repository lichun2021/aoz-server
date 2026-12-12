package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewCrossWarReportSimple extends MessageBase {

    @MessageField(name = "rid")
    public Long reportId;

    @MessageField(name = "win")
    public Boolean win;

    @MessageField(name = "score")
    public Integer score;

    @MessageField(name = "t")
    public Integer time;

    @MessageField(name = "server_id")
    public Integer serverId;

    @MessageField(name = "aid")
    public Long allianceId;

    @MessageField(name = "aname")
    public String allianceName;

    @MessageField(name = "asname")
    public String allianceShortName;

    @MessageField(name = "atk")
    public Boolean attack;

}
