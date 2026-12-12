package com.camelgames.expeditionwarserver.world;

import java.util.concurrent.ConcurrentHashMap;

import com.camelgames.expeditionwarserver.service.ExpeditionService;
import com.camelgames.expeditionwarserver.service.ExpeditionWarFlagService;
import com.camelgames.expeditionwarserver.service.LoggerService;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWar;

public class WorldExpeditionWarManager extends WorldExpeditionEntityProcessor<WorldExpeditionWar> {

    private ConcurrentHashMap<Long, WorldExpeditionWar> wars = new ConcurrentHashMap<Long, WorldExpeditionWar>();

    private WorldExpeditionWar getWar(long id, boolean readOnly) {
        WorldExpeditionWar war = WorldExpeditionEntityManager.instance.getEntity(WorldExpeditionWar.class, id, WorldExpeditionEntity.NoWar);
        if (war == null) {
            return null;
        }
        return war.begin(readOnly);
    }

    public WorldExpeditionWar getWarRead(long id) {
        return getWar(id, true);
    }

    public WorldExpeditionWar getWarWrite(long id) {
        return getWar(id, false);
    }

    public WorldExpeditionWar loadWorldWar(long warId) {
        WorldExpeditionWar worldWar = null;
        try {
            ExpeditionWar war = ExpeditionService.instance.findExpeditionWar(warId);
            if (war != null) {
                worldWar = new WorldExpeditionWar(warId);
                worldWar.create();
                fillData(worldWar);
            }
        } catch (Exception e) {
            LoggerService.error("load war " + warId + "error ", e);
        }
        return worldWar;
    }

    @Override
    public void add(WorldExpeditionWar t) {
        wars.put(t.getId(), t);
    }

    @Override
    public void update(WorldExpeditionWar t) {
        t.getSource().copyFrom(t);
    }

    @Override
    public void delete(WorldExpeditionWar t) {
        wars.remove(t.getId());
    }

    @Override
    public WorldExpeditionWar get(long id) {
        WorldExpeditionWar worldWar = this.wars.get(id);
        if (worldWar == null) {
            worldWar = loadWorldWar(id);
        }
        return worldWar;
    }

    public void fillData(WorldExpeditionWar worldWar) {
        ExpeditionWar war = ExpeditionService.instance.findExpeditionWar(worldWar.getId());
        worldWar.setStartTime(war.getStartTime());
        worldWar.setEndTime(war.getEndTime());
        worldWar.setWarType(war.getWarType());
        worldWar.setWarStatus(war.getWarStatus());
        worldWar.setFight1(war.getFight1());
        worldWar.setFight1End(war.getFight1End());
        worldWar.setFight2(war.getFight2());
        worldWar.setFight2End(war.getFight2End());
        worldWar.setFight3(war.getFight3());
        worldWar.setFight3End(war.getFight3End());
        worldWar.setBattleServerId(war.getBattleServerId());
        worldWar.setActivityId(war.getActivityId());
        worldWar.setWinServerId(war.getWinServer());
        worldWar.setSeasonIdx(war.getSeasonIdx());
        worldWar.setLoopIdx(war.getLoopIdx());
        worldWar.setFlagServerIds(ExpeditionWarFlagService.instance.findFlagServerIds(worldWar.getId()));
    }

    public void refreshWar(long warId) {
        WorldExpeditionWar worldWar = getWarWrite(warId);
        fillData(worldWar);
        worldWar.update();
    }

    public static WorldExpeditionWarManager getInstance() {
        return WorldExpeditionEntityManager.instance.getProcessor(WorldExpeditionWar.class, WorldExpeditionEntity.NoWar);
    }

    @Override
    protected long getWarId() {
        return WorldExpeditionEntity.NoWar;
    }

}
