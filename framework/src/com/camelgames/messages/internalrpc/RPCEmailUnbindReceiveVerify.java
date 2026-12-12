package com.camelgames.messages.internalrpc;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

//邮件中心服发给游戏服，解绑成功
public class RPCEmailUnbindReceiveVerify {
    @MessageAction(action = RPCAction.receiveEmailUnbindVerify)
    public static class Request extends BaseRequestMessage {
        @MessageField(name = "uid")
        public Long uid;

    }

    @MessageAction(action = RPCAction.receiveEmailUnbindVerify)
    public static class Response extends BaseResponseMessage {
        @MessageField(name = "status")
        public Boolean status;       
    }
}
