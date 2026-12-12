package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCTitanSkinExchange {
    @MessageAction(action = RPCAction.titanSkinExchange)
    public static class Request extends RequestMessage {
        @MessageField(name = "o_gid")
        public int oldGid;
        @MessageField(name = "t_gid")
        public int targetGid;
        @MessageField(name = "count")
        public int count;
    }
}
