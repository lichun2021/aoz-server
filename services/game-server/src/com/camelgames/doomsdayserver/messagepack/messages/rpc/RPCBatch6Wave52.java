package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.ArrayList;
import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleData;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliance;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailBattleUser;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailPvp;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCAction;

/**
 * AOZ 1.3.885 Phase 5 Wave 5.2 MessagePack DTOs, Official RPC Definitions (40 actions) & Static Conf DTOs.
 *
 * Verified verbatim against official-apk/extracted/lua/:
 *   1. 3077 SoloFight / LordWar (17 RPC actions: 970500-970519):
 *      solofight/config/sf_config.txt, solofight/data/sf_data.txt, sf_pvedata.txt,
 *      sf_rankdata.txt, sf_rankrwddata.txt, sf_reportdata.txt,
 *      solofight/ui/dd_fp_solofight.txt, dd_fp_sf_trials.txt, dd_fp_sf_battlepass.txt,
 *      dd_fp_sf_rank.txt, dd_mb_sf_bet.txt, dd_mb_sf_buffselect.txt, dd_mb_sf_troopinfo.txt,
 *      dd_mb_sf_troopchange.txt, dd_mb_sf_finalfight.txt, sf_trial_itemui.txt, sf_rewarditemui.txt, sf_taskitemui.txt
 *   2. 3095 AllianceChampion / LeagueWar (23 RPC actions: 971500-971525):
 *      activity_alliancechampion/config/alliancechampionconf.txt,
 *      battleengine/configs/alliancechampionitemconfs.txt,
 *      activity_alliancechampion/data/alliancechampiondata.txt, alliancechampionarmydata.txt, alliancechampionrankdata.txt,
 *      activity_alliancechampion/ui/dd_fp_alliancechampion.txt, dd_fp_alliancechampiondeploy.txt,
 *      dd_fp_alliancechampioneditor.txt, dd_fp_alliancechampionitemuse.txt, alliancechampionitemui.txt,
 *      dd_fp_alliancechampionbattlepass.txt, dd_fp_alliancechampionaccumulated.txt,
 *      dd_mb_alliancechampionaccumulatedpayrank.txt, dd_fp_alliancechampiontrain.txt,
 *      dd_fp_alliancechampionstore.txt, dd_fp_alliancechampionreplay.txt, dd_fp_alliancechampionreport.txt,
 *      dd_mb_alliancechampionbet.txt, dd_mb_alliancechampionkillreward.txt,
 *      dd_mb_alliancechampiontroopchange.txt, dd_mb_alliancechampiontroopdetails.txt,
 *      data/servergen/viewalliance.txt, data/servergen/viewleaguewarmatchupinfo.txt, data/servergen/messagedata.txt
 */
public class RPCBatch6Wave52 {

    // ==================== Module A: 3077 SoloFight / LordWar (17 actions) ====================
    public static final int ACTION_LORD_WAR_PANEL = 970500;
    public static final int ACTION_LORD_WAR_RANK = 970501;
    public static final int ACTION_LORD_WAR_BP = 970502;
    public static final int ACTION_LORD_WAR_LEVEL_REWARD = 970503;
    public static final int ACTION_LORD_WAR_TROOP_SETTING = 970505;
    public static final int ACTION_LORD_WAR_PVE = 970506;
    public static final int ACTION_LORD_WAR_TROOP_DETAIL = 970507;
    public static final int ACTION_LORD_WAR_BET = 970508;
    public static final int ACTION_LORD_WAR_BATTLE_REPORT = 970509;
    public static final int ACTION_LORD_WAR_BATTLE_MAIL_PVP = 970510;
    public static final int ACTION_LORD_WAR_YESTERDAY_REPORT = 970511;
    public static final int ACTION_LORD_WAR_PVE_BATTLE_HISTORY = 970512;
    public static final int ACTION_LORD_WAR_TROOP_CURE = 970513;
    public static final int ACTION_LORD_WAR_SIGN_UP = 970514;
    public static final int ACTION_LORD_WAR_LEVEL_PANEL = 970516;
    public static final int ACTION_LORD_WAR_BUY_ITEM = 970518;
    public static final int ACTION_LORD_WAR_TECH_CHANGE_TIP = 970519;

    // ==================== Module B: 3095 AllianceChampion / LeagueWar (23 actions) ====================
    public static final int ACTION_LEAGUE_WAR_PANEL = 971500;
    public static final int ACTION_LEAGUE_WAR_RANK = 971501;
    public static final int ACTION_LEAGUE_WAR_ADJUST = 971502;
    public static final int ACTION_LEAGUE_WAR_LANE_SWAP = 971503;
    public static final int ACTION_LEAGUE_WAR_LINEUP = 971504;
    public static final int ACTION_LEAGUE_WAR_YESTERDAY_REPORT = 971505;
    public static final int ACTION_LEAGUE_WAR_ITEM = 971506;
    public static final int ACTION_LEAGUE_WAR_TROOP_SETTING = 971507;
    public static final int ACTION_LEAGUE_WAR_TROOP_DETAIL = 971508;
    public static final int ACTION_LEAGUE_WAR_BET = 971509;
    public static final int ACTION_LEAGUE_WAR_BATTLE_REPORT = 971510;
    public static final int ACTION_LEAGUE_WAR_BATTLE_MAIL = 971511;
    public static final int ACTION_LEAGUE_WAR_BATTLE_REPLAY = 971512;
    public static final int ACTION_LEAGUE_WAR_KILL_REWARD = 971513;
    public static final int ACTION_LEAGUE_WAR_BP = 971515;
    public static final int ACTION_LEAGUE_WAR_BUY_ITEM = 971517;
    public static final int ACTION_LEAGUE_WAR_RECHARGE_PANEL = 971518;
    public static final int ACTION_LEAGUE_WAR_RECHARGE_REWARD = 971519;
    public static final int ACTION_LEAGUE_WAR_UPDATE_ALLI_BUFF_POINT = 971520;
    public static final int ACTION_LEAGUE_WAR_LINEUP_UPDATE = 971521;
    public static final int ACTION_LEAGUE_WAR_RECHARGE_RANK = 971522;
    public static final int ACTION_LEAGUE_WAR_SOLDIER_BUFF_PANEL = 971523;
    public static final int ACTION_LEAGUE_WAR_SOLDIER_BUFF_UPGRADE = 971524;
    public static final int ACTION_LEAGUE_WAR_CALL_ALLY = 971525;

    // =========================================================================
    // Shared Extended Views (subclassing framework/game-server Views without modifying them)
    // =========================================================================

    public static class ViewWave52User extends ViewUserSimple {
        private static final long serialVersionUID = 1L;

        @MessageField(name = "l_w_b_n")
        public Integer lordWarBetNum;
    }

    public static class ViewWave52Alliance extends ViewAlliance {
        @MessageField(name = "l_w_star")
        public Integer leagueWarStar;

        @MessageField(name = "l_w_b_n")
        public Integer leagueWarBetNum;

        @MessageField(name = "l_w_s")
        public Integer leagueWarScore;
    }

    public static class ViewWave52MailBattleUser extends ViewMailBattleUser {
        @MessageField(name = "lwbfp")
        public List<Integer> lordWarBuffFromPve;

        @MessageField(name = "lwub")
        public List<Integer> leagueWarUserBuff;
    }

    public static class ViewWave52MailPvp extends ViewMailPvp {
        @MessageField(name = "lord_wid")
        public Long lordWarId;

