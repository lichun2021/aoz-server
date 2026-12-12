package com.camelgames.messages.internalrpc;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

//游戏服务器发送给邮件服务器的命令，发送绑定校验邮件
public class RPCEMailBindSendVerify {
    @MessageAction(action = RPCAction.sendEmailBindVerify)
    public static class Request extends BaseRequestMessage {
        @MessageField(name = "uid")
        public Long uid;
        @MessageField(name = "email")
        public String email;//是否是新购买检查        
    }

    @MessageAction(action = RPCAction.sendEmailBindVerify)
    public static class Response extends BaseResponseMessage {
       
    }
}