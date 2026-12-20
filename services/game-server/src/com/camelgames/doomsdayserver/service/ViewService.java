package com.camelgames.doomsdayserver.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.camelgames.doomsdayserver.AK;
import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.AllianceOfficer;
import com.camelgames.doomsdayserver.GameEnums.BattleReportShareType;
import com.camelgames.doomsdayserver.GameEnums.CityBattleRole;
import com.camelgames.doomsdayserver.GameEnums.FighterSkillType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameEnums.HeroType;
import com.camelgames.doomsdayserver.GameEnums.KingdomWarStatus;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameEnums.MarchType;
import com.camelgames.doomsdayserver.GameEnums.PetStatus;
import com.camelgames.doomsdayserver.GameEnums.RankInfoType;
import com.camelgames.doomsdayserver.GameEnums.SimWhiteUserType;
import com.camelgames.doomsdayserver.GameEnums.SkillStatus;
import com.camelgames.doomsdayserver.GameEnums.TaskStatus;
import com.camelgames.doomsdayserver.GameEnums.TitanStatus;
import com.camelgames.doomsdayserver.GameEnums.TroopStatus;
import com.camelgames.doomsdayserver.GameEnums.ViewChatType;
import com.camelgames.doomsdayserver.GameEnums.ZombiePetSkillStatus;
import com.camelgames.doomsdayserver.GameEnums.ZombiePetSkillType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.GeoIp;
import com.camelgames.doomsdayserver.Rect;
import com.camelgames.doomsdayserver.ServerEnums.ReviewPopAction;
import com.camelgames.doomsdayserver.battlechat.BattleChatService;
import com.camelgames.doomsdayserver.bean.AcademyTech;
import com.camelgames.doomsdayserver.bean.AllianceBossNpcInfo;
import com.camelgames.doomsdayserver.bean.AllianceBuildingInfo;
import com.camelgames.doomsdayserver.bean.AllianceDailyBossProgress;
import com.camelgames.doomsdayserver.bean.AllianceGroup;
import com.camelgames.doomsdayserver.bean.AllianceHelpRequest;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.AllianceLogItem;
import com.camelgames.doomsdayserver.bean.AllianceMember;
import com.camelgames.doomsdayserver.bean.AllianceRelationRequest;
import com.camelgames.doomsdayserver.bean.AllianceTaxLog;
import com.camelgames.doomsdayserver.bean.Armament;
import com.camelgames.doomsdayserver.bean.ArmamentAchievement;
import com.camelgames.doomsdayserver.bean.ArmamentSkill;
import com.camelgames.doomsdayserver.bean.ArmamentSlot;
import com.camelgames.doomsdayserver.bean.AutomaticKillMonster;
import com.camelgames.doomsdayserver.bean.BattleReport;
import com.camelgames.doomsdayserver.bean.Building;
import com.camelgames.doomsdayserver.bean.CityBuff;
import com.camelgames.doomsdayserver.bean.Fighter;
import com.camelgames.doomsdayserver.bean.FighterSkill;
import com.camelgames.doomsdayserver.bean.FighterSkin;
import com.camelgames.doomsdayserver.bean.GlobalBanUser;
import com.camelgames.doomsdayserver.bean.HeroActiveSkill;
import com.camelgames.doomsdayserver.bean.HeroInfo;
import com.camelgames.doomsdayserver.bean.HeroOfficer;
import com.camelgames.doomsdayserver.bean.HeroRecruit;
import com.camelgames.doomsdayserver.bean.HeroSkillInfo;
import com.camelgames.doomsdayserver.bean.HeroSkinInfo;
import com.camelgames.doomsdayserver.bean.OnlineReward;
import com.camelgames.doomsdayserver.bean.Pet;
import com.camelgames.doomsdayserver.bean.PetSkill;
import com.camelgames.doomsdayserver.bean.SpaceWarHospital;
import com.camelgames.doomsdayserver.bean.Titan;
import com.camelgames.doomsdayserver.bean.TitanEquip;
import com.camelgames.doomsdayserver.bean.TitanEquipPart;
import com.camelgames.doomsdayserver.bean.TitanEquipSkill;
import com.camelgames.doomsdayserver.bean.TitanSkill;
import com.camelgames.doomsdayserver.bean.TitanSkin;
import com.camelgames.doomsdayserver.bean.TkWarItem;
import com.camelgames.doomsdayserver.bean.TroopInfo;
import com.camelgames.doomsdayserver.bean.TutorialInfo;
import com.camelgames.doomsdayserver.bean.UserBattleStatistic;
import com.camelgames.doomsdayserver.bean.UserBindGiftcard;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserInfoExt;
import com.camelgames.doomsdayserver.bean.UserPowerStatistic;
import com.camelgames.doomsdayserver.bean.UserPveInfo;
import com.camelgames.doomsdayserver.bean.UserReviewPop;
import com.camelgames.doomsdayserver.bean.UserSkill;
import com.camelgames.doomsdayserver.bean.UserSwitch;
import com.camelgames.doomsdayserver.bean.UserTag;
import com.camelgames.doomsdayserver.bean.UserTask;
import com.camelgames.doomsdayserver.bean.UserVip;
import com.camelgames.doomsdayserver.bean.ValleyWarItem;
import com.camelgames.doomsdayserver.bean.WallInfo;
import com.camelgames.doomsdayserver.bean.ZombiePet;
import com.camelgames.doomsdayserver.bean.ZombiePetHospital;
import com.camelgames.doomsdayserver.bean.ZombiePetSkill;
import com.camelgames.doomsdayserver.bean.activity.common.ActivityMonsterConf;
import com.camelgames.doomsdayserver.bean.activity.common.Npc6ActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.VisitNpcActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.WaterMonsterActivityConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserActivityMonster;
import com.camelgames.doomsdayserver.bean.activity.user.UserNpc6Activity;
import com.camelgames.doomsdayserver.bean.activity.user.UserVisitNpcActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserWaterMonsterActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserWorldBossActivity;
import com.camelgames.doomsdayserver.bean.allibattle.AlliBattleSpy;
import com.camelgames.doomsdayserver.bean.alliraid.AlliPveNpcTroopExtra;
import com.camelgames.doomsdayserver.bean.alliraid.AlliPveTroopInfo;
import com.camelgames.doomsdayserver.bean.alliraid.AllianceRaidArmy;
import com.camelgames.doomsdayserver.bean.chat.AllianceChat;
import com.camelgames.doomsdayserver.bean.chat.AllianceMarchSpeedPackage;
import com.camelgames.doomsdayserver.bean.chat.AllianceRedPackage;
import com.camelgames.doomsdayserver.bean.chat.AllianceShare;
import com.camelgames.doomsdayserver.bean.chat.KingdomPresidentPackage;
import com.camelgames.doomsdayserver.bean.chat.TopicInfo;
import com.camelgames.doomsdayserver.bean.items.ItemInfo;
import com.camelgames.doomsdayserver.bean.kingdomwar.KingdomBuff;
import com.camelgames.doomsdayserver.bean.kingdomwar.KingdomInfo;
import com.camelgames.doomsdayserver.bean.kingdomwar.KingdomMember;
import com.camelgames.doomsdayserver.bean.mail.CrossMineBattleMail;
import com.camelgames.doomsdayserver.bean.mail.PvpMail;
import com.camelgames.doomsdayserver.bean.mail.PvpUser;
import com.camelgames.doomsdayserver.bean.mail.SpyActiveMail;
import com.camelgames.doomsdayserver.bean.trans.AllianceChatText;
import com.camelgames.doomsdayserver.bean.trans.TopicCommentText;
import com.camelgames.doomsdayserver.bean.trans.TopicContentText;
import com.camelgames.doomsdayserver.bean.trans.TransBasic;
import com.camelgames.doomsdayserver.configs.AllianceBuildingConfManager;
import com.camelgames.doomsdayserver.configs.CityPvpBuffConf;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.CrossMilitaryRankConf;
import com.camelgames.doomsdayserver.configs.CrossMineGlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.HeroSkinConf;
import com.camelgames.doomsdayserver.configs.IntervalConfManager;
import com.camelgames.doomsdayserver.configs.NpcConf;
import com.camelgames.doomsdayserver.configs.NpcConfManager;
import com.camelgames.doomsdayserver.configs.ResourceMineManager;
import com.camelgames.doomsdayserver.configs.TechEffectType;
import com.camelgames.doomsdayserver.configs.TitanConfManager;
import com.camelgames.doomsdayserver.configs.UserTaskConf;
import com.camelgames.doomsdayserver.configs.UserTaskConfManager;
import com.camelgames.doomsdayserver.configs.WarriorConf;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.configs.ZombiePetCollectConf;
import com.camelgames.doomsdayserver.configs.ZombiePetConf;
import com.camelgames.doomsdayserver.configs.ZombiePetConf.ZombiePetHealthLevelConf;
import com.camelgames.doomsdayserver.cross.AlliBattleDataManager;
import com.camelgames.doomsdayserver.cross.bean.CrossStarAlliRank;
import com.camelgames.doomsdayserver.cross.bean.CrossStarUserRank;
import com.camelgames.doomsdayserver.cross.bean.CrossUser;
import com.camelgames.doomsdayserver.cross.service.CrossWarDeclareService;
import com.camelgames.doomsdayserver.crosskingdomwar.CrossKingdomWarChatManager;
import com.camelgames.doomsdayserver.crosskingdomwar.CrossKingdomWarDataManager;
import com.camelgames.doomsdayserver.crosskingdomwar.CrossKingdomWarService;
import com.camelgames.doomsdayserver.crosskingdomwar.bean.CrossKingdomWar;
import com.camelgames.doomsdayserver.crossmine.CrossMineLocalService;
import com.camelgames.doomsdayserver.crossmine.bean.CrossMineLocalUser;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionWarService;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWar;
import com.camelgames.doomsdayserver.googlecloudtranslate.CamelCloudTranslator;
import com.camelgames.doomsdayserver.legendwar.LegendWarService;
import com.camelgames.doomsdayserver.legendwar.bean.LegendWar;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.messagepack.messages.activity.CycleGroupActivityConfMessage;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleRetreatUser;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleTroopData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCAcceptAllianceHelp;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCAddMarchingTroop;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCDeleteMarchingTroop;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCExecute;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetBattleResult;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetReviewPopType;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCLogin;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCRetreatBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSendQuickFightBattleResult;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSetAllianceLanguage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSync;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSyncMapData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUpdateSpeedUpAllianceBattleTroop;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCVoidResponse;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCUpdateAlliBattleUserData;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliBattleCommand;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliance;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAllianceChatExt;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAllianceGroup;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAllianceNPC;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAllianceRelationRequest;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAllianceTreasureRank;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewArmament;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewArmamentAchevement;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewArmamentSkill;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewArmamentSlot;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewArmy;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewBattleReportShare;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewBuilding;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewCKChat;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewCatchFishRank;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewChat;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewCityBuff;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewCrossKingdomWarStatus;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewDecorateBuildingShare;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewDismissEnemyRally;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewEWPrepareSkillChat;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewEquip;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewFighter;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewFighterSkill;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewFighterSkin;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewHelpRequest;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewHero;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewHeroActiveSkill;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewHeroOfficer;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewHeroSkill;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewHeroSkin;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewHeroSuperAttribute;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewItem;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewKingdomUser;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailAlliSkillActivateExt;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailBattleUser;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMapCity;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMapData;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMapDefenceTroop;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMapMarchTroop;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMapNode;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewPet;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewPetSkill;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewPortalLine;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewRallyTroop;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewReinforceTroop;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewReviewPop;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewShareFighter;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewShareGiveFlower;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewShareHero;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSharePos;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewShareTitan;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewShareTitanSkin;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewShareUnrivaledMonthly;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewShareUraniumWishCard;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSkill;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSpaceWarHospital;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSummonMonster;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTask;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTaxLog;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTitan;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTitanEquip;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTitanEquipPart;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTitanEquipSkill;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTitanSkill;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTitanSkin;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTopic;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTopicComment;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTroop;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewUser;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewUserBattleStat;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewUserPowerStat;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewUserTag;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewWallInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewWatcher;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewZombieHospital;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewZombiePet;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewZombiePetSkill;
import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ViewAlliBattleTroop;
import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ViewAlliBattleUpdataUserData;
import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ViewAlliBattleUser;
import com.camelgames.doomsdayserver.messagepack.messages.view.blackfriday.ViewShareBigHit;
import com.camelgames.doomsdayserver.messagepack.messages.view.teamracing.ViewShareTeam;
import com.camelgames.doomsdayserver.raid.AllianceRaidService;
import com.camelgames.doomsdayserver.raid.MilitaryManager;
import com.camelgames.doomsdayserver.raid.manager.AllianceRaidUserManager;
import com.camelgames.doomsdayserver.royalwar.RoyalWarService;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalWar;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.schedule.DeleteInvalidCityNodeEvent;
import com.camelgames.doomsdayserver.service.activity.ActivityConfManager;
import com.camelgames.doomsdayserver.service.activity.ActivityMonsterManager;
import com.camelgames.doomsdayserver.service.activity.ActivityService;
import com.camelgames.doomsdayserver.service.activity.common.AllianceBountyActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.AllianceRechargeActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.AnniversaryCakeActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.ArtifactBossActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.AuctionActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.BuildActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.CastleUpgradeActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.CatchFishActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.ChristmasGiftActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.CollectHeroActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.CommonPopPanelActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.CommunityActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.CrossLabaActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.DecorateChrisTreeActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.EmergencyTrainingActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.ExpeditionWarActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.ExpireNotificationActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.FeedBoxActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.FestivalOrnamentActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.FifthAnniversaryBpActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.FifthAnniversaryGiveFlowerActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.FirstPayActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.FollowCamelActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.FourthAnniversaryAnnalsActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.FourthAnniversaryBpActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.GroupPurchasingActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.HeroLotteryActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.HotSaleManager;
import com.camelgames.doomsdayserver.service.activity.common.InCityWarActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.LegendWarActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.LuckyDrawActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.MainCityBPActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.MonopolyManager;
import com.camelgames.doomsdayserver.service.activity.common.NewBattlePassActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.NewLotteryActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.Npc6ActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.OpenFundActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.OpenServerActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.OpenWishActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.PopPanelActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.PopPanelSuitActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.RealmExciteActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.RealmTaskActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.RoyalWarActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.SlaughterCarnivalActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.SuperCarnivalActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.SuperCarnivalIndependentActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.SuperCycleActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.SuperCycleTextActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.SurpriseBoxActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.SurpriseBoxNewActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.SurveyQueAnsActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.SurvivalWarActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.ThirdAnniversaryActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.UnrivaledMonthlyActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.UpdateVersionActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.UraniumWishCardActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.ValleyWarActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.VisitNpcActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.WaterMonsterActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.WorldBossActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.WorldBossNewActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.actcollectionfornewuser.AcClActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.actcollectionfornewuser.AcCumuLoginActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.actcollectionfornewuser.ActCollectionActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.blackfriday.BigHitActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.blackfriday.ConnectLineActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.blackfriday.CumuLoginActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.cumulativelogin.CumulativeLoginActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.dungeonexplorer.DungeonExplorerActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.teamracing.TeamRacingActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.threekingdom.ThreeKingdomActivityManager;
import com.camelgames.doomsdayserver.service.activity.cycle.CycleGroupRankActManager;
import com.camelgames.doomsdayserver.service.alliance.AllianceBossService;
import com.camelgames.doomsdayserver.service.alliance.AllianceBuildingService;
import com.camelgames.doomsdayserver.service.alliance.AllianceHelpService;
import com.camelgames.doomsdayserver.service.alliance.AllianceMissionService;
import com.camelgames.doomsdayserver.service.alliance.AllianceRallyService;
import com.camelgames.doomsdayserver.service.alliance.AllianceRelationRequestService;
import com.camelgames.doomsdayserver.service.alliance.AllianceRelationService;
import com.camelgames.doomsdayserver.service.alliance.AllianceRequestService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.service.alliance.AllianceTaskService;
import com.camelgames.doomsdayserver.service.alliance.AllianceTechService;
import com.camelgames.doomsdayserver.service.battle.BattleService;
import com.camelgames.doomsdayserver.service.battle.NpcService;
import com.camelgames.doomsdayserver.service.citywar.ViceCityWarService;
import com.camelgames.doomsdayserver.service.items.ItemService;
import com.camelgames.doomsdayserver.service.kingdomwar.KingdomBuffService;
import com.camelgames.doomsdayserver.service.kingdomwar.KingdomService;
import com.camelgames.doomsdayserver.service.kingdomwar.KingdomWarService;
import com.camelgames.doomsdayserver.service.minigame.UserMiniGameService;
import com.camelgames.doomsdayserver.service.newminigame.UserNewMiniGameService;
import com.camelgames.doomsdayserver.service.rank.RankUnit;
import com.camelgames.doomsdayserver.service.safecode.UserSafeCodeService;
import com.camelgames.doomsdayserver.service.skills.SkillService;
import com.camelgames.doomsdayserver.spacewar.SpaceWarDataManager;
import com.camelgames.doomsdayserver.spacewar.SpaceWarService;
import com.camelgames.doomsdayserver.spacewar.bean.SpaceWar;
import com.camelgames.doomsdayserver.supercarnival.SuperCarnivalHospitalService;
import com.camelgames.doomsdayserver.supercarnival.SuperCarnivalService;
import com.camelgames.doomsdayserver.survivalwar.SurvivalWarService;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWar;
import com.camelgames.doomsdayserver.threekingdom.ThreeKingdomService;
import com.camelgames.doomsdayserver.threekingdom.views.ViewTkWarItem;
import com.camelgames.doomsdayserver.trans.TranslateEvent;
import com.camelgames.doomsdayserver.trans.TranslateManager;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.utils.StringUtil;
import com.camelgames.doomsdayserver.valleywar.ValleyWarService;
import com.camelgames.doomsdayserver.valleywar.view.ViewValleyWarItem;
import com.camelgames.doomsdayserver.world.ActivityNPCNode;
import com.camelgames.doomsdayserver.world.AlliAltarNode;
import com.camelgames.doomsdayserver.world.AllianceBattleManager;
import com.camelgames.doomsdayserver.world.AllianceCarnivalCityNode;
import com.camelgames.doomsdayserver.world.AllianceFlagNode;
import com.camelgames.doomsdayserver.world.AllianceMapNode;
import com.camelgames.doomsdayserver.world.ArtifactBossNode;
import com.camelgames.doomsdayserver.world.BadWordManager;
import com.camelgames.doomsdayserver.world.Battle;
import com.camelgames.doomsdayserver.world.BlackListManager;
import com.camelgames.doomsdayserver.world.BuffBuildingNode;
import com.camelgames.doomsdayserver.world.CityNode;
import com.camelgames.doomsdayserver.world.HalloweenNode;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.MapZone;
import com.camelgames.doomsdayserver.world.MarchingTroop;
import com.camelgames.doomsdayserver.world.MarchingTroopManager;
import com.camelgames.doomsdayserver.world.Npc6Node;
import com.camelgames.doomsdayserver.world.NpcNode;
import com.camelgames.doomsdayserver.world.PortalLine;
import com.camelgames.doomsdayserver.world.PveChapterNode;
import com.camelgames.doomsdayserver.world.RankingManager;
import com.camelgames.doomsdayserver.world.ResourceNode;
import com.camelgames.doomsdayserver.world.SummonMonsterNode;
import com.camelgames.doomsdayserver.world.TerritoryManager;
import com.camelgames.doomsdayserver.world.TopicFollowerManager;
import com.camelgames.doomsdayserver.world.TowerManager;
import com.camelgames.doomsdayserver.world.TreasureNode;
import com.camelgames.doomsdayserver.world.WaterMonsterNode;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceBossNpc;
import com.camelgames.doomsdayserver.world.WorldAllianceBossNpcManager;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.doomsdayserver.world.WorldBattleManager;
import com.camelgames.doomsdayserver.world.WorldBossNode;
import com.camelgames.doomsdayserver.world.WorldMapManager;
import com.camelgames.doomsdayserver.world.WorldMapRegionManager;
import com.camelgames.doomsdayserver.world.WorldMessageManager;
import com.camelgames.doomsdayserver.world.WorldStage;
import com.camelgames.doomsdayserver.world.WorldStageManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.tools.FileUtils;
import com.camelgames.tools.Time;
import com.camelgames.tools.checkout.Base64;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.primitives.Ints;
import org.apache.commons.lang.StringUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

public class ViewService {
    public static ViewService instance;

    public ViewService() {
        instance = this;
    }

    /**
     * 给其他人看的ViewUserSimple, 主要是为了解决createSimplestUserInfoView的性能问题
     * 这个类的实现中不要有任何数据库操作或者不必要的信息
     * 
     * @param userId
     * @return
     */
    public ViewUserSimple createUserInfoViewByOthers(long userId) {
        if (userId == UserInfo.NO_USER || userId == UserInfo.NPC_USER || userId == UserInfo.ADMIN_USER) {
            return null;
        }
        WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
        if (user == null)
            return null;
        ViewUserSimple message = new ViewUserSimple();
        message.id = user.getId();
        message.icon = user.getSystemIcon();
        message.customIcon = user.getCustomIcon();
        message.level = user.getLevel();
        message.name = user.getName();
        message.cityLevel = CityService.instance.getCityLevel(user.getId());
        if (user.hasAlliance()) {
            WorldAlliance alliance = WorldAllianceManager.getInstance().getAllianceRead(user.getAllianceId());
            if (alliance != null) {
                message.allianceId = alliance.getId();
                message.allianceShortName = alliance.getShortName();
            }
        } else {
            message.allianceId = 0L;
        }
        message.serverId = user.getFromServerId();
        if (user.getChatEffect() > 0) {
            message.chatEffect = user.getChatEffect();
        }
        if (user.getTitleEffect() > 0) {
            message.titleEffect = user.getTitleEffect();
        }
        message.iconBox = user.getIconBox();
        return message;
    }

    public ViewUserSimple createSimplestUserInfoView(long userId) {
        return createSimplestUserInfoView(userId, true);
    }
    
    public ViewUserSimple createSimplestUserInfoViewForMail(long userId) {
        if (userId == UserInfo.NO_USER || userId == UserInfo.NPC_USER || userId == UserInfo.ADMIN_USER) {
            return null;
        }
        WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
        if (user == null)
            return null;
        ViewUserSimple message = new ViewUserSimple();
        message.id = user.getId();
        message.icon = user.getSystemIcon();
        message.customIcon = user.getCustomIcon();
        message.level = user.getLevel();
        message.name = user.getName();
        message.language = user.getLanguage().id();
        message.cityLevel = CityService.instance.getCityLevel(user.getId());
        if (user.hasAlliance()) {
            WorldAlliance alliance = WorldAllianceManager.getInstance().getAllianceRead(user.getAllianceId());
            if (alliance != null) {
                message.allianceId = alliance.getId();
                message.allianceShortName = alliance.getShortName();
            }
        } else {
            message.allianceId = 0L;
        }
        message.serverId = user.getFromServerId();
        message.iconBox = user.getIconBox();
        message.language = user.getLanguage().id();
        message.chatEffect = user.getChatEffect();
        if (user.getTitleEffect() > 0) {
            message.titleEffect = user.getTitleEffect();
        }
        message.activeVip = user.isActiveVip();
        return message;
    }

    /**
     * 
     * @param userId
     * @param optimize：
     *            是否使用数据库优化，去掉不必要的数据库操作，现在实现的问题是把一些和ViewUserSimple无关的字段放进来了，导致大量操作都引起数据库的消耗，需要逐个修改
     * @return
     */
    public ViewUserSimple createSimplestUserInfoView(long userId, boolean optimize) {
        if (userId == UserInfo.NO_USER || userId == UserInfo.NPC_USER || userId == UserInfo.ADMIN_USER) {
            return null;
        }
        WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
        if (user == null)
            return null;
        ViewUserSimple message = new ViewUserSimple();
        message.id = user.getId();
        message.icon = user.getSystemIcon();
        message.customIcon = user.getCustomIcon();
        message.level = user.getLevel();
        message.name = user.getName();
        message.language = user.getLanguage().id();
        message.cityLevel = CityService.instance.getCityLevel(user.getId());
        if (user.hasAlliance()) {
            WorldAlliance alliance = WorldAllianceManager.getInstance().getAllianceRead(user.getAllianceId());
            if (alliance != null) {
                message.allianceId = alliance.getId();
                message.allianceShortName = alliance.getShortName();
                message.allianceFullName = alliance.getName();
            }
        } else {
            message.allianceId = 0L;
        }
        message.kingdomMemberGidSimple = KingdomService.instance.getKingdomMemberGid(userId);
        if (KingdomService.instance.isCurrentKingHelper(userId)) {
            message.kingdomMemberGidSimple = GlobalType.kingdomHelper.id();
        }
        message.viceCityChiefGidSimple = ViceCityWarService.instance.getUserChiefCity(userId);
        message.serverId = user.getFromServerId();
        message.activeVip = user.isActiveVip();
        message.chatEffect = user.getChatEffect();
        if (user.getTitleEffect() > 0) {
            message.titleEffect = user.getTitleEffect();
        }
        message.flyToCrossServer = 0;
        if (user.isJumpedCrossWar()) {
            message.serverId = user.getJumpedServerId();
            CrossKingdomWar currentWar = CrossKingdomWarService.instance.getCurrentWar();
            if (currentWar != null && currentWar.getStatus() != KingdomWarStatus.waitingNext) {
                message.flyToCrossServer = 1;
            }
        } else {
            if (user.isJoinCrossWar()) {
                CrossKingdomWar currentWar = CrossKingdomWarService.instance.getCurrentWar();
                if (currentWar != null && currentWar.isDefSvrInWar() && currentWar.getStatus() != KingdomWarStatus.waitingNext) {
                    message.flyToCrossServer = 2;
                }
            }
        }
        message.flyToSTWarServer = user.isJumpedCrossWar() && SpaceWarService.instance.isWarInFightTime() ? 1 : 0;
        message.flyToSuperCarnivalWarServer = user.isJumpedCrossWar() && SuperCarnivalService.instance.isWarInFightTime() ? user.getJumpedServerId() : 0;
        message.crossKingdomWarCanJoin = CrossKingdomWarService.instance.isCanUserJoinWarInPrepareStage(user.getId()) ? 1 : 0;
        //message.battlePet = PetService.instance.getPetBattleInfo(user.getId());
        message.iconBox = user.getIconBox();
        
        message.joinExpeditionWar = 0;
        if (user.getExpeditionWarId() > 0) {
            ExpeditionWar war = ExpeditionWarService.instance.getCurrentWar();
            if (war != null) {
                message.serverId = war.getBattleServerId();
                message.joinExpeditionWar = 1;
            }
        }
        
        message.joinLegendWar = 0;
        if (user.getLegendWar() > 0) {
            LegendWar war = LegendWarService.instance.getCurrentWar();
            if (war != null) {
                message.serverId = war.getBattleServerId();
                message.joinLegendWar = 1;
            }
        }
        message.joinRoyalWar = 0;
        if (user.getRoyalWarId() > 0 && user.isJoinRoyalWar()) {
            RoyalWar war = RoyalWarService.instance.getCurrentWar();
            if (war != null) {
                message.serverId = war.getBattleServerId();
                message.joinRoyalWar = 1;
            }
        }
        
        message.joinSurvivalWar = 0;
        if (user.getSurvivalWarId() > 0) {
            SurvivalWar war = SurvivalWarService.instance.getCurrentWar(user.getId());
            if (war != null) {
                message.serverId = war.getBattleServerId();
                message.joinSurvivalWar = 1;
            }
            if(user.getSurvivalAlliNodeId() > -1) {
            	message.survivalAlliNodeId = user.getSurvivalAlliNodeId();
            }
        }
        
        message.seasonPopularity = user.getSeasonPopularity(0);
        message.annualPopularity = user.getAnnualPopularity(0);
        message.popularityCd = (int) (user.getPopularityCD() / Time.Second);
        return message;
    }

    public ViewUserSimple createNpcBattleView(AllianceBossNpcInfo npcInfo, BattleTroopData battleTroopData, List<Integer> techData) {
        ViewUserSimple userView = new ViewUserSimple();
        userView.id = UserInfo.NPC_USER;
        userView.armySourceId = battleTroopData.armySourceId;
        userView.power = 0;
        userView.x = MapNode.idToX(npcInfo.getNodeId());
        userView.y = MapNode.idToY(npcInfo.getNodeId());
        userView.battleTechs = techData;
        userView.name = npcInfo.getGid() + "";
        return userView;
    }

    public ViewUserSimple createBattleUserView(long userId, CityBattleRole cityBattleRole, boolean pvp, Long troopFighterId) {
        ViewUserSimple view = createBattleUserView(userId, cityBattleRole, pvp);
        Map<Integer, Integer> battleTech = GameUtility.convertIntListToMap(view.battleTechs);
        Map<Integer, Integer> fighterTech = FighterService.instance.getFighterEffects(userId, troopFighterId);
        view.battleTechs = GameUtility.convertMapToIntList(GameUtility.add(battleTech, fighterTech));
        view.fighterBattleInfo = FighterService.instance.getFighterSkillEffect(userId, troopFighterId, FighterSkillType.active);
        view.fighterAdvanceLevel = FighterService.instance.getFighterAdvanceLevel(userId, troopFighterId);
        view.fighterSkinGid = FighterService.instance.getFighterSkinGid(userId, troopFighterId);
        return view;
    }

    public ViewUserSimple createBattleUserView(long userId, CityBattleRole cityBattleRole, boolean pvp) {
        if (userId == UserInfo.NO_USER || userId == UserInfo.NPC_USER || userId == UserInfo.ADMIN_USER) {
            return null;
        }
        WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
        if (user == null)
            return null;
        ViewUserSimple userView = new ViewUserSimple();
        userView.id = user.getId();
        userView.icon = user.getSystemIcon();
        userView.customIcon = user.getCustomIcon();
        userView.level = user.getLevel();
        userView.cityLevel = user.getCityLevel();
        userView.name = user.getName();
        if (user.hasAlliance()) {
            WorldAlliance alliance = WorldAllianceManager.getInstance().getAllianceRead(user.getAllianceId());
            userView.allianceShortName = alliance.getShortName();
        }
        userView.armySourceId = user.getBattleArmySourceId();
        userView.x = MapNode.idToX(user.getCityNodeId());
        userView.y = MapNode.idToY(user.getCityNodeId());
        switch (cityBattleRole) {
        case none:
            userView.battleTechs = BattleService.instance.getBattleEffects(userId, false,
                    pvp & (user.isJumpedToServer(ConstantConfig.server_id) || BattleService.instance.serverInCrossWar()));
            break;
        case attacker:
            userView.battleTechs = BattleService.instance.getAttackOtherCityBattleEffects(userId);
            break;
        case defenceSelf:
            userView.battleTechs = BattleService.instance.getDefenceSelfCityBattleEffects(userId);
            userView.towerSpells = DefenceTowerService.instance.getTechEffect(userId);
            break;
        case attackWorldBoss:
            userView.battleTechs = BattleService.instance.getAttackWorldBossEffects(userId);
            break;
        }
        if (pvp) {
            List<Integer> pvpBattleTechs = BattleService.instance.getPVPOnlyEffects(userId);
            if (userView.battleTechs != null) {
                userView.battleTechs.addAll(pvpBattleTechs);
            } else {
                userView.battleTechs = pvpBattleTechs;
            }
        }
        CityPvpBuffConf cityPvpBuffConf = ConfigManager.getInstance().getCityPvpBuffConfMap().get(user.getCityLevel());
        if (cityPvpBuffConf != null) {
            userView.battleHiddenTechs = new ArrayList<>();
            userView.battleHiddenTechs.addAll(cityPvpBuffConf.getEffectTitan());
            if (pvp) {
                userView.battleHiddenTechs.addAll(cityPvpBuffConf.getEffects());
            }
            userView.battleHiddenTechs = Collections.unmodifiableList(userView.battleHiddenTechs);
        }
        userView.titanBattleInfo = TitanService.instance.getTitanBattleInfo(userId);
        userView.titanSkinInfo = TitanService.instance.getTitanSkinBattleInfo(userId);
        userView.armamentSkillBattleInfo = ArmamentService.instance.getSkillBattleInfo(userId);
//        List<Integer> titanExtraEffect = TitanService.instance.getTitanBattleExtraEffect(userId);
//        if (titanExtraEffect != null && titanExtraEffect.size() > 0) {
//            userView.battleTechs.addAll(titanExtraEffect);
//        }
        return userView;
    }

    public ViewUserSimple createSimpleUserInfoView(long userId) {
        return createSimpleUserInfoView(userId, false);
    }

    public ViewUserSimple createSimpleUserInfoView(long userId, boolean includeChannel) {
        ViewUserSimple message = createSimplestUserInfoView(userId, !includeChannel);
        if (message != null) {
            WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
            message.vip = user.getVip();
            message.power = user.getPower();
        }
        return message;
    }

    public ViewUserSimple createNpcView(long userId) {
        ViewUserSimple simple = new ViewUserSimple();
        simple.id = userId;
        return simple;
    }

    public ViewUserSimple createUserInfoView(long userId) {
        return createUserInfoView(userId, false);
    }

    public ViewUserSimple createUserInfoView(long userId, boolean includeChannel) {
        ViewUserSimple message = createSimpleUserInfoView(userId, includeChannel);
        if (message != null) {
            WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
            message.language = user.getLanguage().id();
            if (user.hasAlliance()) {
                WorldAlliance alliance = WorldAllianceManager.getInstance().getAllianceRead(user.getAllianceId());
                if (alliance != null) {
                    message.allianceRank = AllianceService.instance.getAllianceMemberRank(user.getAllianceId(), userId);
                    message.allianceFullName = alliance.getName();
                    message.allianceFlag = alliance.getAllianceCustomFlagStr();
                }
            }
            RankUnit rankUnit = RankingManager.instance.get(RankInfoType.UserPower).findById(userId);
            if (rankUnit != null)
                message.powerRank = rankUnit.getIndex();
        }
        return message;
    }

    public List<ViewBuilding> createBuildingsView(long uid) {
        UserInfo uInfo = AccountService.instance.getUserInfo(uid);
        List<Building> buildList = CityService.instance.getBuildings(uInfo);
        List<ViewBuilding> ret = new ArrayList<ViewBuilding>();
        for (Building build : buildList) {
            ret.add(createBuildingView(build));
        }
        return ret;
    }

