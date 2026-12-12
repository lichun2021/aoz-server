package com.camelgames.doomsdayserver.expeditionwar;

import java.util.ArrayList;
import java.util.Map;

import com.camelgames.Assertion;
import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.MarchType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.ExpeditionWarItem;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.ExpeditionWarItemConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarItemConf;
import com.camelgames.doomsdayserver.cross.client.CrossServerProxy;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWar;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWarFlagUser;
import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCDismissRally;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetKingdomWarDefendTroops;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetMarchTroopInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetNpcInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetReinforceTroop;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetSmallMapData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCRetreatBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSendBackRally;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSendBackReinforce;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCStartMarch;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSync;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSyncMapData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSyncMapThumbnail;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUnWatchBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUseItem;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUseSkill;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCWatchBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWAddSoldiers;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWEnterWildMap;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWStartMarch;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWSyncCitySkin;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWSyncMapData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWSyncMapThumbnail;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWSyncTroop;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWUnSyncMapData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWUsePrepareSkill;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.AlliBattleService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.TroopService;
import com.camelgames.doomsdayserver.service.ValveManager;
import com.camelgames.doomsdayserver.world.WorldMessageManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;

public class ExpeditionWarRouter {

    public static RPCSyncMapData.Response routeSyncMapData(RequestContext context, RPCSyncMapData.Request request) {
        ExpeditionWar war = ExpeditionWarService.instance.getCurrentWar();
        Assertion.isTrue(war != null && war.inFight(), RPCErrorType.ErrorLegendWarLimit, "sync map failed, legendwar finished");
        RPCEWSyncMapData.Request req = new RPCEWSyncMapData.Request();
        req.x = request.x;
        req.y = request.y;
        req.needCastle = request.needCastle;
        req.userId = context.getUser().getId();
        req.commonRequest.sid = request.commonRequest.sid;
        routeMsg(context, req);
        RPCSyncMapData.Response resp = new RPCSyncMapData.Response();
        resp.dropResp = true;
        return resp;
    }

    public static RPCSyncMapThumbnail.Response routeSyncMapThumbnail(RequestContext context, RPCSyncMapThumbnail.Request request) {
        RPCSyncMapThumbnail.Response resp = new RPCSyncMapThumbnail.Response();
        if (!ValveManager.instance.isThumbnailShowAllCity()) {
            return resp;
        }
        ExpeditionWar war = ExpeditionWarService.instance.getCurrentWar();
        Assertion.isTrue(war != null && war.inFight(), RPCErrorType.ErrorLegendWarLimit, "sync map failed, ExpeditionWar finished");
        RPCEWSyncMapThumbnail.Request req = new RPCEWSyncMapThumbnail.Request();
        req.viewIndexes = new ArrayList<>(request.viewIndexes);
        req.userId = context.getUser().getId();
        routeMsg(context, req);
        resp.dropResp = true;
        return resp;
    }

    public static void routeStartMarch(RequestContext context, RPCStartMarch.Request request) {
        ExpeditionWar war = ExpeditionWarService.instance.getCurrentWar();
        RPCEWStartMarch.Request req = new RPCEWStartMarch.Request();
        req.warId = war.getId();
        req.cate = request.cate;
        req.soldiers = request.soldiers;
        req.fighterGameId = request.fighterId;
        req.toX = request.toX;
        req.toY = request.toY;
        if (request.rallyDuration != null) {
            req.rallyDuration = request.rallyDuration;
        }
        if (request.rallyLeaderTroopId != null) {
            req.rallyLeaderTroopId = request.rallyLeaderTroopId;
        }
        
        if(request.itemGids != null && request.itemGids.size() > 0) {
        	for(int itemGid : request.itemGids) {
        		ExpeditionWarItem item = ExpeditionWarService.instance.findItem(context.getUser().getId(), itemGid);
            	Assertion.isTrue(item != null && item.getCount() >= 1, RPCErrorType.ErrorValleyWarItemNotEnough,
                        "expedition war item %d not enough need %d has %d", itemGid, 1, item != null ? item.getCount() : 0);
            	ExpeditionWarFlagUser flagUser = ExpeditionWarDbToolManager.instance.findExpeditionWarFlagUser(context.getUser().getId(), war.getId());
                int useCount = flagUser.getItemUse().getOrDefault(itemGid, 0);
                ExpeditionWarItemConf itemConf = ConfigManager.getInstance().getExpeditionItemConfMap().get(itemGid);
                Assertion.isTrue(useCount < itemConf.getUseLimit(), RPCErrorType.ErrorDataError, "item %d useLimit", itemGid);
        	}
        	
        }
        
        req.marchSpeed = TroopService.instance.getMarchSpeed(context.getUser().getId(), null, null, GameUtility.convertIntListToMap(request.soldiers), IdEnum.get(MarchType.class, request.cate));
        int addTroopLimit = 0;
        if (request.itemGids != null && request.itemGids.contains(GlobalType.itemExpeditionTroopExpend.id())) {
            SurvivalWarItemConf itemConf = ConfigManager.getInstance().getSurvivalWarItemConfMap().get(GlobalType.itemSurvivalTroopExpend.id());
            addTroopLimit += itemConf.getEffect().get(0);
        }
        req.maxSoliderNum = TroopService.instance.getTroopSoliderCountLimit(context.getUser(), true) + addTroopLimit;
        req.power = WarriorConfManager.getInstance().getWarriorPower(GameUtility.convertIntListToMap(request.soldiers), context.getUser().getId(), request.fighterId);
        req.userId = context.getUser().getId();
        req.itemGids = request.itemGids;
        req.commonRequest.sid = request.commonRequest.sid;
        routeMsg(context, req);
    }

