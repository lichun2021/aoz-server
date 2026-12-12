package com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCAction;

public class RPCChatInAlliBattle {

    @MessageAction(action = RPCAction.chatInAlliBattle)
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "m")
        public String message;
        @MessageField(name = "at_uid")
        public Long atUserId;
        @MessageField(name = "gif")
        public Integer gif;
        @MessageField(name = "empire_war_id", client = false)
        public Long empireWarId;
    }

    @MessageAction(action = RPCAction.chatInAlliBattle)
    public static class Response extends CrossResponseMessage {

        @MessageField(name = "inner_req", client = false)
        public RPCChatInAlliBattle.Request innerReq;

        @MessageField(name = "v_s", client = false)
        public ViewUserSimple viewSender;

        @MessageField(name = "empire_war_id", client = false)
        public Long empireWarId;

    }

}
