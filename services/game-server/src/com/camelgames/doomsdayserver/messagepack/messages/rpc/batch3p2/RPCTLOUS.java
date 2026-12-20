package com.camelgames.doomsdayserver.messagepack.messages.rpc.batch3p2;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

/**
 * AOZ 1.3.885 TLOUS / TLOUSChallenge / GLevel (末日求生闯关) RPC Message Definitions.
 * Official action IDs: 940070-940073, 940080-940084, 940090-940093.
 */
public class RPCTLOUS {

    @MessageAction(action = RPCAction.queryTLOUS)
    public static class QueryTLOUSRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.queryTLOUS)
    public static class QueryTLOUSResponse extends ResponseMessage {
        @MessageField(name = "fi")
        public List<Integer> entered;

        @MessageField(name = "pa")
        public List<Integer> passed;

        @MessageField(name = "re")
        public List<Integer> rewarded;
    }

    @MessageAction(action = RPCAction.startTLOUS)
    public static class StartTLOUSRequest extends RequestMessage {
        @MessageField(name = "t")
        public Integer task;
    }

    @MessageAction(action = RPCAction.startTLOUS)
    public static class StartTLOUSResponse extends ResponseMessage {
        @MessageField(name = "fi")
        public List<Integer> entered;
    }

    @MessageAction(action = RPCAction.passTLOUS)
    public static class PassTLOUSRequest extends RequestMessage {
        @MessageField(name = "t")
        public Integer task;
    }

    @MessageAction(action = RPCAction.passTLOUS)
    public static class PassTLOUSResponse extends ResponseMessage {
        @MessageField(name = "pa")
        public List<Integer> passed;

        @MessageField(name = "re")
        public List<Integer> rewarded;
    }

    @MessageAction(action = RPCAction.rewardTLOUS)
    public static class RewardTLOUSRequest extends RequestMessage {
        @MessageField(name = "t")
        public Integer task;
    }

    @MessageAction(action = RPCAction.rewardTLOUS)
    public static class RewardTLOUSResponse extends ResponseMessage {
        @MessageField(name = "re")
        public List<Integer> rewarded;

        @MessageField(name = "r")
        public List<Reward> rewards;

        @MessageField(name = "h_r")
        public Boolean hasReward;
    }

    @MessageAction(action = RPCAction.queryTLOUSChallenge)
    public static class QueryChallengeRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.queryTLOUSChallenge)
    public static class QueryChallengeResponse extends ResponseMessage {
        @MessageField(name = "pa")
        public List<Integer> passed;

        @MessageField(name = "re")
        public List<Integer> rewarded;

        @MessageField(name = "g_re")
        public List<Integer> groupRewarded;
    }

    @MessageAction(action = RPCAction.startTLOUSChallenge)
    public static class StartChallengeRequest extends RequestMessage {
        @MessageField(name = "t")
        public Integer task;
    }

    @MessageAction(action = RPCAction.startTLOUSChallenge)
    public static class StartChallengeResponse extends ResponseMessage {
        @MessageField(name = "pa")
        public List<Integer> passed;
    }

    @MessageAction(action = RPCAction.passTLOUSChallenge)
    public static class PassChallengeRequest extends RequestMessage {
        @MessageField(name = "t")
        public Integer task;
    }

    @MessageAction(action = RPCAction.passTLOUSChallenge)
    public static class PassChallengeResponse extends ResponseMessage {
        @MessageField(name = "pa")
        public List<Integer> passed;
    }

    @MessageAction(action = RPCAction.rewardTLOUSChallenge)
    public static class RewardChallengeRequest extends RequestMessage {
        @MessageField(name = "t")
        public Integer task;
    }

    @MessageAction(action = RPCAction.rewardTLOUSChallenge)
    public static class RewardChallengeResponse extends ResponseMessage {
        @MessageField(name = "re")
        public List<Integer> rewarded;

        @MessageField(name = "r")
        public List<Reward> rewards;
    }

    @MessageAction(action = RPCAction.rewardTLOUSChallengeGroup)
    public static class RewardChallengeGroupRequest extends RequestMessage {
        @MessageField(name = "t")
        public Integer task;
    }

    @MessageAction(action = RPCAction.rewardTLOUSChallengeGroup)
    public static class RewardChallengeGroupResponse extends ResponseMessage {
        @MessageField(name = "g_re")
        public List<Integer> groupRewarded;

        @MessageField(name = "r")
        public List<Reward> rewards;
    }

    @MessageAction(action = RPCAction.queryGLevel)
    public static class QueryGLevelRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.queryGLevel)
    public static class QueryGLevelResponse extends ResponseMessage {
        @MessageField(name = "fi")
        public List<Integer> entered;

        @MessageField(name = "pa")
        public List<Integer> passed;

        @MessageField(name = "re")
        public List<Integer> rewarded;
    }

    @MessageAction(action = RPCAction.startGLevel)
    public static class StartGLevelRequest extends RequestMessage {
        @MessageField(name = "t")
        public Integer task;
    }

    @MessageAction(action = RPCAction.startGLevel)
    public static class StartGLevelResponse extends ResponseMessage {
        @MessageField(name = "fi")
        public List<Integer> entered;
    }

    @MessageAction(action = RPCAction.passGLevel)
    public static class PassGLevelRequest extends RequestMessage {
        @MessageField(name = "t")
        public Integer task;
    }

    @MessageAction(action = RPCAction.passGLevel)
    public static class PassGLevelResponse extends ResponseMessage {
        @MessageField(name = "pa")
        public List<Integer> passed;
    }

    @MessageAction(action = RPCAction.rewardGLevel)
    public static class RewardGLevelRequest extends RequestMessage {
        @MessageField(name = "t")
        public Integer task;
    }

    @MessageAction(action = RPCAction.rewardGLevel)
    public static class RewardGLevelResponse extends ResponseMessage {
        @MessageField(name = "re")
        public List<Integer> rewarded;

        @MessageField(name = "r")
        public List<Reward> rewards;

        @MessageField(name = "h_r")
        public Boolean hasReward;
    }
}
