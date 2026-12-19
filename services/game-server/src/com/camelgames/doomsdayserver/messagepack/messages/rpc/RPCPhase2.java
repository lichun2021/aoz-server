package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.ArrayList;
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
 * AOZ 1.3.885 Phase 2 MessagePack RPC & View DTO Definitions (17 new RPC actions).
 *
 * All wire field names verified verbatim against official-apk/extracted/lua/:
 *   1. FreeShield:
 *      - 10055 UseFreeShield              ({}) -> {u_f_s, c, m_c, n_r_t, expire_t}
 *      - 10056 QueryUserFreeShield        ({}) -> {u_f_s, c, m_c, n_r_t}
 *   2. WeekCardFreeReward:
 *      - 10091 GetWeekCardFreeReward      ({}) -> {r, wc_f_r}
 *   3. AutoJoinRally:
 *      - 20046 AutoJoinRallyOperate       ({o, ab_ua, ab_j, ab_s, ab_f, ab_l, r_ua, r_j, r_s, r_f}) -> {i_o, et, vai_ab, vai_r}
 *      - 20047 AutoJoinRallyInfo          ({}) -> {i_o, et, vai_ab, vai_r}
 *   4. AllianceContribute:
 *      - 30073 GetAllianceContributes          ({type, y, m}) -> {con_s}
 *      - 30074 GetAllianceContributeUsers      ({con_id})     -> {members, rank, score, count}
 *      - 30075 GetAllianceContributeTypeCounts ({y, m})       -> {con_t_c}
 *   5. AllianceBountyPopPanel:
 *      - 892125 AllianceBountyPopPanel    ({}) -> {s_n_r, s_s_r, e_t}
 *   6. ValleyUserBattleItem:
 *      - 910046 ValleyUserBattleItem      ({item_id, war_id}) -> {c_soldiers, r_c, t_r, power}
 *   7. SetParamount:
 *      - 91023 SetParamount               ({server_id, uid})  -> {pi}
 *   8. QuerySkillItemLog:
 *      - 900005 QuerySkillItemLog         ({}) -> {i_logs, s_logs}
 *   9. GiftPackMilestoneRewards:
 *      - 971420 GiftPackMilestoneRewards  ({tid}) -> {r, giftp_m, giftp_r}
 *  10. CatchFishStar:
 *      - 61527 CatchFishStarAchReward     ({star}) -> {ach_r, r}
 *      - 61528 CatchFishStarReward        ({fid})  -> {r, c}
 *  11. Mail ForceSync / ConfirmDelete:
 *      - 10090 SyncForceMail              ({server_id, mails}) -> {server_id, mails}
 *      - 50006 ConfirmDeleteMails         ({mails}) -> {mails}
 */
public class RPCPhase2 {

    // ==================== Shared View / Config DTOs ====================

    /**
     * Parsed by official Lua:
     *   - data/miscdata.txt: mp.u_f_s -> self.freeShield
     *   - ui/building/fullpanel_citybuffprop.txt: c, m_c, n_r_t
     */
    public static class ViewFreeShield extends MessageBase {
        @MessageField(name = "c")
        public Integer count;

        @MessageField(name = "m_c")
        public Integer maxCount;

        @MessageField(name = "n_r_t")
        public Integer nextRecoverTime;
    }

    /**
     * Parsed by official Lua:
     *   - ui/alliance/dd_mb_autorally.txt ViewAutoRallyInfo:FromMp(mp)
     */
    public static class ViewAutoRallyInfo extends MessageBase {
        @MessageField(name = "j")
        public Boolean isJoin;

        @MessageField(name = "lc")
        public Integer leftCount;

        @MessageField(name = "mc")
        public Integer maxCount;

        @MessageField(name = "s")
        public String soldierMap;

        @MessageField(name = "l")
        public Integer bossLevel;

        @MessageField(name = "q")
        public Integer queue;

        @MessageField(name = "fid")
        public Integer fighterId;

        @MessageField(name = "ua")
        public Boolean useAuto;
    }

    /**
     * Parsed by official Lua:
     *   - ui/activity/crossserver/paramount_data.txt FromMp({p_i = response.pi})
     */
    public static class ViewParamountInfo extends MessageBase {
        @MessageField(name = "p")
        public ViewUserSimple user;

