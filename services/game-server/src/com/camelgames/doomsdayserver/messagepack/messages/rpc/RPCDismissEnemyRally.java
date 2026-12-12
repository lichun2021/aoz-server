package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCDismissEnemyRally {

    @MessageAction(action = RPCAction.dismissEnemyRally, internal = true)
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "daid")
        public long allianceId;
        @MessageField(name = "da")
        public String dismissName;
        @MessageField(name = "dx")
        public int dismissX;
        @MessageField(name = "dy")
        public int dismissY;
    }

}
