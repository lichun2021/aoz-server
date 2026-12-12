package com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.survivalwar.view.ViewSWUpdateUserData;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSWSyncBattleField {
    @MessageAction(action = RPCAction.swSyncBattleField)
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "id", client = false)
        public long warId;
    }

    @MessageAction(action = RPCAction.swSyncBattleField)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "u_d")
        public ViewSWUpdateUserData userData;
        @MessageField(name = "inner_req", client = false)
        public RPCSWSyncBattleField.Request innerReq;
    }
}
