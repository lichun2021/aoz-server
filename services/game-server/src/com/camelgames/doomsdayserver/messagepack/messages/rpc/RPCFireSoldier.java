package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.GameEnums.SoldierStatus;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
public class RPCFireSoldier {
    @MessageAction(action = RPCAction.dismissSoldier)
    public static class Request extends RequestMessage {
        @MessageField(name = "t", required = true)
        public SoldierStatus type;
        @MessageField(name = "s_list", required = true)
        public List<Integer> soldierList;
    }
}
