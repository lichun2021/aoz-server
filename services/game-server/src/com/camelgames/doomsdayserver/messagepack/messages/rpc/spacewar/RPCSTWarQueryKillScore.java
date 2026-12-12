package com.camelgames.doomsdayserver.messagepack.messages.rpc.spacewar;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCSTWarQueryKillScore {

    @MessageAction(action = RPCAction.STWarQueryKillScore)
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.STWarQueryKillScore)
    public static class Response extends ResponseMessage {
        @MessageField(name = "l")
        public List<Integer> list = Lists.newArrayList();
    }

}
