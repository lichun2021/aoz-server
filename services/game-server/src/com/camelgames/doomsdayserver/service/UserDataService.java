package com.camelgames.doomsdayserver.service;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.MarchType;
import com.camelgames.doomsdayserver.GameEnums.TroopStatus;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.AllianceMember;
import com.camelgames.doomsdayserver.bean.Building;
import com.camelgames.doomsdayserver.bean.CityBuff;
import com.camelgames.doomsdayserver.bean.FadeCardInfo;
import com.camelgames.doomsdayserver.bean.HeroActiveSkill;
import com.camelgames.doomsdayserver.bean.HeroInfo;
import com.camelgames.doomsdayserver.bean.HeroSkillInfo;
import com.camelgames.doomsdayserver.bean.MainCityLevelTime;
import com.camelgames.doomsdayserver.bean.OfflineMsg;
import com.camelgames.doomsdayserver.bean.PaymentRecord;
import com.camelgames.doomsdayserver.bean.PetSkill;
import com.camelgames.doomsdayserver.bean.Titan;
import com.camelgames.doomsdayserver.bean.TitanEquip;
import com.camelgames.doomsdayserver.bean.TitanEquipPart;
import com.camelgames.doomsdayserver.bean.TitanEquipSkill;
import com.camelgames.doomsdayserver.bean.TitanSkill;
import com.camelgames.doomsdayserver.bean.TitanSkin;
import com.camelgames.doomsdayserver.bean.Fighter;
import com.camelgames.doomsdayserver.bean.FighterSkill;
import com.camelgames.doomsdayserver.bean.TroopInfo;
import com.camelgames.doomsdayserver.bean.TutorialLog;
import com.camelgames.doomsdayserver.bean.UserAchieve;
import com.camelgames.doomsdayserver.bean.UserBadgeBuff;
import com.camelgames.doomsdayserver.bean.UserBadgeItem;
import com.camelgames.doomsdayserver.bean.UserBattleStatistic;
import com.camelgames.doomsdayserver.bean.UserBindChannel;
import com.camelgames.doomsdayserver.bean.UserBindEmail;
import com.camelgames.doomsdayserver.bean.UserData;
import com.camelgames.doomsdayserver.bean.UserDevicePool;
import com.camelgames.doomsdayserver.bean.UserDeviceXp;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserInfoAf;
import com.camelgames.doomsdayserver.bean.UserInfoExt;
import com.camelgames.doomsdayserver.bean.UserInvitee;
import com.camelgames.doomsdayserver.bean.UserMergeChangeName;
import com.camelgames.doomsdayserver.bean.UserPowerImproveActRank;
import com.camelgames.doomsdayserver.bean.UserPowerRecord;
import com.camelgames.doomsdayserver.bean.UserPowerStatistic;
import com.camelgames.doomsdayserver.bean.UserPveChapter;
import com.camelgames.doomsdayserver.bean.UserReviewPop;
import com.camelgames.doomsdayserver.bean.UserStageTask;
import com.camelgames.doomsdayserver.bean.UserStageTaskNew;
import com.camelgames.doomsdayserver.bean.UserStageTaskRecord;
import com.camelgames.doomsdayserver.bean.UserTag;
import com.camelgames.doomsdayserver.bean.UserTask;
import com.camelgames.doomsdayserver.bean.WeekCardInfo;
import com.camelgames.doomsdayserver.bean.WorshipUser;
import com.camelgames.doomsdayserver.bean.ZombiePet;
import com.camelgames.doomsdayserver.bean.ZombiePetExporeReward;
import com.camelgames.doomsdayserver.bean.ZombieTech;
import com.camelgames.doomsdayserver.bean.activity.common.NewLotteryActivityConf;
import com.camelgames.doomsdayserver.bean.activity.cycle.CycleGroupActRankBoard;
import com.camelgames.doomsdayserver.bean.activity.user.UserAccumulatePaymentItemActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserBattlePassActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserBattlePassTask;
import com.camelgames.doomsdayserver.bean.activity.user.UserCastleUpgradeActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserChristmasGiftActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserContinueAccPayActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserContinuePayActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserFirstPayActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserFollowCamelActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserInCitywarActivityBattleLog;
import com.camelgames.doomsdayserver.bean.activity.user.UserIncityWarActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserLuckyDrawActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserNewBattlePassActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserNewBattlePassTask;
import com.camelgames.doomsdayserver.bean.activity.user.UserOpenCustomActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserOpenFundActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserOpenPowerActTask;
import com.camelgames.doomsdayserver.bean.activity.user.UserOpenServerActivityFlag;
import com.camelgames.doomsdayserver.bean.activity.user.UserOpenServerActivityStar;
import com.camelgames.doomsdayserver.bean.activity.user.UserOpenWishActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserSlaughterCarnivalActivity;
import com.camelgames.doomsdayserver.bean.chat.TopicFollow;
import com.camelgames.doomsdayserver.bean.items.DiamondInfo;
import com.camelgames.doomsdayserver.bean.items.EquipInfo;
import com.camelgames.doomsdayserver.bean.items.ItemInfo;
import com.camelgames.doomsdayserver.bean.items.MaterialInfo;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.FarmPointConfManager;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.ItemConf.ItemLevelConf;
import com.camelgames.doomsdayserver.configs.ItemConfManager;
import com.camelgames.doomsdayserver.cross.bean.CrossNewLotteryRank;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSync;
import com.camelgames.doomsdayserver.schedule.FinishBuildingEvent;
import com.camelgames.doomsdayserver.schedule.FinishCityBuffEvent;
import com.camelgames.doomsdayserver.schedule.FinishNoviceProtectEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.actcollectionfornewuser.AcClActivityService;
import com.camelgames.doomsdayserver.service.actcollectionfornewuser.AcCumuLoginActivityService;
import com.camelgames.doomsdayserver.service.actcollectionfornewuser.ActCollectionService;
import com.camelgames.doomsdayserver.service.activity.ActivityService;
import com.camelgames.doomsdayserver.service.activity.common.DecorateChrisTreeActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.NewLotteryActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.OpenPowerImproveActivityManager;
import com.camelgames.doomsdayserver.service.activity.cycle.rankborad.CycleRankBoardService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.service.battle.NpcService;
import com.camelgames.doomsdayserver.service.cumulativelogin.CumulativeLoginService;
import com.camelgames.doomsdayserver.service.items.ItemService;
import com.camelgames.doomsdayserver.service.minigame.UserMiniGameService;
import com.camelgames.doomsdayserver.service.newminigame.UserNewMiniGameService;
import com.camelgames.doomsdayserver.service.noviceguidance.NoviceGuidanceStatusService;
import com.camelgames.doomsdayserver.service.safecode.UserSafeCodeService;
import com.camelgames.doomsdayserver.valleywar.ValleyWarService;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.RankingManager;
import com.camelgames.doomsdayserver.world.TopicFollowerManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.internalrpc.RPCSSOGetAuthKey;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import org.apache.mina.core.session.IoSession;
import sun.misc.BASE64Decoder;
import sun.misc.BASE64Encoder;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

public class UserDataService {

    public static UserDataService instance;

    protected GameStorageManager storageManager;

