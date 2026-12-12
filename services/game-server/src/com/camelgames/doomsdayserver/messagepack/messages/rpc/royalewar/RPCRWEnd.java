package com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

import java.util.List;

public class RPCRWEnd {

    @MessageAction(action = RPCAction.rwEnd)
    public static class Request extends RequestMessage {
    }

    @MessageAction(action = RPCAction.rwEnd)
    public static class Response extends ResponseMessage {

        @MessageField(name = "s")
        public Integer stage;

        @MessageField(name = "u_s")
        public Long userScore;

        @MessageField(name = "u_r")
        public Long userRank;

        @MessageField(name = "isOut")
        public Long isOut;

        @MessageField(name = "rs", comments = "晋级奖励")
        public List<Reward> rewards;

    }
}
