package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.activity.UserPromoteTaskActivityMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCQueryUserPromoteTaskActivity {

    @MessageAction(action = RPCAction.queryUserPromoteTask)
    public static class Request extends RequestMessage {
        @MessageField(name = "act_id")
        public long activityId;
    }

    @MessageAction(action = RPCAction.queryUserPromoteTask)
    public static class Response extends ResponseMessage {
        @MessageField(name = "act")
        public UserPromoteTaskActivityMessage activityData;

    }

}
