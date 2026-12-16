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
 * AOZ 1.3.885 NewServerSign (signinbp) RPC Message Definitions.
 * Official action IDs:
 *   830030 (QueryNewServerSign)
 *   830031 (ClaimNewServerSign)
 */
public class RPCNewServerSign {

    public static class ViewNewServerSignDay extends MessageBase {
        @MessageField(name = "d")
        public Integer day;

        @MessageField(name = "r")
        public List<Reward> freeRewards;

        @MessageField(name = "r_s")
        public Integer freeRewardState; // 1=locked, 2=claimable, 3=claimed

        @MessageField(name = "p_r")
        public List<Reward> paidRewards;

        @MessageField(name = "p_r_s")
        public Integer paidRewardState; // 1=locked, 2=claimable, 3=claimed
    }

    @MessageAction(action = RPCAction.queryNewServerSign)
    public static class QueryRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.queryNewServerSign)
    public static class QueryResponse extends ResponseMessage {
        @MessageField(name = "u_p")
        public Boolean unlockPayment;

        @MessageField(name = "s_d")
        public List<Integer> resignDays;

        @MessageField(name = "v_n_s")
        public List<ViewNewServerSignDay> viewList;

        @MessageField(name = "s_r")
        public List<Reward> payRewards;

        @MessageField(name = "s_c_r")
        public List<Reward> signRewards;
    }

    @MessageAction(action = RPCAction.claimNewServerSign)
    public static class ClaimRequest extends RequestMessage {
        @MessageField(name = "s_d")
        public Integer signDay;
    }

    @MessageAction(action = RPCAction.claimNewServerSign)
    public static class ClaimResponse extends ResponseMessage {
        @MessageField(name = "u_p")
        public Boolean unlockPayment;

        @MessageField(name = "s_d")
        public List<Integer> resignDays;

        @MessageField(name = "v_n_s")
        public List<ViewNewServerSignDay> viewList;

        @MessageField(name = "s_c_r")
        public List<Reward> showRewards;

        @MessageField(name = "s_r_r")
        public List<Reward> rewardList;
    }
}
