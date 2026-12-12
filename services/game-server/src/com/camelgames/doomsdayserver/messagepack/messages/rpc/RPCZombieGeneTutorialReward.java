package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCZombieGeneTutorialReward {

    @MessageAction(action = RPCAction.getZombieGeneTutorialReward)
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.getZombieGeneTutorialReward)
    public static class Response extends ResponseMessage {
        @MessageField(name = "rws", comments = "奖励数据,reward数组")
        public List<Reward> rewards;

        @MessageField(name = "st", comments = "引导状态,是否需要显示生化基因录像播放, 0:不需要,1:需要")
        public Integer zombieGeneTutorialState;

    }

}
