package com.camelgames.doomsdayserver.royalwar;

import com.camelgames.Assertion;
import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.MarchType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.royalwar.RoyalWarFirstJoin;
import com.camelgames.doomsdayserver.bean.royalwar.RoyalWarItem;
import com.camelgames.doomsdayserver.bean.royalwar.RoyalWarItemBuy;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.RoyalWarConfManager;
import com.camelgames.doomsdayserver.configs.RoyalWarItemConf;
import com.camelgames.doomsdayserver.configs.TechEffectType;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.cross.client.CrossServerProxy;
import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetKingdomWarDefendTroops;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetMarchTroopInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetNpcInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetReinforceTroop;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetSmallMapData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCRWUseItem;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCRetreatBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSendBackReinforce;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCStartMarch;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSync;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSyncMapData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSyncMapThumbnail;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUnWatchBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUseSkill;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCWatchBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar.RPCRWEnterWildMap;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar.RPCRWStartMarch;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar.RPCRWSyncCitySkin;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar.RPCRWSyncMapData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar.RPCRWSyncMapThumbnail;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar.RPCRWSyncTroop;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar.RPCRWUnSyncMapData;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalWar;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalWarInspire;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.AlliBattleService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.TroopService;
import com.camelgames.doomsdayserver.service.ValveManager;
import com.camelgames.doomsdayserver.world.WorldMessageManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;

import java.util.ArrayList;

public class RoyalWarRouter {

    public static void routeMsg(RequestContext context, CrossRequestMessage request) {
        routeMsg(context.getUser(), request);
    }

    public static void routeMsg(long userId, CrossRequestMessage request) {
        request.userId = userId;
        RoyalWar war = RoyalWarService.instance.getCurrentWar();
        request.toServerId = war.getBattleServerId();
        request.fromServerId = ConstantConfig.server_id;
        boolean active = CrossServerProxy.instance.isActive(request.toServerId);
        boolean success = CrossServerProxy.instance.sendMessage(request);
        if (!success) {
            LoggerService.debug("routeMsg error RoyalWarId server:{},userId:{},sid:{},request:{} inactive:{}", request.toServerId, userId, request.commonRequest.sid, request, active);
            WorldMessageManager.instance.send(userId, AlliBattleService.instance.getTcpForwardErrorResponse(request.commonRequest.sid, request.getAction(), Time.nowLong(),
                    RPCErrorType.ErrorAllianceBattleServerMaintain));
        }
    }

    public static void routeMsg(UserInfo user, CrossRequestMessage request) {
        RoyalWar war = RoyalWarService.instance.getCurrentWar();
        request.toServerId = war.getBattleServerId();
        request.fromServerId = ConstantConfig.server_id;
        boolean active = CrossServerProxy.instance.isActive(request.toServerId);
        boolean success = CrossServerProxy.instance.sendMessage(request);
        if (!success) {
            LoggerService.debug("routeMsg error RoyalWarId server:{},userId:{},sid:{},request:{} inactive:{}", request.toServerId, user.getId(), request.commonRequest.sid, request, active);
            WorldMessageManager.instance.send(user.getId(), AlliBattleService.instance.getTcpForwardErrorResponse(request.commonRequest.sid, request.getAction(), Time.nowLong(),
                    RPCErrorType.ErrorAllianceBattleServerMaintain));
        }
    }

