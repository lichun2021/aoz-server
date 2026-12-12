package com.camelgames.doomsdayserver.world;

import com.camelgames.doomsdayserver.GameEnums.RankInfoType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.AllianceDailyBossProgress;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.AllianceMember;
import com.camelgames.doomsdayserver.bean.AlliancePopularity;
import com.camelgames.doomsdayserver.bean.Building;
import com.camelgames.doomsdayserver.bean.UserBattleStatistic;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserPopularityNew;
import com.camelgames.doomsdayserver.bean.UserPowerStatistic;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.DecorateConfManager;
import com.camelgames.doomsdayserver.configs.DecorateDockConf;
import com.camelgames.doomsdayserver.configs.DecorateLevelupConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.XpManager;
import com.camelgames.doomsdayserver.cross.StarRankDBToolManager;
import com.camelgames.doomsdayserver.cross.bean.CrossStarAlliRank;
import com.camelgames.doomsdayserver.cross.bean.CrossStarUserRank;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionStarManager;
import com.camelgames.doomsdayserver.schedule.RefRankFirstOneEvent;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.AllianceDailyBossService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.DecorateService;
import com.camelgames.doomsdayserver.service.FighterService;
import com.camelgames.doomsdayserver.service.HeroService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.TitanService;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.service.activity.common.OpenPowerImproveActivityManager;
import com.camelgames.doomsdayserver.service.rank.AllianceBossRankingManager;
import com.camelgames.doomsdayserver.service.rank.RankUnit;
import com.camelgames.doomsdayserver.service.rank.Ranking;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.springframework.jdbc.core.RowCallbackHandler;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.atomic.AtomicBoolean;

public class RankingManager {

    public static RankingManager instance = new RankingManager();

    private static final AtomicBoolean rankStarted = new AtomicBoolean(false);

    private final Map<RankInfoType, Ranking> rankMaps = Maps.newHashMap();

    private final Map<RankInfoType, List<RankUnit>> rankMapsFirstOne = Maps.newHashMap();

    private final AllianceBossRankingManager allianceBossRank = new AllianceBossRankingManager();

    private RankingManager() {

    }

