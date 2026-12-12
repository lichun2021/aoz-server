package com.camelgames.doomsdayserver.world;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

import org.apache.commons.lang.StringUtils;

import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameEnums.RankInfoType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.AllianceBuff;
import com.camelgames.doomsdayserver.bean.AllianceBuildingInfo;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.AllianceMember;
import com.camelgames.doomsdayserver.bean.TroopInfo;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.AllianceAgendaService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.PopularityService;
import com.camelgames.doomsdayserver.service.alliance.AllianceBuffService;
import com.camelgames.doomsdayserver.service.alliance.AllianceBuildingService;
import com.camelgames.doomsdayserver.service.alliance.AllianceLogger;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.service.rank.RankUnit;
import com.camelgames.storage.RamCache;
import com.camelgames.tools.Time;
import com.google.code.yanf4j.util.ConcurrentHashSet;
import com.google.common.collect.Lists;

public class WorldAllianceManager extends WorldEntityProcessor<WorldAlliance> {
    private ConcurrentHashMap<Long, WorldAlliance> alliances = new ConcurrentHashMap<Long, WorldAlliance>();
    private ConcurrentHashMap<GameLanguage, CopyOnWriteArrayList<Long>> languageAllianceIds = new ConcurrentHashMap<GameLanguage, CopyOnWriteArrayList<Long>>();
    private RamCache cache = new RamCache(WorldAllianceManager.class.getSimpleName());
    private ConcurrentHashSet<Long> localAllianceIds = new ConcurrentHashSet<Long>();

    private boolean isAllianceMemberFull(long allianceId) {
        WorldAlliance alliance = this.alliances.get(allianceId);
        if (alliance == null) {
            return true;
        }
        return alliance.isFull();
    }

    private long getAllianceMinPower(long allianceId) {
        WorldAlliance alliance = this.alliances.get(allianceId);
        if (alliance == null) {
            return 0;
        }
        return alliance.getMinPower();
    }

    private long getAllianceMinCityLevel(long allianceId) {
        WorldAlliance alliance = this.alliances.get(allianceId);
        if (alliance == null) {
            return 0;
        }
        return alliance.getMinCityLevel();
    }

    public WorldAlliance loadWorldAlliance(long allianceId) {
        WorldAlliance worldAlliance = null;

        AllianceInfo allianceInfo = AllianceService.instance.getAllianceInfo(allianceId);
        if (allianceInfo != null) {
            worldAlliance = new WorldAlliance();
            worldAlliance.setId(allianceId);
            AllianceLogger allianceLogger = new AllianceLogger(allianceId);
            worldAlliance.setAllianceLogger(allianceLogger);
            this.fillData(allianceInfo, worldAlliance);
            worldAlliance.refreshBuffBuildingEffectMap();
            worldAlliance.create();
            localAllianceIds.add(allianceId);
        }

        return worldAlliance;
    }

    @Override
    protected WorldAlliance get(long id) {
        WorldAlliance worldAlliance = this.alliances.get(id);
        if (worldAlliance == null) {
            synchronized (this) {
                worldAlliance = this.loadWorldAlliance(id);
            }
        }

        return worldAlliance;
    }

    private CopyOnWriteArrayList<Long> getAllianceIdsByLanguage(GameLanguage language) {
        CopyOnWriteArrayList<Long> ids = languageAllianceIds.get(language);
        if (ids == null) {
            ids = new CopyOnWriteArrayList<Long>();
            this.languageAllianceIds.put(language, ids);
        }
        return ids;
    }

    @Override
    protected void add(WorldAlliance alliance) {
        if (alliances.containsKey(alliance.getId())) {
            WorldAlliance oldAlliance = alliances.get(alliance.getId());
            delete(oldAlliance);
        }
        alliances.put(alliance.getId(), alliance);
        CopyOnWriteArrayList<Long> ids = getAllianceIdsByLanguage(alliance.getLanguage());
        ids.addIfAbsent(alliance.getId());
        localAllianceIds.add(alliance.getId());
    }

    @Override
    protected void update(WorldAlliance alliance) {
        CopyOnWriteArrayList<Long> ids = getAllianceIdsByLanguage(((WorldAlliance) alliance.getSource()).getLanguage());
        ids.remove(alliance.getId());
        alliance.getSource().copyFrom(alliance);
        CopyOnWriteArrayList<Long> ids2 = getAllianceIdsByLanguage(alliance.getLanguage());
        ids2.addIfAbsent(alliance.getId());
    }

