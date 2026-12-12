package com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewStageReward;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

import java.util.List;

public class RPCSWQueryPayScore {
    @MessageAction(action = RPCAction.swQueryPayScore)
    public static class Request extends CrossRequestMessage {

    }

    @MessageAction(action = RPCAction.swQueryPayScore)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "t")
        public List<ViewStageReward> tasks = Lists.newArrayList();
        @MessageField(name = "s")
        public int score;
        @MessageField(name = "u_pay_r_tip", comments = "支付累计宝箱提示")
        public Boolean userPayRewardTip;
    }
}
