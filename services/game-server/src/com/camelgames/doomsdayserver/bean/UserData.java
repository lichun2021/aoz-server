package com.camelgames.doomsdayserver.bean;

import com.camelgames.doomsdayserver.bean.activity.actcollectionfornewuser.UserAcClLineData;
import com.camelgames.doomsdayserver.bean.activity.actcollectionfornewuser.UserAcClTaskAct;
import com.camelgames.doomsdayserver.bean.activity.actcollectionfornewuser.UserAcCumuLoginAct;
import com.camelgames.doomsdayserver.bean.activity.actcollectionfornewuser.UserActCollectionData;
import com.camelgames.doomsdayserver.bean.activity.user.UserAccumulatePaymentItemActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserBattlePassActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserBattlePassTask;
import com.camelgames.doomsdayserver.bean.activity.user.UserCastleUpgradeActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserChristmasGiftActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserCollectHeroAct;
import com.camelgames.doomsdayserver.bean.activity.user.UserCollectHeroActTask;
import com.camelgames.doomsdayserver.bean.activity.user.UserContinueAccPayActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserContinuePayActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserCumulativeLoginActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserFirstPayActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserFollowCamelActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserInCitywarActivityBattleLog;
import com.camelgames.doomsdayserver.bean.activity.user.UserIncityWarActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserIncityWarCoreChip;
import com.camelgames.doomsdayserver.bean.activity.user.UserIncityWarEnhanceChip;
import com.camelgames.doomsdayserver.bean.activity.user.UserLuckyDrawActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserMainCityBPActInfo;
import com.camelgames.doomsdayserver.bean.activity.user.UserNewBattlePassActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserNewBattlePassTask;
import com.camelgames.doomsdayserver.bean.activity.user.UserNewLotteryActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserOpenCustomActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserOpenFundActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserOpenPowerActTask;
import com.camelgames.doomsdayserver.bean.activity.user.UserOpenServerActivityFlag;
import com.camelgames.doomsdayserver.bean.activity.user.UserOpenServerActivityStar;
import com.camelgames.doomsdayserver.bean.activity.user.UserOpenWishActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserSlaughterCarnivalActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserUpdateVersionActivity;
import com.camelgames.doomsdayserver.bean.items.DiamondInfo;
import com.camelgames.doomsdayserver.bean.items.EquipInfo;
import com.camelgames.doomsdayserver.bean.items.ItemInfo;
import com.camelgames.doomsdayserver.bean.items.MaterialInfo;
import com.camelgames.doomsdayserver.bean.minigame.UserMiniGame;
import com.camelgames.doomsdayserver.bean.newminigame.UserNewMiniGame;
import com.camelgames.doomsdayserver.bean.newminigame.UserUnrivaledEmergencyEvent;
import com.camelgames.doomsdayserver.bean.newminigame.UserUnrivaledTalent;
import com.camelgames.doomsdayserver.bean.noviceguidance.UserNoviceGuidanceStatusData;
import com.camelgames.doomsdayserver.bean.safecode.UserSafeCode;
import com.camelgames.doomsdayserver.valleywar.bean.gamedb.ValleyWarDonateUser;
import com.camelgames.doomsdayserver.valleywar.bean.gamedb.ValleyWarInspireUser;
import com.camelgames.doomsdayserver.valleywar.bean.gamedb.ValleyWarShop;
import com.camelgames.doomsdayserver.valleywar.bean.gamedb.ValleyWarUserScore;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

public class UserData implements Serializable {
    private static final long serialVersionUID = -7878980749230389015L;
    public UserInfo userInfo;
    public AcademyTech academyTech;
    public Army army;
    public List<Building> buildings;
    public List<CityBuff> cityBuffs;
    public MonthCardInfo monthCardInfo;
    public OnlineReward onlineReward;
    public UserCumulativeLoginActivity userCumulativeLoginActivity;
    public List<PaymentRecord> paymentRecords;
    public TutorialInfo tutorialInfo;
    public UserIcon userIcon;
    public UserLand userLand;
    public UserSwitch userSwitch;
    public List<UserTask> tasks;
    public UserTech userTech;
    public UserVip vip;
    public WallInfo wallInfo;
    public List<EquipInfo> equipInfos;
    public List<ItemInfo> itemInfo;
    public List<MaterialInfo> materialInfo;
    public UserInfoExt userInfoExt;
    public List<UserInvitee> invitees;
    public UserInviteInfo inviteInfo;
    public List<UserReviewPop> userReviewPops;
    public UserSeaShop seaShop;
    public UserDonateLog donateLog;
    public UserDrawInfo drawInfo;
    public List<Map> loginRecords;
    public List<Map> appsflyerData;
    public UserBindPhone bindPhone;
    public List<UserBadgeItem> badgeItems;
    public List<UserBadgeBuff> badgeBuffs;
    public Pet pet;
    public List<PetSkill> petSkills;
    public List<UserOpenServerActivityFlag> openSvrFlags;
    public List<UserOpenServerActivityStar> openSvrStars;
    public UserMarketData marketData;
    public List<Map> talkingData;
    public List<UserOpenFundActivity> openSvrFunds;
    public List<UserOpenWishActivity> openSvrWishs;
    public List<UserPveChapter> pveChapters;
    public List<TutorialLog> tutorialLogs;
    public UserShopin shopin;
    public UserBindIDCard bindCard;
    public List<UserOpenCustomActivity> openSvrCustoms;
    
    public List<UserStageTaskRecord> stageTaskRecords;
    public List<UserStageTask> stageTasks;
    public List<UserStageTaskNew> stageTaskNews;
    
