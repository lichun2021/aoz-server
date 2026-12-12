package com.camelgames.doomsdayserver.rpc.impl;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.EmergencyTrainingNodeType;
import com.camelgames.doomsdayserver.GameEnums.RewardStatus;
import com.camelgames.doomsdayserver.GameEnums.TaskStatus;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityEmergencyTrainingState;
import com.camelgames.doomsdayserver.bean.activity.user.UserEmergencyTrainingActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserEmergencyTrainingArmy;
import com.camelgames.doomsdayserver.bean.activity.user.UserEmergencyTrainingEffect;
import com.camelgames.doomsdayserver.bean.activity.user.UserEmergencyTrainingItem;
import com.camelgames.doomsdayserver.bean.activity.user.UserEmergencyTrainingMap;
import com.camelgames.doomsdayserver.bean.activity.user.UserEmergencyTrainingNode;
import com.camelgames.doomsdayserver.bean.activity.user.UserEmergencyTrainingTask;
import com.camelgames.doomsdayserver.bean.activity.user.UserEmergencyTrainingTitan;
import com.camelgames.doomsdayserver.bean.activity.user.UserEmergencyTrainingWarplane;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.EmergencyTrainingActivityConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.ItemConfManager;
import com.camelgames.doomsdayserver.configs.TrailItemConf;
import com.camelgames.doomsdayserver.configs.TrailItemConf.TrailItemLevelConf;
import com.camelgames.doomsdayserver.configs.TrailShopConf.TrailShopGoods;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCETActivityAcceptTask;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCETActivityBuyTask;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCETActivityDrawChapterReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCETActivityDrawTaskReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCETActivityGiveUpTask;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCETActivityQueryInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCETActivityQueryTaskInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCETActivityRefreshTask;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCETChallengeNode;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCETChoosePreference;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCETCureSoldier;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCETCureSpeedUp;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCETEnterMap;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCETQueryBattleReport;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCETShopBuyItem;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCETUseItem;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewEmergencyTrainingTask;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewStageReward;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.ActivityTipService;
import com.camelgames.doomsdayserver.service.EmergencyTrainingActivityService;
import com.camelgames.doomsdayserver.service.EmergencyTrainingArmyService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.activity.common.EmergencyTrainingActivityManager;
import com.camelgames.doomsdayserver.service.emergency.EmergencyTrainingNodeOperator;
import com.camelgames.doomsdayserver.service.noviceguidance.NoviceGuidanceStatusService;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RPCAnnotation
public class EmergencyTrainingActivityHandler {

