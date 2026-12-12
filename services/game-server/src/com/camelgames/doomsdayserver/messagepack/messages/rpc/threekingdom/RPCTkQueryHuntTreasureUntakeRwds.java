package com.camelgames.doomsdayserver.messagepack.messages.rpc.threekingdom;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCTkQueryHuntTreasureUntakeRwds {
    @MessageAction(action = RPCAction.tkQueryHuntTreasureUntakeRwds)
    public static class Request extends RequestMessage {
        
    }

    @MessageAction(action = RPCAction.tkQueryHuntTreasureUntakeRwds)
    public static class Response extends ResponseMessage {
        
        @MessageField(name = "r_s", comments = "所有未打开的格子下面的奖励")
        public List<Reward> rwds;

    }
}
