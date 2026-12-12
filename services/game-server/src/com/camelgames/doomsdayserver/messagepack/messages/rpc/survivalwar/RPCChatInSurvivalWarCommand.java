package com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCAction;

public class RPCChatInSurvivalWarCommand {

    @MessageAction(action = RPCAction.chatInSurvivalWarCommand)
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "m")
        public String message;
        @MessageField(name = "c")
        public Integer commandType;

        @MessageField(name = "war_id", client = false)
        public Long warId;
    }

    @MessageAction(action = RPCAction.chatInSurvivalWarCommand)
    public static class Response extends CrossResponseMessage {

        @MessageField(name = "inner_req", client = false)
        public RPCChatInSurvivalWarCommand.Request innerReq;

        @MessageField(name = "v_s", client = false)
        public ViewUserSimple viewSender;

        @MessageField(name = "war_id", client = false)
        public Long warId;

    }
}
