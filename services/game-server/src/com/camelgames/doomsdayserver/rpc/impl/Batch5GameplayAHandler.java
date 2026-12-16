package com.camelgames.doomsdayserver.rpc.impl;

import java.util.ArrayList;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayAService;
import com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayAService.ActivityRankRow;
import com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayAService.FbaAirdropLogEntry;
import com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayAService.FbaAttackStep;
import com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayAService.FightBossResult;
import com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayAService.LockBoxRankGroup;
import com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayAService.LockBoxResult;
import com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayAService.ShootTargetResult;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch5GameplayA;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCErrorType;

/**
 * AOZ 1.3.885 Phase 4 Batch 5 GameplayA Official RPC Handler.
 *
 * Registers 24 newly added official 1.3.885 action IDs (zero collision with existing handlers):
 *   1. 3098 ShootTarget (DrawLucky): 930300-930305, 930307-930309 (9 actions)
 *   2. 3079 LockBox:                 970620-970625                (6 actions)
 *   3. 3069 FightBossActivity:       930220-930226, 90228-90229   (9 actions)
 */
@RPCAnnotation
public class Batch5GameplayAHandler {

    private ViewUserSimple buildSafeUserSimple(long uid, String fallbackName, int rankIndex, long rankScore) {
        ViewUserSimple vus = null;
        try {
            if (ViewService.instance != null && uid > 0L) {
                vus = ViewService.instance.createSimplestUserInfoView(uid);
            }
        } catch (Exception ignored) {
            vus = null;
        }
        if (vus == null) {
            vus = new ViewUserSimple();
            vus.id = Long.valueOf(uid);
            vus.name = (fallbackName != null && !fallbackName.isEmpty()) ? fallbackName : ("Commander#" + uid);
        }
        if (vus.id == null) {
            vus.id = Long.valueOf(uid);
        }
        if (vus.name == null) {
            vus.name = (fallbackName != null && !fallbackName.isEmpty()) ? fallbackName : ("Commander#" + uid);
        }
        if (vus.serverId == null || vus.serverId.intValue() <= 0) {
            vus.serverId = Integer.valueOf(ConstantConfig.server_id);
        }
        if (vus.allianceId == null) {
            vus.allianceId = Long.valueOf(0L);
        }
        if (vus.allianceShortName == null) {
            vus.allianceShortName = "";
        }
        if (vus.allianceFullName == null) {
            vus.allianceFullName = "";
        }
        if (vus.x == null) {
            vus.x = Integer.valueOf(0);
        }
        if (vus.y == null) {
            vus.y = Integer.valueOf(0);
        }
        vus.commonRankIndex = Integer.valueOf(rankIndex);
        vus.commnRankScore = Long.valueOf(rankScore);
        vus.rankScore = Integer.valueOf((rankScore > Integer.MAX_VALUE) ? Integer.MAX_VALUE : (int) rankScore);
        return vus;
    }

    // ==================== 1. 3098 ShootTarget (DrawLucky 930300-930305, 930307-930309) ====================

