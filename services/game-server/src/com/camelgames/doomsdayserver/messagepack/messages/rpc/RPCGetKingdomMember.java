package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.ForwardableRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewKingdomUser;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCGetKingdomMember {

    @MessageAction(action = RPCAction.getKingdomMember)
    public static class Request extends ForwardableRequestMessage {

        @MessageField(name = "ruid", client = false)
        public Long requestUserId;

        @Override
        public boolean isLog() {
            return true;
        }

    }

    @MessageAction(action = RPCAction.getKingdomMember)
    public static class Response extends ResponseMessage {
        @MessageField(name = "k_n")
        public String kingdomName;

        @MessageField(name = "members")
        public List<ViewKingdomUser> members = Lists.newArrayList();
    }

}
