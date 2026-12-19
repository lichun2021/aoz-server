package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCQueryUserWorldBoss {

    @MessageAction(action = RPCAction.queryUserWorldBoss)
    public static class Request extends RequestMessage {
        @MessageField(name = "t")
        public Integer activityType; // 活动类型      
    }

    @MessageAction(action = RPCAction.queryUserActivity)
    public static class Response extends ResponseMessage {
        @MessageField(name = "aid")
        public long activityId; // 活动ID

        @MessageField(name = "fin")
        public boolean isFinish; //本轮活动是否结束

        @MessageField(name = "d")
        public Long damage; //伤害值

        @MessageField(name = "rank")
        public Integer rank; //排名,只有在damage > 0的时候才有取值

        @MessageField(name = "x")
        public Integer x; //坐标，只有在活动有效的时候才有意义

        @MessageField(name = "y")
        public Integer y;

        @MessageField(name = "lv")
        public int level; //boss的等级

        @MessageField(name = "maxd")
        public Long maxDamage; // 历史单轮最高伤害

        @MessageField(name = "miles")
        public java.util.List<RPCPhase4.ViewWorldBossMilestone> miles = new java.util.ArrayList<RPCPhase4.ViewWorldBossMilestone>();
    }

}
