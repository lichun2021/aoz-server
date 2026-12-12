package com.camelgames.doomsdayserver.messagepack.messages.internalrpc;

import com.camelgames.doomsdayserver.messagepack.messages.ForwardableRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCGSGetUserBindDevice {
    @MessageAction(action = RPCAction.gsGetUserBindDevice)
    public static class Request extends ForwardableRequestMessage {
        @MessageField(name = "uid")
        public long userId;
    }

    
    @MessageAction(action = RPCAction.gsGetUserBindDevice)
    public static class Response extends ResponseMessage {
        @MessageField(name = "reg_device")
        public String registerDevice;
        
        @MessageField(name = "bind_device")
        public String bindDevice;
        
    }


}
