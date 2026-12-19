package com.camelgames.doomsdayserver.rpc.impl;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service;
import com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.AllianceDuelResult;
import com.camelgames.doomsdayserver.gameplay13885.Phase4ActivityService;
import com.camelgames.doomsdayserver.gameplay13885.Phase4ActivityService.HeroPackageRewardResult;
import com.camelgames.doomsdayserver.gameplay13885.Phase4ActivityService.ParamountSkillResult;
import com.camelgames.doomsdayserver.gameplay13885.Phase4ActivityService.WorldBossMilestoneClaimResult;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPhase4;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.rpc.RPCErrorType;

/**
 * AOZ 1.3.885 Phase 4 Official RPC Handler (15 NEW actions — ZERO duplicate registrations).
 *
 * Auto-discovered by RequestProcessor (handlerPackages = com.camelgames.doomsdayserver.rpc.impl).
 *
 * Registered @RPCMethodAnnotation actions:
 *   1.  61559  CollectHeroPackageReward       (RPCAction.collectHeroPackageReward)
 *   2.  71033  WorldBossMilestoneReward       (RPCAction.worldBossMilestoneReward)
 *   3.  72306  GVGRankInfo                    (RPCAction.gvgRankInfo)
 *   4.  73033  SyncDungeonExplorerLayerData   (RPCAction.syncDungeonExplorerLayerData)
 *   5.  91024  UseParamountSkill              (RPCAction.useParamountSkill)
 *   6.  100067 ConfirmAgeVerify               (RPCAction.confirmAgeVerify)
 *   7.  730202 QueryCommonActivityPocketPanel (RPCAction.queryCommonActivityPocketPanel)
 *   8.  730203 QueryHotActivityPocketPanel    (RPCAction.queryHotActivityPocketPanel)
 *   9.  800026 AWQueryRule                    (RPCAction.awQueryRule)
 *   10. 840009 RewardDiligenceOneKey          (RPCAction.rewardDiligenceOneKey)
 *   11. 860251 DecorateChrisTreeItemLog       (RPCAction.decorateChrisTreeItemLog)
 *   12. 892506 ThirdAnniversaryShowAnimation  (RPCAction.thirdAnniversaryShowAnimation)
 *   13. 920021 GroupPurchasingIndividualPopup (RPCAction.groupPurchasingIndividualPopup)
 *   14. 971154 ADWarCrossJoinInternal         (RPCAction.adWarCrossJoinInternal)
 *   15. 972001 PowerReminderTime              (RPCAction.powerReminderTime)
 */
@RPCAnnotation
public class Phase4ActivityHandler {

    // 1. CollectHeroPackageReward (61559)
    @RPCMethodAnnotation
    public RPCPhase4.CollectHeroPackageRewardResponse collectHeroPackageReward(
            RequestContext context, RPCPhase4.CollectHeroPackageRewardRequest request) {
        int index = (request != null && request.index != null) ? request.index.intValue() : 1;
        HeroPackageRewardResult res = Phase4ActivityService.instance.collectHeroPackageReward(context.getUser(), index);
        Assertion.isTrue(res.ok, res.errorType, res.message);
        RPCPhase4.CollectHeroPackageRewardResponse resp = new RPCPhase4.CollectHeroPackageRewardResponse();
        resp.rewards = res.rewards;
        return resp;
    }

    // 2. WorldBossMilestoneReward (71033)
    @RPCMethodAnnotation
    public RPCPhase4.WorldBossMilestoneRewardResponse worldBossMilestoneReward(
            RequestContext context, RPCPhase4.WorldBossMilestoneRewardRequest request) {
        Integer actType = request != null ? request.activityType : null;
        Integer scoreIdx = request != null ? request.score : Integer.valueOf(1);
        WorldBossMilestoneClaimResult res = Phase4ActivityService.instance.claimWorldBossMilestone(
                context.getUser(), actType, scoreIdx);
        Assertion.isTrue(res.ok, res.errorType, res.message);
        RPCPhase4.WorldBossMilestoneRewardResponse resp = new RPCPhase4.WorldBossMilestoneRewardResponse();
        resp.miles = res.miles;
        return resp;
    }

