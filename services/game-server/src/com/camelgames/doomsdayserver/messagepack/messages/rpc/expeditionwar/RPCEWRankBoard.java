package com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar;

import java.util.List;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.google.common.collect.Lists;

public class RPCEWRankBoard {

    @MessageAction(action = RPCAction.ewRankBoard, comments = "新远征-查询排行榜")
    public static class Request extends RequestMessage {
        @MessageField(name = "rt")
        public Integer rankType;
    }

    @MessageAction(action = RPCAction.ewRankBoard)
    public static class Response extends ResponseMessage {
        @MessageField(name = "tl")
        public Integer timeLeft;
        @MessageField(name = "sc")
        public Long currentScore;
        @MessageField(name = "cr")
        public Integer currentRank;
        @MessageField(name = "tr")
        public Integer topRank;
        @MessageField(name = "list")
        public List<MessageBase> list = Lists.newArrayList();
    }

}
