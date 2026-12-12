package com.camelgames.doomsdayserver.messagepack.messages.rpc.fifthAnniversary;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.fifthAnniversary.ViewFifthAnniversaryBpReward;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

import java.util.List;

public class RPCFifthAnniversaryBp {

    @MessageAction(action = RPCAction.fifthAnniversaryBp)
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.fifthAnniversaryBp)
    public static class Response extends ResponseMessage {

        @MessageField(name = "v_bp_l", comments = "签到奖励")
        public List<ViewFifthAnniversaryBpReward> viewBpLists = Lists.newArrayList();

        @MessageField(name = "c_d", comments = "当前天数")
        public Integer currentDay;

        @MessageField(name = "s_c_d", comments = "当前签到的天数")
        public Integer signCurrentDay;

        @MessageField(name = "s_c", comments = "补签消耗")
        public Integer signCost;

        @MessageField(name = "u_p", comments = "是否解锁付费")
        public Boolean unlockPayment;

        @MessageField(name = "re", comments = "是否退过款")
        public Boolean refund;

        @MessageField(name = "s_r", comments = "奖励展示")
        public List<Reward> showRewards;
    }
}
