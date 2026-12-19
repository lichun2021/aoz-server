package com.camelgames.doomsdayserver.rpc.impl;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.gameplay13885.Phase2SocialAndCityService;
import com.camelgames.doomsdayserver.gameplay13885.Phase2SocialAndCityService.AllianceContributeUsersResult;
import com.camelgames.doomsdayserver.gameplay13885.Phase2SocialAndCityService.AutoRallyState;
import com.camelgames.doomsdayserver.gameplay13885.Phase2SocialAndCityService.BountyPopResult;
import com.camelgames.doomsdayserver.gameplay13885.Phase2SocialAndCityService.FishStarAchResult;
import com.camelgames.doomsdayserver.gameplay13885.Phase2SocialAndCityService.FishStarRewardResult;
import com.camelgames.doomsdayserver.gameplay13885.Phase2SocialAndCityService.GiftPackMilestoneResult;
import com.camelgames.doomsdayserver.gameplay13885.Phase2SocialAndCityService.SetParamountResult;
import com.camelgames.doomsdayserver.gameplay13885.Phase2SocialAndCityService.SkillItemLogResult;
import com.camelgames.doomsdayserver.gameplay13885.Phase2SocialAndCityService.UseFreeShieldResult;
import com.camelgames.doomsdayserver.gameplay13885.Phase2SocialAndCityService.ValleyBattleItemResult;
import com.camelgames.doomsdayserver.gameplay13885.Phase2SocialAndCityService.WeekCardFreeRewardResult;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPhase2;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPhase2.ViewFreeShield;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;

/**
 * AOZ 1.3.885 Phase 2 Official RPC Handler (17 NEW actions — ZERO duplicate registrations).
 *
 * Auto-discovered by RequestProcessor (handlerPackages = com.camelgames.doomsdayserver.rpc.impl).
 *
 * Registered @RPCMethodAnnotation actions:
 *   1. FreeShield:
 *      - 10055 UseFreeShield              (RPCAction.useFreeShield)
 *      - 10056 QueryUserFreeShield        (RPCAction.queryUserFreeShield)
 *   2. WeekCardFreeReward:
 *      - 10091 GetWeekCardFreeReward      (RPCAction.getWeekCardFreeReward)
 *   3. AutoJoinRally:
 *      - 20046 AutoJoinRallyOperate       (RPCAction.autoJoinRallyOperate)
 *      - 20047 AutoJoinRallyInfo          (RPCAction.autoJoinRallyInfo)
 *   4. AllianceContribute:
 *      - 30073 GetAllianceContributes          (RPCAction.getAllianceContributes)
 *      - 30074 GetAllianceContributeUsers      (RPCAction.getAllianceContributeUsers)
 *      - 30075 GetAllianceContributeTypeCounts (RPCAction.getAllianceContributeTypeCounts)
 *   5. AllianceBountyPopPanel:
 *      - 892125 AllianceBountyPopPanel    (RPCAction.allianceBountyPopPanel)
 *   6. ValleyUserBattleItem:
 *      - 910046 ValleyUserBattleItem      (RPCAction.valleyUserBattleItem)
 *   7. SetParamount:
 *      - 91023 SetParamount               (RPCAction.setParamount)
 *   8. QuerySkillItemLog:
 *      - 900005 QuerySkillItemLog         (RPCAction.querySkillItemLog)
 *   9. GiftPackMilestoneRewards:
 *      - 971420 GiftPackMilestoneRewards  (RPCAction.giftPackMilestoneRewards)
 *  10. CatchFishStar:
 *      - 61527 CatchFishStarAchReward     (RPCAction.catchFishStarAchReward)
 *      - 61528 CatchFishStarReward        (RPCAction.catchFishStarReward)
 *  11. Mail ForceSync / ConfirmDelete:
 *      - 10090 SyncForceMail              (RPCAction.syncForceMail)
 *      - 50006 ConfirmDeleteMails         (RPCAction.confirmDeleteMails)
 *
 * Already implemented in existing handlers (NOT duplicated):
 *   - 820089/820090/820092 -> ExpeditionWarHandler
 *   - 920020/892504/892505 -> ActivityHandler
 *   - 100055               -> UserGmMessageHandler
 *   - 930142/930153/930156 -> SurvivalWarHandler
 *   - 971153               -> Batch6Wave51Handler
 *   - 930330               -> Batch4ShopHandler
 */
