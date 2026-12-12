package com.camelgames.doomsdayserver.messagepack.messages.rpc.cumulativelogin;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

import java.util.List;

/**
 * @Title: RPCRewardCumulativeLogin
 * @ClassName: com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCRewardCumulativeLogin.java
 * @Description: 领取累积登录的奖励
 *
 * @Copyright 2020 CamelGame
 * @author: ChenYongcun
 * @date:  20-06-30
 */
public class RpcRewardCumulativeLogin {

    @MessageAction(action = RPCAction.takeCumulativeLoginReward)
    public static class Request extends RequestMessage {
        @MessageField(name = "id", comments = "活动id")
        public long activityId;
    }

    @MessageAction(action = RPCAction.takeCumulativeLoginReward)
    public static class Response extends ResponseMessage {
        @MessageField(name = "r", comments = "领取奖励")
        public List<Reward> rewards = Lists.newArrayList();
    }
}
