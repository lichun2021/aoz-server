package com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar;

import com.camelgames.messages.MessageAction;
import com.camelgames.rpc.RPCAction;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;

public class RPCLWQueryHistory {

    @MessageAction(action = RPCAction.lwQueryHistory, comments = "蛮荒-查询历史记录")
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.lwQueryHistory)
    public static class Response extends ResponseMessage {

    }

}
