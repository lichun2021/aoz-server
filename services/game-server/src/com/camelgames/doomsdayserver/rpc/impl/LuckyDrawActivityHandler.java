package com.camelgames.doomsdayserver.rpc.impl;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityLuckyDrawSelectStat;
import com.camelgames.doomsdayserver.bean.activity.common.LuckyDrawActivityConf;
import com.camelgames.doomsdayserver.bean.activity.cycle.ActivityRankRewardConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserLuckyDrawActivity;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetCommonRankInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCQueryLuckyDrawActivity;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSelectLuckyDrawActivitySpecial;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCTakeLuckyDrawActivity;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCTakeLuckyDrawActivityAuto;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.LuckyDrawActivityService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.SystemConfigService;
import com.camelgames.doomsdayserver.service.ValveManager;
import com.camelgames.doomsdayserver.service.activity.common.LuckyDrawActivityManager;
import com.camelgames.rpc.RPCErrorType;
import com.google.common.collect.Lists;

@RPCAnnotation
public class LuckyDrawActivityHandler {

    @RPCMethodAnnotation
    public RPCQueryLuckyDrawActivity.Response queryLuckyDraw(RequestContext context, RPCQueryLuckyDrawActivity.Request request) {
        LuckyDrawActivityConf conf = LuckyDrawActivityManager.instance.getCurrentViewValidActivity();
        Assertion.isTrue(conf != null, RPCErrorType.ErrorActivityNoExists, "can not find lucky draw activity!");
        UserInfo user = context.getUser();
        int cityLevel = CityService.instance.getCityLevel(user.getId());
        Assertion.isTrue(cityLevel >= conf.getOpenCityLevel(), RPCErrorType.ErrorCityLevelLimit, "city level error! required %d , current %d",
                conf.getOpenCityLevel(), cityLevel);

        UserLuckyDrawActivity userLuckyDraw = LuckyDrawActivityService.instance.findUserDrawInfo(user.getId(), conf.getId());
        if (userLuckyDraw == null) {
            userLuckyDraw = LuckyDrawActivityService.instance.createAndInit(user.getId(), conf);
        }

        RPCQueryLuckyDrawActivity.Response response = new RPCQueryLuckyDrawActivity.Response();
        response.drawItems = LuckyDrawActivityService.instance.getDrawItemsView(userLuckyDraw);
        response.cost = conf.getCost(userLuckyDraw.getCurrentStep());
        response.hasSpecial = userLuckyDraw.hasSpecialItem();
        response.probShow = conf.getProbShow(context.getUser().getLanguage());
        response.specialRewards = LuckyDrawActivityService.instance.getSpecialRewards(userLuckyDraw, conf);
        response.needSpecialCount = LuckyDrawActivityService.instance.getSpecialNeedCount(userLuckyDraw, conf);
        response.needSpecialCountConf = conf.getSpecial2NeedCount();
        response.helpText = conf.getHelpText(user.getLanguage());
        response.connectEventId = conf.getConnectEventId();
        for (ActivityRankRewardConf rankRewardConf : conf.getRankConfList()) {
            response.rankRewards.add(rankRewardConf.toMessage());
        }

        if (!conf.isValid()) {
            response.finish = true;
            RPCGetCommonRankInfo.Response rankResponse = RankBoardHandler.getLuckyDrawActivityRank(user, conf.getId());
            response.ranks = rankResponse.ranks;
            response.selfRank = rankResponse.selfRank;
        }

        response.viewShowRatioList = ValveManager.instance.isShowActItemRate(user.getLanguage()) ? conf.getShowRationList() : Lists.newArrayList();
        return response;
    }


    @RPCMethodAnnotation
    public RPCSelectLuckyDrawActivitySpecial.Response selectLuckyDrawSpecial(RequestContext context, RPCSelectLuckyDrawActivitySpecial.Request request) {
        LuckyDrawActivityConf conf = LuckyDrawActivityManager.instance.getCurrentActivity();
        Assertion.isTrue(conf != null, RPCErrorType.ErrorActivityNoExists, "can not find lucky draw activity!");
        UserInfo user = context.getUser();
        UserLuckyDrawActivity userLuckyDraw = LuckyDrawActivityService.instance.findUserDrawInfo(user.getId(), conf.getId());
        Assertion.isTrue(userLuckyDraw != null, RPCErrorType.ErrorDataError, "can not find user lucky draw record!userid=%d", user.getId());
        if (!userLuckyDraw.hasSpecialItem()) {
            int poolId = request.poolId;
            int pos = request.index;
            Reward specialReward = conf.getSpecialRewardList(poolId).get(pos);
            int countLimit = LuckyDrawActivityService.instance.getSpecialItemLimit(userLuckyDraw, conf, specialReward.getId(), poolId);
            Assertion.isTrue(countLimit == -1 || countLimit > 0, RPCErrorType.ErrorNoMoreSource,
                    "no more special item! gid=%d, need=%d, limit=%d", specialReward.getId(), specialReward.getCount(), countLimit);
            userLuckyDraw.setSpecialItem(specialReward);
            userLuckyDraw.setSpecialPoolId(poolId);
            LuckyDrawActivityService.instance.update(userLuckyDraw);
            ActivityLuckyDrawSelectStat stat = LuckyDrawActivityService.instance.findSelectStat(conf.getId(), pos, specialReward.getId(), poolId);
            stat.setCount(stat.getCount() + 1);
            LuckyDrawActivityService.instance.update(stat);
        }
        RPCSelectLuckyDrawActivitySpecial.Response response = new RPCSelectLuckyDrawActivitySpecial.Response();
        response.drawItems = LuckyDrawActivityService.instance.getDrawItemsView(userLuckyDraw);
        response.cost = conf.getCost(userLuckyDraw.getCurrentStep());
        return response;
    }

