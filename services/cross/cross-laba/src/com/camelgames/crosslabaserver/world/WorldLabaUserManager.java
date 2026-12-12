package com.camelgames.crosslabaserver.world;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import com.camelgames.crosslabaserver.service.CrossLabaService;
import com.camelgames.crosslabaserver.service.LoggerService;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.crosslaba.bean.CrossLabaUserInfo;
import com.google.common.collect.Maps;

public class WorldLabaUserManager extends WorldLabaEntityProcessor<WorldLabaUser> {

    private ConcurrentHashMap<Long, WorldLabaUser> users = new ConcurrentHashMap<Long, WorldLabaUser>();

    private WorldLabaUser getUser(long id, boolean readOnly) {
        if (id == UserInfo.ADMIN_USER || id == UserInfo.NO_USER || id == UserInfo.NPC_USER) {
            return null;
        }
        WorldLabaUser user = WorldLabaEntityManager.instance.getEntity(WorldLabaUser.class, id, WorldLabaEntity.NoWar);
        if (user == null) {
            return null;
        }
        return user.begin(readOnly);
    }

    public WorldLabaUser getUserRead(long id) {
        return getUser(id, true);
    }

    public WorldLabaUser getUserWrite(long id) {
        return getUser(id, false);
    }

    public WorldLabaUser loadWorldUser(long userId) {
        WorldLabaUser worldUser = null;
        try {
            CrossLabaUserInfo userInfo = CrossLabaService.instance.findUser(userId);
            if (userInfo != null) {
                worldUser = new WorldLabaUser(userId);
                worldUser.create();
                fillData(worldUser);
            }
        } catch (Exception e) {
            LoggerService.error("load user " + userId + "error ", e);
        }
        return worldUser;
    }

    @Override
    public void add(WorldLabaUser t) {
        users.put(t.getId(), t);
    }

    @Override
    public void update(WorldLabaUser t) {
        t.getSource().copyFrom(t);
    }

    @Override
    public void delete(WorldLabaUser t) {
        users.remove(t.getId());
    }

    @Override
    public WorldLabaUser get(long id) {
        WorldLabaUser worldUser = this.users.get(id);
        if (worldUser == null) {
            worldUser = loadWorldUser(id);
        }
        return worldUser;
    }

    public void fillData(WorldLabaUser user) {
        long warId = 0l;
        CrossLabaUserInfo lu = CrossLabaService.instance.findUser(user.getId());
        user.setName(lu.getName());
        user.setLanguage(lu.getLanguage());
        user.setAllianceId(lu.getAllianceId());
        user.setSystemIcon(lu.getSystemIcon());
        user.setCustomIcon(lu.getCustomIcon());
        user.setServerId(lu.getServerId());
        user.setKingdomMemberGid(lu.getKingdomMemberGid());
        user.setKingdomHelperGid(lu.getKingdomHelperGid());
        user.setPower(lu.getPower());
        user.setUserLevel(lu.getUserLevel());
        user.setAllianceRank(lu.getAllianceRank());
        Map<Integer, Integer> buffs = Maps.newHashMap();
        user.setShield(0);
        user.setFog(0);
        user.setTowerLevel(0);
        user.setJoinWarId(0);
        user.setMaxReinforce(0);
        user.setAcademyTechs(new ArrayList<Integer>());
        user.setUserTechs(new ArrayList<Integer>());
        user.setEquipTechs(new ArrayList<Integer>());
        user.setBadgeTechs(new ArrayList<Integer>());
        user.setMagics(new ArrayList<Integer>());
        user.setCityEffect(0);
        user.setMarchEffect(0);
        user.setPetName("");
        user.setPetGid(0);
        user.setPetAdvanceLevel(0);
        user.setPetSkill(new HashMap<Integer, Integer>());
        user.setArtifacts(new ArrayList<Integer>());
        user.setExcellentEquips(new ArrayList<Integer>());
        user.setBuffs(buffs);
        user.setJoinWarId(warId);
        user.setIconBox(lu.getIconBox());
    }

    public void refreshUser(long userId) {
        WorldLabaUser user = getUserWrite(userId);
        fillData(user);
        user.update();
    }

    public Set<Long> getAllUserIds() {
        return Collections.unmodifiableSet(this.users.keySet());
    }

    public GameLanguage getLanguage(long userId) {
        WorldLabaUser worldUser = this.getUserRead(userId);
        return worldUser.getLanguage();
    }

    public long getAllianceId(long userId) {
        if (userId != UserInfo.ADMIN_USER && userId != UserInfo.NO_USER && userId != UserInfo.NPC_USER) {
            WorldLabaUser w = getUserRead(userId);
            if (w != null)
                return w.getAllianceId();
        }
        return AllianceInfo.NO_ALLIANCE;
    }

    public static WorldLabaUserManager getInstance() {
        return WorldLabaEntityManager.instance.getProcessor(WorldLabaUser.class, WorldLabaEntity.NoWar);
    }

    public boolean hasUser(long userId) {
        return this.users.containsKey(userId);
    }

    public boolean joinWar(long userId) {
        WorldLabaUser user = this.users.get(userId);
        return user != null && user.getJoinWarId() > 0;
    }

    @Override
    protected long getWarId() {
        return WorldLabaEntity.NoWar;
    }

}