    @RPCMethodAnnotation
    public RPCETActivityQueryInfo.Response queryInfo(RequestContext context, RPCETActivityQueryInfo.Request request) {
        EmergencyTrainingActivityConf activityConf = EmergencyTrainingActivityManager.instance.getCurrentConf();
        UserInfo user = context.getUser();
        Assertion.notNull(activityConf, RPCErrorType.ErrorActivityEnded, "et act user %d activity end.", user.getId());
        // 在这里创建活动数据用于统计点击活动的玩家数量
        UserEmergencyTrainingActivity userAct = EmergencyTrainingActivityService.instance.findOrCreateUserActivity(user.getId(), activityConf.id());
        List<ViewStageReward> stageRewards = Lists.newArrayList();
        for (Map.Entry<Integer, List<Reward>> stagePass : activityConf.getStagePassRewardsMap().entrySet()) {
            ViewStageReward viewStageReward = new ViewStageReward();
            stageRewards.add(viewStageReward);
            viewStageReward.stageId = stagePass.getKey();
            viewStageReward.rewards = stagePass.getValue();
            if (userAct.getStageRewardList().contains(stagePass.getKey())) {
                viewStageReward.state = RewardStatus.received.id();
            } else if (userAct.getCurrentStage() >= stagePass.getKey()) {
                viewStageReward.state = RewardStatus.notReceived.id();
            } else {
                viewStageReward.state = RewardStatus.locked.id();
            }
        }
        RPCETActivityQueryInfo.Response response = new RPCETActivityQueryInfo.Response();
        response.stageRewards = stageRewards;
        ActivityEmergencyTrainingState state = EmergencyTrainingActivityService.instance.getActivityState(activityConf.id());
        response.mapIds = state.getMapIdList();
        for (int i = 1; i <= response.mapIds.size() ; i++) {
            List<UserEmergencyTrainingNode> nodes = EmergencyTrainingActivityService.instance.findNodes(user.getId(), activityConf.id(), i);
            List<Integer> passed = EmergencyTrainingActivityService.instance.getPassNodeId(nodes, i);
            response.passed.add(passed.size());
        }
        UserEmergencyTrainingMap map = EmergencyTrainingActivityService.instance.findMap(user.getId(), activityConf.id());
        if (map != null) {
            response.currentStageId = map.getLastMapId();
        }
        UserEmergencyTrainingArmy army = EmergencyTrainingArmyService.instance.getOrCreateArmy(user.getId(), activityConf.id());
        response.soldiers = GameUtility.convertMapToIntList(army.getSoldierMap());
        if (!army.getWoundedMap().isEmpty()) {
            response.wounded = GameUtility.convertMapToIntList(army.getWoundedMap());
            int finishTime = EmergencyTrainingArmyService.instance.calcFinishTime(army.getWoundedMap(), activityConf.getRecruitWarriorTimeRate());
            response.startCureTime = (int) (army.getStartCureTime() / Time.Second);
            response.finishCureTime = (int) ((army.getStartCureTime() + finishTime * Time.Second) / Time.Second);
            response.minCureTime = Math.min(response.finishCureTime, (int) ((army.getStartCureTime() + activityConf.getCureCollectPopulation() * Time.Second) / Time.Second));
        }
        UserEmergencyTrainingEffect effect = EmergencyTrainingArmyService.instance.findEffect(user.getId(), activityConf.id());
        if (effect != null) {
            response.effects = effect.getPermanent();
            response.heroSkills = effect.getHeroSkill();
        }
        List<UserEmergencyTrainingTitan> titans = EmergencyTrainingArmyService.instance.findTitans(user.getId(), activityConf.id());
        if (titans != null && !titans.isEmpty()) {
            response.titanConfigGid = titans.stream().map(UserEmergencyTrainingTitan::getConfigGid).collect(Collectors.toList());
        }
        UserEmergencyTrainingWarplane warplane = EmergencyTrainingArmyService.instance.findWarplane(user.getId(), activityConf.id());
        if (warplane != null) {
            response.warplaneConfigGid = warplane.getConfigGid();
        }
        List<UserEmergencyTrainingItem> items = EmergencyTrainingActivityService.instance.findItem(user.getId(), activityConf.id());
        if (items != null) {
            response.items = items.stream().map(item -> new Reward(item.getGid(), item.getLevel(), item.getCount())).collect(Collectors.toList());
        }
        response.tips = EmergencyTrainingActivityService.instance.taskTips(user.getId(), activityConf.id());
        response.battleLimit = activityConf.getBattleLimit();
        response.guide = NoviceGuidanceStatusService.instance.status(user.getId(), activityConf.getBase().getType());
        response.actionPower = userAct.getActionPower();
        response.actionPowerCD = activityConf.getActionPowerCd();
        response.startRecoveryTime = userAct.getStartRecoveryTime();
        response.growthPreference = userAct.getPreference();
        response.powerRateConf = activityConf.getPowerRate();
        return response;
    }

    @RPCMethodAnnotation
    public RPCETActivityDrawChapterReward.Response drawChapterReward(RequestContext context, RPCETActivityDrawChapterReward.Request request) {
        EmergencyTrainingActivityConf activityConf = EmergencyTrainingActivityManager.instance.getCurrentConf();
        UserInfo user = context.getUser();
        Assertion.notNull(activityConf, RPCErrorType.ErrorActivityEnded, "et act %d user %d activity end.", activityConf.id(), user.getId());
        Integer stageId = request.stageId;
        List<Reward> rewards = activityConf.getStagePassRewardsMap().get(stageId);
        Assertion.notNull(rewards, RPCErrorType.ErrorDataError, "et act %d user %d stageId %d error.", activityConf.id(), user.getId(), stageId);
        UserEmergencyTrainingActivity userAct = EmergencyTrainingActivityService.instance.findOrCreateUserActivity(user.getId(), activityConf.id());
        Assertion.isTrue(!userAct.getStageRewardList().contains(stageId), RPCErrorType.ErrorDataError, "et act %d user %d already draw stageId %d reward.", activityConf.id(), user.getId(), stageId);
        userAct.getStageRewardList().add(stageId);
        EmergencyTrainingActivityService.instance.update(userAct);
        RewardService.getInstance().giveRewards(user, rewards);
        CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
        RPCETActivityDrawChapterReward.Response response = new RPCETActivityDrawChapterReward.Response();
        response.rewards = rewards;
        return response;
    }

    @RPCMethodAnnotation
    public RPCETActivityQueryTaskInfo.Response queryTaskInfo(RequestContext context, RPCETActivityQueryTaskInfo.Request request) {
        EmergencyTrainingActivityConf activityConf = EmergencyTrainingActivityManager.instance.getCurrentConf();
        UserInfo user = context.getUser();
        Assertion.notNull(activityConf, RPCErrorType.ErrorActivityEnded, "et act %d user %d activity end.", activityConf.id(), user.getId());
        UserEmergencyTrainingTask userActTask = EmergencyTrainingActivityService.instance.findOrCreateTask(user.getId(), activityConf.id());
        RPCETActivityQueryTaskInfo.Response response = new RPCETActivityQueryTaskInfo.Response();
        response.viewEmergencyTrainingTasks = EmergencyTrainingActivityService.instance.buildUserTaskVied(user, userActTask, activityConf);
        // response.refreshCost = activityConf.getRefreshTask(userActTask.getRefreshCount()).getPrice();
        response.refreshCost = 0;
        // response.refreshTime = userActTask.getExpire(activityConf.getTaskAutoRefreshInterval());
        response.refreshTime = 99999999;
        response.taskRemainingCount = EmergencyTrainingActivityService.instance.taskRemainingCount(userActTask, activityConf);
        response.taskCanBuyCount = activityConf.getTaskBuyCount() - userActTask.getBuyCount();
        response.taskCanBuyMaxCount = activityConf.getTaskBuyCount();
        response.cost = activityConf.getBuyTaskCountPrice(userActTask.getBuyCount());
        response.freeRefreshMaxTimes = activityConf.getFreeRefreshTimes();
        response.refreshCount = userActTask.getRefreshCount(); 
        return response;
    }

