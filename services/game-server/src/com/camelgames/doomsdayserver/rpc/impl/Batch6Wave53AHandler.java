package com.camelgames.doomsdayserver.rpc.impl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53AService;
import com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53AService.AllianceIdentity;
import com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53AService.CampaignFightResult;
import com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53AService.CampaignFightState;
import com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53AService.WorldDuelResult;
import com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53AService.WorldDuelState;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ViewCampWarExtraArmy;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ViewCampWarUserArmy;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ViewCampWarUserRankBox;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ViewCampWarUserScore;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ViewWave53AAlliance;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ViewWave53AUser;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.rpc.RPCErrorType;

/**
 * AOZ 1.3.885 Phase 5 Wave 5.3A Official MessagePack RPC Handler (56 actions, ZERO collisions).
 *
 * Modules:
 *   A. 3087 WorldDuel / DW (世界对决):     15 actions (971180 - 971195)
 *   B. 3075 CampaignFight / CW (阵营对抗): 41 actions (930440 - 930498)
 */
@RPCAnnotation
public class Batch6Wave53AHandler {

    private static final int[] DW_DAILY_THRESHOLDS = new int[] { 300, 800, 1500, 2500, 4000, 6000 };

    private static long nowSec() {
        return System.currentTimeMillis() / 1000L;
    }

    private static List<Integer> buildCampWarInspireSlots(int inspireCount) {
        // pubg_inspire.xml has id 1..7; EffectGids.troopSoldierExtraLimit (50462870) is at index 7!
        return new ArrayList<Integer>(Arrays.asList(
                Integer.valueOf(0), Integer.valueOf(0), Integer.valueOf(0),
                Integer.valueOf(0), Integer.valueOf(0), Integer.valueOf(0),
                Integer.valueOf(Math.max(0, inspireCount))));
    }

    // =========================================================================
    // MODULE A: 3087 WorldDuel / DW (15 RPCs: 971180 - 971195)
    // =========================================================================

