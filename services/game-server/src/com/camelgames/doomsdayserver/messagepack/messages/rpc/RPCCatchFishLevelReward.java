package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCCatchFishLevelReward {

    @MessageAction(action = RPCAction.catchFishLevelReward)
    public static class Request extends RequestMessage {
        @MessageField(name = "l")
        public int level;
    }
    
    @MessageAction(action = RPCAction.catchFishLevelReward)
    public static class Response extends ResponseMessage {
        @MessageField(name = "r_list")
        public List<Reward> rewardList;
    }
}
