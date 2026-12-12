package com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.valleywar.view.ViewValleyWarFormationHistory;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCValleyWarFormationHistory {

    @MessageAction(action = RPCAction.valleyWarFormationHistory, comments = "防守记录")
    public static class Request extends RequestMessage {


    }

    @MessageAction(action = RPCAction.valleyWarFormationHistory)
    public static class Response extends ResponseMessage {

        @MessageField(name = "t")
        public List<ViewValleyWarFormationHistory> list = Lists.newArrayList();

    }

}
