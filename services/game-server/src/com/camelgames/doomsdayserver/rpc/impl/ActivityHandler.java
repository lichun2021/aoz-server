package com.camelgames.doomsdayserver.rpc.impl;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameEnums.GroupPurchasingLotteryType;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameEnums.OpenServerActType;
import com.camelgames.doomsdayserver.GameEnums.OpenServerStarType;
import com.camelgames.doomsdayserver.GameEnums.RankInfoType;
import com.camelgames.doomsdayserver.GameEnums.RewardStatus;
import com.camelgames.doomsdayserver.GameEnums.TickerNoticeType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.ServerEnums.MailTextType;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.LabaActivityData;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserLabaActivityData;
import com.camelgames.doomsdayserver.bean.UserLabaActivityReward;
import com.camelgames.doomsdayserver.bean.UserPromoteTaskActivity;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.ActivityState;
import com.camelgames.doomsdayserver.bean.activity.alliance.AllianceRechargeActivity;
import com.camelgames.doomsdayserver.bean.activity.artifactboss.ArtifactBossAct;
import com.camelgames.doomsdayserver.bean.activity.artifactboss.ArtifactBossAlliance;
import com.camelgames.doomsdayserver.bean.activity.common.AccumulateConsumeConf;
import com.camelgames.doomsdayserver.bean.activity.common.AccumulateConsumeConf.AccumulateConsumeRuleConf;
import com.camelgames.doomsdayserver.bean.activity.common.AccumulatePaymentRuleConf;
import com.camelgames.doomsdayserver.bean.activity.common.AllianceRechargeActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.AllianceRechargeActivityConf.TaskRewardConf;
import com.camelgames.doomsdayserver.bean.activity.common.AnniversaryCakeActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.AnniversaryCakeActivityConf.AnniCakeActivityType;
import com.camelgames.doomsdayserver.bean.activity.common.AnniversaryCakeActivityConf.AnniversaryCakeTask;
import com.camelgames.doomsdayserver.bean.activity.common.ArtifactBossActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.ArtifactBossActivityConf.ArtifactBossStageRewardConf;
import com.camelgames.doomsdayserver.bean.activity.common.CastleLevelActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.CastleLevelActivityConf.CastleRewardConf;
import com.camelgames.doomsdayserver.bean.activity.common.ChristmasGiftActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.ChristmasGiftActivityConf.ChristmasGiftActType;
import com.camelgames.doomsdayserver.bean.activity.common.CommunityActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.ContinuePayActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.ContinuePayActivityConf.AccumulatePayConf;
import com.camelgames.doomsdayserver.bean.activity.common.ContinuePayActivityConf.ContinuePayDayConf;
import com.camelgames.doomsdayserver.bean.activity.common.CumulativeLoginActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.ExpireNotificationActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.FeedBoxActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.FeedBoxActivityConf.FeedLevelConf;
import com.camelgames.doomsdayserver.bean.activity.common.FirstPayActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.GroupPurchasingActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.LoginRewardActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.LoopMojoActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.LoopMojoActivityConf.LoopMojoActivityRewardConf;
import com.camelgames.doomsdayserver.bean.activity.common.Lottery10ActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.Lottery10ActivityConf.Lottery10Conf;
import com.camelgames.doomsdayserver.bean.activity.common.MainCityBPActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.MainCityBPActivityConf.MainCityBPReward;
import com.camelgames.doomsdayserver.bean.activity.common.OpenFundActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.OpenFundActivityConf.OpenFundActivityRewardConf;
import com.camelgames.doomsdayserver.bean.activity.common.OpenPowerActConf;
import com.camelgames.doomsdayserver.bean.activity.common.OpenPowerActConf.OpenPowerActRankConf;
import com.camelgames.doomsdayserver.bean.activity.common.OpenPowerActConf.OpenPowerActTaskConf;
import com.camelgames.doomsdayserver.bean.activity.common.OpenServerActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.OpenServerActivityConf.OpenServerActivityRuleConf;
import com.camelgames.doomsdayserver.bean.activity.common.OpenWishActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.OpenWishActivityConf.OpenWishActivityRewardConf;
import com.camelgames.doomsdayserver.bean.activity.common.RealmTaskActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.RealmTaskActivityConf.RealmTaskRewardConf;
import com.camelgames.doomsdayserver.bean.activity.common.SurpriseBoxActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.SurpriseBoxNewActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.SurveyQueAnsActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.UserPromoteTaskActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.UserPromoteTaskActivityConf.RewardConf;
import com.camelgames.doomsdayserver.bean.activity.common.WebPaymentInvitationActivityConf;
import com.camelgames.doomsdayserver.bean.activity.cycle.CycleGroupRankActivityConf;
import com.camelgames.doomsdayserver.bean.activity.cycle.SubActivityConf;
import com.camelgames.doomsdayserver.bean.activity.item.LabaActivityConf;
import com.camelgames.doomsdayserver.bean.activity.item.LabaActivityConf.LabaConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserAccumulateConsumeActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserAccumulatePaymentActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserAllianceRechargeActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserAnniCakeActInfo;
import com.camelgames.doomsdayserver.bean.activity.user.UserCastleUpgradeActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserChristmasGiftActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserCommunityActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserContinueAccPayActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserContinuePayActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserCumulativeLoginActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserExpireNotificationActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserFeedBoxActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserFirstPayActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserFollowCamelActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserLoopMojoActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserLottery10Activity;
import com.camelgames.doomsdayserver.bean.activity.user.UserMainCityBPActInfo;
import com.camelgames.doomsdayserver.bean.activity.user.UserOpenCustomActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserOpenFundActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserOpenPowerActInfo;
import com.camelgames.doomsdayserver.bean.activity.user.UserOpenPowerActTask;
import com.camelgames.doomsdayserver.bean.activity.user.UserOpenServerActivityFlag;
import com.camelgames.doomsdayserver.bean.activity.user.UserOpenServerActivityStar;
import com.camelgames.doomsdayserver.bean.activity.user.UserOpenWishActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserRealmTaskIdx;
import com.camelgames.doomsdayserver.bean.activity.user.UserSurpriseBoxActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserSurpriseBoxNewActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserSurveyAnsAct;
import com.camelgames.doomsdayserver.bean.activity.user.UserSurveyQueAct;
import com.camelgames.doomsdayserver.bean.activity.user.UserWebPaymentInvitationRecord;
import com.camelgames.doomsdayserver.bean.mail.MailText;
import com.camelgames.doomsdayserver.bean.mail.SysMail;
import com.camelgames.doomsdayserver.bean.oplog.BrowsePackageLog;
import com.camelgames.doomsdayserver.configs.AllianceBossRankRewardConf;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.NpcConf;
import com.camelgames.doomsdayserver.configs.NpcConfManager;
import com.camelgames.doomsdayserver.configs.UpdateVersionActivityConf;
import com.camelgames.doomsdayserver.crosslaba.CrossLabaRouter;
import com.camelgames.doomsdayserver.grouppurchasing.GroupPurchasingDataManager;
import com.camelgames.doomsdayserver.grouppurchasing.GroupPurchasingRouter;
import com.camelgames.doomsdayserver.grouppurchasing.GroupPurchasingService;
import com.camelgames.doomsdayserver.grouppurchasing.bean.centerdb.GroupPurchasingAct;
import com.camelgames.doomsdayserver.grouppurchasing.bean.gamedb.GroupPurchasingUserScore;
import com.camelgames.doomsdayserver.grouppurchasing.view.ViewGroupPurchasingScoreRank;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityAccumulateConsumeRuleMessage;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityAccumulatePaymentRuleMessage;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityRuleMessage;
import com.camelgames.doomsdayserver.messagepack.messages.activity.UserActivityMessage;
import com.camelgames.doomsdayserver.messagepack.messages.activity.UserPromoteTaskActivityMessage;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ViewOpenServerActivityDataMessage;
import com.camelgames.doomsdayserver.messagepack.messages.activity.cumulativelogin.ActivityCumulativeLoginRuleMessage;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCGsWebPaymentInvitation;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCActivityExchange;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCActivityLottery;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCActivityTurntable;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCAnswerQuestionSurvey;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCAnswerSurvey;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBrowsePackageLog;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCClaimMainCityBPReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCConsumeActivityBuy;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCConsumeActivityOpenChest;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCDoArtifactBossOp;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCDoCastleUpgradeOp;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCDoFirstPayOp;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCDoFollowCamelOp;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCDoLottery10Op;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCFeedItemToFeedBoxAct;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCFinishAnniCakeTask;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetAllianceRecharge;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetAnniCakeExtraReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetChristmasGift;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetConsumeActivityData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetCustomPayment;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetLabaActivityData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetLabaRewardLog;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetLoginActivityReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetUserPromoteTaskRewardActivity;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPlayLaba;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPopCommunity;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPopCommunityQuery;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPopCommunityReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPopExpireNotification;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCQueryAccumulateActivity;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCQueryAccumulateConsumeActivity;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCQueryAnniCake;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCQueryChristmasGift;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCQueryContinuePay;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCQueryFeedBoxAct;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCQueryFund;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCQueryImageText;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCQueryLoginActivityReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCQueryLoopMojo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCQueryMainCityBP;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCQueryNpc6Details;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCQueryOpenPower;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCQueryOpenServerActivity;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCQueryRealmTaskAct;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCQuerySurvey;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCQueryUserActivity;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCQueryUserPromoteTaskActivity;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCQueryUserQuestionSurvey;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCQueryUserWorldBoss;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCQueryWish;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCQueryWorldBossRank;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCRemoveNewTips;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCRewardAccumulate;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCRewardAccumulateConsume;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCRewardContinuePay;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCRewardContinuePayAcc;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCRewardFeedBox;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCRewardFund;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCRewardOpenPower;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCRewardRealmTaskAct;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCRewardWish;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSetCustomPayment;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSurpriseBoxJumpLog;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSurpriseBoxNewJumpLog;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSurpriseBoxNewQuery;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSurpriseBoxNewTakeReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSurpriseBoxOpen;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSurpriseBoxQuery;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSurpriseBoxTakeReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUnLockMojoLevelFeedBoxAct;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUpdateVersionActInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUpdateVersionActInfo.Response;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUpdateVersionGetReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUpgradeAnniCake;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCViewActivityDetail;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.cumulativelogin.RpcQueryCumulativeLoginActivity;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.cumulativelogin.RpcRewardCumulativeLogin;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.grouppurchasing.GroupPurchasingQuery;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.grouppurchasing.RPCGroupPurchasingDetails;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.grouppurchasing.RPCGroupPurchasingGetLotteryReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.grouppurchasing.RPCGroupPurchasingGetUserTaskReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.grouppurchasing.RPCGroupPurchasingLike;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.grouppurchasing.RPCGroupPurchasingLotteryResult;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.grouppurchasing.RPCGroupPurchasingOpenLottery;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.grouppurchasing.RPCGroupPurchasingQueryRank;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewActivityMonsterReward;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAllianceRecharge;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAnniCakeTask;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewArtifactBossBox;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewCastleUpgrade;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewContinueAccPay;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewContinuePay;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewCustomItem;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewFund;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLabaPlayDada;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLabaTopUser;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLoopMojo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewRealmTaskAct;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewRealmTaskActDay;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSurpriseBoxTask;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSurveyAnswerQuestion;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTicker;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.ActivityTipService;
import com.camelgames.doomsdayserver.service.AllianceTreasureActivityService;
import com.camelgames.doomsdayserver.service.ArtifactBossService;
import com.camelgames.doomsdayserver.service.CastleUpgradeActivityService;
import com.camelgames.doomsdayserver.service.CatchFishActivityService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.ContinuePayService;
import com.camelgames.doomsdayserver.service.FadeCardService;
import com.camelgames.doomsdayserver.service.FeedBoxActivityService;
import com.camelgames.doomsdayserver.service.FifthAnniversaryGiveFlowerService;
import com.camelgames.doomsdayserver.service.FollowCamelService;
import com.camelgames.doomsdayserver.service.FourthAnniversaryBpActivityService;
import com.camelgames.doomsdayserver.service.LabaService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.LoopMojoActivityService;
import com.camelgames.doomsdayserver.service.Lottery10Service;
import com.camelgames.doomsdayserver.service.MailService;
import com.camelgames.doomsdayserver.service.MainCityBPActivityService;
import com.camelgames.doomsdayserver.service.MonopolyService;
import com.camelgames.doomsdayserver.service.NewLotteryActivityService;
import com.camelgames.doomsdayserver.service.OpenCustomActivityService;
import com.camelgames.doomsdayserver.service.OpenFundActivityService;
import com.camelgames.doomsdayserver.service.OpenPowerActService;
import com.camelgames.doomsdayserver.service.OpenServerActivityService;
import com.camelgames.doomsdayserver.service.OpenWishActivityService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.SurpriseBoxNewService;
import com.camelgames.doomsdayserver.service.SurpriseBoxService;
import com.camelgames.doomsdayserver.service.TextService;
import com.camelgames.doomsdayserver.service.UpdateVersionActivityService;
import com.camelgames.doomsdayserver.service.UserFirstPayService;
import com.camelgames.doomsdayserver.service.UserRealmTaskService;
import com.camelgames.doomsdayserver.service.UserStatisticService;
import com.camelgames.doomsdayserver.service.UserSurveyQueAnsService;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.service.activity.ActivityConfManager;
import com.camelgames.doomsdayserver.service.activity.ActivityMonsterManager;
import com.camelgames.doomsdayserver.service.activity.ActivityService;
import com.camelgames.doomsdayserver.service.activity.common.AccumulateConsumeActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.AccumulatePaymentActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.AccumulatePaymentActivityManager.AccumulatePaymentActivityConf;
import com.camelgames.doomsdayserver.service.activity.common.AllianceRechargeActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.AnniversaryCakeActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.ArtifactBossActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.CastleUpgradeActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.ChristmasGiftActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.CommunityActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.ConsumeActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.ContinuePayActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.CrossLabaActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.ExpireNotificationActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.FeedBoxActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.FirstPayActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.FollowCamelActivityConf;
import com.camelgames.doomsdayserver.service.activity.common.FollowCamelActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.ImageTextActivityConf;
import com.camelgames.doomsdayserver.service.activity.common.ImageTextActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.KillMonsterExtraActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.LabaActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.LoginRewardActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.LoopConsumeActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.LoopPaymentActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.Lottery10ActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.MainCityBPActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.OpenFundActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.OpenPowerActManager;
import com.camelgames.doomsdayserver.service.activity.common.OpenWishActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.QuestionSurveyActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.RealmTaskActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.SurpriseBoxActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.SurpriseBoxNewActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.SurveyQueAnsActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.TurntableActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.UpdateVersionActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.UserPromoteTaskActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.WebPaymentInvitationActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.WorldBossActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.WorldBossNewActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.cumulativelogin.CumulativeLoginActivityManager;
import com.camelgames.doomsdayserver.service.activity.cycle.CycleGroupRankActManager;
import com.camelgames.doomsdayserver.service.activity.cycle.rankborad.CycleRankBoardService;
import com.camelgames.doomsdayserver.service.activity.item.ExchangeActivityManager;
import com.camelgames.doomsdayserver.service.activity.item.LotteryActivityManager;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.service.cumulativelogin.CumulativeLoginService;
import com.camelgames.doomsdayserver.service.items.ItemService;
import com.camelgames.doomsdayserver.service.kingdomwar.KingdomWarService;
import com.camelgames.doomsdayserver.service.rank.RankUnit;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.utils.StringUtil;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.RankingManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;
import java.util.stream.Collectors;

@RPCAnnotation
public class ActivityHandler {
    @RPCMethodAnnotation
    public RPCQueryAccumulateActivity.Response queryAccumulatePaymentActivity(RequestContext context, RPCQueryAccumulateActivity.Request request) {
        AccumulatePaymentActivityManager.instance.checkActivity();

        RPCQueryAccumulateActivity.Response response = new RPCQueryAccumulateActivity.Response();
        List<ActivityAccumulatePaymentRuleMessage> ruleList = new ArrayList<ActivityAccumulatePaymentRuleMessage>();
        UserInfo user = context.getUser();
        List<AccumulatePaymentRuleConf> confRuleList = AccumulatePaymentActivityManager.instance.getRuleList();
        UserAccumulatePaymentActivity accumulateActOpt = ActivityService.instance.getUserActivityByActivityId(UserAccumulatePaymentActivity.class, user.getId(),
                AccumulatePaymentActivityManager.instance.getCurrentActId());

        for (AccumulatePaymentRuleConf conf : confRuleList) {
            ActivityAccumulatePaymentRuleMessage currentMsg = new ActivityAccumulatePaymentRuleMessage();
            currentMsg.mojo = conf.getMojo();
            currentMsg.rewards = conf.getRewards();
            if (accumulateActOpt == null) {
                currentMsg.status = 0;
            } else {
            	if(accumulateActOpt.canReward(conf.getMojo())){
            		currentMsg.status = 1;
            	}

            	if(accumulateActOpt.hasGotReward(conf.getMojo())){
            		currentMsg.status = 2;
            	}
            }
            ruleList.add(currentMsg);
        }
        if (accumulateActOpt != null) {
            response.totalMojo = accumulateActOpt.getMojo();
        } else {
            response.totalMojo = 0;
        }
        response.desc = AccumulatePaymentActivityManager.instance.getDesc(user.getLanguage());
        response.activityName = AccumulatePaymentActivityManager.instance.getActivityName(user.getLanguage());
        response.ruleList = ruleList;
        return response;
    }

