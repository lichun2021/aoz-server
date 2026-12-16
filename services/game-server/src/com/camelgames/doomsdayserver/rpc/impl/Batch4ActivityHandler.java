package com.camelgames.doomsdayserver.rpc.impl;

import java.util.ArrayList;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.gameplay13885.Batch4ActivityService;
import com.camelgames.doomsdayserver.gameplay13885.Batch4ActivityService.BlindBoxPartyResult;
import com.camelgames.doomsdayserver.gameplay13885.Batch4ActivityService.PartyEntryView;
import com.camelgames.doomsdayserver.gameplay13885.Batch4ActivityService.RedEnvelopeResult;
import com.camelgames.doomsdayserver.gameplay13885.Batch4ActivityService.RhythmRankRow;
import com.camelgames.doomsdayserver.gameplay13885.Batch4ActivityService.RhythmResult;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch4Activities;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCErrorType;

/**
 * AOZ 1.3.885 Phase 3 Batch 4 Quick Activities Official RPC Handler.
 *
 * Registers ONLY the 14 newly added action IDs:
 *   - 3090 BlindBoxParty:      971230 - 971234
 *   - 3091 BlindBoxMusicGame:  971300 - 971305
 *   - 3092 SelectRedPackage:   971320 - 971322
 *
 * CRITICAL:
 *   - 971208/971209 (3111 CollectionLimitRecruit) remain registered in Batch3P1Handler (delegated to Batch4ActivityService).
 *   - 830030/830031 (3074 OneWeekSignIn) remain registered in Batch3P0Handler.
 *   Do NOT duplicate @RPCMethodAnnotation on 971208/971209/830030/830031 here!
 */
@RPCAnnotation
public class Batch4ActivityHandler {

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
            vus.name = (fallbackName != null) ? fallbackName : ("Commander#" + uid);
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

    // ==================== 3. 3090 BlindBoxParty (971230 - 971234) ====================

