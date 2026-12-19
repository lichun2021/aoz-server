package com.camelgames.doomsdayserver.rpc.impl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.gameplay13885.Batch6Wave52Service;
import com.camelgames.doomsdayserver.gameplay13885.Batch6Wave52Service.AllianceIdentity;
import com.camelgames.doomsdayserver.gameplay13885.Batch6Wave52Service.LeagueWarResult;
import com.camelgames.doomsdayserver.gameplay13885.Batch6Wave52Service.LeagueWarState;
import com.camelgames.doomsdayserver.gameplay13885.Batch6Wave52Service.LordWarResult;
import com.camelgames.doomsdayserver.gameplay13885.Batch6Wave52Service.LordWarState;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave52;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave52.ViewLeagueWarMatchUpInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave52.ViewLordWarMatchupInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave52.ViewWave52Alliance;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave52.ViewWave52User;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.rpc.RPCErrorType;

/**
 * AOZ 1.3.885 Phase 5 Wave 5.2 Official MessagePack RPC Handler (40 actions, ZERO collisions).
 *
 * Modules:
 *   A. 3077 SoloFight / LordWar (领主争霸):        17 actions (970500-970519)
 *   B. 3095 AllianceChampion / LeagueWar (联盟争霸): 23 actions (971500-971525)
 */
@RPCAnnotation
public class Batch6Wave52Handler {

    private static long nowSec() {
        return System.currentTimeMillis() / 1000L;
    }

    // =========================================================================
    // MODULE A: 3077 SoloFight / LordWar (17 RPCs: 970500 - 970519)
    // =========================================================================

