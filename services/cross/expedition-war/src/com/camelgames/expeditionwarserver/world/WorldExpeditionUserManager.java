package com.camelgames.expeditionwarserver.world;

import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionUserInfo;
import com.camelgames.expeditionwarserver.bean.ExpeditionWarNodeCity;
import com.camelgames.expeditionwarserver.service.ExpeditionBuffService;
import com.camelgames.expeditionwarserver.service.ExpeditionCityNodeService;
import com.camelgames.expeditionwarserver.service.ExpeditionService;
import com.camelgames.expeditionwarserver.service.ExpeditionTitanService;
import com.camelgames.expeditionwarserver.service.LoggerService;
import com.google.common.collect.Maps;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class WorldExpeditionUserManager extends WorldExpeditionEntityProcessor<WorldExpeditionUser> {

    private ConcurrentHashMap<Long, WorldExpeditionUser> users = new ConcurrentHashMap<Long, WorldExpeditionUser>();

    private WorldExpeditionUser getUser(long id, boolean readOnly) {
        if (id == UserInfo.ADMIN_USER || id == UserInfo.NO_USER || id == UserInfo.NPC_USER) {
            return null;
        }
        WorldExpeditionUser user = WorldExpeditionEntityManager.instance.getEntity(WorldExpeditionUser.class, id, WorldExpeditionEntity.NoWar);
        if (user == null) {
            return null;
        }
        return user.begin(readOnly);
    }

    public WorldExpeditionUser getUserRead(long id) {
        return getUser(id, true);
    }

    public WorldExpeditionUser getUserWrite(long id) {
        return getUser(id, false);
    }

    public WorldExpeditionUser loadWorldUser(long userId) {
        WorldExpeditionUser worldUser = null;
        try {
            ExpeditionUserInfo userInfo = ExpeditionService.instance.findExpeditionUser(userId);
            if (userInfo != null) {
                worldUser = new WorldExpeditionUser(userId);
                worldUser.create();
                fillData(worldUser);
            }
        } catch (Exception e) {
            LoggerService.error("load user " + userId + "error ", e);
        }
        return worldUser;
    }

    @Override
    public void add(WorldExpeditionUser t) {
        users.put(t.getId(), t);
    }

    @Override
    public void update(WorldExpeditionUser t) {
        t.getSource().copyFrom(t);
    }

    @Override
    public void delete(WorldExpeditionUser t) {
        users.remove(t.getId());
    }

    @Override
    public WorldExpeditionUser get(long id) {
        WorldExpeditionUser worldUser = this.users.get(id);
        if (worldUser == null) {
            worldUser = loadWorldUser(id);
        }
        return worldUser;
    }

    public void fillData(WorldExpeditionUser user) {
        long warId = 0l;
        ExpeditionUserInfo lu = ExpeditionService.instance.findExpeditionUser(user.getId());
        user.setName(lu.getName());
        user.setLanguage(lu.getLanguage());
        user.setAllianceId(lu.getAllianceId());
        user.setSystemIcon(lu.getSystemIcon());
        user.setCustomIcon(lu.getCustomIcon());
        user.setServerId(lu.getServerId());
        user.setKingdomMemberGid(lu.getKingdomMemberGid());
        user.setKingdomHelperGid(lu.getKingdomHelperGid());
        user.setQueen(lu.getQueen());
        user.setPower(lu.getPower());
        user.setUserLevel(lu.getUserLevel());
        user.setAllianceRank(lu.getAllianceRank());
        user.setTitanSkinInfo(ExpeditionTitanService.instance.getTitanSkinBattleInfo(lu.getId()));
        Map<Integer, Integer> buffs = Maps.newHashMap();
        ExpeditionWarNodeCity city = ExpeditionCityNodeService.instance.getCity(lu.getId());
        if (city != null && city.getWarId() > 0) {
            user.setCityNodeId(city.getNodeId());
            user.setCurHp(city.getCurHp());
            user.setMaxHp(city.getMaxHp());
            user.setShield(ExpeditionBuffService.instance.getShield(city.getWarId(), city.getUserId()));
            user.setFog(ExpeditionBuffService.instance.getFog(city.getWarId(), city.getUserId()));
            user.setCityLevel(city.getCityLevel());
            user.setTowerLevel(city.getTowerLevel());
            user.setMaxReinforce(city.getMaxReinforce());
            user.setMaxRallyTroop(city.getMaxRallyTroop());
            user.setMaxRallySolider(city.getMaxRallySolider());
            warId = city.getWarId();
            user.setAcademyTechs(city.getAcademyTechs());
            user.setUserTechs(city.getUserTechs());
            user.setEquipTechs(city.getEquipTechs());
            user.setBadgeTechs(city.getBadgeTechs());
            buffs = GameUtility.add(city.getBuffs(), ExpeditionBuffService.instance.getItemBattleEffects(lu.getId(), warId));
            user.setCityEffect(city.getCityEffect());
            user.setCityDecorationEffect(city.getCityDecorationEffect());
            user.setMarchEffect(city.getMarchEffect());
            user.setTitleEffect(city.getTitleEffect());
            user.setHeros(city.getHeros());
            user.setEquips(city.getEquips());
            user.setTitans(city.getTitans());
            user.setFighter(city.getFighters());
            user.setArmamentBattleInfo(city.getArmamentBattleInfo());
        } else {
            user.setCurHp(ExpeditionWarNodeCity.InitWallHp);
            user.setMaxHp(ExpeditionWarNodeCity.InitWallHp);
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
            user.setCityDecorationEffect(0);
            user.setMarchEffect(0);
            user.setPetName("");
            user.setPetGid(0);
            user.setPetAdvanceLevel(0);
            user.setPetSkill(new HashMap<Integer, Integer>());
            user.setArtifacts(new ArrayList<Integer>());
            user.setExcellentEquips(new ArrayList<Integer>());
            user.setArmamentBattleInfo(new ArrayList<Integer>());
            user.setStatues("");
        }
        user.setBuffs(buffs);
        user.setJoinWarId(warId);
        user.setIconBox(lu.getIconBox());
    }

    public void refreshUser(long userId) {
        WorldExpeditionUser user = getUserWrite(userId);
        fillData(user);
        user.update();
    }

    public Set<Long> getAllUserIds() {
        return Collections.unmodifiableSet(this.users.keySet());
    }

    public GameLanguage getLanguage(long userId) {
        WorldExpeditionUser worldUser = this.getUserRead(userId);
        return worldUser.getLanguage();
    }

    public long getAllianceId(long userId) {
        if (userId != UserInfo.ADMIN_USER && userId != UserInfo.NO_USER && userId != UserInfo.NPC_USER) {
            WorldExpeditionUser w = getUserRead(userId);
            if (w != null)
                return w.getAllianceId();
        }
        return AllianceInfo.NO_ALLIANCE;
    }

    public static WorldExpeditionUserManager getInstance() {
        return WorldExpeditionEntityManager.instance.getProcessor(WorldExpeditionUser.class, WorldExpeditionEntity.NoWar);
    }

    public boolean hasUser(long userId) {
        return this.users.containsKey(userId);
    }

    public boolean joinWar(long userId) {
        WorldExpeditionUser user = this.users.get(userId);
        return user != null && user.getJoinWarId() > 0;
    }

    @Override
    protected long getWarId() {
        return WorldExpeditionEntity.NoWar;
    }

}
