package com.camelgames.doomsdayserver.messagepack.messages.rpc.spacewar;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSTWarUpdateEnemy {

    @MessageAction(action = RPCAction.STWarUpdateEnemy, internal = false)
    public static class Request extends CrossRequestMessage {

        @MessageField(name = "l_s")
        public Integer loseServerId;

        @MessageField(name = "w_s")
        public Integer winServerId;

    }

    @MessageAction(action = RPCAction.STWarUpdateEnemy, internal = false)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "inr", client = false)
        public RPCSTWarUpdateEnemy.Request innerReq;
    }

}
