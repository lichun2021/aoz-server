package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.ForwardableRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewKingdomMerge;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewKingdomUser;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCQueryKings {

    @MessageAction(action = RPCAction.queryKings)
    public static class Request extends ForwardableRequestMessage {
        @Override
        public boolean isLog() {
            return true;
        }
    }

    @MessageAction(action = RPCAction.queryKings)
    public static class Response extends ResponseMessage {
        @MessageField(name = "oks")
        public List<ViewKingdomUser> kings = Lists.newArrayList();
        @MessageField(name = "mks")
        public List<ViewKingdomMerge> mergeKings = Lists.newArrayList();
    }

}
