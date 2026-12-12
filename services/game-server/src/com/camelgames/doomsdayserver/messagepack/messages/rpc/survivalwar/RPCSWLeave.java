package com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSWLeave {

    @MessageAction(action = RPCAction.swLeave, comments = "地格-离开战场")
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "warId", client = false, comments = "跑马warId")
        public Long warId;
    }

    @MessageAction(action = RPCAction.swLeave)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "inr", client = false)
        public RPCSWLeave.Request innerReq;
    }

}