    public UserDataService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public UserData exportData(long userId) {
        UserData userData = new UserData();
        userData.academyTech = AcademyTechService.instance.getAcademyTech(userId);
        userData.army = ArmyService.instance.getUserArmy(userId);
        userData.buildings = CityService.instance.getBuildings(userId);
        userData.cityBuffs = CityBuffService.instance.findByOwnerId(CityBuff.class, userId);
        userData.equipInfos = EquipService.instance.findEquipList(userId);
        userData.itemInfo = ItemService.instance.findByOwnerId(ItemInfo.class, userId);
        userData.materialInfo = MaterialService.instance.findByOwnerId(userId);
        userData.monthCardInfo = PaymentService.instance.getMonthCardInfo(userId);
        userData.onlineReward = OnlineRewardService.instance.findByUserId(userId);
        userData.userCumulativeLoginActivity = CumulativeLoginService.instance.getUserCumulativeLoginActivityByUid(userId);
        userData.paymentRecords = storageManager.getMysqlStorageProvider().getDbTool().getList("select * from payment_record where user_id = ? ", new Object[] { userId }, PaymentRecord.class);
        userData.tasks = UserTaskService.instance.findByOwnerId(UserTask.class, userId);
        userData.tutorialInfo = TutorialService.instance.findById(userId);
        userData.userIcon = UserIconService.instance.findUserIcon(userId);
        userData.userLand = UserLandService.instance.findLand(userId);
        userData.userInfo = AccountService.instance.getUserInfo(userId);
        userData.userSwitch = UserSwitchService.instance.findByUserId(userId);
        userData.userTech = UserTechService.instance.findById(userId);
        userData.vip = UserVipService.instance.find(userId);
        userData.wallInfo = WallService.instance.getWallInfoByUid(userId);
        userData.userInfoExt = AccountExtService.instance.findUserInfoExt(userId);
        userData.bindPhone = BindPhoneService.instance.findBindPhoneOnly(userId);
        userData.inviteInfo = InviteService.instance.getUserInviteInfo(userId);
        userData.invitees = InviteService.instance.getUserInviteList(userId);
        userData.userReviewPops = UserReviewPopService.instance.findByOwnerId(userId);
        userData.seaShop = UserSeaShopService.instance.findUserSeaShop(userId);
        userData.donateLog = UserDonateLogService.instance.findByUserId(userId);
        userData.drawInfo = DrawService.instance.findUserDrawInfo(userId);
        userData.loginRecords = storageManager.getMysqlStorageProvider().getDbTool().getJdbcTemplate().queryForList("select * from login_record where user_id= ?", new Object[] { userId });
        userData.appsflyerData = storageManager.getMysqlStorageProvider().getDbTool().getJdbcTemplate().queryForList("select * from appsflyer_info where user_id= ?", new Object[] { userId });
        userData.badgeItems = UserBadgeItemService.instance.getAllBadgeItems(userId);
        userData.badgeBuffs = UserBadgeBuffService.instance.getAllBadgeBuffs(userId);
        //userData.pet = PetService.instance.getPet(userId);
        //userData.petSkills = PetService.instance.queryPetSkills(userId);
        userData.openSvrStars = OpenServerActivityService.instance.findAllStars(userId);
        userData.openSvrFlags = OpenServerActivityService.instance.findAllFlags(userId);
        userData.marketData = UserMarketDataService.getInstance().getMarketData(userId);
        userData.talkingData = storageManager.getMysqlStorageProvider().getDbTool().getJdbcTemplate().queryForList("select * from talkingdata where user_id= ?", new Object[] { userId });
        userData.openSvrFunds = OpenFundActivityService.instance.findFunds(userId);
        userData.openSvrWishs = OpenWishActivityService.instance.findWishs(userId);
        userData.pveChapters = UserPveChapterService.instance.findPveChapters(userId);
//        userData.tutorialLogs = TutorialService.instance.findTutorialLogs(userId);
        userData.shopin = UserSeaShopService.instance.findUserShopin(userId);
        userData.bindCard = UserBindIDCardService.instance.getUserBindIDCard(userId);
        userData.openSvrCustoms = OpenCustomActivityService.instance.findCustoms(userId);
        userData.stageTasks = UserStageTaskService.instance.findStageTasks(userId);
        userData.openPowerTasks = OpenPowerActService.instance.findTasks(userId);
        userData.achieves = UserAchieveService.instance.findAchieves(userId);

        userData.weekCards = WeekCardService.instance.getWeekCardInfoList(userId);
        userData.bindChannels = AccountService.instance.getBindChannel(userId);

        userData.mainCityLevelTimes = CityService.instance.findUserMainCityLevel(userId);
        userData.userLandBlock = UserLandService.instance.findLandblock(userId);
        userData.userLandBlockBattle = UserLandService.instance.findLandBlockBattle(userId);
        userData.vehicleTech = VehicleTechService.instance.getVehicleTech(userId);

        userData.heros = HeroService.instance.getUserHeros(userId);
        userData.heroOfficer = HeroService.instance.getHeroOfficer(userId);
        userData.heroRecruit = HeroService.instance.getHeroRecruit(userId);
        userData.heroSkills = HeroService.instance.getUserHeroSkills(userId);
        userData.heroActiveSkills = HeroService.instance.getUserHeroActiveSkills(userId);

        userData.zombiePetHospital = ZombiePetService.instance.getZombiePetHospital(userId);
        userData.zombiePets = ZombiePetService.instance.getZombiePets(userId);
        userData.zombiePetSkills = ZombiePetService.instance.getZombiePetSkills(userId);
        userData.zombiePetExporeRewards = ZombiePetService.instance.getZombiePetExporeRewards(userId);
        userData.zombieTech = ZombiePetService.instance.storageManager.getCross(ZombieTech.class, userId);

        userData.userRefugee = RefugeeService.instance.findRefugee(userId);
        userData.defenceTowerTech = DefenceTowerService.instance.getDefenceTowerTech(userId);

        userData.battleStat = UserStatisticService.instance.getBattleStatByUid(userId);
        userData.powerStat = UserStatisticService.instance.getPowerStatByUid(userId);
        userData.openFunction = AccountService.instance.findUserOpenFunction(userId);
        userData.userHighEnergeOre = FarmService.instance.getUserHighEnergeOre(userId);
        userData.castleUpgrades = CastleUpgradeActivityService.instance.findInfos(userId);
        userData.fadeCards = FadeCardService.instance.getFadeCardInfoList(userId);
        userData.diamonds = EquipService.instance.findDiamondsByOwnerId(userId);
        userData.userBindEmail = UserBindEmailService.instance.findEmail(userId);
        userData.slaughterCarnivals = SlaughterCarnivalActivityService.instance.findUserSlaughterList(userId);
        userData.followCamels = FollowCamelService.instance.findFollowList(userId);
        userData.userInfoAf = AccountExtService.instance.findById(UserInfoAf.class, userId);
        userData.luckyDraws = storageManager.query(UserLuckyDrawActivity.class, userId);
        userData.accumulatePaymentItems = storageManager.query(UserAccumulatePaymentItemActivity.class, userId);
        userData.continuePays = ContinuePayService.instance.findContinuePayActs(userId);
        userData.continueAccPays = ContinuePayService.instance.findContinueAccPayActs(userId);
        userData.userTowerDefence = TowerDefenceService.instance.findTowerDefence(userId);
        userData.userTowerDefenceLevels = TowerDefenceService.instance.findTowerDefenceLevels(userId);
        userData.firstPays = UserFirstPayService.instance.findFirstPays(userId);
        userData.userFirstRecord = AccountService.instance.findUserFirstRecord(userId);
        userData.userPushCallback = SystemPushNotificationService.instance.getUserPushCallback(userId);
        userData.userInCityTDInfo = InCityTDService.instance.findById(userId);
        userData.userChristmasGifts = ActivityService.instance.findByOwnerId(UserChristmasGiftActivity.class, userId);
        userData.ordnanceShop = TowerDefenceService.instance.findEndlessOrdnanceShop(userId);
        userData.battlePassActivity = storageManager.query(UserBattlePassActivity.class, userId);
        userData.battlePassTask = storageManager.query(UserBattlePassTask.class, userId);
        userData.stageTaskRecords = UserStageTaskService.instance.findStageTaskRecords(userId);
        userData.stageTaskNews = UserStageTaskService.instance.findStageTaskNews(userId);
        userData.newBattlePassActivity = storageManager.query(UserNewBattlePassActivity.class, userId);
        userData.newBattlePassTask = storageManager.query(UserNewBattlePassTask.class, userId);
        userData.userInCityWarList = storageManager.query(UserIncityWarActivity.class, userId);
        userData.userInCityWarBattleLog = storageManager.query(UserInCitywarActivityBattleLog.class, userId);
        userData.pveInfo = NpcService.instance.getUserPveInfo(userId);
        userData.rankBoardDailyRewardInfo = RankBoardDailyRewardService.instance.findByUserId(userId);
        userData.paymentRefunds = PaymentRefundService.instance.findRefundList(userId);
        userData.incityWarCoreChip = InCityWarActivityService.instance.findOrCreateUserIncityWarCoreChip(userId, false);
        if (userData.incityWarCoreChip != null) {
            userData.incityWarEnhanceChipList = InCityWarActivityService.instance.findOrInitUserIncityWarEnhanceChipList(userId, false);
        }
        userData.titans = TitanService.instance.getTitans(userId);
        userData.titanSkills = TitanService.instance.queryTitanSkills(userId);
        userData.titanSkins = TitanService.instance.getTitanSkins(userId);
        userData.titanEquips = TitanService.instance.getEquips(userId);
        userData.titanEquipParts = TitanService.instance.getEquipParts(userId);
        userData.titanEquipSkills = TitanService.instance.getEquipSkills(userId);

        userData.fighters = FighterService.instance.getFighters(userId);
        userData.fighterSkills = FighterService.instance.getFighterSkills(userId);
        userData.newLotteryData = NewLotteryActivityService.instance.queryCurrentNewLotteryEntry(userId);
        userData.userPowerImproveActRank = storageManager.query(UserPowerImproveActRank.class, userId);
        userData.powerRecord = UserStatisticService.instance.getPowerRecordByUid(userId);
        userData.userAOZCoinLog = PaymentService.instance.findUserFlameLogs(userId);
        userData.paymentRefundAOZCoins = PaymentRefundAOZCoinService.instance.findRefundList(userId);
        userData.noviceGuidanceStatusDatas = NoviceGuidanceStatusService.instance.findUserNoviceGuideDataByUserId(userId);
        userData.safeCode = UserSafeCodeService.instance.findSafeCode(userId);
        userData.uraniumCardInfo = UraniumCardService.instance.getUraniumCardInfo(userId);
        userData.valleyWarItems = ValleyWarService.instance.findValleyWarItem(userId);
        userData.valleyWarShop = ValleyWarService.instance.findValleyWarShop(userId);
        userData.valleyWarInspireUsers = ValleyWarService.instance.findValleyWarInspireUser(userId);
        userData.userWorldMissionInfoList = WorldStageService.instance.getUserWorldMissionInfos(userId);
        userData.valleyWarDonateUsers = ValleyWarService.instance.findDonateUserByUserId(userId);
        userData.valleyWarUserScores = ValleyWarService.instance.findUserScoresByUserId(userId);
        userData.decorateBuildings = DecorateService.instance.getDecorateBuildings(userId);
        userData.decorateItems = DecorateService.instance.getDecorateItems(userId);
        userData.decorateChrisTreeUsers = DecorateChrisTreeActivityManager.instance.getDecorateChrisTreeUsers(userId);
        userData.userUpdateVersionActivityList = UpdateVersionActivityService.instance.getUserUpdateVersionActList(userId);
        userData.userMiniGame = UserMiniGameService.instance.getUserMineGame(userId);
        userData.userAcClLineActs = AcClActivityService.instance.getUserConnectLines(userId);
        userData.userAcClTaskActs = AcClActivityService.instance.getUserConnectTasks(userId);
        userData.userAcCumuLoginActs = AcCumuLoginActivityService.instance.getUserActs(userId);
        userData.userActCollectionDatas = ActCollectionService.instance.queryUserActs(userId);
        userData.userCollectHeroActs = CollectHeroActivityService.instance.getUserCollectHeroActList(userId);
        userData.userCollectHeroActTasks = CollectHeroActivityService.instance.getUserCollectHeroActTaskList(userId);
        userData.userPopularityNew = PopularityService.instance.getUserPopularityNew(userId);
        userData.userPopularityRewards = PopularityService.instance.getUserPopularityRewards(userId);
        userData.userMainCityBPActInfos = MainCityBPActivityService.instance.findActInfos(userId);
        userData.userNewMiniGame = UserNewMiniGameService.instance.findUserNewMiniGame(userId);
        userData.userDevice = UserDeviceService.instance.findUserDevice(userId);
        userData.userDevicePools = UserDeviceService.instance.findPools(userId);
        userData.userDeviceXps = UserDeviceXpService.instance.findDeviceXps(userId);
        userData.userCityCode = UserCityCodeService.instance.findUserCity(userId);
        userData.userCityCodePools = UserCityCodeService.instance.findPools(userId);
        userData.userCityCodeXps = UserCityCodeXpService.instance.findCityCodeXps(userId);
        userData.userUnrivaledTalents = UserNewMiniGameService.instance.findUserUnrivaledTalent(userId);
        userData.userUnrivaledEmergencyEvent = UserNewMiniGameService.instance.getAndRefreshUserUnrivaledEmergencyEvent(userId);
        return userData;
    }