    @RPCMethodAnnotation
    public RPCQueryAccumulateConsumeActivity.Response queryAccumulateConsumeActivity(RequestContext context, RPCQueryAccumulateConsumeActivity.Request request) {
        Assertion.isTrue(AccumulateConsumeActivityManager.instance.hasValidAct(), RPCErrorType.ErrorActivityNoExists, "no accumulate consume activity");

        RPCQueryAccumulateConsumeActivity.Response response = new RPCQueryAccumulateConsumeActivity.Response();
        List<ActivityAccumulateConsumeRuleMessage> ruleList = new ArrayList<ActivityAccumulateConsumeRuleMessage>();
        UserInfo user = context.getUser();
        List<AccumulateConsumeRuleConf> confRuleList = AccumulateConsumeActivityManager.instance.getRuleList();
        UserAccumulateConsumeActivity accumulateActOpt = ActivityService.instance.getUserActivityByActivityId(UserAccumulateConsumeActivity.class, user.getId(),
                AccumulateConsumeActivityManager.instance.getCurrentActId());

        for (AccumulateConsumeRuleConf conf : confRuleList) {
            ActivityAccumulateConsumeRuleMessage currentMsg = new ActivityAccumulateConsumeRuleMessage();
            currentMsg.mojo = conf.getMojo();
            currentMsg.rewards = conf.getRewards();
            currentMsg.status = 0;
            if (accumulateActOpt != null) {
                if (accumulateActOpt.canReward(conf.getMojo())) {
                    currentMsg.status = 1;
                } else if (accumulateActOpt.hasGotReward(conf.getMojo())) {
                    currentMsg.status = 2;
                }
            }
            ruleList.add(currentMsg);
        }
        if (accumulateActOpt != null) {
            response.totalMojo = accumulateActOpt.getMojo();
        } else {
            response.totalMojo = 0;
        }
        response.desc = AccumulateConsumeActivityManager.instance.getDesc(user.getLanguage());
        response.activityName = AccumulateConsumeActivityManager.instance.getActivityName(user.getLanguage());
        response.ruleList = ruleList;
        return response;
    }

    @RPCMethodAnnotation
    public RPCViewActivityDetail.Response viewActivityDetail(RequestContext context, RPCViewActivityDetail.Request request) {
        RPCViewActivityDetail.Response response = new RPCViewActivityDetail.Response();
        long activityId = request.id;
        ActivityBaseConf conf = ActivityConfManager.instance.getActivityBaseConf(activityId);
        Assertion.notNull(conf, RPCErrorType.ErrorActivityNoExists, "activityId:" + activityId + " no conf");
        UserInfo user = context.getUser();
        response.desc = conf.getContent(user.getLanguage());
        if (conf.getType() == ActivityType.activityMonster) {
            List<List<Reward>> killRewardMap = ActivityMonsterManager.instance.getAllKilledMapRewards();
            ViewActivityMonsterReward actMonsterReward = new ViewActivityMonsterReward();
            actMonsterReward.killedRewards = killRewardMap;
            actMonsterReward.levelRewards = ActivityMonsterManager.instance.getLevelDamageRewards();
            response.rewardDetail = actMonsterReward;
            response.desc = conf.getContent(user.getLanguage());
            response.ruleStr = conf.getExtraText1(user.getLanguage());
        } else if (conf.getType() == ActivityType.TextActivity) {
            String url = conf.getLinkUrl(user.getLanguage());
            response.url = url;
        } else if (conf.getType() == ActivityType.cycleGroup) {
            // 大循环 发送排名奖励
            response.cycleRewardsTotal = CycleGroupRankActManager.instance.getTotalActivityRankRewards();
            response.cycleRewardsSub = CycleGroupRankActManager.instance.getSubActivityRankRewards();
            String content2 = conf.getContente2(user.getLanguage());
            if (content2 != null) {
                response.desc = content2;
            }
        } else if (conf.getType() == ActivityType.killMonsterExtra) {
            response.rewards = KillMonsterExtraActivityManager.instance.getActivityRewardsForShow(activityId);
            String desc = conf.getContent(user.getLanguage());
            if (! StringUtil.isNullOrTrimEmpty(desc)) {
                response.desc = desc;
            }
            String ruleStr = conf.getExtraText1(user.getLanguage());
            if (ruleStr != null) {
                response.ruleStr = ruleStr;
            }
            response.btnVisiable = KillMonsterExtraActivityManager.instance.getBtnVisiable(activityId);
        }
        return response;
    }

    @RPCMethodAnnotation
    public RPCQueryUserActivity.Response queryUserActivity(RequestContext context, RPCQueryUserActivity.Request request) {
        UserInfo user = context.getUser();

        int activityId = request.activityId;
        CycleGroupRankActivityConf activity = CycleGroupRankActManager.instance.getCurrentActivity();
        Assertion.notNull(activity, "activity %d not exist", activityId);

        UserActivityMessage message = new UserActivityMessage();
        message.userId = user.getId();
        message.activityId = activityId;
        message.activityType = activity.getBase().getType().id();
        message.data = JsonUtils.toString(Maps.newHashMap());
        message.isFinish = false;
        ActivityState state = ActivityService.instance.getActivityStatus(activity.getId());
        RPCQueryUserActivity.Response msg = new RPCQueryUserActivity.Response();
        if (state != null && state.isStarted() && activity.getBase().isValid() && activity.getBase().isEnable()) {

            int subId = request.subActivityId;
            SubActivityConf subConf = ((CycleGroupRankActivityConf) activity).getSubActivity(subId);
            RankUnit rankUnit = CycleRankBoardService.instance.findById(state.getValue1(), subConf.getTargetType(), user.getId());
            message.value1 = rankUnit.getScore();
            message.value2 = rankUnit.getScore() > 0 ? rankUnit.getIndex() : -1;
            int cycleNumber = state.getValue1();
            List<RankUnit> ranks = CycleRankBoardService.instance.topN(cycleNumber, subConf.getTargetType(), 100);
            List<ViewUserSimple> views = new ArrayList<>();
            for (RankUnit rank : ranks) {
                if (rank.getScore() == 0) {
                    break;
                }
                ViewUserSimple view = ViewService.instance.createLocalSimpleUserRank(rank);
                if (view != null) {
                    views.add(view);
                }
            }
            msg.ranks = views;

        } else {
            message.value1 = 0;
            message.value2 = -1;
        }

        msg.userActivity = message;
        return msg;
    }

    @RPCMethodAnnotation
    public RPCActivityLottery.Response activityLottery(RequestContext context, RPCActivityLottery.Request request) {
        UserInfo user = context.getUser();
        List<Reward> rewards = LotteryActivityManager.instance.lottery(user, request.activityId, request.id, request.count);

        RPCActivityLottery.Response msg = new RPCActivityLottery.Response();
        msg.rewards = rewards;
        return msg;
    }

    @RPCMethodAnnotation
    public RPCActivityExchange.Response activiryExchange(RequestContext context, RPCActivityExchange.Request request) {
        UserInfo user = context.getUser();
        RPCActivityExchange.Response msg = ExchangeActivityManager.instance.exchange(user, request.activityId, request.id, request.count);
        return msg;
    }

    @RPCMethodAnnotation
    public RPCActivityTurntable.Response activityTurntable(RequestContext context, RPCActivityTurntable.Request request) {
        RPCActivityTurntable.Response msg = new RPCActivityTurntable.Response();
        msg.rewards = TurntableActivityManager.instance.lottery(context.getUser(), request.activityId, request.poolId, request.times);
        return msg;
    }

    @RPCMethodAnnotation
    public RPCGetConsumeActivityData.Response getConsumeActivityData(RequestContext context, RPCGetConsumeActivityData.Request request) {
        RPCGetConsumeActivityData.Response msg = ConsumeActivityManager.instance.getUserData(context.getUser());
        return msg;
    }

    @RPCMethodAnnotation
    public RPCConsumeActivityBuy.Response consumeActivityBuy(RequestContext context, RPCConsumeActivityBuy.Request request) {
        RPCConsumeActivityBuy.Response msg = ConsumeActivityManager.instance.buy(context.getUser(), request.activityId, request.count, request.useMojo);
        return msg;
    }

    @RPCMethodAnnotation
    public void RPCConsumeActivityOpenChest(RequestContext context, RPCConsumeActivityOpenChest.Request request) {
        ConsumeActivityManager.instance.openChest(context.getUser(), request.index);

    }

    @RPCMethodAnnotation
    public RPCGetLabaActivityData.Response getLabaActivityData(RequestContext context, RPCGetLabaActivityData.Request request) {
        if (CrossLabaActivityManager.instance.getActById(request.activityId) != null) {
            return CrossLabaRouter.getLabaActivityData(context, request);
        }
        RPCGetLabaActivityData.Response response = new RPCGetLabaActivityData.Response();
        UserInfo user = context.getUser();
        LabaActivityConf conf = LabaActivityManager.instance.getActivity(request.activityId);
        Assertion.notNull(conf, RPCErrorType.ErrorDataError, "user laba activity is finished");

        LabaActivityData labaActivity = LabaService.instance.getLabaActivity(conf.getId());
        Assertion.notNull(labaActivity, RPCErrorType.ErrorDataError, "laba activity data is null");

        UserLabaActivityData userData = LabaService.instance.getUserLabaActivityData(user.getId(), request.activityId);
        if (userData == null) {
            userData = new UserLabaActivityData();
            userData.setUserId(user.getId());
            userData.setActivityId(request.activityId);
            LabaService.instance.create(userData);
        } else {
            if (!GameUtility.isIntTimeSameDate(userData.getLastTime(), Time.nowInt())) {
                userData.setDayCount(0);
            }
        }
        response.dayPlayMaxCount = conf.getDayPlayMaxCount();
        response.gid = conf.getGid();
        response.payMojo = conf.getPayMojo();
        response.payCount = conf.getPayCount();
        response.openLevel = conf.getOpenLevel();
        for (LabaConf c : conf.getLabaList()) {
            response.pool.add(new Reward(c.getGid(), c.getLevel(), c.getCount()));
        }
        response.userData = LabaActivityManager.instance.getLabaUserDataView(user.getId(), request.activityId, true);
        com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPhase3.QueryLabaTimesRewardViewResponse labaTimes =
                com.camelgames.doomsdayserver.gameplay13885.Phase3GameplayService.instance.queryLabaTimesRewardView(user, request.activityId);
        response.stageRewards = labaTimes.stages;
        response.curPlayTimes = labaTimes.curPlayTimes;
        response.nextPlayTimes = labaTimes.nextStageTimes;
        return response;
    }

    @RPCMethodAnnotation
    public RPCPlayLaba.Response playLaba(RequestContext context, RPCPlayLaba.Request request) {
        if (CrossLabaActivityManager.instance.getActById(request.activityId) != null) {
            return CrossLabaRouter.playLaba(context, request);
        }
        RPCPlayLaba.Response response = new RPCPlayLaba.Response();
        UserInfo user = context.getUser();
        ViewLabaPlayDada rewardData = LabaService.instance.playLaba(user, request.activityId, request.useMojo);
        response.reward_count = rewardData.count;
        response.reward = rewardData.reward;
        if (rewardData.reward != null && (rewardData.reward.getId() == GlobalType.labaGemAward.getId() || rewardData.rewardId == GlobalType.freeMojo.getId())) {
            try {
                ViewLabaTopUser tuser = new ViewLabaTopUser();
                tuser.user = ViewService.instance.createSimplestUserInfoView(user.getId());
                tuser.time = Time.nowInt();
                tuser.count = rewardData.reward.getCount() * rewardData.count;
                LabaActivityManager.instance.refreshTopUserCatch(tuser);
            } catch (Exception e) {
                LoggerService.error("play laba set current gem award user error.", e);
            }
            response.userData = LabaActivityManager.instance.getLabaUserDataView(user.getId(), request.activityId, true);
        } else {
            response.userData = LabaActivityManager.instance.getLabaUserDataView(user.getId(), request.activityId, false);
        }
        com.camelgames.doomsdayserver.gameplay13885.Phase3GameplayService.instance.recordLabaPlay(user.getId(), request.activityId);
        com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPhase3.QueryLabaTimesRewardViewResponse labaTimes =
                com.camelgames.doomsdayserver.gameplay13885.Phase3GameplayService.instance.queryLabaTimesRewardView(user, request.activityId);
        response.stageRewards = labaTimes.stages;
        response.curPlayTimes = labaTimes.curPlayTimes;
        response.nextPlayTimes = labaTimes.nextStageTimes;

        return response;
    }

    @RPCMethodAnnotation
    public RPCQueryOpenServerActivity.Response queryOpenServerActivity(RequestContext context, RPCQueryOpenServerActivity.Request request) {
        UserInfo user = context.getUser();
        OpenServerActivityConf currentAct = OpenServerActivityService.instance.getCurrentValidAct(user.getId());
        Assertion.notNull(currentAct, RPCErrorType.ErrorDataError, "user %d activity not exists", user.getId());

        List<UserOpenServerActivityStar> stars = OpenServerActivityService.instance.findStars(user.getId(), currentAct.getId());
        Assertion.isTrue(stars.size() > 0, RPCErrorType.ErrorDataError, "user %d activity %d star error", user.getId(), currentAct.getId());

        UserOpenServerActivityFlag flag = OpenServerActivityService.instance.findFlag(user.getId(), currentAct.getId());
        Assertion.notNull(flag, RPCErrorType.ErrorDataError, "user %d activity %d flag error", user.getId(), currentAct.getId());

        int finishStar = 0;
        List<OpenServerActType> actTypeList = Lists.newArrayList(OpenServerActType.CityLevel, OpenServerActType.DefeatMonstersandRuins, OpenServerActType.GatherResource,
                OpenServerActType.ActivateVIPAndMonthlyCard, OpenServerActType.AllianceHelpAndDonation,
                OpenServerActType.Hero);
        List<OpenServerStarType> starTypeList = Lists.newArrayList(OpenServerStarType.One, OpenServerStarType.Two, OpenServerStarType.Three);
        List<ViewOpenServerActivityDataMessage> data = Lists.newArrayList();
        for (OpenServerActType act : actTypeList) {
            ViewOpenServerActivityDataMessage msg = new ViewOpenServerActivityDataMessage();
            for (OpenServerStarType starIdx : starTypeList) {
                OpenServerActivityRuleConf rule = currentAct.getRule(act, starIdx);
                UserOpenServerActivityStar star = OpenServerActivityService.instance.findStar(user.getId(), currentAct.getId(), rule);
                msg.group = star.getGid();
                switch (starIdx) {
                case One:
                    msg.target1 = rule.getCount();
                    msg.progress1 = star.getTarget();
                    msg.star1 = star.isFinish();
                    msg.reward1 = rule.getReward();
                    break;
                case Two:
                    msg.target2 = rule.getCount();
                    msg.progress2 = star.getTarget();
                    msg.star2 = star.isFinish();
                    msg.reward2 = rule.getReward();
                    break;
                case Three:
                    msg.target3 = rule.getCount();
                    msg.progress3 = star.getTarget();
                    msg.star3 = star.isFinish();
                    msg.reward3 = rule.getReward();
                    break;
                }
                if (star.isFinish()) {
                    finishStar += 1;
                }
            }
            data.add(msg);
        }

        RPCQueryOpenServerActivity.Response response = new RPCQueryOpenServerActivity.Response();
        response.totalStar = stars.size();
        response.finishStar = finishStar;
        response.totalRewards = currentAct.getTotalRewards();
        response.ruleList = data;
        response.leftTime = (int) ((flag.getEnterTime() + currentAct.getFinishHour() * Time.Hour - Time.nowLong()) / Time.Second);
        return response;
    }

    @RPCMethodAnnotation
    public RPCQueryNpc6Details.Response queryNpc6Deatils(RequestContext context, RPCQueryNpc6Details.Request request) {
        RPCQueryNpc6Details.Response response = new RPCQueryNpc6Details.Response();
        NpcConf conf = NpcConfManager.getInstance().getNpcConfig(request.gid, request.level);
        if (conf != null) {
            response.soliders = GameUtility.convertMapToIntList(conf.getSoldiers());
        }
        return response;
    }

    @RPCMethodAnnotation
    public RPCQueryUserQuestionSurvey.Response queryUserQuestionSurvey(RequestContext context, RPCQueryUserQuestionSurvey.Request request) {
        RPCQueryUserQuestionSurvey.Response response = new RPCQueryUserQuestionSurvey.Response();
        response.question = QuestionSurveyActivityManager.instance.getUserQuestionSurveyItem(context.getUser());
        return response;
    }

    @RPCMethodAnnotation
    public RPCAnswerQuestionSurvey.Response answerQuestionSurvey(RequestContext context, RPCAnswerQuestionSurvey.Request request) {
        RPCAnswerQuestionSurvey.Response response = new RPCAnswerQuestionSurvey.Response();
        response.question = QuestionSurveyActivityManager.instance.answer(context.getUser(), request.questionId, request.answerIndex);
        return response;
    }

    @RPCMethodAnnotation
    public RPCGetUserPromoteTaskRewardActivity.Response getUserPromoteTaskReward(RequestContext context, RPCGetUserPromoteTaskRewardActivity.Request request) {
        UserInfo user = context.getUser();
        UserPromoteTaskActivityConf conf = UserPromoteTaskActivityManager.instance.geActivityConf(request.activityId);
        Assertion.notNull(conf, RPCErrorType.ErrorDataError, "user %d activity %d UserPromoteTaskActivityConf is null error", user.getId(), request.activityId);

        UserPromoteTaskActivity actData = ActivityService.instance.getUserPromoteTaskActivity(user, request.activityId);
        Assertion.notNull(actData, RPCErrorType.ErrorDataError, "user %d activity %d UserPromoteTaskActivity data is null error", user.getId(), request.activityId);

        Assertion.isFalse(actData.getRewards().contains(request.score), RPCErrorType.ErrorDataError, "user %d activity %d UserPromoteTaskActivity reward %d is send error", user.getId(),
                request.activityId, request.score);
        Assertion.isTrue(actData.getScore() >= request.score, RPCErrorType.ErrorDataError, "user %d activity %d UserPromoteTaskActivity reward %d  score is low error", user.getId(),
                request.activityId, request.score);
        RewardConf rewardConf = conf.getReward(request.score);
        Assertion.notNull(rewardConf, RPCErrorType.ErrorDataError, "user %d activity %d UserPromoteTaskActivity reward %d  reward conf is null error", user.getId(), request.activityId, request.score);

        RewardService.getInstance().giveRewards(user, rewardConf.rewards);
        actData.addReward(request.score);
        ActivityService.instance.update(actData);
        CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
        RPCGetUserPromoteTaskRewardActivity.Response response = new RPCGetUserPromoteTaskRewardActivity.Response();
        response.activityData = UserPromoteTaskActivityManager.instance.getTaskMessage(user, request.activityId);
        return response;
    }

    @RPCMethodAnnotation
    public RPCQueryUserPromoteTaskActivity.Response queryUserPromoteTaskActivity(RequestContext context, RPCQueryUserPromoteTaskActivity.Request request) {
        UserInfo user = context.getUser();
        UserPromoteTaskActivityConf conf = UserPromoteTaskActivityManager.instance.geActivityConf(request.activityId);
        if (conf == null) {
            return null;
        }
        RPCQueryUserPromoteTaskActivity.Response response = new RPCQueryUserPromoteTaskActivity.Response();
        response.activityData = UserPromoteTaskActivityManager.instance.getTaskMessage(user, conf.getBase().getId());
        return response;
    }

