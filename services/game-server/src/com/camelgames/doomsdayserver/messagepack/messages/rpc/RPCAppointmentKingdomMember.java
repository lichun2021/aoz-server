package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.ForwardableRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewKingdomUser;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCAppointmentKingdomMember {

    @MessageAction(action = RPCAction.appointmentKingdomMember)
    public static class Request extends ForwardableRequestMessage {
        @MessageField(name = "gid")
        public Integer gid;

        @MessageField(name = "uids")
        public List<Long> targetUserIds = Lists.newArrayList();;

        @Override
        public boolean isLog() {
            return true;
        }

    }

    @MessageAction(action = RPCAction.appointmentKingdomMember)
    public static class Response extends ResponseMessage {
        @MessageField(name = "kms")
        public List<ViewKingdomUser> kingdomMember;
    }

}