    // @RPCMethodAnnotation
    // public RPCETActivityRefreshTask.Response refreshTask(RequestContext context, RPCETActivityRefreshTask.Request request) {
    //     // 手动刷新任务
    //     EmergencyTrainingActivityConf activityConf = EmergencyTrainingActivityManager.instance.getCurrentConf();
    //     UserInfo user = context.getUser();
    //     Assertion.notNull(activityConf, RPCErrorType.ErrorActivityEnded, "et act %d user %d activity end.", activityConf.id(), user.getId());
    //     UserEmergencyTrainingTask userActTask = EmergencyTrainingActivityService.instance.findOrCreateTask(user.getId(), activityConf.id());
    //     Assertion.isTrue(userActTask.getRefreshCount() < activityConf.getFreeRefreshTimes(), RPCErrorType.ErrorDataError, "et act %d user %d refresh task free count %d.", activityConf.id(), user.getId(), userActTask.getRefreshCount());
    //     // int cost = activityConf.getRefreshTask(userActTask.getRefreshCount()).getPrice();
    //     // if (cost > 0) {
    //     //     RewardService.getInstance().pay(user, new Reward(GlobalType.freeMojo, cost));
    //     // }
    //     List<ViewEmergencyTrainingTask> tasks = Lists.newArrayList();
    //     EmergencyTrainingActivityService.instance.buildAllTaskView(tasks, userActTask, activityConf);
    //     activityConf.refreshTask(userActTask.getRefreshCount(), tasks, Time.nowLong(), userActTask.getHistoryTaskIdMap());
    //     userActTask.reset(0L);
    //     int index = 0;
    //     for (ViewEmergencyTrainingTask task : tasks) {
    //         userActTask.add(task);
    //         task.index = index++;
    //         task.expire = userActTask.getRemainingTime(task.id, activityConf.getTaskLimitedTime(task.id));
    //         activityConf.addText(task, user.getLanguage());
    //     }
    //     EmergencyTrainingActivityService.instance.update(userActTask);
    //     EmergencyTrainingActivityService.instance.log(user.getId(), GameEnums.EmergencyTrainingLog.REFRESH_TASK, 1);
    //     EmergencyTrainingActivityService.instance.logTask(user.getId(), activityConf.id(), "byHand", userActTask);
    //     RPCETActivityRefreshTask.Response response = new RPCETActivityRefreshTask.Response();
    //     response.viewEmergencyTrainingTasks = tasks;
    //     // response.refreshCost = activityConf.getRefreshTask(userActTask.getRefreshCount()).getPrice();
    //     response.refreshCost = 0;
    //     response.refreshCount = userActTask.getRefreshCount();
    //     return response;
    // }

    @RPCMethodAnnotation
    public RPCETActivityBuyTask.Response buyTask(RequestContext context, RPCETActivityBuyTask.Request request) {
        EmergencyTrainingActivityConf activityConf = EmergencyTrainingActivityManager.instance.getCurrentConf();
        UserInfo user = context.getUser();
        Assertion.notNull(activityConf, RPCErrorType.ErrorActivityEnded, "et act %d user %d activity end.", activityConf.id(), user.getId());
        UserEmergencyTrainingTask userActTask = EmergencyTrainingActivityService.instance.findOrCreateTask(user.getId(), activityConf.id());
        //int freeCount = activityConf.getTaskFreeCount() - userActTask.getFreeCountUsed();
        //Assertion.isTrue(freeCount == 0, RPCErrorType.ErrorDataError, "et act %d user %d free count remaining %d.", activityConf.id(), user.getId(), freeCount);
        int buyCount = activityConf.getTaskBuyCount() - userActTask.getBuyCount();
        Assertion.isTrue(buyCount > 0, RPCErrorType.ErrorDataError, "et act %d user %d buy count remaining %d.", activityConf.id(), user.getId(), buyCount);
        Integer cost = activityConf.getBuyTaskCountPrice(userActTask.getBuyCount());
        if (cost > 0) {
            RewardService.getInstance().pay(user, new Reward(GlobalType.freeMojo, cost));
            userActTask.setBuyCount(userActTask.getBuyCount() + 1);
            EmergencyTrainingActivityService.instance.update(userActTask);
        }
        RPCETActivityBuyTask.Response response = new RPCETActivityBuyTask.Response();
        response.taskRemainingCount = EmergencyTrainingActivityService.instance.taskRemainingCount(userActTask, activityConf);
        response.taskCanBuyCount = activityConf.getTaskBuyCount() - userActTask.getBuyCount();
        response.cost = activityConf.getBuyTaskCountPrice(userActTask.getBuyCount());
        return response;
    }

