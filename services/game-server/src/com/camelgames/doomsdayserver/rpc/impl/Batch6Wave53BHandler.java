package com.camelgames.doomsdayserver.rpc.impl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53BService;
import com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53BService.AllianceIdentity;
import com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53BService.MatchWarResult;
import com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53BService.MatchWarState;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53B;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliance;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.rpc.RPCErrorType;

/**
 * AOZ 1.3.885 Phase 5 Wave 5.3B Official MessagePack RPC Handler:
 *   3094 MatchWar / MW (绝境战场) — all 61 actions (930500 - 930570, ZERO collisions).
 */
@RPCAnnotation
public class Batch6Wave53BHandler {

    private static long nowMs() {
        return System.currentTimeMillis();
    }

    private static long nowSec() {
        return System.currentTimeMillis() / 1000L;
    }

    private void populateJoinOrEnterFields(UserInfo user, MatchWarState s, AllianceIdentity myAlli,
                                           RPCBatch6Wave53B.MWJoinResponse resp) {
        List<ViewAlliance> allis = Batch6Wave53BService.instance.buildWarAlliances(s, myAlli);
        String myName = (user.getName() != null && !user.getName().isEmpty()) ? user.getName() : ("Commander#" + user.getId());
        resp.startTime = Long.valueOf(s.warStartTime * 1000L);
        resp.endTime = Long.valueOf(s.warEndTime * 1000L);
        resp.alliNodeId = Long.valueOf(Batch6Wave53BService.MW_SELF_BASE_NODE_ID);
        resp.userData = Batch6Wave53BService.instance.buildUserData(user, s, myAlli);
        resp.userTop3 = Batch6Wave53BService.instance.buildTop3Users(user, s, myAlli);
        resp.commandUserIds = Arrays.asList(Long.valueOf(user.getId()), Long.valueOf(9701001L), Long.valueOf(9701002L));
        resp.commandNames = Arrays.asList(myName, "Nova_Striker", "Valkyrie_Zero");
        resp.alliances = allis;
        resp.allianceScores = allis;
        resp.autoMarching = Boolean.valueOf(s.autoMarching);
        resp.autoMarchEnterTime = Long.valueOf(s.autoMarchEnterMs);
        resp.autoMarchTotalTime = Long.valueOf(s.autoMarchTotalMs);
        resp.unlockedEmojis = new ArrayList<Integer>(s.unlockedEmojis);
    }

    private void populateEnterFields(UserInfo user, MatchWarState s, AllianceIdentity myAlli,
                                     RPCBatch6Wave53B.MWEnterResponse resp) {
        List<ViewAlliance> allis = Batch6Wave53BService.instance.buildWarAlliances(s, myAlli);
        String myName = (user.getName() != null && !user.getName().isEmpty()) ? user.getName() : ("Commander#" + user.getId());
        resp.startTime = Long.valueOf(s.warStartTime * 1000L);
        resp.endTime = Long.valueOf(s.warEndTime * 1000L);
        resp.alliNodeId = Long.valueOf(Batch6Wave53BService.MW_SELF_BASE_NODE_ID);
        resp.userData = Batch6Wave53BService.instance.buildUserData(user, s, myAlli);
        resp.userTop3 = Batch6Wave53BService.instance.buildTop3Users(user, s, myAlli);
        resp.commandUserIds = Arrays.asList(Long.valueOf(user.getId()), Long.valueOf(9701001L), Long.valueOf(9701002L));
        resp.commandNames = Arrays.asList(myName, "Nova_Striker", "Valkyrie_Zero");
        resp.alliances = allis;
        resp.allianceScores = allis;
        resp.autoMarching = Boolean.valueOf(s.autoMarching);
        resp.autoMarchEnterTime = Long.valueOf(s.autoMarchEnterMs);
        resp.autoMarchTotalTime = Long.valueOf(s.autoMarchTotalMs);
        resp.unlockedEmojis = new ArrayList<Integer>(s.unlockedEmojis);
    }

    // =========================================================================
    // Group 1: Battlefield Map, Troops, Hospital, Items, Chat, Emoji, End
    // =========================================================================

