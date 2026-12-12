package com.camelgames.doomsdayserver.messagepack.messages.internalrpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliance;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCGMQueryAllianceInfos {

        @MessageAction(action = RPCAction.gmQueryAlliance, internal = true)
        public static class Request extends RequestMessage {
            @MessageField(name = "id")
            public List<Long> ids = Lists.newArrayList();
            @MessageField(name = "name")
            public List<String> names = Lists.newArrayList();
        }

        @MessageAction(action = RPCAction.gmQueryAlliance, internal = true)
        public static class Response extends ResponseMessage {
            @MessageField(name = "alliances")
            public List<ViewAlliance> alliances = Lists.newArrayList();
        }

    }

