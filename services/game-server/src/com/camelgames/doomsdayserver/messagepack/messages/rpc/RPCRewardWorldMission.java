package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCRewardWorldMission {

    @MessageAction(action = RPCAction.rewardWorldMission)
    public static class Request extends RequestMessage {
        
        @MessageField(name = "stg", comments = "世界任务对应的世界阶段")
        public int stage;
        
        @MessageField(name = "gid", comments = "世界任务world_mission.xml配置的gid")
        public long gid;
        
        @MessageField(name = "idx", comments = "任务的阶段index")
        public List<Integer> indices;
    }

    @MessageAction(action = RPCAction.rewardWorldMission)
    public static class Response extends ResponseMessage {
        
    }

}