    @SuppressWarnings("rawtypes")
    public void onBootstrap() {
        long start = Time.nowLong();
        JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();

//        String alliancePowerSql = "select a.id as k, sum(c.troop+c.building+c.academy_tech+c.defence+c.equip+c.pure) as v from " + AllianceInfo.EntryTableName + " a left join "
//                + UserInfo.EntryTableName + " b on a.id=b.alliance_id left join " + UserPowerStatistic.EntryTableName + " c on b.id=c.user_id group by a.id";
        String alliancePowerSql =
                "select u.alliance_id as k, sum(s.troop+s.building+s.academy_tech+s.defence+s.equip+s.pure+s.zombie_gene+s.hero+s.badge+s.decorate) as v from " + UserInfo.EntryTableName + " u," +
                        " user_power_stat s where u.id=s.user_id and u.alliance_id>0 group by u.alliance_id";

//        String allianceKillEnemySql = "select a.id as k, sum(c.kill_count) as v from " + AllianceInfo.EntryTableName + " a left join " + UserInfo.EntryTableName
//                + " b on a.id=b.alliance_id left join " + UserBattleStatistic.EntryTableName + " c on b.id=c.user_id group by a.id";
        String allianceKillEnemySql = "select u.alliance_id as k, sum(s.kill_count) as v from " + UserInfo.EntryTableName + " u, user_battle_stat s where u.id=s.user_id and u.alliance_id>0 group by u.alliance_id";

        String userKillEnemySql = "select user_id  as k, kill_count as v from " + UserBattleStatistic.EntryTableName + " order by kill_count;";
        String userPowerSql =
                "select a.user_id as k, a.troop+a.building+a.academy_tech+a.defence+a.equip+a.pure + a.hero+a.zombie_gene+a.badge+a.decorate + a.pet + a.fighter as v from " + UserPowerStatistic.EntryTableName + " a";
        String userHeroPowerSql = "select a.user_id as k, a.hero as v from " + UserPowerStatistic.EntryTableName + " a";
        int year = Time.year(Time.nowLong());
        Map<RankInfoType, String> sqlMap = Maps.newLinkedHashMap();
        // UserPower放在第一个为了后面的排序用power值
        sqlMap.put(RankInfoType.UserPower, userPowerSql);
        sqlMap.put(RankInfoType.AlliancePower, alliancePowerSql);
        sqlMap.put(RankInfoType.AllianceKillEnemy, allianceKillEnemySql);
        sqlMap.put(RankInfoType.UserKillEnemy, userKillEnemySql);
        sqlMap.put(RankInfoType.HeroPower, userHeroPowerSql);
//        sqlMap.put(RankInfoType.AlliancePopularity, alliancePopularitySql);
        for (Entry<RankInfoType, String> entry : sqlMap.entrySet()) {
            start = Time.nowLong();
            List<Map> resultMap = dbTool.getList(entry.getValue(), new Object[] {});
            Ranking ranking = new Ranking(entry.getKey());
            for (Map row : resultMap) {
                if (row.get("v") == null) {
                    continue;
                }
                long k = ((Number) row.get("k")).longValue();
                long v = ((Number) row.get("v")).longValue();
                if (ranking.getRankType() == RankInfoType.UserKillEnemy
                        || ranking.getRankType() == RankInfoType.HeroPower) {
                    ranking.recordRanking(k, v, this.rankMaps.get(RankInfoType.UserPower).getScore(k));
                } else {
                    ranking.recordRanking(k, v);
                }
            }
            this.rankMaps.put(ranking.getRankType(), ranking);

            LoggerService.debug("loading {} rank completed, used {} ms", ranking.getRankType().name(), Time.nowLong() - start);
        }

        start = Time.nowLong();
        loadUserPopularity(dbTool);
        LoggerService.debug("loading {} rank completed, used {} ms", RankInfoType.UserPopularity.name(), Time.nowLong() - start);

        start = Time.nowLong();
        loadAlliancePopularity(dbTool);
        LoggerService.debug("loading {} rank completed, used {} ms", RankInfoType.AlliancePopularity.name(), Time.nowLong() - start);

        start = Time.nowLong();
        this.loadMajorCityLevel(dbTool);
        LoggerService.debug("loading {} rank completed, used {} ms", "majorCityLevel", Time.nowLong() - start);

        start = Time.nowLong();
        this.loadUserLevel(dbTool);
        LoggerService.debug("loading {} rank completed, used {} ms", "userLevel", Time.nowLong() - start);
//        this.loadUserHeroPower(dbTool);
        start = Time.nowLong();
        this.loadAllianceTerritory(dbTool);
        LoggerService.debug("loading {} rank completed, used {} ms", "allianceTerritory", Time.nowLong() - start);

        start = Time.nowLong();
        this.loadAllianceSuperResource(dbTool);
        LoggerService.debug("loading {} rank completed, used {} ms", "allianceSuperResource", Time.nowLong() - start);

        start = Time.nowLong();
        this.loadAllianceBuffBuilding(dbTool);
        LoggerService.debug("loading {} rank completed, used {} ms", "allianceBuffBuilding", Time.nowLong() - start);

        start = Time.nowLong();
        this.loadUserMilitary(dbTool);
        LoggerService.debug("loading {} rank completed, used {} ms", "userMilitary", Time.nowLong() - start);

        allianceBossRank.loadCurrentGlobalRank();

        start = Time.nowLong();
        this.loadAllianceDailyBoss(dbTool);
        LoggerService.debug("loading {} rank completed, used {} ms", "allianceDailyBoss", Time.nowLong() - start);

        start = Time.nowLong();
        OpenPowerImproveActivityManager.instance.loadOpenPowerImprove(dbTool);
        LoggerService.debug("loading {} rank completed, used {} ms", "openPowerImprove", Time.nowLong() - start);
        
        start = Time.nowLong();
        loadUserDecorate(dbTool);
        LoggerService.debug("loading {} rank completed, used {} ms", "decorate", Time.nowLong() - start);
        
        start = Time.nowLong();
        loadTitanPower(dbTool);
        LoggerService.debug("loading {} rank completed, used {} ms", "titanPower", Time.nowLong() - start);

        start = Time.nowLong();
        loadFighterPower(dbTool);
        LoggerService.debug("loading {} rank completed, used {} ms","fighter", Time.nowLong() - start);

//        start = Time.nowLong();
//        loadHeroSkinPower(dbTool);
//        LoggerService.debug("loading {} rank completed, used {} ms","fighter", Time.nowLong() - start);
        
        rankStarted.set(true);
        for(RankInfoType type:getRankEnumForFirstOne()) {
            RefRankFirstOneEvent.submitEvent(type);
        }
    }

