package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCAction;

public class RPCUnBindChannel {
    @MessageAction(action = RPCAction.unbinkChannel)
    public static class Request extends RequestMessage {
        @MessageField(name = "ch")
        public String channelName;

        @MessageField(name = "v_code") 
        public String verificationCode; //主要是给手机绑定用的
    }

    @MessageAction(action = RPCAction.unbinkChannel)
    public static class Response extends ResponseMessage {
        @MessageField(name = "user")
        public ViewUserSimple user;
    }
}
