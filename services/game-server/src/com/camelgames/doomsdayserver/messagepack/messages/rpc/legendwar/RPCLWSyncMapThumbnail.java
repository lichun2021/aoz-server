package com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMapData;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

import java.util.List;

public class RPCLWSyncMapThumbnail {
    @MessageAction(action = RPCAction.lwSyncMapThumbnail, internal = true)
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "vi")
        public List<Integer> viewIndexes;
        public boolean isLog() {
            return false;
        }
    }

    @MessageAction(action = RPCAction.lwSyncMapThumbnail, internal = true)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "inr", client = false)
        public RPCLWSyncMapThumbnail.Request innerReq;
        @MessageField(name = "mapData")
        public ViewMapData mapData;
    }
}
