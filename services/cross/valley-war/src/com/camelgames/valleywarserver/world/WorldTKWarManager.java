package com.camelgames.valleywarserver.world;

import java.util.concurrent.ConcurrentHashMap;

import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomWar;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomWarRealm;
import com.camelgames.valleywarserver.service.LoggerService;
import com.camelgames.valleywarserver.service.threekingdom.ThreeKingdomCenterService;

public class WorldTKWarManager extends WorldEntityProcessor<WorldTKWar> {

    public static WorldTKWarManager instance = null;
    
    private ConcurrentHashMap<Long, WorldTKWar> wars = new ConcurrentHashMap<>();
    
    public WorldTKWarManager() {
        instance = this;
    }
    
    private WorldTKWar getWar(long id, boolean readOnly) {
        WorldTKWar war = WorldEntityManager.instance.getEntity(WorldTKWar.class, id);
        if (war == null) {
            return null;
        }
        return war.begin(readOnly);
    }
    
    public WorldTKWar getWarRead(long id) {
        return getWar(id, true);
    }
    
    public WorldTKWar getWarWrite(long id) {
        return getWar(id, false);
    }
    
    public WorldTKWar loadWorldWar(long warRealmId) {
        WorldTKWar worldWar = null;
        try {
            ThreeKingdomWarRealm match = ThreeKingdomCenterService.instance.findWarRealm(warRealmId);
            if (match != null) {
                ThreeKingdomWar war = ThreeKingdomCenterService.instance.findWar(match.getWarId());
                if (war != null) {
                    worldWar = new WorldTKWar(warRealmId);
                    worldWar.create();
                    fillData(worldWar);
                }
            }
        } catch (Exception e) {
            LoggerService.debug("load war " + warRealmId + " error", e);
        }
        return worldWar;
    }
    
    @Override
    protected WorldTKWar get(long id) {
        WorldTKWar war = this.wars.get(id);
        if (war == null) {
            war = loadWorldWar(id);
        }
        return war;
    }

    @Override
    protected void add(WorldTKWar t) {
        wars.put(t.getId(), t);
    }

    @Override
    protected void update(WorldTKWar t) {
        t.getSource().copyFrom(t);
    }

    @Override
    protected void delete(WorldTKWar t) {
        wars.remove(t.getId());        
    }
    
    public void fillData(WorldTKWar worldWar) {
        ThreeKingdomWarRealm match = ThreeKingdomCenterService.instance.findWarRealm(worldWar.getId());
        ThreeKingdomWar war = ThreeKingdomCenterService.instance.findWar(match.getWarId());
        worldWar.setStartTime(war.getStartTime());
        worldWar.setStartTime(war.getStartTime());
        worldWar.setEndTime(war.getEndTime());
        worldWar.setActId(war.getActId());
        worldWar.setBattleServerId(war.getBattleServerId());
        worldWar.setAttAllianceId(match.getAttAllianceId());
        worldWar.setGroupId(war.getGroupId());
        worldWar.setAtkScore(match.getAtkScore());
    }
    
    public void refreshWar(long id) {
        WorldTKWar war = this.getWarWrite(id);
        fillData(war);
        war.update();
    }

}
