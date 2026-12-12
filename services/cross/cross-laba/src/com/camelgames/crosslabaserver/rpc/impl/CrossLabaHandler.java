package com.camelgames.crosslabaserver.rpc.impl;

import com.camelgames.Assertion;
import com.camelgames.crosslabaserver.rpc.RPCAnnotation;
import com.camelgames.crosslabaserver.rpc.RPCMethodAnnotation;
import com.camelgames.crosslabaserver.rpc.RequestContext;
import com.camelgames.crosslabaserver.service.CrossLabaService;
import com.camelgames.crosslabaserver.world.WorldLabaAct;
import com.camelgames.crosslabaserver.world.WorldLabaActManager;
import com.camelgames.crosslabaserver.world.WorldLabaServerManager;
import com.camelgames.crosslabaserver.world.WorldLabaUser;
import com.camelgames.crosslabaserver.world.WorldLabaUserManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.activity.common.CrossLabaActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.CrossLabaActivityConf.CrossLabaConf;
import com.camelgames.doomsdayserver.bean.activity.common.CrossLabaActivityConf.CrossLabaGroupConf;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.crosslaba.bean.CrossLabaActInfo;
import com.camelgames.doomsdayserver.crosslaba.bean.CrossLabaActUser;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCCheckServerStatus;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetLabaActivityData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPlayLaba;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCCrossServerHeartBeat;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLabaPlayDada;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;

@RPCAnnotation
public class CrossLabaHandler {

    @RPCMethodAnnotation(auth = false)
    public RPCCrossServerHeartBeat.Response crossHeartBeat(RequestContext context, RPCCrossServerHeartBeat.Request request) {
        WorldLabaServerManager.getInstance().setOnline(request.fromServerId, context.getIoSession());
        RPCCrossServerHeartBeat.Response response = new RPCCrossServerHeartBeat.Response();
        response.serverId = ConstantConfig.server_id;
        response.connectorId = request.connectorId;
        return response;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCCheckServerStatus.Response checkServerStatus(RequestContext content, RPCCheckServerStatus.Request request) {
        RPCCheckServerStatus.Response response = new RPCCheckServerStatus.Response();
        response.statusOK = true;
        response.gameServerId = ConstantConfig.server_id;
        return response;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCGetLabaActivityData.Response getLabaActivityData(RequestContext context, RPCGetLabaActivityData.Request request) {
        CrossLabaService.instance.updateAlliUserData(request.viewAlli, request.viewUser);

        WorldLabaUser user = WorldLabaUserManager.getInstance().getUserRead(request.userId);

        CrossLabaActivityConf actConf = WorldLabaActManager.getIntance().getConf(request.activityId);    
        Assertion.notNull(actConf, RPCErrorType.ErrorDataError, "user %d act is null", user.getId());

        CrossLabaGroupConf groupConf = actConf.getGroupMap().get(request.groupId);
        Assertion.notNull(groupConf, RPCErrorType.ErrorDataError, "user %d act group %d is null", user.getId(), request.groupId);

        CrossLabaActInfo labaActivity = CrossLabaService.instance.findActInfo(actConf.getId(), groupConf.getGroupId());
        Assertion.notNull(labaActivity, RPCErrorType.ErrorDataError, "user %d laba activity data is null", user.getId());

        CrossLabaActUser userData = CrossLabaService.instance.findActUser(user.getId(), actConf.getId(), groupConf.getGroupId());
        if (userData == null) {
            userData = new CrossLabaActUser();
            userData.setUserId(user.getId());
            userData.setActivityId(actConf.getId());
            userData.setGroupId(groupConf.getGroupId());
            CrossLabaService.instance.createActUser(userData);
        } else {
            if (!GameUtility.isIntTimeSameDate(userData.getLastTime(), Time.nowInt())) {
                userData.setDayCount(0);
                CrossLabaService.instance.updateActUser(userData);
            }
        }
        RPCGetLabaActivityData.Response resp = new RPCGetLabaActivityData.Response();
        resp.dayPlayMaxCount = actConf.getDayPlayMaxCount();
        resp.gid = actConf.getGid();
        resp.payMojo = actConf.getPayMojo();
        resp.payCount = actConf.getPayCount();
        resp.openLevel = actConf.getOpenLevel();
        for (CrossLabaConf c : actConf.getLabaList()) {
            resp.pool.add(new Reward(c.getGid(), c.getLevel(), c.getCount()));
            resp.poolGS.add(c.getGid());
            resp.poolGS.add(c.getLevel());
            resp.poolGS.add(c.getCount());
        }
        resp.userData = CrossLabaService.instance.getLabaUserDataView(user.getId(), actConf.getId(), groupConf.getGroupId(), null);
        resp.innerReq = request;
        resp.userId = request.userId;
        resp.probShow = actConf.getProbShow(user.getLanguage());
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCPlayLaba.Response playLaba(RequestContext context, RPCPlayLaba.Request request) {
        CrossLabaService.instance.updateAlliUserData(request.viewAlli, request.viewUser);
        RPCPlayLaba.Response resp = new RPCPlayLaba.Response();
        WorldLabaUser user = WorldLabaUserManager.getInstance().getUserRead(request.userId);
        WorldLabaAct act = WorldLabaActManager.getIntance().getActWrite(request.activityId);
        CrossLabaActivityConf actConf = WorldLabaActManager.getIntance().getConf(request.activityId);
        Assertion.notNull(actConf, RPCErrorType.ErrorDataError, "user %d act is null", user.getId());

        CrossLabaGroupConf groupConf = actConf.getGroupMap().get(request.groupId);
        Assertion.notNull(groupConf, RPCErrorType.ErrorDataError, "user %d act group %d is null", user.getId(), request.groupId);

        CrossLabaActInfo labaActivity = CrossLabaService.instance.findActInfo(actConf.getId(), request.groupId);
        Assertion.notNull(labaActivity, RPCErrorType.ErrorDataError, "user %d laba activity data is null", user.getId());

        ViewLabaPlayDada rewardData = CrossLabaService.instance.playLaba(user, actConf.getId(), groupConf.getGroupId(), request.useMojo, resp, request.mojo, request.itemCnt);

        resp.reward_count = rewardData.count;
        resp.reward = rewardData.reward;
        if (rewardData.reward != null && (resp.reward.getId() == GlobalType.labaGemAward.getId() || resp.reward.getId() == GlobalType.freeMojo.getId())) {
            CrossLabaActUser userData = CrossLabaService.instance.findActUser(user.getId(), actConf.getId(), groupConf.getGroupId());
            resp.userData = CrossLabaService.instance.getLabaUserDataView(user.getId(), actConf.getId(), groupConf.getGroupId(), userData);
        } else {
            resp.userData = CrossLabaService.instance.getLabaUserDataView(user.getId(), actConf.getId(), groupConf.getGroupId(), null);
        }
        resp.innerReq = request;
        resp.userId = request.userId;
        if (resp.reward != null) {
            resp.rewardGS.add(resp.reward.getId());
            resp.rewardGS.add(resp.reward.getLevel());
            resp.rewardGS.add(resp.reward.getCount());
        }
        return resp;
    }

}
