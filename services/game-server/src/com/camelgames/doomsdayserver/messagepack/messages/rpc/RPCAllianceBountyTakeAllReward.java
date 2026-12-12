package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAllianceBountyPersonalMilestone;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

import java.util.List;

public class RPCAllianceBountyTakeAllReward {
    @MessageAction(action= RPCAction.allianceBountyTakeAllReward)
    public static class Request extends RequestMessage {
        
    }

    @MessageAction(action=RPCAction.allianceBountyTakeAllReward)
    public static class Response extends ResponseMessage {
        @MessageField(name = "view_r", comments = "本次一键领取的奖励项")
        public List<ViewAllianceBountyPersonalMilestone> rewards;
        @MessageField(name = "r", comments = "一键领取的奖励")
        public List<Reward> allRewards;
    }
}
