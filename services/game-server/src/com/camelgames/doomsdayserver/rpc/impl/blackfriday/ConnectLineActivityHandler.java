package com.camelgames.doomsdayserver.rpc.impl.blackfriday;

import java.util.List;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.blackfriday.UserConnectLineData;
import com.camelgames.doomsdayserver.bean.activity.blackfriday.UserConnectLineTaskAct;
import com.camelgames.doomsdayserver.configs.blackfriday.ConnectLineActivityConf;
import com.camelgames.doomsdayserver.configs.blackfriday.ConnectLineLineConf;
import com.camelgames.doomsdayserver.configs.blackfriday.ConnectLineProcessConf;
import com.camelgames.doomsdayserver.configs.blackfriday.ConnectLineTaskConf;
import com.camelgames.doomsdayserver.messagepack.messages.activity.blackfriday.UserConnectLineView;
import com.camelgames.doomsdayserver.messagepack.messages.activity.blackfriday.UserConnectTaskView;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.blackfriday.RPCQueryBlackFridayConnectPanel;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.blackfriday.RPCTakeBlackFridayConnectStarRwd;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.blackfriday.RPCTakeBlackFridayConnectTaskRwd;
import com.camelgames.doomsdayserver.messagepack.messages.view.blackfriday.ViewConnectLineConf;
import com.camelgames.doomsdayserver.messagepack.messages.view.blackfriday.ViewConnectStarRwdConf;
import com.camelgames.doomsdayserver.messagepack.messages.view.blackfriday.ViewConnectTaskConf;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.activity.common.blackfriday.ConnectLineActivityManager;
import com.camelgames.doomsdayserver.service.blackfriday.ConnectLineActivityService;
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
public class ConnectLineActivityHandler {

    @RPCMethodAnnotation
    public RPCQueryBlackFridayConnectPanel.Response queryConnectPanel(RequestContext context, RPCQueryBlackFridayConnectPanel.Request request) {
        UserInfo user = context.getUser();
        RPCQueryBlackFridayConnectPanel.Response resp = new RPCQueryBlackFridayConnectPanel.Response();

        ConnectLineActivityConf actConf = ConnectLineActivityManager.instance.getCurrentActivity();

        Assertion.isTrue(actConf != null, RPCErrorType.ErrorDataError, "user %d , black friday act conf error", user.getId());


        UserConnectLineTaskAct userAct = ConnectLineActivityService.instance.getUserConnectLineAct(user.getId(), actConf);

        UserConnectLineData userLineData = ConnectLineActivityService.instance.getUserConnectLineLine(user.getId(), actConf);

        List<UserConnectTaskView> cvs = Lists.newArrayList();
        int size = userAct.getTasks().size();
        for (int i = 0; i < size; i += 3) {
            UserConnectTaskView v = new UserConnectTaskView();
            v.taskId = userAct.getTasks().get(i);
            v.status = userAct.getTasks().get(i + 1);
            v.curNum = userAct.getTasks().get(i + 2);
            cvs.add(v);
        }

        List<UserConnectLineView> cvls = Lists.newArrayList();
        List<Integer> lines = userLineData.getLineIds();
        int lineSize = lines.size();
        for (int i = 0; i < lineSize; i += 2) {
            UserConnectLineView v = new UserConnectLineView();
            v.lineId = lines.get(i);
            v.status = lines.get(i + 1);

            cvls.add(v);
        }

        List<ViewConnectTaskConf> taskConfs = Lists.newArrayList();
        for (ConnectLineTaskConf taskConf : actConf.getTaskConfList()) {
            ViewConnectTaskConf tc = new ViewConnectTaskConf();
            tc.taskId = taskConf.getId();
            tc.posId = taskConf.getLocation();
            tc.icon = taskConf.getIcon();
            tc.jump = taskConf.getJump();
            tc.taskType = taskConf.getType();
            tc.rwds = taskConf.getRwds();
            tc.requirementNum = taskConf.getRequirement();

            tc.name = actConf.getBase().getl10nText(String.format("%s_t", taskConf.getType()), user.getLanguage());
            tc.desc = actConf.getBase().getl10nText(String.format("%s_d", taskConf.getType()), user.getLanguage());

            taskConfs.add(tc);
        }

        List<ViewConnectLineConf> lineConfs = Lists.newArrayList();
        for (ConnectLineLineConf lineConf : actConf.getLineMap().values()) {
            ViewConnectLineConf tl = new ViewConnectLineConf();
            tl.lineId = lineConf.getId();
            tl.starCount = 1;
            lineConfs.add(tl);

        }

        List<ViewConnectStarRwdConf> starRwdsConfs = Lists.newArrayList();
        for (ConnectLineProcessConf starRwdsConf : actConf.getProcessMap().values()) {
            ViewConnectStarRwdConf tl = new ViewConnectStarRwdConf();
            tl.starNum = starRwdsConf.getNum();
            tl.rwds = starRwdsConf.getRwds();
            starRwdsConfs.add(tl);

        }

        resp.gameType = actConf.getType();
        resp.tasks = taskConfs;
        resp.lines = lineConfs;
        resp.stars = starRwdsConfs;
        resp.userConnectTaskViews = cvs;
        resp.userConnectLineViews = cvls;
        resp.userConnectStarViews = ConnectLineActivityService.instance.checkStarRwds(userLineData, actConf);
        resp.curStage = userAct.getCurStage();
        resp.lastStage = userAct.getLastStage() == 0?userAct.getCurStage():userAct.getLastStage();

        if(userAct.getCurStage() != userAct.getLastStage()) {
            userAct.setLastStage(userAct.getCurStage());
            //下发完成后更新上次的stage值
            ConnectLineActivityService.instance.getStorageManager().update(userAct);
        }


        return resp;
    }


