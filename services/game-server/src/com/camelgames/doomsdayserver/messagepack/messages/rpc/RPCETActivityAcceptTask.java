package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewEmergencyTrainingTask;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCETActivityAcceptTask {

    @MessageAction(action = RPCAction.etActivityAcceptTask)
    public static class Request extends RequestMessage {
        @MessageField(name = "t_id")
        public int taskId;
    }

    @MessageAction(action = RPCAction.etActivityAcceptTask)
    public static class Response extends ResponseMessage {
        @MessageField(name = "v_et_t")
        public ViewEmergencyTrainingTask viewEmergencyTrainingTask;
        @MessageField(name = "t_r_c", comments = "今日可领取任务的数量")
        public Integer taskRemainingCount;
    }
}