    @RPCMethodAnnotation
    public RPCBatch5GameplayA.DrawLuckyPanelResponse drawLuckyPanel(
            RequestContext context, RPCBatch5GameplayA.DrawLuckyPanelRequest request) {
        UserInfo user = context.getUser();
        ShootTargetResult res = Batch5GameplayAService.instance.queryShootTargetPanel(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch5GameplayA.DrawLuckyPanelResponse resp = new RPCBatch5GameplayA.DrawLuckyPanelResponse();
        resp.drawLoop = Integer.valueOf(res.drawLoop);
        resp.bigReward = res.bigReward;
        resp.cellRewards = Batch5GameplayAService.instance.toShootCellViews(res.cellRewards);
        resp.loopRewards = Batch5GameplayAService.instance.buildShootLoopRewardViews();
        resp.previewRewards = Batch5GameplayAService.instance.toShootCellViews(res.previewRewards);
        resp.rewardLoopList = new ArrayList<Integer>(res.rewardLoopList);
        resp.rewardTip = Boolean.valueOf(res.rewardTip);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch5GameplayA.DrawLuckyPreviewResponse drawLuckyPreview(
            RequestContext context, RPCBatch5GameplayA.DrawLuckyPreviewRequest request) {
        UserInfo user = context.getUser();
        ShootTargetResult res = Batch5GameplayAService.instance.previewShootTarget(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch5GameplayA.DrawLuckyPreviewResponse resp = new RPCBatch5GameplayA.DrawLuckyPreviewResponse();
        resp.previewDrawList = Batch5GameplayAService.instance.toShootCellViews(res.previewDrawList);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch5GameplayA.DrawLuckyUseItemResponse drawLuckyUseItem(
            RequestContext context, RPCBatch5GameplayA.DrawLuckyUseItemRequest request) {
        UserInfo user = context.getUser();
        int count = (request != null && request.count != null) ? request.count.intValue() : 1;
        int auto = (request != null && request.auto != null) ? request.auto.intValue() : 0;
        int cellId = (request != null && request.cellId != null) ? request.cellId.intValue() : 0;
        ShootTargetResult res = Batch5GameplayAService.instance.shootTarget(user, 0L, count, auto, cellId);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch5GameplayA.DrawLuckyUseItemResponse resp = new RPCBatch5GameplayA.DrawLuckyUseItemResponse();
        resp.drawLoop = Integer.valueOf(res.drawLoop);
        resp.bigReward = res.bigReward;
        resp.cellRewards = Batch5GameplayAService.instance.toShootCellViews(res.cellRewards);
        resp.previewRewards = Batch5GameplayAService.instance.toShootCellViews(res.previewRewards);
        resp.rewardTip = Boolean.valueOf(res.rewardTip);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch5GameplayA.DrawLuckySettingResponse drawLuckySetting(
            RequestContext context, RPCBatch5GameplayA.DrawLuckySettingRequest request) {
        UserInfo user = context.getUser();
        int type = (request != null && request.type != null) ? request.type.intValue() : 0;
        Integer confId = (request != null) ? request.confId : null;
        ShootTargetResult res = Batch5GameplayAService.instance.settingShootTarget(user, 0L, type, confId);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch5GameplayA.DrawLuckySettingResponse resp = new RPCBatch5GameplayA.DrawLuckySettingResponse();
        resp.bigReward = res.bigReward;
        resp.bigRewardList = Batch5GameplayAService.instance.buildShootBigRewardViews(res);
        resp.status = Integer.valueOf(res.bigRewardPreset ? 1 : 0);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch5GameplayA.DrawLuckyLoopRewardResponse drawLuckyLoopReward(
            RequestContext context, RPCBatch5GameplayA.DrawLuckyLoopRewardRequest request) {
        UserInfo user = context.getUser();
        int loop = (request != null && request.loop != null) ? request.loop.intValue() : 0;
        ShootTargetResult res = Batch5GameplayAService.instance.claimShootTargetLoopReward(user, 0L, loop);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch5GameplayA.DrawLuckyLoopRewardResponse resp = new RPCBatch5GameplayA.DrawLuckyLoopRewardResponse();
        resp.rewards = res.grantedRewards;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch5GameplayA.DrawLuckyClaimRewardResponse drawLuckyClaimReward(
            RequestContext context, RPCBatch5GameplayA.DrawLuckyClaimRewardRequest request) {
        UserInfo user = context.getUser();
        int type = (request != null && request.type != null) ? request.type.intValue() : 0;
        ShootTargetResult res = Batch5GameplayAService.instance.claimShootTargetRewards(user, 0L, type);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch5GameplayA.DrawLuckyClaimRewardResponse resp = new RPCBatch5GameplayA.DrawLuckyClaimRewardResponse();
        resp.pendingRewards = res.pendingRewards;
        resp.claimedRewards = res.claimedRewards;
        resp.rewards = res.grantedRewards;
        resp.usedItem = Integer.valueOf(res.drawCount);
        resp.status = Integer.valueOf(res.bigRewardPreset ? 1 : 0);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch5GameplayA.DrawLuckyRankResponse drawLuckyRank(
            RequestContext context, RPCBatch5GameplayA.DrawLuckyRankRequest request) {
        UserInfo user = context.getUser();
        ShootTargetResult res = Batch5GameplayAService.instance.queryShootTargetRank(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch5GameplayA.DrawLuckyRankResponse resp = new RPCBatch5GameplayA.DrawLuckyRankResponse();
        resp.ranks = new ArrayList<RPCBatch5GameplayA.ViewDrawLuckyRankItem>();
        for (ActivityRankRow row : res.ranks) {
            RPCBatch5GameplayA.ViewDrawLuckyRankItem item = new RPCBatch5GameplayA.ViewDrawLuckyRankItem();
            item.user = buildSafeUserSimple(row.uid, row.name, row.rank, row.score);
            item.score = Long.valueOf(row.score);
            item.rank = Integer.valueOf(row.rank);
            resp.ranks.add(item);
            if (row.uid == user.getId()) {
                resp.myRank = item;
            }
        }
        if (resp.myRank == null && res.selfRank != null) {
            RPCBatch5GameplayA.ViewDrawLuckyRankItem my = new RPCBatch5GameplayA.ViewDrawLuckyRankItem();
            my.user = buildSafeUserSimple(res.selfRank.uid, res.selfRank.name, res.selfRank.rank, res.selfRank.score);
            my.score = Long.valueOf(res.selfRank.score);
            my.rank = Integer.valueOf(res.selfRank.rank);
            resp.myRank = my;
        }
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch5GameplayA.DrawLuckyPreviewSettingResponse drawLuckyPreviewSetting(
            RequestContext context, RPCBatch5GameplayA.DrawLuckyPreviewSettingRequest request) {
        UserInfo user = context.getUser();
        int type = (request != null && request.type != null) ? request.type.intValue() : 0;
        ShootTargetResult res = Batch5GameplayAService.instance.previewSettingShootTarget(user, 0L, type);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch5GameplayA.DrawLuckyPreviewSettingResponse resp = new RPCBatch5GameplayA.DrawLuckyPreviewSettingResponse();
        resp.status = Integer.valueOf(res.bigRewardPreset ? 1 : 0);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch5GameplayA.DrawLuckyRankRewardResponse drawLuckyRankReward(
            RequestContext context, RPCBatch5GameplayA.DrawLuckyRankRewardRequest request) {
        UserInfo user = context.getUser();
        ShootTargetResult res = Batch5GameplayAService.instance.queryShootTargetRankReward(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch5GameplayA.DrawLuckyRankRewardResponse resp = new RPCBatch5GameplayA.DrawLuckyRankRewardResponse();
        resp.rankRewards = Batch5GameplayAService.instance.buildShootRankRewardViews();
        return resp;
    }

    // ==================== 2. 3079 LockBox (970620-970625) ====================

    @RPCMethodAnnotation
    public RPCBatch5GameplayA.LockBoxPanelResponse lockBoxPanel(
            RequestContext context, RPCBatch5GameplayA.LockBoxPanelRequest request) {
        UserInfo user = context.getUser();
        LockBoxResult res = Batch5GameplayAService.instance.queryLockBoxPanel(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch5GameplayA.LockBoxPanelResponse resp = new RPCBatch5GameplayA.LockBoxPanelResponse();
        resp.boxDetail = Batch5GameplayAService.instance.toLockBoxBoxDetailView(res);
        resp.dayDetails = Batch5GameplayAService.instance.toLockBoxDayDetailViews(res.dayDetails);
        resp.currentDay = Integer.valueOf(res.currentDay);
        resp.finishGuide = Boolean.valueOf(res.guideDone);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch5GameplayA.LockBoxRankResponse lockBoxRank(
            RequestContext context, RPCBatch5GameplayA.LockBoxRankRequest request) {
        UserInfo user = context.getUser();
        LockBoxResult res = Batch5GameplayAService.instance.queryLockBoxRank(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch5GameplayA.LockBoxRankResponse resp = new RPCBatch5GameplayA.LockBoxRankResponse();
        resp.rankList = new ArrayList<RPCBatch5GameplayA.ViewLockBoxRank>();
        for (LockBoxRankGroup g : res.rankGroups) {
            RPCBatch5GameplayA.ViewLockBoxRank vr = new RPCBatch5GameplayA.ViewLockBoxRank();
            vr.day = Integer.valueOf(g.day);
            vr.rankList = new ArrayList<ViewUserSimple>();
            for (ActivityRankRow row : g.rows) {
                vr.rankList.add(buildSafeUserSimple(row.uid, row.name, row.rank, row.score));
            }
            if (g.selfRank != null) {
                vr.myRank = buildSafeUserSimple(g.selfRank.uid, g.selfRank.name, g.selfRank.rank, g.selfRank.score);
            }
            resp.rankList.add(vr);
        }
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch5GameplayA.LockBoxTakeRewardResponse lockBoxTakeReward(
            RequestContext context, RPCBatch5GameplayA.LockBoxTakeRewardRequest request) {
        UserInfo user = context.getUser();
        int day = (request != null && request.day != null) ? request.day.intValue() : 1;
        int score = (request != null && request.score != null) ? request.score.intValue() : 0;
        LockBoxResult res = Batch5GameplayAService.instance.takeLockBoxReward(user, 0L, day, score);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch5GameplayA.LockBoxTakeRewardResponse resp = new RPCBatch5GameplayA.LockBoxTakeRewardResponse();
        resp.boxDetail = Batch5GameplayAService.instance.toLockBoxBoxDetailView(res);
        resp.dayDetails = Batch5GameplayAService.instance.toLockBoxDayDetailViews(res.dayDetails);
        resp.rewards = res.grantedRewards;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch5GameplayA.LockBoxOpenBoxResponse lockBoxOpenBox(
            RequestContext context, RPCBatch5GameplayA.LockBoxOpenBoxRequest request) {
        UserInfo user = context.getUser();
        LockBoxResult res = Batch5GameplayAService.instance.openLockBox(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch5GameplayA.LockBoxOpenBoxResponse resp = new RPCBatch5GameplayA.LockBoxOpenBoxResponse();
        resp.boxDetail = Batch5GameplayAService.instance.toLockBoxBoxDetailView(res);
        resp.rewards = res.grantedRewards;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch5GameplayA.LockBoxRankRewardResponse lockBoxRankReward(
            RequestContext context, RPCBatch5GameplayA.LockBoxRankRewardRequest request) {
        UserInfo user = context.getUser();
        LockBoxResult res = Batch5GameplayAService.instance.queryLockBoxRankReward(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch5GameplayA.LockBoxRankRewardResponse resp = new RPCBatch5GameplayA.LockBoxRankRewardResponse();
        resp.rankRewardList = Batch5GameplayAService.instance.buildLockBoxRankRewardViews();
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch5GameplayA.LockBoxGuideResponse lockBoxGuide(
            RequestContext context, RPCBatch5GameplayA.LockBoxGuideRequest request) {
        UserInfo user = context.getUser();
        LockBoxResult res = Batch5GameplayAService.instance.finishLockBoxGuide(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);
        return new RPCBatch5GameplayA.LockBoxGuideResponse();
    }

    // ==================== 3. 3069 FightBossActivity (930220-930226 & 90228-90229) ====================

    @RPCMethodAnnotation
    public RPCBatch5GameplayA.AtkBossQueryInfoResponse atkBossQueryInfo(
            RequestContext context, RPCBatch5GameplayA.AtkBossQueryInfoRequest request) {
        UserInfo user = context.getUser();
        FightBossResult res = Batch5GameplayAService.instance.queryFightBossInfo(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch5GameplayA.AtkBossQueryInfoResponse resp = new RPCBatch5GameplayA.AtkBossQueryInfoResponse();
        resp.boss1MaxHp = Integer.valueOf(Batch5GameplayAService.FBA_BOSS1_MAX_HP);
        resp.unlockAutoAttackTimes = Integer.valueOf(Batch5GameplayAService.FBA_UNLOCK_AUTO_ATK);
        resp.conversionRatio = Integer.valueOf(Batch5GameplayAService.FBA_AIRDROP_CONVERT_RATIO);
        resp.rwdTip = Boolean.valueOf(res.hasGiftTip);
        resp.costPerAttack = Integer.valueOf(Batch5GameplayAService.FBA_COST_PER_ATTACK);
        resp.bossRewardList = Batch5GameplayAService.instance.buildFbaBossRewardViews();
        resp.dailyReward = Batch5GameplayAService.instance.buildFbaDailyRewardView(res);
        resp.isSellOut = Boolean.valueOf(res.isSellOut);
        resp.bossId = Integer.valueOf(res.bossId);
        resp.boss1LeftHp = Integer.valueOf(res.boss1Hp);
        resp.totalAtkTimes = Integer.valueOf(res.totalAtkTimes);
        resp.airDropScore = Integer.valueOf(res.airdropScore);
        resp.airDropBulletCount = Integer.valueOf(res.airdropBulletCount);
        resp.leftFreeTime = Integer.valueOf(res.leftFreeTime);
        resp.personalScore = Long.valueOf(res.personalScore);
        resp.myRank = Integer.valueOf(res.myRankIndex);
        resp.oneKeyTipCount = Integer.valueOf(Batch5GameplayAService.FBA_ONE_KEY_TIP_COUNT);
        resp.oneKeyUseLimit = Integer.valueOf(Batch5GameplayAService.FBA_ONE_KEY_USE_LIMIT);
        resp.boxIcon = Batch5GameplayAService.FBA_BOX_ICON;
        resp.rankRewardList = Batch5GameplayAService.instance.buildFbaRankRewardViews();
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch5GameplayA.AtkBossAttackResponse atkBossAttack(
            RequestContext context, RPCBatch5GameplayA.AtkBossAttackRequest request) {
        UserInfo user = context.getUser();
        int count = (request != null && request.count != null) ? request.count.intValue() : 1;
        FightBossResult res = Batch5GameplayAService.instance.attackFightBoss(user, 0L, count);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch5GameplayA.AtkBossAttackResponse resp = new RPCBatch5GameplayA.AtkBossAttackResponse();
        resp.results = new ArrayList<RPCBatch5GameplayA.ViewAtkBossAttackResult>();
        for (FbaAttackStep step : res.attackSteps) {
            resp.results.add(step.toView());
        }
        resp.totalAtkTimes = Integer.valueOf(res.totalAtkTimes);
        resp.myRank = Integer.valueOf(res.myRankIndex);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch5GameplayA.AtkBossTakeEverydayRewardResponse atkBossTakeEverydayReward(
            RequestContext context, RPCBatch5GameplayA.AtkBossTakeEverydayRewardRequest request) {
        UserInfo user = context.getUser();
        FightBossResult res = Batch5GameplayAService.instance.takeFightBossEverydayReward(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch5GameplayA.AtkBossTakeEverydayRewardResponse resp = new RPCBatch5GameplayA.AtkBossTakeEverydayRewardResponse();
        resp.rewards = res.grantedRewards;
        resp.dailyReward = Batch5GameplayAService.instance.buildFbaDailyRewardView(res);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch5GameplayA.AtkBossQueryRankResponse atkBossQueryRank(
            RequestContext context, RPCBatch5GameplayA.AtkBossQueryRankRequest request) {
        UserInfo user = context.getUser();
        FightBossResult res = Batch5GameplayAService.instance.queryFightBossRank(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch5GameplayA.AtkBossQueryRankResponse resp = new RPCBatch5GameplayA.AtkBossQueryRankResponse();
        resp.rankMinScore = Integer.valueOf(Batch5GameplayAService.FBA_RANK_MIN_SCORE);
        resp.ranks = new ArrayList<ViewUserSimple>();
        for (ActivityRankRow row : res.ranks) {
            ViewUserSimple vus = buildSafeUserSimple(row.uid, row.name, row.rank, row.score);
            resp.ranks.add(vus);
            if (row.uid == user.getId()) {
                resp.myRank = vus;
            }
        }
        if (resp.myRank == null && res.selfRank != null) {
            resp.myRank = buildSafeUserSimple(res.selfRank.uid, res.selfRank.name, res.selfRank.rank, res.selfRank.score);
        }
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch5GameplayA.AtkBossQueryAirdropLogResponse atkBossQueryAirdropLog(
            RequestContext context, RPCBatch5GameplayA.AtkBossQueryAirdropLogRequest request) {
        UserInfo user = context.getUser();
        FightBossResult res = Batch5GameplayAService.instance.queryFightBossAirdropLog(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch5GameplayA.AtkBossQueryAirdropLogResponse resp = new RPCBatch5GameplayA.AtkBossQueryAirdropLogResponse();
        resp.airdropLogs = new ArrayList<RPCBatch5GameplayA.ViewAtkBossAirdropLog>();
        int idx = 1;
        for (FbaAirdropLogEntry e : res.airdropLogs) {
            RPCBatch5GameplayA.ViewAtkBossAirdropLog log = new RPCBatch5GameplayA.ViewAtkBossAirdropLog();
            log.vus = buildSafeUserSimple(e.uid, e.name, idx++, e.bulletCount);
            resp.airdropLogs.add(log);
        }
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch5GameplayA.AtkBossQueryRewardLogResponse atkBossQueryRewardLog(
            RequestContext context, RPCBatch5GameplayA.AtkBossQueryRewardLogRequest request) {
        UserInfo user = context.getUser();
        FightBossResult res = Batch5GameplayAService.instance.queryFightBossRewardLog(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch5GameplayA.AtkBossQueryRewardLogResponse resp = new RPCBatch5GameplayA.AtkBossQueryRewardLogResponse();
        resp.logs = Batch5GameplayAService.instance.toFbaRewardLogViews(res.rewardLogs);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch5GameplayA.AtkBossPaymentGiftResponse atkBossPaymentGift(
            RequestContext context, RPCBatch5GameplayA.AtkBossPaymentGiftRequest request) {
        UserInfo user = context.getUser();
        int giftId = (request != null && request.giftId != null) ? request.giftId.intValue() : 1;
        FightBossResult res = Batch5GameplayAService.instance.claimFightBossGift(user, 0L, giftId);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch5GameplayA.AtkBossPaymentGiftResponse resp = new RPCBatch5GameplayA.AtkBossPaymentGiftResponse();
        resp.gift = (res.nextOrUpdatedGift != null) ? res.nextOrUpdatedGift.toView() : null;
        resp.rewards = res.grantedRewards;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch5GameplayA.AtkBossQueryGiftResponse atkBossQueryGift(
            RequestContext context, RPCBatch5GameplayA.AtkBossQueryGiftRequest request) {
        UserInfo user = context.getUser();
        FightBossResult res = Batch5GameplayAService.instance.queryFightBossGifts(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch5GameplayA.AtkBossQueryGiftResponse resp = new RPCBatch5GameplayA.AtkBossQueryGiftResponse();
        resp.giftList = Batch5GameplayAService.instance.toFbaGiftViews(res.gifts);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch5GameplayA.AtkBossOneKeyResponse atkBossOneKey(
            RequestContext context, RPCBatch5GameplayA.AtkBossOneKeyRequest request) {
        UserInfo user = context.getUser();
        int count = (request != null && request.count != null) ? request.count.intValue() : 1;
        FightBossResult res = Batch5GameplayAService.instance.oneKeyFightBoss(user, 0L, count);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch5GameplayA.AtkBossOneKeyResponse resp = new RPCBatch5GameplayA.AtkBossOneKeyResponse();
        resp.dailyReward = Batch5GameplayAService.instance.buildFbaDailyRewardView(res);
        resp.myRank = Integer.valueOf(res.myRankIndex);
        resp.totalAtkTimes = Integer.valueOf(res.totalAtkTimes);
        resp.personalScore = Long.valueOf(res.personalScore);
        resp.finalResult = (res.finalStep != null) ? res.finalStep.toView() : null;
        resp.latestRewards = res.latestRewards;
        resp.oneKeyResult = (res.oneKeySummary != null) ? res.oneKeySummary.toView() : null;
        return resp;
    }
}
