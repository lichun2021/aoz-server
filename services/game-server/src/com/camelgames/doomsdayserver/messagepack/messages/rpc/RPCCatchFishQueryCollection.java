package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewFishCollectionTab;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewFishInfo;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCCatchFishQueryCollection {

    @MessageAction(action = RPCAction.catchFishQueryCollection)
    public static class Request extends RequestMessage {
        
    }
    
    @MessageAction(action = RPCAction.catchFishQueryCollection)
    public static class Response extends ResponseMessage {
        @MessageField(name = "f_i_l")
        public List<ViewFishInfo> fishInfoList;
        @MessageField(name = "s_c_l")
        public List<ViewFishCollectionTab> viewStarCountList;
        @MessageField(name = "ach_r")
        public List<RPCPhase2.ViewFishStarAch> starAchRewards;
        @MessageField(name = "t_s")
        public Integer totalStars;
        @MessageField(name = "max_s")
        public Integer maxStars;
        @MessageField(name = "rank_min_s")
        public Integer rankMinStars;
    }
}
