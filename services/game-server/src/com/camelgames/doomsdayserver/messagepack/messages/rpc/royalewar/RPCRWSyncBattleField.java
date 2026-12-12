package com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.royalwar.view.ViewRWUserBattleField;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCRWSyncBattleField {
    @MessageAction(action = RPCAction.rwSyncBattleField)
    public static class Request extends CrossRequestMessage {

    }

    @MessageAction(action = RPCAction.rwSyncBattleField)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "user_bf")
        public ViewRWUserBattleField userBattleField;

        @MessageField(name = "inner_req", client = false)
        public Request innerReq;
    }

}
