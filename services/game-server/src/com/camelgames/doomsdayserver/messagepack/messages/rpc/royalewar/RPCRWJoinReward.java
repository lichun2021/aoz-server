package com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar;

import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCRWJoinReward {
    @MessageAction(action = RPCAction.rwJoinReward, internal = true)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "warId")
        public Long warId;
        @MessageField(name = "suid")
        public Long syncUserId;
    }
}
