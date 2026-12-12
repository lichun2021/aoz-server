package com.camelgames.doomsdayserver.messagepack.messages.rpc.spacewar;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.rpc.RPCAction;

public class RPCSTWarFinish {

    @MessageAction(action = RPCAction.STWarFinish, internal = true)
    public static class Request extends CrossRequestMessage {

    }

}
