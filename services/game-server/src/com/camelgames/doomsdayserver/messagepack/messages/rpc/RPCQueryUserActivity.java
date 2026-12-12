package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.activity.UserActivityMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCQueryUserActivity {

    @MessageAction(action = RPCAction.queryUserActivity)
    public static class Request extends RequestMessage {
        @MessageField(name = "act_id")
        public Integer activityId;
        
        @MessageField(name = "sub_id")
        public Integer subActivityId;
    }

    @MessageAction(action = RPCAction.queryUserActivity)
    public static class Response extends ResponseMessage {
        @MessageField(name = "u_act")
        public UserActivityMessage userActivity;

        @MessageField(name = "r", comments = "当前阶段排名，取前100")
        public List<ViewUserSimple> ranks = Lists.newArrayList();

    }

}
