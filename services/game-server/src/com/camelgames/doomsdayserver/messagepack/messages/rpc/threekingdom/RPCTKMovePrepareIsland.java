package com.camelgames.doomsdayserver.messagepack.messages.rpc.threekingdom;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.threekingdom.views.ViewTKPrepareNode;
import com.camelgames.doomsdayserver.threekingdom.views.ViewTKDefFormation;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCTKMovePrepareIsland {

    @MessageAction(action = RPCAction.tkMovePrepareIsland)
    public static class Request extends CrossRequestMessage {
        
        @MessageField(name = "is_id1")
        public int islandId1;
        
        @MessageField(name = "is_id2")
        public int islandId2;
        
        @MessageField(name = "act_id", client = false)
        public Long actId;

        @MessageField(name = "alli_id", client = false)
        public Long alliId;
        
        @MessageField(name = "chief", client = false, comments = "true:是盟主")
        public boolean chief;
        
    }
    
    @MessageAction(action = RPCAction.tkMovePrepareIsland)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "inr", client = false)
        public RPCTKMovePrepareIsland.Request innerReq;
        
        @MessageField(name = "n", comments = "节点数据")
        public List<ViewTKPrepareNode> nodes;
        
        @MessageField(name = "idl", comments = "待命部队")
        public List<ViewTKDefFormation> idles;
    }
}
