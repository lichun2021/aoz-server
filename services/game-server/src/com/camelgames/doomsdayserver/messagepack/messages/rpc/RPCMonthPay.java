package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

/**
 * AOZ 1.3.885 MonthPay (SignInRecharge) RPC Message Definitions.
 * Official action IDs: 930241 (MonthPayPanel), 930242 (MonthPaySign), 930243 (MonthPayFreeChest).
 */
public class RPCMonthPay {

    @MessageAction(action = RPCAction.monthPayPanel)
    public static class PanelRequest extends RequestMessage {
        @MessageField(name = "a_i")
        public long actId;
    }

    @MessageAction(action = RPCAction.monthPayPanel)
    public static class PanelResponse extends ResponseMessage {
        @MessageField(name = "d")
        public Integer signDays;

        @MessageField(name = "can_d")
        public Integer canSignDay;

        @MessageField(name = "p")
        public Integer processDay;

        @MessageField(name = "g")
        public Integer rewardIndex;

        @MessageField(name = "tl")
        public Long leftTime;

        @MessageField(name = "t_p_b")
        public Integer todayPackBought;

        @MessageField(name = "fc")
        public Integer freeChestClaimed;

        @MessageField(name = "l_p_i")
        public Integer lastPackGid;

        @MessageField(name = "dr")
        public List<Reward> dailyRewards;
    }

    @MessageAction(action = RPCAction.monthPaySign)
    public static class SignRequest extends RequestMessage {
        @MessageField(name = "a_i")
        public long actId;
    }

    @MessageAction(action = RPCAction.monthPaySign)
    public static class SignResponse extends ResponseMessage {
        @MessageField(name = "d")
        public Integer signDays;

        @MessageField(name = "can_d")
        public Integer canSignDay;

        @MessageField(name = "p")
        public Integer processDay;

        @MessageField(name = "g")
        public Integer rewardIndex;

        @MessageField(name = "tl")
        public Long leftTime;

        @MessageField(name = "fc")
        public Integer freeChestClaimed;

        @MessageField(name = "rw")
        public List<Reward> rewards;
    }

    @MessageAction(action = RPCAction.monthPayFreeChest)
    public static class FreeChestRequest extends RequestMessage {
        @MessageField(name = "a_i")
        public long actId;
    }

    @MessageAction(action = RPCAction.monthPayFreeChest)
    public static class FreeChestResponse extends ResponseMessage {
        @MessageField(name = "fc")
        public Integer freeChestClaimed;

        @MessageField(name = "rw")
        public List<Reward> rewards;
    }
}