    // 1. lordWarPanel (970500)
    @RPCMethodAnnotation
    public RPCBatch6Wave52.LordWarPanelResponse lordWarPanel(
            RequestContext context, RPCBatch6Wave52.LordWarPanelRequest request) {
        UserInfo user = context.getUser();
        LordWarResult res = Batch6Wave52Service.instance.queryLordWarPanel(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        LordWarState s = res.state;
        AllianceIdentity myAlli = res.myAlliance;
        long now = nowSec();
        List<ViewLordWarMatchupInfo> matches = Batch6Wave52Service.instance.buildLordWarMatchups(user, s, myAlli, false);

        RPCBatch6Wave52.LordWarPanelResponse resp = new RPCBatch6Wave52.LordWarPanelResponse();
        resp.allSoldierNum = Integer.valueOf(Batch6Wave52Service.sumSoldierCount(s.allSoldiers));
        resp.curSoldierNum = Integer.valueOf(Batch6Wave52Service.sumSoldierCount(s.curSoldiers));
        resp.bpTip = Integer.valueOf(Batch6Wave52Service.instance.hasLordWarBpRedDot(s) ? 1 : 0);
        resp.taskTip = Integer.valueOf(Batch6Wave52Service.instance.hasLordWarLevelRedDot(s) ? 1 : 0);
        resp.curPveLevel = Integer.valueOf(s.curPveLayer);
        resp.maxLayer = Integer.valueOf(s.maxLayer);
        resp.status = Integer.valueOf(s.status);
        resp.todayPveFinishTime = Long.valueOf(now + 7200L);
        resp.userStatus = Integer.valueOf(s.userStatus);
        resp.rankNewTip = Integer.valueOf(0);
        resp.allianceInfos = Batch6Wave52Service.instance.buildLordWarQualifierAlliances(user, s, myAlli);
        resp.matchInfos = matches;
        resp.selfMatchInfo = matches.isEmpty() ? null : matches.get(0);
        resp.betUserId = Long.valueOf(s.betUserId);
        resp.mojo = Integer.valueOf(s.betMojo);
        resp.dailyPopPanel = null;
        resp.bestUser = Batch6Wave52Service.instance.buildWave52User(
                user.getId(), user.getName(), myAlli.serverId,
                myAlli.allianceId, myAlli.shortName, myAlli.name, myAlli.flag,
                6800000, 1, s.rankScore, 160);
        resp.joinCityLvl = Integer.valueOf(Batch6Wave52Service.LW_JOIN_CITY_LVL);
        resp.nextStatusStartTime = Long.valueOf(now + 10800L);
        resp.recentSoldiers = Batch6Wave52Service.soldierMapToFlatList(s.allSoldiers);
        return resp;
    }

    // 2. lordWarRank (970501)
    @RPCMethodAnnotation
    public RPCBatch6Wave52.LordWarRankResponse lordWarRank(
            RequestContext context, RPCBatch6Wave52.LordWarRankRequest request) {
        UserInfo user = context.getUser();
        LordWarResult res = Batch6Wave52Service.instance.queryLordWarPanel(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave52.LordWarRankResponse resp = new RPCBatch6Wave52.LordWarRankResponse();
        Batch6Wave52Service.instance.populateLordWarRankResponse(user, res.state, res.myAlliance, resp);
        return resp;
    }

    // 3. lordWarBp (970502)
    @RPCMethodAnnotation
    public RPCBatch6Wave52.LordWarBpResponse lordWarBp(
            RequestContext context, RPCBatch6Wave52.LordWarBpRequest request) {
        UserInfo user = context.getUser();
        int opType = (request != null && request.opType != null) ? request.opType.intValue() : 0;
        int target = (request != null && request.target != null) ? request.target.intValue() : 0;
        LordWarResult res = Batch6Wave52Service.instance.handleLordWarBp(user, 0L, opType, target);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        LordWarState s = res.state;
        RPCBatch6Wave52.LordWarBpResponse resp = new RPCBatch6Wave52.LordWarBpResponse();
        resp.buy = Boolean.valueOf(s.bpUnlocked);
        resp.specialShowIcon = Batch6Wave52Service.instance.buildLordWarBpSpecialShow();
        resp.specialShowTop = Batch6Wave52Service.instance.buildLordWarBpSpecialShow();
        resp.exp = Integer.valueOf(s.bpExp);
        resp.confs = Batch6Wave52Service.instance.buildLordWarBpTiers(s);
        resp.tasks = Batch6Wave52Service.instance.buildLordWarBpTasks(s);
        resp.taskLeftTime = Long.valueOf(nowSec() + 86400L);
        resp.canDrawRwTime = Integer.valueOf(s.bpGachaLeft);
        resp.drawRwList = Batch6Wave52Service.instance.buildLordWarBpGachaPool();
        // CRITICAL: keep rewards null on opType == 0 so client doesn't auto-pop reward dialog on panel open
        resp.rewards = (opType == 0) ? null : res.grantedRewards;
        return resp;
    }

    // 4. lordWarLevelReward (970503)
    @RPCMethodAnnotation
    public RPCBatch6Wave52.LordWarLevelRewardResponse lordWarLevelReward(
            RequestContext context, RPCBatch6Wave52.LordWarLevelRewardRequest request) {
        UserInfo user = context.getUser();
        int target = (request != null && request.target != null) ? request.target.intValue() : 1;
        LordWarResult res = Batch6Wave52Service.instance.claimLordWarLevelReward(user, 0L, target);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave52.LordWarLevelRewardResponse resp = new RPCBatch6Wave52.LordWarLevelRewardResponse();
        resp.target = Integer.valueOf(target);
        resp.rewards = res.grantedRewards;
        resp.levels = Batch6Wave52Service.instance.buildLordWarLevelTiers(res.state);
        return resp;
    }

    // 5. lordWarTroopSetting (970505)
    @RPCMethodAnnotation
    public RPCBatch6Wave52.LordWarTroopSettingResponse lordWarTroopSetting(
            RequestContext context, RPCBatch6Wave52.LordWarTroopSettingRequest request) {
        UserInfo user = context.getUser();
        int syncBuff = (request != null && request.syncBuff != null) ? request.syncBuff.intValue() : 0;
        List<Integer> soldiers = (request != null) ? request.soldiers : null;
        long fighterId = (request != null && request.fighterId != null) ? request.fighterId.longValue() : 0L;
        LordWarResult res = Batch6Wave52Service.instance.setLordWarTroops(user, 0L, syncBuff, soldiers, fighterId);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        LordWarState s = res.state;
        RPCBatch6Wave52.LordWarTroopSettingResponse resp = new RPCBatch6Wave52.LordWarTroopSettingResponse();
        resp.allSoldiers = Batch6Wave52Service.soldierMapToFlatList(s.allSoldiers);
        resp.curSoldiers = Batch6Wave52Service.soldierMapToFlatList(s.curSoldiers);
        resp.allSoldierNum = Integer.valueOf(Batch6Wave52Service.sumSoldierCount(s.allSoldiers));
        resp.curSoldierNum = Integer.valueOf(Batch6Wave52Service.sumSoldierCount(s.curSoldiers));
        return resp;
    }

    // 6. lordWarPve (970506)
    @RPCMethodAnnotation
    public RPCBatch6Wave52.LordWarPveResponse lordWarPve(
            RequestContext context, RPCBatch6Wave52.LordWarPveRequest request) {
        UserInfo user = context.getUser();
        int opType = (request != null && request.opType != null) ? request.opType.intValue() : 0;
        int gid = (request != null && request.gid != null) ? request.gid.intValue() : 0;
        int costGid = (request != null && request.costGid != null) ? request.costGid.intValue() : 0;
        int costNum = (request != null && request.costNum != null) ? request.costNum.intValue() : 0;
        LordWarResult res = Batch6Wave52Service.instance.executeLordWarPve(user, 0L, opType, gid, costGid, costNum);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        LordWarState s = res.state;
        RPCBatch6Wave52.LordWarPveResponse resp = new RPCBatch6Wave52.LordWarPveResponse();
        resp.buffs = new ArrayList<Integer>(s.pveBuffs);
        resp.layerData = Batch6Wave52Service.instance.toLordWarLayerViews(s);
        resp.battle = res.lastBattleData;
        resp.viewMailLordWarPve = res.lastPveMail;
        resp.allSoldiers = Batch6Wave52Service.soldierMapToFlatList(s.allSoldiers);
        resp.curSoldiers = Batch6Wave52Service.soldierMapToFlatList(s.curSoldiers);
        resp.attackWin = Integer.valueOf(res.attackWin);
        resp.accumulateLayersTip = Integer.valueOf(Batch6Wave52Service.instance.hasLordWarLevelRedDot(s) ? 1 : 0);
        resp.cheatNum = Integer.valueOf(s.cheatBuyNum);
        return resp;
    }

    // 7. lordWarTroopDetail (970507)
    @RPCMethodAnnotation
    public RPCBatch6Wave52.LordWarTroopDetailResponse lordWarTroopDetail(
            RequestContext context, RPCBatch6Wave52.LordWarTroopDetailRequest request) {
        UserInfo user = context.getUser();
        long tarUid = (request != null && request.tarUserId != null) ? request.tarUserId.longValue() : user.getId();
        int pre = (request != null && request.pre != null) ? request.pre.intValue() : 0;
        LordWarResult res = Batch6Wave52Service.instance.queryLordWarTroopDetail(user, 0L, tarUid, pre);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        LordWarState s = res.state;
        AllianceIdentity myAlli = res.myAlliance;
        boolean isSelf = (res.detailTargetUid == user.getId());

        RPCBatch6Wave52.LordWarTroopDetailResponse resp = new RPCBatch6Wave52.LordWarTroopDetailResponse();
        Map<Integer, Integer> army = isSelf
                ? (pre > 0 ? s.allSoldiers : s.curSoldiers)
                : Batch6Wave52Service.defaultMirrorArmy();
        resp.troopSoldiers = Batch6Wave52Service.soldierMapToFlatList(army);
        resp.allSoldierNum = Integer.valueOf(Batch6Wave52Service.sumSoldierCount(isSelf ? s.allSoldiers : army));
        resp.surplusSoldiers = Batch6Wave52Service.soldierMapToFlatList(isSelf ? s.curSoldiers : army);
        // e_d expects buff IDs (1..30) matching SFWarConfig.buffConfMap[id]
        resp.effectDatas = isSelf ? new ArrayList<Integer>(s.pveBuffs) : Arrays.asList(Integer.valueOf(1), Integer.valueOf(5));
        resp.itemBuffs = new ArrayList<Integer>();
        resp.itemBuffs2 = new ArrayList<Integer>();
        resp.techs = Batch6Wave52Service.defaultTechAttrs();
        resp.crossAttri = new ArrayList<Integer>();
        resp.warriorMagics = new ArrayList<Integer>();
        resp.totemGid = Integer.valueOf(0);
        resp.fightPower = Integer.valueOf(0);
        resp.titanPowerList = new ArrayList<Integer>();
        if (isSelf) {
            resp.user = Batch6Wave52Service.instance.buildWave52User(
                    user.getId(), user.getName(), myAlli.serverId,
                    myAlli.allianceId, myAlli.shortName, myAlli.name, myAlli.flag,
                    6800000, 1, s.rankScore, 0);
        } else {
            int idx = (int) (Math.abs(res.detailTargetUid) % 8L);
            resp.user = Batch6Wave52Service.instance.buildSimLordWarUser(idx, 0);
            resp.user.id = Long.valueOf(res.detailTargetUid);
        }
        return resp;
    }

    // 8. lordWarBet (970508)
    @RPCMethodAnnotation
    public RPCBatch6Wave52.LordWarBetResponse lordWarBet(
            RequestContext context, RPCBatch6Wave52.LordWarBetRequest request) {
        UserInfo user = context.getUser();
        long matchupId = (request != null && request.matchupId != null) ? request.matchupId.longValue() : 1001L;
        long tarUserId = (request != null && request.tarUserId != null) ? request.tarUserId.longValue() : 0L;
        int mojo = (request != null && request.mojo != null) ? request.mojo.intValue() : 100;
        LordWarResult res = Batch6Wave52Service.instance.betLordWar(user, 0L, matchupId, tarUserId, mojo);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        LordWarState s = res.state;
        RPCBatch6Wave52.LordWarBetResponse resp = new RPCBatch6Wave52.LordWarBetResponse();
        resp.matchupId = Long.valueOf(s.betMatchupId);
        resp.betUserId = Long.valueOf(s.betUserId);
        resp.mojo = Integer.valueOf(s.betMojo);
        return resp;
    }

    // 9. lordWarBattleReport (970509)
    @RPCMethodAnnotation
    public RPCBatch6Wave52.LordWarBattleReportResponse lordWarBattleReport(
            RequestContext context, RPCBatch6Wave52.LordWarBattleReportRequest request) {
        UserInfo user = context.getUser();
        long id = (request != null && request.id != null) ? request.id.longValue() : 0L;
        LordWarResult res = Batch6Wave52Service.instance.queryLordWarBattleReport(user, 0L, id);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave52.LordWarBattleReportResponse resp = new RPCBatch6Wave52.LordWarBattleReportResponse();
        resp.report = res.lastBattleData;
        return resp;
    }

    // 10. lordWarBattleMailPvp (970510)
    @RPCMethodAnnotation
    public RPCBatch6Wave52.LordWarBattleMailPvpResponse lordWarBattleMailPvp(
            RequestContext context, RPCBatch6Wave52.LordWarBattleMailPvpRequest request) {
        UserInfo user = context.getUser();
        long matchupId = (request != null && request.matchupId != null) ? request.matchupId.longValue() : 1001L;
        LordWarResult res = Batch6Wave52Service.instance.queryLordWarBattleMailPvp(user, 0L, matchupId);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave52.LordWarBattleMailPvpResponse resp = new RPCBatch6Wave52.LordWarBattleMailPvpResponse();
        resp.mail = res.pvpMail;
        return resp;
    }

    // 11. lordWarYesterdayReport (970511)
    @RPCMethodAnnotation
    public RPCBatch6Wave52.LordWarYesterdayReportResponse lordWarYesterdayReport(
            RequestContext context, RPCBatch6Wave52.LordWarYesterdayReportRequest request) {
        UserInfo user = context.getUser();
        LordWarResult res = Batch6Wave52Service.instance.queryLordWarYesterdayReport(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave52.LordWarYesterdayReportResponse resp = new RPCBatch6Wave52.LordWarYesterdayReportResponse();
        resp.matchInfos = res.yesterdayMatches;
        return resp;
    }

    // 12. lordWarPveBattleHistory (970512)
    @RPCMethodAnnotation
    public RPCBatch6Wave52.LordWarPveBattleHistoryResponse lordWarPveBattleHistory(
            RequestContext context, RPCBatch6Wave52.LordWarPveBattleHistoryRequest request) {
        UserInfo user = context.getUser();
        LordWarResult res = Batch6Wave52Service.instance.queryLordWarPveHistory(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave52.LordWarPveBattleHistoryResponse resp = new RPCBatch6Wave52.LordWarPveBattleHistoryResponse();
        resp.list = Batch6Wave52Service.instance.toLordWarPveHistoryViews(user, res.state, res.myAlliance);
        return resp;
    }

    // 13. lordWarTroopCure (970513)
    @RPCMethodAnnotation
    public RPCBatch6Wave52.LordWarTroopCureResponse lordWarTroopCure(
            RequestContext context, RPCBatch6Wave52.LordWarTroopCureRequest request) {
        UserInfo user = context.getUser();
        int itemGid = (request != null && request.itemGid != null) ? request.itemGid.intValue() : 0;
        LordWarResult res = Batch6Wave52Service.instance.cureLordWarTroops(user, 0L, itemGid);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        LordWarState s = res.state;
        RPCBatch6Wave52.LordWarTroopCureResponse resp = new RPCBatch6Wave52.LordWarTroopCureResponse();
        resp.allSoldiers = Batch6Wave52Service.soldierMapToFlatList(s.allSoldiers);
        resp.curSoldiers = Batch6Wave52Service.soldierMapToFlatList(s.curSoldiers);
        return resp;
    }

    // 14. lordWarSignUp (970514)
    @RPCMethodAnnotation
    public RPCBatch6Wave52.LordWarSignUpResponse lordWarSignUp(
            RequestContext context, RPCBatch6Wave52.LordWarSignUpRequest request) {
        UserInfo user = context.getUser();
        LordWarResult res = Batch6Wave52Service.instance.signUpLordWar(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        LordWarState s = res.state;
        RPCBatch6Wave52.LordWarSignUpResponse resp = new RPCBatch6Wave52.LordWarSignUpResponse();
        resp.signed = Boolean.valueOf(s.signedUp);
        resp.userStatus = Integer.valueOf(s.userStatus);
        resp.status = Integer.valueOf(s.status);
        return resp;
    }

    // 15. lordWarLevelPanel (970516)
    @RPCMethodAnnotation
    public RPCBatch6Wave52.LordWarLevelPanelResponse lordWarLevelPanel(
            RequestContext context, RPCBatch6Wave52.LordWarLevelPanelRequest request) {
        UserInfo user = context.getUser();
        LordWarResult res = Batch6Wave52Service.instance.queryLordWarLevelPanel(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        LordWarState s = res.state;
        RPCBatch6Wave52.LordWarLevelPanelResponse resp = new RPCBatch6Wave52.LordWarLevelPanelResponse();
        resp.curPveLevel = Integer.valueOf(s.curPveLayer);
        resp.maxLayer = Integer.valueOf(s.maxLayer);
        resp.levels = Batch6Wave52Service.instance.buildLordWarLevelTiers(s);
        return resp;
    }

    // 16. lordWarBuyItem (970518)
    @RPCMethodAnnotation
    public RPCBatch6Wave52.LordWarBuyItemResponse lordWarBuyItem(
            RequestContext context, RPCBatch6Wave52.LordWarBuyItemRequest request) {
        UserInfo user = context.getUser();
        int gid = (request != null && request.gid != null) ? request.gid.intValue() : 0;
        int count = (request != null && request.count != null) ? request.count.intValue() : 1;
        LordWarResult res = Batch6Wave52Service.instance.buyLordWarItem(user, 0L, gid, count);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave52.LordWarBuyItemResponse resp = new RPCBatch6Wave52.LordWarBuyItemResponse();
        resp.cheatNum = Integer.valueOf(res.state.cheatBuyNum);
        resp.rewards = res.grantedRewards;
        return resp;
    }

    // 17. lordWarTechChangeTip (970519)
    @RPCMethodAnnotation
    public RPCBatch6Wave52.LordWarTechChangeTipResponse lordWarTechChangeTip(
            RequestContext context, RPCBatch6Wave52.LordWarTechChangeTipRequest request) {
        UserInfo user = context.getUser();
        LordWarResult res = Batch6Wave52Service.instance.ackLordWarTechChangeTip(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave52.LordWarTechChangeTipResponse resp = new RPCBatch6Wave52.LordWarTechChangeTipResponse();
        resp.tip = Integer.valueOf(0);
        return resp;
    }

    // =========================================================================
    // MODULE B: 3095 AllianceChampion / LeagueWar (23 RPCs: 971500 - 971525)
    // =========================================================================

    // 18. leagueWarPanel (971500)
    @RPCMethodAnnotation
    public RPCBatch6Wave52.LeagueWarPanelResponse leagueWarPanel(
            RequestContext context, RPCBatch6Wave52.LeagueWarPanelRequest request) {
        UserInfo user = context.getUser();
        LeagueWarResult res = Batch6Wave52Service.instance.queryLeagueWarPanel(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        LeagueWarState s = res.state;
        AllianceIdentity myAlli = res.myAlliance;
        long now = nowSec();
        List<ViewLeagueWarMatchUpInfo> matches = Batch6Wave52Service.instance.buildLeagueWarMatchups(s, myAlli, false);
        ViewWave52Alliance bestAlli = Batch6Wave52Service.instance.buildWave52Alliance(
                myAlli.allianceId, myAlli.shortName, myAlli.name, myAlli.flag,
                myAlli.serverId, myAlli.power, myAlli.memberCount, 1, 3200L, s.starNum, 180, 2);

        RPCBatch6Wave52.LeagueWarPanelResponse resp = new RPCBatch6Wave52.LeagueWarPanelResponse();
        resp.joinCityLvl = Integer.valueOf(Batch6Wave52Service.AC_JOIN_CITY_LVL);
        resp.eligibility = Integer.valueOf(s.eligibility ? 1 : 0);
        resp.dailyPopPanel = null;
        resp.status = Integer.valueOf(s.status);
        resp.nextStatusStartTime = Long.valueOf(now + 10800L);
        resp.todayAdjustFinishTime = Long.valueOf(now + 7200L);
        resp.groupAlliInfos = Batch6Wave52Service.instance.buildLeagueWarGroupAlliances(s, myAlli);
        resp.groupAllianceRank = Integer.valueOf(s.groupRank);
        resp.groupWinCount = Integer.valueOf(s.groupWinCount);
        resp.preTopN = Integer.valueOf(Batch6Wave52Service.AC_PRE_TOP_N);
        resp.id = Long.valueOf(2001L);
        resp.betAlliId = Long.valueOf(s.betAlliId);
        // CRITICAL: mojo == 0 enables bet dice button in alliancechampion_schedule_itemui.txt:15
        resp.mojo = Integer.valueOf(s.betMojo);
        resp.starNum = Integer.valueOf(s.starNum);
        resp.matchUpInfos = matches;
        resp.selfMatchInfo = matches.isEmpty() ? null : matches.get(0);
        resp.bestAlli = bestAlli;
        resp.buffList = Batch6Wave52Service.instance.toLeagueWarBuffFlatList(s);
        resp.buffLevel = Integer.valueOf(s.soldierBuffLevel);
        resp.topN = Integer.valueOf(Batch6Wave52Service.AC_TOP_N);
        resp.groupDailyFightCount = Integer.valueOf(Batch6Wave52Service.AC_GROUP_DAILY_FIGHT);
        resp.bpTip = Integer.valueOf(Batch6Wave52Service.instance.hasLeagueWarBpRedDot(s) ? 1 : 0);
        resp.accTip = Integer.valueOf(Batch6Wave52Service.instance.hasLeagueWarAccRedDot(s) ? 1 : 0);
        resp.alliBuffs = Batch6Wave52Service.instance.buildLeagueWarAlliBuffViews();
        // CRITICAL: status_list[2] == 3 so GetAllianceChampionStageByDay(3) returns non-nil rank divisor!
        resp.statusList = Arrays.asList(
                Integer.valueOf(1), Integer.valueOf(3), Integer.valueOf(4),
                Integer.valueOf(5), Integer.valueOf(6));
        resp.userBuff = Integer.valueOf(1);
        resp.shop = Integer.valueOf(1);
        resp.numLimit = Integer.valueOf(Batch6Wave52Service.AC_NUM_LIMIT);
        resp.itemLimit = Integer.valueOf(Batch6Wave52Service.AC_ITEM_LIMIT);
        resp.victoryTimes = Integer.valueOf(Batch6Wave52Service.AC_VICTORY_TIMES);
        // CRITICAL: 9 ints [min1,max1,s1, min2,max2,s2, min3,max3,s3] for dd_fp_alliancechampionrule.txt:202
        resp.groupStageStar = Arrays.asList(
                Integer.valueOf(1), Integer.valueOf(1), Integer.valueOf(3),
                Integer.valueOf(2), Integer.valueOf(2), Integer.valueOf(2),
                Integer.valueOf(3), Integer.valueOf(4), Integer.valueOf(1));
        resp.diff = Integer.valueOf(2);
        resp.entryLimit = Integer.valueOf(Batch6Wave52Service.AC_ENTRY_LIMIT);
        return resp;
    }

    // 19. leagueWarRank (971501)
    @RPCMethodAnnotation
    public RPCBatch6Wave52.LeagueWarRankResponse leagueWarRank(
            RequestContext context, RPCBatch6Wave52.LeagueWarRankRequest request) {
        UserInfo user = context.getUser();
        LeagueWarResult res = Batch6Wave52Service.instance.queryLeagueWarPanel(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave52.LeagueWarRankResponse resp = new RPCBatch6Wave52.LeagueWarRankResponse();
        Batch6Wave52Service.instance.populateLeagueWarRankResponse(res.state, res.myAlliance, resp);
        return resp;
    }

    // 20. leagueWarAdjust (971502)
    @RPCMethodAnnotation
    public RPCBatch6Wave52.LeagueWarAdjustResponse leagueWarAdjust(
            RequestContext context, RPCBatch6Wave52.LeagueWarAdjustRequest request) {
        UserInfo user = context.getUser();
        long tarUid = (request != null && request.tarUserId != null) ? request.tarUserId.longValue() : user.getId();
        int srcLane = (request != null && request.sourceLane != null) ? request.sourceLane.intValue() : 0;
        int srcIdx = (request != null && request.sourceIndex != null) ? request.sourceIndex.intValue() : 0;
        int tgtLane = (request != null && request.targetLane != null) ? request.targetLane.intValue() : 1;
        int tgtIdx = (request != null && request.targetIndex != null) ? request.targetIndex.intValue() : 1;
        LeagueWarResult res = Batch6Wave52Service.instance.adjustLeagueWarLineup(
                user, 0L, tarUid, srcLane, srcIdx, tgtLane, tgtIdx);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave52.LeagueWarAdjustResponse resp = new RPCBatch6Wave52.LeagueWarAdjustResponse();
        resp.infos = res.armyInfos;
        Batch6Wave52Service.instance.pushLeagueWarLineupUpdate(user, res.armyInfos);
        return resp;
    }

    // 21. leagueWarLaneSwap (971503)
    @RPCMethodAnnotation
    public RPCBatch6Wave52.LeagueWarLaneSwapResponse leagueWarLaneSwap(
            RequestContext context, RPCBatch6Wave52.LeagueWarLaneSwapRequest request) {
        UserInfo user = context.getUser();
        int lane1 = (request != null && request.lane1 != null) ? request.lane1.intValue() : 1;
        int lane2 = (request != null && request.lane2 != null) ? request.lane2.intValue() : 2;
        LeagueWarResult res = Batch6Wave52Service.instance.swapLeagueWarLanes(user, 0L, lane1, lane2);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave52.LeagueWarLaneSwapResponse resp = new RPCBatch6Wave52.LeagueWarLaneSwapResponse();
        resp.infos = res.armyInfos;
        Batch6Wave52Service.instance.pushLeagueWarLineupUpdate(user, res.armyInfos);
        return resp;
    }

    // 22. leagueWarLineup (971504)
    @RPCMethodAnnotation
    public RPCBatch6Wave52.LeagueWarLineupResponse leagueWarLineup(
            RequestContext context, RPCBatch6Wave52.LeagueWarLineupRequest request) {
        UserInfo user = context.getUser();
        LeagueWarResult res = Batch6Wave52Service.instance.queryLeagueWarLineup(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        LeagueWarState s = res.state;
        RPCBatch6Wave52.LeagueWarLineupResponse resp = new RPCBatch6Wave52.LeagueWarLineupResponse();
        resp.allianceTreasureScore = Integer.valueOf(s.alliBuffPoint);
        resp.itemUseList = Batch6Wave52Service.instance.toLeagueWarItemUseFlatList(s);
        resp.infos = res.armyInfos;
        return resp;
    }

    // 23. leagueWarYesterdayReport (971505)
    @RPCMethodAnnotation
    public RPCBatch6Wave52.LeagueWarYesterdayReportResponse leagueWarYesterdayReport(
            RequestContext context, RPCBatch6Wave52.LeagueWarYesterdayReportRequest request) {
        UserInfo user = context.getUser();
        LeagueWarResult res = Batch6Wave52Service.instance.queryLeagueWarYesterdayReport(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave52.LeagueWarYesterdayReportResponse resp = new RPCBatch6Wave52.LeagueWarYesterdayReportResponse();
        resp.matchInfos = res.yesterdayMatches;
        return resp;
    }

    // 24. leagueWarItem (971506)
    @RPCMethodAnnotation
    public RPCBatch6Wave52.LeagueWarItemResponse leagueWarItem(
            RequestContext context, RPCBatch6Wave52.LeagueWarItemRequest request) {
        UserInfo user = context.getUser();
        int opType = (request != null && request.opType != null) ? request.opType.intValue() : 1;
        int itemGid = (request != null && request.itemGid != null) ? request.itemGid.intValue() : 0;
        long tarUid = (request != null && request.targetUserId != null) ? request.targetUserId.longValue() : user.getId();
        LeagueWarResult res = Batch6Wave52Service.instance.operateLeagueWarItem(user, 0L, opType, itemGid, tarUid);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave52.LeagueWarItemResponse resp = new RPCBatch6Wave52.LeagueWarItemResponse();
        resp.info = res.singleArmyInfo;
        resp.itemUseList = Batch6Wave52Service.instance.toLeagueWarItemUseFlatList(res.state);
        if (res.singleArmyInfo != null) {
            Batch6Wave52Service.instance.pushLeagueWarLineupUpdate(user, Collections.singletonList(res.singleArmyInfo));
        }
        return resp;
    }

    // 25. leagueWarTroopSetting (971507)
    @RPCMethodAnnotation
    public RPCBatch6Wave52.LeagueWarTroopSettingResponse leagueWarTroopSetting(
            RequestContext context, RPCBatch6Wave52.LeagueWarTroopSettingRequest request) {
        UserInfo user = context.getUser();
        int syncBuff = (request != null && request.syncBuff != null) ? request.syncBuff.intValue() : 0;
        List<Integer> soldiers = (request != null) ? request.soldiers : null;
        long fighterId = (request != null && request.fighterId != null) ? request.fighterId.longValue() : 0L;
        int advLvl = (request != null && request.fighterAdvanceLevel != null) ? request.fighterAdvanceLevel.intValue() : 0;
        int advNum = (request != null && request.fighterAdvanceNum != null) ? request.fighterAdvanceNum.intValue() : 0;
        LeagueWarResult res = Batch6Wave52Service.instance.setLeagueWarTroops(
                user, 0L, syncBuff, soldiers, fighterId, advLvl, advNum);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave52.LeagueWarTroopSettingResponse resp = new RPCBatch6Wave52.LeagueWarTroopSettingResponse();
        resp.info = res.singleArmyInfo;
        if (res.singleArmyInfo != null) {
            Batch6Wave52Service.instance.pushLeagueWarLineupUpdate(user, Collections.singletonList(res.singleArmyInfo));
        }
        return resp;
    }

    // 26. leagueWarTroopDetail (971508)
    @RPCMethodAnnotation
    public RPCBatch6Wave52.LeagueWarTroopDetailResponse leagueWarTroopDetail(
            RequestContext context, RPCBatch6Wave52.LeagueWarTroopDetailRequest request) {
        UserInfo user = context.getUser();
        long tarUid = (request != null && request.tarUserId != null) ? request.tarUserId.longValue() : user.getId();
        LeagueWarResult res = Batch6Wave52Service.instance.queryLeagueWarTroopDetail(user, 0L, tarUid);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        LeagueWarState s = res.state;
        AllianceIdentity myAlli = res.myAlliance;
        boolean isSelf = (res.detailTargetUid == user.getId());
        Map<Integer, Integer> army = isSelf ? s.soldiers : Batch6Wave52Service.defaultMirrorArmy();

        RPCBatch6Wave52.LeagueWarTroopDetailResponse resp = new RPCBatch6Wave52.LeagueWarTroopDetailResponse();
        resp.troopSoldiers = Batch6Wave52Service.soldierMapToFlatList(army);
        resp.allSoldierNum = Integer.valueOf(Batch6Wave52Service.sumSoldierCount(army));
        resp.buffList = isSelf
                ? Batch6Wave52Service.instance.toLeagueWarPositiveBuffFlatList(s)
                : Arrays.asList(Integer.valueOf(50397497), Integer.valueOf(40), Integer.valueOf(50397528), Integer.valueOf(40));
        resp.itemBuffs = new ArrayList<Integer>();
        resp.itemBuffs2 = new ArrayList<Integer>();
        resp.crossAttri = new ArrayList<Integer>();
        resp.warriorMagics = new ArrayList<Integer>();
        resp.totemGid = Integer.valueOf(0);
        resp.fightPower = Integer.valueOf(0);
        resp.titanPowerList = new ArrayList<Integer>();
        ViewWave52User vu = Batch6Wave52Service.instance.buildWave52User(
                res.detailTargetUid,
                isSelf ? user.getName() : ("Ally#" + res.detailTargetUid),
                myAlli.serverId, myAlli.allianceId, myAlli.shortName, myAlli.name, myAlli.flag,
                isSelf ? 6800000 : 5400000, 1, 0L, 0);
        vu.battleTechs = Batch6Wave52Service.defaultTechAttrs();
        resp.user = vu;
        return resp;
    }

    // 27. leagueWarBet (971509)
    @RPCMethodAnnotation
    public RPCBatch6Wave52.LeagueWarBetResponse leagueWarBet(
            RequestContext context, RPCBatch6Wave52.LeagueWarBetRequest request) {
        UserInfo user = context.getUser();
        long matchupId = (request != null && request.matchupId != null) ? request.matchupId.longValue() : 2001L;
        long tarAlliId = (request != null && request.tarAlliId != null) ? request.tarAlliId.longValue() : 0L;
        int mojo = (request != null && request.mojo != null) ? request.mojo.intValue() : 100;
        LeagueWarResult res = Batch6Wave52Service.instance.betLeagueWar(user, 0L, matchupId, tarAlliId, mojo);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        LeagueWarState s = res.state;
        RPCBatch6Wave52.LeagueWarBetResponse resp = new RPCBatch6Wave52.LeagueWarBetResponse();
        resp.betAlliId = Long.valueOf(s.betAlliId);
        resp.mojo = Integer.valueOf(s.betMojo);
        return resp;
    }

    // 28. leagueWarBattleReport (971510)
    @RPCMethodAnnotation
    public RPCBatch6Wave52.LeagueWarBattleReportResponse leagueWarBattleReport(
            RequestContext context, RPCBatch6Wave52.LeagueWarBattleReportRequest request) {
        UserInfo user = context.getUser();
        long id = (request != null && request.id != null) ? request.id.longValue() : 0L;
        LeagueWarResult res = Batch6Wave52Service.instance.queryLeagueWarBattleReport(user, 0L, id);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave52.LeagueWarBattleReportResponse resp = new RPCBatch6Wave52.LeagueWarBattleReportResponse();
        resp.report = res.battleReport;
        return resp;
    }

    // 29. leagueWarBattleMail (971511)
    @RPCMethodAnnotation
    public RPCBatch6Wave52.LeagueWarBattleMailResponse leagueWarBattleMail(
            RequestContext context, RPCBatch6Wave52.LeagueWarBattleMailRequest request) {
        UserInfo user = context.getUser();
        long mailId = (request != null && request.mailId != null) ? request.mailId.longValue() : 880001L;
        LeagueWarResult res = Batch6Wave52Service.instance.queryLeagueWarBattleMail(user, 0L, mailId);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave52.LeagueWarBattleMailResponse resp = new RPCBatch6Wave52.LeagueWarBattleMailResponse();
        resp.mail = res.battleMail;
        return resp;
    }

    // 30. leagueWarBattleReplay (971512)
    @RPCMethodAnnotation
    public RPCBatch6Wave52.LeagueWarBattleReplayResponse leagueWarBattleReplay(
            RequestContext context, RPCBatch6Wave52.LeagueWarBattleReplayRequest request) {
        UserInfo user = context.getUser();
        long matchupId = (request != null && request.matchupId != null) ? request.matchupId.longValue() : 2001L;
        long alliId = (request != null && request.alliId != null) ? request.alliId.longValue() : 0L;
        LeagueWarResult res = Batch6Wave52Service.instance.queryLeagueWarBattleReplay(user, 0L, matchupId, alliId);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave52.LeagueWarBattleReplayResponse resp = new RPCBatch6Wave52.LeagueWarBattleReplayResponse();
        Batch6Wave52Service.instance.populateLeagueWarReplayResponse(
                user, res.state, res.myAlliance, res.replayMatchupId, resp);
        return resp;
    }

    // 31. leagueWarKillReward (971513)
    @RPCMethodAnnotation
    public RPCBatch6Wave52.LeagueWarKillRewardResponse leagueWarKillReward(
            RequestContext context, RPCBatch6Wave52.LeagueWarKillRewardRequest request) {
        UserInfo user = context.getUser();
        LeagueWarResult res = Batch6Wave52Service.instance.queryLeagueWarPanel(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave52.LeagueWarKillRewardResponse resp = new RPCBatch6Wave52.LeagueWarKillRewardResponse();
        resp.rewardConfs = Batch6Wave52Service.instance.buildLeagueWarKillRewards();
        return resp;
    }

    // 32. leagueWarBp (971515)
    @RPCMethodAnnotation
    public RPCBatch6Wave52.LeagueWarBpResponse leagueWarBp(
            RequestContext context, RPCBatch6Wave52.LeagueWarBpRequest request) {
        UserInfo user = context.getUser();
        int opType = (request != null && request.opType != null) ? request.opType.intValue() : 0;
        int target = (request != null && request.target != null) ? request.target.intValue() : 0;
        LeagueWarResult res = Batch6Wave52Service.instance.handleLeagueWarBp(user, 0L, opType, target);
        if (!res.ok && opType == 1 && res.state != null) {
            // All eligible BP tiers are already claimed: return clean non-error response
            // with empty rewards and updated BP view instead of throwing ErrorDataError (1002).
            res.ok = true;
            res.grantedRewards = Collections.emptyList();
        }
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        LeagueWarState s = res.state;
        RPCBatch6Wave52.LeagueWarBpResponse resp = new RPCBatch6Wave52.LeagueWarBpResponse();
        resp.buy = Boolean.valueOf(s.bpUnlocked);
        resp.specialShowIcon = Batch6Wave52Service.instance.buildLeagueWarBpSpecialShow();
        resp.specialShowTop = Batch6Wave52Service.instance.buildLeagueWarBpSpecialShow();
        resp.exp = Integer.valueOf(s.bpExp);
        resp.confs = Batch6Wave52Service.instance.buildLeagueWarBpTiers(s);
        resp.tasks = Batch6Wave52Service.instance.buildLeagueWarBpTasks(s);
        resp.taskLeftTime = Long.valueOf(nowSec() + 86400L);
        resp.canDrawRwTime = Integer.valueOf(s.bpGachaLeft);
        resp.drawRwList = Batch6Wave52Service.instance.buildLeagueWarBpGachaPool();
        // CRITICAL: keep rewards null on opType == 0 so client doesn't auto-pop reward dialog on panel open
        resp.rewards = (opType == 0) ? null : res.grantedRewards;
        return resp;
    }

    // 33. leagueWarBuyItem (971517)
    @RPCMethodAnnotation
    public RPCBatch6Wave52.LeagueWarBuyItemResponse leagueWarBuyItem(
            RequestContext context, RPCBatch6Wave52.LeagueWarBuyItemRequest request) {
        UserInfo user = context.getUser();
        int gid = (request != null && request.gid != null) ? request.gid.intValue() : 0;
        int count = (request != null && request.count != null) ? request.count.intValue() : 1;
        LeagueWarResult res = Batch6Wave52Service.instance.buyLeagueWarItem(user, 0L, gid, count);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave52.LeagueWarBuyItemResponse resp = new RPCBatch6Wave52.LeagueWarBuyItemResponse();
        resp.rewards = res.grantedRewards;
        resp.itemUseList = Batch6Wave52Service.instance.toLeagueWarItemUseFlatList(res.state);
        return resp;
    }

    // 34. leagueWarRechargePanel (971518)
    @RPCMethodAnnotation
    public RPCBatch6Wave52.LeagueWarRechargePanelResponse leagueWarRechargePanel(
            RequestContext context, RPCBatch6Wave52.LeagueWarRechargePanelRequest request) {
        UserInfo user = context.getUser();
        LeagueWarResult res = Batch6Wave52Service.instance.queryLeagueWarRechargePanel(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        LeagueWarState s = res.state;
        RPCBatch6Wave52.LeagueWarRechargePanelResponse resp = new RPCBatch6Wave52.LeagueWarRechargePanelResponse();
        resp.totalScore = Integer.valueOf(s.personalRechargeScore + 4200);
        resp.bonus = Double.valueOf(0.15);
        resp.exchangeRate = Integer.valueOf(1);
        resp.personalRewards = Batch6Wave52Service.instance.buildLeagueWarRechargeTiers(s);
        resp.personalScore = Integer.valueOf(s.personalRechargeScore);
        resp.countBonus = Integer.valueOf(5);
        return resp;
    }

    // 35. leagueWarRechargeReward (971519)
    @RPCMethodAnnotation
    public RPCBatch6Wave52.LeagueWarRechargeRewardResponse leagueWarRechargeReward(
            RequestContext context, RPCBatch6Wave52.LeagueWarRechargeRewardRequest request) {
        UserInfo user = context.getUser();
        int mojo = (request != null && request.mojo != null) ? request.mojo.intValue() : 0;
        LeagueWarResult res = Batch6Wave52Service.instance.claimLeagueWarRechargeReward(user, 0L, mojo);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave52.LeagueWarRechargeRewardResponse resp = new RPCBatch6Wave52.LeagueWarRechargeRewardResponse();
        resp.rewards = res.grantedRewards;
        return resp;
    }

    // 36. leagueWarUpdateAlliBuffPoint (971520)
    @RPCMethodAnnotation
    public RPCBatch6Wave52.LeagueWarUpdateAlliBuffPointResponse leagueWarUpdateAlliBuffPoint(
            RequestContext context, RPCBatch6Wave52.LeagueWarUpdateAlliBuffPointRequest request) {
        UserInfo user = context.getUser();
        long warId = (request != null && request.warId != null) ? request.warId.longValue() : 0L;
        long alliId = (request != null && request.alliId != null) ? request.alliId.longValue() : 0L;
        int point = (request != null && request.point != null) ? request.point.intValue() : 0;
        LeagueWarResult res = Batch6Wave52Service.instance.updateLeagueWarAlliBuffPoint(user, 0L, warId, alliId, point);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave52.LeagueWarUpdateAlliBuffPointResponse resp = new RPCBatch6Wave52.LeagueWarUpdateAlliBuffPointResponse();
        resp.allianceTreasureScore = Integer.valueOf(res.state.alliBuffPoint);
        resp.alliId = Long.valueOf(res.state.allianceId);
        return resp;
    }

    // 36b. leagueWarLineupUpdate (971521)
    @RPCMethodAnnotation
    public RPCBatch6Wave52.LeagueWarLineupUpdateResponse leagueWarLineupUpdate(
            RequestContext context, RPCBatch6Wave52.LeagueWarLineupUpdateRequest request) {
        UserInfo user = context.getUser();
        LeagueWarResult res = Batch6Wave52Service.instance.queryLeagueWarLineup(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);
        return Batch6Wave52Service.instance.buildLeagueWarLineupUpdatePush(res.armyInfos);
    }

    // 37. leagueWarRechargeRank (971522)
    @RPCMethodAnnotation
    public RPCBatch6Wave52.LeagueWarRechargeRankResponse leagueWarRechargeRank(
            RequestContext context, RPCBatch6Wave52.LeagueWarRechargeRankRequest request) {
        UserInfo user = context.getUser();
        LeagueWarResult res = Batch6Wave52Service.instance.queryLeagueWarRechargePanel(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave52.LeagueWarRechargeRankResponse resp = new RPCBatch6Wave52.LeagueWarRechargeRankResponse();
        Batch6Wave52Service.instance.populateLeagueWarRechargeRankResponse(user, res.state, resp);
        return resp;
    }

    // 38. leagueWarSoldierBuffPanel (971523)
    @RPCMethodAnnotation
    public RPCBatch6Wave52.LeagueWarSoldierBuffPanelResponse leagueWarSoldierBuffPanel(
            RequestContext context, RPCBatch6Wave52.LeagueWarSoldierBuffPanelRequest request) {
        UserInfo user = context.getUser();
        LeagueWarResult res = Batch6Wave52Service.instance.queryLeagueWarSoldierBuffPanel(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        LeagueWarState s = res.state;
        RPCBatch6Wave52.LeagueWarSoldierBuffPanelResponse resp = new RPCBatch6Wave52.LeagueWarSoldierBuffPanelResponse();
        resp.buffList = Batch6Wave52Service.instance.toLeagueWarBuffFlatList(s);
        resp.buffLevel = Integer.valueOf(s.soldierBuffLevel);
        resp.alliBuffs = Batch6Wave52Service.instance.buildLeagueWarAlliBuffViews();
        return resp;
    }

    // 39. leagueWarSoldierBuffUpgrade (971524)
    @RPCMethodAnnotation
    public RPCBatch6Wave52.LeagueWarSoldierBuffUpgradeResponse leagueWarSoldierBuffUpgrade(
            RequestContext context, RPCBatch6Wave52.LeagueWarSoldierBuffUpgradeRequest request) {
        UserInfo user = context.getUser();
        int lvl = (request != null && request.level != null) ? request.level.intValue() : 0;
        LeagueWarResult res = Batch6Wave52Service.instance.upgradeLeagueWarSoldierBuff(user, 0L, lvl);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        LeagueWarState s = res.state;
        RPCBatch6Wave52.LeagueWarSoldierBuffUpgradeResponse resp = new RPCBatch6Wave52.LeagueWarSoldierBuffUpgradeResponse();
        resp.buffList = Batch6Wave52Service.instance.toLeagueWarBuffFlatList(s);
        resp.buffLevel = Integer.valueOf(s.soldierBuffLevel);
        return resp;
    }

    // 40. leagueWarCallAlly (971525)
    @RPCMethodAnnotation
    public RPCBatch6Wave52.LeagueWarCallAllyResponse leagueWarCallAlly(
            RequestContext context, RPCBatch6Wave52.LeagueWarCallAllyRequest request) {
        UserInfo user = context.getUser();
        LeagueWarResult res = Batch6Wave52Service.instance.callLeagueWarAlly(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave52.LeagueWarCallAllyResponse resp = new RPCBatch6Wave52.LeagueWarCallAllyResponse();
        resp.cd = Integer.valueOf(Batch6Wave52Service.AC_CALL_ALLY_CD);
        resp.lastTime = Long.valueOf(res.state.lastCallAllyTime);
        return resp;
    }
}
