package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.bean.activity.common.AllianceBountyAllianceRewardConf;
import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAllianceBountyAlliance;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCAllianceBountyMatchGroup {
    
    @MessageAction(action = RPCAction.allianceBountyMatchGroup)
    public static class Request extends CrossRequestMessage {
        
        @MessageField(name = "aid", comments = "活动的id")
        public long activityId;
    }
    
    @MessageAction(action = RPCAction.allianceBountyMatchGroup)
    public static class Response extends CrossResponseMessage {
        
        @MessageField(name = "t_s", comments = "同组所有联盟的总赏金数")
        public long totalScore;
        
        @MessageField(name = "lv", comments = "当前所处的里程碑等级，0起始，0表示尚未到达第一个里程碑")
        public int level;
        
        @MessageField(name = "ranks", comments = "组内联盟排名")
        public List<ViewAllianceBountyAlliance> alliances;
        
        @MessageField(name = "rewards", comments = "联盟奖励")
        public List<AllianceBountyAllianceRewardConf> rewards;
    }
}
