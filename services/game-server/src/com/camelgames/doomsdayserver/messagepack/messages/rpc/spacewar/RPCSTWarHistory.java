package com.camelgames.doomsdayserver.messagepack.messages.rpc.spacewar;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSTWarHistory;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCSTWarHistory {

    @MessageAction(action = RPCAction.STWarHistory)
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.STWarHistory)
    public static class Response extends ResponseMessage {
        @MessageField(name = "wc")
        public Integer winCount;

        @MessageField(name = "wr")
        public Integer winRate;

        @MessageField(name = "l")
        public List<ViewSTWarHistory> list = Lists.newArrayList();
    }

}
