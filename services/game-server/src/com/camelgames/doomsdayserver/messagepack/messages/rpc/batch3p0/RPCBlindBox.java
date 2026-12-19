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
 * AOZ 1.3.885 BlindBox (幸运盲盒) RPC Message Definitions.
 * Official action IDs: 971221 - 971227.
 */
public class RPCBlindBox {

    public static class ViewBlindBoxGrid extends MessageBase {
        @MessageField(name = "id")
        public Integer id;

        @MessageField(name = "x")
        public Integer x;

        @MessageField(name = "y")
        public Integer y;

        @MessageField(name = "c")
        public Integer color;

        @MessageField(name = "s")
        public Integer status;

        @MessageField(name = "et")
        public Integer effectType;
    }

    public static class ViewBlindBoxMilestone extends MessageBase {
        @MessageField(name = "id")
        public Integer id;

        @MessageField(name = "s_id")
        public Integer scoreId;

        @MessageField(name = "p2")
        public Integer point;

        @MessageField(name = "s")
        public Integer status; // 0=locked, 1=claimable, 2=claimed

        @MessageField(name = "r")
        public List<Reward> rewards;

        @MessageField(name = "stip")
        public Boolean specialTip;
    }

    public static class ViewBlindBoxBox extends MessageBase {
        @MessageField(name = "id")
        public Integer id;

        @MessageField(name = "c")
        public Integer count;

        @MessageField(name = "res")
        public String iconRes;

        @MessageField(name = "r")
        public List<Reward> rewards;

        @MessageField(name = "tag")
        public Integer tag;

        @MessageField(name = "prob")
        public Integer prob;
    }

    public static class ViewBlindBoxEliminate extends MessageBase {
        @MessageField(name = "t")
        public Integer resultType;

        @MessageField(name = "s")
        public Integer score;

        @MessageField(name = "box_r")
        public Integer boxId;

        @MessageField(name = "group")
        public List<ViewBlindBoxGrid> group;
    }

    public static class ViewBlindBoxRankUser extends MessageBase {
        @MessageField(name = "uid")
        public Long uid;

        @MessageField(name = "id")
        public Long id;

        @MessageField(name = "nick")
        public String nick;

        @MessageField(name = "s_id")
        public Integer serverId;

        @MessageField(name = "c_r_i")
        public Integer rankIndex;

        @MessageField(name = "c_r_s")
        public Integer score;
    }

    public static class ViewBlindBoxCrossRank extends MessageBase {
        @MessageField(name = "l_r")
        public List<ViewBlindBoxRankUser> list;

        @MessageField(name = "r")
        public ViewBlindBoxRankUser self;
    }

