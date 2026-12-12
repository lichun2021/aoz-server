package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSuperCycleHistory;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCQuerySuperCycleHistory {

    @MessageAction(action = RPCAction.querySuperCycleHistory, comments = "查询大循环,跨服大循环数据,历史战斗数据")
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.querySuperCycleHistory)
    public static class Response extends ResponseMessage {

        @MessageField(name = "wc")
        public Integer winCount;

        @MessageField(name = "wr")
        public Integer winRate;

        @MessageField(name = "l")
        public List<ViewSuperCycleHistory> list = Lists.newArrayList();

    }

}
