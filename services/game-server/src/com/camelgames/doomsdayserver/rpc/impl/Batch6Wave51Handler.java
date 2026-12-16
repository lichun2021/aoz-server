package com.camelgames.doomsdayserver.rpc.impl;

import java.util.ArrayList;
import java.util.List;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service;
import com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.AllianceDuelResult;
import com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.AllianceDuelState;
import com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.AllianceIdentity;
import com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.AncientWarResult;
import com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.OccupiedWarResult;
import com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.OccupiedWarState;
import com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.RankRow;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave51;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWEnd;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWSyncTerriScore;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWUpdateUserData;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewRankUserInfo;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCErrorType;

/**
 * AOZ 1.3.885 Phase 5 Wave 5.1 Official RPC Handler (32 actions, ZERO collisions).
 *
 * Modules:
 *   1. 3085 AllianceDuel (联盟对决):         10 new actions (971150-971153, 971155, 971159-971163)
 *   2. 3057 OccupiedWar (地格争夺):          3 missing game-server handlers (930145, 930169, 930174)
 *      NOTE: The other 33 SW* actions (930139-930144, 930146-930168, 930170-930173, 930179,
 *      930182-930183) remain in SurvivalWarHandler and 930176 remains in ChatHandler — ZERO duplicates!
 *   3. 3071 CarnivalAncientWar (远古大陆狂欢): 19 new actions (500002-500004, 500006-500014,
 *      500016-500017, 500019, 500023, 500028, 500033-500034)
 */
@RPCAnnotation
public class Batch6Wave51Handler {

