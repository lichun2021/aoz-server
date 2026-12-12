package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCBanUser {

    @MessageAction(action = RPCAction.banUser)
    public static class Request extends RequestMessage {
        @MessageField(name = "b_l")
        public List<Long> blackList = Lists.newArrayList();
        @MessageField(name = "w_l")
        public List<Long> whiteList = Lists.newArrayList();
    }

}
