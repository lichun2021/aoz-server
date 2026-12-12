package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCQueryRealmExciteRank {

    @MessageAction(action = RPCAction.queryRealmExciteRank)
    public static class Request extends RequestMessage {

        @MessageField(name = "r_t")
        public Integer rankType; // 1:联盟排名 2:个人排名

    }

    @MessageAction(action = RPCAction.queryRealmExciteRank)
    public static class Response extends ResponseMessage {

        @MessageField(name = "r")
        public List<MessageBase> ranks = Lists.newArrayList();

        @MessageField(name = "s")
        public Integer selfRank;

    }

}
