package com.camelgames.doomsdayserver.messagepack.messages.rpc.battlechat;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

import java.util.List;

public class RPCQueryBattleChatTip {

    @MessageAction(action = RPCAction.queryBattleChatTip)
    public static class Request extends RequestMessage {

        @MessageField(name = "wt")
        public List<Integer> warTypes = Lists.newArrayList();

    }

    @MessageAction(action = RPCAction.queryBattleChatTip)
    public static class Response extends ResponseMessage {

        @MessageField(name = "t_n")
        public List<Integer> tipNum = Lists.newArrayList();

    }

}
