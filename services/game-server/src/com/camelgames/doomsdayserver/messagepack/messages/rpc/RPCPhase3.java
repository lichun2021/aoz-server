package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.ArrayList;
import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.batch3p0.RPCBlindBox;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailPvp;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewPopPanelSuitAct;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCAction;

/**
 * AOZ 1.3.885 Phase 3 MessagePack Config, View & RPC DTO Definitions (26 NEW RPC actions).
 *
 * All wire field names verified verbatim against official-apk/extracted/lua/:
 *   1. ExpeditionTrials (14 RPCs: 971401-971414 + 6 Conf tables ets_*):
 *      - 971401 ETrialsQueryRegions          ({}) -> {milestone, regions, total_lc, max_c}
 *      - 971402 ETrialsQueryRegionLevels     ({ty}) -> {auto, fc, qfl, max_sol_c, max_zombie_c, st, ni, rl}
 *      - 971403 ETrialsRegionMilestoneReward ({t}) -> {r, milestone, max_c}
 *      - 971404 ETrialsQueryRank             ({t, ets_ty}) -> {rank: {l_r, r}}
 *      - 971405 ETrialsQueryBattleReportList ({ty}) -> {reports: [{mid, gid, win, time, pbid}]}
 *      - 971406 ETrialsQueryBattleReport     ({mid}) -> {report: ViewMailPvp}
 *      - 971407 ETrialsSetTroops             ({ty, soldiers, f_id}) -> {ty, soldiers, f_id, st}
 *      - 971408 ETrialsFight                 ({gid, auto}) -> {rl, fc, a_k, r, battle, mid, max_c}
 *      - 971409 ETrialsQuickFight            ({gid}) -> {rl, fc, r, max_c}
 *      - 971410 ETrialsQueryShop             ({}) -> {shop_i_c, rt}
 *      - 971411 ETrialsShopBuy               ({gid, c}) -> {c, r}
 *      - 971412 ETrialsQueryTroops           ({ty}) -> {soldiers, f_p, t_p, tech, titan_a_i, titan_b_i}
 *      - 971413 ETrialsQueryBattleData       ({pbid}) -> {data: BattleData}
 *      - 971414 ETrialsQueryRankTop1         ({t}) -> {rank: [ViewUserSimple]}
 *   2. Activity_Unity / MultipleConsume (9 NEW RPCs + unified 89621):
 *      - 89610 MultipleConsumeActivity           ({}) -> {sub}
 *      - 89620 MultipleConsumeMainPanel          ({}) -> {ma_lv, lv, xp, mo_lv, ma_xp, c_mo_c, c_lv_c, r_r_gids, c_gid, c_gid_s, c_gid_c}
 *      - 89622 MultipleConsumeBpUseItem          ({c}) -> {lv, xp, mo_lv, ma_xp, s}
 *      - 89623 MultipleConsumeBpTakeReward       ({}) -> {lvs, s_r}
 *      - 89624 MultipleConsumeBpRank             ({}) -> {ra, u_r, m_r_s, r}
 *      - 89625 MultipleConsumeBpUpdateCrossData  ({view, a_id, g_id}) -> {ok, s, a_id, g_id}
 *      - 89630 MultipleConsumeDropPanel          ({}) -> {d_gid, dr}
 *      - 89640 MultipleConsumeAccumulate         ({o_id}) -> {tm, m, r}
 *      - 730214 TakePopPanelSuitReward           ({}) -> {v, r}
 *   3. 4th/8th Anniversary Annals Reward (1 NEW RPC):
 *      - 61560 ForthAnniversaryAnnalsTakeReward  ({}) -> {s, r}
 *   4. Laba Times Reward (2 NEW RPCs):
 *      - 80032 QueryLabaTimesRewardView          ({act_id}) -> {r, curr_pt, next_pt}
 *      - 80033 GetLabaTimesReward                ({act_id, s_id}) -> {v, stage_r, curr_pt, next_pt}
 */
public class RPCPhase3 {

    // =========================================================================
    // 1. ExpeditionTrials Static Conf DTOs (Configs/ExpeditionTrailsConf.txt)
    // =========================================================================

    public static class ConfETrialsGlobal extends MessageBase {
        @MessageField(name = "army_l")
        public Integer armyLimit;

        @MessageField(name = "zombie_l")
        public Integer zombieLimit;

        @MessageField(name = "clvl")
        public Integer cityLevel;

