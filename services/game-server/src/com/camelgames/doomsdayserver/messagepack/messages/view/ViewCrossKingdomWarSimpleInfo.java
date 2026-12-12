package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewCrossKingdomWarSimpleInfo extends MessageBase {

    @MessageField(name = "wid")
    public long warId;

    @MessageField(name = "att")
    public boolean attack;

    @MessageField(name = "server_id")
    public Integer serverId;

    @MessageField(name = "aid")
    public Long allianceId;

    @MessageField(name = "a_s_name")
    public String allianceShortName;

    @MessageField(name = "aname")
    public String allianceName;

    @MessageField(name = "inb")
    public Boolean inBattle;

    @MessageField(name = "tl")
    public int timeLeft;

    @MessageField(name = "xpr")
    public Integer xpRank;

    @MessageField(name = "xp")
    public Integer xp;

    @MessageField(name = "w_r")
    public Integer winRate;

    @MessageField(name = "xt3p")
    public Long kingAlliPower;

    @MessageField(name = "s_t")
    public Integer startTime;

    @MessageField(name = "s_f")
    public Integer serverFlag;

    @MessageField(name = "kun")
    public String kingdomName;

    @MessageField(name = "k_n")
    public String kingName;

}
