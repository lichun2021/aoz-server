package com.camelgames.doomsdayserver.messagepack.messages.rpc.spacewar;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCSTWarUserRank {

    @MessageAction(action = RPCAction.STWarUserRank)
    public static class Request extends RequestMessage {
        @MessageField(name = "wid")
        public Long warId;
    }

    @MessageAction(action = RPCAction.STWarUserRank)
    public static class Response extends ResponseMessage {
        @MessageField(name = "r")
        public List<ViewUserSimple> ranks = Lists.newArrayList();
        @MessageField(name = "s")
        public Integer selfRank;
    }

}