    @RPCMethodAnnotation
    public RPCBatch4Activities.MusicFestivalPartyQueryInfoResponse musicFestivalPartyQueryInfo(
            RequestContext context, RPCBatch4Activities.MusicFestivalPartyQueryInfoRequest request) {
        UserInfo user = context.getUser();
        BlindBoxPartyResult res = Batch4ActivityService.instance.queryBlindBoxPartyInfo(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch4Activities.MusicFestivalPartyQueryInfoResponse resp =
                new RPCBatch4Activities.MusicFestivalPartyQueryInfoResponse();
        resp.costReward = res.costReward;
        resp.rewards = Batch4ActivityService.instance.toPartyBoxRewardViews(res.rewardPools);
        resp.openCount = Integer.valueOf(res.activeUserOpenCount);
        resp.openPartyLimit = Integer.valueOf(res.openPartyLimit);
        resp.allianceOpenCount = Integer.valueOf(res.allianceOpenCount);
        resp.openPartyAllianceLimit = Integer.valueOf(res.openPartyAllianceLimit);
        resp.packageJumpId = Integer.valueOf(res.packageJumpId);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch4Activities.MusicFestivalPartyOpenResponse musicFestivalPartyOpen(
            RequestContext context, RPCBatch4Activities.MusicFestivalPartyOpenRequest request) {
        UserInfo user = context.getUser();
        BlindBoxPartyResult res = Batch4ActivityService.instance.openBlindBoxParty(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch4Activities.MusicFestivalPartyOpenResponse resp =
                new RPCBatch4Activities.MusicFestivalPartyOpenResponse();
        resp.partyId = Long.valueOf(res.activePartyId);
        resp.openCount = Integer.valueOf(res.activeUserOpenCount);
        resp.openPartyLimit = Integer.valueOf(res.openPartyLimit);
        resp.allianceOpenCount = Integer.valueOf(res.allianceOpenCount);
        resp.openPartyAllianceLimit = Integer.valueOf(res.openPartyAllianceLimit);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch4Activities.MusicFestivalPartyRewardResponse musicFestivalPartyReward(
            RequestContext context, RPCBatch4Activities.MusicFestivalPartyRewardRequest request) {
        UserInfo user = context.getUser();
        long targetUid = (request != null && request.targetUserId != null)
                ? request.targetUserId.longValue() : user.getId();
        BlindBoxPartyResult res = Batch4ActivityService.instance.claimBlindBoxPartyReward(user, 0L, targetUid);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch4Activities.MusicFestivalPartyRewardResponse resp =
                new RPCBatch4Activities.MusicFestivalPartyRewardResponse();
        resp.rewards = res.grantedRewards;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch4Activities.ShareMusicFestivalPartyResponse shareMusicFestivalParty(
            RequestContext context, RPCBatch4Activities.ShareMusicFestivalPartyRequest request) {
        UserInfo user = context.getUser();
        boolean world = (request != null && request.world != null) && request.world.booleanValue();
        long partyId = (request != null && request.partyId != null) ? request.partyId.longValue() : 0L;
        BlindBoxPartyResult res = Batch4ActivityService.instance.shareBlindBoxParty(user, 0L, world, partyId);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch4Activities.ShareMusicFestivalPartyResponse resp =
                new RPCBatch4Activities.ShareMusicFestivalPartyResponse();
        resp.partyId = Long.valueOf(res.activePartyId);
        resp.shareCount = Integer.valueOf(res.shareCount);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch4Activities.MusicFestivalGetPartyListResponse musicFestivalGetPartyList(
            RequestContext context, RPCBatch4Activities.MusicFestivalGetPartyListRequest request) {
        UserInfo user = context.getUser();
        BlindBoxPartyResult res = Batch4ActivityService.instance.getBlindBoxPartyList(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch4Activities.MusicFestivalGetPartyListResponse resp =
                new RPCBatch4Activities.MusicFestivalGetPartyListResponse();
        resp.parties = new ArrayList<RPCBatch4Activities.ViewMusicFestivalParty>();
        for (PartyEntryView pe : res.parties) {
            RPCBatch4Activities.ViewMusicFestivalParty vp = new RPCBatch4Activities.ViewMusicFestivalParty();
            vp.id = Long.valueOf(pe.partyId);
            vp.startTime = Long.valueOf(pe.startTime);
            vp.endTime = Long.valueOf(pe.endTime);
            vp.participateCount = Integer.valueOf(pe.participateCount);
            vp.participateCountLimit = Integer.valueOf(pe.participateCountLimit);
            vp.status = Integer.valueOf(pe.status);
            vp.userInfo = buildSafeUserSimple(pe.hostUserId, pe.hostName, 0, 0L);
            resp.parties.add(vp);
        }
        resp.rewardCount = Integer.valueOf(res.dailyClaimCount);
        resp.rewardCountConf = Integer.valueOf(res.dailyClaimLimit);
        return resp;
    }

    // ==================== 4. 3091 BlindBoxMusicGame / Rhythm (971300 - 971305) ====================

    @RPCMethodAnnotation
    public RPCBatch4Activities.RhythmQueryInfoResponse rhythmQueryInfo(
            RequestContext context, RPCBatch4Activities.RhythmQueryInfoRequest request) {
        UserInfo user = context.getUser();
        RhythmResult res = Batch4ActivityService.instance.rhythmQueryInfo(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch4Activities.RhythmQueryInfoResponse resp = new RPCBatch4Activities.RhythmQueryInfoResponse();
        resp.finishList = Batch4ActivityService.instance.buildRhythmFinishList();
        resp.rankRewardList = Batch4ActivityService.instance.buildRhythmRankRewards();
        resp.scoreList = Batch4ActivityService.instance.buildRhythmScoreList();
        resp.comboList = Batch4ActivityService.instance.buildRhythmComboList();
        resp.costRewards = res.costRewards;
        resp.beatList = Batch4ActivityService.instance.buildRhythmBeatList();
        resp.musicList = Batch4ActivityService.instance.buildRhythmMusicList();
        resp.packageJumpId = Integer.valueOf(res.packageJumpId);
        resp.maxScore = Integer.valueOf(res.bestScore);
        resp.fastScore = Integer.valueOf(res.fastScore);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch4Activities.RhythmStartGameResponse rhythmStartGame(
            RequestContext context, RPCBatch4Activities.RhythmStartGameRequest request) {
        UserInfo user = context.getUser();
        RhythmResult res = Batch4ActivityService.instance.rhythmStartGame(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch4Activities.RhythmStartGameResponse resp = new RPCBatch4Activities.RhythmStartGameResponse();
        resp.musicIndex = Integer.valueOf(res.musicIndex);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch4Activities.RhythmFinishGameResponse rhythmFinishGame(
            RequestContext context, RPCBatch4Activities.RhythmFinishGameRequest request) {
        UserInfo user = context.getUser();
        int score = (request != null && request.score != null) ? request.score.intValue() : 0;
        RhythmResult res = Batch4ActivityService.instance.rhythmFinishGame(user, 0L, score);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch4Activities.RhythmFinishGameResponse resp = new RPCBatch4Activities.RhythmFinishGameResponse();
        resp.newRecord = Boolean.valueOf(res.newRecord);
        resp.showRewards = res.grantedRewards;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch4Activities.RhythmTaskResponse rhythmTask(
            RequestContext context, RPCBatch4Activities.RhythmTaskRequest request) {
        UserInfo user = context.getUser();
        int opType = (request != null && request.opType != null) ? request.opType.intValue() : 0;
        Integer taskId = (request != null) ? request.params : null;
        RhythmResult res = Batch4ActivityService.instance.rhythmTask(user, 0L, opType, taskId);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch4Activities.RhythmTaskResponse resp = new RPCBatch4Activities.RhythmTaskResponse();
        resp.taskList = Batch4ActivityService.instance.toRhythmTaskViews(res.tasks);
        resp.showRewards = res.grantedRewards;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch4Activities.RhythmRankResponse rhythmRank(
            RequestContext context, RPCBatch4Activities.RhythmRankRequest request) {
        UserInfo user = context.getUser();
        RhythmResult res = Batch4ActivityService.instance.rhythmRank(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch4Activities.RhythmRankResponse resp = new RPCBatch4Activities.RhythmRankResponse();
        resp.rankList = new ArrayList<ViewUserSimple>();
        for (RhythmRankRow rr : res.ranks) {
            ViewUserSimple vus = buildSafeUserSimple(rr.uid, rr.name, rr.rank, rr.bestScore);
            resp.rankList.add(vus);
            if (rr.uid == user.getId()) {
                resp.myRank = vus;
            }
        }
        if (resp.myRank == null && res.selfRank != null) {
            resp.myRank = buildSafeUserSimple(
                    res.selfRank.uid, res.selfRank.name, res.selfRank.rank, res.selfRank.bestScore);
        }
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch4Activities.RhythmAutoGameResponse rhythmAutoGame(
            RequestContext context, RPCBatch4Activities.RhythmAutoGameRequest request) {
        UserInfo user = context.getUser();
        int useCount = (request != null && request.useCount != null) ? request.useCount.intValue() : 1;
        RhythmResult res = Batch4ActivityService.instance.rhythmAutoGame(user, 0L, useCount);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch4Activities.RhythmAutoGameResponse resp = new RPCBatch4Activities.RhythmAutoGameResponse();
        resp.showRewards = res.grantedRewards;
        return resp;
    }

    // ==================== 5. 3092 SelectRedPackage / RedEnvelope (971320 - 971322) ====================

    @RPCMethodAnnotation
    public RPCBatch4Activities.RedEnvelopeQueryInfoResponse redEnvelopeQueryInfo(
            RequestContext context, RPCBatch4Activities.RedEnvelopeQueryInfoRequest request) {
        UserInfo user = context.getUser();
        RedEnvelopeResult res = Batch4ActivityService.instance.queryRedEnvelope(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch4Activities.RedEnvelopeQueryInfoResponse resp =
                new RPCBatch4Activities.RedEnvelopeQueryInfoResponse();
        resp.redEnvelopeId = Integer.valueOf(res.selectedEnvelopeId);
        resp.currentScore = Integer.valueOf(res.currentScore);
        resp.alliScore = Integer.valueOf(res.alliScore);
        resp.worldScore = Integer.valueOf(res.worldScore);
        resp.packageList = Batch4ActivityService.instance.toRedEnvelopePackageViews(res.packages);
        resp.mileStoneList = Batch4ActivityService.instance.toRedEnvelopeMilestoneViews(res.milestones);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch4Activities.RedEnvelopeSetPackageResponse redEnvelopeSetPackage(
            RequestContext context, RPCBatch4Activities.RedEnvelopeSetPackageRequest request) {
        UserInfo user = context.getUser();
        int envelopeId = (request != null && request.redEnvelopeId != null)
                ? request.redEnvelopeId.intValue() : Batch4ActivityService.RED_ENVELOPE_DEFAULT_ID;
        RedEnvelopeResult res = Batch4ActivityService.instance.setRedEnvelopePackage(user, 0L, envelopeId);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch4Activities.RedEnvelopeSetPackageResponse resp =
                new RPCBatch4Activities.RedEnvelopeSetPackageResponse();
        resp.redEnvelopeId = Integer.valueOf(res.selectedEnvelopeId);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBatch4Activities.RedEnvelopeMilestoneRewardResponse redEnvelopeMilestoneReward(
            RequestContext context, RPCBatch4Activities.RedEnvelopeMilestoneRewardRequest request) {
        UserInfo user = context.getUser();
        int milestoneScore = (request != null && request.mileStoneScore != null)
                ? request.mileStoneScore.intValue() : 0;
        RedEnvelopeResult res = Batch4ActivityService.instance.claimRedEnvelopeMilestone(user, 0L, milestoneScore);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);

        RPCBatch4Activities.RedEnvelopeMilestoneRewardResponse resp =
                new RPCBatch4Activities.RedEnvelopeMilestoneRewardResponse();
        resp.mileStoneList = Batch4ActivityService.instance.toRedEnvelopeMilestoneViews(res.milestones);
        resp.rewards = res.grantedRewards;
        return resp;
    }
}
