package com.camelgames.doomsdayserver.rpc.impl;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.common.NewBattlePassActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.NewBattlePassActivityConf.NewBattlePassTaskConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserNewBattlePassActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserNewBattlePassTask;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCQueryNewBattlePassActivity;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCTakeNewBattlePassReward;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewNewBattlePassTask;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.ActivityTipService;
import com.camelgames.doomsdayserver.service.NewBattlePassService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.activity.common.NewBattlePassActivityManager;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;

import java.util.ArrayList;
import java.util.List;

@RPCAnnotation
public class NewBattlePassHandler {

    @RPCMethodAnnotation
    public RPCQueryNewBattlePassActivity.Response queryNewBattlePassActivity(RequestContext context, RPCQueryNewBattlePassActivity.Request request) {
        NewBattlePassActivityConf conf = NewBattlePassActivityManager.instance.getActivity(request.id);
        Assertion.isTrue(conf != null, RPCErrorType.ErrorActivityNoExists, "can not find new battle pass activity %id!",request.id);
        UserInfo user = context.getUser();

        UserNewBattlePassActivity userBattlePass = NewBattlePassService.instance.findUserNewBattlePass(user.getId(), request.id);
        RPCQueryNewBattlePassActivity.Response response = new RPCQueryNewBattlePassActivity.Response();
        if (userBattlePass == null) {
            return response;
        }
        response.newBattlePass = userBattlePass.isBuyBattlePass();
        response.tasks = NewBattlePassService.instance.createTaskViews(user, conf);
        if (!response.newBattlePass) {
            int finishCount = 0;
            for (ViewNewBattlePassTask t : response.tasks) {
                if (t.finish) {
                    finishCount++;
                }
            }
            int notifyCount = GlobalConf.instance.computeNoviceBPNotifyTaskCount(finishCount);
            if (notifyCount > 0 && userBattlePass.getNotifyTaskCount() < notifyCount) {
                userBattlePass.setNotifyTaskCount(notifyCount);
                NewBattlePassService.instance.update(userBattlePass);
                response.needNotify = true;
            }
        }
        return response;
    }

    @RPCMethodAnnotation
    public RPCTakeNewBattlePassReward.Response takeNewBattlePassReward(RequestContext context, RPCTakeNewBattlePassReward.Request request) {
        RPCTakeNewBattlePassReward.Response response = new RPCTakeNewBattlePassReward.Response();
        NewBattlePassActivityConf conf = NewBattlePassActivityManager.instance.getActivity(request.id);
        Assertion.isTrue(conf != null, RPCErrorType.ErrorActivityNoExists, "can not find new battle pass activity %id!",request.id);
        UserInfo user = context.getUser();
        MapNodeManager.getInstance().lockUser(user.getId());

        NewBattlePassTaskConf taskConf = conf.getTaskMap().get(request.taskId);
        Assertion.isTrue(taskConf != null, RPCErrorType.ErrorActivityNoExists, "can not find newbp task id %d!",request.taskId);
        UserNewBattlePassTask task = NewBattlePassService.instance.findUserNewBattlePassTask(user.getId(), request.id, request.taskId);
        Assertion.isTrue(task.isFinish(), RPCErrorType.ErrorDataError, "user %d current nbptask is finish activityid %d taskid %d", user.getId(), request.id, request.taskId);
        Assertion.isTrue(task.getCurVal() >= taskConf.getTargetCount(), RPCErrorType.ErrorDataError, "user %d nbp task %d is not complete", user.getId(), task.getId());

        List<Reward> commonRewards = null;
        List<Reward> seniorRewards = null;
        UserNewBattlePassActivity userNewBattlePassActivity = NewBattlePassService.instance.findUserNewBattlePass(user.getId(), request.id);
        if (userNewBattlePassActivity == null) {
            return response;
        }
        if(!task.isCommonReward()){
            commonRewards = new ArrayList<>(taskConf.getReward_1());
            task.setCommonReward(true);
            task.setCommonRewardTime(Time.nowLong());
        }
        if(!task.isSeniorReward() && userNewBattlePassActivity.isBuyBattlePass()){
            seniorRewards = new ArrayList<>(taskConf.getReward_2());
            task.setSeniorReward(true);
            task.setSeniorRewardTime(Time.nowLong());
        }
        Assertion.isTrue(commonRewards != null || seniorRewards != null, RPCErrorType.ErrorDataError, "user %d nbp task %d is no rewards", user.getId(),
                task.getId());
        if (commonRewards != null) {
            RewardService.getInstance().giveRewards(user, commonRewards);
        }
        if (seniorRewards != null) {
            RewardService.getInstance().giveRewards(user, seniorRewards);
        }
        NewBattlePassService.instance.update(task);
        CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());

        response.commonRewards = commonRewards;
        response.seniorRewards = seniorRewards;

        response.finish = task.isFinish();
        if(!response.finish){
            response.commonReward = false;
            response.seniorReward = false;
        }else{
            response.commonReward = !task.isCommonReward();
            if(!userNewBattlePassActivity.isBuyBattlePass()){
                response.seniorReward = false;
            }else{
                response.commonReward = !task.isSeniorReward();
            }
        }
        return response;
    }

}
