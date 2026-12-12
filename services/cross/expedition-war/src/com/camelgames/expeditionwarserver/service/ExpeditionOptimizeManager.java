package com.camelgames.expeditionwarserver.service;

import java.util.Collection;
import java.util.List;
import java.util.Set;

import com.camelgames.expeditionwarserver.bean.ExpeditionWarTroop;
import com.camelgames.expeditionwarserver.rpc.RequestContext;
import com.camelgames.expeditionwarserver.schedule.batch.ExpeditionBatchSyncAddMarchingTroopEvent;
import com.camelgames.expeditionwarserver.schedule.batch.ExpeditionBatchSyncAlliBattleEvent;
import com.camelgames.expeditionwarserver.schedule.batch.ExpeditionBatchSyncMapDataNodeEvent;
import com.camelgames.expeditionwarserver.schedule.batch.ExpeditionBatchSyncMapDataTroopEvent;
import com.camelgames.expeditionwarserver.schedule.batch.ExpeditionBatchSyncSpeedUpAllianceBattleTroopEvent;
import com.camelgames.expeditionwarserver.service.battle.ExpeditionBattleResult;
import com.camelgames.expeditionwarserver.world.ExpeditionBattle;
import com.camelgames.expeditionwarserver.world.ExpeditionMapNode;
import com.camelgames.expeditionwarserver.world.ExpeditionMarchingTroop;
import com.camelgames.expeditionwarserver.world.WorldExpeditionMessage;
import com.camelgames.expeditionwarserver.world.WorldExpeditionMessageManager;
import com.camelgames.expeditionwarserver.world.WorldExpeditionUser;
import com.camelgames.expeditionwarserver.world.WorldExpeditionUserManager;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleRetreatUser;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleTroopData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCDeleteMarchingTroop;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetBattleResult;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCRetreatBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSendQuickFightBattleResult;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWSyncAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWSyncMapData;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAllianceBattleTroop;
import com.camelgames.doomsdayserver.schedule.batch.BatchSyncMapDataTroopEvent;
import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Lists;
import com.google.common.collect.Multimap;
import com.google.common.collect.Sets;

public class ExpeditionOptimizeManager {

    public static void sendAddMarchingTroopMessage(ExpeditionBattle battle, BattleTroopData armyData, ExpeditionMapNode toNode) {
//        Multimap<Integer, Long> multimaps = createMultimap(battle.getWatcherIds());
//        for (int serverId : multimaps.keySet()) {
//            RPCAddMarchingTroop.Response msg = ExpeditionViewService.instance.createAddMarchingTroopMessage(armyData, toNode);
//            msg.users = Lists.newArrayList(multimaps.get(serverId));
//            RequestContext.addWorldMessage(new WorldExpeditionMessage(serverId, msg));
//        }
        ExpeditionBatchSyncAddMarchingTroopEvent.delaySync(battle.getWatcherIds(), armyData, toNode);
    }

    public static void sendUpdateSpeedUpAllianceBattleTroopMessage(Collection<Long> userIds, ExpeditionWarTroop troopInfo) {
//        Multimap<Integer, Long> multimaps = createMultimap(userIds);
//        for (int serverId : multimaps.keySet()) {
//            RPCUpdateSpeedUpAllianceBattleTroop.Response msg = new RPCUpdateSpeedUpAllianceBattleTroop.Response();
//            msg.id = troopInfo.getId();
//            msg.timeleft = troopInfo.getTimeLeft() / 1000;
//            msg.totalTime = troopInfo.getTotalTime() / 1000;
//            msg.arriveTime = troopInfo.getEndMarchTime();
//            ExpeditionViewService.instance.fillResponseMessage(msg);
//            msg.users = Lists.newArrayList(multimaps.get(serverId));
//            RequestContext.addWorldMessage(new WorldExpeditionMessage(serverId, msg));
//        }
        ExpeditionBatchSyncSpeedUpAllianceBattleTroopEvent.delaySync(userIds, troopInfo);
    }

    public static void sendGetBattleResultMessage(ExpeditionBattle battle, ExpeditionBattleResult battleResult) {
        Multimap<Integer, Long> multimaps = createMultimap(battle.getWatcherIds());
        for (int serverId : multimaps.keySet()) {
            RPCGetBattleResult.Response msg = ExpeditionViewService.instance.createGetBattleResultMessage(battle.getId(), battleResult.isAttackerWin);
            msg.users = Lists.newArrayList(multimaps.get(serverId));
            RequestContext.addWorldMessage(new WorldExpeditionMessage(serverId, msg));
        }
    }

