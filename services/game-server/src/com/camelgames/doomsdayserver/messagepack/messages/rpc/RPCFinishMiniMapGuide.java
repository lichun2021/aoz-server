package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.rpc.RPCAction;

public class RPCFinishMiniMapGuide {
    @MessageAction(action = RPCAction.finishMiniMapGuide)
    public static class Request extends RequestMessage {
    }
}