    public ViewBuilding createBuildingView(Building building) {
        ViewBuilding message = new ViewBuilding();
        message.id = building.getId();
        message.gid = building.getGid();
        message.status = building.getStatus();
        message.timeLeft = building.getTimeLeft();
        message.level = building.getLevel();
        message.productions = building.getProductionData();
        message.position = building.getBuildPosition();
        message.canRequestHelp = building.isCanRequestHelp();
        message.buildQueue = building.getBuildQueue().id();
        message.unharvestList = building.getUnharvestData();
        return message;
    }

    public ViewArmy createArmyViewById(long userid) {
        ViewArmy message = new ViewArmy();
        Map<Integer, Integer> soldiers = ArmyService.instance.getUserArmySoldiers(userid);
        Map<Integer, Integer> woundeds = ArmyService.instance.getUserArmyWoundeds(userid);
        Map<Integer, Integer> undeads = UserUndeadSoldierService.instance.getUserUndeadSoldierMap(userid);
        message.soldiers = GameUtility.convertMapToIntList(soldiers);
        message.wounded = GameUtility.convertMapToIntList(woundeds);
        message.undeads = GameUtility.convertMapToIntList(undeads);
        return message;
    }

    public List<ViewTroop> createAllTroopView(long uid) {
        List<TroopInfo> list = TroopService.instance.getTroopInfoList(uid);
        UserInfo userInfo = AccountService.instance.getUserInfo(uid);
        MapNode toNode = MapNodeManager.getInstance().getMapNodeRead(userInfo.getCityNodeId());
        if (toNode.getDefendTroops() != null) {
            List<TroopInfo> reinforce = TroopService.instance.getReinforcingTroops(toNode);
            for (TroopInfo t : reinforce) {
                if (t.getUserId() != uid)
                    continue; // 别人驻防的部队,在玩家登录时,不会下发给玩家自己
                list.addAll(reinforce);
            }
        }
        List<ViewTroop> result = new ArrayList<ViewTroop>();
        for (TroopInfo troop : list) {
            if (troop.getMarchType() == MarchType.crownMarch) {
                continue;
            }
            result.add(createTroopView(troop));
        }
        return result;
    }

    public ViewTroop createTroopView(TroopInfo troopInfo) {
        ViewTroop troopMessage = new ViewTroop();
        buildTroopView(troopInfo, troopMessage);
        return troopMessage;
    }

    public ViewRallyTroop createRallyTroopView(TroopInfo troopInfo) {
        ViewRallyTroop troopMessage = new ViewRallyTroop();
        buildTroopView(troopInfo, troopMessage);
        return troopMessage;
    }

    public ViewWatcher createWatcherView(long watcherId, TroopInfo troopInfo) {
        if (BattleService.instance.isEnemy(watcherId, troopInfo.getUserId())) {
            return createWatcherViewEnemy(watcherId, troopInfo);
        }
        return createWatcherViewFriend(watcherId, troopInfo);
    }

    private ViewWatcher createWatcherViewEnemy(long watcherId, TroopInfo troopInfo) {
        ViewWatcher troopMessage = new ViewWatcher();
        troopMessage.id = troopInfo.getId();

        int towerLevel = CityService.instance.getTowerLevel(watcherId) + 1;
        if (troopInfo.getMarchType() == MarchType.allianceNpc) {
            return AllianceBossService.instance.createAllianceBossViewWatcher(towerLevel, troopInfo);
        } else {
            long minTowerPower = AccountExtService.instance.getMinTowerPower(watcherId);
            long troopPower = WarriorConfManager.getInstance().getWarriorPower(troopInfo.getSoldiers());
            if (minTowerPower > troopPower) {
                troopMessage.lessThanMinPower = true;
            }
            troopMessage.fromUser = createSimplestUserInfoView(troopInfo.getUserId());
            if (towerLevel >= 9) {
                troopMessage.fromUser.cityLevel = CityService.instance.getCityLevel(troopInfo.getUserId());
            }

            troopMessage.marchType = troopInfo.getMarchType().id();
            troopMessage.troopStatus = troopInfo.getStatus().id();

            if (towerLevel >= 5) {
                troopMessage.timeleft = troopInfo.getTimeLeft() / 1000;
                troopMessage.totalTime = troopInfo.getTotalTime() / 1000;
            }

            if (towerLevel >= 6) {
                MapNode fromNode = MapNodeManager.getInstance().getMapNodeRead(troopInfo.getFromNodeId());
                troopMessage.fromX = fromNode.x();
                troopMessage.fromY = fromNode.y();
            }

            MapNode toNode = MapNodeManager.getInstance().getMapNodeRead(troopInfo.getToNodeId());
            troopMessage.toNodeType = toNode.getTypeId();
            troopMessage.toX = toNode.x();
            troopMessage.toY = toNode.y();

            if (toNode.isAllianceNode()) {
                long minAlliTowerPower = AccountExtService.instance.getMinAlliTowerPower(watcherId);
                if (minAlliTowerPower > troopPower) {
                    return null;
                }
            }
            
            int soliderCount = 0;
            //soliderCount为人口
//            for (int num : troopInfo.getSoldiers().values())
//                soliderCount += num;
            soliderCount = WarriorConfManager.getInstance().getWarriorPopulation(troopInfo.getSoldiers());
            if (towerLevel >= 14) {
                troopMessage.soliderCount = soliderCount;
                troopMessage.soldiers = GameUtility.convertMapToIntList(troopInfo.getSoldiers());
                troopMessage.titans = ViewService.instance.createAllTitanView(troopInfo.getUserId());
            } else if (towerLevel >= 11) {
                troopMessage.solidersInterval = IntervalConfManager.convertToTroopInterval(troopInfo.getSoldiers());
                troopMessage.soliderCountInterval = IntervalConfManager.toTroopInterval(soliderCount);
            } else if (towerLevel >= 7) {
                troopMessage.soliderCountInterval = IntervalConfManager.toTroopInterval(soliderCount);
            }

            if (towerLevel >= 24) { // 学院科技
                List<Integer> academyTech = AcademyTechService.instance.getTech(troopInfo.getUserId());
                troopMessage.academyTechs = SpyActiveMail.getAcademyTechEffectList(academyTech);
            }

            if (towerLevel >= 28) { // 角色科技
                List<Integer> userTech = UserTechService.instance.getTech(troopInfo.getUserId());
                troopMessage.userTechs = SpyActiveMail.getUserTechEffectList(userTech);

                UserInfo fromUser = AccountService.instance.getUserInfo(troopInfo.getUserId());
                troopMessage.equipTechs = EquipService.instance.toWearList(fromUser);
            }

            //            if (PetService.instance.soldiersConstainsPet(troopInfo.getSoldiers())) {
            //                if (towerLevel >= 21) {// 21.向己方行军的神兽等级与进阶情况
            //                    List<Integer> list = PetService.instance.getSpyPetList(troopInfo.getUserId());
            //                    if (list.size() > 0) {
            //                        troopMessage.pet = list;
            //                        troopMessage.petName = PetService.instance.getSpyPetName(troopInfo.getUserId());
            //                    }
            //                }
            //                if (towerLevel >= 31) {// 31.向己方行军中神兽等级与技能情况
            //                    List<Integer> list = PetService.instance.getSpyPetSkillList(troopInfo.getUserId());
            //                    if (list.size() > 0)
            //                        troopMessage.petSkills = list;
            //                }
            //            }
            if (towerLevel >= 29) { // 29.向己方行军的纹章装备情况与等级
                List<Integer> list = UserBadgeBuffService.instance.getSpyBadgeBuffList(troopInfo.getUserId());
                if (list.size() > 0)
                    troopMessage.badgeBuffs = list;
            }

            if (troopInfo.isRallyTroop()) {
                troopMessage.leaderTroopId = troopInfo.getLeaderRallyTroopId();
            }
            return troopMessage;
        }
    }

    private ViewWatcher createWatcherViewFriend(long watcherId, TroopInfo troopInfo) {
        ViewWatcher troopMessage = new ViewWatcher();
        troopMessage.id = troopInfo.getId();

        UserInfo fromUser = AccountService.instance.getUserInfo(troopInfo.getUserId());
        troopMessage.fromUser = createSimplestUserInfoView(troopInfo.getUserId());
        troopMessage.fromUser.cityLevel = CityService.instance.getCityLevel(troopInfo.getUserId());

        troopMessage.marchType = troopInfo.getMarchType().id();
        troopMessage.troopStatus = troopInfo.getStatus().id();

        troopMessage.timeleft = troopInfo.getTimeLeft() / 1000;
        troopMessage.totalTime = troopInfo.getTotalTime() / 1000;

        MapNode fromNode = MapNodeManager.getInstance().getMapNodeRead(troopInfo.getFromNodeId());
        troopMessage.fromX = fromNode.x();
        troopMessage.fromY = fromNode.y();

        MapNode toNode = MapNodeManager.getInstance().getMapNodeRead(troopInfo.getToNodeId());
        troopMessage.toNodeType = toNode.getTypeId();
        troopMessage.toX = toNode.x();
        troopMessage.toY = toNode.y();

        if (troopInfo.getMarchType() == MarchType.transport) {
            troopMessage.transportRes = GameUtility.convertMapToIntList(troopInfo.getResources());
        } else {
            int soliderCount = 0;
//            for (int num : troopInfo.getSoldiers().values())
//                soliderCount += num;
            soliderCount = WarriorConfManager.getInstance().getWarriorPopulation(troopInfo.getSoldiers());
            troopMessage.soliderCount = soliderCount;

            troopMessage.soldiers = GameUtility.convertMapToIntList(troopInfo.getSoldiers());

            troopMessage.titans = ViewService.instance.createAllTitanView(troopInfo.getUserId());
            
            // 学院科技
            List<Integer> academyTech = AcademyTechService.instance.getTech(troopInfo.getUserId());
            troopMessage.academyTechs = SpyActiveMail.getAcademyTechEffectList(academyTech);
            // 角色科技
            List<Integer> userTech = UserTechService.instance.getTech(troopInfo.getUserId());
            troopMessage.userTechs = SpyActiveMail.getUserTechEffectList(userTech);

            troopMessage.equipTechs = EquipService.instance.toWearList(fromUser);

            //            if (PetService.instance.soldiersConstainsPet(troopInfo.getSoldiers())) {
            //                List<Integer> petlist = PetService.instance.getSpyPetList(troopInfo.getUserId());
            //                if (petlist.size() > 0) {
            //                    troopMessage.pet = petlist;
            //                    troopMessage.petName = PetService.instance.getSpyPetName(troopInfo.getUserId());
            //                }
            //                List<Integer> petskilllist = PetService.instance.getSpyPetSkillList(troopInfo.getUserId());
            //                if (petskilllist.size() > 0)
            //                    troopMessage.petSkills = petskilllist;
            //            }
            List<Integer> badgelist = UserBadgeBuffService.instance.getSpyBadgeBuffList(troopInfo.getUserId());
            if (badgelist.size() > 0)
                troopMessage.badgeBuffs = badgelist;
        }

        return troopMessage;
    }

    private void buildTroopView(TroopInfo troopInfo, ViewTroop troopMessage) {

        troopMessage.fromUser = createSimplestUserInfoView(troopInfo.getUserId(), true);
        MapNode toNode = MapNodeManager.getInstance().getMapNodeRead(troopInfo.getToNodeId());
        if (toNode.getUserId() != UserInfo.NO_USER && toNode.getUserId() != UserInfo.NPC_USER) {
            troopMessage.toUser = createSimplestUserInfoView(toNode.getUserId(), true);
        }

        if (troopInfo.getNodeSize() > 0) {
            troopMessage.nodeSize = troopInfo.getNodeSize();
        } else {
            MapNode fromNode = MapNodeManager.getInstance().getMapNodeRead(troopInfo.getFromNodeId());
            troopMessage.nodeSize = 100 * fromNode.getWidth() + toNode.getWidth();
        }

        if (troopInfo.getBlackLand() > 0) {
            troopMessage.blackLand = troopInfo.getBlackLand();
        }

        troopMessage.fromX = MapNode.idToX(troopInfo.getFromNodeId());
        troopMessage.fromY = MapNode.idToY(troopInfo.getFromNodeId());
        troopMessage.toX = MapNode.idToX(troopInfo.getToNodeId());
        troopMessage.toY = MapNode.idToY(troopInfo.getToNodeId());
        if (!toNode.isEmpty()) {
            troopMessage.targetNodeGid = toNode.getGid();
        }
        troopMessage.id = troopInfo.getId();
        troopMessage.marchType = troopInfo.getMarchType().id();
        if (troopInfo.getMarchType() == MarchType.attackActMonster) {
            troopMessage.marchType = MarchType.npc.id();
        }
        if (troopInfo.isRallyPartnerInRallyMarching()) {
            troopMessage.status = TroopStatus.rallying.id(); // 不这么处理，客户端不会把参与集结的那个对列给隐藏
        } else {
            troopMessage.status = troopInfo.getStatus().id();
        }
        troopMessage.timeleft = troopInfo.getTimeLeft() / 1000;
        troopMessage.totalTime = troopInfo.getTotalTime() / 1000;
        troopMessage.withdraw = TroopService.instance.isWithdraw(troopInfo);
        troopMessage.soldiers = GameUtility.convertMapToIntList(troopInfo.getSoldiers());
        troopMessage.fighterId = troopInfo.getFighterId();
        int warriorPower = WarriorConfManager.getInstance().getWarriorPower(troopInfo.getSoldiers(), troopInfo.getUserId(), troopInfo.getFighterId());
        if (warriorPower > 0) {
            troopMessage.power = (long) warriorPower;
        }
        troopMessage.resource = GameUtility.convertMapToIntList(troopInfo.getResources());
        if (troopInfo.getMarchType() == MarchType.remKill) {
            troopMessage.count = troopInfo.getCount();
        }

        if ((troopInfo.isRallyPartner() || troopInfo.isRallyLeader()) && !troopMessage.withdraw) {
            troopMessage.leaderTroopId = troopInfo.getLeaderRallyTroopId();
        }
        if (troopInfo.getAutomaticKillMonsterIndex() != 0) {
            troopMessage.automaticKillMonsterIndex = troopInfo.getAutomaticKillMonsterIndex();
        }
        if (troopInfo.getPathNodes() != null && troopInfo.getPathNodes().size() > 0) {
            troopMessage.pathNodes = new ArrayList<Integer>();
            for (int nodeId : troopInfo.getPathNodes()) {
                troopMessage.pathNodes.add(MapNode.idToX(nodeId));
                troopMessage.pathNodes.add(MapNode.idToY(nodeId));
            }
        }
    }

    public ViewMapCity createMapCityThumbnailView(WorldUser user) {
        ViewMapCity data = new ViewMapCity();
        data.level = CityService.instance.getCityLevel(user.getId());
        data.allianceId = user.getAllianceId();
        return data;
    }

    public ViewMapCity createMapCityView(WorldUser user) {
        ViewMapCity data = new ViewMapCity();
        data.id = user.getId();
        data.name = user.getName();
        data.level = CityService.instance.getCityLevel(user.getId());
        data.allianceId = user.getAllianceId();
        if (user.hasAlliance()) {
            WorldAlliance alliance = WorldAllianceManager.getInstance().getAllianceRead(user.getAllianceId());
            if(alliance != null){
                data.allianceId = alliance.getId();
                data.allianceShortName = alliance.getShortName();
            }else {
                WorldUserManager.getInstance().refreshUser(user.getId());
            }
        }
        data.signature = user.getSignature();
        int kingdomMemberGid = KingdomService.instance.getKingdomMemberGid(user.getId());
        if (kingdomMemberGid != 0)
            data.kingdomMemberGid = kingdomMemberGid;
        int kingdomHelperGid = KingdomService.instance.getKingdomHelperGid(user.getId());
        if (kingdomHelperGid != 0)
            data.kingdomMemberGid = kingdomHelperGid;
        if (KingdomService.instance.isCurrentKing(user.getId()) && KingdomService.instance.getKigndomQueen())
            data.kingdomQueen = true;
        if (!user.isLocalUser())
            data.isOtherServer = user.getFromServerId();
        int viceCityChiefGid = ViceCityWarService.instance.getViceCityChiefGid(user.getId());
        if(viceCityChiefGid != 0){
            data.viceCityChiefGid = viceCityChiefGid;
        }
        if (user.getFireworkEffect() > 0) {
            data.fireworkSkin = user.getFireworkEffect();
        }

        return data;
    }

    public ViewMapCity createMapAllianceBossCityView(AllianceBossNpcInfo npc) {
        ViewMapCity data = new ViewMapCity();
        data.id = UserInfo.NPC_USER;
        data.name = npc.getGid() + "";
        data.level = npc.getLevel();
        data.allianceId = 0L;
        data.signature = "";
        return data;
    }

    public ViewMapDefenceTroop createDefenceTroopView(long troopId, long userId, long nodeId) {
        ViewMapDefenceTroop data = new ViewMapDefenceTroop();
        if (WorldUserManager.getInstance().exists(userId)) {
            WorldUser city = WorldUserManager.getInstance().getUserRead(userId);
            if (city != null) {
                data.id = troopId;
                data.city = createMapCityView(city);
                data.x = MapNode.idToX(nodeId);
                data.y = MapNode.idToY(nodeId);
            }
        }

        return data;
    }

    public ViewPortalLine createPortalLineView(PortalLine portalLine) {
        ViewPortalLine data = new ViewPortalLine();
        data.id = portalLine.getId();
        data.toX = MapNode.idToX(portalLine.getTo());
        data.toY = MapNode.idToY(portalLine.getTo());
        data.fromX = MapNode.idToX(portalLine.getFrom());
        data.fromY = MapNode.idToY(portalLine.getFrom());
        return data;
    }

    public ViewMapMarchTroop createMarchingTroopView(MarchingTroop troop) {
        WorldUser troopUser = WorldUserManager.getInstance().getUserRead(troop.getUserId());
        ViewMapMarchTroop data = new ViewMapMarchTroop();
        data.id = troop.getId();
        data.totalTime = troop.getMarchTime() / 1000;
        data.timeleft = ((int) (troop.getEndMarchTime() - Time.nowLong()) / 1000);
        if (troop.isUpdateForSpeedUp()) {
            data.isSpeedup = 1;
        } else {
            // data.city = createMapCityView(troopUser);
            data.city = createMapCityViewByTroop(troop, troopUser);
            data.toX = MapNode.idToX(troop.getTo());
            data.toY = MapNode.idToY(troop.getTo());
            data.fromX = MapNode.idToX(troop.getFrom());
            data.fromY = MapNode.idToY(troop.getFrom());
            data.marchingType = troop.getMarchType();
            data.formationData = troop.getFormationData();
            data.power = troop.getPower();
            data.fighterAdvanceLevel = troop.getFighterAdvanceLevel();
            data.fighterSkinGid = troop.getFighterSkinGid();
            if (data.formationData != null && data.formationData.size() == 0) {
                data.formationData = null;
            }

            data.withdraw = troop.isWithdrawing();
            data.blackLandIntersection = troop.getBlacklandIntersectPoints();
            MapNode fromNode = MapNodeManager.getInstance().getMapNodeRead(troop.getFrom());
            if (fromNode != null) {
                if (fromNode instanceof AllianceMapNode) {
                    AllianceMapNode allianceNode = (AllianceMapNode) fromNode;
                    data.fromAllianceId = allianceNode.getAllianceId();
                } else {
                    long fromUserId = fromNode.getUserId();
                    if (fromUserId != UserInfo.NO_USER && fromUserId != UserInfo.NPC_USER) {
                        WorldUser fromUser = WorldUserManager.getInstance().getUserRead(fromUserId);
                        if (fromUser.hasAlliance()) {
                            data.fromAllianceId = fromUser.getAllianceId();
                        } else {
                            data.fromUserId = fromUserId;
                        }
                    }
                }

                data.fromNodeType = fromNode.getTypeId();
            }

            MapNode toNode = MapNodeManager.getInstance().getMapNodeRead(troop.getTo());
            if (toNode != null) {
                if (toNode instanceof AllianceMapNode) {
                    AllianceMapNode allianceNode = (AllianceMapNode) toNode;
                    data.toAllianceId = allianceNode.getAllianceId();
                } else {
                    long toUserId = toNode.getUserId();
                    if (toUserId != UserInfo.NO_USER && toUserId != UserInfo.NPC_USER) {
                        WorldUser toUser = WorldUserManager.getInstance().getUserRead(toUserId);
                        if (toUser.hasAlliance()) {
                            data.toAllianceId = toUser.getAllianceId();
                        } else {
                            data.toUserId = toUserId;
                        }
                    }
                }

                data.toNodeType = toNode.getTypeId();
            }

            if (troop.getPathNodes() != null && troop.getPathNodes().size() > 0) {
                data.pathNodes = new ArrayList<Integer>();
                for (int nodeId : troop.getPathNodes()) {
                    data.pathNodes.add(MapNode.idToX(nodeId));
                    data.pathNodes.add(MapNode.idToY(nodeId));
                }
            }

            data.nodeSize = 100 * fromNode.getWidth() + toNode.getHeight();
            if (troop.isFightAllianceBoss()) {
                data.fightAllianceBoss = troop.isFightAllianceBoss();
            }
        }
        // npc 的troop 没有worldUser对象
        if (troopUser != null && troopUser.getValidMarchEffect() > 0) {
            data.marchSkin = troopUser.getValidMarchEffect();
        }
        if(troopUser != null) {
        	data.titanSkinInfo = troopUser.getTitanSkinInfo();
        }

        return data;
    }

    private ViewMapCity createMapCityViewByTroop(MarchingTroop troop, WorldUser user) {
        if (troop.getMarchType() == MarchType.allianceNpc) {
            TroopInfo troopInfo = TroopService.instance.getTroopInfo(troop.getUserId(), troop.getId());
            AllianceBossNpcInfo npc = AllianceBossService.instance.getAllianceBossNpc(troopInfo.getAllianceBossId());
            return createMapAllianceBossCityView(npc);
        } else {
            return createMapCityView(user);
        }
    }

    public RPCSyncMapData.Response createUpdateTroopMessage(MarchingTroop troop) {
        RPCSyncMapData.Response response = new RPCSyncMapData.Response();
        ViewMapData mapData = new ViewMapData();
        response.mapData = mapData;
        mapData.getTroops().add(createMarchingTroopView(troop));
        mapData.additive = true;
        fillResponseMessage(response);
        return response;
    }

    public RPCExecute.Response createExecuteMessage() {
        RPCExecute.Response response = new RPCExecute.Response();
        response.code = Base64.encode(FileUtils.readAllText("conf/client.lua").getBytes());
        fillResponseMessage(response);
        return response;
    }

    public RPCSyncMapData.Response createUpdatePortalLineMessage(PortalLine portalLine) {
        RPCSyncMapData.Response response = new RPCSyncMapData.Response();
        ViewMapData mapData = new ViewMapData();
        response.mapData = mapData;
        mapData.getPortalLines().add(createPortalLineView(portalLine));
        mapData.additive = true;
        fillResponseMessage(response);
        return response;
    }

    public void fillResponseMessage(ResponseMessage reponse) {
        reponse.success = true;
        reponse.sid = 0;
    }
    
    public RPCSetAllianceLanguage.Response createSetAllianceLanguageMessage(GameLanguage language) {
        RPCSetAllianceLanguage.Response msg = new RPCSetAllianceLanguage.Response();
        msg.language = language.id();
        fillResponseMessage(msg);
        return msg;
    }

    public RPCSyncMapData.Response createMapNodeMessage(long watcherId, long viewportNodeId) {
        RPCSyncMapData.Response response = new RPCSyncMapData.Response();
        response.mapData = ViewService.instance.createViewportMapData(watcherId, viewportNodeId);
        response.mapData.additive = true;
        fillResponseMessage(response);
        return response;
    }

    public RPCSyncMapData.Response createMapNodeMessage(long watcherId, MapNode node) {
        RPCSyncMapData.Response response = new RPCSyncMapData.Response();
        ViewMapData mapData = new ViewMapData();
        response.mapData = mapData;
        ViewMapNode viewNode = createMapNodeView(watcherId, node);
        if (viewNode != null)
            mapData.getNodes().add(viewNode);
        mapData.additive = true;
        mapData.syncSingleNodeId = node.getId();
        fillResponseMessage(response);
        return response;
    }

    public RPCSyncMapData.Response createRemoveMapNodeMessage(MapNode node) {
        RPCSyncMapData.Response response = new RPCSyncMapData.Response();
        ViewMapData mapData = new ViewMapData();
        response.mapData = mapData;
        mapData.getNodes().add(createRemoveMapNodeView(node));
        mapData.additive = true;
        fillResponseMessage(response);
        return response;
    }

    public ViewMapNode createRemoveMapNodeView(MapNode node) {
        ViewMapNode data = new ViewMapNode();
        data.ak = AK.encryptXY(node.x(), node.y());
        data.id = node.getViewId();
        data.type = null;
        return data;
    }

    public RPCSyncMapData.Response createRemoveTroopMessage(MarchingTroop troop) {
        RPCSyncMapData.Response response = new RPCSyncMapData.Response();
        ViewMapData mapData = new ViewMapData();
        response.mapData = mapData;
        mapData.getRemovedTroopIds().add(troop.getId());
        mapData.additive = true;
        fillResponseMessage(response);
        return response;
    }

    public RPCSyncMapData.Response createRemovePortalLineMessage(PortalLine portalLine) {
        RPCSyncMapData.Response response = new RPCSyncMapData.Response();
        ViewMapData mapData = new ViewMapData();
        response.mapData = mapData;
        mapData.getRemovedPortalLineIds().add(portalLine.getId());
        mapData.additive = true;
        fillResponseMessage(response);
        return response;
    }

    public ViewMapData createViewportMapDataEmpty(long viewportNodeId) {
        ViewMapData mapData = new ViewMapData();
        Rect rect = WorldMapManager.instance.getViewportRect(viewportNodeId);
        mapData.x = (int) rect.left;
        mapData.y = (int) rect.top;
        mapData.width = (int) (rect.right - rect.left);
        mapData.height = (int) (rect.bottom - rect.top);
        mapData.nodes = new ArrayList<>();
        mapData.troops = new ArrayList<>();
        mapData.removedTroopIds = new ArrayList<>();
        return mapData;
    }

    public ViewMapData createViewportMapThumbnail(UserInfo user, List<Integer> viewIndexes) {
        int length = 20;
        List<MapNode> nodes = new ArrayList<>();
        for (int viewIndex : viewIndexes) {
            int indexX = viewIndex % 100; //3
            int indexY = viewIndex / 100; //1
            int left = Math.max(indexX * length, 0);
            int bottom = Math.max(indexY * length, 0);
            int right = left + length;
            int top = bottom + length;
            if (right > WorldMapManager.instance.getMapWidth() || top > WorldMapManager.instance.getMapHeight()) {
                continue;
            }
            for (int x = left; x < right; x++) {
                for (int y = bottom; y < top; y++) {
                    MapNode node = MapNodeManager.getInstance().getMapNodeRead(MapNode.toId(x, y));
                    if (!node.isBlock() && !node.isEmpty() && !nodes.contains(node)) {
                        nodes.add(node);
                    }
                }
            }
        }
        ViewMapData mapData = new ViewMapData();
        int openDay = ActivityConfManager.instance.getServerLoopOpenDay();
        for (MapNode node : nodes) {
            if (node.isCity()) {
                WorldUser wu = WorldUserManager.getInstance().getUserRead(node.getUserId());
                if (!wu.isLocalUser() && !wu.isJumpedToServer(ConstantConfig.server_id)) {
                    DeleteInvalidCityNodeEvent.addNode(node.getId());
                    continue;
                }
                List<Integer> mapMaincityView = GlobalConf.instance.getMapMaincityView();
                if (openDay >= mapMaincityView.get(0)) {
                    if (node.getUserId() != user.getId() && node.getLevel() < mapMaincityView.get(1)) {
                        if (!user.hasAlliance() || user.getAllianceId() != wu.getAllianceId()) {
                            continue;
                        }
                    }
                }
                Integer[] viewNode = createMapNodeThumbnail(user, node);
                if (viewNode != null)
                    mapData.getSimpleCities().addAll(Arrays.asList(viewNode));
            } else if (node.isAllianceCity()) {
                Integer[] viewNode = createMapNodeThumbnail(user, node);
                if (viewNode != null) {
                    mapData.getAllianceCityNodes().add(viewNode[0]);
                }
            }
        }
        return mapData;
    }

    public ViewMapData createViewportMapThumbnail(UserInfo user, long viewportNodeId) {
        Set<MapZone> zones = WorldMapManager.instance.getMapZonesNearByMapNode(viewportNodeId, 5);
        Rect rect = WorldMapManager.instance.getViewportRect(viewportNodeId, 5);
        List<MapNode> nodes = WorldMapManager.instance.findValidMapNodeInZones(zones, rect);
        ViewMapData mapData = new ViewMapData();
        for (MapNode node : nodes) {
            if (node.isCity()) {
                WorldUser wu = WorldUserManager.getInstance().getUserRead(node.getUserId());
                if (!wu.isLocalUser() && !wu.isJumpedToServer(ConstantConfig.server_id)) {
                    LoggerService.debug("found invalid cross city node {} {}", wu.getId(), node.getId());
                    DeleteInvalidCityNodeEvent.addNode(node.getId());
                    continue;
                }
                Integer[] viewNode = createMapNodeThumbnail(user, node);
                if (viewNode != null)
                    mapData.getSimpleCities().addAll(Arrays.asList(viewNode));
            } else if (node.isAllianceCity()) {
                Integer[] viewNode = createMapNodeThumbnail(user, node);
                if (viewNode != null) {
                    mapData.getAllianceCityNodes().add(viewNode[0]);
                }
            }

        }
        mapData.x = (int) rect.left;
        mapData.y = (int) rect.top;
        mapData.width = (int) (rect.right - rect.left);
        mapData.height = (int) (rect.bottom - rect.top);
        return mapData;
    }

    public ViewMapData createViewportMapData(long watchUserId, long viewportNodeId) {
        List<MarchingTroop> troops = WorldMapManager.instance.findTroopInViewport(viewportNodeId);
        List<MapNode> nodes = WorldMapManager.instance.findValidMapNodeInViewport(viewportNodeId);
        List<PortalLine> lines = WorldMapManager.instance.findPortalLineInViewport(viewportNodeId);
        ViewMapData mapData = new ViewMapData();
        for (MarchingTroop troop : troops) {
            if (troop.isAllianceBossStay()) {
                continue;
            }
            if (Time.nowLong() - troop.getEndMarchTime() > 300000) {
                TroopInfo troopInfo = TroopService.instance.getTroopInfo(troop.getUserId(), troop.getId());
                if (troopInfo == null) {
                    LoggerService.debug("found invalid marching troop {}", troop.getId());
                    continue;
                }
            }
            mapData.getTroops().add(createMarchingTroopView(troop));
        }
        for (PortalLine line : lines) {
            mapData.getPortalLines().add(createPortalLineView(line));
        }
        for (MapNode node : nodes) {
            if (node.isCity()) {
                WorldUser user = WorldUserManager.getInstance().getUserRead(node.getUserId());
                if (!user.isLocalUser() && !user.isJumpedToServer(ConstantConfig.server_id)) {
                    LoggerService.debug("found invalid cross city node {} {}", user.getId(), node.getId());
                    DeleteInvalidCityNodeEvent.addNode(node.getId());
                    continue;
                }
            }
            ViewMapNode viewNode = createMapNodeView(watchUserId, node);
            if (viewNode != null)
                mapData.getNodes().add(viewNode);
        }
        mapData.additive = false;
        Rect rect = WorldMapManager.instance.getViewportRect(viewportNodeId);
        mapData.x = (int) rect.left;
        mapData.y = (int) rect.top;
        mapData.width = (int) (rect.right - rect.left);
        mapData.height = (int) (rect.bottom - rect.top);
        return mapData;
    }

    public ViewMapCity createAllianceBuildingView(WorldAlliance alliance) {
        ViewMapCity ret = new ViewMapCity();
        ret.allianceId = alliance.getId();
        ret.allianceShortName = alliance.getShortName();
        return ret;
    }

    public Integer[] createMapNodeThumbnail(UserInfo user, MapNode node) {
        if (node.isBlock()) {
            return null;
        }
        try {
            int ak = AK.encryptXY(node.x(), node.y());
            if (node.getType() == null) {
                return null;
            } else {
                switch (node.getType()) {
                    case mapCity: {
                        WorldUser city = WorldUserManager.getInstance().getUserRead(node.getUserId());
                        if (city.getCityNodeId() != node.getId()) {
                            if (! node.isDeleted()) {
                                LoggerService.debug("found error city node, node {} user {} user city node {}", node.getId(), city.getId(), city.getCityNodeId());
                            } else {
                                LoggerService.debug("found error city node, node {} user {} user city node {}, city node is deleting", node.getId(), city.getId(),
                                        city.getCityNodeId());
                            }
                            return null;
                        }
                        //                        data.city = createMapCityThumbnailView(city);
                        int level = node.getLevel();
                        int allianceRelation = 0;
                        if (user != null) {
                            if (node.getUserId() == user.getId()) {
                                allianceRelation = 1;
                            } else if (user.hasAlliance() && user.getAllianceId() == city.getAllianceId()) {
                                WorldAlliance wa = WorldAllianceManager.getInstance().getAllianceRead(city.getAllianceId());
                                if (wa.getChiefId() == city.getId()) {
                                    allianceRelation = 2;
                                } else {
                                    allianceRelation = 3;
                                }
                            }
                        }
                        int view = (((ak << 8) | level) << 2) | allianceRelation;
                        int cityEffect = 0;
                        if (city.getCityEffect() > 0) {
                            cityEffect = city.getCityEffect();
                        } else if (GlobalType.isCitySkinTitleEffect(city.getTitleEffect())) {
                            cityEffect = city.getTitleEffect();
                        } else {
                            int kingdomMemberGid = KingdomService.instance.getKingdomMemberGid(node.getUserId());
                            if (kingdomMemberGid == GlobalType.kingdomKing.id()) {
                                cityEffect = kingdomMemberGid;
                            }
                        }
                        return new Integer[] { view, cityEffect };
                    }
                    case mapAllianceCity: {
                        AllianceMapNode allianceMapNode = (AllianceMapNode) node;
                        int level = allianceMapNode.getLevel();
                        int allianceRelation = 2;
                        if (user != null && allianceMapNode.getAllianceId() == user.getAllianceId()) {
                            allianceRelation = 1;
                        }
                        return new Integer[] { (((ak << 8) | level) << 2) | allianceRelation };
                    }
                    default:
                        return null;
                }
            }
        } catch (Exception e) {
            LoggerService.error("createMapNodeThumbnail error, node {} type {}", node.getId(), node.getType());
            LoggerService.debug("createMapNodeThumbnail error, node " + node.getId() + " type " + node.getType(), e);
            return null;
        }
    }

