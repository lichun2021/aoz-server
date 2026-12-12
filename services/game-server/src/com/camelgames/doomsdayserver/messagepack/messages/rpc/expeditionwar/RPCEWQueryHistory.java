package com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar;

import java.util.List;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewEWHistory;
import com.google.common.collect.Lists;

public class RPCEWQueryHistory {

    @MessageAction(action = RPCAction.ewQueryHistory, comments = "新远征-查询历史记录")
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.ewQueryHistory)
    public static class Response extends ResponseMessage {

        @MessageField(name = "l")
        public List<ViewEWHistory> list = Lists.newArrayList();

    }

}
