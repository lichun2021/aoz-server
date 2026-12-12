package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewDrawItem;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCTakeDivineDraw {

    @MessageAction(action = RPCAction.takeDivineDraw)
    public static class Request extends RequestMessage {
        @MessageField(name = "pos")
        public Integer pos;
    }

    @MessageAction(action = RPCAction.takeDivineDraw)
    public static class Response extends ResponseMessage {
        @MessageField(name = "draw_type")
        public Integer drawType;

        @MessageField(name = "divine_item")
        public ViewDrawItem divineItem;

        @MessageField(name = "reward")
        public Reward reward;

        @MessageField(name = "div_cost")
        public Integer divineCost;
    }

}
