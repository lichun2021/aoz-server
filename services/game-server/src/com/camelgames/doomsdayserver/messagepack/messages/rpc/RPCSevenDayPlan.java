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
 * AOZ 1.3.885 SevenDayPlan (七日计划) RPC Message Definitions.
 * Official action IDs:
 *   971700 (QuerySevenDayPlan)
 *   971701 (SevenDayPlanReward)
 *   971702 (SevenDayPlanChallengeMarch)
 *   971703 (SevenDayPlanChallengeView)
 */
public class RPCSevenDayPlan {

    public static class ViewSevenDayPlanConf extends MessageBase {
        @MessageField(name = "bc")
        public String bgChallenge;

        @MessageField(name = "bt")
        public String bgTask;

        @MessageField(name = "ci")
        public String challengeIcon;

        @MessageField(name = "dd")
        public Integer durationDays;

        @MessageField(name = "ic")
        public String icon;

        @MessageField(name = "pi")
        public Integer pointItemId;

        @MessageField(name = "pic")
        public String pointItemIcon;

        @MessageField(name = "pl")
        public Integer pointItemLevel;

        @MessageField(name = "po")
        public String pointIcon;

        @MessageField(name = "sh")
        public Integer skinHeroId;

        @MessageField(name = "td")
        public Integer totalDays;

        @MessageField(name = "vh")
        public Integer videoHeroId;

        @MessageField(name = "h_id")
        public Integer heroId;
    }

    public static class ViewSevenDayTask extends MessageBase {
        @MessageField(name = "c")
        public Boolean completed;

        @MessageField(name = "c1")
        public Integer cond1;

        @MessageField(name = "d")
        public Integer day;

        @MessageField(name = "g")
        public Integer group;

        @MessageField(name = "gd")
        public String groupDesc;

        @MessageField(name = "i")
        public Integer idx;

        @MessageField(name = "j")
        public Integer jumpId;

        @MessageField(name = "p")
        public Integer progress;

        @MessageField(name = "r")
        public List<Reward> rewards;

        @MessageField(name = "rd")
        public Boolean rewarded;

        @MessageField(name = "t")
        public Integer taskType;

        @MessageField(name = "tg")
        public Integer target;

        @MessageField(name = "tt")
        public String taskText;

        @MessageField(name = "gt")
        public String groupText;
    }

    public static class ViewSevenDayTaskGroup extends MessageBase {
        @MessageField(name = "gt")
        public String groupText;

        @MessageField(name = "t")
        public List<ViewSevenDayTask> tasks;
    }

    public static class ViewSevenDayTaskDay extends MessageBase {
        @MessageField(name = "d")
        public Integer day;

        @MessageField(name = "g")
        public List<ViewSevenDayTaskGroup> groups;
    }

    public static class ViewSevenDayStage extends MessageBase {
        @MessageField(name = "i")
        public Integer idx;

        @MessageField(name = "r")
        public List<Reward> baseRewards;

        @MessageField(name = "rb")
        public Boolean rewardedBase;

        @MessageField(name = "rvp")
        public Boolean rewardedVip;

        @MessageField(name = "s")
        public Integer score;

        @MessageField(name = "st")
        public Integer stage;

        @MessageField(name = "vl")
        public Integer vipLevel;

        @MessageField(name = "vr")
        public List<Reward> vipRewards;
    }

    public static class ViewSevenDayChallenge extends MessageBase {
        @MessageField(name = "d")
        public String desc;

        @MessageField(name = "i")
        public Integer idx;

        @MessageField(name = "k")
        public Boolean killed;

        @MessageField(name = "mg")
        public Integer monsterGid;

        @MessageField(name = "ml")
        public Integer monsterLevel;

        @MessageField(name = "mt")
        public Long monsterTime;

        @MessageField(name = "n")
        public Integer nextIdx;

        @MessageField(name = "r")
        public List<Reward> rewards;

        @MessageField(name = "rd")
        public Boolean rewarded;

        @MessageField(name = "cs")
        public List<Integer> challengeSkins;
    }

    public static class ViewSevenDayPlanData extends MessageBase {
        @MessageField(name = "act")
        public Boolean activated;

        @MessageField(name = "at")
        public Long activateTime;

        @MessageField(name = "cd")
        public Integer currentDay;

        @MessageField(name = "et")
        public Long endTime;

        @MessageField(name = "hm")
        public Boolean hasMonster;

        @MessageField(name = "ms")
        public Boolean mailSent;

        @MessageField(name = "s")
        public Integer score;

        @MessageField(name = "cp")
        public String challengeTip;

        @MessageField(name = "dt")
        public List<ViewSevenDayTaskDay> dailyTasks;

        @MessageField(name = "sr")
        public List<ViewSevenDayStage> stageRewards;

        @MessageField(name = "cc")
        public List<ViewSevenDayChallenge> challengeChain;

        @MessageField(name = "cr")
        public Boolean challengeRwd;
    }

    @MessageAction(action = RPCAction.querySevenDayPlan)
    public static class QueryRequest extends RequestMessage {
        @MessageField(name = "aid")
        public Long actId;
    }

    @MessageAction(action = RPCAction.querySevenDayPlan)
    public static class QueryResponse extends ResponseMessage {
        @MessageField(name = "conf")
        public ViewSevenDayPlanConf conf;

        @MessageField(name = "data")
        public ViewSevenDayPlanData data;
    }

    @MessageAction(action = RPCAction.sevenDayPlanReward)
    public static class RewardRequest extends RequestMessage {
        @MessageField(name = "type")
        public int type;

        @MessageField(name = "param")
        public List<Integer> param;
    }

    @MessageAction(action = RPCAction.sevenDayPlanReward)
    public static class RewardResponse extends ResponseMessage {
        @MessageField(name = "s")
        public Integer score;

        @MessageField(name = "r")
        public List<Reward> rewards;
    }

    @MessageAction(action = RPCAction.sevenDayPlanChallengeMarch)
    public static class ChallengeMarchRequest extends RequestMessage {
        @MessageField(name = "lv")
        public int challengeLevel;
    }

    @MessageAction(action = RPCAction.sevenDayPlanChallengeMarch)
    public static class ChallengeMarchResponse extends ResponseMessage {
        @MessageField(name = "to_x")
        public Integer toX;

        @MessageField(name = "to_y")
        public Integer toY;

        @MessageField(name = "killed")
        public Boolean killed;
    }

    @MessageAction(action = RPCAction.sevenDayPlanChallengeView)
    public static class ChallengeViewRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.sevenDayPlanChallengeView)
    public static class ChallengeViewResponse extends ResponseMessage {
        @MessageField(name = "cc")
        public List<ViewSevenDayChallenge> challengeChain;

        @MessageField(name = "sh")
        public Integer skinHeroId;

        @MessageField(name = "h_id")
        public Integer heroId;
    }
}
