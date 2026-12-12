package com.camelgames.doomsdayserver.rpc.filter;

import java.util.List;

import com.camelgames.doomsdayserver.ServerEnums.SkillType;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCDismissRally;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetKingdomWarDefendTroops;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetMarchTroopInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetNpcInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetReinforceTroop;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetSmallMapData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCMoveCity;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCRecallMarch;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCRetreatBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSendBackRally;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSendBackReinforce;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSpeedUpMarch;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCStartMarch;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSync;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSyncMapData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSyncMapThumbnail;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUnSyncMapData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUnWatchBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUseItem;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUseSkill;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCWatchBattle;
import com.camelgames.doomsdayserver.royalwar.RoyalWarDataManager;
import com.camelgames.doomsdayserver.royalwar.RoyalWarRouter;
import com.camelgames.doomsdayserver.rpc.RPCFilter;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.rpc.RPCAction;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.google.common.collect.Lists;

public class RoyalWarForwardFilter implements RPCFilter {
    @Override
    public void before(RequestContext context) {
        boolean forwarded = forward(context);
        if (forwarded) {
            throw RPCExceptions.error(RPCErrorType.ErrorDropRequest);
        }
    }

    private boolean forward(RequestContext context) {
        if (context.getUser() != null && context.getUser().isLocalUser()) {
            WorldUser user = WorldUserManager.getInstance().getUserRead(context.getUser().getId());
            if (user == null || user.getRoyalWarId() == 0 || !user.isJoinRoyalWar()) {
                return false;
            }
            RPCAction action = context.getRpcMethod().getAction();
            switch (action) {
                case sync: {
                    RPCSync.Request request = (RPCSync.Request) context.getCurrentRequest();
                    if (request.troopIds != null) {
                        RoyalWarRouter.routeSyncTroop(context, request);
                        return true;
                    } else {
                        request.troopIds = null;
                        return false;
                    }
                }
                case syncMapData: {
                    RPCSyncMapData.Request request = (RPCSyncMapData.Request) context.getCurrentRequest();
                    if (request.serverId != null && RoyalWarDataManager.instance.getServerConfMap().containsKey(request.serverId)) {
                        RoyalWarRouter.routeSyncMapData(context, request);
                        return true;
                    }
                }
                break;
                case unSyncMapData: {
                    RPCUnSyncMapData.Request request = (RPCUnSyncMapData.Request) context.getCurrentRequest();
                    RoyalWarRouter.routeUnSyncMapData(context, context.getUser().getId(), request.commonRequest.sid);
                    return true;
                }
                case startMarch: {
                    RPCStartMarch.Request request = (RPCStartMarch.Request) context.getCurrentRequest();
                    RoyalWarRouter.routeStartMarch(context, request);
                    return true;
                }
                case retreatBattle: {
                    RPCRetreatBattle.Request request = (RPCRetreatBattle.Request) context.getCurrentRequest();
                    RoyalWarRouter.routeRetreatBattle(context, request);
                    return true;
                }
                case watchBattle: {
                    RPCWatchBattle.Request request = (RPCWatchBattle.Request) context.getCurrentRequest();
                    RoyalWarRouter.routeWatchBattle(context, request);
                    return true;
                }
                case unwatchBattle: {
                    RPCUnWatchBattle.Request request = (RPCUnWatchBattle.Request) context.getCurrentRequest();
                    RoyalWarRouter.routeUnwatchBattle(context, request);
                    return true;
                }
                case moveCity: {
                    RPCMoveCity.Request request = (RPCMoveCity.Request) context.getCurrentRequest();
                    RoyalWarRouter.routeUseItem(context, request.commonRequest.sid, GlobalType.itemMoveCityAdvance.id(), 0, 0, String.valueOf(request.x), String.valueOf(request.y),null);
                    return true;
                }
                case recallMarch: {
                    RPCRecallMarch.Request request = (RPCRecallMarch.Request) context.getCurrentRequest();
                    RoyalWarRouter.routeUseItem(context, request.commonRequest.sid, GlobalType.itemRecall.id(), 0, 1, request.troopId.toString(), null,null);
                    return true;
                }
                case sendBackReinforce: {
                    RPCSendBackReinforce.Request request = (RPCSendBackReinforce.Request) context.getCurrentRequest();
                    RoyalWarRouter.routeSendBackReinforce(context, request);
                    return true;
                }
                case sendBackRally: {
                    RPCSendBackRally.Request request = (RPCSendBackRally.Request) context.getCurrentRequest();
//                    RoyalWarRouter.routeSendBackRally(context, request);
                    return true;
                }
                case getNpcInfo: {
                    RPCGetNpcInfo.Request request = (RPCGetNpcInfo.Request) context.getCurrentRequest();
                    RoyalWarRouter.routeGetNpcInfo(context, request);
                    return true;
                }
                case useSkill: {
                    RPCUseSkill.Request request = (RPCUseSkill.Request) context.getCurrentRequest();
                    if (request.gid == SkillType.RecallAllTroop.id()) {
                        RoyalWarRouter.routeUseSkill(context, request);
                        return true;
                    }
                }
                break;
                case useItem: {
                    RPCUseItem.Request request = (RPCUseItem.Request) context.getCurrentRequest();
                    List<Integer> routeGids = Lists.newArrayList(GlobalType.itemMarchSpeepUp.id(), GlobalType.itemRecall.id(), GlobalType.itemMoveCityRandom.id());
                    if (routeGids.contains(request.gid)) {
                        RoyalWarRouter.routeUseItem(context, request.commonRequest.sid, request.gid, request.level, request.count, request.extData, null,request.targetUserId);
                        return true;
                    }
                }
                break;
                case getKingdomWarDefendTroops: {
                    RPCGetKingdomWarDefendTroops.Request request = (RPCGetKingdomWarDefendTroops.Request) context.getCurrentRequest();
                    RoyalWarRouter.routeGetKingdomWarDefendTroops(context, request);
                    return true;
                }
                case getReinforceTroop: {
                    RPCGetReinforceTroop.Request request = (RPCGetReinforceTroop.Request) context.getCurrentRequest();
                    RoyalWarRouter.routeGetReinforceTroop(context, request);
                    return true;
                }
                case speedUpMarch: {
                    RPCSpeedUpMarch.Request request = (RPCSpeedUpMarch.Request) context.getCurrentRequest();
                    RoyalWarRouter.routeUseItem(context, request.commonRequest.sid, request.gid, request.level, 1, String.valueOf(request.troopId), null,null);
                    return true;
                }
                case getMarchTroopInfo: {
                    RPCGetMarchTroopInfo.Request request = (RPCGetMarchTroopInfo.Request) context.getCurrentRequest();
                    RoyalWarRouter.routeGetMarchTroopInfo(context, request);
                    return true;
                }
                case dismissRally: {
                    RPCDismissRally.Request request = (RPCDismissRally.Request) context.getCurrentRequest();
//                    RoyalWarRouter.routeDismissRally(context, request);
                    return true;
                }
                case getSmallMapData: {
                    RPCGetSmallMapData.Request request = (RPCGetSmallMapData.Request) context.getCurrentRequest();
                    RoyalWarRouter.routeGetSmallMapData(context, request);
                    return true;
                }
                case syncMapThumbnail: {
                    RPCSyncMapThumbnail.Request request = (RPCSyncMapThumbnail.Request) context.getCurrentRequest();
                    if (request.serverId != null && RoyalWarDataManager.instance.getServerConfMap().containsKey(request.serverId)) {
                        RoyalWarRouter.routeSyncMapThumbnail(context, request);
                        return true;
                    }
                    break;
                }
                default:
                    return false;
            }
        }
        return false;
    }

    @Override
    public void after(RequestContext context) {

    }
}
