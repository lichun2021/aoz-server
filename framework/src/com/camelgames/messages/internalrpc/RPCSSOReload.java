package com.camelgames.messages.internalrpc;

import com.camelgames.messages.MessageAction;
import com.camelgames.rpc.RPCAction;

public class RPCSSOReload {
    @MessageAction(action = RPCAction.ssoReload)
    public static class Request extends BaseRequestMessage {
    }

}
