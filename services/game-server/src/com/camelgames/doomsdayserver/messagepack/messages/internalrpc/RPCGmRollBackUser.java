package com.camelgames.doomsdayserver.messagepack.messages.internalrpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;
public class RPCGmRollBackUser {
        @MessageAction(action = RPCAction.gmRollBack, internal = true)
        public static class Request extends RequestMessage {
            @MessageField(name = "ids")
            public List<Long> userIds = Lists.newArrayList();
            @MessageField(name = "time")
           public long time;
        }

        @MessageAction(action = RPCAction.gmRollBack, internal = true)
        public static class Response extends ResponseMessage {
            @MessageField(name = "users")
            public List<Long> users = Lists.newArrayList();
        }
    }

