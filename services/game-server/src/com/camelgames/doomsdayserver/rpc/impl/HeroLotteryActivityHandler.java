package com.camelgames.doomsdayserver.rpc.impl;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.Lottery;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.user.UserHeroLotteryActivity;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.HeroLotteryActivityConf;
import com.camelgames.doomsdayserver.gameplay13885.Batch2GameplayService;
import com.camelgames.doomsdayserver.gameplay13885.Stage2GameplayService;
import com.camelgames.doomsdayserver.gameplay13885.Stage2GameplayService.AdjutantLotteryResult;
import com.camelgames.doomsdayserver.gameplay13885.Stage2GameplayService.AdjutantStageView;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCHeroLotteryDrawReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCHeroLotteryInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCHeroLotteryTurnTable;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewHeroLotteryItem;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewStageReward;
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

    private static final int FALLBACK_HERO_GID = 218103850; // Selina (aligned with ALTheme = 2)

    private static final int[][] FALLBACK_WHEEL = new int[][] {
        {1, 67698804, 0, 5}, {2, 67240179, 0, 2}, {3, 67240177, 2, 2}, {4, 67240022, 1, 2},
        {5, 67698711, 0, 3}, {6, 67240036, 1, 2}, {7, 67240078, 1, 2}, {8, 67240142, 1, 2},
        {9, 67240179, 0, 1}, {10, 67240177, 1, 3}, {11, 67240022, 1, 5}, {12, 67698804, 0, 10}
    };

    private List<ViewHeroLotteryItem> buildFallbackWheelItems() {
        List<ViewHeroLotteryItem> list = Lists.newArrayList();
        for (int[] w : FALLBACK_WHEEL) {
            ViewHeroLotteryItem item = new ViewHeroLotteryItem();
            item.id = w[0];
            item.place = w[0];
            // quality = 0 tells client herolotteryitem.txt to call itemTable:SetData(gid, count, level)
            // rendering the real item/shard icon, frame, count, and long-press tooltip instead of icon_unknow
            item.quality = 0;
            item.icon = "";
            item.reward = new Reward(w[1], w[2], w[3]);
            list.add(item);
        }
        return list;
    }

    private List<ViewStageReward> buildFallbackStageRewards(AdjutantLotteryResult res) {
        List<ViewStageReward> list = Lists.newArrayList();
        for (AdjutantStageView sv : res.stages) {
            ViewStageReward sr = new ViewStageReward();
            sr.stageId = sv.threshold;
            sr.point = sv.threshold;
            sr.state = sv.claimed ? 2 : (sv.canClaim ? 1 : 0);
            sr.rewards = sv.rewards;
            sr.unlock = 1;
            list.add(sr);
        }
        return list;
    }

    private int computeFallbackCurrentStage(AdjutantLotteryResult res) {
        int lastThreshold = 60;
        for (AdjutantStageView sv : res.stages) {
            lastThreshold = sv.threshold;
            if (res.drawCount < sv.threshold) {
                return sv.threshold;
            }
        }
        return lastThreshold;
    }

    private List<RPCHeroLotteryInfo.ViewHeroLotteryRankReward> buildFallbackRankRewards() {
        List<RPCHeroLotteryInfo.ViewHeroLotteryRankReward> list = Lists.newArrayList();
        int[][] tiers = new int[][] { {1, 1, 300, 5}, {2, 3, 200, 3}, {4, 10, 120, 2}, {11, 50, 60, 1} };
        for (int[] t : tiers) {
            RPCHeroLotteryInfo.ViewHeroLotteryRankReward rr = new RPCHeroLotteryInfo.ViewHeroLotteryRankReward();
            rr.startIndex = t[0];
            rr.endIndex = t[1];
            rr.rewards = Lists.newArrayList(
                    new Reward(GlobalType.freeMojo, t[2]),
                    new Reward(Batch2GameplayService.ITEM_SENIOR_RECRUIT, 0, t[3]));
            list.add(rr);
        }
        return list;
    }

    @RPCMethodAnnotation
    public RPCHeroLotteryInfo.Response queryInfo(RequestContext context, RPCHeroLotteryInfo.Request request) {
        UserInfo user = context.getUser();
        HeroLotteryActivityConf activityConf = HeroLotteryActivityManager.instance.getCurrentConf();
        if (activityConf == null) {
            AdjutantLotteryResult res = Stage2GameplayService.instance.queryAdjutantLottery(user, 0L);
            RPCHeroLotteryInfo.Response fallback = new RPCHeroLotteryInfo.Response();
            fallback.coinCount = res.coinCount;
            fallback.freeCoinCount = res.freeCoinCount;
            fallback.count = res.drawCount;
            fallback.heroGid = FALLBACK_HERO_GID;
            fallback.viewRewards = buildFallbackWheelItems();
            fallback.stageRewards = buildFallbackStageRewards(res);
            fallback.currentStage = computeFallbackCurrentStage(res);
            fallback.tip = res.redCount > 0;
            fallback.rankRewards = buildFallbackRankRewards();
            fallback.rankMinCount = 10;
            fallback.rankLimit = 100;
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
        response.rankRewards = buildFallbackRankRewards();
        response.rankMinCount = 10;
        response.rankLimit = 100;
        return response;
    } 

    @RPCMethodAnnotation
    public RPCHeroLotteryTurnTable.Response turnTable(RequestContext context, RPCHeroLotteryTurnTable.Request request) {
        UserInfo user = context.getUser();
        HeroLotteryActivityConf activityConf = HeroLotteryActivityManager.instance.getCurrentConf();
        int num = (request != null) ? request.num : 1;
        if (activityConf == null) {
            Assertion.isTrue(num >= Lottery.NUM_1.id() && num <= Lottery.NUM_10.id(), RPCErrorType.ErrorDataError,
                    "user %d hero lottery num %d error.", user.getId(), num);
            AdjutantLotteryResult res = Stage2GameplayService.instance.drawAdjutantLottery(user, 0L, num);
            Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);
            List<ViewHeroLotteryItem> wheel = buildFallbackWheelItems();
            List<ViewHeroLotteryItem> hits = Lists.newArrayList();
            for (int i = 0; i < num; i++) {
                hits.add(wheel.get((res.drawCount + i) % wheel.size()));
            }
            RPCHeroLotteryTurnTable.Response fallback = new RPCHeroLotteryTurnTable.Response();
            fallback.viewRewards = hits;
            fallback.rewards = res.grantedRewards;
            fallback.coinCount = res.coinCount;
            fallback.freeCoinCount = res.freeCoinCount;
            fallback.count = res.drawCount;
            fallback.stageRewards = buildFallbackStageRewards(res);
            fallback.currentStage = computeFallbackCurrentStage(res);
            fallback.tip = res.redCount > 0;
            return fallback;
        }
        // 当抽奖次数大于剩余免费次数时，不使用免费的次数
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
        int stage = (request != null) ? request.stage : 0;
        if (activityConf == null) {
            AdjutantLotteryResult res = Stage2GameplayService.instance.claimAdjutantStageReward(user, 0L, stage);
            Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);
            RPCHeroLotteryDrawReward.Response fallback = new RPCHeroLotteryDrawReward.Response();
            fallback.stageRewards = buildFallbackStageRewards(res);
            fallback.rewards = Lists.newArrayList(res.grantedRewards);
            fallback.currentStage = computeFallbackCurrentStage(res);
            fallback.tip = res.redCount > 0;
            return fallback;
        }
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