        @MessageField(name = "cts")
        public Integer challengeTimes;

        @MessageField(name = "warriors")
        public List<Integer> warriors = new ArrayList<Integer>();
    }

    public static class ConfETrialsLevel extends MessageBase {
        @MessageField(name = "id")
        public Integer gid;

        @MessageField(name = "t")
        public Integer type;

        @MessageField(name = "ch")
        public Integer chapter;

        @MessageField(name = "f")
        public Integer floor;

        @MessageField(name = "mid")
        public Integer monsterId;

        @MessageField(name = "battle_p")
        public Integer battlePower;

        @MessageField(name = "quick_p")
        public Integer quickPower;

        @MessageField(name = "ico")
        public Integer icon;

        @MessageField(name = "n")
        public String name;

        @MessageField(name = "tx")
        public String text;

        @MessageField(name = "eff")
        public List<Integer> effects = new ArrayList<Integer>();

        @MessageField(name = "fighter")
        public Integer fighter;

        @MessageField(name = "titan")
        public List<Integer> titans = new ArrayList<Integer>();

        @MessageField(name = "fr")
        public List<Reward> firstReward = new ArrayList<Reward>();

        @MessageField(name = "rr")
        public List<Reward> repeatReward = new ArrayList<Reward>();
    }

    public static class ConfETrialsMonster extends MessageBase {
        @MessageField(name = "id")
        public Integer gid;

        @MessageField(name = "soldiers")
        public List<Integer> soldiers = new ArrayList<Integer>();
    }

    public static class ConfETrialsRegion extends MessageBase {
        @MessageField(name = "t")
        public Integer type;

        @MessageField(name = "clvl")
        public Integer cityLevel;

        @MessageField(name = "fighter")
        public Boolean deployFighter;

        @MessageField(name = "titan")
        public Boolean deployTitan;

        @MessageField(name = "txt")
        public String text;

        @MessageField(name = "unlock_auto")
        public Integer unlockAutoLevelGid;

        @MessageField(name = "w")
        public List<Integer> week = new ArrayList<Integer>();
    }

    public static class ConfETrialsShop extends MessageBase {
        @MessageField(name = "id")
        public Integer id;

        @MessageField(name = "l")
        public Integer limit;

        @MessageField(name = "o")
        public Integer order;

        @MessageField(name = "p")
        public Integer price;

        @MessageField(name = "r")
        public Reward item;
    }

    public static class ConfETrialsTarget extends MessageBase {
        @MessageField(name = "t")
        public Integer target;

        @MessageField(name = "r")
        public List<Reward> rewards = new ArrayList<Reward>();

        @MessageField(name = "sr")
        public List<Reward> showRewards = new ArrayList<Reward>();
    }

    // =========================================================================
    // 2. ExpeditionTrials View DTOs
    // =========================================================================

    public static class ViewETrialsRegionLevel extends MessageBase {
        @MessageField(name = "curr_l")
        public Integer currLevels;

        @MessageField(name = "max_l")
        public Integer maxFirstPassLevel;

        @MessageField(name = "max_c")
        public Integer curPassedLevel;

        @MessageField(name = "total_lc")
        public Integer totalLevel;

        @MessageField(name = "ty")
        public Integer type;
    }

    public static class ViewETrialsRegion extends MessageBase {
        @MessageField(name = "ty")
        public Integer type;

        @MessageField(name = "st")
        public Long startTime;

        @MessageField(name = "et")
        public Long endTime;

        @MessageField(name = "mr")
        public Integer myRank;

        @MessageField(name = "levels")
        public ViewETrialsRegionLevel levels;
    }

    public static class ViewETrialsMilestone extends MessageBase {
        @MessageField(name = "id")
        public Integer id;

        @MessageField(name = "nt")
        public Boolean newTip;

        @MessageField(name = "p")
        public Integer point;

        @MessageField(name = "p2")
        public Integer point2;

        @MessageField(name = "r")
        public List<Reward> rewards = new ArrayList<Reward>();

        @MessageField(name = "s")
        public Integer state; // 0=not reached, 1=claimable, 2=claimed

        @MessageField(name = "s_id")
        public Integer stageId;

        @MessageField(name = "sr")
        public List<Reward> shineRewards = new ArrayList<Reward>();

        @MessageField(name = "stip")
        public Boolean shineTip;

