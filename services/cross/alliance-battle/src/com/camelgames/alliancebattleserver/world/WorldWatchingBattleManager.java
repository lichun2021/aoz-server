package com.camelgames.alliancebattleserver.world;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

import com.camelgames.alliancebattleserver.service.LoggerService;
import com.camelgames.doomsdayserver.GameEnums.CrossWarStatus;
import com.camelgames.doomsdayserver.cross.bean.AlliBattle;
import com.camelgames.tools.Time;

public class WorldWatchingBattleManager extends WorldEntityProcessor<WorldWatchingBattle> {
    private ConcurrentHashMap<Long, WorldWatchingBattle> map = new ConcurrentHashMap<Long, WorldWatchingBattle>();

    public static WorldWatchingBattleManager instance;

    public WorldWatchingBattleManager() {
        instance = this;
    }
    
    public WorldWatchingBattle getWatchingBattleRead(long id) {
        WorldWatchingBattle war = WorldEntityManager.instance.getEntity(WorldWatchingBattle.class, id);
        if (war == null) {
            return null;
        }
        return war.begin(true);
    }

    public WorldWatchingBattle getWatchingBattleWrite(long id) {
        WorldWatchingBattle war = WorldEntityManager.instance.getEntity(WorldWatchingBattle.class, id);
        if (war == null) {
            return null;
        }
        return war.begin(false);
    }

    @Override
    protected WorldWatchingBattle get(long id) {
        return map.get(id);
    }

    @Override
    protected void add(WorldWatchingBattle t) {
        map.put(t.getId(), t);

    }

    @Override
    protected void update(WorldWatchingBattle t) {
        t.getSource().copyFrom(t);

    }

    @Override
    protected void delete(WorldWatchingBattle t) {
        LoggerService.debug("delete world watching battle:{},startTime:{},endTime:{}", t.getId(), t.getStartTime(), t.getEndTime());
        map.remove(t.getId());
    }

    // TODO 重启的时候 已经结束的战斗 直播还没结束 这种情况没有处理
    public void createWatchingWar(AlliBattle alliWar) {
        WorldWatchingBattle watchingBattle = getWatchingBattleWrite(alliWar.getId());
        if (watchingBattle == null) {
            watchingBattle = new WorldWatchingBattle();
            watchingBattle.copyFromEntity(alliWar);
            watchingBattle.create();
        }
    }

    public void finishWatchingBattleState(long warId, CrossWarStatus status) {
        LoggerService.debug("finish war:{},status:{}", warId, status);
        WorldWatchingBattle watchingBattle = WorldWatchingBattleManager.instance.getWatchingBattleWrite(warId);
        if (watchingBattle != null) {
            watchingBattle.finishWarFinishTime(Time.nowLong(), status);
            watchingBattle.update();
        } else {
            LoggerService.debug("finish watching battle war:{},status:{} is null", warId, status);
        }
    }

    public void deleteWatchingBattle(long warId) {
        WorldWatchingBattle watchingBattle = WorldWatchingBattleManager.instance.getWatchingBattleWrite(warId);
        watchingBattle.delete();
    }

    public List<Long> getAllWatchingBattle() {
        List<Long> warIds = new ArrayList<Long>();
        for (WorldWatchingBattle battle : map.values()) {
            warIds.add(battle.getId());
        }
        return warIds;
    }

    public void addWatchServer(long warId, int watchServer) {
        WorldWatchingBattle battle = get(warId);
        if (battle != null) {
            battle.addWatchServer(watchServer);
        }
    }

}
