package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ForwardableRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewCrossUserEffect;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

import java.util.List;

public class RPCSyncBuffBuilding {
    @MessageAction(action = RPCAction.syncBuffBuilding)
    public static class Request extends ForwardableRequestMessage {
        @MessageField(name = "t", comments = "活动type")
        public int type;
        @MessageField(name = "id")
        public long warId;
    }

    @MessageAction(action = RPCAction.syncBuffBuilding)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "c_u_eff")
        public List<ViewCrossUserEffect> viewCrossUserEffects;
    }
}