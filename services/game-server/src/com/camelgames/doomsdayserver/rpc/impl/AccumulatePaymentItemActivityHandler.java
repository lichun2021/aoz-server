package com.camelgames.doomsdayserver.rpc.impl;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.common.AccumulatePaymentItemConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserAccumulatePaymentItemActivity;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCQueryAccumulatePaymentItemActivity;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCTakeAccumulatePaymentItemActivity;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.ActivityTipService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.activity.ActivityService;
import com.camelgames.doomsdayserver.service.activity.common.AccumulatePaymentItemActivityManager;
import com.google.common.collect.Lists;

@RPCAnnotation
public class AccumulatePaymentItemActivityHandler {

    @RPCMethodAnnotation
    public RPCQueryAccumulatePaymentItemActivity.Response queryAccumulatePaymentItem(RequestContext context,
            RPCQueryAccumulatePaymentItemActivity.Request request) {
        AccumulatePaymentItemConf conf = AccumulatePaymentItemActivityManager.instance.getActivity(request.id);
        Assertion.isTrue(conf != null, "can not find accumulate payment item  activity!id=%d", request.id);
        UserInfo user = context.getUser();
        UserAccumulatePaymentItemActivity userAccumulate = ActivityService.instance.getUserActivityByActivityId(UserAccumulatePaymentItemActivity.class,
                user.getId(), conf.getId());
        RPCQueryAccumulatePaymentItemActivity.Response response = new RPCQueryAccumulatePaymentItemActivity.Response();
        response.proportion = conf.getProportion();
        response.totalMojo = (userAccumulate != null) ? userAccumulate.getTotalMojo() : 0;

        response.takeRewardList = Lists.newArrayList();
        response.remainRewardList = Lists.newArrayList();
        response.baseRewardList = Lists.newArrayList();
        for (int i = 0; i < conf.getRewardSize(); ++i) {
            int totalRewardCount = (userAccumulate != null) ? userAccumulate.getTotalReward() : 0;
            int takeRewardCount = (userAccumulate != null) ? userAccumulate.getTakeReward(i) : 0;
            int totalTakeRewardCount = (userAccumulate != null) ? userAccumulate.getTotalTakeReward() : 0;
            Reward baseReward = conf.getBaseReward(i);
            int takeRewardItemCount = Math.min(baseReward.getCount() * takeRewardCount, conf.getMaxRewardItemCount(i));
            response.baseRewardList.add(baseReward);
            response.takeRewardList.add(new Reward(baseReward.getId(), baseReward.getLevel(), takeRewardItemCount));
            response.remainRewardList
                    .add(new Reward(baseReward.getId(), baseReward.getLevel(),
                            conf.getCanTakeRewardItemCount(i, totalRewardCount, totalTakeRewardCount, takeRewardCount)));
        }

        response.maxCountList = conf.getMaxRewardItemCountList();
        response.pageIconList = conf.getPageIconList();
        response.content = conf.getBase().getContent(user.getLanguage());
        return response;
    }

    @RPCMethodAnnotation
    public RPCTakeAccumulatePaymentItemActivity.Response takeAccumulatePaymentItem(RequestContext context,
            RPCTakeAccumulatePaymentItemActivity.Request request) {
        AccumulatePaymentItemConf conf = AccumulatePaymentItemActivityManager.instance.getActivity(request.id);
        Assertion.isTrue(conf != null, "can not find accumulate payment item  activity!id=%d", request.id);

        UserInfo user = context.getUser();
        UserAccumulatePaymentItemActivity userAccumulate = ActivityService.instance.getUserActivityByActivityId(UserAccumulatePaymentItemActivity.class,
                user.getId(), conf.getId());
        int rewardItemCount = 0; //奖励实际道具数
        int rewardCount = 0; //奖励份数
        int index = request.index;
        if (userAccumulate != null) {
            rewardItemCount = conf.getCanTakeRewardItemCount(index, userAccumulate.getTotalReward(), userAccumulate.getTotalTakeReward(),
                    userAccumulate.getTakeReward(index));
            if (rewardItemCount > 0) {
                rewardCount = (rewardItemCount - 1) / conf.getBaseReward(index).getCount() + 1; //有余数 + 1
                userAccumulate.setTakeReward(index, userAccumulate.getTakeReward(index) + rewardCount);
                ActivityService.instance.update(userAccumulate);
            }
        }
        Reward r = new Reward(conf.getBaseReward(index).getId(), conf.getBaseReward(index).getLevel(), rewardItemCount);
        if (rewardItemCount > 0) {
            RewardService.getInstance().giveReward(user, r);
            LoggerService.debug(
                    "take accumulate payment item activity reward!user={}, activity={}, reward count={}, reward item count={}, total reward count={}",
                    user.getId(), conf.getId(), rewardCount, rewardItemCount, userAccumulate.getTotalReward());
        }
        RPCTakeAccumulatePaymentItemActivity.Response response = new RPCTakeAccumulatePaymentItemActivity.Response();
        response.reward = r;
        CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
        return response;
    }


}
