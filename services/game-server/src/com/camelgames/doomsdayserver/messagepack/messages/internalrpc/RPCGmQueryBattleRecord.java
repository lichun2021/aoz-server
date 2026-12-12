package com.camelgames.doomsdayserver.messagepack.messages.internalrpc;

import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

public class RPCGmQueryBattleRecord {

    @MessageAction(action = RPCAction.gmQueryBattleRecord, internal = true)
    public static class Request extends RequestMessage {
        @MessageField(name = "id")
        public List<Long> battleIds = Lists.newArrayList();
    }

    @MessageAction(action = RPCAction.gmQueryBattleRecord, internal = true)
    public static class Response extends ResponseMessage {
        @MessageField(name = "reports")
        public Map<Long, String> reports = Maps.newHashMap();
    }

}
