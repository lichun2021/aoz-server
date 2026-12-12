package com.camelgames.doomsdayserver.survivalwar.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewSWAllianceRecord extends MessageBase {
    @MessageField(name = "s")
    public int season;
    @MessageField(name = "r")
    public int round;
    @MessageField(name = "w")
    public long warId;
    @MessageField(name = "a_r")
    public int allianceRank;
    @MessageField(name = "u_r")
    public int userRank;
    @MessageField(name = "st")
    public long startTime;
    @MessageField(name = "xp")
    public int ladderXP;
}
