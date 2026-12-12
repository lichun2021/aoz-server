package com.camelgames.doomsdayserver.messagepack.messages.internalrpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCGmClearEndlessScore {
    @MessageAction(action = RPCAction.gmClearEndlessScore, internal = true)
    public static class Request extends RequestMessage {
        @MessageField(name = "u_s",comments = "清理玩家的数据")
        public String userIds;
    }

}
