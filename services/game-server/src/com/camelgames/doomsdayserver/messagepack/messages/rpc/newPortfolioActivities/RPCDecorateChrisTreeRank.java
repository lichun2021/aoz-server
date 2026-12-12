package com.camelgames.doomsdayserver.messagepack.messages.rpc.newPortfolioActivities;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewRankInfo;

public class RPCDecorateChrisTreeRank {
    @MessageAction(action = RPCAction.decorateChrisTreeRank)
    public static class Request extends RequestMessage {

        @MessageField(name = "act_id", comments = "活动id")
        public Long activityId;

        @MessageField(name = "t", comments = "1:联盟排行 2：个人排行")
        public int type;

    }

    @MessageAction(action = RPCAction.decorateChrisTreeRank)
    public static class Response extends ResponseMessage {

        @MessageField(name = "i")
        public ViewRankInfo info = new ViewRankInfo();

    }
}
