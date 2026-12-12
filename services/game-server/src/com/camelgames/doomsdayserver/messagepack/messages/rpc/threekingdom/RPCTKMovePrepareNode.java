package com.camelgames.doomsdayserver.messagepack.messages.rpc.threekingdom;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.threekingdom.views.ViewTKPrepareNode;
import com.camelgames.doomsdayserver.threekingdom.views.ViewTKDefFormation;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCTKMovePrepareNode {
    
    @MessageAction(action = RPCAction.tkMovePrepareNode, comments = "调整防守节点")
    public static class Request extends CrossRequestMessage {

        @MessageField(name = "ch_n", comments = "选定节点，和ch_uid互斥, 取值 >=1")
        public Integer chooseNodeId;
        
        @MessageField(name = "ch_uid", comments = "选定待命部队， 和ch_n互斥，部队node_id=0")
        public Long chooseUserId;
        
        /**
         * t_n = 0:
         *  1. ch_n不为空: 将节点上部队放回待命
         * t_n >= 1:
         *  1. ch_n不为空：交换节点上的部队和道具
         *  2. ch_uid不为空：节点上有部队则与待命部队交换，节点上无部队则是待命部队放入节点
         */
        @MessageField(name = "t_n", comments = "交换节点，与t_uid互斥")
        public Integer targetNodeId;
        
        /**
         *  1. ch_n不为空：节点上有部队则与待命部队交换，节点上无部队则是待命部队放入节点
         *  2. ch_uid不为空：错误参数
         */
        @MessageField(name = "t_uid", comments = "交换待命部队，与t_n互斥")
        public Long targetUserId;
        
        @MessageField(name = "act_id", client = false)
        public Long actId;

        @MessageField(name = "alli_id", client = false)
        public Long alliId;
        
        @MessageField(name = "chief", client = false, comments = "true:是盟主")
        public boolean chief;
    }
    
    @MessageAction(action = RPCAction.tkMovePrepareNode)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "inr", client = false)
        public RPCTKMovePrepareNode.Request innerReq;
        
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
