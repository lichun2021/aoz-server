package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAllianceBountyMission;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCAllianceBountyProcessMission {
    @MessageAction(action = RPCAction.allianceBountyProcessMission)
    public static class Request extends CrossRequestMessage {
        
        @MessageField(name = "aid", comments = "活动的id")
        public long activityId;
        
        @MessageField(name = "ty", comments = "对任务的操作类型，0=接受  1=放弃  2=确认完成  3=确认逾期")
        public int processType;
        
        @MessageField(name = "tid", comments = "任务的taskId")
        public String taskId;
    }
    
    @MessageAction(action = RPCAction.allianceBountyProcessMission)
    public static class Response extends CrossResponseMessage {

        @MessageField(name = "st", comments = "任务处理后的任务状态，0=正常  -1=没有可接任务的次数  -2=联盟绑定状态错误  -3=活动已结束  -4=任务状态错误")
        public int status;
        
        @MessageField(name = "bs", comments = "联盟的绑定状态，已退盟或之后加入其他盟的，不能接新任务  -1=没有联盟，0=正常绑定  1=退出了绑定的联盟  2=身处非绑定的联盟")
        public int boundStatus;
        
        @MessageField(name = "m", comments = "新刷出的一条赏金任务，或是接取的该条任务")
        public ViewAllianceBountyMission mission;
        
        @MessageField(name = "b", comments = "更新后的赏金")
        public int bounty;
        
        @MessageField(name="cnt", comments = "更新后今天可接任务的次数")
        public int count;
    }
}
