package com.camelgames.doomsdayserver.rpc.impl;

import java.util.List;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.common.BattlePassActivityConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserBattlePassActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserBattlePassBuyScoreLog;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBuyBattlePassScore;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCOpenBattlePassChest;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCOpenBattlePassChestMulti;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCQueryBattlePassActivity;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCTakeBattlePassTierAllReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCTakeBattlePassTierReward;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.ActivityTipService;
import com.camelgames.doomsdayserver.service.BattlePassService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.activity.common.BattlePassActivityManager;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

@RPCAnnotation
public class BattlePassHandler {

    @RPCMethodAnnotation
    public RPCQueryBattlePassActivity.Response queryBattlePassActivity(RequestContext context, RPCQueryBattlePassActivity.Request request) {
        BattlePassActivityConf conf = BattlePassActivityManager.instance.getActivity(request.id);
        Assertion.isTrue(conf != null, RPCErrorType.ErrorActivityNoExists, "can not find battle pass activity!");
        UserInfo user = context.getUser();

        UserBattlePassActivity userBattlePass = BattlePassService.instance.findUserBattlePass(user.getId(), request.id);
        RPCQueryBattlePassActivity.Response response = new RPCQueryBattlePassActivity.Response();

        response.score = userBattlePass.getScore();
        response.battlePass = userBattlePass.isBuyBattlePass();
        response.chestGid = conf.getChestKeyGid();

        response.tasks = BattlePassService.instance.createTaskViews(user, conf);
        response.tierRewards = BattlePassService.instance.createTierRewardViews(userBattlePass, conf);
        response.scorePrice = conf.getScorePrice();
        response.specialShowIcon = conf.getSpecialShowIcon();
        response.boxContentShow = conf.getBoxContentShow();
        response.weights = conf.getWeights();
        response.theme = conf.getTheme();
        response.addQueueDay = conf.getAddQueueDay();
        return response;
    }

    @RPCMethodAnnotation
    public RPCOpenBattlePassChest.Response openBattlePassChest(RequestContext context, RPCOpenBattlePassChest.Request request) {
        BattlePassActivityConf conf = BattlePassActivityManager.instance.getActivity(request.id);
        Assertion.isTrue(conf != null, RPCErrorType.ErrorActivityNoExists, "can not find battle pass activity!");
        UserInfo user = context.getUser();

        RewardService.getInstance().pay(user, conf.getChestKeyGid(), 1, 0);
        Reward r = conf.getChestRewards();
        RewardService.getInstance().giveReward(user, r);
        RPCOpenBattlePassChest.Response response = new RPCOpenBattlePassChest.Response();
        response.rewards = Lists.newArrayList();
        response.rewards.add(r);
        return response;
    }
    
    @RPCMethodAnnotation
    public RPCOpenBattlePassChestMulti.Response openBattlePassChestMulti(RequestContext context, RPCOpenBattlePassChestMulti.Request request) {
        BattlePassActivityConf conf = BattlePassActivityManager.instance.getActivity(request.id);
        Assertion.isTrue(conf != null, RPCErrorType.ErrorActivityNoExists, "can not find battle pass activity!");
        Assertion.isTrue(request.count > 0, RPCErrorType.ErrorDataError, "open chest multi count error!");
        UserInfo user = context.getUser();
        RewardService.getInstance().pay(user, conf.getChestKeyGid(), request.count, 0);
        RPCOpenBattlePassChestMulti.Response response = new RPCOpenBattlePassChestMulti.Response();
        List<Reward> rewards = Lists.newArrayList();
        for (int i = 0; i < request.count; i++) {
            RewardUtil.combine(rewards, conf.getChestRewards());
        }
        RewardService.getInstance().giveRewards(user, rewards);
        response.rewards = rewards;
        return response;
    }

    @RPCMethodAnnotation
    public RPCTakeBattlePassTierReward.Response takeTierReward(RequestContext context, RPCTakeBattlePassTierReward.Request request) {
        BattlePassActivityConf conf = BattlePassActivityManager.instance.getActivity(request.id);
        Assertion.isTrue(conf != null, RPCErrorType.ErrorActivityNoExists, "can not find battle pass activity!");
        UserInfo user = context.getUser();
        MapNodeManager.getInstance().lockUser(user.getId());

        List<Reward> rewards = BattlePassService.instance.takeTierReward(user, conf, request.rewardId);

        RPCTakeBattlePassTierReward.Response response = new RPCTakeBattlePassTierReward.Response();
        response.rewards = rewards;
        return response;
    }

    @RPCMethodAnnotation
    public RPCTakeBattlePassTierAllReward.Response takeTierAllReward(RequestContext context, RPCTakeBattlePassTierAllReward.Request request) {
        UserInfo user = context.getUser();
        BattlePassActivityConf conf = BattlePassActivityManager.instance.getActivity(request.id);
        Assertion.notNull(conf, RPCErrorType.ErrorActivityNoExists, "user %d can not find battle pass activity!", user.getId());
        MapNodeManager.getInstance().lockUser(user.getId());
        List<Reward> rewards = BattlePassService.instance.takeTierAllReward(user, conf);
        RPCTakeBattlePassTierAllReward.Response response = new RPCTakeBattlePassTierAllReward.Response();
        response.rewards = rewards;
        return response;
    }

    @RPCMethodAnnotation
    public RPCBuyBattlePassScore.Response buyBattlePassScore(RequestContext context, RPCBuyBattlePassScore.Request request) {
        BattlePassActivityConf conf = BattlePassActivityManager.instance.getActivity(request.id);
        Assertion.isTrue(conf != null, RPCErrorType.ErrorActivityNoExists, "can not find battle pass activity!");
        UserInfo user = context.getUser();
        MapNodeManager.getInstance().lockUser(user.getId());
        Integer levelScore = conf.getTierRewardLevelScore(request.level);
        Assertion.isTrue(levelScore != null, "can not find level config!,level=%d",request.level);
        UserBattlePassActivity userBattlePass = BattlePassService.instance.findUserBattlePass(user.getId(), conf.getId());

        Assertion.isTrue(userBattlePass.getScore() < levelScore.intValue(), "score error!user=%d, currentScore=%d, targetScore=%d", user.getId(),
                userBattlePass.getScore(), levelScore.intValue());
        Assertion.isTrue(conf.getScorePrice() > 0, "unknown error! scoreprice is zero! can not buy score!");
        int buyScore = levelScore.intValue() - userBattlePass.getScore();
        int costMojo = conf.getScorePrice() * buyScore;
        RewardService.getInstance().pay(user, GlobalType.mojo.id(), costMojo);
        userBattlePass.setScore(levelScore.intValue());
        BattlePassService.instance.update(userBattlePass);
        if(BattlePassService.instance.checkTierRewardState(conf, userBattlePass)){
            CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
        }
        UserBattlePassBuyScoreLog buyScoreLog = new UserBattlePassBuyScoreLog();
        buyScoreLog.setUserId(user.getId());
        buyScoreLog.setActivityId(conf.getId());
        buyScoreLog.setBuyScore(buyScore);
        buyScoreLog.setBuyTime(Time.nowInt());
        BattlePassService.instance.create(buyScoreLog);
        
        RPCBuyBattlePassScore.Response response = new RPCBuyBattlePassScore.Response();
        response.score = levelScore.intValue();
        return response;
    }

}
