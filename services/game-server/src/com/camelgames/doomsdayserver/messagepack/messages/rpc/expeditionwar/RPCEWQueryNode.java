package com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar;

import java.util.List;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewEWNodeInfo;
import com.google.common.collect.Lists;

public class RPCEWQueryNode {

    @MessageAction(action = RPCAction.ewQueryNode, comments = "新远征-查询地图节点")
    public static class Request extends CrossRequestMessage {

        @MessageField(name = "ewid", client = false, comments = "新远征warId")
        public Long expeditionWarId;

    }

    @MessageAction(action = RPCAction.ewQueryNode)
    public static class Response extends CrossResponseMessage {

        @MessageField(name = "inner_req", client = false)
        public RPCEWQueryNode.Request innerReq;

        @MessageField(name = "n1")
        public List<ViewEWNodeInfo> baseNodes = Lists.newArrayList();
        @MessageField(name = "n2")
        public List<ViewEWNodeInfo> buffTowerNodes = Lists.newArrayList();
        @MessageField(name = "n3")
        public List<ViewEWNodeInfo> watchTowerNodes = Lists.newArrayList();
        @MessageField(name = "n4")
        public List<ViewEWNodeInfo> mineNodes = Lists.newArrayList();

    }

}
