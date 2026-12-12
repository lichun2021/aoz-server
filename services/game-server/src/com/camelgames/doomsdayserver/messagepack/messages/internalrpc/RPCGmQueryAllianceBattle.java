package com.camelgames.doomsdayserver.messagepack.messages.internalrpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCGmQueryAllianceBattle {

    @MessageAction(action = RPCAction.gmQueryAllianceBattle, internal = true)
    public static class Request extends RequestMessage {
        @MessageField(name = "allianceId")
        public long allianceId;
    }

    @MessageAction(action = RPCAction.gmQueryAllianceBattle, internal = true)
    public static class Response extends ResponseMessage {
        @MessageField(name = "resultList")
        public List<String> resultList = Lists.newArrayList();
    }
}