    public static void sendRetreatBattleMessage(Collection<Long> watchers, BattleRetreatUser retreatUser, ExpeditionMapNode mapNode) {
        Multimap<Integer, Long> multimaps = createMultimap(watchers);
        for (int serverId : multimaps.keys()) {
            RPCRetreatBattle.Response msg = ExpeditionViewService.instance.createRetreatBattleMessage(retreatUser, mapNode);
            msg.users = Lists.newArrayList(multimaps.get(serverId));
            RequestContext.addWorldMessage(new WorldExpeditionMessage(serverId, msg));
        }
    }

    public static void sendSendQuickFightBattleResult(Collection<Long> watchers, long troopId, boolean isAttackerWin) {
        Multimap<Integer, Long> multimaps = createMultimap(watchers);
        for (int serverId : multimaps.keys()) {
            RPCSendQuickFightBattleResult.Response msg = ExpeditionViewService.instance.createSendQuickFightBattleResult(troopId, isAttackerWin);
            msg.users = Lists.newArrayList(multimaps.get(serverId));
            RequestContext.addWorldMessage(new WorldExpeditionMessage(serverId, msg));
        }
    }

    public static void sendDeleteMarchingTroop(Collection<Long> watchers, long troopId, long battleId) {
        Multimap<Integer, Long> multimaps = createMultimap(watchers);
        for (int serverId : multimaps.keys()) {
            RPCDeleteMarchingTroop.Response msg = ExpeditionViewService.instance.createDeleteMarchingTroopMessage(troopId, battleId);
            msg.users = Lists.newArrayList(multimaps.get(serverId));
            RequestContext.addWorldMessage(new WorldExpeditionMessage(serverId, msg));
        }
    }

    public static void sendSyncAllianceBattle(Collection<Long> watchers, List<ViewAllianceBattleTroop> addViews, List<ViewAllianceBattleTroop> updateViews, List<Long> deleteViews) {
//        Multimap<Integer, Long> multimaps = createMultimap(watchers);
//        for (int serverId : multimaps.keySet()) {
//            RPCEWSyncAlliBattle.Response resp = new RPCEWSyncAlliBattle.Response();
//            ExpeditionViewService.instance.fillResponseMessage(resp);
//            resp.commonResponse.getCreate().allianceBattles = addViews;
//            resp.commonResponse.getUpdate().allianceBattles = updateViews;
//            resp.commonResponse.getDelete().allianceBattles = deleteViews;
//            resp.users = Lists.newArrayList(multimaps.get(serverId));
//            RequestContext.addWorldMessage(new WorldExpeditionMessage(serverId, resp));
//        }
        ExpeditionBatchSyncAlliBattleEvent.delaySync(watchers, addViews, updateViews, deleteViews);
    }

    public static void sendSyncMapDataMapNodeMessage(Collection<Long> watcherIds, ExpeditionMapNode node, boolean createOrUpdate) {
//        Multimap<Integer, Long> multimaps = createMultimap(watcherIds);
//        for (int serverId : multimaps.keySet()) {
//            RPCEWSyncMapData.Response msg = createOrUpdate ? ExpeditionViewService.instance.createMapNodeMessage(node) : ExpeditionViewService.instance.createRemoveMapNodeMessage(node);
//            msg.users = Lists.newArrayList(multimaps.get(serverId));
//            RequestContext.addWorldMessage(new WorldExpeditionMessage(serverId, msg));
//        }
        ExpeditionBatchSyncMapDataNodeEvent.delaySync(watcherIds, createOrUpdate, node);
    }

    public static void sendSyncMapDataMarchingTroopMessage(Collection<Long> watcherIds, ExpeditionMarchingTroop troop, boolean createOrUpdate) {
        if (troop == null)
            return;
//        Multimap<Integer, Long> multimaps = createMultimap(watcherIds);
//        for (int serverId : multimaps.keySet()) {
//            RPCEWSyncMapData.Response msg = createOrUpdate ? ExpeditionViewService.instance.createUpdateTroopMessage(troop) : ExpeditionViewService.instance.createRemoveTroopMessage(troop);
//            msg.users = Lists.newArrayList(multimaps.get(serverId));
//            RequestContext.addWorldMessage(new WorldExpeditionMessage(serverId, msg));
//        }
        ExpeditionBatchSyncMapDataTroopEvent.delaySync(watcherIds, createOrUpdate, troop);
    }

    private static Multimap<Integer, Long> createMultimap(Collection<Long> userIds) {
        Set<Long> users = Sets.newHashSet(userIds);
        Multimap<Integer, Long> map = ArrayListMultimap.create();
        for (long userId : users) {
            WorldExpeditionUser lu = WorldExpeditionUserManager.getInstance().getUserRead(userId);
            if (lu == null) {
                continue;
            }
            map.put(lu.getServerId(), lu.getId());
        }
        return map;
    }

}
