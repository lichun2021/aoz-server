package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.ArrayList;
import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewFighterState;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewRankUserInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSuperCarnivalWarHospital;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTitanState;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCAction;

/**
 * AOZ 1.3.885 Phase 5 Wave 5.1 MessagePack DTOs & Official RPC Definitions.
 *
 * Verified verbatim against official-apk/extracted/lua/:
 *   1. 3085 AllianceDuel (10 new RPC actions: 971150-971153, 971155, 971159-971163):
 *      activity_allianceduel/ad_global.txt, data/ad_data.txt, model/ad_model.txt,
 *      ui/allianceduel_page1..3.txt, ui/allianceduel_progresstoast.txt,
 *      ui/dd_fp_allianceshowreward.txt, bigmap/bigmapmanager.txt, network/commonresponse.txt
 *   2. 3057 OccupiedWar (3 missing game-server handlers: 930145, 930169, 930174):
 *      Reuses existing RPCSWUpdateUserData / RPCSWSyncTerriScore / RPCSWEnd directly in
 *      Batch6Wave51Handler (ZERO duplicate @MessageAction declarations here).
 *   3. 3071 CarnivalAncientWar (19 new RPC actions: 500002-500004, 500006-500014,
 *      500016-500017, 500019, 500023, 500028, 500033-500034):
 *      carnivalancientwar/caw_bigmapview.txt, caw_enterbtn.txt, caw_global.txt,
 *      data/caw_data.txt, data/caw_userdata.txt, ui/dd_fp_caw_rank.txt,
 *      ui/dd_mb_caw_battlesupply.txt, ui/dd_mb_caw_cityinfo.txt, ui/dd_mb_caw_gameover.txt
 */
public class RPCBatch6Wave51 {

    // ==================== 1. 3085 AllianceDuel Action IDs (10 new) ====================
    public static final int ACTION_ALLIANCE_DUEL_INFO = 971150;
    public static final int ACTION_QUERY_ALLIANCE_DUEL_RANK = 971151;
    public static final int ACTION_REWARD_ALLIANCE_DUEL_BOX = 971152;
    public static final int ACTION_AD_WAR_CROSS_JOIN = 971153;
    public static final int ACTION_AD_WAR_CROSS_LEAVE = 971155;
    public static final int ACTION_AD_WAR_HOSPITAL_HARVEST = 971159;
    public static final int ACTION_AD_WAR_HOSPITAL_HEAL = 971160;
    public static final int ACTION_AD_WAR_HOSPITAL_SPEEDUP = 971161;
    public static final int ACTION_ALLIANCE_DUEL_WEEK_REWARD = 971162;
    public static final int ACTION_UPDATE_MILESTONE = 971163;

    // ==================== 2. 3057 OccupiedWar Action IDs (reusing existing classes) ====================
    public static final int ACTION_SW_UPDATE_USER_DATA = 930145;
    public static final int ACTION_SW_SYNC_TERRI_SCORE = 930169;
    public static final int ACTION_SW_END = 930174;

    // ==================== 3. 3071 CarnivalAncientWar Action IDs (19 new) ====================
    public static final int ACTION_AW_JOIN = 500002;
    public static final int ACTION_AW_LEAVE = 500003;
    public static final int ACTION_AW_QUERY = 500004;
    public static final int ACTION_AW_QUERY_TASK = 500006;
    public static final int ACTION_AW_REWARD_TASK = 500007;
    public static final int ACTION_AW_QUERY_REWARD = 500008;
    public static final int ACTION_AW_QUERY_BATTLE_SCORE = 500009;
    public static final int ACTION_AW_QUERY_HISTORY = 500010;
    public static final int ACTION_AW_RANK_BOARD = 500011;
    public static final int ACTION_AW_UPDATE_USER_DATA = 500012;
    public static final int ACTION_AW_ENTER_WILD_MAP = 500013;
    public static final int ACTION_AW_START_MARCH = 500014;
    public static final int ACTION_AW_HEAL_HOSPITAL = 500016;
    public static final int ACTION_AW_SPEED_UP_HOSPITAL = 500017;
    public static final int ACTION_AW_ADD_WALL_HP = 500019;
    public static final int ACTION_AW_END = 500023;
    public static final int ACTION_AW_TOTAL_RANK_BOARD = 500028;
    public static final int ACTION_AW_QUERY_USER_RANK = 500033;
    public static final int ACTION_AW_SYNC_BATTLE_FIELD = 500034;