    @MessageAction(action = RPCAction.blindBoxQueryInfo)
    public static class QueryRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.blindBoxQueryInfo)
    public static class QueryResponse extends ResponseMessage {
        @MessageField(name = "c")
        public Integer luckyColor;

        @MessageField(name = "ts")
        public Integer totalScore;

        @MessageField(name = "f_r_c")
        public Integer minCostCount;

        @MessageField(name = "r_m_s")
        public Integer rankMinScore;

        @MessageField(name = "grids")
        public List<ViewBlindBoxGrid> grids;

        @MessageField(name = "ms")
        public List<ViewBlindBoxMilestone> milestones;

        @MessageField(name = "boxes")
        public List<ViewBlindBoxBox> boxes;

        @MessageField(name = "b_r")
        public List<Reward> boxRewardRecord;
    }

    @MessageAction(action = RPCAction.blindBoxSetColor)
    public static class SetColorRequest extends RequestMessage {
        @MessageField(name = "c")
        public Integer color;
    }

    @MessageAction(action = RPCAction.blindBoxSetColor)
    public static class SetColorResponse extends ResponseMessage {
        @MessageField(name = "c")
        public Integer luckyColor;
    }

    @MessageAction(action = RPCAction.blindBoxFillGrid)
    public static class FillGridRequest extends RequestMessage {
        @MessageField(name = "num")
        public Integer num;
    }

    @MessageAction(action = RPCAction.blindBoxFillGrid)
    public static class FillGridResponse extends ResponseMessage {
        @MessageField(name = "c")
        public Integer luckyColor;

        @MessageField(name = "ts")
        public Integer totalScore;

        @MessageField(name = "add_s")
        public Integer addScore;

        @MessageField(name = "f_r_c")
        public Integer minCostCount;

        @MessageField(name = "grids")
        public List<ViewBlindBoxGrid> grids;

        @MessageField(name = "filled")
        public List<ViewBlindBoxGrid> filled;

        @MessageField(name = "eli")
        public List<ViewBlindBoxEliminate> eliminates;

        @MessageField(name = "ms")
        public List<ViewBlindBoxMilestone> milestones;

        @MessageField(name = "boxes")
        public List<ViewBlindBoxBox> boxes;

        @MessageField(name = "add_boxes")
        public List<ViewBlindBoxBox> addBoxes;

        @MessageField(name = "b_r")
        public List<Reward> boxRewardRecord;
    }

    @MessageAction(action = RPCAction.blindBoxMilestoneReward)
    public static class MilestoneRewardRequest extends RequestMessage {
        @MessageField(name = "p")
        public Integer point;
    }

    @MessageAction(action = RPCAction.blindBoxMilestoneReward)
    public static class MilestoneRewardResponse extends ResponseMessage {
        @MessageField(name = "ms")
        public List<ViewBlindBoxMilestone> milestones;

        @MessageField(name = "r")
        public List<Reward> rewards;
    }

    @MessageAction(action = RPCAction.blindBoxCrossRank)
    public static class CrossRankRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.blindBoxCrossRank)
    public static class CrossRankResponse extends ResponseMessage {
        @MessageField(name = "rank")
        public ViewBlindBoxCrossRank rank;
    }

    @MessageAction(action = RPCAction.blindBoxUpdateCrossScore)
    public static class UpdateCrossScoreRequest extends RequestMessage {
        @MessageField(name = "s")
        public Integer score;
    }

    @MessageAction(action = RPCAction.blindBoxUpdateCrossScore)
    public static class UpdateCrossScoreResponse extends ResponseMessage {
        @MessageField(name = "ts")
        public Integer totalScore;
    }

    @MessageAction(action = RPCAction.blindBoxOpenRewardBox)
    public static class OpenRewardBoxRequest extends RequestMessage {
        @MessageField(name = "id")
        public Integer id;
    }

    @MessageAction(action = RPCAction.blindBoxOpenRewardBox)
    public static class OpenRewardBoxResponse extends ResponseMessage {
        @MessageField(name = "r")
        public List<Reward> rewards;

        @MessageField(name = "boxes")
        public List<ViewBlindBoxBox> boxes;

        @MessageField(name = "b_r")
        public List<Reward> boxRewardRecord;
    }

    // ==================== MultipleConsumeBpPanel (89621) ====================

    public static class ViewMultipleConsumeBpLevel extends MessageBase {
        @MessageField(name = "lv")
        public Integer level;

        @MessageField(name = "xp")
        public Integer needExp;

        @MessageField(name = "f_s")
        public Integer freeState; // 1:未完成 2:已完成可领 3:已领奖

        @MessageField(name = "bp_1_s")
        public Integer bp1State;

        @MessageField(name = "bp_2_s")
        public Integer bp2State;

        @MessageField(name = "f_r")
        public List<Reward> freeRewards;

        @MessageField(name = "bp_1_r")
        public List<Reward> bp1Rewards;

        @MessageField(name = "bp_2_r")
        public List<Reward> bp2Rewards;
    }

    public static class ViewMultipleConsumeJump extends MessageBase {
        @MessageField(name = "jump")
        public Integer jump;

        @MessageField(name = "des")
        public String des;
    }

    @MessageAction(action = RPCAction.multipleConsumeBpPanel)
    public static class MultipleConsumeBpPanelRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.multipleConsumeBpPanel)
    public static class MultipleConsumeBpPanelResponse extends ResponseMessage {
        @MessageField(name = "xp")
        public Integer exp;

        @MessageField(name = "lv")
        public Integer curLevel;

        @MessageField(name = "b_bp_1")
        public Boolean hasBuyBp1;

        @MessageField(name = "b_bp_2")
        public Boolean hasBuyBp2;

        @MessageField(name = "c_gid")
        public Integer cultivateItemGid;

        @MessageField(name = "c_gid_c")
        public List<ViewMultipleConsumeJump> jumpActivityData;

        @MessageField(name = "lvs")
        public List<ViewMultipleConsumeBpLevel> levels;
    }
}
