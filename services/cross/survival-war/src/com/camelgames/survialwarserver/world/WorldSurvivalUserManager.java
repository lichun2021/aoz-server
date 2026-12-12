package com.camelgames.survialwarserver.world;

import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalUserInfo;
import com.camelgames.survialwarserver.bean.SurvivalWarArmy;
import com.camelgames.survialwarserver.service.LoggerService;
import com.camelgames.survialwarserver.service.SurvivalArmyService;
import com.camelgames.survialwarserver.service.SurvivalService;
import com.camelgames.survialwarserver.service.SurvivalTitanService;
import com.google.common.collect.Maps;

public class WorldSurvivalUserManager extends WorldSurvivalEntityProcessor<WorldSurvivalUser> {

    private ConcurrentHashMap<Long, WorldSurvivalUser> users = new ConcurrentHashMap<Long, WorldSurvivalUser>();

    private WorldSurvivalUser getUser(long id, boolean readOnly) {
        if (id == UserInfo.ADMIN_USER || id == UserInfo.NO_USER || id == UserInfo.NPC_USER || id <= UserInfo.SW_MONSTER) {
            return null;
        }
        WorldSurvivalUser user = WorldSurvivalEntityManager.instance.getEntity(WorldSurvivalUser.class, id, WorldSurvivalEntity.NoWar);
        if (user == null) {
            return null;
        }
        return user.begin(readOnly);
    }

    public WorldSurvivalUser getUserRead(long id) {
        return getUser(id, true);
    }

    public WorldSurvivalUser getUserWrite(long id) {
        return getUser(id, false);
    }

    public WorldSurvivalUser loadWorldUser(long userId) {
        WorldSurvivalUser worldUser = null;
        try {
            SurvivalUserInfo userInfo = SurvivalService.instance.findSurvivalUser(userId);
            if (userInfo != null) {
                worldUser = new WorldSurvivalUser(userId);
                worldUser.create();
                fillData(worldUser);
                LoggerService.debug("load user {} success!", userId);
            }
        } catch (Exception e) {
            LoggerService.error("load user " + userId + "error ", e);
        }
        return worldUser;
    }

    @Override
    public void add(WorldSurvivalUser t) {
        LoggerService.debug("add world legend user {}", t.getId());
        users.put(t.getId(), t);
    }

    @Override
    public void update(WorldSurvivalUser t) {
        LoggerService.debug("update world legend user {}", t.getId());
        t.getSource().copyFrom(t);
    }

    @Override
    public void delete(WorldSurvivalUser t) {
        LoggerService.debug("remove world legend user {}", t.getId());
        users.remove(t.getId());
    }

    @Override
    public WorldSurvivalUser get(long id) {
        WorldSurvivalUser worldUser = this.users.get(id);
        if (worldUser == null) {
            worldUser = loadWorldUser(id);
        }
        return worldUser;
    }

    public void fillData(WorldSurvivalUser user) {
        long warId = 0l;
        SurvivalUserInfo lu = SurvivalService.instance.findSurvivalUser(user.getId());
        user.setName(lu.getName());
        user.setLanguage(lu.getLanguage());
        user.setAllianceId(lu.getAllianceId());
        user.setSystemIcon(lu.getSystemIcon());
        user.setCustomIcon(lu.getCustomIcon());
        user.setServerId(lu.getServerId());
        user.setKingdomMemberGid(lu.getKingdomMemberGid());
        user.setKingdomHelperGid(lu.getKingdomHelperGid());
//        user.setQueen(lu.getQueen());
        user.setPower(lu.getPower());
        user.setUserLevel(lu.getUserLevel());
        user.setAllianceRank(lu.getAllianceRank());
        user.setTitanSkinInfo(SurvivalTitanService.instance.getTitanSkinBattleInfo(lu.getId()));
        Map<Integer, Integer> buffs = Maps.newHashMap();
        SurvivalWarArmy army = SurvivalArmyService.instance.getUserArmy(lu.getId());
        if (army != null && army.getWarId() > 0) {
            user.setCityNodeId(army.getNodeId());
            user.setMaxRallySolider(army.getMaxRallySolider());
            warId = army.getWarId();
            user.setUserTechs(army.getUserTechs());
            user.setTowerLevel(army.getTowerLevel());
            user.setCityLevel(army.getCityLevel());
            buffs = GameUtility.add(army.getBuffs(), SurvivalService.instance.getInspireEffects(lu.getAllianceId(), warId));
            user.setBuffs(buffs);
        } 
        
        user.setJoinWarId(warId);
        user.setIconBox(lu.getIconBox());
    }

    public void refreshUser(long userId) {
        WorldSurvivalUser user = getUserWrite(userId);
        fillData(user);
        user.update();
    }

    public Set<Long> getAllUserIds() {
        return Collections.unmodifiableSet(this.users.keySet());
    }

    public GameLanguage getLanguage(long userId) {
        WorldSurvivalUser worldUser = this.getUserRead(userId);
        return worldUser.getLanguage();
    }

    public long getAllianceId(long userId) {
        if (userId > UserInfo.ADMIN_USER) {
            WorldSurvivalUser w = getUserRead(userId);
            if (w != null)
                return w.getAllianceId();
        }
        return AllianceInfo.NO_ALLIANCE;
    }

    public static WorldSurvivalUserManager getInstance() {
        return WorldSurvivalEntityManager.instance.getProcessor(WorldSurvivalUser.class, WorldSurvivalEntity.NoWar);
    }

    public boolean hasUser(long userId) {
        return this.users.containsKey(userId);
    }

    public boolean joinWar(long userId) {
        WorldSurvivalUser user = this.users.get(userId);
        return user != null && user.getJoinWarId() > 0;
    }

    @Override
    protected long getWarId() {
        return WorldSurvivalEntity.NoWar;
    }

}
