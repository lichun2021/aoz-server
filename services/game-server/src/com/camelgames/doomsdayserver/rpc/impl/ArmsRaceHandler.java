package com.camelgames.doomsdayserver.rpc.impl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.gameplay13885.Batch2GameplayService;
import com.camelgames.doomsdayserver.gameplay13885.Batch2GameplayService.ArmsRaceBoxView;
import com.camelgames.doomsdayserver.gameplay13885.Batch2GameplayService.ArmsRaceRankRow;
import com.camelgames.doomsdayserver.gameplay13885.Batch2GameplayService.ArmsRaceResult;
import com.camelgames.doomsdayserver.gameplay13885.Batch2GameplayService.ArmsRaceScheView;
import com.camelgames.doomsdayserver.gameplay13885.Batch2GameplayService.ArmsRaceTaskView;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCArmsRace;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.messages.view.ViewUserSimple;

/**
 * AOZ 1.3.885 ArmsRace (军备竞赛) RPC Handler.
 * Official action IDs: 971020, 971021, 971022, 971023.
 */
@RPCAnnotation
public class ArmsRaceHandler {

    private List<RPCArmsRace.ViewArmsRaceBadgeReward> toBadgeViews(ArmsRaceResult res) {
        List<RPCArmsRace.ViewArmsRaceBadgeReward> list = new ArrayList<RPCArmsRace.ViewArmsRaceBadgeReward>();
        for (ArmsRaceBoxView bv : res.badgeBoxes) {
            RPCArmsRace.ViewArmsRaceBadgeReward v = new RPCArmsRace.ViewArmsRaceBadgeReward();
            v.point = bv.threshold;
            v.state = bv.state;
            v.rewards = bv.rewards;
            list.add(v);
        }
        return list;
    }

    private List<RPCArmsRace.ViewArmsRaceSche> toScheViews(ArmsRaceResult res) {
        List<RPCArmsRace.ViewArmsRaceSche> list = new ArrayList<RPCArmsRace.ViewArmsRaceSche>();
        for (ArmsRaceScheView sv : res.schedule) {
            RPCArmsRace.ViewArmsRaceSche v = new RPCArmsRace.ViewArmsRaceSche();
            v.type = sv.type;
            v.startTime = sv.startTime;
            v.endTime = sv.endTime;
            list.add(v);
        }
        return list;
    }

    @RPCMethodAnnotation
    public RPCArmsRace.InfoResponse armsRaceInfo(RequestContext context, RPCArmsRace.InfoRequest request) {
        UserInfo user = context.getUser();
        ArmsRaceResult res = Batch2GameplayService.instance.queryArmsRace(user);

        RPCArmsRace.InfoResponse resp = new RPCArmsRace.InfoResponse();
        resp.badgeCount = res.badgeCount;
        resp.dayEndTime = res.dayEndTime;
        resp.raceRange = Arrays.asList(1, 50);

        RPCArmsRace.ViewArmsRaceInfo dinfo = new RPCArmsRace.ViewArmsRaceInfo();
        dinfo.day = res.stageDay;
        dinfo.type = res.stageType;
        dinfo.score = res.stageScore;
        dinfo.stageEndTime = res.stageEndTime;
        dinfo.icon = "armsrace_banner_" + res.stageType;
        dinfo.stageRewards = new ArrayList<RPCArmsRace.ViewArmsRaceDayRewardConf>();
        for (ArmsRaceBoxView bv : res.scoreBoxes) {
            RPCArmsRace.ViewArmsRaceDayRewardConf vc = new RPCArmsRace.ViewArmsRaceDayRewardConf();
            vc.id = bv.id;
            vc.score = bv.threshold;
            vc.rewards = bv.rewards;
            vc.badgeCount = bv.badgeReward;
            vc.state = bv.state;
            vc.boxValue = bv.threshold / 10;
            dinfo.stageRewards.add(vc);
        }
        dinfo.schedule = toScheViews(res);
        resp.dinfo = dinfo;
        resp.badgeBoxes = toBadgeViews(res);

        resp.tasks = new ArrayList<RPCArmsRace.ViewArmsRaceTask>();
        for (ArmsRaceTaskView tv : res.tasks) {
            RPCArmsRace.ViewArmsRaceTask vt = new RPCArmsRace.ViewArmsRaceTask();
            vt.id = tv.id;
            vt.taskType = tv.taskType;
            vt.icon = "ArmsRace_Icon_task_Classification_" + (((tv.id - 1) % 11) + 1);
            vt.jumpId = tv.jumpId;
            vt.score = tv.score;
            vt.isRecommend = tv.recommend;
            vt.desc = tv.desc;
            vt.level = tv.level;
            resp.tasks.add(vt);
        }

        // Populate sdul (multi-day calendar schedule)
        resp.schedule = new ArrayList<RPCArmsRace.ViewArmsRaceInfo>();
        long nowSec = System.currentTimeMillis() / 1000L;
        long baseDay = nowSec - (nowSec % 86400L);
        for (int d = 1; d <= 4; d++) {
            RPCArmsRace.ViewArmsRaceInfo dayInfo = new RPCArmsRace.ViewArmsRaceInfo();
            dayInfo.day = d;
            dayInfo.type = d;
            dayInfo.score = (d == res.stageDay) ? res.stageScore : 0;
            dayInfo.stageEndTime = baseDay + d * 86400L;
            dayInfo.icon = "armsrace_banner_" + d;
            dayInfo.stageRewards = new ArrayList<RPCArmsRace.ViewArmsRaceDayRewardConf>();
            dayInfo.schedule = new ArrayList<RPCArmsRace.ViewArmsRaceSche>();
            long dayStart = baseDay + (d - 1) * 86400L;
            for (int slot = 0; slot < 3; slot++) {
                RPCArmsRace.ViewArmsRaceSche sc = new RPCArmsRace.ViewArmsRaceSche();
                sc.type = ((d + slot - 1) % 4) + 1;
                sc.startTime = dayStart + slot * 28800L;
                sc.endTime = sc.startTime + 28800L;
                dayInfo.schedule.add(sc);
            }
            resp.schedule.add(dayInfo);
        }

        // Populate rs (real rank list + self rank -> eliminates hardcoded mock alliance/score)
        RPCArmsRace.ViewArmsRaceRankInfo rankInfo = new RPCArmsRace.ViewArmsRaceRankInfo();
        rankInfo.rankList = new ArrayList<ViewUserSimple>();
        List<ArmsRaceRankRow> rankRows = Batch2GameplayService.instance.queryArmsRaceRanks(res.seasonId, 50);
        ViewUserSimple selfView = null;
        for (ArmsRaceRankRow rr : rankRows) {
            ViewUserSimple vus = buildRankUserView(rr.uid, rr.name, rr.rank, rr.score);
            rankInfo.rankList.add(vus);
            if (rr.uid == user.getId()) {
                selfView = vus;
            }
        }
        if (selfView == null) {
            selfView = buildRankUserView(user.getId(), user.getName(), rankInfo.rankList.size() + 1, res.stageScore);
            rankInfo.rankList.add(selfView);
        }
        rankInfo.selfRank = selfView;
        resp.rankInfo = rankInfo;

        // Populate rr_conf (rank reward tiers)
        resp.rankRewards = new ArrayList<RPCArmsRace.ViewArmsRaceRankReward>();
        int[][] tiers = new int[][] { { 1, 1, 500, 3 }, { 2, 3, 300, 2 }, { 4, 10, 180, 1 }, { 11, 50, 100, 1 } };
        for (int[] t : tiers) {
            RPCArmsRace.ViewArmsRaceRankReward rr = new RPCArmsRace.ViewArmsRaceRankReward();
            rr.startRank = t[0];
            rr.endRank = t[1];
            rr.rewards = new ArrayList<Reward>();
            rr.rewards.add(new Reward(GlobalType.freeMojo, t[2]));
            rr.rewards.add(new Reward(Batch2GameplayService.ITEM_SENIOR_RECRUIT, 0, t[3]));
            rr.rewards.add(new Reward(Batch2GameplayService.ITEM_COMMON_SPEED_5M, 0, t[3] * 2));
            resp.rankRewards.add(rr);
        }
        return resp;
    }

