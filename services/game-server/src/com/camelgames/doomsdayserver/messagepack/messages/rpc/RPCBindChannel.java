package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCAction;

public class RPCBindChannel {

    @MessageAction(action = RPCAction.bindChannel)
    public static class Request extends RequestMessage {
        @MessageField(name = "ch")
        public String channel;
        @MessageField(name = "ch_uid")
        public String channelUId;
        @MessageField(name = "ch_tk")
        public String channelToken;
        
        @MessageField(name = "v_code")
        public String verificationCode;
    }

    @MessageAction(action = RPCAction.bindChannel)
    public static class Response extends ResponseMessage {
        @MessageField(name = "user")
        public ViewUserSimple user;
    }
}