        @MessageField(name = "st")
        public Long startTimeMs;

        @MessageField(name = "ft")
        public Long endTimeMs;

        @MessageField(name = "sst")
        public Long skillStartTimeMs;

        @MessageField(name = "sent")
        public Long skillEndTimeMs;

        @MessageField(name = "scdt")
        public Long skillCdEndTimeMs;
    }

    /**
     * Parsed by official Lua:
     *   - fishingsystem/fs_global.txt CreateCollectRewardData(rawData)
     */
    public static class ViewFishStarAch extends MessageBase {
        @MessageField(name = "s_id")
        public Integer starId;

        @MessageField(name = "s")
        public Integer status; // 0=未完成, 1=可领取, 2=已领取

        @MessageField(name = "r")
        public List<Reward> rewards = new ArrayList<Reward>();
    }

    /**
     * Parsed by official Lua:
     *   - configs/packagemsconfigs.txt: {id = v.id, rewards = ConvertToRewardList(v.r), target = v.t}
     */
    public static class ConfPackageMilestone extends MessageBase {
        @MessageField(name = "id")
        public Integer id;

        @MessageField(name = "t")
        public Integer target;

        @MessageField(name = "r")
        public List<Reward> rewards = new ArrayList<Reward>();
    }

    // ==================== 1. FreeShield (10055 / 10056) ====================

