package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.emergency.ViewEmergencyNode;
import com.camelgames.doomsdayserver.messagepack.messages.view.emergency.ViewEmergencyShop;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

import java.util.List;

public class RPCETEnterMap {
    @MessageAction(action = RPCAction.etEnterMap)
    public static class Request extends RequestMessage {
        @MessageField(name = "s")
        public int stageId;
    }

    @MessageAction(action = RPCAction.etEnterMap)
    public static class Response extends ResponseMessage {

        @MessageField(name = "ln")
        public int lastNodeId;

        @MessageField(name = "ls")
        public int lastStageId;

        @MessageField(name = "shop")
        public List<ViewEmergencyShop> shops;

        @MessageField(name = "ns")
        public List<ViewEmergencyNode> nodes = Lists.newArrayList();
    }
}
