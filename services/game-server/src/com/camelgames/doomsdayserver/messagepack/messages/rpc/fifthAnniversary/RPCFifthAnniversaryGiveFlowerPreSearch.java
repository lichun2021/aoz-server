package com.camelgames.doomsdayserver.messagepack.messages.rpc.fifthAnniversary;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

import java.util.List;

public class RPCFifthAnniversaryGiveFlowerPreSearch {

    @MessageAction(action = RPCAction.fifthAnniversaryGiveFlowerPreSearch)
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.fifthAnniversaryGiveFlowerPreSearch)
    public static class Response extends ResponseMessage {

        @MessageField(name = "s_g")
        public List<Integer> serverGroups = Lists.newArrayList();

        @MessageField(name = "re")
        public List<ViewUserSimple> result = Lists.newArrayList();

        @MessageField(name = "rr")
        public List<ViewUserSimple> recentResult = Lists.newArrayList();
    }
}
