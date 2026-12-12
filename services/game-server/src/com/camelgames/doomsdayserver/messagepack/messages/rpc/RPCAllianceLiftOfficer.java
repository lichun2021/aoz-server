package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCAllianceLiftOfficer  {
    @MessageAction(action = RPCAction.listAllianceOfficer)
    public static class Request extends RequestMessage {
        @MessageField(name = "uid")
        public Long userId;
        @Override
        public boolean isLog() {
            return true;
        }

    }

    @MessageAction(action = RPCAction.listAllianceOfficer)
    public static class Response extends ResponseMessage {
        
        @MessageField(name = "members")
        public List<ViewUserSimple> members = Lists.newArrayList();
    }
}