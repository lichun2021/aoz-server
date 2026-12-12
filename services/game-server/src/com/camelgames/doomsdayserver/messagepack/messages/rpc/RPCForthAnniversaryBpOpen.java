package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewFourthAnniversaryBpReward;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

import java.util.List;

public class RPCForthAnniversaryBpOpen {

    @MessageAction(action = RPCAction.forthAnniversaryBpOpen)
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.forthAnniversaryBpOpen)
    public static class Response extends ResponseMessage {
        @MessageField(name = "v_bp_r_l")
        public List<ViewFourthAnniversaryBpReward> viewBpRewardList;
        @MessageField(name = "lv")
        public int level;
        @MessageField(name = "exp")
        public int exp;
        @MessageField(name = "max_exp")
        public int maxExp;
        @MessageField(name = "unlock")
        public boolean unlock;
        @MessageField(name = "show_r")
        public List<Reward> showReward;
    }
}
