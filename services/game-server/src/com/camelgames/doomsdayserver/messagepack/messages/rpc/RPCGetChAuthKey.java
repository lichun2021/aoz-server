package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCAction;

import java.util.List;

public class RPCGetChAuthKey {

    @MessageAction(action = RPCAction.getChAuthKey)
    public static class Request extends RequestMessage {
        @MessageField(name = "ch")
        public String channel;

        @MessageField(name = "ch_uid")
        public String channelUId;
        @MessageField(name = "ch_tk")
        public String channelToken;
        
        @MessageField(name = "v_code")
        public String verificationCode;
        
        @MessageField(name = "pkg")
        public String packageName;
        
        @Override
        public boolean isLog() {
            return true;
        }
    }

    @MessageAction(action = RPCAction.getChAuthKey)
    public static class Response extends ResponseMessage {
        @MessageField(name = "users")
        public List<ViewUserSimple> users;
    }

}
