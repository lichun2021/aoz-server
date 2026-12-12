package com.camelgames.doomsdayserver.threekingdom.views;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewTKUserContinuousKillLog extends MessageBase {
    @MessageField(name = "t")
    public long updateTime;
    @MessageField(name = "a_s")
    public int atkServerId;
    @MessageField(name = "a_a_n")
    public String atkAllianceShortName;
    @MessageField(name = "a_u")
    public String atkUserName;
    @MessageField(name = "a_u_id")
    public long atkUserId;
    @MessageField(name = "c")
    public int count;
}
