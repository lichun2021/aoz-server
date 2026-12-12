package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAllianceBountyCrossStarUserRank;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCAllianceBountyUserCrossRank {
    @MessageAction(action = RPCAction.allianceBountyUserCrossRank)
    public static class Request extends CrossRequestMessage {
        
        @MessageField(name = "aid", comments = "活动的id")
        public long activityId;
    }
    
    @MessageAction(action = RPCAction.allianceBountyUserCrossRank)
    public static class Response extends CrossResponseMessage {
        
        @MessageField(name="s", comments="星球组")
        public int star;
        
        @MessageField(name="s_g", comments = "服务器分组")
        public List<Integer> serverGroup;
        
        @MessageField(name = "rank", comments = "排行榜")
        public List<ViewAllianceBountyCrossStarUserRank> ranks;

        @MessageField(name = "self", comments = "自己在榜上的排名")
        public ViewAllianceBountyCrossStarUserRank selfRank;
    }
}
