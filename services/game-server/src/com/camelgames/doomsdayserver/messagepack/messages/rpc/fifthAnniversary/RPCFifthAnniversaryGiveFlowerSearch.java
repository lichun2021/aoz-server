package com.camelgames.doomsdayserver.messagepack.messages.rpc.fifthAnniversary;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

import java.util.List;

public class RPCFifthAnniversaryGiveFlowerSearch {

    @MessageAction(action = RPCAction.fifthAnniversaryGiveFlowerSearch)
    public static class Request extends RequestMessage {

        @MessageField(name = "q_nn")
        public String queryNickName;

        @MessageField(name = "q_s_id")
        public Integer queryServerId;
    }

    @MessageAction(action = RPCAction.fifthAnniversaryGiveFlowerSearch)
    public static class Response extends ResponseMessage {

        @MessageField(name = "re")
        public List<ViewUserSimple> result = Lists.newArrayList();
    }
}