    public void loadUserPopularity(JdbcDBTool dbTool) {
        int year = Time.year(Time.nowLong());
        // 个人年度声望
        String userPopularitySql = "SELECT a.user_id AS k, a.mth1 + a.mth2 + a.mth3 + a.mth4 + a.mth5 + a.mth6 + a.mth7 + a.mth8 + a.mth9 + a.mth10 + a.mth11 + a.mth12 AS v" +
                " FROM " + UserPopularityNew.EntryTableName + " a" +
                " WHERE year_id = " + year + " HAVING v > 0";
        List<Map> resultMap = dbTool.getList(userPopularitySql, new Object[] {});
        Ranking ranking = new Ranking(RankInfoType.UserPopularity);
        for (Map row : resultMap) {
            if (row.get("v") == null) {
                continue;
            }
            long k = ((Number) row.get("k")).longValue();
            long v = ((Number) row.get("v")).longValue();
            ranking.recordRanking(k, v);
        }
        this.rankMaps.put(ranking.getRankType(), ranking);
    }

    // 联盟年度声望比较特殊，需要从两个表中取数据
    public void loadAlliancePopularity(JdbcDBTool dbTool) {
        int year = Time.year(Time.nowLong());
        String alliancePopularitySql1 = "SELECT m.alliance_id AS k, SUM(p.mth1 + p.mth2 + p.mth3 + p.mth4 + p.mth5 + p.mth6 + p.mth7 + p.mth8 + p.mth9 + p.mth10 + p.mth11 + p.mth12) AS v" +
                " FROM " + AllianceMember.EntryTableName + " m LEFT JOIN " + UserPopularityNew.EntryTableName + " p ON m.user_id = p.user_id" +
                " WHERE p.year_id = " + year +
                " GROUP BY m.alliance_id";
        String alliancePopularitySql2 = "SELECT p.alliance_id AS k, p.mth1 + p.mth2 + p.mth3 + p.mth4 + p.mth5 + p.mth6 + p.mth7 + p.mth8 + p.mth9 + p.mth10 + p.mth11 + p.mth12 AS v" +
                " FROM " + AlliancePopularity.EntryTableName + " p" +
                " WHERE p.year_id = " + year;
        List<Map> resultMap = dbTool.getList(alliancePopularitySql1, new Object[] {});
        Map<Long, Long> pops = Maps.newHashMap();
        for (Map row : resultMap) {
            if (row.get("v") == null) {
                continue;
            }
            long k = ((Number) row.get("k")).longValue();
            long v = ((Number) row.get("v")).longValue();
            pops.put(k, pops.getOrDefault(k, 0l) + v);
        }
        resultMap = dbTool.getList(alliancePopularitySql2, new Object[] {});
        for (Map row : resultMap) {
            if (row.get("v") == null) {
                continue;
            }
            long k = ((Number) row.get("k")).longValue();
            long v = ((Number) row.get("v")).longValue();
            pops.put(k, pops.getOrDefault(k, 0l) + v);
        }
        Ranking ranking = new Ranking(RankInfoType.AlliancePopularity);
        for (Entry<Long, Long> entry : pops.entrySet()) {
            long allianceId = entry.getKey();
            long score = entry.getValue();
            if (score <= 0) {
                continue;
            }
            ranking.recordRanking(allianceId, score);
        }
        this.rankMaps.put(ranking.getRankType(), ranking);
    }

