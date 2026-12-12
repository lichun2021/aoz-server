package com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMapData;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

import java.util.List;

public class RPCRWSyncMapThumbnail {
    @MessageAction(action = RPCAction.rwSyncMapThumbnail, internal = true)
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "vi")
        public List<Integer> viewIndexes;

        public boolean isLog() {
            return false;
        }
    }

    @MessageAction(action = RPCAction.rwSyncMapThumbnail, internal = true)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "inr", client = false)
        public RPCRWSyncMapThumbnail.Request innerReq;
        @MessageField(name = "mapData")
        public ViewMapData mapData;
    }
}