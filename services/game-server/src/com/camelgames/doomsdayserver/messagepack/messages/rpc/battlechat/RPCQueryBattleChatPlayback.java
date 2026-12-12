package com.camelgames.doomsdayserver.messagepack.messages.rpc.battlechat;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleData;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCQueryBattleChatPlayback {

    @MessageAction(action = RPCAction.queryBattleChatPlayback)
    public static class Request extends RequestMessage {

        @MessageField(name = "id")
        public long id;

    }

    @MessageAction(action = RPCAction.queryBattleChatPlayback)
    public static class Response extends ResponseMessage {

        @MessageField(name = "report")
        public BattleData battleReport;

    }

}