    public ViewMapNode createMapNodeView(long viewUserId, MapNode node) {
        if (node.isBlock()) {
            return null;
        }
        try {
            ViewMapNode data = new ViewMapNode();
            data.ak = AK.encryptXY(node.x(), node.y());
            data.id = node.getViewId();
            data.type = node.getType() == null ? null : node.getGid();
            if (node.getType() == null) {
                data.type = null;
            } else {
                switch (node.getType()) {
                case mapCity:
                    WorldUser city = WorldUserManager.getInstance().getUserRead(node.getUserId());
                    if (city.getCityNodeId() != node.getId()) {
                        if (!node.isDeleted()) {
                            LoggerService.debug("found error city node, node {} user {} user city node {}", node.getId(), city.getId(), city.getCityNodeId());
                        } else {
                            LoggerService.debug("found error city node, node {} user {} user city node {}, city node is deleting", node.getId(), city.getId(),
                                    city.getCityNodeId());
                        }
                        return null;
                    }
                    data.city = createMapCityView(city);
                    data.level = node.getLevel();
                    if (((CityNode) node).isBurning()) {
                        data.burning = true;
                    }
                    data.cityEffect = city.getCityEffect();
                    data.cityDecorationEffect = city.getCityDecorationEffect();
                    if (city.getTitleEffect() > 0) {
                        data.titleEffect = city.getTitleEffect();
                    }
                    break;
                case mapAllianceCity:
                case mapAllianceFlag:
                case mapAllianceTechBuilding1:
                case mapAllianceTechBuilding2:
                case mapAllianceTechBuilding3:
                case mapAllianceStronghold:
                case mapAlliancePortalTower:
                case mapAlliancePortalGate:
                case mapAllianceHieron:
                case mapAllianceHonourGVGBronze:
                case mapAllianceHonourGVGSilver:
                case mapAllianceHonourGVGGolden:
                case mapAllianceHonourTkBronze:
                case mapAllianceHonourTkSilver:
                case mapAllianceHonourTkGolden:
                case mapAllianceHonourSW1:
                case mapAllianceHonourSW2:
                case mapAllianceHonourSW3:
                case mapAllianceHonourSW4:
                case mapAllianceHonourSW5:
                    AllianceMapNode allianceMapNode = (AllianceMapNode) node;
                    WorldAlliance alliance = WorldAllianceManager.getInstance().getAllianceRead(allianceMapNode.getAllianceId());
                    data.city = createAllianceBuildingView(alliance);
                    data.level = allianceMapNode.getLevel();
                    if (allianceMapNode.isBurning()) {
                        data.burning = true;
                    }
                    if (allianceMapNode.getHpPercent() < 100) {
                        data.hpPercent = allianceMapNode.getHpPercent();
                    }

                    if (allianceMapNode.isActive()) {
                        data.actived = 1;
                    }
                    if (node instanceof AllianceFlagNode) {
                        data.allianceFlag = alliance.getAllianceCustomFlagStr();
                    }
                    if (node.getType() == GlobalType.mapAlliancePortalGate) {
                        data.buildLeftTime = allianceMapNode.getRebuildCdLeftTime();
                        data.burning = null;
                    }

                    int allianceTerritorySize = TerritoryManager.instance.getAllianceTerritories(alliance.getId(), false).length;
                    if (allianceTerritorySize >= GlobalConf.instance.getMinMoveCityInTerritorySize()) {
                        data.canAllianceTeleport = 1;
                    }

                    // 联盟旗帜在boss战的处理
                    if (allianceMapNode.isAllianceFlagAndBossOpen()) {
                        data.inAllianceBoss = true;
                        if (AllianceBossService.instance.isOccupiedByBoss(allianceMapNode)) {
                            data.bossInfo = createAllianceBossInfoByTroopId(allianceMapNode.getAllianceBossTroopId());
                        }

                        if (allianceMapNode.getHpPercent() <= 100) {
                            data.hpPercent = allianceMapNode.getHpPercent();
                        }
                        data.totalHp = (long) AllianceBuildingConfManager.getInstance().getAllianceBuildingConf(allianceMapNode.getGid()).getHp();
                    }

                    if (node.getType() == GlobalType.mapAlliancePortalGate || node.getType() == GlobalType.mapAlliancePortalTower) {
                        data.alliPortalGateStatus = AllianceBuildingService.instance.getAlliancePortalGateStatus(alliance.getId());
                    }

                    if (node.getType() == GlobalType.mapAllianceCity && alliance.getAllianceCitySkin() > 0) {
                        data.cityEffect = alliance.getAllianceCitySkin();
                        data.expireTime = alliance.getAllianceCitySkinLeftTime();
                    } else if (node.getType() == GlobalType.mapAllianceFlag && alliance.getAllianceFlagSkin() > 0) {
                        data.cityEffect = alliance.getAllianceFlagSkin();
                        data.expireTime = alliance.getAllianceFlagSkinLeftTime();
                    } 
                    if (node.getType() == GlobalType.mapAllianceCity && alliance.getAllianceEffectSkin() > 0) {
                        data.effectSkin = alliance.getAllianceEffectSkin();
                        data.effectSkinExpireTime = alliance.getAllianceEffectSkinLeftTime();
                    }
                    if (!StringUtil.isNullOrTrimEmpty(alliance.getFlagBuffIcon()) && node.getType() == GlobalType.mapAllianceFlag) {
                    	data.flagIconBox = alliance.getFlagBuffIcon();
                    	data.flagIconBoxExpireTime = (int)(alliance.getAllianceFlagIconBoxExpireTime()/1000);
                    }                   

                    break;
                case mapAlliAltar:
                    AlliAltarNode alliAltarNode = (AlliAltarNode) node;
                    ViewAlliance viewAlliance = WorshipService.instance.getTopNAlliance(alliAltarNode.getRankIndex());
                    if (viewAlliance != null) {
                        data.worshipData = viewAlliance;
                    } else {
                        return null;
                    }
                    break;

                case mapIronMine:
                case mapFoodMine:
                case mapRareEarthMine:
                case mapOilMine:
                case mapMojoMine:
                case mapAdvanceIronMine:
                case mapAdvanceFoodMine:
                case mapAdvanceRareEarthMine:
                case mapAdvanceOilMine:
                case mapAdvanceMojoMine:
                    ResourceNode resourceNode = (ResourceNode) node;
                    data.level = resourceNode.getLevel();
                    if (!node.getDefendTroops().isEmpty()) {
                        data.defenceTroops = new ArrayList<ViewMapDefenceTroop>();
                        for (Entry<Long, Long> entry : node.getDefendTroops().entrySet()) {
                            data.defenceTroops.add(createDefenceTroopView(entry.getKey(), entry.getValue(), node.getId()));
                        }
                    }
                    if (GlobalType.isSuperResourceNode(resourceNode.getGid())) {
                        if (resourceNode.isRecovering()) {
                            data.recovering = resourceNode.isRecovering();
                        }
                    }
                    break;
                case mapHighEnergeOreMine:
                    if (!node.getDefendTroops().isEmpty()) {
                        data.defenceTroops = new ArrayList<ViewMapDefenceTroop>();
                        for (Entry<Long, Long> entry : node.getDefendTroops().entrySet()) {
                            long troopId = entry.getKey();
                            long userId = entry.getValue();
                            if (userId == viewUserId) {
                                data.defenceTroops.add(createDefenceTroopView(troopId, userId, node.getId()));
                            }
                        }
                    }

                    //暂时没有什么特殊的需要加的内容
                    break;
                case mapBuffBuildingJGC:
                case mapBuffBuildingJQ:
                case mapBuffBuildingSCCJ:
                case mapBuffBuildingSWSYS:
                    BuffBuildingNode buffBuildingNode = (BuffBuildingNode)node;
                    data.level = buffBuildingNode.getLevel();
                    break;
                case mapTreasureMine:
                    TreasureNode treasureNode = (TreasureNode) node;
                    data.level = treasureNode.getLevel();
                    if (!node.getDefendTroops().isEmpty()) {
                        data.defenceTroops = new ArrayList<ViewMapDefenceTroop>();
                        for (Entry<Long, Long> entry : node.getDefendTroops().entrySet()) {
                            data.defenceTroops.add(createDefenceTroopView(entry.getKey(), entry.getValue(), node.getId()));
                        }
                    }
                    data.expireTime = treasureNode.getLeftTime();
                    data.belongAllianceId = treasureNode.getAllianceId();
                    break;
                case mapNpc1:
                    NpcNode npcNode = (NpcNode) node;
                    data.level = npcNode.getLevel();
                    WorldUser viewUser = WorldUserManager.getInstance().getUserRead(viewUserId);
                    if (viewUser != null && npcNode.getLevel() > viewUser.getMonsterLevel()) {
                        NpcConf conf = NpcConfManager.getInstance().getNpcConfig(node.getGid(), node.getLevel());
                        data.firstKillReward = Collections.unmodifiableList(conf.getFirstKillRewards());
                    }
                    break;
                case mapVisitNPC:
                    HalloweenNode halloweenNode = (HalloweenNode) node;
                    data.level = halloweenNode.getLevel();
                    break;
                case mapNpc5:
                case mapNpc5_1:
                case mapNpc5_2:
                    WaterMonsterNode waterMonsterNode = (WaterMonsterNode) node;
                    data.level = waterMonsterNode.getLevel();
                    data.totalHp = NpcService.instance.getNpcTotalHp(waterMonsterNode.getGid(), waterMonsterNode.getLevel());
                    NpcConf npc = NpcConfManager.getInstance().getNpcConfig(waterMonsterNode.getGid(), waterMonsterNode.getLevel());
                    WarriorConf wconf = WarriorConfManager.getInstance().getWarriorConf(npc.getSoldierGid());
                    data.leftHp = (int) (wconf.getHp() * waterMonsterNode.getHp());
                    if (node.isInBattle()) {
                        // 加入当前参战的userId
                        List<Long> battleUsers = new ArrayList<Long>();
                        Battle battle = WorldBattleManager.getInstance().getBattleRead(node.getBattleId());
                        for (BattleTroopData troopData : battle.getCurrentJoinedTroopDataList()) {
                            if (troopData.userId == UserInfo.NPC_USER) {
                                continue;
                            }
                            battleUsers.add(troopData.userId);
                        }
                        data.battleUsers = battleUsers;
                    }
                    break;
                case mapNpc7_1:
                case mapNpc7_2:
                case mapNpc7_3:
                case mapNpc7_4:
                case mapNpc7_5:
                case mapNpc7_6:
                    SummonMonsterNode summonNode = (SummonMonsterNode) node;
                    data.level = summonNode.getLevel();
                    data.totalHp = NpcService.instance.getNpcTotalHp(summonNode.getGid(), summonNode.getLevel());
                    data.expireTime = Math.max(0, summonNode.getSummonTime() + AllianceSummonDiffManager.instance.getSummonMonsterExpireTime() - Time.nowInt());
                    NpcConf summonNpcConf = NpcConfManager.getInstance().getNpcConfig(summonNode.getGid(), summonNode.getLevel());
                    WarriorConf summonWarriorConf = WarriorConfManager.getInstance().getWarriorConf(summonNpcConf.getSoldierGid());
                    data.leftHp = (int) (summonWarriorConf.getHp() * summonNode.getHp());
                    if (node.isInBattle()) {
                        // 加入当前参战的userId
                        List<Long> battleUsers = new ArrayList<Long>();
                        Battle battle = WorldBattleManager.getInstance().getBattleRead(node.getBattleId());
                        for (BattleTroopData troopData : battle.getCurrentJoinedTroopDataList()) {
                            if (troopData.userId == UserInfo.NPC_USER) {
                                continue;
                            }
                            battleUsers.add(troopData.userId);
                        }
                        data.battleUsers = battleUsers;
                    }
                    break;
                case mapNpc6_1:
                case mapNpc6_2:
                    Npc6Node npc6Node = (Npc6Node) node;
                    data.level = npc6Node.getLevel();
                    break;
                case mapNpc8:
                    PveChapterNode pveChapterNode = (PveChapterNode) node;
                    data.level = pveChapterNode.getLevel();
                    break;
                case mapActivityNpc:
                case mapActivityNpc_1:
                case mapActivityNpc_2:
                case mapActivityNpc_3:
                case mapActivityNpc_4:
                    ActivityNPCNode actNpcNode = (ActivityNPCNode) node;
                    data.level = actNpcNode.getLevel();
                    data.totalHp = NpcService.instance.getNpcTotalHp(actNpcNode.getGid(), actNpcNode.getLevel());
                    NpcConf npcConf = NpcConfManager.getInstance().getNpcConfig(actNpcNode.getGid(), actNpcNode.getLevel());
                    WarriorConf wConf = WarriorConfManager.getInstance().getWarriorConf(npcConf.getSoldierGid());
                    data.leftHp = (int) (wConf.getHp() * actNpcNode.getHp());
                    if (node.isInBattle()) {
                        // 加入当前参战的userId
                        List<Long> battleUsers = new ArrayList<Long>();
                        Battle battle = WorldBattleManager.getInstance().getBattleRead(node.getBattleId());
                        for (BattleTroopData troopData : battle.getCurrentJoinedTroopDataList()) {
                            if (troopData.userId == UserInfo.NPC_USER) {
                                continue;
                            }
                            battleUsers.add(troopData.userId);
                        }
                        data.battleUsers = battleUsers;
                    }
                    break;
                case mapWorldBoss:
                case mapWorldBossNew:
                    WorldBossNode worldBossNode = (WorldBossNode) node;
                    data.level = worldBossNode.getLevel();
                    break;
                case mapNpcArtifact1:
                    ArtifactBossNode artifactBossNode = (ArtifactBossNode) node;
                    data.level = artifactBossNode.getLevel();
                    break;
                case mapKingdom:
                    if (!node.getDefendTroops().isEmpty()) {
                        data.defenceTroops = new ArrayList<ViewMapDefenceTroop>();
                        data.defenceTroops.add(createDefenceTroopView(node.getFirstDefenceTroop(), node.getFirstDefenceUser(), node.getId()));
                    }
                    if (KingdomService.instance.findCurrentKingdomInfo() != null) {
                        data.hasKing = true;
                    }
                    List<KingdomBuff> buffList = KingdomBuffService.instance.findAllBuffFromCache();
                    for (KingdomBuff buff : buffList) {
                        if (buff.isTakeEffect()) {
                            if (GlobalType.isServerEffectSkin(buff.getGid())) {
                                data.effectSkin = buff.getGid();
                                data.effectSkinExpireTime = (int) Math.max(0, (buff.getExpireTime() - Time.nowLong()) / 1000);
                            }
                        }
                    }
                    break;
                case mapKingdomTower:
                case mapViceCityHJ:
                case mapViceCityYD:
                case mapViceCityWS:
                    if (!node.getDefendTroops().isEmpty()) {
                        data.defenceTroops = new ArrayList<ViewMapDefenceTroop>();
                        data.defenceTroops.add(createDefenceTroopView(node.getFirstDefenceTroop(), node.getFirstDefenceUser(), node.getId()));
                    }
                    break;
                case mapAllianceCarnivalCity:
                	if (!node.getDefendTroops().isEmpty()) {
                        data.defenceTroops = new ArrayList<ViewMapDefenceTroop>();
                        data.defenceTroops.add(createDefenceTroopView(node.getFirstDefenceTroop(), node.getFirstDefenceUser(), node.getId()));
                    }
                	AllianceCarnivalCityNode carnivalCityNode = (AllianceCarnivalCityNode)node;
                	data.score = carnivalCityNode.getScore();
                	WorldAlliance all = WorldAllianceManager.getInstance().getAllianceRead(carnivalCityNode.getAllianceId());
                    data.city = createAllianceBuildingView(all);
                	break;

                default:
                    break;
                }
                if (!node.getWaitingAttackTroops().isEmpty()) {
                    data.waitingAttackUsers = new ArrayList<ViewUserSimple>();
                    for (Entry<Long, Long> entry : node.getWaitingAttackTroops().entrySet()) {
                        ViewUserSimple userView = ViewService.instance.createSimplestUserInfoView(entry.getValue());
                        data.waitingAttackUsers.add(userView);
                    }
                }
                if (node.isInBattle()) {
                    Battle battle = WorldBattleManager.getInstance().getBattleRead(node.getBattleId());
                    if (battle != null && !battle.isQuickFight()) {
                        data.inBattle = true;
                        data.battleId = battle.getId();
                    }
                }
            }

            data.fog = node.hasFog();
            data.shield = node.hasProtect();
            if (node.getType() == GlobalType.mapCity) {
                WorldUser city = WorldUserManager.getInstance().getUserRead(node.getUserId());
                data.inAlliBattle = AlliBattleDataManager.instance.isJoinWar(node.getUserId()) || AllianceRaidUserManager.instance.isJoinRaid(node.getUserId()) || (city
                        .getFromServerId() == ConstantConfig.server_id && city.isJumpedCrossWar()
                        || LegendWarService.instance.isUserJoinWar(node.getUserId()) 
                        || ExpeditionWarService.instance.isUserJoinWar(node.getUserId()) || (RoyalWarService.instance.isUserJoinWar(node.getUserId()) && city.isJoinRoyalWar())
                        || SurvivalWarService.instance.isUserJoinWar(node.getUserId()));
                if(city.getWeakCityBuff() != null || city.getDefendWeakCityBuff() != null){
                	data.heroCityBuffs = Lists.newArrayList();
                	if(city.getWeakCityBuff() != null) {
                		data.heroCityBuffs.add(city.getWeakCityBuff());
                	}
                	if(city.getDefendWeakCityBuff() != null){
                		data.heroCityBuffs.add(city.getDefendWeakCityBuff());
                    }
                }
               
            } else {
                data.inAlliBattle = false;
            }

            if (viewUserId > 0 && node.needTroopCount()) {
                addTroopCountInfo(viewUserId, node, data);
            }
            return data;
        } catch (Exception e) {
            LoggerService.error("createMapNodeView error, node {} type {}", node.getId(), node.getType());
            LoggerService.debug("createMapNodeView error, node " + node.getId() + " type " + node.getType(), e);
//            e.printStackTrace();
            return null;
        }
    }

    private void addTroopCountInfo(long viewUserId, MapNode node, ViewMapNode data) {
        Map<Long, Integer> troopCountMap = node.getTroopCountMap();
        if (troopCountMap != null) {
            WorldUser viewUser = WorldUserManager.getInstance().getUserRead(viewUserId);
            if (viewUser != null) {
                long id = viewUser.hasAlliance() ? viewUser.getAllianceId() : -viewUserId;
                long nodeOwnerId = node.getNodeOwnerId();
                if (id == nodeOwnerId || troopCountMap.containsKey(id)) {
                    data.defenceMarchingCount = troopCountMap.get(nodeOwnerId);

                    int attackCount = 0;
                    for (Entry<Long, Integer> entry : troopCountMap.entrySet()) {
                        if (entry.getKey() != nodeOwnerId) {
                            attackCount += entry.getValue();
                        }
                    }
                    if (attackCount != 0) {
                        data.attackMarchingCount = attackCount;
                    }
                }
            }
        }
    }

    private ViewAllianceNPC createAllianceBossInfoByTroopId(long troopId) {
        MarchingTroop troop = MarchingTroopManager.getInstance().getTroopRead(troopId);
        long bossId = troop.getNpcId();
        WorldAllianceBossNpc npcInfo = WorldAllianceBossNpcManager.getInstance().getAllianceBossNcp(bossId, true);
        if (npcInfo == null) {
            return null;
        } else {
            ViewAllianceNPC viewNpc = new ViewAllianceNPC();
            WarriorConf conf = WarriorConfManager.getInstance().getWarriorConf(npcInfo.getGid());
            viewNpc.gid = npcInfo.getGid();
            viewNpc.hp = (int) (npcInfo.getLeftHp() * conf.getHp());
            viewNpc.totalHp = conf.getHp();
            viewNpc.level = conf.getLevel();
            long nodeId = npcInfo.getNodeId();
            viewNpc.fromX = MapNode.idToX(nodeId);
            viewNpc.fromY = MapNode.idToY(nodeId);
            return viewNpc;
        }
    }

    public RPCAddMarchingTroop.Response createAddMarchingTroopMessage(BattleTroopData troopData, MapNode mapNode) {
        RPCAddMarchingTroop.Response msg = new RPCAddMarchingTroop.Response();
        msg.marchingTroop = troopData;
        msg.battleId = mapNode.getBattleId();
        fillResponseMessage(msg);
        return msg;
    }

    public RPCGetBattleResult.Response createGetBattleResultMessage(long battleId, boolean attackerWin) {
        RPCGetBattleResult.Response msg = new RPCGetBattleResult.Response();
        msg.attackerWin = attackerWin;
        msg.battleId = battleId;
        fillResponseMessage(msg);
        return msg;
    }

    public RPCSendQuickFightBattleResult.Response createSendQuickFightBattleResult(long troopId, boolean attackerWin) {
        RPCSendQuickFightBattleResult.Response msg = new RPCSendQuickFightBattleResult.Response();
        msg.troopId = troopId;
        msg.attackerWin = attackerWin;
        fillResponseMessage(msg);
        return msg;
    }

    public RPCRetreatBattle.Response createRetreatBattleMessage(BattleRetreatUser data, MapNode mapNode) {
        RPCRetreatBattle.Response response = new RPCRetreatBattle.Response();
        response.user = data;
        response.battleId = mapNode.getBattleId();
        fillResponseMessage(response);
        return response;
    }

    public RPCDeleteMarchingTroop.Response createDeleteMarchingTroopMessage(long troopId, long battleId) {
        RPCDeleteMarchingTroop.Response msg = new RPCDeleteMarchingTroop.Response();
        msg.troopId = troopId;
        msg.battleId = battleId;
        fillResponseMessage(msg);
        return msg;
    }

    public RPCSync.Response createSyncViewMessage(CommonResponse commonResponse) {
        RPCSync.Response msg = new RPCSync.Response();
        msg.commonResponse = commonResponse.getMessage();
        fillResponseMessage(msg);
        return msg;
    }

    public RPCUpdateSpeedUpAllianceBattleTroop.Response createUpdateSpeedUpAllianceBattleTroopMessage(TroopInfo troopInfo) {
        RPCUpdateSpeedUpAllianceBattleTroop.Response response = new RPCUpdateSpeedUpAllianceBattleTroop.Response();
        response.id = troopInfo.getId();
        response.timeleft = troopInfo.getTimeLeft() / 1000;
        response.totalTime = troopInfo.getTotalTime() / 1000;
        response.arriveTime = troopInfo.getEndMarchTime();
        fillResponseMessage(response);
        return response;
    }

    public ViewReinforceTroop createReinforceTroopMessage(long id, long userId, String userName, Map<Integer, Integer> soldiers) {
        ViewReinforceTroop msg = new ViewReinforceTroop();
        msg.id = id;
        msg.userId = userId;
        msg.userName = userName;
        msg.soldiers = GameUtility.convertMapToIntList(soldiers);
        return msg;
    }

    public List<ViewReinforceTroop> createAllReinforceToopMessage(List<TroopInfo> troops) {
        List<ViewReinforceTroop> result = new ArrayList<ViewReinforceTroop>();
        for (TroopInfo troop : troops) {
            UserInfo frieds = AccountService.instance.getUserInfo(troop.getUserId());
            result.add(createReinforceTroopMessage(troop.getId(), troop.getUserId(), frieds.getName(), troop.getSoldiers()));
        }
        return result;
    }

    public ViewUserPowerStat createUserPowerStatMsg(long uid) {
        ViewUserPowerStat msg = new ViewUserPowerStat();
        UserPowerStatistic power = UserStatisticService.instance.getPowerStatByUid(uid);
        if (power != null) {
            msg.troop = power.getTroop();
            msg.building = power.getBuilding();
            msg.academyTech = power.getAcademyTech();
            msg.defence = power.getDefence();
            msg.equip = power.getEquip();
            msg.lord = power.getPure();
            msg.pet = power.getPet();
            msg.hero = power.getHero();
            msg.armament = power.getArmament();
            msg.zombieGenePower = power.getZombieGenePower();
            msg.badge = power.getBadge();
            msg.decorate = power.getDecorate();
            msg.fighter = power.getFighter();
        }
        return msg;
    }

    public ViewUserBattleStat createUserBattleStatMsg(long uid) {
        ViewUserBattleStat msg = new ViewUserBattleStat();
        UserBattleStatistic stat = UserStatisticService.instance.getBattleStatByUid(uid);
        if (stat != null) {
            msg.winCount = stat.getWinCount();
            msg.loseCount = stat.getLoseCount();
            msg.attackWin = stat.getAttackWin();
            msg.attackLose = stat.getAttackLose();
            msg.defenceWin = stat.getDefenceWin();
            msg.detectCount = stat.getDetectCount();
            msg.killCount = stat.getKillCount();
            msg.deathCount = stat.getDeathCount();
            msg.cureCount = stat.getCureCount();
        }
        return msg;
    }

    public ViewWallInfo createWallInfoView(long uid) {
        WallInfo wall = WallService.instance.getWallInfoByUid(uid);
        ViewWallInfo msg = new ViewWallInfo();
        msg.hp = wall.getHp();
        msg.burning = wall.isBurning();
        if (wall.isBurning()) {
            msg.burningTimeLeft = wall.getFinishBurnTime() - Time.nowInt();
        }
        msg.puppetMap = GameUtility.convertMapToIntList(wall.getPuppetMap());
        return msg;
    }

    public ViewTask createViewTask(long userId, int taskId) {
        UserTaskConf conf = ConfigManager.getInstance().getUserTaskConfMap().get(taskId);

        List<UserTask> tasks = UserTaskService.instance.findByOwnerId(UserTask.class, userId);

        ViewTask vt = new ViewTask();
        vt.id = taskId;
        for (UserTask task : tasks) {
            if (task.getLine() == conf.getTaskLine()) {
                vt.progress = Math.min(conf.getTargetCount(), task.getTarget());
                if (task.getTasks().containsKey(taskId)) {
                    if (task.getTasks().get(conf.getTaskId()) == TaskStatus.rewarded.id()) {
                        vt.status = TaskStatus.rewarded;
                    } else {
                        vt.status = conf.getTargetCount() > task.getTarget() ? TaskStatus.active : TaskStatus.unRewarded;
                    }
                } else {
                    vt.status = conf.getTargetCount() > task.getTarget() ? TaskStatus.active : TaskStatus.unRewarded;
                }
            }
        }
        vt.line = conf.getTaskLine();
        return vt;
    }

    public ViewAlliance createAllianceSimplestViewWithoutDB(WorldAlliance alliance) {
        ViewAlliance view = new ViewAlliance();
        view.id = alliance.getId();
        view.name = alliance.getName();
        view.shortName = alliance.getShortName();
        view.flag = alliance.getAllianceCustomFlagStr();
        return view;
    }

    public ViewAlliance createAllianceSimplestView(WorldAlliance alliance) {
        ViewAlliance view = createAllianceSimplestViewWithoutDB(alliance);
        view.maxMemberCount = AllianceService.instance.getAllianceMemberMaxCount(alliance.getId());
        AllianceInfo allianceInfo = AllianceService.instance.getAllianceInfo(alliance.getId());
        if (allianceInfo.getMinCityLevel() > 0)
            view.minCityLevel = allianceInfo.getMinCityLevel();
        if (allianceInfo.getMinPower() > 0)
            view.minPower = allianceInfo.getMinPower();
        return view;
    }

    public ViewAlliance createAllianceSimpleView(WorldAlliance alliance) {
        AllianceInfo allianceInfo = AllianceService.instance.getAllianceInfo(alliance.getId());
        ViewAlliance view = createAllianceSimplestView(alliance);
        if (alliance.getChiefId() != 0) {
            view.chiefInfo = ViewService.instance.createSimpleUserInfoView(alliance.getChiefId());
        }
        view.memberCount = alliance.getMemberCount();
        view.power = alliance.getPower();
        view.language = alliance.getLanguage().id();
        view.announcement = allianceInfo.getAnnouncement();
        view.territory = TerritoryManager.instance.getAllianceTerritories(alliance.getId(), false).length;
        view.rank = RankingManager.instance.get(RankInfoType.AlliancePower).findById(alliance.getId()).getIndex();
        view.needVerify = allianceInfo.isNeedVerify();
        view.maxMemberCount = AllianceService.instance.getAllianceMemberMaxCount(alliance.getId());
        AllianceBuildingInfo allianceMainCity = AllianceBuildingService.instance.getAllianceBuilding(alliance.getId(), GlobalType.mapAllianceCity);
        if(allianceMainCity != null){
            view.mainCityLevel = allianceMainCity.getLevel();
        }else{
            view.mainCityLevel = -1;
        }
        view.honorBuildingGid = alliance.getAllianceHonorBuildingGid();
        view.alliSeasonPopularity = alliance.getSeasonPopularity();
        view.alliAnnualPopularity = alliance.getAnnualPopularity();
        view.alliIndiSeasonPopularity = alliance.getAlliIndiSeasonPopularity();
        view.alliIndiAnnualPopularity = alliance.getAlliIndiAnnualPopularity();
        view.alliPopularityRewardStage = PopularityService.instance.getCurrSeasonAlliRewardStage(alliance.getId());
        view.flagBuffIconGid = alliance.getFlagBuffIconGid();
        view.flagIconBox = alliance.getFlagBuffIcon();
        view.flagIconBoxExpireTime = alliance.getAllianceFlagIconBoxTimeList();
        return view;
    }
    
    public ViewUserSimple createAllianceMemberView(AllianceMember member) {
        ViewUserSimple userView = this.createSimplestUserInfoView(member.getUserId());
        WorldUser user = WorldUserManager.getInstance().getUserRead(member.getUserId());
        userView.power = user.getPower();
        userView.lastOnlineTime = (int) (Time.nowLong() / 1000 - user.getLastSyncTime());
        userView.allianceRank = member.getRank();
        userView.allianceOfficer = member.getOfficer().id();
        userView.kingdomMemberGidSimple = KingdomService.instance.getKingdomMemberGid(member.getUserId());
        if (KingdomService.instance.isCurrentKingHelper(member.getUserId())) {
        	userView.kingdomMemberGidSimple = GlobalType.kingdomHelper.id();
        }
        return userView;
    }
    
    public ViewUserSimple createAllianceMemberView(long userId) {
        ViewUserSimple userView = this.createSimplestUserInfoView(userId);
        WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
        userView.power = user.getPower();
        userView.lastOnlineTime = (int) (Time.nowLong() / 1000 - user.getLastSyncTime());
        AllianceMember ret = AllianceService.instance.getAllianceMember(user.getAllianceId(), userId);
        userView.allianceRank = ret == null ? 0 : ret.getRank();
        userView.allianceOfficer = ret == null ? AllianceOfficer.none.id() : ret.getOfficer().id();
        userView.kingdomMemberGidSimple = KingdomService.instance.getKingdomMemberGid(userId);
        if (KingdomService.instance.isCurrentKingHelper(userId)) {
        	userView.kingdomMemberGidSimple = GlobalType.kingdomHelper.id();
        }
        return userView;
    }

    public void fillBindInfo(long userId, ViewUserSimple viewMessage) {
        viewMessage.bindRewardChannels = AccountExtService.instance.getBindRewardChannels(userId);
        viewMessage.bindChannels = AccountService.instance.getBindChannelsView(userId);
    }