    @RPCMethodAnnotation
    public RPCETActivityAcceptTask.Response acceptTask(RequestContext context, RPCETActivityAcceptTask.Request request) {
        EmergencyTrainingActivityConf activityConf = EmergencyTrainingActivityManager.instance.getCurrentConf();
        UserInfo user = context.getUser();
        int taskId = request.taskId;
        Assertion.notNull(activityConf, RPCErrorType.ErrorActivityEnded, "et act %d user %d activity end.", activityConf.id(), user.getId());
        EmergencyTrainingActivityConf.Task taskConf = activityConf.getTaskConf(taskId);
        Assertion.notNull(taskConf, RPCErrorType.ErrorDataError, "et act %d user %d unknown task id %d", activityConf.id(), user.getId(), taskId);
        UserEmergencyTrainingTask userActTask = EmergencyTrainingActivityService.instance.findOrCreateTask(user.getId(), activityConf.id());
        Assertion.isTrue(userActTask.getTaskFinishCount(taskId) < taskConf.getLimitedCount(), RPCErrorType.ErrorDataError, "et act %d user %d task %d finish count limit", activityConf.id(), user.getId(), taskId);
        Integer taskRemainingCount = EmergencyTrainingActivityService.instance.taskRemainingCount(userActTask, activityConf);
        Assertion.isTrue(taskRemainingCount > 0, RPCErrorType.ErrorDataError, "et act %d user %d task remaining count %d.", activityConf.id(), user.getId(), taskRemainingCount);
        boolean cannotAcceptNewTask = userActTask.hasState(TaskStatus.active) > 0 || userActTask.hasState(TaskStatus.unRewarded) > 0 || userActTask.hasState(TaskStatus.unknown) > 0;
        Assertion.isFalse(cannotAcceptNewTask , RPCErrorType.ErrorDataError, "et act %d user %d has active or unRewarded or rewarded or unknown task.", activityConf.id(), user.getId());
        Assertion.isFalse(userActTask.isState(taskId, TaskStatus.active), RPCErrorType.ErrorDataError, "et act %d user %d task %d already active", activityConf.id(), user.getId(), taskId);
        if (activityConf.getTaskFreeCount() - userActTask.getFreeCountUsed() > 0) {
            userActTask.setFreeCountUsed(userActTask.getFreeCountUsed() + 1);
        } else if (userActTask.getBuyCount() - userActTask.getBuyCountUsed() > 0) {
            userActTask.setBuyCountUsed(userActTask.getBuyCountUsed() + 1);
        } else {
            Assertion.isTrue(false, RPCErrorType.ErrorDataError, "et act %d user %d task remaining count %d.", activityConf.id(), user.getId(), taskRemainingCount);
        }
        ViewEmergencyTrainingTask viewTask = taskConf.toView();
        for (int i = 0; i < userActTask.getTaskIdList().size(); i++) {
            Integer tid = userActTask.getTaskIdList().get(i);
            if (tid == taskId) {
                userActTask.changeState(tid, TaskStatus.active);
                viewTask.index = userActTask.getTaskIdList().indexOf(tid);
                viewTask.state = userActTask.getState(tid).id();
                viewTask.count = userActTask.getCount(tid);
                // viewTask.expire = userActTask.getRemainingTime(tid, activityConf.getTaskLimitedTime(tid));
                activityConf.addText(viewTask, user.getLanguage());
                break;
            }
        }
        EmergencyTrainingActivityService.instance.update(userActTask);
        EmergencyTrainingActivityService.instance.log(user.getId(), GameEnums.EmergencyTrainingLog.ACCEPT_TASK, taskId, 1);
        EmergencyTrainingActivityService.instance.logTask(user.getId(), activityConf.id(), "accept" + taskId, userActTask);
        RPCETActivityAcceptTask.Response response = new RPCETActivityAcceptTask.Response();
        response.viewEmergencyTrainingTask = viewTask;
        response.taskRemainingCount = EmergencyTrainingActivityService.instance.taskRemainingCount(userActTask, activityConf);
        return response;
    }

