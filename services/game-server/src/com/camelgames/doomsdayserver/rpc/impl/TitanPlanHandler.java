package com.camelgames.doomsdayserver.rpc.impl;

import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.GlobalType;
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
        v.currentDay = Math.max(1, res.unlockedDays);
        v.bought = Boolean.valueOf(res.bought != 0);
        v.selectGid = res.selectGid > 0 ? res.selectGid : 101;
        v.lockGid = res.lockGid;
        v.freeClaimed = Boolean.valueOf(res.freeClaimed != 0);
        v.refunded = Boolean.valueOf(res.refunded != 0);
        v.freeRewards = res.freeChestRewards;
        v.claimedDaysMask = res.claimedDaysMask;

        java.util.List<RPCTitanPlan.ViewTitanPlanPack> packs = new java.util.ArrayList<RPCTitanPlan.ViewTitanPlanPack>();
        java.util.List<RPCTitanPlan.ViewTitanPlanCandidateDays> candList = new java.util.ArrayList<RPCTitanPlan.ViewTitanPlanCandidateDays>();
        int[] packGids = new int[] { 101, 102, 103 };
        int[] showItems = new int[] { 67240274, 67240272, 67240142 };
        int[] showReturns = new int[] { 2000, 2500, 3000 };
        String[] prices = new String[] { "$4.99", "$9.99", "$19.99" };
        // Real verified items from conf/item.xml: {gid, level, baseCount}
        int freeMojoGid = GlobalType.freeMojo.id();
        int[][][] packDailyPools = new int[][][] {
            {
                { freeMojoGid, 0, 100 }, { 67240022, 1, 4 }, { 67240110, 1, 5 }, { 67240036, 1, 4 },
                { 67240179, 1, 1 },   { 67240092, 1, 5 }, { 67240177, 1, 3 }, { 67240064, 1, 4 },
                { 67240142, 1, 2 },   { 67240274, 1, 5 }
            },
            {
                { freeMojoGid, 0, 150 }, { 67240078, 1, 4 }, { 67240092, 2, 3 }, { 67240022, 2, 2 },
                { 67240179, 1, 2 },   { 67240110, 2, 3 }, { 67240177, 2, 2 }, { 67240064, 1, 6 },
                { 67240142, 2, 2 },   { 67240272, 2, 3 }
            },
            {
                { freeMojoGid, 0, 220 }, { 67240022, 2, 3 }, { 67240098, 2, 4 }, { 67240078, 2, 2 },
                { 67240179, 1, 3 },   { 67240233, 1, 1 }, { 67240177, 2, 3 }, { 67240036, 1, 8 },
                { 67240274, 1, 4 },   { 67240142, 2, 4 }
            }
        };
        for (int idx = 0; idx < packGids.length; idx++) {
            int pg = packGids[idx];
            RPCTitanPlan.ViewTitanPlanPack pk = new RPCTitanPlan.ViewTitanPlanPack();
            pk.gid = pg;
            pk.cg = pg;
            pk.showReturn = showReturns[idx];
            pk.showItem = showItems[idx];
            pk.icon = "icon_entrance_TitanPlan";
            pk.price = prices[idx];
            packs.add(pk);

            RPCTitanPlan.ViewTitanPlanCandidateDays cd = new RPCTitanPlan.ViewTitanPlanCandidateDays();
            cd.cg = pg;
            cd.days = new java.util.ArrayList<RPCTitanPlan.ViewTitanPlanDailyReward>();
            int[][] pool = packDailyPools[idx];
            for (int d = 1; d <= 30; d++) {
                RPCTitanPlan.ViewTitanPlanDailyReward dr = new RPCTitanPlan.ViewTitanPlanDailyReward();
                dr.day = d;
                dr.unlocked = Boolean.valueOf(d <= v.currentDay);
                dr.claimed = Boolean.valueOf(((res.claimedDaysMask >> (d - 1)) & 1) != 0);
                dr.rewards = new java.util.ArrayList<com.camelgames.doomsdayserver.bean.Reward>();
                int[] pick = pool[(d - 1) % pool.length];
                int tierMult = 1 + ((d - 1) / 10);
                int cnt = (pick[0] == freeMojoGid) ? (pick[2] + (d - 1) * 10) : (pick[2] * tierMult);
                dr.rewards.add(new com.camelgames.doomsdayserver.bean.Reward(pick[0], pick[1], cnt));
                if (d % 5 == 0) {
                    dr.rewards.add(new com.camelgames.doomsdayserver.bean.Reward(showItems[idx], 1, 2 + (d / 5)));
                }
                cd.days.add(dr);
            }
            candList.add(cd);
        }
        v.packs = packs;
        v.days = candList;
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
