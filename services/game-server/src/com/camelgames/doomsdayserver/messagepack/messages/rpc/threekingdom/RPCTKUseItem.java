package com.camelgames.doomsdayserver.messagepack.messages.rpc.threekingdom;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.threekingdom.views.ViewTKPrepareNode;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCTKUseItem {

    @MessageAction(action = RPCAction.tkWarUseItem, comments = "三国争霸使用道具")
    public static class Request extends CrossRequestMessage {

        @MessageField(name = "act_id", client = false)
        public long actId;

        @MessageField(name = "node_id", comments = "节点id")
        public Integer nodeId;

        @MessageField(name = "alli_id", comments = "联盟id", client = false)
        public long alliId;

        @MessageField(name = "item_id", comments = "道具id")
        public int itemId;

        @MessageField(name = "level", comments = "道具等级")
        public int level;

        @MessageField(name = "war_id", comments = "warId")
        public Long warId;
    }

    @MessageAction(action = RPCAction.tkWarUseItem, comments = "三国争霸使用道具")
    public static class Response extends CrossResponseMessage {

        @MessageField(name = "inr", client = false)
        public RPCTKUseItem.Request innerReq;

        @MessageField(name = "n_i", comments = "防守数据")
        public ViewTKPrepareNode nodeInfo ;
        
        @MessageField(name = "node_id", comments = "节点id")
        public Integer nodeId;

    }
}
