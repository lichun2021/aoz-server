package com.camelgames.alliancebattleserver.world;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.camelgames.doomsdayserver.service.LoggerService;

public class AllianceWarBattleWatcherManager extends WorldEntityProcessor<AllianceWarBattleWatcher> {

    public static AllianceWarBattleWatcherManager instance;

    private Map<Long, AllianceWarBattleWatcher> battleWatcherMap = new ConcurrentHashMap<Long, AllianceWarBattleWatcher>();

    public AllianceWarBattleWatcherManager() {
        instance = this;
    }

    public AllianceWarBattleWatcher getBattleWatcherWrite(long battleId) {
        return getBattleWatcher(battleId, false);
    }

    public AllianceWarBattleWatcher getBattleWatcherRead(long battleId) {
        return getBattleWatcher(battleId, true);
    }

    private AllianceWarBattleWatcher getBattleWatcher(long battleId, boolean readOnly) {
        AllianceWarBattleWatcher battleWatcher = WorldEntityManager.instance.getEntity(AllianceWarBattleWatcher.class, battleId);
        if (battleWatcher == null) {
            return null;
        } else {
            return battleWatcher.begin(readOnly);
        }
    }

    @Override
    protected AllianceWarBattleWatcher get(long id) {
        return battleWatcherMap.get(id);

    }

    @Override
    protected void add(AllianceWarBattleWatcher t) {
        LoggerService.debug("add allianceWarBattleWatcher id:BattleWatcher{}", t.id);
        battleWatcherMap.put(t.id, t);

    }

    @Override
    protected void update(AllianceWarBattleWatcher t) {
        t.getSource().copyFrom(t);

    }

    @Override
    protected void delete(AllianceWarBattleWatcher t) {
        LoggerService.debug("remove allianceWarBattleWatcher id:BattleWatcher{}", t.id);
        battleWatcherMap.remove(t.getId());

    }

}
