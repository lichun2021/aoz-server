package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCAction;

/**
 * AOZ 1.3.885 ArmsRace (军备竞赛) RPC Message Definitions.
 * Official action IDs:
 *   971020 (ArmsRaceInfo)
 *   971021 (ArmsRaceScoreRewards)
 *   971022 (ArmsRaceBadgeBox)
 *   971023 (ArmsRaceDailyStage)
 */
public class RPCArmsRace {

    public static class ViewArmsRaceDayRewardConf extends MessageBase {
        @MessageField(name = "id")
        public Integer id;

        @MessageField(name = "score")
        public Integer score;

        @MessageField(name = "r")
        public List<Reward> rewards;

        @MessageField(name = "bc")
        public Integer badgeCount;

        @MessageField(name = "st")
        public Integer state;

        @MessageField(name = "bv")
        public Integer boxValue;
    }

    public static class ViewArmsRaceSche extends MessageBase {
        @MessageField(name = "t")
        public Integer type;

        @MessageField(name = "st")
        public Long startTime;

        @MessageField(name = "et")
        public Long endTime;
    }

    public static class ViewArmsRaceInfo extends MessageBase {
        @MessageField(name = "day")
        public Integer day;

        @MessageField(name = "t")
        public Integer type;

        @MessageField(name = "s")
        public Integer score;

        @MessageField(name = "set")
        public Long stageEndTime;

        @MessageField(name = "ico")
        public String icon;

        @MessageField(name = "srs")
        public List<ViewArmsRaceDayRewardConf> stageRewards;

        @MessageField(name = "sche")
        public List<ViewArmsRaceSche> schedule;
    }

    public static class ViewArmsRaceBadgeReward extends MessageBase {
        @MessageField(name = "s")
        public Integer state;

        @MessageField(name = "r")
        public List<Reward> rewards;

        @MessageField(name = "p")
        public Integer point;
    }

    public static class ViewArmsRaceTask extends MessageBase {
        @MessageField(name = "id")
        public Integer id;

        @MessageField(name = "ts")
        public Integer taskType;

        @MessageField(name = "icon")
        public String icon;

        @MessageField(name = "jump")
        public Integer jumpId;

        @MessageField(name = "so")
        public Integer score;

        @MessageField(name = "is_re")
        public Boolean isRecommend;

        @MessageField(name = "dc")
        public String desc;

        @MessageField(name = "lvl")
        public Integer level;
    }

    public static class ViewArmsRaceRankInfo extends MessageBase {
        @MessageField(name = "l_r")
        public List<ViewUserSimple> rankList;

        @MessageField(name = "r")
        public ViewUserSimple selfRank;
    }

    public static class ViewArmsRaceRankReward extends MessageBase {
        @MessageField(name = "st_r")
        public Integer startRank;

        @MessageField(name = "end_r")
        public Integer endRank;

        @MessageField(name = "rwds")
        public List<Reward> rewards;
    }

    @MessageAction(action = RPCAction.armsRaceInfo)
    public static class InfoRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.armsRaceInfo)
    public static class InfoResponse extends ResponseMessage {
        @MessageField(name = "bc")
        public Integer badgeCount;

        @MessageField(name = "et")
        public Long dayEndTime;

        @MessageField(name = "rr")
        public List<Integer> raceRange;

        @MessageField(name = "dinfo")
        public ViewArmsRaceInfo dinfo;

        @MessageField(name = "bbox")
        public List<ViewArmsRaceBadgeReward> badgeBoxes;

        @MessageField(name = "tasks")
        public List<ViewArmsRaceTask> tasks;

        @MessageField(name = "sdul")
        public List<ViewArmsRaceInfo> schedule;

        @MessageField(name = "rs")
        public ViewArmsRaceRankInfo rankInfo;

        @MessageField(name = "rr_conf")
        public List<ViewArmsRaceRankReward> rankRewards;
    }

    @MessageAction(action = RPCAction.armsRaceScoreRewards)
    public static class ScoreRewardsRequest extends RequestMessage {
        @MessageField(name = "s")
        public int score;
    }

    @MessageAction(action = RPCAction.armsRaceScoreRewards)
    public static class ScoreRewardsResponse extends ResponseMessage {
        @MessageField(name = "bc")
        public Integer badgeCount;

        @MessageField(name = "bbox")
        public List<ViewArmsRaceBadgeReward> badgeBoxes;

        @MessageField(name = "r")
        public List<Reward> rewards;
    }

    @MessageAction(action = RPCAction.armsRaceBadgeBox)
    public static class BadgeBoxRequest extends RequestMessage {
        @MessageField(name = "s")
        public int score;
    }

    @MessageAction(action = RPCAction.armsRaceBadgeBox)
    public static class BadgeBoxResponse extends ResponseMessage {
        @MessageField(name = "bbox")
        public List<ViewArmsRaceBadgeReward> badgeBoxes;

        @MessageField(name = "r")
        public List<Reward> rewards;
    }

    @MessageAction(action = RPCAction.armsRaceDailyStage)
    public static class DailyStageRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.armsRaceDailyStage)
    public static class DailyStageResponse extends ResponseMessage {
        @MessageField(name = "sdul")
        public List<ViewArmsRaceSche> schedule;
    }
}