    @RPCMethodAnnotation
    public RPCETActivityGiveUpTask.Response giveUpTask(RequestContext context, RPCETActivityGiveUpTask.Request request) {
        EmergencyTrainingActivityConf activityConf = EmergencyTrainingActivityManager.instance.getCurrentConf();
        Integer taskId = request.taskId;
        UserInfo user = context.getUser();
        Assertion.notNull(activityConf, RPCErrorType.ErrorActivityEnded, "et act %d user %d ET activity end.", activityConf.id(), user.getId());
        EmergencyTrainingActivityConf.Task taskConf = activityConf.getTaskConf(taskId);
        Assertion.notNull(taskConf, RPCErrorType.ErrorDataError, "et act %d user %d unknown task id %d", activityConf.id(), user.getId(), taskId);
        UserEmergencyTrainingTask userActTask = EmergencyTrainingActivityService.instance.findOrCreateTask(user.getId(), activityConf.id());
        Assertion.isTrue(userActTask.isState(taskId, TaskStatus.active) || userActTask.isState(taskId, TaskStatus.unknown), RPCErrorType.ErrorDataError, "et act %d user %d task %d not active.", activityConf.id(), user.getId(), taskId);
        // 放弃任务后刷一下任务状态
        ViewEmergencyTrainingTask viewTask = EmergencyTrainingActivityService.instance.refreshTask(user, taskId, activityConf.id());
        // 返还次数
        userActTask.setFreeCountUsed(Math.max(0, userActTask.getFreeCountUsed() - 1));
        EmergencyTrainingActivityService.instance.update(userActTask);
        EmergencyTrainingActivityService.instance.log(user.getId(), GameEnums.EmergencyTrainingLog.GIVE_UP_TASK, taskId, 1);
        EmergencyTrainingActivityService.instance.logTask(user.getId(), activityConf.id(), "giveUp" + taskId, userActTask);
        RPCETActivityGiveUpTask.Response response = new RPCETActivityGiveUpTask.Response();
        response.viewEmergencyTrainingTask = viewTask;
        response.taskRemainingCount = EmergencyTrainingActivityService.instance.taskRemainingCount(userActTask, activityConf);
        return response;
    }

    @RPCMethodAnnotation
    public RPCETActivityDrawTaskReward.Response drawTaskReward(RequestContext context, RPCETActivityDrawTaskReward.Request request) {
        EmergencyTrainingActivityConf activityConf = EmergencyTrainingActivityManager.instance.getCurrentConf();
        Integer taskId = request.taskId;
        UserInfo user = context.getUser();
        Assertion.notNull(activityConf, RPCErrorType.ErrorActivityEnded, "et act %d user %d ET activity end.", activityConf.id(), user.getId());
        EmergencyTrainingActivityConf.Task taskConf = activityConf.getTaskConf(taskId);
        Assertion.notNull(taskConf, RPCErrorType.ErrorDataError, "et act %d user %d unknown task id %d", activityConf.id(), user.getId(), taskId);
        UserEmergencyTrainingTask userActTask = EmergencyTrainingActivityService.instance.findOrCreateTask(user.getId(), activityConf.id());
        Assertion.isTrue(userActTask.getState(taskId).equals(TaskStatus.unRewarded), RPCErrorType.ErrorDataError, "et act %d user %d cannot take task %d reward.", activityConf.id(), user.getId(), taskId);
        userActTask.changeState(taskId, TaskStatus.rewarded);
        if (userActTask.getTaskFinishCount(taskId) < taskConf.getLimitedCount()) {
            userActTask.update(userActTask.getTaskIdList().indexOf(taskId), taskConf.toView());
        }
        EmergencyTrainingActivityService.instance.update(userActTask);
        EmergencyTrainingActivityService.instance.logTask(user.getId(), activityConf.id(), "drawReward" + taskId, userActTask);
        RewardService.getInstance().giveRewards(user, taskConf.getRewards());
        RPCETUseItem.Response resp = null;
        UserEmergencyTrainingActivity userAct = EmergencyTrainingActivityService.instance.findUserActivity(user.getId(), activityConf.id());
        for (Reward reward : taskConf.getRewards()) {
            if (GlobalType.isAutoUseETItem(reward.getId())) {
                if (resp == null) {
                    resp = new RPCETUseItem.Response();
                }
                for (int i = 0; i < reward.getCount(); i++) {
                    EmergencyTrainingActivityService.instance.useItem(user, activityConf.id(), reward.getId(), reward.getLevel(), userAct.getPreference() == -1 ? 0 : userAct.getPreference(), 0, resp);
                }
                continue;
            }
        }
        CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
        List<UserEmergencyTrainingItem> items = EmergencyTrainingActivityService.instance.findItem(user.getId(), activityConf.id());
        RPCETActivityDrawTaskReward.Response response = new RPCETActivityDrawTaskReward.Response();
        response.items = items.stream().map(item -> new Reward(item.getGid(), item.getLevel(), item.getCount())).collect(Collectors.toList());
        response.rewards = taskConf.getRewards();
        response.viewEmergencyTrainingTasks = EmergencyTrainingActivityService.instance.buildUserTaskVied(user, userActTask, activityConf);;
        if (resp != null) {
            response.buffGroups = resp.buffGroups;
            response.rewardSoldiers = resp.rewardSoldiers;
        }
        return response;
    }

