package com.camelgames.doomsdayserver.rpc.impl;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.FourthAnniversaryBpTask;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.user.UserFourthAnniversaryAct;
import com.camelgames.doomsdayserver.bean.activity.user.UserFourthAnniversaryAnnals;
import com.camelgames.doomsdayserver.bean.activity.user.UserFourthAnniversaryBpAct;
import com.camelgames.doomsdayserver.bean.activity.user.UserFourthAnniversaryBpTask;
import com.camelgames.doomsdayserver.configs.fourthanniversary.FourthAnniversaryAnnalsConf;
import com.camelgames.doomsdayserver.configs.fourthanniversary.FourthAnniversaryBpConf;
import com.camelgames.doomsdayserver.configs.fourthanniversary.FourthAnniversaryBpConf.ScoreRewardConf;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCForthAnniversaryAnnals;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCForthAnniversaryAnnalsShare;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCForthAnniversaryBpOpen;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCForthAnniversaryBpTakeReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCForthAnniversaryBpTask;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAnnalsItem;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewFourthAnniversaryBpReward;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewFourthAnniversaryBpTask;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.ActivityTipService;
import com.camelgames.doomsdayserver.service.FourthAnniversaryActivityService;
import com.camelgames.doomsdayserver.service.FourthAnniversaryAnnalsActivityService;
import com.camelgames.doomsdayserver.service.FourthAnniversaryBpActivityService;
import com.camelgames.doomsdayserver.service.PopPanelSuitActivityService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.activity.common.FourthAnniversaryAnnalsActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.FourthAnniversaryBpActivityManager;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.rpc.RPCErrorType;
import com.google.common.collect.Lists;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RPCAnnotation
public class FourthAnniversaryActivityHandler {

    @RPCMethodAnnotation
    public RPCForthAnniversaryBpOpen.Response openBp(RequestContext context, RPCForthAnniversaryBpOpen.Request request) {

        UserInfo user = context.getUser();
        FourthAnniversaryBpConf actConf = FourthAnniversaryBpActivityManager.instance.getCurrentActConf();
        Assertion.notNull(actConf, RPCErrorType.ErrorActivityEnded, "user %d 4th anniversary is end.", user.getId());
        UserFourthAnniversaryBpAct userAct = FourthAnniversaryBpActivityService.instance.getUserForthAnniversaryBpAct(user.getId(), actConf.id());
        List<ViewFourthAnniversaryBpReward> viewList = Lists.newArrayList();
        int score = userAct == null ? 0 : userAct.getScore();
        Integer bpLevel = actConf.getBpLevel(score);
        for (ScoreRewardConf conf : actConf.getScoreRewardMap().values()) {
            viewList.add(conf.toView(bpLevel, userAct));
        }
        RPCForthAnniversaryBpOpen.Response response = new RPCForthAnniversaryBpOpen.Response();
        response.viewBpRewardList = viewList;
        response.unlock = userAct != null ? userAct.isUnlockSenior() : false;
        response.level = bpLevel;
        response.exp = actConf.getBpExp(score);
        response.maxExp = actConf.getBpMaxExp(score);
        response.showReward = actConf.getShowReward();
        return response;
    }

