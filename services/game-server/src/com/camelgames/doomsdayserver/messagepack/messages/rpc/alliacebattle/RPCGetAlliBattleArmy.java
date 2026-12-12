package com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCGetAlliBattleArmy {

    @MessageAction(action = RPCAction.getAlliBattleArmy)
    public static class Request extends AlliBattleRequestMessage {

    }

    @MessageAction(action = RPCAction.getAlliBattleArmy)
    public static class Response extends AlliBattleResponseMessage {

        @MessageField(name = "i")
        public List<Integer> idle = Lists.newArrayList();

        @MessageField(name = "m")
        public List<Integer> marching = Lists.newArrayList();

        @MessageField(name = "w")
        public List<Integer> wounded = Lists.newArrayList();

        @MessageField(name = "c")
        public List<Integer> curing = Lists.newArrayList();

        @MessageField(name = "tl")
        public Integer leftTime = 0;

        @MessageField(name = "inner_req", client = false)
        public RPCGetAlliBattleArmy.Request innerReq;
    }

}
