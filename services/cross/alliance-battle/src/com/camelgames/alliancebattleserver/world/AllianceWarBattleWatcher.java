package com.camelgames.alliancebattleserver.world;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;

import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.world.MapOperation;
import com.camelgames.doomsdayserver.world.MapOperator;
import com.camelgames.tools.JsonUtils;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

public class AllianceWarBattleWatcher extends WorldEntity {
    private MapOperator<Long, Long> users;

    public AllianceWarBattleWatcher(long id) {
        this.id = id;
        Map<Long, Long> m = Maps.newConcurrentMap();
        this.users = new MapOperator<Long, Long>(m);
    }

    @Override
    protected WorldEntity copyTo() {
        AllianceWarBattleWatcher obj = new AllianceWarBattleWatcher(this.id);
        obj.users = new MapOperator<Long, Long>(Collections.synchronizedMap(new LinkedHashMap<Long, Long>(users.get())));
        return obj;
    }

    @Override
    protected void copyFrom(WorldEntity entity) {
        AllianceWarBattleWatcher obj = (AllianceWarBattleWatcher) entity;
        for (MapOperation op : obj.users.getOperations()) {
            op.execute(users);
        }
    }

    public boolean contain(long userId) {
        return users.getMap().containsKey(userId);
    }

    @Override
    protected ReentrantLock getLock() {
        return null;
    }

    public List<Long> getWatcherIds() {
        return Lists.newArrayList(users.get().values());
    }

    public void addWatcher(long watcherId) {
        LoggerService.debug("add battleWatcher:battleWatcher{},users:{},new:{}", id, JsonUtils.toString(users.get().values()), watcherId);
        users.put(watcherId, watcherId);
    }

    public void removeWatcher(long watcherId) {
        LoggerService.debug("remove battleWatcher:battleWatcher{},users:{},new:{}", id, JsonUtils.toString(users.get().values()), watcherId);
        users.remove(watcherId);
    }

}