    // 3. GVGRankInfo (72306)
    @RPCMethodAnnotation
    public RPCPhase4.GVGRankInfoResponse gvgRankInfo(
            RequestContext context, RPCPhase4.GVGRankInfoRequest request) {
        int actType = (request != null && request.actType != null) ? request.actType.intValue() : 2003;
        RPCPhase4.GVGRankInfoResponse resp = new RPCPhase4.GVGRankInfoResponse();
        resp.ranks = Phase4ActivityService.instance.queryGVGRankInfo(context.getUser(), actType);
        return resp;
    }

    // 4. SyncDungeonExplorerLayerData (73033)
    @RPCMethodAnnotation
    public RPCPhase4.SyncDungeonExplorerLayerDataResponse syncDungeonExplorerLayerData(
            RequestContext context, RPCPhase4.SyncDungeonExplorerLayerDataRequest request) {
        int synced = Phase4ActivityService.instance.syncDungeonExplorerLayerData(
                context.getUser(), request != null ? request.data : null);
        RPCPhase4.SyncDungeonExplorerLayerDataResponse resp = new RPCPhase4.SyncDungeonExplorerLayerDataResponse();
        resp.ok = Boolean.TRUE;
        resp.synced = Integer.valueOf(synced);
        return resp;
    }

    // 5. UseParamountSkill (91024)
    @RPCMethodAnnotation
    public RPCPhase4.UseParamountSkillResponse useParamountSkill(
            RequestContext context, RPCPhase4.UseParamountSkillRequest request) {
        Integer sid = request != null ? request.serverId : null;
        ParamountSkillResult res = Phase4ActivityService.instance.useParamountSkill(context.getUser(), sid);
        Assertion.isTrue(res.ok, res.errorType, res.message);
        RPCPhase4.UseParamountSkillResponse resp = new RPCPhase4.UseParamountSkillResponse();
        resp.paramountInfo = res.info;
        return resp;
    }

    // 6. ConfirmAgeVerify (100067)
    @RPCMethodAnnotation
    public RPCPhase4.ConfirmAgeVerifyResponse confirmAgeVerify(
            RequestContext context, RPCPhase4.ConfirmAgeVerifyRequest request) {
        boolean ok = Phase4ActivityService.instance.confirmAgeVerify(context.getUser());
        RPCPhase4.ConfirmAgeVerifyResponse resp = new RPCPhase4.ConfirmAgeVerifyResponse();
        resp.ok = Boolean.valueOf(ok);
        return resp;
    }

    // 7. QueryCommonActivityPocketPanel (730202) — HotActivity (3101)
    @RPCMethodAnnotation
    public RPCPhase4.QueryCommonActivityPocketPanelResponse queryCommonActivityPocketPanel(
            RequestContext context, RPCPhase4.QueryCommonActivityPocketPanelRequest request) {
        RPCPhase4.QueryCommonActivityPocketPanelResponse resp = new RPCPhase4.QueryCommonActivityPocketPanelResponse();
        resp.items = Phase4ActivityService.instance.queryActivityPocketItems(context.getUser(), false);
        return resp;
    }

    // 8. QueryHotActivityPocketPanel (730203) — ActivityCenter (3102)
    @RPCMethodAnnotation
    public RPCPhase4.QueryHotActivityPocketPanelResponse queryHotActivityPocketPanel(
            RequestContext context, RPCPhase4.QueryHotActivityPocketPanelRequest request) {
        RPCPhase4.QueryHotActivityPocketPanelResponse resp = new RPCPhase4.QueryHotActivityPocketPanelResponse();
        resp.items = Phase4ActivityService.instance.queryActivityPocketItems(context.getUser(), true);
        return resp;
    }

    // 9. AWQueryRule (800026)
    @RPCMethodAnnotation
    public RPCPhase4.AWQueryRuleResponse awQueryRule(
            RequestContext context, RPCPhase4.AWQueryRuleRequest request) {
        return Phase4ActivityService.instance.queryAWRule();
    }