    private ViewUserSimple buildSafeUserSimple(long uid, String fallbackName, int serverId,
                                               long alliId, String alliShort, String alliFull,
                                               int rankIndex, long rankScore) {
        ViewUserSimple vus = null;
        try {
            if (ViewService.instance != null && uid > 0L && uid < 9000000L) {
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
        if (vus.id == null) vus.id = Long.valueOf(uid);
        if (vus.name == null || vus.name.isEmpty()) {
            vus.name = (fallbackName != null && !fallbackName.isEmpty()) ? fallbackName : ("Commander#" + uid);
        }
        if (serverId > 0) {
            vus.serverId = Integer.valueOf(serverId);
        } else if (vus.serverId == null || vus.serverId.intValue() <= 0) {
            vus.serverId = Integer.valueOf(ConstantConfig.server_id > 0 ? ConstantConfig.server_id : 1);
        }
        if (vus.allianceId == null || vus.allianceId.longValue() <= 0L) {
            vus.allianceId = Long.valueOf(alliId);
        }
        if (vus.allianceShortName == null || vus.allianceShortName.isEmpty()) {
            vus.allianceShortName = alliShort != null ? alliShort : "";
        }
        if (vus.allianceFullName == null || vus.allianceFullName.isEmpty()) {
            vus.allianceFullName = alliFull != null ? alliFull : "";
        }
        if (vus.x == null) vus.x = Integer.valueOf(0);
        if (vus.y == null) vus.y = Integer.valueOf(0);
        vus.commonRankIndex = Integer.valueOf(rankIndex);
        vus.commnRankScore = Long.valueOf(rankScore);
        vus.rankScore = Integer.valueOf((rankScore > Integer.MAX_VALUE) ? Integer.MAX_VALUE : (int) rankScore);
        return vus;
    }

    private ViewRankUserInfo buildRankUserInfo(long id, List<RankRow> rows, RankRow self) {
        ViewRankUserInfo info = new ViewRankUserInfo();
        info.id = id;
        info.timestamp = (int) (System.currentTimeMillis() / 1000L);
        info.ranks = new ArrayList<ViewUserSimple>();
        if (rows != null) {
            for (RankRow rr : rows) {
                info.ranks.add(buildSafeUserSimple(
                        rr.uid, rr.name, rr.serverId, rr.allianceId,
                        rr.allianceShortName, rr.allianceFullName, rr.rank, rr.score));
            }
        }
        if (self != null) {
            info.info = buildSafeUserSimple(
                    self.uid, self.name, self.serverId, self.allianceId,
                    self.allianceShortName, self.allianceFullName, self.rank, self.score);
        }
        return info;
    }

    private RPCBatch6Wave51.ViewAllianceDuelPair buildAllianceDuelPair(
            UserInfo user, AllianceDuelState s, AllianceIdentity myAlli,
            int dayIdx, long myScore, long enemyScore, long winnerId, long startSec, long endSec) {
        RPCBatch6Wave51.ViewAllianceDuelPair pair = new RPCBatch6Wave51.ViewAllianceDuelPair();
        pair.winnerAllianceId = Long.valueOf(winnerId);

        int myWins = Batch6Wave51Service.instance.countAllianceDuelWins(s, s.allianceId);
        int enemyWins = Batch6Wave51Service.instance.countAllianceDuelWins(s, s.enemyAllianceId);

        RPCBatch6Wave51.ViewAllianceDuelAllianceEntry left = new RPCBatch6Wave51.ViewAllianceDuelAllianceEntry();
        left.id = Integer.valueOf(dayIdx);
        left.startTime = Long.valueOf(startSec);
        left.endTime = Long.valueOf(endSec);
        left.totalScore = Long.valueOf(myScore);
        left.winCount = Integer.valueOf(myWins);
        left.alliance = Batch6Wave51Service.instance.buildMyAlliBrief(myAlli, winnerId);
        left.mvp = buildSafeUserSimple(
                user.getId(), user.getName(), myAlli.serverId,
                myAlli.allianceId, myAlli.shortName, myAlli.name, 1, myScore);

        RPCBatch6Wave51.ViewAllianceDuelAllianceEntry right = new RPCBatch6Wave51.ViewAllianceDuelAllianceEntry();
        right.id = Integer.valueOf(dayIdx);
        right.startTime = Long.valueOf(startSec);
        right.endTime = Long.valueOf(endSec);
        right.totalScore = Long.valueOf(enemyScore);
        right.winCount = Integer.valueOf(enemyWins);
        right.alliance = Batch6Wave51Service.instance.buildEnemyAlliBrief(s, winnerId);
        right.mvp = buildSafeUserSimple(
                9901001L, "Vanguard_Prime", s.enemyServerId,
                s.enemyAllianceId, s.enemyAllianceShort, s.enemyAllianceName, 1, enemyScore);

        pair.alliances.add(left);
        pair.alliances.add(right);
        return pair;
    }

    // =========================================================================
    // 1. 3085 AllianceDuel (10 actions: 971150-971153, 971155, 971159-971163)
    // =========================================================================

    @RPCMethodAnnotation
    public RPCBatch6Wave51.AllianceDuelInfoResponse allianceDuelInfo(
            RequestContext context, RPCBatch6Wave51.AllianceDuelInfoRequest request) {
        UserInfo user = context.getUser();
        AllianceDuelResult res = Batch6Wave51Service.instance.queryAllianceDuelInfo(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        AllianceDuelState s = res.state;
        AllianceIdentity myAlli = res.myAlliance;
        long now = System.currentTimeMillis() / 1000L;
        long dayStart = now - 3600L;
        long dayEnd = now + 82800L;
        int activeBoxDay = Batch6Wave51Service.instance.getAllianceDuelActiveBoxDay(s);
        long overallWinner = Batch6Wave51Service.instance.resolveAllianceDuelOverallWinner(s);

        RPCBatch6Wave51.ViewAllianceDuelDayInfo dayInfo = new RPCBatch6Wave51.ViewAllianceDuelDayInfo();
        dayInfo.id = Integer.valueOf(s.currentDay);
        dayInfo.startTime = Long.valueOf(dayStart);
        dayInfo.endTime = Long.valueOf(dayEnd);
        dayInfo.duelInfo = buildAllianceDuelPair(
                user, s, myAlli, activeBoxDay, s.allianceScore, s.enemyScore, overallWinner, dayStart, dayEnd);
        dayInfo.boxes = Batch6Wave51Service.instance.buildAllianceDuelBoxes(s, activeBoxDay);
        dayInfo.tasks = Batch6Wave51Service.instance.buildAllianceDuelTasks(activeBoxDay);

        List<RPCBatch6Wave51.ViewAllianceDuelWeekDay> weekList = new ArrayList<RPCBatch6Wave51.ViewAllianceDuelWeekDay>();
        for (int d = 1; d <= Batch6Wave51Service.AD_TOTAL_THEME_DAYS; d++) {
            RPCBatch6Wave51.ViewAllianceDuelWeekDay wd = new RPCBatch6Wave51.ViewAllianceDuelWeekDay();
            long wStart = dayStart + (d - activeBoxDay) * 86400L;
            long wEnd = wStart + 86400L;
            wd.id = Integer.valueOf(d);
            wd.startTime = Long.valueOf(wStart);
            wd.endTime = Long.valueOf(wEnd);
            long dMy = s.dayAllianceScores.containsKey(d) ? s.dayAllianceScores.get(d).longValue() : 0L;
            long dEn = s.dayEnemyScores.containsKey(d) ? s.dayEnemyScores.get(d).longValue() : 0L;
            long dWin = s.dayWinners.containsKey(d) ? s.dayWinners.get(d).longValue() : 0L;
            wd.duelInfo = buildAllianceDuelPair(user, s, myAlli, d, dMy, dEn, dWin, wStart, wEnd);
            wd.tasks = Batch6Wave51Service.instance.buildAllianceDuelTasks(d);
            weekList.add(wd);
        }

        boolean hasClaimableBox = false;
        for (RPCBatch6Wave51.ViewAllianceDuelBox box : dayInfo.boxes) {
            if (box.status != null && box.status.intValue() == 1) {
                hasClaimableBox = true;
                break;
            }
        }

        RPCBatch6Wave51.AllianceDuelInfoResponse resp = new RPCBatch6Wave51.AllianceDuelInfoResponse();
        resp.dayInfo = dayInfo;
        resp.weekInfo = weekList;
        resp.finalShowRewardIndex = Integer.valueOf(1);
        resp.finalShowRewardStatus = Integer.valueOf(
                Batch6Wave51Service.instance.computeAllianceDuelFinalRewardStatus(s));
        resp.canJoin = Boolean.TRUE;
        resp.userScore = Long.valueOf(Batch6Wave51Service.instance.getAllianceDuelDayUserScore(s, activeBoxDay));
        resp.enemyAlliX = Integer.valueOf(s.crossX > 0 ? s.crossX : Batch6Wave51Service.AD_DEFAULT_ENEMY_X);
        resp.enemyAlliY = Integer.valueOf(s.crossY > 0 ? s.crossY : Batch6Wave51Service.AD_DEFAULT_ENEMY_Y);
        resp.popBubble = Boolean.valueOf(hasClaimableBox);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch6Wave51.QueryAllianceDuelRankResponse queryAllianceDuelRank(
            RequestContext context, RPCBatch6Wave51.QueryAllianceDuelRankRequest request) {
        UserInfo user = context.getUser();
        int type = (request != null && request.type != null) ? request.type.intValue() : 0;
        AllianceDuelResult res = Batch6Wave51Service.instance.queryAllianceDuelRank(user, 0L, type);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave51.QueryAllianceDuelRankResponse resp = new RPCBatch6Wave51.QueryAllianceDuelRankResponse();
        resp.userScore = Long.valueOf(type <= 0
                ? res.state.userScore
                : Batch6Wave51Service.instance.getAllianceDuelDayUserScore(res.state, type));
        resp.allianceScore = Long.valueOf(res.state.allianceScore);
        resp.rank = buildRankUserInfo(type, res.ranks, res.selfRank);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch6Wave51.RewardAllianceDuelBoxResponse rewardAllianceDuelBox(
            RequestContext context, RPCBatch6Wave51.RewardAllianceDuelBoxRequest request) {
        UserInfo user = context.getUser();
        int stageType = (request != null && request.type != null) ? request.type.intValue() : 0;
        int boxId = (request != null && request.boxId != null) ? request.boxId.intValue() : 1;
        AllianceDuelResult res = Batch6Wave51Service.instance.claimAllianceDuelBox(user, 0L, stageType, boxId);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        int day = (stageType >= 1 && stageType <= Batch6Wave51Service.AD_TOTAL_THEME_DAYS)
                ? stageType
                : Batch6Wave51Service.instance.getAllianceDuelActiveBoxDay(res.state);
        RPCBatch6Wave51.RewardAllianceDuelBoxResponse resp = new RPCBatch6Wave51.RewardAllianceDuelBoxResponse();
        resp.boxes = Batch6Wave51Service.instance.buildAllianceDuelBoxes(res.state, day);
        resp.rewards = res.grantedRewards;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch6Wave51.ADWarCrossJoinResponse adWarCrossJoin(
            RequestContext context, RPCBatch6Wave51.ADWarCrossJoinRequest request) {
        UserInfo user = context.getUser();
        int x = (request != null && request.x != null) ? request.x.intValue() : Batch6Wave51Service.AD_DEFAULT_ENEMY_X;
        int y = (request != null && request.y != null) ? request.y.intValue() : Batch6Wave51Service.AD_DEFAULT_ENEMY_Y;
        int sid = (request != null && request.serverId != null) ? request.serverId.intValue() : 0;
        boolean um = (request != null && request.useMojo != null) && request.useMojo.booleanValue();
        AllianceDuelResult res = Batch6Wave51Service.instance.adWarCrossJoin(user, 0L, x, y, sid, um);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave51.ADWarCrossJoinResponse resp = new RPCBatch6Wave51.ADWarCrossJoinResponse();
        resp.x = Integer.valueOf(res.state.crossX);
        resp.y = Integer.valueOf(res.state.crossY);
        resp.serverId = Integer.valueOf(res.state.crossServerId);
        resp.joined = Boolean.valueOf(res.state.crossJoined);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch6Wave51.ADWarCrossLeaveResponse adWarCrossLeave(
            RequestContext context, RPCBatch6Wave51.ADWarCrossLeaveRequest request) {
        UserInfo user = context.getUser();
        AllianceDuelResult res = Batch6Wave51Service.instance.adWarCrossLeave(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave51.ADWarCrossLeaveResponse resp = new RPCBatch6Wave51.ADWarCrossLeaveResponse();
        resp.left = Boolean.TRUE;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch6Wave51.ADWarHospitalHarvestResponse adWarHospitalHarvest(
            RequestContext context, RPCBatch6Wave51.ADWarHospitalHarvestRequest request) {
        UserInfo user = context.getUser();
        AllianceDuelResult res = Batch6Wave51Service.instance.adWarHospitalHarvest(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave51.ADWarHospitalHarvestResponse resp = new RPCBatch6Wave51.ADWarHospitalHarvestResponse();
        resp.hospital = Batch6Wave51Service.instance.toAllianceDuelHospitalView(res.state);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch6Wave51.ADWarHospitalHealResponse adWarHospitalHeal(
            RequestContext context, RPCBatch6Wave51.ADWarHospitalHealRequest request) {
        UserInfo user = context.getUser();
        List<Integer> prods = (request != null) ? request.productionsList : null;
        boolean direct = (request != null && request.directComplete != null) && request.directComplete.booleanValue();
        AllianceDuelResult res = Batch6Wave51Service.instance.adWarHospitalHeal(user, 0L, prods, direct);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave51.ADWarHospitalHealResponse resp = new RPCBatch6Wave51.ADWarHospitalHealResponse();
        resp.hospital = Batch6Wave51Service.instance.toAllianceDuelHospitalView(res.state);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch6Wave51.ADWarHospitalSpeedupResponse adWarHospitalSpeedup(
            RequestContext context, RPCBatch6Wave51.ADWarHospitalSpeedupRequest request) {
        UserInfo user = context.getUser();
        boolean um = (request != null && request.useMojo != null) && request.useMojo.booleanValue();
        int gid = (request != null && request.gid != null) ? request.gid.intValue() : 0;
        int lvl = (request != null && request.level != null) ? request.level.intValue() : 0;
        int cnt = (request != null && request.count != null) ? request.count.intValue() : 1;
        List<Integer> sui = (request != null) ? request.speedUpItems : null;
        AllianceDuelResult res = Batch6Wave51Service.instance.adWarHospitalSpeedup(user, 0L, um, gid, lvl, cnt, sui);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave51.ADWarHospitalSpeedupResponse resp = new RPCBatch6Wave51.ADWarHospitalSpeedupResponse();
        resp.hospital = Batch6Wave51Service.instance.toAllianceDuelHospitalView(res.state);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch6Wave51.AllianceDuelWeekRewardResponse allianceDuelWeekReward(
            RequestContext context, RPCBatch6Wave51.AllianceDuelWeekRewardRequest request) {
        UserInfo user = context.getUser();
        AllianceDuelResult res = Batch6Wave51Service.instance.claimAllianceDuelWeekReward(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave51.AllianceDuelWeekRewardResponse resp = new RPCBatch6Wave51.AllianceDuelWeekRewardResponse();
        resp.finalShowRewardStatus = Integer.valueOf(
                Batch6Wave51Service.instance.computeAllianceDuelFinalRewardStatus(res.state));
        resp.rewards = res.grantedRewards;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch6Wave51.UpdateMilestoneResponse updateMilestone(
            RequestContext context, RPCBatch6Wave51.UpdateMilestoneRequest request) {
        UserInfo user = context.getUser();
        AllianceDuelResult res = Batch6Wave51Service.instance.queryAllianceDuelMilestone(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        int day = Batch6Wave51Service.instance.getAllianceDuelActiveBoxDay(res.state);
        RPCBatch6Wave51.UpdateMilestoneResponse resp = new RPCBatch6Wave51.UpdateMilestoneResponse();
        resp.oldScore = Long.valueOf(res.oldMilestoneScore);
        resp.newScore = Long.valueOf(res.newMilestoneScore);
        resp.milestones = Batch6Wave51Service.instance.buildAllianceDuelBoxes(res.state, day);
        return resp;
    }

    // =========================================================================
    // 2. 3057 OccupiedWar (3 missing game-server actions: 930145, 930169, 930174)
    //    Reuses existing RPCSWUpdateUserData / RPCSWSyncTerriScore / RPCSWEnd!
    // =========================================================================

    @RPCMethodAnnotation
    public RPCSWUpdateUserData.Response swUpdateUserData(
            RequestContext context, RPCSWUpdateUserData.Request request) {
        UserInfo user = context.getUser();
        OccupiedWarResult res = Batch6Wave51Service.instance.queryOccupiedWarInfo(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCSWUpdateUserData.Response resp = new RPCSWUpdateUserData.Response();
        resp.userData = Batch6Wave51Service.instance.toOccupiedUpdateUserDataView(res.state, res.userRoundRank);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCSWSyncTerriScore.Response swSyncTerriScore(
            RequestContext context, RPCSWSyncTerriScore.Request request) {
        UserInfo user = context.getUser();
        OccupiedWarResult res = Batch6Wave51Service.instance.queryOccupiedWarInfo(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCSWSyncTerriScore.Response resp = new RPCSWSyncTerriScore.Response();
        resp.warId = Long.valueOf(res.state.warId);
        resp.alliScore = Batch6Wave51Service.instance.toOccupiedTerriScoreAlliViews(res.state, res.myAlliance);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCSWEnd.Response swEnd(RequestContext context, RPCSWEnd.Request request) {
        UserInfo user = context.getUser();
        OccupiedWarResult res = Batch6Wave51Service.instance.settleOccupiedWarRound(user, 0L, false);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        OccupiedWarState s = res.state;
        RPCSWEnd.Response resp = new RPCSWEnd.Response();
        resp.alliRank = Integer.valueOf(res.alliRoundRank);
        resp.alliScore = Long.valueOf(s.alliLadderXp);
        resp.alliBeforeScore = Long.valueOf(s.prevAlliLadderXp);
        resp.userRank = Integer.valueOf(res.userRoundRank);
        resp.userScore = Long.valueOf(s.userLadderXp);
        resp.userBeforeScore = Long.valueOf(s.prevUserLadderXp);
        resp.isLadderProtected = Boolean.valueOf(res.ladderProtected);
        return resp;
    }

    // =========================================================================
    // 3. 3071 CarnivalAncientWar (19 actions: 500002-500034)
    // =========================================================================

    @RPCMethodAnnotation
    public RPCBatch6Wave51.AWJoinResponse awJoin(
            RequestContext context, RPCBatch6Wave51.AWJoinRequest request) {
        UserInfo user = context.getUser();
        List<Integer> soldiers = (request != null) ? request.soldiers : null;
        AncientWarResult res = Batch6Wave51Service.instance.joinAncientWar(user, 0L, soldiers);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave51.AWJoinResponse resp = new RPCBatch6Wave51.AWJoinResponse();
        resp.userData = Batch6Wave51Service.instance.toAncientWarUserDataView(res.state, res.personalRank);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch6Wave51.AWLeaveResponse awLeave(
            RequestContext context, RPCBatch6Wave51.AWLeaveRequest request) {
        UserInfo user = context.getUser();
        AncientWarResult res = Batch6Wave51Service.instance.leaveAncientWar(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave51.AWLeaveResponse resp = new RPCBatch6Wave51.AWLeaveResponse();
        resp.userData = Batch6Wave51Service.instance.toAncientWarUserDataView(res.state, res.personalRank);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch6Wave51.AWQueryResponse awQuery(
            RequestContext context, RPCBatch6Wave51.AWQueryRequest request) {
        UserInfo user = context.getUser();
        AncientWarResult res = Batch6Wave51Service.instance.queryAncientWar(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave51.AWQueryResponse resp = new RPCBatch6Wave51.AWQueryResponse();
        resp.status = Batch6Wave51Service.instance.toAncientWarStatusView(res.state);
        resp.cityLvLimit = Integer.valueOf(Batch6Wave51Service.CAW_CITY_LV_LIMIT);
        resp.task = Batch6Wave51Service.instance.toAncientWarTaskView(res.state);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch6Wave51.AWQueryTaskResponse awQueryTask(
            RequestContext context, RPCBatch6Wave51.AWQueryTaskRequest request) {
        UserInfo user = context.getUser();
        AncientWarResult res = Batch6Wave51Service.instance.queryAncientWar(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave51.AWQueryTaskResponse resp = new RPCBatch6Wave51.AWQueryTaskResponse();
        resp.task = Batch6Wave51Service.instance.toAncientWarTaskView(res.state);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch6Wave51.AWRewardTaskResponse awRewardTask(
            RequestContext context, RPCBatch6Wave51.AWRewardTaskRequest request) {
        UserInfo user = context.getUser();
        AncientWarResult res = Batch6Wave51Service.instance.rewardAncientWarTask(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave51.AWRewardTaskResponse resp = new RPCBatch6Wave51.AWRewardTaskResponse();
        resp.rewards = Batch6Wave51Service.flattenRewards(res.grantedRewards);
        resp.task = Batch6Wave51Service.instance.toAncientWarTaskView(res.state);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch6Wave51.AWQueryRewardResponse awQueryReward(
            RequestContext context, RPCBatch6Wave51.AWQueryRewardRequest request) {
        UserInfo user = context.getUser();
        AncientWarResult res = Batch6Wave51Service.instance.queryAncientWar(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave51.AWQueryRewardResponse resp = new RPCBatch6Wave51.AWQueryRewardResponse();
        resp.task = Batch6Wave51Service.instance.toAncientWarTaskView(res.state);
        resp.tiers = Batch6Wave51Service.instance.toAncientWarAllTiersView(res.state);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch6Wave51.AWQueryBattleScoreResponse awQueryBattleScore(
            RequestContext context, RPCBatch6Wave51.AWQueryBattleScoreRequest request) {
        UserInfo user = context.getUser();
        AncientWarResult res = Batch6Wave51Service.instance.queryAncientWar(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave51.AWQueryBattleScoreResponse resp = new RPCBatch6Wave51.AWQueryBattleScoreResponse();
        resp.killScore = Long.valueOf(res.state.killScore);
        resp.personalScore = Long.valueOf(res.state.personalScore);
        resp.personalScoreRank = Integer.valueOf(res.personalRank);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch6Wave51.AWQueryHistoryResponse awQueryHistory(
            RequestContext context, RPCBatch6Wave51.AWQueryHistoryRequest request) {
        UserInfo user = context.getUser();
        AncientWarResult res = Batch6Wave51Service.instance.queryAncientWar(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave51.AWQueryHistoryResponse resp = new RPCBatch6Wave51.AWQueryHistoryResponse();
        resp.history = Batch6Wave51Service.instance.toAncientWarHistoryViews(res.state);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch6Wave51.AWRankBoardResponse awRankBoard(
            RequestContext context, RPCBatch6Wave51.AWRankBoardRequest request) {
        UserInfo user = context.getUser();
        int rt = (request != null && request.rankType != null) ? request.rankType.intValue() : 1;
        AncientWarResult res = Batch6Wave51Service.instance.queryAncientWarRank(user, 0L, rt);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave51.AWRankBoardResponse resp = new RPCBatch6Wave51.AWRankBoardResponse();
        resp.rank = buildRankUserInfo(rt, res.ranks, res.selfRank);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch6Wave51.AWUpdateUserDataResponse awUpdateUserData(
            RequestContext context, RPCBatch6Wave51.AWUpdateUserDataRequest request) {
        UserInfo user = context.getUser();
        AncientWarResult res = Batch6Wave51Service.instance.syncAncientWarBattleField(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave51.AWUpdateUserDataResponse resp = new RPCBatch6Wave51.AWUpdateUserDataResponse();
        resp.userData = Batch6Wave51Service.instance.toAncientWarUserDataView(res.state, res.personalRank);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch6Wave51.AWEnterWildMapResponse awEnterWildMap(
            RequestContext context, RPCBatch6Wave51.AWEnterWildMapRequest request) {
        UserInfo user = context.getUser();
        AncientWarResult res = Batch6Wave51Service.instance.enterAncientWarWildMap(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave51.AWEnterWildMapResponse resp = new RPCBatch6Wave51.AWEnterWildMapResponse();
        resp.userData = Batch6Wave51Service.instance.toAncientWarUserDataView(res.state, res.personalRank);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch6Wave51.AWStartMarchResponse awStartMarch(
            RequestContext context, RPCBatch6Wave51.AWStartMarchRequest request) {
        UserInfo user = context.getUser();
        AncientWarResult res = Batch6Wave51Service.instance.startAncientWarMarch(user, 0L, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave51.AWStartMarchResponse resp = new RPCBatch6Wave51.AWStartMarchResponse();
        resp.userData = Batch6Wave51Service.instance.toAncientWarUserDataView(res.state, res.personalRank);
        resp.task = Batch6Wave51Service.instance.toAncientWarTaskView(res.state);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch6Wave51.AWHealHospitalResponse awHealHospital(
            RequestContext context, RPCBatch6Wave51.AWHealHospitalRequest request) {
        UserInfo user = context.getUser();
        List<Integer> soldiers = (request != null) ? request.soldiers : null;
        boolean direct = (request != null && request.directComplete != null) && request.directComplete.booleanValue();
        boolean um = (request != null && request.useMojo != null) && request.useMojo.booleanValue();
        AncientWarResult res = Batch6Wave51Service.instance.healAncientWarHospital(user, 0L, soldiers, direct, um);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave51.AWHealHospitalResponse resp = new RPCBatch6Wave51.AWHealHospitalResponse();
        resp.userData = Batch6Wave51Service.instance.toAncientWarUserDataView(res.state, res.personalRank);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch6Wave51.AWSpeedUpHospitalResponse awSpeedUpHospital(
            RequestContext context, RPCBatch6Wave51.AWSpeedUpHospitalRequest request) {
        UserInfo user = context.getUser();
        List<Integer> sui = (request != null) ? request.speedUpItems : null;
        boolean um = (request != null && request.useMojo != null) && request.useMojo.booleanValue();
        AncientWarResult res = Batch6Wave51Service.instance.speedUpAncientWarHospital(user, 0L, sui, um);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave51.AWSpeedUpHospitalResponse resp = new RPCBatch6Wave51.AWSpeedUpHospitalResponse();
        resp.userData = Batch6Wave51Service.instance.toAncientWarUserDataView(res.state, res.personalRank);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch6Wave51.AWAddWallHpResponse awAddWallHp(
            RequestContext context, RPCBatch6Wave51.AWAddWallHpRequest request) {
        UserInfo user = context.getUser();
        boolean um = (request != null && request.useMojo != null) && request.useMojo.booleanValue();
        int gid = (request != null && request.gid != null) ? request.gid.intValue() : 0;
        int lvl = (request != null && request.level != null) ? request.level.intValue() : 0;
        int cnt = (request != null && request.count != null) ? request.count.intValue() : 1;
        AncientWarResult res = Batch6Wave51Service.instance.addAncientWarWallHp(user, 0L, um, gid, lvl, cnt);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave51.AWAddWallHpResponse resp = new RPCBatch6Wave51.AWAddWallHpResponse();
        resp.userData = Batch6Wave51Service.instance.toAncientWarUserDataView(res.state, res.personalRank);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch6Wave51.AWEndResponse awEnd(
            RequestContext context, RPCBatch6Wave51.AWEndRequest request) {
        UserInfo user = context.getUser();
        AncientWarResult res = Batch6Wave51Service.instance.endAncientWarStage(user, 0L, false);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave51.AWEndResponse resp = new RPCBatch6Wave51.AWEndResponse();
        resp.stage = Integer.valueOf(res.endedStage);
        resp.userScore = Long.valueOf(res.state.personalScore);
        resp.needRestart = Boolean.FALSE;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch6Wave51.AWTotalRankBoardResponse awTotalRankBoard(
            RequestContext context, RPCBatch6Wave51.AWTotalRankBoardRequest request) {
        UserInfo user = context.getUser();
        int rt = (request != null && request.rankType != null) ? request.rankType.intValue() : 1;
        AncientWarResult res = Batch6Wave51Service.instance.queryAncientWarRank(user, 0L, rt);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave51.AWTotalRankBoardResponse resp = new RPCBatch6Wave51.AWTotalRankBoardResponse();
        resp.rank = buildRankUserInfo(rt, res.ranks, res.selfRank);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch6Wave51.AWQueryUserRankResponse awQueryUserRank(
            RequestContext context, RPCBatch6Wave51.AWQueryUserRankRequest request) {
        UserInfo user = context.getUser();
        AncientWarResult res = Batch6Wave51Service.instance.queryAncientWarRank(user, 0L, 1);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave51.AWQueryUserRankResponse resp = new RPCBatch6Wave51.AWQueryUserRankResponse();
        resp.rank = buildRankUserInfo(1L, res.ranks, res.selfRank);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch6Wave51.AWSyncBattleFieldResponse awSyncBattleField(
            RequestContext context, RPCBatch6Wave51.AWSyncBattleFieldRequest request) {
        UserInfo user = context.getUser();
        AncientWarResult res = Batch6Wave51Service.instance.syncAncientWarBattleField(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave51.AWSyncBattleFieldResponse resp = new RPCBatch6Wave51.AWSyncBattleFieldResponse();
        resp.userData = Batch6Wave51Service.instance.toAncientWarUserDataView(res.state, res.personalRank);
        return resp;
    }
}
