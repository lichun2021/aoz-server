package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMainCityBP;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

import java.util.List;

public class RPCQueryMainCityBP {
    @MessageAction(action = RPCAction.queryMainCityBP)
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.queryMainCityBP)
    public static class Response extends ResponseMessage {
        @MessageField(name = "v")
        public List<ViewMainCityBP> view;
        @MessageField(name = "p")
        public boolean paid;
        @MessageField(name = "r")
        public List<Reward> showRewards;
    }
}