    @Override
    protected void delete(WorldAlliance alliance) {
        alliances.remove(alliance.getId());
        CopyOnWriteArrayList<Long> ids = getAllianceIdsByLanguage(alliance.getLanguage());
        ids.remove(alliance.getId());
        localAllianceIds.remove(alliance.getId());
    }

    private WorldAlliance getAlliance(long id, boolean readOnly) {
        WorldAlliance alliance = WorldEntityManager.instance.getEntity(WorldAlliance.class, id);
        if (alliance == null) {
            return null;
        }
        return alliance.begin(readOnly);
    }

    public WorldAlliance getAllianceRead(long id) {
        return getAlliance(id, true);
    }

    public WorldAlliance getAllianceWrite(long id) {
        return getAlliance(id, false);
    }

    private void fillData(AllianceInfo allianceInfo, WorldAlliance alliance) {
        alliance.setLanguage(allianceInfo.getLanguage());
        alliance.setPower(AllianceService.instance.getAlliancePower(alliance.getId()));
        List<AllianceMember> members = AllianceService.instance.getAllianceMembers(alliance.getId());
        alliance.setMemberCount(members.size());
        alliance.setName(allianceInfo.getName());
        alliance.setNeedVerify(allianceInfo.isNeedVerify());
        alliance.setShortName(allianceInfo.getShortName());
        alliance.setFlag(allianceInfo.getFlag());
        alliance.setFlagBuffIcon(allianceInfo.getFlagBuffIcon());
        alliance.setKillCount(AllianceService.instance.getAllianceKillCount(alliance.getId()));
        alliance.setCustomFlag(allianceInfo.getCustomFlag());
        alliance.setCustomFlagEffect(allianceInfo.getCustomFlagEffect());
        alliance.setFull(AllianceService.instance.isAllianceMemberFull(alliance.getId()));
        alliance.setFromServerId(allianceInfo.getFromServerId());
        alliance.setMinCityLevel(allianceInfo.getMinCityLevel());
        alliance.setMinPower(allianceInfo.getMinPower());
        AllianceMember allianceMember = AllianceService.instance.getAllianceChief(allianceInfo.getId());
        if (allianceMember != null) {
            alliance.setChiefId(allianceMember.getUserId());
        }
        alliance.setLastAgendaTime(AllianceAgendaService.instance.getLastAgendaModifyTime(allianceInfo.getId()));

        alliance.setAllianceCitySkin(0);
        alliance.setAllianceFlagSkin(0);
        alliance.setAllianceEffectSkin(0);
        alliance.setFlagBuffIconGid(0);
        alliance.setAllianceCityExpireTime(0);
        alliance.setAllianceFlagExpireTime(0);
        alliance.setAllianceEffectSkinExpireTime(0);
        alliance.setAllianceFlagIconBoxExpireTime(0);
        alliance.getAllianceFlagIconBox().clear();
        for (AllianceBuff b : AllianceBuffService.instance.queryAllianceBuffs(allianceInfo.getId())) {
            if (b.isTakeEffect()) {
                if (GlobalType.isAllianceCitySkin(b.getGid())) {
                    alliance.setAllianceCitySkin(b.getGid());
                    alliance.setAllianceCityExpireTime(b.getExpireTime());
                } else if (GlobalType.isAllianceFlagSkin(b.getGid())) {
                    alliance.setAllianceFlagSkin(b.getGid());
                    alliance.setAllianceFlagExpireTime(b.getExpireTime());
                } else if (GlobalType.isAllianceCityEffectSkin(b.getGid())) {
                    alliance.setAllianceEffectSkin(b.getGid());
                    alliance.setAllianceEffectSkinExpireTime(b.getExpireTime());
                }else if(GlobalType.isAllianceFlagIconBox(b.getGid())) {
                	alliance.setFlagBuffIconGid(b.getGid());
                	alliance.setAllianceFlagIconBoxExpireTime(b.getExpireTime());
                }
            }
            if (GlobalType.isAllianceFlagIconBox(b.getGid())) {
                if (b.getExpireTime() > Time.nowLong()) {
                    alliance.getAllianceFlagIconBox().put(b.getGid(), b.getExpireTime());
                }
            }
        }
        List<AllianceBuildingInfo> honorBuilding = AllianceBuildingService.instance.getValidAllianceHonorBuildingInfo(alliance.getId());
        alliance.setAllianceHonorBuilding(honorBuilding);
        alliance.setPower(AllianceService.instance.getAlliancePower(alliance.getId()));
        alliance.setSeasonPopularity(PopularityService.instance.getAllianceSeasonPopularity(alliance.getId()));
        alliance.setAnnualPopularity(PopularityService.instance.getAllianceAnnualPopularity(alliance.getId()));
        alliance.setAlliIndiSeasonPopularity(PopularityService.instance.getAllianceIndiSeasonPopularity(alliance.getId()));
        alliance.setAlliIndiAnnualPopularity(PopularityService.instance.getAllianceIndiAnnualPopularity(alliance.getId()));
    }

