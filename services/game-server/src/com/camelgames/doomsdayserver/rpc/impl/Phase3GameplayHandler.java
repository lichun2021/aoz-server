package com.camelgames.doomsdayserver.rpc.impl;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.gameplay13885.Phase3GameplayService;
import com.camelgames.doomsdayserver.gameplay13885.Phase3GameplayService.ETrialsFightResult;
import com.camelgames.doomsdayserver.gameplay13885.Phase3GameplayService.ETrialsQuickFightResult;
import com.camelgames.doomsdayserver.gameplay13885.Phase3GameplayService.ETrialsShopBuyResult;
import com.camelgames.doomsdayserver.gameplay13885.Phase3GameplayService.LabaTimesClaimResult;
import com.camelgames.doomsdayserver.gameplay13885.Phase3GameplayService.McAccumulateResult;
import com.camelgames.doomsdayserver.gameplay13885.Phase3GameplayService.McUseItemResult;
import com.camelgames.doomsdayserver.gameplay13885.Phase3GameplayService.MilestoneRewardResult;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPhase3;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;

/**
 * AOZ 1.3.885 Phase 3 Official RPC Handler (26 NEW actions — ZERO duplicate registrations).
 *
 * Auto-discovered by RequestProcessor (handlerPackages = com.camelgames.doomsdayserver.rpc.impl).
 *
 * Registered @RPCMethodAnnotation actions:
 *   1. ExpeditionTrials (14 actions: 971401-971414):
 *      - 971401 ETrialsQueryRegions          (RPCAction.eTrialsQueryRegions)
 *      - 971402 ETrialsQueryRegionLevels     (RPCAction.eTrialsQueryRegionLevels)
 *      - 971403 ETrialsRegionMilestoneReward (RPCAction.eTrialsRegionMilestoneReward)
 *      - 971404 ETrialsQueryRank             (RPCAction.eTrialsQueryRank)
 *      - 971405 ETrialsQueryBattleReportList (RPCAction.eTrialsQueryBattleReportList)
 *      - 971406 ETrialsQueryBattleReport     (RPCAction.eTrialsQueryBattleReport)
 *      - 971407 ETrialsSetTroops             (RPCAction.eTrialsSetTroops)
 *      - 971408 ETrialsFight                 (RPCAction.eTrialsFight)
 *      - 971409 ETrialsQuickFight            (RPCAction.eTrialsQuickFight)
 *      - 971410 ETrialsQueryShop             (RPCAction.eTrialsQueryShop)
 *      - 971411 ETrialsShopBuy               (RPCAction.eTrialsShopBuy)
 *      - 971412 ETrialsQueryTroops           (RPCAction.eTrialsQueryTroops)
 *      - 971413 ETrialsQueryBattleData       (RPCAction.eTrialsQueryBattleData)
 *      - 971414 ETrialsQueryRankTop1         (RPCAction.eTrialsQueryRankTop1)
 *   2. Activity_Unity / MultipleConsume (9 NEW actions; 89621 stays in Batch3P0Handler delegating to Phase3GameplayService):
 *      - 89610  MultipleConsumeActivity          (RPCAction.multipleConsumeActivity)
 *      - 89620  MultipleConsumeMainPanel         (RPCAction.multipleConsumeMainPanel)
 *      - 89622  MultipleConsumeBpUseItem         (RPCAction.multipleConsumeBpUseItem)
 *      - 89623  MultipleConsumeBpTakeReward      (RPCAction.multipleConsumeBpTakeReward)
 *      - 89624  MultipleConsumeBpRank            (RPCAction.multipleConsumeBpRank)
 *      - 89625  MultipleConsumeBpUpdateCrossData (RPCAction.multipleConsumeBpUpdateCrossData)
 *      - 89630  MultipleConsumeDropPanel         (RPCAction.multipleConsumeDropPanel)
 *      - 89640  MultipleConsumeAccumulate        (RPCAction.multipleConsumeAccumulate)
 *      - 730214 TakePopPanelSuitReward           (RPCAction.takePopPanelSuitReward)
 *   3. 4th/8th Anniversary Annals Take Reward (1 action):
 *      - 61560  ForthAnniversaryAnnalsTakeReward (RPCAction.forthAnniversaryAnnalsTakeReward)
 *   4. Laba Times Reward (2 NEW actions):
 *      - 80032  QueryLabaTimesRewardView         (RPCAction.queryLabaTimesRewardView)
 *      - 80033  GetLabaTimesReward               (RPCAction.getLabaTimesReward)
 */
@RPCAnnotation
public class Phase3GameplayHandler {

    // ==================== 1. ExpeditionTrials (971401 - 971414) ====================

