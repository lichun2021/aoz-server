package com.camelgames.messages.internalrpc;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

//邮件中心服务器发送给游戏服，玩家绑定邮件校验成功
public class RPCEmailBindReceiveVerify {
    @MessageAction(action = RPCAction.receiveEmailBindVerify)
    public static class Request extends BaseRequestMessage {
        @MessageField(name = "uid")
        public Long uid;
 
    }

    @MessageAction(action = RPCAction.receiveEmailBindVerify)
    public static class Response extends BaseResponseMessage {
        @MessageField(name = "status")
        public Boolean status;     
    }
}
