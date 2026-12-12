package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewDrawItem;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCTakeLuckyDraw {

    @MessageAction(action = RPCAction.takeLuckyDraw)
    public static class Request extends RequestMessage {
        @MessageField(name = "pos")
        public Integer pos;
    }

    @MessageAction(action = RPCAction.takeLuckyDraw)
    public static class Response extends ResponseMessage {
        @MessageField(name = "draw_type")
        public Integer drawType;

        @MessageField(name = "luck_item")
        public ViewDrawItem luckyItem;

        @MessageField(name = "reward")
        public Reward reward;

        @MessageField(name = "div_cost")
        public Integer divineCost;

        @MessageField(name = "divine")
        public List<ViewDrawItem> divine;

        @MessageField(name = "divine_take")
        public List<ViewDrawItem> divineTake;

    }

}