        @MessageField(name = "un")
        public Boolean unlock;
    }

    public static class ViewETrialsRank extends MessageBase {
        @MessageField(name = "l_r")
        public List<ViewUserSimple> rankList = new ArrayList<ViewUserSimple>();

        @MessageField(name = "r")
        public ViewUserSimple myRank;
    }

    public static class ViewETrialsBattleReportItem extends MessageBase {
        @MessageField(name = "mid")
        public Long mailId;

        @MessageField(name = "gid")
        public Integer levelGid;

        @MessageField(name = "win")
        public Boolean win;

        @MessageField(name = "time")
        public Long timeSec;

        @MessageField(name = "pbid")
        public Long playBackId;
    }

    // =========================================================================
    // 3. ExpeditionTrials RPC Request / Response Classes (971401 - 971414)
    // =========================================================================

    @MessageAction(action = RPCAction.eTrialsQueryRegions)
    public static class ETrialsQueryRegionsRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.eTrialsQueryRegions)
    public static class ETrialsQueryRegionsResponse extends ResponseMessage {
        @MessageField(name = "milestone")
        public List<ViewETrialsMilestone> milestone = new ArrayList<ViewETrialsMilestone>();

        @MessageField(name = "regions")
        public List<ViewETrialsRegion> regions = new ArrayList<ViewETrialsRegion>();

        @MessageField(name = "total_lc")
        public Integer totalLevelCount;

        @MessageField(name = "max_c")
        public Integer curPassedCount;
    }

    @MessageAction(action = RPCAction.eTrialsQueryRegionLevels)
    public static class ETrialsQueryRegionLevelsRequest extends RequestMessage {
        @MessageField(name = "ty")
        public Integer type;
    }

    @MessageAction(action = RPCAction.eTrialsQueryRegionLevels)
    public static class ETrialsQueryRegionLevelsResponse extends ResponseMessage {
        @MessageField(name = "auto")
        public Boolean autoFight;

        @MessageField(name = "fc")
        public Integer failedCount;

        @MessageField(name = "qfl")
        public Integer quickFightLevel;

        @MessageField(name = "max_sol_c")
        public Integer maxSoldierCountLimit;

        @MessageField(name = "max_zombie_c")
        public Integer maxZombieCountLimit;

        @MessageField(name = "st")
        public Boolean setTroops;

        @MessageField(name = "ni")
        public Boolean needInit;

        @MessageField(name = "rl")
        public ViewETrialsRegionLevel regionLevel;
    }

    @MessageAction(action = RPCAction.eTrialsRegionMilestoneReward)
    public static class ETrialsRegionMilestoneRewardRequest extends RequestMessage {
        @MessageField(name = "t")
        public Integer target;
    }

    @MessageAction(action = RPCAction.eTrialsRegionMilestoneReward)
    public static class ETrialsRegionMilestoneRewardResponse extends ResponseMessage {
        @MessageField(name = "r")
        public List<Reward> rewards = new ArrayList<Reward>();

        @MessageField(name = "milestone")
        public List<ViewETrialsMilestone> milestone = new ArrayList<ViewETrialsMilestone>();

        @MessageField(name = "max_c")
        public Integer curPassedCount;
    }

    @MessageAction(action = RPCAction.eTrialsQueryRank)
    public static class ETrialsQueryRankRequest extends RequestMessage {
        @MessageField(name = "t")
        public Integer rankScope; // 0=alliance, 1=server, 2=planet

        @MessageField(name = "ets_ty")
        public Integer expeditionTrialsType; // region 1..6
    }

    @MessageAction(action = RPCAction.eTrialsQueryRank)
    public static class ETrialsQueryRankResponse extends ResponseMessage {
        @MessageField(name = "rank")
        public ViewETrialsRank rank;
    }

    @MessageAction(action = RPCAction.eTrialsQueryBattleReportList)
    public static class ETrialsQueryBattleReportListRequest extends RequestMessage {
        @MessageField(name = "ty")
        public Integer type;
    }

    @MessageAction(action = RPCAction.eTrialsQueryBattleReportList)
    public static class ETrialsQueryBattleReportListResponse extends ResponseMessage {
        @MessageField(name = "reports")
        public List<ViewETrialsBattleReportItem> reports = new ArrayList<ViewETrialsBattleReportItem>();
    }

    @MessageAction(action = RPCAction.eTrialsQueryBattleReport)
    public static class ETrialsQueryBattleReportRequest extends RequestMessage {
        @MessageField(name = "mid")
        public Long mailId;
    }

    @MessageAction(action = RPCAction.eTrialsQueryBattleReport)
    public static class ETrialsQueryBattleReportResponse extends ResponseMessage {
        @MessageField(name = "report")
        public ViewMailPvp report;
    }

    @MessageAction(action = RPCAction.eTrialsSetTroops)
    public static class ETrialsSetTroopsRequest extends RequestMessage {
        @MessageField(name = "ty")
        public Integer type;

        @MessageField(name = "soldiers")
        public List<Integer> soldiers;

        @MessageField(name = "f_id")
        public Integer fighterId;
    }

    @MessageAction(action = RPCAction.eTrialsSetTroops)
    public static class ETrialsSetTroopsResponse extends ResponseMessage {
        @MessageField(name = "ty")
        public Integer type;

        @MessageField(name = "soldiers")
        public List<Integer> soldiers = new ArrayList<Integer>();

        @MessageField(name = "f_id")
        public Integer fighterId;

        @MessageField(name = "st")
        public Boolean setTroops;
    }

    @MessageAction(action = RPCAction.eTrialsFight)
    public static class ETrialsFightRequest extends RequestMessage {
        @MessageField(name = "gid")
        public Integer gid;

        @MessageField(name = "auto")
        public Boolean autoFight;
    }

    @MessageAction(action = RPCAction.eTrialsFight)
    public static class ETrialsFightResponse extends ResponseMessage {
        @MessageField(name = "rl")
        public ViewETrialsRegionLevel regionLevel;

        @MessageField(name = "fc")
        public Integer failedCount;

        @MessageField(name = "a_k")
        public Integer attackerWin; // 1=win, 0=lose

        @MessageField(name = "r")
        public List<Reward> rewards = new ArrayList<Reward>();

        @MessageField(name = "battle")
        public BattleData battle;

        @MessageField(name = "mid")
        public Long mailId;

        @MessageField(name = "max_c")
        public Integer totalPassedCount;
    }

    @MessageAction(action = RPCAction.eTrialsQuickFight)
    public static class ETrialsQuickFightRequest extends RequestMessage {
        @MessageField(name = "gid")
        public Integer gid;
    }

    @MessageAction(action = RPCAction.eTrialsQuickFight)
    public static class ETrialsQuickFightResponse extends ResponseMessage {
        @MessageField(name = "rl")
        public ViewETrialsRegionLevel regionLevel;

        @MessageField(name = "fc")
        public Integer failedCount;

        @MessageField(name = "r")
        public List<Reward> rewards = new ArrayList<Reward>();

        @MessageField(name = "max_c")
        public Integer totalPassedCount;
    }

    @MessageAction(action = RPCAction.eTrialsQueryShop)
    public static class ETrialsQueryShopRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.eTrialsQueryShop)
    public static class ETrialsQueryShopResponse extends ResponseMessage {
        @MessageField(name = "shop_i_c")
        public List<Integer> shopItemCounts = new ArrayList<Integer>(); // flat [shopId, boughtCount, ...]

        @MessageField(name = "rt")
        public Long resetTimeSec;
    }

    @MessageAction(action = RPCAction.eTrialsShopBuy)
    public static class ETrialsShopBuyRequest extends RequestMessage {
        @MessageField(name = "gid")
        public Integer shopId;

        @MessageField(name = "c")
        public Integer count;
    }

    @MessageAction(action = RPCAction.eTrialsShopBuy)
    public static class ETrialsShopBuyResponse extends ResponseMessage {
        @MessageField(name = "c")
        public Integer totalBoughtCount;

        @MessageField(name = "r")
        public List<Reward> rewards = new ArrayList<Reward>();
    }

    @MessageAction(action = RPCAction.eTrialsQueryTroops)
    public static class ETrialsQueryTroopsRequest extends RequestMessage {
        @MessageField(name = "ty")
        public Integer type;
    }

    @MessageAction(action = RPCAction.eTrialsQueryTroops)
    public static class ETrialsQueryTroopsResponse extends ResponseMessage {
        @MessageField(name = "soldiers")
        public List<Integer> soldiers = new ArrayList<Integer>();

        @MessageField(name = "f_p")
        public Integer fightPower;

        @MessageField(name = "t_p")
        public List<Integer> titanPowerList = new ArrayList<Integer>();

        @MessageField(name = "tech")
        public List<Integer> tech = new ArrayList<Integer>();

        @MessageField(name = "titan_a_i")
        public List<Integer> titanAdvanceInfo = new ArrayList<Integer>();

        @MessageField(name = "titan_b_i")
        public List<Integer> titanBattleInfo = new ArrayList<Integer>();
    }

    @MessageAction(action = RPCAction.eTrialsQueryBattleData)
    public static class ETrialsQueryBattleDataRequest extends RequestMessage {
        @MessageField(name = "pbid")
        public Long playBackId;
    }

    @MessageAction(action = RPCAction.eTrialsQueryBattleData)
    public static class ETrialsQueryBattleDataResponse extends ResponseMessage {
        @MessageField(name = "data")
        public BattleData data;
    }

    @MessageAction(action = RPCAction.eTrialsQueryRankTop1)
    public static class ETrialsQueryRankTop1Request extends RequestMessage {
        @MessageField(name = "t")
        public Integer rankScope; // 0=alliance, 1=server, 2=planet
    }

    @MessageAction(action = RPCAction.eTrialsQueryRankTop1)
    public static class ETrialsQueryRankTop1Response extends ResponseMessage {
        @MessageField(name = "rank")
        public List<ViewUserSimple> rank = new ArrayList<ViewUserSimple>();
    }

    // =========================================================================
    // 4. Activity_Unity / MultipleConsume DTOs & RPCs (89610..89640, 730214)
    // =========================================================================

    public static class ViewMultipleConsumeSub extends MessageBase {
        @MessageField(name = "jid")
        public Integer jumpId;

        @MessageField(name = "icon")
        public String icon;

        @MessageField(name = "t")
        public Integer type;

        @MessageField(name = "idx")
        public Integer index;
    }

    public static class ViewMultipleConsumeModelConf extends MessageBase {
        @MessageField(name = "lv")
        public Integer level;

        @MessageField(name = "m_lv")
        public Integer modelLevel;

        @MessageField(name = "exp")
        public Integer exp;
    }

    public static class ViewMultipleConsumeLevelConf extends MessageBase {
        @MessageField(name = "lv")
        public Integer level;

        @MessageField(name = "exp")
        public Integer exp;
    }

    public static class ViewMultipleConsumeRankUser extends MessageBase {
        @MessageField(name = "uid")
        public Long userId;

        @MessageField(name = "sid")
        public Integer serverId;

        @MessageField(name = "name")
        public String name;

        @MessageField(name = "i")
        public Long icon;

        @MessageField(name = "i_b")
        public Integer iconBox;

        @MessageField(name = "i_b_l")
        public Integer foreverFrameLevel;

        @MessageField(name = "a_n")
        public String allianceName;

        @MessageField(name = "a_s_n")
        public String allianceShortName;

        @MessageField(name = "c_i")
        public Long customIcon;

        @MessageField(name = "cri")
        public Integer commonRankIndex;

        @MessageField(name = "crs")
        public Long commonRankScore;
    }

    public static class ViewMultipleConsumeRankReward extends MessageBase {
        @MessageField(name = "b_i")
        public Integer beginIndex;

        @MessageField(name = "e_i")
        public Integer endIndex;

        @MessageField(name = "r")
        public List<Reward> rewards = new ArrayList<Reward>();
    }

    public static class ViewMultipleConsumeDropItem extends MessageBase {
        @MessageField(name = "d_p")
        public Integer fallPath; // 1001..1004

        @MessageField(name = "c_d_c")
        public Integer curDropCount;

        @MessageField(name = "m_d_c")
        public Integer maxDropCount; // -1 unlimited, >0 cap

        @MessageField(name = "j_id")
        public Integer jumpId;

        @MessageField(name = "t")
        public String title;

        @MessageField(name = "d")
        public String description;
    }

    public static class ViewMultipleConsumeAccRule extends MessageBase {
        @MessageField(name = "o")
        public Integer orderId;

        @MessageField(name = "t")
        public Integer targetMojo;

        @MessageField(name = "s")
        public Integer status; // 0=unfinished, 1=claimable, 2=claimed

        @MessageField(name = "r")
        public List<Reward> rewards = new ArrayList<Reward>();
    }

    @MessageAction(action = RPCAction.multipleConsumeActivity)
    public static class MultipleConsumeActivityRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.multipleConsumeActivity)
    public static class MultipleConsumeActivityResponse extends ResponseMessage {
        @MessageField(name = "sub")
        public List<ViewMultipleConsumeSub> sub = new ArrayList<ViewMultipleConsumeSub>();
    }

    @MessageAction(action = RPCAction.multipleConsumeMainPanel)
    public static class MultipleConsumeMainPanelRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.multipleConsumeMainPanel)
    public static class MultipleConsumeMainPanelResponse extends ResponseMessage {
        @MessageField(name = "ma_lv")
        public Integer maxLevel;

        @MessageField(name = "lv")
        public Integer curLevel;

        @MessageField(name = "xp")
        public Integer curXp;

        @MessageField(name = "mo_lv")
        public Integer modelLevel;

        @MessageField(name = "ma_xp")
        public Integer maxXp;

        @MessageField(name = "c_mo_c")
        public List<ViewMultipleConsumeModelConf> modelConfs = new ArrayList<ViewMultipleConsumeModelConf>();

        @MessageField(name = "c_lv_c")
        public List<ViewMultipleConsumeLevelConf> levelConfs = new ArrayList<ViewMultipleConsumeLevelConf>();

        @MessageField(name = "r_r_gids")
        public List<Integer> rankRewardGids = new ArrayList<Integer>();

        @MessageField(name = "c_gid")
        public Integer cultivateItemGid;

        @MessageField(name = "c_gid_s")
        public Integer cultivateItemScore;

        @MessageField(name = "c_gid_c")
        public List<RPCBlindBox.ViewMultipleConsumeJump> jumpActivityData = new ArrayList<RPCBlindBox.ViewMultipleConsumeJump>();
    }

    @MessageAction(action = RPCAction.multipleConsumeBpUseItem)
    public static class MultipleConsumeBpUseItemRequest extends RequestMessage {
        @MessageField(name = "c")
        public Integer count;
    }

    @MessageAction(action = RPCAction.multipleConsumeBpUseItem)
    public static class MultipleConsumeBpUseItemResponse extends ResponseMessage {
        @MessageField(name = "lv")
        public Integer curLevel;

        @MessageField(name = "xp")
        public Integer curXp;

        @MessageField(name = "mo_lv")
        public Integer modelLevel;

        @MessageField(name = "ma_xp")
        public Integer maxXp;

        @MessageField(name = "s")
        public Long rankScore;
    }

    @MessageAction(action = RPCAction.multipleConsumeBpTakeReward)
    public static class MultipleConsumeBpTakeRewardRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.multipleConsumeBpTakeReward)
    public static class MultipleConsumeBpTakeRewardResponse extends ResponseMessage {
        @MessageField(name = "lvs")
        public List<RPCBlindBox.ViewMultipleConsumeBpLevel> levels = new ArrayList<RPCBlindBox.ViewMultipleConsumeBpLevel>();

        @MessageField(name = "s_r")
        public List<Reward> rewards = new ArrayList<Reward>();
    }

    @MessageAction(action = RPCAction.multipleConsumeBpRank)
    public static class MultipleConsumeBpRankRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.multipleConsumeBpRank)
    public static class MultipleConsumeBpRankResponse extends ResponseMessage {
        @MessageField(name = "ra")
        public List<ViewMultipleConsumeRankUser> rankList = new ArrayList<ViewMultipleConsumeRankUser>();

        @MessageField(name = "u_r")
        public ViewMultipleConsumeRankUser myRank;

        @MessageField(name = "m_r_s")
        public Integer minRankScore;

        @MessageField(name = "r")
        public List<ViewMultipleConsumeRankReward> rankRewards = new ArrayList<ViewMultipleConsumeRankReward>();
    }

    @MessageAction(action = RPCAction.multipleConsumeBpUpdateCrossData)
    public static class MultipleConsumeBpUpdateCrossDataRequest extends RequestMessage {
        @MessageField(name = "view")
        public ViewMultipleConsumeRankUser view;

        @MessageField(name = "a_id")
        public Long activityId;

        @MessageField(name = "g_id")
        public Integer groupId;
    }

    @MessageAction(action = RPCAction.multipleConsumeBpUpdateCrossData)
    public static class MultipleConsumeBpUpdateCrossDataResponse extends ResponseMessage {
        @MessageField(name = "ok")
        public Boolean ok;

        @MessageField(name = "s")
        public Long rankScore;

        @MessageField(name = "a_id")
        public Long activityId;

        @MessageField(name = "g_id")
        public Integer groupId;
    }

    @MessageAction(action = RPCAction.multipleConsumeDropPanel)
    public static class MultipleConsumeDropPanelRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.multipleConsumeDropPanel)
    public static class MultipleConsumeDropPanelResponse extends ResponseMessage {
        @MessageField(name = "d_gid")
        public Integer dropItemGid;

        @MessageField(name = "dr")
        public List<ViewMultipleConsumeDropItem> drops = new ArrayList<ViewMultipleConsumeDropItem>();
    }

    @MessageAction(action = RPCAction.multipleConsumeAccumulate)
    public static class MultipleConsumeAccumulateRequest extends RequestMessage {
        @MessageField(name = "o_id")
        public Integer orderId;
    }

    @MessageAction(action = RPCAction.multipleConsumeAccumulate)
    public static class MultipleConsumeAccumulateResponse extends ResponseMessage {
        @MessageField(name = "tm")
        public Integer totalMojo;

        @MessageField(name = "m")
        public List<ViewMultipleConsumeAccRule> rules = new ArrayList<ViewMultipleConsumeAccRule>();

        @MessageField(name = "r")
        public List<Reward> claimedRewards = new ArrayList<Reward>();
    }

    @MessageAction(action = RPCAction.takePopPanelSuitReward)
    public static class TakePopPanelSuitRewardRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.takePopPanelSuitReward)
    public static class TakePopPanelSuitRewardResponse extends ResponseMessage {
        @MessageField(name = "v")
        public ViewPopPanelSuitAct view;

        @MessageField(name = "r")
        public List<Reward> rewards = new ArrayList<Reward>();
    }

    // =========================================================================
    // 5. 4th/8th Anniversary Annals Take Reward (61560)
    // =========================================================================

    @MessageAction(action = RPCAction.forthAnniversaryAnnalsTakeReward)
    public static class ForthAnniversaryAnnalsTakeRewardRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.forthAnniversaryAnnalsTakeReward)
    public static class ForthAnniversaryAnnalsTakeRewardResponse extends ResponseMessage {
        @MessageField(name = "s")
        public Integer state; // 1 = claimed

        @MessageField(name = "r")
        public List<Reward> rewards = new ArrayList<Reward>();
    }

    // =========================================================================
    // 6. Laba Times Reward View & Claim (80032 / 80033)
    // =========================================================================

    public static class ViewLabaTimesStage extends MessageBase {
        @MessageField(name = "s_id")
        public Integer stageId; // required play times (0=free, 5, 15, 30, 50, 100)

        @MessageField(name = "s")
        public Integer state; // 0=not reached, 1=claimable, 2=claimed

        @MessageField(name = "nt")
        public Boolean newTip;

        @MessageField(name = "r")
        public List<Reward> rewards = new ArrayList<Reward>();
    }

    @MessageAction(action = RPCAction.queryLabaTimesRewardView)
    public static class QueryLabaTimesRewardViewRequest extends RequestMessage {
        @MessageField(name = "act_id")
        public Long activityId;
    }

    @MessageAction(action = RPCAction.queryLabaTimesRewardView)
    public static class QueryLabaTimesRewardViewResponse extends ResponseMessage {
        @MessageField(name = "r")
        public List<ViewLabaTimesStage> stages = new ArrayList<ViewLabaTimesStage>();

        @MessageField(name = "curr_pt")
        public Integer curPlayTimes;

        @MessageField(name = "next_pt")
        public Integer nextStageTimes;
    }

    @MessageAction(action = RPCAction.getLabaTimesReward)
    public static class GetLabaTimesRewardRequest extends RequestMessage {
        @MessageField(name = "act_id")
        public Long activityId;

        @MessageField(name = "s_id")
        public Integer stageId;
    }

    @MessageAction(action = RPCAction.getLabaTimesReward)
    public static class GetLabaTimesRewardResponse extends ResponseMessage {
        @MessageField(name = "v")
        public ViewLabaTimesStage claimedStage;

        @MessageField(name = "stage_r")
        public List<ViewLabaTimesStage> stageList = new ArrayList<ViewLabaTimesStage>();

        @MessageField(name = "curr_pt")
        public Integer curPlayTimes;

        @MessageField(name = "next_pt")
        public Integer nextStageTimes;
    }
}
