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

public class RPCFifthAnniversaryBpTakeReward {

    @MessageAction(action = RPCAction.fifthAnniversaryBpTakeReward)
    public static class Request extends RequestMessage {

        @MessageField(name = "d")
        public int day; // 一键领取，不包括补签

    }

    @MessageAction(action = RPCAction.fifthAnniversaryBpTakeReward)
    public static class Response extends ResponseMessage {

        @MessageField(name = "v_bp_l", comments = "签到奖励")
        public List<ViewFifthAnniversaryBpReward> viewBpLists = Lists.newArrayList();

        @MessageField(name = "s_r_r")
        public List<Reward> showReceiveRewards;

        @MessageField(name = "s_c_d", comments = "当前签到的天数")
        public Integer signCurrentDay;
    }
}