    private void loadUserDecorate(JdbcDBTool dbTool) {
        Ranking ranking = new Ranking(RankInfoType.UserDecorate);
        this.rankMaps.put(ranking.getRankType(), ranking);
        Map<Long, Integer> userLuxury = new HashMap<>();
        dbTool.getJdbcTemplate().query("select user_id, gid, max(level) as lv from decorate_building group by user_id, gid", new RowCallbackHandler() {
            @Override
            public void processRow(ResultSet rs) throws SQLException {
                long userId = rs.getLong("user_id");
                int gid = rs.getInt("gid");
                int level = rs.getInt("lv");
                DecorateLevelupConf lvConf = DecorateConfManager.getDecorateLevelupConf(gid, level);
                if (lvConf != null) {
                    userLuxury.put(userId, userLuxury.getOrDefault(userId, 0) + lvConf.getLuxury());
                }
            }
        });
        dbTool.getJdbcTemplate().query("select user_id, gid, level from decorate_dock;", new RowCallbackHandler() {
            @Override
            public void processRow(ResultSet rs) throws SQLException {
                long userId = rs.getLong("user_id");
                int gid = rs.getInt("gid");
                int level = rs.getInt("level");
                DecorateDockConf conf = DecorateConfManager.getDecorateDockConf(gid, level);
                if (conf != null) {
                    userLuxury.put(userId, userLuxury.getOrDefault(userId, 0) + conf.getLuxury());
                }
            }
        });

        for (Entry<Long, Integer> entry : userLuxury.entrySet()) {
            long userId = entry.getKey();
            int luxury = entry.getValue();
            if (luxury > 0) {
                long power = RankingManager.instance.get(RankInfoType.UserPower).getScore(userId);
                ranking.recordRanking(userId, luxury, power);
            }
        }
    }
    
    private void loadAllianceDailyBoss(JdbcDBTool dbTool) {
        List<AllianceDailyBossProgress> progressList = dbTool.queryList(
                "select * from " + AllianceDailyBossProgress.EntryTableName + " where current_index <> ? or current_kill_count <> ? or hp_percent <> 1",
                AllianceDailyBossProgress.class, new Object[] { 1, 0 });
        Ranking ranking = new Ranking(RankInfoType.AllianceDailyBoss);
        for (AllianceDailyBossProgress progress : progressList) {
            ranking.recordRanking(progress.getAllianceId(), progress.computeRankScore());
        }
        this.rankMaps.put(ranking.getRankType(), ranking);
    }

    private void loadMajorCityLevel(JdbcDBTool dbTool) {
        Ranking userLevel = new Ranking(RankInfoType.UserMajorCityLevel);

        Map<Long, Integer> majorCityLevelMap = Maps.newHashMap();
        List<Map> resultMap = dbTool.getList("select user_id as k, level as v from " + Building.EntryTableName + " where gid=" + GlobalType.cityMajorCity.id(), new Object[] {});
        for (Map row : resultMap) {
            if (row.get("k") == null || row.get("v") == null) {
                continue;
            }
            long k = ((Number) row.get("k")).longValue();
            int v = ((Number) row.get("v")).intValue();
            majorCityLevelMap.put(k, v);
        }

        Map<Long, Integer> buildingPowerMap = Maps.newHashMap();
        resultMap = dbTool.getList("select user_id as k, building as v from " + UserPowerStatistic.EntryTableName, new Object[] {});
        for (Map row : resultMap) {
            if (row.get("k") == null || row.get("v") == null) {
                continue;
            }
            long k = ((Number) row.get("k")).longValue();
            int v = ((Number) row.get("v")).intValue();
            buildingPowerMap.put(k, v);
        }

        for (long userId : majorCityLevelMap.keySet()) {
            int v1 = majorCityLevelMap.get(userId);
            int v2 = buildingPowerMap.containsKey(userId) ? buildingPowerMap.get(userId) : 0;
            long v3 = this.rankMaps.get(RankInfoType.UserPower).getScore(userId);
            userLevel.recordRanking(userId, v1, v2, v3);
        }
        this.rankMaps.put(userLevel.getRankType(), userLevel);
    }

