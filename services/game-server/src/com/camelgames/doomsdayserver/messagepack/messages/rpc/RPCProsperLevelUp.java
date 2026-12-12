package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCProsperLevelUp {
    @MessageAction(action = RPCAction.prosperLevelUp)
    public static class Response extends ResponseMessage {
        @MessageField(name = "o_l")
        public int oldLevel;

        @MessageField(name = "n_l")
        public int newLevel;

    }

}