    @RPCMethodAnnotation
    public RPCForthAnniversaryBpTakeReward.Response takeBpReward(RequestContext context, RPCForthAnniversaryBpTakeReward.Request request) {

        UserInfo user = context.getUser();
        FourthAnniversaryBpConf actConf = FourthAnniversaryBpActivityManager.instance.getCurrentActConf();
        Assertion.notNull(actConf, RPCErrorType.ErrorActivityEnded, "user %d 4th anniversary is end.", user.getId());
        Assertion.isTrue(actConf.isValidLevel(request.level), RPCErrorType.ErrorDataError, "user %d 4th anniversary bp-level %d error.", user.getId(), request.level);
        // 有可能要同时领取两种奖励
        List<Reward> commonRewards = actConf.getLayerReward(request.level, false);
        Assertion.isFalse(commonRewards == null || commonRewards.isEmpty(), RPCErrorType.ErrorDataError, "user %d bp-reward is null.", user.getId());
        List<Reward> advancedRewards = actConf.getLayerReward(request.level, true);
        Assertion.isFalse(advancedRewards == null || advancedRewards.isEmpty(), RPCErrorType.ErrorDataError, "user %d bp-reward is null.", user.getId());
        UserFourthAnniversaryBpAct userAct = FourthAnniversaryBpActivityService.instance.getOrCreateUserForthAnniversaryBpAct(user.getId(), actConf.id());
        Integer bpLevel = actConf.getBpLevel(userAct.getScore());
        Assertion.isTrue(request.level <= bpLevel, RPCErrorType.ErrorDataError, "user %d level %d , request level %d", user.getId(), bpLevel, request.level);
        //Assertion.isFalse(userAct.hasLayer(request.level) && userAct.hasLayerSenior(request.level), RPCErrorType.ErrorDataError, "user %d already take level %d reward.", user.getId(), request.level);
        //Assertion.isTrue(!userAct.isUnlockSenior() && !userAct.hasLayer(request.level), RPCErrorType.ErrorDataError, "user %d unlock %s or already take level %d common-reward.", user.getId(), userAct.isUnlockSenior(), request.level);
        List<Reward> rewards = Lists.newArrayList();
        if (!userAct.hasLayer(request.level)) {
            userAct.addLayer(request.level);
            rewards = RewardUtil.combine(rewards, commonRewards);
        }
        if (userAct.isUnlockSenior() && !userAct.hasLayerSenior(request.level)) {
            // 解锁，则一次性领取对应等级的所有奖励
            userAct.addLayerSenior(request.level);
            rewards = RewardUtil.combine(rewards, advancedRewards);
            userAct.getTips().remove(1);
        }
        RPCForthAnniversaryBpTakeReward.Response response = new RPCForthAnniversaryBpTakeReward.Response();
        if (!rewards.isEmpty()) {
            FourthAnniversaryBpActivityService.instance.update(userAct);
            RewardService.getInstance().giveRewards(user, rewards);
            response.rewardList = rewards;
            PopPanelSuitActivityService.instance.addSuitPart(user.getId(), rewards);
        }
        CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
        response.viewBpReward = actConf.getScoreRewardConf(request.level).toView(bpLevel, userAct);
        return response;
    }

    @RPCMethodAnnotation
    public RPCForthAnniversaryBpTask.Response openBpTask(RequestContext context, RPCForthAnniversaryBpTask.Request request) {

        UserInfo user = context.getUser();
        FourthAnniversaryBpConf actConf = FourthAnniversaryBpActivityManager.instance.getCurrentActConf();
        Assertion.notNull(actConf, RPCErrorType.ErrorActivityEnded, "user %d 4th anniversary is end.", user.getId());
        Map<Integer, UserFourthAnniversaryBpTask> userTaskList = FourthAnniversaryBpActivityService.instance.getUserForthAnniversaryBpTask(user.getId(), actConf.id());
        List<ViewFourthAnniversaryBpTask> taskList = Lists.newArrayList();
        for (FourthAnniversaryBpConf.TaskConf taskConf : actConf.getTasks()) {
            ViewFourthAnniversaryBpTask view = taskConf.toView();
            view.desc = actConf.getBase().getl10nText(view.id + "", user.getLanguage());
            if (userTaskList.containsKey(view.id)) {
                view.currVal = userTaskList.get(view.id).getCount();
                view.currFinishCount = userTaskList.get(view.id).getFinishCount();
            }
            taskList.add(view);
        }
        // 跨天的情况
        FourthAnniversaryBpActivityService.instance.recordBpTask(user.getId(), FourthAnniversaryBpTask.Login);
        RPCForthAnniversaryBpTask.Response response = new RPCForthAnniversaryBpTask.Response();
        response.taskList = taskList;
        return response;
    }

