package com.camelgames.doomsdayserver.rpc.impl;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.RewardStatus;
import com.camelgames.doomsdayserver.bean.activity.common.NewLotteryActivityConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserNewLotteryActivity;
import com.camelgames.doomsdayserver.configs.NewLotteryActivityBoxConf;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCNewLotteryActivity;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCNewLotteryBox;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCNewLotteryChooseReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCNewLotteryPlay;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCNewLotteryRank;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewNewLotteryBox;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.NewLotteryActivityService;
import com.camelgames.doomsdayserver.service.SystemConfigService;
import com.camelgames.doomsdayserver.service.ValveManager;
import com.camelgames.doomsdayserver.service.activity.ActivityService;
import com.camelgames.doomsdayserver.service.activity.common.NewLotteryActivityManager;
import com.camelgames.rpc.RPCErrorType;
import com.google.common.collect.Lists;

import java.util.List;
import java.util.Set;

@RPCAnnotation
public class NewLotteryActivityHandler {
    @RPCMethodAnnotation
    public RPCNewLotteryActivity.Response queryNewLotteryActivity(RequestContext context, RPCNewLotteryActivity.Request request) {
        RPCNewLotteryActivity.Response response = new RPCNewLotteryActivity.Response();
        NewLotteryActivityService service = NewLotteryActivityService.instance;
        NewLotteryActivityManager manager = NewLotteryActivityManager.instance;
        NewLotteryActivityConf conf = manager.getCurrentConf();
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "no current activity for newlottery");
        UserNewLotteryActivity entry = NewLotteryActivityService.instance.findOrCreateUserNewLotteryActivity(context.getUser().getId(), conf);
        response.timeLeft = manager.getActivityLeftTime();
        response.freeTimes = entry.getDailyFreeTimes();
        response.costGid = conf.getCostGid();
        response.luckMax = conf.getLuckMax();
        response.totalCount = entry.getTotalTimes();
        response.luck = entry.getLuckCount();
        response.pool = conf.getPoolConfs();
        response.boxRewards = createViewNewLotteryBox(conf, entry.getFinishNewTips());
        response.localRankRewards = conf.getlocalRankConfs();
        response.crossRankRewards = conf.getCrossRankConfs();
        response.boxRewardStatus = service.getBoxRewardStatus(entry);
        response.bigRewardRecord = service.getLatestBigRewardRecords(request.activityId, conf.getGroupId());
        response.localSkinGid = conf.getLocalSkinGid();
        response.localSkinLevel = conf.getLocalSkinLevel();
        response.crossSkinGid = conf.getCrossSkinGid();
        response.crossSkinLevel = conf.getCrossSkinLevel();
        response.crossBoardMin = conf.getCrossBoardMin();
        response.probShow = conf.getProbShow(context.getUser().getLanguage());
        response.bonuses.addAll(conf.getBonusMap().values());
        response.bonus = entry.getBigReward();
        response.showRatioList = ValveManager.instance.isShowActItemRate(context.getUser().getLanguage()) ? conf.getShowRatioList() : Lists.newArrayList();;
        return response;
    }

    private List<ViewNewLotteryBox> createViewNewLotteryBox(NewLotteryActivityConf conf, Set<Integer> finishNewTips) {
        Set<Integer> newTipsSet = conf.getNewTipsSet();
        List<ViewNewLotteryBox> views = Lists.newArrayList();
        for (NewLotteryActivityBoxConf boxConf : conf.getBoxConfs()) {
            ViewNewLotteryBox view = new ViewNewLotteryBox();
            view.times = boxConf.getTimes();
            view.rewards = boxConf.getRewards();
            if (conf.isShowNewTip() && newTipsSet.contains(boxConf.getTimes())) {
                view.isNew = !finishNewTips.contains(boxConf.getTimes());
            } else {
                view.isNew = false;
            }
            views.add(view);
        }
        return views;
    }

    @RPCMethodAnnotation
    public RPCNewLotteryChooseReward.Response newLotteryChooseReward(RequestContext context, RPCNewLotteryChooseReward.Request request) {
        RPCNewLotteryChooseReward.Response response = new RPCNewLotteryChooseReward.Response();
        NewLotteryActivityManager manager = NewLotteryActivityManager.instance;
        NewLotteryActivityConf conf = manager.getCurrentConf();
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "no current activity for newlottery");
        Assertion.isTrue(request.rewardId != 0 && conf.getBonusMap().keySet().contains(request.rewardId), RPCErrorType.ErrorDataError, "choose reward id error");
        UserNewLotteryActivity entry = NewLotteryActivityService.instance.findOrCreateUserNewLotteryActivity(context.getUser().getId(), conf);
        entry.setBigReward(request.rewardId);
        ActivityService.instance.update(entry);
        response.bonus = entry.getBigReward();
        return response;
    }
    
    @RPCMethodAnnotation
    public RPCNewLotteryPlay.Response newLotteryPlay(RequestContext context, RPCNewLotteryPlay.Request request) {
        RPCNewLotteryPlay.Response response = new RPCNewLotteryPlay.Response();
        NewLotteryActivityManager manager = NewLotteryActivityManager.instance;
        NewLotteryActivityConf conf = manager.getCurrentConf();
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "no current activity for newlottery");
        UserNewLotteryActivity entry = NewLotteryActivityService.instance.findUserNewLotteryActivity(context.getUser().getId(), request.activityId);
        Assertion.isTrue(entry.getBigReward() > 0, RPCErrorType.ErrorDataError, "have not choose big reward");
        manager.playLottery(context.getUser(), entry, request.drawTimes, response);
        return response;
    }
    
    @RPCMethodAnnotation
    public RPCNewLotteryRank.Response getNewLotteryRank(RequestContext context, RPCNewLotteryRank.Request request) {
        long userId = context.getUser().getId();
        NewLotteryActivityConf conf = NewLotteryActivityManager.instance.getActivityConf(request.activityId);
        Assertion.notNull(conf, RPCErrorType.ErrorActivityNoExists, "no such activity for newlottery:activityId="+request.activityId);
        RPCNewLotteryRank.Response response = new RPCNewLotteryRank.Response();
        NewLotteryActivityService service = NewLotteryActivityService.instance;
        service.getLocalRank(userId, conf, response);
        service.getCrossRank(userId, conf, response);
        response.localBoardMin = conf.getLocalBoardMin();
        return response;
    }
    
    @RPCMethodAnnotation
    public RPCNewLotteryBox.Response unboxReward(RequestContext context, RPCNewLotteryBox.Request request) {
        RPCNewLotteryBox.Response response = new RPCNewLotteryBox.Response();
        NewLotteryActivityService service = NewLotteryActivityService.instance;
        NewLotteryActivityConf conf = NewLotteryActivityManager.instance.getCurrentConf();
        Assertion.notNull(conf, RPCErrorType.ErrorActivityNoExists, "no current activity for newlottery");
        UserNewLotteryActivity entry = service.findUserNewLotteryActivity(context.getUser().getId(), request.activityId);
        
        int index = request.boxIndex;
        Assertion.isTrue(entry.getBoxStatus(index) == RewardStatus.notReceived.id(), RPCErrorType.ErrorDataError, "box index="+index+", value="+entry.getBoxStatus(index));
        response.status = NewLotteryActivityManager.instance.unboxReward(context.getUser(), entry, conf, index);
        return response;
    }
}
