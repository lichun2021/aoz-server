package com.camelgames.doomsdayserver.service;

import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.service.actcollectionfornewuser.ActCollectionService;
import com.camelgames.doomsdayserver.service.activity.common.AccumulateConsumeActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.AccumulatePaymentActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.AccumulatePaymentItemActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.AllianceBountyActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.AllianceTreasureActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.AnniversaryCakeActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.BuildActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.CatchFishActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.CommunityActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.DecorateChrisTreeActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.ExpeditionWarActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.FeedBoxActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.FifthAnniversaryBpActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.FifthAnniversaryGiveFlowerActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.FirstPayActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.GroupPurchasingActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.InCityWarActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.LoginRewardActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.MainCityBPActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.MonopolyManager;
import com.camelgames.doomsdayserver.service.activity.common.NewLotteryActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.OpenPowerImproveActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.RoyalWarActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.SurpriseBoxActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.SurpriseBoxNewActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.SurvivalWarActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.ThirdAnniversaryActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.UnrivaledMonthlyActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.UserPromoteTaskActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.ValleyWarActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.actcollectionfornewuser.AcClActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.actcollectionfornewuser.AcCumuLoginActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.blackfriday.BigHitActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.blackfriday.ConnectLineActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.blackfriday.CumuLoginActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.cumulativelogin.CumulativeLoginActivityManager;
import com.camelgames.doomsdayserver.service.activity.item.ExchangeActivityManager;
import com.camelgames.doomsdayserver.service.teamracing.TeamRacingService;
import com.camelgames.doomsdayserver.threekingdom.ThreeKingdomService;
import com.google.common.collect.Lists;

import java.util.List;

public class ActivityTipService {

    public static List<Long> getTips(long userId) {
        List<Long> list = Lists.newArrayList();
        UserInfo user = AccountService.instance.getUserInfo(userId);
        list.addAll(ActCollectionService.instance.getTips(userId));
        list.addAll(AcClActivityManager.instance.getActTips(userId));
        list.addAll(AcCumuLoginActivityManager.instance.getActTips(userId));
        list.addAll(ThreeKingdomService.instance.getHuntTreasureTips(userId));
        list.addAll(ConnectLineActivityManager.instance.getActTips(userId));
        list.addAll(CumuLoginActivityManager.instance.getActTips(userId));
        list.addAll(BigHitActivityManager.instance.getActTips(userId));
        list.addAll(UserPromoteTaskActivityManager.instance.getTaskCanRewardCount(user));
        list.addAll(OpenFundActivityService.instance.getActTips(userId));
        list.addAll(OpenPowerActService.instance.getActTips(userId));
        list.addAll(UserRealmTaskService.instance.getActTips(userId));
        list.addAll(CastleUpgradeActivityService.instance.getActTips(userId));
        list.addAll(UserRealmExciteService.instance.getActTips(userId));
        list.addAll(AccumulatePaymentItemActivityManager.instance.getActTips(userId));
        list.addAll(FollowCamelService.instance.getActTips(userId));
        list.addAll(BattlePassService.instance.getActTips(userId));
        list.addAll(ContinuePayService.instance.getActTips(userId));
        list.addAll(AccumulatePaymentActivityManager.instance.getActTips(userId));
        list.addAll(AccumulateConsumeActivityManager.instance.getActTips(userId));
        list.addAll(NewBattlePassService.instance.getActTips(userId));
        list.addAll(FeedBoxActivityManager.instance.getActTips(userId));
        list.addAll(CumulativeLoginActivityManager.instance.getActTips(userId));
        list.addAll(AllianceTreasureActivityManager.instance.getActTips(userId));
        list.addAll(NewLotteryActivityManager.instance.getActTips(userId));
        list.addAll(AllianceBountyActivityManager.instance.getActTips(userId));
        list.addAll(TeamRacingService.instance.getActTips(user));
        list.addAll(OpenPowerImproveActivityManager.instance.getActTips(userId));
        list.addAll(ExchangeActivityManager.instance.getActTips(userId));
        list.addAll(ThirdAnniversaryActivityManager.instance.getActTips(userId));
        list.addAll(DecorateChrisTreeActivityManager.instance.getActTips(user));
        list.addAll(ValleyWarActivityManager.instance.getActTips(user));
        list.addAll(GroupPurchasingActivityManager.instance.getActTips(user));
        list.addAll(FirstPayActivityManager.instance.getActTips(userId));
        list.addAll(UpdateVersionActivityService.instance.getTips(user));
        list.addAll(ThreeKingdomService.instance.getTips(userId));
        list.addAll(CatchFishActivityService.instance.getTips(user));
        list.addAll(BuildActivityManager.instance.getActTips(user));
        list.addAll(MonopolyManager.instance.getActTips(user));
        list.addAll(AnniversaryCakeActivityManager.instance.getActTips(user));
        list.addAll(FourthAnniversaryAnnalsActivityService.instance.getTips(user));
        list.addAll(FourthAnniversaryBpActivityService.instance.getTips(user));
        list.addAll(CollectHeroActivityService.instance.getTips(user));
        list.addAll(LoginRewardActivityManager.instance.getTips(user));
        list.addAll(MainCityBPActivityManager.instance.getActTips(user));
        list.addAll(RoyalWarActivityManager.instance.getActTips(user));
        list.addAll(InCityWarActivityManager.instance.getTips(user));
        list.addAll(EmergencyTrainingActivityService.instance.getTips(user));
        list.addAll(FifthAnniversaryBpActivityManager.instance.getTips(user));
        list.addAll(UraniumWishCardActivityService.instance.getTips(user));
        list.addAll(HeroLotteryActivityService.instance.getTips(user));
        list.addAll(FifthAnniversaryGiveFlowerActivityManager.instance.getTips(user));
        list.addAll(SurpriseBoxActivityManager.instance.getTips(user));
        list.addAll(SurvivalWarActivityManager.instance.getActTips(user));
        list.addAll(SurpriseBoxNewActivityManager.instance.getTips(user));
        list.addAll(UnrivaledMonthlyActivityManager.instance.getTips(user));
        list.addAll(CommunityActivityManager.instance.getTips(user));
        list.addAll(ExpeditionWarActivityManager.instance.getPrepareActivityTips(user));
        list.addAll(com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53AService.instance.getCampaignFightActTips(userId));
        list.addAll(com.camelgames.doomsdayserver.gameplay13885.FirstPurchaseKaidiService.instance.getKaiDiNewActTips(userId));
        return list;
    }

    public static List<Long> getNewTips(long userId) {
        List<Long> list = Lists.newArrayList();
        list.addAll(AllianceTreasureActivityManager.instance.getNewTips(userId));
        list.addAll(GroupPurchasingActivityManager.instance.getNewTips(userId));
        list.addAll(NewLotteryActivityManager.instance.getNewTips(userId));
        list.addAll(MonopolyManager.instance.getNewTips(userId));
        list.addAll(FifthAnniversaryGiveFlowerActivityManager.instance.getNewTips(userId));
        list.addAll(CatchFishActivityManager.instance.getNewTips(userId));
        return list;
    }

}
