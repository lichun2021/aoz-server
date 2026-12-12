package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleRetreatUser;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCRetreatBattle {

    @MessageAction(action = RPCAction.retreatBattle)
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "bid")
        public long battleId;
        @MessageField(name = "um")
        public Boolean useMojo;
        @MessageField(name = "lwid", client = false)
        public Long legendWarId;
        @MessageField(name = "ewid", client = false)
        public Long expeditionWarId;
        @MessageField(name = "swid", client = false)
        public Long surviaWarId;
        @MessageField(name = "rwid", client = false, comments = "吃鸡 warId")
        public Long royalWarId;
    }

    @MessageAction(action = RPCAction.retreatBattle)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "user")
        public BattleRetreatUser user;
        @MessageField(name = "bid")
        public long battleId;
        @MessageField(name = "innr", client = false)
        public RPCRetreatBattle.Request innerReq;
    }
}
