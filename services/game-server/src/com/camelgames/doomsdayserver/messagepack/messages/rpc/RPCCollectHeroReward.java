package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

import java.util.List;

public class RPCCollectHeroReward {

    @MessageAction(action = RPCAction.collectHeroReward)
    public static class Request extends RequestMessage {
        @MessageField(name = "id")
        public int id;
        @MessageField(name = "c")
        public int count;
    }

    @MessageAction(action = RPCAction.collectHeroReward)
    public static class Response extends ResponseMessage {
        @MessageField(name = "s")
        public int state;
        @MessageField(name = "r")
        public List<Reward> rewards;
    }
}
