package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewEmergencyTrainingTask;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

import java.util.List;

public class RPCETActivityDrawTaskReward {

    @MessageAction(action = RPCAction.etActivityDrawTaskReward)
    public static class Request extends RequestMessage {
        @MessageField(name = "t_id")
        public Integer taskId;
    }

    @MessageAction(action = RPCAction.etActivityDrawTaskReward)
    public static class Response extends ResponseMessage {
        @MessageField(name = "r")
        public List<Reward> rewards;
        @MessageField(name = "v_et_t")
        public List<ViewEmergencyTrainingTask> viewEmergencyTrainingTasks;
        @MessageField(name = "b_g", comments = "buff分组")
        public List<Integer> buffGroups;
        @MessageField(name = "s", comments = "格式:gid,count")
        public List<Integer> rewardSoldiers;
        @MessageField(name = "items")
        public List<Reward> items;
    }
}
