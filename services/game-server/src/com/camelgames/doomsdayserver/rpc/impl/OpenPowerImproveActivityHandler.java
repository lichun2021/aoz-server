package com.camelgames.doomsdayserver.rpc.impl;

import java.util.List;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserPowerImproveActInfo;
import com.camelgames.doomsdayserver.bean.UserPowerImproveActRank;
import com.camelgames.doomsdayserver.bean.activity.common.OpenPowerImproveConf;
import com.camelgames.doomsdayserver.bean.activity.common.OpenPowerImproveConf.OpenPowerImproveTask;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCOpenPowerImproveGetReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCOpenPowerImproveQuery;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCOpenPowerImproveRankReward;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.OpenPowerImproveActivityService;
import com.camelgames.doomsdayserver.service.activity.common.OpenPowerImproveActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.OpenPowerImproveRanking;
import com.camelgames.doomsdayserver.service.rank.RankUnit;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;

@RPCAnnotation
public class OpenPowerImproveActivityHandler {
    @RPCMethodAnnotation
    public RPCOpenPowerImproveQuery.Response query(RequestContext context, RPCOpenPowerImproveQuery.Request request) {
        long activityId = request.activityId;
        UserInfo user = context.getUser();
        
        RPCOpenPowerImproveQuery.Response resp = new RPCOpenPowerImproveQuery.Response();
        OpenPowerImproveConf conf = OpenPowerImproveActivityManager.instance.getActivityConf(activityId);
        Assertion.notNull(conf, RPCErrorType.ErrorDataError, "OpenPowerImproveConf is null id %d", activityId);
        UserPowerImproveActInfo info = OpenPowerImproveActivityService.instance.findActInfoByActId(activityId);
        Assertion.notNull(info, RPCErrorType.ErrorDataError, "UserPowerImproveActInfo is null id %d", activityId);
        UserPowerImproveActRank userRank = OpenPowerImproveActivityService.instance.findInfo(user.getId(), activityId);
        if (userRank == null) {
            userRank = OpenPowerImproveActivityService.instance.createActRank(conf, user.getId());
        }
        int now = Time.nowInt();
        Assertion.isTrue(now >= info.getStartTime() && now <= info.getEndViewTime(), RPCErrorType.ErrorActivityNoExists,
                "OpenPowerImproveActivity %d now %d start %d endView %d", activityId, now, info.getStartTime(),
                info.getEndViewTime());
        resp.state = now < info.getEndTime() ? 1 : 2;
        resp.maxRank = conf.getRankLimit();
        int rankTopN = now < info.getEndTime() ? 3 : 100;
        OpenPowerImproveRanking ranking = OpenPowerImproveActivityManager.instance.getRanking(activityId);
        Assertion.notNull(ranking, RPCErrorType.ErrorDataError, "OpenPowerImproveActivityHandler activity %d ranking is null", activityId);
        List<RankUnit> units = ranking.topN(rankTopN);
        for (RankUnit unit : units) {
            if (unit.getScore() == 0) {
                break;
            }
            resp.ranks.add(OpenPowerImproveActivityManager.instance.createRankView(unit));
        }
        RankUnit unit = ranking.findById(user.getId());
        if (unit.getScore() > 0) {
            resp.selfRank = OpenPowerImproveActivityManager.instance.createRankView(unit);
        }
        
        resp.type = conf.getTaskType().id();
        resp.tasks = OpenPowerImproveActivityService.instance.toView(conf, userRank);
        resp.score = userRank.getScore();
        if (conf.getTaskType().id() != OpenPowerImproveTask.pet.id()) {
            resp.power = userRank.getPower();
        }
        resp.powerToScore = conf.getScoreConf();
        
        return resp;
    }

    @RPCMethodAnnotation
    public void getReward(RequestContext context, RPCOpenPowerImproveGetReward.Request request) {
        long activityId = request.activityId;
        int gid = request.gid;
        long score = request.score;
        UserInfo user = context.getUser();
        UserPowerImproveActRank userRank = OpenPowerImproveActivityService.instance.findInfo(user.getId(), activityId);
        Assertion.notNull(userRank, RPCErrorType.ErrorDataError, "UserPowerImproveActRank is null activity %d user %d", activityId, user.getId());
        OpenPowerImproveConf conf = OpenPowerImproveActivityManager.instance.getActivityConf(activityId);
        Assertion.notNull(conf, RPCErrorType.ErrorDataError, "OpenPowerImproveConf is null id %d", activityId);
        UserPowerImproveActInfo info = OpenPowerImproveActivityService.instance.findActInfoByActId(activityId);
        Assertion.notNull(info, RPCErrorType.ErrorDataError, "UserPowerImproveActInfo is null id %d", activityId);
        int now = Time.nowInt();
        Assertion.isTrue(now >= info.getStartTime() && now <= info.getEndTime(), RPCErrorType.ErrorActivityNoExists,
                "OpenPowerImproveActivity {} now {} start {} end {}", activityId, now, info.getStartTime(),
                info.getEndTime());
        Assertion.notNull(OpenPowerImproveTask.get(gid), RPCErrorType.ErrorDataError, "OpenPowerImproveActivityHandler getReward gid error %d", gid);
        OpenPowerImproveActivityService.instance.getReward(activityId, user, OpenPowerImproveTask.get(gid), score);
    }

    @RPCMethodAnnotation
    public RPCOpenPowerImproveRankReward.Response rankReward(RequestContext context,
            RPCOpenPowerImproveRankReward.Request request) {
        RPCOpenPowerImproveRankReward.Response resp = new RPCOpenPowerImproveRankReward.Response();
        long activityId = request.activityId;
        OpenPowerImproveConf conf = OpenPowerImproveActivityManager.instance.getActivityConf(activityId);
        Assertion.notNull(conf, RPCErrorType.ErrorDataError, "OpenPowerImproveConf is null id %d", activityId);
        resp.rewards = conf.getRankConfs();
        return resp;
    }
}
