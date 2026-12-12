package com.camelgames.doomsdayserver.legendwar;

import com.camelgames.Assertion;
import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.MarchType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.TechEffectType;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.cross.client.CrossServerProxy;
import com.camelgames.doomsdayserver.legendwar.bean.LegendWar;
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
import com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar.RPCLWAddSoldiers;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar.RPCLWEnterWildMap;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar.RPCLWStartMarch;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar.RPCLWSyncCitySkin;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar.RPCLWSyncMapData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar.RPCLWSyncMapThumbnail;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar.RPCLWSyncTroop;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar.RPCLWUnSyncMapData;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.AlliBattleService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.TroopService;
import com.camelgames.doomsdayserver.service.ValveManager;
import com.camelgames.doomsdayserver.world.WorldMessageManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;

import java.util.ArrayList;
import java.util.Map;

public class LegendWarRouter {

    public static RPCSyncMapData.Response routeSyncMapData(RequestContext context, RPCSyncMapData.Request request) {
        LegendWar war = LegendWarService.instance.getCurrentWar();
        Assertion.isTrue(war != null && war.inFight(), RPCErrorType.ErrorLegendWarLimit, "sync map failed, legendwar finished");
        RPCLWSyncMapData.Request req = new RPCLWSyncMapData.Request();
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
        LegendWar war = LegendWarService.instance.getCurrentWar();
        Assertion.isTrue(war != null && war.inFight(), RPCErrorType.ErrorLegendWarLimit, "sync map failed, legendwar finished");
        RPCLWSyncMapThumbnail.Request req = new RPCLWSyncMapThumbnail.Request();
        req.viewIndexes = new ArrayList<>(request.viewIndexes);
        req.userId = context.getUser().getId();
        routeMsg(context, req);
        resp.dropResp = true;
        return resp;
    }

    public static void routeStartMarch(RequestContext context, RPCStartMarch.Request request) {
        UserInfo user = context.getUser();
        LegendWar war = LegendWarService.instance.getCurrentWar();
        RPCLWStartMarch.Request req = new RPCLWStartMarch.Request();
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
        req.marchSpeed = TroopService.instance.getMarchSpeed(user.getId(), null, null, GameUtility.convertIntListToMap(request.soldiers), IdEnum.get(MarchType.class, request.cate));
        req.marchPveRate = CityService.instance.getUserEffectValue(user, TechEffectType.pveMarchSpeed) / ConstantConfig.base_percent_value + GlobalConf.instance.getPveSpeedRate1();
        req.maxSoliderNum = TroopService.instance.getTroopSoliderCountLimit(context.getUser(), true);
        req.power = WarriorConfManager.getInstance().getWarriorPower(GameUtility.convertIntListToMap(request.soldiers), context.getUser().getId(), request.fighterId);
        req.userId = context.getUser().getId();
        req.commonRequest.sid = request.commonRequest.sid;
        routeMsg(context, req);
    }

    public static void routeMsg(RequestContext context, CrossRequestMessage request) {
        routeMsg(context.getUser(), request);
    }

    private static void routeMsg(UserInfo user, CrossRequestMessage request) {
        request.sendTimestamp = Time.nowLong();
        LegendWar war = LegendWarService.instance.getCurrentWar();
        request.toServerId = war.getBattleServerId();
        request.fromServerId = ConstantConfig.server_id;

        boolean active = CrossServerProxy.instance.isActive(request.toServerId);
        boolean success = CrossServerProxy.instance.sendMessage(request);
        if (!success) {
            LoggerService.debug("routeMsg error legendward server:{},userId:{},sid:{},request:{} inactive:{}", request.toServerId, user.getId(), request.commonRequest.sid, request, active);
            WorldMessageManager.instance.send(user.getId(), AlliBattleService.instance.getTcpForwardErrorResponse(request.commonRequest.sid, request.getAction(), Time.nowLong(),
                    RPCErrorType.ErrorAllianceBattleServerMaintain));
        }
    }

    public static RPCRetreatBattle.Response routeRetreatBattle(RequestContext context, RPCRetreatBattle.Request request) {
        // TODO CHECK
        LegendWar war = LegendWarService.instance.getCurrentWar();
        request.legendWarId = war.getId();
        request.userId = context.getUser().getId();
        routeMsg(context, request);
        RPCRetreatBattle.Response resp = new RPCRetreatBattle.Response();
        resp.dropResp = true;
        return resp;
    }

    public static void routeWatchBattle(RequestContext context, RPCWatchBattle.Request request) {
        LegendWar war = LegendWarService.instance.getCurrentWar();
        request.legendWarId = war.getId();
        request.userId = context.getUser().getId();
        routeMsg(context, request);
    }

    public static void routeUnwatchBattle(RequestContext context, RPCUnWatchBattle.Request request) {
        LegendWar war = LegendWarService.instance.getCurrentWar();
        request.legendWarId = war.getId();
        request.userId = context.getUser().getId();
        routeMsg(context, request);
    }

