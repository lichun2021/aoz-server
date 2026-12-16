package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.ArrayList;
import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityRankReward;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewEndlessOrdnanceShopItem;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewEndlessOrdnanceUserItem;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewInfTDWave;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCAction;

/**
 * AOZ 1.3.885 Phase 4 Batch 5 GameplayB MessagePack DTOs & Official RPC Definitions (48 actions).
 *
 * Verified verbatim against official-apk/extracted/lua/:
 *   1. 3083 HurrOp (971100 - 971112):
 *      activity_hurrop/data/*.txt, dd_fp_hurrop.txt, hurropcontrimod.txt, hurroptaskmod.txt,
 *      hurropbpmod.txt, hurrophonoursmod.txt, hurrophonoursendmod.txt, dd_fp_hurroprank.txt,
 *      dd_mp_hurroprank.txt, dd_mp_hurroprankreward.txt
 *   2. 3084 HurrOpLottery (971130 - 971133):
 *      activity_hurroplottery/data/*.txt, subactivityui_hurroplottery.txt, dd_fp_hurroplottery.txt,
 *      dd_mb_hurropdailyreward.txt, dd_mb_hurroprewardrecord.txt
 *   3. 3107 NumberFormation 4-in-1 (970009 - 970019, 970021, 970023, 970025, 970026):
 *      activity_numberformation/ui/*.txt (970001-970007 belong to DigMaster in Batch3P2Handler)
 *   4. 3105 TDArena (830416 - 830431):
 *      towerdefence/ui/subactivityui_tdarena.txt, dd_fp_tdrank.txt, dd_mb_tdarenaresult.txt,
 *      dd_mb_tdarenaprepare.txt, dd_fp_tdendlessstore.txt, datas/*.txt, tdmanager.txt, tdoptlog.txt
 */
public class RPCBatch5GameplayB {

    // Action ID constants (48 actions total, zero overlap with existing RPCAction entries)
    public static final int ACTION_STORM_ACTION_INFO = 971100;
    public static final int ACTION_STORM_ACTION_USER_TASK = 971101;
    public static final int ACTION_STORM_ACTION_BP = 971102;
    public static final int ACTION_STORM_ACTION_AWARD = 971103;
    public static final int ACTION_STORM_ACTION_INFO_REWARD = 971104;
    public static final int ACTION_STORM_ACTION_USER_REWARD = 971105;
    public static final int ACTION_STORM_ACTION_BP_REWARD = 971106;
    public static final int ACTION_STORM_ACTION_AWARD_REWARD = 971107;
    public static final int ACTION_STORM_ACTION_DAY_RANK = 971108;
    public static final int ACTION_STORM_ACTION_DONATE_RANK = 971109;
    public static final int ACTION_STORM_ACTION_SHARE = 971110;
    public static final int ACTION_STORM_ACTION_THUMB = 971111;
    public static final int ACTION_STORM_ACTION_RANK_REWARD = 971112;

    public static final int ACTION_STORM_ACTION_LOTTERY_INFO = 971130;
    public static final int ACTION_STORM_ACTION_LOTTERY_DRAW = 971131;
    public static final int ACTION_STORM_ACTION_LOTTERY_REWARD_LOG = 971132;
    public static final int ACTION_STORM_ACTION_LOTTERY_TAKE_DAY_REWARD = 971133;

    public static final int ACTION_BINGO_DRAW = 970009;
    public static final int ACTION_BINGO_NEXT_ROUND = 970010;
    public static final int ACTION_BINGO_REWARD = 970011;
    public static final int ACTION_BINGO_RANK = 970012;
    public static final int ACTION_BINGO_RECORD = 970013;
    public static final int ACTION_BINGO_PERSONAL_RECORD = 970014;
    public static final int ACTION_BINGO_AUTO = 970015;
    public static final int ACTION_BINGO_MAYBE_NUMBERS = 970016;
    public static final int ACTION_BINGO_REWARD_CONF = 970017;
    public static final int ACTION_BINGO_TUTORIAL_REWARDS = 970018;
    public static final int ACTION_BINGO_ACTIVATE_UPGRADE_CARD = 970019;
    public static final int ACTION_DOUBLE_BP_REWARD = 970021;
    public static final int ACTION_EXCHANGE_SHOP_BUY = 970023;
    public static final int ACTION_TAKE_LATTICE_REWARDS = 970025;
    public static final int ACTION_COMBINED_ACT_PANEL = 970026;

    public static final int ACTION_TD_ARENA_QUERY_USER_DATA = 830416;
    public static final int ACTION_TD_ARENA_START_WAVE = 830417;
    public static final int ACTION_TD_ARENA_WAVE_FINISHED = 830418;
    public static final int ACTION_TD_ARENA_REVIVE = 830419;
    public static final int ACTION_TD_ARENA_QUERY_BP = 830420;
    public static final int ACTION_TD_ARENA_BP_REWARD = 830421;
    public static final int ACTION_TD_ARENA_QUERY_TASK = 830422;
    public static final int ACTION_TD_ARENA_TASK_REWARD = 830423;
    public static final int ACTION_TD_ARENA_QUERY_ORDNANCE_SHOP = 830424;
    public static final int ACTION_TD_ARENA_REFRESH_ORDNANCE_SHOP = 830425;
    public static final int ACTION_TD_ARENA_BUY_ORDNANCE_SHOP = 830426;
    public static final int ACTION_TD_ARENA_BUY_CHALLENGE = 830427;
    public static final int ACTION_TD_ARENA_QUERY_RANK = 830428;
    public static final int ACTION_TD_ARENA_FRAME_UPLOAD = 830429;
    public static final int ACTION_TD_ARENA_OP_UPLOAD = 830430;
    public static final int ACTION_TD_ARENA_QUERY_PREDICT_RANK = 830431;

    // =========================================================================
    // 1. 3083 HurrOp (971100 - 971112)
    // =========================================================================

    public static class ViewStormActionServerReward extends MessageBase {
        @MessageField(name = "ph")
        public Integer phase;

        @MessageField(name = "r")
        public List<Reward> rewards = new ArrayList<Reward>();

        @MessageField(name = "r_sc")
        public Long requireScore;

        @MessageField(name = "r_st")
        public Integer rewardStatus; // 1=Active, 2=UnRewarded, 3=Rewarded
    }

    public static class ViewStormActionServer extends MessageBase {
        @MessageField(name = "c_sc")
        public Long currentScore;

        @MessageField(name = "f_sc")
        public Long fullScore;

        @MessageField(name = "u_sc")
        public Long userScore;

        @MessageField(name = "p")
        public Integer phase; // 1..3

        @MessageField(name = "s_r")
        public List<ViewStormActionServerReward> serverRewards = new ArrayList<ViewStormActionServerReward>();
    }

    public static class ViewStormActionScoreReward extends MessageBase {
        @MessageField(name = "r")
        public List<Reward> rewards = new ArrayList<Reward>();

        @MessageField(name = "rs")
        public Integer rewardStatus; // 1=Active, 2=UnRewarded, 3=Rewarded

        @MessageField(name = "s")
        public Integer score;
    }

