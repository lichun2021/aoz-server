package com.camelgames.royalwarserver.world;

import com.camelgames.doomsdayserver.royalwar.bean.RoyalWar;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalWarFlagUser;
import com.camelgames.royalwarserver.service.LoggerService;
import com.camelgames.royalwarserver.service.RoyalService;
import com.camelgames.royalwarserver.service.RoyalWarFlagService;

import java.util.concurrent.ConcurrentHashMap;

public class WorldRoyalWarManager extends WorldRoyalEntityProcessor<WorldRoyalWar> {

    private ConcurrentHashMap<Long, WorldRoyalWar> wars = new ConcurrentHashMap<Long, WorldRoyalWar>();

    private WorldRoyalWar getWar(long id, boolean readOnly) {
        WorldRoyalWar war = WorldRoyalEntityManager.instance.getEntity(WorldRoyalWar.class, id, WorldRoyalEntity.NoWar, WorldRoyalEntity.NoBattleField);
        if (war == null) {
            return null;
        }
        return war.begin(readOnly);
    }

    public WorldRoyalWar getWarRead(long id) {
        return getWar(id, true);
    }

    public WorldRoyalWar getWarWrite(long id) {
        return getWar(id, false);
    }

    public WorldRoyalWar loadWorldWar(long warId) {
        WorldRoyalWar worldWar = null;
        try {
            RoyalWar war = RoyalService.instance.findRoyalWar(warId);
            if (war != null) {
                worldWar = new WorldRoyalWar(warId);
                worldWar.create();
                fillData(worldWar, true);
            }
        } catch (Exception e) {
            LoggerService.error("load war " + warId + "error ", e);
        }
        return worldWar;
    }

    public void fillData(WorldRoyalWar worldWar, boolean firstLoad) {
        RoyalWar war = RoyalService.instance.findRoyalWar(worldWar.getId());
        worldWar.setStartTime(war.getStartTime());
        worldWar.setEndTime(war.getEndTime());
        worldWar.setStatus(war.getStatus());
        worldWar.setFight1S1(war.getFight1S1());
        worldWar.setFight1S2(war.getFight1S2());
        worldWar.setFight1S3(war.getFight1S3());
        worldWar.setFight1End(war.getFight1End());

        worldWar.setFight2S1(war.getFight2S1());
        worldWar.setFight2S2(war.getFight2S2());
        worldWar.setFight2S3(war.getFight2S3());
        worldWar.setFight2End(war.getFight2End());

        worldWar.setFight3S1(war.getFight3S1());
        worldWar.setFight3S2(war.getFight3S2());
        worldWar.setFight3S3(war.getFight3S3());
        worldWar.setFight3End(war.getFight3End());

        worldWar.setServers(war.getServers());
        worldWar.setBattleServerId(war.getBattleServerId());

        if (firstLoad) {
            RoyalWarFlagService.instance.findRoyalWarFlagUserByWarId(war.getId()).stream().forEach(l -> worldWar.refreshScore(l, war.getStatus()));
        }
    }
    
    public boolean isDelaySync(long warId) {
        WorldRoyalWar war = this.getWarRead(warId);
        if (war != null && war.inFight()) {
            return true;
        }
        return false;
    }

    @Override
    protected WorldRoyalWar get(long id) {
    	WorldRoyalWar worldWar = this.wars.get(id);
        if (worldWar == null) {
            worldWar = loadWorldWar(id);
        }
        return worldWar;
    }

    @Override
    protected void add(WorldRoyalWar worldRoyalWar) {
    	wars.put(worldRoyalWar.getId(), worldRoyalWar);
    }

    @Override
    protected void update(WorldRoyalWar worldRoyalWar) {
    	worldRoyalWar.getSource().copyFrom(worldRoyalWar);
    }

    @Override
    protected void delete(WorldRoyalWar worldRoyalWar) {
    	 wars.remove(worldRoyalWar.getId());
    }

    @Override
    protected long getWarId() {
        return WorldRoyalEntity.NoWar;
    }

    @Override
    protected int getBattleField() {
        return WorldRoyalEntity.NoBattleField;
    }

    public static WorldRoyalWarManager getInstance() {
        return WorldRoyalEntityManager.instance.getProcessor(WorldRoyalWar.class, WorldRoyalEntity.NoWar, WorldRoyalEntity.NoBattleField);
    }

    public void refreshWar(long warId) {
        WorldRoyalWar worldWar = getWarWrite(warId);
        fillData(worldWar, false);
        worldWar.update();
    }

    public void refreshScore(RoyalWarFlagUser flagUser) {
        WorldRoyalWar worldWar = WorldRoyalWarManager.getInstance().getWarWrite(flagUser.getWarId());
        worldWar.refreshScore(flagUser, worldWar.getStatus());
        worldWar.update();
    }
    
}
