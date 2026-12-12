package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewUraniumWishCardDailyTask;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewUraniumWishCardTask;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

import java.util.List;

public class RPCUraniumWishCardQueryInfo {
    @MessageAction(action = RPCAction.uwCardQueryInfo)
    public static class Request extends RequestMessage {
        
    }

    @MessageAction(action = RPCAction.uwCardQueryInfo)
    public static class Response extends ResponseMessage {
        @MessageField(name = "is_p")
        public Boolean isPaid;
        @MessageField(name = "b_c")
        public List<MessageBase> broadcasts;
        @MessageField(name = "day_len", comments = "配置 活动天数")
        public int dayLen;
        @MessageField(name = "d_wish_c", comments = "配置 每天许愿次数")
        public int dailyWishCount;
        @MessageField(name = "r_max_c", comments = "配置 最高可获得")
        public int rewardMaxCount = 0;
        @MessageField(name = "c", comments = "累计获得铀矿")
        public Integer count = 0;
        @MessageField(name = "show_tid", comments = "任务完成提醒")
        public List<Integer> showTaskIdList;
        @MessageField(name = "v_d_task")
        public List<ViewUraniumWishCardDailyTask> viewDailyTask;
        @MessageField(name = "v_task")
        public List<ViewUraniumWishCardTask> viewTasks;
    }
}