    public static void routeMsg(RequestContext context, CrossRequestMessage request) {
        request.sendTimestamp = Time.nowLong();
        routeToWarSvr(context.getUser(), request);
    }

    public static RPCRetreatBattle.Response routeRetreatBattle(RequestContext context, RPCRetreatBattle.Request request) {
        ExpeditionWar war = ExpeditionWarService.instance.getCurrentWar();
        request.expeditionWarId = war.getId();
        request.userId = context.getUser().getId();
        routeMsg(context, request);
        RPCRetreatBattle.Response resp = new RPCRetreatBattle.Response();
        resp.dropResp = true;
        return resp;
    }

    public static void routeWatchBattle(RequestContext context, RPCWatchBattle.Request request) {
        ExpeditionWar war = ExpeditionWarService.instance.getCurrentWar();
        request.expeditionWarId = war.getId();
        request.userId = context.getUser().getId();
        routeMsg(context, request);
    }

    public static void routeUnwatchBattle(RequestContext context, RPCUnWatchBattle.Request request) {
        ExpeditionWar war = ExpeditionWarService.instance.getCurrentWar();
        request.expeditionWarId = war.getId();
        request.userId = context.getUser().getId();
        routeMsg(context, request);
    }

    public static RPCGetKingdomWarDefendTroops.Response routeGetKingdomWarDefendTroops(RequestContext context, RPCGetKingdomWarDefendTroops.Request request) {
        request.expeditionWarId = ExpeditionWarService.instance.getCurrentWar().getId();
        request.userId = context.getUser().getId();
        routeMsg(context, request);
        RPCGetKingdomWarDefendTroops.Response resp = new RPCGetKingdomWarDefendTroops.Response();
        resp.dropResp = true;
        return resp;
    }

    public static RPCUseSkill.Response routeUseSkill(RequestContext context, RPCUseSkill.Request request) {
        request.expeditionWarId = ExpeditionWarService.instance.getCurrentWar().getId();
        request.userId = context.getUser().getId();
        routeMsg(context, request);

        RPCUseSkill.Response resp = new RPCUseSkill.Response();
        resp.dropResp = true;
        return resp;
    }

    public static RPCSendBackReinforce.Response routeSendBackReinforce(RequestContext context, RPCSendBackReinforce.Request request) {
        request.expeditionWarId = ExpeditionWarService.instance.getCurrentWar().getId();
        request.userId = context.getUser().getId();
        routeMsg(context, request);

        RPCSendBackReinforce.Response resp = new RPCSendBackReinforce.Response();
        resp.dropResp = true;
        return resp;
    }

    public static RPCSendBackRally.Response routeSendBackRally(RequestContext context, RPCSendBackRally.Request request) {
        request.expeditionWarId = ExpeditionWarService.instance.getCurrentWar().getId();
        request.userId = context.getUser().getId();
        routeMsg(context, request);

        RPCSendBackRally.Response resp = new RPCSendBackRally.Response();
        resp.dropResp = true;
        return resp;
    }

    public static void routeUseItem(RequestContext context, int sid, int gid, int level, int count, String ext1, String ext2) {
        ExpeditionWar war = ExpeditionWarService.instance.getCurrentWar();
        RPCUseItem.Request request = new RPCUseItem.Request();
        request.commonRequest.sid = sid;
        request.gid = gid;
        request.level = level;
        request.count = count;
        if (ext1 != null) {
            request.extData = ext1;
        }
        if (ext2 != null) {
            request.extData2 = ext2;
        }
        request.expeditionWarId = war.getId();
        request.userId = context.getUser().getId();
        routeMsg(context, request);
    }

    public static void routeGetNpcInfo(RequestContext context, RPCGetNpcInfo.Request request) {
        request.expeditionWarId = ExpeditionWarService.instance.getCurrentWar().getId();
        request.userId = context.getUser().getId();
        routeMsg(context, request);
    }

    public static void routeGetReinforceTroop(RequestContext context, RPCGetReinforceTroop.Request request) {
        request.expeditionWarId = ExpeditionWarService.instance.getCurrentWar().getId();
        request.userId = context.getUser().getId();
        routeMsg(context, request);
    }

