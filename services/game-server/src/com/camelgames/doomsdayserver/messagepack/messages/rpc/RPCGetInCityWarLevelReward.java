package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

import java.util.List;

public class RPCGetInCityWarLevelReward {
    @MessageAction(action = RPCAction.getInCityWarLevelReward)
    public static class Request extends RequestMessage {
        @MessageField(name="level")
        public int level;
    }

    @MessageAction(action = RPCAction.getInCityWarLevelReward)
    public static class Response extends ResponseMessage {
        @MessageField(name="r")
        public List<Reward> rewards;
    }
}
