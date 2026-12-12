package com.camelgames.doomsdayserver.rpc.impl.blackfriday;

import java.util.List;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.blackfriday.UserBigHitAct;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.blackfriday.BigHitActivityConf;
import com.camelgames.doomsdayserver.configs.blackfriday.BigHitTaskConf;
import com.camelgames.doomsdayserver.messagepack.messages.activity.blackfriday.UserBigHitTaskView;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.blackfriday.RPCDoBigHit;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.blackfriday.RPCExchageBigHitMojo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.blackfriday.RPCQueryBigHitPanel;
import com.camelgames.doomsdayserver.messagepack.messages.view.blackfriday.ViewBigHitTaskConf;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.ActivityTipService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.activity.common.blackfriday.BigHitActivityManager;
import com.camelgames.doomsdayserver.service.blackfriday.BigHitActivityService;
import com.camelgames.rpc.RPCErrorType;
import com.google.common.collect.Lists;

/**
 * @ClassName BlackFridayHandler
 * @BelongPackage com.camelgames.doomsdayserver.rpc.impl.blackfriday
 * @Description: 黑五消息处理器
 * @Copyright 2020 CamelGame
 * @Author: ChenYongcun@camel4u.com
 * @Date: 2021/10/12
 * @Version V1.1.0
 */
@RPCAnnotation
public class BigHitActivityHandler {

    @RPCMethodAnnotation
    public RPCQueryBigHitPanel.Response queryBigHitPanel(RequestContext context, RPCQueryBigHitPanel.Request request) {
        UserInfo user = context.getUser();
        RPCQueryBigHitPanel.Response resp = new RPCQueryBigHitPanel.Response();

        BigHitActivityConf actConf = BigHitActivityManager.instance.getCurrentActivity();

        Assertion.isTrue(actConf != null, RPCErrorType.ErrorDataError, "user %d , big hit act conf error", user.getId());


        UserBigHitAct userAct = BigHitActivityService.instance.getUserAct(user.getId(), actConf);


        List<UserBigHitTaskView> cvs = Lists.newArrayList();
        int size = userAct.getTasks().size();
        for (int i = 0; i < size; i += 3) {
            UserBigHitTaskView v = new UserBigHitTaskView();
            v.taskId = userAct.getTasks().get(i);
            v.status = userAct.getTasks().get(i + 1);
            v.curNum = userAct.getTasks().get(i + 2);
            cvs.add(v);
        }

        resp.userTasks = cvs;


        List<ViewBigHitTaskConf> taskConfs = Lists.newArrayList();
        for (BigHitTaskConf taskConf : actConf.getTaskMap().values()) {
            ViewBigHitTaskConf tc = new ViewBigHitTaskConf();
            tc.taskId = taskConf.getId();
            tc.jump = taskConf.getJump();
            tc.taskType = taskConf.getType();
            tc.requirementNum = taskConf.getRequirement();

            tc.desc = actConf.getBase().getl10nText(String.format("%s", taskConf.getType()), user.getLanguage());

            taskConfs.add(tc);
        }

        resp.tasks = taskConfs;

        resp.buyStatus = userAct.getBuyStatus();
        resp.baseMojo = actConf.getBaseMojo();
        resp.hitMojo = userAct.getHitMojo() == 0 ? resp.baseMojo : userAct.getHitMojo();
        resp.takeRewardStatus = userAct.getTakeRewardStatus();

        resp.bigHitBroadcasts = BigHitActivityService.instance.getRecentTs(actConf.getBase().getId(), actConf.getGroupId());
        return resp;
    }

    @RPCMethodAnnotation
    public RPCDoBigHit.Response doBigHit(RequestContext context, RPCDoBigHit.Request request) {
        UserInfo user = context.getUser();
        RPCDoBigHit.Response resp = new RPCDoBigHit.Response();

        BigHitActivityConf actConf = BigHitActivityManager.instance.getCurrentActivity();
        Assertion.isTrue(actConf != null, RPCErrorType.ErrorDataError, "user %d , big hit act conf error", user.getId());

        UserBigHitAct userAct = BigHitActivityService.instance.getUserAct(user.getId(), actConf);
        Assertion.isTrue(userAct != null, RPCErrorType.ErrorDataError, "black friday big hit uid:%d, task is null", user.getId());

        int changeMojo = BigHitActivityService.instance.doHit(request.taskId, user, actConf, userAct);
        resp.mojoNum = changeMojo;

        CommonResponse.getMessage(user.getId()).getUpdate().actTips = ActivityTipService.getTips(user.getId());

        return resp;
    }


    @RPCMethodAnnotation
    public RPCExchageBigHitMojo.Response exchange(RequestContext context, RPCExchageBigHitMojo.Request request) {
        UserInfo user = context.getUser();
        RPCExchageBigHitMojo.Response resp = new RPCExchageBigHitMojo.Response();

        BigHitActivityConf actConf = BigHitActivityManager.instance.getCurrentActivity();
        Assertion.isTrue(actConf != null, RPCErrorType.ErrorDataError, "user %d , big hit act conf error", user.getId());

        UserBigHitAct userAct = BigHitActivityService.instance.getUserAct(user.getId(), actConf);
        Assertion.isTrue(userAct.getTakeRewardStatus() == GameEnums.BigHitTakeState.notTake.id(), RPCErrorType.ErrorDataError, "black friday big hit no thing to get :Uid:%d, status:%d",
                user.getId(), userAct.getTakeRewardStatus());

        Assertion.isTrue(userAct.getBuyStatus() == GameEnums.BlackFridayBuyState.alreadyBuy.id(), RPCErrorType.ErrorDataError, "black friday big hit not buy act :Uid:%d, status:%d",
                user.getId(), userAct.getBuyStatus());

        List<Reward> exchangeRewards = Lists.newArrayList();
        exchangeRewards.add(new Reward(GlobalType.freeMojo.id(), 0, userAct.getHitMojo()));
        RewardService.getInstance().giveRewards(user, exchangeRewards);

        userAct.setTakeRewardStatus(GameEnums.BigHitTakeState.taked.id());
        BigHitActivityService.instance.updateUserAct(userAct);

        CommonResponse.getMessage(user.getId()).getUpdate().actTips = ActivityTipService.getTips(user.getId());
        resp.rwds = exchangeRewards;
        return resp;
    }


}
