package com.camelgames.doomsdayserver.world;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.google.common.collect.Lists;

public class WorldAlliPveWatcherManager extends WorldEntityProcessor<WorldAlliPveWatcher> {
    private ConcurrentHashMap<Long, WorldAlliPveWatcher> warUsers = new ConcurrentHashMap<Long, WorldAlliPveWatcher>();

    @Override
    protected WorldAlliPveWatcher get(long id) {
        return warUsers.get(id);
    }

    @Override
    protected void add(WorldAlliPveWatcher t) {
        warUsers.put(t.getId(), t);

    }

    @Override
    protected void update(WorldAlliPveWatcher t) {
        t.getSource().copyFrom(t);
    }

    public WorldAlliPveWatcher getWatcherRead(long id) {
        return getWatchers(id, true);
    }

    public WorldAlliPveWatcher getWatcherWrite(long id) {
        return getWatchers(id, false);
    }

    public WorldAlliPveWatcher getWatchers(long id, boolean readOnly) {
        WorldAlliPveWatcher watcher = WorldEntityManager.instance.getEntity(WorldAlliPveWatcher.class, id);
        if (watcher == null) {
            return null;
        } else {
            return watcher.begin(readOnly);
        }
    }

    @Override
    protected void delete(WorldAlliPveWatcher t) {
        warUsers.remove(t.getId());
    }

    public List<Long> getWatchersInWar(long allianceWarId) {
        WorldAlliPveWatcher watcher = getWatcherRead(allianceWarId);
        if (watcher == null) {
            return new ArrayList<Long>();
        } else {
            return Lists.newArrayList(watcher.get().values());
        }
    }

    public void removeWatcherUser(long warId, long userId) {
        LoggerService.trace("PveWatcher remove watchers warId:{},userId:{}", warId, userId);
        WorldAlliPveWatcher watcher = getWatcherWrite(warId);
        watcher.remove(userId);
        watcher.update();
    }

    public void enterAllianceRaid(long warId, long userId) {
        LoggerService.trace("PveWatcher add watchers warId:{},userId:{}", warId, userId);
        WorldAlliPveWatcher watcher = getWatcherWrite(warId);
        watcher.add(userId, userId);
        watcher.update();

    }

    public void createWatcher(long id) {
        WorldAlliPveWatcher watcher = getWatcherWrite(id);
        if (watcher != null) {
            watcher.delete();
        }
        watcher = new WorldAlliPveWatcher(id);
        watcher.create();

        if (!Bootstrap.isStarted()) {
            watcher.commit();
        }
    }

    public void removeWatcher(long id) {
        WorldAlliPveWatcher watcher = getWatcherWrite(id);
        if (watcher != null) {
            watcher.delete();
        }
    }

    public static WorldAlliPveWatcherManager getInstance() {
        return WorldEntityManager.instance.getProcessor(WorldAlliPveWatcher.class);
    }
}
