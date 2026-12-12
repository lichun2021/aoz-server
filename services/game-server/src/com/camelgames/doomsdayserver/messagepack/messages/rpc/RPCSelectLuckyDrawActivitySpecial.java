package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewDrawItem;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSelectLuckyDrawActivitySpecial {

    @MessageAction(action = RPCAction.selectLuckyDrawActivitySpecial)
    public static class Request extends RequestMessage {
        @MessageField(name = "p_id", comments = "大奖奖池的id")
        public Integer poolId;
        @MessageField(name = "ind")
        public Integer index; //大奖可选列表奖励的下标        
    }

    @MessageAction(action = RPCAction.selectLuckyDrawActivitySpecial)
    public static class Response extends ResponseMessage {
        @MessageField(name = "items")
        public List<ViewDrawItem> drawItems;

        @MessageField(name = "cost")
        public Reward cost; //当前步骤的消耗
    }

}
