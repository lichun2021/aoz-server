package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAchieve;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCQueryAchieve {

    @MessageAction(action = RPCAction.queryAchieve)
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.queryAchieve)
    public static class Response extends ResponseMessage {
        @MessageField(name = "ach")
        public List<ViewAchieve> achieves = Lists.newArrayList();
        @MessageField(name = "c_s")
        public int curStar;
        @MessageField(name = "t_s")
        public int totalStar;
    }

}