    public ViewUser createUserAllView(long uid) {
        ViewUser viewMessage = new ViewUser();
        UserInfo user = AccountService.instance.getUserInfo(uid);
        if (user.isLocalUser()) {
            if (!user.isAgreeGdpr()) {
                viewMessage.openConfirmGdpr = true;
            }
            viewMessage.openFunctionStep = user.getOpenFunctionStep();
            viewMessage.openFunctionSteps = AccountService.instance.findUserOpenFunction(user.getId()).getSteps();
            viewMessage.worldStageReward = user.getWorldStageReward();
            viewMessage.userInfo = ViewService.instance.createUserInfoView(uid);
            viewMessage.userInfo.signature = AccountExtService.instance.getSignature(user.getId());
            viewMessage.userInfo.anonymousSendPackageGift = AccountExtService.instance.getAnonymousSendPackageGift(user.getId());

            fillBindInfo(uid, viewMessage.userInfo);

            viewMessage.userInfo.militaryLevel = user.getMilitaryLevel();
            viewMessage.userInfo.militaryXp = user.getMilitaryXp();
            viewMessage.userInfo.level = user.getLevel();
            viewMessage.userInfo.channel = user.getBindChannel();
            viewMessage.userInfo.channelUId = user.getChannelUserId();
            
            if (user.isJumpedCrossWar()) {
                viewMessage.x = MapNode.idToX(user.getJumpedCityNodeId());
                viewMessage.y = MapNode.idToY(user.getJumpedCityNodeId());
            } else {
                viewMessage.x = MapNode.idToX(user.getCityNodeId());
                viewMessage.y = MapNode.idToY(user.getCityNodeId());
            }
            
            UserInfoExt userInfoExt = AccountExtService.instance.findUserInfoExt(user.getId());
            if (userInfoExt != null && userInfoExt.getLegendWarId() > 0) {
                viewMessage.x = userInfoExt.getLegendWarX();
                viewMessage.y = userInfoExt.getLegendWarY();
            }
            
            if (userInfoExt != null && userInfoExt.getExpeditionWarId() > 0) {
                viewMessage.x = userInfoExt.getExpeditionWarX();
                viewMessage.y = userInfoExt.getExpeditionWarY();
            }
            
            if (userInfoExt != null && userInfoExt.getRoyalWarId() > 0 && userInfoExt.isJoinRoyalWar()) {
                viewMessage.x = userInfoExt.getRoyalWarX();
                viewMessage.y = userInfoExt.getRoyalWarY();
            }
            viewMessage.titanSkinQueenPopup = !SystemConfigService.instance.isOpenTitanSkinQueenPopup() ? 1 : 
                CityService.instance.getCityLevel(user.getId()) < 7 ? 1 : userInfoExt.getTitanSkinQueenPopup();
            viewMessage.titanSkinPopupRewarded = !SystemConfigService.instance.isOpenTitanSkinPopup() ? 1 : 
                viewMessage.titanSkinQueenPopup == 0 ? 1 : userInfoExt.getTitanSkinPopupRewarded();
            viewMessage.fighterSkinPopupRewarded = userInfoExt.getFighterSkinPopupRewarded();
            viewMessage.userTitanAd = AccountService.instance.getUserTitanAdPopup(user.getId());
            viewMessage.userFighterSkinAd = AccountService.instance.getUserFighterSkinAdPopup(user.getId());
            viewMessage.userHeroSkinAd = HeroService.instance != null
                    ? HeroService.instance.getUserHeroSkinAdPopup(user.getId())
                    : Lists.<Integer>newArrayList();
            viewMessage.isFighterOpen = SystemConfigService.instance.isFighterOpen();
            
            viewMessage.realServerId = user.getFromServerId();
            viewMessage.realX = user.getRealX();
            viewMessage.realY = user.getRealY();
            List<ViewBuilding> buildingList = ViewService.instance.createBuildingsView(uid);
            for (ViewBuilding buildingMessage : buildingList) {
                viewMessage.add(buildingMessage);
            }
            viewMessage.food = user.getTotalRes(GlobalType.food);
            viewMessage.oil = user.getTotalRes(GlobalType.oil);
            viewMessage.beck = user.getBeck();
            viewMessage.zcoin = user.getZcoin();
            viewMessage.pcoin = user.getPcoin();
            viewMessage.luckCoin = user.getLuckCoin();
            viewMessage.crystalCoin = user.getCrystalCoin();
            viewMessage.prayerCard = user.getPrayerCard();
            viewMessage.endlessCoin = user.getEndlessCoin();
            viewMessage.magicCrystal = user.getMagicCrystal();
            viewMessage.refugee = RefugeeService.instance.findRefugee(user.getId()).getCount();

            int cityLvl = CityService.instance.getCityLevel(uid);
            if (cityLvl >= ResourceMineManager.instance.getRareEarthMineUnlockLvl())
                viewMessage.rareEarth = user.getTotalRes(GlobalType.rareEarth);
            if (cityLvl >= ResourceMineManager.instance.getIronMineUnlockLvl())
                viewMessage.iron = user.getTotalRes(GlobalType.iron);
            if (cityLvl >= GlobalConf.instance.getHighEnergeOreOpenLevel()) {
                viewMessage.highEnergeOre = user.getHighEnergeOre();
            }
            viewMessage.army = ViewService.instance.createArmyViewById(uid);
            viewMessage.wall = ViewService.instance.createWallInfoView(uid);
            viewMessage.mojo = user.getMojoAndFreeMojo();
            viewMessage.aozCoin = user.getAOZCoinAndFreeAOZCoin();
            viewMessage.xp = user.getXp();
            viewMessage.neverJoinAlliance = user.neverJoinAlliance();
            viewMessage.finishAllianceMoveCity = user.getFinishAlliancMoveCity();

            viewMessage.powerStat = ViewService.instance.createUserPowerStatMsg(uid);
            viewMessage.battleStat = ViewService.instance.createUserBattleStatMsg(uid);
            AcademyTech tech = AcademyTechService.instance.getAcademyTech(uid);
            viewMessage.academyTech = AcademyTechService.instance.getAcademyTechData(tech);
            viewMessage.vehicleTech = VehicleTechService.instance.getTech(uid);
            viewMessage.defenceTowerTech = DefenceTowerService.instance.getTech(uid);
            viewMessage.techEffects = CityService.instance.getUserEffects(user);
            viewMessage.items = ViewService.instance.createViewItems(user);
            viewMessage.valleyItems = ViewService.instance.createViewValleyWarItems(user);
            viewMessage.tkItems = ViewService.instance.createViewTkWarItems(user);
            viewMessage.iconBoxList = UserAchieveService.instance.getIconBoxs(user.getId());
            viewMessage.chatSkinList = CityService.instance.getViewChatSkin(user);

            viewMessage.xp = user.getXp();

            if (user.hasAlliance()) {
                viewMessage.helpCount = AllianceHelpService.instance.getAllianceHelpListCount(user.getId());
                if (AllianceService.instance.isAllianceManager(user.getId())) {
                    viewMessage.memberRequestCount = AllianceRequestService.instance.getAllianceMemberRequestList(user.getAllianceId()).size();
                }
            }
            viewMessage.stamina = user.getStamina();
            viewMessage.allianceScore = AllianceService.instance.getUserDonate(user.getId()).getScore();
            viewMessage.noviceProtect = user.getNoviceProtectInt();
            viewMessage.alliShopTarget = AllianceItemService.instance.getTargetNum(user.getAllianceId(), user.getId());
            // 图腾
            viewMessage.userTech = UserTechService.instance.getTech(user.getId());
            viewMessage.materials = MaterialService.instance.getMaterialViews(user.getId());
            viewMessage.equips = EquipService.instance.getEquips(user.getId());
            viewMessage.diamonds = EquipService.instance.getDiamondViews(user.getId());
            viewMessage.skillPoints = UserTechService.instance.calcLeftTechPoint(user.getId());
            viewMessage.wears = EquipService.instance.getWearEquipIds(user.getId());

            viewMessage.zombiePetPoints = ZombiePetService.instance.calcLeftTechPointWithGene(user.getId());
            //viewMessage.zombieTech = ZombiePetService.instance.getTech(user.getId());
            viewMessage.zombieGene = ZombiePetService.instance.getGene(user.getId());
            viewMessage.zombieGeneTutorialState = ZombiePetService.instance.getGeneTutorialState(user.getId());
            viewMessage.zombieHospitalFluid = ZombiePetService.instance.getZombieHospitalFluid(user);
            viewMessage.zombieSoliderUseInDefence = ZombiePetService.instance.getZombieSoliderUseInDefence(user);
            viewMessage.zombieStory = ZombiePetService.instance.getZombieSoliderStoryStep(user);
            viewMessage.zombiePetSkills = this.createViewZombiePetSkills(user.getId());

            viewMessage.heros = this.createAllHeroView(user.getId());
            viewMessage.heroSkins = this.createAllHeroSkinView(user.getId());
            viewMessage.heroSkills = this.createAllHeroSkillView(user.getId());
            viewMessage.heroOfficer = this.createHeroOfficerView(user.getId());
            viewMessage.heroSuperAttributes = this.createAllHeroSuperAttribute(user.getId());
            HeroRecruit recruit = HeroService.instance.getHeroRecruit(user.getId());
            viewMessage.freeCommonRecruitCount = Math.max(0, GlobalConf.instance.getFreeCommonRecruitCount() - recruit.getDailyFreeCommonCount());
            if (viewMessage.freeCommonRecruitCount > 0) {
                viewMessage.freeCommonRecruitCD = Math.max(0, recruit.getLastFreeCommonTime() + GlobalConf.instance.getFreeCommonRecruitCD() - Time.nowInt());
            }
            
            viewMessage.zombiePets = this.createAllZombiePetsView(user.getId());
            viewMessage.zombieHospital = this.createZombieHospitalView(user.getId());
            
            viewMessage.titans = this.createAllTitanView(user.getId());

            TutorialInfo tutorial = TutorialService.instance.findById(user.getId());
//            if (!tutorial.isFinish()) {
//            }
            viewMessage.tutorial = Lists.newArrayList(tutorial.getStep());
            
            viewMessage.finishTutorial = tutorial.getFinishStatus();
            
            viewMessage.reinforced = MapNodeManager.getInstance().isReinfored(MapNodeManager.getInstance().getMapNodeRead(user.getCityNodeId())) ? 1 : 0;
            viewMessage.lands = UserLandService.instance.findLand(user.getId()).lands();
            viewMessage.openBlocks = UserLandService.instance.getOpenBlocks(user.getId());
            viewMessage.allianceRelations = AllianceRelationService.instance.getAllianceRelationList(user.getAllianceId());

            viewMessage.switches = UserSwitchService.instance.getUserSwithList(user.getId());
            viewMessage.blackList = BanService.instance.getBlackList(user.getId());

            UserVip userVip = UserVipService.instance.find(user.getId());
            viewMessage.vipXp = userVip.getXp();
            viewMessage.vipTodayXp = ConfigManager.getInstance().getVipXpConfMap().get(userVip.getLoginTimes()).getXp();

            OnlineReward online = OnlineRewardService.instance.findByUserId(user.getId());
            viewMessage.signInDays = online.getSignInDays();
            viewMessage.signInShowPanel = online.showPanel();
            
            UserSwitch userSwitch = UserSwitchService.instance.findByUserId(user.getId());

            List<Integer> lans = GameLanguage.getIds();
            GameUtility.removeListElements(lans, userSwitch.getUntransLanguages());
            viewMessage.autoLanguage = lans;

            viewMessage.uploadIconTime = UserIconService.instance.findUserIcon(user.getId()).getNextUploadTime();
            Map<String, Object> extraInfoMap = Maps.newHashMap();
            viewMessage.pacakgePaymentConfs = PaymentService.instance.getUserPackagePaymentConf(user, extraInfoMap);
            viewMessage.aiHelpLabel = (String) extraInfoMap.get("AiHelpLabel");
            if (extraInfoMap.containsKey("payAmount") && userInfoExt != null) {
                userInfoExt.setPaymentSum((Float) extraInfoMap.get("payAmount"));
                AccountExtService.instance.update(userInfoExt);
            }
            viewMessage.popPackGid = AccountExtService.instance.popPackGid(user.getId(), viewMessage.pacakgePaymentConfs);
            viewMessage.mojoPaymentConfs = PaymentService.instance.getUserMojoPaymentConfs(user);
            viewMessage.aozCoinPaymentConfs = PaymentService.instance.getUserAOZCoinPaymentConfs(user);
            viewMessage.aozCoinExPaymentConfs = PaymentService.instance.getUserAOZCoinExPaymentConfs(user);
            viewMessage.newLotteryPaymentConfs = PaymentService.instance.getUserNewLotteryPaymentConfs(user);
            viewMessage.wechatPay = WeChatPayService.instance.isOpenWechatPay() ? 1 : 0;
            viewMessage.monthCard = FadeCardService.instance.getAllMonthCards(user);
            viewMessage.fundCard = PaymentService.instance.createFundCardView(user);
            try {
                viewMessage.firstPurchasePayment = com.camelgames.doomsdayserver.gameplay13885.FirstPurchaseKaidiService.instance
                        .buildFirstPurchasePaymentView(user);
            } catch (RuntimeException failure) {
                LoggerService.error("Optional first purchase view unavailable");
            }
            viewMessage.battlePassCard = PaymentService.instance.createBattlePassCardView(user);
            viewMessage.newBattlePassCard = PaymentService.instance.createNewBattlePassCardView(user);
            viewMessage.viewHandOfMidasBuyItems = DungeonExplorerActivityManager.instance.getViewsForBuyWhenLogin(user);
            viewMessage.allianceBountyPayment = PaymentService.instance.createAllianceBountyPaymentView(user);
            viewMessage.valleyWarPayment = PaymentService.instance.createValleyWarPaymentView(user);
            viewMessage.tkWarPayment = PaymentService.instance.createTkPaymentView(user);
            viewMessage.royalWarPayment = PaymentService.instance.createRoyalWarPaymentView(user);
            viewMessage.survivalWarPayments = PaymentService.instance.createSurvivalWarPaymentView(user);
            viewMessage.tkHuntTreasurePayments = PaymentService.instance.createTkHuntTreasurePaymentView(user);
            viewMessage.groupPurchasingAlliancePayment = PaymentService.instance.createGroupPurchasingAlliancePaymentView(user);
            viewMessage.groupPurchasingServerPayment = PaymentService.instance.createGroupPurchasingServerPaymentView(user);
            viewMessage.catchFishPay = PaymentService.instance.createCatchFishPaymentView(user);
            viewMessage.catchFishFoodPay = PaymentService.instance.createCatchFishFoodPaymentView(user);
            viewMessage.collectHeroPayments = PaymentService.instance.createCollectHeroPaymentView(user);
            viewMessage.constructPay = PaymentService.instance.createConstructPaymentView(user);
            viewMessage.luckyDrawPayments = PaymentService.instance.createLuckyDrawPaymentView(user);
            viewMessage.monopolyPay = PaymentService.instance.createMonopolyPaymentView(user);
            viewMessage.inCityWarPayments = PaymentService.instance.createInCityWarPaymentView(user);
            viewMessage.mainCityBPPay = PaymentService.instance.createMainCityBPPaymentView(user);
//            viewMessage.titanActivePayment = PaymentService.instance.createTitanActivePaymentView(user);
            viewMessage.bigHitBuyItem = PaymentService.instance.createBigHitPaymentView(user);
            viewMessage.cumuLoginBuyItem = PaymentService.instance.createCumuLoginPaymentView(user);
            viewMessage.acCumuLoginBuyItem = PaymentService.instance.createAcCumuLoginPaymentView(user);
            UserPveInfo pveInfo = NpcService.instance.getUserPveInfo(user);
            viewMessage.monsterLevel = pveInfo.getMonsterLevel();
            viewMessage.relicLeftCount = pveInfo.getRelicLeftCount();
            viewMessage.groupActConfs = CycleGroupRankActManager.instance.getValidActivitys(user);
            viewMessage.challengeLeftCount = pveInfo.getChallengeLeftCount();
            viewMessage.hideWarTypes = userSwitch.getHideWarTypes();
            viewMessage.thirdAnniversaryPop = ThirdAnniversaryActivityManager.instance.isPopWindow(user);
            viewMessage.actCollectionPop = ActCollectionActivityManager.instance.isPopWindow(user.getId());
            viewMessage.cityLvGiftPackage = ItemService.instance.hasCityLvGiftPackage(user.getId());
            viewMessage.stWarHospitalPay = PaymentService.instance.createSTWarHospitalPaymentView(user);
            viewMessage.fourthAnniversaryBpPay = PaymentService.instance.createFourthAnniversaryBpView(user);
            viewMessage.unrivaledTalentPay = PaymentService.instance.createUnrivaledTalentPaymentView(user);
            viewMessage.viewTrialPayments = PaymentService.instance.createTrialPaymentView(user);
            viewMessage.viewUraniumWishCardPayment = PaymentService.instance.createUraniumWishCardPaymentView(user);
            viewMessage.viewHeroLotteryPayments = PaymentService.instance.createHeroLotteryPaymentView(user);
            viewMessage.viewFifthAnniversaryGiveFlowerPayment = PaymentService.instance.createFifthAnniversaryPaymentView(user);
            viewMessage.viewSignBattlePassPayment = PaymentService.instance.createSignBattlePassPaymentView(user);
            viewMessage.viewUnrivaledMonthlyPayment = PaymentService.instance.createUnrivaledMonthlyPaymentView(user);
            viewMessage.viewExpeditionWarPreparePayment = PaymentService.instance.createExpeditionWarPaymentView(user);

            int recommendTaskId = UserTaskService.instance.getRecommendTaskId(uid);

            Set<ViewTask> allTasks = UserTaskService.instance.getNotifyTask(uid);
            if (recommendTaskId != 0) {
                allTasks.add(ViewService.instance.createViewTask(uid, recommendTaskId));
            }
            for (ViewTask vt : allTasks) {
                viewMessage.add(vt);
            }
            viewMessage.recommendTaskId = recommendTaskId;

            viewMessage.cityBuffs = Lists.newArrayList();
            List<CityBuff> effects = CityBuffService.instance.findByOwnerId(CityBuff.class, user.getId());
            for (CityBuff buff : effects)
                viewMessage.cityBuffs.add(ViewService.instance.createViewCityBuff(buff));

            viewMessage.dailyTaskBox = UserDailyTaskService.instance.getUnRewardBoxSize(user);
            viewMessage.joinAllianceTime = AllianceService.instance.getJoinAllianceTime(user.getId());
            viewMessage.banChatForever = BanService.instance.isBanChatForver(user.getId());
            viewMessage.banChatEndTime = BanService.instance.getBanChatEndTime(user.getId());
            viewMessage.banChatType = BanService.instance.getBanChatType(user.getId()).id();
            viewMessage.openAllLanguage = AccountExtService.instance.isOpenAllLanguage(user.getId());
            List<ViewSkill> viewSkills = createViewSkills(user.getId());
            for (ViewSkill skill : viewSkills) {
                viewMessage.add(skill);
            }
            viewMessage.kingdomWar = KingdomWarService.instance.getKingdomWarView();
            viewMessage.viewViceCityWar = ViceCityWarService.instance.getViceCityWarView();
            viewMessage.alliancePoint = AllianceService.instance.getAlliancePoint(user.getId());
            viewMessage.worship = WorshipService.instance.getWorshipStatus(user.getId());
            viewMessage.tags = UserTagService.instance.getViewUserTags(user.getId());
            viewMessage.setKing = KingdomService.instance.getSetKing(user.getId());
            viewMessage.kingdomMemberGid = KingdomService.instance.getKingdomMemberGid(user.getId());
            viewMessage.kingdomHelperGid = KingdomService.instance.getKingdomHelperGid(user.getId());
            if (KingdomService.instance.isCurrentKing(user.getId()) || KingdomService.instance.isCurrentKingHelper(user.getId())) {
                KingdomInfo kingdomInfo = KingdomService.instance.findCurrentKingdomInfo();
                viewMessage.kingdomPackageNum = GameUtility.convertMapToIntList(kingdomInfo.getPackages());
            }
            viewMessage.fbInviteeCount = InviteService.instance.getUserInviteList(user.getId()).size();
            viewMessage.allianceBuildingBurnNum = AllianceBuildingService.instance.getAllianceBuildingBurnNumByUserId(user.getId());
            viewMessage.auditFamilyNum = AllianceRelationRequestService.instance.getAuditNum(user.getId());
            viewMessage.kingInfo = ViewService.instance.createKingInfoView();
            viewMessage.setViceCityChief = ViceCityWarService.instance.getSetViceCityChief(user.getId());
            viewMessage.viceCityChiefGid = ViceCityWarService.instance.getViceCityChiefGid(user.getId());
            viewMessage.topAllianceAgenda = AllianceAgendaService.instance.getTopAllianceAgenda(user);
            viewMessage.viewPopPanelSuitAct = PopPanelSuitActivityService.instance.getSuitView(user.getId());
            viewMessage.commonPopPanel = CommonPopPanelActivityService.instance.checkPanel(user);
            viewMessage.heroLotteryCoin = HeroLotteryActivityService.instance.getCoinCount(user);
            List<ActivityExhibitionItem> actExhibitionList = new ArrayList<ActivityExhibitionItem>();
            ActivityExhibitionItem allianceBossActItem = AllianceBossService.instance.getActivityExhibitionItem(user.getId());
            if (allianceBossActItem != null) {
                actExhibitionList.add(allianceBossActItem);
            }
            actExhibitionList.addAll(ActivityConfManager.instance.getActivityExhibitionList(user.getLanguage()));
            ActivityExhibitionItem openServerActItem = OpenServerActivityManager.instance.getCurrentActItem(user);
            if (openServerActItem != null) {
                actExhibitionList.add(openServerActItem);
            }
            ActivityExhibitionItem openFundActItem = OpenFundActivityManager.instance.getCurrentActItem(user);
            if (openFundActItem != null) {
                actExhibitionList.add(openFundActItem);
            }
            ActivityExhibitionItem openWishActItem = OpenWishActivityManager.instance.getCurrentActItem(user);
            if (openWishActItem != null) {
                actExhibitionList.add(openWishActItem);
            }

            ActivityExhibitionItem dungeonExplorerActItem = DungeonExplorerActivityManager.instance.getValidActivityExhibitionItem(user.getLanguage(),
                    user.getId());
            if(dungeonExplorerActItem != null){
                actExhibitionList.add(dungeonExplorerActItem);
            }
            actExhibitionList.addAll(ChristmasGiftActivityManager.instance.getValidActivityExhibitionItems(user));
            actExhibitionList.addAll(RealmTaskActivityManager.instance.getActivityExhibitionItems(user));
            actExhibitionList.addAll(FirstPayActivityManager.instance.getActivityExhibitionItems(user));
            actExhibitionList.addAll(CastleUpgradeActivityManager.instance.getValidActivityExhibitionItems(user.getId()));
            actExhibitionList.addAll(RealmExciteActivityManager.instance.getActivityExhibitionItems(user));
            actExhibitionList.addAll(LuckyDrawActivityManager.instance.getActivityExhibitionItems(user));
            actExhibitionList.addAll(SlaughterCarnivalActivityManager.instance.getActivityExhibitionItems(user));
            actExhibitionList.addAll(FollowCamelActivityManager.instance.getValidActivityExhibitionItems(user.getId()));
            actExhibitionList.addAll(AuctionActivityManager.instance.getValidActivityExhibitionItems(user));
            actExhibitionList.addAll(SurveyQueAnsActivityManager.instance.getActivityExhibitionItems(user));
            actExhibitionList.addAll(CrossLabaActivityManager.instance.getValidActivityExhibitionItems(user.getId()));
            List<ActivityExhibitionItem> lwItems = LegendWarActivityManager.instance.getValidActivityExhibitionItems(user.getId());
            actExhibitionList.addAll(lwItems);
            actExhibitionList.addAll(DecorateChrisTreeActivityManager.instance.getValidActivityExhibitionItems(user.getId()));
            actExhibitionList.addAll(FeedBoxActivityManager.instance.getValidActivityExhibitionItems(user.getId()));
            actExhibitionList.addAll(NewBattlePassActivityManager.instance.getValidActivityExhibitionItems(user));
            actExhibitionList.addAll(ExpeditionWarActivityManager.instance.getValidActivityExhibitionItems(user.getId()));
            actExhibitionList.addAll(ExpeditionWarActivityManager.instance.getValidPrepareActivityExhibitionItems(user.getId()));
            //添加华丽登录活动展示
            actExhibitionList.addAll(CumulativeLoginActivityManager.instance.getValidActivityItems(user.getId()));
            actExhibitionList.addAll(InCityWarActivityManager.instance.getActivityExhibitionItems(user));
            actExhibitionList.addAll(ValleyWarActivityManager.instance.getValidActivityExhibitionItems(user.getId()));
            actExhibitionList.addAll(GroupPurchasingActivityManager.instance.getValidActivityExhibitionItems(user.getId()));
            actExhibitionList.addAll(ThreeKingdomActivityManager.instance.getValidActivityExhibitionItems(user.getId()));
            actExhibitionList.addAll(BuildActivityManager.instance.getValidActivityExhibitionItems(user.getId()));
            actExhibitionList.addAll(AnniversaryCakeActivityManager.instance.getValidActivityExhibitionItems(user.getId()));
            actExhibitionList.addAll(MonopolyManager.instance.getValidActivityExhibitionItems(user.getId()));
            actExhibitionList.addAll(MainCityBPActivityManager.instance.getValidActivityExhibitionItems(user.getId()));

            List<ActivityExhibitionItem> newCycleActConf = SuperCycleActivityManager.instance.getActivityExhibitionItems(user.getId());
            actExhibitionList.addAll(newCycleActConf);
            actExhibitionList.addAll(SuperCarnivalActivityManager.instance.getValidActivityExhibitionItems(user.getId()));
            actExhibitionList.addAll(SuperCarnivalIndependentActivityManager.instance.getValidActivityExhibitionItems(user.getId()));
            List<CycleGroupActivityConfMessage> oldCycleActConf = viewMessage.groupActConfs;
            if (oldCycleActConf.isEmpty() && newCycleActConf.isEmpty()) {
                // 上面这行代码是个坑,默认取了所有类型活动的getActivityExhibitionList(GameLanguage)方法
                // actExhibitionList.addAll(ActivityConfManager.instance.getActivityExhibitionList(user.getLanguage()));
                boolean needSuperCycleText = true;
                for (ActivityExhibitionItem i : actExhibitionList) {
                    if (i != null && i.type == ActivityType.cycleGroupView.id()) {
                        needSuperCycleText = false;
                    }
                }
                if (needSuperCycleText) {
                    actExhibitionList.addAll(SuperCycleTextActivityManager.instance.getValidActivityExhibitionItems(user.getId()));
                }
            }

            actExhibitionList.addAll(NewLotteryActivityManager.instance.getValidActivityExhibitionItems(user.getId()));
            actExhibitionList.addAll(AllianceBountyActivityManager.instance.getValidActivityExhibitionItems(user.getId()));
            actExhibitionList.addAll(ThirdAnniversaryActivityManager.instance.getValidActivityExhibitionItems(user.getId()));
            //添加组队竞赛的面板展示
            ActivityExhibitionItem teamRacingActExItem = TeamRacingActivityManager.instance.getValidActivityExhibitionItem(user.getLanguage(), user.getId());
            if (teamRacingActExItem != null) {
                actExhibitionList.add(teamRacingActExItem);
            }
            ActivityExhibitionItem blackFridayConnectActExItem = ConnectLineActivityManager.instance.getValidActivityExhibitionItem(user.getLanguage(),
                    user.getId());
            if (blackFridayConnectActExItem != null) {
                actExhibitionList.add(blackFridayConnectActExItem);
            }

            ActivityExhibitionItem blackFridayBigHitActExItem = BigHitActivityManager.instance.getValidActivityExhibitionItem(user.getLanguage(),
                    user.getId());
            if (blackFridayBigHitActExItem != null) {
                actExhibitionList.add(blackFridayBigHitActExItem);
            }

            ActivityExhibitionItem blackFridayCumuLoginActExItem = CumuLoginActivityManager.instance.getValidActivityExhibitionItem(user.getLanguage(), user.getId());
            if (blackFridayCumuLoginActExItem != null) {
                actExhibitionList.add(blackFridayCumuLoginActExItem);
            }
            actExhibitionList.addAll(PopPanelActivityManager.instance.getValidActivityExhibitionItem(user));
            actExhibitionList.addAll(PopPanelSuitActivityManager.instance.getValidActivityExhibitionItem(user));
            actExhibitionList.addAll(UpdateVersionActivityManager.instance.getValidActivityExhibitionItems(user));
            actExhibitionList.addAll(CatchFishActivityManager.instance.getValidActivityExhibitionItems(user));
            actExhibitionList.addAll(FourthAnniversaryBpActivityManager.instance.getValidActivityExhibitionItems(user));
            actExhibitionList.addAll(FourthAnniversaryAnnalsActivityManager.instance.getValidActivityExhibitionItems(user));
            actExhibitionList.addAll(CollectHeroActivityManager.instance.getValidActivityExhibitionItems(user));
            actExhibitionList.addAll(RoyalWarActivityManager.instance.getValidActivityExhibitionItems(user.getId()));
            actExhibitionList.addAll(EmergencyTrainingActivityManager.instance.getValidActivityExhibitionItems(user));
            actExhibitionList.addAll(UraniumWishCardActivityManager.instance.getValidActivityExhibitionItems(user.getId(), user.getLanguage()));
            actExhibitionList.addAll(HeroLotteryActivityManager.instance.getValidActivityExhibitionItems(user));
            actExhibitionList.addAll(CommonPopPanelActivityManager.instance.getValidActivityExhibitionItem(user));
            List<ActivityExhibitionItem> actCollectionItems = ActCollectionActivityManager.instance.getValidActivityExhibitionItems(user.getId());
            if(actCollectionItems!=null && actCollectionItems.size() > 0) {
                actExhibitionList.addAll(actCollectionItems);
            }
            ActivityExhibitionItem acCuItem = AcCumuLoginActivityManager.instance.getValidActivityExhibitionItem(user.getLanguage(), user.getId());
            if (acCuItem != null) {

                actExhibitionList.add(acCuItem);
            }
            ActivityExhibitionItem acclItem = AcClActivityManager.instance.getValidActivityExhibitionItem(user.getLanguage(), user.getId());
            if(acclItem!=null){
                actExhibitionList.add(acclItem);
            }
            actExhibitionList.addAll(CommunityActivityManager.instance.getValidActivityExhibitionItem(user));
            actExhibitionList.addAll(FifthAnniversaryBpActivityManager.instance.getValidActivityExhibitionItem(user));
            actExhibitionList.addAll(FifthAnniversaryGiveFlowerActivityManager.instance.getValidActivityExhibitionItem(user));
            actExhibitionList.addAll(SurpriseBoxActivityManager.instance.getValidActivityExhibitionItem(user));
            actExhibitionList.addAll(SurvivalWarActivityManager.instance.getValidActivityExhibitionItems(user.getId()));
            actExhibitionList.addAll(SurpriseBoxNewActivityManager.instance.getValidActivityExhibitionItem(user));
            actExhibitionList.addAll(UnrivaledMonthlyActivityManager.instance.getValidActivityExhibitionItems(user));
            boolean hasCampaignFightAct = false;
            for (ActivityExhibitionItem existingAct : actExhibitionList) {
                if (existingAct != null && existingAct.type == 3075) {
                    hasCampaignFightAct = true;
                    break;
                }
            }
            if (!hasCampaignFightAct) {
                ActivityExhibitionItem cfActItem = com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53AService.instance
                        .buildCampaignFightExhibitionItem(user);
                if (cfActItem != null) {
                    actExhibitionList.add(cfActItem);
                }
            }
            boolean hasKaiDiNewAct = false;
            for (ActivityExhibitionItem existingAct : actExhibitionList) {
                if (existingAct != null && existingAct.type == 3100) {
                    hasKaiDiNewAct = true;
                    break;
                }
            }
            if (!hasKaiDiNewAct) {
                ActivityExhibitionItem kaidiActItem = com.camelgames.doomsdayserver.gameplay13885.FirstPurchaseKaidiService.instance
                        .buildKaiDiNewExhibitionItem(user);
                if (kaidiActItem != null) {
                    actExhibitionList.add(kaidiActItem);
                }
            }
            viewMessage.actExItems = actExhibitionList;


            viewMessage.actTips = ActivityTipService.getTips(user.getId());
            viewMessage.newActTips = ActivityTipService.getNewTips(user.getId());
            for (ActivityExhibitionItem item : viewMessage.actExItems) {
                setActivityDisplayWeight(item);
                setActivityRecommendStatus(item);
                setActivityProcess(item, user.getId());
            }
            viewMessage.loginCount = AccountService.instance.getLoginCount(user);
            viewMessage.groups = AllianceGroupService.instance.getJoinedGroupList(user.getId());
            viewMessage.drawStatus = DrawService.instance.getDrawStatus(user.getId());
            viewMessage.invDisplay = ActivityConfManager.instance.getInviteDisplay();
            viewMessage.stageTaskFlag = UserStageTaskService.instance.getStageTaskFlag(user.getId());
            if(user.hasAlliance()){
                viewMessage.allianceStageTaskFlag = AllianceStageTaskService.instance.getStageTaskFlag(user.getAllianceId());
                if (userInfoExt != null) {
                	viewMessage.allianceStageTaskCanReward = new ArrayList<>(userInfoExt.getAllianceStageTaskCanReward());
                	viewMessage.allianceStageTaskFinished = new ArrayList<>(userInfoExt.getAllianceStageTaskFinished());
                }
            }

            if (user.hasAlliance()) {
                AllianceBossService.instance.syncAllianceBossView(viewMessage, user);
                //                viewMessage.buildAlliFlagTimeLeft = AllianceService.instance.getBuildAlliFlagTimeLeft(user.getAllianceId());
            }

            viewMessage.actExchange = ActivityConfManager.instance.getExchangeActivityMessages(user);
            viewMessage.actLottery = ActivityConfManager.instance.getLotteryActivityMessages(user);
            viewMessage.actTurntable = ActivityConfManager.instance.getTurntableActivityMessage(user);
            viewMessage.crossFightOpen = AlliBattleService.instance.isOpenAlliBattle() ? 1 : 0;
            viewMessage.crossWars = Lists.newArrayList();
            viewMessage.crossWars.addAll(CrossWarDeclareService.instance.createWar(user.getAllianceId()));
            if (AllianceRaidService.isServerOpenRaid()) {
                viewMessage.crossWars.addAll(AllianceRaidService.instance.createRaid(user.getAllianceId()));
            }
            viewMessage.gm = GMService.instance.getUserWhiteStatus(user);
            viewMessage.inAlliBattle = AlliBattleDataManager.instance.isJoinWar(user.getId()) ? 1 : 0;
            viewMessage.ipCountry = GeoIp.instance.getCountry(AccountExtService.instance.getUserIp(user.getId()));
            if (AllianceRaidService.isServerOpenRaid()) {
                viewMessage.alliRaidOpen = AllianceRaidService.instance.isOpenAlliRaid() ? 1 : 0;
                viewMessage.inAlliRaid = AllianceRaidUserManager.instance.isJoinRaid(user.getId()) ? 1 : 0;
                viewMessage.lastPassRaidId = AllianceRaidService.instance.getLastPassRaidId(user.getAllianceId());
                viewMessage.raidLeftCount = AllianceRaidService.instance.getWeekRaidLeftTimes(user.getAllianceId());
            }
            int loginCount = AccountService.instance.getLoginCount(user);
            if (loginCount != 1 && loginCount != 4 && loginCount != 7) {
                viewMessage.packageExhibition = PaymentService.instance.getPaymentExhibition(user, viewMessage.pacakgePaymentConfs);

            }

            viewMessage.guardianXp = user.getGuardianXp();
            viewMessage.guardianXpDaily = user.getGuardianXpConvert();
            viewMessage.hasHotSale = HotSaleManager.instance.hasHotSale() ? 1 : 0;
            viewMessage.maxMilitaryOpenServerId = MilitaryManager.getMaxMilitaryOpenServerId();
            viewMessage.resDonateTimes = AllianceTechService.instance.getResDonateTimes(user.getId());
            viewMessage.randomTask = RandomTaskService.instance.createUserRandomTaskView(user.getId());
            //            viewMessage.pet = PetService.instance.createPetView(user);
            //            viewMessage.petSkills = PetService.instance.createPetSkillView(user);
            if (CrossKingdomWarDataManager.instance.isCurrentSvrOpenCrossKingdomWar()) {
                ViewCrossKingdomWarStatus crossKingdomWarStatus = CrossKingdomWarService.instance.getCrossKingdomWarStatus();
                viewMessage.crossKingdomWarStatus = crossKingdomWarStatus;
                viewMessage.crossKingdomWarChatOpen = CrossKingdomWarChatManager.instance.isCrossKingdomWarChatOpen(user.getAllianceId()) ? 1 : 0;
            }
            if (SpaceWarDataManager.instance.isCurrentSvrOpenSpaceWar()) {
                viewMessage.stWarStatus = SpaceWarService.instance.getSTWarStatus();
            }
            if (user.hasAlliance()) {
                viewMessage.allianceTechLevel = AllianceTechService.instance.getAllianceTechTotalLevel(user.getAllianceId());
            }
            viewMessage.allianceTask = AllianceTaskService.instance.getAlliTaskFinishNum(user.getAllianceId());

            Npc6ActivityConf npc6ActConf = Npc6ActivityManager.instance.getCurrentActivity();
            if (npc6ActConf != null) {
                viewMessage.npc6MaxTimes = npc6ActConf.getMaxTimes();
                UserNpc6Activity info = Npc6ActivityService.instance.getUserNpc6Activity(user.getId(), npc6ActConf.getId());
                viewMessage.npc6TodayTimes = Math.max(0, npc6ActConf.getMaxTimes() - info.getTodayTimes());
            } else {
                viewMessage.npc6MaxTimes = viewMessage.npc6TodayTimes = 0;
            }
            viewMessage.badgeItems = UserBadgeItemService.instance.getBadgeItemViews(user.getId());
            viewMessage.badgeBuffs = UserBadgeBuffService.instance.getBadgeBuffViews(user.getId());
            viewMessage.minTowerPower = AccountExtService.instance.getMinTowerPower(user.getId());
            viewMessage.minAlliTowerPower = AccountExtService.instance.getMinAlliTowerPower(user.getId());
            viewMessage.noticeAttackerPower = UserSwitchService.instance.getUserSwitchVal(user.getId(), GlobalType.switchTroopAndBattle2.id());
            viewMessage.alliMissionTip = AllianceMissionService.instance.getTipNum(user.getId(), user.getAllianceId());
            viewMessage.shareLink = AccountExtService.instance.hasShareLinkReward(user.getId()) ? 1 : 0;
            viewMessage.googleCloudTranslate = CamelCloudTranslator.instance.getApiType() > 0 ? 1 : 0;
            viewMessage.timeLimitGroupTasks = com.camelgames.doomsdayserver.gameplay13885.TimeLimitTaskService.instance.getOrInitUserGroupTasks(user.getId());
            viewMessage.cityGuards = com.camelgames.doomsdayserver.gameplay13885.ForeverGuardianService.instance.getUserCityGuards(user.getId());
            viewMessage.cityGuardGuide = com.camelgames.doomsdayserver.gameplay13885.ForeverGuardianService.instance.getUserCityGuardGuide(user.getId());
            viewMessage.citySkinSwitch = com.camelgames.doomsdayserver.gameplay13885.ForeverGuardianService.instance.getUserCitySkinSwitch(user.getId());
            viewMessage.foreverCitySkinSkills = com.camelgames.doomsdayserver.gameplay13885.ForeverGuardianService.instance.getUserForeverCitySkinSkills(user.getId());
            viewMessage.zombiePetPotentialParts = com.camelgames.doomsdayserver.gameplay13885.ForeverGuardianService.instance.getUserZombiePetPotentialParts(user.getId());
            viewMessage.zombiePetBattleSkills = com.camelgames.doomsdayserver.gameplay13885.ForeverGuardianService.instance.getUserZombiePetBattleSkills(user.getId());
            viewMessage.newZombiePet = Boolean.TRUE;
            com.camelgames.doomsdayserver.gameplay13885.Phase2SocialAndCityService.instance.populateLoginViewUser(user, viewMessage);
            com.camelgames.doomsdayserver.gameplay13885.Phase3GameplayService.instance.populateLoginViewUser(user, viewMessage);
            com.camelgames.doomsdayserver.gameplay13885.Phase4ActivityService.instance.populateLoginViewUser(user, viewMessage);
            com.camelgames.doomsdayserver.gameplay13885.Phase5MinigameService.instance.populateLoginViewUser(user, viewMessage);
            com.camelgames.doomsdayserver.gameplay13885.SuperHumanService.instance.populateLoginViewUser(user, viewMessage);
            // 水怪
            {
                WaterMonsterActivityConf waterMonsterActConf = WaterMonsterActivityManager.instance.getCurrentActivity();
                if (waterMonsterActConf != null) {
                    viewMessage.waterMonsterTodayMaxTimes = waterMonsterActConf.getMaxTimes();
                    UserWaterMonsterActivity wmainfo = ActivityService.instance.getUserWaterMonsterActivity(user.getId(), waterMonsterActConf.getId());
                    viewMessage.waterMonsterTodayTimes = Math.max(0, wmainfo == null ? 0 : (waterMonsterActConf.getMaxTimes() - wmainfo.getTodayTimes()));
                } else {
                    viewMessage.waterMonsterTodayMaxTimes = viewMessage.waterMonsterTodayTimes = 0;
                }

            }
            // 活动怪
            {
                ActivityMonsterConf activityMonsterConf = ActivityMonsterManager.instance.getCurrentActivity();
                if (activityMonsterConf != null) {
                    viewMessage.actMonsterTodayMaxTimes = activityMonsterConf.getMaxTimes();
                    UserActivityMonster uaminfo = ActivityService.instance.getUserActivityMonsterActivity(user.getId(), activityMonsterConf.getBase().getId());
                    viewMessage.actMonsterTodayTimes = Math.max(0, uaminfo == null ? 0 : (activityMonsterConf.getMaxTimes() - uaminfo.getTodayTimes()));
                } else {
                    viewMessage.actMonsterTodayMaxTimes = viewMessage.actMonsterTodayTimes = 0;
                }
            }

            {
                if (WorldBossActivityManager.instance.isActive()) {
                    viewMessage.worldBossTodayMaxTimes = GlobalConf.instance.getWorldBossAttackCount();
                    long activityId = WorldBossActivityManager.instance.getCurrentActivity().getId();
                    int num = WorldBossActivityManager.instance.getCurrentActivityNum();
                    UserWorldBossActivity userWorldBoss = ActivityService.instance.getUserWorldBossActivity(user.getId(), activityId, num);
                    viewMessage.worldBossTodayTimes = Math.max(0, GlobalConf.instance.getWorldBossAttackCount() - userWorldBoss.getTodayTimes());
                } else {
                    viewMessage.worldBossTodayTimes = viewMessage.worldBossTodayMaxTimes = 0;
                }

                if (WorldBossNewActivityManager.instance.isActive()) {
                    viewMessage.worldBossNewTodayMaxTimes = GlobalConf.instance.getWorldBossAttackCount();
                    long activityId = WorldBossNewActivityManager.instance.getCurrentActivity().getId();
                    int num = WorldBossNewActivityManager.instance.getCurrentActivityNum();
                    UserWorldBossActivity userWorldBoss = ActivityService.instance.getUserWorldBossActivity(user.getId(), activityId, num);
                    viewMessage.worldBossNewTodayTimes = Math.max(0, GlobalConf.instance.getWorldBossAttackCount() - userWorldBoss.getTodayTimes());
                } else {
                    viewMessage.worldBossNewTodayTimes = viewMessage.worldBossNewTodayMaxTimes = 0;
                }
                ActivityMonsterConf activityMonsterConf = ActivityMonsterManager.instance.getCurrentActivity();
                if (activityMonsterConf != null) {
                    viewMessage.actMonsterTodayMaxTimes = activityMonsterConf.getMaxTimes();
                    UserActivityMonster uaminfo = ActivityService.instance.getUserActivityMonsterActivity(user.getId(), activityMonsterConf.getBase().getId());
                    viewMessage.actMonsterTodayTimes = Math.max(0, uaminfo == null ? 0 : (activityMonsterConf.getMaxTimes() - uaminfo.getTodayTimes()));
                } else {
                    viewMessage.actMonsterTodayMaxTimes = viewMessage.actMonsterTodayTimes = 0;
                }
            }


            viewMessage.battleChatTypes = BattleChatService.instance.getBattleChatWarTypes(user.getId());

            viewMessage.maxPeakOpenServerId = MilitaryManager.getMaxPeakOpenServerId();
            viewMessage.openLive = ConstantConfig.server_id <= GlobalConf.instance.getAlliBattleLiveMaxServer() ? 1 : 0;
            viewMessage.iconBoxTip = UserIconService.instance.getIconBoxTip(user.getId());
            viewMessage.chatSkinTip = UserIconService.instance.getChatSkinTip(user.getId());
            viewMessage.pve = UserPveChapterService.instance.findCurrentPveChapters(user.getId());
            viewMessage.freeShopinTimes = UserSeaShopService.instance.getShopinFreeTimes(user.getId());
            viewMessage.customCards = PaymentService.instance.createCustomCardView(user);
            viewMessage.weekCards = WeekCardService.instance.createWeekCardViews(user);
            viewMessage.weekCardVip = UserVipService.instance.createWeekCardVipView(user.getId());
            viewMessage.hospitalAcceptHelpCount = userSwitch.getAcceptHelpCount();
            viewMessage.safeCodeFlag = UserSafeCodeService.instance.getSafeCodeFlag(user.getId());
            {
                VisitNpcActivityConf visitNpcConf = VisitNpcActivityManager.instance.getCurrentActivity();
                if (visitNpcConf != null) {
                    viewMessage.visitNpcTodayMaxTimes = visitNpcConf.getMaxTimes();
                    UserVisitNpcActivity vinfo = ActivityService.instance.getUserVisitNpcActivity(user.getId(), visitNpcConf.getId());
                    viewMessage.visitNpcTodayTimes = Math.max(0, vinfo == null ? 0 : (visitNpcConf.getMaxTimes() - vinfo.getTodayTimes()));
                } else {
                    viewMessage.visitNpcTodayMaxTimes = viewMessage.visitNpcTodayTimes = 0;
                }
            }
            if (!GMService.instance.isSimulatorWhiteUser(user, SimWhiteUserType.android)) {
                viewMessage.multiFilterCodes = MultiClientManager.instance.getAndroidFilterCode();
                viewMessage.androidComputorFilterCodes = MultiClientManager.instance.getAndroidComputerFilterCode();
            }
            if (!GMService.instance.isSimulatorWhiteUser(user, SimWhiteUserType.ios)) {
                viewMessage.iosFilterCodes = MultiClientManager.instance.getIosFilterCode();
            }
            viewMessage.artifactBossStamina = ArtifactBossActivityManager.instance.getStamina();
            viewMessage.artifactBossRallyTroop = ArtifactBossActivityManager.instance.getMaxRallyTroopNum();
            viewMessage.artifactBossMaxTimes = ArtifactBossService.instance.getArtifactBossMaxNum(user.getId());
            viewMessage.artifactBossCurTimes = ArtifactBossService.instance.getArtifactBossCurNum(user.getId());
            viewMessage.clientErr = AccountExtService.instance.getClientErr(user.getId());
            viewMessage.summonMonsterDiff = AllianceSummonDiffManager.instance.getDifficulty();
            viewMessage.allianceDailyBossTodayTimes = AllianceDailyBossService.instance.getUserAllianceDailyBoss(user.getId()).getFightCount();
            viewMessage.towerDefenceRemind = TowerDefenceService.instance.getRemindStatus(user.getId());
            viewMessage.tdEndlessRemind = TowerDefenceService.instance.getEndlessRemindStatus(user.getId());
            viewMessage.tdEndlessRewardRemind = TowerDefenceService.instance.getEndlessRewardRemindStatus(user.getId());
            viewMessage.tdEndlessOpen = SystemConfigService.instance.isTDEndlessOpen();
            viewMessage.isAppNameServiceOpen = SystemConfigService.instance.isAppNameServiceOpen();
            viewMessage.superCarnivalHospitalHint = SuperCarnivalHospitalService.instance.isHint(user.getId());

            viewMessage.farmVertifyCode = userSwitch.getFarmVertifyCode();
            viewMessage.buildVertifyCode = userSwitch.getBuildVertifyCode();
            viewMessage.buildAlliFlagTimeLeft = AllianceService.instance.getBuildAlliFlagTimeLeft(user.getAllianceId());
            {
                if (CityService.instance.getCityLevel(user.getId()) >= 4) {
                    if (userInfoExt != null) {
                        viewMessage.skinRemind = userInfoExt.isSkinRemind();
                    }
                }
            }
            int cityLevel = CityService.instance.getCityLevel(user.getId());
            if (SystemConfigService.instance.isCityWarOpen()) {
                viewMessage.cityWarOpen = true;
            } else if (SystemConfigService.instance.isCityWarABTest()) {
                viewMessage.cityWarOpen = cityLevel >= GlobalConf.instance.getInCityWarABTestOpenLevel(user.getId());
            } else {
                viewMessage.cityWarOpen = false;
            }

            if(SystemConfigService.instance.isZombiePetOpen()){
                viewMessage.zombiePetOpen = true;
            } else if (SystemConfigService.instance.isZombiePetABTest()) {
                viewMessage.zombiePetOpen = user.getId() % 2 != 0;
            } else {
                viewMessage.zombiePetOpen = false;
            }


            viewMessage.cityTDNextStartTime = InCityTDService.instance.getNextStartTime(user.getId());
            viewMessage.cityTDCurLevel = InCityTDService.instance.getCurLevel(user.getId());

            viewMessage.comebackState = SystemPushNotificationService.instance.getComebackState(user.getId());

            int serverOpenTime = ActivityConfManager.instance.getServerLoopOpenTime();
            viewMessage.serverOpenDays = Time.getServerOpenDaysToNow(serverOpenTime * Time.Second);
            viewMessage.additiveScene = SystemConfigService.instance.isAdditiveScene(user.getId());
            viewMessage.downloadSound = SystemConfigService.instance.enableDownloadSound(user.getId());
            viewMessage.nextChristmasGiftTime = ActivityService.instance.getNextChristmasGiftLeftTime(user.getId());
            viewMessage.activityMonsterGid = WorldMapRegionManager.instance.getCurrentActivityMonsterGid();

            fillWorldStageInfo(viewMessage, WorldStageManager.getInstance().getStageRead());
            fillAllianceMoveCityCenterInfo(viewMessage, user.getAllianceId());
            viewMessage.allianceRechargeOpen = AllianceRechargeActivityManager.instance.activityOpenState(user.getAllianceId());
            viewMessage.battlePassBuildQueue = BattlePassService.instance.getBuildQueueDay(user.getId());
            viewMessage.newBattlePassBuildQueue = NewBattlePassService.instance.getBuildQueueDay(user.getId());
            viewMessage.harassWarning = GlobalConf.instance.needHarassWarning(user.getLoginChannel());
            viewMessage.bindEmailTip = UserBindEmailService.instance.getBindEmailTip(user.getId());
            viewMessage.serverBindEmail = UserBindEmailService.instance.supportBindEmail();
            viewMessage.bindEmailRewardRemind = UserBindEmailService.instance.bindEmailRewardRemind(user.getId());
            viewMessage.rankListDailyReward = RankBoardDailyRewardService.instance.getRewardStatus(user.getId());
            viewMessage.announcementNextTime = AllianceService.instance.getNextAnnouncementTime(user.getId());

            AutomaticKillMonster akm = AutomaticKMService.instance.getAutomaticKillMonster(user.getId());
            if (akm != null) {
                viewMessage.viewAutomaticKillMonster = akm.creatView();
            }
            viewMessage.openMonsterLevel = NpcService.instance.getMaxOpenMonsterLevel();

            if (CrossMineLocalService.instance.canFarmCrossMine(user)) {
                CrossMineLocalUser crossMineLocalUser = CrossMineLocalService.instance.getCrossMineLocalUser(user.getId());
                if (crossMineLocalUser != null) {
                    viewMessage.mineBuyAttackCount = crossMineLocalUser.getBuyCount();
                    viewMessage.mineFreeAttackCount = crossMineLocalUser.getFreeAttackCount(CrossMineGlobalConf.instance.getFreeAttackCount());
                    viewMessage.mineRemind = CrossMineLocalService.instance.computeMineRemindStatus(user.getId());
                }
            }
            viewMessage.inCityWarActivityRemind = InCityWarActivityService.instance.getRemindStatus(user);

            if (userInfoExt != null) {
                viewMessage.miniMapGuide = userInfoExt.getMiniMapGuide();
                viewMessage.uraniumcardPopup = userInfoExt.isUraniumcardPopup();
                viewMessage.badgeGuide = userInfoExt.isBadgeGuide();
                viewMessage.decoGuide = userInfoExt.getDecoGuide();
            }
            viewMessage.bindIdCardUrl = ValveManager.instance.getBindIdCardUrl();
            viewMessage.bindIdCardShowPanel = UserBindIDCardService.instance.showUserBindIDCardPanel(user.getId());
            if (user.hasAlliance() && AllianceService.instance.isAllianceLeader(user.getId())) {
                viewMessage.unbuildAllianceHonourBuilding = AllianceBuildingService.instance.getUnbuildHonourBuilding(user.getAllianceId());
            }
            viewMessage.appleSignIn = ValveManager.instance.getAppleSignIn();
            viewMessage.useWebPay = AccountService.instance.canUseWepPay(user);
            viewMessage.openDecorate = Math.max(0, ValveManager.instance.getOpenDecorate() - Time.nowInt());
            viewMessage.updateVersionAct = UpdateVersionActivityService.instance.jumpUrl(user);
            viewMessage.needQueryPopPanel = PopPanelActivityService.instance.checkPopPanel(user);
            viewMessage.needQueryPopSuitPanel = PopPanelSuitActivityService.instance.canPopPenal(user);
            viewMessage.showDestroyIosButton = ValveManager.instance.isOpenDestoryIos(user);
            viewMessage.showDestoryGoogleButton = ValveManager.instance.isOpenDestoryGoogle(user);
            viewMessage.cnPayRmb = ValveManager.instance.getCnPayRmb();
            viewMessage.decorateLevels = DecorateService.instance.getDecorateLevel(user.getId());
            viewMessage.fighters = this.createAllFighterView(user.getId());
            viewMessage.fighterSkins = com.camelgames.doomsdayserver.gameplay13885.WarplaneExtService.instance.getAllFighterSkinViews(user.getId());
            viewMessage.fighterSkills = this.createFighterSkillView(user.getId());
            viewMessage.fighterEquips = com.camelgames.doomsdayserver.gameplay13885.WarplaneExtService.instance.getAllFighterEquipViews(user.getId());
            viewMessage.fighterEquipSkills = com.camelgames.doomsdayserver.gameplay13885.WarplaneExtService.instance.getAllFighterEquipSkillViews(user.getId());
            viewMessage.seasonPopularityId = PopularityManager.instance.getSeasonId(Time.nowLong());
            viewMessage.seasonPopularityEndTime = (int) (PopularityManager.instance.getSeasonEndTime() / Time.Second);
            viewMessage.unrivaledTalents = UserNewMiniGameService.instance.getUnrivaledTalent(user.getId());
            viewMessage.unrivaledHeroes = UserNewMiniGameService.instance.getUserUnrivaledHero(user.getId());
            viewMessage.unrivaledPoint = UserNewMiniGameService.instance.getTalentPoint(user.getId());
            viewMessage.unrivaledGameFinish = UserNewMiniGameService.instance.isGameFinished(user.getId());
            viewMessage.osArch = ValveManager.instance.getOsArch().getV1();
            viewMessage.osArchStatus = ValveManager.instance.getOsArch().getV2();
            viewMessage.bindPhoneUrl = ValveManager.instance.getBindPhoneUrl();
        }
        if (!user.isCrossWarJumpedOutUser()) {
            List<ViewTroop> troops = ViewService.instance.createAllTroopView(uid);
            for (ViewTroop troop : troops) {
                viewMessage.add(troop);
            }
            List<ViewRallyTroop> rallyTroops = ViewService.instance.createAllRallyTroopView(uid);
            for (ViewRallyTroop troop : rallyTroops) {
                viewMessage.add(troop);
            }
            if (user.hasAlliance() && !LegendWarService.instance.isUserJoinWar(user.getId()) && !SurvivalWarService.instance.isUserJoinWar(user.getId())) {
                viewMessage.allianceBattles = AllianceBattleManager.getInstance().createAllianceBattleViewList(user);
            }
            viewMessage.watcher = TowerManager.instance.getWatchTroops(user);

        }

        viewMessage.matrix = MatrixService.instance.getUserMatrixLevel(user.getId());
        
        viewMessage.armaments = this.createAllArmamentsView(user.getId());
        viewMessage.armamentSlots = this.createAllArmamentSlotsView(user.getId());
        viewMessage.armamentSkills = this.createAllArmamentSkillsView(user.getId());
        viewMessage.armamentNextCertain = ArmamentService.instance.getNextCertainCount(user.getId());
        viewMessage.armamentAchevements = this.createAllArmamentAchievementsView(user.getId());
        viewMessage.viewArmamentCounter = ArmamentService.instance.createArmamentCounterView(user.getId());
        viewMessage.festivalOrnament = FestivalOrnamentActivityManager.instance.getTheme();
        viewMessage.decorateItems = DecorateService.instance.getDecorateItemsView(user.getId());
        viewMessage.bDecoCanBuild = DecorateService.instance.checkBuilding(user.getId());
        viewMessage.bDecoCanUpgrade = DecorateService.instance.checkUpgrade(user.getId());
        viewMessage.bDecoPatchCompose = DecorateService.instance.checkPatchCompose(user.getId());
        viewMessage.miniGameABTest = UserMiniGameService.instance.getUserMineGame(user.getId()).getGameType();
        viewMessage.miniGameHighLight = UserMiniGameService.instance.getTips(user.getId());
        UserBindGiftcard card = com.camelgames.PaymentDelivery.external()
                ? UserBindGiftcardService.instance.findById(user.getId()) : null;
        UserInfoExt ext = AccountExtService.instance.findUserInfoExt(user.getId());
        if (card != null && card.getDeviceId().equals(ext.getCurrentDeviceId())) {
            viewMessage.isGiftcardUser = true;
            card = UserBindGiftcardService.instance.checkWeeklyRefresh(card);
            viewMessage.giftCardBalance = card.getBalance();
        }
        viewMessage.spaceWarHospital = createSpaceWarHospitalView(user.getId());
        viewMessage.expireNotification = ExpireNotificationActivityManager.instance.getExpireNotifications(user.getId(), user.getLanguage());
        viewMessage.needPopSurpriseBox = SurpriseBoxService.instance.needPopSurpriseBox(user.getId());
        viewMessage.thumbnailShowAllCity = ValveManager.instance.isThumbnailShowAllCity();
        viewMessage.showRatioLanList = ValveManager.instance.getShowItemRateLan();
        viewMessage.heroRecruitGuaranteed = HeroService.instance.getHeroRecruitGuaranteed(user.getId());
        return viewMessage;
    }

