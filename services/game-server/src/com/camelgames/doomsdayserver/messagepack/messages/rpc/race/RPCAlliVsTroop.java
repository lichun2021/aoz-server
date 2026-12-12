package com.camelgames.doomsdayserver.messagepack.messages.rpc.race;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTroop;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCAlliVsTroop {

    @MessageAction(action = RPCAction.alliVsTroop)
    public static class Request extends AlliBattleRequestMessage {
        @MessageField(name = "wid")
        public Long warId;
        @MessageField(name = "aid", client = false)
        public Long allianceId;
    }

    @MessageAction(action = RPCAction.alliVsTroop)
    public static class Response extends AlliBattleResponseMessage {
        @MessageField(name = "t1")
        public List<ViewTroop> troop1 = Lists.newArrayList();
        @MessageField(name = "t2")
        public List<ViewTroop> troop2 = Lists.newArrayList();
        @MessageField(name = "t3")
        public List<ViewTroop> troop3 = Lists.newArrayList();
    }

}