    public void refreshAlliance(long allianceId) {
        AllianceInfo allianceInfo = AllianceService.instance.getAllianceInfo(allianceId);
        WorldAlliance alliance = this.getAllianceWrite(allianceId);
        fillData(allianceInfo, alliance);
        alliance.update();
    }

    public void refreshInviteCount(WorldAlliance alliance,int count) {
        if(alliance != null){
            alliance.setCurDayInviteCount(count+1);
            alliance.setLastInviteTime(Time.nowLong());
            alliance.update();
        }
    }
    
    public void deltaAlliancePower(long allianceId, int power) {
        WorldAlliance alliance = getAllianceWrite(allianceId);
        if (alliance == null) {
            LoggerService.error("WorldAllianceManager deltaAlliancePower alliance {} is null", allianceId);
            StackTraceElement[] traceElements = new RuntimeException().getStackTrace();
            int threadStep = 6;
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < threadStep && i < traceElements.length; ++i) {
                sb.append(traceElements[i].toString());
                sb.append(" ");
            }
            LoggerService.error("WorldAllianceManager deltaAlliancePower alliance {} contextName {}, thread {}, when {}",
                    allianceId, RequestContext.getCurrentContextName(), Thread.currentThread().getId(),
                    sb.toString());
            return;
        }
        alliance.setPower(alliance.getPower() + power);
        alliance.update();