    @MessageAction(action = RPCAction.useFreeShield)
    public static class UseFreeShieldRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.useFreeShield)
    public static class UseFreeShieldResponse extends ResponseMessage {
        @MessageField(name = "u_f_s")
        public ViewFreeShield freeShield;

        @MessageField(name = "c")
        public Integer count;

        @MessageField(name = "m_c")
        public Integer maxCount;

        @MessageField(name = "n_r_t")
        public Integer nextRecoverTime;

        @MessageField(name = "expire_t")
        public Long expireTimeMs;
    }

    @MessageAction(action = RPCAction.queryUserFreeShield)
    public static class QueryUserFreeShieldRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.queryUserFreeShield)
    public static class QueryUserFreeShieldResponse extends ResponseMessage {
        @MessageField(name = "u_f_s")
        public ViewFreeShield freeShield;

        @MessageField(name = "c")
        public Integer count;

        @MessageField(name = "m_c")
        public Integer maxCount;

        @MessageField(name = "n_r_t")
        public Integer nextRecoverTime;
    }

    // ==================== 2. WeekCardFreeReward (10091) ====================

    @MessageAction(action = RPCAction.getWeekCardFreeReward)
    public static class GetWeekCardFreeRewardRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.getWeekCardFreeReward)
    public static class GetWeekCardFreeRewardResponse extends ResponseMessage {
        @MessageField(name = "r")
        public List<Reward> rewards = new ArrayList<Reward>();

        @MessageField(name = "wc_f_r")
        public Boolean canClaim;
    }

    // ==================== 3. AutoJoinRally (20046 / 20047) ====================

    @MessageAction(action = RPCAction.autoJoinRallyOperate)
    public static class AutoJoinRallyOperateRequest extends RequestMessage {
        @MessageField(name = "o")
        public Integer operate; // 0=save, 1=open, 2=close

        @MessageField(name = "ab_ua")
        public Boolean artifactBossUseAuto;

        @MessageField(name = "ab_j")
        public Boolean artifactBossJoin;

        @MessageField(name = "ab_s")
        public String artifactBossSoldiers;

        @MessageField(name = "ab_f")
        public Integer artifactBossFighterId;

        @MessageField(name = "ab_l")
        public Integer artifactBossLevel;

        @MessageField(name = "r_ua")
        public Boolean ruinsUseAuto;

        @MessageField(name = "r_j")
        public Boolean ruinsJoin;

        @MessageField(name = "r_s")
        public String ruinsSoldiers;

        @MessageField(name = "r_f")
        public Integer ruinsFighterId;
    }

    @MessageAction(action = RPCAction.autoJoinRallyOperate)
    public static class AutoJoinRallyOperateResponse extends ResponseMessage {
        @MessageField(name = "i_o")
        public Boolean isOpen;

        @MessageField(name = "et")
        public Long endTimeSec;

        @MessageField(name = "vai_ab")
        public ViewAutoRallyInfo artifactBoss;

        @MessageField(name = "vai_r")
        public ViewAutoRallyInfo ruins;
    }

    @MessageAction(action = RPCAction.autoJoinRallyInfo)
    public static class AutoJoinRallyInfoRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.autoJoinRallyInfo)
    public static class AutoJoinRallyInfoResponse extends ResponseMessage {
        @MessageField(name = "i_o")
        public Boolean isOpen;

        @MessageField(name = "et")
        public Long endTimeSec;

        @MessageField(name = "vai_ab")
        public ViewAutoRallyInfo artifactBoss;

        @MessageField(name = "vai_r")
        public ViewAutoRallyInfo ruins;
    }

    // ==================== 4. AllianceContribute (30073 / 30074 / 30075) ====================

    @MessageAction(action = RPCAction.getAllianceContributes)
    public static class GetAllianceContributesRequest extends RequestMessage {
        @MessageField(name = "type")
        public Integer type;

        @MessageField(name = "y")
        public Integer year;

        @MessageField(name = "m")
        public Integer month;
    }

    @MessageAction(action = RPCAction.getAllianceContributes)
    public static class GetAllianceContributesResponse extends ResponseMessage {
        @MessageField(name = "con_s")
        public List<Long> contributes = new ArrayList<Long>(); // flat pairs: [conId, timeMs, ...]
    }

    @MessageAction(action = RPCAction.getAllianceContributeUsers)
    public static class GetAllianceContributeUsersRequest extends RequestMessage {
        @MessageField(name = "con_id")
        public Long contributeId;
    }

    @MessageAction(action = RPCAction.getAllianceContributeUsers)
    public static class GetAllianceContributeUsersResponse extends ResponseMessage {
        @MessageField(name = "members")
        public List<ViewUserSimple> members = new ArrayList<ViewUserSimple>();

        @MessageField(name = "rank")
        public Integer rank;

        @MessageField(name = "score")
        public Long score;

        @MessageField(name = "count")
        public Integer count;
    }

    @MessageAction(action = RPCAction.getAllianceContributeTypeCounts)
    public static class GetAllianceContributeTypeCountsRequest extends RequestMessage {
        @MessageField(name = "y")
        public Integer year;

        @MessageField(name = "m")
        public Integer month;
    }

    @MessageAction(action = RPCAction.getAllianceContributeTypeCounts)
    public static class GetAllianceContributeTypeCountsResponse extends ResponseMessage {
        @MessageField(name = "con_t_c")
        public List<Integer> typeCounts = new ArrayList<Integer>(); // length 9 (types 1..9)
    }

    // ==================== 5. AllianceBountyPopPanel (892125) ====================

    @MessageAction(action = RPCAction.allianceBountyPopPanel)
    public static class AllianceBountyPopPanelRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.allianceBountyPopPanel)
    public static class AllianceBountyPopPanelResponse extends ResponseMessage {
        @MessageField(name = "s_n_r")
        public List<Reward> normalRewards = new ArrayList<Reward>();

        @MessageField(name = "s_s_r")
        public List<Reward> specialRewards = new ArrayList<Reward>();

        @MessageField(name = "e_t")
        public Long endTimeSec;
    }

    // ==================== 6. ValleyUserBattleItem (910046) ====================

    @MessageAction(action = RPCAction.valleyUserBattleItem)
    public static class ValleyUserBattleItemRequest extends RequestMessage {
        @MessageField(name = "item_id")
        public Integer itemId;

        @MessageField(name = "war_id")
        public Long warId;
    }

    @MessageAction(action = RPCAction.valleyUserBattleItem)
    public static class ValleyUserBattleItemResponse extends ResponseMessage {
        @MessageField(name = "c_soldiers")
        public List<Integer> curSoldiers = new ArrayList<Integer>();

        @MessageField(name = "r_c")
        public Integer reviveCount;

        @MessageField(name = "t_r")
        public Boolean tempRevived;

        @MessageField(name = "power")
        public Long power;
    }

    // ==================== 7. SetParamount (91023) ====================

    @MessageAction(action = RPCAction.setParamount)
    public static class SetParamountRequest extends RequestMessage {
        @MessageField(name = "server_id")
        public Integer serverId;

        @MessageField(name = "uid")
        public Long userId;
    }

    @MessageAction(action = RPCAction.setParamount)
    public static class SetParamountResponse extends ResponseMessage {
        @MessageField(name = "pi")
        public ViewParamountInfo paramountInfo;
    }

    // ==================== 8. QuerySkillItemLog (900005) ====================

    @MessageAction(action = RPCAction.querySkillItemLog)
    public static class QuerySkillItemLogRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.querySkillItemLog)
    public static class QuerySkillItemLogResponse extends ResponseMessage {
        @MessageField(name = "i_logs")
        public List<Long> itemLogs = new ArrayList<Long>(); // flat triples [gid, level, timeMs]

        @MessageField(name = "s_logs")
        public List<Long> skillLogs = new ArrayList<Long>(); // flat triples [gid, level, timeMs]
    }

    // ==================== 9. GiftPackMilestoneRewards (971420) ====================

    @MessageAction(action = RPCAction.giftPackMilestoneRewards)
    public static class GiftPackMilestoneRewardsRequest extends RequestMessage {
        @MessageField(name = "tid")
        public Integer targetId;
    }

    @MessageAction(action = RPCAction.giftPackMilestoneRewards)
    public static class GiftPackMilestoneRewardsResponse extends ResponseMessage {
        @MessageField(name = "r")
        public List<Reward> rewards = new ArrayList<Reward>();

        @MessageField(name = "giftp_m")
        public Integer score;

        @MessageField(name = "giftp_r")
        public List<Integer> claimedIds = new ArrayList<Integer>();
    }

    // ==================== 10. CatchFishStar (61527 / 61528) ====================

    @MessageAction(action = RPCAction.catchFishStarAchReward)
    public static class CatchFishStarAchRewardRequest extends RequestMessage {
        @MessageField(name = "star")
        public Integer star;
    }

    @MessageAction(action = RPCAction.catchFishStarAchReward)
    public static class CatchFishStarAchRewardResponse extends ResponseMessage {
        @MessageField(name = "ach_r")
        public List<ViewFishStarAch> achRewards = new ArrayList<ViewFishStarAch>();

        @MessageField(name = "r")
        public List<Reward> rewards = new ArrayList<Reward>();
    }

    @MessageAction(action = RPCAction.catchFishStarReward)
    public static class CatchFishStarRewardRequest extends RequestMessage {
        @MessageField(name = "fid")
        public Integer fishId;
    }

    @MessageAction(action = RPCAction.catchFishStarReward)
    public static class CatchFishStarRewardResponse extends ResponseMessage {
        @MessageField(name = "r")
        public List<Reward> rewards = new ArrayList<Reward>();

        @MessageField(name = "c")
        public Integer starCount;
    }

    // ==================== 11. Mail ForceSync (10090) & ConfirmDelete (50006) ====================

    @MessageAction(action = RPCAction.syncForceMail)
    public static class SyncForceMailRequest extends RequestMessage {
        @MessageField(name = "server_id")
        public Integer serverId;

        @MessageField(name = "mails")
        public List<Long> mails;
    }

    @MessageAction(action = RPCAction.syncForceMail)
    public static class SyncForceMailResponse extends ResponseMessage {
        @MessageField(name = "server_id")
        public Integer serverId;

        @MessageField(name = "mails")
        public List<Long> mails = new ArrayList<Long>();
    }

    @MessageAction(action = RPCAction.confirmDeleteMails)
    public static class ConfirmDeleteMailsRequest extends RequestMessage {
        @MessageField(name = "mails")
        public List<Long> mails;
    }

    @MessageAction(action = RPCAction.confirmDeleteMails)
    public static class ConfirmDeleteMailsResponse extends ResponseMessage {
        @MessageField(name = "mails")
        public List<Long> mails = new ArrayList<Long>();
    }
}
