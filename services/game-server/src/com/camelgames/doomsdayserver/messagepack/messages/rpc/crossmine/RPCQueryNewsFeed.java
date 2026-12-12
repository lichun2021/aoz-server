package com.camelgames.doomsdayserver.messagepack.messages.rpc.crossmine;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.crossmine.ViewMineNewsFeed;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCQueryNewsFeed {
    @MessageAction(action = RPCAction.cmQueryNewsFeed)
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "id", comments = "上一页的最后一个feed id,可以传0或者不传")
        public Long startId;
    }

    @MessageAction(action = RPCAction.cmQueryNewsFeed)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "news", comments = "矿区动态,按照时间倒序排列，当startId=0或者为空的时候返回最新的一页数据，否则返回比startId小的一页数据")
        public List<ViewMineNewsFeed> newsFeed;
    }

}
