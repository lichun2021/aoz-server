package com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLWTask;

public class RPCLWQueryTask {

    @MessageAction(action = RPCAction.lwQueryTask, comments = "蛮荒-查询任务")
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.lwQueryTask)
    public static class Response extends ResponseMessage {
        @MessageField(name = "tl")
        public Integer timeLeft;

        @MessageField(name = "t")
        public ViewLWTask task;
    }

}
