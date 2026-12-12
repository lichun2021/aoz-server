package com.camelgames.doomsdayserver.crosslaba;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.common.CrossLabaActivityConf;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.cross.client.CrossServerProxy;
import com.camelgames.doomsdayserver.crosslaba.bean.CrossLabaActInfo;
import com.camelgames.doomsdayserver.legendwar.LegendWarService;
import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetLabaActivityData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPlayLaba;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.AlliBattleService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.activity.common.CrossLabaActivityManager;
import com.camelgames.doomsdayserver.service.items.ItemService;
import com.camelgames.doomsdayserver.world.WorldMessageManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;

public class CrossLabaRouter {

    public static RPCGetLabaActivityData.Response getLabaActivityData(RequestContext context, RPCGetLabaActivityData.Request request) {
        UserInfo user = context.getUser();
        request.viewAlli = LegendWarService.instance.createLegendAlliInfo(user.getAllianceId());
        request.viewUser = LegendWarService.instance.createLegendUserInfo(user.getId());
        CrossLabaActivityConf conf = CrossLabaActivityManager.instance.getActById(request.activityId);
        Assertion.notNull(conf, RPCErrorType.ErrorDataError, "user %d activity_id="+request.activityId+" crossLaba conf is null", user.getId());
        CrossLabaActInfo info = CrossLabaDataManager.instance.findCrossLabaActInfo(request.activityId);
        Assertion.notNull(info, RPCErrorType.ErrorDataError, "user %d act is null", user.getId());
        request.groupId = info.getGroupId();
        request.toServerId = info.getBattleServerId();
        routeToBattleSvr(context.getUser(), request);
        RPCGetLabaActivityData.Response resp = new RPCGetLabaActivityData.Response();
        resp.dropResp = true;
        return resp;
    }

    public static RPCPlayLaba.Response playLaba(RequestContext context, RPCPlayLaba.Request request) {
        CrossLabaActivityConf actConf = CrossLabaActivityManager.instance.getActById(request.activityId);
        UserInfo user = context.getUser();
        request.viewAlli = LegendWarService.instance.createLegendAlliInfo(user.getAllianceId());
        request.viewUser = LegendWarService.instance.createLegendUserInfo(user.getId());
        request.mojo = user.getMojoAndFreeMojo();
        if (actConf.isOldType()) {
            request.itemCnt = ItemService.instance.getItemCount(user.getId(), actConf.getGid(), 0);
        } else if (actConf.isNewType()) {
            request.itemCnt = 0;
        }
        CrossLabaActInfo info = CrossLabaDataManager.instance.findCrossLabaActInfo(request.activityId);
        Assertion.notNull(info, RPCErrorType.ErrorDataError, "user %d act is null", user.getId());
        request.groupId = info.getGroupId();
        request.toServerId = info.getBattleServerId();
        routeToBattleSvr(context.getUser(), request);
        RPCPlayLaba.Response resp = new RPCPlayLaba.Response();
        resp.dropResp = true;
        return resp;
    }

    private static void routeToBattleSvr(UserInfo user, CrossRequestMessage request) {
        request.userId = user.getId();
        request.fromServerId = ConstantConfig.server_id;
        boolean active = CrossServerProxy.instance.isActive(request.toServerId);
        boolean success = CrossServerProxy.instance.sendMessage(request);
        if (!success) {
            LoggerService.debug("routeMsg error crosslaba server:{},userId:{},sid:{},request:{} inactive:{}", request.toServerId, user.getId(), request.commonRequest.sid, request, active);
            WorldMessageManager.instance.send(user.getId(), AlliBattleService.instance.getTcpForwardErrorResponse(request.commonRequest.sid, request.getAction(), Time.nowLong(),
                    RPCErrorType.ErrorAllianceBattleServerMaintain));
        }
    }

}
