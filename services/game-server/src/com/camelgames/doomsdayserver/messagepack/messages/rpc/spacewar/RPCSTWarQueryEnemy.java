package com.camelgames.doomsdayserver.messagepack.messages.rpc.spacewar;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewServerSimple;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCSTWarQueryEnemy {

    @MessageAction(action = RPCAction.STWarQueryEnemy)
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.STWarQueryEnemy)
    public static class Response extends ResponseMessage {

        @MessageField(name = "t")
        public Integer timeLeft;

        @MessageField(name = "l")
        public List<ViewServerSimple> list = Lists.newArrayList();

        @MessageField(name = "p")
        public Long power;
    }

}
