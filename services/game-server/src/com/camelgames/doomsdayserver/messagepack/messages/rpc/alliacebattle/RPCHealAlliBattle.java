package com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCHealAlliBattle {
    @MessageAction(action = RPCAction.healAlliBattle)
    public static class Request extends AlliBattleRequestMessage {
        @MessageField(name = "soldiers")
        public List<Integer> soldiers;
        @MessageField(name = "directComplete")
        public boolean directComplete = false;
        @MessageField(name = "useMojo")
        public boolean useMojo = false;

        @MessageField(name = "finish_time", client = false)
        public Integer finishTime;
    }

    @MessageAction(action = RPCAction.healAlliBattle)
    public static class Response extends AlliBattleResponseMessage {
        @MessageField(name = "soldiers")
        public List<Integer> soldiers;

        @MessageField(name = "inner_req", client = false)
        public RPCHealAlliBattle.Request innerReq;
        
        @MessageField(name = "rtsut")
        public Integer realmTaskSpeedUpTime;
    }

}
