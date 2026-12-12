package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCGetAtUsers {

    @MessageAction(action = RPCAction.getAtUsers)
    public static class Request extends RequestMessage {

        @MessageField(name = "g")
        public Long groupId;

    }

    @MessageAction(action = RPCAction.getAtUsers)
    public static class Response extends ResponseMessage {

        @MessageField(name = "l")
        public List<ViewUserSimple> list = Lists.newArrayList();

    }

}