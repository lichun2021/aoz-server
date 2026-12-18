package com.camelgames.doomsdayserver.messagepack.messages.rpc.batch3p2;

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
 * AOZ 1.3.885 DigOres / DigMaster (深渊挖矿) RPC Message Definitions.
 * Official action IDs: 970001 - 970007.
 */
public class RPCDigOres {

    public static class ViewDigNode extends MessageBase {
        @MessageField(name = "g")
        public Integer gid;

        @MessageField(name = "x")
        public Integer x;

        @MessageField(name = "y")
        public Integer y;

        @MessageField(name = "mh")
        public Integer maxHp;

        @MessageField(name = "ch")
        public Integer curHp;

        @MessageField(name = "c")
        public Boolean canClick;

        @MessageField(name = "r")
        public List<Reward> reward;
    }

    public static class ViewDigScoreReward extends MessageBase {
        @MessageField(name = "s")
        public Integer score;

        @MessageField(name = "sh")
        public Integer showType;

        @MessageField(name = "st")
        public Integer status;

        @MessageField(name = "i_n")
        public Boolean isNew;

        @MessageField(name = "r")
        public List<Reward> rewards;
    }

    public static class ViewDigDepthReward extends MessageBase {
        @MessageField(name = "d")
        public Integer depth;

        @MessageField(name = "st")
        public Integer status;

        @MessageField(name = "r")
        public List<Reward> rewards;
    }

    public static class ViewDigDetail extends MessageBase {
        @MessageField(name = "s")
        public Integer score;

        @MessageField(name = "d")
        public Integer depth;

        @MessageField(name = "b_tip")
        public Integer bpTip;

        @MessageField(name = "s_tip")
        public Integer scoreTip;

        @MessageField(name = "t_tip")
        public Integer taskTip;

        @MessageField(name = "d_tip")
        public Integer depthTip;

        @MessageField(name = "ntbd")
        public List<Integer> boxDepthList;

        @MessageField(name = "bp_new_tip")
        public Boolean isBpNew;

        @MessageField(name = "sc_new_tip")
        public Boolean isScNew;

        @MessageField(name = "s_r")
        public List<ViewDigScoreReward> scoreRewards;

        @MessageField(name = "d_r")
        public List<ViewDigDepthReward> depthRewards;
    }

