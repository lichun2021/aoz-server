package com.camelgames.messages.internalrpc;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCIdCardVNBindToIdSvr {
    @MessageAction(action = RPCAction.idCardVNBindToIdSvr)
    public static class Request extends BaseRequestMessage {
        @MessageField(name = "uid", required = true)
        public long userId;
        @MessageField(name = "name", required = true)
        public String name;
        @MessageField(name = "cid", required = true)
        public String cid;
        @MessageField(name = "appid")
        public String appid;
        @MessageField(name = "appname")
        public String appname;
        @MessageField(name = "birthday")
        public String birthday;
        @MessageField(name = "sex")
        public String sex;
        @MessageField(name = "phone")
        public String phone;
        @MessageField(name = "issuingTime")
        public String issuingTime;
        @MessageField(name = "issuingArea")
        public String issuingArea;
        @MessageField(name = "email")
        public String email;
        @MessageField(name = "address")
        public String address;
    }

    @MessageAction(action = RPCAction.idCardVNBindToIdSvr)
    public static class Response extends BaseResponseMessage {
        @MessageField(name = "msg")
        public boolean succ;
    }
}
