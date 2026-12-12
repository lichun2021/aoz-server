package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCTitanSkinStarUp {
    @MessageAction(action = RPCAction.titanSkinStarUp)
    public static class Request extends RequestMessage {
        @MessageField(name = "s_gid")
        public int skinGid;
    }
}
