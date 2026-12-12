package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewKingdomUser;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCSetKingdomMember {

    @MessageAction(action = RPCAction.setKingdomMember)
    public static class Request extends RequestMessage {
        @MessageField(name = "uid")
        public Long userId;

        @MessageField(name = "gid")
        public Integer gid;
    }

    @MessageAction(action = RPCAction.setKingdomMember)
    public static class Response extends ResponseMessage {
        @MessageField(name = "kms")
        public List<ViewKingdomUser> kingdomMember;
  
        @MessageField(name = "users")
        public List<ViewUserSimple> users = Lists.newArrayList();
    }

}
