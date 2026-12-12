package com.camelgames.survialwarserver.service;

import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleRetreatUser;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleTroopData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCDeleteMarchingTroop;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetBattleResult;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCRetreatBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSendQuickFightBattleResult;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAllianceBattleTroop;
import com.camelgames.survialwarserver.bean.SurvivalWarTroop;
import com.camelgames.survialwarserver.rpc.RequestContext;
import com.camelgames.survialwarserver.schedule.batch.SurvivalBatchSyncAddMarchingTroopEvent;
import com.camelgames.survialwarserver.schedule.batch.SurvivalBatchSyncAlliBattleEvent;
import com.camelgames.survialwarserver.schedule.batch.SurvivalBatchSyncAllianceInBattleEvent;
import com.camelgames.survialwarserver.schedule.batch.SurvivalBatchSyncMapDataNodeEvent;
import com.camelgames.survialwarserver.schedule.batch.SurvivalBatchSyncMapDataTroopEvent;
import com.camelgames.survialwarserver.schedule.batch.SurvivalBatchSyncSpeedUpAllianceBattleTroopEvent;
import com.camelgames.survialwarserver.service.battle.SurvivalBattleResult;
import com.camelgames.survialwarserver.world.SurvivalBattle;
import com.camelgames.survialwarserver.world.SurvivalMapNode;
import com.camelgames.survialwarserver.world.SurvivalMarchingTroop;
import com.camelgames.survialwarserver.world.WorldSurvivalMessage;
import com.camelgames.survialwarserver.world.WorldSurvivalMessageManager;
import com.camelgames.survialwarserver.world.WorldSurvivalUser;
import com.camelgames.survialwarserver.world.WorldSurvivalUserManager;
import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Lists;
import com.google.common.collect.Multimap;
import com.google.common.collect.Sets;

import java.util.Collection;
import java.util.List;
import java.util.Set;

public class SurvivalOptimizeManager {

    public static void sendAddMarchingTroopMessage(SurvivalBattle battle, BattleTroopData armyData, SurvivalMapNode toNode) {
        SurvivalBatchSyncAddMarchingTroopEvent.delaySync(battle.getWatcherIds(), armyData, toNode);
    }

    public static void sendUpdateSpeedUpAllianceBattleTroopMessage(Collection<Long> userIds, SurvivalWarTroop troopInfo) {
        SurvivalBatchSyncSpeedUpAllianceBattleTroopEvent.delaySync(userIds, troopInfo);
    }

    public static void sendGetBattleResultMessage(SurvivalBattle battle, SurvivalBattleResult battleResult) {
        Multimap<Integer, Long> multimaps = createMultimap(battle.getWatcherIds());
        for (int serverId : multimaps.keySet()) {
            RPCGetBattleResult.Response msg = SurvivalViewService.instance.createGetBattleResultMessage(battle.getId(), battleResult.isAttackerWin);
            msg.users = Lists.newArrayList(multimaps.get(serverId));
            RequestContext.addWorldMessage(new WorldSurvivalMessage(serverId, msg));
        }
    }

    public static void sendRetreatBattleMessage(Collection<Long> watchers, BattleRetreatUser retreatUser, SurvivalMapNode mapNode) {
        Set<Long> users = Sets.newHashSet(watchers);
        for (long watcher : users) {
            RPCRetreatBattle.Response response = SurvivalViewService.instance.createRetreatBattleMessage(retreatUser, mapNode);
            WorldSurvivalMessageManager.instance.sendToUser(watcher, response);
        }
    }

    public static void sendSendQuickFightBattleResult(Collection<Long> watchers, long troopId, boolean isAttackerWin) {
        Set<Long> users = Sets.newHashSet(watchers);
        for (long watcherId : users) {
            RPCSendQuickFightBattleResult.Response message = SurvivalViewService.instance.createSendQuickFightBattleResult(troopId, isAttackerWin);
            WorldSurvivalMessageManager.instance.sendToUser(watcherId, message);
        }
    }

    public static void sendDeleteMarchingTroop(Collection<Long> watchers, long troopId, long battleId) {
        Set<Long> users = Sets.newHashSet(watchers);
        for (long watcher : users) {
            RPCDeleteMarchingTroop.Response message = SurvivalViewService.instance.createDeleteMarchingTroopMessage(troopId, battleId);
            WorldSurvivalMessageManager.instance.sendToUser(watcher, message);
        }
    }

    public static void sendSyncAllianceBattle(Collection<Long> watchers, List<ViewAllianceBattleTroop> addViews, List<ViewAllianceBattleTroop> updateViews, List<Long> deleteViews) {
        SurvivalBatchSyncAlliBattleEvent.delaySync(watchers, addViews, updateViews, deleteViews);
    }

    public static void sendSyncMapDataMapNodeMessage(Collection<Long> watcherIds, SurvivalMapNode node, boolean createOrUpdate) {
        SurvivalBatchSyncMapDataNodeEvent.delaySync(watcherIds, createOrUpdate, node);
    }

    public static void sendSyncMapDataMarchingTroopMessage(Collection<Long> watcherIds, SurvivalMarchingTroop troop, boolean createOrUpdate) {
        if (troop == null)
            return;
        SurvivalBatchSyncMapDataTroopEvent.delaySync(watcherIds, createOrUpdate, troop);
    }

    public static void sendSyncAllianceInBattleMessage(long allianceId, boolean inBattle) {
        SurvivalBatchSyncAllianceInBattleEvent.delaySync(allianceId, inBattle);
    }

    private static Multimap<Integer, Long> createMultimap(Collection<Long> userIds) {
        Set<Long> users = Sets.newHashSet(userIds);
        Multimap<Integer, Long> map = ArrayListMultimap.create();
        for (long userId : users) {
            WorldSurvivalUser lu = WorldSurvivalUserManager.getInstance().getUserRead(userId);
            if (lu == null) {
                continue;
            }
            map.put(lu.getServerId(), lu.getId());
        }
        return map;
    }

}
