package com.camelgames.royalwarserver.world;

import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalAlliInfo;
import com.camelgames.royalwarserver.bean.RoyalUserInfo;
import com.camelgames.royalwarserver.bean.RoyalWarTroop;
import com.camelgames.royalwarserver.service.LoggerService;
import com.camelgames.royalwarserver.service.RoyalService;

public class WorldRoyalAllianceManager extends WorldRoyalEntityProcessor<WorldRoyalAlliance> {

    private ConcurrentHashMap<Long, WorldRoyalAlliance> alliances = new ConcurrentHashMap<Long, WorldRoyalAlliance>();

    private WorldRoyalAlliance getAlliance(long id, boolean readOnly) {
        WorldRoyalAlliance alliance = WorldRoyalEntityManager.instance.getEntity(WorldRoyalAlliance.class, id, WorldRoyalEntity.NoWar,WorldRoyalEntity.NoBattleField);
        if (alliance == null) {
            return null;
        }
        return alliance.begin(readOnly);
    }

    public WorldRoyalAlliance getAllianceRead(long id) {
        return getAlliance(id, true);
    }

    public WorldRoyalAlliance getAllianceWrite(long id) {
        return getAlliance(id, false);
    }

    public WorldRoyalAlliance loadWorldAlliance(long allianceId) {
        WorldRoyalAlliance worldAlliance = null;
        try {
            RoyalAlliInfo la = RoyalService.instance.findRoyalAlli(allianceId);
            if (la != null) {
                worldAlliance = new WorldRoyalAlliance(allianceId);
                worldAlliance.create();
                fillData(worldAlliance);
            }
        } catch (Exception e) {
            LoggerService.error("load alliance " + allianceId + " error", e);
        }
        return worldAlliance;
    }

    @Override
    protected void add(WorldRoyalAlliance t) {
        alliances.put(t.getId(), t);
    }

    @Override
    protected void update(WorldRoyalAlliance t) {
        t.getSource().copyFrom(t);
    }

    @Override
    protected void delete(WorldRoyalAlliance alliance) {
        alliances.remove(alliance.getId());
    }

    @Override
    protected WorldRoyalAlliance get(long id) {
        WorldRoyalAlliance worldAlliance = this.alliances.get(id);
        if (worldAlliance == null) {
            synchronized (this) {
                worldAlliance = this.loadWorldAlliance(id);
            }
        }
        return worldAlliance;
    }

    private void fillData(WorldRoyalAlliance alliance) {
        RoyalAlliInfo la = RoyalService.instance.findRoyalAlli(alliance.getId());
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
        RoyalUserInfo chief = RoyalService.instance.findChief(alliance.getId());
        if (chief != null) {
            alliance.setChiefId(chief.getId());
        }
        
        alliance.setMemberIds(RoyalService.instance.findRoyaleMemberList(alliance.getId()).stream().map(l -> l.getId()).collect(Collectors.toList()));
    }

    public void refreshAlliance(long allianceId) {
        WorldRoyalAlliance alliance = this.getAllianceWrite(allianceId);
        fillData(alliance);
        alliance.update();
    }

    public WorldRoyalAlliance getMapNodeAlliance(RoyalMapNode node) {
        if (node.getUserId() == UserInfo.NO_USER || node.getUserId() == UserInfo.NPC_USER) {
            return null;
        } else {
            return getAllianceRead(RoyalService.instance.findRoyalUser(node.getUserId()).getAllianceId());
        }
    }

    public WorldRoyalAlliance getUserAlliance(long userId) {
        WorldRoyalUser user = WorldRoyalUserManager.getInstance().getUserRead(userId);
        if (user.hasAlliance()) {
            return getAllianceRead(user.getAllianceId());
        } else {
            return null;
        }
    }

    public static WorldRoyalAllianceManager getInstance() {
        return WorldRoyalEntityManager.instance.getProcessor(WorldRoyalAlliance.class, WorldRoyalEntity.NoWar, WorldRoyalEntity.NoBattleField);
    }

    public boolean hasAlliance(long allianceId) {
        return this.alliances.containsKey(allianceId);
    }

    public WorldRoyalAlliance getTroopAlliance(RoyalWarTroop troopInfo) {
        if (troopInfo == null) {
            return null;
        }
        RoyalUserInfo userInfo = RoyalService.instance.findRoyalUser(troopInfo.getUserId());
        return getAllianceRead(userInfo.getAllianceId());
    }

    @Override
    protected long getWarId() {
        return WorldRoyalEntity.NoWar;
    }

	@Override
	protected int getBattleField() {
		// TODO Auto-generated method stub
		return 0;
	}

}
