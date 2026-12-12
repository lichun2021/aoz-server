package com.camelgames.doomsdayserver.messagepack.messages.rpc.crossmine;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.crossmine.ViewCrossMineNode;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCListMineNodes {
    @MessageAction(action = RPCAction.cmListMineNodes)
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "rid")
        public int regionId;

        //起始节点的id
        @MessageField(name = "start_id")
        public Long startId;

        //返回数据是否包含起始节点，默认不包含
        @MessageField(name = "include_start")
        public Boolean includeStart;

        //翻页的方向 0表示寻找比startId大的id列表， 方向1表示寻找比startId小的id列表
        @MessageField(name = "d")
        public Integer direction;

        @MessageField(name = "c")
        public Integer count;

        //筛选条件，里面是需要选择的等级列表，如果filter为空表示列出所有的节点
        @MessageField(name = "filterz")
        public List<Integer> filter;
    }

    @MessageAction(action = RPCAction.cmListMineNodes)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "nodes")
        public List<ViewCrossMineNode> nodes;

        @MessageField(name = "self") //自己所在的节点情况,只有玩家在对应区域有节点才生效
        public ViewCrossMineNode selfNode;
    }

}
