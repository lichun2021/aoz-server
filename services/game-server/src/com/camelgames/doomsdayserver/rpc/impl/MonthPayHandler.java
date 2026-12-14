package com.camelgames.doomsdayserver.rpc.impl;

import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.gameplay13885.Gameplay13885Service;
import com.camelgames.doomsdayserver.gameplay13885.Gameplay13885Service.MonthPayResult;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCMonthPay;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;

/**
 * AOZ 1.3.885 MonthPay (SignInRecharge) RPC Handler.
 * Official action IDs: 930241, 930242, 930243.
 */
@RPCAnnotation
public class MonthPayHandler {

    @RPCMethodAnnotation
    public RPCMonthPay.PanelResponse monthPayPanel(RequestContext context, RPCMonthPay.PanelRequest request) {
        UserInfo user = context.getUser();
        MonthPayResult res = Gameplay13885Service.instance.queryMonthPayPanel(user, request.actId);
        RPCMonthPay.PanelResponse resp = new RPCMonthPay.PanelResponse();
        resp.signDays = res.signDays;
        resp.canSignDay = res.canSignDay;
        resp.processDay = res.processDay;
        resp.rewardIndex = res.rewardIndex;
        resp.leftTime = res.leftTime;
        resp.todayPackBought = res.todayPackBought;
        resp.freeChestClaimed = res.freeChestClaimed;
        resp.lastPackGid = res.lastPackGid;
        resp.dailyRewards = res.dailyRewards;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCMonthPay.SignResponse monthPaySign(RequestContext context, RPCMonthPay.SignRequest request) {
        UserInfo user = context.getUser();
        MonthPayResult res = Gameplay13885Service.instance.doMonthPaySign(user, request.actId);
        RPCMonthPay.SignResponse resp = new RPCMonthPay.SignResponse();
        resp.signDays = res.signDays;
        resp.canSignDay = res.canSignDay;
        resp.processDay = res.processDay;
        resp.rewardIndex = res.rewardIndex;
        resp.leftTime = res.leftTime;
        resp.freeChestClaimed = res.freeChestClaimed;
        resp.rewards = res.grantedRewards;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCMonthPay.FreeChestResponse monthPayFreeChest(RequestContext context, RPCMonthPay.FreeChestRequest request) {
        UserInfo user = context.getUser();
        MonthPayResult res = Gameplay13885Service.instance.doMonthPayFreeChest(user, request.actId);
        RPCMonthPay.FreeChestResponse resp = new RPCMonthPay.FreeChestResponse();
        resp.freeChestClaimed = res.freeChestClaimed;
        resp.rewards = res.grantedRewards;
        return resp;
    }
}
