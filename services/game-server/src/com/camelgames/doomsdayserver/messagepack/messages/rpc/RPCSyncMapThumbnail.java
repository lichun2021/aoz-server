package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ForwardableRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMapData;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

import java.util.List;

public class RPCSyncMapThumbnail {
    @MessageAction(action = RPCAction.syncMapThumbnail)
    public static class Request extends ForwardableRequestMessage {
        @MessageField(name = "x")
        public Integer x;
        @MessageField(name = "y")
        public Integer y;
        @MessageField(name = "vi")
        public List<Integer> viewIndexes;
        @MessageField(name = "r_uid", client = false)
        public Long reqUserId;

    }

    @MessageAction(action = RPCAction.syncMapThumbnail)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "mapData")
        public ViewMapData mapData;
    }
}
