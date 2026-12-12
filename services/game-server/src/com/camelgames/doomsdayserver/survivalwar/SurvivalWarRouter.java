package com.camelgames.doomsdayserver.survivalwar;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.SurvivalWarBuyLog;
import com.camelgames.doomsdayserver.GameEnums.SurvivalWarLog;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.SurvivalWarItem;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarItemConf;
import com.camelgames.doomsdayserver.cross.client.CrossServerProxy;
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
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSync;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSyncMapData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUnWatchBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUseSkill;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCWatchBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar.RPCLWAddSoldiers;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar.RPCLWSyncCitySkin;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWEnterWildMap;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWSyncTroop;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWUseItem;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.AlliBattleService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWar;
import com.camelgames.doomsdayserver.survivalwar.bean.gamedb.SurvivalWarItemBuy;
import com.camelgames.doomsdayserver.world.WorldMessageManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;

import java.util.Map;

public class SurvivalWarRouter {

    public static RPCSyncMapData.Response routeSyncMapData(RequestContext context, RPCSyncMapData.Request request) {
//        SurvivalWar war = SurvivalWarService.instance.getCurrentWar(user.getId());
//        Assertion.isTrue(war != null && war.inFight(), RPCErrorType.ErrorSurvivalWarLimit, "sync map failed, legendwar finished");
//        RPCLWSyncMapData.Request req = new RPCLWSyncMapData.Request();
//        req.x = request.x;
//        req.y = request.y;
//        req.needCastle = request.needCastle;
//        req.userId = context.getUser().getId();
//        req.commonRequest.sid = request.commonRequest.sid;
//        routeMsg(context, req);
        RPCSyncMapData.Response resp = new RPCSyncMapData.Response();
        resp.dropResp = true;
        return resp;
    }

    public static void routeMsg(RequestContext context, CrossRequestMessage request) {
        routeMsg(context.getUser(), request);
    }

    private static void routeMsg(UserInfo user, CrossRequestMessage request) {
        request.sendTimestamp = Time.nowLong();
        SurvivalWar war = SurvivalWarService.instance.getCurrentWar(user.getId());
        request.toServerId = war.getBattleServerId();
        request.fromServerId = ConstantConfig.server_id;
        request.userId = user.getId();
        boolean active = CrossServerProxy.instance.isActive(request.toServerId);
        boolean success = CrossServerProxy.instance.sendMessage(request);
        if (!success) {
            LoggerService.debug("routeMsg error survivalward server:{},userId:{},sid:{},request:{} inactive:{}", request.toServerId, user.getId(), request.commonRequest.sid, request, active);
            WorldMessageManager.instance.send(user.getId(), AlliBattleService.instance.getTcpForwardErrorResponse(request.commonRequest.sid, request.getAction(), Time.nowLong(),
                    RPCErrorType.ErrorAllianceBattleServerMaintain));
        }
    }

    public static RPCRetreatBattle.Response routeRetreatBattle(RequestContext context, RPCRetreatBattle.Request request) {
        // TODO CHECK
    	UserInfo user = context.getUser();
        SurvivalWar war = SurvivalWarService.instance.getCurrentWar(user.getId());
        request.surviaWarId = war.getId();
        request.userId = context.getUser().getId();
        routeMsg(context, request);
        RPCRetreatBattle.Response resp = new RPCRetreatBattle.Response();
        resp.dropResp = true;
        return resp;
    }

    public static void routeWatchBattle(RequestContext context, RPCWatchBattle.Request request) {
    	UserInfo user = context.getUser();
        SurvivalWar war = SurvivalWarService.instance.getCurrentWar(user.getId());
        request.survivalWarId = war.getId();
        request.userId = context.getUser().getId();
        routeMsg(context, request);
    }

    public static void routeUnwatchBattle(RequestContext context, RPCUnWatchBattle.Request request) {
    	UserInfo user = context.getUser();
        SurvivalWar war = SurvivalWarService.instance.getCurrentWar(user.getId());
        request.survivalWarId = war.getId();
        request.userId = context.getUser().getId();
        routeMsg(context, request);
    }

