package com.camelgames.expeditionwarserver.world;

import java.util.concurrent.ConcurrentHashMap;

import com.camelgames.expeditionwarserver.bean.ExpeditionWarTroop;
import com.camelgames.expeditionwarserver.service.ExpeditionService;
import com.camelgames.expeditionwarserver.service.LoggerService;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionAlliInfo;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionUserInfo;

public class WorldExpeditionAllianceManager extends WorldExpeditionEntityProcessor<WorldExpeditionAlliance> {

    private ConcurrentHashMap<Long, WorldExpeditionAlliance> alliances = new ConcurrentHashMap<Long, WorldExpeditionAlliance>();

    private WorldExpeditionAlliance getAlliance(long id, boolean readOnly) {
        WorldExpeditionAlliance alliance = WorldExpeditionEntityManager.instance.getEntity(WorldExpeditionAlliance.class, id, WorldExpeditionEntity.NoWar);
        if (alliance == null) {
            return null;
        }
        return alliance.begin(readOnly);
    }

    public WorldExpeditionAlliance getAllianceRead(long id) {
        return getAlliance(id, true);
    }

    public WorldExpeditionAlliance getAllianceWrite(long id) {
        return getAlliance(id, false);
    }

    public WorldExpeditionAlliance loadWorldAlliance(long allianceId) {
        WorldExpeditionAlliance worldAlliance = null;
        try {
            ExpeditionAlliInfo la = ExpeditionService.instance.findExpeditionAlli(allianceId);
            if (la != null) {
                worldAlliance = new WorldExpeditionAlliance(allianceId);
                worldAlliance.create();
                fillData(worldAlliance);
            }
        } catch (Exception e) {
            LoggerService.error("load alliance " + allianceId + " error", e);
        }
        return worldAlliance;
    }

    @Override
    protected void add(WorldExpeditionAlliance t) {
        alliances.put(t.getId(), t);
    }

    @Override
    protected void update(WorldExpeditionAlliance t) {
        t.getSource().copyFrom(t);
    }

    @Override
    protected void delete(WorldExpeditionAlliance alliance) {
        alliances.remove(alliance.getId());
    }

    @Override
    protected WorldExpeditionAlliance get(long id) {
        WorldExpeditionAlliance worldAlliance = this.alliances.get(id);
        if (worldAlliance == null) {
            synchronized (this) {
                worldAlliance = this.loadWorldAlliance(id);
            }
        }
        return worldAlliance;
    }

    private void fillData(WorldExpeditionAlliance alliance) {
        ExpeditionAlliInfo la = ExpeditionService.instance.findExpeditionAlli(alliance.getId());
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
        ExpeditionUserInfo chief = ExpeditionService.instance.findChief(alliance.getId());
        if (chief != null) {
            alliance.setChiefId(chief.getId());
        }
    }

    public void refreshAlliance(long allianceId) {
        WorldExpeditionAlliance alliance = this.getAllianceWrite(allianceId);
        fillData(alliance);
        alliance.update();
    }

    public WorldExpeditionAlliance getMapNodeAlliance(ExpeditionMapNode node) {
        if (node.getUserId() == UserInfo.NO_USER || node.getUserId() == UserInfo.NPC_USER) {
            return null;
        } else {
            return getAllianceRead(ExpeditionService.instance.findExpeditionUser(node.getUserId()).getAllianceId());
        }
    }

    public WorldExpeditionAlliance getUserAlliance(long userId) {
        WorldExpeditionUser user = WorldExpeditionUserManager.getInstance().getUserRead(userId);
        if (user.hasAlliance()) {
            return getAllianceRead(user.getAllianceId());
        } else {
            return null;
        }
    }

    public static WorldExpeditionAllianceManager getInstance() {
        return WorldExpeditionEntityManager.instance.getProcessor(WorldExpeditionAlliance.class, WorldExpeditionEntity.NoWar);
    }

    public boolean hasAlliance(long allianceId) {
        return this.alliances.containsKey(allianceId);
    }

    public WorldExpeditionAlliance getTroopAlliance(ExpeditionWarTroop troopInfo) {
        if (troopInfo == null) {
            return null;
        }
        ExpeditionUserInfo userInfo = ExpeditionService.instance.findExpeditionUser(troopInfo.getUserId());
        return getAllianceRead(userInfo.getAllianceId());
    }

    @Override
    protected long getWarId() {
        return WorldExpeditionEntity.NoWar;
    }

}
