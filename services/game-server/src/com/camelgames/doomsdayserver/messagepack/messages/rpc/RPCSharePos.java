package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSharePos {

    @MessageAction(action = RPCAction.sharePos)
    public static class Request extends RequestMessage {
        @MessageField(name = "desc")
        public String desc;
        @MessageField(name = "x")
        public Integer x;
        @MessageField(name = "y")
        public Integer y;
        @MessageField(name = "g")
        public Integer gid;
        @MessageField(name = "s")
        public Integer serverId;
    }

}