        @MessageField(name = "lord_wt")
        public Integer lordWarType; // 0=qualifier, 1=crown, 2=gold

        @MessageField(name = "league_wid")
        public Long leagueWarId;

        @MessageField(name = "league_wt")
        public Integer leagueWarType; // 0=group, 1=star
    }

    public static class ViewWave52BpTier extends MessageBase {
        @MessageField(name = "exp")
        public Integer exp;

        @MessageField(name = "r")
        public List<Reward> freeRewards = new ArrayList<Reward>();

        @MessageField(name = "ar")
        public List<Reward> advRewards = new ArrayList<Reward>();

        @MessageField(name = "s")
        public Integer status; // 0=locked, 1=claimable, 2=claimed

        @MessageField(name = "g_r")
        public Integer gachaReward; // 0=normal level, 1=max-level gacha tier
    }

    public static class ViewWave52BpTask extends MessageBase {
        @MessageField(name = "ti")
        public Integer taskId;

        @MessageField(name = "tt")
        public Integer taskType;

        @MessageField(name = "tc")
        public Integer targetCount;

        @MessageField(name = "tl")
        public Integer targetLevel;

        @MessageField(name = "desc")
        public String desc;

        @MessageField(name = "cc")
        public Integer curCount;

        @MessageField(name = "j_id")
        public Integer jumpId;

        @MessageField(name = "st")
        public Integer status; // 0=in progress, 1=claimable, 2=claimed

        @MessageField(name = "sc")
        public Integer score;

        @MessageField(name = "rewards")
        public List<Reward> rewards = new ArrayList<Reward>();
    }

    // =========================================================================
    // Module A: 3077 SoloFight / LordWar Views & 17 RPCs (970500 - 970519)
    // =========================================================================

    public static class ViewLordWarMatchupInfo extends MessageBase {
        @MessageField(name = "b_r_i")
        public Long battleReportId;

        @MessageField(name = "id")
        public Long id;

        @MessageField(name = "users")
        public List<ViewWave52User> users = new ArrayList<ViewWave52User>();

        @MessageField(name = "w_u_i")
        public Long winUserId;

        @MessageField(name = "g_t")
        public Integer groupType; // 1=Crown, 2=Gold
    }

    public static class ViewLordWarAllianceInfo extends MessageBase {
        @MessageField(name = "users")
        public List<ViewWave52User> users = new ArrayList<ViewWave52User>();

        @MessageField(name = "v_a")
        public ViewWave52Alliance alliance;
    }

    public static class ViewLordWarDailyPopPanel extends MessageBase {
        @MessageField(name = "m_i")
        public ViewLordWarMatchupInfo matchInfo;

        @MessageField(name = "t")
        public Integer status; // 1..7

        @MessageField(name = "w_c")
        public Integer winCount;
    }

    public static class ViewLordWarLayerData extends MessageBase {
        @MessageField(name = "b_l")
        public List<Integer> buffList = new ArrayList<Integer>();

        @MessageField(name = "f")
        public Integer finish; // 0=not cleared, 1=cleared

        @MessageField(name = "layer")
        public Integer layer;

        @MessageField(name = "m_g")
        public List<Integer> monsterGids = new ArrayList<Integer>();

        @MessageField(name = "order")
        public Integer order;

        @MessageField(name = "r_n_g")
        public Integer refNeedGid;

        @MessageField(name = "r_n_m")
        public Integer refNeedNum;

        @MessageField(name = "s_b_l")
        public List<Integer> selectedBuffList = new ArrayList<Integer>();

        @MessageField(name = "s_bu")
        public Integer selectedBuff; // for type=2 rest/buff layer: 1=chose buff, 0=not yet

        @MessageField(name = "ty")
        public Integer type; // 0=normal enemy, 1=boss, 2=rest/buff

        @MessageField(name = "w_m_g")
        public Integer winMonsterGid;

        @MessageField(name = "b_a2")
        public Integer buffAnnounce2; // permille blue prob

        @MessageField(name = "b_a3")
        public Integer buffAnnounce3; // permille purple prob

        @MessageField(name = "b_a4")
        public Integer buffAnnounce4; // permille orange prob

        @MessageField(name = "g_t")
        public List<String> guideText = new ArrayList<String>(); // MUST be non-empty!

        @MessageField(name = "cheat")
        public Integer cheat; // 1=cleared via TrialKey
    }

    public static class ViewMailLordWarPve extends MessageBase {
        @MessageField(name = "atks")
        public List<ViewMailBattleUser> attackers = new ArrayList<ViewMailBattleUser>();

        @MessageField(name = "defs")
        public List<ViewMailBattleUser> defenders = new ArrayList<ViewMailBattleUser>();

        @MessageField(name = "lord_wid")
        public Long lordWarId;

        @MessageField(name = "atkv")
        public Boolean atkVictory;

        @MessageField(name = "b_t")
        public Long battleTime;

        @MessageField(name = "la")
        public Integer layer;

        @MessageField(name = "m_g")
        public Integer monsterGid;

        @MessageField(name = "pbid")
        public Long playBackId;
    }

    public static class ViewLordWarGroupRank extends MessageBase {
        @MessageField(name = "w_c")
        public Integer winCount;

        @MessageField(name = "rs")
        public List<ViewWave52User> rankList = new ArrayList<ViewWave52User>();

        @MessageField(name = "s_r")
        public ViewWave52User selfRank;

        @MessageField(name = "num")
        public Integer totalCount;
    }

    public static class ViewLordWarGoldRankReward extends MessageBase {
        @MessageField(name = "w_c")
        public Integer winCount;

        @MessageField(name = "rwds")
        public List<Reward> rewards = new ArrayList<Reward>();
    }

    public static class ViewLordWarCrownRankReward extends MessageBase {
        @MessageField(name = "st_r")
        public Integer startRank;

        @MessageField(name = "end_r")
        public Integer endRank;

        @MessageField(name = "new")
        public Boolean hasNew;

        @MessageField(name = "rwds")
        public List<Reward> rewards = new ArrayList<Reward>();

        @MessageField(name = "b_new")
        public Boolean buffNew;

        @MessageField(name = "b_rwds")
        public List<Reward> buffRewards = new ArrayList<Reward>();

        @MessageField(name = "n_l")
        public List<Integer> newList = new ArrayList<Integer>();
    }

    public static class ViewLordWarLevelTier extends MessageBase {
        @MessageField(name = "t")
        public Integer target;

        @MessageField(name = "s")
        public Integer status; // 0=locked, 1=claimable, 2=claimed

        @MessageField(name = "r")
        public List<Reward> rewards = new ArrayList<Reward>();
    }

