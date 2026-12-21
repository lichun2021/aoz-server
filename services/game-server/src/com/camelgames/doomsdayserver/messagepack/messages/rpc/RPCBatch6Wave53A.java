package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.ArrayList;
import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleData;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliance;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailPvp;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCAction;

/**
 * AOZ 1.3.885 Phase 5 Wave 5.3A MessagePack DTOs, Official RPC Definitions (56 actions) & Static Conf DTOs.
 *
 * Verified verbatim against official-apk/extracted/lua/:
 *   1. 3087 WorldDuel / DW (15 RPC actions: 971180-971195):
 *      activity_worldduel/configs/*, battleengine/configs/duelwarbuffextraconfigs.txt,
 *      activity_worldduel/datas/*, activity_worldduel/activityworldduelglobal.txt,
 *      activity_worldduel/activityworlddueldatacache.txt, activity_worldduel/ui/*
 *   2. 3075 CampaignFight / CW (41 RPC actions: 930440-930498):
 *      campaignfight/config/*, battleengine/configs/campaignfightitemconfigs.txt,
 *      campaignfight/data/*, campaignfight/cf_global.txt, campaignfight/manager.txt,
 *      campaignfight/mapbuilder.txt, campaignfight/model/cf_model.txt, campaignfight/ui/**,
 *      network/commonresponse.txt, network/serverapi.txt, configs/configsmanager.txt
 */
public class RPCBatch6Wave53A {

    // ==================== Module A: 3087 WorldDuel / DW (15 actions) ====================
    public static final int ACTION_DW_PANEL = 971180;
    public static final int ACTION_DW_RANK = 971181;
    public static final int ACTION_DW_BP = 971182;
    public static final int ACTION_DW_BUFF_OPERATE = 971183;
    public static final int ACTION_DW_TROOP_SETTING = 971184;
    public static final int ACTION_DW_PVE = 971185;
    public static final int ACTION_DW_TROOP_DETAIL = 971186;
    public static final int ACTION_DW_YESTERDAY_REPORT = 971187;
    public static final int ACTION_DW_BATTLE_REPORT = 971188;
    public static final int ACTION_DW_STATUS_REWARD = 971189;
    public static final int ACTION_DW_ACCUMULATE_REWARD = 971190;
    public static final int ACTION_DUEL_WAR_BATTLE_REPORT = 971192;
    public static final int ACTION_DUEL_WAR_BATTLE_MAIL_PVP = 971193;
    public static final int ACTION_DUEL_WAR_FINISH_GUIDE = 971194;
    public static final int ACTION_DUEL_WAR_BATTLE_MAIL_PVE = 971195;

    // ==================== Module B: 3075 CampaignFight / CW (41 actions) ====================
    public static final int ACTION_CW_QUERY_INFO = 930440;
    public static final int ACTION_CW_CHOOSE_TIME = 930441;
    public static final int ACTION_CW_SYNC_MAP_DATA = 930442;
    public static final int ACTION_CW_JOIN = 930444;
    public static final int ACTION_CW_UPDATE_USER_DATA = 930445;
    public static final int ACTION_CHAT_IN_CAMP_WAR_COMMAND = 930447;
    public static final int ACTION_CW_MOVE_TROOP = 930448;
    public static final int ACTION_CW_SPY = 930450;
    public static final int ACTION_CW_ITEM_BUY = 930453;
    public static final int ACTION_CW_QUERY_INSPIRE = 930454;
    public static final int ACTION_CW_INSPIRE = 930455;
    public static final int ACTION_CW_USE_ITEM = 930456;
    public static final int ACTION_CW_REPLAY_SHARE = 930459;
    public static final int ACTION_CW_HEAL_HOSPITAL = 930460;
    public static final int ACTION_CW_HOSPITAL_HARVEST = 930461;
    public static final int ACTION_CW_SPEED_UP_HOSPITAL = 930462;
    public static final int ACTION_CW_QUERY_STAGE = 930463;
    public static final int ACTION_CW_REWARD_STAGE = 930464;
    public static final int ACTION_CW_QUERY_PAY_SCORE = 930466;
    public static final int ACTION_CW_PAY_SCORE_REWARD = 930467;
    public static final int ACTION_CW_SET_TROOP = 930468;
    public static final int ACTION_CW_SYNC_TERRI_SCORE = 930469;
    public static final int ACTION_CW_QUERY_ALLI_RANK = 930470;
    public static final int ACTION_CW_QUERY_USER_RANK = 930471;
    public static final int ACTION_CW_LEAVE = 930472;
    public static final int ACTION_CW_GET_DEFENCE_INFO = 930473;
    public static final int ACTION_CW_END = 930474;
    public static final int ACTION_CW_SHARE_NODE_POS = 930476;
    public static final int ACTION_CW_SYNC_BATTLE_FIELD = 930479;
    public static final int ACTION_CW_GET_ALLIANCE_RECORD = 930482;
    public static final int ACTION_CW_GET_ALLIANCE_RECORD_RANK = 930483;
    public static final int ACTION_CW_QUERY_USER_BP = 930487;
    public static final int ACTION_CW_USER_BP_REWARD = 930488;
    public static final int ACTION_CW_USER_BP_BUY_SCORE = 930489;
    public static final int ACTION_CW_QUERY_GROUP_RANK = 930490;
    public static final int ACTION_CW_CLEAR_TIP = 930492;
    public static final int ACTION_CW_GET_CAMP_RECORD = 930493;
    public static final int ACTION_CW_ENTER = 930494;
    public static final int ACTION_CW_BACK_HOME = 930495;
    public static final int ACTION_CW_SET_TROOP_ITEM = 930496;
    public static final int ACTION_CW_QUIT = 930498;

    // =========================================================================
    // Shared Extended Views (subclassing framework/game-server Views without modifying them)
    // =========================================================================

    public static class ViewWave53AUser extends ViewUserSimple {
        private static final long serialVersionUID = 1L;

        @MessageField(name = "cw_ladd_s")
        public Long cwLadderScore;

        @MessageField(name = "nn_eff")
        public Integer nicknameEffect;
    }

    public static class ViewWave53AAlliance extends ViewAlliance {
        // Parent ViewAlliance already exposes id, s_name, name, c_i, power, m_c, flag,
        // crs, cri, server_id, sw_ladder_xp.
    }

    public static class ViewWave53AMailPvp extends ViewMailPvp {
        @MessageField(name = "v7")
        public Integer v7;

        @MessageField(name = "dw_wid")
        public Long duelWarId;
    }

    // =========================================================================
    // MODULE A: 3087 WorldDuel / DW Views & 15 RPCs (971180 - 971195)
    // =========================================================================

    public static class ViewDuelWarServerInfo extends MessageBase {
        @MessageField(name = "s_f")
        public Integer serverFlag;

        @MessageField(name = "s_i")
        public Integer serverId;

        @MessageField(name = "s_s")
        public Long serverScore;
    }

    public static class ViewDuelWarPreviewGroupInfo extends MessageBase {
        @MessageField(name = "g_i")
        public Integer groupId;

        @MessageField(name = "g_n")
        public List<Integer> groupServers = new ArrayList<Integer>();
    }

    public static class ViewDuelWarPreviewInfo extends MessageBase {
        @MessageField(name = "c_d_t")
        public Long countDownTimestamp; // epoch millis

        @MessageField(name = "p_g")
        public List<ViewDuelWarPreviewGroupInfo> previewGroup = new ArrayList<ViewDuelWarPreviewGroupInfo>();
    }

    public static class ViewDuelWarUserInfo extends MessageBase {
        @MessageField(name = "atk")
        public ViewWave53AUser attacker;

        @MessageField(name = "atk_s")
        public Long atkScore;

        @MessageField(name = "atk_w_i")
        public List<Integer> atkWinInfo = new ArrayList<Integer>();

        @MessageField(name = "def")
        public ViewWave53AUser defender;

        @MessageField(name = "def_s")
        public Long defScore;

        @MessageField(name = "def_w_i")
        public List<Integer> defWinInfo = new ArrayList<Integer>();
    }

    public static class ViewDuelWarGroupInfo extends MessageBase {
        @MessageField(name = "atk_s")
        public ViewDuelWarServerInfo atkServer;

        @MessageField(name = "def_s")
        public ViewDuelWarServerInfo defServer;

        @MessageField(name = "m_d")
        public ViewDuelWarUserInfo myDuel;

        @MessageField(name = "user_duels")
        public List<ViewDuelWarUserInfo> userDuels = new ArrayList<ViewDuelWarUserInfo>();
    }

    public static class ViewDuelWarFinalInfo extends MessageBase {
        @MessageField(name = "atk_s")
        public ViewDuelWarServerInfo atkServer;

        @MessageField(name = "def_s")
        public ViewDuelWarServerInfo defServer;

        @MessageField(name = "m_d")
        public ViewDuelWarUserInfo myDuel;

        @MessageField(name = "r")
        public Integer rank;

        @MessageField(name = "s_b")
        public Integer scoreBonus;

        @MessageField(name = "user_duels")
        public List<ViewDuelWarUserInfo> userDuels = new ArrayList<ViewDuelWarUserInfo>();
    }

    public static class ViewDuelWarScheduleServerInfo extends MessageBase {
        @MessageField(name = "atk_s")
        public ViewDuelWarServerInfo atkServer;

        @MessageField(name = "def_s")
        public ViewDuelWarServerInfo defServer;

        @MessageField(name = "group")
        public Integer group;

        @MessageField(name = "r")
        public Integer rank;
    }

    public static class ViewDuelWarScheduleInfo extends MessageBase {
        @MessageField(name = "sd")
        public List<ViewDuelWarScheduleServerInfo> serverDuels = new ArrayList<ViewDuelWarScheduleServerInfo>();

        @MessageField(name = "st")
        public Integer status;

        @MessageField(name = "w")
        public Integer win; // -1=pending, 0=lose, 1=win
    }

    public static class ViewDuelWarEndView extends MessageBase {
        @MessageField(name = "t_s")
        public ViewDuelWarServerInfo topServer;

        @MessageField(name = "t_u")
        public List<ViewWave53AUser> topUsers = new ArrayList<ViewWave53AUser>();
    }

    public static class ViewDuelWarPopMessage extends MessageBase {
        @MessageField(name = "atk_u")
        public ViewWave53AUser atkUser;

        @MessageField(name = "def_u")
        public ViewWave53AUser defUser;

        @MessageField(name = "m_s")
        public Long myScore;

        @MessageField(name = "n_o")
        public ViewWave53AUser newOpponent;

        @MessageField(name = "st")
        public Integer status;

        @MessageField(name = "t_s")
        public Long totalScore;

        @MessageField(name = "w")
        public Boolean win;

