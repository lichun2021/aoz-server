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
 * AOZ 1.3.885 AllianceCumulativeRecharge (联盟累充) RPC Message Definitions.
 * Official action IDs: 971600 - 971603.
 */
public class RPCAllianceCumulativeRecharge {

    public static class ViewAllianceReward extends MessageBase {
        @MessageField(name = "al")
        public Integer level;

        @MessageField(name = "ap")
        public Integer alliancePoints;

        @MessageField(name = "bg")
        public Integer boostGid;

        @MessageField(name = "st")
        public Integer status; // 0=locked, 1=claimable, 2=claimed

        @MessageField(name = "nw")
        public Boolean isNew;

        @MessageField(name = "sh")
        public Boolean show;

        @MessageField(name = "rw")
        public List<Reward> rewards;
    }

    public static class ViewUserReward extends MessageBase {
        @MessageField(name = "u_p")
        public Integer userPoints;

        @MessageField(name = "st")
        public Integer status; // 0=locked, 1=claimable, 2=claimed

        @MessageField(name = "nw")
        public Boolean isNew;

        @MessageField(name = "sh")
        public Boolean show;

        @MessageField(name = "u_r")
        public List<Reward> rewards;
    }

    public static class ViewRankUser extends MessageBase {
        @MessageField(name = "id")
        public Long id;

        @MessageField(name = "uid")
        public Long uid;

        @MessageField(name = "nick")
        public String nick;

        @MessageField(name = "crs")
        public Integer score;

        @MessageField(name = "nn_eff")
        public Integer nameEffect;

        @MessageField(name = "th")
        public Integer likesCount;
    }

    @MessageAction(action = RPCAction.queryAllianceCumulativeRecharge)
    public static class QueryRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.queryAllianceCumulativeRecharge)
    public static class QueryResponse extends ResponseMessage {
        @MessageField(name = "a_l")
        public Integer allianceLevel;

        @MessageField(name = "a_s")
        public Integer allianceScore;

        @MessageField(name = "p_s")
        public Integer personalScore;

        @MessageField(name = "a_t_s")
        public Integer allianceTotalScore;

        @MessageField(name = "rate")
        public Integer rate;

        @MessageField(name = "ol")
        public Integer openLevel;

        @MessageField(name = "h_b")
        public Integer cityGid;

        @MessageField(name = "f_b")
        public Integer flagGid;

        @MessageField(name = "rw")
        public List<ViewAllianceReward> allianceRewards;

        @MessageField(name = "urw")
        public List<ViewUserReward> userRewards;
    }

    @MessageAction(action = RPCAction.claimAllianceCumulativeRechargeReward)
    public static class ClaimRequest extends RequestMessage {
        @MessageField(name = "lv")
        public Integer level;

        @MessageField(name = "pa")
        public Integer param; // 1=alliance, 2=personal
    }

    @MessageAction(action = RPCAction.claimAllianceCumulativeRechargeReward)
    public static class ClaimResponse extends ResponseMessage {
        @MessageField(name = "rw")
        public List<Reward> rewards;
    }

    @MessageAction(action = RPCAction.queryAllianceCumulativeRechargeRank)
    public static class RankRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.queryAllianceCumulativeRechargeRank)
    public static class RankResponse extends ResponseMessage {
        @MessageField(name = "ranks")
        public List<ViewRankUser> ranks;

        @MessageField(name = "s")
        public ViewRankUser self;

        @MessageField(name = "sts")
        public List<Boolean> thumbStatuses;

        @MessageField(name = "ths")
        public List<Integer> thumbCounts;

        @MessageField(name = "bo")
        public Double buffBonus;

        @MessageField(name = "num")
        public Integer count;
    }

    @MessageAction(action = RPCAction.allianceCumulativeRechargeRankThumb)
    public static class ThumbRequest extends RequestMessage {
        @MessageField(name = "tid")
        public Long thumbUserId;
    }

    @MessageAction(action = RPCAction.allianceCumulativeRechargeRankThumb)
    public static class ThumbResponse extends ResponseMessage {
        @MessageField(name = "rw")
        public List<Reward> rewards;
    }
}
