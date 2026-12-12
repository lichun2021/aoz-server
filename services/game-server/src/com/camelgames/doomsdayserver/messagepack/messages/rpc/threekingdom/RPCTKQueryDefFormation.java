package com.camelgames.doomsdayserver.messagepack.messages.rpc.threekingdom;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliance;
import com.camelgames.doomsdayserver.threekingdom.views.ViewTKDefFormation;
import com.camelgames.doomsdayserver.threekingdom.views.ViewTKPrepareNode;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

import java.util.List;

public class RPCTKQueryDefFormation {

    @MessageAction(action = RPCAction.tkQueryDefFormation)
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "act_id", client = false)
        public Long actId;

        @MessageField(name = "alli_id", client = false)
        public Long alliId;
    }

    @MessageAction(action = RPCAction.tkQueryDefFormation)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "inr", client = false)
        public RPCTKQueryDefFormation.Request innerReq;
        
        @MessageField(name = "n", comments = "节点数据")
        public List<ViewTKPrepareNode> nodes;
        
        @MessageField(name = "idl", comments = "待命部队")
        public List<ViewTKDefFormation> idles;
        
        @MessageField(name = "enm")
        public List<ViewAlliance> allis;

        @MessageField(name = "ins")
        public Integer inspire;
    }
}
