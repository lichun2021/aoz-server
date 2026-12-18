package com.camelgames.doomsdayserver.rpc.impl;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.gameplay13885.Batch2GameplayService;
import com.camelgames.doomsdayserver.gameplay13885.Batch2GameplayService.SevenDayChallengeView;
import com.camelgames.doomsdayserver.gameplay13885.Batch2GameplayService.SevenDayDayView;
import com.camelgames.doomsdayserver.gameplay13885.Batch2GameplayService.SevenDayPlanResult;
import com.camelgames.doomsdayserver.gameplay13885.Batch2GameplayService.SevenDayStageView;
import com.camelgames.doomsdayserver.gameplay13885.Batch2GameplayService.SevenDayTaskView;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSevenDayPlan;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;

/**
 * AOZ 1.3.885 SevenDayPlan (七日计划) RPC Handler.
 * Official action IDs: 971700, 971701, 971702, 971703.
 */
@RPCAnnotation
public class SevenDayPlanHandler {

    private static final int SEVEN_DAY_HERO_ID = 218103828; // ZT·蒂法
    private static final int SEVEN_DAY_SKIN_ITEM_GID = 67240526;

    private RPCSevenDayPlan.ViewSevenDayPlanConf buildConf() {
        RPCSevenDayPlan.ViewSevenDayPlanConf conf = new RPCSevenDayPlan.ViewSevenDayPlanConf();
        conf.bgChallenge = "SevenDays_Challenge";
        conf.bgTask = "SevenDays_Challenge";
        conf.challengeIcon = "7plan_challenge_icon";
        conf.durationDays = 7;
        conf.icon = "7plan_challenge_icon";
        conf.pointItemId = SEVEN_DAY_SKIN_ITEM_GID;
        conf.pointItemIcon = "icon_67240526";
        conf.pointItemLevel = 0;
        conf.pointIcon = "icon_67240526";
        conf.skinHeroId = SEVEN_DAY_HERO_ID;
        conf.totalDays = 7;
        conf.videoHeroId = SEVEN_DAY_HERO_ID;
        conf.heroId = SEVEN_DAY_HERO_ID;
        return conf;
    }

    private List<RPCSevenDayPlan.ViewSevenDayChallenge> toChallengeViews(SevenDayPlanResult res) {
        List<RPCSevenDayPlan.ViewSevenDayChallenge> list = new ArrayList<RPCSevenDayPlan.ViewSevenDayChallenge>();
        for (SevenDayChallengeView cv : res.challenges) {
            RPCSevenDayPlan.ViewSevenDayChallenge v = new RPCSevenDayPlan.ViewSevenDayChallenge();
            v.idx = cv.idx;
            v.desc = cv.desc;
            v.killed = cv.killed;
            v.monsterGid = cv.monsterGid;
            v.monsterLevel = cv.monsterLevel;
            v.monsterTime = 0L;
            v.nextIdx = (cv.idx < 5) ? (cv.idx + 1) : 0;
            v.rewards = cv.rewards;
            v.rewarded = cv.claimed;
            v.challengeSkins = Collections.singletonList(new Reward(SEVEN_DAY_SKIN_ITEM_GID, 0, cv.idx * 5));
            list.add(v);
        }
        return list;
    }

