package com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.survivalwar.ViewSWMapNode;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSWSpy {

    @MessageAction(action = RPCAction.swSpy, comments = "侦察")
    public static class Request extends CrossRequestMessage {

        @MessageField(name = "war_id",client = false)
        public long warId;

        @MessageField(name = "n", comments = "侦察位置标识")
        public long nodeId;

        @MessageField(name = "alliId", client = false, comments = "侦察联盟Id")
        public Long alliId;
    }

    @MessageAction(action = RPCAction.swSpy)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "inr", client = false)
        public RPCSWSpy.Request innerReq;
        
        @MessageField(name = "n_id")
        public Long nodeId;
        
        @MessageField(name = "node")
        public ViewSWMapNode node;
    }

}
