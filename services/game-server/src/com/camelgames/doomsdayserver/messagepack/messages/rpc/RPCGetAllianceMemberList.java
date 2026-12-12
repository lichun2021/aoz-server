package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.ForwardableRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCGetAllianceMemberList {

    @MessageAction(action = RPCAction.getAllianceMemberList)
    public static class Request extends ForwardableRequestMessage {
        @MessageField(name = "aid")
        public long allianceId;

        @Override
        public boolean isLog() {
            return false;
        }
    }

    @MessageAction(action = RPCAction.getAllianceMemberList)
    public static class Response extends ResponseMessage {
        @MessageField(name = "members")
        public List<ViewUserSimple> members;

        @MessageField(name = "ranks")
        public List<Integer> ranks = Lists.newArrayList();

        @MessageField(name = "atel")
        public Integer allianceTechExpandLevel;
    }
}
