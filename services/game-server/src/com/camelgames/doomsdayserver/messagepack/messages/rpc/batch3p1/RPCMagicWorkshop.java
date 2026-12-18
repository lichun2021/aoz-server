package com.camelgames.doomsdayserver.messagepack.messages.rpc.batch3p1;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

/**
 * AOZ 1.3.885 MagicWorkshop (魔法工坊) RPC Message Definitions.
 * Official action IDs: 971350 - 971358.
 */
public class RPCMagicWorkshop {

    public static class ViewMergeGameCell extends MessageBase {
        @MessageField(name = "gid")
        public Integer gid;

        @MessageField(name = "lvl")
        public Integer lvl;

        @MessageField(name = "r")
        public List<Reward> rewards;

        @MessageField(name = "sta")
        public Integer status;

        @MessageField(name = "x")
        public Integer x;

        @MessageField(name = "y")
        public Integer y;
    }

    public static class ViewMergeGameOrder extends MessageBase {
        @MessageField(name = "id")
        public Integer id;

        @MessageField(name = "qua")
        public Integer quality;

        @MessageField(name = "score")
        public Integer score;

        @MessageField(name = "sta")
        public Integer status;

        @MessageField(name = "tar")
        public List<Integer> target;
    }

    public static class ViewMergeGameScoreReward extends MessageBase {
        @MessageField(name = "new")
        public String dNew;

        @MessageField(name = "r")
        public List<Reward> rewards;

        @MessageField(name = "s")
        public Integer score;

        @MessageField(name = "st")
        public Integer status;
    }

    public static class ViewMergeGameItemReward extends MessageBase {
        @MessageField(name = "g")
        public Integer gid;

        @MessageField(name = "lvl")
        public Integer level;

        @MessageField(name = "status")
        public Integer status;
    }

    public static class ViewMergeGameDetail extends MessageBase {
        @MessageField(name = "b_tip")
        public Integer bpTip;

        @MessageField(name = "i_rds")
        public List<ViewMergeGameItemReward> itemRewards;

        @MessageField(name = "n_s_t")
        public Long nextStaminaTime;

        @MessageField(name = "s")
        public Integer score;

        @MessageField(name = "s_tip")
        public Integer scoreTip;

        @MessageField(name = "sc_l")
        public List<ViewMergeGameScoreReward> scoreList;

        @MessageField(name = "stam")
        public Integer stamina;

        @MessageField(name = "l_d_s")
        public Integer leftDailyStamina;
    }

    public static class ViewMergeGameLevel extends MessageBase {
        @MessageField(name = "lvl")
        public Integer level;

        @MessageField(name = "a_c")
        public List<ViewMergeGameCell> allCells;

        @MessageField(name = "ods")
        public List<ViewMergeGameOrder> orders;
    }

    public static class ViewMergeGameOp extends MessageBase {
        @MessageField(name = "o_t")
        public Integer opType;

        @MessageField(name = "values")
        public List<Integer> values;
    }

    public static class ViewMergeGameItemConf extends MessageBase {
        @MessageField(name = "g")
        public Integer gid;

        @MessageField(name = "lvl")
        public Integer level;

        @MessageField(name = "sc")
        public Integer score;

        @MessageField(name = "st")
        public Integer stamina;

        @MessageField(name = "name")
        public String name;
    }

    public static class ViewMergeGameBpItem extends MessageBase {
        @MessageField(name = "ar")
        public List<Reward> advancedRewards;

        @MessageField(name = "exp")
        public Integer exp;

        @MessageField(name = "g_r")
        public Integer gachaReward;

        @MessageField(name = "r")
        public List<Reward> rewards;

        @MessageField(name = "s")
        public Integer status;
    }

    public static class ViewMergeGameBpTask extends MessageBase {
        @MessageField(name = "ti")
        public Integer taskId;

        @MessageField(name = "cc")
        public Integer curCount;

        @MessageField(name = "desc")
        public String desc;

        @MessageField(name = "sc")
        public Integer score;

        @MessageField(name = "st")
        public Integer status;

        @MessageField(name = "rewards")
        public List<Reward> rewards;

        @MessageField(name = "tc")
        public Integer targetCount;

        @MessageField(name = "tl")
        public Integer targetLv;

        @MessageField(name = "tt")
        public Integer taskType;

        @MessageField(name = "j_id")
        public Integer jumpId;
    }

    public static class ViewMergeGameOpResult extends MessageBase {
        @MessageField(name = "af")
        public ViewMergeGameCell after;

        @MessageField(name = "bf")
        public ViewMergeGameCell before;

        @MessageField(name = "o_i")
        public Integer orderId;

        @MessageField(name = "o_t")
        public Integer opType;
    }

