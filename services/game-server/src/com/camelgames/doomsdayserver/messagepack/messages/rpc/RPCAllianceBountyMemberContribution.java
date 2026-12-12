package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAllianceBountyMemberContribution;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCAllianceBountyMemberContribution {
    @MessageAction(action = RPCAction.allianceBountyMemberContribution)
    public static class Request extends CrossRequestMessage {
        
        @MessageField(name = "act", comments = "活动的id")
        public long activityId;
        
        @MessageField(name = "ali", comments = "联盟的id")
        public long allianceId;
    }
    
    @MessageAction(action = RPCAction.allianceBountyMemberContribution)
    public static class Response extends CrossResponseMessage {
        
        @MessageField(name = "rank", comments = "贡献排行榜")
        public List<ViewAllianceBountyMemberContribution> ranks;
        
        @MessageField(name = "self", comments = "玩家在跨服排行榜的位置，没有则返回null")
        public ViewAllianceBountyMemberContribution selfRank;
    }
}