    private void loadUserLevel(JdbcDBTool dbTool) {
        Ranking userLevel = new Ranking(RankInfoType.UserLevel);
        List<Map> resultMap = dbTool.getList("select id as k, level as v, xp as v2 from " + UserInfo.EntryTableName, new Object[] {});
        for (Map row : resultMap) {
            if (row.get("k") == null || row.get("v") == null) {
                continue;
            }
            long k = ((Number) row.get("k")).longValue();
            int v = ((Number) row.get("v")).intValue();
            int v2 = 0;
            if (row.get("v2") != null) {
                v2 = ((Number) row.get("v2")).intValue();
            }
            long v3 = this.rankMaps.get(RankInfoType.UserPower).getScore(k);
            userLevel.recordRanking(k, v, v2, v3);
        }
        this.rankMaps.put(userLevel.getRankType(), userLevel);
    }
    
    private void loadTitanPower(JdbcDBTool dbTool) {
        Ranking titanPower = new Ranking(RankInfoType.titanPower);
        List<Map> resultMap = dbTool.getList("select a.user_id as k, a.pet as t, a.troop+a.building+a.academy_tech+a.defence+a.equip+a.pure + a.hero+a.zombie_gene+a.badge+a.decorate + a.pet as v from " + UserPowerStatistic.EntryTableName + " a" , new Object[] {});
        for (Map row : resultMap) {
            if (row.get("k") == null || row.get("v") == null || row.get("t") == null) {
                continue;
            }
            long k = ((Number) row.get("k")).longValue();
            int v = ((Number) row.get("t")).intValue();
            int v2 = ((Number) row.get("v")).intValue();

            titanPower.recordRanking(k, v, v2);
        }
        this.rankMaps.put(titanPower.getRankType(), titanPower);
    }
    
    private void loadUserHeroPower(JdbcDBTool dbTool) {
        Ranking userHeroPower = new Ranking(RankInfoType.HeroPower);
        List<Map> resultMap = dbTool.getList("select id as k from " + UserInfo.EntryTableName, new Object[] {});
        for (Map row : resultMap) {
            if (row.get("k") == null) {
                continue;
            }
            long k = ((Number) row.get("k")).longValue();
            UserInfo userInfo = AccountService.instance.getUserInfo(k);
            if(userInfo != null){
                int power = HeroService.instance.getHeroPower(userInfo);
                userHeroPower.recordRanking(k, power, 0);
            }
          
            
        }
        this.rankMaps.put(userHeroPower.getRankType(), userHeroPower);
    }
    
    private void loadAllianceTerritory(JdbcDBTool dbTool) {
        Ranking allianceTerritory = new Ranking(RankInfoType.AllianceTerritory);
        List<Map> resultMap = dbTool.getList("select id from  " + AllianceInfo.EntryTableName, new Object[] {});
        for (Map row : resultMap) {
            if (row.get("id") == null)
                continue;
            long allianceId = ((Number) row.get("id")).longValue();
            int num = TerritoryManager.instance.getAllianceTerritories(allianceId, false).length;

            allianceTerritory.recordRanking(allianceId, num);
        }
        this.rankMaps.put(allianceTerritory.getRankType(), allianceTerritory);
    }
    
    private void loadAllianceSuperResource(JdbcDBTool dbTool) {
        Ranking allianceSuperResource = new Ranking(RankInfoType.AllianceSuperResource);
        List<Map> resultMap = dbTool.getList("select id from  " + AllianceInfo.EntryTableName, new Object[] {});
        for (Map row : resultMap) {
            if (row.get("id") == null)
                continue;
            long allianceId = ((Number) row.get("id")).longValue();
            int num =TerritoryManager.instance.getAllSuperResourceNodeInAllianceTerritory(allianceId).size();

            allianceSuperResource.recordRanking(allianceId, num);
        }
        this.rankMaps.put(allianceSuperResource.getRankType(), allianceSuperResource);
    }
    
