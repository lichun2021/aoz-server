package com.camelgames.doomsdayserver.service;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameEnums.RankInfoType;
import com.camelgames.doomsdayserver.GameEnums.UserBatchOperationType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.GeoIp;
import com.camelgames.doomsdayserver.ServerEnums.NewBattlePassTaskType;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.ClientError;
import com.camelgames.doomsdayserver.bean.ClientErrorNew;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.SimulatorUserLog;
import com.camelgames.doomsdayserver.bean.UserBindChannel;
import com.camelgames.doomsdayserver.bean.UserFighterSkinAd;
import com.camelgames.doomsdayserver.bean.UserFirstRecord;
import com.camelgames.doomsdayserver.bean.UserIdfa;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserInfoExt;
import com.camelgames.doomsdayserver.bean.UserOpenFunction;
import com.camelgames.doomsdayserver.bean.UserPlatformBind;
import com.camelgames.doomsdayserver.bean.UserResourceDeductRecords;
import com.camelgames.doomsdayserver.bean.UserRetentionInfo;
import com.camelgames.doomsdayserver.bean.UserTitanAd;
import com.camelgames.doomsdayserver.bean.kingdomwar.KingdomInfo;
import com.camelgames.doomsdayserver.buildActivity.BuildActivityService;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.CrossMilitaryRankConf;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.UserLevelConf;
import com.camelgames.doomsdayserver.configs.XpManager;
import com.camelgames.doomsdayserver.crosskingdomwar.CrossKingdomWarService;
import com.camelgames.doomsdayserver.crossmine.CrossMineLocalService;
import com.camelgames.doomsdayserver.legendwar.LegendWarService;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.raid.AllianceRaidService;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.schedule.FinishNoviceProtectEvent;
import com.camelgames.doomsdayserver.schedule.RefreshCrossMineUserBaseEvent;
import com.camelgames.doomsdayserver.schedule.RefreshUserDailyEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.actcollectionfornewuser.AcClActivityService;
import com.camelgames.doomsdayserver.service.actcollectionfornewuser.AcCumuLoginActivityService;
import com.camelgames.doomsdayserver.service.actcollectionfornewuser.ActCollectionService;
import com.camelgames.doomsdayserver.service.activity.ActivityConfManager;
import com.camelgames.doomsdayserver.service.activity.ActivityService;
import com.camelgames.doomsdayserver.service.activity.common.AllianceTreasureActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.cumulativelogin.CumulativeLoginActivityManager;
import com.camelgames.doomsdayserver.service.activity.cycle.CycleGroupRankActManager;
import com.camelgames.doomsdayserver.service.alliance.AllianceMissionService;
import com.camelgames.doomsdayserver.service.alliance.AllianceRequestService;
import com.camelgames.doomsdayserver.service.alliance.AllianceSkillService;
import com.camelgames.doomsdayserver.service.alliance.AllianceTaskService;
import com.camelgames.doomsdayserver.service.battle.NpcService;
import com.camelgames.doomsdayserver.service.blackfriday.BigHitActivityService;
import com.camelgames.doomsdayserver.service.blackfriday.ConnectLineActivityService;
import com.camelgames.doomsdayserver.service.blackfriday.CumuLoginActivityService;
import com.camelgames.doomsdayserver.service.dungeonexplorer.DungeonExplorerService;
import com.camelgames.doomsdayserver.service.items.ItemService;
import com.camelgames.doomsdayserver.service.kingdomwar.KingdomService;
import com.camelgames.doomsdayserver.service.minigame.UserMiniGameService;
import com.camelgames.doomsdayserver.service.safecode.UserSafeCodeService;
import com.camelgames.doomsdayserver.service.skills.SkillService;
import com.camelgames.doomsdayserver.spacewar.SpaceWarService;
import com.camelgames.doomsdayserver.supercarnival.SuperCarnivalHospitalService;
import com.camelgames.doomsdayserver.survivalwar.SurvivalWarService;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.world.BadWordManager;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.RankingManager;
import com.camelgames.doomsdayserver.world.TowerManager;
import com.camelgames.doomsdayserver.world.WorldMapManager;
import com.camelgames.doomsdayserver.world.WorldMessageManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.internalrpc.RPCSSOGetUserInfo;
import com.camelgames.messages.view.ViewBindChannel;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.MD5;
import com.camelgames.tools.ServerUtility;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.lang.StringUtils;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.ResultSetExtractor;

import java.io.IOException;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;

public class AccountService {
    public static AccountService instance;
    protected GameStorageManager storageManager;
    JdbcDBTool dbTool;

    private Map<Long, Boolean> gsUserIds = new HashMap<Long, Boolean>();
    private Map<Long, Boolean> arabResUserIds = new HashMap<>();
    
    /**
     * 缓存更新时间
     * 
     * key: userId
     * 
     * value: lastSyncTime
     */
    private volatile ConcurrentHashMap<Long, Integer> syncTimeMap = new ConcurrentHashMap<Long, Integer>();

    private Map<Long, Boolean> nppaExcludeUserIds = new HashMap<>();

    private ConcurrentHashMap<Long, Long> nuTokenTimeMap = new ConcurrentHashMap<>();
    private ConcurrentHashMap<Long, String> nuTokenMap = new ConcurrentHashMap<>();
    private ConcurrentHashMap<Long, Map<String, Integer>> expireTokenMap = new ConcurrentHashMap<>();
    private final static String NU_TOKEN_SECRET = "trvUtKGlLFuBCAklfyYhBCRygcXrvVCy";

    public AccountService() {
        instance = this;
    }

    public void init() throws IOException {
        dbTool = storageManager.getMysqlStorageProvider().getDbTool();
    }

    public UserInfo getUserInfo(long uid) {
        if (uid == UserInfo.NPC_USER) {
            return createNpcUser();
        } else {
            UserInfo user = storageManager.getCross(UserInfo.class, uid);
            if (user != null) {
                user.setFromServerId(GameStorageManager.getInstance().getUserServerId(uid));
            }
            return user;
        }
    }

    private UserInfo createNpcUser() {
        UserInfo user = new UserInfo();
        user.setId(UserInfo.NPC_USER);
        return user;
    }

    public UserInfo createUserInfo(UserInfo uInfo) {
        storageManager.create(uInfo);
        WorldUserManager.getInstance().addLocalUser(uInfo.getId());
        LoggerService.debug("add worlduser localUserIds, user={}", uInfo.getId());
        return uInfo;
    }

    public void createClientError(ClientError ce) {
        this.storageManager.create(ce);
    }

    public void createClientErrorNew(ClientErrorNew ce) {
        this.storageManager.create(ce);
    }

    public void update(UserInfo user) {
        if (user.isNpc()) {
            LoggerService.error("update npcuser", new RuntimeException());
            return;
        }
        storageManager.update(user);
        WorldUserManager.getInstance().refreshUser(user.getId());
    }

    public void updateOnly(UserInfo user) {
        if (user.isNpc()) {
            LoggerService.error("update npcuser", new RuntimeException());
            return;
        }
        storageManager.update(user);
    }

    public UserInfo getUserByName(String name) {
        List<UserInfo> users = dbTool.findBy(UserInfo.class, new String[] { "name" }, new Object[] { name });
        if (users == null || users.size() == 0) {
            return null;
        }

        UserInfo uInfo = users.get(0);
        return getUserInfo(uInfo.getId());
    }

