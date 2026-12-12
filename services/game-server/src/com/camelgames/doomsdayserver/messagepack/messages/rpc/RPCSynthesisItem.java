package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCSynthesisItem {

    @MessageAction(action = RPCAction.synthesisItem)
    public static class Request extends RequestMessage {
        @MessageField(name = "g")
        public int gid;
        @MessageField(name = "l")
        public int level;
        @MessageField(name = "c")
        public int count;
    }

    @MessageAction(action = RPCAction.synthesisItem)
    public static class Response extends ResponseMessage {
        @MessageField(name = "e")
        public List<Reward> reward = Lists.newArrayList();
    }

}
