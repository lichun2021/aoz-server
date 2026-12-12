package com.camelgames.doomsdayserver.messagepack.messages.internalrpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCGmDeleteBuyResourcePreview {

    @MessageAction(action = RPCAction.gmDeleteBuyResourcePreview, internal = true)
    public static class Request extends RequestMessage {
        @MessageField(name = "uid")
        public Long userId;
        @MessageField(name = "buy")
        public Long buyRes; // 购买资源经过换算后得到的权重
    }

    @MessageAction(action = RPCAction.gmDeleteBuyResourcePreview, internal = true)
    public static class Response extends ResponseMessage {
        @MessageField(name = "result")
        public String result;
    }

}
