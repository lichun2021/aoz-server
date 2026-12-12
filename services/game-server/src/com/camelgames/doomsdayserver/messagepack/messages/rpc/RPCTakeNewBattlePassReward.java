package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCTakeNewBattlePassReward {

    @MessageAction(action = RPCAction.takeNewBattlePassReward)
    public static class Request extends RequestMessage {
        @MessageField(name = "id") //活动的id
        public long id;

        @MessageField(name = "t_id") //奖励的id
        public int taskId;

    }

    @MessageAction(action = RPCAction.takeNewBattlePassReward)
    public static class Response extends ResponseMessage {
        @MessageField(name = "cr")
        public List<Reward> commonRewards;

        @MessageField(name = "sr")
        public List<Reward> seniorRewards;

        @MessageField(name = "t_id") //奖励的id
        public int taskId;
        @MessageField(name = "f")
        public boolean finish; //任务是否完成
        
        @MessageField(name = "c_r")
        public boolean commonReward;//奖励1是否可以领取
        
        @MessageField(name = "s_r")
        public boolean seniorReward;//奖励2是否可以领取
    }

}
