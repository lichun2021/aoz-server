package com.camelgames.legendwarserver.world;

import java.util.concurrent.ConcurrentHashMap;

import com.camelgames.legendwarserver.service.LegendService;
import com.camelgames.legendwarserver.service.LoggerService;
import com.camelgames.doomsdayserver.legendwar.bean.LegendWar;

public class WorldLegendWarManager extends WorldLegendEntityProcessor<WorldLegendWar> {

    private ConcurrentHashMap<Long, WorldLegendWar> wars = new ConcurrentHashMap<Long, WorldLegendWar>();

    private WorldLegendWar getWar(long id, boolean readOnly) {
        WorldLegendWar war = WorldLegendEntityManager.instance.getEntity(WorldLegendWar.class, id, WorldLegendEntity.NoWar);
        if (war == null) {
            return null;
        }
        return war.begin(readOnly);
    }

    public WorldLegendWar getWarRead(long id) {
        return getWar(id, true);
    }

    public WorldLegendWar getWarWrite(long id) {
        return getWar(id, false);
    }

    public WorldLegendWar loadWorldWar(long warId) {
        WorldLegendWar worldWar = null;
        try {
            LegendWar war = LegendService.instance.findLegendWar(warId);
            if (war != null) {
                worldWar = new WorldLegendWar(warId);
                worldWar.create();
                fillData(worldWar);
            }
        } catch (Exception e) {
            LoggerService.error("load war " + warId + "error ", e);
        }
        return worldWar;
    }

    @Override
    public void add(WorldLegendWar t) {
        wars.put(t.getId(), t);
    }

    @Override
    public void update(WorldLegendWar t) {
        t.getSource().copyFrom(t);
    }

    @Override
    public void delete(WorldLegendWar t) {
        wars.remove(t.getId());
    }

    @Override
    public WorldLegendWar get(long id) {
        WorldLegendWar worldWar = this.wars.get(id);
        if (worldWar == null) {
            worldWar = loadWorldWar(id);
        }
        return worldWar;
    }

    public void fillData(WorldLegendWar worldWar) {
        LegendWar war = LegendService.instance.findLegendWar(worldWar.getId());
        worldWar.setStartTime(war.getStartTime());
        worldWar.setEndTime(war.getEndTime());
        worldWar.setStatus(war.getStatus());
        worldWar.setFight1(war.getFight1());
        worldWar.setFight1End(war.getFight1End());
        worldWar.setFight2(war.getFight2());
        worldWar.setFight2End(war.getFight2End());
        worldWar.setFight3(war.getFight3());
        worldWar.setFight3End(war.getFight3End());
        worldWar.setFight4(war.getFight4());
        worldWar.setFight4End(war.getFight4End());
        worldWar.setServers(war.getServers());
        worldWar.setBattleServerId(war.getBattleServerId());
    }

    public void refreshWar(long warId) {
        WorldLegendWar worldWar = getWarWrite(warId);
        fillData(worldWar);
        worldWar.update();
    }

    public static WorldLegendWarManager getInstance() {
        return WorldLegendEntityManager.instance.getProcessor(WorldLegendWar.class, WorldLegendEntity.NoWar);
    }

    @Override
    protected long getWarId() {
        return WorldLegendEntity.NoWar;
    }

}
