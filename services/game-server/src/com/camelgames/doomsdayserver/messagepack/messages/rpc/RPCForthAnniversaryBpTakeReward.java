package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewFourthAnniversaryBpReward;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

import java.util.List;

public class RPCForthAnniversaryBpTakeReward {

    @MessageAction(action = RPCAction.forthAnniversaryBpTakeReward)
    public static class Request extends RequestMessage {
        @MessageField(name = "lv")
        public int level;
        @MessageField(name = "is_adv", comments = "是否为高级奖励")
        public boolean isAdvanced;
    }

    @MessageAction(action = RPCAction.forthAnniversaryBpTakeReward)
    public static class Response extends ResponseMessage {
        @MessageField(name = "r_l")
        public List<Reward> rewardList;
        @MessageField(name = "v_bp")
        public ViewFourthAnniversaryBpReward viewBpReward;
    }
}