@RPCAnnotation
public class Phase2SocialAndCityHandler {

    // ==================== 1. FreeShield (10055 / 10056) ====================

    @RPCMethodAnnotation
    public RPCPhase2.UseFreeShieldResponse useFreeShield(
            RequestContext context, RPCPhase2.UseFreeShieldRequest request) {
        UserInfo user = context.getUser();
        UseFreeShieldResult res = Phase2SocialAndCityService.instance.useFreeShield(user);
        Assertion.isTrue(res.ok, res.errorType, res.message);
        RPCPhase2.UseFreeShieldResponse resp = new RPCPhase2.UseFreeShieldResponse();
        resp.freeShield = res.freeShield;
        resp.count = res.freeShield.count;
        resp.maxCount = res.freeShield.maxCount;
        resp.nextRecoverTime = res.freeShield.nextRecoverTime;
        resp.expireTimeMs = Long.valueOf(res.expireTimeMs);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCPhase2.QueryUserFreeShieldResponse queryUserFreeShield(
            RequestContext context, RPCPhase2.QueryUserFreeShieldRequest request) {
        UserInfo user = context.getUser();
        ViewFreeShield view = Phase2SocialAndCityService.instance.queryUserFreeShield(user);
        RPCPhase2.QueryUserFreeShieldResponse resp = new RPCPhase2.QueryUserFreeShieldResponse();
        resp.freeShield = view;
        resp.count = view.count;
        resp.maxCount = view.maxCount;
        resp.nextRecoverTime = view.nextRecoverTime;
        return resp;
    }

    // ==================== 2. WeekCardFreeReward (10091) ====================

    @RPCMethodAnnotation
    public RPCPhase2.GetWeekCardFreeRewardResponse getWeekCardFreeReward(
            RequestContext context, RPCPhase2.GetWeekCardFreeRewardRequest request) {
        UserInfo user = context.getUser();
        WeekCardFreeRewardResult res = Phase2SocialAndCityService.instance.claimWeekCardFreeReward(user);
        Assertion.isTrue(res.ok, res.errorType, res.message);
        RPCPhase2.GetWeekCardFreeRewardResponse resp = new RPCPhase2.GetWeekCardFreeRewardResponse();
        resp.rewards = res.rewards;
        resp.canClaim = Boolean.FALSE;
        return resp;
    }

    // ==================== 3. AutoJoinRally (20046 / 20047) ====================

    @RPCMethodAnnotation
    public RPCPhase2.AutoJoinRallyOperateResponse autoJoinRallyOperate(
            RequestContext context, RPCPhase2.AutoJoinRallyOperateRequest request) {
        UserInfo user = context.getUser();
        AutoRallyState s = Phase2SocialAndCityService.instance.operateAutoJoinRally(user, request);
        RPCPhase2.AutoJoinRallyOperateResponse resp = new RPCPhase2.AutoJoinRallyOperateResponse();
        resp.isOpen = Boolean.valueOf(s.isOpen);
        resp.endTimeSec = Long.valueOf(s.endTimeSec);
        resp.artifactBoss = Phase2SocialAndCityService.instance.toArtifactBossView(s);
        resp.ruins = Phase2SocialAndCityService.instance.toRuinsView(s);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCPhase2.AutoJoinRallyInfoResponse autoJoinRallyInfo(
            RequestContext context, RPCPhase2.AutoJoinRallyInfoRequest request) {
        UserInfo user = context.getUser();
        AutoRallyState s = Phase2SocialAndCityService.instance.getAutoJoinRallyState(user.getId());
        RPCPhase2.AutoJoinRallyInfoResponse resp = new RPCPhase2.AutoJoinRallyInfoResponse();
        resp.isOpen = Boolean.valueOf(s.isOpen);
        resp.endTimeSec = Long.valueOf(s.endTimeSec);
        resp.artifactBoss = Phase2SocialAndCityService.instance.toArtifactBossView(s);
        resp.ruins = Phase2SocialAndCityService.instance.toRuinsView(s);
        return resp;
    }

    // ==================== 4. AllianceContribute (30073 / 30074 / 30075) ====================

    @RPCMethodAnnotation
    public RPCPhase2.GetAllianceContributesResponse getAllianceContributes(
            RequestContext context, RPCPhase2.GetAllianceContributesRequest request) {
        UserInfo user = context.getUser();
        int type = (request != null && request.type != null) ? request.type.intValue() : 1;
        int year = (request != null && request.year != null) ? request.year.intValue() : 0;
        int month = (request != null && request.month != null) ? request.month.intValue() : 0;
        RPCPhase2.GetAllianceContributesResponse resp = new RPCPhase2.GetAllianceContributesResponse();
        resp.contributes = Phase2SocialAndCityService.instance.getAllianceContributes(user, type, year, month);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCPhase2.GetAllianceContributeUsersResponse getAllianceContributeUsers(
            RequestContext context, RPCPhase2.GetAllianceContributeUsersRequest request) {
        UserInfo user = context.getUser();
        long conId = (request != null && request.contributeId != null) ? request.contributeId.longValue() : 0L;
        AllianceContributeUsersResult res = Phase2SocialAndCityService.instance.getAllianceContributeUsers(user, conId);
        RPCPhase2.GetAllianceContributeUsersResponse resp = new RPCPhase2.GetAllianceContributeUsersResponse();
        resp.members = res.members;
        resp.rank = Integer.valueOf(res.rank);
        resp.score = Long.valueOf(res.score);
        resp.count = Integer.valueOf(res.count);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCPhase2.GetAllianceContributeTypeCountsResponse getAllianceContributeTypeCounts(
            RequestContext context, RPCPhase2.GetAllianceContributeTypeCountsRequest request) {
        UserInfo user = context.getUser();
        int year = (request != null && request.year != null) ? request.year.intValue() : 0;
        int month = (request != null && request.month != null) ? request.month.intValue() : 0;
        RPCPhase2.GetAllianceContributeTypeCountsResponse resp = new RPCPhase2.GetAllianceContributeTypeCountsResponse();
        resp.typeCounts = Phase2SocialAndCityService.instance.getAllianceContributeTypeCounts(user, year, month);
        return resp;
    }

    // ==================== 5. AllianceBountyPopPanel (892125) ====================

    @RPCMethodAnnotation
    public RPCPhase2.AllianceBountyPopPanelResponse allianceBountyPopPanel(
            RequestContext context, RPCPhase2.AllianceBountyPopPanelRequest request) {
        UserInfo user = context.getUser();
        BountyPopResult res = Phase2SocialAndCityService.instance.allianceBountyPopPanel(user);
        RPCPhase2.AllianceBountyPopPanelResponse resp = new RPCPhase2.AllianceBountyPopPanelResponse();
        resp.normalRewards = res.normalRewards;
        resp.specialRewards = res.specialRewards;
        resp.endTimeSec = Long.valueOf(res.endTimeSec);
        return resp;
    }

    // ==================== 6. ValleyUserBattleItem (910046) ====================

    @RPCMethodAnnotation
    public RPCPhase2.ValleyUserBattleItemResponse valleyUserBattleItem(
            RequestContext context, RPCPhase2.ValleyUserBattleItemRequest request) {
        UserInfo user = context.getUser();
        int itemId = (request != null && request.itemId != null) ? request.itemId.intValue() : 0;
        long warId = (request != null && request.warId != null) ? request.warId.longValue() : 0L;
        ValleyBattleItemResult res = Phase2SocialAndCityService.instance.valleyUserBattleItem(user, itemId, warId);
        RPCPhase2.ValleyUserBattleItemResponse resp = new RPCPhase2.ValleyUserBattleItemResponse();
        resp.curSoldiers = res.curSoldiers;
        resp.reviveCount = Integer.valueOf(res.reviveCount);
        resp.tempRevived = Boolean.valueOf(res.tempRevived);
        resp.power = Long.valueOf(res.power);
        return resp;
    }

    // ==================== 7. SetParamount (91023) ====================

    @RPCMethodAnnotation
    public RPCPhase2.SetParamountResponse setParamount(
            RequestContext context, RPCPhase2.SetParamountRequest request) {
        UserInfo user = context.getUser();
        int serverId = (request != null && request.serverId != null) ? request.serverId.intValue() : 0;
        long targetUid = (request != null && request.userId != null) ? request.userId.longValue() : user.getId();
        SetParamountResult res = Phase2SocialAndCityService.instance.setParamount(user, serverId, targetUid);
        Assertion.isTrue(res.ok, res.errorType, res.message);
        RPCPhase2.SetParamountResponse resp = new RPCPhase2.SetParamountResponse();
        resp.paramountInfo = res.info;
        return resp;
    }

    // ==================== 8. QuerySkillItemLog (900005) ====================

    @RPCMethodAnnotation
    public RPCPhase2.QuerySkillItemLogResponse querySkillItemLog(
            RequestContext context, RPCPhase2.QuerySkillItemLogRequest request) {
        UserInfo user = context.getUser();
        SkillItemLogResult res = Phase2SocialAndCityService.instance.querySkillItemLog(user);
        RPCPhase2.QuerySkillItemLogResponse resp = new RPCPhase2.QuerySkillItemLogResponse();
        resp.itemLogs = res.itemLogs;
        resp.skillLogs = res.skillLogs;
        return resp;
    }

    // ==================== 9. GiftPackMilestoneRewards (971420) ====================

    @RPCMethodAnnotation
    public RPCPhase2.GiftPackMilestoneRewardsResponse giftPackMilestoneRewards(
            RequestContext context, RPCPhase2.GiftPackMilestoneRewardsRequest request) {
        UserInfo user = context.getUser();
        int tid = (request != null && request.targetId != null) ? request.targetId.intValue() : 0;
        GiftPackMilestoneResult res = Phase2SocialAndCityService.instance.claimGiftPackMilestoneReward(user, tid);
        Assertion.isTrue(res.ok, res.errorType, res.message);
        RPCPhase2.GiftPackMilestoneRewardsResponse resp = new RPCPhase2.GiftPackMilestoneRewardsResponse();
        resp.rewards = res.rewards;
        resp.score = Integer.valueOf(res.score);
        resp.claimedIds = res.claimedIds;
        return resp;
    }

    // ==================== 10. CatchFishStar (61527 / 61528) ====================

    @RPCMethodAnnotation
    public RPCPhase2.CatchFishStarAchRewardResponse catchFishStarAchReward(
            RequestContext context, RPCPhase2.CatchFishStarAchRewardRequest request) {
        UserInfo user = context.getUser();
        int star = (request != null && request.star != null) ? request.star.intValue() : 0;
        FishStarAchResult res = Phase2SocialAndCityService.instance.claimCatchFishStarAchReward(user, star);
        Assertion.isTrue(res.ok, res.errorType, res.message);
        RPCPhase2.CatchFishStarAchRewardResponse resp = new RPCPhase2.CatchFishStarAchRewardResponse();
        resp.achRewards = res.achList;
        resp.rewards = res.rewards;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCPhase2.CatchFishStarRewardResponse catchFishStarReward(
            RequestContext context, RPCPhase2.CatchFishStarRewardRequest request) {
        UserInfo user = context.getUser();
        int fishId = (request != null && request.fishId != null) ? request.fishId.intValue() : 0;
        FishStarRewardResult res = Phase2SocialAndCityService.instance.claimCatchFishStarReward(user, fishId);
        Assertion.isTrue(res.ok, res.errorType, res.message);
        RPCPhase2.CatchFishStarRewardResponse resp = new RPCPhase2.CatchFishStarRewardResponse();
        resp.rewards = res.rewards;
        resp.starCount = Integer.valueOf(res.starCount);
        return resp;
    }

    // ==================== 11. Mail ForceSync (10090) & ConfirmDelete (50006) ====================

    @RPCMethodAnnotation
    public RPCPhase2.SyncForceMailResponse syncForceMail(
            RequestContext context, RPCPhase2.SyncForceMailRequest request) {
        UserInfo user = context.getUser();
        int serverId = (request != null && request.serverId != null) ? request.serverId.intValue() : 0;
        RPCPhase2.SyncForceMailResponse resp = new RPCPhase2.SyncForceMailResponse();
        resp.serverId = Integer.valueOf(serverId);
        resp.mails = Phase2SocialAndCityService.instance.syncForceMail(
                user, serverId, request != null ? request.mails : null);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCPhase2.ConfirmDeleteMailsResponse confirmDeleteMails(
            RequestContext context, RPCPhase2.ConfirmDeleteMailsRequest request) {
        UserInfo user = context.getUser();
        RPCPhase2.ConfirmDeleteMailsResponse resp = new RPCPhase2.ConfirmDeleteMailsResponse();
        resp.mails = Phase2SocialAndCityService.instance.confirmDeleteMails(
                user, request != null ? request.mails : null);
        return resp;
    }
}
