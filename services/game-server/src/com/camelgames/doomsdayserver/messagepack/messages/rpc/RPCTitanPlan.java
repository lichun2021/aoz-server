package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

/**
 * AOZ 1.3.885 TitanPlan (泰坦养成计划) RPC Message Definitions.
 * Official action IDs:
 *   730210 (QueryTitanPlan)
 *   730211 (SelectTitanPlan)
 *   730212 (TakeTitanPlanReward)
 *   730213 (TakeTitanPlanOneTimeReward)
 */
public class RPCTitanPlan {

    public static class ViewTitanPlanData extends MessageBase {
        @MessageField(name = "bought")
        public Integer bought;

        @MessageField(name = "sg")
        public Integer selectGid;

        @MessageField(name = "lg")
        public Integer lockGid;

        @MessageField(name = "frc")
        public Integer freeClaimed;

        @MessageField(name = "refunded")
        public Integer refunded;

        @MessageField(name = "fre")
        public List<Reward> freeRewards;

        @MessageField(name = "mask")
        public Integer claimedDaysMask;
    }

    @MessageAction(action = RPCAction.queryTitanPlan)
    public static class QueryRequest extends RequestMessage {
        @MessageField(name = "aid")
        public long actId;
    }

    @MessageAction(action = RPCAction.queryTitanPlan)
    public static class QueryResponse extends ResponseMessage {
        @MessageField(name = "data")
        public ViewTitanPlanData data;
    }

    @MessageAction(action = RPCAction.selectTitanPlan)
    public static class SelectRequest extends RequestMessage {
        @MessageField(name = "gid")
        public int packGid;
    }

    @MessageAction(action = RPCAction.selectTitanPlan)
    public static class SelectResponse extends ResponseMessage {
        @MessageField(name = "data")
        public ViewTitanPlanData data;
    }

    @MessageAction(action = RPCAction.takeTitanPlanReward)
    public static class TakeRewardRequest extends RequestMessage {
        @MessageField(name = "all")
        public int claimAll;

        @MessageField(name = "day")
        public int day;
    }

    @MessageAction(action = RPCAction.takeTitanPlanReward)
    public static class TakeRewardResponse extends ResponseMessage {
        @MessageField(name = "r")
        public List<Reward> rewards;

        @MessageField(name = "data")
        public ViewTitanPlanData data;
    }

    @MessageAction(action = RPCAction.takeTitanPlanOneTimeReward)
    public static class TakeOneTimeRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.takeTitanPlanOneTimeReward)
    public static class TakeOneTimeResponse extends ResponseMessage {
        @MessageField(name = "r")
        public List<Reward> rewards;

        @MessageField(name = "data")
        public ViewTitanPlanData data;
    }
}