    // 10. RewardDiligenceOneKey (840009)
    @RPCMethodAnnotation
    public RPCPhase4.RewardDiligenceOneKeyResponse rewardDiligenceOneKey(
            RequestContext context, RPCPhase4.RewardDiligenceOneKeyRequest request) {
        return Phase4ActivityService.instance.rewardDiligenceOneKey(context.getUser());
    }

    // 11. DecorateChrisTreeItemLog (860251)
    @RPCMethodAnnotation
    public RPCPhase4.DecorateChrisTreeItemLogResponse decorateChrisTreeItemLog(
            RequestContext context, RPCPhase4.DecorateChrisTreeItemLogRequest request) {
        Long actId = request != null ? request.activityId : Long.valueOf(0L);
        RPCPhase4.DecorateChrisTreeItemLogResponse resp = new RPCPhase4.DecorateChrisTreeItemLogResponse();
        resp.itemLogs = Phase4ActivityService.instance.queryDecorateChrisTreeItemLog(context.getUser(), actId);
        return resp;
    }

    // 12. ThirdAnniversaryShowAnimation (892506)
    @RPCMethodAnnotation
    public RPCPhase4.ThirdAnniversaryShowAnimationResponse thirdAnniversaryShowAnimation(
            RequestContext context, RPCPhase4.ThirdAnniversaryShowAnimationRequest request) {
        Long aid = request != null ? request.activityId : Long.valueOf(0L);
        boolean ok = Phase4ActivityService.instance.markThirdAnniversaryShowAnimation(context.getUser(), aid);
        RPCPhase4.ThirdAnniversaryShowAnimationResponse resp = new RPCPhase4.ThirdAnniversaryShowAnimationResponse();
        resp.ok = Boolean.valueOf(ok);
        return resp;
    }

    // 13. GroupPurchasingIndividualPopup (920021)
    @RPCMethodAnnotation
    public RPCPhase4.GroupPurchasingIndividualPopupResponse groupPurchasingIndividualPopup(
            RequestContext context, RPCPhase4.GroupPurchasingIndividualPopupRequest request) {
        boolean shown = Phase4ActivityService.instance.markGroupPurchasingIndividualPopup(context.getUser());
        RPCPhase4.GroupPurchasingIndividualPopupResponse resp = new RPCPhase4.GroupPurchasingIndividualPopupResponse();
        resp.isPersonShowed = Boolean.valueOf(shown);
        return resp;
    }

    // 14. ADWarCrossJoinInternal (971154)
    @RPCMethodAnnotation
    public RPCPhase4.ADWarCrossJoinInternalResponse adWarCrossJoinInternal(
            RequestContext context, RPCPhase4.ADWarCrossJoinInternalRequest request) {
        UserInfo user = context.getUser();
        int x = (request != null && request.x != null) ? request.x.intValue() : Batch6Wave51Service.AD_DEFAULT_ENEMY_X;
        int y = (request != null && request.y != null) ? request.y.intValue() : Batch6Wave51Service.AD_DEFAULT_ENEMY_Y;
        int sid = (request != null && request.serverId != null) ? request.serverId.intValue() : 0;
        boolean um = (request != null && request.useMojo != null) && request.useMojo.booleanValue();
        AllianceDuelResult res = Batch6Wave51Service.instance.adWarCrossJoin(user, 0L, x, y, sid, um);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCPhase4.ADWarCrossJoinInternalResponse resp = new RPCPhase4.ADWarCrossJoinInternalResponse();
        resp.x = Integer.valueOf(res.state.crossX);
        resp.y = Integer.valueOf(res.state.crossY);
        resp.serverId = Integer.valueOf(res.state.crossServerId);
        resp.joined = Boolean.valueOf(res.state.crossJoined);
        return resp;
    }

    // 15. PowerReminderTime (972001)
    @RPCMethodAnnotation
    public RPCPhase4.PowerReminderTimeResponse powerReminderTime(
            RequestContext context, RPCPhase4.PowerReminderTimeRequest request) {
        long untilMs = Phase4ActivityService.instance.setPowerReminderTime(context.getUser());
        RPCPhase4.PowerReminderTimeResponse resp = new RPCPhase4.PowerReminderTimeResponse();
        resp.powerReminderTime = Long.valueOf(untilMs);
        return resp;
    }
}
