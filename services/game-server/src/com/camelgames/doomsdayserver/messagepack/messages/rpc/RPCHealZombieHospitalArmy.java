package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCHealZombieHospitalArmy {

    @MessageAction(action = RPCAction.healZombieHospitalArmy)
    public static class Request extends RequestMessage {
        @MessageField(name = "soliderList", required = true)
        public List<Integer> soliderList;
        @MessageField(name = "useMojo")
        public boolean useMojo = false;
    }
}
