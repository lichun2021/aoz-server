package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliance;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAllianceRelationRequest;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCGetRelationship {

    @MessageAction(action = RPCAction.getRelationship)
    public static class Request extends RequestMessage {
        @Override
        public boolean isLog() {
            return false;
        }
    }

    @MessageAction(action = RPCAction.getRelationship)
    public static class Response extends ResponseMessage {
        @MessageField(name = "allis")
        public List<ViewAlliance> alliances = Lists.newArrayList();

        @MessageField(name = "q_l")
        public List<ViewAllianceRelationRequest> requestList = Lists.newArrayList(); // 自己联盟的审核列表

        @MessageField(name = "a_l")
        public List<ViewAllianceRelationRequest> applyList = Lists.newArrayList(); // 自己联盟的申请列表
    }

}