    public static class ViewStormActionTask extends MessageBase {
        @MessageField(name = "j_id")
        public Integer jumpId;

        @MessageField(name = "p")
        public Integer points;

        @MessageField(name = "t_desc")
        public String taskDesc;

        @MessageField(name = "t_id")
        public Integer taskId;
    }

    public static class ViewStormActionDay extends MessageBase {
        @MessageField(name = "c_d_t")
        public Long countDownTimestamp;

        @MessageField(name = "c_s")
        public Long currentScore;

        @MessageField(name = "d")
        public Integer day;

        @MessageField(name = "d_s")
        public Integer dayExpireStatus; // 0=future, 1=active, 2=ended

        @MessageField(name = "r")
        public Integer rank;

        @MessageField(name = "s_r")
        public List<ViewStormActionScoreReward> scoreRewards = new ArrayList<ViewStormActionScoreReward>();

        @MessageField(name = "task")
        public List<ViewStormActionTask> tasks = new ArrayList<ViewStormActionTask>();
    }

    public static class ViewStormActionBpLevel extends MessageBase {
        @MessageField(name = "f_r")
        public List<Reward> freeRewards = new ArrayList<Reward>();

        @MessageField(name = "f_r_st")
        public Integer freeRewardStatus; // 1=locked, 2=claimable, 3=claimed

        @MessageField(name = "l")
        public Integer level;

        @MessageField(name = "p_r")
        public List<Reward> paidRewards = new ArrayList<Reward>();

        @MessageField(name = "p_r_st")
        public Integer paidRewardStatus; // 1=locked, 2=claimable, 3=claimed
    }

    public static class ViewStormActionBp extends MessageBase {
        @MessageField(name = "b_bp")
        public Boolean buyBp;

        @MessageField(name = "c_lv")
        public Integer currentLevel;

        @MessageField(name = "m_lv")
        public Integer maxLevel;

        @MessageField(name = "m_glv")
        public Integer maxGloLevel;

        @MessageField(name = "c_sc")
        public Long currentScore;

        @MessageField(name = "bp_rw")
        public Boolean bpReward;

        @MessageField(name = "e_rw_c")
        public Integer extraRewardCount;

        @MessageField(name = "f_sc")
        public Long fullScore;

        @MessageField(name = "r_bp")
        public Boolean refundBp;

        @MessageField(name = "s_i")
        public List<Reward> showIcon = new ArrayList<Reward>();

        @MessageField(name = "s_e_rw")
        public List<Reward> showExtraRewards = new ArrayList<Reward>();

        @MessageField(name = "l")
        public List<ViewStormActionBpLevel> levels = new ArrayList<ViewStormActionBpLevel>();
    }

    public static class ViewStormActionServerScore extends MessageBase {
        @MessageField(name = "s_i")
        public Integer serverId;

        @MessageField(name = "s_r")
        public Integer rank;

        @MessageField(name = "s_sc")
        public Long serverScore;
    }

    public static class ViewStormActionAwardReward extends MessageBase {
        @MessageField(name = "r")
        public List<Reward> rewards = new ArrayList<Reward>();

        @MessageField(name = "s")
        public Integer score;

        @MessageField(name = "t")
        public Integer type; // 1=pioneer (rank 1 server), 2=normal (rank 2 server)
    }

    public static class ViewStormActionServerAwardPhaseOne extends MessageBase {
        @MessageField(name = "a_r")
        public List<ViewStormActionAwardReward> awardRewards = new ArrayList<ViewStormActionAwardReward>();

        @MessageField(name = "c_s")
        public Long currentScore;

        @MessageField(name = "c_t")
        public Long countDownTimeStamp;

        @MessageField(name = "r_s")
        public Long requireScore;

        @MessageField(name = "s_s")
        public List<ViewStormActionServerScore> serverScores = new ArrayList<ViewStormActionServerScore>();
    }

    public static class ViewStormActionAwardTop extends MessageBase {
        @MessageField(name = "s_c")
        public Long score;

        @MessageField(name = "t_c")
        public Integer thumbCount;

        @MessageField(name = "user")
        public ViewUserSimple user;
    }

    public static class ViewStormActionServerAwardPhaseTwo extends MessageBase {
        @MessageField(name = "a_r_s")
        public Integer awardRewardStatus; // 1=locked, 2=claimable, 3=claimed

        @MessageField(name = "c_s")
        public Long currentScore;

        @MessageField(name = "r_d")
        public List<Reward> rewards = new ArrayList<Reward>();

        @MessageField(name = "r_s")
        public Long requireScore;

        @MessageField(name = "a_p")
        public Integer awardPhase; // 0=generating, 1=ready

        @MessageField(name = "s_s")
        public List<ViewStormActionServerScore> serverScores = new ArrayList<ViewStormActionServerScore>();

        @MessageField(name = "t3_u")
        public List<ViewStormActionAwardTop> top3User = new ArrayList<ViewStormActionAwardTop>();

        @MessageField(name = "t_r")
        public List<Integer> thumbRanks = new ArrayList<Integer>();
    }

    public static class ViewStormActionRankReward extends MessageBase {
        @MessageField(name = "b_r")
        public Integer beginRank;

        @MessageField(name = "e_r")
        public Integer endRank;

        @MessageField(name = "r")
        public List<Reward> rewards = new ArrayList<Reward>();
    }

