package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.ForwardableRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCGetSimpleFarmInfo {
    @MessageAction(action = RPCAction.getSimpleFarmInfo)
    public static class Request extends ForwardableRequestMessage {
        @MessageField(name = "id", required = true)
        public long nodeId;

        @Override
        public boolean isLog() {
            return false;
        }
    }

    @MessageAction(action = RPCAction.getSimpleFarmInfo)
    public static class Response extends ResponseMessage {
        @MessageField(name = "l_c")
        public Integer leftCount;
        @MessageField(name = "r_t")
        public Integer recoverTime;
        @MessageField(name = "a_sp")
        public Integer addSpeed;
        @MessageField(name = "un")
        public String userName;
        @MessageField(name = "an")
        public String allianceShortName;
    }
}