    public ViewSpaceWarHospital createSpaceWarHospitalView (long userId){
        if (!ValveManager.instance.isOpenSpaceWarHospital()) {
            return null;
        }
        SpaceWarHospital hospital = SpaceWarService.instance.getSWHospital(userId);
        if (hospital == null) {
            return null;
        }
        ViewSpaceWarHospital view = new ViewSpaceWarHospital();
        view.deadMap = GameUtility.convertMapToIntList(hospital.getDeadMap());
        view.rewarded = hospital.isRewarded();
        view.leftTime = Math.max(0, (int) ((hospital.getEnterTime() + Time.Day * GlobalConf.instance.getSpaceWarHospitalDuration() - Time.nowLong()) / 1000));
        SpaceWar war = SpaceWarService.instance.getCurrentWar();
        return view.leftTime > 0 ? view : null;
    }

    private void setActivityDisplayWeight(ActivityExhibitionItem item) {
        if (item.weight == null) {
            item.weight = ActivityConfManager.instance.getActivityWeight(item.type);
        }
    }

    public void setActivityRecommendStatus(ActivityExhibitionItem item) {
        if (item.recommend == null && ActivityConfManager.instance.isRecommend(item.id)) {
            item.recommend = true;
        }
    }

    private void setActivityProcess(ActivityExhibitionItem item, long userId) {
        item.activityLeftProcess = ActivityConfManager.instance.getActivityProcess(item.type, userId, item.id);
    }

    public void fillAllianceMoveCityCenterInfo(ViewUser viewMessage, long allianceId) {
        int[] centerInfo = AllianceService.instance.getMoveCityAllianceCenter(allianceId);
        fillAllianceMoveCityCenterInfo(viewMessage, centerInfo);
    }

    public void fillAllianceMoveCityCenterInfo(ViewUser viewMessage, int[] centerInfo) {
        viewMessage.allianceCityX = centerInfo[0];
        viewMessage.allianceCityY = centerInfo[1];
        viewMessage.allianceLeaderX = centerInfo[2];
        viewMessage.allianceLeaderY = centerInfo[3];
    }

    public void fillWorldStageInfo(ViewUser viewMessage, WorldStage worldStage) {
        viewMessage.worldStage = worldStage.getStageLevel();
        int timeNow = Time.nowInt();
        if (worldStage.getBeginFinishTime() > 0) {
//            if (timeNow < worldStage.getBeginFinishTime()) {
//                viewMessage.worldStageCountDown = worldStage.getBeginFinishTime() - timeNow;
//                viewMessage.worldStageForceCountDown = false;
//            } else {
                viewMessage.worldStageCountDown = Math.max(0, worldStage.getForceFinishTime() - timeNow);
                viewMessage.worldStageForceCountDown = true;
//            }
        } else {
            viewMessage.worldStageCountDown = -1;
        }
    }

    private List<ViewRallyTroop> createAllRallyTroopView(long uid) {
        List<TroopInfo> list = TroopService.instance.getTroopInfoList(uid);
        List<ViewRallyTroop> ret = new ArrayList<ViewRallyTroop>();
        for (TroopInfo troopInfo : list) {
            if (troopInfo.isRallyPartnerInWaiting() || troopInfo.isRallyPartnerInRallyMarching() || troopInfo.isRallyPartnerInBattle()) {
                TroopInfo leaderTroop = AllianceRallyService.instance.getLeaderTroop(troopInfo);
                if (leaderTroop != null) {
                    ret.add(createRallyTroopView(leaderTroop));
                }
            }
        }
        return ret;
    }

    public List<ViewItem> createViewItems(UserInfo user) {
        List<ViewItem> list = Lists.newArrayList();
        List<ItemInfo> items = ItemService.instance.findByOwnerId(ItemInfo.class, user.getId());
        for (ItemInfo item : items)
            list.add(item.toView());
        return list;
    }
    
    public List<ViewValleyWarItem> createViewValleyWarItems(UserInfo user){
    	List<ViewValleyWarItem> list = Lists.newArrayList();
    	List<ValleyWarItem> valleyWarItem = ValleyWarService.instance.findValleyWarItem(user.getId());
        for (ValleyWarItem item : valleyWarItem) {
            list.add(item.toView());
        }
        
        return list;
    }
    
    public List<ViewTkWarItem> createViewTkWarItems(UserInfo user){
    	List<ViewTkWarItem> list = Lists.newArrayList();
    	List<TkWarItem> tkWarItems = ThreeKingdomService.instance.findThreeKingdomWarItem(user.getId());
        for (TkWarItem item : tkWarItems) {
            list.add(item.toView());
        }
        
        return list;
    }

    public ViewHelpRequest createHelpRequestView(AllianceHelpRequest request) {
        ViewHelpRequest helpRequest = new ViewHelpRequest();
        helpRequest.id = request.getId();
        helpRequest.helpedCount = request.getHelpedCount();
        helpRequest.totalCount = request.getTotalCount();
        helpRequest.buildingId = request.getBuildingId();
        helpRequest.buildingGid = request.getBuildingGid();
        helpRequest.id = request.getId();
        helpRequest.userId = request.getUserId();
        helpRequest.type = request.getType();
        helpRequest.name = WorldUserManager.getInstance().getUserRead(request.getUserId()).getName();
        switch (request.getType()) {
        case heal:
        case construct:
        case demolishing:
            break;
        case upgrade:
            helpRequest.buildingLevel = request.getValue1();
            break;
        case tech:
            helpRequest.techGid = request.getValue1();
            helpRequest.techLevel = request.getValue2();
            break;
        case synthEquip:
            helpRequest.techGid = request.getValue1();
            break;
        default:
            break;
        }
        WorldUser worldUser = WorldUserManager.getInstance().getUserRead(request.getUserId());
        helpRequest.systemIcon = worldUser.getSystemIcon();
        helpRequest.customIcon = worldUser.getCustomIcon();

        return helpRequest;
    }

    public RPCAcceptAllianceHelp.Response createAcceptAllianceHelpResponse(UserInfo helper, AllianceHelpRequest request) {
        ViewHelpRequest helpRequest = createHelpRequestView(request);
        helpRequest.name = helper.getName();
        RPCAcceptAllianceHelp.Response response = new RPCAcceptAllianceHelp.Response();
        response.helpRequest = helpRequest;
        response.success = true;
        response.error = RPCErrorType.Success.id();
        return response;
    }

    public RPCVoidResponse createReinforceSoldierLimitErrorResponse(UserInfo user) {
        RPCVoidResponse response = new RPCVoidResponse();
        response.success = false;
        response.error = RPCErrorType.ErrorReinforceSoldierLimit.id();
        return response;
    }

