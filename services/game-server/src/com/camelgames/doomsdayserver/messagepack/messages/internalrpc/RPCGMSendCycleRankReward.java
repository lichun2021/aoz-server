package com.camelgames.doomsdayserver.messagepack.messages.internalrpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCGMSendCycleRankReward {

    @MessageAction(action = RPCAction.gmSendCycleRankReward, internal = true)
    public static class Request extends RequestMessage {
        @MessageField(name = "is_group_reward")
        public boolean isGroupReward;
        @MessageField(name = "sub_task_type")
        public int subTaskType;
        @MessageField(name = "rank_ids")
        public String userIds;
        @MessageField(name = "user_id")
        public long userId;
        @MessageField(name = "rank")
        public int rank;
        @MessageField(name = "score")
        public int score;

    }

    @MessageAction(action = RPCAction.gmSendCycleRankReward, internal = true)
    public static class Response extends ResponseMessage {

    }
}
