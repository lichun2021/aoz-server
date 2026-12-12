package com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.valleywar.view.ViewValleyNodeUserInfo;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCValleyWarNodeMove {
    @MessageAction(action = RPCAction.valleyWarNodeMove, comments = "节点挪移")
    public static class Request extends CrossRequestMessage {

    	@MessageField(name = "f_uid")
    	public long formationUserId;
    	
//        @MessageField(name = "n", comments = "防守的位置标识")
//        public int nodeId;
        
        @MessageField(name = "n_n", comments = "新防守的位置标识")
        public int newNodeId;

        @MessageField(name = "act_id", client = false)
        public Long actId;

        @MessageField(name = "alli_id", client = false, comments = "联盟id")
        public Long alliId;

        @MessageField(name = "chief", client = false, comments = "true:是盟主")
        public boolean chief;

    }

    @MessageAction(action = RPCAction.valleyWarNodeMove)
    public static class Response extends CrossResponseMessage {

        @MessageField(name = "inr", client = false)
        public RPCValleyWarNodeMove.Request innerReq;

        @MessageField(name = "n_i", comments = "防守数据")
        public List<ViewValleyNodeUserInfo> nodeInfo = Lists.newArrayList();

    }
}
