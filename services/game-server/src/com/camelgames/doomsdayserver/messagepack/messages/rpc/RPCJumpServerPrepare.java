package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.ForwardableRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCJumpServerPrepare {
    @MessageAction(action = RPCAction.jumpServerPrepare)
    public static class Request extends ForwardableRequestMessage {
    }
    
    @MessageAction(action = RPCAction.jumpServerPrepare)
    public static class Response extends ResponseMessage{
        @MessageField(name = "w_s")
        public int worldStage;
        @MessageField(name = "all_p_x")
        public int alliancePosX;
        @MessageField(name = "all_p_y")
        public int alliancePosY;
    }
}