    // 1. dWPanel (971180)
    @RPCMethodAnnotation
    public RPCBatch6Wave53A.DWPanelResponse dWPanel(
            RequestContext context, RPCBatch6Wave53A.DWPanelRequest request) {
        UserInfo user = context.getUser();
        WorldDuelResult res = Batch6Wave53AService.instance.queryWorldDuelPanel(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        WorldDuelState s = res.state;
        AllianceIdentity myAlli = res.myAlliance;
        long now = nowSec();

        RPCBatch6Wave53A.DWPanelResponse resp = new RPCBatch6Wave53A.DWPanelResponse();
        resp.status = Integer.valueOf(s.status);
        resp.previewInfo = Batch6Wave53AService.instance.buildDuelWarPreviewInfo();
        resp.needGuide = Boolean.valueOf(s.needGuide);
        resp.qualify = Boolean.valueOf(s.qualify);
        resp.groupInfo = Batch6Wave53AService.instance.buildDuelWarGroupInfo(user, s, myAlli);
        if (s.status >= 8) {
            resp.finalInfo = Batch6Wave53AService.instance.buildDuelWarFinalInfo(user, s, myAlli);
        }
        resp.tips = Arrays.asList(
                Integer.valueOf(Batch6Wave53AService.instance.hasWorldDuelRewardRedDot(s) ? 1 : 0),
                Integer.valueOf(Batch6Wave53AService.instance.hasWorldDuelBpRedDot(s) ? 1 : 0),
                Integer.valueOf(Batch6Wave53AService.instance.hasWorldDuelBuffRedDot(s) ? 1 : 0));
        resp.scheduleInfos = Batch6Wave53AService.instance.buildDuelWarSchedules(s, myAlli);
        resp.finalCountDownTimestamp = Long.valueOf((now + 43200L) * 1000L);
        if (s.status == 12) {
            resp.endView = Batch6Wave53AService.instance.buildDuelWarEndView(user, s, myAlli);
        }
        resp.popMessage = null;
        resp.chooseBuffCount = Integer.valueOf(0);
        resp.countDownTimestamp = Long.valueOf((now + 7200L) * 1000L);
        return resp;
    }

    // 2. dWRank (971181)
    @RPCMethodAnnotation
    public RPCBatch6Wave53A.DWRankResponse dWRank(
            RequestContext context, RPCBatch6Wave53A.DWRankRequest request) {
        UserInfo user = context.getUser();
        int rankType = (request != null && request.rankType != null) ? request.rankType.intValue() : 1;
        WorldDuelResult res = Batch6Wave53AService.instance.queryWorldDuelPanel(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave53A.DWRankResponse resp = new RPCBatch6Wave53A.DWRankResponse();
        Batch6Wave53AService.instance.populateWorldDuelRankResponse(user, res.state, res.myAlliance, rankType, resp);
        return resp;
    }

    // 3. dWBp (971182)
    @RPCMethodAnnotation
    public RPCBatch6Wave53A.DWBpResponse dWBp(
            RequestContext context, RPCBatch6Wave53A.DWBpRequest request) {
        UserInfo user = context.getUser();
        int opType = (request != null && request.opType != null) ? request.opType.intValue() : 0;
        int target = (request != null && request.target != null) ? request.target.intValue() : 0;
        WorldDuelResult res = Batch6Wave53AService.instance.handleWorldDuelBp(user, 0L, opType, target);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        WorldDuelState s = res.state;
        RPCBatch6Wave53A.DWBpResponse resp = new RPCBatch6Wave53A.DWBpResponse();
        resp.buyBp = Boolean.valueOf(s.bpUnlocked);
        resp.exp = Integer.valueOf(s.bpExp);
        resp.bpView = Batch6Wave53AService.instance.buildWorldDuelBpTiers(s);
        resp.gachaRewardCount = Integer.valueOf(s.bpGachaLeft);
        resp.gachaRewards = Batch6Wave53AService.instance.buildWorldDuelBpGachaPool();
        // CRITICAL: keep showReward null on opType == 0 so UI never auto-pops reward dialog on open
        resp.showReward = (opType == 0) ? null : res.grantedRewards;
        resp.showIcon = Batch6Wave53AService.instance.buildWorldDuelBpSpecialShow();
        resp.specialShow = Batch6Wave53AService.instance.buildWorldDuelBpSpecialShow();
        resp.tasks = Batch6Wave53AService.instance.buildWorldDuelBpTasks(s);
        resp.taskTimeLeft = Long.valueOf(nowSec() + 86400L);
        return resp;
    }

    // 4. dWBuffOperate (971183)
    @RPCMethodAnnotation
    public RPCBatch6Wave53A.DWBuffOperateResponse dWBuffOperate(
            RequestContext context, RPCBatch6Wave53A.DWBuffOperateRequest request) {
        UserInfo user = context.getUser();
        int opType = (request != null && request.opType != null) ? request.opType.intValue() : 1;
        List<Integer> preserve = (request != null) ? request.preserveBuffIndex : null;
        WorldDuelResult res = Batch6Wave53AService.instance.operateWorldDuelBuff(user, 0L, opType, preserve);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        WorldDuelState s = res.state;
        RPCBatch6Wave53A.DWBuffOperateResponse resp = new RPCBatch6Wave53A.DWBuffOperateResponse();
        resp.buffGrids = Batch6Wave53AService.instance.toDuelWarBuffGridViews(s);
        resp.drawCount = Integer.valueOf(s.buffDrawCount);
        resp.freeDrawCount = Integer.valueOf(s.buffFreeDrawCount);
        resp.newBuffId = res.newBuffId;
        resp.buffUpgrades = res.buffUpgrades;
        return resp;
    }

    // 5. dWTroopSetting (971184)
    @RPCMethodAnnotation
    public RPCBatch6Wave53A.DWTroopSettingResponse dWTroopSetting(
            RequestContext context, RPCBatch6Wave53A.DWTroopSettingRequest request) {
        UserInfo user = context.getUser();
        List<Integer> soldiers = (request != null) ? request.soldiers : null;
        long fighterId = (request != null && request.fighterId != null) ? request.fighterId.longValue() : -1L;
        WorldDuelResult res = Batch6Wave53AService.instance.setWorldDuelTroops(user, 0L, soldiers, fighterId);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        WorldDuelState s = res.state;
        RPCBatch6Wave53A.DWTroopSettingResponse resp = new RPCBatch6Wave53A.DWTroopSettingResponse();
        resp.soldiers = Batch6Wave53AService.soldierMapToFlatList(s.soldiers);
        resp.fighterId = Long.valueOf(s.fighterId);
        resp.soldierLimit = Integer.valueOf(Batch6Wave53AService.DW_ARMY_LIMIT);
        resp.zombieLimit = Integer.valueOf(Batch6Wave53AService.DW_ZOMBIE_LIMIT);
        return resp;
    }

    // 6. dWPve (971185)
    @RPCMethodAnnotation
    public RPCBatch6Wave53A.DWPveResponse dWPve(
            RequestContext context, RPCBatch6Wave53A.DWPveRequest request) {
        UserInfo user = context.getUser();
        int clientStatus = (request != null && request.clientStatus != null) ? request.clientStatus.intValue() : 0;
        int opType = (request != null && request.opType != null) ? request.opType.intValue() : 1;
        WorldDuelResult res = Batch6Wave53AService.instance.executeWorldDuelPve(user, 0L, clientStatus, opType);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        WorldDuelState s = res.state;
        AllianceIdentity myAlli = res.myAlliance;
        int enemySrv = myAlli.serverId == 1 ? 2 : 1;
        long now = nowSec();

        RPCBatch6Wave53A.DWPveResponse resp = new RPCBatch6Wave53A.DWPveResponse();
        for (int i = 0; i < 5; i++) {
            resp.enemys.add(Batch6Wave53AService.instance.buildSimWorldDuelUser(i, enemySrv, i + 1, 1400L + i * 260L));
        }
        resp.allScore = Long.valueOf(s.myScore);
        resp.maxScore = Integer.valueOf(s.todayMaxScore);
        resp.wave = Integer.valueOf(s.wave);
        resp.hasDailyRewardRed = Boolean.valueOf(Batch6Wave53AService.instance.hasWorldDuelRewardRedDot(s));
        resp.rivalLastDayReportId = Long.valueOf(97119001L);
        int nextScore = DW_DAILY_THRESHOLDS[DW_DAILY_THRESHOLDS.length - 1];
        for (int i = 0; i < DW_DAILY_THRESHOLDS.length; i++) {
            if (s.todayMaxScore < DW_DAILY_THRESHOLDS[i] || (s.dailyClaimedMask & (1 << i)) == 0) {
                nextScore = DW_DAILY_THRESHOLDS[i];
                break;
            }
        }
        resp.nextRwdScore = Integer.valueOf(nextScore);
        resp.pvpEnemy = Batch6Wave53AService.instance.buildSimWorldDuelUser(0, enemySrv, 2, 2150L);
        resp.hasReportRed = Boolean.FALSE;
        resp.pveFightCount = Integer.valueOf(s.pveFightCount);
        resp.mojoCost = Integer.valueOf(s.pveFightCount == 0 ? 0 : Math.min(200, s.pveFightCount * 50));
        // Epoch millis > pveTime(30m) so WDUtil.IsPVPBattleTime() is false and PVE fight stays enabled
        resp.countDownTimestamp = Long.valueOf((now + 7200L) * 1000L);
        if (opType == 2) {
            resp.playBackId = Long.valueOf(res.lastPlayBackId);
            resp.baseScore = Integer.valueOf(res.lastBaseScore);
            resp.waveScore = Integer.valueOf(res.lastWaveScore);
            resp.waveRatio = Integer.valueOf(res.lastWaveRatio);
            resp.addScore = Integer.valueOf(res.lastAddScore);
            resp.addScoreRatio = Integer.valueOf(res.lastAddScoreRatio);
            resp.totalBattleScore = Integer.valueOf(res.lastTotalBattleScore);
            resp.freeBuffCount = Integer.valueOf(res.lastFreeBuffCount);
            resp.freeGridCount = Integer.valueOf(res.lastFreeGridCount);
        }
        return resp;
    }

    // 7. dWTroopDetail (971186)
    @RPCMethodAnnotation
    public RPCBatch6Wave53A.DWTroopDetailResponse dWTroopDetail(
            RequestContext context, RPCBatch6Wave53A.DWTroopDetailRequest request) {
        UserInfo user = context.getUser();
        int status = (request != null && request.status != null) ? request.status.intValue() : 0;
        long targetUid = (request != null && request.targetUserId != null) ? request.targetUserId.longValue() : user.getId();
        WorldDuelResult res = Batch6Wave53AService.instance.queryWorldDuelTroopDetail(user, 0L, status, targetUid);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        WorldDuelState s = res.state;
        AllianceIdentity myAlli = res.myAlliance;
        boolean isSelf = (res.detailTargetUid == user.getId());
        int enemySrv = myAlli.serverId == 1 ? 2 : 1;

        RPCBatch6Wave53A.DWTroopDetailResponse resp = new RPCBatch6Wave53A.DWTroopDetailResponse();
        if (isSelf) {
            resp.troopSoldiers = Batch6Wave53AService.soldierMapToFlatList(s.soldiers);
            resp.fightPower = Integer.valueOf(Math.max(250000, Batch6Wave53AService.sumSoldierCount(s.soldiers) * 220));
            resp.fighterId = Long.valueOf(s.fighterId);
            resp.user = Batch6Wave53AService.instance.buildWave53AUser(
                    user.getId(), user.getName(), myAlli.serverId, myAlli.allianceId,
                    myAlli.shortName, myAlli.name, myAlli.flag, 6800000, 1, s.myScore, s.myScore);
        } else {
            resp.troopSoldiers = Batch6Wave53AService.soldierMapToFlatList(Batch6Wave53AService.defaultMirrorArmy());
            resp.fightPower = Integer.valueOf(420000);
            resp.fighterId = Long.valueOf(0L);
            ViewWave53AUser opp = Batch6Wave53AService.instance.buildSimWorldDuelUser(
                    (int) (Math.abs(res.detailTargetUid) % 8L), enemySrv, 2, 2150L);
            opp.id = Long.valueOf(res.detailTargetUid);
            resp.user = opp;
        }
        resp.buffGrids = Batch6Wave53AService.instance.toDuelWarBuffGridViews(s);
        resp.itemBuffs = new ArrayList<Integer>();
        resp.titanPowerList = new ArrayList<Integer>();
        resp.soldierLimit = Integer.valueOf(Batch6Wave53AService.DW_ARMY_LIMIT);
        resp.zombieLimit = Integer.valueOf(Batch6Wave53AService.DW_ZOMBIE_LIMIT);
        resp.rivalLastDayReportId = Long.valueOf(97119001L);
        return resp;
    }

    // 8. dWYesterdayReport (971187)
    @RPCMethodAnnotation
    public RPCBatch6Wave53A.DWYesterdayReportResponse dWYesterdayReport(
            RequestContext context, RPCBatch6Wave53A.DWYesterdayReportRequest request) {
        UserInfo user = context.getUser();
        int srvId = (request != null && request.serverId != null) ? request.serverId.intValue() : 0;
        int status = (request != null && request.status != null) ? request.status.intValue() : 0;
        WorldDuelResult res = Batch6Wave53AService.instance.queryWorldDuelYesterdayReport(user, 0L, srvId, status);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave53A.DWYesterdayReportResponse resp = new RPCBatch6Wave53A.DWYesterdayReportResponse();
        resp.battleInfo = res.yesterdayBattleInfo;
        return resp;
    }

    // 9. dWBattleReport (971188)
    @RPCMethodAnnotation
    public RPCBatch6Wave53A.DWBattleReportResponse dWBattleReport(
            RequestContext context, RPCBatch6Wave53A.DWBattleReportRequest request) {
        UserInfo user = context.getUser();
        long reportId = (request != null && request.reportId != null) ? request.reportId.longValue() : 97119001L;
        WorldDuelResult res = Batch6Wave53AService.instance.queryWorldDuelBattleReport(user, 0L, reportId);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave53A.DWBattleReportResponse resp = new RPCBatch6Wave53A.DWBattleReportResponse();
        resp.report = res.battleReport;
        resp.mail = res.pvpMail;
        return resp;
    }

    // 10. dWStatusReward (971189)
    @RPCMethodAnnotation
    public RPCBatch6Wave53A.DWStatusRewardResponse dWStatusReward(
            RequestContext context, RPCBatch6Wave53A.DWStatusRewardRequest request) {
        UserInfo user = context.getUser();
        int opType = (request != null && request.opType != null) ? request.opType.intValue() : 0;
        int param = (request != null && request.param != null) ? request.param.intValue() : 0;
        WorldDuelResult res = Batch6Wave53AService.instance.handleWorldDuelStatusReward(user, 0L, opType, param);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        WorldDuelState s = res.state;
        RPCBatch6Wave53A.DWStatusRewardResponse resp = new RPCBatch6Wave53A.DWStatusRewardResponse();
        resp.myScore = Integer.valueOf(s.todayMaxScore);
        resp.dailyRewards = Batch6Wave53AService.instance.buildWorldDuelDailyStatuses(s);
        resp.serverReward = Batch6Wave53AService.instance.buildWorldDuelServerReward(s);
        resp.grantedRewards = (opType == 0) ? null : res.grantedRewards;
        return resp;
    }

    // 11. dWAccumulateReward (971190) - also handles DWSyncUserEnterData
    @RPCMethodAnnotation
    public RPCBatch6Wave53A.DWAccumulateRewardResponse dWAccumulateReward(
            RequestContext context, RPCBatch6Wave53A.DWAccumulateRewardRequest request) {
        UserInfo user = context.getUser();
        int opType = (request != null && request.opType != null) ? request.opType.intValue() : 1;
        int param = (request != null && request.param != null) ? request.param.intValue() : 0;
        WorldDuelResult res = Batch6Wave53AService.instance.handleWorldDuelAccumulateReward(user, 0L, opType, param);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        WorldDuelState s = res.state;
        RPCBatch6Wave53A.DWAccumulateRewardResponse resp = new RPCBatch6Wave53A.DWAccumulateRewardResponse();
        resp.accumulateRewards = Batch6Wave53AService.instance.buildWorldDuelAccumulateRewards(s);
        resp.chargeItemCount = Integer.valueOf(s.chargeItemCount);
        resp.grantedRewards = (opType == 2) ? res.grantedRewards : null;
        resp.qualifyStatus = Integer.valueOf(s.qualify ? 1 : 0);
        resp.warId = Long.valueOf(s.actId);
        return resp;
    }

    // 12. duelWarBattleReport (971192)
    @RPCMethodAnnotation
    public RPCBatch6Wave53A.DuelWarBattleReportResponse duelWarBattleReport(
            RequestContext context, RPCBatch6Wave53A.DuelWarBattleReportRequest request) {
        UserInfo user = context.getUser();
        long reportId = (request != null && request.id != null) ? request.id.longValue() : 97119001L;
        WorldDuelResult res = Batch6Wave53AService.instance.queryWorldDuelBattleReport(user, 0L, reportId);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave53A.DuelWarBattleReportResponse resp = new RPCBatch6Wave53A.DuelWarBattleReportResponse();
        resp.report = res.battleReport;
        return resp;
    }

    // 13. duelWarBattleMailPvp (971193)
    @RPCMethodAnnotation
    public RPCBatch6Wave53A.DuelWarBattleMailPvpResponse duelWarBattleMailPvp(
            RequestContext context, RPCBatch6Wave53A.DuelWarBattleMailPvpRequest request) {
        UserInfo user = context.getUser();
        long mailId = (request != null && request.mailId != null) ? request.mailId.longValue() : 97119001L;
        WorldDuelResult res = Batch6Wave53AService.instance.queryWorldDuelBattleReport(user, 0L, mailId);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave53A.DuelWarBattleMailPvpResponse resp = new RPCBatch6Wave53A.DuelWarBattleMailPvpResponse();
        resp.mail = res.pvpMail;
        return resp;
    }

    // 14. duelWarFinishGuide (971194)
    @RPCMethodAnnotation
    public RPCBatch6Wave53A.DuelWarFinishGuideResponse duelWarFinishGuide(
            RequestContext context, RPCBatch6Wave53A.DuelWarFinishGuideRequest request) {
        UserInfo user = context.getUser();
        WorldDuelResult res = Batch6Wave53AService.instance.finishWorldDuelGuide(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave53A.DuelWarFinishGuideResponse resp = new RPCBatch6Wave53A.DuelWarFinishGuideResponse();
        resp.needGuide = Boolean.FALSE;
        return resp;
    }

    // 15. duelWarBattleMailPve (971195)
    @RPCMethodAnnotation
    public RPCBatch6Wave53A.DuelWarBattleMailPveResponse duelWarBattleMailPve(
            RequestContext context, RPCBatch6Wave53A.DuelWarBattleMailPveRequest request) {
        UserInfo user = context.getUser();
        WorldDuelResult res = Batch6Wave53AService.instance.queryWorldDuelPanel(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave53A.DuelWarBattleMailPveResponse resp = new RPCBatch6Wave53A.DuelWarBattleMailPveResponse();
        resp.mails = Batch6Wave53AService.instance.toWorldDuelPveMails(user, res.state, res.myAlliance);
        return resp;
    }

    // =========================================================================
    // MODULE B: 3075 CampaignFight / CW (41 RPCs: 930440 - 930498)
    // =========================================================================

    // 16. cWQueryInfo (930440)
    @RPCMethodAnnotation
    public RPCBatch6Wave53A.CWQueryInfoResponse cWQueryInfo(
            RequestContext context, RPCBatch6Wave53A.CWQueryInfoRequest request) {
        UserInfo user = context.getUser();
        CampaignFightResult res = Batch6Wave53AService.instance.queryCampaignFightInfo(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        CampaignFightState s = res.state;
        AllianceIdentity myAlli = res.myAlliance;
        long now = nowSec();
        List<ViewWave53AUser> top3 = Batch6Wave53AService.instance.buildCampWarTop3Users(user, s, myAlli);

        RPCBatch6Wave53A.CWQueryInfoResponse resp = new RPCBatch6Wave53A.CWQueryInfoResponse();
        long fightStartTime = now - 600L;
        long fightEndTime = fightStartTime + Batch6Wave53AService.CF_FIGHT_DURATION_SEC;
        resp.isFirstTime = Boolean.FALSE;
        resp.timeList = Arrays.asList(Long.valueOf(fightStartTime), Long.valueOf(fightEndTime), Long.valueOf(now + 18000L));
        resp.matchInfo = Batch6Wave53AService.instance.buildCampWarMatchAllis(s, myAlli);
        resp.allianceScore = Integer.valueOf(18500 + s.battleScore);
        resp.roundInfo = Batch6Wave53AService.instance.buildCampWarRound(s.seasonId, s.roundId, now);
        resp.schedule = Batch6Wave53AService.instance.buildCampWarSchedule(s);
        resp.isSetFightTimeManual = Boolean.valueOf(s.firstTimeChoose);
        resp.chargeRewardRed = Boolean.valueOf(Batch6Wave53AService.instance.hasCampWarPayRedDot(s));
        resp.shopOpen = Boolean.TRUE;
        resp.hasBpRed = Boolean.valueOf(Batch6Wave53AService.instance.hasCampWarBpRedDot(s));
        resp.hasBattleRecords = Boolean.TRUE;
        resp.canJoin = Boolean.TRUE;
        resp.broadcastUserRank = top3;
        resp.lastTop3User = top3;
        resp.lastWarId = Long.valueOf(3075101L);
        resp.isBattling = Boolean.valueOf(s.joined);
        // confs[1..3] (1-based Lua): [1]=最低城市等级(helpInfo_206 $4), [2]=每赛季总轮数(helpInfo_207 $0), [3]=每轮设置参战时间天数(helpInfo_207 $1)
        resp.ruleConfigs = Batch6Wave53AService.instance.getCampWarRuleConfigs();
        resp.isCurrentStageJoined = Boolean.valueOf(s.joined);
        resp.needShowAllocate = Boolean.valueOf(s.allocateTip);
        resp.userSingleRewards = Batch6Wave53AService.instance.buildCampWarSingleRewards();

        ViewCampWarExtraArmy extra = new ViewCampWarExtraArmy();
        extra.army = Batch6Wave53AService.soldierMapToFlatList(s.allSoldiers);
        extra.number = Integer.valueOf(Batch6Wave53AService.sumSoldierCount(s.allSoldiers));
        resp.extraArmy = extra;

        ViewCampWarUserScore uScore = new ViewCampWarUserScore();
        uScore.itemScore = Integer.valueOf(s.itemScore);
        uScore.inspireScore = Integer.valueOf(s.inspireScore);
        uScore.killScore = Integer.valueOf(s.killScore);
        uScore.totalScore = Integer.valueOf(s.totalScore);
        resp.userScore = uScore;

        resp.fightTimeList = Batch6Wave53AService.instance.buildCampWarFightTimes(s);
        resp.itemStates = Batch6Wave53AService.instance.buildCampWarItemStates(s);
        return resp;
    }

    // 17. cWChooseTime (930441)
    @RPCMethodAnnotation
    public RPCBatch6Wave53A.CWChooseTimeResponse cWChooseTime(
            RequestContext context, RPCBatch6Wave53A.CWChooseTimeRequest request) {
        UserInfo user = context.getUser();
        List<Integer> timeIdx = (request != null) ? request.timeIdx : null;
        CampaignFightResult res = Batch6Wave53AService.instance.chooseCampaignFightTime(user, 0L, timeIdx);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave53A.CWChooseTimeResponse resp = new RPCBatch6Wave53A.CWChooseTimeResponse();
        resp.fightTimeList = Batch6Wave53AService.instance.buildCampWarFightTimes(res.state);
        resp.isSetFightTimeManual = Boolean.TRUE;
        return resp;
    }

    // 18. cWSyncMapData (930442)
    @RPCMethodAnnotation
    public RPCBatch6Wave53A.CWSyncMapDataResponse cWSyncMapData(
            RequestContext context, RPCBatch6Wave53A.CWSyncMapDataRequest request) {
        UserInfo user = context.getUser();
        CampaignFightResult res = Batch6Wave53AService.instance.queryCampaignFightInfo(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave53A.CWSyncMapDataResponse resp = new RPCBatch6Wave53A.CWSyncMapDataResponse();
        resp.mapData = Batch6Wave53AService.instance.buildCampWarMapData(user, res.state, res.myAlliance);
        resp.userData = Batch6Wave53AService.instance.buildCampWarUserArmy(user, res.state, res.myAlliance);
        return resp;
    }

    // 19. cWJoin (930444)
    @RPCMethodAnnotation
    public RPCBatch6Wave53A.CWJoinResponse cWJoin(
            RequestContext context, RPCBatch6Wave53A.CWJoinRequest request) {
        UserInfo user = context.getUser();
        List<Integer> soldiers = (request != null) ? request.soldiers : null;
        CampaignFightResult res = Batch6Wave53AService.instance.joinCampaignFight(user, 0L, soldiers);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        CampaignFightState s = res.state;
        AllianceIdentity myAlli = res.myAlliance;
        long now = nowSec();

        RPCBatch6Wave53A.CWJoinResponse resp = new RPCBatch6Wave53A.CWJoinResponse();
        // Start time 10 min ago (consistent with buildCampWarRound fightStartTime = now - 600L, total 50m = cw_fight_time_len)
        long fightStartSec = now - 600L;
        resp.startTime = Long.valueOf(fightStartSec * 1000L);
        resp.endTime = Long.valueOf((fightStartSec + Batch6Wave53AService.CF_FIGHT_DURATION_SEC) * 1000L);
        resp.selfBaseId = Integer.valueOf(Batch6Wave53AService.CF_SELF_BASE_NODE);
        resp.userData = Batch6Wave53AService.instance.buildCampWarUserArmy(user, s, myAlli);
        resp.inspireDatas = buildCampWarInspireSlots(s.inspireCount);
        resp.inspireCount = Integer.valueOf(s.inspireCount);
        resp.inspireAddLimit = Integer.valueOf(s.inspireCount * 6000);
        resp.personalScoreRank = Integer.valueOf(1);
        resp.topUserData = Batch6Wave53AService.instance.buildCampWarTop3Users(user, s, myAlli);
        resp.alliCityInfo = Batch6Wave53AService.instance.buildCampWarAlliCityInfo(myAlli);
        resp.allianceScores = Batch6Wave53AService.instance.buildCampWarAllianceScores(s, myAlli);
        resp.alliances = Batch6Wave53AService.instance.buildCampWarBattleAlliances(s, myAlli);
        resp.itemStates = Batch6Wave53AService.instance.buildCampWarItemStates(s);
        return resp;
    }

    // 20. cWUpdateUserData (930445)
    @RPCMethodAnnotation
    public RPCBatch6Wave53A.CWUpdateUserDataResponse cWUpdateUserData(
            RequestContext context, RPCBatch6Wave53A.CWUpdateUserDataRequest request) {
        UserInfo user = context.getUser();
        CampaignFightResult res = Batch6Wave53AService.instance.queryCampaignFightInfo(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave53A.CWUpdateUserDataResponse resp = new RPCBatch6Wave53A.CWUpdateUserDataResponse();
        resp.userData = Batch6Wave53AService.instance.buildCampWarUserArmy(user, res.state, res.myAlliance);
        return resp;
    }

    // 21. chatInCampWarCommand (930447)
    @RPCMethodAnnotation
    public RPCBatch6Wave53A.ChatInCampWarCommandResponse chatInCampWarCommand(
            RequestContext context, RPCBatch6Wave53A.ChatInCampWarCommandRequest request) {
        UserInfo user = context.getUser();
        CampaignFightResult res = Batch6Wave53AService.instance.queryCampaignFightInfo(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave53A.ChatInCampWarCommandResponse resp = new RPCBatch6Wave53A.ChatInCampWarCommandResponse();
        resp.message = (request != null && request.message != null) ? request.message : "";
        resp.commandType = (request != null && request.commandType != null) ? request.commandType : Integer.valueOf(0);
        resp.ok = Boolean.TRUE;
        return resp;
    }

    // 22. cWMoveTroop (930448)
    @RPCMethodAnnotation
    public RPCBatch6Wave53A.CWMoveTroopResponse cWMoveTroop(
            RequestContext context, RPCBatch6Wave53A.CWMoveTroopRequest request) {
        UserInfo user = context.getUser();
        int toNode = (request != null && request.toNodeId != null) ? request.toNodeId.intValue() : 2;
        CampaignFightResult res = Batch6Wave53AService.instance.moveCampaignFightTroop(user, 0L, toNode);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        ViewCampWarUserArmy ua = Batch6Wave53AService.instance.buildCampWarUserArmy(user, res.state, res.myAlliance);
        RPCBatch6Wave53A.CWMoveTroopResponse resp = new RPCBatch6Wave53A.CWMoveTroopResponse();
        resp.mapData = Batch6Wave53AService.instance.buildCampWarMapData(user, res.state, res.myAlliance);
        resp.userDataShort = ua;
        resp.userData = ua;
        return resp;
    }

    // 23. cWSpy (930450)
    @RPCMethodAnnotation
    public RPCBatch6Wave53A.CWSpyResponse cWSpy(
            RequestContext context, RPCBatch6Wave53A.CWSpyRequest request) {
        UserInfo user = context.getUser();
        int nodeId = (request != null && request.nodeId != null) ? request.nodeId.intValue() : 0;
        CampaignFightResult res = Batch6Wave53AService.instance.spyCampaignFightNode(user, 0L, nodeId);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave53A.CWSpyResponse resp = new RPCBatch6Wave53A.CWSpyResponse();
        resp.node = res.spiedNode;
        resp.troops = res.defenceTroops;
        resp.wildTroops = res.wildTroops;
        return resp;
    }

    // 24. cWItemBuy (930453)
    @RPCMethodAnnotation
    public RPCBatch6Wave53A.CWItemBuyResponse cWItemBuy(
            RequestContext context, RPCBatch6Wave53A.CWItemBuyRequest request) {
        UserInfo user = context.getUser();
        int gid = (request != null && request.gid != null) ? request.gid.intValue() : Batch6Wave53AService.CF_ITEM_EXPANSION;
        int count = (request != null && request.count != null) ? request.count.intValue() : 1;
        CampaignFightResult res = Batch6Wave53AService.instance.buyCampaignFightItem(user, 0L, gid, count);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave53A.CWItemBuyResponse resp = new RPCBatch6Wave53A.CWItemBuyResponse();
        resp.updatedItems = res.updatedItems;
        resp.rewards = new ArrayList<Reward>();
        return resp;
    }

    // 25. cWQueryInspire (930454)
    @RPCMethodAnnotation
    public RPCBatch6Wave53A.CWQueryInspireResponse cWQueryInspire(
            RequestContext context, RPCBatch6Wave53A.CWQueryInspireRequest request) {
        UserInfo user = context.getUser();
        CampaignFightResult res = Batch6Wave53AService.instance.queryCampaignFightInfo(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        CampaignFightState s = res.state;
        RPCBatch6Wave53A.CWQueryInspireResponse resp = new RPCBatch6Wave53A.CWQueryInspireResponse();
        resp.effects = Batch6Wave53AService.instance.buildCampWarInspireEffects(s);
        resp.canInspire = Boolean.valueOf(s.inspireCount < Batch6Wave53AService.CF_MAX_INSPIRE);
        resp.inspireCount = Integer.valueOf(s.inspireCount);
        resp.cost = Integer.valueOf(Batch6Wave53AService.instance.getNextCampWarInspireCost(s.inspireCount));
        resp.record = s.inspireRecord != null ? s.inspireRecord : "";
        resp.addLimit = Integer.valueOf(s.inspireCount * 6000);
        return resp;
    }

    // 26. cWInspire (930455)
    @RPCMethodAnnotation
    public RPCBatch6Wave53A.CWInspireResponse cWInspire(
            RequestContext context, RPCBatch6Wave53A.CWInspireRequest request) {
        UserInfo user = context.getUser();
        CampaignFightResult res = Batch6Wave53AService.instance.doCampaignFightInspire(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        CampaignFightState s = res.state;
        RPCBatch6Wave53A.CWInspireResponse resp = new RPCBatch6Wave53A.CWInspireResponse();
        resp.effects = Batch6Wave53AService.instance.buildCampWarInspireEffects(s);
        resp.canInspire = Boolean.valueOf(s.inspireCount < Batch6Wave53AService.CF_MAX_INSPIRE);
        resp.inspireCount = Integer.valueOf(s.inspireCount);
        resp.cost = Integer.valueOf(Batch6Wave53AService.instance.getNextCampWarInspireCost(s.inspireCount));
        resp.record = s.inspireRecord != null ? s.inspireRecord : "";
        resp.addLimit = Integer.valueOf(s.inspireCount * 6000);
        return resp;
    }

    // 27. cWUseItem (930456)
    @RPCMethodAnnotation
    public RPCBatch6Wave53A.CWUseItemResponse cWUseItem(
            RequestContext context, RPCBatch6Wave53A.CWUseItemRequest request) {
        UserInfo user = context.getUser();
        boolean useMojo = (request != null && request.useMojo != null) && request.useMojo.booleanValue();
        int gid = (request != null && request.gid != null) ? request.gid.intValue() : Batch6Wave53AService.CF_ITEM_REINFORCE;
        int count = (request != null && request.count != null) ? request.count.intValue() : 1;
        int targetNodeId = (request != null && request.targetNodeId != null) ? request.targetNodeId.intValue() : 0;
        CampaignFightResult res = Batch6Wave53AService.instance.useCampaignFightItem(user, 0L, useMojo, gid, count, targetNodeId);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        ViewCampWarUserArmy ua = Batch6Wave53AService.instance.buildCampWarUserArmy(user, res.state, res.myAlliance);
        RPCBatch6Wave53A.CWUseItemResponse resp = new RPCBatch6Wave53A.CWUseItemResponse();
        resp.updatedItems = res.updatedItems;
        resp.mapData = Batch6Wave53AService.instance.buildCampWarMapData(user, res.state, res.myAlliance);
        resp.userDataShort = ua;
        resp.userData = ua;
        return resp;
    }

    // 28. cWReplayShare (930459)
    @RPCMethodAnnotation
    public RPCBatch6Wave53A.CWReplayShareResponse cWReplayShare(
            RequestContext context, RPCBatch6Wave53A.CWReplayShareRequest request) {
        UserInfo user = context.getUser();
        CampaignFightResult res = Batch6Wave53AService.instance.queryCampaignFightInfo(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave53A.CWReplayShareResponse resp = new RPCBatch6Wave53A.CWReplayShareResponse();
        resp.shared = Boolean.TRUE;
        return resp;
    }

    // 29. cWHealHospital (930460)
    @RPCMethodAnnotation
    public RPCBatch6Wave53A.CWHealHospitalResponse cWHealHospital(
            RequestContext context, RPCBatch6Wave53A.CWHealHospitalRequest request) {
        UserInfo user = context.getUser();
        List<Integer> soldiers = (request != null) ? request.soldiers : null;
        boolean directComplete = (request != null && request.directComplete != null) && request.directComplete.booleanValue();
        boolean useMojo = (request != null && request.useMojo != null) && request.useMojo.booleanValue();
        CampaignFightResult res = Batch6Wave53AService.instance.healCampaignFightHospital(user, 0L, soldiers, directComplete, useMojo);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave53A.CWHealHospitalResponse resp = new RPCBatch6Wave53A.CWHealHospitalResponse();
        resp.userData = Batch6Wave53AService.instance.buildCampWarUserArmy(user, res.state, res.myAlliance);
        return resp;
    }

    // 30. cWHospitalHarvest (930461)
    @RPCMethodAnnotation
    public RPCBatch6Wave53A.CWHospitalHarvestResponse cWHospitalHarvest(
            RequestContext context, RPCBatch6Wave53A.CWHospitalHarvestRequest request) {
        UserInfo user = context.getUser();
        CampaignFightResult res = Batch6Wave53AService.instance.harvestOrSpeedUpCampHospital(user, 0L, true);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave53A.CWHospitalHarvestResponse resp = new RPCBatch6Wave53A.CWHospitalHarvestResponse();
        resp.userData = Batch6Wave53AService.instance.buildCampWarUserArmy(user, res.state, res.myAlliance);
        return resp;
    }

    // 31. cWSpeedUpHospital (930462)
    @RPCMethodAnnotation
    public RPCBatch6Wave53A.CWSpeedUpHospitalResponse cWSpeedUpHospital(
            RequestContext context, RPCBatch6Wave53A.CWSpeedUpHospitalRequest request) {
        UserInfo user = context.getUser();
        CampaignFightResult res = Batch6Wave53AService.instance.harvestOrSpeedUpCampHospital(user, 0L, true);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave53A.CWSpeedUpHospitalResponse resp = new RPCBatch6Wave53A.CWSpeedUpHospitalResponse();
        resp.userData = Batch6Wave53AService.instance.buildCampWarUserArmy(user, res.state, res.myAlliance);
        return resp;
    }

    // 32. cWQueryStage (930463)
    @RPCMethodAnnotation
    public RPCBatch6Wave53A.CWQueryStageResponse cWQueryStage(
            RequestContext context, RPCBatch6Wave53A.CWQueryStageRequest request) {
        UserInfo user = context.getUser();
        CampaignFightResult res = Batch6Wave53AService.instance.queryCampaignFightInfo(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave53A.CWQueryStageResponse resp = new RPCBatch6Wave53A.CWQueryStageResponse();
        resp.battleScore = Integer.valueOf(res.state.battleScore);
        resp.goals = Batch6Wave53AService.instance.buildCampWarStageGoals(res.state);
        return resp;
    }

    // 33. cWRewardStage (930464)
    @RPCMethodAnnotation
    public RPCBatch6Wave53A.CWRewardStageResponse cWRewardStage(
            RequestContext context, RPCBatch6Wave53A.CWRewardStageRequest request) {
        UserInfo user = context.getUser();
        int goal = (request != null && request.goal != null) ? request.goal.intValue() : 0;
        CampaignFightResult res = Batch6Wave53AService.instance.claimCampaignFightStage(user, 0L, goal);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave53A.CWRewardStageResponse resp = new RPCBatch6Wave53A.CWRewardStageResponse();
        resp.battleScore = Integer.valueOf(res.state.battleScore);
        resp.goals = Batch6Wave53AService.instance.buildCampWarStageGoals(res.state);
        resp.rewards = res.grantedRewards;
        return resp;
    }

    // 34. cWQueryPayScore (930466)
    @RPCMethodAnnotation
    public RPCBatch6Wave53A.CWQueryPayScoreResponse cWQueryPayScore(
            RequestContext context, RPCBatch6Wave53A.CWQueryPayScoreRequest request) {
        UserInfo user = context.getUser();
        CampaignFightResult res = Batch6Wave53AService.instance.queryCampaignFightInfo(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        CampaignFightState s = res.state;
        RPCBatch6Wave53A.CWQueryPayScoreResponse resp = new RPCBatch6Wave53A.CWQueryPayScoreResponse();
        resp.score = Integer.valueOf(s.payScore);
        resp.hasRedTip = Boolean.valueOf(Batch6Wave53AService.instance.hasCampWarPayRedDot(s));
        resp.stages = Batch6Wave53AService.instance.buildCampWarPayStages(s);
        return resp;
    }

    // 35. cWPayScoreReward (930467)
    @RPCMethodAnnotation
    public RPCBatch6Wave53A.CWPayScoreRewardResponse cWPayScoreReward(
            RequestContext context, RPCBatch6Wave53A.CWPayScoreRewardRequest request) {
        UserInfo user = context.getUser();
        int stage = (request != null && request.stage != null) ? request.stage.intValue() : 1;
        CampaignFightResult res = Batch6Wave53AService.instance.claimCampaignFightPayScore(user, 0L, stage);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        CampaignFightState s = res.state;
        RPCBatch6Wave53A.CWPayScoreRewardResponse resp = new RPCBatch6Wave53A.CWPayScoreRewardResponse();
        resp.score = Integer.valueOf(s.payScore);
        resp.hasRedTip = Boolean.valueOf(Batch6Wave53AService.instance.hasCampWarPayRedDot(s));
        resp.stages = Batch6Wave53AService.instance.buildCampWarPayStages(s);
        resp.rewards = res.grantedRewards;
        return resp;
    }

    // 36. cWSetTroop (930468)
    @RPCMethodAnnotation
    public RPCBatch6Wave53A.CWSetTroopResponse cWSetTroop(
            RequestContext context, RPCBatch6Wave53A.CWSetTroopRequest request) {
        UserInfo user = context.getUser();
        List<Integer> soldiers = (request != null) ? request.soldiers : null;
        long fighterId = (request != null && request.fighterId != null) ? request.fighterId.longValue() : -1L;
        List<Integer> itemGids = (request != null) ? request.itemGids : null;
        CampaignFightResult res = Batch6Wave53AService.instance.setCampaignFightTroop(user, 0L, soldiers, fighterId, itemGids);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        ViewCampWarUserArmy ua = Batch6Wave53AService.instance.buildCampWarUserArmy(user, res.state, res.myAlliance);
        RPCBatch6Wave53A.CWSetTroopResponse resp = new RPCBatch6Wave53A.CWSetTroopResponse();
        resp.userData = ua;
        resp.userDataShort = ua;
        return resp;
    }

    // 37. cWSyncTerriScore (930469)
    @RPCMethodAnnotation
    public RPCBatch6Wave53A.CWSyncTerriScoreResponse cWSyncTerriScore(
            RequestContext context, RPCBatch6Wave53A.CWSyncTerriScoreRequest request) {
        UserInfo user = context.getUser();
        CampaignFightResult res = Batch6Wave53AService.instance.queryCampaignFightInfo(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave53A.CWSyncTerriScoreResponse resp = new RPCBatch6Wave53A.CWSyncTerriScoreResponse();
        resp.allianceScores = Batch6Wave53AService.instance.buildCampWarAllianceScores(res.state, res.myAlliance);
        resp.top3Users = Batch6Wave53AService.instance.buildCampWarTop3Users(user, res.state, res.myAlliance);
        resp.myRank = Integer.valueOf(1);
        return resp;
    }

    // 38. cWQueryAlliRank (930470)
    @RPCMethodAnnotation
    public RPCBatch6Wave53A.CWQueryAlliRankResponse cWQueryAlliRank(
            RequestContext context, RPCBatch6Wave53A.CWQueryAlliRankRequest request) {
        UserInfo user = context.getUser();
        CampaignFightResult res = Batch6Wave53AService.instance.queryCampaignFightInfo(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        List<ViewWave53AAlliance> list = Batch6Wave53AService.instance.buildCampWarAlliRankList(res.state, res.myAlliance);
        RPCBatch6Wave53A.CWQueryAlliRankResponse resp = new RPCBatch6Wave53A.CWQueryAlliRankResponse();
        resp.rankList = list;
        resp.selfAlliance = list.isEmpty() ? null : list.get(0);
        return resp;
    }

    // 39. cWQueryUserRank (930471)
    @RPCMethodAnnotation
    public RPCBatch6Wave53A.CWQueryUserRankResponse cWQueryUserRank(
            RequestContext context, RPCBatch6Wave53A.CWQueryUserRankRequest request) {
        UserInfo user = context.getUser();
        CampaignFightResult res = Batch6Wave53AService.instance.queryCampaignFightInfo(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave53A.CWQueryUserRankResponse resp = new RPCBatch6Wave53A.CWQueryUserRankResponse();
        resp.rank = Batch6Wave53AService.instance.buildCampWarUserRankBox(user, res.state, res.myAlliance);
        return resp;
    }

    // 40. cWLeave (930472)
    @RPCMethodAnnotation
    public RPCBatch6Wave53A.CWLeaveResponse cWLeave(
            RequestContext context, RPCBatch6Wave53A.CWLeaveRequest request) {
        UserInfo user = context.getUser();
        CampaignFightResult res = Batch6Wave53AService.instance.leaveCampaignFight(user, 0L, true);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave53A.CWLeaveResponse resp = new RPCBatch6Wave53A.CWLeaveResponse();
        resp.left = Boolean.TRUE;
        return resp;
    }

    // 41. cWGetDefenceInfo (930473)
    @RPCMethodAnnotation
    public RPCBatch6Wave53A.CWGetDefenceInfoResponse cWGetDefenceInfo(
            RequestContext context, RPCBatch6Wave53A.CWGetDefenceInfoRequest request) {
        UserInfo user = context.getUser();
        int nodeId = (request != null && request.nodeId != null) ? request.nodeId.intValue() : 0;
        CampaignFightResult res = Batch6Wave53AService.instance.getCampaignFightDefenceInfo(user, 0L, nodeId);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave53A.CWGetDefenceInfoResponse resp = new RPCBatch6Wave53A.CWGetDefenceInfoResponse();
        resp.troops = res.defenceTroops;
        resp.wildTroops = res.wildTroops;
        return resp;
    }

    // 42. cWEnd (930474)
    @RPCMethodAnnotation
    public RPCBatch6Wave53A.CWEndResponse cWEnd(
            RequestContext context, RPCBatch6Wave53A.CWEndRequest request) {
        UserInfo user = context.getUser();
        CampaignFightResult res = Batch6Wave53AService.instance.endCampaignFight(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave53A.CWEndResponse resp = new RPCBatch6Wave53A.CWEndResponse();
        resp.allianceResult = Integer.valueOf(res.endAllianceResult);
        resp.personRank = Integer.valueOf(res.endPersonRank);
        resp.personScore = Integer.valueOf(res.state.totalScore);
        resp.personBeforeScore = Integer.valueOf(res.endPersonBeforeScore);
        resp.personSingleScore = Integer.valueOf(res.state.battleScore);
        return resp;
    }

    // 43. cWShareNodePos (930476)
    @RPCMethodAnnotation
    public RPCBatch6Wave53A.CWShareNodePosResponse cWShareNodePos(
            RequestContext context, RPCBatch6Wave53A.CWShareNodePosRequest request) {
        UserInfo user = context.getUser();
        CampaignFightResult res = Batch6Wave53AService.instance.queryCampaignFightInfo(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave53A.CWShareNodePosResponse resp = new RPCBatch6Wave53A.CWShareNodePosResponse();
        resp.shared = Boolean.TRUE;
        return resp;
    }

    // 44. cWSyncBattleField (930479)
    @RPCMethodAnnotation
    public RPCBatch6Wave53A.CWSyncBattleFieldResponse cWSyncBattleField(
            RequestContext context, RPCBatch6Wave53A.CWSyncBattleFieldRequest request) {
        UserInfo user = context.getUser();
        CampaignFightResult res = Batch6Wave53AService.instance.queryCampaignFightInfo(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave53A.CWSyncBattleFieldResponse resp = new RPCBatch6Wave53A.CWSyncBattleFieldResponse();
        resp.mapData = Batch6Wave53AService.instance.buildCampWarMapData(user, res.state, res.myAlliance);
        resp.userData = Batch6Wave53AService.instance.buildCampWarUserArmy(user, res.state, res.myAlliance);
        resp.allianceScores = Batch6Wave53AService.instance.buildCampWarAllianceScores(res.state, res.myAlliance);
        resp.top3Users = Batch6Wave53AService.instance.buildCampWarTop3Users(user, res.state, res.myAlliance);
        resp.myRank = Integer.valueOf(1);
        return resp;
    }

    // 45. cWGetAllianceRecord (930482)
    @RPCMethodAnnotation
    public RPCBatch6Wave53A.CWGetAllianceRecordResponse cWGetAllianceRecord(
            RequestContext context, RPCBatch6Wave53A.CWGetAllianceRecordRequest request) {
        UserInfo user = context.getUser();
        CampaignFightResult res = Batch6Wave53AService.instance.queryCampaignFightInfo(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave53A.CWGetAllianceRecordResponse resp = new RPCBatch6Wave53A.CWGetAllianceRecordResponse();
        resp.records = Batch6Wave53AService.instance.buildCampWarAllianceRecords(res.state, res.myAlliance);
        return resp;
    }

    // 46. cWGetAllianceRecordRank (930483)
    @RPCMethodAnnotation
    public RPCBatch6Wave53A.CWGetAllianceRecordRankResponse cWGetAllianceRecordRank(
            RequestContext context, RPCBatch6Wave53A.CWGetAllianceRecordRankRequest request) {
        UserInfo user = context.getUser();
        CampaignFightResult res = Batch6Wave53AService.instance.queryCampaignFightInfo(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave53A.CWGetAllianceRecordRankResponse resp = new RPCBatch6Wave53A.CWGetAllianceRecordRankResponse();
        resp.userRank = Batch6Wave53AService.instance.buildCampWarUserRankBox(user, res.state, res.myAlliance);
        return resp;
    }

    // 47. cWQueryUserBp (930487)
    @RPCMethodAnnotation
    public RPCBatch6Wave53A.CWQueryUserBpResponse cWQueryUserBp(
            RequestContext context, RPCBatch6Wave53A.CWQueryUserBpRequest request) {
        UserInfo user = context.getUser();
        CampaignFightResult res = Batch6Wave53AService.instance.queryCampaignFightInfo(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        CampaignFightState s = res.state;
        RPCBatch6Wave53A.CWQueryUserBpResponse resp = new RPCBatch6Wave53A.CWQueryUserBpResponse();
        resp.stagePay = Integer.valueOf(s.bpStagePay);
        resp.score = Integer.valueOf(s.bpScore);
        resp.scorePrice = Integer.valueOf(Batch6Wave53AService.CF_BP_SCORE_PRICE);
        resp.rewardScore = Integer.valueOf(Math.min(Batch6Wave53AService.CF_BP_TASK_AUTO_SCORE, s.bpScore / 3));
        resp.alliScore = Integer.valueOf(Math.max(0, s.bpScore / 3));
        resp.personScore = Integer.valueOf(Math.min(Batch6Wave53AService.CF_BP_TASK_PERSON_LIMIT, Math.max(0, s.bpScore - (s.bpScore / 3))));
        resp.bpItems = Batch6Wave53AService.instance.buildCampWarBpItems(s);
        return resp;
    }

    // 48. cWUserBpReward (930488)
    @RPCMethodAnnotation
    public RPCBatch6Wave53A.CWUserBpRewardResponse cWUserBpReward(
            RequestContext context, RPCBatch6Wave53A.CWUserBpRewardRequest request) {
        UserInfo user = context.getUser();
        CampaignFightResult res = Batch6Wave53AService.instance.claimCampaignFightUserBp(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        CampaignFightState s = res.state;
        RPCBatch6Wave53A.CWUserBpRewardResponse resp = new RPCBatch6Wave53A.CWUserBpRewardResponse();
        resp.rewards = res.grantedRewards;
        resp.stagePay = Integer.valueOf(s.bpStagePay);
        resp.score = Integer.valueOf(s.bpScore);
        resp.scorePrice = Integer.valueOf(Batch6Wave53AService.CF_BP_SCORE_PRICE);
        resp.rewardScore = Integer.valueOf(Math.min(Batch6Wave53AService.CF_BP_TASK_AUTO_SCORE, s.bpScore / 3));
        resp.alliScore = Integer.valueOf(Math.max(0, s.bpScore / 3));
        resp.personScore = Integer.valueOf(Math.min(Batch6Wave53AService.CF_BP_TASK_PERSON_LIMIT, Math.max(0, s.bpScore - (s.bpScore / 3))));
        resp.bpItems = Batch6Wave53AService.instance.buildCampWarBpItems(s);
        return resp;
    }

    // 49. cWUserBpBuyScore (930489)
    @RPCMethodAnnotation
    public RPCBatch6Wave53A.CWUserBpBuyScoreResponse cWUserBpBuyScore(
            RequestContext context, RPCBatch6Wave53A.CWUserBpBuyScoreRequest request) {
        UserInfo user = context.getUser();
        int targetLevel = (request != null && request.level != null) ? request.level.intValue() : 0;
        CampaignFightResult res = Batch6Wave53AService.instance.buyCampaignFightBpScore(user, 0L, targetLevel);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        CampaignFightState s = res.state;
        RPCBatch6Wave53A.CWUserBpBuyScoreResponse resp = new RPCBatch6Wave53A.CWUserBpBuyScoreResponse();
        resp.stagePay = Integer.valueOf(s.bpStagePay);
        resp.score = Integer.valueOf(s.bpScore);
        resp.scorePrice = Integer.valueOf(Batch6Wave53AService.CF_BP_SCORE_PRICE);
        resp.rewardScore = Integer.valueOf(Math.min(Batch6Wave53AService.CF_BP_TASK_AUTO_SCORE, s.bpScore / 3));
        resp.alliScore = Integer.valueOf(Math.max(0, s.bpScore / 3));
        resp.personScore = Integer.valueOf(Math.min(Batch6Wave53AService.CF_BP_TASK_PERSON_LIMIT, Math.max(0, s.bpScore - (s.bpScore / 3))));
        resp.bpItems = Batch6Wave53AService.instance.buildCampWarBpItems(s);
        return resp;
    }

    // 50. cWQueryGroupRank (930490)
    @RPCMethodAnnotation
    public RPCBatch6Wave53A.CWQueryGroupRankResponse cWQueryGroupRank(
            RequestContext context, RPCBatch6Wave53A.CWQueryGroupRankRequest request) {
        UserInfo user = context.getUser();
        CampaignFightResult res = Batch6Wave53AService.instance.queryCampaignFightInfo(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        CampaignFightState s = res.state;
        int groupId = (request != null && request.group != null && request.group.intValue() >= 1)
                ? Math.min(Batch6Wave53AService.CF_MAX_GROUP_ID, request.group.intValue())
                : s.groupId;
        ViewCampWarUserRankBox box = Batch6Wave53AService.instance.buildCampWarUserRankBox(user, s, res.myAlliance);

        RPCBatch6Wave53A.CWQueryGroupRankResponse resp = new RPCBatch6Wave53A.CWQueryGroupRankResponse();
        resp.minServerId = Integer.valueOf((groupId - 1) * 10 + 1);
        resp.maxServerId = Integer.valueOf(groupId * 10);
        resp.maxGroupId = Integer.valueOf(Batch6Wave53AService.CF_MAX_GROUP_ID);
        resp.currentGroupId = Integer.valueOf(groupId);
        resp.myData = box.selfRank;
        resp.userList = box.rankList;
        return resp;
    }

    // 51. cWClearTip (930492)
    @RPCMethodAnnotation
    public RPCBatch6Wave53A.CWClearTipResponse cWClearTip(
            RequestContext context, RPCBatch6Wave53A.CWClearTipRequest request) {
        UserInfo user = context.getUser();
        CampaignFightResult res = Batch6Wave53AService.instance.clearCampaignFightTip(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave53A.CWClearTipResponse resp = new RPCBatch6Wave53A.CWClearTipResponse();
        resp.needShowAllocate = Boolean.FALSE;
        return resp;
    }

    // 52. cWGetCampRecord (930493)
    @RPCMethodAnnotation
    public RPCBatch6Wave53A.CWGetCampRecordResponse cWGetCampRecord(
            RequestContext context, RPCBatch6Wave53A.CWGetCampRecordRequest request) {
        UserInfo user = context.getUser();
        CampaignFightResult res = Batch6Wave53AService.instance.queryCampaignFightInfo(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        CampaignFightState s = res.state;
        int groupId = (request != null && request.group != null && request.group.intValue() >= 1)
                ? Math.min(Batch6Wave53AService.CF_MAX_GROUP_ID, request.group.intValue())
                : s.groupId;
        int campId = (request != null && request.campId != null && request.campId.intValue() == 2) ? 2 : 1;

        RPCBatch6Wave53A.CWGetCampRecordResponse resp = new RPCBatch6Wave53A.CWGetCampRecordResponse();
        resp.minServerId = Integer.valueOf((groupId - 1) * 10 + 1);
        resp.maxServerId = Integer.valueOf(groupId * 10);
        resp.maxGroupId = Integer.valueOf(Batch6Wave53AService.CF_MAX_GROUP_ID);
        resp.currentGroupId = Integer.valueOf(groupId);
        resp.records = Batch6Wave53AService.instance.buildCampWarCampRecords(s, res.myAlliance, groupId, campId);
        return resp;
    }

    // 53. cWEnter (930494)
    @RPCMethodAnnotation
    public RPCBatch6Wave53A.CWEnterResponse cWEnter(
            RequestContext context, RPCBatch6Wave53A.CWEnterRequest request) {
        UserInfo user = context.getUser();
        CampaignFightResult res = Batch6Wave53AService.instance.enterCampaignFight(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        CampaignFightState s = res.state;
        AllianceIdentity myAlli = res.myAlliance;
        long now = nowSec();

        RPCBatch6Wave53A.CWEnterResponse resp = new RPCBatch6Wave53A.CWEnterResponse();
        long fightStartSec = now - 600L;
        resp.startTime = Long.valueOf(fightStartSec * 1000L);
        resp.endTime = Long.valueOf((fightStartSec + Batch6Wave53AService.CF_FIGHT_DURATION_SEC) * 1000L);
        resp.selfBaseId = Integer.valueOf(Batch6Wave53AService.CF_SELF_BASE_NODE);
        resp.userData = Batch6Wave53AService.instance.buildCampWarUserArmy(user, s, myAlli);
        resp.inspireDatas = buildCampWarInspireSlots(s.inspireCount);
        resp.inspireCount = Integer.valueOf(s.inspireCount);
        resp.inspireAddLimit = Integer.valueOf(s.inspireCount * 6000);
        resp.personalScoreRank = Integer.valueOf(1);
        resp.topUserData = Batch6Wave53AService.instance.buildCampWarTop3Users(user, s, myAlli);
        resp.alliCityInfo = Batch6Wave53AService.instance.buildCampWarAlliCityInfo(myAlli);
        resp.allianceScores = Batch6Wave53AService.instance.buildCampWarAllianceScores(s, myAlli);
        resp.alliances = Batch6Wave53AService.instance.buildCampWarBattleAlliances(s, myAlli);
        resp.itemStates = Batch6Wave53AService.instance.buildCampWarItemStates(s);
        return resp;
    }

    // 54. cWBackHome (930495)
    @RPCMethodAnnotation
    public RPCBatch6Wave53A.CWBackHomeResponse cWBackHome(
            RequestContext context, RPCBatch6Wave53A.CWBackHomeRequest request) {
        UserInfo user = context.getUser();
        CampaignFightResult res = Batch6Wave53AService.instance.backHomeCampaignFight(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        ViewCampWarUserArmy ua = Batch6Wave53AService.instance.buildCampWarUserArmy(user, res.state, res.myAlliance);
        RPCBatch6Wave53A.CWBackHomeResponse resp = new RPCBatch6Wave53A.CWBackHomeResponse();
        resp.userData = ua;
        resp.userDataShort = ua;
        resp.mapData = Batch6Wave53AService.instance.buildCampWarMapData(user, res.state, res.myAlliance);
        return resp;
    }

    // 55. cWSetTroopItem (930496)
    @RPCMethodAnnotation
    public RPCBatch6Wave53A.CWSetTroopItemResponse cWSetTroopItem(
            RequestContext context, RPCBatch6Wave53A.CWSetTroopItemRequest request) {
        UserInfo user = context.getUser();
        List<Integer> itemGids = (request != null) ? request.itemGids : null;
        CampaignFightResult res = Batch6Wave53AService.instance.setCampaignFightTroopItem(user, 0L, itemGids);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        ViewCampWarUserArmy ua = Batch6Wave53AService.instance.buildCampWarUserArmy(user, res.state, res.myAlliance);
        RPCBatch6Wave53A.CWSetTroopItemResponse resp = new RPCBatch6Wave53A.CWSetTroopItemResponse();
        resp.userData = ua;
        resp.userDataShort = ua;
        return resp;
    }

    // 56. cWQuit (930498)
    @RPCMethodAnnotation
    public RPCBatch6Wave53A.CWQuitResponse cWQuit(
            RequestContext context, RPCBatch6Wave53A.CWQuitRequest request) {
        UserInfo user = context.getUser();
        CampaignFightResult res = Batch6Wave53AService.instance.leaveCampaignFight(user, 0L, false);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave53A.CWQuitResponse resp = new RPCBatch6Wave53A.CWQuitResponse();
        resp.quit = Boolean.TRUE;
        return resp;
    }
}
