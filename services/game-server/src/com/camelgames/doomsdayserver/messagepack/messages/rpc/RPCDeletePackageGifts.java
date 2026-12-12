package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
public class RPCDeletePackageGifts {

    @MessageAction(action = RPCAction.deletePackageGifts)
    public static class Request extends RequestMessage {
        @MessageField(name = "gifts")
        public List<Long> gifts;
    }

    @MessageAction(action = RPCAction.deletePackageGifts)
    public static class Response extends ResponseMessage {
        @MessageField(name = "success")
        public boolean success;
    }

}
