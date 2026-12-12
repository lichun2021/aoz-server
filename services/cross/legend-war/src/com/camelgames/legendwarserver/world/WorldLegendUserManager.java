package com.camelgames.legendwarserver.world;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.legendwar.bean.LegendUserInfo;
import com.camelgames.doomsdayserver.legendwar.bean.LegendWarFlagUser;
import com.camelgames.legendwarserver.bean.LegendWarNodeCity;
import com.camelgames.legendwarserver.service.LegendBuffService;
import com.camelgames.legendwarserver.service.LegendCityNodeService;
import com.camelgames.legendwarserver.service.LegendService;
import com.camelgames.legendwarserver.service.LegendTitanService;
import com.camelgames.legendwarserver.service.LegendWarFlagService;
import com.camelgames.legendwarserver.service.LoggerService;
import com.google.common.collect.Maps;

public class WorldLegendUserManager extends WorldLegendEntityProcessor<WorldLegendUser> {

    private ConcurrentHashMap<Long, WorldLegendUser> users = new ConcurrentHashMap<Long, WorldLegendUser>();

    private WorldLegendUser getUser(long id, boolean readOnly) {
        if (id == UserInfo.ADMIN_USER || id == UserInfo.NO_USER || id == UserInfo.NPC_USER) {
            return null;
        }
        WorldLegendUser user = WorldLegendEntityManager.instance.getEntity(WorldLegendUser.class, id, WorldLegendEntity.NoWar);
        if (user == null) {
            return null;
        }
        return user.begin(readOnly);
    }

    public WorldLegendUser getUserRead(long id) {
        return getUser(id, true);
    }

    public WorldLegendUser getUserWrite(long id) {
        return getUser(id, false);
    }

    public WorldLegendUser loadWorldUser(long userId) {
        WorldLegendUser worldUser = null;
        try {
            LegendUserInfo userInfo = LegendService.instance.findLegendUser(userId);
            if (userInfo != null) {
                worldUser = new WorldLegendUser(userId);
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
    public void add(WorldLegendUser t) {
        LoggerService.debug("add world legend user {}", t.getId());
        users.put(t.getId(), t);
    }

    @Override
    public void update(WorldLegendUser t) {
        LoggerService.debug("update world legend user {}", t.getId());
        t.getSource().copyFrom(t);
    }

    @Override
    public void delete(WorldLegendUser t) {
        LoggerService.debug("remove world legend user {}", t.getId());
        users.remove(t.getId());
    }

    @Override
    public WorldLegendUser get(long id) {
        WorldLegendUser worldUser = this.users.get(id);
        if (worldUser == null) {
            worldUser = loadWorldUser(id);
        }
        return worldUser;
    }

    public void fillData(WorldLegendUser user) {
        long warId = 0l;
        LegendUserInfo lu = LegendService.instance.findLegendUser(user.getId());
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
        user.setTitanSkinInfo(LegendTitanService.instance.getTitanSkinBattleInfo(lu.getId()));
        Map<Integer, Integer> buffs = Maps.newHashMap();
        LegendWarNodeCity city = LegendCityNodeService.instance.getCity(lu.getId());
        if (city != null && city.getWarId() > 0) {
            user.setCityNodeId(city.getNodeId());
            user.setCurHp(city.getCurHp());
            user.setMaxHp(city.getMaxHp());
            user.setShield(LegendBuffService.instance.getShield(city.getWarId(), city.getUserId()));
            user.setFog(LegendBuffService.instance.getFog(city.getWarId(), city.getUserId()));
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
            buffs = GameUtility.add(city.getBuffs(), LegendBuffService.instance.getItemBattleEffects(lu.getId(), warId));
            user.setMagics(city.getMagics());
            user.setCityEffect(city.getCityEffect());
            user.setCityDecorationEffect(city.getCityDecorationEffect());
            user.setMarchEffect(city.getMarchEffect());
            user.setTitleEffect(city.getTitleEffect());
            user.setPetName(city.getPetName());
            user.setPetGid(city.getPetGid());
            user.setPetAdvanceLevel(city.getPetAdvanceLevel());
            user.setPetSkill(city.getPetSkill());
            user.setArtifacts(city.getArtifacts());
            user.setExcellentEquips(city.getExcellentEquips());
            user.setStatues(city.getStatues());
            user.setHeros(city.getHeros());
            user.setEquips(city.getEquips());
            user.setTitans(city.getTitans());
            user.setFighters(city.getFighters());
            user.setArmamentBattleInfo(city.getArmamentBattleInfo());
        } else {
            user.setCurHp(LegendWarNodeCity.InitWallHp);
            user.setMaxHp(LegendWarNodeCity.InitWallHp);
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
        int winNum = 0;
        if (warId > 0) {
            LegendWarFlagUser flag = LegendWarFlagService.instance.findFlagUser(lu.getId(), warId);
            WorldLegendWar war = WorldLegendWarManager.getInstance().getWarRead(warId);
            if (flag != null && war != null) {
                winNum = flag.getWinNumByStatus(war.getStatus());
            }
        }
        user.setWinNum(winNum);
        user.setIconBox(lu.getIconBox());
    }

    public void refreshUser(long userId) {
        WorldLegendUser user = getUserWrite(userId);
        fillData(user);
        user.update();
    }

    public Set<Long> getAllUserIds() {
        return Collections.unmodifiableSet(this.users.keySet());
    }

    public GameLanguage getLanguage(long userId) {
        WorldLegendUser worldUser = this.getUserRead(userId);
        return worldUser.getLanguage();
    }

    public long getAllianceId(long userId) {
        if (userId != UserInfo.ADMIN_USER && userId != UserInfo.NO_USER && userId != UserInfo.NPC_USER) {
            WorldLegendUser w = getUserRead(userId);
            if (w != null)
                return w.getAllianceId();
        }
        return AllianceInfo.NO_ALLIANCE;
    }

    public static WorldLegendUserManager getInstance() {
        return WorldLegendEntityManager.instance.getProcessor(WorldLegendUser.class, WorldLegendEntity.NoWar);
    }

    public boolean hasUser(long userId) {
        return this.users.containsKey(userId);
    }

    public boolean joinWar(long userId) {
        WorldLegendUser user = this.users.get(userId);
        return user != null && user.getJoinWarId() > 0;
    }

    @Override
    protected long getWarId() {
        return WorldLegendEntity.NoWar;
    }

}
