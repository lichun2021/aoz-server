package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.rpc.RPCAction;

public class RPCAllianceBossStartNext {

    @MessageAction(action = RPCAction.allianceBossStartNext, comments = "三秒钟后开启下一轮")
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.allianceBossStartNext, comments = "三秒钟后开启下一轮")
    public static class Response extends ResponseMessage {
        
    }

}
