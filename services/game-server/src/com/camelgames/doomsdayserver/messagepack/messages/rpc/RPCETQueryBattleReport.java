package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.emergency.ViewETReport;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

import java.util.ArrayList;
import java.util.List;

public class RPCETQueryBattleReport {
    @MessageAction(action = RPCAction.etQueryBattleReport)
    public static class Request extends RequestMessage {
        @MessageField(name = "s")
        public int stage;
    }

    @MessageAction(action = RPCAction.etQueryBattleReport)
    public static class Response extends ResponseMessage {
        @MessageField(name = "r")
        public List<ViewETReport> reports = new ArrayList<>();
    }
}
