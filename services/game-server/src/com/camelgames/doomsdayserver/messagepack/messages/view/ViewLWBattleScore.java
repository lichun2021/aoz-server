package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewLWBattleScore extends MessageBase {

    @MessageField(name = "r_s")
    public Long relamScore = -1l;

    @MessageField(name = "r_r")
    public Long relamRank = -1l;

    @MessageField(name = "a_s")
    public Long alliScore = -1l;

    @MessageField(name = "a_r")
    public Long alliRank = -1l;

    @MessageField(name = "u_s")
    public Long userScore = -1l;

    @MessageField(name = "u_r")
    public Long userRank = -1l;
    
}
