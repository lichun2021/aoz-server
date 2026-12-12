package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCOperateZombiePet {
    @MessageAction(action = RPCAction.operateZombiePet)
    public static class Request extends RequestMessage {
        @MessageField(name = "gid", required = true)
        public Integer gid;
    }
}
