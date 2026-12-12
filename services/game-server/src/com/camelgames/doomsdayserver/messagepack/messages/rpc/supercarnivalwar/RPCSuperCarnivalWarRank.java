package com.camelgames.doomsdayserver.messagepack.messages.rpc.supercarnivalwar;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCSuperCarnivalWarRank {

    @MessageAction(action = RPCAction.superCarnivalWarRank, comments = "跨服激战排行榜")
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.superCarnivalWarRank)
    public static class Response extends ResponseMessage {

        @MessageField(name = "ulist", comments = "玩家排名")
        public List<ViewUserSimple> userList = Lists.newArrayList();
        
        @MessageField(name = "m_r", comments = "我的排名")
        public Integer myRank;
    }

}
