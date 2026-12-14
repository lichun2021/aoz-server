package com.camelgames.doomsdayserver.rpc.impl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.gameplay13885.Batch2GameplayService;
import com.camelgames.doomsdayserver.gameplay13885.Batch2GameplayService.ArmsRaceBoxView;
import com.camelgames.doomsdayserver.gameplay13885.Batch2GameplayService.ArmsRaceResult;
import com.camelgames.doomsdayserver.gameplay13885.Batch2GameplayService.ArmsRaceScheView;
import com.camelgames.doomsdayserver.gameplay13885.Batch2GameplayService.ArmsRaceTaskView;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCArmsRace;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;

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
            vt.icon = "armsrace_task_" + tv.id;
            vt.jumpId = tv.jumpId;
            vt.score = tv.score;
            vt.isRecommend = tv.recommend;
            vt.desc = tv.desc;
            vt.level = tv.level;
            resp.tasks.add(vt);
        }
        return resp;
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
