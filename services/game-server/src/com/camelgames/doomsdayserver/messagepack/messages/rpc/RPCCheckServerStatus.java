package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCCheckServerStatus {
    @MessageAction(action = RPCAction.checkServerStatus, comments = "用于客户端/服务器检查游戏服务器的状态")
    public static class Request extends RequestMessage {
        @MessageField(name = "a_id", comments = "玩家的account id")
        public long accountId;

        @MessageField(name = "s_url", comments = "玩家访问的url地址名称")
        public String serverUrl;

        @MessageField(name = "c_time", comments = "客户端向服务器发送消息的时间戳，用来评估客户端到服务器的延迟，单位是毫秒")
        public long checkTime;

    }

    @MessageAction(action = RPCAction.checkServerStatus)
    public static class Response extends ResponseMessage {
        @MessageField(name = "success")
        public boolean statusOK;
        @MessageField(name = "gsid", comments = "返回的服务器id")
        public Integer gameServerId;
    }
}
