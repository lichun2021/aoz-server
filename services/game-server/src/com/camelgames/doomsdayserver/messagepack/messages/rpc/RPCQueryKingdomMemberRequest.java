package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCQueryKingdomMemberRequest {

    @MessageAction(action = RPCAction.queryKingdomMemberRequest)
    public static class Request extends RequestMessage {
        @MessageField(name = "gid")
        public Integer gid;
    }

    @MessageAction(action = RPCAction.queryKingdomMemberRequest)
    public static class Response extends ResponseMessage {
        @MessageField(name = "users")
        public List<ViewUserSimple> users = Lists.newArrayList();
    }

}
