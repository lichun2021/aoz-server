package com.camelgames.doomsdayserver.messagepack.messages.rpc.spacewar;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSTWarRevengeEnemy {

    @MessageAction(action = RPCAction.STWarRevengeEnemy)
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "r_s")
        public Integer revengeServerId;

        @MessageField(name = "l_k", client = false)
        public boolean lastKing;

        @MessageField(name = "d", client = false)
        public boolean revengeStatus;
    }

    @MessageAction(action = RPCAction.STWarRevengeEnemy)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "inr", client = false)
        public RPCSTWarRevengeEnemy.Request innerReq;
    }

}
