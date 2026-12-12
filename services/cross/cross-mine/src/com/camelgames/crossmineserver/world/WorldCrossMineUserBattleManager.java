package com.camelgames.crossmineserver.world;

import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;

import com.camelgames.crossmineserver.bean.CrossMineServerUserBattle;
import com.camelgames.crossmineserver.service.CrossMineService;
import com.camelgames.crossmineserver.service.CrossMineLoggerService;

public class WorldCrossMineUserBattleManager extends WorldCrossMineEntityProcessor<WorldCrossMineUserBattle> {

    private ConcurrentHashMap<Long, WorldCrossMineUserBattle> userMap = new ConcurrentHashMap<Long, WorldCrossMineUserBattle>();

    private WorldCrossMineUserBattle getUserBattle(long id, boolean readOnly) {
        WorldCrossMineUserBattle userBattle = WorldCrossMineEntityManager.instance.getEntity(WorldCrossMineUserBattle.class, id);
        if (userBattle == null) {
            return null;
        }
        return userBattle.begin(readOnly);
    }

    public WorldCrossMineUserBattle getUserBattleRead(long id) {
        return getUserBattle(id, true);
    }

    public WorldCrossMineUserBattle getUserBattleWrite(long id) {
        return getUserBattle(id, false);
    }

    @Override
    protected void add(WorldCrossMineUserBattle t) {
        userMap.put(t.getId(), t);
    }

    @Override
    protected void update(WorldCrossMineUserBattle t) {
        t.getSource().copyFrom(t);
    }

    @Override
    protected void delete(WorldCrossMineUserBattle alliance) {
        userMap.remove(alliance.getId());
    }

    @Override
    protected WorldCrossMineUserBattle get(long id) {
        WorldCrossMineUserBattle userBattle = this.userMap.get(id);
        if (userBattle == null) {
            synchronized (this) {
                userBattle = this.loadUserBattle(id);
            }
        }
        return userBattle;
    }

    public WorldCrossMineUserBattle loadUserBattle(long userId) {
        WorldCrossMineUserBattle worldUserBattle = null;
        try {
            CrossMineServerUserBattle userBattle = CrossMineService.instance.getOrCreateUserBattle(userId);
            if (userBattle != null) {
                worldUserBattle = new WorldCrossMineUserBattle(userId);
                worldUserBattle.create();
                fillData(worldUserBattle, userBattle);
            }
        } catch (Exception e) {
            CrossMineLoggerService.error("load user battle " + userId + " error", e);
        }
        return worldUserBattle;
    }

    public void fillData(WorldCrossMineUserBattle worldUserBattle, CrossMineServerUserBattle userBattle) {
        worldUserBattle.setDefenceRecord(new TreeMap<Long, Integer>(userBattle.getDefenceRecord()));
        worldUserBattle.setHistoryRecord(new TreeMap<>(userBattle.getHistoryRecord()));
        worldUserBattle.setRefreshTime(userBattle.getRefreshTime());
        worldUserBattle.setNodeId(userBattle.getNodeId());
    }

    public static WorldCrossMineUserBattleManager getInstance() {
        return WorldCrossMineEntityManager.instance.getProcessor(WorldCrossMineUserBattle.class);
    }

    public void refreshUserBattle(CrossMineServerUserBattle userBattle) {
        WorldCrossMineUserBattle worldUserBattle = this.getUserBattleWrite(userBattle.getUserId());
        this.fillData(worldUserBattle, userBattle);
        worldUserBattle.update();
    }

}
