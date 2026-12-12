package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCGetLabaRewardLog {

    @MessageAction(action = RPCAction.getLabaRewardLog)
    public static class Request extends RequestMessage {

        @MessageField(name = "act_id")
        public long activityId;

    }

    @MessageAction(action = RPCAction.getLabaRewardLog)
    public static class Response extends ResponseMessage {

        @MessageField(name = "l")
        public List<Integer> list = Lists.newArrayList(); // 四元组:time, gid, level, count

    }

}
