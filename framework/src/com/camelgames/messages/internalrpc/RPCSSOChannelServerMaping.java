package com.camelgames.messages.internalrpc;

import java.util.List;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewChannelServerMapping;
import com.camelgames.rpc.RPCAction;

public class RPCSSOChannelServerMaping {
    @MessageAction(action = RPCAction.ssoChannelServerMaping)
    public static class Request extends BaseRequestMessage {
        @MessageField(name = "channels")
        public String channels;
        @MessageField(name = "versions")
        public String versions;
     }

    @MessageAction(action = RPCAction.ssoChannelServerMaping)
    public static class Response extends BaseResponseMessage {     
        @MessageField(name = "maping")
        public List<ViewChannelServerMapping> maping;
            
    }
}
