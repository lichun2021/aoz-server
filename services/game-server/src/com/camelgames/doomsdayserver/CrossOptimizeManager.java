package com.camelgames.doomsdayserver;

import java.util.Collection;
import java.util.List;

import com.camelgames.doomsdayserver.bean.TroopInfo;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleRetreatUser;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleTroopData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCDeleteMarchingTroop;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetBattleResult;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCRetreatBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSendQuickFightBattleResult;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSyncMapData;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMapData;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMapNode;
import com.camelgames.doomsdayserver.schedule.batch.BatchSyncAddMarchingTroopEvent;
import com.camelgames.doomsdayserver.schedule.batch.BatchSyncMapDataNodeEvent;
import com.camelgames.doomsdayserver.schedule.batch.BatchSyncMapDataTroopEvent;
import com.camelgames.doomsdayserver.schedule.batch.BatchSyncSpeedUpAllianceBattleTroopEvent;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.SystemConfigService;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.MarchingTroop;
import com.camelgames.doomsdayserver.world.PortalLine;
import com.camelgames.doomsdayserver.world.WorldMapManager;
import com.camelgames.doomsdayserver.world.WorldMessageManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.google.common.collect.Lists;

/**
 * 必须注意: 这里是针对业务上层做的优化
 * 
 * 发送给localUsers的数据, 必须是相同的Response, 可以MessagePackEncoder reuse message
 * 
 * 发送给crossUsers的数据, 合并成一条消息发过去
 */
public class CrossOptimizeManager {

    public static void sendUpdateSpeedUpAllianceBattleTroopMessage(Collection<Long> watcherIds, TroopInfo troopInfo) {
        List<Long> localWatchers = Lists.newArrayList();
        List<Long> crossWatchers = Lists.newArrayList();
        spiltLocalCrossUserList(watcherIds, localWatchers, crossWatchers);
        if (!localWatchers.isEmpty()) {
//          RPCUpdateSpeedUpAllianceBattleTroop.Response localResp = ViewService.instance.createUpdateSpeedUpAllianceBattleTroopMessage(troopInfo);
//          WorldMessageManager.instance.send(localWatchers, localResp);
            BatchSyncSpeedUpAllianceBattleTroopEvent.delaySync(localWatchers, troopInfo);
        }
        if (!crossWatchers.isEmpty()) {
//            RPCUpdateSpeedUpAllianceBattleTroop.Response crossResp = ViewService.instance.createUpdateSpeedUpAllianceBattleTroopMessage(troopInfo);
//            crossResp.users = crossWatchers;
//            WorldMessageManager.instance.send(crossResp.users.get(0), crossResp);
            BatchSyncSpeedUpAllianceBattleTroopEvent.delaySync(crossWatchers, troopInfo);
        }
    }

    public static void sendAddMarchingTroopMessage(Collection<Long> watcherIds, BattleTroopData troopData, MapNode mapNode) {
        List<Long> localWatchers = Lists.newArrayList();
        List<Long> crossWatchers = Lists.newArrayList();
        spiltLocalCrossUserList(watcherIds, localWatchers, crossWatchers);
        if (!localWatchers.isEmpty()) {
//            RPCAddMarchingTroop.Response localResp = ViewService.instance.createAddMarchingTroopMessage(troopData, mapNode);
//            WorldMessageManager.instance.send(localWatchers, localResp);
            BatchSyncAddMarchingTroopEvent.delaySync(localWatchers, troopData, mapNode);
        }
        if (!crossWatchers.isEmpty()) {
//            RPCAddMarchingTroop.Response crossResp = ViewService.instance.createAddMarchingTroopMessage(troopData, mapNode);
//            crossResp.users = crossWatchers;
//            WorldMessageManager.instance.send(crossResp.users.get(0), crossResp);
            BatchSyncAddMarchingTroopEvent.delaySync(crossWatchers, troopData, mapNode);
        }
    }

