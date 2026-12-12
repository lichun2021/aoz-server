package com.camelgames.doomsdayserver.messagepack.messages.rpc.race;

import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCAlliVsCancel {

    @MessageAction(action = RPCAction.alliVsCancel)
    public static class Response extends AlliBattleResponseMessage {
        @MessageField(name = "wid")
        public long warId;
    }

}
