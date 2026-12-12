package com.camelgames.doomsdayserver.service;

import com.camelgames.Assertion;
import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.BurningBuild;
import com.camelgames.doomsdayserver.GameEnums.AllianceBossCloseType;
import com.camelgames.doomsdayserver.GameEnums.AllianceOfficer;
import com.camelgames.doomsdayserver.GameEnums.AllianceRelationType;
import com.camelgames.doomsdayserver.GameEnums.AllianceTaskType;
import com.camelgames.doomsdayserver.GameEnums.BuildActivityMailType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameEnums.GroupPurchasingMailType;
import com.camelgames.doomsdayserver.GameEnums.IconStatus;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameEnums.ManualAuditType;
import com.camelgames.doomsdayserver.GameEnums.MonopolyMailType;
import com.camelgames.doomsdayserver.GameEnums.NewLotteryRankType;
import com.camelgames.doomsdayserver.GameEnums.NpcConfType;
import com.camelgames.doomsdayserver.GameEnums.OperateBattleType;
import com.camelgames.doomsdayserver.GameEnums.PaymentType;
import com.camelgames.doomsdayserver.GameEnums.PopularityLogSource;
import com.camelgames.doomsdayserver.GameEnums.PopularityLogType;
import com.camelgames.doomsdayserver.GameEnums.SpyResult;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.NPC1Reward;
import com.camelgames.doomsdayserver.ServerEnums;
import com.camelgames.doomsdayserver.ServerEnums.MailTextType;
import com.camelgames.doomsdayserver.ServerEnums.ReportType;
import com.camelgames.doomsdayserver.bean.AllianceBossNpcInfo;
import com.camelgames.doomsdayserver.bean.AllianceBossState;
import com.camelgames.doomsdayserver.bean.AllianceBuildingInfo;
import com.camelgames.doomsdayserver.bean.AllianceGroup;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.AllianceMember;
import com.camelgames.doomsdayserver.bean.BattleReport;
import com.camelgames.doomsdayserver.bean.Building;
import com.camelgames.doomsdayserver.bean.BuildingProduction;
import com.camelgames.doomsdayserver.bean.DefenceTowerTech;
import com.camelgames.doomsdayserver.bean.PaymentRecord;
import com.camelgames.doomsdayserver.bean.ResourceNodeInfo;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.TroopInfo;
import com.camelgames.doomsdayserver.bean.UserAllianceBoss;
import com.camelgames.doomsdayserver.bean.UserAllianceDailyBoss;
import com.camelgames.doomsdayserver.bean.UserBattleStatistic.UserBattleStatType;
import com.camelgames.doomsdayserver.bean.UserIcon;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserInfoExt;
import com.camelgames.doomsdayserver.bean.UserPveInfo;
import com.camelgames.doomsdayserver.bean.WallInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.BattlePassActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.CommonActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.InCityWarActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.LuckyDrawActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.NewBattlePassActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.SlaughterCarnivalActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.UnrivaledMonthlyActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.actcollectionfoenewuser.ActCollectionActivityConf;
import com.camelgames.doomsdayserver.bean.activity.cycle.CycleGroupRankActivityConf;
import com.camelgames.doomsdayserver.bean.activity.cycle.SubActivityConf;
import com.camelgames.doomsdayserver.bean.activity.cycle.SubActivityRewardConf;
import com.camelgames.doomsdayserver.bean.kingdomwar.KingdomInfo;
import com.camelgames.doomsdayserver.bean.mail.AccumulatePaymentItemRewardMail;
import com.camelgames.doomsdayserver.bean.mail.ActivityMail;
import com.camelgames.doomsdayserver.bean.mail.ActivityMonsterKilledMail;
import com.camelgames.doomsdayserver.bean.mail.ActivityMonsterMail;
import com.camelgames.doomsdayserver.bean.mail.AllianceAIInviteMail;
import com.camelgames.doomsdayserver.bean.mail.AllianceAppointmentAndLiftOfficeMail;
import com.camelgames.doomsdayserver.bean.mail.AllianceBossFinishFinalWaveMail;
import com.camelgames.doomsdayserver.bean.mail.AllianceBossFlagPvpProtectMail;
import com.camelgames.doomsdayserver.bean.mail.AllianceBossIncreaseRateMail;
import com.camelgames.doomsdayserver.bean.mail.AllianceBossOpenMail;
import com.camelgames.doomsdayserver.bean.mail.AllianceBossPveMail;
import com.camelgames.doomsdayserver.bean.mail.AllianceBossRankMail;
import com.camelgames.doomsdayserver.bean.mail.AllianceBossUserRankMail;
import com.camelgames.doomsdayserver.bean.mail.AllianceBossUserScoreMail;
import com.camelgames.doomsdayserver.bean.mail.AllianceBountyActivityMail;
import com.camelgames.doomsdayserver.bean.mail.AllianceBuildingConstructMail;
import com.camelgames.doomsdayserver.bean.mail.AllianceBuildingDestroyMail;
import com.camelgames.doomsdayserver.bean.mail.AllianceChangeNameMail;
import com.camelgames.doomsdayserver.bean.mail.AllianceDailyBossUserRankMail;
import com.camelgames.doomsdayserver.bean.mail.AllianceDailyBossWinMail;
import com.camelgames.doomsdayserver.bean.mail.AllianceDepotMail;
import com.camelgames.doomsdayserver.bean.mail.AllianceHonourBuildingMail;
import com.camelgames.doomsdayserver.bean.mail.AllianceInviteMail;
import com.camelgames.doomsdayserver.bean.mail.AllianceKickoutMail;
import com.camelgames.doomsdayserver.bean.mail.AllianceLevelUpMail;
import com.camelgames.doomsdayserver.bean.mail.AlliancePackagePaymentMail;
import com.camelgames.doomsdayserver.bean.mail.AlliancePopularityMail;
import com.camelgames.doomsdayserver.bean.mail.AllianceRelationMail;
import com.camelgames.doomsdayserver.bean.mail.AllianceStageTaskFinishMail;
import com.camelgames.doomsdayserver.bean.mail.AllianceTerritoryMail;
import com.camelgames.doomsdayserver.bean.mail.AllianceTreasureActivityRewardMail;
import com.camelgames.doomsdayserver.bean.mail.ArtifactBossAllianceStageMail;
import com.camelgames.doomsdayserver.bean.mail.AuctionDealMail;
import com.camelgames.doomsdayserver.bean.mail.AuctionGoldReturnMail;
import com.camelgames.doomsdayserver.bean.mail.AuditFailedMail;
import com.camelgames.doomsdayserver.bean.mail.BadgeOpenMail;
import com.camelgames.doomsdayserver.bean.mail.BuildActivityMail;
import com.camelgames.doomsdayserver.bean.mail.BuildingQueueRecycleMail;
import com.camelgames.doomsdayserver.bean.mail.ChangeNameSystemMail;
import com.camelgames.doomsdayserver.bean.mail.CollectHeroActRewardMail;
import com.camelgames.doomsdayserver.bean.mail.CreateAllianceFlagMail;
import com.camelgames.doomsdayserver.bean.mail.CrossMineBattleMail;
import com.camelgames.doomsdayserver.bean.mail.CrossMineFarmMail;
import com.camelgames.doomsdayserver.bean.mail.CrossMineOccupyEmptyMail;
import com.camelgames.doomsdayserver.bean.mail.CrossWarStartMail;
import com.camelgames.doomsdayserver.bean.mail.EmergencyTrainingStageRewardMail;
import com.camelgames.doomsdayserver.bean.mail.EquipDiamondOpenMail;
import com.camelgames.doomsdayserver.bean.mail.ExpeditionWarPrepareMail;
import com.camelgames.doomsdayserver.bean.mail.FarmMail;
import com.camelgames.doomsdayserver.bean.mail.FarmMail.AllianceTax;
import com.camelgames.doomsdayserver.bean.mail.FifthAnniversaryGiveFlowerMail;
import com.camelgames.doomsdayserver.bean.mail.GroupChatAuditMail;
import com.camelgames.doomsdayserver.bean.mail.GroupChatMail;
import com.camelgames.doomsdayserver.bean.mail.GroupPurchasingMail;
import com.camelgames.doomsdayserver.bean.mail.HeroLotteryRewardMail;
import com.camelgames.doomsdayserver.bean.mail.HeroSuperAttriCrystalMail;
import com.camelgames.doomsdayserver.bean.mail.HighEnergeOreMineOpenMail;
import com.camelgames.doomsdayserver.bean.mail.HospitalFullMail;
import com.camelgames.doomsdayserver.bean.mail.InCityWarActivityLevelRewardMail;
import com.camelgames.doomsdayserver.bean.mail.InCitywarActivityDailyRewardMail;
import com.camelgames.doomsdayserver.bean.mail.InCitywarActivityFinalRankMail;
import com.camelgames.doomsdayserver.bean.mail.InCitywarActivityRefundMail;
import com.camelgames.doomsdayserver.bean.mail.InviteRewardMail;
import com.camelgames.doomsdayserver.bean.mail.InviteeLevelRewardMail;
import com.camelgames.doomsdayserver.bean.mail.JoinOrCreateAllianceMail;
import com.camelgames.doomsdayserver.bean.mail.KingdomCrownMail;
import com.camelgames.doomsdayserver.bean.mail.KingdomGiftMail;
import com.camelgames.doomsdayserver.bean.mail.KingdomMemberMail;
import com.camelgames.doomsdayserver.bean.mail.KingdomViceCityOpenMail;
import com.camelgames.doomsdayserver.bean.mail.KingdomWarRewardMail;
import com.camelgames.doomsdayserver.bean.mail.MailBasic;
import com.camelgames.doomsdayserver.bean.mail.MailCo;
import com.camelgames.doomsdayserver.bean.mail.MailText;
import com.camelgames.doomsdayserver.bean.mail.MainCityBPMail;
import com.camelgames.doomsdayserver.bean.mail.ModChatMail;
import com.camelgames.doomsdayserver.bean.mail.MonopolyMail;
import com.camelgames.doomsdayserver.bean.mail.MoveCityMail;
import com.camelgames.doomsdayserver.bean.mail.NewLotteryBoxRewardMail;
import com.camelgames.doomsdayserver.bean.mail.NewLotteryRankRewardMail;
import com.camelgames.doomsdayserver.bean.mail.Npc4SuccessMail;
import com.camelgames.doomsdayserver.bean.mail.Npc4SuccessMail.Npc4TroopData;
import com.camelgames.doomsdayserver.bean.mail.OpenPowerImproveMail;
import com.camelgames.doomsdayserver.bean.mail.PaymentDuplicateMail;
import com.camelgames.doomsdayserver.bean.mail.PaymentRecordMail;
import com.camelgames.doomsdayserver.bean.mail.ProsperLevelChangeMail;
import com.camelgames.doomsdayserver.bean.mail.PveMail;
import com.camelgames.doomsdayserver.bean.mail.PveWorldBossMail;
import com.camelgames.doomsdayserver.bean.mail.PvpMail;
import com.camelgames.doomsdayserver.bean.mail.PvpUser;
import com.camelgames.doomsdayserver.bean.mail.RallyFailedMail;
import com.camelgames.doomsdayserver.bean.mail.RandomTaskMail;
import com.camelgames.doomsdayserver.bean.mail.RankIconBoxMail;
import com.camelgames.doomsdayserver.bean.mail.RecallUndeadMail;
import com.camelgames.doomsdayserver.bean.mail.ReinforceUser;
import com.camelgames.doomsdayserver.bean.mail.ReplaceAllianceChiefMail;
import com.camelgames.doomsdayserver.bean.mail.ReportBadMail;
import com.camelgames.doomsdayserver.bean.mail.ReturnLeftRedPackageMail;
import com.camelgames.doomsdayserver.bean.mail.ShareLinkMail;
import com.camelgames.doomsdayserver.bean.mail.SingleChatMail;
import com.camelgames.doomsdayserver.bean.mail.SoldierToUndeadMail;
import com.camelgames.doomsdayserver.bean.mail.SpyActiveMail;
import com.camelgames.doomsdayserver.bean.mail.SpyEquip;
import com.camelgames.doomsdayserver.bean.mail.SpyFighter;
import com.camelgames.doomsdayserver.bean.mail.SpyHero;
import com.camelgames.doomsdayserver.bean.mail.SpyPassiveMail;
import com.camelgames.doomsdayserver.bean.mail.SpyTitan;
import com.camelgames.doomsdayserver.bean.mail.SurpriseBoxRewardMail;
import com.camelgames.doomsdayserver.bean.mail.SurpriseBoxRewardNewMail;
import com.camelgames.doomsdayserver.bean.mail.TransportMail;
import com.camelgames.doomsdayserver.bean.mail.UnrivaledMonthlyMail;
import com.camelgames.doomsdayserver.bean.mail.UpdateVersionActRewardMail;
import com.camelgames.doomsdayserver.bean.mail.UploadAllianceFlagMail;
import com.camelgames.doomsdayserver.bean.mail.UraniumWishCardRewardMail;
import com.camelgames.doomsdayserver.bean.mail.UserBindChannelMail;
import com.camelgames.doomsdayserver.bean.mail.UserIconMail;
import com.camelgames.doomsdayserver.bean.mail.UserPresidentPackageMail;
import com.camelgames.doomsdayserver.bean.mail.UserProtectMail;
import com.camelgames.doomsdayserver.bean.mail.UserReparationMail;
import com.camelgames.doomsdayserver.bean.mail.ViceCityGiftMail;
import com.camelgames.doomsdayserver.bean.mail.ViceCitySetChiefMail;
import com.camelgames.doomsdayserver.bean.mail.ViceCityWarRewardMail;
import com.camelgames.doomsdayserver.bean.mail.VisitFbMail;
import com.camelgames.doomsdayserver.bean.mail.VisitNpcMail;
import com.camelgames.doomsdayserver.bean.mail.WelcomeMail;
import com.camelgames.doomsdayserver.bean.mail.WorldBossRankMail;
import com.camelgames.doomsdayserver.bean.mail.WorldMissionFinishedMail;
import com.camelgames.doomsdayserver.bean.mail.WorldStageFinishMail;
import com.camelgames.doomsdayserver.bean.mail.WorldStageForceFinishMail;
import com.camelgames.doomsdayserver.bean.mail.WorshipAllianceFlagMail;
import com.camelgames.doomsdayserver.bean.mail.actcollectionfornewuser.ActCollectionAutoTakeMail;
import com.camelgames.doomsdayserver.bean.mail.dungeon.DungeonExplorerRankMail;
import com.camelgames.doomsdayserver.bean.mail.dungeon.DungeonExplorerUnUsedItemMail;
import com.camelgames.doomsdayserver.bean.vicecitywar.ViceCityChief;
import com.camelgames.doomsdayserver.configs.AllianceBossConfManager;
import com.camelgames.doomsdayserver.configs.AllianceBuildingConf;
import com.camelgames.doomsdayserver.configs.AllianceBuildingConfManager;
import com.camelgames.doomsdayserver.configs.AllianceStageTaskConf;
import com.camelgames.doomsdayserver.configs.CatchFishFoodPayConf;
import com.camelgames.doomsdayserver.configs.CityMemberConf;
import com.camelgames.doomsdayserver.configs.CollectHeroActivityConf;
import com.camelgames.doomsdayserver.configs.CollectHeroPayConf;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.ConstructPayConf;
import com.camelgames.doomsdayserver.configs.DecorateChrisTreeActivityConf;
import com.camelgames.doomsdayserver.configs.ExpeditionWarPreparePaymentConf;
import com.camelgames.doomsdayserver.configs.FadeCardConf;
import com.camelgames.doomsdayserver.configs.FifthAnniversaryGiveFlowerPayConf;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.GroupPurchasingAlliancePaymentConf;
import com.camelgames.doomsdayserver.configs.GroupPurchasingServerPaymentConf;
import com.camelgames.doomsdayserver.configs.HeroLotteryPayConf;
import com.camelgames.doomsdayserver.configs.InCityWarPayConf;
import com.camelgames.doomsdayserver.configs.ItemConf;
import com.camelgames.doomsdayserver.configs.ItemConf.ItemLevelConf;
import com.camelgames.doomsdayserver.configs.ItemConfManager;
import com.camelgames.doomsdayserver.configs.KingdomMemberConf;
import com.camelgames.doomsdayserver.configs.KingdomPackageConf;
import com.camelgames.doomsdayserver.configs.LuckyDrawPayConf;
import com.camelgames.doomsdayserver.configs.MapBuildingConf;
import com.camelgames.doomsdayserver.configs.MapBuildingConfManager;
import com.camelgames.doomsdayserver.configs.MonopolyPayConf;
import com.camelgames.doomsdayserver.configs.MonthCardConf;
import com.camelgames.doomsdayserver.configs.NpcConf;
import com.camelgames.doomsdayserver.configs.NpcConfManager;
import com.camelgames.doomsdayserver.configs.PaymentConfManager;
import com.camelgames.doomsdayserver.configs.RoyalWarPayConf;
import com.camelgames.doomsdayserver.configs.STWarHospitalPayConf;
import com.camelgames.doomsdayserver.configs.SignBattlePassPayConf;
import com.camelgames.doomsdayserver.configs.SurvivalWarPayConf;
import com.camelgames.doomsdayserver.configs.TechEffectType;
import com.camelgames.doomsdayserver.configs.TitanActivePaymentConf;
import com.camelgames.doomsdayserver.configs.TkHuntTreasurePaymentConf;
import com.camelgames.doomsdayserver.configs.TkWarPaymentConf;
import com.camelgames.doomsdayserver.configs.UnrivaledMonthlyPayConf;
import com.camelgames.doomsdayserver.configs.UnrivaledTalentPayConf;
import com.camelgames.doomsdayserver.configs.UraniumCardConf;
import com.camelgames.doomsdayserver.configs.UraniumWishCardActivityConf;
import com.camelgames.doomsdayserver.configs.UserProtectConf;
import com.camelgames.doomsdayserver.configs.ValleyWarPaymentConf;
import com.camelgames.doomsdayserver.configs.ViceCityPackageConf;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.configs.WebGiftPayConf;
import com.camelgames.doomsdayserver.configs.WeekCardConf;
import com.camelgames.doomsdayserver.configs.fifthanniversary.FifthAnniversaryGiveFlowerConf;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.schedule.ForceTranslateAllianceGroupMail;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.GuardianService.GuardianConvertResult;
import com.camelgames.doomsdayserver.service.activity.common.KillMonsterAddActivityManager;
import com.camelgames.doomsdayserver.service.alliance.AllianceBuildingService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.service.battle.BattleResult;
import com.camelgames.doomsdayserver.service.battle.BattleService;
import com.camelgames.doomsdayserver.service.battle.NpcService;
import com.camelgames.doomsdayserver.service.mod.ModService;
import com.camelgames.doomsdayserver.service.rank.RankUnit;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.world.AllianceMapNode;
import com.camelgames.doomsdayserver.world.CityNode;
import com.camelgames.doomsdayserver.world.HalloweenNode;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.NpcNode;
import com.camelgames.doomsdayserver.world.ResourceNode;
import com.camelgames.doomsdayserver.world.TreasureNode;
import com.camelgames.doomsdayserver.world.ViceCityNode;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.SortedSet;
import java.util.TreeSet;

public class Mails {

    private static void fillCommonData(MailBasic mail, long userId, MailType mailType) {
        mail.setReceiver(userId);
        mail.setUserId(userId);
        mail.setMailType(mailType);
    }

    /**
     * 采集资源邮件
     */
    public static void sendFarmResrouceMail(MapNode node, TroopInfo troopInfo, Map<Long, Integer> taxMap, List<Reward> extRewards) {
        UserStatisticService.instance.recordUserStat(troopInfo.getUserId(), UserBattleStatType.gatherRes);

        long userId = troopInfo.getUserId();

        // 设置FarmMail信息
        FarmMail mail = new FarmMail();
        fillCommonData(mail, userId, MailType.Farm);
        mail.setNodeGid(node.getGid());
        mail.setNodeId(node.getId());
        mail.setNodeLevel(node.getLevel());
        mail.setReward(RewardUtil.toList(extRewards));

        if (node.isResourceNode()) {
            int resGid = ((ResourceNode) node).getResourceType().getId();
            mail.setResGid(resGid);

            int farm = troopInfo.getResource(resGid);
            mail.setFarm(farm);

            for (Entry<Long, Integer> ent : taxMap.entrySet()) {
                long allianceId = ent.getKey();
                WorldAlliance worldAlliance = WorldAllianceManager.getInstance().getAllianceRead(allianceId);
                if (worldAlliance == null)
                    continue;

                AllianceTax temp = new AllianceTax();
                temp.setAllianceId(worldAlliance.getId());
                temp.setFullName(worldAlliance.getName());
                temp.setShortName(worldAlliance.getShortName());
                temp.setTax(ent.getValue());
                mail.getTax().add(temp);
            }
        } else if (node.isTreasureNode()) {
            int resGid = ((TreasureNode) node).getResourceType().getId();
            mail.setResGid(resGid);
            for (Reward reward : extRewards) {
                if (resGid == reward.getId()) {
                    mail.setFarm(reward.getCount());
                }
            }
        } else if (node.isHighEnergeOreNode()) {
            int resGid = GlobalType.highEnergeOre.id();
            mail.setResGid(resGid);
            mail.setFarm(troopInfo.getResource(resGid));
        }

        MailService.instance.createNewMail(mail);
    }

    /**
     * 飞城邮件
     */
    public static void sendCityMoveMail(UserInfo user, long moveFrom, long moveTo, Long defAlliance) {
        MoveCityMail mail = new MoveCityMail();
        fillCommonData(mail, user.getId(), MailType.CityMove);
        mail.setOldNode(moveFrom);
        mail.setNewNode(moveTo);
        if (defAlliance != null) {
            mail.setDefAlliance(defAlliance);
        }
        MailService.instance.createNewMail(mail);
    }

    // -------------------------------------战报
    /**
     * 访问NPC成功邮件
     */
    public static void sendVisitNpcSuccess(NpcNode npcNode, long userId, NPC1Reward npcReward) {
        PveMail mail = new PveMail();
        fillCommonData(mail, userId, MailType.Pve);
        mail.setReward(RewardUtil.toList(npcReward.getNormalReward()));
        mail.setLocGid(npcNode.getGid());
        mail.setServerId(ConstantConfig.server_id);
        mail.setLocX(npcNode.x());
        mail.setLocY(npcNode.y());
        mail.setLocLevel(npcNode.getLevel());
        mail.setWin(true);
        mail.setVisitSuccess(true);
        mail.setFirstKillRewards(npcReward.getFirstKillReward());
        mail.setExtRewards(npcReward.getExtraReward());

        MailService.instance.createNewMail(mail);
    }

    /**
     * 访问NPC失败邮件
     */
    public static void sendVisitNpcFail(NpcNode npcNode, long userId) {
        PveMail mail = new PveMail();
        fillCommonData(mail, userId, MailType.Pve);
        mail.setLocGid(npcNode.getGid());
        mail.setServerId(ConstantConfig.server_id);
        mail.setLocX(npcNode.x());
        mail.setLocY(npcNode.y());
        mail.setLocLevel(npcNode.getLevel());
        mail.setWin(false);
        mail.setVisitSuccess(false);

        MailService.instance.createNewMail(mail);
    }

    private static int sumWarriorMap(Map<Long, Map<Integer, Integer>> map, long key) {
        if (map.containsKey(key)) {
            return WarriorConfManager.getInstance().getWarriorPopulation(map.get(key));
        } else {
            return 0;
        }
    }