    public static void routeEnterWildMap(long userId, long royalWarId) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        RPCRWEnterWildMap.Request request = new RPCRWEnterWildMap.Request();
        request.userId = userId;
        request.enterData = RoyalWarService.instance.createEnterData(user);
        routeMsg(user, request);
    }
    
    
    public static RPCSyncMapData.Response routeSyncMapData(RequestContext context, RPCSyncMapData.Request request) {
        RoyalWar war = RoyalWarService.instance.getCurrentWar();
        Assertion.isTrue(war != null && war.inFight(), RPCErrorType.ErrorLegendWarLimit, "sync map failed, royalwar finished");
        RPCRWSyncMapData.Request req = new RPCRWSyncMapData.Request();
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
        RoyalWar war = RoyalWarService.instance.getCurrentWar();
        Assertion.isTrue(war != null && war.inFight(), RPCErrorType.ErrorLegendWarLimit, "sync map failed, royal war finished");
        RPCRWSyncMapThumbnail.Request req = new RPCRWSyncMapThumbnail.Request();
        req.viewIndexes = new ArrayList<>(request.viewIndexes);
        req.userId = context.getUser().getId();
        routeMsg(context, req);
        resp.dropResp = true;
        return resp;
    }

    public static void routeStartMarch(RequestContext context, RPCStartMarch.Request request) {
        UserInfo user = context.getUser();
        RoyalWar war = RoyalWarService.instance.getCurrentWar();
        if(request.itemGids != null && request.itemGids.size() > 0) {
        	for(int itemGid : request.itemGids) {
        		RoyalWarItem item = RoyalService.instance.findItem(user.getId(), itemGid);
            	Assertion.isTrue(item != null && item.getCount() >= 1, RPCErrorType.ErrorValleyWarItemNotEnough,
                        "royal war item %d not enough need %d has %d", itemGid, 1, item != null ? item.getCount() : 0);
            	
            	RoyalWarItemConf itemConf = ConfigManager.getInstance().getRoyalWarItemConfs().get(itemGid);
                Assertion.notNull(itemConf, RPCErrorType.ErrorDataError, "item gid error");
            	RoyalWarItemBuy itemBuy = RoyalService.instance.getOrCreateItemBuy(war.getId(), user.getId());
                int useCount = itemBuy.getItemUse().getOrDefault(itemGid, 0);
                Assertion.isTrue(useCount < itemConf.getUseLimit(), RPCErrorType.ErrorDataError, "item %d useLimit", itemGid);
        	}
        	
        }
       
        long now = Time.nowLong();
        long curStageEndTime = war.getCurRWEndtime(war.getStatus())*Time.Second;
        Assertion.isTrue(now < curStageEndTime - 10*Time.Second, RPCErrorType.ErrorRoyalWarStageWillEnd, "routeStartMarch time before end 10 user: %d",user.getId());
        RPCRWStartMarch.Request req = new RPCRWStartMarch.Request();
        req.warId = war.getId();
        req.cate = request.cate;
        req.soldiers = request.soldiers;
        req.fighterGameId = request.fighterId;
        req.toX = request.toX;
        req.toY = request.toY;
        req.marchSpeed = TroopService.instance.getMarchSpeed(user.getId(), null, null, GameUtility.convertIntListToMap(request.soldiers), IdEnum.get(MarchType.class, request.cate));
        req.marchPveRate = CityService.instance.getUserEffectValue(user, TechEffectType.pveMarchSpeed) / ConstantConfig.base_percent_value + GlobalConf.instance.getPveSpeedRate1();
        req.power = WarriorConfManager.getInstance().getWarriorPower(GameUtility.convertIntListToMap(request.soldiers), context.getUser().getId(), request.fighterId);
        req.maxSoliderNum = TroopService.instance.getTroopSoliderCountLimit(context.getUser(), true);
        RoyalWarInspire inspire = RoyalWarDbToolManager.instance.findInspire(user.getId(), war.getId());
        if (inspire != null) {
            req.maxSoliderNum += RoyalWarConfManager.getInstance().getInspireValue(inspire.getEffects(), TechEffectType.troopSoldierExtraLimit.id());
        }
        req.userId = context.getUser().getId();
        req.commonRequest.sid = request.commonRequest.sid;
        req.itemGids = request.itemGids;
        routeMsg(context, req);
    }


    public static RPCRetreatBattle.Response routeRetreatBattle(RequestContext context, RPCRetreatBattle.Request request) {
        // TODO CHECK
        RoyalWar war = RoyalWarService.instance.getCurrentWar();
        request.royalWarId = war.getId();
        request.userId = context.getUser().getId();
        routeMsg(context, request);
        RPCRetreatBattle.Response resp = new RPCRetreatBattle.Response();
        resp.dropResp = true;
        return resp;
    }

    public static void routeWatchBattle(RequestContext context, RPCWatchBattle.Request request) {
        RoyalWar war = RoyalWarService.instance.getCurrentWar();
        request.royalWarId = war.getId();
        request.userId = context.getUser().getId();
        routeMsg(context, request);
    }

    public static void routeUnwatchBattle(RequestContext context, RPCUnWatchBattle.Request request) {
        RoyalWar war = RoyalWarService.instance.getCurrentWar();
        request.royalWarId = war.getId();
        request.userId = context.getUser().getId();
        routeMsg(context, request);
    }

    public static RPCGetKingdomWarDefendTroops.Response routeGetKingdomWarDefendTroops(RequestContext context, RPCGetKingdomWarDefendTroops.Request request) {
        request.royalWarId = RoyalWarService.instance.getCurrentWar().getId();
        request.userId = context.getUser().getId();
        routeMsg(context, request);
        RPCGetKingdomWarDefendTroops.Response resp = new RPCGetKingdomWarDefendTroops.Response();
        resp.dropResp = true;
        return resp;
    }

    public static RPCUseSkill.Response routeUseSkill(RequestContext context, RPCUseSkill.Request request) {
        request.royalWarId = RoyalWarService.instance.getCurrentWar().getId();
        request.userId = context.getUser().getId();
        routeMsg(context, request);

        RPCUseSkill.Response resp = new RPCUseSkill.Response();
        resp.dropResp = true;
        return resp;
    }

    public static RPCSendBackReinforce.Response routeSendBackReinforce(RequestContext context, RPCSendBackReinforce.Request request) {
        request.royalWarId = RoyalWarService.instance.getCurrentWar().getId();
        request.userId = context.getUser().getId();
        routeMsg(context, request);

        RPCSendBackReinforce.Response resp = new RPCSendBackReinforce.Response();
        resp.dropResp = true;
        return resp;
    }

    public static void routeUseItem(RequestContext context, int sid, int gid, int level, int count, String ext1, String ext2,Long targetUserId) {
    	UserInfo user = context.getUser();
        RoyalWar war = RoyalWarService.instance.getCurrentWar();
        long now = Time.nowLong();
        long curStageEndTime = war.getCurRWEndtime(war.getStatus())*Time.Second;
        Assertion.isTrue(now < curStageEndTime - 10*Time.Second, RPCErrorType.ErrorRoyalWarStageWillEnd, "routeUseItem time before end 10 user: %d",user.getId());
        if(GlobalType.isRoyalItem(gid)) {
        	RoyalWarItem rwItem = RoyalService.instance.findItem(user.getId(), gid);
            RoyalWarItemConf itemConf = ConfigManager.getInstance().getRoyalWarItemConfs().get(gid);
            Assertion.notNull(itemConf, RPCErrorType.ErrorDataError, "item gid error");
            if(rwItem == null || rwItem.getCount() <= 0) {
                Assertion.isTrue(itemConf.isCanBuy(), RPCErrorType.ErrorDataError, "item %d can not buy", gid);
                
                RoyalWarItemBuy itemBuy = RoyalService.instance.getOrCreateItemBuy(war.getId(), user.getId());
                int buyCount = itemBuy.getItemBuy().getOrDefault(gid, 0);
                int useCount = itemBuy.getItemUse().getOrDefault(gid, 0);
                Assertion.isTrue(useCount < itemConf.getUseLimit(), RPCErrorType.ErrorDataError, "item %d useLimit", gid);
                
                if (itemConf.isCanGoldBuy() && buyCount < itemConf.getGold().size()) {
                    // 金币购买
                    int gold = itemConf.getGold().get(buyCount);
                    if (gold > 0) {
                        RewardService.getInstance().pay(user, GlobalType.mojo.id(), gold);
                    }
                    RoyalWarService.instance.recordBuyItem(user.getId(), gid, count, 0);
                } else {
                    RewardService.getInstance().pay(user, GlobalType.itemRWCoin.id(), itemConf.getPrice());
                    RoyalWarService.instance.recordCoinLog(user.getId(), itemConf.getPrice(), war.getStatus(), "item");
                    RoyalWarService.instance.recordBuyItem(user.getId(), gid, count, 1);
                }
                
                itemBuy.getItemBuy().put(gid, buyCount + 1);
                RoyalService.instance.update(itemBuy);
                RewardService.getInstance().giveReward(user, gid, 1);
            }
        }
        
        RPCRWUseItem.Request request = new RPCRWUseItem.Request();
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
        request.royalWarId = war.getId();
        request.userId = context.getUser().getId();
        request.targetUserId = targetUserId;
        routeMsg(context, request);
    }

    public static void routeGetNpcInfo(RequestContext context, RPCGetNpcInfo.Request request) {
        request.royalWarId = RoyalWarService.instance.getCurrentWar().getId();
        request.userId = context.getUser().getId();
        routeMsg(context, request);
    }

    public static void routeGetReinforceTroop(RequestContext context, RPCGetReinforceTroop.Request request) {
        request.royalWarId = RoyalWarService.instance.getCurrentWar().getId();
        request.userId = context.getUser().getId();
        routeMsg(context, request);
    }

    public static void routeGetMarchTroopInfo(RequestContext context, RPCGetMarchTroopInfo.Request request) {
        request.royalWarId = RoyalWarService.instance.getCurrentWar().getId();
        request.userId = context.getUser().getId();
        routeMsg(context, request);
    }

    public static void routeSyncTroop(RequestContext context, RPCSync.Request sync) {
        RPCRWSyncTroop.Request request = new RPCRWSyncTroop.Request();
        request.royalWarId = RoyalWarService.instance.getCurrentWar().getId();
        request.userId = context.getUser().getId();
        request.troopIds = sync.troopIds;
        routeMsg(context, request);
    }

    public static void routeUnSyncMapData(RequestContext context, long userId, int sid) {
        RPCRWUnSyncMapData.Request request = new RPCRWUnSyncMapData.Request();
        request.royalWarId = RoyalWarService.instance.getCurrentWar().getId();
        request.userId = userId;
        request.commonRequest.sid = sid;
        routeMsg(context, request);
    }

    public static void routeGetSmallMapData(RequestContext context, RPCGetSmallMapData.Request request) {
        request.royalWarId = RoyalWarService.instance.getCurrentWar().getId();
        request.userId = context.getUser().getId();
        RoyalWarFirstJoin firstJoin = RoyalService.instance.findFirstJoin(request.royalWarId, request.userId);
        if (firstJoin != null) {
            request.royalWarFindBoss = firstJoin.getMapSuperUserEndTime() > 0 && Time.nowInt() < firstJoin.getMapSuperUserEndTime();
        }
        routeMsg(context, request);
    }

//    public static void routeAddSoliders(long userId, long royalWarId, Map<Integer, Integer> soldiersMap) {
//        UserInfo user = AccountService.instance.getUserInfo(userId);
//        RPCRWAddSoldiers.Request request = new RPCRWAddSoldiers.Request();
//        request.royalWarId = royalWarId;
//        request.userId = userId;
//        request.soldiers = GameUtility.convertMapToIntList(soldiersMap);
//        routeMsg(user, request);
//    }

    public static void routeSyncCitySkin(long userId, long royalWarId) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        RPCRWSyncCitySkin.Request request = new RPCRWSyncCitySkin.Request();
        request.royalWarId = royalWarId;
        request.userId = userId;
        WorldUser wu = WorldUserManager.getInstance().getUserRead(user.getId());
        request.cityEffect = wu.getCityEffect();
        request.cityDecorationEffect = wu.getCityDecorationEffect();
        request.marchEffect = wu.getMarchEffect();
        routeMsg(user, request);
    }


}
