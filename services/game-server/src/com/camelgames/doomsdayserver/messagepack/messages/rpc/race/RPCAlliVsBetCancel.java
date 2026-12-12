package com.camelgames.doomsdayserver.messagepack.messages.rpc.race;

import java.util.Map;

import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Maps;

public class RPCAlliVsBetCancel {

    @MessageAction(action = RPCAction.alliVsBetCancel)
    public static class Request extends AlliBattleRequestMessage {
        @MessageField(name = "wid")
        public Long warId;

        @MessageField(name = "bid")
        public Long battleId;
    }

    @MessageAction(action = RPCAction.alliVsBetCancel)
    public static class Response extends AlliBattleResponseMessage {
        @MessageField(name = "ir", client = false)
        public RPCAlliVsBetCancel.Request innerReq;

        @MessageField(name = "m")
        public Integer retMojo;

        @MessageField(name = "fid", client = false)
        public Map<Long, Integer> flagIds = Maps.newHashMap();
        
        @MessageField(name = "record_id", client = false)
        public Long recordId;
        
        @MessageField(name = "w", client = false)
        public Long warId;

        @MessageField(name = "u", client = false)
        public Long userId;

        @MessageField(name = "s", client = false)
        public Integer serverId;

        @MessageField(name = "b16", client = false)
        public Boolean bet16;

        @MessageField(name = "b8", client = false)
        public Boolean bet8;

        @MessageField(name = "b4", client = false)
        public Boolean bet4;

        @MessageField(name = "b2", client = false)
        public Boolean bet2;

        @MessageField(name = "b1", client = false)
        public Boolean bet1;
    }

}
