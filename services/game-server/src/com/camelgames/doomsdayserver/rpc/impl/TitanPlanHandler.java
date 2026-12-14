package com.camelgames.doomsdayserver.rpc.impl;

import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.gameplay13885.Gameplay13885Service;
import com.camelgames.doomsdayserver.gameplay13885.Gameplay13885Service.TitanPlanResult;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCTitanPlan;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;

/**
 * AOZ 1.3.885 TitanPlan (泰坦养成计划) RPC Handler.
 * Official action IDs: 730210, 730211, 730212, 730213.
 */
@RPCAnnotation
public class TitanPlanHandler {

    private RPCTitanPlan.ViewTitanPlanData toViewData(TitanPlanResult res) {
        RPCTitanPlan.ViewTitanPlanData v = new RPCTitanPlan.ViewTitanPlanData();
        v.bought = res.bought;
        v.selectGid = res.selectGid;
        v.lockGid = res.lockGid;
        v.freeClaimed = res.freeClaimed;
        v.refunded = res.refunded;
        v.freeRewards = res.freeChestRewards;
        v.claimedDaysMask = res.claimedDaysMask;
        return v;
    }

    @RPCMethodAnnotation
    public RPCTitanPlan.QueryResponse queryTitanPlan(RequestContext context, RPCTitanPlan.QueryRequest request) {
        UserInfo user = context.getUser();
        TitanPlanResult res = Gameplay13885Service.instance.queryTitanPlan(user, request.actId);
        RPCTitanPlan.QueryResponse resp = new RPCTitanPlan.QueryResponse();
        resp.data = toViewData(res);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCTitanPlan.SelectResponse selectTitanPlan(RequestContext context, RPCTitanPlan.SelectRequest request) {
        UserInfo user = context.getUser();
        TitanPlanResult res = Gameplay13885Service.instance.selectTitanPlan(user, 0L, request.packGid);
        RPCTitanPlan.SelectResponse resp = new RPCTitanPlan.SelectResponse();
        resp.data = toViewData(res);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCTitanPlan.TakeRewardResponse takeTitanPlanReward(RequestContext context, RPCTitanPlan.TakeRewardRequest request) {
        UserInfo user = context.getUser();
        TitanPlanResult res = Gameplay13885Service.instance.takeTitanPlanReward(user, 0L, request.claimAll != 0, request.day);
        RPCTitanPlan.TakeRewardResponse resp = new RPCTitanPlan.TakeRewardResponse();
        resp.rewards = res.grantedRewards;
        resp.data = toViewData(res);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCTitanPlan.TakeOneTimeResponse takeTitanPlanOneTimeReward(RequestContext context, RPCTitanPlan.TakeOneTimeRequest request) {
        UserInfo user = context.getUser();
        TitanPlanResult res = Gameplay13885Service.instance.takeTitanPlanOneTimeReward(user, 0L);
        RPCTitanPlan.TakeOneTimeResponse resp = new RPCTitanPlan.TakeOneTimeResponse();
        resp.rewards = res.grantedRewards;
        resp.data = toViewData(res);
        return resp;
    }
}
