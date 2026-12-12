package com.camelgames.legendwarserver.service;

import java.util.Collection;
import java.util.List;
import java.util.Set;

import com.camelgames.legendwarserver.bean.LegendWarTroop;
import com.camelgames.legendwarserver.rpc.RequestContext;
import com.camelgames.legendwarserver.schedule.batch.LegendBatchSyncAddMarchingTroopEvent;
import com.camelgames.legendwarserver.schedule.batch.LegendBatchSyncAlliBattleEvent;
import com.camelgames.legendwarserver.schedule.batch.LegendBatchSyncMapDataNodeEvent;
import com.camelgames.legendwarserver.schedule.batch.LegendBatchSyncMapDataTroopEvent;
import com.camelgames.legendwarserver.schedule.batch.LegendBatchSyncSpeedUpAllianceBattleTroopEvent;
import com.camelgames.legendwarserver.service.battle.LegendBattleResult;
import com.camelgames.legendwarserver.world.LegendBattle;
import com.camelgames.legendwarserver.world.LegendMapNode;
import com.camelgames.legendwarserver.world.LegendMarchingTroop;
import com.camelgames.legendwarserver.world.WorldLegendMessage;
import com.camelgames.legendwarserver.world.WorldLegendMessageManager;
import com.camelgames.legendwarserver.world.WorldLegendUser;
import com.camelgames.legendwarserver.world.WorldLegendUserManager;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleRetreatUser;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleTroopData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCAddMarchingTroop;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCDeleteMarchingTroop;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetBattleResult;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCRetreatBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSendQuickFightBattleResult;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUpdateSpeedUpAllianceBattleTroop;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar.RPCLWSyncAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar.RPCLWSyncMapData;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAllianceBattleTroop;
import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Lists;
import com.google.common.collect.Multimap;
import com.google.common.collect.Sets;

public class LegendOptimizeManager {

    public static void sendAddMarchingTroopMessage(LegendBattle battle, BattleTroopData armyData, LegendMapNode toNode) {
//        Multimap<Integer, Long> multimaps = createMultimap(battle.getWatcherIds());
//        for (int serverId : multimaps.keySet()) {
//            RPCAddMarchingTroop.Response msg = LegendViewService.instance.createAddMarchingTroopMessage(armyData, toNode);
//            msg.users = Lists.newArrayList(multimaps.get(serverId));
//            RequestContext.addWorldMessage(new WorldLegendMessage(serverId, msg));
//        }
        LegendBatchSyncAddMarchingTroopEvent.delaySync(battle.getWatcherIds(), armyData, toNode);
    }

    public static void sendUpdateSpeedUpAllianceBattleTroopMessage(Collection<Long> userIds, LegendWarTroop troopInfo) {
//        Multimap<Integer, Long> multimaps = createMultimap(userIds);
//        for (int serverId : multimaps.keySet()) {
//            RPCUpdateSpeedUpAllianceBattleTroop.Response msg = new RPCUpdateSpeedUpAllianceBattleTroop.Response();
//            msg.id = troopInfo.getId();
//            msg.timeleft = troopInfo.getTimeLeft() / 1000;
//            msg.totalTime = troopInfo.getTotalTime() / 1000;
//            msg.arriveTime = troopInfo.getEndMarchTime();
//            LegendViewService.instance.fillResponseMessage(msg);
//            msg.users = Lists.newArrayList(multimaps.get(serverId));
//            RequestContext.addWorldMessage(new WorldLegendMessage(serverId, msg));
//        }
        LegendBatchSyncSpeedUpAllianceBattleTroopEvent.delaySync(userIds, troopInfo);
    }

    public static void sendGetBattleResultMessage(LegendBattle battle, LegendBattleResult battleResult) {
        Multimap<Integer, Long> multimaps = createMultimap(battle.getWatcherIds());
        for (int serverId : multimaps.keySet()) {
            RPCGetBattleResult.Response msg = LegendViewService.instance.createGetBattleResultMessage(battle.getId(), battleResult.isAttackerWin);
            msg.users = Lists.newArrayList(multimaps.get(serverId));
            RequestContext.addWorldMessage(new WorldLegendMessage(serverId, msg));
        }
    }

