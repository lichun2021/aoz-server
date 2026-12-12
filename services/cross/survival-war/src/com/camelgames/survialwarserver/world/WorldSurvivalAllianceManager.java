package com.camelgames.survialwarserver.world;

import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalAlliInfo;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalUserInfo;
import com.camelgames.survialwarserver.bean.SurvivalWarTroop;
import com.camelgames.survialwarserver.service.LoggerService;
import com.camelgames.survialwarserver.service.SurvivalService;
import com.google.common.collect.Lists;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

public class WorldSurvivalAllianceManager extends WorldSurvivalEntityProcessor<WorldSurvivalAlliance> {

    private ConcurrentHashMap<Long, WorldSurvivalAlliance> alliances = new ConcurrentHashMap<Long, WorldSurvivalAlliance>();

    private WorldSurvivalAlliance getAlliance(long id, boolean readOnly) {
        WorldSurvivalAlliance alliance = WorldSurvivalEntityManager.instance.getEntity(WorldSurvivalAlliance.class, id, WorldSurvivalEntity.NoWar);
        if (alliance == null) {
            return null;
        }
        return alliance.begin(readOnly);
    }

    public WorldSurvivalAlliance getAllianceRead(long id) {
        return getAlliance(id, true);
    }

    public WorldSurvivalAlliance getAllianceWrite(long id) {
        return getAlliance(id, false);
    }

    public WorldSurvivalAlliance loadWorldAlliance(long allianceId) {
        WorldSurvivalAlliance worldAlliance = null;
        try {
            SurvivalAlliInfo la = SurvivalService.instance.findSurvivalAlli(allianceId);
            if (la != null) {
                worldAlliance = new WorldSurvivalAlliance(allianceId);
                worldAlliance.create();
                fillData(worldAlliance);
            }
        } catch (Exception e) {
            LoggerService.error("load alliance " + allianceId + " error", e);
        }
        return worldAlliance;
    }

    @Override
    protected void add(WorldSurvivalAlliance t) {
        alliances.put(t.getId(), t);
    }

    @Override
    protected void update(WorldSurvivalAlliance t) {
        t.getSource().copyFrom(t);
    }

    @Override
    protected void delete(WorldSurvivalAlliance alliance) {
        alliances.remove(alliance.getId());
    }

    @Override
    protected WorldSurvivalAlliance get(long id) {
        WorldSurvivalAlliance worldAlliance = this.alliances.get(id);
        if (worldAlliance == null) {
            synchronized (this) {
                worldAlliance = this.loadWorldAlliance(id);
            }
        }
        return worldAlliance;
    }

    private void fillData(WorldSurvivalAlliance alliance) {
        SurvivalAlliInfo alliInfo = SurvivalService.instance.findSurvivalAlli(alliance.getId());
        alliance.setName(alliInfo.getName());
        alliance.setShortName(alliInfo.getShortName());
        alliance.setLanguage(alliInfo.getLanguage());
        alliance.setFlag(alliInfo.getFlag());
        alliance.setCustomFlag(alliInfo.getCustomFlag());
        alliance.setCustomFlagEffect(alliInfo.getCustomFlagEffect());
        alliance.setPower(alliInfo.getPower());
        alliance.setServerId(alliInfo.getServerId());
        alliance.setDemolish(alliInfo.isDemolish());
        alliance.setMemberCount(alliInfo.getMemberCount());
        alliance.setDismiss(alliInfo.isDismiss());
        List<Long> memberIds = Lists.newArrayList();
        List<SurvivalUserInfo> mems = SurvivalService.instance.findSurvivalMemberList(alliance.getId());
        for (SurvivalUserInfo mem : mems) {
            memberIds.add(mem.getId());
            if (mem.getAllianceRank() == ConstantConfig.alliance_member_rank5) {
                alliance.setChiefId(mem.getId());
            }
        }
        alliance.setMembers(memberIds);
        alliance.setLadderXp(alliInfo.getDanGrading());
        alliance.setMainCityLevel(alliInfo.getMainCityLevel());
        alliance.setCitySkinEffect(alliInfo.getCitySkinEffect());
    }

    public void refreshAlliance(long allianceId) {
        WorldSurvivalAlliance alliance = this.getAllianceWrite(allianceId);
        fillData(alliance);
        alliance.update();
    }

    public WorldSurvivalAlliance getMapNodeAlliance(SurvivalMapNode node) {
        if (node.isSurvivalMonster() || node.getUserId() == UserInfo.NO_USER) {
            return null;
        } else {
            return getAllianceRead(SurvivalService.instance.findSurvivalUser(node.getUserId()).getAllianceId());
        }
    }

    public WorldSurvivalAlliance getUserAlliance(long userId) {
        WorldSurvivalUser user = WorldSurvivalUserManager.getInstance().getUserRead(userId);
        if (user.hasAlliance()) {
            return getAllianceRead(user.getAllianceId());
        } else {
            return null;
        }
    }

    public static WorldSurvivalAllianceManager getInstance() {
        return WorldSurvivalEntityManager.instance.getProcessor(WorldSurvivalAlliance.class, WorldSurvivalEntity.NoWar);
    }

    public boolean hasAlliance(long allianceId) {
        return this.alliances.containsKey(allianceId);
    }

    public WorldSurvivalAlliance getTroopAlliance(SurvivalWarTroop troopInfo) {
        if (troopInfo == null) {
            return null;
        }
        SurvivalUserInfo userInfo = SurvivalService.instance.findSurvivalUser(troopInfo.getUserId());
        return getAllianceRead(userInfo.getAllianceId());
    }

    @Override
    protected long getWarId() {
        return WorldSurvivalEntity.NoWar;
    }

}
