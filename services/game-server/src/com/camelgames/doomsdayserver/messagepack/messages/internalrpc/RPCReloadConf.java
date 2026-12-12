package com.camelgames.doomsdayserver.messagepack.messages.internalrpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.rpc.RPCAction;

public class RPCReloadConf {

    @MessageAction(action = RPCAction.reloadConf, internal = true)
    public static class Request extends RequestMessage {
    }
}
