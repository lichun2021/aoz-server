package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCWorldStageChanged {
    @MessageAction(action = RPCAction.worldStageChanged)
    public static class Response extends ResponseMessage {
        @MessageField(name = "new_stage")
        public int newStage;
    }

}
