package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTowerDefenceLevel;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCQueryTowerDefence {

    @MessageAction(action = RPCAction.queryTowerDefence)
    public static class Request extends RequestMessage {
    }

    @MessageAction(action = RPCAction.queryTowerDefence)
    public static class Response extends ResponseMessage {
        @MessageField(name = "lvs")
        public List<ViewTowerDefenceLevel> levels;
    }

}