    public void importData(UserData userData) {
        saveUserData(userData);
        importData(userData, true);
    }

    public boolean checkTransfer(UserInfo userInfo, boolean crossCN) {
        Assertion.isFalse(Time.nowInt() - userInfo.getCreateTime() > GlobalConf.instance.getTransferServerTime(), RPCErrorType.ErrorOldUserToTransfer,
                "can not transfer server, user %d create time %d exceed %d %d ", userInfo.getId(), userInfo.getCreateTime(), Time.nowInt(), GlobalConf.instance.getTransferServerTime());

        if (userInfo.hasAlliance()) {
            AllianceMember member = AllianceService.instance.getAllianceMember(userInfo.getAllianceId(), userInfo.getId());
            Assertion.isFalse(member != null && member.getRank() == ConstantConfig.alliance_member_rank5, RPCErrorType.ErrorDataError, "can not transfer server, user %d is alliance leader", userInfo
                    .getId());
        }
        int cityLevel = CityService.instance.getCityLevel(userInfo.getId());
        Assertion.isFalse(cityLevel > GlobalConf.instance.getTransferServerLevelLimit(), RPCErrorType.ErrorDataError, "can not transfer server, user %d city level", userInfo.getId());

        long resCount = 0;
        boolean paid = PaymentService.instance.hasPaid(userInfo.getId());
        if (crossCN) {
        	 for (GlobalType gt : GlobalType.getFoodWoodStoneIronGTMap().keySet()) {
                 resCount += userInfo.getTotalRes(gt) * FarmPointConfManager.getInstance().getResourceLoadRate(gt.id());
             }
        } else {
            resCount = getAllResCount(userInfo);
        }
        LoggerService.debug("resCount : " + resCount + "  ,  user " + userInfo.getId() + "   is paid :" + paid);

        if (paid) {
            Assertion.isTrue(resCount <= GlobalConf.instance.getTransferResourceLimit(), RPCErrorType.ErrorPaidTransferServerResourceLimit, "can not transfer server, user %d resource %d", userInfo
                    .getId(), resCount);
        } else {
            Assertion.isTrue(resCount <= GlobalConf.instance.getTransferResourceLimitNoPaid(), RPCErrorType.ErrorNoPaidTransferServerResourceLimit, "can not transfer server, user %d resource %d",
                    userInfo.getId(), resCount);
        }

        List<TroopInfo> troops = TroopService.instance.getTroopInfoList(userInfo.getId());
        for (TroopInfo troop : troops) {
            Assertion.isFalse(troop.getStatus() == TroopStatus.battle || troop.getStatus() == TroopStatus.waitingAttack, RPCErrorType.ErrorDataError, "can not transfer server, user %d in battle",
                    userInfo.getId());
            if (!TroopService.instance.isWithdraw(troop)) {
                boolean troopInAllianceAction = troop.getMarchType() == MarchType.reinforce || troop.getMarchType() == MarchType.transport || troop.getMarchType() == MarchType.rally || troop
                        .getMarchType() == MarchType.joinRally;
                Assertion.isFalse(troopInAllianceAction, RPCErrorType.ErrorDataError, "can not transfer server, user %d in alliance action", userInfo.getId());
            }
        }

        Assertion.isTrue(SlaughterCarnivalActivityService.instance.canJumpServer(userInfo.getId()), RPCErrorType.ErrorJumpSlaughterCarnival,
                "user %d slaughter carnival has soldiers", userInfo.getId());

        return true;
    }

