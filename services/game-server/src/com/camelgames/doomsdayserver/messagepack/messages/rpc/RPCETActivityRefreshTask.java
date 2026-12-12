package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewEmergencyTrainingTask;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

import java.util.List;

public class RPCETActivityRefreshTask {

    @MessageAction(action = RPCAction.etActivityRefreshTask)
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.etActivityRefreshTask)
    public static class Response extends ResponseMessage {
        @MessageField(name = "v_et_t")
        public List<ViewEmergencyTrainingTask> viewEmergencyTrainingTasks;
        @MessageField(name = "r_c")
        public Integer refreshCost;
//        @MessageField(name = "t_r_c", comments = "今日可领取任务数量")
//        public Integer taskRemainingCount;
//        @MessageField(name = "t_c_b", comments = "今日可购买任务数量")
//        public Integer taskCanBuyCount;
        @MessageField(name = "r_count", comments = "已刷新次数")
        public Integer refreshCount;
    }
}