    /**
     * 联盟聊天暂时未作翻译功能，要做时，参考方法createViewTopic和createViewTopicComment
     */
    public ViewChat createViewChat(long receiverId, AllianceChat chatMsg) {
        ViewChat vc = null;
        try {
            WorldUser receiver = WorldUserManager.getInstance().getUserRead(receiverId);
            if (chatMsg.getUserId() > 0 && !WorldUserManager.getInstance().isLocalUser(chatMsg.getUserId())) {
                return null;
            }
            switch (chatMsg.getType()) {
                case AlliSkill: {
                    vc = new ViewChat();
                    vc.id = chatMsg.getId();
                    vc.allianceId = chatMsg.getAllianceId();
                    vc.sendTime = chatMsg.getSendTime();
                    vc.type = chatMsg.getType().id();
                    vc.sender = new ViewUserSimple();
                    vc.sender.id = UserInfo.ADMIN_USER;
                    UserInfo leader = AccountService.instance.getUserInfo(chatMsg.getAlliSkillChief());
                    if (leader == null)
                        return null;
                    ViewMailAlliSkillActivateExt extr = new ViewMailAlliSkillActivateExt();
                    extr.name = leader.getName();
                    extr.gid = chatMsg.getAlliSkillGid();
                    extr.level = chatMsg.getAlliSkillLevel();
                    extr.targetGid = chatMsg.getTargetGid();
                    extr.dname = chatMsg.getAlliSkillKickUser();
                    vc.extData = extr;
                }
                break;
                case AlliBattle:
                case SurvivalWar:
                {
                    WorldUser sender = WorldUserManager.getInstance().getUserRead(chatMsg.getUserId());
                    if (sender == null) {
                        return null;
                    }
                    vc = new ViewChat();
                    vc.id = chatMsg.getId();
                    ViewUserSimple vus = ViewService.instance.createSimplestUserInfoView(sender.getId());
                    if (vus == null)
                        return null;
                    vc.sender = vus;
                    vc.allianceId = chatMsg.getAllianceId();
                    AllianceChatText text = TextService.instance.getText(AllianceChatText.class, chatMsg.getUserId(), chatMsg.getTextId());
                    // 源语言
                    if (text != null) {
                        vc.message = BadWordManager.instance.removeInvalidWords(receiverId, text.getText(text.getDefaultLan()));
                        vc.message2 = BadWordManager.instance.removeInvalidWords(receiverId, text.getText(receiver.getLanguage()));
                        if (StringUtils.isEmpty(vc.message2) || StringUtils.equals(vc.message, vc.message2)) {
                            vc.message2 = null;
                        }
                    }
                    vc.sendTime = chatMsg.getSendTime();
                    vc.type = chatMsg.getType().id();

                    if (chatMsg.getAtUserId() > 0 && WorldUserManager.getInstance().isLocalUser(chatMsg.getAtUserId())) {
                        WorldUser atUser = WorldUserManager.getInstance().getUserRead(chatMsg.getAtUserId());
                        if (atUser != null) {
                            vc.atUserName = atUser.getName();
                        }
                    }
                }
                break;
                case AlliBattleCommand: 
                case SurvivalWarCommand:
                {
                    WorldUser sender = WorldUserManager.getInstance().getUserRead(chatMsg.getUserId());
                    if (sender == null) {
                        return null;
                    }
                    vc = new ViewChat();
                    vc.id = chatMsg.getId();
                    ViewUserSimple vus = ViewService.instance.createSimplestUserInfoView(sender.getId());
                    if (vus == null)
                        return null;
                    vc.sender = vus;
                    vc.allianceId = chatMsg.getAllianceId();
                    vc.message = chatMsg.getAlliBattleCommandStr1();
                    vc.sendTime = chatMsg.getSendTime();
                    vc.type = chatMsg.getType().id();

                    ViewAlliBattleCommand ed = new ViewAlliBattleCommand();
                    ed.textId = "" + chatMsg.getAlliBattleCommandStr1();
                    ed.index = "" + chatMsg.getAlliBattleCommandType();
                    vc.extData = ed;
                }
                break;
                case AlliBattleSpy: {
                    vc = new ViewChat();
                    vc.id = chatMsg.getId();
                    ViewUserSimple vus = ViewService.instance.createSimplestUserInfoView(chatMsg.getUserId());
                    if (vus == null)
                        return null;
                    vc.sender = vus;
                    vc.allianceId = chatMsg.getAllianceId();
                    vc.sendTime = chatMsg.getSendTime();
                    vc.type = chatMsg.getType().id();
                    AlliBattleSpy spy = AlliBattleSpyService.instance.findById(chatMsg.getTextId());
                    if (spy == null)
                        return null;
                    ViewBattleReportShare shareReport = new ViewBattleReportShare();
                    shareReport.shareMailId = spy.getId();
                    shareReport.shareType = BattleReportShareType.SpyAlliBattle.id();
                    shareReport.otherBuildingGid = spy.getNodeId() % 100;

                    CrossUser cu = AlliBattleDataManager.instance.findCrossUser(chatMsg.getUserId());
                    if (cu == null)
                        return null;
                    shareReport.otherUserName = cu.getName();

                    vc.extData = shareReport;
                }
                break;
                case Message:
                case CrossKingdomWarMessage: {
                    WorldUser sender = WorldUserManager.getInstance().getUserRead(chatMsg.getUserId());
                    if (sender == null) {
                        return null;
                    }
                    if (chatMsg.getType() == ViewChatType.CrossKingdomWarMessage) {
                        vc = new ViewCKChat();
                    } else {
                        vc = new ViewChat();
                    }
                    vc.id = chatMsg.getId();
                    ViewUserSimple vus = ViewService.instance.createSimplestUserInfoView(sender.getId());
                    if (vus == null)
                        return null;
                    vc.sender = vus;
                    vc.allianceId = chatMsg.getAllianceId();
                    AllianceChatText text = TextService.instance.getText(AllianceChatText.class, chatMsg.getUserId(), chatMsg.getTextId());

                    int festivalId = ChatService.instance.getFestvialId(text);
                    if (festivalId > 0)
                        vc.festival = festivalId;

                    // 源语言
                    if (text != null) {
                        vc.message = BadWordManager.instance.removeInvalidWords(receiverId, text.getText(text.getDefaultLan()));
                        vc.message2 = BadWordManager.instance.removeInvalidWords(receiverId, text.getText(receiver.getLanguage()));
                        if (StringUtils.isEmpty(vc.message2) || StringUtils.equals(vc.message, vc.message2)) {
                            vc.message2 = null;
                        }
                    }
                    vc.sendTime = chatMsg.getSendTime();
                    vc.type = chatMsg.getType().id();

                    if (chatMsg.getAtUserId() > 0 && WorldUserManager.getInstance().isLocalUser(chatMsg.getAtUserId())) {
                        WorldUser atUser = WorldUserManager.getInstance().getUserRead(chatMsg.getAtUserId());
                        if (atUser != null) {
                            vc.atUserName = atUser.getName();
                        }
                    }
                }
                break;
                case Log: {
                    AllianceLogItem logItem = AllianceService.instance.getAllianceLogItem(chatMsg.getAllianceId(), chatMsg.getTextId());
                    if (logItem != null) {
                        vc = new ViewChat();
                        vc.id = chatMsg.getId();
                        vc.allianceId = chatMsg.getAllianceId();
                        vc.sendTime = chatMsg.getSendTime();
                        vc.type = chatMsg.getType().id();
                        vc.sender = new ViewUserSimple();
                        vc.sender.id = UserInfo.ADMIN_USER;
                        vc.extData = logItem.toView();
                    }
                }
                break;
                case JoinAlliance: {
                    ViewUserSimple vus = ViewService.instance.createSimplestUserInfoView(chatMsg.getUserId());
                    if (vus != null) {
                        vc = new ViewChat();
                        vc.id = chatMsg.getId();
                        vc.sender = vus;
                        vc.allianceId = chatMsg.getAllianceId();
                        vc.sendTime = chatMsg.getSendTime();
                        vc.type = chatMsg.getType().id();
                    } else {
                        return null;
                    }
                }
                break;
                case NeedAlliShop: {
                    ViewUserSimple vus = ViewService.instance.createSimplestUserInfoView(chatMsg.getUserId());
                    if (vus == null)
                        return null;
                    vc = new ViewChat();
                    vc.id = chatMsg.getId();
                    vc.allianceId = chatMsg.getAllianceId();
                    vc.sendTime = chatMsg.getSendTime();
                    vc.type = chatMsg.getType().id();
                    vc.sender = vus;
                    ViewItem ext = new ViewItem();
                    ext.gid = chatMsg.getEquipGid();
                    ext.level = chatMsg.getEquipLevel();
                    vc.extData = ext;
                }
                break;
                case DismissEnemyRally: {
                    vc = new ViewChat();
                    vc.id = chatMsg.getId();
                    vc.allianceId = chatMsg.getAllianceId();
                    vc.sendTime = chatMsg.getSendTime();
                    vc.type = chatMsg.getType().id();
                    vc.sender = new ViewUserSimple();
                    vc.sender.id = UserInfo.ADMIN_USER;

                    ViewDismissEnemyRally ext = new ViewDismissEnemyRally();
                    ext.name = chatMsg.getDismissName();
                    ext.x = chatMsg.getDismissX();
                    ext.y = chatMsg.getDismissY();
                    vc.extData = ext;
                }
                break;
                case Ruins: {
                    WorldUser sender = WorldUserManager.getInstance().getUserRead(chatMsg.getUserId());
                    if (sender == null) {
                        return null;
                    }
                    vc = new ViewChat();
                    vc.id = chatMsg.getId();
                    ViewUserSimple vus = ViewService.instance.createSimplestUserInfoView(sender.getId());
                    if (vus == null)
                        return null;
                    vc.sender = vus;
                    vc.allianceId = chatMsg.getAllianceId();
                    vc.type = chatMsg.getType().id();
                    vc.sendTime = chatMsg.getSendTime();

                    ViewSharePos ext = new ViewSharePos();
                    ext.x = chatMsg.getShareX();
                    ext.y = chatMsg.getShareY();
                    vc.extData = ext;
                }
                break;
                case SummonMonster:
                case RallyArtifactBoss: {
                    WorldUser sender = WorldUserManager.getInstance().getUserRead(chatMsg.getUserId());
                    if (sender == null) {
                        return null;
                    }
                    vc = new ViewChat();
                    vc.id = chatMsg.getId();
                    ViewUserSimple vus = ViewService.instance.createSimplestUserInfoView(sender.getId());
                    if (vus == null)
                        return null;
                    vc.sender = vus;
                    vc.allianceId = chatMsg.getAllianceId();
                    vc.type = chatMsg.getType().id();
                    vc.sendTime = chatMsg.getSendTime();
                    ViewSummonMonster ext = new ViewSummonMonster();
                    ext.gid = chatMsg.getSummonMonsterGid();
                    ext.level = chatMsg.getSummonMonsterLevel();
                    ext.x = MapNode.idToX(chatMsg.getSummonMonsterNode());
                    ext.y = MapNode.idToY(chatMsg.getSummonMonsterNode());
                    vc.extData = ext;
                }
                break;
                case ShareAlliBattle: {
                    WorldUser sender = WorldUserManager.getInstance().getUserRead(chatMsg.getUserId());
                    if (sender == null) {
                        return null;
                    }
                    vc = new ViewChat();
                    vc.id = chatMsg.getId();
                    ViewUserSimple vus = ViewService.instance.createSimplestUserInfoView(sender.getId());
                    if (vus == null)
                        return null;
                    vc.sender = vus;
                    vc.allianceId = chatMsg.getAllianceId();
                    vc.type = chatMsg.getType().id();
                    vc.sendTime = chatMsg.getSendTime();
                    vc.alliBattleReportId = chatMsg.getTextId();
                    if (chatMsg.getAlliBattleReportSimple() == null)
                        return null;
                    vc.extData = chatMsg.getAlliBattleReportSimple();
                }
                break;
                case Share:
                case CrossKingdomWarMessageShare: {
                    AllianceShare allianceShare = ChatService.instance.findAllianceShareById(chatMsg.getTextId());
                    if (allianceShare != null) {
                        ViewBattleReportShare shareReport = null;
                        if (allianceShare.getMailType() == MailType.Pvp) {
                            shareReport = createPvpMailShareReport(allianceShare);
                        } else if (allianceShare.getMailType() == MailType.SpyActive) {
                            shareReport = createSpyActiveMailShareReport(allianceShare);
                        } else if (allianceShare.getMailType() == MailType.CrossMineOccupyBattle || allianceShare.getMailType() == MailType.CrossMineRobBattle) {
                            shareReport = createCrossMineBattleMailShareReport(allianceShare);
                        }
                        if (shareReport != null) {
                            shareReport.shareMailId = allianceShare.getId();
                            if (chatMsg.getType() == ViewChatType.CrossKingdomWarMessageShare) {
                                vc = new ViewCKChat();
                            } else {
                                vc = new ViewChat();
                            }
                            vc.id = chatMsg.getId();
                            vc.sender = ViewService.instance.createMailUserInfoView(chatMsg.getUserId());
                            vc.allianceId = chatMsg.getAllianceId();
                            vc.sendTime = chatMsg.getSendTime();
                            vc.type = chatMsg.getType().id();
                            vc.extData = shareReport;
                        }
                    }
                }
                break;
                case AllianceRedPacakage: {
                    AllianceRedPackage redPackage = AllianceRedPackageService.instance.getAllianceRedPackage(chatMsg.getTextId());
                    if (redPackage != null) {
                        WorldUser sender = WorldUserManager.getInstance().getUserRead(chatMsg.getUserId());
                        if (sender == null) {
                            return null;
                        }
                        vc = new ViewChat();
                        vc.id = chatMsg.getId();
                        ViewUserSimple vus = ViewService.instance.createSimplestUserInfoView(sender.getId());
                        if (vus == null)
                            return null;
                        vc.sender = vus;
                        vc.allianceId = chatMsg.getAllianceId();
                        vc.type = chatMsg.getType().id();
                        vc.sendTime = chatMsg.getSendTime();
                        vc.message = redPackage.getMessage();
                        vc.redPackageId = chatMsg.getTextId();

                        if (redPackage.isExpire()) {
                            vc.redPackageStatus = 2;
                        } else if (!redPackage.hasLeft()) {
                            vc.redPackageStatus = 1;
                        } else if (redPackage.hasGot(receiverId)) {
                            vc.redPackageStatus = 3;
                        } else {
                            vc.redPackageStatus = 0;
                        }
                    }
                }
                break;
                case AllianceGetRedPacakage: {
                    AllianceRedPackage redPackage = AllianceRedPackageService.instance.getAllianceRedPackage(chatMsg.getTextId());
                    if (redPackage != null) {
                        WorldUser sender = WorldUserManager.getInstance().getUserRead(chatMsg.getUserId());
                        if (sender == null) {
                            return null;
                        }
                        vc = new ViewChat();
                        vc.id = chatMsg.getId();
                        ViewUserSimple vus = ViewService.instance.createSimplestUserInfoView(sender.getId());
                        if (vus == null)
                            return null;
                        vc.sender = vus;
                        vc.allianceId = chatMsg.getAllianceId();
                        vc.type = chatMsg.getType().id();
                        vc.sendTime = chatMsg.getSendTime();
                        vc.redPackageId = chatMsg.getTextId();
                        vc.extData = ViewService.instance.createSimplestUserInfoView(redPackage.getUserId());
                        if (!redPackage.hasLeft()) {
                            vc.redPackageStatus = 1;
                        }
                    }
                }
                break;
                case AllianceMarchSpeedPacakage:
                case AllianceMoveCityPacakage:
                case AllianceExpeditionGift:
                case AllianceCarnivalGift:
                case AllianceSpaceGift:
                case AllianceLegendWarGift:
                case AllianceChrisTreeGift:
                case AllianceInCityGift:
                case AllianceValleyWarGift:
                case AllianceValleyWarGift1:
                case AllianceTkWarGift:
                case AllianceTkWarGift2:
                case AllianceRWGift:
                case AllianceSWGift:
                {
                    AllianceMarchSpeedPackage redPackage = AllianceMarchSpeedPackageService.instance.getAllianceMarchSpeedPackage(chatMsg.getTextId());
                    if (redPackage != null) {
                        WorldUser sender = WorldUserManager.getInstance().getUserRead(chatMsg.getUserId());
                        if (sender == null) {
                            return null;
                        }
                        vc = new ViewChat();
                        vc.id = chatMsg.getId();
                        ViewUserSimple vus = ViewService.instance.createSimplestUserInfoView(sender.getId());
                        if (vus == null)
                            return null;
                        vc.sender = vus;
                        vc.allianceId = chatMsg.getAllianceId();
                        vc.type = chatMsg.getType().id();
                        vc.sendTime = chatMsg.getSendTime();
                        vc.message = redPackage.getMessage();
                        vc.redPackageId = chatMsg.getTextId();

                        if (redPackage.isExpire()) {
                            vc.redPackageStatus = 2;
                        } else if (!redPackage.hasLeft()) {
                            vc.redPackageStatus = 1;
                        } else if (redPackage.hasGot(receiverId)) {
                            vc.redPackageStatus = 3;
                        } else {
                            vc.redPackageStatus = 0;
                        }
                    }
                }
                break;
                case AlliancGeteMarchSpeedPacakage:
                case AlliancGetMoveCityPacakage:
                case AllianceGetExpeditionGift:
                case AllianceGetCarnivalGift:
                case AllianceGetSpaceGift:
                case AllianceGetLegendWarGift:
                case AllianceGetChrisTreeGift:
                case AllianceGetInCityGift: 
                case AllianceGetValleyWarGift:
                case AllianceGetValleyWarGift1:
                case AllianceGetTkWarGift:
                case AllianceGetTkWarGift2:
                case AllianceGetRWGift:
                case AllianceGetSWGift:
                {
                    AllianceMarchSpeedPackage redPackage = AllianceMarchSpeedPackageService.instance.getAllianceMarchSpeedPackage(chatMsg.getTextId());
                    if (redPackage != null) {
                        WorldUser sender = WorldUserManager.getInstance().getUserRead(chatMsg.getUserId());
                        if (sender == null) {
                            return null;
                        }
                        vc = new ViewChat();
                        vc.id = chatMsg.getId();
                        ViewUserSimple vus = ViewService.instance.createSimplestUserInfoView(sender.getId());
                        if (vus == null)
                            return null;
                        vc.sender = vus;
                        vc.allianceId = chatMsg.getAllianceId();
                        vc.type = chatMsg.getType().id();
                        vc.sendTime = chatMsg.getSendTime();
                        vc.redPackageId = chatMsg.getTextId();
                        vc.extData = ViewService.instance.createSimplestUserInfoView(redPackage.getUserId());
                        if (!redPackage.hasLeft()) {
                            vc.redPackageStatus = 1;
                        }
                    }
                }
                break;
                case SharePosition: {
                    WorldUser sender = WorldUserManager.getInstance().getUserRead(chatMsg.getUserId());
                    if (sender == null) {
                        return null;
                    }
                    vc = new ViewChat();
                    vc.id = chatMsg.getId();
                    ViewUserSimple vus = ViewService.instance.createSimplestUserInfoView(sender.getId());
                    if (vus == null)
                        return null;
                    vc.sender = vus;
                    vc.allianceId = chatMsg.getAllianceId();
                    vc.type = chatMsg.getType().id();
                    vc.sendTime = chatMsg.getSendTime();
                    ViewSharePos ext = new ViewSharePos();
                    ext.gid = chatMsg.getShareGid();
                    ext.x = chatMsg.getShareX();
                    ext.y = chatMsg.getShareY();
                    ext.serverId = chatMsg.getShareServerId();
                    ext.desc = chatMsg.getSharePos();
                    vc.extData = ext;
                }
                break;
                case ShareCrossMine: {
                    WorldUser sender = WorldUserManager.getInstance().getUserRead(chatMsg.getUserId());
                    if (sender == null) {
                        return null;
                    }
                    vc = new ViewChat();
                    vc.id = chatMsg.getId();
                    ViewUserSimple vus = ViewService.instance.createSimplestUserInfoView(sender.getId());
                    if (vus == null)
                        return null;
                    vc.sender = vus;
                    vc.allianceId = chatMsg.getAllianceId();
                    vc.type = chatMsg.getType().id();
                    vc.sendTime = chatMsg.getSendTime();
                    vc.extData = chatMsg.getShareCrossMineView();
                }
                break;
                case Equip: {
                    ViewUserSimple vus = ViewService.instance.createSimplestUserInfoView(chatMsg.getUserId());
                    if (vus == null)
                        return null;
                    vc = new ViewChat();
                    vc.id = chatMsg.getId();
                    vc.allianceId = chatMsg.getAllianceId();
                    vc.sendTime = chatMsg.getSendTime();
                    vc.type = chatMsg.getType().id();
                    vc.sender = vus;
                    ViewEquip ext = new ViewEquip();
                    ext.gid = chatMsg.getEquipGid();
                    ext.rank = chatMsg.getEquipLevel();
                    ext.excellentGid = chatMsg.getEquipExcellentGid();
                    ext.excellentValue = chatMsg.getEquipExcellentValue();
                    ext.strengthLvl = chatMsg.getEquipStrengthLvl();
                    vc.extData = ext;
                }
                break;
                case EquipDetail:{
                    ViewUserSimple vus = ViewService.instance.createSimplestUserInfoView(chatMsg.getUserId());
                    if (vus == null)
                        return null;
                    vc = new ViewChat();
                    vc.id = chatMsg.getId();
                    vc.allianceId = chatMsg.getAllianceId();
                    vc.sendTime = chatMsg.getSendTime();
                    vc.type = chatMsg.getType().id();
                    vc.sender = vus;
                    ViewEquip ext = new ViewEquip();
                    ext.gid = chatMsg.getEquipGid();
                    ext.rank = chatMsg.getEquipLevel();
                    ext.excellentGid = chatMsg.getEquipExcellentGid();
                    ext.excellentValue = chatMsg.getEquipExcellentValue();
                    ext.strengthLvl = chatMsg.getEquipStrengthLvl();
                    ext.diamonds = chatMsg.getDiamonds();
                    vc.extData = ext;
                }
                break;
                case ShareCityWar: {
                    ViewUserSimple vus = ViewService.instance.createSimplestUserInfoView(chatMsg.getUserId());
                    if (vus == null)
                        return null;
                    vc = new ViewChat();
                    vc.id = chatMsg.getId();
                    vc.allianceId = chatMsg.getAllianceId();
                    vc.sendTime = chatMsg.getSendTime();
                    vc.type = chatMsg.getType().id();
                    vc.cityWarPoint = chatMsg.getCityWarPoint();
                    vc.sender = vus;
                }
                break;
                case AllianceBossNext: {
                    WorldUser sender = WorldUserManager.getInstance().getUserRead(chatMsg.getUserId());
                    if (sender == null) {
                        return null;
                    }
                    vc = new ViewChat();
                    vc.id = chatMsg.getId();
                    vc.sender = new ViewUserSimple();
                    vc.sender.id = UserInfo.ADMIN_USER;
                    vc.allianceId = chatMsg.getAllianceId();
                    vc.type = chatMsg.getType().id();
                    vc.sendTime = chatMsg.getSendTime();
                    ViewAllianceChatExt ext = new ViewAllianceChatExt();
                    ext.v1 = chatMsg.getV1();
                    ext.v2 = chatMsg.getV2();
                    ext.v3 = chatMsg.getV3();
                    vc.extData = ext;
                }
                break;
                case ShareTitan: {
                    ViewUserSimple vus = ViewService.instance.createSimplestUserInfoView(chatMsg.getUserId());
                    if (vus == null)
                        return null;
                    vc = new ViewChat();
                    vc.id = chatMsg.getId();
                    vc.allianceId = chatMsg.getAllianceId();
                    vc.sendTime = chatMsg.getSendTime();
                    vc.type = chatMsg.getType().id();
                    vc.sender = vus;
                    ViewShareTitan ext = chatMsg.getShareTitan();
                    vc.extData = ext;
                }
                break;
                case TeamRacingTeamShare: {
                    ViewUserSimple vus = ViewService.instance.createSimplestUserInfoView(chatMsg.getUserId());
                    if (vus == null)
                        return null;
                    vc = new ViewChat();
                    vc.id = chatMsg.getId();
                    vc.allianceId = chatMsg.getAllianceId();
                    vc.sendTime = chatMsg.getSendTime();
                    vc.type = chatMsg.getType().id();
                    vc.sender = vus;
                    ViewShareTeam ext = chatMsg.getShareTeam();
                    vc.extData = ext;
                }
                break;
                case BigHitShare: {
                    ViewUserSimple vus = ViewService.instance.createSimplestUserInfoView(chatMsg.getUserId());
                    if (vus == null)
                        return null;
                    vc = new ViewChat();
                    vc.id = chatMsg.getId();
                    vc.allianceId = chatMsg.getAllianceId();
                    vc.sendTime = chatMsg.getSendTime();
                    vc.type = chatMsg.getType().id();
                    vc.sender = vus;
                    ViewShareBigHit ext = chatMsg.getShareBigHit();
                    vc.extData = ext;
                }
                break;
                case UraniumWishCard: {
                    ViewUserSimple vus = ViewService.instance.createSimplestUserInfoView(chatMsg.getUserId());
                    if (vus != null) {
                        vc = new ViewChat();
                        vc.id = chatMsg.getId();
                        vc.allianceId = chatMsg.getAllianceId();
                        vc.sendTime = chatMsg.getSendTime();
                        vc.type = chatMsg.getType().id();
                        vc.sender = vus;
                        ViewShareUraniumWishCard ext = chatMsg.getShareUraniumWishCard();
                        if (ext == null) {
                            return null;
                        }
                        vc.extData = ext;
                    }
                    break;
                }
                case ShareTitanSkin: {
                    ViewUserSimple vus = ViewService.instance.createSimplestUserInfoView(chatMsg.getUserId());
                    if (vus == null)
                        return null;
                    vc = new ViewChat();
                    vc.id = chatMsg.getId();
                    vc.allianceId = chatMsg.getAllianceId();
                    vc.sendTime = chatMsg.getSendTime();
                    vc.type = chatMsg.getType().id();
                    vc.sender = vus;
                    ViewShareTitanSkin ext = chatMsg.getShareTitanSkin();
                    vc.extData = ext;
                }
                break;
                case ShareHero: {
                    ViewUserSimple vus = ViewService.instance.createSimplestUserInfoView(chatMsg.getUserId());
                    if (vus == null)
                        return null;
                    vc = new ViewChat();
                    vc.id = chatMsg.getId();
                    vc.allianceId = chatMsg.getAllianceId();
                    vc.sendTime = chatMsg.getSendTime();
                    vc.type = chatMsg.getType().id();
                    vc.sender = vus;
                    ViewShareHero shareHero = chatMsg.getShareHero();
                    if (shareHero == null) {
                        return null;
                    } else {
                        vc.extData = chatMsg.getShareHero();
                    }
                }
                break;
                case PvpRallyShare: {
                    ViewUserSimple vus = ViewService.instance.createSimplestUserInfoView(chatMsg.getUserId());
                    if (vus == null)
                        return null;
                    vc = new ViewChat();
                    vc.id = chatMsg.getId();
                    vc.allianceId = chatMsg.getAllianceId();
                    vc.sendTime = chatMsg.getSendTime();
                    vc.type = chatMsg.getType().id();
                    vc.sender = vus;
                    vc.extData = chatMsg.getPvpRallyShare();
                }
                break;
                
                case powerAssessShare : {
                    ViewUserSimple vus = ViewService.instance.createSimplestUserInfoView(chatMsg.getUserId());
                    if (vus == null)
                        return null;
                    vc = new ViewChat();
                    vc.id = chatMsg.getId();
                    vc.allianceId = chatMsg.getAllianceId();
                    vc.sendTime = chatMsg.getSendTime();
                    vc.type = chatMsg.getType().id();
                    vc.sender = vus;
                    vc.extData = chatMsg.getPowerAssessShare();
                }
                break;
                case valleyWar:
                case TkWar:{
                    vc = new ViewChat();
                    if (chatMsg.getUserId() != 0) {
                        ViewUserSimple vus = ViewService.instance.createSimplestUserInfoView(chatMsg.getUserId());
                        if (vus == null) {
                            return null;
                        }
                        vc.sender = vus;
                    } else {
                        vc.sender = new ViewUserSimple();
                        vc.sender.id = UserInfo.ADMIN_USER;
                    }
                    vc.id = chatMsg.getId();
                    vc.allianceId = chatMsg.getAllianceId();
                    vc.sendTime = chatMsg.getSendTime();
                    vc.type = chatMsg.getType().id();
                    ViewSharePos ext = new ViewSharePos();
                    ext.gid = chatMsg.getShareGid();
                    ext.serverId = chatMsg.getShareServerId();
                    ext.desc = chatMsg.getSharePos();
                    vc.extData = ext;
                }
                break;
                case Emoji: {
                    ViewUserSimple vus = ViewService.instance.createSimplestUserInfoView(chatMsg.getUserId());
                    if (vus == null) {
                        return null;
                    }
                    vc = new ViewChat();
                    vc.id = chatMsg.getId();
                    vc.allianceId = chatMsg.getAllianceId();
                    vc.sendTime = chatMsg.getSendTime();
                    vc.type = chatMsg.getType().id();
                    vc.sender = vus;
                    vc.emoji = chatMsg.getEmojiGid();
                }
                break;
                case ShareValleyNodePos:
                {
                    WorldUser sender = WorldUserManager.getInstance().getUserRead(chatMsg.getUserId());
                    if (sender == null) {
                        return null;
                    }
                    vc = new ViewChat();
                    vc.id = chatMsg.getId();
                    ViewUserSimple vus = ViewService.instance.createSimplestUserInfoView(sender.getId());
                    if (vus == null)
                        return null;
                    vc.sender = vus;
                    vc.allianceId = chatMsg.getAllianceId();
                    vc.type = chatMsg.getType().id();
                    vc.sendTime = chatMsg.getSendTime();
                    vc.extData = chatMsg.getShareValleyNodePosView();
                }
                break;
                case TkShareNodePos:{
                    WorldUser sender = WorldUserManager.getInstance().getUserRead(chatMsg.getUserId());
                    if (sender == null) {
                        return null;
                    }
                    vc = new ViewChat();
                    vc.id = chatMsg.getId();
                    ViewUserSimple vus = ViewService.instance.createSimplestUserInfoView(sender.getId());
                    if (vus == null)
                        return null;
                    vc.sender = vus;
                    vc.allianceId = chatMsg.getAllianceId();
                    vc.type = chatMsg.getType().id();
                    vc.sendTime = chatMsg.getSendTime();
                    vc.extData = chatMsg.getShareTkNodePosView();
                }
                break;
                case ShareSurvivalNodePos:
                {
                    WorldUser sender = WorldUserManager.getInstance().getUserRead(chatMsg.getUserId());
                    if (sender == null) {
                        return null;
                    }
                    vc = new ViewChat();
                    vc.id = chatMsg.getId();
                    ViewUserSimple vus = ViewService.instance.createSimplestUserInfoView(sender.getId());
                    if (vus == null)
                        return null;
                    vc.sender = vus;
                    vc.allianceId = chatMsg.getAllianceId();
                    vc.type = chatMsg.getType().id();
                    vc.sendTime = chatMsg.getSendTime();
                    vc.extData = chatMsg.getShareSurvivalNodePosView();
                }
                break;
                case DecorateDock: {
                    ViewUserSimple vus = ViewService.instance.createSimplestUserInfoView(chatMsg.getUserId());
                    if (vus == null) {
                        return null;
                    }
                    vc = new ViewChat();
                    vc.id = chatMsg.getId();
                    vc.allianceId = chatMsg.getAllianceId();
                    vc.sendTime = chatMsg.getSendTime();
                    vc.type = chatMsg.getType().id();
                    vc.sender = vus;
                    ViewDecorateBuildingShare ext = chatMsg.getShareDecorateDock();
                    vc.extData = ext;
                    break;
                }
                case DecorateBuilding: {
                    ViewUserSimple vus = ViewService.instance.createSimplestUserInfoView(chatMsg.getUserId());
                    if (vus == null) {
                        return null;
                    }
                    vc = new ViewChat();
                    vc.id = chatMsg.getId();
                    vc.allianceId = chatMsg.getAllianceId();
                    vc.sendTime = chatMsg.getSendTime();
                    vc.type = chatMsg.getType().id();
                    vc.sender = vus;
                    ViewDecorateBuildingShare ext = chatMsg.getShareDecorateBuilding();
                    vc.extData = ext;
                    break;
                }
                case Fighter: {
                    ViewUserSimple vus = ViewService.instance.createSimplestUserInfoView(chatMsg.getUserId());
                    if (vus == null) {
                        return null;
                    }
                    vc = new ViewChat();
                    vc.id = chatMsg.getId();
                    vc.allianceId = chatMsg.getAllianceId();
                    vc.sendTime = chatMsg.getSendTime();
                    vc.type = chatMsg.getType().id();
                    vc.sender = vus;
                    ViewShareFighter ext = chatMsg.getShareFighter();
                    vc.extData = ext;
                    break;
                }
                case GiveFlower: {
                    ViewUserSimple vus = ViewService.instance.createSimplestUserInfoView(chatMsg.getUserId());
                    if (vus == null) {
                        return null;
                    }
                    vc = new ViewChat();
                    vc.id = chatMsg.getId();
                    vc.allianceId = chatMsg.getAllianceId();
                    vc.sendTime = chatMsg.getSendTime();
                    vc.type = chatMsg.getType().id();
                    vc.sender = vus;
                    ViewShareGiveFlower ext = chatMsg.getViewShareGiveFlower();
                    vc.extData = ext;
                    break;
                }
                case SurvivalWarReplay: {
                    WorldUser sender = WorldUserManager.getInstance().getUserRead(chatMsg.getUserId());
                    if (sender == null) {
                        return null;
                    }
                    vc = new ViewChat();
                    vc.id = chatMsg.getId();
                    ViewUserSimple vus = ViewService.instance.createSimplestUserInfoView(sender.getId());
                    if (vus == null)
                        return null;
                    vc.sender = vus;
                    vc.allianceId = chatMsg.getAllianceId();
                    vc.type = chatMsg.getType().id();
                    vc.sendTime = chatMsg.getSendTime();
                    vc.extData = chatMsg.getSurvivalReplay();
                    break;
                }
                case UnrivaledMonthly: {
                    ViewUserSimple vus = ViewService.instance.createSimplestUserInfoView(chatMsg.getUserId());
                    if (vus == null) {
                        return null;
                    }
                    vc = new ViewChat();
                    vc.id = chatMsg.getId();
                    vc.allianceId = chatMsg.getAllianceId();
                    vc.sendTime = chatMsg.getSendTime();
                    vc.type = chatMsg.getType().id();
                    vc.sender = vus;
                    ViewShareUnrivaledMonthly ext = chatMsg.getViewUnrivaledMonthly();
                    vc.extData = ext;
                    break;
                }
                case SurvivalWarInspire: 
                case SurvivalWarSpy :
                {
                    WorldUser sender = WorldUserManager.getInstance().getUserRead(chatMsg.getUserId());
                    if (sender == null) {
                        return null;
                    }
                    vc = new ViewChat();
                    vc.id = chatMsg.getId();
                    ViewUserSimple vus = ViewService.instance.createSimplestUserInfoView(sender.getId());
                    if (vus == null)
                        return null;
                    vc.sender = vus;
                    vc.allianceId = chatMsg.getAllianceId();
                    vc.type = chatMsg.getType().id();
                    vc.sendTime = chatMsg.getSendTime();
                    ViewAllianceChatExt ext = new ViewAllianceChatExt();
                    ext.v1 = chatMsg.getV1();
                    ext.v2 = chatMsg.getV2();
                    ext.v3 = chatMsg.getV3();
                    vc.extData = ext;
                    break;
                }
                case SurvivalWarUseItem1: {
                	 WorldUser sender = WorldUserManager.getInstance().getUserRead(chatMsg.getUserId());
                     if (sender == null) {
                         return null;
                     }
                     vc = new ViewChat();
                     vc.id = chatMsg.getId();
                     ViewUserSimple vus = ViewService.instance.createSimplestUserInfoView(sender.getId());
                     if (vus == null)
                         return null;
                     vc.sender = vus;
                     vc.allianceId = chatMsg.getAllianceId();
                     vc.type = chatMsg.getType().id();
                     vc.sendTime = chatMsg.getSendTime();
                     ViewAllianceChatExt ext = new ViewAllianceChatExt();
                     ext.v1 = chatMsg.getV1();
                     ext.v2 = chatMsg.getV2();
                     ext.v3 = chatMsg.getV3();
                     ext.v4 = chatMsg.getV4();
                     ext.v5 = chatMsg.getV5();
                     vc.extData = ext;
                }
                break;
                case SurvivalWarUseItem2 :{
                    vc = new ViewChat();
                    vc.id = chatMsg.getId();
                    vc.sender = new ViewUserSimple();
                    vc.sender.id = UserInfo.ADMIN_USER;
                    vc.allianceId = chatMsg.getAllianceId();
                    vc.type = chatMsg.getType().id();
                    vc.sendTime = chatMsg.getSendTime();
                    ViewAllianceChatExt ext = new ViewAllianceChatExt();
                    ext.v1 = chatMsg.getV1();
                    ext.v2 = chatMsg.getV2();
                    ext.v3 = chatMsg.getV3();
                    ext.v4 = chatMsg.getV4();
                    ext.v5 = chatMsg.getV5();
                    vc.extData = ext;
                }
                break;
                case ExpeditionWarPrepareUseSkill: {
                    vc = new ViewChat();
                    vc.id = chatMsg.getId();
                    vc.sender = new ViewUserSimple();
                    vc.sender.id = UserInfo.ADMIN_USER;
                    vc.allianceId = chatMsg.getAllianceId();
                    vc.type = chatMsg.getType().id();
                    vc.sendTime = chatMsg.getSendTime();
                    ViewEWPrepareSkillChat ext = chatMsg.getViewEWPrepareSkillChat();
                    vc.extData = ext;
                    break;
                }
                default:
                    throw RPCExceptions.unknow("unsupporteds chat type");
            }
            if (vc != null && vc.sender != null && vc.sender.id > 0 && vc.sender.allianceId > 0) {
                AllianceMember member = AllianceService.instance.getAllianceMember(vc.sender.allianceId, vc.sender.id);
                if (member != null) {
                    vc.sender.allianceRank = member.getRank();
                }
            }
        } catch (Exception e) {
            LoggerService.error(this.getClass() + " error!", e);
            return null;
        }
        return vc;
    }

    private ViewBattleReportShare createCrossMineBattleMailShareReport(AllianceShare allianceShare) {
        ViewBattleReportShare shareReport;

        CrossMineBattleMail mail = (CrossMineBattleMail) allianceShare.fromData();
        shareReport = new ViewBattleReportShare();
        PvpUser otherUser = null;

        boolean isAttacker = mail.isAttacker(allianceShare.getSenderId());
        if (isAttacker) {
            shareReport.shareType = BattleReportShareType.AttackOther.id();
            shareReport.win = mail.isWin();
            otherUser = mail.getDefender();
        } else {
            shareReport.shareType = BattleReportShareType.BeingAttacked.id();
            shareReport.win = !mail.isWin();
            otherUser = mail.getAttacker();
        }

        shareReport.otherUserName = otherUser.getUserName();
        if (otherUser.getAllianceId() > AllianceInfo.NO_ALLIANCE) {
            shareReport.otherAllianceShortName = otherUser.getAllianceShortName();
        }
        shareReport.crossMine = true;
        return shareReport;
    }

