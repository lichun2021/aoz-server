package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

import java.util.List;

public class RPCQueryLoginActivityReward {

    @MessageAction(action = RPCAction.queryLoginActivityReward)
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.queryLoginActivityReward)
    public static class Response extends ResponseMessage {
        @MessageField(name = "r")
        public List<Reward> rewards;

        @MessageField(name = "l_r")
        public boolean loginReward; // true:可领奖 false:不可领奖

        @MessageField(name = "n_r")
        public boolean nextReward; // true:明天可领奖 false:明天活动结束

        @MessageField(name = "n_t")
        public Long nextTime; // 倒计时时间戳
    }
}