    private ViewUserSimple buildRankUserView(long uid, String fallbackName, int rankIndex, int score) {
        ViewUserSimple vus = ViewService.instance.createSimplestUserInfoView(uid);
        if (vus == null) {
            vus = new ViewUserSimple();
            vus.id = uid;
            vus.name = (fallbackName != null && !fallbackName.isEmpty()) ? fallbackName : ("Commander#" + uid);
            vus.serverId = ConstantConfig.server_id;
        }
        if (vus.serverId == null || vus.serverId.intValue() <= 0) {
            vus.serverId = ConstantConfig.server_id;
        }
        if (vus.name == null || vus.name.isEmpty()) {
            vus.name = (fallbackName != null && !fallbackName.isEmpty()) ? fallbackName : ("Commander#" + uid);
        }
        vus.commonRankIndex = Integer.valueOf(rankIndex);
        vus.commnRankScore = Long.valueOf(score);
        vus.rankScore = Integer.valueOf(score);
        return vus;
    }

    @RPCMethodAnnotation
    public RPCArmsRace.ScoreRewardsResponse armsRaceScoreRewards(RequestContext context, RPCArmsRace.ScoreRewardsRequest request) {
        UserInfo user = context.getUser();
        int score = (request != null) ? request.score : 0;
        ArmsRaceResult res = Batch2GameplayService.instance.claimArmsRaceScoreReward(user, score);
        RPCArmsRace.ScoreRewardsResponse resp = new RPCArmsRace.ScoreRewardsResponse();
        resp.badgeCount = res.badgeCount;
        resp.badgeBoxes = toBadgeViews(res);
        resp.rewards = res.grantedRewards;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCArmsRace.BadgeBoxResponse armsRaceBadgeBox(RequestContext context, RPCArmsRace.BadgeBoxRequest request) {
        UserInfo user = context.getUser();
        int score = (request != null) ? request.score : 0;
        ArmsRaceResult res = Batch2GameplayService.instance.claimArmsRaceBadgeBox(user, score);
        RPCArmsRace.BadgeBoxResponse resp = new RPCArmsRace.BadgeBoxResponse();
        resp.badgeBoxes = toBadgeViews(res);
        resp.rewards = res.grantedRewards;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCArmsRace.DailyStageResponse armsRaceDailyStage(RequestContext context, RPCArmsRace.DailyStageRequest request) {
        UserInfo user = context.getUser();
        ArmsRaceResult res = Batch2GameplayService.instance.queryArmsRace(user);
        RPCArmsRace.DailyStageResponse resp = new RPCArmsRace.DailyStageResponse();
        resp.schedule = toScheViews(res);
        return resp;
    }
}