    // 1. lordWarPanel (970500)
    @MessageAction(action = RPCAction.lordWarPanel)
    public static class LordWarPanelRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.lordWarPanel)
    public static class LordWarPanelResponse extends ResponseMessage {
        @MessageField(name = "a_s_n")
        public Integer allSoldierNum;

        @MessageField(name = "c_s_n")
        public Integer curSoldierNum;

        @MessageField(name = "b_t")
        public Integer bpTip;

        @MessageField(name = "a_l_t")
        public Integer taskTip;

        @MessageField(name = "c_p_l")
        public Integer curPveLevel;

        @MessageField(name = "m_l")
        public Integer maxLayer;

        @MessageField(name = "status")
        public Integer status; // 0..7 (client adds +1 -> 1..8)

        @MessageField(name = "t_p_f_t")
        public Long todayPveFinishTime;

        @MessageField(name = "u_s")
        public Integer userStatus; // 0=not passed trial, 1=passed

        @MessageField(name = "r_n_t")
        public Integer rankNewTip;

        @MessageField(name = "a_i")
        public List<ViewLordWarAllianceInfo> allianceInfos = new ArrayList<ViewLordWarAllianceInfo>();

        @MessageField(name = "m_i")
        public List<ViewLordWarMatchupInfo> matchInfos = new ArrayList<ViewLordWarMatchupInfo>();

        @MessageField(name = "s_m_i")
        public ViewLordWarMatchupInfo selfMatchInfo;

        @MessageField(name = "b_u_i")
        public Long betUserId;

        @MessageField(name = "mojo")
        public Integer mojo; // 0=not bet, >0=bet amount

        @MessageField(name = "d_p_p")
        public ViewLordWarDailyPopPanel dailyPopPanel;

        @MessageField(name = "b_u")
        public ViewWave52User bestUser;

        @MessageField(name = "j_c_l")
        public Integer joinCityLvl;

        @MessageField(name = "n_s_s_t")
        public Long nextStatusStartTime;

        @MessageField(name = "r_s")
        public List<Integer> recentSoldiers = new ArrayList<Integer>();
    }

    // 2. lordWarRank (970501)
    @MessageAction(action = RPCAction.lordWarRank)
    public static class LordWarRankRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.lordWarRank)
    public static class LordWarRankResponse extends ResponseMessage {
        @MessageField(name = "f_t_r")
        public List<ViewWave52User> finalTopRanks = new ArrayList<ViewWave52User>();

        @MessageField(name = "g_r")
        public List<ViewLordWarGroupRank> goldRanks = new ArrayList<ViewLordWarGroupRank>();

        @MessageField(name = "t_r")
        public List<ViewLordWarGroupRank> crownGroupRanks = new ArrayList<ViewLordWarGroupRank>();

        @MessageField(name = "g_r_c")
        public List<ViewLordWarGoldRankReward> goldRewardConfs = new ArrayList<ViewLordWarGoldRankReward>();

        @MessageField(name = "t_r_c")
        public List<ViewLordWarCrownRankReward> crownRewardConfs = new ArrayList<ViewLordWarCrownRankReward>();

        @MessageField(name = "a_r")
        public List<ViewWave52Alliance> allianceRanks = new ArrayList<ViewWave52Alliance>();

        @MessageField(name = "s_a")
        public ViewWave52Alliance selfAlliance;
    }

    // 3. lordWarBp (970502)
    @MessageAction(action = RPCAction.lordWarBp)
    public static class LordWarBpRequest extends RequestMessage {
        @MessageField(name = "o_t")
        public Integer opType; // 0=query, 1=claim tier, 2=gacha draw, 3=claim task

        @MessageField(name = "t")
        public Integer target;
    }

    @MessageAction(action = RPCAction.lordWarBp)
    public static class LordWarBpResponse extends ResponseMessage {
        @MessageField(name = "buy")
        public Boolean buy;

        @MessageField(name = "si")
        public List<Reward> specialShowIcon = new ArrayList<Reward>();

        @MessageField(name = "ss")
        public List<Reward> specialShowTop = new ArrayList<Reward>();

        @MessageField(name = "exp")
        public Integer exp;

        @MessageField(name = "confs")
        public List<ViewWave52BpTier> confs = new ArrayList<ViewWave52BpTier>();

        @MessageField(name = "tasks")
        public List<ViewWave52BpTask> tasks = new ArrayList<ViewWave52BpTask>();

        @MessageField(name = "ttl")
        public Long taskLeftTime;

        @MessageField(name = "rewards")
        public List<Reward> rewards;

        @MessageField(name = "g_r_c")
        public Integer canDrawRwTime;

        @MessageField(name = "g_rs")
        public List<Reward> drawRwList = new ArrayList<Reward>();
    }

    // 4. lordWarLevelReward (970503)
    @MessageAction(action = RPCAction.lordWarLevelReward)
    public static class LordWarLevelRewardRequest extends RequestMessage {
        @MessageField(name = "t")
        public Integer target;
    }

    @MessageAction(action = RPCAction.lordWarLevelReward)
    public static class LordWarLevelRewardResponse extends ResponseMessage {
        @MessageField(name = "t")
        public Integer target;

        @MessageField(name = "r")
        public List<Reward> rewards = new ArrayList<Reward>();

        @MessageField(name = "l")
        public List<ViewLordWarLevelTier> levels = new ArrayList<ViewLordWarLevelTier>();
    }

    // 5. lordWarTroopSetting (970505)
    @MessageAction(action = RPCAction.lordWarTroopSetting)
    public static class LordWarTroopSettingRequest extends RequestMessage {
        @MessageField(name = "s_buff")
        public Integer syncBuff;

        @MessageField(name = "soldiers")
        public List<Integer> soldiers = new ArrayList<Integer>();

        @MessageField(name = "fighter_id")
        public Long fighterId;
    }

    @MessageAction(action = RPCAction.lordWarTroopSetting)
    public static class LordWarTroopSettingResponse extends ResponseMessage {
        @MessageField(name = "a_s")
        public List<Integer> allSoldiers = new ArrayList<Integer>();

        @MessageField(name = "c_s")
        public List<Integer> curSoldiers = new ArrayList<Integer>();

        @MessageField(name = "a_s_n")
        public Integer allSoldierNum;

        @MessageField(name = "c_s_n")
        public Integer curSoldierNum;
    }

    // 6. lordWarPve (970506)
    @MessageAction(action = RPCAction.lordWarPve)
    public static class LordWarPveRequest extends RequestMessage {
        @MessageField(name = "o_t")
        public Integer opType; // 0=query, 1=attack/cheat, 2=select buff or heal, 3=refresh buff, 5=open buff on type=2

        @MessageField(name = "gid")
        public Integer gid;

        @MessageField(name = "cost_gid")
        public Integer costGid;

        @MessageField(name = "cost")
        public Integer costNum;
    }

    @MessageAction(action = RPCAction.lordWarPve)
    public static class LordWarPveResponse extends ResponseMessage {
        @MessageField(name = "bs")
        public List<Integer> buffs = new ArrayList<Integer>();

        @MessageField(name = "l_d")
        public List<ViewLordWarLayerData> layerData = new ArrayList<ViewLordWarLayerData>();

        @MessageField(name = "battle")
        public BattleData battle;

        @MessageField(name = "v_m_l_w_p")
        public ViewMailLordWarPve viewMailLordWarPve;

        @MessageField(name = "a_s")
        public List<Integer> allSoldiers = new ArrayList<Integer>();

        @MessageField(name = "c_s")
        public List<Integer> curSoldiers = new ArrayList<Integer>();

        @MessageField(name = "a_k")
        public Integer attackWin; // 1=win, 0=lose

        @MessageField(name = "a_l_t")
        public Integer accumulateLayersTip;

        @MessageField(name = "c_n")
        public Integer cheatNum;
    }

    // 7. lordWarTroopDetail (970507)
    @MessageAction(action = RPCAction.lordWarTroopDetail)
    public static class LordWarTroopDetailRequest extends RequestMessage {
        @MessageField(name = "uid")
        public Long tarUserId;

        @MessageField(name = "pre")
        public Integer pre;
    }

    @MessageAction(action = RPCAction.lordWarTroopDetail)
    public static class LordWarTroopDetailResponse extends ResponseMessage {
        @MessageField(name = "ar")
        public List<Integer> troopSoldiers = new ArrayList<Integer>();

        @MessageField(name = "a_s_n")
        public Integer allSoldierNum;

        @MessageField(name = "e_d")
        public List<Integer> effectDatas = new ArrayList<Integer>();

        @MessageField(name = "i_b")
        public List<Integer> itemBuffs = new ArrayList<Integer>();

        @MessageField(name = "i_b2")
        public List<Integer> itemBuffs2 = new ArrayList<Integer>();

        @MessageField(name = "techs")
        public List<Integer> techs = new ArrayList<Integer>();

        @MessageField(name = "c_b_b")
        public List<Integer> crossAttri = new ArrayList<Integer>();

        @MessageField(name = "ba_ws")
        public List<Integer> warriorMagics = new ArrayList<Integer>();

        @MessageField(name = "totem_gid")
        public Integer totemGid;

        @MessageField(name = "f_p")
        public Integer fightPower;

        @MessageField(name = "t_p_l")
        public List<Integer> titanPowerList = new ArrayList<Integer>();

        @MessageField(name = "s_s")
        public List<Integer> surplusSoldiers = new ArrayList<Integer>();

        @MessageField(name = "user")
        public ViewWave52User user;
    }

    // 8. lordWarBet (970508)
    @MessageAction(action = RPCAction.lordWarBet)
    public static class LordWarBetRequest extends RequestMessage {
        @MessageField(name = "m_i")
        public Long matchupId;

        @MessageField(name = "u_i")
        public Long tarUserId;

        @MessageField(name = "m")
        public Integer mojo;
    }

    @MessageAction(action = RPCAction.lordWarBet)
    public static class LordWarBetResponse extends ResponseMessage {
        @MessageField(name = "m_i")
        public Long matchupId;

        @MessageField(name = "b_u_i")
        public Long betUserId;

        @MessageField(name = "mojo")
        public Integer mojo;
    }

    // 9. lordWarBattleReport (970509)
    @MessageAction(action = RPCAction.lordWarBattleReport)
    public static class LordWarBattleReportRequest extends RequestMessage {
        @MessageField(name = "id")
        public Long id;
    }

    @MessageAction(action = RPCAction.lordWarBattleReport)
    public static class LordWarBattleReportResponse extends ResponseMessage {
        @MessageField(name = "report")
        public BattleData report;
    }

    // 10. lordWarBattleMailPvp (970510)
    @MessageAction(action = RPCAction.lordWarBattleMailPvp)
    public static class LordWarBattleMailPvpRequest extends RequestMessage {
        @MessageField(name = "id")
        public Long matchupId;
    }

    @MessageAction(action = RPCAction.lordWarBattleMailPvp)
    public static class LordWarBattleMailPvpResponse extends ResponseMessage {
        @MessageField(name = "v")
        public ViewWave52MailPvp mail;
    }

    // 11. lordWarYesterdayReport (970511)
    @MessageAction(action = RPCAction.lordWarYesterdayReport)
    public static class LordWarYesterdayReportRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.lordWarYesterdayReport)
    public static class LordWarYesterdayReportResponse extends ResponseMessage {
        @MessageField(name = "v")
        public List<ViewLordWarMatchupInfo> matchInfos = new ArrayList<ViewLordWarMatchupInfo>();
    }

    // 12. lordWarPveBattleHistory (970512)
    @MessageAction(action = RPCAction.lordWarPveBattleHistory)
    public static class LordWarPveBattleHistoryRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.lordWarPveBattleHistory)
    public static class LordWarPveBattleHistoryResponse extends ResponseMessage {
        @MessageField(name = "l")
        public List<ViewMailLordWarPve> list = new ArrayList<ViewMailLordWarPve>();
    }

    // 13. lordWarTroopCure (970513)
    @MessageAction(action = RPCAction.lordWarTroopCure)
    public static class LordWarTroopCureRequest extends RequestMessage {
        @MessageField(name = "i_g")
        public Integer itemGid;
    }

    @MessageAction(action = RPCAction.lordWarTroopCure)
    public static class LordWarTroopCureResponse extends ResponseMessage {
        @MessageField(name = "a_s")
        public List<Integer> allSoldiers = new ArrayList<Integer>();

        @MessageField(name = "c_s")
        public List<Integer> curSoldiers = new ArrayList<Integer>();
    }

    // 14. lordWarSignUp (970514)
    @MessageAction(action = RPCAction.lordWarSignUp)
    public static class LordWarSignUpRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.lordWarSignUp)
    public static class LordWarSignUpResponse extends ResponseMessage {
        @MessageField(name = "signed")
        public Boolean signed;

        @MessageField(name = "u_s")
        public Integer userStatus;

        @MessageField(name = "status")
        public Integer status;
    }

    // 15. lordWarLevelPanel (970516)
    @MessageAction(action = RPCAction.lordWarLevelPanel)
    public static class LordWarLevelPanelRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.lordWarLevelPanel)
    public static class LordWarLevelPanelResponse extends ResponseMessage {
        @MessageField(name = "c_p_l")
        public Integer curPveLevel;

        @MessageField(name = "m_l")
        public Integer maxLayer;

        @MessageField(name = "l")
        public List<ViewLordWarLevelTier> levels = new ArrayList<ViewLordWarLevelTier>();
    }

    // 16. lordWarBuyItem (970518)
    @MessageAction(action = RPCAction.lordWarBuyItem)
    public static class LordWarBuyItemRequest extends RequestMessage {
        @MessageField(name = "g")
        public Integer gid;

        @MessageField(name = "c")
        public Integer count;
    }

    @MessageAction(action = RPCAction.lordWarBuyItem)
    public static class LordWarBuyItemResponse extends ResponseMessage {
        @MessageField(name = "c_n")
        public Integer cheatNum;

        @MessageField(name = "rewards")
        public List<Reward> rewards = new ArrayList<Reward>();
    }

    // 17. lordWarTechChangeTip (970519)
    @MessageAction(action = RPCAction.lordWarTechChangeTip)
    public static class LordWarTechChangeTipRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.lordWarTechChangeTip)
    public static class LordWarTechChangeTipResponse extends ResponseMessage {
        @MessageField(name = "tip")
        public Integer tip;
    }

    // =========================================================================
    // Module B: 3095 AllianceChampion / LeagueWar Views & 23 RPCs (971500 - 971525)
    // =========================================================================

    public static class ViewLeagueWarMatchUpInfo extends MessageBase {
        @MessageField(name = "allis")
        public List<ViewWave52Alliance> alliances = new ArrayList<ViewWave52Alliance>();

        @MessageField(name = "id")
        public Long id;

        @MessageField(name = "w_a_i")
        public Long winAllianceId;

        @MessageField(name = "top")
        public Integer top; // 0=normal, 1=undefeated group
    }

    public static class ViewLeagueWarDailyPopPanel extends MessageBase {
        @MessageField(name = "t")
        public Integer status; // 1=group settlement, 2=star battle result

        @MessageField(name = "s")
        public Integer star;

        @MessageField(name = "m_i")
        public ViewLeagueWarMatchUpInfo matchUpInfo;
    }

    public static class ViewLeagueWarAlliBuff extends MessageBase {
        @MessageField(name = "id")
        public Integer id;

        @MessageField(name = "g")
        public Integer gid;

        @MessageField(name = "e_v")
        public Integer effectValue;

        @MessageField(name = "icon")
        public String icon;

        @MessageField(name = "p")
        public Integer point;

        @MessageField(name = "text")
        public String text;

        @MessageField(name = "special")
        public Integer special;
    }

    public static class ViewLeagueWarUserArmy extends MessageBase {
        @MessageField(name = "i_g")
        public Integer itemGid;

        @MessageField(name = "idx")
        public Integer index; // 1..N in lane, 0=idle

        @MessageField(name = "lane")
        public Integer lane; // 0=idle, 1=left, 2=center, 3=right

        @MessageField(name = "power")
        public Long power;

        @MessageField(name = "user")
        public ViewWave52User user;

        @MessageField(name = "item_user")
        public ViewWave52User itemUser;
    }

    public static class ViewLeagueWarGroupRank extends MessageBase {
        @MessageField(name = "g_i")
        public Integer groupId;

        @MessageField(name = "rs")
        public List<ViewWave52Alliance> ranks = new ArrayList<ViewWave52Alliance>();

        @MessageField(name = "s_r")
        public ViewWave52Alliance selfRank;
    }

    public static class ViewLeagueWarStarRankReward extends MessageBase {
        @MessageField(name = "new")
        public List<Integer> newList = new ArrayList<Integer>();

        @MessageField(name = "rwds")
        public List<Reward> rewards = new ArrayList<Reward>();

        @MessageField(name = "st")
        public Integer star;

        @MessageField(name = "popul")
        public Integer alliReputation;
    }

    public static class ViewLeagueWarReplayRecord extends MessageBase {
        @MessageField(name = "a_s_c1")
        public Integer allSoldierCount1;

        @MessageField(name = "a_s_c2")
        public Integer allSoldierCount2;

        @MessageField(name = "c_s_c1")
        public Integer survivalSoldierCount1;

        @MessageField(name = "c_s_c2")
        public Integer survivalSoldierCount2;

        @MessageField(name = "i_g1")
        public List<Integer> itemGid1 = new ArrayList<Integer>();

        @MessageField(name = "i_g2")
        public List<Integer> itemGid2 = new ArrayList<Integer>();

        @MessageField(name = "idx1")
        public Integer index1;

        @MessageField(name = "idx2")
        public Integer index2;

        @MessageField(name = "m_i")
        public Long mailId;

        @MessageField(name = "uid1")
        public Long userId1;

        @MessageField(name = "uid2")
        public Long userId2;

        @MessageField(name = "w_c1")
        public Integer winCount1;

        @MessageField(name = "w_c2")
        public Integer winCount2;

        @MessageField(name = "p1")
        public Long power1;

        @MessageField(name = "p2")
        public Long power2;

        @MessageField(name = "w_u_i")
        public Long winUserId;

        @MessageField(name = "m_s_g1")
        public Integer maxSoldierGid1;

        @MessageField(name = "m_s_g2")
        public Integer maxSoldierGid2;
    }

    public static class ViewLeagueWarReplay extends MessageBase {
        @MessageField(name = "lane")
        public Integer lane; // 1=left, 2=center, 3=right

        @MessageField(name = "left1")
        public Integer left1;

        @MessageField(name = "left2")
        public Integer left2;

        @MessageField(name = "num1")
        public Integer num1;

        @MessageField(name = "num2")
        public Integer num2;

        @MessageField(name = "records")
        public List<ViewLeagueWarReplayRecord> records = new ArrayList<ViewLeagueWarReplayRecord>();

        @MessageField(name = "uids1")
        public List<Long> uids1 = new ArrayList<Long>();

        @MessageField(name = "uids2")
        public List<Long> uids2 = new ArrayList<Long>();
    }

    public static class ViewLeagueWarKillReward extends MessageBase {
        @MessageField(name = "cnt")
        public Integer count;

        @MessageField(name = "rwds")
        public List<Reward> rewards = new ArrayList<Reward>();
    }

    public static class ViewLeagueWarRechargeTier extends MessageBase {
        @MessageField(name = "mj")
        public Integer score;

        @MessageField(name = "st")
        public Integer status; // 0=locked, 1=claimable, 2=claimed

        @MessageField(name = "re")
        public List<Reward> rewards = new ArrayList<Reward>();

        @MessageField(name = "new")
        public String newStr; // MUST be "" (not null)

        @MessageField(name = "ty")
        public Integer type;
    }

    public static class ViewLeagueWarRechargeRankUser extends MessageBase {
        @MessageField(name = "uid")
        public Long uid;

        @MessageField(name = "name")
        public String name;

        @MessageField(name = "crs")
        public Long score;

        @MessageField(name = "th")
        public Integer likesCount;

        @MessageField(name = "st")
        public Integer thumbStatus;

        @MessageField(name = "nne")
        public Integer nicknameEffect;
    }

    // 18. leagueWarPanel (971500)
    @MessageAction(action = RPCAction.leagueWarPanel)
    public static class LeagueWarPanelRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.leagueWarPanel)
    public static class LeagueWarPanelResponse extends ResponseMessage {
        @MessageField(name = "j_c_l")
        public Integer joinCityLvl;

        @MessageField(name = "elg")
        public Integer eligibility; // 0=no, 1=yes

        @MessageField(name = "d_p_p")
        public ViewLeagueWarDailyPopPanel dailyPopPanel;

        @MessageField(name = "status")
        public Integer status; // AllianceChampionStage 0..7

        @MessageField(name = "n_s_s_t")
        public Long nextStatusStartTime;

        @MessageField(name = "t_a_f_t")
        public Long todayAdjustFinishTime;

        @MessageField(name = "a_i")
        public List<ViewWave52Alliance> groupAlliInfos = new ArrayList<ViewWave52Alliance>();

        @MessageField(name = "g_a_r")
        public Integer groupAllianceRank;

        @MessageField(name = "w_c")
        public Integer groupWinCount;

        @MessageField(name = "p_t_n")
        public Integer preTopN;

        @MessageField(name = "id")
        public Long id;

        @MessageField(name = "b_a_i")
        public Long betAlliId;

        @MessageField(name = "mojo")
        public Integer mojo; // 0=not bet, >0=bet amount

        @MessageField(name = "s_n")
        public Integer starNum;

        @MessageField(name = "m_i")
        public List<ViewLeagueWarMatchUpInfo> matchUpInfos = new ArrayList<ViewLeagueWarMatchUpInfo>();

        @MessageField(name = "s_m_i")
        public ViewLeagueWarMatchUpInfo selfMatchInfo;

        @MessageField(name = "b_a")
        public ViewWave52Alliance bestAlli;

        @MessageField(name = "buffs")
        public List<Integer> buffList = new ArrayList<Integer>();

        @MessageField(name = "lvl")
        public Integer buffLevel;

        @MessageField(name = "t_n")
        public Integer topN;

        @MessageField(name = "g_d_f_c")
        public Integer groupDailyFightCount;

        @MessageField(name = "b_t")
        public Integer bpTip;

        @MessageField(name = "t")
        public Integer accTip;

        @MessageField(name = "alli_buff")
        public List<ViewLeagueWarAlliBuff> alliBuffs = new ArrayList<ViewLeagueWarAlliBuff>();

        @MessageField(name = "status_list")
        public List<Integer> statusList = new ArrayList<Integer>();

        @MessageField(name = "u_b")
        public Integer userBuff; // 1=open train

        @MessageField(name = "shop")
        public Integer shop; // 1=open shop

        @MessageField(name = "n_l")
        public Integer numLimit;

        @MessageField(name = "i_l")
        public Integer itemLimit;

        @MessageField(name = "v_t")
        public Integer victoryTimes;

        @MessageField(name = "g_s_s")
        public List<Integer> groupStageStar = new ArrayList<Integer>(); // 9 ints: [min1,max1,s1, min2,max2,s2, min3,max3,s3]

        @MessageField(name = "diff")
        public Integer diff;

        @MessageField(name = "e_l")
        public Integer entryLimit;
    }

    // 19. leagueWarRank (971501)
    @MessageAction(action = RPCAction.leagueWarRank)
    public static class LeagueWarRankRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.leagueWarRank)
    public static class LeagueWarRankResponse extends ResponseMessage {
        @MessageField(name = "g_r")
        public List<ViewLeagueWarGroupRank> groupRanks = new ArrayList<ViewLeagueWarGroupRank>();

        @MessageField(name = "a_r")
        public List<ViewWave52Alliance> alliRanks = new ArrayList<ViewWave52Alliance>();

        @MessageField(name = "s_a")
        public ViewWave52Alliance selfAlliance;

        @MessageField(name = "t_r_c")
        public List<ViewLeagueWarStarRankReward> topRewardConfs = new ArrayList<ViewLeagueWarStarRankReward>();
    }

    // 20. leagueWarAdjust (971502)
    @MessageAction(action = RPCAction.leagueWarAdjust)
    public static class LeagueWarAdjustRequest extends RequestMessage {
        @MessageField(name = "t_u_i")
        public Long tarUserId;

        @MessageField(name = "s_l")
        public Integer sourceLane;

        @MessageField(name = "s_i")
        public Integer sourceIndex;

        @MessageField(name = "t_l")
        public Integer targetLane;

        @MessageField(name = "t_i")
        public Integer targetIndex;
    }

    @MessageAction(action = RPCAction.leagueWarAdjust)
    public static class LeagueWarAdjustResponse extends ResponseMessage {
        @MessageField(name = "infos")
        public List<ViewLeagueWarUserArmy> infos = new ArrayList<ViewLeagueWarUserArmy>();
    }

    // 21. leagueWarLaneSwap (971503)
    @MessageAction(action = RPCAction.leagueWarLaneSwap)
    public static class LeagueWarLaneSwapRequest extends RequestMessage {
        @MessageField(name = "l1")
        public Integer lane1;

        @MessageField(name = "l2")
        public Integer lane2;
    }

    @MessageAction(action = RPCAction.leagueWarLaneSwap)
    public static class LeagueWarLaneSwapResponse extends ResponseMessage {
        @MessageField(name = "infos")
        public List<ViewLeagueWarUserArmy> infos = new ArrayList<ViewLeagueWarUserArmy>();
    }

    // 22. leagueWarLineup (971504)
    @MessageAction(action = RPCAction.leagueWarLineup)
    public static class LeagueWarLineupRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.leagueWarLineup)
    public static class LeagueWarLineupResponse extends ResponseMessage {
        @MessageField(name = "a_t_s")
        public Integer allianceTreasureScore;

        @MessageField(name = "i_n")
        public List<Integer> itemUseList = new ArrayList<Integer>();

        @MessageField(name = "infos")
        public List<ViewLeagueWarUserArmy> infos = new ArrayList<ViewLeagueWarUserArmy>();
    }

    // 23. leagueWarYesterdayReport (971505)
    @MessageAction(action = RPCAction.leagueWarYesterdayReport)
    public static class LeagueWarYesterdayReportRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.leagueWarYesterdayReport)
    public static class LeagueWarYesterdayReportResponse extends ResponseMessage {
        @MessageField(name = "v")
        public List<ViewLeagueWarMatchUpInfo> matchInfos = new ArrayList<ViewLeagueWarMatchUpInfo>();
    }

    // 24. leagueWarItem (971506)
    @MessageAction(action = RPCAction.leagueWarItem)
    public static class LeagueWarItemRequest extends RequestMessage {
        @MessageField(name = "o_t")
        public Integer opType; // 1=use item, 2=retreat item

        @MessageField(name = "i_g")
        public Integer itemGid;

        @MessageField(name = "t_u_i")
        public Long targetUserId;
    }

    @MessageAction(action = RPCAction.leagueWarItem)
    public static class LeagueWarItemResponse extends ResponseMessage {
        @MessageField(name = "info")
        public ViewLeagueWarUserArmy info;

        @MessageField(name = "i_n")
        public List<Integer> itemUseList = new ArrayList<Integer>();
    }

    // 25. leagueWarTroopSetting (971507)
    @MessageAction(action = RPCAction.leagueWarTroopSetting)
    public static class LeagueWarTroopSettingRequest extends RequestMessage {
        @MessageField(name = "s_buff")
        public Integer syncBuff;

        @MessageField(name = "soldiers")
        public List<Integer> soldiers = new ArrayList<Integer>();

        @MessageField(name = "fighter_id")
        public Long fighterId;

        @MessageField(name = "f_a_l")
        public Integer fighterAdvanceLevel;

        @MessageField(name = "f_a_n")
        public Integer fighterAdvanceNum;
    }

    @MessageAction(action = RPCAction.leagueWarTroopSetting)
    public static class LeagueWarTroopSettingResponse extends ResponseMessage {
        @MessageField(name = "info")
        public ViewLeagueWarUserArmy info;
    }

    // 26. leagueWarTroopDetail (971508)
    @MessageAction(action = RPCAction.leagueWarTroopDetail)
    public static class LeagueWarTroopDetailRequest extends RequestMessage {
        @MessageField(name = "uid")
        public Long tarUserId;
    }

    @MessageAction(action = RPCAction.leagueWarTroopDetail)
    public static class LeagueWarTroopDetailResponse extends ResponseMessage {
        @MessageField(name = "ar")
        public List<Integer> troopSoldiers = new ArrayList<Integer>();

        @MessageField(name = "a_s_n")
        public Integer allSoldierNum;

        @MessageField(name = "buffs")
        public List<Integer> buffList = new ArrayList<Integer>();

        @MessageField(name = "i_b")
        public List<Integer> itemBuffs = new ArrayList<Integer>();

        @MessageField(name = "i_b2")
        public List<Integer> itemBuffs2 = new ArrayList<Integer>();

        @MessageField(name = "c_b_b")
        public List<Integer> crossAttri = new ArrayList<Integer>();

        @MessageField(name = "ba_ws")
        public List<Integer> warriorMagics = new ArrayList<Integer>();

        @MessageField(name = "totem_gid")
        public Integer totemGid;

        @MessageField(name = "f_p")
        public Integer fightPower;

        @MessageField(name = "t_p_l")
        public List<Integer> titanPowerList = new ArrayList<Integer>();

        @MessageField(name = "user")
        public ViewWave52User user;
    }

    // 27. leagueWarBet (971509)
    @MessageAction(action = RPCAction.leagueWarBet)
    public static class LeagueWarBetRequest extends RequestMessage {
        @MessageField(name = "m_i")
        public Long matchupId;

        @MessageField(name = "al_i")
        public Long tarAlliId;

        @MessageField(name = "m")
        public Integer mojo;
    }

    @MessageAction(action = RPCAction.leagueWarBet)
    public static class LeagueWarBetResponse extends ResponseMessage {
        @MessageField(name = "b_a_i")
        public Long betAlliId;

        @MessageField(name = "mojo")
        public Integer mojo;
    }

    // 28. leagueWarBattleReport (971510)
    @MessageAction(action = RPCAction.leagueWarBattleReport)
    public static class LeagueWarBattleReportRequest extends RequestMessage {
        @MessageField(name = "id")
        public Long id;
    }

    @MessageAction(action = RPCAction.leagueWarBattleReport)
    public static class LeagueWarBattleReportResponse extends ResponseMessage {
        @MessageField(name = "report")
        public BattleData report;
    }

    // 29. leagueWarBattleMail (971511)
    @MessageAction(action = RPCAction.leagueWarBattleMail)
    public static class LeagueWarBattleMailRequest extends RequestMessage {
        @MessageField(name = "id")
        public Long mailId;
    }

    @MessageAction(action = RPCAction.leagueWarBattleMail)
    public static class LeagueWarBattleMailResponse extends ResponseMessage {
        @MessageField(name = "v")
        public ViewWave52MailPvp mail;
    }

    // 30. leagueWarBattleReplay (971512)
    @MessageAction(action = RPCAction.leagueWarBattleReplay)
    public static class LeagueWarBattleReplayRequest extends RequestMessage {
        @MessageField(name = "id")
        public Long matchupId;

        @MessageField(name = "al_i")
        public Long alliId;
    }

    @MessageAction(action = RPCAction.leagueWarBattleReplay)
    public static class LeagueWarBattleReplayResponse extends ResponseMessage {
        @MessageField(name = "m_i")
        public ViewLeagueWarMatchUpInfo matchInfo;

        @MessageField(name = "replays")
        public List<ViewLeagueWarReplay> replays = new ArrayList<ViewLeagueWarReplay>();

        @MessageField(name = "sta")
        public Integer status;

        @MessageField(name = "users")
        public List<ViewWave52User> users = new ArrayList<ViewWave52User>();

        @MessageField(name = "v_t")
        public Integer victoryTimes;
    }

    // 31. leagueWarKillReward (971513)
    @MessageAction(action = RPCAction.leagueWarKillReward)
    public static class LeagueWarKillRewardRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.leagueWarKillReward)
    public static class LeagueWarKillRewardResponse extends ResponseMessage {
        @MessageField(name = "r_c")
        public List<ViewLeagueWarKillReward> rewardConfs = new ArrayList<ViewLeagueWarKillReward>();
    }

    // 32. leagueWarBp (971515)
    @MessageAction(action = RPCAction.leagueWarBp)
    public static class LeagueWarBpRequest extends RequestMessage {
        @MessageField(name = "o_t")
        public Integer opType; // 0=query, 1=claim tier, 2=gacha draw, 3=claim task

        @MessageField(name = "t")
        public Integer target;
    }

    @MessageAction(action = RPCAction.leagueWarBp)
    public static class LeagueWarBpResponse extends ResponseMessage {
        @MessageField(name = "buy")
        public Boolean buy;

        @MessageField(name = "si")
        public List<Reward> specialShowIcon = new ArrayList<Reward>();

        @MessageField(name = "ss")
        public List<Reward> specialShowTop = new ArrayList<Reward>();

        @MessageField(name = "exp")
        public Integer exp;

        @MessageField(name = "confs")
        public List<ViewWave52BpTier> confs = new ArrayList<ViewWave52BpTier>();

        @MessageField(name = "tasks")
        public List<ViewWave52BpTask> tasks = new ArrayList<ViewWave52BpTask>();

        @MessageField(name = "ttl")
        public Long taskLeftTime;

        @MessageField(name = "rewards")
        public List<Reward> rewards;

        @MessageField(name = "g_r_c")
        public Integer canDrawRwTime;

        @MessageField(name = "g_rs")
        public List<Reward> drawRwList = new ArrayList<Reward>();
    }

    // 33. leagueWarBuyItem (971517)
    @MessageAction(action = RPCAction.leagueWarBuyItem)
    public static class LeagueWarBuyItemRequest extends RequestMessage {
        @MessageField(name = "g")
        public Integer gid;

        @MessageField(name = "c")
        public Integer count;
    }

    @MessageAction(action = RPCAction.leagueWarBuyItem)
    public static class LeagueWarBuyItemResponse extends ResponseMessage {
        @MessageField(name = "rewards")
        public List<Reward> rewards = new ArrayList<Reward>();

        @MessageField(name = "i_n")
        public List<Integer> itemUseList = new ArrayList<Integer>();
    }

    // 34. leagueWarRechargePanel (971518)
    @MessageAction(action = RPCAction.leagueWarRechargePanel)
    public static class LeagueWarRechargePanelRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.leagueWarRechargePanel)
    public static class LeagueWarRechargePanelResponse extends ResponseMessage {
        @MessageField(name = "a_s")
        public Integer totalScore;

        @MessageField(name = "bo")
        public Double bonus;

        @MessageField(name = "gse")
        public Integer exchangeRate;

        @MessageField(name = "p_r")
        public List<ViewLeagueWarRechargeTier> personalRewards = new ArrayList<ViewLeagueWarRechargeTier>();

        @MessageField(name = "p_s")
        public Integer personalScore;

        @MessageField(name = "spb")
        public Integer countBonus;
    }

    // 35. leagueWarRechargeReward (971519)
    @MessageAction(action = RPCAction.leagueWarRechargeReward)
    public static class LeagueWarRechargeRewardRequest extends RequestMessage {
        @MessageField(name = "mojo")
        public Integer mojo;
    }

    @MessageAction(action = RPCAction.leagueWarRechargeReward)
    public static class LeagueWarRechargeRewardResponse extends ResponseMessage {
        @MessageField(name = "r")
        public List<Reward> rewards = new ArrayList<Reward>();
    }

    // 36. leagueWarUpdateAlliBuffPoint (971520)
    @MessageAction(action = RPCAction.leagueWarUpdateAlliBuffPoint)
    public static class LeagueWarUpdateAlliBuffPointRequest extends RequestMessage {
        @MessageField(name = "w_i")
        public Long warId;

        @MessageField(name = "alli_id")
        public Long alliId;

        @MessageField(name = "point")
        public Integer point;
    }

    @MessageAction(action = RPCAction.leagueWarUpdateAlliBuffPoint)
    public static class LeagueWarUpdateAlliBuffPointResponse extends ResponseMessage {
        @MessageField(name = "a_t_s")
        public Integer allianceTreasureScore;

        @MessageField(name = "alli_id")
        public Long alliId;
    }

    // 36b. leagueWarLineupUpdate (971521 — server push / pull lineup update)
    @MessageAction(action = RPCAction.leagueWarLineupUpdate)
    public static class LeagueWarLineupUpdateRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.leagueWarLineupUpdate)
    public static class LeagueWarLineupUpdateResponse extends ResponseMessage {
        @MessageField(name = "update")
        public List<ViewLeagueWarUserArmy> update = new ArrayList<ViewLeagueWarUserArmy>();
    }

    // 37. leagueWarRechargeRank (971522)
    @MessageAction(action = RPCAction.leagueWarRechargeRank)
    public static class LeagueWarRechargeRankRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.leagueWarRechargeRank)
    public static class LeagueWarRechargeRankResponse extends ResponseMessage {
        @MessageField(name = "s")
        public ViewLeagueWarRechargeRankUser self;

        @MessageField(name = "r")
        public List<ViewLeagueWarRechargeRankUser> ranks = new ArrayList<ViewLeagueWarRechargeRankUser>();

        @MessageField(name = "bo")
        public Double bonus;
    }

    // 38. leagueWarSoldierBuffPanel (971523)
    @MessageAction(action = RPCAction.leagueWarSoldierBuffPanel)
    public static class LeagueWarSoldierBuffPanelRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.leagueWarSoldierBuffPanel)
    public static class LeagueWarSoldierBuffPanelResponse extends ResponseMessage {
        @MessageField(name = "buffs")
        public List<Integer> buffList = new ArrayList<Integer>();

        @MessageField(name = "lvl")
        public Integer buffLevel;

        @MessageField(name = "alli_buff")
        public List<ViewLeagueWarAlliBuff> alliBuffs = new ArrayList<ViewLeagueWarAlliBuff>();
    }

    // 39. leagueWarSoldierBuffUpgrade (971524)
    @MessageAction(action = RPCAction.leagueWarSoldierBuffUpgrade)
    public static class LeagueWarSoldierBuffUpgradeRequest extends RequestMessage {
        @MessageField(name = "lvl")
        public Integer level;
    }

    @MessageAction(action = RPCAction.leagueWarSoldierBuffUpgrade)
    public static class LeagueWarSoldierBuffUpgradeResponse extends ResponseMessage {
        @MessageField(name = "buffs")
        public List<Integer> buffList = new ArrayList<Integer>();

        @MessageField(name = "lvl")
        public Integer buffLevel;
    }

    // 40. leagueWarCallAlly (971525)
    @MessageAction(action = RPCAction.leagueWarCallAlly)
    public static class LeagueWarCallAllyRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.leagueWarCallAlly)
    public static class LeagueWarCallAllyResponse extends ResponseMessage {
        @MessageField(name = "cd")
        public Integer cd;

        @MessageField(name = "last_time")
        public Long lastTime;
    }

    // =========================================================================
    // Static Conf DTOs for Conf.java (lord_w_c & l_w_c)
    // =========================================================================

    public static class ConfLordWarBuff extends MessageBase {
        @MessageField(name = "id")
        public Integer id;

        @MessageField(name = "g")
        public Integer gid;

        @MessageField(name = "lvl")
        public Integer level;

        @MessageField(name = "qua")
        public Integer qualify; // MUST be 2, 3, or 4 (Lua indexes BGQualityMap[qualify - 1])

        @MessageField(name = "eff")
        public List<Integer> effect = new ArrayList<Integer>(); // [effectGid, value, ...]

        @MessageField(name = "icon")
        public String icon;
    }

    public static class ConfLordWarConstant extends MessageBase {
        @MessageField(name = "a_l")
        public Integer armyLimit;

        @MessageField(name = "b_l")
        public List<Integer> betList = new ArrayList<Integer>();

        @MessageField(name = "b_p")
        public Integer buffPrice;

        @MessageField(name = "b_r_h")
        public Integer buffRefreshHigh;

        @MessageField(name = "b_r_l")
        public Integer buffRefreshLow;

        @MessageField(name = "p_c")
        public Integer pveCure;

        @MessageField(name = "p_p")
        public Integer promotedPlayer;

        @MessageField(name = "p_t")
        public Integer pveTime; // minutes before midnight

        @MessageField(name = "potion_c")
        public Integer potionCure;

        @MessageField(name = "potion_p")
        public Integer potionPrice;

        @MessageField(name = "d_t")
        public Integer defenseThreshold;

        @MessageField(name = "d_e")
        public Integer defenseExceed;

        @MessageField(name = "c_limit")
        public Integer cheatLimit;

        @MessageField(name = "c_lvl")
        public Integer cheatLevel;

        @MessageField(name = "c_price")
        public Integer cheatPrice;

        @MessageField(name = "p_f_c")
        public Integer potionFreeCure;

        @MessageField(name = "z_lim")
        public Integer zombieLimit;
    }

    public static class ConfLordWarMonster extends MessageBase {
        @MessageField(name = "g")
        public Integer gid;

        @MessageField(name = "n")
        public String name;

        @MessageField(name = "im")
        public Integer image; // MUST be Integer 1..4 (Lua computes "SoloBattle_monster_" .. image*10)

        @MessageField(name = "i")
        public String icon;

        @MessageField(name = "p")
        public Long power;

        @MessageField(name = "s")
        public List<Integer> soldiers = new ArrayList<Integer>(); // flat [warriorGid, count, ...]

        @MessageField(name = "titans")
        public List<Integer> titans = new ArrayList<Integer>();

        @MessageField(name = "plane")
        public Integer warplane;
    }

    public static class ConfLordWar extends MessageBase {
        @MessageField(name = "b_c_l")
        public List<ConfLordWarBuff> buffConfList = new ArrayList<ConfLordWarBuff>();

        @MessageField(name = "c")
        public ConfLordWarConstant constant;

        @MessageField(name = "m_c_l")
        public List<ConfLordWarMonster> monsterConfList = new ArrayList<ConfLordWarMonster>();
    }

    public static class ConfLeagueWarConstant extends MessageBase {
        @MessageField(name = "a_t")
        public Integer adjustTime;

        @MessageField(name = "b_l")
        public List<Integer> betList = new ArrayList<Integer>();

        @MessageField(name = "b_r1")
        public Integer betRatio1;

        @MessageField(name = "b_r2")
        public Integer betRatio2;

        @MessageField(name = "b_r3")
        public Integer betRatio3;

        @MessageField(name = "g_s_r1")
        public Integer groupStageRank1;

        @MessageField(name = "g_s_r2")
        public Integer groupStageRank2;

        @MessageField(name = "g_s_r3")
        public Integer groupStageRank3;

        @MessageField(name = "g_s_s1")
        public Integer groupStageStar1;

        @MessageField(name = "g_s_s2")
        public Integer groupStageStar2;

        @MessageField(name = "g_s_s3")
        public Integer groupStageStar3;

        @MessageField(name = "s_l")
        public Integer starLose;

        @MessageField(name = "s_w")
        public Integer starWin;

        @MessageField(name = "s_w_e")
        public Integer starWinExtra;

        @MessageField(name = "p_l_r")
        public Integer pvpLostRate;

        @MessageField(name = "v_t")
        public Integer victoryTimes;

        @MessageField(name = "lea_w_c_c")
        public Integer leagueWarCallCd;
    }

    public static class ConfLeagueWarSoldierBuff extends MessageBase {
        @MessageField(name = "level")
        public Integer level;

        @MessageField(name = "cost")
        public Integer cost;

        @MessageField(name = "buffs")
        public List<Integer> buffs = new ArrayList<Integer>(); // [effectGid, value]
    }

    public static class ConfLeagueWarItem extends MessageBase {
        @MessageField(name = "g")
        public Integer gid;

        @MessageField(name = "c_b")
        public Integer canBuy;

        @MessageField(name = "e_s")
        public List<Integer> effectShow = new ArrayList<Integer>();

        @MessageField(name = "e_t")
        public Integer effectType;

        @MessageField(name = "e_v")
        public List<Integer> effects = new ArrayList<Integer>();

        @MessageField(name = "p")
        public Integer price;

        @MessageField(name = "q")
        public Integer quality;

        @MessageField(name = "s")
        public Integer sort;

        @MessageField(name = "u_l")
        public Integer useLimit;
    }

    public static class ConfLeagueWar extends MessageBase {
        @MessageField(name = "c")
        public ConfLeagueWarConstant constant;

        @MessageField(name = "soldier_buff")
        public List<ConfLeagueWarSoldierBuff> soldierBuffs = new ArrayList<ConfLeagueWarSoldierBuff>();

        @MessageField(name = "i_l")
        public List<ConfLeagueWarItem> items = new ArrayList<ConfLeagueWarItem>();
    }
}
