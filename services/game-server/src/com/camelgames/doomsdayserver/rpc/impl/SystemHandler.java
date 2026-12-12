package com.camelgames.doomsdayserver.rpc.impl;

import java.util.ArrayList;
import java.util.List;

import com.camelgames.doomsdayserver.GameEnums.MarchType;
import com.camelgames.doomsdayserver.GameEnums.TroopStatus;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.Building;
import com.camelgames.doomsdayserver.bean.TroopInfo;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.cross.client.CrossServerProxy;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCCheckServerStatus;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCGSCheckAlliBattleStatus;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCReload;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCReloadConf;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCSyncHostStatus;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetConf;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSync;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCCrossServerHeartBeat;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewBuilding;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTroop;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.schedule.RefreshFarmEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.*;
import com.camelgames.storage.MemcachedClientFactory;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;

@RPCAnnotation
public class SystemHandler {

    @RPCMethodAnnotation
    public void getConf(RequestContext context, RPCGetConf.Request request) {
        if (ConstantConfig.config_version != context.getCurrentRequest().commonRequest.confVersion) {
            if (context.getUser() != null) {
                context.getCommonResponse(context.getUser().getId()).getMessage().setConf(ConfigManager.getInstance().getConf());
            }
        }
    }

    @RPCMethodAnnotation
    public void sync(RequestContext context, RPCSync.Request request) {
        UserInfo userInfo = context.getUser();
        if (request.buildingIds != null) {
            if (userInfo.isLocalUser()) {
                List<Long> syncBuildingIds = new ArrayList<Long>(request.buildingIds);
                if (syncBuildingIds != null) {
                    for (long buildingId : syncBuildingIds) {
                        if (buildingId > 0) {
                            Building building = CityService.instance.getBuildingById(userInfo, buildingId);
                            if (building != null) {
                                CommonResponse.addUpdateView(userInfo.getId(), ViewService.instance.createBuildingView(building));
                            } else {
                                CommonResponse.addDeleteView(userInfo.getId(), ViewBuilding.class, buildingId);
                            }
                        }
                    }
                }
            }
        }
        if (request.troopIds != null) {
            if (!userInfo.isCrossWarJumpedOutUser()) {
                List<Long> syncTroopIds = new ArrayList<Long>(request.troopIds);
                if (syncTroopIds != null) {
                    for (long troopId : syncTroopIds) {
                        TroopInfo troopInfo = TroopService.instance.getTroopInfo(userInfo.getId(), troopId);
                        if (troopInfo != null) {
                            if (troopInfo.getUserId() != userInfo.getId()) {
                                continue;
                            }
                            if (!TroopService.instance.isWithdraw(troopInfo) && troopInfo.getTimeLeft() == 0 && troopInfo.getMarchType() == MarchType.farm && troopInfo.getStatus() == TroopStatus.stay) {
                                if (troopInfo.needRestoreFarmEvent()) {
                                    ScheduleEventManager.instance.submit(new RefreshFarmEvent(troopInfo.getToNodeId(), Time.nowLong()));
                                }
                            } else {
                                CommonResponse.addUpdateView(userInfo.getId(), ViewService.instance.createTroopView(troopInfo));
                            }
                        } else {
                            CommonResponse.addDeleteView(userInfo.getId(), ViewTroop.class, troopId);
                        }
                    }
                }
            }
        }
    }

    @RPCMethodAnnotation
    public void reload(RequestContext context, RPCReload.Request request) throws Exception {
        throw new RuntimeException("un support!"); //这个方法从来没有正式使用过，而且有隐藏的安全性风险        
        //        RequestProcessor.getInstance().init();
        //        GameStorageManager.getInstance().init();
    }

    @RPCMethodAnnotation(auth = false)
    public void reloadConf(RequestContext context, RPCReloadConf.Request request) {
        throw new RuntimeException("un support!"); //这个方法从来没有正式使用过，而且有隐藏的安全性风险
        //        try {
        //            ConfigManager.getInstance().reload();
        //        } catch (Exception e) {
        //            e.printStackTrace();
        //            throw RPCExceptions.error(RPCErrorType.ErrorInvokeError, " ReloadConf innerError ");
        //        }
    }

    @RPCMethodAnnotation(auth = false)
    public RPCSyncHostStatus.Response syncServerStatus(RequestContext content, RPCSyncHostStatus.Request request) {
        SSOService.instance.updateBundleConfigs(request.bundles);
        SSOService.instance.setWhiteList(request.whiteList);
        SSOService.instance.maintaimTime = request.errorTime;
        JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();
        boolean ok = dbTool.checkHeal();
        if (ok) {
            MemcachedClientFactory factory = GameStorageManager.getInstance().getMemcachedClientFactory();
            factory.set("test_key", "test");
            Object o = factory.get("test_key");
            ok = "test".equals(o);
        }
        RPCSyncHostStatus.Response response = new RPCSyncHostStatus.Response();
        response.statusOK = ok;

        GSService.instance.setServers(request.servers);
        return response;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCCheckServerStatus.Response checkServerStatus(RequestContext content, RPCCheckServerStatus.Request request) {
        JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();
        boolean ok = dbTool.checkHeal();
        RPCCheckServerStatus.Response response = new RPCCheckServerStatus.Response();
        response.statusOK = ok;
        response.gameServerId = ConstantConfig.server_id;
        if (request.accountId > 0) {
            UserInfo user = AccountService.instance.getUserInfo(request.accountId);
            //玩家上一次通过游戏服Login的ip的 country code, 由于这个消息是在玩家在游戏服执行Login之前发出，所以有可能user为空，并且有可能和上一次登陆的country code 不同
            String lastCountry = user != null? user.getIpCountry():"none";
            LoggerService.debug("user check server status! account={}, serverUrl={}, delay={}ms, last county code {}", request.accountId, request.serverUrl, System.currentTimeMillis() - request.checkTime, lastCountry);
        }
        return response;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCGSCheckAlliBattleStatus.Response checkAlliBattleServerStatus(RequestContext content, RPCGSCheckAlliBattleStatus.Request request) {
        RPCGSCheckAlliBattleStatus.Response response = new RPCGSCheckAlliBattleStatus.Response();
        int battleServerId = request.battleServerId;
        response.statusOK = CrossServerProxy.instance.isActive(battleServerId);
        return response;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCCrossServerHeartBeat.Response heartbeat(RequestContext content, RPCCrossServerHeartBeat.Request request) {
        RPCCrossServerHeartBeat.Response response = new RPCCrossServerHeartBeat.Response();
        response.serverId = ConstantConfig.server_id;
        response.connectorId = request.connectorId;
        return response;
    }

}