    private void loadAllianceBuffBuilding(JdbcDBTool dbTool) {
        Ranking allianceBuffBuilding = new Ranking(RankInfoType.AllianceBuffBuilding);
        List<Map> resultMap = dbTool.getList("select id from  " + AllianceInfo.EntryTableName, new Object[] {});
        for (Map row : resultMap) {
            if (row.get("id") == null)
                continue;
            long allianceId = ((Number) row.get("id")).longValue();
            int num =TerritoryManager.instance.getAllBuffBuildingInAllianceTerritory(allianceId).size();

            allianceBuffBuilding.recordRanking(allianceId, num);
        }
        this.rankMaps.put(allianceBuffBuilding.getRankType(), allianceBuffBuilding);
    }

    private void loadFighterPower(JdbcDBTool dbTool) {
        Ranking fighter = new Ranking(RankInfoType.fighterPower);
        List<Map> resultMap = dbTool.getList("select a.user_id as k, a.fighter as v from " + UserPowerStatistic.EntryTableName + " a" , new Object[] {});
        for (Map row : resultMap) {
            if (row.get("k") == null || row.get("v") == null) {
                continue;
            }
            int id = ((Number) row.get("k")).intValue();
            int power = ((Number) row.get("v")).intValue();

            fighter.recordRanking(id, power);
        }
        this.rankMaps.put(fighter.getRankType(), fighter);
    }

//    private void loadHeroSkinPower(JdbcDBTool dbTool) {
//        Ranking heroSkin = new Ranking(RankInfoType.heroSkin);
//        List<Map> resultMap = dbTool.getList("select a.user_id as k, a.hero_skin as v from " + UserPowerStatistic.EntryTableName + " a" , new Object[] {});
//        for (Map row : resultMap) {
//            if (row.get("k") == null || row.get("v") == null) {
//                continue;
//            }
//            int id = ((Number) row.get("k")).intValue();
//            int power = ((Number) row.get("v")).intValue();
//
//            heroSkin.recordRanking(id, power);
//        }
//        this.rankMaps.put(heroSkin.getRankType(), heroSkin);
//    }

    public void recordRanking(RankInfoType rankType, long id) {
        if (!rankStarted.get())
            return;

        long s1 = -1;
        long s2 = id;
        long s3 = -1;

        if (RankInfoType.isUserRank(rankType)) {
            WorldUser worldUser = WorldUserManager.getInstance().getUserRead(id);
            if (worldUser != null && worldUser.isLocalUser()) {
                switch (rankType) {
                case UserKillEnemy:
                    s1 = worldUser.getKillCount();
                    s2 = worldUser.getPower();
                    break;
                case UserMajorCityLevel:
                    s1 = CityService.instance.getCityLevel(id);
                    s2 = worldUser.getBuildingPower();
                    s3 = worldUser.getPower();
                    break;
                case UserPower:
                    s1 = worldUser.getPower();
                    break;
                case UserLevel:
                    s1 = worldUser.getLevel();
                    s2 = worldUser.getXp();
                    s3 = worldUser.getPower();
                    break;
                case UserMilitary:
                    UserInfo userInfo = AccountService.instance.getUserInfo(id);
                    s1 = ViewService.instance.calcMilitartXp(userInfo.getMilitaryLevel(), userInfo.getMilitaryXp());
                    s2 = worldUser.getPower();
                    break;
                case HeroPower:
                    UserInfo user = AccountService.instance.getUserInfo(id);
                    s1 = HeroService.instance.getHeroPower(user);
                    s2 = worldUser.getPower();
                    break;
                case UserDecorate:
                    s1 = DecorateService.instance.getDecorateLuxury(id);
                    s2 = worldUser.getPower();
                    break;
                case titanPower:
                    s1 = TitanService.instance.getAllTitanPower(id);
                    s2 = worldUser.getPower();
                    break;
                case UserPopularity:
                    s1 = worldUser.getAnnualPopularity(0);
                	s2 = worldUser.getPower();
                	break;
                case fighterPower:
                    s1 = FighterService.instance.getAllFighterPower(id);
                    s1 += FighterService.instance.getAllFighterSkinPower(id);
                    s2 = worldUser.getPower();
                    break;
//                case heroSkin:
//                    s1 = HeroService.instance.getHeroSkinPower(id);
//                    s2 = worldUser.getPower();
//                    break;
                default:
                    break;
                }
            }
        }
        if (RankInfoType.isAllianceRank(rankType)) {
            WorldAlliance worldAlli = WorldAllianceManager.getInstance().getAllianceRead(id);
            if (worldAlli != null && worldAlli.isLocalAlliance()) {
                switch (rankType) {
                case AllianceKillEnemy:
                    s1 = worldAlli.getKillCount();
                    break;
                case AlliancePower:
                    s1 = worldAlli.getPower();
                    break;
                case AllianceTerritory:
                    s1 = TerritoryManager.instance.getAllianceTerritories(id, false).length;
                    break;
                case AllianceSuperResource:
                    s1 = TerritoryManager.instance.getAllSuperResourceNodeInAllianceTerritory(id).size();
                    break;
                case AllianceBuffBuilding:
                    s1 = TerritoryManager.instance.getAllBuffBuildingInAllianceTerritory(id).size();
                    break;
                case AllianceDailyBoss:
                    s1 = AllianceDailyBossService.instance.getAllianceDailyBossProgress(id).computeRankScore();
                    if (s1 == 0) {
                        return;
                    }
                    break;
                case AlliancePopularity:
                    s1 = worldAlli.getAnnualPopularity();
                	break;
                default:
                    break;
                }
            }
        }

        if (s1 != -1) {
            rankMaps.get(rankType).recordRanking(id, s1, s2, s3);
            s3 = -1;
            RefRankFirstOneEvent.submitEvent(rankType);
        }
    }

