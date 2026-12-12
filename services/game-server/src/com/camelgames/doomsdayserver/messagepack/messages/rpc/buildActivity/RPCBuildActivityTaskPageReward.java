package com.camelgames.doomsdayserver.messagepack.messages.rpc.buildActivity;

import com.camelgames.doomsdayserver.buildActivity.view.ViewBuildActivityTaskPage;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCBuildActivityTaskPageReward {
    @MessageAction(action = RPCAction.buildActivityTaskPageReward)
    public static class Request extends RequestMessage {
        @MessageField(name = "p")
        public int page;
    }

    @MessageAction(action = RPCAction.buildActivityTaskPageReward)
    public static class Response extends ResponseMessage {
        @MessageField(name = "p")
        public ViewBuildActivityTaskPage page;
    }
}
