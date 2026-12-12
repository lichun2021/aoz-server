package com.camelgames.doomsdayserver.messagepack.messages.rpc.race;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCAlliVsJoin {

    @MessageAction(action = RPCAction.alliVsJoin)
    public static class Request extends AlliBattleRequestMessage {
        @MessageField(name = "wid")
        public Long warId;
        @MessageField(name = "group")
        public Integer group;
        @MessageField(name = "aid", client = false)
        public Long allianceId;
        @MessageField(name = "sd")
        public List<Integer> soldiers;
        @MessageField(name = "techs", client = false)
        public List<Integer> techs;
    }

    @MessageAction(action = RPCAction.alliVsJoin)
    public static class Response extends AlliBattleResponseMessage {
        @MessageField(name = "ir", client = false)
        public RPCAlliVsJoin.Request innerReq;
        @MessageField(name = "s_t")
        public Boolean sendTroop;
    }

}