    public Ranking get(RankInfoType rankType) {
        return this.rankMaps.get(rankType);
    }

    public void removeUserRanks(long userId) {
        for (RankInfoType rankType : RankInfoType.values()) {
            if (RankInfoType.isUserRank(rankType)) {
                Ranking ranking = this.get(rankType);
                if (ranking != null) {
                    ranking.remove(userId);
                }
            }
        }
    }

    public void removeAllianceRanks(long allianceId) {
        for (RankInfoType rankType : RankInfoType.values()) {
            if (RankInfoType.isAllianceRank(rankType))
                RankingManager.instance.get(rankType).remove(allianceId);
        }
    }

    public void refreshAllAllianceRanks(long allianceId) {
        for (RankInfoType rankType : RankInfoType.values()) {
            if (RankInfoType.isAllianceRank(rankType))
                RankingManager.instance.recordRanking(rankType, allianceId);
        }
    }

    public void recordAlianceBossRanking(RankInfoType type, long id, int score, long finishTime) {
        allianceBossRank.recordRanking(type, id, score, finishTime);
    }

    public List<RankUnit> getAllianceBossTop10(RankInfoType type, long globalStateId) {
        return allianceBossRank.top10(type, globalStateId);
    }

    public List<RankUnit> getAllianceBossTopByCount(RankInfoType type, long globalStateId, int count) {
        return allianceBossRank.topCount(type, globalStateId, count);
    }

    public List<Long> getAllianceBossOldId(long oldId) {
        return allianceBossRank.getOlderIds(oldId);
    }

    public long getAllianceBossRankScore(RankInfoType type, long globalStateId, long id) {
        return allianceBossRank.getRankScore(type, globalStateId, id);
    }

    public RankUnit getAllianceBossRankUnit(RankInfoType type, long globalStateId, long id) {
        return allianceBossRank.getRankUnit(type, globalStateId, id);
    }

    public AllianceBossRankingManager getAllianceBossRankingManager() {
        return allianceBossRank;
    }

    private void loadUserMilitary(JdbcDBTool dbTool) {
        Map<Integer, Integer> levelXp = XpManager.instance.getMilitartLevelXpMap();
        Ranking ranking = new Ranking(RankInfoType.UserMilitary);
        Map<Long, Integer> scores = Maps.newHashMap();
        dbTool.getJdbcTemplate().query("select id, military_level, military_xp from user_info where military_level>0 and military_xp>0;", new RowCallbackHandler() {
            @Override
            public void processRow(ResultSet rs) throws SQLException {
                long userId = rs.getLong("id");
                int level = rs.getInt("military_level");
                int xp = rs.getInt("military_xp");
                int score = levelXp.getOrDefault(level - 1, 0) + xp;
                scores.put(userId, score);
            }
        });
        for (Entry<Long, Integer> entry : scores.entrySet()) {
            long id = entry.getKey();
            int score = entry.getValue();
            ranking.recordRanking(id, score, this.rankMaps.get(RankInfoType.UserPower).getScore(id));
        }
        this.rankMaps.put(ranking.getRankType(), ranking);
    }