        @MessageField(name = "s_w")
        public Boolean serverWin;
    }

    public static class ViewDuelWarServerRankEntry extends MessageBase {
        @MessageField(name = "r")
        public Integer rank;

        @MessageField(name = "s_f")
        public Integer serverFlag;

        @MessageField(name = "s_id")
        public Integer serverId;

        @MessageField(name = "s")
        public Long score;
    }

    public static class ViewDuelWarBpTier extends MessageBase {
        @MessageField(name = "ar")
        public List<Reward> advancedRewards = new ArrayList<Reward>();

        @MessageField(name = "exp")
        public Integer exp;

        @MessageField(name = "g_r")
        public Integer gachaReward; // 0=normal tier, 1=max-level gacha tier

        @MessageField(name = "r")
        public List<Reward> rewards = new ArrayList<Reward>();

        @MessageField(name = "s")
        public Integer status; // 0=locked, 1=claimable, 2=claimed
    }

    public static class ViewDuelWarBpTask extends MessageBase {
        @MessageField(name = "cc")
        public Integer curCount;

        @MessageField(name = "desc")
        public String desc;

        @MessageField(name = "j_id")
        public Integer jumpId;

        @MessageField(name = "r_sc")
        public Integer rewardScore;

        @MessageField(name = "rewards")
        public List<Reward> rewards = new ArrayList<Reward>();

        @MessageField(name = "st")
        public Integer status; // 0=in progress, 1=claimable, 2=claimed

        @MessageField(name = "tc")
        public Integer targetCount;

        @MessageField(name = "ti")
        public Integer taskId;

        @MessageField(name = "tl")
        public Integer targetLvl;

        @MessageField(name = "tt")
        public Integer taskType;
    }

    public static class ViewDuelWarBuffItem extends MessageBase {
        @MessageField(name = "b_id")
        public Integer buffId;

        @MessageField(name = "e_g")
        public Integer extraGid;

        @MessageField(name = "c_t")
        public Long createTime;

        @MessageField(name = "i")
        public Integer index;
    }

    public static class ViewDuelWarBuffGrid extends MessageBase {
        @MessageField(name = "i")
        public ViewDuelWarBuffItem item;

        @MessageField(name = "l_t")
        public Integer lockType; // 0=unlocked, 1=BP lock, 2=time lock, 3=unlockable hint, 4=PVE lock

        @MessageField(name = "lo")
        public Boolean lock;

        @MessageField(name = "u_l_t")
        public Long unlockTime; // epoch millis when lockType == 2
    }

    public static class ViewDuelWarBuffUpgrade extends MessageBase {
        @MessageField(name = "c_i")
        public List<ViewDuelWarBuffItem> costItems = new ArrayList<ViewDuelWarBuffItem>();

        @MessageField(name = "o_i")
        public List<ViewDuelWarBuffItem> obtainItem = new ArrayList<ViewDuelWarBuffItem>();
    }

    public static class ViewDuelWarBattleUserInfo extends MessageBase {
        @MessageField(name = "atk")
        public ViewWave53AUser attacker;

        @MessageField(name = "atk_s")
        public Long atkScore;

        @MessageField(name = "atk_w_i")
        public List<Integer> atkWinInfo = new ArrayList<Integer>();

        @MessageField(name = "br_i")
        public Long battleReportId;

        @MessageField(name = "def")
        public ViewWave53AUser defender;

        @MessageField(name = "def_s")
        public Long defScore;

        @MessageField(name = "def_w_i")
        public List<Integer> defWinInfo = new ArrayList<Integer>();

        @MessageField(name = "w_u_i")
        public Long winUserId;
    }

    public static class ViewDuelWarBattleInfo extends MessageBase {
        @MessageField(name = "atk_s")
        public ViewDuelWarServerInfo atkServer;

        @MessageField(name = "def_s")
        public ViewDuelWarServerInfo defServer;

        @MessageField(name = "user_bats")
        public List<ViewDuelWarBattleUserInfo> userBattleList = new ArrayList<ViewDuelWarBattleUserInfo>();

        @MessageField(name = "win_s")
        public Integer winServer;
    }

    public static class ViewDuelWarDailyRewardStatus extends MessageBase {
        @MessageField(name = "score")
        public Integer score;

        @MessageField(name = "status")
        public Integer status; // 0=unreached, 1=claimable, 2=claimed
    }

    public static class ViewDuelWarServerReward extends MessageBase {
        @MessageField(name = "l_r_st")
        public Integer loseRewardStatus;

        @MessageField(name = "l_s_r")
        public List<Reward> loseServerRewards = new ArrayList<Reward>();

        @MessageField(name = "w_r_st")
        public Integer winRewardStatus;

        @MessageField(name = "w_s_r")
        public List<Reward> winServerRewards = new ArrayList<Reward>();
    }

    public static class ViewDuelWarAccumulateReward extends MessageBase {
        @MessageField(name = "id")
        public Integer id;

        @MessageField(name = "r_sc")
        public Integer requireScore;

        @MessageField(name = "r_st")
        public Integer rewardStatus; // 0=locked, 1=claimable, 2=claimed

        @MessageField(name = "re")
        public List<Reward> rewards = new ArrayList<Reward>();
    }

