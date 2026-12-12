package com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.survivalwar.ViewSWMapData;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSWSyncMapData {
    @MessageAction(action = RPCAction.swSyncMapData)
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "nid", required = true)
        public int nodeId;
        @MessageField(name = "rl", client = false)
        public Boolean relogin;
        @MessageField(name = "adt", client = false)
        public Boolean additive;
    }

    @MessageAction(action = RPCAction.swSyncMapData)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "mapData")
        public ViewSWMapData mapData;

        @MessageField(name = "inr", client = false)
        public RPCSWSyncMapData.Request innerReq;
    }

}