        RankingManager.instance.recordRanking(RankInfoType.AlliancePower, allianceId);
    }
    
    public void deltaAlliancePopularity(long allianceId, int popularity) {
        WorldAlliance alliance = getAllianceWrite(allianceId);
        if (alliance == null) {
            return;
        }
        alliance.setSeasonPopularity(alliance.getSeasonPopularity() + popularity);
        alliance.setAnnualPopularity(alliance.getAnnualPopularity() + popularity);
        alliance.update();

        RankingManager.instance.recordRanking(RankInfoType.AlliancePopularity, allianceId);
    }

    public AllianceLogger getAllianceLogger(long allianceId) {
        WorldAlliance worldAlliance = getAllianceRead(allianceId);
        return worldAlliance.getAllianceLogger();
    }

    public RamCache getCache() {
        return cache;
    }

    public void setCache(RamCache cache) {
        this.cache = cache;
    }
    
    private String getLastSearchKeyword(long userId) {
        return "alliance_invite_last_keyword_" + userId;
    }
    private String getLastSearchCacheListKey(long userId, String keyword) {
        return "alliance_list_notify_" + userId + "_" + keyword;
    }
    
    @SuppressWarnings("unchecked")
    public List<Long> getRecentCacheList(long userId, String keyword) {
        List<Long> notified = (List<Long>) cache.get(getLastSearchCacheListKey(userId, keyword));
        return notified;
    }
    
    public WorldAlliance getMapNodeAlliance(MapNode node) {
        if (node.isAllianceNode()) {
        	if(node.isSuperCarnivalCity()) {
        		long nodeUserId = node.getUserId();
        		WorldUser worldUser = WorldUserManager.getInstance().getUserRead(nodeUserId);
        		if(worldUser != null && worldUser.hasAlliance()) {
        			return getAllianceRead(worldUser.getAllianceId());
        		}else {
        			return null;
        		}
        	}else {
        		return getAllianceRead(((AllianceMapNode) node).getAllianceId());
			}
            
        } else {
            if (node.getUserId() == UserInfo.NO_USER || node.getUserId() == UserInfo.NPC_USER) {
                return null;
            } else {
                return getAllianceRead(AccountService.instance.getUserInfo(node.getUserId()).getAllianceId());
            }
        }
    }

    public long getMapNodeAllianceId(MapNode node) {
        if (node.isAllianceNode()) {
        	if (node.isAllianceNode()) {
        		long nodeUserId = node.getUserId();
        		WorldUser worldUser = WorldUserManager.getInstance().getUserRead(nodeUserId);
        		if(worldUser != null && worldUser.hasAlliance()) {
        			return worldUser.getAllianceId();
        		}else {
        			return 0;
        		}
        	}else {
        		return ((AllianceMapNode) node).getAllianceId();
			}
        } else {
            if (node.getUserId() == UserInfo.NO_USER || node.getUserId() == UserInfo.NPC_USER) {
                return 0;
            } else {
                return AccountService.instance.getUserInfo(node.getUserId()).getAllianceId();
            }
        }
    }

    public WorldAlliance getTroopAlliance(TroopInfo troopInfo) {
        if (troopInfo == null) {
            return null;
        }
        UserInfo userInfo = AccountService.instance.getUserInfo(troopInfo.getUserId());
        return getAllianceRead(userInfo.getAllianceId());
    }

    public WorldAlliance getUserAlliance(long userId) {
        WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
        if (user.hasAlliance()) {
            return getAllianceRead(user.getAllianceId());
        } else {
            return null;
        }
    }

    public Set<Long> getAllAllianceIds() {
        return Collections.unmodifiableSet(this.alliances.keySet());
    }

    public List<WorldAlliance> getMapNodeRelateAlliances(MapNode mapNode) {
        List<WorldAlliance> ret = new ArrayList<WorldAlliance>();
        WorldAlliance nodeAlliance = getMapNodeAlliance(mapNode);
        if (nodeAlliance != null) {
            ret.add(nodeAlliance);
        }
        List<Long> userIds = new ArrayList<Long>();
        userIds.addAll(mapNode.getMarchingTroops().values());
        userIds.addAll(mapNode.getWaitingAttackTroops().values());
        userIds.addAll(mapNode.getRallyingTroops().values());
        for (long userId : userIds) {
            WorldAlliance userAlliance = getUserAlliance(userId);
            if (!ret.contains(userAlliance)) {
                ret.add(userAlliance);
            }
        }
        return ret;
    }

    @SuppressWarnings("unchecked")
    public List<Long> searchInviteUserByKeyWorld(String keyword, long userId, boolean openPanel) {
        keyword = GameUtility.filterSql(keyword);
        String lastSearchKeyword = getLastSearchKeyword(userId);

        String lastSearchCacheListKey = getLastSearchCacheListKey(userId, keyword);

        Object lastKeyWord = cache.get(lastSearchKeyword);
        if (lastKeyWord != null) {
            if (openPanel || !lastKeyWord.equals(keyword)) {
                cache.remove(lastSearchCacheListKey);
            }
        }
        cache.set(lastSearchKeyword, keyword);

        List<Long> notified = (List<Long>) cache.get(lastSearchCacheListKey);
        if (notified == null) {
            notified = Lists.newArrayList();
        } else {
            notified = Lists.newArrayList(notified);
        }

        // 根据玩家战力值排序
        List<Long> validList = AccountService.instance.searchUserIdList(keyword);
        validList.removeAll(notified);

        List<Long> ret = findtop(validList, RankInfoType.UserPower);
        notified.addAll(ret);
        cache.set(lastSearchCacheListKey, notified);

        return ret;
    }

    @SuppressWarnings("unchecked")
    public List<Long> searchAllianceByKeyword(String keyword, long userId, boolean openPanel) {
        WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
        keyword = GameUtility.filterSql(keyword);
        String lastSearchKeyWord = getLastSearchKeyword(userId);

        String lastSearchCacheListKey = getLastSearchCacheListKey(userId, keyword);

        Object lastKeyWord = cache.get(lastSearchKeyWord);
        if (lastKeyWord != null) {
            if (openPanel || !lastKeyWord.equals(keyword)) {
                cache.remove(lastSearchCacheListKey);
            }
        }
        cache.set(lastSearchKeyWord, keyword);

        List<Long> notified = (List<Long>) cache.get(lastSearchCacheListKey);
        if (notified == null) {
            notified = Lists.newArrayList();
        } else {
            notified = Lists.newArrayList(notified);
        }

        List<Long> ret = StringUtils.isEmpty(keyword) ? searchAllianceByRecommend(user, notified) : searchAllianceByKeyword(keyword, notified);
        notified.addAll(ret);
        cache.set(lastSearchCacheListKey, notified);
        return ret;
    }

    private List<Long> searchAllianceByKeyword(String keyword, List<Long> oldIds) {
        int resultLimit = 10;
        String sql = "select id from alliance where short_name like '%" + keyword + "%' or name like '%" + keyword + "%'";
        List<Long> ret = AllianceService.instance.searchAllianceIdList(sql);
        ret.removeAll(oldIds);
        return findtop(ret, RankInfoType.AlliancePower, resultLimit);
    }
    
    private List<Long> searchAllianceByRecommend(WorldUser user, List<Long> oldIds) {
        int resultLimit = 50, topSize = 3;
        List<Long> allOldIds = new ArrayList<Long>(oldIds);
        List<Long> complements = new ArrayList<>();
        List<Long> allLanguageActive = new ArrayList<>();
        List<Long> result = new ArrayList<>();
        
        long time = Time.nowLong();
        
        // 前3推荐联盟的条件: 1.公开招募 2.语言为玩家语言 3.人数未满  4.主城等级符合 5.是活跃联盟（全局变量allianceIsActive配置）
        List<Long> qualifiedIds = filterRecommendAlliancesWithoutRanking(user, allOldIds, 
                AllianceService.instance.searchAllianceIdList("select id from alliance where language="+user.getLanguage().id()+" and need_verify=0"), topSize, true);
        LoggerService.debug("searchAllianceByRecommend user="+user.getId()+" step1 qualified alliances="+qualifiedIds.toString()+"  costTime:"+(Time.nowLong() - time));
        
        time = Time.nowLong();
        // 如果满足前3条件的不足3个，则从所有语言的联盟中补充
        if (qualifiedIds.size() < topSize) {
            allOldIds.addAll(qualifiedIds);
            complements = AllianceService.instance.searchAllianceIdList("select id from alliance where need_verify=0");
            allLanguageActive = filterRecommendAlliancesWithoutRanking(user, allOldIds, complements, topSize - qualifiedIds.size(), true);
            if (allLanguageActive.size() <= topSize - qualifiedIds.size()) {
                qualifiedIds.addAll(allLanguageActive);
                LoggerService.debug("searchAllianceByRecommend user="+user.getId()+" step2 active all language alliances="+allLanguageActive.toString()+"  costTime:"+(Time.nowLong() - time));
            }
            else {
                List<Long> allLanTop = findTop3Rank(allLanguageActive, RankInfoType.AlliancePower, topSize - qualifiedIds.size());
                qualifiedIds.addAll(allLanTop);
                LoggerService.debug("searchAllianceByRecommend user="+user.getId()+" step2 active allLanTop alliances="+allLanTop.toString()+"  costTime:"+(Time.nowLong() - time));
            }
        }
        
        time = Time.nowLong();
        //如果还不足3个，从非活跃的公开招募联盟中补充
        if (qualifiedIds.size() < topSize) {
            allOldIds.addAll(allLanguageActive);
            time = Time.nowLong();
            List<Long> notVerify = filterRecommendAlliancesWithoutRanking(user, allOldIds, complements, topSize - qualifiedIds.size(), false);
            time = Time.nowLong();
            List<Long> notVerifyTop = findTop3Rank(notVerify, RankInfoType.AlliancePower, topSize - qualifiedIds.size());
            qualifiedIds.addAll(notVerifyTop);
            LoggerService.debug("searchAllianceByRecommend user="+user.getId()+" step3--1 inactive open alliances="+notVerifyTop.toString()+"  costTime:"+(Time.nowLong() - time));
        }
        
        time = Time.nowLong();
        //前3联盟的排序优先级  1.联盟总人数 2.联盟总战力
        List<Long> top3 = findTop3Rank(qualifiedIds, RankInfoType.AlliancePower, topSize);
        result.addAll(top3);
        allOldIds.addAll(top3);
        LoggerService.debug("searchAllianceByRecommend user="+user.getId()+" top3 alliances="+top3.toString()+"  costTime:"+(Time.nowLong() - time));
        
        time = Time.nowLong();
        // 4-6推荐联盟
        List<Long> second3s = filterRecommendAlliancesWithoutRanking(user, allOldIds, 
                AllianceService.instance.searchAllianceIdList("select id from alliance"), topSize, false);
        // 4-6联盟的排序优先级  1.联盟总人数 2.联盟总战力
        List<Long> second3 = findTop3Rank(second3s, RankInfoType.AlliancePower, topSize);
        result.addAll(second3);
        allOldIds.addAll(second3);
        LoggerService.debug("searchAllianceByRecommend user="+user.getId()+" 4-6--1 alliances="+second3.toString()+"  costTime:"+(Time.nowLong() - time));
        
        time = Time.nowLong();
        //剩下的按原逻辑补齐
        List<Long> sameLanguageIds = filterRecommendAlliances(user, allOldIds,
                AllianceService.instance.searchAllianceIdList("select id from alliance where language=" + user.getLanguage().id()), resultLimit - result.size());
        result.addAll(sameLanguageIds);
        allOldIds.addAll(sameLanguageIds);
        if (result.size() >= resultLimit) {
            return result;
        }
        
        if (user.getLanguage() == GameLanguage.zh_CN || user.getLanguage() == GameLanguage.zh_TW) {
            GameLanguage otherChinaLan = user.getLanguage() == GameLanguage.zh_CN ? GameLanguage.zh_TW : GameLanguage.zh_CN;
            List<Long> otherChinaIds = filterRecommendAlliances(user, allOldIds,
                    AllianceService.instance.searchAllianceIdList("select id from alliance where language=" + otherChinaLan.id()), resultLimit - result.size());
            result.addAll(otherChinaIds);
            allOldIds.addAll(otherChinaIds);
        }
        if (result.size() >= resultLimit) {
            return result;
        }
        
        List<Long> allAllianceIds = filterRecommendAlliances(user, allOldIds, 
                AllianceService.instance.searchAllianceIdList("select id from alliance"), resultLimit - result.size());
        result.addAll(allAllianceIds);
        return result;
    }
    /*
    private List<Long> searchAllianceByRecommend(WorldUser user, List<Long> oldIds) {
        int resultLimit = 10;
        List<Long> allOldIds = new ArrayList<Long>(oldIds);
        List<Long> ret = Lists.newArrayList();
        List<Long> sameLanguageIds = filterRecommendAlliances(user, allOldIds,
                AllianceService.instance.searchAllianceIdList("select id from alliance where language=" + user.getLanguage().id()), 10 - ret.size());
        
        ret.addAll(sameLanguageIds);
        allOldIds.addAll(sameLanguageIds);
        if (ret.size() >= resultLimit) {
            return ret;
        }
        
        if (user.getLanguage() == GameLanguage.zh_CN || user.getLanguage() == GameLanguage.zh_TW) {
            GameLanguage otherChinaLan = user.getLanguage() == GameLanguage.zh_CN ? GameLanguage.zh_TW : GameLanguage.zh_CN;
            List<Long> otherChinaIds = filterRecommendAlliances(user, allOldIds,
                    AllianceService.instance.searchAllianceIdList("select id from alliance where language=" + otherChinaLan.id()), 10 - ret.size());
            ret.addAll(otherChinaIds);
            allOldIds.addAll(otherChinaIds);
        }
        if (ret.size() >= resultLimit) {
            return ret;
        }
        
        List<Long> allAllianceIds = filterRecommendAlliances(user, allOldIds, AllianceService.instance.searchAllianceIdList("select id from alliance"),
                10 - ret.size());
        ret.addAll(allAllianceIds);
        return ret;
    }
    */
    private List<Long> filterRecommendAlliancesWithoutRanking(WorldUser user, List<Long> allOldIds, List<Long> allianceIdList, int resultLimit, boolean needActiveAlliance) {
        if (resultLimit <= 0) {
            return Lists.newArrayList();
        }
        allianceIdList.removeAll(allOldIds);
        List<Long> ret = Lists.newArrayList();
        if (needActiveAlliance) {
            HashSet<Long> activeAlliances = AllianceService.instance.getActiveAlliances();
            for (long id : allianceIdList) {
                if (!activeAlliances.contains(id) || isAllianceMemberFull(id) || user.getPower() < getAllianceMinPower(id) || user.getCityLevel() + 1 < getAllianceMinCityLevel(id)) {
                    continue;
                }
                ret.add(id);
            }
        }
        else {
            for (long id : allianceIdList) {
                if (isAllianceMemberFull(id) || user.getPower() < getAllianceMinPower(id) || user.getCityLevel() + 1 < getAllianceMinCityLevel(id)) {
                    continue;
                }
                ret.add(id);
            }
        }
        return ret;
    }
    
    private List<Long> filterRecommendAlliances(WorldUser user, List<Long> allOldIds, List<Long> allianceIdList, int resultLimit) {
        if (resultLimit <= 0) {
            return Lists.newArrayList();
        }
        allianceIdList.removeAll(allOldIds);
        List<Long> ret = Lists.newArrayList();
        for (long id : allianceIdList) {
            if ((isAllianceMemberFull(id) || user.getPower() < getAllianceMinPower(id) || user.getCityLevel() + 1 < getAllianceMinCityLevel(id))) {
                continue;
            }
            ret.add(id);
        }
        return findtop(ret, RankInfoType.AlliancePower, resultLimit);
    }
    
    private List<Long> findtop(List<Long> validList, RankInfoType type, int limit) {
        TreeSet<RankUnit> units = new TreeSet<RankUnit>(new Comparator<RankUnit>() {
            @Override
            public int compare(RankUnit o1, RankUnit o2) {
                if (o1.getScore() == o2.getScore()) {
                    if (o1.getId() == o2.getId())
                        return 0;
                    return o1.getId() > o2.getId() ? 1 : -1;
                }
                return o1.getScore() > o2.getScore() ? -1 : 1;
            }
        });
        for (long id : validList) {
            RankUnit unit = new RankUnit().setId(id).setScore(RankingManager.instance.get(type).getScore(id));
            units.add(unit);
        }

        List<Long> ret = Lists.newArrayList();
        for (RankUnit unit : units) {
            if (ret.size() >= limit)
                break;
            ret.add(unit.getId());
        }
        return ret;
    }

    private List<Long> findtop(List<Long> validList, RankInfoType type) {
        return findtop(validList, type, 10);
    }

    public static WorldAllianceManager getInstance() {
        return WorldEntityManager.instance.getProcessor(WorldAlliance.class);
    }

    public boolean hasAlliance(long allianceId) {
        return localAllianceIds.contains(allianceId);
    }

    public void loadLocalAllianceIds() {
        localAllianceIds.addAll(GameStorageManager.getInstance().getDbTool().getJdbcTemplate().queryForList("select id from alliance", Long.class));
    }
    
    private List<Long> findTop3Rank(List<Long> validList, RankInfoType type, int limit) {
        TreeSet<RecommendRankUnit> units = new TreeSet<RecommendRankUnit>(new Comparator<RecommendRankUnit>() {
            @Override
            public int compare(RecommendRankUnit o1, RecommendRankUnit o2) {
                if (o1.getMemberCurrent() > o2.getMemberCurrent())
                    return -1;
                else if (o1.getMemberCurrent() < o2.getMemberCurrent())
                    return 1;
                else {
                    if (o1.getPower() > o2.getPower())
                        return -1;
                    else if (o1.getPower() < o2.getPower())
                        return 1;
                    else return 0;
                }
            }
        });
        for (long id : validList) {
        	WorldAlliance worldAlliance = WorldAllianceManager.getInstance().get(id);
        	int curMember = 0;
        	if(worldAlliance != null) {
        		curMember = worldAlliance.getMemberCount();
        	}
            long power = RankingManager.instance.get(type).getScore(id);
            RecommendRankUnit unit = new RecommendRankUnit(id, curMember, power);
            units.add(unit);
        }
        List<Long> ret = new ArrayList<>();
        for (RecommendRankUnit unit : units) {
            if (ret.size() >= limit)
                break;
            ret.add(unit.getId());
        }
        return ret;
    }
    
    private class RecommendRankUnit {
        long allianceId;
        int memberCurrent;
        long alliancePower;
        RecommendRankUnit(long id, int current, long power) {
            allianceId = id;
            memberCurrent = current;
            alliancePower = power;
        }
        public long getId() {
            return allianceId;
        }
        public long getPower() {
            return alliancePower;
        }
        public int getMemberCurrent() {
            return memberCurrent;
        }
    };
}