    @RPCMethodAnnotation
    public RPCQueryFund.Response queryFund(RequestContext context, RPCQueryFund.Request request) {
        UserInfo user = context.getUser();

        OpenFundActivityService.instance.tryRefreshFundData(user.getId());

        UserOpenFundActivity fund = OpenFundActivityService.instance.findFund(user.getId());
        Assertion.notNull(fund, RPCErrorType.ErrorDataError, "user %d has no fund");

        OpenFundActivityConf currentAct = OpenFundActivityManager.instance.getActById(fund.getActivityId());
        Assertion.notNull(currentAct, RPCErrorType.ErrorActivityNoExists, "user %d has no fund activity %d", user.getId(), fund.getActivityId());

        int cityLevel = CityService.instance.getCityLevel(user.getId());

        List<ViewFund> funds = Lists.newArrayList();
        for (OpenFundActivityRewardConf conf : currentAct.getRulesList()) {
            ViewFund view = new ViewFund();
            view.level = conf.getLevel();
            view.rewards = conf.getReward();
            view.take = 0;
            if (fund.getGid() > 0) {
                if (fund.getLevels().contains(conf.getLevel())) {
                    view.take = 2;
                } else if (cityLevel >= conf.getLevel()) {
                    view.take = 1;
                }
            }else {
            	if(cityLevel >= conf.getLevel()) {
            		view.take = 1;
            	}
            }
            funds.add(view);
        }
        RPCQueryFund.Response response = new RPCQueryFund.Response();
        response.funds = funds;
        response.buy = fund.getGid() > 0 ? 1 : 0;

        CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
        return response;
    }

    @RPCMethodAnnotation
    public void rewardFund(RequestContext context, RPCRewardFund.Request request) {
        UserInfo user = context.getUser();

        UserOpenFundActivity fund = OpenFundActivityService.instance.findFund(user.getId());
        Assertion.notNull(fund, RPCErrorType.ErrorDataError, "user %d has no fund");

        OpenFundActivityConf currentAct = OpenFundActivityManager.instance.getActById(fund.getActivityId());
        Assertion.notNull(currentAct, RPCErrorType.ErrorActivityNoExists, "user %d has no fund activity %d", user.getId(), fund.getActivityId());

        int cityLevel = CityService.instance.getCityLevel(user.getId());

        for (OpenFundActivityRewardConf conf : currentAct.getRulesList()) {
            if (conf.getLevel() != request.level || fund.getLevels().contains(request.level))
                continue;
            Assertion.isTrue(cityLevel >= request.level, RPCErrorType.ErrorDataError, " user %d city level limit");
            fund.addCityLevel(request.level);
            OpenFundActivityService.instance.updateFund(fund);
            RewardService.getInstance().giveRewards(user, conf.getReward());
        }
        CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());

