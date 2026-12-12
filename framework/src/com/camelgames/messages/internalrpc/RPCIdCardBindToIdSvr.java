package com.camelgames.messages.internalrpc;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCIdCardBindToIdSvr {
    @MessageAction(action = RPCAction.idCardBindToIdSvr)
    public static class Request extends BaseRequestMessage {

        @MessageField(name = "uid")
        public long userId;

        @MessageField(name = "name")
        public String name;

        @MessageField(name = "num")
        public String cardNumber;

        @MessageField(name = "ldev")
        public String loginDeviceId;

        @MessageField(name = "bsid")
        public int bindServerId;

        @MessageField(name = "game")
        public String game;

    }

    @MessageAction(action = RPCAction.idCardBindToIdSvr)
    public static class Response extends BaseResponseMessage {
        @MessageField(name = "status")
        public Integer status;

        @MessageField(name = "pi")
        public String pi;
    }
}
