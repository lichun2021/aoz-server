package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliance;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSTWarSimpleInfo;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCAction;

public class RPCQuerySuperCycleRank {

    @MessageAction(action = RPCAction.querySuperCycleRank, comments = "查询跨服大循环排行榜")
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.querySuperCycleRank)
    public static class Response extends ResponseMessage {

        @MessageField(name = "slist", comments = "超级大循环不包含跨服阶段的时候传null")
        public List<ViewSTWarSimpleInfo> serverList = null;

        @MessageField(name = "ulist")
        public List<ViewUserSimple> userList = null;
        
        @MessageField(name = "m_r", comments = "我的排名")
        public Integer myRank;

        @MessageField(name = "alist", comments = "超级大循环不包含跨服阶段的时候传null")
        public List<ViewAlliance> alliList = null;

    }

}
