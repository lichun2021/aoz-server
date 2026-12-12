package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.rpc.RPCAction;

public class RPCShowUserTerm {

    @MessageAction(action = RPCAction.showUserTerm)
    public static class Response extends ResponseMessage {

    }

}