    public static void sendRetreatBattleMessage(Collection<Long> watcherIds, BattleRetreatUser retreatUser, MapNode mapNode) {
        List<Long> localWatchers = Lists.newArrayList();
        List<Long> crossWatchers = Lists.newArrayList();
        spiltLocalCrossUserList(watcherIds, localWatchers, crossWatchers);
        if (!localWatchers.isEmpty()) {
            RPCRetreatBattle.Response localResp = ViewService.instance.createRetreatBattleMessage(retreatUser, mapNode);
            WorldMessageManager.instance.send(localWatchers, localResp);
        }
        if (!crossWatchers.isEmpty()) {
            RPCRetreatBattle.Response crossResp = ViewService.instance.createRetreatBattleMessage(retreatUser, mapNode);
            crossResp.users = crossWatchers;
            WorldMessageManager.instance.send(crossResp.users.get(0), crossResp);
        }
    }

    public static void sendGetBattleResultMessage(Collection<Long> watcherIds, long battleId, boolean attackerWin) {
        List<Long> localWatchers = Lists.newArrayList();
        List<Long> crossWatchers = Lists.newArrayList();
        spiltLocalCrossUserList(watcherIds, localWatchers, crossWatchers);
        if (!localWatchers.isEmpty()) {
            RPCGetBattleResult.Response localResp = ViewService.instance.createGetBattleResultMessage(battleId, attackerWin);
            WorldMessageManager.instance.send(localWatchers, localResp);
        }
        if (!crossWatchers.isEmpty()) {
            RPCGetBattleResult.Response crossResp = ViewService.instance.createGetBattleResultMessage(battleId, attackerWin);
            crossResp.users = crossWatchers;
            WorldMessageManager.instance.send(crossResp.users.get(0), crossResp);
        }
    }

    public static void sendQuickFightBattleResultMessage(Collection<Long> watcherIds, long troopId, MapNode mapNode, boolean isAttackerWin) {
        List<Long> localWatchers = Lists.newArrayList();
        List<Long> crossWatchers = Lists.newArrayList();
        spiltLocalCrossUserList(watcherIds, localWatchers, crossWatchers);
        if (!localWatchers.isEmpty()) {
            RPCSendQuickFightBattleResult.Response localResp = ViewService.instance.createSendQuickFightBattleResult(troopId, isAttackerWin);
            WorldMessageManager.instance.send(localWatchers, localResp);
        }
        if (!crossWatchers.isEmpty()) {
            RPCSendQuickFightBattleResult.Response crossResp = ViewService.instance.createSendQuickFightBattleResult(troopId, isAttackerWin);
            crossResp.users = crossWatchers;
            WorldMessageManager.instance.send(crossResp.users.get(0), crossResp);
        }
    }

    public static void sendDeelteMarchingTroopMessage(Collection<Long> watcherIds, long troopId, long battleId) {
        List<Long> localWatchers = Lists.newArrayList();
        List<Long> crossWatchers = Lists.newArrayList();
        spiltLocalCrossUserList(watcherIds, localWatchers, crossWatchers);
        if (!localWatchers.isEmpty()) {
            RPCDeleteMarchingTroop.Response localResp = ViewService.instance.createDeleteMarchingTroopMessage(troopId, battleId);
            WorldMessageManager.instance.send(localWatchers, localResp);
        }
        if (!crossWatchers.isEmpty()) {
            RPCDeleteMarchingTroop.Response crossResp = ViewService.instance.createDeleteMarchingTroopMessage(troopId, battleId);
            crossResp.users = crossWatchers;
            WorldMessageManager.instance.send(crossResp.users.get(0), crossResp);
        }
    }

    private static void spiltLocalCrossUserList(Collection<Long> watcherIds, List<Long> localWatchers, List<Long> crossWatchers) {
        List<Long> newWatcherIds = Lists.newArrayList(watcherIds);
        for (long userId : newWatcherIds) {
            if (WorldUserManager.getInstance().isOnline(userId)) {
                WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
                if (wu.isLocalUser()) {
                    localWatchers.add(userId);
                } else {
                    crossWatchers.add(userId);
                }
            }
        }
    }

