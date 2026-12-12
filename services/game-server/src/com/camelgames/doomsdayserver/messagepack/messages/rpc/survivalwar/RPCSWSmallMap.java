package com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.survivalwar.ViewSWMapData;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSWSmallMap {
    @MessageAction(action = RPCAction.swSmallMap, comments = "小地图")
    public static class Request extends CrossRequestMessage {
    }

    @MessageAction(action = RPCAction.swSmallMap)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "mapData")
        public ViewSWMapData mapData;

        @MessageField(name = "inr", client = false)
        public RPCSWSmallMap.Request innerReq;
    }
}
