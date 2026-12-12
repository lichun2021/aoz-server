package com.camelgames.messages.internalrpc;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

//游戏服发给邮件服务器的请求，发送解绑邮件
public class RPCEmailUnbindSendVerify {
    @MessageAction(action = RPCAction.sendEmailUnbindVerify)
    public static class Request extends BaseRequestMessage {
        @MessageField(name = "uid")
        public Long uid;
        @MessageField(name = "email")
        public String email;
    }

    @MessageAction(action = RPCAction.sendEmailUnbindVerify)
    public static class Response extends BaseResponseMessage {
       
    }
}