    public List<CrossStarUserRank> getStarUserRank(int num,int type) {
        int starId = ExpeditionStarManager.getStarId(ConstantConfig.server_id);
        List<CrossStarUserRank> list;
        if (type == RankInfoType.StarUserPopularity.id()) {
            list = StarRankDBToolManager.instance.findCrossStarUserPower(starId, num, type, 0);
        } else {
            list = StarRankDBToolManager.instance.findCrossStarUserPower(starId, num, type);
        }
        return list;
    }

    public List<CrossStarAlliRank> getStarAlliRank(int num,int type) {
        int starId = ExpeditionStarManager.getStarId(ConstantConfig.server_id);
        List<CrossStarAlliRank> list;
        if (type == RankInfoType.StarAlliancePopularity.id()) {
            list = StarRankDBToolManager.instance.findCrossStarAlliPower(starId, num, type, 0);
        } else {
            list = StarRankDBToolManager.instance.findCrossStarAlliPower(starId, num, type);
        }
        return list;
    }
    
    public void refRankLimit(RankInfoType rankType) {
        long time = Time.nowLong();
        if (rankType == null) {
            for (RankInfoType type : rankMaps.keySet()) {
                rankMapsFirstOne.put(type, rankMaps.get(type).topN(3));
            }
        } else {
            if(rankMaps.containsKey(rankType)) {
                rankMapsFirstOne.put(rankType, rankMaps.get(rankType).topN(3));
            }     
        }
        LoggerService.debug("refRankLimit use time for long:{}", Time.nowLong() - time );
    }

    public List<RankUnit> getRankLimit(RankInfoType rankType) {
        return rankMapsFirstOne.get(rankType);

    }
    
    public List<RankInfoType> getRankEnumForFirstOne() {
        List<RankInfoType> rankTypes = Lists.newArrayList();
        rankTypes.add(RankInfoType.AlliancePower);
        rankTypes.add(RankInfoType.AllianceKillEnemy);
        rankTypes.add(RankInfoType.AllianceTerritory);
        rankTypes.add(RankInfoType.AlliancePeak);
        rankTypes.add(RankInfoType.AllianceSuperResource);
        rankTypes.add(RankInfoType.AllianceBuffBuilding);
        
        rankTypes.add(RankInfoType.UserKillEnemy);
        rankTypes.add(RankInfoType.UserMajorCityLevel);
        rankTypes.add(RankInfoType.UserPower);
        rankTypes.add(RankInfoType.UserLevel);
        rankTypes.add(RankInfoType.UserMilitary);
        rankTypes.add(RankInfoType.HeroPower);
        rankTypes.add(RankInfoType.titanPower);
        rankTypes.add(RankInfoType.fighterPower);
        rankTypes.add(RankInfoType.UserDecorate);
//        rankTypes.add(RankInfoType.heroSkin);
        
        return rankTypes;   
    }
    
    public List<RankInfoType> getStarRankEnumForFirstOne() {
        List<RankInfoType> rankTypes = Lists.newArrayList();
        rankTypes.add(RankInfoType.StarAlliancePower);
        rankTypes.add(RankInfoType.StarAllianceKillEnemy);
        rankTypes.add(RankInfoType.StarUserPower);
        rankTypes.add(RankInfoType.StarUserLevel);
        rankTypes.add(RankInfoType.StarUserKillEnemy);
        rankTypes.add(RankInfoType.StarUserMajorCityLevel);
        rankTypes.add(RankInfoType.StarUserDecorate);
        rankTypes.add(RankInfoType.StarUserPopularity);
        rankTypes.add(RankInfoType.StarAlliancePopularity);
        return rankTypes;   
    }
}