    /**
     * 攻打 npc1(营寨),npc2(监牢),npc4(龙穴) 成功邮件
     */
    public static void sendPveMail(MapNode mapNode, boolean isAttackerWin, List<TroopInfo> troops, Map<Long, NPC1Reward> npcRewardMap, Map<Long, Integer> powerLoseMap,
            Map<Long, Integer> totalPowerMap, BattleReport battleReport, Map<Long, Map<Integer, Integer>> survivedSoldierMap, Map<Long, Map<Integer, Integer>> woundedSoliderMap,
            Map<Long, Map<Integer, Integer>> deathSoliderMap, Map<Long, Map<Integer, Integer>> killSoliderMap, BattleResult battleResult,
            Map<Long, Integer> increasePetXp, int highEnergeOreLevel) {
        MapNode npcNode = (MapNode) mapNode;
        for (TroopInfo troop : troops) {
            long userId = troop.getUserId();
            if (userId == UserInfo.NO_USER || userId == UserInfo.NPC_USER)
                continue;

            int monsterLevel = PveMail.NO_MONSTER_LEVEL;
            PveMail mail = new PveMail();
            fillCommonData(mail, userId, MailType.Pve);

            if (npcRewardMap.containsKey(userId)) {
                NPC1Reward npcReward = npcRewardMap.get(userId);
                List<Reward> allReward = new ArrayList<Reward>();
                allReward.addAll(npcReward.getNormalReward());
                allReward.addAll(npcReward.getActivityReward());
                mail.setReward(RewardUtil.toList(allReward));
                mail.setExtRewards(npcReward.getExtraReward());
                mail.setFirstKillRewards(npcReward.getFirstKillReward());

                if (npcReward.isFirstKill()) {
                    UserInfo userInfo = AccountService.instance.getUserInfo(userId);
                    UserPveInfo pveInfo = NpcService.instance.getUserPveInfo(userInfo);
                    monsterLevel = pveInfo.getMonsterLevel();
                    TroopService.instance.addFirstKillPve(userId, mapNode.getId(), monsterLevel);
                }
            }

            if (isAttackerWin && !mapNode.isHighEnergeOreNode()) {
                NpcConf conf = NpcConfManager.getInstance().getNpcConfig(npcNode.getGid(), npcNode.getLevel());
                float killMonsActRate = KillMonsterAddActivityManager.instance.getAddRate();
                UserInfo userInfo = AccountService.instance.getUserInfo(userId);
                killMonsActRate += CityService.instance.getUserEffectValue(userInfo, TechEffectType.killMonsterXP) / ConstantConfig.base_percent_value;
                int xp = (int) (conf.getXp() * (1 + killMonsActRate));
                mail.setXp(xp);
            }

            mail.setWin(isAttackerWin);

            mail.setPlayBackId(battleReport == null ? BattleReport.NO_REPORT : battleReport.getId());

            mail.setDeathSolider(sumWarriorMap(deathSoliderMap, userId));
            mail.setWoundedSolider(sumWarriorMap(woundedSoliderMap, userId));
            mail.setKillSolider(sumWarriorMap(killSoliderMap, userId));
            mail.setSurvivalSolider(sumWarriorMap(survivedSoldierMap, userId));

            if (totalPowerMap.containsKey(userId))
                mail.setTotalPower(totalPowerMap.get(userId));

            if (powerLoseMap.containsKey(userId))
                mail.setLosePower(powerLoseMap.get(userId));

            mail.setLocGid(npcNode.getGid());
            mail.setServerId(ConstantConfig.server_id);
            mail.setLocX(npcNode.x());
            mail.setLocY(npcNode.y());

            mail.setLocLevel(npcNode.isHighEnergeOreNode() ? highEnergeOreLevel : npcNode.getLevel());

            int nodeLeftSolider = sumWarriorMap(woundedSoliderMap, UserInfo.NPC_USER) + sumWarriorMap(survivedSoldierMap, UserInfo.NPC_USER);
            mail.setNodeLeftSolider(nodeLeftSolider);// NPC剩余士兵

            mail.setNodeLoss(sumWarriorMap(deathSoliderMap, UserInfo.NPC_USER));// NPC损失士兵
            mail.setVisitSuccess(true);
            mail.setMonsterLevel(monsterLevel);
            mail.setAttackerTechData(BattleService.instance.getBattleTechsFromBattleResult(battleResult, userId));
            if (increasePetXp.containsKey(userId)) {
                mail.setPetXp(increasePetXp.get(userId));
            }
            MailService.instance.createNewMail(mail);
        }
    }

    /**
     * PVP邮件
     */
    /**
     * @param userId
     * @param mapNode
     * @param burningBuild
     * @param isQuickFight
     * @param isAtkWin
     * @param battleReport
     * @param attackerMap
     * @param defenderMap
     * @param totalRobRes
     * @param sos
     * @param increasePetXpMap
     * @param refugeeLoss
     * @param refugeeLossLimit
     * @param refugeeCapacity
     * @param slaughterCarnivalId
     */
    public static void sendPvpMail(long userId, MapNode mapNode, BurningBuild burningBuild, boolean isQuickFight, boolean isAtkWin, BattleReport battleReport, Map<Long, PvpUser> attackerMap,
            Map<Long, PvpUser> defenderMap, Map<Integer, Integer> totalRobRes, boolean sos, Map<Long, Integer> increasePetXpMap, int refugeeLoss,
            boolean refugeeLossLimit, int refugeeCapacity, int refugeeRemain, boolean massacre, Boolean heroWoundToDeath,
            Map<Integer, Integer> massacreToDeathMap,
            Map<Long, Map<Integer, Integer>> heroDeadToWoundMap,
            Map<Integer, Integer> heroWoundToDeathMap,
            Map<Long, Map<Integer, Integer>> heroWoundToSurvivedMap,
            Map<Long, Map<Integer, Integer>> zombieHospitalMap,
            long localCarnivalId, long crossCarnivalId) {
        PvpMail mail = new PvpMail();
        fillCommonData(mail, userId, MailType.Pvp);
        mail.setPlayBackId(battleReport == null ? BattleReport.NO_REPORT : battleReport.getId());

        // 设置战斗位置信息
        mail.setServerId(ConstantConfig.server_id);
        mail.setLocX(mapNode.x());
        mail.setLocY(mapNode.y());
        mail.setLocAllianceId(AllianceInfo.NO_ALLIANCE);
        mail.setSlaughterCarnivalId(localCarnivalId > 0 ? localCarnivalId : crossCarnivalId);
        if (mapNode.isAllianceNode()) {
            AllianceMapNode tempNode = (AllianceMapNode) mapNode;
            WorldAlliance worldAlliance = WorldAllianceManager.getInstance().getAllianceRead(tempNode.getAllianceId());
            mail.setLocGid(tempNode.getGid());
            mail.setLocLevel(tempNode.getLevel());
            mail.setLocUser(tempNode.getFirstDefenceUser());
            mail.setLocAllianceId(tempNode.getAllianceId());
            mail.setLocAllianceFlag(worldAlliance.getAllianceCustomFlagStr());
            mail.setLocAllianceShortName(worldAlliance.getShortName());
            mail.setLocAllianceFullName(worldAlliance.getName());

        } else if (mapNode.isCity()) {
            CityNode tempNode = (CityNode) mapNode;
            mail.setLocUser(tempNode.getUserId());
            mail.setLocGid(GlobalType.mapCity.getId());
            mail.setLocLevel(tempNode.getLevel());
            mail.setLocRefugeeLoss(refugeeLoss);
            mail.setLocRefugeeLossLimit(refugeeLossLimit);
            mail.setLocRefugeeCapacity(refugeeCapacity);
            mail.setLocRefugeeRemain(refugeeRemain);
        } else if (mapNode.isResourceNode()) {
            ResourceNode tempNode = (ResourceNode) mapNode;
            mail.setLocGid(tempNode.getGid());
            mail.setLocLevel(tempNode.getLevel());
            mail.setLocUser(tempNode.getFirstDefenceUser());
        } else if (mapNode.isKingdomNode()) {
            mail.setLocUser(mapNode.getFirstDefenceUser());
            mail.setLocGid(GlobalType.mapKingdom.id());
        } else if (mapNode.isKingdomTower()) {
            mail.setLocUser(mapNode.getFirstDefenceUser());
            mail.setLocGid(GlobalType.mapKingdomTower.id());
        } else if (mapNode.isTreasureNode()) {
            mail.setLocUser(mapNode.getFirstDefenceUser());
            mail.setLocGid(GlobalType.mapTreasureMine.id());
        } else if(mapNode.isViceCityNode()){
            mail.setLocUser(mapNode.getFirstDefenceUser());
            mail.setLocGid(mapNode.getGid());
        }
        else
            throw RPCExceptions.unknow();

        if (burningBuild != null) {
            mail.setCurHp(burningBuild.getCurHp());
            mail.setMaxHp(burningBuild.getMaxHp());
            mail.setBurnTime(burningBuild.getBurnTime());
        }

        mail.initLocPvpUser();

        // 设置进攻方是否胜利
        mail.setWin(isAtkWin);
        // 设置总掠夺资源
        mail.setTotalRes(GameUtility.convertMapToIntList(totalRobRes));
        // 设置进攻方, 防守方 PvpUser信息
        mail.setAttackers(attackerMap);
        mail.setDefenders(defenderMap);
        mail.setQuickFight(isQuickFight);
        mail.setSos(sos);
        mail.setMassacre(massacre);
        mail.setHeroWoundToDeath(heroWoundToDeath);
        mail.addMassacreCountMap(massacreToDeathMap);
        if(heroDeadToWoundMap != null && heroDeadToWoundMap.size() > 0){
            mail.addHeroDeadToWoundMap(heroDeadToWoundMap);
        }
        if(heroWoundToDeathMap!= null && heroWoundToDeathMap.size() > 0){
            mail.addHeroWoundToDeathMap(heroWoundToDeathMap);;
        }
        if(heroWoundToSurvivedMap != null && heroWoundToSurvivedMap.size() > 0){
            mail.addHeroWoundToSurvivedMap(heroWoundToSurvivedMap);
        }
        
        if(zombieHospitalMap != null && zombieHospitalMap.size() > 0){
            mail.addZombieHospitalWounded(zombieHospitalMap);
        }

        PvpUser self = attackerMap.containsKey(userId) ? attackerMap.get(userId) : null;
        if (self == null) {
            self = defenderMap.get(userId);
        }
        if (self != null) {
            UserInfo user = AccountService.instance.getUserInfo(userId);
            if (user != null) {
                GuardianConvertResult result = GuardianService.instance.convertGuardianXp(user, self.getDeaths());
                mail.setGuardianType(result.getConvertType());
                mail.setGuardianXp(result.getConvertXp());
            }
        }
        if (increasePetXpMap.containsKey(userId)) {
            mail.setPetXp(increasePetXpMap.get(userId));
        }
        MailService.instance.createNewMail(mail);
        OperateLogService.instance.logBattle(userId, mail.isQuickFight() ? OperateBattleType.FastPvp : OperateBattleType.Pvp);
    }

    // -------------------------------------侦察邮件
    /**
     * 侦察失败的情况:
     * 
     * 1.目标节点正在发生战斗
     * 
     * 2.目标节点开启战争迷雾或和平守护
     */
    public static void sendSpyActiveMailFailed(TroopInfo troopInfo, MapNode toNode, SpyResult spyResult) {
        MapNode fromNode = MapNodeManager.getInstance().getMapNodeRead(troopInfo.getFromNodeId());

        long receiverId = fromNode.getUserId();
        // 侦查邮件基本信息
        SpyActiveMail mail = new SpyActiveMail();
        fillCommonData(mail, receiverId, MailType.SpyActive);

        // 发送邮件：目标正在战斗中无法侦查
        mail.setNodeId(toNode.getId());
        mail.setServerId(ConstantConfig.server_id);
        mail.setResult(spyResult);
        if (toNode.isEmpty()) {
            mail.setTargetId(0);
        } else if (toNode.isAllianceNode()) {
            AllianceMapNode allianceNode = (AllianceMapNode) toNode;
            mail.setTargetId(allianceNode.getAllianceId());
            mail.setNodeGid(allianceNode.getGid());
        } else if (toNode.isSuperResourceNode() || toNode.isResourceNode()) {
            mail.setNodeGid(((ResourceNode) toNode).getGid());
            mail.setTargetId(UserInfo.NO_USER);
            mail.setNodeLevel(toNode.getLevel());
        } else if (toNode.isCity()) {
            mail.setTargetId(toNode.getUserId());
            mail.setNodeLevel(toNode.getLevel());
            mail.setNodeGid(GlobalType.cityMajorCity.id());
        } else if (toNode.isTreasureNode()) {
            TreasureNode treasureNode = (TreasureNode) toNode;
            mail.setNodeGid(treasureNode.getGid());
            mail.setTargetId(UserInfo.NO_USER);
            mail.setNodeLevel(treasureNode.getLevel());
        }

        MailService.instance.createNewMail(mail);
    }

    /**
     * 侦查的三种情况: 1.侦查敌人 2.侦查敌方联盟建筑 3.侦查被非同盟玩家占领的采集点（采集点只能被玩家占领，不能被同盟占领）,不包括超级采集点
     */
	public static void sendSpyActiveMailSuccess(TroopInfo troopInfo, MapNode toNode) {
        Assertion.isFalse(toNode.isNpc(), "user %d can't spy npc node", troopInfo.getUserId());
        if (toNode.isAllianceNode()) {
            spyAllianceNode(troopInfo);
        } else if (toNode.isSuperResourceNode()) {
            spySuperResourceNode(troopInfo);
        } else if (toNode.isResourceNode()) {
            spyResourceNode(troopInfo);
        } else if (toNode.isCity()) {
            spyCity(troopInfo);
        } else if (toNode.isKingdomNode() || toNode.isKingdomTower()) {
            spyKingdomNode(troopInfo);
        } else if (toNode.isTreasureNode()) {
            spyTreasureNode(troopInfo);
        }else if(toNode.isViceCityNode()){
            spyViceCityNode(troopInfo);
        }
    }

    private static void spyAllianceNode(TroopInfo troopInfo) {
        MapNode fromNode = MapNodeManager.getInstance().getMapNodeRead(troopInfo.getFromNodeId());
        MapNode toNode = MapNodeManager.getInstance().getMapNodeRead(troopInfo.getToNodeId());
        UserInfo fromUser = AccountService.instance.getUserInfo(fromNode.getUserId());

        SpyActiveMail mail = new SpyActiveMail();
        fillCommonData(mail, fromUser.getId(), MailType.SpyActive);

        mail.setNodeId(toNode.getId());
        mail.setServerId(ConstantConfig.server_id);

        AllianceMapNode allianceNode = (AllianceMapNode) toNode;

        if(!allianceNode.isSuperCarnivalCity()) {
        	Assertion.isTrue(allianceNode.getAllianceId() != fromUser.getAllianceId(), "user %d can't spy alliance building id %d, the same alliance %d", fromUser.getId(), allianceNode.getId(),
                    allianceNode.getAllianceId());
        }
        if(allianceNode.isSuperCarnivalCity()) {
        	 mail.setTargetId(allianceNode.getAllianceId());
             mail.setNodeGid(allianceNode.getGid());
             AllianceBuildingConf allianceBuildingConf = AllianceBuildingConfManager.getInstance().getAllianceBuildingConf(GlobalType.mapAllianceCarnivalCity.id());
             if(allianceBuildingConf != null) {
            	 mail.setWallMax(allianceBuildingConf.getHp()); // 城防耐久度最高值
                 mail.setWallCur(allianceBuildingConf.getHp()); // 城防耐久度当前值 
             }
        }else {
        	AllianceBuildingInfo build = AllianceBuildingService.instance.getAllianceBuilding(allianceNode.getAllianceId(), allianceNode.getBuildingId());

            mail.setTargetId(build.getAllianceId());
            mail.setNodeGid(build.getGid());
            mail.setWallMax(build.maxHp()); // 城防耐久度最高值
            mail.setWallCur(build.getHp()); // 城防耐久度当前值
		}
        
        mail.setNodeLevel(allianceNode.getLevel());
        // 设置侦查科技等级
        mail.setResult(SpyResult.Success);
        mail.setLevel(CityService.instance.getTowerLevel(fromUser.getId()));

        // 设置驻防队伍
        Map<Long, ReinforceUser> reinforceUser = TroopService.instance.getReinforceUserViewList(toNode.getId());
        mail.setReinforceUser(reinforceUser);

        PvpUser targetInfo = getTargetInfo(toNode);
        if (targetInfo != null) {
            mail.setTargetInfo(targetInfo);
        }
        MailService.instance.createNewMail(mail);
    }

    private static void spySuperResourceNode(TroopInfo troopInfo) {
        MapNode fromNode = MapNodeManager.getInstance().getMapNodeRead(troopInfo.getFromNodeId());
        ResourceNode toNode = (ResourceNode) MapNodeManager.getInstance().getMapNodeRead(troopInfo.getToNodeId());

        UserInfo fromUser = AccountService.instance.getUserInfo(fromNode.getUserId());

        SpyActiveMail mail = new SpyActiveMail();
        fillCommonData(mail, fromUser.getId(), MailType.SpyActive);

        mail.setNodeId(toNode.getId());
        mail.setServerId(ConstantConfig.server_id);
        mail.setTargetId(toNode.getId());
        mail.setNodeGid(toNode.getGid());
        mail.setNodeLevel(toNode.getLevel());

        Map<Integer, Long> resource = Maps.newHashMap();
        ResourceNodeInfo nodeInfo = FarmService.instance.getResourceNodeInfoByNodeId(toNode.getId());
        if (nodeInfo != null) {
            resource.put(nodeInfo.getResourceType(), (long)FarmService.instance.getLeftResource(toNode));
        }
        mail.setTotalRes(resource);

        // 设置驻防队伍

        Map<Long, ReinforceUser> reinforceUser = TroopService.instance.getReinforceUserViewList(toNode.getId());
        mail.setReinforceUser(reinforceUser);

        mail.setLevel(CityService.instance.getTowerLevel(fromUser.getId()));

        mail.setResult(SpyResult.Success);

        PvpUser targetInfo = getTargetInfo(toNode);
        if (targetInfo != null) {
            mail.setTargetInfo(targetInfo);
        }

        MailService.instance.createNewMail(mail);
    }

    private static void spyTreasureNode(TroopInfo troopInfo) {
        MapNode fromNode = MapNodeManager.getInstance().getMapNodeRead(troopInfo.getFromNodeId());
        TreasureNode toNode = (TreasureNode) MapNodeManager.getInstance().getMapNodeRead(troopInfo.getToNodeId());

        UserInfo fromUser = AccountService.instance.getUserInfo(fromNode.getUserId());

        SpyActiveMail mail = new SpyActiveMail();
        fillCommonData(mail, fromUser.getId(), MailType.SpyActive);

        mail.setNodeId(toNode.getId());
        mail.setServerId(ConstantConfig.server_id);
        mail.setTargetId(toNode.getId());
        mail.setNodeGid(toNode.getGid());
        mail.setNodeLevel(toNode.getLevel());

        // 设置驻防队伍

        Map<Long, ReinforceUser> reinforceUser = TroopService.instance.getReinforceUserViewList(toNode.getId());
        mail.setReinforceUser(reinforceUser);

        mail.setLevel(CityService.instance.getTowerLevel(fromUser.getId()));

        mail.setResult(SpyResult.Success);

        PvpUser targetInfo = getTargetInfo(toNode);
        if (targetInfo != null) {
            mail.setTargetInfo(targetInfo);
        }

        MailService.instance.createNewMail(mail);
    }


    private static void spyResourceNode(TroopInfo troopInfo) {
        MapNode fromNode = MapNodeManager.getInstance().getMapNodeRead(troopInfo.getFromNodeId());
        ResourceNode toNode = (ResourceNode) MapNodeManager.getInstance().getMapNodeRead(troopInfo.getToNodeId());

        UserInfo fromUser = AccountService.instance.getUserInfo(fromNode.getUserId());

        SpyActiveMail mail = new SpyActiveMail();
        fillCommonData(mail, fromUser.getId(), MailType.SpyActive);

        UserInfo resOwner = AccountService.instance.getUserInfo(toNode.getFirstDefenceUser());
        Assertion.notNull(resOwner, "resource node %d that has no owner , user %d can't spy ", toNode.getId(), fromUser.getId());
        Assertion.isTrue(BattleService.instance.isEnemy(fromUser.getId(), resOwner.getId()), "%d already captured the resource node, %d can't spy , the same alliance", fromUser.getId(), resOwner
                .getId());

        mail.setLevel(CityService.instance.getTowerLevel(fromUser.getId()));

        mail.setNodeId(toNode.getId());
        mail.setServerId(ConstantConfig.server_id);
        mail.setTargetId(resOwner.getId());
        mail.setNodeGid(toNode.getGid());
        mail.setNodeLevel(toNode.getLevel());

        Map<Integer, Long> resource = Maps.newHashMap();
        ResourceNodeInfo nodeInfo = FarmService.instance.getResourceNodeInfoByNodeId(toNode.getId());
        if (nodeInfo != null) {
            resource.put(nodeInfo.getResourceType(), (long)FarmService.instance.getLeftResource(toNode));
        }
        mail.setTotalRes(resource);

        long troopId = toNode.getFirstDefenceTroop();
        long userId = toNode.getDefendTroops().get(troopId);
        TroopInfo farmTroop = TroopService.instance.getTroopInfo(userId, troopId);
        mail.setSolider(farmTroop.getSoldiers());

        mail.setAcademyTech(AcademyTechService.instance.getTech(resOwner.getId()));
        mail.setUserTech(UserTechService.instance.getTech(resOwner.getId()));
        mail.setZombieTech(ZombiePetService.instance.getTech(resOwner.getId()));
        mail.setUserEquip(EquipService.instance.toWearList(resOwner));
        mail.setBadgeBuffs(UserBadgeBuffService.instance.getSpyBadgeBuffList(resOwner.getId()));

        //        if (PetService.instance.soldiersConstainsPet(troopInfo.getSoldiers())) {
        //            mail.setPet(PetService.instance.getSpyPetList(resOwner.getId()));
        //            mail.setPetSkills(PetService.instance.getSpyPetSkillList(resOwner.getId()));
        //            mail.setPetName(PetService.instance.getSpyPetName(resOwner.getId()));
        //        }
        
        List<SpyHero> heros = HeroService.instance.getSpyHeros(resOwner.getId());
        mail.setHeros(heros);
        
        List<SpyEquip> equips = EquipService.instance.getSpyEquips(resOwner.getId());
        mail.setEquips(equips);
        
        List<SpyTitan> titans = TitanService.instance.getSpyTitanList(resOwner.getId(), troopId);
        mail.setTitans(titans);
        List<SpyFighter> fighters = FighterService.instance.getSpyFighterList(resOwner.getId(), troopId);
        mail.setFighters(fighters);
        mail.setMatrix(MatrixService.instance.getUserMatrixLevel(resOwner.getId()));

        mail.setResult(SpyResult.Success);

        PvpUser targetInfo = getTargetInfo(toNode);
        if (targetInfo != null) {
            mail.setTargetInfo(targetInfo);
        }

        MailService.instance.createNewMail(mail);
    }

    private static void spyCity(TroopInfo troopInfo) {
        MapNode fromNode = MapNodeManager.getInstance().getMapNodeRead(troopInfo.getFromNodeId());
        MapNode toNode = MapNodeManager.getInstance().getMapNodeRead(troopInfo.getToNodeId());
        UserInfo fromUser = AccountService.instance.getUserInfo(fromNode.getUserId());

        SpyActiveMail mail = new SpyActiveMail();
        fillCommonData(mail, fromUser.getId(), MailType.SpyActive);

        mail.setLevel(CityService.instance.getTowerLevel(fromUser.getId()));
        mail.setResult(SpyResult.Success);

        mail.setNodeId(toNode.getId());
        mail.setServerId(ConstantConfig.server_id);
        mail.setNodeGid(GlobalType.cityMajorCity.id());
        mail.setNodeLevel(toNode.getLevel());
        UserInfo toUser = AccountService.instance.getUserInfo(toNode.getUserId());

        mail.setTargetId(toUser.getId());
        mail.setTotalRes(CityService.instance.getUserResources(toUser));// 对方城市资源总存量，不包含未收取量
        mail.setUnchargeRes(CityService.instance.getAllUnharvestRes(toUser));// 对方城市资源未收取量

        WallInfo wall = WallService.instance.getWallInfo(toUser);
        mail.setWallMax(wall.maxHp());
        mail.setWallCur(wall.getHp());
        mail.setPuppet(wall.getPuppetMap());// 对方城墙城防傀儡具体数量

        mail.setAcademyTech(AcademyTechService.instance.getTech(toUser.getId()));// 获取战斗相关的科技和道具的加成

        mail.setUserTech(UserTechService.instance.getTech(toUser.getId()));
        mail.setZombieTech(ZombiePetService.instance.getTech(toUser.getId()));
        mail.setUserEquip(EquipService.instance.toWearList(toUser));
        mail.setUserAllTech(GameUtility.convertMapToIntList(CityService.instance.getSpyUserEffectMapByLevel(toUser, mail.getLevel()+1)));;
        mail.setBadgeBuffs(UserBadgeBuffService.instance.getSpyBadgeBuffList(toUser.getId()));

        Map<Long, ReinforceUser> reinforceUser = TroopService.instance.getReinforceUserViewList(toNode.getId());
        mail.setReinforceUser(reinforceUser);
        Map<Integer, Integer> mapSoldiers = Maps.newHashMap(ArmyService.instance.getUserArmySoldiers(toUser.getId()));

        //        Pet pet = PetService.instance.getPet(toUser.getId());
        //        if (pet != null && pet.getGid() > 0 && pet.isIdle()) {
        //            mapSoldiers.put(pet.getGid(), 1);
        //
        //            mail.setPet(PetService.instance.getSpyPetList(toUser.getId()));
        //            mail.setPetSkills(PetService.instance.getSpyPetSkillList(toUser.getId()));
        //            mail.setPetName(PetService.instance.getSpyPetName(toUser.getId()));
        //        }
        mail.setSolider(mapSoldiers);
        DefenceTowerTech defenceTowerTech = DefenceTowerService.instance.getDefenceTowerTech(toUser.getId());
        mail.setDefenceTowerTech(GameUtility.convertMapToIntList(defenceTowerTech.getTechs()));
        
        List<SpyHero> heros = HeroService.instance.getSpyHeros(toUser.getId());
        mail.setHeros(heros);
        
        List<SpyEquip> equips = EquipService.instance.getSpyEquips(toUser.getId());
        mail.setEquips(equips);
        List<SpyTitan> titans = TitanService.instance.getSpyTitanList(toUser.getId());
        mail.setTitans(titans);
        List<SpyFighter> fighters = FighterService.instance.getSpyFighterList(toUser.getId());
        mail.setFighters(fighters);
        mail.setMatrix(MatrixService.instance.getUserMatrixLevel(toUser.getId()));

        WorldUser toWorldUser = WorldUserManager.getInstance().getUserRead(toUser.getId());
        PvpUser targetInfo = new PvpUser();
        targetInfo.setUserId(toWorldUser.getId());
        targetInfo.setUserName(toWorldUser.getName());
        targetInfo.setUserCusIcon(toWorldUser.getCustomIcon());
        targetInfo.setUserSysIcon(toWorldUser.getSystemIcon());
        targetInfo.setIconBox(toWorldUser.getIconBox());
        if (toUser.hasAlliance()) {
            WorldAlliance alliance = WorldAllianceManager.getInstance().getAllianceRead(toUser.getAllianceId());
            targetInfo.setAllianceId(alliance.getId());
            targetInfo.setAllianceFullName(alliance.getName());
            targetInfo.setAllianceShortName(alliance.getShortName());
            targetInfo.setAllianceFlag(alliance.getAllianceCustomFlagStr());
        } else {
            targetInfo.setAllianceId(AllianceInfo.NO_ALLIANCE);
        }
        mail.setTargetInfo(targetInfo);

        MailService.instance.createNewMail(mail);
    }

