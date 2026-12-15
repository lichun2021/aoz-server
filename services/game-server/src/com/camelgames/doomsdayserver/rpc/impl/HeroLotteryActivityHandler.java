package com.camelgames.doomsdayserver.rpc.impl;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.Lottery;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.user.UserHeroLotteryActivity;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.HeroLotteryActivityConf;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCHeroLotteryDrawReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCHeroLotteryInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCHeroLotteryTurnTable;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewHeroLotteryItem;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.ActivityTipService;
import com.camelgames.doomsdayserver.service.HeroLotteryActivityService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.activity.common.HeroLotteryActivityManager;
import com.camelgames.rpc.RPCErrorType;
import com.google.common.collect.Lists;

import java.util.List;
import java.util.stream.Collectors;

@RPCAnnotation
public class HeroLotteryActivityHandler {

    @RPCMethodAnnotation
    public RPCHeroLotteryInfo.Response queryInfo(RequestContext context, RPCHeroLotteryInfo.Request request) {
        UserInfo user = context.getUser();
        HeroLotteryActivityConf activityConf = HeroLotteryActivityManager.instance.getCurrentConf();
        if (activityConf == null) {
            RPCHeroLotteryInfo.Response fallback = new RPCHeroLotteryInfo.Response();
            fallback.coinCount = 5;
            fallback.freeCoinCount = 1;
            fallback.count = 0;
            fallback.heroGid = 218103843;
            fallback.viewRewards = Lists.newArrayList();
            int[][] wheel = new int[][] {
                {1, 67698789, 0, 5}, {2, 67240179, 0, 2}, {3, 67240177, 2, 2}, {4, 67240022, 1, 2},
                {5, 67698789, 0, 2}, {6, 67240036, 1, 2}, {7, 67240078, 1, 2}, {8, 67239980, 0, 1},
                {9, 67240179, 0, 1}, {10, 67240177, 1, 3}, {11, 67240022, 0, 5}, {12, 67698789, 0, 10}
            };
            for (int[] w : wheel) {
                ViewHeroLotteryItem item = new ViewHeroLotteryItem();
                item.id = w[0];
                item.place = w[0];
                item.quality = 0;
                item.icon = "";
                item.reward = new Reward(w[1], w[2], w[3]);
                fallback.viewRewards.add(item);
            }
            fallback.stageRewards = Lists.newArrayList();
            fallback.currentStage = 0;
            fallback.tip = false;
            return fallback;
        }
        UserHeroLotteryActivity userLottery = HeroLotteryActivityService.instance.getOrCreateUserHeroLotteryActivity(user.getId(), activityConf.id());
        CommonResponse.getUpdate(user.getId()).heroLotteryCoin = HeroLotteryActivityService.instance.getCoinCount(user);
        RPCHeroLotteryInfo.Response response = new RPCHeroLotteryInfo.Response();
        response.coinCount = userLottery.getCoin();
        response.freeCoinCount = userLottery.getFreeCoin();
        response.count = userLottery.getCount();
        response.heroGid = activityConf.getHeroGid();
        response.viewRewards = activityConf.getItemConfs().stream().map(HeroLotteryActivityConf.ItemConf::toView).collect(Collectors.toList());
        response.stageRewards = HeroLotteryActivityService.instance.stageRewards(userLottery, activityConf);
        response.currentStage = HeroLotteryActivityService.instance.currentStage(userLottery,activityConf);
        response.tip = HeroLotteryActivityService.instance.tips(user);
        return response;
    } 