    @RPCMethodAnnotation
    public RPCForthAnniversaryAnnals.Response annals(RequestContext context, RPCForthAnniversaryAnnals.Request request) {
        UserInfo user = context.getUser();
        FourthAnniversaryAnnalsConf actConf = FourthAnniversaryAnnalsActivityManager.instance.getCurrentActConf();
        Assertion.notNull(actConf, RPCErrorType.ErrorActivityEnded, "user %d 4th anniversary is end.", user.getId());
        WorldUser userRead = WorldUserManager.getInstance().getUserRead(user.getId());
        Assertion.isTrue(userRead != null && userRead.getCityLevel() + 1 >= actConf.getCityLvLimit(), RPCErrorType.ErrorDataError, "user %d city level error.", user.getId());
        List<ViewAnnalsItem> viewAnnalsItemList = Lists.newArrayList();
        Map<Integer, UserFourthAnniversaryAnnals> annalsItemMap = FourthAnniversaryAnnalsActivityService.instance.getUserForthAnniversaryAnnals(user, actConf);
        for (UserFourthAnniversaryAnnals item : annalsItemMap.values()) {
            ViewAnnalsItem view = item.toView();
            view.order = actConf.getAnnalsItemConfMap().get(view.id).getOrder();
            if (view.id != GameEnums.AnniversaryReport.None.id()) {
                view.title = actConf.getBase().getl10nText(String.format("%s1", view.id), user.getLanguage());
                view.text = actConf.getBase().getl10nText(String.format("%s" + item.getTextIdSuffix(), view.id), user.getLanguage());
            } else {
                view.text = actConf.getBase().getl10nText(view.id.toString(), user.getLanguage());
            }
            viewAnnalsItemList.add(view);
        }
        viewAnnalsItemList = viewAnnalsItemList.stream().sorted(Comparator.comparingInt(v -> v.order)).collect(Collectors.toList());
        UserFourthAnniversaryAct userAct = FourthAnniversaryActivityService.instance.getUserForthAnniversaryAct(user.getId(), actConf.id());
        RPCForthAnniversaryAnnals.Response response = new RPCForthAnniversaryAnnals.Response();
        response.viewAnnalsItemList = viewAnnalsItemList;
        response.shareScoreConf = actConf.getShareScore();
        response.state = userAct != null ? userAct.getShareAnnals() : 0;
        response.annalsRewards = com.camelgames.doomsdayserver.gameplay13885.Phase3GameplayService.instance.getDefaultAnnalsRewards();
        response.annalsRewardState = Integer.valueOf(com.camelgames.doomsdayserver.gameplay13885.Phase3GameplayService.instance.getAnnalsRewardState(user.getId()));
        return response;
    }

    @RPCMethodAnnotation
    public RPCForthAnniversaryAnnalsShare.Response shareAnnals(RequestContext context, RPCForthAnniversaryAnnalsShare.Request request) {

        UserInfo user = context.getUser();
        FourthAnniversaryAnnalsConf actConf = FourthAnniversaryAnnalsActivityManager.instance.getCurrentActConf();
        Assertion.notNull(actConf, RPCErrorType.ErrorActivityEnded, "user %d 4th anniversary is end.", user.getId());
        UserFourthAnniversaryAct userAct = FourthAnniversaryActivityService.instance.getOrCreateUserForthAnniversaryAct(user.getId(), actConf.id());
        int oldShareCount = userAct.getShareAnnals();
        ArrayList<Reward> rewards = null;
        if (oldShareCount <= 0) {
            userAct.setShareAnnals(1);
            FourthAnniversaryActivityService.instance.update(userAct);
            rewards = Lists.newArrayList(actConf.getShareAnnalsRewards());
            RewardService.getInstance().giveRewards(user, rewards);
        }
        FourthAnniversaryBpActivityService.instance.recordBpTask(user.getId(), FourthAnniversaryBpTask.ShareReport);
        CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
        RPCForthAnniversaryAnnalsShare.Response response = new RPCForthAnniversaryAnnalsShare.Response();
        response.state = userAct.getShareAnnals();
        response.rewards = rewards;
        return response;
    }
}
