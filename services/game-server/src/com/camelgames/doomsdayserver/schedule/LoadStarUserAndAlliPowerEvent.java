package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.GameEnums.RankInfoType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.CityBuff;
import com.camelgames.doomsdayserver.bean.UserIcon;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserPowerStatistic;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.cross.StarRankDBToolManager;
import com.camelgames.doomsdayserver.cross.bean.CrossStarAlliRank;
import com.camelgames.doomsdayserver.cross.bean.CrossStarUserRank;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionStarManager;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.CityBuffService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.UserIconService;
import com.camelgames.doomsdayserver.service.rank.RankUnit;
import com.camelgames.doomsdayserver.service.rank.Ranking;
import com.camelgames.doomsdayserver.world.RankingManager;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;
import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class LoadStarUserAndAlliPowerEvent extends ScheduleEvent {

    int num = GlobalConf.instance.getMaxCommonRankInfoNum();
    
    Map<Long, Integer> buildingPowerMap = Maps.newHashMap();
    // 城内建筑战力
    Map<Long, Integer> userBuildingPowerMap = Maps.newHashMap();
    Map<Long, Integer> userXpMap = Maps.newHashMap();

    public LoadStarUserAndAlliPowerEvent(long delay) {
        super(Time.startOfDay(Time.nowLong()) + Time.Day - Time.nowLong() + (long)(Math.random() * ( 100 * Time.Minute)));
    }

    public LoadStarUserAndAlliPowerEvent() {
        
    }
    
    @Override
    public void exec() {
        try {
            JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();
            List<Map> resultMap = dbTool.getList("select user_id as k, building, troop+building+academy_tech+defence+equip+pure+pet+badge+hero+zombie_gene+decorate as v from "
                    + UserPowerStatistic.EntryTableName, new Object[] {});
            for (Map row : resultMap) {
                if (row.get("k") == null || row.get("v") == null) {
                    continue;
                }
                long k = ((Number) row.get("k")).longValue();
                int v = ((Number) row.get("v")).intValue();
                int b = ((Number) row.get("building")).intValue();
                buildingPowerMap.put(k, v);
                userBuildingPowerMap.put(k, b);
            }
            List<Map> userXpList = dbTool.getList("SELECT id, xp FROM " + UserInfo.EntryTableName, new Object[]{});
            for (Map row : userXpList) {
                if (!row.containsKey("id") || !row.containsKey("xp")) {
                    continue;
                }
                long id = ((Number) row.get("id")).longValue();
                int xp = ((Number) row.get("xp")).intValue();
                userXpMap.put(id, xp);
            }
            refreshStarUser(num,RankInfoType.UserPower);
            refreshStarUser(num,RankInfoType.UserKillEnemy);
            refreshStarUser(num,RankInfoType.UserLevel);
            refreshStarUser(num,RankInfoType.UserMajorCityLevel);
            refreshStarAlli(num,RankInfoType.AlliancePower);
            refreshStarAlli(num,RankInfoType.AllianceKillEnemy);
            refreshStarUser(num,RankInfoType.UserDecorate);
            refreshStarUser(num,RankInfoType.UserPopularity);
            refreshStarAlli(num, RankInfoType.AlliancePopularity);
            ScheduleEventManager.instance.submit(new LoadStarUserAndAlliPowerEvent(0));

            LoggerService.debug("LoadStarUserAndAlliPowerEvent");

        } catch (Exception e) {
            LoggerService.error(this.getClass() + " error!", e);
        }
    }

    private void refreshStarUser(int num, RankInfoType type) {
        switch (type) {
            case UserPopularity: {
                // 跨年后清掉过期数据
                long now = Time.nowLong();
                if (Time.isSameDay(now, Time.startOfYear(now))) {
                    JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();
                    RankingManager.instance.loadUserPopularity(dbTool);
                }
                break;
            }
        }
        Ranking ranking = RankingManager.instance.get(type);
        List<RankUnit> units = ranking.topN(num);
        UserInfo user;
        CrossStarUserRank userPower;
        Set<Long> userIds = Sets.newHashSet();
        for (RankUnit unit : units) {
            userIds.add(unit.getId());
        }
        ArrayListMultimap<Long, CrossStarUserRank> map = ArrayListMultimap.create();;
        if (!userIds.isEmpty()) {
            map = StarRankDBToolManager.instance.findCrossStarUserPowerByType(userIds, getRankInfoType(type));
        }
        for (RankUnit unit : units) {
            user = AccountService.instance.getUserInfo(unit.getId());
            if (user == null) {
                break;
            }
            if (type == RankInfoType.UserPower) {
                SimpleDateFormat formatter= new SimpleDateFormat("yyyy-MM-dd 'at' HH:mm:ss z");
                String date = formatter.format(Time.nowLong());
                LoggerService.debug("refreshStarUserRankLog UserPower time:"+date+" user_id:"+user.getId()+" score:"+unit.getScore());
            }
            List<CrossStarUserRank> crossStarUserRanks = map.get(unit.getId());
            if (crossStarUserRanks != null && !crossStarUserRanks.isEmpty()) {
                userPower = crossStarUserRanks.get(0);
                createUserRank(user, userPower, unit.getScore(), getRankInfoType(type));
                StarRankDBToolManager.instance.update(userPower);
                map.remove(unit.getId(), userPower);
            } else {
                userPower = new CrossStarUserRank();
                createUserRank(user, userPower, unit.getScore(), getRankInfoType(type));
//                LoggerService.error("userId :{} type :{} getRankInfoType(type):{}",user.getId(),type.id(),getRankInfoType(type));
                StarRankDBToolManager.instance.create(userPower);
            }
        }
        for (CrossStarUserRank rank : map.values()) {
            StarRankDBToolManager.instance.delete(rank);
        }
    }

    private void refreshStarAlli(int num, RankInfoType type) {
        switch (type) {
            case AlliancePopularity: {
                // 跨年后清掉过期数据
                long now = Time.nowLong();
                if (Time.isSameDay(now, Time.startOfYear(now))) {
                    JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();
                    RankingManager.instance.loadAlliancePopularity(dbTool);
                }
                break;
            }
        }
        Ranking ranking = RankingManager.instance.get(type);
        List<RankUnit> units = ranking.topN(num);
        Set<Long> allianceIds = Sets.newHashSet();
        for (RankUnit unit : units) {
            allianceIds.add(unit.getId());
        }
        WorldAlliance alliance;
        CrossStarAlliRank alliPower;
        ArrayListMultimap<Long, CrossStarAlliRank> map = ArrayListMultimap.create();;
        if (!allianceIds.isEmpty()) {
            map = StarRankDBToolManager.instance.findCrossStarAlliPowerByType(allianceIds, getRankInfoType(type));
        }
        for (RankUnit unit : units) {
            alliance = WorldAllianceManager.getInstance().getAllianceRead(unit.getId());
            if (alliance == null) {
                break;
            }
            UserInfo user = AccountService.instance.getUserInfo(alliance.getChiefId());
            if (user == null) {
                break;
            }
            List<CrossStarAlliRank> crossStarAlliRanks = map.get(unit.getId());
            if (crossStarAlliRanks != null && !crossStarAlliRanks.isEmpty()) {
                alliPower = crossStarAlliRanks.get(0);
                createAlliRank(alliance, alliPower, unit.getScore(),getRankInfoType(type));
                StarRankDBToolManager.instance.update(alliPower);
                map.remove(unit.getId(), alliPower);
            } else {
                alliPower = new CrossStarAlliRank();
                createAlliRank(alliance, alliPower, unit.getScore(),getRankInfoType(type));
                StarRankDBToolManager.instance.create(alliPower);
            }
        }
        for (CrossStarAlliRank rank : map.values()) {
            StarRankDBToolManager.instance.delete(rank);
        }
    }

    private void createUserRank(UserInfo user, CrossStarUserRank userPower, long score, int type) {
        UserIcon userIcon = UserIconService.instance.findUserIcon(user.getId());
        int iconBox = userIcon.getIconBox();
        List<CityBuff> buffs = CityBuffService.instance.findByOwnerId(CityBuff.class, user.getId());
        for (CityBuff buff : buffs) {
            if (GlobalType.isIconBoxSkin(buff.getGid()) && buff.isTakeEffect() && buff.isDefaultSkin()) {
                iconBox = buff.getGid();
            }
        }
        userPower.setUserId(user.getId());
        userPower.setUserName(user.getName());
        userPower.setIcon(userIcon.getSystemIcon());
        userPower.setCustomIcon(userIcon.getCustomIcon());
        userPower.setIconBox(iconBox);
        userPower.setServerId(ConstantConfig.server_id);
        int starId = ExpeditionStarManager.getStarId(ConstantConfig.server_id);
        userPower.setStarId(starId);
        userPower.setScore(Math.max(0, score));
        if (type == RankInfoType.StarUserMajorCityLevel.id()) {
            userPower.setScore2(userBuildingPowerMap.getOrDefault(user.getId(), 0));
        } else if (type == RankInfoType.StarUserLevel.id()) {
            userPower.setScore2(userXpMap.getOrDefault(user.getId(), 0));
        }
        userPower.setRankType(type);
        userPower.setUserPower(buildingPowerMap.get(user.getId()) == null ? 0 : buildingPowerMap.get(user.getId()));
        if (user.hasAlliance()) {
            userPower.setAlliId(user.getAllianceId());
            WorldAlliance alliance = WorldAllianceManager.getInstance().getAllianceRead(user.getAllianceId());
            userPower.setAlliName(alliance.getName());
            userPower.setAlliShortName(alliance.getShortName());
        }
    }

    private static String nonNull(String value) {
        return value == null ? "" : value;
    }

    private void createAlliRank(WorldAlliance alliance, CrossStarAlliRank alliPower, long score, int type) {
        alliPower.setAlliId(alliance.getId());
        alliPower.setAlliName(nonNull(alliance.getName()));
        alliPower.setAlliShortName(nonNull(alliance.getShortName()));
        alliPower.setFlag(nonNull(alliance.getAllianceCustomFlagStr()));
        if (type == RankInfoType.StarAlliancePower.id()) {
            //LoggerService.debug("createAlliRankLog:type"+type+",power:"+alliance.getPower());
            alliPower.setScore(alliance.getPower());
        } 
        else {
            //LoggerService.debug("createAlliRankLog:type"+type+",score:"+score);
            alliPower.setScore(score);
        }
        alliPower.setServerId(ConstantConfig.server_id);
        int starId = ExpeditionStarManager.getStarId(alliPower.getServerId());
        alliPower.setStarId(starId);
        UserInfo user = AccountService.instance.getUserInfo(alliance.getChiefId());
        alliPower.setChiefName(nonNull(user.getName()));
        alliPower.setRankType(type);
        alliPower.setHonorBuildingGid(alliance.getAllianceHonorBuildingGid());
        alliPower.setHonorBuildingExpireTime(alliance.getAllianceHonorBuildingExpireTime());
        alliPower.setFlagIconBox(nonNull(alliance.getFlagBuffIcon()));
    }
    
    private int getRankInfoType(RankInfoType type){
        int infoType = 0;
        switch (type) {
        case UserPower:
            infoType = RankInfoType.StarUserPower.id();
            break;
        case UserKillEnemy:
            infoType = RankInfoType.StarUserKillEnemy.id();
            break;
        case UserLevel:
            infoType = RankInfoType.StarUserLevel.id();
            break;
        case UserMajorCityLevel:
            infoType = RankInfoType.StarUserMajorCityLevel.id();
            break;
        case AlliancePower:
            infoType = RankInfoType.StarAlliancePower.id();
            break;
        case AllianceKillEnemy:
            infoType = RankInfoType.StarAllianceKillEnemy.id();
            break;
        case UserDecorate:
            infoType = RankInfoType.StarUserDecorate.id();
            break;
        case UserPopularity:
            infoType = RankInfoType.StarUserPopularity.id();
            break;
        case AlliancePopularity:
            infoType = RankInfoType.StarAlliancePopularity.id();
            break;
        default:
            break;
        }
        return infoType;
    }

}
