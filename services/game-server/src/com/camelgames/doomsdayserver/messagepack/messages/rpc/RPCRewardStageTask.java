package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCRewardStageTask {

    @MessageAction(action = RPCAction.rewardStageTask)
    public static class Request extends RequestMessage {

        @MessageField(name = "gid")
        public Integer groupId;

        @MessageField(name = "tid")
        public Integer taskId; // 0:全部领取 >0:领取单个任务

    }

    @MessageAction(action = RPCAction.rewardStageTask)
    public static class Response extends ResponseMessage {

        @MessageField(name = "r")
        public List<Reward> rewards = Lists.newArrayList();

    }

}
