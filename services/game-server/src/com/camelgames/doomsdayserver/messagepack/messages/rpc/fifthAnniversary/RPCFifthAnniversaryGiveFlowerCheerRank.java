package com.camelgames.doomsdayserver.messagepack.messages.rpc.fifthAnniversary;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

import java.util.List;

public class RPCFifthAnniversaryGiveFlowerCheerRank {

    @MessageAction(action = RPCAction.fifthAnniversaryGiveFlowerCheerRank)
    public static class Request extends RequestMessage {

        @MessageField(name = "g_uid")
        public long giveUserId;
    }

    @MessageAction(action = RPCAction.fifthAnniversaryGiveFlowerCheerRank)
    public static class Response extends ResponseMessage {

        @MessageField(name = "c_r")
        public List<ViewUserSimple> cheerRank = Lists.newArrayList();

    }
}
