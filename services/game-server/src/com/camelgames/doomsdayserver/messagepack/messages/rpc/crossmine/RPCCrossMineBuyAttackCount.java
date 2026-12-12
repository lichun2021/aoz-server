package com.camelgames.doomsdayserver.messagepack.messages.rpc.crossmine;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCCrossMineBuyAttackCount {
    @MessageAction(action = RPCAction.cmBuyAttackCount)
    public static class Request extends RequestMessage {
        @MessageField(name = "c") //消耗的钻石数，这个主要是用来做校验，避免客户端重复向服务器发请求
        public int cost;
    }

    @MessageAction(action = RPCAction.cmBuyAttackCount)
    public static class Response extends ResponseMessage {
    }
}
