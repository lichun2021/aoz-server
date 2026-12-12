package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewEmergencyTrainingTask;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

import java.util.List;

public class RPCETActivityQueryTaskInfo {

    @MessageAction(action = RPCAction.etActivityQueryTaskInfo)
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.etActivityQueryTaskInfo)
    public static class Response extends ResponseMessage {
        @MessageField(name = "v_et_t")
        public List<ViewEmergencyTrainingTask> viewEmergencyTrainingTasks;
        @MessageField(name = "r_c")
        public Integer refreshCost;
        @MessageField(name = "r_t", comments = "刷新倒计时, 秒")
        public Integer refreshTime;
        @MessageField(name = "t_r_c", comments = "今日可领取任务数量")
        public Integer taskRemainingCount;
        @MessageField(name = "m_c_b", comments = "最大可购买任务数量")
        public Integer taskCanBuyMaxCount;
        @MessageField(name = "t_c_b", comments = "今日可购买任务数量")
        public Integer taskCanBuyCount;
        @MessageField(name = "c", comments = "购买任务数量的消耗")
        public Integer cost;
        @MessageField(name = "free_r_max_t", comments = "免费刷新次数上限")
        public Integer freeRefreshMaxTimes;
        @MessageField(name = "r_count", comments = "已刷新次数")
        public Integer refreshCount;
    }
}