    @MessageAction(action = RPCAction.mergeGamePanel)
    public static class PanelRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.mergeGamePanel)
    public static class PanelResponse extends ResponseMessage {
        @MessageField(name = "detail")
        public ViewMergeGameDetail detail;

        @MessageField(name = "level")
        public ViewMergeGameLevel level;

        @MessageField(name = "s_c")
        public Integer staminaCost;

        @MessageField(name = "g_f")
        public Boolean guideFinished;

        @MessageField(name = "r_s")
        public Integer restoreSpeed;

        @MessageField(name = "d_s")
        public Integer dailyStaminaLimit;

        @MessageField(name = "m_c_o_l")
        public Integer multipleCostOpenLevel;

        @MessageField(name = "t1")
        public List<Integer> type1;

        @MessageField(name = "t2")
        public List<Integer> type2;

        @MessageField(name = "i_c")
        public List<ViewMergeGameItemConf> itemConfs;
    }

    @MessageAction(action = RPCAction.mergeGameBp)
    public static class BpRequest extends RequestMessage {
        @MessageField(name = "o_t")
        public Integer opType;

        @MessageField(name = "tar")
        public Integer target;
    }

    @MessageAction(action = RPCAction.mergeGameBp)
    public static class BpResponse extends ResponseMessage {
        @MessageField(name = "buy")
        public Boolean buy;

        @MessageField(name = "exp")
        public Integer exp;

        @MessageField(name = "confs")
        public List<ViewMergeGameBpItem> confs;

        @MessageField(name = "tasks")
        public List<ViewMergeGameBpTask> tasks;

        @MessageField(name = "ttl")
        public Long taskTimeLeft;

        @MessageField(name = "f_r")
        public List<Reward> fixedRewards;

        @MessageField(name = "g_r_c")
        public Integer gachaRewardCount;

        @MessageField(name = "g_rs")
        public List<Reward> gachaRewards;

        @MessageField(name = "o_r")
        public List<Reward> optionalRewards;

        @MessageField(name = "rebate")
        public Integer rebate;

        @MessageField(name = "si")
        public List<Reward> showIcon;

        @MessageField(name = "rewards")
        public List<Reward> rewards;

        @MessageField(name = "bp_lv")
        public Integer bpLevel;
    }

    @MessageAction(action = RPCAction.mergeGameScoreReward)
    public static class ScoreRewardRequest extends RequestMessage {
        @MessageField(name = "s")
        public Integer score;
    }

    @MessageAction(action = RPCAction.mergeGameScoreReward)
    public static class ScoreRewardResponse extends ResponseMessage {
        @MessageField(name = "d")
        public ViewMergeGameDetail detail;

        @MessageField(name = "r")
        public List<Reward> rewards;
    }

    @MessageAction(action = RPCAction.mergeGameItemReward)
    public static class ItemRewardRequest extends RequestMessage {
        @MessageField(name = "gid")
        public Integer gid;

        @MessageField(name = "lvl")
        public Integer level;
    }

    @MessageAction(action = RPCAction.mergeGameItemReward)
    public static class ItemRewardResponse extends ResponseMessage {
        @MessageField(name = "d")
        public ViewMergeGameDetail detail;

        @MessageField(name = "r")
        public List<Reward> rewards;
    }

    @MessageAction(action = RPCAction.mergeGameOp)
    public static class OpRequest extends RequestMessage {
        @MessageField(name = "ops")
        public List<ViewMergeGameOp> operations;
    }

    @MessageAction(action = RPCAction.mergeGameOp)
    public static class OpResponse extends ResponseMessage {
        @MessageField(name = "detail")
        public ViewMergeGameDetail detail;

        @MessageField(name = "level")
        public ViewMergeGameLevel level;

        @MessageField(name = "op_res")
        public List<ViewMergeGameOpResult> opResults;

        @MessageField(name = "r")
        public List<Reward> rewards;
    }

    @MessageAction(action = RPCAction.mergeGameUseStaminaItem)
    public static class UseStaminaItemRequest extends RequestMessage {
        @MessageField(name = "gid")
        public Integer gid;

        @MessageField(name = "lvl")
        public Integer level;

        @MessageField(name = "cnt")
        public Integer count;
    }

    @MessageAction(action = RPCAction.mergeGameUseStaminaItem)
    public static class UseStaminaItemResponse extends ResponseMessage {
        @MessageField(name = "d")
        public ViewMergeGameDetail detail;
    }

    @MessageAction(action = RPCAction.mergeGameRefreshStamina)
    public static class RefreshStaminaRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.mergeGameRefreshStamina)
    public static class RefreshStaminaResponse extends ResponseMessage {
        @MessageField(name = "d")
        public ViewMergeGameDetail detail;
    }

    @MessageAction(action = RPCAction.mergeGameAdjustStaminaCost)
    public static class AdjustStaminaCostRequest extends RequestMessage {
        @MessageField(name = "s_c")
        public Integer staminaCost;
    }

    @MessageAction(action = RPCAction.mergeGameAdjustStaminaCost)
    public static class AdjustStaminaCostResponse extends ResponseMessage {
        @MessageField(name = "s_c")
        public Integer staminaCost;
    }

    @MessageAction(action = RPCAction.mergeGameSkipGuide)
    public static class SkipGuideRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.mergeGameSkipGuide)
    public static class SkipGuideResponse extends ResponseMessage {
        @MessageField(name = "g_f")
        public Boolean guideFinished;
    }
}