    // =========================================================================
    // 1. 3085 AllianceDuel Views & RPCs (971150 - 971163)
    // =========================================================================

    public static class ViewAllianceDuelAlliBrief extends MessageBase {
        @MessageField(name = "id")
        public Long id;

        @MessageField(name = "s_name")
        public String shortName;

        @MessageField(name = "name")
        public String name;

        @MessageField(name = "flag")
        public String flag;

        @MessageField(name = "server_id")
        public Integer serverId;

        @MessageField(name = "wid")
        public Long winnerAllianceId;

        @MessageField(name = "power")
        public Long power;

        @MessageField(name = "m_c")
        public Integer memberCount;

        @MessageField(name = "rank")
        public Integer rank;
    }

    public static class ViewAllianceDuelAllianceEntry extends MessageBase {
        @MessageField(name = "alli")
        public ViewAllianceDuelAlliBrief alliance;

        @MessageField(name = "id")
        public Integer id;

        @MessageField(name = "st")
        public Long startTime;

        @MessageField(name = "et")
        public Long endTime;

        @MessageField(name = "total")
        public Long totalScore;

        @MessageField(name = "mvp")
        public ViewUserSimple mvp;

        @MessageField(name = "wins")
        public Integer winCount;
    }

    public static class ViewAllianceDuelPair extends MessageBase {
        @MessageField(name = "winid")
        public Long winnerAllianceId;

        @MessageField(name = "allii")
        public List<ViewAllianceDuelAllianceEntry> alliances = new ArrayList<ViewAllianceDuelAllianceEntry>();
    }

    public static class ViewAllianceDuelBox extends MessageBase {
        @MessageField(name = "id")
        public Integer id; // 1..9

        @MessageField(name = "r")
        public List<Reward> rewards = new ArrayList<Reward>();

        @MessageField(name = "s")
        public Integer status; // 0=CanNotReceive, 1=CanReceive, 2=Received

        @MessageField(name = "s_id")
        public Integer score; // threshold score required

        @MessageField(name = "p")
        public Integer goldValue; // displayed gold value
    }

    public static class ViewAllianceDuelTask extends MessageBase {
        @MessageField(name = "desc")
        public String desc;

        @MessageField(name = "ico")
        public String icon;

        @MessageField(name = "s_id")
        public Integer id;

        @MessageField(name = "j_id")
        public Integer jumpId;

        @MessageField(name = "s")
        public Integer score;

        @MessageField(name = "target")
        public Integer target;

        @MessageField(name = "t")
        public Integer type;
    }

    public static class ViewAllianceDuelDayInfo extends MessageBase {
        @MessageField(name = "id")
        public Integer id; // 1..7 active theme day, 0=settlement show stage, -1=preview

        @MessageField(name = "st")
        public Long startTime;

        @MessageField(name = "et")
        public Long endTime;

        @MessageField(name = "dueli")
        public ViewAllianceDuelPair duelInfo;

        @MessageField(name = "boxes")
        public List<ViewAllianceDuelBox> boxes = new ArrayList<ViewAllianceDuelBox>();

        @MessageField(name = "tasks")
        public List<ViewAllianceDuelTask> tasks = new ArrayList<ViewAllianceDuelTask>();
    }

    public static class ViewAllianceDuelWeekDay extends MessageBase {
        @MessageField(name = "id")
        public Integer id; // 1..6 or 1..7

        @MessageField(name = "st")
        public Long startTime;

        @MessageField(name = "et")
        public Long endTime;

        @MessageField(name = "dueli")
        public ViewAllianceDuelPair duelInfo;

        @MessageField(name = "tasks")
        public List<ViewAllianceDuelTask> tasks = new ArrayList<ViewAllianceDuelTask>();
    }

