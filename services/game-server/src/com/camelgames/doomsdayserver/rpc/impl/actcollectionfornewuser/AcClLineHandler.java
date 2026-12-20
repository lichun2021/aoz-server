package com.camelgames.doomsdayserver.rpc.impl.actcollectionfornewuser;

import java.util.List;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.actcollectionfornewuser.UserAcClLineData;
import com.camelgames.doomsdayserver.bean.activity.actcollectionfornewuser.UserAcClTaskAct;
import com.camelgames.doomsdayserver.configs.actcollectionfornewuser.AcClActivityConf;
import com.camelgames.doomsdayserver.configs.actcollectionfornewuser.AcClLineConf;
import com.camelgames.doomsdayserver.configs.actcollectionfornewuser.AcClProcessConf;
import com.camelgames.doomsdayserver.configs.actcollectionfornewuser.AcClTaskConf;
import com.camelgames.doomsdayserver.messagepack.messages.activity.blackfriday.UserConnectLineView;
import com.camelgames.doomsdayserver.messagepack.messages.activity.blackfriday.UserConnectTaskView;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.actcollectionfornewuser.RPCAcQueryConnectPanel;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.actcollectionfornewuser.RPCAcTakeConnectStarRwd;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.actcollectionfornewuser.RPCAcTakeConnectTaskRwd;
import com.camelgames.doomsdayserver.messagepack.messages.view.blackfriday.ViewConnectLineConf;
import com.camelgames.doomsdayserver.messagepack.messages.view.blackfriday.ViewConnectStarRwdConf;
import com.camelgames.doomsdayserver.messagepack.messages.view.blackfriday.ViewConnectTaskConf;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.actcollectionfornewuser.AcClActivityService;
import com.camelgames.doomsdayserver.service.activity.common.actcollectionfornewuser.AcClActivityManager;
import com.camelgames.rpc.RPCErrorType;
import com.google.common.collect.Lists;


@RPCAnnotation
public class AcClLineHandler {

   @RPCMethodAnnotation
    public RPCAcQueryConnectPanel.Response queryConnectPanel(RequestContext context, RPCAcQueryConnectPanel.Request request) {
        UserInfo user = context.getUser();
       RPCAcQueryConnectPanel.Response resp = new RPCAcQueryConnectPanel.Response();

       AcClActivityConf actConf = AcClActivityService.instance.periodFor(user.getId());

        Assertion.isTrue(actConf != null, RPCErrorType.ErrorDataError, "user %d , act collection connect line act conf error", user.getId());


        UserAcClTaskAct userAct = AcClActivityService.instance.getUserConnectLineAct(user.getId(), actConf);

        UserAcClLineData userLineData = AcClActivityService.instance.getUserConnectLineLine(user.getId(), actConf);

        Assertion.isTrue(AcClActivityService.active(userAct, actConf) && userLineData != null,
                RPCErrorType.ErrorDataError, "Connect activity unavailable");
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
        for (AcClTaskConf taskConf : actConf.getTaskConfList()) {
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
        for (AcClLineConf lineConf : actConf.getLineMap().values()) {
            ViewConnectLineConf tl = new ViewConnectLineConf();
            tl.lineId = lineConf.getId();
            tl.starCount = 1;
            lineConfs.add(tl);

        }

        List<ViewConnectStarRwdConf> starRwdsConfs = Lists.newArrayList();
        for (AcClProcessConf starRwdsConf : actConf.getProcessMap().values()) {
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
        resp.userConnectStarViews = AcClActivityService.instance.checkStarRwds(userLineData, actConf);
        resp.curStage = userAct.getCurStage();
        resp.lastStage = userAct.getLastStage() == 0?userAct.getCurStage():userAct.getLastStage();

        return resp;
    }


    @RPCMethodAnnotation
    public RPCAcTakeConnectTaskRwd.Response takeTaskRwd(RequestContext context, RPCAcTakeConnectTaskRwd.Request request) {
        UserInfo user = context.getUser();
        AcClActivityConf actConf = AcClActivityService.instance.periodFor(user.getId());

        Assertion.isTrue(actConf != null, RPCErrorType.ErrorDataError, "user %d takeTaskRwd, act collection connect line act conf error", user.getId());

        UserAcClTaskAct userTask = AcClActivityService.instance.getUserConnectLineAct(user.getId(), actConf);

        Assertion.isTrue(userTask != null, RPCErrorType.ErrorDataError, "user %d takeTaskRwd, act collection connect line user task  error", user.getId());


        List<Integer> takeIds = request.taskIds;

        List<Reward> takeRwds = AcClActivityService.instance.takeTaskReward(takeIds, user, userTask, actConf);

        RPCAcTakeConnectTaskRwd.Response resp = new RPCAcTakeConnectTaskRwd.Response();

        resp.rwds = takeRwds;

        return resp;
    }

    @RPCMethodAnnotation
    public RPCAcTakeConnectStarRwd.Response takeStarRwd(RequestContext context, RPCAcTakeConnectStarRwd.Request request) {
        UserInfo user = context.getUser();
        AcClActivityConf actConf = AcClActivityService.instance.periodFor(user.getId());

        Assertion.isTrue(actConf != null, RPCErrorType.ErrorDataError, "user %d takeTaskRwd, act collection connect line act conf error", user.getId());

        Assertion.isTrue(request != null && request.num != null, RPCErrorType.ErrorDataError, "Missing star tier");
        RPCAcTakeConnectStarRwd.Response resp = new RPCAcTakeConnectStarRwd.Response();
        List<Reward> takeRwds = AcClActivityService.instance.takeStarReward(request.num, user, actConf);
        resp.rwds = takeRwds;
        return resp;
    }
}
