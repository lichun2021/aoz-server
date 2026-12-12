package com.camelgames.doomsdayserver.messagepack.messages.rpc.race;

import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCAlliVsBet {

    @MessageAction(action = RPCAction.alliVsBet)
    public static class Request extends AlliBattleRequestMessage {
        @MessageField(name = "wid")
        public Long warId;

        @MessageField(name = "aid")
        public Long allianceId;

        @MessageField(name = "mojo")
        public Integer mojo;

        @MessageField(name = "bid")
        public Long battleId;

        @MessageField(name = "fid", client = false)
        public Long flagId;

        @MessageField(name = "clv", client = false)
        public Integer cityLevel;
    }

    @MessageAction(action = RPCAction.alliVsBet)
    public static class Response extends AlliBattleResponseMessage {
        @MessageField(name = "ir", client = false)
        public RPCAlliVsBet.Request innerReq;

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
