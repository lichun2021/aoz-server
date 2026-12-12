package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMapData;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSyncMapDataTroop {

    @MessageAction(action = RPCAction.syncMapDataTroops)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "mapData")
        public ViewMapData mapData;
    }

}
