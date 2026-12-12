package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewZombiePetExploreReward;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCRefreshZombiePetExploreRewards {
    @MessageAction(action = RPCAction.refreshZombiePetExploreRewards)
    public static class Request extends RequestMessage {
        @MessageField(name = "gid", required = true)
        public Integer gid;
    }
    
    @MessageAction(action = RPCAction.refreshZombiePetExploreRewards)
    public static class Response extends ResponseMessage {
        
       @MessageField(name = "rw") 
       public List<ViewZombiePetExploreReward> rewards = Lists.newArrayList(); 
    }
}