    @RPCMethodAnnotation
    public RPCETEnterMap.Response enterMap(RequestContext context, RPCETEnterMap.Request request) {
        UserInfo user = context.getUser();
        RPCETEnterMap.Response resp = new RPCETEnterMap.Response();
        EmergencyTrainingActivityConf activityConf = EmergencyTrainingActivityManager.instance.getCurrentConf();
        Assertion.notNull(activityConf, RPCErrorType.ErrorActivityEnded, "user %d activity end.", user.getId());
        UserEmergencyTrainingMap map = EmergencyTrainingActivityService.instance.getOrCreateMap(user.getId(), activityConf.id());
        if (request.stageId == 1 && !map.checkMapOpen(request.stageId)) {
            map.openMap(request.stageId);
            EmergencyTrainingActivityService.instance.update(map);
        }
        List<UserEmergencyTrainingNode> nodes;
        if (!map.checkMapInit(request.stageId)) {
            nodes = EmergencyTrainingActivityService.instance.createNodes(map, request.stageId);
        } else {
            nodes = EmergencyTrainingActivityService.instance.findNodes(user.getId(), activityConf.id(), request.stageId);
        }
        resp.lastNodeId = map.getLastNodeId();
        resp.lastStageId = map.getLastMapId();
        List<Integer> passed = EmergencyTrainingActivityService.instance.getPassNodeId(nodes, request.stageId);
        resp.shops = map.getShopView(request.stageId);
        for (UserEmergencyTrainingNode node : nodes) {
            resp.nodes.add(EmergencyTrainingActivityService.instance.toView(node, passed));
        }
        return resp;
    }

    @RPCMethodAnnotation
    public void choosePreference(RequestContext context, RPCETChoosePreference.Request request) {
        UserInfo user = context.getUser();
        Assertion.isTrue(request.preference >= 1 && request.preference <= 3, RPCErrorType.ErrorETPreferenceType, "user %d choose preference type error");
        EmergencyTrainingActivityConf activityConf = EmergencyTrainingActivityManager.instance.getCurrentConf();
        Assertion.notNull(activityConf, RPCErrorType.ErrorActivityEnded, "user %d activity end.", user.getId());
        UserEmergencyTrainingActivity userAct = EmergencyTrainingActivityService.instance.findUserActivity(user.getId(), activityConf.id());
        Assertion.notNull(userAct, RPCErrorType.ErrorDataError, "user %d activity %d null", user.getId(), activityConf.id());
        Assertion.isFalse(userAct.getPreference() > -1, RPCErrorType.ErrorDataError, "user %d activity %d chose preference", user.getId(), activityConf.id());
        userAct.setPreference(request.preference);
        EmergencyTrainingActivityService.instance.update(userAct);
    }

    @RPCMethodAnnotation
    public RPCETChallengeNode.Response challengeNode(RequestContext context, RPCETChallengeNode.Request request) {
        UserInfo user = context.getUser();
        EmergencyTrainingActivityConf activityConf = EmergencyTrainingActivityManager.instance.getCurrentConf();
        Assertion.notNull(activityConf, RPCErrorType.ErrorActivityEnded, "user %d activity end.", user.getId());
        UserEmergencyTrainingMap map = EmergencyTrainingActivityService.instance.getOrCreateMap(user.getId(), activityConf.id());
        Assertion.isTrue(map.checkMapOpen(request.stageId), RPCErrorType.ErrorDataError, "user %d stage %d not open", user.getId(), request.stageId);
        UserEmergencyTrainingArmy army = EmergencyTrainingArmyService.instance.findArmy(user.getId(), activityConf.id());
        if (army != null && !army.getWoundedMap().isEmpty()) {
            int finishTime = EmergencyTrainingArmyService.instance.calcFinishTime(army.getWoundedMap(), activityConf.getRecruitWarriorTimeRate());
            long finishCureTime = army.getStartCureTime() + finishTime * Time.Second;
            Assertion.isTrue(Time.nowLong() < finishCureTime, RPCErrorType.ErrorETCureFinish, "user %d et wounded need harvest", user.getId());
        }
        UserEmergencyTrainingActivity userAct = EmergencyTrainingActivityService.instance.findUserActivity(user.getId(), activityConf.id());
        Assertion.notNull(userAct, RPCErrorType.ErrorDataError, "user %d activity %d null", user.getId(), activityConf.id());
        Assertion.isTrue(userAct.getPreference() > -1, RPCErrorType.ErrorETChoosePreference, "user %d activity %d do not choose preference", user.getId(), activityConf.id());
        List<UserEmergencyTrainingNode> nodes = EmergencyTrainingActivityService.instance.findNodes(user.getId(), activityConf.id(), request.stageId);
        UserEmergencyTrainingNode node = EmergencyTrainingActivityService.instance.findNode(nodes, request.nodeId);
        Assertion.notNull(node, RPCErrorType.ErrorDataError, "user %d stage %d node %d is null", user.getId(), request.stageId, request.nodeId);
        if (node.getType() != EmergencyTrainingNodeType.MONSTER) {
            Assertion.isTrue(!node.isChallenged(), RPCErrorType.ErrorDataError, "user %d stage %d node %d is not monster, can't challenge again", user.getId(), request.stageId,
                    request.nodeId);
        }
        if (!node.isChallenged()) {
            RewardService.getInstance().pay(user, GlobalType.itemETActionPower.id(), 1);
            node.setChallenged(true);
            EmergencyTrainingActivityService.instance.update(node);
        }
        EmergencyTrainingActivityService.instance.checkAndUseItem(request.gid, request.level, node);
        RPCETChallengeNode.Response resp = new RPCETChallengeNode.Response();
        EmergencyTrainingNodeOperator operator = EmergencyTrainingNodeOperator.wrapNodeOperator(node);
        operator.execute(resp);
        CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
        List<UserEmergencyTrainingItem> items = EmergencyTrainingActivityService.instance.findItem(user.getId(), activityConf.id());
        resp.items = items.stream().map(item -> new Reward(item.getGid(), item.getLevel(), item.getCount())).collect(Collectors.toList());
        return resp;
    }