    public static RPCGetKingdomWarDefendTroops.Response routeGetKingdomWarDefendTroops(RequestContext context, RPCGetKingdomWarDefendTroops.Request request) {
//        request.legendWarId = SurvivalWarService.instance.getCurrentWar(user.getId()).getId();
//        request.userId = context.getUser().getId();
//        routeMsg(context, request);
        RPCGetKingdomWarDefendTroops.Response resp = new RPCGetKingdomWarDefendTroops.Response();
        resp.dropResp = true;
        return resp;
    }

    public static RPCUseSkill.Response routeUseSkill(RequestContext context, RPCUseSkill.Request request) {
        UserInfo user = context.getUser();
        request.survivalWarId = SurvivalWarService.instance.getCurrentWar(user.getId()).getId();
        request.userId = user.getId();
        routeMsg(context, request);
        RPCUseSkill.Response resp = new RPCUseSkill.Response();
        resp.dropResp = true;
        return resp;
    }

    public static RPCSendBackReinforce.Response routeSendBackReinforce(RequestContext context, RPCSendBackReinforce.Request request) {
        UserInfo user = context.getUser();
        request.survivalWarId = SurvivalWarService.instance.getCurrentWar(user.getId()).getId();
        request.userId = user.getId();
        routeMsg(context, request);
        RPCSendBackReinforce.Response resp = new RPCSendBackReinforce.Response();
        resp.dropResp = true;
        return resp;
    }

    public static RPCSendBackRally.Response routeSendBackRally(RequestContext context, RPCSendBackRally.Request request) {
//        request.legendWarId = SurvivalWarService.instance.getCurrentWar(user.getId()).getId();
//        request.userId = context.getUser().getId();
//        routeMsg(context, request);
        RPCSendBackRally.Response resp = new RPCSendBackRally.Response();
        resp.dropResp = true;
        return resp;
    }

    public static void routeUseItem(RequestContext context, int sid, int gid, int level, int count, String ext1, String ext2, Long targetNodeId, Long troopId) {
        UserInfo user = context.getUser();
        SurvivalWar war = SurvivalWarService.instance.getCurrentWar(user.getId());
        if (GlobalType.isSurvivalItem(gid)) {
            SurvivalWarItemConf itemConf = ConfigManager.getInstance().getSurvivalWarItemConfMap().get(gid);
            Assertion.notNull(itemConf, RPCErrorType.ErrorDataError, "user %d survival item gid %d error", user.getId(), gid);
            SurvivalWarItem swItem = SurvivalWarService.instance.findItem(user.getId(), gid);
            SurvivalWarItemBuy itemBuy = SurvivalWarService.instance.getOrCreateItemBuy(war.getActivityId(), war.getRound(), user.getId());
            int buyCount = itemBuy.getItemCountPurchased(gid);
            int useCount = itemBuy.getItemCountUsed(gid);
            Assertion.isTrue(useCount < itemConf.getUseLimit(), RPCErrorType.ErrorDataError, "user %d survival item %d useLimit", user.getId(), gid);
            if (swItem == null || swItem.getCount() <= 0) {
                Assertion.isTrue(itemConf.isCanBuy(), RPCErrorType.ErrorDataError, "user %d survival item %d can not buy", user.getId(), gid);
                if (itemConf.isCanGoldBuy() && buyCount < itemConf.getGold().size()) {
                    // 金币购买
                    int gold = itemConf.getGold().get(buyCount);
                    SurvivalWarBuyLog buyLog = SurvivalWarBuyLog.forFree;
                    if (gold > 0) {
                        RewardService.getInstance().pay(user, GlobalType.mojo.id(), gold);
                        buyLog = SurvivalWarBuyLog.costMojo;
                    }
                    SurvivalWarService.instance.log(SurvivalWarLog.buyItem, user.getId(), gid, level, 1, buyLog, gold);
                } else {
                    int price = itemConf.getPrice(buyCount, count);
                    RewardService.getInstance().pay(user, GlobalType.survivalCoupons.id(), price);
                    SurvivalWarService.instance.log(SurvivalWarLog.buyItem, user.getId(), gid, level, 1, SurvivalWarBuyLog.costCoin, price);
                }
                itemBuy.recordBuy(gid, 1);
                SurvivalWarService.instance.update(itemBuy);
                RewardService.getInstance().giveReward(user, gid, 1);
            }
        }
        RPCSWUseItem.Request request = new RPCSWUseItem.Request();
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
        request.survivalWarId = war.getId();
        request.userId = context.getUser().getId();
        request.targetNodeId = targetNodeId;
        request.troopId = troopId;
        routeMsg(context, request);
    }