    private RPCSevenDayPlan.ViewSevenDayPlanData toViewData(SevenDayPlanResult res) {
        RPCSevenDayPlan.ViewSevenDayPlanData d = new RPCSevenDayPlan.ViewSevenDayPlanData();
        d.activated = true;
        d.activateTime = res.activateTime;
        d.currentDay = res.currentDay;
        d.endTime = res.endTime;
        d.hasMonster = true;
        d.mailSent = false;
        d.score = res.score;
        d.challengeTip = "击败荒野首领解锁丰厚首通奖励";

        d.dailyTasks = new ArrayList<RPCSevenDayPlan.ViewSevenDayTaskDay>();
        for (SevenDayDayView dv : res.days) {
            RPCSevenDayPlan.ViewSevenDayTaskDay vDay = new RPCSevenDayPlan.ViewSevenDayTaskDay();
            vDay.day = dv.day;
            vDay.groups = new ArrayList<RPCSevenDayPlan.ViewSevenDayTaskGroup>();

            RPCSevenDayPlan.ViewSevenDayTaskGroup g1 = new RPCSevenDayPlan.ViewSevenDayTaskGroup();
            g1.groupText = "每日成长";
            g1.tasks = new ArrayList<RPCSevenDayPlan.ViewSevenDayTask>();

            RPCSevenDayPlan.ViewSevenDayTaskGroup g2 = new RPCSevenDayPlan.ViewSevenDayTaskGroup();
            g2.groupText = "资源备战";
            g2.tasks = new ArrayList<RPCSevenDayPlan.ViewSevenDayTask>();

            for (SevenDayTaskView tv : dv.tasks) {
                RPCSevenDayPlan.ViewSevenDayTask vt = new RPCSevenDayPlan.ViewSevenDayTask();
                vt.day = tv.day;
                vt.idx = tv.idx;
                vt.group = tv.group;
                vt.groupDesc = tv.groupText;
                vt.groupText = tv.groupText;
                vt.taskType = tv.taskType;
                vt.jumpId = tv.jumpId;
                vt.progress = tv.progress;
                vt.target = tv.target;
                vt.completed = tv.completed;
                vt.rewarded = tv.claimed;
                vt.cond1 = 0;
                vt.taskText = tv.title;
                vt.rewards = tv.rewards;
                if (tv.group == 1) {
                    g1.tasks.add(vt);
                } else {
                    g2.tasks.add(vt);
                }
            }
            vDay.groups.add(g1);
            vDay.groups.add(g2);
            d.dailyTasks.add(vDay);
        }

        d.stageRewards = new ArrayList<RPCSevenDayPlan.ViewSevenDayStage>();
        for (SevenDayStageView sv : res.stages) {
            RPCSevenDayPlan.ViewSevenDayStage vs = new RPCSevenDayPlan.ViewSevenDayStage();
            vs.idx = sv.idx;
            vs.score = sv.threshold;
            vs.stage = sv.idx;
            vs.vipLevel = sv.vipLevel;
            vs.rewardedBase = sv.rewardedBase;
            vs.rewardedVip = sv.rewardedVip;
            vs.baseRewards = sv.baseRewards;
            vs.vipRewards = sv.vipRewards;
            d.stageRewards.add(vs);
        }

        d.challengeChain = toChallengeViews(res);
        boolean anyChallengeRwd = false;
        for (SevenDayChallengeView cv : res.challenges) {
            if (cv.canClaim) {
                anyChallengeRwd = true;
                break;
            }
        }
        d.challengeRwd = anyChallengeRwd;
        return d;
    }

    @RPCMethodAnnotation
    public RPCSevenDayPlan.QueryResponse querySevenDayPlan(RequestContext context, RPCSevenDayPlan.QueryRequest request) {
        UserInfo user = context.getUser();
        long aid = (request != null && request.actId != null) ? request.actId : 0L;
        SevenDayPlanResult res = Batch2GameplayService.instance.querySevenDayPlan(user, aid);
        RPCSevenDayPlan.QueryResponse resp = new RPCSevenDayPlan.QueryResponse();
        resp.conf = buildConf();
        resp.data = toViewData(res);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCSevenDayPlan.RewardResponse sevenDayPlanReward(RequestContext context, RPCSevenDayPlan.RewardRequest request) {
        UserInfo user = context.getUser();
        int type = (request != null) ? request.type : 0;
        List<Integer> param = (request != null) ? request.param : null;
        SevenDayPlanResult res = Batch2GameplayService.instance.claimSevenDayReward(user, 0L, type, param);
        RPCSevenDayPlan.RewardResponse resp = new RPCSevenDayPlan.RewardResponse();
        resp.score = res.score;
        resp.rewards = res.grantedRewards;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCSevenDayPlan.ChallengeMarchResponse sevenDayPlanChallengeMarch(RequestContext context, RPCSevenDayPlan.ChallengeMarchRequest request) {
        UserInfo user = context.getUser();
        int lv = (request != null) ? request.challengeLevel : 0;
        SevenDayPlanResult res = Batch2GameplayService.instance.challengeSevenDayBoss(user, 0L, lv);
        RPCSevenDayPlan.ChallengeMarchResponse resp = new RPCSevenDayPlan.ChallengeMarchResponse();
        resp.toX = res.marchToX;
        resp.toY = res.marchToY;
        resp.killed = res.marchKilled;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCSevenDayPlan.ChallengeViewResponse sevenDayPlanChallengeView(RequestContext context, RPCSevenDayPlan.ChallengeViewRequest request) {
        UserInfo user = context.getUser();
        SevenDayPlanResult res = Batch2GameplayService.instance.querySevenDayPlan(user, 0L);
        RPCSevenDayPlan.ChallengeViewResponse resp = new RPCSevenDayPlan.ChallengeViewResponse();
        resp.challengeChain = toChallengeViews(res);
        resp.skinHeroId = SEVEN_DAY_HERO_ID;
        resp.heroId = SEVEN_DAY_HERO_ID;
        return resp;
    }
}