    public static RPCGetKingdomWarDefendTroops.Response routeGetKingdomWarDefendTroops(RequestContext context, RPCGetKingdomWarDefendTroops.Request request) {
        request.legendWarId = LegendWarService.instance.getCurrentWar().getId();
        request.userId = context.getUser().getId();
        routeMsg(context, request);
        RPCGetKingdomWarDefendTroops.Response resp = new RPCGetKingdomWarDefendTroops.Response();
        resp.dropResp = true;
        return resp;
    }

    public static RPCUseSkill.Response routeUseSkill(RequestContext context, RPCUseSkill.Request request) {
        request.legendWarId = LegendWarService.instance.getCurrentWar().getId();
        request.userId = context.getUser().getId();
        routeMsg(context, request);

        RPCUseSkill.Response resp = new RPCUseSkill.Response();
        resp.dropResp = true;
        return resp;
    }

    public static RPCSendBackReinforce.Response routeSendBackReinforce(RequestContext context, RPCSendBackReinforce.Request request) {
        request.legendWarId = LegendWarService.instance.getCurrentWar().getId();
        request.userId = context.getUser().getId();
        routeMsg(context, request);

        RPCSendBackReinforce.Response resp = new RPCSendBackReinforce.Response();
        resp.dropResp = true;
        return resp;
    }

    public static RPCSendBackRally.Response routeSendBackRally(RequestContext context, RPCSendBackRally.Request request) {
        request.legendWarId = LegendWarService.instance.getCurrentWar().getId();
        request.userId = context.getUser().getId();
        routeMsg(context, request);

        RPCSendBackRally.Response resp = new RPCSendBackRally.Response();
        resp.dropResp = true;
        return resp;
    }

    public static void routeUseItem(RequestContext context, int sid, int gid, int level, int count, String ext1, String ext2) {
        LegendWar war = LegendWarService.instance.getCurrentWar();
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
        request.legendWarId = war.getId();
        request.userId = context.getUser().getId();
        routeMsg(context, request);
    }

    public static void routeGetNpcInfo(RequestContext context, RPCGetNpcInfo.Request request) {
        request.legendWarId = LegendWarService.instance.getCurrentWar().getId();
        request.userId = context.getUser().getId();
        routeMsg(context, request);
    }

    public static void routeGetReinforceTroop(RequestContext context, RPCGetReinforceTroop.Request request) {
        request.legendWarId = LegendWarService.instance.getCurrentWar().getId();
        request.userId = context.getUser().getId();
        routeMsg(context, request);
    }

    public static void routeGetMarchTroopInfo(RequestContext context, RPCGetMarchTroopInfo.Request request) {
        request.legendWarId = LegendWarService.instance.getCurrentWar().getId();
        request.userId = context.getUser().getId();
        routeMsg(context, request);
    }

    public static void routeSyncTroop(RequestContext context, RPCSync.Request sync) {
        RPCLWSyncTroop.Request request = new RPCLWSyncTroop.Request();
        request.legendWarId = LegendWarService.instance.getCurrentWar().getId();
        request.userId = context.getUser().getId();
        request.troopIds = sync.troopIds;
        routeMsg(context, request);
    }

    public static void routeUnSyncMapData(RequestContext context, long userId, int sid) {
        RPCLWUnSyncMapData.Request request = new RPCLWUnSyncMapData.Request();
        request.legendWarId = LegendWarService.instance.getCurrentWar().getId();
        request.userId = userId;
        request.commonRequest.sid = sid;
        routeMsg(context, request);
    }

    public static void routeDismissRally(RequestContext context, RPCDismissRally.Request request) {
        request.legendWarId = LegendWarService.instance.getCurrentWar().getId();
        request.userId = context.getUser().getId();
        routeMsg(context, request);
    }

    public static void routeGetSmallMapData(RequestContext context, RPCGetSmallMapData.Request request) {
        request.legendWarId = LegendWarService.instance.getCurrentWar().getId();
        request.userId = context.getUser().getId();
        routeMsg(context, request);
    }

    public static void routeAddSoliders(long userId, long legendWarId, Map<Integer, Integer> soldiersMap) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        RPCLWAddSoldiers.Request request = new RPCLWAddSoldiers.Request();
        request.legendWarId = legendWarId;
        request.userId = userId;
        request.soldiers = GameUtility.convertMapToIntList(soldiersMap);
        routeMsg(user, request);
    }

    public static void routeSyncCitySkin(long userId, long legendWarId) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        RPCLWSyncCitySkin.Request request = new RPCLWSyncCitySkin.Request();
        request.legendWarId = legendWarId;
        request.userId = userId;
        WorldUser wu = WorldUserManager.getInstance().getUserRead(user.getId());
        request.cityEffect = wu.getCityEffect();
        request.cityDecorationEffect = wu.getCityDecorationEffect();
        request.marchEffect = wu.getMarchEffect();
        routeMsg(user, request);
    }

    public static void routeEnterWildMap(long userId, long legendWarId) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        RPCLWEnterWildMap.Request request = new RPCLWEnterWildMap.Request();
        request.userId = userId;
        request.enterData = LegendWarService.instance.createEnterData(user);
        routeMsg(user, request);
    }

}
