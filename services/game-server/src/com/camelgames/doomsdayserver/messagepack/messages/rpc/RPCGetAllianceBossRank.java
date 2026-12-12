package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCGetAllianceBossRank {
    @MessageAction(action = RPCAction.getAllianceBossRank)
    public static class Request extends RequestMessage {
        // 最老的rankId , oldId大于0向上获取 以获取老的排行
        @MessageField(name = "o_i")
        public long oldId;

        // 这个不会设置 废弃
        @MessageField(name = "n_i")
        public long newId;

        @MessageField(name = "is_u")
        public boolean isUserRank;// 是否是userRank,否则是联盟排行
    }

    @MessageAction(action = RPCAction.getAllianceBossRank)
    public static class Response extends ResponseMessage {
        @MessageField(name = "r")
        public Map<Long, List<MessageBase>> ranks = new LinkedHashMap<Long, List<MessageBase>>();
    }

}
