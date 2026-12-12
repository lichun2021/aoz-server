package com.camelgames.doomsdayserver.messagepack.messages.gs;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.ForwardableRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCGSCreateNewUser {
    @MessageAction(action = RPCAction.gsCreateNewUser, internal = true)
    public static class Request extends ForwardableRequestMessage {
        @MessageField(name = "device_id")
        public String device_id;
    }

    @MessageAction(action = RPCAction.gsCreateNewUser, internal = true)
    public static class Response extends ResponseMessage {

        @MessageField(name = "list")
        public List<Integer> createTimeList = Lists.newArrayList();

    }
}
