package com.camelgames.doomsdayserver.sso.messagepack.messages.rpc;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.internalrpc.BaseRequestMessage;
import com.camelgames.messages.internalrpc.BaseResponseMessage;
import com.camelgames.rpc.RPCAction;

public class RPCSSOGetUserInfoBase {
    @MessageAction(action = RPCAction.ssoGetUserBase)
    public static class Request extends BaseRequestMessage {
        @MessageField(name = "uid")
        public String userId;
     
    }

    @MessageAction(action = RPCAction.ssoGetUserBase)
    public static class Response extends BaseResponseMessage {
        @MessageField(name = "uid")
        public String userId;
        @MessageField(name = "name")
        public String name;
        @MessageField(name = "server")
        public String serverId;
        @MessageField(name = "country_code")
        public String countryCode;
        @MessageField(name = "channel")
        public String channel;
        @MessageField(name = "language")
        public String language;
        @MessageField(name = "server_url")
        public String serverUrl;
        @MessageField(name = "i_server_url")
        public String internalServerUrl;
        @MessageField(name = "status")
        public int status;
        @MessageField(name = "sys_icon")
        public long systemIcon; // 系统默认Icon
        @MessageField(name = "cus_icon")
        public long customIcon;// 自定义Icon
        @MessageField(name = "down_icon")
        public String downloadIconHttpUrl;
        @MessageField(name = "city_lvl")
        public int cityLevel; // 等级+1后返回
        @MessageField(name = "server_type")
        public int serverType;
        @MessageField(name = "register_country")
        public String registerCountry;
       }
}
