package com.camelgames.doomsdayserver.messagepack.messages.internalrpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCGmDeleteItem {

    @MessageAction(action = RPCAction.gmDeleteItem, internal = true)
    public static class Request extends RequestMessage {

        @MessageField(name = "uid")
        public Long userId;// 用户ID

        @MessageField(name = "rws")
        public List<Integer> rewards = Lists.newArrayList();// 奖励,等级不减一

    }

    @MessageAction(action = RPCAction.gmDeleteItem, internal = true)
    public static class Response extends ResponseMessage {

        @MessageField(name = "result")
        public String result;

    }

}