    @RPCMethodAnnotation
    public RPCPhase3.ETrialsQueryRegionsResponse eTrialsQueryRegions(
            RequestContext context, RPCPhase3.ETrialsQueryRegionsRequest request) {
        return Phase3GameplayService.instance.eTrialsQueryRegions(context.getUser());
    }

    @RPCMethodAnnotation
    public RPCPhase3.ETrialsQueryRegionLevelsResponse eTrialsQueryRegionLevels(
            RequestContext context, RPCPhase3.ETrialsQueryRegionLevelsRequest request) {
        int ty = (request != null && request.type != null) ? request.type.intValue() : 1;
        return Phase3GameplayService.instance.eTrialsQueryRegionLevels(context.getUser(), ty);
    }

    @RPCMethodAnnotation
    public RPCPhase3.ETrialsRegionMilestoneRewardResponse eTrialsRegionMilestoneReward(
            RequestContext context, RPCPhase3.ETrialsRegionMilestoneRewardRequest request) {
        int target = (request != null && request.target != null) ? request.target.intValue() : 0;
        MilestoneRewardResult res = Phase3GameplayService.instance.eTrialsClaimMilestone(context.getUser(), target);
        Assertion.isTrue(res.ok, res.errorType, res.message);
        RPCPhase3.ETrialsRegionMilestoneRewardResponse resp = new RPCPhase3.ETrialsRegionMilestoneRewardResponse();
        resp.rewards = res.rewards;
        resp.milestone = res.milestone;
        resp.curPassedCount = Integer.valueOf(res.curPassedCount);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCPhase3.ETrialsQueryRankResponse eTrialsQueryRank(
            RequestContext context, RPCPhase3.ETrialsQueryRankRequest request) {
        int scope = (request != null && request.rankScope != null) ? request.rankScope.intValue() : 1;
        int ty = (request != null && request.expeditionTrialsType != null) ? request.expeditionTrialsType.intValue() : 1;
        RPCPhase3.ETrialsQueryRankResponse resp = new RPCPhase3.ETrialsQueryRankResponse();
        resp.rank = Phase3GameplayService.instance.eTrialsQueryRank(context.getUser(), scope, ty);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCPhase3.ETrialsQueryBattleReportListResponse eTrialsQueryBattleReportList(
            RequestContext context, RPCPhase3.ETrialsQueryBattleReportListRequest request) {
        int ty = (request != null && request.type != null) ? request.type.intValue() : 1;
        RPCPhase3.ETrialsQueryBattleReportListResponse resp = new RPCPhase3.ETrialsQueryBattleReportListResponse();
        resp.reports = Phase3GameplayService.instance.eTrialsQueryBattleReportList(context.getUser(), ty);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCPhase3.ETrialsQueryBattleReportResponse eTrialsQueryBattleReport(
            RequestContext context, RPCPhase3.ETrialsQueryBattleReportRequest request) {
        long mid = (request != null && request.mailId != null) ? request.mailId.longValue() : 0L;
        RPCPhase3.ETrialsQueryBattleReportResponse resp = new RPCPhase3.ETrialsQueryBattleReportResponse();
        resp.report = Phase3GameplayService.instance.eTrialsQueryBattleReport(context.getUser(), mid);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCPhase3.ETrialsSetTroopsResponse eTrialsSetTroops(
            RequestContext context, RPCPhase3.ETrialsSetTroopsRequest request) {
        int ty = (request != null && request.type != null) ? request.type.intValue() : 1;
        return Phase3GameplayService.instance.eTrialsSetTroops(
                context.getUser(), ty,
                request != null ? request.soldiers : null,
                request != null ? request.fighterId : null);
    }

    @RPCMethodAnnotation
    public RPCPhase3.ETrialsFightResponse eTrialsFight(
            RequestContext context, RPCPhase3.ETrialsFightRequest request) {
        int gid = (request != null && request.gid != null) ? request.gid.intValue() : 1000101;
        Boolean auto = (request != null) ? request.autoFight : null;
        ETrialsFightResult res = Phase3GameplayService.instance.eTrialsFight(context.getUser(), gid, auto);
        Assertion.isTrue(res.ok, res.errorType, res.message);
        RPCPhase3.ETrialsFightResponse resp = new RPCPhase3.ETrialsFightResponse();
        resp.regionLevel = res.regionLevel;
        resp.failedCount = Integer.valueOf(res.failedCount);
        resp.attackerWin = Integer.valueOf(res.attackerWin);
        resp.rewards = res.rewards;
        resp.battle = res.battle;
        resp.mailId = Long.valueOf(res.mailId);
        resp.totalPassedCount = Integer.valueOf(res.totalPassedCount);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCPhase3.ETrialsQuickFightResponse eTrialsQuickFight(
            RequestContext context, RPCPhase3.ETrialsQuickFightRequest request) {
        int gid = (request != null && request.gid != null) ? request.gid.intValue() : 1000101;
        ETrialsQuickFightResult res = Phase3GameplayService.instance.eTrialsQuickFight(context.getUser(), gid);
        Assertion.isTrue(res.ok, res.errorType, res.message);
        RPCPhase3.ETrialsQuickFightResponse resp = new RPCPhase3.ETrialsQuickFightResponse();
        resp.regionLevel = res.regionLevel;
        resp.failedCount = Integer.valueOf(res.failedCount);
        resp.rewards = res.rewards;
        resp.totalPassedCount = Integer.valueOf(res.totalPassedCount);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCPhase3.ETrialsQueryShopResponse eTrialsQueryShop(
            RequestContext context, RPCPhase3.ETrialsQueryShopRequest request) {
        return Phase3GameplayService.instance.eTrialsQueryShop(context.getUser());
    }

    @RPCMethodAnnotation
    public RPCPhase3.ETrialsShopBuyResponse eTrialsShopBuy(
            RequestContext context, RPCPhase3.ETrialsShopBuyRequest request) {
        int shopId = (request != null && request.shopId != null) ? request.shopId.intValue() : 0;
        int count = (request != null && request.count != null) ? request.count.intValue() : 0;
        ETrialsShopBuyResult res = Phase3GameplayService.instance.eTrialsShopBuy(context.getUser(), shopId, count);
        Assertion.isTrue(res.ok, res.errorType, res.message);
        RPCPhase3.ETrialsShopBuyResponse resp = new RPCPhase3.ETrialsShopBuyResponse();
        resp.totalBoughtCount = Integer.valueOf(res.totalBoughtCount);
        resp.rewards = res.rewards;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCPhase3.ETrialsQueryTroopsResponse eTrialsQueryTroops(
            RequestContext context, RPCPhase3.ETrialsQueryTroopsRequest request) {
        int ty = (request != null && request.type != null) ? request.type.intValue() : 1;
        return Phase3GameplayService.instance.eTrialsQueryTroops(context.getUser(), ty);
    }

    @RPCMethodAnnotation
    public RPCPhase3.ETrialsQueryBattleDataResponse eTrialsQueryBattleData(
            RequestContext context, RPCPhase3.ETrialsQueryBattleDataRequest request) {
        long pbid = (request != null && request.playBackId != null) ? request.playBackId.longValue() : 0L;
        RPCPhase3.ETrialsQueryBattleDataResponse resp = new RPCPhase3.ETrialsQueryBattleDataResponse();
        resp.data = Phase3GameplayService.instance.eTrialsQueryBattleData(context.getUser(), pbid);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCPhase3.ETrialsQueryRankTop1Response eTrialsQueryRankTop1(
            RequestContext context, RPCPhase3.ETrialsQueryRankTop1Request request) {
        int scope = (request != null && request.rankScope != null) ? request.rankScope.intValue() : 0;
        RPCPhase3.ETrialsQueryRankTop1Response resp = new RPCPhase3.ETrialsQueryRankTop1Response();
        resp.rank = Phase3GameplayService.instance.eTrialsQueryRankTop1(context.getUser(), scope);
        return resp;
    }

    // ==================== 2. Activity_Unity / MultipleConsume ====================

    @RPCMethodAnnotation
    public RPCPhase3.MultipleConsumeActivityResponse multipleConsumeActivity(
            RequestContext context, RPCPhase3.MultipleConsumeActivityRequest request) {
        return Phase3GameplayService.instance.multipleConsumeActivity(context.getUser());
    }

    @RPCMethodAnnotation
    public RPCPhase3.MultipleConsumeMainPanelResponse multipleConsumeMainPanel(
            RequestContext context, RPCPhase3.MultipleConsumeMainPanelRequest request) {
        return Phase3GameplayService.instance.multipleConsumeMainPanel(context.getUser());
    }

    @RPCMethodAnnotation
    public RPCPhase3.MultipleConsumeBpUseItemResponse multipleConsumeBpUseItem(
            RequestContext context, RPCPhase3.MultipleConsumeBpUseItemRequest request) {
        UserInfo user = context.getUser();
        int count = (request != null && request.count != null) ? request.count.intValue() : 0;
        McUseItemResult res = Phase3GameplayService.instance.multipleConsumeBpUseItem(user, count);
        Assertion.isTrue(res.ok, res.errorType, res.message);
        RPCPhase3.MultipleConsumeBpUseItemResponse resp = new RPCPhase3.MultipleConsumeBpUseItemResponse();
        resp.curLevel = Integer.valueOf(res.curLevel);
        resp.curXp = Integer.valueOf(res.curXp);
        resp.modelLevel = Integer.valueOf(res.modelLevel);
        resp.maxXp = Integer.valueOf(res.maxXp);
        resp.rankScore = Long.valueOf(res.rankScore);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCPhase3.MultipleConsumeBpTakeRewardResponse multipleConsumeBpTakeReward(
            RequestContext context, RPCPhase3.MultipleConsumeBpTakeRewardRequest request) {
        return Phase3GameplayService.instance.multipleConsumeBpTakeReward(context.getUser());
    }

    @RPCMethodAnnotation
    public RPCPhase3.MultipleConsumeBpRankResponse multipleConsumeBpRank(
            RequestContext context, RPCPhase3.MultipleConsumeBpRankRequest request) {
        return Phase3GameplayService.instance.multipleConsumeBpRank(context.getUser());
    }

    @RPCMethodAnnotation
    public RPCPhase3.MultipleConsumeBpUpdateCrossDataResponse multipleConsumeBpUpdateCrossData(
            RequestContext context, RPCPhase3.MultipleConsumeBpUpdateCrossDataRequest request) {
        return Phase3GameplayService.instance.multipleConsumeBpUpdateCrossData(
                context.getUser(),
                request != null ? request.view : null,
                request != null ? request.activityId : null,
                request != null ? request.groupId : null);
    }

    @RPCMethodAnnotation
    public RPCPhase3.MultipleConsumeDropPanelResponse multipleConsumeDropPanel(
            RequestContext context, RPCPhase3.MultipleConsumeDropPanelRequest request) {
        return Phase3GameplayService.instance.multipleConsumeDropPanel(context.getUser());
    }

    @RPCMethodAnnotation
    public RPCPhase3.MultipleConsumeAccumulateResponse multipleConsumeAccumulate(
            RequestContext context, RPCPhase3.MultipleConsumeAccumulateRequest request) {
        McAccumulateResult res = Phase3GameplayService.instance.multipleConsumeAccumulate(
                context.getUser(), request != null ? request.orderId : null);
        Assertion.isTrue(res.ok, res.errorType, res.message);
        RPCPhase3.MultipleConsumeAccumulateResponse resp = new RPCPhase3.MultipleConsumeAccumulateResponse();
        resp.totalMojo = Integer.valueOf(res.totalMojo);
        resp.rules = res.rules;
        resp.claimedRewards = res.claimedRewards;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCPhase3.TakePopPanelSuitRewardResponse takePopPanelSuitReward(
            RequestContext context, RPCPhase3.TakePopPanelSuitRewardRequest request) {
        return Phase3GameplayService.instance.takePopPanelSuitReward(context.getUser());
    }

    // ==================== 3. 4th/8th Anniversary Annals Reward (61560) ====================

    @RPCMethodAnnotation
    public RPCPhase3.ForthAnniversaryAnnalsTakeRewardResponse forthAnniversaryAnnalsTakeReward(
            RequestContext context, RPCPhase3.ForthAnniversaryAnnalsTakeRewardRequest request) {
        return Phase3GameplayService.instance.takeAnnalsReward(context.getUser());
    }

    // ==================== 4. Laba Times Reward (80032 / 80033) ====================

    @RPCMethodAnnotation
    public RPCPhase3.QueryLabaTimesRewardViewResponse queryLabaTimesRewardView(
            RequestContext context, RPCPhase3.QueryLabaTimesRewardViewRequest request) {
        long actId = (request != null && request.activityId != null) ? request.activityId.longValue() : 0L;
        return Phase3GameplayService.instance.queryLabaTimesRewardView(context.getUser(), actId);
    }

    @RPCMethodAnnotation
    public RPCPhase3.GetLabaTimesRewardResponse getLabaTimesReward(
            RequestContext context, RPCPhase3.GetLabaTimesRewardRequest request) {
        long actId = (request != null && request.activityId != null) ? request.activityId.longValue() : 0L;
        int stageId = (request != null && request.stageId != null) ? request.stageId.intValue() : -1;
        LabaTimesClaimResult res = Phase3GameplayService.instance.claimLabaTimesReward(context.getUser(), actId, stageId);
        Assertion.isTrue(res.ok, res.errorType, res.message);
        RPCPhase3.GetLabaTimesRewardResponse resp = new RPCPhase3.GetLabaTimesRewardResponse();
        resp.claimedStage = res.claimedStage;
        resp.stageList = res.stageList;
        resp.curPlayTimes = Integer.valueOf(res.curPlayTimes);
        resp.nextStageTimes = Integer.valueOf(res.nextStageTimes);
        return resp;
    }
}
