package com.camelgames.doomsdayserver.cross;

import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.cross.bean.AlliBattle;
import com.camelgames.doomsdayserver.cross.client.CrossServerProxy;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCWatcherEnterAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCWatcherSyncAlliBattle;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

public class AlliBattleWatcherManager {

    private static Map<Long, Long> watchMap = Maps.newConcurrentMap();
    private static Map<Long, Long> barrageMap = Maps.newConcurrentMap();

    public static void watch(long userId, long warId) {
        LoggerService.trace("AlliBattleLive user watch batle user:{},war:{}", userId, warId);
        watchMap.put(userId, warId);
    }

    public static void unwatch(long userId) {
        LoggerService.trace("AlliBattleLive user unwatch batle user:{}", userId);
        watchMap.remove(userId);
    }

    public static Set<Long> findWatchers(long warId) {
        Set<Long> watchers = Sets.newHashSet();
        LoggerService.trace("AlliBattleLive find war {} watchers:{}", warId, JsonUtils.toString(watchMap));
        for (Entry<Long, Long> ent : watchMap.entrySet()) {
            if (ent.getValue().longValue() == warId) {
                watchers.add(ent.getKey());
            }
        }
        return watchers;
    }

    public static void checkWatchers() {
        Set<Long> liveEnds = Sets.newHashSet();
        Set<Long> wars = Sets.newHashSet(watchMap.values());
        for (long warId : wars) {
            AlliBattle war = AlliBattleLiveManager.instance.findRecommentWar(warId);
            if (war == null) {
                war = AlliBattleLiveManager.instance.findAppointmentWar(warId);
            }
            if (war == null || war.isLiveEnd()) {
                liveEnds.add(warId);
                continue;
            }
        }
        for (Entry<Long, Long> ent : watchMap.entrySet()) {
            if (liveEnds.contains(ent.getValue())) {
                LoggerService.trace("AlliBattleLive user unwatch batle user:{},war:{}", ent.getKey(), watchMap.containsKey(ent.getKey()) ? watchMap.get(ent.getKey()) : 0);
                watchMap.remove(ent.getKey());
            }
        }
    }

    public static void watcherSyncAlliBattle(int battleServer) {
        LoggerService.debug("allibattle-reconnect battleserver:{}, watcher sync alli battle", battleServer);
        Map<Long, Long> map = Maps.newHashMap(watchMap);
        for (long userId : map.keySet()) {
            long warId = map.get(userId);
            AlliBattle war = AlliBattleLiveManager.instance.findRecommentWar(warId);
            if (war == null) {
                war = AlliBattleLiveManager.instance.findAppointmentWar(warId);
            }
            if (war == null || war.getBattleServerId() != battleServer) {
                continue;
            }
            WorldUser worldUser = WorldUserManager.getInstance().getUserRead(userId);
            if (!worldUser.isOnline()) {
                return;
            }

            RPCWatcherSyncAlliBattle.Request syncReq = new RPCWatcherSyncAlliBattle.Request();
            syncReq.toServerId = battleServer;
            syncReq.fromServerId = ConstantConfig.server_id;
            syncReq.userId = userId;
            syncReq.commonRequest.sid = 0;
            CrossServerProxy.instance.sendMessage(syncReq);

            RPCWatcherEnterAlliBattle.Request enterReq = new RPCWatcherEnterAlliBattle.Request();
            enterReq.toServerId = battleServer;
            enterReq.fromServerId = ConstantConfig.server_id;
            enterReq.userId = userId;
            enterReq.commonRequest.sid = 1;
            CrossServerProxy.instance.sendMessage(enterReq);
        }
    }

    public static void checkBarrage(long userId) {
        long lastBarrgeTime = barrageMap.containsKey(userId) ? barrageMap.get(userId) : 0;
        Assertion.isTrue(Time.nowLong() - lastBarrgeTime >= GlobalConf.instance.getAlliBattleBarrageTime() * Time.Second, RPCErrorType.ErrorChatFrequency, "user %d barrage too much", userId);
        lastBarrgeTime = Time.nowLong();
        barrageMap.put(userId, lastBarrgeTime);
    }

}
