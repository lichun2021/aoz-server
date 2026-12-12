package com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar;

import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSWAllianceInBattle {
    @MessageAction(action = RPCAction.swSyncAllianceInBattle)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "aid", client = false)
        public long allianceId;
        @MessageField(name = "i_b")
        public boolean inBattle;
    }
}