    @RPCMethodAnnotation
    public RPCETShopBuyItem.Response shopBuyItem(RequestContext context, RPCETShopBuyItem.Request request) {
        UserInfo user = context.getUser();
        EmergencyTrainingActivityConf activityConf = EmergencyTrainingActivityManager.instance.getCurrentConf();
        Assertion.notNull(activityConf, RPCErrorType.ErrorActivityEnded, "user %d activity end.", user.getId());
        UserEmergencyTrainingMap map = EmergencyTrainingActivityService.instance.getOrCreateMap(user.getId(), activityConf.id());
        TrailShopGoods good = map.buyItem(request.stageId, request.nodeId, request.gid, request.level, request.count);
        EmergencyTrainingActivityService.instance.update(map);
        int price = 0;
        if (ConfigManager.getInstance().getTrailItemConfMap().containsKey(good.getReward().getId())) {
            TrailItemConf conf = ConfigManager.getInstance().getTrailItemConfMap().get(request.gid);
            TrailItemLevelConf levelConf = conf.getLevelConf(request.level);
            price = levelConf.getGold();
        } else {
            price = ItemConfManager.getInstance().getItemConf(request.gid).getLevelConf(request.level).getMojo();
        }
        Assertion.isTrue(price > 0, RPCErrorType.ErrorDataError, "item %d level %d error", request.gid, request.level);
        RewardService.getInstance().pay(user, GlobalType.mojo.id(), (int) Math.ceil(good.getDiscount() / 100d * price * request.count));
        RewardService.getInstance().giveReward(user, request.gid, request.count, request.level);
        List<UserEmergencyTrainingItem> items = EmergencyTrainingActivityService.instance.findItem(user.getId(), activityConf.id());
        RPCETShopBuyItem.Response resp = new RPCETShopBuyItem.Response();
        resp.items = items.stream().map(item -> new Reward(item.getGid(), item.getLevel(), item.getCount())).collect(Collectors.toList());
        resp.shop = map.getShopView(request.stageId);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCETUseItem.Response useItem(RequestContext context, RPCETUseItem.Request request) {
        UserInfo user = context.getUser();
        EmergencyTrainingActivityConf activityConf = EmergencyTrainingActivityManager.instance.getCurrentConf();
        Assertion.notNull(activityConf, RPCErrorType.ErrorActivityEnded, "user %d activity end.", user.getId());
        RPCETUseItem.Response response = new RPCETUseItem.Response();
        EmergencyTrainingActivityService.instance.useItem(user, activityConf.id(), request.gid, request.level, request.val1, request.val2, response);
        List<UserEmergencyTrainingItem> items = EmergencyTrainingActivityService.instance.findItem(user.getId(), activityConf.id());
        response.items = items.stream().map(item -> new Reward(item.getGid(), item.getLevel(), item.getCount())).collect(Collectors.toList());
        return response;
    }

    @RPCMethodAnnotation
    public RPCETCureSoldier.Response cureSoldier(RequestContext context, RPCETCureSoldier.Request request) {
        UserInfo user = context.getUser();
        EmergencyTrainingActivityConf activityConf = EmergencyTrainingActivityManager.instance.getCurrentConf();
        Assertion.notNull(activityConf, RPCErrorType.ErrorActivityEnded, "user %d activity end.", user.getId());
        RPCETCureSoldier.Response resp = new RPCETCureSoldier.Response();
        resp.cureSoldiers = GameUtility.convertMapToIntList(EmergencyTrainingArmyService.instance.cureSoldier(user.getId(), activityConf.id(), null));
        UserEmergencyTrainingArmy army = EmergencyTrainingArmyService.instance.findArmy(user.getId(), activityConf.id());
        resp.soldiers = GameUtility.convertMapToIntList(army.getSoldierMap());
        if (!army.getWoundedMap().isEmpty()) {
            resp.wounded = GameUtility.convertMapToIntList(army.getWoundedMap());
            int finishTime = EmergencyTrainingArmyService.instance.calcFinishTime(army.getWoundedMap(), activityConf.getRecruitWarriorTimeRate());
            resp.finishCureTime = (int) ((army.getStartCureTime() + finishTime * Time.Second) / Time.Second);
            resp.minCureTime = Math.min(resp.finishCureTime, (int) ((army.getStartCureTime() + activityConf.getCureCollectPopulation() * Time.Second) / Time.Second));
            resp.startCureTime = (int) (army.getStartCureTime() / Time.Second);
        }
        EmergencyTrainingActivityManager.instance.updateCureSoldierTime(user.getId());
        return resp;
    }

    @RPCMethodAnnotation
    public RPCETCureSpeedUp.Response cureSpeedUp(RequestContext context, RPCETCureSpeedUp.Request request) {
        int rGid = request.gid;
        int rLevel = request.level;
        int rCount = request.count;
        UserInfo user = context.getUser();
        EmergencyTrainingActivityConf activityConf = EmergencyTrainingActivityManager.instance.getCurrentConf();
        Assertion.notNull(activityConf, RPCErrorType.ErrorActivityEnded, "user %d activity end.", user.getId());
        UserEmergencyTrainingArmy army = EmergencyTrainingArmyService.instance.findArmy(user.getId(), activityConf.id());
        Assertion.notNull(army, RPCErrorType.ErrorDataError, "user %d activity %d army null", user.getId(), activityConf.id());
        Assertion.isFalse(army.getWoundedMap().isEmpty(), RPCErrorType.ErrorDataError, "user %d activity %d army wounded is empty", user.getId(), activityConf.id());
        TrailItemConf conf = ConfigManager.getInstance().getTrailItemConfMap().get(rGid);
        TrailItemLevelConf levelConf = conf.getLevelConf(rLevel);
        int time = levelConf.getEffectValue().get(0);
        int rate = activityConf.getRecruitWarriorTimeRate();
        int totalTime = EmergencyTrainingArmyService.instance.calcFinishTime(army.getWoundedMap(), rate);
        int cureTime = (int) ((Time.nowLong() - army.getStartCureTime()) / Time.Second);
        Assertion.isFalse(cureTime >= totalTime, RPCErrorType.ErrorDataError, "user %d cure end", user.getId());
        if (rCount > 1 && cureTime + time * rCount > totalTime) {
            int count = (totalTime - cureTime) % time == 0 ? (totalTime - cureTime) / time : (totalTime - cureTime) / time + 1;
            Assertion.isFalse(rCount > count, RPCErrorType.ErrorETCureItemTooMuch, "user %d item %d level %d only need %d", user.getId(), rGid, rLevel, count);
        }
        RewardService.getInstance().pay(user, rGid, rCount, rLevel);
        RPCETCureSpeedUp.Response resp = new RPCETCureSpeedUp.Response();
        resp.cureSoldiers = GameUtility.convertMapToIntList(EmergencyTrainingArmyService.instance.cureSoldier(user.getId(), activityConf.id(), time * rCount));
        army = EmergencyTrainingArmyService.instance.findArmy(user.getId(), activityConf.id());
        resp.soldiers = GameUtility.convertMapToIntList(army.getSoldierMap());
        if (!army.getWoundedMap().isEmpty()) {
            resp.wounded = GameUtility.convertMapToIntList(army.getWoundedMap());
            int finishTime = EmergencyTrainingArmyService.instance.calcFinishTime(army.getWoundedMap(), activityConf.getRecruitWarriorTimeRate());
            resp.finishCureTime = (int) ((army.getStartCureTime() + finishTime * Time.Second) / Time.Second);
            resp.minCureTime = Math.min(resp.finishCureTime, (int) ((army.getStartCureTime() + activityConf.getCureCollectPopulation() * Time.Second) / Time.Second));
            resp.startCureTime = (int) (army.getStartCureTime() / Time.Second);
        }
        EmergencyTrainingActivityManager.instance.updateCureSoldierTime(user.getId());
        List<UserEmergencyTrainingItem> items = EmergencyTrainingActivityService.instance.findItem(user.getId(), activityConf.id());
        resp.items = items.stream().map(item -> new Reward(item.getGid(), item.getLevel(), item.getCount())).collect(Collectors.toList());
        return resp;
    }

    @RPCMethodAnnotation
    public RPCETQueryBattleReport.Response queryReport(RequestContext context, RPCETQueryBattleReport.Request request) {
        UserInfo user = context.getUser();
        EmergencyTrainingActivityConf activityConf = EmergencyTrainingActivityManager.instance.getCurrentConf();
        Assertion.notNull(activityConf, RPCErrorType.ErrorActivityEnded, "user %d activity end.", user.getId());
        RPCETQueryBattleReport.Response resp = new RPCETQueryBattleReport.Response();
        resp.reports = EmergencyTrainingActivityService.instance.queryReport(user.getId(), activityConf.id(), request.stage);
        return resp;
    }
}
