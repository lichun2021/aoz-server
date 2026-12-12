package com.camelgames.doomsdayserver.messagepack.messages.rpc.buildActivity;

import com.camelgames.doomsdayserver.buildActivity.view.ViewBuildActivityTaskItem;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCBuildActivityTaskReward {
    @MessageAction(action = RPCAction.buildActivityTaskReward)
    public static class Request extends RequestMessage {
        @MessageField(name = "id")
        public int taskId;
    }

    @MessageAction(action = RPCAction.buildActivityTaskReward)
    public static class Response extends ResponseMessage {
        @MessageField(name = "task")
        public ViewBuildActivityTaskItem task;
    }
}