    public static void routeGetNpcInfo(RequestContext context, RPCGetNpcInfo.Request request) {
//        request.legendWarId = SurvivalWarService.instance.getCurrentWar(user.getId()).getId();
//        request.userId = context.getUser().getId();
        routeMsg(context, request);
    }

    public static void routeGetReinforceTroop(RequestContext context, RPCGetReinforceTroop.Request request) {
//        request.legendWarId = SurvivalWarService.instance.getCurrentWar(user.getId()).getId();
//        request.userId = context.getUser().getId();
//        routeMsg(context, request);
    }

    public static void routeGetMarchTroopInfo(RequestContext context, RPCGetMarchTroopInfo.Request request) {
//        request.legendWarId = SurvivalWarService.instance.getCurrentWar(user.getId()).getId();
//        request.userId = context.getUser().getId();
//        routeMsg(context, request);
    }

    public static void routeSyncTroop(RequestContext context, RPCSync.Request sync) {
    	UserInfo user = context.getUser();
        RPCSWSyncTroop.Request request = new RPCSWSyncTroop.Request();
        request.survivalWarId = SurvivalWarService.instance.getCurrentWar(user.getId()).getId();
        request.userId = context.getUser().getId();
        request.troopIds = sync.troopIds;
        routeMsg(context, request);
    }

    public static void routeUnSyncMapData(RequestContext context, long userId, int sid) {
//        RPCLWUnSyncMapData.Request request = new RPCLWUnSyncMapData.Request();
//        request.legendWarId = SurvivalWarService.instance.getCurrentWar(user.getId()).getId();
//        request.userId = userId;
//        request.commonRequest.sid = sid;
//        routeMsg(context, request);
    }

    public static void routeDismissRally(RequestContext context, RPCDismissRally.Request request) {
//        request.legendWarId = SurvivalWarService.instance.getCurrentWar(user.getId()).getId();
//        request.userId = context.getUser().getId();
//        routeMsg(context, request);
    }

    public static void routeGetSmallMapData(RequestContext context, RPCGetSmallMapData.Request request) {
//        request.legendWarId = SurvivalWarService.instance.getCurrentWar(user.getId()).getId();
//        request.userId = context.getUser().getId();
//        routeMsg(context, request);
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

    public static void routeEnterWildMap(long userId, long survivalWarId) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        RPCSWEnterWildMap.Request request = new RPCSWEnterWildMap.Request();
        request.userId = userId;
        request.enterData = SurvivalWarService.instance.createEnterData(user);
        routeMsg(user, request);
    }
    
    
    public static void routeToWarSvr(RequestContext context, CrossRequestMessage request) {
        routeToWarSvr(context.getUser(), request);
    }

    public static void routeToWarSvr(UserInfo user, CrossRequestMessage request) {
        SurvivalWar war = SurvivalWarService.instance.getCurrentWar(user.getId());
        routeToWarSvr(user, request, war);
    }

    public static void routeToWarSvr(UserInfo user, CrossRequestMessage request, SurvivalWar war) {
        request.toServerId = war.getBattleServerId();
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

    public static void routeToMinSvr(UserInfo user, CrossRequestMessage request) {
        request.toServerId = SurvivalWarDataManager.instance.findMinBattleServer();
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
