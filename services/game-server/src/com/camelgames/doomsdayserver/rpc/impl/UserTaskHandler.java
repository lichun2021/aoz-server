package com.camelgames.doomsdayserver.rpc.impl;

import java.util.List;
import java.util.Map;
import java.util.Set;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.TaskStatus;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserTask;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.UserTaskConf;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetRandomTaskCycleReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetRandomTaskReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGuideUserTask;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCRewardUserTask;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTask;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.RandomTaskService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.UserTaskService;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.google.common.collect.Sets;

@RPCAnnotation
public class UserTaskHandler {

    @RPCMethodAnnotation
    public RPCRewardUserTask.Response rewardUserTask(RequestContext context, RPCRewardUserTask.Request request) {
        UserInfo user = context.getUser();

        Set<ViewTask> oldTasks = UserTaskService.instance.getNotifyTask(user.getId());

        int taskId = request.gid;
        Map<Integer, UserTaskConf> taskMap = ConfigManager.getInstance().getUserTaskConfMap();

        UserTaskConf conf = taskMap.get(taskId);
        Assertion.notNull(conf, RPCErrorType.ErrorDataError, "UserTaskConf config error, user task %d not exist", taskId);

        UserTask curTask = UserTaskService.instance.findLine(user.getId(), conf.getTaskLine());
        Assertion.notNull(curTask, RPCErrorType.ErrorDataError, "user %d , line %d  not exist", user.getId(), conf.getTaskLine());

        if (curTask.getTasks().containsKey(taskId) && curTask.getTasks().get(taskId) == TaskStatus.rewarded.id()) {
            throw RPCExceptions.error(RPCErrorType.ErrorUserTaskAlreadyReward, "user %d , line %d , id %d , status %s , not in %s", user.getId(), curTask.getLine(), taskId, TaskStatus.rewarded,
                    TaskStatus.unRewarded);
        } else {
            if (curTask.getTarget() < conf.getTargetCount()) {
                throw RPCExceptions.error(RPCErrorType.ErrorDataError);
            }
        }

        curTask.getTasks().put(taskId, TaskStatus.rewarded.id());
        UserTaskService.instance.update(curTask);

        RewardService.getInstance().giveRewards(user, conf.getRewards());

        Set<ViewTask> newTasks = UserTaskService.instance.getNotifyTask(user.getId());

        CommonResponse.addDeleteView(user.getId(), ViewTask.class, taskId);

        Set<ViewTask> updateTasks = Sets.difference(newTasks, oldTasks);
        for (ViewTask vt : updateTasks) {
            CommonResponse.addUpdateView(user.getId(), vt);
        }

        UserTaskService.instance.updateRecommendTask(user.getId());

        RPCRewardUserTask.Response resp = new RPCRewardUserTask.Response();
        resp.items = conf.getRewards();
        resp.success = true;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCGuideUserTask.Response guideUserTask(RequestContext context, RPCGuideUserTask.Request request) {
        UserInfo user = context.getUser();
        RPCGuideUserTask.Response msg = new RPCGuideUserTask.Response();
        msg.x = MapNode.idToX(user.getCityNodeId());
        msg.y = MapNode.idToY(user.getCityNodeId());
        return msg;
    }

    @RPCMethodAnnotation
    public RPCGetRandomTaskReward.Response rewardUserRandomTask(RequestContext context, RPCGetRandomTaskReward.Request request) {
        UserInfo user = context.getUser();
        List<Reward> rewards = RandomTaskService.instance.giveTaskItmeReward(user, request.taskId);
        CommonResponse.getMessage(user.getId()).getUpdate().randomTask = RandomTaskService.instance.createUserRandomTaskView(user.getId());

        RPCGetRandomTaskReward.Response resp = new RPCGetRandomTaskReward.Response();
        resp.rewards = rewards;
        resp.success = true;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCGetRandomTaskCycleReward.Response rewardUserRandomTaskCycle(RequestContext context, RPCGetRandomTaskCycleReward.Request request) {
        UserInfo user = context.getUser();
        List<Reward> rewards = RandomTaskService.instance.giveCycleReward(user);
        CommonResponse.getMessage(user.getId()).getUpdate().randomTask = RandomTaskService.instance.createUserRandomTaskView(user.getId());
        RPCGetRandomTaskCycleReward.Response resp = new RPCGetRandomTaskCycleReward.Response();
        resp.rewards = rewards;
        resp.success = true;
        return resp;
    }
}
