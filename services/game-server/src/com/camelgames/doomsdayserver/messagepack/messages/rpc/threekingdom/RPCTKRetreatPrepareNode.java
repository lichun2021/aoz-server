package com.camelgames.doomsdayserver.messagepack.messages.rpc.threekingdom;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.threekingdom.views.ViewTKPrepareNode;
import com.camelgames.doomsdayserver.threekingdom.views.ViewTKDefFormation;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCTKRetreatPrepareNode {
    
    @MessageAction(action = RPCAction.tkRetreatPrepareNode, comments = "撤回防守节点")
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "n")
        public int nodeId;
        
        @MessageField(name = "act_id", client = false)
        public Long actId;

        @MessageField(name = "alli_id", client = false)
        public Long alliId;
        
    }
    
    @MessageAction(action = RPCAction.tkRetreatPrepareNode)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "inr", client = false)
        public RPCTKRetreatPrepareNode.Request innerReq;
        
        @MessageField(name = "i", client = false)
        public Integer itemId;
        
        @MessageField(name = "i_u", client = false)
        public Long itemUserId;
        
        @MessageField(name = "n", comments = "节点数据")
        public List<ViewTKPrepareNode> nodes;
        
        @MessageField(name = "idl", comments = "待命部队")
        public List<ViewTKDefFormation> idles;
    }
}
