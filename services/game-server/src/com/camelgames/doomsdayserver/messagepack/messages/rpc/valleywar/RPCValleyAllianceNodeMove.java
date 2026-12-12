package com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.valleywar.view.ViewValleyAllianceNode;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCValleyAllianceNodeMove {
    @MessageAction(action = RPCAction.valleyAllianceNodeMove, comments = "联盟节点挪移")
    public static class Request extends CrossRequestMessage {

    	@MessageField(name = "n_id1")
    	public int nodeId1;
    	
    	@MessageField(name = "n_id2")
        public int nodeId2;
    	
    	@MessageField(name = "act_id", client = false)
        public Long actId;
    	
    	@MessageField(name = "all_id", client = false)
    	public Long allianceId;
    	
    	@MessageField(name = "chief", client = false, comments = "true:是盟主")
        public boolean chief;
    }

    @MessageAction(action = RPCAction.valleyAllianceNodeMove)
    public static class Response extends CrossResponseMessage {

    	@MessageField(name = "inr", client = false)
        public RPCValleyAllianceNodeMove.Request innerReq;
    	 
        @MessageField(name = "a_n", comments = "联盟预设节点数据")
        public List<ViewValleyAllianceNode> nodeInfo = Lists.newArrayList();

    }
}