        boolean allFinish = true;
        for (OpenFundActivityRewardConf conf : currentAct.getRulesList()) {
            if (!fund.getLevels().contains(conf.getLevel())) {
                allFinish = false;
                break;
            }
        }
        if (allFinish) {
            CommonResponse.addDeleteView(user.getId(), ActivityExhibitionItem.class, fund.getActivityId());
        }
    }

    @RPCMethodAnnotation
    public RPCQueryWish.Response queryWish(RequestContext context, RPCQueryWish.Request request) {
        RPCQueryWish.Response response = new RPCQueryWish.Response();
        response.wish = OpenWishActivityService.instance.getCurrentView(context.getUser().getId());
        return response;
    }

    @RPCMethodAnnotation
    public RPCRewardWish.Response rewardWish(RequestContext context, RPCRewardWish.Request request) {
        UserInfo user = context.getUser();

        List<UserOpenWishActivity> wishes = OpenWishActivityService.instance.findWishs(user.getId());
        Assertion.isTrue(wishes.size() > 0, RPCErrorType.ErrorDataError, "user %d wish activity is null", user.getId());

        long actId = wishes.get(0).getActivityId();
        OpenWishActivityConf conf = OpenWishActivityManager.instance.getActById(actId);
        Assertion.notNull(conf, RPCErrorType.ErrorDataError, "user %d wish activity %d is null", user.getId(), actId);

        List<Integer> unfinishedLevel = Lists.newArrayList();
        for (OpenWishActivityRewardConf rule : conf.getRulesList()) {
            if (OpenWishActivityService.instance.isFinish(actId, rule, wishes))
                continue;
            unfinishedLevel.add(rule.getLevel());
        }
        Assertion.isTrue(unfinishedLevel.size() > 0, RPCErrorType.ErrorDataError, "user %d wish activity %d is all finsihed", user.getId(), actId);

        int min = GameUtility.min(unfinishedLevel);
        Assertion.isTrue(min == request.level, RPCErrorType.ErrorDataError, "user %d wish activity %d leve %d is finsihed ", user.getId(), actId, request.level);

        OpenWishActivityRewardConf minRule = null;
        for (OpenWishActivityRewardConf rule : conf.getRulesList()) {
            if (rule.getLevel() == min) {
                minRule = rule;
            }
        }

        int returnMojo = 0;
        for (UserOpenWishActivity wish : wishes) {
            if (wish.getActivityId() == actId && wish.getLevel() == min && !wish.isFinish()) {
                returnMojo = minRule.randomMojo();

                RewardService.getInstance().pay(user, GlobalType.freeMojo.id(), minRule.getCost(), false);
                RewardService.getInstance().giveReward(user, GlobalType.freeMojo.id(), returnMojo, 0, false);

                wish.setPay(minRule.getCost());
                wish.setWin(returnMojo);
                wish.setRewardTime(Time.nowInt());
                OpenWishActivityService.instance.updateWish(wish);

                if (returnMojo == minRule.max()) { // 发送跑马灯
                    ViewTicker ticker = new ViewTicker();
                    ticker.type = TickerNoticeType.MaxWish.id();
                    ticker.value1 = "" + user.getName();
                    ticker.value2 = "" + minRule.getCost();
                    ticker.value3 = "" + returnMojo;
                    KingdomWarService.instance.addTicker(ticker);
                }
            }
        }

        RPCRewardWish.Response response = new RPCRewardWish.Response();
        response.reward = returnMojo;
        response.wish = OpenWishActivityService.instance.getCurrentView(user.getId());
        if (response.wish.level == -1) {
            CommonResponse.addDeleteView(user.getId(), ActivityExhibitionItem.class, actId);

            int totalMojo = 0;
            int costMojo = 0;
            for (UserOpenWishActivity wish : wishes) {
                if (wish.getActivityId() == actId) {
                    totalMojo += wish.getWin();
                    costMojo += wish.getPay();
                }
            }

            String title = conf.getMailTitle(user.getLanguage());
            String content = conf.getMailContent(user.getLanguage());
            if (!StringUtil.isNullOrTrimEmpty(title) && !StringUtil.isNullOrTrimEmpty(content)) {

                content = new MessageFormat(content).format(new Object[] { costMojo, totalMojo });
                SysMail mail = new SysMail();
                mail.setReceiver(user.getId());
                mail.setUserId(user.getId());
                mail.setMailType(MailType.SysAnno);

                MailText titleText = TextService.instance.createMailText(MailTextType.Title, user.getLanguage(), title);
                mail.setTitle(titleText.getId());

                MailText contentText = TextService.instance.createMailText(MailTextType.Content, user.getLanguage(), content);
                mail.setContent(contentText.getId());

                mail.setStart(0);
                mail.setEnd(0);
                MailService.instance.createNewMail(mail);
            }
        }
        return response;
    }

    @RPCMethodAnnotation
    public RPCQueryLoopMojo.Response queryLoopMojo(RequestContext context, RPCQueryLoopMojo.Request request) {
        UserInfo user = context.getUser();

        LoopMojoActivityConf conf = null;
        for (LoopMojoActivityConf l : LoopConsumeActivityManager.instance.getCurrentActivityList()) {
            if (l.getId() == request.activityId) {
                conf = l;
            }
        }
        for (LoopMojoActivityConf l : LoopPaymentActivityManager.instance.getCurrentActivityList()) {
            if (l.getId() == request.activityId) {
                conf = l;
            }
        }
        Assertion.notNull(conf, RPCErrorType.ErrorDataError, "user %d query loop mojo act %d not exists", user.getId(), request.activityId);

        LoopMojoActivityService.instance.refresh(user.getId());

        int count = 0;
        List<ViewLoopMojo> list = Lists.newArrayList();
        for (LoopMojoActivityRewardConf rule : conf.getRules()) {
            UserLoopMojoActivity flag = LoopMojoActivityService.instance.findAct(user.getId(), conf.getId(), rule.getLevel());
            if (flag != null) {
                ViewLoopMojo view = new ViewLoopMojo();
                view.level = rule.getLevel();
                view.maxTimes = rule.getCount();
                view.condition = rule.getMojo();
                view.takeTimes = flag.getTimes();
                view.rewards = rule.getRewards();
                list.add(view);
                count = flag.getTotal();
            }
        }
        Collections.sort(list, new Comparator<ViewLoopMojo>() {
            @Override
            public int compare(ViewLoopMojo o1, ViewLoopMojo o2) {
                return o1.condition - o2.condition;
            }
        });
        RPCQueryLoopMojo.Response response = new RPCQueryLoopMojo.Response();
        response.list = list;
        response.count = count;
        response.text = conf.getText(user.getLanguage());
        return response;
    }

    @RPCMethodAnnotation
    public void setCustomPayment(RequestContext context, RPCSetCustomPayment.Request request) {
        UserInfo user = context.getUser();
        List<Integer> showList = request.list;
        List<UserOpenCustomActivity> customs = OpenCustomActivityService.instance.findCustoms(user.getId(), request.gid);
        Assertion.isTrue(customs.size() > 0, RPCErrorType.ErrorDataError, "user %d custom activity is null", user.getId());

        int totalLimit = 0;
        for (UserOpenCustomActivity custom : customs) {
            for (int idx = 0; idx < showList.size(); idx += 4) {
                int rewardGid = showList.get(idx);
                int rewardLevel = showList.get(idx + 1);
                int rewardCount = showList.get(idx + 2);
                int rewardNum = showList.get(idx + 3);
                if (rewardGid == custom.getGid() && rewardLevel == custom.getLevel()) {
                    Assertion.isTrue(custom.getMax() >= rewardNum, RPCErrorType.ErrorDataError, "user %d custom activity reward limit error, gid %d level %d count %d cur %d max %d", user.getId(),
                            rewardGid, rewardLevel, rewardCount, rewardNum, custom.getMax());
                    custom.setCur(rewardNum);
                    OpenCustomActivityService.instance.updateCustom(custom);
                }
            }
            totalLimit = custom.getTotal();
        }
        int total = 0;
        for (UserOpenCustomActivity custom : customs) {
            total += custom.getCur();
        }
        Assertion.isTrue(totalLimit >= total, RPCErrorType.ErrorDataError, "user %d cusomt activity reward total error, sum %d  total %d", user.getId(), total, totalLimit);
    }

    @RPCMethodAnnotation
    public RPCGetCustomPayment.Response getCustomPayment(RequestContext context, RPCGetCustomPayment.Request request) {
        UserInfo user = context.getUser();
        Map<Integer, ViewCustomItem> map = Maps.newHashMap();
        List<UserOpenCustomActivity> customs = OpenCustomActivityService.instance.findCustoms(user.getId());
        for (UserOpenCustomActivity custom : customs) {
            if (custom.hasRewarded())
                continue;
            ViewCustomItem item = map.get(custom.getPack());
            if (item == null) {
                item = new ViewCustomItem();
                item.gid = custom.getPack();
                item.max = custom.getTotal();
                map.put(custom.getPack(), item);
            }
            item.list.addAll(custom.getShowList());
        }
        RPCGetCustomPayment.Response resp = new RPCGetCustomPayment.Response();
        resp.packs = Lists.newArrayList(map.values());
        return resp;
    }

    @RPCMethodAnnotation
    public RPCQueryOpenPower.Response queryOpenPower(RequestContext context, RPCQueryOpenPower.Request request) {
        UserInfo user = context.getUser();

        OpenPowerActService.instance.refreshPower(user.getId());

        UserStatisticService.instance.refreshPower(user);

        UserOpenPowerActInfo actInfo = OpenPowerActService.instance.findCurActInfo();
        Assertion.notNull(actInfo, RPCErrorType.ErrorDataError, "user %d can not find current open power act info", user.getId());

        OpenPowerActConf actConf = OpenPowerActManager.instance.getActById(actInfo.getActivityId());
        Assertion.notNull(actConf, RPCErrorType.ErrorDataError, "user %d can not find open power act %d", user.getId(), actInfo.getActivityId());

        WorldUser wu = WorldUserManager.getInstance().getUserRead(user.getId());

        RankUnit rankUnit = RankingManager.instance.get(RankInfoType.UserPower).findById(user.getId());

        UserPromoteTaskActivityMessage data = new UserPromoteTaskActivityMessage();
        for (OpenPowerActTaskConf taskConf : actConf.getTasks()) {
            UserOpenPowerActTask task = OpenPowerActService.instance.findTask(user.getId(), actInfo.getActivityId(), taskConf.getPower());
            if (task != null) {
                int targetValue = (int) task.getTargetValue();
                ActivityRuleMessage rule = new ActivityRuleMessage();
                rule.target = targetValue;
                rule.rewards = taskConf.getReward();
                data.rules.add(rule);

                if (task.isFinish() && !task.isReward()) {
                    data.canRewards.add(targetValue);
                }

                if (task.isReward()) {
                    data.sendRewards.add(targetValue);
                }
            }
        }
        data.canRewards.removeAll(data.sendRewards);

        List<AllianceBossRankRewardConf> rewardList = Lists.newArrayList();
        for (OpenPowerActRankConf conf : actConf.getRanks()) {
            AllianceBossRankRewardConf view = new AllianceBossRankRewardConf();
            view.setRank(conf.getMin());
            view.setEndRank(conf.getMax());
            view.setRewards(conf.getReward());
            rewardList.add(view);
        }

        RPCQueryOpenPower.Response resp = new RPCQueryOpenPower.Response();
        resp.rank = rankUnit == null ? 0 : rankUnit.getIndex();
        resp.power = wu.getPower();
        resp.activityData = data;
        resp.reward = rewardList;
        resp.desc = actConf.getBase().getContent(user.getLanguage());
        return resp;
    }

    @RPCMethodAnnotation
    public RPCRewardOpenPower.Response rewardOpenPower(RequestContext context, RPCRewardOpenPower.Request request) {
        UserInfo user = context.getUser();

        OpenPowerActService.instance.refreshPower(user.getId());

        UserStatisticService.instance.refreshPower(user);

        UserOpenPowerActInfo actInfo = OpenPowerActService.instance.findCurActInfo();
        Assertion.notNull(actInfo, RPCErrorType.ErrorDataError, "user %d current act is null", user.getId());

        OpenPowerActConf actConf = OpenPowerActManager.instance.getActById(actInfo.getActivityId());
        Assertion.notNull(actConf, RPCErrorType.ErrorDataError, "user %d current act is null", user.getId());
        for (OpenPowerActTaskConf taskConf : actConf.getTasks()) {
            if (taskConf.getPower() != request.power)
                continue;
            UserOpenPowerActTask task = OpenPowerActService.instance.findTask(user.getId(), actInfo.getActivityId(), taskConf.getPower());
            if (task == null || task.isReward())
                continue;
            task.setRewardTime(Time.nowLong());
            OpenPowerActService.instance.updateTask(task);
            RewardService.getInstance().giveRewards(user, taskConf.getReward());
        }

        CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());

        RPCRewardOpenPower.Response resp = new RPCRewardOpenPower.Response();
        return resp;
    }

    @RPCMethodAnnotation
    public RPCQueryRealmTaskAct.Response queryRealmTaskAct(RequestContext context, RPCQueryRealmTaskAct.Request request) {
        UserInfo user = context.getUser();
        RealmTaskActivityConf actConf = RealmTaskActivityManager.instance.getActById(request.activityId);
        Assertion.notNull(actConf, RPCErrorType.ErrorDataError, "user %d realm task is null", user.getId());
        CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
        RPCQueryRealmTaskAct.Response resp = new RPCQueryRealmTaskAct.Response();

        long now = Time.nowLong();
        long maxTime = 0;
        List<UserRealmTaskIdx> tasks = UserRealmTaskService.instance.findOrCreateTaskIdxs(user.getId(), actConf.getId());
        List<Long> startTimeList = Lists.newArrayList();
        for (UserRealmTaskIdx task : tasks) {
            if (!startTimeList.contains(task.getStartTime())) {
                startTimeList.add(task.getStartTime());
            }
            maxTime = Math.max(maxTime, task.getEndTime());
        }

        Map<Integer, ViewRealmTaskActDay> dayMap = Maps.newHashMap();
        for (UserRealmTaskIdx task : tasks) {
            int day = startTimeList.indexOf(task.getStartTime()) + 1;

            ViewRealmTaskActDay viewDay = dayMap.containsKey(day) ? dayMap.get(day) : null;
            if (viewDay == null) {
                viewDay = new ViewRealmTaskActDay();
                viewDay.day = day;
                dayMap.put(day, viewDay);
            }
            if (task.getEndTime() <= now) {
                viewDay.cur = 0;
            } else if (task.getStartTime() <= now && now < task.getEndTime()) {
                viewDay.cur = 1;
            } else if (now <= task.getStartTime()) {
                viewDay.cur = 2;
            }
            if (now >= maxTime) {
                viewDay.cur = 3;
            }

            RealmTaskRewardConf rwdConf = actConf.getConfMap().get(task.getTaskId());
            if (rwdConf == null)
                continue;
            ViewRealmTaskAct view = new ViewRealmTaskAct();
            view.dbid = task.getId();
            view.id = rwdConf.getIdx();
            view.img = rwdConf.getImage();
            view.title = actConf.getTaskDesc(rwdConf.getTargetType(), user.getLanguage());
            view.curValue = task.getCurVal();
            if (rwdConf.getTargetLvl() > 0)
                view.tarLvl = rwdConf.getTargetLvl();
            view.tarValue = task.getTarVal();
            view.rewards = rwdConf.getRewards();
            if (task.isReward()) {
                view.rewarded = 3;
            } else {
                if (task.isComplete()) {
                    view.rewarded = 2;
                } else {
                    view.rewarded = 1;
                }
            }
            view.type = rwdConf.getTargetType().id();
            if (rwdConf.getTaskJumpId() != 0) {
                view.jump = rwdConf.getTaskJumpId();
            }
            viewDay.tasks.add(view);
        }
        resp.days = Lists.newArrayList(dayMap.values());
        resp.timeLeft = actConf.getBase().getEndTime() - Time.nowInt();
        return resp;
    }

    @RPCMethodAnnotation
    public RPCRewardRealmTaskAct.Response rewardRealmTaskAct(RequestContext context, RPCRewardRealmTaskAct.Request request) {
        UserInfo user = context.getUser();
        RealmTaskActivityConf actConf = RealmTaskActivityManager.instance.getActById(request.activityId);
        Assertion.notNull(actConf, RPCErrorType.ErrorDataError, "user %d realm task is null", user.getId());

        List<UserRealmTaskIdx> tasks = UserRealmTaskService.instance.findOrCreateTaskIdxs(user.getId(), actConf.getId());
        for (UserRealmTaskIdx task : tasks) {
            RealmTaskRewardConf rwdConf = actConf.getConfMap().get(task.getTaskId());
            if (task.getId() == request.dbid && !task.isReward() && task.isComplete() && rwdConf != null) {
                task.setRewardTime(Time.nowInt());
                UserRealmTaskService.instance.updateTask(task);
                RewardService.getInstance().giveRewards(user, rwdConf.getRewards());
            }
        }
        CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
        RPCRewardRealmTaskAct.Response resp = new RPCRewardRealmTaskAct.Response();
        return resp;
    }

    @RPCMethodAnnotation
    public RPCDoFirstPayOp.Response doFirstPayOp(RequestContext context, RPCDoFirstPayOp.Request request) {
        UserInfo user = context.getUser();
        UserFirstPayService.instance.refreshFirstPay(user);
        FirstPayActivityConf curAct = FirstPayActivityManager.instance.getCurrentActivity();
        Assertion.notNull(curAct, RPCErrorType.ErrorDataError, "user %d first pay act is null", user.getId());

        UserFirstPayActivity firstPay = UserFirstPayService.instance.findFirstPay(user.getId(), curAct.getId());
        Assertion.notNull(firstPay, RPCErrorType.ErrorDataError, "user %d first pay is null", user.getId());
        if (request.opType == 1) {

        } else if (request.opType == 2) {
            Assertion.isTrue(firstPay.canRewardFirstPay(), RPCErrorType.ErrorDataError, "user %d first pay cannot reward", user.getId());
            Assertion.isFalse(firstPay.hasRewardFirstPay(), RPCErrorType.ErrorDataError, "user %d first pay has reward", user.getId());
            firstPay.setRewardTime(Time.nowInt());
            UserFirstPayService.instance.updateFirstPay(firstPay);
            RewardService.getInstance().giveRewards(user, curAct.getFirstPayRewards());
        } else if (request.opType == 3) {
            Assertion.isTrue(FadeCardService.instance.hasBuyMonthCard(user.getId()), RPCErrorType.ErrorDataError, "user %d first pay cannot reward", user.getId());
            Assertion.isFalse(firstPay.hasRewardMonthCard(), RPCErrorType.ErrorDataError, "user %d first pay has reward", user.getId());
            firstPay.setMonthCard(Time.nowInt());
            UserFirstPayService.instance.updateFirstPay(firstPay);
            RewardService.getInstance().giveRewards(user, curAct.getMonthCardRewards());
        } else if (request.opType == 4) {
            Assertion.isTrue(FadeCardService.instance.hasBuyFadeCard(user.getId()), RPCErrorType.ErrorDataError, "user %d first pay cannot reward", user.getId());
            Assertion.isFalse(firstPay.hasRewardFadeCard(), RPCErrorType.ErrorDataError, "user %d first pay has reward", user.getId());
            firstPay.setFadeCard(Time.nowInt());
            UserFirstPayService.instance.updateFirstPay(firstPay);
            RewardService.getInstance().giveRewards(user, curAct.getFadeCardRewards());
        }
        CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
        UserFirstPayService.instance.tryDeleteFirstPayAct(user.getId());

        RPCDoFirstPayOp.Response resp = new RPCDoFirstPayOp.Response();
        resp.mojo = curAct.getShowMojo();
        resp.rewards = curAct.getFirstPayRewards();
        resp.status = 1;
        resp.monthCardShowMojo = curAct.getMonthCardShowMojo();
        resp.fadeCardShowMojo = curAct.getFadeCardShowMojo();
        if (firstPay.canRewardFirstPay()) {
            resp.status = 2;
        }
        if (firstPay.hasRewardFirstPay()) {
            resp.status = 3;
        }
        if (curAct.isHideFirstPayAct()) {
            resp.mojo = null;
            resp.rewards = null;
            resp.status = null;
        }
        resp.monthCardStatus = 1;
        if (FadeCardService.instance.hasBuyMonthCard(user.getId())) {
            resp.monthCardStatus = 2;
        }
        if (firstPay.hasRewardMonthCard()) {
            resp.monthCardStatus = 3;
        }
        resp.fadeCardStatus = 1;
        if (FadeCardService.instance.hasBuyFadeCard(user.getId())) {
            resp.fadeCardStatus = 2;
        }
        if (firstPay.hasRewardFadeCard()) {
            resp.fadeCardStatus = 3;
        }
        resp.monthCardRewards = curAct.getMonthCardRewards();
        resp.fadeCardRewards = curAct.getFadeCardRewards();
        return resp;
    }

    @RPCMethodAnnotation
    public RPCQueryUserWorldBoss.Response queryUserWorldBoss(RequestContext context, RPCQueryUserWorldBoss.Request request) {
        RPCQueryUserWorldBoss.Response response = new RPCQueryUserWorldBoss.Response();
        WorldBossActivityManager activityManager = request.activityType != null && request.activityType.intValue() == ActivityType.WorldBossNew.id()
                ? WorldBossNewActivityManager.instance : WorldBossActivityManager.instance;
        ActivityState state = activityManager.getCurrentState();
        if (state != null) {
            response.activityId = state.getActivityId();
            response.isFinish = !activityManager.isActive();
            response.level = state.getValue2();
            int num = state.getValue1();
            UserInfo user = context.getUser();
            if (response.isFinish) {
                num --;
            } else {
                Integer bossId = (Integer) state.getExtendData("boss_pos");
                if (bossId != null && bossId.intValue() > 0) {
                    response.x = MapNode.idToX(bossId.longValue());
                    response.y = MapNode.idToY(bossId.longValue());
                }
            }
            RankUnit rankUnit = activityManager.findUserRank(user.getId(), num);
            if (rankUnit != null) {
                response.damage = rankUnit.getScore();
                response.rank = rankUnit.getIndex();
            }
        }
        com.camelgames.doomsdayserver.gameplay13885.Phase4ActivityService.instance.populateWorldBossQueryResponse(
                context.getUser(), request != null ? request.activityType : null, response.damage, response);
        return response;
    }

    @RPCMethodAnnotation
    public RPCQueryWorldBossRank.Response queryWorldBossRank(RequestContext context, RPCQueryWorldBossRank.Request request) {
        RPCQueryWorldBossRank.Response response = new RPCQueryWorldBossRank.Response();
        if (request.activityType != null && request.activityType.intValue() == ActivityType.WorldBossNew.id()) {
            WorldBossNewActivityManager.instance.queryWorldBossRank(response);
        } else {
            WorldBossActivityManager.instance.queryWorldBossRank(response);
        }
        return response;
    }

    @RPCMethodAnnotation
    public RPCDoArtifactBossOp.Response RPCDoArtifactBossOp(RequestContext context, RPCDoArtifactBossOp.Request request) {
        UserInfo user = context.getUser();
        ArtifactBossActivityConf actConf = ArtifactBossActivityManager.instance.getCurrentActivity();
        Assertion.notNull(actConf, RPCErrorType.ErrorDataError, "user %d artifact boss act is null", user.getId());
        long curBossWeek = ArtifactBossService.instance.getCurBossWeek();
        ArtifactBossAct curAct = ArtifactBossService.instance.findArtifactBossAct(actConf.getId(), curBossWeek);
        Assertion.notNull(curAct, RPCErrorType.ErrorDataError, "user %d cur boss act is null", user.getId());
        RPCDoArtifactBossOp.Response resp = new RPCDoArtifactBossOp.Response();
        if (curAct.isValid()) {
            resp.status = 2;
            resp.timeLeft = ((curAct.getEndTime() - System.currentTimeMillis()) / Time.Second);
            ArtifactBossAlliance allianceRecord = null;
            if (user.hasAlliance()) {
                allianceRecord = ArtifactBossService.instance.findAlliance(user.getAllianceId(), actConf.getId(), curBossWeek);
            }
            resp.killScore = (allianceRecord != null) ? allianceRecord.getFightCount() : 0;
            resp.boxes = Lists.newArrayList();
            for (ArtifactBossStageRewardConf stage : actConf.getStageRewardList()) {
                ViewArtifactBossBox box = new ViewArtifactBossBox();
                box.boxId = stage.getFightCount();
                box.rewards = stage.getRewards();
                resp.boxes.add(box);
            }
        } else {
            resp.status = 1;
            resp.killScore = 0;
            resp.boxes = Lists.newArrayList();
            for (ArtifactBossStageRewardConf stage : actConf.getStageRewardList()) {
                ViewArtifactBossBox box = new ViewArtifactBossBox();
                box.boxId = stage.getFightCount();
                box.rewards = stage.getRewards();
                resp.boxes.add(box);
            }
        }
        return resp;
    }

    @RPCMethodAnnotation
    public RPCDoCastleUpgradeOp.Response doCastleUpgradeOp(RequestContext context, RPCDoCastleUpgradeOp.Request request) {
        UserInfo user = context.getUser();
        CastleUpgradeActivityService.instance.refreshCastle(user);
        CastleLevelActivityConf curAct = CastleUpgradeActivityManager.instance.getCurrentActivity();
        Assertion.notNull(curAct, RPCErrorType.ErrorDataError, "user %d castle act is null", user.getId());
        if (request.opType == 2) {
            UserCastleUpgradeActivity info = CastleUpgradeActivityService.instance.findInfo(user.getId(), curAct.getId(), request.lvl);
            Assertion.notNull(info, RPCErrorType.ErrorDataError, "user %d castle activity lvl %d is null", user.getId(), request.lvl);
            Assertion.isFalse(info.hasReward(), RPCErrorType.ErrorDataError, "user %d castle activity lvl %d has reward", user.getId(), request.lvl);
            Assertion.isTrue(info.canReward(), RPCErrorType.ErrorDataError, "user %d castle activity lvl %d not enough", user.getId(), request.lvl);
            info.setRewardTime(Time.nowLong());
            CastleUpgradeActivityService.instance.updateInfo(info);

            CastleRewardConf conf = curAct.getCastleMap().get(info.getTarLvl());
            Assertion.notNull(conf, RPCErrorType.ErrorDataError, "user %d castle upgrade conf is null", user.getId());
            RewardService.getInstance().giveRewards(user, conf.getRewards());

            if (!CastleUpgradeActivityService.instance.hasValidInfo(user.getId(), curAct.getId())) {
                CommonResponse.addDeleteView(user.getId(), ActivityExhibitionItem.class, curAct.getId());
            }
        }
        CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
        List<ViewCastleUpgrade> lvls = Lists.newArrayList();
        for (CastleRewardConf conf : curAct.getCastleMap().values()) {
            UserCastleUpgradeActivity info = CastleUpgradeActivityService.instance.findInfo(user.getId(), curAct.getId(), conf.getLevel());
            Assertion.notNull(info, RPCErrorType.ErrorDataError, "user %d castle activity %d level %d info is null", user.getId(), curAct.getId(),
                    conf.getLevel());
            ViewCastleUpgrade view = new ViewCastleUpgrade();
            view.lvl = conf.getLevel();
            view.status = 1;
            if (info.canReward()) {
                view.status = 2;
            }
            if (info.hasReward()) {
                view.status = 3;
            }
            view.rewards = conf.getRewards();
            lvls.add(view);
        }
        RPCDoCastleUpgradeOp.Response resp = new RPCDoCastleUpgradeOp.Response();
        resp.lvls = lvls;

        return resp;
    }

    @RPCMethodAnnotation
    public RPCDoFollowCamelOp.Response doFollowCamelOp(RequestContext context, RPCDoFollowCamelOp.Request request) {
        UserInfo user = context.getUser();

        FollowCamelActivityConf conf = FollowCamelActivityManager.instance.getActById(request.activityId);
        Assertion.notNull(conf, RPCErrorType.ErrorActivityNoExists, "user %d activity %d not exists", user.getId(), request.activityId);

        UserFollowCamelActivity follow = FollowCamelService.instance.findFollow(user.getId(), conf.getId());
        Assertion.notNull(follow, RPCErrorType.ErrorActivityNoExists, "user %d activity %d not exists", user.getId(), request.activityId);

        List<Reward> rwds = conf.getReward(CityService.instance.getCityLevel(user.getId()));
        if (request.opType == 1) { // 关注
            follow.setFollowTime(Time.nowInt());
            FollowCamelService.instance.updateFollow(follow);
        } else if (request.opType == 2) { // 领奖
            Assertion.isFalse(follow.isReward(), RPCErrorType.ErrorDataError, "user %d already take reward", user.getId());
            Assertion.isTrue(follow.isFollow(), RPCErrorType.ErrorDataError, "user %d unfollow activity %d", user.getId(), request.activityId);
            follow.setRewardTime(Time.nowInt());
            FollowCamelService.instance.updateFollow(follow);

            RewardService.getInstance().giveRewards(user, rwds);
            CommonResponse.addDeleteView(user.getId(), ActivityExhibitionItem.class, conf.getId());
        }

        CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());

        RPCDoFollowCamelOp.Response resp = new RPCDoFollowCamelOp.Response();
        resp.desc = conf.getBase().getContent3("3", user.getLanguage());
        resp.url = conf.getUrl(user.getLanguage());
        resp.status = 0;
        if (follow.isFollow()) {
            resp.status = 1;
        }
        if (follow.isReward()) {
            resp.status = 2;
        }
        resp.rewards = rwds;
        return resp;
    }


    @RPCMethodAnnotation
    public RPCQueryContinuePay.Response queryContinuePay(RequestContext context, RPCQueryContinuePay.Request request) {
        UserInfo user = context.getUser();
        ContinuePayActivityConf curAct = ContinuePayActivityManager.instance.getActById(request.activityId);
        Assertion.notNull(curAct, RPCErrorType.ErrorDataError, "user %d cur act is null", user.getId());
        ContinuePayService.instance.refreshConitnuePay(user);
        List<ViewContinuePay> views = Lists.newArrayList();
        List<UserContinuePayActivity> pays = ContinuePayService.instance.findContinuePayActs(user.getId(), curAct.getId());
        int curDay = -1;
        for (UserContinuePayActivity pay : pays) {
            ContinuePayDayConf continuePayDayConf = curAct.getDayConfs().get(pay.getDays());
            ViewContinuePay view = new ViewContinuePay();
            view.day = pay.getDays();
            view.cur = pay.getCurPay();//Math.max(pay.getMaxPay(), pay.getCurPay());
            view.max = pay.getMaxPay();
//            view.rewards = RewardUtil.fromList(pay.getReward());
            view.rewards = continuePayDayConf.getReward();
            view.status = 0;
            view.effect = continuePayDayConf.getEffect();
            if (pay.isTodayAct()) {
                view.status = 1;
                curDay = pay.getDays();
            }
            if(pay.isComplete()){
            	view.status = 2;
            }
            if (pay.isReward()) {
                view.status = 3;
            }
            views.add(view);
        }
       
        if (curDay == -1) {
            //针对一种特殊情况，活动时间是5天,配置里面只配了4天的奖励,第5天是留着领奖励的，但是客户端根据curDay决定哪些奖项可以领
            long timeNow = Time.nowLong();
            for (UserContinuePayActivity pay: pays) {
                if (timeNow > pay.getEndTime()) {
                    curDay = pay.getDays() + 1;
                }
            }
        }

        if (curDay == -1) {
            curDay = 1;
        }
        RPCQueryContinuePay.Response resp = new RPCQueryContinuePay.Response();
        List<ViewContinueAccPay> accViews = Lists.newArrayList();
        UserContinueAccPayActivity accPay = ActivityService.instance.getUserActivityByActivityId(UserContinueAccPayActivity.class, user.getId(), curAct.getId());
        if(accPay != null){
            for(AccumulatePayConf accPayConf:curAct.getAccumulateConfs()){
                ViewContinueAccPay viewAccPay = new ViewContinueAccPay();
                if(accPay.canReward(accPayConf.getRank())){
                	viewAccPay.status = 2;
                }
                if(accPay.hasGotReward(accPayConf.getRank())){
                    viewAccPay.status = 1;
                }

                viewAccPay.max = accPayConf.getPay();
                viewAccPay.effect = accPayConf.getEffect();
                viewAccPay.rewards = accPayConf.getReward();
                accViews.add(viewAccPay);
            }
            resp.accPay = accPay.getMojo();
        }

        resp.text = curAct.getBase().getContent(user.getLanguage());
        resp.extraText4 = curAct.getExtraText4Text(user.getLanguage());
        resp.extraText6 = curAct.getExtraText6Text(user.getLanguage());
        resp.closePay = curAct.isClosePay();
        resp.days = views;
        resp.curDay = curDay;
        resp.accs = accViews;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCRewardContinuePay.Response rewardContinuePay(RequestContext context, RPCRewardContinuePay.Request request) {
        UserInfo user = context.getUser();

        ContinuePayActivityConf curAct = ContinuePayActivityManager.instance.getActById(request.activityId);
        Assertion.notNull(curAct, RPCErrorType.ErrorDataError, "user %d cur act is null", user.getId());

        List<UserContinuePayActivity> pays = ContinuePayService.instance.findContinuePayActs(user.getId(), curAct.getId());
        UserContinuePayActivity rewardDay = null;

        for(UserContinuePayActivity payDay : pays){
        	if(payDay.getDays() == request.day){
        		rewardDay = payDay;
        		break;
        	}
        }

        Assertion.notNull(rewardDay, RPCErrorType.ErrorDataError, "user %d reward continue day %d is null", user.getId(), request.day);

        Assertion.isTrue(rewardDay.isComplete() , "user %d reward continue day %d not complete", user.getId(), rewardDay.getDays());
        Assertion.isTrue(!rewardDay.isReward() , "user %d reward continue day %d already rewarded", user.getId(), rewardDay.getDays());

        rewardDay.setRewardTime(Time.nowLong());

        ContinuePayService.instance.updateContinuePay(rewardDay);
        
        ContinuePayDayConf continuePayDayConf = curAct.getDayConfs().get(rewardDay.getDays());

        RewardService.getInstance().giveRewards(user, continuePayDayConf.getReward());

        CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());


        RPCRewardContinuePay.Response resp = new RPCRewardContinuePay.Response();
        resp.rewards = continuePayDayConf.getReward();
        return resp;
    }


    @RPCMethodAnnotation
    public RPCRewardContinuePayAcc.Response rewardContinuePayAcc(RequestContext context, RPCRewardContinuePayAcc.Request request) {
        UserInfo user = context.getUser();

        ContinuePayActivityConf curAct = ContinuePayActivityManager.instance.getActById(request.activityId);
        Assertion.notNull(curAct, RPCErrorType.ErrorDataError, "user %d cur act is null", user.getId());
        Assertion.isFalse(curAct.isClosePay(), RPCErrorType.ErrorDataError, "user continue pay can not reward accumulate. userId: %d, curActId: %d", user.getId(), curAct.getId());

        UserContinueAccPayActivity accPay = ActivityService.instance.getUserActivityByActivityId(UserContinueAccPayActivity.class, user.getId(), curAct.getId());
        Assertion.notNull(accPay, RPCErrorType.ErrorDataError, "user %d accpay is null", user.getId());



        Assertion.isTrue(accPay.canReward(request.mojo) , "user %d reward continueacc  %d cant reward", user.getId(), request.mojo);

        List<Reward> rewards = Lists.newArrayList();
        List<AccumulatePayConf> ruleList = curAct.getAccumulateConfs();
        for (AccumulatePayConf r : ruleList) {
            if (accPay.hasGotReward(r.getRank())) {
                continue;
            }
            if (r.getRank() == request.mojo) {
                accPay.markReward(r.getRank(), Time.nowLong());
                rewards.addAll(r.getReward());
            }
        }
        RewardService.getInstance().giveRewards(user, rewards);
        ActivityService.instance.update(accPay);

        CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());

        RPCRewardContinuePayAcc.Response resp = new RPCRewardContinuePayAcc.Response();
        resp.rewards = rewards;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCRewardAccumulate.Response rewardAccumulate(RequestContext context, RPCRewardAccumulate.Request request) {
        UserInfo user = context.getUser();

        AccumulatePaymentActivityConf curAct = AccumulatePaymentActivityManager.instance.actConf;
        Assertion.notNull(curAct, RPCErrorType.ErrorDataError, "user %d cur act is null", user.getId());

        Long activityId = curAct.baseConf.getId();
        UserAccumulatePaymentActivity accumulateAct = ActivityService.instance.getUserActivityByActivityId(UserAccumulatePaymentActivity.class, user.getId(), activityId);
        Assertion.notNull(accumulateAct, RPCErrorType.ErrorDataError, "user %d UserAccumulatePaymentActivity is null", user.getId());
        Assertion.isTrue(accumulateAct.canReward(request.mojo), RPCErrorType.ErrorDataError, "user %d UserAccumulatePaymentActivity cant reward %d", user.getId(),request.mojo);

        accumulateAct.markReward(request.mojo, Time.nowLong());


        List<AccumulatePaymentRuleConf> ruleList = curAct.ruleList;
        AccumulatePaymentRuleConf conf = null;
        for (AccumulatePaymentRuleConf r : ruleList) {
        	if(r.getMojo() == request.mojo)
        		conf = r;
        }

        RewardService.getInstance().giveRewards(user, conf.getRewards());

        CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());

        RPCRewardAccumulate.Response response = new RPCRewardAccumulate.Response();
        response.rewards = conf.getRewards();

        ActivityService.instance.update(accumulateAct);

        return response;
    }

    @RPCMethodAnnotation
    public RPCRewardAccumulateConsume.Response rewardAccumulateConsume(RequestContext context, RPCRewardAccumulateConsume.Request request) {
        UserInfo user = context.getUser();

        AccumulateConsumeConf curAct = AccumulateConsumeActivityManager.instance.getCurrentActivity();
        Assertion.notNull(curAct, RPCErrorType.ErrorDataError, "user %d cur act is null", user.getId());
        Assertion.isTrue(curAct.getBase().getId().longValue() == request.activityId, RPCErrorType.ErrorDataError,"request activity id %d, current activity id %d", request.activityId, curAct.getBase().getId()  );
        UserAccumulateConsumeActivity accumulateAct = ActivityService.instance.getUserActivityByActivityId(UserAccumulateConsumeActivity.class, user.getId(),
                request.activityId);
        Assertion.notNull(accumulateAct, RPCErrorType.ErrorDataError, "user %d UserAccumulatePaymentActivity is null", user.getId());
        Assertion.isTrue(accumulateAct.canReward(request.mojo), RPCErrorType.ErrorDataError, "user %d UserAccumulatePaymentActivity cant reward %d",
                user.getId(), request.mojo);

        accumulateAct.markReward(request.mojo, Time.nowLong());

        AccumulateConsumeRuleConf ruleConf = curAct.getRuleConf(request.mojo);
        Assertion.isTrue(ruleConf != null, "can not find accumulate consume activity rule!id=%d, mojo=%d", request.activityId, request.mojo);
        RewardService.getInstance().giveRewards(user, ruleConf.getRewards());

        CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());

        RPCRewardAccumulateConsume.Response response = new RPCRewardAccumulateConsume.Response();
        response.rewards = ruleConf.getRewards();

        ActivityService.instance.update(accumulateAct);
        return response;
    }

    @RPCMethodAnnotation
    public RPCDoLottery10Op.Response doLottery10Op(RequestContext context, RPCDoLottery10Op.Request request) {
        UserInfo user = context.getUser();
        Lottery10ActivityConf conf = Lottery10ActivityManager.instance.getActById(request.activityId);
        Assertion.notNull(conf, RPCErrorType.ErrorActivityNoExists, "user %d activity %d not exists", user.getId(), request.activityId);
        long now = Time.nowLong();
        List<Reward> showRewards = Lists.newArrayList();
        Lottery10Service.instance.refreshLottery10(user.getId(), conf);
        UserLottery10Activity info = Lottery10Service.instance.findInfo(user.getId(), conf.getId());
        if (request.opType == 0) {

        } else if (request.opType == 1 || request.opType == 3) {
            Lottery10Conf lotteryConf = conf.getLotterConf().get(info.getConfId());
            Reward lotteryCost = null;
            if (request.opType == 1) {
            	Assertion.isTrue(conf.getGoldmaxLottery() > info.getLotteryNum(), RPCErrorType.ErrorDataError, "user %d lottery daily limit", user.getId());
                lotteryCost = new Reward(GlobalType.freeMojo.id(), 0, conf.getLotteryMojo());
            } else if (request.opType == 3) {
                lotteryCost = conf.getLotteryItem();
            }
            Reward lotteryReward = lotteryConf.getRandomReward();
            RewardService.getInstance().giveReward(user, lotteryReward);
            long lotteryTime = Time.nowLong();
            RewardService.getInstance().pay(user, lotteryCost);
            Lottery10Service.instance.addLotteryLog(user.getId(),lotteryTime, conf.getId(), request.opType, lotteryConf.getId(), lotteryCost, lotteryReward);

            showRewards.add(lotteryReward);
            if (request.opType == 1) {
            	info.setLotteryNum(info.getLotteryNum() + 1);
            }
            Lottery10Service.instance.updateInfo(info);
        } else if (request.opType == 2) {
            int refreshMojo = 0;
            if (conf.getMaxRefresh() == 0) { // 刷新无次数限制
                if (info.getRefreshNum() > conf.getFreeNum()) {
                    refreshMojo = conf.getRefreshMojo();
                }
            } else {
                Assertion.isTrue(info.getRefreshNum() < conf.getMaxRefresh() + conf.getFreeNum(), RPCErrorType.ErrorDataError, "user %d get max refresh count today", user.getId());
                if (info.getRefreshNum() >= conf.getFreeNum()) {
                    refreshMojo = conf.getRefreshMojo();
                }
            }
            long lotteryTime = Time.nowLong();
            if (refreshMojo > 0) {
                Reward lotteryCost = new Reward(GlobalType.freeMojo.id(), 0, refreshMojo);
                RewardService.getInstance().pay(user, lotteryCost);
                Lottery10Service.instance.addLotteryLog(user.getId(),lotteryTime, conf.getId(), request.opType, 0, lotteryCost, null);
            } else {
                Lottery10Service.instance.addLotteryLog(user.getId(),lotteryTime, conf.getId(), request.opType, 0, null, null);
            }

            info.setRefreshNum(info.getRefreshNum() + 1);
            info.setConfId(conf.randomConfIds(info.getConfId()));
            Lottery10Service.instance.updateInfo(info);
        }else if (request.opType == 4) { //十连抽
            Lottery10Conf lotteryConf = conf.getLotterConf().get(info.getConfId());
            List<Reward> allRewards = Lists.newArrayList();
            for(int i=0; i< 10; i++){
                allRewards.add(lotteryConf.getRandomReward());
            }
            RewardService.getInstance().giveRewards(user, allRewards, true);

            int haveItem = ItemService.instance.getItemCount(user.getId(), conf.getLotteryItem().getId(), conf.getLotteryItem().getLevel());
            Assertion.isTrue(haveItem >= 10, RPCErrorType.ErrorDataError, "user %d lottery item not enough have %d", user.getId(),haveItem);

            Reward lotteryCost = new Reward(conf.getLotteryItem().getId(),conf.getLotteryItem().getLevel(),conf.getLotteryItem().getCount() * 10);

            RewardService.getInstance().pay(user, lotteryCost);

            long lotteryTime = Time.nowLong();
            for(int i = 0;i < 10; i++){
                Lottery10Service.instance.addLotteryLog(user.getId(), lotteryTime,conf.getId(), request.opType, lotteryConf.getId(),new Reward(lotteryCost.getId(),lotteryCost.getLevel(),lotteryCost.getCount() / 10) , allRewards.get(i));
            }

            showRewards.addAll(allRewards);
        }

        RPCDoLottery10Op.Response resp = new RPCDoLottery10Op.Response();
        if (conf.getMaxRefresh() == 0) {
            if (info.getRefreshNum() < conf.getFreeNum()) {
                resp.refreshMojo = 0;
            } else {
                resp.refreshMojo = conf.getRefreshMojo();
            }
        } else {
            if (info.getRefreshNum() < conf.getFreeNum()) {
                resp.refreshMojo = 0;
            } else if (info.getRefreshNum() < conf.getMaxRefresh() + conf.getFreeNum()) {
                resp.refreshMojo = conf.getRefreshMojo();
            } else {
                resp.refreshMojo = -1;
            }
        }
        resp.timeLeft = Time.startOfDay(now) + Time.Day - now / Time.Second;
        resp.curCount = ItemService.instance.getItemCount(user.getId(), conf.getLotteryItem().getId(), conf.getLotteryItem().getLevel());
        resp.lotteryCost = conf.getLotteryItem();
        resp.lotteryMojo = conf.getLotteryMojo();
        resp.pools = conf.getLotterConf().get(info.getConfId()).getClientRewardList();
        resp.jumpIds = conf.getJumpIds(user.getLanguage());
        resp.retReward = showRewards;
        resp.freeRefresh = conf.getFreeNum();
        resp.curRefresh = Math.max(0, info.getRefreshNum() - conf.getFreeNum());
        resp.maxRefresh = conf.getMaxRefresh();
        resp.maxLottery = conf.getGoldmaxLottery();
        resp.curLottery = info.getLotteryNum();
        resp.desc = conf.getBase().getContent3("3", user.getLanguage());
        resp.poolList = conf.getPoolConfs();
        resp.connectEventId = conf.getConnectEventId();
        return resp;
    }

    @RPCMethodAnnotation
    public RPCQuerySurvey.Response querySurvey(RequestContext context, RPCQuerySurvey.Request request) {
        UserInfo user = context.getUser();
        SurveyQueAnsActivityConf act = SurveyQueAnsActivityManager.instance.getActById(request.activityId);
        Assertion.notNull(act, RPCErrorType.ErrorDataError, "user %d current survey act is null", user.getId());
        boolean answered = false;
        List<UserSurveyQueAct> quests = UserSurveyQueAnsService.instance.findQuestList(user.getId(), act.getId());
        for (UserSurveyQueAct quest : quests) {
            List<UserSurveyAnsAct> answers = UserSurveyQueAnsService.instance.findAnswerList(user.getId(), act.getId(), quest.getQuestId());
            if (quest.isReward() || !answers.isEmpty()) {
                answered = true;
            }
        }
        RPCQuerySurvey.Response resp = new RPCQuerySurvey.Response();
        if (answered) {
            resp.answered = 1;
        } else {
            resp.answered = 0;
            resp.surveyItem = UserSurveyQueAnsService.instance.queryQuest(user, act);
            resp.rewards = act.getRewards(CityService.instance.getCityLevel(user.getId()));
        }
        return resp;
    }

    @RPCMethodAnnotation
    public RPCAnswerSurvey.Response answerSurvey(RequestContext context, RPCAnswerSurvey.Request request) {
        UserInfo user = context.getUser();
        SurveyQueAnsActivityConf act = SurveyQueAnsActivityManager.instance.getActById(request.activityId);
        Assertion.notNull(act, RPCErrorType.ErrorDataError, "user %d current survey act is null", user.getId());
        for (ViewSurveyAnswerQuestion ans : request.answers) {
            UserSurveyQueAnsService.instance.answerQuest(user, act, ans.questId, ans.answerIds, ans.answerAdvice);
        }
        boolean answered = false;
        List<UserSurveyQueAct> quests = UserSurveyQueAnsService.instance.findQuestList(user.getId(), act.getId());
        for (UserSurveyQueAct quest : quests) {
            List<UserSurveyAnsAct> answers = UserSurveyQueAnsService.instance.findAnswerList(user.getId(), act.getId(), quest.getQuestId());
            Assertion.isFalse(quest.isReward(), "question is reward can reward again userId :%d", user.getId());
            if (!answers.isEmpty()) {
                answered = true;
            }
        }
        List<Reward> rewards = Lists.newArrayList();
        if (answered) {
            rewards = act.getRewards(CityService.instance.getCityLevel(user.getId()));
            int rewardTime = Time.nowInt();
            for (UserSurveyQueAct quest : quests) {
                quest.setRewardTime(rewardTime);
                UserSurveyQueAnsService.instance.updateQuest(quest);
            }
            RewardService.getInstance().giveRewards(user, rewards);
        }
        SurveyQueAnsActivityManager.instance.updateAct(user);
        RPCAnswerSurvey.Response resp = new RPCAnswerSurvey.Response();
        if (!rewards.isEmpty()) {
            resp.rewards = rewards;
        }
        resp.answered = 1;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCQueryImageText.Response queryImageText(RequestContext context, RPCQueryImageText.Request request) {
        UserInfo user = context.getUser();
        ImageTextActivityConf conf = ImageTextActivityManager.instance.getActById(request.activityId);
        Assertion.notNull(conf, RPCErrorType.ErrorActivityNoExists, "user %d activity %d not exists", user.getId(), request.activityId);
        RPCQueryImageText.Response resp = new RPCQueryImageText.Response();
        resp.content = conf.getContent(user.getLanguage());
        resp.jumpIds = conf.getJumpIds();
        resp.jumpLinks = conf.getJumpLinks();
        return resp;
    }

    @RPCMethodAnnotation
    public RPCGetLabaRewardLog.Response getLabaRewardLog(RequestContext context, RPCGetLabaRewardLog.Request request) {
        UserInfo user = context.getUser();
        List<UserLabaActivityReward> logs = GameStorageManager.getInstance().getDbTool().queryList(
                "select * from " + UserLabaActivityReward.EntryTableName + " where activity_id=? and user_id=? order by id desc limit 30",
                UserLabaActivityReward.class, new Object[] { request.activityId, user.getId() });
        RPCGetLabaRewardLog.Response resp = new RPCGetLabaRewardLog.Response();
        for (UserLabaActivityReward log : logs) {
            resp.list.add(log.getRewardTime());
            resp.list.add(log.getGid());
            resp.list.add(log.getLevel());
            resp.list.add(log.getCount());
        }
        return resp;
    }

    @RPCMethodAnnotation
    public void browsePackageLog(RequestContext context, RPCBrowsePackageLog.Request request) {
        UserInfo user = context.getUser();
        try {
            List<Integer> list= request.list;
            if (list != null && list.size() % 5 != 0) {
                return;
            }
            BrowsePackageLog logs;
            for (int i = 0; i < list.size(); i += 5) {
                logs = new BrowsePackageLog();
                logs.setUserId(user.getId());
                logs.setType(list.get(i));
                logs.setGid(list.get(i + 1));
                logs.setActive(list.get(i + 2));
                logs.setOpenTime(list.get(i + 3));
                logs.setCloseTime(list.get(i + 4));
                ActivityService.instance.create(logs);
            }
        } catch (Exception e) {
            LoggerService.debug("browsePackageLog error!user={}, list={}, gid={},", user.getId(), request.list);
        }

    }

    @RPCMethodAnnotation
    public RPCGetChristmasGift.Response getChristmasGift(RequestContext context, RPCGetChristmasGift.Request request) {
        RPCGetChristmasGift.Response response = new RPCGetChristmasGift.Response();
        response.rewards = Lists.newArrayList();
        ChristmasGiftActivityConf conf = ChristmasGiftActivityManager.instance.getCurrentActivity();
        UserInfo user = context.getUser();
        if (conf == null) {
            CommonResponse.getUpdate(user.getId()).nextChristmasGiftTime = -1;
            return response;
        }
        UserChristmasGiftActivity userChristmasGift = ActivityService.instance.findOrCreateUserChristmasGiftActivity(user.getId(), conf.getId());
        long now = Time.nowLong();
        long currentGiftIntervalTime = conf.getGiftIntervalTime(now);
        if (userChristmasGift.getLastGiftIntervalTime() != currentGiftIntervalTime) {
            userChristmasGift.setLastGiftIntervalTime(currentGiftIntervalTime);
            ActivityService.instance.update(userChristmasGift);
            List<Reward> rewards = null;
            switch (conf.getActType()) {
                case Default:
                    rewards = conf.getRewards();
                    FourthAnniversaryBpActivityService.instance.recordBpTask(user.getId(), GameEnums.FourthAnniversaryBpTask.TakeDropReward);
                    break;
                case AnniversaryCake: {
                    AnniversaryCakeActivityConf anniConf = AnniversaryCakeActivityManager.instance.getCurrentActivityConf();
                    if (anniConf != null && anniConf.getActType() == AnniCakeActivityType.ChristmasGift.id()) {
                        UserAnniCakeActInfo cakeInfo = ActivityService.instance.getOrCreateUserAnniCakeActInfo(user.getId(), anniConf.getBase().getId());
                        int level = cakeInfo.getLevel();
                        rewards = conf.getLevelRewards(level);
                    } else {
                        // 周年蛋糕活动不存在或者周年蛋糕未关联城内掉落活动，走默认配置
                        rewards = conf.getRewards();
                    }
                    FourthAnniversaryBpActivityService.instance.recordBpTask(user.getId(), GameEnums.FourthAnniversaryBpTask.TakeDropReward);
                    break;
                }
                default:
                    break;
            }
            if (rewards != null) {
                RewardService.getInstance().giveRewards(user, rewards);
                response.rewards = rewards;
            }
        }

        CommonResponse.getUpdate(user.getId()).nextChristmasGiftTime = conf.getNextGiftLeftTime(now);
        return response;
    }

    @RPCMethodAnnotation
    public RPCQueryChristmasGift.Response queryChristmasGift(RequestContext context, RPCQueryChristmasGift.Request request) {
        RPCQueryChristmasGift.Response response = new RPCQueryChristmasGift.Response();
        ChristmasGiftActivityConf conf = ChristmasGiftActivityManager.instance.getCurrentActivity();
        UserInfo user = context.getUser();
        if (conf == null) {
            return response;
        }
        switch (conf.getActType()) {
            case Default:
            {
                response.rewards = conf.getRewardsForClient();
            }
                break;
            case AnniversaryCake:
            {
                AnniversaryCakeActivityConf anniConf = AnniversaryCakeActivityManager.instance.getCurrentActivityConf();
                if (anniConf != null && anniConf.getActType() == AnniCakeActivityType.ChristmasGift.id()) {
                    UserAnniCakeActInfo cakeInfo = ActivityService.instance.getOrCreateUserAnniCakeActInfo(user.getId(), anniConf.getBase().getId());
                    int level = cakeInfo.getLevel();
                    response.rewards = conf.getLevelRewardForClient(level);
                    response.level = level;
                    response.max = conf.getLevelRewardMax();
                    Map<Integer, List<Reward>> lockRewards = conf.getLevelUnlockRewards();
                    response.lockRewards = Lists.newArrayList();
                    for (int i = 0; i < lockRewards.size(); i ++) {
                        response.lockRewards.add(lockRewards.get(i).get(0));
                    }
                    List<Reward> rewardPools = conf.getClientRewardPools();
                    if (rewardPools != null && rewardPools.size() > 0) {
                        response.rewardPools = rewardPools;
                    }
                } else {
                    // 周年蛋糕活动不存在或者周年蛋糕未关联城内掉落活动，走默认配置
                    response.rewards = conf.getRewardsForClient();
                }

            }
                break;
        }
        return response;
    }

    @RPCMethodAnnotation
    public RPCQueryAnniCake.Response queryAnniCake(RequestContext context, RPCQueryAnniCake.Request request) {
        RPCQueryAnniCake.Response resp = new RPCQueryAnniCake.Response();
        UserInfo user = context.getUser();
        AnniversaryCakeActivityConf conf = AnniversaryCakeActivityManager.instance.getCurrentActivityConf();
        Assertion.notNull(conf, RPCErrorType.ErrorActivityNoExists, "Anniversary Cake Activity is end!");
        int cityLevel = CityService.instance.getCityLevel(user.getId());
        Assertion.isTrue(cityLevel > GlobalConf.instance.getTransferServerLevelLimit(), RPCErrorType.ErrorDataError,
                "user %d city level limit", user.getId());
        UserAnniCakeActInfo cakeInfo = ActivityService.instance.getOrCreateUserAnniCakeActInfo(user.getId(), conf.getBase().getId());
        ActivityService.instance.checkAnniCakeTask(cakeInfo);
        resp.level = cakeInfo.getLevel();
        resp.count = cakeInfo.getCount();
        Map<Integer, Integer> tasks = cakeInfo.getTasks();
        Map<Integer, Integer> status = cakeInfo.getStatus();
        List<AnniversaryCakeTask> taskConfs = conf.getTasks();
        for (AnniversaryCakeTask taskConf : taskConfs) {
            ViewAnniCakeTask view = getViewAnniCakeTask(conf, taskConf, tasks.getOrDefault(taskConf.getId(), 0),
                    status.getOrDefault(taskConf.getId(), 0), user.getLanguage());
            resp.tasks.add(view);
        }
        if (conf.getActType() == AnniCakeActivityType.ChristmasGift.id()) {
            ChristmasGiftActivityConf cgConf = ChristmasGiftActivityManager.instance.getCurrentActivity();
            Assertion.notNull(cgConf, RPCErrorType.ErrorActivityNoExists, "ChristmasGift Activity is end!");
            Assertion.isTrue(cgConf.getActType() == ChristmasGiftActType.AnniversaryCake, RPCErrorType.ErrorDataError,
                    "ChristmasGift Activity %d is not for Anniversary Cake %d", cgConf.getBase().getId(), conf.getBase().getId());
            for (List<Reward> rewards : cgConf.getLevelUnlockRewards().values()) {
                resp.unlockReward.add(rewards);
            }
        }
        if (conf.getExtraReward() != null && conf.getExtraReward().size() > 0) {
            resp.extraReward = conf.getExtraReward();
            if (cakeInfo.getLevel() == conf.getTasks().size()) {
                resp.extraRewardStatus = cakeInfo.isExtraReward() ? RewardStatus.received.id() : RewardStatus.notReceived.id();
            } else {
                resp.extraRewardStatus = RewardStatus.locked.id();
            }
        }
        resp.titles = conf.getTitles(user.getLanguage());
        resp.des = conf.getDes(user.getLanguage());
        return resp;
    }

    private ViewAnniCakeTask getViewAnniCakeTask(AnniversaryCakeActivityConf conf, AnniversaryCakeTask taskConf, int count, int status, GameLanguage lan) {
        ViewAnniCakeTask view = new ViewAnniCakeTask();
        view.id = taskConf.getId();
        view.count = count;
        view.target = taskConf.getTarget();
        if (view.count < view.target) {
            view.status = RewardStatus.locked.id();
        } else {
            if (status == 1) {
                view.status = RewardStatus.received.id();
            } else {
                view.status = RewardStatus.notReceived.id();
            }
        }
        view.jump = taskConf.getJump();
        view.detail = conf.getBase().getl10nText(String.valueOf(taskConf.getType()), lan);
        return view;
    }

    @RPCMethodAnnotation
    public RPCFinishAnniCakeTask.Response finishAnniCakeTask(RequestContext context, RPCFinishAnniCakeTask.Request request) {
        UserInfo user = context.getUser();
        AnniversaryCakeActivityConf conf = AnniversaryCakeActivityManager.instance.getCurrentActivityConf();
        Assertion.notNull(conf, RPCErrorType.ErrorActivityNoExists, "Anniversary Cake Activity is end!");
        AnniversaryCakeTask taskConf = conf.getTask(request.id);
        Assertion.notNull(taskConf, RPCErrorType.ErrorDataError, "Anniversary Cake Activity %d Task Conf %d not found!", conf.getBase().getId(), request.id);
        UserAnniCakeActInfo cakeInfo = ActivityService.instance.getOrCreateUserAnniCakeActInfo(user.getId(), conf.getBase().getId());
        Map<Integer, Integer> tasks = cakeInfo.getTasks();
        Map<Integer, Integer> status = cakeInfo.getStatus();
        Assertion.isTrue(tasks.getOrDefault(request.id, 0) >= taskConf.getTarget(), RPCErrorType.ErrorDataError,
                "Anniversary Cake Activity %d user %d Task %d not finish!", conf.getBase().getId(), user.getId(), request.id);
        Assertion.isTrue(status.getOrDefault(request.id, 0) == 0, RPCErrorType.ErrorDataError,
                "Anniversary Cake Activity %d user %d Task %d already finish!", conf.getBase().getId(), user.getId(), request.id);
        cakeInfo.setCount(cakeInfo.getCount() + 1);
        status.put(request.id, 1);
        ActivityService.instance.update(cakeInfo);
        RPCFinishAnniCakeTask.Response resp = new RPCFinishAnniCakeTask.Response();
        resp.count = cakeInfo.getCount();
        resp.task = getViewAnniCakeTask(conf, taskConf, tasks.getOrDefault(request.id, 0),
                status.getOrDefault(request.id, 0), user.getLanguage());
        CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
        return resp;
    }

    @RPCMethodAnnotation
    public RPCUpgradeAnniCake.Response upgradeAnniCake(RequestContext context, RPCUpgradeAnniCake.Request request) {
        UserInfo user = context.getUser();
        AnniversaryCakeActivityConf conf = AnniversaryCakeActivityManager.instance.getCurrentActivityConf();
        Assertion.notNull(conf, RPCErrorType.ErrorActivityNoExists, "Anniversary Cake Activity is end!");
        UserAnniCakeActInfo cakeInfo = ActivityService.instance.getOrCreateUserAnniCakeActInfo(user.getId(), conf.getBase().getId());
        Assertion.isTrue(cakeInfo.getCount() > 0, RPCErrorType.ErrorDataError, "Anniversary Cake Activity %d user %d not enough upgrade count!",
                conf.getBase().getId(), user.getId());
        Assertion.isTrue(cakeInfo.getLevel() < conf.getTasks().size(), RPCErrorType.ErrorDataError, "Anniversary Cake Activity %d user %d cake level max!",
                conf.getBase().getId(), user.getId());
        cakeInfo.setCount(cakeInfo.getCount() - 1);
        cakeInfo.setLevel(cakeInfo.getLevel() + 1);
        ActivityService.instance.update(cakeInfo);
        RPCUpgradeAnniCake.Response resp = new RPCUpgradeAnniCake.Response();
        resp.count = cakeInfo.getCount();
        resp.level = cakeInfo.getLevel();
        if (conf.getExtraReward() != null && conf.getExtraReward().size() > 0) {
            if (cakeInfo.getLevel() == conf.getTasks().size()) {
                resp.extraRewardStatus = cakeInfo.isExtraReward() ? RewardStatus.received.id() : RewardStatus.notReceived.id();
            } else {
                resp.extraRewardStatus = RewardStatus.locked.id();
            }
        }
        CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
        return resp;
    }

    @RPCMethodAnnotation
    public RPCGetAnniCakeExtraReward.Response getAnniCakeExtraReward(RequestContext context, RPCGetAnniCakeExtraReward.Request request) {
        UserInfo user = context.getUser();
        AnniversaryCakeActivityConf conf = AnniversaryCakeActivityManager.instance.getCurrentActivityConf();
        Assertion.notNull(conf, RPCErrorType.ErrorActivityNoExists, "Anniversary Cake Activity is end!");
        Assertion.isTrue(conf.getExtraReward() != null && conf.getExtraReward().size() > 0, RPCErrorType.ErrorDataError,
                "Anniversary Cake Activity %d has not extra reward!", conf.getBase().getId());
        UserAnniCakeActInfo cakeInfo = ActivityService.instance.getOrCreateUserAnniCakeActInfo(user.getId(), conf.getBase().getId());
        Assertion.isTrue(cakeInfo.getLevel() == conf.getTasks().size(), RPCErrorType.ErrorDataError, "Anniversary Cake Activity %d user %d cake level not max!",
                conf.getBase().getId(), user.getId());
        Assertion.isFalse(cakeInfo.isExtraReward(), RPCErrorType.ErrorDataError, "Anniversary Cake Activity %d user %d extra reward received!",
                conf.getBase().getId(), user.getId());
        cakeInfo.setExtraReward(true);
        ActivityService.instance.update(cakeInfo);
        RPCGetAnniCakeExtraReward.Response resp = new RPCGetAnniCakeExtraReward.Response();
        if (cakeInfo.getLevel() == conf.getTasks().size()) {
            resp.extraRewardStatus = cakeInfo.isExtraReward() ? RewardStatus.received.id() : RewardStatus.notReceived.id();
        } else {
            resp.extraRewardStatus = RewardStatus.locked.id();
        }
        resp.rewards = conf.getExtraReward();
        RewardService.getInstance().giveRewards(user, conf.getExtraReward());
        return resp;
    }

    @RPCMethodAnnotation
    public RPCGetAllianceRecharge.Response getAllianceRecharge(RequestContext context, RPCGetAllianceRecharge.Request request) {
        RPCGetAllianceRecharge.Response response = new RPCGetAllianceRecharge.Response();
        response.datas = Lists.newArrayList();
        UserInfo user = context.getUser();
        AllianceInfo allianceInfo = AllianceService.instance.getAllianceInfo(user.getAllianceId());
        if(allianceInfo == null){
            return response;
        }

        AllianceRechargeActivityConf conf = AllianceRechargeActivityManager.instance.getCurrentActivity();
        if (conf == null) {
            response.leftTime = -1;
            return response;
        }
        if(allianceInfo.getCreateTime() < conf.getBase().getBeginTime()){
            response.leftTime = -1;
            return response;
        }
        UserAllianceRechargeActivity userAllianceRechargeActivity = ActivityService.instance.findOrCreateUserAllianceRechargeActivity(user.getId(), conf.getId());
        AllianceRechargeActivity allianceRechargeActivity = ActivityService.instance.getAllianceRechargeActivity(user.getAllianceId(), conf.getId());
        if(allianceRechargeActivity == null){
            allianceRechargeActivity = new AllianceRechargeActivity();
            allianceRechargeActivity.setAllianceId(user.getAllianceId());
            allianceRechargeActivity.setActivityId(conf.getId());
            allianceRechargeActivity.setRechargeCount(0);
            allianceRechargeActivity.setCreateTime(Time.nowInt());
            ActivityService.instance.create(allianceRechargeActivity);
        }
        response.leftTime = (allianceInfo.getCreateTime() + conf.getValidTime()) - Time.nowInt();
        for(Entry<Integer, TaskRewardConf> entry:conf.getTasks().entrySet()){
            TaskRewardConf task = entry.getValue();
            ViewAllianceRecharge view = new ViewAllianceRecharge();
            view.state = userAllianceRechargeActivity.reward(task.getId());
            view.needCount = task.getCount();
            view.rechargeCount = allianceRechargeActivity.getRechargeCount();
            view.rewards = task.getRewards();
            response.datas.add(view);
        }
        return response;
    }


    @RPCMethodAnnotation
    public RPCQueryFeedBoxAct.Response queryFeedBox(RequestContext context, RPCQueryFeedBoxAct.Request request) {
        UserInfo user = context.getUser();
        return FeedBoxActivityService.instance.queryFeedBox(user, request.activityId);
    }

    @RPCMethodAnnotation
    public RPCRewardFeedBox.Response rewardFeedBox(RequestContext context, RPCRewardFeedBox.Request request) {
        UserInfo user = context.getUser();

        FeedBoxActivityConf curAct = FeedBoxActivityManager.instance.getCurrentActivity();
        Assertion.notNull(curAct, RPCErrorType.ErrorDataError, "user %d cur act is null", user.getId());

        Long activityId = curAct.getId();
        UserFeedBoxActivity userFeedBoxActivity = ActivityService.instance.getUserActivityByActivityId(UserFeedBoxActivity.class, user.getId(), activityId);
        Assertion.notNull(userFeedBoxActivity, RPCErrorType.ErrorDataError, "user %d UserFeedBoxActivity is null", user.getId());

        List<Reward> rewards = Lists.newArrayList();
        boolean all = false;
        List<FeedLevelConf> levelConfs = curAct.getLevelConfs();
        for (FeedLevelConf levelConf : levelConfs) {
            if (userFeedBoxActivity.canLevelReward(levelConf.getLevel())) {
                userFeedBoxActivity.markLevelReward(levelConf.getLevel(), Time.nowLong());
                if (!rewards.isEmpty()) {
                    all = true;
                }
                rewards.addAll(levelConf.getReward1());
            }
            if (userFeedBoxActivity.canUnlockLevelReward(levelConf.getLevel())) {
                userFeedBoxActivity.markUnlockLevelReward(levelConf.getLevel(), Time.nowLong());
                if (!rewards.isEmpty()) {
                    all = true;
                }
                rewards.addAll(levelConf.getReward2());
            }
        }

        List<Reward> giveRewards = RewardUtil.combine(rewards);

        RewardService.getInstance().giveRewards(user, giveRewards);

        CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());

        RPCRewardFeedBox.Response response = new RPCRewardFeedBox.Response();
        response.rewards = giveRewards;
        response.all = all;

        ActivityService.instance.update(userFeedBoxActivity);

        return response;
    }

    @RPCMethodAnnotation
    public RPCFeedItemToFeedBoxAct.Response feedItemToFeedBox(RequestContext context, RPCFeedItemToFeedBoxAct.Request request) {
        UserInfo user = context.getUser();
        FeedBoxActivityConf activityConf = FeedBoxActivityManager.instance.getCurrentActivity();
        Assertion.notNull(activityConf, RPCErrorType.ErrorActivityNoExists, "current have no feedbox activity");
        return FeedBoxActivityService.instance.feed(user, request.itemGid, request.itemCount, activityConf);
    }

    @RPCMethodAnnotation
    public RPCUnLockMojoLevelFeedBoxAct.Response unlockMojoLevelFeedBoxAct(RequestContext context, RPCUnLockMojoLevelFeedBoxAct.Request request) {
        UserInfo user = context.getUser();
        FeedBoxActivityConf activityConf = FeedBoxActivityManager.instance.getCurrentActivity();
        Assertion.notNull(activityConf, RPCErrorType.ErrorActivityNoExists, "current have no feedbox activity");
        return FeedBoxActivityService.instance.unlockMojoLevel(user, request.unlockMojoLevel, activityConf);
    }

    @RPCMethodAnnotation
    public RpcQueryCumulativeLoginActivity.Response queryCumulativeLoginActivity(RequestContext context, RpcQueryCumulativeLoginActivity.Request request) {
        RpcQueryCumulativeLoginActivity.Response response = new RpcQueryCumulativeLoginActivity.Response();
        List<ActivityCumulativeLoginRuleMessage> ruleList = new ArrayList<>();
        UserInfo user = context.getUser();
        Collection<CumulativeLoginActivityConf.CumulativeLoginRuleConf> confRuleList = CumulativeLoginActivityManager.instance.getRuleList();
        long actId = CumulativeLoginActivityManager.instance.getCurrentActivity() != null ?
                CumulativeLoginActivityManager.instance.getCurrentActivity().getId() : 0L;
        UserCumulativeLoginActivity userCumulativeLoginActivity = CumulativeLoginService.instance.getUserCumulativeLoginActivity(user.getId(), actId);
        Assertion.notNull(userCumulativeLoginActivity, RPCErrorType.ErrorDataError, "user %d userCumulativeLoginActivity is null", user.getId());

        ActivityCumulativeLoginRuleMessage currentMsg;
        for (CumulativeLoginActivityConf.CumulativeLoginRuleConf conf : confRuleList) {
            currentMsg = new ActivityCumulativeLoginRuleMessage();
            currentMsg.days = conf.getDay();
            currentMsg.rewards = conf.getRewards();
            currentMsg.hero = conf.getHero();
            currentMsg.image1 = conf.getImage1();
            currentMsg.image2 = conf.getImage2();
            currentMsg.keyWords1 = conf.getKeyWords1();
            currentMsg.keyWords2 = conf.getKeyWords2();
            ruleList.add(currentMsg);
        }
        response.desc = CumulativeLoginActivityManager.instance.getDesc(user.getLanguage());
        response.activityName = CumulativeLoginActivityManager.instance.getActivityName(user.getLanguage());
        response.ruleList = ruleList;
        response.days = userCumulativeLoginActivity.getCumulativeDays();
        response.rewardState = userCumulativeLoginActivity.getRewardState();
        return response;
    }

    @RPCMethodAnnotation
    public RpcRewardCumulativeLogin.Response takeCumulativeLoginReward(RequestContext context, RpcRewardCumulativeLogin.Request request) {
        RpcRewardCumulativeLogin.Response response = new RpcRewardCumulativeLogin.Response();
        UserInfo user = context.getUser();
        CumulativeLoginActivityConf curAct = CumulativeLoginActivityManager.instance.getCurrentActivity();
        Assertion.notNull(curAct, RPCErrorType.ErrorDataError, "user %d cur act is null", user.getId());
        Assertion.isTrue(curAct.getBase().getId().longValue() == request.activityId, RPCErrorType.ErrorDataError,
                "request activity id %d, current activity id %d", request.activityId, curAct.getBase().getId()  );
        UserCumulativeLoginActivity userCumulativeLoginActivity = CumulativeLoginService.instance.getUserCumulativeLoginActivity(user.getId(),
                request.activityId);

        Assertion.notNull(userCumulativeLoginActivity, RPCErrorType.ErrorDataError, "user %d userCumulativeLoginActivity is null", user.getId());
        Assertion.isTrue(userCumulativeLoginActivity.getRewardState(), RPCErrorType.ErrorDataError, "user %d userCumulativeLoginActivity cant reward",
                user.getId());

        List<Reward> rewards = CumulativeLoginService.instance.takeReward(user,curAct);
        response.rewards = rewards;
        // update activity tips
        CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
        // 通知客户端删除活动展示内容
        /*
        if(userCumulativeLoginActivity.getCumulativeDays() == curAct.getRuleConfMap().size() && !userCumulativeLoginActivity.getRewardState()) {
            CommonResponse.addDeleteView(user.getId(), ActivityExhibitionItem.class, curAct.getId());
        }
        */
        return response;
    }
    
    @RPCMethodAnnotation
    public GroupPurchasingQuery.Response queryGroupPurchasing(RequestContext context, GroupPurchasingQuery.Request request) {
        UserInfo user = context.getUser();
        GroupPurchasingQuery.Response resp = new GroupPurchasingQuery.Response();
        GroupPurchasingAct act = GroupPurchasingDataManager.instance.getCurAct();
        if (act == null) {
            return resp;
        }
        GroupPurchasingActivityConf conf = act.getActConf();
        if (conf == null) {
            return resp;
        }
        GroupPurchasingUserScore oldScore = GroupPurchasingService.instance.findUserScore(act.getActId(), user.getId());
        Long oldAid = oldScore != null ? oldScore.getAllianceId() : null;
        GroupPurchasingUserScore userScore = GroupPurchasingService.instance.getOrCreateUserScore(act.getActId(), user.getId());
        resp.personal = GroupPurchasingService.instance.getPersonalView(userScore, conf, act);
        resp.allance = GroupPurchasingService.instance.getAllianceView(act.getActId(), userScore, conf);
        resp.server = GroupPurchasingService.instance.getServerView(act.getActId(), userScore, conf);
        resp.settleTime = (int) (act.getPurchasingTime() / 1000);
        resp.exchangeRate = conf.getExchangeRate();
        if (userScore != null) {
            resp.guide = userScore.isGuide();
            userScore.setGuide(true);
            if (!userScore.isAlliNoti() && userScore.getAllianceId() > 0 && (oldAid == null || userScore.getAllianceId() != oldAid)) {
                resp.alliNoti = true;
                userScore.setAlliNoti(true);
            } else {
                resp.alliNoti = false;
            }
            GroupPurchasingService.instance.update(userScore);
        } else {
            resp.guide = false;
        }
        if (resp.decoGidList == null) {
            resp.decoGidList = new java.util.ArrayList<Integer>();
        }
        resp.isPersonShowed = Boolean.valueOf(
                com.camelgames.doomsdayserver.gameplay13885.Phase4ActivityService.instance
                        .isGroupPurchasingIndividualPopupShown(user.getId(), act.getActId()));
        return resp;
    }
    
    @RPCMethodAnnotation
    public RPCGroupPurchasingQueryRank.Response queryGroupPurchasingRank(RequestContext context, RPCGroupPurchasingQueryRank.Request request) {
        UserInfo user = context.getUser();
        RPCGroupPurchasingQueryRank.Response resp = new RPCGroupPurchasingQueryRank.Response();
        GroupPurchasingAct act = GroupPurchasingDataManager.instance.getCurAct();
        if (act == null) {
            return resp;
        }
        GroupPurchasingActivityConf conf = act.getActConf();
        if (conf == null) {
            return resp;
        }
        if (request.type == 0) {
            resp.personal = GroupPurchasingService.instance.queryPersonalRank(act.getActId(), user.getId(), conf);
        } else if (request.type == 1) {
            resp.alliance = GroupPurchasingService.instance.queryAllianceRank(act.getActId(), user.getId(), conf);
        } else if (request.type == 2) {
            resp.server = GroupPurchasingService.instance.queryServerRank(act.getActId(), conf);
        }
        return resp;
    }

    @RPCMethodAnnotation
    public void openLottery(RequestContext context, RPCGroupPurchasingOpenLottery.Request request) {
        UserInfo user = context.getUser();
        MapNodeManager.getInstance().lockUser(user.getId());
        int itemCount = ItemService.instance.getItemCount(user.getId(), GlobalType.groupPurchasingTicket.id(), 0);
        Assertion.isTrue(itemCount > 0, RPCErrorType.ErrorDataError, "user %d have not lottery ticket", user.getId());
        GroupPurchasingAct act = GroupPurchasingDataManager.instance.getCurAct();
        Assertion.isTrue(act != null, RPCErrorType.ErrorActivityNoExists, "group purchasing activity not exists");
        Assertion.isTrue(act.isActValid(), RPCErrorType.ErrorActivityEnded, "group purchasing activity %d is end.", act.getActId());
        GroupPurchasingActivityConf conf = act.getActConf();
        Assertion.notNull(conf, RPCErrorType.ErrorActivityNoExists, "group purchasing activity not exists");
        request.actId = act.getActId();
        GroupPurchasingRouter.routeToMinSvr(user.getId(), request, null);
    }
    
    @RPCMethodAnnotation
    public RPCGroupPurchasingGetUserTaskReward.Response groupPurchasingGetUserTaskReward(RequestContext context, RPCGroupPurchasingGetUserTaskReward.Request request) {
        UserInfo user = context.getUser();
        MapNodeManager.getInstance().lockUser(user.getId());
        RPCGroupPurchasingGetUserTaskReward.Response resp = new RPCGroupPurchasingGetUserTaskReward.Response();
        GroupPurchasingAct act = GroupPurchasingDataManager.instance.getCurAct();
        Assertion.isTrue(act != null, RPCErrorType.ErrorActivityNoExists, "group purchasing activity not exists");
        Assertion.isTrue(act.isActValid(), RPCErrorType.ErrorActivityEnded, "group purchasing activity %d is end", act.getActId());
        GroupPurchasingActivityConf conf = act.getActConf();
        Assertion.notNull(conf, RPCErrorType.ErrorActivityNoExists, "group purchasing activity not exists");
        GroupPurchasingService.instance.getUserScoreReward(conf, user, request.index);
        GroupPurchasingUserScore score = GroupPurchasingService.instance.findUserScore(conf.getBase().getId(), user.getId());
        resp.personal = GroupPurchasingService.instance.getPersonalView(score, conf, act);
        CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
        return resp;
    }
    
    @RPCMethodAnnotation
    public RPCGroupPurchasingGetLotteryReward.Response groupPurchasingGetLotteryReward(RequestContext context, RPCGroupPurchasingGetLotteryReward.Request request) {
        UserInfo user = context.getUser();
        MapNodeManager.getInstance().lockUser(user.getId());
        RPCGroupPurchasingGetLotteryReward.Response resp = new RPCGroupPurchasingGetLotteryReward.Response();
        GroupPurchasingAct act = GroupPurchasingDataManager.instance.getCurAct();
        Assertion.isTrue(act != null, RPCErrorType.ErrorActivityNoExists, "group purchasing activity not exists");
        Assertion.isTrue(act.isInPurchasing(), RPCErrorType.ErrorDataError, "group purchasing activity %d not in purchasing phase.", act.getActId());
        GroupPurchasingActivityConf conf = act.getActConf();
        Assertion.notNull(conf, RPCErrorType.ErrorActivityNoExists, "group purchasing activity not exists");
        GroupPurchasingService.instance.getLotteryReward(conf, act, user);
        GroupPurchasingUserScore score = GroupPurchasingService.instance.findUserScore(conf.getBase().getId(), user.getId());
        resp.personal = GroupPurchasingService.instance.getPersonalView(score, conf, act);
        return resp;
    }
    
    @RPCMethodAnnotation
    public RPCGroupPurchasingLotteryResult.Response groupPurchasingLotteryResult(RequestContext context, RPCGroupPurchasingLotteryResult.Request request) {
        RPCGroupPurchasingLotteryResult.Response resp = new RPCGroupPurchasingLotteryResult.Response();
        GroupPurchasingAct act = GroupPurchasingDataManager.instance.getCurAct();

        Assertion.isTrue(act != null, RPCErrorType.ErrorActivityNoExists, "group purchasing activity not exists");
        Assertion.isTrue(act.isInPurchasing(), RPCErrorType.ErrorDataError, "group purchasing activity %d not in purchasing phase", act.getActId());
        GroupPurchasingActivityConf conf = act.getActConf();
        Assertion.notNull(conf, RPCErrorType.ErrorActivityNoExists, "group purchasing activity not exists");
        Map<Integer, List<ViewUserSimple>> lotteryResults = GroupPurchasingService.instance.getLotteryResult(conf);
        if (lotteryResults.containsKey(GroupPurchasingLotteryType.FirstPrize.id())) {
            resp.first.addAll(lotteryResults.get(GroupPurchasingLotteryType.FirstPrize.id()));
        }
        if (lotteryResults.containsKey(GroupPurchasingLotteryType.SecondPrize.id())) {
            resp.second.addAll(lotteryResults.get(GroupPurchasingLotteryType.SecondPrize.id()));
        }
        if (lotteryResults.containsKey(GroupPurchasingLotteryType.ThirdPrize.id())) {
            resp.third.addAll(lotteryResults.get(GroupPurchasingLotteryType.ThirdPrize.id()));
        }
        return resp;
    }
    
    @RPCMethodAnnotation
    public RPCGroupPurchasingDetails.Response groupPurchasingScoreDetails(RequestContext context, RPCGroupPurchasingDetails.Request request) {
        UserInfo user = context.getUser();
        GroupPurchasingAct act = GroupPurchasingDataManager.instance.getCurAct();
        Assertion.isTrue(act != null, RPCErrorType.ErrorActivityNoExists, "group purchasing activity not exists");
        GroupPurchasingUserScore userScore = GroupPurchasingService.instance.findUserScore(act.getActId(), user.getId());
        RPCGroupPurchasingDetails.Response resp = new RPCGroupPurchasingDetails.Response();
        if (request.type == 1) {
            Assertion.isTrue(userScore != null && userScore.getAllianceId() > 0, RPCErrorType.ErrorDataError, "group purchasing user %d dosen't bind alliance", user.getId());
            resp.rank = GroupPurchasingService.instance.getScoreAlliRank(act.getActId(), userScore.getAllianceId(), user.getId());
        } else if (request.type == 2) {
            List<ViewGroupPurchasingScoreRank> ranks = GroupPurchasingService.instance.getScoreServerRank(act.getActId(), user.getId());
            resp.rank = ranks.subList(0, Math.min(ranks.size(), 30));
            Optional<ViewGroupPurchasingScoreRank> myRank = ranks.stream().filter(s -> s.user.id == user.getId()).collect(Collectors.toList()).stream().findFirst();
            resp.myRank = myRank.isPresent() ? myRank.get().user.commonRankIndex : -1;
        }
        return resp;
    }
    
    public static void main(String[] args) {
        List<Integer> l = Lists.newArrayList(1, 2, 3);
        System.out.print(l.stream().filter(n -> n==4).collect(Collectors.toList()).stream().findFirst().orElse(-1));
    } 
    
    
    @RPCMethodAnnotation
    public void groupPurchasingLike(RequestContext context, RPCGroupPurchasingLike.Request request) {
        UserInfo user = context.getUser();
        GroupPurchasingAct act = GroupPurchasingDataManager.instance.getCurAct();
        Assertion.isTrue(act != null, RPCErrorType.ErrorActivityNoExists, "group purchasing activity not exists");
        if (request.type == 1) {
            GroupPurchasingService.instance.alliLike(act.getActId(), user.getId(), request.uid);
        } else if (request.type == 2) {
            GroupPurchasingService.instance.svrLike(act.getActId(), user.getId(), request.uid);
        }
    }
    
    @RPCMethodAnnotation
    public RPCUpdateVersionGetReward.Response updateVersionReward(RequestContext context, RPCUpdateVersionGetReward.Request request) {
        return UpdateVersionActivityService.instance.reward(context.getUser());
    }
    
    @RPCMethodAnnotation
    public RPCUpdateVersionActInfo.Response updateVersionActInfo(RequestContext context, RPCUpdateVersionActInfo.Request request) {
        UpdateVersionActivityConf conf = UpdateVersionActivityManager.instance.getCurrentActConf();
        Assertion.isTrue(conf != null, RPCErrorType.ErrorActivityNoExists, "updateVersion activity not exists");
        Response response = new RPCUpdateVersionActInfo.Response();
        response.rewardList = conf.getRewardDefaultList();
        response.content = conf.getBase().getContent(context.getUser().getLanguage());
        return response;
    }

    @RPCMethodAnnotation
    public RPCQueryMainCityBP.Response queryMainCityBP(RequestContext context, RPCQueryMainCityBP.Request request) {
        UserInfo user = context.getUser();
        RPCQueryMainCityBP.Response resp = new RPCQueryMainCityBP.Response();
        MainCityBPActivityConf conf = MainCityBPActivityManager.instance.getCurrentActivityConf();
        Assertion.notNull(conf, RPCErrorType.ErrorActivityNoExists, "maincity bp activity not exist!");
        UserMainCityBPActInfo info = MainCityBPActivityService.instance.findActInfo(user.getId());
        Assertion.notNull(info, RPCErrorType.ErrorActivityNoExists, "maincity bp activity info not exist!");
        resp.paid = info.isPaid();
        resp.view = MainCityBPActivityService.instance.toView(info);
        resp.showRewards = conf.getShowRewards();
        return resp;
    }

    @RPCMethodAnnotation
    public RPCClaimMainCityBPReward.Response claimMainCityBPReward(RequestContext context, RPCClaimMainCityBPReward.Request request) {
        UserInfo user = context.getUser();
        MainCityBPActivityConf conf = MainCityBPActivityManager.instance.getCurrentActivityConf();
        Assertion.notNull(conf, RPCErrorType.ErrorActivityNoExists, "maincity bp activity not exist!");
        UserMainCityBPActInfo info = MainCityBPActivityService.instance.findActInfo(user.getId());
        Assertion.notNull(info, RPCErrorType.ErrorActivityNoExists, "maincity bp activity info not exist!");
        List<Reward> giveRewards = Lists.newArrayList();
        boolean all = false;
        int cityLevel = CityService.instance.getCityLevel(info.getUserId()) + 1;
        Map<Integer, MainCityBPReward> rewards = conf.getRewards();
        int size = rewards.size();
        for (int i = 1; i <= size; i++) {
            MainCityBPReward reward = rewards.get(i);
            if (cityLevel >= i && info.getNormalRewardLevel() < i) {
                info.setNormalRewardLevel(info.getNormalRewardLevel() + 1);
                if (!giveRewards.isEmpty()) {
                    all = true;
                }
                giveRewards.addAll(reward.getNormalRewards());
            }
            if (cityLevel >= i && info.isPaid() && info.getPaidRewardLevel() < i) {
                info.setPaidRewardLevel(info.getPaidRewardLevel() + 1);
                if (!giveRewards.isEmpty()) {
                    all = true;
                }
                giveRewards.addAll(reward.getPayRewards());
            }
        }
        RewardService.getInstance().giveRewards(user, giveRewards);
        MainCityBPActivityService.instance.update(info);
        RPCClaimMainCityBPReward.Response resp = new RPCClaimMainCityBPReward.Response();
        resp.view = MainCityBPActivityService.instance.toView(info);
        resp.rewards = giveRewards;
        resp.all = all;
        CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
        return resp;
    }

    @RPCMethodAnnotation
    public RPCQueryLoginActivityReward.Response queryLoginActivityReward(RequestContext context, RPCQueryLoginActivityReward.Request request) {
        UserInfo user = context.getUser();
        LoginRewardActivityConf conf = LoginRewardActivityManager.instance.getCurrentActConf();
        Assertion.isTrue(conf != null, RPCErrorType.ErrorActivityNoExists, "login reward activity not exists");
        RPCQueryLoginActivityReward.Response response = new RPCQueryLoginActivityReward.Response();
        response.rewards = LoginRewardActivityManager.instance.getReward(conf, user);
        long nextRewardTime = Time.startOfDay(Time.nowLong() + Time.Day) / 1000;
        long activityEndTime = conf.getBase().getEndTime();
        response.nextReward = activityEndTime > nextRewardTime;
        response.nextTime = Math.min(activityEndTime, nextRewardTime);
        response.loginReward = LoginRewardActivityManager.instance.canGetReward(conf, user);
        return response;
    }

    @RPCMethodAnnotation
    public RPCGetLoginActivityReward.Response getLoginActivityReward(RequestContext context, RPCGetLoginActivityReward.Request request) {
        UserInfo user = context.getUser();
        LoginRewardActivityConf conf = LoginRewardActivityManager.instance.getCurrentActConf();
        Assertion.isTrue(conf != null, RPCErrorType.ErrorActivityNoExists, "login reward activity no exists");
        RPCGetLoginActivityReward.Response response = new RPCGetLoginActivityReward.Response();
        Assertion.isTrue(LoginRewardActivityManager.instance.canGetReward(conf, user), RPCErrorType.ErrorActivityGotReward, "login reward activity got reward. user %d", user.getId());
        response.rewards = LoginRewardActivityManager.instance.userGetReward(conf, user);
        return response;
    }

    @RPCMethodAnnotation
    public RPCPopCommunityQuery.Response popCommunityQuery(RequestContext context, RPCPopCommunityQuery.Request request) {
        UserInfo user = context.getUser();
        CommunityActivityConf conf = CommunityActivityManager.instance.getCurrentActConf();
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "user %d CommunityActivityConf is null.", user.getId());
        UserCommunityActivity userCommunityActivity = ActivityService.instance.getUserActivityByActivityId(UserCommunityActivity.class, user.getId(), conf.id());
        RPCPopCommunityQuery.Response response = new RPCPopCommunityQuery.Response();
        response.rewards = conf.getRewards();
        response.state = userCommunityActivity != null && Time.isSameDay(Time.nowLong(), userCommunityActivity.getRewardTime());
        return response;
    }

    @RPCMethodAnnotation
    public RPCPopCommunityReward.Response popCommunityReward(RequestContext context, RPCPopCommunityReward.Request request) {
        UserInfo user = context.getUser();
        CommunityActivityConf conf = CommunityActivityManager.instance.getCurrentActConf();
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "user %d CommunityActivityConf is null.", user.getId());
        UserCommunityActivity userCommunityActivity = ActivityService.instance.getOrCreateUserCommunityActivity(user.getId(), conf.id());
        Assertion.isFalse(Time.isSameDay(Time.nowLong(), userCommunityActivity.getRewardTime()), RPCErrorType.ErrorDataError, "user %d already take PopCommunity reward.", user.getId());
        userCommunityActivity.setRewardTime(Time.nowLong());
        ActivityService.instance.update(userCommunityActivity);
        RewardService.getInstance().giveRewards(user, conf.getRewards());
        CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
        RPCPopCommunityReward.Response response = new RPCPopCommunityReward.Response();
        response.rewards = conf.getRewards();
        return response;
    }

    @RPCMethodAnnotation
    public RPCPopCommunity.Response getPopCommunity(RequestContext context, RPCPopCommunity.Request request) {
        UserInfo user = context.getUser();
        CommunityActivityConf conf = CommunityActivityManager.instance.getCurrentActConf();
        if (conf != null) {
            UserCommunityActivity userCommunityActivity = ActivityService.instance.getUserActivityByActivityId(UserCommunityActivity.class, user.getId(), conf.id());
            if (userCommunityActivity == null) {
                userCommunityActivity = new UserCommunityActivity();
                userCommunityActivity.setActivityId(conf.id());
                userCommunityActivity.setUserId(user.getId());
                userCommunityActivity.setLastPopTime(0);
                ActivityService.instance.create(userCommunityActivity);
            }
            userCommunityActivity.setLastPopTime(Time.nowLong());
            ActivityService.instance.update(userCommunityActivity);
        }
        return new RPCPopCommunity.Response();
    }

    @RPCMethodAnnotation
    public RPCPopExpireNotification.Response popExpireNotification(RequestContext context, RPCPopExpireNotification.Request request) {
        UserInfo user = context.getUser();
        ExpireNotificationActivityConf conf = ExpireNotificationActivityManager.instance.getCurrentActConf();
        if (conf != null) {
            int date = Time.getDate(Time.nowLong());
            UserExpireNotificationActivity userExpireNotificationActivity = ExpireNotificationActivityManager.instance.getUserExpireActivity(user.getId(), conf.id());
            userExpireNotificationActivity.recordNotificationTimes(date, request.id);
            ActivityService.instance.update(userExpireNotificationActivity);
        }
        return new RPCPopExpireNotification.Response();
    }

    @RPCMethodAnnotation
    public RPCSurpriseBoxQuery.Response surpriseBoxQuery(RequestContext context, RPCSurpriseBoxQuery.Request request) {
        UserInfo user = context.getUser();
        SurpriseBoxActivityConf conf = SurpriseBoxActivityManager.instance.getCurrentActConf();
        Assertion.notNull(conf, RPCErrorType.ErrorDataError, "no valid surprisebox activity.");
        UserSurpriseBoxActivity userSurpriseBoxActivity = SurpriseBoxService.getInstance().getUserActivity(user.getId(), conf.id());
        List<ViewSurpriseBoxTask> viewList = Lists.newArrayList();
        Map<Integer, SurpriseBoxActivityConf.SubTaskConf> taskConfMap = conf.getSubTaskConfMap();
        taskConfMap.forEach((k, v) -> {
            ViewSurpriseBoxTask task = new ViewSurpriseBoxTask();
            task.taskId = k;
            task.taskType = v.getType().id();
            task.taskDesc = conf.getBase().getl10nText(String.valueOf(v.getType().id()), user.getLanguage());
            task.requirement = v.getRequireNum();
            task.showReward = v.getRewards();
            task.status = userSurpriseBoxActivity.getStatus().getOrDefault(k, GameEnums.ActivityTaskStatus.unfinished.id());
            int count = userSurpriseBoxActivity.getCount().getOrDefault(k, 0);
            task.count = count >= task.requirement ? task.requirement : count;
            task.jumpId = v.getJumpId();
            viewList.add(task);
        });

        RPCSurpriseBoxQuery.Response response = new RPCSurpriseBoxQuery.Response();
        response.openGate = userSurpriseBoxActivity.isOpenGate();
        response.showReward = conf.getSubChestReward().getShowRewards();
        response.tasks = viewList;
        return response;
    }

    @RPCMethodAnnotation
    public RPCSurpriseBoxOpen.Response surpriseBoxOpen(RequestContext context, RPCSurpriseBoxOpen.Request request) {
        UserInfo user = context.getUser();
        SurpriseBoxActivityConf conf = SurpriseBoxActivityManager.instance.getCurrentActConf();
        Assertion.notNull(conf, RPCErrorType.ErrorDataError, "no valid surprisebox activity.");
        Reward reward = conf.getSubChestReward().getRandomReward().get();
        Reward payReward = new Reward(conf.getSubChestReward().getToken(), 0, 1);
        RewardService.getInstance().pay(user, payReward);
        RewardService.getInstance().giveReward(user, reward);
        RPCSurpriseBoxOpen.Response response = new RPCSurpriseBoxOpen.Response();
        UserSurpriseBoxActivity userSurpriseBoxActivity = SurpriseBoxService.getInstance().getUserActivity(user.getId(), conf.id());
        if (!userSurpriseBoxActivity.isOpenGate()) {
            response.popGate = true;
            userSurpriseBoxActivity.setOpenGate(true);
            userSurpriseBoxActivity.setLastPopTime(Time.nowLong());
            ActivityService.instance.update(userSurpriseBoxActivity);
        } else {
            response.popGate = false;
        }
        response.showReward = Lists.newArrayList(reward);
        CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
        return response;
    }

    @RPCMethodAnnotation
    public RPCSurpriseBoxTakeReward.Response surpriseBoxTakeReward(RequestContext context, RPCSurpriseBoxTakeReward.Request request) {
        UserInfo user = context.getUser();
        SurpriseBoxActivityConf conf = SurpriseBoxActivityManager.instance.getCurrentActConf();
        Assertion.notNull(conf, RPCErrorType.ErrorDataError, "no valid surprisebox activity.");
        UserSurpriseBoxActivity userSurpriseBoxActivity = SurpriseBoxService.getInstance().getUserActivity(user.getId(), conf.id());
        Assertion.isTrue(userSurpriseBoxActivity.isFinished(request.taskId), RPCErrorType.ErrorDataError, "surprisebox activity taskId %d not finished.", request.taskId);
        List<Reward> rewards = conf.getSubTaskConfMap().get(request.taskId).getRewards();
        RewardService.getInstance().giveRewards(user, rewards);
        userSurpriseBoxActivity.reward(request.taskId);
        ActivityService.instance.update(userSurpriseBoxActivity);
        List<ViewSurpriseBoxTask> viewList = Lists.newArrayList();
        Map<Integer, SurpriseBoxActivityConf.SubTaskConf> taskConfMap = conf.getSubTaskConfMap();
        taskConfMap.forEach((k, v) -> {
            ViewSurpriseBoxTask task = new ViewSurpriseBoxTask();
            task.taskId = k;
            task.taskType = v.getType().id();
            task.taskDesc = conf.getBase().getl10nText(String.valueOf(v.getType().id()), user.getLanguage());
            task.requirement = v.getRequireNum();
            task.showReward = v.getRewards();
            task.status = userSurpriseBoxActivity.getStatus().getOrDefault(k, GameEnums.ActivityTaskStatus.unfinished.id());
            task.count = userSurpriseBoxActivity.getCount().getOrDefault(k, 0);
            task.jumpId = v.getJumpId();
            viewList.add(task);
        });
        RPCSurpriseBoxTakeReward.Response response = new RPCSurpriseBoxTakeReward.Response();
        response.openGate = userSurpriseBoxActivity.isOpenGate();
        response.tasks = viewList;
        CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
        return response;
    }

    @RPCMethodAnnotation
    public RPCSurpriseBoxJumpLog.Response surpriseBoxJumpLog(RequestContext context, RPCSurpriseBoxJumpLog.Request request) {
        UserInfo user = context.getUser();
        SurpriseBoxActivityConf conf = SurpriseBoxActivityManager.instance.getCurrentActConf();
        Assertion.notNull(conf, RPCErrorType.ErrorDataError, "no valid surprisebox activity.");
        UserSurpriseBoxActivity userSurpriseBoxActivity = SurpriseBoxService.getInstance().getUserActivity(user.getId(), conf.id());
        if (!userSurpriseBoxActivity.isJump()) {
            userSurpriseBoxActivity.setJump(true);
            ActivityService.instance.update(userSurpriseBoxActivity);
        }
        return new RPCSurpriseBoxJumpLog.Response();
    }

    @RPCMethodAnnotation
    public RPCSurpriseBoxNewQuery.Response surpriseBoxNewQuery(RequestContext context, RPCSurpriseBoxNewQuery.Request request) {
        UserInfo user = context.getUser();
        SurpriseBoxNewActivityConf conf = SurpriseBoxNewActivityManager.instance.getCurrentActConf();
        Assertion.notNull(conf, RPCErrorType.ErrorDataError, "no valid surpriseboxnew activity.");
        UserSurpriseBoxNewActivity userActivity = SurpriseBoxNewService.getInstance().getUserActivity(user.getId(), conf.id());
        List<ViewSurpriseBoxTask> viewList = Lists.newArrayList();
        Map<Integer, SurpriseBoxNewActivityConf.SubTaskConf> taskConfMap = conf.getSubTaskConfMap();
        int day = Time.getDaysToNow(conf.getBase().getBeginTime());
        taskConfMap.forEach((k, v) -> {
            ViewSurpriseBoxTask task = new ViewSurpriseBoxTask();
            task.taskId = k;
            task.taskType = v.getType().id();
            task.taskDesc = conf.getBase().getl10nText(String.valueOf(v.getType().id()), user.getLanguage());
            task.requirement = v.getRequireNum();
            task.showReward = v.getRewards();
            task.status = userActivity.getStatus().getOrDefault(day, Maps.newHashMap()).getOrDefault(k, GameEnums.ActivityTaskStatus.unfinished.id());
            int count = userActivity.getCount().getOrDefault(day, Maps.newHashMap()).getOrDefault(k, 0);
            task.count = count >= task.requirement ? task.requirement : count;
            task.jumpId = v.getJumpId();
            viewList.add(task);
        });

        RPCSurpriseBoxNewQuery.Response response = new RPCSurpriseBoxNewQuery.Response();
        response.openGate = userActivity.isOpenGate();
        response.tasks = viewList;
        response.taskDesc = conf.getBase().getl10nText(conf.taskDesc, user.getLanguage());
        response.refreshDesc = conf.getBase().getl10nText(conf.refreshDesc, user.getLanguage());
        response.popPanelTitle = conf.getBase().getl10nText(conf.popPanelTitle, user.getLanguage());
        response.popPanelContent = conf.getBase().getl10nText(conf.popPanelContent, user.getLanguage());
        response.popLink = conf.getBase().getl10nText(conf.outerLink, user.getLanguage());
        if (conf.getBase().getEndTime() > Time.nowInt() + Time.DailyTime) {
            response.nextRefreshTime = Time.startOfDay(Time.nowLong() + Time.Day);
        }
        return response;
    }

    @RPCMethodAnnotation
    public RPCSurpriseBoxNewTakeReward.Response surpriseBoxNewTakeReward(RequestContext context, RPCSurpriseBoxNewTakeReward.Request request) {
        UserInfo user = context.getUser();
        SurpriseBoxNewActivityConf conf = SurpriseBoxNewActivityManager.instance.getCurrentActConf();
        Assertion.notNull(conf, RPCErrorType.ErrorDataError, "no valid surprisebox new activity.");
        UserSurpriseBoxNewActivity userActivity = SurpriseBoxNewService.getInstance().getUserActivity(user.getId(), conf.id());
        int day = Time.getDaysToNow(conf.getBase().getBeginTime());
        Assertion.isTrue(userActivity.isFinished(day, request.taskId), RPCErrorType.ErrorDataError, "surprisebox new activity taskId %d not finished.", request.taskId);
        List<Reward> rewards = conf.getSubTaskConfMap().get(request.taskId).getRewards();
        RewardService.getInstance().giveRewards(user, rewards);
        RPCSurpriseBoxNewTakeReward.Response response = new RPCSurpriseBoxNewTakeReward.Response();
        userActivity.reward(day, request.taskId);
        userActivity.setOpenGate(true);
        long now = Time.nowLong();
        if (!Time.isSameDay(userActivity.getLastRewardTime(), now)) {
            userActivity.setLastRewardTime(now);
            response.popGate = true;
        } else {
            response.popGate = false;
        }
        ActivityService.instance.update(userActivity);
        List<ViewSurpriseBoxTask> viewList = Lists.newArrayList();
        Map<Integer, SurpriseBoxNewActivityConf.SubTaskConf> taskConfMap = conf.getSubTaskConfMap();
        taskConfMap.forEach((k, v) -> {
            ViewSurpriseBoxTask task = new ViewSurpriseBoxTask();
            task.taskId = k;
            task.taskType = v.getType().id();
            task.taskDesc = conf.getBase().getl10nText(String.valueOf(v.getType().id()), user.getLanguage());
            task.requirement = v.getRequireNum();
            task.showReward = v.getRewards();
            task.status = userActivity.getStatus().getOrDefault(day, Maps.newHashMap()).getOrDefault(k, GameEnums.ActivityTaskStatus.unfinished.id());
            task.count = userActivity.getCount().getOrDefault(day, Maps.newHashMap()).getOrDefault(k, 0);
            task.jumpId = v.getJumpId();
            viewList.add(task);
        });
        response.openGate = userActivity.isOpenGate();
        response.tasks = viewList;
        CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
        return response;
    }

    @RPCMethodAnnotation
    public RPCSurpriseBoxNewJumpLog.Response surpriseBoxNewJumpLog(RequestContext context, RPCSurpriseBoxNewJumpLog.Request request) {
        UserInfo user = context.getUser();
        SurpriseBoxNewActivityConf conf = SurpriseBoxNewActivityManager.instance.getCurrentActConf();
        Assertion.notNull(conf, RPCErrorType.ErrorDataError, "no valid surprisebox activity.");
        UserSurpriseBoxNewActivity userActivity = SurpriseBoxNewService.getInstance().getUserActivity(user.getId(), conf.id());
        if (!userActivity.isJump()) {
            userActivity.setJump(true);
            SurpriseBoxNewService.instance.update(userActivity);
        }
        return new RPCSurpriseBoxNewJumpLog.Response();
    }

    @RPCMethodAnnotation
    public RPCGsWebPaymentInvitation.Response gsWebPaymentInvitation(RequestContext context, RPCGsWebPaymentInvitation.Request request) {
        WebPaymentInvitationActivityConf conf = WebPaymentInvitationActivityManager.instance.getCurrentActConf();
        Assertion.notNull(conf, RPCErrorType.ErrorDataError, "no valid web invitation activity.");
        UserWebPaymentInvitationRecord record = new UserWebPaymentInvitationRecord();
        record.setActivityId(conf.getBase().getId());
        record.setUserId(request.userId);
        record.setInviteByUserId(request.inviteByUserId);
        record.setProcessed(false);
        ActivityService.instance.create(record);
        return new RPCGsWebPaymentInvitation.Response();
    }

    @RPCMethodAnnotation
    public RPCRemoveNewTips.Response removeNewTips(RequestContext context, RPCRemoveNewTips.Request request) {
        Long activityId = request.activityId;
        List<Integer> removeIds = request.removeIds;
        UserInfo user = context.getUser();
        ActivityBaseConf conf = (activityId == null) ? null : ActivityConfManager.instance.getActivityBaseConf(activityId);
        if (conf == null) {
            // 1.3.885 EntryHub synthetic/batch activities are managed outside legacy ActivityConfManager;
            // treat removeNewTips as a clean no-op instead of returning ErrorActivityNoExists (code 202).
            CommonResponse.getUpdate(user.getId()).newActTips = ActivityTipService.getNewTips(user.getId());
            return new RPCRemoveNewTips.Response();
        }
        ActivityType type = conf.getType();
        switch (type) {
            case AllianceTreasure:
                AllianceTreasureActivityService.instance.removeNewTips(user.getId(), removeIds);
                break;
            case GroupPurchasing:
                GroupPurchasingService.instance.removeNewTips(user.getId(), removeIds, request.param);
                break;
            case NewLottery:
                NewLotteryActivityService.instance.removeNewTips(user.getId(), removeIds);
                break;
            case Monopoly:
                MonopolyService.instance.removeNewTips(user.getId(), removeIds);
                break;
            case FifthAnniversaryGiveFlower:
                FifthAnniversaryGiveFlowerService.instance.removeNewTips(user.getId(), removeIds, request.param);
                break;
            case CatchFish:
                CatchFishActivityService.instance.removeNewTips(user.getId(), removeIds);
                break;
            default:
                break;
        }
        CommonResponse.getUpdate(user.getId()).newActTips = ActivityTipService.getNewTips(user.getId());
        return new RPCRemoveNewTips.Response();
    }
}
