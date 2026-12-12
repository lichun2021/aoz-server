package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewUraniumWishCardDailyTask;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

import java.util.List;

public class RPCUraniumWishCardMakeWish {
    @MessageAction(action = RPCAction.uwCardMakeWish)
    public static class Request extends RequestMessage {
        @MessageField(name = "t", comments = "1:免费 2:每日 3:任务")
        public int type;
        @MessageField(name = "d", comments = "第n天")
        public int day;
    }
    
    @MessageAction(action = RPCAction.uwCardMakeWish)
    public static class Response extends ResponseMessage {
        @MessageField(name = "r")
        public List<Reward> reward;
        @MessageField(name = "v_d_task")
        public List<ViewUraniumWishCardDailyTask> viewDailyTask;
        @MessageField(name = "b_c")
        public List<MessageBase> broadcasts;
        @MessageField(name = "s")
        public boolean share;
        @MessageField(name = "c")
        public int count;
    }
}