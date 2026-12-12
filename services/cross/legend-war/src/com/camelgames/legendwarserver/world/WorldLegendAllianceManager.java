package com.camelgames.legendwarserver.world;

import java.util.concurrent.ConcurrentHashMap;

import com.camelgames.legendwarserver.bean.LegendWarTroop;
import com.camelgames.legendwarserver.service.LegendService;
import com.camelgames.legendwarserver.service.LoggerService;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.legendwar.bean.LegendAlliInfo;
import com.camelgames.doomsdayserver.legendwar.bean.LegendUserInfo;

public class WorldLegendAllianceManager extends WorldLegendEntityProcessor<WorldLegendAlliance> {

    private ConcurrentHashMap<Long, WorldLegendAlliance> alliances = new ConcurrentHashMap<Long, WorldLegendAlliance>();

    private WorldLegendAlliance getAlliance(long id, boolean readOnly) {
        WorldLegendAlliance alliance = WorldLegendEntityManager.instance.getEntity(WorldLegendAlliance.class, id, WorldLegendEntity.NoWar);
        if (alliance == null) {
            return null;
        }
        return alliance.begin(readOnly);
    }

    public WorldLegendAlliance getAllianceRead(long id) {
        return getAlliance(id, true);
    }

    public WorldLegendAlliance getAllianceWrite(long id) {
        return getAlliance(id, false);
    }

    public WorldLegendAlliance loadWorldAlliance(long allianceId) {
        WorldLegendAlliance worldAlliance = null;
        try {
            LegendAlliInfo la = LegendService.instance.findLegendAlli(allianceId);
            if (la != null) {
                worldAlliance = new WorldLegendAlliance(allianceId);
                worldAlliance.create();
                fillData(worldAlliance);
            }
        } catch (Exception e) {
            LoggerService.error("load alliance " + allianceId + " error", e);
        }
        return worldAlliance;
    }

    @Override
    protected void add(WorldLegendAlliance t) {
        alliances.put(t.getId(), t);
    }

    @Override
    protected void update(WorldLegendAlliance t) {
        t.getSource().copyFrom(t);
    }

    @Override
    protected void delete(WorldLegendAlliance alliance) {
        alliances.remove(alliance.getId());
    }

    @Override
    protected WorldLegendAlliance get(long id) {
        WorldLegendAlliance worldAlliance = this.alliances.get(id);
        if (worldAlliance == null) {
            synchronized (this) {
                worldAlliance = this.loadWorldAlliance(id);
            }
        }
        return worldAlliance;
    }

    private void fillData(WorldLegendAlliance alliance) {
        LegendAlliInfo la = LegendService.instance.findLegendAlli(alliance.getId());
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
        LegendUserInfo chief = LegendService.instance.findChief(alliance.getId());
        if (chief != null) {
            alliance.setChiefId(chief.getId());
        }
    }

    public void refreshAlliance(long allianceId) {
        WorldLegendAlliance alliance = this.getAllianceWrite(allianceId);
        fillData(alliance);
        alliance.update();
    }

    public WorldLegendAlliance getMapNodeAlliance(LegendMapNode node) {
        if (node.getUserId() == UserInfo.NO_USER || node.getUserId() == UserInfo.NPC_USER) {
            return null;
        } else {
            return getAllianceRead(LegendService.instance.findLegendUser(node.getUserId()).getAllianceId());
        }
    }

    public WorldLegendAlliance getUserAlliance(long userId) {
        WorldLegendUser user = WorldLegendUserManager.getInstance().getUserRead(userId);
        if (user.hasAlliance()) {
            return getAllianceRead(user.getAllianceId());
        } else {
            return null;
        }
    }

    public static WorldLegendAllianceManager getInstance() {
        return WorldLegendEntityManager.instance.getProcessor(WorldLegendAlliance.class, WorldLegendEntity.NoWar);
    }

    public boolean hasAlliance(long allianceId) {
        return this.alliances.containsKey(allianceId);
    }

    public WorldLegendAlliance getTroopAlliance(LegendWarTroop troopInfo) {
        if (troopInfo == null) {
            return null;
        }
        LegendUserInfo userInfo = LegendService.instance.findLegendUser(troopInfo.getUserId());
        return getAllianceRead(userInfo.getAllianceId());
    }

    @Override
    protected long getWarId() {
        return WorldLegendEntity.NoWar;
    }

}