    private static void spyKingdomNode(TroopInfo troopInfo) {
        MapNode fromNode = MapNodeManager.getInstance().getMapNodeRead(troopInfo.getFromNodeId());
        MapNode toNode = MapNodeManager.getInstance().getMapNodeRead(troopInfo.getToNodeId());
        UserInfo fromUser = AccountService.instance.getUserInfo(fromNode.getUserId());

        SpyActiveMail mail = new SpyActiveMail();
        fillCommonData(mail, fromUser.getId(), MailType.SpyActive);

        mail.setLevel(CityService.instance.getTowerLevel(fromUser.getId()));
        mail.setResult(SpyResult.Success);

        mail.setNodeId(toNode.getId());
        mail.setServerId(ConstantConfig.server_id);
        if (toNode.isKingdomNode()) {
            mail.setNodeGid(GlobalType.mapKingdom.id());
        } else if (toNode.isKingdomTower()) {
            mail.setNodeGid(GlobalType.mapKingdomTower.id());
        }

        Map<Long, ReinforceUser> reinforceUser = TroopService.instance.getReinforceUserViewList(toNode.getId());
        mail.setReinforceUser(reinforceUser);

        MailService.instance.createNewMail(mail);
    }
    
    private static void spyViceCityNode(TroopInfo troopInfo) {
        MapNode fromNode = MapNodeManager.getInstance().getMapNodeRead(troopInfo.getFromNodeId());
        MapNode toNode = MapNodeManager.getInstance().getMapNodeRead(troopInfo.getToNodeId());
        UserInfo fromUser = AccountService.instance.getUserInfo(fromNode.getUserId());

        SpyActiveMail mail = new SpyActiveMail();
        fillCommonData(mail, fromUser.getId(), MailType.SpyActive);

        mail.setLevel(CityService.instance.getTowerLevel(fromUser.getId()));
        mail.setResult(SpyResult.Success);

        mail.setNodeId(toNode.getId());
        mail.setServerId(ConstantConfig.server_id);
        mail.setNodeGid(toNode.getGid());

        Map<Long, ReinforceUser> reinforceUser = TroopService.instance.getReinforceUserViewList(toNode.getId());
        mail.setReinforceUser(reinforceUser);

        MailService.instance.createNewMail(mail);
    }

    public static void sendSpyPassiveMail(TroopInfo troopInfo, MapNode toNode) {
        if (toNode.hasFog() || toNode.hasProtect())
            return;

        Set<Long> receivers = Sets.newHashSet();

        MapNode fromNode = MapNodeManager.getInstance().getMapNodeRead(troopInfo.getFromNodeId());
        UserInfo fromUser = AccountService.instance.getUserInfo(fromNode.getUserId());

        int towerLevel = CityService.instance.getTowerLevel(fromUser.getId());
        int nodeGid = 0;

        if (toNode.isCity()) {
            receivers.add(toNode.getUserId());

            nodeGid = GlobalType.cityMajorCity.id();
        } else if (toNode.isResourceNode()) {
            receivers.add(toNode.getUserId());

            nodeGid = ((ResourceNode) toNode).getGid();
        } else if (toNode.isAllianceNode()) {
            nodeGid = ((AllianceMapNode) toNode).getGid();

            receivers.addAll(toNode.getDefendTroops().values());
        }

        if (nodeGid != 0) {
            WorldUser attackWorldUser = WorldUserManager.getInstance().getUserRead(fromUser.getId());
            PvpUser attackerInfo = new PvpUser();
            attackerInfo.setUserId(fromUser.getId());
            attackerInfo.setUserName(fromUser.getName());
            attackerInfo.setAllianceId(fromUser.getAllianceId());
            attackerInfo.setUserCusIcon(attackWorldUser.getCustomIcon());
            attackerInfo.setUserSysIcon(attackWorldUser.getSystemIcon());
            attackerInfo.setIconBox(attackWorldUser.getIconBox());
            if (fromUser.hasAlliance()) {
                WorldAlliance worldAlliance = WorldAllianceManager.getInstance().getAllianceRead(fromUser.getAllianceId());
                if (worldAlliance != null) {
                    attackerInfo.setAllianceFlag(worldAlliance.getAllianceCustomFlagStr());
                    attackerInfo.setAllianceFullName(worldAlliance.getName());
                    attackerInfo.setAllianceShortName(worldAlliance.getShortName());
                }
            }

            for (long receiverId : receivers) {
                // 向被侦查玩家发送邮件
                SpyPassiveMail mail = new SpyPassiveMail();
                fillCommonData(mail, receiverId, MailType.SpyPassive);
                mail.setAttackerId(fromUser.getId());
                mail.setAttackerX(fromNode.x());
                mail.setAttackerY(fromNode.y());
                mail.setAtkSpyLvl(towerLevel);
                mail.setAllianceId(fromUser.getAllianceId());
                mail.setSpyNode(nodeGid);
                mail.setNodeId(toNode.getId());
                mail.setAttackerInfo(attackerInfo);
                MailService.instance.createNewMail(mail);
            }
        }
    }
    
    public static SingleChatMail sendSingleChatEmojiMail(ViewUserSimple sender, ViewUserSimple receiver, long ownerId, int emoji) {
        if (receiver.id == ownerId
                && (BanService.instance.findBanUser(receiver.id, sender.id) != null || BanService.instance.findBanUser(sender.id, receiver.id) != null))
            return null;
        SingleChatMail mail = new SingleChatMail();
        mail.setSender(sender.id);
        mail.setReceiver(receiver.id);
        mail.setMailType(MailType.SingleChat);
        mail.setUserId(ownerId);
        mail.setSenderInfo(sender);
        mail.setReceiverInfo(receiver);
        mail.setEmojiGid(emoji);
        return mail;
    }

    // -------------------------------------聊天邮件
    public static SingleChatMail sendSingleChatMail(ViewUserSimple sender, ViewUserSimple receiver, long ownerId, String content, GameLanguage contentLan) {
        if (receiver.id == ownerId
                && (BanService.instance.findBanUser(receiver.id, sender.id) != null || BanService.instance.findBanUser(sender.id, receiver.id) != null))
            return null;

        SingleChatMail mail = new SingleChatMail();
        mail.setSender(sender.id);
        mail.setReceiver(receiver.id);
        mail.setMailType(MailType.SingleChat);

        MailText contentText = TextService.instance.createMailText(ownerId, MailTextType.Content, contentLan, content);
        mail.setContent(contentText.getId());
        mail.setUserId(ownerId);
        mail.setSenderInfo(sender);
        mail.setReceiverInfo(receiver);
        //        if (gif != null) {
        //            mail.setGif(gif);
        //        }
        return mail;
    }

    // 因为是跨服所有的语言信息不能通过 WorldUserManager 获取,语言必须放入simple对象
    public static void addModChatMail(ViewUserSimple sender, ViewUserSimple receiver, long ownerId, String content, boolean isSenderMod, boolean isReceiverMod) {
        ModChatMail mail = new ModChatMail();
        mail.setSender(sender.id);
        mail.setReceiver(receiver.id);
        mail.setUserId(receiver.id);
        mail.setMailType(MailType.ModChat);
        mail.setSenderMod(isSenderMod);
        mail.setReceiverMod(isReceiverMod);

        GameLanguage senderLanguage = IdEnum.get(GameLanguage.class, sender.language);

        MailText contentText = TextService.instance.createMailText(MailTextType.Content, senderLanguage, content);
        mail.setContent(contentText.getId());
        mail.setUserId(ownerId);
        if (isSenderMod && ownerId != sender.id) {
            sender = ModService.instance.filterModSimple(sender);
        }

        if (isReceiverMod && ownerId != receiver.id) {
            receiver = ModService.instance.filterModSimple(receiver);
        }

        mail.setSenderInfo(sender);
        mail.setReceiverInfo(receiver);
        LoggerService.debug("create ModChatMail : user [" + mail.getUserId() + "] , mail_id [" + mail.getId() + "] , mail_type [ " + mail.getMailType().id() + "],contentId:" + contentText.getId());
        MailService.instance.createNewMail(mail);

    }

    // -------------------------------------给联盟全体玩家发送邮件
    public static long sendGroupChatMailTopic(UserInfo sender, MailText contentText, long atUserId) { // 发起者先发一封给自己，得到topicId
        GroupChatMail mail = new GroupChatMail();

        mail.setSender(sender.getId());
        mail.setReceiver(sender.getId());
        mail.setUserId(sender.getId());
        mail.setContent(contentText.getId());
        mail.setMailType(MailType.GroupChat);

        WorldAlliance alliance = WorldAllianceManager.getInstance().getAllianceRead(sender.getAllianceId());
        mail.setAllianceId(alliance.getId());
        mail.setAllianceShortName(alliance.getShortName());
        mail.setAtUserId(atUserId);

        MailService.instance.createNewMail(mail);

        return mail.getId();
    }
    
    public static long sendGroupChatMailTopicEmoji(UserInfo sender, int emoji) {
        GroupChatMail mail = new GroupChatMail();

        mail.setSender(sender.getId());
        mail.setReceiver(sender.getId());
        mail.setUserId(sender.getId());
        mail.setEmojiGid(emoji);
        mail.setMailType(MailType.GroupChat);

        WorldAlliance alliance = WorldAllianceManager.getInstance().getAllianceRead(sender.getAllianceId());
        mail.setAllianceId(alliance.getId());
        mail.setAllianceShortName(alliance.getShortName());

        MailService.instance.createNewMail(mail);

        return mail.getId();
    }
    
    public static void prepareGroupChatAuditMail(GroupChatAuditMail mail, Long topicId) {
        mail.setTopicId(topicId);
        MailService.instance.prepareNewMail(mail);
    }
    
    public static void sendGroupChatMailComment(UserInfo sender, long receiverId, Long topicId, MailText contentText, long atUserId) {
        GroupChatMail mail = new GroupChatMail();
        mail.setSender(sender.getId());
        mail.setReceiver(receiverId);
        mail.setUserId(receiverId);
        mail.setContent(contentText.getId());
        mail.setMailType(MailType.GroupChat);

        WorldAlliance alliance = WorldAllianceManager.getInstance().getAllianceRead(sender.getAllianceId());
        mail.setAllianceId(alliance.getId());
        mail.setAllianceShortName(alliance.getShortName());

        mail.setTopicId(topicId);
        mail.setAtUserId(atUserId);

        MailService.instance.createNewMail(mail);
    }
    
    public static void sendGroupChatMailCommentEmoji(UserInfo sender, long receiverId, Long topicId, int emoji) {
        GroupChatMail mail = new GroupChatMail();
        mail.setSender(sender.getId());
        mail.setReceiver(receiverId);
        mail.setUserId(receiverId);
        mail.setEmojiGid(emoji);
        mail.setMailType(MailType.GroupChat);

        WorldAlliance alliance = WorldAllianceManager.getInstance().getAllianceRead(sender.getAllianceId());
        mail.setAllianceId(alliance.getId());
        mail.setAllianceShortName(alliance.getShortName());

        mail.setTopicId(topicId);

        MailService.instance.createNewMail(mail);
    }
    
    public static void sendDestroyAllianceBuildingMail(AllianceBuildingInfo building) {
        if (building.getLastAttacker() == UserInfo.ADMIN_USER)
            return;
        List<Long> attackers = Lists.newArrayList(building.getLastAttacker());
        List<AllianceMember> members = AllianceService.instance.getAllianceMembers(building.getAllianceId());

        for (AllianceMember member : members) {
            AllianceBuildingDestroyMail mail = new AllianceBuildingDestroyMail();
            fillCommonData(mail, member.getUserId(), MailType.AllianceBuildingDestroy);
            mail.setAllianceId(building.getAllianceId());
            mail.setGid(building.getGid());
            mail.setLvl(building.getLevel());
            mail.setAttackers(attackers);
            mail.setPlayBackId(building.getBattleId());
            mail.setNodeId(building.getNodeId());

            MailService.instance.createNewMail(mail);
        }
    }

    public static void sendUserIconMail(UserIcon conf, IconStatus status) {
        UserIconMail mail = new UserIconMail();
        fillCommonData(mail, conf.getUserId(), MailType.UserIcon);
        mail.setStatus(status);
        if (status == IconStatus.ApproveFailed) {
            List<Reward> rewards = Lists.newArrayList();
            rewards.add(new Reward(GlobalType.itemChangeUserAvatar.id(), 0, 1));
            mail.setReward(RewardUtil.toList(rewards));
            MailService.instance.createRewardMail(mail);
        } else {
            MailService.instance.createNewMail(mail);
        }
    }

    public static void sendAllianceInviteMail(long sender, long receiver, long allianceId) {
        AllianceInviteMail mail = new AllianceInviteMail();
        mail.setSender(sender);
        mail.setReceiver(receiver);
        mail.setUserId(receiver);
        mail.setMailType(MailType.AllianceInvite);
        mail.setAllianceId(allianceId);

        MailService.instance.createNewMail(mail);
    }

    public static boolean sendAllianceAIInviteMail(long receiver, long allianceId) {
        AllianceAIInviteMail inviteMail = null;
        List<AllianceAIInviteMail> mails = MailService.instance.findByOwnerId(AllianceAIInviteMail.class, receiver);
        for(AllianceAIInviteMail m:mails){
            if(m.getAllianceId() == allianceId){
                inviteMail = m;
                break;
            }
        }
        if(inviteMail != null){
            if((Time.nowInt() - inviteMail.getSendTime()) < GlobalConf.instance.getAllianceRecomFilterRepeatRecommend()){
                return false;
            }
            inviteMail.setSendTime(Time.nowInt());
            MailCo co = MailService.instance.findById(MailCo.class, receiver, inviteMail.getId());
            co.setSendTime(Time.nowInt());
            MailService.instance.update(inviteMail);
            MailService.instance.update(co);
            return true;
        }
        
        AllianceAIInviteMail mail = new AllianceAIInviteMail();
        mail.setReceiver(receiver);
        mail.setUserId(receiver);
        mail.setMailType(MailType.AllianceAIInvite);
        mail.setAllianceId(allianceId);

        MailService.instance.createNewMail(mail);
        return true;
    }
    
    public static void sendKickoutMail(long receiver, long allianceId, long managerId, int managerRank) {
        AllianceKickoutMail mail = new AllianceKickoutMail();
        fillCommonData(mail, receiver, MailType.AllianceKickout);

        mail.setAllianceId(allianceId);
        mail.setManagerId(managerId);
        mail.setManagerRank(managerRank);

        MailService.instance.createNewMail(mail);
    }

    public static void sendAllianceDepotMail(long allianceId, long userId, int gid, int count) {
        AllianceDepotMail mail = new AllianceDepotMail();
        fillCommonData(mail, userId, MailType.AllianceDepot);
        mail.setAllianceId(allianceId);
        mail.setGid(gid);
        mail.setCount(count);

        MailService.instance.createNewMail(mail);
    }

    public static void sendAllianceTerritoryMail(long allianceId, long userId, List<Reward> rewards, int territory, int sendTime) {
        AllianceTerritoryMail mail = new AllianceTerritoryMail();
        fillCommonData(mail, userId, MailType.AllianceTerritory);
        mail.setReward(RewardUtil.toList(rewards));
        mail.setAllianceId(allianceId);
        WorldAlliance alliance = WorldAllianceManager.getInstance().getAllianceRead(allianceId);
        mail.setAllianceFullName(alliance.getName());
        mail.setAllianceShortName(alliance.getShortName());
        mail.setTerritory(territory);

        MailService.instance.createRewardMail(mail);
    }

    public static void sendReturnLeftRedPackageMail(long userId, int leftMojo, int leftRedPackageCount) {
        ReturnLeftRedPackageMail mail = new ReturnLeftRedPackageMail();
        fillCommonData(mail, userId, MailType.ReturnLeftRedPackage);
        mail.setLeftMojo(leftMojo);
        mail.setLeftRedPackageCount(leftRedPackageCount);
        List<Reward> rewards = new ArrayList<Reward>();
        rewards.add(new Reward(GlobalType.freeMojo, leftMojo));
        mail.setReward(RewardUtil.toList(rewards));

        MailService.instance.createRewardMail(mail);
    }

    // -------------------------------------活动邮件
    /**
     * 活动阶段奖励邮件
     */
    public static void sendFinishStageGoalMail(UserInfo user, final CycleGroupRankActivityConf conf, SubActivityConf subConf, SubActivityRewardConf rule, final int curScore) {
        List<Reward> rewards = rule.getReward();
        ActivityMail mail = new ActivityMail();
        fillCommonData(mail, user.getId(), MailType.ActivityAnno);
        mail.setReward(RewardUtil.toList(rewards));
        mail.setActivityId(conf.getId());
        mail.setValue1(subConf.getId());
        String title = conf.getBase().getl10nText(CycleGroupRankActivityConf.scoreMailTitle, user.getLanguage());
        String subTtitle = conf.getBase().getl10nText(subConf.getTitleTextId(), user.getLanguage());
        String content = conf.getBase().getl10nText(CycleGroupRankActivityConf.scoreMailContent, user.getLanguage(), subTtitle, rule.getTarget());
        if (title != null) {
            MailText titleText = new MailText();
            titleText.setDefaultLan(user.getLanguage());
            titleText.setText(user.getLanguage(), title);
            titleText.setType(MailTextType.Title);
            TextService.instance.create(titleText);
            mail.setTitle(titleText.getId());
        }
        if (content != null) {
            MailText contentText = new MailText();
            contentText.setDefaultLan(user.getLanguage());
            contentText.setText(user.getLanguage(), content);
            contentText.setType(MailTextType.Content);
            TextService.instance.create(contentText);
            mail.setContent(contentText.getId());
        }
        mail.setValue2(curScore);
        MailService.instance.createRewardMail(mail);
        int rewardPopularity = PopularityService.instance.getRewardsPopularityCount(rewards);
        if(rewardPopularity > 0) {
        	PopularityService.instance.log(user.getId(), user.getAllianceId(), PopularityLogType.user, PopularityLogSource.cycleGroup, rewardPopularity, rewardPopularity);
        }
    }

    public static void sendFinishSlaughterCarnivalStageMail(UserInfo user, SlaughterCarnivalActivityConf conf, long score, List<Reward> rewards) {
        ActivityMail mail = new ActivityMail();
        fillCommonData(mail, user.getId(), MailType.ActivityAnno);
        mail.setReward(RewardUtil.toList(rewards));
        mail.setActivityId(conf.getId());
        String title = conf.getBase().getl10nText(SlaughterCarnivalActivityConf.scoreMailTitle, user.getLanguage());
        String content = conf.getBase().getl10nText(SlaughterCarnivalActivityConf.scoreMailContent, user.getLanguage(), conf.getBase().getTitle(user.getLanguage()),score);
        if (title != null) {
            MailText titleText = new MailText();
            titleText.setDefaultLan(user.getLanguage());
            titleText.setText(user.getLanguage(), title);
            titleText.setType(MailTextType.Title);
            TextService.instance.create(titleText);
            mail.setTitle(titleText.getId());
        }
        if (content != null) {
            MailText contentText = new MailText();
            contentText.setDefaultLan(user.getLanguage());
            contentText.setText(user.getLanguage(), content);
            contentText.setType(MailTextType.Content);
            TextService.instance.create(contentText);
            mail.setContent(contentText.getId());
        }
        MailService.instance.createRewardMail(mail);
    }
    /**
     * 活动结束奖励邮件
     */
    public static void sendFinishCycleGroupActRankMail(UserInfo user, CycleGroupRankActivityConf conf, SubActivityConf subConf, RankUnit rankUnit, int sendTime) {
        int currentRank = rankUnit.getIndex() + 1;
        List<Reward> rewards = conf.getRankingReward(currentRank);
        if (rewards.size() == 0) {
            LoggerService.error("send finish cycle activity rank reward is null, subact ={} index={}", subConf.getId(), currentRank);
            return;
        }
        ActivityMail mail = new ActivityMail();
        fillCommonData(mail, user.getId(), MailType.ActivityAnno);
        mail.setReward(RewardUtil.toList(rewards));
        mail.setActivityId(conf.getId());
        mail.setValue1(subConf.getId());
        String title = conf.getBase().getl10nText(CycleGroupRankActivityConf.rankMailTitle, user.getLanguage());
        String subTtitle = conf.getBase().getl10nText(subConf.getTitleTextId(), user.getLanguage());
        String content = conf.getBase().getl10nText(CycleGroupRankActivityConf.rankMailContent, user.getLanguage(), subTtitle, currentRank);
        if (title != null) {
            MailText titleText = new MailText();
            titleText.setDefaultLan(user.getLanguage());
            titleText.setText(user.getLanguage(), title);
            titleText.setType(MailTextType.Title);
            TextService.instance.create(titleText);
            mail.setTitle(titleText.getId());
        }

        if (content != null) {
            MailText contentText = new MailText();
            contentText.setDefaultLan(user.getLanguage());
            contentText.setText(user.getLanguage(), content);
            contentText.setType(MailTextType.Content);
            TextService.instance.create(contentText);
            mail.setContent(contentText.getId());
        }
        mail.setValue1((int) rankUnit.getScore());
        mail.setValue2(currentRank);
        int finishStage = 3;
        mail.setValue4(finishStage);
        MailService.instance.createRewardMail(mail);
    }

    public static void sendTransportResourceMail(UserInfo user, long transportUserId, Map<Integer, Integer> goods) {
        UserStatisticService.instance.recordUserStat(transportUserId, UserBattleStatType.transportRes);

        TransportMail mail = new TransportMail();
        mail.setReceiver(user.getId());
        mail.setUserId(user.getId());
        mail.setMailType(MailType.Transport);

        WorldUser worldUser = WorldUserManager.getInstance().getUserRead(transportUserId);
        mail.setTransportUserId(worldUser.getId());
        mail.setTransportUserName(worldUser.getName());
        mail.setTransportUserCustomIcon(worldUser.getCustomIcon());
        mail.setTransportUserSystemIcon(worldUser.getSystemIcon());

        mail.setTransportAllianceId(worldUser.getAllianceId());
        if (worldUser.hasAlliance()) {
            WorldAlliance worldAlliance = WorldAllianceManager.getInstance().getAllianceRead(worldUser.getAllianceId());
            mail.setTransportAllianceFullName(worldAlliance.getName());
            mail.setTransportAlianceShortName(worldAlliance.getShortName());
            mail.setTransportAllianceFlag(worldAlliance.getAllianceCustomFlagStr());
        }
        mail.setGoods(GameUtility.convertMapToIntList(goods));

        MailService.instance.createNewMail(mail);
    }

    public static void sendNpc4SuccessMail(NpcNode npcNode, int winLevel, Map<Long, List<Reward>> rewardsMap, Npc4TroopData totalTroopData, Map<Long, Npc4TroopData> userDatas,
            List<Npc4TroopData> levelDatas, long userId, NpcConfType attackType, Map<Long, Integer> increasePetXpMap) {
        Npc4SuccessMail mail = new Npc4SuccessMail();
        mail.setUserId(userId);
        mail.setReceiver(userId);
        mail.setMailType(MailType.Npc4Success);
        if (rewardsMap.containsKey(userId))
            mail.setReward(RewardUtil.toList(rewardsMap.get(userId)));

        mail.setWinLevel(winLevel);
        mail.setNodeId(npcNode.getId());
        mail.setTotalData(totalTroopData);
        if (userDatas.containsKey(userId)) {
            mail.setSelfData(userDatas.get(userId));
        }
        mail.setLevelData(levelDatas);
        mail.setAttackType(attackType.id());
        MailService.instance.createNewMail(mail);
    }

