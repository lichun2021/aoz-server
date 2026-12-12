package com.camelgames.royalwarserver.service;

import java.util.Collection;
import java.util.List;
import java.util.Set;

import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleRetreatUser;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleTroopData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCDeleteMarchingTroop;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetBattleResult;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCRetreatBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSendQuickFightBattleResult;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar.RPCRWItemBuy;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar.RPCRWItemEffect;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAllianceBattleTroop;
import com.camelgames.royalwarserver.bean.RoyalWarTroop;
import com.camelgames.royalwarserver.rpc.RequestContext;
import com.camelgames.royalwarserver.schedule.batch.RoyalBatchSyncAddMarchingTroopEvent;
import com.camelgames.royalwarserver.schedule.batch.RoyalBatchSyncAlliBattleEvent;
import com.camelgames.royalwarserver.schedule.batch.RoyalBatchSyncMapDataNodeEvent;
import com.camelgames.royalwarserver.schedule.batch.RoyalBatchSyncMapDataTroopEvent;
import com.camelgames.royalwarserver.schedule.batch.RoyalBatchSyncSpeedUpAllianceBattleTroopEvent;
import com.camelgames.royalwarserver.service.battle.RoyalBattleResult;
import com.camelgames.royalwarserver.world.RoyalBattle;
import com.camelgames.royalwarserver.world.RoyalMapNode;
import com.camelgames.royalwarserver.world.RoyalMarchingTroop;
import com.camelgames.royalwarserver.world.WorldRoyalMessage;
import com.camelgames.royalwarserver.world.WorldRoyalMessageManager;
import com.camelgames.royalwarserver.world.WorldRoyalUser;
import com.camelgames.royalwarserver.world.WorldRoyalUserManager;
import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Lists;
import com.google.common.collect.Multimap;
import com.google.common.collect.Sets;

public class RoyalOptimizeManager {

    public static void sendAddMarchingTroopMessage(RoyalBattle battle, BattleTroopData armyData, RoyalMapNode toNode) {
        RoyalBatchSyncAddMarchingTroopEvent.delaySync(battle.getWatcherIds(), armyData, toNode);
    }

    public static void sendUpdateSpeedUpAllianceBattleTroopMessage(Collection<Long> userIds, RoyalWarTroop troopInfo) {
        RoyalBatchSyncSpeedUpAllianceBattleTroopEvent.delaySync(userIds, troopInfo);
    }

    public static void sendGetBattleResultMessage(RoyalBattle battle, RoyalBattleResult battleResult) {
        Multimap<Integer, Long> multimaps = createMultimap(battle.getWatcherIds());
        for (int serverId : multimaps.keySet()) {
            RPCGetBattleResult.Response msg = RoyalViewService.instance.createGetBattleResultMessage(battle.getId(), battleResult.isAttackerWin);
            msg.users = Lists.newArrayList(multimaps.get(serverId));
            RequestContext.addWorldMessage(new WorldRoyalMessage(serverId, msg));
        }
    }

    public static void sendRetreatBattleMessage(Collection<Long> watchers, BattleRetreatUser retreatUser, RoyalMapNode mapNode) {
        Set<Long> users = Sets.newHashSet(watchers);
        for (long watcher : users) {
            RPCRetreatBattle.Response response = RoyalViewService.instance.createRetreatBattleMessage(retreatUser, mapNode);
            WorldRoyalMessageManager.instance.sendToUser(watcher, response);
        }
    }

    public static void sendSendQuickFightBattleResult(Collection<Long> watchers, long troopId, boolean isAttackerWin) {
        Set<Long> users = Sets.newHashSet(watchers);
        for (long watcherId : users) {
            RPCSendQuickFightBattleResult.Response message = RoyalViewService.instance.createSendQuickFightBattleResult(troopId, isAttackerWin);
            WorldRoyalMessageManager.instance.sendToUser(watcherId, message);
        }
    }

    public static void sendDeleteMarchingTroop(Collection<Long> watchers, long troopId, long battleId) {
        Set<Long> users = Sets.newHashSet(watchers);
        for (long watcher : users) {
            RPCDeleteMarchingTroop.Response message = RoyalViewService.instance.createDeleteMarchingTroopMessage(troopId, battleId);
            WorldRoyalMessageManager.instance.sendToUser(watcher, message);
        }
    }

    public static void sendSyncAllianceBattle(Collection<Long> watchers, List<ViewAllianceBattleTroop> addViews, List<ViewAllianceBattleTroop> updateViews, List<Long> deleteViews, long warId) {
        RoyalBatchSyncAlliBattleEvent.delaySync(watchers, addViews, updateViews, deleteViews, warId);
    }

    public static void sendSyncMapDataMapNodeMessage(Collection<Long> watcherIds, RoyalMapNode node, boolean createOrUpdate) {
        RoyalBatchSyncMapDataNodeEvent.delaySync(watcherIds, createOrUpdate, node);
    }

    public static void sendSyncMapDataMarchingTroopMessage(Collection<Long> watcherIds, RoyalMarchingTroop troop, boolean createOrUpdate) {
        if (troop == null)
            return;
        RoyalBatchSyncMapDataTroopEvent.delaySync(watcherIds, createOrUpdate, troop);
    }

    private static Multimap<Integer, Long> createMultimap(Collection<Long> userIds) {
        Set<Long> users = Sets.newHashSet(userIds);
        Multimap<Integer, Long> map = ArrayListMultimap.create();
        for (long userId : users) {
            WorldRoyalUser lu = WorldRoyalUserManager.getInstance().getUserRead(userId);
            if (lu == null) {
                continue;
            }
            map.put(lu.getServerId(), lu.getId());
        }
        return map;
    }

    public static void sendItemEffectMessage(Collection<Long> watchers, int x,int y, int itemGid) {
        Set<Long> users = Sets.newHashSet(watchers);
        for (long watcherId : users) {
            RPCRWItemEffect.Response message = new RPCRWItemEffect.Response();
            message.x = x;
            message.y = y;
            message.itemGid = itemGid;
            message.success = true;
            
            WorldRoyalMessageManager.instance.sendToUser(watcherId, message);
        }
    }

}
