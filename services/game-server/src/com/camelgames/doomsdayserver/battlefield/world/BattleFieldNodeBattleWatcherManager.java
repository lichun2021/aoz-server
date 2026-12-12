package com.camelgames.doomsdayserver.battlefield.world;

import java.util.ArrayList;
import java.util.List;

import org.jboss.netty.util.internal.ConcurrentHashMap;

import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.world.WorldEntityManager;
import com.google.common.collect.Lists;

public class BattleFieldNodeBattleWatcherManager extends WorldEntityProcessorProxy<BattleFieldNodeBattleWatcher> {
    public BattleFieldNodeBattleWatcherManager(WorldEntityManager worldEntityManager) {
        super(worldEntityManager);
        // TODO Auto-generated constructor stub
    }

    private ConcurrentHashMap<Long, BattleFieldNodeBattleWatcher> nodeBattleWatcherMap = new ConcurrentHashMap<Long, BattleFieldNodeBattleWatcher>();

    @Override
    protected BattleFieldNodeBattleWatcher get(long id) {
        return nodeBattleWatcherMap.get(id);
    }

    @Override
    protected void add(BattleFieldNodeBattleWatcher t) {
        LoggerService.trace("add battleWatcher tid:{}", t.getId());
        nodeBattleWatcherMap.put(t.getId(), t);
    }

    @Override
    protected void update(BattleFieldNodeBattleWatcher t) {
        ((BattleFieldNodeBattleWatcher) t.getSourceFromProxy()).copyFromByProxy(t);
    }

    @Override
    protected void delete(BattleFieldNodeBattleWatcher t) {
        LoggerService.trace("remove battleWatcher tid:{}", t.getId());
        nodeBattleWatcherMap.remove(t.getId());
    }

    private BattleFieldNodeBattleWatcher getWriteBattleWatcher(long battleId) {
        BattleFieldNodeBattleWatcher watcher = worldEntityManager.getEntity(BattleFieldNodeBattleWatcher.class, battleId);
        if (watcher == null) {
            return null;
        } else {
            return watcher.beginByTransmit(false);
        }
    }

    public void addBattleWatcher(long battleId) {
        BattleFieldNodeBattleWatcher watcher = new BattleFieldNodeBattleWatcher(battleId);
        watcher.create();
    }

    public void addWatcher(long userId, long battleId) {
        BattleFieldNodeBattleWatcher watcher = getWriteBattleWatcher(battleId);
        if (watcher == null) {
            LoggerService.debug("addNodebattleWatcher error battleId:{},userId:{} watcher is null", battleId, userId);
            return;
        }
        watcher.add(userId);
        watcher.update();

    }

    public void removeWatcher(long userId, long battleId) {
        LoggerService.trace("removeWatcher battleId:{},userId:{}", battleId, userId);
        BattleFieldNodeBattleWatcher watcher = getWriteBattleWatcher(battleId);
        if (watcher != null) {
            watcher.remove(userId);
            watcher.update();
        }
    }

    public void removeAllBattleWatcher(long battleId) {
        BattleFieldNodeBattleWatcher watcher = getWriteBattleWatcher(battleId);
        if (watcher != null) {
            watcher.delete();
        }
    }

    public List<Long> getNodeBattleWatchers(long battleId) {
        BattleFieldNodeBattleWatcher troops = getWriteBattleWatcher(battleId);
        return troops == null ? new ArrayList<Long>() : Lists.newArrayList(troops.get().keySet());

    }

}
