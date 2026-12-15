package com.camelgames.doomsdayserver.messagepack.messages.rpc.batch3p0;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

/**
 * AOZ 1.3.885 GiveFlower MileStone Query (63101).
 * Note: 63100 and 63102-63112 are already registered by FifthAnniversaryActivityHandler.
 */
public class RPCGiveFlowerMileStone {

    public static class ViewMilestoneItem extends MessageBase {
        @MessageField(name = "s")
        public Integer status; // 1=claimable, 2=claimed, 3=locked

        @MessageField(name = "l")
        public Integer level;

        @MessageField(name = "l_r")
        public List<Reward> rewards;

        @MessageField(name = "i_n")
        public Boolean isNew;

        @MessageField(name = "s_r")
        public List<Reward> shineRewards;
    }

    public static class ViewLevelReward extends MessageBase {
        @MessageField(name = "c_l")
        public Integer currentLevel;

        @MessageField(name = "b_n")
        public Integer currentFullExp;

        @MessageField(name = "c_n")
        public Integer currentExp;

        @MessageField(name = "v_t")
        public List<ViewMilestoneItem> list;
    }

    @MessageAction(action = RPCAction.fifthAnniversaryGiveFlowerMileStone)
    public static class Request extends RequestMessage {
    }

    @MessageAction(action = RPCAction.fifthAnniversaryGiveFlowerMileStone)
    public static class Response extends ResponseMessage {
        @MessageField(name = "m_s")
        public ViewLevelReward mileStone;
    }
}