    // 1. mWSyncMapData (930500)
    @RPCMethodAnnotation
    public RPCBatch6Wave53B.MWSyncMapDataResponse mWSyncMapData(
            RequestContext context, RPCBatch6Wave53B.MWSyncMapDataRequest request) {
        UserInfo user = context.getUser();
        MatchWarResult res = Batch6Wave53BService.instance.syncMapData(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave53B.MWSyncMapDataResponse resp = new RPCBatch6Wave53B.MWSyncMapDataResponse();
        resp.mapData = Batch6Wave53BService.instance.buildMapData(user, res.state, res.myAlliance);
        resp.userData = Batch6Wave53BService.instance.buildUserData(user, res.state, res.myAlliance);
        return resp;
    }

    // 2. mWJoin (930501)
    @RPCMethodAnnotation
    public RPCBatch6Wave53B.MWJoinResponse mWJoin(
            RequestContext context, RPCBatch6Wave53B.MWJoinRequest request) {
        UserInfo user = context.getUser();
        MatchWarResult res = Batch6Wave53BService.instance.joinOrEnterWar(user, 0L, true);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave53B.MWJoinResponse resp = new RPCBatch6Wave53B.MWJoinResponse();
        populateJoinOrEnterFields(user, res.state, res.myAlliance, resp);
        return resp;
    }

    // 3. mWMoveTroop (930502)
    @RPCMethodAnnotation
    public RPCBatch6Wave53B.MWMoveTroopResponse mWMoveTroop(
            RequestContext context, RPCBatch6Wave53B.MWMoveTroopRequest request) {
        UserInfo user = context.getUser();
        long toNodeId = (request != null && request.toNodeId != null) ? request.toNodeId.longValue() : 3L;
        MatchWarResult res = Batch6Wave53BService.instance.moveTroop(user, 0L, toNodeId);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave53B.MWMoveTroopResponse resp = new RPCBatch6Wave53B.MWMoveTroopResponse();
        resp.mapData = Batch6Wave53BService.instance.buildMapData(user, res.state, res.myAlliance);
        resp.userData = Batch6Wave53BService.instance.buildUserData(user, res.state, res.myAlliance);
        return resp;
    }

    // 4. mWSpy (930503)
    @RPCMethodAnnotation
    public RPCBatch6Wave53B.MWSpyResponse mWSpy(
            RequestContext context, RPCBatch6Wave53B.MWSpyRequest request) {
        UserInfo user = context.getUser();
        long nodeId = (request != null && request.nodeId != null) ? request.nodeId.longValue() : 7L;
        MatchWarResult res = Batch6Wave53BService.instance.spyNode(user, 0L, nodeId);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave53B.MWSpyResponse resp = new RPCBatch6Wave53B.MWSpyResponse();
        resp.node = res.spiedNode;
        return resp;
    }

    // 5. mWUseItem (930505)
    @RPCMethodAnnotation
    public RPCBatch6Wave53B.MWUseItemResponse mWUseItem(
            RequestContext context, RPCBatch6Wave53B.MWUseItemRequest request) {
        UserInfo user = context.getUser();
        int gid = (request != null && request.gid != null) ? request.gid.intValue() : 0;
        int count = (request != null && request.count != null) ? request.count.intValue() : 1;
        boolean useMojo = (request != null && request.useMojo != null) && request.useMojo.booleanValue();
        long targetNodeId = (request != null && request.targetNodeId != null) ? request.targetNodeId.longValue() : 0L;
        long troopId = (request != null && request.troopId != null) ? request.troopId.longValue() : 0L;

        MatchWarResult res = Batch6Wave53BService.instance.useItem(user, 0L, gid, count, useMojo, targetNodeId, troopId);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave53B.MWUseItemResponse resp = new RPCBatch6Wave53B.MWUseItemResponse();
        resp.userData = Batch6Wave53BService.instance.buildUserData(user, res.state, res.myAlliance);
        resp.mapData = Batch6Wave53BService.instance.buildMapData(user, res.state, res.myAlliance);
        resp.items = res.updatedItems;
        return resp;
    }

    // 6. mWHealHospital (930507)
    @RPCMethodAnnotation
    public RPCBatch6Wave53B.MWHealHospitalResponse mWHealHospital(
            RequestContext context, RPCBatch6Wave53B.MWHealHospitalRequest request) {
        UserInfo user = context.getUser();
        List<Integer> soldiers = (request != null) ? request.soldiers : null;
        boolean directComplete = (request != null && request.directComplete != null) && request.directComplete.booleanValue();
        boolean useMojo = (request != null && request.useMojo != null) && request.useMojo.booleanValue();

        MatchWarResult res = Batch6Wave53BService.instance.healHospital(user, 0L, soldiers, directComplete, useMojo);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave53B.MWHealHospitalResponse resp = new RPCBatch6Wave53B.MWHealHospitalResponse();
        resp.speedUpTime = Integer.valueOf(res.speedUpTime);
        resp.healedSoldiers = res.healedSoldiers;
        resp.userData = Batch6Wave53BService.instance.buildUserData(user, res.state, res.myAlliance);
        return resp;
    }

    // 7. mWHospitalHarvest (930508)
    @RPCMethodAnnotation
    public RPCBatch6Wave53B.MWHospitalHarvestResponse mWHospitalHarvest(
            RequestContext context, RPCBatch6Wave53B.MWHospitalHarvestRequest request) {
        UserInfo user = context.getUser();
        MatchWarResult res = Batch6Wave53BService.instance.hospitalHarvest(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave53B.MWHospitalHarvestResponse resp = new RPCBatch6Wave53B.MWHospitalHarvestResponse();
        resp.userData = Batch6Wave53BService.instance.buildUserData(user, res.state, res.myAlliance);
        return resp;
    }

    // 8. mWSpeedUpHospital (930509)
    @RPCMethodAnnotation
    public RPCBatch6Wave53B.MWSpeedUpHospitalResponse mWSpeedUpHospital(
            RequestContext context, RPCBatch6Wave53B.MWSpeedUpHospitalRequest request) {
        UserInfo user = context.getUser();
        boolean useMojo = (request != null && request.useMojo != null) && request.useMojo.booleanValue();
        MatchWarResult res = Batch6Wave53BService.instance.speedUpHospital(user, 0L, useMojo);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave53B.MWSpeedUpHospitalResponse resp = new RPCBatch6Wave53B.MWSpeedUpHospitalResponse();
        resp.speedUpTime = Integer.valueOf(res.speedUpTime);
        resp.userData = Batch6Wave53BService.instance.buildUserData(user, res.state, res.myAlliance);
        return resp;
    }

    // 9. mWQueryUserStarRank (930510)
    @RPCMethodAnnotation
    public RPCBatch6Wave53B.MWQueryUserStarRankResponse mWQueryUserStarRank(
            RequestContext context, RPCBatch6Wave53B.MWQueryUserStarRankRequest request) {
        UserInfo user = context.getUser();
        MatchWarResult res = Batch6Wave53BService.instance.queryInfo(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave53B.MWQueryUserStarRankResponse resp = new RPCBatch6Wave53B.MWQueryUserStarRankResponse();
        resp.rank = Batch6Wave53BService.instance.buildStarRank(user, res.state, res.myAlliance);
        return resp;
    }

    // 10. mWQueryUserRank (930511)
    @RPCMethodAnnotation
    public RPCBatch6Wave53B.MWQueryUserRankResponse mWQueryUserRank(
            RequestContext context, RPCBatch6Wave53B.MWQueryUserRankRequest request) {
        UserInfo user = context.getUser();
        long warId = (request != null && request.warId != null) ? request.warId.longValue() : 0L;
        MatchWarResult res = Batch6Wave53BService.instance.queryInfo(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave53B.MWQueryUserRankResponse resp = new RPCBatch6Wave53B.MWQueryUserRankResponse();
        resp.rank = Batch6Wave53BService.instance.buildBattleScoreRank(user, res.state, res.myAlliance, warId);
        return resp;
    }

    // 11. mWRewardStage (930512)
    @RPCMethodAnnotation
    public RPCBatch6Wave53B.MWRewardStageResponse mWRewardStage(
            RequestContext context, RPCBatch6Wave53B.MWRewardStageRequest request) {
        UserInfo user = context.getUser();
        int goal = (request != null && request.goal != null) ? request.goal.intValue() : 1;
        MatchWarResult res = Batch6Wave53BService.instance.claimStageGoalReward(user, 0L, goal);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave53B.MWRewardStageResponse resp = new RPCBatch6Wave53B.MWRewardStageResponse();
        resp.rewards = res.grantedRewards;
        resp.goals = Batch6Wave53BService.instance.buildStageGoals(res.state);
        return resp;
    }

    // 12. mWLeave (930513)
    @RPCMethodAnnotation
    public RPCBatch6Wave53B.MWLeaveResponse mWLeave(
            RequestContext context, RPCBatch6Wave53B.MWLeaveRequest request) {
        UserInfo user = context.getUser();
        MatchWarResult res = Batch6Wave53BService.instance.leaveOrQuitWar(user, 0L, false);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave53B.MWLeaveResponse resp = new RPCBatch6Wave53B.MWLeaveResponse();
        resp.left = Boolean.TRUE;
        return resp;
    }

    // 13. mWEnter (930514)
    @RPCMethodAnnotation
    public RPCBatch6Wave53B.MWEnterResponse mWEnter(
            RequestContext context, RPCBatch6Wave53B.MWEnterRequest request) {
        UserInfo user = context.getUser();
        MatchWarResult res = Batch6Wave53BService.instance.joinOrEnterWar(user, 0L, false);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave53B.MWEnterResponse resp = new RPCBatch6Wave53B.MWEnterResponse();
        populateEnterFields(user, res.state, res.myAlliance, resp);
        return resp;
    }

    // 14. mWGetDefenceInfo (930515)
    @RPCMethodAnnotation
    public RPCBatch6Wave53B.MWGetDefenceInfoResponse mWGetDefenceInfo(
            RequestContext context, RPCBatch6Wave53B.MWGetDefenceInfoRequest request) {
        UserInfo user = context.getUser();
        long nodeId = (request != null && request.nodeId != null) ? request.nodeId.longValue() : 1L;
        MatchWarResult res = Batch6Wave53BService.instance.syncMapData(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave53B.MWGetDefenceInfoResponse resp = new RPCBatch6Wave53B.MWGetDefenceInfoResponse();
        resp.userTroops = Batch6Wave53BService.instance.buildNodeUserDefence(user, res.state, res.myAlliance, nodeId);
        resp.npcTroops = Batch6Wave53BService.instance.buildNodeNpcDefence(res.state, nodeId);
        return resp;
    }

    // 15. mWSyncBattleField (930516)
    @RPCMethodAnnotation
    public RPCBatch6Wave53B.MWSyncBattleFieldResponse mWSyncBattleField(
            RequestContext context, RPCBatch6Wave53B.MWSyncBattleFieldRequest request) {
        UserInfo user = context.getUser();
        MatchWarResult res = Batch6Wave53BService.instance.syncMapData(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave53B.MWSyncBattleFieldResponse resp = new RPCBatch6Wave53B.MWSyncBattleFieldResponse();
        resp.userData = Batch6Wave53BService.instance.buildUserData(user, res.state, res.myAlliance);
        return resp;
    }

    // 16. mWSyncBattleTechs (930517)
    @RPCMethodAnnotation
    public RPCBatch6Wave53B.MWSyncBattleTechsResponse mWSyncBattleTechs(
            RequestContext context, RPCBatch6Wave53B.MWSyncBattleTechsRequest request) {
        RPCBatch6Wave53B.MWSyncBattleTechsResponse resp = new RPCBatch6Wave53B.MWSyncBattleTechsResponse();
        resp.techs = Batch6Wave53BService.defaultTechAttrs();
        return resp;
    }

    // 17. mWSetTroop (930518)
    @RPCMethodAnnotation
    public RPCBatch6Wave53B.MWSetTroopResponse mWSetTroop(
            RequestContext context, RPCBatch6Wave53B.MWSetTroopRequest request) {
        UserInfo user = context.getUser();
        List<Integer> soldiers = (request != null) ? request.soldiers : null;
        long fighterId = (request != null && request.fighterId != null) ? request.fighterId.longValue() : 0L;
        List<Integer> itemGids = (request != null) ? request.itemGids : null;

        MatchWarResult res = Batch6Wave53BService.instance.setTroop(user, 0L, soldiers, fighterId, itemGids);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave53B.MWSetTroopResponse resp = new RPCBatch6Wave53B.MWSetTroopResponse();
        resp.userData = Batch6Wave53BService.instance.buildUserData(user, res.state, res.myAlliance);
        return resp;
    }

    // 18. mWQuit (930519)
    @RPCMethodAnnotation
    public RPCBatch6Wave53B.MWQuitResponse mWQuit(
            RequestContext context, RPCBatch6Wave53B.MWQuitRequest request) {
        UserInfo user = context.getUser();
        MatchWarResult res = Batch6Wave53BService.instance.leaveOrQuitWar(user, 0L, true);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave53B.MWQuitResponse resp = new RPCBatch6Wave53B.MWQuitResponse();
        resp.quit = Boolean.TRUE;
        return resp;
    }

    // 19. mWBackHome (930520)
    @RPCMethodAnnotation
    public RPCBatch6Wave53B.MWBackHomeResponse mWBackHome(
            RequestContext context, RPCBatch6Wave53B.MWBackHomeRequest request) {
        UserInfo user = context.getUser();
        MatchWarResult res = Batch6Wave53BService.instance.backHome(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave53B.MWBackHomeResponse resp = new RPCBatch6Wave53B.MWBackHomeResponse();
        resp.userData = Batch6Wave53BService.instance.buildUserData(user, res.state, res.myAlliance);
        resp.mapData = Batch6Wave53BService.instance.buildMapData(user, res.state, res.myAlliance);
        return resp;
    }

    // =========================================================================
    // Group 2: PVP Team & Matchmaking (930521 - 930531, 930545 - 930547, 930553, 930557)
    // =========================================================================

    // 20. mWPvpEnterQueue (930521)
    @RPCMethodAnnotation
    public RPCBatch6Wave53B.MWPvpEnterQueueResponse mWPvpEnterQueue(
            RequestContext context, RPCBatch6Wave53B.MWPvpEnterQueueRequest request) {
        UserInfo user = context.getUser();
        MatchWarResult res = Batch6Wave53BService.instance.enterQueue(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        MatchWarState s = res.state;
        RPCBatch6Wave53B.MWPvpEnterQueueResponse resp = new RPCBatch6Wave53B.MWPvpEnterQueueResponse();
        resp.queueCount = Integer.valueOf(Math.max(1, s.pvpTeamMembers.size()));
        resp.inQueue = Boolean.valueOf(s.pvpInQueue);
        resp.isMatching = Boolean.valueOf(s.pvpTeamMatching);
        resp.hasWar = Boolean.valueOf(s.hasWar);
        resp.warId = Long.valueOf(s.currentWarId);
        resp.endTimeMs = Long.valueOf(s.warEndTime > 0L ? s.warEndTime * 1000L : 0L);
        return resp;
    }

    // 21. mWPvpLeaveQueue (930522)
    @RPCMethodAnnotation
    public RPCBatch6Wave53B.MWPvpLeaveQueueResponse mWPvpLeaveQueue(
            RequestContext context, RPCBatch6Wave53B.MWPvpLeaveQueueRequest request) {
        UserInfo user = context.getUser();
        MatchWarResult res = Batch6Wave53BService.instance.leaveQueue(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave53B.MWPvpLeaveQueueResponse resp = new RPCBatch6Wave53B.MWPvpLeaveQueueResponse();
        resp.inQueue = Boolean.FALSE;
        return resp;
    }

    // 22. mWPvpQueryStatus (930523)
    @RPCMethodAnnotation
    public RPCBatch6Wave53B.MWPvpQueryStatusResponse mWPvpQueryStatus(
            RequestContext context, RPCBatch6Wave53B.MWPvpQueryStatusRequest request) {
        UserInfo user = context.getUser();
        MatchWarResult res = Batch6Wave53BService.instance.queryInfo(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        MatchWarState s = res.state;
        RPCBatch6Wave53B.MWPvpQueryStatusResponse resp = new RPCBatch6Wave53B.MWPvpQueryStatusResponse();
        resp.inQueue = Boolean.valueOf(s.pvpInQueue);
        long waitMs = (s.pvpInQueue || s.pvpTeamMatching) && s.pvpQueueEnterMs > 0L
                ? Math.max(0L, nowMs() - s.pvpQueueEnterMs) : 0L;
        resp.waitMs = Long.valueOf(waitMs);
        resp.teamId = Long.valueOf(s.pvpTeamId);
        resp.isLeader = Boolean.valueOf(s.pvpIsLeader);
        resp.isMatching = Boolean.valueOf(s.pvpTeamMatching);
        resp.hasWar = Boolean.valueOf(s.hasWar);
        resp.members = Batch6Wave53BService.instance.buildTeamMembers(s);
        resp.myPowerScore = Integer.valueOf(s.powerScore);
        resp.hasUnread = Boolean.valueOf(s.hasUnreadInvite);
        resp.warEndTime = Long.valueOf(s.hasWar ? s.warEndTime : 0L);
        return resp;
    }

    // 23. mWPvpCreateTeam (930524)
    @RPCMethodAnnotation
    public RPCBatch6Wave53B.MWPvpCreateTeamResponse mWPvpCreateTeam(
            RequestContext context, RPCBatch6Wave53B.MWPvpCreateTeamRequest request) {
        UserInfo user = context.getUser();
        MatchWarResult res = Batch6Wave53BService.instance.createTeam(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave53B.MWPvpCreateTeamResponse resp = new RPCBatch6Wave53B.MWPvpCreateTeamResponse();
        resp.teamId = Long.valueOf(res.state.pvpTeamId);
        resp.leaderId = Long.valueOf(user.getId());
        resp.members = Batch6Wave53BService.instance.buildTeamMembers(res.state);
        return resp;
    }

    // 24. mWPvpDisbandTeam (930525)
    @RPCMethodAnnotation
    public RPCBatch6Wave53B.MWPvpDisbandTeamResponse mWPvpDisbandTeam(
            RequestContext context, RPCBatch6Wave53B.MWPvpDisbandTeamRequest request) {
        UserInfo user = context.getUser();
        MatchWarResult res = Batch6Wave53BService.instance.disbandTeam(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave53B.MWPvpDisbandTeamResponse resp = new RPCBatch6Wave53B.MWPvpDisbandTeamResponse();
        resp.teamId = Long.valueOf(0L);
        return resp;
    }

    // 25. mWPvpInviteMember (930526)
    @RPCMethodAnnotation
    public RPCBatch6Wave53B.MWPvpInviteMemberResponse mWPvpInviteMember(
            RequestContext context, RPCBatch6Wave53B.MWPvpInviteMemberRequest request) {
        UserInfo user = context.getUser();
        long inviteeId = (request != null && request.inviteeId != null) ? request.inviteeId.longValue() : 0L;
        int inviteeSid = (request != null && request.inviteeServerId != null) ? request.inviteeServerId.intValue() : 0;

        MatchWarResult res = Batch6Wave53BService.instance.inviteMember(user, 0L, inviteeId, inviteeSid);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave53B.MWPvpInviteMemberResponse resp = new RPCBatch6Wave53B.MWPvpInviteMemberResponse();
        resp.errorCode = res.errorCode != null ? res.errorCode : "";
        resp.inviteId = Long.valueOf(res.inviteId);
        resp.teamId = Long.valueOf(res.state.pvpTeamId);
        resp.expireTime = Long.valueOf(nowSec() + 600L);
        resp.inviterPower = Batch6Wave53BService.instance.buildInviterPlayerPower(user, res.state, res.myAlliance);
        return resp;
    }

    // 26. mWPvpKickMember (930527)
    @RPCMethodAnnotation
    public RPCBatch6Wave53B.MWPvpKickMemberResponse mWPvpKickMember(
            RequestContext context, RPCBatch6Wave53B.MWPvpKickMemberRequest request) {
        UserInfo user = context.getUser();
        long kid = (request != null && request.kickUserId != null) ? request.kickUserId.longValue() : 0L;
        MatchWarResult res = Batch6Wave53BService.instance.kickMember(user, 0L, kid);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave53B.MWPvpKickMemberResponse resp = new RPCBatch6Wave53B.MWPvpKickMemberResponse();
        resp.kickUserId = Long.valueOf(res.kickUserId);
        return resp;
    }

    // 27. mWPvpLeaveTeam (930528)
    @RPCMethodAnnotation
    public RPCBatch6Wave53B.MWPvpLeaveTeamResponse mWPvpLeaveTeam(
            RequestContext context, RPCBatch6Wave53B.MWPvpLeaveTeamRequest request) {
        UserInfo user = context.getUser();
        MatchWarResult res = Batch6Wave53BService.instance.leaveTeam(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave53B.MWPvpLeaveTeamResponse resp = new RPCBatch6Wave53B.MWPvpLeaveTeamResponse();
        resp.leaveUserId = Long.valueOf(user.getId());
        return resp;
    }

    // 28. mWPvpCancelMatch (930530)
    @RPCMethodAnnotation
    public RPCBatch6Wave53B.MWPvpCancelMatchResponse mWPvpCancelMatch(
            RequestContext context, RPCBatch6Wave53B.MWPvpCancelMatchRequest request) {
        UserInfo user = context.getUser();
        MatchWarResult res = Batch6Wave53BService.instance.cancelMatch(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave53B.MWPvpCancelMatchResponse resp = new RPCBatch6Wave53B.MWPvpCancelMatchResponse();
        resp.operatorUserId = Long.valueOf(user.getId());
        return resp;
    }

    // 29. mWPvpSearchPlayers (930531)
    @RPCMethodAnnotation
    public RPCBatch6Wave53B.MWPvpSearchPlayersResponse mWPvpSearchPlayers(
            RequestContext context, RPCBatch6Wave53B.MWPvpSearchPlayersRequest request) {
        UserInfo user = context.getUser();
        int sid = (request != null && request.serverId != null) ? request.serverId.intValue() : 0;
        String sn = (request != null) ? request.searchName : "";
        long suid = (request != null && request.searchUserId != null) ? request.searchUserId.longValue() : 0L;

        MatchWarResult res = Batch6Wave53BService.instance.searchPlayers(user, 0L, sid, sn, suid);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave53B.MWPvpSearchPlayersResponse resp = new RPCBatch6Wave53B.MWPvpSearchPlayersResponse();
        resp.players = res.searchPlayers;
        return resp;
    }

    // =========================================================================
    // Group 3: Main Lobby, Season, BP, Shop, Payment Milestone, Tasks, Records
    // =========================================================================

    // 30. mWQueryInfo (930533)
    @RPCMethodAnnotation
    public RPCBatch6Wave53B.MWQueryInfoResponse mWQueryInfo(
            RequestContext context, RPCBatch6Wave53B.MWQueryInfoRequest request) {
        UserInfo user = context.getUser();
        MatchWarResult res = Batch6Wave53BService.instance.queryInfo(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        MatchWarState s = res.state;
        RPCBatch6Wave53B.MWQueryInfoResponse resp = new RPCBatch6Wave53B.MWQueryInfoResponse();
        resp.ladderScore = Integer.valueOf(s.ladderScore);
        resp.maxLadderScore = Integer.valueOf(s.maxLadderScore);
        resp.preSoldiers = Batch6Wave53BService.soldierMapToFlatList(s.preSoldiers);
        resp.preFighterId = Long.valueOf(s.preFighterId);
        resp.pvpInQueue = Boolean.valueOf(s.pvpInQueue);
        long waitMs = (s.pvpInQueue || s.pvpTeamMatching) && s.pvpQueueEnterMs > 0L
                ? Math.max(0L, nowMs() - s.pvpQueueEnterMs) : 0L;
        resp.pvpWaitMs = Long.valueOf(waitMs);
        resp.pvpTeamId = Long.valueOf(s.pvpTeamId);
        resp.pvpIsLeader = Boolean.valueOf(s.pvpIsLeader);
        resp.pvpTeamMatching = Boolean.valueOf(s.pvpTeamMatching);
        resp.hasWar = Boolean.valueOf(s.hasWar);
        resp.members = Batch6Wave53BService.instance.buildTeamMembers(s);
        resp.myPowerScore = Integer.valueOf(s.powerScore);
        resp.schedule = Batch6Wave53BService.instance.buildCurrentSchedule(s);
        resp.allSchedule = Batch6Wave53BService.instance.buildAllSchedules(s);
        resp.hasUnread = Boolean.valueOf(s.hasUnreadInvite);
        resp.bpHasTip = Boolean.valueOf(Batch6Wave53BService.instance.hasBpRedDot(s));
        resp.taskHasTip = Boolean.valueOf(Batch6Wave53BService.instance.hasTaskOrSeasonRedDot(s));
        resp.warEndTime = Long.valueOf(s.hasWar ? s.warEndTime : 0L);
        return resp;
    }

    // 31. mWQueryBp (930534)
    @RPCMethodAnnotation
    public RPCBatch6Wave53B.MWQueryBpResponse mWQueryBp(
            RequestContext context, RPCBatch6Wave53B.MWQueryBpRequest request) {
        UserInfo user = context.getUser();
        MatchWarResult res = Batch6Wave53BService.instance.queryBp(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        MatchWarState s = res.state;
        RPCBatch6Wave53B.MWQueryBpResponse resp = new RPCBatch6Wave53B.MWQueryBpResponse();
        resp.score = Integer.valueOf(s.bpScore);
        resp.buyScore = Integer.valueOf(s.bpBuyScore);
        resp.unlocked = Integer.valueOf(s.bpUnlocked ? 1 : 0);
        resp.matchScore = Integer.valueOf(s.bpMatchScore);
        resp.fightScore = Integer.valueOf(s.bpFightScore);
        resp.bpStages = Batch6Wave53BService.instance.buildBpStages(s);
        return resp;
    }

    // 32. mWBpReward (930535)
    @RPCMethodAnnotation
    public RPCBatch6Wave53B.MWBpRewardResponse mWBpReward(
            RequestContext context, RPCBatch6Wave53B.MWBpRewardRequest request) {
        UserInfo user = context.getUser();
        MatchWarResult res = Batch6Wave53BService.instance.claimBpReward(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave53B.MWBpRewardResponse resp = new RPCBatch6Wave53B.MWBpRewardResponse();
        resp.rewards = res.grantedRewards;
        resp.newEmojiIds = res.newEmojiIds;
        resp.tip = Boolean.valueOf(Batch6Wave53BService.instance.hasBpRedDot(res.state));
        resp.bpStages = Batch6Wave53BService.instance.buildBpStages(res.state);
        return resp;
    }

    // 33. mWQueryShop (930538)
    @RPCMethodAnnotation
    public RPCBatch6Wave53B.MWQueryShopResponse mWQueryShop(
            RequestContext context, RPCBatch6Wave53B.MWQueryShopRequest request) {
        UserInfo user = context.getUser();
        MatchWarResult res = Batch6Wave53BService.instance.queryShop(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave53B.MWQueryShopResponse resp = new RPCBatch6Wave53B.MWQueryShopResponse();
        resp.items = res.updatedItems;
        resp.coins = Integer.valueOf(res.state.coins);
        return resp;
    }

    // 34. mWItemBuy (930539)
    @RPCMethodAnnotation
    public RPCBatch6Wave53B.MWItemBuyResponse mWItemBuy(
            RequestContext context, RPCBatch6Wave53B.MWItemBuyRequest request) {
        UserInfo user = context.getUser();
        int gid = (request != null && request.gid != null) ? request.gid.intValue() : 0;
        int count = (request != null && request.count != null) ? request.count.intValue() : 1;
        MatchWarResult res = Batch6Wave53BService.instance.buyItem(user, 0L, gid, count);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave53B.MWItemBuyResponse resp = new RPCBatch6Wave53B.MWItemBuyResponse();
        resp.items = res.updatedItems;
        resp.coins = Integer.valueOf(res.state.coins);
        return resp;
    }

    // 35. mWQueryPaymentMilestone (930540)
    @RPCMethodAnnotation
    public RPCBatch6Wave53B.MWQueryPaymentMilestoneResponse mWQueryPaymentMilestone(
            RequestContext context, RPCBatch6Wave53B.MWQueryPaymentMilestoneRequest request) {
        UserInfo user = context.getUser();
        MatchWarResult res = Batch6Wave53BService.instance.queryPaymentMilestone(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave53B.MWQueryPaymentMilestoneResponse resp = new RPCBatch6Wave53B.MWQueryPaymentMilestoneResponse();
        resp.payMileScore = Integer.valueOf(res.state.payMileScore);
        resp.milestones = Batch6Wave53BService.instance.buildPaymentMilestones(res.state);
        return resp;
    }

    // 36. mWPaymentMilestoneReward (930541)
    @RPCMethodAnnotation
    public RPCBatch6Wave53B.MWPaymentMilestoneRewardResponse mWPaymentMilestoneReward(
            RequestContext context, RPCBatch6Wave53B.MWPaymentMilestoneRewardRequest request) {
        UserInfo user = context.getUser();
        int stageId = (request != null && request.stageId != null) ? request.stageId.intValue() : 1;
        MatchWarResult res = Batch6Wave53BService.instance.claimPaymentMilestoneReward(user, 0L, stageId);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave53B.MWPaymentMilestoneRewardResponse resp = new RPCBatch6Wave53B.MWPaymentMilestoneRewardResponse();
        resp.milestones = Batch6Wave53BService.instance.buildPaymentMilestones(res.state);
        resp.rewards = res.grantedRewards;
        return resp;
    }

    // 37. mWPulseTurretAttack (930542)
    @RPCMethodAnnotation
    public RPCBatch6Wave53B.MWPulseTurretAttackResponse mWPulseTurretAttack(
            RequestContext context, RPCBatch6Wave53B.MWPulseTurretAttackRequest request) {
        RPCBatch6Wave53B.MWPulseTurretAttackResponse resp = new RPCBatch6Wave53B.MWPulseTurretAttackResponse();
        resp.turretNodeId = Long.valueOf(5L);
        resp.targetNodeId = Long.valueOf(8L);
        return resp;
    }

    // 38. mWQuerySeasonReward (930543)
    @RPCMethodAnnotation
    public RPCBatch6Wave53B.MWQuerySeasonRewardResponse mWQuerySeasonReward(
            RequestContext context, RPCBatch6Wave53B.MWQuerySeasonRewardRequest request) {
        UserInfo user = context.getUser();
        MatchWarResult res = Batch6Wave53BService.instance.querySeasonReward(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave53B.MWQuerySeasonRewardResponse resp = new RPCBatch6Wave53B.MWQuerySeasonRewardResponse();
        resp.seasonRewards = Batch6Wave53BService.instance.buildSeasonRewards(res.state);
        return resp;
    }

    // 39. mWSeasonReward (930544)
    @RPCMethodAnnotation
    public RPCBatch6Wave53B.MWSeasonRewardResponse mWSeasonReward(
            RequestContext context, RPCBatch6Wave53B.MWSeasonRewardRequest request) {
        UserInfo user = context.getUser();
        int stageId = (request != null && request.stageId != null) ? request.stageId.intValue() : 1;
        MatchWarResult res = Batch6Wave53BService.instance.claimSeasonReward(user, 0L, stageId);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave53B.MWSeasonRewardResponse resp = new RPCBatch6Wave53B.MWSeasonRewardResponse();
        resp.rewards = res.grantedRewards;
        resp.seasonRewards = Batch6Wave53BService.instance.buildSeasonRewards(res.state);
        resp.newEmojiIds = res.newEmojiIds;
        resp.tip = Boolean.valueOf(Batch6Wave53BService.instance.hasTaskOrSeasonRedDot(res.state));
        return resp;
    }

    // 40. mWPvpAcceptInvite (930545)
    @RPCMethodAnnotation
    public RPCBatch6Wave53B.MWPvpAcceptInviteResponse mWPvpAcceptInvite(
            RequestContext context, RPCBatch6Wave53B.MWPvpAcceptInviteRequest request) {
        UserInfo user = context.getUser();
        long inviteId = (request != null && request.inviteId != null) ? request.inviteId.longValue() : 0L;
        MatchWarResult res = Batch6Wave53BService.instance.acceptInvite(user, 0L, inviteId);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave53B.MWPvpAcceptInviteResponse resp = new RPCBatch6Wave53B.MWPvpAcceptInviteResponse();
        resp.errorCode = res.errorCode != null ? res.errorCode : "";
        resp.teamId = Long.valueOf(res.state.pvpTeamId);
        long leaderUid = user.getId();
        List<RPCBatch6Wave53B.ViewMWTeamMember> members = Batch6Wave53BService.instance.buildTeamMembers(res.state);
        for (RPCBatch6Wave53B.ViewMWTeamMember m : members) {
            if (Boolean.TRUE.equals(m.isLeader) && m.uid != null) {
                leaderUid = m.uid.longValue();
                break;
            }
        }
        resp.leaderId = Long.valueOf(leaderUid);
        resp.members = members;
        return resp;
    }

    // 41. mWPvpRejectInvite (930546)
    @RPCMethodAnnotation
    public RPCBatch6Wave53B.MWPvpRejectInviteResponse mWPvpRejectInvite(
            RequestContext context, RPCBatch6Wave53B.MWPvpRejectInviteRequest request) {
        UserInfo user = context.getUser();
        long inviteId = (request != null && request.inviteId != null) ? request.inviteId.longValue() : 0L;
        MatchWarResult res = Batch6Wave53BService.instance.rejectInvite(user, 0L, inviteId);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave53B.MWPvpRejectInviteResponse resp = new RPCBatch6Wave53B.MWPvpRejectInviteResponse();
        resp.inviteId = Long.valueOf(inviteId);
        return resp;
    }

    // 42. mWPvpQueryInviteHistory (930547)
    @RPCMethodAnnotation
    public RPCBatch6Wave53B.MWPvpQueryInviteHistoryResponse mWPvpQueryInviteHistory(
            RequestContext context, RPCBatch6Wave53B.MWPvpQueryInviteHistoryRequest request) {
        UserInfo user = context.getUser();
        MatchWarResult res = Batch6Wave53BService.instance.queryInviteHistory(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave53B.MWPvpQueryInviteHistoryResponse resp = new RPCBatch6Wave53B.MWPvpQueryInviteHistoryResponse();
        resp.records = Batch6Wave53BService.instance.buildInviteRecords(res.state);
        resp.unread = Boolean.valueOf(res.state.hasUnreadInvite);
        return resp;
    }

    // 43. mWQueryTask (930548)
    @RPCMethodAnnotation
    public RPCBatch6Wave53B.MWQueryTaskResponse mWQueryTask(
            RequestContext context, RPCBatch6Wave53B.MWQueryTaskRequest request) {
        UserInfo user = context.getUser();
        MatchWarResult res = Batch6Wave53BService.instance.queryTask(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave53B.MWQueryTaskResponse resp = new RPCBatch6Wave53B.MWQueryTaskResponse();
        resp.tasks = Batch6Wave53BService.instance.buildTasks(res.state);
        return resp;
    }

    // 44. mWTaskReward (930549)
    @RPCMethodAnnotation
    public RPCBatch6Wave53B.MWTaskRewardResponse mWTaskReward(
            RequestContext context, RPCBatch6Wave53B.MWTaskRewardRequest request) {
        UserInfo user = context.getUser();
        int taskId = (request != null && request.taskId != null) ? request.taskId.intValue() : 1;
        MatchWarResult res = Batch6Wave53BService.instance.claimTaskReward(user, 0L, taskId);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave53B.MWTaskRewardResponse resp = new RPCBatch6Wave53B.MWTaskRewardResponse();
        resp.rewards = res.grantedRewards;
        resp.tip = Boolean.valueOf(Batch6Wave53BService.instance.hasTaskOrSeasonRedDot(res.state));
        return resp;
    }

    // 45. mWUpdateUserData (930550)
    @RPCMethodAnnotation
    public RPCBatch6Wave53B.MWUpdateUserDataResponse mWUpdateUserData(
            RequestContext context, RPCBatch6Wave53B.MWUpdateUserDataRequest request) {
        UserInfo user = context.getUser();
        MatchWarResult res = Batch6Wave53BService.instance.syncMapData(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave53B.MWUpdateUserDataResponse resp = new RPCBatch6Wave53B.MWUpdateUserDataResponse();
        resp.userData = Batch6Wave53BService.instance.buildUserData(user, res.state, res.myAlliance);
        return resp;
    }

    // 46. mWPreSetTroop (930551)
    @RPCMethodAnnotation
    public RPCBatch6Wave53B.MWPreSetTroopResponse mWPreSetTroop(
            RequestContext context, RPCBatch6Wave53B.MWPreSetTroopRequest request) {
        UserInfo user = context.getUser();
        List<Integer> soldiers = (request != null) ? request.soldiers : null;
        long fighterId = (request != null && request.fighterId != null) ? request.fighterId.longValue() : 0L;
        MatchWarResult res = Batch6Wave53BService.instance.preSetTroop(user, 0L, soldiers, fighterId);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave53B.MWPreSetTroopResponse resp = new RPCBatch6Wave53B.MWPreSetTroopResponse();
        resp.preSoldiers = Batch6Wave53BService.soldierMapToFlatList(res.state.preSoldiers);
        resp.preFighterId = Long.valueOf(res.state.preFighterId);
        return resp;
    }

    // 47. mWBuyBpScore (930552)
    @RPCMethodAnnotation
    public RPCBatch6Wave53B.MWBuyBpScoreResponse mWBuyBpScore(
            RequestContext context, RPCBatch6Wave53B.MWBuyBpScoreRequest request) {
        UserInfo user = context.getUser();
        int lv = (request != null && request.level != null) ? request.level.intValue() : 1;
        MatchWarResult res = Batch6Wave53BService.instance.buyBpScore(user, 0L, lv);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave53B.MWBuyBpScoreResponse resp = new RPCBatch6Wave53B.MWBuyBpScoreResponse();
        resp.score = Integer.valueOf(res.state.bpScore);
        resp.buyScore = Integer.valueOf(res.state.bpBuyScore);
        resp.level = Integer.valueOf(Math.min(Batch6Wave53BService.MW_BP_MAX_LEVEL,
                res.state.bpScore / Batch6Wave53BService.MW_BP_SCORE_STEP));
        return resp;
    }

    // 48. mWPvpMatchSuccess (930553) - push action + safe response
    @RPCMethodAnnotation
    public RPCBatch6Wave53B.MWPvpMatchSuccessResponse mWPvpMatchSuccess(
            RequestContext context, RPCBatch6Wave53B.MWPvpMatchSuccessRequest request) {
        UserInfo user = context.getUser();
        MatchWarResult res = Batch6Wave53BService.instance.queryInfo(user, 0L);
        RPCBatch6Wave53B.MWPvpMatchSuccessResponse resp = new RPCBatch6Wave53B.MWPvpMatchSuccessResponse();
        long endSec = (res.state != null && res.state.warEndTime > 0L)
                ? res.state.warEndTime : (nowSec() + Batch6Wave53BService.MW_FIGHT_MINUTES * 60L);
        resp.endTimeMs = Long.valueOf(endSec * 1000L);
        resp.warId = Long.valueOf(res.state != null ? res.state.currentWarId : 0L);
        return resp;
    }

    // 49. mWQueryPvpRecords (930554)
    @RPCMethodAnnotation
    public RPCBatch6Wave53B.MWQueryPvpRecordsResponse mWQueryPvpRecords(
            RequestContext context, RPCBatch6Wave53B.MWQueryPvpRecordsRequest request) {
        UserInfo user = context.getUser();
        MatchWarResult res = Batch6Wave53BService.instance.queryInfo(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave53B.MWQueryPvpRecordsResponse resp = new RPCBatch6Wave53B.MWQueryPvpRecordsResponse();
        resp.records = Batch6Wave53BService.instance.buildPvpRecords(res.state);
        return resp;
    }

    // 50. mWQueryPvpRank (930555)
    @RPCMethodAnnotation
    public RPCBatch6Wave53B.MWQueryPvpRankResponse mWQueryPvpRank(
            RequestContext context, RPCBatch6Wave53B.MWQueryPvpRankRequest request) {
        UserInfo user = context.getUser();
        long warId = (request != null && request.warId != null) ? request.warId.longValue() : 0L;
        MatchWarResult res = Batch6Wave53BService.instance.queryInfo(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave53B.MWQueryPvpRankResponse resp = new RPCBatch6Wave53B.MWQueryPvpRankResponse();
        resp.rank = Batch6Wave53BService.instance.buildBattleScoreRank(user, res.state, res.myAlliance, warId);
        return resp;
    }

    // 51. mWEnd (930556)
    @RPCMethodAnnotation
    public RPCBatch6Wave53B.MWEndResponse mWEnd(
            RequestContext context, RPCBatch6Wave53B.MWEndRequest request) {
        UserInfo user = context.getUser();
        MatchWarResult res = Batch6Wave53BService.instance.endWar(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave53B.MWEndResponse resp = new RPCBatch6Wave53B.MWEndResponse();
        resp.team1Score = Integer.valueOf(res.endTeam1Score);
        resp.team2Score = Integer.valueOf(res.endTeam2Score);
        resp.userBeforeScore = Integer.valueOf(res.beforeLadderScore);
        resp.userAfterScore = Integer.valueOf(res.afterLadderScore);
        resp.userTeam = Integer.valueOf(1);
        resp.winTeam = Integer.valueOf(res.endWinTeam);
        resp.autoPunish = Integer.valueOf(res.endAutoPunish); // MUST be non-null for Lua `if data.a_p < 0`
        resp.awards = Batch6Wave53BService.instance.buildEndAwards(user, res.state, res.myAlliance);
        return resp;
    }

    // 52. mWPvpPreSearchPlayers (930557)
    @RPCMethodAnnotation
    public RPCBatch6Wave53B.MWPvpPreSearchPlayersResponse mWPvpPreSearchPlayers(
            RequestContext context, RPCBatch6Wave53B.MWPvpPreSearchPlayersRequest request) {
        UserInfo user = context.getUser();
        MatchWarResult res = Batch6Wave53BService.instance.preSearchPlayers(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave53B.MWPvpPreSearchPlayersResponse resp = new RPCBatch6Wave53B.MWPvpPreSearchPlayersResponse();
        resp.recent = res.recentPlayers;
        resp.alliance = res.alliancePlayers;
        resp.serverGroup = res.serverGroup;
        return resp;
    }

    // 53. mWSyncTerriScore (930559)
    @RPCMethodAnnotation
    public RPCBatch6Wave53B.MWSyncTerriScoreResponse mWSyncTerriScore(
            RequestContext context, RPCBatch6Wave53B.MWSyncTerriScoreRequest request) {
        UserInfo user = context.getUser();
        MatchWarResult res = Batch6Wave53BService.instance.syncMapData(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave53B.MWSyncTerriScoreResponse resp = new RPCBatch6Wave53B.MWSyncTerriScoreResponse();
        resp.userTop3 = Batch6Wave53BService.instance.buildTop3Users(user, res.state, res.myAlliance);
        resp.myRank = Integer.valueOf(1);
        resp.allianceScores = Batch6Wave53BService.instance.buildWarAlliances(res.state, res.myAlliance);
        return resp;
    }

    // 54. mWBattleChannelChat (930561)
    @RPCMethodAnnotation
    public RPCBatch6Wave53B.MWBattleChannelChatResponse mWBattleChannelChat(
            RequestContext context, RPCBatch6Wave53B.MWBattleChannelChatRequest request) {
        UserInfo user = context.getUser();
        String msg = (request != null && request.message != null) ? request.message : "";
        MatchWarResult res = Batch6Wave53BService.instance.sendChat(user, 0L, 1, msg, 0, 0L, 0);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave53B.MWBattleChannelChatResponse resp = new RPCBatch6Wave53B.MWBattleChannelChatResponse();
        resp.chat = res.lastChat;
        return resp;
    }

    // 55. mWChat (930562)
    @RPCMethodAnnotation
    public RPCBatch6Wave53B.MWChatResponse mWChat(
            RequestContext context, RPCBatch6Wave53B.MWChatRequest request) {
        UserInfo user = context.getUser();
        int scope = (request != null && request.scope != null) ? request.scope.intValue() : 0;
        String msg = (request != null && request.message != null) ? request.message : "";
        int cmd = (request != null && request.commandType != null) ? request.commandType.intValue() : 0;
        long atUid = (request != null && request.atUserId != null) ? request.atUserId.longValue() : 0L;
        int gif = (request != null && request.gif != null) ? request.gif.intValue() : 0;

        MatchWarResult res = Batch6Wave53BService.instance.sendChat(user, 0L, scope, msg, cmd, atUid, gif);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave53B.MWChatResponse resp = new RPCBatch6Wave53B.MWChatResponse();
        resp.teamId = Integer.valueOf(1);
        resp.chat = res.lastChat;
        return resp;
    }

    // 56. mWChatPush (930564) - push action + safe response
    @RPCMethodAnnotation
    public RPCBatch6Wave53B.MWChatPushResponse mWChatPush(
            RequestContext context, RPCBatch6Wave53B.MWChatPushRequest request) {
        return new RPCBatch6Wave53B.MWChatPushResponse();
    }

    // 57. mWTranslateChat (930565)
    @RPCMethodAnnotation
    public RPCBatch6Wave53B.MWTranslateChatResponse mWTranslateChat(
            RequestContext context, RPCBatch6Wave53B.MWTranslateChatRequest request) {
        UserInfo user = context.getUser();
        long chatId = (request != null && request.chatId != null) ? request.chatId.longValue() : 0L;
        String lan = (request != null && request.language != null) ? request.language : "zh_CN";
        MatchWarResult res = Batch6Wave53BService.instance.translateChat(user, 0L, chatId, lan);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave53B.MWTranslateChatResponse resp = new RPCBatch6Wave53B.MWTranslateChatResponse();
        resp.ok = Boolean.TRUE;
        resp.chat = res.lastChat;
        return resp;
    }

    // 58. mWCancelAutoMarch (930566)
    @RPCMethodAnnotation
    public RPCBatch6Wave53B.MWCancelAutoMarchResponse mWCancelAutoMarch(
            RequestContext context, RPCBatch6Wave53B.MWCancelAutoMarchRequest request) {
        UserInfo user = context.getUser();
        MatchWarResult res = Batch6Wave53BService.instance.cancelAutoMarch(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave53B.MWCancelAutoMarchResponse resp = new RPCBatch6Wave53B.MWCancelAutoMarchResponse();
        resp.autoMarching = Boolean.valueOf(res.state.autoMarching);
        resp.enterTimeMs = Long.valueOf(res.state.autoMarchEnterMs);
        resp.totalTimeMs = Long.valueOf(res.state.autoMarchTotalMs);
        return resp;
    }

    // 59. mWAutoMarchSync (930567) - push action + safe response
    @RPCMethodAnnotation
    public RPCBatch6Wave53B.MWAutoMarchSyncResponse mWAutoMarchSync(
            RequestContext context, RPCBatch6Wave53B.MWAutoMarchSyncRequest request) {
        UserInfo user = context.getUser();
        MatchWarResult res = Batch6Wave53BService.instance.queryInfo(user, 0L);
        RPCBatch6Wave53B.MWAutoMarchSyncResponse resp = new RPCBatch6Wave53B.MWAutoMarchSyncResponse();
        resp.autoMarching = Boolean.valueOf(res.state != null && res.state.autoMarching);
        resp.enterTimeMs = Long.valueOf(res.state != null ? res.state.autoMarchEnterMs : 0L);
        resp.totalTimeMs = Long.valueOf(res.state != null ? res.state.autoMarchTotalMs : 0L);
        return resp;
    }

    // 60. mWEmoji (930569)
    @RPCMethodAnnotation
    public RPCBatch6Wave53B.MWEmojiResponse mWEmoji(
            RequestContext context, RPCBatch6Wave53B.MWEmojiRequest request) {
        UserInfo user = context.getUser();
        long nodeId = (request != null && request.nodeId != null) ? request.nodeId.longValue() : 1L;
        int emojiId = (request != null && request.emojiId != null) ? request.emojiId.intValue() : 1;
        MatchWarResult res = Batch6Wave53BService.instance.sendEmoji(user, 0L, nodeId, emojiId);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch6Wave53B.MWEmojiResponse resp = new RPCBatch6Wave53B.MWEmojiResponse();
        resp.senderName = (user.getName() != null && !user.getName().isEmpty()) ? user.getName() : ("Commander#" + user.getId());
        resp.teamId = Integer.valueOf(1);
        resp.emojiId = Integer.valueOf(res.emojiId);
        resp.nodeId = Long.valueOf(res.emojiNodeId);
        return resp;
    }

    // 61. mWEmojiPush (930570) - push action + safe response
    @RPCMethodAnnotation
    public RPCBatch6Wave53B.MWEmojiPushResponse mWEmojiPush(
            RequestContext context, RPCBatch6Wave53B.MWEmojiPushRequest request) {
        RPCBatch6Wave53B.MWEmojiPushResponse resp = new RPCBatch6Wave53B.MWEmojiPushResponse();
        resp.senderName = "";
        resp.teamId = Integer.valueOf(1);
        resp.emojiId = Integer.valueOf(1);
        resp.nodeId = Long.valueOf(1L);
        return resp;
    }

    // 62. mWInspire (930504) - MatchWar battlefield inspire
    @RPCMethodAnnotation
    public RPCBatch6Wave53B.MWInspireResponse mWInspire(
            RequestContext context, RPCBatch6Wave53B.MWInspireRequest request) {
        UserInfo user = context.getUser();
        int nextCount = Batch6Wave53BService.instance.inspireMatchWar(user, 0L);
        RPCBatch6Wave53B.MWInspireResponse resp = new RPCBatch6Wave53B.MWInspireResponse();
        resp.inspireCount = Integer.valueOf(nextCount);
        return resp;
    }
}
