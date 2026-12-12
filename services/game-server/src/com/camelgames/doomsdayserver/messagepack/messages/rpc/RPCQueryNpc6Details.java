package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCQueryNpc6Details {

    @MessageAction(action = RPCAction.queryNpc6Deatils)
    public static class Request extends RequestMessage {
        @MessageField(name = "g")
        public Integer gid;
        @MessageField(name = "l")
        public Integer level;
    }

    @MessageAction(action = RPCAction.queryNpc6Deatils)
    public static class Response extends ResponseMessage {
        @MessageField(name = "l")
        public List<Integer> soliders = Lists.newArrayList();
    }

}
