package com.camelgames.valleywarserver.world;

import java.util.concurrent.ConcurrentHashMap;

import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyWar;
import com.camelgames.valleywarserver.service.LoggerService;
import com.camelgames.valleywarserver.service.ValleyWarManager;

public class WorldValleyWarManager extends WorldEntityProcessor<WorldValleyWar> {

    public static WorldValleyWarManager instance = null;

    private ConcurrentHashMap<Long, WorldValleyWar> wars = new ConcurrentHashMap<Long, WorldValleyWar>();

    public WorldValleyWarManager() {
        instance = this;
    }

    private WorldValleyWar getWar(long id, boolean readOnly) {
        WorldValleyWar war = WorldEntityManager.instance.getEntity(WorldValleyWar.class, id);
        if (war == null) {
            return null;
        }
        return war.begin(readOnly);
    }

    public WorldValleyWar getWarRead(long id) {
        return getWar(id, true);
    }

    public WorldValleyWar getWarWrite(long id) {
        return getWar(id, false);
    }

    public WorldValleyWar loadWorldWar(long warId) {
        WorldValleyWar worldWar = null;
        try {
            ValleyWar war = ValleyWarManager.instance.findWar(warId);
            if (war != null) {
                worldWar = new WorldValleyWar(warId);
                worldWar.create();
                fillData(worldWar);
            }
        } catch (Exception e) {
            LoggerService.debug("load war " + warId + " error", e);
        }
        return worldWar;
    }

    @Override
    protected WorldValleyWar get(long id) {
        WorldValleyWar worldWar = this.wars.get(id);
        if (worldWar == null) {
            worldWar = loadWorldWar(id);
        }
        return worldWar;
    }

    @Override
    protected void add(WorldValleyWar t) {
        wars.put(t.getId(), t);
    }

    @Override
    protected void update(WorldValleyWar t) {
        t.getSource().copyFrom(t);
    }

    @Override
    protected void delete(WorldValleyWar t) {
        wars.remove(t.getId());
    }

    public void fillData(WorldValleyWar worldWar) {
        ValleyWar war = ValleyWarManager.instance.findWar(worldWar.getId());
        worldWar.setStartTime(war.getStartTime());
        worldWar.setEndTime(war.getEndTime());
        worldWar.setActId(war.getActId());
        worldWar.setBattleServerId(war.getBattleServerId());
        worldWar.setAttAllianceId(war.getAttAllianceId());
        worldWar.setDefAllianceId(war.getDefAllianceId());
        worldWar.setGroupId(war.getGroupId());
        worldWar.setAtkScore(war.getAtkScore());
        worldWar.setDefScore(war.getDefScore());
    }

    public void refreshWar(long warId) {
        WorldValleyWar worldWar = this.getWarWrite(warId);
        fillData(worldWar);
        worldWar.update();
    }

}
