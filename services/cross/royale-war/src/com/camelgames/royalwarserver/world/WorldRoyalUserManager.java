package com.camelgames.royalwarserver.world;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalWar;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalWarFlagUser;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalWarUserWatch;
import com.camelgames.royalwarserver.bean.RoyalUserInfo;
import com.camelgames.royalwarserver.bean.RoyalWarBuff;
import com.camelgames.royalwarserver.bean.RoyalWarNodeCity;
import com.camelgames.royalwarserver.service.LoggerService;
import com.camelgames.royalwarserver.service.RoyalBuffService;
import com.camelgames.royalwarserver.service.RoyalCityNodeService;
import com.camelgames.royalwarserver.service.RoyalService;
import com.camelgames.royalwarserver.service.RoyalTitanService;
import com.camelgames.royalwarserver.service.RoyalViewService;
import com.camelgames.royalwarserver.service.RoyalWarFlagService;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

public class WorldRoyalUserManager extends WorldRoyalEntityProcessor<WorldRoyalUser> {
    private ConcurrentHashMap<Long, WorldRoyalUser> users = new ConcurrentHashMap<Long, WorldRoyalUser>();

    private WorldRoyalUser getUser(long id, boolean readOnly) {
        if (id == UserInfo.ADMIN_USER || id == UserInfo.NO_USER || id == UserInfo.NPC_USER) {
            return null;
        }
        WorldRoyalUser user = WorldRoyalEntityManager.instance.getEntity(WorldRoyalUser.class, id, WorldRoyalEntity.NoWar, WorldRoyalEntity.NoBattleField);
        if (user == null) {
            return null;
        }
        return user.begin(readOnly);
    }

    public WorldRoyalUser getUserRead(long id) {
        return getUser(id, true);
    }

    public WorldRoyalUser getUserWrite(long id) {
        return getUser(id, false);
    }

    public WorldRoyalUser loadWorldUser(long userId) {
        WorldRoyalUser worldUser = null;
        try {
            RoyalUserInfo userInfo = RoyalService.instance.findRoyalUser(userId);
            if (userInfo != null) {
                worldUser = new WorldRoyalUser(userId);
                worldUser.create();
                fillData(worldUser);
            }
        } catch (Exception e) {
            LoggerService.error("load user " + userId + "error ", e);
        }
        return worldUser;
    }

    @Override
    public void add(WorldRoyalUser t) {
        users.put(t.getId(), t);
    }

    @Override
    public void update(WorldRoyalUser t) {
        t.getSource().copyFrom(t);
    }

    @Override
    public void delete(WorldRoyalUser t) {
        users.remove(t.getId());
    }

    @Override
    protected long getWarId() {
        return WorldRoyalEntity.NoWar;
    }

    @Override
    protected int getBattleField() {
        return WorldRoyalEntity.NoBattleField;
    }

    @Override
    public WorldRoyalUser get(long id) {
        WorldRoyalUser worldUser = this.users.get(id);
        if (worldUser == null) {
            worldUser = loadWorldUser(id);
        }
        return worldUser;
    }

