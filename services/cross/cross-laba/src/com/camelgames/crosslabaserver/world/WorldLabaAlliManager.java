package com.camelgames.crosslabaserver.world;

import java.util.concurrent.ConcurrentHashMap;

import com.camelgames.crosslabaserver.service.CrossLabaService;
import com.camelgames.crosslabaserver.service.LoggerService;
import com.camelgames.doomsdayserver.crosslaba.bean.CrossLabaAlliInfo;
import com.camelgames.doomsdayserver.crosslaba.bean.CrossLabaUserInfo;

public class WorldLabaAlliManager extends WorldLabaEntityProcessor<WorldLabaAlli> {

    private ConcurrentHashMap<Long, WorldLabaAlli> alliances = new ConcurrentHashMap<Long, WorldLabaAlli>();

    private WorldLabaAlli getAlliance(long id, boolean readOnly) {
        WorldLabaAlli alliance = WorldLabaEntityManager.instance.getEntity(WorldLabaAlli.class, id, WorldLabaEntity.NoWar);
        if (alliance == null) {
            return null;
        }
        return alliance.begin(readOnly);
    }

    public WorldLabaAlli getAllianceRead(long id) {
        return getAlliance(id, true);
    }

    public WorldLabaAlli getAllianceWrite(long id) {
        return getAlliance(id, false);
    }

    public WorldLabaAlli loadWorldAlliance(long allianceId) {
        WorldLabaAlli worldAlliance = null;
        try {
            CrossLabaAlliInfo la = CrossLabaService.instance.findAlli(allianceId);
            if (la != null) {
                worldAlliance = new WorldLabaAlli(allianceId);
                worldAlliance.create();
                fillData(worldAlliance);
            }
        } catch (Exception e) {
            LoggerService.error("load alliance " + allianceId + " error", e);
        }
        return worldAlliance;
    }

    @Override
    protected void add(WorldLabaAlli t) {
        alliances.put(t.getId(), t);
    }

    @Override
    protected void update(WorldLabaAlli t) {
        t.getSource().copyFrom(t);
    }

    @Override
    protected void delete(WorldLabaAlli alliance) {
        alliances.remove(alliance.getId());
    }

    @Override
    protected WorldLabaAlli get(long id) {
        WorldLabaAlli worldAlliance = this.alliances.get(id);
        if (worldAlliance == null) {
            synchronized (this) {
                worldAlliance = this.loadWorldAlliance(id);
            }
        }
        return worldAlliance;
    }

    private void fillData(WorldLabaAlli alliance) {
        CrossLabaAlliInfo la = CrossLabaService.instance.findAlli(alliance.getId());
        alliance.setName(la.getName());
        alliance.setShortName(la.getShortName());
        alliance.setLanguage(la.getLanguage());
        alliance.setFlag(la.getFlag());
        alliance.setCustomFlag(la.getCustomFlag());
        alliance.setCustomFlagEffect(la.getCustomFlagEffect());
        alliance.setPower(la.getPower());
        alliance.setServerId(la.getServerId());
        alliance.setDemolish(la.isDemolish());
        alliance.setMemberCount(la.getMemberCount());
        alliance.setDismiss(la.isDismiss());
        CrossLabaUserInfo chief = CrossLabaService.instance.findUser(alliance.getId());
        if (chief != null) {
            alliance.setChiefId(chief.getId());
        }
    }

    public void refreshAlliance(long allianceId) {
        WorldLabaAlli alliance = this.getAllianceWrite(allianceId);
        fillData(alliance);
        alliance.update();
    }

    public WorldLabaAlli getUserAlliance(long userId) {
        WorldLabaUser user = WorldLabaUserManager.getInstance().getUserRead(userId);
        if (user.hasAlliance()) {
            return getAllianceRead(user.getAllianceId());
        } else {
            return null;
        }
    }

    public static WorldLabaAlliManager getInstance() {
        return WorldLabaEntityManager.instance.getProcessor(WorldLabaAlli.class, WorldLabaEntity.NoWar);
    }

    public boolean hasAlliance(long allianceId) {
        return this.alliances.containsKey(allianceId);
    }

    @Override
    protected long getWarId() {
        return WorldLabaEntity.NoWar;
    }

}
