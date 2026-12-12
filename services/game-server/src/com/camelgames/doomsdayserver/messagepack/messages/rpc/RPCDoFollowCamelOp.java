package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCDoFollowCamelOp {

    @MessageAction(action = RPCAction.doFollowCamelOp)
    public static class Request extends RequestMessage {

        @MessageField(name = "act_id")
        public Long activityId;

        @MessageField(name = "o_t")
        public Integer opType; // 0:查询 1:关注 2:领奖

    }

    @MessageAction(action = RPCAction.doFollowCamelOp)
    public static class Response extends ResponseMessage {

        @MessageField(name = "d")
        public String desc;

        @MessageField(name = "url")
        public String url;

        @MessageField(name = "s")
        public Integer status; // 0:未关注 1:已经关注 2:以领奖

        @MessageField(name = "r")
        public List<Reward> rewards = Lists.newArrayList();

    }

}
