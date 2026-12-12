package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.ForwardableRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewKingdomUser;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCRemoveAppointmentKingdomMember {
    @MessageAction(action = RPCAction.removeAppointmentKingdomMember)
    public static class Request extends ForwardableRequestMessage {
        @MessageField(name = "gid")
        public Integer gid;

        @MessageField(name = "uid")
        public Long targetUserId;

        @Override
        public boolean isLog() {
            return true;
        }

    }

    @MessageAction(action = RPCAction.removeAppointmentKingdomMember)
    public static class Response extends ResponseMessage {
        @MessageField(name = "member")
        public ViewKingdomUser member;

        @MessageField(name = "users")
        public List<ViewUserSimple> users = Lists.newArrayList();
    }
}
