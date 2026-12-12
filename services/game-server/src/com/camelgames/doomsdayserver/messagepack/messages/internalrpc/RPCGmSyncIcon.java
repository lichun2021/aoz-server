package com.camelgames.doomsdayserver.messagepack.messages.internalrpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCGmSyncIcon {

    @MessageAction(action = RPCAction.gmSyncIcon, internal = true)
    public static class Request extends RequestMessage {
        @MessageField(name = "icon_list")
        public String iconList;
    }

    @MessageAction(action = RPCAction.gmSyncIcon, internal = true)
    public static class Response extends ResponseMessage {

    }

}
