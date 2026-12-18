package com.camelgames.doomsdayserver.rpc.impl;

import java.util.ArrayList;
import java.util.List;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.ViewPackagePaymentItem;
import com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService;
import com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.HurrOpLotteryResult;
import com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.HurrOpResult;
import com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.NumberFormationResult;
import com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.RankRow;
import com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.TDArenaResult;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch5GameplayB;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.PaymentService;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCErrorType;

/**
 * AOZ 1.3.885 Phase 4 Batch 5 GameplayB Official RPC Handler (48 actions).
 *
 * Modules:
 *   1. 3083 HurrOp (飓风行动):               971100 - 971112 (13 actions)
 *   2. 3084 HurrOpLottery (飓风行动抽奖):     971130 - 971133 (4 actions)
 *   3. 3107 NumberFormation (秘仪千机 4合一): 970009 - 970019, 970021, 970023, 970025 - 970026 (15 actions)
 *   4. 3105 TDArena (塔防争霸):               830416 - 830431 (16 actions)
 *
 * ZERO duplicate @RPCMethodAnnotation or @MessageAction collisions with existing handlers
 * (970001-970007 remain in Batch3P2Handler; 830401-830415 remain in TowerDefenceHandler).
 */
@RPCAnnotation
public class Batch5GameplayBHandler {