    private ViewBattleReportShare createSpyActiveMailShareReport(AllianceShare allianceShare) {
        ViewBattleReportShare shareReport;
        SpyActiveMail mail = (SpyActiveMail) allianceShare.fromData();
        shareReport = new ViewBattleReportShare();
        shareReport.shareType = BattleReportShareType.SpyOther.id();

        long targetId = mail.getTargetId();
        int targetGID = mail.getNodeGid();
        shareReport.otherBuildingGid = targetGID;
        if (GlobalType.isAllianceBuilding(targetGID)) {
            if (mail.getTargetInfo() == null) {
                WorldAlliance worldAlliance = WorldAllianceManager.getInstance().getAllianceRead(targetId);
                if (worldAlliance == null)
                    return null;
                shareReport.otherAllianceShortName = worldAlliance.getShortName();
            } else {
                shareReport.otherAllianceShortName = mail.getTargetInfo().getAllianceShortName();
            }
        } else if (GlobalType.cityMajorCity.id() == targetGID || GlobalType.mapCity.id() == targetGID || GlobalType.isCityResourceBuilding(targetGID)) {
            if (mail.getTargetInfo() == null) {
                WorldUser worldUser = WorldUserManager.getInstance().getUserRead(targetId);
                if (worldUser == null)
                    return null;
                shareReport.otherUserName = worldUser.getName();
                if (worldUser.hasAlliance()) {
                    WorldAlliance worldAlliance = WorldAllianceManager.getInstance().getAllianceRead(worldUser.getAllianceId());
                    if (worldAlliance != null)
                        shareReport.otherAllianceShortName = worldAlliance.getShortName();
                }
            } else {
                shareReport.otherUserName = mail.getTargetInfo().getUserName();
                if (mail.getTargetInfo().getAllianceId() > 0l) {
                    shareReport.otherAllianceShortName = mail.getTargetInfo().getAllianceShortName();
                }
            }
        }
        return shareReport;
    }

    private ViewBattleReportShare createPvpMailShareReport(AllianceShare allianceShare) {
        ViewBattleReportShare shareReport;
        PvpMail mail = (PvpMail) allianceShare.fromData();
        shareReport = new ViewBattleReportShare();

        if (mail.isOld()) {
            long otherUserId = UserInfo.NO_USER;

            boolean isAttacker = mail.getAttackers().containsKey(allianceShare.getSenderId());
            if (isAttacker) {
                shareReport.shareType = BattleReportShareType.AttackOther.id();
                otherUserId = mail.getLocUser();
                shareReport.win = mail.isWin();
            } else {
                shareReport.shareType = BattleReportShareType.BeingAttacked.id();
                otherUserId = mail.firstAttackerId();
                shareReport.win = !mail.isWin();
            }

            if (otherUserId == UserInfo.NO_USER) {
                shareReport.otherUserName = "(" + mail.getLocAllianceShortName() + ")" + mail.getLocAllianceFullName();
            } else {
                WorldUser worldUser = WorldUserManager.getInstance().getUserRead(otherUserId);
                if (worldUser == null)
                    return null;
                shareReport.otherUserName = worldUser.getName();
                WorldAlliance worldAlliance = WorldAllianceManager.getInstance().getAllianceRead(worldUser.getAllianceId());
                if (worldAlliance != null)
                    shareReport.otherAllianceShortName = worldAlliance.getShortName();
            }
        } else {
            PvpUser otherUser = null;
            boolean isAttacker = mail.getAttackers().containsKey(allianceShare.getSenderId());
            if (isAttacker) {
                shareReport.shareType = BattleReportShareType.AttackOther.id();
                shareReport.win = mail.isWin();
                otherUser = mail.getLocPvpUserInfo();
            } else {
                shareReport.shareType = BattleReportShareType.BeingAttacked.id();
                shareReport.win = !mail.isWin();
                otherUser = mail.firstAttacker();
            }

            if (otherUser == null) {
                shareReport.otherUserName = "(" + mail.getLocAllianceShortName() + ")" + mail.getLocAllianceFullName();
            } else {
                shareReport.otherUserName = otherUser.getUserName();
                if (otherUser.getAllianceId() > AllianceInfo.NO_ALLIANCE)
                    shareReport.otherAllianceShortName = otherUser.getAllianceShortName();
            }
        }
        shareReport.otherBuildingGid = mail.getLocGid();
        if(mail.getValleyWarId() > 0 && mail.getLocX() > 0) {
        	shareReport.valleyNodeId = mail.getLocX();
        }
        if(mail.getTkWarId() > 0 && mail.getLocX() > 0) {
        	shareReport.tkNodeId = mail.getLocX();
        }
        if(mail.getItemGid() > 0) {
        	shareReport.royalItemGid = mail.getItemGid();
        }
        if(mail.getSurvivalWarId() > 0 && mail.getLocX() > 0) {
        	shareReport.swNodeId = mail.getLocX();
        }
        return shareReport;
    }

    public ViewTopic createViewTopic(long topicId, long requestUserId) {
        TopicInfo topic = ChatService.instance.findById(TopicInfo.class, topicId);
        ViewTopic vt = null;
        if (topic != null) {
            if (BlackListManager.instance.inBlackList(requestUserId, topic.getUserId()))
                return null;
            if (!topic.isOnlySender() || (topic.isOnlySender() && topic.getUserId() == requestUserId)) {
                ViewUserSimple vus = ViewService.instance.createSimplestUserInfoView(topic.getUserId());
                if (topic.getTextId() != TransBasic.NO_TEXT && SystemConfigService.instance.isForceForbiddenCN()) {
                    if (WorldUserManager.getInstance().getLanguage(topic.getUserId()) != GameLanguage.zh_CN
                            && WorldUserManager.getInstance().getLanguage(requestUserId) == GameLanguage.zh_CN) {
                        return null;
                    }
                }
                if (vus != null) {
                    vt = new ViewTopic();
                    vt.id = topic.getId();
                    vt.sender = vus;
                    if (topic.getBattleReport() != 0L) {
                        vt.topicType = 3;

                        ViewBattleReportShare shareReport = null;

                        AllianceShare allianceShare = ChatService.instance.findAllianceShareById(topic.getBattleReport());
                        if (allianceShare == null) {
                            return null;
                        }
                        if (allianceShare.getMailType() == MailType.Pvp) {
                            PvpMail mail = (PvpMail) allianceShare.fromData();
                            shareReport = new ViewBattleReportShare();

                            if (mail.isOld()) {
                                long otherUserId = UserInfo.NO_USER;

                                boolean isAttacker = mail.getAttackers().containsKey(allianceShare.getSenderId());
                                if (isAttacker) {
                                    shareReport.shareType = BattleReportShareType.AttackOther.id();
                                    otherUserId = mail.getLocUser();
                                    shareReport.win = mail.isWin();
                                } else {
                                    shareReport.shareType = BattleReportShareType.BeingAttacked.id();
                                    otherUserId = mail.firstAttackerId();
                                    shareReport.win = !mail.isWin();
                                }

                                if (otherUserId == UserInfo.NO_USER) {
                                    shareReport.otherUserName = "(" + mail.getLocAllianceShortName() + ")" + mail.getLocAllianceFullName();
                                } else {
                                    WorldUser worldUser = WorldUserManager.getInstance().getUserRead(otherUserId);
                                    if (worldUser == null)
                                        return null;
                                    shareReport.otherUserName = worldUser.getName();
                                    WorldAlliance worldAlliance = WorldAllianceManager.getInstance().getAllianceRead(worldUser.getAllianceId());
                                    if (worldAlliance != null)
                                        shareReport.otherAllianceShortName = worldAlliance.getShortName();
                                }
                            } else {
                                PvpUser otherUser = null;
                                boolean isAttacker = mail.getAttackers().containsKey(allianceShare.getSenderId());
                                if (isAttacker) {
                                    shareReport.shareType = BattleReportShareType.AttackOther.id();
                                    shareReport.win = mail.isWin();
                                    otherUser = mail.getLocPvpUserInfo();
                                } else {
                                    shareReport.shareType = BattleReportShareType.BeingAttacked.id();
                                    shareReport.win = !mail.isWin();
                                    otherUser = mail.firstAttacker();
                                }

                                if (otherUser == null) {
                                    shareReport.otherUserName = "(" + mail.getLocAllianceShortName() + ")" + mail.getLocAllianceFullName();
                                } else {
                                    shareReport.otherUserName = otherUser.getUserName();
                                    if (otherUser.getAllianceId() > AllianceInfo.NO_ALLIANCE) {
                                        shareReport.otherAllianceShortName = otherUser.getAllianceShortName();
                                    }
                                }
                            }
                            shareReport.otherBuildingGid = mail.getLocGid();
                            shareReport.shareMailId = allianceShare.getId();
                            if(mail.getValleyWarId() > 0 && mail.getLocX() > 0) {
                            	shareReport.valleyNodeId = mail.getLocX();
                            }
                            if(mail.getTkWarId() > 0 && mail.getLocX() > 0) {
                            	shareReport.tkNodeId = mail.getLocX();
                            }
                            if(mail.getItemGid() > 0) {
                            	shareReport.royalItemGid = mail.getItemGid();
                            }
                            if(mail.getSurvivalWarId() > 0 && mail.getLocX() > 0) {
                            	shareReport.swNodeId = mail.getLocX();
                            }
                        } else if (allianceShare.getMailType() == MailType.CrossMineOccupyBattle
                                || allianceShare.getMailType() == MailType.CrossMineRobBattle) {
                            shareReport = this.createCrossMineBattleMailShareReport(allianceShare);
                            shareReport.shareMailId = allianceShare.getId();
                        }
                        if (shareReport != null) {
                            vt.extData = shareReport;
                        } else {
                            return null;
                        }
                    } else if (topic.getDrawId() != 0L) {
                        vt.topicType = 2;
                        vt.drawId = topic.getDrawId();
                    } else if (topic.getEquipGid() != 0) {
                        if (topic.getDiamonds().size() > 0) {
                            vt.topicType = 50;
                            ViewEquip ext = new ViewEquip();
                            ext.gid = topic.getEquipGid();
                            ext.rank = topic.getEquipLevel();
                            ext.excellentGid = topic.getEquipExcellentGid();
                            ext.excellentValue = topic.getEquipExcellentValue();
                            ext.strengthLvl = topic.getEquipStrengthLvl();
                            ext.diamonds = topic.getDiamonds();
                            vt.extData = ext;
                        } else {
                            vt.topicType = 18;
                            ViewEquip ext = new ViewEquip();
                            ext.gid = topic.getEquipGid();
                            ext.rank = topic.getEquipLevel();
                            ext.excellentGid = topic.getEquipExcellentGid();
                            ext.excellentValue = topic.getEquipExcellentValue();
                            ext.strengthLvl = topic.getEquipStrengthLvl();
                            vt.extData = ext;
                        }
                    } else if (topic.getAlliBattleReport() != BattleReport.NO_REPORT) {
                        vt.topicType = 4;
                        vt.alliBattleReportId = topic.getAlliBattleReport();
                        if (topic.getAlliBattleReportSimple() == null)
                            return null;
                        vt.extData = topic.getAlliBattleReportSimple();
                    }else if(topic.getCityWarPoint() != -1){
                        vt.topicType = 28;
                        vt.cityWarPoint = topic.getCityWarPoint();
                    }else if(topic.getPresidentPackageId() != 0){
                        KingdomPresidentPackage presidentPackage = KingdomService.instance.findById(KingdomPresidentPackage.class, topic.getPresidentPackageId());
                        if (presidentPackage != null) {
                            WorldUser sender = WorldUserManager.getInstance().getUserRead(topic.getUserId());
                            if (sender == null) {
                                return null;
                            }
                        }
                        vt.topicType = 31;
                        vt.presidentPackageId = topic.getPresidentPackageId();
                        vt.presidentPackageGid = presidentPackage.getPackageGid();
                        GameLanguage toLan = WorldUserManager.getInstance().getLanguage(requestUserId);
                        TopicContentText contentText = TextService.instance.getText(TopicContentText.class, topic.getUserId(), topic.getTextId());
                        if (contentText == null) {
                            vt.content = presidentPackage.getMessage();
                        } else {
                            GameLanguage fromLan = contentText.getDefaultLan();
                            vt.content = BadWordManager.instance.removeInvalidWords(requestUserId, contentText.getText(fromLan));
                            if (toLan != fromLan) {
                                vt.content2 = BadWordManager.instance.removeInvalidWords(requestUserId,
                                        TextService.instance.getTopicContentTextTranslateStr(contentText.getId(), toLan.id()));
                                if (StringUtils.isEmpty(vt.content2) || StringUtils.equals(vt.content, vt.content2)) {
                                    vt.content2 = null;
                                }
                            }
                        }
                        if (presidentPackage.isExpire()) {
                            vt.presidentPackageStatus = 2;
                        } else if (!presidentPackage.hasLeft()) {
                            vt.presidentPackageStatus = 1;
                        } else if (presidentPackage.hasGot(requestUserId)) {
                            vt.presidentPackageStatus = 3;
                        } else {
                            vt.presidentPackageStatus = 0;
                        }
                    } else if (!StringUtil.isNullOrTrimEmpty(topic.getTeam())) {
                        vt.topicType = ViewChatType.TeamRacingTeamShare.id();
                        vt.extData = topic.getShareTeam();
                    } else if (!StringUtil.isNullOrTrimEmpty(topic.getBigHit())) {
                        vt.topicType = ViewChatType.BigHitShare.id();
                        vt.extData = topic.getShareBigHit();
                    } else if (!StringUtil.isNullOrTrimEmpty(topic.getTitan())) {
                        vt.topicType = ViewChatType.ShareTitan.id();
                        vt.extData = topic.getShareTitan();
                    } else if (!StringUtil.isNullOrTrimEmpty(topic.getV1())) {
                        if (topic.getType() == ViewChatType.UraniumWishCard.id()) {
                            vt.topicType = topic.getType();
                            vt.extData = topic.getShareUraniumWishCard();
                        } else {
                            vt.topicType = ViewChatType.ShareTitanSkin.id();
                            vt.extData = topic.getShareTitanSkin();
                        }
                    } else if (!StringUtil.isNullOrTrimEmpty(topic.getDecorateDock())) {
                        vt.topicType = ViewChatType.DecorateDock.id();
                        vt.extData = topic.getShareDecorateDock();
                    } else if (!StringUtil.isNullOrTrimEmpty(topic.getDecorateBuilding())) {
                        vt.topicType = ViewChatType.DecorateBuilding.id();
                        vt.extData = topic.getShareDecorateBuilding();
                    } else if (!StringUtil.isNullOrTrimEmpty(topic.getFighter())) {
                        vt.topicType = ViewChatType.Fighter.id();
                        vt.extData = topic.getShareFighter();
                    } else if (!StringUtil.isNullOrTrimEmpty(topic.getGiveFlower())) {
                        vt.topicType = ViewChatType.GiveFlower.id();
                        vt.extData = topic.getViewShareGiveFlower();
                    } else if (topic.getHeroGid() != 0 || !StringUtil.isNullOrTrimEmpty(topic.getShareHeroStr())) {
                        vt.topicType = ViewChatType.ShareHero.id();
                        ViewShareHero shareHero = topic.getShareHero();
                        if (shareHero == null) {
                            return null;
                        } else {
                            vt.extData = topic.getShareHero();
                        }
                    } else if (topic.getAssessedPower() > 0 && !StringUtil.isNullOrTrimEmpty(topic.getPartPower())) {
                        vt.topicType = ViewChatType.powerAssessShare.id();
                        vt.extData = topic.getPowerAssessShare();
                    } else if (topic.getEmojiGid() > 0) {
                        vt.topicType = ViewChatType.Emoji.id();
                        vt.emoji = topic.getEmojiGid();
                    } else if (topic.getType() == ViewChatType.SurvivalWarReplay.id()) {
                        vt.topicType = topic.getType();
                        vt.extData = topic.getSurvivalReplay();
                    } else if (topic.getType() == ViewChatType.UnrivaledMonthly.id()) {
                        vt.topicType = topic.getType();
                        vt.extData = topic.getViewUnrivaledMonthly();
                    } else { // 翻译后的语言
                        GameLanguage toLan = WorldUserManager.getInstance().getLanguage(requestUserId);
                        TopicContentText contentText = TextService.instance.getText(TopicContentText.class, topic.getUserId(), topic.getTextId());
                        if (contentText != null) {
                            int festivalId = ChatService.instance.getFestvialId(contentText);
                            if (festivalId > 0)
                                vt.festival = festivalId;
                            GameLanguage fromLan = contentText.getDefaultLan();
                            vt.content = BadWordManager.instance.removeInvalidWords(requestUserId, contentText.getText(fromLan));
                            if (toLan != fromLan) {
                                vt.content2 = BadWordManager.instance.removeInvalidWords(requestUserId,
                                        TextService.instance.getTopicContentTextTranslateStr(contentText.getId(), toLan.id()));
                                if (StringUtils.isEmpty(vt.content2) || StringUtils.equals(vt.content, vt.content2)) {
                                    vt.content2 = null;
                                }
                            }
                        }
                        vt.topicType = 1;
                    }
                    vt.sendTime = topic.getSendTime();
                    vt.isLiked = topic.getLikes().contains(requestUserId);
                    vt.likeNum = topic.getLikes().size();
                    vt.commentNum = topic.getCommentNum();
                    vt.isShare = topic.isShare();
                    vt.lastCommentTime = topic.getLastCommentTime();
                    vt.follow = TopicFollowerManager.instance.isFollow(topicId, requestUserId);
                    vt.followNum = TopicFollowerManager.instance.getFollowNum(topicId);
                    if (topic.isTicker()) {
                        vt.ticker = 1;
                    }
                }
            }
        }
        return vt;
    }

    public List<ViewTopicComment> createViewTopicCommentList(long topicId, List<Long> commentTextIds, long requestUserId) {
        List<ViewTopicComment> list = Lists.newArrayList();
        for (long commentTextId : commentTextIds) {
            ViewTopicComment vtc = this.createViewTopicComment(topicId, commentTextId, requestUserId);
            if (vtc != null) {
                list.add(vtc);
            }
        }
        return list;
    }

    public ViewTopicComment createViewTopicComment(long topicId, long commentTextId, long requestUserId) {
        TopicInfo topic = ChatService.instance.findById(TopicInfo.class, topicId);
        if (topic == null)
            return null;
        TopicCommentText text = TextService.instance.getText(TopicCommentText.class, requestUserId, commentTextId);
        if (text == null)
            return null;
        if (BlackListManager.instance.inBlackList(requestUserId, text.getUserId()))
            return null;
        if (!WorldUserManager.getInstance().isLocalUser(text.getUserId())) {
            return null;
        }

        if (SystemConfigService.instance.isForceForbiddenCN()) {
            if (WorldUserManager.getInstance().getLanguage(text.getUserId()) != GameLanguage.zh_CN
                    && WorldUserManager.getInstance().getLanguage(requestUserId) == GameLanguage.zh_CN) {
                return null;
            }
        }

        ViewTopicComment vtc = new ViewTopicComment();
        vtc.commentId = commentTextId;
        vtc.topicId = topicId;
        ViewUserSimple vus = ViewService.instance.createSimplestUserInfoView(text.getUserId());
        if (vus == null)
            return null;
        vtc.sender = vus;
        WorldUser topicUser = WorldUserManager.getInstance().getUserRead(topic.getUserId());
        if (topicUser == null) {
            return null;
        }
        GameLanguage toLan = WorldUserManager.getInstance().getLanguage(requestUserId);
        WorldUser requestUser = WorldUserManager.getInstance().getUserRead(requestUserId);

        int festivalId = ChatService.instance.getFestvialId(text);
        if (festivalId > 0)
            vtc.festival = festivalId;

        boolean needTranslate = TextService.instance.needTranslate(requestUser, text);
        if (needTranslate) {
            TranslateManager.instance.submit(new TranslateEvent(text, requestUser.getLanguage()));
        }

        GameLanguage fromLan = text.getDefaultLan();
        vtc.content = BadWordManager.instance.removeInvalidWords(requestUserId, text.getText(fromLan));

        if (toLan != fromLan) {
            vtc.content2 = BadWordManager.instance.removeInvalidWords(requestUserId,
                    TextService.instance.getTopicCommentTextTranslateStr(text.getId(), toLan.id()));
            if (Strings.isNullOrEmpty(vtc.content2) || StringUtils.equals(vtc.content, vtc.content2)) {
                vtc.content2 = null;
            }
        }

        vtc.sendTime = text.getSendTime();

        if (text.getAtUserId() > 0 && WorldUserManager.getInstance().isLocalUser(text.getAtUserId())) {
            WorldUser atUser = WorldUserManager.getInstance().getUserRead(text.getAtUserId());
            if (atUser != null) {
                vtc.atUserName = atUser.getName();
            }
        }
        if (text.getEmojiGid() > 0) {
            vtc.emoji = text.getEmojiGid();
        }
        return vtc;
    }

    public ViewCityBuff createViewCityBuff(CityBuff effect) {
        ViewCityBuff vce = new ViewCityBuff();
        vce.id = effect.getId();
        vce.gid = effect.getGid();
        vce.level = effect.getLevel();
        vce.expireTime = effect.getExpireTime() > 0 ? effect.getExpireTimeInt() : -1;
        vce.defaultSkin = effect.isDefaultSkin() ? 1 : null;
        vce.permanentSkin = effect.isPermanentSkin() ? 1 : null;

        if(effect.getFromUserName() != null){
            vce.fromUserName = effect.getFromUserName();
            if(effect.getFromAllianceName() != null){
                vce.fromAllianceName = effect.getFromAllianceName();
            }
            vce.effectValue = effect.getEffectValue();
        }
        return vce;
    }
    
    /**
     *	 修改城市上显示的buff过期时间bug问题，为了不影响其他地方逻辑单独拆除来一个方法
     * @param effect
     * @return
     */
    public ViewCityBuff createViewCityBuff2(CityBuff effect) {
        ViewCityBuff vce = new ViewCityBuff();
        vce.id = effect.getId();
        vce.gid = effect.getGid();
        vce.level = effect.getLevel();
        vce.expireTime = effect.getExpireTime() > 0 ? effect.getExpireTimeInt() : -1;
        vce.defaultSkin = effect.isDefaultSkin() ? 1 : null;
        vce.permanentSkin = effect.isPermanentSkin() ? 1 : null;

        if(effect.getFromUserName() != null){
            vce.fromUserName = effect.getFromUserName();
            if(effect.getFromAllianceName() != null){
                vce.fromAllianceName = effect.getFromAllianceName();
            }
            vce.effectValue = effect.getEffectValue();
        }
        return vce;
    }


    /**
     * 获取本服用户比较简单的排名信息，去掉了各种冗余的信息
     * 
     * @param unit
     * @return
     */
    public ViewUserSimple createLocalSimpleUserRank(RankUnit unit) {
        long userId = unit.getId();
        try {
            WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
            if (user == null)
                return null;
            ViewUserSimple message = new ViewUserSimple();
            message.id = user.getId();
            message.icon = user.getSystemIcon();
            message.customIcon = user.getCustomIcon();
            message.name = user.getName();
            if (user.hasAlliance()) {
                WorldAlliance alliance = WorldAllianceManager.getInstance().getAllianceRead(user.getAllianceId());
                if (alliance != null) {
                    message.allianceId = alliance.getId();
                    message.allianceShortName = alliance.getShortName();
                }
            } else {
                message.allianceId = 0L;
            }
            message.serverId = user.getFromServerId();
            message.iconBox = user.getIconBox();

            message.commonRankIndex = unit.getIndex();
            message.commnRankScore = Math.max(0, unit.getScore());
            return message;
        } catch (Exception e) {
            LoggerService.error("createLocalSimpleUserRank error!user=" + userId, e);
            return null;
        }
    }

    /**
     * 不建议使用，这个函数在生成ViewUserSimple的时候会有比较多的冗余信息，建议重写或者修改上面的createLocalSimpleUserRank
     * 
     * @param unit
     * @param containIndex
     * @return
     */
    @Deprecated
    public ViewUserSimple createUserRank(RankUnit unit, boolean containIndex) {
        try {
            ViewUserSimple vus = ViewService.instance.createUserInfoView(unit.getId());
            vus.commnRankScore = Math.max(0, unit.getScore());
            if (containIndex)
                vus.commonRankIndex = unit.getIndex();
            return vus;
        } catch (Exception exp) {
            exp.printStackTrace();
        }
        return null;
    }

    public ViewAlliance createAllianceRank(RankUnit unit, boolean containIndex, RankInfoType rankType) {
        try {
            WorldAlliance alliance = WorldAllianceManager.getInstance().getAllianceRead(unit.getId());
            ViewAlliance va = ViewService.instance.createAllianceSimpleView(alliance);
            if (rankType != RankInfoType.AllianceDailyBoss) {
                va.commnRankScore = Math.max(0, unit.getScore());
            } else {
                AllianceDailyBossProgress progress = new AllianceDailyBossProgress();
                progress.initByRankScore(unit.getScore());
                va.dailyBossIndex = progress.getCurrentIndex();
                va.dailyBossKillCount = progress.getCurrentKillCount();
                va.dailyBossHpPercent = progress.getHpPercent();
            }
            if (rankType == RankInfoType.AlliancePower) {
                va.commnRankScore = va.power;
            }
            if (containIndex)
                va.commonRankIndex = unit.getIndex();
            return va;
        } catch (Exception exp) {
            exp.printStackTrace();
        }
        return null;
    }

    public ViewAlliance createAllianceRank(RankUnit unit, boolean containIndex) {
        try {
            WorldAlliance alliance = WorldAllianceManager.getInstance().getAllianceRead(unit.getId());
            ViewAlliance va = ViewService.instance.createAllianceSimpleView(alliance);
            va.commnRankScore = Math.max(0, unit.getScore());
            if (containIndex)
                va.commonRankIndex = unit.getIndex();
            return va;
        } catch (Exception exp) {
            exp.printStackTrace();
        }
        return null;
    }
    
    public List<ViewUserSimple> creatStarUserRank(List<CrossStarUserRank> list) {
        List<ViewUserSimple> viewList = Lists.newArrayList();
        ViewUserSimple view;
        CrossStarUserRank userPower;
        for (int i = 0; i < list.size(); i++) {
            userPower = list.get(i);
            view = new ViewUserSimple();
            view.id = userPower.getUserId();
            view.name = userPower.getUserName();
            view.icon = userPower.getIcon();
            view.customIcon = userPower.getCustomIcon();
            view.iconBox = userPower.getIconBox();
            view.serverId = userPower.getServerId();
            view.power = (int) userPower.getScore();
            if (userPower.getAlliId() != AllianceInfo.NO_ALLIANCE) {
                view.allianceId = userPower.getAlliId();
                view.allianceShortName = userPower.getAlliShortName();
                view.allianceFullName = userPower.getAlliName();
            }
            view.commnRankScore = userPower.getScore();
            view.commonRankIndex = i;
            viewList.add(view);
        }
        return viewList;
    }

    public List<ViewAlliance> creatStarAlliRank(List<CrossStarAlliRank> list) {
        List<ViewAlliance> viewList = Lists.newArrayList();
        ViewAlliance view;
        CrossStarAlliRank alliPower;
        for (int i = 0; i < list.size(); i++) {
            alliPower = list.get(i);
            view = new ViewAlliance();
            view.id = alliPower.getAlliId();
            view.name = alliPower.getAlliName();
            view.shortName = alliPower.getAlliShortName();
            view.honorBuildingGid  = alliPower.getHonorBuildingGid();
            ViewUserSimple chiefInfo = new ViewUserSimple();
            chiefInfo.name = alliPower.getChiefName();
            view.chiefInfo = chiefInfo;
            view.power = alliPower.getScore();
            view.serverId = alliPower.getServerId();
            view.flag = alliPower.getFlag();
            view.commnRankScore = alliPower.getScore();
            view.commonRankIndex = i;
            view.flagIconBox = alliPower.getFlagIconBox();
            viewList.add(view);
        }
        return viewList;
    }
    
    public ViewUserSimple createMailUserInfoView(long senderId) {
        WorldUser worldUser = WorldUserManager.getInstance().getUserRead(senderId);
        ViewUserSimple sender = this.createSimplestUserInfoView(senderId);
        if (worldUser != null && worldUser.hasAlliance()) {
            WorldAlliance alliance = WorldAllianceManager.getInstance().getAllianceRead(sender.allianceId);
            sender.allianceFullName = alliance.getName();
            sender.allianceFlag = alliance.getAllianceCustomFlagStr();
        }
        return sender;
    }

    public ViewTaxLog createViewTaxLog(AllianceTaxLog log) {
        if (!WorldUserManager.getInstance().isLocalUser(log.getTaxUserId()))
            return null;
        ViewUserSimple vus = ViewService.instance.createSimplestUserInfoView(log.getTaxUserId());
        if (vus == null)
            return null;
        ViewTaxLog viewTax = new ViewTaxLog();
        viewTax.id = log.getId();
        viewTax.user = vus;
        viewTax.gid = log.getGid();
        viewTax.count = log.getCount();
        viewTax.time = log.getTime();
        return viewTax;
    }

    public List<ViewSkill> createViewSkills(long userId) {
        List<ViewSkill> ret = Lists.newArrayList();
        List<UserSkill> skillList = SkillService.instance.findByUserId(userId);
        for (UserSkill skill : skillList) {
            ret.add(createViewSkill(skill));
        }
        return ret;
    }

    public ViewSkill createViewSkill(UserSkill userSkill) {
        ViewSkill viewSkill = new ViewSkill();
        viewSkill.id = userSkill.getId();
        viewSkill.gid = userSkill.getGid();
        if (SkillService.instance.isLearnSkill(userSkill.getUserId(), userSkill.getGid())) {
            viewSkill.status = userSkill.getState().id();
            viewSkill.startTime = userSkill.getStartTime();
            viewSkill.finishTime = userSkill.getFinishTime();
        } else {
            viewSkill.status = SkillStatus.unlearned.id();
            viewSkill.startTime = 0;
            viewSkill.finishTime = 0;
        }
        return viewSkill;
    }

    public List<ViewZombiePetSkill> createViewZombiePetSkills(long userId) {
        List<ZombiePet> pets = ZombiePetService.instance.getZombiePets(userId);
        List<ViewZombiePetSkill> views = Lists.newArrayList();
        for (ZombiePet pet : pets) {
            views.addAll(createViewZombiePetSkills(pet));
        }
        return views;
    }

    public List<ViewZombiePetSkill> createViewZombiePetSkills(ZombiePet pet) {
        List<ViewZombiePetSkill> views = Lists.newArrayList();
        ZombiePetHealthLevelConf healthLevelConf = ZombiePetService.instance.getZombiePetHealthLevelConf(pet.getGid(), pet.getHealthLevel());
        if (healthLevelConf != null) {
            for (Entry<Integer, Integer> entry : healthLevelConf.getAllOpenSkillMap().entrySet()) {
                int skillGid = entry.getKey();
                int level = entry.getValue();
                ViewZombiePetSkill view = createViewZombiePetSkill(pet.getUserId(), skillGid, level, pet.getGid());
                if (view != null) {
                    views.add(view);
                }
            }
        }
        // AOZ 1.3.885: 确保 Saya 合并技能 50462958 (造物主) 随 ViewZombiePetSkill 列表下发
        if (pet.getGid() == GlobalType.zombiePet2.id()) {
            int creatorGid = ZombiePetSkillType.Creator.id();
            boolean hasCreator = false;
            for (ViewZombiePetSkill existing : views) {
                if (existing.gid != null && existing.gid.intValue() == creatorGid) {
                    hasCreator = true;
                    break;
                }
            }
            if (!hasCreator) {
                int creatorLv = ZombiePetService.instance.getZombiePetSkillLevel(pet.getUserId(), pet.getGid(), creatorGid);
                ViewZombiePetSkill creatorView = createViewZombiePetSkill(pet.getUserId(), creatorGid, creatorLv, pet.getGid());
                if (creatorView != null) {
                    views.add(creatorView);
                }
            }
        }
        return views;
    }

    public ViewZombiePetSkill createViewZombiePetSkill(long userId, int skillGid, int level, int petGid) {
        ViewZombiePetSkill view = new ViewZombiePetSkill();
        view.gid = skillGid;
        view.level = level;
        view.petGid = petGid;
        if (ZombiePetSkillType.isPermanetSkill(skillGid)) {
            view.status = ZombiePetSkillStatus.permanent.id();
        } else {
            ZombiePetSkill skill = ZombiePetService.instance.getZombiePetSkill(userId, petGid, skillGid);
            if (skill == null) {
                return null;
            } else {
                view.status = skill.getState().id();
                if (skill.getState() != ZombiePetSkillStatus.available) {
                    view.finishTime = (int) (skill.getFinishTime() / 1000);
                }
            }
        }
        return view;
    }

    public ViewUserTag createViewUserTag(UserTag userTag) {
        ViewUserTag tag = new ViewUserTag();
        tag.id = userTag.getId();
        tag.x = MapNode.idToX(userTag.getNodeId());
        tag.y = MapNode.idToY(userTag.getNodeId());
        tag.name = userTag.getName();
        tag.desc = userTag.getDescription();
        tag.tag = userTag.getTag();
        return tag;
    }

    public ViewKingdomUser createViewKingdomUser(KingdomMember mem) {
        ViewKingdomUser newKingdomUser = new ViewKingdomUser();
        if (mem.getUserId() != KingdomMember.DefaultUser) {
            newKingdomUser.user = ViewService.instance.createSimpleUserInfoView(mem.getUserId());
        }
        newKingdomUser.kingdomMemberGid = mem.getGid();
        newKingdomUser.kingdomMemberLeftTime = Math.max(mem.getAppointmentTime() + GlobalConf.instance.getChangeKingdomMemberCD() - Time.nowInt(), 0);

        newKingdomUser.kingdomQueen = KingdomService.instance.getKigndomQueen();

        List<ViewUserSimple> list = Lists.newArrayList();
        for (long userId : mem.getWaitList()) {
            ViewUserSimple view = ViewService.instance.createUserInfoView(userId);
            if (view != null) {
                list.add(view);
            }
        }
        newKingdomUser.waitList.addAll(list);
        return newKingdomUser;
    }

    public void sendGetReviewPopTypeResponse(UserReviewPop pop) {
        ViewReviewPop view = createViewReviewPop(pop);
        if (view != null) {
            RPCGetReviewPopType.Response response = new RPCGetReviewPopType.Response();
            response.reviewPop = view;
            fillResponseMessage(response);

            WorldMessageManager.instance.send(pop.getUserId(), response);
        }
    }

