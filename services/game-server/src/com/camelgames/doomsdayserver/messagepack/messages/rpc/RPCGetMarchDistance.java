package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCGetMarchDistance {
    @MessageAction(action = RPCAction.getMarchDistance)
    public static class Request extends RequestMessage {
        @MessageField(name = "to_x", required = true)
        public int toX;
        @MessageField(name = "to_y", required = true)
        public int toY;
        @MessageField(name = "march_type", required = true)
        public int marchType;
    }

    @MessageAction(action = RPCAction.getMarchDistance)
    public static class Response extends ResponseMessage {
        @MessageField(name = "d")
        public double distance;

        @MessageField(name = "bd")
        public double blackDistance;
        @MessageField(name = "assist_count_remaining", comments = "剩余援助次数")
        public int assistanceCountRemaining;
        @MessageField(name = "assist_target_count_remaining", comments = "目标剩余被援助次数")
        public int assistanceTargetCountRemaining;
    }

}
