package com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewEWHistory;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewEWUserHistory;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCEWHornorOp {

    @MessageAction(action = RPCAction.ewHornorOp, comments = "新远征查询荣誉榜主界面")
    public static class Request extends RequestMessage {
    }

    @MessageAction(action = RPCAction.ewHornorOp)
    public static class Response extends ResponseMessage {
        @MessageField(name = "l2")
        public List<ViewEWHistory> list2 = Lists.newArrayList();
        @MessageField(name = "l3")
        public List<ViewEWUserHistory> list3 = Lists.newArrayList();
        
        @MessageField(name = "l4")
        public List<ViewEWHistory> list4 = Lists.newArrayList();//同一批非本服所在分组信息
        @MessageField(name = "l5")
        public List<ViewEWUserHistory> list5 = Lists.newArrayList();//同一批非本服所在分组信息
    }

}