    @MessageAction(action = RPCAction.allianceDuelInfo)
    public static class AllianceDuelInfoRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.allianceDuelInfo)
    public static class AllianceDuelInfoResponse extends ResponseMessage {
        @MessageField(name = "dayinfo")
        public ViewAllianceDuelDayInfo dayInfo;

        @MessageField(name = "weeki")
        public List<ViewAllianceDuelWeekDay> weekInfo = new ArrayList<ViewAllianceDuelWeekDay>();

        @MessageField(name = "fdgid")
        public Integer finalShowRewardIndex;

        @MessageField(name = "fdrs")
        public Integer finalShowRewardStatus; // 0=CantGet, 1=CanGetWin, 2=CanGetFail, 3=hasGet

        @MessageField(name = "jo")
        public Boolean canJoin;

        @MessageField(name = "us")
        public Long userScore;

        @MessageField(name = "alli_x")
        public Integer enemyAlliX;

        @MessageField(name = "alli_y")
        public Integer enemyAlliY;

        @MessageField(name = "dp")
        public Boolean popBubble;
    }

    @MessageAction(action = RPCAction.queryAllianceDuelRank)
    public static class QueryAllianceDuelRankRequest extends RequestMessage {
        @MessageField(name = "t")
        public Integer type; // 0=total weekly rank, 1..7=daily theme rank
    }

    @MessageAction(action = RPCAction.queryAllianceDuelRank)
    public static class QueryAllianceDuelRankResponse extends ResponseMessage {
        @MessageField(name = "us")
        public Long userScore;

        @MessageField(name = "as")
        public Long allianceScore;

        @MessageField(name = "rank")
        public ViewRankUserInfo rank;
    }

    @MessageAction(action = RPCAction.rewardAllianceDuelBox)
    public static class RewardAllianceDuelBoxRequest extends RequestMessage {
        @MessageField(name = "t")
        public Integer type; // stageType / day

        @MessageField(name = "bid")
        public Integer boxId; // 1..9
    }

    @MessageAction(action = RPCAction.rewardAllianceDuelBox)
    public static class RewardAllianceDuelBoxResponse extends ResponseMessage {
        @MessageField(name = "boxes")
        public List<ViewAllianceDuelBox> boxes = new ArrayList<ViewAllianceDuelBox>();

        @MessageField(name = "r")
        public List<Reward> rewards = new ArrayList<Reward>();
    }

    @MessageAction(action = RPCAction.adWarCrossJoin)
    public static class ADWarCrossJoinRequest extends RequestMessage {
        @MessageField(name = "x")
        public Integer x;

        @MessageField(name = "y")
        public Integer y;

        @MessageField(name = "sid")
        public Integer serverId;

        @MessageField(name = "um")
        public Boolean useMojo;
    }

    @MessageAction(action = RPCAction.adWarCrossJoin)
    public static class ADWarCrossJoinResponse extends ResponseMessage {
        @MessageField(name = "x")
        public Integer x;

        @MessageField(name = "y")
        public Integer y;

        @MessageField(name = "server_id")
        public Integer serverId;

        @MessageField(name = "joined")
        public Boolean joined;
    }

    @MessageAction(action = RPCAction.adWarCrossLeave)
    public static class ADWarCrossLeaveRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.adWarCrossLeave)
    public static class ADWarCrossLeaveResponse extends ResponseMessage {
        @MessageField(name = "left")
        public Boolean left;
    }

    @MessageAction(action = RPCAction.adWarHospitalHarvest)
    public static class ADWarHospitalHarvestRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.adWarHospitalHarvest)
    public static class ADWarHospitalHarvestResponse extends ResponseMessage {
        @MessageField(name = "hospital")
        public ViewSuperCarnivalWarHospital hospital;
    }

    @MessageAction(action = RPCAction.adWarHospitalHeal)
    public static class ADWarHospitalHealRequest extends RequestMessage {
        @MessageField(name = "productionsList")
        public List<Integer> productionsList = new ArrayList<Integer>();

        @MessageField(name = "directComplete")
        public Boolean directComplete;
    }

    @MessageAction(action = RPCAction.adWarHospitalHeal)
    public static class ADWarHospitalHealResponse extends ResponseMessage {
        @MessageField(name = "hospital")
        public ViewSuperCarnivalWarHospital hospital;
    }

    @MessageAction(action = RPCAction.adWarHospitalSpeedup)
    public static class ADWarHospitalSpeedupRequest extends RequestMessage {
        @MessageField(name = "um")
        public Boolean useMojo;

        @MessageField(name = "g")
        public Integer gid;

        @MessageField(name = "l")
        public Integer level;

        @MessageField(name = "c")
        public Integer count;

        @MessageField(name = "sui")
        public List<Integer> speedUpItems = new ArrayList<Integer>();
    }

    @MessageAction(action = RPCAction.adWarHospitalSpeedup)
    public static class ADWarHospitalSpeedupResponse extends ResponseMessage {
        @MessageField(name = "hospital")
        public ViewSuperCarnivalWarHospital hospital;
    }

    @MessageAction(action = RPCAction.allianceDuelWeekReward)
    public static class AllianceDuelWeekRewardRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.allianceDuelWeekReward)
    public static class AllianceDuelWeekRewardResponse extends ResponseMessage {
        @MessageField(name = "fdrs")
        public Integer finalShowRewardStatus; // 3=hasGet

        @MessageField(name = "r")
        public List<Reward> rewards = new ArrayList<Reward>();
    }

    @MessageAction(action = RPCAction.updateMilestone)
    public static class UpdateMilestoneRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.updateMilestone)
    public static class UpdateMilestoneResponse extends ResponseMessage {
        @MessageField(name = "os")
        public Long oldScore;

        @MessageField(name = "ns")
        public Long newScore;

        @MessageField(name = "ms")
        public List<ViewAllianceDuelBox> milestones = new ArrayList<ViewAllianceDuelBox>();
    }

    // =========================================================================
    // 3. 3071 CarnivalAncientWar Views & RPCs (500002 - 500034)
    // =========================================================================

    public static class ViewAWStatus extends MessageBase {
        @MessageField(name = "s")
        public Integer status; // 0,2,4=preparing; 1,3,5=fighting; 6=all end

        @MessageField(name = "t")
        public Integer timeLeft;

        @MessageField(name = "et")
        public Long endTime;

        @MessageField(name = "fj")
        public Integer firstJoin; // 1=first free join, 0=already joined before

        @MessageField(name = "jn")
        public Integer joinNum;
    }

    public static class ViewAWTask extends MessageBase {
        @MessageField(name = "c")
        public Long score;

        @MessageField(name = "m")
        public Long totalScore;

        @MessageField(name = "r")
        public List<Reward> rewards = new ArrayList<Reward>();

        @MessageField(name = "s")
        public Integer status; // 0=in progress, 1=claimable (red dot), 2=all claimed

        @MessageField(name = "i")
        public Integer step; // 1-based current step

        @MessageField(name = "to")
        public Integer totalStep;
    }

    public static class ViewCAWUpdateUserData extends MessageBase {
        @MessageField(name = "army")
        public List<Integer> army = new ArrayList<Integer>();

        @MessageField(name = "wd")
        public List<Integer> wounded = new ArrayList<Integer>();

        @MessageField(name = "all_army")
        public List<Integer> allArmy = new ArrayList<Integer>();

        @MessageField(name = "trm")
        public List<Integer> treatment = new ArrayList<Integer>();

        @MessageField(name = "tr_t")
        public Integer treatTime;

        @MessageField(name = "puppet")
        public List<Integer> puppet = new ArrayList<Integer>();

        @MessageField(name = "ib")
        public List<Integer> itemBuffs = new ArrayList<Integer>();

        @MessageField(name = "ib2")
        public List<Integer> attackBuffs = new ArrayList<Integer>();

        @MessageField(name = "sn")
        public Integer woundNum;

        @MessageField(name = "c")
        public Long coupons;

        @MessageField(name = "mhp")
        public Integer maxHp;

        @MessageField(name = "chp")
        public Integer curHp;

        @MessageField(name = "pi")
        public Integer petIdle;

        @MessageField(name = "pi2")
        public Integer petIdle2;

        @MessageField(name = "t_st")
        public List<ViewTitanState> titanStates = new ArrayList<ViewTitanState>();

        @MessageField(name = "f_st")
        public List<ViewFighterState> warplaneStates = new ArrayList<ViewFighterState>();

        @MessageField(name = "i_i")
        public List<Integer> itemBuyTimes = new ArrayList<Integer>();

        @MessageField(name = "bhm")
        public Integer backHomeMojo;

        @MessageField(name = "blt")
        public Integer battleLeftTime;

        @MessageField(name = "k_sc")
        public Long killScore;

        @MessageField(name = "p_sc")
        public Long personalScore;

        @MessageField(name = "u_rank_idx")
        public Integer personalScoreRank;
    }

    public static class ViewAWHistoryEntry extends MessageBase {
        @MessageField(name = "st")
        public Integer stage;

        @MessageField(name = "t")
        public Long timestamp;

        @MessageField(name = "sc")
        public Long score;

        @MessageField(name = "k_sc")
        public Long killScore;

        @MessageField(name = "rk")
        public Integer rank;
    }

    @MessageAction(action = RPCAction.awJoin)
    public static class AWJoinRequest extends RequestMessage {
        @MessageField(name = "soldier")
        public List<Integer> soldiers;
    }

    @MessageAction(action = RPCAction.awJoin)
    public static class AWJoinResponse extends ResponseMessage {
        @MessageField(name = "user_data")
        public ViewCAWUpdateUserData userData;
    }

    @MessageAction(action = RPCAction.awLeave)
    public static class AWLeaveRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.awLeave)
    public static class AWLeaveResponse extends ResponseMessage {
        @MessageField(name = "user_data")
        public ViewCAWUpdateUserData userData;
    }

    @MessageAction(action = RPCAction.awQuery)
    public static class AWQueryRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.awQuery)
    public static class AWQueryResponse extends ResponseMessage {
        @MessageField(name = "aws")
        public ViewAWStatus status;

        @MessageField(name = "c_ll")
        public Integer cityLvLimit;

        @MessageField(name = "t")
        public ViewAWTask task;
    }

    @MessageAction(action = RPCAction.awQueryTask)
    public static class AWQueryTaskRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.awQueryTask)
    public static class AWQueryTaskResponse extends ResponseMessage {
        @MessageField(name = "t")
        public ViewAWTask task;
    }

    @MessageAction(action = RPCAction.awRewardTask)
    public static class AWRewardTaskRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.awRewardTask)
    public static class AWRewardTaskResponse extends ResponseMessage {
        /**
         * Official client dd_mb_caw_battlesupply.txt:68 expects flat triplet array:
         * [gid1, level1, count1, gid2, level2, count2, ...].
         */
        @MessageField(name = "r")
        public List<Integer> rewards = new ArrayList<Integer>();

        @MessageField(name = "t")
        public ViewAWTask task;
    }

    @MessageAction(action = RPCAction.awQueryReward)
    public static class AWQueryRewardRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.awQueryReward)
    public static class AWQueryRewardResponse extends ResponseMessage {
        @MessageField(name = "t")
        public ViewAWTask task;

        @MessageField(name = "tiers")
        public List<ViewAWTask> tiers = new ArrayList<ViewAWTask>();
    }

    @MessageAction(action = RPCAction.awQueryBattleScore)
    public static class AWQueryBattleScoreRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.awQueryBattleScore)
    public static class AWQueryBattleScoreResponse extends ResponseMessage {
        @MessageField(name = "k_sc")
        public Long killScore;

        @MessageField(name = "p_sc")
        public Long personalScore;

        @MessageField(name = "u_rank_idx")
        public Integer personalScoreRank;
    }

    @MessageAction(action = RPCAction.awQueryHistory)
    public static class AWQueryHistoryRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.awQueryHistory)
    public static class AWQueryHistoryResponse extends ResponseMessage {
        @MessageField(name = "h")
        public List<ViewAWHistoryEntry> history = new ArrayList<ViewAWHistoryEntry>();
    }

    @MessageAction(action = RPCAction.awRankBoard)
    public static class AWRankBoardRequest extends RequestMessage {
        @MessageField(name = "rt")
        public Integer rankType;
    }

    @MessageAction(action = RPCAction.awRankBoard)
    public static class AWRankBoardResponse extends ResponseMessage {
        @MessageField(name = "rank")
        public ViewRankUserInfo rank;
    }

    @MessageAction(action = RPCAction.awUpdateUserData)
    public static class AWUpdateUserDataRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.awUpdateUserData)
    public static class AWUpdateUserDataResponse extends ResponseMessage {
        @MessageField(name = "user_data")
        public ViewCAWUpdateUserData userData;
    }

    @MessageAction(action = RPCAction.awEnterWildMap)
    public static class AWEnterWildMapRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.awEnterWildMap)
    public static class AWEnterWildMapResponse extends ResponseMessage {
        @MessageField(name = "user_data")
        public ViewCAWUpdateUserData userData;
    }

    @MessageAction(action = RPCAction.awStartMarch)
    public static class AWStartMarchRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.awStartMarch)
    public static class AWStartMarchResponse extends ResponseMessage {
        @MessageField(name = "user_data")
        public ViewCAWUpdateUserData userData;

        @MessageField(name = "t")
        public ViewAWTask task;
    }

    @MessageAction(action = RPCAction.awHealHospital)
    public static class AWHealHospitalRequest extends RequestMessage {
        @MessageField(name = "soldiers")
        public List<Integer> soldiers = new ArrayList<Integer>();

        @MessageField(name = "directComplete")
        public Boolean directComplete;

        @MessageField(name = "useMojo")
        public Boolean useMojo;
    }

    @MessageAction(action = RPCAction.awHealHospital)
    public static class AWHealHospitalResponse extends ResponseMessage {
        @MessageField(name = "user_data")
        public ViewCAWUpdateUserData userData;
    }

    @MessageAction(action = RPCAction.awSpeedUpHospital)
    public static class AWSpeedUpHospitalRequest extends RequestMessage {
        @MessageField(name = "sui")
        public List<Integer> speedUpItems = new ArrayList<Integer>();

        @MessageField(name = "mojo")
        public Boolean useMojo;
    }

    @MessageAction(action = RPCAction.awSpeedUpHospital)
    public static class AWSpeedUpHospitalResponse extends ResponseMessage {
        @MessageField(name = "user_data")
        public ViewCAWUpdateUserData userData;
    }

    @MessageAction(action = RPCAction.awAddWallHp)
    public static class AWAddWallHpRequest extends RequestMessage {
        @MessageField(name = "um")
        public Boolean useMojo;

        @MessageField(name = "g")
        public Integer gid;

        @MessageField(name = "l")
        public Integer level;

        @MessageField(name = "c")
        public Integer count;
    }

    @MessageAction(action = RPCAction.awAddWallHp)
    public static class AWAddWallHpResponse extends ResponseMessage {
        @MessageField(name = "user_data")
        public ViewCAWUpdateUserData userData;
    }

    @MessageAction(action = RPCAction.awEnd)
    public static class AWEndRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.awEnd)
    public static class AWEndResponse extends ResponseMessage {
        @MessageField(name = "s")
        public Integer stage;

        @MessageField(name = "u_s")
        public Long userScore;

        @MessageField(name = "n_r")
        public Boolean needRestart;
    }

    @MessageAction(action = RPCAction.awTotalRankBoard)
    public static class AWTotalRankBoardRequest extends RequestMessage {
        @MessageField(name = "rt")
        public Integer rankType;
    }

    @MessageAction(action = RPCAction.awTotalRankBoard)
    public static class AWTotalRankBoardResponse extends ResponseMessage {
        @MessageField(name = "rank")
        public ViewRankUserInfo rank;
    }

    @MessageAction(action = RPCAction.awQueryUserRank)
    public static class AWQueryUserRankRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.awQueryUserRank)
    public static class AWQueryUserRankResponse extends ResponseMessage {
        @MessageField(name = "rank")
        public ViewRankUserInfo rank;
    }

    @MessageAction(action = RPCAction.awSyncBattleField)
    public static class AWSyncBattleFieldRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.awSyncBattleField)
    public static class AWSyncBattleFieldResponse extends ResponseMessage {
        @MessageField(name = "u_d")
        public ViewCAWUpdateUserData userData;
    }

    // =========================================================================
    // Static Conf DTOs for Conf.java (Wave 5.1: AllianceDuel + AncientWar)
    // =========================================================================

    public static class ConfAllianceDuelTheme extends MessageBase {
        @MessageField(name = "id")
        public Integer id;

        @MessageField(name = "sty")
        public Integer stageType;

        @MessageField(name = "ss")
        public Integer stageScore;

        @MessageField(name = "sname")
        public String stageName;

        @MessageField(name = "sticon")
        public String stageIcon;

        @MessageField(name = "sdesc")
        public String stageDes;

        @MessageField(name = "sd")
        public Integer startDay;

        @MessageField(name = "ed")
        public Integer endDay;

        @MessageField(name = "bnn")
        public String bannerName;

        @MessageField(name = "tasks")
        public List<Integer> tasks = new ArrayList<Integer>();

        @MessageField(name = "sr")
        public List<Reward> rewards = new ArrayList<Reward>();
    }

    public static class ConfAllianceDuelTask extends MessageBase {
        @MessageField(name = "id")
        public Integer id;

        @MessageField(name = "ty")
        public Integer type;

        @MessageField(name = "n")
        public String name;

        @MessageField(name = "desc")
        public String desc;

        @MessageField(name = "ico")
        public String icon;

        @MessageField(name = "jid")
        public Integer jumpId;

        @MessageField(name = "s")
        public Integer score;

        @MessageField(name = "t")
        public Integer targetNum;

        @MessageField(name = "cond1")
        public Integer cond1;

        @MessageField(name = "cond2")
        public Integer cond2;
    }

    public static class ConfAllianceDuelWeekReward extends MessageBase {
        @MessageField(name = "id")
        public Integer id;

        @MessageField(name = "s")
        public Long scoreLimit;

        @MessageField(name = "winr")
        public List<Reward> winRewards = new ArrayList<Reward>();

        @MessageField(name = "failr")
        public List<Reward> failRewards = new ArrayList<Reward>();
    }

    public static class ConfAllianceDuelRankReward extends MessageBase {
        @MessageField(name = "id")
        public Integer id;

        @MessageField(name = "min")
        public Integer min;

        @MessageField(name = "max")
        public Integer max;

        @MessageField(name = "dr")
        public List<Reward> dayRewards = new ArrayList<Reward>();

        @MessageField(name = "wr")
        public List<Reward> weekRewards = new ArrayList<Reward>();
    }

    public static class ConfAllianceDuelConst extends MessageBase {
        @MessageField(name = "curr_r")
        public Integer cureRate;

        @MessageField(name = "def_per")
        public Integer defencePercent;

        @MessageField(name = "end_vh")
        public Integer endHour;

        @MessageField(name = "jalli_lvl")
        public Integer alliLevelLimit;

        @MessageField(name = "jalli_r")
        public Integer alliRankLimit;

        @MessageField(name = "jc_lvl")
        public Integer castleLevelLimit;

        @MessageField(name = "jcalli_r")
        public Integer allianceCrossServerLimit;

        @MessageField(name = "jmemc")
        public Integer alliPersonNumberLimit;

        @MessageField(name = "pre_d")
        public Integer preTime;

        @MessageField(name = "start_wd")
        public Integer startWeek;

        @MessageField(name = "weekl")
        public Integer week;

        @MessageField(name = "move_cd")
        public Integer moveCD;

        @MessageField(name = "td_r_min_s")
        public Integer themeRankLimit;

        @MessageField(name = "t_r_min_s")
        public Integer totalRankLimit;
    }

    public static class ConfAncientWoundReward extends MessageBase {
        @MessageField(name = "pop")
        public Long population;

        @MessageField(name = "r")
        public List<Reward> rewards = new ArrayList<Reward>();
    }

    public static class ConfAncientConstant extends MessageBase {
        @MessageField(name = "f_p")
        public List<Integer> fogPrice = new ArrayList<Integer>();

        @MessageField(name = "p_p")
        public List<Integer> protectPrice = new ArrayList<Integer>();

        @MessageField(name = "j_cost")
        public List<Integer> joinCost = new ArrayList<Integer>();

        @MessageField(name = "j_lv")
        public List<Integer> joinLv = new ArrayList<Integer>();

        @MessageField(name = "j_count")
        public Integer joinCount;

        @MessageField(name = "wo_r_lv")
        public Integer woundedRewardSoliderLv;
    }
}
