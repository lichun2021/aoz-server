package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewDrawItem;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCResetLuckyDraw {

    @MessageAction(action = RPCAction.resetLuckyDraw)
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.resetLuckyDraw)
    public static class Response extends ResponseMessage {

        @MessageField(name = "draw_type")
        public Integer drawType;

        @MessageField(name = "lucky_take")
        public List<ViewDrawItem> luckyTake;

        @MessageField(name = "divine")
        public List<ViewDrawItem> divine;

        @MessageField(name = "divine_take")
        public List<ViewDrawItem> divineTake;

        @MessageField(name = "div_cost")
        public Integer divineCost;

        @MessageField(name = "reset_cost")
        public Integer resetCost;

        @MessageField(name = "lrt")
        public Integer leftResetTimes;

    }

}