    public static void routeGetMarchTroopInfo(RequestContext context, RPCGetMarchTroopInfo.Request request) {
        request.expeditionWarId = ExpeditionWarService.instance.getCurrentWar().getId();
        request.userId = context.getUser().getId();
        routeMsg(context, request);
    }

    public static void routeSyncTroop(RequestContext context, RPCSync.Request sync) {
        RPCEWSyncTroop.Request request = new RPCEWSyncTroop.Request();
        request.expeditionWarId = ExpeditionWarService.instance.getCurrentWar().getId();
        request.userId = context.getUser().getId();
        request.troopIds = sync.troopIds;
        routeMsg(context, request);
    }

    public static void routeUnSyncMapData(RequestContext context, long userId, int sid) {
        RPCEWUnSyncMapData.Request request = new RPCEWUnSyncMapData.Request();
        request.expeditionWarId = ExpeditionWarService.instance.getCurrentWar().getId();
        request.userId = userId;
        request.commonRequest.sid = sid;
        routeMsg(context, request);
    }

    public static void routeDismissRally(RequestContext context, RPCDismissRally.Request request) {
        request.expeditionWarId = ExpeditionWarService.instance.getCurrentWar().getId();
        request.userId = context.getUser().getId();
        routeMsg(context, request);
    }

    public static void routeGetSmallMapData(RequestContext context, RPCGetSmallMapData.Request request) {
        request.expeditionWarId = ExpeditionWarService.instance.getCurrentWar().getId();
        request.userId = context.getUser().getId();
        routeMsg(context, request);
    }

    public static void routeAddSoliders(long userId, long expeditionWarId, Map<Integer, Integer> soldiersMap) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        RPCEWAddSoldiers.Request request = new RPCEWAddSoldiers.Request();
        request.expeditionWarId = expeditionWarId;
        request.userId = userId;
        request.soldiers = GameUtility.convertMapToIntList(soldiersMap);
        routeToWarSvr(user, request);
    }

    public static void routeSyncCitySkin(long userId, long expeditionWarId) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        RPCEWSyncCitySkin.Request request = new RPCEWSyncCitySkin.Request();
        request.expeditionWarId = expeditionWarId;
        request.userId = userId;
        WorldUser wu = WorldUserManager.getInstance().getUserRead(user.getId());
        request.cityEffect = wu.getCityEffect();
        request.cityDecorationEffect = wu.getCityDecorationEffect();
        request.marchEffect = wu.getValidMarchEffect();
        routeToWarSvr(user, request);
    }

    public static void routeEnterWildMap(long userId, long expeditionWarId) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        RPCEWEnterWildMap.Request request = new RPCEWEnterWildMap.Request();
        request.enterData = ExpeditionWarService.instance.createEnterData(user);
        request.userId = userId;
        routeToWarSvr(user, request);
    }

    public static void routePrepareAllianceBuff(long userId, RPCEWUsePrepareSkill.Request request) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        routeToWarSvr(user, request);
    }

    private static void routeToWarSvr(UserInfo user, CrossRequestMessage request) {
        ExpeditionWar war = ExpeditionWarService.instance.getCurrentWar();
        request.toServerId = war.getBattleServerId();
        request.fromServerId = ConstantConfig.server_id;
        boolean active = CrossServerProxy.instance.isActive(request.toServerId);
        boolean success = CrossServerProxy.instance.sendMessage(request);
        if (!success) {
            LoggerService.debug("routeMsg error expeditionwar server:{},userId:{},sid:{},request:{} inactive:{}", request.toServerId, user.getId(), request.commonRequest.sid, request, active);
            WorldMessageManager.instance.send(user.getId(), AlliBattleService.instance.getTcpForwardErrorResponse(request.commonRequest.sid, request.getAction(), Time.nowLong(),
                    RPCErrorType.ErrorAllianceBattleServerMaintain));
        }
    }

    public static void routeToMinSvr(UserInfo user, CrossRequestMessage request) {
        request.toServerId = ExpeditionWarDataManager.instance.findMinBattleServer();
        request.userId = user.getId();
        request.fromServerId = ConstantConfig.server_id;
        boolean active = CrossServerProxy.instance.isActive(request.toServerId);
        boolean success = CrossServerProxy.instance.sendMessage(request);
        if (!success) {
            LoggerService.debug("routeMsg error expeditionwar server:{},userId:{},sid:{},request:{} inactive:{}", request.toServerId, user.getId(), request.commonRequest.sid, request, active);
            WorldMessageManager.instance.send(user.getId(), AlliBattleService.instance.getTcpForwardErrorResponse(request.commonRequest.sid, request.getAction(), Time.nowLong(),
                    RPCErrorType.ErrorAllianceBattleServerMaintain));
        }
    }

}
