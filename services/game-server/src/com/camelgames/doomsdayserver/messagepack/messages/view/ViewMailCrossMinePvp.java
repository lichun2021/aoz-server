package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMailCrossMinePvp extends MessageBase {
    @MessageField(name = "pbid")
    public Long playBackId;

    @MessageField(name = "atkv")
    public Boolean atkVictory;

    @MessageField(name = "rob")
    public Integer robResource;

    @MessageField(name = "a_n_id")
    public Long attackerNodeId;

    @MessageField(name = "atks")
    public List<ViewMailBattleUser> attackers;

    @MessageField(name = "d_n_id")
    public Long defenderNodeId;

    @MessageField(name = "defs")
    public List<ViewMailBattleUser> defenders;

}