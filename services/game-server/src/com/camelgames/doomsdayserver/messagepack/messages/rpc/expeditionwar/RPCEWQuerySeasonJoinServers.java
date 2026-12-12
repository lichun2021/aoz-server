package com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewEWJoinServerHistory;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCEWQuerySeasonJoinServers {

    @MessageAction(action = RPCAction.ewQuerySeasonJoinServers, comments = "新远征-查询历史记录")
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.ewQuerySeasonJoinServers)
    public static class Response extends ResponseMessage {
        @MessageField(name = "s_h")
        public List<ViewEWJoinServerHistory> serverHistories = Lists.newArrayList();
        
        @MessageField(name = "f_w_s")
        public Integer finalWinServer;
    }

}
