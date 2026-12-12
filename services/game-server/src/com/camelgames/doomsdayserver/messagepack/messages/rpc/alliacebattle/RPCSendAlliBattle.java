package com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSendAlliBattle {
    @MessageAction(action = RPCAction.sendAlliBattle)
    public static class Request extends AlliBattleRequestMessage {
        @MessageField(name = "soldiers")
        public List<Integer> soldiers;

        @MessageField(name = "fighter_id")
        public Long fighterId;

        @MessageField(name = "fighter_num", client = false)
        public Integer fighterNumber;

        @MessageField(name = "troop_limit", client = false)
        public Integer troopSoliderLimit;
    }

    @MessageAction(action = RPCAction.sendAlliBattle)
    public static class Response extends AlliBattleResponseMessage {
        @MessageField(name = "inner_req", client = false)
        public RPCSendAlliBattle.Request innerReq;
    }

}
