package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewUraniumWishCardDailyTask;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewUraniumWishCardTask;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

import java.util.List;

public class RPCUraniumWishCardQueryTask {
    @MessageAction(action = RPCAction.uwCardQueryTask)
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.uwCardQueryTask)
    public static class Response extends ResponseMessage {
        @MessageField(name = "c")
        public Integer count;
        @MessageField(name = "c_u")
        public Integer countUsed;
        @MessageField(name = "show_tid")
        public List<Integer> showTaskIdList;
        @MessageField(name = "v_d_task")
        public List<ViewUraniumWishCardDailyTask> viewDailyTask;
        @MessageField(name = "v_task")
        public List<ViewUraniumWishCardTask> viewTasks;
    }
}
