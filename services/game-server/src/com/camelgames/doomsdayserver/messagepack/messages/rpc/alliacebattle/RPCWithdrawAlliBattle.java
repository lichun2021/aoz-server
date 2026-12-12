package com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle;

import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleRetreatUser;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCWithdrawAlliBattle {
    @MessageAction(action = RPCAction.withdrawAlliBattle)
    public static class Request extends AlliBattleRequestMessage {
        @MessageField(name = "mojo")
        public Boolean useMojo;
        
        
        @MessageField(name = "bid")
        public Long battleId;
    }

    @MessageAction(action = RPCAction.withdrawAlliBattle)
    public static class Response extends AlliBattleResponseMessage {
        @MessageField(name = "user")
        public BattleRetreatUser user;
        @MessageField(name = "bid")
        public long battleId;

        @MessageField(name = "inner_req", client = false)
        public RPCWithdrawAlliBattle.Request innerReq;
    }

}
