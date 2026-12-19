package com.camelgames.doomsdayserver.rpc.impl;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.ServerEnums.WorldMissionType;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserInfoExt;
import com.camelgames.doomsdayserver.bean.UserStageTaskNew;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.StageTaskConf;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGuideStageTask;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCQueryStageTask;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCRewardStageTask;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewStageTask;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.AccountExtService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.UserStageTaskService;
import com.camelgames.doomsdayserver.service.WorldStageService;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.utils.StringUtil;
import com.camelgames.rpc.RPCErrorType;
import com.google.common.collect.Lists;

import java.util.List;

@RPCAnnotation
public class UserStageTaskHandler {

    @RPCMethodAnnotation
    public RPCQueryStageTask.Response queryStageTask(RequestContext context, RPCQueryStageTask.Request request) {
        UserInfo user = context.getUser();
        List<UserStageTaskNew> tasks = UserStageTaskService.instance.findCurrentGroupTask(user.getId());
        Assertion.isTrue(tasks.size() > 0, RPCErrorType.ErrorDataError, "user %d has no stage task", user.getId());

        boolean groupFinish = true;
        int groupId = 0;
        List<ViewStageTask> views = Lists.newArrayList();
        List<Reward> groupRewards = Lists.newArrayList();
        int unlockLevel = 0;
        int tutorialIndex = AccountExtService.instance.getUserTutorialIndex(user.getId());
        for (UserStageTaskNew task : tasks) {
            StageTaskConf conf = ConfigManager.getInstance().getStageTaskConfMap(tutorialIndex).get(task.getTaskId());
            if (conf == null) {
                continue;
            }
            ViewStageTask view = new ViewStageTask();
            view.taskId = task.getTaskId();
            view.current = Math.min(task.getCurrentValue(), conf.getTargetCount());
            view.target = (long) conf.getTargetCount();
            view.status = 0;
            if (task.isComplete(conf.getTargetCount())) {
                view.status = 1;
            } else {
                groupFinish = false;
            }
            if (task.isTaskRewards()) {
                view.status = 2;
                view.current = (long) conf.getTargetCount();
            }
            view.taskRewards = conf.getTaskRewards();
            view.guide = conf.getGuide();
            if (task.isComplete(conf.getTargetCount()) || task.isTaskRewards() || StringUtil.isNullOrTrimEmpty(conf.getGuide())) {
                view.guide = null;
            }
            view.processType = conf.getRequireType();
            view.targetGid = conf.getTargetGid();
            view.targetLevel = conf.getTargetLevel();
            views.add(view);

            groupId = task.getGroupId();
            groupRewards.addAll(conf.getGroupRewards());
            unlockLevel = conf.getCityLevel();
        }

        UserStageTaskService.instance.tryUpdateStageTaskFlag(user.getId());

        RPCQueryStageTask.Response resp = new RPCQueryStageTask.Response();
        resp.groupId = groupId;
        resp.tasks = views;
        resp.groupRewards = RewardUtil.combine(groupRewards);
        resp.groupFinish = groupFinish;
        resp.unlockLevel = unlockLevel;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCRewardStageTask.Response rewardStageTask(RequestContext context, RPCRewardStageTask.Request request) {
        UserInfo user = context.getUser();

        List<Reward> list = Lists.newArrayList();
        List<UserStageTaskNew> tasks = UserStageTaskService.instance.findCurrentGroupTask(user.getId());
        for (UserStageTaskNew task : tasks) {
            Assertion.isTrue(task.getGroupId() == request.groupId, RPCErrorType.ErrorDataError, "user %d current group is %d not %d", user.getId(), task.getGroupId(), request.groupId);
        }
        int tutorialIndex = AccountExtService.instance.getUserTutorialIndex(user.getId());
        if (request.taskId == 0) {
            for (UserStageTaskNew task : tasks) {
                StageTaskConf conf = ConfigManager.getInstance().getStageTaskConfMap(tutorialIndex).get(task.getTaskId());
                if (conf == null) {
                    continue;
                }
                Assertion.isTrue(task.isComplete(conf.getTargetCount()), RPCErrorType.ErrorDataError, "user %d task %d is not complete", user.getId(), task.getId());

                if (!task.isGroupRewards()) {
                    task.setGroupRewards(true);
                    task.setGuide(true);
                    UserStageTaskService.instance.updateTask(task);
                    list.addAll(conf.getGroupRewards());
                }
            }
            UserStageTaskService.instance.openNextGroupTask(user.getId());
        } else if(request.taskId == -1){//一键领取
            for (UserStageTaskNew task : tasks) {
                StageTaskConf conf = ConfigManager.getInstance().getStageTaskConfMap(tutorialIndex).get(task.getTaskId());
                if (conf == null) {
                    continue;
                }
                if(!task.isComplete(conf.getTargetCount())){
                    continue;
                }
                if(task.isTaskRewards()){
                    continue;
                }
                task.setTaskRewards(true);
                task.setGuide(true);
                UserStageTaskService.instance.updateTask(task);

                list.addAll(conf.getTaskRewards());
            }
        }else {
            for (UserStageTaskNew task : tasks) {
                if (task.getTaskId() == request.taskId) {
                    StageTaskConf conf = ConfigManager.getInstance().getStageTaskConfMap(tutorialIndex).get(task.getTaskId());
                    if (conf == null) {
                        continue;
                    }
                    Assertion.isTrue(task.isComplete(conf.getTargetCount()), RPCErrorType.ErrorDataError, "user %d task %d is not complete", user.getId(), task.getId());
                    Assertion.isFalse(task.isTaskRewards(), RPCErrorType.ErrorDataError, "user %d task %d is rewarded", user.getId(), task.getId());
                    task.setTaskRewards(true);
                    task.setGuide(true);
                    UserStageTaskService.instance.updateTask(task);

                    list.addAll(conf.getTaskRewards());
                }
            }
        }

        list = RewardUtil.combine(list);
        RewardService.getInstance().giveRewards(user, list);

        UserStageTaskService.instance.tryUpdateStageTaskFlag(user.getId());
        
        for (UserStageTaskNew task : tasks) {
            if(task.getGroupId() == WorldMissionType.completeStageTask.getLevel() && task.isGroupRewards()){
                WorldStageService.instance.recordCompleteStageTask(WorldMissionType.completeStageTask, 1);
                break;
            }
        }

        RPCRewardStageTask.Response resp = new RPCRewardStageTask.Response();
        resp.rewards = list;
        return resp;
    }

    @RPCMethodAnnotation
    public void guideStageTask(RequestContext context, RPCGuideStageTask.Request request) {
        UserInfo user = context.getUser();
        List<UserStageTaskNew> tasks = UserStageTaskService.instance.findStageTaskNews(user.getId());
        for (UserStageTaskNew task : tasks) {
            if (task.getTaskId() == request.taskId) {
                task.setGuide(true);
                UserStageTaskService.instance.updateTask(task);
            }
        }
    }

}