    public static void sendSyncMapDataMapNodeMessage(Collection<Long> watcherIds, MapNode node, boolean createOrUpdate) {
        List<Long> localWatchers = Lists.newArrayList();
        List<Long> crossWatchers = Lists.newArrayList();
        spiltLocalCrossUserList(watcherIds, localWatchers, crossWatchers);
        if (!localWatchers.isEmpty()) {
//            for (long uid : localWatchers) {
//                RPCSyncMapData.Response localResp = createOrUpdate ? ViewService.instance.createMapNodeMessage(node) : ViewService.instance.createRemoveMapNodeMessage(node);
//                WorldMessageManager.instance.send(uid, localResp);
//            }
            BatchSyncMapDataNodeEvent.delaySync(localWatchers, createOrUpdate, node);
        }
        if (!crossWatchers.isEmpty()) {
//            RPCSyncMapData.Response crossResp = createOrUpdate ? ViewService.instance.createMapNodeMessage(node) : ViewService.instance.createRemoveMapNodeMessage(node);
//            crossResp.users = crossWatchers;
//            WorldMessageManager.instance.sendBatchNoMergeSyncMapDataCross(crossResp.users.get(0), crossResp);
            BatchSyncMapDataNodeEvent.delaySync(crossWatchers, createOrUpdate, node);
        }
    }

    public static void sendSyncMapDataMarchingTroopMessage(Collection<Long> watcherIds, MarchingTroop troop, boolean createOrUpdate) {
        if (troop == null)
            return;
        List<Long> localWatchers = Lists.newArrayList();
        List<Long> crossWatchers = Lists.newArrayList();
        spiltLocalCrossUserList(watcherIds, localWatchers, crossWatchers);
        if (!localWatchers.isEmpty()) {
//            for (long uid : localWatchers) {
//                RPCSyncMapData.Response localResp = createOrUpdate ? ViewService.instance.createUpdateTroopMessage(troop) : ViewService.instance.createRemoveTroopMessage(troop);
//                WorldMessageManager.instance.send(uid, localResp);
//            }
            BatchSyncMapDataTroopEvent.delaySync(localWatchers, createOrUpdate, troop);
        }
        if (!crossWatchers.isEmpty()) {
//            RPCSyncMapData.Response crossResp = createOrUpdate ? ViewService.instance.createUpdateTroopMessage(troop) : ViewService.instance.createRemoveTroopMessage(troop);
//            crossResp.users = crossWatchers;
//            WorldMessageManager.instance.sendBatchNoMergeSyncMapDataCross(crossResp.users.get(0), crossResp);
            BatchSyncMapDataTroopEvent.delaySync(crossWatchers, createOrUpdate, troop);
        }
    }

    public static void sendSyncMapDataViewPortMessage(Collection<Long> watcherIds, long viewportId) {
        List<Long> localWatchers = Lists.newArrayList();
        List<Long> crossWatchers = Lists.newArrayList();
        spiltLocalCrossUserList(watcherIds, localWatchers, crossWatchers);
        if (!localWatchers.isEmpty()) {
            for (long uid : localWatchers) {
                RPCSyncMapData.Response localResp = ViewService.instance.createMapNodeMessage(uid, viewportId);
                WorldMessageManager.instance.send(uid, localResp);
            }
        }
        if (!crossWatchers.isEmpty()) {
            RPCSyncMapData.Response crossResp = ViewService.instance.createMapNodeMessage(0, viewportId);
            crossResp.users = crossWatchers;
            WorldMessageManager.instance.sendBatchNoMergeSyncMapDataCross(crossResp.users.get(0), crossResp);
        }
    }

