package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCGetCommonRankInfo {

    @MessageAction(action = RPCAction.getCommonRankInfo)
    public static class Request extends RequestMessage {

        @MessageField(name = "server_id")
        public Integer serverId;

        @MessageField(name = "rtype")
        public int rankType;

        @MessageField(name = "act_id")
        public Integer activityId;

        @MessageField(name = "sub_id")
        public Integer subActivityId;

        @Override
        public boolean isLog() {
            return false;
        }
    }

    @MessageAction(action = RPCAction.getCommonRankInfo)
    public static class Response extends ResponseMessage {
        @MessageField(name = "r")
        public List<MessageBase> ranks = Lists.newArrayList();

        @MessageField(name = "s")
        public MessageBase selfRank;

        @MessageField(name = "t")
        public Integer time;
    }

}
