package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewFishLevelReward;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCCatchFishQueryLevel {

    @MessageAction(action = RPCAction.catchFishQueryLevel)
    public static class Request extends RequestMessage {
        
    }
    
    @MessageAction(action = RPCAction.catchFishQueryLevel)
    public static class Response extends ResponseMessage {
        @MessageField(name = "lv")
        public int level;
        @MessageField(name = "exp")
        public int exp;
        @MessageField(name = "m_e")
        public int maxExp;
        @MessageField(name = "l_r_l")
        public List<ViewFishLevelReward> levelRewardList;
    }
}