    public void initNewUser(UserInfo userInfo) {
        userInfo.setXp(0);
        for (GlobalType gt : GlobalType.getFoodWoodStoneIronGTMap().keySet()) {
            userInfo.setRes(gt, GlobalConf.instance.getInitResource(gt.id()));
        }
        userInfo.setFreeMojo(GlobalConf.instance.getInitResource(GlobalType.freeMojo.id()));
        userInfo.setMojo(GlobalConf.instance.getInitResource(GlobalType.mojo.id()));
        userInfo.setLastRefreshUpkeepTime(Time.nowInt());
        userInfo.setLevel(UserInfo.DEFAULT_LEVEL);
        userInfo.setStamina(GlobalConf.instance.getInitStamina());
        userInfo.setLastUpdateStaminaTime(Time.nowInt());
        userInfo.setWorldStageReward(1);
        AccountService.instance.createUserInfo(userInfo);
        WorldUserManager.getInstance().createWorldUser(userInfo.getId());
        ItemService.instance.createUser(userInfo);
        MailService.instance.createUser(userInfo);
        UserMarketDataService.getInstance().create(userInfo);
    }

    public UserInfo createUser(long userId, String nickname, GameLanguage language, String channel, String countryCode) {
        UserInfo userInfo = new UserInfo();
        userInfo.setId(userId);
        userInfo.setName(nickname);
        userInfo.setLanguage(language);
        userInfo.setRegisterChannel(channel);
        userInfo.setCountryCode(countryCode);
        initNewUser(userInfo);
        // Official 1.3.885 TLOZHERO: set tutorialIndex=10 before initUserBuilding so CityService skips legacy pos 3/10 slots
        UserInfoExt initExt = AccountExtService.instance.findUserInfoExt(userInfo.getId());
        if (initExt != null && initExt.getTutorialIndex() == 0) {
            initExt.setTutorialIndex(10);
            AccountExtService.instance.update(initExt);
        }
        CityService.instance.initUserBuilding(userInfo);
        ArmyService.instance.createUserArmy(userInfo.getId());
        AcademyTechService.instance.createAcademyTech(userInfo.getId());
        UserTaskService.instance.createUser(userInfo);
        CityBuffService.instance.createUser(userInfo);
        
        ScheduleEventManager.instance.submit(new FinishNoviceProtectEvent(userId, GlobalConf.instance.getNoviceProtectTime()));
        return userInfo;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }
    
    
    @SuppressWarnings("unchecked")
    public void loadAllGSUser() {
        JdbcDBTool dbTool = GameStorageManager.getInstance().getActivityDBTool();
        String sql = "select * from gs_no_limit";
        Map<Long, Boolean> map = (Map<Long, Boolean>) dbTool.getJdbcTemplate().query(sql, new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                Map<Long, Boolean> res = Maps.newHashMap();
                while (rs.next()) {
                    res.put(rs.getLong("user_id"), true);
                }
                return res;
            }
        });
        gsUserIds = map;
        LoggerService.debug("load all gs user success count={}", gsUserIds.size());
    }

    public void loadAllArabResUser() {
        JdbcDBTool dbTool = GameStorageManager.getInstance().getActivityDBTool();
        String sql = "select * from user_arab_view_show";
        Map<Long, Boolean> map = (Map<Long, Boolean>) dbTool.getJdbcTemplate().query(sql, new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                Map<Long, Boolean> res = Maps.newHashMap();
                while (rs.next()) {
                    res.put(rs.getLong("user_id"), true);
                }
                return res;
            }
        });
        arabResUserIds = map;
        LoggerService.debug("load all arab res user success count={}", arabResUserIds.size());
    }

    public void loadAllNppaExcludeUser() {
        JdbcDBTool dbTool = GameStorageManager.getInstance().getActivityDBTool();
        String sql = "select distinct user_id from user_bind_idcard_history;";
        Map<Long, Boolean> map = (Map<Long, Boolean>) dbTool.getJdbcTemplate().query(sql, new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                Map<Long, Boolean> res = Maps.newHashMap();
                while (rs.next()) {
                    res.put(rs.getLong("user_id"), true);
                }
                return res;
            }
        });
        nppaExcludeUserIds = map;
        LoggerService.debug("load all nppa exclued user success count={}", nppaExcludeUserIds.size());
    }

    public void checkGSPackage(UserInfo user) {
        if (!this.gsUserIds.containsKey(user.getId())) {
            WorldUser wu = WorldUserManager.getInstance().getUserRead(user.getId());
            Assertion.isTrue(wu.getCityLevel() < 5, RPCErrorType.ErrorLoginFailed, "normal user %d can not use gs package!", user.getId());
        }
    }

    public void processLogin(UserInfo user, String channel, Long maxMailId) {
        if (StringUtils.isNotEmpty(channel) && !StringUtils.equals(channel, user.getLoginChannel())) {
            user.setLoginChannel(channel);
            this.update(user);
        }
        RefugeeService.instance.processLogin(user);
        WorldMapManager.instance.processLogin(user);
        UserVipService.instance.processLogin(user);
        ValveManager.instance.check2019nCoV(user);
        RequestContext.logMonitor("ValveManager");
        UserTaskService.instance.processLogin(user);
        RequestContext.logMonitor("UserTaskService");
        CityService.instance.processLogin(user);
        RequestContext.logMonitor("CityService");
        TroopService.instance.processLogin(user);
        RequestContext.logMonitor("TroopService");
        ArmyService.instance.processLogin(user);
        RequestContext.logMonitor("ArmyService");
        UserStatisticService.instance.processLogin(user);
        RequestContext.logMonitor("UserStatisticService");
        MailService.instance.syncMail(user.getId(), maxMailId, null);
        UserTechService.instance.processLogin(user);
        EquipService.instance.processLogin(user);
        ItemService.instance.processLogin(user);
        RequestContext.logMonitor("ItemService");
        ChatService.instance.processLogin(user);
        RequestContext.logMonitor("ChatService");
        CityBuffService.instance.processLogin(user);
        RequestContext.logMonitor("CityBuffService");
        TutorialService.instance.processLogin(user);
        RequestContext.logMonitor("TutorialService");
        UserIconService.instance.processLogin(user);
        RequestContext.logMonitor("UserIconService");
        UserLandService.instance.processLogin(user);
        RequestContext.logMonitor("UserLandService");
        AllianceRequestService.instance.processLogin(user);
        RequestContext.logMonitor("AllianceRequestService");
        UserSwitchService.instance.processLogin(user);
        RequestContext.logMonitor("UserSwitchService");
        OnlineRewardService.instance.processLogin(user);
        RequestContext.logMonitor("OnlineRewardService");
        NpcService.instance.processLogin(user);
        RequestContext.logMonitor("NpcService");
        CityService.instance.refreshUserEffects(user, true);
        RequestContext.logMonitor("CityService");
        long loginRecordId = addLoginLog(user);
        // 第一次登陆提示,每日首登
        if (loginRecordId <= 0) {
            CommonResponse.getUpdate(user.getId()).activityBoardOpen = (ActivityConfManager.instance.isActivtyBoardOpen(user, Time.nowInt())
                    || CycleGroupRankActManager.instance.getCycleActivityFlag(user)) ? 1 : 0;
            LoggerService.logUserSnapshot(user.getId());
            RequestContext.logMonitor("UpdateUserAccountResEvent_LogSnapshot");
        }
        UserDailyTaskService.instance.processLogin(user);
        RequestContext.logMonitor("UserDailyTaskService");
        SkillService.instance.processLogin(user);
        RequestContext.logMonitor("SkillService");
        AccountExtService.instance.processLogin(user);
        RequestContext.logMonitor("AccountExtService");
        WorshipService.instance.processLogin(user);
        RequestContext.logMonitor("WorshipService");
        WallService.instance.processLogin(user);
        RequestContext.logMonitor("WallService");
        TowerManager.instance.processLogin(user);
        RequestContext.logMonitor("TowerManager");
        InviteService.instance.processLogin(user);
        RequestContext.logMonitor("InviteService");
        UserReviewPopService.instance.processLogin(user);
        RequestContext.logMonitor("UserReviewPopService");
        UserSeaShopService.instance.processLogin(user);
        RequestContext.logMonitor("UserSeaShopService");
        UserSeaShopService2.instance.processLogin(user);
        RequestContext.logMonitor("UserSeaShopService2");
        UserDonateLogService.instance.processLogin(user);
        RequestContext.logMonitor("UserDonateLogService");
        AlliBattleService.instance.processLogin(user);
        // FeedbackService.instance.processLogin(user);
        DrawService.instance.processLogin(user);
        RequestContext.logMonitor("DrawService");
        AllianceRaidService.instance.processLogin(user);
        GuardianService.instance.processLogin(user);
        OpenFundActivityService.instance.processLogin(user);
        RequestContext.logMonitor("OpenFundActivityService");
        OpenWishActivityService.instance.processLogin(user);
        LoopMojoActivityService.instance.processLogin(user);
        if (user.isNoviceProtect()) {
            if (Time.nowInt() - user.getCreateTime() > GlobalConf.instance.getNoviceProtectTime() / 1000
                    || CityService.instance.getCityLevel(user.getId()) >= GlobalConf.instance.getNoviceProtectCityLevel()) {
                user.setNoviceProtect(false);
                this.update(user);
            }
        }
        pushCode(user);
        AntiBotCaptchaService.instance.processLogin(user);
        RequestContext.logMonitor("AntiBotCaptchaService");
        ActivityService.instance.processLogin(user);
        RequestContext.logMonitor("ActivityService");
        UserPrayerDonateLogService.instance.processLogin(user);
        RequestContext.logMonitor("UserPrayerDonateLogService");

        RandomTaskService.instance.processLogin(user);
        RequestContext.logMonitor("RandomTaskService");
        //        PetService.instance.processLogin(user);
        AllianceTaskService.instance.processLogin(user);
        RequestContext.logMonitor("AllianceTaskService");
        OpenServerActivityService.instance.processLogin(user);
        RequestContext.logMonitor("OpenServerActivityService");
        CrossKingdomWarService.instance.processLogin(user);
        RequestContext.logMonitor("CrossKingdomWarService");
        Npc6ActivityService.instance.processLogin(user);
        RequestContext.logMonitor("Npc6ActivityService");
        RemKillService.instance.processLogin(user);
        RequestContext.logMonitor("RemKillService");
        AllianceMissionService.instance.processLogin(user);
        RequestContext.logMonitor("AllianceMissionService");
        UserMarketDataService.getInstance().processLogin(user);
        RequestContext.logMonitor("UserMarketDataService");
        UserPveChapterService.instance.processLogin(user);
        RequestContext.logMonitor("UserPveChapterService");
        UserBindIDCardService.instance.processLogin(user);
        RequestContext.logMonitor("UserBindIDCardService");
        OpenCustomActivityService.instance.processLogin(user);
        RequestContext.logMonitor("OpenCustomActivityService");
        AllianceSkillService.instance.processLogin(user);
        RequestContext.logMonitor("AllianceSkillService");
        HeroService.instance.processLogin(user);
        RequestContext.logMonitor("HeroService");
        UserMiniGameService.instance.processLogin(user);
        RequestContext.logMonitor("UserMiniGameService");
        AcCumuLoginActivityService.instance.processLogin(user);
        RequestContext.logMonitor("AcCumuLoginActivityService");
        AcClActivityService.instance.processLogin(user);
        RequestContext.logMonitor("AcClActivityService");
        ActCollectionService.instance.processLogin(user);
        RequestContext.logMonitor("ActCollectionService");
        UserStageTaskService.instance.processLogin(user);
        RequestContext.logMonitor("UserStageTaskService");
        long delay = Time.millsToSpecificHour(System.currentTimeMillis(), 0);
        ScheduleEventManager.instance.submit(new RefreshUserDailyEvent(user.getId(), delay));
        OpenPowerActService.instance.processLogin(user);
        RequestContext.logMonitor("OpenPowerActService");
        UserRealmTaskService.instance.processLogin(user);
        RequestContext.logMonitor("UserRealmTaskService");
        
        UserAchieveService.instance.processLogin(user);
        RequestContext.logMonitor("UserAchieveService");
        checkUserOpenFunction(user);
        RequestContext.logMonitor("checkUserOpenFunction");
        FarmService.instance.processLogin(user);
        RequestContext.logMonitor("FarmService");
        OperateLogService.instance.processLogin(user);
        RequestContext.logMonitor("OperateLogService");
        UserFirstPayService.instance.processLogin(user);
        RequestContext.logMonitor("UserFirstPayService");
        UserDiligenceService.instance.processLogin(user);
        RequestContext.logMonitor("UserDiligenceService");
        UserPackageGiftService.instance.processLogin(user);
        RequestContext.logMonitor("UserPackageGiftService");
        ArtifactBossService.instance.processLogin(user);
        RequestContext.logMonitor("ArtifactBossService");
        CastleUpgradeActivityService.instance.processLogin(user);
        RequestContext.logMonitor("CastleUpgradeActivityService");
        UserRealmExciteService.instance.processLogin(user);
        RequestContext.logMonitor("UserRealmExciteService");
        LuckyDrawActivityService.instance.processLogin(user);
        RequestContext.logMonitor("LuckyDrawActivityService");
        FollowCamelService.instance.processLogin(user);
        RequestContext.logMonitor("FollowCamelService");
        ContinuePayService.instance.processLogin(user);
        RequestContext.logMonitor("ContinuePayService");
        Lottery10Service.instance.processLogin(user);
        RequestContext.logMonitor("Lottery10Service");
        UserSurveyQueAnsService.instance.processLogin(user);
        RequestContext.logMonitor("UserSurveyQueAnsService");
        TowerDefenceService.instance.processLogin(user);
        RequestContext.logMonitor("TowerDefenceService");
        ZombiePetService.instance.processLogin(user);
        RequestContext.logMonitor("ZombiePetService");
        OfflineMsgPushManager.processLogin(user);
        RequestContext.logMonitor("OfflineMsgPushManager");
        InCityTDService.instance.processLogin(user);
        RequestContext.logMonitor("InCityTDService");
        CrossMineLocalService.instance.processLogin(user);
        RequestContext.logMonitor("CrossMineLocalService");
        NewBattlePassService.instance.processLogin(user);
        RequestContext.logMonitor("NewBattlePassService");
        //增加连续登录初始化逻辑
        CumulativeLoginActivityManager.instance.processLogin(user, Time.nowInt());
        RequestContext.logMonitor("CumulativeLoginActivityManager");
        //地牢检查未用道具兑换操作
        DungeonExplorerService.instance.processLogin(user);
        RequestContext.logMonitor("DungeonExplorerService");
        UserBindEmailService.instance.processLogin(user);
        RequestContext.logMonitor("UserBindEmailService");
        AllianceTreasureActivityManager.instance.processLogin(user);
        RequestContext.logMonitor("AllianceTreasureActivityManager");
        TitanService.instance.processLogin(user);
        RequestContext.logMonitor("TitanService");
        SuperCarnivalHospitalService.instance.processLogin(user);
        RequestContext.logMonitor("SuperCarnivalHospitalService");
        MatrixService.instance.processLogin(user);
        ArmamentService.instance.processLogin(user);
        RequestContext.logMonitor("ArmamentService");
        OpenPowerImproveActivityService.instance.processLogin(user);
        RequestContext.logMonitor("OpenPowerImproveActivityService");
        WorldUserManager.getInstance().processLogin(user);
        RequestContext.logMonitor("WorldUserManager");
        UserMergeChangeNameService.instance.processLogin(user);
        RequestContext.logMonitor("UserMergeChangeNameService");
        CumuLoginActivityService.instance.processLogin(user);
        RequestContext.logMonitor("CumuLoginActivityService");
        UserSafeCodeService.instance.processLogin(user);
        RequestContext.logMonitor("UserSafeCodeService");
        WorldStageService.instance.processLogin(user);
        RequestContext.logMonitor("WorldStageService");
        BigHitActivityService.instance.processLogin(user);
        RequestContext.logMonitor("BigHitActivityService");
        ConnectLineActivityService.instance.processLogin(user);
        RequestContext.logMonitor("ConnectLineActivityService");
        BuildActivityService.instance.processLogin(user);
        RequestContext.logMonitor("BuildActivityService");
        FourthAnniversaryBpActivityService.instance.processLogin(user);
        RequestContext.logMonitor("FourthAnniversaryBpActivityService");
        CollectHeroActivityService.instance.processLogin(user);
        RequestContext.logMonitor("CollectHeroActivityService");
        SpaceWarService.instance.processLogin(user.getId());
        RequestContext.logMonitor("SpaceWarService");
        PopularityService.instance.processLogin(user);
        MainCityBPActivityService.instance.processLogin(user);
        FighterService.instance.processLogin(user);
        LegendWarService.instance.processLogin(user);
        EmergencyTrainingActivityService.instance.processLogin(user);
        RequestContext.logMonitor("EmergencyTrainingActivityService");
        UraniumWishCardActivityService.instance.processLogin(user);
        RequestContext.logMonitor("UraniumWishCardActivityService");
        SurpriseBoxService.getInstance().processLogin(user);
        RequestContext.logMonitor("SurpriseBoxActivityManager");
        DecorateService.instance.processLogin(user);
        SurvivalWarService.instance.processLogin(user);
        FifthAnniversaryBpActivityService.getInstance().processLogin(user);
        ExpeditionWarPrepareService.instance.processLogin(user);
        SimulatorUserLog log = this.findLog(user.getId());
        if (log != null && log.getConfirmTime() == 0) {
            this.delete(log);
        }
    }

    private void checkUserOpenFunction(UserInfo user) {
        if (user.getOpenFunctionStep() > 0) {
            UserOpenFunction openFunction = this.findUserOpenFunction(user.getId());
            List<Integer> steps = openFunction.getSteps();
            if (steps.size() == 0 || steps.get(steps.size() - 1) < user.getOpenFunctionStep()) {
                for (int i = 1; i <= user.getOpenFunctionStep(); ++i) {
                    openFunction.addStep(i);
                }
            }
            this.update(openFunction, false);
        }
    }

    private void pushCode(final UserInfo user) {
        if (BanService.instance.banSim(user)) {
            WorldMessageManager.instance.send(user.getId(), ViewService.instance.createExecuteMessage());
        }
    }

    private long addLoginLog(UserInfo user) {
        long loginRecordId = -1l;
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
            String dateStr = sdf.format(new Date());
            loginRecordId = (Long) dbTool.getJdbcTemplate().query("select id from login_record where login_date = ? and user_id= ?", new Object[] { dateStr, user.getId() }, new ResultSetExtractor() {
                @Override
                public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                    if (rs.next()) {
                        return rs.getLong("id");
                    }
                    return -1l;
                }

            });
            if (loginRecordId == -1) {
                dbTool.getJdbcTemplate().update("insert into login_record(user_id, first_login_time, city_level, server_id, login_count, login_date) value(?,?,?,?,?,?)",
                        new Object[] { user.getId(), Time.nowLong(), CityService.instance.getCityLevel(user.getId()), ConstantConfig.server_id, 1, dateStr });
            } else {
                dbTool.getJdbcTemplate().update("update login_record set login_count=login_count+1 where id = ?", new Object[] { loginRecordId });
            }
        } catch (Exception e) {
            LoggerService.error("add user " + user.getId() + " login log failed.", e);
        }
        return loginRecordId;
    }

    public int getLoginCount(UserInfo user) {
        int loginCount = 0;
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
            String dateStr = sdf.format(new Date());
            loginCount = dbTool.getJdbcTemplate().queryForInt("select max(login_count) from login_record where login_date=" + dateStr + " and user_id=" + user.getId());
        } catch (Exception e) {
            LoggerService.error("add user " + user.getId() + " login log failed.", e);
        }
        return loginCount;
    }
    
    public boolean uniqueName(long userId, String name) {
        List<UserInfo> users = dbTool.findBy(UserInfo.class, new String[] { "name" }, new Object[] { name });
        for (UserInfo user : users) {
            if (user.getId() != userId) {
                return false;
            }
        }
        return true;
    }

    public void setName(UserInfo user, String newName, boolean updateSSO) {
        setName(user, newName, updateSSO, false);
    }

    public void setName(UserInfo user, String newName, boolean updateSSO, boolean gmCmd) {
        String oldName = user.getName();
        newName = StringUtils.trim(newName);
        newName = newName.replace("%", "");
        newName = GameUtility.eraseEmojis(newName);

        if (!gmCmd) {
            UserInfoExt userInfoExt = AccountExtService.instance.findUserInfoExt(user.getId());
            if (userInfoExt != null) {
                int cdSec = userInfoExt.getUserNameCD() - Time.nowInt();
                Assertion.isTrue(cdSec <= 0, RPCErrorType.ErrorSetStarNameLimit, "user %d set name CD is %ds", user.getId(), cdSec);
            }
            BadWordManager.instance.checkInvalidName(user.getId(), newName);
            Assertion.isTrue(newName.length() <= 16 && newName.length() >= 2, RPCErrorType.ErrorDataError, "user name length must in range [2,16]");
        }
        Assertion.isTrue(!user.getName().equals(newName), RPCErrorType.ErrorDataError, "user %d can't reset name", user.getId());
        Assertion.isTrue(ServerUtility.checkInvalidChar(newName), RPCErrorType.ErrorSetNameInvalidChar, "user %d invalid name", user.getId());
        if (!gmCmd && MessageAuditService.instance.needAudit(user.getRegisterChannel(), user.getLoginChannel(), newName)) {
            boolean pass = MessageAuditService.instance.checkContent(user.getId(), "userName", newName);
            Assertion.isTrue(pass, RPCErrorType.ErrorSignatureInvalid, "userId="+user.getId()+" set userName="+newName+" blocked by zlb");
        }
        // 判断本服是否重名
        Assertion.isTrue(uniqueName(user.getId(), newName), RPCErrorType.ErrorSetNameAlreadyExists, "use %d new name %s already exists", user.getId(),
                newName);
        if (!gmCmd) {
            Assertion.isFalse(newName.matches("Commander\\d.*"), RPCErrorType.ErrorSignatureInvalid, "use %d new name %s invalid", user.getId(), newName);
            Assertion.isFalse(newName.matches("指挥官\\d.*"), RPCErrorType.ErrorSignatureInvalid, "use %d new name %s invalid", user.getId(), newName);
        }
        
        boolean success = SSOService.instance.setUserName(user.getId(), newName);
        if (updateSSO) {
            Assertion.isTrue(success, RPCErrorType.ErrorSetNameAlreadyExists, "user %d set name %s error", user.getId(), newName);
        }
        user.setName(newName);
        update(user);
        GoldFarmerService.instance.logChangeName(user, oldName);

        KingdomInfo kingdomInfo = KingdomService.instance.findCurrentKingdomInfo();
        if (kingdomInfo != null && kingdomInfo.getKingId() == user.getId()) {
            boolean ssosuccess = SSOService.instance.changeServerKing(ConstantConfig.server_id, user.getName(), null, null, null, kingdomInfo.isQueen(), null);
            Assertion.isTrue(ssosuccess, "change kingdom king name error");

            kingdomInfo.setKingName(user.getName());
            KingdomService.instance.update(kingdomInfo);
        }
        CommonResponse.getMessage(user.getId()).getUpdate().userInfo = ViewService.instance.createUserInfoView(user.getId());
        MapNodeManager.getInstance().syncCityNodeView(user);
        if (CrossMineLocalService.instance.checkFarmCrossMineCityLevel(user.getId())) {
            ScheduleEventManager.instance.submit(new RefreshCrossMineUserBaseEvent(user.getId()));
        }
    }

    public void increaseXp(UserInfo user, int increaseXp) {
        BatchOperationService.instance.createUserBatchOperation(user.getId(), UserBatchOperationType.IncUserXp, increaseXp);
    }

    public void checkAndIncreaseXp(UserInfo user, int increaseXp) {
        if (increaseXp == 0 || XpManager.instance.getMaxUserLevel() == user.getLevel())
            return;
        int oldLevel = user.getLevel();

        int oldXp = user.getXp();
        int xp = user.getXp() + increaseXp;

        int newLevel = oldLevel;
        Map<Integer, UserLevelConf> confMap = ConfigManager.getInstance().getUserLevelConfMap();

        for (int index = oldLevel; index <= XpManager.instance.getMaxUserLevel(); index++) {
            UserLevelConf conf = confMap.get(index);
            if (index == XpManager.instance.getMaxUserLevel()) {
                xp = Math.min(xp, conf.getXp());
                newLevel = index;
                break;
            } else {
                if (xp >= conf.getXp()) {
                    xp -= conf.getXp();
                } else {
                    newLevel = index;
                    break;
                }
            }
        }

        user.setXp(xp);
        user.setLevel(newLevel);

        AccountService.instance.update(user);

        WorldUserManager.getInstance().refreshUser(user.getId());

        CommonResponse.getUpdate(user.getId()).xp = user.getXp();
        if (oldLevel != newLevel) {
            UserStatisticService.instance.refreshLord(user);

            MapNodeManager.getInstance().syncCityNodeView(user);

            CityService.instance.refreshUserEffects(user);
            CommonResponse.getUpdate(user.getId()).userInfo = ViewService.instance.createSimpleUserInfoView(user.getId());

            addLevelUpLog(user.getId(), user.getLevel(), user.getXp(), oldLevel, oldXp, increaseXp, "userXp");
        }
        CommonResponse.getUpdate(user.getId()).skillPoints = UserTechService.instance.calcLeftTechPoint(user.getId());
        giveLevelUpReward(user, oldLevel);

        RankingManager.instance.recordRanking(RankInfoType.UserLevel, user.getId());
    }

    private void giveLevelUpReward(UserInfo user, int oldLevel) {
        if (oldLevel == user.getLevel())
            return;
        List<Reward> rewards = Lists.newArrayList();
        for (int lvl = oldLevel; lvl < user.getLevel(); lvl++) {
            rewards.addAll(RewardUtil.combine(ConfigManager.getInstance().getUserLevelConfMap().get(lvl).getRewards()));
        }
        RewardService.getInstance().giveRewards(user, rewards);
    }

    @SuppressWarnings("unchecked")
    public List<Long> searchUserIdList(String keyword) {
        StringBuilder sb = new StringBuilder();
        if (keyword != null && !keyword.trim().isEmpty()) {
            sb.append("select id from user_info where name collate utf8_general_ci like '%" + keyword + "%' limit 1000;");
        } else {
            sb.append("select id from user_info where last_sync_time>unix_timestamp()-12*3600 and alliance_id=" + AllianceInfo.NO_ALLIANCE + " limit 1000;");
        }
        return dbTool.getJdbcTemplate().queryForList(sb.toString(), Long.class);
    }

    public UserInfo searchUserByDbtool(long userId) {
        List<UserInfo> users = dbTool.queryList("select * from user_info where id = ?", UserInfo.class, new Object[] { userId });
        return users.size() > 0 ? users.get(0) : null;
    }

    @SuppressWarnings("unchecked")
    public List<ViewUserSimple> searchUser(String keyword, int startId) {
        List<ViewUserSimple> ret = new ArrayList<ViewUserSimple>();
        if (!StringUtils.isEmpty(keyword)) {
            keyword = GameUtility.filterSql(keyword);
            StringBuilder sb = new StringBuilder();
            sb.append("select id from user_info where ");
            sb.append("name collate utf8_general_ci like '");
            sb.append(keyword);
            sb.append("%' limit ");
            sb.append(startId);
            sb.append(", 10");
            sb.append(";");
            List<Long> ids = dbTool.getJdbcTemplate().queryForList(sb.toString(), Long.class);
            for (long id : ids) {
                ViewUserSimple vus = ViewService.instance.createSimplestUserInfoView(id, true);
                if (vus != null)
                    ret.add(vus);
            }
        }
        return ret;
    }

    public void refreshLastSyncTime(UserInfo user, boolean forceRefresh) {
        int lastSyncTime = Time.nowInt();

        WorldUser worldUser = WorldUserManager.getInstance().getUserWrite(user.getId());

        if (user.isLocalUser()) {
            if (!Time.isSameDay(worldUser.getLastSyncTime() * 1000L, lastSyncTime * 1000L)) {
                addLoginLog(user);
            }
            //LoggerService.debug("refreshLastSyncTimeLog worldUser.getLastSyncTime()=" + worldUser.getLastSyncTime());
            AutomaticKMService.instance.setOfflinelog(user.getId(), worldUser.getLastSyncTime() + ConstantConfig.session_keepalive_time);
        }

        worldUser.setLastSyncTime(lastSyncTime);
        worldUser.setDayOnlineTime(lastSyncTime);
        worldUser.update();

        if (forceRefresh) {
            user.setLastSyncTime(lastSyncTime);
            AccountService.instance.updateOnly(user);
            this.syncTimeMap.remove(user.getId());
        } else {
            syncTimeMap.put(user.getId(), lastSyncTime);
        }
    }

    public void updateDBLastSyncTime(Map<Long, Integer> map, int limitCount) {
        List<Long> removedUsers = Lists.newArrayList();
        int count = 0;
        List<String> updateSqls = Lists.newArrayList();
        for (Entry<Long, Integer> entry : map.entrySet()) {
            long userId = entry.getKey();
            removedUsers.add(userId);
            count++;
            if (count >= limitCount) {
                break;
            }
        }

        removedUsers.sort((o1, o2) -> {
            String k1 = UserInfo.EntryTableName + o1;
            String k2 = UserInfo.EntryTableName + o2;
            return k1.compareTo(k2);
        });

        for (Long userId : removedUsers) {
            int lastSyncTime = map.remove(userId);
            String sql = "update " + UserInfo.EntryTableName + " set last_sync_time=" + lastSyncTime + " where id=" + userId;
            updateSqls.add(sql);
        }
        LoggerService.trace("updateDBLastSyncTime updateSql {}", updateSqls);
        this.storageManager.getDbTool().getJdbcTemplate().batchUpdate(updateSqls.toArray(new String[0]));
    }

    @SuppressWarnings("unchecked")
    public List<ViewUserSimple> searchUser(List<Long> userIds, List<String> names) {
        List<ViewUserSimple> ret = new ArrayList<ViewUserSimple>();
        String sql = null;
        Object[] values = null;
        if (userIds != null && userIds.size() > 0) {
            sql = "select id from user_info where id in (";
            values = new Long[userIds.size()];
            for (int i = 0; i < userIds.size(); i++) {
                values[i] = userIds.get(i);
                sql = sql + "?";
                if (i != userIds.size() - 1) {
                    sql = sql + ",";
                }
            }
            sql = sql + ")";
        } else if (names != null && names.size() > 0) {
            sql = "select id from user_info where name in (";
            values = new String[names.size()];
            for (int i = 0; i < names.size(); i++) {
                values[i] = names.get(i);
                sql = sql + "?";
                if (i != names.size() - 1) {
                    sql = sql + ",";
                }
            }
            sql = sql + ")";

        }
        if (!StringUtils.isEmpty(sql)) {
            List<Long> ids = dbTool.getJdbcTemplate().queryForList(sql, values, Long.class);
            for (long id : ids) {
                ViewUserSimple vus = ViewService.instance.createSimplestUserInfoView(id, true);
                if (vus != null)
                    ret.add(vus);
            }
        }

        return ret;
    }

    /**
     * 新建账号进入游戏， 默认为开启保护罩的状态。 保护有3个判断： 1、玩家创建角色时间超过3天 2、玩家主城等级达到7级 3、玩家主动攻打其他玩家
     * 如果玩家保护罩还在，当玩家点升级主城到7级时，弹二次确认提示“城堡达到7级将失去保护，在此之前请做好充足的准备。”
     * 
     * 过了新手保护期的状态: 1.玩家自己开了保护罩（不是创建玩家的时候） 2.创建时间超过3天 3.玩家主动攻击别人
     */
    public void removeNoviceProtect(long userId, boolean needRemoveShield) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        if (user != null && user.isNoviceProtect()) {
            user.setNoviceProtect(false);
            AccountService.instance.update(user);

            CommonResponse.getUpdate(userId).noviceProtect = 1;// 只是在首次发生变化时,
                                                               // 弹出提示功能

            if (needRemoveShield) { // 防止与FinishCityBuffEvent同时锁点,只在等级达到9级后主动解除保护罩
                CityBuffService.instance.addRemoveShieldLog(user.getId(), "novice");
                MapNodeManager.getInstance().getMapNodeRead(user.getCityNodeId()).removeProtect();
            }
        }
    }

    public boolean inNoviceProtect(long userId) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        if (user != null) {
            if ((Time.nowInt() - user.getCreateTime()) > GlobalConf.instance.getNoviceProtectTime() / 1000
                    || CityService.instance.getCityLevel(user.getId()) >= GlobalConf.instance.getNoviceProtectCityLevel()) {
                if (user.isNoviceProtect()) {
                    user.setNoviceProtect(false);
                    AccountService.instance.update(user);
                }
            }
            return user.isNoviceProtect();
        }
        return false;
    }

    public List<Long> searchUserByDeviceId(String device_id) {
        if (StringUtils.isEmpty(device_id)) {
            return new ArrayList<Long>();
        }
        StringBuilder sb = new StringBuilder();
        sb.append("select id from user_info where device_id =? ");
        List<Long> ret = (List<Long>) dbTool.getJdbcTemplate().query(sb.toString(), new Object[] { device_id }, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException {
                List<Long> list = new ArrayList<Long>();
                while (rs.next()) {
                    list.add(rs.getLong(1));
                }
                return list;
            }
        });
        return ret;
    }

    public UserIdfa getUserIdfa(long userId) {
        return storageManager.getCross(UserIdfa.class, userId);
    }

    public UserIdfa createUserIdfa(long userId, String idfa, String googleId) {
        UserIdfa userIdfa = new UserIdfa();
        userIdfa.setUserId(userId);
        userIdfa.setIdfa(idfa);
        userIdfa.setGoogleId(googleId);
        storageManager.create(userIdfa);
        return userIdfa;
    }

    public void updateIdfa(UserIdfa userIdfa) {
        storageManager.update(userIdfa);
    }

    public void increaseMilitaryXp(UserInfo user, int increaseXp) {
        if (increaseXp == 0 || user.getMilitaryLevel() == XpManager.instance.getMaxMilitaryLevel())
            return;

        int oldLevel = user.getMilitaryLevel();
        int oldXp = user.getMilitaryXp();
        int newLevel = oldLevel;
        int newXp = user.getMilitaryXp() + increaseXp;
        Map<Integer, CrossMilitaryRankConf> confMap = ConfigManager.getInstance().getCrossMilitaryRankConfMap();

        for (int index = oldLevel; index <= XpManager.instance.getMaxMilitaryLevel(); index++) {
            CrossMilitaryRankConf conf = confMap.get(index);
            if (index == XpManager.instance.getMaxMilitaryLevel()) {
                newXp = Math.min(newXp, conf.getExp());
                newLevel = index;
                break;
            } else {
                if (newXp >= conf.getExp()) {
                    newXp -= conf.getExp();
                } else {
                    newLevel = index;
                    break;
                }
            }
        }

        user.setMilitaryLevel(newLevel);
        user.setMilitaryXp(newXp);
        AccountService.instance.update(user);
        if (newLevel != oldLevel) {
            CityService.instance.refreshUserEffects(user);

            WorldUserManager.getInstance().refreshUser(user.getId());

            addLevelUpLog(user.getId(), user.getMilitaryLevel(), user.getMilitaryXp(), oldLevel, oldXp, increaseXp, "militaryXp");
        }

        CommonResponse.updateUserSimpleView(user.getId());
        CommonResponse.getUpdate(user.getId()).userInfo.militaryXp = user.getMilitaryXp();
        CommonResponse.getUpdate(user.getId()).userInfo.militaryLevel = user.getMilitaryLevel();

        RankingManager.instance.recordRanking(RankInfoType.UserMilitary, user.getId());

        RequestContext.addRewardLog(user.getId(), new RewardLog(GlobalType.militaryXp.id(), 0, increaseXp, String.valueOf(user.getMilitaryLevel()), String.valueOf(user.getMilitaryXp())));
    }

    public void addLevelUpLog(long userId, int newLevel, int newXp, int oldLevel, int oldXp, int increaseXp, String desc) {
        try {
            RewardLog log = new RewardLog(newLevel, newXp, oldLevel, String.valueOf(oldXp), String.valueOf(increaseXp), desc);
            log.setLogName("level_up_log");
            RequestContext.addRewardLog(userId, log);
        } catch (Exception e) {
            LoggerService.error("add level up log error");
        }
    }

    public boolean isCNUser(long userId) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        String userIp = AccountExtService.instance.getUserIp(userId);

        boolean isCNUser = user.isCNClient() || StringUtils.equals("CN", user.getCountryCode()) || GeoIp.instance.isFromCountry(userIp, "CN");
        return isCNUser;
    }

    public boolean isVNUser(long userId) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        String userIp = AccountExtService.instance.getUserIp(userId);

        boolean isVNUser = user.getLanguage() == GameLanguage.vn || StringUtils.equals("VN", user.getCountryCode()) || GeoIp.instance.isFromCountry(userIp, "VN");
        return isVNUser;
    }

    /*************************************************************************
     * 
     * bindChannel
     * 
     *************************************************************************/
    public void checkBindChannelByChannels(List<UserBindChannel> bindList) {
        List<Long> userIds = new ArrayList<Long>();
        for (UserBindChannel bindChannel : bindList) {
            userIds.add(bindChannel.getUserId());
        }
        RPCSSOGetUserInfo.Response response = SSOService.instance.getUserInfo(userIds);
        if (response != null && response.success && response.users.size() > 0) {
            for (ViewUserSimple viewUser : response.users) {
                checkBindChannelFromSSOUser(viewUser);
            }
        }
    }

    public void checkBindChannelFromSSOUser(ViewUserSimple viewUser) {
        if (viewUser == null || viewUser.bindChannels == null) {
            return;
        }
        List<ViewBindChannel> ssoChannels = new ArrayList<ViewBindChannel>();
        ssoChannels.addAll(viewUser.bindChannels);
        List<UserBindChannel> currentBindChannel = this.getBindChannel(viewUser.id);
        for (int i = 0; i < ssoChannels.size(); i++) {
            boolean isExist = false;
            for (int j = 0; j < currentBindChannel.size(); j++) {
                if (StringUtils.equals(ssoChannels.get(i).channel, currentBindChannel.get(j).getChannel())
                        && StringUtils.equals(ssoChannels.get(i).channelUserId, currentBindChannel.get(j).getChannelUid())) {
                    isExist = true;
                    currentBindChannel.remove(j);
                    j--;
                }
            }
            if (isExist) {
                ssoChannels.remove(i);
                i--;
            }
        }
        if (ssoChannels.size() > 0) {
            for (ViewBindChannel vc : ssoChannels) {
                if (StringUtils.isEmpty(vc.channel) || StringUtils.isEmpty(vc.channelUserId)) {
                    continue;
                }
                this.createUserBindChannel(viewUser.id, vc.channel, vc.channelUserId);
            }
        }
        if (currentBindChannel.size() > 0) {
            for (UserBindChannel ubc : currentBindChannel) {
                this.removeBindChannel(ubc);
                LoggerService
                        .debug("checkBindChannelFromSSOUser remove=" + ubc.getUserId() + "  channel=" + ubc.getChannel() + " ch_uid=" + ubc.getChannelUid());
            }
        }
    }

    private void createUserBindChannel(long uid, String channel, String channelUserId) {
        UserBindChannel bindChannel = new UserBindChannel();
        bindChannel.setUserId(uid);
        bindChannel.setChannel(channel);
        bindChannel.setChannelUid(channelUserId);
        storageManager.create(bindChannel);
    }

    private void removeBindChannel(UserBindChannel bindChannel) {
        storageManager.delete(bindChannel);
    }

    public List<UserBindChannel> getBindChannel(long uid) {
        return this.storageManager.query(UserBindChannel.class, uid);
    }

    public List<ViewBindChannel> getBindChannelsView(long uid) {
        List<UserBindChannel> bindChannels = getBindChannel(uid);
        List<ViewBindChannel> list = new ArrayList<ViewBindChannel>();
        for (UserBindChannel channel : bindChannels) {
            ViewBindChannel view = new ViewBindChannel();
            view.channel = channel.getChannel();
            view.channelUserId = channel.getChannelUid();
            list.add(view);
        }
        return list;
    }

    public void bindChannel(UserInfo account, String channel, String channelId) {
        List<UserBindChannel> list = getBindChannel(account.getId());
        boolean isExist = false;
        for (UserBindChannel bindChannel : list) {
            if (StringUtils.equals(bindChannel.getChannel(), channel) && StringUtils.equals(bindChannel.getChannelUid(), channelId)) {
                isExist = true;
            }
        }
        if (!isExist) {
            createUserBindChannel(account.getId(), channel, channelId);
            NewBattlePassService.instance.asynRecord(account, NewBattlePassTaskType.BindAccount, 1);
        }
    }

    public void unbindChannel(UserInfo account, String channel) {
        List<UserBindChannel> list = getBindChannel(account.getId());
        for (UserBindChannel bindChannel : list) {
            if (StringUtils.equals(bindChannel.getChannel(), channel)) {
                removeBindChannel(bindChannel);
            }
        }
    }

    public List<UserBindChannel> getBindChannelUser(String channel, String channelUserId) {
        @SuppressWarnings("unchecked")
        List<UserBindChannel> bindChannels = (List<UserBindChannel>) dbTool.getJdbcTemplate().query(
                "select * from " + UserBindChannel.getEntryObjectTableName(UserBindChannel.class) + " where channel=? and ch_uid=?",
                new Object[] { channel, channelUserId }, new ResultSetExtractor() {
                    @Override
                    public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                        List<UserBindChannel> bindChannels = Lists.newArrayList();
                        while (rs.next()) {
                            UserBindChannel channel = new UserBindChannel();
                            channel.processRow(rs);
                            bindChannels.add(channel);
                        }
                        return bindChannels;
                    }
                });
        return bindChannels;
    }

    public String getBindPhone(long uid) {
        List<UserBindChannel> bindChannels = this.getBindChannel(uid);
        for (UserBindChannel bindChannel : bindChannels) {
            if (StringUtils.equals(BindPhoneService.phone_channel_name, bindChannel.getChannel())) {
                return bindChannel.getChannelUid();
            }
        }

        return null;
    }

    public boolean isBindChannel(UserInfo userInfo, String... channels) {
        List<UserBindChannel> bindChannels = this.getBindChannel(userInfo.getId());
        for (UserBindChannel bindChannel : bindChannels) {
            for (String channel : channels) {
                if (StringUtils.equals(channel, bindChannel.getChannel())) {
                    return true;
                }
            }
        }
        return false;
    }

    public List<Long> findActiveUserInSvrNew(int serverId) {
        List<Long> list = Lists.newArrayList();
        int highCityActiveTime = (int) ((Time.nowLong() - 2 * Time.Week) / Time.Second);
        int lowCityActiveTime = (int) ((Time.nowLong() - 1 * Time.Day) / Time.Second);
        JdbcDBTool dbTool = GameStorageManager.getInstance().getDbToolByServerId(serverId);
        if (dbTool != null) {
            list.addAll(
                    dbTool.getJdbcTemplate().queryForList(
                            "select id from " + UserInfo.EntryTableName
                                    + " where last_sync_time>=? or (last_sync_time>=? and id in (select user_id from user_building where gid=? and level>=?))",
                            new Object[] { lowCityActiveTime, highCityActiveTime, GlobalType.cityMajorCity.id(), 4 }, Long.class));
        }
        return list;

    }
    public List<Long> findActiveUserInSvr(int serverId) {
        List<Long> list = Lists.newArrayList();
        int activeTime = (int) ((Time.nowLong() - 4 * Time.Week) / Time.Second);
        JdbcDBTool dbTool = GameStorageManager.getInstance().getDbToolByServerId(serverId);
        if (dbTool != null) {
            list.addAll(
                    dbTool.getJdbcTemplate().queryForList("select id from " + UserInfo.EntryTableName + " where last_sync_time>=" + activeTime, Long.class));
        }
        return list;
    }

    public List<Long> findSpaceWarOfflineMsgUsers() {
        List<Long> list = Lists.newArrayList();
        int lowCityActiveTime = (int) ((Time.nowLong() - 1 * Time.Week) / Time.Second);
        list.addAll(dbTool.getJdbcTemplate().queryForList(
                "select id from " + UserInfo.EntryTableName
                        + " where last_sync_time>=? or (id in (select user_id from user_building where gid=? and level>=?))",
                new Object[] { lowCityActiveTime, GlobalType.cityMajorCity.id(), 4 }, Long.class));
        return list;
    }

    public long testFindRandomUser() {
        return storageManager.getDbTool().getJdbcTemplate().queryForLong("select id from user_info order by rand() limit 1");
    }

    public UserOpenFunction findUserOpenFunction(long userId) {
        UserOpenFunction openFunction = storageManager.getCross(UserOpenFunction.class, userId);
        if (openFunction == null) {
            openFunction = new UserOpenFunction();
            openFunction.setUserId(userId);
            storageManager.create(openFunction);
        }
        return openFunction;
    }

    public void update(UserOpenFunction openFunction, boolean needNotify) {
        storageManager.update(openFunction);
        if (needNotify) {
            CommonResponse.getUpdate(openFunction.getUserId()).openFunctionSteps = openFunction.getSteps();
        }
    }

    public Map<Long, Integer> getAndClearSyncTimeMap() {
        ConcurrentHashMap<Long, Integer> newSyncTimeMap = new ConcurrentHashMap<Long, Integer>();
        Map<Long,Integer> oldSyncTimeMap = this.syncTimeMap;
        this.syncTimeMap = newSyncTimeMap;
        return new HashMap<Long, Integer>(oldSyncTimeMap);
    }

    public UserFirstRecord findUserFirstRecord(long userId) {
        return this.storageManager.getCross(UserFirstRecord.class, userId);
    }

    public UserRetentionInfo getOrCreateRetentionInfo(long userId) {
        UserRetentionInfo retentionInfo = storageManager.getCross(UserRetentionInfo.class, userId);
        if (retentionInfo == null) {
            retentionInfo = new UserRetentionInfo();
            retentionInfo.setUserId(userId);
            this.storageManager.create(retentionInfo);
        }
        return retentionInfo;
    }

    public void update(UserRetentionInfo retentioninfo) {
        this.storageManager.update(retentioninfo);
    }
    
    /**
     * 
     * @param user
     * 
     * 对于单个服务器，现在有渠道和国际开关
     *  1、渠道和国际都不设置，则不可使用
     *  2、若渠道设置
     *      2.1、 若渠道不满足，不可使用
     *      2.2、 渠道满足
     *          2.2.1、 国际未设置，可使用
     *          2.2.1、 国际设置，按ipCountry是否满足判断是否使用
     *  3、若渠道未设置 按ipCountry是否满足判断是否使用
     *  
     * @return
     */
    public boolean canUseWepPay(UserInfo user) {
        List<String> webPayChannels = ValveManager.instance.getWebPayChannels();
        List<String> webPayCountry = ValveManager.instance.getWebPayCountry();
        if (webPayChannels.size() == 0 && webPayCountry.size() == 0) {
            return false;
        } else if (webPayChannels.size() > 0) {
            if (!webPayChannels.contains(user.getLoginChannel())) {
                return false;
            }
            if (webPayCountry.size() == 0) {
                return true;
            }
            return webPayCountry.contains(user.getIpCountry());
        } else {
            return webPayCountry.contains(user.getIpCountry());
        }
    }

    public boolean pushAOZCoinExPayment(UserInfo user) {
        List<String> aozCoinExPaymentChannel = ValveManager.instance.getAozCoinExPayChannel();
        if (aozCoinExPaymentChannel.size() == 0) {
            return false;
        }
        return aozCoinExPaymentChannel.contains(user.getLoginChannel());
    }
    
    public void createUserPlatformBind(long userId, String token, String bindChannel, String bindChannelUser, String logStr) {
        UserPlatformBind bind = new UserPlatformBind();
        bind.setUserId(userId);
        bind.setUserToken(token);
        bind.setBindChannel(bindChannel);
        bind.setChannelUserId(bindChannelUser);
        bind.setLogStr(logStr);
        this.storageManager.create(bind);
    }

    public Map<Long, Boolean> getArabResUserIds() {
        return arabResUserIds;
    }

    public Map<Long, Boolean> getNppaExcludeUserIds() {
        return nppaExcludeUserIds;
    }

    public UserTitanAd getOrCreateUserTitanAd(long userId) {
        UserTitanAd ad = this.storageManager.getCross(UserTitanAd.class, userId);
        if (ad == null) {
            ad = new UserTitanAd();
            ad.setId(userId);
            this.storageManager.create(ad);
        }
        return ad;
    }

    public UserFighterSkinAd getOrCreateUserFighterSkinAd(long userId) {
        UserFighterSkinAd ad = this.storageManager.getCross(UserFighterSkinAd.class, userId);
        if (ad == null) {
            ad = new UserFighterSkinAd();
            ad.setId(userId);
            this.storageManager.create(ad);
        }
        return ad;
    }

    public List<Integer> getUserTitanAdPopup(long userId) {
        WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
        List<Integer> popup = Lists.newArrayList();
        List<Integer> titanAds = ValveManager.instance.getTitanAdPopup();
        if (wu.getCityLevel() < 7 || titanAds == null || titanAds.size() == 0) {
            return popup;
        }
        UserTitanAd ad = getOrCreateUserTitanAd(userId);
        for (int gid : titanAds) {
            if (ad.getState().getOrDefault(gid, 0) == 0) {
                popup.add(gid);
            }
        }
        return popup;
    }

    public List<Integer> getUserFighterSkinAdPopup(long userId) {
        WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
        List<Integer> popup = Lists.newArrayList();
        List<Integer> fighterSkinAds = ValveManager.instance.getFighterSkinAdPopup();
        int openLevel = ConfUtil.getDataLevel(GlobalConf.instance.getFighterOpenLevel().get(0));
        if (wu.getCityLevel() < openLevel || fighterSkinAds == null || fighterSkinAds.size() == 0) {
            return popup;
        }
        UserFighterSkinAd ad = getOrCreateUserFighterSkinAd(userId);
        for (int gid : fighterSkinAds) {
            if (ad.getState().getOrDefault(gid, 0) == 0) {
                popup.add(gid);
            }
        }
        return popup;
    }

    public void update(UserTitanAd ad) {
        this.storageManager.update(ad);
    }

    public void update(UserFighterSkinAd ad) {
        this.storageManager.update(ad);
    }

    public String genNormalUserToken(long userId) {
        long now = Time.nowLong();
        String token = MD5.Encoder(String.valueOf(userId) + String.valueOf(now));
        this.nuTokenMap.put(userId, token);
        this.nuTokenTimeMap.put(userId, now);
        return token;
    }

    public void setExpireUserToken(long userId, String token) {
        Map<String, Integer> expireCount = this.expireTokenMap.computeIfAbsent(userId, k -> new HashMap<>());
        expireCount.clear();
        String t = MD5.Encoder(token + NU_TOKEN_SECRET);
        expireCount.put(t, 0);
    }

    public String refreshNormalUserToken(long userId, String clientToken) {
        String token = this.nuTokenMap.get(userId);
        if (token == null) {
            token = genNormalUserToken(userId);
            this.setExpireUserToken(userId, token);
        } else {
            if (clientToken != null) {
                String t = MD5.Encoder(token + NU_TOKEN_SECRET);
                Map<String, Integer> expireCount = this.expireTokenMap.get(userId);
                if (clientToken.equalsIgnoreCase(t)) {
                    this.setExpireUserToken(userId, token);
                    token = genNormalUserToken(userId);
                    if (ValveManager.instance.isOpenCheckNormalUserV2()) {
                        OfflineUserDetectServiceV2.instance.recordRefreshToken(userId);
                    }
                } else {
                    if (expireCount != null && expireCount.containsKey(clientToken) && expireCount.get(clientToken) < 2) {
                        expireCount.put(clientToken, expireCount.get(clientToken) + 1);
                        token = genNormalUserToken(userId);
                    }
                }
            }
        }
        return token;
    }

    public long getNormalUserTokenTime(long userId) {
        return this.nuTokenTimeMap.getOrDefault(userId, 0l);
    }

    public void create(UserResourceDeductRecords record) {
        this.storageManager.create(record);
    }

    public SimulatorUserLog findLog(long userId) {
        return storageManager.getCross(SimulatorUserLog.class, userId);
    }

    public void create(SimulatorUserLog log) {
        storageManager.create(log);
    }

    public void update(SimulatorUserLog log) {
        storageManager.update(log);
    }

    public void delete(SimulatorUserLog log) {
        storageManager.delete(log);
    }
}
