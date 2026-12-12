package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

import java.util.List;

public class RPCRelogin {

    @MessageAction(action = RPCAction.relogin)
    public static class Request extends RequestMessage {
        @MessageField(name = "scene")
        public String scene;
        @MessageField(name = "mails")
        public List<Long> mailIds;
        @MessageField(name = "mid")
        public Long maxMailId;
        @MessageField(name = "n_t")
        public String normalUserToken;
    }

}