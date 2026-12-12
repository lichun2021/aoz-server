package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCZombiePetExplore {
    @MessageAction(action = RPCAction.zombiePetExplore)
    public static class Request extends RequestMessage {
        @MessageField(name = "p_gid", required = true)
        public Integer petGid;
        
        @MessageField(name = "r_id")
        public Long rewardId;//探索的奖励id
    }
}
