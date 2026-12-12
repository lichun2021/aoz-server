package com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ViewAlliBattleTroop;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSpyAlliBattle {
    @MessageAction(action = RPCAction.spyAlliBattle)
    public static class Request extends AlliBattleRequestMessage {
        @MessageField(name = "nid", required = true)
        public int confNodeIndex;

        @MessageField(name = "mojo")
        public Boolean useMojo;
    }

    @MessageAction(action = RPCAction.spyAlliBattle)
    public static class Response extends AlliBattleResponseMessage {

        @MessageField(name = "war_id", client = false)
        public Long warId;

        @MessageField(name = "node_id", client = false)
        public Integer nodeId;

        @MessageField(name = "enemy_trs", client = false)
        public List<ViewAlliBattleTroop> enemyTroops;

        @MessageField(name = "march", client = false)
        public List<ViewAlliBattleTroop> marchTroops;

        @MessageField(name = "inner_req", client = false)
        public RPCSpyAlliBattle.Request innerReq;
    }

}
