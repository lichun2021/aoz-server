package com.camelgames.doomsdayserver.rpc.impl;

import com.camelgames.Assertion;
import com.camelgames.GameEnum;
import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.AllianceBossCloseType;
import com.camelgames.doomsdayserver.GameEnums.AllianceBossStateType;
import com.camelgames.doomsdayserver.GameEnums.AllianceRaidStatus;
import com.camelgames.doomsdayserver.GameEnums.BuildingStatus;
import com.camelgames.doomsdayserver.GameEnums.CycleGroupActivityTaskType;
import com.camelgames.doomsdayserver.GameEnums.DiligenceType;
import com.camelgames.doomsdayserver.GameEnums.FighterSkillType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameEnums.KingdomWarStatus;
import com.camelgames.doomsdayserver.GameEnums.LegendWarStatus;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameEnums.MarchType;
import com.camelgames.doomsdayserver.GameEnums.MessageAuditCheckType;
import com.camelgames.doomsdayserver.GameEnums.RankInfoType;
import com.camelgames.doomsdayserver.GameEnums.RoyalWarStatus;
import com.camelgames.doomsdayserver.GameEnums.SpaceWarStatus;
import com.camelgames.doomsdayserver.GameEnums.ThreeKingdomStatus;
import com.camelgames.doomsdayserver.GameEnums.TickerNoticeType;
import com.camelgames.doomsdayserver.GameEnums.TitanStatus;
import com.camelgames.doomsdayserver.GameEnums.TroopStatus;
import com.camelgames.doomsdayserver.GameEnums.ValleyActAlliGrade;
import com.camelgames.doomsdayserver.GameEnums.ValleyActStatus;
import com.camelgames.doomsdayserver.GameEnums.ViceCityWarStatus;
import com.camelgames.doomsdayserver.GameEnums.ZombiePetSkillStatus;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.Rect;
import com.camelgames.doomsdayserver.ServerEnums.CityMoveType;
import com.camelgames.doomsdayserver.ServerEnums.MarchTimeType;
import com.camelgames.doomsdayserver.ServerEnums.NoticeType;
import com.camelgames.doomsdayserver.bean.AcademyTech;
import com.camelgames.doomsdayserver.bean.AllianceBossGlobalState;
import com.camelgames.doomsdayserver.bean.AllianceBossNpcInfo;
import com.camelgames.doomsdayserver.bean.AllianceBossState;
import com.camelgames.doomsdayserver.bean.AllianceBuff;
import com.camelgames.doomsdayserver.bean.AllianceBuildingInfo;
import com.camelgames.doomsdayserver.bean.AllianceDailyBigBossTime;
import com.camelgames.doomsdayserver.bean.AllianceDailyBossProgress;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.AllianceMember;
import com.camelgames.doomsdayserver.bean.AlliancePopularity;
import com.camelgames.doomsdayserver.bean.AllianceReparation;
import com.camelgames.doomsdayserver.bean.AllianceTech;
import com.camelgames.doomsdayserver.bean.Armament;
import com.camelgames.doomsdayserver.bean.ArmamentAchievement;
import com.camelgames.doomsdayserver.bean.ArmamentCounter;
import com.camelgames.doomsdayserver.bean.ArmamentSkill;
import com.camelgames.doomsdayserver.bean.ArmamentSlot;
import com.camelgames.doomsdayserver.bean.Army;
import com.camelgames.doomsdayserver.bean.BattleReport;
import com.camelgames.doomsdayserver.bean.Building;
import com.camelgames.doomsdayserver.bean.CityBuff;
import com.camelgames.doomsdayserver.bean.DecorateBuilding;
import com.camelgames.doomsdayserver.bean.DecorateDock;
import com.camelgames.doomsdayserver.bean.DefenceTowerTech;
import com.camelgames.doomsdayserver.bean.Fighter;
import com.camelgames.doomsdayserver.bean.FighterSkill;
import com.camelgames.doomsdayserver.bean.FighterSkin;
import com.camelgames.doomsdayserver.bean.HeroRecruit;
import com.camelgames.doomsdayserver.bean.HeroSkinInfo;
import com.camelgames.doomsdayserver.bean.Matrix;
import com.camelgames.doomsdayserver.bean.MonthCardShop;
import com.camelgames.doomsdayserver.bean.NpcNodeInfo;
import com.camelgames.doomsdayserver.bean.PaymentOrder;
import com.camelgames.doomsdayserver.bean.PushToken;
import com.camelgames.doomsdayserver.bean.RandomReward;
import com.camelgames.doomsdayserver.bean.ResourceNodeInfo;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.ServerBindPhone;
import com.camelgames.doomsdayserver.bean.StageInfo;
import com.camelgames.doomsdayserver.bean.SystemConfig;
import com.camelgames.doomsdayserver.bean.Titan;
import com.camelgames.doomsdayserver.bean.TitanEquip;
import com.camelgames.doomsdayserver.bean.TitanEquipPart;
import com.camelgames.doomsdayserver.bean.TitanEquipSkill;
import com.camelgames.doomsdayserver.bean.TitanSkill;
import com.camelgames.doomsdayserver.bean.TitanSkin;
import com.camelgames.doomsdayserver.bean.TroopInfo;
import com.camelgames.doomsdayserver.bean.TutorialInfo;
import com.camelgames.doomsdayserver.bean.UserAllianceBoss;
import com.camelgames.doomsdayserver.bean.UserAllianceDailyBoss;
import com.camelgames.doomsdayserver.bean.UserAntiBotCaptcha;
import com.camelgames.doomsdayserver.bean.UserBattleStatistic;
import com.camelgames.doomsdayserver.bean.UserBindIDCard;
import com.camelgames.doomsdayserver.bean.UserBindPhone;
import com.camelgames.doomsdayserver.bean.UserDiligence;
import com.camelgames.doomsdayserver.bean.UserDiligenceTotal;
import com.camelgames.doomsdayserver.bean.UserHighEnergeOre;
import com.camelgames.doomsdayserver.bean.UserInCityTDInfo;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserInfoExt;
import com.camelgames.doomsdayserver.bean.UserLandBlock;
import com.camelgames.doomsdayserver.bean.UserPopularityNew;
import com.camelgames.doomsdayserver.bean.UserPowerImproveActInfo;
import com.camelgames.doomsdayserver.bean.UserPowerImproveActRank;
import com.camelgames.doomsdayserver.bean.UserPowerStatistic;
import com.camelgames.doomsdayserver.bean.UserPrayerDonateLog;
import com.camelgames.doomsdayserver.bean.UserPveInfo;
import com.camelgames.doomsdayserver.bean.UserRefugee;
import com.camelgames.doomsdayserver.bean.UserSwitch;
import com.camelgames.doomsdayserver.bean.UserTDEndless;
import com.camelgames.doomsdayserver.bean.UserTask;
import com.camelgames.doomsdayserver.bean.UserTdEndlessScore;
import com.camelgames.doomsdayserver.bean.UserTowerDefence;
import com.camelgames.doomsdayserver.bean.UserTowerDefenceLevel;
import com.camelgames.doomsdayserver.bean.UserWorldMission;
import com.camelgames.doomsdayserver.bean.ValleyWarItem;
import com.camelgames.doomsdayserver.bean.WallInfo;
import com.camelgames.doomsdayserver.bean.WorldMissionInfo;
import com.camelgames.doomsdayserver.bean.ZombiePet;
import com.camelgames.doomsdayserver.bean.ZombiePetSkill;
import com.camelgames.doomsdayserver.bean.ZombieTech;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.ActivityLuckyDrawState;
import com.camelgames.doomsdayserver.bean.activity.ActivityState;
import com.camelgames.doomsdayserver.bean.activity.actcollectionfornewuser.UserAcClTaskAct;
import com.camelgames.doomsdayserver.bean.activity.actcollectionfornewuser.UserAcCumuLoginAct;
import com.camelgames.doomsdayserver.bean.activity.actcollectionfornewuser.UserActCollectionData;
import com.camelgames.doomsdayserver.bean.activity.artifactboss.ArtifactBossAct;
import com.camelgames.doomsdayserver.bean.activity.blackfriday.UserBigHitAct;
import com.camelgames.doomsdayserver.bean.activity.blackfriday.UserConnectLineTaskAct;
import com.camelgames.doomsdayserver.bean.activity.blackfriday.UserCumuLoginAct;
import com.camelgames.doomsdayserver.bean.activity.common.ActivityMonsterLevelRewardConf;
import com.camelgames.doomsdayserver.bean.activity.common.AllianceBountyActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.AllianceBountyProbDecay;
import com.camelgames.doomsdayserver.bean.activity.common.AllianceBountyTaskConf;
import com.camelgames.doomsdayserver.bean.activity.common.ArtifactBossActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.BattlePassActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.BattlePassActivityConf.BattlePassTaskConf;
import com.camelgames.doomsdayserver.bean.activity.common.CrossLabaActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.CumulativeLoginActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.ExpireNotificationActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.GroupPurchasingActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.InCityWarActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.LegendWarActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.LuckyDrawActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.MonopolyConf;
import com.camelgames.doomsdayserver.bean.activity.common.MonopolyConf.MonopolyMapNode;
import com.camelgames.doomsdayserver.bean.activity.common.OpenPowerImproveConf;
import com.camelgames.doomsdayserver.bean.activity.common.OpenPowerImproveConf.OpenPowerImproveScore;
import com.camelgames.doomsdayserver.bean.activity.common.RoyalWarActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.SuperCarnivalIndependentActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.SurpriseBoxActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.UnrivaledMonthlyActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.ValleyWarActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.ValleyWarActivityConf.PreGroup;
import com.camelgames.doomsdayserver.bean.activity.common.ValleyWarActivityConf.ValleyWarDonate;
import com.camelgames.doomsdayserver.bean.activity.common.ValleyWarActivityConf.ValleyWarDonateReward;
import com.camelgames.doomsdayserver.bean.activity.common.WebPaymentLotteryActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.WebPaymentMonthlyActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.WorldBossActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.dungeonexplorer.DungeonExplorerActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.threekingdom.ThreeKingdomActivityConf;
import com.camelgames.doomsdayserver.bean.activity.cycle.CycleGroupActRankBoard;
import com.camelgames.doomsdayserver.bean.activity.cycle.CycleGroupRankActivityConf;
import com.camelgames.doomsdayserver.bean.activity.cycle.SubActivityConf;
import com.camelgames.doomsdayserver.bean.activity.cycle.SubActivityOrder;
import com.camelgames.doomsdayserver.bean.activity.dungeonexplorer.DungeonExplorerActivityServerGroup;
import com.camelgames.doomsdayserver.bean.activity.dungeonexplorer.DungeonExplorerActivityState;
import com.camelgames.doomsdayserver.bean.activity.dungeonexplorer.DungeonExplorerCellObject;
import com.camelgames.doomsdayserver.bean.activity.dungeonexplorer.UserDungeonExplorerActivity;
import com.camelgames.doomsdayserver.bean.activity.dungeonexplorer.UserDungeonExplorerBattleReport;
import com.camelgames.doomsdayserver.bean.activity.dungeonexplorer.UserDungeonExplorerLayerData;
import com.camelgames.doomsdayserver.bean.activity.teamracing.TeamRacingActivityState;
import com.camelgames.doomsdayserver.bean.activity.teamracing.TeamRacingTeamInfo;
import com.camelgames.doomsdayserver.bean.activity.teamracing.UserTeamRacingAct;
import com.camelgames.doomsdayserver.bean.activity.teamracing.UserTeamRacingMotor;
import com.camelgames.doomsdayserver.bean.activity.user.UserAllianceBountyActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserBattlePassActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserBattlePassTask;
import com.camelgames.doomsdayserver.bean.activity.user.UserCatchFishAct;
import com.camelgames.doomsdayserver.bean.activity.user.UserCatchFishActSteal;
import com.camelgames.doomsdayserver.bean.activity.user.UserCatchFishHistoryAct;
import com.camelgames.doomsdayserver.bean.activity.user.UserCumulativeLoginActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserEmergencyTrainingMap;
import com.camelgames.doomsdayserver.bean.activity.user.UserEmergencyTrainingNode;
import com.camelgames.doomsdayserver.bean.activity.user.UserEmergencyTrainingTask;
import com.camelgames.doomsdayserver.bean.activity.user.UserExpireNotificationActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserFifthAnniversaryBpAct;
import com.camelgames.doomsdayserver.bean.activity.user.UserFifthAnniversaryGiveFlowerActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserFourthAnniversaryBpAct;
import com.camelgames.doomsdayserver.bean.activity.user.UserIncityWarActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserIncityWarCoreChip;
import com.camelgames.doomsdayserver.bean.activity.user.UserLuckyDrawActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserSurpriseBoxActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserWebPaymentLotteryActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserWorldBossActivity;
import com.camelgames.doomsdayserver.bean.alliraid.AllianceRaid;
import com.camelgames.doomsdayserver.bean.items.ItemInfo;
import com.camelgames.doomsdayserver.bean.mail.MailCo;
import com.camelgames.doomsdayserver.bean.mail.PveMail;
import com.camelgames.doomsdayserver.bean.mail.threekingdom.MailThreeKingdom;
import com.camelgames.doomsdayserver.bean.minigame.UserMiniGame;
import com.camelgames.doomsdayserver.bean.newminigame.UserNewMiniGame;
import com.camelgames.doomsdayserver.bean.newminigame.UserUnrivaledEmergencyEvent;
import com.camelgames.doomsdayserver.bean.newminigame.UserUnrivaledMonthlyActivity;
import com.camelgames.doomsdayserver.bean.newminigame.UserUnrivaledMonthlyActivityCrew;
import com.camelgames.doomsdayserver.bean.noviceguidance.UserNoviceGuidanceStatusData;
import com.camelgames.doomsdayserver.bean.oplog.OperateOpenPowerImproveLog;
import com.camelgames.doomsdayserver.bean.oplog.OperateTkWarLog;
import com.camelgames.doomsdayserver.bean.oplog.minigame.OperateMiniGameLog;
import com.camelgames.doomsdayserver.bean.royalwar.RoyalWarFirstJoin;
import com.camelgames.doomsdayserver.bean.royalwar.RoyalWarItemBuy;
import com.camelgames.doomsdayserver.bean.royalwar.RoyalWarPassOut;
import com.camelgames.doomsdayserver.bean.royalwar.RoyalWarUserPayScore;
import com.camelgames.doomsdayserver.bean.trans.TopicContentTextTranslate;
import com.camelgames.doomsdayserver.buildActivity.BuildActivityService;
import com.camelgames.doomsdayserver.catchfish.CatchFishRouter;
import com.camelgames.doomsdayserver.configs.AcademyTechConf;
import com.camelgames.doomsdayserver.configs.AllianceBossConfManager;
import com.camelgames.doomsdayserver.configs.AllianceBuildingConf;
import com.camelgames.doomsdayserver.configs.AllianceBuildingConfManager;
import com.camelgames.doomsdayserver.configs.AllianceDailyBossIndexConf;
import com.camelgames.doomsdayserver.configs.AllianceRaidBaseConf;
import com.camelgames.doomsdayserver.configs.AllianceTechConf;
import com.camelgames.doomsdayserver.configs.AllianceTechConf.AllianceTechLevelConf;
import com.camelgames.doomsdayserver.configs.BuildingConfManager;
import com.camelgames.doomsdayserver.configs.CatchFishActivityConf;
import com.camelgames.doomsdayserver.configs.CatchFishActivityConf.CatchFishAchieveConf;
import com.camelgames.doomsdayserver.configs.CatchFishActivityConf.PoolConf;
import com.camelgames.doomsdayserver.configs.CollectHeroActivityConf;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.DecorateConfManager;
import com.camelgames.doomsdayserver.configs.DecorateLevelupConf;
import com.camelgames.doomsdayserver.configs.ETGraphConf;
import com.camelgames.doomsdayserver.configs.ETGraphConfManager;
import com.camelgames.doomsdayserver.configs.ETNodeConf;
import com.camelgames.doomsdayserver.configs.EmergencyTrainingActivityConf;
import com.camelgames.doomsdayserver.configs.EnergyConf;
import com.camelgames.doomsdayserver.configs.FighterAdvanceConf;
import com.camelgames.doomsdayserver.configs.FighterConfManager;
import com.camelgames.doomsdayserver.configs.FighterLevelConf;
import com.camelgames.doomsdayserver.configs.FighterSkinConf;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.HeroLotteryActivityConf;
import com.camelgames.doomsdayserver.configs.HeroRecruitConf;
import com.camelgames.doomsdayserver.configs.HeroSkinConf;
import com.camelgames.doomsdayserver.configs.InCityWarActivityWeaponLevelConf;
import com.camelgames.doomsdayserver.configs.LandBlockConfManager;
import com.camelgames.doomsdayserver.configs.PackagePaymentConf;
import com.camelgames.doomsdayserver.configs.PaymentConfManager;
import com.camelgames.doomsdayserver.configs.PopularitySeasonConf;
import com.camelgames.doomsdayserver.configs.RemKillBaseConf;
import com.camelgames.doomsdayserver.configs.RoyalWarConstantConf;
import com.camelgames.doomsdayserver.configs.RoyalWarStageConf;
import com.camelgames.doomsdayserver.configs.TechEffectType;
import com.camelgames.doomsdayserver.configs.TitanConf;
import com.camelgames.doomsdayserver.configs.TitanConfManager;
import com.camelgames.doomsdayserver.configs.TowerDefenceEndlessRewardConf;
import com.camelgames.doomsdayserver.configs.TowerDefenceItemConf;
import com.camelgames.doomsdayserver.configs.TowerDefenceLevelConf;
import com.camelgames.doomsdayserver.configs.TrailBuffConf;
import com.camelgames.doomsdayserver.configs.TrailMonsterConf;
import com.camelgames.doomsdayserver.configs.TrailSoldierConf;
import com.camelgames.doomsdayserver.configs.UserTaskConf;
import com.camelgames.doomsdayserver.configs.WarriorConf;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.configs.WorldStageConf;
import com.camelgames.doomsdayserver.configs.ZombieGeneConf;
import com.camelgames.doomsdayserver.configs.ZombiePetConf;
import com.camelgames.doomsdayserver.configs.ZombiePetConf.ZombiePetHealthLevelConf;
import com.camelgames.doomsdayserver.configs.actcollectionfornewuser.AcClActivityConf;
import com.camelgames.doomsdayserver.configs.actcollectionfornewuser.AcCumuLoginActivityConf;
import com.camelgames.doomsdayserver.configs.blackfriday.BigHitActivityConf;
import com.camelgames.doomsdayserver.configs.blackfriday.ConnectLineActivityConf;
import com.camelgames.doomsdayserver.configs.blackfriday.CumuLoginActivityConf;
import com.camelgames.doomsdayserver.configs.blackfriday.TaskTypeEnum;
import com.camelgames.doomsdayserver.configs.dungeonexplorer.DungeonExplorerBuffConf;
import com.camelgames.doomsdayserver.configs.dungeonexplorer.DungeonExplorerEffectType;
import com.camelgames.doomsdayserver.configs.dungeonexplorer.DungeonExplorerItemConf;
import com.camelgames.doomsdayserver.configs.dungeonexplorer.DungeonExplorerMapCreateConf;
import com.camelgames.doomsdayserver.configs.dungeonexplorer.DungeonExplorerMonsterConf;
import com.camelgames.doomsdayserver.configs.fifthanniversary.FifthAnniversaryBpConf;
import com.camelgames.doomsdayserver.configs.fifthanniversary.FifthAnniversaryGiveFlowerConf;
import com.camelgames.doomsdayserver.configs.fourthanniversary.FourthAnniversaryAnnalsConf;
import com.camelgames.doomsdayserver.configs.fourthanniversary.FourthAnniversaryBpConf;
import com.camelgames.doomsdayserver.configs.minigame.MiniGameConf;
import com.camelgames.doomsdayserver.configs.minigame.MiniGameLevelConf;
import com.camelgames.doomsdayserver.configs.newminigame.NewMiniGameConf;
import com.camelgames.doomsdayserver.configs.teamracing.CatchTypeEnum;
import com.camelgames.doomsdayserver.configs.teamracing.TeamRacingActivityConf;
import com.camelgames.doomsdayserver.configs.valleywar.GVGConfManager;
import com.camelgames.doomsdayserver.configs.valleywar.GvgItemConf;
import com.camelgames.doomsdayserver.cross.StarRankDBToolManager;
import com.camelgames.doomsdayserver.cross.bean.CatchFishCrossUserInfo;
import com.camelgames.doomsdayserver.cross.bean.CrossAllianceBounty;
import com.camelgames.doomsdayserver.cross.bean.CrossStarUserRank;
import com.camelgames.doomsdayserver.crosskingdomwar.CrossKingdomWarFightService;
import com.camelgames.doomsdayserver.crosskingdomwar.CrossKingdomWarService;
import com.camelgames.doomsdayserver.crosskingdomwar.bean.CrossKingdomWar;
import com.camelgames.doomsdayserver.crosslaba.CrossLabaDataManager;
import com.camelgames.doomsdayserver.crosslaba.bean.CrossLabaActInfo;
import com.camelgames.doomsdayserver.crossmine.CrossMineLocalService;
import com.camelgames.doomsdayserver.crossmine.bean.CrossMineLocalUser;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionEnums.ExpeditionWarStatus;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionWarDataManager;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionWarDbToolManager;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionWarService;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionUserInfo;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWar;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWarFlagSeason;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWarFlagServer;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWarFlagUser;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWarPrepareGameAlliance;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWarPrepareGameUser;
import com.camelgames.doomsdayserver.giveflower.GiveFlowerService;
import com.camelgames.doomsdayserver.googlecloudtranslate.GoogleCloudTranslateManager;
import com.camelgames.doomsdayserver.googlecloudtranslate.MicrosoftCloudTranslateManager;
import com.camelgames.doomsdayserver.grouppurchasing.GroupPurchasingDataManager;
import com.camelgames.doomsdayserver.grouppurchasing.GroupPurchasingDbToolManager;
import com.camelgames.doomsdayserver.grouppurchasing.GroupPurchasingRouter;
import com.camelgames.doomsdayserver.grouppurchasing.GroupPurchasingService;
import com.camelgames.doomsdayserver.grouppurchasing.bean.centerdb.GroupPurchasingAchieve;
import com.camelgames.doomsdayserver.grouppurchasing.bean.centerdb.GroupPurchasingAct;
import com.camelgames.doomsdayserver.grouppurchasing.bean.centerdb.GroupPurchasingActServer;
import com.camelgames.doomsdayserver.grouppurchasing.bean.centerdb.GroupPurchasingCrossAllianceReward;
import com.camelgames.doomsdayserver.grouppurchasing.bean.centerdb.GroupPurchasingCrossAllianceScore;
import com.camelgames.doomsdayserver.grouppurchasing.bean.centerdb.GroupPurchasingCrossServerReward;
import com.camelgames.doomsdayserver.grouppurchasing.bean.centerdb.GroupPurchasingCrossServerScore;
import com.camelgames.doomsdayserver.grouppurchasing.bean.centerdb.GroupPurchasingCrossUserScore;
import com.camelgames.doomsdayserver.grouppurchasing.bean.centerdb.GroupPurchasingLottery;
import com.camelgames.doomsdayserver.grouppurchasing.bean.centerdb.GroupPurchasingLotteryResult;
import com.camelgames.doomsdayserver.grouppurchasing.bean.centerdb.GroupPurchasingScoreOperate;
import com.camelgames.doomsdayserver.grouppurchasing.bean.gamedb.GroupPurchasingAllianceScore;
import com.camelgames.doomsdayserver.grouppurchasing.bean.gamedb.GroupPurchasingUserScore;
import com.camelgames.doomsdayserver.legendwar.LegendWarService;
import com.camelgames.doomsdayserver.legendwar.bean.LegendWar;
import com.camelgames.doomsdayserver.log.IODebugLogger;
import com.camelgames.doomsdayserver.log.IODebugLogger.IODebugItem;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.lua.server.JavaBattleEngineWrapper;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.messagepack.messages.activity.CycleGroupActivityConfMessage;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleData;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleTroopData;
import com.camelgames.doomsdayserver.messagepack.messages.conf.Conf;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCBattleFight;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCGMAddPayment;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCAllianceBossOpen;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCCatchFishCatchGetReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCCatchFishChUserInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCCatchFishPrintRankCache;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCCreatePaymentOrder;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCLogin;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPlayLaba;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCQueryLuckyDrawActivity;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSelectLuckyDrawActivitySpecial;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCTakeLuckyDrawActivity;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.grouppurchasing.RPCGroupPurchasingOpenLottery;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.grouppurchasing.RPCGroupPurchasingTestRefresh;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.minigame.RPCFightMiniGame;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.newPortfolioActivities.RPCDecorateChrisTreeOpenPanel;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.newminigame.RPCUpdateUnrivaledMonthlyCrossData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar.RPCRWDebugAddScore;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.teamracing.RPCDoTeamRacingGame;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.teamracing.RPCTrapTeamRacingMotor;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.test.RPCTestAlliance;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.test.RPCTestAllianceBuilding;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.test.RPCTestAny;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.test.RPCTestAny.Request;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.test.RPCTestAny.Response;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.test.RPCTestCreatePaymentOrder;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.test.RPCTestCycleGroup;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.test.RPCTestDiligence;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.test.RPCTestGetConf;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.test.RPCTestGetDebugIOLog;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.test.RPCTestGiveReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.test.RPCTestLogin;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.test.RPCTestMail;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.test.RPCTestRecruitHero;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.test.RPCTestRefugee;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.test.RPCTestSuperCycleGroup;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.test.RPCTestWorldStage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.threekingdom.RPCTKSetDefFormation;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar.RPCValleyWarSetFormation;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliance;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAllianceBossGlobalState;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewDebugIOItem;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewDrawItem;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLegendAlliInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLegendUserInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewRankInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTicker;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewUser;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewWebPaymentLottery;
import com.camelgames.doomsdayserver.messagepack.messages.view.minigame.ViewUnrivaledMonthlyActivityRank;
import com.camelgames.doomsdayserver.messagepack.messages.view.teamracing.ViewTeamRacingMotor;
import com.camelgames.doomsdayserver.messagepack.messages.view.teamracing.ViewTeamRacingTrapResp;
import com.camelgames.doomsdayserver.raid.AlliancePveWarService;
import com.camelgames.doomsdayserver.raid.AllianceRaidService;
import com.camelgames.doomsdayserver.royalwar.RoyalWarMailManager;
import com.camelgames.doomsdayserver.royalwar.RoyalWarRouter;
import com.camelgames.doomsdayserver.royalwar.RoyalWarService;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalWar;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalWarFlagServer;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.rpc.impl.teamracing.TeamRacingActHandler;
import com.camelgames.doomsdayserver.schedule.ActMonsterNodeRefreshTask;
import com.camelgames.doomsdayserver.schedule.BuffBuildingNodeRefreshTask;
import com.camelgames.doomsdayserver.schedule.CheckOpenPowerImproveActivityEvent;
import com.camelgames.doomsdayserver.schedule.DungeonExplorerRunAutoGroupFotTestEvent;
import com.camelgames.doomsdayserver.schedule.EmergencyTrainingStageMailEvent;
import com.camelgames.doomsdayserver.schedule.FinishAllianceHonourBuildingEvent;
import com.camelgames.doomsdayserver.schedule.MonsterNodeRefreshTask;
import com.camelgames.doomsdayserver.schedule.RefreshAllRamdonNodeEvent;
import com.camelgames.doomsdayserver.schedule.ResourceNodeRefreshTask;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.schedule.SuperResourceNodeRefreshTask;
import com.camelgames.doomsdayserver.service.AcademyTechService;
import com.camelgames.doomsdayserver.service.AccountExtService;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.AllianceBountyActivityService;
import com.camelgames.doomsdayserver.service.AllianceDailyBigBossService;
import com.camelgames.doomsdayserver.service.AllianceDailyBossService;
import com.camelgames.doomsdayserver.service.AntiBotCaptchaService;
import com.camelgames.doomsdayserver.service.AntiBotCaptchaService.BotActionRecord;
import com.camelgames.doomsdayserver.service.ArmamentService;
import com.camelgames.doomsdayserver.service.ArmyService;
import com.camelgames.doomsdayserver.service.ArtifactBossService;
import com.camelgames.doomsdayserver.service.BattlePassService;
import com.camelgames.doomsdayserver.service.BindPhoneService;
import com.camelgames.doomsdayserver.service.BotDetectService;
import com.camelgames.doomsdayserver.service.CatchFishActivityService;
import com.camelgames.doomsdayserver.service.CatchFishHistoryService;
import com.camelgames.doomsdayserver.service.CityBuffService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.CollectHeroActivityService;
import com.camelgames.doomsdayserver.service.DecorateService;
import com.camelgames.doomsdayserver.service.DefenceTowerService;
import com.camelgames.doomsdayserver.service.EmergencyTrainingActivityService;
import com.camelgames.doomsdayserver.service.EmergencyTrainingArmyService;
import com.camelgames.doomsdayserver.service.ExpeditionWarPrepareService;
import com.camelgames.doomsdayserver.service.FarmService;
import com.camelgames.doomsdayserver.service.FifthAnniversaryBpActivityService;
import com.camelgames.doomsdayserver.service.FifthAnniversaryGiveFlowerService;
import com.camelgames.doomsdayserver.service.FighterService;
import com.camelgames.doomsdayserver.service.FourthAnniversaryAnnalsActivityService;
import com.camelgames.doomsdayserver.service.FourthAnniversaryBpActivityService;
import com.camelgames.doomsdayserver.service.HeroLotteryActivityService;
import com.camelgames.doomsdayserver.service.HeroService;
import com.camelgames.doomsdayserver.service.InCityTDService;
import com.camelgames.doomsdayserver.service.InCityWarActivityService;
import com.camelgames.doomsdayserver.service.InviteService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.LuckyDrawActivityService;
import com.camelgames.doomsdayserver.service.MailService;
import com.camelgames.doomsdayserver.service.Mails;
import com.camelgames.doomsdayserver.service.MatrixService;
import com.camelgames.doomsdayserver.service.MessageAuditService;
import com.camelgames.doomsdayserver.service.MonopolyService;
import com.camelgames.doomsdayserver.service.OfflineMsgPushManager;
import com.camelgames.doomsdayserver.service.OfflineMsgService;
import com.camelgames.doomsdayserver.service.OpenPowerImproveActivityService;
import com.camelgames.doomsdayserver.service.PaymentService;
import com.camelgames.doomsdayserver.service.PopularityManager;
import com.camelgames.doomsdayserver.service.PopularityService;
import com.camelgames.doomsdayserver.service.PushNotificationService;
import com.camelgames.doomsdayserver.service.RefugeeService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.SSOService;
import com.camelgames.doomsdayserver.service.SurpriseBoxService;
import com.camelgames.doomsdayserver.service.SystemConfigService;
import com.camelgames.doomsdayserver.service.SystemPushNotificationService;
import com.camelgames.doomsdayserver.service.TitanService;
import com.camelgames.doomsdayserver.service.TowerDefenceService;
import com.camelgames.doomsdayserver.service.TroopService;
import com.camelgames.doomsdayserver.service.TutorialService;
import com.camelgames.doomsdayserver.service.UserAchieveService;
import com.camelgames.doomsdayserver.service.UserBindIDCardService;
import com.camelgames.doomsdayserver.service.UserDiligenceService;
import com.camelgames.doomsdayserver.service.UserLandService;
import com.camelgames.doomsdayserver.service.UserPrayerDonateLogService;
import com.camelgames.doomsdayserver.service.UserProtectService;
import com.camelgames.doomsdayserver.service.UserSeaShopService;
import com.camelgames.doomsdayserver.service.UserStageTaskService;
import com.camelgames.doomsdayserver.service.UserStatisticService;
import com.camelgames.doomsdayserver.service.UserSwitchService;
import com.camelgames.doomsdayserver.service.UserTaskService;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.service.WallService;
import com.camelgames.doomsdayserver.service.WebPaymentLotteryActivityService;
import com.camelgames.doomsdayserver.service.WorldStageService;
import com.camelgames.doomsdayserver.service.ZombiePetService;
import com.camelgames.doomsdayserver.service.actcollectionfornewuser.AcClActivityService;
import com.camelgames.doomsdayserver.service.actcollectionfornewuser.AcCumuLoginActivityService;
import com.camelgames.doomsdayserver.service.actcollectionfornewuser.ActCollectionService;
import com.camelgames.doomsdayserver.service.activity.ActivityConfManager;
import com.camelgames.doomsdayserver.service.activity.ActivityConfManager.ActivityDebugStatus;
import com.camelgames.doomsdayserver.service.activity.ActivityManager;
import com.camelgames.doomsdayserver.service.activity.ActivityMonsterManager;
import com.camelgames.doomsdayserver.service.activity.ActivityService;
import com.camelgames.doomsdayserver.service.activity.common.AllianceBountyActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.AllianceTreasureActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.ArtifactBossActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.BattlePassActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.CatchFishActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.CollectHeroActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.ConsumeActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.CrossLabaActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.EmergencyTrainingActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.ExpeditionWarActivityConf;
import com.camelgames.doomsdayserver.service.activity.common.ExpeditionWarActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.ExpireNotificationActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.FifthAnniversaryBpActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.FifthAnniversaryGiveFlowerActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.FourthAnniversaryAnnalsActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.FourthAnniversaryBpActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.GroupPurchasingActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.HeroLotteryActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.InCityWarActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.KillMonsterExtraActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.LegendWarActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.LuckyDrawActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.MonopolyManager;
import com.camelgames.doomsdayserver.service.activity.common.NewLotteryActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.OpenPowerImproveActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.OpenPowerImproveRanking;
import com.camelgames.doomsdayserver.service.activity.common.RoyalWarActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.SuperCarnivalIndependentActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.SurpriseBoxActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.UnrivaledMonthlyActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.ValleyWarActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.WebPaymentInvitationActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.WebPaymentLotteryActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.WebPaymentMonthlyActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.WorldBossActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.WorldBossNewActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.actcollectionfornewuser.AcClActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.actcollectionfornewuser.AcCumuLoginActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.blackfriday.BigHitActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.blackfriday.ConnectLineActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.blackfriday.CumuLoginActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.cumulativelogin.CumulativeLoginActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.dungeonexplorer.DungeonExplorerActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.teamracing.TeamRacingActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.threekingdom.ThreeKingdomActivityManager;
import com.camelgames.doomsdayserver.service.activity.cycle.CycleGroupRankActManager;
import com.camelgames.doomsdayserver.service.activity.cycle.rankborad.CycleRankBoardService;
import com.camelgames.doomsdayserver.service.alliance.AllianceAIInviteManager;
import com.camelgames.doomsdayserver.service.alliance.AllianceBossService;
import com.camelgames.doomsdayserver.service.alliance.AllianceBossWarManager;
import com.camelgames.doomsdayserver.service.alliance.AllianceBuffService;
import com.camelgames.doomsdayserver.service.alliance.AllianceBuildingService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.service.alliance.AllianceTechService;
import com.camelgames.doomsdayserver.service.antibot.BotDetectV2Service;
import com.camelgames.doomsdayserver.service.antibot.BotDetectV3Service;
import com.camelgames.doomsdayserver.service.antibot.IpSyncMapHistory;
import com.camelgames.doomsdayserver.service.antibot.UserSyncMapHistory;
import com.camelgames.doomsdayserver.service.antibot.UserSyncMapHistory.SyncMapRecord;
import com.camelgames.doomsdayserver.service.battle.BattleResultService;
import com.camelgames.doomsdayserver.service.battle.BattleService;
import com.camelgames.doomsdayserver.service.battle.NpcService;
import com.camelgames.doomsdayserver.service.blackfriday.BigHitActivityService;
import com.camelgames.doomsdayserver.service.blackfriday.ConnectLineActivityService;
import com.camelgames.doomsdayserver.service.blackfriday.CumuLoginActivityService;
import com.camelgames.doomsdayserver.service.citywar.ViceCityWarService;
import com.camelgames.doomsdayserver.service.cumulativelogin.CumulativeLoginService;
import com.camelgames.doomsdayserver.service.dungeonexplorer.DungeonExplorerService;
import com.camelgames.doomsdayserver.service.items.ItemService;
import com.camelgames.doomsdayserver.service.items.UsableItemProcessor;
import com.camelgames.doomsdayserver.service.items.processor.citybuff.AbsIconBoxSkinProcessor;
import com.camelgames.doomsdayserver.service.items.processor.citybuff.effects.IconBoxEffect19Processor;
import com.camelgames.doomsdayserver.service.items.processor.citybuff.effects.IconBoxEffect1Processor;
import com.camelgames.doomsdayserver.service.kingdomwar.KingdomBuffService;
import com.camelgames.doomsdayserver.service.kingdomwar.KingdomWarService;
import com.camelgames.doomsdayserver.service.minigame.UserMiniGameService;
import com.camelgames.doomsdayserver.service.newminigame.UnrivaledMonthlyActivityService;
import com.camelgames.doomsdayserver.service.newminigame.UserNewMiniGameService;
import com.camelgames.doomsdayserver.service.noviceguidance.NoviceGuidanceStatusService;
import com.camelgames.doomsdayserver.service.path.BigMap;
import com.camelgames.doomsdayserver.service.path.BigMapManager;
import com.camelgames.doomsdayserver.service.path.Int2;
import com.camelgames.doomsdayserver.service.path.JPSFinder;
import com.camelgames.doomsdayserver.service.path.SimpleSubgoalFinder;
import com.camelgames.doomsdayserver.service.path.SubgoalMap;
import com.camelgames.doomsdayserver.service.rank.RankUnit;
import com.camelgames.doomsdayserver.service.rank.Ranking;
import com.camelgames.doomsdayserver.service.teamracing.TeamRacingMotorService;
import com.camelgames.doomsdayserver.service.teamracing.TeamRacingService;
import com.camelgames.doomsdayserver.spacewar.SpaceWarDataManager;
import com.camelgames.doomsdayserver.spacewar.SpaceWarDbToolManager;
import com.camelgames.doomsdayserver.spacewar.SpaceWarService;
import com.camelgames.doomsdayserver.spacewar.SpaceWarTimeManager;
import com.camelgames.doomsdayserver.spacewar.bean.SpaceWar;
import com.camelgames.doomsdayserver.supercarnival.SuperCarnivalDbToolManager;
import com.camelgames.doomsdayserver.supercarnival.SuperCarnivalService;
import com.camelgames.doomsdayserver.supercarnival.centerdb.SuperCarnivalMatch;
import com.camelgames.doomsdayserver.supercarnival.centerdb.SuperCarnivalWar;
import com.camelgames.doomsdayserver.supercarnival.centerdb.SuperCarnivalWarRealm;
import com.camelgames.doomsdayserver.supercycle.SuperCycleDbToolManager;
import com.camelgames.doomsdayserver.supercycle.SuperCycleService;
import com.camelgames.doomsdayserver.supercycle.SuperCycleService.SuperCycleGroup;
import com.camelgames.doomsdayserver.supercycle.SuperCycleService.SuperCycleType;
import com.camelgames.doomsdayserver.supercycle.bean.centerdb.SuperCycleTime;
import com.camelgames.doomsdayserver.supercycle.bean.centerdb.SuperCycleWar;
import com.camelgames.doomsdayserver.supercycle.bean.centerdb.SuperCycleWarRealm;
import com.camelgames.doomsdayserver.supercycle.bean.gamedb.SuperCycleBatchOperation;
import com.camelgames.doomsdayserver.survivalwar.SurvivalWarDbToolManager;
import com.camelgames.doomsdayserver.survivalwar.SurvivalWarService;
import com.camelgames.doomsdayserver.survivalwar.SurvivalWarTimeManager;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWar;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWarFlagAlli;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWarFlagUser;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWarInspire;
import com.camelgames.doomsdayserver.threekingdom.ThreeKingdomDataManager;
import com.camelgames.doomsdayserver.threekingdom.ThreeKingdomDbToolManager;
import com.camelgames.doomsdayserver.threekingdom.ThreeKingdomRouter;
import com.camelgames.doomsdayserver.threekingdom.ThreeKingdomService;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomAct;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomActServer;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomAlliInfo;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomBreakLog;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomDefendFormation;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomFinalRankData;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomFormationLog;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomGrade;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomInspire;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomPrepareNode;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomRetreatItem;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomUserActScore;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomWar;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomWarNode;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomWarRealm;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomWarUser;
import com.camelgames.doomsdayserver.threekingdom.bean.gamedb.ThreeKingdomInspireUser;
import com.camelgames.doomsdayserver.threekingdom.bean.gamedb.TkHuntTreasureUser;
import com.camelgames.doomsdayserver.threekingdom.bean.gamedb.TkWarUserScore;
import com.camelgames.doomsdayserver.unrivaledMonthly.UnrivaledMonthlyService;
import com.camelgames.doomsdayserver.unrivaledMonthly.centerdb.UnrivaledMonthlyRecord;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.utils.StringUtil;
import com.camelgames.doomsdayserver.valleywar.ValleyWarDataManager;
import com.camelgames.doomsdayserver.valleywar.ValleyWarDbToolManager;
import com.camelgames.doomsdayserver.valleywar.ValleyWarRouter;
import com.camelgames.doomsdayserver.valleywar.ValleyWarService;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyAct;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyActServer;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyAlliInfo;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyFormation;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyGrade;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyItemTakeEffect;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyServerConfig;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyWar;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyWarFormationLog;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyWarInspire;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyWarNode;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyWarRetreatItem;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyWarUser;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyWarUserActScore;
import com.camelgames.doomsdayserver.valleywar.bean.gamedb.ValleyWarDonateUser;
import com.camelgames.doomsdayserver.valleywar.bean.gamedb.ValleyWarInspireUser;
import com.camelgames.doomsdayserver.valleywar.bean.gamedb.ValleyWarUserScore;
import com.camelgames.doomsdayserver.world.AllianceBattle;
import com.camelgames.doomsdayserver.world.AllianceBattleManager;
import com.camelgames.doomsdayserver.world.AllianceMapNode;
import com.camelgames.doomsdayserver.world.BadWordManager;
import com.camelgames.doomsdayserver.world.Battle;
import com.camelgames.doomsdayserver.world.CityNode;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.MapZone;
import com.camelgames.doomsdayserver.world.RankingManager;
import com.camelgames.doomsdayserver.world.TerritoryManager;
import com.camelgames.doomsdayserver.world.TopicHot10Manager;
import com.camelgames.doomsdayserver.world.WorldAlliPveWatcherManager;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceLockManager;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.doomsdayserver.world.WorldBattleManager;
import com.camelgames.doomsdayserver.world.WorldBossNode;
import com.camelgames.doomsdayserver.world.WorldMapManager;
import com.camelgames.doomsdayserver.world.WorldMapRegion;
import com.camelgames.doomsdayserver.world.WorldMapRegionManager;
import com.camelgames.doomsdayserver.world.WorldMission;
import com.camelgames.doomsdayserver.world.WorldMissionManager;
import com.camelgames.doomsdayserver.world.WorldStage;
import com.camelgames.doomsdayserver.world.WorldStageManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.MyMessagePack;
import com.camelgames.messages.internalrpc.RPCSSOCreateNewUser;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.MathUtils;
import com.camelgames.tools.RandomElementFactory;
import com.camelgames.tools.ServerUtility;
import com.camelgames.tools.Time;
import com.google.common.base.Strings;
import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Multimap;
import com.google.common.collect.Sets;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.core.type.filter.RegexPatternTypeFilter;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;
import sun.misc.BASE64Decoder;
import sun.misc.BASE64Encoder;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.FileInputStream;
import java.io.FileReader;
import java.io.IOException;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.MessageFormat;
import java.text.NumberFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.TimeZone;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.UUID;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.ExecutionException;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@RPCAnnotation
public class TestHandler {

    public static void main(String[] args) {
//        System.out.println("hello");
        List<Integer> a = Lists.newArrayList();
        a.add(100);
        a.add(1);
        a.sort(new Comparator<Integer>() {

            @Override
            public int compare(Integer o1, Integer o2) {
                return o1 > o2 ? -1 : 1;
            }
        });
        System.out.print( Time.startOfDay(Time.nowLong()));
    }

    @RPCMethodAnnotation
    public RPCTestCreatePaymentOrder.Response testCreateOrder(RequestContext context, RPCTestCreatePaymentOrder.Request request) {
        return null;
    }

    private void testPrintLanguage(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v3);
        if (user == null) {
            response.result = "用户不存在！";
        } else{
            TeamRacingActivityConf actConf = TeamRacingActivityManager.instance.getCurActConf();
            String title = actConf.getBase().getl10nTextNull("210", user.getLanguage());
            String content = actConf.getBase().getl10nTextNull("211", user.getLanguage(), "1", "2","3", "4", "5","6","7","8","9","10");


            response.resultList.add(title) ;
            response.resultList.add(content);
        }
    }

    public boolean testDeleteNode(RPCTestAny.Request request, RPCTestAny.Response response) {
        if ("testDeleteNode".equalsIgnoreCase(request.v1)) {
            WorldUser worldUser = WorldUserManager.getInstance().getUserRead(request.v4);
            MapNodeManager.getInstance().getMapNodeWrite(worldUser.getCityNodeId()).delete();
            UserInfo user = AccountService.instance.getUserInfo(request.v4);
            user.setCityNodeId(request.v5);
            AccountService.instance.update(user);
            return true;
        }
        return false;
    }

    @RPCMethodAnnotation
    public RPCTestAny.Response testAny(RequestContext context, RPCTestAny.Request request) throws Exception {
        RPCTestAny.Response response = new RPCTestAny.Response();
        if (!ConstantConfig.is_allow_gm_api) {
            return response;
        }
        if (testDeleteNode(request, response)) {
            return response;
        }
        if ("startmarch".equals(request.v2)) {
            List<Integer> users = Lists.newArrayList(1185, 1360, 1439, 1441, 1498, 1580, 1593, 1607, 1613, 1623, 1689, 1691, 1692, 1852, 1967, 2079, 2081, 2131, 2215, 2264, 2265, 2270, 2273, 2306,
                    2309, 2363, 2376, 2859, 2860, 2861, 2862, 2863, 2864, 2865, 2866, 2867, 2868, 2869, 2870, 2871, 2872, 2873, 2874, 2875, 2876, 2877, 2878, 2879, 2880, 2881, 2882, 2883, 2884, 2885,
                    2886, 2887, 2888, 2889, 2890, 2891, 2892, 2893, 2894, 2895, 2896, 2897, 2898, 2899, 2961, 21317, 21321, 21440, 21446, 21447, 21451, 21452, 21454, 21455, 21458, 21460, 21464, 21466,
                    21467, 21469, 21476, 21477, 21479, 21480, 21481, 21484, 21485, 21487, 21501, 21505, 21519, 21524, 21530, 21533, 21538, 21539, 21547);
            Map<Integer, Integer> allSoldiers = GameUtility.convertIntListToMap(Lists.newArrayList(33620109, 100, 33619988, (int) (2000 * Math.random()), 33620010, (int) (2000 * Math.random()),
                    33620014, (int) (2000 * Math.random()), 33619997, (int) (2000 * Math.random()), 33620013, (int) (2000 * Math.random()), 33619982, (int) (120 * Math.random()), 33619991, (int) (2000
                            * Math.random()), 33620024, (int) (2000 * Math.random())));

            for (int uid : users) {
                UserInfo def1 = AccountService.instance.getUserInfo(uid);
                TroopService.instance.safeRemoveTroops(uid);
                TroopInfo defTroop1 = new TroopInfo(allSoldiers);
                defTroop1.setUserId(uid);
                TroopService.instance.create(defTroop1);
                TroopService.instance.startMarch(defTroop1, def1.getCityNodeId(), 16777L, MarchType.attack, null, MarchTimeType.Calc, false);
            }
        }

        if ("recoverSuperResource".equals(request.v2)) {
            int x = request.v4.intValue();
            int y = request.v5.intValue();
            long nodeId = MapNode.toId(x, y);
            MapNode node = MapNodeManager.getInstance().getMapNodeRead(nodeId);
            if (TerritoryManager.instance.getTerritoryCurrentAlliance(nodeId) == 0) {
                response.result = "节点不属于任何联盟!";
                return response;
            }
            if (!node.isSuperResourceNode()) {
                response.result = "节点不是超级矿!";
                return response;
            }
            ResourceNodeInfo nodeInfo = FarmService.instance.getResourceNodeInfoByNodeId(node.getId());
            FarmService.instance.startRecover(nodeInfo);
            response.result = "操作成功";
            return response;
        } else if ("setSuperResourceLeft".equals(request.v2)) {
            testSetSuperResourceLeft(request, response);
        } else if ("setSuperResourceRecoverTime".equals(request.v2)) {
            testSetSuperResourceRecoverTime(request, response);
        }

        if ("clearstartmarch".equals(request.v2)) {
            List<Integer> users = Lists.newArrayList(1185, 1360, 1439, 1441, 1498, 1580, 1593, 1607, 1613, 1623, 1689, 1691, 1692, 1852, 1967, 2079, 2081, 2131, 2215, 2264, 2265, 2270, 2273, 2306,
                    2309, 2363, 2376, 2859, 2860, 2861, 2862, 2863, 2864, 2865, 2866, 2867, 2868, 2869, 2870, 2871, 2872, 2873, 2874, 2875, 2876, 2877, 2878, 2879, 2880, 2881, 2882, 2883, 2884, 2885,
                    2886, 2887, 2888, 2889, 2890, 2891, 2892, 2893, 2894, 2895, 2896, 2897, 2898, 2899, 2961, 21317, 21321, 21440, 21446, 21447, 21451, 21452, 21454, 21455, 21458, 21460, 21464, 21466,
                    21467, 21469, 21476, 21477, 21479, 21480, 21481, 21484, 21485, 21487, 21501, 21505, 21519, 21524, 21530, 21533, 21538, 21539, 21547);
            for (int uid : users) {
                TroopService.instance.safeRemoveTroops(uid);
            }
        }
        if ("testPrintLanguage".equals(request.v2)) {
            testPrintLanguage(context, request, response);
        }else
        if ("resetCrossKingdomWar".equals(request.v2)) {
            UserInfo user = AccountService.instance.getUserInfo(request.v4);
            user.setJumpedCrossWar(false);
            user.setJumpedCityNodeId(0);
            user.setJumpedServerId(-1);
            AccountService.instance.update(user);
        } else if ("kingdomwar".equals(request.v2)) {
            KingdomWarStatus status = KingdomWarStatus.valueOf(request.v1);
            CrossKingdomWar cwar = CrossKingdomWarService.instance.getCurrentWar();
            if (cwar != null) {
                CrossKingdomWarFightService.instance.test(status);
            } else {
                KingdomWarService.instance.test(status);
            }
        } else if ("vicecitywar".equals(request.v2)) {
            ViceCityWarStatus status = ViceCityWarStatus.valueOf(request.v1);
            ViceCityWarService.instance.test(status);
        } else if ("modifyViceCityWarStartTime".equals(request.v2)) {
            Date beginFinishTime = parseTime(request.v3);
            if (beginFinishTime == null) {
                response.result = "开始结束时间输入错误!";
                return response;
            }
            ViceCityWarService.instance.testChangeFightTime((int) (beginFinishTime.getTime() / 1000));
        } else if ("modifyKingdomWarStartTime".equals(request.v2)) {
            Date beginFinishTime = parseTime(request.v3);
            if (beginFinishTime == null) {
                response.result = "开始结束时间输入错误!";
                return response;
            }
            KingdomWarService.instance.testChangeStartCrownFightTime(response, (int) (beginFinishTime.getTime() / 1000));
        } else if ("invite".equals(request.v2)) {
            if ("add_inv".equals(request.v3)) {
                InviteService.instance.inviteSuccess(request.v4, request.v5);
            } else if ("pay".equals(request.v3)) {
                InviteService.instance.paymentSuccess(request.v4, request.v5.intValue());
            }
            if ("pay".equals(request.v3)) {
                InviteService.instance.paymentSuccess(request.v4, request.v5.intValue());
            }
        } else if ("remove_node".equals(request.v2)) {
            for (int x = 100; x < 100 + 7 * 2; x++) {
                for (int y = 100; y < 100 + 5 * 2; y++) {
                    LoggerService.debug("x:{},y:{}", x, y);
                    long nodeId = MapNode.toId(x, y);
                    MapNode node = MapNodeManager.getInstance().getMapNodeWrite(nodeId);
                    if (node != null) {
                        node.delete();
                    }
                }
            }
        } else if ("remove_node".equals(request.v2)) {
            int startX = 50;
            int startY = 50;
            for (int x = startX; x < startX + 7 * 2; x++) {
                for (int y = startY; y < startY + 5 * 2; y++) {
                    LoggerService.debug("x:{},y:{}", x, y);
                    long nodeId = MapNode.toId(x, y);
                    MapNode node = MapNodeManager.getInstance().getMapNodeWrite(nodeId);
                    if (node != null) {
                        node.delete();
                    }
                }
            }
        } else if ("mypay".equals(request.v3)) {
            com.camelgames.PaymentDelivery.requireExternal();
            PaymentOrder order = PaymentService.instance.findPaymentOrder(request.v2);
            PaymentService.instance.paySuccess(order, null, null);
        } else if ("testpay".equals(request.v2)) {
            com.camelgames.PaymentDelivery.requireExternal();
            long userId = request.v4;
            UserInfo user = AccountService.instance.getUserInfo(userId);
            PaymentOrder order = PaymentService.instance.createOrder(request.v4, request.v5.intValue());
            PaymentService.instance.paySuccess(order, user.getAOZCoinMap(), null);
            order.setStatus(3);
            PaymentService.instance.updatePaymentOrder(order);
        } else if ("attack".equals(request.v2)) {
            String[] strs = request.v3.split(",");
            for (String str : strs) {
                long userId = Long.parseLong(str);
                long nodeId = request.v4;
                UserInfo userInfo = AccountService.instance.getUserInfo(userId);
                Map<Integer, Integer> allSoldiers = GameUtility.convertIntListToMap(Lists.newArrayList(33619988, 2000, 33620010, 2000, 33620014, 2000, 33619997, 2000, 33620013, 2000, 33619982, 120,
                        33619991, 2000, 33620024, 2000));
                TroopInfo troopInfo = new TroopInfo(allSoldiers);
                troopInfo.setUserId(userId);
                TroopService.instance.create(troopInfo);
                TroopService.instance.startMarch(troopInfo, userInfo.getCityNodeId(), nodeId, MarchType.attack, null);
            }
        } else if ("retreat".equals(request.v2)) {
            long userId = Integer.parseInt(request.v3);
            UserInfo user = AccountService.instance.getUserInfo(userId);
            List<TroopInfo> troops = TroopService.instance.getTroopInfoList(userId);
            for (TroopInfo troop : troops) {
                if (troop.getStatus() == TroopStatus.battle) {
                    MapNode mapNode = MapNodeManager.getInstance().getMapNodeWrite(troop.getToNodeId());
                    Battle battle = WorldBattleManager.getInstance().getBattleWrite(mapNode.getBattleId());
                    BattleService.instance.startRetreatBattle(battle, mapNode, user.getId());
                }
            }
        } else if ("find_node".equals(request.v2)) {
            MapNode node = WorldMapManager.instance.findNearestNode(Integer.parseInt(request.v3), GlobalType.mapOilMine, 5, 5, 1);
            LoggerService.debug("" + node.getId());
        } else if ("common_activity".equals(request.v2)) {
            Long activityTypeInt = request.v4;
            if (activityTypeInt == null) {
                return response;
            }
            final ActivityType type = IdEnum.get(ActivityType.class, activityTypeInt.intValue());
            switch (type) {
                case killMonsterExtra:
                    List<Reward> rewards = KillMonsterExtraActivityManager.instance.getReward(request.v5.intValue());
                    response.result = JsonUtils.toString(RewardUtil.toList(rewards));
                default:
                    break;
            }
        } else if ("change_city_level".equals(request.v2)) {
            UserInfo user = parseUserInfo(request.v1);
            if (user == null) {
                response.result = "没有找到用户消息";
            } else {
                int level = -1;
                try {
                    level = ConfUtil.getDataLevel(Integer.parseInt(request.v3));
                } catch (Exception e) {

                }
                response.result = testModifyCityLevel(user, level);
            }
        } else if ("change_wall_level".equals(request.v2)) {
            UserInfo user = parseUserInfo(request.v1);
            if (user == null) {
                response.result = "没有找到用户消息";
            } else {
                int level = -1;
                try {
                    level = ConfUtil.getDataLevel(Integer.parseInt(request.v3));
                } catch (Exception e) {
                }
                response.result = testModifyWallLevel(user, level);
            }
        } else if ("reset_defence_tower_level".equals(request.v2)) {
            UserInfo user = parseUserInfo(request.v1);
            if (user == null) {
                response.result = "没有找到用户消息";
            } else {
                response.resultList = testResetDefenceTower(user);
            }
        } else if ("change_land_block".equals(request.v2)) {
            UserInfo user = parseUserInfo(request.v1);
            if (user == null) {
                response.result = "没有找到用户消息";
            } else {
                response.result = testModifyLandBlock(user, request.v3);
            }
        } else if ("create_new_account".equals(request.v2)) {
            response.resultList = testCreateMultiAccount(request.v1);
        } else if ("test_tutorial".equalsIgnoreCase(request.v2)) {
            response.result = testTutorial(request.v1);
        } else if ("test_trans".equalsIgnoreCase(request.v1)) {
            response.result = testTrans(request);
        }else if ("reset_alliance_skill_donate_count".equals(request.v2)) {
            response.result = testRestAllianceSkillDonateCount(request.v1);
        } else if ("list_effect".equals(request.v2)) {
            UserInfo user = parseUserInfo(request.v1);
            if (user == null) {
                response.result = "没有找到用户消息";
            } else {
                response.resultList = testListEffect(user);
            }
        } else if ("test_battle_compare".equals(request.v2)) {
            testBattleCompare(request, response);
        } else if ("test_battle_result".equals(request.v2)) {
            BattleResultService.instance.testBattleResult(request, response);
        } else if ("test_send_battle_replay".equals(request.v2)) {
            testSendBattleReplay(request, response);
        } else if ("test_battle_replay_performance".equals(request.v2)) {
            testBattleReplayPerformance(request, response);
        } else if ("query_battle_engine_status".equals(request.v2)) {
            testQueryBattleEngineStatus(request, response);
        } else if ("list_effect_by_source1".equals(request.v2)) {
            UserInfo user = parseUserInfo(request.v1);
            if (user == null) {
                response.result = "没有找到用户消息";
            } else {
                response.resultList = testListEffectBySource1(user);
            }
        } else if ("list_effect_by_source2".equals(request.v2)) {
            UserInfo user = parseUserInfo(request.v1);
            if (user == null) {
                response.result = "没有找到用户消息";
            } else {
                response.resultList = testListEffectBySource2(user);
            }
        } else if ("modify_effect_in_memory".equals(request.v2)) {
            testModifyEffectInMemory(request, response);
        } else if ("list_npc4".equals(request.v2)) {
            UserInfo user = parseUserInfo(request.v1);
            if (user == null) {
                response.result = "没有找到用户信息";
            } else {
                response.resultList = testListValidNpc4(user);
            }
        } else if ("compute_path".equals(request.v2)) {
            response.resultList = testGetpath(request.v4.intValue(), request.v5.intValue(), request.v6.intValue(), request.v7.intValue());
        } else if ("subgoal_info".equals(request.v2)) {
            response.resultList = testSubgoalInfo();
        } else if ("subgoal_path".equals(request.v2)) {
            response.resultList = testSubgoalPath(request.v4.intValue(), request.v5.intValue(), request.v6.intValue(), request.v7.intValue());
        } else if ("subgoal_test".equals(request.v2)) {
            response.resultList = testSubgoalPathStress(request.v4.intValue(), request.v5.intValue());
        } else if ("jps_test".equals(request.v2)) {
            response.resultList = testJPSPathStress(request.v4.intValue(), request.v5.intValue());
        } else if ("jps_combine_subgoal_test".equals(request.v2)) {
            response.resultList = testJPSCombineSubgoalPathStress(request.v4.intValue(), request.v5.intValue());
        } else if ("forbidden_area_check".equals(request.v2)) {
            response.resultList = testForbiddenAreaCheck();
        } else if ("decoration_area_check".equals(request.v2)) {
            response.resultList = testDecorationAreaCheck();
        } else if ("zones_near_by_line_compare".equals(request.v2)) {
            response.resultList = testZonesNearByLineCompare(request.v5.intValue());
        } else if ("zones_near_by_line".equals(request.v2)) {
            response.resultList = testZonesNearByLine(request.v4.intValue(), request.v5.intValue(), request.v6.intValue(), request.v7.intValue());
        } else if ("path_bypass_blackland".equals(request.v2)) {
            response.resultList = testPathBypassBlackland();
        } else if ("reset_rem_kill_count".equals(request.v2)) {
            UserInfo user = parseUserInfo(request.v1);
            if (user == null) {
                response.result = "没有找到用户消息";
            } else {
                UserPveInfo pve = NpcService.instance.getUserPveInfo(user);
                pve.refreshRemKill();
                NpcService.instance.update(pve);
                response.result = "重置玩家今天的遗迹次数成功!";
            }
        } else if ("reset_rem_kill_progress".equals(request.v2)) {
            UserInfo user = parseUserInfo(request.v1);
            if (user == null) {
                response.result = "没有找到用户消息";
            } else {
                UserPveInfo pve = NpcService.instance.getUserPveInfo(user);
                pve.testResetRemPass();
                NpcService.instance.update(pve);
                response.result = "玩家所有遗迹进度均清零!";
            }
        } else if ("reset_challenge_count".equals(request.v2)) {
            UserInfo user = parseUserInfo(request.v1);
            if (user == null) {
                response.result = "没有找到用户消息";
            } else {
                UserPveInfo pve = NpcService.instance.getUserPveInfo(user);
                pve.setLastRefreshChallengeCountTime(0);
                NpcService.instance.update(pve);
                WorldUser worldUser = WorldUserManager.getInstance().getUserWrite(user.getId());
                worldUser.setLastDailyRefreshTime(0);
                worldUser.update();
                response.result = "玩家王者挑战次数重置，在玩家下次和服务器通讯的时候自动刷新!";
            }
        } else if ("change_rem_kill_progress".equals(request.v2)) {
            UserInfo user = parseUserInfo(request.v1);
            if (user == null) {
                response.result = "没有找到用户消息";
            } else {
                UserPveInfo pve = NpcService.instance.getUserPveInfo(user);
                int remId = Integer.parseInt(request.v3);
                RemKillBaseConf conf = ConfigManager.getInstance().getRemKillBaseConfMap().get(remId);
                if (conf == null) {
                    response.result = "没有找到遗迹 " + remId + " 的配置！";
                } else {
                    int progress = ConfUtil.getDataLevel(request.v4.intValue());
                    if (progress >= 0 && progress < conf.getLevelConfs().size()) {
                        pve.testSetRemPass(remId, progress);
                        NpcService.instance.update(pve);
                        response.result = "设置遗迹进度成功！";
                    } else {
                        response.result = "没有找到遗迹 " + remId + " 小关卡 " + request.v4 + " 的配置!";
                    }
                }
            }
        } else if ("test_region_info".equals(request.v2)) {
            testRegionInfo(response);
        } else if ("test_march_army".equals(request.v2)) {
            testMarchArmy(request, response);
        } else if ("query_cycle_group_info".equals(request.v2)) {
            testQueryCycleGroupInfo(response);
        } else if ("forecast_next_cycle_time".equals(request.v2)) {
            testForecastNextCycleTime(response);
        } else if ("finish_cycle_group".equals(request.v2)) {
            testFinishCycleGroup(response);
        } else if ("reset_cycle_group_score".equals(request.v2)) {
            testResetCycleGroupScore(request, response);
        } else if ("add_cycle_group_power_score".equals(request.v2)) {
            testAddCycleGroupPower(request, response);
        } else if ("add_cycle_group_collectResource_score".equals(request.v2)) {
            testAddCycleGroupCollectResource(request, response);
        } else if ("add_cycle_group_produceSoldier_score".equals(request.v2)) {
            testAddCycleGroupProduceSoldier(request, response);
        } else if ("add_cycle_group_killSoldier_score".equals(request.v2)) {
            testAddCycleGroupKillSoldier(request, response);
        } else if ("add_cycle_group_killmonster_score".equals(request.v2)) {
            testAddCycleGroupKillMonster(request, response);
        } else if ("query_super_cycle_info".equals(request.v2)) {
            testQuerySuperCycleInfo(response);
        } else if ("test_finish_super_cycle".equals(request.v2)) {
            testFinishSuperCycle(response);
        } else if ("add_super_cycle_score".equals(request.v2)) {
            testAddSuperCycleScore(request, response);
        } else if ("create_super_cycle_time".equals(request.v2)) {
            testCreateSuperCycleTime(response);
        } else if ("test_payment".equals(request.v2)) {
            testPayment(context, request, response);
        } else if ("test_check_package".equals(request.v2)) {
            checkPaymentPackage(context, request, response);
        } else if ("test_RefreshMonthCardShop".equals(request.v2)) {
            testRefreshMonthCardShop(context, request, response);
        } else if ("test_march_stress_test".equals(request.v2)) {
            testMarchStressTest(context, request, response);
        } else if ("test_march_fight_stress_test".equals(request.v2)) {
            testMarchFightStressTest(context, request, response);
        } else if ("test_recall_alliance_troop".equals(request.v2)) {
            testRecallAllianceTroop(context, request, response);
        } else if ("test_high_energe_ore".equals(request.v2)) {
            testHighEnergeOre(context, request, response);
        } else if ("test_hospital_help_count".equals(request.v2)) {
            testHospitalHelpCount(context, request, response);
        } else if ("test_query_world_boss".equals(request.v2)) {
            testQueryWorldBoss(context, response);
        } else if ("test_set_world_boss_end".equals(request.v2)) {
            testSetWorldBossEnd(context, request, response);
        } else if ("test_set_world_boss_start".equals(request.v2)) {
            testSetWorldBossStart(context, request, response);
        } else if ("test_set_world_boss_past".equals(request.v2)) {
            testSetWorldBossPast(context, request, response);
        } else if ("test_set_world_boss_level".equals(request.v2)) {
            testSetWorldBossLevel(context, request, response);
        } else if ("test_set_world_boss_attackcount".equals(request.v2)) {
            testResetWorldBossAttackCount(context, request, response);
        } else if ("test_send_world_boss_rankreward".equals(request.v2)) {
            testSendWorldBossRankReward(context, request, response);
        } else if ("test_set_world_boss_ticker".equals(request.v2)) {
            testSetWorldBossTicker(context, request, response);
        } else if ("test_query_world_boss_new".equals(request.v2)) {
            testQueryWorldBossNew(context, response);
        } else if ("test_set_world_boss_new_end".equals(request.v2)) {
            testSetWorldBossNewEnd(context, request, response);
        } else if ("test_set_world_boss_new_start".equals(request.v2)) {
            testSetWorldBossNewStart(context, request, response);
        } else if ("test_set_world_boss_new_past".equals(request.v2)) {
            testSetWorldBossNewPast(context, request, response);
        } else if ("test_set_world_boss_new_attackcount".equals(request.v2)) {
            testResetWorldBossNewAttackCount(context, request, response);
        } else if ("test_send_world_boss_new_rankreward".equals(request.v2)) {
            testSendWorldBossNewRankReward(context, request, response);
        } else if ("test_set_world_boss_new_ticker".equals(request.v2)) {
            testSetWorldBossNewTicker(context, request, response);
        } else if ("test_query_artifact_boss".equals(request.v2)) {
            testQueryArtifactBoss(context, response);
        } else if ("test_set_artifact_boss_start".equals(request.v2)) {
            testSetArtifactBossStart(context, request, response);
        } else if ("test_set_artifact_boss_end".equals(request.v2)) {
            testSetArtifactBossEnd(context, request, response);
        } else if ("test_query_alliance_boss".equals(request.v2)) {
            testQueryAllianceBoss(context, request, response);
        } else if ("test_reset_alliance_boss".equals(request.v2)) {
            testResetAllianceBoss(context, request, response);
        } else if ("test_set_global_alliance_boss_end".equals(request.v2)) {
            testSetGlobalAllianceBossEnd(context, request, response);
        } else if ("test_set_global_alliance_boss_reward".equals(request.v2)) {
            testSetGlobalAllianceBossRewardTime(context, request, response);
        } else if ("test_reset_global_alliance_boss".equals(request.v2)) {
            testResetGlobalAllianceBoss(context, request, response);
        } else if ("test_disable_global_alliance_boss".equals(request.v2)) {
            testDisableGlobalAllianceBoss(context, request, response);
        } else if ("test_enable_global_alliance_boss".equals(request.v2)) {
            testEnableGlobalAllianceBoss(context, request, response);
        } else if ("test_change_alliance_boss_territory_size".equals(request.v2)) {
            testChangeAllianceBossTerritorySize(context, request, response);
        } else if ("test_set_alliance_boss_wave".equals(request.v2)) {
            testSetAllianceBossWave(context, request, response);
        } else if ("test_reset_alliance_boss_global_final_wave".equals(request.v2)) {
            testResetAllianceBossGlobalFinalWave(context, request, response);
        } else if ("test_query_alliance_boss_attack".equals(request.v2)) {
            testQueryAllianceBossAttack(context, request, response);
        } else if ("test_set_alliance_boss_attack".equals(request.v2)) {
            testSetAllianceBossAttack(context, request, response);
        } else if ("test_set_alliance_boss_increase_rate".equals(request.v2)) {
            testSetAllianceBossIncreaseRate(context, request, response);
        } else if ("test_compute_alliance_boss_next_increase_rate".equals(request.v2)) {
            testComputeAllianceBossNextIncreaseRate(context, request, response);
        } else if ("test_reset_alliance_daily_boss_attackcount".equals(request.v2)) {
            testResetAllianceDailyBossAttackCount(context, request, response);
        } else if ("test_query_alliance_daily_boss".equals(request.v2)) {
            testQueryAllianceDailyBoss(context, request, response);
        } else if ("test_set_alliance_daily_boss_progress".equals(request.v2)) {
            testSetAllianceDailyBossProgress(context, request, response);
        } else if ("resetAllianceBossForBig".equals(request.v2)) {
            resetAllianceBossForBig(context, request, response);
        } else if ("setAllianceServerSendRewardTime".equals(request.v2)) {
            setAllianceServerSendRewardTime(context, request, response);
        } else if ("resetBigBossFightTimeAndUserHistoryData".equals(request.v2)) {
            resetBigBossFightTimeAndUserHistoryData(context, request, response);
        } else if ("getAllianceBigBossTime".equals(request.v2)) {
            getAllianceBigBossTime(context, request, response);
        } else if ("test_query_lucky_draw_activity_status".equals(request.v2)) {
            testQueryLuckyDrawStatus(context, request, response);
        } else if ("test_reset_lucky_draw_notice".equals(request.v2)) {
            testResetLuckyDrawNotice(context, request, response);
        } else if ("test_send_lucky_draw_mail".equals(request.v2)) {
            testSendLuckyDrawMail(context, request, response);
        } else if ("test_reset_lucky_draw_mail".equals(request.v2)) {
            testResetLuckyDrawMail(context, request, response);
        } else if ("test_lucky_draw_stats".equals(request.v2)) {
            testLuckyDrawStats(context, request, response);
        } else if ("test_reset_lucky_draw_remind_mail".equals(request.v2)) {
            testResetLuckyDrawRemindMail(context, request, response);
        } else if ("test_reset_tower_defence".equals(request.v2)) {
            testResetTowerDefence(context, request, response);
        } else if ("test_set_tower_defence_progress".equals(request.v2)) {
            testSetTowerDefenceProgress(context, request, response);
        } else if ("test_endless_td_random_reward".equals(request.v2)) {
            testEndlessTDRandomReward(context, request, response);
        } else if ("test_reset_td_endless".equals(request.v2)) {
            testResetTDEndless(context, request, response);
        } else if ("test_add_td_endless_resource".equals(request.v2)) {
            testAddTDEndlessResource(context, request, response);
        } else if ("test_query_td_endless_log".equals(request.v2)) {
            testQueryAddTDEndlessResource(context, request, response);
        } else if ("test_set_td_endless_progress".equals(request.v2)) {
            testSetTDEndlessProgress(context, request, response);
        } else if ("test_reset_monster_kill".equals(request.v2)) {
            NpcService.instance.testResetAllMonsterKill();
            ScheduleEventManager.instance.submit(new MonsterNodeRefreshTask(Time.nowLong(), 1000, null));
            response.result = "已经重置所有人的杀怪计数，后台重置怪物线程在1秒以后启动，完全刷新需要等待5分钟左右，请保证这个时候服务器没有人重启，否则会被打断";
        } else if ("test_view_global_monster_kill".equals(request.v2)) {
            response.resultList = NpcService.instance.testViewGlobalMonsterKill();
        } else if ("test_add_monster_kill".equals(request.v2)) {
            if (StringUtils.isEmpty(request.v1) || StringUtils.isEmpty(request.v3)) {
                response.result = "怪物等级或者怪物数量为空!";
            } else {
                NpcService.instance.testAddMonsterKill(ConfUtil.getDataLevel(Integer.parseInt(request.v1)), Integer.parseInt(request.v3));
                response.result = "临时增加怪物击杀数成功!";
                response.resultList = NpcService.instance.testViewGlobalMonsterKill();
            }
        } else if ("test_view_region_node_stats".equals(request.v2)) {
            response.resultList = WorldMapRegionManager.instance.testViewRegionNodeInfo();
        } else if ("test_view_region_artifactBoss_prob".equals(request.v2)) {
            testViewRegionArtifactBossProb(context, request, response);
        } else if ("test_add_artifactBoss_kill".equals(request.v2)) {
            testAddArtifactBossKilll(context, request, response);
        } else if ("test_set_artifactBoss_refreshtime".equals(request.v2)) {
            testSetArtifactBossRefreshTime(context, request, response);
        } else if ("reset_alliance_raid_count".equals(request.v2)) {
            testResetAllianceRaidCount(context, request, response);
        } else if ("open_all_alliance_raid_level".equals(request.v2)) {
            testOpenAllAllianceRaidLevel(context, request, response);
        } else if ("test_query_user_by_citylevel".equals(request.v2)) {
            testQueryUserByCityLevel(context, request, response);
        } else if ("test_query_citylevel_count".equals(request.v2)) {
            testQueryCityLevelCount(context, request, response);
        } else if ("test_query_space_war".equals(request.v2)) {
            testQuerySpaceWar(context, request, response);
        } else if ("test_create_space_war".equals(request.v2)) {
            testCreateSpaceWar(context, request, response);
        } else if ("test_change_space_war".equals(request.v2)) {
            testChangeSpaceWar(context, request, response);
        } else if ("test_change_super_carnival_war".equals(request.v2)) {
            testChangeSuperCarnivalWar(context, request, response);
        } else if ("reset_user_bind_phone".equals(request.v2)) {
            testResetUserBindPhone(context, request, response);
        } else if ("reset_phone_count".equals(request.v2)) {
            testResetPhoneCount(context, request, response);
        } else if ("test_add_td_endless_score".equals(request.v2)) {
            testAddTdEndlessScore(context, request, response);
        } else if ("test_reset_td_endless_week_rank".equals(request.v2)) {
            testResetTdEndlessWeekRank(context, request, response);
        } else if ("test_set_push_token".equals(request.v2)) {
            testSetPushToken(context, request, response);
        } else if ("test_query_push_token".equals(request.v2)) {
            testQueryPushToken(context, request, response);
        } else if ("test_send_push_token".equals(request.v2)) {
            testSendPush(context, request, response);
        } else if ("test_send_firebase_push".equals(request.v2)) {
            testSendNodtification(request);
        } else if ("test_query_city_buff".equals(request.v2)) {
            testQueryCityBuff(context, request, response);
        } else if ("test_add_city_fake_burning".equals(request.v2)) {
            testAddCityFakeBurning(context, request, response);
        } else if ("test_delete_city_buff".equals(request.v2)) {
            testDeleteCityBuff(context, request, response);
        } else if ("test_add_city_buff".equals(request.v2)) {
            testAddCityBuff(context, request, response);
        } else if ("test_add_title_buff".equals(request.v2)) {
            testAddTitleBuff(context, request, response);
        } else if ("test_clear_cur_reparation".equals(request.v2)) {
            testClearCurReparation(context, request, response);
        } else if ("test_clear_city_warcd".equals(request.v2)) {
            testClearCityWarCd(context, request, response);
        } else if ("test_clear_city_war_core_chip".equals(request.v2)) {
            testClearCityWarCoreChip(context, request, response);
        } else if ("test_clear_city_war_fight_cnt".equals(request.v2)) {
            testClearCityWarFightCount(context, request, response);
        } else if ("test_reset_in_citywar_activity_weapon".equals(request.v2)) {
            testResetInCitywarActivityWeapon(context, request, response);
        } else if ("test_reset_in_citywar_activity_refund".equals(request.v2)) {
            testResetInCityWarActivityRefund(context, request, response);
        } else if ("test_ch_in_city_war_weapon_level".equals(request.v1)) {
            testChInCityWarActivityWeaponLevel(context, request, response);
        } else if ("test_reset_in_city_war_guide".equals(request.v1)) {
            testResetInCitywarActivityGuide(context, request, response);
        } else if ("test_in_city_war_weapon_power".equals(request.v1)) {
            testInCityWarActivityWeaponPower(context, request, response);
        } else if ("test_ai_query_alliance".equals(request.v2)) {
            testAiQueryAlliance(context, request, response);
        } else if ("test_ai_query_user".equals(request.v2)) {
            testAiQueryUser(context, request, response);
        } else if ("test_ai_invite".equals(request.v2)) {
            testAiInvite(context, request, response);
        } else if ("list_alliance_buff".equals(request.v2)) {
            testListAllianceBuff(context, request, response);
        } else if ("modify_alliance_buff".equals(request.v2)) {
            testModifyAllianceBuff(context, request, response);
        } else if ("modify_kingdom_buff".equals(request.v2)) {
            testModifyKingdomBuff(context, request, response);
        } else if ("updateAllianceLastInviteTime".equals(request.v2)) {
            testUpdateInviteTime(context, request, response);
        }  else if ("updateAllianceStore".equals(request.v2)) {
            updateAllianceStore(context, request, response);
        } else if ("test_set_lastsynctime".equals(request.v2)) {
            testSetLastSyncTime(context, request, response);
        } else if ("test_check_comeback".equals(request.v2)) {
            testCheckComeback(context, request, response);
        } else if ("test_zombie_level".equals(request.v2)) {
            testSetZombieLevel(context, request, response);
        } else if ("test_zombie_reset".equals(request.v2)) {
            testResetZombie(context, request, response);
        } else if ("test_zombie_list_skill".equals(request.v2)) {
            testListZombieSkill(context, request, response);
        } else if ("test_zombie_reset_skill_cd".equals(request.v2)) {
            testResetZombieSkillCD(context, request, response);
        } else if ("test_alliance_treasure_reset".equals(request.v2)) {
            testAllianceTreasureReset(context, request, response);
        } else if ("test_alliance_treasure_user_add_mojo".equals(request.v2)) {
            testAllianceTreasureUserAddMojo(context, request, response);
        } else if ("test_super_attribute_random".equals(request.v1)) {
            testHeroSuperAttributeRandom(context, request, response);
        } else if ("test_add_super_attribute".equals(request.v1)) {
            testAddSuperAttribute(context, request, response);
        } else if ("test_reforge_super_attribute".equals(request.v1)) {
            testReforgeSuperAttribute(context, request, response);
        } else if ("test_substitute_super_attribute".equals(request.v1)) {
            testSubstituteSuperAttribute(context, request, response);
        } else if ("test_upgrade_super_attribute".equals(request.v1)) {
            testUpgradeSuperAttribute(context, request, response);
        } else if ("test_reset_super_attribute".equals(request.v1)) {
            testResetSuperAttribute(context, request, response);
        } else if ("test_random_super_attribute_cost".equals(request.v1)) {
            testBatchRandomSuperAttributeCost(context, request, response);
        } else if ("test_reset_new_lottery_play_times".equals(request.v1)) {
            testResetNewLotteryPlayTimes(context, request, response);
        } else if ("test_new_lottery_mail".equals(request.v1)) {
            testNewLotteryMail(context, request, response);
        } else if ("test_query_battlepass".equals(request.v2)) {
            testQueryBattlePass(context, request, response);
        } else if ("test_set_battlepass_score".equals(request.v2)) {
            testSetBattlepassScore(context, request, response);
        } else if ("test_reset_battlepass_reward".equals(request.v2)) {
            testResetBattlepassReward(context, request, response);
        } else if ("test_set_battlepass_task_progress".equals(request.v2)) {
            testSetBattlepassTaskProgress(context, request, response);
        } else if ("test_reset_battlepass_task".equals(request.v2)) {
            testResetBattlepassTask(context, request, response);
        } else if ("test_battlepass_chest_prob".equals(request.v2)) {
            testBattlepassChestProb(context, request, response);
        } else if ("test_reset_cross_mine_local_user".equals(request.v2)) {
            testResetCrossMineLocalUser(context, request, response);
        } else if ("test_cross_laba".equals(request.v2)) {
            testCrossLaba(context, request, response);
        } else if ("test_query_activity_conf_status".equals(request.v2)) {
            testQueryActivityConfStatus(context, request, response);
        } else if ("test_query_message_audit_status".equals(request.v2)) {
            testQueryMessageAuditStatus(context, request, response);
        } else if ("test_modify_message_audit_status".equals(request.v2)) {
            testModifyMessageAuditStatus(context, request, response);
        } else if ("test_query_captcha_status".equals(request.v2)) {
            testQueryCaptchaStatus(context, request, response);
        } else if ("test_reset_captcha_count".equals(request.v2)) {
            testResetCaptchaCount(context, request, response);
        } else if ("test_add_captcha_action_count".equals(request.v2)) {
            testAddCaptchaActionCount(context, request, response);
        } else if ("test_cumulative_login_day".equals(request.v2)) {
            testCumulativeLoginTime(context, request, response);
        } else if ("test_get_reward".equals(request.v2)) {
            testGetCumulativeLoginReward(context, request, response);
        } else if ("testRandomLayer".equals(request.v2)) {
            testRandomLayer(context, request, response);
        } else if ("resetDungeonExplorer".equals(request.v2)) {
            testGenDungeonExplorer(context, request, response);
        } else if ("gotoLayerAndRefresh".equals(request.v2)) {
            testEnter(context, request, response);
        } else if ("gotoNineteenthLayerPrepare".equals(request.v2)) {
            testEnterAndKillBoss(context, request, response);
        } else if ("testSetSmallBossHit".equals(request.v2)) {
            testSetSmallBossHit(context, request, response);
        } else if ("testReloadActivityState".equals(request.v2)) {
            testReloadActivityState(context, request, response);
        } else if ("resaveArmy".equals(request.v2)) {
            testCureArmy(context, request, response);
        } else if ("addBuff".equals(request.v2)) {
            testAddBuff(context, request, response);
        } else if ("addCellObj".equals(request.v2)) {
            testAddSomething(context, request, response);
        } else if ("addCellItem".equals(request.v2)) {
            testAddDungeonItem(context, request, response);
        } else if ("completeOneCell".equals(request.v2)) {
            testCompleteOneCell(context, request, response);
        } else if ("clearBattleReport".equals(request.v2)) {
            testClearBattleReport(context, request, response);
        } else if ("getDungeonExplorerBattleBuffList".equals(request.v2)) {
            getDungeonExplorerBattleBuffList(context, request, response);
        } else if ("test_set_dungeon_explorer_end".equals(request.v2)) {
            testSetDungeonExplorerEnd(context, request, response);
        } else if ("test_set_dungeon_explorer_start".equals(request.v2)) {
            testSetDungeonExplorerStart(context, request, response);
        } else if ("testServerGroup".equals(request.v2)) {
            testServerGroup(context, request, response);
        } else if ("testResetRunAiGroup".equals(request.v2)) {
            testResetRunAiGroup(context, request, response);
        } else if ("testRunAiGroup".equals(request.v2)) {
            testRunAiGroup(context, request, response);
        } else if ("testSetLastPeriodLayer".equals(request.v2)) {
            testSetLastPeriodLayer(context, request, response);
        } else if ("testShowGroupList".equals(request.v2)) {
            testShowGroupList(context, request, response);
        } else if ("test_show_activity_left_process".equals(request.v2)) {
            testShowActivityLeftProcess(context, request, response);
        } else if ("test_reset_zombie_gene".equals(request.v2)) {
            testResetGene(context, request, response);
        } else if ("testResetUserTeamRacingFightNum".equals(request.v2)) {
            testResetUserTeamRacingFightNum(context, request, response);
        } else if ("testSetUserMotorLevel".equals(request.v2)) {
            testSetUserMotorLevel(context, request, response);
        }else if ("testGiveReward".equals(request.v2)) {
            testGiveReward(context, request, response);
        } else if ("testSetUserTeamRacingMotorExp".equals(request.v2)) {
            testSetUserTeamRacingMotorExp(context, request, response);
        } else if ("testGetTeamRacingToken".equals(request.v2)) {
            testGetTeamRacingToken(context, request, response);
        } else if ("testDoTeamRacing".equals(request.v2)) {
            testDoTeamRacing(context, request, response);
        } else if ("testTeamRacingAddIconBox".equals(request.v2)) {
            testTeamRacingAddIconBox(context, request, response);
        } else if ("test_goto_next".equals(request.v2)) {
            testTeamRacingGotoNextState(context, request, response);
        } else if ("testShowState".equals(request.v2)) {
            testShowState(context, request, response);
        } else if ("testResetTeamRacingState".equals(request.v2)) {
            testResetTeamRacingState(context, request, response);
        } else if ("testTrapMotor".equals(request.v2)) {
            testTrapMotor(context, request, response);
        } else if ("testResetTeamRacingSendRewardState".equals(request.v2)) {
            testResetTeamRacingSendRewardState(context, request, response);
        } else if ("testSetLoginTimeOfConnectLine".equals(request.v2)) {
            testSetLoginTimeOfConnectLine(context, request, response);
        } else if ("testSetLoginTimeOfBigHit".equals(request.v2)) {
            testSetLoginTimeOfBigHit(context, request, response);
        } else if ("testComTask".equals(request.v2)) {
            testComTask(context, request, response);
        } else if ("testClearTask".equals(request.v2)) {
            testClearTask(context, request, response);
        } else if ("testClearUserCumu".equals(request.v2)) {
            testClearUserCumu(context, request, response);
        } else if ("testSetUserLoginTime".equals(request.v2)) {
            testSetUserLoginTime(context, request, response);
        }else if ("testAcSetLoginTimeOfConnectLine".equals(request.v2)) {
            testAcSetLoginTimeOfConnectLine(context, request, response);
        }else if ("testActCollectionEndTime".equals(request.v2)) {
            testActCollectionEndTime(context, request, response);
        } else if ("testAcComTask".equals(request.v2)) {
            testAcComTask(context, request, response);
        } else if ("testAcClearTask".equals(request.v2)) {
            testAcClearTask(context, request, response);
        } else if ("testAcClearUserCumu".equals(request.v2)) {
            testAcClearUserCumu(context, request, response);
        } else if ("testAcSetUserLoginTime".equals(request.v2)) {
            testAcSetUserLoginTime(context, request, response);
        }else if ("testAcClearData".equals(request.v2)) {
            testAcClearData(context, request, response);
        }else if ("testComBigHitTask".equals(request.v2)) {
            testComBigHitTask(context, request, response);
        } else if ("testClearUserBigHit".equals(request.v2)) {
            testClearUserBigHit(context, request, response);
        } else if ("test_upgrade_zombie_gene".equals(request.v2)) {
            testUpgradeGene(context, request, response);
        } else if ("test_reset_upgrade_zombie_gene_tutorial".equals(request.v2)) {
            testRestGeneTutorial(context, request, response);
        } else if ("test_resetTitan".equals(request.v1)) {
            testResetTitan(context, request, response);
        } else if ("test_activeTitan".equals(request.v1)) {
            testActiveTitan(context, request, response);
        } else if ("test_setTitanLevel".equals(request.v1)) {
            testSetTitanLevel(context, request, response);
        } else if ("test_setTitanStage".equals(request.v1)) {
            testSetTitanStage(context, request, response);
        } else if ("test_setTitanSkillLevel".equals(request.v1)) {
            testSetTitanSkillLevel(context, request, response);
        } else if ("test_setTitanOneSkillLevel".equals(request.v1)) {
            testSetTitanOneSkillLevel(context, request, response);
        } else if ("test_setTitanActiveCountdown".equals(request.v1)) {
            testSetTitanActiveCountdown(context, request, response);
        } else if ("test_resetTitanActiveCountdown".equals(request.v1)) {
            testRestTitanActiveCountdown(context, request, response);
        } else if("test_deleteTitanSkin".equals(request.v1)) {
            testDeleteTitanSkin(context, request, response);
        }else if("test_starUpTitanSkin".equals(request.v1)) {
            testStarUpTitanSkin(context, request, response);
        }else if("test_setTitanEquipPartLevel".equals(request.v1)) {
            testsetTitanEquipPartLevel(context, request, response);
        }else if("test_setTitanEquipSkillLevel".equals(request.v1)) {
            testsetTitanEquipSkillLevel(context, request, response);
        }else if ("test_decorate_chris_tree_message_size".equals(request.v2)) {
            testDecorateChrisTreeMessageSize(context, request, response);
        } else if ("test_alliance_bounty_finish_mission".equals(request.v1)) {
            testAllianceBountyFinishMission(context, request, response);
        } else if ("test_alliance_bounty_reset_count".equals(request.v1)) {
            testAllianceBountyResetCount(context, request, response);
        } else if ("test_alliance_bounty_set_bounty".equals(request.v1))  {
            testSetBounty(context, request, response);
        } else if ("test_alliance_bounty_set_alliance_bounty".equals(request.v1)) {
            testDirectSetAllianceBounty(context, request, response);
        } else if ("test_alliance_bounty_reset_match_group_bounty".equals(request.v1)) {
            testResetMatchGroupBounty(context, request, response);
        } else if ("test_alliance_bounty_set_mission".equals(request.v1)) {
            testAllianceBountySetMission(context, request, response);
        } else if ("test_alliance_bounty_test_mail".equals(request.v1)) {
            testSendMail(context, request, response);
        } else if ("test_alliance_bounty_set_time".equals(request.v1)) {
            testSetAllianceBountyActivityTime(context, request, response);
        } else if ("test_alliance_bounty_top10_mail".equals(request.v1)) {
            testAllianceBountyTop10Mail(context, request, response);
        } else if ("test_alliance_bounty_set_decay".equals(request.v1))  {
            testAllianceBountySetDecay(context, request, response);
        } else if ("test_alliance_bounty_show_weight".equals(request.v1)) {
            testAllianceBountyShowWeight(context, request, response);
        } else if ("test_alliance_bounty_reset_decay".equals(request.v1)) {
            testAllianceBountyResetDecay(context, request, response);
        } else if ("test_reset_matrix".equals(request.v1)) {
            testResetMatrix(context, request, response);
        } else if ("test_set_matrix_level".equals(request.v1)) {
            testSetMatrixLevel(context, request, response);
        } else if ("test_open_power_improve_init".equals(request.v1)) {
            testOpenPowerImproveInit(context, request, response);
        } else if ("test_open_power_improve_end".equals(request.v1)) {
            testOpenPowerImproveEnd(context, request, response);
        } else if ("test_open_power_improve_query".equals(request.v1)) {
            testOpenPowerImproveQuery(context, request, response);
        }else if("test_useArmamentBox".equals(request.v1)){
            testUseArmamentBox(context, request, response);
        }else if("test_setArmamentSkillLevel".equals(request.v1)) {
            testSetArmamentSkillLevel(context, request, response);
        } else if("test_resetArmament".equals(request.v1)) {
            testResetArmament(context, request, response);
        } else if ("test_open_power_improve_random_score".equals(request.v1)) {
            testOpenPowerImproveRandomScore(context, request, response);
        } else if ("test_open_power_improve_add_score".equals(request.v1)) {
            testOpenPowerImproveAddScore(context, request, response);
        } else if ("test_invalid_words".equals(request.v2)) {
            testInvalidWords(context,request,response);
        } else if ("test_invalid_whitelist_words".equals(request.v2)) {
            testInvalidWhiteListWords(context, request,response);
        } else if ("test_invalid_whitelist_words_rand".equals(request.v2)) {
            testInvalidWhiteListWordsFromTranslate(context, request, response);
        } else if ("test_sso_select_and_update".equals(request.v1)) {
            testSSOSelectAndUpdate(context, request, response);
        } else if ("test_query_legend_war".equals(request.v1)) {
            testQueryLegendWar(context, request, response);
        } else if ("test_modify_legend_war_next_stage".equals(request.v1)) {
            testModifyLegendWarNextStage(context, request, response);
        } else if ("test_modify_legend_war_current_stage".equals(request.v1)) {
            testModifyLegendWarCurrentStage(context, request, response);
        } else if ("test_show_gvg_activity".equals(request.v1)) {
            testShowGVGActivity(context, request, response);
        } else if ("test_reset_gvg_activity".equals(request.v1)) {
            testResetGVGActivity(context, request, response);
        } else if ("test_gvg_show_group".equals(request.v1)) {
            testGVGShowGroup(context, request, response);
        } else if ("test_gvg_show_group_war".equals(request.v1)) {
            testGVGShowGroupWar(context, request, response);
        } else if ("test_gvg_add_score".equals(request.v1)) {
            testGVGAddScore(context, request, response);
        } else if ("test_gvg_goto_next_stage".equals(request.v1)) {
            testGVGGotoNextStage(context, request, response);
        } else if ("test_gvg_show_final".equals(request.v1)) {
            testGVGShowFinal(context, request, response);
        } else if ("test_gvg_force_match".equals(request.v1)) {
            testGVGForceMatch(context, request, response);
        } else if ("test_gvg_add_item".equals(request.v1)) {
            testGVGAddItem(context, request, response);
        } else if ("test_gvg_reset_donate".equals(request.v1)) {
            testGVGResetDonate(context, request, response);
        } else if ("test_gvg_add_honour_building".equals(request.v1)) {
            testGVGAddHonourBuilding(context, request, response);
        } else if ("test_gvg_remove_honour_building".equals(request.v1)) {
            testGVGRemoveHonourBuilding(context, request, response);
        } else if ("test_gvg_war_formation_user".equals(request.v1)) {
            testGVGWarFormationUser(context, request, response);
        }else if ("test_gvg_resetTroop".equals(request.v1)) {
        	testGVGResetUserTroop(context, request, response);
        } else if ("view_alliance_battle".equals(request.v1)) {
            testViewAllianceBattle(context, request, response);
        } else if ("reset_bot_detect_status".equals(request.v1)) {
            testResetBotDetectStatus(context, request, response);
        } else if ("list_bot_detect_v2_user_record".equals(request.v1)) {
            testListBotDetectV2UserRecord(context, request, response);
        } else if ("list_bot_detect_v3_user_record".equals(request.v1)) {
            testListBotDetectV3UserRecord(context, request, response);
        } else if ("list_bot_detect_v3_ip_record".equals(request.v1)) {
            testListBotDetectV3IpRecord(context, request, response);
        } else if ("view_map_node_troop".equals(request.v1)) {
            testViewMapNodeTroop(context, request, response);
        } else if ("test_add_decorate".equals(request.v1)) {
            testAddDecorate(context, request, response);
        } else if ("test_recycle_decorate".equals(request.v1)) {
            testRecycleDecorate(context, request, response);
        } else if ("test_reset_decorate_dock".equals(request.v1)) {
            testResetDecorateDock(context, request, response);
        } else if ("test_gp_open_lottery".equals(request.v1)) {
            testGPOpenLottery(context, request, response);
        } else if ("test_gp_reset".equals(request.v1)) {
            testGPReset(context, request, response);
        } else if ("test_gp_reset_popup".equals(request.v1)) {
            testGPRestPopup(context, request, response);
        } else if ("test_gp_set_stage".equals(request.v1)) {
            testGPSetStage(context, request, response);
        } else if ("test_query_super_carnival_independent".equals(request.v1)) {
            testQuerySuperCarnivalIndependent(context, request, response);
        } else if ("test_create_super_carnival_independent".equals(request.v1)) {
            testCreateSuperCarnivalIndependent(context, request, response);
        } else if ("test_change_super_carnival_independent".equals(request.v1)) {
            testChangeSuperCarnivalIndependent(context, request, response);
        } else if ("test_create_super_carnival_match".equals(request.v1)) {
            testCreateSUperCarnivalMatch(context, request, response);
        }else if("test_new_gvg_add_score".equals(request.v1)){
            testNewGVGAddScore(context, request, response);
        } else if ("test_new_gvg_show_group".equals(request.v1)) {
            testNewGVGShowGroup(context, request, response);
        }   else if ("test_new_gvg_goto_next_stage".equals(request.v1)) {
            testNewGVGGotoNextStage(context, request, response);
        }   else if ("test_show_new_gvg_activity".equals(request.v1)) {
            testShowNewGVGActivity(context, request, response);
        }else if ("test_reset_new_gvg_activity".equals(request.v1)) {
            testResetNewGVGActivity(context, request, response);
        } else if ("test_new_gvg_force_match".equals(request.v1)) {
            testNewGVGForceFinalMatch(context, request, response);
        } else if ("test_new_gvg_show_group_match".equals(request.v1)) {
            testNewGVGShowForceMatch(context, request, response);
        }else if ("test_new_gvg_show_final_score".equals(request.v1)) {
            testNewGVGShowFinalScore(context, request, response);
        }else if ("test_add_honour_building".equals(request.v1)) {
            testAddAlliHonourBuilding(context, request, response);
        } else if ("test_remove_honour_building".equals(request.v1)) {
            testRemoveAlliHonourBuilding(context, request, response);
        } else if ("test_new_gvg_war_formation_user".equals(request.v1)) {
            testNewGVGWarFormationUser(context, request, response);
        }else if ("test_new_gvg_resetTroop".equals(request.v1)) {
            testNewGVGResetUserTroop(context, request, response);
        } else if ("test_gvg_resetHuntTreasure".equals(request.v1)) {
            testGVGResetUserHuntTreasure(context, request, response);
        }else if ("test_gvg_exchangeFinalScore".equals(request.v1)) {
            testGVGExchangeFinalScore(context, request, response);
        } else if ("test_new_gvg_revert_def".equals(request.v1)) {
            testGVGRevertDef(context, request, response);
        } else if ("test_new_gvg_send_all".equals(request.v1)) {
            testGVGSendAll(context, request, response);
        }else if ("test_gvg_send_all".equals(request.v1)) {
            testOldGVGSendAll(context, request, response);
        }else if ("test_new_gvg_show_wars".equals(request.v1)) {
            testNewGvgShowWarsOfAlli(context, request, response);
        }else if ("test_new_gvg_force_group_match".equals(request.v1)) {
            testNewGVGForceGroupMatch(context, request, response);
        } else if ("test_new_gvg_show_final_group".equals(request.v1)) {
            testShowFinalGroup(context, request, response);
        } else if ("test_user_task".equals(request.v1)) {
            testUserTask(context, request, response);
        } else if ("test_catch_fish_ch_score".equals(request.v1)) {
            testCatchFishChScore(context, request, response);
        } else if ("test_catch_fish_achieve".equals(request.v1)) {
            testCatchFishAchieve(context, request, response);
        } else if ("test_catch_fish_level".equals(request.v1)) {
            testCatchFishLevel(context, request, response);
        } else if ("test_catch_fish_catch".equals(request.v1)){
            testCatchFish(context, request, response);
        } else if ("test_catch_fish_mail".equals(request.v1)) {
            testCatchFishMail(context, request, response);
        } else if ("test_catch_fish_reset_guide".equals(request.v1)) {
            testCatchFishResetGuide(context, request, response);
        } else if ("test_catch_fish_clear".equals(request.v1)) {
            testCatchFishClear(context, request, response);
        } else if ("test_catch_fish_print_rank_cache".equals(request.v1)) {
            testCatchFishPrintRankCache(context, request, response);
        } else if ("test_catch_fish_conf_pool".equals(request.v1)) {
            testCatchFishConfPool(context, request, response);
        } else if ("test_new_gvg_show_alli_member".equals(request.v1)) {
            testNewGVGAlliMenber(context, request, response);
        }else if ("test_new_gvg_add_honor".equals(request.v1)) {
            testNewGVGAddHonor(context, request, response);
        }else if ("test_new_gvg_add_dianquan".equals(request.v1)) {
            testNewGVGAddDianquan(context, request, response);
        }else if ("test_del_tkwar_troop".equals(request.v1)) {
            testUpdateTkWarTroop(context, request, response);
        }else if ("test_set_node_troop".equals(request.v1)) {
            testSetTkWarTroopWhenFight(context, request, response);
        }   else if ("test_minigame_set_step".equals(request.v1)) {
            testMiniGameSetStep(context, request, response);
        } else if ("test_building_finish_task".equals(request.v1)) {
            testFinishBuildingTask(context, request, response);
        } else if ("test_monopoly_add_dice".equals(request.v1)) {
            testMonopolyAddDice(context, request, response);
        } else if ("test_monopoly_roll".equals(request.v1)) {
            testMonopolyRoll(context, request, response);
        } else if ("test_forth_anni_bp_score".equals(request.v1)) {
            testForthAnniBpScore(context, request, response);
        } else if ("test_forth_anni_reset".equals(request.v1)) {
            testForthAnniReset(context, request, response);
        } else if ("test_anni_cake_finish_task".equals(request.v1)) {
            testFinishAnniCakeTask(context, request, response);
        } else if ("test_common_rank".equals(request.v1)) {
            testCommonRank(context, request, response);
        } else if ("test_star_rank".equals(request.v1)) {
            testStarRank(context, request, response);
        } else if ("query_alliance_popularity".equals(request.v1)) {
            queryAlliancePopularity(context, request, response);
        } else if ("reset_alliance_month_popularity".equals(request.v1)) {
            testResetAllianceMonthPopularity(context, request, response);
        } else if ("set_alliance_month_popularity".equals(request.v1)) {
            testSetAllianceMonthPopularity(context, request, response);
        } else if ("set_user_month_popularity".equals(request.v1)) {
            testSetUserMonthPopularity(context, request, response);
        } else if ("alliance_popularity_month_reward".equals(request.v1)) {
            testAlliancePopularityMonthReward(context, request, response);
        } else if ("clear_alliance_year_popularity".equals(request.v1)) {
            testClearAllianceYearPopularity(context, request, response);
        } else if ("test_collect_hero_open".equals(request.v1)) {
            testCollectHeroOpen(context, request, response);
        } else if ("test_royal_war_status".equals(request.v2)) {
            testRoyalWarStatus(context, request, response);
        } else if ("test_init_royal_war".equals(request.v2)) {
            testInitRoyalWar(context, request, response);
        } else if ("test_finish_royal_war_status".equals(request.v2)) {
            testFinishRoyalWarStatus(context, request, response);
        } else if ("test_royal_war_add_score".equals(request.v2)) {
            testAddRoyalScore(context, request, response);
        } else if ("test_send_royal_test_mail".equals(request.v2)) {
            testSendRoyalTestMail(context, request, response);
        } else if ("test_fighter_info".equals(request.v2)) {
            testFighterInfo(context, request, response);
        } else if ("test_fighter_effect".equals(request.v2)) {
            testFighterEffect(context, request, response);
        } else if ("test_fighter_skill".equals(request.v2)) {
            testFighterSkill(context, request, response);
        } else if ("test_fighter_set_level".equals(request.v2)) {
            testFighterSetLevel(context, request, response);
        } else if ("test_fighter_level_to_max".equals(request.v2)) {
            testFighterLevelToMax(context, request, response);
        } else if ("test_fighter_set_advance".equals(request.v2)) {
            testFighterSetAdvance(context, request, response);
        } else if ("test_fighter_advance_to_max".equals(request.v2)) {
            testFighterAdvanceToMax(context, request, response);
        } else if ("test_fighter_set_skill".equals(request.v2)) {
            testFighterSetSkill(context, request, response);
        } else if ("test_fighter_skin_levelup".equals(request.v2)) {
            testFighterSkinLevelup(context, request, response);
        } else if ("test_fighter_skin_wear".equals(request.v2)) {
            testFighterSkinWear(context, request, response);
        } else if ("test_query_user_soldier_count".equals(request.v1)) {
            testQueryUserSoldierCount(context, request, response);
        } else if ("test_change_popularity_season_conf".equals(request.v1)) {
            testChangePopularitySeasonConf(context, request, response);
        } else if ("test_change_popularity_season_id".equals(request.v1)) {
            testChangePopularitySeasonId(context, request, response);
        } else if ("test_newminigame_reset".equals(request.v2)) {
            testNewMinigameReset(context, request, response);
        } else if ("test_newminigame_set".equals(request.v2)) {
            testNewMiniganeSet(context, request, response);
        } else if ("test_unrivaled_talent_reset".equals(request.v2)) {
            testResetUnrivaledTalent(context, request, response);
        } else if ("test_expire_notification_reset".equals(request.v2)) {
            testExpireNotificationReset(context, request, response);
        } else if("test_et_reset_data".equals(request.v1)) {
            testETResetData(context, request, response);
        } else if("test_et_reset_guide".equals(request.v1)) {
            testETResetGuide(context, request, response);
        } else if("test_et_unlock_nodes".equals(request.v1)) {
            testETUnlockNodes(context, request, response);
        } else if ("test_et_set_task_progress".equals(request.v1)) {
            testETSetTaskProgress(context, request, response);
        } else if ("test_et_monster_conf".equals(request.v1)) {
            testETMonsterConf(context, request, response);
        } else if ("test_et_add_buff".equals(request.v1)) {
            testETAddBuff(context, request, response);
        } else if ("test_et_choose_preference".equals(request.v1)) {
            testETChoosePreference(context, request, response);
        } else if ("test_et_node_buff".equals(request.v1)) {
            testETNodeBuff(context, request, response);
        } else if ("test_generate_battledata".equals(request.v2)) {
            testGenerateBattleData(request, response);
        } else if ("test_BreakIterator".equals(request.v1)) {
            testBreakIterator(context, request, response);
        } else if ("test_reward_mail_event".equals(request.v1)) {
            testETRewardEvent(context, request, response);
        } else if ("test_surprise_box_reset".equals(request.v1)) {
            testSurpriseBoxReset(context, request, response);
        } else if ("test_give_flower_reset".equals(request.v1)) {
            testGiveFlowerReset(context, request, response);
        } else if ("test_fifa_bp_reset".equals(request.v1)) {
            testFifaBpReset(context, request, response);
        } else if ("test_fifa_bp_move_to_next".equals(request.v1)) {
            testFifaBpMoveToNext(context, request, response);
        } else if ("test_hero_lottery_mail".equals(request.v1)) {
            testHeroLotteryMail(context, request, response);
        } else if ("test_give_flower_mail".equals(request.v1)) {
            testGiveFlowerMail(context, request, response);
        } else if ("test_expeditionwar_create_data".equals(request.v1)) {
            testExpeditionWarCreateData(context, request, response);
        } else if ("test_emergency_event".equals(request.v1)) {
            testEmergencyEvent(context, request, response);
        } else if ("test_emergency_event_add_count".equals(request.v1)) {
            testEmergencyEventAddCount(context, request, response);
        } else if ("test_hero_skin_reset".equals(request.v1)) {
            testHeroSkinReset(context, request, response);
        } else if ("test_hero_skin".equals(request.v1)) {
            testHeroSkin(context, request, response);
        } else if ("test_sw_gen_rank".equals(request.v1)) {
            testSwGenRank(context, request, response);
        } else if ("test_sw_ch_big_stage_time".equals(request.v1)) {
            testSwChBigStageTime(context, request,response);
        }else if ("test_sw_find_user_war".equals(request.v1)) {
        	testSwFindUserWar(context, request,response);
        }else if ("test_sw_change_war_time".equals(request.v1)) {
        	testSwChangeWarTime(context, request,response);
        }else if ("test_sw_change_user_score".equals(request.v1)) {
        	testSwChangeUserScore(context, request,response);
        }else if ("test_sw_change_alli_score".equals(request.v1)) {
        	testSwChangeAlliScore(context, request,response);
        } else if ("test_sw_reset_alli_inspire".equals(request.v1)) {
        	testSwResetAlliInspire(context, request,response);
        }else if ("test_emergency_event_reset".equals(request.v1)) {
            testEmergencyEventReset(context, request, response);
        } else if ("test_emergency_event_next_day".equals(request.v1)) {
            testEmergencyEventNextDay(context, request, response);
        } else if ("test_emergency_event_finish".equals(request.v1)) {
            testEmergencyEventFinish(context, request, response);
        } else if ("test_emergency_event_refresh".equals(request.v1)) {
            testEmergencyEventRefresh(context, request, response);
        } else if ("test_web_pay_mail".equals(request.v1)) {
            testWebPayMail(context, request, response);
        } else if ("test_web_pay_invitation".equals(request.v1)) {
            testWebPayInvitation(context, request, response);
        } else if ("test_web_pay_lottery_query".equals(request.v1)) {
            testWebPayLotteryQuery(context, request, response);
        } else if ("test_web_pay_lottery_add".equals(request.v1)) {
            testWebPayLotteryAdd(context, request, response);
        } else if ("test_web_pay_lottery_draw".equals(request.v1)) {
            testWebPayLotteryDraw(context, request, response);
        } else if ("test_unrivaled_monthly_enhance".equals(request.v1)) {
            testUnrivaledMonthlyEnhance(context, request, response);
        } else if ("test_unrivaled_monthly_lock".equals(request.v1)) {
            testUnrivaledMonthlyLock(context, request, response);
        } else if ("test_unrivaled_monthly_count".equals(request.v1)) {
            testUnrivaledMonthlyCount(context, request, response);
        } else if ("test_unrivaled_monthly_reset".equals(request.v1)) {
            testUnrivaledMonthlyReset(context, request, response);
        } else if ("test_unrivaled_monthly_reset_all".equals(request.v1)) {
            testUnrivaledMonthlyResetAll(context, request, response);
        } else if ("test_unrivaled_monthly_send_mail".equals(request.v1)) {
            testUnrivaledMonthlySendMail(context, request, response);
        } else if ("test_unrivaled_monthly_insert_rank".equals(request.v1)) {
            testUnrivaledMonthlyInsertRank(context, request, response);
        } else if ("test_unrivaled_monthly_reset_tutorial".equals(request.v1)) {
            testUnrivaledMonthlyResetTutorial(context, request, response);
        } else if ("test_finish_achieve".equals(request.v1)) {
            testFinishAchieve(context, request, response);
        } else if ("test_finish_expedition_war_prepare_task".equals(request.v1)) {
            testExpeditionWarPrepareFinishTask(context, request, response);
        } else if ("test_modify_prepare_alliance_score".equals(request.v1)) {
            testModifyPrepareAllianceScore(context, request, response);
        } else if ("test_reset_prepare_alliance_skill".equals(request.v1)) {
            testResetPrepareAllianceSkill(context, request, response);
        } else if ("test_ew_find_current_war".equals(request.v1)) {
        	testEwFindCurrentWar(context, request,response);
        }else if ("test_ew_find_war_byid".equals(request.v1)) {
        	testEwFindWarById(context, request,response);
        }else if ("test_ew_change_war_flagserver".equals(request.v1)) {
        	testChangeFlagServerByWarId(context, request,response);
        }else if ("test_ew_change_war_time".equals(request.v1)) {
        	testEwChangeWarTime(context, request,response);
        }else if ("test_ew_match_semi".equals(request.v1)) {
        	testEwMatchSemi(context, request,response);
        }else if ("test_ew_match_final".equals(request.v1)) {
        	testEwMatchFinal(context, request,response);
        }else {
            String method = request.v2;
            UserInfo user = context.getUser();
            if (method.equalsIgnoreCase("creatNextWaveBoss")) {
                long allianceId = user.getAllianceId();
                AllianceBossState state = AllianceBossService.instance.getCurrentAllianceBossState(allianceId);
                state.setNextBossGenerateTime(Time.nowLong());
                Assertion.isFalse(state.isClosed(), "allianceId:%d allianceBoss is close", state.getAllianceId());
                AllianceBossService.instance.updateAllianceBossState(state);
                AllianceBossService.instance.createWaveBoss(state.getAllianceId());

            } else if (method.equalsIgnoreCase("allianceBossSpeedUp")) {

            } else if (method.equalsIgnoreCase("buyConsume")) {
                long userId = Integer.parseInt(request.v3);
                ConsumeActivityManager.instance.buy(AccountService.instance.getUserInfo(userId), 292, 1, true);
            } else if (method.equalsIgnoreCase("resetAllianceBoss")) {
                AllianceBossService.instance.closeAllianceBossByAllianceId(user.getAllianceId(), AllianceBossWarManager.instance.getCurrentStateId());
                AllianceBossState allianceState = AllianceBossService.instance.getAllianceBossState(user.getAllianceId(), AllianceBossWarManager.instance.getCurrentStateId());
                if (request.v4 != null && request.v4 > 0) {
                    if (allianceState != null) {
                        AllianceBossService.instance.testDeleteAllianceState(allianceState);
                    }
                }

                AllianceBossHandler handler = new AllianceBossHandler();
                RPCAllianceBossOpen.Request newQuest = new RPCAllianceBossOpen.Request();
                handler.allianceBossOpen(context, newQuest);

                long allianceId = user.getAllianceId();
                AllianceBossState state = AllianceBossService.instance.getCurrentAllianceBossState(allianceId);
                state.setNextBossGenerateTime(Time.nowLong());
                Assertion.isFalse(state.isClosed(), "allianceId:%d allianceBoss is close", state.getAllianceId());
                AllianceBossService.instance.updateAllianceBossState(state);
                AllianceBossService.instance.createWaveBoss(state.getAllianceId());

            } else if (method.equalsIgnoreCase("allianceRankBossMail")) {
                long globalStateId = 4;
                List<RankUnit> rankList = RankingManager.instance.getAllianceBossTopByCount(RankInfoType.AllianceBossUserRank, globalStateId, 50);
                for (RankUnit unit : rankList) {
                    List<Integer> rewards = AllianceBossConfManager.getInstance().getRewardByUserRank(unit.getIndex());
                    if (rewards == null) {
                        LoggerService.error("AllianceBossWarManager no allianceUserRankConf rank:" + unit.getIndex());
                        break;
                    }
                    // 发送奖励邮件
                    LoggerService.debug("AllianceBossWarManager sendAllianceBossRank-reward userId:{},globalStateId:{},rank:{}", unit.getId(), globalStateId, unit.getIndex());
                    Mails.sendAllianceBossUserRankMail(unit.getId(), unit.getIndex(), rewards);
                }

            } else if (method.equalsIgnoreCase("allianceBossOtherMail")) {
                Mails.sendAllianceBossOpen(user.getAllianceId(), "test_hehe");
                Mails.sendAllianceBossUnOpen(user.getAllianceId());
                Mails.sendAllianceFlagFightFaided(user.getId(), user.getAllianceId());
                UserAllianceBoss userBoss = AllianceBossService.instance.getCurrentUserAllianceBoss(user.getId());
                int score = request.v5.intValue();
                userBoss.setScore(score);
                Mails.sendAllianceBossUserScoreReward(userBoss, AllianceBossService.instance.getCurrentAllianceBossState(user.getAllianceId()), AllianceBossCloseType.failed_close);
                Mails.sendAllianceBossUserScoreReward(userBoss, AllianceBossService.instance.getCurrentAllianceBossState(user.getAllianceId()), AllianceBossCloseType.pass_all);
                Mails.sendAllianceBossUserScoreReward(userBoss, AllianceBossService.instance.getCurrentAllianceBossState(user.getAllianceId()), AllianceBossCloseType.main_city_destroy);

            } else if (method.equalsIgnoreCase("inviteelevelUpSuccess")) {
                InviteService.instance.levelUpSuccess(user.getId(), 2);

            } else if (method.equalsIgnoreCase("deleteAllianceBoss")) {
                AllianceBossService.instance.closeAllianceBossByAllianceId(user.getAllianceId(), AllianceBossWarManager.instance.getCurrentStateId());
                AllianceBossState allianceState = AllianceBossService.instance.getAllianceBossState(user.getAllianceId(), AllianceBossWarManager.instance.getCurrentStateId());
                Assertion.isTrue(allianceState != null && allianceState.isClosed(), "state error allianceId:%d", user.getAllianceId());
                AllianceBossService.instance.testDeleteAllianceState(allianceState);
                // 清空所有联盟成员的积分
                List<AllianceMember> memberList = AllianceService.instance.getAllianceMembers(user.getAllianceId());
                for (AllianceMember mem : memberList) {
                    UserAllianceBoss userBoss = AllianceBossService.instance.getUserAllianceBoss(mem.getUserId(), allianceState.getGlobalStateId());
                    if (userBoss != null) {
                        AllianceBossService.instance.testDeleteUserAllianceBoss(userBoss);
                        RankingManager.instance.getAllianceBossRankingManager().removeUserBossRank(userBoss.getUserId(), userBoss.getGlobalStateId());
                    }
                }
                RankingManager.instance.getAllianceBossRankingManager().removeAllianceRank(allianceState.getAllianceId(), allianceState.getGlobalStateId());

            } else if (method.equalsIgnoreCase("getAllTech")) {
                Map<Integer, AcademyTechConf> confMap = ConfigManager.getInstance().getAcademyTechConfMap();
                Map<Integer, Integer> techLevelMap = new HashMap<Integer, Integer>();
                for (AcademyTechConf conf : confMap.values()) {
                    Integer level = techLevelMap.get(conf.getGid());
                    if (level == null) {
                        techLevelMap.put(conf.getGid(), conf.getLevelConfs().get(conf.getLevelConfs().size() - 1).getAtLv());
                    }
                }

                for (Integer gid : techLevelMap.keySet()) {
                    AcademyTech tech = AcademyTechService.instance.getAcademyTech(user.getId());
                    tech.setLevel(gid, techLevelMap.get(gid));
                    AcademyTechService.instance.update(tech);
                    UserStatisticService.instance.refreshAcademyTech(user);
                    CityService.instance.refreshUserEffects(user);
                }

            } else if (method.equalsIgnoreCase("testDismissAlliance")) {
                long allianceId = request.v4;
                AllianceBossService.instance.dismissAlliance(allianceId);
            } else if (method.equalsIgnoreCase("sendTestMail")) {
                int mailType = request.v4.intValue();
                if (mailType == MailType.UserChannelBindReward.id()) {
                    Mails.sendUserChannelBindReward(user.getId());
                }
            } else if (method.equalsIgnoreCase("testCloneAlliBattleResponse")) {

            } else if (method.equalsIgnoreCase("testOpenAllianceRaid")) {
                testOpenAlliPveWar(user.getAllianceId(), request.v4.intValue());
            } else if (method.equalsIgnoreCase("testMoveBuilding")) {
                int startX = request.v4.intValue();
                int startY = request.v5.intValue();

                testSet35CityPosition(startX, startY);
            } else if (method.equalsIgnoreCase("testPassAllianceRaid")) {
                long allianceId = user.getAllianceId();
                AllianceRaid raid = AllianceRaidService.instance.getCurrentRaid(allianceId);
                LoggerService.debug("war watchers:{}", JsonUtils.toString(WorldAlliPveWatcherManager.getInstance().getWatchersInWar(raid.getId())));
                // if(true) {
                // throw
                // RPCExceptions.error(RPCErrorType.ErrorActivityGotReward);
                // }
                AlliancePveWarService.instance.winPveWar(raid);

            } else if (method.equalsIgnoreCase("loadtest")) {
                testLoadClass(request.v3, request.v1);
            }
            if (method.equalsIgnoreCase("testActMonsterReward")) {
                for (int monsterLevel = 0; monsterLevel < 7; monsterLevel++) {
                    ActivityMonsterLevelRewardConf conf = ActivityMonsterManager.instance.getValidMonsterConf(monsterLevel);
                    int totalCount = 10000;
                    Map<Integer, Integer> rewardMap = new HashMap<Integer, Integer>();
                    Map<Integer, Integer> damageCountMap = new HashMap<Integer, Integer>();
                    Map<Integer, Integer> killRewardStMap = new HashMap<Integer, Integer>();
                    Map<Integer, Integer> killCountStMap = new HashMap<Integer, Integer>();
                    long startTime = Time.nowLong();
                    for (int i = 0; i < totalCount; i++) {
                        //                        RandomReward randomReward = conf.getRandomRewardByDamage(2500001);
                        //                        stCountAndReward(rewardMap, damageCountMap, randomReward);
                        //
                        //                        RandomReward rr = conf.getRandomRewardKilled();
                        //
                        //                        stCountAndReward(killRewardStMap, killCountStMap, rr);

                    }
                    LoggerService.debug("testActMonsterReward random useTime:{}", (Time.nowLong() - startTime));
                    //                    LoggerService.debug("randomRewards:{},level:{}", Reward.toStringFromList(conf.getRewardByDamage(2500001)), monsterLevel);
                    LoggerService.debug("killedRewards:{},level:{}", Reward.toStringFromList(conf.getKilledRewards()), monsterLevel);

                    LoggerService.debug("damageCountIndex:{},damageRewardIndex:{},killCountIndex:{},killRewadIndex:{}", JsonUtils.toString(damageCountMap), JsonUtils.toString(rewardMap), JsonUtils
                            .toString(killCountStMap), JsonUtils.toString(killRewardStMap));
                }

            } else if ("pvp".equals(request.v2)) {

                Map<Integer, Integer> allSoldiers = GameUtility.convertIntListToMap(Lists.newArrayList(33619988, (int) (2000 * Math.random()), 33620010, (int) (2000 * Math.random()), 33620014,
                        (int) (2000 * Math.random()), 33619997, (int) (2000 * Math.random()), 33620013, (int) (2000 * Math.random()), 33619982, (int) (120 * Math.random()), 33619991, (int) (2000
                                * Math.random()), 33620024, (int) (2000 * Math.random())));
                long nodeId = MapNode.toId(640, 589);

                UserInfo def1 = AccountService.instance.getUserInfo(92314);
                allSoldiers = GameUtility.convertIntListToMap(Lists.newArrayList(33619988, (int) (2000 * Math.random()), 33620010, (int) (2000 * Math.random()), 33620014, (int) (2000 * Math.random()),
                        33619997, (int) (2000 * Math.random()), 33620013, (int) (2000 * Math.random()), 33619982, (int) (120 * Math.random()), 33619991, (int) (2000 * Math.random()), 33620024,
                        (int) (2000 * Math.random())));
                TroopInfo defTroop1 = new TroopInfo(allSoldiers);
                defTroop1.setUserId(def1.getId());
                TroopService.instance.create(defTroop1);
                TroopService.instance.startMarch(defTroop1, def1.getCityNodeId(), nodeId, MarchType.reinforce, null);

                UserInfo def2 = AccountService.instance.getUserInfo(93788);
                allSoldiers = GameUtility.convertIntListToMap(Lists.newArrayList(33619988, (int) (2000 * Math.random()), 33620010, (int) (2000 * Math.random()), 33620014, (int) (2000 * Math.random()),
                        33619997, (int) (2000 * Math.random()), 33620013, (int) (2000 * Math.random()), 33619982, (int) (120 * Math.random()), 33619991, (int) (2000 * Math.random()), 33620024,
                        (int) (2000 * Math.random())));
                TroopInfo defTroop2 = new TroopInfo(allSoldiers);
                defTroop2.setUserId(def2.getId());
                TroopService.instance.create(defTroop2);
                TroopService.instance.startMarch(defTroop2, def2.getCityNodeId(), nodeId, MarchType.reinforce, null);

                UserInfo def3 = AccountService.instance.getUserInfo(95899);
                CityNode cityNode = (CityNode) MapNodeManager.getInstance().getMapNodeWrite(def3.getCityNodeId());
                Map<Long, Long> troops = new LinkedHashMap<Long, Long>(cityNode.getDefendTroops());
                troops.putAll(cityNode.getWaitingAttackTroops());
                for (Entry<Long, Long> entry : troops.entrySet()) {
                    TroopService.instance.withdraw(TroopService.instance.getTroopInfo(entry.getValue(), entry.getKey()));
                }
                UserInfo att1 = AccountService.instance.getUserInfo(92968);
                allSoldiers = GameUtility.convertIntListToMap(Lists.newArrayList(33619988, (int) (2000 * Math.random()), 33620010, (int) (2000 * Math.random()), 33620014, (int) (2000 * Math.random()),
                        33619997, (int) (2000 * Math.random()), 33620013, (int) (2000 * Math.random()), 33619982, (int) (120 * Math.random()), 33619991, (int) (2000 * Math.random()), 33620024,
                        (int) (2000 * Math.random())));
                TroopInfo attTroop1 = new TroopInfo(allSoldiers);
                attTroop1.setUserId(att1.getId());
                TroopService.instance.create(attTroop1);
                TroopService.instance.startMarch(attTroop1, att1.getCityNodeId(), nodeId, MarchType.attack, null);
                // UserInfo att2 = AccountService.instance.getUserInfo(90071);
                // allSoldiers =
                // GameUtility.convertIntListToMap(Lists.newArrayList(33619988,
                // (int) (2000 * Math.random()), 33620010, (int) (2000 *
                // Math.random()), 33620014,
                // (int) (2000 * Math.random()), 33619997, (int) (2000 *
                // Math.random()), 33620013, (int) (2000 * Math.random()),
                // 33619982, (int) (120 * Math.random()), 33619991,
                // (int) (2000 * Math.random()), 33620024, (int) (2000 *
                // Math.random())));
                // TroopInfo attTroop2 = new TroopInfo(allSoldiers);
                // attTroop2.setUserId(att2.getId());
                // TroopService.instance.create(attTroop2);
                // TroopService.instance.startMarch(attTroop2,
                // att2.getCityNodeId(), nodeId, MarchType.attack, null);

            } else if ("pvp2".equals(request.v2)) {
                long attackAllianceId = request.v4;
                long defenceAllianceId = request.v5;
                Map<Integer, Integer> allSoldiers = GameUtility.convertIntListToMap(Lists.newArrayList(33619988, (int) (2000 * Math.random()), 33620010, (int) (2000 * Math.random()), 33620014,
                        (int) (2000 * Math.random()), 33619997, (int) (2000 * Math.random()), 33620013, (int) (2000 * Math.random()), 33619982, (int) (120 * Math.random()), 33619991, (int) (2000
                                * Math.random()), 33620024, (int) (2000 * Math.random())));
                AllianceBuildingInfo allianceBuilding = AllianceBuildingService.instance.getAllianceBuilding(defenceAllianceId, GlobalType.mapAllianceCity);
                final long nodeId = allianceBuilding.getNodeId();
                for (final long userId : AllianceService.instance.getAllianceMemberIdList(defenceAllianceId)) {
                    UserInfo def1 = AccountService.instance.getUserInfo(userId);
                    TroopService.instance.safeRemoveTroops(userId);
                    TroopInfo defTroop1 = new TroopInfo(allSoldiers);
                    defTroop1.setUserId(userId);
                    TroopService.instance.create(defTroop1);
                    TroopService.instance.startMarch(defTroop1, def1.getCityNodeId(), nodeId, MarchType.reinforce, null, MarchTimeType.Now, false);

                }
                for (final long userId : AllianceService.instance.getAllianceMemberIdList(attackAllianceId)) {
                    UserInfo def1 = AccountService.instance.getUserInfo(userId);
                    TroopService.instance.safeRemoveTroops(userId);
                    TroopInfo defTroop1 = new TroopInfo(allSoldiers);
                    defTroop1.setUserId(userId);
                    TroopService.instance.create(defTroop1);
                    TroopService.instance.startMarch(defTroop1, def1.getCityNodeId(), nodeId, MarchType.attack, null, MarchTimeType.Second_3, false);
                }
            }
        }

        if ("send_ticker".equals(request.v2)) {
            TickerNoticeType type = IdEnum.get(TickerNoticeType.class, Integer.parseInt(request.v3));
            ViewTicker ticker = new ViewTicker();
            ticker.type = type.id();
            switch (type) {
                case Maintain:
                    ticker.value1 = String.valueOf(System.currentTimeMillis() / 1000 + 60 * 60);
                    break;
                case System:
                    ticker.value1 = "测试通知";
                    break;
                case ResourceOpen:
                    ticker.value1 = String.valueOf(GlobalType.oil.id());
                    break;
                case KillMonster:
                    ticker.value1 = "国王";
                    ticker.value2 = String.valueOf(10);
                    ticker.value2 = String.valueOf(100);
                    break;
                case ActiviceStart:
                    ticker.value1 = "测试活动开始";
                    ticker.value2 = String.valueOf(System.currentTimeMillis() / 1000 + 60 * 60);
                    break;
                case Kingdom:
                    break;
                case ServerMerge:
                    ticker.value1 = String.valueOf(System.currentTimeMillis() / 1000 + 60 * 60);
                    break;
                case ActiviceEnd:
                    ticker.value1 = "测试活动结束";
                    ticker.value2 = String.valueOf(System.currentTimeMillis() / 1000 + 60 * 60);
                    break;
                case MonsterOpen:
                    ticker.value1 = String.valueOf(20);
                    ticker.value2 = String.valueOf(21);
                    ticker.value3 = String.valueOf(22);
                    break;
                case KingdomWarPrepare:
                    ticker.value1 = String.valueOf(3600);
                    break;
                case KingdomWarStart:
                    break;
                case KingdomWarFinishCrownFight:
                case KingdomWarStartCrownGuard:
                    ticker.value1 = "名字1";
                    break;
                case KingdomWarChangeCrownOwner:
                    ticker.value1 = "联盟1";
                    ticker.value2 = "联盟2";
                    break;
                case KingdomWarNewKing:
                case KingdomOfficerGood:
                case KingdomOfficerBad:
                    ticker.value1 = "玩家1";
                    ticker.value2 = "" + GlobalType.kingdomPrisoner.id();
                    ticker.value4 = "0";
                    break;
                case KingdomWarChangeKingdomName:
                case KingdomWarChangeFlag:
                    ticker.value1 = "国王名";
                    ticker.value2 = "王国名";
                    ticker.value4 = "0";
                    break;
                case KingdomResourceChange:
                    ticker.value1 = "国王名";
                    ticker.value2 = "" + GlobalType.oil.id();
                    ticker.value3 = "" + GlobalType.mapOilMine.id();
                    ticker.value4 = "0";
                    break;
                case ChampionStart:
                    ticker.value1 = "5";
                    ticker.value2 = "胜利者联盟";
                    break;
                case CkWarStart:
                    ticker.value1 = "" + 1;
                    break;
                case LabaGemAward:
                    ticker.value1 = "ahhhhh";
                    ticker.value2 = String.valueOf(100);
                    break;
                case STWarStart:
                    ticker.value1 = "" + 1;
                    break;
                case MaxWish:
                    ticker.value1 = "hellolicu";
                    ticker.value2 = "1000";
                    ticker.value3 = "10000";
                    break;
                case TickerItem:
                    ticker.value1 = "ahh";
                    ticker.value2 = "你好啊";
                    break;
            }
            List<Long> users = WorldUserManager.getInstance().getAllOnlineUserIdList();
            for (long uid : users) {
                CommonResponse.addUpdateView(uid, ticker);
            }
        }
        return response;
    }

    private void testSwGenRank(RequestContext context, Request request, Response response) {
        String name = request.v2;
        UserInfo user = null;
        if (StringUtils.isNotBlank(name)) {
            user = parseUserInfo(name);
            if (user == null) {
                response.result = "找不到用户数据!";
                return ;
            }
        }
        SurvivalWarService.instance.testGenRank(user, request.v4, response);
    }

    private void testSwChBigStageTime(RequestContext context, Request request, Response response) {
        SurvivalWarService.instance.testChBigStageTime(request, response);
    }
    
    private void testSwFindUserWar(RequestContext context, Request request, Response response) {
    	 UserInfo user = parseUserInfo(request.v2);
         if (user == null && request.v4 == null) {
             response.result = "找不到用户数据!";
             return ;
         }
        SurvivalWarService.instance.testFindUserWar(request, response,user,request.v4);
    }

    private void testSwChangeWarTime(RequestContext context, Request request, Response response) {
        long warId = Long.parseLong(request.v2);
        SurvivalWar war = SurvivalWarDbToolManager.instance.findWarById(warId);
        if (war == null) {
            response.result = "war 不存在";
            return;
        }
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        long startTime = 0;
        if (request.v3 != null && !"".equals(request.v3) && !"0".equals(request.v3)) {
            try {
                startTime = sdf.parse(request.v3).getTime();
                war.setStartTime(startTime);
            } catch (ParseException e) {
                response.result = "开始时间格式不正确";
                return;
            }
        }
        long endTime = 0;
        if (request.v8 != null && !"".equals(request.v8) && !"0".equals(request.v8)) {
            try {
                endTime = sdf.parse(request.v8).getTime();
                if (war.getEndTime() < endTime) {
                    war.setWarStatus(GameEnums.SurvivalWarStatus.Fight);
                    war.setFinishTime(0l);
                }
                war.setEndTime(endTime);
            } catch (ParseException e) {
                response.result = "结束时间格式不正确";
            }
        }
        war.setWeekStart(SurvivalWarTimeManager.getCurMonday(war.getStartTime()));
        SurvivalWarDbToolManager.instance.updateSurvivalWar(war);
    }

    private void testSwChangeUserScore(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v2);
        if (user == null) {
            response.result = "用户不存在！";
            return;
        }
        SurvivalWar war = SurvivalWarService.instance.getCurrentWar(user.getId());
        SurvivalWarFlagUser flagUser =  SurvivalWarDbToolManager.instance.findSurvivalWarFlagUser(user.getId(), war.getId());
        int score = request.v4.intValue();
        flagUser.setGoal(score);
        SurvivalWarDbToolManager.instance.updateSurvivalWarFlagUser(flagUser);
    }
    
    private void testSwChangeAlliScore(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v2);
        if (user == null) {
            response.result = "用户不存在！";
            return;
        }
        AllianceInfo allianceInfo = AllianceService.instance.getAllianceInfo(user.getAllianceId());
        if (allianceInfo == null) {
            response.result = "联盟不存在！";
            return;
        }
        int score = request.v4.intValue();
        SurvivalWar war = SurvivalWarService.instance.getCurrentWar(user.getId());
        SurvivalWarFlagAlli flagAlli = SurvivalWarDbToolManager.instance.findFlagAlliMap(war.getId()).get(allianceInfo.getId());
        flagAlli.setTerriScore(score);
        SurvivalWarDbToolManager.instance.updateSurvivalWarFlagAlli(flagAlli);
    }
    
    private void testSwResetAlliInspire(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v2);
        if (user == null) {
            response.result = "用户不存在！";
            return;
        }
        AllianceInfo allianceInfo = AllianceService.instance.getAllianceInfo(user.getAllianceId());
        if (allianceInfo == null) {
            response.result = "联盟不存在！";
            return;
        }
        SurvivalWar war = SurvivalWarService.instance.getCurrentWar(user.getId());
        SurvivalWarInspire inspire = SurvivalWarDbToolManager.instance.findSurvivalWarInspire(war.getId(), user.getAllianceId());
        inspire.setInspireCount(0);
        inspire.setUserInspireLog("");
        SurvivalWarDbToolManager.instance.updateSurvivalWarInspire(inspire);
    }

    
    private void testEwFindCurrentWar(RequestContext context, Request request, Response response) {
       ExpeditionWarService.instance.testFindCurrentWar(request, response);
    }
    
    private void testEwFindWarById(RequestContext context, Request request, Response response) {
    	ExpeditionWar war = ExpeditionWarDbToolManager.instance.findWar(request.v4);
    	if(war == null) {
    		response.result = "当前没有战斗";
    		return;
    	}
    	String flagServers = "";
    	String sql = "select * from " + ExpeditionWarFlagServer.EntryTableName + " where war_id = "+request.v4;
        List<ExpeditionWarFlagServer> flags = ExpeditionWarDbToolManager.instance.findFlagServerList(sql);
        if(flags.size() == 0) {
        	flagServers = "没有对应的flagservers";
        }else {
			for(ExpeditionWarFlagServer flagServer : flags) {
				flagServers += String.valueOf(flagServer.getServerId()) + ",";
			}
		}
    	response.result = war.toString() + "==============对应的flagServers:"+flagServers;
    }
    
    private void testChangeFlagServerByWarId(RequestContext context, Request request, Response response) {
    	ExpeditionWar war = ExpeditionWarDbToolManager.instance.findWar(request.v4);
    	if(war == null) {
    		response.result = "当前没有战斗";
    		return;
    	}
    	int sourceFlagServerId = request.v5.intValue(); 
    	int targetFlagServerId = request.v5.intValue(); 
    	
    	ExpeditionWarFlagServer flagServer = ExpeditionWarDbToolManager.instance.findFlagServerByWarIdAndServerId(request.v4, sourceFlagServerId);
    	flagServer.setServerId(targetFlagServerId);
    	ExpeditionWarDbToolManager.instance.updateServerFlag(flagServer, "远征测试");
    	
    	response.result = "修改成功";
    }
    
    private void testEwChangeWarTime(RequestContext context, Request request, Response response) {
        long warId = Long.parseLong(request.v2);
        ExpeditionWar war = ExpeditionWarDataManager.instance.findWar(warId);
        if (war == null) {
            response.result = "war 不存在";
            return;
        }
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        long startTime = 0;
        if (request.v3 != null && !"".equals(request.v3) && !"0".equals(request.v3)) {
            try {
                startTime = sdf.parse(request.v3).getTime();
                war.setStartTime(startTime);
            } catch (ParseException e) {
                response.result = "开始时间格式不正确";
                return;
            }
        }
        long endTime = 0;
        if (request.v8 != null && !"".equals(request.v8) && !"0".equals(request.v8)) {
            try {
                endTime = sdf.parse(request.v8).getTime();
                war.setEndTime(endTime);
            } catch (ParseException e) {
                response.result = "结束时间格式不正确";
            }
        }
        
        long fight1 = 0;
        if (request.v9 != null && !"".equals(request.v9) && !"0".equals(request.v9)) {
            try {
            	fight1 = sdf.parse(request.v9).getTime();
                war.setFight1(fight1);;
            } catch (ParseException e) {
                response.result = "开始时间格式不正确";
                return;
            }
        }
        long fight1End = 0;
        if (request.v10 != null && !"".equals(request.v10) && !"0".equals(request.v10)) {
            try {
                fight1End = sdf.parse(request.v10).getTime();
                war.setFight1End(fight1End);
            } catch (ParseException e) {
                response.result = "结束时间格式不正确";
            }
        }
        
        long fight2 = 0;
        if (request.v11 != null && !"".equals(request.v11) && !"0".equals(request.v11)) {
            try {
            	fight2 = sdf.parse(request.v11).getTime();
                war.setFight2(fight2);;
            } catch (ParseException e) {
                response.result = "开始时间格式不正确";
                return;
            }
        }
        long fight2End = 0;
        if (request.v12 != null && !"".equals(request.v12) && !"0".equals(request.v12)) {
            try {
                fight2End = sdf.parse(request.v12).getTime();
                war.setFight2End(fight2End);
            } catch (ParseException e) {
                response.result = "结束时间格式不正确";
            }
        }
        
        long fight3 = 0;
        if (request.v13 != null && !"".equals(request.v13) && !"0".equals(request.v13)) {
            try {
            	fight3 = sdf.parse(request.v13).getTime();
                war.setFight3(fight3);;
            } catch (ParseException e) {
                response.result = "开始时间格式不正确";
                return;
            }
        }
        long fight3End = 0;
        if (request.v14 != null && !"".equals(request.v14) && !"0".equals(request.v14)) {
            try {
                fight3End = sdf.parse(request.v14).getTime();
                war.setFight3End(fight3End);
            } catch (ParseException e) {
                response.result = "结束时间格式不正确";
            }
        }
        
        ExpeditionWarDbToolManager.instance.updateWar(war);
    }
    
    private void testEwMatchSemi(RequestContext context, Request request, Response response) {
    	long season = Long.parseLong(request.v3);
    	long now = Time.nowLong();
    	List<ExpeditionWar> warList = ExpeditionWarDbToolManager.instance.findPreWarListBySeason(season);
    	if(warList != null && warList.size() > 0) {
    		for(ExpeditionWar war : warList) {
    			war.setStartTime(now - Time.Day * 15);
    			war.setEndTime(now - Time.Day * 14);
    			war.setFight1(war.getStartTime() + Time.Hour);
    			war.setFight1End(war.getStartTime() + Time.Hour*2);
    			war.setFight2(war.getStartTime() + Time.Hour*3);
    			war.setFight2End(war.getStartTime() + Time.Hour*4);
    			war.setFight3(war.getStartTime() + Time.Hour*5);
    			war.setFight3End(war.getStartTime() + Time.Hour*6);
    			war.setWarStatus(ExpeditionWarStatus.Finish);
    			ExpeditionWarDbToolManager.instance.updateWar(war);
    		}
    	}
		response.result = "设置成功";
    }
    
    private void testEwMatchFinal(RequestContext context, Request request, Response response) {
    	long season = Long.parseLong(request.v3);
    	long now = Time.nowLong();
    	List<ExpeditionWar> warList = ExpeditionWarDbToolManager.instance.findSemiWarListBySeason(season);
    	if(warList != null && warList.size() > 0) {
    		for(ExpeditionWar war : warList) {
    			war.setStartTime(now - Time.Day * 15);
    			war.setEndTime(now - Time.Day * 14);
    			war.setFight1(war.getStartTime() + Time.Hour);
    			war.setFight1End(war.getStartTime() + Time.Hour*2);
    			war.setFight2(war.getStartTime() + Time.Hour*3);
    			war.setFight2End(war.getStartTime() + Time.Hour*4);
    			war.setFight3(war.getStartTime() + Time.Hour*5);
    			war.setFight3End(war.getStartTime() + Time.Hour*6);
    			war.setWarStatus(ExpeditionWarStatus.Finish);
    			ExpeditionWarDbToolManager.instance.updateWar(war);
    		}
    	}
		response.result = "设置成功";
    }

    private void testCollectHeroOpen(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v2);
        if (user == null) {
            response.result = "用户不存在！";
            return;
        }
        CollectHeroActivityConf actConf = CollectHeroActivityManager.instance.getCurrentActConf();
        if (actConf == null) {
            response.result = "活动未开启";
            return;
        }
        CollectHeroActivityService.instance.testOpenActivity(user, actConf, response);
    }

    /*
     * 指挥官城市榜：星球榜和本服榜的排序维度统一为：城市等级-城内建筑战力 -总战力
     * 指挥官等级榜：星球榜和本服榜的排序维度统一为：等级-经验值-总战力
     * 指挥官副官榜、指挥官功勋榜、指挥官杀敌榜，第二维度由按照ID统一修改为按指挥官总战力排。
     */
    private void testStarRank(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v2);
        if (user == null) {
            response.result = "用户不存在！";
            return;
        }
        RankInfoType rankType = IdEnum.get(RankInfoType.class, request.v4.intValue());
        CrossStarUserRank userRank = StarRankDBToolManager.instance.getCrossStarUserRank(user.getId(), rankType.id());
        if (userRank == null) {
            response.result = "没有此类型的排行榜数据";
            return;
        }
        switch (rankType) {
            case StarUserPower: {
                userRank.setScore(request.v5);
                userRank.setUserPower(request.v5.intValue());
                StarRankDBToolManager.instance.update(userRank);
                break;
            }
            case StarUserKillEnemy: {
                userRank.setScore(request.v5);
                StarRankDBToolManager.instance.update(userRank);
                break;
            }
            case StarUserLevel: {
                userRank.setScore2(request.v6);
                StarRankDBToolManager.instance.update(userRank);
                break;
            }
            case StarUserMajorCityLevel: {
                userRank.setScore2(request.v6);
                StarRankDBToolManager.instance.update(userRank);
                break;
            }
            default:{
                response.result = "未处理的类型";
                break;
            }
        }
        response.result = "修改完毕，重新打开排行榜";
    }

    private void testCommonRank(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v2);
        if (user == null) {
            response.result = "用户不存在！";
            return;
        }
        RankInfoType rankType = IdEnum.get(RankInfoType.class, request.v4.intValue());
        switch (rankType) {
            case UserPower: {
                //UserPowerStatistic stat = UserStatisticService.instance.getPowerStatByUid(user.getId());
                RankingManager.instance.get(rankType).recordRanking(user.getId(), request.v5);
                break;
            }
            case UserKillEnemy: {
                //UserPowerStatistic stat = UserStatisticService.instance.getPowerStatByUid(user.getId());
                UserBattleStatistic battleStat = UserStatisticService.instance.getBattleStatByUid(user.getId());
                battleStat.setKillCount(request.v5);
                UserStatisticService.instance.update(battleStat);
                long power = RankingManager.instance.get(RankInfoType.UserPower).getScore(user.getId());
                RankingManager.instance.get(rankType).recordRanking(user.getId(), request.v5, power);
                break;
            }
            case UserMajorCityLevel: {
                // 城市等级-城内建筑战力 -总战力
                int cityLevel = CityService.instance.getCityLevel(user.getId());
                //UserPowerStatistic stat = UserStatisticService.instance.getPowerStatByUid(user.getId());
                long cityPower = request.v6;
                long power = RankingManager.instance.get(RankInfoType.UserPower).getScore(user.getId());
                RankingManager.instance.get(rankType).recordRanking(user.getId(), cityLevel, cityPower, power);
                break;
            }
            case HeroPower: {
                UserPowerStatistic stat = UserStatisticService.instance.getPowerStatByUid(user.getId());
                stat.setHero(request.v5.intValue());
                UserStatisticService.instance.update(stat, false);
                long power = RankingManager.instance.get(RankInfoType.UserPower).getScore(user.getId());
                RankingManager.instance.get(rankType).recordRanking(user.getId(), request.v5, power);
                break;
            }
            case UserLevel: {
                // 等级-经验值-总战力
                user.setXp(request.v6.intValue());
                AccountService.instance.update(user);
                long level = user.getLevel();
                long xp = user.getXp();
                long power = RankingManager.instance.get(RankInfoType.UserPower).getScore(user.getId());
                RankingManager.instance.get(rankType).recordRanking(user.getId(), level, xp, power);
                break;
            }
            default:{
                response.result = "未处理的类型";
                break;
            }
        }
        response.result = "修改完毕，重新打开排行榜";
    }

    private void testForthAnniReset(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v2);
        if (user == null) {
            response.result = "用户不存在！";
            return;
        }
        FourthAnniversaryAnnalsConf actConf = FourthAnniversaryAnnalsActivityManager.instance.getCurrentActConf();
        if (actConf == null) {
            response.result = "四周年年报已结束";
            return;
        }
        boolean success = FourthAnniversaryAnnalsActivityService.instance.testResetAnnals(user, actConf);
        if (success) {
            response.result = "年报重置成功";
        } else {
            response.result = "年报重置失败";
        }
    }

    private void testForthAnniBpScore(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v2);
        if (user == null) {
            response.result = "用户不存在！";
            return;
        }
        FourthAnniversaryBpConf actConf = FourthAnniversaryBpActivityManager.instance.getCurrentActConf();
        if (actConf == null) {
            response.result = "四周年BP已结束";
            return;
        }
        UserFourthAnniversaryBpAct userAct = FourthAnniversaryBpActivityService.instance.getOrCreateUserForthAnniversaryBpAct(user.getId(), actConf.id());
        int lockState = request.v5.intValue();
        if (lockState >= 0) {
            userAct.setUnlockSenior(lockState == 1);
        }
        int addScore = Math.max(1, request.v4.intValue());
        userAct.addScore(addScore);
        userAct.setLevel(actConf.getBpLevel(userAct.getScore()));
        FourthAnniversaryBpActivityService.instance.update(userAct);
        if (actConf != null) {
            ActivityService.instance.recordAnniCakeTask(user.getId(), TaskTypeEnum.ForthAnniversaryBP_LEVEL, actConf.getBpLevel(userAct.getScore()));
        }
        response.result = "玩家:" + user.getName() + " 增加积分:" + addScore;
    }

    private void testCatchFishConfPool(RequestContext context, Request request, Response response) {
        CatchFishActivityConf actConf = CatchFishActivityManager.instance.getCurrentActConf();
        if (actConf == null) {
            response.result = "捕鱼活动已结束";
            return;
        }
        int type = request.v4.intValue();
        if (type != GameEnums.Lottery.NUM_1.id() && type != GameEnums.Lottery.NUM_10.id()) {
            response.result = "第一个参数错误";
            return;
        }
        int count = Math.min(request.v5.intValue(), 5000);
        if (count <= 0) {
            response.result = "第二个参数错误";
            return;
        }
        int mapType = request.v6.intValue();
        if (mapType != 0 && mapType != 1) {
            response.result = "第三个参数错误";
            return;
        }
        int gid = request.v7.intValue();
        if (gid > 0 && !actConf.isValidFishGid(gid)) {
            response.result = "第四个参数错误";
            return;
        }
        int fishId = 0;
        if (gid > 0) {
            fishId = actConf.getFishConfMap().values().stream().filter(conf -> { return conf.getGid() == gid; }).findFirst().get().getId();
        }
        Set<Integer> catchCountTotalSet = Sets.newHashSet();
        Map<Integer, TreeSet<Integer>> poolFishIdLogs = Maps.newHashMap();
        int c = 0;
        Map<Integer, Integer> fishMap = Maps.newConcurrentMap();
        boolean get = false;
        for (; c < count; c++) {
            Map<Integer, Integer> fish = actConf.catchFishTest(type, mapType, 0, 0, catchCountTotalSet, poolFishIdLogs);
            fishMap = Stream.concat(fishMap.entrySet().stream(), fish.entrySet().stream()).collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, Integer::sum));
            if (fishId > 0 && fishMap.containsKey(fishId)) {
                get = true;
                break;
            }
        }
        StringBuffer s = new StringBuffer();
        for (Entry<Integer, Integer> fish : fishMap.entrySet()) {
            CatchFishActivityConf.FishConf fishConf = actConf.getFishConfMap().get(fish.getKey());
            s.append(fishConf.getGid()).append(",").append(fish.getValue()).append(";");
        }
        String r = "使用" + (mapType == 0 ? "普通渔网" : " 高级渔网") + "共" + c + "次" + (type == GameEnums.Lottery.NUM_10.id() ? "十连抽" : "单抽");
        if (gid > 0) {
            if (get) {
                r = r + "捕到了" + gid + "\n";
            } else {
                r = r + "未捕获" + gid + "\n";
            }
        }
        response.result = r + s;
    }

    private void testCatchFishPrintRankCache(RequestContext context, Request request, Response response) {
        CatchFishActivityConf actConf = CatchFishActivityManager.instance.getCurrentActConf();
        if (actConf == null) {
            response.result = "捕鱼活动已结束";
            return;
        }
        RPCCatchFishPrintRankCache.Request req = new RPCCatchFishPrintRankCache.Request();
        req.aid = actConf.id();
        req.group = request.v4.intValue();
        req.topN = request.v5.intValue();
        CatchFishRouter.toMinServer(0, req, null);
        response.result = "在cross_kingdom_war的debug.log查看打印结果";
    }

    private void testCatchFishChScore(RequestContext context, Request request, Response response) {
        CatchFishActivityConf actConf = CatchFishActivityManager.instance.getCurrentActConf();
        if (actConf == null) {
            response.result = "捕鱼活动已结束";
            return;
        }
        long now = Time.nowLong();
        int addScore = request.v4 == null ? 0 : request.v4.intValue();
        int stolenTimes = request.v5 == null ? -1 : request.v5.intValue();
        if ("all".equals(request.v2)) {
            String sql = "select * from " + UserCatchFishAct.EntryTableName + " where activity_id = ?";
            List<UserCatchFishAct> userActList = CatchFishActivityService.instance.getStorageManager().getDbTool().queryList(sql, UserCatchFishAct.class, new Object[]{actConf.id()});
            List<Long> userIds = new ArrayList<>(userActList.size());
            for (UserCatchFishAct userAct : userActList) {
                if (userAct.getScore() <= 0) {
                    continue;
                }
                userAct.setScore(userAct.getScore() + addScore);
                userAct.setScoreTime(now);
                CatchFishActivityService.instance.update(userAct);
                userIds.add(userAct.getUserId());
            }
            RPCCatchFishChUserInfo.Request req = new RPCCatchFishChUserInfo.Request();
            req.aid = actConf.id();
            req.group = actConf.getGroupId();
            req.score = addScore;
            req.stolenTimes = stolenTimes;
            req.userIds = userIds;
            CatchFishRouter.toMinServer(0, req, null);
        } else {
            UserInfo user = parseUserInfo(request.v2);
            if (user == null) {
                response.result = "用户不存在！";
                return;
            }
            long userId = user.getId();
            UserCatchFishAct userAct = CatchFishActivityService.instance.getUserCatchFishAct(userId, actConf.id());
            if (userAct == null) {
                response.result = "角色[" + request.v2 + "]没有活动数据";
                return;
            }
            userAct.setScore(userAct.getScore() + addScore);
            userAct.setScoreTime(Time.nowLong());
            CatchFishActivityService.instance.update(userAct);
            RPCCatchFishChUserInfo.Request req = new RPCCatchFishChUserInfo.Request();
            req.aid = actConf.id();
            req.group = actConf.getGroupId();
            req.score = addScore;
            req.stolenTimes = stolenTimes;
            CatchFishRouter.toMinServer(userAct.getUserId(), req, null);
        }
    }

    private void testCatchFishClear(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v2);
        if (user == null) {
            response.result = "用户不存在！";
            return;
        }
        CatchFishActivityConf actConf = CatchFishActivityManager.instance.getCurrentActConf();
        if (actConf == null) {
            response.result = "捕鱼活动已结束";
            return;
        }
        long userId = user.getId();
        UserCatchFishAct userAct = CatchFishActivityService.instance.getUserCatchFishAct(userId, actConf.id());
        if (userAct != null) {
            CatchFishActivityService.instance.delete(userAct);
        }
        Map<Long, UserCatchFishActSteal> userCatchFishActSteal = CatchFishActivityService.instance.getUserCatchFishActSteal(userId, actConf.id());
        for (UserCatchFishActSteal userSteal : userCatchFishActSteal.values()) {
            CatchFishActivityService.instance.delete(userSteal);
        }
        String deleteCrossActData = "SELECT id,act_id FROM " + CatchFishCrossUserInfo.EntryTableName + " WHERE `user_id` = ?";
        List<Map> list = CatchFishActivityService.instance.getCrossReadDbTool().getList(deleteCrossActData, new Object[]{userId});
        long id = 0;
        for (@SuppressWarnings("rawtypes") Map row : list) {
            long aid = ((Number) row.get("act_id")).longValue();
            if (aid == actConf.id()) {
                id = ((Number) row.get("id")).longValue();
                break;
            }
        }
        CatchFishCrossUserInfo catchFishCrossUserInfo = CatchFishActivityService.instance.getCrossReadDbTool().get(CatchFishCrossUserInfo.class, id);
        if (catchFishCrossUserInfo != null) {
            // 防止偷鱼榜单空指针
            catchFishCrossUserInfo.setScore(0);
            catchFishCrossUserInfo.setUpdateTime(Time.nowLong());
            catchFishCrossUserInfo.setCatchFishCount(0);
            catchFishCrossUserInfo.getFishMap().clear();
            catchFishCrossUserInfo.getFishStealMap().clear();
            catchFishCrossUserInfo.setStolenTimes(0);
            CatchFishActivityService.instance.getCrossWriteDbTool().update(catchFishCrossUserInfo);
        }
        response.result = "删除完毕, 重新登录游戏";
        return;
    }

    private void testCatchFishResetGuide(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v2);
        if (user == null) {
            response.result = "用户不存在！";
            return;
        }
        UserCatchFishHistoryAct userHistory = CatchFishHistoryService.instance.getUserCatchFishHistoryAct(user.getId());
        if (userHistory != null) {
            userHistory.getFishCollectionMap().clear();
            CatchFishHistoryService.instance.update(userHistory);
            response.result = "";
            if (!ItemService.instance.hasEnoughItem(user.getId(), GlobalType.itemCatchFishFood.id(), 0, 1, false)) {
                RewardService.getInstance().giveReward(user, GlobalType.itemCatchFishFood.id(), 1);
                response.result += "送一个饵料.......";
            }
            response.result += "操作成功~";
            return;
        }
        response.result = "无需重置~";
    }

    private void testCatchFishMail(RequestContext context, Request request, Response response) {
        // 邮件类型
        int t = request.v5.intValue();
        CatchFishActivityConf actConf = CatchFishActivityManager.instance.getActConfById(request.v4);
        if (actConf == null && t != MailType.CatchFishConnectLineAutoGetReward.id()) {
            response.result = "捕鱼活动已结束";
            return; 
        }
        CatchFishActivityService.instance.testSendMail(request.v4, request.v6, t);
    }

    private void testCatchFish(RequestContext context, Request request, Response response) {
        CatchFishActivityConf actConf = CatchFishActivityManager.instance.getCurrentActConf();
        if (actConf == null) {
            response.result = "捕鱼活动已结束";
            return; 
        }
        int m = request.v4 == null ? 0 : request.v4.intValue();
        int c = request.v5 == null ? 1 : Math.min(request.v5.intValue(), 150);
        int d = request.v6 == null ? 1 : request.v6.intValue();
        int t = request.v7 == null ? 1 : request.v7.intValue();
        List<Long> allLocalUsers = WorldUserManager.getInstance().getAllLocalUsers();
        List<Long> userIds = allLocalUsers.subList(0, Math.min(allLocalUsers.size(), c));
        //List<Long> userIds = GameUtility.getRandomListWithExcept(Math.min(allLocalUsers.size(), c), allLocalUsers, null);
        PoolConf poolConf = actConf.selectPool(m, t);
        if (poolConf == null) {
            response.result = "未获取到鱼池配置";
            return;
        }
        for (Long userId : userIds) {
            UserInfo userInfo = AccountService.instance.getUserInfo(userId);
            UserCatchFishAct userAct = CatchFishActivityService.instance.getOrCreateUserCatchFishAct(userInfo, actConf.getBase().getId());
            Set<Integer> catchCntTotalSet = Sets.newTreeSet();
            Map<Integer, TreeSet<Integer>> logs = Maps.newHashMap();
            Map<Integer, Integer> fishIdMap = actConf.catchFish(poolConf, t, userAct.getCatchFishCount(), d, actConf.getCatchIdCount(), catchCntTotalSet, logs);
            RPCCatchFishCatchGetReward.Request req = new RPCCatchFishCatchGetReward.Request();
            req.test = true;
            req.aid = actConf.getBase().getId();
            req.groupId = actConf.getGroupId();
            req.fromServerId = ConstantConfig.server_id;
            req.userId = userId;
            req.viewUserInfo = ViewService.instance.createViewCatchFishRank(userId);
            req.fishIdList = GameUtility.convertMapToIntList(fishIdMap);
            req.catchCntTotalList = Lists.newArrayList(catchCntTotalSet);
            CatchFishRouter.toMinServer(userId, req, null);
        }
    }

    private void testCatchFishLevel(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v2);
        if (user == null) {
            response.result = "用户不存在！";
            return; 
        }
        // 增加等级,不处理等级奖励,0:等级和经验归零
        int addLevel = request.v4 == null ? -1 : request.v4.intValue();
        // 增加经验
        int addExp = request.v5 == null ? 0 : request.v5.intValue();
        CatchFishActivityConf actConf = CatchFishActivityManager.instance.getCurrentActConf();
        if (actConf == null) {
            response.result = "捕鱼活动已结束";
            return; 
        }
        UserCatchFishAct userAct = CatchFishActivityService.instance.getOrCreateUserCatchFishAct(user, actConf.getBase().getId());
        if (addExp > 0) {
            // 优先根据经验值增加等级
            userAct.addCatchExp(addExp, actConf);
        } else {
            if (addLevel > 0) {
                userAct.setCatchLevel(userAct.getCatchLevel() + addLevel);
            } else if (addLevel == 0) {
                userAct.setCatchExp(0);
                userAct.setCatchLevel(0);
            }
        }
        CatchFishActivityService.instance.update(userAct);
    }

    private void testCatchFishAchieve(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v2);
        if (user == null) {
            response.result = "用户不存在！";
            return; 
        }
        int type = request.v4.intValue(); // 成就类型:0全部完成,-1重置所有成就
        int prog = request.v5.intValue(); // 进度值:0进度清0
        CatchFishActivityConf actConf = CatchFishActivityManager.instance.getCurrentActConf();
        if (actConf == null) {
            response.result = "捕鱼活动已结束";
            return; 
        }
        UserCatchFishAct userAct = CatchFishActivityService.instance.getOrCreateUserCatchFishAct(user, actConf.getBase().getId());
        if (type == -1) {
            for (Entry<Integer, CatchFishAchieveConf> a : actConf.getAchConfMap().entrySet()) {
                userAct.getAchieveMap().put(a.getKey(), 0);
            }
            userAct.getAchieveRewardSet().clear();
            CatchFishActivityService.instance.update(userAct);
            return;
        }
        if (type == 0) {
            for (Entry<Integer, CatchFishAchieveConf> a : actConf.getAchConfMap().entrySet()) {
                userAct.getAchieveMap().put(a.getKey(), a.getValue().getCheckNum());
            }
            CatchFishActivityService.instance.update(userAct);
            return;
        }
        for (Entry<Integer, CatchFishAchieveConf> a : actConf.getAchConfMap().entrySet()) {
            int id = a.getKey();
            CatchFishAchieveConf conf = a.getValue();
            if (conf.getType() != type) {
                continue;
            }
            int newProg = 0;
            if (prog > 0) {
                Integer progress = userAct.getAchieveMap().get(id);
                newProg = Math.min(conf.getCheckNum(), progress == null ? prog : (progress + prog));
            }
            userAct.getAchieveMap().put(id, newProg);
        }
        CatchFishActivityService.instance.update(userAct);
    }

    private void testUserTask(RequestContext context, Request request, Response response) {
        long userId = Long.parseLong(request.v2);
        Map<Integer, UserTaskConf> taskMap = ConfigManager.getInstance().getUserTaskConfMap();
        List<Integer> taskIdList = Lists.newArrayList();
        for (Entry<Integer, UserTaskConf> tConf : taskMap.entrySet()) {
            UserTaskConf conf = tConf.getValue();
            UserTask curTask = UserTaskService.instance.findLine(userId, conf.getTaskLine());
            if (curTask == null) {
                LoggerService.debug("user {} UserTask is null, task id {}.", userId, tConf.getKey());
                continue;
            }
            if (curTask.getTarget() >= conf.getTargetCount()) {
                continue;
            }
            curTask.setTarget(conf.getTargetCount());
            UserTaskService.instance.update(curTask);
            taskIdList.add(curTask.getLine());
        }
        LoggerService.debug("user {} UserTask change target. TaskId is {}.", userId, taskIdList.toString());
    }

    private void testSetTitanOneSkillLevel(RequestContext context, Request request, Response response) {
    	long userId = Long.parseLong(request.v2);
    	int gid = Integer.parseInt(request.v3);
    	int level = Integer.parseInt(request.v8);

    	 try {
    		 	TitanSkill skill = TitanService.instance.getTitanSkillByGid(userId, gid);
    	    	skill.setLevel(level - 1);
    	    	TitanService.instance.updateTitanSkill(skill);
	        } catch (Exception e) {
	        	response.success = false;
	        	return;
	        }
    	 response.success = true;
	}
    private void testDeleteTitanSkin(RequestContext context, Request request, Response response) {
    	long userId = Long.parseLong(request.v2);
    	int gid = Integer.parseInt(request.v3);
    	try {
    		 	TitanSkin skin = TitanService.instance.getTitanSkinsByGid(userId, gid);
    	    	TitanService.instance.deleteTitanSkin(skin);
	        } catch (Exception e) {
	        	response.success = false;
	        	return;
	        }
    	 response.success = true;
	}
    private void testsetTitanEquipPartLevel(RequestContext context, Request request, Response response) {
    	long userId = Long.parseLong(request.v2);
    	int gid = Integer.parseInt(request.v3);
    	int level = Integer.parseInt(request.v8);

    	 try {
    		 	TitanEquipPart part = TitanService.instance.getEquipPartByGid(userId, gid);
    		 	part.setLevel(level);
    	    	TitanService.instance.updateEquipPart(part);
	        } catch (Exception e) {
	        	response.success = false;
	        	return;
	        }
    	 response.success = true;
	}
    
    private void testsetTitanEquipSkillLevel(RequestContext context, Request request, Response response) {
    	long userId = Long.parseLong(request.v2);
    	int gid = Integer.parseInt(request.v3);
    	int level = Integer.parseInt(request.v8);

    	 try {
    		 	TitanEquipSkill skill = TitanService.instance.getEquipSkillByGid(userId, gid);
    		 	skill.setLevel(level-1);
    	    	TitanService.instance.updateEquipSkill(skill);
	        } catch (Exception e) {
	        	response.success = false;
	        	return;
	        }
    	 response.success = true;
	}
    
    private void testStarUpTitanSkin(RequestContext context, Request request, Response response) {
    	long userId = Long.parseLong(request.v2);
    	int gid = Integer.parseInt(request.v3);
    	int level = Integer.parseInt(request.v8);

    	 try {
    		 	TitanSkin skin = TitanService.instance.getTitanSkinsByGid(userId, gid);
    		 	skin.setLevel(level);
    	    	TitanService.instance.updateTitanSkin(skin);
	        } catch (Exception e) {
	        	response.success = false;
	        	return;
	        }
    	 response.success = true;
	}
    

    private void testSetTitanActiveCountdown(RequestContext context, Request request, Response response) {
        long userId = Long.parseLong(request.v2);
        int type = Integer.parseInt(request.v3);
        int timeleft = Integer.parseInt(request.v8);
        if (TitanConfManager.getInstance().isCostActiveTitan(type)) {
            response.resultList.add("指定type=" + type + "不是倒计时激活泰坦");
            return;
        }
        Titan titan = TitanService.instance.getTitan(userId, type);
        if (titan.getStatus() == TitanStatus.active) {
            response.resultList.add("指定type=" + type + "已经激活");
            return;
        }
        if (titan.getFinishTime() == 0) {
            response.resultList.add("指定type=" + type + "还未开始计时");
            return;
        }
        titan.setFinishTime(Time.nowInt() + timeleft * 60);
        TitanService.instance.updateTitan(titan);
        response.success = true;
        response.resultList.add("操作成功");
    }

    private void testRestTitanActiveCountdown(RequestContext context, Request request, Response response) {
        long userId = Long.parseLong(request.v2);
        int type = Integer.parseInt(request.v3);
        if (TitanConfManager.getInstance().isCostActiveTitan(type)) {
            response.resultList.add("指定type=" + type + "不是倒计时激活泰坦");
            return;
        }
        Titan titan = TitanService.instance.getTitan(userId, type);
        titan.setStatus(TitanStatus.inactive);
        titan.setFinishTime(0);
        titan.setAdvanceLevel(0);
        titan.setAdvanceStage(0);
        titan.setXp(0);
        titan.setStamina(0);
        titan.setLastUpdateStaminaTime(0);
        titan.setTroopId(0);
        titan.setGoldBuyStaminaCount(0);
        TitanService.instance.updateTitan(titan);
        response.success = true;
        response.resultList.add("操作成功");
    }

	private void testSetTitanSkillLevel(RequestContext context, Request request, Response response) {
		long userId = Long.parseLong(request.v2);
		int level = Integer.parseInt(request.v8);
		List<TitanSkill> skills = TitanService.instance.queryTitanSkills(userId);
		for(TitanSkill skill : skills) {
			skill.setLevel(level -1);
			TitanService.instance.updateTitanSkill(skill);
		}
		 try {
	         } catch (Exception e) {
	        	response.success = false;
         }
		 response.success = true;

    }

	private void testSetTitanStage(RequestContext context, Request request, Response response) {
		long userId = Long.parseLong(request.v2);
		int type = Integer.parseInt(request.v3);
		int advanceLevel = Integer.parseInt(request.v8);
		int advanceStage = Integer.parseInt(request.v9);


        try {
			 	Titan titan = TitanService.instance.getTitan(userId, type);
				titan.setAdvanceLevel(advanceLevel-1);
				titan.setAdvanceStage(advanceStage);

				TitanService.instance.updateTitan(titan);
	        } catch (Exception e) {
	        	response.success = false;
	        	return;
	        }
		 response.success = true;
	}

	private void testSetTitanLevel(RequestContext context, Request request, Response response) {
		long userId = Long.parseLong(request.v2);
		int type = Integer.parseInt(request.v3);
		int level = Integer.parseInt(request.v8);


        try {
            Titan titan = TitanService.instance.getTitan(userId, type);
            List<TitanConf> titanConfs = ConfigManager.getInstance().getTitanConfMap().get(type);
            TitanConf targetConf = null;
            for (TitanConf titanConf : titanConfs) {
                if (titanConf.getLevel() == level - 1) {
                    targetConf = titanConf;
                }
            }

            titan.setGid(targetConf.getGid());

            TitanService.instance.updateTitan(titan);
        } catch (Exception e) {
	        	response.success = false;
	        	return;
         }
		 response.success = true;
	}

	private void testActiveTitan(RequestContext context, Request request, Response response) {
		 long userId = Long.parseLong(request.v2);
		 int type = Integer.parseInt(request.v3);
		 Titan titan = TitanService.instance.getTitan(userId, type);
		 if(titan == null) {
			 response.success = false;
			 return;
		 }
		 try {
			  titan.setStatus(TitanStatus.active);
			  TitanService.instance.updateTitan(titan);
	        } catch (Exception e) {
	        	response.success = false;
	        	return;
	        }
		 response.success = true;
	}

	private void testResetTitan(RequestContext context, Request request, Response response) {
		 long userId = Long.parseLong(request.v2);
		 List<Titan> titans = TitanService.instance.getTitans(userId);
		 List<TitanSkill> titanSkills = TitanService.instance.queryTitanSkills(userId);
		 
		 List<TitanEquip> titanEquips = TitanService.instance.getEquips(userId);
		 List<TitanEquipPart> titanEquipParts = TitanService.instance.getEquipParts(userId);
		 List<TitanEquipSkill> titanEquipSkills = TitanService.instance.getEquipSkills(userId);
		 
        try {
			  	 LoggerService.debug("testResetTitan titan size :{}",titans.size());
				 for(Titan titan : titans) {
					 LoggerService.debug("testResetTitan delete titan gid ",titan.getGid());

					 TitanService.instance.deleteTitan(titan);
				 }
				 LoggerService.debug("testResetTitan delete titan skills size :{} ",titanSkills.size());
				 for(TitanSkill skill : titanSkills) {
					 TitanService.instance.deleteSkill(skill);
				 }
				 
				 for(TitanEquip equip : titanEquips) {
					 TitanService.instance.deleteEquip(equip);
				 }
				 
				 for(TitanEquipPart e : titanEquipParts) {
					 TitanService.instance.deleteEquipPart(e);
				 }
				 
				 for(TitanEquipSkill equipSkill : titanEquipSkills) {
					 TitanService.instance.deleteEquipSkill(equipSkill);
				 }
	        } catch (Exception e) {
	        	response.success = false;
	        	return;
	        }
		response.success = true;
	}

    private void testDecorateChrisTreeMessageSize(RequestContext context, Request request, Response response) throws IOException {
        RPCDecorateChrisTreeOpenPanel.Response r1 = new RPCDecorateChrisTreeOpenPanel.Response();
        RPCDecorateChrisTreeOpenPanel.Response r2 = new RPCDecorateChrisTreeOpenPanel.Response();

        createTestUserRankingData(r1, r2);
        createTestAllianceRankingData(r1, r2);
        byte[] bytes1 = MyMessagePack.getInstance().write(r1);
        byte[] bytes2 = MyMessagePack.getInstance().write(r2);
        response.resultList.add("用户数:" + r1.userInfo.ranks.size() + ", 联盟数:" + r1.alliInfo.ranks.size());
        response.resultList.add("老的消息长度:" + bytes1.length + ", 新的消息长度:" + bytes2.length);
    }

    private void createTestUserRankingData(RPCDecorateChrisTreeOpenPanel.Response r1, RPCDecorateChrisTreeOpenPanel.Response r2) {
        Ranking ranking = RankingManager.instance.get(RankInfoType.UserPower);
        List<RankUnit> units = ranking.topN(100);
        r1.userInfo = new ViewRankInfo();
        r2.userInfo = new ViewRankInfo();
        for (RankUnit unit : units) {
            long id = unit.getId();
            ViewUserSimple view = ViewService.instance.createUserInfoViewByOthers(id);
            if (view == null) {
                continue;
            }
            WorldUser user = WorldUserManager.getInstance().getUserRead(id);
            if (user == null)
                continue;
            if (user.hasAlliance()) {
                WorldAlliance alliance = WorldAllianceManager.getInstance().getAllianceRead(user.getAllianceId());
                if (alliance != null) {
                    view.allianceFullName = alliance.getName();
                }
            }
            view.commonRankIndex = unit.getIndex();
            view.commnRankScore = (long) 100;
            r1.userInfo.ranks.add(view);
            r2.userInfo.ranks.add(view);
        }
        r1.userInfo.info = r1.userInfo.ranks.get(0);
        r2.userInfo.info = r2.userInfo.ranks.get(0);
    }

    private void createTestAllianceRankingData(RPCDecorateChrisTreeOpenPanel.Response r1, RPCDecorateChrisTreeOpenPanel.Response r2) {
        Ranking ranking = RankingManager.instance.get(RankInfoType.AlliancePower);
        List<RankUnit> units = ranking.topN(100);
        r1.alliInfo = new ViewRankInfo();
        r2.alliInfo = new ViewRankInfo();
        for (RankUnit unit : units) {
            long id = unit.getId();
            WorldAlliance alliance = WorldAllianceManager.getInstance().getAllianceRead(id);
            if (alliance == null) {
                continue;
            }
            {
                AllianceInfo allianceInfo = AllianceService.instance.getAllianceInfo(alliance.getId());
                if (allianceInfo == null) {
                    continue;
                }
                ViewAlliance view = ViewService.instance.createAllianceSimpleView(alliance);
                view.commnRankScore = 100L;
                view.commonRankIndex = unit.getIndex();
                r1.alliInfo.ranks.add(view);
            }

            {
                ViewAlliance view = ViewService.instance.createAllianceSimplestViewWithoutDB(alliance);
                if (alliance.getChiefId() != 0) {
                    WorldUser chief = WorldUserManager.getInstance().getUserRead(alliance.getChiefId());
                    if (chief != null) {
                        view.chiefInfo = new ViewUserSimple();
                        view.chiefInfo.name = chief.getName();
                    }
                }
                view.commnRankScore = 100L;
                view.commonRankIndex = unit.getIndex();
                r2.alliInfo.ranks.add(view);
            }
        }
        r1.alliInfo.info = r1.alliInfo.ranks.get(0);
        r2.alliInfo.info = r2.alliInfo.ranks.get(0);
    }

	private boolean hasArtifactBossActivity() {
        boolean valid = true;
        ArtifactBossActivityConf actConf = ArtifactBossActivityManager.instance.getCurrentActivity();
        if (actConf == null) {
            valid = false;
        }
        ArtifactBossAct act = null;
        if (valid) {
            long bossWeek = ArtifactBossService.instance.getCurBossWeek();
            act = ArtifactBossService.instance.findArtifactBossAct(actConf.getId(), bossWeek);
            valid = (act != null) && act.isValid() && (act.getTodayGid() > 0);
        }
        return valid;
    }

    private void testViewRegionArtifactBossProb(RequestContext context, Request request, Response response) {
        if (!hasArtifactBossActivity()) {
            response.result = "当前没有活跃的神器boss活动!";
            return;
        }
        response.resultList = WorldMapRegionManager.instance.testViewRegionArtifactBossProbInfo();
    }

    private void testAddArtifactBossKilll(RequestContext context, Request request, Response response) {
        if (!hasArtifactBossActivity()) {
            response.result = "当前没有活跃的神器boss活动!";
            return;
        }

        int zoneId = Integer.parseInt(request.v1);
        WorldMapRegion region = WorldMapRegionManager.instance.getRegion(zoneId);
        if (region == null) {
            response.result = "找不到region " + zoneId + "!";
            return;
        }
        int level = ConfUtil.getDataLevel(Integer.parseInt(request.v3));
        int count = request.v4.intValue();
        region.addArtifactBossKill(level, count);
        response.result = "增加击杀数成功";
        response.resultList = region.testViewRegionArtifactBossProbInfo();
    }

    private void testSetArtifactBossRefreshTime(RequestContext context, Request request, Response response) {
        if (!hasArtifactBossActivity()) {
            response.result = "当前没有活跃的神器boss活动!";
            return;
        }
        int zoneId = Integer.parseInt(request.v1);
        WorldMapRegion region = WorldMapRegionManager.instance.getRegion(zoneId);
        if (region == null) {
            response.result = "找不到region " + zoneId + "!";
            return;
        }
        long t = System.currentTimeMillis() - Integer.parseInt(request.v3) * Time.Minute;
        region.testSetArtifactBossRefreshTime(t);
        response.resultList = region.testViewRegionArtifactBossProbInfo();
    }

    private String testRestAllianceSkillDonateCount(String v1) {
        UserInfo user = parseUserInfo(v1);
        if (user == null) {
            return "没有找到用户消息";
        }
        UserPrayerDonateLog log = UserPrayerDonateLogService.instance.findByUserId(user.getId());
        if (log == null || log.getDayCount() == 0) {
            return "没有捐赠历史记录，不需要重置";
        } else {
            log.setDayCount(0);
            UserPrayerDonateLogService.instance.update(log);
            return "重置捐赠次数成功";
        }
    }

    private AllianceInfo findAlliance(String keyword) {
        if (StringUtils.isEmpty(keyword)) {
            return null;
        }

        String sql = "select id from alliance where short_name = '" + keyword + "'";
        List<Long> idList = AllianceService.instance.searchAllianceIdList(sql);
        return idList.size() > 0 ? AllianceService.instance.getAllianceInfo(idList.get(0)) : null;
    }

    private void testRecallAllianceTroop(RequestContext context, Request request, Response response) throws Exception {
        AllianceInfo alliance = findAlliance(request.v1);
        if (alliance == null) {
            response.result = "无法找到联盟!";
            return;
        }

        response.resultList = Lists.newArrayList();
        int count = 0;
        for (long userId : AllianceService.instance.getAllianceMemberIdList(alliance.getId())) {
            UserInfo user = AccountService.instance.getUserInfo(userId);
            List<TroopInfo> troops = TroopService.instance.getTroopInfoList(userId);
            for (TroopInfo t : troops) {
                if (t.getToNodeId() == user.getCityNodeId() && t.getStatus() != TroopStatus.battle) {
                    TroopService.instance.speedUpTroop(t, 1, t.getMarchTime() - t.getTimeLeft() + 1);
                    response.resultList.add("用户 " + user.getName() + " 召回了一只部队");
                    count++;
                }
            }
        }
        response.resultList.add("一共召回了 " + count + " 只部队!");
    }

    private void testMarchStressTest(RequestContext context, Request request, Response response) throws Exception {
        AllianceInfo alliance = findAlliance(request.v1);
        if (alliance == null) {
            response.result = "无法找到联盟!";
            return;
        }
        int x, y;
        switch (request.v4.intValue()) {
            case 1:
                x = 659;
                y = 539;
                break;
            case 2:
                x = 539;
                y = 599;
                break;
            case 3:
                x = 659;
                y = 659;
                break;
            default:
                x = request.v5.intValue();
                y = request.v6.intValue();
                break;
        }
        MapNode targetNode = MapNodeManager.getInstance().getMapNodeRead(MapNode.toId(x, y));
        if (targetNode.isEmpty() || targetNode.isBlock()) {
            response.result = "目标 (" + x + "," + y + ") 节点为空或者为障碍物，不符合条件!";
            return;
        }
        if (!targetNode.isAllianceNode() && !targetNode.isViceCityNode() && !targetNode.isKingdomNode() && !targetNode.isKingdomTower()
                && !targetNode.isWorldBoss() && !targetNode.isCity()) {
            response.result = "目标 (" + x + "," + y + ") 节点不符合条件!";
            return;
        }
        if (targetNode.hasProtect()) {
            response.result = "目标 (" + x + "," + y + ") 节点开启了保护!";
            return;
        }

        int marchTime = Integer.parseInt(request.v3);
        if (marchTime < 30) {
            response.result = "行军时间最短是30秒!";
            return;
        }
        response.resultList = Lists.newArrayList();

        int count = 0;
        marchTime *= Time.Second;
        for (long userId : AllianceService.instance.getAllianceMemberIdList(alliance.getId())) {
            UserInfo user = AccountService.instance.getUserInfo(userId);
            TroopInfo troop = testSendArmy(userId, targetNode, marchTime);
            if (troop != null) {
                response.resultList.add("用户 " + user.getName() + " 成功派出了一只部队");
                count++;
            } else {
                response.resultList.add("用户 " + user.getName() + " 没有派出部队");
            }
        }
        response.resultList.add("一共派出了 " + count + " 只部队!");
    }

    private void parseAllianceUserMarchTroop(String v, List<UserInfo> users, List<Integer> marchTime) {
        String[] parts = StringUtils.split(v, ",");
        if (parts == null || parts.length % 2 != 0 || parts.length < 2) {
            throw new RuntimeException("格式解析错误！错误输入:" + v);
        }
        long allianceId = 0;
        for (int i = 0; i < parts.length; i += 2) {
            String nameOrId = parts[i];
            UserInfo user = this.parseUserInfo(nameOrId);
            if (user == null) {
                throw new RuntimeException("没有找到用户名或者user id:" + nameOrId);
            }
            if (user.getAllianceId() == 0) {
                throw new RuntimeException("玩家 " + user.getName() + " 没有联盟!");
            } else if (allianceId == 0) {
                allianceId = user.getAllianceId();
            } else if (allianceId != user.getAllianceId()) {
                throw new RuntimeException("发现玩家来自两个联盟!分别是" + allianceId + "和" + user.getAllianceId());
            }
            int t = Integer.parseInt(parts[i + 1]);
            if (t < 10 || t > 900) {
                throw new RuntimeException("行军时间必须要在10和900之间！");
            }
            users.add(user);
            marchTime.add(t * 1000);
        }
    }

    private boolean containUser(List<UserInfo> users, long targetUser) {
        for (UserInfo user : users) {
            if (user.getId() == targetUser) {
                return true;
            }
        }
        return false;
    }
    private void testMarchFightStressTest(RequestContext context, Request request, Response response) throws Exception {
        List<UserInfo> users1 = new ArrayList<>();
        List<Integer> marchTime1 = new ArrayList<>();
        try {
            parseAllianceUserMarchTroop(request.v1, users1, marchTime1);
        } catch (Exception e) {
            response.result = "联盟1数据解析错误,详细信息如下：" + e;
            return;
        }
        long allianceId1 = users1.get(0).getAllianceId();

        List<UserInfo> users2 = new ArrayList<>();
        List<Integer> marchTime2 = new ArrayList<>();
        try {
            parseAllianceUserMarchTroop(request.v3, users2, marchTime2);
        } catch (Exception e) {
            response.result = "联盟2数据解析错误,详细信息如下：" + e;
            return;
        }
        long allianceId2 = users2.get(0).getAllianceId();

        int x = request.v5.intValue();
        int y = request.v6.intValue();
        MapNode mapNode = MapNodeManager.getInstance().getMapNodeRead(MapNode.toId(x, y));
        if (mapNode.isCity()) {
            long targetUserId = mapNode.getUserId();
            UserInfo targetUser = AccountService.instance.getUserInfo(targetUserId);
            if (targetUser.getAllianceId() != allianceId1 && targetUser.getAllianceId() != allianceId2) {
                response.result = "目标是玩家城市,不属于行军的任何联盟!";
                return;
            }
            if (containUser(users1, targetUserId)) {
                response.result = "联盟1行军列表里面包含目标用户城市的玩家信息，无法向自己城市行军！用户id:" + targetUserId;
                return;
            } else if (containUser(users2, targetUserId)) {
                response.result = "联盟2行军列表里面包含目标用户城市的玩家信息，无法向自己城市行军！用户id:" + targetUserId;
                return;
            }
        } else if (mapNode.isAllianceNode()) {
            long targetAllianceId = ((AllianceMapNode) mapNode).getAllianceId();
            if (targetAllianceId != allianceId1 && targetAllianceId != allianceId2) {
                response.result = "目标是联盟建筑,不属于行军的任何联盟!";
                return;
            }
        } else {
            response.result = "目标点必须要是 相关联盟玩家城堡或者是相关联盟联盟建筑!";
            return;
        }

        testSendArmyList(users1, marchTime1, mapNode);
        testSendArmyList(users2, marchTime2, mapNode);
        response.result = "创建测试行军队列成功！";
    }

    private void testSendArmyList(List<UserInfo> users, List<Integer> marchTimes, MapNode node) {
        for (int i = 0; i < users.size(); i++) {
            UserInfo user = users.get(i);
            int t = marchTimes.get(i);
            testSendArmy(user.getId(), node, t);
        }
    }

    private TroopInfo testSendArmy(final long userId, MapNode targetNode, final int targetMarchTime) {
        Army army = ArmyService.instance.getUserArmy(userId);
        if (army.getSoldierMap().size() == 0) {
            return null;
        }
        List<Entry<Integer, Integer>> soldiers = new ArrayList<Map.Entry<Integer, Integer>>(army.getSoldierMap().entrySet());
        Collections.sort(soldiers, new Comparator<Entry<Integer, Integer>>() {
            @Override
            public int compare(Entry<Integer, Integer> o1, Entry<Integer, Integer> o2) {
                WarriorConf conf1 = WarriorConfManager.getInstance().getWarriorConf(o1.getKey());
                WarriorConf conf2 = WarriorConfManager.getInstance().getWarriorConf(o2.getKey());
                if (conf1.getLevel() > conf2.getLevel()) {
                    return -1;
                } else if (conf1.getLevel() < conf2.getLevel()) {
                    return 1;
                }
                return conf1.getGid() - conf2.getGid();
            }
        });

        UserInfo user = AccountService.instance.getUserInfo(userId);

        int normalSoldierLimit = TroopService.instance.getTroopSoliderCountLimit(user);
        int zombieSoldierLimit = CityService.instance.getUserEffectValue(user, TechEffectType.ZombieSoliderMarchMax);
        Map<Integer, Integer> troopSoldierMap = Maps.newHashMap();
        for (Entry<Integer, Integer> entry : soldiers) {
            int gid = entry.getKey();
            if (GlobalType.isZombieSolider(gid)) {
                int pop = WarriorConfManager.getInstance().getWarriorPopulation(gid);
                int zombieCount = Math.min(entry.getValue(), zombieSoldierLimit / pop);
                if (zombieCount > 0) {
                    troopSoldierMap.put(gid, zombieCount);
                    zombieSoldierLimit -= zombieCount * pop;
                }

            } else {
                int pop = WarriorConfManager.getInstance().getWarriorPopulation(gid);
                int soldierCount = Math.min(entry.getValue(), normalSoldierLimit / pop);
                if (soldierCount > 0) {
                    troopSoldierMap.put(gid, soldierCount);
                    normalSoldierLimit -= soldierCount * pop;
                }
            }
            if (normalSoldierLimit == 0 || zombieSoldierLimit == 0) {
                break;
            }
        }
        List<Titan> titans = TitanService.instance.getTitans(user.getId());
        int cityLevel = CityService.instance.getCityLevel(user.getId());
        int titanCount = 0;
        List<Integer> titanMarchLimit = GlobalConf.instance.getTitanMarchingNum();
        for (Titan titan : titans) {
            if (titan.getStatus() == TitanStatus.active && titan.isIdle()) {
                troopSoldierMap.put(titan.getGid(), 1);
                titanCount++;
                if (titanMarchLimit.size() < titanCount + 1) {
                    break;
                }
                if (cityLevel + 1 < titanMarchLimit.get(titanCount)) {
                    break;
                }
            }
        }
        Long fighteId = null;
        List<Fighter> fighters = FighterService.instance.getActiveFighters(user.getId());
        for (Fighter fighter : fighters) {
            if (fighter.isIdle()) {
                troopSoldierMap.put(fighter.getGid(), 1);
                fighteId = fighter.getId();
                break;
            }
        }

        MarchType marchType = getMarchType(user, targetNode);

        TroopInfo troopInfo = TroopService.instance.startMarch(user, troopSoldierMap, fighteId, targetNode.getId(), marchType, null);
        final long troopId = troopInfo.getId();
        ScheduleEventManager.instance.submit(new ScheduleEvent(1) {

            @Override
            public void exec() {
                TroopInfo t = TroopService.instance.getTroopInfo(userId, troopId);
                if (t != null) {
                    TroopService.instance.speedUpTroop(t, targetMarchTime, targetMarchTime);
                }

            }
        });
        return troopInfo;
    }

    private MarchType getMarchType(UserInfo user, MapNode targetNode) {
        long allianceId = user.getAllianceId();
        long targetAllianceId = 0;
        if (targetNode.isAllianceNode()) {
            targetAllianceId = ((AllianceMapNode) targetNode).getAllianceId();
        } else if (targetNode.isCity()) {
            long targetUserId = targetNode.getUserId();
            targetAllianceId = AccountService.instance.getUserInfo(targetUserId).getAllianceId();
        }
        return (allianceId != targetAllianceId || allianceId == 0) ? MarchType.attack : MarchType.reinforce;
    }

    private void testPayment(RequestContext context, Request request, Response response) throws Exception {
        UserInfo user = context.getUser();
        if (user == null) {
            response.result = "没有找到用户信息";
            return;
        }

        if (StringUtils.isEmpty(request.v3)) {
            response.result = "支付gid不能为空!";
            return;
        }

        int gid = Integer.parseInt(request.v3);
        if (gid == 0) {
            response.result = "支付gid不能为0!";
            return;
        }

        String confKey = PaymentService.instance.getUserPaymentConfKey(user.getId(), gid);
        try {
            PaymentConfManager.instance.getPaymentType(confKey);
        } catch (Exception e) {
            response.result = "用户的Login channel " + user.getLoginChannel() + " 和支付gid " + gid + " 不匹配,没有找到对应的支付项";
            return;
        }

        PaymentHandler handler = new PaymentHandler();
        GMToolHandler gmtoolHandler = new GMToolHandler();
        RPCCreatePaymentOrder.Request createPaymentRequest = new RPCCreatePaymentOrder.Request();
        createPaymentRequest.gid = gid;

        String gameOrderId = null;
        try {
            RPCCreatePaymentOrder.Response createPaymentResponse = handler.createPaymentOrder(context, createPaymentRequest);
            gameOrderId = createPaymentResponse.gameOrderId;
        } catch (Exception e) {
            response.result = "用户创建支付订单的时候失败，可能类似月卡、周卡或者battlepass的前置条件不足，麻烦联系技术检查日志!";
            LoggerService.error("create payment order by api error.uid={},name={}, time:{}", user.getId(), user.getName(), LocalDateTime.now(), e);
            return;
        }

        String source = "test";
        RPCGMAddPayment.Request addPaymentRequest = new RPCGMAddPayment.Request();
        addPaymentRequest.gameOrderId = gameOrderId;
        addPaymentRequest.currencyAmount = new Float(0f);
        addPaymentRequest.gid = gid;
        addPaymentRequest.serverId = ConstantConfig.server_id;
        addPaymentRequest.sign = gmtoolHandler.getPayResultSign(addPaymentRequest.currencyAmount, source, null, gameOrderId);
        addPaymentRequest.userId = user.getId();
        addPaymentRequest.source = source;
        RPCGMAddPayment.Response addPaymentResponse = gmtoolHandler.addPaymentMojo(context, addPaymentRequest);

        if (addPaymentResponse.status == 1) {
            response.result = "模拟支付成功";
        } else {
            response.result = "模拟支付失败";
            response.resultList = Lists.newArrayList();
            response.resultList.add("失败原因:" + addPaymentResponse.message);
        }
    }

    private void testHighEnergeOre(RequestContext context, Request request, Response response) throws Exception {
        UserInfo user = context.getUser();
        if (user == null) {
            response.result = "没有找到用户信息";
            return;
        }
        if (StringUtils.isEmpty(request.v1) && StringUtils.isEmpty(request.v2)) {
            response.result = "开启等级和已经采集时间不能都为空";
            return;
        }

        UserHighEnergeOre userHighEnergeOre = FarmService.instance.getAndRefreshUserHighEnergeOre(user.getId());
        if (!StringUtils.isEmpty(request.v1)) {
            int level = Integer.parseInt(request.v1);
            level -= 1;
            userHighEnergeOre.setOpenLevel(level);
        }

        if (!StringUtils.isEmpty(request.v3)) {
            int farmTime = Integer.parseInt(request.v3);
            userHighEnergeOre.setFarmTime(farmTime);
        }
        FarmService.instance.update(userHighEnergeOre);
        response.result = "操作成功,注意这个api最好在没有部队采矿的时候使用，否则会带来数据混乱";
    }

    private void testHospitalHelpCount(RequestContext context, Request request, Response response) throws Exception {
        UserInfo user = context.getUser();
        if (user == null) {
            response.result = "没有找到用户信息";
            return;
        }
        UserSwitch sw = UserSwitchService.instance.findByUserId(user.getId());
        sw.setAcceptHelpCount(Integer.parseInt(request.v1));
        UserSwitchService.instance.update(sw);
        CommonResponse.getUpdate(user.getId()).hospitalAcceptHelpCount = sw.getAcceptHelpCount();
        response.result = "用户医院当天剩余帮助次数被调整为" + sw.getAcceptHelpCount();
    }

    private void testSetWorldBossStart(RequestContext context, Request request, Response response) {
        int t = Integer.parseInt(request.v1);
        if (t <= 0) {
            response.result = "设置分钟数最小为1!";
            return;
        }

        ActivityState state = WorldBossActivityManager.instance.getCurrentState();
        if (state == null) {
            response.result = "没有找到活跃的世界boss信息!";
        } else {
            WorldBossActivityConf conf = WorldBossActivityManager.instance.getCurrentActivity();
            response.resultList.add("活动id:" + conf.getId());
            if (WorldBossActivityManager.instance.isActive()) {
                response.resultList.add("活动正在进行,无法设置开始时间");
            } else {
                state.setStartTime(Time.nowInt() + t * 60);
                ActivityService.instance.update(state);
                response.resultList.add("活动将在 " + t + " 分钟以后开始，由于定时任务延迟，请耐心等待1-2分钟!");
            }
        }
    }

    private void testSetWorldBossNewStart(RequestContext context, Request request, Response response) {
        int t = Integer.parseInt(request.v1);
        if (t <= 0) {
            response.result = "设置分钟数最小为1!";
            return;
        }

        ActivityState state = WorldBossNewActivityManager.instance.getCurrentState();
        if (state == null) {
            response.result = "没有找到活跃的世界boss信息!";
        } else {
            WorldBossActivityConf conf = WorldBossNewActivityManager.instance.getCurrentActivity();
            response.resultList.add("活动id:" + conf.getId());
            if (WorldBossNewActivityManager.instance.isActive()) {
                response.resultList.add("活动正在进行,无法设置开始时间");
            } else {
                state.setStartTime(Time.nowInt() + t * 60);
                ActivityService.instance.update(state);
                response.resultList.add("活动将在 " + t + " 分钟以后开始，由于定时任务延迟，请耐心等待1-2分钟!");
            }
        }
    }

    private void testSetWorldBossLevel(RequestContext context, Request request, Response response) {

        int level = ConfUtil.getDataLevel(Integer.parseInt(request.v1));
        if (level < 0 || level >= ConfigManager.getInstance().getWorldBossLevelConfs().size()) {
            response.result = "boss 等级错误!";
            return;
        }

        ActivityState state = WorldBossActivityManager.instance.getCurrentState();
        if (state == null) {
            response.result = "没有找到活跃的世界boss信息!";
        } else {
            state.setValue2(level);
            ActivityService.instance.update(state);
            if (WorldBossActivityManager.instance.isActive()) {
                Integer nodeId = (Integer) state.getExtendData("boss_pos");
                if (nodeId != null && nodeId.intValue() != -1) {
                    MapNode node = MapNodeManager.getInstance().getMapNodeWrite(nodeId.longValue());
                    if (node.isWorldBoss()) {
                        WorldBossNode bossNode = (WorldBossNode) node;
                        bossNode.setLevel(level);
                        bossNode.update();
                    }
                }
            }
            response.resultList.add("成功设置boss的等级为" + (level + 1) + " 当前活动信息如下");
            testQueryWorldBoss(context, response);
        }
    }

    private void testSetWorldBossTicker(RequestContext context, Request request, Response response) {
        int t = Integer.parseInt(request.v1);
        if (t <= 0) {
            response.result = "设置分钟数最小为1!";
            return;
        }
        ActivityState state = WorldBossActivityManager.instance.getCurrentState();
        if (state == null) {
            response.result = "没有找到活跃的世界boss信息!";
        } else {
            WorldBossActivityConf conf = WorldBossActivityManager.instance.getCurrentActivity();
            response.resultList.add("活动id:" + conf.getId());
            if (!WorldBossActivityManager.instance.isActive()) {
                response.resultList.add("没有正在进行的活动,无法设置结束时间");
            } else {
                WorldBossActivityManager.instance.setNextTickerTime(System.currentTimeMillis() + t * 60 * 1000L);
                response.resultList.add("活动将在 " + t + " 分钟以后发送跑马灯，由于定时任务延迟，请耐心等待1-2分钟!");
            }
        }
    }

    private void testSetWorldBossNewTicker(RequestContext context, Request request, Response response) {
        int t = Integer.parseInt(request.v1);
        if (t <= 0) {
            response.result = "设置分钟数最小为1!";
            return;
        }
        ActivityState state = WorldBossNewActivityManager.instance.getCurrentState();
        if (state == null) {
            response.result = "没有找到活跃的世界boss信息!";
        } else {
            WorldBossActivityConf conf = WorldBossNewActivityManager.instance.getCurrentActivity();
            response.resultList.add("活动id:" + conf.getId());
            if (!WorldBossNewActivityManager.instance.isActive()) {
                response.resultList.add("没有正在进行的活动,无法设置结束时间");
            } else {
                WorldBossNewActivityManager.instance.setNextTickerTime(System.currentTimeMillis() + t * 60 * 1000L);
                response.resultList.add("活动将在 " + t + " 分钟以后发送跑马灯，由于定时任务延迟，请耐心等待1-2分钟!");
            }
        }
    }

    private void testResetWorldBossAttackCount(RequestContext context, Request request, Response response) {
        UserInfo user = context.getUser();
        if (user == null) {
            response.result = "没有找到用户信息!";
            return;
        }
        UserWorldBossActivity userData = ActivityService.instance.refreshUserWorldBossActivity(user.getId());

        if (userData == null) {
            response.result = "当前没有正在进行的世界boss活动!";
            return;
        } else {
            userData.setTodayTimes(0);
            ActivityService.instance.update(userData);
            response.result = "已经重置玩家的攻击次数为0";
        }
    }

    private void testResetWorldBossNewAttackCount(RequestContext context, Request request, Response response) {
        UserInfo user = context.getUser();
        if (user == null) {
            response.result = "没有找到用户信息!";
            return;
        }
        UserWorldBossActivity userData = ActivityService.instance.refreshUserWorldBossNewActivity(user.getId());

        if (userData == null) {
            response.result = "当前没有正在进行的世界boss活动!";
            return;
        } else {
            userData.setTodayTimes(0);
            ActivityService.instance.update(userData);
            response.result = "已经重置玩家的攻击次数为0";
        }
    }

    private void testSendWorldBossRankReward(RequestContext context, Request request, Response response) {
        int userCount = Integer.parseInt(request.v1);
        if (userCount <= 0) {
            response.result = "用户数必须要大于0";
            return;
        }
        List<Long> userIdList = GameStorageManager.getInstance().getDbTool().getJdbcTemplate()
                .queryForList("select id from user_info where level > 4 order by level desc limit " + userCount, Long.class);
        Ranking ranking = new Ranking(RankInfoType.WorldBossDamageRank);
        for (int index = 0; index < userIdList.size(); index++) {
            ranking.recordRanking(userIdList.get(index), 100000 + userIdList.size() - index);
        }
        WorldBossActivityManager.instance.sendRankReward(999, 999, ranking);
        response.resultList.add("一共下发了" + ranking.size() + " 封奖励邮件!");
        for (int index = 0; index < userIdList.size(); index++) {
            long userId = userIdList.get(index);
            UserInfo user = AccountService.instance.getUserInfo(userId);
            response.resultList.add("第" + (index + 1) + "名 用户id:" + userId + "  用户名:" + user.getName());
        }
    }

    private void testSendWorldBossNewRankReward(RequestContext context, Request request, Response response) {
        int userCount = Integer.parseInt(request.v1);
        if (userCount <= 0) {
            response.result = "用户数必须要大于0";
            return;
        }
        List<Long> userIdList = GameStorageManager.getInstance().getDbTool().getJdbcTemplate()
                .queryForList("select id from user_info where level > 4 order by level desc limit " + userCount, Long.class);
        Ranking ranking = new Ranking(RankInfoType.WorldBossDamageRank);
        for (int index = 0; index < userIdList.size(); index++) {
            ranking.recordRanking(userIdList.get(index), 100000 + userIdList.size() - index);
        }
        WorldBossNewActivityManager.instance.sendRankReward(999, 999, ranking);
        response.resultList.add("一共下发了" + ranking.size() + " 封奖励邮件!");
        for (int index = 0; index < userIdList.size(); index++) {
            long userId = userIdList.get(index);
            UserInfo user = AccountService.instance.getUserInfo(userId);
            response.resultList.add("第" + (index + 1) + "名 用户id:" + userId + "  用户名:" + user.getName());
        }
    }

    private void testSetWorldBossEnd(RequestContext context, Request request, Response response) {
        int t = Integer.parseInt(request.v1);
        if (t <= 0) {
            response.result = "设置分钟数最小为1!";
            return;
        }
        ActivityState state = WorldBossActivityManager.instance.getCurrentState();
        if (state == null) {
            response.result = "没有找到活跃的世界boss信息!";
        } else {
            WorldBossActivityConf conf = WorldBossActivityManager.instance.getCurrentActivity();
            response.resultList.add("活动id:" + conf.getId());
            if (!WorldBossActivityManager.instance.isActive()) {
                response.resultList.add("没有正在进行的活动,无法设置结束时间");
            } else {
                state.setStartTime(Time.nowInt() - conf.getLastHour() * 3600 + t * 60);
                ActivityService.instance.update(state);
                response.resultList.add("活动将在 " + t + " 分钟以后结束，由于定时任务延迟，请耐心等待1-2分钟!");
            }
        }
    }

    private void testSetWorldBossNewEnd(RequestContext context, Request request, Response response) {
        int t = Integer.parseInt(request.v1);
        if (t <= 0) {
            response.result = "设置分钟数最小为1!";
            return;
        }
        ActivityState state = WorldBossNewActivityManager.instance.getCurrentState();
        if (state == null) {
            response.result = "没有找到活跃的世界boss信息!";
        } else {
            WorldBossActivityConf conf = WorldBossNewActivityManager.instance.getCurrentActivity();
            response.resultList.add("活动id:" + conf.getId());
            if (!WorldBossNewActivityManager.instance.isActive()) {
                response.resultList.add("没有正在进行的活动,无法设置结束时间");
            } else {
                state.setStartTime(Time.nowInt() - conf.getLastHour() * 3600 + t * 60);
                ActivityService.instance.update(state);
                response.resultList.add("活动将在 " + t + " 分钟以后结束，由于定时任务延迟，请耐心等待1-2分钟!");
            }
        }
    }

    private void testSetWorldBossPast(RequestContext context, Request request, Response response) {
        int t = Integer.parseInt(request.v1);
        if (t <= 0) {
            response.result = "设置分钟数最小为1!";
            return;
        }
        ActivityState state = WorldBossActivityManager.instance.getCurrentState();
        if (state == null) {
            response.result = "没有找到活跃的世界boss信息!";
        } else {
            WorldBossActivityConf conf = WorldBossActivityManager.instance.getCurrentActivity();
            response.resultList.add("活动id:" + conf.getId());
            if (!WorldBossActivityManager.instance.isActive()) {
                response.resultList.add("没有正在进行的活动,无法设置已经进行的时间");
            } else {
                if (t * 60 > conf.getLastHour() * 3600) {
                    response.result = "设置分钟数不能超过活动持续时间!";
                    return;
                }

                state.setStartTime(Time.nowInt() - t * 60);
                ActivityService.instance.update(state);
                response.resultList.add("活动已经进行了 " + t + " 分钟!");
            }
        }
    }

    private void testSetWorldBossNewPast(RequestContext context, Request request, Response response) {
        int t = Integer.parseInt(request.v1);
        if (t <= 0) {
            response.result = "设置分钟数最小为1!";
            return;
        }
        ActivityState state = WorldBossNewActivityManager.instance.getCurrentState();
        if (state == null) {
            response.result = "没有找到活跃的世界boss信息!";
        } else {
            WorldBossActivityConf conf = WorldBossNewActivityManager.instance.getCurrentActivity();
            response.resultList.add("活动id:" + conf.getId());
            if (!WorldBossNewActivityManager.instance.isActive()) {
                response.resultList.add("没有正在进行的活动,无法设置已经进行的时间");
            } else {
                if (t * 60 > conf.getLastHour() * 3600) {
                    response.result = "设置分钟数不能超过活动持续时间!";
                    return;
                }

                state.setStartTime(Time.nowInt() - t * 60);
                ActivityService.instance.update(state);
                response.resultList.add("活动已经进行了 " + t + " 分钟!");
            }
        }
    }

    private void testQueryWorldBoss(RequestContext context, Response response) {
        ActivityState state = WorldBossActivityManager.instance.getCurrentState();
        if (state == null) {
            response.result = "没有找到活跃的世界boss信息!";
        } else {
            WorldBossActivityConf conf = WorldBossActivityManager.instance.getCurrentActivity();
            response.resultList.add("活动id:" + conf.getId());
            if (WorldBossActivityManager.instance.isActive()) {
                response.resultList.add("世界boss活动正在进行!");
                response.resultList.add("正在进行的活动是第 " + state.getValue1() + "轮!");
                response.resultList.add("世界boss的等级 " + (state.getValue2() + 1));
                response.resultList.add("开始时间: " + new Date(state.getStartTime() * 1000L));
                response.resultList.add("结束时间: " + new Date((state.getStartTime() + conf.getLastHour() * 3600) * 1000L));
                long nextTickerTime = WorldBossActivityManager.instance.getNextTickerTime();
                if (nextTickerTime > 0) {
                    response.resultList.add("下一次跑马灯的时间 " + new Date(nextTickerTime) + " 注意，可能有1-2分钟延迟!");
                } else {
                    response.resultList.add("下一次跑马灯时间还没有初始化!");
                }
                int nodeId = (Integer) state.getExtendData("boss_pos");
                response.resultList.add("活动怪的位置:(" + MapNode.idToX(nodeId) + "," + MapNode.idToY(nodeId) + ")");
                if (WorldBossActivityManager.instance.getLastTopOneChangeTime() == 0) {
                    response.resultList.add("没有发送过排名变化跑马灯!");
                } else {
                    response.resultList.add("上一次发送排名变化的时间是:" + new Date(WorldBossActivityManager.instance.getLastTopOneChangeTime()));
                }
                int pastSecond = Time.nowInt() - state.getStartTime();
                response.resultList.add("活动已经开始了 " + pastSecond + "秒!");
            } else {
                response.resultList.add("世界boss活动还没有开始!");
                response.resultList.add("将要进行的活动是第 " + state.getValue1() + "轮!");
                response.resultList.add("世界boss的等级 " + (state.getValue2() + 1));
                response.resultList.add("开始时间: " + new Date(state.getStartTime() * 1000L));
                response.resultList.add("结束时间: " + new Date((state.getStartTime() + conf.getLastHour() * 3600) * 1000L));
            }
        }

    }

    private void testQueryWorldBossNew(RequestContext context, Response response) {
        ActivityState state = WorldBossNewActivityManager.instance.getCurrentState();
        if (state == null) {
            response.result = "没有找到活跃的世界boss信息!";
        } else {
            WorldBossActivityConf conf = WorldBossNewActivityManager.instance.getCurrentActivity();
            response.resultList.add("活动id:" + conf.getId());
            if (WorldBossNewActivityManager.instance.isActive()) {
                response.resultList.add("世界boss活动正在进行!");
                response.resultList.add("正在进行的活动是第 " + state.getValue1() + "轮!");
                response.resultList.add("世界boss的等级 " + (state.getValue2() + 1));
                response.resultList.add("开始时间: " + new Date(state.getStartTime() * 1000L));
                response.resultList.add("结束时间: " + new Date((state.getStartTime() + conf.getLastHour() * 3600) * 1000L));
                long nextTickerTime = WorldBossNewActivityManager.instance.getNextTickerTime();
                if (nextTickerTime > 0) {
                    response.resultList.add("下一次跑马灯的时间 " + new Date(nextTickerTime) + " 注意，可能有1-2分钟延迟!");
                } else {
                    response.resultList.add("下一次跑马灯时间还没有初始化!");
                }
                int nodeId = (Integer) state.getExtendData("boss_pos");
                response.resultList.add("活动怪的位置:(" + MapNode.idToX(nodeId) + "," + MapNode.idToY(nodeId) + ")");
                if (WorldBossNewActivityManager.instance.getLastTopOneChangeTime() == 0) {
                    response.resultList.add("没有发送过排名变化跑马灯!");
                } else {
                    response.resultList.add("上一次发送排名变化的时间是:" + new Date(WorldBossNewActivityManager.instance.getLastTopOneChangeTime()));
                }
                int pastSecond = Time.nowInt() - state.getStartTime();
                response.resultList.add("活动已经开始了 " + pastSecond + "秒!");
            } else {
                response.resultList.add("世界boss活动还没有开始!");
                response.resultList.add("将要进行的活动是第 " + state.getValue1() + "轮!");
                response.resultList.add("世界boss的等级 " + (state.getValue2() + 1));
                response.resultList.add("开始时间: " + new Date(state.getStartTime() * 1000L));
                response.resultList.add("结束时间: " + new Date((state.getStartTime() + conf.getLastHour() * 3600) * 1000L));
            }
        }

    }

    private void testQueryArtifactBoss(RequestContext context, Response response) {
        ArtifactBossActivityConf conf = ArtifactBossActivityManager.instance.getCurrentActivity();
        if (conf == null) {
            response.result = "没有找到活跃的变异恐龙活动信息!";
            return;
        }

        long openTime = ActivityConfManager.instance.getServerLoopOpenTime() * Time.Second;
        if (openTime == 0 || openTime + Time.Day * conf.getShowDays() > Time.nowLong()) {
            response.result = "变异恐龙活动还没有达到服务器保护期!";
            return;
        }

        long curBossWeek = ArtifactBossService.instance.getCurBossWeek();
        ArtifactBossAct curAct = ArtifactBossService.instance.findArtifactBossAct(conf.getId(), curBossWeek);
        if (curAct == null) {
            response.result = "我也不知道什么问题，反正没找到合适信息!";
            return;
        }
        response.resultList.add("活动id" + conf.getId());
        long currentTime = System.currentTimeMillis();
        if (currentTime < curAct.getStartTime()) {
            response.resultList.add("活动还没有开始!");
            response.resultList.add("活动开始时间 " + new Date(curAct.getStartTime()));
            response.resultList.add("活动结束时间 " + new Date(curAct.getEndTime()));
        } else if (curAct.isValid()) {
            response.resultList.add("活动正在进行!");
            response.resultList.add("活动开始时间 " + new Date(curAct.getStartTime()));
            response.resultList.add("活动结束时间 " + new Date(curAct.getEndTime()));
            response.resultList.add("难度参数" + curAct.getDiff());
        } else {
            ArtifactBossAct nextAct = ArtifactBossService.instance.findArtifactBossAct(conf.getId(), curBossWeek + Time.Week);
            response.resultList.add("活动已经结束!");
            response.resultList.add("下一次活动开始时间 " + new Date(nextAct.getStartTime()));
            response.resultList.add("下一次活动结束时间 " + new Date(nextAct.getEndTime()));

        }
    }

    private void testQueryAllianceBoss(RequestContext context, Request request, Response response) {
        UserInfo user = context.getUser();
        if (user == null || !user.hasAlliance()) {
            response.result = "用户不存在或者用户没有联盟！";
        } else {
            ViewAllianceBossGlobalState viewState = AllianceBossWarManager.instance.getDisplayGlobalState();
            if (viewState == null) {
                response.result = "找不到领地保卫战的配置!";
                return;
            }

            response.resultList.add("当前的global state id=" + viewState.getId());
            response.resultList.add("当前全局领地守卫战开始时间:" + new Date(viewState.getStartTime()));
            response.resultList.add("当前全局领地守卫战结束时间:" + new Date(viewState.getEndTime()));
            response.resultList.add("当前全局领地守卫战发奖时间:" + new Date(viewState.getRewardTime()));
            response.resultList.add("领地守卫战是否发送全局结束奖励邮件:" + viewState.isHasSendReward());
            response.resultList.add("领地守卫战是否发送开启提醒邮件(正常逻辑是在全局结束前1天发送提醒):" + viewState.isHasSendUnopenMail());
            AllianceBossState state = AllianceBossService.instance.getAllianceBossState(user.getAllianceId(), viewState.getId());
            if (state == null) {
                response.resultList.add("联盟本周期还没有开启领地保卫战");
            } else if (state.isClosed()) {
                response.resultList.add("联盟本周期领地保卫战已经结束");
            } else {
                response.resultList.add("联盟本周期领地保卫战正在进行!");
            }
        }
    }

    private void testResetAllianceBoss(RequestContext context, Request request, Response response) {
        UserInfo user = context.getUser();
        if (user == null || !user.hasAlliance()) {
            response.result = "用户不存在或者用户没有联盟！";
        } else {
            long globalStateId = AllianceBossWarManager.instance.getCurrentStateId();
            response.resultList.add("当前的global state id=" + globalStateId);
            AllianceBossState state = AllianceBossService.instance.getAllianceBossState(user.getAllianceId(), globalStateId);
            if (state == null) {
                response.resultList.add("联盟本周期还没有开启领地保卫战,不需要重置");
            } else if (state.isClosed()) {
                AllianceBossService.instance.getStorageManager().delete(state);
                response.resultList.add("联盟本周期领地保卫战数据已经删除");
            } else {
                response.resultList.add("领地保卫战正在进行!不支持重置功能");
            }
        }
    }

    private void testSetGlobalAllianceBossEnd(RequestContext context, Request request, Response response) {
        ViewAllianceBossGlobalState viewState = AllianceBossWarManager.instance.getDisplayGlobalState();
        if (viewState == null) {
            response.result = "找不到领地保卫战的配置!";
            return;
        }
        AllianceBossGlobalState state = AllianceBossService.instance.getAllianceBossGlobalStateById(viewState.getId());
        if (state == null) {
            response.result = "找不到领地保卫战的配置!";
            return;
        }

        if (!state.isFigthTime()) {
            response.result = "当前全局配置已经不处于战斗状态，无法设置结束时间";
            return;
        }

        int t = Integer.parseInt(request.v1);
        if (t <= 0) {
            response.result = "设置分钟数最小为1!";
            return;
        }

        long newEndTime = Time.nowLong() + t * Time.Minute;
        if (newEndTime <= state.getStartTime()) {
            response.result = "活动结束时间必须要大于活动开启设置的活动结束时间早于活动开始时间!";
            return;
        }
        long newRewardTime = newEndTime + (state.getRewardTime() - state.getEndTime());
        state.setRewardTime(newRewardTime);
        state.setEndTime(newEndTime);
        AllianceBossService.instance.updateGlobalState(state);
        AllianceBossWarManager.instance.markRefresh();

        viewState = state.toView();
        response.resultList.add("新的配置会在30秒到1分钟后生效!");
        response.resultList.add("当前的global state id=" + viewState.getId());
        response.resultList.add("当前全局领地守卫战开始时间:" + new Date(viewState.getStartTime()));
        response.resultList.add("当前全局领地守卫战结束时间:" + new Date(viewState.getEndTime()));
        response.resultList.add("当前全局领地守卫战发奖时间:" + new Date(viewState.getRewardTime()));
        response.resultList.add("领地守卫战是否发送全局结束奖励邮件:" + viewState.isHasSendReward());
        response.resultList.add("领地守卫战是否发送开启提醒邮件(正常逻辑是在全局结束前1天发送提醒):" + viewState.isHasSendUnopenMail());
        AllianceBossWarManager.instance.check();
    }

    private void testSetGlobalAllianceBossRewardTime(RequestContext context, Request request, Response response) {
        ViewAllianceBossGlobalState viewState = AllianceBossWarManager.instance.getDisplayGlobalState();
        if (viewState == null) {
            response.result = "找不到领地保卫战的配置!";
            return;
        }
        AllianceBossGlobalState state = AllianceBossService.instance.getAllianceBossGlobalStateById(viewState.getId());

        if (state == null) {
            response.result = "找不到领地保卫战的配置!";
            return;
        }

        if (state.isSendReward()) {
            response.result = "当前已经发送过全局奖励!";
            return;
        }

        if (state.isFigthTime()) {
            response.result = "还处在可以开启战斗状态，无法修改奖励时间!";
            return;
        }

        int t = Integer.parseInt(request.v1);
        if (t <= 0) {
            response.result = "设置分钟数最小为1!";
            return;
        }

        long newRewardTime = Time.nowLong() + t * Time.Minute;
        state.setRewardTime(newRewardTime);
        AllianceBossService.instance.updateGlobalState(state);
        AllianceBossWarManager.instance.markRefresh();

        viewState = state.toView();
        response.resultList.add("发完奖等待几分钟以后会自动开启下一轮全局领地守卫战!");
        response.resultList.add("当前的global state id=" + viewState.getId());
        response.resultList.add("当前全局领地守卫战开始时间:" + new Date(viewState.getStartTime()));
        response.resultList.add("当前全局领地守卫战结束时间:" + new Date(viewState.getEndTime()));
        response.resultList.add("当前全局领地守卫战发奖时间:" + new Date(viewState.getRewardTime()));
        response.resultList.add("领地守卫战是否发送全局结束奖励邮件:" + viewState.isHasSendReward());
        response.resultList.add("领地守卫战是否发送开启提醒邮件(正常逻辑是在全局结束前1天发送提醒):" + viewState.isHasSendUnopenMail());
        AllianceBossWarManager.instance.check();
    }

    private void testResetGlobalAllianceBoss(RequestContext context, Request request, Response response) {
        ViewAllianceBossGlobalState viewState = AllianceBossWarManager.instance.getDisplayGlobalState();
        if (viewState == null) {
            response.result = "找不到领地保卫战的配置!";
            return;
        }
        AllianceBossGlobalState state = AllianceBossService.instance.getAllianceBossGlobalStateById(viewState.getId());
        if (!state.isSendReward()) {
            response.result = "当前全局奖励配置必须要发送完奖励才能开启新的!";
            return;
        }

        AllianceBossWarManager.instance.createNewBossState();
        AllianceBossWarManager.instance.markRefresh();
        AllianceBossWarManager.instance.check();
        response.result = "已经生成了新的丧尸暴动全局配置";
    }

    private void testDisableGlobalAllianceBoss(RequestContext context, Request request, Response response) {
        ViewAllianceBossGlobalState viewState = AllianceBossWarManager.instance.getDisplayGlobalState();
        long globalStateId = AllianceBossWarManager.instance.getCurrentStateId();
        if (viewState == null) {
            response.result = "当前没有领地保卫战信息，不需要删除数据和做屏蔽";
            return;
        }

        GameStorageManager storageManager = AllianceBossService.instance.getStorageManager();
        String sql = "select count(*) from " + AllianceBossState.EntryTableName + " where global_state_id=? and (state=?)";
        JdbcTemplate template = storageManager.getDbTool().getJdbcTemplate();
        int count = template.queryForInt(sql, new Object[]{globalStateId, AllianceBossStateType.open.id()});
        if (count > 0) {
            response.result = "还有正在进行的领地保卫战，无法执行删除操作";
        }
        template.execute("delete from " + AllianceBossGlobalState.EntryTableName);
        template.execute("delete from " + AllianceBossState.EntryTableName);
        template.execute("delete from system_conf where name='open_alliance_boss'");
        ScheduleEventManager.instance.submit(new ScheduleEvent() {
            @Override
            public void exec() {
                AllianceBossWarManager.instance.testDisableViewState();
                AllianceBossWarManager.instance.markRefresh();
                AllianceBossWarManager.instance.check();
            }
        });
        response.result = "已经完成了数据库清理(不可恢复),玩家重新登陆以后就会看不到领地保卫战消息";
    }

    private void testEnableGlobalAllianceBoss(RequestContext context, Request request, Response response) {
        long globalStateId = AllianceBossWarManager.instance.getCurrentStateId();
        if (globalStateId != -1) {
            response.result = "当前有领地保卫战数据，不需要启用";
            return;
        }
        GameStorageManager storageManager = AllianceBossService.instance.getStorageManager();
        JdbcTemplate template = storageManager.getDbTool().getJdbcTemplate();
        template.execute("delete from system_conf where name='open_alliance_boss'");
        template.execute("INSERT INTO `system_conf` (`name`, `int_value1`) VALUES ('open_alliance_boss', '1')");
        response.result = "已经打开了领地保卫战的限制，需要注意如果开服时间不够的话领地保卫战依然不会被启用";
        ScheduleEventManager.instance.submit(new ScheduleEvent() {
            @Override
            public void exec() {
                AllianceBossWarManager.instance.testDisableViewState();
                AllianceBossWarManager.instance.markRefresh();
                AllianceBossWarManager.instance.check();
                long id = AllianceBossWarManager.instance.getCurrentStateId();
                if (id <= 0) {
                    AllianceBossWarManager.instance.createNewBossState();
                }
            }
        });

    }

    private void testChangeAllianceBossTerritorySize(RequestContext context, Request request, Response response) {
        GlobalConf.instance.testSetAllianceBossTerritoryLimit();
        response.result = "临时把领地守卫战的开启面积降到150, 只需要1到2面旗帜就可以开启活动，重启以后会恢复成xml的配置值!";
    }

    private void testSetAllianceBossWave(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v1);
        if (user == null || !user.hasAlliance()) {
            response.result = "用户不存在或者用户没有加入任何联盟!";
            return;
        }

        long globalStateId = AllianceBossWarManager.instance.getCurrentStateId();
        AllianceBossState state = AllianceBossService.instance.getAllianceBossState(user.getAllianceId(), globalStateId);
        if (state == null || state.isClosed()) {
            response.result = "没有找到正在进行的领地守卫战!";
            return;
        }

        int targetWave = ConfUtil.getDataLevel(Integer.parseInt(request.v3));
        if (AllianceBossConfManager.instance.isBeyondMaxWave(targetWave)) {
            response.result = "设置波数超过了最大值!";
            return;
        }
        List<AllianceBossNpcInfo> npcs = AllianceBossService.instance.getAllianceBossNPC(user.getAllianceId(), globalStateId);
        for (AllianceBossNpcInfo npc : npcs) {
            if (npc.getWave() > targetWave) {
                response.result = "已经有这个波数的怪物生成!";
                return;
            }
        }
        state.setWave(targetWave);
        AllianceBossService.instance.updateAllianceBossState(state);
        AllianceBossService.instance.createWaveBoss(user.getAllianceId());
        response.result = "成功设置下一波为" + (targetWave + 1);
    }

    private void testResetAllianceBossGlobalFinalWave(RequestContext context, Request request, Response response) {
        long globalStateId = AllianceBossWarManager.instance.getCurrentStateId();
        AllianceBossGlobalState state = AllianceBossService.instance.getAllianceBossGlobalStateById(globalStateId);
        if (state == null) {
            response.result = "没有找到丧尸暴动信息";
            return;
        }
        response.resultList = Lists.newArrayList();
        response.resultList.add("当前对应的期数id是 " + globalStateId + " 可以查询表alliance_boss_global_state");

        if (state.getFinalWaveAlliance() == 0) {
            response.resultList.add("没有找到完成最后一波的联盟记录!");
        } else {
            response.resultList.add("完成最后一波的联盟id是" + state.getFinalWaveAlliance() + ", 记录已经被清除!");
            state.setFinalWaveAlliance(0);
            state.setFinalWaveTime(0);
            AllianceBossService.instance.updateGlobalState(state);
        }
        response.resultList.add("下一次有联盟完成最后一波怪物以后会有跑马灯通知~~~~");
    }

    private void testQueryAllianceBossAttack(RequestContext context, Request request, Response response) {
        long globalStateId = AllianceBossWarManager.instance.getCurrentStateId();
        AllianceBossGlobalState state = AllianceBossService.instance.getAllianceBossGlobalStateById(globalStateId);
        if (state == null) {
            response.result = "没有找到丧尸暴动信息";
            return;
        }
        response.resultList = Lists.newArrayList();
        int wave = GlobalConf.instance.getAllianceBossIncreaseWave();
        if (wave < 0) {
            response.resultList.add("没有设置加成的波数!加成无效!");
            return;
        } else {
            response.resultList.add("加成开始的波数:" + (wave + 1));
        }

        response.resultList.add("具体加成科技值:" + JsonUtils.toString(AllianceBossService.instance.createNpcTechData(globalStateId, wave)));
    }

    private void testSetAllianceBossIncreaseRate(RequestContext context, Request request, Response response) {
        int newIncreaseRate = Integer.parseInt(request.v1);
        if (newIncreaseRate < 0) {
            response.result = "设置的加成值必须要大于或者等于0";
            return;
        }
        long globalStateId = AllianceBossWarManager.instance.getCurrentStateId();
        AllianceBossGlobalState state = AllianceBossService.instance.getAllianceBossGlobalStateById(globalStateId);
        if (state == null) {
            response.result = "没有找到丧尸暴动信息";
            return;
        }
        int oldIncreaseRate = state.getIncreaseRate();
        state.setIncreaseRate(newIncreaseRate);
        AllianceBossService.instance.updateGlobalState(state);
        response.result = "已经成功设置丧尸暴动加成值，原来加成值为 " + oldIncreaseRate + " 新的加成值为" + newIncreaseRate;
    }

    private void testComputeAllianceBossNextIncreaseRate(RequestContext context, Request request, Response response) {
        long globalStateId = AllianceBossWarManager.instance.getCurrentStateId();
        AllianceBossGlobalState state = AllianceBossService.instance.getAllianceBossGlobalStateById(globalStateId);
        if (state == null) {
            response.result = "没有找到丧尸暴动信息";
            return;
        }
        int nextIncreaseRate = AllianceBossService.instance.computeIncreaseRate(state);
        response.result = "下周的加成值为" + nextIncreaseRate;
    }

    private void testSetAllianceBossAttack(RequestContext context, Request request, Response response) {
        long globalStateId = AllianceBossWarManager.instance.getCurrentStateId();
        AllianceBossGlobalState state = AllianceBossService.instance.getAllianceBossGlobalStateById(globalStateId);
        if (state == null) {
            response.result = "没有找到丧尸暴动信息";
            return;
        }
        response.resultList = Lists.newArrayList();
        int wave = GlobalConf.instance.getAllianceBossIncreaseWave();
        if (wave < 0) {
            response.resultList.add("没有设置加成的波数!加成无效!");
            return;
        } else {
            response.resultList.add("加成开始的波数:" + (wave + 1));
        }
        int count = Integer.parseInt(request.v1);
        state.setFinalWaveWeekCount(count);
        AllianceBossService.instance.updateGlobalState(state);

        response.resultList.add("本期加成的倍数:" + state.getFinalWaveWeekCount());
        response.resultList.add("具体加成科技值:" + JsonUtils.toString(AllianceBossService.instance.createNpcTechData(globalStateId, wave)));
    }

    private void testResetAllianceDailyBossAttackCount(RequestContext context, Request request, Response response) {
        UserInfo user = context.getUser();
        if (user == null || !user.hasAlliance()) {
            response.result = "用户不存在或者用户没有联盟！";
        } else {
            UserAllianceDailyBoss userDailyBoss = AllianceDailyBossService.instance.getUserAllianceDailyBoss(user.getId());
            userDailyBoss.setFightCount(0);
            String damagePercentStr = request.v1;
            if (!StringUtils.isEmpty(damagePercentStr)) {
                double damagePercent = Double.parseDouble(damagePercentStr);
                if (damagePercent < 0 || damagePercent > 1) {
                    response.result = "用户当前伤害比例需要在0到1之间";
                }
                userDailyBoss.setDamagePercent(damagePercent);
            }
            AllianceDailyBossService.instance.updateUserAllianceDailyBoss(userDailyBoss);
        }
        response.result = "修改成功";
    }

    private void testQueryAllianceDailyBoss(RequestContext context, Request request, Response response) {
        UserInfo user = context.getUser();
        if (user == null || !user.hasAlliance()) {
            response.result = "用户不存在或者用户没有联盟！";
        } else {
            AllianceDailyBossProgress progress = AllianceDailyBossService.instance.getAllianceDailyBossProgress(user.getAllianceId());
            WorldAlliance alliance = WorldAllianceManager.getInstance().getAllianceRead(user.getAllianceId());
            response.resultList.add("联盟id:" + alliance.getId());
            response.resultList.add("联盟名字:" + alliance.getName());
            response.resultList.add("联盟当前boss编号:" + progress.getCurrentIndex());
            response.resultList.add("联盟当前boss血量:" + progress.getHpPercent());
            response.resultList.add("联盟当前boss击杀次数:" + progress.getCurrentKillCount());
        }
    }

    private void testSetAllianceDailyBossProgress(RequestContext context, Request request, Response response) {
        UserInfo user = context.getUser();
        if (user == null || !user.hasAlliance()) {
            response.result = "用户不存在或者用户没有联盟！";
        } else {
            AllianceDailyBossProgress progress = AllianceDailyBossService.instance.getAllianceDailyBossProgress(user.getAllianceId());
            WorldAlliance alliance = WorldAllianceManager.getInstance().getAllianceRead(user.getAllianceId());
            if (!StringUtils.isEmpty(request.v1)) {
                int index = Integer.parseInt(request.v1);
                AllianceDailyBossIndexConf conf = ConfigManager.getInstance().getAllianceDailyBossConfs().get(index - 1);
                if (conf == null) {
                    response.result = "boss 编号不存在";
                    return;
                }
                progress.setCurrentIndex(index);
            }

            if (!StringUtils.isEmpty(request.v3)) {
                double hpPercent = Double.parseDouble(request.v3);
                if (hpPercent < 0 || hpPercent > 1) {
                    response.result = "当前血量必须要是0到1之间!";
                    return;
                }
                progress.setHpPercent(hpPercent);
            }
            progress.setCurrentKillCount(0);
            AllianceDailyBossService.instance.update(progress);
            RankingManager.instance.recordRanking(RankInfoType.AllianceDailyBoss, progress.getAllianceId());
            response.resultList.add("联盟进度修改成功!");
            response.resultList.add("联盟id:" + alliance.getId());
            response.resultList.add("联盟名字:" + alliance.getName());
            response.resultList.add("联盟当前boss编号:" + progress.getCurrentIndex());
            response.resultList.add("联盟当前boss血量:" + progress.getHpPercent());
            response.resultList.add("联盟当前boss击杀次数:" + progress.getCurrentKillCount());
        }
    }

    private void resetAllianceBossForBig(RequestContext context, Request request, Response response) {
        try {
            UserInfo user = parseUserInfo(request.v3);
            if (user == null) {
                response.result = "用户不存在！";
            } else {
                if (user.getAllianceId() == 0) {
                    response.result = "当前用户没有联盟！";
                    return;
                }
                int res = AllianceDailyBigBossService.instance.testRestAllianceBoss(user.getId(), user.getAllianceId());
                switch (res) {
                    case -2:
                    case -1:
                        response.result = "当前用户没有联盟！";
                        break;
                    case 1:
                        response.result = "重置联盟每日boss成功";
                        break;
                    default:
                        response.result = "没有设置";
                        break;
                }

            }
        } catch (Exception e) {
            LoggerService.error("Fatal error:", e);
            response.result = "致命错误";
        }
    }

    private void setAllianceServerSendRewardTime(RequestContext context, Request request, Response response) {

        try {
            String secondsStr = request.v3;
            Integer seconds = Integer.parseInt(secondsStr);
            if (seconds >= 10) {
                AllianceDailyBigBossService.instance.testSetAllianceServerSendRewardTime(seconds);
                response.result = "成功";
            } else {
                response.result = "时间太短，没有执行设置，请设置一个大于9秒的时间";
            }

        } catch (Exception e) {
            LoggerService.error("Fatal error:", e);

            response.result = "失败，致命错误,可能没有填写数字";
        }

    }

    private void resetBigBossFightTimeAndUserHistoryData(RequestContext context, Request request, Response response) {

        try {
            int res = AllianceDailyBigBossService.instance.testResetBigBossFightTimeAndUserHistoryData();

            response.result = "成功";
        } catch (Exception e) {
            LoggerService.error("Fatal error:", e);
            response.result = "致命错误";
        }

    }

    private void getAllianceBigBossTime(RequestContext context, Request request, Response response) {

        try {
            List<AllianceDailyBigBossTime> bigBossTimes = AllianceDailyBigBossService.instance.findBossTimeList();

            List<String> resList = Lists.newArrayList();
            for (AllianceDailyBigBossTime time : bigBossTimes) {
                Instant instant = Instant.ofEpochMilli(time.getStartTime());
                String startTimeStr = LocalDateTime.ofInstant(instant, ZoneId.systemDefault()).toString();
                instant = Instant.ofEpochMilli(time.getEndTime());
                String endTimeStr = LocalDateTime.ofInstant(instant, ZoneId.systemDefault()).toString();
                String res = String.format("开始时间：%s,结束时间：%s", startTimeStr, endTimeStr);
                resList.add(res);
            }

            response.resultList = resList;
        } catch (Exception e) {
            LoggerService.error("Fatal error:", e);
            response.result = "致命错误";
        }

    }

    private void testQueryLuckyDrawStatus(RequestContext context, Request request, Response response) {
        LuckyDrawActivityConf conf = LuckyDrawActivityManager.instance.getCurrentActivity();
        if (conf == null) {
            response.result = "当前不存在大转盘抽奖活动";
            return;
        }
        ActivityLuckyDrawState state = LuckyDrawActivityService.instance.getLuckyDrawState(conf.getId());

        response.resultList.add("活动id:" + conf.getId());
        response.resultList.add("开始时间:" + new Date(conf.getBase().getBeginTime() * 1000L));
        response.resultList.add("结束时间:" + new Date(conf.getBase().getEndTime() * 1000L));
        response.resultList.add("跑马灯当前时段:" + new Date(LuckyDrawActivityService.instance.getLastNoticeTime() * 1000L));
        response.resultList.add("跑马灯发送次数:" + LuckyDrawActivityService.instance.getLastNoticeCount());
        response.resultList.add("排名奖励邮件发送状态:" + (state.isSendMail() ? "已发送" : "未发送"));
    }

    private void testResetLuckyDrawNotice(RequestContext context, Request request, Response response) {
        LuckyDrawActivityConf conf = LuckyDrawActivityManager.instance.getCurrentActivity();
        if (conf == null) {
            response.result = "当前不存在大转盘抽奖活动";
            return;
        }
        ActivityLuckyDrawState state = LuckyDrawActivityService.instance.getLuckyDrawState(conf.getId());
        LuckyDrawActivityService.instance.setLastNoticeCount(0);

        response.resultList.add("重置跑马灯当前时间段次数为0");

        response.resultList.add("活动id:" + conf.getId());
        response.resultList.add("开始时间:" + new Date(conf.getBase().getBeginTime() * 1000L));
        response.resultList.add("结束时间:" + new Date(conf.getBase().getEndTime() * 1000L));
        response.resultList.add("跑马灯当前时段:" + new Date(LuckyDrawActivityService.instance.getLastNoticeTime() * 1000L));
        response.resultList.add("跑马灯发送次数:" + LuckyDrawActivityService.instance.getLastNoticeCount());
        response.resultList.add("排名奖励邮件发送状态:" + (state.isSendMail() ? "已发送" : "未发送"));
    }

    private void testSendLuckyDrawMail(RequestContext context, Request request, Response response) {
        LuckyDrawActivityConf conf = LuckyDrawActivityManager.instance.getCurrentActivity();
        if (conf == null) {
            response.result = "当前不存在大转盘抽奖活动";
            return;
        }
        ActivityLuckyDrawState state = LuckyDrawActivityService.instance.getLuckyDrawState(conf.getId());
        int oldSendMailTime = state.getSendMailTime();
        boolean oldSendMail = state.isSendMail();

        LuckyDrawActivityService.instance.finishActivity(state);
        state.setSendMail(oldSendMail);
        state.setSendMailTime(oldSendMailTime);
        LuckyDrawActivityService.instance.update(state);

        response.resultList.add("已经发送排名奖励");
        response.resultList.add("活动id:" + conf.getId());
        response.resultList.add("开始时间:" + new Date(conf.getBase().getBeginTime() * 1000L));
        response.resultList.add("结束时间:" + new Date(conf.getBase().getEndTime() * 1000L));
        response.resultList.add("跑马灯当前时段:" + new Date(LuckyDrawActivityService.instance.getLastNoticeTime() * 1000L));
        response.resultList.add("跑马灯发送次数:" + LuckyDrawActivityService.instance.getLastNoticeCount());
        response.resultList.add("排名奖励邮件发送状态:" + (state.isSendMail() ? "已发送" : "未发送"));
    }

    private void testResetLuckyDrawMail(RequestContext context, Request request, Response response) {
        LuckyDrawActivityConf conf = LuckyDrawActivityManager.instance.getCurrentActivity();
        if (conf == null) {
            response.result = "当前不存在大转盘抽奖活动";
            return;
        }
        ActivityLuckyDrawState state = LuckyDrawActivityService.instance.getLuckyDrawState(conf.getId());
        state.setSendMail(false);
        state.setSendMailTime(0);
        LuckyDrawActivityService.instance.update(state);

        response.resultList.add("重置排名奖励邮件发送状态");

        response.resultList.add("活动id:" + conf.getId());
        response.resultList.add("开始时间:" + new Date(conf.getBase().getBeginTime() * 1000L));
        response.resultList.add("结束时间:" + new Date(conf.getBase().getEndTime() * 1000L));
        response.resultList.add("跑马灯当前时段:" + new Date(LuckyDrawActivityService.instance.getLastNoticeTime() * 1000L));
        response.resultList.add("跑马灯发送次数:" + LuckyDrawActivityService.instance.getLastNoticeCount());
        response.resultList.add("排名奖励邮件发送状态:" + (state.isSendMail() ? "已发送" : "未发送"));
    }

    private void testResetLuckyDrawRemindMail(RequestContext context, Request request, Response response) {
        LuckyDrawActivityConf conf = LuckyDrawActivityManager.instance.getCurrentActivity();
        if (conf == null) {
            response.result = "当前不存在大转盘抽奖活动";
            return;
        }
        UserInfo user = context.getUser();
        if (user == null) {
            response.result = "找不到用户";
            return;
        }
        UserLuckyDrawActivity userLuckyDraw = LuckyDrawActivityService.instance.findUserDrawInfo(user.getId(), conf.getId());
        if (userLuckyDraw == null) {
            response.result = "找不到抽奖设置，无法重置!";
            return;
        } else if (!userLuckyDraw.isRemindMail()) {
            response.result = "没有发送过提醒邮件，不需要设置";
            return;
        } else {
            userLuckyDraw.setRemindMail(false);
            LuckyDrawActivityService.instance.update(userLuckyDraw);
            response.result = "重置提醒邮件发送状态!";
            return;
        }
    }

    private void testLuckyDrawStats(RequestContext context, Request request, Response response) {
        LuckyDrawActivityConf conf = LuckyDrawActivityManager.instance.getCurrentActivity();
        if (conf == null) {
            response.result = "当前不存在大转盘抽奖活动";
            return;
        }

        UserInfo user = context.getUser();
        if (user == null) {
            response.result = "找不到用户!";
            return;
        }

        int count = Integer.parseInt(request.v3);
        testLuckyDrawRound(context, user, new LuckyDrawTestRoundInfo()); //当前这一次可能属于抽奖中状态，先通过抽奖跳过去

        LuckyDrawTestRoundInfo totalInfo = new LuckyDrawTestRoundInfo();
        int[] stepCountArray = new int[100];
        int[] multipleArray = new int[10];
        for (int i = 0; i < count; ++i) {
            LuckyDrawTestRoundInfo info = new LuckyDrawTestRoundInfo();
            testLuckyDrawRound(context, user, info);
            totalInfo.itemCost += info.itemCost;
            totalInfo.stepCount += info.stepCount;
            totalInfo.normalCount += info.normalCount;
            totalInfo.specialMultiple += info.specialMultiple;

            stepCountArray[info.stepCount]++;
            multipleArray[info.specialMultiple]++;
        }
        response.resultList.add("重复 " + count + "次的测试结果如下:");
        response.resultList.add("平均道具消耗: " + totalInfo.itemCost * 1.0f / count);
        response.resultList.add("平均普通道具次数: " + totalInfo.normalCount * 1.0f / count);

        response.resultList.add("");
        response.resultList.add("平均摇奖次数: " + totalInfo.stepCount * 1.0f / count);
        for (int i = 0; i < stepCountArray.length; ++i) {
            if (stepCountArray[i] > 0) {
                response.resultList.add("每一轮摇奖 " + i + " 步的次数是 " + stepCountArray[i]);
            }
        }
        response.resultList.add("");

        response.resultList.add("平均大奖倍数: " + totalInfo.specialMultiple * 1.0f / count);
        for (int i = 0; i < multipleArray.length; ++i) {
            if (multipleArray[i] > 0) {
                response.resultList.add("大奖 " + i + "倍的次数是:" + multipleArray[i]);
            }
        }
    }

    private void testResetTowerDefence(RequestContext context, Request request, Response response) {
        UserInfo user = context.getUser();
        if (user == null) {
            response.result = "找不到用户!";
            return;
        }

        List<UserTowerDefenceLevel> levels = TowerDefenceService.instance.findTowerDefenceLevels(user.getId());
        for (UserTowerDefenceLevel level : levels) {
            GameStorageManager.getInstance().delete(level);
        }

        UserTowerDefence userTowerDefence = TowerDefenceService.instance.findOrCreateTowerDefence(user.getId());
        userTowerDefence.setLastViewTime(0);
        userTowerDefence.setNeedRemind(TowerDefenceService.instance.computeRemindStatus(user.getId()));
        TowerDefenceService.instance.update(userTowerDefence);
        response.result = "重置玩家 " + user.getName() + " 所有塔防进度! 重置气泡提醒状态 ";

    }

    private void testResetTDEndless(RequestContext context, Request request, Response response) {
        UserInfo user = context.getUser();
        if (user == null) {
            response.result = "找不到用户!";
            return;
        }

        UserTDEndless tdEndless = TowerDefenceService.instance.findOrCreateTDEndless(user.getId());
        if (tdEndless.getFightCount() == 0) {
            response.result = "玩家当前战斗次数为0，不需要重置!";
        } else {
            tdEndless.setFightCount(0);
            TowerDefenceService.instance.update(tdEndless);
            response.result = "玩家今天无尽次数已经重置!";
        }
    }

    private void testAddTDEndlessResource(RequestContext context, Request request, Response response) {
        UserInfo user = context.getUser();
        if (user == null) {
            response.result = "找不到用户!";
            return;
        }

        UserTDEndless tdEndless = TowerDefenceService.instance.findOrCreateTDEndless(user.getId());
        if (tdEndless.getLastWave() == 0) {
            response.result = "玩家没有存档记录，无法修改!";
            return;
        }

        int money = Integer.parseInt(request.v1);
        tdEndless.setMoney(tdEndless.getMoney() + money);
        List<Integer> items = GameUtility.splitAsIntegerList(request.v3, ",");
        if (items.size() % 3 != 0) {
            response.result = "格式错误，必须是三元组!";
            return;
        }

        for (int i = 0; i < items.size(); i += 3) {
            int gid = items.get(i);
            int level = ConfUtil.getDataLevel(items.get(i + 1));
            int count = items.get(i + 2);
            TowerDefenceItemConf conf = TowerDefenceService.instance.getItemConf(gid, level);
            if (conf == null) {
                response.result = "道具非法， gid=" + gid + ", level=" + (level + 1);
                return;
            }
            TowerDefenceService.instance.selectLoot(tdEndless, new Reward(gid, level, count));
        }
        TowerDefenceService.instance.update(tdEndless);
        response.resultList = Lists.newArrayList();
        response.resultList.add("当前波数:" + tdEndless.getLastWave());
        response.resultList.add("money:" + tdEndless.getMoney());
        response.resultList.add("基地血量:" + tdEndless.getHp());
        response.resultList.add("生效道具:" + JsonUtils.toString(tdEndless.getItemData()));
    }

    private void testQueryAddTDEndlessResource(RequestContext context, Request request, Response response) throws Exception {
        UserInfo user = context.getUser();
        if (user == null) {
            response.result = "找不到用户!";
            return;
        }
        BufferedReader br = new BufferedReader(new FileReader("logs/debug.log"));
        response.resultList = Lists.newArrayList();
        String key = "user pass td endless!user=" + user.getId();
        for (String line = br.readLine(); line != null; line = br.readLine()) {
            if (line.indexOf(key) != -1 && line.indexOf("data=") != -1) {
                int index = line.indexOf("data=");
                String data = line.substring(index + "data=".length());
                Map m = JsonUtils.fromStringToMap(data);
                if (m != null && m.containsKey("lastWave")) {
                    int wave = (Integer) m.get("lastWave");
                    int index1 = line.indexOf("- ");
                    String timeStr = line.substring(0, index1);
                    response.resultList.add(0, "时间: " + timeStr + " 波数:" + wave + " 存盘数据:" + data);
                }
            }
        }
        br.close();
        if (response.resultList.size() > 0) {
            response.result = "找到了 " + response.resultList.size() + " 条记录";
        } else {
            response.result = "没有找到无尽塔防记录";
        }

    }

    private void testSetTDEndlessProgress(RequestContext context, Request request, Response response) {
        UserInfo user = context.getUser();
        if (user == null) {
            response.result = "找不到用户!";
            return;
        }
        Map m = JsonUtils.fromStringToMap(request.v1);
        if (m == null) {
            response.result = "输入的数据非法!";
            return;
        }
        UserTDEndless tdEndless = TowerDefenceService.instance.findOrCreateTDEndless(user.getId());
        tdEndless.testInitByDebugData(m);
        tdEndless.setFightCount(0);
        TowerDefenceService.instance.update(tdEndless);

        response.resultList = Lists.newArrayList();
        response.resultList.add("重置了用户的无尽塔防数据");
        response.resultList.add("当前波数:" + tdEndless.getLastWave());
        response.resultList.add("money:" + tdEndless.getMoney());
        response.resultList.add("基地血量:" + tdEndless.getHp());
        response.resultList.add("生效道具:" + JsonUtils.toString(tdEndless.getItemData()));

    }

    private void testSetTowerDefenceProgress(RequestContext context, Request request, Response response) {
        UserInfo user = context.getUser();
        if (user == null) {
            response.result = "找不到用户!";
            return;
        }
        int level = Integer.parseInt(request.v3);
        int star = Integer.parseInt(request.v1);
        if (star < 1 || star > 3) {
            response.result = "星级取值必须在1到3之间!";
            return;
        }
        TowerDefenceLevelConf conf = ConfigManager.getInstance().getTowerDefenceLevelConfMap().get(level);
        if (conf == null) {
            response.result = "没有找到关卡配置!";
            return;
        }

        int cityLevel = CityService.instance.getCityLevel(user.getId());
        if (cityLevel < conf.getCityLevel()) {
            response.result = "玩家主城等级过低!";
            return;
        }

        UserTowerDefenceLevel userLevel = TowerDefenceService.instance.findTowerDefenceLevel(user.getId(), conf.getLevel());
        if (userLevel != null) {
            response.result = "玩家已经有关卡" + level + "的数据了!";
            return;
        }

        for (int currentLevel = level; currentLevel > 0; ) {
            UserTowerDefenceLevel newLevel = new UserTowerDefenceLevel();
            newLevel.setUserId(user.getId());
            newLevel.setLevel(currentLevel);
            newLevel.setStar(star);
            GameStorageManager.getInstance().create(newLevel);
            response.resultList.add("创建玩家关卡 " + currentLevel + "数据，星级为 " + star);
            currentLevel = ConfigManager.getInstance().getTowerDefenceLevelConfMap().get(currentLevel).getPreLevel();
            if (currentLevel > 0 && TowerDefenceService.instance.findTowerDefenceLevel(user.getId(), currentLevel) != null) {
                break;
            }
        }
        UserTowerDefence userTowerDefence = TowerDefenceService.instance.findOrCreateTowerDefence(user.getId());
        userTowerDefence.setLastViewTime(0);
        userTowerDefence.setNeedRemind(TowerDefenceService.instance.computeRemindStatus(user.getId()));
        TowerDefenceService.instance.update(userTowerDefence);
        response.resultList.add("重置玩家气泡提醒状态!");
    }

    private void testEndlessTDRandomReward(RequestContext context, Request request, Response response) {
        int wave = Integer.parseInt(request.v1);
        int count = Integer.parseInt(request.v3);
        TowerDefenceEndlessRewardConf rewardConf = ConfigManager.getInstance().getTowerDefenceEndlessRewardConfMap().get(wave);
        if (rewardConf == null) {
            response.result = "没有找到第 " + wave + "波的配置!";
            return;
        }

        response.resultList = Lists.newArrayList();
        for (int i = 0; i < count; ++i) {
            List<Integer> rewardsData = Lists.newArrayList();
            List<Integer> refreshRewardsData = Lists.newArrayList();
            TowerDefenceService.instance.initRewardsData(rewardConf, rewardsData, refreshRewardsData, new ArrayList<Integer>(), new ArrayList<Integer>(), new ArrayList<Integer>());
            response.resultList.add("第 " + i + "次随机结果:  奖励=" + StringUtils.join(rewardsData, ",") + "  刷新奖励=" + StringUtils.join(refreshRewardsData, ","));
        }
    }

    private void testLuckyDrawRound(RequestContext context, UserInfo user, LuckyDrawTestRoundInfo roundInfo) {
        LuckyDrawActivityHandler handler = new LuckyDrawActivityHandler();
        roundInfo.itemCost = roundInfo.normalCount = roundInfo.specialMultiple = roundInfo.stepCount = 0;
        LuckyDrawActivityConf conf = LuckyDrawActivityManager.instance.getCurrentActivity();
        while (true) {
            RPCQueryLuckyDrawActivity.Response queryResponse = handler.queryLuckyDraw(context, new RPCQueryLuckyDrawActivity.Request());
            if (queryResponse.hasSpecial == null || queryResponse.hasSpecial.booleanValue() == false) {
                RPCSelectLuckyDrawActivitySpecial.Request selectRequest = new RPCSelectLuckyDrawActivitySpecial.Request();
                selectRequest.index = 0;
                if (queryResponse.specialLimits != null && queryResponse.specialLimits.size() > 0) {
                    for (int i = 0; i < queryResponse.specialLimits.size(); ++i) {
                        if (queryResponse.specialLimits.get(i) == -1) {
                            selectRequest.index = i;
                            break;
                        }
                    }
                }
                handler.selectLuckyDrawSpecial(context, selectRequest);
            }
            Reward cost = queryResponse.cost;
            ItemInfo itemInfo = ItemService.instance.getItem(user.getId(), cost.getId(), cost.getLevel());
            if (itemInfo == null) {
                RewardService.getInstance().giveReward(user, new Reward(cost.getId(), cost.getLevel(), 1)); //这个主要是为了性能考虑，避免反复create/delete
            }
            RewardService.getInstance().giveReward(user, cost);

            RPCTakeLuckyDrawActivity.Request takeRequest = new RPCTakeLuckyDrawActivity.Request();
            UserLuckyDrawActivity userLuckyDraw = LuckyDrawActivityService.instance.findUserDrawInfo(user.getId(), conf.getId());
            takeRequest.step = userLuckyDraw.getTakenPos().size();
            RPCTakeLuckyDrawActivity.Response takeResponse = handler.takeLuckyDraw(context, takeRequest);
            ViewDrawItem resultDrawItem = takeResponse.rewardItem;
            roundInfo.itemCost += cost.getCount();
            roundInfo.stepCount++;
            if (resultDrawItem.special != null && resultDrawItem.special.booleanValue()) {
                roundInfo.specialMultiple += resultDrawItem.critRate;
                break;
            } else if (resultDrawItem.critRate != null && resultDrawItem.critRate.intValue() > 0) {
                //这个应该是获得倍率，暂时不做处理
            } else {
                roundInfo.normalCount++;
            }

        }

    }

    class LuckyDrawTestRoundInfo {
        int itemCost;
        int stepCount;
        int normalCount;
        int specialMultiple;
    }

    private void testSetArtifactBossEnd(RequestContext context, Request request, Response response) {
        int t = Integer.parseInt(request.v1);
        if (t <= 0) {
            response.result = "设置分钟数最小为1!";
            return;
        }

        ArtifactBossActivityConf conf = ArtifactBossActivityManager.instance.getCurrentActivity();
        if (conf == null) {
            response.result = "没有找到活跃的变异恐龙活动信息!";
            return;
        }

        long openTime = ActivityConfManager.instance.getServerLoopOpenTime() * Time.Second;
        if (openTime == 0 || openTime + Time.Day * conf.getShowDays() > Time.nowLong()) {
            response.result = "变异恐龙活动还没有达到服务器保护期!";
            return;
        }

        long curBossWeek = ArtifactBossService.instance.getCurBossWeek();
        ArtifactBossAct curAct = ArtifactBossService.instance.findArtifactBossAct(conf.getId(), curBossWeek);
        if (curAct == null) {
            response.result = "我也不知道什么问题，反正没找到合适信息!";
            return;
        }
        if (!curAct.isValid()) {
            response.result = "当前没有活跃的变异恐龙活动信息!";
            return;
        }

        curAct.setStartTime(Time.nowLong() - conf.getLastHour() * Time.Hour + t * Time.Minute);
        curAct.setEndTime(curAct.getStartTime() + conf.getLastHour() * Time.Hour);
        ArtifactBossService.instance.updateArtifactBossAct(curAct);
        response.resultList.add("活动将在 " + t + " 分钟以后结束，由于定时任务延迟，请耐心等待1-2分钟!");
        ScheduleEventManager.instance.submit(new RefreshAllRamdonNodeEvent(t * Time.Minute + 1000));
    }

    private void testSetArtifactBossStart(RequestContext context, Request request, Response response) {
        int t = Integer.parseInt(request.v1);
        if (t <= 0) {
            response.result = "设置分钟数最小为1!";
            return;
        }

        ArtifactBossActivityConf conf = ArtifactBossActivityManager.instance.getCurrentActivity();
        if (conf == null) {
            response.result = "没有找到活跃的变异恐龙活动信息!";
            return;
        }

        long openTime = ActivityConfManager.instance.getServerLoopOpenTime() * Time.Second;
        if (openTime == 0 || openTime + Time.Day * conf.getShowDays() > Time.nowLong()) {
            response.result = "变异恐龙活动还没有达到服务器保护期!";
            return;
        }

        long curBossWeek = ArtifactBossService.instance.getCurBossWeek();
        ArtifactBossAct curAct = ArtifactBossService.instance.findArtifactBossAct(conf.getId(), curBossWeek);
        if (curAct == null) {
            response.result = "我也不知道什么问题，反正没找到合适信息!";
            return;
        }
        if (curAct.isValid()) {
            response.result = "当前正处于变异恐龙活动有效期，不能够设置开始时间!";
            return;
        }

        curAct.setStartTime(Time.nowLong() + t * Time.Minute);
        curAct.setEndTime(curAct.getStartTime() + conf.getLastHour() * Time.Hour);
        curAct.setGids(new ArrayList<Integer>());
        ArtifactBossService.instance.updateArtifactBossAct(curAct);
        response.resultList.add("活动将在 " + t + " 分钟以后开始，由于定时任务延迟，请耐心等待1-2分钟!");
        ScheduleEventManager.instance.submit(new RefreshAllRamdonNodeEvent(t * Time.Minute + 1000));
    }

    private void testRefreshMonthCardShop(RequestContext context, Request request, Response response) {
        UserInfo user = context.getUser();
        if (user == null) {
            response.result = "没有找到用户信息";
            return;
        }
        MonthCardShop shop = UserSeaShopService.instance.findMonthCardShop(user.getId());
        if (shop == null) {
            shop = new MonthCardShop();
            shop.setUserId(user.getId());
            shop.reset();
            UserSeaShopService.instance.createMonthCardShop(shop);
        }

        shop.setRefreshTime((int) ((Time.nowLong() + 120000 - Time.Week) / Time.Second));
        UserSeaShopService.instance.updateMonthCardShop(shop);
        response.result = "两分钟后刷新";
    }

    private void testAddCycleGroupKillMonster(Request request, Response response) {
        UserInfo user = parseUserInfo(request.v1);
        if (user == null) {
            response.result = "没有找到用户消息";
            return;
        }
        CycleGroupRankActivityConf conf = CycleGroupRankActManager.instance.getCurrentActivity();
        if (conf == null || !conf.isGroupValid()) {
            response.result = "没有配置大循环或者现在活动没有生效";
            return;
        }
        SubActivityConf subActivity = conf.getCurrentSubActivity();
        if (subActivity.getTargetType() != CycleGroupActivityTaskType.killMonster) {
            response.result = "当前的子活动不是杀怪!";
            return;
        }
        for (int i = 0; i < request.v5.intValue(); ++i) {
            CycleGroupRankActManager.instance.recordAttackKillMonster(user, ConfUtil.getDataLevel(request.v4.intValue()));
        }
        response.result = "击杀怪物数据增加";
    }

    private void testAddCycleGroupKillSoldier(Request request, Response response) {
        UserInfo user = parseUserInfo(request.v1);
        if (user == null) {
            response.result = "没有找到用户消息";
            return;
        }
        CycleGroupRankActivityConf conf = CycleGroupRankActManager.instance.getCurrentActivity();
        if (conf == null || !conf.isGroupValid()) {
            response.result = "没有配置大循环或者现在活动没有生效";
            return;
        }
        SubActivityConf subActivity = conf.getCurrentSubActivity();
        if (subActivity.getTargetType() != CycleGroupActivityTaskType.KillSolider) {
            response.result = "当前的子活动不是杀敌!";
            return;
        }
        Map<Integer, Integer> m = new HashMap<Integer, Integer>();
        int gid = request.v4.intValue();
        int count = request.v5.intValue();
        int popCount = count * WarriorConfManager.getInstance().getWarriorPopulation(gid);
        m.put(gid, popCount);
        CycleGroupRankActManager.instance.recordKillSolider(user, m, new HashMap<>(), 1.0f);
        response.result = "杀敌数据添加";
    }

    private void testAddCycleGroupProduceSoldier(Request request, Response response) {
        UserInfo user = parseUserInfo(request.v1);
        if (user == null) {
            response.result = "没有找到用户消息";
            return;
        }
        CycleGroupRankActivityConf conf = CycleGroupRankActManager.instance.getCurrentActivity();
        if (conf == null || !conf.isGroupValid()) {
            response.result = "没有配置大循环或者现在活动没有生效";
            return;
        }
        SubActivityConf subActivity = conf.getCurrentSubActivity();
        if (subActivity.getTargetType() != CycleGroupActivityTaskType.ProduceSolider) {
            response.result = "当前的子活动不是造兵!";
            return;
        }

        Map<Integer, Integer> m = new HashMap<Integer, Integer>();
        m.put(request.v4.intValue(), request.v5.intValue());
        CycleGroupRankActManager.instance.recordProduceSolider(user, m);
        response.result = "造兵数据添加";
    }

    private void testAddCycleGroupCollectResource(Request request, Response response) {
        UserInfo user = parseUserInfo(request.v1);
        if (user == null) {
            response.result = "没有找到用户消息";
            return;
        }
        CycleGroupRankActivityConf conf = CycleGroupRankActManager.instance.getCurrentActivity();
        if (conf == null || !conf.isGroupValid()) {
            response.result = "没有配置大循环或者现在活动没有生效";
            return;
        }
        SubActivityConf subActivity = conf.getCurrentSubActivity();
        if (subActivity.getTargetType() != CycleGroupActivityTaskType.CollectResource) {
            response.result = "当前的子活动不是采集!";
            return;
        }
        CycleGroupRankActManager.instance.recordCollectResource(user, request.v4.intValue(), request.v5.intValue());
        response.result = "采集数据添加";
    }

    private void testAddCycleGroupPower(Request request, Response response) {
        UserInfo user = parseUserInfo(request.v1);
        if (user == null) {
            response.result = "没有找到用户消息";
            return;
        }
        CycleGroupRankActivityConf conf = CycleGroupRankActManager.instance.getCurrentActivity();
        if (conf == null || !conf.isGroupValid()) {
            response.result = "没有配置大循环或者现在活动没有生效";
            return;
        }
        SubActivityConf subActivity = conf.getCurrentSubActivity();
        if (subActivity.getTargetType() != CycleGroupActivityTaskType.EnhancePower) {
            response.result = "当前的子活动不是提升战斗力!";
            return;
        }
        CycleGroupRankActManager.instance.recordPower(user, request.v4.intValue());
        response.result = "战斗力已经增加";
    }

    private void testResetCycleGroupScore(Request request, Response response) {
        UserInfo user = parseUserInfo(request.v1);
        if (user == null) {
            response.result = "没有找到用户消息";
            return;
        }
        CycleGroupRankActivityConf conf = CycleGroupRankActManager.instance.getCurrentActivity();
        if (conf == null || !conf.isGroupValid()) {
            response.result = "没有配置大循环或者现在活动没有生效";
            return;
        }
        ActivityState state = ActivityService.instance.getActivityStatus(conf.getId());

        int cycleNumber = state.getValue1();
        CycleGroupActivityTaskType taskType = toCycleSubActivityType(request.v4.intValue());
        CycleGroupActRankBoard rankBoard = CycleRankBoardService.instance.find(user.getId(), cycleNumber, taskType);
        if (rankBoard == null) {
            response.result = "玩家没有数据，不需要重置!";
        } else {
            SubActivityConf subActivity = conf.getSubActivityByType(taskType.id());
            rankBoard.setScore(0);
            rankBoard.setValue(new HashMap<Integer, Long>());
            rankBoard.clearCycleCurrentReward();
            CycleRankBoardService.instance.update(rankBoard);
            CycleRankBoardService.instance.addTotalScore(user.getId(), cycleNumber, subActivity, rankBoard.getScore());
            CycleRankBoardService.instance.getLogger(cycleNumber, subActivity.getTargetType()).setScore(user.getId(), rankBoard.getScore());
            response.result = "已经完成玩家数据重置";
        }
    }

    private String toCycleSubActivityName(int id) {
        switch (id) {
            case 1:
                return "提升战斗力";
            case 2:
                return "招募士兵";
            case 3:
                return "杀敌";
            case 4:
                return "采集";
            case 5:
                return "攻击怪物";
            default:
                return "未知活动";
        }
    }

    private CycleGroupActivityTaskType toCycleSubActivityType(int id) {
        switch (id) {
            case 1:
                return CycleGroupActivityTaskType.EnhancePower;
            case 2:
                return CycleGroupActivityTaskType.ProduceSolider;
            case 3:
                return CycleGroupActivityTaskType.KillSolider;
            case 4:
                return CycleGroupActivityTaskType.CollectResource;
            case 5:
                return CycleGroupActivityTaskType.killMonster;
            default:
                return null;
        }
    }

    private void testForecastNextCycleTime(Response response) {
        CycleGroupRankActivityConf conf = CycleGroupRankActManager.instance.getCurrentActivity();
        if (conf == null) {
            response.result = "没有找到大循环活动配置";
            return;
        }
        int time = ActivityConfManager.instance.getServerLoopOpenTime();
        if (time == 0) {
            response.result = "没有找到开服时间!";
            return;
        }
        ActivityState state = conf.getActivityState();
        if (state == null) {
            response.result = "没有发现大循环数据对象，可能还没有被创建";
        } else if (state.getStartTime() > Time.nowInt()) {
            response.result = "下一轮活动的时间已经产生,无法做预测";
        } else {
            response.resultList = Lists.newArrayList();
            response.resultList.add("本轮活动开始时间" + new Date(state.getStartTime() * 1000L));

            int day = (int) ((state.getStartTime() + CycleGroupRankActivityConf.getWeekTime() - time) * Time.Second / Time.Day);
            response.resultList.add("本轮活动结束时间距离开服的天数:" + day);

            int preViewTime = state.getStartTime() + CycleGroupRankActivityConf.getNexrPreViewTimes();
            int nextTime = CycleGroupRankActManager.instance.getNextMonday(preViewTime);
            int newNextTime = CycleGroupRankActManager.instance.getNormalizeNextTime(state.getStartTime(), preViewTime);
            response.resultList.add("按照正常算法计算的下一次大循环时间:" + new Date(nextTime * Time.Second));
            response.resultList.add("经过调整以后的下一次大循环时间:" + new Date(newNextTime * Time.Second));
            response.resultList.add("调整算法见mantis说明,超过一定天数的服务器调整到和线上1服一致的周期");
        }
    }

    private void testQueryCycleGroupInfo(Response response) {
        CycleGroupRankActivityConf conf = CycleGroupRankActManager.instance.getCurrentActivity();
        if (conf == null) {
            response.result = "没有找到大循环活动配置";
        } else {
            ActivityState state = conf.getActivityState();
            response.resultList = Lists.newArrayList();
            response.resultList.add("本轮活动开始时间" + new Date(state.getStartTime() * 1000L));
            if (conf.isGroupValid()) {
                response.resultList.add("本轮活动正处于有效期");
                response.resultList.add("当前的活动是:" + toCycleSubActivityName(conf.getCurrentSubActivity().getId()));
            } else {
                response.resultList.add("本轮活动已经结束");
            }

            if (conf.getCurrentGroup() != null && conf.getCurrentGroup().getRunTasks() != null) {
                String s = "";
                for (SubActivityOrder subActivity : conf.getCurrentGroup().getRunTasks()) {
                    s += "," + toCycleSubActivityName(subActivity.getId());
                }
                response.resultList.add("大循环顺序: " + s.substring(1));
            }
        }
    }

    private void testFinishCycleGroup(Response response) {
        CycleGroupRankActivityConf conf = CycleGroupRankActManager.instance.getCurrentActivity();
        if (conf == null) {
            response.result = "没有找到大循环活动配置";
        } else {
            ActivityState state = conf.getActivityState();
            if (!conf.isGroupValid()) {
                response.result = "本轮活动早已经结束!";
            } else {
                state.setStartTime(state.getStartTime() - 7 * 24 * 3600); //这样当前时间这一轮大循环就肯定结束了
                response.result = "本轮活动将在1-2分钟以后自动结束。注意一下，测试开启大循环的时候，只有选择开启全新大循环才能保证有奖励，因为对于同一个大循环编号，玩家不会收到重复奖励";
                GameStorageManager.getInstance().update(state);
            }
        }
    }

    private void testAddSuperCycleScore(Request request, Response response) {
        UserInfo user = parseUserInfo(request.v1);
        if (user == null) {
            response.result = "没有找到用户消息";
            return;
        }
        int score = request.v4.intValue();
        SuperCycleWar war = SuperCycleService.instance.getCurrentWar();
        if (war != null) {
            String userName = "#" + user.getFromServerId() + " " + user.getName();
            String alliName = "";

            if (user.hasAlliance()) {
                AllianceInfo alli = AllianceService.instance.getAllianceInfo(user.getAllianceId());
                if (alli != null) {
                    userName = "#" + user.getFromServerId() + " (" + alli.getShortName() + ") " + user.getName();
                    alliName = "#" + user.getFromServerId() + " " + alli.getShortName() + ") " + alli.getName();
                }
            }

            SuperCycleBatchOperation o = new SuperCycleBatchOperation();
            o.setUserId(user.getId());
            o.setAllianceId(user.getAllianceId());
            o.setServerId(user.getFromServerId());
            o.setWarId(war.getId());
            o.setCityLvl(CityService.instance.getCityLevel(user.getId()));
            o.addScore(war.getCurType(), score, userName, alliName);
            AccountService.instance.getStorageManager().create(o);
        }
        response.result = "已经增加了当前活跃的子活动积分,由于是跨服实现，需要一段时间才能同步数据";
    }

    private void testQuerySuperCycleInfo(Response response) {
        UserInfo user = AccountService.instance.getStorageManager().getDbTool()
                .getList("select * from user_info order by last_sync_time desc, level desc limit 1", new Object[] {}, UserInfo.class).get(0);
        ViewUser view = null;
        try {
            view = ViewService.instance.createUserAllView(user.getId());
        } catch (Exception e) {
            response.result = "获取玩家 " + user.getName() + " view数据错误，请检查服务器error log";
            LoggerService.error(response.result, e);
            return;
        }
        CycleGroupActivityConfMessage cycleGroupActivityMessage = view.groupActConfs.size() > 0 ? view.groupActConfs.get(0) : null;
        ActivityExhibitionItem superCycleItem = null;
        ActivityExhibitionItem superCycleTextItem = null;
        ActivityExhibitionItem cycleGroupTextItem = null;
        for (ActivityExhibitionItem item : view.actExItems) {
            if (item.type == ActivityType.SuperCycle.id()) {
                superCycleItem = item;
            } else if (item.type == ActivityType.SuperCycleText.id()) {
                superCycleTextItem = item;
            } else if (item.type == ActivityType.cycleGroupView.id()) {
                cycleGroupTextItem = item;
            }
        }

        response.resultList = Lists.newArrayList();
        if (superCycleItem == null && superCycleTextItem == null) {
            response.resultList.add("没有检测到跨服大循环数据!");
            SuperCycleTime superCycleTime = SuperCycleService.instance.getCycleTime();
            if (superCycleTime == null) {
                response.resultList.add("没有监测到super_cycle_time数据!");
            } else {
                response.resultList.add("检测到super_cycle_time数据,下一次的时间是:" + new Date(superCycleTime.getNextTime()));
            }
        } else {
            if (cycleGroupActivityMessage != null) {
                response.resultList.add("当前还存在普通大循环，这个应该是历史遗留问题!正式环境不应该出现!");
            }
            if (superCycleItem != null && superCycleTextItem != null) {
                response.result = "同时存在活跃跨服大循环和跨服大循环预告，联系开发检查代码!";
                return;
            }
            if (cycleGroupTextItem != null) {
                response.result = "同时存在普通大循环预告和 跨服大循环内容，联系开发检查代码!";
                return;
            }
            if (superCycleItem != null) {
                if (superCycleItem.superCycleEndView != null && superCycleItem.superCycleEndView) {
                    response.resultList.add("正处于跨服大循环结束以后的排名展示阶段!");
                    response.resultList.add("开始时间:" + new Date(superCycleItem.startTime * Time.Second));
                    response.resultList.add("结束时间:" + new Date(superCycleItem.endTime * Time.Second));
                } else if (superCycleItem.startTime * Time.Second > Time.nowLong()) {
                    response.resultList.add("上一次跨服大循环已经结束，新的跨服大循环已经生成!活动id=" + superCycleItem.id);
                    SuperCycleWar nextWar = SuperCycleService.instance.getNextWar();
                    SuperCycleGroup groupType = SuperCycleGroup.getGroup(nextWar);
                    response.resultList.add("下一次跨服大循环id=" + nextWar.getId() + " 类型是:" + groupType.toString());
                    response.resultList.add("开始时间:" + new Date(superCycleItem.startTime * Time.Second));
                    response.resultList.add("结束时间:" + new Date(superCycleItem.endTime * Time.Second));
                } else {
                    response.resultList.add("现在正处于跨服大循环中,!活动id=" + superCycleItem.id);
                    SuperCycleWar currentWar = SuperCycleService.instance.getCurrentWar();
                    SuperCycleGroup groupType = SuperCycleGroup.getGroup(currentWar);
                    response.resultList.add("本次大循环id=" + currentWar.getId() + " 类型是:" + groupType.toString());
                    response.resultList.add("当前的子活动类型是:" + currentWar.getCurType().toString());
                    response.resultList.add("开始时间:" + new Date(superCycleItem.startTime * Time.Second));
                    response.resultList.add("结束时间:" + new Date(superCycleItem.endTime * Time.Second));
                }
            } else if (superCycleTextItem != null) {
                response.result = "当前处于跨服大循环预告阶段,上一次跨服大循环已经结束，新的还没有生成！活动id=" + superCycleTextItem.id + ", 开始时间:"
                        + new Date(superCycleTextItem.startTime * Time.Second) + ", 结束时间:"
                        + new Date(superCycleTextItem.endTime * Time.Second);
            }
        }
    }

    private void testCreateSuperCycleTime(Response response) {
        if (SuperCycleService.instance.isCloseOldCycleGroupAct()) {
            response.result = "老的大循环已经关闭，不需要再创建新的!";
        } else {
            int nextTime = CycleGroupRankActManager.instance.getNextMonday(Time.nowInt());
            if (SuperCycleService.instance.giveUpOldCycleGroupAct(nextTime * Time.Second)) {
                response.result = "成功手动创建了跨服大循环的SuperCycleTime记录";
            } else {
                response.result = "创建跨服大循环SuperCycleTime失败";
            }
        }
    }

    private void testMarchArmy(Request request, Response response) {
        int x = Integer.parseInt(request.v1.split(",")[0]);
        int y = Integer.parseInt(request.v1.split(",")[1]);
        long nodeId = MapNode.toId(x, y);
        MapNode node = MapNodeManager.getInstance().getMapNodeRead(nodeId);
        if (node.getGid() != GlobalType.mapFoodMine.id()) {
            response.result = "节点不是普通农场";
            return;
        }
        if (node.getUserId() > 0) {
            response.result = "节点已经有用户了";
            return;
        }

        if (!WorldMapRegionManager.instance.isNodeRegionOpen(nodeId)) {
            response.result = "节点不在当前开放区域里面";
        }

        int count = Integer.parseInt(request.v3);
        if (count <= 0 || count > 1000) {
            response.result = "行军数量需要在1到1000之间!";
            return;
        }

        List<Long> userIdList = GameStorageManager.getInstance().getDbTool().getJdbcTemplate()
                .queryForList("select user_id from user_army where soldier_map <>'' order by user_id desc", Long.class);
        int troopCount = 0;
        for (long userId : userIdList) {
            if (TroopService.instance.getTroopInfoList(userId).size() > 0) {
                continue;
            }
            UserInfo user = AccountService.instance.getUserInfo(userId);
            WorldUser worldUser = WorldUserManager.getInstance().getUserRead(user.getId());
            if (!WorldMapRegionManager.instance.isNodeRegionOpen(worldUser.getCityNodeId())) {
                continue;
            }
            Army army = ArmyService.instance.getUserArmy(userId);
            if (army.getSoldierMap().size() == 0) {
                continue;
            }
            List<Integer> soldiers = new ArrayList<Integer>();
            soldiers.add(army.getSoldierMap().keySet().toArray(new Integer[0])[0]);
            soldiers.add(1);

            TroopService.instance.startFarmMartch(user, soldiers, null, nodeId);
            troopCount++;
            if (troopCount == count) {
                break;
            }
        }

        response.result = "成功派出了" + troopCount + "只部队！";
    }

    private void testRegionInfo(RPCTestAny.Response response) {
        WorldMapRegion region = WorldMapRegionManager.instance.getRegion(1);
        int count = 0;
        for (int x = 0; x < WorldMapManager.instance.getMapWidth(); ++x) {
            for (int y = 0; y < WorldMapManager.instance.getMapHeight(); ++y) {
                if (region.isNodeContained(MapNode.toId(x, y))) {
                    count++;
                }
            }
        }
        response.result = "面积大小 " + count;
    }

    private List<String> testGetpath(int fromX, int fromY, int toX, int toY) {
        BigMap map = BigMapManager.instance.getCurrentMap();
        JPSFinder finder = new JPSFinder(map);
        List<Int2> path = finder.getPath(new Int2(fromX, fromY), new Int2(toX, toY));
        List<String> list = Lists.newArrayList();
        list.add("from (" + fromX + "," + fromY + ")");
        for (int i = 1; i < path.size() - 1; i++) {
            Int2 p = path.get(i);
            list.add("(" + p.x + "," + p.y + ")");
        }
        list.add("to (" + toX + "," + toY + ")");
        return list;
    }

    private List<String> testSubgoalInfo() {
        List<String> list = Lists.newArrayList();
        for (WorldStageConf conf : ConfigManager.getInstance().getWorldStageConfs()) {
            long currentTime = System.currentTimeMillis();
            BigMap map = BigMapManager.instance.createStageMap(conf.getStage());
            SubgoalMap subgoalMap = new SubgoalMap(map);
            subgoalMap.init();
            list.add("world stage : " + conf.getStage() + subgoalMap.getDebugInfo() + " timecost:" + (System.currentTimeMillis() - currentTime));
        }
        return list;
    }

    private List<String> testDecorationAreaCheck() {
        List<String> list = Lists.newArrayList();
        BigMap map = BigMapManager.instance.createStageMap(3);
        SubgoalMap subgoalMap = new SubgoalMap(map);
        subgoalMap.init();

        int count = 0;
        for (int x = 1; x < map.getMapWidth() - 1; ++x) {
            for (int y = 1; y < map.getMapHeight() - 1; ++y) {
                if (map.isBlock(x, y)) {
                    boolean allEmpty = true;
                    for (int d = 0; d < SubgoalMap.directionX.length; ++d) {
                        if (map.isBlock(x + SubgoalMap.directionX[d], y + SubgoalMap.directionY[d])) {
                            allEmpty = false;
                            break;
                        }
                    }
                    if (allEmpty) {
                        count++;
                    }

                }
            }
        }
        list.add("找到1*1的小装饰物 " + count + "个");
        return list;
    }

    private List<String> testForbiddenAreaCheck() {
        List<String> list = Lists.newArrayList();
        for (WorldStageConf conf : ConfigManager.getInstance().getWorldStageConfs()) {
            if (conf.getStage() != 3) {
                continue;
            }
            BigMap map = BigMapManager.instance.createStageMap(conf.getStage());
            SubgoalMap subgoalMap = new SubgoalMap(map);
            subgoalMap.init();
            for (int x = 0; x < map.getMapWidth(); ++x) {
                for (int y = 0; y < map.getMapHeight(); ++y) {
                    if (map.isEmpty(x, y)) {
                        boolean ok = false;
                        for (int d = 0; d < SubgoalMap.directionX.length; ++d) {
                            if (subgoalMap.isClearanceSubgoal(x, y, d)) {
                                ok = true;
                                break;
                            }
                        }
                        if (!ok) {
                            if (subgoalMap.getDirectHReachable(x, y).length == 0) {
                                list.add("阶段: " + conf.getStage() + " 坐标：(" + x + "," + y + ")");
                            }
                        }
                    }
                }
            }
        }
        return list;
    }

    private List<String> testZonesNearByLine(int fromX, int fromY, int toX, int toY) {
        long from = MapNode.toId(fromX, fromY);
        long to = MapNode.toId(toX, toY);

        List<String> list = Lists.newArrayList();
        Set<MapZone> zones1 = new TreeSet<MapZone>(new Comparator<MapZone>() {
            @Override
            public int compare(MapZone arg0, MapZone arg1) {
                return arg0.getIndex() - arg1.getIndex();
            }

        });
        Set<MapZone> zones2 = new TreeSet<MapZone>(new Comparator<MapZone>() {
            @Override
            public int compare(MapZone arg0, MapZone arg1) {
                return arg0.getIndex() - arg1.getIndex();
            }
        });

        zones1.addAll(WorldMapManager.instance.getMapZonesNearByLine(from, to));
        zones2.addAll(WorldMapManager.instance.getMapZonesNearByLine2(from, to));
        if (isSame(zones1, zones2)) {
            list.add("从 " + fromX + "," + fromY + "  到 " + toX + "," + toY + " 两个算法结果一致");
            list.addAll(toStringList(zones1));
        } else {
            list.add("从 " + fromX + "," + fromY + "  到 " + toX + "," + toY + " 两个算法结果不同");
            list.add("老算法的情况");
            list.addAll(toStringList(zones1));

            list.add("新算法的情况");
            list.addAll(toStringList(zones2));
        }
        return list;
    }

    private List<String> testPathBypassBlackland() {
        List<String> result = Lists.newArrayList();
        List<Rect> blackRects = WorldMapManager.instance.getBlacklandRectList();
        BigMap bigMap = BigMapManager.instance.createStageMap(4);

        for (Rect r : blackRects) {
            int left = (int) r.left;
            int right = (int) r.right;
            int top = (int) r.top;
            int bottom = (int) r.bottom;

            for (int x = left - 2; x <= right + 2; ++x) {
                int y = top - 2;
                if (bigMap.isBlock(x, y)) {
                    result.add("发现了有阻碍的位置 x=" + x + ", y=" + y);
                }
                y = bottom + 2;
                if (bigMap.isBlock(x, y)) {
                    result.add("发现了有阻碍的位置 x=" + x + ", y=" + y);
                }
            }

            for (int y = top - 2; y <= bottom + 2; ++y) {
                int x = left - 2;
                if (bigMap.isBlock(x, y)) {
                    result.add("发现了有阻碍的位置 x=" + x + ", y=" + y);
                }
                x = right + 2;
                if (bigMap.isBlock(x, y)) {
                    result.add("发现了有阻碍的位置 x=" + x + ", y=" + y);
                }
            }

        }
        return result;
    }

    private List<String> toStringList(Set<MapZone> zones) {
        List<String> list = new ArrayList<String>();
        list.add("mapzone 数量:" + zones.size());
        for (MapZone z : zones) {
            list.add(z.x() + "," + z.y());
        }
        return list;
    }

    private List<String> testZonesNearByLineCompare(int count) {
        List<String> list = Lists.newArrayList();
        Random random = new Random();
        long startTime = System.currentTimeMillis();
        for (int i = 0; i < count; ++i) {
            int fromX = random.nextInt(WorldMapManager.instance.getMapWidth());
            int fromY = random.nextInt(WorldMapManager.instance.getMapWidth());
            int toX = random.nextInt(WorldMapManager.instance.getMapWidth());
            int toY = random.nextInt(WorldMapManager.instance.getMapWidth());
            long from = MapNode.toId(fromX, fromY);
            long to = MapNode.toId(toX, toY);


            Set<MapZone> zones1 = WorldMapManager.instance.getMapZonesNearByLine(from, to);
            Set<MapZone> zones2 = WorldMapManager.instance.getMapZonesNearByLine2(from, to);
            if (!isSame(zones1, zones2)) {
                list.add("发现mapzone 不同! from=" + fromX + "," + fromY + ",   to=" + toX + "," + toY);
                //                return list;
            }
        }
        list.add("比较了 " + count + " 组结果完全相同，耗时(ms)=" + (System.currentTimeMillis() - startTime));
        return list;

    }

    private boolean isSame(Set<MapZone> zones1, Set<MapZone> zones2) {
        if (zones1.size() != zones2.size()) {
            return false;
        }
        for (MapZone z : zones1) {
            if (!zones2.contains(z)) {
                return false;
            }
        }

        return true;
    }

    private List<String> testJPSPathStress(int worldStage, int count) {
        BigMap map = BigMapManager.instance.createStageMap(worldStage);
        SubgoalMap subgoalMap = new SubgoalMap(map);
        subgoalMap.init();
        Random random = new Random(1);
        int errorCount = 0;
        int noPathCount = 0;
        int totalTurnPoint = 0;
        int totalDistance = 0;
        long startTime = System.currentTimeMillis();
        List<String> list = new ArrayList<String>();
        for (int i = 0; i < count; ++i) {
            Int2 startNode = getRandomNode(random, map);
            Int2 endNode = getRandomNode(random, map);
            if (startNode.x == endNode.x && startNode.y == endNode.y) {
                continue;
            }
            JPSFinder finder = new JPSFinder(map);
            List<Int2> path = finder.getPath(startNode, endNode);
            if (path == null) {
                noPathCount++;
                list.add("找不到路径!start:" + startNode + " end:" + endNode);
            } else if (!subgoalMap.checkPath(path)) {
                errorCount++;
            } else {
                totalTurnPoint += path.size() - 2;
                totalDistance += SubgoalMap.computeDistance(path);
            }
        }
        long costTime = System.currentTimeMillis() - startTime;

        list.add("总共进行路径计算 " + count + "次");
        list.add("错误路线数目:" + errorCount);
        list.add("找不到路劲数目:" + noPathCount);
        list.add("平均时间(ms): " + (costTime / count));
        list.add("中间点平均数目:" + ((double) totalTurnPoint) / count);
        list.add("平均距离:" + ((double) totalDistance) / count / 1000);
        return list;
    }

    private List<String> testJPSCombineSubgoalPathStress(int worldStage, int count) {
        BigMap map = BigMapManager.instance.createStageMap(worldStage);
        SubgoalMap subgoalMap = new SubgoalMap(map);
        subgoalMap.init();
        Random random = new Random(1);
        int errorCount = 0;
        int noPathCount = 0;
        int totalTurnPoint = 0;
        int totalDistance = 0;
        long startTime = System.currentTimeMillis();
        List<String> list = new ArrayList<String>();
        for (int i = 0; i < count; ++i) {
            Int2 startNode = getRandomNode(random, map);
            Int2 endNode = getRandomNode(random, map);
            if (startNode.x == endNode.x && startNode.y == endNode.y) {
                continue;
            }
            List<Int2> path = BigMapManager.testGetJPSSubgoalCombinePath(startNode, endNode, map, subgoalMap);
            if (path == null) {
                noPathCount++;
                list.add("找不到路径!start:" + startNode + " end:" + endNode);
            } else if (!subgoalMap.checkPath(path)) {
                errorCount++;
            } else {
                totalTurnPoint += path.size() - 2;
                totalDistance += SubgoalMap.computeDistance(path);
            }
        }
        long costTime = System.currentTimeMillis() - startTime;

        list.add("总共进行路径计算 " + count + "次");
        list.add("错误路线数目:" + errorCount);
        list.add("找不到路劲数目:" + noPathCount);
        list.add("平均时间(ms): " + (costTime / count));
        list.add("中间点平均数目:" + ((double) totalTurnPoint) / count);
        list.add("平均距离:" + ((double) totalDistance) / count / 1000);
        return list;
    }

    private List<String> testSubgoalPathStress(int worldStage, int count) {
        BigMap map = BigMapManager.instance.createStageMap(worldStage);
        SubgoalMap subgoalMap = new SubgoalMap(map);
        subgoalMap.init();
        Random random = new Random(1);
        int errorCount = 0;
        int noPathCount = 0;
        int totalTurnPoint = 0;
        int totalDistance = 0;
        long startTime = System.currentTimeMillis();
        List<String> list = new ArrayList<String>();
        for (int i = 0; i < count; ++i) {
            Int2 startNode = getRandomNode(random, map);
            Int2 endNode = getRandomNode(random, map);
            if (startNode.x == endNode.x && startNode.y == endNode.y) {
                continue;
            }
            SimpleSubgoalFinder finder = new SimpleSubgoalFinder(subgoalMap);
            List<Int2> path = finder.getPath(startNode, endNode);
            if (path == null) {
                noPathCount++;
                list.add("找不到路径!start:" + startNode + " end:" + endNode);
            } else if (!subgoalMap.checkPath(path)) {
                errorCount++;
                list.add("错误路径!start:" + startNode + " end:" + endNode);
            } else {
                totalTurnPoint += path.size() - 2;
                totalDistance += SubgoalMap.computeDistance(path);
            }
        }
        long costTime = System.currentTimeMillis() - startTime;

        list.add("总共进行路径计算 " + count + "次");
        list.add("错误路线数目:" + errorCount);
        list.add("找不到路劲数目:" + noPathCount);
        list.add("平均时间(ms): " + (costTime / count));
        list.add("中间点平均数目:" + ((double) totalTurnPoint) / count);
        list.add("平均距离:" + ((double) totalDistance) / count / 1000);
        return list;
    }

    private Int2 getRandomNode(Random random, BigMap map) {
        while (true) {
            int x = random.nextInt(map.getMapWidth());
            int y = random.nextInt(map.getMapHeight());
            if (map.isEmpty(x, y)) {
                return new Int2(x, y);
            }
        }
    }

    private List<String> testSubgoalPath(int fromX, int fromY, int toX, int toY) {
        SimpleSubgoalFinder finder = new SimpleSubgoalFinder(BigMapManager.instance.getSubgoalMap());
        List<Int2> path = finder.getPath(new Int2(fromX, fromY), new Int2(toX, toY));
        List<String> list = Lists.newArrayList();
        list.add("from (" + fromX + "," + fromY + ")");
        for (int i = 1; i < path.size() - 1; i++) {
            Int2 p = path.get(i);
            list.add("(" + p.x + "," + p.y + ")");
        }
        list.add("to (" + toX + "," + toY + ")");
        return list;
    }

    private List<String> compareEffects(Map<Integer, Integer> memoryEffectMap, Map<Integer, Integer> refreshEffectMap) {
        List<String> result = new ArrayList<>();
        Set<Integer> comparedGids = new HashSet<>();
        comparedGids.addAll(memoryEffectMap.keySet());
        comparedGids.addAll(refreshEffectMap.keySet());
        for (int gid: comparedGids) {
            int memoryValue = memoryEffectMap.getOrDefault(gid, 0);
            int refreshValue = refreshEffectMap.getOrDefault(gid, 0);
            if (memoryValue != refreshValue) {
                result.add(String.format("发现效果值内存数据库不一致！！！！效果%s 内存值为%d, 数据库刷新计算值为%d!", getTechEffectString(gid), memoryValue, refreshValue));
            }
        }
        if (result.size() == 0) {
            result.add("所有效果值内存和数据库完全一致!");
        }
        return result;
    }

    private List<String> testListEffect(UserInfo user) {
        List<String> r = new ArrayList<String>();
        WorldUser worldUser = WorldUserManager.getInstance().getUserWrite(user.getId());
        if (worldUser == null) {
            r.add("没有找到user=" + user.getId() + " 的worlduser记录!");
            return r;
        }

        if (worldUser.getTechEffects() != null) {
            Map<Integer, Integer> refreshEffectMap = CityService.instance.getUserEffectMapNew(user);
            r.addAll(compareEffects(worldUser.getTechEffects(), refreshEffectMap));
        } else {
            r.add("内存中暂时没有玩家数据，重新刷新效果值");
        }

        List<Integer> effects = CityService.instance.getUserEffects(user);
        for (int i = 0; i < effects.size(); i += 2) {
            int gid = effects.get(i);
            int value = effects.get(i + 1);
            if (value != 0) {
                TechEffectType type = TechEffectType.get(gid);
                r.add("效果 " + type.toString() + "(" + gid + ")=" + value);
            }
        }

        r.add("建筑物FarmSpeed效果(" + TechEffectType.farmSpeed.id() + ")=" + CityService.instance.getBuildingEffectValue(user, TechEffectType.farmSpeed));
        return r;
    }

    private String getTechEffectString(int gid) {
        GameEnum enumValue = IdEnum.tryGet(TechEffectType.class, gid);
        return enumValue != null ? enumValue.toString() : new Integer(gid).toString();
    }

    private List<String> testListEffectBySource1(UserInfo user) {
        Map<String, Map<Integer, Integer>> mapBySource = CityService.instance.getUserEffectMapBySource(user);
        List<String> result = Lists.newArrayList();
        for (Entry<String, Map<Integer, Integer>> entry : mapBySource.entrySet()) {
            result.add("效果来源: " + entry.getKey());
            for (Entry<Integer, Integer> gidAndValue : entry.getValue().entrySet()) {
                int gid = gidAndValue.getKey();
                int value = gidAndValue.getValue();
                result.add("---------效果 " + getTechEffectString(gid) + "(" + gid + ")=" + value);
            }
            result.add("-----------------------------");
        }
        return result;
    }

    private void testModifyEffectInMemory(RPCTestAny.Request request, RPCTestAny.Response response) {
        UserInfo user = parseUserInfo(request.v1);
        if (user == null) {
            response.result = "没有找到用户消息";
            return;
        }

        WorldUser worldUser = WorldUserManager.getInstance().getUserWrite(user.getId());

        if (worldUser == null) {
            response.result = "没有找到user=" + user.getId() + " 的worlduser记录!";
            return;
        }

        int techGid = Integer.parseInt(request.v3);
        if (IdEnum.tryGet(TechEffectType.class, techGid) == null) {
            response.result = String.format("%d gid 不是TechEffectType!", techGid);
        }
        int techValue = request.v4.intValue();

        Map<Integer, Integer> techMap = CityService.instance.getUserEffectMapNew(user);
        techMap.put(techGid, techValue);
        worldUser.setTechEffects(techMap);
        worldUser.update();
        response.result = String.format("用户效果 %s 的值在内存中已经被临时修改为%s, 注意在效果值刷新以后会失效", getTechEffectString(techGid), techValue);
    }

    private List<String> testListEffectBySource2(UserInfo user) {
        List<String> result = Lists.newArrayList();

        Map<String, Map<Integer, Integer>> mapBySource = CityService.instance.getUserEffectMapBySource(user);
        WorldUser worldUser = WorldUserManager.getInstance().getUserWrite(user.getId());
        if (worldUser == null) {
            result.add("没有找到user=" + user.getId() + " 的worlduser记录!");
            return result;
        }

        Map<Integer, Integer> newEffectMap = CityService.instance.getUserEffectMapNew(user);
        if (worldUser.getTechEffects() != null) {
            result.addAll(compareEffects(worldUser.getTechEffects(), newEffectMap));
        }

        Set<Integer> gidSets = new HashSet<Integer>();
        for (Map<Integer, Integer> effectMap : mapBySource.values()) {
            gidSets.addAll(effectMap.keySet());
        }

        for (Integer gid : gidSets) {
            int totalValue = newEffectMap.containsKey(gid) ? newEffectMap.get(gid) : 0;
            result.add("效果 " + getTechEffectString(gid) + "(" + gid + ")最终取值=" + totalValue);
            for (Entry<String, Map<Integer, Integer>> sourceEntry : mapBySource.entrySet()) {
                if (sourceEntry.getValue().containsKey(gid)) {
                    result.add("-----来自 " + sourceEntry.getKey() + " 值=" + sourceEntry.getValue().get(gid));
                }
            }
            result.add("-----------------------------");
        }
        return result;
    }

    private List<String> testListValidNpc4(UserInfo user) {
        List<String> resultList = Lists.newArrayList();
        MapNode cityNode = MapNodeManager.getInstance().getMapNodeRead(user.getCityNodeId());
        if (!cityNode.isCity()) {
            resultList.add("奇怪的问题，用户所在的城市位置非法!");
            return resultList;
        }
        List<NpcNodeInfo> list = NpcService.instance.getStorageManager().getDbTool().getList("select * from npc_node where gid=?",
                new Object[]{GlobalType.mapNpc4.id()}, NpcNodeInfo.class);

        final Map<Long, Float> distanceMap = Maps.newHashMap();
        List<MapNode> validList = Lists.newArrayList();

        for (NpcNodeInfo nodeInfo : list) {
            MapNode node = MapNodeManager.getInstance().getMapNodeRead(nodeInfo.getNodeId());
            if (!node.isNpc4() || !WorldMapRegionManager.instance.isNodeRegionOpen(node.getId())) {
                continue;
            }
            float distance = (float) Math
                    .sqrt(1L * (cityNode.x() - node.x()) * (cityNode.x() - node.x()) + 1L * (cityNode.y() - node.y()) * (cityNode.y() - node.y()));
            distanceMap.put(node.getId(), distance);
            validList.add(node);
        }

        Collections.sort(validList, new Comparator<MapNode>() {

            @Override
            public int compare(MapNode o1, MapNode o2) {
                if (o1.getId() == o2.getId()) {
                    return 0;
                }
                float distance1 = distanceMap.get(o1.getId());
                float distance2 = distanceMap.get(o2.getId());
                if (distance1 < distance2) {
                    return -1;
                } else if (distance1 > distance2) {
                    return 1;
                }
                if (o1.getId() < o2.getId()) {
                    return -1;
                } else {
                    return o1.getId() > o2.getId() ? 1 : 0;
                }
            }
        });
        int count = Math.min(10, validList.size());
        resultList.add("已经找到" + count + "个离玩家最近的合法遗迹!");
        for (int i = 0; i < count; ++i) {
            MapNode node = validList.get(i);
            resultList.add("遗迹坐标 (" + node.x() + "," + node.y() + ")");
        }
        return resultList;
    }


    private String testModifyCityLevel(UserInfo user, int level) {
        if (!BuildingConfManager.getInstance().isLevelValid(GlobalType.cityMajorCity.id(), level)) {
            return "等级非法";
        }

        Building build = CityService.instance.getBuilding(user, GlobalType.cityMajorCity.id());
        int oldLevel = build.getLevel();
        if (build.getStatus() != BuildingStatus.idle) {
            return "为了避免麻烦，只有空闲状态的建筑才能用测试api修改等级";
        }
        build.setLevel(level);
        CityService.instance.update(build);
        WorldStageService.instance.recordCityLevelChange(oldLevel, level);
        CityNode cityNode = (CityNode) MapNodeManager.getInstance().getMapNodeWrite(user.getCityNodeId());
        cityNode.setLevel(level);
        cityNode.update();

        return "城市等级修改成功, 现在的等级是" + new Integer(level + 1);
    }

    private String testModifyWallLevel(UserInfo user, int level) {
        if (!BuildingConfManager.getInstance().isLevelValid(GlobalType.cityWall.id(), level)) {
            return "等级非法";
        }
        Building build = CityService.instance.getBuilding(user, GlobalType.cityWall.id());
        if (build == null) {
            return "没有找到城墙，可能是老用户，请用新用户测试!";
        }
        if (!build.isIdle()) {
            return "为了避免麻烦，只有空闲状态建筑才能修改等级";
        }
        build.setLevel(level);
        CityService.instance.update(build);
        return "城墙等级修改成功，现在的等级是" + new Integer(level + 1);
    }

    private List<String> testResetDefenceTower(UserInfo user) {
        DefenceTowerTech tech = DefenceTowerService.instance.getDefenceTowerTech(user.getId());
        tech.getTechs().clear();
        DefenceTowerService.instance.update(tech);
        List<String> resultList = Lists.newArrayList();
        resultList.add("防御塔已经根据当前等级重置");

        tech = DefenceTowerService.instance.getDefenceTowerTech(user.getId());
        for (Entry<Integer, Integer> entry : tech.getTechs().entrySet()) {
            resultList.add("防御塔 " + entry.getKey() + " 等级为" + new Integer(entry.getValue() + 1));
        }
        return resultList;
    }

    private String testModifyLandBlock(UserInfo user, String gidStr) {
        int gid;
        try {
            gid = Integer.parseInt(gidStr);
        } catch (Exception e) {
            return "开启区域gid=" + gidStr + " 非法";
        }

        UserLandBlock landBlock = UserLandService.instance.findLandblock(user.getId());
        if (landBlock == null) {
            UserLandService.instance.processLogin(user);
        }
        int cityLevel = CityService.instance.getCityLevel(user.getId());
        if (gid == 0) {
            landBlock.setOpenBlocks(LandBlockConfManager.instance.getOpenBlockList(cityLevel));
        } else if (gid == -1) {
            landBlock.getOpenBlocks().clear();
        } else if (!LandBlockConfManager.instance.canOpenBlock(gid, cityLevel)) {
            return "玩家当前等级无法开启区域 " + gid;
        } else if (landBlock.containOpenBlock(gid)) {
            return "玩家早已经开启过等级" + gid + ", 玩家当前已经开启的区域是" + GameUtility.convertListToString(landBlock.getOpenBlocks());
        } else {
            landBlock.addOpenBlock(gid);
        }
        UserLandService.instance.update(landBlock);
        return "玩家开启的区域修改成功，当前已经开启的区域是" + GameUtility.convertListToString(landBlock.getOpenBlocks());
    }

    private List<String> testCreateMultiAccount(String countStr) {
        int count;
        List<String> list = new ArrayList<String>();
        try {
            count = Integer.parseInt(countStr);
        } catch (Exception e) {
            list.add("账号数量错误!");
            return list;
        }
        if (count < 1 || count > 100) {
            list.add("账号数量错误！一次创建账号数不超过100!");
            return list;
        }
        for (int i = 0; i < count; ++i) {
            list.add(testCreateNewAccountLocal());
        }
        return list;
    }

    // 实现算法先从本地随机取一个账号，然后以这个账号作为基准调用sso的createNewUser函数
    protected String testCreateNewAccountLocal() {
        long userId = AccountService.instance.testFindRandomUser();
        UserInfo user = AccountService.instance.getUserInfo(userId);
        UserBindIDCard idcard = UserBindIDCardService.instance.getUserBindIDCard(user.getId());
        int inheritStatus = idcard == null ? 0 : idcard.getBind();
        RPCSSOCreateNewUser.Response response = SSOService.instance.createNewUser(userId, ConstantConfig.server_id, inheritStatus, user.getPi());

        long newUserId = response.userId;
        int serverId = response.serverId;
        return "成功创建新用户:" + ServerUtility.createDefaultUserName(newUserId) + " 服务器:" + serverId;
    }

    //在本机调试的时候这个功能存在问题，推测原因是eclipse在一个http请求里面再向同一个server发http请求会有某种程度的堵塞，具体原因未知
    //这个函数会随机产生deviceId,生成的账号不一定落在本服
    protected String testCreateNewAccount() {
        String ssoHost = ConstantConfig.sso_server_url;
        if (!ssoHost.endsWith("/")) {
            ssoHost += "/";
        }
        //        ssoHost= "106.75.53.116:10801/";
        LoggerService.debug("sso host:" + ssoHost);
        String devcieString = "%s-e8f5-4a8c-a984-f58718e8136b";
        String getServerList = "api2/ssoGetServerList?v=1.0.37&au_k=bb93b5b81-2ea4-4d2f-8e1b-69f116308bf6&dev_id=%s&action=1000&bd_t=2&ch=camel_google_dev";
        String loginUrl = "/login?au_k=%s&lang=1";

        String newDeviceId = String.format(devcieString, GameUtility.getRandomStr(9));
        String newUrl = String.format(getServerList, newDeviceId);
        String res = GameUtility.call(ssoHost, newUrl, new byte[0]);
        Map map = JsonUtils.fromStringToMap(res);
        if (map == null) {
            return "单点返回数据解析失败！ 单点返回:" + res;
        } else {
            long userId;
            String authKey;
            String serverUrl;
            String newLoginUrl;
            try {
                userId = MathUtils.parseLong(String.valueOf(map.get("uid")));
                authKey = String.valueOf(map.get("au_k"));
                newLoginUrl = String.format(loginUrl, authKey);
                serverUrl = (String) map.get("s_h_url");
                if (serverUrl.startsWith("http://")) {
                    serverUrl = serverUrl.substring("http://".length());
                }
            } catch (Exception e) {
                LoggerService.error("", e);
                return "单点返回数据解析失败！单点返回:" + res;
            }
            res = GameUtility.call(serverUrl, newLoginUrl);
            if (StringUtils.isEmpty(res)) {
                return "游戏服务器返回数据为空!";
            }
            try {
                Map loginMap = JsonUtils.fromStringToMap(res);
                Map userInfoMap = (Map) ((Map) ((Map) loginMap.get("commResp")).get("all")).get("user");
                String serverId = userInfoMap.get("server_id").toString();
                String name = userInfoMap.get("nick").toString();
                return "成功创建用户:" + name + " id:" + userId + " 服务器:" + serverId;
            } catch (Exception e) {
                LoggerService.error("", e);
                return "游戏服务器返回数据解析失败！游戏服务器返回:" + res;
            }
        }

    }

    private void testLoadClass(String className, String args) {
        try {
            ClassPathScanningCandidateComponentProvider scanner = new ClassPathScanningCandidateComponentProvider(true);
            scanner.addIncludeFilter(new RegexPatternTypeFilter(Pattern.compile(".*")));
            Set<BeanDefinition> allTestClass = scanner.findCandidateComponents("servertest");
            for (BeanDefinition def : allTestClass) {
                LoggerService.debug("testbean class :{}", def.getBeanClassName());
                if (def.getBeanClassName().indexOf(className) >= 0) {
                    Class<? extends TestUnitInterface> beanClass = (Class<? extends TestUnitInterface>) Class.forName(def.getBeanClassName());
                    TestUnitInterface testInstance = beanClass.newInstance();
                    testInstance.test(args);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw RPCExceptions.unknow();
        }

    }

    public static void testOpenAlliPveWar(long allianceId, int confId) {
        long startTime = Time.nowLong() + Time.Minute;
        long finishTime = startTime + 60 * Time.Minute;
        AllianceRaid raid = new AllianceRaid();
        raid.setAllianceId(allianceId);
        raid.setStartTime(startTime);
        raid.setFinishTime(finishTime);
        raid.setGroupId(confId);
        raid.setStatus(AllianceRaidStatus.waiting);
        AllianceRaidService.instance.create(raid);
    }

    public static void testSet35CityPosition(int startX, int startY) {
        long[] uidArr = new long[]{103168, 103160, 103197, 103280, 103187, 103190, 103195, 103144, 103338, 103282, 103343, 103151, 103250, 103242, 103136, 103170, 103310, 103175, 103311, 103378,
                103235, 103317, 103165, 103186, 103227, 103180, 103147, 103291, 103289, 103294, 103232, 103362, 103179, 103184, 103182};
        for (int x = startX; x < startX + 7 * 2; x++) {
            for (int y = startY; y < startY + 5 * 2; y++) {
                long nodeId = MapNode.toId(x, y);
                LoggerService.debug("x:{},y:{},id:{}", x, y, nodeId);
                MapNode node = MapNodeManager.getInstance().getMapNodeWrite(nodeId);
                if (node != null) {
                    node.delete();
                }
            }
        }

        for (int i = 0; i < uidArr.length; i++) {
            int currentX = startX + (i % 7) * 2;
            int currenty = startY + (i / 7) * 2;
            long uid = uidArr[i];

            UserInfo userInfo = AccountService.instance.getUserInfo(uid);
            CityService.instance.processLogin(userInfo);

            long moveTo = MapNode.toId(currentX, currenty);
            WorldMapManager.instance.testMoveTo(userInfo, CityMoveType.AdvanceMove, moveTo);

            // int level = i + 1;
            // LoggerService.debug("level:{}", level);
            // Building majorCity = CityService.instance.getBuilding(user,
            // GlobalType.cityMajorCity.id());
            // majorCity.setLevel(ConfUtil.getDataLevel(level));
            // CityService.instance.update(majorCity);
        }
    }

    protected void stCountAndReward(Map<Integer, Integer> rewardMap, Map<Integer, Integer> damageCountMap, RandomReward randomReward) {
        for (Integer count : randomReward.randomCountIndex) {
            if (!damageCountMap.containsKey(count)) {
                damageCountMap.put(count, 0);
            }
            damageCountMap.put(count, damageCountMap.get(count) + 1);
        }

        for (Integer rewardIndex : randomReward.randomRewardIndex) {
            if (!rewardMap.containsKey(rewardIndex)) {
                rewardMap.put(rewardIndex, 0);
            }
            rewardMap.put(rewardIndex, rewardMap.get(rewardIndex) + 1);
        }
    }

    @RPCMethodAnnotation(internal = true, auth = false)
    public RPCTestGetDebugIOLog.Response testGetDebugIOLog(RequestContext context, RPCTestGetDebugIOLog.Request request) throws Exception {
        RPCTestGetDebugIOLog.Response response = new RPCTestGetDebugIOLog.Response();
        response.items = new ArrayList<ViewDebugIOItem>();
        long userId = getUserIdAllServer(request.name);
        if (userId == 0) {
            return response;
        }
        int count = request.count != null && request.count > 0 ? request.count : 100;
        List<IODebugItem> items = IODebugLogger.instance.getIODebugItem(userId, count);
        for (IODebugItem item : items) {
            ViewDebugIOItem viewItem = new ViewDebugIOItem();
            viewItem.action = item.getAction() + "(" + item.getActionId() + ")";
            viewItem.createTime = new SimpleDateFormat("HH:mm:ss.SSS").format(item.getCreateTime());
            viewItem.error = item.getErrorName() + "(" + item.getErrorId() + ")";
            viewItem.ioType = item.getIoType() == 0 ? "客户端请求" : "服务器返回";
            viewItem.userId = item.getUserId();
            viewItem.message = item.getData();
            viewItem.userId = item.getUserId();
            response.items.add(viewItem);
        }
        return response;
    }

    private long getUserIdAllServer(String name) {
        UserInfo user = parseUserInfo(name);
        if (user != null) {
            return user.getId();
        }
        try {
            long userId = Long.parseLong(name);
            return userId;
        } catch (Exception e) {

        }
        JdbcTemplate ssoTemplate = ItemService.instance.getStorageManager().getMysqlStorageProvider().getSsoJdbcTemplate();
        try {
            long userId = ssoTemplate.queryForLong("select id from user_account where name=?", new Object[]{name});
            return userId;
        } catch (Exception e) {
            return 0;
        }
    }

    private UserInfo parseUserInfo(String name) {
        if (StringUtils.isEmpty(name)) {
            return null;
        }
        try {
            name = name.trim();
            long userId = Long.parseLong(name);
            UserInfo user = AccountService.instance.getUserInfo(userId);
            if (user == null) {
                return AccountService.instance.getUserByName(name);
            } else {
                return user;
            }
        } catch (Exception e) {
            return AccountService.instance.getUserByName(name);
        }
    }
    
    @RPCMethodAnnotation(internal = true)
    public RPCTestGetConf.Response getConf(RequestContext context, RPCTestGetConf.Request request) {
        RPCTestGetConf.Response response = new RPCTestGetConf.Response();
        Conf conf = ConfigManager.getInstance().getConf();
        response.conf = conf;
        return response;
    }

    @RPCMethodAnnotation(internal = true, auth = false)
    public RPCTestLogin.Response testLogin(RequestContext context, RPCTestLogin.Request request) throws Exception {
        UserInfo user = parseUserInfo(request.userName);
        if (user == null) {
            RPCTestLogin.Response response = new RPCTestLogin.Response();
            response.message = "找不到用户数据!";
            return response;
        } else {
            // 因为RPCTestLogin.Response从RPCLogin.Response继承，两者msgpack的二进制格式是一样的，所以可以通过这种方式来操作
            RPCLogin.Response loginResponse = AccountHandler.login(context, request, user, new HashMap<String, Object>());
            byte[] data = MyMessagePack.getInstance().write(loginResponse);
            return MyMessagePack.getInstance().read(data, RPCTestLogin.Response.class);
        }
    }

    @RPCMethodAnnotation(internal = true, auth = false)
    public RPCTestGiveReward.Response testGiveReward(RequestContext context, RPCTestGiveReward.Request request) throws Exception {
        UserInfo user = parseUserInfo(request.userName);
        RPCTestGiveReward.Response response = new RPCTestGiveReward.Response();
        if (user == null) {
            response.message = "找不到用户数据!";
        } else {
            Integer gid = null;
            if (request.selectGid == 0) {
                gid = request.gid;
            } else {
                gid = request.selectGid;
            }
            if (gid == null) {
                response.message = "自定义gid不能为空";
            } else {
                int level = ConfUtil.getDataLevel(request.level);
                if (GlobalType.isWarrior(gid)) {
                    if (WarriorConfManager.getInstance().getWarriorConf(gid) == null) {
                        response.message = "没有找到 " + gid + " 的兵种配置数据!";
                    } else {
                        Map<Integer, Integer> addSoldiers = new HashMap<Integer, Integer>();
                        addSoldiers.put(gid, request.count);
                        ArmyService.instance.addSoldiers(user, addSoldiers, "testAdd");
                    }
                } else if (GlobalType.isIconBoxSkin(gid)) {
                    if (gid == GlobalType.itemIconBoxEffect1.getId()) {
                        AbsIconBoxSkinProcessor processor = new IconBoxEffect1Processor();
                        processor.useWithoutWear(user.getId(), processor.type().getId(), level, 1);
                        RewardLog rewardLog = new RewardLog(processor.type().getId(), level, 1);
                        rewardLog.setLogName("world_boss_rank_buff_test");
                        RequestContext.addRewardLog(user.getId(), rewardLog);
                        Mails.sendRankIconBoxMail(user.getId(), ActivityType.WorldBoss.id(), 999, gid);
                    }
                } else {
                    /*ItemConf.ItemLevelConf levelConf = ItemConfManager.getInstance().getItemLevelConf(gid, level);
                    if (levelConf == null) {
                        response.message = "发放的奖励在道具信息表中不存在,请确认是不是正确:gid=" + gid + ", level=" + request.level;
                        return response;
                    }*/
                    RewardService.getInstance().giveReward(user, gid, request.count, level);
                }
                response.message = "发奖励成功!";
            }
        }
        return response;
    }

    @RPCMethodAnnotation(internal = true, auth = false)
    public RPCTestRefugee.Response testRefugee(RequestContext context, RPCTestRefugee.Request request) throws Exception {
        UserInfo user = parseUserInfo(request.userName);
        RPCTestRefugee.Response response = new RPCTestRefugee.Response();
        response.responseList = Lists.newArrayList();
        if (user == null) {
            response.message = "没有找到用户信息!";
            return response;
        }
        UserRefugee refugee = RefugeeService.instance.findRefugee(user.getId());
        if (request.mtype.equals("attack")) {
            List<String> oldEffectMsg = this.testListEffect(user);
            int oldCount = refugee.getCount();
            int lossCount = RefugeeService.instance.processCityAttack(user);
            int newCount = refugee.getCount();
            List<String> newEffectMsg = this.testListEffect(user);

            response.responseList.add("攻击前难民数" + oldCount);
            response.responseList.add("攻击后难民数" + newCount);
            response.responseList.add("攻击损失的难民数" + lossCount);
            response.responseList.add("当天已经损失的难民总数" + refugee.getLossCount());

            response.responseList.add("");
            response.responseList.add("攻击前的效果值列表");
            response.responseList.addAll(oldEffectMsg);

            response.responseList.add("");
            response.responseList.add("攻击后的效果值列表");
            response.responseList.addAll(newEffectMsg);
        } else if (request.mtype.equals("modifyLossCount")) {
            refugee.setLossCount(request.count);
            RefugeeService.instance.update(refugee);
            response.message = "操作成功，当天已经损失的难民数量为" + refugee.getLossCount();
        }
        return response;
    }

    @RPCMethodAnnotation(internal = true, auth = false)
    public RPCTestAllianceBuilding.Response testAllianceBuilding(RequestContext context, RPCTestAllianceBuilding.Request request) throws Exception {
        RPCTestAllianceBuilding.Response response = new RPCTestAllianceBuilding.Response();
        if (request.x == null || request.y == null) {
            response.message = "坐标输入有错误！";
            return response;
        }
        long id = MapNode.toId(request.x, request.y);
        MapNode node = MapNodeManager.getInstance().getMapNodeRead(id);
        if (node.isEmpty() || !(node instanceof AllianceMapNode)) {
            response.message = "坐标不是联盟节点";
        }
        AllianceMapNode allianceMapNode = (AllianceMapNode) node;
        AllianceBuildingInfo building = AllianceBuildingService.instance.getAllianceBuilding(allianceMapNode.getAllianceId(), allianceMapNode.getBuildingId());
        if (request.mtype.equals("damageBuilding")) {
            int power = request.power != null ? request.power : 0;
            AllianceBuildingService.instance.damage(building, power);
            response.message = "建筑 " + GlobalType.get(building.getGid()).toString() + " 收到 " + power + "攻击！";
        } else if (request.mtype.equals("resetBuildingHp")) {
            int hp = request.hp != null ? request.hp : 0;
            building.testSetBuildingHp(hp);
            AllianceBuildingService.instance.update(building);
            AllianceBuildingService.instance.refreshAllianceNodeHpInfo(building);
            response.message = "建筑 " + GlobalType.get(building.getGid()).toString() + " 血量被设置为 " + hp + " ,其他状态不变!";
        }
        return response;
    }

    @RPCMethodAnnotation(internal = true, auth = false)
    public RPCTestAlliance.Response testAlliance(RequestContext context, RPCTestAlliance.Request request) throws Exception {
        UserInfo user = parseUserInfo(request.userName);

        RPCTestAlliance.Response response = new RPCTestAlliance.Response();
        response.responseList = Lists.newArrayList();
        if (user == null) {
            response.message = "没有找到用户信息!";
            return response;
        } else if (!user.hasAlliance()) {
            response.message = "玩家没有联盟!";
            return response;
        }

        if (request.mtype.equals("changeAllianceTech")) {
            AllianceTechConf conf = ConfigManager.getInstance().getAllianceTechConfMap().get(request.gid);
            if (conf == null) {
                response.message = "没有找到对应联盟科技信息";
                return response;
            }
            AllianceTech tech = AllianceTechService.instance.getAllianceTech(user.getAllianceId(), request.gid);
            if (tech == null) {
                tech = AllianceTechService.instance.createAllianceTech(user.getAllianceId(), request.gid);
            }
            if (request.level != null) {
                int level = request.level == 0 ? AllianceTech.NOT_OPEN : ConfUtil.getDataLevel(request.level);
                if (level == AllianceTech.NOT_OPEN) {
                    tech.setLevel(level);
                } else {
                    AllianceTechLevelConf levelConf = conf.getLevelConf(level);
                    if (levelConf == null) {
                        response.message = "联盟科技等级错误";
                        return response;
                    }
                    tech.setLevel(level);
                }
            }
            if (request.xp != null) {
                if (request.xp == 0) {
                    tech.setXp(request.xp);
                } else {
                    AllianceTechLevelConf levelConf = conf.getLevelConf(tech.getLevel() + 1);
                    if (levelConf == null) {
                        response.message = "联盟科技xp设置错误,已经是最高等级了，xp只能为0";
                        return response;
                    }
                    if (request.xp >= levelConf.getXp()) {
                        response.message = "联盟科技xp设置错误";
                        return response;
                    }
                    tech.setXp(request.xp);
                }
            }
            AllianceTechService.instance.update(tech);
            response.message = "联盟科技 " + tech.getGid() + " 新等级:" + (tech.getLevel() + 1) + " 新xp:" + tech.getXp();
        } else if (request.mtype.equals("changeAllianceCityLevel")) {
            AllianceBuildingInfo building = AllianceBuildingService.instance.getAllianceBuilding(user.getAllianceId(), GlobalType.mapAllianceCity);
            if (building == null) {
                response.message = "联盟还没有建联盟主殿!";
                return response;
            }
            AllianceBuildingConf conf = AllianceBuildingConfManager.getInstance().getAllianceBuildingConf(building.getGid());
            int level = ConfUtil.getDataLevel(request.level);
            if (level > conf.getMaxLevel()) {
                response.message = "超过了建筑等级最大值!";
                return response;
            }
            building.setLevel(level);
            AllianceBuildingService.instance.update(building);
            AllianceMapNode mapNode = (AllianceMapNode) MapNodeManager.getInstance().getMapNodeWrite(building.getNodeId());
            mapNode.setLevel(building.getLevel());
            mapNode.update();
            if (AllianceBuildingConfManager.getInstance().isEffectBuilding(building.getGid())) {
                AllianceTechService.instance.refreshAllianceEffects(building.getAllianceId());
            }
            response.message = "联盟主殿等级已经修改成 " + request.level;
        } else if (request.mtype.equals("clearAllianceBuildingRebuildCD")) {
            List<AllianceBuildingInfo> buildings = AllianceBuildingService.instance.getAllianceBuildings(user.getAllianceId());
            int now = Time.nowInt();
            int count = 0;
            for (AllianceBuildingInfo b : buildings) {
                if (b.getRebuildCdFinishTime() > now) {
                    b.setRebuildCdFinishTime(now);
                    AllianceBuildingService.instance.update(b);
                    count++;
                }
            }
            response.message = count + " 个联盟建筑重建CD已经被重置!";
        }
        return response;
    }

    private Date parseTime(String dateStr) {
        try {
            return new SimpleDateFormat("yyyy.MM.dd HH:mm:ss").parse(dateStr);
        } catch (Exception e) {
            return null;
        }
    }

    @RPCMethodAnnotation(internal = true, auth = false)
    public RPCTestWorldStage.Response testWorldStage(RequestContext context, RPCTestWorldStage.Request request) throws Exception {
        RPCTestWorldStage.Response response = new RPCTestWorldStage.Response();
        if (request.mtype.equals("modifyWorldStage")) {
            int stage = ConfUtil.getDataLevel(request.worldStage);
            WorldStageConf conf = ConfigManager.getInstance().getWorldStageConf(stage);
            if (conf == null) {
                response.message = "没有找到世界阶段 " + (request.worldStage) + " 的配置";
                return response;
            }
            WorldStage worldStage = WorldStageManager.getInstance().getStageWrite();
            int oldStageLevel = worldStage.getStageLevel();
            StageInfo stageInfo = null;
            if (worldStage.getStageId() == 0) {
                stageInfo = WorldStageService.instance.createFirstStage(Time.nowInt());
            } else {
                stageInfo = WorldStageService.instance.findStage(worldStage.getStageId());
            }
            if (stageInfo == null) {
                response.message = "内部错误，没有找到stageInfo的数据!";
                return response;
            }
//            Date beginFinishTime = parseTime(request.beginFinishTime);
//            if (beginFinishTime == null) {
//                response.message = "开始结束时间输入错误!";
//                return response;
//            }

            Date forceFinishTime = parseTime(request.forceFinishTime);
            if (forceFinishTime == null) {
                response.message = "强制结束时间输入错误";
                return response;
            }
            stageInfo.setStageLevel(stage);
            if (stage == 3) {
                stageInfo.setBeginFinishTime(0);
                stageInfo.setForceFinishTime(0);
            } else {
                stageInfo.setBeginFinishTime(Time.nowInt());
                stageInfo.setForceFinishTime((int) (forceFinishTime.getTime() / 1000));
            }

            WorldStageService.instance.update(stageInfo);
            WorldStageManager.getInstance().fillData(worldStage, stageInfo);
            worldStage.update();
            int newStageLevel = worldStage.getStageLevel();
            WorldStageService.instance.onStageChange(worldStage, oldStageLevel != newStageLevel);
            response.message = "操作成功!";

        } else if (request.mtype.equals("changeWorldMissionProgress")) {
            WorldMission mission = WorldMissionManager.getInstance().getWorldMissionRead(request.gid);
            if (mission != null) {
                WorldStageService.instance.changeWorldMission(mission.getId(), request.currentNum, false);
                WorldMissionInfo info = WorldStageService.instance.findWorldMission(request.gid);
                if (info.getCurrentNum() < info.getTarget1()) {
                    info.setTarget1FinishTime(0);
                }
                if (info.getCurrentNum() < info.getTarget2()) {
                    info.setTarget2FinishTime(0);
                }
                if (info.getCurrentNum() < info.getTarget3()) {
                    info.setTarget3FinishTime(0);
                }
                if (info.getCurrentNum() < info.getTarget4()) {
                    info.setTarget4FinishTime(0);
                }
                if (info.getCurrentNum() < info.getTarget5()) {
                    info.setTarget5FinishTime(0);
                }
                WorldStageService.instance.update(info);

                mission = WorldMissionManager.getInstance().getWorldMissionWrite(request.gid);
                mission.fillData(info);
                mission.update();
                
                response.message = "操作成功!";
            } else {
                response.message = "没有找到编号为 " + request.gid + " 的世界任务!";
            }
        } else if (request.mtype.equals("refreshAllMonster")) {
            ScheduleEventManager.instance.submit(new MonsterNodeRefreshTask(Time.nowLong(), 0, null));
            response.message = "操作成功!完整刷新一次需要5-10分钟";
        } else if (request.mtype.equals("refreshAllNormalResource")) {
            ScheduleEventManager.instance.submit(new ResourceNodeRefreshTask(Time.nowLong(), 0));
            response.message = "操作成功!完整刷新一次需要5-10分钟";
        } else if (request.mtype.equals("refreshAllSuperResource")) {
            ScheduleEventManager.instance.submit(new SuperResourceNodeRefreshTask(Time.nowLong(), 0));
            response.message = "操作成功!完整刷新一次需要1分钟左右";
        } else if (request.mtype.equals("refreshAllActMonster")) {
            ScheduleEventManager.instance.submit(new ActMonsterNodeRefreshTask(Time.nowLong(), 0));
            response.message = "操作成功!完整刷新一次需要1分钟左右";
        } else if (request.mtype.equals("refreshAllBuffBuilding")) {
            ScheduleEventManager.instance.submit(new BuffBuildingNodeRefreshTask(Time.nowLong(), 0));
            response.message = "操作成功!完整刷新一次需要1分钟左右";
        } else if (request.mtype.equals("refreshAllNpc4Node")) {
            List<Integer> npc4GidList = new ArrayList<Integer>();
            npc4GidList.add(GlobalType.mapNpc4.id());
            ScheduleEventManager.instance.submit(new MonsterNodeRefreshTask(Time.nowLong(), 0, npc4GidList));
            response.message = "操作成功!完整刷新一次需要1分钟左右";
        } else if (request.mtype.equals("resetWorldMissionRewarded")) {
            UserInfo user = AccountService.instance.getUserInfo(request.userId);
            if (user == null) {
                response.message = "没有找到userId= " + request.userId + " 的玩家!";
                return response;
            }
            WorldMissionInfo info = WorldStageService.instance.findWorldMission(request.gid);
            if (info == null) {
                response.message = "没有找到编号为 " + request.gid + " 的世界任务!";
                return response;
            }
            UserWorldMission uwm = WorldStageService.instance.findOrCreateUserWorldMissionForTest(request.userId, request.gid);
            uwm.setTarget1Rewarded(false);
            uwm.setTarget2Rewarded(false);
            uwm.setTarget3Rewarded(false);
            uwm.setTarget4Rewarded(false);
            uwm.setTarget5Rewarded(false);
            WorldStageService.instance.update(uwm);
            response.message = "userId=" + request.userId+" gid="+request.gid + " 的世界任务领奖状态已重置";
        } else {
            response.message = "错误的命令类型";
        }
        return response;
    }

    @RPCMethodAnnotation(internal = true, auth = false)
    public RPCTestMail.Response testMail(RequestContext context, RPCTestMail.Request request) throws Exception {
        UserInfo user = parseUserInfo(request.userName);
        RPCTestMail.Response response = new RPCTestMail.Response();
        if (user == null) {
            response.message = "没有找到用户信息!";
            return response;
        }

        if (request.mtype.equals("viewSingleMail")) {
            List<MailCo> mailCos = MailService.instance.findByOwnerId(MailCo.class, user.getId());
            boolean find = false;
            List<Long> excludeIds = new ArrayList<Long>();
            for (MailCo co : mailCos) {
                if (co.getId() == request.mailId) {
                    find = true;
                } else {
                    excludeIds.add(co.getId());
                }
            }
            if (find) {
                response.mails = MailService.instance.getValidMailViewList(user, request.mailId - 1, excludeIds);
                response.message = "操作成功，找到玩家邮件!";
            } else {
                response.message = "用户 " + user.getName() + " 没有找到邮件" + request.mailId;
            }
        } else if (request.mtype.equals("viewLastMails")) {
            response.mails = MailService.instance.getValidMailViewList(user, 0, null);
            response.message = "找到玩家最近的" + response.mails.size() + "封邮件!";
        } else if (request.mtype.equals("sendPaymentDuplicateMail")) {
            Mails.sendDuplicatePaymentMail(user, 1000);
        } else {
            response.message = "没有定义的方法类型";
        }
        return response;
    }

    @RPCMethodAnnotation(internal = true, auth = false)
    public RPCTestRecruitHero.Response testRecruitHero(RequestContext context, RPCTestRecruitHero.Request request) throws Exception {
        UserInfo user = parseUserInfo(request.userName);

        RPCTestRecruitHero.Response response = new RPCTestRecruitHero.Response();
        response.responseList = Lists.newArrayList();
        if (user == null) {
            response.message = "没有找到用户信息!";
            return response;
        }

        HeroRecruit recruit = HeroService.instance.getHeroRecruit(user.getId());
        if (request.mtype.equals("viewUser")) {
            response.responseList.add("当天已经使用的免费次数:" + recruit.getDailyFreeCommonCount());
            response.responseList.add("总普通抽取次数:" + recruit.getTotalCommonCount());
            response.responseList.add("总高级抽取次数:" + recruit.getTotalSeniorCount());
            response.responseList.add("抽奖参数C:" + recruit.getParamC());
            response.responseList.add("抽奖次数D:" + recruit.getParamD());
            response.responseList.add("抽奖参数E:" + recruit.getParamE());
        } else if (request.mtype.equals("modifyUser")) {
            if (request.dailyFreeCommonCount != null) {
                recruit.setDailyFreeCommonCount(request.dailyFreeCommonCount);
            }
            if (request.totalCommonCount != null) {
                recruit.setTotalCommonCount(request.totalCommonCount);
            }
            if (request.totalSeniorCount != null) {
                recruit.setTotalSeniorCount(request.totalSeniorCount);
            }
            if (request.paramC != null) {
                recruit.setParamC(request.paramC);
            }
            if (request.paramD != null) {
                recruit.setParamD(request.paramD);
            }
            if (request.paramE != null) {
                recruit.setParamE(request.paramE);
            }
            HeroService.instance.updateHeroRecruit(recruit);

            response.responseList.add("玩家" + user.getName() + "新的参数如下:");
            response.responseList.add("当天已经使用的免费次数:" + recruit.getDailyFreeCommonCount());
            response.responseList.add("总普通抽取次数:" + recruit.getTotalCommonCount());
            response.responseList.add("总高级抽取次数:" + recruit.getTotalSeniorCount());
            response.responseList.add("抽奖参数C:" + recruit.getParamC());
            response.responseList.add("抽奖次数D:" + recruit.getParamD());
            response.responseList.add("抽奖参数E:" + recruit.getParamE());

        } else if (request.mtype.equals("viewResult")) {
            if (request.count < 1) {
                response.message = "招聘次数必须大于0!";
                return response;
            }
            boolean commonRecruit = request.recruitType.equals("common");
            response.responseList.add("用户 " + user.getName() + " 进行 " + request.count + " 次 " + (commonRecruit ? "普通招聘" : "高级招聘") + " 结果列表");
            testGiveRecruitHeroReward(user, recruit, commonRecruit, request.count);
            response.responseList.addAll(testCreateHeroRecruitResultList(user, commonRecruit, recruit, request.count));
        } else if (request.mtype.equals("viewResultStat")) {
            if (request.count < 1) {
                response.message = "招聘次数必须大于0!";
                return response;
            }
            boolean commonRecruit = request.recruitType.equals("common");
            response.responseList.add("用户 " + user.getName() + " 进行 " + request.count + " 次 " + (commonRecruit ? "普通招聘" : "高级招聘") + " 结果统计");
            testGiveRecruitHeroReward(user, recruit, commonRecruit, request.count);
            response.responseList.addAll(testCreateHeroRecruitResultStat(user, commonRecruit, recruit, request.count));
        } else {
            response.message = "未定义的操作方法!";
            return response;
        }
        response.message = "操作成功!";
        return response;
    }

    private void testGiveRecruitHeroReward(UserInfo user, HeroRecruit recruit, boolean commonRecruit, int count) {
        int itemGid = commonRecruit ? GlobalType.itemHeroCommonRecruit.id() : GlobalType.itemHeroSeniorRecruit.id();
        RewardService.getInstance().giveReward(user, itemGid, count, 0);
    }

    private List<String> testCreateHeroRecruitResultList(UserInfo user, boolean commonRecruit, HeroRecruit recruit, int count) {
        int index = commonRecruit ? recruit.getTotalCommonCount() : recruit.getTotalSeniorCount();
        List<String> list = new ArrayList<String>();
        for (int i = 0; i < count; ++i) {
            HeroRecruitConf conf = HeroService.instance.recruitReturnConf(user, commonRecruit, 1).get(0);
            index++;
            String message = "第" + index + "次抽奖 " + conf.toDebugMsg(commonRecruit);
            if (!commonRecruit) {
                message += " 参数C:" + recruit.getParamC() + " 参数D:" + recruit.getParamD() + " 参数E:" + recruit.getParamE();
            }
            list.add(message);
        }
        return list;
    }

    private List<String> testCreateHeroRecruitResultStat(UserInfo user, boolean commonRecruit, HeroRecruit recruit, int count) {
        Map<HeroRecruitConf, Integer> map = new HashMap<HeroRecruitConf, Integer>();

        for (int i = 0; i < count; ++i) {
            HeroRecruitConf conf = HeroService.instance.recruitReturnConf(user, commonRecruit, 1).get(0);
            Integer confCount = map.get(conf);
            map.put(conf, confCount != null ? confCount + 1 : 1);
        }
        List<Entry<HeroRecruitConf, Integer>> entryList = new ArrayList<Map.Entry<HeroRecruitConf, Integer>>();
        entryList.addAll(map.entrySet());
        Collections.sort(entryList, new Comparator<Entry<HeroRecruitConf, Integer>>() {
            @Override
            public int compare(Entry<HeroRecruitConf, Integer> o1, Entry<HeroRecruitConf, Integer> o2) {
                if (o1.getValue() > o2.getValue()) {
                    return -1;
                } else if (o1.getValue() < o2.getValue()) {
                    return 1;
                } else if (o1.getKey().getId() < o2.getKey().getId()) {
                    return -1;
                } else if (o1.getKey().getId() > o2.getKey().getId()) {
                    return 1;
                }
                return 0;
            }
        });
        List<String> list = new ArrayList<String>();
        NumberFormat format = NumberFormat.getPercentInstance();
        format.setMinimumFractionDigits(2);
        for (Entry<HeroRecruitConf, Integer> entry : entryList) {
            list.add("次数:" + entry.getValue() + " 百分比:" + format.format(entry.getValue() * 1.0f / count) + " " + entry.getKey().toDebugMsg(commonRecruit));
        }
        return list;
    }

    @RPCMethodAnnotation(internal = true, auth = false)
    public RPCTestCycleGroup.Response testCycleGroup(RequestContext context, RPCTestCycleGroup.Request request) throws Exception {
        RPCTestCycleGroup.Response response = new RPCTestCycleGroup.Response();

        CycleGroupRankActivityConf conf = CycleGroupRankActManager.instance.getCurrentActivity();
        if (conf == null) {
            response.result = "没有找到大循环活动配置";
            return response;
        }

        ActivityState cycleActivityData = ActivityService.instance.getActivityStatus(conf.getActivityState().getActivityId());
        int nextMonday = CycleGroupRankActManager.instance.getNextMonday(Time.nowInt());
        if (request.currentState == 1) {
            if (!conf.isGroupValid()) {
                cycleActivityData.setStartTime(nextMonday - 7 * 24 * 3600);
                LoggerService.debug("CycleGroupRankActManager test change start time=" + cycleActivityData.getStartTime());
            }
            if (request.openNew == 1) {
                cycleActivityData.setValue1(cycleActivityData.getValue1() + 1);
            }

            if (request.changeOrder == 1) {
                int[] orderArray = new int[]{request.v1, request.v2, request.v3, request.v4, request.v5};
                List<Integer> orders = Lists.newArrayList();
                for (int id : orderArray) {
                    if (orders.contains(new Integer(id))) {
                        response.result = "大循环活动有重复，无法修改!";
                        return response;
                    } else {
                        orders.add(id);
                    }
                }
                cycleActivityData.setCycleGroupTaskIds(orders);
            }
            response.result = "成功修改正在进行的大循环活动状态";
        } else {
            cycleActivityData.setStartTime(nextMonday);
            cycleActivityData.setValue1(cycleActivityData.getValue1() + 1);
            response.result = "已经把大循环活动推迟到下周";
            LoggerService.debug("CycleGroupRankActManager test change start time=" + cycleActivityData.getStartTime());
        }

        ActivityService.instance.update(cycleActivityData);
        CycleGroupRankActManager.instance.checkStatus();
        return response;
    }

    private String testEndSuperCycleSpaceWar(SuperCycleWar currentWar) {
        long timeNow = Time.nowLong();
        if (timeNow > currentWar.getKillEndTime()) {
            return "大循环配套的时空活动早已经结束!";
        } else if (timeNow < currentWar.getKillStartTime()) {
            // 还没有开始的时空直接删除
            List<SpaceWar> wars = SpaceWarDbToolManager.instance.findAllWar();
            for (int i = wars.size() - 1; i >= 0; --i) {
                SpaceWar spaceWar = wars.get(i);
                if (spaceWar.getStartTime() == currentWar.getKillStartTime() && spaceWar.getFinishTime() == currentWar.getKillEndTime()) {
                    SpaceWarDbToolManager.instance.getDbTool().delete(spaceWar);
                    return "大循环配套的时空活动还没有开始,已经被直接删除!";
                }
            }

            return "大循环配套的时空活动还没有开始,但是没有找到对应记录!";
        } else {
            SpaceWar spaceWar = SpaceWarService.instance.getCurrentWar();
            if (spaceWar == null) {
                return "大循环配套的时空活动正在进行，但是没有发现数据!";
            } else {
                spaceWar.setFinishTime(timeNow);
                SpaceWarDbToolManager.instance.getDbTool().update(spaceWar);
                return "大循环配套的时空活动正在进行,id=" + spaceWar.getId() + ", 已经手动结束,需要耐心等待几分钟!";
            }
        }
    }

    private String testEndSuperCycleCarnivalWar(SuperCycleWar currentWar) {
        long timeNow = Time.nowLong();
        if (timeNow > currentWar.getCarnival1EndTime()) {
            return "大循环配套的激战活动早已经结束!";
        } else if (timeNow < currentWar.getCarnival1StartTime()) {
            // 还没有开始的激战活动直接删除

            //相当于按照warId做了排序
            List<SuperCarnivalWar> carnivalWars = new ArrayList<>(new TreeMap<Long, SuperCarnivalWar>(SuperCarnivalService.instance.getWarMap()).values());
            for (int i = carnivalWars.size() - 1; i >= 0; --i) {
                SuperCarnivalWar carnivalWar = carnivalWars.get(i);
                if (carnivalWar.getStartTime() == currentWar.getCarnival1StartTime() && carnivalWar.getFinishTime() == currentWar.getCarnival1EndTime()) {
                    SuperCarnivalDbToolManager.instance.getWriteDbTool().delete(carnivalWar);
                    for (SuperCarnivalWarRealm realm : SuperCarnivalDbToolManager.instance.findCarnivalWarRealm(carnivalWar.getId()).values()) {
                        SuperCarnivalDbToolManager.instance.getWriteDbTool().delete(realm);
                    }
                    return "大循环配套的激战还没有开始,已经被直接删除!";
                }
            }
            return "大循环配套的激战活动还没有开始,但是没有找到对应记录!";
        } else {
            SuperCarnivalWar carnivalWar = SuperCarnivalService.instance.getCurrentWar();

            if (carnivalWar == null) {
                return "大循环配套的激战活动正在进行，但是没有发现数据!";
            } else {
                carnivalWar.setFinishTime(timeNow);
                SuperCarnivalDbToolManager.instance.getWriteDbTool().update(carnivalWar);
                return "大循环配套的激战活动正在进行,id=" + carnivalWar.getId() + ", 已经手动结束,需要耐心等待几分钟!";
            }
        }
    }


    private void testFinishSuperCycle(Response response) {
        SuperCycleWar currentWar = SuperCycleService.instance.getCurrentWar();
        if (currentWar == null) {
            response.result = "当前不存在超级大循环，无法结束!";
            return;
        }

        SuperCycleTime cycleTime = SuperCycleService.instance.getCycleTime();
        if (cycleTime == null) {
            response.result = "没有找到SuperCycleTime信息，麻烦先进行创建!";
            return;
        }

        List<Integer> serverIds = new ArrayList<>();
        for (SuperCycleWarRealm realm : currentWar.getRealmMap().values()) {
            serverIds.add(realm.getServerId());
        }
        response.resultList = new ArrayList<>();
        SuperCycleGroup groupType = SuperCycleGroup.getGroup(currentWar);
        switch (groupType) {
        case SpaceWar:
            response.resultList.add(testEndSuperCycleSpaceWar(currentWar));
            break;
        case CarnivalWar:
            response.resultList.add(testEndSuperCycleCarnivalWar(currentWar));
            break;
        case NormalWar:
            break;
        default:
            response.result = "不支持的超杰大循环类型 " + groupType + ", 无法结束!";
            return;
        }
        currentWar.setWeekStartTime(currentWar.getWeekStartTime() - Time.Week);
        currentWar.setPowerStartTime(currentWar.getPowerStartTime() - Time.Week);
        currentWar.setPowerEndTime(currentWar.getPowerEndTime() - Time.Week);
        currentWar.setRecruitStartTime(currentWar.getRecruitStartTime() - Time.Week);
        currentWar.setRecruitEndTime(currentWar.getRecruitEndTime() - Time.Week);
        currentWar.setFarmStartTime(currentWar.getFarmStartTime() - Time.Week);
        currentWar.setFarmEndTime(currentWar.getFarmEndTime() - Time.Week);
        currentWar.setNpcStartTime(currentWar.getNpcStartTime() - Time.Week);
        currentWar.setNpcEndTime(currentWar.getNpcEndTime() - Time.Week);
        if (currentWar.getKillStartTime() > 0) {
            currentWar.setKillStartTime(currentWar.getKillStartTime() - Time.Week);
            currentWar.setKillEndTime(currentWar.getKillEndTime() - Time.Week);
        }
        if (currentWar.getCarnival1StartTime() > 0) {
            currentWar.setCarnival1StartTime(currentWar.getCarnival1StartTime() - Time.Week);
            currentWar.setCarnival1EndTime(currentWar.getCarnival1EndTime() - Time.Week);
        }
        SuperCycleDbToolManager.instance.getWriteDbTool().update(currentWar);
        SuperCycleDbToolManager.instance.getWriteDbTool().getJdbcTemplate().update(
                "update " + SuperCycleTime.EntryTableName + " set next_time= ? where server_id in (" + StringUtils.join(serverIds, ",") + ")",
                new Object[] { Time.Second * CycleGroupRankActManager.instance.getNextMonday(Time.nowInt()) });
        response.resultList.add("已经把超级大循环 war=" + currentWar.getId() + " 所有时间都设置为上一周,正常情况下该大循环会在几分钟之内结束并发送获奖邮件，请耐心等待!");
    }

    @RPCMethodAnnotation(internal = true, auth = false)
    public RPCTestSuperCycleGroup.Response testSuperCycleGroup(RequestContext context, RPCTestSuperCycleGroup.Request request) throws Exception {
        RPCTestSuperCycleGroup.Response response = new RPCTestSuperCycleGroup.Response();
        SuperCycleTime cycleTime = SuperCycleService.instance.getCycleTime();
        if (cycleTime == null) {
            response.result = "没有找到SuperCycleTime信息，麻烦先进行创建!";
            return response;
        }
        long monday = Time.mondayOfCurrentWeek(Time.nowLong());

        SuperCycleGroup superCycleGroup = IdEnum.get(SuperCycleGroup.class, request.superCycleType);
        List<Integer> servers = GameUtility.convertStringToList(request.servers, Integer.class);
        SuperCycleWar currentWar = SuperCycleService.instance.getCurrentWar();
        long oldKillStartTime = currentWar != null ? currentWar.getKillStartTime() : 0;
        long oldKillEndTime = currentWar != null ? currentWar.getKillEndTime() : 0;
        long oldCarnivalStartTime = currentWar != null ? currentWar.getCarnival1StartTime() : 0;
        long oldCarnivalEndTime = currentWar != null ? currentWar.getCarnival1EndTime() : 0;
        boolean crossWar = superCycleGroup == SuperCycleGroup.SpaceWar || superCycleGroup == SuperCycleGroup.CarnivalWar;
        int enemyServerId = 0;
        if (request.openNew == 1) {
            if (currentWar != null) {
                response.result = "本周已经有超级大循环配置了，麻烦关闭以后，等5分钟再开始新的!";
                return response;
            }
        } else {
            if (currentWar == null) {
                response.result = "本周没有超级大循环配置，无法调整顺序!";
                return response;
            }
            if (SuperCycleGroup.getGroup(currentWar) != superCycleGroup) {
                response.result = "修改大循环子活动顺序无法改变活动类型(例如非跨服不能改成跨服,激战不能改成时空等等)!请关闭当前大循环以后开启新的大循环";
                return response;
            }
        }
        cycleTime.setNextTime(monday);
        if (crossWar) {
            if (servers.size() != 2 || !servers.contains(ConstantConfig.server_id)) {
                response.result = "选择跨服模式,但是服务器数量不够或者服务器没有包含本服报错!server=" + request.servers;
                return response;
            }
            enemyServerId = servers.get(0) == ConstantConfig.server_id ? servers.get(1) : servers.get(0);
        }

        int[] orderArray = new int[] { request.v1, request.v2, request.v3, request.v4, request.v5 };
        List<Integer> orders = Lists.newArrayList();
        for (int id : orderArray) {
            if (orders.contains(new Integer(id))) {
                response.result = "超级大循环活动有重复，无法修改!";
                return response;
            } else if (superCycleGroup == SuperCycleGroup.CarnivalWar && id == SuperCycleType.kill_score.id()) {
                response.result = "选择类型是跨服激战大循环但是设置里面有杀敌事件!";
                return response;
            } else if (superCycleGroup == SuperCycleGroup.SpaceWar && id == SuperCycleType.carnival1_score.id()) {
                response.result = "选择类型是时空大循环但是设置里面有激战事件!";
                return response;
            } else {
                orders.add(id);
            }
        }
        if (currentWar == null) {
            currentWar = new SuperCycleWar();
            currentWar.setWeekStartTime(monday);
        }
        try {
            updateSuperCycleWarOrder(currentWar, orderArray, superCycleGroup);
        } catch (Exception e) {
            response.result = "设置超级大循环阶段分布的时候遇到内部错误!" + e;
            LoggerService.error("hehe", e);
            return response;
        }

        if (request.openNew == 1) {
            response.result = "成功创建新的大循环";
        } else {
            response.result = "成功调整当前大循环的顺序,大循环warid=" + currentWar.getId();
        }

        SuperCycleTime enemySuperCycleTime = null;

        if (crossWar && request.openNew == 1) { //调整大循环顺序不会影响时空/激战的位置
            enemySuperCycleTime = SuperCycleDbToolManager.instance.findSuperCycleTime(enemyServerId);
            if (enemySuperCycleTime == null) {
                response.result = "对方服务器 " + enemyServerId + " 还没有配置SuperCycleTime对象，麻烦做正确设置!";
                return response;
            }
            enemySuperCycleTime.setNextTime(cycleTime.getNextTime());
            if (superCycleGroup == SuperCycleGroup.SpaceWar) {
                long startTime = currentWar.getKillStartTime();
                long endTime = currentWar.getKillEndTime();
                if (Time.nowLong() < endTime && (oldKillStartTime != startTime || oldKillEndTime != endTime)) {
                    if (!checkSpaceAndCarnivalWarTime(ConstantConfig.server_id, startTime, endTime, 0)) {
                        response.result = "当前跨服大循环时空/激战和服务器" + ConstantConfig.server_id + "已有的时空或者跨服激战冲突!操作失败!";
                        return response;
                    }

                    if (!checkSpaceAndCarnivalWarTime(enemyServerId, startTime, endTime, 0)) {
                        response.result = "当前跨服大循环时空/激战和服务器" + enemyServerId + "已有的时空或者跨服激战冲突!操作失败!";
                        return response;
                    }

                    SpaceWar spaceWar = new SpaceWar();
                    spaceWar.setAttackServerId(ConstantConfig.server_id);
                    spaceWar.setDefendServerId(enemyServerId);
                    spaceWar.setStartTime(currentWar.getKillStartTime());
                    spaceWar.setFinishTime(currentWar.getKillEndTime());
                    spaceWar.setStatus(SpaceWarStatus.Waitting);
                    spaceWar.setWeekStart(SpaceWarTimeManager.monday(spaceWar.getStartTime()));
                    SpaceWarDbToolManager.instance.getDbTool().save(spaceWar);
                }
            } else if (superCycleGroup == SuperCycleGroup.CarnivalWar) {
                long endTime = currentWar.getCarnival1EndTime();
                long startTime = currentWar.getCarnival1StartTime();
                if (Time.nowLong() < endTime && (oldCarnivalStartTime != startTime || oldCarnivalEndTime != endTime)) {
                    if (!checkSpaceAndCarnivalWarTime(ConstantConfig.server_id, startTime, endTime, 0)) {
                        response.result = "当前跨服大循环时空/激战和服务器" + ConstantConfig.server_id + "已有的时空或者跨服激战冲突!操作失败!";
                        return response;
                    }

                    if (!checkSpaceAndCarnivalWarTime(enemyServerId, startTime, endTime, 0)) {
                        response.result = "当前跨服大循环时空/激战和服务器" + enemyServerId + "已有的时空或者跨服激战冲突!操作失败!";
                        return response;
                    }
                    SuperCarnivalWar carnivalWar = new SuperCarnivalWar();
                    carnivalWar.setWeekStartTime(currentWar.getWeekStartTime());
                    carnivalWar.setStartTime(startTime);
                    carnivalWar.setFinishTime(endTime);
                    int carnivalWarSeizeHall = request.carnivalWarSeizeHall;
                    if(carnivalWarSeizeHall == 1) {
                    	carnivalWar.setSeizeHall(true);
                    }
                    SuperCarnivalDbToolManager.instance.getWriteDbTool().save(carnivalWar);
                    //非事务模式下自增ID没办法通过save方法正确设置
                    long warId = SuperCarnivalDbToolManager.instance.getWriteDbTool()
                            .getList("select * from " + SuperCarnivalWar.EntryTableName + " where week_start_time=? order by id desc",
                                    new Object[] { currentWar.getWeekStartTime() }, SuperCarnivalWar.class)
                            .get(0).getId();
                    SuperCarnivalWarRealm realmSelf = new SuperCarnivalWarRealm();
                    realmSelf.setWarId(warId);
                    realmSelf.setServerId(ConstantConfig.server_id);

                    SuperCarnivalWarRealm realmEnemy = new SuperCarnivalWarRealm();
                    realmEnemy.setWarId(warId);
                    realmEnemy.setServerId(enemyServerId);

                    SuperCarnivalDbToolManager.instance.getWriteDbTool().save(realmSelf);
                    SuperCarnivalDbToolManager.instance.getWriteDbTool().save(realmEnemy);
                }
            }

            if (response.resultList == null) {
                response.resultList = Lists.newArrayList();
            }
            response.resultList.add("本次调整涉及到两个服务器" + request.servers + ", 在两个服务器上可能都需要刷新几分钟才能使得状态完全正确");
            response.resultList.add("在群里面尽量做好沟通，避免不同人员同时调整或者测试带来的冲突问题!");
        }

        if (currentWar.getId() == 0) {
            SuperCycleDbToolManager.instance.getWriteDbTool().save(currentWar);
            //非事务模式下自增ID没办法通过save方法正确设置
            long warId = SuperCycleDbToolManager.instance.getWriteDbTool()
                    .getList("select * from " + SuperCycleWar.EntryTableName + " where week_start_time=? order by id desc",
                            new Object[] { currentWar.getWeekStartTime() }, SuperCycleWar.class)
                    .get(0).getId();
            SuperCycleWarRealm realm = new SuperCycleWarRealm();
            realm.setWarId(warId);
            realm.setServerId(ConstantConfig.server_id);
            SuperCycleDbToolManager.instance.getWriteDbTool().save(realm);
            if (crossWar) {
                SuperCycleWarRealm enemyRealm = new SuperCycleWarRealm();
                enemyRealm.setWarId(warId);
                enemyRealm.setServerId(enemyServerId);
                SuperCycleDbToolManager.instance.getWriteDbTool().save(enemyRealm);
            }
        } else {
            SuperCycleDbToolManager.instance.getWriteDbTool().update(currentWar);
            for (SuperCycleWarRealm realm : currentWar.getRealmMap().values()) {
                updateSuperCycleWarReamlRewardStatus(currentWar, realm);
            }
        }

        SuperCycleDbToolManager.instance.updateSuperCycleTime(cycleTime);
        if (enemySuperCycleTime != null) {
            SuperCycleDbToolManager.instance.updateSuperCycleTime(enemySuperCycleTime);
        }
        SuperCycleService.instance.loadInitData();
        return response;
    }

    private void updateSuperCycleWarReamlRewardStatus(SuperCycleWar currentWar, SuperCycleWarRealm realm) {
        long timeNow = Time.nowLong();
        if (currentWar.getPowerEndTime() > timeNow) {
            realm.setPowerReward(false);
        }
        if (currentWar.getRecruitEndTime() > timeNow) {
            realm.setRecruitReward(false);
        }
        if (currentWar.getFarmEndTime() > timeNow) {
            realm.setFarmReward(false);
        }
        if (currentWar.getNpcEndTime() > timeNow) {
            realm.setNpcReward(false);
        }
        if (currentWar.getKillEndTime() > timeNow) {
            realm.setKillReward(false);
        }
        if (currentWar.getCarnival1EndTime() > timeNow) {
            realm.setCarnival1Reward(false);
        }
        SuperCycleDbToolManager.instance.getWriteDbTool().update(realm);
    }

    private static void updateSuperCycleWarOrder(SuperCycleWar war, int[] orderArray, SuperCycleGroup superCycleGroup) {
        long stageStartTime = war.getWeekStartTime();
        for (int stageType : orderArray) {
            SuperCycleType superCycleType = IdEnum.get(SuperCycleType.class, stageType);
            long stageEndTime = stageStartTime + Time.Day;

            if (superCycleGroup == SuperCycleGroup.NormalWar) {
                if (superCycleType == SuperCycleType.kill_score) { //只针对本服的特殊情况，后续需要修改!
                    stageEndTime = stageStartTime + 3 * Time.Day;
                }
            } else if (superCycleGroup == SuperCycleGroup.SpaceWar || superCycleGroup == SuperCycleGroup.CarnivalWar) {
                //时空 或者跨服激战的时间都是1天， 然后采集和杀怪是2天
                if (superCycleType == SuperCycleType.farm_score || superCycleType == SuperCycleType.npc_score) {
                    stageEndTime = stageStartTime + 2 * Time.Day;
                }
            }
            switch (superCycleType) {
            case farm_score:
                war.setFarmStartTime(stageStartTime);
                war.setFarmEndTime(stageEndTime);
                break;
            case npc_score:
                war.setNpcStartTime(stageStartTime);
                war.setNpcEndTime(stageEndTime);
                break;
            case power_score:
                war.setPowerStartTime(stageStartTime);
                war.setPowerEndTime(stageEndTime);
                break;
            case recruit_score:
                war.setRecruitStartTime(stageStartTime);
                war.setRecruitEndTime(stageEndTime);
                break;
            case kill_score:
                if (war.getKillStartTime() != 0) {
                    if (war.getKillStartTime() != stageStartTime || war.getKillEndTime() != stageEndTime) {
                        throw new RuntimeException("修改大循环活动顺序不能改变时空/激战的时间,请关闭本周大循环再开启新大循环!");
                    }
                } else {
                    war.setKillStartTime(stageStartTime);
                    war.setKillEndTime(stageEndTime);
                }
                break;
            case carnival1_score:
                if (war.getCarnival1StartTime() != 0) {
                    if (war.getCarnival1StartTime() != stageStartTime || war.getCarnival1EndTime() != stageEndTime) {
                        throw new RuntimeException("修改大循环活动顺序不能改变时空/激战的时间,请关闭本周大循环再开启新大循环!");
                    }
                } else {
                    war.setCarnival1StartTime(stageStartTime);
                    war.setCarnival1EndTime(stageEndTime);
                }
                break;
            default:
                throw new RuntimeException("不支持的子阶段类型!" + superCycleType);
            }
            stageStartTime = stageEndTime;
        }
    }


    private String testTutorial(String userIdStr) {
        UserInfo user = parseUserInfo(userIdStr);
        if (user == null) {
            return "找不到用户";
        }
        ViewUser view = new ViewUser();
        TutorialInfo tutor = TutorialService.instance.findById(user.getId());
        if (tutor == null) {
            tutor = new TutorialInfo();
            TutorialService.instance.create(tutor);
        }
        tutor.setFinish(true);
        TutorialService.instance.update(tutor);
        view.finishTutorial = 1;
        return "success";
    }

    private String testTrans(RPCTestAny.Request request) {
        String text =request.v10;
        String defText = text.replace("\"", " ");
        int toLang = request.v4.intValue();
        GameLanguage gameLang = IdEnum.get(GameLanguage.class, toLang);
        int apiType = request.v5.intValue();
        String transText = "";
        if (apiType == 2) {
            transText = MicrosoftCloudTranslateManager.doTranslate(0, defText, gameLang);
        } else if (apiType == 5) {
            transText = GoogleCloudTranslateManager.doTranslate(0, defText, gameLang);
        }
        
        return "翻译后文本 :"+transText;
    }


    @RPCMethodAnnotation(internal = true, auth = false)
    public RPCTestDiligence.Response testDiligence(RequestContext context, RPCTestDiligence.Request request) throws Exception {
        RPCTestDiligence.Response response = new RPCTestDiligence.Response();
        UserInfo userInfo = AccountService.instance.getUserInfo(request.userId);
        if (request.mtype.equals("modifyTotalValue")) {
            int totalDiligence = request.totalDiligence;
            UserDiligenceTotal diligenceTotal = UserDiligenceService.instance.findDiligenceTotal(userInfo.getId());
            diligenceTotal.setValue(totalDiligence);
            UserDiligenceService.instance.update(diligenceTotal);
            response.message = "操作成功!";

        } else if (request.mtype.equals("modifyValue")) {
            int type = request.type;
            UserDiligenceService.instance.record(userInfo.getId(), DiligenceType.valueOf(type), request.currentNum);

            response.message = "操作成功!";
        } else if (request.mtype.equals("reset")) {
            int type = request.type;
            List<UserDiligence> userDiligences = UserDiligenceService.instance.findDiligences(userInfo.getId());
            for (UserDiligence userDiligence : userDiligences) {
                if (userDiligence.getGid() == type) {
                    userDiligence.setCurrentValue(0);
                    UserDiligenceService.instance.update(userDiligence);
                    break;
                }
            }
            response.message = "操作成功!";
        }
        return response;
    }

    private void testOpenAllAllianceRaidLevel(RequestContext context, Request request, Response response) {
        UserInfo user = AccountService.instance.getUserByName(request.v3);
        if (user == null || !user.hasAlliance()) {
            response.result = "用户不存在或者用户没有联盟！";
        } else {
            AllianceInfo alliance = AllianceService.instance.getAllianceInfo(user.getAllianceId());

            Map<Integer, AllianceRaidBaseConf> map = ConfigManager.getInstance().getAllianceRaidBaseConfMap();
            Set<Integer> groupSet = map.keySet();
            alliance.setRaidPassIds(groupSet);
            AllianceService.instance.update(alliance);
            response.result = "修改成功";
        }
    }

    private void testQueryCityLevelCount(RequestContext context, Request request, Response response) {
        response.resultList = Lists.newArrayList();
        response.resultList.add("内存数据，有资格载入内存的玩家城堡等级!");
        response.resultList.add("30级主堡按照29计算,5级以下城堡因为载入算法原因数据可能不准确,部分被封禁的玩家也没有计算在内");
        int upLevelCount = 0;
        for (int level = 100; level >= 0; level--) {
            int count = CityService.instance.getCityLevelCount(level); //返回的是>=level的city count
            if (count > 0) {
                int levelCount = count - upLevelCount;
                response.resultList.add("城堡等级 " + level + " 数量 " + levelCount);
                upLevelCount = count;
            }
        }
    }

    private void testQueryUserByCityLevel(RequestContext context, Request request, Response response) {
        Ranking ranking = RankingManager.instance.get(RankInfoType.UserMajorCityLevel);

        List<RankUnit> units = ranking.topN(100);
        response.resultList = Lists.newArrayList();
        for (RankUnit unit : units) {
            ViewUserSimple view = ViewService.instance.createUserRank(unit, false, RankInfoType.UserMajorCityLevel);
            if (view != null)
                response.resultList.add("用户: " + view.name + " id:" + view.id + " cityLevel:" + (view.cityLevel + 1) + " alliance:" + view.allianceShortName
                        + " alliance id:" + view.allianceId);
        }
        response.result = "查询成功";
    }

    private void testQuerySuperCarnivalIndependent(RequestContext context, Request request, Response response) {
        SuperCarnivalIndependentActivityConf conf = SuperCarnivalIndependentActivityManager.instance.getCurAct();
        if (conf == null) {
            response.result = "没有找到独立的跨服激战活动配置";
            return;
        }
        response.result = "找到跨服基站活动配置, 当前生效的活动id是" + conf.getId();

        long now = Time.nowLong();
        response.resultList = Lists.newArrayList();
        ConcurrentMap<Long, SuperCarnivalWar> carnivalWarMap = SuperCarnivalService.instance.getWarMap();
        int count = 0;
        for (SuperCarnivalWar war: carnivalWarMap.values()) {
            if (war.isIndependent() && now < war.getFinishTime()) {
                String status = war.isWaitting()?"等待":(war.isFight()?"战斗中":"已经结束");
                List<Integer> serverIds = new ArrayList<>(war.getRealmMap().keySet());
                response.resultList.add(String.format("参与服务器:%s 开始时间:%s 结束时间:%s 当前状态:%s", serverIds.toString(), new Date(war.getStartTime()).toString(),
                        new Date(war.getFinishTime()).toString(), status));
                count++;
            }
        }
        response.resultList.add("一共找到 " + count + " 场正在进行或者还没有开始的独立跨服激战!");
    }

    private void testCreateSuperCarnivalIndependent(RequestContext context, Request request, Response response) {
        SuperCarnivalIndependentActivityConf conf = SuperCarnivalIndependentActivityManager.instance.getCurAct();
        if (conf == null) {
            response.result = "没有找到独立的跨服激战活动配置,无法创建";
            return;
        }

        int serverId1 = request.v4.intValue();
        int serverId2 = request.v5.intValue();
        if (serverId1 == serverId2) {
            response.result = "跨服激战的两个服务器不能相同!";
            return;
        }
        if (serverId1 != ConstantConfig.server_id && serverId2 != ConstantConfig.server_id) {
            response.result = "安全性考虑,参照的两个服中至少有一个是本服";
            return;
        }

        long startTime = parseDateTimeStr(request.v2);
        if (startTime == 0) {
            response.result = "开始时间 " + request.v2 + " 格式错误!";
            return;
        }

        long endTime = parseDateTimeStr(request.v3);
        if (endTime == 0) {
            response.result = "结束时间 " + request.v3 + " 格式错误!";
            return;
        }
        if (startTime + 5 * Time.Minute > endTime || Time.nowLong() + 2 * Time.Minute > startTime) {
            response.result = "新建独立跨服激战时间必须要在当前时间2分钟以后，同时战斗时长要超过5分钟";
            return;
        }

        if (!checkSpaceAndCarnivalWarTime(serverId1, startTime, endTime, 0)) {
            response.result = "和服务器" + serverId1 + "已经存在的时空或者激战战斗冲突!必须要在已经存在的战斗结束3分钟以后才能创建新的时空!";
            return;
        }

        if (!checkSpaceAndCarnivalWarTime(serverId2, startTime, endTime, 0)) {
            response.result = "和服务器" + serverId2 + "已经存在的时空或者激战战斗冲突!必须要在已经存在的战斗结束3分钟以后才能创建新的时空!";
            return;
        }

        SuperCycleWar curWar = SuperCycleService.instance.getCurrentWar();
        if (curWar != null) {
            response.result = "本周有跨服大循环，可能和独立的激战有冲突，当前的实现不支持独立跨服激战和大循环的跨服激战一起生效!";
            return;
        }

        SuperCarnivalWar carnivalWar = new SuperCarnivalWar();
        long weekStartTime = Time.mondayOfCurrentWeek(startTime);
        carnivalWar.setWeekStartTime(weekStartTime);
        carnivalWar.setStartTime(startTime);
        carnivalWar.setFinishTime(endTime);
        carnivalWar.setIndependent(true);
        SuperCarnivalDbToolManager.instance.getWriteDbTool().save(carnivalWar);
        //非事务模式下自增ID没办法通过save方法正确设置
        long warId = SuperCarnivalDbToolManager.instance.getWriteDbTool()
                .getList("select * from " + SuperCarnivalWar.EntryTableName + " where week_start_time=? order by id desc",
                        new Object[] { weekStartTime }, SuperCarnivalWar.class)
                .get(0).getId();
        SuperCarnivalWarRealm realmSelf = new SuperCarnivalWarRealm();
        realmSelf.setWarId(warId);
        realmSelf.setServerId(serverId1);

        SuperCarnivalWarRealm realmEnemy = new SuperCarnivalWarRealm();
        realmEnemy.setWarId(warId);
        realmEnemy.setServerId(serverId2);

        SuperCarnivalDbToolManager.instance.getWriteDbTool().save(realmSelf);
        SuperCarnivalDbToolManager.instance.getWriteDbTool().save(realmEnemy);
        response.result = "创建成功，需要等待1-2分钟才能显示。由于实现原因，不要在独立的跨服激战没有结束之前，修改跨服大循环的配置，那样会引起混乱和冲突！！！！！！";
    }

    private void testCreateSUperCarnivalMatch(RequestContext context, Request request, Response response) {
        long now = Time.nowLong();
        long weekStartTime = SpaceWarTimeManager.monday(now);
        SuperCarnivalMatch match = SuperCarnivalDbToolManager.instance.findMatch(weekStartTime, ConstantConfig.server_id);
        if (match != null) {
            response.result = "本周已经生成过数据了，id是" + match.getId() + ", 麻烦手工删除再重试!";
            return;
        }
        SuperCarnivalService.instance.createMatchInfo(weekStartTime);
        response.result = "数据已经生成，请查看中心数据库的表 " + SuperCarnivalMatch.EntryTableName;
    }

    private void testChangeSuperCarnivalIndependent(RequestContext context, Request request, Response response) {
        SuperCarnivalWar war = SuperCarnivalService.instance.getCurrentWar();
        if (war == null || !war.isFight()) {
            response.result = "没有正在进行的跨服激战";
            return;
        }
        if (!war.isIndependent()) {
            response.result = "这个测试函数只支持不依赖大循环的独立跨服激战活动处理";
            return;
        }
        int minute = Integer.parseInt(request.v2);
        if (minute < 5) {
            response.result = "设置时间必须要在5分钟以上!";
            return;
        }
        long startTime = war.getStartTime();
        long endTime = Time.nowLong() + minute * Time.Minute;
        List<SuperCarnivalWarRealm> reamls = new ArrayList<>(SuperCarnivalDbToolManager.instance.findCarnivalWarRealm(war.getId()).values());
        if (reamls.size() != 2) {
            response.result = "跨服激战参与的服务器数量不是2，可能有内部错误，麻烦联系开发手工处理!";
            return;
        }

        int attackServerId = reamls.get(0).getServerId();
        int defendServerId = reamls.get(1).getServerId();
        if (!checkSpaceAndCarnivalWarTime(attackServerId, startTime, endTime, 0, war.getId())) {
            response.result = "和服务器" + attackServerId + "已经存在的时空战斗冲突!必须要在已经存在的战斗结束10分钟以后才能创建新的时空!";
            return;
        }

        if (!checkSpaceAndCarnivalWarTime(defendServerId, startTime, endTime, 0, war.getId())) {
            response.result = "和服务器" + defendServerId + "已经存在的时空战斗冲突!必须要在已经存在的战斗结束10分钟以后才能创建新的时空!";
            return;
        }

        war.setFinishTime(endTime);
        SuperCarnivalDbToolManager.instance.getWriteDbTool().update(war);
        response.result = "修改独立跨服激战成功! 当前结束时刻是" + new Date(war.getFinishTime());
    }

    private void testQuerySpaceWar(RequestContext context, Request request, Response response) {
        List<SpaceWar> wars = SpaceWarDbToolManager.instance.findAllWar();
        long now = Time.nowLong();
        response.resultList = Lists.newArrayList();
        for (SpaceWar war : wars) {
            if (now < war.getFinishTime()) {
                StringBuilder sb = new StringBuilder().append("进攻服务器:").append(war.getAttackServerId()).append(" 防守服务器:").append(war.getDefendServerId())
                        .append(" 开始时间:").append(new Date(war.getStartTime())).append(" 结束时间:").append(new Date(war.getFinishTime())).append(" 当前状态:")
                        .append(war.getStatus().toString());
                response.resultList.add(sb.toString());
            }
        }
        response.result = ("一共找到 " + response.resultList.size() + " 场正在进行或者还没有开始的时空!");
    }

    private void testCreateSpaceWar(RequestContext context, Request request, Response response) {
        int attackServerId = request.v4.intValue();
        int defendServerId = request.v5.intValue();
        if (attackServerId == defendServerId) {
            response.result = "进攻和防守服务器不能相同!";
            return;
        }
        if (!SpaceWarDataManager.instance.isServerOpenSpaceWar(attackServerId)) {
            response.result = "服务器 " + attackServerId + " 没有开启时空!";
            return;
        }
        if (!SpaceWarDataManager.instance.isServerOpenSpaceWar(defendServerId)) {
            response.result = "服务器 " + defendServerId + " 没有开启时空!";
            return;
        }

        long startTime = parseDateTimeStr(request.v1);
        if (startTime == 0) {
            response.result = "开始时间 " + request.v1 + " 格式错误!";
            return;
        }

        long endTime = parseDateTimeStr(request.v3);
        if (endTime == 0) {
            response.result = "结束时间 " + request.v3 + " 格式错误!";
            return;
        }
        if (startTime + 5 * Time.Minute > endTime || Time.nowLong() + 2 * Time.Minute > startTime) {
            response.result = "新建时空时间必须要在当前时间2分钟以后，同时战斗时长要超过5分钟";
            return;
        }

        if (!checkSpaceAndCarnivalWarTime(attackServerId, startTime, endTime, 0)) {
            response.result = "和服务器" + attackServerId + "已经存在的时空战斗冲突!必须要在已经存在的战斗结束3分钟以后才能创建新的时空!";
            return;
        }

        if (!checkSpaceAndCarnivalWarTime(defendServerId, startTime, endTime, 0)) {
            response.result = "和服务器" + defendServerId + "已经存在的时空战斗冲突!必须要在已经存在的战斗结束3分钟以后才能创建新的时空!";
            return;
        }

        SpaceWar spaceWar = new SpaceWar();
        spaceWar.setAttackServerId(attackServerId);
        spaceWar.setDefendServerId(defendServerId);
        spaceWar.setStartTime(startTime);
        spaceWar.setFinishTime(endTime);
        spaceWar.setStatus(SpaceWarStatus.Waitting);
        spaceWar.setWeekStart(SpaceWarTimeManager.monday(Time.nowLong()));
        SpaceWarDbToolManager.instance.getDbTool().save(spaceWar);
        response.result = "创建时空之战成功!";
    }

    private boolean checkSpaceAndCarnivalWarTime(int serverId, long startTime, long endTime, long ignoreSpaceWarId, long ignoreCarnivalWarId) {
        List<SpaceWar> wars = SpaceWarDbToolManager.instance.findAllWar(serverId);
        for (SpaceWar war : wars) {
            if (war.getId() == ignoreSpaceWarId || war.getStatus() == SpaceWarStatus.Finish) {
                continue;
            }
            if (startTime >= war.getStartTime() && startTime < war.getFinishTime()) {
                return false;
            }
            if (endTime >= war.getStartTime() && endTime < war.getFinishTime()) {
                return false;
            }
        }

        ConcurrentMap<Long, SuperCarnivalWar> carnivalWarMap = SuperCarnivalService.instance.findAllWar(serverId);
        for (SuperCarnivalWar war : carnivalWarMap.values()) {
            if (war.getId() == ignoreCarnivalWarId || war.isFinish()) {
                continue;
            }
            if (startTime >= war.getStartTime() && startTime < war.getFinishTime()) {
                return false;
            }
            if (endTime >= war.getStartTime() && endTime < war.getFinishTime()) {
                return false;
            }
        }
        return true;
    }

    private boolean checkSpaceAndCarnivalWarTime(int serverId, long startTime, long endTime, long ignoreSpaceWarId) {
        return checkSpaceAndCarnivalWarTime(serverId, startTime, endTime, ignoreSpaceWarId, 0);
    }

    private long parseDateTimeStr(String v1) {
        try {
            return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse(v1).getTime();
        } catch (Exception e) {
            return 0;
        }
    }

    private void testChangeSuperCarnivalWar(RequestContext context, Request request, Response response) {
        SuperCarnivalWar war = SuperCarnivalService.instance.getCurrentWar();
        if (war == null || !war.isFight()) {
            response.result = "没有正在进行的跨服激战";
            return;
        }
        if (war.isIndependent()) {
            response.result = "不支持独立的跨服激战活动处理";
            return;
        }
        int minute = Integer.parseInt(request.v1);
        if (minute < 5) {
            response.result = "设置时间必须要在5分钟以上!";
            return;
        }
        long startTime = war.getStartTime();
        long endTime = Time.nowLong() + Integer.parseInt(request.v1) * Time.Minute;
        List<SuperCarnivalWarRealm> reamls = new ArrayList<>(SuperCarnivalDbToolManager.instance.findCarnivalWarRealm(war.getId()).values());
        if (reamls.size() != 2) {
            response.result = "跨服激战参与的服务器数量不是2，可能有内部错误，麻烦联系开发手工处理!";
            return;
        }

        int attackServerId = reamls.get(0).getServerId();
        int defendServerId = reamls.get(1).getServerId();
        if (!checkSpaceAndCarnivalWarTime(attackServerId, startTime, endTime, 0, war.getId())) {
            response.result = "和服务器" + attackServerId + "已经存在的时空战斗冲突!必须要在已经存在的战斗结束10分钟以后才能创建新的时空!";
            return;
        }

        if (!checkSpaceAndCarnivalWarTime(defendServerId, startTime, endTime, 0, war.getId())) {
            response.result = "和服务器" + defendServerId + "已经存在的时空战斗冲突!必须要在已经存在的战斗结束10分钟以后才能创建新的时空!";
            return;
        }

        SuperCycleWar currentWar = SuperCycleService.instance.getCurrentWar();
        if (currentWar != null) {
            if (currentWar.getCurType() == SuperCycleType.carnival1_score) {
                response.resultList = new ArrayList<>();
                response.resultList.add("今天超级大循环是跨服激战,提前结束跨服激战会对超级大循环的功能造成影响，注意做好和其他同事的沟通!");
            }
        }

        war.setFinishTime(endTime);
        SuperCarnivalDbToolManager.instance.getWriteDbTool().update(war);
        response.result = "修改跨服激战成功! 当前结束时刻是" + new Date(war.getFinishTime());
    }
    private void testChangeSpaceWar(RequestContext context, Request request, Response response) {
        SpaceWar war = SpaceWarService.instance.getCurrentWar();
        if (war == null || war.getStatus() != SpaceWarStatus.Fight) {
            response.result = "没有正在进行的时空之战";
            return;
        }
        int minute = Integer.parseInt(request.v1);
        if (minute < 5) {
            response.result = "设置时间必须要在5分钟以上!";
            return;
        }
        long startTime = war.getStartTime();
        long endTime = Time.nowLong() + Integer.parseInt(request.v1) * Time.Minute;

        int attackServerId = war.getAttackServerId();
        int defendServerId = war.getDefendServerId();
        if (!checkSpaceAndCarnivalWarTime(attackServerId, startTime, endTime, war.getId())) {
            response.result = "和服务器" + attackServerId + "已经存在的时空战斗冲突!必须要在已经存在的战斗结束10分钟以后才能创建新的时空!";
            return;
        }

        if (!checkSpaceAndCarnivalWarTime(defendServerId, startTime, endTime, war.getId())) {
            response.result = "和服务器" + defendServerId + "已经存在的时空战斗冲突!必须要在已经存在的战斗结束10分钟以后才能创建新的时空!";
            return;
        }

        SuperCycleWar currentWar = SuperCycleService.instance.getCurrentWar();
        if (currentWar != null) {
            SuperCycleGroup groupType = SuperCycleGroup.getGroup(currentWar);
            if (currentWar.getCurType() == SuperCycleType.carnival1_score
                    || (currentWar.getCurType() == SuperCycleType.kill_score && groupType == SuperCycleGroup.SpaceWar)) {
                response.result = "今天超级大循环是跨服激战或者跨服时空,无法提前结束跨服激战或者跨服时空!";
                return;
            }
        }

        war.setFinishTime(endTime);
        SpaceWarDbToolManager.instance.getDbTool().update(war);
        response.result = "修改时空之战成功! 当前结束时刻是" + new Date(war.getFinishTime());
    }

    private void testResetAllianceRaidCount(RequestContext context, Request request, Response response) {
        UserInfo user = AccountService.instance.getUserByName(request.v3);
        if (user == null || !user.hasAlliance()) {
            response.result = "用户不存在或者用户没有联盟！";
        } else {
            AllianceInfo alliance = AllianceService.instance.getAllianceInfo(user.getAllianceId());
            alliance.setRaidTimes(0);

            AllianceService.instance.update(alliance);
            response.result = "修改成功";
        }
    }

    private void testResetUserBindPhone(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v3);
        if (user == null) {
            response.result = "用户不存在！";
        } else {
            UserBindPhone phone = BindPhoneService.instance.findBindPhoneOnly(user.getId());
            if (phone == null) {
                response.result = "没有找到用户绑定记录!";
            } else if (phone.getTotalSendCount() == 0) {
                response.result = "用户今天没有发送次数，不需要重置!";
            } else {
                phone.setLastSendVerificationCodeTime(0);
                BindPhoneService.instance.update(phone);
                response.result = "重置用户 " + user.getName() + " 每天发送次数成功!";
            }
        }
    }

    private void testResetPhoneCount(RequestContext context, Request request, Response response) {
        String phoneStr = request.v3;
        if (StringUtils.isEmpty(phoneStr)) {
            response.result = "手机号不能是空";
        } else {
            ServerBindPhone bindPhone = BindPhoneService.instance.findServerBindPhone(phoneStr);
            if (bindPhone == null || bindPhone.getBindNum() == 0) {
                response.result = "没有找到今天手机 " + phoneStr + " 发送的记录!";
            } else {
                bindPhone.setBindNum(0);
                BindPhoneService.instance.updateServerBindPhone(bindPhone);
                response.result = "重置手机号 " + phoneStr + " 今天的发送次数!";
            }
        }
    }

    private void testAddTdEndlessScore(RequestContext context, Request request, Response response) {
        UserInfo user = context.getUser();
        if (user == null) {
            response.result = "没有找到用户!";
            return;
        }
        long dateTime = parseDateTimeStr(request.v1);
        long current = Time.nowLong();
        if (dateTime > current || current - dateTime >= 21L * Time.Day) {
            response.result = "时间非法，时间范围是21天之前到现在!";
            return;
        }

        long starOfWeek = Time.fridayOfCurrentWeek(dateTime);

        long userId = user.getId();
        int weekStartTime = (int) (Time.fridayOfCurrentWeek(Time.nowLong()) / 1000);
        int score = Integer.parseInt(request.v3);

        UserTdEndlessScore endlessScore = TowerDefenceService.instance.findTdEndlessScore(user.getId(), weekStartTime);
        if (endlessScore == null) {
            endlessScore = new UserTdEndlessScore();
            endlessScore.setUserId(userId);
            endlessScore.setWeekStartTime(weekStartTime);
            endlessScore.setMaxScore(score);
            endlessScore.setMaxScoreTime((int) (dateTime / 1000));
            TowerDefenceService.instance.getStorageManager().create(endlessScore);
        } else {
            endlessScore.setMaxScore(score);
            endlessScore.setMaxScoreTime((int) (dateTime / 1000));
            TowerDefenceService.instance.getStorageManager().update(endlessScore);
        }
        Ranking rank = TowerDefenceService.instance.getWeekRanking(weekStartTime);
        if (score == 0) {
            rank.remove(userId);
            response.result = "用户在 " + request.v1 + " 这一周的最好积分已经被清零，不会出现在排行榜上!";
        } else {
            rank.recordRanking(userId, score, -endlessScore.getMaxScoreTime());
            response.result = "用户在 " + request.v1 + " 这一周的最好积分已经被设置为 " + score + ". 该周排名已经实时更新!";
        }
    }

    private void testResetTdEndlessWeekRank(RequestContext context, Request request, Response response) {
        int weekStartTime = (int) (Time.fridayOfCurrentWeek(Time.nowLong()) / 1000);
        weekStartTime -= 7 * 24 * 3600;
        String sql1 = "update user_td_endless_score set rank=0, get_reward=0 where week_start_time=" + weekStartTime;
        String sql2 = "update td_endless_week_rank set rank_finish=0, rank_time=0 where week_start_time=" + weekStartTime;
        TowerDefenceService.instance.getStorageManager().getDbTool().executeUpdate(sql1, new Object[]{});
        TowerDefenceService.instance.getStorageManager().getDbTool().executeUpdate(sql2, new Object[]{});
        TowerDefenceService.instance.checkWeekRank();
        response.result = "上周的排名奖励已经根据数据库数据做了重新计算，所有领奖记录都已经被清除";
    }

    private void testSetPushToken(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v3);
        if (user == null) {
            response.result = "用户不存在！";
        } else {
            String channel = request.v1;
            String pushToken = request.v8;
            if (StringUtils.isEmpty(channel) || StringUtils.isEmpty(pushToken)) {
                response.result = "渠道名或者token不能为空!";
            } else {
                boolean isIos = channel.indexOf("ios") != -1;
                boolean isGoogle = channel.indexOf("google") != -1;
                if (!isIos && !isGoogle) {
                    response.result = "渠道必须要是iOS或者google!";
                } else {
                    int lastSyncTime = Time.nowInt() - 30 * 60; // 把时间设置在半个小时以前，保证玩家处于离线并且活跃状态
                    user.setLoginChannel(channel);
                    user.setLastSyncTime(lastSyncTime);                    
                    GameStorageManager.getInstance().update(user);
                    WorldUser worldUser = WorldUserManager.getInstance().getUserWrite(user.getId());
                    worldUser.setLastSyncTime(lastSyncTime);
                    worldUser.update();
                    if (isIos) {
                        PushNotificationService.instance.updateApnToken(user.getId(), pushToken);
                        response.result = "成功设置iOS渠道的pushtoken,玩家上一次更新时间被设置为半个小时之前，保证玩家出入离线但是活动的状态";
                    } else {
                        PushNotificationService.instance.updateGcmToken(user.getId(), pushToken);
                        response.result = "成功设置android渠道的pushtoken，注意在测试服务器一定要设置代理才能保证发送成功!玩家上一次更新时间被设置为半个小时之前，保证玩家出入离线但是活动的状态";
                    }
                }
            }

        }
    }

    private void testQueryPushToken(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v3);
        if (user == null) {
            response.result = "用户不存在！";
        } else {
            response.resultList = Lists.newArrayList();
            response.resultList.add("当前登陆渠道是: " + user.getLoginChannel());
            PushToken token = PushNotificationService.instance.getIosApn(user.getId());
            if (token == null) {
                response.resultList.add("没有找到token信息!");
            } else {
                if (!StringUtils.isEmpty(token.getApnToken())) {
                    response.resultList.add("iOS的token是:" + token.getApnToken());
                } else if (!StringUtils.isEmpty(token.getGcmToken())) {
                    response.resultList.add("android的token是:" + token.getGcmToken());
                }
            }
        }
    }

    private void testQueryBattleEngineStatus(Request request, Response response) {
        response.resultList = Lists.newArrayList();
        {
            boolean open = SystemConfigService.instance.isOpenJavaBattleEngineInAlliancePve();
            String status = "游戏服秘境当前使用    " + (open ? "Java战斗引擎" : "Lua战斗引擎") + ",       修改数据表system_conf字段enable_java_battle_engine_alliance_pve";
            response.resultList.add(status);
        }

        {
            boolean open = SystemConfigService.instance.isOpenJavaBattleEngineInNormalPvE();
            String status = "游戏服普通PvE当前使用  " + (open ? "Java战斗引擎" : "Lua战斗引擎") + ",      修改数据表system_conf字段enable_java_battle_engine_normal_pve";
            response.resultList.add(status);
        }

        {
            boolean open = SystemConfigService.instance.isOpenJavaBattleEngineInNormalPvP();
            String status = "游戏服普通PvP当前使用  " + (open ? "Java战斗引擎" : "Lua战斗引擎") + ",       修改数据表system_conf字段enable_java_battle_engine_normal_pvp";
            response.resultList.add(status);
        }

        {
            boolean open = SystemConfigService.instance.enableDebugBattleEngineTest();
            String status = "游戏服当前  " + (open ? "启用" : "没有启用") + " Java/Lua战斗引擎强制结果比较!"
                    + "如果启用，无论使用什么战斗引擎，都会强制比较两个战斗引擎结果，如果有不同会直接报错! 修改数据表system_conf字段enable_debug_battle_engine_test";
            response.resultList.add(status);
        }

        {
            JdbcDBTool dbTool = GameStorageManager.getInstance().getCrossKingdomWarDbTool();
            List<SystemConfig> configs = dbTool.findAll(SystemConfig.class);
            boolean open = false;
            boolean compare = false;
            for (SystemConfig config : configs) {
                if (config.getName().equals("enable_java_battle_engine") && config.getIntValue1() == 1) {
                    open = true;
                }
                if (config.getName().equals("enable_debug_battle_engine_test") && config.getIntValue1() == 1) {
                    compare = true;
                }
            }
            String status = "远征/蛮荒/GVG服务器当前使用  " + (open ? "Java战斗引擎" : "Lua战斗引擎") + ",      修改数据表doomsday_cross_kingdom_war.system_conf字段enable_java_battle_engine";
            response.resultList.add(status);
            status = "远征/蛮荒/GVG服务器当前  " + (compare ? "启用" : "没有启用") + " Java/Lua战斗引擎强制结果比较!"
                    + "如果启用，无论使用什么战斗引擎，都会强制比较两个战斗引擎结果，如果有不同会直接报错! 修改数据表doomsday_cross_kingdom_war.system_conf字段enable_debug_battle_engine_test";
            response.resultList.add(status);
        }

        {
            JdbcDBTool dbTool = GameStorageManager.getInstance().getWriteCrossMineDbTool();
            List<SystemConfig> configs = dbTool.findAll(SystemConfig.class);
            boolean open = false;
            boolean compare = false;
            for (SystemConfig config : configs) {
                if (config.getName().equals("enable_java_battle_engine") && config.getIntValue1() == 1) {
                    open = true;
                }
                if (config.getName().equals("enable_debug_battle_engine_test") && config.getIntValue1() == 1) {
                    compare = true;
                }
            }
            String status = "铀矿服务器当前使用  " + (open ? "Java战斗引擎" : "Lua战斗引擎") + ",      修改数据表doomsday_cross_mine.system_conf字段enable_java_battle_engine";
            response.resultList.add(status);
            status = "铀矿服务器当前  " + (compare ? "启用" : "没有启用") + " Java/Lua战斗引擎强制结果比较!"
                    + "如果启用，无论使用什么战斗引擎，都会强制比较两个战斗引擎结果，如果有不同会直接报错! 修改数据表doomsday_cross_mine.system_conf字段enable_debug_battle_engine_test";
            response.resultList.add(status);
        }

        response.resultList.add("所有参数数据库修改以后需要等1-2分钟才能生效!!!!!!!");
    }
    
    private void testSendBattleReplay(Request request, Response response) throws IOException {
        RPCBattleFight.Request battleRequest = parseBase64BattleReplay(request.v3);
        if (battleRequest == null) {
            response.result = "输入数据无法正确转换为数据库保存的BattleData类型或者录像文件中使用的PCBattleFight.Request类型";
            return;
        }
        boolean removeGVGItem = request.v4 == 1;
        if (removeGVGItem) {
            BattleData battleData = battleRequest.battleData;
            for (BattleTroopData data : battleData.marchingTroops) {
                data.userView.battlePvpItemBuffs = null;
                data.userView.battlePvpTkItemBuffs = null;
            }
        }
        UserInfo user = parseUserInfo(request.v1);
        if (user == null) {
            response.result = "没有找到用户信息!";
            return;
        }
        long nodeId = MapNode.toId(1, 1);
        BattleReport battleReport = BattleResultService.instance.createBattleReport(nodeId, Time.nowInt(), Time.nowInt(), battleRequest.battleData);
        PveMail mail = new PveMail();
        mail.setReceiver(user.getId());
        mail.setUserId(user.getId());
        mail.setMailType(MailType.Pve);
        mail.setWin(true);
        mail.setLocGid(17039383);
        mail.setLocX(1);
        mail.setLocY(1);
        mail.setLocLevel(0);
        mail.setPlayBackId(battleReport.getId());

        MailService.instance.createNewMail(mail);
        response.result = "给玩家发送了一封坐标是1,1，怪物等级为1的pve杀怪邮件";

    }

    public static RPCBattleFight.Request parseBase64BattleReplay(String s) {
        try {
            RPCBattleFight.Request request = transferBase64BattleData(s);
            if (request.battleData.marchingTroops.size() > 0) {
                request.debugScore = true;
                return request;
            }
        } catch (Exception e) {

        }
        try {
            RPCBattleFight.Request request = transferBase64FileRequest(s);
            request.debugScore = true;
            return request;
        } catch (Exception e) {
            return null;
        }
    }
    public static RPCBattleFight.Request transferBase64BattleData(String s) throws IOException {
        RPCBattleFight.Request battleRequest = null;
        BASE64Decoder decoder = new BASE64Decoder();
        StringBuilder sb = new StringBuilder();
        for (char c : s.toCharArray()) {
            if (((int) c) > 32) {
                sb.append(c);
            }
        }
        byte[] bytes = decoder.decodeBuffer(sb.toString());
        BattleData battleData = MyMessagePack.getInstance().read(bytes, BattleData.class);
        battleRequest = new RPCBattleFight.Request();
        battleRequest.battleData = battleData;
        battleRequest.fightTime = -1;
        return battleRequest;
    }

    public static RPCBattleFight.Request transferBase64FileRequest(String s) throws IOException {
        BASE64Decoder decoder = new BASE64Decoder();
        StringBuilder sb = new StringBuilder();
        for (char c : s.toCharArray()) {
            if (((int) c) > 32) {
                sb.append(c);
            }
        }
        byte[] bytes = decoder.decodeBuffer(sb.toString());
        RPCBattleFight.Request request = MyMessagePack.getInstance().read(bytes, RPCBattleFight.Request.class);
        if (request.fightTime == null) {
            request.fightTime = 0;
        }
        return request;
    }

    private static int getRequestSize(RPCBattleFight.Request battleRequest) throws IOException {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            MyMessagePack.getInstance().write(baos, battleRequest);
            return baos.toByteArray().length;
        }
    }
    private void testBattleReplayPerformance(Request request, Response response) throws IOException {
        RPCBattleFight.Request battleRequest = parseBase64BattleReplay(request.v3);
        if (battleRequest == null) {
            response.result = "输入数据无法正确转换为数据库保存的BattleData类型或者录像文件中使用的PCBattleFight.Request类型";
            return;
        }

        response.fightRequestMessage = GameUtility.transferToValidMessageMap(battleRequest);

        int testCount = Integer.parseInt(request.v1) + 2;

        boolean luaOk = true;
        boolean javaOk = true;
        List<Long> javaCost = new ArrayList<>();
        List<Long> luaCost = new ArrayList<>();
        int luaBattleTime = 0;
        int javaBattleTime = 0;
        for (int i = 0; i < testCount; ++i) {
            if (luaOk) {
                try {
                    long t = System.currentTimeMillis();
                    RPCBattleFight.Response luaResponse = BattleService.instance.getEngineWrapper().processFightRequest(battleRequest);
                    luaCost.add(System.currentTimeMillis() - t);
                    luaBattleTime = luaResponse.totalTime;
                } catch (Exception e) {
                    luaOk = false;
                }
            }
            if (javaOk) {
                try {
                    long t = System.currentTimeMillis();
                    RPCBattleFight.Response javaResponse = JavaBattleEngineWrapper.processFightRequest(battleRequest);
                    javaCost.add(System.currentTimeMillis() - t);
                    javaBattleTime = javaResponse.totalTime;
                } catch (Exception e) {
                    javaOk = false;
                }
            }
        }

        response.resultList = new ArrayList<>();
        response.resultList.add("输入数据的长度是 " + getRequestSize(battleRequest));
        if (!javaOk) {
            response.resultList.add("Java 版本计算失败");
        } else {
            response.resultList.add(String.format("Java 版本%d次计算结果平均值为%d, 战斗时长为%d毫秒", javaCost.size() - 2, computeBattleAverageCost(javaCost), javaBattleTime));
        }

        if (!luaOk) {
            response.resultList.add("Lua 版本计算失败");
        } else {
            response.resultList.add(String.format("Lua 版本%d次计算结果平均值为%d, 战斗时长为%d毫秒", javaCost.size() - 2, computeBattleAverageCost(luaCost), luaBattleTime));
        }
    }

    private static long computeBattleAverageCost(List<Long> cost) {
        long sum = cost.stream().reduce(0L, Long::sum);
        long min = cost.stream().min(Comparator.comparing(Long::longValue)).get();
        long max = cost.stream().max(Comparator.comparing(Long::longValue)).get();
        return (sum - min - max) / (cost.size() - 2);
    }

    private void testBattleCompare(Request request, Response response) throws IOException {
        RPCBattleFight.Request battleRequest = parseBase64BattleReplay(request.v1);
        if (battleRequest == null) {
            response.result = "输入数据无法正确转换为数据库保存的BattleData类型或者录像文件中使用的PCBattleFight.Request类型";
            return;
        }
        boolean removeGVGItem = request.v4 == 1;
        if (removeGVGItem) {
            BattleData battleData = battleRequest.battleData;
            for (BattleTroopData data : battleData.marchingTroops) {
                data.userView.battlePvpItemBuffs = null;
                data.userView.battlePvpTkItemBuffs = null;
            }
        }
        response.fightRequestMessage = GameUtility.transferToValidMessageMap(battleRequest);
        response.resultList = new ArrayList<>();
        RPCBattleFight.Response javaBattleResponse = null;
        boolean javaOk = true;
        try {
            javaBattleResponse = JavaBattleEngineWrapper.processFightRequest(battleRequest);
            response.fightResponseJavaMessage = GameUtility.transferToValidMessageMap(javaBattleResponse);
            response.resultList.add("Java版本战斗计算成功!");
        } catch (Exception e) {
            LoggerService.error("process battle java engine version error!", e);
            response.resultList.add("Java版本战斗计算失败!");
            javaOk = false;
        }

        RPCBattleFight.Response luaBattleResponse = null;
        boolean luaOk = true;
        try {
            luaBattleResponse = BattleService.instance.getEngineWrapper().processFightRequest(battleRequest);
            response.fightResponseMessage = GameUtility.transferToValidMessageMap(luaBattleResponse);
            response.resultList.add("Lua版本战斗计算成功!");
        } catch (Exception e) {
            LoggerService.error("process battle error!", e);
            response.resultList.add("Lua版本战斗计算失败!");
            luaOk = false;
        }


        if (luaOk && javaOk) {
            String problem = compareBattleResult(luaBattleResponse, javaBattleResponse);
            response.result = problem != null ? problem : "没有发现不同";
        }
    }

    public static String compareBattleResult(RPCBattleFight.Response luaBattleResponse, RPCBattleFight.Response javaBattleResponse) {
        BattleData luaBattleData = luaBattleResponse.finalBattleData;
        BattleData javaBattleData = javaBattleResponse.finalBattleData;
        if (!luaBattleData.attackerWin.equals(javaBattleData.attackerWin)) {
            return "战斗结果不一样!lua attackerWin=" + luaBattleData.attackerWin + " java attackWin=" + javaBattleData.attackerWin;
        } else if (!luaBattleResponse.totalTime.equals(javaBattleResponse.totalTime)) {
            return "战斗时间不一样! lua totalTime=" + luaBattleResponse.totalTime + " java totalTime=" + javaBattleResponse.totalTime;
        } else if (Math.abs(luaBattleData.leftBossHpRate - javaBattleData.leftBossHpRate) > 1e-6) {
            return "leftBossHpRate不一样! lua leftBossHpRate=" + luaBattleData.leftBossHpRate + " java leftBossHpRate=" + javaBattleData.leftBossHpRate;
        } else if (Math.abs(luaBattleData.leftAttackBossHpRate - javaBattleData.leftAttackBossHpRate) > 1e-6) {
            return "leftAttackBossHpRate不一样!lua leftAttackBossHpRate=" + luaBattleData.leftAttackBossHpRate + " java leftAttackBossHpRate="
                    + javaBattleData.leftAttackBossHpRate;
        } else {
            String compareScoreResult = compare(luaBattleData.scores, javaBattleData.scores);
            if (compareScoreResult != null) {
                if (!StringUtils.isEmpty(luaBattleResponse.scoreStr)) {
                    Map<Long, Map<Integer, List<Double>>> scores = parseBattleScoreStr(luaBattleResponse.scoreStr);
                    String compareScoreResultNew = compare(scores, javaBattleData.scores); //从Lua字符串中取出的scores
                    if (compareScoreResultNew == null) {
                        LoggerService.debug("Msgpack字段积分不同，但是基于Msgpack字符串比较积分相同");
                        compareScoreResult = null;
                    } else {
                        compareScoreResult = "基于Msgpack字段比较结果:" + compareScoreResult + "  基于Msgpack字符串比较结果:" + compareScoreResultNew;
                    }
                }
            }
            if (compareScoreResult != null) {
                return compareScoreResult;
            } else {
                String compareRetreatResult = compareRetreatedUserSoldiers(luaBattleData.retreatedUserSoldiers, javaBattleData.retreatedUserSoldiers);
                if (compareRetreatResult != null) {
                    return compareRetreatResult;
                }
            }

            return compareWorldDamage(luaBattleData.worldBossDamager, javaBattleData.worldBossDamager);
        }
    }

    public static Map<Long, Map<Integer, List<Double>>> parseBattleScoreStr(String s) {
        Map<Long, Map<Integer, List<Double>>> m = new TreeMap<>();
        for (String userSingleScores : s.split(";")) {
            String[] userIdAndScores = userSingleScores.split(":");
            long userId = Long.parseLong(userIdAndScores[0]);
            m.put(userId, new TreeMap<>());
            String[] gidAndScores = userIdAndScores[1].split(",");
            for (int i = 0; i < gidAndScores.length; i += 4) {
                int gid = Integer.parseInt(gidAndScores[i]);
                List<Double> scores = new ArrayList<>();
                scores.add(Double.parseDouble(gidAndScores[i + 1]));
                scores.add(Double.parseDouble(gidAndScores[i + 2]));
                scores.add(Double.parseDouble(gidAndScores[i + 3]));
                m.get(userId).put(gid, scores);
            }
        }
        return m;
    }

    public static String compareWorldDamage(double luaDamage, double javaDamage) {
        boolean isSame = (luaDamage == 0d || javaDamage != 0d) && (luaDamage != 0d || javaDamage == 0d);
        if (isSame && luaDamage != javaDamage) {
            isSame = Math.abs((javaDamage - luaDamage) / luaDamage) < 1e-7; //世界boss伤害血量的绝对值一般都非常高，所以用这种比例差距比较的算法
        }
        return isSame ? null:"worldBossDamage error!luaDamage=" + luaDamage + ", javaDamage=" + javaDamage;
    }

    private static Map<Integer, Integer> normalizeSoldiersMap(Map<Integer, Integer> map) {
        Map<Integer, Integer> result = new TreeMap<>();
        for (Entry<Integer, Integer> entry : map.entrySet()) {
            if (entry.getValue() > 0) {
                result.put(entry.getKey(), entry.getValue());
            }
        }
        return result;
    }

    private static Map<Long, Map<Integer, Integer>> normalizeRetreatedUserSoldiersMap(Map<Long, Map<Integer, Integer>> map) {
        Map<Long, Map<Integer, Integer>> result = new TreeMap<>();
        for (Entry<Long, Map<Integer, Integer>> entry : map.entrySet()) {
            long userId = entry.getKey();
            if (entry.getValue() != null) {
                Map<Integer, Integer> userSoldiers = normalizeSoldiersMap(entry.getValue());
                if (userSoldiers.size() > 0) {
                    result.put(userId, userSoldiers);
                }
            }
        }
        return result;
    }

    public static String compareRetreatedUserSoldiers(Map<Long, Map<Integer, Integer>> luaRetreatedSoldiers, Map<Long, Map<Integer, Integer>> javaRetreatedSoldiers) {
        luaRetreatedSoldiers = normalizeRetreatedUserSoldiersMap(luaRetreatedSoldiers);
        javaRetreatedSoldiers = normalizeRetreatedUserSoldiersMap(javaRetreatedSoldiers);
        if (luaRetreatedSoldiers.size() != javaRetreatedSoldiers.size()) {
            return "撤退的用户数不同!lua=" + JsonUtils.toString(luaRetreatedSoldiers) + ", java=" + JsonUtils.toString(javaRetreatedSoldiers);
        }

        for (Entry<Long, Map<Integer,Integer>> entry: luaRetreatedSoldiers.entrySet()) {
            long userId = entry.getKey();
            Map<Integer, Integer> luaSoldiersMap = normalizeSoldiersMap(entry.getValue());
            if (!javaRetreatedSoldiers.containsKey(userId)) {
                return "撤退士兵错误!玩家" + userId + " 在Java结果中无法找到记录!";
            }
            Map<Integer, Integer> javaSoldierMap = normalizeSoldiersMap(javaRetreatedSoldiers.get(userId));
            if (!JsonUtils.toString(luaSoldiersMap).equals(JsonUtils.toString(javaSoldierMap))) {
                return "撤退士兵错误!在比较玩家" + userId + "的撤退士兵数据时候发现不一致!Lua值:" + JsonUtils.toString(luaSoldiersMap) + ", Java值:" + JsonUtils.toString(javaSoldierMap);
            }
        }
        return null;
    }

    public static String compare(Map<Long, Map<Integer, List<Double>>> luaScores, Map<Long, Map<Integer, List<Double>>> javaScores) {
        if (luaScores.size() != javaScores.size()) {
            return "积分的用户数不同!";
        }

        for (Entry<Long, Map<Integer, List<Double>>> entry : luaScores.entrySet()) {
            long userId = entry.getKey();
            Map<Integer, List<Double>> userLuaScoreMap = entry.getValue();
            if (!javaScores.containsKey(userId)) {
                return "积分错误！玩家" + userId + " 在Java结果中无法找到记录!";
            }
            Map<Integer, List<Double>> userJavaScoreMap = javaScores.get(userId);

            String compareUserScoreErrorMsg = compareUserScore(userLuaScoreMap, userJavaScoreMap);
            if (compareUserScoreErrorMsg != null) {
                return "积分错误!比较玩家" + userId + "的积分的时候发现不一致!" + compareUserScoreErrorMsg;
            }
        }
        return null;
    }

    private static String compareUserScore(Map<Integer, List<Double>> userLuaScoreMap, Map<Integer, List<Double>> userJavaScoreMap) {
        if (userLuaScoreMap.size() != userJavaScoreMap.size()) {
            return "lua和Java的score数量不同,Lua是" + userLuaScoreMap.size() + ", Java是" + userJavaScoreMap.size();
        }
        for (Entry<Integer, List<Double>> entry : userLuaScoreMap.entrySet()) {
            int gid = entry.getKey();
            List<Double> luaList = entry.getValue();
            List<Double> javaList = userJavaScoreMap.get(gid);
            if (javaList == null) {
                return "gid " + gid + " 在Lua score有数据，在Java中没有";
            }
            if (luaList.size() != javaList.size()) {
                return "gid " + gid + "数据不同!lua=" + luaList + ", java=" + javaList;
            }
            for (int i = 0; i < luaList.size(); ++i) {
                if (Math.abs(luaList.get(i) - javaList.get(i)) > 1e-6) {
                    return "gid " + gid + "数据不同!lua=" + luaList + ", java=" + javaList;
                }
            }
        }
        return null;
    }

    private void testSendPush(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v3);
        if (user == null) {
            response.result = "用户不存在！";
        } else {
            int msgId = 0;
            if (request.v4 > 0) {
                msgId = request.v4.intValue();
            } else if (request.v5 != null && request.v5.intValue() > 0) {
                msgId = request.v5.intValue();
            }
            NoticeType type = null;
            try {
                type = IdEnum.get(NoticeType.class, msgId);
            } catch (Exception e) {
            }
            Number param = null;
            if (request.v6 == null) {
                param = 0;
            } else {
                param = request.v6;
            }
            if (type == null) {
                response.result = "没有找到合法的消息类型!";
            } else {
                if (!UserSwitchService.instance.isOpen(user.getId(), type)) {
                    response.result = String.format("玩家%s的推送设置屏蔽了 %s 类型的消息, 提交发送请求失败！！！！！", user.getName(), type);
                    return;
                }

                OfflineMsgService.instance.recordMessage(user.getId(), type, param);
                response.result = String.format("提交发送请求成功！用户%s发送 %s 类型消息，玩家当前的channel是%s", user.getName(), type, user.getLoginChannel());
            }
        }
    }

    private void testQueryCityBuff(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v3);
        if (user == null) {
            response.result = "用户不存在！";
        } else {
            response.resultList = Lists.newArrayList();
            List<CityBuff> effects = CityBuffService.instance.findByOwnerId(CityBuff.class, user.getId());
            long now = Time.nowLong();
            for (CityBuff buff : effects) {
                String buffName;
                String statusString;
                if (buff.getGid() == TechEffectType.weak.getId() || buff.getGid() == TechEffectType.defenceWeak.getId()) {
                    buffName = "科技效果" + IdEnum.get(TechEffectType.class, buff.getGid()).toString() + " " + buff.getGid();
                } else {
                    buffName = "道具" + IdEnum.get(GlobalType.class, buff.getGid()).toString() + " " + buff.getGid();
                }

                if (buff.isPermanentSkin() || buff.getExpireTime() < 0) {
                    statusString = "永久生效";
                } else {
                    long remainTime = buff.getExpireTime() - now;
                    statusString = remainTime > 0 ? "还剩" + (remainTime / 1000) + "秒 " : "已经过期";
                }
                response.resultList.add(buffName + "  " + statusString);
            }
            if (effects.size() == 0) {
                response.result = "没找到任何city buff数据!";
            }
        }
    }

    private void testDeleteCityBuff(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v3);
        if (user == null) {
            response.result = "用户不存在！";
        } else {
            List<CityBuff> effects = CityBuffService.instance.findByOwnerId(CityBuff.class, user.getId());
            int gid = request.v5.intValue();
            for (CityBuff buff : effects) {
                if (buff.getGid() == gid) {
                    CityBuffService.instance.delete(buff);
                    response.result = "已经成功删除玩家的buff,gid=" + gid;
                    return;
                }
            }
            response.result = "没有找到gid:" + gid + " 的buff";
        }
    }

    private void testAddCityFakeBurning(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v3);
        if (user == null) {
            response.result = "用户不存在！";
        } else {
            MapNode mapNode = MapNodeManager.getInstance().getMapNodeWrite(user.getCityNodeId());
            if (mapNode.isCity() && mapNode.getUserId() == user.getId()) {
                WallInfo wall = WallService.instance.getWallInfo(user);
                if (wall == null) {
                    return;
                }
                CityNode cityNode = (CityNode) mapNode;
                if (!cityNode.isBurning() && !wall.isBurning()) {
                    cityNode.setBurning(true);
                    cityNode.needSync();
                    cityNode.update();
                    response.result = "已经成功把玩家大地图城堡设置为错误的燃烧状态";
                    return;
                }
            }
            response.result = "未知错误，可能玩家城堡本身就已经处于燃烧状态或者本身就有错误";
        }
    }

    private void testInCityWarActivityWeaponPower(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v2);
        if (user == null) {
            response.result = "用户不存在！";
            return;
        }
        InCityWarActivityConf conf = InCityWarActivityManager.instance.getCurrentActivityConf();
        if (conf == null) {
            response.result = "当前没有生效的城内战活动!";
            return;
        }
        UserIncityWarActivity userActInfo = InCityWarActivityService.instance.findOrCreateUserIncityWarActivity(user.getId(), conf.id(), true);
        int weaponLevel = 0;
        if (userActInfo != null) {
            weaponLevel = userActInfo.getWeaponLevel();
        }
        UserIncityWarCoreChip userCoreChip = InCityWarActivityService.instance.findOrCreateUserIncityWarCoreChip(user.getId(), false);
        int coreChipLevel = 0;
        if (userCoreChip != null) {
            coreChipLevel = userCoreChip.getLevel();
        }
        String[] log = new String[1];
        int validPower = InCityWarActivityService.instance.calcValidPower(weaponLevel, coreChipLevel, log);
        String power1 = String.format("玩家%d巨炮等级%d, 芯片等级%d, 则客户端展示的战力为%d, 可获得的最大积分为%d. 公式参数: %s.",
                user.getId(), weaponLevel + 1, coreChipLevel, validPower, conf.getMaxScore(validPower), log[0]);
        int totalPower = InCityWarActivityService.instance.calcTotalPower(weaponLevel + 1, coreChipLevel);
        String power2 = String.format("玩家%d巨炮等级%d, 芯片等级%d, 预防作弊时参考的总战力%d, 可获得的最大积分为%d.",
                user.getId(), weaponLevel + 1, coreChipLevel, totalPower, conf.getMaxScore(totalPower));
        response.resultList = Lists.newArrayList();
        response.resultList.add(power1);
        response.resultList.add(power2);
        
    }
    
    private void testChInCityWarActivityWeaponLevel(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v2);
        if (user == null) {
            response.result = "用户不存在！";
            return;
        }
        InCityWarActivityConf conf = InCityWarActivityManager.instance.getCurrentActivityConf();
        if (conf == null) {
            response.result = "当前没有生效的城内战活动!";
            return;
        }
        int newLevel = request.v4.intValue();
        List<InCityWarActivityWeaponLevelConf> weaponLevelConfs = ConfigManager.getInstance().getInCityWarActivityWeaponLevelConfs();
        Optional<InCityWarActivityWeaponLevelConf> weaponLevelConf = weaponLevelConfs.stream().filter(w -> {
            return newLevel == w.getLevel();
        }).findAny();
        if (!weaponLevelConf.isPresent()) {
            response.result = "输入的等级没有对应配置";
            return;
        }
        UserIncityWarActivity userActivity = InCityWarActivityService.instance.findOrCreateUserIncityWarActivity(user.getId(), conf.id(), true);
        int oldLevel = userActivity.getWeaponLevel();
        userActivity.setWeaponLevel(newLevel - 1);
        InCityWarActivityService.instance.update(userActivity);
        response.result = "[" + user.getName() + "]的城内战巨炮等级由 " + (oldLevel + 1) + "级改成了 " + (userActivity.getWeaponLevel() + 1) + "级.";
    }

    private void testResetInCitywarActivityGuide(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v2);
        if (user == null) {
            response.result = "用户不存在！";
            return;
        }
        InCityWarActivityConf conf = InCityWarActivityManager.instance.getCurrentActivityConf();
        if (conf == null) {
            response.result = "当前没有生效的城内战活动!";
            return;
        }
        UserNoviceGuidanceStatusData userGuidance = NoviceGuidanceStatusService.instance.getUserNoviceGuidanceStatusDataByActType(user.getId(), conf.getBase().getType().id());
        if (userGuidance != null) {
            userGuidance.setStatus(0);
            userGuidance.setUpdateTimeInt(0);
            NoviceGuidanceStatusService.instance.update(userGuidance);
        }
        response.result = "引导已重置";
    }

    private void testResetInCitywarActivityWeapon(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v3);
        if (user == null) {
            response.result = "用户不存在！";
        } else {
            InCityWarActivityConf conf = InCityWarActivityManager.instance.getCurrentActivityConf();
            if (conf == null) {
                response.result = "当前没有生效的城内战活动!";
            } else {
                UserIncityWarActivity userActivity = InCityWarActivityService.instance.findOrCreateUserIncityWarActivity(user.getId(), conf.getBase().getId(), true);
                userActivity.setWeaponExp(0);
                userActivity.setWeaponLevel(0);
                InCityWarActivityService.instance.update(userActivity);
                response.result = "已经重置了玩家的武器等级";
            }
        }
    }

    private void testResetInCityWarActivityRefund(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v3);
        if (user == null) {
            response.result = "用户不存在！";
        } else {
            InCityWarActivityConf conf = InCityWarActivityManager.instance.getCurrentActivityConf();
            if (conf == null) {
                response.result = "当前没有生效的城内战活动!";
            } else {
                UserIncityWarActivity userActivity = InCityWarActivityService.instance.findOrCreateUserIncityWarActivity(user.getId(), conf.getBase().getId(),
                        true);
                if (!userActivity.isRefund()) {
                    response.result = "玩家本次活动还没有回收元件，不需要重置";
                    return;
                }
                userActivity.setRefund(false);
                userActivity.setRefundCount(0);
                int c = InCityWarActivityService.instance.getAndRefreshRefundCount(userActivity);
                if (c == 0) {
                    response.result = "上一次活动没有数据，回收元件数量为0!";
                } else {
                    InCityWarActivityService.instance.update(userActivity);
                    response.result = "已经重置了玩家回收元件状态，玩家期望领取的元件数量为" + c;
                }
            }
        }
    }

    private void testClearCityWarCd(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v3);
        if (user == null) {
            response.result = "用户不存在！";
        } else {
            response.resultList = Lists.newArrayList();
            UserInCityTDInfo info = InCityTDService.instance.findById(user.getId());
            if (info == null) {
                response.result = "城内战斗未开启！";
                return;
            }
            info.setNextStartTime(Time.nowInt());
            response.result = "成功清除城内战斗CD";
            InCityTDService.instance.update(info);
        }
    }

    private void testClearCityWarCoreChip(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v3);
        if (user == null) {
            response.result = "用户不存在！";
        } else {
            response.resultList = Lists.newArrayList();
            InCityWarActivityService.instance.clearCoreChip(user.getId());
            response.result = "成功清除城内战斗核心芯片及强化芯片";
        }
    }

    private void testClearCityWarFightCount(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v3);
        if (user == null) {
            response.result = "用户不存在！";
        } else {
            InCityWarActivityConf conf = InCityWarActivityManager.instance.getCurrentActivityConf();
            if (conf == null) {
                response.result = "当前没有生效的城内战活动!";
            } else {
                UserIncityWarActivity userActivity = InCityWarActivityService.instance.findOrCreateUserIncityWarActivity(user.getId(), conf.getBase().getId(),
                        false);
                if (userActivity == null) {
                    response.result = "当前用户没有执行城内战,无法设置";
                    return;
                }
                userActivity.setFightCount(0);
                userActivity.setBuyCount(0);
                InCityWarActivityService.instance.update(userActivity);
                response.result = "成功清除城内战斗次数和购买次数";
            }
        }
    }

    private void testClearCurReparation(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v3);
        if (user == null) {
            response.result = "用户不存在！";
        } else {
            response.resultList = Lists.newArrayList();
            AllianceReparation info = UserProtectService.instance.getCurdayAllianceReparation(user.getId());
            if (info == null) {
                response.result = "当日未有补偿！";
            } else {
                UserProtectService.instance.delete(info);
                response.result = "成功清除当日补偿";
            }
        }
    }

    private void testAiQueryAlliance(RequestContext context, Request request, Response response) {
        int alliaceCreateTime = Integer.parseInt(request.v3);
        int filterMemberNum = request.v4.intValue();//预留位置
        int curMemberNum = Integer.parseInt(request.v9);//联盟当前人数
        int avgScore = request.v6.intValue();//成员平均积分
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        int now = 0;
        if (request.v8 != null && !"".equals(request.v8) && !"0".equals(request.v8)) {
            try {
                now = (int) (sdf.parse(request.v8).getTime() / 1000);
            } catch (ParseException e) {
                e.printStackTrace();
            }
        }
        if (now == 0) {
            now = Time.nowInt();
        }
        List<String> ret = Lists.newArrayList();
        ret = AllianceAIInviteManager.instance.queryAllianceString(now, alliaceCreateTime, filterMemberNum, curMemberNum, avgScore);
        response.result = "按条件抓取联盟ID如下";
        response.resultList = ret;
    }

    private void testAiQueryUser(RequestContext context, Request request, Response response) {
        int language = Integer.parseInt(request.v3);//语种
        int lastLoginTime = request.v4.intValue();//上次登录时间
        int cityLevel = request.v5.intValue();//城堡等级
        int inviteNum = GlobalConf.instance.getAlliRecomFilterPlayerInviteNum();//被邀请数量

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        int now = 0;
        if (request.v8 != null && !"".equals(request.v8) && !"0".equals(request.v8)) {
            try {
                now = (int) (sdf.parse(request.v8).getTime() / 1000);
            } catch (ParseException e) {
                e.printStackTrace();
            }
        }
        if (now == 0) {
            now = Time.nowInt();
        }

        List<String> ret = Lists.newArrayList();
        ret = AllianceAIInviteManager.instance.queryUserString(now, language, lastLoginTime, cityLevel, inviteNum);

        response.result = "按条件抓取玩家ID如下";
        response.resultList = ret;
    }

    private void testAiInvite(RequestContext context, Request request, Response response) {
        AllianceAIInviteManager.instance.testAIInvite(request);
        response.result = "执行成功！";
    }

    private void testListAllianceBuff(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v3);
        if (user == null) {
            response.result = "用户不存在！";
        } else if (!user.hasAlliance()) {
            response.result = "用户没有联盟";
        } else {
            response.resultList = Lists.newArrayList();
            WorldAlliance alliance = WorldAllianceManager.getInstance().getAllianceRead(user.getAllianceId());
            response.resultList.add("玩家联盟是 " + alliance.getName());
            if (alliance.getAllianceCitySkin() > 0) {
                response.resultList.add("联盟当前活跃的主城皮肤gid=" + alliance.getAllianceCitySkin() + ", 生效时间剩余 " + alliance.getAllianceCitySkinLeftTime() + "秒");
            } else {
                response.resultList.add("联盟没有活跃的主城皮肤");
            }

            if (alliance.getAllianceFlagSkin() > 0) {
                response.resultList.add("联盟当前活跃的旗帜皮肤gid=" + alliance.getAllianceFlagSkin() + ", 生效时间剩余 " + alliance.getAllianceFlagSkinLeftTime() + "秒");
            } else {
                response.resultList.add("联盟没有活跃的旗帜皮肤");
            }
            
            if (alliance.getAllianceEffectSkin() > 0) {
                response.resultList.add("联盟当前活跃的主城特效gid=" + alliance.getAllianceEffectSkin() + ", 生效时间剩余" + alliance.getAllianceEffectSkinLeftTime() + "秒");
            } else {
                response.resultList.add("联盟没有活跃的主城特效");
            }

            List<AllianceBuff> buffs = AllianceBuffService.instance.queryAllianceBuffs(alliance.getId());
            response.resultList.add("从数据库检测到" + buffs.size() + " 个活跃的alliance buff!");
            for (AllianceBuff b : buffs) {
                response.resultList.add(b.toString());
            }
        }
    }
    
    private void testModifyKingdomBuff(RequestContext context, Request request, Response response) {
        int gid = request.v4.intValue();
        long time = request.v5.intValue() * Time.Minute;
        KingdomBuffService.instance.addKingdomBuff(gid, 0, time);
        response.result = "添加或者删除王城buff成功";
    }

    private void testModifyAllianceBuff(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v3);
        if (user == null) {
            response.result = "用户不存在！";
        } else if (!user.hasAlliance()) {
            response.result = "用户没有联盟";
        } else {
            int gid = request.v4.intValue();
            long time = request.v5.intValue() * Time.Minute;
            AllianceBuffService.instance.addAllianceBuff(user.getAllianceId(), gid, 0, time);
            response.result = "添加或者删除联盟buff成功，请用查询功能了解当前联盟buff状态";
        }
    }

    private void testUpdateInviteTime(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v3);
        if (user == null) {
            response.result = "用户不存在！";
        } else {
            long allianceId = user.getAllianceId();
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            long now = 0;
            if (request.v8 != null && !"".equals(request.v8) && !"0".equals(request.v8)) {
                try {
                    now = sdf.parse(request.v8).getTime();
                } catch (ParseException e) {
                    e.printStackTrace();
                }
            }
            WorldAlliance worldAlliance = WorldAllianceManager.getInstance().getAllianceWrite(allianceId);
            if (worldAlliance == null) {
                response.result = "未找到该联盟！";
            } else {
                worldAlliance.setLastInviteTime(now);
                worldAlliance.update();
                response.result = "执行成功！";
            }
        }
    }

    private void updateAllianceStore(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v3);
        if (user == null) {
            response.result = "用户不存在！";
        } else {
            long allianceId = user.getAllianceId();

            AllianceInfo alliance  = AllianceService.instance.getAllianceInfo(allianceId);
            if (alliance == null) {
                response.result = "未找到该联盟！";
            } else {
                switch(request.v8){
                    case "taxFood":
                        alliance.setTaxFood(request.v4.intValue());
                        break;
                    case "taxOil":
                        alliance.setTaxOil(request.v4.intValue());
                        break;
                    case "taxIron":
                        alliance.setTaxIron(request.v4.intValue());
                        break;
                    case "taxRareEarth":
                        alliance.setTaxRareEarth(request.v4.intValue());
                        break;
                    case "taxMojo":
                        alliance.setTaxMojo(request.v4.intValue());
                        break;
                    default:
                        break;

                }
                AllianceService.instance.update(alliance);
                response.result = "执行成功！";
            }
        }
    }

    private void testSetLastSyncTime(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v3);
        if (user == null) {
            response.result = "用户不存在！";
        } else {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            long now = 0;
            if (request.v8 != null && !"".equals(request.v8) && !"0".equals(request.v8)) {
                try {
                    now = sdf.parse(request.v8).getTime();
                } catch (ParseException e) {
                    e.printStackTrace();
                }
            }
            user.setLastSyncTime((int) (now / 1000));
            AccountService.instance.update(user);
            OfflineMsgPushManager.updateUserRecordGm(user.getId(), (int) (now / 1000));
            response.result = "执行成功！";
        }
    }

    private void testCheckComeback(RequestContext context, Request request, Response response) {
        SystemPushNotificationService.instance.checkAndSendCallBackNotificationByConf();
    }

    private void testAddTitleBuff(RequestContext context, Request request, Response response) {

        List<GlobalType> gids = Lists.newArrayList(
                GlobalType.itemTitleSuitEffect1,// 战神
                GlobalType.itemTitleSuitEffect2, //星主
                GlobalType.itemTitleSuitEffect3, //末日征服者
                GlobalType.itemTitleSuitEffect5,//先锋指挥官
                GlobalType.itemTitleCatchFish // 捕鱼铭牌
        );
        Set<Long> userIds = WorldUserManager.getInstance().getAllUserIds();
        for (long userId : userIds) {
            Random rand = new Random();
            GlobalType gid = gids.get(rand.nextInt(gids.size()));
            CityBuffService.instance.addTitleSkinBuff(userId, gid);
        }
        response.result = "操作成功";
    }

    private void testAddCityBuff(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v3);
        if (user == null) {
            response.result = "用户不存在！";
        } else {
            int gid = request.v4.intValue();
            if (gid == 0) {
                gid = request.v5.intValue();
            }

            GlobalType gidType = (GlobalType) IdEnum.tryGet(GlobalType.class, gid);
            if (gidType == null) {
                response.result = "没有找到 " + gid + "对应的道具配置!";
            } else {
                UsableItemProcessor processor = ItemService.instance.getUsableItemProcessor(gidType);
                if (processor == null) {
                    response.result = "没有找到 " + gid + "对应的道具使用配置!";
                } else {
                    int level = ConfUtil.getDataLevel(request.v6.intValue());
                    long buffTime = request.v7 * Time.Second;
                    processor.use(user.getId(), gid, level, 1, buffTime);
                    response.result = "添加" + gid + " 对应的city buff成功，请使用查询api了解当前激活的city buff";
                }
            }
        }
    }


    private void testSetZombieLevel(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v3);
        if (user == null) {
            response.result = "用户不存在！";
        } else {
            ZombiePet pet = ZombiePetService.instance.getZombiePet(user.getId(), request.v4.intValue());
            if (pet == null) {
                response.result = "宝宝不存在！";
                return;
            }
            int healthLv = ConfUtil.getDataLevel(request.v5.intValue());
            int intimacyLv = ConfUtil.getDataLevel(request.v6.intValue());
            ZombiePetHealthLevelConf levelConf = ZombiePetService.instance.getZombiePetHealthLevelConf(pet.getGid(), healthLv);
            if (levelConf == null) {
                response.result = "相关健康等级不存在！检查一下数值设置!";
                return;
            }

            pet.setHealthLevel(healthLv);
            pet.setIntimacyLevel(intimacyLv);

            ZombiePetService.instance.updateZombiePet(pet);

            List<ZombiePetSkill> skills = ZombiePetService.instance.getZombiePetSkills(user.getId());
            List<ZombiePetSkill> removeSkills = Lists.newArrayList();
            for (ZombiePetSkill skill : skills) {
                if (skill.getPetGid() == pet.getGid() && !levelConf.getAllOpenSkillMap().containsKey(skill.getGid())) {
                    removeSkills.add(skill);
                }
            }
            if (removeSkills.size() > 0) {
                response.resultList = Lists.newArrayList();
                for (ZombiePetSkill skill : removeSkills) {
                    ZombiePetService.instance.getStorageManager().delete(skill);
                    response.resultList.add("因为健康度降低，删除宝宝技能 " + skill.getGid() + " 数据!");
                }
            }
            ZombiePetService.instance.processLogin(user);
        }
        response.result = "执行成功！";
    }


    private void testResetZombie(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v3);
        if (user == null) {
            response.result = "用户不存在！";
        } else {
            ZombiePet pet = ZombiePetService.instance.getZombiePet(user.getId(), request.v4.intValue());
            if (pet == null) {
                response.result = "宝宝不存在！";
                return;
            }
            pet.reset();

            ZombiePetService.instance.updateZombiePet(pet);
        }
        response.result = "执行成功！";
    }

    private void testListZombieSkill(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v3);
        if (user == null) {
            response.result = "用户不存在！";
        } else {
            List<ZombiePetSkill> skills = ZombiePetService.instance.getZombiePetSkills(user.getId());
            if (skills.size() == 0) {
                response.result = "玩家没有任何宝宝的主动技能";
            } else {
                response.resultList = Lists.newArrayList();
                for (ZombiePetSkill skill : skills) {
                    StringBuilder sb = new StringBuilder();
                    sb.append("宝宝:").append(skill.getPetGid()).append("  技能:").append(skill.getGid()).append("  当前状态:");
                    if (skill.getState() == ZombiePetSkillStatus.available) {
                        sb.append("允许使用");
                    } else if (skill.getState() == ZombiePetSkillStatus.inCD) {
                        sb.append("CD中").append("  结束时间:").append(new Date(skill.getFinishTime()));
                    } else {
                        sb.append(skill.getState().toString()).append("  缺乏详细描述");
                    }
                    response.resultList.add(sb.toString());
                }
            }
        }
    }

    private void testResetZombieSkillCD(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v3);
        if (user == null) {
            response.result = "用户不存在！";
        } else {
            List<ZombiePetSkill> skills = ZombiePetService.instance.getZombiePetSkills(user.getId());
            if (skills.size() == 0) {
                response.result = "玩家没有任何宝宝的主动技能";
            } else {
                int totalSkillCount = skills.size();
                int resetSkillCount = 0;
                for (ZombiePetSkill skill : skills) {
                    if (skill.inCD()) {
                        skill.markStateAvailable();
                        ZombiePetService.instance.update(skill, false);
                        resetSkillCount++;
                    }
                }
                response.result = "宝宝总共有" + totalSkillCount + "个主动技能，其中" + resetSkillCount + "个技能已经进行了重置处理!";
            }
        }
    }

    private void testQueryBattlePass(RequestContext context, Request request, Response response) {
        BattlePassActivityConf conf = BattlePassActivityManager.instance.getCurrentActivity();
        if (conf == null) {
            response.result = "当前不存在BattlePass活动";
            return;
        } else {
            response.resultList = Lists.newArrayList();
            response.resultList.add("battle pass的活动id:" + conf.getId());
            response.resultList.add("抽奖箱钥匙的gid是:" + conf.getChestKeyGid());
        }
    }

    private void testSetBattlepassScore(RequestContext context, Request request, Response response) {
        BattlePassActivityConf conf = BattlePassActivityManager.instance.getCurrentActivity();
        if (conf == null) {
            response.result = "当前不存在BattlePass活动";
            return;
        }

        UserInfo user = parseUserInfo(request.v3);
        if (user == null) {
            response.result = "用户不存在！";
            return;
        }

        UserBattlePassActivity userBattlePass = BattlePassService.instance.findUserBattlePass(user.getId(), conf.getId());
        userBattlePass.setScore(Integer.parseInt(request.v1));
        BattlePassService.instance.update(userBattlePass);
        response.result = "玩家battle pass积分设置为" + userBattlePass.getScore();
    }

    private void testResetBattlepassReward(RequestContext context, Request request, Response response) {
        BattlePassActivityConf conf = BattlePassActivityManager.instance.getCurrentActivity();
        if (conf == null) {
            response.result = "当前不存在BattlePass活动";
            return;
        }

        UserInfo user = parseUserInfo(request.v3);
        if (user == null) {
            response.result = "用户不存在！";
            return;
        }

        UserBattlePassActivity userBattlePass = BattlePassService.instance.findUserBattlePass(user.getId(), conf.getId());
        userBattlePass.testClearRewardId();
        BattlePassService.instance.update(userBattlePass);
        response.result = "玩家battle pass所有领取记录都已经被清除";
    }

    private void testSetBattlepassTaskProgress(RequestContext context, Request request, Response response) {
        BattlePassActivityConf conf = BattlePassActivityManager.instance.getCurrentActivity();
        if (conf == null) {
            response.result = "当前不存在BattlePass活动";
            return;
        }

        UserInfo user = parseUserInfo(request.v3);
        if (user == null) {
            response.result = "用户不存在！";
            return;
        }

        int taskGid = request.v4.intValue();
        List<BattlePassTaskConf> taskConfs = conf.getTaskConfByType(taskGid);
        if (taskConfs == null) {
            response.result = "没有找到 " + taskGid + " 对应的任务配置!";
            return;
        }

        int progress = Integer.parseInt(request.v1);

        Map<Integer, UserBattlePassTask> userTaskMap = BattlePassService.instance.queryTaskMap(user.getId(), conf.getId());
        for (BattlePassTaskConf taskConf : taskConfs) {
            UserBattlePassTask userTask = BattlePassService.instance.findBattlePassTask(user, userTaskMap, conf.getId(), taskConf);
            userTask.setTargetCount(progress);
            userTask.setFinish(progress >= taskConf.getTarget());
            BattlePassService.instance.update(userTask);
        }

        response.result = "类型为" + taskGid + " 的任务都已经把进度设置为" + progress + ", 任务的完成状态也做了对应修改!";
    }

    private void testResetBattlepassTask(RequestContext context, Request request, Response response) {
        BattlePassActivityConf conf = BattlePassActivityManager.instance.getCurrentActivity();
        if (conf == null) {
            response.result = "当前不存在BattlePass活动";
            return;
        }

        UserInfo user = parseUserInfo(request.v3);
        if (user == null) {
            response.result = "用户不存在！";
            return;
        }

        Map<Integer, UserBattlePassTask> userTaskMap = BattlePassService.instance.queryTaskMap(user.getId(), conf.getId());
        for (UserBattlePassTask userTask : userTaskMap.values()) {
            userTask.reset();
            BattlePassService.instance.update(userTask);
        }
        response.result = "玩家所有的任务进度都已经被重置！";
    }

    private void testQueryMessageAuditStatus(RequestContext context, Request request, Response response) throws Exception {
        MessageAuditCheckType checkType = MessageAuditService.instance.getMessageAuditCheckType();
        switch (checkType) {
            case NoCheck:
                response.result = "没有检查";
                break;
            case AllPass:
                response.result = "有检查，默认通过!";
                break;
            case AllForbidden:
                response.result = "有检查，默认都屏蔽";
                break;
            case ZlbClever:
                response.result = "使用智滤宝检查";
                break;
            default:
                response.result = "检查模式" + checkType;
        }
    }

    private void testQueryCaptchaStatus(RequestContext context, Request request, Response response) throws Exception {
        UserInfo user = parseUserInfo(request.v3);
        if (user == null) {
            response.result = "用户不存在！";
        } else {
            response.resultList = queryCaptchaStatus(user.getId());
        }
    }

    private List<String> queryCaptchaStatus(long userId) {
        List<String> r = Lists.newArrayList();
        if (!SystemConfigService.instance.enableAntiBotCaptcha()) {
            r.add("验证码全局控制变量没有打开!");
        }

        UserAntiBotCaptcha captcha = AntiBotCaptchaService.instance.getUserCaptcha(userId);
        if (captcha.hasCaptchaToken()) {
            r.add("玩家当前的验证码是:" + captcha.getCaptchaToken());
            r.add("验证码到期时间是 " + new Date(captcha.getLastCaptchaTime() + GlobalConf.instance.getAntiBotCaptchaCountDown()));
        } else {
            r.add("玩家当前没有验证码!");
        }

        r.add("玩家当天报警次数是 " + captcha.getCount());
        BotActionRecord botActionRecord = AntiBotCaptchaService.instance.testGetActionRecord(userId);
        if (botActionRecord == null) {
            r.add("没有查到玩家攻击记录");
        } else {
            r.add("玩家攻击联盟建筑当前次数是" + botActionRecord.getAttackAllianceNodeCount());
            r.add("当前攻击次数的刷新事件是 " + new Date(botActionRecord.getRefreshTime()));
        }

        return r;
    }

    private void testResetCaptchaCount(RequestContext context, Request request, Response response) throws Exception {
        UserInfo user = parseUserInfo(request.v3);
        if (user == null) {
            response.result = "用户不存在！";
        } else {
            response.resultList = Lists.newArrayList();
            UserAntiBotCaptcha captcha = AntiBotCaptchaService.instance.getUserCaptcha(user.getId());
            captcha.setCount(0);
            AntiBotCaptchaService.instance.update(captcha);
            response.resultList.add("已经将晚间当天告警次数重置为0");
            response.resultList.addAll(queryCaptchaStatus(user.getId()));
        }
    }

    private void testAddCaptchaActionCount(RequestContext context, Request request, Response response) throws Exception {
        UserInfo user = parseUserInfo(request.v3);
        if (user == null) {
            response.result = "用户不存在！";
        } else {
            response.resultList = Lists.newArrayList();
            int count = Integer.parseInt(request.v1);
            AntiBotCaptchaService.instance.recordAttackAllianceNode(user.getId(), count);
            response.resultList.add("成功增加进攻次数");
            response.resultList.addAll(queryCaptchaStatus(user.getId()));
        }
    }

    private void testAllianceTreasureReset(RequestContext context, Request request, Response response) throws Exception {
        UserInfo userInfo = parseUserInfo(request.v3);
        if (userInfo == null) {
            response.result = "用户不存在";
            return;
        }
        response.result = AllianceTreasureActivityManager.instance.testUserAndAllianceReset(userInfo.getId());
    }

    private void testAllianceTreasureUserAddMojo(RequestContext context, Request request, Response response) throws Exception {
        UserInfo userInfo = parseUserInfo(request.v3);
        if (userInfo == null) {
            response.result = "用户不存在";
            return;
        }
        response.result = AllianceTreasureActivityManager.instance.testUserAddMojo(userInfo.getId(), Integer.valueOf(request.v1));
    }

    private void testHeroSuperAttributeRandom(RequestContext context, Request request, Response response) throws Exception {
        int heroGid = Integer.parseInt(request.v2);
        int peices = request.v8 == null ? 0 : Integer.parseInt(request.v8);
        long userId = request.v4 == null ? 0 : request.v4;
        List<Boolean> isLock = new ArrayList<>();
        for (String s : request.v9.split(",")) {
            isLock.add(Integer.parseInt(s) != 0);
        }
        response.resultList = HeroService.instance.testHeroSuperAttributeRandom(userId, heroGid, isLock, peices);
    }

    private void testAddSuperAttribute(RequestContext context, Request request, Response response) throws Exception {
        long userId = Long.parseLong(request.v2);
        int heroGid = Integer.parseInt(request.v3);
        int attriId = Integer.parseInt(request.v8);
        response.result = HeroService.instance.testDirectAddSuperAttribute(userId, heroGid, attriId);
    }

    private void testReforgeSuperAttribute(RequestContext context, Request request, Response response) throws Exception {
        long userId=  Long.parseLong(request.v2);
        int heroGid = Integer.parseInt(request.v3);
        List<Boolean> isLock = new ArrayList<>();
        for (String s : request.v8.split(",")) {
            isLock.add(Integer.parseInt(s) != 0);
        }
        response.resultList = HeroService.instance.testReforgeSuperAttribute(userId, heroGid, isLock);
    }

    private void testSubstituteSuperAttribute(RequestContext context, Request request, Response response) throws Exception {
        long userId=  Long.parseLong(request.v2);
        int heroGid = Integer.parseInt(request.v3);
        HeroService.instance.testSubstituteSuperAttribute(userId, heroGid);
    }

    private void testUpgradeSuperAttribute(RequestContext context, Request request, Response response) throws Exception {
        long userId = request.v4;
        int heroGid = Integer.parseInt(String.valueOf(request.v5));
        int pos = Integer.parseInt(String.valueOf(request.v6));
        List<Integer> heroItems = new ArrayList<>();
        if (request.v2 != null && !request.v2.isEmpty()) {
            for (String s : request.v2.split(",")) {
                heroItems.add(Integer.parseInt(s));
            }
        }
        List<Integer> heroSkillItems = new ArrayList<>();
        if (request.v3 != null && !request.v3.isEmpty()) {
            for (String s : request.v3.split(",")) {
                heroSkillItems.add(Integer.parseInt(s));
            }
        }
        response.result = HeroService.instance.testUpgradeSuperAttribute(userId, heroGid, pos, heroItems, heroSkillItems);
    }

    private void testResetSuperAttribute(RequestContext context, Request request, Response response) throws Exception {
        long userId = request.v4;
        int heroGid = Integer.parseInt(String.valueOf(request.v5));
        response.result = HeroService.instance.testResetHeroSuperAttribute(userId, heroGid);
    }

    private void testBatchRandomSuperAttributeCost(RequestContext context, Request request, Response response) throws Exception {
        int heroGid = Integer.parseInt(String.valueOf(request.v2));
        int type = Integer.parseInt(String.valueOf(request.v5));
        if (type == 0) {
            List<Integer> targetGroups = new ArrayList<>();
            if (request.v3 != null && !request.v3.isEmpty()) {
                for (String s : request.v3.split(",")) {
                    targetGroups.add(Integer.parseInt(s));
                }
            }
            List<Integer> curGroups = new ArrayList<>();
            if (request.v8 != null && !request.v8.isEmpty()) {
                for (String s : request.v8.split(",")) {
                    curGroups.add(Integer.parseInt(s));
                }
            }
            int targetRank = Integer.parseInt(String.valueOf(request.v4));
            int loopTimes = Integer.parseInt(String.valueOf(request.v6));
            int totalPiece = Integer.parseInt(String.valueOf(request.v7));
            response.resultList = HeroService.instance.testBatchRandomGroupSuperAttributeCost(type, heroGid, targetGroups, curGroups, targetRank, loopTimes, totalPiece);
        }
        else if (type == 1) {
            List<Integer> targetIds = new ArrayList<>();
            if (request.v3 != null && !request.v3.isEmpty()) {
                for (String s : request.v3.split(",")) {
                    targetIds.add(Integer.parseInt(s));
                }
            }
            List<Integer> curGroups = new ArrayList<>();
            if (request.v8 != null && !request.v8.isEmpty()) {
                for (String s : request.v8.split(",")) {
                    curGroups.add(Integer.parseInt(s));
                }
            }
            int targetRank = 0;
            int loopTimes = Integer.parseInt(String.valueOf(request.v6));
            int totalPiece = Integer.parseInt(String.valueOf(request.v7));
            response.resultList = HeroService.instance.testBatchRandomGroupSuperAttributeCost(type, heroGid, targetIds, curGroups, targetRank, loopTimes, totalPiece);
        }
    }
    
    private void  testResetNewLotteryPlayTimes(RequestContext context, Request request, Response response) {
        long userId = 0;
        int times = 0, luck = 0;
        if (request.v2 != null && !request.v2.isEmpty()) {
            userId = Long.parseLong(request.v2);
        }
        if (request.v3 != null && !request.v3.isEmpty()) {
            times = Integer.parseInt(request.v3);
        }
        if (request.v8 != null && !request.v8.isEmpty()) {
            luck = Integer.parseInt(request.v8);
        }
        response.result = NewLotteryActivityManager.instance.testSetPlayTimes(userId, times, luck);
    }

    private void testNewLotteryMail(RequestContext context, Request request, Response response) {
        long userId = 0;
        if (request.v2 != null && !request.v2.isEmpty()) {
            userId = Long.parseLong(request.v2);
        }
        response.result = NewLotteryActivityManager.instance.testMail(userId);
    }

    private void testModifyMessageAuditStatus(RequestContext context, Request request, Response response) throws Exception {
        int checkType = Integer.parseInt(request.v1);
        JdbcTemplate template = GameStorageManager.getInstance().getDbTool().getJdbcTemplate();
        template.execute("delete from system_conf where name='message_audit_method'");
        template.update("insert into system_conf (name, int_value1) values(?, ?)", new Object[]{"message_audit_method", checkType});
        MessageAuditService.instance.refreshCheckType();
        testQueryMessageAuditStatus(context, request, response);
        response.result = "完成状态修改，当前的状态是 " + response.result;
    }

    private void testQueryActivityConfStatus(RequestContext context, Request request, Response response) throws Exception {
        long activityId = request.v4.longValue();
        ActivityDebugStatus status = ActivityConfManager.instance.getActivityDebugStatus(activityId);
        if (status == null) {
            response.result = "没有找到活动" + activityId + "的任何载入信息!";
        } else {
            response.resultList = Lists.newArrayList();
            response.resultList
                    .add(MessageFormat.format("活动{0} 的配置操作是  {1}, 更新时间是{2,date,yyyy-MM-dd HH:mm:ss}", status.id, status.operationName,
                            new Date(status.updateTime)));
            if (status.e != null) {
                response.resultList.add("发现异常 " + status.e);
                if (status.e.getStackTrace() != null) {
                    for (StackTraceElement element : status.e.getStackTrace()) {
                        response.resultList.add(element.toString());
                    }
                }
            }
        }
    }

    private void testCrossLaba(RequestContext context, Request request, Response response) throws Exception {
        UserInfo user = parseUserInfo(request.v3);
        if (user == null) {
            response.result = "用户不存在！";
        } else {
            List<CrossLabaActivityConf> confs = CrossLabaActivityManager.instance.getCurActs();
            if (confs.size() == 0) {
                response.result = "没有找到跨服拉霸活动";
            } else if (confs.size() > 1) {
                response.result = "有多个跨服拉霸活动，无法测试!";
            } else {
                int maxRoundCount = request.v4.intValue();
                if (maxRoundCount > 1000) {
                    response.result = "最多支持1000轮测试";
                    return;
                }

                final long activityId = confs.get(0).getId();
                final long userId = user.getId();
                resetCrossLabaUserCount(activityId, userId);

                String serverUrl = request.v1;
                RPCPlayLaba.Request labaRequest = createLabaTestRequest(user, confs.get(0));
                response.resultList = Lists.newArrayList();

                int totalCount = 0;
                for (int i = 0; i < maxRoundCount; ++i) {
                    int c = testPlayLaba(i + 1, response.resultList, serverUrl, labaRequest, confs.get(0).getDayPlayMaxCount());
                    if (c >= 1000) {
                        response.result = "内部错误，单轮抽奖次数超过1000，可能有问题";
                        response.resultList = null;
                        return;
                    }
                    totalCount += c;
                    resetCrossLabaUserCount(activityId, userId);
                }
                response.resultList.add(0, MessageFormat.format("{0}轮抽奖平均的次数是{1}", maxRoundCount, totalCount * 1.0f / maxRoundCount));
            }

        }
    }

    private int testPlayLaba(int index, List<String> resultList, String serverUrl,
                             com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPlayLaba.Request labaRequest, int dayPlayMaxCount)
            throws InterruptedException, ExecutionException {
        int count = 0;
        do {
            count++;
            RPCPlayLaba.Response response = ServerUtility.call("117.50.21.34:9927", labaRequest, RPCPlayLaba.Response.class);
            List<Integer> list = response.crossLabaReward;

            if (list != null && list.size() == 3 && list.get(0).intValue() == GlobalType.freeMojo.id()) {
                int rewardMojoCount = list.get(2);
                resultList.add(MessageFormat.format("第{0}轮抽奖次数{1}, 大奖黄金{2}, 奖池剩余{3}", index, count, rewardMojoCount, response.userData.totalMojo));
                break;
            }
            if (count % dayPlayMaxCount == 0) {
                resetCrossLabaUserCount(labaRequest.activityId, labaRequest.userId);
            }
        } while (count < 1000);
        return count;
    }

    private com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPlayLaba.Request createLabaTestRequest(UserInfo user,
                                                                                                             CrossLabaActivityConf crossLabaActivityConf) {
        RPCPlayLaba.Request request = new RPCPlayLaba.Request();
        request.fromServerId = ConstantConfig.server_id;
        request.userId = user.getId();
        request.useMojo = true;
        request.itemCnt = 0;
        request.mojo = 100000;
        request.activityId = crossLabaActivityConf.getId();

        request.viewAlli = LegendWarService.instance.createLegendAlliInfo(user.getAllianceId());
        request.viewUser = LegendWarService.instance.createLegendUserInfo(user.getId());

        CrossLabaActInfo info = CrossLabaDataManager.instance.findCrossLabaActInfo(request.activityId);
        Assertion.notNull(info, RPCErrorType.ErrorDataError, "user %d act is null", user.getId());
        request.groupId = info.getGroupId();
        request.toServerId = info.getBattleServerId();

        return request;
    }

    private void resetCrossLabaUserCount(final long activityId, final long userId) throws InterruptedException, ExecutionException {
        final String sql = "UPDATE `doomsday_cross_kingdom_war`.`cross_laba_act_user` SET `day_count` = '0' WHERE (user_id=? and activity_id=?)";
        ScheduleEventManager.instance.exeuteEvent(new ScheduleEvent() {
            @Override
            public void exec() {
                AccountService.instance.getStorageManager().getDbTool().executeUpdate(sql, new Object[]{userId, activityId});
            }
        }).get();
    }

    private void testResetCrossMineLocalUser(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v3);
        if (user == null) {
            response.result = "用户不存在！";
        } else {
            CrossMineLocalUser localUser = CrossMineLocalService.instance.getAndRefreshCrossMineLocalUser(user);
            localUser.setAttackCount(0);
            localUser.setBuyCount(0);
            localUser.setErrorRecoverCount(0);
            localUser.setAttackTime(0);
            localUser.setAttackUUID(null);
            CrossMineLocalService.instance.update(localUser);
            response.result = "已经重置玩家的进攻次数和购买次数！";
        }
    }

    private void testBattlepassChestProb(RequestContext context, Request request, Response response) {
        BattlePassActivityConf conf = BattlePassActivityManager.instance.getCurrentActivity();
        if (conf == null) {
            response.result = "当前不存在BattlePass活动";
            return;
        }

        int count = Integer.parseInt(request.v1);
        if (count < 1000) {
            response.result = "请填1000以上数字";
            return;
        }

        Map<String, Integer> countMap = new HashMap<String, Integer>();
        for (int i = 0; i < count; ++i) {
            Reward r = conf.getChestRewards();
            String key = r.toString();
            Integer c = countMap.get(key);
            countMap.put(key, c != null ? c + 1 : 1);
        }
        List<Entry<String, Integer>> entries = new ArrayList<>(countMap.entrySet());
        Collections.sort(entries, new Comparator<Entry<String, Integer>>() {
            @Override
            public int compare(Entry<String, Integer> arg0, Entry<String, Integer> arg1) {
                if (arg0.getValue() > arg1.getValue()) {
                    return -1;
                } else if (arg0.getValue() < arg1.getValue()) {
                    return 1;
                }
                return arg0.getKey().compareTo(arg1.getKey());
            }
        });
        response.resultList = Lists.newArrayList();
        for (Entry<String, Integer> entry : entries) {
            response.resultList.add(String.format("奖励 %s 概率 %.4f", entry.getKey(), entry.getValue() * 1.0d / count));
        }
    }

    /**
     * 直接执行玩家的模拟登录，刷新玩家的累计登录数据，参数为登录时间
     *
     * @param context
     * @param request
     * @param response
     * @throws Exception
     */
    private void testCumulativeLoginTime(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v3);
        if (user == null) {
            response.result = "用户不存在！";
        } else {
            String loginTimeStr = request.v1;
            LocalDateTime loginTime = LocalDateTime.parse(loginTimeStr, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            OffsetDateTime odt = OffsetDateTime.now();
            Long loginSeconds = loginTime.toEpochSecond(odt.getOffset());
            UserCumulativeLoginActivity userCumulativeLoginActivity = CumulativeLoginActivityManager.instance.processLogin(user, loginSeconds.intValue());
            response.result = String.format("操作成功,玩家累积登陆天数：%s，奖励状态：%s", userCumulativeLoginActivity.getCumulativeDays(),
                    userCumulativeLoginActivity.getRewardState());
        }
    }

    /**
     * 测试生产地宫探索数据
     *
     * @param context
     * @param request
     * @param response
     */
    private void testRandomLayer(RequestContext context, Request request, Response response) {
        try {
            int count = Integer.parseInt(request.v1);


            int layerSize = ConfigManager.getInstance().getDungeonExplorerMapCreateConfMap().size();
            for (int i = 0; i < count; i++) {
                UserDungeonExplorerActivity userDungeonExplorerActivity = new UserDungeonExplorerActivity();
                userDungeonExplorerActivity.setUserId(1L);

                for (int j = 1; j <= layerSize; j++) {
                    DungeonExplorerMapCreateConf mapCreateConf = ConfigManager.getInstance().getDungeonExplorerMapCreateConfMap().get(j);
                    userDungeonExplorerActivity.setLayers(mapCreateConf.getFloor());
                    DungeonExplorerService.instance.initLayer(userDungeonExplorerActivity);
                    userDungeonExplorerActivity.setCanEnterNextLayer(1);
                }
            }

            int res = 1;

            if (res == 1) {
                response.result = "重置成功，生成地牢地图数据成功";
            }
        } catch (NumberFormatException e) {
            LoggerService.error("Plz input number", e);
            response.result = "致命错误:请输入整数";
        }
    }

    /**
     * 测试生产地宫探索数据
     *
     * @param context
     * @param request
     * @param response
     */
    private void testGenDungeonExplorer(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v3);
        if (user == null) {
            response.result = "用户不存在！";
        } else {

            int res = DungeonExplorerService.instance.testResetUserActivityData(user.getId());

            if (res == 1) {
                response.result = "重置成功，请重新打开地牢活动查看结果。";
            } else if (res == -1) {
                response.result = "活动没有开启，请先和运营同学确认";
            } else {
                response.result = "致命错误";
            }
        }
    }


    private void testClearBattleReport(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v3);
        if (user == null) {
            response.result = "用户不存在！";
        } else {

            int res = 1;
            try {
                JdbcDBTool dbtool = GameStorageManager.getInstance().getDbTool();
                String sql = "delete from " + UserDungeonExplorerBattleReport.EntryTableName + " where user_id = ?";
                dbtool.executeUpdate(sql, new Object[]{user.getId()});
            } catch (Exception e) {
                LoggerService.error("Fatal error", e);
                res = -2;
            }

            if (res == 1) {
                response.result = "清空成功。";
            } else if (res == -1) {
                response.result = "活动没有开启，请先和运营同学确认";
            } else {
                response.result = "致命错误";
            }
        }
    }

    /**
     * 设置指定玩家进入指定层
     *
     * @param context
     * @param request
     * @param response
     */
    private void testEnter(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v3);
        if (user == null) {
            response.result = "用户不存在！";
        } else {
            int targetLayer = request.v4.intValue();

            if (targetLayer - 1 >= 0 && targetLayer <= ConfigManager.getInstance().getDungeonExplorerMapCreateConfMap().size()) {
                UserDungeonExplorerActivity activity = DungeonExplorerService.instance.getUserDungeonExplorerActivity(user.getId(),
                        DungeonExplorerActivityManager.instance.getCurrentActivityId(),
                        DungeonExplorerActivityManager.instance.getCurPeriod());
                //设置目标层级
                activity.setCanEnterNextLayer(DungeonExplorerCellObject.CanEnterNextStatus.Can.getValue());
                activity.setLayers(targetLayer);
                DungeonExplorerService.instance.initLayer(activity);
                response.result = "设置当前地牢信息成功，当前处于" + targetLayer + "层，当层地图已经刷新";
            } else {
                response.result = "您好，您设置的这个层在策划配置里面不存在，请找策划同学确认下";
            }
        }
    }

    /**
     * 设置指定玩家进入指定层,处于进入下一层且杀死怪物
     *
     * @param context
     * @param request
     * @param response
     */
    private void testEnterAndKillBoss(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v3);
        if (user == null) {
            response.result = "用户不存在！";
        } else {
            int targetLayer = request.v4.intValue();

            if (targetLayer - 1 >= 0 && targetLayer <= ConfigManager.getInstance().getDungeonExplorerMapCreateConfMap().size()) {
                UserDungeonExplorerActivity activity = DungeonExplorerService.instance.getUserDungeonExplorerActivity(user.getId(),
                        DungeonExplorerActivityManager.instance.getCurrentActivityId(),
                        DungeonExplorerActivityManager.instance.getCurPeriod());
                //设置目标层级
                activity.setLayers(targetLayer);
                activity.setCanEnterNextLayer(DungeonExplorerCellObject.CanEnterNextStatus.Can.getValue());
                UserDungeonExplorerLayerData layerData = DungeonExplorerService.instance.initLayer(activity);
                for (DungeonExplorerCellObject cellObject : layerData.getCellDataMap().values()) {
                    if (cellObject.getType() == DungeonExplorerCellObject.CellType.Boss.getType()) {
                        cellObject.setState(DungeonExplorerCellObject.CellState.Complete.getValue());
                        break;
                    }
                }
                DungeonExplorerService.instance.testUpdateUserLayerData(layerData);
                activity.setCanEnterNextLayer(DungeonExplorerCellObject.CanEnterNextStatus.Can.getValue());
                if (targetLayer == 18) {
                    activity.setFightFinalBossTimes(0);
                    activity.setCureTimes(0);
                }
                DungeonExplorerService.instance.testUpdateUserActivity(activity);

                response.result = "设置当前地牢信息成功，当前处于" + targetLayer + "层，当前可以直接进下一层";
            } else {
                response.result = "您好，您设置的这个层在策划配置里面不存在，请找策划同学确认下";
            }
        }
    }

    private void testSetSmallBossHit(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v3);
        if (user == null) {
            response.result = "用户不存在！";
        } else {
            int bossGid = request.v4.intValue();
            int startBossLevel = 18 + (bossGid - 302055445) + 1;
            int hitValue = request.v5.intValue();
            long transferGid = DungeonExplorerItemConf.transferItemIdByLevel(bossGid, startBossLevel);
            DungeonExplorerMonsterConf monsterConf = ConfigManager.getInstance().getDungeonExplorerMonsterConfMap().get(transferGid);
            if (monsterConf == null) {
                response.result = "没有找对怪物原型,请联系管理员！";
                return;
            }
            long allSmallBossSoldierPop = WarriorConfManager.getInstance().getWarriorPopulation(monsterConf.getSoldierMap());
            if (hitValue < 0 || hitValue > allSmallBossSoldierPop) {
                response.result = "您设置的数值错误,请确认参数！";
                return;
            }
            UserDungeonExplorerActivity activity = DungeonExplorerService.instance.getUserDungeonExplorerActivity(user.getId(),
                    DungeonExplorerActivityManager.instance.getCurrentActivityId(),
                    DungeonExplorerActivityManager.instance.getCurPeriod());
            if (activity == null) {
                response.result = "用户地牢数据没有初始化，请进入地牢后再执行地牢治疗！";
                return;
            }

            UserDungeonExplorerLayerData layerData = DungeonExplorerService.instance.getUserLayerData(user.getId());
            for (DungeonExplorerCellObject cellObject : layerData.getCellDataMap().values()) {
                if (cellObject.getGid() == bossGid && startBossLevel == cellObject.getLevel()) {
                    cellObject.setBossDamagePop(hitValue);
                    break;
                }
            }
            DungeonExplorerService.instance.updateUserLayerData(layerData);

            response.result = "设置了小bossGid:" + bossGid + " - 等级 :" + startBossLevel + ", 被打死的士兵的人口数:" + hitValue;
        }
    }

    private void testReloadActivityState(RequestContext context, Request request, Response response) {
        DungeonExplorerActivityConf conf = DungeonExplorerActivityManager.instance.getCurrentActivity();
        if (conf != null) {
            conf.updateGroup();
            response.result = "重载成功";
        } else {
            response.result = "活动不存在";
        }

    }

    private void testCureArmy(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v3);
        if (user == null) {
            response.result = "用户不存在！";
        } else {
            UserDungeonExplorerActivity activity = DungeonExplorerService.instance.getUserDungeonExplorerActivity(user.getId(),
                    DungeonExplorerActivityManager.instance.getCurrentActivityId(),
                    DungeonExplorerActivityManager.instance.getCurPeriod());
            if (activity == null) {
                response.result = "用户地牢数据没有初始化，请进入地牢后再执行地牢治疗！";
                return;
            }
            DungeonExplorerService.instance.testCureAmry(user);

            response.result = "治疗完成";
        }
    }

    private void testSetSuperResourceLeft(Request request, Response response) {
        int x = request.v4.intValue();
        int y = request.v5.intValue();
        long nodeId = MapNode.toId(x, y);
        MapNode node = MapNodeManager.getInstance().getMapNodeRead(nodeId);
        if (TerritoryManager.instance.getTerritoryCurrentAlliance(nodeId) == 0) {
            response.result = "节点不属于任何联盟!";
            return;
        }
        if (!node.isSuperResourceNode()) {
            response.result = "节点不是超级矿!";
            return;
        }
        ResourceNodeInfo nodeInfo = FarmService.instance.getResourceNodeInfoByNodeId(node.getId());
        if (nodeInfo.isRecovering()) {
            response.result = "节点处于枯竭状态，无法设置余量";
            return;
        }
        int leftResource = request.v6.intValue();
        if (leftResource <= 0) {
            response.result = "剩余资源必须要大于0";
            return;
        }
        nodeInfo.setLeftResource(leftResource);
        FarmService.instance.getStorageManager().update(nodeInfo);
        FarmService.instance.refresh(nodeInfo.getNodeId());
        response.result = "操作成功";
    }

    private void testSetSuperResourceRecoverTime(Request request, Response response) {
        int x = request.v4.intValue();
        int y = request.v5.intValue();
        long nodeId = MapNode.toId(x, y);
        MapNode node = MapNodeManager.getInstance().getMapNodeRead(nodeId);
        if (TerritoryManager.instance.getTerritoryCurrentAlliance(nodeId) == 0) {
            response.result = "节点不属于任何联盟!";
            return;
        }
        if (!node.isSuperResourceNode()) {
            response.result = "节点不是超级矿!";
            return;
        }
        ResourceNodeInfo nodeInfo = FarmService.instance.getResourceNodeInfoByNodeId(node.getId());
        if (!nodeInfo.isRecovering()) {
            response.result = "节点必须要处于枯竭状态";
            return;
        }
        int m = request.v6.intValue();
        int time = m * 60;
        int newRecoverTime = Time.nowInt() + time;
        if (nodeInfo.getRecoverTime() < newRecoverTime) {
            response.result = "设置失败，新的恢复时间要晚于原来的时间";
            return;
        }
        nodeInfo.setRecoverTime(newRecoverTime);
        nodeInfo.setCreateTime(System.currentTimeMillis() - 12 * Time.Hour);
        FarmService.instance.getStorageManager().update(nodeInfo);
        response.resultList = Lists.newArrayList();
        response.resultList.add("手工修改了超级矿数据库的恢复时间，模拟超级矿恢复event因为意外工作不正常的情况");
        response.resultList.add("有一个并行的修复事件会每10分钟执行一次，我们预计会在" + new Integer(15 + m) + "分钟内执行额外的修复补丁!");
        response.resultList.add("需要保证在此期间服务器没有重启，否则这个测试没有意义!");
        response.result = "操作成功";
    }

    private void testAddBuff(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v3);
        if (user == null) {
            response.result = "用户不存在！";
        } else {
            int buffGid = request.v4.intValue();
            int buffLevel = ConfUtil.getDataLevel(request.v5.intValue());

            long transferGid = DungeonExplorerItemConf.transferItemIdByLevel(buffGid, buffLevel);
            DungeonExplorerBuffConf conf = ConfigManager.getInstance().getDungeonExplorerBuffConfMap().get(transferGid);
            if (conf != null) {
                UserDungeonExplorerActivity activity = DungeonExplorerService.instance.getUserDungeonExplorerActivity(user.getId(),
                        DungeonExplorerActivityManager.instance.getCurrentActivityId(),
                        DungeonExplorerActivityManager.instance.getCurPeriod());

                //针对效果类型执行操作
                RewardUtil.combine(activity.getBuffs(), new Reward(buffGid, buffLevel, 1));
                if (conf.getEffectGidAndValues().contains(DungeonExplorerEffectType.IncreaseSoldierRate.id())) {
                    //增加士兵数的部分
                    DungeonExplorerService.instance.increaseSoldierNum(activity);
                } else if (conf.getEffectGidAndValues().contains(DungeonExplorerEffectType.IncreaseZombieRate.id())) {
                    //增加丧尸兵的数目
                    DungeonExplorerService.instance.increaseZoobieNum(activity);
                }

                DungeonExplorerService.instance.testUpdateUserActivity(activity);
                response.result = "添加buff成功，添加buff为" + conf.getGid();
            } else {
                response.result = "添加buff失败，请确认buffId是否正确";
            }
        }
    }

    private void testAddSomething(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v3);
        if (user == null) {
            response.result = "用户不存在！";
        } else {
            int targetGid = request.v4.intValue();
            //int type = request.v5.intValue();
            int level = request.v6.intValue();
            String addItemGidstr = request.v2;

            int resValue = DungeonExplorerService.instance.testAddCellData(user.getId(), targetGid, level);
            if (resValue == -1) {
                response.result = "此地图上面已经没有空格子，不能再添加";
                return;
            }

            if (resValue == -2) {
                response.result = "您填写的 某个参数崩溃了，请仔细阅读参数说明再添加内容。GID  : " + targetGid;
                return;
            }

            if (resValue == -3) {
                response.result = "添加商店失败，请您再次提交请求:。";
                return;
            }

            if (resValue >= 0) {
                response.result = "添加成功，请重新打开地图确认";
                return;
            }

            response.result = "出现未知错误";
        }
    }

    private void testAddDungeonItem(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v3);
        if (user == null) {
            response.result = "用户不存在！";
        } else {
            int targetGid = request.v4.intValue();
            int count = request.v6.intValue();
            int level = request.v5.intValue();


            int resValue = DungeonExplorerService.instance.testAddDungeonItem(user.getId(), targetGid, level, count);


            if (resValue >= 0) {
                response.result = "添加成功，请重新打开地牢尝试";
                return;
            }

            response.result = "出现未知错误";
        }
    }


    private void testCompleteOneCell(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v3);
        if (user == null) {
            response.result = "用户不存在！";
        } else {
            int cellId = request.v4.intValue();


            int resValue = DungeonExplorerService.instance.testCompleteOneCell(user.getId(), cellId);


            if (resValue >= 0) {
                response.result = "完成成功，请重新打开地牢尝试";
                return;
            }

            if (resValue == -1) {
                response.result = "完成失败，请确认格子/状态";
                return;
            }

            response.result = "出现未知错误";
        }
    }

    private void testSetLastPeriodLayer(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v3);
        if (user == null) {
            response.result = "用户不存在！";
        } else {
            int layer = request.v4.intValue();

            UserDungeonExplorerActivity activity = DungeonExplorerService.instance.getUserDungeonExplorerActivity(user.getId(),
                    DungeonExplorerActivityManager.instance.getCurrentActivityId(),
                    DungeonExplorerActivityManager.instance.getCurPeriod() - 1);


            if (activity == null) {
                response.result = "您上期没有进行地牢探索活动,请进入地牢后关闭本期后开启下一期设置本期层数";
                return;
            }

            activity.setLayers(layer);

            DungeonExplorerService.instance.testUpdateUserActivity(activity);
        }
    }

    private void getDungeonExplorerBattleBuffList(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v3);
        if (user == null) {
            response.result = "用户不存在！";
        } else {

            int res = 1;
            List<String> strList = Lists.newArrayList();
            try {
                Map<Long, List<Integer>> effectMap = DungeonExplorerService.instance.testGetDungeonBuffBattleList(user.getId());
                for (Entry<Long, List<Integer>> resultEntry : effectMap.entrySet()) {
                    strList.add("用户" + resultEntry.getKey() + "的效果列表");
                    List<Integer> effectList = resultEntry.getValue();
                    int size = effectList.size();
                    for (int index = 0; index < size - 1; index += 2) {
                        String resStr = String.format("(%d)=%d", effectList.get(index), effectList.get(index + 1));
                        strList.add(resStr);
                    }
                }

            } catch (Exception e) {
                LoggerService.error("Fatal error", e);
                res = -2;
            }


            if (res == 1) {
                response.resultList = strList;
            } else if (res == -1) {
                response.result = "活动没有开启，请先和运营同学确认";
            } else {
                response.result = "致命错误";
            }
        }
    }

    private void testSetDungeonExplorerStart(RequestContext context, Request request, Response response) {
        int t = Integer.parseInt(request.v1);
        if (t < 0) {
            response.result = "设置分钟数最小为1,为了更新最新的分组信息到活动的配置上!";
            return;
        }

        DungeonExplorerActivityState state = DungeonExplorerActivityManager.instance.getCurrentState();
        if (state == null) {
            response.result = "没有找到活跃的地牢活动信息!";
        } else {
            DungeonExplorerActivityConf conf = DungeonExplorerActivityManager.instance.getCurrentActivity();
            response.resultList.add("活动id:" + conf.getId());
            if (DungeonExplorerActivityManager.instance.isActive()) {
                response.resultList.add("活动正在进行,无法设置开始时间");
            } else {
                //0服执行清理当前地牢数据执行一期测试
                if (ConstantConfig.server_id == 0) {
                    DungeonExplorerActivityManager.instance.testClearLocalDungeonDatas();
                } else {
                    //非0服执行重新分组程序
                    ScheduleEventManager.instance.submit(new DungeonExplorerRunAutoGroupFotTestEvent(state.getActivityId(), 10 * 1000L));
                }
                state.setStartTime(Time.nowInt() + t * 60);
                DungeonExplorerService.instance.updateDungeonExplorerState(state);
                response.resultList.add("活动将在 " + t + " 分钟以后开始，由于定时任务延迟，请耐心等待2~3分钟!");

            }
        }
    }

    private void testSetDungeonExplorerEnd(RequestContext context, Request request, Response response) {
        int t = Integer.parseInt(request.v1);
        if (t <= 0) {
            response.result = "设置分钟数最小为1!";
            return;
        }
        DungeonExplorerActivityState state = DungeonExplorerActivityManager.instance.getCurrentState();
        if (state == null) {
            response.result = "没有找到活地牢信息!";
        } else {
            DungeonExplorerActivityConf conf = DungeonExplorerActivityManager.instance.getCurrentActivity();
            response.resultList.add("活动id:" + conf.getId());
            if (!DungeonExplorerActivityManager.instance.isActive()) {
                response.resultList.add("没有正在进行的活动,无法设置结束时间");
            } else {
                state.setStartTime(Time.nowInt() - conf.getLastHour() * 3600 + t * 60);
                DungeonExplorerService.instance.updateDungeonExplorerState(state);

                if (ConstantConfig.server_id == 0) {
                    DungeonExplorerActivityManager.instance.testClearServerGroup(state.getPeriod());
                }
                response.resultList.add("活动将在 " + t + " 分钟以后结束，由于定时任务延迟，请耐心等待1-2分钟!");
            }
        }
    }


    private void testServerGroup(RequestContext context, Request request, Response response) {
        List<Integer> sids = GameUtility.convertStringToList(request.v3, Integer.class);
        int interval = Integer.parseInt(request.v1);

        if (sids.size() != 4) {
            response.result = "格式不对，要求四个数字，用半角逗号分隔";
            return;
        }

        if (sids.get(3) > sids.get(1)) {
            response.result = "限制的服务器不能不活动服务器大";
            return;
        }


        List<Integer> serverIds = Lists.newArrayList();
        for (int i = 1; i <= sids.get(0) * interval; i += interval) {
            serverIds.add(i);
        }

        LoggerService.debug("All serverIds for remove :{}", serverIds);
        for (int i = 1; i <= sids.get(2); i++) {
            serverIds.remove(serverIds.get(1));
            LoggerService.debug("remove serverId : {}", serverIds.get(1));
        }
        LoggerService.debug("All serverIds for remove , after remove:{}", serverIds);


        List<Integer> activityServerIds = Lists.newArrayList();
        for (int i = 1; i <= sids.get(1) * interval; i += interval) {
            activityServerIds.add(i);
        }

        List<Integer> openTimeLimitServerIds = Lists.newArrayList();
        for (int i = serverIds.size() - 1; i >= serverIds.size() - sids.get(3); i--) {
            openTimeLimitServerIds.add(serverIds.get(i));
        }

        //DungeonExplorerActivityManager.instance.testDeleteServerGroup();

        DungeonExplorerActivityManager.instance.runGenServerGroup(serverIds, activityServerIds, openTimeLimitServerIds, true);

        List<DungeonExplorerActivityServerGroup> serverGroups = DungeonExplorerActivityManager.instance.testGetAllServerGroup();
        List<String> resList = Lists.newArrayList();

        if (serverGroups.size() == 0) {
            response.result = "没有生成分组信息，请检查";
            return;
        }


        Map<Integer, List<DungeonExplorerActivityServerGroup>> groupMap = Maps.newHashMap();
        for (DungeonExplorerActivityServerGroup g : serverGroups) {
            if (groupMap.get(g.getPeriod()) != null) {
                groupMap.get(g.getPeriod()).add(g);
            } else {
                groupMap.put(g.getPeriod(), Lists.newArrayList());
                groupMap.get(g.getPeriod()).add(g);
            }
        }
        for (Entry<Integer, List<DungeonExplorerActivityServerGroup>> sg : groupMap.entrySet()) {
            List<DungeonExplorerActivityServerGroup> s = sg.getValue();
            int period = s.get(0).getPeriod();
            int choosedServerIdSize = s.size();
            resList.add(String.format("活动ID %d 第%d期分组信息列表,共执行挑选了%s个服务器！", serverGroups.get(0).getActId(), period, choosedServerIdSize));
            for (DungeonExplorerActivityServerGroup sgg : s) {
                String str = String.format("分组(%d) 服务器Id(%d)", sgg.getGroupId(), sgg.getServerId());
                resList.add(str);
            }
        }

        response.resultList = resList;
    }

    private void testResetRunAiGroup(RequestContext context, Request request, Response response) {
        int period = Integer.parseInt(request.v1);
        int num = DungeonExplorerActivityManager.instance.testClearServerGroupBuPeriod(period);
        response.result = "删除" + period + "期的分组" + num + "个";
    }

    private void testRunAiGroup(RequestContext context, Request request, Response response) {
        int period = Integer.parseInt(request.v1);

        int nowMax = DungeonExplorerActivityManager.instance.getMaxPeriodFromGroupServer(DungeonExplorerActivityManager.instance.getCurrentActivityId());
        if (period != nowMax + 1) {
            response.result = "当前期数" + period + "不能生成，请尝试" + (nowMax + 1);
            return;
        }
        DungeonExplorerActivityManager.instance.testRunGenServerGroup(period);
        boolean needCheck = DungeonExplorerActivityManager.instance.needInitGroup(DungeonExplorerActivityManager.instance.getCurrentActivity().id());
        response.result = "生成了 " + period + " 期的分组,可以去查看分组信息查看. 现在DungeonExplorerActivityManager.checkStatus方法" + (needCheck ? "会" : "不会") + "执行分组的逻辑";
    }

    private void testShowGroupList(RequestContext context, Request request, Response response) {
        List<DungeonExplorerActivityServerGroup> serverGroups = DungeonExplorerActivityManager.instance.testGetAllServerGroup();
        List<String> resList = Lists.newArrayList();

        if (serverGroups.size() == 0) {
            response.result = "没有生成分组信息，请检查";
            return;
        }

        Map<Integer, List<DungeonExplorerActivityServerGroup>> groupMap = Maps.newHashMap();
        for (DungeonExplorerActivityServerGroup g : serverGroups) {
            if (groupMap.get(g.getPeriod()) != null) {
                groupMap.get(g.getPeriod()).add(g);
            } else {
                groupMap.put(g.getPeriod(), Lists.newArrayList());
                groupMap.get(g.getPeriod()).add(g);
            }
        }
        for (Entry<Integer, List<DungeonExplorerActivityServerGroup>> sg : groupMap.entrySet()) {
            List<DungeonExplorerActivityServerGroup> s = sg.getValue();
            int period = s.get(0).getPeriod();
            int choosedServerIdSize = s.size();
            resList.add(String.format("活动ID %d 第%d期分组信息列表,共执行挑选了%s个服务器！", serverGroups.get(0).getActId(), period, choosedServerIdSize));
            for (DungeonExplorerActivityServerGroup sgg : s) {
                String str = String.format("分组(%d) 服务器Id(%d)", sgg.getGroupId(), sgg.getServerId());
                resList.add(str);
            }
        }


        response.resultList = resList;
    }

    private void testShowActivityLeftProcess(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v3);
        if (user == null) {
            response.result = "用户不存在！";
        } else {
            int activityId = request.v4.intValue();

            ActivityConfManager activityConfManager = ActivityConfManager.instance;
            ActivityBaseConf baseConf = activityConfManager.getActivityBaseConf(activityId);
            if (baseConf == null) {
                response.result = "活动不存在或者没有开放，请检查活动状态：" + activityId;
                return;
            } else if (!baseConf.isEnable() || !baseConf.isValid()) {

                LoggerService.debug("activity is not enable or valid:type:{}, actName:{}, actType:{}", activityId, baseConf.getName(), baseConf.getType());
                response.result = "活动开关异常/不可用，请检查活动状态：" + activityId;
                return;
            }
            ActivityManager activityManager = activityConfManager.getActivityManagerByType(baseConf.getType());
            if (activityManager == null) {
                response.result = "当前活动没有对应的活动管理类，返回结果0，活动类型：" + baseConf.getType() + "对应数值是：" + baseConf.getType().id();
                return;
            }
            int leftProcess = activityManager.getActivityLeftProcess(user.getId(), activityId);
            LoggerService.debug("activity Id:{} ,is not enable or valid:, actName:{}, actType:{},剩余进度数：{}.", activityId, baseConf.getName(), baseConf.getType(),
                    leftProcess);
            response.result = "当前活动:" + activityId + "，类型是：" + baseConf.getType() + ",剩余可完成进度情况为:" + (leftProcess == -1 ? "不支持剩余次数" : "剩余进度数" + leftProcess);
        }
    }

    private void testTeamRacingGotoNextState(RequestContext context, Request request, Response response) {
        TeamRacingActivityState state = TeamRacingActivityManager.instance.getCurrentState();
        if (state == null) {
            response.result = "当前活动状态已经无法切换状态,请关闭后重新开启一个同类型活动";
            return;
        }
        if (state.isSendRewardPeriod()) {
            response.result = "当前活动状态已经是 Show 状态,请使用本操作下方的重置按钮重置活动状态";
            return;
        }
        if (state.isMatch()) {
            state.setEndMatchTimeSecond(Time.nowInt());
            TeamRacingService.instance.updateActivityState(state);
            response.result = "当前活动已经切换为fight状态,需要等待1分钟调度刷新";
        } else if (state.isFight()) {
            state.setEndFightTimeSecond(Time.nowInt());
            TeamRacingService.instance.updateActivityState(state);
            response.result = "当前活动状态已经切换为show状态,请等待1分钟调度刷新";
        }
    }

    private void testShowState(RequestContext context, Request request, Response response) {
        TeamRacingActivityState state = TeamRacingActivityManager.instance.getCurrentState();
        if (state == null) {
            response.result = "当前活动状态不存在,请联系运营, 请关闭后重新开启一个同类型活动";
            return;
        }
        if (state.isSendRewardPeriod()) {
            response.result = "当前活动状态已经是 Show 状态,可以重置状态,活动回到match状态";
            return;
        }
        if (state.isMatch()) {
            response.result = "当前活动为  match  状态,可以切换状态";
        } else if (state.isFight()) {
            response.result = "当前活动状态  Fight  状态,可以切换状态";
        }
    }

    private void testResetUserTeamRacingFightNum(RequestContext context, Request request, Response response) {
        TeamRacingActivityState state = TeamRacingActivityManager.instance.getCurrentState();
        if (state == null || state.isSendRewardPeriod()) {
            response.result = "当前活动状态已经不能重置玩家数据,关闭后重新开启一个同类型活动,才能继续测试";
            return;
        }
        UserInfo user = parseUserInfo(request.v3);
        if (user == null) {
            response.result = "用户不存在！";
        } else {
            UserTeamRacingAct userAct = TeamRacingService.instance.getUserActByUid(user.getId());
            if (userAct == null) {
                response.result = "当前用户尚未点击活动面板参加活动,请返回游戏中参加本活动";
                return;
            }

            userAct.setFightNum(0);
            TeamRacingService.instance.updateUserActivity(userAct);
            response.result = "当前用户竞赛次数已经归0,可以执行竞赛";
        }
    }

    private void testSetUserMotorLevel(RequestContext context, Request request, Response response) {
        TeamRacingActivityState state = TeamRacingActivityManager.instance.getCurrentState();
        if (state == null || state.isSendRewardPeriod()) {
            response.result = "当前活动状态已经不能重置玩家数据,关闭后重新开启一个同类型活动,才能继续测试";
            return;
        }
        UserInfo user = parseUserInfo(request.v3);
        if (user == null) {
            response.result = "用户不存在！";
        } else {
            UserTeamRacingAct userAct = TeamRacingService.instance.getUserActByUid(user.getId());
            if (userAct == null) {
                response.result = "当前用户尚未点击活动面板参加活动,请返回游戏中参加本活动";
                return;
            }

            int targetLevel = request.v4.intValue();

            UserTeamRacingMotor userMotor = TeamRacingMotorService.instance.getMotorInUse(user.getId(), userAct.getActivityId());
            if (userMotor != null) {
                userMotor.setLevel(ConfUtil.getDataLevel(targetLevel));
                userMotor.setXp(0);
                TeamRacingMotorService.instance.updateMotor(userMotor);

                response.result = "设置成功,需退出赛车活动请重新打开赛车拉取";
            } else {
                response.result = "您还没有赛车数据";
            }

        }
    }

    private void testSetUserTeamRacingMotorExp(RequestContext context, Request request, Response response) {
        TeamRacingActivityState state = TeamRacingActivityManager.instance.getCurrentState();
        if (state == null || state.isSendRewardPeriod()) {
            response.result = "活动状态不对";
            return;
        }
        UserInfo user = parseUserInfo(request.v3);
        if (user == null) {
            response.result = "用户不存在！";
        } else {
            int targetExp = request.v4.intValue();
            int level = TeamRacingService.instance.testSetMotorExp(user.getId(), targetExp);

            response.result = "当前用户赛车等级" + level;
        }
    }

    private void testGetTeamRacingToken(RequestContext context, Request request, Response response) {
        TeamRacingActivityState state = TeamRacingActivityManager.instance.getCurrentState();
        if (state == null || state.isSendRewardPeriod()) {
            response.result = "活动状态不对,请确认";
            return;
        }
        UserInfo user = parseUserInfo(request.v3);
        if (user == null) {
            response.result = "用户不存在！";
        } else {
            //复写一遍,需要在修改时同步handler
            Assertion.notNull(state, RPCErrorType.ErrorActivityNoExists, "user %d activity team racing not exists", user.getId());

            TeamRacingActivityConf conf = TeamRacingActivityManager.instance.getCurActConf();

            Assertion.notNull(conf, RPCErrorType.ErrorActivityNoExists, "user %d activity team racing not exists", user.getId());

            TeamRacingService.instance.refreshAct(user);

            UserTeamRacingAct userAct = TeamRacingService.instance.getUserActByUid(user.getId());
            userAct.setGameKey(UUID.randomUUID().toString());
            TeamRacingService.instance.updateUserActivity(userAct);

            response.result = "当前用户赛车等级: " + userAct.getGameKey();
        }
    }

    private void testDoTeamRacing(RequestContext context, Request request, Response response) {
        TeamRacingActivityState state = TeamRacingActivityManager.instance.getCurrentState();
        if (state == null || state.isSendRewardPeriod()) {
            response.result = "活动状态不对,请确认";
            return;
        }
        UserInfo user = parseUserInfo(request.v3);
        if (user == null) {
            response.result = "用户不存在！";
        } else {
            int score = request.v4.intValue();
            //06.30 只允许竞赛期间能够跑车
            if (!state.isFight()) {
                response.result = "当前阶段不是竞速阶段,不能竞赛,可以通过\"进度调整\"功能修改状态.";
                return;
            }

            TeamRacingActivityConf actConf = TeamRacingActivityManager.instance.getCurActConf();

            Assertion.notNull(actConf, RPCErrorType.ErrorActivityNoExists, "user %d activity team racing not exists", user.getId());

            UserTeamRacingAct userAct = TeamRacingService.instance.getUserActByUid(user.getId());
            if (userAct.getFightNum() > actConf.getFightTimesLimit()) {
                response.result = "当前竞速次数满,可以通过'重置竞赛次数'进行重置";
                return;
            }
            if (score <= 0) {
                response.result = "设置分值不合法,只能正整数int值";
                return;
            }

            TeamRacingService.instance.refreshAct(user);


            UserTeamRacingMotor userMotor = TeamRacingMotorService.instance.getMotorInUse(user.getId(), state.getActivityId());
            /*ThunderBirdActRealm realm = ThunderBirdManager.instance.findActRealm(state.getActivityId(), user.getFromServerId());*/

            // 服务器校验


            int boxNum = request.v5.intValue();

            /*List<Reward> boxRewards = Lists.newArrayList();
            for (int i = 0; i < boxNum; i++) {
                BoxRewardWeight reward = actConf.getRandomElementFactory().get();
                if (reward == null) {
                    LoggerService.debug("team racing box reward is null");
                    continue;
                }
                RewardUtil.combine(boxRewards, new Reward(reward.getRewardGid(), reward.getRewardLevel(), reward.getRewardNum()));
            }
            RewardService.getInstance().giveRewards(user, boxRewards);

            List<Integer> killMonster = GameUtility.convertStringToList(request.killMonsters, Integer.class);
            List<Reward> killedMonsterRewards = Lists.newArrayList();
            for (int i = 0; i < killMonster.size(); i += 2) {
                int monsterGid = killMonster.get(i);
                int monsterNum = killMonster.get(i + 1);
                TeamRacingMonsterConf monsterConf = actConf.getMonsterConfMap().get(monsterGid);
                Assertion.isTrue(monsterConf != null, RPCErrorType.ErrorDataError, "team racing not found monster conf:{}", monsterGid);
                List<Reward> rewards = monsterConf.getReward();
                for (Reward r : rewards) {
                    //TODO:乘以怪物个数的位置需要进行处理
                    r = new Reward(r.getId(), r.getLevel(), r.getCount() * monsterNum);
                }
                RewardUtil.combine(killedMonsterRewards, rewards);
            }
            RewardService.getInstance().giveRewards(user, killedMonsterRewards);*/
            //次数+1
            userAct.setFightNum(userAct.getFightNum() + 1);

            //设置游戏积分和商店积分
            userAct.setGameScore(userAct.getGameScore() + score);
            userAct.setStoreScore(userAct.getStoreScore() + score);

            RPCDoTeamRacingGame.Response resp = new RPCDoTeamRacingGame.Response();

            //如果是赛车期,计算跨服积分部分
            if (state.isFight() && score > userAct.getMaxScore()) {
                userAct.setMaxScore(score);
                TeamRacingService.instance.updateUserActivity(userAct);
                TeamRacingTeamInfo teamInfo = TeamRacingService.instance.getTeamInfoByTid(userAct.getTeamId(), state.getActivityId());
                Map<Long, UserTeamRacingAct> userActMap = TeamRacingService.instance.getUserActMapByTeamId(userAct.getTeamId(), state.getActivityId());
                Long teamScore = 0L;
                for (UserTeamRacingAct tmpUserAct : userActMap.values()) {
                    teamScore += tmpUserAct.getMaxScore();
                }
                teamInfo.setScore(teamScore);
                if (score > teamInfo.getMvpScore()) {
                    userAct.setMvp(1);
                    for (UserTeamRacingAct tmpUserAct : userActMap.values()) {
                        if (tmpUserAct.getMvp() == 1 && userAct.getUserId() != tmpUserAct.getUserId()) {
                            tmpUserAct.setMvp(0);
                            TeamRacingService.instance.updateUserActivity(tmpUserAct);
                        }
                    }
                    teamInfo.setMvpScore(score);
                    TeamRacingService.instance.updateTeam(teamInfo);
                }
                //向跨服同步数据
                TeamRacingActivityManager.instance.refreshGlobalScoreToCross(userAct.getUserId());

                /*resp.teamScore = teamScore;
                int tmpRank = TeamRacingActivityManager.instance.queryTeamRank(resp.teamScore, teamInfo.getUpdateTime(), actConf);
                if (tmpRank <= TeamRacingActivityManager.CURRENT_ACTIVITY_CACHE_RANK_COUNT) {
                    resp.teamRank = tmpRank;
                }*/

                resp.teamScoreRwds = TeamRacingService.instance.getTeamScoreRwdsView(userAct, actConf);
                userAct.setMaxScore(Math.max(userAct.getMaxScore(), score));
            }


            userAct.setFinishTutorial(true);

            //第一次战斗时将用户数据的匹配状态数据存下来
            if (userAct.getIsRecordUsedMotor() != 2) {
                userAct.setUsedMotorColor(userMotor.getColor());
                userAct.setUsedMotorLevel(userMotor.getLevel());
                userAct.setIsRecordUsedMotor(2);
            }

            //每次战斗都记录战斗时的车辆的信息数据
            userAct.setMotorColorWhenFight(userMotor.getColor());
            userAct.setMotorLevelWhenFight(userMotor.getLevel());

            TeamRacingService.instance.updateUserActivity(userAct);

            //服务器战斗记录数据打点
            TeamRacingService.instance.addFightLog(userAct, state, score, userMotor);

            //记录玩家跑车的积分获取记录,业务用
            TeamRacingService.instance.recoredScoreLog(userAct, score);
            //resp.boxRewards = boxRewards;

            response.result = "分值已经刷新,游戏内效果最好等1分钟以上,刷新延迟.";
        }
    }

    private void testTeamRacingAddIconBox(RequestContext context, Request request, Response response) {
        TeamRacingActivityState state = TeamRacingActivityManager.instance.getCurrentState();
        if (state == null || state.isSendRewardPeriod()) {
            response.result = "活动状态不对,请确认";
            return;
        }
        UserInfo user = parseUserInfo(request.v3);
        if (user == null) {
            response.result = "用户不存在！";
        } else {
            AbsIconBoxSkinProcessor processor = new IconBoxEffect19Processor();
            processor.directUse(user.getId(), 0);
            RewardLog rewardLog = new RewardLog(processor.type().getId(), 0, 1);
            rewardLog.setLogName("team_racing_rank_reward");
            RequestContext.addRewardLog(user.getId(), rewardLog);
            response.result = "添加成功: ";
        }
    }

    private void testTrapMotor(RequestContext context, Request request, Response response) {
        TeamRacingActivityState state = TeamRacingActivityManager.instance.getCurrentState();
        if (state == null || state.isSendRewardPeriod()) {
            response.result = "活动状态不对,请确认";
            return;
        }
        UserInfo user = parseUserInfo(request.v3);
        if (user == null) {
            response.result = "用户不存在！";
        } else {
            int type = request.v4.intValue();
            int num = request.v5.intValue();

            TeamRacingActivityConf conf = TeamRacingActivityManager.instance.getCurActConf();
            if (conf == null) {
                response.result = "活动配置不存在,请确认";
                return;
            }
            UserTeamRacingAct userAct = TeamRacingService.instance.refreshAct(user);
            if (type == CatchTypeEnum.MOJO.getId()) {
                Assertion.isTrue(userAct.getDailyMojoTrap() + num <= conf.getDailyGoldNum(), RPCErrorType.ErrorDataError, "team racing user %d trap ten " +
                        "times activity daily limit", user.getId());
            }


            RPCTrapTeamRacingMotor.Response resp = new RPCTrapTeamRacingMotor.Response();
            for (int i = 0; i < num; i++) {
                ViewTeamRacingTrapResp trapResp = TeamRacingActHandler.trapMotorAction(type, user, conf, userAct);
                resp.trapResps.add(trapResp);
            }

            List<Reward> failRwds = Lists.newArrayList();
            Map<Integer, List<ViewTeamRacingMotor>> resMap = Maps.newHashMap();
            for (ViewTeamRacingTrapResp motorR : resp.trapResps) {
                if (motorR.succRwds != null) {
                    if (resMap.get(motorR.succRwds.confId) == null) {
                        List<ViewTeamRacingMotor> motorRes = Lists.newArrayList();
                        motorRes.add(motorR.succRwds);
                        resMap.put(motorR.succRwds.confId, motorRes);
                    } else {
                        resMap.get(motorR.succRwds.confId).add(motorR.succRwds);
                    }
                } else {
                    failRwds = RewardUtil.combine(failRwds, motorR.failRwds);
                }
            }

            for (Entry<Integer, List<ViewTeamRacingMotor>> e : resMap.entrySet()) {
                int color = conf.getColorConf(e.getKey()).getColor() + 1;
                String res = "车辆ID：" + e.getKey() + ";品质：" + color + ";数量：" + e.getValue().size();
                response.resultList.add(res);
            }
            if (!failRwds.isEmpty()) {
                response.resultList.add("失败奖励:" + failRwds);
            }


        }
    }

    private void testResetTeamRacingState(RequestContext context, Request request, Response response) {
        TeamRacingActivityState state = TeamRacingActivityManager.instance.getCurrentState();
        if (state == null) {
            response.result = "当前活动状态已经不能重置玩家数据,关闭后重新开启一个同类型活动,才能继续测试";
            return;
        }
        {
            TeamRacingService.instance.testDeleteActivityState(state);
            response.result = "当前活动状态已经清理,请等待1分钟后活动状态自动刷新";
        }
    }

    private void testResetTeamRacingSendRewardState(RequestContext context, Request request, Response response) {
        TeamRacingActivityState state = TeamRacingActivityManager.instance.getCurrentState();
        if (state == null) {
            response.result = "当前活动状态已经不能重置玩家数据,关闭后重新开启一个同类型活动,才能继续测试";
            return;
        }
        {
            int type = request.v4.intValue();
            TeamRacingService.instance.testDeleteActivitySendRewardState(state, type);
            response.result = "当前活动  发奖  状态已经清理,请等待1分钟后活动状态自动刷新";
        }
    }

    private void testComTask(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v3);
        if (user == null) {
            response.result = "用户不存在！";
        } else {
            int type = request.v4.intValue();
            int num = request.v5.intValue();
            ConnectLineActivityConf actConf = ConnectLineActivityManager.instance.getCurrentActivity();
            UserConnectLineTaskAct userTask = ConnectLineActivityService.instance.getUserConnectLineAct(user.getId(), actConf);
            if (userTask != null) {
                ConnectLineActivityService.instance.recordTaskProgress(user.getId(), type, num);
                response.result = "设置成功,请游戏内查看效果,本测试未非正式流程,为体现较好效果,务必游戏内验收";

            } else {
                response.result = "用户的活动数据还没有生成,请游戏内先打开活动菜单初始化后设置";
            }
        }
    }

    private void testClearTask(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v3);
        if (user == null) {
            response.result = "用户不存在！";
        } else {
            ConnectLineActivityService.instance.testClearUserDataByUid(user.getId());
            response.result = "数据已经清理";
        }
    }

    private void testClearUserCumu(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v3);
        if (user == null) {
            response.result = "用户不存在！";
        } else {
            CumuLoginActivityService.instance.testClearUserDataByUid(user.getId());
            response.result = "数据已经清理";
        }
    }

    private void testComBigHitTask(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v3);
        if (user == null) {
            response.result = "用户不存在！";
        } else {
            int type = request.v4.intValue();
            int num = request.v5.intValue();
            BigHitActivityConf actConf = BigHitActivityManager.instance.getCurrentActivity();
            UserBigHitAct userAct = BigHitActivityService.instance.getUserAct(user.getId(), actConf);
            if (userAct != null) {
                BigHitActivityService.instance.recordTaskProgress(user.getId(), type, num);
                response.result = "设置成功,请游戏内查看效果,本测试未非正式流程,为体现较好效果,务必游戏内验收";

            } else {
                response.result = "用户的活动数据还没有生成,请游戏内先打开活动菜单初始化后设置";
            }
        }
    }

    private void testClearUserBigHit(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v3);
        if (user == null) {
            response.result = "用户不存在！";
        } else {
            BigHitActivityService.instance.testClearUserDataByUid(user.getId());
            response.result = "数据已经清理";
        }
    }

    private void testSetUserLoginTime(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v3);
        if (user == null) {
            response.result = "用户不存在！";
        } else {
            CumuLoginActivityConf actConf = CumuLoginActivityManager.instance.getCurrentActivity();
            UserCumuLoginAct userAct = CumuLoginActivityService.instance.getUserAct(user.getId(), actConf);

            userAct.setFreeLoginTime(request.v5.intValue());
            userAct.setPaiedLoginTime(request.v5.intValue());
            CumuLoginActivityService.instance.getStorageManager().update(userAct);
            response.result = "免费登录时间和付费登录时间重设";
        }
    }

    private void testSetLoginTimeOfConnectLine(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v3);
        if (user == null) {
            response.result = "用户不存在！";
        } else {
            ConnectLineActivityConf actConf = ConnectLineActivityManager.instance.getCurrentActivity();
            UserConnectLineTaskAct userAct = ConnectLineActivityService.instance.getUserConnectLineAct(user.getId(), actConf);

            LocalDateTime t = LocalDateTime.ofInstant(Instant.ofEpochMilli(request.v5.intValue() * 1000L), TimeZone.getDefault().toZoneId());
            userAct.setLastLoginDay(t.getDayOfYear());
            ConnectLineActivityService.instance.getStorageManager().update(userAct);
            response.result = "连线活动用户登录天数修改成功";
        }
    }

    private void testSetLoginTimeOfBigHit(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v3);
        if (user == null) {
            response.result = "用户不存在！";
        } else {
            BigHitActivityConf actConf = BigHitActivityManager.instance.getCurrentActivity();
            UserBigHitAct userAct = BigHitActivityService.instance.getUserAct(user.getId(), actConf);

            LocalDateTime t = LocalDateTime.ofInstant(Instant.ofEpochMilli(request.v5.intValue() * 1000L), TimeZone.getDefault().toZoneId());
            userAct.setLastLoginDay(t.getDayOfYear());
            BigHitActivityService.instance.updateUserAct(userAct);
            response.result = "暴击活动用户登录天数修改成功";
        }
    }

    private void testResetGene(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v3);
        if (user == null) {
            response.result = "用户不存在！";
        } else {
            ZombieTech tech = ZombiePetService.instance.findTechByUserId(user.getId());
            if (tech == null) {
                response.result = "当前用户" + user.getName() + "没有找到对应的丧尸科技/基因数据";
            } else {
                tech.setGene(0);
                ZombiePetService.instance.updateZombieGene(tech);


                UserPowerStatistic power = UserStatisticService.instance.getPowerStatByUid(user.getId());
                power.setZombieGenePower(0);

                UserStatisticService.instance.update(power, true);

                CityService.instance.refreshUserEffects(user);
                response.result = "当前用户" + user.getName() + "的生化基因数据已经重置,基因带来的战力值已经归0";
            }
        }
    }

    private void testSetGene(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v3);
        if (user == null) {
            response.result = "用户不存在！";
        } else {
            ZombieTech tech = ZombiePetService.instance.findTechByUserId(user.getId());
            if (tech == null) {
                response.result = "当前用户" + user.getName() + "没有找到对应的丧尸科技/基因数据";
            } else {
                ZombieGeneConf geneConf = ConfigManager.getInstance().getZombieGeneConfMap().get(request.v4.intValue());
                if (geneConf == null) {
                    response.result = "" + request.v4 + "没有找到对应的基因配置数据";
                    return;
                }

                int totalPoint = 0;

                List<ZombiePet> pets = ZombiePetService.instance.getZombiePets(user.getId());

                if (pets != null && pets.size() > 0) {
                    for (ZombiePet pet : pets) {
                        ZombiePetConf conf = ConfigManager.getInstance().getZombiePetConfMap().get(pet.getGid());
                        ZombiePetConf.ZombiePetIntimacyLevelConf intimacyConf = conf.getIntimacyLevelConf(pet.getIntimacyLevel());
                        totalPoint += intimacyConf.getTotalTechCount();
                    }
                }

                int usedPoint = 0;
                for (Integer gid : ZombiePetService.instance.getGeneConfSet()) {
                    if (request.v4.intValue() <= gid) {
                        usedPoint += 1;
                    } else {
                        break;
                    }
                }

                int remainPoint = totalPoint - usedPoint;
                if (remainPoint <= 0) {
                    response.result = user.getName() + "没有足够点数设置" + request.v4 + "对应的基因配置数据";
                    return;
                }
                tech.setGene(request.v4.intValue());
                ZombiePetService.instance.updateZombieGene(tech);

                CityService.instance.refreshUserEffects(user);
                response.result = "当前用户" + user.getName() + "的生化基因数据已经设置,当前id为" + tech.getGene();
            }
        }
    }

    private void testUpgradeGene(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v3);
        if (user == null) {
            response.result = "用户不存在！";
        } else {
            ZombieTech tech = ZombiePetService.instance.findTechByUserId(user.getId());
            if (tech == null) {
                response.result = "当前用户" + user.getName() + "没有找到对应的丧尸科技/基因数据";
            } else {
                ZombieTech zombieTech = ZombiePetService.instance.findTechByUserId(user.getId());

                int zombieTechLeftPoint = ZombiePetService.instance.calcLeftTechPointWithGene(user.getId());

                if (zombieTechLeftPoint < 1) {
                    response.result = "当前用户" + user.getName() + "剩余技能点数不足";
                    return;
                }

                int nextGid = 0;

                for (Integer gid : ZombiePetService.instance.getGeneConfSet()) {
                    if (gid > zombieTech.getGene()) {
                        nextGid = gid;
                        break;
                    }
                }

                if (nextGid == 0) {
                    response.result = "当前用户" + user.getName() + "已经没有了基因原型配置,不能再升级";
                    return;
                }

                zombieTech.setGene(nextGid);
                ZombiePetService.instance.updateZombieGene(zombieTech);

                CityService.instance.refreshUserEffects(user);

                int leftTechPoint = ZombiePetService.instance.calcLeftTechPointWithGene(user.getId());

                response.result = "当前用户" + user.getName() + "升级 成功,城市加成值已经刷新,当前id为" + tech.getGene() + ",剩余点数为" + leftTechPoint;
            }
        }
    }

    private void testRestGeneTutorial(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v3);
        if (user == null) {
            response.result = "用户不存在！";
        } else {
            ZombieTech tech = ZombiePetService.instance.findTechByUserId(user.getId());
            if (tech == null) {
                response.result = "当前用户" + user.getName() + "没有找到对应的丧尸科技/基因数据";
            } else {
                ZombieTech zombieTech = ZombiePetService.instance.findTechByUserId(user.getId());

                zombieTech.setGeneTutorial(0);

                ZombiePetService.instance.updateZombieTech(zombieTech);

                response.result = "当前用户" + user.getName() + "引导配置已经重置,可以再次领奖";
            }
        }
    }

    /**
     * 测试只输入玩家的Id/name执行领取的逻辑
     *
     * @param context
     * @param request
     * @param response
     */
    private void testGetCumulativeLoginReward(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v3);
        if (user == null) {
            response.result = "用户不存在！";
        } else {
            CumulativeLoginActivityConf conf = CumulativeLoginActivityManager.instance.getCurrentActivity();
            if (conf == null) {
                response.result = "当前没有开启的累计登录活动";
                return;
            }
            List<Reward> rewards = CumulativeLoginService.instance.takeReward(user, conf);
            if (rewards == null || rewards.size() == 0) {
                response.result = "领取失败";
            } else {
                response.result = "领取成功";
            }
        }
    }


    private void testAllianceBountyFinishMission(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v2);
        if (user == null) {
            response.result = "用户不存在！";
        } else {
            AllianceBountyActivityConf conf = AllianceBountyActivityManager.instance.getCurrentViewConf();
            if (conf == null || !conf.isValid()) {
                response.result = "当前没有开启活动";
                return;
            }
            UserAllianceBountyActivity userEntry = AllianceBountyActivityService.instance
                    .findUserAllianceBountyActivity(user.getId(), conf.getBase().getId());
            if (userEntry == null || StringUtil.isNullOrTrimEmpty(userEntry.getCurrentMission()) ||
                    conf.getTaskConf(userEntry.getCurrentMission()) == null) {
                response.result = "还未接取任务";
                return;
            }
            String currentTaskTypeId = conf.getTaskConf(userEntry.getCurrentMission()).getTaskTypeId();
            int taskId = conf.getTaskIdByType(currentTaskTypeId);
            int taskRequirement = conf.getTaskRequirement(userEntry.getCurrentMission());
            AllianceBountyActivityManager.instance.recordBounty(user.getId(), taskId, taskRequirement);
            response.result = "操作成功";
        }
    }

    private void testAllianceBountyResetCount(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v2);
        if (user == null) {
            response.result = "用户不存在！";
        } else {
            AllianceBountyActivityConf conf = AllianceBountyActivityManager.instance.getCurrentViewConf();
            if (conf == null || !conf.isValid()) {
                response.result = "当前没有开启活动";
                return;
            }
            UserAllianceBountyActivity userEntry = AllianceBountyActivityService.instance
                    .findUserAllianceBountyActivity(user.getId(), conf.getBase().getId());
            if (userEntry == null) {
                response.result = "用户未参加联盟赏金活动";
                return;
            }
            userEntry.setDailyMissionRemain(conf.getDailyMissionCount());
            userEntry.setBuyMissionCount(0);
            userEntry.setRefreshMissionCount(0);
            AllianceBountyActivityService.instance.update(userEntry);
            response.result = "操作成功";
        }
    }

    private void testSetBounty(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v2);
        int newBounty = Integer.parseInt(request.v3);
        if (user == null) {
            response.result = "用户不存在！";
        } else {
            AllianceBountyActivityConf conf = AllianceBountyActivityManager.instance.getCurrentViewConf();
            if (conf == null || !conf.isValid()) {
                response.result = "当前没有开启活动";
                return;
            }
            UserAllianceBountyActivity userEntry = AllianceBountyActivityService.instance
                    .findUserAllianceBountyActivity(user.getId(), conf.getBase().getId());
            if (userEntry == null) {
                response.result = "用户未参加联盟赏金活动";
                return;
            }
            int delta = newBounty - userEntry.getBountyTotal();
            userEntry.setBountyTotal(newBounty);
            AllianceBountyActivityManager.instance.updateRewardStatus(userEntry, conf);
            AllianceBountyActivityService.instance.update(userEntry);
            AllianceBountyActivityService.instance.recordCrossAllianceBounty(userEntry.getUserId(),
                    userEntry.getAllianceId(), delta);
            response.result = "操作成功";
        }
    }

    private void testDirectSetAllianceBounty(RequestContext context, Request request, Response response) {
        int newBounty = Integer.parseInt(request.v2);
        UserInfo user = parseUserInfo(request.v3);

        AllianceBountyActivityConf conf = AllianceBountyActivityManager.instance.getCurrentViewConf();
        if (conf == null || !conf.isValid()) {
            response.result = "当前没有开启活动";
            return;
        }
        UserAllianceBountyActivity userEntry = AllianceBountyActivityService.instance
                .findUserAllianceBountyActivity(user.getId(), conf.getBase().getId());
        if (userEntry == null) {
            response.result = "用户未参加联盟赏金活动";
            return;
        }
        CrossAllianceBounty userAlliance = AllianceBountyActivityService.instance.findCrossAllianceBounty(conf.getBase().getId(), userEntry.getAllianceId());
        if (userAlliance == null) {
            response.result = "该联盟未参加联盟赏金活动";
            return;
        }
        userAlliance.setBounty(newBounty);
        AllianceBountyActivityService.instance.updateCrossEntry(userAlliance);
        response.result = "操作成功";
    }


    private void testResetMatchGroupBounty(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v2);
        if (user == null) {
            response.result = "用户不存在！";
        } else {
            AllianceBountyActivityConf conf = AllianceBountyActivityManager.instance.getCurrentViewConf();
            if (conf == null || !conf.isValid()) {
                response.result = "当前没有开启活动";
                return;
            }
            UserAllianceBountyActivity userEntry = AllianceBountyActivityService.instance
                    .findUserAllianceBountyActivity(user.getId(), conf.getBase().getId());
            if (userEntry == null) {
                response.result = "用户未参加联盟赏金活动";
                return;
            }
            CrossAllianceBounty userAlliance = AllianceBountyActivityService.instance.findCrossAllianceBounty(conf.getBase().getId(), userEntry.getAllianceId());
            if (userAlliance == null) {
                response.result = "用户未绑定联盟或所绑定的联盟未参加联盟赏金活动";
                return;
            }
            List<CrossAllianceBounty> alliances = AllianceBountyActivityService.instance.findCrossAllianceBountyByMatchGroupId(userAlliance.getMatchGroupId());
            for (CrossAllianceBounty alliance : alliances) {
                alliance.setBounty(0);
                AllianceBountyActivityService.instance.updateCrossEntry(alliance);
            }
            response.result = "清零成功";
        }
    }

    private void  testAllianceBountySetMission(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v2);
        String taskId = request.v3;
        if (user == null) {
            response.result = "用户不存在！";
        } else {
            AllianceBountyActivityConf conf = AllianceBountyActivityManager.instance.getCurrentViewConf();
            if (conf == null || !conf.isValid()) {
                response.result = "当前没有开启活动";
                return;
            }
            if (conf.getTaskConf(taskId) == null) {
                response.result = "不存在taskId="+taskId+"的任务配置";
                return;
            }
            UserAllianceBountyActivity userEntry = AllianceBountyActivityService.instance
                    .findUserAllianceBountyActivity(user.getId(), conf.getBase().getId());
            if (userEntry == null) {
                response.result = "用户未参加联盟赏金活动";
                return;
            }
            userEntry.setCurrentMission(taskId);
            userEntry.setCurrentValue(0);
            userEntry.setMissionDeadline(Time.nowInt() + conf.getTaskConf(taskId).getTaskTime());
            userEntry.setCurrentStatus(GameEnums.AllianceBountyMissionStatus.accepted.id());
            List<String> missions = userEntry.getBoardMissions();
            if (!missions.contains(taskId)) {
                String level = conf.getTaskLevel(conf.getTaskConf(taskId).getStar());
                for (int i = 0; i < missions.size(); i++) {
                    String current = missions.get(i);
                    String curLevel = conf.getTaskLevel(conf.getTaskConf(current).getStar());
                    if (level.compareTo(curLevel) == 0) {
                        missions.set(i, taskId);
                        userEntry.setBoardMissions(missions);
                        break;
                    }
                }
            }
            AllianceBountyActivityService.instance.update(userEntry);
            response.result = "设置成功";
        }
    }

    private void testSendMail(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v2);
        if (user == null) {
            response.result = "用户不存在";
            return;
        }
        AllianceBountyActivityConf conf = AllianceBountyActivityManager.instance.getCurrentViewConf();
        if (conf == null || !conf.isValid()) {
            response.result = "当前没有开启活动";
            return;
        }
        List<Reward> reward = ConfUtil.parseRewardStr("67240110,4,1;67240110,4,1");
        AllianceBountyActivityManager.instance.sendPreviewMail(user.getId(), conf);
        AllianceBountyActivityManager.instance.sendPersonalRewardMail(user.getId(), conf, reward);
        AllianceBountyActivityManager.instance.sendAllianceRewardMail(user.getId(), conf, 1, reward);
        AllianceBountyActivityManager.instance.sendStarRankRewardMail(user.getId(), conf, 1, reward);
        response.result = "邮件已发送";
    }

    private void testSetAllianceBountyActivityTime(RequestContext context, Request request, Response response) {

        AllianceBountyActivityConf conf = AllianceBountyActivityManager.instance.getCurrentConf();
        JdbcDBTool dbTool = GameStorageManager.getInstance().getActivityDBTool();
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        List<Map> resultMap;
        Map<String, Long> updateMap = new LinkedHashMap<>();
        long activityId = 0;
        long newBeginTime = 0;
        long newEndTime = 0;

        if (conf != null) {
            activityId = conf.getBase().getId();
        }
        else {
            String sql = "select s.activity_id from activity_server s, activity a where s.enable=1 and a.type=? and s.server_id=? and s.activity_id=a.id ORDER BY s.activity_id desc limit 1";
            resultMap = dbTool.getList(sql, new Object[] {ActivityType.AllianceBounty.id(), ConstantConfig.server_id});
            for (Map row : resultMap) {
                activityId = ((Number) row.get("activity_id")).longValue();
            }
        }
        if (activityId == 0) {
            response.result = "服务器id="+ConstantConfig.server_id+" 没有开启联盟赏金活动";
            return;
        }
        try {

            String beginDate = request.v2 == null ? "" : request.v2;
            String endDate = request.v3 == null ? "" : request.v3;
            int previewTime = request.v8 == null ? 0 : Integer.parseInt(request.v8);
            int endviewTime = request.v9 == null ? 0 : Integer.parseInt(request.v9);

            if (!beginDate.isEmpty()) {
                Date begin = format.parse(beginDate);
                newBeginTime = begin.getTime();
                updateMap.put("begin_time", newBeginTime);
            }
            if (!endDate.isEmpty()) {
                Date end = format.parse(endDate);
                newEndTime = end.getTime();
                updateMap.put("end_time", newEndTime);
            }
            if (previewTime > 0) {
                updateMap.put("preview_time", previewTime*Time.Second);
            }
            if (endviewTime > 0) {
                updateMap.put("endview_time", endviewTime*Time.Second);
            }
        } catch (Exception e) {
            response.result = "日期格式错误：" + e;
            return;
        }
        String updateSql = "update activity set ";
        for (Entry<String, Long> entry : updateMap.entrySet()) {
            String columnName = entry.getKey();
            Long val = entry.getValue();
            updateSql += columnName+"="+val+", ";
        }
        updateSql += "last_change_time="+Time.nowLong();
        updateSql += " where id="+activityId;
        dbTool.executeUpdate(updateSql, new Object[] {});
        response.result = "已更新, 更新sql="+updateSql;
    }

    private void testAllianceBountyTop10Mail(RequestContext context, Request request, Response response) {
        AllianceBountyActivityConf conf = AllianceBountyActivityManager.instance.getCurrentConf();
        if (conf == null) {
            response.result = "当前没有开启活动";
            return;
        }
        long activityId = conf.getBase().getId();
        AllianceBountyActivityService.instance.loadCrossRank(activityId);
        AllianceBountyActivityService.instance.createTop10BroadcastMail(conf);
        response.result = "已发送活动id="+activityId+" 当前时刻的跨服个人榜前10名玩家公告邮件";
    }

    private void testAllianceBountySetDecay(RequestContext context, Request request, Response response) {
        AllianceBountyActivityConf conf = AllianceBountyActivityManager.instance.getCurrentConf();
        if (conf == null) {
            response.result = "当前没有开启活动";
            return;
        }
        UserInfo user = parseUserInfo(request.v2);
        if (user == null) {
            response.result = "用户不存在";
            return;
        }
        
        AllianceBountyProbDecay entry = AllianceBountyActivityService.instance.findOrCreateAllianceBountyProbDecay(
                user.getId(), conf.getBase().getId(), 
                GameEnums.AllianceBountyTaskDecayType.decay.id(), request.v3);
        entry.setRequestCount(Integer.parseInt(request.v8));
        AllianceBountyActivityService.instance.update(entry);
    }
    
    private void testAllianceBountyShowWeight(RequestContext context, Request request, Response response) {
        AllianceBountyActivityConf conf = AllianceBountyActivityManager.instance.getCurrentConf();
        if (conf == null) {
            response.result = "当前没有开启活动";
            return;
        }
        UserInfo user = parseUserInfo(request.v2);
        if (user == null) {
            response.result = "用户不存在";
            return;
        }
        UserAllianceBountyActivity userEntry = AllianceBountyActivityService.instance.findOrCreateUserAllianceBountyActivity(user.getId(), user.getAllianceId(), conf);
        Map<Integer, Map<String, Integer>> decayMap = AllianceBountyActivityService.instance.getUserDecayTaskMap(userEntry, conf);
        Map<String, RandomElementFactory<AllianceBountyTaskConf>> customLevelConfs = conf.getCustomLevelConfs(decayMap);
        response.result = "衰减的任务类型："+decayMap.toString();
        for (RandomElementFactory<AllianceBountyTaskConf> c : customLevelConfs.values()) {
            response.resultList.add(c.toString());
        }
    }
    
    private void testAllianceBountyResetDecay(RequestContext context, Request request, Response response) {
        AllianceBountyActivityConf conf = AllianceBountyActivityManager.instance.getCurrentConf();
        if (conf == null) {
            response.result = "当前没有开启活动";
            return;
        }
        UserInfo user = parseUserInfo(request.v2);
        if (user == null) {
            response.result = "用户不存在";
            return;
        }
        List<AllianceBountyProbDecay> entries = AllianceBountyActivityService.instance.getStorageManager().query(AllianceBountyProbDecay.class, user.getId());
        for (AllianceBountyProbDecay entry : entries) {
            if (entry.getActivityId() == conf.getBase().getId()) {
                AllianceBountyActivityService.instance.getStorageManager().delete(entry);
            }
        }
        response.result = "已重置";
    }
    
    private void testResetMatrix(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v2);
        if (user == null) {
            response.result = "用户不存在";
            return;
        }
        Matrix matrix = MatrixService.instance.findById(user.getId());
        if (matrix == null ) {
            response.result = "用户能源矩阵初始化错误！";
            return;
        }
        int id = Integer.parseInt(request.v3);
        if (id > matrix.getLevels().size() || id < 0) {
            response.result = "输入参数错误！";
            return;
        }
        if (id == 0) {
            List<Integer> lvs = matrix.getLevels();
            for (int i = 0; i < lvs.size(); i++) {
                lvs.set(i, -2);
            }
            MatrixService.instance.update(matrix);
        } else {
            matrix.getLevels().set(id - 1, -2);
            MatrixService.instance.update(matrix);
        }
        response.result = "操作成功";
    }

    private void testSetMatrixLevel(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v2);
        if (user == null) {
            response.result = "用户不存在";
            return;
        }
        Matrix matrix = MatrixService.instance.findById(user.getId());
        if (matrix == null ) {
            response.result = "用户能源矩阵初始化错误！";
            return;
        }
        int id = Integer.parseInt(request.v3);
        if (id > matrix.getLevels().size() || id <= 0) {
            response.result = "输入矩阵id错误！";
            return;
        }
        EnergyConf conf = ConfigManager.getInstance().getEnergyConfList().get(id - 1);
        int level = Integer.parseInt(request.v8);
        if (level >= conf.getLevelConf().size()) {
            response.result = "输入等级错误！";
            return;
        }
        matrix.setLevel(id - 1, level);
        MatrixService.instance.update(matrix);
        response.result = "操作成功";
    }
    
    // test_open_power_improve_init
    private void testOpenPowerImproveInit(RequestContext context, Request request, Response response) {
        int activityId = Integer.valueOf(request.v2);
        OpenPowerImproveConf conf = OpenPowerImproveActivityManager.instance.getActivityConf(activityId);
        if (conf == null) {
            response.result = "当前没有配置开服冲榜活动";
            return;
        }
        UserPowerImproveActInfo info = OpenPowerImproveActivityService.instance.findActInfoByActId(conf.getBase().getId());
        if (info != null) {
            // 清理旧的数据
            JdbcTemplate template = OpenPowerImproveActivityService.instance.getStorageManager().getDbTool().getJdbcTemplate();
            template.execute("delete from " + UserPowerImproveActInfo.EntryTableName + " where activity_id=" + activityId);
            template.execute("delete from " + UserPowerImproveActRank.EntryTableName + " where activity_id=" + activityId);
            template.execute("delete from " + OperateOpenPowerImproveLog.EntryTableName + " where activity_id=" + activityId);
            
        }
        int startTime = (int) (Time.startOfDay(Time.nowLong()) / Time.Second); // 开始时间设置为当天0点
        int endTime = startTime + Time.DailyTime;
        int endViewTime = endTime + conf.getEndShowTime();
        info = new UserPowerImproveActInfo();
        info.setActivityId(conf.getBase().getId());
        info.setType(conf.getTaskType());
        info.setStartTime(startTime); 
        info.setEndTime(endTime);
        info.setEndViewTime(endViewTime);
        OpenPowerImproveActivityService.instance.create(info);
        ScheduleEventManager.instance.submit(new CheckOpenPowerImproveActivityEvent(conf.getBase().getId(), 0));
        response.result = "活动设置为今日0时开始";
    }
    
    //test_open_power_improve_end
    private void testOpenPowerImproveEnd(RequestContext context, Request request, Response response) {
        int activityId = Integer.valueOf(request.v2);
        OpenPowerImproveConf conf = OpenPowerImproveActivityManager.instance.getActivityConf(activityId);
        if (conf == null) {
            response.result = "当前没有生效的活动";
            return;
        }
        UserPowerImproveActInfo info = OpenPowerImproveActivityService.instance.findActInfoByActId(conf.getBase().getId());
        if (info == null) {
            response.result = "当前没有生效的活动";
            return;
        }
        int endTime = Time.nowInt() + 1 * 60;
        int endViewTime = endTime + conf.getEndShowTime();
        info.setEndTime(endTime);
        info.setEndViewTime(endViewTime);
        OpenPowerImproveActivityService.instance.update(info);
        ScheduleEventManager.instance.submit(new CheckOpenPowerImproveActivityEvent(conf.getBase().getId(), 0));
        response.result = "活动在1分钟后结束";
    }
    
    // test_open_power_improve_query
    private void testOpenPowerImproveQuery(RequestContext context, Request request, Response response) {
        List<String> resList = Lists.newArrayList();
        List<UserPowerImproveActInfo> infos = OpenPowerImproveActivityService.instance.getStorageManager().query(UserPowerImproveActInfo.class,
                UserPowerImproveActInfo.DefaultOwnerId);
        for (UserPowerImproveActInfo info : infos) {
            OpenPowerImproveConf conf = OpenPowerImproveActivityManager.instance.getActivityConf(info.getActivityId());
            if (conf == null) continue;
            resList.add("活动id:" + info.getActivityId());
            resList.add("冲榜类型:" + info.getType().id());
            Instant instant = Instant.ofEpochMilli(info.getStartTime() * Time.Second);
            String startTimeStr = LocalDateTime.ofInstant(instant, ZoneId.systemDefault()).toString();
            instant = Instant.ofEpochMilli(info.getEndTime() * Time.Second);
            String endTimeStr = LocalDateTime.ofInstant(instant, ZoneId.systemDefault()).toString();
            instant = Instant.ofEpochMilli(info.getEndViewTime() * Time.Second);
            String endViewTimeStr = LocalDateTime.ofInstant(instant, ZoneId.systemDefault()).toString();
            String res = String.format("开始时间：%s,结束时间：%s,展示结束时间:%s", startTimeStr, endTimeStr, endViewTimeStr);
            resList.add(res);
            instant = Instant.ofEpochMilli(conf.getBase().getBeginTime() * Time.Second);
            String confStartTimeStr = LocalDateTime.ofInstant(instant, ZoneId.systemDefault()).toString();
            instant = Instant.ofEpochMilli(conf.getBase().getEndTime() * Time.Second);
            String confEndTimeStr = LocalDateTime.ofInstant(instant, ZoneId.systemDefault()).toString();
            res =  String.format("活动开始时间：%s,结束时间：%s", confStartTimeStr, confEndTimeStr);
            resList.add(res);
        }
        response.resultList = resList;
    }
    
    
    private void testUseArmamentBox(RequestContext context, Request request, Response response) {
		long userId = Long.parseLong(request.v2);
		int boxGid = Integer.parseInt(request.v3);
		int count = Integer.parseInt(request.v8);
        try {
	        	 GlobalType gidType = (GlobalType) IdEnum.tryGet(GlobalType.class, boxGid);
	             if (gidType == null) {
	                 response.result = "没有找到 " + boxGid + "对应的宝箱配置!";
	             } else {
	            	 ItemInfo itemInfo = ItemService.instance.getItem(userId, boxGid, 0);
	            	 if(itemInfo.getCount() < count) {
	            		 response.result = "宝箱数量不足！";
	            		 response.success = false;
	     	        	 return;
	            	 }
	            	 ItemService.instance.getUsableItemProcessor(gidType).use(userId, boxGid, 0, count);
	             }
        	
	         } catch (Exception e) {
	        	response.success = false;
	        	return;
         }
		 response.success = true;
	}
    
    private void testSetArmamentSkillLevel(RequestContext context, Request request, Response response) {
		long userId = Long.parseLong(request.v2);
		int level = Integer.parseInt(request.v8);
		List<ArmamentSkill> skills = ArmamentService.instance.getArmamentSkills(userId);
		for(ArmamentSkill skill : skills) {
			skill.setLevel(level -1);
			ArmamentService.instance.updateArmamentSkill(skill);
		}
		 try {
	         } catch (Exception e) {
	        	response.success = false;
         }
		 response.success = true;

    }
    
    
    private void testResetArmament(RequestContext context, Request request, Response response) {
		long userId = Long.parseLong(request.v2);
		 try {
			 	List<Armament> armaments = ArmamentService.instance.getArmaments(userId);
				List<ArmamentSkill> skills = ArmamentService.instance.getArmamentSkills(userId);
				List<ArmamentSlot> slots = ArmamentService.instance.getArmamentSlots(userId);
				List<ArmamentAchievement> achievements = ArmamentService.instance.getArmamentAchievements(userId);
				ArmamentCounter counter = ArmamentService.instance.getArmamentCounter(userId);
				counter.setSlotsInit(0);
				counter.setArmamentBoxCount(0);
				counter.clearArmamentCounter();
				ArmamentService.instance.updateArmamentCounter(counter);
				
				for(Armament a : armaments) {
					ArmamentService.instance.deleteArmament(a);
				}
				
				for(ArmamentSkill a : skills) {
					ArmamentService.instance.deleteArmamentSkill(a);
				}
				
				for(ArmamentSlot a : slots) {
					ArmamentService.instance.deleteArmamentSlot(a);
				}
				
				for(ArmamentAchievement a : achievements) {
					ArmamentService.instance.deleteArmamentAchievement(a);
				}
	         } catch (Exception e) {
	        	response.success = false;
         }
		 response.success = true;

    }

    
    // test_open_power_improve_random_score
    private void testOpenPowerImproveRandomScore(RequestContext context, Request request, Response response) {
        int activityId = Integer.valueOf(request.v2);
        int userNum = Integer.valueOf(request.v3);
        int userMax = 5000;
        OpenPowerImproveConf conf = OpenPowerImproveActivityManager.instance.getActivityConf(activityId);
        if (conf == null) {
            response.result = "当前没有生效的活动";
            return;
        }
        UserPowerImproveActInfo info = OpenPowerImproveActivityService.instance.findActInfoByActId(activityId);
        if (info == null) {
            response.result = "活动id错误";
            return;
        }
        List<Long> userIds = WorldUserManager.getInstance().getAllLocalUsers();
        Collections.shuffle(userIds);
        for (int i = 0; i < Math.min(userNum, userMax); i++) {
            long userId = userIds.get(i);
            UserPowerImproveActRank rank = OpenPowerImproveActivityService.instance.findInfo(userId, activityId);
            if (rank == null) {
                rank = OpenPowerImproveActivityService.instance.createActRank(conf, userId);
            }
            switch (conf.getTaskType()) {
            case building:
            case hero:
            case equip:
            case titan:
            {
                Random rand = new Random();
                long power = rank.getPowerRecord().get(0) + rand.nextInt(10000) + 1; 
                OpenPowerImproveActivityService.instance.updateScore(power, rank, conf);
            }
                break;
            case pet: 
            {
                Random rand = new Random();
                long score = conf.powerToScore(OpenPowerImproveScore.petHealth, rand.nextInt(1000) + 1)
                        + conf.powerToScore(OpenPowerImproveScore.petIntimacy, rand.nextInt(1000) + 1);
                if (score > rank.getScore()) {
                    long old = rank.getScore();
                    rank.setScore(score);
                    rank.setTaskScore(OpenPowerImproveActivityService.instance.convertTask(rank.getTaskTarget(), score));
                    OpenPowerImproveActivityService.instance.logTaskFinish(conf, rank.getUserId(), old, score);
                }
            }
                break;
            default:
                break;
            }
            rank.setRefreshTime(Time.nowLong());
            OpenPowerImproveActivityService.instance.update(rank);
            OpenPowerImproveRanking ranking = OpenPowerImproveActivityManager.instance.getRanking(activityId);
            ranking.recordRanking(rank.getUserId(), rank.getScore(), rank.getRefreshTime());
        }
        response.result = "操作成功";
    }
    
    // test_open_power_improve_add_score
    private void testOpenPowerImproveAddScore(RequestContext context, Request request, Response response) {
        int activityId = Integer.valueOf(request.v2);
        OpenPowerImproveConf conf = OpenPowerImproveActivityManager.instance.getActivityConf(activityId);
        if (conf == null) {
            response.result = "当前没有生效的活动";
            return;
        }
        UserPowerImproveActInfo info = OpenPowerImproveActivityService.instance.findActInfoByActId(activityId);
        if (info == null) {
            response.result = "活动id错误";
            return;
        }
        UserInfo user = parseUserInfo(request.v3);
        if (user == null) {
            response.result = "用户不存在";
            return;
        }
        long userId = user.getId();
        UserPowerImproveActRank rank = OpenPowerImproveActivityService.instance.findInfo(userId, activityId);
        if (rank == null) {
            rank = OpenPowerImproveActivityService.instance.createActRank(conf, userId);
        }
        long power = rank.getPower() + request.v4;
        long score = conf.powerToScore(OpenPowerImproveScore.building, power);
        rank.setScore(rank.getScore() + score);
        rank.setPower(power);
        rank.setTaskScore(OpenPowerImproveActivityService.instance.convertTask(rank.getTaskTarget(), score));
        rank.setRefreshTime(Time.nowLong());
        OpenPowerImproveActivityService.instance.update(rank);
        OpenPowerImproveRanking ranking = OpenPowerImproveActivityManager.instance.getRanking(activityId);
        ranking.recordRanking(rank.getUserId(), rank.getScore(), rank.getRefreshTime());
        response.result = "操作成功";
    }
    
    private void testInvalidWhiteListWords(RequestContext context, Request request, Response response) {
        String str = request.v3;
        if (StringUtils.isEmpty(str)) {
            response.result = "输入文本为空!";
            return;
        }
        response.resultList = new ArrayList<>();
        long time = Time.nowLong();
        this.processInvalidWords(str, response);
        response.resultList.add("本次检查处理时间 ： " + (Time.nowLong() - time) + "ms");
    }
    
    private void processInvalidWords(String str, Response response) {
        Map<String, Collection<String>> processMap =  BadWordManager.instance.replaceInvalidWords(str);
        response.resultList.add("=========================================");
        response.resultList.add("原文:" + str);
        Set<String> whitelist = (Set<String>) processMap.get("whitelist");
        response.resultList.add("使用到的白名单字符串:" + whitelist.toString());
        Set<String> banshu = (Set<String>) processMap.get("banshu");
        response.resultList.add("使用到的版署字符串:" + banshu.toString());
        Set<String> bad = (Set<String>) processMap.get("bad");
        response.resultList.add("使用到的屏蔽字:" + bad.toString());
        List<String> newList = (List<String>) processMap.get("newList");
        response.resultList.add("替换后的字符串为：" + StringUtils.join(newList, ' '));
        response.resultList.add("测试国际服玩家屏蔽字字库");
        processMap =  BadWordManager.instance.replaceInvalidWords(str, null);
        bad = (Set<String>) processMap.get("bad");
        response.resultList.add("使用到的屏蔽字:" + bad.toString());
        newList = (List<String>) processMap.get("newList");
        response.resultList.add("替换后的字符串为：" + StringUtils.join(newList, ' '));
        response.resultList.add("=========================================");
        response.resultList.add("");
        response.resultList.add("");
    }
    
    private void testInvalidWhiteListWordsFromTranslate(RequestContext context, Request request, Response response) {
        String sql = "SELECT * FROM `topic_content_text_translate` WHERE id >= (SELECT floor(RAND() * (SELECT MAX(id) FROM `topic_content_text_translate`))) and tran_lan = 3 ORDER BY id LIMIT 10";
        List<TopicContentTextTranslate> list = GameStorageManager.getInstance().getDbTool().queryList(sql, TopicContentTextTranslate.class, new Object[] {});
        response.resultList = new ArrayList<>();
        long time = Time.nowLong();
        for (TopicContentTextTranslate trans : list) {
            String str = trans.getTranText();
            this.processInvalidWords(str, response);
        }
        response.resultList.add("本次检查处理时间 ： " + (Time.nowLong() - time) + "ms");
    }

    private void testInvalidWords(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v1);
        if (user == null) {
            response.result = "用户不存在";
            return;
        }

        String str = request.v3;
        if (StringUtils.isEmpty(str)) {
            response.result = "输入文本为空!";
            return;
        }
        
        response.resultList = new ArrayList<>();
        response.resultList.add("本次检查找出所有符合条件的违禁词,如果玩家满足大陆用户条件会增加版署检查");
        boolean needBanshu = BadWordManager.instance.needBanshu(user.getId());
        boolean valid = true;

        if (needBanshu) {
            response.resultList.add("玩家" + user.getName() + "判断为需要使用版署加强检查的用户,玩家语言或者IP属于大陆");
            List<String> invalidWords = Lists.newArrayList();
            for (Entry<String, String> ent : BadWordManager.instance.getBanshus().entrySet()) {
                if (str.contains(ent.getKey())) {
                    invalidWords.add(ent.getKey());
                }
            }
            if (invalidWords.size() > 0) {
                valid = false;
                response.resultList.add("包含版署违禁词" + invalidWords);
            }
        }

        {
            List<String> oldList = Lists.newArrayList(StringUtils.split(str, ' '));
            List<String> invalidWords = Lists.newArrayList();            
            for (String s : oldList) {
                if (BadWordManager.instance.getBadwords().containsKey(s.toLowerCase().trim())) {
                    invalidWords.add(s);
                }
            }
            
            if (invalidWords.size() > 0) {
                valid = false;
                response.resultList.add("找到bad_word表关键词，这个是国际服使用关键词，需要做分词忽略大小写完全匹配, 例如输入LOVE you, 那么会触发love关键词但是不会触发LO关键词。当前找到的关键词是" + invalidWords);
            }
        }

        {
            List<String> invalidWords = Lists.newArrayList();
            for (String invalidName : BadWordManager.instance.getBadwordsName().keySet()) {
                if (str.contains(invalidName)) {
                    invalidWords.add(invalidName);
                }
            }
            if (invalidWords.size() > 0) {
                valid = false;
                response.resultList.add("找到bad_word_name表关键词，这个是国际服使用关键词，只要包含就匹配,大小写敏感， 例如输入love you, 那么会触发lo关键词。当前找到的关键词是" + invalidWords);
            }
            
        }
        
        if (valid) {
            response.resultList.add("恭喜，没有找到任何违禁词！");
        }
    }
    
    @SuppressWarnings("unchecked")
    public void testSSOSelectAndUpdate(RequestContext context, Request request, Response response) {
        String ssoName = request.v2;
        JdbcDBTool dbTool = GameStorageManager.getInstance().getActivityDBTool();
        List<Long> userIds = (List<Long>) dbTool.getJdbcTemplate().query(
                "select id from `" + ssoName + "`.`user_account` where server_id=" + ConstantConfig.server_id, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException {
                List<Long> uids = new ArrayList<Long>();
                while (rs.next()) {
                    uids.add(rs.getLong("id"));
                }
                return uids;
            }
        });
        for (int i = 0; i < 32; i++) {
            new Thread(new Runnable() {
                @Override
                public void run() {
                    try {
                        for (int j = 0; j < 100000; j++) {
                            Thread.sleep(((int) (Math.random() * 2) + 1) * 100);
                            long userId = userIds.get((int) (Math.random() * userIds.size()));
                            String name = (String) dbTool.getJdbcTemplate().query("select `name` from `" + ssoName + "`.`user_account` where id=" + userId , new ResultSetExtractor() {
                                @Override
                                public Object extractData(ResultSet rs) throws SQLException {
                                    while(rs.next()) {
                                        return rs.getString("name");
                                    }
                                    return "";
                                }
                            });
                            LoggerService.debug("================= select sso ===================== {} {}", userId, name);
                            Thread.sleep(((int) (Math.random() * 2) + 1) * 100);
                            dbTool.executeUpdate("update `" + ssoName + "`.`user_account` set `name`=? where id=?;", new Object[] { "cmd" + userId, userId });
                            LoggerService.debug("================= update sso 1 ===================== {}", userId);
                            Thread.sleep(((int) (Math.random() * 2) + 1) * 100);
                            dbTool.executeUpdate("update `" + ssoName + "`.`user_account` set `name`=? where id=?;", new Object[]{"Commander" + userId, userId});
                            LoggerService.debug("================= update sso 2 ===================== {}", userId);
                        }
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }

            }).start();
        }
    }

    private void testQueryLegendWar(RequestContext context, Request request, Response response) {
        JdbcDBTool dbTool = GameStorageManager.getInstance().getCrossKingdomWarDbTool();
        List<LegendWar> wars = dbTool.queryList("select * from legend_war where (? between start_time and end_time) and status <= ? ", LegendWar.class,
                new Object[] { Time.nowInt(), LegendWarStatus.Fight4.id() });
        List<Long> warIds = new ArrayList<>();
        LegendWar war = null;
        for (LegendWar w: wars) {
            if (w.getServers().contains(ConstantConfig.server_id)) {
                warIds.add(w.getId());
                war = w;
            }
        }
        if (warIds.size() == 0) {
            response.result = "本服务器没有找到当前存在活跃的蛮荒战斗";
            return;
        } else if (warIds.size() > 1) {
            response.result = "本服务器存在多场蛮荒战斗，对应的war id列表是" + warIds;
            return;
        }

        response.resultList = new ArrayList<>();
        response.resultList.add(String.format("直接从数据库读取的当前活跃蛮荒活动的war id=%d, activity id=%d, status=%s", war.getId(), war.getActivityId(), war.getStatus().toString()));
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        response.resultList.add(String.format("第一阶段开始时间 %s, 结束时间%s", sdf.format(new Date(war.getFight1() * Time.Second)),
                sdf.format(new Date(war.getFight1End() * Time.Second))));
        response.resultList.add(String.format("第二阶段开始时间 %s, 结束时间%s", sdf.format(new Date(war.getFight2() * Time.Second)),
                sdf.format(new Date(war.getFight2End() * Time.Second))));
        response.resultList.add(String.format("第三阶段开始时间 %s, 结束时间%s", sdf.format(new Date(war.getFight3() * Time.Second)),
                sdf.format(new Date(war.getFight3End() * Time.Second))));

        {
            LegendWar currentWar = LegendWarService.instance.getCurrentWar();
            if (currentWar == null) {
                response.resultList.add("LegendWarService.instance.getCurrentWar() 返回的currentWar是null, 开发检查一下代码!");                
            } else if (currentWar != null && currentWar.getId() != war.getId()) {
                response.resultList.add("LegendWarService.instance.getCurrentWar() 返回的currentWar id=" + currentWar.getId() + ", 和数据库直接读取的不同,需要检查！");
            } else {
                response.resultList.add("LegendWarService.instance.getCurrentWar() 返回的currentWar和数据库直接读取数据相同!");
            }
        }
        
        LegendWarActivityConf legendWarActivityConf = LegendWarActivityManager.instance.getCurrentViewValidActivity();
        if (legendWarActivityConf == null) {
            response.resultList.add("LegendWarActivityManager.instance.getCurrentViewValidActivity()没有找到符合条件的LegendWarActivityConf,存在一些问题！");
        } else if (legendWarActivityConf.getId() != war.getActivityId()) {
            response.resultList.add(
                    "LegendWarActivityManager.instance.getCurrentViewValidActivity()返回的活动id为" + legendWarActivityConf.getId() + "和数据库获取的war的activityId不同！！！");
        } else {
            response.resultList.add("LegendWarActivityManager.instance.getCurrentViewValidActivity()数据正常，和数据库的当前war对应");
        }

    }

    public void testModifyLegendWarCurrentStage(RequestContext context, Request request, Response response) {
        JdbcDBTool dbTool = GameStorageManager.getInstance().getCrossKingdomWarDbTool();
        List<LegendWar> wars = dbTool.queryList("select * from legend_war where (? between start_time and end_time) and status <= ? ", LegendWar.class,
                new Object[] { Time.nowInt(), LegendWarStatus.Fight4.id() });
        List<Long> warIds = new ArrayList<>();
        LegendWar war = null;
        for (LegendWar w : wars) {
            if (w.getServers().contains(ConstantConfig.server_id)) {
                warIds.add(w.getId());
                war = w;
            }
        }
        if (warIds.size() == 0) {
            response.result = "本服务器没有找到当前存在活跃的蛮荒战斗";
            return;
        } else if (warIds.size() > 1) {
            response.result = "本服务器存在多场蛮荒战斗，对应的war id列表是" + warIds;
            return;
        }

        if (request.v4 < 5) {
            response.result = "参数错误, 本阶段结束时间必须要在5分钟以上";
            return;
        }
        int fightEndTime = Time.nowInt() + request.v4.intValue() * 60;
        switch (war.getStatus()) {
        case Fight1:
            war.setFight1End(fightEndTime);
            break;
        case Fight2:
            war.setFight2End(fightEndTime);
            break;
        case Fight3:
            war.setFight3End(fightEndTime);
            break;
        case Fight4:
            response.result = "阶段暂时不支持";
            return;
        default:
            response.result = "当前阶段没有战斗，无法修改结束时间!";
            break;
        }
        if (!checkLegendWarValid(war)) {
            response.result = "检查当前蛮荒时间参数非法，例如修改的阶段时间超过了活动时间，或者超过了下一阶段的开始时间!";
        }
        dbTool.update(war);
        response.resultList = new ArrayList<>();
        response.resultList.add("修改会在几分钟内生效");
        response.resultList.add(String.format("当前活跃蛮荒活动的war id=%d, activity id=%d, status=%s", war.getId(), war.getActivityId(), war.getStatus().toString()));
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        response.resultList.add(String.format("第一阶段开始时间 %s, 结束时间%s", sdf.format(new Date(war.getFight1() * Time.Second)),
                sdf.format(new Date(war.getFight1End() * Time.Second))));
        response.resultList.add(String.format("第二阶段开始时间 %s, 结束时间%s", sdf.format(new Date(war.getFight2() * Time.Second)),
                sdf.format(new Date(war.getFight2End() * Time.Second))));
        response.resultList.add(String.format("第三阶段开始时间 %s, 结束时间%s", sdf.format(new Date(war.getFight3() * Time.Second)),
                sdf.format(new Date(war.getFight3End() * Time.Second))));
    }

    public void testModifyLegendWarNextStage(RequestContext context, Request request, Response response) {
        JdbcDBTool dbTool = GameStorageManager.getInstance().getCrossKingdomWarDbTool();
        List<LegendWar> wars = dbTool.queryList("select * from legend_war where (? between start_time and end_time) and status <= ? ", LegendWar.class,
                new Object[] { Time.nowInt(), LegendWarStatus.Fight4.id() });
        List<Long> warIds = new ArrayList<>();
        LegendWar war = null;
        for (LegendWar w : wars) {
            if (w.getServers().contains(ConstantConfig.server_id)) {
                warIds.add(w.getId());
                war = w;
            }
        }
        if (warIds.size() == 0) {
            response.result = "本服务器没有找到当前存在活跃的蛮荒战斗";
            return;
        } else if (warIds.size() > 1) {
            response.result = "本服务器存在多场蛮荒战斗，对应的war id列表是" + warIds;
            return;
        }

        if (request.v4 < 5 || request.v5 - request.v4 < 5) {
            response.result = "参数错误, 下一阶段开始时间距离当前时间必须要超过5分钟，并且阶段持续时间需要大于5分钟";
            return;
        }
        int fightStartTime = Time.nowInt() + request.v4.intValue() * 60;
        int fightEndTime = fightStartTime + request.v5.intValue() * 60;
        switch (war.getStatus()) {
        case Wait1:
            war.setFight1(fightStartTime);
            war.setFight1End(fightEndTime);
            break;
        case Wait2:
            war.setFight2(fightStartTime);
            war.setFight2End(fightEndTime);
            break;
        case Wait3:
            war.setFight3(fightStartTime);
            war.setFight3End(fightEndTime);
            break;
        case Wait4:
            response.result = "阶段暂时不支持";
            return;
        default:
            response.result = "当前阶段正在战斗，无法修改!";
            break;
        }
        if (!checkLegendWarValid(war)) {
            response.result = "检查当前蛮荒时间参数非法，例如修改的阶段时间超过了活动时间，或者超过了下一阶段的开始时间!";
        }
        dbTool.update(war);
        response.resultList = new ArrayList<>();
        response.resultList.add("修改会在几分钟内生效");
        response.resultList.add(String.format("当前活跃蛮荒活动的war id=%d, activity id=%d, status=%s", war.getId(), war.getActivityId(), war.getStatus().toString()));
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        response.resultList.add(String.format("第一阶段开始时间 %s, 结束时间%s", sdf.format(new Date(war.getFight1() * Time.Second)),
                sdf.format(new Date(war.getFight1End() * Time.Second))));
        response.resultList.add(String.format("第二阶段开始时间 %s, 结束时间%s", sdf.format(new Date(war.getFight2() * Time.Second)),
                sdf.format(new Date(war.getFight2End() * Time.Second))));
        response.resultList.add(String.format("第三阶段开始时间 %s, 结束时间%s", sdf.format(new Date(war.getFight3() * Time.Second)),
                sdf.format(new Date(war.getFight3End() * Time.Second))));
    }

    private boolean checkLegendWarValid(LegendWar war) {
        if (war.getFight1End() - war.getFight1() < 5 * 60 || war.getFight2End() - war.getFight2() < 5 * 60 || war.getFight3End() - war.getFight3() < 5 * 60) {
            return false;
        }

        return war.getFight1() - war.getStartTime() >= 5 * 60 && war.getFight2() - war.getFight1End() >= 5 * 60 && war.getFight3() - war.getFight2End() >= 5 * 60
                && war.getEndTime() - war.getFight3End() >= 5 * 60;
    }
    
    
    public void testShowGVGActivity(RequestContext context, Request request, Response response) {
        long activityId = request.v4;
        JdbcDBTool dbTool = GameStorageManager.getInstance().getCrossKingdomWarDbTool();
        ValleyAct act = dbTool.findUniqueBy(ValleyAct.class, "act_id", activityId);
        if (act == null) {
            response.result = "当前没有活动";
            return;
        }
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        response.resultList = new ArrayList<>();
        response.resultList.add(String.format("当前GVG活动id = %d", act.getActId()));
        response.resultList.add(String.format("活动预览时间%s", sdf.format(new Date(act.getPreviewTime()))));
        response.resultList.add(String.format("活动开始时间%s", sdf.format(new Date(act.getStartTime()))));
        response.resultList.add(String.format("活动结束时间%s", sdf.format(new Date(act.getEndTime()))));
        response.resultList.add(String.format("活动结束展示时间%s", sdf.format(new Date(act.getEndviewTime()))));
        response.resultList.add("*****************************************************");
        for (int i = 0; i < act.getGroupStageDays().size(); i++) {
            response.resultList.add(String.format("小组赛第%d天开始时间  %s", i + 1, sdf.format(new Date(act.getGroupStageDays().get(i)))));
        }
        response.resultList.add("*****************************************************");
        for (int i = 0; i < act.getFinalStageDays().size(); i++) {
            response.resultList.add(String.format("淘汰赛第%d天开始时间  %s", i + 1, sdf.format(new Date(act.getFinalStageDays().get(i)))));
        }
        response.resultList.add("*****************************************************");
        ValleyActStatus status = act.getActStatus();
        String str = "未知";
        switch(status) {
        case PREVIEW:
            str = "预览";
            break;
        case GROUP1:
            str = "小组第一天";
            break;
        case GROUP2:
            str = "小组赛第二天";
            break;
        case GROUP3:
            str = "小组赛第三天";
            break;
        case GROUP4:
            str = "小组赛第四天";
            break;
        case GROUP5:
            str = "小组赛第五天";
            break;
        case TOP32PREPARE:
            str = "32进16准备";
            break;
        case TOP32:
            str = "32进16战斗";
            break;
        case TOP16PREPARE:
            str = "16进8准备";
            break;
        case TOP16:
            str = "16进8战斗";
            break;
        case TOP8PREPARE:
            str = "8进4准备";
            break;
        case TOP8:
            str = "8进4战斗";
            break;
        case TOP4PREPARE:
            str = "半决赛准备";
            break;
        case TOP4:
            str = "半决赛战斗";
            break;
        case TOP2PREPARE:
            str = "决赛准备";
            break;
        case TOP2:
            str = "决赛战斗";
            break;
        case RESULT:
            str = "结果展示";
            break;
        case FINISH:
            str = "结束";
            break;
        default:
            break;
        }
        response.resultList.add(String.format("当前处于[%s]阶段", str));
        ValleyWarDataManager.instance.loadInitData();
    }
    
    public void testResetGVGActivity(RequestContext context, Request request, Response response) {
        long activityId = request.v4;
        JdbcDBTool dbTool = GameStorageManager.getInstance().getCrossKingdomWarDbTool();
        ValleyAct act = dbTool.findUniqueBy(ValleyAct.class, "act_id", activityId);
        if (act == null) {
            response.result = "当前没有活动";
            return;
        }
        ValleyWarActivityConf actConf = ValleyWarActivityManager.instance.getActById(activityId);
        act.setPreviewTime(Time.startOfDay(Time.nowLong()));
        act.setStartTime(act.getPreviewTime() + actConf.getShowHours());
        List<Long> groupStageDays = Lists.newArrayList();
        long time = act.getStartTime();
        for (int i = 0; i <= actConf.getGroupStageTurns(); i++) {
            groupStageDays.add(time);
            time += actConf.getGroupHours();
        }
        act.setGroupStageDays(groupStageDays);
        List<Long> finalStageDays = Lists.newArrayList();
        for (int i = 0; i < 10; i++) {
            finalStageDays.add(time);
            time += actConf.getFinalsHours();
        }
        act.setFinalStageDays(finalStageDays);
        act.setEndTime(time);
        act.setEndviewTime(act.getEndTime() + actConf.getResultHours());
        act.setGroupStagePrepared(false);
        act.setTop32Prepared(false);
        act.setTop16Prepared(false);
        act.setTop8Prepared(false);
        act.setTop4Prepared(false);
        act.setTop32Prepared(false);
        act.setTop16Prepared(false);
        act.setTop8Prepared(false);
        act.setTop4Prepared(false);
        act.setTop2Prepared(false);
        act.setChampionPrepared(false);
        act.setGroup1DefPrepared(false);
        act.setGroup2DefPrepared(false);
        act.setGroup3DefPrepared(false);
        act.setGroup4DefPrepared(false);
        act.setTop32DefPrepared(false);
        act.setTop16DefPrepared(false);
        act.setTop8DefPrepared(false);
        act.setTop4DefPrepared(false);
        act.setTop2DefPrepared(false);
        dbTool.update(act);
        List<ValleyActServer> servers = dbTool.findBy(ValleyActServer.class, "act_id", activityId);
        for (ValleyActServer server : servers) {
            server.setInitTime(0);
            server.setPreviewMailTime(0);
            server.setPreviewStartMailTime(0);
            server.setGroupResultMailTime(0);
            server.setSixteenthFinalMailTime(0);
            server.setEighthFinalMailTime(0);
            server.setQuarterFinalMailTime(0);
            server.setSemiFinalMailTime(0);
            server.setFinalMailTime(0);
            server.setSettleMailTime(0);
            dbTool.update(server);
        }
        dbTool.executeUpdate("delete from " + ValleyGrade.EntryTableName + " where act_id = ?", new Object[] { activityId });
        dbTool.executeUpdate("delete from " + ValleyWar.EntryTableName + " where act_id = ?", new Object[] { activityId });
        dbTool.executeUpdate("delete from " + ValleyWarInspire.EntryTableName + " where act_id = ?", new Object[] { activityId });
        dbTool.executeUpdate("delete from " + ValleyFormation.EntryTableName + " where act_id = ?", new Object[] { activityId });
        dbTool.executeUpdate("delete from " + ValleyItemTakeEffect.EntryTableName + " where act_id = ?", new Object[] { activityId });
        dbTool.executeUpdate("delete from " + ValleyWarRetreatItem.EntryTableName + " where act_id = ?", new Object[] { activityId });
        dbTool.executeUpdate("delete from " + ValleyWarFormationLog.EntryTableName + " where act_id = ?", new Object[] { activityId });
        dbTool.executeUpdate("delete from " + ValleyWarUserActScore.EntryTableName + " where act_id = ?", new Object[] { activityId });
        List<Integer> serverIds = actConf.getServerGroupMap().get(actConf.getServerMap().get(ConstantConfig.server_id));
        for (int serverId : serverIds) {
            JdbcDBTool serverDbTool = GameStorageManager.getInstance().getDbToolByServerId(serverId);
            if (serverDbTool == null) {
                continue;
            }
            serverDbTool.executeUpdate("delete from " + ValleyWarDonateUser.EntryTableName + " where act_id = ?", new Object[] { activityId });
            serverDbTool.executeUpdate("delete from " + ValleyWarInspireUser.EntryTableName + " where act_id = ?", new Object[] { activityId });
            serverDbTool.executeUpdate("delete from " + ValleyWarUserScore.EntryTableName + " where act_id = ?", new Object[] { activityId });
        }
        
        response.result = "初始化活动成功";
        testShowGVGActivity(context, request, response);
    }
    
    public void testGVGShowGroup(RequestContext context, Request request, Response response) {
        long activityId = request.v4;
        JdbcDBTool dbTool = GameStorageManager.getInstance().getCrossKingdomWarDbTool();
        ValleyAct act = dbTool.findUniqueBy(ValleyAct.class, "act_id", activityId);
        if (act == null) {
            response.result = "当前没有活动";
            return;
        }
        if (!act.isGroupStagePrepared() ) {
            response.result = "未匹配完成";
            return;
        }
        ValleyWarActivityConf actConf = ValleyWarActivityManager.instance.getActById(activityId);
        List<Map> results = dbTool.getList("select a.`id`, a.`name`, a.`short_name`, a.`server_id`, g.`group_id`, a.`power` from " + ValleyAlliInfo.EntryTableName 
                + " a, " + ValleyGrade.EntryTableName + " g where a.id=g.alli_id and g.act_id=? and g.`alli_group`=?;", new Object[] { activityId, actConf.getServerMap().get(ConstantConfig.server_id) });
        Map<Integer, List<GVGAlliInfo>> infoMap = Maps.newHashMap();
        for (Map row : results) {
            GVGAlliInfo info = new GVGAlliInfo();
            info.id = ((Number) row.get("id")).longValue();
            info.name = row.get("name").toString();
            info.shortName = row.get("short_name").toString();
            info.serverId = ((Number) row.get("server_id")).intValue();
            info.groupId = ((Number) row.get("group_id")).intValue();
            info.power = ((Number) row.get("power")).longValue();
            List<GVGAlliInfo> lst = infoMap.get(info.groupId);
            if (lst == null) {
                lst = Lists.newArrayList();
                infoMap.put(info.groupId, lst);
            }
            lst.add(info);
        }
        List<ValleyWar> wars = dbTool.queryList("select * from " + ValleyWar.EntryTableName + 
                " where act_id=? and start_time>=? and end_time<=? and alli_group=?;", ValleyWar.class,
                new Object[] { activityId, act.getGroupStageDays().get(1), act.getFinalStageDays().get(0), actConf.getServerMap().get(ConstantConfig.server_id) });
        Map<Long, Long> scores = Maps.newHashMap();
        for (ValleyWar war : wars) {
            long score = scores.getOrDefault(war.getAttAllianceId(), 0L);
            score += war.getAtkScore();
            scores.put(war.getAttAllianceId(), score);
        }
        response.resultList = new ArrayList<>();
        response.resultList.add("*******************小组赛******************************");
        for (int i = 0; i < 8; i++) {
            List<GVGAlliInfo> lst = infoMap.get(i);
            for (GVGAlliInfo info : lst) {
                info.score = scores.get(info.id);
            }
            lst.sort(new Comparator<GVGAlliInfo>() {

                @Override
                public int compare(GVGAlliInfo o1, GVGAlliInfo o2) {
                    if (o1.score == o2.score) {
                        if (o1.power == o2.power) {
                            return o2.id > o1.id ? -1 : 1;
                        }
                        return o1.power > o2.power ? -1 : 1;
                    }
                    return o1.score > o2.score ? -1 : 1;
                }

            });
            response.resultList.add(String.format("=========================小组%d=========================", i));
            for (int j = 0; j < lst.size(); j++) {
                GVGAlliInfo info = lst.get(j);
                response.resultList.add(String.format("%d: #%d(%s)%s(id:%d)\t战力:%d\t积分:%d", j + 1, info.serverId, info.shortName, info.name, info.id, info.power, info.score));
            }
        }
    }
    
    public static class GVGAlliInfo {
        public long id;
        public String name;
        public String shortName;
        public int serverId;
        public int grade;
        public int groupId;
        public int finalGroupId;
        public long score;
        public long power;
    }
    
    public void testGVGShowGroupWar(RequestContext context, Request request, Response response) {
        long activityId = request.v4;
        JdbcDBTool dbTool = GameStorageManager.getInstance().getCrossKingdomWarDbTool();
        ValleyAct act = dbTool.findUniqueBy(ValleyAct.class, "act_id", activityId);
        if (act == null) {
            response.result = "当前没有活动";
            return;
        }
        if (!act.isGroupStagePrepared() ) {
            response.result = "未匹配完成";
            return;
        }
        ValleyWarActivityConf actConf = ValleyWarActivityManager.instance.getActById(activityId);
        long groupId = Integer.valueOf(request.v2);
        List<Map> results = dbTool.getList("select a.`id`, a.`name`, a.`short_name`, a.`server_id`, g.`group_id`, a.`power` from " + ValleyAlliInfo.EntryTableName 
                + " a, " + ValleyGrade.EntryTableName + " g where a.id=g.alli_id and g.act_id=? and g.group_id=? and g.alli_group=?;", 
                new Object[] { activityId, groupId, actConf.getServerMap().get(ConstantConfig.server_id) });
        Map<Long, GVGAlliInfo> infoMap = Maps.newHashMap();
        for (Map row : results) {
            GVGAlliInfo info = new GVGAlliInfo();
            info.id = ((Number) row.get("id")).longValue();
            info.name = row.get("name").toString();
            info.shortName = row.get("short_name").toString();
            info.serverId = ((Number) row.get("server_id")).intValue();
            info.groupId = ((Number) row.get("group_id")).intValue();
            info.power = ((Number) row.get("power")).longValue();
            infoMap.put(info.id, info);
        }
        List<ValleyWar> wars = dbTool.queryList("select * from " + ValleyWar.EntryTableName + 
                " where act_id=? and group_id=? and start_time>=? and start_time<=? and alli_group=?;", ValleyWar.class, 
                new Object[] { activityId, groupId, act.getGroupStageDays().get(0), act.getGroupStageDays().get(4), actConf.getServerMap().get(ConstantConfig.server_id) });
        Map<Long, List<ValleyWar>> alliWarMap = Maps.newHashMap();
        for (ValleyWar war : wars) {
            if (!alliWarMap.containsKey(war.getAttAllianceId())) {
                alliWarMap.put(war.getAttAllianceId(), Lists.newArrayList());   
            }
            List<ValleyWar> lst = alliWarMap.get(war.getAttAllianceId());
            lst.add(war);
        }
        response.resultList = new ArrayList<>();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        for (Entry<Long, List<ValleyWar>> entry : alliWarMap.entrySet()) {
            response.resultList.add("**********************************************");
            GVGAlliInfo info = infoMap.get(entry.getKey());
            response.resultList.add(String.format("联盟#%d(%s)%s(id:%d)战力:%d\t赛程", info.serverId, info.shortName, info.name, info.id, info.power));
            for (ValleyWar war : entry.getValue()) {
                GVGAlliInfo def = infoMap.get(war.getDefAllianceId());
                response.resultList.add(String.format("%s-%s 防守方#%d(%s)%s(id:%d) ", sdf.format(new Date(war.getStartTime())), 
                        sdf.format(new Date(war.getEndTime())), def.serverId, def.shortName, def.name, def.id));
            }
        }
        
    }
    
    public void testGVGAddScore(RequestContext context, Request request, Response response) {
        long activityId = request.v4;
        JdbcDBTool dbTool = GameStorageManager.getInstance().getCrossKingdomWarDbTool();
        ValleyAct act = dbTool.findUniqueBy(ValleyAct.class, "act_id", activityId);
        if (act == null) {
            response.result = "当前没有活动";
            return;
        }
        if (!act.isGroupStagePrepared() ) {
            response.result = "未匹配完成";
            return;
        }
        long allianceId = Long.valueOf(request.v2);
        List<ValleyWar> wars = dbTool.queryList("select * from " + ValleyWar.EntryTableName + 
                " where act_id=? and att_alli_id=?;", ValleyWar.class, new Object[] { activityId, allianceId });
        if (wars == null || wars.size() == 0) {
            response.result = "联盟没有参赛信息";
            return;
        }
        String dateString = request.v3;
        int score = Integer.valueOf(request.v8);
        if (Strings.isNullOrEmpty(dateString)) {
            for (ValleyWar war : wars) {
                war.setAtkScore(war.getAtkScore() + score);
                dbTool.update(war);
            }
        } else {
            try {
                Date date = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse(dateString);
                long time = date.getTime();
                for (ValleyWar war : wars) {
                    if (war.getStartTime() == time) {
                        war.setAtkScore(war.getAtkScore() + score);
                        dbTool.update(war);
                    }
                }
            } catch (ParseException e) {
                e.printStackTrace();
            }
        }
        response.result = "添加积分成功";
    }
    
    public void testGVGGotoNextStage(RequestContext context, Request request, Response response) {
        long activityId = request.v4;
        JdbcDBTool dbTool = GameStorageManager.getInstance().getCrossKingdomWarDbTool();
        ValleyAct act = dbTool.findUniqueBy(ValleyAct.class, "act_id", activityId);
        if (act == null) {
            response.result = "当前没有活动";
            return;
        }
        if (!act.isSettle()) {
            response.result = "请等待上一个阶段结算完毕再操作！";
            return;
        }
        String type = request.v2;
        ValleyWarActivityConf actConf = ValleyWarActivityManager.instance.getActById(activityId);
        List<ValleyWar> wars = dbTool.queryList("select * from " + ValleyWar.EntryTableName + 
                " where act_id=?;", ValleyWar.class, new Object[] { activityId });
        if (type.equals("day")) {
            act.setPreviewTime(act.getPreviewTime() - actConf.getShowHours());
            act.setStartTime(act.getStartTime() - actConf.getGroupHours());
            List<Long> groupStageDays = Lists.newArrayList();
            long time = act.getStartTime();
            for (int i = 0; i <= actConf.getGroupStageTurns(); i++) {
                groupStageDays.add(time);
                time += actConf.getGroupHours();
            }
            act.setGroupStageDays(groupStageDays);
            List<Long> finalStageDays = Lists.newArrayList();
            for (int i = 0; i < 10; i++) {
                finalStageDays.add(time);
                time += actConf.getFinalsHours();
            }
            act.setFinalStageDays(finalStageDays);
            act.setEndTime(time);
            act.setEndviewTime(act.getEndTime() + actConf.getResultHours());
            dbTool.update(act);
            if (wars != null && wars.size() > 0) {
                for (ValleyWar war : wars) {
                    war.setStartTime(war.getStartTime() - Time.Day);
                    war.setEndTime(war.getEndTime() - Time.Day);
                    dbTool.update(war);
                }
            }
        } else if (type.equals("stage")) {
            ValleyActStatus status = act.getActStatus();
            long time = Time.startOfDay(Time.nowLong());
            switch (status) {
            case PREVIEW:
                time = time - actConf.getShowHours();
                break;
            case GROUP1:
            case GROUP2:
            case GROUP3:
            case GROUP4:
            case GROUP5:
                time = time - actConf.getShowHours() - actConf.getGroupHours() * 5;
                if (wars != null && wars.size() > 0) {
                    for (ValleyWar war : wars) {
                        war.setStartTime(war.getStartTime() - actConf.getGroupHours() * (ValleyActStatus.TOP32PREPARE.id() - status.id()));
                        war.setEndTime(war.getStartTime() + actConf.getGroupHours());
                        dbTool.update(war);
                    }
                }
                break;
            case TOP32PREPARE:
            case TOP32:
            case TOP16PREPARE:
            case TOP16:
            case TOP8PREPARE:
            case TOP8:
            case TOP4PREPARE:
            case TOP4:
            case TOP2PREPARE:
            case TOP2:
                time = time - actConf.getShowHours() - actConf.getGroupHours() * 5 - actConf.getFinalsHours() * (status.id() - ValleyActStatus.TOP32PREPARE.id() + 1);
                if (wars != null && wars.size() > 0) {
                    for (ValleyWar war : wars) {
                        war.setStartTime(war.getStartTime() - actConf.getFinalsHours());
                        war.setEndTime(war.getStartTime() + actConf.getFinalsHours());
                        dbTool.update(war);
                    }
                }
                break;
            case RESULT:
                time = time - actConf.getShowHours() - actConf.getGroupHours() * 5 - actConf.getFinalsHours() * 10 - actConf.getResultHours();
                if (wars != null && wars.size() > 0) {
                    for (ValleyWar war : wars) {
                        war.setStartTime(war.getStartTime() - actConf.getResultHours());
                        war.setEndTime(war.getStartTime() + actConf.getFinalsHours());
                        dbTool.update(war);
                    }
                }
                break;
            case FINISH:
            default:
                if (wars != null && wars.size() > 0) {
                    for (ValleyWar war : wars) {
                        war.setStartTime(war.getStartTime() - actConf.getResultHours());
                        war.setEndTime(war.getStartTime() + actConf.getFinalsHours());
                        dbTool.update(war);
                    }
                }
                time = time - actConf.getShowHours() - actConf.getGroupHours() * 5 - actConf.getFinalsHours() * 10 - actConf.getResultHours() * 2;
                break;
            }
            act.setPreviewTime(time);
            time += actConf.getShowHours();
            act.setStartTime(time);
            List<Long> groupStageDays = Lists.newArrayList();
            for (int i = 0; i <= actConf.getGroupStageTurns(); i++) {
                groupStageDays.add(time);
                time += actConf.getGroupHours();
            }
            act.setGroupStageDays(groupStageDays);
            List<Long> finalStageDays = Lists.newArrayList();
            for (int i = 0; i < 10; i++) {
                finalStageDays.add(time);
                time += actConf.getFinalsHours();
            }
            act.setFinalStageDays(finalStageDays);
            act.setEndTime(time);
            time += actConf.getResultHours();
            act.setEndviewTime(time);
            dbTool.update(act);
        }
        testShowGVGActivity(context, request, response);
    }
    
    public void testGVGShowFinal(RequestContext context, Request request, Response response) {
        long activityId = request.v4;
        JdbcDBTool dbTool = GameStorageManager.getInstance().getCrossKingdomWarDbTool();
        ValleyAct act = dbTool.findUniqueBy(ValleyAct.class, "act_id", activityId);
        if (act == null) {
            response.result = "当前没有活动";
            return;
        }
        if (!act.isTop32Prepared()) {
            response.result = "未匹配完成";
            return;
        }
        ValleyWarActivityConf actConf = ValleyWarActivityManager.instance.getActById(activityId);
        List<Map> results = dbTool.getList("select a.`id`, a.`name`, a.`short_name`, a.`server_id`, g.`group_id`, g.`final_group_id`, g.`grade` from "
                + ValleyAlliInfo.EntryTableName + " a, " + ValleyGrade.EntryTableName + " g where a.id=g.alli_id and g.act_id=? and g.grade>1 and alli_group=?;", 
                new Object[] { activityId, actConf.getServerMap().get(ConstantConfig.server_id) });
        Map<Integer, List<GVGAlliInfo>> infoMap = Maps.newHashMap();
        for (Map row : results) {
            GVGAlliInfo info = new GVGAlliInfo();
            info.id = ((Number) row.get("id")).longValue();
            info.name = row.get("name").toString();
            info.shortName = row.get("short_name").toString();
            info.serverId = ((Number) row.get("server_id")).intValue();
            info.groupId = ((Number) row.get("group_id")).intValue();
            info.grade = ((Number) row.get("grade")).intValue();
            info.finalGroupId = ((Number) row.get("final_group_id")).intValue();
            List<GVGAlliInfo> lst = infoMap.get(info.finalGroupId);
            if (lst == null) {
                lst = Lists.newArrayList();
                infoMap.put(info.finalGroupId, lst);
            }
            lst.add(info);
        }
        response.resultList = new ArrayList<>();
        response.resultList.add("=========================32强=========================");
        for (int i = 0; i < 16; i += 4) {
            if (i == 0) {
                response.resultList.add("*************A*************");
            } else if (i == 4) {
                response.resultList.add("*************B*************");
            } else if (i == 8) {
                response.resultList.add("*************C*************");
            } else if (i == 12) {
                response.resultList.add("*************D*************");
            }
            {
                GVGAlliInfo info1 = infoMap.get(i).get(0);
                GVGAlliInfo info2 = infoMap.get(i).get(1);
                GVGAlliInfo info3 = infoMap.get(i + 1).get(0);
                GVGAlliInfo info4 = infoMap.get(i + 1).get(1);
                response.resultList.add(String.format("#%d(%s)%s(id:%d)  ----  #%d(%s)%s(id:%d)    |+++|    #%d(%s)%s(id:%d)  ----  #%d(%s)%s(id:%d)", 
                        info1.serverId, info1.shortName, info1.name, info1.id, 
                        info2.serverId, info2.shortName, info2.name, info2.id, 
                        info3.serverId, info3.shortName, info3.name, info3.id, 
                        info4.serverId, info4.shortName, info4.name, info4.id));
            }
            {
                GVGAlliInfo info1 = infoMap.get(i + 2).get(0);
                GVGAlliInfo info2 = infoMap.get(i + 2).get(1);
                GVGAlliInfo info3 = infoMap.get(i + 3).get(0);
                GVGAlliInfo info4 = infoMap.get(i + 3).get(1);
                response.resultList.add(String.format("#%d(%s)%s(id:%d)  ----  #%d(%s)%s(id:%d)    |+++|    #%d(%s)%s(id:%d)  ----  #%d(%s)%s(id:%d)", 
                        info1.serverId, info1.shortName, info1.name, info1.id, 
                        info2.serverId, info2.shortName, info2.name, info2.id, 
                        info3.serverId, info3.shortName, info3.name, info3.id, 
                        info4.serverId, info4.shortName, info4.name, info4.id));
            }
        }
        ValleyActStatus status = act.getActStatus();
        if (status.id() >= ValleyActStatus.TOP16PREPARE.id() && !act.isTop16Prepared()) {
            response.resultList.add("=============================================");
            response.resultList.add("16强匹配未完成！！");
        }
        if (status.id() >= ValleyActStatus.TOP16PREPARE.id() && act.isTop16Prepared()) {
            response.resultList.add("=========================16强=========================");
            for (int i = 0; i < 16; i += 4) {
                if (i == 0) {
                    response.resultList.add("*************A*************");
                } else if (i == 4) {
                    response.resultList.add("*************B*************");
                } else if (i == 8) {
                    response.resultList.add("*************C*************");
                } else if (i == 12) {
                    response.resultList.add("*************D*************");
                }
                {
                    GVGAlliInfo info1 = null;
                    GVGAlliInfo info2 = null;
                    for (GVGAlliInfo info : infoMap.get(i)) {
                        if (info.grade >= 3) {
                            info1 = info;
                            break;
                        }
                    }
                    for (GVGAlliInfo info : infoMap.get(i + 1)) {
                        if (info.grade >= 3) {
                            info2 = info;
                            break;
                        }
                    }
                    response.resultList.add(String.format("#%d(%s)%s(id:%d)  ----  #%d(%s)%s(id:%d)", 
                            info1.serverId, info1.shortName, info1.name, info1.id, 
                            info2.serverId, info2.shortName, info2.name, info2.id));
                }
                {
                    GVGAlliInfo info1 = null;
                    GVGAlliInfo info2 = null;
                    for (GVGAlliInfo info : infoMap.get(i + 2)) {
                        if (info.grade >= 3) {
                            info1 = info;
                            break;
                        }
                    }
                    for (GVGAlliInfo info : infoMap.get(i + 3)) {
                        if (info.grade >= 3) {
                            info2 = info;
                            break;
                        }
                    }
                    response.resultList.add(String.format("#%d(%s)%s(id:%d)  ----  #%d(%s)%s(id:%d)", 
                            info1.serverId, info1.shortName, info1.name, info1.id, 
                            info2.serverId, info2.shortName, info2.name, info2.id));
                }
            }
            if (status.id() >= ValleyActStatus.TOP8PREPARE.id() && !act.isTop8Prepared()) {
                response.resultList.add("=============================================");
                response.resultList.add("8强匹配未完成！！");
            }
            if (status.id() >= ValleyActStatus.TOP8PREPARE.id() && act.isTop8Prepared()) {
                response.resultList.add("=========================8强=========================");
                for (int i = 0; i < 16; i += 4) {
                    if (i == 0) {
                        response.resultList.add("*************A*************");
                    } else if (i == 4) {
                        response.resultList.add("*************B*************");
                    } else if (i == 8) {
                        response.resultList.add("*************C*************");
                    } else if (i == 12) {
                        response.resultList.add("*************D*************");
                    }
                    {
                        GVGAlliInfo info1 = null;
                        GVGAlliInfo info2 = null;
                        for (GVGAlliInfo info : infoMap.get(i)) {
                            if (info.grade >= 4) {
                                info1 = info;
                                break;
                            }
                        }
                        for (GVGAlliInfo info : infoMap.get(i + 1)) {
                            if (info.grade >= 4) {
                                info1 = info;
                                break;
                            }
                        }
                        for (GVGAlliInfo info : infoMap.get(i + 2)) {
                            if (info.grade >= 4) {
                                info2 = info;
                                break;
                            }
                        }
                        for (GVGAlliInfo info : infoMap.get(i + 3)) {
                            if (info.grade >= 4) {
                                info2 = info;
                                break;
                            }
                        }
                        response.resultList.add(String.format("#%d(%s)%s(id:%d)  ----  #%d(%s)%s(id:%d)", 
                                info1.serverId, info1.shortName, info1.name, info1.id, 
                                info2.serverId, info2.shortName, info2.name, info2.id));
                    }
                    
                }
            }

            if (status.id() >= ValleyActStatus.TOP4PREPARE.id() && !act.isTop4Prepared()) {
                response.resultList.add("=============================================");
                response.resultList.add("半决赛匹配未完成！！");
            }
            if (status.id() >= ValleyActStatus.TOP4PREPARE.id() && act.isTop4Prepared()) {
                response.resultList.add("=========================半决赛=========================");
                for (int i = 0; i < 16; i += 8) {
                    {
                        GVGAlliInfo info1 = null;
                        GVGAlliInfo info2 = null;
                        for (GVGAlliInfo info : infoMap.get(i)) {
                            if (info.grade >= 5) {
                                info1 = info;
                                break;
                            }
                        }
                        for (GVGAlliInfo info : infoMap.get(i + 1)) {
                            if (info.grade >= 5) {
                                info1 = info;
                                break;
                            }
                        }
                        for (GVGAlliInfo info : infoMap.get(i + 2)) {
                            if (info.grade >= 5) {
                                info1 = info;
                                break;
                            }
                        }
                        for (GVGAlliInfo info : infoMap.get(i + 3)) {
                            if (info.grade >= 5) {
                                info1 = info;
                                break;
                            }
                        }
                        for (GVGAlliInfo info : infoMap.get(i + 4)) {
                            if (info.grade >= 5) {
                                info2 = info;
                                break;
                            }
                        }
                        for (GVGAlliInfo info : infoMap.get(i + 5)) {
                            if (info.grade >= 5) {
                                info2 = info;
                                break;
                            }
                        }
                        for (GVGAlliInfo info : infoMap.get(i + 6)) {
                            if (info.grade >= 5) {
                                info2 = info;
                                break;
                            }
                        }
                        for (GVGAlliInfo info : infoMap.get(i + 7)) {
                            if (info.grade >= 5) {
                                info2 = info;
                                break;
                            }
                        }
                        response.resultList.add(String.format("#%d(%s)%s(id:%d)  ----  #%d(%s)%s(id:%d)", 
                                info1.serverId, info1.shortName, info1.name, info1.id, 
                                info2.serverId, info2.shortName, info2.name, info2.id));
                    }
                }
            }

            if (status.id() >= ValleyActStatus.TOP2PREPARE.id() && !act.isTop2Prepared()) {
                response.resultList.add("=============================================");
                response.resultList.add("决赛匹配未完成！！");
            }
            if (status.id() >= ValleyActStatus.TOP2PREPARE.id() && act.isTop2Prepared()) {
                response.resultList.add("=========================决赛=========================");
                List<GVGAlliInfo> lst = Lists.newArrayList();
                for (int i = 0; i < 16; i += 8) {
                    GVGAlliInfo info = null;
                    for (int j = 0; j < 8; j++) {
                        for (GVGAlliInfo ga : infoMap.get(i + j)) {
                            if (ga.grade >= 6) {
                                info = ga;
                                break;
                            }
                        }
                        if (info != null) {
                            lst.add(info);
                            break;
                        }
                    }
                }
                GVGAlliInfo info1 = lst.get(0);
                GVGAlliInfo info2 = lst.get(1);
                response.resultList.add(String.format("#%d(%s)%s(id:%d)  ----  #%d(%s)%s(id:%d)", 
                        info1.serverId, info1.shortName, info1.name, info1.id, 
                        info2.serverId, info2.shortName, info2.name, info2.id));
            }

            if (status.id() > ValleyActStatus.TOP2.id() && !act.isChampionPrepared()) {
                response.resultList.add("=============================================");
                response.resultList.add("冠军未产生！！");
            }
            if (status.id() > ValleyActStatus.TOP2.id() && act.isChampionPrepared()) {
                response.resultList.add("=========================冠军=========================");
                boolean find = false;
                for (int i = 0; i < 16; i++) {
                    for (GVGAlliInfo info : infoMap.get(i)) {
                        if (info.grade == 7) {
                            find = true;
                            response.resultList.add(String.format("#%d(%s)%s(id:%d)", info.serverId, info.shortName, info.name, info.id));
                            break;
                        }
                    }
                    if (find) break;
                }
            }
        }
    }
    
    private ValleyAlliInfo findValleyAlliInfo(List<ValleyAlliInfo> list, String keyword) {
        ValleyAlliInfo ret = null;
        for (ValleyAlliInfo info : list) {
            if (info.getShortName().equals(keyword)) {
                ret = info;
                break;
            }
        }
        return ret;
    }
    
    public void testGVGForceMatch(RequestContext context, Request request, Response response) {
        long activityId = request.v4;
        JdbcDBTool dbTool = GameStorageManager.getInstance().getCrossKingdomWarDbTool();
        ValleyAct act = dbTool.findUniqueBy(ValleyAct.class, "act_id", activityId);
        if (act == null) {
            response.result = "当前没有活动  valley_act error";
            return;
        }
        ValleyActStatus status = act.getActStatus();
        if (status.id() != ValleyActStatus.PREVIEW.id()) {
            response.result = "当前活动不是预览阶段，请先初始化活动";
            return;
        }
        
        List<ValleyActServer> actSvrList = ValleyWarDbToolManager.instance.getReadDbTool().queryList("select * from " + ValleyActServer.EntryTableName + " where act_id = " + activityId 
                + " and server_id=" + ConstantConfig.server_id, ValleyActServer.class, new Object[] {});
        if (actSvrList.size() == 0) {
            response.result = "当前没有活动 valley_act_server error";
            return;
        }
        ValleyActServer actSvr = actSvrList.get(0);
        if (actSvr.getInitTime() == 0) {
            response.result = "请稍等一分钟再重试，初始化联盟信息。";
            return;
        }
        
        ValleyWarActivityConf actConf = ValleyWarActivityManager.instance.getActById(activityId);
        int serverGroup = actConf.getServerMap().get(ConstantConfig.server_id);
        LoggerService.debug("testGVGForceMatch servergroup {}", serverGroup);
        List<Integer> servers = actConf.getServerGroupMap().get(serverGroup);
        LoggerService.debug("testGVGForceMatch servers {}", StringUtils.join(servers, ","));
        List<ValleyAlliInfo> alliInfos = ValleyWarDbToolManager.instance.getReadDbTool().queryList("select * from " + ValleyAlliInfo.EntryTableName + 
                " where server_id in ("+ StringUtils.join(servers, ",") +")", ValleyAlliInfo.class, new Object[] {  });
        LoggerService.debug("testGVGForceMatch alliInfos {}", alliInfos.size());
        ValleyAlliInfo alliance1 = findValleyAlliInfo(alliInfos, request.v2);
        if (alliance1 == null) {
            response.result = "未找到联盟A";
            return;
        }
        ValleyAlliInfo alliance2 = findValleyAlliInfo(alliInfos, request.v3);
        if (alliance2 == null) {
            response.result = "未找到联盟B";
            return;
        }
        
        List<Long> alliIds = Lists.newArrayList(alliance1.getId(), alliance2.getId());
        Map<Long, ValleyAlliInfo> infoMap = ValleyWarDbToolManager.instance.findAlliMap(alliIds);
        for (long allianceId : alliIds) {
            ValleyAlliInfo info = infoMap.get(allianceId);
            ViewLegendAlliInfo view = LegendWarService.instance.createLegendAlliInfo(allianceId);
            if (info == null) {
                info = new ValleyAlliInfo();
                info.fillData(view);
                ValleyWarDbToolManager.instance.createValleyAlliInfo(info);
            } else {
                info.fillData(view);
                ValleyWarDbToolManager.instance.updateValleyAlliInfo(info);
            }
        }
        
        List<ValleyGrade> grades = dbTool.queryList("select * from " + ValleyGrade.EntryTableName + " where act_id=? and alli_group=?;", 
                ValleyGrade.class, new Object[] { activityId, actConf.getServerMap().get(ConstantConfig.server_id) });
        boolean hasAlli1 = false;
        boolean hasAlli2 = false;
        for (ValleyGrade grade : grades) {
            if (grade.getAllianceId() == alliance1.getId()) {
                hasAlli1 = true;
            }
            if (grade.getAllianceId() == alliance2.getId()) {
                hasAlli2 = true;
            }
        }
        
        if (!hasAlli1) {
            for (ValleyGrade grade : grades) {
                if (grade.getAllianceId() != alliance2.getId()) {
                    grade.setAllianceId(alliance1.getId());
                    grade.setServerId(alliance1.getServerId());
                    dbTool.update(grade);
                    break;
                }
            }
        }
        if (!hasAlli2) {
            for (ValleyGrade grade : grades) {
                if (grade.getAllianceId() != alliance1.getId()) {
                    grade.setAllianceId(alliance2.getId());
                    grade.setServerId(alliance2.getServerId());
                    dbTool.update(grade);
                    break;
                }
            }
        }
        
        act.setPreviewTime(act.getPreviewTime() - actConf.getShowHours());
        act.setStartTime(act.getStartTime() - actConf.getGroupHours());
        List<Long> groupStageDays = Lists.newArrayList();
        long time = act.getStartTime();
        for (int i = 0; i <= actConf.getGroupStageTurns(); i++) {
            groupStageDays.add(time);
            time += actConf.getGroupHours();
        }
        act.setGroupStageDays(groupStageDays);
        List<Long> finalStageDays = Lists.newArrayList();
        for (int i = 0; i < 10; i++) {
            finalStageDays.add(time);
            time += actConf.getFinalsHours();
        }
        act.setFinalStageDays(finalStageDays);
        act.setEndTime(time);
        act.setEndviewTime(act.getEndTime() + actConf.getResultHours());
        act.setGroupStagePrepared(true);
        dbTool.update(act);
        for (int serverGrop : actConf.getServerGroupMap().keySet()) {
            List<Long> allianceIdList = getPreAlliancId(activityId, ValleyActAlliGrade.Group.id(), serverGrop);
            if (actConf.getServerMap().get(ConstantConfig.server_id) == serverGrop) {
                initValleyGroup(actConf, act, allianceIdList, alliIds);
            } else {
                initValleyGroup(actConf, act, allianceIdList, null);
            }
            initValleyWarInspire(act, allianceIdList);
        }
    }
    
    private void initValleyWarInspire(ValleyAct act, List<Long> allianceIdList) {
        for (long allianceId : allianceIdList) {
            ValleyWarInspire inspire = new ValleyWarInspire();
            inspire.setActId(act.getActId());
            inspire.setAllianceId(allianceId);
            inspire.setInProgress(GVGConfManager.getInstance().inspireInitLv());
            inspire.setActive(Lists.newArrayList());
            GameStorageManager.getInstance().getCrossKingdomWarDbTool().save(inspire);    
        }
    }
    
    private List<Long> getPreAlliancId(Long actId, int grade, int index) {
        JdbcDBTool dbTool = GameStorageManager.getInstance().getCrossKingdomWarDbTool();
        List<Long> list = dbTool.getJdbcTemplate().queryForList("select alli_id from " + ValleyGrade.EntryTableName + " where act_id = " + actId
                + " and grade = " + grade + " and alli_group = " + index + " order by final_group_id asc", Long.class);
        return list;
    }
    
    public RandomElementFactory<Integer> getBattleSvrFac() {
        JdbcDBTool dbTool = GameStorageManager.getInstance().getCrossKingdomWarDbTool();
        List<Integer> list = dbTool.getJdbcTemplate().queryForList("select id from " + ValleyServerConfig.EntryTableName
                + " where status=1", Integer.class);
        RandomElementFactory<Integer> fac = new RandomElementFactory<Integer>();
        for (int l : list) {
            fac.add(l, 100);
        }
        return fac;
    }
    
    private void initValleyGroup(ValleyWarActivityConf conf, ValleyAct act, List<Long> allianceIdList, List<Long> forceIdList) {
        RandomElementFactory<Integer> fac = getBattleSvrFac();

        int groupSize = conf.getGroupSize();
        int groupCount = allianceIdList.size() / groupSize;
        Multimap<Integer, Long> prepareMap = ArrayListMultimap.create();
        List<Long> prematchIds = Lists.newArrayList(); 
        if (forceIdList != null) {
            prematchIds.addAll(forceIdList);
            for (int i = 0; i < allianceIdList.size(); i++) {
                if (!prematchIds.contains(allianceIdList.get(i))) {
                    prematchIds.add(allianceIdList.get(i));
                }
            }
        }
        
        for (int i = 0; i < groupSize; i++) {
            for (int j = 0; j < groupCount; j++) {
                prepareMap.put(i, prematchIds.get(j + groupCount * i));
            }
        }
        
        for (Entry<Integer, Collection<Long>> ent : prepareMap.asMap().entrySet()) {
            int groupId = ent.getKey();
            List<Long> alliList = Lists.newArrayList(ent.getValue());
            initPreValleyGroup(conf, act, alliList, fac, groupId);
            LoggerService.debug("initValleyGroup initPreValleyGroup end");
            updateValleyGradeGroup(act.getActId(), groupId, alliList);
        }
    }
        
    private void initPreValleyGroup(ValleyWarActivityConf actConf, ValleyAct act, List<Long> alliList, RandomElementFactory<Integer> fac, int group) {
        JdbcDBTool dbTool = GameStorageManager.getInstance().getCrossKingdomWarDbTool();
        Map<Integer, PreGroup> preGroupMap = actConf.getPreGroupMap();
        for (int i = 0; i < alliList.size(); i++) {
            Long attAlliId = alliList.get(i);
            PreGroup groupconf = preGroupMap.get(i + 1);
            List<List<Integer>> pre = groupconf.getPre();
            for (int j = 0; j < pre.size(); j++) {
                if (j + 1 < act.getGroupStageDays().size()) {
                    long startTime = act.getGroupStageDays().get(j + 1);
                    for (int index : pre.get(j)) {
                        Long defAlliId = alliList.get(index - 1);
                        ValleyWar war = new ValleyWar();
                        war.setStartTime(startTime);
                        war.setEndTime(startTime + actConf.getGroupHours());
                        war.setActId(actConf.getId());
                        war.setBattleServerId(fac.get());
                        war.setAttAllianceId(attAlliId);
                        war.setDefAllianceId(defAlliId);
                        war.setGroupId(group);
                        ValleyAlliInfo info = dbTool.get(ValleyAlliInfo.class, defAlliId);
                        war.setAlliGroup(actConf.getServerMap().get(info.getServerId()));
                        dbTool.save(war);
                        
                             
                    }
                }
            }
        }
    }
    
    private void updateValleyGradeGroup(long actId, int groupId, List<Long> allianceIdList) {
        JdbcDBTool dbTool = GameStorageManager.getInstance().getCrossKingdomWarDbTool();
        Map<Long, ValleyGrade> gradeMap = getValleyGradeMap(actId, allianceIdList);
        for (ValleyGrade grade : gradeMap.values()) {
            grade.setGroupId(groupId);
            dbTool.update(grade);
        }
    }
    
    private Map<Long, ValleyGrade> getValleyGradeMap(long actId, List<Long> allianceIdList) {
        JdbcDBTool dbTool = GameStorageManager.getInstance().getCrossKingdomWarDbTool();
        List<ValleyGrade> list = dbTool.findBy(ValleyGrade.class, "act_id", actId);
        Map<Long, ValleyGrade> valleyGradeMap = Maps.newConcurrentMap();
        for (ValleyGrade info : list) {
            if (allianceIdList.contains(info.getAllianceId())) {
                valleyGradeMap.put(info.getId(), info);
            }
        }
        return valleyGradeMap;
    }
    
    public void testGVGAddItem(RequestContext context, Request request, Response response) {
        UserInfo user = this.parseUserInfo(request.v3);
        if (user == null) {
            response.result = "没有找到用户信息";
            return;
        }
        int gid = Integer.valueOf(request.v2);
        GvgItemConf conf = ConfigManager.getInstance().getGvgItemConfMap().get(gid);
        if (conf == null) {
            response.result = "道具id错误";
            return;
        }
        int count = Integer.valueOf(request.v8);
        ValleyWarItem item = ValleyWarService.instance.findValleyWarItem(user.getId(), gid);
        if (item == null) {
            item = new ValleyWarItem();
            item.setGid(gid);
            item.setCount(count);
            item.setUserId(user.getId());
            ValleyWarService.instance.createLocalDBEntry(item);
        } else {
            item.setCount(item.getCount() + count);
            ValleyWarService.instance.updateLocalDBEntry(item);
        }
        CommonResponse.getUpdate(user.getId()).items = ViewService.instance.createViewItems(user);
        response.result = "操作成功";
    }
    
    public void testGVGResetDonate(RequestContext context, Request request, Response response) {
        UserInfo user = this.parseUserInfo(request.v3);
        if (user == null) {
            response.result = "没有找到用户信息";
            return;
        }
        ValleyAct act = ValleyWarDataManager.instance.getCurAct();
        if (act == null) {
            response.result = "当前没有活动";
            return;
        }
        ValleyWarActivityConf conf = ValleyWarActivityManager.instance.getActById(act.getActId());
        if (conf == null) {
            response.result = "当前没有活动";
            return;
        }
        
        Map<Integer, ValleyWarDonate> donateConf = conf.getValleyWarDonateConf();
        Map<Integer, ValleyWarDonateReward> donateRewardConf = conf.getValleyWarDonateRewardConf();
        
        ValleyWarDonateUser entry = ValleyWarService.instance.findDonateUser(user.getId(), act.getActId());
        if (entry == null) {
            response.result = "捐献数据未初始化，无需操作";
            return;
        }
        entry.setPoint(0);
        List<Integer> counts = Lists.newArrayList();
        for (int i = 0; i < donateConf.size(); i++) {
            counts.add(0);
        }
        entry.setCounts(counts);
        List<Integer> status = Lists.newArrayList();
        for (int i = 0; i < donateRewardConf.size(); i++) {
            status.add(0);
        }
        entry.setStatus(status);
        ValleyWarService.instance.updateLocalDBEntry(entry);
        response.result = "操作成功";
    }
    
    public void testGVGAddHonourBuilding(RequestContext context, Request request, Response response) {
        AllianceInfo alliance = findAlliance(request.v2);
        if (alliance == null) {
            response.result = "无法找到联盟!";
            return;
        }
        int gid = Integer.valueOf(request.v3);
        
        AllianceBuildingInfo building = AllianceBuildingService.instance.getAllianceBuilding(alliance.getId(), gid);
        if (building != null) {
            response.result = "联盟已拥有此建筑";
            return;
        }
        
        AllianceBuildingService.instance.createAllianceHonourBuilding(alliance.getId(), gid);
        response.result = "操作成功";
    }
    
    public void testGVGRemoveHonourBuilding(RequestContext context, Request request, Response response) {
        AllianceInfo alliance = findAlliance(request.v2);
        if (alliance == null) {
            response.result = "无法找到联盟!";
            return;
        }
        int gid = Integer.valueOf(request.v3);
        
        AllianceBuildingInfo building = AllianceBuildingService.instance.getAllianceBuilding(alliance.getId(), gid);
        if (building == null) {
            response.result = "联盟没有此建筑";
            return;
        }
        building.setExpiredTime(Time.nowInt());
        AllianceBuildingService.instance.update(building);
        ScheduleEventManager.instance.submit(new FinishAllianceHonourBuildingEvent(alliance.getId(), building.getId(), building.getExpiredTime()));
        response.result = "操作成功";
    }
    
    public void testGVGWarFormationUser(RequestContext context, Request request, Response response) {
        long warId = request.v4;
        List<ValleyWarNode> nodes = ValleyWarDbToolManager.instance.findValleyWarNodes(warId);
        
        if(nodes.size() == 0) {
        	response.result = "当前没有活动";
            return;
        }
        
        response.resultList = new ArrayList<>();
        
        for(ValleyWarNode node : nodes) {
        	if(node.getUserId() > 0) {
        		response.resultList.add("节点: "+node.getNodeId() + ", user:"+node.getUserId());
        	}
        }
    }
    
    public void testGVGResetUserTroop(RequestContext context, Request request, Response response) {
        long warId = request.v4;
        long userId = request.v5;
        ValleyWarUser warUser = ValleyWarDbToolManager.instance.findValleyWarUser(userId, warId);
        
        if(warUser == null ) {
        	response.result = "找不到玩家";
            return;
        }
        
        warUser.setNewSoliders(warUser.getOldSoliders());
        
        ValleyWarDbToolManager.instance.updateValleyWarUser(warUser);
        
        response.result = "重置成功";
        
    }
    
    public void testViewAllianceBattle(RequestContext context, Request request, Response response) {
        AllianceInfo alliance = this.findAlliance(request.v2);
        if (alliance == null) {
            response.result = "无法找到联盟";
        }
        response.resultList = new ArrayList<>();
        response.resultList.add(String.format("联盟名字:%s, 联盟ID:%d, 联盟简称:%s", alliance.getName(), alliance.getId(), alliance.getShortName()));
        AllianceBattle allianceBattle = AllianceBattleManager.getInstance().getAllianceBattle(alliance.getId());
        response.resultList
                .add("SelfAttackingTroops(本联盟进攻)(key:troopId, value:[nodeId, userId]):" + JsonUtils.toString(allianceBattle.getSelfAttackingTroops().getMap()));
        response.resultList
                .add("SelfDefendingTroops(本联盟防守)(key:troopId, value:[nodeId, userId]):" + JsonUtils.toString(allianceBattle.getSelfDefendingTroops().getMap()));
        response.resultList.add(
                "EnemyAttackingTroops(敌对联盟进攻)(key:troopId, value:[nodeId, userId]):" + JsonUtils.toString(allianceBattle.getEnemyAttackingTroops().getMap()));
        response.resultList.add(
                "EnemyDefendingTroops(敌对联盟防守)(key:troopId, value:[nodeId, userId]):" + JsonUtils.toString(allianceBattle.getEnemyDefendingTroops().getMap()));
    }

    public void testResetBotDetectStatus(RequestContext context, Request request, Response response) {
        response.resultList = new ArrayList<>();
        BotDetectService.instance.reset();
        BotDetectV2Service.instance.reset();
        BotDetectV3Service.instance.reset();
        response.resultList.add("已经重置地图扫描检查V1/V2/V3的状态");
        response.resultList.add("核心参数 scan_bot_time_interval(启动外挂检查的两次syncMapData间隔时间):" + SystemConfigService.instance.getScanBotTimeInterval());
        response.resultList.add("核心参数 scan_bot_count_threshold(确认是否是外挂的连续syncMapData阈值):" + SystemConfigService.instance.getScanBotCountThreshold());
        response.resultList.add("核心参数 scan_bot_v2_time_interval(第二版检查程序确认外挂的平均间隔):" + SystemConfigService.instance.getScanBotV2TimeInterval());
        response.resultList.add("核心参数 scan_bot_v2_count_threshold(第二版检查程序确认外挂的连续syncMapData阈值):" + SystemConfigService.instance.getScanBotV2CountThreshold());
        response.resultList.add("核心参数 scan_bot_v3_time_interval(第三版检查程序确认外挂的平均间隔):" + SystemConfigService.instance.getScanBotV3TimeInterval());
        response.resultList.add(
                "核心参数 scan_bot_v3_count_per_ip_threshold(第三版检查程序确认外挂IP的连续syncMapData数量阈值):" + SystemConfigService.instance.getScanBotV3CountPerIpThreshold());
        response.resultList.add(
                "核心参数 scan_bot_v3_count_per_user_threshold(第三版检查程序再已经确认外挂IP前提下，针对user封禁的连续syncMapData数量阈值):"
                        + SystemConfigService.instance.getScanBotV3CountPerUserThreshold());

    }

    public void testListBotDetectV2UserRecord(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v2);
        if (user == null) {
            response.result = "没有找到玩家[" + request.v2 + "]的信息";
            return;
        }
        response.resultList = new ArrayList<>();        
        UserSyncMapHistory record = BotDetectV2Service.instance.testGetUserRecord(user.getId(), ConstantConfig.server_id);
        if (record == null) {
            response.resultList.add("没有找到记录");
        } else {
            response.resultList.add(record.toString());
            for (SyncMapRecord r : record.getRecords()) {
                response.resultList.add("坐标 " + r.x + ", " + r.y + " 时间:" + new SimpleDateFormat("HH:mm:ss.SSS").format(new Date(r.t)));
            }
        }
    }

    public void testListBotDetectV3UserRecord(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v2);
        if (user == null) {
            response.result = "没有找到玩家[" + request.v2 + "]的信息";
            return;
        }
        response.resultList = new ArrayList<>();
        int count = 0;
        for (IpSyncMapHistory ipHistory: BotDetectV3Service.instance.debugGetIpScanRecordMap().values()) {
            UserSyncMapHistory userHistory = ipHistory.getUserScanRecordMap().get(user.getId());
            if (userHistory != null) {
                count++;
                response.resultList.add("找到IP " + ipHistory.getIp() + " 访问记录");
                response.resultList.add(userHistory.toString());
                for (SyncMapRecord r : userHistory.getRecords()) {
                    response.resultList.add("坐标 " + r.x + ", " + r.y + " 时间:" + new SimpleDateFormat("HH:mm:ss.SSS").format(new Date(r.t)));
                }
            }
        }
        response.resultList.add("总共找到 " + count + " 个IP下有记录!");
    }

    public void testListBotDetectV3IpRecord(RequestContext context, Request request, Response response) {
        String ip = request.v2;
        Map<String, IpSyncMapHistory> ipScanRecordMap = BotDetectV3Service.instance.debugGetIpScanRecordMap();
        IpSyncMapHistory ipSyncMapHistory = ipScanRecordMap.get(ip);
        if (ipSyncMapHistory == null) {
            response.result = "没有找到IP " + ip + " 有玩家查看地图的进度!";
            return;
        }
        response.resultList = new ArrayList<>();
        response.resultList.add(ipSyncMapHistory.toString());
        for (UserSyncMapHistory userHistory : ipSyncMapHistory.getUserScanRecordMap().values()) {
            response.resultList.add(userHistory.toString());
            for (SyncMapRecord r : userHistory.getRecords()) {
                response.resultList.add("坐标 " + r.x + ", " + r.y + " 时间:" + new SimpleDateFormat("HH:mm:ss.SSS").format(new Date(r.t)));
            }
            response.resultList.add("");
        }
    }

    public void testViewMapNodeTroop(RequestContext context, Request request, Response response) {
        long nodeId = MapNode.toId(request.v4.intValue(), request.v5.intValue());
        MapNode mapNode = MapNodeManager.getInstance().getMapNodeRead(nodeId);
        if (mapNode.isEmpty()) {
            response.result = "对应节点为空!";
            return;
        }
        response.resultList = new ArrayList<>();
        response.resultList.add(String.format("节点 id:%d, 坐标(%d,%d), 类型:%s ", mapNode.getId(), mapNode.x(), mapNode.y(), mapNode.getType().toString()));
        response.resultList.add("MarchingTroops(向节点行军)(key:troopId, value:userId)" + JsonUtils.toString(mapNode.getMarchingTroops()));
        response.resultList.add("DefendTroops(节点防御)(key:troopId, value:userId)" + JsonUtils.toString(mapNode.getDefendTroops()));
        response.resultList.add("WaitingAttackTroops(等待战斗)(key:troopId, value:userId)" + JsonUtils.toString(mapNode.getWaitingAttackTroops()));
        response.resultList.add("RallyingTroops(集结)(key:troopId, value:userId)" + JsonUtils.toString(mapNode.getRallyingTroops()));
    }
    
    public void testAddDecorate(RequestContext context, Request request, Response response) {
        UserInfo user = this.parseUserInfo(request.v3);
        if (user == null) {
            response.result = "没有找到用户信息";
            return;
        }
        int gid = Integer.valueOf(request.v2);
        if (gid == 0) {
            gid = (int) request.v4.longValue();
        }
        int level = ConfUtil.getDataLevel((int) request.v5.longValue());
        int count = (int) request.v6.longValue();
        
        DecorateLevelupConf lvConf = DecorateConfManager.getDecorateLevelupConf(gid, level);
        if (lvConf == null) {
            response.result = "等级错误";
            return;
        }
        RewardService.getInstance().giveReward(user, gid, count, level);
        response.result = "发奖励成功!";
    }
    
    public void testRecycleDecorate(RequestContext context, Request request, Response response) {
        UserInfo user = this.parseUserInfo(request.v3);
        if (user == null) {
            response.result = "没有找到用户信息";
            return;
        }
        List<DecorateBuilding> buildings = DecorateService.instance.getDecorateBuildings(user.getId());
        buildings.forEach(b -> {
            RewardService.getInstance().giveReward(user, b.getGid(), 1, b.getLevel());
            DecorateService.instance.delete(b);
        });
        UserStatisticService.instance.refreshDecorate(user.getId());
        CityService.instance.refreshUserEffects(user);
        RankingManager.instance.recordRanking(RankInfoType.UserDecorate, user.getId());
        CommonResponse.getUpdate(user.getId()).bDecoCanBuild = DecorateService.instance.checkBuilding(user.getId());
        CommonResponse.getUpdate(user.getId()).bDecoCanUpgrade = DecorateService.instance.checkUpgrade(user.getId());
        response.result = "操作成功";
    }

    public void testResetDecorateDock(RequestContext context, Request request, Response response) {
        UserInfo user = this.parseUserInfo(request.v3);
        if (user == null) {
            response.result = "没有找到用户信息";
            return;
        }
        List<DecorateDock> docks = DecorateService.instance.getDecorateDocks(user.getId());
        docks.forEach(d -> {
            DecorateService.instance.delete(d);
        });
        UserStatisticService.instance.refreshDecorate(user.getId());
        CityService.instance.refreshUserEffects(user);
        RankingManager.instance.recordRanking(RankInfoType.UserDecorate, user.getId());
        CommonResponse.getUpdate(user.getId()).bDecoCanBuild = DecorateService.instance.checkBuilding(user.getId());
        CommonResponse.getUpdate(user.getId()).bDecoCanUpgrade = DecorateService.instance.checkUpgrade(user.getId());
        response.result = "操作成功";
    }

    public void testGPOpenLottery(RequestContext context, Request request, Response response) {
        int count = Integer.valueOf(request.v2);
        if (count <= 0) {
            response.result = "填充数量错误";
            return;
        }
        GroupPurchasingActivityConf conf = GroupPurchasingActivityManager.instance.getCurrentActivityConf();
        if (conf == null) {
            response.result = "当前没有生效的活动配置";
        }
        GroupPurchasingAct act = GroupPurchasingDataManager.instance.getActById(conf.getBase().getId());
        if (act == null) {
            response.result = "当前没有活动！";
            return;
        }
        if (!act.isInFixPrice()) {
            response.result = "活动不在定价阶段";
            return;
        }
        RPCGroupPurchasingTestRefresh.Request refReq = new RPCGroupPurchasingTestRefresh.Request();
        refReq.actId = act.getActId();
        GroupPurchasingRouter.routeToMinSvr(0, refReq, null);
        List<GroupPurchasingLotteryResult> list = GroupPurchasingDbToolManager.instance.queryLotteryResults(act.getActId());
        Set<Long> openedUserIds = list.stream().map(l -> l.getUserId()).collect(Collectors.toSet());
        List<Long> userIds = WorldUserManager.getInstance().getAllLocalUsers();
        Collections.shuffle(userIds);
        int open = 0;
        while (count > 0) {
            if (userIds.size() == 0) {
                break;
            }
            long userId = userIds.remove(0);
            WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
            if (wu.getCityLevel() < conf.getJoinCityLevel()) {
                continue;
            }
            if (openedUserIds.contains(userId)) {
                continue;
            }
            UserInfo user = AccountService.instance.getUserInfo(userId);
            GroupPurchasingService.instance.updateAlliUserData(user);
            RPCGroupPurchasingOpenLottery.Request req = new RPCGroupPurchasingOpenLottery.Request();
            req.actId = act.getActId();
            req.debug = true;
            GroupPurchasingRouter.routeToMinSvr(user.getId(), req, null);
            open++;
            count--;
        }
        response.result = "填充抽奖数量完成，实际填充数量 " + open;
    }
    
    public void testGPRestPopup(RequestContext context, Request request, Response response) {
        GroupPurchasingActivityConf conf = GroupPurchasingActivityManager.instance.getCurrentActivityConf();
        if (conf == null) {
            response.result = "当前没有生效的活动配置";
        }
        GroupPurchasingAct act = GroupPurchasingDataManager.instance.getActById(conf.getBase().getId());
        if (act == null) {
            response.result = "当前没有活动！";
            return;
        }
        UserInfo user = this.parseUserInfo(request.v3);
        if (user == null) {
            response.result = "没有找到用户信息";
            return;
        }
        GroupPurchasingUserScore score = GroupPurchasingService.instance.findUserScore(act.getActId(), user.getId());
        if (score != null) {
            score.setPopup(false);
            GroupPurchasingService.instance.update(score);
            response.result = "操作成功";
        }
    }
    
    public void testGPReset(RequestContext context, Request request, Response response) {
        GroupPurchasingActivityConf conf = GroupPurchasingActivityManager.instance.getCurrentActivityConf();
        if (conf == null) {
            response.result = "当前没有生效的活动配置";
        }
        GroupPurchasingAct act = GroupPurchasingDataManager.instance.getActById(conf.getBase().getId());
        if (act == null) {
            response.result = "当前没有活动！";
            return;
        }
        JdbcDBTool dbTool = GameStorageManager.getInstance().getCrossKingdomWarDbTool();
        act.setStartTime(Time.startOfDay(Time.nowLong()));
        act.setPurchasingTime(act.getStartTime() + Time.Day);
        act.setEndTime(act.getPurchasingTime() + Time.Day);
        act.setLotterySettle(false);
        dbTool.update(act);
        
        List<GroupPurchasingActServer> servers = dbTool.findBy(GroupPurchasingActServer.class, "activity_id", act.getActId());
        for (GroupPurchasingActServer server : servers) {
            server.setPersonalRankReward(false);
            server.setAllianceRankReward(false);
            server.setServerRankReward(false);
            server.setPersonalNoti(false);
            server.setAllianceNoti(false);
            server.setServerNoti(false);
            server.setLotteryReward(false);
            dbTool.update(server);
        }
        long activityId = act.getActId();
        dbTool.executeUpdate("delete from " + GroupPurchasingAchieve.EntryTableName + " where act_id = ?", new Object[] { activityId });
        dbTool.executeUpdate("delete from " + GroupPurchasingCrossAllianceScore.EntryTableName + " where act_id = ?", new Object[] { activityId });
        dbTool.executeUpdate("delete from " + GroupPurchasingCrossServerScore.EntryTableName + " where act_id = ?", new Object[] { activityId });
        dbTool.executeUpdate("delete from " + GroupPurchasingCrossAllianceReward.EntryTableName + " where act_id = ?", new Object[] { activityId });
        dbTool.executeUpdate("delete from " + GroupPurchasingCrossServerReward.EntryTableName + " where act_id = ?", new Object[] { activityId });
        dbTool.executeUpdate("delete from " + GroupPurchasingCrossUserScore.EntryTableName + " where act_id = ?", new Object[] { activityId });
        dbTool.executeUpdate("delete from " + GroupPurchasingLottery.EntryTableName + " where act_id = ?", new Object[] { activityId });
        dbTool.executeUpdate("delete from " + GroupPurchasingLotteryResult.EntryTableName + " where act_id = ?", new Object[] { activityId });
        dbTool.executeUpdate("delete from " + GroupPurchasingScoreOperate.EntryTableName + " where act_id = ?", new Object[] { activityId });
        List<Integer> serverIds = conf.getGroupMap().get(conf.getServerGroupMap().get(ConstantConfig.server_id));
        for (int serverId : serverIds) {
            JdbcDBTool serverDbTool = GameStorageManager.getInstance().getDbToolByServerId(serverId);
            if (serverDbTool == null) {
                continue;
            }
            serverDbTool.executeUpdate("delete from " + GroupPurchasingUserScore.EntryTableName + " where act_id = ?", new Object[] { activityId });
            serverDbTool.executeUpdate("delete from " + GroupPurchasingAllianceScore.EntryTableName + " where act_id = ?", new Object[] { activityId });
        }
        
        response.result = "初始化活动成功";
    }
    
    public void testGPSetStage(RequestContext context, Request request, Response response) {
        GroupPurchasingActivityConf conf = GroupPurchasingActivityManager.instance.getCurrentActivityConf();
        if (conf == null) {
            response.result = "当前没有生效的活动配置";
        }
        GroupPurchasingAct act = GroupPurchasingDataManager.instance.getActById(conf.getBase().getId());
        if (act == null) {
            response.result = "当前没有活动！";
            return;
        }
        int stage = Integer.valueOf(request.v2);
        int time = Math.max(0, Integer.valueOf(request.v3));
        long startTime = Time.startOfDay(Time.nowLong()) - Time.Day * stage + time * Time.Minute;
        JdbcDBTool dbTool = GameStorageManager.getInstance().getCrossKingdomWarDbTool();
        act.setStartTime(startTime);
        act.setPurchasingTime(act.getStartTime() + Time.Day);
        act.setEndTime(act.getPurchasingTime() + Time.Day);
        dbTool.update(act);
        response.result = "设置活动阶段成功";
    }

    public RPCTestAny.Response testGiveReward(RequestContext context, RPCTestAny.Request request, RPCTestAny.Response response) throws Exception {
        UserInfo user = this.parseUserInfo(request.v3);
        if (user == null) {
            response.result = "没有找到用户信息";
            return response;
        } else {
            Integer gid = request.v4.intValue();
            int level = ConfUtil.getDataLevel(request.v5.intValue());
            RewardService.getInstance().giveReward(user, gid, request.v6.intValue(), level);
            response.result = "发奖励成功!";
        }
        return response;
    }

    public void testNewGVGAddScore(RequestContext context, Request request, Response response) {

        AllianceInfo alliance = findAlliance(request.v3);
        if (alliance == null) {
            response.result = "无法找到联盟!";
            return;
        }


        int num = Integer.valueOf(request.v2);
        String res = "";
        try {
            res = ThreeKingdomService.instance.testAddScore(alliance.getId(), num);
        } catch (Exception e) {
            LoggerService.error("调整联盟积分失败.",e);
        }
        response.result = res;
    }

    public void testNewGVGShowGroup(RequestContext context, Request request, Response response) {
        long activityId = request.v4;
        JdbcDBTool dbTool = GameStorageManager.getInstance().getCrossKingdomWarDbTool();
        ThreeKingdomAct act = dbTool.findUniqueBy(ThreeKingdomAct.class, "act_id", activityId);
        if (act == null) {
            response.result = "当前没有活动";
            return;
        }
        if (!act.isGroupStagePrepared() ) {
            response.result = "未匹配完成";
            return;
        }
        ThreeKingdomActivityConf actConf = ThreeKingdomActivityManager.instance.getActById(activityId);
        List<Map> results = dbTool.getList("select a.`id`, a.`name`, a.`short_name`, a.`server_id`, g.`group_id`, a.`power` from " + ThreeKingdomAlliInfo.EntryTableName
                + " a, " + ThreeKingdomGrade.EntryTableName + " g where a.id=g.alli_id and g.act_id=? and g.`alli_group`=?;", new Object[] { activityId, actConf.getServerMap().get(ConstantConfig.server_id) });
        Map<Integer, List<GVGAlliInfo>> infoMap = Maps.newHashMap();
        for (Map row : results) {
            GVGAlliInfo info = new GVGAlliInfo();
            info.id = ((Number) row.get("id")).longValue();
            info.name = row.get("name").toString();
            info.shortName = row.get("short_name").toString();
            info.serverId = ((Number) row.get("server_id")).intValue();
            info.groupId = ((Number) row.get("group_id")).intValue();
            info.power = ((Number) row.get("power")).longValue();
            List<GVGAlliInfo> lst = infoMap.get(info.groupId);
            if (lst == null) {
                lst = Lists.newArrayList();
                infoMap.put(info.groupId, lst);
            }
            lst.add(info);
        }
        List<ThreeKingdomWar> wars = dbTool.queryList("select * from " + ThreeKingdomWar.EntryTableName +
                        " where act_id=? and start_time>=? and end_time<=? and alli_group=?;", ThreeKingdomWar.class,
                new Object[] { activityId, act.getGroupStageDays().get(1), act.getFinalStageDays().get(0), actConf.getServerMap().get(ConstantConfig.server_id) });
        Map<Long, Long> scores = Maps.newHashMap();
        for (ThreeKingdomWar war : wars) {
            List<ThreeKingdomWarRealm> realms = dbTool.queryList("select * from "+ ThreeKingdomWarRealm.EntryTableName + " where war_id = ? ", ThreeKingdomWarRealm.class, new Object[]{war.getId() });
            realms.forEach(r->{
                long score = scores.getOrDefault(r.getAttAllianceId(), 0L);
                score += r.getAtkScore();
                scores.put(r.getAttAllianceId(), score);
            });

        }
        response.resultList = new ArrayList<>();
        response.resultList.add("*******************小组赛******************************");
        for (int i = 1; i <= 9; i++) {
            List<GVGAlliInfo> lst = infoMap.get(i);
            for (GVGAlliInfo info : lst) {
                info.score = scores.get(info.id);
            }

            lst.sort(new Comparator<GVGAlliInfo>() {

                @Override
                public int compare(GVGAlliInfo o1, GVGAlliInfo o2) {
                    if (o1.score == o2.score) {
                        return o2.id > o1.id ? -1 : 1;
                    }
                    return o1.score > o2.score ? -1 : 1;
                }

            });
            response.resultList.add(String.format("=========================小组%d=========================", i));
            for (int j = 0; j < lst.size(); j++) {
                GVGAlliInfo info = lst.get(j);
                response.resultList.add(String.format("%d: #%d(%s)%s(id:%d)\t战力:%d\t积分:%d", j + 1, info.serverId, info.shortName, info.name, info.id, info.power, info.score));
            }
        }
    }

    public void testNewGVGGotoNextStage(RequestContext context, Request request, Response response) {
        long activityId = request.v4;
        JdbcDBTool dbTool = GameStorageManager.getInstance().getCrossKingdomWarDbTool();
        ThreeKingdomAct act = dbTool.findUniqueBy(ThreeKingdomAct.class, "act_id", activityId);
        if (act == null) {
            response.result = "当前没有活动";
            return;
        }

        if (!act.isSettle()) {
            response.result = "请等待上一个阶段结算完毕再操作！";
            return;
        }

        ThreeKingdomActivityConf actConf = ThreeKingdomActivityManager.instance.getActById(activityId);
        List<ThreeKingdomWar> wars = dbTool.queryList("select * from " + ThreeKingdomWar.EntryTableName +
                " where act_id=?;", ThreeKingdomWar.class, new Object[]{activityId});

        if(request.v2.equals("day")) {

            act.setPreviewTime(act.getPreviewTime() - actConf.getGroupHours());
            act.setStartTime(act.getStartTime() - actConf.getGroupHours());
            List<Long> groupStageDays = Lists.newArrayList();
            long time = act.getStartTime();
            for (int i = 0; i <= actConf.getGroupStageTurns(); i++) {
                groupStageDays.add(time);
                time += actConf.getGroupHours();
            }
            act.setGroupStageDays(groupStageDays);
            List<Long> finalStageDays = Lists.newArrayList();
            for (int i = 0; i < 6; i++) {
                finalStageDays.add(time);
                time += actConf.getFinalsHours();
            }
            act.setFinalStageDays(finalStageDays);
            act.setEndTime(time);
            act.setEndviewTime(act.getEndTime() + actConf.getResultHours());
            dbTool.update(act);
            if (wars != null && wars.size() > 0) {
                for (ThreeKingdomWar war : wars) {
                    war.setStartTime(war.getStartTime() - Time.Day);
                    war.setEndTime(war.getEndTime() - Time.Day);
                    dbTool.update(war);
                }
            }

        }else{
            ThreeKingdomStatus status = act.getActStatus();
            long time = Time.startOfDay(Time.nowLong());
            switch (status) {
                case PREVIEW:
                    time = time - actConf.getShowHours();
                    break;
                case GROUP1:
                case GROUP2:
                case GROUP3:
                case GROUP4:
                case GROUP5:
                    time = time - actConf.getShowHours() - actConf.getGroupHours() * 5;
                    if (wars != null && wars.size() > 0) {
                        for (ThreeKingdomWar war : wars) {
                            war.setStartTime(war.getStartTime() - actConf.getGroupHours() * (ThreeKingdomStatus.FINAL1PREPARE.id() - status.id()));
                            war.setEndTime(war.getStartTime() + actConf.getGroupHours());
                            dbTool.update(war);
                        }
                    }
                    break;
                case FINAL1PREPARE:
                case FINAL1FIGHT:
                case FINAL2PREPARE:
                case FINAL2FIGHT:
                case FINAL3PREPARE:
                case FINAL3FIGHT:
                    time = time - actConf.getShowHours() - actConf.getGroupHours() * 5 - actConf.getFinalsHours() * (status.id() - ThreeKingdomStatus.FINAL1PREPARE.id() + 1);
                    if (wars != null && wars.size() > 0) {
                        for (ThreeKingdomWar war : wars) {
                            war.setStartTime(war.getStartTime() - actConf.getFinalsHours());
                            war.setEndTime(war.getStartTime() + actConf.getFinalsHours());
                            dbTool.update(war);
                        }
                    }
                    break;
                case RESULT:
                    time = time - actConf.getShowHours() - actConf.getGroupHours() * 5 - actConf.getFinalsHours() * 6 - actConf.getResultHours();
                    if (wars != null && wars.size() > 0) {
                        for (ThreeKingdomWar war : wars) {
                            war.setStartTime(war.getStartTime() - actConf.getResultHours());
                            war.setEndTime(war.getStartTime() + actConf.getFinalsHours());
                            dbTool.update(war);
                        }
                    }
                    break;
                case FINISH:
                default:
                    if (wars != null && wars.size() > 0) {
                        for (ThreeKingdomWar war : wars) {
                            war.setStartTime(war.getStartTime() - actConf.getResultHours());
                            war.setEndTime(war.getStartTime() + actConf.getFinalsHours());
                            dbTool.update(war);
                        }
                    }
                    time = time - actConf.getShowHours() - actConf.getGroupHours() * 5 - actConf.getFinalsHours() * 6 - actConf.getResultHours() * 2;
                    break;
            }
            act.setPreviewTime(time);
            time += actConf.getShowHours();
            act.setStartTime(time);
            List<Long> groupStageDays = Lists.newArrayList();
            for (int i = 0; i <= actConf.getGroupStageTurns(); i++) {
                groupStageDays.add(time);
                time += actConf.getGroupHours();
            }
            act.setGroupStageDays(groupStageDays);
            List<Long> finalStageDays = Lists.newArrayList();
            for (int i = 0; i < 6; i++) {
                finalStageDays.add(time);
                time += actConf.getFinalsHours();
            }
            act.setFinalStageDays(finalStageDays);
            act.setEndTime(time);
            time += actConf.getResultHours();
            act.setEndviewTime(time);
            dbTool.update(act);
        }


        testShowNewGVGActivity(context, request, response);
    }
        public void testShowNewGVGActivity (RequestContext context, Request request, Response response){
            long activityId = request.v4;
            JdbcDBTool dbTool = GameStorageManager.getInstance().getCrossKingdomWarDbTool();
            ThreeKingdomAct act = dbTool.findUniqueBy(ThreeKingdomAct.class, "act_id", activityId);
            if (act == null) {
                response.result = "当前没有活动";
                return;
            }
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            response.resultList = new ArrayList<>();
            response.resultList.add(String.format("当前GVG活动id = %d", act.getActId()));
            response.resultList.add(String.format("活动预览时间%s", sdf.format(new Date(act.getPreviewTime()))));
            response.resultList.add(String.format("活动开始时间%s", sdf.format(new Date(act.getStartTime()))));
            response.resultList.add(String.format("活动结束时间%s", sdf.format(new Date(act.getEndTime()))));
            response.resultList.add(String.format("活动结束展示时间%s", sdf.format(new Date(act.getEndviewTime()))));
            response.resultList.add("*****************************************************");
            for (int i = 0; i < act.getGroupStageDays().size(); i++) {
                response.resultList.add(String.format("小组赛第%d天开始时间  %s", i + 1, sdf.format(new Date(act.getGroupStageDays().get(i)))));
            }
            response.resultList.add("*****************************************************");
            for (int i = 0; i < act.getFinalStageDays().size(); i++) {
                response.resultList.add(String.format("积分赛第%d天开始时间  %s", i + 1, sdf.format(new Date(act.getFinalStageDays().get(i)))));
            }
            response.resultList.add("*****************************************************");
            ThreeKingdomStatus status = act.getActStatus();
            String str = "未知";
            switch (status) {
                case PREVIEW:
                    str = "预览";
                    break;
                case GROUP1:
                    str = "小组第一天";
                    break;
                case GROUP2:
                    str = "小组赛第二天";
                    break;
                case GROUP3:
                    str = "小组赛第三天";
                    break;
                case GROUP4:
                    str = "小组赛第四天";
                    break;
                case GROUP5:
                    str = "小组赛第五天";
                    break;
                case FINAL1PREPARE:
                    str = "积分赛第一天准备";
                    break;
                case FINAL1FIGHT:
                    str = "积分赛第一天战斗";
                    break;
                case FINAL2PREPARE:
                    str = "积分赛第二天准备";
                    break;
                case FINAL2FIGHT:
                    str = "积分赛第二天战斗";
                    break;
                case FINAL3PREPARE:
                    str = "积分赛第3天准备";
                    break;
                case FINAL3FIGHT:
                    str = "积分赛第3天战斗";
                    break;
                case RESULT:
                    str = "结果展示";
                    break;
                case FINISH:
                    str = "结束";
                    break;
                default:
                    break;
            }
            response.resultList.add(String.format("当前处于[%s]阶段", str));
            ThreeKingdomDataManager.instance.loadInitData();
        }

        public void testResetNewGVGActivity (RequestContext context, Request request, Response response){
            long activityId = request.v4;
            JdbcDBTool dbTool = GameStorageManager.getInstance().getCrossKingdomWarDbTool();
            ThreeKingdomAct act = dbTool.findUniqueBy(ThreeKingdomAct.class, "act_id", activityId);
            if (act == null) {
                response.result = "当前没有活动";
                return;
            }
            ThreeKingdomActivityConf actConf = ThreeKingdomActivityManager.instance.getActById(activityId);
            act.setPreviewTime(Time.startOfDay(Time.nowLong()));
            act.setStartTime(act.getPreviewTime() + actConf.getShowHours());
            act.setResultPrepared(false);
            List<Long> groupStageDays = Lists.newArrayList();
            long time = act.getStartTime();
            for (int i = 0; i <= actConf.getGroupStageTurns(); i++) {
                groupStageDays.add(time);
                time += actConf.getGroupHours();
            }
            act.setGroupStageDays(groupStageDays);
            List<Long> finalStageDays = Lists.newArrayList();
            for (int i = 0; i < 6; i++) {
                finalStageDays.add(time);
                time += actConf.getFinalsHours();
            }
            act.setGenGradeTime(0);
            act.setFinalStageDays(finalStageDays);
            act.setEndTime(time);
            act.setEndviewTime(act.getEndTime() + actConf.getResultHours());
            act.setGroupStagePrepared(false);
            act.setFinal1Prepared(false);
            act.setFinal1DefPrepared(false);
            act.setFinal2Prepared(false);
            act.setFinal2DefPrepared(false);
            act.setFinal3Prepared(false);
            act.setFinal3DefPrepared(false);

            act.setGroup1DefPrepared(false);
            act.setGroup2DefPrepared(false);
            act.setGroup3DefPrepared(false);
            act.setGroup4DefPrepared(false);

            act.setSendOtherRwsPrepared(false);

            dbTool.update(act);
            List<ThreeKingdomActServer> servers = dbTool.findBy(ThreeKingdomActServer.class, "act_id", activityId);
            for (ThreeKingdomActServer server : servers) {
                server.setInitTime(0);
                server.setPreviewMailTime(0);
                server.setPreviewStartMailTime(0);
                server.setGroupResultMailTime(0);
                server.setSettleMailTime(0);
                server.setSendOtherRwdTime(0);
                dbTool.update(server);
            }
            dbTool.executeUpdate("delete from " + ThreeKingdomGrade.EntryTableName + " where act_id = ?", new Object[]{activityId});
            dbTool.executeUpdate("delete from " + ThreeKingdomWar.EntryTableName + " where act_id = ?", new Object[]{activityId});
            dbTool.executeUpdate("delete from " + ThreeKingdomWarRealm.EntryTableName + " where act_id = ?", new Object[]{activityId});
            dbTool.executeUpdate("delete from " + ThreeKingdomInspire.EntryTableName + " where act_id = ?", new Object[]{activityId});
            dbTool.executeUpdate("delete from " + ThreeKingdomDefendFormation.EntryTableName + " where act_id = ?", new Object[]{activityId});
            dbTool.executeUpdate("delete from " + ThreeKingdomFormationLog.EntryTableName + " where act_id = ?", new Object[]{activityId});
            dbTool.executeUpdate("delete from " + ThreeKingdomUserActScore.EntryTableName + " where act_id = ?", new Object[]{activityId});
            dbTool.executeUpdate("delete from " + ThreeKingdomPrepareNode.EntryTableName + " where act_id = ?", new Object[]{activityId});
            dbTool.executeUpdate("delete from " + ThreeKingdomBreakLog.EntryTableName + " where act_id = ?", new Object[]{activityId});
            dbTool.executeUpdate("delete from " + ThreeKingdomRetreatItem.EntryTableName + " where act_id = ?", new Object[]{activityId});
            dbTool.executeUpdate("delete from " + ThreeKingdomFinalRankData.EntryTableName+" where act_id =?", new Object[] { activityId });


            List<Integer> serverIds = actConf.getServerGroupMap().get(actConf.getServerMap().get(ConstantConfig.server_id));
            for (int serverId : serverIds) {
                JdbcDBTool serverDbTool = GameStorageManager.getInstance().getDbToolByServerId(serverId);
                if (serverDbTool == null) {
                    continue;
                }
                serverDbTool.executeUpdate("delete from " + TkHuntTreasureUser.EntryTableName + " where act_id = ?", new Object[]{activityId});
                serverDbTool.executeUpdate("delete from " + ThreeKingdomInspireUser.EntryTableName + " where act_id = ?", new Object[]{activityId});

                List<MailThreeKingdom> mails = serverDbTool.getList("select * from "+MailThreeKingdom.EntryTableName, new Object[]{}, MailThreeKingdom.class );
                List<Long> mailIds = mails.stream().map(MailThreeKingdom::getId).collect(Collectors.toList());
                if(mailIds.size()>0) {
                    serverDbTool.executeUpdate("delete from " + MailCo.EntryTableName + " where id in (" + StringUtils.join(mailIds, ",") + ")", new Object[]{});
                    serverDbTool.executeUpdate("delete from " + MailThreeKingdom.EntryTableName + "", new Object[]{});
                }
                serverDbTool.executeUpdate("delete from " + TkWarUserScore.EntryTableName+" where act_id = ?", new Object[] { activityId});

                serverDbTool.executeUpdate("delete from " + OperateTkWarLog.EntryTableName + " where activity_id =?", new Object[]{activityId});
            }

            response.result = "新海盗争霸初始化活动成功";
            testShowNewGVGActivity(context, request, response);
        }


        private ThreeKingdomAlliInfo findTkAlliInfo (List < ThreeKingdomAlliInfo > list, String keyword){
            ThreeKingdomAlliInfo ret = null;
            for (ThreeKingdomAlliInfo info : list) {
                if (info.getShortName().equals(keyword)) {
                    ret = info;
                    break;
                }
            }
            return ret;
        }

        public void testAddAlliHonourBuilding(RequestContext context, Request request, Response response){
            AllianceInfo alliance = findAlliance(request.v2);
            if (alliance == null) {
                response.result = "无法找到联盟!";
                return;
            }
            int gid = Integer.valueOf(request.v3);

            AllianceBuildingInfo building = AllianceBuildingService.instance.getAllianceBuilding(alliance.getId(), gid);
            if (building != null) {
                response.result = "联盟已拥有此建筑";
                return;
            }

            AllianceBuildingService.instance.createAllianceHonourBuilding(alliance.getId(), gid);
            response.result = "操作成功";
        }

        public void testRemoveAlliHonourBuilding(RequestContext context, Request request, Response response){
            AllianceInfo alliance = findAlliance(request.v2);
            if (alliance == null) {
                response.result = "无法找到联盟!";
                return;
            }
            int gid = Integer.valueOf(request.v3);

            AllianceBuildingInfo building = AllianceBuildingService.instance.getAllianceBuilding(alliance.getId(), gid);
            if (building == null) {
                response.result = "联盟没有此建筑";
                return;
            }
            building.setExpiredTime(Time.nowInt());
            AllianceBuildingService.instance.update(building);
            ScheduleEventManager.instance.submit(new FinishAllianceHonourBuildingEvent(alliance.getId(), building.getId(), building.getExpiredTime()));
            response.result = "操作成功";
        }

        public void testNewGVGWarFormationUser (RequestContext context, Request request, Response response){
            long warId = request.v4;
            List<ThreeKingdomWarRealm> realmList = ThreeKingdomDbToolManager.instance.findWarRealm(warId);
            if (realmList.size() <= 0) {
                response.result = "当前没有此warId";
                return;
            }

            response.resultList = new ArrayList<>();
            for (ThreeKingdomWarRealm r : realmList) {
                List<ThreeKingdomWarNode> nodes = ThreeKingdomDbToolManager.instance.findWarNodes(warId);

                if (nodes.size() == 0) {
                    response.resultList.add("warId:"+warId +"的联盟id:"+r.getAttAllianceId() +"当前没有派兵的节点");
                }


                for (ThreeKingdomWarNode node : nodes) {
                    //if (node.getWinUserId() > 0) {
                        response.resultList.add("节点: " + node.getNodeId() + ", winUser:" + node.getWinUserId() + ", defUserId:" + node.getDefUserId());
                    //}
                }
            }

        }

        public void testNewGVGResetUserTroop (RequestContext context, Request request, Response response){
            long warId = request.v4;
            String userName = request.v3;
            UserInfo user = this.parseUserInfo(userName);
            if (user == null) {
                response.result = "没有找到用户信息";
                return;
            } else {
                ThreeKingdomWarUser warUser = ThreeKingdomDbToolManager.instance.findThreeKingdomWarUser(user.getId(), warId);

                if (warUser == null) {
                    response.result = "找不到玩家";
                    return;
                }

                warUser.setNewSoliders(warUser.getOldSoliders());

                ThreeKingdomDbToolManager.instance.updateTkWarUser(warUser);

                response.result = "重置成功";
            }

        }

        public void testGVGResetUserHuntTreasure (RequestContext context, Request request, Response response){
            long actId = request.v4;

            UserInfo user = this.parseUserInfo(request.v3);
            if (user == null) {
                response.result = "没有找到用户信息";
                return;
            } else {

                TkHuntTreasureUser treasureUser = ThreeKingdomService.instance.findHuntTreasureUser(user.getId(), actId);

                if (user == null) {
                    response.result = "找不到玩家";
                    return;
                }

                ThreeKingdomService.instance.testDeleteHuntTreasureUser(treasureUser);
                ThreeKingdomService.instance.testDeleteHuntTreasurePaymentRecord(user);
                ThreeKingdomService.instance.testDeleteHuntTreasureKeys(user);



                response.result = "重置成功";
            }

        }

        public void testGVGExchangeFinalScore (RequestContext context, Request request, Response response){
            String alliId1S = request.v8;
            String alliId2S = request.v9;
            long activityId = request.v4;
            JdbcDBTool dbTool = GameStorageManager.getInstance().getCrossKingdomWarDbTool();
            ThreeKingdomAct act = dbTool.findUniqueBy(ThreeKingdomAct.class, "act_id", activityId);
            if (act == null) {
                response.result = "当前没有活动  threeKingdom error";
                return;
            }


            List<ThreeKingdomActServer> actSvrList = ThreeKingdomDbToolManager.instance.getReadDbTool().queryList("select * from " + ThreeKingdomActServer.EntryTableName + " where act_id = " + activityId
                    + " and server_id=" + ConstantConfig.server_id, ThreeKingdomActServer.class, new Object[]{});
            if (actSvrList.size() == 0) {
                response.result = "当前没有活动 threeKingdom_server error";
                return;
            }
            ThreeKingdomActServer actSvr = actSvrList.get(0);
            if (actSvr.getInitTime() == 0) {
                response.result = "请稍等一分钟再重试，初始化联盟信息。";
                return;
            }

            ThreeKingdomActivityConf actConf = ThreeKingdomActivityManager.instance.getActById(activityId);
            int serverGroup = actConf.getServerMap().get(ConstantConfig.server_id);
            LoggerService.debug("testGVGExchangeFinalScore servergroup {}", serverGroup);
            List<Integer> servers = actConf.getServerGroupMap().get(serverGroup);
            LoggerService.debug("testGVGExchangeFinalScore servers {}", StringUtils.join(servers, ","));
            List<ThreeKingdomAlliInfo> alliInfos = ThreeKingdomDbToolManager.instance.getReadDbTool().queryList("select * from " + ThreeKingdomAlliInfo.EntryTableName +
                    " where server_id in (" + StringUtils.join(servers, ",") + ")", ThreeKingdomAlliInfo.class, new Object[]{});
            LoggerService.debug("testGVGExchangeFinalScore alliInfos {}", alliInfos.size());


            ThreeKingdomAlliInfo alliance1 = findTkAlliInfo(alliInfos, alliId1S);
            if (alliance1 == null) {
                response.result = "未找到联盟";
                return;
            }

            ThreeKingdomAlliInfo alliance2 = findTkAlliInfo(alliInfos, alliId2S);
            if (alliance1 == null) {
                response.result = "未找到联盟";
                return;
            }

            ThreeKingdomGrade gradeA = ThreeKingdomDbToolManager.instance.testFindThreeKingdomGradeByActIdAndAlliId(activityId, alliance1.getId());
            ThreeKingdomGrade gradeB = ThreeKingdomDbToolManager.instance.testFindThreeKingdomGradeByActIdAndAlliId(activityId, alliance2.getId());

            if (gradeA == null || gradeB == null) {
                response.result = "没有数据,请确认后提交";
                return;
            }

            int finalScoreA = gradeA.getFinalScore();
            int finalScoreB = gradeB.getFinalScore();

            gradeA.setFinalScore(finalScoreB);
            gradeB.setFinalScore(finalScoreA);

            ThreeKingdomDbToolManager.instance.updateGrade(gradeA);
            ThreeKingdomDbToolManager.instance.updateGrade(gradeB);

            response.result = "重置成功";

        }

        public void testGVGRevertDef (RequestContext context, Request request, Response response){
            long actId = request.v4;

            JdbcDBTool dbTool = GameStorageManager.getInstance().getCrossKingdomWarDbTool();
            ThreeKingdomAct act = dbTool.findUniqueBy(ThreeKingdomAct.class, "act_id", actId);
            if (act == null) {
                response.result = "当前没有活动  threeKingdom error";
                return;
            }
            UserInfo user = this.parseUserInfo(request.v3);
            int itemId = Integer.valueOf(request.v8);
            if (user == null) {
                response.result = "没有找到用户信息";
                return;
            } else {
                List<ThreeKingdomWarNode> warNodes = ThreeKingdomDbToolManager.instance.findWarNodesByDefUserId(user.getId());
                warNodes = warNodes.stream().filter(n -> {
                    List<ThreeKingdomWar> wars = ThreeKingdomDbToolManager.instance.findThreeKingdomWar(n.getWarId());
                    return wars.size() > 0 && wars.get(0).getActId() == actId;
                }).collect(Collectors.toList());
                //所有节点设置为没有胜利者,部队还原为老的部队
                warNodes.forEach(n -> {
                    n.setWinAlliId(0);
                    n.setWinUserId(0);

                    n.setNewSoliders(n.getOldSoliders());
                    n.setKillSoliders(new HashMap<>());
                    n.setItemId(itemId);

                    ThreeKingdomDbToolManager.instance.updateWarNode(n);
                });
            }

            response.result = "重置成功";

        }


        public void testGVGSendAll (RequestContext context, Request request, Response response){
            long activityId = request.v4;
            long soldierNum = 10000;
            if(request.v5!=null) {
                soldierNum = request.v5;
            }
            JdbcDBTool dbTool = GameStorageManager.getInstance().getCrossKingdomWarDbTool();
            ThreeKingdomAct act = dbTool.findUniqueBy(ThreeKingdomAct.class, "act_id", activityId);
            if (act == null) {
                response.result = "当前没有活动  threeKingdom error";
                return;
            }

            List<ThreeKingdomActServer> actSvrList = ThreeKingdomDbToolManager.instance.getReadDbTool().queryList("select * from " + ThreeKingdomActServer.EntryTableName + " where act_id = " + activityId
                    + " and server_id=" + ConstantConfig.server_id, ThreeKingdomActServer.class, new Object[]{});
            if (actSvrList.size() == 0) {
                response.result = "当前没有活动 threeKingdom_server error";
                return;
            }
            ThreeKingdomActServer actSvr = actSvrList.get(0);
            if (actSvr.getInitTime() == 0) {
                response.result = "请稍等一分钟再重试，初始化联盟信息。";
                return;
            }

            ThreeKingdomActivityConf actConf = ThreeKingdomActivityManager.instance.getActById(activityId);
            int serverGroup = actConf.getServerMap().get(ConstantConfig.server_id);
            LoggerService.debug("testGVGSendAll servergroup {}", serverGroup);
            List<Integer> servers = actConf.getServerGroupMap().get(serverGroup);
            LoggerService.debug("testGVGSendAll servers {}", StringUtils.join(servers, ","));
            List<ThreeKingdomAlliInfo> alliInfos = ThreeKingdomDbToolManager.instance.getReadDbTool().queryList("select * from " + ThreeKingdomAlliInfo.EntryTableName +
                    " where server_id in (" + StringUtils.join(servers, ",") + ")", ThreeKingdomAlliInfo.class, new Object[]{});
            LoggerService.debug("testGVGSendAll alliInfos {}", alliInfos.size());


            ThreeKingdomAlliInfo alliance1 = findTkAlliInfo(alliInfos, request.v3);
            if (alliance1 == null) {
                response.result = "未找到联盟";
                return;
            }


            List<AllianceMember> memberList = AllianceService.instance.getAllianceMembers(alliance1.getId());
            if (memberList.size() <= 0) {
                response.result = "联盟成员为空";
                return;
            }

            final int num = (int)soldierNum;
            memberList.forEach(m -> {
                LoggerService.debug("New gvg send all soldier begin:{}", LocalDateTime.now());
                RPCTKSetDefFormation.Request refReq = new RPCTKSetDefFormation.Request();
                Army userArmy = ArmyService.instance.getUserArmy(m.getUserId());
                Map<Integer, Integer> choosedArmyMap = Maps.newHashMap();
                userArmy.getSoldierMap().forEach((k, v) -> choosedArmyMap.put(k, num));
                refReq.soldiers = GameUtility.convertMapToIntList(choosedArmyMap);
                refReq.actId = act.getActId();

                refReq.viewAlli = LegendWarService.instance.createLegendAlliInfo(m.getAllianceId());
                refReq.viewUser = LegendWarService.instance.createLegendUserInfo(m.getUserId());
                refReq.actId = act.getActId();
                refReq.techs = BattleService.instance.getCrossMineBattleEffects(m.getUserId());
                refReq.alliId = m.getAllianceId();
                UserInfo user = AccountService.instance.getUserInfo(m.getUserId());
                refReq.buffList = CityService.instance.getBuffList(user);
                refReq.titanBattleInfo = TitanService.instance.getTitanBattleInfo(user.getId());
                refReq.titanSkinInfo = TitanService.instance.getTitanSkinBattleInfo(user.getId());
                refReq.fighterAdvanceLevel = -1;
                refReq.fighterSkinGid = -1;


                ThreeKingdomRouter.routeToMinSvr(m.getUserId(), refReq, null);
                LoggerService.debug("New gvg send all soldier one end , {}", LocalDateTime.now());

            });

            response.result = "出兵成功";

        }

    public void testOldGVGSendAll (RequestContext context, Request request, Response response){
        long activityId = request.v4;
        long soldierNum = 10000;
        if(request.v5!=null) {
            soldierNum = request.v5;
        }
        JdbcDBTool dbTool = GameStorageManager.getInstance().getCrossKingdomWarDbTool();
        ValleyAct act = dbTool.findUniqueBy(ValleyAct.class, "act_id", activityId);
        if (act == null) {
            response.result = "当前没有活动  threeKingdom error";
            return;
        }

        List<ValleyActServer> actSvrList = ValleyWarDbToolManager.instance.getReadDbTool().queryList("select * from " + ValleyActServer.EntryTableName + " where act_id = " + activityId
                + " and server_id=" + ConstantConfig.server_id, ValleyActServer.class, new Object[]{});
        if (actSvrList.size() == 0) {
            response.result = "当前没有活动 valley_server error";
            return;
        }
        ValleyActServer actSvr = actSvrList.get(0);
        if (actSvr.getInitTime() == 0) {
            response.result = "请稍等一分钟再重试，初始化联盟信息。";
            return;
        }

        ValleyWarActivityConf actConf = ValleyWarActivityManager.instance.getActById(activityId);
        int serverGroup = actConf.getServerMap().get(ConstantConfig.server_id);
        LoggerService.debug("testGVGSendAll servergroup {}", serverGroup);
        List<Integer> servers = actConf.getServerGroupMap().get(serverGroup);
        LoggerService.debug("testGVGSendAll servers {}", StringUtils.join(servers, ","));
        List<ValleyAlliInfo> alliInfos = ValleyWarDbToolManager.instance.getReadDbTool().queryList("select * from " + ValleyAlliInfo.EntryTableName +
                " where server_id in (" + StringUtils.join(servers, ",") + ")", ValleyAlliInfo.class, new Object[]{});
        LoggerService.debug("testGVGSendAll alliInfos {}", alliInfos.size());


        ValleyAlliInfo alliance1 = findValleyAlliInfo(alliInfos, request.v3);
        if (alliance1 == null) {
            response.result = "未找到联盟";
            return;
        }


        List<AllianceMember> memberList = AllianceService.instance.getAllianceMembers(alliance1.getId());
        if (memberList.size() <= 0) {
            response.result = "联盟成员为空";
            return;
        }

        final int num = (int)soldierNum;
        for(AllianceMember m : memberList){
            LoggerService.debug("Old gvg send all soldier begin:{}", LocalDateTime.now());
            RPCValleyWarSetFormation.Request refReq = new RPCValleyWarSetFormation.Request();
            Army userArmy = ArmyService.instance.getUserArmy(m.getUserId());
            Map<Integer, Integer> choosedArmyMap = Maps.newHashMap();
            userArmy.getSoldierMap().forEach((k, v) -> choosedArmyMap.put(k, num));
            refReq.soldiers = GameUtility.convertMapToIntList(choosedArmyMap);
            refReq.actId = act.getActId();
            refReq.nodeId = -1;

            refReq.viewAlli = LegendWarService.instance.createLegendAlliInfo(m.getAllianceId());
            refReq.viewUser = LegendWarService.instance.createLegendUserInfo(m.getUserId());
            refReq.actId = act.getActId();
            refReq.techs = BattleService.instance.getCrossMineBattleEffects(m.getUserId());
            refReq.alliId = m.getAllianceId();
            UserInfo user = AccountService.instance.getUserInfo(m.getUserId());
            refReq.buffList = CityService.instance.getBuffList(user);
            refReq.titanBattleInfo = TitanService.instance.getTitanBattleInfo(user.getId());
            refReq.titanSkinInfo = TitanService.instance.getTitanSkinBattleInfo(user.getId());
            refReq.fighterPower = 0;
            refReq.fighterBattleInfo = FighterService.instance.getFighterSkillEffect(user.getId(), null, FighterSkillType.active);
            refReq.fighterAdvanceLevel = -1;
            refReq.fighterSkinGid = -1;

            ValleyWarRouter.routeToMinSvr(m.getUserId(), refReq, null);
            LoggerService.debug("Old gvg send all soldier one end , {}", LocalDateTime.now());


        }

        response.result = "老gvg出兵成功";

    }

        public void testNewGVGForceFinalMatch(RequestContext context, Request request, Response response){
            long activityId = request.v4;
            JdbcDBTool dbTool = GameStorageManager.getInstance().getCrossKingdomWarDbTool();
            ThreeKingdomAct act = dbTool.findUniqueBy(ThreeKingdomAct.class, "act_id", activityId);
            if (act == null) {
                response.result = "当前没有活动  threeKingdom error";
                return;
            }

            List<ThreeKingdomActServer> actSvrList = ThreeKingdomDbToolManager.instance.getReadDbTool().queryList("select * from " + ThreeKingdomActServer.EntryTableName + " where act_id = " + activityId
                    + " and server_id=" + ConstantConfig.server_id, ThreeKingdomActServer.class, new Object[]{});
            if (actSvrList.size() == 0) {
                response.result = "当前没有活动 threeKingdom_server error";
                return;
            }
            ThreeKingdomActServer actSvr = actSvrList.get(0);
            if (actSvr.getInitTime() == 0) {
                response.result = "请稍等一分钟再重试，初始化联盟信息。";
                return;
            }

            ThreeKingdomActivityConf actConf = ThreeKingdomActivityManager.instance.getActById(activityId);
            int serverGroup = actConf.getServerMap().get(ConstantConfig.server_id);
            List<Integer> servers = actConf.getServerGroupMap().get(serverGroup);
            List<ThreeKingdomAlliInfo> alliInfos = ThreeKingdomDbToolManager.instance.getReadDbTool().queryList("select * from " + ThreeKingdomAlliInfo.EntryTableName +
                    " where server_id in (" + StringUtils.join(servers, ",") + ")", ThreeKingdomAlliInfo.class, new Object[]{});
            ThreeKingdomAlliInfo alliance1 = findTkAlliInfo(alliInfos, request.v2);
            if (alliance1 == null) {
                response.result = "未找到联盟A";
                return;
            }
            ThreeKingdomAlliInfo alliance2 = findTkAlliInfo(alliInfos, request.v3);
            if (alliance2 == null) {
                response.result = "未找到联盟B";
                return;
            }

            ThreeKingdomAlliInfo alliance3 = findTkAlliInfo(alliInfos, String.valueOf(request.v8));
            if (alliance3 == null) {
                response.result = "未找到联盟C";
                return;
            }

            List<ThreeKingdomWarRealm> aRealms = dbTool.queryList("select * from " + ThreeKingdomWarRealm.EntryTableName + " where act_id = ? and att_alli_id=?;",
                    ThreeKingdomWarRealm.class, new Object[]{activityId, alliance1.getId()});
            List<ThreeKingdomWarRealm> bRealms = dbTool.queryList("select * from " + ThreeKingdomWarRealm.EntryTableName + " where act_id = ? and att_alli_id=?;",
                    ThreeKingdomWarRealm.class, new Object[]{activityId, alliance2.getId()});
            List<ThreeKingdomWarRealm> cRealms = dbTool.queryList("select * from " + ThreeKingdomWarRealm.EntryTableName + " where act_id = ? and att_alli_id=?;",
                    ThreeKingdomWarRealm.class, new Object[]{activityId, alliance3.getId()});

            ThreeKingdomWarRealm aRealm = null;
            ThreeKingdomWarRealm bRealm = null;
            ThreeKingdomWarRealm cRealm = null;

            ThreeKingdomGrade aGrade = null;
            ThreeKingdomGrade bGrade = null;
            ThreeKingdomGrade cGrade = null;
            if (act.getActStatus().id() >= ThreeKingdomStatus.FINAL1PREPARE.id()) {
                //积分赛部分处理
                Optional<ThreeKingdomWarRealm> warRealmOptional = aRealms.stream().sorted(Comparator.comparingLong(ThreeKingdomWarRealm::getId).reversed()).limit(1).findAny();
                if (warRealmOptional.isPresent()) {
                    aRealm = warRealmOptional.get();
                    List<ThreeKingdomGrade> aGrades = dbTool.queryList("select * from " + ThreeKingdomGrade.EntryTableName + " where alli_id = ? and act_id = ? and grade = 2;",
                            ThreeKingdomGrade.class, new Object[]{alliance1.getId(), activityId});
                    aGrade = aGrades.get(0);
                } else {
                    response.result = "A联盟没有参战信息";
                }

                Optional<ThreeKingdomWarRealm> bWarRealmOptional = bRealms.stream().sorted(Comparator.comparingLong(ThreeKingdomWarRealm::getId).reversed()).limit(1).findAny();
                if (bWarRealmOptional.isPresent()) {
                    bRealm = bWarRealmOptional.get();
                    List<ThreeKingdomGrade> bGrades = dbTool.queryList("select * from " + ThreeKingdomGrade.EntryTableName + " where alli_id = ? and act_id = ? and grade = 2;",
                            ThreeKingdomGrade.class, new Object[]{alliance2.getId(), activityId});
                    bGrade = bGrades.get(0);
                } else {
                    response.result = "B联盟没有参战信息";
                }

                Optional<ThreeKingdomWarRealm> cWarRealmOptional = cRealms.stream().sorted(Comparator.comparingLong(ThreeKingdomWarRealm::getId).reversed()).limit(1).findAny();
                if (cWarRealmOptional.isPresent()) {
                    cRealm = cWarRealmOptional.get();
                    List<ThreeKingdomGrade> cGrades = dbTool.queryList("select * from " + ThreeKingdomGrade.EntryTableName + " where alli_id = ? and act_id = ? and grade = 2;",
                            ThreeKingdomGrade.class, new Object[]{alliance3.getId(), activityId});
                    cGrade = cGrades.get(0);
                } else {
                    response.result = "C联盟没有参战信息";
                }

                List<ThreeKingdomWarRealm> aOtherRealms = dbTool.queryList("select * from " + ThreeKingdomWarRealm.EntryTableName + " where  act_id = ? and war_id=? and att_alli_id != ?;",
                        ThreeKingdomWarRealm.class, new Object[]{activityId, aRealm.getWarId(), alliance1.getId()});

                long aWarId = aRealm.getWarId();
                long bWarId = bRealm.getWarId();
                long cWarId = cRealm.getWarId();

                int aFinalGroupId = aGrade.getFinalGroupId();
                int bFinalGroupId = bGrade.getFinalGroupId();
                int cFinalGroupId = cGrade.getFinalGroupId();


                bRealm.setWarId(aWarId);
                cRealm.setWarId(aWarId);

                bGrade.setFinalGroupId(aFinalGroupId);
                cGrade.setFinalGroupId(aFinalGroupId);

                ThreeKingdomDbToolManager.instance.updateThreeKingdomWarReal(bRealm);
                ThreeKingdomDbToolManager.instance.updateThreeKingdomWarReal(cRealm);

                ThreeKingdomDbToolManager.instance.updateGrade(bGrade);
                ThreeKingdomDbToolManager.instance.updateGrade(cGrade);

                ThreeKingdomGrade aotherGrade1 = null;
                ThreeKingdomGrade aotherGrade2 = null;
                ThreeKingdomWarRealm aotherRealm1 = null;
                ThreeKingdomWarRealm aotherRealm2 = null;
                for (int i = 0; i < aOtherRealms.size(); i++) {
                    List<ThreeKingdomGrade> tempGrades = dbTool.queryList("select * from " + ThreeKingdomGrade.EntryTableName + " where alli_id = ? and act_id = ? and grade = 2;",
                            ThreeKingdomGrade.class, new Object[]{aOtherRealms.get(i).getAttAllianceId(), activityId});
                    if (i == 0) {
                        aotherGrade1 = tempGrades.get(0);
                        aotherRealm1 = aOtherRealms.get(i);
                    } else {
                        aotherGrade2 = tempGrades.get(0);
                        aotherRealm2 = aOtherRealms.get(i);
                    }
                }

                //将b,c合并到a在的战场Id
                bRealm.setWarId(aWarId);
                cRealm.setWarId(aWarId);
                //将b,c合并到a所在的Grade
                bGrade.setFinalGroupId(aFinalGroupId);
                cGrade.setFinalGroupId(aFinalGroupId);

                //跟新a的参战成员信息
                ThreeKingdomDbToolManager.instance.updateThreeKingdomWarReal(bRealm);
                ThreeKingdomDbToolManager.instance.updateThreeKingdomWarReal(cRealm);
                ThreeKingdomDbToolManager.instance.updateGrade(bGrade);
                ThreeKingdomDbToolManager.instance.updateGrade(cGrade);
                //将a中剩余2个置成b和c对应的分组和grade
                aotherRealm1.setWarId(bWarId);
                ThreeKingdomDbToolManager.instance.updateThreeKingdomWarReal(aotherRealm1);
                aotherGrade1.setFinalGroupId(bFinalGroupId);
                ThreeKingdomDbToolManager.instance.updateGrade(aotherGrade1);
                aotherRealm2.setWarId(cWarId);
                ThreeKingdomDbToolManager.instance.updateThreeKingdomWarReal(aotherRealm2);
                aotherGrade2.setFinalGroupId(cFinalGroupId);
                ThreeKingdomDbToolManager.instance.updateGrade(aotherGrade2);

                //重建realm的index
                List<ThreeKingdomWarRealm> arealms = ThreeKingdomDbToolManager.instance.findWarRealm(aWarId);
                for (int j = 0; j < arealms.size(); j++) {
                    ThreeKingdomWarRealm r = arealms.get(j);
                    r.setIdx(j);
                    ThreeKingdomDbToolManager.instance.updateThreeKingdomWarReal(r);

                }

                List<ThreeKingdomWarRealm> brealms = ThreeKingdomDbToolManager.instance.findWarRealm(bWarId);
                for (int j = 0; j < brealms.size(); j++) {
                    ThreeKingdomWarRealm r = brealms.get(j);
                    r.setIdx(j);
                    ThreeKingdomDbToolManager.instance.updateThreeKingdomWarReal(r);

                }

                List<ThreeKingdomWarRealm> crealms = ThreeKingdomDbToolManager.instance.findWarRealm(cWarId);
                for (int j = 0; j < crealms.size(); j++) {
                    ThreeKingdomWarRealm r = crealms.get(j);
                    r.setIdx(j);
                    ThreeKingdomDbToolManager.instance.updateThreeKingdomWarReal(r);

                }




            }

            response.result = "设置完成";
        }

        public void testNewGvgShowWarsOfAlli (RequestContext context, Request request, Response response){
            long activityId = request.v4;
            JdbcDBTool dbTool = GameStorageManager.getInstance().getCrossKingdomWarDbTool();
            ThreeKingdomAct act = dbTool.findUniqueBy(ThreeKingdomAct.class, "act_id", activityId);
            if (act == null) {
                response.result = "当前没有活动  threeKingdom error";
                return;
            }

            List<ThreeKingdomActServer> actSvrList = ThreeKingdomDbToolManager.instance.getReadDbTool().queryList("select * from " + ThreeKingdomActServer.EntryTableName + " where act_id = " + activityId
                    + " and server_id=" + ConstantConfig.server_id, ThreeKingdomActServer.class, new Object[]{});
            if (actSvrList.size() == 0) {
                response.result = "当前没有活动 threeKingdom_server error";
                return;
            }
            ThreeKingdomActServer actSvr = actSvrList.get(0);
            if (actSvr.getInitTime() == 0) {
                response.result = "请稍等一分钟再重试，初始化联盟信息。";
                return;
            }

            ThreeKingdomActivityConf actConf = ThreeKingdomActivityManager.instance.getActById(activityId);
            int serverGroup = actConf.getServerMap().get(ConstantConfig.server_id);
            LoggerService.debug("testGVGSendAll servergroup {}", serverGroup);
            List<Integer> servers = actConf.getServerGroupMap().get(serverGroup);
            LoggerService.debug("testGVGSendAll servers {}", StringUtils.join(servers, ","));
            List<ThreeKingdomAlliInfo> alliInfos = ThreeKingdomDbToolManager.instance.getReadDbTool().queryList("select * from " + ThreeKingdomAlliInfo.EntryTableName +
                    " where server_id in (" + StringUtils.join(servers, ",") + ")", ThreeKingdomAlliInfo.class, new Object[]{});
            LoggerService.debug("testGVGSendAll alliInfos {}", alliInfos.size());


            ThreeKingdomAlliInfo alliance1 = findTkAlliInfo(alliInfos, request.v3);
            if (alliance1 == null) {
                response.result = "未找到联盟";
                return;
            }

            List<ThreeKingdomWarRealm> aRealms = dbTool.queryList("select * from " + ThreeKingdomWarRealm.EntryTableName + " where act_id = ? and att_alli_id=?;",
                    ThreeKingdomWarRealm.class, new Object[]{activityId, alliance1.getId()});
            response.resultList.add("联盟" + alliance1.getShortName() + "参加的战场为.");
            aRealms.forEach(r -> {
                ThreeKingdomWar war = ThreeKingdomDbToolManager.instance.findWar(r.getWarId());
                response.resultList.add(String.format(" 参加的战场分别是 id = "+war.getId()+", start Time = "+war.getStartTime()));
            });


        }

        public void testNewGVGForceGroupMatch (RequestContext context, Request request, Response response) {
            long activityId = request.v4;
            JdbcDBTool dbTool = GameStorageManager.getInstance().getCrossKingdomWarDbTool();
            ThreeKingdomAct act = dbTool.findUniqueBy(ThreeKingdomAct.class, "act_id", activityId);
            if (act == null) {
                response.result = "当前没有活动  threeKingdom error";
                return;
            }

            if (!act.canLayout() || !act.isSettle()) {
                response.result = "当前状态不允许调整强制匹配";
                return;
            }

            List<ThreeKingdomActServer> actSvrList = ThreeKingdomDbToolManager.instance.getReadDbTool().queryList("select * from " + ThreeKingdomActServer.EntryTableName + " where act_id = " + activityId
                    + " and server_id=" + ConstantConfig.server_id, ThreeKingdomActServer.class, new Object[]{});
            if (actSvrList.size() == 0) {
                response.result = "当前没有活动 threeKingdom_server error";
                return;
            }
            ThreeKingdomActServer actSvr = actSvrList.get(0);
            if (actSvr.getInitTime() == 0) {
                response.result = "请稍等一分钟再重试，初始化联盟信息。";
                return;
            }

            ThreeKingdomActivityConf actConf = ThreeKingdomActivityManager.instance.getActById(activityId);
            int serverGroup = actConf.getServerMap().get(ConstantConfig.server_id);
            List<Integer> servers = actConf.getServerGroupMap().get(serverGroup);
            List<ThreeKingdomAlliInfo> alliInfos = ThreeKingdomDbToolManager.instance.getReadDbTool().queryList("select * from " + ThreeKingdomAlliInfo.EntryTableName +
                    " where server_id in (" + StringUtils.join(servers, ",") + ")", ThreeKingdomAlliInfo.class, new Object[]{});
            LoggerService.debug("testNewGVGForceMatch alliInfos {}", alliInfos.size());
            ThreeKingdomAlliInfo alliance1 = findTkAlliInfo(alliInfos, request.v2);
            if (alliance1 == null) {
                response.result = "未找到联盟A";
                return;
            }
            ThreeKingdomAlliInfo alliance2 = findTkAlliInfo(alliInfos, request.v3);
            if (alliance2 == null) {
                response.result = "未找到联盟B";
                return;
            }

            ThreeKingdomAlliInfo alliance3 = findTkAlliInfo(alliInfos, String.valueOf(request.v8));
            if (alliance3 == null) {
                response.result = "未找到联盟C";
                return;
            }


            long warId = request.v6;


            List<ThreeKingdomWarRealm> aaRealms = dbTool.queryList("select * from " + ThreeKingdomWarRealm.EntryTableName + " where war_id =?;",
                    ThreeKingdomWarRealm.class, new Object[]{warId});

            ThreeKingdomWarRealm aRealm = null;
            ThreeKingdomWarRealm bRealm = null;
            ThreeKingdomWarRealm cRealm = null;

            ThreeKingdomGrade aGrade = null;
            ThreeKingdomGrade bGrade = null;
            ThreeKingdomGrade cGrade = null;

            //小组赛部分处理
            for (ThreeKingdomWarRealm r : aaRealms) {
                if (r.getAttAllianceId() == alliance1.getId()) {
                    aRealm = r;
                    List<ThreeKingdomGrade> aGrades = dbTool.queryList("select * from " + ThreeKingdomGrade.EntryTableName + " where alli_id = ? and act_id = ? and grade = 1;",
                            ThreeKingdomGrade.class, new Object[]{alliance1.getId(), activityId});
                    aGrade = aGrades.get(0);
                    break;
                }
            }

            ThreeKingdomWar war = ThreeKingdomDbToolManager.instance.findWar(aRealm.getWarId());
            if (war == null) {
                response.result = "没有找到war,重新初始化吧";
                return;
            }

            List<ThreeKingdomWar> warsInSameStartTime = ThreeKingdomDbToolManager.instance.findWarsByStartTime(war.getStartTime());
            List<ThreeKingdomWarRealm> allRealms = Lists.newArrayList();

            warsInSameStartTime.forEach(w -> {
                List<ThreeKingdomWarRealm> aWarRealms = ThreeKingdomDbToolManager.instance.findWarRealm(w.getId());
                allRealms.addAll(aWarRealms);
            });

            for (ThreeKingdomWarRealm r : allRealms) {
                if (r.getAttAllianceId() == alliance2.getId()) {
                    bRealm = r;
                    List<ThreeKingdomGrade> bGrades = dbTool.queryList("select * from " + ThreeKingdomGrade.EntryTableName + " where alli_id = ? and act_id = ? and grade = 1;",
                            ThreeKingdomGrade.class, new Object[]{alliance2.getId(), activityId});
                    bGrade = bGrades.get(0);
                }
                if (r.getAttAllianceId() == alliance3.getId()) {
                    cRealm = r;
                    List<ThreeKingdomGrade> cGrades = dbTool.queryList("select * from " + ThreeKingdomGrade.EntryTableName + " where alli_id = ? and act_id = ? and grade = 1;",
                            ThreeKingdomGrade.class, new Object[]{alliance3.getId(), activityId});
                    cGrade = cGrades.get(0);
                }
            }

            if (bRealm == null || cRealm == null) {
                response.result = "B联盟/c联盟没有参战信息";
            }


            List<ThreeKingdomWarRealm> aOtherRealms = dbTool.queryList("select * from " + ThreeKingdomWarRealm.EntryTableName + " where  act_id = ? and war_id=? and att_alli_id != ?;",
                    ThreeKingdomWarRealm.class, new Object[]{activityId, aRealm.getWarId(), alliance1.getId()});

            ThreeKingdomGrade aotherGrade1 = null;
            ThreeKingdomGrade aotherGrade2 = null;
            ThreeKingdomWarRealm aotherRealm1 = null;
            ThreeKingdomWarRealm aotherRealm2 = null;
            for (int i = 0; i < aOtherRealms.size(); i++) {
                List<ThreeKingdomGrade> tempGrades = dbTool.queryList("select * from " + ThreeKingdomGrade.EntryTableName + " where alli_id = ? and act_id = ? and grade = 1;",
                        ThreeKingdomGrade.class, new Object[]{aOtherRealms.get(i).getAttAllianceId(), activityId});
                if (i == 0) {
                    aotherGrade1 = tempGrades.get(0);
                    aotherRealm1 = aOtherRealms.get(i);
                } else {
                    aotherGrade2 = tempGrades.get(0);
                    aotherRealm2 = aOtherRealms.get(i);
                }
            }

            long aWarId = aRealm.getWarId();
            long bWarId = bRealm.getWarId();
            long cWarId = cRealm.getWarId();


            int aGroupId = aGrade.getGroupId();
            int bGroupId = bGrade.getGroupId();
            int cGroupId = cGrade.getGroupId();

            //将b,c合并到a在的战场Id
            bRealm.setWarId(aWarId);
            cRealm.setWarId(aWarId);
            //将b,c合并到a所在的Grade
            bGrade.setGroupId(aGroupId);
            cGrade.setGroupId(aGroupId);

            aRealm.setIdx(0);
            bRealm.setIdx(1);
            cRealm.setIdx(2);

            //跟新a的参战成员信息
            ThreeKingdomDbToolManager.instance.updateThreeKingdomWarReal(bRealm);
            ThreeKingdomDbToolManager.instance.updateThreeKingdomWarReal(cRealm);
            ThreeKingdomDbToolManager.instance.updateGrade(bGrade);
            ThreeKingdomDbToolManager.instance.updateGrade(cGrade);
            //将a中剩余2个置成b和c对应的分组和grade
            aotherRealm1.setWarId(bWarId);
            ThreeKingdomDbToolManager.instance.updateThreeKingdomWarReal(aotherRealm1);
            aotherGrade1.setGroupId(bGroupId);
            ThreeKingdomDbToolManager.instance.updateGrade(aotherGrade1);
            aotherRealm2.setWarId(cWarId);
            ThreeKingdomDbToolManager.instance.updateThreeKingdomWarReal(aotherRealm2);
            aotherGrade2.setGroupId(cGroupId);
            ThreeKingdomDbToolManager.instance.updateGrade(aotherGrade2);

            List<ThreeKingdomWarRealm> bRealms = ThreeKingdomDbToolManager.instance.findWarRealm(bWarId);
            for (int j = 0; j < bRealms.size(); j++) {
                ThreeKingdomWarRealm r = bRealms.get(j);
                r.setIdx(j);
                ThreeKingdomDbToolManager.instance.updateThreeKingdomWarReal(r);
            }

            List<ThreeKingdomWarRealm> cRealms = ThreeKingdomDbToolManager.instance.findWarRealm(cWarId);
            for (int j = 0; j < cRealms.size(); j++) {
                ThreeKingdomWarRealm r = cRealms.get(j);
                r.setIdx(j);
                ThreeKingdomDbToolManager.instance.updateThreeKingdomWarReal(r);
            }


            response.result = "设置完成";
        }

    public void testNewGVGShowForceMatch (RequestContext context, Request request, Response response) {
        long activityId = request.v4;
        JdbcDBTool dbTool = GameStorageManager.getInstance().getCrossKingdomWarDbTool();
        ThreeKingdomAct act = dbTool.findUniqueBy(ThreeKingdomAct.class, "act_id", activityId);
        if (act == null) {
            response.result = "当前没有活动  threeKingdom error";
            return;
        }


        long warId = request.v6;
        List<ThreeKingdomWarRealm> realmList = ThreeKingdomDbToolManager.instance.findWarRealm(warId);

        response.resultList.add("war :" + warId);
        realmList.forEach(r->{
            ThreeKingdomAlliInfo alliInfo = ThreeKingdomDbToolManager.instance.findAlli(r.getAttAllianceId());
            response.resultList.add("参战联盟id:"+alliInfo.getId()+";简称:"+alliInfo.getShortName());
        });
    }

    private void testShowFinalGroup(RequestContext context, Request request, Response response) {
        long activityId = request.v4;
        int serverGroupId = request.v6.intValue();
        JdbcDBTool dbTool = GameStorageManager.getInstance().getCrossKingdomWarDbTool();
        ThreeKingdomAct act = dbTool.findUniqueBy(ThreeKingdomAct.class, "act_id", activityId);
        if (act == null) {
            response.result = "当前没有活动  threeKingdom error";
            return;
        }

        List<ThreeKingdomGrade> gradeList = ThreeKingdomDbToolManager.instance.testFindThreeKingdomGradeByServerGroup(activityId, serverGroupId);

        response.resultList.add("服务器分组为 :" + serverGroupId +" 的分组情况列表");
        gradeList = gradeList.stream().sorted(Comparator.comparingInt(ThreeKingdomGrade::getFinalGroupId)).collect(Collectors.toList());
        gradeList.forEach(g->{
            ThreeKingdomAlliInfo alliInfo = ThreeKingdomDbToolManager.instance.findAlli(g.getAllianceId());
            response.resultList.add(";当前积分赛分组:"+g.getFinalGroupId()+"参战服:"+g.getServerId()+";联盟id:"+alliInfo.getId()+";简称:"+alliInfo.getShortName());
        });
    }

    public void testNewGVGShowFinalScore (RequestContext context, Request request, Response response) {
        long activityId = request.v4;
        int serverGroupId = request.v6.intValue();
        JdbcDBTool dbTool = GameStorageManager.getInstance().getCrossKingdomWarDbTool();
        ThreeKingdomAct act = dbTool.findUniqueBy(ThreeKingdomAct.class, "act_id", activityId);
        if (act == null) {
            response.result = "当前没有活动  threeKingdom error";
            return;
        }

        List<ThreeKingdomGrade> gradeList = ThreeKingdomDbToolManager.instance.testFindThreeKingdomGradeByServerGroup(activityId, serverGroupId);

        response.resultList.add("服务器分组为 :" + serverGroupId +" 的积分赛情况列表");
        gradeList.forEach(g->{
            ThreeKingdomAlliInfo alliInfo = ThreeKingdomDbToolManager.instance.findAlli(g.getAllianceId());
            response.resultList.add("参战服:"+g.getServerId()+";联盟id:"+alliInfo.getId()+";简称:"+alliInfo.getShortName()+";当前积分赛分组:"+g.getFinalGroupId()+";当前积分为:"+g.getFinalScore());
        });
    }

    public void testNewGVGAlliMenber(RequestContext context, Request request, Response response) {
        String alliShortName = request.v2;

        AllianceInfo alliance = findAlliance(alliShortName);
        if (alliance == null) {
            response.result = "无法找到联盟!";
            return;
        }

        List<AllianceMember> memberList = AllianceService.instance.getAllianceMembers(alliance.getId());

        response.resultList.add("联盟简称 : " + alliShortName +" 的用户:");
        memberList.forEach(m->{
            UserInfo user = AccountService.instance.getUserInfo(m.getUserId());
            response.resultList.add("用户Id : "+m.getUserId()+" ;用户名称: "+user.getName());
        });
    }

    public void testNewGVGAddHonor(RequestContext context, Request request, Response response) {

        UserInfo user = parseUserInfo(request.v2);
        if(user==null){
            response.result = " 查无此人";
            return;
        }else {

            int actId = request.v4.intValue();
            ThreeKingdomActivityConf actConf = ThreeKingdomActivityManager.instance.getRecentConf();
            if(actConf== null){
                response.result = "你输入的活动不存在啊";
                return;
            }
            long userId = user.getId();
            ThreeKingdomUserActScore actScore = ThreeKingdomDbToolManager.instance.findThreeKingdomUserActScore(userId, actId);
            if(actScore==null){
                actScore = new ThreeKingdomUserActScore();
                actScore.setUserId(user.getId());
                actScore.setActId(actId);
                actScore.setScore(Long.valueOf(request.v3));
                actScore.setAlliGroup(actConf.getServerMap().get(ConstantConfig.server_id));
                ThreeKingdomDbToolManager.instance.getWriteDbTool().save(actScore);

            }else {
                actScore.setScore(actScore.getScore() + Long.valueOf(request.v3));
                ThreeKingdomDbToolManager.instance.getWriteDbTool().update(actScore);
            }

            response.result = "添加成功,当前用户:"+user.getName()+",当前荣誉积分是:"+actScore.getScore();

        }
    }

    public void testNewGVGAddDianquan(RequestContext context, Request request, Response response) {

        UserInfo user = parseUserInfo(request.v2);
        if (user == null) {
            response.result = " 查无此人";
            return;
        } else {

            int actId = request.v4.intValue();
            ThreeKingdomActivityConf actConf = ThreeKingdomActivityManager.instance.getRecentConf();
            if (actConf == null) {
                response.result = "你输入的活动不存在啊";
                return;
            }
            long userId = user.getId();

            int addScore = Integer.valueOf(request.v3);
            TkWarUserScore tkWarUserScore = ThreeKingdomService.instance.getOrCreateUserScore(userId, actId);
            RewardService.getInstance().giveReward(user, GlobalType.tkWarShopCoin.id(), addScore);
            ThreeKingdomService.instance.addUserCoinScore(userId, addScore);

            //tkWarUserScore =ValleyWarService.instance.findUserScore(userId, actId);

            response.result = "添加成功,当前用户:" + user.getName() + ",当前点券积分是:" + tkWarUserScore.getScore();

        }
    }

    public void testUpdateTkWarTroop(RequestContext context, Request request, Response response){
        UserInfo user = parseUserInfo(request.v2);
        if (user == null) {
            response.result = " 查无此人";
            return;
        } else {
            int actId = request.v4.intValue();
            Integer soliderNum = Integer.parseInt(request.v3);
            ThreeKingdomDefendFormation threeKingdomDefendFormation = ThreeKingdomDbToolManager.instance.findFormationByUserId(user.getAllianceId(), actId, user.getId());
            if(threeKingdomDefendFormation!=null) {
                List<ThreeKingdomWarNode>  threeKingdomWarNodes = ThreeKingdomDbToolManager.instance.findWarNodesByDefUserId(user.getId());
                threeKingdomWarNodes.forEach(node->{
                    Map<Integer, Integer> newSolider = node.getNewSoliders();
                    for(Entry<Integer, Integer> e:newSolider.entrySet()){
                        if(!GlobalType.isTitan(e.getKey()) && !GlobalType.isFighter(e.getKey())) {
                            e.setValue(soliderNum);
                        }
                    }
                    node.setNewSoliders(newSolider);
                    ThreeKingdomDbToolManager.instance.getWriteDbTool().update(node);
                });

                response.result = "处理成功,当前用户:" + user.getName() + ",防御部队已经设置";
            }else{
                response.result = "处理完成,当前用户:" + user.getName() + ",没有布防";
            }
        }
    }

    public void testSetTkWarTroopWhenFight(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v2);
        if (user == null) {
            response.result = " 查无此人";
            return;
        } else {
            List<Integer> soliders = Lists.newArrayList(33619971, 1000);

            RPCTKSetDefFormation.Request req = new RPCTKSetDefFormation.Request();

            ThreeKingdomAct act = ThreeKingdomDataManager.instance.getCurAct();
            if (act == null) {
                response.result = "没有三国争霸活动!";
                return;
            }

            ThreeKingdomActivityConf conf = ThreeKingdomActivityManager.instance.getActById(act.getActId());
            Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "activity is null", user.getId());
            Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user %d must has alliance", user.getId());
            req.soldiers = soliders;
            req.viewAlli = LegendWarService.instance.createLegendAlliInfo(user.getAllianceId());
            req.viewUser = LegendWarService.instance.createLegendUserInfo(user.getId());
            req.actId = act.getActId();
            req.techs = BattleService.instance.getCrossMineBattleEffects(user.getId());
            req.alliId = user.getAllianceId();
            req.buffList = CityService.instance.getBuffList(user);
            req.titanBattleInfo = TitanService.instance.getTitanBattleInfo(user.getId());
            req.titanSkinInfo = TitanService.instance.getTitanSkinBattleInfo(user.getId());
            req.titanPowerList = TitanService.instance.getTitanPowrList(user.getId());

            ThreeKingdomRouter.routeToMinSvr(user.getId(), req, null);


            long startTime = Time.startOfDay(Time.nowLong());
            List<ThreeKingdomWar> wars = ThreeKingdomDbToolManager.instance.findWarsByStartTime(startTime);

            myfor:for (ThreeKingdomWar war : wars) {
                List<ThreeKingdomWarRealm> realms = ThreeKingdomDbToolManager.instance.findWarRealm(war.getId());
                for (ThreeKingdomWarRealm realm : realms) {
                    if (realm.getAttAllianceId() == user.getAllianceId()) {
                        List<ThreeKingdomWarNode>  nodes = ThreeKingdomDbToolManager.instance.findWarNodes(realm.getId());
                        ThreeKingdomWarNode oneNode = null;
                        for(int i = 1;i<nodes.size();i++){
                            oneNode = nodes.get(i);
                            break;
                        }
//                        ThreeKingdomWarNode warNode = new ThreeKingdomWarNode();
//                        warNode.setWarId(war.getId());
//                        warNode.setWarRealmId(realm.getId());
//                        warNode.setNodeId(choosedNodeId);
                        oneNode.setDefAlliId(user.getAllianceId());
                        oneNode.setAtkAlliId(0);
                        oneNode.setWinAlliId(0);
                        oneNode.setWinUserId(0);

                        oneNode.setDefUserId(user.getId());
                        oneNode.setOldSoliders(GameUtility.convertIntListToMap(soliders));
                        oneNode.setNewSoliders(GameUtility.convertIntListToMap(soliders));
                        oneNode.setTechs(BattleService.instance.getCrossMineBattleEffects(user.getId()));
                        oneNode.setBuffList(CityService.instance.getBuffList(user));
                        oneNode.setTitanBattleInfo(TitanService.instance.getTitanBattleInfo(user.getId()));
                        oneNode.setTitanSkinInfo(TitanService.instance.getTitanSkinBattleInfo(user.getId()));
                        oneNode.setTitanPowerList(TitanService.instance.getTitanPowrList(user.getId()));

                        ThreeKingdomDbToolManager.instance.getWriteDbTool().update(oneNode);
                        break myfor;

                    }
                }
            }

            LoggerService.error("TestHandler set defend solider send to Center Server.user name:{},time:{}", user.getName(), LocalDateTime.now());



            response.result = "处理成功,当前用户:" + user.getName() + ",战斗期间可以派兵战斗了";
        }

    }




    public void testMiniGameSetStep(RequestContext context, Request request, Response response) {

        UserInfo user = parseUserInfo(request.v2);
        if (user == null) {
            response.result = " 查无此人";
            return;
        } else {

            int step = request.v4.intValue();

            if(step<=0||step>80){
                response.result = "关卡不对,请设置1~80之间的一个整数";
                return;
            }

            int star = Integer.parseInt(request.v3);

            if(star<1||star>3){
                response.result = "星级不对,请设置1~3之间的一个整数";
                return;
            }

            UserInfoExt userInfoExt = AccountExtService.instance.findUserInfoExt(user.getId());
            if(userInfoExt == null || userInfoExt.getTutorialIndex() == 0){
                response.result = "当前用户的A/B Test";
                return;
            }

            UserMiniGame mg = UserMiniGameService.instance.getUserMineGame(user.getId());
            mg.getLvStarMap().clear();
            for(int i=1;i<step+1;i++) {
                RPCFightMiniGame.Request req = new RPCFightMiniGame.Request();
                int startStep = 10100;

                req.lv = startStep+i;
                req.star = star;
                req.win = true;




                TutorialInfo tutorial = TutorialService.instance.findById(user.getId());
                if (tutorial != null && !tutorial.getStep().contains(GlobalConf.instance.getMiniGameTipsUnlock())) {
                    tutorial.getStep().add(GlobalConf.instance.getMiniGameTipsUnlock());
                    TutorialService.instance.update(tutorial);
                }

                if (req.win) {
                    if (!mg.getLvStarMap().containsKey(req.lv)) {
                        MiniGameConf miniGameConf = ConfigManager.getInstance().getMiniGameConf();
                        MiniGameLevelConf levelConf = miniGameConf.getChapterConf(req.lv);
                        RewardService.getInstance().giveRewards(user, levelConf.getRewards());
                    }
                    UserStageTaskService.instance.recordStageTask(user.getId(), GameEnums.StageTaskType.MiniGameLevel, req.lv);

                    mg.putLvStarMap(req.lv, Math.max(mg.getLvStarMap().getOrDefault(req.lv, 0), req.star));
                }
                mg.setFightLvId(0);
                UserMiniGameService.instance.update(mg);

                int cityLv = CityService.instance.getCityLevel(user.getId());
                OperateMiniGameLog log = new OperateMiniGameLog(user.getId(), cityLv, req.lv, req.win, req.star);
                UserMiniGameService.instance.create(log);
            }

            response.result = user.getName() +" 的小游戏进度设置完成了  "+step+"  关,进入游戏查看";

        }
    }

    private void testAcComTask(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v3);
        if (user == null) {
            response.result = "用户不存在！";
        } else {
            int type = request.v4.intValue();
            int num = request.v5.intValue();
            AcClActivityConf actConf = AcClActivityManager.instance.getCurrentConf();
            UserAcClTaskAct userTask = AcClActivityService.instance.getOrCreateUserConnectLineAct(user.getId(), actConf);
            if (userTask != null) {
                AcClActivityService.instance.recordTaskProgress(user.getId(), type, num);
                response.result = "设置成功,请游戏内查看效果,本测试未非正式流程,为体现较好效果,务必游戏内验收";

            } else {
                response.result = "用户的活动数据还没有生成,请游戏内先打开活动菜单初始化后设置";
            }
        }
    }

    private void testAcClearTask(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v3);
        if (user == null) {
            response.result = "用户不存在！";
        } else {
            AcClActivityService.instance.testClearUserDataByUid(user.getId());
            response.result = "数据已经清理";
        }
    }

    private void testAcClearUserCumu(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v3);
        if (user == null) {
            response.result = "用户不存在！";
        } else {
            AcCumuLoginActivityService.instance.testClearUserDataByUid(user.getId());
            response.result = "数据已经清理";
        }
    }

    private void testAcSetUserLoginTime(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v3);
        if (user == null) {
            response.result = "用户不存在！";
        } else {
            AcCumuLoginActivityConf actConf = AcCumuLoginActivityManager.instance.getCurrConf();
            UserAcCumuLoginAct userAct = AcCumuLoginActivityService.instance.getOrCreateUserAct(user.getId(), actConf);

            userAct.setFreeLoginTime(request.v5.intValue());
            userAct.setPaiedLoginTime(request.v5.intValue());
            AcCumuLoginActivityService.instance.getStorageManager().update(userAct);
            response.result = "免费登录时间和付费登录时间重设";
        }
    }

    private void testAcClearData(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v3);
        if (user == null) {
            response.result = "用户不存在！";
        } else {
            boolean isOk = ActCollectionService.instance.testClearUserActCollectionDataByUid(user);
            response.result = isOk?"数据已经清理":"存在错误,联系管理员";
        }
    }

    private void testAcSetLoginTimeOfConnectLine(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v3);
        if (user == null) {
            response.result = "用户不存在！";
        } else {
            AcClActivityConf actConf = AcClActivityManager.instance.getCurrentConf();
            UserAcClTaskAct userAct = AcClActivityService.instance.getUserConnectLineAct(user.getId(), actConf);

            LocalDateTime t = LocalDateTime.ofInstant(Instant.ofEpochMilli(request.v5.intValue() * 1000L), TimeZone.getDefault().toZoneId());
            userAct.setLastLoginDay(t.getDayOfYear());
            AcClActivityService.instance.getStorageManager().update(userAct);
            response.result = "新手连线活动-用户登录天数修改成功";
        }
    }

    private void testSendNodtification(Request request) {
        String channel = "camel_google";
        String token = "eRbbik6vTJit1R7cwvcQel:APA91bGjGrOOVRsBu1NoSm9N13QVsPhZkcZZf8V7J5CoKBDN7obST-ksmDA1ODKK5tj5DSndyCOG0mdzuj7afyq8MBqsuTFB4GZxOsCxxPJpab-mCKW9ivWc6NFJJrkJe8ZP_XeLYD2V";
        String title = "队伍归来";
        String content = "(Commander64363946)您的队伍带回了大量的资源，去慰问一下他们吧！";
        if (StringUtils.isNotBlank(request.v3)) {
            channel = request.v3;
        }
        if (StringUtils.isNotBlank(request.v8)) {
            token = request.v8;
        }
        if (StringUtils.isNotBlank(request.v9)) {
            title = request.v9;
        }
        if (StringUtils.isNotBlank(request.v10)) {
            content = request.v10;
        }
        PushNotificationService.instance.pushToGoogleFcmServer(channel, token, title, content, false);
    }
    private void testActCollectionEndTime(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v3);
        if (user == null) {
            response.result = "用户不存在！";
        } else {
            String option = request.v8;
            String timeStr = request.v9;

            long millSecs = parseDateTimeStr(timeStr);

            if("actCollect".equalsIgnoreCase(option)){
                UserActCollectionData userActCollectionData = ActCollectionService.instance.queryUserActByUid(user.getId());
                if(userActCollectionData!=null){
                    userActCollectionData.setEndTime((int)(millSecs/1000));
                    ActCollectionService.instance.updateUserAct(userActCollectionData);
                    response.result="设置用户---"+user.getName()+"---的合集结束时间 数据"+userActCollectionData.getEndTime()+",请重登确认.";
                }else{
                    response.result="heji-没有设置此用户的数据,请确认用户名称.";
                }
            }else if("accl".equalsIgnoreCase(option)){
                UserAcClTaskAct userAcClTaskAct = AcClActivityService.instance.getUserConnectLineActByUid(user.getId());
                if(userAcClTaskAct!=null){
                    userAcClTaskAct.setEnd((int)(millSecs/1000));
                    AcClActivityService.instance.getStorageManager().update(userAcClTaskAct);
                    response.result="设置用户---"+user.getName()+"---的合集结束时间 数据"+userAcClTaskAct.getEnd()+",请重登确认.";
                }else{
                    response.result="lianxian-没有设置此用户的数据,请确认用户名称.";
                }
            }
        }
    }

    private void testFinishBuildingTask(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v3);
        if (user == null) {
            response.result = "用户不存在！";
        } else {
            int type = request.v4.intValue();
            int num = request.v5.intValue();
            BuildActivityService.instance.recordTask(user.getId(), IdEnum.get(TaskTypeEnum.class, type), num);
            response.result = "操作成功";
        }
    }

    private void testFinishAnniCakeTask(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v3);
        if (user == null) {
            response.result = "用户不存在！";
        } else {
            int type = request.v4.intValue();
            int num = request.v5.intValue();
            ActivityService.instance.recordAnniCakeTask(user.getId(), IdEnum.get(TaskTypeEnum.class, type), num);
            response.result = "操作成功";
        }
    }

    private void testMonopolyAddDice(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v3);
        if (user == null) {
            response.result = "用户不存在！";
        } else {
            MonopolyConf conf = MonopolyManager.instance.getCurrentActivityConf();
            if (conf == null) {
                response.result = "当前没有大富翁活动";
                return;
            }
            int gid = request.v4.intValue();
            int count = request.v5.intValue();
            RewardService.getInstance().giveReward(user, gid, count);
            response.result = "操作成功";
        }
    }

    private void testMonopolyRoll(RequestContext context, Request request, Response response) {
        MonopolyConf conf = MonopolyManager.instance.getCurrentActivityConf();
        if (conf == null) {
            response.result = "当前没有大富翁活动";
            return;
        }
        int turn = request.v4.intValue();
        int count = request.v5.intValue();
        int fix = request.v6.intValue();
        int maxRollCount = 0;
        int totalRollCount = 0;
        int minRollCount = -1;
        List<MonopolyMapNode> nodes = conf.getMonopolyMap(turn);
        for (int i = 0; i < count; i++) {
            int nodeId = 1;
            MonopolyMapNode node = nodes.get(nodeId - 1);
            List<Integer> hits = Lists.newArrayList(1);
            int rollCount = 0;
            while (hits.size() + fix < nodes.size()) {
                rollCount++;
                int nid = node.getNid() - 1;
                int number = MonopolyService.instance.getRoll(nodes, nid);
                node = nodes.get((nid + number) % nodes.size());
                if (!hits.contains(node.getNid())) {
                    hits.add(node.getNid());
                }
            }
            maxRollCount = Math.max(maxRollCount, rollCount);
            if (minRollCount == -1) {
                minRollCount = rollCount;
            } else {
                minRollCount = Math.min(minRollCount, rollCount);
            }
            totalRollCount += rollCount;
        }
        response.resultList.add("尝试使用普通骰子完成第" + turn + "圈");
        response.resultList.add("尝试次数：" + count);
        response.resultList.add("使用黄金骰子:" + fix);
        response.resultList.add("最大roll次数：" + maxRollCount);
        response.resultList.add("最小roll次数：" + minRollCount);
        response.resultList.add("平均roll次数：" + (totalRollCount/ (double) count));
    }
    
    private void queryAlliancePopularity(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v2);
        if (user == null) {
            response.result = "用户不存在！";
        } else if (!user.hasAlliance()) {
            response.result = "用户没有联盟";
        } else {
            boolean forceRefresh = request.v4 == 1l;
            response.resultList = Lists.newArrayList();
            PopularityService.instance.refreshUserPopularity(user.getId());
            if (forceRefresh) {
                PopularityService.instance.forceRefreshPopularity(user.getAllianceId());
            }
            PopularityService.instance.refreshAlliancePopularity(user.getAllianceId());
            WorldAlliance alliance = WorldAllianceManager.getInstance().getAllianceRead(user.getAllianceId());
            int seasonId = PopularityManager.instance.getSeasonId(Time.nowLong());
            PopularitySeasonConf conf = PopularityManager.instance.getSeasonConf(seasonId);
            List<String> dateList = Lists.newArrayList();
            for (Entry<Integer, List<Integer>> m : conf.getMonths().entrySet()) {
                dateList.add("(" + m.getKey() + ")");
                List<Integer> mth = Lists.newArrayList();
                for (Integer month : m.getValue()) {
                    mth.add(month + 1);
                }
                dateList.add(GameUtility.convertListToString(mth));
            }
            response.resultList.add("赛季ID " + seasonId + ". 月份:" + dateList.toString() + ".   联盟ID: " + alliance.getId());
            response.resultList.add("赛季总声望: "+ alliance.getSeasonPopularity() + ", 联盟专属: " + alliance.getAlliIndiSeasonPopularity());
            response.resultList.add("年度总声望: "+ alliance.getAnnualPopularity() + ", 联盟专属: " + alliance.getAlliIndiAnnualPopularity());
        }
    }
    
    private void testResetAllianceMonthPopularity(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v2);
        if (user == null) {
            response.result = "用户不存在！";
            return;
        }
        if (!user.hasAlliance()) {
            response.result = "用户没有联盟";
            return;
        }
        int month = request.v4.intValue() - 1;
        response.resultList = Lists.newArrayList();
        WorldAlliance alliance = WorldAllianceManager.getInstance().getAllianceRead(user.getAllianceId());
        response.resultList.add("玩家联盟是 " + alliance.getName());
        List<AllianceMember> allianceMembers = AllianceService.instance.getAllianceMembers(alliance.getId());
        for(AllianceMember member : allianceMembers) {
            long userId = member.getUserId();
            UserPopularityNew userPopularityNew = PopularityService.instance.getUserPopularityNew(userId, Time.year(Time.nowLong()));
            if (userPopularityNew != null && user != null) {
                int old = userPopularityNew.getPopularity(month);
                userPopularityNew.addPopularity(-old, month);
                PopularityService.instance.update(userPopularityNew);
                if (user.hasAlliance()) {
                    PopularityService.instance.refreshAlliancePopularity(user.getAllianceId());
                }
                LoggerService.debug("ResetAllianceMonthPopularity user:{}, month:{}, value:{}", userId, month + 1, old);
            }
        }
        response.resultList.add("联盟" + (month + 1) + "月声望重置成功");
    }
    
    private void testSetAllianceMonthPopularity(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v2);
        if (user == null) {
            response.result = "用户不存在！";
            return;
        }
        if (!user.hasAlliance()) {
            response.result = "用户没有联盟";
            return;
        }
        AllianceInfo allianceInfo = AllianceService.instance.getAllianceInfo(user.getAllianceId());
        if(allianceInfo == null) {
            response.result = "联盟数据不存在！";
            return;
        }
        int month = request.v4.intValue();
        int value = request.v5.intValue();
        if (value <= 0) {
            response.result = "输入的[声望值]必须大于0";
            return;
        }
        AlliancePopularity alliancePopularity = PopularityService.instance.getAlliancePopularity(user.getAllianceId(), Time.year(Time.nowLong()));
        if (alliancePopularity == null) {
            response.result = "联盟月度声望数据不存在!";
            return;
        }
        int old = alliancePopularity.getPopularity(month - 1);
        alliancePopularity.addPopularity(value, month - 1);
        PopularityService.instance.update(alliancePopularity);
        WorldAllianceLockManager.getInstance().lockAlliance(user.getAllianceId());
        PopularityService.instance.refreshAlliancePopularity(user.getAllianceId());
        PopularityService.instance.sendAllianceReward(user.getAllianceId());
        response.result = "联盟:" + allianceInfo.getId() + ". " + month + "月声望值:" + old + " 改为:" + alliancePopularity.getPopularity(month - 1);
    }
    
    private void testSetUserMonthPopularity(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v2);
        if (user == null) {
            response.result = "用户不存在!";
            return;
        }
        UserPopularityNew userPopularityNew = PopularityService.instance.getUserPopularityNew(user.getId(), Time.year(Time.nowLong()));
        if(userPopularityNew == null) {
            response.result = "用户声望数据不存在!";
            return;
        }
        int month = request.v4.intValue();
        int value = request.v5.intValue();
        if (value <= 0) {
            response.result = "输入的[声望值]必须大于0";
            return;
        }
        int old = userPopularityNew.getPopularity(month);
        userPopularityNew.addPopularity(value, month - 1);
        PopularityService.instance.update(userPopularityNew);
        if(user.hasAlliance()) {
            WorldAllianceLockManager.getInstance().lockAlliance(user.getAllianceId());
            PopularityService.instance.refreshAlliancePopularity(user.getAllianceId());
            PopularityService.instance.sendAllianceReward(user.getAllianceId());
        }
        WorldUser worldUser = WorldUserManager.getInstance().getUserRead(user.getId());
        response.resultList = Lists.newArrayList();
        response.resultList.add("用户:" + user.getId() + ". " + month + "月声望" + old + " 改为:" + userPopularityNew.getPopularity(month - 1));
        response.resultList.add("当前赛季声望:" + worldUser.getSeasonPopularity(0) + ", 年度声望:" + worldUser.getAnnualPopularity(0));
    }
    
    private void testAlliancePopularityMonthReward(RequestContext context, Request request, Response response) {
        response.resultList = Lists.newArrayList();
        
        int offset = request.v4.intValue();
        boolean crossYear = request.v5.intValue() == 1;
        long time = crossYear ? (Time.nowLong() - Time.Day * 365) : (Time.nowLong() - Time.Day * 31);
        String sql = "update alliance set last_popularity_month_reward_time = " + time;
        PopularityService.instance.getStorageManager().getDbTool().executeUpdate(sql, new Object[]{});
        sql = "update user_popularity set last_month_clear_time = " + (Time.nowLong() - Time.Day * 31);
        PopularityService.instance.getStorageManager().getDbTool().executeUpdate(sql, new Object[]{});
        if (crossYear) {
            sql = "update user_popularity set last_year_clear_time = " + (Time.nowLong() - Time.Day * 365);
            PopularityService.instance.getStorageManager().getDbTool().executeUpdate(sql, new Object[]{});
        }
        //ScheduleEventManager.instance.cancelFuture(AlliancePopularityMonthRewardEvent.getEventId());
        //ScheduleEventManager.instance.submitWithFixedDelay(new AlliancePopularityMonthRewardEvent(offset), Time.Minute,2 * Time.Minute);
        
        response.resultList.add("执行时间 " + new Date(Time.getFirstDayOfMonth() +offset*Time.Day));
    }
    
    private void testClearAllianceYearPopularity(RequestContext context, Request request, Response response) {
    	 response.resultList = Lists.newArrayList();
         
         int offset = request.v4.intValue();
         response.resultList.add("接口暂时不可用！");
         
//         String sql = "update user_popularity set last_month_clear_time = 0,last_year_clear_time = 0";
//         PopularityService.instance.getStorageManager().getDbTool().executeUpdate(sql, new Object[]{});
//         
//         ScheduleEventManager.instance.cancelFuture(ClearUserPopularityEvent.getEventId());
//         ScheduleEventManager.instance.submitWithFixedDelay(new ClearUserPopularityEvent(offset), Time.Minute,2 * Time.Minute);
//         
//         response.resultList.add("执行时间,月度清理 " + new Date(Time.getFirstDayOfMonth() +offset*Time.Day));
//         response.resultList.add("执行时间,年度清理 " + new Date(Time.getFirstDayOfYear() +offset*Time.Day));
    }

    private void testChangePopularitySeasonConf(RequestContext context, Request request, Response response) {
        PopularityManager.instance.testChangeSeasonConf(request, response);
    }

    private void testChangePopularitySeasonId(RequestContext context, Request request, Response response) {
        PopularityManager.instance.testChangeSeasonId(request, response);
    }

    private void testNewMinigameReset(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v3);
        if (user == null) {
            response.result = "没有找到用户";
            return;
        }
        UserNewMiniGame newMiniGame = UserNewMiniGameService.instance.getUserNewMineGame(user.getId());
        if (newMiniGame != null) {
            List<Integer> init = Lists.newArrayList(-1);
            newMiniGame.setFinishedTask(init);
            newMiniGame.setPassedTask(init);
            newMiniGame.setRewardedTask(init);
            UserNewMiniGameService.instance.update(newMiniGame);
            response.result = "操作成功";
        } else {
            response.result = "用户没打过新前期关卡";
        }
    }

    private void testResetUnrivaledTalent(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v3);
        if (user == null) {
            response.result = "没有找到用户";
            return;
        }
        int group = request.v4.intValue();
        UserNewMiniGameService.instance.testResetTalent(user.getId(), group, response);
    }

    private void testNewMiniganeSet(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v3);
        if (user == null) {
            response.result = "没有找到用户";
            return;
        }
        int level = request.v4.intValue();
        boolean pass = request.v5 == 1;
        UserNewMiniGame newMiniGame = UserNewMiniGameService.instance.getUserNewMineGame(user.getId());
        if (newMiniGame != null) {
            List<Integer> init = Lists.newArrayList(-1);
            if (level > -1 && level < 1000) {
                for (int initValue = -1; initValue <= level; initValue ++) {
                    init.add(initValue);
                }
            }
            newMiniGame.setFinishedTask(init);
            if (pass) {
                newMiniGame.setPassedTask(init);
                newMiniGame.setRewardedTask(init);
            }
            UserNewMiniGameService.instance.update(newMiniGame);
            response.result = "操作成功";
        } else {
            response.result = "用户没打过新前期关卡";
        }
    }

    private void testFighterInfo(RequestContext context, Request request, Response response) {
        Long userId = request.v4;
        if (userId == null) {
            response.result = "用户不存在！";
            return;
        } else {
            List<Fighter> fighters = FighterService.instance.getFighters(userId);
            for (Fighter fighter : fighters) {
                String s = String.format("战机id: %d, 等级： %d, 大阶级：%d, 小阶级：%d\n", fighter.getId(), fighter.getLevel(), fighter.getAdvance(), fighter.getAdvanceNum());
                response.resultList.add(s);
            }
        }
    }

    private void testFighterEffect(RequestContext context, Request request, Response response) {
        Long userId = request.v4;
        if (userId == null) {
            response.result = "用户不存在！";
            return;
        }
        Long fighterId = request.v5;
        if (fighterId == null) {
            response.result = "没有战机Id!";
            return;
        }
        Fighter fighter = FighterService.instance.getUserFighterById(userId, fighterId);
        if (fighter != null) {
            Map<Integer, Integer> fighterEffect = FighterService.instance.getFighterEffects(userId, fighterId);
            response.resultList.add("战机属性：");
            fighterEffect.forEach((key, value) -> {
                response.resultList.add("effectId: " + key + " effectValue: " + value);
            });
            List<Integer> fighterBattleInfo = FighterService.instance.getFighterSkillEffect(userId, fighterId, GameEnums.FighterSkillType.active);
            response.resultList.add("战机技能：");
            for (int i = 0; i < fighterBattleInfo.size(); i += 2) {
                response.resultList.add("skillGid: " + fighterBattleInfo.get(i) + " skillLevel: " + fighterBattleInfo.get(i + 1));
            }
        }
    }

    private void testFighterSkill(RequestContext context, Request request, Response response) {
        Long userId = request.v4;
        if (userId == null) {
            response.result = "用户不存在！";
            return;
        } else {
            List<FighterSkill> fs = FighterService.instance.getFighterSkills(userId);
            for (FighterSkill f : fs) {
                String s = String.format("技能id: %d, 技能等级 ： %d\n", f.getGid(), f.getLevel());
                response.resultList.add(s);
            }
        }
    }

    private void testFighterSetLevel(RequestContext context, Request request, Response response) {
        Long userId = request.v4;
        if (userId == null) {
            response.result = "用户不存在！";
            return;
        }
        Long fighterId = request.v5.longValue();
        if (fighterId == null) {
            response.result = "没有战机Id!";
            return;
        }
        Integer level = request.v6.intValue();
        if (level == null) {
            response.result = "没有设置等级！";
            return;
        }
        Fighter fighter = FighterService.instance.getUserFighterById(userId, fighterId);
        if (fighter == null || !fighter.isActive()) {
            response.result = "当前战机不存在或未激活！";
        } else {
            int maxLevel = FighterConfManager.getInstance().getFighterMaxLevel();
            if (level <= maxLevel) {
                fighter.setLevel(level);
                FighterLevelConf conf = FighterConfManager.getInstance().getFighterLevelConf(level);
                fighter.setGid(conf.getGid());
                FighterService.instance.updateFighter(fighter);
                response.result = "已升级!";
            } else {
                response.result = "战机等级超过最大等级！";
            }
        }
    }

    private void testFighterSetAdvance(RequestContext context, Request request, Response response) {
        Long userId = request.v4;
        if (userId == null) {
            response.result = "用户不存在！";
            return;
        }
        Long fighterId = request.v5.longValue();
        if (fighterId == null) {
            response.result = "没有战机Id!";
            return;
        }
        Integer advance = request.v6.intValue();
        if (advance == null) {
            response.result = "没有设置大阶级！";
            return;
        }
        Integer advanceNum = request.v7.intValue();
        if (advanceNum == null) {
            response.result = "没有设置小阶级!";
            return;
        }
        Fighter fighter = FighterService.instance.getUserFighterById(userId, fighterId);
        if (fighter == null || !fighter.isActive()) {
            response.result = "当前战机不存在或未激活！";
        } else {
            int maxAdvance = FighterConfManager.getInstance().getFighterMaxAdvanceLevel();
            int maxAdvanceNum = FighterConfManager.getInstance().getFighterAdvanceConf(0).getRankNum();
            if (advance < maxAdvance || (advance == maxAdvance && advanceNum <= maxAdvanceNum) || advanceNum < maxAdvanceNum) {
                fighter.setAdvance(advance);
                fighter.setAdvanceNum(advanceNum);
                FighterService.instance.updateFighter(fighter);
                List<Integer> skillGids = FighterConfManager.getInstance().getFighterSkillGids(advance, advanceNum);
                List<Integer> fighterSkillGids = FighterService.instance.getFighterSkills(userId).stream().map(FighterSkill::getGid).collect(Collectors.toList());
                for (Integer skillGid : skillGids) {
                    if (!fighterSkillGids.contains(skillGid)) {
                        FighterSkill fighterSkill = new FighterSkill();
                        fighterSkill.setUserId(userId);
                        fighterSkill.setGid(skillGid);
                        fighterSkill.setLevel(0);
                        FighterService.instance.createFighterSkill(fighterSkill, false);
                    }
                }
                response.result = "已进阶";
            } else {
                response.result = "阶级超过最大阶级！";
            }
        }
    }

    private void testFighterSkinWear(RequestContext context, Request request, Response response) {
        Long userId = request.v4.longValue();
        if (userId == null) {
            response.result = "没有玩家Id!";
            return;
        }
        Long fighterId = request.v5.longValue();
        if (fighterId == null) {
            response.result = "没有战机id!";
            return;
        }
        Fighter fighter = FighterService.instance.getFighter(userId, fighterId);
        if (fighter == null) {
            response.result = "没有玩家战机！";
            return;
        }
        Integer fighterSkinGid = request.v6.intValue();
        if (fighterSkinGid == null) {
            fighter.setWearSkinGid(-1);
            FighterService.instance.updateFighter(fighter);
            response.result = "成功脱下战机皮肤！";
        } else {
            FighterSkin fighterSkin = FighterService.instance.getFighterSkin(userId, fighterId, fighterSkinGid);
            if (fighterSkin == null) {
                response.result = "没有这个战机皮肤！";
                return;
            }
            fighter.setWearSkinGid(fighterSkinGid);
            FighterService.instance.updateFighter(fighter);
            response.result = "成功穿上战机皮肤";
        }
    }

    private void testFighterSkinLevelup(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(String.valueOf(request.v4));
        if (user == null) {
            response.result = "没有找到用户";
            return;
        }
        Long fighterId = request.v5.longValue();
        if (fighterId == null) {
            response.result = "没有战机id!";
            return;
        }
        Integer fighterSkinGid = request.v6.intValue();
        if (fighterSkinGid == null) {
            response.result = "没有皮肤gid！";
            return;
        }
        Integer fighterSkinLevel = request.v7.intValue();
        if (fighterSkinLevel == null) {
            response.result = "没有星级！";
            return;
        }
        Fighter fighter = FighterService.instance.getFighter(user.getId(), fighterId);
        if (fighter == null) {
            response.result = "没有玩家战机！";
            return;
        }
        FighterSkin fighterSkin = FighterService.instance.getFighterSkin(user.getId(), fighterId, fighterSkinGid);
        FighterSkinConf.FighterSkinLevelConf levelConf = ConfigManager.getInstance().getFighterSkinConfs().get(fighterSkinGid).getSkinLevelConfs().get(fighterSkinLevel);
        if (levelConf == null) {
            response.result = "设置星级失败，没有这个星级的数据！";
            return;
        }
        if (fighterSkin == null) {
            fighterSkin = new FighterSkin();
            fighterSkin.setUserId(user.getId());
            fighterSkin.setFighterId(fighterId);
            fighterSkin.setSkinGid(fighterSkinGid);
            fighterSkin.setLevel(fighterSkinLevel);
            FighterService.instance.createFighterSkin(fighterSkin);
        } else {
            fighterSkin.setLevel(fighterSkinLevel);
            FighterService.instance.updateFighterSkin(fighterSkin);
        }
        UserStatisticService.instance.refreshFighter(user);
        response.result = "设置星级成功！";
    }

    private void testFighterSetSkill(RequestContext context, Request request, Response response) {
        Long userId = request.v4.longValue();
        if (userId == null) {
            response.result = "没有玩家Id!";
            return;
        }
        Integer skillLevel = request.v6.intValue();
        if (skillLevel == null) {
            response.result = "没有设置技能等级!";
            return;
        }
        boolean changeAll = false;
        Long skillGId = request.v5;
        if (skillGId == null) {
            changeAll = true;
        }
        Fighter highestLevelFighter = FighterService.instance.findHighestLevelFighter(userId);
        FighterLevelConf fighterLevelConf = FighterConfManager.getInstance().getFighterLevelConf(highestLevelFighter.getLevel());
        int maxSkillLevel = ConfUtil.getDataLevel(fighterLevelConf.getSkillLevelMax());
        if (changeAll) {
            List<FighterSkill> fighterSkills = FighterService.instance.getFighterSkills(userId);
            for (FighterSkill fighterSkill : fighterSkills) {
                if (skillLevel <= maxSkillLevel) {
                    fighterSkill.setLevel(skillLevel);
                    FighterService.instance.updateFightSkill(fighterSkill, false);
                    response.result = "技能已升级！";
                } else {
                    response.result = "超过等级限制！";
                    break;
                }
            }
        } else {
            FighterSkill fighterSkill = FighterService.instance.getFighterSkill(userId, skillGId.intValue());
            if (fighterSkill == null) {
                response.result = "玩家没有这个技能！";
            } else {
                if (skillLevel <= maxSkillLevel) {
                    fighterSkill.setLevel(skillLevel);
                    FighterService.instance.updateFightSkill(fighterSkill, false);
                    response.result = "技能已升级！";
                } else {
                    response.result = "超过等级限制！";
                }
            }
        }
    }

    private void testFighterLevelToMax(RequestContext context, Request request, Response response) {
        Long userId = request.v4;
        if (userId == null) {
            response.result = "用户不存在！";
            return;
        }
        Long fighterId = request.v5.longValue();
        if (fighterId == null) {
            response.result = "没有战机Id!";
            return;
        }
        Fighter fighter = FighterService.instance.getUserFighterById(userId, fighterId);
        if (fighter == null || !fighter.isActive()) {
            response.result = "当前战机不存在或未激活！";
        } else {
            int maxLevel = FighterConfManager.getInstance().getFighterMaxLevel();
            fighter.setLevel(maxLevel);
            FighterService.instance.updateFighter(fighter);
            response.result = "战机已升到满级！";
        }
    }

    private void testFighterAdvanceToMax(RequestContext context, Request request, Response response) {
        Long userId = request.v4;
        if (userId == null) {
            response.result = "用户不存在！";
            return;
        }
        Long fighterId = request.v5.longValue();
        if (fighterId == null) {
            response.result = "没有战机Id!";
            return;
        }
        Fighter fighter = FighterService.instance.getUserFighterById(userId, fighterId);
        if (fighter == null || !fighter.isActive()) {
            response.result = "当前战机不存在或未激活！";
        } else {
            int maxAdvance = FighterConfManager.getInstance().getFighterMaxAdvanceLevel();
            FighterAdvanceConf fighterAdvanceConf = FighterConfManager.getInstance().getFighterAdvanceConf(maxAdvance);
            int maxAdvanceNum = fighterAdvanceConf.getRankNum();
            fighter.setAdvance(maxAdvance);
            fighter.setAdvanceNum(maxAdvanceNum);
            FighterService.instance.updateFighter(fighter);
            response.result = "战机已进阶到满级！";
        }
    }

    private void testRoyalWarStatus(RequestContext context, Request request, Response response) {
        RoyalWar war = RoyalWarService.instance.getCurrentWar();
        if (war == null) {
            response.result = "当前没有生效的吃鸡活动";
            return;
        }
        RoyalWarActivityConf conf = RoyalWarActivityManager.instance.getActById(war.getActivityId());
        if (conf == null) {
            response.result = "当前生效的吃鸡活动没有匹配的运营活动，请检查GMT上活动时间";
            return;
        }
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        response.resultList.add("当前生效的吃鸡活动:");
        response.resultList.add("活动id:" + war.getActivityId());
        response.resultList.add("当前处于阶段:" + war.getStatus().name());
        response.resultList.add("*****************************************************");
        response.resultList.add("中心服royal_war数据:");
        response.resultList.add("预览时间:" + sdf.format(new Date(war.getPreviewTime() * Time.Second)));
        response.resultList.add("开始时间:" + sdf.format(new Date(war.getStartTime() * Time.Second)));
        response.resultList.add("<<<<<<<<<<<<<<<<<<<<<<<<<<>>>>>>>>>>>>>>>>>>>>>>>>>>");
        response.resultList.add("第一场第一阶段开始时间:" + sdf.format(new Date(war.getFight1S1() * Time.Second)));
        response.resultList.add("第一场第二阶段开始时间:" + sdf.format(new Date(war.getFight1S2() * Time.Second)));
        response.resultList.add("第一场第三阶段开始时间:" + sdf.format(new Date(war.getFight1S3() * Time.Second)));
        response.resultList.add("第一场结束时间:" + sdf.format(new Date(war.getFight1End() * Time.Second)));
        response.resultList.add("<<<<<<<<<<<<<<<<<<<<<<<<<<>>>>>>>>>>>>>>>>>>>>>>>>>>");
        response.resultList.add("第二场第一阶段开始时间:" + sdf.format(new Date(war.getFight2S1() * Time.Second)));
        response.resultList.add("第二场第二阶段开始时间:" + sdf.format(new Date(war.getFight2S2() * Time.Second)));
        response.resultList.add("第二场第三阶段开始时间:" + sdf.format(new Date(war.getFight2S3() * Time.Second)));
        response.resultList.add("第二场结束时间:" + sdf.format(new Date(war.getFight2End() * Time.Second)));
        response.resultList.add("<<<<<<<<<<<<<<<<<<<<<<<<<<>>>>>>>>>>>>>>>>>>>>>>>>>>");
        response.resultList.add("第三场第一阶段开始时间:" + sdf.format(new Date(war.getFight3S1() * Time.Second)));
        response.resultList.add("第三场第二阶段开始时间:" + sdf.format(new Date(war.getFight3S2() * Time.Second)));
        response.resultList.add("第三场第三阶段开始时间:" + sdf.format(new Date(war.getFight3S3() * Time.Second)));
        response.resultList.add("第三场结束时间:" + sdf.format(new Date(war.getFight3End() * Time.Second)));
        response.resultList.add("<<<<<<<<<<<<<<<<<<<<<<<<<<>>>>>>>>>>>>>>>>>>>>>>>>>>");
        response.resultList.add("展示时间:" + sdf.format(new Date(war.getEndTime() * Time.Second)));
        response.resultList.add("活动结束时间:" + sdf.format(new Date(war.getEndviewTime() * Time.Second)));
        response.resultList.add("*****************************************************");
        response.resultList.add("运营配置开始时间:" + sdf.format(new Date(conf.getBase().getBeginTime() * Time.Second)));
        response.resultList.add("运营配置结束时间:" + sdf.format(new Date(conf.getBase().getEndTime() * Time.Second)));
    }

    private void testSendRoyalTestMail(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v3);
        if (user == null) {
            response.result = "没有找到用户";
            return;
        }
        String result = RoyalWarMailManager.sendTestAllMail(user.getId());
        if (Strings.isNullOrEmpty(result)) {
            response.result = "操作成功";
        } else {
            response.result = result;
        }
    }
    private void testAddRoyalScore(RequestContext context, Request request, Response response) {
        long activityId = request.v4;
        JdbcDBTool dbTool = GameStorageManager.getInstance().getCrossKingdomWarDbTool();
        String sql = "select royal_war.* from royal_war, royal_war_flag_server where royal_war.id=royal_war_flag_server.war_id and server_id=? and activity_id=?;";
        List<RoyalWar> wars = dbTool.queryList(sql, RoyalWar.class, new Object[] { ConstantConfig.server_id, activityId});
        if (wars.size() == 0) {
            response.result = "当前没有活动";
            return;
        }
        RoyalWar war = wars.get(0);
        RoyalWarActivityConf conf = RoyalWarActivityManager.instance.getActById(war.getActivityId());
        if (conf == null) {
            response.result = "当前没有匹配的运营活动，请检查GMT上活动时间";
            return;
        }
        UserInfo user = parseUserInfo(request.v3);
        if (user == null) {
            response.result = "没有找到用户";
            return;
        }
        RPCRWDebugAddScore.Request req = new RPCRWDebugAddScore.Request();
        req.score = request.v5;
        RoyalWarRouter.routeMsg(user.getId(), req);

        response.result = "请求交给中心服处理";
    }

    private void testInitRoyalWar(RequestContext context, Request request, Response response) {
        long activityId = request.v4;
        JdbcDBTool dbTool = GameStorageManager.getInstance().getCrossKingdomWarDbTool();
        String sql = "select royal_war.* from royal_war, royal_war_flag_server where royal_war.id=royal_war_flag_server.war_id and server_id=? and activity_id=?;";
        List<RoyalWar> wars = dbTool.queryList(sql, RoyalWar.class, new Object[] { ConstantConfig.server_id, activityId});
        if (wars.size() == 0) {
            response.result = "当前没有活动";
            return;
        }
        RoyalWar war = wars.get(0);
        RoyalWarActivityConf conf = RoyalWarActivityManager.instance.getActById(war.getActivityId());
        if (conf == null) {
            response.result = "当前没有匹配的运营活动，请检查GMT上活动时间";
            return;
        }
        int time = (int) (Time.startOfDay(Time.nowLong()) / Time.Second);
        RoyalWarConstantConf constantConf = ConfigManager.getInstance().getRoyalWarConstantConf();
        List<Integer> fightTime = constantConf.getFightTime();
        List<RoyalWarStageConf> stageConfs = ConfigManager.getInstance().getRoyalWarStageConfs();
        int stage1Time = stageConfs.get(0).getStageDuration();
        int stage2Time = stageConfs.get(1).getStageDuration();
        int stage3Time = stageConfs.get(2).getStageDuration();
        war.setPreviewTime(time);
        time += Time.DailyTime;
        war.setStartTime(time);
        int fight1Time = time + 3600 * 2;
        war.setFight1S1(fight1Time);
        war.setFight1S2(war.getFight1S1() + stage1Time);
        war.setFight1S3(war.getFight1S2() + stage2Time);
        war.setFight1End(war.getFight1S3() + stage3Time);
        int fight2Time = war.getFight1End() + 3600 * 2;
        war.setFight2S1(fight2Time);
        war.setFight2S2(war.getFight2S1() + stage1Time);
        war.setFight2S3(war.getFight2S2() + stage2Time);
        war.setFight2End(war.getFight2S3() + stage3Time);
        int fight3Time = war.getFight2End() + 3600 * 2;
        war.setFight3S1(fight3Time);
        war.setFight3S2(war.getFight3S1() + stage1Time);
        war.setFight3S3(war.getFight3S2() + stage2Time);
        war.setFight3End(war.getFight3S3() + stage3Time);
        time = (int) (war.getFight3End() + Time.Day / Time.Second);
        war.setEndTime(time);
        time = (int) (time + conf.getResultHours() * Time.Hour / Time.Second);
        war.setEndviewTime(time);
        war.setStatus(RoyalWarStatus.Preview);
        dbTool.update(war);
        List<RoyalWarFlagServer> flags = dbTool.findBy(RoyalWarFlagServer.class, "war_id", war.getId());
        for (RoyalWarFlagServer flag : flags) {
            flag.setPrepareMail(0);
            flag.setStart1Mail(0);
            flag.setStart2Mail(0);
            flag.setStart3Mail(0);
            flag.setFightFinish(0);
            flag.setSettle(0);
            flag.setFight1Score1(0);
            flag.setFight1Score2(0);
            flag.setFight1Score3(0);
            flag.setFight2Score1(0);
            flag.setFight2Score2(0);
            flag.setFight2Score3(0);
            flag.setFight3Score1(0);
            flag.setFight3Score2(0);
            flag.setFight3Score3(0);
            dbTool.update(flag);
        }
        dbTool.executeUpdate("delete from royal_war_army where war_id = ?", new Object[] { war.getId() });
        dbTool.executeUpdate("delete from royal_war_buff where war_id = ?", new Object[] { war.getId() });
        dbTool.executeUpdate("delete from royal_war_flag_alliance where war_id = ?", new Object[] { war.getId() });
        dbTool.executeUpdate("delete from royal_war_flag_user where war_id = ?", new Object[] { war.getId() });
        dbTool.executeUpdate("delete from royal_war_node_act where war_id = ?", new Object[] { war.getId() });
        dbTool.executeUpdate("delete from royal_war_node_city where war_id = ?", new Object[] { war.getId() });
        dbTool.executeUpdate("delete from royal_war_troop where war_id = ?", new Object[] { war.getId() });
        dbTool.executeUpdate("delete from royal_war_inspire where war_id = ?", new Object[] { war.getId() });
        dbTool.executeUpdate("delete from royal_war_user_watch where war_id = ?", new Object[] { war.getId() });
        dbTool.executeUpdate("delete from royal_war_airdrop where war_id = ?", new Object[] { war.getId() });
        dbTool.executeUpdate("delete from royal_war_join_log where war_id = ?", new Object[] { war.getId() });
        List<List<Integer>> servers = war.getServers();
        for (List<Integer> s : servers) {
            for (int sid : s) {
                JdbcDBTool serverDbTool = GameStorageManager.getInstance().getDbToolByServerId(sid);
                if (serverDbTool == null) {
                    continue;
                }
                serverDbTool.executeUpdate("delete from " + RoyalWarFirstJoin.EntryTableName + " where war_id = ?", new Object[] { war.getId() });
                serverDbTool.executeUpdate("delete from " + RoyalWarPassOut.EntryTableName, new Object[] {});
                serverDbTool.executeUpdate("delete from " + RoyalWarUserPayScore.EntryTableName + " where act_id = ?", new Object[] { activityId });
                serverDbTool.executeUpdate("delete from " + RoyalWarItemBuy.EntryTableName + " where war_id = ?", new Object[] { war.getId() });
            }
        }
        response.result = "初始化活动成功，等待几分钟后生效， 5分钟后开始第一场第一阶段, 每场结束后休战5分钟";
    }

    private void testFinishRoyalWarStatus(RequestContext context, Request request, Response response) {
        long activityId = request.v4;
        JdbcDBTool dbTool = GameStorageManager.getInstance().getCrossKingdomWarDbTool();
        String sql = "select royal_war.* from royal_war, royal_war_flag_server where royal_war.id=royal_war_flag_server.war_id and server_id=? and activity_id=?;";
        List<RoyalWar> wars = dbTool.queryList(sql, RoyalWar.class, new Object[] { ConstantConfig.server_id, activityId});
        if (wars.size() == 0) {
            response.result = "当前没有活动";
            return;
        }
        RoyalWar war = wars.get(0);
        RoyalWarActivityConf conf = RoyalWarActivityManager.instance.getActById(war.getActivityId());
        if (conf == null) {
            response.result = "当前没有匹配的运营活动，请检查GMT上活动时间";
            return;
        }
        RoyalWarStatus status = war.getStatus();
        int interval = Integer.valueOf(request.v3) * 60;
        if (interval < 60) {
            response.result = "切阶段时间长一点，给服务器点时间";
        }
        int diff = 0;
        int time = Time.nowInt() + interval;
        switch (status) {
            case Wait1:
                if (time >= war.getFight1S1()) {
                    response.result = "当前阶段结束时间比你设置的还短，就不操作了，等着";
                    return;
                }
                diff = war.getFight1S1() - time;
                break;
            case Fight1S1:
                if (time >= war.getFight1S2()) {
                    response.result = "当前阶段结束时间比你设置的还短，就不操作了，等着";
                    return;
                }
                diff = war.getFight1S2() - time;
                break;
            case Fight1S2:
                if (time >= war.getFight1S3()) {
                    response.result = "当前阶段结束时间比你设置的还短，就不操作了，等着";
                    return;
                }
                diff = war.getFight1S3() - time;
                break;
            case Fight1S3:
                if (time >= war.getFight1End()) {
                    response.result = "当前阶段结束时间比你设置的还短，就不操作了，等着";
                    return;
                }
                diff = war.getFight1End() - time;
                break;
            case Wait2:
                if (time >= war.getFight2S1()) {
                    response.result = "当前阶段结束时间比你设置的还短，就不操作了，等着";
                    return;
                }
                diff = war.getFight2S1() - time;
                break;
            case Fight2S1:
                if (time >= war.getFight2S2()) {
                    response.result = "当前阶段结束时间比你设置的还短，就不操作了，等着";
                    return;
                }
                diff = war.getFight2S2() - time;
                break;
            case Fight2S2:
                if (time >= war.getFight2S3()) {
                    response.result = "当前阶段结束时间比你设置的还短，就不操作了，等着";
                    return;
                }
                diff = war.getFight2S3() - time;
                break;
            case Fight2S3:
                if (time >= war.getFight2End()) {
                    response.result = "当前阶段结束时间比你设置的还短，就不操作了，等着";
                    return;
                }
                diff = war.getFight2End() - time;
                break;
            case Wait3:
                if (time >= war.getFight3S1()) {
                    response.result = "当前阶段结束时间比你设置的还短，就不操作了，等着";
                    return;
                }
                diff = war.getFight3S1() - time;
                break;
            case Fight3S1:
                if (time >= war.getFight3S2()) {
                    response.result = "当前阶段结束时间比你设置的还短，就不操作了，等着";
                    return;
                }
                diff = war.getFight3S2() - time;
                break;
            case Fight3S2:
                if (time >= war.getFight3S3()) {
                    response.result = "当前阶段结束时间比你设置的还短，就不操作了，等着";
                    return;
                }
                diff = war.getFight3S3() - time;
                break;
            case Fight3S3:
                if (time >= war.getFight3End()) {
                    response.result = "当前阶段结束时间比你设置的还短，就不操作了，等着";
                    return;
                }
                diff = war.getFight3End() - time;
                break;
            case Finish:
                if (time >= war.getEndviewTime()) {
                    response.result = "当前阶段结束时间比你设置的还短，就不操作了，等着";
                    return;
                }
                diff = war.getEndviewTime() - time;
                break;
            default:
        }
        LoggerService.debug("testFinishRoyalWarStatus status {} diff {} time {}", status, diff, time);
        war.setPreviewTime(war.getPreviewTime() - diff);
        war.setStartTime(war.getStartTime() - diff);
        war.setFight1S1(war.getFight1S1() - diff);
        war.setFight1S2(war.getFight1S2() - diff);
        war.setFight1S3(war.getFight1S3() - diff);
        war.setFight1End(war.getFight1End() - diff);
        war.setFight2S1(war.getFight2S1() - diff);
        war.setFight2S2(war.getFight2S2() - diff);
        war.setFight2S3(war.getFight2S3() - diff);
        war.setFight2End(war.getFight2End() - diff);
        war.setFight3S1(war.getFight3S1() - diff);
        war.setFight3S2(war.getFight3S2() - diff);
        war.setFight3S3(war.getFight3S3() - diff);
        war.setFight3End(war.getFight3End() - diff);
        war.setEndTime(war.getEndTime() - diff);
        war.setEndviewTime(war.getEndviewTime() - diff);
        dbTool.update(war);
        response.result = "设置结束时间成功，等1分钟刷新缓存";
    }

    private void testQueryUserSoldierCount(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v2);
        if (user == null) {
            response.result = request.v2 + "用户不存在";
            return;
        }
        List<String> logList = Lists.newArrayList();
        ArmyService.instance.checkRecruitSoldier(user, null, logList);
        response.resultList = logList;
    }

    private void testExpireNotificationReset(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v3);
        if (user == null) {
            response.result = "没有找到用户";
            return;
        }
        ExpireNotificationActivityConf conf = ExpireNotificationActivityManager.instance.getCurrentActConf();
        if (conf == null) {
            response.result = "没有这个活动";
            return;
        }
        UserExpireNotificationActivity expireNotificationActivity = ActivityService.instance.getUserActivityByActivityId(UserExpireNotificationActivity.class, user.getId(), conf.id());
        if (expireNotificationActivity != null) {
            expireNotificationActivity.setAchieveInfo(Maps.newHashMap());
            expireNotificationActivity.setTimesInfo(Maps.newHashMap());
            expireNotificationActivity.setCountInfo(Maps.newHashMap());
            ActivityService.instance.update(expireNotificationActivity);
            response.result = "已重置";
            return;
        }
        response.result = "玩家没有相关数据，可以直接测试";
    }

    private void testETMonsterConf(RequestContext context, Request request, Response response) {
        Map<Integer, TrailMonsterConf> mconfs = ConfigManager.getInstance().getTrailMonsterConfMap();
        for (TrailMonsterConf conf : mconfs.values()) {
            conf.randomSoldiers();
        }
        Map<Integer, TrailSoldierConf> sconfs = ConfigManager.getInstance().getTrailSoldierConfMap();
        for (TrailSoldierConf conf : sconfs.values()) {
            for (int i = 0; i < 3; i++) {
                conf.randomSoldiers(i);
            }
        }
        response.result = "操作完成";
    }

    private void testETAddBuff(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v3);
        if (user == null) {
            response.result = "没有找到用户";
            return;
        }
        EmergencyTrainingActivityConf activityConf = EmergencyTrainingActivityManager.instance.getCurrentConf();
        if (activityConf == null) {
            response.result = "活动已结束";
            return;
        }
        EmergencyTrainingActivityService.instance.testAddBuff(user, activityConf.id(), request.v4.intValue(), response);;
    }

    private void testETChoosePreference(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v3);
        if (user == null) {
            response.result = "没有找到用户";
            return;
        }
        EmergencyTrainingActivityConf activityConf = EmergencyTrainingActivityManager.instance.getCurrentConf();
        if (activityConf == null) {
            response.result = "活动已结束";
            return;
        }
        EmergencyTrainingActivityService.instance.testChoosePreference(user, activityConf.id(), request.v4.intValue(), response);
    }

    private void testETSetTaskProgress(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v2);
        if (user == null) {
            response.result = "没有找到用户";
            return;
        }
        EmergencyTrainingActivityConf activityConf = EmergencyTrainingActivityManager.instance.getCurrentConf();
        if (activityConf == null) {
            response.result = "活动已结束";
            return;
        }
        int count = request.v4.intValue();
        UserEmergencyTrainingTask tasks = EmergencyTrainingActivityService.instance.findTasks(user.getId(), activityConf.id());
        if (tasks == null) {
            response.result = "任务未初始化";
            return;
        }
        Integer taskId = tasks.getActiveTask();
        int taskType = activityConf.getTaskType(activityConf.getTaskConf(taskId).getTypeId());
        EmergencyTrainingActivityService.instance.recordTask(user.getId(), IdEnum.get(GameEnums.EmergencyTrainingTaskType.class, taskType), count);
    }

    private void testETResetData(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v2);
        if (user == null) {
            response.result = "没有找到用户";
            return;
        }
        EmergencyTrainingActivityConf activityConf = EmergencyTrainingActivityManager.instance.getCurrentConf();
        if (activityConf == null) {
            response.result = "活动已结束";
            return;
        }
        List<Object> entryObjectList = Lists.newArrayList();
        entryObjectList.add(EmergencyTrainingActivityService.instance.findUserActivity(user.getId(), activityConf.id()));
        entryObjectList.add(EmergencyTrainingActivityService.instance.findTasks(user.getId(), activityConf.id()));
        entryObjectList.add(EmergencyTrainingActivityService.instance.findMap(user.getId(), activityConf.id()));
        entryObjectList.add(EmergencyTrainingActivityService.instance.findItem(user.getId(), activityConf.id()));
        for (Integer stageId : activityConf.getStageMapIds().keySet()) {
            entryObjectList.add(EmergencyTrainingActivityService.instance.findNodes(user.getId(), activityConf.id(), stageId));
        }
        entryObjectList.add(EmergencyTrainingArmyService.instance.findEffect(user.getId(), activityConf.id()));
        entryObjectList.add(EmergencyTrainingArmyService.instance.findWarplane(user.getId(), activityConf.id()));
        entryObjectList.add(EmergencyTrainingArmyService.instance.findTitans(user.getId(), activityConf.id()));
        entryObjectList.add(EmergencyTrainingArmyService.instance.findArmy(user.getId(), activityConf.id()));
        entryObjectList.add(NoviceGuidanceStatusService.instance.getUserNoviceGuidanceStatusData(user.getId(), activityConf.id()));
        for (Object entry : entryObjectList) {
            if (entry instanceof List) {
                for (Object e : ((List) entry)) {
                    EmergencyTrainingActivityService.instance.getStorageManager().delete((EntryObject) e);
                }
            } else {
                EmergencyTrainingActivityService.instance.getStorageManager().delete((EntryObject) entry);
            }
        }
        EmergencyTrainingActivityService.instance.clearBattleReport(user.getId());
        EmergencyTrainingActivityService.instance.clearPaymentRecord(user.getId(), activityConf.id());
        response.result = "数据已删除完毕";
    }

    private void testETResetGuide(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v2);
        if (user == null) {
            response.result = "没有找到用户";
            return;
        }
        EmergencyTrainingActivityConf activityConf = EmergencyTrainingActivityManager.instance.getCurrentConf();
        if (activityConf == null) {
            response.result = "活动已结束";
            return;
        }
        UserNoviceGuidanceStatusData guide = NoviceGuidanceStatusService.instance.getUserNoviceGuidanceStatusData(user.getId(), activityConf.id());
        if (guide != null) {
            NoviceGuidanceStatusService.instance.delete(guide);
        }
        response.result = "引导标记重置完毕";
    }

    private void testETRewardEvent(RequestContext context, Request request, Response response) {
        Long activityId = request.v4;
        if (activityId == null) {
            response.result = "活动ID为空";
            return;
        }
        EmergencyTrainingActivityConf activityConf = EmergencyTrainingActivityManager.instance.getConfById(activityId);
        if (activityConf == null) {
            response.result = "活动不存在";
            return;
        }
        long delay = Time.Minute;
        LoggerService.debug("EmergencyTrainingActivityService checkActivityState. activity id {} endTime {} delay {}", activityConf.id(), 0, delay);
        ScheduleEventManager.instance.submit(new EmergencyTrainingStageMailEvent(activityConf.getBase().getId(), delay));
        response.result = "1分钟后发奖";
    }

    private void testSurpriseBoxReset(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v2);
        if (user == null) {
            response.result = "没有找到用户";
            return;
        }
        SurpriseBoxActivityConf activityConf = SurpriseBoxActivityManager.instance.getCurrentActConf();
        if (activityConf == null) {
            response.result = "活动已结束";
            return;
        }
        UserSurpriseBoxActivity activity = SurpriseBoxService.getInstance().getUserActivity(user.getId(), activityConf.id());
        activity.clearData();
        activity.setOpenGate(false);
        SurpriseBoxService.getInstance().update(activity);
        response.result = "重置完毕";
    }

    private void testGiveFlowerReset(RequestContext context, Request request, Response response) {
        FifthAnniversaryGiveFlowerConf conf = FifthAnniversaryGiveFlowerActivityManager.instance.getCurrentActConf();
        if (conf == null) {
            response.result = "没有活动";
            return;
        }
        UserInfo user = parseUserInfo(request.v2);
        if (user == null) {
            response.result = "没有找到用户";
            return;
        }
        UserFifthAnniversaryGiveFlowerActivity activity = FifthAnniversaryGiveFlowerService.instance.getUserFifthAnniversaryGiveFlowerActivity(user.getId(), conf.id());
        activity.reset();
        FifthAnniversaryGiveFlowerService.instance.update(activity);
        response.result = "重置完毕";
    }

    private void testFifaBpReset(RequestContext context, Request request, Response response) {
        FifthAnniversaryBpConf conf = FifthAnniversaryBpActivityManager.instance.getCurrentActConf();
        if (conf == null) {
            response.result = "没有活动";
            return;
        }
        UserInfo user = parseUserInfo(request.v2);
        if (user == null) {
            response.result = "没有找到用户";
            return;
        }
        UserFifthAnniversaryBpAct activity = FifthAnniversaryBpActivityService.instance.getUserFifthAnniversaryBpAct(user.getId(), conf);
        activity.reset();
        FifthAnniversaryBpActivityService.instance.updateUserFifthAnniversaryBpAct(activity);
        response.result = "重置完毕";
    }

    private void testHeroLotteryMail(RequestContext context, Request request, Response response) {
        HeroLotteryActivityConf activityConf = HeroLotteryActivityManager.instance.getCurrentConf();
        if (activityConf == null) {
            response.result = "没有活动";
            return;
        }
        UserInfo user = parseUserInfo(request.v2);
        if (user == null) {
            response.result = "没有找到用户";
            return;
        }
        HeroLotteryActivityService.instance.testMail(user.getId(), activityConf);
        response.result = "邮件已发";
    }

    private void testFifaBpMoveToNext(RequestContext context, Request request, Response response) {
        FifthAnniversaryBpConf conf = FifthAnniversaryBpActivityManager.instance.getCurrentActConf();
        if (conf == null) {
            response.result = "没有活动";
            return;
        }
        UserInfo user = parseUserInfo(request.v2);
        if (user == null) {
            response.result = "没有找到用户";
            return;
        }
        UserFifthAnniversaryBpAct activity = FifthAnniversaryBpActivityService.instance.getUserFifthAnniversaryBpAct(user.getId(), conf);
        activity.moveToNextDay();
        FifthAnniversaryBpActivityService.instance.updateUserFifthAnniversaryBpAct(activity);
        response.result = "已移动到下一天";
    }

    private void testGiveFlowerMail(RequestContext context, Request request, Response response) {
        FifthAnniversaryGiveFlowerConf conf = FifthAnniversaryGiveFlowerActivityManager.instance.getCurrentActConf();
        if (conf == null) {
            response.result = "没有活动";
            return;
        }
        GiveFlowerService.instance.sendGiveFlowerMail(conf);
        response.result = "重置完毕";
    }

    public void testHeroSkinReset(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v2);
        if (user == null) {
            response.result = "没有找到用户";
            return;
        }
        Integer skinGid = Integer.parseInt(request.v3);
        HeroSkinConf heroSkinConf = ConfigManager.getInstance().getHeroSkinConfs().get(skinGid);
        if (heroSkinConf != null) {
            HeroSkinInfo heroSkinInfo = HeroService.instance.getUserHeroSkin(user.getId(), skinGid);
            if (heroSkinInfo != null) {
                HeroService.instance.deleteHeroSkin(heroSkinInfo);
                CityService.instance.refreshUserEffects(user);
                UserStatisticService.instance.refreshHero(user);
            }
        }
        response.result = "已重置激活状态！";
    }

    public void testHeroSkin(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v2);
        if (user == null) {
            response.result = "没有找到用户";
            return;
        }
        Integer skinGid = Integer.parseInt(request.v3);
        Long rank = request.v4;
        HeroSkinConf heroSkinConf = ConfigManager.getInstance().getHeroSkinConfs().get(skinGid);
        if (heroSkinConf != null) {
            HeroSkinConf.HeroSkinRankConf rankConf = heroSkinConf.getHeroSkinRankConfs(rank.intValue());
            if (rankConf != null) {
                HeroSkinInfo heroSkinInfo = HeroService.instance.getUserHeroSkin(user.getId(), skinGid);
                if (heroSkinInfo == null) {
                    heroSkinInfo = new HeroSkinInfo();
                    heroSkinInfo.setUserId(user.getId());
                    heroSkinInfo.setHeroSkinGid(skinGid);
                    heroSkinInfo.setRank(rank.intValue());
                    HeroService.instance.create(heroSkinInfo);
                } else {
                    heroSkinInfo.setRank(rank.intValue());
                    HeroService.instance.update(heroSkinInfo);
                }
            }
        }
        response.result = "修改成功！";
    }

    private void testUnrivaledMonthlyEnhance(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v2);
        if (user == null) {
            response.result = "没有找到用户";
            return;
        }
        UnrivaledMonthlyActivityConf conf = UnrivaledMonthlyActivityManager.instance.getCurAct();
        if (conf == null) {
            response.result = "没有相关活动";
            return;
        }
        int level = Integer.valueOf(request.v3);
        UserUnrivaledMonthlyActivityCrew userCrew = UnrivaledMonthlyActivityService.instance.queryOrCreateUserUnrivaledMonthlyActivityCrew(user.getId(), conf.getId());
        userCrew.setEnhanceLevel(level);
        UnrivaledMonthlyActivityService.instance.update(userCrew);
        response.result = "修改成功";
    }

    private void testUnrivaledMonthlyLock(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v2);
        if (user == null) {
            response.result = "没有找到用户";
            return;
        }
        UnrivaledMonthlyActivityConf conf = UnrivaledMonthlyActivityManager.instance.getCurAct();
        if (conf == null) {
            response.result = "没有相关活动";
            return;
        }
        int operation = Integer.valueOf(request.v3);
        boolean unlock = operation == 1 ? false : true;
        UserUnrivaledMonthlyActivityCrew userCrew = UnrivaledMonthlyActivityService.instance.queryOrCreateUserUnrivaledMonthlyActivityCrew(user.getId(), conf.getId());
        userCrew.setHero2Unlock(unlock);
        if (!unlock) {
            userCrew.setHero2Gid(0);
        }
        UnrivaledMonthlyActivityService.instance.update(userCrew);
        response.result = "修改成功";

    }

    private void testResetPrepareAllianceSkill(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v2);
        if (user == null) {
            response.result = "没有找到用户";
            return;
        }
        if (!user.hasAlliance()) {
            response.result = "玩家没有联盟";
            return;
        }
        ExpeditionWar war = ExpeditionWarService.instance.getCurrentWar();
        if (Objects.isNull(war)) {
            response.result = "当前没有远征";
            return;
        }
        ExpeditionWarPrepareGameAlliance gameAlliance = ExpeditionWarPrepareService.instance.getExpeditionWarAlliance(user.getAllianceId(), war.getId());
        if (Objects.isNull(gameAlliance)) {
            response.result = "不需要重置！";
        } else {
            gameAlliance.setSkillUseTimeFight1(0);
            gameAlliance.setSkillUseTimeFight2(0);
            gameAlliance.setSkillUseTimeFight3(0);
            gameAlliance.setSkillNextExpireTime(0);
            ExpeditionWarPrepareService.instance.updateEntryObject(gameAlliance);
            response.result = "已重置！重新拉取数据";
        }
    }

    private void testModifyPrepareAllianceScore(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v2);
        if (user == null) {
            response.result = "没有找到用户";
            return;
        }
        if (!user.hasAlliance()) {
            response.result = "玩家没有联盟";
            return;
        }
        ExpeditionWar war = ExpeditionWarService.instance.getCurrentWar();
        if (Objects.isNull(war)) {
            response.result = "当前没有远征";
            return;
        }
        ExpeditionWarPrepareGameAlliance gameAlliance = ExpeditionWarPrepareService.instance.getExpeditionWarAlliance(user.getAllianceId(), war.getId());
        if (Objects.isNull(gameAlliance)) {
            gameAlliance = ExpeditionWarPrepareService.instance.createPrepareAlliance(user.getAllianceId(), war);
        }
        int score = request.v4.intValue();
        gameAlliance.setScore(score);
        ExpeditionWarPrepareService.instance.updateEntryObject(gameAlliance);
        response.result = "成功修改联盟备战积分，当前积分 " + score;
    }

    private void testExpeditionWarPrepareFinishTask(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v2);
        if (user == null) {
            response.result = "没有找到用户";
            return;
        }
        int taskId = request.v4.intValue();
        ExpeditionWar war = ExpeditionWarService.instance.getCurrentWar();
        if (Objects.nonNull(war)) {
            ExpeditionWarActivityConf conf = ExpeditionWarActivityManager.instance.getActById(war.getActivityId());
            if (Objects.nonNull(conf) && conf.isPrepareValid(war.getFight1()) && user.hasAlliance()) {
                ExpeditionWarPrepareGameUser gameUser = ExpeditionWarPrepareService.instance.getExpeditionWarUser(user.getId(), war.getId());
                if (Objects.isNull(gameUser)) {
                    gameUser = ExpeditionWarPrepareService.instance.createPrepareUser(user.getId(), war, conf);
                }
                boolean hasTask = false;
                for (ExpeditionWarActivityConf.PrepareTaskConf prepareTaskConf : conf.getPrepareTaskConfs()) {
                    if (prepareTaskConf.getId() == taskId) {
                        gameUser.finishTask(taskId, user.getAllianceId(), prepareTaskConf.getTargetCount());
                        ExpeditionWarPrepareService.instance.updateEntryObject(gameUser);
                        hasTask = true;
                        break;
                    }
                }
                response.result = hasTask ? "成功完成任务" : "没有这个id的任务";
            } else {
                response.result = "当前全球争霸活动的备战还未开启";
            }
        } else {
            response.result = "当前没有全球争霸活动";
        }
    }

    private void testFinishAchieve(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v2);
        if (user == null) {
            response.result = "没有找到用户";
            return;
        }
        long params1 = request.v4;
        long params2 = request.v5;
        UserAchieveService.instance.recordAch(user.getId(), GameEnums.AchieveCate.GodOfSuWar, (int)params1, (int)params2, null);
        response.result = "成功增加成就";
    }

    private void testUnrivaledMonthlyResetTutorial(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v2);
        if (user == null) {
            response.result = "没有找到用户";
            return;
        }
        UserInfoExt userInfoExt = AccountExtService.instance.findUserInfoExt(user.getId());
        if (userInfoExt == null) {
            response.result = "玩家数据错误";
            return;
        }
        userInfoExt.setUnrivaledMonthlyActivityGuide(0);
        AccountExtService.instance.update(userInfoExt);
        response.result = "已重置引导";
    }

    private void testUnrivaledMonthlyInsertRank(RequestContext context, Request request, Response response) {
        UnrivaledMonthlyActivityConf conf = UnrivaledMonthlyActivityManager.instance.getCurAct();
        if (conf == null) {
            response.result = "没有相关活动";
            return;
        }
        int count = 0;
        int score = Integer.parseInt(request.v3);
        int hero1Gid = 218103811;
        int hero3Gid = 218103828;
        int hero4Gid = 218103830;
        String[] names = request.v2.split(",");
        int userBegin = Integer.parseInt(names[0]);
        int userEnd = Integer.parseInt(names[1]);
        if (userBegin <= 0 || userEnd <= 0 || userEnd - userBegin > 1000) {
            response.result = "重新输入玩家 ";
        } else {
            for (int i = userBegin; i <= userEnd; i++) {
                UserInfo user = parseUserInfo(String.valueOf(i));
                if (user != null && user.isLocalUser()) {
                    UserUnrivaledMonthlyActivity userActivity = UnrivaledMonthlyActivityService.instance.queryUserUnrivaledMonthlyActivity(user.getId(), conf.getId());
                    if (userActivity == null) {
                        userActivity = UnrivaledMonthlyActivityService.instance.createUnrivaledMonthlyActivity(user.getId(), conf.getId());
                        userActivity.setRankScore(score);
                        UnrivaledMonthlyActivityService.instance.update(userActivity);
                        UserUnrivaledMonthlyActivityCrew userCrew = UnrivaledMonthlyActivityService.instance.queryUserUnrivaledMonthlyActivityCrew(user.getId(), conf.getId());
                        if (userCrew == null) {
                            userCrew = UnrivaledMonthlyActivityService.instance.createUnrivaledMonthlyActivityCrew(user.getId(), conf.getId());
                            userCrew.setHero1Gid(hero1Gid);
                            userCrew.setHero3Gid(hero3Gid);
                            userCrew.setHero4Gid(hero4Gid);
                        }
                        RPCUpdateUnrivaledMonthlyCrossData.Request crossRequest = new RPCUpdateUnrivaledMonthlyCrossData.Request();
                        ViewUnrivaledMonthlyActivityRank viewRank = new ViewUnrivaledMonthlyActivityRank();
                        viewRank.user = ViewService.instance.createSimplestUserInfoViewForMail(user.getId());
                        viewRank.user.commnRankScore = (long)score;
                        viewRank.crew = UnrivaledMonthlyActivityService.instance.createViewCrew(userCrew);
                        crossRequest.view = viewRank;
                        crossRequest.activityId = conf.getId();
                        crossRequest.groupId = conf.getGroupId();
                        GroupPurchasingRouter.routeToMinSvr(user.getId(), crossRequest, null);
                        count++;
                    }
                }
            }
            response.result = "成功插入数据数量 " + count;
        }
    }

    private void testUnrivaledMonthlySendMail(RequestContext context, Request request, Response response) {
        UnrivaledMonthlyActivityConf conf = UnrivaledMonthlyActivityManager.instance.getCurAct();
        if (conf == null) {
            response.result = "没有相关活动";
            return;
        }
        UnrivaledMonthlyService.instance.sendMail(conf);
        response.result = "已发邮件";
    }

    private void testUnrivaledMonthlyResetAll(RequestContext context, Request request, Response response) {
        UnrivaledMonthlyActivityConf conf = UnrivaledMonthlyActivityManager.instance.getCurAct();
        if (conf == null) {
            response.result = "没有相关活动";
            return;
        }
        JdbcDBTool gameDbtool = UnrivaledMonthlyActivityService.instance.getStorageManager().getDbTool();
        String sql = "select * from user_unrivaled_monthly_activity where activity_id = ?";
        List<UserUnrivaledMonthlyActivity> activityList = gameDbtool.getList(sql, new Object[] { conf.getId() }, UserUnrivaledMonthlyActivity.class);
        for (UserUnrivaledMonthlyActivity activity : activityList) {
            activity.setRankScore(0);
            gameDbtool.update(activity);
        }
        JdbcDBTool dbTool = GameStorageManager.getInstance().getCrossKingdomWarDbTool();
        sql = "select * from unrivaled_monthly_record where activity_id = ?";
        List<UnrivaledMonthlyRecord> records = dbTool.queryList(sql, UnrivaledMonthlyRecord.class, new Object[] { conf.getId()});
        if (records.size() > 0) {
            for (UnrivaledMonthlyRecord record : records) {
                dbTool.delete(record);
            }
            response.result = "重置记录条数： " + records.size();
            return;
        }
        response.result = "没有相关数据，无需重置";
    }

    private void testUnrivaledMonthlyReset(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v2);
        if (user == null) {
            response.result = "没有找到用户";
            return;
        }
        UnrivaledMonthlyActivityConf conf = UnrivaledMonthlyActivityManager.instance.getCurAct();
        if (conf == null) {
            response.result = "没有相关活动";
            return;
        }
        UserUnrivaledMonthlyActivity activity = UnrivaledMonthlyActivityService.instance.queryOrCreateUserUnrivaledMonthlyActivity(user.getId(), conf.getId());
        activity.setRankScore(0);
        UnrivaledMonthlyActivityService.instance.update(activity);
        JdbcDBTool dbTool = GameStorageManager.getInstance().getCrossKingdomWarDbTool();
        String sql = "select * from unrivaled_monthly_record where user_id = ? and activity_id = ?";
        List<UnrivaledMonthlyRecord> records = dbTool.queryList(sql, UnrivaledMonthlyRecord.class, new Object[] {user.getId(), conf.getId()});
        if (records.size() > 0) {
            for (UnrivaledMonthlyRecord record : records) {
                dbTool.delete(record);
            }
            response.result = "重置记录条数： " + records.size();
            return;
        }
        response.result = "没有相关数据，无需重置";
    }

    private void testUnrivaledMonthlyCount(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v2);
        if (user == null) {
            response.result = "没有找到用户";
            return;
        }
        UnrivaledMonthlyActivityConf conf = UnrivaledMonthlyActivityManager.instance.getCurAct();
        if (conf == null) {
            response.result = "没有相关活动";
            return;
        }
        UserUnrivaledMonthlyActivity activity = UnrivaledMonthlyActivityService.instance.queryOrCreateUserUnrivaledMonthlyActivity(user.getId(), conf.getId());
        activity.setBattleCount(0);
        activity.setBuyCount(0);
        UnrivaledMonthlyActivityService.instance.update(activity);
        response.result = "修改成功";
    }

    private void testWebPayLotteryDraw(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v2);
        if (user == null) {
            response.result = "没有找到用户";
            return;
        }
        WebPaymentLotteryActivityConf conf = WebPaymentLotteryActivityManager.instance.getCurrentActConf();
        if (conf == null) {
            response.result = "没有找到活动";
            return;
        }
        int ten = Integer.parseInt(request.v3);
        List<Reward> rewards = Lists.newArrayList();
        if (ten == 1) {
            rewards = WebPaymentLotteryActivityService.instance.processDraw(user, true);
        } else if (ten == 0) {
            rewards = WebPaymentLotteryActivityService.instance.processDraw(user, false);
        }
        boolean jackPot = false;
        for (Reward reward : rewards) {
            if (conf.isJackPot(reward.getId())) {
                jackPot = true;
                break;
            }
        }
        UserWebPaymentLotteryActivity activity = WebPaymentLotteryActivityService.instance.getUserWebPaymentLotteryActivity(user.getId(), conf.id());
        StringBuilder sb = new StringBuilder();
        sb.append("这次是否抽到大奖：");
        if (jackPot) {
            sb.append(" 是 ");
        } else {
            sb.append(" 否 ");
            boolean jackPotTag = activity.getDrawCount().containsKey(conf.getSpecialReward().getId());
            if (!jackPotTag) {
                sb.append(" 当前幸运值: ");
                sb.append(activity.getCurrentDrawCount() * conf.getPoint());
            }
        }
        sb.append("\n");
        int leftCount = (activity.getCurrentPurchaseScore() - activity.getCurrentDrawScore()) / conf.getDrawPerPurchase();
        sb.append("剩余次数：");
        sb.append(leftCount);
        sb.append("\n");
        sb.append("奖励数据： ");
        sb.append(rewards);
        response.result = sb.toString();
    }

    private void testWebPayLotteryAdd(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v2);
        if (user == null) {
            response.result = "没有找到用户";
            return;
        }
        WebPaymentLotteryActivityConf conf = WebPaymentLotteryActivityManager.instance.getCurrentActConf();
        if (conf == null) {
            response.result = "没有找到活动";
            return;
        }
        UserWebPaymentLotteryActivity activity = WebPaymentLotteryActivityService.instance.getUserWebPaymentLotteryActivity(user.getId(), conf.id());
        int count = Integer.parseInt(request.v3);
        if (activity != null) {
            activity.setCurrentPurchaseScore(activity.getCurrentPurchaseScore() + count * conf.getDrawPerPurchase());
            WebPaymentLotteryActivityService.instance.getStorageManager().update(activity);
        } else {
            WebPaymentLotteryActivityService.instance.createUserWebPaymentLotteryActivity(user.getId(), conf.id(), count * conf.getDrawPerPurchase());
        }
        response.result = "成功增加" + count + "次！";
    }

    private void testWebPayLotteryQuery(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v2);
        if (user == null) {
            response.result = "没有找到用户";
            return;
        }
        WebPaymentLotteryActivityConf conf = WebPaymentLotteryActivityManager.instance.getCurrentActConf();
        if (conf == null) {
            response.result = "没有找到活动";
            return;
        }
        UserWebPaymentLotteryActivity userActivity = WebPaymentLotteryActivityService.instance.getUserWebPaymentLotteryActivity(user.getId(), conf.id());
        if (userActivity == null) {
            response.result = "没有数据！";
        } else {
            int leftCount = (userActivity.getCurrentPurchaseScore() - userActivity.getCurrentDrawScore()) / conf.getDrawPerPurchase();
            boolean jackPotTag = userActivity.getDrawCount().containsKey(conf.getSpecialReward().getId());
            StringBuilder sb = new StringBuilder();
            sb.append("剩余次数：" + leftCount + " 是否已经抽中大奖： ");
            if (jackPotTag) {
                sb.append(" 是 ");
            } else {
                sb.append(" 否, 当前幸运值： ");
                sb.append(userActivity.getCurrentDrawCount() * conf.getPoint());
            }
            sb.append("\n");
            sb.append("抽奖记录：");
            List<ViewWebPaymentLottery> views = WebPaymentLotteryActivityService.instance.getUserViewLottery(user.getId());
            sb.append(views);
            response.result = sb.toString();
        }
    }

    private void testWebPayInvitation(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v2);
        if (user == null) {
            response.result = "没有找到用户";
            return;
        }
        String invitationCode = request.v3;
        WebPaymentInvitationActivityManager.instance.processInvitation(user, invitationCode);
        response.result = "请求已发送";
    }

    private void testWebPayMail(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v2);
        if (user == null) {
            response.result = "没有找到用户";
            return;
        }
        WebPaymentMonthlyActivityConf conf = WebPaymentMonthlyActivityManager.instance.getCurrentActConf();
        if (conf != null) {
            if (user.isLocalUser()) {
                WebPaymentMonthlyActivityManager.instance.processWebPay(user, true, null);
            }
        }
        response.result = "发邮件成功！";
    }

    private void testEmergencyEventRefresh(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v2);
        if (user == null) {
            response.result = "没有找到用户";
            return;
        }
        UserUnrivaledEmergencyEvent event = UserNewMiniGameService.instance.findUserUnrivaledEmergencyEvent(user.getId());
        if (event == null) {
            response.result = "玩家没有相关数据！";
            return;
        }
        int nextEmergencyEvent = 0;
        List<NewMiniGameConf> confs = ConfigManager.getInstance().getNewMiniGameEmergencyEvent();
        WorldUser worldUser = WorldUserManager.getInstance().get(user.getId());
        UserNewMiniGame miniGame = UserNewMiniGameService.instance.getUserNewMineGame(user.getId());
        Map<Integer, Integer> options = Maps.newHashMap();
        for (NewMiniGameConf conf : confs) {
            List<NewMiniGameConf.UnlockConf> unlockConfs = conf.getUnlock();
            boolean fulfill = true;
            for (NewMiniGameConf.UnlockConf unlockConf : unlockConfs) {
                if (unlockConf.getType() == GameEnums.NewMiniGameUnlockType.passSpecialLevel.id()) {
                    if (!event.getEventStatus().containsKey(unlockConf.getParam())) {
                        fulfill = false;
                        break;
                    }
                } else if (unlockConf.getType() == GameEnums.NewMiniGameUnlockType.cityReachLevel.id()) {
                    if (worldUser.getCityLevel() + 1 < unlockConf.getParam()) {
                        fulfill = false;
                        break;
                    }
                } else if (unlockConf.getType() == GameEnums.NewMiniGameUnlockType.finishBeforeLevel.id()) {
                    if (!miniGame.getFinishedTask().contains(unlockConf.getParam())) {
                        fulfill = false;
                        break;
                    }
                }
            }
            if (fulfill && !event.getEventStatus().containsKey(conf.getLevelId())) {
                options.put(conf.getLevelId(), conf.getRefreshRate());
            }
        }
        int totalWeight = 0;
        int n = 0;
        if (!options.isEmpty()) {
            totalWeight = options.values().stream().mapToInt(Integer::intValue).sum();
            Random random = new Random(Time.nowLong());
            n = random.nextInt(totalWeight);
            int weightSum = 0;
            for (Map.Entry<Integer, Integer> entry : options.entrySet()) {
                weightSum += entry.getValue();
                if (n < weightSum) {
                    nextEmergencyEvent = entry.getKey();
                    break;
                }
            }
        }
        if (nextEmergencyEvent > 0) {
            long now = Time.nowLong();
            event.setCurrentEventId(nextEmergencyEvent);
            event.setLastRefreshTime(now);
            event.setLeftCount(1);
            event.setLastCountResetTime(Time.nowLong());
            event.setRunning(false);
            UserNewMiniGameService.instance.update(event);
            response.result = "刷新成功！";
            response.resultList.add("备选刷新关卡数据：");
            response.resultList.add(JsonUtils.toString(options));
            response.resultList.add(String.format("总共数据：%d, 数据落点：%d, 最终选择：%d", totalWeight, n, nextEmergencyEvent));
        } else {
            response.result = "刷新失败！";
        }
    }

    private void testEmergencyEventFinish(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v2);
        if (user == null) {
            response.result = "没有找到用户";
            return;
        }
        Integer levelId = Integer.parseInt(request.v3);
        if (levelId == null) {
            response.result = "没有关卡数据";
            return;
        }
        Optional<NewMiniGameConf> optional = ConfigManager.getInstance().getNewMiniGameEmergencyEvent().stream().filter(c -> c.getLevelId() == levelId).findAny();
        if (!optional.isPresent()) {
            response.result = "没有这一关";
            return;
        }
        UserUnrivaledEmergencyEvent event = UserNewMiniGameService.instance.findUserUnrivaledEmergencyEvent(user.getId());
        if (event == null) {
            response.result = "玩家没有相关数据！";
            return;
        }
        Map<Integer, Integer> eventStatus = event.getEventStatus();
        eventStatus.put(levelId, GameEnums.UnrivaledEmergencyRewardStatus.CanReward.id());
        event.setEventStatus(eventStatus);
        UserNewMiniGameService.instance.update(event);
        response.result = "直接完成关卡： " + levelId;
    }

    private void testEmergencyEventNextDay(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v2);
        if (user == null) {
            response.result = "没有找到用户";
            return;
        }
        UserUnrivaledEmergencyEvent event = UserNewMiniGameService.instance.findUserUnrivaledEmergencyEvent(user.getId());
        if (event == null) {
            response.result = "玩家没有相关数据！";
            return;
        }
        int resetLeftCount = ConfigManager.getInstance().getUnrivaledGlobalConf().getRadioQuestTimesReset();
        event.setLastRefreshTime(event.getLastRefreshTime() - Time.Day);
        event.setCurrentEventId(0);
        event.setLeftCount(resetLeftCount);
        event.setLastCountResetTime(Time.nowLong());
        event.setRunning(false);
        UserNewMiniGameService.instance.update(event);
        response.result = "测试跳到了下一天！重新打开界面";
    }

    private void testEmergencyEventReset(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v2);
        if (user == null) {
            response.result = "没有找到用户";
            return;
        }
        int resetLeftCount = ConfigManager.getInstance().getUnrivaledGlobalConf().getRadioQuestTimesReset();
        UserUnrivaledEmergencyEvent event = UserNewMiniGameService.instance.findUserUnrivaledEmergencyEvent(user.getId());
        if (event == null) {
            response.result = "玩家没有相关数据！";
            return;
        }
        event.setCurrentEventId(0);
        event.setEventStatus(Maps.newHashMap());
        event.setEventAccumulateRewardStatus(Sets.newHashSet());
        event.setLastRefreshTime(0);
        event.setLastCountResetTime(Time.nowLong());
        event.setLeftCount(resetLeftCount);
        event.setRunning(false);
        UserNewMiniGameService.instance.update(event);
        response.result = "成功重置所有数据";
    }

    private void testEmergencyEventAddCount(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v2);
        if (user == null) {
            response.result = "没有找到用户";
            return;
        }
        Integer count = Integer.parseInt(request.v3);
        if (count == null || count <= 0) {
            response.result = "次数要大于0";
            return;
        }
        UserUnrivaledEmergencyEvent event = UserNewMiniGameService.instance.findUserUnrivaledEmergencyEvent(user.getId());
        event.setLeftCount(count);
        event.setLastCountResetTime(Time.nowLong());
        UserNewMiniGameService.instance.update(event);
        response.result = "成功修改成" + count + "次";
    }

    private void testEmergencyEvent(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v2);
        if (user == null) {
            response.result = "没有找到用户";
            return;
        }
        Integer levelId = Integer.parseInt(request.v3);
        if (levelId == null) {
            response.result = "没有关卡数据";
            return;
        }
        Optional<NewMiniGameConf> optional = ConfigManager.getInstance().getNewMiniGameEmergencyEvent().stream().filter(c -> c.getLevelId() == levelId).findAny();
        if (!optional.isPresent()) {
            response.result = "没有这一关";
            return;
        }
        UserUnrivaledEmergencyEvent event = UserNewMiniGameService.instance.findUserUnrivaledEmergencyEvent(user.getId());
        event.setCurrentEventId(levelId);
        event.setLastRefreshTime(Time.nowLong());
        UserNewMiniGameService.instance.update(event);
        response.result = "当前关卡切换到" + levelId;
    }

     private void testExpeditionWarCreateData(RequestContext context, Request request, Response response) {
        ExpeditionWar war = ExpeditionWarService.instance.getCurrentWar();
        if (war == null) {
            response.result = "没有这个活动！";
            return;
        }
        int type = Integer.parseInt(request.v2);
        Random r = new Random();
        JdbcDBTool dbTool = ExpeditionWarDbToolManager.instance.getReadDbTool();
        List<Map> ids = GameStorageManager.getInstance().getDbTool().getList("select id from user_info limit 200", new Object[] {});
        if (type == 4) {
            List<ExpeditionWarFlagSeason> sortedSeasons = dbTool.queryList("select * from " + ExpeditionWarFlagSeason.EntryTableName + " where server_id=" + ConstantConfig.server_id
                    + " order by season_idx desc", ExpeditionWarFlagSeason.class, new Object[] {});
            if (!sortedSeasons.isEmpty()) {
                ExpeditionWarFlagSeason lastSeason = sortedSeasons.get(0);
                for (Map id : ids) {
                    long userId = ((Number)id.get("id")).longValue();
                    ExpeditionUserInfo userInfo = ExpeditionWarDbToolManager.instance.getReadDbTool().get(ExpeditionUserInfo.class, userId);
                    if (userInfo == null) {
                        ViewLegendUserInfo viewInfo = LegendWarService.instance.createLegendUserInfo(userId);
                        if (viewInfo != null) {
                            userInfo = new ExpeditionUserInfo();
                            userInfo.fill(viewInfo);
                            ExpeditionWarDbToolManager.instance.getWriteDbTool().save(userInfo);
                        }
                    }

                    List<ExpeditionWarFlagUser> flagUser = dbTool.queryList("select * from " + ExpeditionWarFlagUser.EntryTableName + " where user_id=?", ExpeditionWarFlagUser.class, new Object[] {
                            userId });
                    ExpeditionWarFlagUser currentUser = null;
                    for (ExpeditionWarFlagUser user : flagUser) {
                        if (user.getActivityId() == lastSeason.getActivityId() && lastSeason.getSeasonIdx() == user.getSeasonIdx()) {
                            currentUser = user;
                        }
                    }
                    if (currentUser == null) {
                        ExpeditionWarFlagUser flag = new ExpeditionWarFlagUser();
                        flag.setUserId(userId);
                        flag.setWarId(war.getId());
                        flag.setActivityId(lastSeason.getActivityId());
                        flag.setServerId(userInfo.getServerId());
                        flag.setSeasonIdx(lastSeason.getSeasonIdx());
                        flag.setLoopIdx(war.getLoopIdx());
                        flag.setWarType(war.getWarType());
                        switch (war.getWarStatus()) {
                            case Fight1:
                                flag.setScore1(r.nextInt(10) + 1);
                                break;
                            case Fight2:
                                flag.setScore2(r.nextInt(10) + 1);
                                break;
                            case Fight3:
                                flag.setScore3(r.nextInt(10) + 1);
                                break;
                        }
                        ExpeditionWarDbToolManager.instance.getWriteDbTool().save(flag);
                    }
                }
            }
        } else if (type == 9) {
            for (Map id : ids) {
                long userId = ((Number)id.get("id")).longValue();
                ExpeditionUserInfo userInfo = ExpeditionWarDbToolManager.instance.getReadDbTool().get(ExpeditionUserInfo.class, userId);
                if (userInfo == null) {
                    ViewLegendUserInfo viewInfo = LegendWarService.instance.createLegendUserInfo(userId);
                    if (viewInfo != null) {
                        userInfo = new ExpeditionUserInfo();
                        userInfo.fill(viewInfo);
                        ExpeditionWarDbToolManager.instance.getWriteDbTool().save(userInfo);
                    }
                }

                List<ExpeditionWarFlagUser> flagUser = dbTool.queryList("select * from " + ExpeditionWarFlagUser.EntryTableName + " where user_id=?", ExpeditionWarFlagUser.class, new Object[] {
                        userId });
                ExpeditionWarFlagUser currentUser = null;
                for (ExpeditionWarFlagUser user : flagUser) {
                    if (user.getWarId() == war.getId()) {
                        currentUser = user;
                    }
                }
                if (currentUser == null) {
                    ExpeditionWarFlagUser flag = new ExpeditionWarFlagUser();
                    flag.setUserId(userId);
                    flag.setWarId(war.getId());
                    flag.setActivityId(war.getActivityId());
                    flag.setServerId(userInfo.getServerId());
                    flag.setSeasonIdx(war.getSeasonIdx());
                    flag.setLoopIdx(war.getLoopIdx());
                    flag.setWarType(war.getWarType());
                    switch (war.getWarStatus()) {
                        case Fight1:
                            flag.setScore1(r.nextInt(10) + 1);
                            break;
                        case Fight2:
                            flag.setScore2(r.nextInt(10) + 1);
                            break;
                        case Fight3:
                            flag.setScore3(r.nextInt(10) + 1);
                            break;
                    }
                    ExpeditionWarDbToolManager.instance.getWriteDbTool().save(flag);
                }
            }
        }

        response.result = "成功加入！";
    }

    private void testETNodeBuff(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v2);
        if (user == null) {
            response.result = "没有找到用户";
            return;
        }
        EmergencyTrainingActivityConf activityConf = EmergencyTrainingActivityManager.instance.getCurrentConf();
        if (activityConf == null) {
            response.result = "活动已结束";
            return;
        }
        // 成长偏好
        int preferBuffGroupId = request.v4.intValue();
        int preference = request.v5.intValue();
        TrailBuffConf conf = ConfigManager.getInstance().getTrailBuffConfMap().get(preferBuffGroupId);
        int buffId = conf.getRandomBuff(preference - 1);
        List<Integer> existId = Lists.newArrayList(buffId);
        List<Integer> showIds = Lists.newArrayList();
        int[] rank = {0, 4};
        for (int i = 0; i < rank.length; i++) {
            int showId = conf.getRandomBuff(preference - 1, existId, rank[i]);
            existId.add(showId);
            showIds.add(showId);
        }
        response.result = "userId=" + user.getId() + ", dataGid=" + preferBuffGroupId + ", buffGroupId=" + buffId + ", 另外两个BuffGroupId=" + GameUtility.convertListToString(showIds);
    }

    private void testETUnlockNodes(RequestContext context, Request request, Response response) {
        UserInfo user = parseUserInfo(request.v2);
        if (user == null) {
            response.result = "没有找到用户";
            return;
        }
        EmergencyTrainingActivityConf activityConf = EmergencyTrainingActivityManager.instance.getCurrentConf();
        if (activityConf == null) {
            response.result = "活动已结束";
            return;
        }
        int stage = request.v4.intValue();
        boolean finish = request.v5.equals(1L);
        ETGraphConf graphConf = ETGraphConfManager.instance.getGraphConfMap().get(stage);
        if (graphConf == null) {
            response.result = "地图ID:" + stage + "没有配置";
            return;
        }
        List<UserEmergencyTrainingNode> nodes = EmergencyTrainingActivityService.instance.findNodes(user.getId(), activityConf.id(), stage);
        List<Integer> nodeIds = Lists.newArrayList();
        int openCount = 0;
        for (UserEmergencyTrainingNode node : nodes) {
            if (++openCount > graphConf.getGraphs().size()) {
                break;
            }
            ETNodeConf etNodeConf = graphConf.getGraphs().get(node.getNodeId());
            if (etNodeConf.isEnd()) {
                if (finish) {
                    UserEmergencyTrainingMap map = EmergencyTrainingActivityService.instance.findMap(user.getId(), activityConf.id());
                    map.setLastNodeId(node.getNodeId());
                    map.setLastMapId(node.getStageId());
                    if (map.getMapStatus().size() < 5) {
                        int stageId = node.getStageId();
                        map.openMap(stageId + 1);
                    }
                    EmergencyTrainingActivityService.instance.passStage(node.getUserId(), node.getStageId());
                    EmergencyTrainingActivityService.instance.update(map);
                } else{
                    continue;
                }
            }
            node.setPass(true);
            EmergencyTrainingActivityService.instance.update(node);
            nodeIds.add(node.getNodeId());
        }
        response.result = "节点[" + GameUtility.convertListToString(nodeIds) + "]已通关("+ nodeIds.size() + "/" + nodes.size() +")";
    }
    
    
    private void testGenerateBattleData(Request request, Response response) throws IOException {
    	String battleDataPath = "conf/BattleData.txt";
    	String str = "";
    	 try (FileInputStream fis = new FileInputStream(battleDataPath)) {
             // 获取文件大小
             long fileSize = fis.available();

             // 创建byte数组来存储文件内容
             byte[] data = new byte[(int) fileSize];

             // 读取文件内容到byte数组
             fis.read(data);

             BASE64Encoder encoder = new BASE64Encoder();
             str = encoder.encode(data);
             
         } catch (IOException e) {
             e.printStackTrace();
         }
    	
        response.result = str;

    }

    private void testBreakIterator(RequestContext context, Request request, Response response) {
        TopicHot10Manager.instance.testBreakIterator();
        response.result = "test BreakIterator";
    }

    private void checkPaymentPackage(RequestContext context, Request request, Response response) {
        Map<String, PackagePaymentConf> packagePaymentMap = PaymentConfManager.instance.getPackagePaymentConfMap();
        for (PackagePaymentConf conf : packagePaymentMap.values()) {
            if (conf.getCastleLevel() != null) {
                if (conf.getCastleLevel()[1] != 45) {
                    response.resultList.add("PackagePaymentConf castle level error, activity "+conf.getActivityId()+", subIndex "+conf.getSubIndex()+", level "+conf.getCastleLevel()[0] + "-"+conf.getCastleLevel()[1]);
                }
            }
        }
    }
}
