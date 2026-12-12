package com.camelgames.doomsdayserver.messagepack.messages.rpc.spacewar;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliance;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCSTWarAllianceRank {

    @MessageAction(action = RPCAction.STWarAllianceRank)
    public static class Request extends RequestMessage {
        @MessageField(name = "wid")
        public Long warId;
    }

    @MessageAction(action = RPCAction.STWarAllianceRank)
    public static class Response extends ResponseMessage {
        @MessageField(name = "r")
        public List<ViewAlliance> ranks = Lists.newArrayList();
        @MessageField(name = "s")
        public Integer selfRank;
    }

}
