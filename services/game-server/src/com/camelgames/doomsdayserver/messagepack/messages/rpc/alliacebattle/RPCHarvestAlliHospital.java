package com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle;

import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.rpc.RPCAction;

public class RPCHarvestAlliHospital {

    @MessageAction(action = RPCAction.harvestAlliHospital)
    public static class Response extends AlliBattleResponseMessage {

    }

}