    public void clearUserData(UserData userData) {
        saveUserData(userData);
        UserInfo userInfo = userData.userInfo;
        long userId = userInfo.getId();
        ScheduleEventManager.instance.clearUserSchedule(userId);

        if (userInfo.hasAlliance()) {
            UserDonateLogService.instance.leaveAlliance(userInfo.getAllianceId(), userId);
            UserPrayerDonateLogService.instance.leaveAlliance(userInfo.getAllianceId(), userId);

            AllianceMember member = AllianceService.instance.getAllianceMember(userInfo.getAllianceId(), userId);
            if (member != null && member.getRank() < ConstantConfig.alliance_member_rank5) {
                AllianceService.instance.leaveAlliance(member);
            }
            AllianceGroupService.instance.leaveAlliance(userInfo.getAllianceId(), userInfo.getId());
        }
        List<CycleGroupActRankBoard> cycleGroupActRankBoards = storageManager.query(CycleGroupActRankBoard.class, userId);
        for (CycleGroupActRankBoard rank : cycleGroupActRankBoards) {
            storageManager.delete(rank);
        }

        MailService.instance.clearUserAllMails(userInfo);
        UserInfo user = AccountService.instance.getUserInfo(userId);
        if (user != null) {
            WorldUser worldUser = WorldUserManager.getInstance().getUserWrite(user.getId());
            Assertion.isFalse(WorldUserManager.getInstance().hasBattleTroop(worldUser.getId()), RPCErrorType.ErrorDataError, "user %d has troop in battle, not allowed to recall", user.getId());
            TroopService.instance.safeRemoveTroops(user.getId());
            worldUser.delete();
            MapNode cityNode = MapNodeManager.getInstance().getMapNodeWrite(user.getCityNodeId());
            cityNode.delete();
        }

        List<OfflineMsg> noticeInfo = OfflineMsgService.instance.findByUserId(userId);
        for (OfflineMsg msg : noticeInfo) {
            OfflineMsgService.instance.delete(msg);
        }
        RankingManager.instance.removeUserRanks(userId);
        OpenPowerImproveActivityManager.instance.removeUserRanks(userId);
        CycleRankBoardService.instance.clearRank(userId);
        TopicFollowerManager.instance.removeUser(userId);
        storageManager.delete(userData.academyTech);
        storageManager.delete(userData.army);
        for (Building building : userData.buildings) {
            storageManager.delete(building);
        }
        for (CityBuff buff : userData.cityBuffs) {
            storageManager.delete(buff);
        }
        for (EquipInfo equip : userData.equipInfos) {
            storageManager.delete(equip);
        }
        for (ItemInfo itemInfo : userData.itemInfo) {
            storageManager.delete(itemInfo);
        }
        for (MaterialInfo materialInfo : userData.materialInfo) {
            storageManager.delete(materialInfo);
        }

        for (DiamondInfo diamondInfo : userData.diamonds) {
            storageManager.delete(diamondInfo);
        }
        if (userData.monthCardInfo != null) {
            storageManager.delete(userData.monthCardInfo);
        }
        storageManager.delete(userData.onlineReward);
        if(userData.userCumulativeLoginActivity!=null){
            storageManager.delete(userData.userCumulativeLoginActivity);
        }
        for (PaymentRecord paymentRecord : userData.paymentRecords) {
            storageManager.delete(paymentRecord);
        }
        for (UserTask task : userData.tasks) {
            storageManager.delete(task);
        }

        for (UserInvitee invitee : userData.invitees) {
            storageManager.delete(invitee);
        }

        storageManager.delete(userData.tutorialInfo);
        storageManager.delete(userData.userIcon);
        storageManager.delete(userData.userLand);
        storageManager.delete(userData.userLandBlock);
        storageManager.delete(userData.userLandBlockBattle);
        storageManager.delete(userData.userInfo);
        storageManager.delete(userData.userSwitch);
        storageManager.delete(userData.userTech);
        storageManager.delete(userData.vip);
        storageManager.delete(userData.wallInfo);
        storageManager.delete(userData.userInfoExt);
        storageManager.delete(userData.vehicleTech);
        if (userData.bindPhone != null) {
            storageManager.delete(userData.bindPhone);
        }

        if (userData.inviteInfo != null) {
            storageManager.delete(userData.inviteInfo);
        }
        WorshipUser worshipUser = WorshipService.instance.findWorshipUser(userId);
        if (worshipUser != null) {
            storageManager.delete(worshipUser);
        }
        List<UserTag> tags = UserTagService.instance.findUserTags(userId);
        for (UserTag tag : tags) {
            storageManager.delete(tag);
        }

        List<TopicFollow> follows = ChatService.instance.findTopicFollowByUserId(userId);
        for (TopicFollow follow : follows) {
            storageManager.delete(follow);
        }

        for (UserReviewPop pop : userData.userReviewPops) {
            storageManager.delete(pop);
        }
        if (userData.seaShop != null)
            storageManager.delete(userData.seaShop);

        if (userData.donateLog != null)
            storageManager.delete(userData.donateLog);

        if (userData.drawInfo != null)
            storageManager.delete(userData.drawInfo);

        storageManager.getMysqlStorageProvider().getDbTool().getJdbcTemplate().update("delete from login_record where user_id=?", new Object[] { userData.userInfo.getId() });

        storageManager.getMysqlStorageProvider().getDbTool().getJdbcTemplate().update("delete from appsflyer_info where user_id=?", new Object[] { userData.userInfo.getId() });

        storageManager.getMysqlStorageProvider().getDbTool().getJdbcTemplate().update("delete from talkingdata where user_id=?", new Object[] { userData.userInfo.getId() });

        for (UserBadgeItem badgeItem : userData.badgeItems) {
            storageManager.delete(badgeItem);
        }
        for (UserBadgeBuff badgeBuff : userData.badgeBuffs) {
            storageManager.delete(badgeBuff);
        }
        if (userData.pet != null) {
            storageManager.delete(userData.pet);
        }
        if (userData.petSkills != null) {
            for (PetSkill petSkill : userData.petSkills) {
                storageManager.delete(petSkill);
            }
        }
        for (UserOpenServerActivityFlag flag : userData.openSvrFlags) {
            storageManager.delete(flag);
        }
        for (UserOpenServerActivityStar star : userData.openSvrStars) {
            storageManager.delete(star);
        }
        if (userData.marketData != null) {
            storageManager.delete(userData.marketData);
        }
        for (UserOpenFundActivity fund : userData.openSvrFunds) {
            storageManager.delete(fund);
        }
        for (UserOpenWishActivity wish : userData.openSvrWishs) {
            storageManager.delete(wish);
        }
        for (UserPveChapter chapter : userData.pveChapters) {
            storageManager.delete(chapter);
        }

        if (userData.tutorialLogs != null) {
            for (TutorialLog log : userData.tutorialLogs) {
                storageManager.delete(log);
            }
        }
        if (userData.shopin != null) {
            storageManager.delete(userData.shopin);
        }

        if (userData.bindCard != null) {
            storageManager.delete(userData.bindCard);
        }
        for (UserOpenCustomActivity cus : userData.openSvrCustoms) {
            storageManager.delete(cus);
        }
        if (userData.stageTasks != null) {
            for (UserStageTask s : userData.stageTasks) {
                storageManager.delete(s);
            }
        }

        if (userData.achieves != null) {
            for (UserAchieve ach : userData.achieves) {
                storageManager.delete(ach);
            }
        }

        if (userData.weekCards != null) {
            for (WeekCardInfo c : userData.weekCards) {
                storageManager.delete(c);
            }
        }

        if (userData.bindChannels != null) {
            for (UserBindChannel bc : userData.bindChannels) {
                storageManager.delete(bc);
            }
        }

        if (userData.mainCityLevelTimes != null) {
            for (MainCityLevelTime t : userData.mainCityLevelTimes) {
                storageManager.delete(t);
            }
        }

        if (userData.heros != null) {
            for (HeroInfo h : userData.heros) {
                storageManager.delete(h);
            }
        }

        if (userData.heroOfficer != null) {
            storageManager.delete(userData.heroOfficer);
        }

        if (userData.heroRecruit != null) {
            storageManager.delete(userData.heroRecruit);
        }

        if (userData.heroSkills != null) {
            for (HeroSkillInfo h : userData.heroSkills) {
                storageManager.delete(h);
            }
        }

        if (userData.heroActiveSkills != null) {
            for (HeroActiveSkill h : userData.heroActiveSkills) {
                storageManager.delete(h);
            }
        }

        if (userData.zombiePetHospital != null) {
            storageManager.delete(userData.zombiePetHospital);
        }

        if(userData.zombieTech != null){
            storageManager.delete(userData.zombieTech);
        }

        if (userData.zombiePets != null) {
            for (ZombiePet p : userData.zombiePets) {
                storageManager.delete(p);
            }
        }

        deleteEntryArray(userData.zombiePetSkills);

        if (userData.zombiePetExporeRewards != null) {
            for (ZombiePetExporeReward r : userData.zombiePetExporeRewards) {
                storageManager.delete(r);
            }
        }

        if (userData.userRefugee != null) {
            storageManager.delete(userData.userRefugee);
        }

        if (userData.defenceTowerTech != null) {
            storageManager.delete(userData.defenceTowerTech);
        }

        if (userData.battleStat != null) {
            this.storageManager.delete(userData.battleStat);
        }
        if (userData.powerStat != null) {
            this.storageManager.delete(userData.powerStat);
        }

        if (userData.openPowerTasks != null) {
            for (UserOpenPowerActTask tsk : userData.openPowerTasks) {
                storageManager.delete(tsk);
            }
        }

        if (userData.openFunction != null) {
            storageManager.delete(userData.openFunction);
        }

        if (userData.userHighEnergeOre != null) {
            storageManager.delete(userData.userHighEnergeOre);
        }

        if (userData.castleUpgrades != null) {
            for (UserCastleUpgradeActivity f : userData.castleUpgrades) {
                storageManager.delete(f);
            }
        }

        if (userData.fadeCards != null) {
            for (FadeCardInfo f : userData.fadeCards) {
                storageManager.delete(f);
            }
        }

        if (userData.followCamels != null) {
            for (UserFollowCamelActivity f : userData.followCamels) {
                storageManager.delete(f);
            }
        }

        if (userData.userBindEmail != null) {
            storageManager.delete(userData.userBindEmail);
        }

        if (userData.slaughterCarnivals != null) {
            for (UserSlaughterCarnivalActivity slaughter : userData.slaughterCarnivals) {
                storageManager.delete(slaughter);
            }
        }

        if (userData.userInfoAf != null) {
            storageManager.delete(userData.userInfoAf);
        }

        if (userData.continuePays != null) {
            for (UserContinuePayActivity continuePay : userData.continuePays) {
                this.storageManager.delete(continuePay);
            }
        }
        if (userData.continueAccPays != null) {
            for (UserContinueAccPayActivity continueAccPay : userData.continueAccPays) {
                this.storageManager.delete(continueAccPay);
            }
        }
        if (userData.firstPays != null) {
            for (UserFirstPayActivity firstPay : userData.firstPays) {
                this.storageManager.delete(firstPay);
            }
        }
        deleteEntryArray(userData.luckyDraws);
        deleteEntryArray(userData.accumulatePaymentItems);

        if (userData.userTowerDefence != null) {
            storageManager.delete(userData.userTowerDefence);
        }
        deleteEntryArray(userData.userTowerDefenceLevels);
        if (userData.userFirstRecord != null) {
            storageManager.delete(userData.userFirstRecord);
        }
        if (userData.userPushCallback != null) {
            storageManager.delete(userData.userPushCallback);
        }
        if(userData.userInCityTDInfo != null){
            storageManager.delete(userData.userInCityTDInfo);
        }

        deleteEntryArray(userData.userChristmasGifts);
        if(userData.ordnanceShop != null){
            storageManager.delete(userData.ordnanceShop);
        }
        deleteEntryArray(userData.battlePassActivity);
        deleteEntryArray(userData.battlePassTask);

        if (userData.stageTaskRecords != null) {
            for(UserStageTaskRecord r:userData.stageTaskRecords){
                storageManager.delete(r);
            }
        }

        if (userData.stageTaskNews != null) {
            for (UserStageTaskNew s : userData.stageTaskNews) {
                storageManager.delete(s);
            }
        }
        deleteEntryArray(userData.newBattlePassActivity);
        deleteEntryArray(userData.newBattlePassTask);
        deleteEntryArray(userData.userInCityWarBattleLog);
        deleteEntryArray(userData.userInCityWarList);

        if (userData.pveInfo != null) {
            storageManager.delete(userData.pveInfo);
        }
        if(userData.rankBoardDailyRewardInfo != null) {
            storageManager.delete(userData.rankBoardDailyRewardInfo);
        }

        deleteEntryArray(userData.paymentRefunds);

        deleteEntryArray(userData.incityWarEnhanceChipList);

        if(userData.incityWarCoreChip!=null){
            storageManager.delete(userData.incityWarCoreChip);
        }

        if (userData.titans != null) {
            for (Titan t : userData.titans) {
                storageManager.delete(t);
            }
        }

        if (userData.titanSkills != null) {
            for (TitanSkill t : userData.titanSkills) {
                storageManager.delete(t);
            }
        }

        if (userData.titanSkins != null) {
            for (TitanSkin t : userData.titanSkins) {
                storageManager.delete(t);
            }
        }

        if (userData.titanEquips != null) {
            for (TitanEquip t : userData.titanEquips) {
                storageManager.delete(t);
            }
        }

        if (userData.titanEquipParts != null) {
            for (TitanEquipPart t : userData.titanEquipParts) {
                storageManager.delete(t);
            }
        }

        if (userData.titanEquipSkills != null) {
            for (TitanEquipSkill t : userData.titanEquipSkills) {
                storageManager.delete(t);
            }
        }

        if (userData.fighters != null) {
            for (Fighter t : userData.fighters) {
                storageManager.delete(t);
            }
        }

        if (userData.fighterSkills != null) {
            for (FighterSkill t : userData.fighterSkills) {
                storageManager.delete(t);
            }
        }

        if (userData.newLotteryData != null) {
            storageManager.delete(userData.newLotteryData);
        }

        deleteEntryArray(userData.userPowerImproveActRank);
        if (userData.powerRecord != null) {
            this.storageManager.delete(userData.powerRecord);
        }
        deleteEntryArray(userData.userAOZCoinLog);
        deleteEntryArray(userData.paymentRefundAOZCoins);
        deleteEntryArray(userData.noviceGuidanceStatusDatas);
        if (userData.safeCode != null) {
            storageManager.delete(userData.safeCode);
        }
        if (userData.uraniumCardInfo != null) {
            this.storageManager.delete(userData.uraniumCardInfo);
        }
        deleteEntryArray(userData.valleyWarItems);
        deleteEntryArray(userData.valleyWarInspireUsers);
        deleteEntryArray(userData.valleyWarDonateUsers);
        deleteEntryArray(userData.valleyWarUserScores);
        deleteEntryArray(userData.decorateBuildings);
        deleteEntryArray(userData.decorateItems);
        deleteEntryArray(userData.decorateChrisTreeUsers);
        if (userData.valleyWarShop != null) {
            this.storageManager.delete(userData.valleyWarShop);
        }
        deleteEntryArray(userData.userUpdateVersionActivityList);
        deleteEntryArray(userData.userWorldMissionInfoList);
        if (userData.userMiniGame != null) {
            storageManager.delete(userData.userMiniGame);
        }
        deleteEntryArray(userData.userActCollectionDatas);
        deleteEntryArray(userData.userAcCumuLoginActs);
        deleteEntryArray(userData.userAcClTaskActs);
        deleteEntryArray(userData.userAcClLineActs);
        deleteEntryArray(userData.userCollectHeroActs);
        deleteEntryArray(userData.userCollectHeroActTasks);
        storageManager.delete(userData.army);
        deleteEntryArray(userData.userMainCityBPActInfos);
        deleteEntryArray(userData.userPopularityNew);
        deleteEntryArray(userData.userPopularityRewards);
        if (userData.userNewMiniGame != null) {
            storageManager.delete(userData.userNewMiniGame);
        }
        if (userData.userDevice != null) {
            storageManager.delete(userData.userDevice);
        }
        if (userData.userDevicePools != null) {
            for (UserDevicePool p : userData.userDevicePools) {
                storageManager.delete(p);
            }
        }
        if (userData.userDeviceXps != null) {
            for (UserDeviceXp x : userData.userDeviceXps) {
                this.storageManager.delete(x);
            }
        }
        if (userData.userCityCode != null) {
            storageManager.delete(userData.userCityCode);
        }
        deleteEntryArray(userData.userCityCodePools);
        deleteEntryArray(userData.userCityCodeXps);
        deleteEntryArray(userData.userUnrivaledTalents);
        if (userData.userUnrivaledEmergencyEvent != null) {
            storageManager.delete(userData.userUnrivaledEmergencyEvent);
        }
    }

