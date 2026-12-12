package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCUpdateUserInfoExt {

    @MessageAction(action = RPCAction.updateUserInfoExt)
    public static class Request extends RequestMessage {
        @MessageField(name = "signature")
        public String signature;
    }
    
    @MessageAction(action = RPCAction.updateUserInfoExt)
    public static class Response extends ResponseMessage {
        @MessageField(name = "st")
        public Boolean status; // true:没问题，可更新 false:被拦截，需进一步人工审核
    }
}