    @MessageAction(action = RPCAction.stormActionInfo)
    public static class StormActionInfoRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.stormActionInfo)
    public static class StormActionInfoResponse extends ResponseMessage {
        @MessageField(name = "c_d_t")
        public Long countDownTimestamp;

        @MessageField(name = "b_p")
        public Integer buildPhase;

        @MessageField(name = "t_i")
        public List<Integer> tabRedIndices = new ArrayList<Integer>();

        @MessageField(name = "s_i")
        public ViewStormActionServer serverInfo;

        @MessageField(name = "a_i")
        public ViewStormActionServerAwardPhaseTwo awardInfo;
    }

    @MessageAction(action = RPCAction.stormActionUserTask)
    public static class StormActionUserTaskRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.stormActionUserTask)
    public static class StormActionUserTaskResponse extends ResponseMessage {
        @MessageField(name = "c_d")
        public Integer currentDay;

        @MessageField(name = "d_i")
        public List<ViewStormActionDay> dayInfos = new ArrayList<ViewStormActionDay>();
    }

    @MessageAction(action = RPCAction.stormActionBp)
    public static class StormActionBpRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.stormActionBp)
    public static class StormActionBpResponse extends ResponseMessage {
        @MessageField(name = "bp_i")
        public ViewStormActionBp bpInfo;
    }

    @MessageAction(action = RPCAction.stormActionAward)
    public static class StormActionAwardRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.stormActionAward)
    public static class StormActionAwardResponse extends ResponseMessage {
        @MessageField(name = "a_i")
        public ViewStormActionServerAwardPhaseOne awardInfo;
    }

    @MessageAction(action = RPCAction.stormActionInfoReward)
    public static class StormActionInfoRewardRequest extends RequestMessage {
        @MessageField(name = "ph")
        public Integer phase;
    }

    @MessageAction(action = RPCAction.stormActionInfoReward)
    public static class StormActionInfoRewardResponse extends ResponseMessage {
        @MessageField(name = "s_r")
        public List<Reward> showRewards = new ArrayList<Reward>();

        @MessageField(name = "s_i")
        public ViewStormActionServer serverInfo;

        @MessageField(name = "b_p")
        public Integer buildPhase;
    }

    @MessageAction(action = RPCAction.stormActionUserReward)
    public static class StormActionUserRewardRequest extends RequestMessage {
        @MessageField(name = "d")
        public Integer day;

        @MessageField(name = "s")
        public Integer score;
    }

    @MessageAction(action = RPCAction.stormActionUserReward)
    public static class StormActionUserRewardResponse extends ResponseMessage {
        @MessageField(name = "s_r")
        public List<Reward> showRewards = new ArrayList<Reward>();

        @MessageField(name = "d_i")
        public List<ViewStormActionDay> dayInfos = new ArrayList<ViewStormActionDay>();
    }

    @MessageAction(action = RPCAction.stormActionBpReward)
    public static class StormActionBpRewardRequest extends RequestMessage {
        @MessageField(name = "t")
        public Integer type; // 1=claim all unlocked level rewards, 2=claim extra chest
    }

    @MessageAction(action = RPCAction.stormActionBpReward)
    public static class StormActionBpRewardResponse extends ResponseMessage {
        @MessageField(name = "s_r")
        public List<Reward> showRewards = new ArrayList<Reward>();

        @MessageField(name = "bp_i")
        public ViewStormActionBp bpInfo;
    }

    @MessageAction(action = RPCAction.stormActionAwardReward)
    public static class StormActionAwardRewardRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.stormActionAwardReward)
    public static class StormActionAwardRewardResponse extends ResponseMessage {
        @MessageField(name = "s_r")
        public List<Reward> showRewards = new ArrayList<Reward>();

        @MessageField(name = "a_i")
        public ViewStormActionServerAwardPhaseTwo awardInfo;
    }

    @MessageAction(action = RPCAction.stormActionDayRank)
    public static class StormActionDayRankRequest extends RequestMessage {
        @MessageField(name = "d")
        public Integer day; // 0=total rank, 1..5=day rank
    }

    @MessageAction(action = RPCAction.stormActionDayRank)
    public static class StormActionDayRankResponse extends ResponseMessage {
        @MessageField(name = "ranks")
        public List<ViewUserSimple> ranks = new ArrayList<ViewUserSimple>();

        @MessageField(name = "s_r")
        public ViewUserSimple selfRank;
    }

    @MessageAction(action = RPCAction.stormActionDonateRank)
    public static class StormActionDonateRankRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.stormActionDonateRank)
    public static class StormActionDonateRankResponse extends ResponseMessage {
        @MessageField(name = "ranks")
        public List<ViewUserSimple> ranks = new ArrayList<ViewUserSimple>();

        @MessageField(name = "s_r")
        public ViewUserSimple selfRank;
    }

    @MessageAction(action = RPCAction.stormActionShare)
    public static class StormActionShareRequest extends RequestMessage {
        @MessageField(name = "world")
        public Boolean world;
    }

    @MessageAction(action = RPCAction.stormActionShare)
    public static class StormActionShareResponse extends ResponseMessage {
        @MessageField(name = "sc")
        public Integer shareCount;
    }

    @MessageAction(action = RPCAction.stormActionThumb)
    public static class StormActionThumbRequest extends RequestMessage {
        @MessageField(name = "r")
        public Integer rank; // 1..3
    }

    @MessageAction(action = RPCAction.stormActionThumb)
    public static class StormActionThumbResponse extends ResponseMessage {
        @MessageField(name = "s_r")
        public List<Reward> showRewards = new ArrayList<Reward>();

        @MessageField(name = "a_i")
        public ViewStormActionServerAwardPhaseTwo awardInfo;
    }

    @MessageAction(action = RPCAction.stormActionRankReward)
    public static class StormActionRankRewardRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.stormActionRankReward)
    public static class StormActionRankRewardResponse extends ResponseMessage {
        @MessageField(name = "d_r")
        public List<ViewStormActionRankReward> dayRewards = new ArrayList<ViewStormActionRankReward>();

        @MessageField(name = "t_r")
        public List<ViewStormActionRankReward> totalRewards = new ArrayList<ViewStormActionRankReward>();
    }

    // =========================================================================
    // 2. 3084 HurrOpLottery (971130 - 971133)
    // =========================================================================

    public static class ViewStormActionLotteryDayReward extends MessageBase {
        @MessageField(name = "r")
        public List<Reward> rewards = new ArrayList<Reward>();

        @MessageField(name = "r_sc")
        public Integer requireScore;

        @MessageField(name = "r_st")
        public Integer rewardStatus; // 1=locked, 2=claimable, 3=claimed

        @MessageField(name = "u_s")
        public Integer userScore;
    }

    public static class ViewStormActionLotteryDrawReward extends MessageBase {
        @MessageField(name = "n_r")
        public List<Reward> normalShowRewards = new ArrayList<Reward>();

        @MessageField(name = "s_r")
        public List<Reward> specialRewards = new ArrayList<Reward>();
    }

    public static class ViewStormActionLotteryRewardShow extends MessageBase {
        @MessageField(name = "id")
        public Integer id; // 1=grand treasure, 2..4=grid1..3

        @MessageField(name = "s_r")
        public List<Reward> showRewards = new ArrayList<Reward>();

        @MessageField(name = "t")
        public Integer type; // 1=grand prize, 0=normal reward
    }

    public static class ViewStormActionShowRatio extends MessageBase {
        @MessageField(name = "r")
        public Reward reward;

        @MessageField(name = "ratio")
        public Double ratio; // 0.0..1.0 (client multiplies by 100 for %)
    }

    public static class ViewStormActionLotteryLog extends MessageBase {
        @MessageField(name = "r")
        public Reward reward;

        @MessageField(name = "t")
        public Integer type; // 1=grand prize, 0=normal
    }

    @MessageAction(action = RPCAction.stormActionLotteryInfo)
    public static class StormActionLotteryInfoRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.stormActionLotteryInfo)
    public static class StormActionLotteryInfoResponse extends ResponseMessage {
        @MessageField(name = "c_i")
        public Integer costItemGid;

        @MessageField(name = "c_i_c")
        public Integer costItemCountPerAttack;

        @MessageField(name = "s_ratio")
        public List<ViewStormActionShowRatio> showRatios = new ArrayList<ViewStormActionShowRatio>();

        @MessageField(name = "b_r_c")
        public Integer willRewardCount;

        @MessageField(name = "j_id")
        public Integer jumpId;

        @MessageField(name = "d_r")
        public ViewStormActionLotteryDayReward dayReward;

        @MessageField(name = "n_g")
        public Boolean needGuide;

        @MessageField(name = "r_s")
        public List<ViewStormActionLotteryRewardShow> rewardShows = new ArrayList<ViewStormActionLotteryRewardShow>();

        @MessageField(name = "s_s")
        public List<Integer> switchDraw = new ArrayList<Integer>();
    }

    @MessageAction(action = RPCAction.stormActionLotteryDraw)
    public static class StormActionLotteryDrawRequest extends RequestMessage {
        @MessageField(name = "t")
        public Integer type; // 0=guide draw, 1=normal draw

        @MessageField(name = "d_c")
        public Integer drawCount;
    }

    @MessageAction(action = RPCAction.stormActionLotteryDraw)
    public static class StormActionLotteryDrawResponse extends ResponseMessage {
        @MessageField(name = "da_r")
        public ViewStormActionLotteryDayReward dayReward;

        @MessageField(name = "dr_r")
        public ViewStormActionLotteryDrawReward drawReward;

        @MessageField(name = "b_r_c")
        public Integer willRewardCount;

        @MessageField(name = "n_g")
        public Boolean needGuide;
    }

    @MessageAction(action = RPCAction.stormActionLotteryRewardLog)
    public static class StormActionLotteryRewardLogRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.stormActionLotteryRewardLog)
    public static class StormActionLotteryRewardLogResponse extends ResponseMessage {
        @MessageField(name = "logs")
        public List<ViewStormActionLotteryLog> logs = new ArrayList<ViewStormActionLotteryLog>();
    }

    @MessageAction(action = RPCAction.stormActionLotteryTakeDayReward)
    public static class StormActionLotteryTakeDayRewardRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.stormActionLotteryTakeDayReward)
    public static class StormActionLotteryTakeDayRewardResponse extends ResponseMessage {
        @MessageField(name = "d_r")
        public ViewStormActionLotteryDayReward dayReward;
    }

    // =========================================================================
    // 3. 3107 NumberFormation 4-in-1 (970009-970019, 970021, 970023, 970025-970026)
    // =========================================================================

    public static class ViewBingoBoard extends MessageBase {
        @MessageField(name = "as")
        public Integer autoStatus; // 0=locked, 1=unlocked

        @MessageField(name = "bd")
        public List<Integer> board = new ArrayList<Integer>(); // 25 distinct numbers in 1..50

        @MessageField(name = "ln")
        public List<Integer> litNumbers = new ArrayList<Integer>();

        @MessageField(name = "lr")
        public List<Reward> lineRewards = new ArrayList<Reward>(); // 10 rewards (5 rows + 5 cols)

        @MessageField(name = "ml")
        public Integer matrixLevel; // 1=Apprentice, 2=Sorcerer, 3=King

        @MessageField(name = "urs")
        public Integer ultimateRewardStatus; // 0=locked, 1=claimable, 2=claimed

        @MessageField(name = "uwr")
        public List<Reward> ultimateRewards = new ArrayList<Reward>();

        @MessageField(name = "rc")
        public Integer roundCount;

        @MessageField(name = "m_n_c")
        public Integer maybeNumbersCount;

        @MessageField(name = "nup")
        public Integer nextUpgradeProb; // permille (0..1000)

        @MessageField(name = "uca")
        public Integer upgradeCardActivated; // 0 or 1
    }

    public static class ViewBingoLineStageReward extends MessageBase {
        @MessageField(name = "n_l")
        public String newLabel;

        @MessageField(name = "r")
        public List<Reward> rewards = new ArrayList<Reward>();

        @MessageField(name = "s")
        public Integer score;

        @MessageField(name = "st")
        public Integer status; // 0=not complete, 1=claimable, 2=claimed
    }

    public static class ViewBingoDetail extends MessageBase {
        @MessageField(name = "tl")
        public Integer totalLines;

        @MessageField(name = "lsr")
        public List<ViewBingoLineStageReward> lineStageRewards = new ArrayList<ViewBingoLineStageReward>();

        @MessageField(name = "t_r")
        public Integer tutorialRewards; // 0=unclaimed, 1=claimed
    }

    public static class ViewBingoRankRewardConf extends MessageBase {
        @MessageField(name = "st_r")
        public Integer startRank;

        @MessageField(name = "end_r")
        public Integer endRank;

        @MessageField(name = "rwds")
        public List<Reward> rewards = new ArrayList<Reward>();

        @MessageField(name = "new")
        public Boolean isNew;
    }

    public static class ViewBingoAutoResult extends MessageBase {
        @MessageField(name = "cnt")
        public Integer count;

        @MessageField(name = "ml")
        public Integer matrixLevel;

        @MessageField(name = "rs")
        public List<Reward> rewards = new ArrayList<Reward>();
    }

    public static class ViewBingoRewardProb extends MessageBase {
        @MessageField(name = "pb")
        public Integer prob; // permille (0..1000)

        @MessageField(name = "r")
        public Reward reward;
    }

    public static class ViewBingoMatrixPoolConf extends MessageBase {
        @MessageField(name = "pi")
        public Integer poolId;

        @MessageField(name = "rs")
        public List<ViewBingoRewardProb> rewardProbs = new ArrayList<ViewBingoRewardProb>();

        @MessageField(name = "num")
        public Integer num;
    }

    public static class ViewBingoMatrixConf extends MessageBase {
        @MessageField(name = "ml")
        public Integer matrixLevel;

        @MessageField(name = "pc")
        public List<ViewBingoMatrixPoolConf> poolConfs = new ArrayList<ViewBingoMatrixPoolConf>();

        @MessageField(name = "uwr")
        public List<Reward> ultimateRewards = new ArrayList<Reward>();
    }

    public static class ViewBingoPersonalRecord extends MessageBase {
        @MessageField(name = "ml")
        public Integer matrixLevel;

        @MessageField(name = "lr")
        public List<Reward> rewards = new ArrayList<Reward>();
    }

    public static class ViewBingoKingdomRecord extends MessageBase {
        @MessageField(name = "id")
        public Long id;

        @MessageField(name = "ml")
        public Integer matrixLevel;

        @MessageField(name = "name")
        public String userName;

        @MessageField(name = "rs")
        public List<Reward> rewards = new ArrayList<Reward>();

        @MessageField(name = "u_i")
        public Long userId;
    }

    public static class ViewDoubleBpTier extends MessageBase {
        @MessageField(name = "exp")
        public Integer exp;

        @MessageField(name = "r")
        public List<Reward> normalRewards = new ArrayList<Reward>();

        @MessageField(name = "ar")
        public List<Reward> advancedRewards = new ArrayList<Reward>();

        @MessageField(name = "s")
        public Integer status; // 0=locked, 1=claimable, 2=claimed

        @MessageField(name = "g_r")
        public Integer gachaReward; // 0=normal tier, 1=post-max gacha tier

        @MessageField(name = "n_l")
        public String newLabel;
    }

    public static class ViewDoubleBpTask extends MessageBase {
        @MessageField(name = "tg")
        public Integer taskId;

        @MessageField(name = "tt")
        public Integer taskType;

        @MessageField(name = "j_id")
        public Integer jumpId;

        @MessageField(name = "tc")
        public Integer targetCount;

        @MessageField(name = "tl")
        public Integer targetLevel;

        @MessageField(name = "desc")
        public String desc;

        @MessageField(name = "cc")
        public Integer curCount;

        @MessageField(name = "st")
        public Integer status; // 0=in progress, 1=claimable(1st), 2=paid locked, 3=claimable(2nd), 4=finished

        @MessageField(name = "sc")
        public Integer score;

        @MessageField(name = "rewards")
        public List<Reward> rewards = new ArrayList<Reward>();
    }

    public static class ViewExchangeShopItem extends MessageBase {
        @MessageField(name = "cid")
        public Integer configId;

        @MessageField(name = "lb")
        public Integer limitBuy;

        @MessageField(name = "new")
        public String newLabel;

        @MessageField(name = "p")
        public Reward price;

        @MessageField(name = "r")
        public List<Reward> rewards = new ArrayList<Reward>();
    }

    public static class ViewLatticeItem extends MessageBase {
        @MessageField(name = "b_g")
        public Integer boxGid;

        @MessageField(name = "c_c")
        public Integer curCount;

        @MessageField(name = "s")
        public Integer state; // 0=incomplete, 1=claimable, 2=claimed

        @MessageField(name = "t_c")
        public Integer tarCount;

        @MessageField(name = "t_g")
        public Integer tarGid;

        @MessageField(name = "t_l")
        public Integer tarLvl;

        @MessageField(name = "desc")
        public String desc;

        @MessageField(name = "tar")
        public List<Integer> targets = new ArrayList<Integer>();

        @MessageField(name = "t_t")
        public Integer taskType;

        @MessageField(name = "j_id")
        public Integer jumpId;

        @MessageField(name = "t_d")
        public String targetDesc;

        @MessageField(name = "img")
        public String image;

        @MessageField(name = "r")
        public List<Reward> rewards = new ArrayList<Reward>();
    }

    public static class ViewCombinedBingo extends MessageBase {
        @MessageField(name = "ic")
        public String icon;

        @MessageField(name = "al")
        public Integer autoLimit;

        @MessageField(name = "ar")
        public Integer autoRequire;

        @MessageField(name = "at")
        public Integer autoTime;

        @MessageField(name = "ro")
        public Integer roundOpen;

        @MessageField(name = "uru")
        public Integer ultimateUnlock;

        @MessageField(name = "nmup")
        public Integer normalMatrixUpgradeProb;

        @MessageField(name = "mmup")
        public Integer midMatrixUpgradeProb;

        @MessageField(name = "rr")
        public Integer rankScoreLimit;

        @MessageField(name = "board")
        public ViewBingoBoard board;

        @MessageField(name = "detail")
        public ViewBingoDetail detail;

        @MessageField(name = "confs")
        public List<ViewBingoRankRewardConf> confs = new ArrayList<ViewBingoRankRewardConf>();
    }

    public static class ViewCombinedDoubleBp extends MessageBase {
        @MessageField(name = "ic")
        public String icon;

        @MessageField(name = "buy")
        public Integer buy;

        @MessageField(name = "si")
        public List<Reward> specialShowIcon = new ArrayList<Reward>();

        @MessageField(name = "ss")
        public List<Reward> specialShowTop = new ArrayList<Reward>();

        @MessageField(name = "exp")
        public Integer exp;

        @MessageField(name = "confs")
        public List<ViewDoubleBpTier> confs = new ArrayList<ViewDoubleBpTier>();

        @MessageField(name = "s_g")
        public Integer scoreGid;

        @MessageField(name = "tasks")
        public List<ViewDoubleBpTask> tasks = new ArrayList<ViewDoubleBpTask>();

        @MessageField(name = "ttl")
        public Long taskEndTime;

        @MessageField(name = "ds")
        public List<Reward> taskDoubleReward = new ArrayList<Reward>();

        @MessageField(name = "g_r_c")
        public Integer canDrawRwTime;

        @MessageField(name = "g_rs")
        public List<Reward> drawRwList = new ArrayList<Reward>();
    }

    public static class ViewCombinedExchangeShop extends MessageBase {
        @MessageField(name = "ic")
        public String icon;

        @MessageField(name = "limits")
        public List<Integer> limits = new ArrayList<Integer>();

        @MessageField(name = "shops")
        public List<ViewExchangeShopItem> shops = new ArrayList<ViewExchangeShopItem>();
    }

    public static class ViewCombinedLattice extends MessageBase {
        @MessageField(name = "ic")
        public String icon;

        @MessageField(name = "l")
        public List<ViewLatticeItem> taskList = new ArrayList<ViewLatticeItem>();

        @MessageField(name = "box_list")
        public List<ViewLatticeItem> boxList = new ArrayList<ViewLatticeItem>();
    }

    @MessageAction(action = RPCAction.bingoDraw)
    public static class BingoDrawRequest extends RequestMessage {
        @MessageField(name = "cnt")
        public Integer count;
    }

    @MessageAction(action = RPCAction.bingoDraw)
    public static class BingoDrawResponse extends ResponseMessage {
        @MessageField(name = "dl")
        public List<Integer> drawnList = new ArrayList<Integer>();

        @MessageField(name = "board")
        public ViewBingoBoard board; // null unless round completed all 10 lines & rolled over

        @MessageField(name = "detail")
        public ViewBingoDetail detail;
    }

    @MessageAction(action = RPCAction.bingoNextRound)
    public static class BingoNextRoundRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.bingoNextRound)
    public static class BingoNextRoundResponse extends ResponseMessage {
        @MessageField(name = "board")
        public ViewBingoBoard board;
    }

    @MessageAction(action = RPCAction.bingoReward)
    public static class BingoRewardRequest extends RequestMessage {
        @MessageField(name = "op")
        public Integer op; // 1=ultimate reward, 2=line stage reward

        @MessageField(name = "gid")
        public Integer gid; // stage score threshold when op=2
    }

    @MessageAction(action = RPCAction.bingoReward)
    public static class BingoRewardResponse extends ResponseMessage {
        @MessageField(name = "rw")
        public List<Reward> rewards = new ArrayList<Reward>();

        @MessageField(name = "detail")
        public ViewBingoDetail detail;
    }

    @MessageAction(action = RPCAction.bingoRank)
    public static class BingoRankRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.bingoRank)
    public static class BingoRankResponse extends ResponseMessage {
        @MessageField(name = "t100")
        public List<ViewUserSimple> top100 = new ArrayList<ViewUserSimple>();

        @MessageField(name = "sr")
        public ViewUserSimple selfRank;
    }

    @MessageAction(action = RPCAction.bingoRecord)
    public static class BingoRecordRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.bingoRecord)
    public static class BingoRecordResponse extends ResponseMessage {
        @MessageField(name = "rds")
        public List<ViewBingoKingdomRecord> records = new ArrayList<ViewBingoKingdomRecord>();
    }

    @MessageAction(action = RPCAction.bingoPersonalRecord)
    public static class BingoPersonalRecordRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.bingoPersonalRecord)
    public static class BingoPersonalRecordResponse extends ResponseMessage {
        @MessageField(name = "rds")
        public List<ViewBingoPersonalRecord> records = new ArrayList<ViewBingoPersonalRecord>();
    }

    @MessageAction(action = RPCAction.bingoAuto)
    public static class BingoAutoRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.bingoAuto)
    public static class BingoAutoResponse extends ResponseMessage {
        @MessageField(name = "board")
        public ViewBingoBoard board;

        @MessageField(name = "detail")
        public ViewBingoDetail detail;

        @MessageField(name = "i_c")
        public Integer itemCount;

        @MessageField(name = "res")
        public List<ViewBingoAutoResult> results = new ArrayList<ViewBingoAutoResult>();
    }

    @MessageAction(action = RPCAction.bingoMaybeNumbers)
    public static class BingoMaybeNumbersRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.bingoMaybeNumbers)
    public static class BingoMaybeNumbersResponse extends ResponseMessage {
        @MessageField(name = "mn")
        public List<Integer> maybeNumbers = new ArrayList<Integer>();
    }

    @MessageAction(action = RPCAction.bingoRewardConf)
    public static class BingoRewardConfRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.bingoRewardConf)
    public static class BingoRewardConfResponse extends ResponseMessage {
        @MessageField(name = "confs")
        public List<ViewBingoMatrixConf> confs = new ArrayList<ViewBingoMatrixConf>();
    }

    @MessageAction(action = RPCAction.bingoTutorialRewards)
    public static class BingoTutorialRewardsRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.bingoTutorialRewards)
    public static class BingoTutorialRewardsResponse extends ResponseMessage {
        @MessageField(name = "rs")
        public List<Reward> rewards = new ArrayList<Reward>();
    }

    @MessageAction(action = RPCAction.bingoActivateUpgradeCard)
    public static class BingoActivateUpgradeCardRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.bingoActivateUpgradeCard)
    public static class BingoActivateUpgradeCardResponse extends ResponseMessage {
        @MessageField(name = "board")
        public ViewBingoBoard board;
    }

    @MessageAction(action = RPCAction.doubleBpReward)
    public static class DoubleBpRewardRequest extends RequestMessage {
        @MessageField(name = "o_t")
        public Integer opType; // 1=tier reward, 2=task reward, 3=extra gacha chest

        @MessageField(name = "gid")
        public Integer gid;

        @MessageField(name = "a_id")
        public Long actId;
    }

    @MessageAction(action = RPCAction.doubleBpReward)
    public static class DoubleBpRewardResponse extends ResponseMessage {
        @MessageField(name = "rewards")
        public List<Reward> rewards = new ArrayList<Reward>();

        @MessageField(name = "confs")
        public List<ViewDoubleBpTier> confs = new ArrayList<ViewDoubleBpTier>();

        @MessageField(name = "tasks")
        public List<ViewDoubleBpTask> tasks = new ArrayList<ViewDoubleBpTask>();

        @MessageField(name = "exp")
        public Integer exp;

        @MessageField(name = "g_r_c")
        public Integer canDrawRwTime;
    }

    @MessageAction(action = RPCAction.exchangeShopBuy)
    public static class ExchangeShopBuyRequest extends RequestMessage {
        @MessageField(name = "a_id")
        public Long actId;

        @MessageField(name = "id")
        public Integer id;

        @MessageField(name = "num")
        public Integer num;
    }

    @MessageAction(action = RPCAction.exchangeShopBuy)
    public static class ExchangeShopBuyResponse extends ResponseMessage {
        @MessageField(name = "rewards")
        public List<Reward> rewards = new ArrayList<Reward>();

        @MessageField(name = "limits")
        public List<Integer> limits = new ArrayList<Integer>();
    }

    @MessageAction(action = RPCAction.takeLatticeRewards)
    public static class TakeLatticeRewardsRequest extends RequestMessage {
        @MessageField(name = "aid")
        public Long actId;

        @MessageField(name = "g")
        public Integer gridIndex; // 1..16 for task reward

        @MessageField(name = "id")
        public Integer boxGid; // 1..9 for box reward
    }

    @MessageAction(action = RPCAction.takeLatticeRewards)
    public static class TakeLatticeRewardsResponse extends ResponseMessage {
        @MessageField(name = "rewards")
        public List<Reward> rewards = new ArrayList<Reward>();
    }

    @MessageAction(action = RPCAction.combinedActPanel)
    public static class CombinedActPanelRequest extends RequestMessage {
        @MessageField(name = "a_id")
        public Long actId;
    }

    @MessageAction(action = RPCAction.combinedActPanel)
    public static class CombinedActPanelResponse extends ResponseMessage {
        @MessageField(name = "bingo")
        public ViewCombinedBingo bingo;

        @MessageField(name = "double_bp")
        public ViewCombinedDoubleBp doubleBp;

        @MessageField(name = "exchange_shop")
        public ViewCombinedExchangeShop exchangeShop;

        @MessageField(name = "lattice")
        public ViewCombinedLattice lattice;

        @MessageField(name = "close_t")
        public Long closeTime;
    }

    // =========================================================================
    // 4. 3105 TDArena (830416 - 830431)
    // =========================================================================

    public static class ViewTDArenaTowerSkin extends MessageBase {
        @MessageField(name = "gid")
        public Integer gid;

        @MessageField(name = "e")
        public Long expireTime; // -1 = permanent
    }

    /**
     * Self-contained TD Arena active battle view (mirrors ViewInfTDGame + Arena extensions).
     */
    public static class ViewTDArenaGame extends MessageBase {
        @MessageField(name = "w")
        public Integer wave;

        @MessageField(name = "w_d")
        public List<ViewInfTDWave> waveDatas = new ArrayList<ViewInfTDWave>();

        @MessageField(name = "e_i")
        public List<Integer> entranceIndex = new ArrayList<Integer>();

        @MessageField(name = "item")
        public List<Reward> items = new ArrayList<Reward>();

        @MessageField(name = "t_d")
        public List<Integer> towerData = new ArrayList<Integer>();

        @MessageField(name = "m")
        public Integer money;

        @MessageField(name = "h")
        public Integer hp;

        @MessageField(name = "s")
        public Integer score;

        @MessageField(name = "r")
        public List<Reward> rewards = new ArrayList<Reward>();

        @MessageField(name = "r_r")
        public List<Reward> refreshRewards = new ArrayList<Reward>();

        @MessageField(name = "r_cost")
        public Integer refreshRewardCost;

        @MessageField(name = "b_item")
        public List<Reward> bornItems = new ArrayList<Reward>();

        @MessageField(name = "ps")
        public List<Integer> powers = new ArrayList<Integer>();

        @MessageField(name = "rv")
        public Integer revived; // 0=not revived, 1=already revived in this run

        @MessageField(name = "r_c")
        public Integer reviveCount;

        @MessageField(name = "sampled")
        public Integer sampled; // 0 or 1

        @MessageField(name = "sb_has")
        public Integer surpriseBossHas;

        @MessageField(name = "sb_wave")
        public Integer surpriseBossWave;

        @MessageField(name = "sb_killed")
        public Integer surpriseBossKilled;

        @MessageField(name = "sb_claimed")
        public Integer surpriseBossClaimed;

        @MessageField(name = "t_skins")
        public List<ViewTDArenaTowerSkin> towerSkins = new ArrayList<ViewTDArenaTowerSkin>();
    }

    public static class ViewTDArenaStageReward extends MessageBase {
        @MessageField(name = "s_id")
        public Integer stageId;

        @MessageField(name = "p")
        public Integer point;

        @MessageField(name = "r")
        public List<Reward> rewards = new ArrayList<Reward>();

        @MessageField(name = "s")
        public Integer status; // 0=locked, 1=claimable, 2=claimed

        @MessageField(name = "r2")
        public List<Reward> advancedRewards = new ArrayList<Reward>();

        @MessageField(name = "s2")
        public Integer advancedStatus; // 0=locked, 1=claimable, 2=claimed

        @MessageField(name = "rk")
        public Integer rewardType; // 0=normal tier, -1=hidden repeat tier

        @MessageField(name = "un")
        public Boolean unlock;

        @MessageField(name = "nt")
        public Boolean newTip;

        @MessageField(name = "stip")
        public Boolean shineTip;
    }

    public static class ViewTDArenaCommonTask extends MessageBase {
        @MessageField(name = "id")
        public Integer id;

        @MessageField(name = "ty")
        public Integer type;

        @MessageField(name = "t")
        public Integer target;

        @MessageField(name = "prog")
        public Integer progress;

        @MessageField(name = "s")
        public Integer status; // 0=in progress, 1=claim 1st, 2=all claimed, 4=2nd locked, 5=2nd claimable

        @MessageField(name = "jump")
        public Integer jumpId;

        @MessageField(name = "cc")
        public Integer claimedCount;

        @MessageField(name = "mc")
        public Integer maxClaim;

        @MessageField(name = "desc")
        public String desc;

        @MessageField(name = "sc")
        public Integer score;

        @MessageField(name = "r")
        public List<Reward> rewards = new ArrayList<Reward>();
    }

    @MessageAction(action = RPCAction.towerDefenceArenaQueryUserData)
    public static class TowerDefenceArenaQueryUserDataRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.towerDefenceArenaQueryUserData)
    public static class TowerDefenceArenaQueryUserDataResponse extends ResponseMessage {
        @MessageField(name = "r")
        public Integer record;

        @MessageField(name = "w")
        public Integer lastWave;

        @MessageField(name = "w_s")
        public Integer weekMaxScore;

        @MessageField(name = "w_r")
        public Integer weekRank;

        @MessageField(name = "l_w_r")
        public Integer lastWeekRank;

        @MessageField(name = "l_w_s")
        public Integer lastWeekScore;

        @MessageField(name = "q_f_s")
        public Integer skipFightScore;

        @MessageField(name = "q_f_c")
        public Integer skipFightCoin;

        @MessageField(name = "bp_tip")
        public Integer bpTip;

        @MessageField(name = "cc")
        public String challengeCosts;

        @MessageField(name = "cursor")
        public Integer buyCursor;

        @MessageField(name = "sb_claimed")
        public Integer surpriseBossClaimed;

        @MessageField(name = "t_skins")
        public List<ViewTDArenaTowerSkin> towerSkins = new ArrayList<ViewTDArenaTowerSkin>();

        @MessageField(name = "top3")
        public List<ViewUserSimple> top3 = new ArrayList<ViewUserSimple>();

        @MessageField(name = "rank_sl")
        public Integer rankScoreLimit;

        @MessageField(name = "rank_r")
        public List<ActivityRankReward> rankRewards = new ArrayList<ActivityRankReward>();

        @MessageField(name = "r_c")
        public Integer reviveCount;

        @MessageField(name = "left")
        public Integer leftCount;
    }

    @MessageAction(action = RPCAction.towerDefenceArenaStartWave)
    public static class TowerDefenceArenaStartWaveRequest extends RequestMessage {
        @MessageField(name = "c")
        public Boolean continueGame;

        @MessageField(name = "b_s_items")
        public List<Integer> bornItemData = new ArrayList<Integer>();
    }

    @MessageAction(action = RPCAction.towerDefenceArenaStartWave)
    public static class TowerDefenceArenaStartWaveResponse extends ResponseMessage {
        @MessageField(name = "key")
        public String key;

        @MessageField(name = "data")
        public ViewTDArenaGame gameData;
    }

    @MessageAction(action = RPCAction.towerDefenceArenaWaveFinished)
    public static class TowerDefenceArenaWaveFinishedRequest extends RequestMessage {
        @MessageField(name = "key")
        public String key;

        @MessageField(name = "s")
        public String summary;

        @MessageField(name = "w")
        public Boolean win;

        @MessageField(name = "h_r")
        public Boolean hasRefresh;

        @MessageField(name = "ck")
        public String checksum;
    }

    @MessageAction(action = RPCAction.towerDefenceArenaWaveFinished)
    public static class TowerDefenceArenaWaveFinishedResponse extends ResponseMessage {
        @MessageField(name = "f")
        public Boolean finished;

        @MessageField(name = "c")
        public Integer coin;

        @MessageField(name = "f_s")
        public Integer finalScore;

        @MessageField(name = "key")
        public String key;

        @MessageField(name = "data")
        public ViewTDArenaGame gameData;

        @MessageField(name = "sb_has")
        public Integer surpriseBossHas;

        @MessageField(name = "sb_killed")
        public Integer surpriseBossKilled;

        @MessageField(name = "sb_claimed")
        public Integer surpriseBossClaimed;
    }

    @MessageAction(action = RPCAction.towerDefenceArenaRevive)
    public static class TowerDefenceArenaReviveRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.towerDefenceArenaRevive)
    public static class TowerDefenceArenaReviveResponse extends ResponseMessage {
        @MessageField(name = "key")
        public String key;

        @MessageField(name = "data")
        public ViewTDArenaGame gameData;
    }

    @MessageAction(action = RPCAction.towerDefenceArenaQueryBp)
    public static class TowerDefenceArenaQueryBpRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.towerDefenceArenaQueryBp)
    public static class TowerDefenceArenaQueryBpResponse extends ResponseMessage {
        @MessageField(name = "ul")
        public Integer unlock; // 0 or 1

        @MessageField(name = "s")
        public Integer score;

        @MessageField(name = "bp_s")
        public List<ViewTDArenaStageReward> bpStages = new ArrayList<ViewTDArenaStageReward>();

        @MessageField(name = "u_g_c")
        public Integer unclaimedGachaCount;

        @MessageField(name = "bp_gr")
        public List<Reward> bpGachaRewards = new ArrayList<Reward>();

        @MessageField(name = "ss")
        public List<Reward> specialShowTop = new ArrayList<Reward>();

        @MessageField(name = "si")
        public List<Reward> specialShowIcon = new ArrayList<Reward>();

        @MessageField(name = "ds")
        public List<Reward> taskDoubleReward = new ArrayList<Reward>();

        @MessageField(name = "bp_tip")
        public Integer bpTip;
    }

    @MessageAction(action = RPCAction.towerDefenceArenaBpReward)
    public static class TowerDefenceArenaBpRewardRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.towerDefenceArenaBpReward)
    public static class TowerDefenceArenaBpRewardResponse extends ResponseMessage {
        @MessageField(name = "bp_s")
        public List<ViewTDArenaStageReward> bpStages = new ArrayList<ViewTDArenaStageReward>();

        @MessageField(name = "r")
        public List<Reward> rewards = new ArrayList<Reward>();

        @MessageField(name = "u_g_c")
        public Integer unclaimedGachaCount;

        @MessageField(name = "bp_tip")
        public Integer bpTip;
    }

    @MessageAction(action = RPCAction.towerDefenceArenaQueryTask)
    public static class TowerDefenceArenaQueryTaskRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.towerDefenceArenaQueryTask)
    public static class TowerDefenceArenaQueryTaskResponse extends ResponseMessage {
        @MessageField(name = "tl")
        public List<ViewTDArenaCommonTask> taskList = new ArrayList<ViewTDArenaCommonTask>();

        @MessageField(name = "task_tip")
        public Integer taskTip;
    }

    @MessageAction(action = RPCAction.towerDefenceArenaTaskReward)
    public static class TowerDefenceArenaTaskRewardRequest extends RequestMessage {
        @MessageField(name = "tid")
        public Integer taskId;
    }

    @MessageAction(action = RPCAction.towerDefenceArenaTaskReward)
    public static class TowerDefenceArenaTaskRewardResponse extends ResponseMessage {
        @MessageField(name = "tl")
        public List<ViewTDArenaCommonTask> taskList = new ArrayList<ViewTDArenaCommonTask>();

        @MessageField(name = "tid")
        public Integer taskId;

        @MessageField(name = "bs")
        public Integer bonusScore;

        @MessageField(name = "r")
        public List<Reward> rewards = new ArrayList<Reward>();

        @MessageField(name = "task_tip")
        public Integer taskTip;
    }

    @MessageAction(action = RPCAction.towerDefenceArenaQueryOrdnanceShop)
    public static class TowerDefenceArenaQueryOrdnanceShopRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.towerDefenceArenaQueryOrdnanceShop)
    public static class TowerDefenceArenaQueryOrdnanceShopResponse extends ResponseMessage {
        @MessageField(name = "r_c")
        public Integer refreshCount;

        @MessageField(name = "l_r_t")
        public Integer leftRefreshTime;

        @MessageField(name = "shop_items")
        public List<ViewEndlessOrdnanceShopItem> shopItems = new ArrayList<ViewEndlessOrdnanceShopItem>();

        @MessageField(name = "user_items")
        public List<ViewEndlessOrdnanceUserItem> userItems = new ArrayList<ViewEndlessOrdnanceUserItem>();
    }

    @MessageAction(action = RPCAction.towerDefenceArenaRefreshOrdnanceShop)
    public static class TowerDefenceArenaRefreshOrdnanceShopRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.towerDefenceArenaRefreshOrdnanceShop)
    public static class TowerDefenceArenaRefreshOrdnanceShopResponse extends ResponseMessage {
        @MessageField(name = "r_c")
        public Integer refreshCount;

        @MessageField(name = "shop_items")
        public List<ViewEndlessOrdnanceShopItem> shopItems = new ArrayList<ViewEndlessOrdnanceShopItem>();

        @MessageField(name = "user_items")
        public List<ViewEndlessOrdnanceUserItem> userItems = new ArrayList<ViewEndlessOrdnanceUserItem>();
    }

    @MessageAction(action = RPCAction.towerDefenceArenaBuyOrdnanceShop)
    public static class TowerDefenceArenaBuyOrdnanceShopRequest extends RequestMessage {
        @MessageField(name = "index")
        public Integer index;
    }

    @MessageAction(action = RPCAction.towerDefenceArenaBuyOrdnanceShop)
    public static class TowerDefenceArenaBuyOrdnanceShopResponse extends ResponseMessage {
        @MessageField(name = "shop_items")
        public List<ViewEndlessOrdnanceShopItem> shopItems = new ArrayList<ViewEndlessOrdnanceShopItem>();

        @MessageField(name = "user_items")
        public List<ViewEndlessOrdnanceUserItem> userItems = new ArrayList<ViewEndlessOrdnanceUserItem>();
    }

    @MessageAction(action = RPCAction.towerDefenceArenaBuyChallenge)
    public static class TowerDefenceArenaBuyChallengeRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.towerDefenceArenaBuyChallenge)
    public static class TowerDefenceArenaBuyChallengeResponse extends ResponseMessage {
        @MessageField(name = "left")
        public Integer leftCount;

        @MessageField(name = "cursor")
        public Integer buyCursor;
    }

    @MessageAction(action = RPCAction.towerDefenceArenaQueryRank)
    public static class TowerDefenceArenaQueryRankRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.towerDefenceArenaQueryRank)
    public static class TowerDefenceArenaQueryRankResponse extends ResponseMessage {
        @MessageField(name = "ranks")
        public List<ViewUserSimple> ranks = new ArrayList<ViewUserSimple>();

        @MessageField(name = "selfRank")
        public ViewUserSimple selfRank;
    }

    @MessageAction(action = RPCAction.towerDefenceArenaFrameUpload)
    public static class TowerDefenceArenaFrameUploadRequest extends RequestMessage {
        @MessageField(name = "w")
        public Integer wave;

        @MessageField(name = "ts")
        public Long ts;

        @MessageField(name = "tot")
        public Long tot;

        @MessageField(name = "h")
        public Integer hp;

        @MessageField(name = "m")
        public Integer money;

        @MessageField(name = "kt")
        public Integer killTotal;

        @MessageField(name = "b_u")
        public Integer bombUsed;

        @MessageField(name = "sc")
        public Integer score;

        @MessageField(name = "tc")
        public String towersCheck;

        @MessageField(name = "items")
        public List<Integer> items = new ArrayList<Integer>();

        @MessageField(name = "spc")
        public String speedCheck;

        @MessageField(name = "gsp")
        public Double globalSpeed;
    }

    @MessageAction(action = RPCAction.towerDefenceArenaFrameUpload)
    public static class TowerDefenceArenaFrameUploadResponse extends ResponseMessage {
    }

    @MessageAction(action = RPCAction.towerDefenceArenaOpUpload)
    public static class TowerDefenceArenaOpUploadRequest extends RequestMessage {
        @MessageField(name = "w")
        public Integer wave;

        @MessageField(name = "op")
        public String op;

        @MessageField(name = "t")
        public Integer type;

        @MessageField(name = "l")
        public Integer level;

        @MessageField(name = "c")
        public Integer cost;

        @MessageField(name = "ts")
        public Long ts;

        @MessageField(name = "sc")
        public Integer score;

        @MessageField(name = "tc")
        public String towersCheck;
    }

    @MessageAction(action = RPCAction.towerDefenceArenaOpUpload)
    public static class TowerDefenceArenaOpUploadResponse extends ResponseMessage {
    }

    @MessageAction(action = RPCAction.towerDefenceArenaQueryPredictRank)
    public static class TowerDefenceArenaQueryPredictRankRequest extends RequestMessage {
        @MessageField(name = "score")
        public Integer score;
    }

    @MessageAction(action = RPCAction.towerDefenceArenaQueryPredictRank)
    public static class TowerDefenceArenaQueryPredictRankResponse extends ResponseMessage {
        @MessageField(name = "rank")
        public Integer rank;
    }
}
