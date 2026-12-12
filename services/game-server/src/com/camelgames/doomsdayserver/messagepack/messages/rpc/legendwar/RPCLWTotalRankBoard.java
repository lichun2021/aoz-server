package com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar;

import java.util.List;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.google.common.collect.Lists;

public class RPCLWTotalRankBoard {

    @MessageAction(action = RPCAction.lwTotalRankBoard, comments = "蛮荒-排行榜")
    public static class Request extends RequestMessage {
        @MessageField(name = "rt")
        public Integer rankType;
    }

    @MessageAction(action = RPCAction.lwTotalRankBoard)
    public static class Response extends ResponseMessage {
        @MessageField(name = "cr")
        public Integer currentRank;
        @MessageField(name = "list")
        public List<MessageBase> list = Lists.newArrayList();
        @MessageField(name = "sc")
        public Long currentScore;
    }

}
