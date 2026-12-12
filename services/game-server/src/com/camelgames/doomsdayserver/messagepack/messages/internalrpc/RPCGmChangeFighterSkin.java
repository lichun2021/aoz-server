package com.camelgames.doomsdayserver.messagepack.messages.internalrpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCGmChangeFighterSkin {

    @MessageAction(action = RPCAction.gmChangeFighterSkin, internal = true)
    public static class Request extends RequestMessage {
        @MessageField(name = "user_id")
        public Long userId;

        @MessageField(name = "s_g")
        public Integer skinGid;

        @MessageField(name = "f_id")
        public Long fromFighterId;

        @MessageField(name = "t_id")
        public Long toFighterId;
    }

    @MessageAction(action = RPCAction.gmChangeFighterSkin, internal = true)
    public static class Response extends ResponseMessage {

    }
}
