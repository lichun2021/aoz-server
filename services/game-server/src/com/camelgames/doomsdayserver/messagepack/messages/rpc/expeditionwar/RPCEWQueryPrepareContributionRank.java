package com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewExpeditionWarPrepareRank;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

import java.util.List;

public class RPCEWQueryPrepareContributionRank {

    @MessageAction(action = RPCAction.ewQueryPrepareContributionRank)
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.ewQueryPrepareContributionRank)
    public static class Response extends ResponseMessage {

        @MessageField(name = "v_r")
        public List<ViewExpeditionWarPrepareRank> viewRank;

        @MessageField(name="a_r", comments="积分加成（千分比）")
        public Integer addRate;
    }
}
