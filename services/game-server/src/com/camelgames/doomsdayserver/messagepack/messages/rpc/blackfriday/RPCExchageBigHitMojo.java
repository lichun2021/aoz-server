package com.camelgames.doomsdayserver.messagepack.messages.rpc.blackfriday;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;


public class RPCExchageBigHitMojo {

    @MessageAction(action = RPCAction.exchageBigHitMojo, comments = "黑五暴击-兑换最终黄金")
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.exchageBigHitMojo, comments = "黑五暴击-兑换最终黄金")
    public static class Response extends ResponseMessage {

        @MessageField(name = "r", comments = "奖励数据")
        public List<Reward> rwds;


    }
}