    @MessageAction(action = RPCAction.digMasterPanel)
    public static class PanelRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.digMasterPanel)
    public static class PanelResponse extends ResponseMessage {
        @MessageField(name = "detail")
        public ViewDigDetail detail;

        @MessageField(name = "n_g")
        public Boolean needGuide;

        @MessageField(name = "fdc")
        public Integer fastDigCost;

        @MessageField(name = "fdp")
        public Integer fastDigDepth;

        @MessageField(name = "fds")
        public Integer fastDigScore;

        @MessageField(name = "fdm")
        public Integer fastDigMaxCount;

        @MessageField(name = "fdm_min")
        public Integer fastDigMinCount;

        @MessageField(name = "ps")
        public Integer pickaxeScore;

        @MessageField(name = "nodes")
        public List<ViewDigNode> nodes;
    }

    @MessageAction(action = RPCAction.digMasterRank)
    public static class RankRequest extends RequestMessage {
        @MessageField(name = "o_t")
        public Integer opType;
    }

    @MessageAction(action = RPCAction.digMasterRank)
    public static class RankResponse extends ResponseMessage {
        @MessageField(name = "top100")
        public List<ViewUserSimple> top100;

        @MessageField(name = "s_r")
        public ViewUserSimple selfRank;

        @MessageField(name = "rms")
        public Integer rankMinScore;
    }

    @MessageAction(action = RPCAction.digMasterClick)
    public static class ClickRequest extends RequestMessage {
        @MessageField(name = "x")
        public Integer x;

        @MessageField(name = "y")
        public Integer y;

        @MessageField(name = "g")
        public Integer gid;

        @MessageField(name = "c")
        public Integer count;
    }

    @MessageAction(action = RPCAction.digMasterClick)
    public static class ClickResponse extends ResponseMessage {
        @MessageField(name = "d")
        public ViewDigDetail detail;

        @MessageField(name = "nodes")
        public List<ViewDigNode> nodes;

        @MessageField(name = "r")
        public List<Reward> rewards;
    }

    @MessageAction(action = RPCAction.digMasterBp)
    public static class BpRequest extends RequestMessage {
        @MessageField(name = "o_t")
        public Integer opType;

        @MessageField(name = "gid")
        public Integer gid;
    }

    public static class ViewDigBpTier extends MessageBase {
        @MessageField(name = "exp")
        public Integer exp;

        @MessageField(name = "r")
        public List<Reward> rewards;

        @MessageField(name = "ar")
        public List<Reward> advRewards;

        @MessageField(name = "s")
        public Integer status;

        @MessageField(name = "as")
        public Integer advStatus;

        @MessageField(name = "i_n")
        public Boolean isNew;
    }

    public static class ViewDigBpTask extends MessageBase {
        @MessageField(name = "tg")
        public Integer taskId;

        @MessageField(name = "tt")
        public Integer taskType;

        @MessageField(name = "j")
        public Integer jumpId;

        @MessageField(name = "tc")
        public Integer targetCount;

        @MessageField(name = "desc")
        public String desc;

        @MessageField(name = "cc")
        public Integer curCount;

        @MessageField(name = "st")
        public Integer status;

        @MessageField(name = "sc")
        public Integer score;

        @MessageField(name = "rewards")
        public List<Reward> rewards;
    }

    @MessageAction(action = RPCAction.digMasterBp)
    public static class BpResponse extends ResponseMessage {
        @MessageField(name = "buy")
        public Boolean buy;

        @MessageField(name = "re")
        public Boolean hasRefund;

        @MessageField(name = "exp")
        public Integer exp;

        @MessageField(name = "confs")
        public List<ViewDigBpTier> confs;

        @MessageField(name = "tasks")
        public List<ViewDigBpTask> tasks;

        @MessageField(name = "ttl")
        public Long taskTimeLeft;

        @MessageField(name = "si")
        public List<Reward> specialShowIcon;

        @MessageField(name = "ss")
        public List<Reward> specialShowTop;

        @MessageField(name = "r")
        public List<Reward> rewards;

        @MessageField(name = "rewards")
        public List<Reward> rewardsList;

        @MessageField(name = "d")
        public ViewDigDetail detail;

        @MessageField(name = "detail")
        public ViewDigDetail detailObj;
    }

    @MessageAction(action = RPCAction.digMasterScoreReward)
    public static class ScoreRewardRequest extends RequestMessage {
        @MessageField(name = "s")
        public Integer score;
    }

    @MessageAction(action = RPCAction.digMasterScoreReward)
    public static class ScoreRewardResponse extends ResponseMessage {
        @MessageField(name = "d")
        public ViewDigDetail detail;

        @MessageField(name = "r")
        public List<Reward> rewards;
    }

    @MessageAction(action = RPCAction.digMasterDepthReward)
    public static class DepthRewardRequest extends RequestMessage {
        @MessageField(name = "d")
        public Integer depth;
    }

    @MessageAction(action = RPCAction.digMasterDepthReward)
    public static class DepthRewardResponse extends ResponseMessage {
        @MessageField(name = "d")
        public ViewDigDetail detail;

        @MessageField(name = "r")
        public List<Reward> rewards;
    }

    @MessageAction(action = RPCAction.digMasterRecordGuide)
    public static class RecordGuideRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.digMasterRecordGuide)
    public static class RecordGuideResponse extends ResponseMessage {
        @MessageField(name = "n_g")
        public Boolean needGuide;
    }
}
