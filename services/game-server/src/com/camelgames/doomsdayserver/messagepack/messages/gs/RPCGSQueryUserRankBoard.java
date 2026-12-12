package com.camelgames.doomsdayserver.messagepack.messages.gs;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.ForwardableRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCGSQueryUserRankBoard {

    @MessageAction(action = RPCAction.gsQueryUserRankBoard, internal = true)
    public static class Request extends ForwardableRequestMessage {
        @MessageField(name = "rtype")
        public int rankType;
    }

    @MessageAction(action = RPCAction.gsQueryUserRankBoard, internal = true)
    public static class Response extends ResponseMessage {
        @MessageField(name = "r")
        public List<ViewUserSimple> ranks = Lists.newArrayList();
    }

}