    @RPCMethodAnnotation
    public RPCTakeBlackFridayConnectTaskRwd.Response takeTaskRwd(RequestContext context, RPCTakeBlackFridayConnectTaskRwd.Request request) {
        UserInfo user = context.getUser();
        ConnectLineActivityConf actConf = ConnectLineActivityManager.instance.getCurrentActivity();

        Assertion.isTrue(actConf != null, RPCErrorType.ErrorDataError, "user %d takeTaskRwd, black friday act conf error", user.getId());

        UserConnectLineTaskAct userTask = ConnectLineActivityService.instance.getUserConnectLineAct(user.getId(), actConf);

        Assertion.isTrue(userTask != null, RPCErrorType.ErrorDataError, "user %d takeTaskRwd, black friday user task  error", user.getId());


        List<Integer> takeIds = request.taskIds;

        List<Reward> takeRwds = ConnectLineActivityService.instance.takeTaskReward(takeIds, user, userTask, actConf);

        RPCTakeBlackFridayConnectTaskRwd.Response resp = new RPCTakeBlackFridayConnectTaskRwd.Response();

        resp.rwds = takeRwds;

        return resp;
    }

    @RPCMethodAnnotation
    public RPCTakeBlackFridayConnectStarRwd.Response takeStarRwd(RequestContext context, RPCTakeBlackFridayConnectStarRwd.Request request) {
        UserInfo user = context.getUser();
        ConnectLineActivityConf actConf = ConnectLineActivityManager.instance.getCurrentActivity();

        Assertion.isTrue(actConf != null, RPCErrorType.ErrorDataError, "user %d takeTaskRwd, black friday act conf error", user.getId());

        UserConnectLineData userStar = ConnectLineActivityService.instance.getUserConnectLineLine(user.getId(), actConf);

        Assertion.isTrue(userStar != null, RPCErrorType.ErrorDataError, "user %d takeStarRwd, black friday user star  error", user.getId());
        RPCTakeBlackFridayConnectStarRwd.Response resp = new RPCTakeBlackFridayConnectStarRwd.Response();
        List<Reward> takeRwds = ConnectLineActivityService.instance.takeStarReward(request.num, user, userStar, actConf);
        resp.rwds = takeRwds;
        return resp;
    }
}