    public ViewReviewPop createViewReviewPop(UserReviewPop pop) {
        if (pop.getValue1().isEmpty()) {
            return null;
        }
        ViewReviewPop view = new ViewReviewPop();
        view.gid = pop.getGid();
        view.desc = pop.getValue1();

        if (view.gid == ReviewPopAction.FirstKillMonster.id()) {
            view.rewards = RewardUtil.from(pop.getValue2());
            return view;
        } else if (view.gid == ReviewPopAction.CityLevelUp.id()) {
            view.rewards = UserTaskConfManager.instance.getMajorCityLevelUpReward(Integer.parseInt(pop.getValue1()));
            return view;
        } else if (view.gid == ReviewPopAction.AttackVictory.id()) {
            view.totalRes = GameUtility.convertStringToList(pop.getValue2(), Integer.class);
            view.selfRes = GameUtility.convertStringToList(pop.getValue3(), Integer.class);
            return view;
        } else if (view.gid == ReviewPopAction.DefenceVictory.id()) {
            Map<Long, PvpUser> attackerMap = JSON.parseObject(pop.getValue2(), new TypeReference<Map<Long, PvpUser>>() {
            });
            view.attackers = Lists.newArrayList();
            for (PvpUser pvpUser : attackerMap.values()) {
                ViewMailBattleUser battleUser = PvpMail.pvpUserToViewMailSolider(pvpUser, true);
                if (battleUser != null)
                    view.attackers.add(battleUser);
            }

            Map<Long, PvpUser> defenderMap = JSON.parseObject(pop.getValue3(), new TypeReference<Map<Long, PvpUser>>() {
            });
            view.defenders = Lists.newArrayList();
            for (PvpUser pvpUser : defenderMap.values()) {
                ViewMailBattleUser battleUser = PvpMail.pvpUserToViewMailSolider(pvpUser, true);
                view.defenders.add(battleUser);
            }
            return view;
        }
        return null;
    }

    public ViewAllianceRelationRequest createAllianceRelationRequest(AllianceRelationRequest request) {
        ViewAllianceRelationRequest view = new ViewAllianceRelationRequest();
        view.id = request.getId();
        WorldAlliance allianceA = WorldAllianceManager.getInstance().getAllianceRead(request.getAllianceId());
        if (allianceA == null)
            return null;
        view.sender = this.createAllianceSimpleView(allianceA);

        WorldAlliance allianceB = WorldAllianceManager.getInstance().getAllianceRead(request.getTargetAllianceId());
        if (allianceB == null)
            return null;
        view.receiver = this.createAllianceSimpleView(allianceB);

        view.relation = request.getRelation().id();
        view.applyTime = request.getApplyTimeInt();

        return view;
    }

    public ViewUserSimple createKingInfoView() {
        KingdomInfo kingdomInfo = KingdomService.instance.findCurrentKingdomInfo();
        return kingdomInfo == null ? null : createSimplestUserInfoView(kingdomInfo.getKingId());
    }

    public ViewAllianceGroup createViewAllianceGroup(long allianceId, long allianceGroupId) {
        AllianceGroup group = AllianceGroupService.instance.findById(allianceId, allianceGroupId);
        if (group == null)
            return null;
        WorldAlliance worldAlliance = WorldAllianceManager.getInstance().getAllianceRead(group.getAllianceId());
        if (worldAlliance == null)
            return null;
        List<AllianceMember> members = AllianceService.instance.getAllianceMembers(group.getAllianceId());
        Map<Long, Integer> memberRankMap = Maps.newHashMap();
        for (AllianceMember member : members) {
            memberRankMap.put(member.getUserId(), member.getRank());
        }

        ViewAllianceGroup view = new ViewAllianceGroup();
        view.id = group.getId();
        view.name = group.getName();
        for (long mem : group.getMembers()) {
            if (memberRankMap.containsKey(mem)) {
                ViewUserSimple vus = ViewService.instance.createSimpleUserInfoView(mem);
                if (vus != null) {
                    WorldUser worldUser = WorldUserManager.getInstance().getUserRead(mem);
                    vus.allianceRank = memberRankMap.get(mem);
                    vus.lastOnlineTime = (int) (Time.nowLong() / 1000 - worldUser.getLastSyncTime());
                    view.participants.add(vus);
                }
            }
        }
        ViewUserSimple organiser = ViewService.instance.createSimpleUserInfoView(group.getCreateUser());
        if (organiser != null) {
            WorldUser worldUser = WorldUserManager.getInstance().getUserRead(group.getCreateUser());
            if (worldUser != null) {
                organiser.lastOnlineTime = (int) (Time.nowLong() / 1000 - worldUser.getLastSyncTime());

                organiser.allianceRank = memberRankMap.containsKey(group.getCreateUser()) ? memberRankMap.get(group.getCreateUser()) : ConstantConfig.alliance_member_rank1;
                view.organiser = organiser;
            }
        }
        view.createTime = (int) (group.getCreateTime() / 1000);
        return view;
    }

    public RPCLogin.Response createBanUserLoginResponse(String deviceId, String ip) {
        RPCLogin.Response response = null;
        GlobalBanUser globalBanUser = BanService.instance.getBanUserByDeviceOrIp(deviceId, ip);
        if (globalBanUser != null) {
            response = new RPCLogin.Response();
            response.success = false;
            response.error = RPCErrorType.ErrorBanUser.id();
            response.banTime = globalBanUser.getEndTime() == 0 ? Integer.MAX_VALUE - Time.nowInt() : globalBanUser.getEndTime() - Time.nowInt();
        }
        return response;
    }

    public ViewAlliBattleUpdataUserData createBattleUpdateUserData(AllianceRaidArmy userArmy) {
        ViewAlliBattleUpdataUserData userData = new ViewAlliBattleUpdataUserData();
        userData.army = GameUtility.convertMapToIntList(userArmy.getGarrisonSoldier());
        userData.wounded = GameUtility.convertMapToIntList(userArmy.getWoundedSoldier());
        userData.treatment = GameUtility.convertMapToIntList(userArmy.getTreatmentSoldier());
        userData.treatmentTime = userArmy.getTimeLeft();
        return userData;
    }

    public ViewAlliBattleTroop createAllianceRaidNpcViewTroop(AlliPveTroopInfo npcTroop) {
        ViewAlliBattleTroop view = new ViewAlliBattleTroop();
        view.id = npcTroop.getId();
        view.soldiers = npcTroop.getSoldierList();
        view.user = createViewPveRaidAlliBattleUser(npcTroop);
        view.buffs = npcTroop.getBuffs();
        return view;
    }

    private ViewAlliBattleUser createViewPveRaidAlliBattleUser(AlliPveTroopInfo npcTroop) {
        ViewAlliBattleUser user = new ViewAlliBattleUser();
        user.allianceId = UserInfo.NPC_USER;
        AlliPveNpcTroopExtra extra = AlliPveTroopService.instance.getAlliPveExtra(npcTroop.getId());
        user.customIcon = new Long(extra.getConfId());
        user.icon = new Long(extra.getConfId());
        user.userId = UserInfo.NPC_USER;
        user.nick = extra.getConfId() + "";
        return user;
    }

    public MessageBase createUpdateUserBattleFieldData(ViewAlliBattleUpdataUserData pveUpdateUserdata) {
        RPCUpdateAlliBattleUserData.Response response = new RPCUpdateAlliBattleUserData.Response();
        response.success = true;
        response.userData = pveUpdateUserdata;
        return response;
    }

    public ViewUserSimple createUserRank(RankUnit unit, boolean containIndex, RankInfoType type) {
        try {
            ViewUserSimple vus = ViewService.instance.createUserInfoView(unit.getId());
            if (type == RankInfoType.UserMilitary) {
                UserInfo user = AccountService.instance.getUserInfo(unit.getId());
                vus.militaryLevel = user.getMilitaryLevel();
                vus.militaryXp = user.getMilitaryXp();
                vus.commnRankScore = Math.max(0, unit.getScore());
                if (containIndex)
                    vus.commonRankIndex = unit.getIndex();
            } else {
                vus.commnRankScore = Math.max(0, unit.getScore());
                if (containIndex)
                    vus.commonRankIndex = unit.getIndex();
            }
            return vus;
        } catch (Exception exp) {
            exp.printStackTrace();
        }
        return null;
    }

    public int calcMilitartXp(int level, int xp) {
        int totalXp = xp;
        Map<Integer, CrossMilitaryRankConf> map = ConfigManager.getInstance().getCrossMilitaryRankConfMap();
        for (int lv = 0; lv < level; lv++) {
            if (map.containsKey(lv)) {
                totalXp += map.get(lv).getExp();
            }
        }
        return totalXp;
    }

    public ViewPet createPetView(Pet pet) {
        ViewPet vpet = new ViewPet();
        vpet.gid = pet.getGid();
        vpet.advanceLevel = pet.getAdvanceLevel();
        if (pet.getStatus() == PetStatus.incubate) {
            int timeLeft = Time.nowInt() - pet.getFinishTime();
            vpet.timeLeft = timeLeft > 0 ? timeLeft : 0;
        }
        vpet.name = pet.getName();
        vpet.xp = pet.getXp();
        vpet.stamina = pet.getStamina();
        vpet.status = pet.getStatus().id();
        vpet.idle = pet.isIdle();
        return vpet;
    }

    public ViewPetSkill createPetSkillView(PetSkill petSkill) {
        ViewPetSkill vpetSkill = new ViewPetSkill();
        vpetSkill.id = petSkill.getId();
        vpetSkill.gid = petSkill.getGid();
        vpetSkill.active = petSkill.isUsed();
        vpetSkill.level = petSkill.getLevel();
        vpetSkill.xp = petSkill.getXp();
        vpetSkill.type = petSkill.getType().id();
        vpetSkill.slot = petSkill.getSlot();
        return vpetSkill;
    }
    
    
    public ViewTitan createTitanView(Titan titan) {
        ViewTitan vtitan = new ViewTitan();
        vtitan.gid = titan.getGid();
        vtitan.advanceLevel = titan.getAdvanceLevel();
        vtitan.advanceStage = titan.getAdvanceStage();
        vtitan.name = titan.getName();
        vtitan.xp = titan.getXp();
        vtitan.stamina = titan.getStamina();
        if (TitanConfManager.getInstance().isCostActiveTitan(titan.getType())) {
            vtitan.status = titan.getStatus().id();
        } else {
            if (titan.getStatus() == TitanStatus.inactive) {
                if (titan.getFinishTime() == 0) {
                    vtitan.timeLeft = -1;
                    vtitan.status = TitanStatus.waitCountdown.id();
                } else {
                    vtitan.status = Time.nowInt() >= titan.getFinishTime() ? TitanStatus.inactive.id() : TitanStatus.activeCountdown.id();
                    vtitan.timeLeft = Math.max(0, titan.getFinishTime() - Time.nowInt());
                }
            } else {
                vtitan.status = titan.getStatus().id();
            }
        }
        if (titan.getStatus() == TitanStatus.inactive && titan.getFinishTime() > Time.nowInt()) {
            UserInfo user = AccountService.instance.getUserInfo(titan.getUserId());
            vtitan.titanActivePayment = PaymentService.instance.createTitanActivePaymentView(user);
        }
        vtitan.idle = titan.isIdle();
        vtitan.type = titan.getType();
        vtitan.goldBuyStaminaCount = titan.getGoldBuyStaminaCount();
        vtitan.power = TitanService.instance.getTitanPower(titan);
        vtitan.wearSkin = titan.getWearSkin();
        List<TitanSkill> activeSkills = TitanService.instance.getActiveTitanSkills(titan.getUserId(), titan.getType());
        List<TitanSkill> passveSkills = TitanService.instance.getPassiveTitanSkills(titan.getUserId(), titan.getType());
        for(TitanSkill skill :activeSkills) {
        	vtitan.activeSkills.add(skill.toView());
        }
        for(TitanSkill skill : passveSkills) {
        	vtitan.passiveSkills.add((skill.toView()));
        }
        List<TitanSkin> titanSkins = TitanService.instance.getTitanSkinsByType(titan.getUserId(),titan.getType());
        for(TitanSkin titanSkin : titanSkins) {
        	vtitan.titanSkins.add(titanSkin.toView());
        }
        
        List<TitanEquip> titanEquips = TitanService.instance.getEquipsByType(titan.getUserId(),titan.getType());
        for(TitanEquip titanEquip : titanEquips) {
        	vtitan.titanEquips.add(titanEquip.toView());
        }
        
        List<TitanEquipPart> titanEquipParts = TitanService.instance.getEquipPartsByTitanType(titan.getUserId(), titan.getType());
        for(TitanEquipPart part : titanEquipParts) {
        	vtitan.equipParts.add(part.toView());
        }
        
        List<TitanEquipSkill> titanEquipSkill = TitanService.instance.getEquipSkillsByTitanType(titan.getUserId(), titan.getType());
        for(TitanEquipSkill skill : titanEquipSkill) {
        	vtitan.equipSkills.add(skill.toView());
        }
        return vtitan;
    }
    
    public ViewTitan createTitanView4CrossWar(Titan titan) {
        ViewTitan vtitan = new ViewTitan();
        vtitan.gid = titan.getGid();
        vtitan.advanceLevel = titan.getAdvanceLevel();
        vtitan.advanceStage = titan.getAdvanceStage();
        vtitan.name = titan.getName();
        vtitan.xp = titan.getXp();
        vtitan.stamina = titan.getStamina();
        if (TitanConfManager.getInstance().isCostActiveTitan(titan.getType())) {
            vtitan.status = titan.getStatus().id();
        } else {
            if (titan.getStatus() == TitanStatus.inactive) {
                if (titan.getFinishTime() == 0) {
                    vtitan.timeLeft = -1;
                    vtitan.status = TitanStatus.waitCountdown.id();
                } else {
                    vtitan.status = Time.nowInt() >= titan.getFinishTime() ? TitanStatus.inactive.id() : TitanStatus.activeCountdown.id();
                    vtitan.timeLeft = Math.max(0, titan.getFinishTime() - Time.nowInt());
                }
            } else {
                vtitan.status = titan.getStatus().id();
            }
        }
        vtitan.idle = titan.isIdle();
        vtitan.type = titan.getType();
        vtitan.goldBuyStaminaCount = titan.getGoldBuyStaminaCount();
        vtitan.power = TitanService.instance.getTitanPower(titan);
        vtitan.wearSkin = titan.getWearSkin();
        List<TitanSkill> activeSkills = TitanService.instance.getActiveTitanSkills(titan.getUserId(), titan.getType());
        List<TitanSkill> passveSkills = TitanService.instance.getPassiveTitanSkills(titan.getUserId(), titan.getType());
        for(TitanSkill skill :activeSkills) {
        	vtitan.activeSkills.add(skill.toView());
        }
        for(TitanSkill skill : passveSkills) {
        	vtitan.passiveSkills.add((skill.toView()));
        }
        List<TitanSkin> titanSkins = TitanService.instance.getTitanSkinsByType(titan.getUserId(),titan.getType());
        for(TitanSkin titanSkin : titanSkins) {
        	vtitan.titanSkins.add(titanSkin.toView());
        }
        List<TitanEquipSkill> equipSkills = TitanService.instance.getEquipSkillsByTitanType(titan.getUserId(),titan.getType());
        for(TitanEquipSkill equipSkill : equipSkills) {
        	vtitan.equipSkills.add(equipSkill.toView());
        }
        return vtitan;
    }

    public ViewTitanSkill createTitanSkillView(TitanSkill titanSkill) {
        ViewTitanSkill vtitanSkill = new ViewTitanSkill();
        vtitanSkill.id = titanSkill.getId();
        vtitanSkill.gid = titanSkill.getGid();
        vtitanSkill.level = titanSkill.getLevel();
        vtitanSkill.xp = titanSkill.getXp();
        vtitanSkill.type = titanSkill.getType().id();
        vtitanSkill.titanType = titanSkill.getTitanType();
        vtitanSkill.active = titanSkill.getStatus() == 1;
        vtitanSkill.star = TitanService.instance != null
                ? TitanService.instance.getTitanSkillStar(titanSkill.getUserId(), titanSkill.getGid())
                : 0;
        return vtitanSkill;
    }

    public ViewTitanSkin createTitanSkinView(TitanSkin titanSkin) {
        ViewTitanSkin viewTitanSkin = new ViewTitanSkin();
        viewTitanSkin.id = titanSkin.getId();
        viewTitanSkin.gid = titanSkin.getGid();
        viewTitanSkin.level = titanSkin.getLevel();
        viewTitanSkin.titanType = titanSkin.getTitanType();
        return viewTitanSkin;
    }

    public ViewHero createHeroView(HeroInfo hero) {
        ViewHero view = new ViewHero();
        view.gid = hero.getGid();
        view.level = hero.getLevel();
        view.star = hero.getStar();
        view.xp = hero.getXp();
        view.starStage = hero.getStarStage();
        view.basicSkill = hero.getBasicSkillGid();
        view.skillList = hero.getSkillList();
        if(hero.getActiveSkillId() > 0){
            HeroActiveSkill activeSkill = HeroService.instance.getHeroActiveSkill(hero.getUserId(), hero.getActiveSkillId());
            view.activeSkill = activeSkill.toView();
        }
        view.skinGid = hero.getSkinGid();
        view.equipments = com.camelgames.doomsdayserver.gameplay13885.HeroEquipmentService.instance.buildViewHeroEquipments(hero.getUserId(), hero);
        return view;
    }

    private List<ViewHero> createAllHeroView(long id) {
        List<HeroInfo> heros = HeroService.instance.getUserHeros(id);
        List<ViewHero> viewHeros = new ArrayList<ViewHero>();
        for (HeroInfo h : heros) {
            viewHeros.add(createHeroView(h));
        }
        return viewHeros;
    }

    public ViewHeroSkin createHeroSkin(HeroSkinInfo heroSkinInfo) {
        HeroSkinConf heroSkinConf = ConfigManager.getInstance().getHeroSkinConfs().get(heroSkinInfo.getHeroSkinGid());
        ViewHeroSkin viewHeroSkin = new ViewHeroSkin();
        viewHeroSkin.gid = heroSkinInfo.getHeroSkinGid();
        viewHeroSkin.heroGid = heroSkinConf.getHeroGid();
        viewHeroSkin.rank = heroSkinInfo.getRank();
        return viewHeroSkin;
    }

    private List<ViewHeroSkin> createAllHeroSkinView(long userId) {
        List<HeroSkinInfo> heroSkinInfos = HeroService.instance.getUserHeroSkins(userId);
        List<ViewHeroSkin> viewHeroSkins = Lists.newArrayList();
        for (HeroSkinInfo heroSkinInfo : heroSkinInfos) {
            viewHeroSkins.add(createHeroSkin(heroSkinInfo));
        }
        return viewHeroSkins;
    }
    
    public ViewHeroSkill createHeroSkillView(HeroSkillInfo heroSkill) {
        ViewHeroSkill view = new ViewHeroSkill();
        view.gid = heroSkill.getGid();
        view.count = heroSkill.getCount();
        return view;
    }
    
    public ViewHeroActiveSkill createHeroActiveSkillView(HeroActiveSkill heroActiveSkill){
        ViewHeroActiveSkill view = new ViewHeroActiveSkill();
        view.id = heroActiveSkill.getId();
        view.gid = heroActiveSkill.getGid();
        view.status = heroActiveSkill.getState().id();
        view.startTime = heroActiveSkill.getStartTime();
        view.finishTime = heroActiveSkill.getFinishTime();
        view.canUseTime = heroActiveSkill.getCanUseTime();
        
        return view;
    }
    
    public List<ViewHeroSkill> createAllHeroSkillView(long id){
        List<HeroSkillInfo> heroSkills = HeroService.instance.getUserHeroSkills(id);
        List<ViewHeroSkill> viewHeroSkills = new ArrayList<ViewHeroSkill>();
        for(HeroSkillInfo heroSkillInfo : heroSkills){
            viewHeroSkills.add(createHeroSkillView(heroSkillInfo));
        }
        return viewHeroSkills;
    }

    public ViewHeroOfficer createHeroOfficerView(HeroOfficer officer) {
        ViewHeroOfficer view = new ViewHeroOfficer();
        view.governor = Ints.asList(officer.getOfficer(HeroType.governor));
        view.strategy = Ints.asList(officer.getOfficer(HeroType.strategy));
        view.fight = Ints.asList(officer.getOfficer(HeroType.fight));
        view.training = Ints.asList(officer.getOfficer(HeroType.training));
        return view;
    }

    private ViewHeroOfficer createHeroOfficerView(long id) {
        HeroOfficer officer = HeroService.instance.getHeroOfficer(id);
        return createHeroOfficerView(officer);
    }
    
    public List<ViewHeroSuperAttribute> createAllHeroSuperAttribute(long userId) {
        return HeroService.instance.getUserAllHeroSuperAttribute(userId);
    }
    
    public List<ViewZombiePet> createAllZombiePetsView(long userId){
        List<ViewZombiePet> list = Lists.newArrayList();
        List<ZombiePet> pets = ZombiePetService.instance.getZombiePets(userId);
        if(pets != null && pets.size() > 0){
            for(ZombiePet pet : pets){
                list.add(createZombiePetView(pet));
            }
        }
        return list;
    }
    
    public ViewZombieHospital createZombieHospitalView(long userId){
        UserInfo user = AccountService.instance.getUserInfo(userId);
        ViewZombieHospital view = new ViewZombieHospital();
        ZombiePetHospital hospital = ZombiePetService.instance.getZombiePetHospital(userId);
        if(hospital != null){
            int maxFluid = Math.min(WarriorConfManager.getInstance().calcFluidCost(hospital.getWoundedMap()), GlobalConf.instance.getZombieHospitalFluidMax()+CityService.instance.getUserEffectValue(user, TechEffectType.ZombieHospitalFluid));
            view.fluidMax = maxFluid; 
            view.wounded = GameUtility.convertMapToIntList(hospital.getWoundedMap());
        }
        
        return view;
    }
    
    /**
     * 僵尸宝宝view
     * @param pet
     * @return
     */
    public ViewZombiePet createZombiePetView(ZombiePet pet) {
        ViewZombiePet view = new ViewZombiePet();
        view.gid = pet.getGid();
        view.healthLevel = pet.getHealthLevel();
        view.healthExp = pet.getHealthExp();
        view.intimacyLevel = pet.getIntimacyLevel();
        view.intimacyExp = pet.getIntimacyExp();
        view.name = pet.getName() != null ? pet.getName() : "";
        view.freeHealCount = pet.getFreeHealCount();
        view.goldHealCount = pet.getGoldHealCount();
        int freecd = pet.getTotalFreeHealCount() > GlobalConf.instance.getZombiePetHealFreecdCount() ? GlobalConf.instance.getZombiePetHealthFreeCd() : 0;
        view.lastFreeHealTime = pet.getLastFreeHealTime()+freecd;
        view.freeIntimacyCount = pet.getFreeIntimacyCount();
        view.lastFreeIntimacyTime = pet.getLastFreeIntimacyTime()+pet.getRandomCd();
        view.exploreStatus = pet.getExploreStatus();
        //AOZ-8841 将宝宝探索次数优化为不超过最高限制次数,日期为写死的配置具体的更新日,泰奇需要同步修改
        UserInfo user = AccountService.instance.getUserInfo(pet.getUserId());
        view.exploreCount = Math.min(pet.getExploreCount(), user!=null?GlobalConf.instance.getZombiePetSearchInitTimes() +CityService.instance.getUserEffectValue(user, TechEffectType.ZombiePetExploreCount):GlobalConf.instance.getZombiePetSearchInitTimes());
        //LoggerService.debug(" XXXXXX uid :{} view.exploreCount:{}, pet.getExploreCount() = {},GlobalConf.instance.getZombiePetSearchInitTimes() = {} ",view.exploreCount, GlobalConf.instance.getZombiePetSearchInitTimes());
        view.exploreEndTime = pet.getExploreEndTime();
        view.exploreFreeRefreshCount = pet.getExploreFreeRefreshCount();
        view.exploreGoldRefreshCount = pet.getExploreGoldRefreshCount();
        view.exploreRewardQuality = pet.getExploreRewardQuality();
        view.exploreRewardGid = pet.getExploreRewardGid();
        view.exploreRewards = pet.getExploreRewards();
        view.exploreStartTime = pet.getExploreStartTime();
        view.lastExploreRewardRefreshTime = pet.getLastExploreRewardRefreshTime()+ GlobalConf.instance.getZombiePetSearchRefreshTime();
        view.changeNameCount = pet.getChangeNameCount();
        view.touchExp = pet.getTouchIntimacyExp();
        view.canDateCount = pet.getCanDateCount();
        view.todayDateCount = pet.getTodayDateCount();
        view.collectGids = pet.getCollectGid();
        view.groupRewardStatus = getZombiePetGroupRewardStatus(pet);
        view.power = ZombiePetService.instance.calcZombiePetPower(pet);
        boolean activated = ZombiePetService.instance.isPetActivated(user, pet);
        view.status = activated ? 1 : 0;
        view.finishTime = activated ? 0 : ZombiePetService.instance.getPetActivationFinishTime(user, pet);

        return view;
    }
    
    private List<Integer> getZombiePetGroupRewardStatus(ZombiePet pet) {
    	List<Integer> rewardStatus = Lists.newArrayList();
    	ZombiePetConf petConf = ConfigManager.getInstance().getZombiePetConfMap().get(pet.getGid());
    	HashMap<Integer,List<ZombiePetCollectConf>> collectGroupConfs = petConf.getCollectGroupConfs();
    	for(Integer groupId : collectGroupConfs.keySet()) {
    		rewardStatus.add(groupId);
    		if(pet.canGroupReward(groupId)) {
    			rewardStatus.add(0);
    		}else if(pet.hasGotGroupReward(groupId)){
    			rewardStatus.add(1);
			}else {
				rewardStatus.add(-1);
			}
    	}
		return rewardStatus;
	}

	public ViewAllianceTreasureRank createAllianceTreasureRank(RankUnit unit) {
        ViewAllianceTreasureRank view = new ViewAllianceTreasureRank();
        WorldUser user = WorldUserManager.getInstance().getUserRead(unit.getId());
        view.userId = user.getId();
        view.name = user.getName();
        view.commnRankScore = unit.getScore();
        view.thumbs = unit.getScore2();
        return view;
    }
	
	public List<ViewTitan> createAllTitanView(long userId){
        List<ViewTitan> list = Lists.newArrayList();
        List<Titan> titans = TitanService.instance.getTitans(userId);
        if(titans != null && titans.size() > 0){
            for(Titan titan : titans){
                list.add(createTitanView(titan));
            }
        }
        return list;
    }
	
	public List<ViewTitan> createAllTitanView4CrossWar(long userId){
        List<ViewTitan> list = Lists.newArrayList();
        List<Titan> titans = TitanService.instance.getTitans(userId);
        if(titans != null && titans.size() > 0){
            for(Titan titan : titans){
                list.add(createTitanView4CrossWar(titan));
            }
        }
        return list;
    }
	
	public List<ViewArmament> createAllArmamentsView(long userId){
		List<ViewArmament> viewArmaments = Lists.newArrayList();
		List<Armament> armaments = ArmamentService.instance.getArmaments(userId);
		for(Armament armament : armaments) {
			ViewArmament viewArmament = createArmamentView(armament);
			viewArmaments.add(viewArmament);
		}
		
		return viewArmaments;
	}
	
	public ViewArmament createArmamentView(Armament armament) {
        ViewArmament vArmament = new ViewArmament();
        vArmament.gid = armament.getGid();
        vArmament.type = armament.getType();
        vArmament.count = armament.getCount();

        return vArmament;
    }
	
	public List<ViewArmamentSlot> createAllArmamentSlotsView(long userId){
		List<ViewArmamentSlot> viewArmamentSlots = Lists.newArrayList();
		List<ArmamentSlot> armamentSlots = ArmamentService.instance.getArmamentSlots(userId);
		for(ArmamentSlot armamentSlot : armamentSlots) {
			ViewArmamentSlot viewArmamentSlot = createArmamentSlotView(armamentSlot);
			viewArmamentSlots.add(viewArmamentSlot);
		}
		
		return viewArmamentSlots;
	}
	
	public ViewArmamentSlot createArmamentSlotView(ArmamentSlot armamentSlot) {
        ViewArmamentSlot vArmamentSlot = new ViewArmamentSlot();
        vArmamentSlot.gid = armamentSlot.getGid();
        vArmamentSlot.type = armamentSlot.getType();

        return vArmamentSlot;
    }
	
	
	public List<ViewArmamentSkill> createAllArmamentSkillsView(long userId){
		List<ViewArmamentSkill> viewArmamentSkills = Lists.newArrayList();
		List<ArmamentSkill> armamentSkills = ArmamentService.instance.getArmamentSkills(userId);
		for(ArmamentSkill armamentSkill : armamentSkills) {
			ViewArmamentSkill viewArmamentSkill = createArmamentSkillView(armamentSkill);
			viewArmamentSkills.add(viewArmamentSkill);
		}
		
		return viewArmamentSkills;
	}
	
	public ViewArmamentSkill createArmamentSkillView(ArmamentSkill armamentSkill) {
		ViewArmamentSkill vArmamentSkill = new ViewArmamentSkill();
		vArmamentSkill.gid = armamentSkill.getGid();
		vArmamentSkill.level = armamentSkill.getLevel();
		vArmamentSkill.type = armamentSkill.getType();
        return vArmamentSkill;
    }
	
	public List<ViewArmamentAchevement> createAllArmamentAchievementsView(long userId){
		List<ViewArmamentAchevement> view = Lists.newArrayList();
		List<ArmamentAchievement> armamentAchievements = ArmamentService.instance.getArmamentAchievements(userId);
		for(ArmamentAchievement armamentAchievement : armamentAchievements) {
			ViewArmamentAchevement v = createArmamentAchevementView(armamentAchievement);
			view.add(v);
		}
		return view;
	}
	
	public ViewArmamentAchevement createArmamentAchevementView(ArmamentAchievement armamentAchivement) {
        ViewArmamentAchevement view = new ViewArmamentAchevement();
        view.gid = armamentAchivement.getGid();
        view.conditionType = armamentAchivement.getConditionType();
        view.condition = armamentAchivement.getCondition();
        view.power = armamentAchivement.getPower();

        return view;
    }
	
	public ViewTitanEquip createTitanEquipView(TitanEquip titanEquip) {
        ViewTitanEquip viewTitanEquip = new ViewTitanEquip();
        viewTitanEquip.id = titanEquip.getId();
        viewTitanEquip.gid = titanEquip.getGid();
        viewTitanEquip.titanType = titanEquip.getTitanType();
        return viewTitanEquip;
    }
	
	public ViewTitanEquipPart createTitanEquipPartView(TitanEquipPart equipPart) {
		ViewTitanEquipPart viewTitanEquipPart = new ViewTitanEquipPart();
		viewTitanEquipPart.id = equipPart.getId();
		viewTitanEquipPart.gid = equipPart.getGid();
		viewTitanEquipPart.level = equipPart.getLevel();
		viewTitanEquipPart.titanType = equipPart.getTitanType();
		viewTitanEquipPart.equipGid = equipPart.getEquipGid();
        return viewTitanEquipPart;
    }
	
	public ViewTitanEquipSkill createTitanEquipSkillView(TitanEquipSkill equipSkill) {
        ViewTitanEquipSkill viewTitanEquipSkill = new ViewTitanEquipSkill();
        viewTitanEquipSkill.id = equipSkill.getId();
        viewTitanEquipSkill.gid = equipSkill.getGid();
        viewTitanEquipSkill.level = equipSkill.getLevel();
        viewTitanEquipSkill.titanType = equipSkill.getTitanType();
        viewTitanEquipSkill.equipGid = equipSkill.getEquipGid();
        return viewTitanEquipSkill;
    }

    public ViewCatchFishRank createViewCatchFishRank(long userId) {
        WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
        ViewCatchFishRank view = new ViewCatchFishRank();
        view.userId = userId;
        view.name = user.getName();
        view.icon = user.getSystemIcon();
        view.customIcon = user.getCustomIcon();
        view.iconBox = user.getIconBox();
        if (user.hasAlliance()) {
            WorldAlliance alliance = WorldAllianceManager.getInstance().getAllianceRead(user.getAllianceId());
            if (alliance != null) {
                view.allianceShortName = alliance.getShortName();
                view.allianceName = alliance.getName();
            }
        }
        return view;
    }

    public List<ViewFighter> createAllFighterView(long userId) {
        List<ViewFighter> view = Lists.newArrayList();
        List<Fighter> fighters = FighterService.instance.getFighters(userId);
        for (Fighter fighter : fighters) {
            view.add(createFighterView(fighter));
        }
        return view;
    }

    public List<ViewFighterSkin> createAllFighterSkinView(long userId) {
        List<ViewFighterSkin> views = Lists.newArrayList();
        List<FighterSkin> fighterSkins = FighterService.instance.getFighterSkins(userId);
        for (FighterSkin fighterSkin : fighterSkins) {
            views.add(createFighterSkinView(fighterSkin));
        }
        return views;
    }

    public ViewFighter createFighterView(Fighter fighter) {
        ViewFighter view = new ViewFighter();
        view.id = fighter.getId();
        view.name = fighter.getName();
        view.number = fighter.getNumber();
        view.gid = fighter.getGid();
        view.level = fighter.getLevel();
        view.status = fighter.getStatus().id();
        view.xp = fighter.getXp();
        view.advance = fighter.getAdvance();
        view.advanceNum = fighter.getAdvanceNum();
        view.idle = fighter.isIdle();
        view.power = FighterService.instance.getFighterPower(fighter)
                + com.camelgames.doomsdayserver.gameplay13885.WarplaneExtService.instance.getFighterExtPower(fighter.getUserId(), fighter.getId());
        view.skinGid = fighter.getWearSkinGid();
        view.skinLevel = com.camelgames.doomsdayserver.gameplay13885.WarplaneExtService.instance.getWearingSkinLevel(
                fighter.getUserId(), fighter.getId(), fighter.getWearSkinGid());
        return view;
    }

    public ViewFighterSkin createFighterSkinView(FighterSkin fighterSkin) {
        ViewFighterSkin view = new ViewFighterSkin();
        view.fighterId = fighterSkin.getFighterId();
        view.skinGid = fighterSkin.getSkinGid();
        view.skinLevel = fighterSkin.getLevel();
        return view;
    }

    public ViewFighterSkill createFighterSkillView(FighterSkill fighterSkill, boolean check) {
        ViewFighterSkill view = new ViewFighterSkill();
        view.gid = fighterSkill.getGid();
        view.level = fighterSkill.getLevel();
        if (check) {
            Fighter fighter = FighterService.instance.findHighestAdvanceFighter(fighterSkill.getUserId());
            if (fighter != null && FighterService.instance.checkFighterSkillStage(fighter, fighterSkill.getGid())) {
                view.valid = true;
            } else {
                view.valid = false;
            }
        } else {
            view.valid = true;
        }
        return view;
    }

    public List<ViewFighterSkill> createFighterSkillView(long userId) {
        List<ViewFighterSkill> view = Lists.newArrayList();
        List<FighterSkill> fighterSkills = FighterService.instance.getFighterSkills(userId);
        for (FighterSkill skill : fighterSkills) {
            view.add(createFighterSkillView(skill, true));
        }
        return view;
    }

}