    @RPCMethodAnnotation
    public RPCHeroLotteryTurnTable.Response turnTable(RequestContext context, RPCHeroLotteryTurnTable.Request request) {
        UserInfo user = context.getUser();
        HeroLotteryActivityConf activityConf = HeroLotteryActivityManager.instance.getCurrentConf();
        Assertion.notNull(activityConf, RPCErrorType.ErrorActivityEnded, "user %d HeroLotteryActivity is end.", user.getId());
        // 当抽奖次数大于剩余免费次数时，不使用免费的次数
        int num = request.num;
        Assertion.isTrue(num >= Lottery.NUM_1.id() && num <= Lottery.NUM_10.id(), RPCErrorType.ErrorDataError, "user %d activity id %d hero lottery num %d error.", user.getId(), activityConf.id(), num);
        UserHeroLotteryActivity userLottery = HeroLotteryActivityService.instance.getOrCreateUserHeroLotteryActivity(user.getId(), activityConf.id());
        if (num > userLottery.getFreeCoin()) {
            // Assertion.isTrue(num <= userLottery.getCoin(), RPCErrorType.ErrorDataError, "user %d activity id %d hero lottery coin %d not enough error.", user.getId(), activityConf.id(), num);
            // userLottery.setCoin(userLottery.getCoin() - num);
            RewardService.getInstance().pay(user, new Reward(GlobalType.itemHeroLotteryCoin.id(), num));
        } else {
            Assertion.isTrue(num <= userLottery.getFreeCoin(), RPCErrorType.ErrorDataError, "user %d activity id %d hero lottery free coin %d not enough error.", user.getId(), activityConf.id(), num);
            userLottery.setFreeCoin(userLottery.getFreeCoin() - num);
        }
        userLottery.setCount(userLottery.getCount() + num);
        HeroLotteryActivityService.instance.update(userLottery);
        List<ViewHeroLotteryItem> viewRewards = HeroLotteryActivityService.instance.lottery(activityConf, num, userLottery);
        List<Reward> rewards = viewRewards.stream().map(v -> v.reward).collect(Collectors.toList());
        RewardService.getInstance().giveRewards(user, rewards);
        CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
        CommonResponse.getUpdate(user.getId()).heroLotteryCoin = HeroLotteryActivityService.instance.getCoinCount(user);
        RPCHeroLotteryTurnTable.Response response = new RPCHeroLotteryTurnTable.Response();
        response.viewRewards = viewRewards;
        response.rewards = rewards;
        response.coinCount = userLottery.getCoin();
        response.freeCoinCount = userLottery.getFreeCoin();
        response.count = userLottery.getCount();
        response.stageRewards = HeroLotteryActivityService.instance.stageRewards(userLottery, activityConf);
        response.currentStage = HeroLotteryActivityService.instance.currentStage(userLottery,activityConf);
        response.tip = HeroLotteryActivityService.instance.tips(user);
        return response;
    }

    @RPCMethodAnnotation
    public RPCHeroLotteryDrawReward.Response drawReward(RequestContext context, RPCHeroLotteryDrawReward.Request request) {
        UserInfo user = context.getUser();
        HeroLotteryActivityConf activityConf = HeroLotteryActivityManager.instance.getCurrentConf();
        Assertion.notNull(activityConf, RPCErrorType.ErrorActivityEnded, "user %d HeroLotteryActivity is end.", user.getId());
        int stage = request.stage;
        Assertion.isTrue(activityConf.getBox().containsKey(stage), RPCErrorType.ErrorDataError, "user %d activity id %d stage id %d error.", user.getId(), activityConf.id(), stage);
        UserHeroLotteryActivity userLottery = HeroLotteryActivityService.instance.getOrCreateUserHeroLotteryActivity(user.getId(), activityConf.id());
        Assertion.isTrue(userLottery.getCount() >= stage, RPCErrorType.ErrorDataError, "user %d activity id %d stage id %d error, user count=%d.", user.getId(), activityConf.id(), stage, userLottery.getCount());
        Assertion.isTrue(!userLottery.getStages().contains(stage), RPCErrorType.ErrorDataError, "user %d activity id %d already take stage id %d reward.", user.getId(), activityConf.id(), stage);
        List<Reward> reward = activityConf.getBox().get(stage);
        RewardService.getInstance().giveRewards(user, reward);
        userLottery.addStage(stage);
        HeroLotteryActivityService.instance.update(userLottery);
        CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
        RPCHeroLotteryDrawReward.Response response = new RPCHeroLotteryDrawReward.Response();
        response.stageRewards = HeroLotteryActivityService.instance.stageRewards(userLottery, activityConf);
        response.rewards = Lists.newArrayList(reward);
        response.currentStage = HeroLotteryActivityService.instance.currentStage(userLottery,activityConf);
        response.tip = HeroLotteryActivityService.instance.tips(user);
        return response;
    }

}