    @RPCMethodAnnotation
    public RPCTakeLuckyDrawActivity.Response takeLuckyDraw(RequestContext context, RPCTakeLuckyDrawActivity.Request request) {
        LuckyDrawActivityConf conf = LuckyDrawActivityManager.instance.getCurrentActivity();
        Assertion.isTrue(conf != null, RPCErrorType.ErrorActivityNoExists, "can not find lucky draw activity!");

        UserInfo user = context.getUser();
        UserLuckyDrawActivity userLuckyDraw = LuckyDrawActivityService.instance.findUserDrawInfo(user.getId(), conf.getId());
        Assertion.isTrue(userLuckyDraw != null, RPCErrorType.ErrorDataError, "can not find user lucky draw record!userid=%d", user.getId());
        Assertion.isTrue(userLuckyDraw.hasSpecialItem(), RPCErrorType.ErrorActivityGotReward, "user has not select special item!userid=%d", user.getId());

        RPCTakeLuckyDrawActivity.Response response = new RPCTakeLuckyDrawActivity.Response();
        Reward cost = conf.getCost(userLuckyDraw.getCurrentStep());
        if (userLuckyDraw.getCurrentStep() == request.step) { //主要是校验是否是消息多发，避免客户端失误导致玩家连续抽奖
            RewardService.getInstance().pay(user, cost);
            userLuckyDraw.setTotalItemCount(userLuckyDraw.getTotalItemCount() + cost.getCount());
            response.rewardItem = LuckyDrawActivityService.instance.takeLuckyDraw(user, conf, userLuckyDraw);
        }
        response.drawItems = LuckyDrawActivityService.instance.getDrawItemsView(userLuckyDraw);
        response.cost = conf.getCost(userLuckyDraw.getCurrentStep());
        response.hasSpecial = userLuckyDraw.hasSpecialItem();
        response.specialRewards = LuckyDrawActivityService.instance.getSpecialRewards(userLuckyDraw, conf);
        response.needSpecialCount = LuckyDrawActivityService.instance.getSpecialNeedCount(userLuckyDraw, conf);
        return response;
    }

    @RPCMethodAnnotation
    public RPCTakeLuckyDrawActivityAuto.Response takeLuckyDrawAuto(RequestContext context, RPCTakeLuckyDrawActivityAuto.Request request) {
        LuckyDrawActivityConf conf = LuckyDrawActivityManager.instance.getCurrentActivity();
        Assertion.isTrue(conf != null, RPCErrorType.ErrorActivityNoExists, "can not find lucky draw activity!");

        UserInfo user = context.getUser();
        UserLuckyDrawActivity userLuckyDraw = LuckyDrawActivityService.instance.findUserDrawInfo(user.getId(), conf.getId());
        Assertion.isTrue(userLuckyDraw != null, RPCErrorType.ErrorDataError, "can not find user lucky draw record!userid=%d", user.getId());
        Assertion.isTrue(userLuckyDraw.hasSpecialItem(), RPCErrorType.ErrorActivityGotReward, "user has not select special item!userid=%d", user.getId());

        RPCTakeLuckyDrawActivityAuto.Response response = new RPCTakeLuckyDrawActivityAuto.Response();
        response.rewardItems = LuckyDrawActivityService.instance.takeLuckyDrawAuto(user, conf, userLuckyDraw);
        response.drawItems = LuckyDrawActivityService.instance.getDrawItemsView(userLuckyDraw);
        response.cost = conf.getCost(userLuckyDraw.getCurrentStep());
        response.hasSpecial = userLuckyDraw.hasSpecialItem();
        response.specialRewards = LuckyDrawActivityService.instance.getSpecialRewards(userLuckyDraw, conf);
        response.needSpecialCount = LuckyDrawActivityService.instance.getSpecialNeedCount(userLuckyDraw, conf);
        return response;
    }

}
