package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewChampionVsResult extends MessageBase {

    @MessageField(name = "relds")
    public List<Long> reportId;

    @MessageField(name = "aid1")
    public Long attackAllianceId;

    @MessageField(name = "aid2")
    public Long defendAllianceId;

    @MessageField(name = "bid")
    public Long battleId;

    @MessageField(name = "bet1")
    public long attackBet = 0;

    @MessageField(name = "bet2")
    public long defendBet = 0;

    @MessageField(name = "bet3")
    public Integer selfAttackBet;

    @MessageField(name = "bet4")
    public Integer selfDefendBet;

    public Boolean finish;

}