    public static void sendRetreatBattleMessage(Collection<Long> watchers, BattleRetreatUser retreatUser, LegendMapNode mapNode) {
        Set<Long> users = Sets.newHashSet(watchers);
        for (long watcher : users) {
            RPCRetreatBattle.Response response = LegendViewService.instance.createRetreatBattleMessage(retreatUser, mapNode);
            WorldLegendMessageManager.instance.sendToUser(watcher, response);
        }
    }

    public static void sendSendQuickFightBattleResult(Collection<Long> watchers, long troopId, boolean isAttackerWin) {
        Set<Long> users = Sets.newHashSet(watchers);
        for (long watcherId : users) {
            RPCSendQuickFightBattleResult.Response message = LegendViewService.instance.createSendQuickFightBattleResult(troopId, isAttackerWin);
            WorldLegendMessageManager.instance.sendToUser(watcherId, message);
        }
    }

    public static void sendDeleteMarchingTroop(Collection<Long> watchers, long troopId, long battleId) {
        Set<Long> users = Sets.newHashSet(watchers);
        for (long watcher : users) {
            RPCDeleteMarchingTroop.Response message = LegendViewService.instance.createDeleteMarchingTroopMessage(troopId, battleId);
            WorldLegendMessageManager.instance.sendToUser(watcher, message);
        }
    }

    public static void sendSyncAllianceBattle(Collection<Long> watchers, List<ViewAllianceBattleTroop> addViews, List<ViewAllianceBattleTroop> updateViews, List<Long> deleteViews) {
//        Multimap<Integer, Long> multimaps = createMultimap(watchers);
//        for (int serverId : multimaps.keySet()) {
//            RPCLWSyncAlliBattle.Response resp = new RPCLWSyncAlliBattle.Response();
//            LegendViewService.instance.fillResponseMessage(resp);
//            resp.commonResponse.getCreate().allianceBattles = addViews;
//            resp.commonResponse.getUpdate().allianceBattles = updateViews;
//            resp.commonResponse.getDelete().allianceBattles = deleteViews;
//            resp.users = Lists.newArrayList(multimaps.get(serverId));
//            RequestContext.addWorldMessage(new WorldLegendMessage(serverId, resp));
//        }
        LegendBatchSyncAlliBattleEvent.delaySync(watchers, addViews, updateViews, deleteViews);
    }

    public static void sendSyncMapDataMapNodeMessage(Collection<Long> watcherIds, LegendMapNode node, boolean createOrUpdate) {
//        Multimap<Integer, Long> multimaps = createMultimap(watcherIds);
//        for (int serverId : multimaps.keySet()) {
//            RPCLWSyncMapData.Response msg = createOrUpdate ? LegendViewService.instance.createMapNodeMessage(node) : LegendViewService.instance.createRemoveMapNodeMessage(node);
//            msg.users = Lists.newArrayList(multimaps.get(serverId));
//            RequestContext.addWorldMessage(new WorldLegendMessage(serverId, msg));
//        }
        LegendBatchSyncMapDataNodeEvent.delaySync(watcherIds, createOrUpdate, node);
    }

    public static void sendSyncMapDataMarchingTroopMessage(Collection<Long> watcherIds, LegendMarchingTroop troop, boolean createOrUpdate) {
        if (troop == null)
            return;
//        Multimap<Integer, Long> multimaps = createMultimap(watcherIds);
//        for (int serverId : multimaps.keySet()) {
//            RPCLWSyncMapData.Response msg = createOrUpdate ? LegendViewService.instance.createUpdateTroopMessage(troop) : LegendViewService.instance.createRemoveTroopMessage(troop);
//            msg.users = Lists.newArrayList(multimaps.get(serverId));
//            RequestContext.addWorldMessage(new WorldLegendMessage(serverId, msg));
//        }
        LegendBatchSyncMapDataTroopEvent.delaySync(watcherIds, createOrUpdate, troop);
    }

    private static Multimap<Integer, Long> createMultimap(Collection<Long> userIds) {
        Set<Long> users = Sets.newHashSet(userIds);
        Multimap<Integer, Long> map = ArrayListMultimap.create();
        for (long userId : users) {
            WorldLegendUser lu = WorldLegendUserManager.getInstance().getUserRead(userId);
            if (lu == null) {
                continue;
            }
            map.put(lu.getServerId(), lu.getId());
        }
        return map;
    }

}
