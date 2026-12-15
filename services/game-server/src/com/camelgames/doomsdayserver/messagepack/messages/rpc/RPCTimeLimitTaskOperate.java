package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

/**
 * AOZ 1.3.885 Official TimeLimitTaskOperate RPC (Action 810100).
 * Client sends {t_t = taskType, t_i = taskId, op = operate, action = 810100}.
 * Updated tasks are pushed via CommonResponse.update.t_i_g_t.
 */
public class RPCTimeLimitTaskOperate {

    @MessageAction(action = RPCAction.timeLimitTaskOperate)
    public static class Request extends RequestMessage {
        @MessageField(name = "t_t")
        public Integer taskType;

        @MessageField(name = "t_i")
        public Integer taskId;

        @MessageField(name = "op")
        public Integer operate; // 1=advance subtask, 2=claim group/task reward, 3=reset/restart timer
    }

    @MessageAction(action = RPCAction.timeLimitTaskOperate)
    public static class Response extends ResponseMessage {
    }
}