    // 1. dWPanel (971180)
    @MessageAction(action = RPCAction.dWPanel)
    public static class DWPanelRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.dWPanel)
    public static class DWPanelResponse extends ResponseMessage {
        @MessageField(name = "st")
        public Integer status; // DWState 1..12

        @MessageField(name = "p")
        public ViewDuelWarPreviewInfo previewInfo;

        @MessageField(name = "n_g")
        public Boolean needGuide;

        @MessageField(name = "qu")
        public Boolean qualify;

        @MessageField(name = "f_i")
        public ViewDuelWarFinalInfo finalInfo;

        @MessageField(name = "g_i")
        public ViewDuelWarGroupInfo groupInfo;

        @MessageField(name = "tips")
        public List<Integer> tips = new ArrayList<Integer>(); // [rwdRed, bpRed, buffRed]

        @MessageField(name = "s_g_i")
        public List<ViewDuelWarScheduleInfo> scheduleInfos = new ArrayList<ViewDuelWarScheduleInfo>();

        @MessageField(name = "f_c_d_t")
        public Long finalCountDownTimestamp; // epoch millis

        @MessageField(name = "e_v")
        public ViewDuelWarEndView endView;

        @MessageField(name = "p_m")
        public ViewDuelWarPopMessage popMessage;

        @MessageField(name = "c_b_c")
        public Integer chooseBuffCount;

        @MessageField(name = "c_d_t")
        public Long countDownTimestamp; // epoch millis
    }

    // 2. dWRank (971181)
    @MessageAction(action = RPCAction.dWRank)
    public static class DWRankRequest extends RequestMessage {
        @MessageField(name = "r_t")
        public Integer rankType; // 1=personal, 2=server/world
    }

    @MessageAction(action = RPCAction.dWRank)
    public static class DWRankResponse extends ResponseMessage {
        @MessageField(name = "m_r")
        public ViewWave53AUser myRank;

        @MessageField(name = "r_l")
        public List<ViewWave53AUser> rankList = new ArrayList<ViewWave53AUser>();

        @MessageField(name = "m_s_r")
        public ViewDuelWarServerRankEntry myServerRank;

        @MessageField(name = "s_r_l")
        public List<ViewDuelWarServerRankEntry> serverRankList = new ArrayList<ViewDuelWarServerRankEntry>();
    }

    // 3. dWBp (971182)
    @MessageAction(action = RPCAction.dWBp)
    public static class DWBpRequest extends RequestMessage {
        @MessageField(name = "o_t")
        public Integer opType; // 0=query, 1=claim tier, 2=gacha draw, 3=claim task

        @MessageField(name = "t")
        public Integer target;
    }

    @MessageAction(action = RPCAction.dWBp)
    public static class DWBpResponse extends ResponseMessage {
        @MessageField(name = "b_bp")
        public Boolean buyBp;

        @MessageField(name = "exp")
        public Integer exp;

        @MessageField(name = "bp_v")
        public List<ViewDuelWarBpTier> bpView = new ArrayList<ViewDuelWarBpTier>();

        @MessageField(name = "g_r_c")
        public Integer gachaRewardCount;

        @MessageField(name = "g_rs")
        public List<Reward> gachaRewards = new ArrayList<Reward>();

        @MessageField(name = "s_r")
        public List<Reward> showReward = new ArrayList<Reward>();

        @MessageField(name = "si")
        public List<Reward> showIcon = new ArrayList<Reward>();

        @MessageField(name = "ss")
        public List<Reward> specialShow = new ArrayList<Reward>();

        @MessageField(name = "tasks")
        public List<ViewDuelWarBpTask> tasks = new ArrayList<ViewDuelWarBpTask>();

        @MessageField(name = "ttl")
        public Long taskTimeLeft; // epoch seconds
    }

    // 4. dWBuffOperate (971183)
    @MessageAction(action = RPCAction.dWBuffOperate)
    public static class DWBuffOperateRequest extends RequestMessage {
        @MessageField(name = "o_t")
        public Integer opType; // 1=GetDatas, 2=GetBuff, 3=Blend, 4=Save, 5=Delete, 6=Unlock

        @MessageField(name = "p_b_i")
        public List<Integer> preserveBuffIndex = new ArrayList<Integer>();
    }

    @MessageAction(action = RPCAction.dWBuffOperate)
    public static class DWBuffOperateResponse extends ResponseMessage {
        @MessageField(name = "b_g")
        public List<ViewDuelWarBuffGrid> buffGrids = new ArrayList<ViewDuelWarBuffGrid>();

        @MessageField(name = "d_c")
        public Integer drawCount;

        @MessageField(name = "f_d_c")
        public Integer freeDrawCount;

        @MessageField(name = "b_id")
        public Integer newBuffId;

        @MessageField(name = "b_u")
        public List<ViewDuelWarBuffUpgrade> buffUpgrades = new ArrayList<ViewDuelWarBuffUpgrade>();
    }

    // 5. dWTroopSetting (971184)
    @MessageAction(action = RPCAction.dWTroopSetting)
    public static class DWTroopSettingRequest extends RequestMessage {
        @MessageField(name = "soldiers")
        public List<Integer> soldiers = new ArrayList<Integer>();

        @MessageField(name = "fighter_id")
        public Long fighterId;
    }

    @MessageAction(action = RPCAction.dWTroopSetting)
    public static class DWTroopSettingResponse extends ResponseMessage {
        @MessageField(name = "ar")
        public List<Integer> soldiers = new ArrayList<Integer>();

        @MessageField(name = "f_id")
        public Long fighterId;

        @MessageField(name = "s_l")
        public Integer soldierLimit;

        @MessageField(name = "z_l")
        public Integer zombieLimit;
    }

    // 6. dWPve (971185)
    @MessageAction(action = RPCAction.dWPve)
    public static class DWPveRequest extends RequestMessage {
        @MessageField(name = "c_st")
        public Integer clientStatus;

        @MessageField(name = "o_t")
        public Integer opType; // 1=query today battle, 2=execute PVE fight
    }

    @MessageAction(action = RPCAction.dWPve)
    public static class DWPveResponse extends ResponseMessage {
        @MessageField(name = "enemys")
        public List<ViewWave53AUser> enemys = new ArrayList<ViewWave53AUser>();

        @MessageField(name = "all_s")
        public Long allScore;

        @MessageField(name = "m_s")
        public Integer maxScore;

        @MessageField(name = "wave")
        public Integer wave;

        @MessageField(name = "d_r")
        public Boolean hasDailyRewardRed;

        @MessageField(name = "pvp_y_r_id")
        public Long rivalLastDayReportId;

        @MessageField(name = "n_p_i")
        public Integer nextRwdScore;

        @MessageField(name = "pvp_en")
        public ViewWave53AUser pvpEnemy;

        @MessageField(name = "p_m_r")
        public Boolean hasReportRed;

        @MessageField(name = "p_f_c")
        public Integer pveFightCount;

        @MessageField(name = "m_c")
        public Integer mojoCost;

        @MessageField(name = "c_d_t")
        public Long countDownTimestamp; // epoch millis

        // Battle result fields (populated on opType == 2 for DD_MB_WD_BattleResult)
        @MessageField(name = "pl_id")
        public Long playBackId;

        @MessageField(name = "b_s")
        public Integer baseScore;

        @MessageField(name = "w_s")
        public Integer waveScore;

        @MessageField(name = "w_r")
        public Integer waveRatio;

        @MessageField(name = "a_s")
        public Integer addScore;

        @MessageField(name = "a_s_r")
        public Integer addScoreRatio;

        @MessageField(name = "s")
        public Integer totalBattleScore;

        @MessageField(name = "f_b_c")
        public Integer freeBuffCount;

        @MessageField(name = "f_g_c")
        public Integer freeGridCount;
    }

    // 7. dWTroopDetail (971186)
    @MessageAction(action = RPCAction.dWTroopDetail)
    public static class DWTroopDetailRequest extends RequestMessage {
        @MessageField(name = "st")
        public Integer status;

        @MessageField(name = "uid")
        public Long targetUserId;
    }

    @MessageAction(action = RPCAction.dWTroopDetail)
    public static class DWTroopDetailResponse extends ResponseMessage {
        @MessageField(name = "ar")
        public List<Integer> troopSoldiers = new ArrayList<Integer>();

        @MessageField(name = "b_t")
        public List<ViewDuelWarBuffGrid> buffGrids = new ArrayList<ViewDuelWarBuffGrid>();

        @MessageField(name = "i_b")
        public List<Integer> itemBuffs = new ArrayList<Integer>();

        @MessageField(name = "f_p")
        public Integer fightPower;

        @MessageField(name = "t_p_l")
        public List<Integer> titanPowerList = new ArrayList<Integer>();

        @MessageField(name = "user")
        public ViewWave53AUser user;

        @MessageField(name = "s_l")
        public Integer soldierLimit;

        @MessageField(name = "z_l")
        public Integer zombieLimit;

        @MessageField(name = "f_id")
        public Long fighterId;

        @MessageField(name = "pvp_y_r_id")
        public Long rivalLastDayReportId;
    }

    // 8. dWYesterdayReport (971187)
    @MessageAction(action = RPCAction.dWYesterdayReport)
    public static class DWYesterdayReportRequest extends RequestMessage {
        @MessageField(name = "s_id")
        public Integer serverId;

        @MessageField(name = "st")
        public Integer status;
    }

    @MessageAction(action = RPCAction.dWYesterdayReport)
    public static class DWYesterdayReportResponse extends ResponseMessage {
        @MessageField(name = "b_g_i")
        public ViewDuelWarBattleInfo battleInfo;
    }

    // 9. dWBattleReport (971188)
    @MessageAction(action = RPCAction.dWBattleReport)
    public static class DWBattleReportRequest extends RequestMessage {
        @MessageField(name = "r_id")
        public Long reportId;
    }

    @MessageAction(action = RPCAction.dWBattleReport)
    public static class DWBattleReportResponse extends ResponseMessage {
        @MessageField(name = "report")
        public BattleData report;

        @MessageField(name = "v")
        public ViewWave53AMailPvp mail;
    }

    // 10. dWStatusReward (971189)
    @MessageAction(action = RPCAction.dWStatusReward)
    public static class DWStatusRewardRequest extends RequestMessage {
        @MessageField(name = "o_t")
        public Integer opType; // 0=query, 1=claim daily score tier, 2=claim server win/lose reward

        @MessageField(name = "p")
        public Integer param;
    }

    @MessageAction(action = RPCAction.dWStatusReward)
    public static class DWStatusRewardResponse extends ResponseMessage {
        @MessageField(name = "s_c")
        public Integer myScore;

        @MessageField(name = "st_rs")
        public List<ViewDuelWarDailyRewardStatus> dailyRewards = new ArrayList<ViewDuelWarDailyRewardStatus>();

        @MessageField(name = "sv_r")
        public ViewDuelWarServerReward serverReward;

        @MessageField(name = "s_r")
        public List<Reward> grantedRewards = new ArrayList<Reward>();
    }

    // 11. dWAccumulateReward (971190) - also shared by DWSyncUserEnterData
    @MessageAction(action = RPCAction.dWAccumulateReward)
    public static class DWAccumulateRewardRequest extends RequestMessage {
        @MessageField(name = "o_t")
        public Integer opType; // null/1=query, 2=claim tier

        @MessageField(name = "p_s")
        public Integer param;
    }

    @MessageAction(action = RPCAction.dWAccumulateReward)
    public static class DWAccumulateRewardResponse extends ResponseMessage {
        @MessageField(name = "a_rs")
        public List<ViewDuelWarAccumulateReward> accumulateRewards = new ArrayList<ViewDuelWarAccumulateReward>();

        @MessageField(name = "c_i_c")
        public Integer chargeItemCount;

        @MessageField(name = "s_r")
        public List<Reward> grantedRewards = new ArrayList<Reward>();

        @MessageField(name = "q_s")
        public Integer qualifyStatus;

        @MessageField(name = "w_id")
        public Long warId;
    }

    // 12. duelWarBattleReport (971192)
    @MessageAction(action = RPCAction.duelWarBattleReport)
    public static class DuelWarBattleReportRequest extends RequestMessage {
        @MessageField(name = "id")
        public Long id;
    }

    @MessageAction(action = RPCAction.duelWarBattleReport)
    public static class DuelWarBattleReportResponse extends ResponseMessage {
        @MessageField(name = "report")
        public BattleData report;
    }

    // 13. duelWarBattleMailPvp (971193)
    @MessageAction(action = RPCAction.duelWarBattleMailPvp)
    public static class DuelWarBattleMailPvpRequest extends RequestMessage {
        @MessageField(name = "id")
        public Long mailId;
    }

    @MessageAction(action = RPCAction.duelWarBattleMailPvp)
    public static class DuelWarBattleMailPvpResponse extends ResponseMessage {
        @MessageField(name = "v")
        public ViewWave53AMailPvp mail;
    }

    // 14. duelWarFinishGuide (971194)
    @MessageAction(action = RPCAction.duelWarFinishGuide)
    public static class DuelWarFinishGuideRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.duelWarFinishGuide)
    public static class DuelWarFinishGuideResponse extends ResponseMessage {
        @MessageField(name = "n_g")
        public Boolean needGuide;
    }

    // 15. duelWarBattleMailPve (971195)
    @MessageAction(action = RPCAction.duelWarBattleMailPve)
    public static class DuelWarBattleMailPveRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.duelWarBattleMailPve)
    public static class DuelWarBattleMailPveResponse extends ResponseMessage {
        @MessageField(name = "v")
        public List<ViewWave53AMailPvp> mails = new ArrayList<ViewWave53AMailPvp>();
    }

    // =========================================================================
    // MODULE B: 3075 CampaignFight / CW Views & 41 RPCs (930440 - 930498)
    // =========================================================================

    public static class ViewCampWarStage extends MessageBase {
        @MessageField(name = "id")
        public Integer id; // CF_ActivityStatus 1..5

        @MessageField(name = "s_time")
        public Long startTime; // epoch seconds

        @MessageField(name = "e_time")
        public Long endTime; // epoch seconds

        @MessageField(name = "fight_s_begin")
        public Long startFightTime; // epoch seconds

        @MessageField(name = "fight_e_time")
        public Long endFightTime; // epoch seconds
    }

    public static class ViewCampWarRound extends MessageBase {
        @MessageField(name = "id")
        public Integer id;

        @MessageField(name = "curr_season")
        public Integer currentSeason;

        @MessageField(name = "curr_s")
        public Integer currentStage;

        @MessageField(name = "stage")
        public List<ViewCampWarStage> stageList = new ArrayList<ViewCampWarStage>();
    }

    public static class ViewCampWarMatchAlli extends MessageBase {
        @MessageField(name = "id")
        public Integer orderId; // 1=SkyLeague, 2=SunEmpire

        @MessageField(name = "alli")
        public ViewWave53AAlliance alliance;

        @MessageField(name = "win_c")
        public Integer winCount;
    }

    public static class ViewCampWarUserScore extends MessageBase {
        @MessageField(name = "is")
        public Integer itemScore;

        @MessageField(name = "inss")
        public Integer inspireScore;

        @MessageField(name = "ks")
        public Integer killScore;

        @MessageField(name = "s")
        public Integer totalScore;
    }

    public static class ViewCampWarSingleReward extends MessageBase {
        @MessageField(name = "p")
        public Integer targetScore;

        @MessageField(name = "r")
        public List<Reward> rewards = new ArrayList<Reward>();
    }

    public static class ViewCampWarExtraArmy extends MessageBase {
        @MessageField(name = "army")
        public List<Integer> army = new ArrayList<Integer>();

        @MessageField(name = "u")
        public Integer number;
    }

    public static class ViewCampWarFightTime extends MessageBase {
        @MessageField(name = "id")
        public Integer id; // 0, 1, 2

        @MessageField(name = "s")
        public Integer selectType; // 0=none, 1=firstChoose, 2=secondChoose

        @MessageField(name = "s_t")
        public Long startTime; // epoch seconds

        @MessageField(name = "serv_t")
        public Long serverTime; // epoch seconds
    }

    public static class ViewCampWarItemState extends MessageBase {
        @MessageField(name = "gid")
        public Integer gid;

        @MessageField(name = "count")
        public Integer count;

        @MessageField(name = "buy_count")
        public Integer buyCount;

        @MessageField(name = "use_count")
        public Integer useCount;
    }

    public static class ViewCampWarTroop extends MessageBase {
        @MessageField(name = "id")
        public Long id;

        @MessageField(name = "mt")
        public Integer marchType;

        @MessageField(name = "items")
        public List<Integer> items = new ArrayList<Integer>();

        @MessageField(name = "res")
        public List<Integer> resource = new ArrayList<Integer>();

        @MessageField(name = "fusr")
        public ViewWave53AUser fromUser;

        @MessageField(name = "tusr")
        public ViewWave53AUser toUser;

        @MessageField(name = "sta")
        public Integer state; // 0=NoArmy,1=InMarch,2=InNode,3=InBattle,4=WaitEnd,5=WaitAttack

        @MessageField(name = "slds")
        public List<Integer> soldiers = new ArrayList<Integer>();

        @MessageField(name = "tleft")
        public Integer timeLeft;

        @MessageField(name = "t_t")
        public Integer totalTime;

        @MessageField(name = "power")
        public Long power;

        @MessageField(name = "to")
        public Integer toNode;

        @MessageField(name = "from")
        public Integer fromNode;

        @MessageField(name = "wdr")
        public Boolean withDraw;

        @MessageField(name = "f_id")
        public Long fighterId;

        @MessageField(name = "st_t")
        public Integer stayTime;
    }

    public static class ViewCampWarWildTroop extends MessageBase {
        @MessageField(name = "name")
        public String name;

        @MessageField(name = "slds")
        public List<Integer> soldiers = new ArrayList<Integer>();

        @MessageField(name = "icon")
        public Long icon;

        @MessageField(name = "id")
        public Long id;
    }

    public static class ViewCampWarNode extends MessageBase {
        @MessageField(name = "id")
        public Integer id;

        @MessageField(name = "alli")
        public Long allianceId;

        @MessageField(name = "lv")
        public Integer level;

        @MessageField(name = "ib")
        public Boolean inBattle;

        @MessageField(name = "a_c")
        public Integer marchCountAttack;

        @MessageField(name = "d_c")
        public Integer marchCountDefence;

        @MessageField(name = "def")
        public Integer defenders;

        @MessageField(name = "h_d")
        public Boolean isPlayerIn;

        @MessageField(name = "s_t")
        public Long spyTime; // epoch seconds

        @MessageField(name = "aib")
        public Boolean allianceInBattle;

        @MessageField(name = "troops")
        public List<ViewCampWarTroop> troops;

        @MessageField(name = "buff")
        public List<Long> buff = new ArrayList<Long>(); // flat [gid, expireSec, ...]

        @MessageField(name = "bid")
        public Long battleId;
    }

    public static class ViewCampWarMapMarch extends MessageBase {
        @MessageField(name = "id")
        public Long id;

        @MessageField(name = "from_a")
        public Long fromAllianceId;

        @MessageField(name = "from_u")
        public Long fromUserId;

        @MessageField(name = "to_a")
        public Long toAllianceId;

        @MessageField(name = "to_u")
        public Long toUserId;

        @MessageField(name = "from_u_n")
        public String fromUserName;

        @MessageField(name = "from")
        public Integer fromNode;

        @MessageField(name = "to")
        public Integer toNode;

        @MessageField(name = "tl")
        public Integer timeLeft;

        @MessageField(name = "tot")
        public Integer totalTime;

        @MessageField(name = "wd")
        public Boolean withDraw;

        @MessageField(name = "m_t")
        public Integer marchType;

        @MessageField(name = "item_gids")
        public List<Integer> itemGids = new ArrayList<Integer>();

        @MessageField(name = "power")
        public Long power;

        @MessageField(name = "titan_a_i")
        public List<Integer> titanAdvanceInfo = new ArrayList<Integer>();
    }

    public static class ViewCampWarMapData extends MessageBase {
        @MessageField(name = "id")
        public Long id;

        @MessageField(name = "nds")
        public List<ViewCampWarNode> nodes = new ArrayList<ViewCampWarNode>();

        @MessageField(name = "trps")
        public List<ViewCampWarMapMarch> marches = new ArrayList<ViewCampWarMapMarch>();

        @MessageField(name = "rm_trps")
        public List<Long> removedMarchIds = new ArrayList<Long>();
    }

    public static class ViewCampWarTitanState extends MessageBase {
        @MessageField(name = "gid")
        public Integer gid;

        @MessageField(name = "idle")
        public Boolean idle;

        @MessageField(name = "ty")
        public Integer type;
    }

    public static class ViewCampWarPlaneState extends MessageBase {
        @MessageField(name = "gid")
        public Integer gid;

        @MessageField(name = "id")
        public Long id;

        @MessageField(name = "idle")
        public Boolean idle;
    }

    public static class ViewCampWarUserArmy extends MessageBase {
        @MessageField(name = "army")
        public List<Integer> army = new ArrayList<Integer>();

        @MessageField(name = "wd")
        public List<Integer> wounded = new ArrayList<Integer>();

        @MessageField(name = "trm")
        public List<Integer> treatment = new ArrayList<Integer>();

        @MessageField(name = "tr_t")
        public Integer treatTime;

        @MessageField(name = "all_army")
        public List<Integer> allArmy = new ArrayList<Integer>();

        @MessageField(name = "ins_a_tl")
        public Integer inspireAddLimit;

        @MessageField(name = "u_stage_r_tip")
        public Boolean battleScoreRed;

        @MessageField(name = "u_stage_r_f")
        public Boolean battleScoreAllRewarded;

        @MessageField(name = "tr")
        public ViewCampWarTroop troop;

        @MessageField(name = "t_st")
        public List<ViewCampWarTitanState> titanStates = new ArrayList<ViewCampWarTitanState>();

        @MessageField(name = "f_st")
        public List<ViewCampWarPlaneState> warplaneStates = new ArrayList<ViewCampWarPlaneState>();

        @MessageField(name = "rbp")
        public Integer backHomeCost;

        @MessageField(name = "ins_c")
        public Integer inspireTime;

        @MessageField(name = "u_rank_idx")
        public Integer personalScoreRank;
    }

    public static class ViewCampWarAllianceScore extends MessageBase {
        @MessageField(name = "id")
        public Long id;

        @MessageField(name = "s")
        public Long score;

        @MessageField(name = "n_c")
        public Integer nodeCount;

        @MessageField(name = "s_p")
        public Integer scorePerMin;
    }

    public static class ViewCampWarInspireEffect extends MessageBase {
        @MessageField(name = "msg")
        public String msg;

        @MessageField(name = "vl")
        public Integer value;

        @MessageField(name = "lv")
        public Integer level;
    }

    public static class ViewCampWarStageGoal extends MessageBase {
        @MessageField(name = "i")
        public Integer index;

        @MessageField(name = "m")
        public Integer maxScore;

        @MessageField(name = "s")
        public Integer status; // 0=locked, 1=claimable, 2=claimed

        @MessageField(name = "c")
        public Integer currentScore;

        @MessageField(name = "r")
        public List<Reward> rewards = new ArrayList<Reward>();
    }

    public static class ViewCampWarPayStage extends MessageBase {
        @MessageField(name = "s_id")
        public Integer stageId;

        @MessageField(name = "s")
        public Integer state; // 0=not complete, 1=claimable, 2=claimed

        @MessageField(name = "p")
        public Integer target;

        @MessageField(name = "un")
        public Integer locked;

        @MessageField(name = "r")
        public List<Reward> rewards = new ArrayList<Reward>();
    }

    public static class ViewCampWarUserRankBox extends MessageBase {
        @MessageField(name = "l_r")
        public List<ViewWave53AUser> rankList = new ArrayList<ViewWave53AUser>();

        @MessageField(name = "r")
        public ViewWave53AUser selfRank;
    }

    public static class ViewCampWarAllianceRecordItem extends MessageBase {
        @MessageField(name = "ss")
        public Integer season;

        @MessageField(name = "r")
        public Integer round;

        @MessageField(name = "wid")
        public Long warId;

        @MessageField(name = "st")
        public Long startTime; // epoch millis

        @MessageField(name = "atki")
        public ViewWave53AAlliance atkAlliance;

        @MessageField(name = "defi")
        public ViewWave53AAlliance defAlliance;
    }

    public static class ViewCampWarCampRecordEntry extends MessageBase {
        @MessageField(name = "w_c")
        public Integer winCount;

        @MessageField(name = "s")
        public Long score;

        @MessageField(name = "alli")
        public ViewWave53AAlliance alliance;
    }

    public static class ViewCampWarBpItem extends MessageBase {
        @MessageField(name = "lv")
        public Integer level;

        @MessageField(name = "s")
        public Integer scoreNeed;

        @MessageField(name = "fshow")
        public Boolean freeSpecial;

        @MessageField(name = "fr")
        public List<Reward> freeRewards = new ArrayList<Reward>();

        @MessageField(name = "fs")
        public Integer freeState; // 0=locked, 1=claimable, 2=claimed

        @MessageField(name = "p1show")
        public Boolean p1Special;

        @MessageField(name = "p1r")
        public List<Reward> p1Rewards = new ArrayList<Reward>();

        @MessageField(name = "p1s")
        public Integer p1State;

        @MessageField(name = "p2show")
        public Boolean p2Special;

        @MessageField(name = "p2r")
        public List<Reward> p2Rewards = new ArrayList<Reward>();

        @MessageField(name = "p2s")
        public Integer p2State;
    }

    // 16. cWQueryInfo (930440)
    @MessageAction(action = RPCAction.cWQueryInfo)
    public static class CWQueryInfoRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.cWQueryInfo)
    public static class CWQueryInfoResponse extends ResponseMessage {
        @MessageField(name = "ctp")
        public Boolean isFirstTime;

        @MessageField(name = "w_t")
        public List<Long> timeList = new ArrayList<Long>();

        @MessageField(name = "match_info")
        public List<ViewCampWarMatchAlli> matchInfo = new ArrayList<ViewCampWarMatchAlli>();

        @MessageField(name = "alli_ladder_s")
        public Integer allianceScore;

        @MessageField(name = "round_info")
        public ViewCampWarRound roundInfo;

        @MessageField(name = "schedule")
        public List<ViewCampWarRound> schedule = new ArrayList<ViewCampWarRound>();

        @MessageField(name = "ch_t")
        public Boolean isSetFightTimeManual;

        @MessageField(name = "s_r")
        public Boolean chargeRewardRed;

        @MessageField(name = "shop")
        public Boolean shopOpen;

        @MessageField(name = "bp_tip")
        public Boolean hasBpRed;

        @MessageField(name = "b_rec")
        public Boolean hasBattleRecords;

        @MessageField(name = "join")
        public Boolean canJoin;

        @MessageField(name = "bd")
        public List<ViewWave53AUser> broadcastUserRank = new ArrayList<ViewWave53AUser>();

        @MessageField(name = "l_w_user_rank")
        public List<ViewWave53AUser> lastTop3User = new ArrayList<ViewWave53AUser>();

        @MessageField(name = "l_w_id")
        public Long lastWarId;

        @MessageField(name = "is_battling")
        public Boolean isBattling;

        @MessageField(name = "confs")
        public List<Integer> ruleConfigs = new ArrayList<Integer>();

        @MessageField(name = "j_w_t")
        public Boolean isCurrentStageJoined;

        @MessageField(name = "cw_g_tip")
        public Boolean needShowAllocate;

        @MessageField(name = "user_r_c")
        public List<ViewCampWarSingleReward> userSingleRewards = new ArrayList<ViewCampWarSingleReward>();

        @MessageField(name = "cw_pre_army_c")
        public ViewCampWarExtraArmy extraArmy;

        @MessageField(name = "user_s")
        public ViewCampWarUserScore userScore;

        @MessageField(name = "view_f_time")
        public List<ViewCampWarFightTime> fightTimeList = new ArrayList<ViewCampWarFightTime>();

        @MessageField(name = "cw_item")
        public List<ViewCampWarItemState> itemStates = new ArrayList<ViewCampWarItemState>();
    }

    // 17. cWChooseTime (930441)
    @MessageAction(action = RPCAction.cWChooseTime)
    public static class CWChooseTimeRequest extends RequestMessage {
        @MessageField(name = "time_idx")
        public List<Integer> timeIdx = new ArrayList<Integer>();
    }

    @MessageAction(action = RPCAction.cWChooseTime)
    public static class CWChooseTimeResponse extends ResponseMessage {
        @MessageField(name = "view_f_time")
        public List<ViewCampWarFightTime> fightTimeList = new ArrayList<ViewCampWarFightTime>();

        @MessageField(name = "ch_t")
        public Boolean isSetFightTimeManual;
    }

    // 18. cWSyncMapData (930442)
    @MessageAction(action = RPCAction.cWSyncMapData)
    public static class CWSyncMapDataRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.cWSyncMapData)
    public static class CWSyncMapDataResponse extends ResponseMessage {
        @MessageField(name = "mapData")
        public ViewCampWarMapData mapData;

        @MessageField(name = "u_d")
        public ViewCampWarUserArmy userData;
    }

    // 19. cWJoin (930444)
    @MessageAction(action = RPCAction.cWJoin)
    public static class CWJoinRequest extends RequestMessage {
        @MessageField(name = "soldier")
        public List<Integer> soldiers = new ArrayList<Integer>();
    }

    @MessageAction(action = RPCAction.cWJoin)
    public static class CWJoinResponse extends ResponseMessage {
        @MessageField(name = "s_t")
        public Long startTime; // epoch millis

        @MessageField(name = "e_t")
        public Long endTime; // epoch millis

        @MessageField(name = "cw_alli_nid")
        public Integer selfBaseId;

        @MessageField(name = "user_data")
        public ViewCampWarUserArmy userData;

        @MessageField(name = "ins")
        public List<Integer> inspireDatas = new ArrayList<Integer>();

        @MessageField(name = "ins_c")
        public Integer inspireCount;

        @MessageField(name = "ins_a_tl")
        public Integer inspireAddLimit;

        @MessageField(name = "u_rank_idx")
        public Integer personalScoreRank;

        @MessageField(name = "u_top3")
        public List<ViewWave53AUser> topUserData = new ArrayList<ViewWave53AUser>();

        @MessageField(name = "alli_c_i")
        public List<Long> alliCityInfo = new ArrayList<Long>(); // flat [alliId, level, skinId, nodeId, ...]

        @MessageField(name = "v_alli")
        public List<ViewCampWarAllianceScore> allianceScores = new ArrayList<ViewCampWarAllianceScore>();

        @MessageField(name = "allis")
        public List<ViewWave53AAlliance> alliances = new ArrayList<ViewWave53AAlliance>();

        @MessageField(name = "cw_item")
        public List<ViewCampWarItemState> itemStates = new ArrayList<ViewCampWarItemState>();
    }

    // 20. cWUpdateUserData (930445)
    @MessageAction(action = RPCAction.cWUpdateUserData)
    public static class CWUpdateUserDataRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.cWUpdateUserData)
    public static class CWUpdateUserDataResponse extends ResponseMessage {
        @MessageField(name = "user_data")
        public ViewCampWarUserArmy userData;
    }

    // 21. chatInCampWarCommand (930447)
    @MessageAction(action = RPCAction.chatInCampWarCommand)
    public static class ChatInCampWarCommandRequest extends RequestMessage {
        @MessageField(name = "m")
        public String message;

        @MessageField(name = "c")
        public Integer commandType;
    }

    @MessageAction(action = RPCAction.chatInCampWarCommand)
    public static class ChatInCampWarCommandResponse extends ResponseMessage {
        @MessageField(name = "m")
        public String message;

        @MessageField(name = "c")
        public Integer commandType;

        @MessageField(name = "ok")
        public Boolean ok;
    }

    // 22. cWMoveTroop (930448)
    @MessageAction(action = RPCAction.cWMoveTroop)
    public static class CWMoveTroopRequest extends RequestMessage {
        @MessageField(name = "to_node")
        public Integer toNodeId;
    }

    @MessageAction(action = RPCAction.cWMoveTroop)
    public static class CWMoveTroopResponse extends ResponseMessage {
        @MessageField(name = "mapData")
        public ViewCampWarMapData mapData;

        @MessageField(name = "u_d")
        public ViewCampWarUserArmy userDataShort;

        @MessageField(name = "user_data")
        public ViewCampWarUserArmy userData;
    }

    // 23. cWSpy (930450)
    @MessageAction(action = RPCAction.cWSpy)
    public static class CWSpyRequest extends RequestMessage {
        @MessageField(name = "n")
        public Integer nodeId;
    }

    @MessageAction(action = RPCAction.cWSpy)
    public static class CWSpyResponse extends ResponseMessage {
        @MessageField(name = "node")
        public ViewCampWarNode node;

        @MessageField(name = "t")
        public List<ViewCampWarTroop> troops = new ArrayList<ViewCampWarTroop>();

        @MessageField(name = "nt")
        public List<ViewCampWarWildTroop> wildTroops = new ArrayList<ViewCampWarWildTroop>();
    }

    // 24. cWItemBuy (930453)
    @MessageAction(action = RPCAction.cWItemBuy)
    public static class CWItemBuyRequest extends RequestMessage {
        @MessageField(name = "g")
        public Integer gid;

        @MessageField(name = "c")
        public Integer count;
    }

    @MessageAction(action = RPCAction.cWItemBuy)
    public static class CWItemBuyResponse extends ResponseMessage {
        @MessageField(name = "cw_item_buy")
        public List<ViewCampWarItemState> updatedItems = new ArrayList<ViewCampWarItemState>();

        @MessageField(name = "rewards")
        public List<Reward> rewards = new ArrayList<Reward>();
    }

    // 25. cWQueryInspire (930454)
    @MessageAction(action = RPCAction.cWQueryInspire)
    public static class CWQueryInspireRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.cWQueryInspire)
    public static class CWQueryInspireResponse extends ResponseMessage {
        @MessageField(name = "eff")
        public List<ViewCampWarInspireEffect> effects = new ArrayList<ViewCampWarInspireEffect>();

        @MessageField(name = "ci")
        public Boolean canInspire;

        @MessageField(name = "cnt")
        public Integer inspireCount;

        @MessageField(name = "c")
        public Integer cost;

        @MessageField(name = "u_i_l")
        public String record;

        @MessageField(name = "add_tl")
        public Integer addLimit;
    }

    // 26. cWInspire (930455)
    @MessageAction(action = RPCAction.cWInspire)
    public static class CWInspireRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.cWInspire)
    public static class CWInspireResponse extends ResponseMessage {
        @MessageField(name = "eff")
        public List<ViewCampWarInspireEffect> effects = new ArrayList<ViewCampWarInspireEffect>();

        @MessageField(name = "ci")
        public Boolean canInspire;

        @MessageField(name = "cnt")
        public Integer inspireCount;

        @MessageField(name = "c")
        public Integer cost;

        @MessageField(name = "u_i_l")
        public String record;

        @MessageField(name = "add_tl")
        public Integer addLimit;
    }

    // 27. cWUseItem (930456)
    @MessageAction(action = RPCAction.cWUseItem)
    public static class CWUseItemRequest extends RequestMessage {
        @MessageField(name = "um")
        public Boolean useMojo;

        @MessageField(name = "g")
        public Integer gid;

        @MessageField(name = "l")
        public Integer level;

        @MessageField(name = "c")
        public Integer count;

        @MessageField(name = "e")
        public String extData;

        @MessageField(name = "t_nid")
        public Integer targetNodeId;

        @MessageField(name = "tid")
        public Long troopId;
    }

    @MessageAction(action = RPCAction.cWUseItem)
    public static class CWUseItemResponse extends ResponseMessage {
        @MessageField(name = "cw_item_use")
        public List<ViewCampWarItemState> updatedItems = new ArrayList<ViewCampWarItemState>();

        @MessageField(name = "mapData")
        public ViewCampWarMapData mapData;

        @MessageField(name = "u_d")
        public ViewCampWarUserArmy userDataShort;

        @MessageField(name = "user_data")
        public ViewCampWarUserArmy userData;
    }

    // 28. cWReplayShare (930459)
    @MessageAction(action = RPCAction.cWReplayShare)
    public static class CWReplayShareRequest extends RequestMessage {
        @MessageField(name = "id")
        public Long id;

        @MessageField(name = "pbid")
        public Long playBackId;
    }

    @MessageAction(action = RPCAction.cWReplayShare)
    public static class CWReplayShareResponse extends ResponseMessage {
        @MessageField(name = "shared")
        public Boolean shared;
    }

    // 29. cWHealHospital (930460)
    @MessageAction(action = RPCAction.cWHealHospital)
    public static class CWHealHospitalRequest extends RequestMessage {
        @MessageField(name = "soldiers")
        public List<Integer> soldiers = new ArrayList<Integer>();

        @MessageField(name = "directComplete")
        public Boolean directComplete;

        @MessageField(name = "useMojo")
        public Boolean useMojo;
    }

    @MessageAction(action = RPCAction.cWHealHospital)
    public static class CWHealHospitalResponse extends ResponseMessage {
        @MessageField(name = "user_data")
        public ViewCampWarUserArmy userData;
    }

    // 30. cWHospitalHarvest (930461)
    @MessageAction(action = RPCAction.cWHospitalHarvest)
    public static class CWHospitalHarvestRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.cWHospitalHarvest)
    public static class CWHospitalHarvestResponse extends ResponseMessage {
        @MessageField(name = "user_data")
        public ViewCampWarUserArmy userData;
    }

    // 31. cWSpeedUpHospital (930462)
    @MessageAction(action = RPCAction.cWSpeedUpHospital)
    public static class CWSpeedUpHospitalRequest extends RequestMessage {
        @MessageField(name = "sui")
        public List<Integer> speedUpItems = new ArrayList<Integer>();

        @MessageField(name = "mojo")
        public Boolean useMojo;
    }

    @MessageAction(action = RPCAction.cWSpeedUpHospital)
    public static class CWSpeedUpHospitalResponse extends ResponseMessage {
        @MessageField(name = "user_data")
        public ViewCampWarUserArmy userData;
    }

    // 32. cWQueryStage (930463)
    @MessageAction(action = RPCAction.cWQueryStage)
    public static class CWQueryStageRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.cWQueryStage)
    public static class CWQueryStageResponse extends ResponseMessage {
        @MessageField(name = "u_s")
        public Integer battleScore;

        @MessageField(name = "g")
        public List<ViewCampWarStageGoal> goals = new ArrayList<ViewCampWarStageGoal>();
    }

    // 33. cWRewardStage (930464)
    @MessageAction(action = RPCAction.cWRewardStage)
    public static class CWRewardStageRequest extends RequestMessage {
        @MessageField(name = "g")
        public Integer goal;
    }

    @MessageAction(action = RPCAction.cWRewardStage)
    public static class CWRewardStageResponse extends ResponseMessage {
        @MessageField(name = "u_s")
        public Integer battleScore;

        @MessageField(name = "g")
        public List<ViewCampWarStageGoal> goals = new ArrayList<ViewCampWarStageGoal>();

        @MessageField(name = "r")
        public List<Reward> rewards = new ArrayList<Reward>();
    }

    // 34. cWQueryPayScore (930466)
    @MessageAction(action = RPCAction.cWQueryPayScore)
    public static class CWQueryPayScoreRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.cWQueryPayScore)
    public static class CWQueryPayScoreResponse extends ResponseMessage {
        @MessageField(name = "s")
        public Integer score;

        @MessageField(name = "u_pay_r_tip")
        public Boolean hasRedTip;

        @MessageField(name = "t")
        public List<ViewCampWarPayStage> stages = new ArrayList<ViewCampWarPayStage>();
    }

    // 35. cWPayScoreReward (930467)
    @MessageAction(action = RPCAction.cWPayScoreReward)
    public static class CWPayScoreRewardRequest extends RequestMessage {
        @MessageField(name = "s")
        public Integer stage;
    }

    @MessageAction(action = RPCAction.cWPayScoreReward)
    public static class CWPayScoreRewardResponse extends ResponseMessage {
        @MessageField(name = "s")
        public Integer score;

        @MessageField(name = "u_pay_r_tip")
        public Boolean hasRedTip;

        @MessageField(name = "t")
        public List<ViewCampWarPayStage> stages = new ArrayList<ViewCampWarPayStage>();

        @MessageField(name = "r")
        public List<Reward> rewards = new ArrayList<Reward>();
    }

    // 36. cWSetTroop (930468)
    @MessageAction(action = RPCAction.cWSetTroop)
    public static class CWSetTroopRequest extends RequestMessage {
        @MessageField(name = "soldiers")
        public List<Integer> soldiers = new ArrayList<Integer>();

        @MessageField(name = "fighter_id")
        public Long fighterId;

        @MessageField(name = "item_gid")
        public List<Integer> itemGids = new ArrayList<Integer>();
    }

    @MessageAction(action = RPCAction.cWSetTroop)
    public static class CWSetTroopResponse extends ResponseMessage {
        @MessageField(name = "user_data")
        public ViewCampWarUserArmy userData;

        @MessageField(name = "u_d")
        public ViewCampWarUserArmy userDataShort;
    }

    // 37. cWSyncTerriScore (930469)
    @MessageAction(action = RPCAction.cWSyncTerriScore)
    public static class CWSyncTerriScoreRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.cWSyncTerriScore)
    public static class CWSyncTerriScoreResponse extends ResponseMessage {
        @MessageField(name = "v_alli")
        public List<ViewCampWarAllianceScore> allianceScores = new ArrayList<ViewCampWarAllianceScore>();

        @MessageField(name = "u_top3")
        public List<ViewWave53AUser> top3Users = new ArrayList<ViewWave53AUser>();

        @MessageField(name = "myr")
        public Integer myRank;
    }

    // 38. cWQueryAlliRank (930470)
    @MessageAction(action = RPCAction.cWQueryAlliRank)
    public static class CWQueryAlliRankRequest extends RequestMessage {
        @MessageField(name = "id")
        public Long warId;
    }

    @MessageAction(action = RPCAction.cWQueryAlliRank)
    public static class CWQueryAlliRankResponse extends ResponseMessage {
        @MessageField(name = "l_r")
        public List<ViewWave53AAlliance> rankList = new ArrayList<ViewWave53AAlliance>();

        @MessageField(name = "r")
        public ViewWave53AAlliance selfAlliance;
    }

    // 39. cWQueryUserRank (930471)
    @MessageAction(action = RPCAction.cWQueryUserRank)
    public static class CWQueryUserRankRequest extends RequestMessage {
        @MessageField(name = "id")
        public Long warId;
    }

    @MessageAction(action = RPCAction.cWQueryUserRank)
    public static class CWQueryUserRankResponse extends ResponseMessage {
        @MessageField(name = "rank")
        public ViewCampWarUserRankBox rank;
    }

    // 40. cWLeave (930472)
    @MessageAction(action = RPCAction.cWLeave)
    public static class CWLeaveRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.cWLeave)
    public static class CWLeaveResponse extends ResponseMessage {
        @MessageField(name = "left")
        public Boolean left;
    }

    // 41. cWGetDefenceInfo (930473)
    @MessageAction(action = RPCAction.cWGetDefenceInfo)
    public static class CWGetDefenceInfoRequest extends RequestMessage {
        @MessageField(name = "nid")
        public Integer nodeId;
    }

    @MessageAction(action = RPCAction.cWGetDefenceInfo)
    public static class CWGetDefenceInfoResponse extends ResponseMessage {
        @MessageField(name = "t")
        public List<ViewCampWarTroop> troops = new ArrayList<ViewCampWarTroop>();

        @MessageField(name = "nt")
        public List<ViewCampWarWildTroop> wildTroops = new ArrayList<ViewCampWarWildTroop>();
    }

    // 42. cWEnd (930474)
    @MessageAction(action = RPCAction.cWEnd)
    public static class CWEndRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.cWEnd)
    public static class CWEndResponse extends ResponseMessage {
        @MessageField(name = "a_r")
        public Integer allianceResult; // 1=win, 2=lose

        @MessageField(name = "u_r")
        public Integer personRank;

        @MessageField(name = "u_s")
        public Integer personScore;

        @MessageField(name = "u_b_s")
        public Integer personBeforeScore;

        @MessageField(name = "u_c_s")
        public Integer personSingleScore;
    }

    // 43. cWShareNodePos (930476)
    @MessageAction(action = RPCAction.cWShareNodePos)
    public static class CWShareNodePosRequest extends RequestMessage {
        @MessageField(name = "n_id")
        public Integer nodeId;

        @MessageField(name = "server_id")
        public Integer serverId;

        @MessageField(name = "alli_s_n")
        public String allianceShortName;

        @MessageField(name = "spy")
        public Integer spy;
    }

    @MessageAction(action = RPCAction.cWShareNodePos)
    public static class CWShareNodePosResponse extends ResponseMessage {
        @MessageField(name = "shared")
        public Boolean shared;
    }

    // 44. cWSyncBattleField (930479)
    @MessageAction(action = RPCAction.cWSyncBattleField)
    public static class CWSyncBattleFieldRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.cWSyncBattleField)
    public static class CWSyncBattleFieldResponse extends ResponseMessage {
        @MessageField(name = "mapData")
        public ViewCampWarMapData mapData;

        @MessageField(name = "u_d")
        public ViewCampWarUserArmy userData;

        @MessageField(name = "v_alli")
        public List<ViewCampWarAllianceScore> allianceScores = new ArrayList<ViewCampWarAllianceScore>();

        @MessageField(name = "u_top3")
        public List<ViewWave53AUser> top3Users = new ArrayList<ViewWave53AUser>();

        @MessageField(name = "myr")
        public Integer myRank;
    }

    // 45. cWGetAllianceRecord (930482)
    @MessageAction(action = RPCAction.cWGetAllianceRecord)
    public static class CWGetAllianceRecordRequest extends RequestMessage {
        @MessageField(name = "l")
        public Integer limit;
    }

    @MessageAction(action = RPCAction.cWGetAllianceRecord)
    public static class CWGetAllianceRecordResponse extends ResponseMessage {
        @MessageField(name = "r")
        public List<ViewCampWarAllianceRecordItem> records = new ArrayList<ViewCampWarAllianceRecordItem>();
    }

    // 46. cWGetAllianceRecordRank (930483)
    @MessageAction(action = RPCAction.cWGetAllianceRecordRank)
    public static class CWGetAllianceRecordRankRequest extends RequestMessage {
        @MessageField(name = "w")
        public Long warId;
    }

    @MessageAction(action = RPCAction.cWGetAllianceRecordRank)
    public static class CWGetAllianceRecordRankResponse extends ResponseMessage {
        @MessageField(name = "ur")
        public ViewCampWarUserRankBox userRank;
    }

    // 47. cWQueryUserBp (930487)
    @MessageAction(action = RPCAction.cWQueryUserBp)
    public static class CWQueryUserBpRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.cWQueryUserBp)
    public static class CWQueryUserBpResponse extends ResponseMessage {
        @MessageField(name = "ps")
        public Integer stagePay; // 0, 1, 2

        @MessageField(name = "s")
        public Integer score;

        @MessageField(name = "sp")
        public Integer scorePrice;

        @MessageField(name = "js")
        public Integer rewardScore;

        @MessageField(name = "as")
        public Integer alliScore;

        @MessageField(name = "us")
        public Integer personScore;

        @MessageField(name = "bpi")
        public List<ViewCampWarBpItem> bpItems = new ArrayList<ViewCampWarBpItem>();
    }

    // 48. cWUserBpReward (930488)
    @MessageAction(action = RPCAction.cWUserBpReward)
    public static class CWUserBpRewardRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.cWUserBpReward)
    public static class CWUserBpRewardResponse extends ResponseMessage {
        @MessageField(name = "r")
        public List<Reward> rewards = new ArrayList<Reward>();

        @MessageField(name = "ps")
        public Integer stagePay;

        @MessageField(name = "s")
        public Integer score;

        @MessageField(name = "sp")
        public Integer scorePrice;

        @MessageField(name = "js")
        public Integer rewardScore;

        @MessageField(name = "as")
        public Integer alliScore;

        @MessageField(name = "us")
        public Integer personScore;

        @MessageField(name = "bpi")
        public List<ViewCampWarBpItem> bpItems = new ArrayList<ViewCampWarBpItem>();
    }

    // 49. cWUserBpBuyScore (930489)
    @MessageAction(action = RPCAction.cWUserBpBuyScore)
    public static class CWUserBpBuyScoreRequest extends RequestMessage {
        @MessageField(name = "l")
        public Integer level;
    }

    @MessageAction(action = RPCAction.cWUserBpBuyScore)
    public static class CWUserBpBuyScoreResponse extends ResponseMessage {
        @MessageField(name = "ps")
        public Integer stagePay;

        @MessageField(name = "s")
        public Integer score;

        @MessageField(name = "sp")
        public Integer scorePrice;

        @MessageField(name = "js")
        public Integer rewardScore;

        @MessageField(name = "as")
        public Integer alliScore;

        @MessageField(name = "us")
        public Integer personScore;

        @MessageField(name = "bpi")
        public List<ViewCampWarBpItem> bpItems = new ArrayList<ViewCampWarBpItem>();
    }

    // 50. cWQueryGroupRank (930490)
    @MessageAction(action = RPCAction.cWQueryGroupRank)
    public static class CWQueryGroupRankRequest extends RequestMessage {
        @MessageField(name = "g")
        public Integer group;
    }

    @MessageAction(action = RPCAction.cWQueryGroupRank)
    public static class CWQueryGroupRankResponse extends ResponseMessage {
        @MessageField(name = "max_s")
        public Integer maxServerId;

        @MessageField(name = "min_s")
        public Integer minServerId;

        @MessageField(name = "max_g")
        public Integer maxGroupId;

        @MessageField(name = "g")
        public Integer currentGroupId;

        @MessageField(name = "mr")
        public ViewWave53AUser myData;

        @MessageField(name = "ulist")
        public List<ViewWave53AUser> userList = new ArrayList<ViewWave53AUser>();
    }

    // 51. cWClearTip (930492)
    @MessageAction(action = RPCAction.cWClearTip)
    public static class CWClearTipRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.cWClearTip)
    public static class CWClearTipResponse extends ResponseMessage {
        @MessageField(name = "cw_g_tip")
        public Boolean needShowAllocate;
    }

    // 52. cWGetCampRecord (930493)
    @MessageAction(action = RPCAction.cWGetCampRecord)
    public static class CWGetCampRecordRequest extends RequestMessage {
        @MessageField(name = "g")
        public Integer group;

        @MessageField(name = "cid")
        public Integer campId;
    }

    @MessageAction(action = RPCAction.cWGetCampRecord)
    public static class CWGetCampRecordResponse extends ResponseMessage {
        @MessageField(name = "max_s")
        public Integer maxServerId;

        @MessageField(name = "min_s")
        public Integer minServerId;

        @MessageField(name = "max_g")
        public Integer maxGroupId;

        @MessageField(name = "g")
        public Integer currentGroupId;

        @MessageField(name = "c_rs")
        public List<ViewCampWarCampRecordEntry> records = new ArrayList<ViewCampWarCampRecordEntry>();
    }

    // 53. cWEnter (930494)
    @MessageAction(action = RPCAction.cWEnter)
    public static class CWEnterRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.cWEnter)
    public static class CWEnterResponse extends ResponseMessage {
        @MessageField(name = "s_t")
        public Long startTime; // epoch millis

        @MessageField(name = "e_t")
        public Long endTime; // epoch millis

        @MessageField(name = "cw_alli_nid")
        public Integer selfBaseId;

        @MessageField(name = "user_data")
        public ViewCampWarUserArmy userData;

        @MessageField(name = "ins")
        public List<Integer> inspireDatas = new ArrayList<Integer>();

        @MessageField(name = "ins_c")
        public Integer inspireCount;

        @MessageField(name = "ins_a_tl")
        public Integer inspireAddLimit;

        @MessageField(name = "u_rank_idx")
        public Integer personalScoreRank;

        @MessageField(name = "u_top3")
        public List<ViewWave53AUser> topUserData = new ArrayList<ViewWave53AUser>();

        @MessageField(name = "alli_c_i")
        public List<Long> alliCityInfo = new ArrayList<Long>();

        @MessageField(name = "v_alli")
        public List<ViewCampWarAllianceScore> allianceScores = new ArrayList<ViewCampWarAllianceScore>();

        @MessageField(name = "allis")
        public List<ViewWave53AAlliance> alliances = new ArrayList<ViewWave53AAlliance>();

        @MessageField(name = "cw_item")
        public List<ViewCampWarItemState> itemStates = new ArrayList<ViewCampWarItemState>();
    }

    // 54. cWBackHome (930495)
    @MessageAction(action = RPCAction.cWBackHome)
    public static class CWBackHomeRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.cWBackHome)
    public static class CWBackHomeResponse extends ResponseMessage {
        @MessageField(name = "user_data")
        public ViewCampWarUserArmy userData;

        @MessageField(name = "u_d")
        public ViewCampWarUserArmy userDataShort;

        @MessageField(name = "mapData")
        public ViewCampWarMapData mapData;
    }

    // 55. cWSetTroopItem (930496)
    @MessageAction(action = RPCAction.cWSetTroopItem)
    public static class CWSetTroopItemRequest extends RequestMessage {
        @MessageField(name = "item_gid")
        public List<Integer> itemGids = new ArrayList<Integer>();
    }

    @MessageAction(action = RPCAction.cWSetTroopItem)
    public static class CWSetTroopItemResponse extends ResponseMessage {
        @MessageField(name = "user_data")
        public ViewCampWarUserArmy userData;

        @MessageField(name = "u_d")
        public ViewCampWarUserArmy userDataShort;
    }

    // 56. cWQuit (930498)
    @MessageAction(action = RPCAction.cWQuit)
    public static class CWQuitRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.cWQuit)
    public static class CWQuitResponse extends ResponseMessage {
        @MessageField(name = "quit")
        public Boolean quit;
    }

    // =========================================================================
    // Static Conf DTOs for Conf.java:
    //   A. WorldDuel: dw_conf (ConfDuelWar)
    //   B. CampaignFight: camp_w_const, camp_w_n_c, cw_connects, camp_w_ulr,
    //      camp_w_kp, camp_w_item, cw_inspire, camp_w_bp, camp_w_node_lv, camp_w_stage
    // =========================================================================

    // --- A. WorldDuel (dw_conf) ---
    public static class ConfDuelWarBuff extends MessageBase {
        @MessageField(name = "ef")
        public List<Integer> effect = new ArrayList<Integer>(); // flat [effectGid, value, ...]

        @MessageField(name = "gid")
        public Integer gid;

        @MessageField(name = "ic")
        public String icon;

        @MessageField(name = "id")
        public Integer id;

        @MessageField(name = "lv")
        public Integer level; // 1..4

        @MessageField(name = "p0")
        public Integer pool0;

        @MessageField(name = "p1")
        public Integer pool1;

        @MessageField(name = "p2")
        public Integer pool2;

        @MessageField(name = "p3")
        public Integer pool3;

        @MessageField(name = "sh")
        public Integer show; // basis points (e.g. 6000 => 60.0000%)
    }

    public static class ConfDuelWarBuffExtra extends MessageBase {
        @MessageField(name = "c")
        public Integer count;

        @MessageField(name = "eff")
        public List<Integer> effect = new ArrayList<Integer>();

        @MessageField(name = "eff1")
        public List<Integer> effect1 = new ArrayList<Integer>();

        @MessageField(name = "gid")
        public Integer gid;

        @MessageField(name = "i_s")
        public Integer isSkill; // 0=attr buff, 1=active skill

        @MessageField(name = "s")
        public Integer special;

        @MessageField(name = "u_l")
        public Integer useLimit;

        @MessageField(name = "w")
        public Integer weight;

        @MessageField(name = "ic")
        public String icon;

        @MessageField(name = "sh")
        public Integer show;

        @MessageField(name = "or")
        public Integer order;
    }

    public static class ConfDuelWarConstant extends MessageBase {
        @MessageField(name = "a_li")
        public Integer armyLimit;

        @MessageField(name = "b_c")
        public List<Integer> buffCost = new ArrayList<Integer>(); // flat [times, cost, ...]

        @MessageField(name = "b_g")
        public Integer bpGrid;

        @MessageField(name = "c_lv")
        public List<Integer> cityLevel = new ArrayList<Integer>();

        @MessageField(name = "coe")
        public List<Integer> matchCoefficient = new ArrayList<Integer>();

        @MessageField(name = "f_a")
        public List<Integer> finalAdd = new ArrayList<Integer>(); // flat [groupRank, scoreRate, ...]

        @MessageField(name = "l_r")
        public List<Reward> loseReward = new ArrayList<Reward>();

        @MessageField(name = "m_g")
        public Integer maxGrid;

        @MessageField(name = "p2")
        public Integer pool2;

        @MessageField(name = "p3")
        public Integer pool3;

        @MessageField(name = "p_a")
        public Integer pvpAdd;

        @MessageField(name = "p_b")
        public Integer pvpBye;

        @MessageField(name = "p_c")
        public List<Integer> pveCost = new ArrayList<Integer>();

        @MessageField(name = "p_g")
        public List<Integer> pveGrid = new ArrayList<Integer>();

        @MessageField(name = "p_g_i")
        public List<Integer> pveGridInherit = new ArrayList<Integer>();

        @MessageField(name = "p_r")
        public Integer pveRange;

        @MessageField(name = "p_r_e")
        public Integer pveRangeExtra;

        @MessageField(name = "p_r_e2")
        public Integer pveRangeExtra2;

        @MessageField(name = "p_s")
        public List<Integer> pveScore = new ArrayList<Integer>();

        @MessageField(name = "p_t")
        public Integer pveTime; // minutes before daily settlement

        @MessageField(name = "s_e")
        public Integer secureExtra;

        @MessageField(name = "s_f")
        public Integer secureLvFour;

        @MessageField(name = "s_r_t")
        public Integer serverRewardThreshold;

        @MessageField(name = "s_s")
        public List<Integer> systemSoldiers = new ArrayList<Integer>();

        @MessageField(name = "s_t1")
        public List<Integer> secureThree1 = new ArrayList<Integer>();

        @MessageField(name = "s_t2")
        public List<Integer> secureLvThree2 = new ArrayList<Integer>();

        @MessageField(name = "vs_p")
        public Integer duelPlayerCount;

        @MessageField(name = "w_r")
        public List<Reward> winReward = new ArrayList<Reward>();

        @MessageField(name = "z_li")
        public Integer zombieLimit;
    }

    public static class ConfDuelWarDailyReward extends MessageBase {
        @MessageField(name = "re")
        public List<Reward> rewards = new ArrayList<Reward>();

        @MessageField(name = "s")
        public Integer score;
    }

    public static class ConfDuelWarLevel extends MessageBase {
        @MessageField(name = "coe")
        public Integer coeff;

        @MessageField(name = "ef")
        public List<Integer> effect = new ArrayList<Integer>();

        @MessageField(name = "fb")
        public Integer freeBuff;

        @MessageField(name = "fg")
        public Integer freeGrid;

        @MessageField(name = "ga")
        public Integer gap;

        @MessageField(name = "gid")
        public Integer gid;

        @MessageField(name = "sa")
        public Integer scoreAdd;

        @MessageField(name = "so")
        public Integer soldiers;
    }

    public static class ConfDuelWarMonster extends MessageBase {
        @MessageField(name = "gid")
        public Integer gid;

        @MessageField(name = "so")
        public List<Integer> soldier = new ArrayList<Integer>();
    }

    public static class ConfDuelWarPayReward extends MessageBase {
        @MessageField(name = "i")
        public Integer index;

        @MessageField(name = "po")
        public Integer point;

        @MessageField(name = "re")
        public List<Reward> rewards = new ArrayList<Reward>();

        @MessageField(name = "u")
        public Integer unlock;
    }

    public static class ConfDuelWarPersonalRank extends MessageBase {
        @MessageField(name = "r_max")
        public Integer rankMax;

        @MessageField(name = "r_min")
        public Integer rankMin;

        @MessageField(name = "re")
        public List<Reward> rewards = new ArrayList<Reward>();
    }

    public static class ConfDuelWarServerRank extends MessageBase {
        @MessageField(name = "r_max")
        public Integer rankMax;

        @MessageField(name = "r_min")
        public Integer rankMin;

        @MessageField(name = "re")
        public List<Reward> reward = new ArrayList<Reward>();

        @MessageField(name = "sr")
        public Integer specialReward;

        @MessageField(name = "buff_b")
        public Reward buildingBuff; // {t, c, l}
    }

    public static class ConfDuelWar extends MessageBase {
        @MessageField(name = "bf_confs")
        public List<ConfDuelWarBuff> buffConfs = new ArrayList<ConfDuelWarBuff>();

        @MessageField(name = "bfe_confs")
        public List<ConfDuelWarBuffExtra> buffExtraConfs = new ArrayList<ConfDuelWarBuffExtra>();

        @MessageField(name = "co_confs")
        public ConfDuelWarConstant constantConf;

        @MessageField(name = "dr_confs")
        public List<ConfDuelWarDailyReward> dailyRewardConfs = new ArrayList<ConfDuelWarDailyReward>();

        @MessageField(name = "lv_confs")
        public List<ConfDuelWarLevel> levelConfs = new ArrayList<ConfDuelWarLevel>();

        @MessageField(name = "mo_confs")
        public List<ConfDuelWarMonster> monsterConfs = new ArrayList<ConfDuelWarMonster>();

        @MessageField(name = "pa_r_confs")
        public List<ConfDuelWarPayReward> payRewardConfs = new ArrayList<ConfDuelWarPayReward>();

        @MessageField(name = "pe_r_confs")
        public List<ConfDuelWarPersonalRank> personalRankConfs = new ArrayList<ConfDuelWarPersonalRank>();

        @MessageField(name = "sr_confs")
        public List<ConfDuelWarServerRank> serverRankConfs = new ArrayList<ConfDuelWarServerRank>();
    }

    // --- B. CampaignFight (10 Conf.java fields; sw_inspire_cost already exists in Conf.java) ---

    // 1. camp_w_const
    public static class ConfCampWarConstant extends MessageBase {
        @MessageField(name = "j_r_req")
        public Integer allianceRankLimit;

        @MessageField(name = "j_r_req1")
        public List<Integer> allianceRankLimit1 = new ArrayList<Integer>();

        @MessageField(name = "rem_min_power_alli_c")
        public Integer kickAlliNum;

        @MessageField(name = "s_m")
        public Integer soliderMax;

        @MessageField(name = "queue")
        public Integer queueNum;

        @MessageField(name = "mar_ti")
        public List<Double> marchSpeedRate = new ArrayList<Double>();

        @MessageField(name = "sw_c_time_per")
        public Integer cureTimePercent;

        @MessageField(name = "inv_price")
        public Integer spyPrice;

        @MessageField(name = "inv_time")
        public Integer spyValidTime;

        @MessageField(name = "cw_fight_time_len")
        public Integer everyBattleDuration; // minutes

        @MessageField(name = "npc_a_t")
        public List<Integer> npcAppearTime = new ArrayList<Integer>();

        @MessageField(name = "app_t")
        public Integer iconShowTime;

        @MessageField(name = "j_lim")
        public Integer joinLimitNum;

        @MessageField(name = "all_bases")
        public List<Integer> baseIds = new ArrayList<Integer>();

        @MessageField(name = "l_air")
        public List<Integer> selfAreaIds = new ArrayList<Integer>();

        @MessageField(name = "r_air")
        public List<Integer> enemyAreaIds = new ArrayList<Integer>();

        @MessageField(name = "cw_bp_sp")
        public Integer bpCost;

        @MessageField(name = "rbp")
        public List<Integer> recallBackPrices = new ArrayList<Integer>();

        @MessageField(name = "alli_vic_r")
        public List<Reward> alliWinRwd = new ArrayList<Reward>();

        @MessageField(name = "alli_fai_r")
        public List<Reward> alliFailRwd = new ArrayList<Reward>();

        @MessageField(name = "cw_vic_r")
        public List<Reward> teamWinRwd = new ArrayList<Reward>();

        @MessageField(name = "cw_fai_r")
        public List<Reward> teamFailRwd = new ArrayList<Reward>();

        @MessageField(name = "bpsr1")
        public List<Reward> bp1ShowRwd = new ArrayList<Reward>();

        @MessageField(name = "bpsr2")
        public List<Reward> bp2ShowRwd = new ArrayList<Reward>();
    }

    // 2. camp_w_n_c
    public static class ConfCampWarNode extends MessageBase {
        @MessageField(name = "id")
        public Integer id;

        @MessageField(name = "ica")
        public Boolean canAttack;

        @MessageField(name = "l")
        public Integer level; // 0=base, 1/2/3=stronghold level

        @MessageField(name = "n")
        public String name;

        @MessageField(name = "coor")
        public String coordinate; // "u,v"

        @MessageField(name = "t")
        public Integer type;
    }

    // 3. cw_connects
    public static class ConfCampWarConnect extends MessageBase {
        @MessageField(name = "lid")
        public Integer leftId;

        @MessageField(name = "rid")
        public Integer rightId;

        @MessageField(name = "d")
        public Integer distance;
    }

    // 4. camp_w_ulr
    public static class ConfCampWarPeerage extends MessageBase {
        @MessageField(name = "rank")
        public Integer rank;

        @MessageField(name = "max")
        public Integer maxScoreRange;

        @MessageField(name = "min")
        public Integer minScoreRange;

        @MessageField(name = "br")
        public Integer bigRank; // 1..5 (camp_rank1..camp_rank5)

        @MessageField(name = "st")
        public Integer star; // 1..3 (RomanNumbers)

        @MessageField(name = "r")
        public List<Reward> rewards = new ArrayList<Reward>();
    }

    // 5. camp_w_kp
    public static class ConfCampWarKillPoint extends MessageBase {
        @MessageField(name = "sc")
        public Double score;

        @MessageField(name = "lv")
        public Integer level;
    }

    // 6. camp_w_item
    public static class ConfCampWarItem extends MessageBase {
        @MessageField(name = "add_p")
        public Integer addPoints;

        @MessageField(name = "e")
        public List<Integer> effects;

        @MessageField(name = "e1")
        public List<Integer> effects1;

        @MessageField(name = "g")
        public Integer gid;

        @MessageField(name = "g_sold")
        public Boolean isGold;

        @MessageField(name = "gold")
        public List<Integer> goldList = new ArrayList<Integer>();

        @MessageField(name = "m")
        public Integer duration; // minutes

        @MessageField(name = "p")
        public List<Integer> price = new ArrayList<Integer>();

        @MessageField(name = "q")
        public Integer quality;

        @MessageField(name = "s")
        public Integer sort;

        @MessageField(name = "sold")
        public Boolean isSold;

        @MessageField(name = "t")
        public Integer type;

        @MessageField(name = "ul")
        public Integer useLimit;
    }

    // 7. cw_inspire
    public static class ConfCampWarInspire extends MessageBase {
        @MessageField(name = "id")
        public Integer id;

        @MessageField(name = "t")
        public Integer type;

        @MessageField(name = "e")
        public List<Integer> effects = new ArrayList<Integer>();

        @MessageField(name = "lv_value")
        public Integer levelValue;

        @MessageField(name = "text")
        public String text;
    }

    // 8. camp_w_bp
    public static class ConfCampWarBpTask extends MessageBase {
        @MessageField(name = "id")
        public Integer id;

        @MessageField(name = "l")
        public Integer scoreLimit;

        @MessageField(name = "s")
        public Integer score;

        @MessageField(name = "t")
        public Integer target;
    }

    // 9. camp_w_node_lv
    public static class ConfCampWarNodeLevel extends MessageBase {
        @MessageField(name = "lv")
        public Integer level;

        @MessageField(name = "first_p")
        public Integer firstPoints;

        @MessageField(name = "time_p")
        public Integer timePoints;

        @MessageField(name = "soldiers")
        public List<Integer> soldiers = new ArrayList<Integer>();

        @MessageField(name = "ext_p")
        public Integer extraPoints;
    }

    // 10. camp_w_stage
    public static class ConfCampWarBattleStage extends MessageBase {
        @MessageField(name = "stage")
        public Integer stage;

        @MessageField(name = "o_lv")
        public Integer openLevel;

        @MessageField(name = "dur")
        public Integer duration; // minutes
    }
}