    private ViewUserSimple buildSafeUserSimple(long uid, String fallbackName, int rankIndex, long rankScore) {
        ViewUserSimple vus = null;
        try {
            if (ViewService.instance != null && uid > 0L) {
                vus = ViewService.instance.createSimplestUserInfoView(uid);
            }
        } catch (Throwable ignored) {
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
            vus.serverId = Integer.valueOf(ConstantConfig.server_id > 0 ? ConstantConfig.server_id : 1);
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

    private List<ViewUserSimple> toRankUserViews(List<RankRow> rows) {
        List<ViewUserSimple> list = new ArrayList<ViewUserSimple>();
        if (rows != null) {
            for (RankRow rr : rows) {
                list.add(buildSafeUserSimple(rr.uid, rr.name, rr.rank, rr.score));
            }
        }
        return list;
    }

    private RPCBatch5GameplayB.ViewStormActionServerAwardPhaseTwo buildAwardPhaseTwoView(HurrOpResult res) {
        RPCBatch5GameplayB.ViewStormActionServerAwardPhaseTwo v =
                new RPCBatch5GameplayB.ViewStormActionServerAwardPhaseTwo();
        v.awardPhase = Integer.valueOf(1);
        v.currentScore = Long.valueOf(res.userScore);
        v.requireScore = Long.valueOf(Batch5GameplayBService.HURR_OP_AWARD_REQUIRE_SCORE);
        v.rewards = Batch5GameplayBService.instance.hurrOpSettlementRewards();
        v.awardRewardStatus = Integer.valueOf(
                res.awardClaimed ? 3 : (res.userScore >= Batch5GameplayBService.HURR_OP_AWARD_REQUIRE_SCORE ? 2 : 1));
        v.serverScores = Batch5GameplayBService.instance.buildHurrOpServerScores(res.serverScore);
        v.thumbRanks = new ArrayList<Integer>(res.thumbRanks);
        for (RankRow rr : res.top3) {
            RPCBatch5GameplayB.ViewStormActionAwardTop top = new RPCBatch5GameplayB.ViewStormActionAwardTop();
            top.score = Long.valueOf(rr.score);
            top.thumbCount = Integer.valueOf(rr.thumbCount);
            top.user = buildSafeUserSimple(rr.uid, rr.name, rr.rank, rr.score);
            v.top3User.add(top);
        }
        return v;
    }

    // =========================================================================
    // 1. 3083 HurrOp (971100 - 971112)
    // =========================================================================

    @RPCMethodAnnotation
    public RPCBatch5GameplayB.StormActionInfoResponse stormActionInfo(
            RequestContext context, RPCBatch5GameplayB.StormActionInfoRequest request) {
        UserInfo user = context.getUser();
        HurrOpResult res = Batch5GameplayBService.instance.queryHurrOpInfo(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch5GameplayB.StormActionInfoResponse resp = new RPCBatch5GameplayB.StormActionInfoResponse();
        resp.countDownTimestamp = Long.valueOf(res.countDownTimestamp);
        resp.buildPhase = Integer.valueOf(res.buildPhase);
        resp.tabRedIndices = new ArrayList<Integer>(res.tabRedIndices);
        resp.serverInfo = Batch5GameplayBService.instance.toStormActionServerView(res);
        if (res.buildPhase == 2) {
            resp.awardInfo = buildAwardPhaseTwoView(res);
        }
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch5GameplayB.StormActionUserTaskResponse stormActionUserTask(
            RequestContext context, RPCBatch5GameplayB.StormActionUserTaskRequest request) {
        UserInfo user = context.getUser();
        HurrOpResult res = Batch5GameplayBService.instance.queryHurrOpTasks(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch5GameplayB.StormActionUserTaskResponse resp = new RPCBatch5GameplayB.StormActionUserTaskResponse();
        resp.currentDay = Integer.valueOf(res.currentDay);
        int myRank = (res.selfRank != null) ? res.selfRank.rank : 0;
        resp.dayInfos = Batch5GameplayBService.instance.toStormActionDayViews(res, myRank);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch5GameplayB.StormActionBpResponse stormActionBp(
            RequestContext context, RPCBatch5GameplayB.StormActionBpRequest request) {
        UserInfo user = context.getUser();
        HurrOpResult res = Batch5GameplayBService.instance.queryHurrOpBp(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch5GameplayB.StormActionBpResponse resp = new RPCBatch5GameplayB.StormActionBpResponse();
        resp.bpInfo = Batch5GameplayBService.instance.toStormActionBpView(res);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch5GameplayB.StormActionAwardResponse stormActionAward(
            RequestContext context, RPCBatch5GameplayB.StormActionAwardRequest request) {
        UserInfo user = context.getUser();
        HurrOpResult res = Batch5GameplayBService.instance.queryHurrOpAward(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch5GameplayB.StormActionAwardResponse resp = new RPCBatch5GameplayB.StormActionAwardResponse();
        resp.awardInfo = Batch5GameplayBService.instance.toStormActionAwardPhaseOneView(res);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch5GameplayB.StormActionInfoRewardResponse stormActionInfoReward(
            RequestContext context, RPCBatch5GameplayB.StormActionInfoRewardRequest request) {
        UserInfo user = context.getUser();
        int phase = (request != null && request.phase != null) ? request.phase.intValue() : 1;
        HurrOpResult res = Batch5GameplayBService.instance.claimHurrOpInfoReward(user, 0L, phase);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch5GameplayB.StormActionInfoRewardResponse resp = new RPCBatch5GameplayB.StormActionInfoRewardResponse();
        resp.showRewards = res.grantedRewards;
        resp.serverInfo = Batch5GameplayBService.instance.toStormActionServerView(res);
        resp.buildPhase = Integer.valueOf(res.buildPhase);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch5GameplayB.StormActionUserRewardResponse stormActionUserReward(
            RequestContext context, RPCBatch5GameplayB.StormActionUserRewardRequest request) {
        UserInfo user = context.getUser();
        int day = (request != null && request.day != null) ? request.day.intValue() : 1;
        int score = (request != null && request.score != null) ? request.score.intValue() : 100;
        HurrOpResult res = Batch5GameplayBService.instance.claimHurrOpUserReward(user, 0L, day, score);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch5GameplayB.StormActionUserRewardResponse resp = new RPCBatch5GameplayB.StormActionUserRewardResponse();
        resp.showRewards = res.grantedRewards;
        resp.dayInfos = Batch5GameplayBService.instance.toStormActionDayViews(res, 0);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch5GameplayB.StormActionBpRewardResponse stormActionBpReward(
            RequestContext context, RPCBatch5GameplayB.StormActionBpRewardRequest request) {
        UserInfo user = context.getUser();
        int type = (request != null && request.type != null) ? request.type.intValue() : 1;
        HurrOpResult res = Batch5GameplayBService.instance.claimHurrOpBpReward(user, 0L, type);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch5GameplayB.StormActionBpRewardResponse resp = new RPCBatch5GameplayB.StormActionBpRewardResponse();
        resp.showRewards = res.grantedRewards;
        resp.bpInfo = Batch5GameplayBService.instance.toStormActionBpView(res);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch5GameplayB.StormActionAwardRewardResponse stormActionAwardReward(
            RequestContext context, RPCBatch5GameplayB.StormActionAwardRewardRequest request) {
        UserInfo user = context.getUser();
        HurrOpResult res = Batch5GameplayBService.instance.claimHurrOpAwardReward(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch5GameplayB.StormActionAwardRewardResponse resp = new RPCBatch5GameplayB.StormActionAwardRewardResponse();
        resp.showRewards = res.grantedRewards;
        resp.awardInfo = buildAwardPhaseTwoView(res);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch5GameplayB.StormActionDayRankResponse stormActionDayRank(
            RequestContext context, RPCBatch5GameplayB.StormActionDayRankRequest request) {
        UserInfo user = context.getUser();
        int day = (request != null && request.day != null) ? request.day.intValue() : 0;
        HurrOpResult res = Batch5GameplayBService.instance.queryHurrOpDayRank(user, 0L, day);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch5GameplayB.StormActionDayRankResponse resp = new RPCBatch5GameplayB.StormActionDayRankResponse();
        resp.ranks = toRankUserViews(res.ranks);
        if (res.selfRank != null) {
            resp.selfRank = buildSafeUserSimple(res.selfRank.uid, res.selfRank.name, res.selfRank.rank, res.selfRank.score);
        }
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch5GameplayB.StormActionDonateRankResponse stormActionDonateRank(
            RequestContext context, RPCBatch5GameplayB.StormActionDonateRankRequest request) {
        UserInfo user = context.getUser();
        HurrOpResult res = Batch5GameplayBService.instance.queryHurrOpDonateRank(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch5GameplayB.StormActionDonateRankResponse resp = new RPCBatch5GameplayB.StormActionDonateRankResponse();
        resp.ranks = toRankUserViews(res.ranks);
        if (res.selfRank != null) {
            resp.selfRank = buildSafeUserSimple(res.selfRank.uid, res.selfRank.name, res.selfRank.rank, res.selfRank.score);
        }
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch5GameplayB.StormActionShareResponse stormActionShare(
            RequestContext context, RPCBatch5GameplayB.StormActionShareRequest request) {
        UserInfo user = context.getUser();
        boolean world = (request != null && request.world != null) && request.world.booleanValue();
        HurrOpResult res = Batch5GameplayBService.instance.shareHurrOp(user, 0L, world);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch5GameplayB.StormActionShareResponse resp = new RPCBatch5GameplayB.StormActionShareResponse();
        resp.shareCount = Integer.valueOf(res.shareCount);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch5GameplayB.StormActionThumbResponse stormActionThumb(
            RequestContext context, RPCBatch5GameplayB.StormActionThumbRequest request) {
        UserInfo user = context.getUser();
        int rank = (request != null && request.rank != null) ? request.rank.intValue() : 1;
        HurrOpResult res = Batch5GameplayBService.instance.thumbHurrOp(user, 0L, rank);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch5GameplayB.StormActionThumbResponse resp = new RPCBatch5GameplayB.StormActionThumbResponse();
        resp.showRewards = res.grantedRewards;
        resp.awardInfo = buildAwardPhaseTwoView(res);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch5GameplayB.StormActionRankRewardResponse stormActionRankReward(
            RequestContext context, RPCBatch5GameplayB.StormActionRankRewardRequest request) {
        RPCBatch5GameplayB.StormActionRankRewardResponse resp = new RPCBatch5GameplayB.StormActionRankRewardResponse();
        resp.dayRewards = Batch5GameplayBService.instance.buildHurrOpRankRewards(false);
        resp.totalRewards = Batch5GameplayBService.instance.buildHurrOpRankRewards(true);
        return resp;
    }

    // =========================================================================
    // 2. 3084 HurrOpLottery (971130 - 971133)
    // =========================================================================

    private static final int FALLBACK_GIFT_PACKAGE_JUMP_ID = 134231671;

    private int resolveValidGiftPackageJumpId(UserInfo user) {
        int firstValid = 0;
        try {
            if (PaymentService.instance != null && user != null) {
                List<List<ViewPackagePaymentItem>> pkgs =
                        PaymentService.instance.getUserPackagePaymentConf(user, null);
                if (pkgs != null) {
                    for (List<ViewPackagePaymentItem> group : pkgs) {
                        if (group == null || group.isEmpty()) {
                            continue;
                        }
                        ViewPackagePaymentItem first = group.get(0);
                        if (first == null || first.getGid() == null || first.getGid().intValue() <= 0) {
                            continue;
                        }
                        int gid = first.getGid().intValue();
                        if (firstValid == 0) {
                            firstValid = gid;
                        }
                        // Prefer Daily tab gift pack (s_t == 2) so DD_FP_DiscountSales opens directly onto it
                        Integer tab = first.getShowTab();
                        if (tab != null && tab.intValue() == 2) {
                            return gid;
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
            // fallback below
        }
        return firstValid > 0 ? firstValid : FALLBACK_GIFT_PACKAGE_JUMP_ID;
    }

    @RPCMethodAnnotation
    public RPCBatch5GameplayB.StormActionLotteryInfoResponse stormActionLotteryInfo(
            RequestContext context, RPCBatch5GameplayB.StormActionLotteryInfoRequest request) {
        UserInfo user = context.getUser();
        HurrOpLotteryResult res = Batch5GameplayBService.instance.queryHurrOpLotteryInfo(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch5GameplayB.StormActionLotteryInfoResponse resp =
                new RPCBatch5GameplayB.StormActionLotteryInfoResponse();
        resp.costItemGid = Integer.valueOf(res.costItemGid);
        resp.costItemCountPerAttack = Integer.valueOf(res.costItemCountPerAttack);
        resp.showRatios = Batch5GameplayBService.instance.buildHurrLotteryShowRatios();
        resp.willRewardCount = Integer.valueOf(res.willRewardCount);
        resp.jumpId = Integer.valueOf(resolveValidGiftPackageJumpId(user));
        resp.dayReward = Batch5GameplayBService.instance.toHurrLotteryDayRewardView(res);
        resp.needGuide = Boolean.valueOf(res.needGuide);
        resp.rewardShows = Batch5GameplayBService.instance.buildHurrLotteryRewardShows();
        resp.switchDraw = Batch5GameplayBService.instance.getHurrLotterySwitchDraws();
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch5GameplayB.StormActionLotteryDrawResponse stormActionLotteryDraw(
            RequestContext context, RPCBatch5GameplayB.StormActionLotteryDrawRequest request) {
        UserInfo user = context.getUser();
        int type = (request != null && request.type != null) ? request.type.intValue() : 1;
        int drawCount = (request != null && request.drawCount != null) ? request.drawCount.intValue() : 1;
        HurrOpLotteryResult res = Batch5GameplayBService.instance.drawHurrOpLottery(user, 0L, type, drawCount);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch5GameplayB.StormActionLotteryDrawResponse resp =
                new RPCBatch5GameplayB.StormActionLotteryDrawResponse();
        resp.dayReward = Batch5GameplayBService.instance.toHurrLotteryDayRewardView(res);
        resp.drawReward = Batch5GameplayBService.instance.toHurrLotteryDrawRewardView(res);
        resp.willRewardCount = Integer.valueOf(res.willRewardCount);
        resp.needGuide = Boolean.valueOf(res.needGuide);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch5GameplayB.StormActionLotteryRewardLogResponse stormActionLotteryRewardLog(
            RequestContext context, RPCBatch5GameplayB.StormActionLotteryRewardLogRequest request) {
        UserInfo user = context.getUser();
        HurrOpLotteryResult res = Batch5GameplayBService.instance.queryHurrOpLotteryLogs(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch5GameplayB.StormActionLotteryRewardLogResponse resp =
                new RPCBatch5GameplayB.StormActionLotteryRewardLogResponse();
        resp.logs = Batch5GameplayBService.instance.toHurrLotteryLogViews(res.logs);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch5GameplayB.StormActionLotteryTakeDayRewardResponse stormActionLotteryTakeDayReward(
            RequestContext context, RPCBatch5GameplayB.StormActionLotteryTakeDayRewardRequest request) {
        UserInfo user = context.getUser();
        HurrOpLotteryResult res = Batch5GameplayBService.instance.takeHurrOpLotteryDayReward(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch5GameplayB.StormActionLotteryTakeDayRewardResponse resp =
                new RPCBatch5GameplayB.StormActionLotteryTakeDayRewardResponse();
        resp.dayReward = Batch5GameplayBService.instance.toHurrLotteryDayRewardView(res);
        return resp;
    }

    // =========================================================================
    // 3. 3107 NumberFormation 4-in-1 (970009-970019, 970021, 970023, 970025-970026)
    // =========================================================================

    @RPCMethodAnnotation
    public RPCBatch5GameplayB.BingoDrawResponse bingoDraw(
            RequestContext context, RPCBatch5GameplayB.BingoDrawRequest request) {
        UserInfo user = context.getUser();
        int cnt = (request != null && request.count != null) ? request.count.intValue() : 1;
        NumberFormationResult res = Batch5GameplayBService.instance.bingoDraw(user, 0L, cnt);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch5GameplayB.BingoDrawResponse resp = new RPCBatch5GameplayB.BingoDrawResponse();
        resp.drawnList = new ArrayList<Integer>(res.drawnThisCall);
        // CRITICAL: Only return board when rolled over to a new round; otherwise null so client applies dl incrementally
        if (res.rolledToNewRound) {
            resp.board = Batch5GameplayBService.instance.toBingoBoardView(res.state);
        }
        resp.detail = Batch5GameplayBService.instance.toBingoDetailView(res.state);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch5GameplayB.BingoNextRoundResponse bingoNextRound(
            RequestContext context, RPCBatch5GameplayB.BingoNextRoundRequest request) {
        UserInfo user = context.getUser();
        NumberFormationResult res = Batch5GameplayBService.instance.bingoNextRound(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch5GameplayB.BingoNextRoundResponse resp = new RPCBatch5GameplayB.BingoNextRoundResponse();
        resp.board = Batch5GameplayBService.instance.toBingoBoardView(res.state);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch5GameplayB.BingoRewardResponse bingoReward(
            RequestContext context, RPCBatch5GameplayB.BingoRewardRequest request) {
        UserInfo user = context.getUser();
        int op = (request != null && request.op != null) ? request.op.intValue() : 1;
        int gid = (request != null && request.gid != null) ? request.gid.intValue() : 0;
        NumberFormationResult res = Batch5GameplayBService.instance.bingoReward(user, 0L, op, gid);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch5GameplayB.BingoRewardResponse resp = new RPCBatch5GameplayB.BingoRewardResponse();
        resp.rewards = res.grantedRewards;
        resp.detail = Batch5GameplayBService.instance.toBingoDetailView(res.state);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch5GameplayB.BingoRankResponse bingoRank(
            RequestContext context, RPCBatch5GameplayB.BingoRankRequest request) {
        UserInfo user = context.getUser();
        NumberFormationResult res = Batch5GameplayBService.instance.bingoRank(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch5GameplayB.BingoRankResponse resp = new RPCBatch5GameplayB.BingoRankResponse();
        resp.top100 = toRankUserViews(res.ranks);
        if (res.selfRank != null) {
            resp.selfRank = buildSafeUserSimple(res.selfRank.uid, res.selfRank.name, res.selfRank.rank, res.selfRank.score);
        }
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch5GameplayB.BingoRecordResponse bingoRecord(
            RequestContext context, RPCBatch5GameplayB.BingoRecordRequest request) {
        UserInfo user = context.getUser();
        NumberFormationResult res = Batch5GameplayBService.instance.bingoKingdomRecord(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch5GameplayB.BingoRecordResponse resp = new RPCBatch5GameplayB.BingoRecordResponse();
        resp.records = Batch5GameplayBService.instance.toKingdomRecordViews(res.kingdomRecords);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch5GameplayB.BingoPersonalRecordResponse bingoPersonalRecord(
            RequestContext context, RPCBatch5GameplayB.BingoPersonalRecordRequest request) {
        UserInfo user = context.getUser();
        NumberFormationResult res = Batch5GameplayBService.instance.bingoPersonalRecord(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch5GameplayB.BingoPersonalRecordResponse resp = new RPCBatch5GameplayB.BingoPersonalRecordResponse();
        resp.records = Batch5GameplayBService.instance.toPersonalRecordViews(res.personalRecords);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch5GameplayB.BingoAutoResponse bingoAuto(
            RequestContext context, RPCBatch5GameplayB.BingoAutoRequest request) {
        UserInfo user = context.getUser();
        NumberFormationResult res = Batch5GameplayBService.instance.bingoAuto(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch5GameplayB.BingoAutoResponse resp = new RPCBatch5GameplayB.BingoAutoResponse();
        resp.board = Batch5GameplayBService.instance.toBingoBoardView(res.state);
        resp.detail = Batch5GameplayBService.instance.toBingoDetailView(res.state);
        resp.itemCount = Integer.valueOf(res.autoItemUsed);
        resp.results = Batch5GameplayBService.instance.toAutoResultViews(res.autoResults);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch5GameplayB.BingoMaybeNumbersResponse bingoMaybeNumbers(
            RequestContext context, RPCBatch5GameplayB.BingoMaybeNumbersRequest request) {
        UserInfo user = context.getUser();
        NumberFormationResult res = Batch5GameplayBService.instance.bingoMaybeNumbers(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch5GameplayB.BingoMaybeNumbersResponse resp = new RPCBatch5GameplayB.BingoMaybeNumbersResponse();
        resp.maybeNumbers = new ArrayList<Integer>(res.maybeNumbers);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch5GameplayB.BingoRewardConfResponse bingoRewardConf(
            RequestContext context, RPCBatch5GameplayB.BingoRewardConfRequest request) {
        RPCBatch5GameplayB.BingoRewardConfResponse resp = new RPCBatch5GameplayB.BingoRewardConfResponse();
        resp.confs = Batch5GameplayBService.instance.buildBingoRewardConfs();
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch5GameplayB.BingoTutorialRewardsResponse bingoTutorialRewards(
            RequestContext context, RPCBatch5GameplayB.BingoTutorialRewardsRequest request) {
        UserInfo user = context.getUser();
        NumberFormationResult res = Batch5GameplayBService.instance.bingoTutorialRewards(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch5GameplayB.BingoTutorialRewardsResponse resp = new RPCBatch5GameplayB.BingoTutorialRewardsResponse();
        resp.rewards = res.grantedRewards;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch5GameplayB.BingoActivateUpgradeCardResponse bingoActivateUpgradeCard(
            RequestContext context, RPCBatch5GameplayB.BingoActivateUpgradeCardRequest request) {
        UserInfo user = context.getUser();
        NumberFormationResult res = Batch5GameplayBService.instance.bingoActivateUpgradeCard(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch5GameplayB.BingoActivateUpgradeCardResponse resp =
                new RPCBatch5GameplayB.BingoActivateUpgradeCardResponse();
        resp.board = Batch5GameplayBService.instance.toBingoBoardView(res.state);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch5GameplayB.DoubleBpRewardResponse doubleBpReward(
            RequestContext context, RPCBatch5GameplayB.DoubleBpRewardRequest request) {
        UserInfo user = context.getUser();
        int opType = (request != null && request.opType != null) ? request.opType.intValue() : 1;
        int gid = (request != null && request.gid != null) ? request.gid.intValue() : 0;
        // Unify actId with all Bingo RPCs (0L -> DEFAULT_NUMBER_FORMATION_ACT_ID) so state never splits across rows
        NumberFormationResult res = Batch5GameplayBService.instance.doubleBpReward(user, 0L, opType, gid);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch5GameplayB.DoubleBpRewardResponse resp = new RPCBatch5GameplayB.DoubleBpRewardResponse();
        resp.rewards = res.grantedRewards;
        resp.confs = Batch5GameplayBService.instance.toDoubleBpTierViews(res.state);
        resp.tasks = Batch5GameplayBService.instance.toDoubleBpTaskViews(res.state);
        resp.exp = Integer.valueOf(res.state.score);
        resp.canDrawRwTime = Integer.valueOf(
                Batch5GameplayBService.instance.toCombinedDoubleBpView(res.state).canDrawRwTime);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch5GameplayB.ExchangeShopBuyResponse exchangeShopBuy(
            RequestContext context, RPCBatch5GameplayB.ExchangeShopBuyRequest request) {
        UserInfo user = context.getUser();
        int id = (request != null && request.id != null) ? request.id.intValue() : 0;
        int num = (request != null && request.num != null) ? request.num.intValue() : 1;
        NumberFormationResult res = Batch5GameplayBService.instance.exchangeShopBuy(user, 0L, id, num);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch5GameplayB.ExchangeShopBuyResponse resp = new RPCBatch5GameplayB.ExchangeShopBuyResponse();
        resp.rewards = res.grantedRewards;
        resp.limits = Batch5GameplayBService.instance.toExchangeShopLimitsFlat(res.state);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch5GameplayB.TakeLatticeRewardsResponse takeLatticeRewards(
            RequestContext context, RPCBatch5GameplayB.TakeLatticeRewardsRequest request) {
        UserInfo user = context.getUser();
        Integer gridIndex = (request != null) ? request.gridIndex : null;
        Integer boxGid = (request != null) ? request.boxGid : null;
        NumberFormationResult res = Batch5GameplayBService.instance.takeLatticeRewards(user, 0L, gridIndex, boxGid);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch5GameplayB.TakeLatticeRewardsResponse resp = new RPCBatch5GameplayB.TakeLatticeRewardsResponse();
        resp.rewards = res.grantedRewards;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch5GameplayB.CombinedActPanelResponse combinedActPanel(
            RequestContext context, RPCBatch5GameplayB.CombinedActPanelRequest request) {
        UserInfo user = context.getUser();
        // Unify actId with BingoTutorialRewards / BingoDraw (0L -> DEFAULT_NUMBER_FORMATION_ACT_ID)
        // so tutorialRewards (t_r) and bingo progress reflect immediately on repeat panel opens
        NumberFormationResult res = Batch5GameplayBService.instance.queryCombinedActPanel(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch5GameplayB.CombinedActPanelResponse resp = new RPCBatch5GameplayB.CombinedActPanelResponse();
        resp.bingo = Batch5GameplayBService.instance.toCombinedBingoView(res.state);
        resp.doubleBp = Batch5GameplayBService.instance.toCombinedDoubleBpView(res.state);
        resp.exchangeShop = Batch5GameplayBService.instance.toCombinedExchangeShopView(res.state);
        resp.lattice = Batch5GameplayBService.instance.toCombinedLatticeView(res.state);
        resp.closeTime = Long.valueOf(res.closeTime);
        return resp;
    }

    // =========================================================================
    // 4. 3105 TDArena (830416 - 830431)
    // =========================================================================

    @RPCMethodAnnotation
    public RPCBatch5GameplayB.TowerDefenceArenaQueryUserDataResponse towerDefenceArenaQueryUserData(
            RequestContext context, RPCBatch5GameplayB.TowerDefenceArenaQueryUserDataRequest request) {
        UserInfo user = context.getUser();
        TDArenaResult res = Batch5GameplayBService.instance.queryTdArenaUserData(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch5GameplayB.TowerDefenceArenaQueryUserDataResponse resp =
                new RPCBatch5GameplayB.TowerDefenceArenaQueryUserDataResponse();
        resp.record = Integer.valueOf(res.state.bestScore);
        resp.lastWave = Integer.valueOf(res.state.currentWave);
        resp.weekMaxScore = Integer.valueOf(res.state.weekMaxScore);
        resp.weekRank = Integer.valueOf(res.weekRank);
        resp.lastWeekRank = Integer.valueOf(res.state.lastWeekRank);
        resp.lastWeekScore = Integer.valueOf(res.state.lastWeekScore);
        resp.skipFightScore = Integer.valueOf(0);
        resp.skipFightCoin = Integer.valueOf(0);
        resp.bpTip = Integer.valueOf(Batch5GameplayBService.instance.countTdArenaBpTip(res.state)
                + Batch5GameplayBService.instance.countTdArenaTaskTip(res.state));
        resp.challengeCosts = Batch5GameplayBService.TD_ARENA_CHALLENGE_COSTS;
        resp.buyCursor = Integer.valueOf(res.state.buyCursor);
        resp.surpriseBossClaimed = Integer.valueOf(
                res.state.sbClaimedDate != null && !res.state.sbClaimedDate.isEmpty() ? 1 : 0);
        resp.towerSkins = Batch5GameplayBService.instance.toTdArenaTowerSkinViews(res.state);
        resp.top3 = toRankUserViews(res.top3);
        resp.rankScoreLimit = Integer.valueOf(Batch5GameplayBService.TD_ARENA_RANK_SCORE_LIMIT);
        resp.rankRewards = Batch5GameplayBService.instance.buildTdArenaRankRewards();
        resp.reviveCount = Integer.valueOf(res.state.reviveCoins);
        resp.leftCount = Integer.valueOf(res.state.leftChallenges);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch5GameplayB.TowerDefenceArenaStartWaveResponse towerDefenceArenaStartWave(
            RequestContext context, RPCBatch5GameplayB.TowerDefenceArenaStartWaveRequest request) {
        UserInfo user = context.getUser();
        boolean cont = (request != null && request.continueGame != null) && request.continueGame.booleanValue();
        List<Integer> bornItems = (request != null) ? request.bornItemData : null;
        TDArenaResult res = Batch5GameplayBService.instance.startTdArenaWave(user, 0L, cont, bornItems);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch5GameplayB.TowerDefenceArenaStartWaveResponse resp =
                new RPCBatch5GameplayB.TowerDefenceArenaStartWaveResponse();
        resp.key = res.state.currentKey;
        resp.gameData = Batch5GameplayBService.instance.toTdArenaGameView(res.state);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch5GameplayB.TowerDefenceArenaWaveFinishedResponse towerDefenceArenaWaveFinished(
            RequestContext context, RPCBatch5GameplayB.TowerDefenceArenaWaveFinishedRequest request) {
        UserInfo user = context.getUser();
        String key = (request != null) ? request.key : "";
        String summary = (request != null) ? request.summary : "";
        boolean win = (request != null && request.win != null) && request.win.booleanValue();
        boolean hasRefresh = (request != null && request.hasRefresh != null) && request.hasRefresh.booleanValue();
        String checksum = (request != null) ? request.checksum : "";
        TDArenaResult res = Batch5GameplayBService.instance.finishTdArenaWave(
                user, 0L, key, summary, win, hasRefresh, checksum);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch5GameplayB.TowerDefenceArenaWaveFinishedResponse resp =
                new RPCBatch5GameplayB.TowerDefenceArenaWaveFinishedResponse();
        resp.finished = Boolean.valueOf(res.finished);
        if (res.finished) {
            resp.coin = Integer.valueOf(res.coinEarned);
            resp.finalScore = Integer.valueOf(res.finalScore);
            resp.surpriseBossHas = Integer.valueOf(1);
            resp.surpriseBossKilled = Integer.valueOf(res.state.sbKilled ? 1 : 0);
            resp.surpriseBossClaimed = Integer.valueOf(
                    res.state.sbClaimedDate != null && !res.state.sbClaimedDate.isEmpty() ? 1 : 0);
        } else {
            resp.key = res.state.currentKey;
            resp.gameData = Batch5GameplayBService.instance.toTdArenaGameView(res.state);
        }
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch5GameplayB.TowerDefenceArenaReviveResponse towerDefenceArenaRevive(
            RequestContext context, RPCBatch5GameplayB.TowerDefenceArenaReviveRequest request) {
        UserInfo user = context.getUser();
        TDArenaResult res = Batch5GameplayBService.instance.reviveTdArena(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch5GameplayB.TowerDefenceArenaReviveResponse resp =
                new RPCBatch5GameplayB.TowerDefenceArenaReviveResponse();
        resp.key = res.state.currentKey;
        resp.gameData = Batch5GameplayBService.instance.toTdArenaGameView(res.state);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch5GameplayB.TowerDefenceArenaQueryBpResponse towerDefenceArenaQueryBp(
            RequestContext context, RPCBatch5GameplayB.TowerDefenceArenaQueryBpRequest request) {
        UserInfo user = context.getUser();
        TDArenaResult res = Batch5GameplayBService.instance.queryTdArenaBp(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch5GameplayB.TowerDefenceArenaQueryBpResponse resp =
                new RPCBatch5GameplayB.TowerDefenceArenaQueryBpResponse();
        resp.unlock = Integer.valueOf(res.state.bpBought ? 1 : 0);
        resp.score = Integer.valueOf(res.state.bpScore);
        resp.bpStages = Batch5GameplayBService.instance.toTdArenaBpStageViews(res.state);
        resp.unclaimedGachaCount = Integer.valueOf(
                Batch5GameplayBService.instance.getTdArenaBpUnclaimedGachaCount(res.state));
        resp.bpGachaRewards = Batch5GameplayBService.instance.buildTdArenaBpGachaRewards();
        resp.specialShowTop = Batch5GameplayBService.instance.buildTdArenaBpSpecialTop();
        resp.specialShowIcon = Batch5GameplayBService.instance.buildTdArenaBpSpecialIcon();
        resp.taskDoubleReward = Batch5GameplayBService.instance.buildTdArenaBpTaskDouble();
        resp.bpTip = Integer.valueOf(Batch5GameplayBService.instance.countTdArenaBpTip(res.state));
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch5GameplayB.TowerDefenceArenaBpRewardResponse towerDefenceArenaBpReward(
            RequestContext context, RPCBatch5GameplayB.TowerDefenceArenaBpRewardRequest request) {
        UserInfo user = context.getUser();
        TDArenaResult res = Batch5GameplayBService.instance.claimTdArenaBpReward(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch5GameplayB.TowerDefenceArenaBpRewardResponse resp =
                new RPCBatch5GameplayB.TowerDefenceArenaBpRewardResponse();
        resp.bpStages = Batch5GameplayBService.instance.toTdArenaBpStageViews(res.state);
        resp.rewards = res.grantedRewards;
        resp.unclaimedGachaCount = Integer.valueOf(
                Batch5GameplayBService.instance.getTdArenaBpUnclaimedGachaCount(res.state));
        resp.bpTip = Integer.valueOf(Batch5GameplayBService.instance.countTdArenaBpTip(res.state));
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch5GameplayB.TowerDefenceArenaQueryTaskResponse towerDefenceArenaQueryTask(
            RequestContext context, RPCBatch5GameplayB.TowerDefenceArenaQueryTaskRequest request) {
        UserInfo user = context.getUser();
        TDArenaResult res = Batch5GameplayBService.instance.queryTdArenaTask(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch5GameplayB.TowerDefenceArenaQueryTaskResponse resp =
                new RPCBatch5GameplayB.TowerDefenceArenaQueryTaskResponse();
        resp.taskList = Batch5GameplayBService.instance.toTdArenaTaskViews(res.state);
        resp.taskTip = Integer.valueOf(Batch5GameplayBService.instance.countTdArenaTaskTip(res.state));
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch5GameplayB.TowerDefenceArenaTaskRewardResponse towerDefenceArenaTaskReward(
            RequestContext context, RPCBatch5GameplayB.TowerDefenceArenaTaskRewardRequest request) {
        UserInfo user = context.getUser();
        int tid = (request != null && request.taskId != null) ? request.taskId.intValue() : 0;
        TDArenaResult res = Batch5GameplayBService.instance.claimTdArenaTaskReward(user, 0L, tid);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch5GameplayB.TowerDefenceArenaTaskRewardResponse resp =
                new RPCBatch5GameplayB.TowerDefenceArenaTaskRewardResponse();
        resp.taskList = Batch5GameplayBService.instance.toTdArenaTaskViews(res.state);
        resp.taskId = Integer.valueOf(res.claimedTaskId);
        resp.bonusScore = Integer.valueOf(res.addedBpScore);
        resp.rewards = res.grantedRewards;
        resp.taskTip = Integer.valueOf(Batch5GameplayBService.instance.countTdArenaTaskTip(res.state));
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch5GameplayB.TowerDefenceArenaQueryOrdnanceShopResponse towerDefenceArenaQueryOrdnanceShop(
            RequestContext context, RPCBatch5GameplayB.TowerDefenceArenaQueryOrdnanceShopRequest request) {
        UserInfo user = context.getUser();
        TDArenaResult res = Batch5GameplayBService.instance.queryTdArenaOrdnanceShop(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch5GameplayB.TowerDefenceArenaQueryOrdnanceShopResponse resp =
                new RPCBatch5GameplayB.TowerDefenceArenaQueryOrdnanceShopResponse();
        resp.refreshCount = Integer.valueOf(res.state.shopRefreshCount);
        resp.leftRefreshTime = Integer.valueOf(res.state.shopNextRefreshTime);
        resp.shopItems = Batch5GameplayBService.instance.toTdOrdnanceShopItemViews(res.state);
        resp.userItems = Batch5GameplayBService.instance.toTdOrdnanceUserItemViews(res.state);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch5GameplayB.TowerDefenceArenaRefreshOrdnanceShopResponse towerDefenceArenaRefreshOrdnanceShop(
            RequestContext context, RPCBatch5GameplayB.TowerDefenceArenaRefreshOrdnanceShopRequest request) {
        UserInfo user = context.getUser();
        TDArenaResult res = Batch5GameplayBService.instance.refreshTdArenaOrdnanceShop(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch5GameplayB.TowerDefenceArenaRefreshOrdnanceShopResponse resp =
                new RPCBatch5GameplayB.TowerDefenceArenaRefreshOrdnanceShopResponse();
        resp.refreshCount = Integer.valueOf(res.state.shopRefreshCount);
        resp.shopItems = Batch5GameplayBService.instance.toTdOrdnanceShopItemViews(res.state);
        resp.userItems = Batch5GameplayBService.instance.toTdOrdnanceUserItemViews(res.state);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch5GameplayB.TowerDefenceArenaBuyOrdnanceShopResponse towerDefenceArenaBuyOrdnanceShop(
            RequestContext context, RPCBatch5GameplayB.TowerDefenceArenaBuyOrdnanceShopRequest request) {
        UserInfo user = context.getUser();
        int idx = (request != null && request.index != null) ? request.index.intValue() : -1;
        TDArenaResult res = Batch5GameplayBService.instance.buyTdArenaOrdnanceShop(user, 0L, idx);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch5GameplayB.TowerDefenceArenaBuyOrdnanceShopResponse resp =
                new RPCBatch5GameplayB.TowerDefenceArenaBuyOrdnanceShopResponse();
        resp.shopItems = Batch5GameplayBService.instance.toTdOrdnanceShopItemViews(res.state);
        resp.userItems = Batch5GameplayBService.instance.toTdOrdnanceUserItemViews(res.state);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch5GameplayB.TowerDefenceArenaBuyChallengeResponse towerDefenceArenaBuyChallenge(
            RequestContext context, RPCBatch5GameplayB.TowerDefenceArenaBuyChallengeRequest request) {
        UserInfo user = context.getUser();
        TDArenaResult res = Batch5GameplayBService.instance.buyTdArenaChallenge(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch5GameplayB.TowerDefenceArenaBuyChallengeResponse resp =
                new RPCBatch5GameplayB.TowerDefenceArenaBuyChallengeResponse();
        resp.leftCount = Integer.valueOf(res.state.leftChallenges);
        resp.buyCursor = Integer.valueOf(res.state.buyCursor);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch5GameplayB.TowerDefenceArenaQueryRankResponse towerDefenceArenaQueryRank(
            RequestContext context, RPCBatch5GameplayB.TowerDefenceArenaQueryRankRequest request) {
        UserInfo user = context.getUser();
        TDArenaResult res = Batch5GameplayBService.instance.queryTdArenaRank(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch5GameplayB.TowerDefenceArenaQueryRankResponse resp =
                new RPCBatch5GameplayB.TowerDefenceArenaQueryRankResponse();
        resp.ranks = toRankUserViews(res.ranks);
        if (res.selfRank != null) {
            resp.selfRank = buildSafeUserSimple(res.selfRank.uid, res.selfRank.name, res.selfRank.rank, res.selfRank.score);
        }
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch5GameplayB.TowerDefenceArenaFrameUploadResponse towerDefenceArenaFrameUpload(
            RequestContext context, RPCBatch5GameplayB.TowerDefenceArenaFrameUploadRequest request) {
        UserInfo user = context.getUser();
        int wave = (request != null && request.wave != null) ? request.wave.intValue() : 0;
        int hp = (request != null && request.hp != null) ? request.hp.intValue() : 0;
        int money = (request != null && request.money != null) ? request.money.intValue() : 0;
        int kt = (request != null && request.killTotal != null) ? request.killTotal.intValue() : 0;
        int bu = (request != null && request.bombUsed != null) ? request.bombUsed.intValue() : 0;
        int sc = (request != null && request.score != null) ? request.score.intValue() : 0;
        Batch5GameplayBService.instance.uploadTdArenaFrame(user, 0L, wave, hp, money, kt, bu, sc);
        return new RPCBatch5GameplayB.TowerDefenceArenaFrameUploadResponse();
    }

    @RPCMethodAnnotation
    public RPCBatch5GameplayB.TowerDefenceArenaOpUploadResponse towerDefenceArenaOpUpload(
            RequestContext context, RPCBatch5GameplayB.TowerDefenceArenaOpUploadRequest request) {
        UserInfo user = context.getUser();
        int wave = (request != null && request.wave != null) ? request.wave.intValue() : 0;
        String op = (request != null && request.op != null) ? request.op : "";
        int type = (request != null && request.type != null) ? request.type.intValue() : 0;
        int lv = (request != null && request.level != null) ? request.level.intValue() : 0;
        Batch5GameplayBService.instance.uploadTdArenaOp(user, 0L, wave, op, type, lv);
        return new RPCBatch5GameplayB.TowerDefenceArenaOpUploadResponse();
    }

    @RPCMethodAnnotation
    public RPCBatch5GameplayB.TowerDefenceArenaQueryPredictRankResponse towerDefenceArenaQueryPredictRank(
            RequestContext context, RPCBatch5GameplayB.TowerDefenceArenaQueryPredictRankRequest request) {
        UserInfo user = context.getUser();
        int score = (request != null && request.score != null) ? request.score.intValue() : 0;
        TDArenaResult res = Batch5GameplayBService.instance.queryTdArenaPredictRank(user, 0L, score);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch5GameplayB.TowerDefenceArenaQueryPredictRankResponse resp =
                new RPCBatch5GameplayB.TowerDefenceArenaQueryPredictRankResponse();
        resp.rank = Integer.valueOf(res.predictRank);
        return resp;
    }
}
