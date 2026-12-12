package com.camelgames.iconserver.messagepack.messages.internalrpc;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.internalrpc.BaseRequestMessage;
import com.camelgames.messages.internalrpc.BaseResponseMessage;
import com.camelgames.rpc.RPCAction;

public class RPCGmSyncFlag {

    @MessageAction(action = RPCAction.gmSyncFlag)
    public static class Request extends BaseRequestMessage {
        @MessageField(name = "icon_list")
        public String iconList;
    }

    @MessageAction(action = RPCAction.gmSyncFlag)
    public static class Response extends BaseResponseMessage {

    }

}