    public void fillData(WorldRoyalUser user) {
        long warId = 0l;
        int battleField = 0;
        RoyalUserInfo lu = RoyalService.instance.findRoyalUser(user.getId());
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
        user.setTitanSkinInfo(RoyalTitanService.instance.getTitanSkinBattleInfo(lu.getId()));
        user.setFireworkEffect(0);
        Map<Integer, Integer> buffs = Maps.newHashMap();
        RoyalWarNodeCity city = RoyalCityNodeService.instance.getCity(lu.getId());
        if (city != null && city.getWarId() > 0) {
            user.setCityNodeId(city.getNodeId());
            user.setCurHp(city.getCurHp());
            user.setMaxHp(city.getMaxHp());
            user.setShield(RoyalBuffService.instance.getShield(city.getWarId(), city.getUserId()));
            user.setFog(RoyalBuffService.instance.getFog(city.getWarId(), city.getUserId()));
            user.setCityLevel(city.getCityLevel());
            user.setTowerLevel(city.getTowerLevel());
            user.setMaxReinforce(city.getMaxReinforce());
            user.setMaxRallyTroop(city.getMaxRallyTroop());
            user.setMaxRallySolider(city.getMaxRallySolider());
            warId = city.getWarId();
            battleField = city.getBattleField();
            user.setAcademyTechs(city.getAcademyTechs());
            user.setUserTechs(city.getUserTechs());
            user.setEquipTechs(city.getEquipTechs());
            user.setBadgeTechs(city.getBadgeTechs());
            buffs = GameUtility.add(city.getBuffs(), RoyalBuffService.instance.getSpecialItemBattleEffects(lu.getId(), warId));
//            buffs = GameUtility.add(buffs, RoyalBuffService.instance.getSpecialItemBattleEffects(lu.getId(), warId));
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
            user.setNuclearCount(city.getNuclearCount());
            
            RoyalWar war = RoyalService.instance.findRoyalWar(warId);
            List<RoyalWarBuff> royalCityBuffs = RoyalBuffService.instance.findBuffs(warId, user.getId());
            user.setItemBuffs(Lists.newArrayList());
            for (RoyalWarBuff buff : royalCityBuffs) {
                if(buff.getGid() == GlobalType.itemRW1.id() && buff.isTakeEffect()){
                	user.getItemBuffs().add(RoyalViewService.instance.createViewCityBuff(buff));
                }
                if(buff.getGid() == GlobalType.itemRW3.id() && buff.isTakeEffect()){
                	user.getItemBuffs().add(RoyalViewService.instance.createViewCityBuff(buff));
                }
                if(buff.getGid() == GlobalType.itemRW6.id() && buff.isTakeEffect()){
                	user.getItemBuffs().add(RoyalViewService.instance.createViewCityBuff(buff));
                }
                if (GlobalType.isRwFireworkSkin(buff.getGid()) && buff.isTakeEffect()) {
                    user.setFireworkEffect(buff.getGid());
                }
            }
            
        } else {
            user.setCurHp(RoyalWarNodeCity.InitWallHp);
            user.setMaxHp(RoyalWarNodeCity.InitWallHp);
            user.setShield(0);
            user.setFog(0);
            user.setTowerLevel(0);
            user.setJoinWarId(0);
            user.setJoinBattleField(0);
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
            user.setStatues("");
        }
        user.setBuffs(buffs);
        if (warId == 0 || battleField == 0) {
            RoyalUserInfo userInfo = RoyalService.instance.findRoyalUser(user.getId());
            if (userInfo != null) {
                RoyalWarUserWatch watch = RoyalService.instance.findUserWatch(user.getId(), userInfo.getWarId());
                if (watch != null && !watch.isQuit()) {
                    warId = watch.getWarId();
                    battleField = watch.getBattleField();
                }
            }
        }
        user.setJoinWarId(warId);
        user.setJoinBattleField(battleField);
        int curOutState = 0;
        if (warId > 0) {
            RoyalWar war = RoyalService.instance.findRoyalWar(warId);
            RoyalWarFlagUser flag = RoyalWarFlagService.instance.findFlagUser(lu.getId(), warId);
            if (flag != null && war != null) {
                curOutState = flag.getUpState(war.getStatus());
            }
            user.setCurOutState(curOutState);
        }
        user.setIconBox(lu.getIconBox());
    }

    public void refreshUser(long userId) {
        WorldRoyalUser user = getUserWrite(userId);
        fillData(user);
        user.update();
    }

    public static WorldRoyalUserManager getInstance() {
        return WorldRoyalEntityManager.instance.getProcessor(WorldRoyalUser.class, WorldRoyalEntity.NoWar, WorldRoyalEntity.NoBattleField);
    }

    public boolean hasUser(long userId) {
        return this.users.containsKey(userId);
    }

    public boolean joinWar(long userId) {
        WorldRoyalUser user = this.users.get(userId);
        return user != null && user.getJoinWarId() > 0;
    }
}
