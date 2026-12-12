package com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar;

import java.util.List;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.google.common.collect.Lists;

public class RPCLWRankBoard {

    @MessageAction(action = RPCAction.lwRankBoard, comments = "蛮荒-查询排行榜")
    public static class Request extends RequestMessage {
        @MessageField(name = "rt")
        public Integer rankType;
    }

    @MessageAction(action = RPCAction.lwRankBoard)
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