    public List<UserOpenPowerActTask> openPowerTasks;
    public List<UserAchieve> achieves;
    public List<WeekCardInfo> weekCards;
    public List<UserBindChannel> bindChannels;
    public List<MainCityLevelTime> mainCityLevelTimes;

    public UserLandBlock userLandBlock;
    public UserLandBlockBattle userLandBlockBattle;
    public VehicleTech vehicleTech;

    public List<HeroInfo> heros;
    public HeroOfficer heroOfficer;
    public HeroRecruit heroRecruit;
    public List<HeroSkillInfo> heroSkills;
    public List<HeroActiveSkill> heroActiveSkills;
    public List<ZombiePet> zombiePets;
    public ZombiePetHospital zombiePetHospital;
    public List<ZombiePetExporeReward> zombiePetExporeRewards;
    public ZombieTech zombieTech;
    public List<ZombiePetSkill> zombiePetSkills;

    public UserRefugee userRefugee;
    public DefenceTowerTech defenceTowerTech;

    public UserBattleStatistic battleStat;
    public UserPowerStatistic powerStat;

    public UserOpenFunction openFunction;

    public UserHighEnergeOre userHighEnergeOre;
    
    public List<UserCastleUpgradeActivity> castleUpgrades;
    public List<FadeCardInfo> fadeCards;
    public List<DiamondInfo> diamonds;
    public List<UserFollowCamelActivity> followCamels;
    public UserBindEmail userBindEmail;
    public List<UserSlaughterCarnivalActivity> slaughterCarnivals;
    public UserInfoAf userInfoAf;
    public List<UserLuckyDrawActivity> luckyDraws;
    public List<UserAccumulatePaymentItemActivity> accumulatePaymentItems;
    public List<UserContinuePayActivity> continuePays;
    public UserTowerDefence userTowerDefence;
    public List<UserTowerDefenceLevel> userTowerDefenceLevels;
    public List<UserFirstPayActivity> firstPays;
    public UserFirstRecord userFirstRecord;
    public UserPushCallback userPushCallback;
    public UserInCityTDInfo userInCityTDInfo;
    public List<UserContinueAccPayActivity> continueAccPays;
    public List<UserChristmasGiftActivity> userChristmasGifts;
    public UserEndlessOrdnanceShop ordnanceShop;
    public List<UserBattlePassActivity> battlePassActivity;
    public List<UserBattlePassTask> battlePassTask;
    public List<UserNewBattlePassActivity> newBattlePassActivity;
    public List<UserNewBattlePassTask> newBattlePassTask;
    public List<UserIncityWarActivity> userInCityWarList;
    public List<UserInCitywarActivityBattleLog> userInCityWarBattleLog;
    public UserPveInfo pveInfo;
    public RankBoardDailyReward rankBoardDailyRewardInfo;
    public List<PaymentRefund> paymentRefunds;
    public UserIncityWarCoreChip incityWarCoreChip;
    public List<UserIncityWarEnhanceChip> incityWarEnhanceChipList;
    
    public List<Titan> titans;
    public List<TitanSkill> titanSkills;
    public List<TitanSkin> titanSkins;
    public List<TitanEquip> titanEquips;
    public List<TitanEquipPart> titanEquipParts;
    public List<TitanEquipSkill> titanEquipSkills;

    public List<Fighter> fighters;
    public List<FighterSkill> fighterSkills;
    public List<UserNoviceGuidanceStatusData> noviceGuidanceStatusDatas;
    public UserSafeCode safeCode;
    
    public UserNewLotteryActivity newLotteryData;
    public List<UserPowerImproveActRank> userPowerImproveActRank;
    public UserPowerRecord powerRecord;
    public List<UserAOZCoinLog> userAOZCoinLog;
    public List<PaymentRefundAOZCoin> paymentRefundAOZCoins;
    public UraniumCardInfo uraniumCardInfo;
    public List<ValleyWarItem> valleyWarItems;
    public ValleyWarShop valleyWarShop;
    public List<ValleyWarInspireUser> valleyWarInspireUsers;
    public List<UserWorldMission> userWorldMissionInfoList;
    public List<ValleyWarDonateUser> valleyWarDonateUsers;
    public List<ValleyWarUserScore> valleyWarUserScores;
    public List<DecorateBuilding> decorateBuildings;
    public List<DecorateItem> decorateItems;
    public List<DecorateChrisTreeUser> decorateChrisTreeUsers;
    public List<UserUpdateVersionActivity> userUpdateVersionActivityList;
    public UserMiniGame userMiniGame;
    public List<UserAcCumuLoginAct> userAcCumuLoginActs;
    public List<UserAcClTaskAct> userAcClTaskActs;
    public List<UserAcClLineData> userAcClLineActs;
    public List<UserActCollectionData> userActCollectionDatas;
    public List<UserCollectHeroAct> userCollectHeroActs;
    public List<UserCollectHeroActTask> userCollectHeroActTasks;
    public List<UserPopularityNew> userPopularityNew;
    public List<UserPopularityReward> userPopularityRewards;

    public List<UserMainCityBPActInfo> userMainCityBPActInfos;

    public UserNewMiniGame userNewMiniGame;
    public UserDevice userDevice;
    public List<UserDevicePool> userDevicePools;
    public List<UserDeviceXp> userDeviceXps;

    public UserCityCode userCityCode;
    public List<UserCityCodePool> userCityCodePools;
    public List<UserCityCodeXp> userCityCodeXps;

    public List<UserUnrivaledTalent> userUnrivaledTalents;

    public UserUnrivaledEmergencyEvent userUnrivaledEmergencyEvent;
    
}
