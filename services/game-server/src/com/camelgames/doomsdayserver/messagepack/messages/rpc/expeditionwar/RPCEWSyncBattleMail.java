package com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar;

import java.util.List;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleData;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLWMailPvp;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLWMailSpyActive;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLWMailSpyPassive;
import com.google.common.collect.Lists;

public class RPCEWSyncBattleMail {

    @MessageAction(action = RPCAction.ewSyncBattleMail, internal = true)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "battleId", client = false)
        public Long battleId;

        @MessageField(name = "p", client = false)
        public List<ViewLWMailPvp> pvps = Lists.newArrayList();

        @MessageField(name = "bd", client = false)
        public BattleData battleData;

        @MessageField(name = "nid", client = false)
        public long nodeId;

        @MessageField(name = "st", client = false)
        public int startTime;

        @MessageField(name = "ft", client = false)
        public int finishTime;

        @MessageField(name = "spm", client = false)
        public ViewLWMailSpyPassive spyPassiveMail;

        @MessageField(name = "sam", client = false)
        public ViewLWMailSpyActive spyActiveMail;

        @MessageField(name = "tp", client = false)
        public Integer type; // 1:pvp 2:spypassive 3:spyActive

    }

}
