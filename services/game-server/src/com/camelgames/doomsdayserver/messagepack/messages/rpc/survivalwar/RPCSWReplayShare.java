package com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSWReplayShare {
    @MessageAction(action = RPCAction.swReplayShare, comments = "录像分享")
    public static class Request extends RequestMessage {

        @MessageField(name = "world", comments = "true:世界 false:联盟")
        public Boolean world;

        @MessageField(name = "war_id")
        public Long warId;

    }
}
