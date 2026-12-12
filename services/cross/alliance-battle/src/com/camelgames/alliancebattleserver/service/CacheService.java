package com.camelgames.alliancebattleserver.service;

import com.camelgames.alliancebattleserver.world.WorldWarUser;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.cross.bean.AlliBattle;
import com.camelgames.doomsdayserver.cross.bean.CrossAlliance;
import com.camelgames.doomsdayserver.cross.bean.CrossUser;
import com.camelgames.doomsdayserver.cross.bean.CrossUserArmy;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.storage.RamCache;
import com.camelgames.tools.Time;

import java.util.Map;

public class CacheService {
    public static CacheService instance;
    RamCache cache;

    public CacheService() {
        instance = this;
    }

    public RamCache getCache() {
        return cache;
    }

    public void setCache(RamCache cache) {
        this.cache = cache;
    }

    /**
     * @param userId
     * @return
     */
    public WorldWarUser getUser(long userId) {
        String key = WorldWarUser.getKey(userId);
        WorldWarUser warUser = (WorldWarUser) cache.get(key);
        if (warUser == null) {
            CrossUser user = BattleUserService.instance.getUser(userId);
            CrossUserArmy army = BattleUserService.instance.getUserArmy(userId);
            if (user == null) {
                LoggerService.error("userId:{} is null", userId);
                return null;
            }
            CrossAlliance alliance = BattleUserService.instance.getAlliance(user.getAllianceId());
            if (alliance == null) {
                LoggerService.debug("userId:{} alliance:{} is null", user.getId(), user.getAllianceId());
                return null;
            }
            warUser = new WorldWarUser(user, army, alliance);
            cache.set(key, warUser, 5 * 60 * 1000L);
        }
        return warUser;
    }

    public Map<Long, ViewUserSimple> getAllianceWarUserMap(AlliBattle war) {
        String key = "watcher_users" + war.getId();
        Map<Long, ViewUserSimple> map = (Map<Long, ViewUserSimple>) cache.get(key);
        if (map == null) {
            synchronized (this) {
                map = (Map<Long, ViewUserSimple>) cache.get(key);
                if (map == null) {
                    map = AllianceWarService.instance.getUserSimpleMapByAllianceId(war.getAttackAllianceId(), war.getDefendAllianceId());
                    cache.set(key, map, 50 * 60 * Time.Second);
                }
            }
        }
        return map;
    }

    public void refreshUserTech(long userId) {
        WorldWarUser user = this.getUser(userId);
        if (user != null) {
            CrossUserArmy army = BattleUserService.instance.getUserArmy(userId);
            if (army != null) {
                user.setTech(army.getTechsList());
                user.setTitanBattleInfo(army.getTitanBattleInfo());
                user.setTitanSkinBattleInfo(army.getTitanSkinBattleInfo());
                user.setArmamentBattleInfo(army.getArmamentBattleInfo());
                user.setFighterAdvanceLevels(GameUtility.convertIntListToMap(army.getFighterAdvanceLevel()));
                user.setFighterSkinGids(GameUtility.convertIntListToMap(army.getFighterSkinGid()));
                user.setFighterTech(user.parseFighterEffect(army.getFighterTech()));
                user.setFighterBattleInfo(user.parseFighterEffect(army.getFighterBattleInfo()));
            }
            LoggerService.debug("refreshUserTech user:{},Tech:{}",userId,user.getTechs());
        }
    }

}