    public static void sendSyncMapDataPortalLineMesage(Collection<Long> watcherIds, PortalLine portalLine, boolean createOrUpdate) {
        List<Long> localWatchers = Lists.newArrayList();
        List<Long> crossWatchers = Lists.newArrayList();
        spiltLocalCrossUserList(watcherIds, localWatchers, crossWatchers);
        if (!localWatchers.isEmpty()) {
            for (long uid : localWatchers) {
                RPCSyncMapData.Response localResp = createOrUpdate ? ViewService.instance.createUpdatePortalLineMessage(portalLine) : ViewService.instance.createRemovePortalLineMessage(portalLine);
                WorldMessageManager.instance.send(uid, localResp);
            }
        }
        if (!crossWatchers.isEmpty()) {
            RPCSyncMapData.Response crossResp = createOrUpdate ? ViewService.instance.createUpdatePortalLineMessage(portalLine) : ViewService.instance.createRemovePortalLineMessage(portalLine);
            crossResp.users = crossWatchers;
            WorldMessageManager.instance.sendBatchNoMergeSyncMapDataCross(crossResp.users.get(0), crossResp);
        }
    }

    public static void sendSyncMapDataUpdateUsersViewPort(Collection<Long> watcherIds, long viewportNodeId) {
        RPCSyncMapData.Response crossNoCityMsg = null;
        for (long watcherId : watcherIds) {
            UserInfo user = AccountService.instance.getUserInfo(watcherId);
            if (user.isLocalUser()) {
                RPCSyncMapData.Response msg = new RPCSyncMapData.Response();
                ViewService.instance.fillResponseMessage(msg);
                ViewMapData mapData = ViewService.instance.createViewportMapData(user.getId(), viewportNodeId);
                msg.mapData = mapData;
                if (SystemConfigService.instance.isMoveCityViewPort()) {
                    WorldMapManager.instance.changeUserViewport(user.getId(), viewportNodeId);
                }
                MapNode cityNode = MapNodeManager.getInstance().getMapNodeRead(user.getCityNodeId());
                ViewMapNode view = ViewService.instance.createMapNodeView(user.getId(), cityNode);
                if (view != null)
                    msg.mapData.getNodes().add(view);

                WorldMessageManager.instance.send(user.getId(), msg);
            } else {
                MapNode cityNode = MapNodeManager.getInstance().getMapNodeRead(user.getCityNodeId());
                ViewMapNode view = ViewService.instance.createMapNodeView(user.getId(), cityNode);
                if (view != null) {
                    RPCSyncMapData.Response msg = new RPCSyncMapData.Response();
                    ViewService.instance.fillResponseMessage(msg);
                    ViewMapData mapData = ViewService.instance.createViewportMapData(user.getId(), viewportNodeId);
                    msg.mapData = mapData;
                    if (SystemConfigService.instance.isMoveCityViewPort()) {
                        WorldMapManager.instance.changeUserViewport(user.getId(), viewportNodeId);
                    }
                    msg.mapData.getNodes().add(view);
                    WorldMessageManager.instance.send(user.getId(), msg);
                } else {
                    if (crossNoCityMsg == null) {
                        crossNoCityMsg = new RPCSyncMapData.Response();
                        crossNoCityMsg.users = Lists.newArrayList();
                        ViewService.instance.fillResponseMessage(crossNoCityMsg);
                        ViewMapData mapData = ViewService.instance.createViewportMapData(0, viewportNodeId);
                        crossNoCityMsg.mapData = mapData;
                    }
                    WorldMapManager.instance.changeUserViewport(user.getId(), viewportNodeId);
                    crossNoCityMsg.users.add(user.getId());
                }
            }
            if (crossNoCityMsg != null && crossNoCityMsg.users != null && !crossNoCityMsg.users.isEmpty()) {
                WorldMessageManager.instance.sendBatchNoMergeSyncMapDataCross(crossNoCityMsg.users.get(0), crossNoCityMsg);
            }
        }
    }

}
