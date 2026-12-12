package com.camelgames.messages.internalrpc;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCNppaCheckUserBindIDCard {

    @MessageAction(action = RPCAction.nppaCheckUserIdCard)
    public static class Request extends BaseRequestMessage {
        @MessageField(name = "uid")
        public long userId;
        @MessageField(name = "name")
        public String name;
        
        @MessageField(name = "num")
        public String cardNumber;
    }

    @MessageAction(action = RPCAction.nppaCheckUserIdCard)
    public static class Response extends BaseResponseMessage {
        @MessageField(name = "status")
        public Integer status;
    }

}