    private <T extends EntryObject> void deleteEntryArray(List<T> entryArray) {
        if (entryArray != null) {
            for (EntryObject entry : entryArray) {
                storageManager.delete(entry);
            }
        }
    }

    public void transferInServer(String userDataStr) {
        try {
            BASE64Decoder decoder = new BASE64Decoder();
            byte[] userDataBytes = decoder.decodeBuffer(userDataStr);
            ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(userDataBytes);
            ObjectInputStream out = new ObjectInputStream(byteArrayInputStream);
            UserData userData = (UserData) out.readObject();
            importData(userData);

            this.storageManager.getMysqlStorageProvider().getDbTool().getJdbcTemplate().update("insert into transfer_log" + "(user_id, time, type, server_id) value(?, ?, ?, ?)", new Object[]{
                    userData.userInfo.getId(), Time.nowInt(), 1, userData.userInfo.getServerId()});
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private long getAllResCount(UserInfo user) {
        long count = 0;
        for (GlobalType gt : GlobalType.getFoodWoodStoneIronGTMap().keySet()) {
            count += user.getTotalRes(gt);
        }

        List<ItemInfo> items = ItemService.instance.findByOwnerId(ItemInfo.class, user.getId());
        LoggerService.debug("count {} user.getWood() {} user.getFood() {}", count, user.getOil(), user.getFood());

        for (ItemInfo item : items) {
            if (item.getGid() == GlobalType.itemFoodPack.id() || item.getGid() == GlobalType.itemOilPack.id() || item.getGid() == GlobalType.itemIronPack.id() || item.getGid() == GlobalType.itemRareEarthPack.id()) {
                ItemLevelConf conf = ItemConfManager.getInstance().getItemLevelConf(item.getGid(), item.getLevel());
                String effs = conf.getEffectValue2().replace(";", ",");
                Map<Integer, Integer> rewards = GameUtility.convertListStringToMap(effs);
                for (Entry<Integer, Integer> ent : rewards.entrySet()) {
                    if (GlobalType.getFoodWoodStoneIronGTMap().containsValue(ent.getKey())) {
                        LoggerService.debug("count {} item getGid() {} item count {} ent.getValue() {} ent.getKey()", count, item.getGid(), item.getCount(), ent.getValue(), ent.getKey());
                        count += item.getCount() * ent.getValue();
                    }
                }
            }
        }
        return count;
    }

    public void transferToServer(final long userId, final int serverId, long moveTo) {
        transferToServer(userId, serverId, moveTo, false);
    }

    public void transferToServer(final long userId, final int serverId, long moveTo, boolean gmJump) {
        try {
            UserInfo user = AccountService.instance.getUserInfo(userId);
            MapNodeManager.getInstance().lockNode(user.getCityNodeId());
            final WorldUser worldUser = WorldUserManager.getInstance().getUserWrite(userId);
            List<UserBindChannel> bindChannels = AccountService.instance.getBindChannel(user.getId());
            if (bindChannels.size() > 0) {
                for (UserBindChannel bindChannel : bindChannels) {
                    Set<Long> bindUserIds = Sets.newHashSet();
                    RPCSSOGetAuthKey.Response response = SSOService.instance.getUserAuthKey(user.getId(), bindChannel.getChannel(), bindChannel.getChannelUid(),
                            serverId, null, null);
                    if (response != null && response.users != null) {
                        for (ViewUserSimple view : response.users) {
                            bindUserIds.add(view.id);
                        }
                    }
                    Assertion.isFalse(bindUserIds.size() >= 2, RPCErrorType.ErrorTooManyChannelBindInTargetServer,
                            "can not transfer server, user %d ErrorTooManyChannelBind in server %d", user.getId(), serverId);
                }
            }
            UserBindEmail email = UserBindEmailService.instance.findEmail(userId);
            if (email != null && email.hasBind()) {
                int bindEmailCnt = GSService.instance.getBindEmailCnt(userId, serverId, email.getEmailAddr());
                Assertion.isTrue(bindEmailCnt < GlobalConf.instance.getEmailMaxNum(), RPCErrorType.ErrorBindMailLimitTransferServer,
                        "user %d server %d bind email too many", user.getId(), serverId);
            }

            if (!gmJump) {
                int sourceGroupId = GSService.instance.getGroup(ConstantConfig.server_id);
                int targetGroupId = GSService.instance.getGroup(serverId);
                //                boolean isCNUser = AccountService.instance.isCNUser(userId);
                //                boolean isVNUser = AccountService.instance.isVNUser(userId);
                //                boolean blockUserToUS = (isVNUser || isCNUser) && sourceGroupId == 0;

                boolean crossGroup = sourceGroupId != targetGroupId;// || blockUserToUS;
                //                boolean isBlockServer = sourceGroupId != targetGroupId && (sourceGroupId == 3 || targetGroupId == 3); // taiqi隔离服
                //                Assertion.isFalse(isBlockServer || (crossGroup && PaymentService.instance.getPaidAmount(userId) < 99.99f), RPCErrorType.ErrorOverloadToTransfer,
                //                        "can not transfer server, user %d is in cn group", user.getId());
                Assertion.isFalse(crossGroup, RPCErrorType.ErrorOverloadToTransfer, "can not transfer server, user %d , sourceGroupId=%d, targetGroupId=%d", user.getId(), sourceGroupId, targetGroupId);
//                int sourceBundleGroup = GSService.instance.getBundleGroup(ConstantConfig.server_id);
//                int targetBundleGroup = GSService.instance.getBundleGroup(serverId);
//                Assertion.isTrue(sourceBundleGroup == targetBundleGroup, RPCErrorType.ErrorOverloadToTransfer,
//                        "can not transfer server, user %d, sourceBundleGroup=%d, targetBundleGroup=%d", user.getId(), sourceBundleGroup, targetBundleGroup);

                checkTransfer(user, crossGroup);
            }
            MailService.instance.rewardUserAllMails(user);
            UserInfoExt ext = AccountExtService.instance.findUserInfoExt(userId);
            String ip = ext.getIp();
            UserData userData = UserDataService.instance.exportData(userId);
            clearUserData(userData);
            userData.userInfo.setCityNodeId(moveTo);
            userData.userInfo.setServerId(ConstantConfig.server_id);
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            ObjectOutputStream out = new ObjectOutputStream(byteArrayOutputStream);
            out.writeObject(userData);
            out.close();
            BASE64Encoder encoder = new BASE64Encoder();
            String dataStr = encoder.encode(byteArrayOutputStream.toByteArray());
            GSService.instance.transfer(userId, serverId, dataStr);
            this.storageManager.getMysqlStorageProvider().getDbTool().getJdbcTemplate().update("insert into transfer_log" + "(user_id, time, type, server_id) value(?, ?, ?, ?)", new Object[] { userId,
                    Time.nowInt(), 0, serverId });
            final IoSession ioSession = worldUser.getSession();
            ScheduleEventManager.instance.submit(new ScheduleEvent() {
                @Override
                public void exec() {
                    SSOService.instance.transferServer(userId, serverId, ip);
                    ResponseMessage ret = new RPCSync.Response();
                    ret.error = RPCErrorType.ErrorNeedLogin.id();
                    ret.success = false;
                    ioSession.write(ret);
                    WorldUserManager.getInstance().delete(worldUser);
                    GameStorageManager.getInstance().getMysqlStorageProvider().clearUser(userId);
                }
            });
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private void saveUserData(UserData userData) {
        try {
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            ObjectOutputStream out = new ObjectOutputStream(byteArrayOutputStream);
            out.writeObject(userData);
            out.close();
            BASE64Encoder encoder = new BASE64Encoder();
            String dataStr = encoder.encode(byteArrayOutputStream.toByteArray());
            storageManager.getMysqlStorageProvider().getDbTool().getJdbcTemplate().update("insert into user_data(user_id, timestamp, data) value(?,?,?)", new Object[] { userData.userInfo.getId(), Time
                    .nowLong(), dataStr });
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public void importData(UserData userData, boolean createNewId) {
        if (!createNewId) {
            clearUserData(userData);
        }

        userData.userInfo.setFromServerId(ConstantConfig.server_id);
        storageManager.getDbTool().save(userData.academyTech);
        storageManager.getDbTool().save(userData.army);
        for (Building building : userData.buildings) {
            if (createNewId) {
                building.setEntryObjectId(0);
            }
            storageManager.getDbTool().save(building);
            if (building.isContruct() || building.isDemolishing() || building.isProducing() || building.isUpgrade()) {
                ScheduleEvent event = new FinishBuildingEvent(building.getUserId(), building.getId(), building.getFinishTime(), building.getStatus());
                ScheduleEventManager.instance.submit(event);
            }
        }
        for (CityBuff buff : userData.cityBuffs) {
            if (createNewId) {
                buff.setEntryObjectId(0);
            }

            storageManager.getDbTool().save(buff);
            ScheduleEventManager.instance.submit(new FinishCityBuffEvent(buff.getUserId(), buff.getGid(), buff.getExpireTime()));
            CityBuffService.instance.startFinishProtectCityOfflineEvent(buff);
            OfflineMsgODManager.tryPushCreateBuffExpireMsg(buff.getUserId(), buff.getGid(), buff.getExpireTime());
        }
        for (ItemInfo itemInfo : userData.itemInfo) {
            if (createNewId) {
                itemInfo.setEntryObjectId(0);
            }
            storageManager.getDbTool().save(itemInfo);
        }
        for (MaterialInfo materialInfo : userData.materialInfo) {
            if (createNewId) {
                materialInfo.setEntryObjectId(0);
            }
            storageManager.getDbTool().save(materialInfo);
        }

        for (DiamondInfo diamondInfo : userData.diamonds) {
            if (createNewId) {
                diamondInfo.setEntryObjectId(0);
            }
            storageManager.getDbTool().save(diamondInfo);
        }
        if (userData.monthCardInfo != null) {
            storageManager.getDbTool().save(userData.monthCardInfo);
        }

        if (userData.badgeItems != null) {
            for (UserBadgeItem badgeItem : userData.badgeItems) {
                if (createNewId) {
                    badgeItem.setEntryObjectId(0);
                }
                storageManager.getDbTool().save(badgeItem);
            }
        }
        if (userData.badgeBuffs != null) {
            for (UserBadgeBuff badgeBuff : userData.badgeBuffs) {
                if (createNewId) {
                    badgeBuff.setEntryObjectId(0);
                }
                storageManager.getDbTool().save(badgeBuff);
            }
        }

        if (userData.pet != null) {
            userData.pet.setTroopId(0l);
            storageManager.getDbTool().save(userData.pet);
        }

        if (userData.petSkills != null) {
            for (PetSkill petSkill : userData.petSkills) {
                if (createNewId) {
                    petSkill.setEntryObjectId(0);
                }
                storageManager.getDbTool().save(petSkill);
            }
        }

        for (UserOpenServerActivityFlag flag : userData.openSvrFlags) {
            if (createNewId) {
                flag.setEntryObjectId(0);
            }
            storageManager.getDbTool().save(flag);
        }
        for (UserOpenServerActivityStar star : userData.openSvrStars) {
            if (createNewId) {
                star.setEntryObjectId(0);
            }
            storageManager.getDbTool().save(star);
        }
        storageManager.getDbTool().save(userData.onlineReward);


        if(userData.userCumulativeLoginActivity!=null) {
            userData.userCumulativeLoginActivity.setId(0);
            storageManager.getDbTool().save(userData.userCumulativeLoginActivity);
        }
        for (PaymentRecord paymentRecord : userData.paymentRecords) {
            if (createNewId) {
                paymentRecord.setEntryObjectId(0);
            }
            storageManager.getDbTool().save(paymentRecord);
        }
        for (UserTask task : userData.tasks) {
            if (createNewId) {
                task.setEntryObjectId(0);
            }
            storageManager.getDbTool().save(task);
        }

        for (UserInvitee invitee : userData.invitees) {
            if (createNewId) {
                invitee.setEntryObjectId(0);
            }
            storageManager.getDbTool().save(invitee);
        }

        if(userData.tutorialInfo != null){
            userData.tutorialInfo.setFinish(true);
            storageManager.getDbTool().save(userData.tutorialInfo);
        }
        storageManager.getDbTool().save(userData.userIcon);
        storageManager.getDbTool().save(userData.userLand);
        // 检查是否有重名
        boolean duplicateName = false;
        String oldName = userData.userInfo.getName();
        if (!AccountService.instance.uniqueName(userData.userInfo.getId(), userData.userInfo.getName())) {
            duplicateName = true;
            userData.userInfo.setName("Commander" + userData.userInfo.getId());

        }
        storageManager.getDbTool().save(userData.userInfo);
        storageManager.getDbTool().save(userData.userSwitch);

        // 迁服处理装备,特殊处理
        if (createNewId) {
            List<Long> oldWearList = Lists.newArrayList(userData.userTech.getWears());
            List<Long> newWearList = Lists.newArrayList();
            for (EquipInfo equip : userData.equipInfos) {
                boolean needWear = oldWearList.contains(equip.getId());
                equip.setEntryObjectId(0);
                storageManager.getDbTool().save(equip);
                if (needWear) {
                    newWearList.add(equip.getId());
                }
            }

            userData.userTech.setWears(newWearList);
            storageManager.getDbTool().save(userData.userTech);
        } else {
            if (userData.equipInfos != null) {
                for (EquipInfo equip : userData.equipInfos) {
                    storageManager.getDbTool().save(equip);
                }
            }
            storageManager.getDbTool().save(userData.userTech);
        }

        storageManager.getDbTool().save(userData.vip);
        storageManager.getDbTool().save(userData.wallInfo);
        storageManager.getDbTool().save(userData.userInfoExt);
        if (userData.marketData != null) {
            storageManager.getDbTool().save(userData.marketData);
        }
        if (userData.bindPhone != null) {
            storageManager.getDbTool().save(userData.bindPhone);
        }

        if (userData.inviteInfo != null) {
            storageManager.getDbTool().save(userData.inviteInfo);
        }
        for (UserReviewPop pop : userData.userReviewPops) {
            if (createNewId) {
                pop.setEntryObjectId(0);
            }
            storageManager.getDbTool().save(pop);
        }
        if (userData.seaShop != null)
            storageManager.getDbTool().save(userData.seaShop);

        UserInfo userInfo = userData.userInfo;
        long delay = userInfo.getCreateTime() * Time.Second + GlobalConf.instance.getNoviceProtectTime() - Time.nowLong();
        ScheduleEventManager.instance.submit(new FinishNoviceProtectEvent(userInfo.getId(), delay));

        // MapNodeManager.getInstance().syncCityNodeView(userInfo);
        //
        // WorldUser worldUser = new WorldUser();
        // worldUser.setId(userInfo.getId());
        // worldUser.create();
        // WorldUserManager.getInstance().refreshUser(userInfo.getId());

        if (userData.loginRecords != null) {
            for (Map data : userData.loginRecords) {
                storageManager.getDbTool().getJdbcTemplate().update("insert into login_record(user_id, first_login_time, city_level, server_id, login_count, login_date) value(?,?,?,?,?,?)",
                        new Object[] { data.get("user_id"), data.get("first_login_time"), data.get("city_level"), data.get("server_id"), data.get("login_count"), data.get("login_date") });
            }
        }
        if (userData.appsflyerData != null && userData.appsflyerData.size() > 0) {
            Map data = userData.appsflyerData.get(0);
            String installTime = (String) data.get("install_time");
            String mediaSource = (String) data.get("media_source");
            String agency = (String) data.get("agency");
            String platform = (String) data.get("platform");
            String afChannel = (String) data.get("af_channel");
            String appsflyerId = (String) data.get("appsflyer_device_id");
            int timestamp = Integer.parseInt(String.valueOf(data.get("timestamp")));
            storageManager.getDbTool().getJdbcTemplate().update(
                    "insert into appsflyer_info(user_id,appsflyer_device_id,install_time,media_source,agency,platform,af_channel,timestamp) value(?,?,?,?,?,?,?,?)", new Object[] { userInfo.getId(),
                            appsflyerId, installTime, mediaSource, agency, platform, afChannel, timestamp });

        }
        if (userData.talkingData != null && userData.talkingData.size() > 0) {
            Map data = userData.talkingData.get(0);
            String tdid = (String) data.get("tdid");
            String campaign = (String) data.get("campaign");
            String mediaSource = (String) data.get("media_source");
            int timestamp = Integer.parseInt(String.valueOf(data.get("timestamp")));
            storageManager.getDbTool().getJdbcTemplate().update("insert into talkingdata(user_id,tdid,campaign,media_source,timestamp) value(?,?,?,?,?)", new Object[] { userInfo.getId(), tdid,
                    campaign, mediaSource, timestamp });

        }

        importEntryArray(userData.openSvrFunds, createNewId);

        for (UserOpenWishActivity wish : userData.openSvrWishs) {
            if (createNewId) {
                wish.setEntryObjectId(0);
            }
            storageManager.getDbTool().save(wish);
        }

        for (UserPveChapter chapter : userData.pveChapters) {
            if (createNewId) {
                chapter.setEntryObjectId(0);
            }
            storageManager.getDbTool().save(chapter);
        }

        if (userData.tutorialLogs != null) {
            for (TutorialLog log : userData.tutorialLogs) {
                if (createNewId) {
                    log.setEntryObjectId(0);
                }
                storageManager.getDbTool().save(log);
            }
        }
        if (userData.shopin != null) {
            storageManager.getDbTool().save(userData.shopin);
        }

        if (userData.bindCard != null) {
            storageManager.getDbTool().save(userData.bindCard);
        }
        if (userData.openSvrCustoms != null) {
            for (UserOpenCustomActivity cus : userData.openSvrCustoms) {
                if (createNewId) {
                    cus.setEntryObjectId(0);
                }
                storageManager.getDbTool().save(cus);
            }
        }

        if (userData.stageTasks != null) {
            for (UserStageTask s : userData.stageTasks) {
                if (createNewId) {
                    s.setEntryObjectId(0);
                }
                storageManager.getDbTool().save(s);
            }
        }

        if (userData.mainCityLevelTimes != null) {
            for (MainCityLevelTime t : userData.mainCityLevelTimes) {
                if (createNewId) {
                    t.setEntryObjectId(0);
                }
                storageManager.getDbTool().save(t);
            }
        }

        if (userData.userLandBlock != null) {
            storageManager.getDbTool().save(userData.userLandBlock);
        }

        if (userData.userLandBlockBattle != null) {
            storageManager.getDbTool().save(userData.userLandBlockBattle);
        }

        if (userData.vehicleTech != null) {
            storageManager.getDbTool().save(userData.vehicleTech);
        }

        if (userData.achieves != null) {
            for (UserAchieve ach : userData.achieves) {
                if (createNewId) {
                    ach.setEntryObjectId(0);
                }
                storageManager.getDbTool().save(ach);
            }
        }

        if (userData.weekCards != null) {
            for (WeekCardInfo c : userData.weekCards) {
                if (createNewId) {
                    c.setEntryObjectId(0);
                }
                storageManager.getDbTool().save(c);
            }
        }

        if (userData.bindChannels != null) {
            for (UserBindChannel bc : userData.bindChannels) {
                if (createNewId) {
                    bc.setEntryObjectId(0);
                }
                storageManager.getDbTool().save(bc);
            }
        }

//        List<HeroActiveSkill> alreadyUpdatedSkills = Lists.newArrayList();
        if (userData.heros != null) {
            for (HeroInfo h : userData.heros) {
                HeroActiveSkill activeSkill = null;
                if(h.getActiveSkillId() > 0){
                    if(userData.heroActiveSkills != null && userData.heroActiveSkills.size() > 0){
                        for(HeroActiveSkill skill : userData.heroActiveSkills){
                            if(skill.getId() == h.getActiveSkillId()){
                                if (createNewId) {
                                    skill.setEntryObjectId(0);
                                }
                                storageManager.getDbTool().save(skill);
                                h.setActiveSkillId(skill.getId());
                                activeSkill = skill;
//                                alreadyUpdatedSkills.add(activeSkill);
                            }
                        }
                    }
                }
                if (createNewId) {
                    h.setEntryObjectId(0);
                }
                storageManager.getDbTool().save(h);

//                if(activeSkill != null){
//                    activeSkill.setHeroId(h.getId());
//                    storageManager.getDbTool().update(activeSkill);
//                }
            }
        }

        if (userData.heroOfficer != null) {
            storageManager.getDbTool().save(userData.heroOfficer);
        }

        if (userData.heroRecruit != null) {
            storageManager.getDbTool().save(userData.heroRecruit);
        }

        if (userData.heroSkills != null) {
            for (HeroSkillInfo h : userData.heroSkills) {
                if (createNewId) {
                    h.setEntryObjectId(0);
                }
                storageManager.getDbTool().save(h);
            }
        }

//        if (userData.heroActiveSkills != null) {
//            for (HeroActiveSkill h : userData.heroActiveSkills) {
//                if(alreadyUpdatedSkills.contains(h)){
//                    continue;
//                }
//                if (createNewId) {
//                    h.setEntryObjectId(0);
//                }
//                storageManager.getDbTool().save(h);
//            }
//        }

        if (userData.zombiePetHospital != null) {
            if (createNewId) {
                userData.zombiePetHospital.setEntryObjectId(0);
            }
            storageManager.getDbTool().save(userData.zombiePetHospital);
        }

        if (userData.zombieTech != null) {
            storageManager.getDbTool().save(userData.zombieTech);
        }

        if (userData.zombiePetExporeRewards != null) {
            for (ZombiePetExporeReward r : userData.zombiePetExporeRewards) {
                if (createNewId) {
                    r.setEntryObjectId(0);
                }
                storageManager.getDbTool().save(r);
            }
        }

        if (userData.zombiePets != null) {
            for (ZombiePet p : userData.zombiePets) {
                if (createNewId) {
                    p.setEntryObjectId(0);
                }
                storageManager.getDbTool().save(p);
            }
        }

        importEntryArray(userData.zombiePetSkills, createNewId);

        if (userData.userRefugee != null) {
            storageManager.getDbTool().save(userData.userRefugee);
        }

        if (userData.openFunction != null) {
            storageManager.getDbTool().save(userData.openFunction);
        }

        if (userData.defenceTowerTech != null) {
            storageManager.getDbTool().save(userData.defenceTowerTech);
        }

        if (userData.openPowerTasks != null) {
            for (UserOpenPowerActTask tsk : userData.openPowerTasks) {
                if (createNewId) {
                    tsk.setEntryObjectId(0);
                }
                storageManager.getDbTool().save(tsk);
            }
        }

        if (userData.battleStat != null) {
            UserBattleStatistic oldBattleStat = this.storageManager.getDbTool().get(UserBattleStatistic.class, userData.battleStat.getUserId());
            if (oldBattleStat == null) {
                this.storageManager.getDbTool().save(userData.battleStat);
            }
        }
        if (userData.powerStat != null) {
            UserPowerStatistic oldPowerStat = this.storageManager.getDbTool().get(UserPowerStatistic.class, userData.powerStat.getUserId());
            if (oldPowerStat == null) {
                this.storageManager.getDbTool().save(userData.powerStat);
            }
        }

        if (userData.userHighEnergeOre != null) {
            this.storageManager.getDbTool().save(userData.userHighEnergeOre);
        }

        if (userData.castleUpgrades != null) {
            for (UserCastleUpgradeActivity f : userData.castleUpgrades) {
                if (createNewId) {
                    f.setEntryObjectId(0);
                }
                storageManager.getDbTool().save(f);
            }
        }

        if (userData.fadeCards != null) {
            for (FadeCardInfo f : userData.fadeCards) {
                if (createNewId) {
                    f.setEntryObjectId(0);
                }
                storageManager.getDbTool().save(f);
            }
        }

        if (userData.userBindEmail != null) {
            storageManager.getDbTool().save(userData.userBindEmail);
        }

        if (userData.slaughterCarnivals != null) {
            for (UserSlaughterCarnivalActivity userSlaughter : userData.slaughterCarnivals) {
                if (createNewId) {
                    userSlaughter.setEntryObjectId(0);
                }
                storageManager.getDbTool().save(userSlaughter);
            }
        }

        if (userData.followCamels != null) {
            for (UserFollowCamelActivity f : userData.followCamels) {
                if (createNewId) {
                    f.setEntryObjectId(0);
                }
                storageManager.getDbTool().save(f);
            }
        }
        if (userData.userInfoAf != null) {
            storageManager.getDbTool().save(userData.userInfoAf);
        }

        if (userData.continuePays != null) {
            for (UserContinuePayActivity continuePay : userData.continuePays) {
                if (createNewId) {
                    continuePay.setEntryObjectId(0);
                }
                storageManager.getDbTool().save(continuePay);
            }
        }
        if (userData.continueAccPays != null) {
            for (UserContinueAccPayActivity continueAccPay : userData.continueAccPays) {
                if (createNewId) {
                    continueAccPay.setEntryObjectId(0);
                }
                storageManager.getDbTool().save(continueAccPay);
            }
        }
        importEntryArray(userData.luckyDraws, createNewId);
        importEntryArray(userData.accumulatePaymentItems, createNewId);

        if (userData.userTowerDefence != null) {
            storageManager.getDbTool().save(userData.userTowerDefence);
        }
        importEntryArray(userData.userTowerDefenceLevels, createNewId);

        if (userData.firstPays != null) {
            for (UserFirstPayActivity firstPay : userData.firstPays) {
                if (createNewId) {
                    firstPay.setEntryObjectId(0);
                }
                storageManager.getDbTool().save(firstPay);
            }
        }

        if (userData.userFirstRecord != null) {
            storageManager.getDbTool().save(userData.userFirstRecord);
        }
        if (userData.userPushCallback != null) {
            storageManager.getDbTool().save(userData.userPushCallback);
        }
        if(userData.userInCityTDInfo != null){
            storageManager.getDbTool().save(userData.userInCityTDInfo);
        }
        importEntryArray(userData.userChristmasGifts, createNewId);
        if(userData.ordnanceShop != null){
            storageManager.getDbTool().save(userData.ordnanceShop);
        }
        importEntryArray(userData.battlePassActivity, createNewId);
        importEntryArray(userData.battlePassTask, createNewId);

        if (userData.stageTaskRecords != null) {
            for (UserStageTaskRecord r : userData.stageTaskRecords) {
                if (createNewId) {
                    r.setEntryObjectId(0);
                }
                storageManager.getDbTool().save(r);
            }
        }

        if (userData.stageTaskNews != null) {
            for (UserStageTaskNew s : userData.stageTaskNews) {
                if (createNewId) {
                    s.setEntryObjectId(0);
                }
                storageManager.getDbTool().save(s);
            }
        }
        importEntryArray(userData.newBattlePassActivity, createNewId);
        importEntryArray(userData.newBattlePassTask, createNewId);
        importEntryArray(userData.userInCityWarBattleLog, createNewId);
        importEntryArray(userData.userInCityWarList, createNewId);
        if (userData.pveInfo != null) {
            storageManager.getDbTool().save(userData.pveInfo);
        }
        if (userData.rankBoardDailyRewardInfo != null) {
            storageManager.getDbTool().save(userData.rankBoardDailyRewardInfo);
        }

        importEntryArray(userData.paymentRefunds, createNewId);

        if (userData.titans != null) {
            for (Titan t : userData.titans) {
                if (createNewId) {
                    t.setEntryObjectId(0);
                }
                storageManager.getDbTool().save(t);
            }
        }

        if (userData.titanSkills != null) {
            for (TitanSkill t : userData.titanSkills) {
                if (createNewId) {
                    t.setEntryObjectId(0);
                }
                storageManager.getDbTool().save(t);
            }
        }

        if (userData.titanSkins != null) {
            for (TitanSkin t : userData.titanSkins) {
                if (createNewId) {
                    t.setEntryObjectId(0);
                }
                storageManager.getDbTool().save(t);
            }
        }

        if (userData.titanEquips != null) {
            for (TitanEquip t : userData.titanEquips) {
                if (createNewId) {
                    t.setEntryObjectId(0);
                }
                storageManager.getDbTool().save(t);
            }
        }

        if (userData.titanEquipParts != null) {
            for (TitanEquipPart t : userData.titanEquipParts) {
                if (createNewId) {
                    t.setEntryObjectId(0);
                }
                storageManager.getDbTool().save(t);
            }
        }

        if (userData.titanEquipSkills != null) {
            for (TitanEquipSkill t : userData.titanEquipSkills) {
                if (createNewId) {
                    t.setEntryObjectId(0);
                }
                storageManager.getDbTool().save(t);
            }
        }

        if (userData.fighters != null) {
            for (Fighter t : userData.fighters) {
                if (createNewId) {
                    t.setEntryObjectId(0);
                }
                storageManager.getDbTool().save(t);
            }
        }

        if (userData.fighterSkills != null) {
            for (FighterSkill t : userData.fighterSkills) {
                if (createNewId) {
                    t.setEntryObjectId(0);
                }
                storageManager.getDbTool().save(t);
            }
        }

        if (userData.newLotteryData != null) {
            NewLotteryActivityConf conf = NewLotteryActivityManager.instance.getActivityConf(userData.newLotteryData.getActivityId());
            if (createNewId) {
                userData.newLotteryData.setEntryObjectId(0);
            }
            storageManager.getDbTool().save(userData.newLotteryData);
            if (conf != null && userData.newLotteryData.getTotalTimes() >= conf.getCrossBoardMin()) {
                CrossNewLotteryRank crossEntry = NewLotteryActivityService.instance.findCrossNewLotteryEntry(userData.newLotteryData.getUserId(), userData.newLotteryData.getActivityId());
                crossEntry.setServerId(ConstantConfig.server_id);
                crossEntry.setGroupId(conf.getServerGroupMap().get(ConstantConfig.server_id));
                NewLotteryActivityService.instance.getCrossWriteDbTool().update(crossEntry);
            }
        }
        importEntryArray(userData.userPowerImproveActRank, createNewId);
        if (userData.powerRecord != null) {
            UserPowerRecord oldPowerRecord = this.storageManager.getDbTool().get(UserPowerRecord.class, userData.powerRecord.getUserId());
            if (oldPowerRecord == null) {
                this.storageManager.getDbTool().save(userData.powerRecord);
            }
        }
        importEntryArray(userData.userAOZCoinLog, createNewId);
        importEntryArray(userData.paymentRefundAOZCoins, createNewId);
        importEntryArray(userData.noviceGuidanceStatusDatas, createNewId);
        if (userData.safeCode != null) {
            storageManager.getDbTool().save(userData.safeCode);
        }
        if (userData.uraniumCardInfo != null) {
            this.storageManager.getDbTool().save(userData.uraniumCardInfo);
        }

        importEntryArray(userData.valleyWarItems, createNewId);
        if (userData.valleyWarShop != null) {
            storageManager.getDbTool().save(userData.valleyWarShop);
        }
        importEntryArray(userData.valleyWarInspireUsers, createNewId);
        importEntryArray(userData.userWorldMissionInfoList, createNewId);
        importEntryArray(userData.valleyWarDonateUsers, createNewId);
        importEntryArray(userData.valleyWarUserScores, createNewId);
        importEntryArray(userData.decorateBuildings, createNewId);
        importEntryArray(userData.decorateItems, createNewId);
        importEntryArray(userData.decorateChrisTreeUsers, createNewId);
        importEntryArray(userData.userUpdateVersionActivityList, createNewId);
        if (userData.userMiniGame != null) {
            storageManager.getDbTool().save(userData.userMiniGame);
        }
        importEntryArray(userData.userActCollectionDatas, createNewId);
        importEntryArray(userData.userAcClTaskActs, createNewId);
        importEntryArray(userData.userAcClLineActs, createNewId);
        importEntryArray(userData.userAcCumuLoginActs, createNewId);
        importEntryArray(userData.userCollectHeroActs, createNewId);
        importEntryArray(userData.userCollectHeroActTasks, createNewId);
        importEntryArray(userData.userMainCityBPActInfos, createNewId);

        if (duplicateName) {
            String newName = userData.userInfo.getName();
//            Mails.sendSystemChangeNameMail(userData.userInfo.getId(), oldName, newName);
            updateUserChangeName(storageManager.getDbTool(), userData.userInfo.getId(), oldName, newName);
        }
        importEntryArray(userData.userPopularityNew, createNewId);
        importEntryArray(userData.userPopularityRewards, createNewId);
        if (userData.userNewMiniGame != null) {
            storageManager.getDbTool().save(userData.userNewMiniGame);
        }
        if (userData.userDevice != null) {
            storageManager.getDbTool().save(userData.userDevice);
        }
        if (userData.userDevicePools != null) {
            for (UserDevicePool p : userData.userDevicePools) {
                if (createNewId) {
                    p.setEntryObjectId(0);
                }
                storageManager.getDbTool().save(p);
            }
        }
        if (userData.userDeviceXps != null) {
            for (UserDeviceXp x : userData.userDeviceXps) {
                if (createNewId) {
                    x.setEntryObjectId(0);
                }
                storageManager.getDbTool().save(x);
            }
        }
        if (userData.userCityCode != null) {
            storageManager.getDbTool().save(userData.userCityCode);
        }
        importEntryArray(userData.userCityCodePools, createNewId);
        importEntryArray(userData.userCityCodeXps, createNewId);
        importEntryArray(userData.userUnrivaledTalents, createNewId);
        if (userData.userUnrivaledEmergencyEvent != null) {
            storageManager.getDbTool().save(userData.userUnrivaledEmergencyEvent);
        }
    }

    private void updateUserChangeName(JdbcDBTool dbTool, long userId, String oldName, String newName) {
        UserMergeChangeName entry = dbTool.get(UserMergeChangeName.class, userId);
        if (entry == null) {
            entry = new UserMergeChangeName();
            entry.setUserId(userId);
            entry.setOldName(oldName);
            entry.setNewName(newName);
            dbTool.save(entry);
        } else {
            // 该情况正常是不应存在的
            LoggerService.error("target db already has userId {} change name", userId);
            entry.setOldName(oldName);
            entry.setNewName(newName);
            dbTool.update(entry);
        }
    }

    private <T extends EntryObject> void importEntryArray(List<T> entryArray, boolean createNewId) {
        if (entryArray != null) {
            for (EntryObject entry : entryArray) {
                if (createNewId) {
                    entry.setEntryObjectId(0);
                }
                storageManager.getDbTool().save(entry);
            }
        }
    }

}