    public static void sendJoinOrCreateAllianceMail(long userId, long allianceId) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        if (user.isNeverJoinAlliance()) {
            user.setNeverJoinAlliance(false);
            AccountService.instance.update(user);

            CommonResponse.getUpdate(user.getId()).neverJoinAlliance = user.neverJoinAlliance();

            AllianceInfo alliance = AllianceService.instance.getAllianceInfo(allianceId);
            WorldAlliance worldAlliance = WorldAllianceManager.getInstance().getAllianceRead(allianceId);

            JoinOrCreateAllianceMail mail = new JoinOrCreateAllianceMail();
            mail.setUserId(userId);
            mail.setReceiver(userId);
            mail.setMailType(MailType.JoinOrCreateAlliance);

            mail.setReward(RewardUtil.toList(GlobalConf.instance.getJoinOrCreateAllianceReward()));

            mail.setAllianceId(alliance.getId());
            mail.setAllianceFlag(worldAlliance.getAllianceCustomFlagStr());
            mail.setLanguage(alliance.getLanguage().id());

            boolean creator = userId == WorldAllianceManager.getInstance().getAllianceRead(allianceId).getChiefId();
            mail.setCreator(creator);

            MailService.instance.createRewardMail(mail);
            
            //同时在玩家背包中塞入额外奖励
            RewardService.getInstance().giveRewards(user, GlobalConf.instance.getJoinOrCreateAllianceReward1());
        }
    }
    
    public static void sendHospitalFullMail(UserInfo user, Map<Integer, Integer> woundedToDeathMap, Map<Integer, Integer> massacreToDeathMap, Map<Integer, Integer> heroWoundToDeath) {
        int hospitalCapacity = CityService.instance.getHospitalCapacity(user);
        HospitalFullMail mail = new HospitalFullMail();
        mail.setUserId(user.getId());
        mail.setReceiver(user.getId());
        mail.setMailType(MailType.HospitalFull);
        mail.setCapacity(hospitalCapacity);
        mail.setWoundedToDeath(WarriorConfManager.getInstance().getWarriorPopulation(woundedToDeathMap));
        mail.setMassacreToDeath(WarriorConfManager.getInstance().getWarriorPopulation(massacreToDeathMap));
        mail.setHeroWoundToDeath(WarriorConfManager.getInstance().getWarriorPopulation(heroWoundToDeath));
        MailService.instance.createNewMail(mail);
    }

    public static void sendAlliancePackageRewards(long allianceId, long userId, List<Reward> allianceRewards, String packageName) {
        WorldAlliance worldAlliance = WorldAllianceManager.getInstance().getAllianceRead(allianceId);
        AlliancePackagePaymentMail mail = new AlliancePackagePaymentMail();
        mail.setUserId(userId);
        mail.setReceiver(userId);
        mail.setMailType(MailType.AlliancePackagePayment);
        mail.setReward(RewardUtil.toList(allianceRewards));

        mail.setAllianceId(worldAlliance.getId());
        mail.setAllianceShortName(worldAlliance.getShortName());
        mail.setAllianceFullName(worldAlliance.getName());
        mail.setPackageName(packageName);
        MailService.instance.createRewardMail(mail);
    }

    public static void sendWelcomeMail1(long userId) {
        WelcomeMail mail = new WelcomeMail();
        mail.setUserId(userId);
        mail.setReceiver(userId);
        mail.setMailType(MailType.Welcome);
        if (ConstantConfig.taiqiCN) {
            mail.setTextId(GlobalConf.instance.getWelcomeMail1TaiQiTextID());
        } else {
            mail.setTextId(GlobalConf.instance.getWelcomeMail1TextID());
        }
        MailService.instance.createNewMail(mail);
    }

    public static void sendWelcomeMail2(long userId) {
        WelcomeMail mail = new WelcomeMail();
        mail.setUserId(userId);
        mail.setReceiver(userId);
        mail.setMailType(MailType.Welcome);
        if (ConstantConfig.taiqiCN) {
            mail.setTextId(GlobalConf.instance.getWelcomeMail2TaiQiTextID());
        } else {
            mail.setTextId(GlobalConf.instance.getWelcomeMail2TextID());
        }
        MailService.instance.createNewMail(mail);
    }

    public static void sendAllianceChangeName(long allianceId) {
        AllianceMember chief = AllianceService.instance.getAllianceChief(allianceId);
        UserInfo chiefUser = AccountService.instance.getUserInfo(chief.getUserId());

        AllianceInfo alliance = AllianceService.instance.getAllianceInfo(allianceId);
        List<AllianceMember> members = AllianceService.instance.getAllianceMembers(allianceId);

        for (AllianceMember member : members) {
            AllianceChangeNameMail mail = new AllianceChangeNameMail();
            mail.setUserId(member.getUserId());
            mail.setReceiver(member.getUserId());
            mail.setMailType(MailType.AllianceChangeName);
            mail.setAllianceId(allianceId);
            mail.setChiefId(chiefUser.getId());
            mail.setChiefName(chiefUser.getName());
            mail.setFullName(alliance.getName());
            mail.setShortName(alliance.getShortName());

            MailService.instance.createNewMail(mail);
        }
    }

    public static void sendReplaceAllianceChiefMail(long allianceId, long userId, long oldChiefId, long newChiefId) {
        ReplaceAllianceChiefMail mail = new ReplaceAllianceChiefMail();
        mail.setUserId(userId);
        mail.setReceiver(userId);
        mail.setMailType(MailType.ReplaceAllianceChief);
        mail.setAllianceId(allianceId);
        mail.setOldChiefId(oldChiefId);
        mail.setNewChiefId(newChiefId);
        MailService.instance.createNewMail(mail);
    }
    
    public static void sendReplaceBanAllianceChiefMail(long allianceId, long userId, long oldChiefId, long newChiefId) {
        ReplaceAllianceChiefMail mail = new ReplaceAllianceChiefMail();
        mail.setUserId(userId);
        mail.setReceiver(userId);
        mail.setMailType(MailType.ReplaceBanAllianceChief);
        mail.setAllianceId(allianceId);
        mail.setOldChiefId(oldChiefId);
        mail.setNewChiefId(newChiefId);
        MailService.instance.createNewMail(mail);
    }

    public static void sendUploadAllianceFlagMail(AllianceInfo alliance, UserInfo uploadUser, IconStatus status) {
        if (status == IconStatus.ApproveSuccess) {
            List<AllianceMember> members = AllianceService.instance.getAllianceMembers(alliance.getId());
            for (AllianceMember member : members) {
                UploadAllianceFlagMail mail = new UploadAllianceFlagMail();
                mail.setUserId(member.getUserId());
                mail.setReceiver(member.getUserId());
                mail.setMailType(MailType.UploadAllianceFlag);
                mail.setAllianceId(alliance.getId());
                mail.setChiefId(uploadUser.getId());
                mail.setChiefName(uploadUser.getName());
                mail.setFlag(alliance.getApproveAllianceFlag());
                mail.setStatus(IconStatus.ApproveSuccess);

                MailService.instance.createNewMail(mail);
            }
        } else if (status == IconStatus.ApproveFailed) {
            UploadAllianceFlagMail mail = new UploadAllianceFlagMail();
            mail.setUserId(uploadUser.getId());
            mail.setReceiver(uploadUser.getId());
            mail.setMailType(MailType.UploadAllianceFlag);
            mail.setAllianceId(alliance.getId());
            mail.setChiefId(uploadUser.getId());
            mail.setChiefName(uploadUser.getName());
            mail.setFlag(alliance.getApproveAllianceFlag());
            mail.setStatus(status);

            List<Reward> rewards = Lists.newArrayList();
            rewards.add(new Reward(GlobalType.freeMojo.id(), 0, GlobalConf.instance.getSetCustomFlagCost()));
            mail.setReward(RewardUtil.toList(rewards));

            MailService.instance.createRewardMail(mail);
        } else if (status == IconStatus.WaittingApprove) {
            UploadAllianceFlagMail mail = new UploadAllianceFlagMail();
            mail.setUserId(uploadUser.getId());
            mail.setReceiver(uploadUser.getId());
            mail.setMailType(MailType.UploadAllianceFlag);
            mail.setAllianceId(alliance.getId());
            mail.setChiefId(uploadUser.getId());
            mail.setChiefName(uploadUser.getName());
            mail.setFlag(alliance.getApproveAllianceFlag());
            mail.setStatus(status);

            MailService.instance.createNewMail(mail);
        }
    }

    public static void sendUserProtectMail(long userId, int index) {
        UserInfo user = AccountService.instance.getUserInfo(userId);

        List<Reward> rewards = Lists.newArrayList();

        UserProtectConf conf = ConfigManager.getInstance().getUserProtectConfMap().get(index);
        rewards.addAll(conf.getCompensationItems());

        Map<Integer, Integer> woundedMap = CityService.instance.getNormalHospitalMap(user);

        if (woundedMap.size() > 0) {
            List<BuildingProduction> productionList = Lists.newArrayList();
            for (Entry<Integer, Integer> ent : woundedMap.entrySet()) {
                productionList.add(new BuildingProduction(ent.getKey(), ent.getValue()));
            }

            Building building = CityService.instance.getBuilding(user, GlobalType.cityHospital.id());

            // 救治伤兵资源
            float offs = CityService.instance.getUserEffectValue(user, TechEffectType.woundedConsumption) / ConstantConfig.base_percent_value;
            List<Reward> cost = WarriorConfManager.getInstance().calcWarriorCost(productionList, (1 - GlobalConf.instance.getCureConsumPercent() / ConstantConfig.base_percent_value));
            cost = RewardUtil.multiRewards(cost, 1 - offs);
            cost = RewardUtil.multiRewards(cost, conf.getResCoefficient());
            rewards.addAll(cost);

            // 治疗加速道具
            int useTime = WarriorConfManager.getInstance().calcFinishTime(productionList);
            if (building != null) {
                useTime = CityService.instance.getAllUpRecruit(user, building.getGid(), building.getLevel(), useTime);
            } else {
                useTime = CityService.instance.getAllUpRecruit(user, GlobalType.cityHospital.id(), 0, useTime);
            }
            // 计算治疗加速时间
            rewards.addAll(calcCureTime(useTime));
        }
        UserProtectMail mail = new UserProtectMail();
        mail.setUserId(userId);
        mail.setReceiver(userId);
        mail.setMailType(MailType.UserProtect);
        mail.setReward(RewardUtil.toList(RewardUtil.combineById(rewards)));

        MailService.instance.createRewardMail(mail);
    }

    public static void sendUserReparationMail(UserInfo user,UserProtectConf conf ,int deathTime,int woundedTime,List<Reward> cost,long attackerId) {

        List<Reward> rewards = Lists.newArrayList();

        rewards.addAll(conf.getCompensationItems());

        List<Reward> rewardCost = new ArrayList<Reward>();
        rewardCost = RewardUtil.multiRewards(cost, conf.getResCoefficient());
        rewards.addAll(rewardCost);
        rewards.addAll(calcRecruitTime((int) (deathTime*conf.getResCoefficient())));
        rewards.addAll(calcCureTime((int) (woundedTime*conf.getResCoefficient())));
        UserInfo attacker = AccountService.instance.getUserInfo(attackerId);
        UserReparationMail mail = new UserReparationMail();
        mail.setUserId(user.getId());
        mail.setReceiver(user.getId());
        mail.setMailType(MailType.UserReparation);
        mail.setReward(RewardUtil.toList(RewardUtil.combineById(rewards)));
        mail.setAttacker_name(attacker != null?attacker.getName():"");
        
        MailService.instance.createRewardMail(mail);
    }
    
    private static List<Reward> calcRecruitTime(int useTime) {
        List<Reward> list = Lists.newArrayList();

        ItemConf cureConf = ItemConfManager.getInstance().getItemConf(GlobalType.itemRecruitSpeedup.id());
        SortedSet<Integer> levels = new TreeSet<Integer>(new Comparator<Integer>() {
            @Override
            public int compare(Integer o1, Integer o2) {
                return Integer.compare(o2, o1);
            }
        });
        for (ItemLevelConf conf : cureConf.getLevelConfs()) {
            levels.add(conf.getLevel());
        }

        for (int level : levels) {
            for (ItemLevelConf conf : cureConf.getLevelConfs()) {
                if (conf.getLevel() == level) {
                    int count = useTime / conf.getEffectValue1();
                    if (count > 0) {
                        list.add(new Reward(GlobalType.itemRecruitSpeedup.id(), level, count));
                    }
                    useTime -= count * conf.getEffectValue1();
                }
            }
        }

        return list;
    }
    
    private static List<Reward> calcCureTime(int useTime) {
        List<Reward> list = Lists.newArrayList();

        ItemConf cureConf = ItemConfManager.getInstance().getItemConf(GlobalType.itemCureSpeedUp.id());
        SortedSet<Integer> levels = new TreeSet<Integer>(new Comparator<Integer>() {
            @Override
            public int compare(Integer o1, Integer o2) {
                return Integer.compare(o2, o1);
            }
        });
        for (ItemLevelConf conf : cureConf.getLevelConfs()) {
            levels.add(conf.getLevel());
        }

        for (int level : levels) {
            for (ItemLevelConf conf : cureConf.getLevelConfs()) {
                if (conf.getLevel() == level) {
                    int count = useTime / conf.getEffectValue1();
                    if (count > 0) {
                        list.add(new Reward(GlobalType.itemCureSpeedUp.id(), level, count));
                    }
                    useTime -= count * conf.getEffectValue1();
                }
            }
        }

        return list;
    }

    /**
     * 活动总排名结束奖励邮件
     */
    public static void sendFinishCycleGroupActGroupRankMail(final UserInfo user, CycleGroupRankActivityConf conf, RankUnit rankUnit, int sendTime) {
        int currentRank = rankUnit.getIndex() + 1;
        List<Reward> rewards = conf.getTotalReward(conf.getCurrentGroup().getId(), currentRank);
        if (rewards.size() == 0) {
            LoggerService.error("send finish group cycle activity group rank reward is null, index={}", currentRank);
            return;
        }

        final List<Reward> titleRewards = Lists.newArrayList();
        final List<Reward> noTitleRewards = Lists.newArrayList();
        for (Reward r : rewards) {
            if (GlobalType.isTitleSkin(r.getId())) {
                titleRewards.add(r);
            } else {
                noTitleRewards.add(r);
            }
        }

        rewards = noTitleRewards;
        if (titleRewards.size() > 0) {
            ScheduleEventManager.instance.exeuteEvent(new ScheduleEvent() {
                @Override
                public void exec() {
                    for (Reward r : titleRewards) {
                        CityBuffService.instance.addTitleSkinBuff(user, GlobalType.get(r.getId()), r.getLevel());
                    }
                }
            });
        }

        ActivityMail mail = new ActivityMail();
        fillCommonData(mail, user.getId(), MailType.ActivityAnno);
        mail.setReward(RewardUtil.toList(rewards));
        mail.setActivityId(conf.getId());
        String title = conf.getBase().getl10nText(CycleGroupRankActivityConf.rankMailTitle, user.getLanguage());
        String content = conf.getBase().getl10nText(CycleGroupRankActivityConf.groupRankMailContent, user.getLanguage(), currentRank);
        if (title != null) {
            MailText titleText = new MailText();
            titleText.setDefaultLan(user.getLanguage());
            titleText.setText(user.getLanguage(), title);
            titleText.setType(MailTextType.Title);
            TextService.instance.create(titleText);
            mail.setTitle(titleText.getId());
        }

        if (content != null) {
            MailText contentText = new MailText();
            contentText.setDefaultLan(user.getLanguage());
            contentText.setText(user.getLanguage(), content);
            contentText.setType(MailTextType.Content);
            TextService.instance.create(contentText);
            mail.setContent(contentText.getId());
        }
        mail.setValue1((int) rankUnit.getScore());
        mail.setValue2(currentRank);
        int finishStage = 3;
        mail.setValue4(finishStage);
        MailService.instance.createRewardMail(mail);
        int rewardPopularity = PopularityService.instance.getRewardsPopularityCount(rewards);
        if(rewardPopularity > 0) {
        	PopularityService.instance.log(user.getId(), user.getAllianceId(), PopularityLogType.user, PopularityLogSource.cycleGroup, rewardPopularity, rewardPopularity);
        }
    }

    public static void sendWorshipAllianceFlagMail(long allianceId, int times, int index, int points) {
        List<AllianceMember> members = AllianceService.instance.getAllianceMembers(allianceId);
        for (AllianceMember member : members) {
            WorshipAllianceFlagMail mail = new WorshipAllianceFlagMail();
            mail.setUserId(member.getUserId());
            mail.setReceiver(mail.getUserId());
            mail.setMailType(MailType.WorshipAllianceFlag);

            mail.setAllianceId(allianceId);
            mail.setTimes(times);
            mail.setIndex(index);
            mail.setScore(points);
            MailService.instance.createNewMail(mail);
        }
    }

    /**
     * 抢夺王冠成功邮件
     */
    public static void sendKingdomCrownMail(long lostCrownAllianceId, long winCrownAllianceId) {
        if (winCrownAllianceId == AllianceInfo.NO_ALLIANCE || winCrownAllianceId == AllianceInfo.NO_ALLIANCE)
            return;
        WorldAlliance win = WorldAllianceManager.getInstance().getAllianceRead(winCrownAllianceId);
        WorldAlliance lost = WorldAllianceManager.getInstance().getAllianceRead(lostCrownAllianceId);
        if (win == null || lost == null) {
            LoggerService.error("send kingdom crown mail failed ! alliance %d not exists", winCrownAllianceId);
            return;
        }

        List<AllianceMember> lostMembers = AllianceService.instance.getAllianceMembers(lost.getId());
        for (AllianceMember mem : lostMembers) {
            KingdomCrownMail mail = new KingdomCrownMail();
            mail.setUserId(mem.getUserId());
            mail.setReceiver(mem.getUserId());
            mail.setMailType(MailType.KingdomCrown);
            mail.setAllianceId(win.getId());
            mail.setAllianceFullName(win.getName());
            mail.setAllianceShortName(win.getShortName());
            mail.setLost(true);
            MailService.instance.createNewMail(mail);
        }

        List<AllianceMember> winMembers = AllianceService.instance.getAllianceMembers(win.getId());
        for (AllianceMember mem : winMembers) {
            KingdomCrownMail mail = new KingdomCrownMail();
            mail.setUserId(mem.getUserId());
            mail.setReceiver(mem.getUserId());
            mail.setMailType(MailType.KingdomCrown);
            mail.setAllianceId(lost.getId());
            mail.setAllianceFullName(lost.getName());
            mail.setAllianceShortName(lost.getShortName());
            mail.setLost(false);
            MailService.instance.createNewMail(mail);
        }
    }

    /**
     * 王城战奖励邮件
     */
    public static void sendKingdomWarRewardMail(long allianceId, int warScore, boolean win) {
        WorldAlliance alliance = WorldAllianceManager.getInstance().getAllianceRead(allianceId);
        if (alliance == null) {
            LoggerService.error("send kingdom war reward failed ! alliance %d not exists", allianceId);
            return;
        }

        int alliancePoint = Math.min(warScore / GlobalConf.instance.getKingdomWarAlliancePointUnit(), GlobalConf.instance.getKingdomWarAlliancePointMax());
        int resource = Math.min(warScore * GlobalConf.instance.getKingdomWarResourceUnit(), GlobalConf.instance.getKingdomWarResourceMax());

        List<Reward> rewards = Lists.newArrayList();
        rewards.add(new Reward(GlobalType.alliancePoint, alliancePoint));
        rewards.add(new Reward(GlobalType.oil, resource));
        rewards.add(new Reward(GlobalType.food, resource));

        List<AllianceMember> members = AllianceService.instance.getAllianceMembers(allianceId);
        for (AllianceMember mem : members) {
            KingdomWarRewardMail mail = new KingdomWarRewardMail();
            mail.setUserId(mem.getUserId());
            mail.setReceiver(mem.getUserId());
            mail.setMailType(MailType.KingdomWarReward);
            mail.setAllianceId(alliance.getId());
            mail.setAllianceFullName(alliance.getName());
            mail.setAllianceShortName(alliance.getShortName());
            mail.setWin(win);
            mail.setScore(warScore);
            mail.setReward(RewardUtil.toList(rewards));

            MailService.instance.createRewardMail(mail);
        }
    }
    
    /**
     * 发放王战 城市战即将开始
     * @param userId
     * @param startTime
     */
    public static void sendKingdomViceCityWarOpen(long userId, int startTime ,MailType mailType){
        KingdomViceCityOpenMail mail = new KingdomViceCityOpenMail();
        mail.setUserId(userId);
        mail.setReceiver(userId);
        mail.setMailType(mailType);
        mail.setStartTime(startTime);;
        MailService.instance.createNewMail(mail);
    }
    
    /**
     * 发放城市争夺战胜利奖励
     * @param cityNodeId
     * @param allianceId
     * @param score
     * @param win
     */
    public static void sendViceCityWarWinnerRewardMail(long cityNodeId,long allianceId, int score,boolean win) {
        ViceCityNode node = (ViceCityNode)MapNodeManager.getInstance().getMapNodeRead(cityNodeId);
        
        WorldAlliance alliance = WorldAllianceManager.getInstance().getAllianceRead(allianceId);
        if (alliance == null) {
            LoggerService.error("send viceCity war reward failed ! alliance %d not exists", allianceId);
            return;
        }

        int alliancePoint = Math.min(score / GlobalConf.instance.getViceCityWarAlliancePointUnit(), GlobalConf.instance.getViceCityWarAlliancePointMax());
        int resource = Math.min(score * GlobalConf.instance.getViceCityWarResourceUnit(), GlobalConf.instance.getViceCityWarResourceMax());

        List<Reward> rewards = Lists.newArrayList();
        rewards.add(new Reward(GlobalType.alliancePoint, alliancePoint));
        rewards.add(new Reward(GlobalType.oil, resource));
        rewards.add(new Reward(GlobalType.food, resource));

        List<AllianceMember> members = AllianceService.instance.getAllianceMembers(allianceId);
        for (AllianceMember mem : members) {
            ViceCityWarRewardMail mail = new ViceCityWarRewardMail();
            mail.setUserId(mem.getUserId());
            mail.setReceiver(mem.getUserId());
            mail.setMailType(MailType.ViceCityWarReward);
            mail.setAllianceId(alliance.getId());
            mail.setAllianceFullName(alliance.getName());
            mail.setAllianceShortName(alliance.getShortName());
            mail.setOccupiedCityGid(node.getGid());
            mail.setScore(score);
            mail.setReward(RewardUtil.toList(rewards));
            mail.setWin(true);

            MailService.instance.createRewardMail(mail);
        }
    }
    
    /**
     * 城市争夺战奖励邮件
     */
    public static void sendViceCityWarScoreRewardMail(long allianceId, int warScore) {
        WorldAlliance alliance = WorldAllianceManager.getInstance().getAllianceRead(allianceId);
        if (alliance == null) {
            LoggerService.error("send viceCity war reward failed ! alliance %d not exists", allianceId);
            return;
        }

        int alliancePoint = Math.min(warScore / GlobalConf.instance.getViceCityWarAlliancePointUnit(), GlobalConf.instance.getViceCityWarAlliancePointMax());
        int resource = Math.min(warScore * GlobalConf.instance.getViceCityWarResourceUnit(), GlobalConf.instance.getViceCityWarResourceMax());

        List<Reward> rewards = Lists.newArrayList();
        rewards.add(new Reward(GlobalType.alliancePoint, alliancePoint));
        rewards.add(new Reward(GlobalType.oil, resource));
        rewards.add(new Reward(GlobalType.food, resource));

        List<AllianceMember> members = AllianceService.instance.getAllianceMembers(allianceId);
        for (AllianceMember mem : members) {
            ViceCityWarRewardMail mail = new ViceCityWarRewardMail();
            mail.setUserId(mem.getUserId());
            mail.setReceiver(mem.getUserId());
            mail.setMailType(MailType.ViceCityWarReward);
            mail.setAllianceId(alliance.getId());
            mail.setAllianceFullName(alliance.getName());
            mail.setAllianceShortName(alliance.getShortName());
            mail.setScore(warScore);
            mail.setReward(RewardUtil.toList(rewards));
            mail.setWin(false);

            MailService.instance.createRewardMail(mail);
        }
    }

    /**
     * 任命官员
     */
    public static void sendKingdomMemberMail(KingdomInfo kingdomInfo, long userId, int gid) {
        KingdomMemberMail mail = new KingdomMemberMail();
        mail.setUserId(userId);
        mail.setReceiver(userId);
        mail.setMailType(MailType.KingdomMember);
        mail.setKingId(kingdomInfo.getKingId());
        mail.setKingName(kingdomInfo.getKingName());
        mail.setGid(gid);
        KingdomMemberConf conf = ConfigManager.getInstance().getKingdomMemberConfMap().get(gid);
        if (conf != null) {
            mail.setBuffs(conf.getEffects());
        }

        MailService.instance.createNewMail(mail);
    }

    /**
     * 国王赏赐礼包
     */
    public static void sendKingdomGiftMail(KingdomInfo kingdomInfo, long userId, KingdomPackageConf conf) {
        KingdomGiftMail mail = new KingdomGiftMail();
        mail.setUserId(userId);
        mail.setReceiver(userId);
        mail.setMailType(MailType.KingdomGift);
        mail.setKingId(kingdomInfo.getKingId());
        mail.setKingName(kingdomInfo.getKingName());
        mail.setGiftGid(conf.getGid());
        mail.setReward(RewardUtil.toList(conf.getRewards()));

        MailService.instance.createRewardMail(mail);
    }
    
    /**
     * 市长赏赐礼包
     */
    public static void sendViceCityGiftMail(ViceCityChief viceCityChief, long userId, ViceCityPackageConf conf) {
        ViceCityGiftMail mail = new ViceCityGiftMail();
        mail.setUserId(userId);
        mail.setReceiver(userId);
        mail.setMailType(MailType.ViceCityGift);
        mail.setChiefId(viceCityChief.getChiefId());
        mail.setChiefName(viceCityChief.getChiefName());
        mail.setGiftGid(conf.getGid());
        mail.setReward(RewardUtil.toList(conf.getRewards()));

        MailService.instance.createRewardMail(mail);
    }
    
    /**
     * 任命总督
     */
    public static void sendViceCitySetChiefMail(long userId, int gid) {
        ViceCitySetChiefMail mail = new ViceCitySetChiefMail();
        mail.setUserId(userId);
        mail.setReceiver(userId);
        mail.setMailType(MailType.ViceCitySetChief);
        mail.setGid(gid);
        CityMemberConf conf = ConfigManager.getInstance().getCityMemberConfMap().get(gid);
        if (conf != null) {
            mail.setBuffs(conf.getEffectList());
        }

        MailService.instance.createNewMail(mail);
    }


    public static void sendWorldMissionMailWithReward(long userId, int gid, int index, double target, List<Reward> rewards) {
        WorldMissionFinishedMail mail = new WorldMissionFinishedMail();
        mail.setUserId(userId);
        mail.setReceiver(userId);
        mail.setMailType(MailType.WorldMissionFinishedWithReward);
        mail.setReward(RewardUtil.toList(rewards));
        mail.setGid(gid);
        mail.setIndex(index);
        mail.setTarget(target);
        MailService.instance.createRewardMail(mail);
    }

    public static void sendWorldMissionMailWithoutReward(long userId, int gid, int index, double target) {
        WorldMissionFinishedMail mail = new WorldMissionFinishedMail();
        mail.setUserId(userId);
        mail.setReceiver(userId);
        mail.setMailType(MailType.WorldMissionFinishedWithoutReward);
        mail.setGid(gid);
        mail.setIndex(index);
        mail.setTarget(target);
        MailService.instance.createNewMail(mail);
    }

    public static void sendWorldStageForceFinish(long userId, int stageLevel) {
        WorldStageForceFinishMail mail = new WorldStageForceFinishMail();
        mail.setUserId(userId);
        mail.setReceiver(userId);
        mail.setMailType(MailType.WorldStageForceFinish);
        mail.setStageLevel(stageLevel);
        MailService.instance.createNewMail(mail);

    }
    
    public static void sendWorldStageFinish(long userId, int stageLevel) {
        WorldStageFinishMail mail = new WorldStageFinishMail();
        mail.setUserId(userId);
        mail.setReceiver(userId);
        mail.setMailType(MailType.WorldStageFinish);
        mail.setStageLevel(stageLevel);
        MailService.instance.createNewMail(mail);
    }

    public static void sendProsperLevelChange(long userId, int oldLevel, int newLevel) {
        ProsperLevelChangeMail mail = new ProsperLevelChangeMail();
        mail.setUserId(userId);
        mail.setReceiver(userId);
        mail.setMailType(MailType.ProsperLevelChange);
        mail.setOldLevel(oldLevel);
        mail.setNewLevel(newLevel);
        MailService.instance.createNewMail(mail);
    }

    public static void sendHighEnergeOreMineOpen(long userId, int level) {
        HighEnergeOreMineOpenMail mail = new HighEnergeOreMineOpenMail();
        mail.setUserId(userId);
        mail.setReceiver(userId);
        mail.setMailType(MailType.HighEnergeOreMineOpen);
        mail.setLevel(level);
        MailService.instance.createNewMail(mail);
    }

    /**
     * 邀请奖励邮件
     */
    public static void sendInviteRewardMail(long userId, ViewUserSimple userView, int rewardType, int value1, int value2, List<Reward> rewards) {
        InviteRewardMail mail = new InviteRewardMail();
        mail.setUserId(userId);
        mail.setReceiver(userId);
        mail.setMailType(MailType.InviteRewardMail);
        mail.setInviteeView(userView);
        mail.setRewardType(rewardType);
        mail.setValue1(value1);
        mail.setValue2(value2);
        mail.setReward(RewardUtil.toList(rewards));
        MailService.instance.createRewardMail(mail);
    }

    public static void sendCycleGroupActGroupTaskRankBroadcastMail(UserInfo user, long activityId, long title, long content, int sendTime) {
        ActivityMail mail = new ActivityMail();
        fillCommonData(mail, user.getId(), MailType.ActivityAnno);
        mail.setActivityId(activityId);
        mail.setTitle(title);
        mail.setContent(content);
        int finishStage = 3;
        mail.setValue4(finishStage);
        MailService.instance.createNewMail(mail);
    }

    public static void sendNeutralRelationMail(long allianceA, long allianceB, AllianceRelationType oldTtype) {
        List<AllianceMember> mems = Lists.newArrayList();
        mems.addAll(AllianceService.instance.getAllianceMembers(allianceA));
        mems.addAll(AllianceService.instance.getAllianceMembers(allianceB));

        for (AllianceMember mem : mems) {
            AllianceRelationMail mail = new AllianceRelationMail();
            fillCommonData(mail, mem.getUserId(), MailType.AllianceRelation);
            mail.setAllianceId(mem.getAllianceId());
            mail.setAllianceA(allianceA);
            mail.setAllianceB(allianceB);
            mail.setRelation(AllianceRelationType.neutral.id());
            mail.setOldRelation(oldTtype.id());
            MailService.instance.createNewMail(mail);
        }
    }

    public static void sendRelationMail(long allianceA, long allianceB, AllianceRelationType type) {
        List<AllianceMember> mems = Lists.newArrayList();
        if (type == AllianceRelationType.ally) {
            List<AllianceMember> targetAllianceMembers = AllianceService.instance.getAllianceMembers(allianceB);
            for (AllianceMember mem : targetAllianceMembers) {
                if (mem.getRank() == ConstantConfig.alliance_member_rank4 || mem.getRank() == ConstantConfig.alliance_member_rank5) {
                    mems.add(mem);
                }
            }
        } else if (type == AllianceRelationType.family || type == AllianceRelationType.enemy) {
            mems.addAll(AllianceService.instance.getAllianceMembers(allianceA));
            mems.addAll(AllianceService.instance.getAllianceMembers(allianceB));
        }

        for (AllianceMember mem : mems) {
            AllianceRelationMail mail = new AllianceRelationMail();
            fillCommonData(mail, mem.getUserId(), MailType.AllianceRelation);
            mail.setAllianceId(mem.getAllianceId());
            mail.setAllianceA(allianceA);
            mail.setAllianceB(allianceB);
            mail.setRelation(type.id());
            MailService.instance.createNewMail(mail);
        }
    }

    public static void sendAccumulateRewardMail(UserInfo user, String title, String content, long activityId, int mojo, List<Reward> rewards) {
        if (rewards.size() == 0) {
            LoggerService.error("send accumulate mail reward is actId:" + activityId + ",mojo:" + mojo);
            return;
        }
        ActivityMail mail = new ActivityMail();
        fillCommonData(mail, user.getId(), MailType.ActivityAnno);
        mail.setReward(RewardUtil.toList(rewards));
        mail.setActivityId(activityId);
        if (title != null) {
            MailText titleText = new MailText();
            titleText.setDefaultLan(user.getLanguage());
            titleText.setText(user.getLanguage(), title);
            titleText.setType(MailTextType.Title);
            TextService.instance.create(titleText);
            mail.setTitle(titleText.getId());
        }

        if (content != null) {
            MailText contentText = new MailText();
            contentText.setDefaultLan(user.getLanguage());
            contentText.setText(user.getLanguage(), content);
            contentText.setType(MailTextType.Content);
            TextService.instance.create(contentText);
            mail.setContent(contentText.getId());
        }
        mail.setValue1(mojo);
        MailService.instance.createRewardMail(mail);
    }
    
    
    public static void sendFeedBoxRewardMail(UserInfo user, String title, String content, long activityId, List<Reward> rewards) {
        if (rewards.size() == 0) {
            LoggerService.error("send feedbox mail reward null is actId:" + activityId );
            return;
        }
        ActivityMail mail = new ActivityMail();
        fillCommonData(mail, user.getId(), MailType.ActivityAnno);
        mail.setReward(RewardUtil.toList(rewards));
        mail.setActivityId(activityId);
        if (title != null) {
            MailText titleText = new MailText();
            titleText.setDefaultLan(user.getLanguage());
            titleText.setText(user.getLanguage(), title);
            titleText.setType(MailTextType.Title);
            TextService.instance.create(titleText);
            mail.setTitle(titleText.getId());
        }

        if (content != null) {
            MailText contentText = new MailText();
            contentText.setDefaultLan(user.getLanguage());
            contentText.setText(user.getLanguage(), content);
            contentText.setType(MailTextType.Content);
            TextService.instance.create(contentText);
            mail.setContent(contentText.getId());
        }
        MailService.instance.createRewardMail(mail);
    }

    public static void sendReportBadMail(long userId, ReportType reportType) {
        ReportBadMail mail = new ReportBadMail();
        fillCommonData(mail, userId, MailType.ReportBad);
        mail.setReportType(reportType);
        MailService.instance.createNewMail(mail);
    }
    
    public static void sendNewLotteryPaymentRecordMail(PaymentRecord record) {
        PaymentRecordMail mail = new PaymentRecordMail();
        fillCommonData(mail, record.getUserId(), MailType.PaymentRecord);
        mail.setGid(record.getGid());
        mail.setPaymentRecordId(record.getEntryObjectId());
        mail.setPackageName("");
        mail.setPaymentType(PaymentType.newLotteryTicket);
        // 给客户端还是用paymentRecordMail类型的mojo和freeMojo字段
        mail.setMojo(record.getLuckyCoins());
        mail.setFreeMojo(record.getFreeLuckyCoins());

        MailService.instance.createNewMail(mail);
    }
    
    public static void sendDuplicatePaymentMail(UserInfo user, int coin) {
        PaymentDuplicateMail mail = new PaymentDuplicateMail();
        fillCommonData(mail, user.getId(), MailType.PaymentDuplicate);
        mail.setCoin(coin);
        List<Reward> rwds = Lists.newArrayList();
        rwds.add(new Reward(GlobalType.aozCoin.id(), 0, coin));
        mail.setReward(RewardUtil.toList(rwds));
        MailService.instance.createNewMail(mail);
    }
    
    public static void sendPaymentRecordMail(PaymentType paymentType, PaymentRecord record, String giftPackageName) {
        UserInfo user = AccountService.instance.getUserInfo(record.getUserId());
        PaymentRecordMail mail = new PaymentRecordMail();
        fillCommonData(mail, record.getUserId(), MailType.PaymentRecord);
        mail.setGid(record.getGid());
        mail.setPaymentRecordId(record.getEntryObjectId());
        mail.setPackageName(giftPackageName);
        mail.setPaymentType(paymentType);

        if (paymentType == PaymentType.mojo) {
            mail.setMojo(record.getMojo());
            mail.setFreeMojo(record.getFreeMojo());
        } else if (paymentType == PaymentType.pack) {
            List<Reward> rewards = Lists.newArrayList();
            rewards.add(new Reward(GlobalType.mojo.id(), record.getMojo() + record.getFreeMojo()));
            if (record.getPackageRewards() != null) {
                rewards.addAll(record.getPackageRewards());
            }
            rewards = RewardUtil.combine(rewards);
            mail.setReward(RewardUtil.toList(rewards));
        } else if (paymentType == PaymentType.monthcard) {
            MonthCardConf conf = PaymentConfManager.instance.getMonthCardConfByChannel(user.getLoginChannel());
            mail.setReward(RewardUtil.toList(conf.getRewards()));
        } else if (paymentType == PaymentType.uraniumcard) {
            UraniumCardConf conf = PaymentConfManager.instance.getUraniumCardConfByChannel(user.getLoginChannel());
            mail.setReward(RewardUtil.toList(conf.getRewards()));
        } else if (paymentType == PaymentType.custom) {
            mail.setReward(RewardUtil.toList(record.getPackageRewards()));
        } else if (paymentType == PaymentType.weekcard) {
            WeekCardConf conf = PaymentConfManager.instance.getWeekCardConfByGid(record.getGid());
            if (conf != null) {
                mail.setReward(RewardUtil.toList(conf.getExtraRewards()));
                mail.setWeekCardType(conf.getType());
            }
        }
        else if (paymentType == PaymentType.fadeCard) {
            FadeCardConf conf = PaymentConfManager.instance.getFadeCardConfByGid(record.getGid());
            if (conf != null) {
                mail.setReward(RewardUtil.toList(conf.getRewards()));
                mail.setWeekCardType(conf.getType());
            }
        } else if (paymentType == PaymentType.titanActive) {
            TitanActivePaymentConf conf = PaymentConfManager.instance.getTitanActivePaymentConfByGid(record.getGid());
            if (conf != null) {
                mail.setReward(RewardUtil.toList(conf.getRewards()));
            }
        } else if (paymentType == PaymentType.aozCoin) {
            List<Reward> rwds = Lists.newArrayList();
            rwds.add(new Reward(GlobalType.aozCoin.id(), 0, record.getAozCoins()));
            if (record.getFreeAOZCoin() > 0) {
                rwds.add(new Reward(GlobalType.freeAozCoin.id(), 0, record.getFreeAOZCoin()));
            }
            mail.setReward(RewardUtil.toList(rwds));
        } else if (paymentType == PaymentType.aozCoinEx) {
            List<Reward> rwds = Lists.newArrayList();
            if (record.getAozCoins() > 0) {
                rwds.add(new Reward(GlobalType.aozCoin.id(), 0, record.getAozCoins()));
            }
            if (record.getFreeAOZCoin() > 0) {
                rwds.add(new Reward(GlobalType.freeAozCoin.id(), 0, record.getFreeAOZCoin()));
            }
            if (record.getGmAOZCoin() > 0) {
                rwds.add(new Reward(GlobalType.gmAozCoin.id(), 0, record.getGmAOZCoin()));
            }
            if (record.getPackageRewards() != null && record.getPackageRewards().size() > 0) {
                rwds.addAll(record.getPackageRewards());
            }
            mail.setReward(RewardUtil.toList(rwds));
        } else if (paymentType == PaymentType.valleyWar) {
            ValleyWarPaymentConf conf = PaymentConfManager.instance.getValleyWarPaymentConfByGid(record.getGid());
            if (conf != null) {
                List<Reward> rwds = Lists.newArrayList(conf.getRewards());
                rwds.add(new Reward(GlobalType.ValleyWarShopCoin.id(), conf.getCoin()));
                mail.setReward(RewardUtil.toList(rwds));
            }
        } else if (paymentType == PaymentType.threeKingdomWar) {
            TkWarPaymentConf conf = PaymentConfManager.instance.getTkWarPaymentConfByGid(record.getGid());
            if (conf != null) {
                List<Reward> rwds = Lists.newArrayList(conf.getRewards());
                rwds.add(new Reward(GlobalType.tkWarShopCoin.id(), conf.getCoin()));
                mail.setReward(RewardUtil.toList(rwds));
            }
        }  else if (paymentType == PaymentType.tkHuntTreasure) {
            TkHuntTreasurePaymentConf conf = PaymentConfManager.instance.getTkHuntTreasurePaymentConfByGid(record.getGid());
            if (conf != null) {
                List<Reward> rwds = Lists.newArrayList(conf.getRewards());
                //rwds.add(new Reward(GlobalType.tkHuntTreasureKey.id(), ));
                mail.setReward(RewardUtil.toList(rwds));
            }
        }else if (paymentType == PaymentType.groupPurchasingAlliance) {
            GroupPurchasingAlliancePaymentConf conf = PaymentConfManager.instance.getGroupPurchasingAlliancePaymentConfByGid(record.getGid());
            if (conf != null) {
                mail.setReward(RewardUtil.toList(conf.getRewards()));
            }
        } else if (paymentType == PaymentType.groupPurchasingServer) {
            GroupPurchasingServerPaymentConf conf = PaymentConfManager.instance.getGroupPurchasingServerPaymentConfByGid(record.getGid());
            if (conf != null) {
                mail.setReward(RewardUtil.toList(conf.getRewards()));
            }
        } else if (paymentType == PaymentType.catchFishFood) {
            CatchFishFoodPayConf conf = PaymentConfManager.instance.getCatchFishFoodPayConfByGid(record.getGid());
            if (conf != null) {
                mail.setReward(RewardUtil.toList(Lists.newArrayList(new Reward(GlobalType.itemCatchFishFood.id(), conf.getFishFoodNum()))));
            }
        } else if (paymentType == PaymentType.buildActivity) {
            ConstructPayConf conf = PaymentConfManager.instance.getConstructPayConfGidMap().get(record.getGid());
            if (conf != null) {
                mail.setReward(RewardUtil.toList(Lists.newArrayList(new Reward(GlobalType.buildActivityCoin.id(), conf.getCoin()))));
            }
        } else if (paymentType == PaymentType.stWarHospital) {
            STWarHospitalPayConf conf = PaymentConfManager.instance.getSTWarHospitalPayConfGidMap().get(record.getGid());
            if (conf != null) {
                mail.setReward(RewardUtil.toList(Lists.newArrayList(new Reward(GlobalType.spaceWarHospitalItem.id(), conf.getCoin()))));
            }
        } else if (paymentType == PaymentType.monopoly) {
            MonopolyPayConf conf = PaymentConfManager.instance.getMonopolyPayConfGidMap().get(record.getGid());
            if (conf != null) {
                mail.setReward(RewardUtil.toList(conf.getRewards()));
            }
        } else if (paymentType == PaymentType.collectHero) {
            CollectHeroPayConf conf = PaymentConfManager.instance.getCollectHeroPayConf(record.getGid());
            if (conf != null) {
                mail.setReward(RewardUtil.toList(conf.getRewards()));
            }
        } else if (paymentType == PaymentType.royalWar) {
            RoyalWarPayConf conf = PaymentConfManager.instance.getRoyalWarPaymentConfByGid(record.getGid());
            if (conf != null) {
                List<Reward> rwds = Lists.newArrayList(conf.getRewards());
                rwds.add(new Reward(GlobalType.itemRWCoin.id(), conf.getCoin()));
                mail.setReward(RewardUtil.toList(rwds));
            }
        } else if (paymentType == PaymentType.inCityWar) {
            InCityWarPayConf conf = PaymentConfManager.instance.getInCityWarPayConfGidMap().get(record.getGid());
            if (conf != null) {
                mail.setReward(RewardUtil.toList(conf.getRewards()));
            }
        } else if (paymentType == PaymentType.luckyDraw) {
            LuckyDrawPayConf conf = PaymentConfManager.instance.getLuckyDrawPayConfGidMap().get(record.getGid());
            if (conf != null) {
                mail.setReward(RewardUtil.toList(Lists.newArrayList(new Reward(GlobalType.itemLuckyDraw.id(), conf.getNum()))));
            }
        } else if (paymentType == PaymentType.unrivaledTalent) {
            UnrivaledTalentPayConf conf = PaymentConfManager.instance.getUnrivaledTalentPayConfGidMap().get(record.getGid());
            if (conf != null) {
                mail.setReward(RewardUtil.toList(Lists.newArrayList(new Reward(conf.getTalentId(), 1))));
            }
        } else if (paymentType == PaymentType.fifthAnniversaryGiveFlower) {
            FifthAnniversaryGiveFlowerPayConf conf = PaymentConfManager.instance.getFifthAnniversaryGiveFlowerPayConf(record.getGid());
            if (conf != null) {
                List<Reward> rewards = conf.getRewards();
                rewards.addAll(conf.getSpecialRewards());
                mail.setReward(RewardUtil.toList(rewards));
            }
        } else if (paymentType == PaymentType.heroLottery) {
            HeroLotteryPayConf conf = PaymentConfManager.instance.getHeroLotteryPayConf(record.getGid());
            if (conf != null) {
                mail.setReward(RewardUtil.toList(Lists.newArrayList(new Reward(GlobalType.itemHeroLotteryCoin, conf.getCoin()))));
            }
        } else if (paymentType == PaymentType.fifthAnniversaryBp) {
            SignBattlePassPayConf conf = PaymentConfManager.instance.getSignBattlePassPayConf(record.getGid());
            if (conf != null) {
                mail.setReward(RewardUtil.toList(conf.getRewards()));
            }
        } else if (paymentType == PaymentType.survivalWar) {
            SurvivalWarPayConf conf = PaymentConfManager.instance.getSurvivalWarPaymentConfByGid(record.getGid());
            if (conf != null) {
                List<Reward> rewards = Lists.newArrayList(conf.getRewards());
                rewards.add(new Reward(GlobalType.survivalCoupons.id(), conf.getCoin()));
                mail.setReward(RewardUtil.toList(rewards));
            }
        } else if (paymentType == PaymentType.unrivaledMonthly) {
            UnrivaledMonthlyPayConf conf = PaymentConfManager.instance.getUnrivaledMonthlyPayConf(record.getGid());
            if (conf != null) {
                List<Reward> rewards = Lists.newArrayList(conf.getRewards());
                rewards.add(new Reward(GlobalType.itemUnrialedMonthlyCoin.id(), conf.getCoin()));
                mail.setReward(RewardUtil.toList(rewards));
            }
        } else if (paymentType == PaymentType.webPayPack) {
            WebGiftPayConf payConf = PaymentConfManager.instance.getWebGiftPayConfMap().get(record.getGid());
            if (payConf != null) {
                List<Reward> rewards = Lists.newArrayList(payConf.getRewards());
                if (payConf.getFreeflame() > 0) {
                    rewards.add(new Reward(GlobalType.freeAozCoin.id(), 0, payConf.getFreeflame()));
                }
                mail.setReward(RewardUtil.toList(rewards));
            }
        } else if (paymentType == PaymentType.expeditionPrepare) {
            ExpeditionWarPreparePaymentConf conf = PaymentConfManager.instance.getExpeditionWarPreparePayConf(record.getGid());
            if (conf != null) {
                List<Reward> rewards = Lists.newArrayList(conf.getRewards());
                mail.setReward(RewardUtil.toList(rewards));
            }
        }

        MailService.instance.createNewMail(mail);
    }

    public static void sendAllianceGroupMailCreate(AllianceGroup group) {
        for (long member : group.getMembers()) {
            GroupChatMail mail = new GroupChatMail();
            mail.setAllianceId(group.getAllianceId());
            mail.setReceiver(member);
            mail.setUserId(member);
            mail.setMailType(MailType.GroupChat);
            mail.setGroupId(group.getId());
            mail.setMembers(group.getMembers());
            mail.setCreateUser(group.getCreateUser());

            MailService.instance.createNewMail(mail);

            CommonResponse.getUpdate(member).groups = AllianceGroupService.instance.getJoinedGroupList(member);
        }
    }

    public static List<Long> findForceCNUsers(UserInfo sender, Collection<Long> members) {
        List<Long> result = new ArrayList<>();
        if (sender.getLanguage() != GameLanguage.zh_CN
                && (SystemConfigService.instance.isForceForbiddenCN() || SystemConfigService.instance.isForceTranslateCN())) {
            for (long member : members) {
                GameLanguage receiverLan = WorldUserManager.getInstance().getLanguage(member);
                if (receiverLan == GameLanguage.zh_CN) {
                    result.add(member);
                }
            }
        }
        return result;
    }

    public static void createAllianceGroupMailChat(UserInfo sender, long receiverId, AllianceGroup group, MailText text, long atUserId) {
        GroupChatMail mail = new GroupChatMail();
        mail.setSender(sender.getId());
        mail.setAllianceId(group.getAllianceId());
        mail.setReceiver(receiverId);
        mail.setUserId(receiverId);
        mail.setMailType(MailType.GroupChat);
        mail.setContent(text.getId());
        mail.setGroupId(group.getId());
        mail.setAtUserId(atUserId);
        MailService.instance.createNewMail(mail);
    }
    
    public static void createAllianceGroupMailEmoji(UserInfo sender, long receiverId, AllianceGroup group, int emoji) {
        GroupChatMail mail = new GroupChatMail();
        mail.setSender(sender.getId());
        mail.setAllianceId(group.getAllianceId());
        mail.setReceiver(receiverId);
        mail.setUserId(receiverId);
        mail.setMailType(MailType.GroupChat);
        mail.setGroupId(group.getId());
        mail.setEmojiGid(emoji);
        MailService.instance.createNewMail(mail);
    }
    
    public static void sendAllianceGroupMailEmoji(AllianceGroup group, UserInfo sender, int emoji) {
        List<Long> forceCNUsers = findForceCNUsers(sender, group.getMembers());
        for (long member : group.getMembers()) {
            if (forceCNUsers.contains(member)) {
                continue;
            }
            createAllianceGroupMailEmoji(sender, member, group, emoji);
        }
    }

    public static void sendAllianceGroupMailChat(AllianceGroup group, String text, UserInfo sender, long atUserId) {
        Assertion.isTrue(text.length() <= 10000, RPCErrorType.ErrorDataError, "alliance group mail too long");
        MailText mailText = TextService.instance.createMailText(MailTextType.Content, sender.getLanguage(), text);

        List<Long> forceCNUsers = findForceCNUsers(sender, group.getMembers());
        
        for (long member : group.getMembers()) {
            if (forceCNUsers.contains(member)) {
                continue;
            }
            createAllianceGroupMailChat(sender, member, group, mailText, atUserId);
        }

        if (forceCNUsers.size() > 0 && !SystemConfigService.instance.isForceForbiddenCN() && SystemConfigService.instance.isForceTranslateCN()) {
            RequestContext.addOutLinkEvent(new ForceTranslateAllianceGroupMail(group, forceCNUsers, text, sender, atUserId));
        }
    }


    public static void sendAllianceGroupMailLeave(AllianceGroup group, long leaveUser) {
        Set<Long> members = Sets.newHashSet();
        members.add(leaveUser);
        members.addAll(group.getMembers());
        for (long member : members) {
            GroupChatMail groupMail = new GroupChatMail();
            groupMail.setAllianceId(group.getAllianceId());
            groupMail.setReceiver(member);
            groupMail.setUserId(member);
            groupMail.setMailType(MailType.GroupChat);
            groupMail.setGroupId(group.getId());
            groupMail.setLeaveUser(leaveUser);

            MailService.instance.createNewMail(groupMail);
        }
    }

    public static void sendAllianceBossMail(long userId, long allianceId, int index, List<Integer> rewards, int wave, int score) {
        AllianceBossRankMail mail = new AllianceBossRankMail();
        mail.setUserId(userId);
        mail.setReceiver(userId);
        mail.setMailType(MailType.AllianceBossRank);
        mail.setAllianceId(allianceId);
        mail.setRank(index);
        mail.setReward(rewards);
        mail.setSuccessWave(wave);
        mail.setScore(score);
        MailService.instance.createRewardMail(mail);
    }

    public static void sendAllianceBossUserRankMail(long userId, int index, List<Integer> rewards) {
        AllianceBossUserRankMail mail = new AllianceBossUserRankMail();
        mail.setUserId(userId);
        mail.setReceiver(userId);
        mail.setMailType(MailType.AllianceBossUserRank);
        mail.setRank(index);
        mail.setReward(rewards);
        MailService.instance.createRewardMail(mail);
    }

    public static void sendAllianceGroupMailJoin(AllianceGroup group, long createUser, List<Long> joinUsers) {
        for (long member : group.getMembers()) {
            GroupChatMail groupMail = new GroupChatMail();
            groupMail.setAllianceId(group.getAllianceId());
            groupMail.setReceiver(member);
            groupMail.setUserId(member);
            groupMail.setMailType(MailType.GroupChat);
            groupMail.setGroupId(group.getId());
            groupMail.setJoinUser(joinUsers);
            groupMail.setCreateUser(createUser);

            MailService.instance.createNewMail(groupMail);
        }
    }

    public static void sendAllianceBossOpen(long allianceId, String openUserName) {
        List<AllianceMember> memberList = AllianceService.instance.getAllianceMembers(allianceId);
        for (AllianceMember mem : memberList) {
            AllianceBossOpenMail mail = new AllianceBossOpenMail();
            mail.setMailType(MailType.AllianceBossOpen);
            mail.setUserId(mem.getUserId());
            mail.markBossOpen();
            mail.setOpenName(openUserName);
            MailService.instance.createNewMail(mail);
        }
    }

    public static void sendAllianceBossUnOpen(long allianceId) {
        List<AllianceMember> memberList = AllianceService.instance.getAllianceMembers(allianceId);
        for (AllianceMember mem : memberList) {
            if (mem.getRank() >= ConstantConfig.alliance_member_rank4) {
                AllianceBossOpenMail mail = new AllianceBossOpenMail();
                mail.setMailType(MailType.AllianceBossOpen);
                mail.setUserId(mem.getUserId());
                mail.markBossUnopen();
                MailService.instance.createNewMail(mail);
            }
        }
    }

    // 需要检查userId 合法性
    // 进攻者为userId 此时allianceId处于boss战
    public static void sendAllianceFlagFightFaided(long userId, long allianceId) {
        if (userId <= 0) {
            return;
        }
        AllianceBossFlagPvpProtectMail mail = new AllianceBossFlagPvpProtectMail();
        mail.setUserId(userId);
        mail.setMailType(MailType.AllianceBossPVPProtected);
        MailService.instance.createNewMail(mail);
    }
    
    public static void sendAllianceHonourBuildingMail(long allianceId, int type, int gid, int duration) {
        List<AllianceMember> members = AllianceService.instance.getAllianceMembers(allianceId);
        for (AllianceMember member : members) {
            if (member.getRank() >= ConstantConfig.alliance_member_rank4) {
                AllianceHonourBuildingMail mail = new AllianceHonourBuildingMail();
                mail.setReceiver(member.getUserId());
                mail.setUserId(member.getUserId());
                mail.setMailType(MailType.AllianceHonourBuilding);
                mail.setAllianceId(allianceId);
                mail.setGid(gid);
                mail.setTextType(type);
                mail.setDuration(duration);
                MailService.instance.createNewMail(mail);
            }
        }
    }

    public static void sendAllianceBuildingConstruct(AllianceBuildingInfo build) {
        List<AllianceMember> members = AllianceService.instance.getAllianceMembers(build.getAllianceId());
        for (AllianceMember member : members) {
            AllianceBuildingConstructMail mail = new AllianceBuildingConstructMail();
            mail.setReceiver(member.getUserId());
            mail.setUserId(member.getUserId());
            mail.setMailType(MailType.AllianceBuildingConstruct);
            mail.setAllianceId(build.getAllianceId());
            mail.setNodeId(build.getNodeId());
            mail.setGid(build.getGid());
            mail.setLevel(build.getLevel());

            MailService.instance.createNewMail(mail);
        }
    }

    public static void sendAllianceBossMail(MapNode mapNode, boolean isDefenceWin, List<TroopInfo> troops, Map<Long, Integer> powerLoseMap, Map<Long, Integer> totalPowerMap,
            BattleReport battleReport, Map<Long, Map<Integer, Integer>> survivedSoldierMap, Map<Long, Map<Integer, Integer>> woundedSoliderMap, Map<Long, Map<Integer, Integer>> deathSoliderMap,
            Map<Long, long[]> killSoliderMap, AllianceBossNpcInfo npcInfo, Map<Long, PvpUser> defenderMap, BattleResult battleResult) {

        int monsterLevel = npcInfo.getLevel();
        int gid = npcInfo.getGid();
        int x = mapNode.x();
        int y = mapNode.y();

        for (TroopInfo troop : troops) {
            long userId = troop.getUserId();
            if (userId == UserInfo.NO_USER || userId == UserInfo.NPC_USER)
                continue;

            AllianceBossPveMail mail = new AllianceBossPveMail();
            fillCommonData(mail, userId, MailType.AllianceBossPve);
            // 增加进攻波次（第几波刷新的怪物）； 造成伤害（对怪物造成的伤害）； 获得积分（本轮总分和本次得分）
            mail.setWave(npcInfo.getWave());
            long[] damageArr = killSoliderMap.get(userId);
            long dps = 0;
            long score = 0;
            long totalScore = 0;
            if (damageArr != null) {
                dps = damageArr[0];
                score = damageArr[1];
                totalScore = damageArr[2];
            }

            mail.setDps(dps);
            mail.setScore((int) (score));
            mail.setTotalScore((int) (totalScore));
            mail.setWin(isDefenceWin);

            mail.setPlayBackId(battleReport == null ? BattleReport.NO_REPORT : battleReport.getId());

            mail.setDeathSolider(sumWarriorMap(deathSoliderMap, userId));
            mail.setWoundedSolider(sumWarriorMap(woundedSoliderMap, userId));
            mail.setSurvivalSolider(sumWarriorMap(survivedSoldierMap, userId));

            if (totalPowerMap.containsKey(userId))
                mail.setTotalPower(totalPowerMap.get(userId));

            if (powerLoseMap.containsKey(userId))
                mail.setLosePower(powerLoseMap.get(userId));

            mail.setLocGid(gid);
            mail.setServerId(ConstantConfig.server_id);
            mail.setLocX(x);
            mail.setLocY(y);

            mail.setLocLevel(monsterLevel);

            int nodeLeftSolider = sumWarriorMap(woundedSoliderMap, UserInfo.NPC_USER) + sumWarriorMap(survivedSoldierMap, UserInfo.NPC_USER);
            mail.setNodeLeftSolider(nodeLeftSolider);// NPC剩余士兵

            mail.setNodeLoss(sumWarriorMap(deathSoliderMap, UserInfo.NPC_USER));// NPC损失士兵
            mail.setVisitSuccess(true);
            mail.setMonsterLevel(monsterLevel);
            mail.setAttackerTechData(BattleService.instance.getBattleTechsFromBattleResult(battleResult, userId));
            mail.setBossGid(npcInfo.getGid());
            mail.setDefencers(defenderMap);

            MailService.instance.createNewMail(mail);

        }
    }

    public static void sendInviteeLevelRewardMail(long userId, String invitorName, List<Integer> reward, int level, int inviterServerId) {
        InviteeLevelRewardMail mail = new InviteeLevelRewardMail();
        mail.setUserId(userId);
        mail.setInviterName(invitorName);
        mail.setLevel(level);
        mail.setReward(reward);
        mail.setMailType(MailType.InviteeLevelReward);
        mail.setInviterServerId(inviterServerId);
        mail.setPay(PaymentService.instance.hasPaid(userId));
        MailService.instance.createRewardMail(mail);
    }

    public static void sendAllianceBossUserScoreReward(UserAllianceBoss userBoss, AllianceBossState st, AllianceBossCloseType closeType) {
        List<Reward> scoreRewards = AllianceBossConfManager.instance.getUserBossScoreReward(userBoss.getScore());
        if (scoreRewards == null) {
            return;
        }
        AllianceBossUserScoreMail scoreMail = new AllianceBossUserScoreMail();
        scoreMail.setAllianceId(st.getAllianceId());
        scoreMail.setMailType(MailType.AllianceBossUserScore);
        scoreMail.setReceiver(userBoss.getUserId());
        scoreMail.setUserId(userBoss.getUserId());
        scoreMail.setReward(RewardUtil.toList(scoreRewards));
        scoreMail.setScore(userBoss.getScore());
        scoreMail.setWave(st.getCurrentWave());
        scoreMail.setAllianceScore(st.getScore());
        scoreMail.setCloseType(closeType.id());
        MailService.instance.createRewardMail(scoreMail);
    }

    public static void sendAllianceBossMainCityDestoy(long allianceId) {
        List<AllianceMember> memberList = AllianceService.instance.getAllianceMembers(allianceId);
        for (AllianceMember mem : memberList) {
            AllianceBossOpenMail mail = new AllianceBossOpenMail();
            mail.setMailType(MailType.AllianceBossOpen);
            mail.setUserId(mem.getUserId());
            mail.markBossMainCityDestroy();
            MailService.instance.createNewMail(mail);
        }
    }

    public static void sendActivityBossKillMailByUser(List<Reward> killedRewards, long userId, boolean hasAlliance, int monsterGid) {
        ActivityMonsterKilledMail mail = new ActivityMonsterKilledMail();
        fillCommonData(mail, userId, MailType.ActivityMonsterKilled);
        mail.setReward(RewardUtil.toList(killedRewards));
        mail.setHasAlliance(hasAlliance);
        mail.setMonsterGid(monsterGid);
        MailService.instance.createRewardMail(mail);
    }

    public static void sendActivityBossScoreMail(long userId, long damageScore, long hp, long persent, int gid, int level, BattleResult battleResult, List<Reward> rewards, long leftHp, long bossTotalHp) {
        ActivityMonsterMail mail = new ActivityMonsterMail();
        fillCommonData(mail, userId, MailType.ActivityMonsterScore);
        int x = battleResult.mapNode.x();
        int y = battleResult.mapNode.y();
        mail.setBossLeftHp(leftHp);
        mail.setBossTotalHp(bossTotalHp);
        mail.setDeathSolider(sumWarriorMap(battleResult.deathSoliderMap, userId));
        mail.setWoundedSolider(sumWarriorMap(battleResult.woundedSoliderMap, userId));
        mail.setSurvivalSolider(sumWarriorMap(battleResult.survivedSoldierMap, userId));
        mail.setKillSolider(sumWarriorMap(battleResult.killSoliderMap, userId));

        if (battleResult.powerBeforeBattleMap.containsKey(userId)) {
            mail.setTotalPower(battleResult.powerBeforeBattleMap.get(userId));
        }

        if (battleResult.powerLoseMap.containsKey(userId)) {
            mail.setLosePower(battleResult.powerLoseMap.get(userId));
        }

        mail.setLocGid(gid);
        mail.setServerId(ConstantConfig.server_id);
        mail.setLocX(x);
        mail.setLocY(y);
        mail.setMonsterLevel(level);

        mail.setDps(damageScore);
        mail.setDamagePersent(persent);
        long playBackId = battleResult.battleReport == null ? BattleReport.NO_REPORT : battleResult.battleReport.getId();
        mail.setPlayBackId(playBackId);
        mail.setReceiver(userId);
        mail.setSendTime(Time.nowInt());
        mail.setUserId(userId);
        mail.setWin(battleResult.isAttackerWin);
        if (rewards != null && rewards.size() > 0) {
            mail.setReward(RewardUtil.toList(rewards));
            MailService.instance.createRewardMail(mail);
        } else {
            MailService.instance.createNewMail(mail);
        }
    }

    public static void sendUserChannelBindReward(long userId) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        UserBindChannelMail mail = new UserBindChannelMail();
        mail.setUserId(user.getId());
        mail.setMailType(MailType.UserChannelBindReward);
        List<Reward> list = new ArrayList<Reward>();
        list.add(new Reward(GlobalType.freeMojo, GlobalConf.instance.getBindChannelMojoReward()));
        mail.setReward(RewardUtil.toList(list));
        mail.setReceiver(user.getId());
        mail.setSendTime(Time.nowInt());
        MailService.instance.createRewardMail(mail);
    }
    
    public static void sendUserChannelDoubleBindReward(long userId) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        UserBindChannelMail mail = new UserBindChannelMail();
        mail.setUserId(user.getId());
        mail.setMailType(MailType.UserChannelBindReward);
        List<Reward> list = new ArrayList<Reward>();
        list.add(new Reward(GlobalType.freeMojo, GlobalConf.instance.getBindChannelMojoReward2()));
        mail.setReward(RewardUtil.toList(list));
        mail.setReceiver(user.getId());
        mail.setSendTime(Time.nowInt());
        MailService.instance.createRewardMail(mail);
    }

    public static void sendAlliBattleStartMail(long userId) {
        CrossWarStartMail mail = new CrossWarStartMail();
        mail.setReceiver(userId);
        mail.setUserId(userId);
        mail.setMailType(MailType.CrossWarStart);

        MailService.instance.createNewMail(mail);
    }

    public static void sendCreateAllianceFlagMail(AllianceBuildingInfo build, long userId) {
        UserInfo creator = AccountService.instance.getUserInfo(userId);
        List<AllianceMember> members = AllianceService.instance.getAllianceMembers(build.getAllianceId());
        for (AllianceMember member : members) {
            CreateAllianceFlagMail mail = new CreateAllianceFlagMail();
            mail.setReceiver(member.getUserId());
            mail.setUserId(member.getUserId());
            mail.setMailType(MailType.AllianceFlagCreate);
            mail.setAllianceId(build.getAllianceId());
            mail.setNodeId(build.getNodeId());
            mail.setGid(build.getGid());
            mail.setLevel(build.getLevel());
            mail.setCreatorId(creator.getId());

            MailService.instance.createNewMail(mail);
        }
    }

    public static void sendVisitNPCMail(long userId, long visitor, HalloweenNode node, List<Reward> rewards) {
        VisitNpcMail mail = new VisitNpcMail();
        fillCommonData(mail, userId, MailType.VisitNpc);
        mail.setNodeId(node.getId());
        mail.setVisitor(visitor);
        mail.setGid(node.getGid());
        MapBuildingConf conf = MapBuildingConfManager.getInstance().getMapBuildingConf(node.getGid(), node.getLevel());
        if (conf != null) {
            mail.setRes(conf.getRes());
        }
        mail.setLevel(node.getLevel());

        if (rewards.size() > 0) {
            mail.setReward(RewardUtil.toList(rewards));
            MailService.instance.createRewardMail(mail);
        } else {
            MailService.instance.createNewMail(mail);
        }
    }

    public static void sendUserRecallUndeadMail(UserInfo user, Map<Integer, Integer> soldierMap) {
        RecallUndeadMail mail = new RecallUndeadMail();
        fillCommonData(mail, user.getId(), MailType.RecallUndeads);
        List<Reward> list = new ArrayList<Reward>();
        for (Entry<Integer, Integer> entry : soldierMap.entrySet()) {
            list.add(new Reward(entry.getKey(), entry.getValue()));
        }
        mail.setReward(RewardUtil.toList(list));
        MailService.instance.createNewMail(mail);
    }

    public static void sendSoldierToUndeadMail(UserInfo user, Map<Integer, Integer> soldierMap) {
        SoldierToUndeadMail mail = new SoldierToUndeadMail();
        fillCommonData(mail, user.getId(), MailType.SoldierToUndead);
        List<Reward> list = new ArrayList<Reward>();
        for (Entry<Integer, Integer> entry : soldierMap.entrySet()) {
            list.add(new Reward(entry.getKey(), entry.getValue()));
        }
        mail.setReward(RewardUtil.toList(list));
        MailService.instance.createNewMail(mail);
    }

    public static void sendRandomTaskMail(UserInfo user, boolean isAlliFinish, List<Reward> rewards) {
        if (rewards == null || rewards.size() == 0)
            return;
        RandomTaskMail mail = new RandomTaskMail();
        fillCommonData(mail, user.getId(), MailType.RandomTask);
        mail.setAllFinished(isAlliFinish);
        mail.setReward(RewardUtil.toList(rewards));
        MailService.instance.createRewardMail(mail);
    }

    public static void sendAttackNpc6Mail(MapNode mapNode, BattleResult battleResult, List<Reward> rewards, int chapterGid) {
        if (mapNode.isNpc6() || mapNode.isPveChapterNode()) {
            for (TroopInfo troop : battleResult.troops) {
                long userId = troop.getUserId();
                if (userId == UserInfo.NO_USER || userId == UserInfo.NPC_USER)
                    continue;
                if (rewards.size() > 0) {
                    UserInfo user = AccountService.instance.getUserInfo(userId);
                    RewardService.getInstance().giveRewards(user, rewards);
                }
                PveMail mail = new PveMail();
                fillCommonData(mail, userId, MailType.Pve);
                mail.setWin(battleResult.isAttackerWin);
                mail.setReward(RewardUtil.toList(rewards));

                mail.setPlayBackId(battleResult.battleReport == null ? BattleReport.NO_REPORT : battleResult.battleReport.getId());

                mail.setDeathSolider(sumWarriorMap(battleResult.deathSoliderMap, userId));
                mail.setWoundedSolider(sumWarriorMap(battleResult.woundedSoliderMap, userId));
                mail.setKillSolider(sumWarriorMap(battleResult.killSoliderMap, userId));
                mail.setSurvivalSolider(sumWarriorMap(battleResult.survivedSoldierMap, userId));

                if (battleResult.powerBeforeBattleMap.containsKey(userId))
                    mail.setTotalPower(battleResult.powerBeforeBattleMap.get(userId));

                if (battleResult.powerLoseMap.containsKey(userId))
                    mail.setLosePower(battleResult.powerLoseMap.get(userId));

                mail.setLocGid(mapNode.getGid());
                mail.setServerId(ConstantConfig.server_id);
                mail.setLocX(mapNode.x());
                mail.setLocY(mapNode.y());
                mail.setLocLevel(mapNode.getLevel());

                int nodeLeftSolider = sumWarriorMap(battleResult.woundedSoliderMap, UserInfo.NPC_USER) + sumWarriorMap(battleResult.survivedSoldierMap, UserInfo.NPC_USER);
                mail.setNodeLeftSolider(nodeLeftSolider);// NPC剩余士兵

                mail.setNodeLoss(sumWarriorMap(battleResult.deathSoliderMap, UserInfo.NPC_USER));// NPC损失士兵
                mail.setVisitSuccess(true);
                mail.setAttackerTechData(BattleService.instance.getBattleTechsFromBattleResult(battleResult, userId));
                mail.setPveChapterGid(chapterGid);

                MailService.instance.createNewMail(mail);
            }
        }
    }

    public static void sendAttackWorldBossMail(MapNode mapNode, BattleResult battleResult, List<Reward> rewards, long damage,
            long activityId, int activityNum) {
        if (mapNode.isWorldBoss()) {
            for (TroopInfo troop : battleResult.troops) {
                long userId = troop.getUserId();
                if (userId == UserInfo.NO_USER || userId == UserInfo.NPC_USER)
                    continue;
                if (rewards.size() > 0) {
                    UserInfo user = AccountService.instance.getUserInfo(userId);
                    RewardService.getInstance().giveRewards(user, rewards);
                }
                PveWorldBossMail mail = new PveWorldBossMail();
                fillCommonData(mail, userId, MailType.PveWorldBoss);
                mail.setReward(RewardUtil.toList(rewards));

                mail.setPlayBackId(battleResult.battleReport == null ? BattleReport.NO_REPORT : battleResult.battleReport.getId());

                mail.setDeathSolider(sumWarriorMap(battleResult.deathSoliderMap, userId));
                mail.setWoundedSolider(sumWarriorMap(battleResult.woundedSoliderMap, userId));
                mail.setKillSolider(sumWarriorMap(battleResult.killSoliderMap, userId));
                mail.setSurvivalSolider(sumWarriorMap(battleResult.survivedSoldierMap, userId));

                if (battleResult.powerBeforeBattleMap.containsKey(userId))
                    mail.setTotalPower(battleResult.powerBeforeBattleMap.get(userId));

                if (battleResult.powerLoseMap.containsKey(userId))
                    mail.setLosePower(battleResult.powerLoseMap.get(userId));

                mail.setLocGid(mapNode.getGid());
                mail.setServerId(ConstantConfig.server_id);
                mail.setLocX(mapNode.x());
                mail.setLocY(mapNode.y());
                mail.setLocLevel(mapNode.getLevel());

                mail.setAttackerTechData(BattleService.instance.getBattleTechsFromBattleResult(battleResult, userId));
                mail.setActivityId(activityId);
                mail.setActivityNum(activityNum);
                mail.setDamage(damage);
                MailService.instance.createNewMail(mail);
            }
        }
    }

    public static void sendAttackRemKillSuccessMail(NpcNode npcNode, Npc4TroopData totalTroopData, Map<Long, Npc4TroopData> userDatas,
            List<Npc4TroopData> levelDatas, long userId, int attackRemGid, int attackRemLevel,
            boolean attackRemWin, List<Reward> rewards, int xp, long playBackId) {
        Npc4SuccessMail mail = new Npc4SuccessMail();
        mail.setUserId(userId);
        mail.setReceiver(userId);
        mail.setMailType(MailType.Npc4Success);
        mail.setReward(RewardUtil.toList(rewards));
        mail.setNodeId(npcNode.getId());
        mail.setTotalData(totalTroopData);
        if (userDatas.containsKey(userId)) {
            mail.setSelfData(userDatas.get(userId));
        }
        mail.setLevelData(levelDatas);
        mail.setAttackType(0);
        mail.setAttackRemGid(attackRemGid);
        mail.setAttackRemLevel(attackRemLevel);
        mail.setAttackRemWin(attackRemWin);
        mail.setXp(xp);
        mail.setPlayBackId(playBackId);
        MailService.instance.createNewMail(mail);
    }

    public static void sendShareLinkMail(UserInfo user) {
        ShareLinkMail mail = new ShareLinkMail();
        fillCommonData(mail, user.getId(), MailType.ShareLink);
        mail.setReward(RewardUtil.toList(GlobalConf.instance.getShareLinkRewards()));
        MailService.instance.createRewardMail(mail);
    }

    public static void sendVisitFbMail(long userId, int cityLevel) {
        if (cityLevel != GlobalConf.instance.getVisitFbLevel())
            return;
        VisitFbMail mail = new VisitFbMail();
        fillCommonData(mail, userId, MailType.VisitFb);
        MailService.instance.createNewMail(mail);
    }

    private static PvpUser getTargetInfo(MapNode mapNode) {
        if (mapNode.isAllianceNode()) {
            AllianceInfo alliance = AllianceService.instance.getAllianceInfo(((AllianceMapNode) mapNode).getAllianceId());
            PvpUser targetInfo = new PvpUser();
            targetInfo.setAllianceId(alliance.getId());
            targetInfo.setAllianceFullName(alliance.getName());
            targetInfo.setAllianceShortName(alliance.getShortName());
            targetInfo.setAllianceFlag(alliance.getApproveAllianceFlag());
            return targetInfo;
        } else if (mapNode.isTreasureNode() || mapNode.isSuperResourceNode() || mapNode.isResourceNode()) {
            long firstDefencer = mapNode.getFirstDefenceUser();
            if (firstDefencer > 0) {
                WorldUser firstDefendUser = WorldUserManager.getInstance().getUserRead(firstDefencer);
                if (firstDefendUser != null) {
                    AllianceInfo alliance = AllianceService.instance.getAllianceInfo(firstDefendUser.getAllianceId());
                    if (alliance != null) {
                        PvpUser targetInfo = new PvpUser();
                        targetInfo.setUserId(firstDefendUser.getId());
                        targetInfo.setUserName(firstDefendUser.getName());
                        targetInfo.setUserCusIcon(firstDefendUser.getCustomIcon());
                        targetInfo.setUserSysIcon(firstDefendUser.getSystemIcon());
                        targetInfo.setAllianceId(alliance.getId());
                        targetInfo.setAllianceFullName(alliance.getName());
                        targetInfo.setAllianceShortName(alliance.getShortName());
                        targetInfo.setAllianceFlag(alliance.getApproveAllianceFlag());
                        targetInfo.setIconBox(firstDefendUser.getIconBox());
                        return targetInfo;
                    }
                }
            }
        }
        return null;
    }

    public static void sendBadgeOpenMail(long userId) {
        BadgeOpenMail mail = new BadgeOpenMail();
        mail.setReceiver(userId);
        mail.setUserId(userId);
        mail.setMailType(MailType.BadgeOpen);

        MailService.instance.createNewMail(mail);
    }

    public static void sendAppointmentAndLiftOfficerAllianceMail(long userId, long allianceId, AllianceOfficer officer, boolean isAppointment) {
        AllianceInfo alliance = AllianceService.instance.getAllianceInfo(allianceId);
        AllianceAppointmentAndLiftOfficeMail mail = new AllianceAppointmentAndLiftOfficeMail();
        mail.setUserId(userId);
        mail.setReceiver(userId);
        mail.setMailType(MailType.AllianceAppointmentOffice);
        mail.setOfficerGid(officer.id());
        mail.setAppointment(isAppointment);
        mail.setAllianceId(alliance.getId());
        MailService.instance.createNewMail(mail);

    }

    public static void sendWorldBossRankMail(long userId, long activityId, int num, int rankNumber, List<Reward> rewards, int activityType) {
        WorldBossRankMail mail = new WorldBossRankMail();
        fillCommonData(mail, userId, MailType.WorldBossRankReward);
        mail.setActivityId(activityId);
        mail.setActivityNum(num);
        mail.setReward(RewardUtil.toList(rewards));
        mail.setRank(rankNumber);
        mail.setActivityType(activityType);
        MailService.instance.createRewardMail(mail);
    }

    public static void sendRankIconBoxMail(long userId, int rankType, int rankNumber, int itemGid) {
        RankIconBoxMail mail = new RankIconBoxMail();
        fillCommonData(mail, userId, MailType.RankIconBox);
        mail.setRank(rankNumber);
        mail.setRankType(rankType);
        mail.setGid(itemGid);
        MailService.instance.createNewMail(mail);
    }

    public static void sendArtifactBossAllianceStageRewards(long userId, int fightCount, List<Reward> rewards, long activityId, long bossWeek) {
        ArtifactBossAllianceStageMail mail = new ArtifactBossAllianceStageMail();
        fillCommonData(mail, userId, MailType.ArtifactBossAllianceStage);
        mail.setReward(RewardUtil.toList(rewards));
        mail.setFightCount(fightCount);
        mail.setActivityId(activityId);
        mail.setBossWeek(bossWeek);
        MailService.instance.createRewardMail(mail);
    }

    public static void sendRallyFailed(long userId, int gid) {
        RallyFailedMail mail = new RallyFailedMail();
        fillCommonData(mail, userId, MailType.RallyFailed);
        mail.setGid(gid);
        MailService.instance.createNewMail(mail);
    }
    
    public static void sendAllianceLevelUp(long allianceId, int level) {
        List<AllianceMember> memberList = AllianceService.instance.getAllianceMembers(allianceId);
        for (AllianceMember mem : memberList) {
            AllianceLevelUpMail mail = new AllianceLevelUpMail();
            mail.setMailType(MailType.AllianceLevelUp);
            mail.setUserId(mem.getUserId());
            mail.setLevel(level);
            mail.setMemberMaxCount(AllianceService.instance.getAllianceMemberMaxCount(allianceId));
            MailService.instance.createNewMail(mail);
        }
    }

    /**
     * @param userId
     * @param gid
     * @param rankIndex
     * @param win
     * @param damage
     * @param damageThreshold
     * @param rewards
     */
    public static void sendAllianceDailyBossUserRank(long userId, int gid, int rankIndex, boolean win, int damage, int damageThreshold, List<Reward> rewards) {
        AllianceDailyBossUserRankMail mail = new AllianceDailyBossUserRankMail();
        fillCommonData(mail, userId, MailType.AllianceDailyBossUserRank);
        mail.setGid(gid);
        mail.setRank(rankIndex);
        mail.setWin(win);
        mail.setDamage(damage);
        mail.setDamageThreshold(damageThreshold);
        mail.setReward(RewardUtil.toList(rewards));
        MailService.instance.createRewardMail(mail);
    }
    
    
    /**
     * 城市联盟阶段任务奖励
     */
    public static void sendAllianceStageTaskFinishMail(long allianceId, AllianceTaskType type, int taskid) {
        WorldAlliance alliance = WorldAllianceManager.getInstance().getAllianceRead(allianceId);
        if (alliance == null) {
            LoggerService.error("send allianceStageTask reward failed ! alliance %d not exists", allianceId);
            return;
        }
        AllianceStageTaskConf conf = ConfigManager.getInstance().getAllianceStageTaskConfMap().get(taskid);
        List<Reward> rewards = conf.getTaskRewards();

        List<AllianceMember> members = AllianceService.instance.getAllianceMembers(allianceId);
        for (AllianceMember mem : members) {
            UserInfoExt userInfoExt = AccountExtService.instance.findUserInfoExt(mem.getUserId());
            if(userInfoExt == null || userInfoExt.getAllianceStageTaskFinished().contains(taskid)){
                continue;
            }
            AllianceStageTaskFinishMail mail = new AllianceStageTaskFinishMail();
            mail.setUserId(mem.getUserId());
            mail.setReceiver(mem.getUserId());
            mail.setMailType(MailType.AllianceStageTaskFinish);
            mail.setReward(RewardUtil.toList(rewards));
            mail.setTaskIndex(type.id());
            mail.setTargetNum(conf.getGroupId());
            MailService.instance.createRewardMail(mail);
            
            userInfoExt.addAllianceStageTaskFinished(taskid);
            AccountExtService.instance.update(userInfoExt);
        }
    }

    public static void sendAllianceDailyBossWin(long allianceId, int index, int bossId, long bossHp, List<UserAllianceDailyBoss> userDailyBossList) {
        List<Map<String, String>> rankList = Lists.newArrayList();
        for (UserAllianceDailyBoss userBoss : userDailyBossList) {
            Map<String, String> m = new HashMap<String, String>();
            m.put("u", new Long(userBoss.getUserId()).toString());
            m.put("s", new Long((long) (userBoss.getDamagePercent() * bossHp)).toString());
            WorldUser worldUser = WorldUserManager.getInstance().getUserRead(userBoss.getUserId());
            m.put("n", worldUser.getName());
            rankList.add(m);
        }

        for (AllianceMember member : AllianceService.instance.getAllianceMembers(allianceId)) {
            AllianceDailyBossWinMail mail = new AllianceDailyBossWinMail();
            mail.setUserId(member.getUserId());
            mail.setReceiver(member.getUserId());
            mail.setMailType(MailType.AllianceDailyBossWin);
            mail.setIndex(index);
            mail.setGid(bossId);
            mail.setAllianceId(allianceId);
            mail.setRankData(rankList);
            MailService.instance.createNewMail(mail);
        }
    }

    public static void sendLuckyDrawActivityRankMail(UserInfo user, LuckyDrawActivityConf conf, int currentRank, List<Reward> rewards) {
        ActivityMail mail = new ActivityMail();
        fillCommonData(mail, user.getId(), MailType.ActivityAnno);
        mail.setReward(RewardUtil.toList(rewards));
        mail.setActivityId(conf.getId());
        String title = conf.getBase().getTitle(user.getLanguage());
        String content = conf.getBase().getl10nText(LuckyDrawActivityConf.rankMailContent, user.getLanguage(), title, currentRank);
        if (title != null) {
            MailText titleText = new MailText();
            titleText.setDefaultLan(user.getLanguage());
            titleText.setText(user.getLanguage(), title);
            titleText.setType(MailTextType.Title);
            TextService.instance.create(titleText);
            mail.setTitle(titleText.getId());
        }

        if (content != null) {
            MailText contentText = new MailText();
            contentText.setDefaultLan(user.getLanguage());
            contentText.setText(user.getLanguage(), content);
            contentText.setType(MailTextType.Content);
            TextService.instance.create(contentText);
            mail.setContent(contentText.getId());
        }
        MailService.instance.createRewardMail(mail);
    }

    public static void sendBattlePassExpiredMail(UserInfo user, BattlePassActivityConf conf, List<Reward> rewards) {
        ActivityMail mail = new ActivityMail();
        fillCommonData(mail, user.getId(), MailType.ActivityAnno);
        mail.setReward(RewardUtil.toList(rewards));
        mail.setActivityId(conf.getId());
        String title = conf.getBase().getTitle(user.getLanguage());
        String content = conf.getBase().getl10nText(BattlePassActivityConf.expiredMailContent, user.getLanguage());
        if (title != null) {
            MailText titleText = new MailText();
            titleText.setDefaultLan(user.getLanguage());
            titleText.setText(user.getLanguage(), title);
            titleText.setType(MailTextType.Title);
            TextService.instance.create(titleText);
            mail.setTitle(titleText.getId());
        }

        if (content != null) {
            MailText contentText = new MailText();
            contentText.setDefaultLan(user.getLanguage());
            contentText.setText(user.getLanguage(), content);
            contentText.setType(MailTextType.Content);
            TextService.instance.create(contentText);
            mail.setContent(contentText.getId());
        }
        MailService.instance.createRewardMail(mail);
    }

    public static void sendNewBattlePassExpiredMail(UserInfo user, NewBattlePassActivityConf conf, List<Reward> rewards) {
        ActivityMail mail = new ActivityMail();
        fillCommonData(mail, user.getId(), MailType.ActivityAnno);
        mail.setReward(RewardUtil.toList(rewards));
        mail.setActivityId(conf.getId());
        String title = conf.getBase().getl10nText(NewBattlePassActivityConf.expiredMailTitle, user.getLanguage());
        String content = conf.getBase().getl10nText(NewBattlePassActivityConf.expiredMailContent, user.getLanguage());
        if (title != null) {
            MailText titleText = new MailText();
            titleText.setDefaultLan(user.getLanguage());
            titleText.setText(user.getLanguage(), title);
            titleText.setType(MailTextType.Title);
            TextService.instance.create(titleText);
            mail.setTitle(titleText.getId());
        }

        if (content != null) {
            MailText contentText = new MailText();
            contentText.setDefaultLan(user.getLanguage());
            contentText.setText(user.getLanguage(), content);
            contentText.setType(MailTextType.Content);
            TextService.instance.create(contentText);
            mail.setContent(contentText.getId());
        }
        MailService.instance.createRewardMail(mail);
    }
    public static void sendSlaughterCarnivalActivityRankMail(UserInfo user, SlaughterCarnivalActivityConf conf, int currentRank, List<Reward> rewards) {
        ActivityMail mail = new ActivityMail();
        fillCommonData(mail, user.getId(), MailType.ActivityAnno);
        mail.setReward(RewardUtil.toList(rewards));
        mail.setActivityId(conf.getId());

        String title = conf.getBase().getl10nText(SlaughterCarnivalActivityConf.rankMailTitle, user.getLanguage());
        String content = conf.getBase().getl10nText(SlaughterCarnivalActivityConf.rankMailContent, user.getLanguage(),
                conf.getBase().getTitle(user.getLanguage()), currentRank);
        if (title != null) {
            MailText titleText = new MailText();
            titleText.setDefaultLan(user.getLanguage());
            titleText.setText(user.getLanguage(), title);
            titleText.setType(MailTextType.Title);
            TextService.instance.create(titleText);
            mail.setTitle(titleText.getId());
        }

        if (content != null) {
            MailText contentText = new MailText();
            contentText.setDefaultLan(user.getLanguage());
            contentText.setText(user.getLanguage(), content);
            contentText.setType(MailTextType.Content);
            TextService.instance.create(contentText);
            mail.setContent(contentText.getId());
        }
        MailService.instance.createRewardMail(mail);
    }

    public static void sendSlaughterCarnivalReturnSoldierMail(UserInfo user, SlaughterCarnivalActivityConf conf) {
        ActivityMail mail = new ActivityMail();
        fillCommonData(mail, user.getId(), MailType.ActivityAnno);
        mail.setActivityId(conf.getId());
        String title = conf.getBase().getl10nText(SlaughterCarnivalActivityConf.return_soldier_title, user.getLanguage());
        String content = conf.getBase().getl10nText(SlaughterCarnivalActivityConf.return_soldier_content, user.getLanguage(),
                conf.getBase().getTitle(user.getLanguage()));
        if (title != null) {
            MailText titleText = new MailText();
            titleText.setDefaultLan(user.getLanguage());
            titleText.setText(user.getLanguage(), title);
            titleText.setType(MailTextType.Title);
            TextService.instance.create(titleText);
            mail.setTitle(titleText.getId());
        }

        if (content != null) {
            MailText contentText = new MailText();
            contentText.setDefaultLan(user.getLanguage());
            contentText.setText(user.getLanguage(), content);
            contentText.setType(MailTextType.Content);
            TextService.instance.create(contentText);
            mail.setContent(contentText.getId());
        }
        MailService.instance.createNewMail(mail);
    }

    public static void sendLuckyDrawActivityRemindMail(UserInfo user, LuckyDrawActivityConf conf, int count) {
        ActivityMail mail = new ActivityMail();
        fillCommonData(mail, user.getId(), MailType.ActivityAnno);
        mail.setActivityId(conf.getId());
        String title = conf.getBase().getl10nText(LuckyDrawActivityConf.EXPIRE_REMIND_TITLE, user.getLanguage());
        String content = conf.getBase().getl10nText(LuckyDrawActivityConf.EXPIRE_REMIND_CONTENT, user.getLanguage(), count);
        if (title != null) {
            MailText titleText = new MailText();
            titleText.setDefaultLan(user.getLanguage());
            titleText.setText(user.getLanguage(), title);
            titleText.setType(MailTextType.Title);
            TextService.instance.create(titleText);
            mail.setTitle(titleText.getId());
        }

        if (content != null) {
            MailText contentText = new MailText();
            contentText.setDefaultLan(user.getLanguage());
            contentText.setText(user.getLanguage(), content);
            contentText.setType(MailTextType.Content);
            TextService.instance.create(contentText);
            mail.setContent(contentText.getId());
        }
        mail.setSendTime(conf.getBase().getEndTime() - 24 * 3600);
        MailService.instance.createNewMail(mail);
    }

    public static void sendAccumulatePaymentItemRewardMail(long userId, long activityId, List<Reward> rewards) {
        AccumulatePaymentItemRewardMail mail = new AccumulatePaymentItemRewardMail();
        fillCommonData(mail, userId, MailType.AccumulatePaymentItemReward);
        mail.setReward(RewardUtil.toList(rewards));
        mail.setActivityId(activityId);
        MailService.instance.createRewardMail(mail);
    }
    
    public static void sendEquipDiamondOpen(long userId, List<Reward> rewards) {
        EquipDiamondOpenMail mail = new EquipDiamondOpenMail();
        mail.setUserId(userId);
        mail.setReceiver(userId);
        mail.setMailType(MailType.EquipDiamondOpen);
        mail.setReward(RewardUtil.toList(rewards));

        MailService.instance.createRewardMail(mail);
    }
    
    public static void sendAuctionDealMail(long userId,List<Reward> rewards, int isBuyout,int price){
        AuctionDealMail mail = new AuctionDealMail();
        mail.setUserId(userId);
        mail.setReceiver(userId);
        mail.setMailType(MailType.AuctionDeal);
        mail.setBuyout(isBuyout);
        mail.setDealPrice(price);
        mail.setReward(RewardUtil.toList(rewards));
        
        MailService.instance.createRewardMail(mail);
    }
    
    public static void sendAuctionGoldReturnMail(long userId,List<Reward> rewards,long itemId,int itemGid,int gold,List<Integer> itemRewards){
        AuctionGoldReturnMail mail = new AuctionGoldReturnMail();
        mail.setUserId(userId);
        mail.setReceiver(userId);
        mail.setMailType(MailType.AuctionReturn);
        mail.setItemId(itemId);
        mail.setItemGid(itemGid);
        mail.setGold(gold);
        mail.setReward(RewardUtil.toList(rewards));
        mail.setAuctionReward(itemRewards);
        
        MailService.instance.createRewardMail(mail);
    }

    public static void sendKingdomPresidentPackageMail(UserInfo user) {

        List<Reward> rewards = GlobalConf.instance.getPresidentPackageItem();
        
        UserPresidentPackageMail mail = new UserPresidentPackageMail();
        mail.setUserId(user.getId());
        mail.setReceiver(user.getId());
        mail.setMailType(MailType.PresidentPackage);
        mail.setReward(RewardUtil.toList(RewardUtil.combineById(rewards)));
        
        MailService.instance.createRewardMail(mail);
    }
    
    public static void sendUserDecorateChrisTreeRankMail(UserInfo user, DecorateChrisTreeActivityConf conf, int currentRank, List<Reward> rewards) {
        ActivityMail mail = new ActivityMail();
        fillCommonData(mail, user.getId(), MailType.ActivityAnno);
        mail.setReward(RewardUtil.toList(rewards));
        mail.setActivityId(conf.getId());
        String title = conf.getBase().getl10nTextNull(DecorateChrisTreeActivityConf.userRewardTitle, user.getLanguage(), conf.getBase().getTitle(user.getLanguage()));
        String content = conf.getBase().getl10nTextNull(DecorateChrisTreeActivityConf.userRewardContent, user.getLanguage(), conf.getBase().getTitle(user.getLanguage()), currentRank);
        if (title != null) {
            MailText titleText = new MailText();
            titleText.setDefaultLan(user.getLanguage());
            titleText.setText(user.getLanguage(), title);
            titleText.setType(MailTextType.Title);
            TextService.instance.create(titleText);
            mail.setTitle(titleText.getId());
        }
        if (content != null) {
            MailText contentText = new MailText();
            contentText.setDefaultLan(user.getLanguage());
            contentText.setText(user.getLanguage(), content);
            contentText.setType(MailTextType.Content);
            TextService.instance.create(contentText);
            mail.setContent(contentText.getId());
        }
        MailService.instance.createRewardMail(mail);
    }
    
    public static void sendAlliDecorateChrisTreeRankMail(UserInfo user, DecorateChrisTreeActivityConf conf, int currentRank, List<Reward> rewards) {
        ActivityMail mail = new ActivityMail();
        fillCommonData(mail, user.getId(), MailType.ActivityAnno);
        mail.setReward(RewardUtil.toList(rewards));
        mail.setActivityId(conf.getId());
        String title = conf.getBase().getl10nTextNull(DecorateChrisTreeActivityConf.alliRewardTitle, user.getLanguage(), conf.getBase().getTitle(user.getLanguage()));
        String content = conf.getBase().getl10nTextNull(DecorateChrisTreeActivityConf.alliRewardContent, user.getLanguage(), conf.getBase().getTitle(user.getLanguage()), currentRank);
        if (title != null) {
            MailText titleText = new MailText();
            titleText.setDefaultLan(user.getLanguage());
            titleText.setText(user.getLanguage(), title);
            titleText.setType(MailTextType.Title);
            TextService.instance.create(titleText);
            mail.setTitle(titleText.getId());
        }
        if (content != null) {
            MailText contentText = new MailText();
            contentText.setDefaultLan(user.getLanguage());
            contentText.setText(user.getLanguage(), content);
            contentText.setType(MailTextType.Content);
            TextService.instance.create(contentText);
            mail.setContent(contentText.getId());
        }
        MailService.instance.createRewardMail(mail);
    }

    public static void sendCrossMineFarmMail(long userId, long nodeId, int level, int farmResrouce, int farmTime) {
        CrossMineFarmMail mail = new CrossMineFarmMail();
        fillCommonData(mail, userId, MailType.CrossMineFarm);
        mail.setNodeId(nodeId);
        mail.setNodeLevel(level);
        mail.setFarm(farmResrouce);
        mail.setFarmTime(farmTime);
        MailService.instance.createNewMail(mail);
    }

    public static void sendCrossMineOccupyEmptyMail(long userId, long nodeId, int level) {
        CrossMineOccupyEmptyMail mail = new CrossMineOccupyEmptyMail();
        fillCommonData(mail, userId, MailType.CrossMineOccupyEmpty);
        mail.setNodeId(nodeId);
        mail.setNodeLevel(level);
        MailService.instance.createNewMail(mail);
    }

    public static void sendCrossMineBattleMail(long userId, MailType mailType, boolean attackWin, long playBackId, int robResource, long attackerNodeId, PvpUser attacker,
            long defenderNodeId, PvpUser defender) {
        CrossMineBattleMail mail = new CrossMineBattleMail();
        fillCommonData(mail, userId, mailType);
        mail.setWin(attackWin);
        mail.setPlayBackId(playBackId);
        mail.setRobResource(robResource);
        mail.setAttackerNodeId(attackerNodeId);
        mail.setAttacker(attacker);
        mail.setDefenderNodeId(defenderNodeId);
        mail.setDefender(defender);
        MailService.instance.createNewMail(mail);
    }
    
    public static void sendAuditFailedMail(long userId, MailType mailType, ManualAuditType auditType, String contentStr) {
        AuditFailedMail mail = new AuditFailedMail();
        fillCommonData(mail, userId, mailType);
        mail.setAuditType(auditType);
        mail.setContentStr(contentStr);
        MailService.instance.createNewMail(mail);
    }

    public static void sendDungeonExplorerRankReward(long userId, long activityId, int rank, long score, List<Reward> rewards) {
        DungeonExplorerRankMail mail = new DungeonExplorerRankMail();
        fillCommonData(mail, userId, MailType.DungeonRankReward);
        mail.setScore((int) score);
        mail.setRank(rank);
        mail.setReward(RewardUtil.toList(rewards));
        mail.setActivityId(activityId);
        MailService.instance.createRewardMail(mail);

        LoggerService.debug(" Begin insert mail , userId is {}", userId);
    }

    public static void sendDungeonExplorerUnusedItemReward(long userId, long activityId, int num, List<Reward> rewards) {
        DungeonExplorerUnUsedItemMail mail = new DungeonExplorerUnUsedItemMail();
        fillCommonData(mail, userId, MailType.DungeonUnusedItem);
        mail.setItemNum(num);
        mail.setReward(RewardUtil.toList(rewards));
        mail.setActivityId(activityId);
        MailService.instance.createRewardMail(mail);
        LoggerService.debug("Dungeon Explorer Begin insert unused item mail , userId is {}", userId);
    }

    @Deprecated
    public static void sendIncityWarActivityDailyReward(long userId, long activityId, int score, long rewardTime, List<Reward> rewards) {
        InCitywarActivityDailyRewardMail mail = new InCitywarActivityDailyRewardMail();
        fillCommonData(mail, userId, MailType.InCitywarActivityDailyReward);
        mail.setScore(score);
        mail.setRewardTime(rewardTime);
        mail.setReward(RewardUtil.toList(rewards));
        mail.setActivityId(activityId);
        MailService.instance.createRewardMail(mail);
    }

    public static void sendIncityWarActivityFinalRankReward(long userId, long activityId, int rank, int score, List<Reward> rewards) {
        InCitywarActivityFinalRankMail mail = new InCitywarActivityFinalRankMail();
        fillCommonData(mail, userId, MailType.InCitywarActivityFinalRank);
        mail.setScore(score);
        mail.setRank(rank);
        mail.setReward(RewardUtil.toList(rewards));
        mail.setActivityId(activityId);
        MailService.instance.createRewardMail(mail);
    }

    @Deprecated
    public static void sendInCityWarActivityRefundReward(long userId, long activityId, int refundCount) {
        InCitywarActivityRefundMail mail = new InCitywarActivityRefundMail();
        fillCommonData(mail, userId, MailType.InCityWarActivityRefund);
        List<Reward> rewards = Lists.newArrayList();
        rewards.add(new Reward(GlobalType.itemInCityWarActivityItem2.getId(), refundCount));
        mail.setReward(RewardUtil.toList(rewards));
        mail.setActivityId(activityId);
        MailService.instance.createRewardMail(mail);
    }

    public static void sendInCityWarActivityLevelReward(WorldUser user, InCityWarActivityConf actConf, List<Reward> rewards) {
        InCityWarActivityLevelRewardMail mail = new InCityWarActivityLevelRewardMail();
        fillCommonData(mail, user.getId(), MailType.InCityWarActivityLevelReward);
        mail.setReward(RewardUtil.toList(rewards));
        mail.setActivityId(actConf.id());
        String title = actConf.getBase().getl10nText(InCityWarActivityConf.mail_title_level_reward, user.getLanguage());
        String content = actConf.getBase().getl10nText(InCityWarActivityConf.mail_content_level_reward, user.getLanguage());
        if (title != null) {
            MailText titleText = new MailText();
            titleText.setDefaultLan(user.getLanguage());
            titleText.setText(user.getLanguage(), title);
            titleText.setType(MailTextType.Title);
            TextService.instance.create(titleText);
            mail.setTitle(titleText.getId());
        }

        if (content != null) {
            MailText contentText = new MailText();
            contentText.setDefaultLan(user.getLanguage());
            contentText.setText(user.getLanguage(), content);
            contentText.setType(MailTextType.Content);
            TextService.instance.create(contentText);
            mail.setContent(contentText.getId());
        }
        MailService.instance.createRewardMail(mail);
    }
    
    public static void sendOpenPowerImproveMail(MailType type, long userId, long activityId, int taskType, int rank, long score, List<Reward> rewards) {
        OpenPowerImproveMail mail = new OpenPowerImproveMail();
        fillCommonData(mail, userId, type);
        if (rewards != null) {
            mail.setReward(RewardUtil.toList(rewards));
        }
        mail.setActivityId(activityId);
        mail.setTaskType(taskType);
        mail.setRank(rank);
        mail.setScore(score);
        if (rewards != null) {
            MailService.instance.createRewardMail(mail);
        } else {
            MailService.instance.createNewMail(mail);
        }
    }

    public static void sendBuildActivityMail(BuildActivityMailType type, long userId, long activityId, List<Reward> rewards, int rank, String title, String content) {
        BuildActivityMail mail = new BuildActivityMail();
        fillCommonData(mail, userId, MailType.BuildActivity);
        mail.setReward(RewardUtil.toList(rewards));
        mail.setActivityId(activityId);
        mail.setNoticeType(type);
        mail.setRankIndex(rank);
        mail.setTitleText(title);
        mail.setContentText(content);
        MailService.instance.createRewardMail(mail);
    }

    public static void sendMonopolyMail(MonopolyMailType type, long userId, long activityId, List<Reward> rewards, String title, String content) {
        MonopolyMail mail = new MonopolyMail();
        fillCommonData(mail, userId, MailType.MonopolyActivity);
        mail.setReward(RewardUtil.toList(rewards));
        mail.setActivityId(activityId);
        mail.setNoticeType(type);
        mail.setTitleText(title);
        mail.setContentText(content);
        MailService.instance.createRewardMail(mail);
    }

    public static void sendGroupPurchasingMail(GroupPurchasingMailType type, long userId, long activityId, List<Reward> rewards, int rank, int score, String title, String content) {
        GroupPurchasingMail mail = new GroupPurchasingMail();
        fillCommonData(mail, userId, MailType.GroupPurchasing);
        mail.setReward(RewardUtil.toList(rewards));
        mail.setActivityId(activityId);
        mail.setNoticeType(type);
        mail.setRankIndex(rank);
        mail.setScore(score);
        mail.setTitleText(title);
        mail.setContentText(content);
        MailService.instance.createRewardMail(mail);
    }
    
    public static void sendGroupPurchasingMail(GroupPurchasingMailType type, long userId, long activityId, int buffGid, String title, String content) {
        GroupPurchasingMail mail = new GroupPurchasingMail();
        fillCommonData(mail, userId, MailType.GroupPurchasing);
        mail.setActivityId(activityId);
        mail.setNoticeType(type);
        mail.setBuffGid(buffGid);
        mail.setTitleText(title);
        mail.setContentText(content);
        MailService.instance.createNewMail(mail);
    }

    public static void sendAllianceBountyActivityMail(MailType type, long userId, long activityId, String mailTitleId, String mailContentId, int extValue, List<Reward> rewards) {
        AllianceBountyActivityMail mail = new AllianceBountyActivityMail();
        fillCommonData(mail, userId, type);
        if (rewards != null) {
            mail.setReward(RewardUtil.toList(rewards));
        }
        mail.setActivityId(activityId);
        mail.setTitleTextId(mailTitleId);
        mail.setContentTextId(mailContentId);
        mail.setTitleText("");
        mail.setContentText("");
        mail.setLeftColumn("");
        mail.setRightColumn("");
        mail.setExtValue(extValue);
        if (rewards != null) {
            MailService.instance.createRewardMail(mail);
        } else {
            MailService.instance.createNewMail(mail);
        }
    }

    public static void sendEmergencyTrainingStageRewardMail(long userId, long activityId, List<Reward> rewards, Set<Integer> stageIds) {
        EmergencyTrainingStageRewardMail mail = new EmergencyTrainingStageRewardMail();
        fillCommonData(mail, userId, MailType.EmergencyTrainingStageReward);
        mail.setActivityId(activityId);
        mail.setReward(RewardUtil.toList(rewards));
        mail.setStageIds(stageIds);
        MailService.instance.createRewardMail(mail);
    }

    public static void sendAllianceTreasureActivityPreviewMail(long userId, long activityId, List<Reward> rewards, long rewardTime, String title, String content) {
        AllianceTreasureActivityRewardMail mail = new AllianceTreasureActivityRewardMail(0, 0, title, content);
        fillCommonData(mail, userId, MailType.AllianceTreasurePreview);
        mail.setReward(RewardUtil.toList(rewards));
        mail.setActivityId(activityId);
        mail.setRewardTime(rewardTime);
        MailService.instance.createRewardMail(mail);
    }
    
    public static void sendAllianceTreasureActivityPersonalReward(long userId, long activityId, long rewardLevelGold, List<Reward> rewards, long rewardTime, String title, String content) {
        AllianceTreasureActivityRewardMail mail = new AllianceTreasureActivityRewardMail(rewardLevelGold, 0, title, content);
        fillCommonData(mail, userId, MailType.AllianceTreasurePersonalReward);
        mail.setReward(RewardUtil.toList(rewards));
        mail.setActivityId(activityId);
        mail.setRewardTime(rewardTime);
        MailService.instance.createRewardMail(mail);
    }
    
    public static void sendAllianceTreasureActivityAllianceReward(long userId, long activityId, int rewardLevel, List<Reward> rewards, long rewardTime, String title, String content) {
        AllianceTreasureActivityRewardMail mail = new AllianceTreasureActivityRewardMail(0, rewardLevel, title, content);
        fillCommonData(mail, userId, MailType.AllianceTreasureAllianceReward);
        mail.setReward(RewardUtil.toList(rewards));
        mail.setActivityId(activityId);
        mail.setRewardTime(rewardTime);
        MailService.instance.createRewardMail(mail);
    }
    
    public static void sendAllianceTreasureActivityQuestReward(long userId, long activityId, List<Reward> rewards, long rewardTime, String title, String content) {
        AllianceTreasureActivityRewardMail mail = new AllianceTreasureActivityRewardMail(0, 0, title, content);
        fillCommonData(mail, userId, MailType.AllianceTreasureQuestReward);
        mail.setReward(RewardUtil.toList(rewards));
        mail.setActivityId(activityId);
        mail.setRewardTime(rewardTime);
        MailService.instance.createRewardMail(mail);
    }
    
    public static void sendAllianceTreasureActivityTopReward(long userId , long activityId, long rewardTime, 
            int hallBoostGid, int flagBoostGid,
            String title, String content, String allianceName, String allianceShortName) {
        AllianceTreasureActivityRewardMail mail = new AllianceTreasureActivityRewardMail(0, 0, 
                hallBoostGid, flagBoostGid,
                title, content, allianceName, allianceShortName);
        fillCommonData(mail, userId, MailType.AllianceTreasureTopReward);
        mail.setActivityId(activityId);
        mail.setRewardTime(rewardTime);
        MailService.instance.createNewMail(mail);
    }

    public static void sendAllianceBossFinishFinalMail(long userId, String allianceName, String allianceShortName) {
        AllianceBossFinishFinalWaveMail mail = new AllianceBossFinishFinalWaveMail(allianceName, allianceShortName);
        fillCommonData(mail, userId, MailType.AllianceBossFinishFinalWave);
        mail.setAllianceName(allianceName);
        mail.setAllianceShortName(allianceShortName);
        MailService.instance.createNewMail(mail);
    }

    public static void sendBuildingQueueRecycleMail(long userId, int recycleQueueTime, int mojo) {
        BuildingQueueRecycleMail mail = new BuildingQueueRecycleMail();
        fillCommonData(mail, userId, MailType.BuildingQueueRecycle);
        mail.setRecycleQueueTime(recycleQueueTime);
        mail.setMojo(mojo);
        List<Reward> rewards = new ArrayList<>();
        rewards.add(new Reward(GlobalType.freeMojo, mojo));
        mail.setReward(RewardUtil.toList(rewards));
        MailService.instance.createRewardMail(mail);

    }

    public static void sendAllianceBossIncreaseRateMail(long userId, int increaseRate) {
        AllianceBossIncreaseRateMail mail = new AllianceBossIncreaseRateMail();
        fillCommonData(mail, userId, MailType.AllianceBossIncreaseRate);
        mail.setIncreaseRate(increaseRate);
        MailService.instance.createNewMail(mail);

    }
    
    public static void sendNewLotteryBoxRewardMail(long userId, long activityId, String titleStr, String contentStr, long rewardTime, int pos, List<Reward> rewards) {
        NewLotteryBoxRewardMail mail = new NewLotteryBoxRewardMail();
        fillCommonData(mail, userId, MailType.newLotteryBoxReward);
        mail.setActivityId(activityId);
        mail.setTitleStr(titleStr);
        mail.setContentStr(contentStr);
        mail.setRewardTime(rewardTime);
        mail.setBoxIndex(pos);
        mail.setReward(RewardUtil.toList(rewards));
        MailService.instance.createRewardMail(mail);
    }
    
    public static void sendNewLotteryRankRewardMail(long userId, long activityId, String titleStr, String contentStr, long rewardTime, int category, int rank, List<Reward> rewards) {
        NewLotteryRankRewardMail mail = new NewLotteryRankRewardMail();
        if (category == NewLotteryRankType.local.id()) {
            fillCommonData(mail, userId, MailType.newLotteryLocalRankReward);
        }
        else if (category == NewLotteryRankType.cross.id()) {
            fillCommonData(mail, userId, MailType.newLotteryCrossRankReward);
        }
        mail.setActivityId(activityId);
        mail.setTitleStr(titleStr);
        mail.setContentStr(contentStr);
        mail.setRewardTime(rewardTime);
        mail.setCategory(category);
        mail.setBoardRank(rank);
        mail.setReward(RewardUtil.toList(rewards));
        MailService.instance.createRewardMail(mail);
    }
    
    public static void sendSystemChangeNameMail(long userId, String oldName, String newName) {
        ChangeNameSystemMail mail = new ChangeNameSystemMail();
        fillCommonData(mail, userId, MailType.ChangeNameSys);
        mail.setOldName(oldName);
        mail.setNewName(newName);
        List<Reward> rewards = Lists.newArrayList();
        rewards.add(new Reward(GlobalType.itemChangeUserName.id(), 0, 1));
        mail.setReward(RewardUtil.toList(rewards));
        MailService.instance.createRewardMail(mail);
    }

    public static void sendActCollectionReward(MailType mailType, long userId, ActCollectionActivityConf conf, String titleId, String contentId, List<Reward> rewards) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        if (user == null || !user.isLocalUser()) {
            return;
        }
        ActCollectionAutoTakeMail mail = new ActCollectionAutoTakeMail();
        mail.setReceiver(userId);
        mail.setUserId(userId);
        mail.setMailType(mailType);
        mail.setActivityId(conf.getBase().getId());
        String title = conf.getBase().getContent3(titleId, user.getLanguage());
        if (title != null) {
            MailText titleText = new MailText();
            titleText.setDefaultLan(user.getLanguage());
            titleText.setText(user.getLanguage(), title);
            titleText.setType(ServerEnums.MailTextType.Title);
            TextService.instance.create(titleText);
            mail.setTitle(titleText.getId());
        }
        String content = conf.getBase().getContent3(contentId, user.getLanguage());//MessageFormat.format(conf.getBase().getContent3(contentId, user.getLanguage()), contentParams.toArray(new String[0]));
        if (content != null) {
            MailText contentText = new MailText();
            contentText.setDefaultLan(user.getLanguage());
            contentText.setText(user.getLanguage(), content);
            contentText.setType(ServerEnums.MailTextType.Content);
            TextService.instance.create(contentText);
            mail.setContent(contentText.getId());
        }
        if (rewards != null && !rewards.isEmpty()) {
            mail.setReward(RewardUtil.toList(rewards));
        }
        MailService.instance.createRewardMail(mail);
    }
    
    public static void sendAttackUraniumMonsterMail(MapNode mapNode, BattleResult battleResult) {
        if (mapNode.isUraniumMonster()) {
            for (TroopInfo troop : battleResult.troops) {
                long userId = troop.getUserId();
                if (userId == UserInfo.NO_USER || userId == UserInfo.NPC_USER)
                    continue;
                PveMail mail = new PveMail();
                fillCommonData(mail, userId, MailType.Pve);
                
                if(battleResult.isAttackerWin) {
                	NpcConf conf = NpcConfManager.getInstance().getNpcConfig(mapNode.getGid(), mapNode.getLevel());
                	List<Reward> rewards = conf.getNormalRewards();
                	UserInfo user = AccountService.instance.getUserInfo(userId);
                    Reward xpReward = new Reward(GlobalType.xp,conf.getXp());
                    List<Reward> giveRewards = Lists.newArrayList(); 
                    giveRewards = RewardUtil.combine(giveRewards,rewards);
                    giveRewards.add(xpReward);
                    RewardService.getInstance().giveRewards(user, giveRewards);
                    
                    mail.setReward(RewardUtil.toList(giveRewards));
                }
                mail.setWin(battleResult.isAttackerWin);
                mail.setPlayBackId(battleResult.battleReport == null ? BattleReport.NO_REPORT : battleResult.battleReport.getId());

                mail.setDeathSolider(sumWarriorMap(battleResult.deathSoliderMap, userId));
                mail.setWoundedSolider(sumWarriorMap(battleResult.woundedSoliderMap, userId));
                mail.setKillSolider(sumWarriorMap(battleResult.killSoliderMap, userId));
                mail.setSurvivalSolider(sumWarriorMap(battleResult.survivedSoldierMap, userId));

                if (battleResult.powerBeforeBattleMap.containsKey(userId))
                    mail.setTotalPower(battleResult.powerBeforeBattleMap.get(userId));

                if (battleResult.powerLoseMap.containsKey(userId))
                    mail.setLosePower(battleResult.powerLoseMap.get(userId));

                mail.setLocGid(mapNode.getGid());
                mail.setServerId(ConstantConfig.server_id);
                mail.setLocX(mapNode.x());
                mail.setLocY(mapNode.y());
                mail.setLocLevel(mapNode.getLevel());

                int nodeLeftSolider = sumWarriorMap(battleResult.woundedSoliderMap, UserInfo.NPC_USER) + sumWarriorMap(battleResult.survivedSoldierMap, UserInfo.NPC_USER);
                mail.setNodeLeftSolider(nodeLeftSolider);// NPC剩余士兵

                mail.setNodeLoss(sumWarriorMap(battleResult.deathSoliderMap, UserInfo.NPC_USER));// NPC损失士兵
                mail.setVisitSuccess(true);
                mail.setAttackerTechData(BattleService.instance.getBattleTechsFromBattleResult(battleResult, userId));

                MailService.instance.createNewMail(mail);
            }
        }
    }
    
    public static void sendUpdateVersionActivityMail(MailType type, long userId, long activityId, List<Reward> rewards) {
        UpdateVersionActRewardMail mail = new UpdateVersionActRewardMail();
        fillCommonData(mail, userId, type);
        mail.setReward(RewardUtil.toList(rewards));
        mail.setActivityId(activityId);
        MailService.instance.createRewardMail(mail);
    }

    public static void sendHeroSuperAttriCrystalMail(long userId, List<Reward> rewardList) {
        HeroSuperAttriCrystalMail mail = new HeroSuperAttriCrystalMail();
        fillCommonData(mail, userId, MailType.HeroSuperAttriCrystal);
        mail.setReward(RewardUtil.toList(rewardList));
        MailService.instance.createRewardMail(mail);
    }
    
    public static void sendAlliancePopularityMail(long allianceId, long userId, List<Reward> rewards, int month ,int alliancePopularity, int sendTime) {
        AlliancePopularityMail mail = new AlliancePopularityMail();
        fillCommonData(mail, userId, MailType.AlliancePopularity);
        mail.setReward(RewardUtil.toList(rewards));
        mail.setAllianceId(allianceId);
        WorldAlliance alliance = WorldAllianceManager.getInstance().getAllianceRead(allianceId);
        mail.setAllianceFullName(alliance.getName());
        mail.setAllianceShortName(alliance.getShortName());
        mail.setMonth(month);
        mail.setPopularity(alliancePopularity);
        MailService.instance.createRewardMail(mail);
    }

    public static void sendAllianceSeasonPopularityMail(long allianceId, long userId, List<Reward> rewards, int seasonId ,int alliancePopularity) {
        AlliancePopularityMail mail = new AlliancePopularityMail();
        fillCommonData(mail, userId, MailType.AllianceSeasonPopularity);
        mail.setReward(RewardUtil.toList(rewards));
        mail.setAllianceId(allianceId);
        WorldAlliance alliance = WorldAllianceManager.getInstance().getAllianceRead(allianceId);
        mail.setAllianceFullName(alliance.getName());
        mail.setAllianceShortName(alliance.getShortName());
        mail.setSeasonId(seasonId);
        mail.setPopularity(alliancePopularity);
        MailService.instance.createRewardMail(mail);
    }

    public static void sendHeroLotteryRewardMail(MailType mailType, long userId, CommonActivityConf conf, String textId1, String textId2, List<Reward> rewards, int coin) {
        WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
        if (user == null) {
            return;
        }
        HeroLotteryRewardMail mail = new HeroLotteryRewardMail();
        fillCommonData(mail, user.getId(), mailType);
        mail.setActivityId(conf.id());
        mail.setCoin(coin);
        mailText(mail, conf.getBase(), textId1, user.getLanguage(), MailTextType.Title);
        mailText(mail, conf.getBase(), textId2, user.getLanguage(), MailTextType.Content);
        mail.setReward(RewardUtil.toList(rewards));
        MailService.instance.createRewardMail(mail);
    }

    public static void sendUraniumWishCardRewardMail(MailType mailType, long userId, UraniumWishCardActivityConf conf, List<Reward> rewards) {
        WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
        if (user == null) {
            return;
        }
        UraniumWishCardRewardMail mail = new UraniumWishCardRewardMail();
        fillCommonData(mail, user.getId(), mailType);
        mail.setActivityId(conf.id());
        mailText(mail, conf.getBase(), "100", user.getLanguage(), MailTextType.Title);
        mailText(mail, conf.getBase(), "101", user.getLanguage(), MailTextType.Content);
        mail.setReward(RewardUtil.toList(rewards));
        MailService.instance.createRewardMail(mail);
    }

    public static void sendCollectHeroActMail(MailType mailType, UserInfo user, CollectHeroActivityConf conf, List<Reward> rewards) {
        CollectHeroActRewardMail mail = new CollectHeroActRewardMail();
        fillCommonData(mail, user.getId(), mailType);
        mail.setActivityId(conf.getBase().getId());
        mailText(mail, conf.getBase(), "3", user.getLanguage(), MailTextType.Title);
        mailText(mail, conf.getBase(), "4", user.getLanguage(), MailTextType.Content);
        mail.setReward(RewardUtil.toList(rewards));
        MailService.instance.createRewardMail(mail);
    }

    public static void mailText(MailBasic mail, ActivityBaseConf base, String textId, GameLanguage language, MailTextType type) {
        String str = base.getl10nText(textId, language);
        if (str == null) {
            return;
        }
        MailText contentText = new MailText();
        contentText.setDefaultLan(language);
        contentText.setText(language, str);
        contentText.setType(type);
        TextService.instance.create(contentText);
        if (MailTextType.Title.id() == type.id()) {
            mail.setTitle(contentText.getId());
        } else if (MailTextType.Content.id() == type.id()) {
            mail.setContent(contentText.getId());
        }
    }

    public static void mailText(MailBasic mail, ActivityBaseConf base, String textId, GameLanguage language, MailTextType type, Object... params) {
        String str = base.getl10nText(textId, language, params);
        if (str == null) {
            return;
        }
        MailText contentText = new MailText();
        contentText.setDefaultLan(language);
        contentText.setText(language, str);
        contentText.setType(type);
        TextService.instance.create(contentText);
        if (MailTextType.Title.id() == type.id()) {
            mail.setTitle(contentText.getId());
        } else if (MailTextType.Content.id() == type.id()) {
            mail.setContent(contentText.getId());
        }
    }

    public static void sendMainCityBPMail(long userId, long activityId, List<Reward> rewards, String title, String content) {
        MainCityBPMail mail = new MainCityBPMail();
        fillCommonData(mail, userId, MailType.MainCityBP);
        mail.setReward(RewardUtil.toList(rewards));
        mail.setActivityId(activityId);
        mail.setTitleText(title);
        mail.setContentText(content);
        MailService.instance.createRewardMail(mail);
    }

    public static void sendFifthAnniversaryGiveFlowerRewardMail(UserInfo user, List<Reward> rewards, MailType type, FifthAnniversaryGiveFlowerConf conf, String titleId, String contentId, Object...params) {
        if (user == null || !user.isLocalUser()) {
            return;
        }
        FifthAnniversaryGiveFlowerMail mail = new FifthAnniversaryGiveFlowerMail();
        fillCommonData(mail, user.getId(), type);
        mail.setActivityId(conf.getBase().getId());
        mailText(mail, conf.getBase(), titleId, user.getLanguage(), ServerEnums.MailTextType.Title);
        mailText(mail, conf.getBase(), contentId, user.getLanguage(), ServerEnums.MailTextType.Content, params);
        mail.setReward(RewardUtil.toList(rewards));
        MailService.instance.createRewardMail(mail);
    }

    public static void sendSurpriseBoxRewardMail(UserInfo user, String title, String content, List<Reward> rewards) {
        SurpriseBoxRewardMail mail = new SurpriseBoxRewardMail();
        fillCommonData(mail, user.getId(), MailType.SurpriseBoxRewardMail);
        MailText titleText = TextService.instance.createMailText(ServerEnums.MailTextType.Title, user.getLanguage(), title);
        mail.setTitle(titleText.getId());
        MailText contentText = TextService.instance.createMailText(ServerEnums.MailTextType.Content, user.getLanguage(), content);
        mail.setContent(contentText.getId());
        mail.setReward(RewardUtil.toList(rewards));
        MailService.instance.createRewardMail(mail);
    }

    public static void sendSurpriseBoxNewRewardMail(long userId, GameLanguage language, String title, String content, List<Reward> rewards) {
        SurpriseBoxRewardNewMail mail = new SurpriseBoxRewardNewMail();
        fillCommonData(mail, userId, MailType.SurpriseBoxRewardNewMail);
        MailText titleText = TextService.instance.createMailText(ServerEnums.MailTextType.Title, language, title);
        mail.setTitle(titleText.getId());
        MailText contentText = TextService.instance.createMailText(ServerEnums.MailTextType.Content, language, content);
        mail.setContent(contentText.getId());
        mail.setReward(RewardUtil.toList(rewards));
        MailService.instance.createRewardMail(mail);
    }

    public static void sendUnrivaledMonthlyRewardMail(UserInfo user, List<Reward> rewards, MailType type, UnrivaledMonthlyActivityConf conf, String titleId, String contentId, Object...params) {
        if (user == null || !user.isLocalUser()) {
            return;
        }
        UnrivaledMonthlyMail mail = new UnrivaledMonthlyMail();
        fillCommonData(mail, user.getId(), type);
        mail.setActivityId(conf.getBase().getId());
        mailText(mail, conf.getBase(), titleId, user.getLanguage(), ServerEnums.MailTextType.Title);
        mailText(mail, conf.getBase(), contentId, user.getLanguage(), ServerEnums.MailTextType.Content, params);
        if (rewards != null && !rewards.isEmpty()) {
            mail.setReward(RewardUtil.toList(rewards));
        }
        MailService.instance.createRewardMail(mail);
    }

    public static void sendExpeditionWarPrepareMail(WorldUser wu, List<Reward> rewards, MailType type, String title, String content) {
        ExpeditionWarPrepareMail mail = new ExpeditionWarPrepareMail();
        fillCommonData(mail, wu.getId(), type);
        MailText titleText = TextService.instance.createMailText(ServerEnums.MailTextType.Title, wu.getLanguage(), title);
        mail.setTitle(titleText.getId());
        MailText contentText = TextService.instance.createMailText(ServerEnums.MailTextType.Content, wu.getLanguage(), content);
        mail.setContent(contentText.getId());
        mail.setReward(RewardUtil.toList(rewards));
        MailService.instance.createRewardMail(mail);
    }
}
