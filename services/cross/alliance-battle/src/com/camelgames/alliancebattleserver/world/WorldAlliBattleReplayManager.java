package com.camelgames.alliancebattleserver.world;

import java.util.concurrent.ConcurrentHashMap;

import com.camelgames.alliancebattleserver.service.LoggerService;

public class WorldAlliBattleReplayManager extends WorldEntityProcessor<WorldAlliBattleReplayRecordList> {
    public static WorldAlliBattleReplayManager instance;
    private ConcurrentHashMap<Long, WorldAlliBattleReplayRecordList> recordMap = new ConcurrentHashMap<Long, WorldAlliBattleReplayRecordList>();

    public WorldAlliBattleReplayManager() {
        instance = this;
    }

    @Override
    protected WorldAlliBattleReplayRecordList get(long id) {
        return recordMap.get(id);
    }

    public WorldAlliBattleReplayRecordList getRecordListWrite(long warId) {
        WorldAlliBattleReplayRecordList recordList = WorldEntityManager.instance.getEntity(WorldAlliBattleReplayRecordList.class, warId);
        if (recordList == null) {
            return null;
        } else {
            return recordList.begin(false);
        }
    }

    @Override
    protected void add(WorldAlliBattleReplayRecordList t) {
        recordMap.put(t.getId(), t);
        LoggerService.debug("add alliBattleReplayRecordList {}", t.getId());
    }

    @Override
    protected void update(WorldAlliBattleReplayRecordList t) {
        t.getSource().copyFrom(t);
    }

    @Override
    protected void delete(WorldAlliBattleReplayRecordList t) {
        recordMap.remove(t.getId());
        LoggerService.debug("remove alliBattleReplayRecordList {}", t.getId());

    }

}
