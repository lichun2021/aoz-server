package com.camelgames.doomsdayserver.messagepack.messages.internalrpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCCheckCode {

    @MessageAction(action = RPCAction.check_code, internal = true)
    public static class Request extends RequestMessage {
        @MessageField(name = "code")
        public String code;
        @MessageField(name = "id")
        public Long userId;
        @MessageField(name = "server_id")
        public Integer serverId;
        @MessageField(name = "level")
        public Integer level;
        @MessageField(name = "create_time")
        public Integer createTime;
        @MessageField(name = "channel")
        public String channel;
    }

    @MessageAction(action = RPCAction.check_code, internal = true)
    public static class Response extends ResponseMessage {
        @MessageField(name = "code_type")
        public Integer codeType;
        @MessageField(name = "serise")
        public Integer serise;
        @MessageField(name = "rewards")
        public String rewards;
    }

}
