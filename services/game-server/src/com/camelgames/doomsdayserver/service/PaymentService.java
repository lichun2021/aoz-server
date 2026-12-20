package com.camelgames.doomsdayserver.service;

import com.alipay.api.AlipayApiException;
import com.alipay.api.AlipayClient;
import com.alipay.api.DefaultAlipayClient;
import com.alipay.api.domain.AlipayTradeAppPayModel;
import com.alipay.api.request.AlipayTradeAppPayRequest;
import com.alipay.api.response.AlipayTradeAppPayResponse;
import com.camelgames.AOZCoinBuyType;
import com.camelgames.Assertion;
import com.camelgames.ChannelUtil;
import com.camelgames.UnknownException;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.ActCollectionType;
import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.BuildQueueType;
import com.camelgames.doomsdayserver.GameEnums.DiligenceType;
import com.camelgames.doomsdayserver.GameEnums.FourthAnniversaryBpTask;
import com.camelgames.doomsdayserver.GameEnums.OperateTkWarLogType;
import com.camelgames.doomsdayserver.GameEnums.OperateValleyWarLogType;
import com.camelgames.doomsdayserver.GameEnums.PaymentType;
import com.camelgames.doomsdayserver.GameEnums.RealmTaskType;
import com.camelgames.doomsdayserver.GameEnums.UserPackageGiftType;
import com.camelgames.doomsdayserver.GameEnums.UserPromoteActiveTaskType;
import com.camelgames.doomsdayserver.GameEnums.WeekCardConfType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.ServerEnums.BattlePassTaskType;
import com.camelgames.doomsdayserver.bean.AllianceMember;
import com.camelgames.doomsdayserver.bean.Building;
import com.camelgames.doomsdayserver.bean.FadeCardInfo;
import com.camelgames.doomsdayserver.bean.HeroInfo;
import com.camelgames.doomsdayserver.bean.MonthCardInfo;
import com.camelgames.doomsdayserver.bean.PaymentExceptionOrder;
import com.camelgames.doomsdayserver.bean.PaymentOrder;
import com.camelgames.doomsdayserver.bean.PaymentPackageFreeRecord;
import com.camelgames.doomsdayserver.bean.PaymentRecord;
import com.camelgames.doomsdayserver.bean.PaymentRecord.PaymentRecordOptimize;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UraniumCardInfo;
import com.camelgames.doomsdayserver.bean.UserAOZCoinLog;
import com.camelgames.doomsdayserver.bean.UserBindGiftcard;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserInfoExt;
import com.camelgames.doomsdayserver.bean.UserPaymentPackageAccumulatePower;
import com.camelgames.doomsdayserver.bean.UserPaymentPoint;
import com.camelgames.doomsdayserver.bean.WeekCardInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.actcollectionfornewuser.UserAcCumuLoginAct;
import com.camelgames.doomsdayserver.bean.activity.blackfriday.UserBigHitAct;
import com.camelgames.doomsdayserver.bean.activity.blackfriday.UserCumuLoginAct;
import com.camelgames.doomsdayserver.bean.activity.common.AllianceBountyActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.BattlePassActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.BuildActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.GroupPurchasingActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.InCityWarActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.LuckyDrawActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.MainCityBPActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.MonopolyConf;
import com.camelgames.doomsdayserver.bean.activity.common.NewBattlePassActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.NewLotteryActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.RoyalWarActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.SurvivalWarActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.UnrivaledMonthlyActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.ValleyWarActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.WebPayBonusActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.WebPayBonusActivityConf.BonusConf;
import com.camelgames.doomsdayserver.bean.activity.common.WebPaymentPackActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.threekingdom.ThreeKingdomActivityConf;
import com.camelgames.doomsdayserver.bean.activity.dungeonexplorer.UserDungeonPayDetail;
import com.camelgames.doomsdayserver.bean.activity.user.UserAllianceBountyActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserBattlePassActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserCatchFishAct;
import com.camelgames.doomsdayserver.bean.activity.user.UserFifthAnniversaryBpAct;
import com.camelgames.doomsdayserver.bean.activity.user.UserFifthAnniversaryGiveFlowerActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserFourthAnniversaryBpAct;
import com.camelgames.doomsdayserver.bean.activity.user.UserMainCityBPActInfo;
import com.camelgames.doomsdayserver.bean.activity.user.UserNewBattlePassActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserOpenCustomActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserPackagePaymentActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserUraniumWishCard;
import com.camelgames.doomsdayserver.bean.activity.user.UserWebPayBonusLog;
import com.camelgames.doomsdayserver.bean.activity.user.UserWebPaymentPackActivity;
import com.camelgames.doomsdayserver.bean.items.ItemInfo;
import com.camelgames.doomsdayserver.bean.newminigame.UserUnrivaledMonthlyActivity;
import com.camelgames.doomsdayserver.buildActivity.BuildActivityDataManager;
import com.camelgames.doomsdayserver.buildActivity.BuildActivityService;
import com.camelgames.doomsdayserver.buildActivity.bean.centerdb.BuildAct;
import com.camelgames.doomsdayserver.configs.AOZCoinExPaymentConf;
import com.camelgames.doomsdayserver.configs.AOZCoinPaymentConf;
import com.camelgames.doomsdayserver.configs.AllianceBountyPaymentConf;
import com.camelgames.doomsdayserver.configs.BattlePassCardConf;
import com.camelgames.doomsdayserver.configs.CatchFishActivityConf;
import com.camelgames.doomsdayserver.configs.CatchFishFoodPayConf;
import com.camelgames.doomsdayserver.configs.CatchFishPayConf;
import com.camelgames.doomsdayserver.configs.CnAlipayInfoConf;
import com.camelgames.doomsdayserver.configs.CollectHeroActivityConf;
import com.camelgames.doomsdayserver.configs.CollectHeroPayConf;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.ConstructPayConf;
import com.camelgames.doomsdayserver.configs.CustomPaymentConf;
import com.camelgames.doomsdayserver.configs.EmergencyTrainingActivityConf;
import com.camelgames.doomsdayserver.configs.ExpeditionWarPreparePaymentConf;
import com.camelgames.doomsdayserver.configs.FadeCardConf;
import com.camelgames.doomsdayserver.configs.FifthAnniversaryGiveFlowerPayConf;
import com.camelgames.doomsdayserver.configs.FourthAnniversaryBpPayConf;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.GooglePayInfoConf;
import com.camelgames.doomsdayserver.configs.GroupPurchasingAlliancePaymentConf;
import com.camelgames.doomsdayserver.configs.GroupPurchasingServerPaymentConf;
import com.camelgames.doomsdayserver.configs.HandOfMidasConf;
import com.camelgames.doomsdayserver.configs.HeroConf;
import com.camelgames.doomsdayserver.configs.HeroConfManager;
import com.camelgames.doomsdayserver.configs.HeroLotteryActivityConf;
import com.camelgames.doomsdayserver.configs.HeroLotteryPayConf;
import com.camelgames.doomsdayserver.configs.InCityWarPayConf;
import com.camelgames.doomsdayserver.configs.ItemConf.ItemLevelConf;
import com.camelgames.doomsdayserver.configs.ItemConfManager;
import com.camelgames.doomsdayserver.configs.LuckyDrawPayConf;
import com.camelgames.doomsdayserver.configs.MainCityBPPayConf;
import com.camelgames.doomsdayserver.configs.MojoPaymentConf;
import com.camelgames.doomsdayserver.configs.MonopolyPayConf;
import com.camelgames.doomsdayserver.configs.MonthCardConf;
import com.camelgames.doomsdayserver.configs.NewBattlePassCardConf;
import com.camelgames.doomsdayserver.configs.NewLotteryTicketPaymentConf;
import com.camelgames.doomsdayserver.configs.PackagePaymentConf;
import com.camelgames.doomsdayserver.configs.PackagePaymentConf.PackagePaymentConfGroup;
import com.camelgames.doomsdayserver.configs.PaymentConf;
import com.camelgames.doomsdayserver.configs.PaymentConfManager;
import com.camelgames.doomsdayserver.configs.RoyalWarPayConf;
import com.camelgames.doomsdayserver.configs.STWarHospitalPayConf;
import com.camelgames.doomsdayserver.configs.SignBattlePassPayConf;
import com.camelgames.doomsdayserver.configs.SurvivalWarPayConf;
import com.camelgames.doomsdayserver.configs.TitanActivePaymentConf;
import com.camelgames.doomsdayserver.configs.TkHuntTreasurePaymentConf;
import com.camelgames.doomsdayserver.configs.TkWarPaymentConf;
import com.camelgames.doomsdayserver.configs.TrialPaymentConf;
import com.camelgames.doomsdayserver.configs.UnrivaledMonthlyPayConf;
import com.camelgames.doomsdayserver.configs.UnrivaledTalentPayConf;
import com.camelgames.doomsdayserver.configs.UraniumCardConf;
import com.camelgames.doomsdayserver.configs.UraniumWishCardActivityConf;
import com.camelgames.doomsdayserver.configs.UraniumWishCardPayConf;
import com.camelgames.doomsdayserver.configs.ValleyWarPaymentConf;
import com.camelgames.doomsdayserver.configs.ViewAOZCoinExPaymentItem;
import com.camelgames.doomsdayserver.configs.ViewAOZCoinPaymentItem;
import com.camelgames.doomsdayserver.configs.ViewMojoPaymentItem;
import com.camelgames.doomsdayserver.configs.ViewNewLotteryPaymentConf;
import com.camelgames.doomsdayserver.configs.ViewPackagePaymentItem;
import com.camelgames.doomsdayserver.configs.WebGiftPayConf;
import com.camelgames.doomsdayserver.configs.WebPayConf;
import com.camelgames.doomsdayserver.configs.WeekCardConf;
import com.camelgames.doomsdayserver.configs.actcollectionfornewuser.AcCumuLoginActivityConf;
import com.camelgames.doomsdayserver.configs.actcollectionfornewuser.AcCumuLoginPaymentConf;
import com.camelgames.doomsdayserver.configs.blackfriday.BigHitActivityConf;
import com.camelgames.doomsdayserver.configs.blackfriday.BigHitPaymentConf;
import com.camelgames.doomsdayserver.configs.blackfriday.CumuLoginActivityConf;
import com.camelgames.doomsdayserver.configs.blackfriday.CumuLoginPaymentConf;
import com.camelgames.doomsdayserver.configs.blackfriday.TaskTypeEnum;
import com.camelgames.doomsdayserver.configs.fifthanniversary.FifthAnniversaryBpConf;
import com.camelgames.doomsdayserver.configs.fifthanniversary.FifthAnniversaryGiveFlowerConf;
import com.camelgames.doomsdayserver.configs.fourthanniversary.FourthAnniversaryBpConf;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionWarService;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWar;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWarPrepareGameUser;
import com.camelgames.doomsdayserver.grouppurchasing.GroupPurchasingDataManager;
import com.camelgames.doomsdayserver.grouppurchasing.GroupPurchasingService;
import com.camelgames.doomsdayserver.grouppurchasing.bean.centerdb.GroupPurchasingAct;
import com.camelgames.doomsdayserver.grouppurchasing.bean.gamedb.GroupPurchasingUserScore;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.log.RewardLog.RewardLogRequestType;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCGMAddPayment;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCVnPayment;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCVnUPayToGame;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetFreePackage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPay3PartyReceipt;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPay3PartyReceipt.Response;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAllianceBountyPayment;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewBattlePassCard;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewCatchFishFoodPayment;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewCatchFishPayment;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewCollectHeroPayment;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewConstructPayment;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewCustomCard;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewExpeditionWarPreparePayment;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewFifthAnniversaryGiveFlowerPayment;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewFourthAnniversaryBpPayment;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewFundCard;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewGroupPurchasingAlliancePayment;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewGroupPurchasingServerPayment;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewHeroLotteryPayment;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewInCityWarPayment;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLuckyDrawPayment;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMainCityBPPayment;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMonopolyPayment;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMonthCard;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewNewBattlePassCard;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewRoyalWarPayment;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSTWarHospitalPayment;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSignBattlePassPayment;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSurvivalWarPayment;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTitanActivePayment;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTkHuntTreasurePayment;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTkWarPayment;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTrialPayment;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewUnrivaledMonthlyPayment;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewUnrivaledTalentPayment;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewUraniumWishCardPayment;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewValleyWarPayment;
import com.camelgames.doomsdayserver.messagepack.messages.view.actcollectionfornewuser.ViewAcCumuLoginBuyItem;
import com.camelgames.doomsdayserver.messagepack.messages.view.blackfriday.ViewBigHitBuyItem;
import com.camelgames.doomsdayserver.messagepack.messages.view.blackfriday.ViewCumuLoginBuyItem;
import com.camelgames.doomsdayserver.royalwar.RoyalWarService;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.schedule.FinishFadeCardBuffEvent;
import com.camelgames.doomsdayserver.schedule.FinishMonthCardBuffEvent;
import com.camelgames.doomsdayserver.schedule.FinishUraniumCardBuffEvent;
import com.camelgames.doomsdayserver.schedule.PaymentSuccessEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.schedule.SyncUserJailBreakLogToPaymentEvent;
import com.camelgames.doomsdayserver.service.actcollectionfornewuser.AcClActivityService;
import com.camelgames.doomsdayserver.service.actcollectionfornewuser.AcCumuLoginActivityService;
import com.camelgames.doomsdayserver.service.actcollectionfornewuser.ActCollectionService;
import com.camelgames.doomsdayserver.service.activity.ActivityConfManager;
import com.camelgames.doomsdayserver.service.activity.ActivityService;
import com.camelgames.doomsdayserver.service.activity.common.AccumulatePaymentActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.AccumulatePaymentItemActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.AccumulateWebActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.AllianceBountyActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.AllianceRechargeActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.AllianceTreasureActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.BattlePassActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.CatchFishActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.CollectHeroActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.EmergencyTrainingActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.ExpeditionWarActivityConf;
import com.camelgames.doomsdayserver.service.activity.common.ExpeditionWarActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.FifthAnniversaryBpActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.FifthAnniversaryGiveFlowerActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.FourthAnniversaryBpActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.GroupPurchasingActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.HeroLotteryActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.InCityWarActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.LuckyDrawActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.MainCityBPActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.MonopolyManager;
import com.camelgames.doomsdayserver.service.activity.common.NewBattlePassActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.NewLotteryActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.OpenCustomActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.RoyalWarActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.SurvivalWarActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.UnrivaledMonthlyActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.UraniumWishCardActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.UserPromoteTaskActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.ValleyWarActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.WebPayBonusActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.WebPaymentInvitationActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.WebPaymentMonthlyActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.WebPaymentPackActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.actcollectionfornewuser.AcCumuLoginActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.blackfriday.BigHitActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.blackfriday.CumuLoginActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.threekingdom.ThreeKingdomActivityManager;
import com.camelgames.doomsdayserver.service.activity.cycle.CycleGroupRankActManager;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.service.blackfriday.BigHitActivityService;
import com.camelgames.doomsdayserver.service.blackfriday.ConnectLineActivityService;
import com.camelgames.doomsdayserver.service.blackfriday.CumuLoginActivityService;
import com.camelgames.doomsdayserver.service.dungeonexplorer.DungeonExplorerService;
import com.camelgames.doomsdayserver.service.huawei.HuaWeiPayService;
import com.camelgames.doomsdayserver.service.newminigame.UnrivaledMonthlyActivityService;
import com.camelgames.doomsdayserver.service.newminigame.UserNewMiniGameService;
import com.camelgames.doomsdayserver.survivalwar.SurvivalWarDataManager;
import com.camelgames.doomsdayserver.survivalwar.SurvivalWarService;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalAct;
import com.camelgames.doomsdayserver.threekingdom.ThreeKingdomDataManager;
import com.camelgames.doomsdayserver.threekingdom.ThreeKingdomService;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomAct;
import com.camelgames.doomsdayserver.threekingdom.bean.gamedb.TkHuntTreasureUser;
import com.camelgames.doomsdayserver.utils.Coder;
import com.camelgames.doomsdayserver.utils.HexUtil;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.utils.StringUtil;
import com.camelgames.doomsdayserver.valleywar.ValleyWarService;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.internalrpc.BaseRequestMessage;
import com.camelgames.messages.internalrpc.BaseResponseMessage;
import com.camelgames.messages.internalrpc.RPCPaymentAddPaymentResult;
import com.camelgames.messages.internalrpc.RPCPaymentReceipt;
import com.camelgames.messages.view.ViewPaymentResult;
import com.camelgames.messages.view.ViewReceiptResult;
import com.camelgames.messages.view.ViewServerInfo;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;
import com.camelgames.tools.checkout.Base64;
import com.camelgames.tools.checkout.Security;
import com.camelgames.tools.checkout.Security3v;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import org.apache.commons.lang.StringUtils;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.ResultSetExtractor;

import java.io.UnsupportedEncodingException;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.PublicKey;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

public class PaymentService {
    public static PaymentService instance;
    GameStorageManager storageManager;
    final String google_redeem_product_id = "com.camelgames.superking.pack5";
    private final int[] clearPackageAccumulatePowerLevel = new int[]{8, 12, 15, 18, 21, 25};

    private AlipayClient zhaozAlipayClient;
    private AlipayClient cnAlipayClient;
    private AlipayClient yuyiAlipayClient;
    private AlipayClient dyAlipayClient;

    public PaymentService() {
        instance = this;
        init();
    }

    public void init() {
        if (!com.camelgames.PaymentDelivery.external()) return;
        CnAlipayInfoConf zhaozAlipayConf = CnAlipayInfoConf.getPayInfo(ChannelUtil.camel_google_zhaoz);
        zhaozAlipayClient = new DefaultAlipayClient("https://openapi.alipay.com/gateway.do", zhaozAlipayConf.getAlipayAppid(), zhaozAlipayConf.getAlipayPrivateRsa(), "json",
                "utf-8", zhaozAlipayConf.getAlipayPublicRsa(), "RSA2");
        CnAlipayInfoConf cnAlipayInfoConf = CnAlipayInfoConf.getPayInfo(ChannelUtil.camel_google_cn);
        cnAlipayClient = new DefaultAlipayClient("https://openapi.alipay.com/gateway.do", cnAlipayInfoConf.getAlipayAppid(), cnAlipayInfoConf.getAlipayPrivateRsa(), "json",
                "utf-8", cnAlipayInfoConf.getAlipayPublicRsa(), "RSA2");
        CnAlipayInfoConf yuyiAlipayInfoConf = CnAlipayInfoConf.getPayInfo(ChannelUtil.camel_google_yuyitt);
        yuyiAlipayClient = new DefaultAlipayClient("https://openapi.alipay.com/gateway.do", yuyiAlipayInfoConf.getAlipayAppid(), yuyiAlipayInfoConf.getAlipayPrivateRsa(), "json",
                "utf-8", yuyiAlipayInfoConf.getAlipayPublicRsa(), "RSA2");
        CnAlipayInfoConf dyAlipayInfoConf = CnAlipayInfoConf.getPayInfo(ChannelUtil.camel_google_cn_tiktok);
        dyAlipayClient = new DefaultAlipayClient("https://openapi.alipay.com/gateway.do", dyAlipayInfoConf.getAlipayAppid(), dyAlipayInfoConf.getAlipayPrivateRsa(), "json",
                "utf-8", dyAlipayInfoConf.getAlipayPublicRsa(), "RSA2");
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public String getUserPaymentConfKey(long userId, int gid) {
        UserInfo userInfo = AccountService.instance.getUserInfo(userId);
        String confKey = PaymentConf.getConfKey(gid, PaymentConfManager.instance.getPaymentChannel(userInfo.getLoginChannel()));
        return confKey;
    }

    public PaymentOrder createOrder(long userId, int gid) {
        return createOrder(userId, gid, false, "", "", null);
    }

    /**
     *
     * 这个函数的目的是减少gameOrderId的长度
     *
     * AOZ支付数据库的 表gameOrderId长度为45，已经有7000w条记录，mysql 5.6兼容数据库，改varchar长度需要锁表
     *
     * 所以采取这种打补丁的策略
     *
     * 假设userId最长9位，gid 10位，orderId最长8位，再加上3个分隔符，留给channel的长度是45-9-10-8-3=15
     * 
     * 后续所有超过15的channel都要强制报错
     * 
     * 
     */
    private String getChannelShortName(String channel) {
        switch (channel) {
            case "camel_google_arabic":
                return "google_arabic";
            case "camel_google_arab":
                return "google_arab";
            case "camel_google_zhaoz":
                return "google_zhaoz";
            case "camel_google_taiqi":
                return "google_taiqi";
            case "camel_appgallery":
                return "appgallery";
            default:
            {
                if (channel.length() > 15) {
                    throw new RuntimeException("channel " + channel + " size > 15! order_id may exceed length limit");
                }
                return channel;
            }
        }
    }

    public static void checkOrderCurrency(String displayCurrency, String currencyType) {
        if ((displayCurrency != null && "COIN".equalsIgnoreCase(displayCurrency.trim()))
                || (currencyType != null && "COIN".equalsIgnoreCase(currencyType.trim()))) {
            com.camelgames.PaymentDelivery.requireExternal();
        }
    }

    public PaymentOrder createOrder(long userId, int gid, boolean wechatpay, String displayCurrency, String currencyType, String currencyAmount) {
        checkOrderCurrency(displayCurrency, currencyType);
        if (wechatpay || !com.camelgames.PaymentDelivery.local()) com.camelgames.PaymentDelivery.requireExternal();
        PaymentOrder order = new PaymentOrder();
        String confKey = getUserPaymentConfKey(userId, gid);
        PaymentConf conf = PaymentConfManager.instance.getPaymentConf(confKey);

        order.setUserId(userId);
        order.setGid(gid);
        order.setPaymentType(PaymentConfManager.instance.getPaymentType(confKey));
        if (order.getPaymentType() == PaymentType.fund) {
            com.camelgames.doomsdayserver.gameplay13885.OpeningEventLedger.transaction(userId);
            Assertion.isTrue(OpenFundActivityService.instance.canBuy(AccountService.instance.getUserInfo(userId), gid),
                    RPCErrorType.ErrorDataError, "Fund unavailable");
        }
        order.setCreateTime(System.currentTimeMillis());
        order.setStatus(0);
        order.setAmmount(conf.getPrice());
        order.setGameUUID(UUID.randomUUID().toString());
        if (!Strings.isNullOrEmpty(displayCurrency)) {
            order.setDisplayCurrency(displayCurrency);
        }
        if (!Strings.isNullOrEmpty(currencyType)) {
            order.setLocalCurrencyType(currencyType);
        }
        if (currencyAmount != null) {
            order.setLocalCurrencyAmount(Float.parseFloat(currencyAmount.replaceAll(",", ".")));
        }
        getDbTool().save(order);
        String orderId = String.format("%d_%d_%d_%s", userId, gid, order.getId(), getChannelShortName(conf.getPaymentChannel()));
        if (wechatpay) { // 微信支付比较特殊,最大支持32位orderId
            List<String> paychannels = ChannelUtil.getCNGoogleChannel();
            int channelIdx = paychannels.contains(conf.getPaymentChannel()) ? paychannels.indexOf(conf.getPaymentChannel()) : paychannels.size();
            orderId = String.format("%d_%d_%d_w%d", userId, gid, order.getId(), channelIdx);
        }
        order.setOrderId(orderId);
        order.setPaymentChannel(conf.getPaymentChannel());

        PaymentType type = PaymentConfManager.instance.getPaymentType(confKey);
        switch (type) {
            case mojo:
                order.setActName("钻石礼包");
                break;
            case newLotteryTicket:
                order.setActName("新转盘代币礼包");
                break;
            case pack:
                int groupId = order.getGid() / 10;
                int subIndex = order.getGid() % 10;
                PackagePaymentConfGroup confGroup = PaymentConfManager.instance.getPackagePaymentConfsByChannel(conf.getPaymentChannel()).get(groupId);
                if (confGroup != null) {
                    order.setActName(confGroup.getItemName(subIndex));
                }
                break;
            case monthcard:
                order.setActName("月卡");
                break;
            case uraniumcard:
                order.setActName("铀矿月卡");
                break;
            case fadeCard:
                order.setActName("月卡" + conf.getType());
                break;
            case fund:
                order.setActName("成长基金");
                break;
            case custom:
                order.setActName("定制礼包");
                break;
            case weekcard:
                if (conf.getType() == WeekCardConfType.food.id()) {
                    order.setActName("粮食周卡");
                } else if (conf.getType() == WeekCardConfType.wood.id()) {
                    order.setActName("木材周卡");
                } else if (conf.getType() == WeekCardConfType.stone.id()) {
                    order.setActName("石料周卡");
                } else if (conf.getType() == WeekCardConfType.iron.id()) {
                    order.setActName("铁矿周卡");
                } else if (conf.getType() == WeekCardConfType.speed.id()) {
                    order.setActName("加速周卡");
                } else if (conf.getType() == WeekCardConfType.autoKM.id()) {
                    order.setActName("自动打怪周卡");
                }
                break;
            case battlePass:
                order.setActName("battlepass");
                break;
            case handOfMidas1:
                order.setActName("地牢超值普通补给");
                break;
            case handOfMidas2:
                order.setActName("地牢超值高级补给");
                break;
            case allianceBounty:
                order.setActName("联盟赏金进阶奖励");
                break;
            case titanActive:
                order.setActName("泰坦激活");
                break;
            case aozCoin:
                order.setActName("代币礼包");
                break;
            case aozCoinEx:
                order.setActName("代币活动礼包");
                break;
            case blackFridayBigHit:
                order.setActName("黑五暴击");
                break;
            case blackFridayCumuLogin:
                order.setActName("黑五累登");
                break;
            case webPay:
                order.setActName("webPay");
                break;
            case groupPurchasingAlliance:
                order.setActName("团购联盟");
                break;
            case groupPurchasingServer:
                order.setActName("团购服务器");
                break;
            case tkHuntTreasure:
                order.setActName("海岛争霸探宝");
                break;
            case catchFish:
                order.setActName("捕鱼活动高级渔网");
                break;
            case catchFishFood:
                order.setActName("捕鱼活动饵料");
                break;
            case buildActivity:
                order.setActName("盖楼活动");
                break;
            case fourthAnniversaryBP:
                order.setActName("周年庆BP");
                break;
            case stWarHospital:
                order.setActName("时空医院");
                break;
            case monopoly:
                order.setActName("大富翁");
                break;
            case mainCityBP:
                order.setActName("城市等级BP");
                break;
            case collectHero:
                order.setActName("特别行动");
                break;
            case royalWar:
                order.setActName("吃鸡行动");
                break;
            case inCityWar:
                order.setActName("城内战");
                break;
            case luckyDraw:
                order.setActName("幸运转盘");
                break;
            case unrivaledTalent:
                order.setActName("割草天赋");
                break;
            case emergencyTraining:
                order.setActName("紧急特训");
                break;
            case uraniumWishCard:
                order.setActName("铀矿许愿卡");
                break;
            case heroLottery:
                order.setActName("副官转盘");
                break;
            case fifthAnniversaryGiveFlower:
                order.setActName("五周年送花");
                break;
            case fifthAnniversaryBp:
                order.setActName("五周年签到");
                break;
            case survivalWar:
                order.setActName("地格争夺战");
                break;
            case unrivaledMonthly:
                order.setActName("割草月度活动");
                break;
            case webPayPack:
                order.setActName("网页礼包");
                break;
            case expeditionPrepare:
                order.setActName("远征备战");
                break;
        }

        getDbTool().update(order);
        if (order.getPaymentType() == PaymentType.fund) {
            OpenFundActivityService.instance.bindOrder(AccountService.instance.getUserInfo(userId), order);
        }
        return order;
    }

    public PaymentOrder createVnUpayOrder(long userId, int gid, String upayOrderId) {
        com.camelgames.PaymentDelivery.requireExternal();
        Assertion.isFalse(PaymentConfManager.instance.getFundGids().contains(gid), RPCErrorType.ErrorDataError,
                "Fund unavailable on UPay");
        PaymentOrder order = new PaymentOrder();
        String confKey = getUserPaymentConfKey(userId, gid);
        PaymentConf conf = PaymentConfManager.instance.getPaymentConf(confKey);

        order.setUserId(userId);
        order.setGid(gid);
        order.setPaymentType(PaymentConfManager.instance.getPaymentType(confKey));
        Assertion.isTrue(order.getPaymentType() != PaymentType.fund, RPCErrorType.ErrorDataError,
                "Fund unavailable on UPay");
        order.setCreateTime(System.currentTimeMillis());
        order.setStatus(0);
        order.setAmmount(conf.getPrice());
        getDbTool().save(order);
        order.setOrderId(String.format("%d_%d_%d_%s", userId, gid, order.getId(), conf.getPaymentChannel()));
        order.setPaymentChannel(conf.getPaymentChannel());
        order.setSourceOrderId(upayOrderId);

        PaymentType type = PaymentConfManager.instance.getPaymentType(confKey);
        switch (type) {
            case mojo:
                order.setActName("钻石礼包");
                break;
            case pack:
                int groupId = order.getGid() / 10;
                int subIndex = order.getGid() % 10;
                PackagePaymentConfGroup confGroup = PaymentConfManager.instance.getPackagePaymentConfsByChannel(conf.getPaymentChannel()).get(groupId);
                if (confGroup != null) {
                    order.setActName(confGroup.getItemName(subIndex));
                }
                break;
            case monthcard:
                order.setActName("月卡");
                break;
            case uraniumcard:
                order.setActName("铀矿月卡");
                break;
            case fadeCard:
                order.setActName("月卡" + conf.getType());
                break;
            case fund:
                order.setActName("成长基金");
                break;
            case custom:
                order.setActName("定制礼包");
                break;
            case weekcard:
                if (conf.getType() == WeekCardConfType.food.id()) {
                    order.setActName("粮食周卡");
                } else if (conf.getType() == WeekCardConfType.wood.id()) {
                    order.setActName("木材周卡");
                } else if (conf.getType() == WeekCardConfType.stone.id()) {
                    order.setActName("石料周卡");
                } else if (conf.getType() == WeekCardConfType.iron.id()) {
                    order.setActName("铁矿周卡");
                } else if (conf.getType() == WeekCardConfType.speed.id()) {
                    order.setActName("加速周卡");
                } else if (conf.getType() == WeekCardConfType.autoKM.id()) {
                    order.setActName("自动打怪周卡");
                }
                break;
            case battlePass:
                order.setActName("battlepass");
                break;
            case handOfMidas1:
                order.setActName("地牢超值普通补给");
                break;
            case handOfMidas2:
                order.setActName("地牢超值高级补给");
                break;
            case allianceBounty:
                order.setActName("联盟赏金进阶奖励");
                break;
            case titanActive:
                order.setActName("泰坦激活");
                break;
            case blackFridayBigHit:
                order.setActName("黑五暴击");
                break;
            case blackFridayCumuLogin:
                order.setActName("黑五累登");
                break;
            case catchFish:
                order.setActName("捕鱼活动高级渔网");
                break;
            case catchFishFood:
                order.setActName("捕鱼活动饵料");
                break;
            case buildActivity:
                order.setActName("盖楼活动");
                break;
            case fourthAnniversaryBP:
                order.setActName("周年庆BP");
                break;
            case stWarHospital:
                order.setActName("时空医院");
                break;
            case monopoly:
                order.setActName("大富翁");
                break;
            case mainCityBP:
                order.setActName("城市等级BP");
                break;
            case collectHero:
                order.setActName("特别行动");
                break;
            case royalWar:
                order.setActName("吃鸡行动");
                break;
            case inCityWar:
                order.setActName("城内战");
                break;
            case luckyDraw:
                order.setActName("幸运转盘");
                break;
            case unrivaledTalent:
                order.setActName("割草天赋");
                break;
            case emergencyTraining:
                order.setActName("紧急特训");
                break;
            case uraniumWishCard:
                order.setActName("铀矿许愿卡");
                break;
            case heroLottery:
                order.setActName("副官转盘");
                break;
            case fifthAnniversaryGiveFlower:
                order.setActName("五周年送花");
                break;
            case fifthAnniversaryBp:
                order.setActName("五周年签到");
                break;
            case survivalWar:
                order.setActName("地格争夺战");
                break;
            case unrivaledMonthly:
                order.setActName("割草月度活动");
                break;
            case webPayPack:
                order.setActName("网页礼包");
                break;
            case expeditionPrepare:
                order.setActName("远征备战");
                break;
        }

        getDbTool().update(order);
        return order;
    }

    public PaymentOrder createVnUpayMojoChargeOrder(long userId, int gid, float amount, String upayOrderId) {
        com.camelgames.PaymentDelivery.requireExternal();
        PaymentOrder order = new PaymentOrder();
        order.setUserId(userId);
        order.setGid(gid);
        order.setPaymentType(PaymentType.vn_upay_mojo);
        order.setCreateTime(System.currentTimeMillis());
        order.setSourceOrderId(upayOrderId);
        order.setStatus(0);
        //越南的充值给的是越南币
        order.setAmmount(amount);
        order.setActName("越南卡充换黄金");
        getDbTool().save(order);
        order.setOrderId(String.format("%d_%d_%d_%s", userId, gid, order.getId(), "vn_upay_mojo_charge"));
        order.setPaymentChannel("vn_upay_mojo_charge");
        getDbTool().update(order);
        return order;
    }

    public ViewPaymentResult payVnCardChargeSuccess(PaymentOrder order, int vnAmount) {
        com.camelgames.PaymentDelivery.requireExternal();
        ViewPaymentResult paymentResult = payVnUpayMojoSuccess(order, vnAmount);
        if (!order.isRedeemOrder()) {
            AllianceTreasureActivityManager.instance.paySuccess(order, paymentResult);
            AccumulatePaymentActivityManager.instance.paySuccess(paymentResult);
            AccumulatePaymentItemActivityManager.instance.paySuccess(paymentResult);
            LoopMojoActivityService.instance.recordLoopMojo(paymentResult.userId, paymentResult.mojo, ActivityType.LoopPayment);
            AllianceRechargeActivityManager.instance.paySuccess(paymentResult.userId);
            UserRealmTaskService.instance.recordLog(paymentResult.userId, RealmTaskType.BuyMojo, paymentResult.mojo);
            AllianceBountyActivityManager.instance.recordBounty(paymentResult.userId, GameEnums.allianceBountyTaskType.purchasePack.id(), paymentResult.mojo);
            EmergencyTrainingActivityService.instance.recordTask(paymentResult.userId, GameEnums.EmergencyTrainingTaskType.purchasePack, paymentResult.mojo);
            ConnectLineActivityService.instance.recordTaskProgress(paymentResult.userId, TaskTypeEnum.PURCHASE_PACK.id(), paymentResult.mojo);
            BuildActivityService.instance.recordTask(paymentResult.userId, TaskTypeEnum.PURCHASE_PACK, paymentResult.mojo);
            UserRealmTaskService.instance.recordLog(paymentResult.userId, RealmTaskType.PurchasePack, paymentResult.mojo);
            MonopolyService.instance.recordTask(paymentResult.userId, TaskTypeEnum.PURCHASE_PACK, paymentResult.mojo);
            UraniumWishCardActivityService.instance.recordTask(paymentResult.userId, TaskTypeEnum.PURCHASE_PACK, paymentResult.mojo);
            ExpeditionWarPrepareService.instance.recordPrepareTask(paymentResult.userId, TaskTypeEnum.PURCHASE_PACK, paymentResult.mojo);
            UserInfo user = AccountService.instance.getUserInfo(paymentResult.userId);
            if (user != null) {
                BattlePassService.instance.asynRecord(user, BattlePassTaskType.Pay, paymentResult.mojo);
            }
        }
        ScheduleEventManager.instance.submit(new PaymentSuccessEvent(paymentResult.userId, PaymentType.vn_upay_mojo));
        return paymentResult;
    }

    public boolean isPaid(long userId, int gid) {
        boolean paid = getPaidCount(userId, gid) > 0;
        return paid;
    }

    public int getPaidCount(long userId, int gid) {
        return getDbTool().getJdbcTemplate().queryForInt("select count(1) from payment_record where gid =? and user_id =?", new Object[]{gid, userId});
    }

    public int getDailyPaidCount(long userId, int gid, int time) {
        return getDbTool().getJdbcTemplate().queryForInt("select count(1) from payment_record where gid =? and user_id =? and from_unixtime(create_time/1000,'%y%m%d')=from_unixtime(?,'%y%m%d')",
                new Object[] { gid, userId, time });
    }

    public int getWeeklyPaidCount(long userId, int gid, long time) {
        long weekStart = Time.mondayOfWeek(time);
        long weekEnd = weekStart + 7 * Time.Day;
        return getDbTool().getJdbcTemplate().queryForInt("select count(1) from payment_record where gid=? and user_id=? and create_time>=? and create_time<?",
                new Object[] { gid, userId, weekStart, weekEnd});
    }

    public int getActivityPaidCount(long userId, long activityId, int gid) {
        return getDbTool().findBy(PaymentRecord.class, new String[] { "user_id", "package_activity",  "gid" }, new Object[] { userId, activityId, gid }).size();
    }
    
    public boolean isPaid(long userId) {
        boolean paid = getDbTool().getJdbcTemplate().queryForInt("select count(1) from payment_record where user_id =?", new Object[] { userId }) > 0;
        return paid;
    }

    public boolean isPackagePaid(long userId, PackagePaymentConf packageConf) {
        boolean paid = getPackagePaidCount(userId, packageConf) > 0;
        return paid;
    }

    public int getPaidCount(long userId, int gid, long startTime) {
        return getDbTool().getJdbcTemplate().queryForInt("select count(1) from payment_record where gid =? and user_id =? and create_time >= ?",
                new Object[] { gid, userId, startTime });
    }
    
    public int getPackagePaidCount(long userId, PackagePaymentConf packageConf) {
        PackagePaymentConfGroup group = PaymentConfManager.instance.getPackagePaymentConfGroup(packageConf.getPaymentChannel(), packageConf.getGid() / 10);
        return getPaidCount(userId, packageConf.getGid(), group.getLiveStartTime() * Time.Second);
    }

    public MonthCardInfo createMonthCardInfo(long userId) {
        MonthCardInfo monthCard = new MonthCardInfo();
        monthCard.setUserId(userId);
        monthCard.setStartTime(0);
        monthCard.setEndTime(0);
        monthCard.setLastRewardTime(Time.nowLong());
        storageManager.create(monthCard);
        UserInfo user = AccountService.instance.getUserInfo(userId);
        CommonResponse.getUpdate(userId).add(createMonthCardView(user));
        return monthCard;
    }

    public ViewMonthCard createMonthCardView(UserInfo user) {
        MonthCardConf conf = PaymentConfManager.instance.getMonthCardConfByChannel(user.getLoginChannel());
        if (conf != null) {
            MonthCardInfo monthCardInfo = this.getMonthCardInfo(user.getId());
            ViewMonthCard monthCardView = new ViewMonthCard();
            monthCardView.setUniqueId(user.getId() * 1000 + conf.getType());
            monthCardView.setType(PaymentType.monthcard.id());
            if (monthCardInfo == null) {
                monthCardView.leftDays = 0;
                monthCardView.expireTime = 0;
            } else {
                monthCardView.leftDays = monthCardInfo.getLeftDays();
                monthCardView.expireTime = monthCardInfo.getExpireTimeInt();
                if (monthCardInfo.getLeftDays() > 0) {
                    if (monthCardInfo.hasGiveRewardToday()) {
                        Calendar calendar = Calendar.getInstance();
                        calendar.setTimeInMillis(Time.nowLong());
                        calendar.add(Calendar.HOUR, 24);
                        calendar.set(Calendar.HOUR, 0);
                        calendar.set(Calendar.MINUTE, 0);
                        calendar.set(Calendar.SECOND, 0);
                        calendar.set(Calendar.MILLISECOND, 0);
                        monthCardView.rewardTimeLeft = (int) (calendar.getTimeInMillis() - Time.nowLong()) / 1000;
                    } else {
                        monthCardView.rewardTimeLeft = 0;
                    }
                }
            }
            monthCardView.setConf(PaymentConfManager.instance.getMonthCardConfByChannel(user.getLoginChannel()));
            if (user.isRMBClient()) {
                monthCardView.setPrice(conf.getRmbPrice());
            } else {
                monthCardView.setPrice(conf.getPrice());
            }
            monthCardView.setAOZCoinPrice(AOZCoinPayService.getAOZCoinFromUsd(conf.getPrice()));
            return monthCardView;
        } else {
            return null;
        }
    }
    
    public ViewMonthCard createUraniumCardView(UserInfo user) {
        UraniumCardConf conf = PaymentConfManager.instance.getUraniumCardConfByChannel(user.getLoginChannel());
        if (conf != null) {
            UraniumCardInfo info = UraniumCardService.instance.getUraniumCardInfo(user.getId());
            ViewMonthCard view = new ViewMonthCard();
            view.setUniqueId(user.getId() * 1000 + conf.getType());
            view.setType(PaymentType.uraniumcard.id());
            if (info == null) {
                view.leftDays = 0;
                view.expireTime = 0;
            } else {
                view.leftDays = info.getLeftDays();
                view.expireTime = info.getExpireTimeInt();
                if (info.getLeftDays() > 0) {
                    if (info.hasGiveRewardToday()) {
                        Calendar calendar = Calendar.getInstance();
                        calendar.setTimeInMillis(Time.nowLong());
                        calendar.add(Calendar.HOUR, 24);
                        calendar.set(Calendar.HOUR, 0);
                        calendar.set(Calendar.MINUTE, 0);
                        calendar.set(Calendar.SECOND, 0);
                        calendar.set(Calendar.MILLISECOND, 0);
                        view.rewardTimeLeft = (int) (calendar.getTimeInMillis() - Time.nowLong()) / 1000;
                    } else {
                        view.rewardTimeLeft = 0;
                    }
                }
            }
            view.setConf(conf);
            if (user.isRMBClient()) {
                view.setPrice(conf.getRmbPrice());
            } else {
                view.setPrice(conf.getPrice());
            }
            view.setAOZCoinPrice(AOZCoinPayService.getAOZCoinFromUsd(conf.getPrice()));
            return view;
        } else {
            return null;
        }
    }

    public ViewFundCard createFundCardView(UserInfo user) {
        PaymentConf conf = PaymentConfManager.instance.getFundConfByChannel(user.getLoginChannel());
        if (conf != null && OpenFundActivityService.instance.canBuy(user, conf.getGid())) {
            ViewFundCard view = new ViewFundCard();
            view.setConf(conf);
            if (user.isRMBClient()) {
                view.setPrice(conf.getRmbPrice());
            } else {
                view.setPrice(conf.getPrice());
            }
            view.setAOZCoinPrice(AOZCoinPayService.getAOZCoinFromUsd(conf.getPrice()));
            return view;
        } else {
            return null;
        }
    }

    public List<ViewCustomCard> createCustomCardView(UserInfo user) {
        List<ViewCustomCard> list = Lists.newArrayList();
        Map<Integer, CustomPaymentConf> map = PaymentConfManager.instance.getCustomConfByChannel(user.getLoginChannel());
        if (map != null) {
            for (CustomPaymentConf conf : map.values()) {
                if (OpenCustomActivityService.instance.hasExistCustomPack(user.getId(), conf.getGid()))
                    continue;
                ViewCustomCard view = new ViewCustomCard();
                view.setConf(conf);
                if (user.isRMBClient()) {
                    view.setPrice(conf.getRmbPrice());
                } else {
                    view.setPrice(conf.getPrice());
                }
                view.setAOZCoinPrice(AOZCoinPayService.getAOZCoinFromUsd(conf.getPrice()));
                list.add(view);
            }
        }
        return list;
    }

    public UserDungeonPayDetail getDungeonPayDetailByGid(long userId, int gid) {
        List<UserDungeonPayDetail> details = storageManager.query(UserDungeonPayDetail.class, userId);
        for (UserDungeonPayDetail detail : details) {
            if (detail.getGid() == gid) {
                return detail;
            }
        }

        return null;

    }

    public MonthCardInfo getMonthCardInfo(long userId) {
        return storageManager.getCross(MonthCardInfo.class, userId);
    }

    public void updateMonthCardInfo(MonthCardInfo monthCard) {
        storageManager.update(monthCard);
        UserInfo user = AccountService.instance.getUserInfo(monthCard.getUserId());
        CommonResponse.addUpdateView(monthCard.getUserId(), createMonthCardView(user));
    }

    public boolean isPaymentExist(String source, String sourceOrderId) {
        return getDbTool().findBy(PaymentRecord.class, new String[] { "source", "source_order_id" }, new Object[] { source, sourceOrderId }).size() > 0;
    }

    public PaymentOrder findPaymentOrder(String orderId) {
        List<PaymentOrder> orders = getDbTool().findBy(PaymentOrder.class, new String[] { "order_id" }, new Object[] { orderId });
        if (orders.size() == 1 && orderId != null && orderId.equals(orders.get(0).getOrderId())) {
            return orders.get(0);
        } else {
            return null;
        }
    }

    public void updatePaymentOrder(PaymentOrder order) {
        getDbTool().update(order);
    }

    public JdbcDBTool getDbTool() {
        return GameStorageManager.getInstance().getDbTool();
    }

    public boolean hasPaidMojo(long userId, int gid) {
        return getDbTool().findBy(PaymentRecord.class, new String[] { "user_id", "gid" }, new Object[] { userId, gid }).size() > 0;
    }
    
    public boolean hasPaidNewLotteryPackage(long userId, long activityId, int gid) {
        return getDbTool().findBy(PaymentRecord.class, new String[] { "user_id", "package_activity",  "gid" }, new Object[] { userId, activityId, gid }).size() > 0; 
    }
    
    public void createPaymentRecord(PaymentRecord record) {
        getDbTool().save(record);
        UserInfoExt ext = AccountExtService.instance.findUserInfoExt(record.getUserId());
        if (ext != null) {
            ext.setPaymentSum(ext.getPaymentSum() + record.getCurrencyAmmount());
            AccountExtService.instance.update(ext);
        }
    }

    public PaymentRecord getPaymentRecordByGameOrderId(String gameOrderId) {
        List<PaymentRecord> list = getDbTool().findBy(PaymentRecord.class, "game_order_id", gameOrderId);
        if (list.size() > 0) {
            return list.get(list.size() - 1);
        }
        return null;
    }

    public void updatePaymentRecord(PaymentRecord record) {
        getDbTool().update(record);
    }

    public boolean hasPaidPackage(long userId, long activityId, int orderId) {
        return getDbTool().findBy(PaymentRecord.class, new String[] { "user_id", "package_activity", "pacakge_order" }, new Object[] { userId, activityId, orderId }).size() > 0;
    }

    public ViewPaymentResult paySuccess(PaymentOrder order, Map<GlobalType, Integer> oldAOZCoinMap, String invitationCode) {
        return paySuccess(order, oldAOZCoinMap, invitationCode, null);
    }

    private ViewPaymentResult paySuccess(PaymentOrder order, Map<GlobalType, Integer> oldAOZCoinMap, String invitationCode, String fundRecordChannel) {
        com.camelgames.PaymentDelivery.requireSource(order==null?null:order.getSource());
        Assertion.notNull(oldAOZCoinMap, RPCErrorType.ErrorDataError, "user {} aoz coin error", order.getUserId());
        order.setOldAOZCoinMap(oldAOZCoinMap); // 特别重要,用于设置拿到礼包前的aozCoin值
        PaymentType type = PaymentConfManager.instance.getPaymentType(order.getConfKey());
        Assertion.isTrue((type == PaymentType.fund) == (order.getPaymentType() == PaymentType.fund),
                RPCErrorType.ErrorDataError, "Fund product changed");
        ViewPaymentResult paymentResult = null;
        switch (type) {
            case mojo:
                paymentResult = payMojoSuccess(order);
                break;
            case newLotteryTicket:
                paymentResult = payNewLotteryTicketSuccess(order);
                break;
            case pack:
                paymentResult = payPackageSuccess(order);
                break;
            case monthcard:
                paymentResult = payMonthCardSuccess(order);
                break;
            case uraniumcard:
                paymentResult = payUraniumCardSuccess(order);
                break;
            case fadeCard:
                paymentResult = payFadeCardSuccess(order);
                break;
            case fund:
                paymentResult = payFundSuccess(order, fundRecordChannel);
                break;
            case custom:
                paymentResult = payCustomSuccess(order);
                break;
            case weekcard:
                paymentResult = payWeekCardSuccess(order);
                break;
            case battlePass:
                paymentResult = payBattlePassSuccess(order);
                break;
            case newBattlePass:
                paymentResult = payNewBattlePassSuccess(order);
                break;
            case handOfMidas1:
            case handOfMidas2:
                paymentResult = payHandOfMidasOne(order);
                break;
            case allianceBounty:
                paymentResult = payAllianceBountyAdvancedPassSuccess(order);
                break;
            case titanActive:
                paymentResult = payTitanActiveSuccess(order);
                break;
            case aozCoin:
                paymentResult = payAOZCoinSuccess(order);
                break;
            case aozCoinEx:
                paymentResult = payAOZCoinExSuccess(order);
                break;
            case blackFridayBigHit:
                paymentResult = payBigHitSuccess(order);
                break;
            case blackFridayCumuLogin:
                paymentResult = payCumuLoginSuccess(order);
                break;
            case cumuLoginForNu:
                paymentResult = payCumuLoginNuSuccess(order);
                break;
            case valleyWar:
                paymentResult = payValleyWarSuccess(order);
                break;
            case threeKingdomWar:
                paymentResult = payTkWarSuccess(order);
                break;
            case tkHuntTreasure:
                paymentResult = payTkHuntTreasureSuccess(order);
                break;
            case webPay:
                paymentResult = payWebPay(order, invitationCode);
                break;
            case groupPurchasingAlliance:
                paymentResult = payGroupPurchasingAllianceSuccess(order);
                break;
            case groupPurchasingServer:
                paymentResult = payGroupPurchasingServerSuccess(order);
                break;
            case catchFish:
                paymentResult = payCatchFishSuccess(order);
                break;
            case catchFishFood:
                paymentResult = payCatchFishFoodSuccess(order);
                break;
            case buildActivity:
                paymentResult = payConstructSuccess(order);
                break;
            case stWarHospital:
                paymentResult = paySTWarHospitalSuccess(order);
                break;
            case fourthAnniversaryBP:
                paymentResult = payForthAnniversaryBpSuccess(order);
                break;
            case monopoly:
                paymentResult = payMonopolySuccess(order);
                break;
            case mainCityBP:
                paymentResult = payMainCityBPSuccess(order);
                break;
            case collectHero:
                paymentResult = payCollectHeroSuccess(order);
                break;
            case royalWar:
                paymentResult = payRoyalWarSuccess(order);
                break;
            case inCityWar:
                paymentResult = payInCityWarSuccess(order);
                break;
            case luckyDraw:
                paymentResult = payLuckyDrawSuccess(order);
                break;
            case unrivaledTalent:
                paymentResult = payUnrivaledTalentSuccess(order);
                break;
            case emergencyTraining:
                paymentResult = payEmergencyTrainingSuccess(order);
                break;
            case uraniumWishCard:
                paymentResult = payUraniumWishCardSuccess(order);
                break;
            case fifthAnniversaryGiveFlower:
                paymentResult = payFifthAnniversaryGiveFlowerSuccess(order);
                break;
            case heroLottery:
                paymentResult = payHeroLotterySuccess(order);
                break;
            case fifthAnniversaryBp:
                paymentResult = payFifthAnniversaryBpSuccess(order);
                break;
            case survivalWar:
                paymentResult = paySurvivalWarSuccess(order);
                break;
            case unrivaledMonthly:
                paymentResult = payUnrivaledMonthlySuccess(order);
                break;
            case webPayPack:
                paymentResult = payWebPackSuccess(order);
                break;
            case expeditionPrepare:
                paymentResult = payExpeditionWarPrepareSuccess(order);
                break;
            default:
                throw RPCExceptions.unknow();
        }
        //刷新首充活动状态
        publishPayment(order,type,paymentResult);
        return paymentResult;
    }

    protected void publishPayment(PaymentOrder order,PaymentType type,ViewPaymentResult paymentResult) {
        refreshFirstPay(order);

        if (!order.isRedeemOrder() && type != PaymentType.newLotteryTicket && type != PaymentType.webPayPack) {
            AllianceTreasureActivityManager.instance.paySuccess(order, paymentResult);
            AccumulatePaymentActivityManager.instance.paySuccess(paymentResult);
            AccumulatePaymentItemActivityManager.instance.paySuccess(paymentResult);
            LoopMojoActivityService.instance.recordLoopMojo(paymentResult.userId, paymentResult.mojo, ActivityType.LoopPayment);
            AllianceRechargeActivityManager.instance.paySuccess(paymentResult.userId);
            UserRealmTaskService.instance.recordLog(paymentResult.userId, RealmTaskType.BuyMojo, paymentResult.mojo);
            AllianceBountyActivityManager.instance.recordBounty(paymentResult.userId, GameEnums.allianceBountyTaskType.purchasePack.id(), paymentResult.mojo);
            EmergencyTrainingActivityService.instance.recordTask(paymentResult.userId, GameEnums.EmergencyTrainingTaskType.purchasePack, paymentResult.mojo);
            ConnectLineActivityService.instance.recordTaskProgress(paymentResult.userId, TaskTypeEnum.PURCHASE_PACK.id(), paymentResult.mojo, order);
            ExpeditionWarPrepareService.instance.recordPrepareTask(paymentResult.userId, TaskTypeEnum.PURCHASE_PACK, paymentResult.mojo);

            //新手活动合集
            AcClActivityService.instance.recordTaskProgress(paymentResult.userId, TaskTypeEnum.PURCHASE_PACK.id(), paymentResult.mojo);
            BuildActivityService.instance.recordTask(paymentResult.userId, TaskTypeEnum.PURCHASE_PACK, paymentResult.mojo);
            MonopolyService.instance.recordTask(paymentResult.userId, TaskTypeEnum.PURCHASE_PACK, paymentResult.mojo);
            UraniumWishCardActivityService.instance.recordTask(paymentResult.userId, TaskTypeEnum.PURCHASE_PACK, paymentResult.mojo);

            UserRealmTaskService.instance.recordLog(paymentResult.userId, RealmTaskType.PurchasePack, paymentResult.mojo);
            UserInfo user = AccountService.instance.getUserInfo(paymentResult.userId);
            if(user != null){
                BattlePassService.instance.asynRecord(user, BattlePassTaskType.Pay, paymentResult.mojo);
                int creditGold = paymentResult.mojo > 0 ? paymentResult.mojo : Math.max(60, Math.round(order.getAmmount() * 100f));
                com.camelgames.doomsdayserver.gameplay13885.SandboxPayment13885Service.instance
                        .creditRechargeActivitiesOnPay(user, creditGold);
            }
            GroupPurchasingActivityManager.instance.paySucess(paymentResult);
        }
        ScheduleEventManager.instance.submit(new PaymentSuccessEvent(paymentResult.userId, type));
    }

    private ViewPaymentResult paySurvivalWarSuccess(PaymentOrder order) {
        UserInfo user = AccountService.instance.getUserInfo(order.getUserId());
        SurvivalAct survivalAct = SurvivalWarDataManager.instance.getCurAct();
        Assertion.notNull(survivalAct, RPCErrorType.ErrorActivityEnded, "user %d SurvivalWar activity closed", user.getId());
        SurvivalWarActivityConf activityConf = SurvivalWarActivityManager.instance.getActById(survivalAct.getActId());
        Assertion.notNull(activityConf, RPCErrorType.ErrorActivityEnded, "user %d SurvivalWar activity closed", user.getId());
        SurvivalWarPayConf conf = PaymentConfManager.instance.getSurvivalWarPaymentConf(order.getConfKey());
        Assertion.notNull(conf, RPCErrorType.ErrorDataError, "user %d SurvivalWarPayConf is null, error key=%s", user.getId(), order.getConfKey());
        Reward coin = new Reward(GlobalType.survivalCoupons.id(), conf.getCoin());
        List<Reward> extRewards = conf.getRewards();
        List<Reward> rewards = Lists.newArrayList(coin);
        if (!extRewards.isEmpty()) {
            rewards = RewardUtil.combine(rewards, extRewards);
            SurvivalWarService.instance.log(GameEnums.SurvivalWarLog.buyItem, user.getId(), extRewards, GameEnums.SurvivalWarBuyLog.forFree, 0);
        }
        RewardService.getInstance().giveRewards(user, rewards);
        SurvivalWarService.instance.paySuccess(user.getId(), coin.getCount(), survivalAct);
        SurvivalWarService.instance.log(GameEnums.SurvivalWarLog.buyItem, user.getId(), coin, GameEnums.SurvivalWarBuyLog.costAozCoin, (int) (conf.getPrice() * 100));
        PaymentRecord record = buildCommonPaymentRecord(order);
        record.setActName("地格争夺战");
        record.setPackageActivityId(activityConf.getId());
        record.setIp(AccountExtService.instance.getUserIp(user.getId()));
        record.setDeviceId(user.getDeviceId());
        createPaymentRecord(record);
        ContinuePayService.instance.recordPay(record);
        Mails.sendPaymentRecordMail(PaymentType.survivalWar, record, "");
        ViewPaymentResult paymentResult = buildPaymentResult(user, record);
        paymentResult.rewards = RewardUtil.toList(rewards);
        return paymentResult;
    }

    private ViewPaymentResult payUnrivaledMonthlySuccess(PaymentOrder order) {
        UserInfo user = AccountService.instance.getUserInfo(order.getUserId());
        UnrivaledMonthlyActivityConf conf = UnrivaledMonthlyActivityManager.instance.getCurAct();
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "unrivaled monthly activity closed");
        UnrivaledMonthlyPayConf payConf = PaymentConfManager.instance.getUnrivaledMonthlyPayConfMap().get(order.getConfKey());
        List<Reward> rewards = Lists.newArrayList();
        rewards.addAll(payConf.getRewards());
        rewards.add(new Reward(GlobalType.itemUnrialedMonthlyCoin.id(), 0, payConf.getCoin()));
        RewardService.getInstance().giveRewards(user, rewards);
        UnrivaledMonthlyActivityService.instance.addBuyNum(user.getId(), conf.getId(), payConf.getCoin(), payConf.getGid());
        PaymentRecord record = buildCommonPaymentRecord(order);
        // 为了不影响payment_record表的审计，mojo和free_mojo字段都置为0
        record.setMojo(0);
        record.setFreeMojo(0);
        record.setActName("割草月度活动");
        record.setIp(AccountExtService.instance.getUserIp(user.getId()));
        record.setDeviceId(user.getDeviceId());
        record.setPackageActivityId(conf.getId());
        createPaymentRecord(record);
        ViewPaymentResult paymentResult = buildPaymentResult(user, record);
        paymentResult.rewards.addAll(RewardUtil.toList(rewards));
        UnrivaledMonthlyActivityService.instance.createUnrivaledMonthlyLog(conf.getId(), user.getId(), GameEnums.UnrivaledMonthlyLogType.BuyActivityCoin, payConf.getCoin(), 0,0, 0);
        Mails.sendPaymentRecordMail(PaymentType.unrivaledMonthly, record, "");
        CommonResponse.getUpdate(user.getId()).viewUnrivaledMonthlyPayment = PaymentService.instance.createUnrivaledMonthlyPaymentView(user);
        return paymentResult;
    }

    private void refreshFirstPay(PaymentOrder order) {
        UserInfo userInfo = AccountService.instance.getUserInfo(order.getUserId());
        if(userInfo!=null) {
            UserFirstPayService.instance.refreshFirstPay(userInfo);
        }
    }

    private ViewPaymentResult payBattlePassSuccess(PaymentOrder order) {
        UserInfo user = AccountService.instance.getUserInfo(order.getUserId());
        String actName = "battlepass";
        BattlePassActivityConf activityConf = BattlePassActivityManager.instance.getCurrentActivity();
        if (activityConf == null) {
            actName += "-找不到活动";
        } else {
            UserBattlePassActivity userBattlePass = BattlePassService.instance.findUserBattlePass(user.getId(), activityConf.getId());
            if (userBattlePass.isBuyBattlePass()) {
                actName += "-重复购买" + "-" + activityConf.getId();
            } else {
                userBattlePass.setBuyBattlePass(true);
                BattlePassService.instance.update(userBattlePass);
                //BattlePassService.instance.addBuildQueue(user.getId(), activityConf);
            }
        }

        PaymentRecord record = buildCommonPaymentRecord(order);
        record.setActName(actName);
        record.setIp(AccountExtService.instance.getUserIp(user.getId()));
        record.setDeviceId(user.getDeviceId());
        if (activityConf != null) {
            record.setPackageActivityId(activityConf.getId());
        }
        createPaymentRecord(record);

        ViewPaymentResult paymentResult = buildPaymentResult(user, record);
        return paymentResult;
    }

    private ViewPaymentResult payNewBattlePassSuccess(PaymentOrder order) {
        UserInfo user = AccountService.instance.getUserInfo(order.getUserId());
        String actName = "newBattlepass";
        NewBattlePassActivityConf activityConf = NewBattlePassActivityManager.instance.getCurrentActivity(user.getCreateTime());
        if (activityConf == null) {
            actName += "-找不到活动";
        } else {
            UserNewBattlePassActivity userBattlePass = NewBattlePassService.instance.findUserNewBattlePass(user.getId(), activityConf.getId());
            if (userBattlePass.isBuyBattlePass()) {
                actName += "-重复购买" + "-" + activityConf.getId();
            } else {
                userBattlePass.setBuyBattlePass(true);
                NewBattlePassService.instance.update(userBattlePass);
                //NewBattlePassService.instance.addBuildQueue(user.getId(), activityConf);
            }
        }

        PaymentRecord record = buildCommonPaymentRecord(order);
        record.setActName(actName);
        record.setIp(AccountExtService.instance.getUserIp(user.getId()));
        record.setDeviceId(user.getDeviceId());
        if (activityConf != null) {
            record.setPackageActivityId(activityConf.getId());
        }
        createPaymentRecord(record);

        ViewPaymentResult paymentResult = buildPaymentResult(user, record);
        return paymentResult;
    }
    
    private ViewPaymentResult payAllianceBountyAdvancedPassSuccess(PaymentOrder order) {
        UserInfo user = AccountService.instance.getUserInfo(order.getUserId());
        String actName = "allianceBounty";
        AllianceBountyActivityConf activityConf = AllianceBountyActivityManager.instance.getCurrentConf();
        if (activityConf == null) {
            actName += "-找不到活动";
        } else {
            UserAllianceBountyActivity userEntry = AllianceBountyActivityService.instance.findUserAllianceBountyActivity(user.getId(), activityConf.getBase().getId());
            if (userEntry.getBuyAdvancedReward()) {
                actName += "-重复购买" + "-" + activityConf.getBase().getId();
            } else {
                userEntry.setBuyAdvancedReward(true);
                AllianceBountyActivityManager.instance.updateRewardStatus(userEntry, activityConf);
                AllianceBountyActivityService.instance.update(userEntry);
            }
        }

        PaymentRecord record = buildCommonPaymentRecord(order);
        record.setActName(actName);
        record.setIp(AccountExtService.instance.getUserIp(user.getId()));
        record.setDeviceId(user.getDeviceId());
        if (activityConf != null) {
            record.setPackageActivityId(activityConf.getBase().getId());
        }
        createPaymentRecord(record);

        ViewPaymentResult paymentResult = buildPaymentResult(user, record);
        return paymentResult;
    }
    
    private ViewPaymentResult payUraniumCardSuccess(PaymentOrder order) {
        UserInfo user = AccountService.instance.getUserInfo(order.getUserId());
        UraniumCardInfo info = UraniumCardService.instance.getUraniumCardInfo(user.getId());
        if (info == null) {
            info = UraniumCardService.instance.createUraniumCardInfo(user.getId());
        }
        if (info.getLeftDays() > 0) {
            LoggerService.error("paid a valid monthcard, order id {}", order.getId());
            info.setEndTime(info.getEndTime() + 30 * 24 * 3600 * Time.Second);
        } else {
            info.setStartTime(Time.nowLong());
            info.setEndTime(info.getStartTime() + 30 * 24 * 3600 * Time.Second);
        }
        info.setLastRewardTime(Time.nowLong());
        UraniumCardService.instance.update(info);
        ScheduleEventManager.instance.submit(new FinishUraniumCardBuffEvent(info.getUserId(), info.getEndTime()));
        CityService.instance.refreshUserEffects(user);
        UraniumCardConf conf = PaymentConfManager.instance.getUraniumCardConfByChannel(user.getLoginChannel());
        RewardService.getInstance().giveRewards(user, conf.getRewards());
        PaymentRecord record = buildCommonPaymentRecord(order);
        ViewPaymentResult paymentResult = buildPaymentResult(user, record);
        record.setActName("铀矿月卡");
        record.setIp(AccountExtService.instance.getUserIp(user.getId()));
        record.setDeviceId(user.getDeviceId());
        createPaymentRecord(record);
        paymentResult.rewards = RewardUtil.toList(conf.getRewards());
        Mails.sendPaymentRecordMail(PaymentType.uraniumcard, record, "");
        UserVipService.instance.changeWeekCardVipXp(user.getId(), GlobalConf.instance.getWeekCardVipMonthScore(), info.getEndTime());

        return paymentResult;
    }
    
    private ViewPaymentResult payMonthCardSuccess(PaymentOrder order) {
        UserInfo user = AccountService.instance.getUserInfo(order.getUserId());
        MonthCardInfo monthCardInfo = this.getMonthCardInfo(order.getUserId());
        if (monthCardInfo == null) {
            monthCardInfo = this.createMonthCardInfo(order.getUserId());
        }
        if (monthCardInfo.getLeftDays() > 0) {
            LoggerService.error("paid a valid monthcard, order id {}", order.getId());
            monthCardInfo.setEndTime(monthCardInfo.getEndTime() + 30 * 24 * 3600 * Time.Second);
        } else {
            monthCardInfo.setStartTime(Time.nowLong());
            monthCardInfo.setEndTime(monthCardInfo.getStartTime() + 30 * 24 * 3600 * Time.Second);
        }
        monthCardInfo.setLastRewardTime(Time.nowLong());
        this.updateMonthCardInfo(monthCardInfo);
        ScheduleEventManager.instance.submit(new FinishMonthCardBuffEvent(monthCardInfo.getUserId(), monthCardInfo.getEndTime()));

        CityService.instance.refreshUserEffects(user);


        MonthCardConf conf = PaymentConfManager.instance.getMonthCardConfByChannel(user.getLoginChannel());
        RewardService.getInstance().giveRewards(user, conf.getRewards());
        PaymentRecord record = buildCommonPaymentRecord(order);
        ViewPaymentResult paymentResult = buildPaymentResult(user, record);
        record.setActName("月卡");
        record.setIp(AccountExtService.instance.getUserIp(user.getId()));
        record.setDeviceId(user.getDeviceId());
        createPaymentRecord(record);
        paymentResult.rewards = RewardUtil.toList(conf.getRewards());
        Mails.sendPaymentRecordMail(PaymentType.monthcard, record, "");
        UserVipService.instance.changeWeekCardVipXp(user.getId(), GlobalConf.instance.getWeekCardVipMonthScore(), monthCardInfo.getEndTime());

        return paymentResult;
    }
    
    private ViewPaymentResult payTitanActiveSuccess(PaymentOrder order) {
        UserInfo user = AccountService.instance.getUserInfo(order.getUserId());
        TitanActivePaymentConf conf = PaymentConfManager.instance.getTitanActivePaymentConf(order.getConfKey());
        TitanService.instance.paySuccess(user, conf.getWType());
        PaymentRecord record = buildCommonPaymentRecord(order);
        ViewPaymentResult paymentResult = buildPaymentResult(user, record);
        record.setActName("泰坦激活");
        record.setIp(AccountExtService.instance.getUserIp(user.getId()));
        record.setDeviceId(user.getDeviceId());
        createPaymentRecord(record);
        RewardService.getInstance().giveRewards(user, conf.getRewards());
        paymentResult.rewards = RewardUtil.toList(conf.getRewards());
        Mails.sendPaymentRecordMail(PaymentType.titanActive, record, "");
        return paymentResult;
    }
    

    private ViewPaymentResult payFadeCardSuccess(PaymentOrder order) {
        UserInfo user = AccountService.instance.getUserInfo(order.getUserId());

        FadeCardInfo info = FadeCardService.instance.getFadeCardInfo(user.getId(), order.getGid());
        if (info == null) {
            info = FadeCardService.instance.createFadeCardInfo(user.getId(), order.getGid());
        }

        if (info.getLeftDays() > 0) {
            LoggerService.error("paid a valid weekcard, order id {}", order.getId());
            info.setEndTime(info.getEndTime() + Time.Day * 30);
        } else {
            info.setStartTime(Time.nowLong());
            info.setEndTime(info.getStartTime() + Time.Day * 30);
        }
        info.setLastRewardTime(Time.nowLong());
        FadeCardService.instance.update(info);
        ScheduleEventManager.instance.submit(new FinishFadeCardBuffEvent(info.getUserId(), info.getGid(), info.getEndTime()));
        CityService.instance.refreshUserEffects(user);

        CommonResponse.getUpdate(user.getId()).monthCard = FadeCardService.instance.getAllMonthCards(user);

        FadeCardConf conf = PaymentConfManager.instance.getFadeCardConfByGid(order.getGid());
        RewardService.getInstance().giveRewards(user, conf.getRewards());
        PaymentRecord record = buildCommonPaymentRecord(order);
        ViewPaymentResult paymentResult = buildPaymentResult(user, record);
        record.setActName("月卡" + conf.getType());
        record.setIp(AccountExtService.instance.getUserIp(user.getId()));
        record.setDeviceId(user.getDeviceId());
        createPaymentRecord(record);
//        ContinuePayService.instance.recordPay(record);
        paymentResult.rewards = RewardUtil.toList(conf.getRewards());
        Mails.sendPaymentRecordMail(PaymentType.fadeCard, record, "");
        UserVipService.instance.changeWeekCardVipXp(user.getId(), GlobalConf.instance.getFadeCardVipScore(), info.getEndTime());
        return paymentResult;
    }

    private ViewPaymentResult payWeekCardSuccess(PaymentOrder order) {
        UserInfo user = AccountService.instance.getUserInfo(order.getUserId());
        WeekCardConf conf = PaymentConfManager.instance.getWeekCardConfByGid(order.getGid());
        WeekCardInfo info = WeekCardService.instance.getWeekCardInfo(user.getId(), order.getGid());
        if (info == null) {
            info = WeekCardService.instance.createWeekCardInfo(user.getId(), order.getGid());
        }

        if (info.getLeftDays() > 0) {
            if (conf.getType() == WeekCardConfType.autoKM.id()) {
                long endTime = info.getEndTime() > Time.nowLong() ? info.getEndTime() : Time.nowLong();
                info.setEndTimeSpecial(endTime + Time.Week);
            } else {
                info.setEndTime(info.getEndTime() + Time.Week);
            }
            LoggerService.error("paid a valid weekcard, order id {}", order.getId());
            
        } else {
            info.setStartTime(Time.nowLong());
            if (conf.getType() == WeekCardConfType.autoKM.id()) {
                long endTime = info.getEndTime() > Time.nowLong() ? info.getEndTime() : Time.nowLong();
                info.setEndTimeSpecial(endTime + Time.Week);
            } else {
                info.setEndTime(info.getStartTime() + Time.Week);
            }
            info.setLastRewardTime(0);
        }
        WeekCardService.instance.update(info);

        CommonResponse.getUpdate(user.getId()).add(WeekCardService.instance.createWeekCardView(user, order.getGid()));

        RewardService.getInstance().giveRewards(user, conf.getExtraRewards());
        PaymentRecord record = buildCommonPaymentRecord(order);
        ViewPaymentResult paymentResult = buildPaymentResult(user, record);
        if (conf.getType() == WeekCardConfType.food.id()) {
            record.setActName("粮食周卡");
        } else if (conf.getType() == WeekCardConfType.wood.id()) {
            record.setActName("木材周卡");
        } else if (conf.getType() == WeekCardConfType.stone.id()) {
            record.setActName("石料");
        } else if (conf.getType() == WeekCardConfType.iron.id()) {
            record.setActName("铁矿周卡");
        } else if (conf.getType() == WeekCardConfType.speed.id()) {
            record.setActName("加速周卡");
        } else if (conf.getType() == WeekCardConfType.autoKM.id()) {
            record.setActName("自动打怪周卡");
        }
        record.setIp(AccountExtService.instance.getUserIp(user.getId()));
        record.setDeviceId(user.getDeviceId());
        createPaymentRecord(record);
        paymentResult.rewards = RewardUtil.toList(conf.getExtraRewards());
        Mails.sendPaymentRecordMail(PaymentType.weekcard, record, "");
        UserVipService.instance.changeWeekCardVipXp(user.getId(), GlobalConf.instance.getWeekCardVipWeekScore(), info.getEndTime());
        return paymentResult;
    }

    private ViewPaymentResult payHandOfMidasOne(PaymentOrder order) {
        UserInfo user = AccountService.instance.getUserInfo(order.getUserId());
        UserDungeonPayDetail detail = getDungeonPayDetailByGid(user.getId(), order.getGid());
        if (detail == null) {
            throw new RuntimeException("Fatal error, client payHandOfMidasOne not find the userDungeonPayDetail");
        }
        HandOfMidasConf conf = PaymentConfManager.instance.getHandOfMidasConfGidKeyMap().get(order.getGid());

        PaymentRecord record = buildCommonPaymentRecord(order);
        ViewPaymentResult paymentResult = buildPaymentResult(user, record);
        record.setActName(order.getActName());
        record.setIp(AccountExtService.instance.getUserIp(user.getId()));
        record.setDeviceId(user.getDeviceId());
        createPaymentRecord(record);
        paymentResult.rewards = RewardUtil.toList(conf.getRewards());
        //Mails.sendPaymentRecordMail(payTypeEnum, record, "");
        //UserVipService.instance.changeWeekCardVipXp(user.getId(), GlobalConf.instance.getWeekCardVipMonthScore(), monthCardInfo.getEndTime());

        DungeonExplorerService.instance.paySuccessByGid(user, conf, detail);

        return paymentResult;
    }

    private ViewPaymentResult payBigHitSuccess(PaymentOrder order) {
        UserInfo user = AccountService.instance.getUserInfo(order.getUserId());

        BigHitActivityConf bigHitActivityConf = BigHitActivityManager.instance.getCurrentActivity();

        if (bigHitActivityConf == null) {
            LoggerService.error("black friday big hit act conf not found but pay susscess :{}", order.getUserId());
        } else {

            UserBigHitAct userBigHitAct = BigHitActivityService.instance.getUserAct(order.getUserId(), bigHitActivityConf);
            if (userBigHitAct == null) {
                LoggerService.debug("black friday big hit pay susscess error:{}", order.getUserId());
            } else {
                if (userBigHitAct.getBuyStatus() == GameEnums.BlackFridayBuyState.alreadyBuy.id()) {
                    LoggerService.debug("black friday big hit pay susscess status error:{}", order.getUserId());
                } else {
                    BigHitActivityService.instance.paySuccess(userBigHitAct);
                }
            }
        }

        PaymentRecord record = buildCommonPaymentRecord(order);
        ViewPaymentResult paymentResult = buildPaymentResult(user, record);
        record.setActName(order.getActName());
        record.setIp(AccountExtService.instance.getUserIp(user.getId()));
        record.setDeviceId(user.getDeviceId());
        if (bigHitActivityConf != null) {
            record.setPackageActivityId(bigHitActivityConf.getBase().getId());
        }
        createPaymentRecord(record);

        return paymentResult;
    }

    private ViewPaymentResult payCumuLoginSuccess(PaymentOrder order) {
        UserInfo user = AccountService.instance.getUserInfo(order.getUserId());

        CumuLoginActivityConf cumuLoginActivityConf = CumuLoginActivityManager.instance.getCurrentActivity();

        if (cumuLoginActivityConf == null) {
            LoggerService.debug("black friday cumu login act conf not found:{}", order.getUserId());

        } else {

            UserCumuLoginAct userCumuLoginAct = CumuLoginActivityService.instance.getUserAct(order.getUserId(), cumuLoginActivityConf);
            if (userCumuLoginAct == null) {
                LoggerService.debug("black friday cumu login no found userAct pay susscess error:{}", order.getUserId());
            } else {
                if (userCumuLoginAct.getBuyStatus() == GameEnums.BlackFridayBuyState.alreadyBuy.id()) {
                    LoggerService.debug("black friday cumu login already  pay susscess status error:{}", order.getUserId());
                } else {
                    CumuLoginActivityService.instance.paySuccess(userCumuLoginAct);
                }
            }
        }

        PaymentRecord record = buildCommonPaymentRecord(order);
        ViewPaymentResult paymentResult = buildPaymentResult(user, record);
        record.setActName(order.getActName());
        record.setIp(AccountExtService.instance.getUserIp(user.getId()));
        record.setDeviceId(user.getDeviceId());
        if (cumuLoginActivityConf != null) {
            record.setPackageActivityId(cumuLoginActivityConf.getBase().getId());
        }
        createPaymentRecord(record);

        return paymentResult;
    }

    private ViewPaymentResult payCumuLoginNuSuccess(PaymentOrder order) {
        UserInfo user = AccountService.instance.getUserInfo(order.getUserId());

        AcCumuLoginActivityConf acCumuLoginActivityConf = AcCumuLoginActivityManager.instance.getCurrConf();

        if (acCumuLoginActivityConf == null) {
            LoggerService.debug("ac cumu login act conf not found:{}", order.getUserId());

        } else {

            UserAcCumuLoginAct acUserCumuLoginAct = AcCumuLoginActivityService.instance.getUserAct(order.getUserId(), acCumuLoginActivityConf);
            if (acUserCumuLoginAct == null) {
                LoggerService.debug("ac cumu login no found userAct pay susscess error:{}", order.getUserId());
            } else {
                if (acUserCumuLoginAct.getBuyStatus() == GameEnums.BlackFridayBuyState.alreadyBuy.id()) {
                    LoggerService.debug("ac cumu login already  pay susscess status error:{}", order.getUserId());
                } else {
                    ActCollectionService.instance.recordProgress(order.getUserId(), ActCollectionType.CumuLoginForNu.id());
                    AcCumuLoginActivityService.instance.paySuccess(acUserCumuLoginAct);

                }
            }
        }

        PaymentRecord record = buildCommonPaymentRecord(order);
        ViewPaymentResult paymentResult = buildPaymentResult(user, record);
        record.setActName(order.getActName());
        record.setIp(AccountExtService.instance.getUserIp(user.getId()));
        record.setDeviceId(user.getDeviceId());
        if (acCumuLoginActivityConf != null) {
            record.setPackageActivityId(acCumuLoginActivityConf.getBase().getId());
        }
        createPaymentRecord(record);

        return paymentResult;
    }

    public void giveMonthCardReward(long userId) {
        MonthCardInfo monthCardInfo = this.getMonthCardInfo(userId);
        UserInfo user = AccountService.instance.getUserInfo(userId);
        MonthCardConf conf = PaymentConfManager.instance.getMonthCardConfByChannel(user.getLoginChannel());
        if (monthCardInfo.getLeftDays() > 0 && !monthCardInfo.hasGiveRewardToday()) {
            RewardService.getInstance().giveRewards(user, conf.getRewards());
            monthCardInfo.setLastRewardTime(Time.nowLong());
            this.updateMonthCardInfo(monthCardInfo);
            CommonResponse.addUpdateView(user.getId(), createMonthCardView(user));
        } else {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError);
        }
    }

    private ViewPaymentResult payPackageSuccess(PaymentOrder order) {
        UserInfo user = AccountService.instance.getUserInfo(order.getUserId());
        PackagePaymentConf conf = PaymentConfManager.instance.getPackagePaymentConf(order.getConfKey());
        int groupId = order.getGid() / 10;
        PackagePaymentConfGroup confGroup = PaymentConfManager.instance.getPackagePaymentConfsByChannel(conf.getPaymentChannel()).get(groupId);
        RewardService.getInstance().giveReward(user, GlobalType.mojo.id(), conf.getMojo());
        int itemMojo = addPackageRewardLogs(user, conf.getRewards());
        RequestContext.closeRewardLog();
        RewardService.getInstance().giveRewards(user, conf.getRewards());
        RequestContext.openRewardLog();
        PaymentRecord record = buildCommonPaymentRecord(order);
        record.setMojo(conf.getMojo());
        record.setPackageActivityId(confGroup.getActivityId());
        record.setPackageRewards(conf.getRewards());
        record.setItemMojo(itemMojo);
        record.setGroupId(conf.getGroupId());
        ActivityBaseConf baseConf = ActivityConfManager.instance.getActivityBaseConf(confGroup.getActivityId());
        if (baseConf != null) {
            record.setActName(baseConf.getName());
        }
        record.setIp(AccountExtService.instance.getUserIp(user.getId()));
        record.setDeviceId(user.getDeviceId());

        createPaymentRecord(record);
        ContinuePayService.instance.recordPay(record);
        if (conf.getCastleLevel() != null) {
            PaymentService.instance.checkPaymentBuyPoint(user.getId(), conf.getGid(), conf.getSubIndex());
        }
        String text = PaymentConfManager.instance.getText(confGroup.getActivityId(), conf.getTextId(), user.getLanguage());
        
        UserDiligenceService.instance.record(user.getId(), DiligenceType.PayGetMojo, conf.getMojo());
        Mails.sendPaymentRecordMail(PaymentType.pack, record, text);

        InviteService.instance.paymentSuccess(user.getId(), conf.getMojo());
        if (!conf.getAllianceRewards().isEmpty() && user.hasAlliance()) {
            List<AllianceMember> members = AllianceService.instance.getAllianceMembers(user.getAllianceId());
            for (AllianceMember member : members) {
                WorldUser worldUser = WorldUserManager.getInstance().getUserRead(member.getUserId());
                String packageName = PaymentConfManager.instance.getText(confGroup.getActivityId(), conf.getTextId(), worldUser.getLanguage());
                List<Reward> randomReward = conf.getAllianceRandomRewards();
                randomReward.addAll(conf.getAllianceRewards());
//                Mails.sendAlliancePackageRewards(user.getAllianceId(), member.getUserId(), Reward.getCombineRewards(randomReward), packageName);
                UserPackageGiftService.instance.createPackageGift(user.getId(),UserPackageGiftType.Payment,member.getUserId(),AccountExtService.instance.getAnonymousSendPackageGift(user.getId()),randomReward,packageName,conf.getSubIndex());
            }
            UserRealmExciteService.instance.recordBuyAlliancePackage(user.getId());
        }
        
//        if(conf.getAllianceRewards().isEmpty() && user.hasAlliance()){
//            PacksGiftConf packsGiftConf = ConfigManager.getInstance().getPacksGiftConfMap().get(conf.getProductId());
//            if(packsGiftConf != null && packsGiftConf.getZcoin() > 0){
//                List<AllianceMember> members = AllianceService.instance.getAllianceMembers(user.getAllianceId());
//                for (AllianceMember member : members) {
//                    WorldUser worldUser = WorldUserManager.getInstance().getUserRead(member.getUserId());
//                    String packageName = PaymentConfManager.instance.getText(confGroup.getActivityId(), conf.getTextId(), worldUser.getLanguage());
//                    List<Reward> rewards = Lists.newArrayList();
//                    rewards.add(new Reward(GlobalType.zcoin.id(),0,packsGiftConf.getZcoin()));
//                    UserPackageGiftService.instance.createPackageGift(user.getId(),UserPackageGiftType.Payment,member.getUserId(),AccountExtService.instance.getAnonymousSendPackageGift(user.getId()),rewards,packageName);
//                }
//            }
//        }
        CommonResponse.addDeleteView(order.getUserId(), ViewPackagePaymentItem.class, conf.getGid());
        // PackagePaymentConf nextConf =
        // PaymentConfManager.instance.getPackagePaymentConf(PaymentConf.getConfKey(nextGid,
        // conf.getPaymentChannel()));
        // if (nextConf != null && this.checkConfigItemValid(user, nextConf)) {
        // ViewPackagePaymentItem userConf = new ViewPackagePaymentItem();
        // if (confGroup.getEndTime() - Time.nowInt() > 7 * 24 * 3600) {
        // userConf.setLeftTime(-1);
        // } else if (confGroup.getEndTime() - Time.nowInt() > 0) {
        // userConf.setLeftTime((int) confGroup.getEndTime() - Time.nowInt());
        // } else {
        // userConf.setLeftTime(0);
        // }
        // userConf.setConf(nextConf);
        // userConf.setText(PaymentConfManager.instance.getText(confGroup.getActivityId(),
        // nextConf.getTextId(), user.getLanguage()));
        // userConf.setSaleText(PaymentConfManager.instance.getText(confGroup.getActivityId(),
        // nextConf.getSaleTextId(), user.getLanguage()));
        // userConf.setPackText(PaymentConfManager.instance.getText(confGroup.getActivityId(),
        // conf.getPackTextId(), user.getLanguage()));
        // CommonResponse.addCreateView(order.getUserId(), userConf);
        // }
        ViewPaymentResult paymentResult = buildPaymentResult(user, record);
        UserPromoteTaskActivityManager.instance.addUserPromoteTaskActivityScore(user, UserPromoteActiveTaskType.buyMojo, paymentResult.mojo + paymentResult.freeMojo);

        //黑五礼包购买
        ConnectLineActivityService.instance.recordTaskProgress(user.getId(), TaskTypeEnum.PACKAGE_BUY.id(), 1, order);
        BigHitActivityService.instance.recordTaskProgress(user.getId(), TaskTypeEnum.PACKAGE_BUY.id(), 1);

        //新手活动合集
        AcClActivityService.instance.recordTaskProgress(user.getId(), TaskTypeEnum.PACKAGE_BUY.id(), 1);
        BuildActivityService.instance.recordTask(user.getId(), TaskTypeEnum.PACKAGE_BUY, 1);
        MonopolyService.instance.recordTask(user.getId(), TaskTypeEnum.PACKAGE_BUY, 1);
        UraniumWishCardActivityService.instance.recordTask(user.getId(), TaskTypeEnum.PACKAGE_BUY, 1);
        SurpriseBoxService.getInstance().recordTaskProgress(user.getId(), TaskTypeEnum.PACKAGE_BUY, 1);
        ExpeditionWarPrepareService.instance.recordPrepareTask(user.getId(), TaskTypeEnum.PACKAGE_BUY, 1);
        FourthAnniversaryBpActivityService.instance.recordBpTask(user.getId(), FourthAnniversaryBpTask.BuyGiftBox, record.getGid());

        /*if("永久队列礼包".equals(order.getActName())){
            //对应配置里面的数值是2为完成
            AcClActivityService.instance.recordTaskProgress(user.getId(), TaskTypeEnum.ACTIVE_GOLDEN_QUEUE.id(), 2);
            ActCollectionService.instance.recordProgress(user.getId(), ActCollectionType.GoldQueue.id());
        }*/
        return paymentResult;
    }

    public int addPackageRewardLogs(UserInfo user, List<Reward> rewards) {
        try {
            if (rewards == null || rewards.size() == 0) {
                return 0;
            }
            int mojo = 0;
            for (Reward r : rewards) {
                ItemLevelConf levelConf = ItemConfManager.getInstance().getItemLevelConf(r.getId(), r.getLevel());
                if (levelConf != null) {
                    mojo += levelConf.getMojo() * r.getCount();
                }
            }
            RequestContext.addRewardLog(user.getId(), new RewardLog(GlobalType.freeMojo.id(), 0, mojo, "package"));
            for (Reward r : rewards) {
                ItemLevelConf levelConf = ItemConfManager.getInstance().getItemLevelConf(r.getId(), r.getLevel());
                if (levelConf != null && levelConf.getMojo() > 0) {
                    RequestContext.addRewardLog(user.getId(), new RewardLog(GlobalType.freeMojo.id(), 0, -levelConf.getMojo() * r.getCount(), "package"));
                }
                if ((r.getId() == GlobalType.itemWarHorn.id() || r.getId() == GlobalType.itemTowerParts.id()) && r.getLevel() != ItemInfo.DefaultLevel) {
                    ItemLevelConf conf = ItemConfManager.getInstance().getItemLevelConf(r.getId(), r.getLevel());
                    int i = GameUtility.convertStringToList(conf.getEffectValue2(), Integer.class).get(1) * r.getCount();
                    RequestContext.addRewardLog(user.getId(), new RewardLog(r.getId(), ItemInfo.DefaultLevel, i, RewardLogRequestType.DeltaReward)); // 记录为实际获得的数量
                } else if (ConfigManager.getInstance().getHeroConfMap().containsKey(r.getId())){
                    HeroInfo hero = HeroService.instance.getUserHero(user.getId(), r.getId());
                    if (hero != null && r.getCount() > 0) {
                        HeroConf conf = HeroConfManager.instance.getHeroConf(r.getId());
                        int pieceReturnCount = Math.round(conf.getPieces() * GlobalConf.instance.getHeroPieceReturn());
                        RequestContext.addRewardLog(user.getId(), new RewardLog(conf.getPieceId(), ItemInfo.DefaultLevel, pieceReturnCount * r.getCount(), RewardLogRequestType.DeltaReward));
                    } else {
                        RequestContext.addRewardLog(user.getId(), new RewardLog(r.getId(), r.getLevel(), r.getCount(), RewardLogRequestType.PackPayment, "package"));
                    }
                } else {
                    RequestContext.addRewardLog(user.getId(), new RewardLog(r.getId(), r.getLevel(), r.getCount(), RewardLogRequestType.PackPayment, "package"));
                }
            }
            return mojo;
        } catch (Exception e) {
            LoggerService.error("add payment package log failed", e);
            return 0;
        }
    }

    private ViewPaymentResult payMojoSuccess(PaymentOrder order) {
        UserInfo user = AccountService.instance.getUserInfo(order.getUserId());
        MojoPaymentConf conf = PaymentConfManager.instance.getMojoPaymentConf(order.getConfKey());
        boolean firstPay = !this.hasPaidMojo(user.getId(), order.getGid());
        RewardService.getInstance().giveReward(user, GlobalType.mojo.id(), conf.getMojo());
        if (firstPay) {
            RewardService.getInstance().giveReward(user, GlobalType.freeMojo.id(), conf.getFirstTimeMojo());
            ViewMojoPaymentItem userConf = new ViewMojoPaymentItem();
            userConf.setPaid(true);
            if (user.isRMBClient()) {
                userConf.setPrice(conf.getRmbPrice());
            } else {
                userConf.setPrice(conf.getPrice());
            }
            userConf.setConf(conf);
            userConf.setAOZCoinPrice(AOZCoinPayService.getAOZCoinFromUsd(conf.getPrice()));
            CommonResponse.addUpdateView(order.getUserId(), userConf);
        }
        PaymentRecord record = buildCommonPaymentRecord(order);
        record.setMojo(conf.getMojo());
        if (firstPay) {
            record.setFreeMojo(conf.getFirstTimeMojo());
        }
        record.setActName("钻石礼包");
        record.setIp(AccountExtService.instance.getUserIp(user.getId()));
        record.setDeviceId(user.getDeviceId());

        createPaymentRecord(record);
        publishMojo(user,conf,record);
        return buildPaymentResult(user,record);
    }

    protected void publishMojo(UserInfo user, MojoPaymentConf conf,PaymentRecord record) {
        ContinuePayService.instance.recordPay(record);
        UserDiligenceService.instance.record(user.getId(), DiligenceType.PayGetMojo, conf.getMojo());

        Mails.sendPaymentRecordMail(PaymentType.mojo, record, "");

        InviteService.instance.paymentSuccess(user.getId(), record.getMojo() + record.getFreeMojo());
        UserPromoteTaskActivityManager.instance.addUserPromoteTaskActivityScore(user, UserPromoteActiveTaskType.buyMojo, record.getMojo()+record.getFreeMojo());
    }
    // 新转盘的抽奖券
    private ViewPaymentResult payNewLotteryTicketSuccess(PaymentOrder order) {
        UserInfo user = AccountService.instance.getUserInfo(order.getUserId());
        NewLotteryActivityConf activityConf = NewLotteryActivityManager.instance.getRecentConf();
        Assertion.isTrue(activityConf != null, RPCErrorType.ErrorActivityEnded, "NewLottery activity closed");
        long activityId = activityConf.getBase().getId();
        int ticketGid = activityConf.getCostGid();
        NewLotteryTicketPaymentConf paymentConf = PaymentConfManager.instance.getNewLotteryPaymentConf(order.getConfKey());
        
        boolean firstPay = !this.hasPaidNewLotteryPackage(user.getId(), activityId, order.getGid());
        RewardService.getInstance().giveReward(user, ticketGid, paymentConf.getTicket());
        if (firstPay) {
            RewardService.getInstance().giveReward(user, ticketGid, paymentConf.getFirstTimeTicket());
            ViewNewLotteryPaymentConf userConf = new ViewNewLotteryPaymentConf();
            userConf.setPaid(true);
            if (user.isRMBClient()) {
                userConf.setPrice(paymentConf.getRmbPrice());
            } else {
                userConf.setPrice(paymentConf.getPrice());
            }
            userConf.setConf(paymentConf);
            userConf.setAOZCoinPrice(AOZCoinPayService.getAOZCoinFromUsd(paymentConf.getPrice()));
            CommonResponse.addUpdateView(order.getUserId(), userConf);
        }
        PaymentRecord record = buildCommonPaymentRecord(order);
        // 为了不影响payment_record表的审计，mojo和free_mojo字段都置为0
        record.setMojo(0);
        record.setFreeMojo(0);
        record.setLuckyCoins(paymentConf.getTicket());
        if (firstPay) {
            record.setFreeLuckyCoins(paymentConf.getFirstTimeTicket());
        }
        record.setActName("新转盘代币礼包");
        record.setPackageActivityId(activityId);
        record.setIp(AccountExtService.instance.getUserIp(user.getId()));
        record.setDeviceId(user.getDeviceId());
        
        createPaymentRecord(record);

        ViewPaymentResult paymentResult = buildNewLotteryResult(user, record);
        Mails.sendNewLotteryPaymentRecordMail(record);
        return paymentResult;
    }

    private ViewPaymentResult payMainCityBPSuccess(PaymentOrder order) {
        UserInfo user = AccountService.instance.getUserInfo(order.getUserId());
        MainCityBPActivityConf activityConf = MainCityBPActivityManager.instance.getCurrentActivityConf();
        Assertion.isTrue(activityConf != null, RPCErrorType.ErrorActivityEnded, "maincity bp activity closed");
        UserMainCityBPActInfo info = MainCityBPActivityService.instance.findActInfo(user.getId());
        Assertion.notNull(info, RPCErrorType.ErrorActivityEnded, "maincity bp activity end");
        info.setPaid(true);
        MainCityBPActivityService.instance.update(info);
        PaymentRecord record = buildCommonPaymentRecord(order);
        // 为了不影响payment_record表的审计，mojo和free_mojo字段都置为0
        record.setMojo(0);
        record.setFreeMojo(0);
        record.setActName("城市等级BP");
        record.setPackageActivityId(activityConf.getBase().getId());
        record.setIp(AccountExtService.instance.getUserIp(user.getId()));
        record.setDeviceId(user.getDeviceId());
        createPaymentRecord(record);
        ViewPaymentResult paymentResult = buildPaymentResult(user, record);
        CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
        return paymentResult;
    }

    private ViewPaymentResult payMonopolySuccess(PaymentOrder order) {
        UserInfo user = AccountService.instance.getUserInfo(order.getUserId());
        MonopolyConf activityConf = MonopolyManager.instance.getCurrentActivityConf();
        Assertion.isTrue(activityConf != null, RPCErrorType.ErrorActivityEnded, "monopoly activity closed");
        MonopolyPayConf payConf = PaymentConfManager.instance.getMonopolyPayConfMap().get(order.getConfKey());
        List<Reward> rewards = Lists.newArrayList(payConf.getRewards());
        RewardService.getInstance().giveRewards(user, rewards);
        PaymentRecord record = buildCommonPaymentRecord(order);
        // 为了不影响payment_record表的审计，mojo和free_mojo字段都置为0
        record.setMojo(0);
        record.setFreeMojo(0);
        record.setActName("大富翁礼包");
        record.setPackageActivityId(activityConf.getBase().getId());
        record.setIp(AccountExtService.instance.getUserIp(user.getId()));
        record.setDeviceId(user.getDeviceId());
        createPaymentRecord(record);
        ViewPaymentResult paymentResult = buildPaymentResult(user, record);
        paymentResult.rewards.addAll(RewardUtil.toList(rewards));
        Mails.sendPaymentRecordMail(PaymentType.monopoly, record, "");
        CommonResponse.getUpdate(user.getId()).monopolyPay = createMonopolyPaymentView(user);
        CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
        return paymentResult;
    }

    private ViewPaymentResult payUnrivaledTalentSuccess(PaymentOrder order) {
        UserInfo user = AccountService.instance.getUserInfo(order.getUserId());
        UnrivaledTalentPayConf payConf = PaymentConfManager.instance.getUnrivaledTalentPayConfMap().get(order.getConfKey());
        int talentId = payConf.getTalentId();
        UserNewMiniGameService.instance.paySuccess(order.getUserId(), talentId);
        PaymentRecord record = buildCommonPaymentRecord(order);
        // 为了不影响payment_record表的审计，mojo和free_mojo字段都置为0
        record.setMojo(0);
        record.setFreeMojo(0);
        record.setActName("割草天赋");
        record.setIp(AccountExtService.instance.getUserIp(user.getId()));
        record.setDeviceId(user.getDeviceId());
        createPaymentRecord(record);
        ViewPaymentResult paymentResult = buildPaymentResult(user, record);
        paymentResult.rewards.addAll(RewardUtil.toList(Lists.newArrayList(new Reward(talentId, 1))));
        Mails.sendPaymentRecordMail(PaymentType.unrivaledTalent, record, "");
        CommonResponse.getUpdate(user.getId()).unrivaledTalents = UserNewMiniGameService.instance.getUnrivaledTalent(user.getId());
        return paymentResult;
    }

    private ViewPaymentResult payEmergencyTrainingSuccess(PaymentOrder order) {
        UserInfo user = AccountService.instance.getUserInfo(order.getUserId());
        EmergencyTrainingActivityConf activityConf = EmergencyTrainingActivityManager.instance.getCurrentConf();
        Assertion.notNull(activityConf, RPCErrorType.ErrorActivityEnded, "user %d emergencyTraining activity closed.", user.getId());
        TrialPaymentConf payConf = PaymentConfManager.instance.getTrialPaymentConfMap().get(order.getConfKey());
        List<Reward> rewards = payConf.getRewards();
        RewardService.getInstance().giveRewards(user, rewards);
        PaymentRecord record = buildCommonPaymentRecord(order);
        // 为了不影响payment_record表的审计，mojo和free_mojo字段都置为0
        record.setMojo(0);
        record.setFreeMojo(0);
        record.setActName("紧急特训礼包");
        record.setPackageActivityId(activityConf.id());
        record.setIp(AccountExtService.instance.getUserIp(user.getId()));
        record.setDeviceId(user.getDeviceId());
        createPaymentRecord(record);
        ViewPaymentResult paymentResult = buildPaymentResult(user, record);
        paymentResult.rewards.addAll(RewardUtil.toList(rewards));
        // Mails.sendPaymentRecordMail(PaymentType.emergencyTraining, record, "");
        CommonResponse.getUpdate(user.getId()).viewTrialPayments = createTrialPaymentView(user);
        return paymentResult;
    }

    private ViewPaymentResult payUraniumWishCardSuccess(PaymentOrder order) {
        UraniumWishCardActivityConf activityConf = UraniumWishCardActivityManager.instance.getCurrentConf();
        Assertion.notNull(activityConf, RPCErrorType.ErrorActivityEnded, "UraniumWishCard activity end.");
        long activityId = activityConf.id();
        UraniumWishCardPayConf conf = PaymentConfManager.instance.getUraniumWishCardPayConfMap().get(order.getConfKey());
        UserInfo user = AccountService.instance.getUserInfo(order.getUserId());
        List<Reward> rewards = Lists.newArrayList();
        if (activityConf.getPayRewards() != null && activityConf.getPayRewards().getCount() > 0) {
            rewards = Lists.newArrayList(activityConf.getPayRewards());
            RewardService.getInstance().giveRewards(user, rewards);
        }
        UserUraniumWishCard userWishCar = UraniumWishCardActivityService.instance.getOrCreateUserUraniumWishCard(user.getId(), activityId);
        Assertion.isFalse(userWishCar.isPaid(), RPCErrorType.ErrorPackageExist, "user %d already buy UraniumWishCard.", user.getId());
        long now = Time.nowLong();
        userWishCar.setPaidTime(now);
        // userWishCar.setEndTime(Time.startOfDay(now) + activityConf.getActDayLen() * Time.Day);
        UraniumWishCardActivityService.instance.update(userWishCar);
        UraniumWishCardActivityService.instance.recordTask(user.getId(), TaskTypeEnum.LOGIN, 1);
        CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
        PaymentRecord record = buildCommonPaymentRecord(order);
        record.setActName("铀矿许愿卡");
        record.setPackageActivityId(activityId);
        record.setIp(AccountExtService.instance.getUserIp(user.getId()));
        record.setDeviceId(user.getDeviceId());
        createPaymentRecord(record);
        ContinuePayService.instance.recordPay(record);
        Mails.sendPaymentRecordMail(PaymentType.uraniumWishCard, record, "");
        UraniumWishCardActivityManager.instance.updateActEndTime(user.getId());
        ViewPaymentResult paymentResult = buildPaymentResult(user, record);
        if (!rewards.isEmpty()) {
            paymentResult.rewards = RewardUtil.toList(rewards);
        }
        return paymentResult;
    }

    private ViewPaymentResult payHeroLotterySuccess(PaymentOrder order) {
        HeroLotteryActivityConf activityConf = HeroLotteryActivityManager.instance.getCurrentConf();
        Assertion.notNull(activityConf, RPCErrorType.ErrorActivityEnded, "HeroLotteryActivity activity end.");
        long activityId = activityConf.id();
        HeroLotteryPayConf conf = PaymentConfManager.instance.getHeroLotteryPayConfMap().get(order.getConfKey());
        int coin = conf.getCoin();
        UserInfo user = AccountService.instance.getUserInfo(order.getUserId());

        RewardService.getInstance().giveReward(user, new Reward(GlobalType.itemHeroLotteryCoin.id(), coin));
        CommonResponse.getUpdate(user.getId()).heroLotteryCoin = HeroLotteryActivityService.instance.getCoinCount(user);

        PaymentRecord record = buildCommonPaymentRecord(order);
        record.setMojo(0);
        record.setFreeMojo(0);
        record.setActName("副官转盘礼包");
        record.setPackageActivityId(activityId);
        record.setIp(AccountExtService.instance.getUserIp(user.getId()));
        record.setDeviceId(user.getDeviceId());
        createPaymentRecord(record);
        ContinuePayService.instance.recordPay(record);
        Mails.sendPaymentRecordMail(PaymentType.heroLottery, record, "");
        ViewPaymentResult paymentResult = buildPaymentResult(user, record);
        paymentResult.rewards.addAll(RewardUtil.toList(Lists.newArrayList(new Reward(GlobalType.itemHeroLotteryCoin, coin))));
        CommonResponse.getUpdate(user.getId()).viewHeroLotteryPayments = createHeroLotteryPaymentView(user);
        return paymentResult;
    }

    private ViewPaymentResult payLuckyDrawSuccess(PaymentOrder order) {
        UserInfo user = AccountService.instance.getUserInfo(order.getUserId());
        LuckyDrawActivityConf activityConf = LuckyDrawActivityManager.instance.getCurrentActivity();
        Assertion.isTrue(activityConf != null, RPCErrorType.ErrorActivityEnded, "user %d luckyDraw activity closed.", user.getId());
        LuckyDrawPayConf payConf = PaymentConfManager.instance.getLuckyDrawPayConfMap().get(order.getConfKey());
        List<Reward> rewards = Lists.newArrayList(new Reward(GlobalType.itemLuckyDraw.id(), payConf.getNum()));
        RewardService.getInstance().giveRewards(user, rewards);
        PaymentRecord record = buildCommonPaymentRecord(order);
        // 为了不影响payment_record表的审计，mojo和free_mojo字段都置为0
        record.setMojo(0);
        record.setFreeMojo(0);
        record.setActName("幸运转盘礼包");
        record.setPackageActivityId(activityConf.getId());
        record.setIp(AccountExtService.instance.getUserIp(user.getId()));
        record.setDeviceId(user.getDeviceId());
        createPaymentRecord(record);
        ViewPaymentResult paymentResult = buildPaymentResult(user, record);
        paymentResult.rewards.addAll(RewardUtil.toList(rewards));
        Mails.sendPaymentRecordMail(PaymentType.luckyDraw, record, "");
        CommonResponse.getUpdate(user.getId()).luckyDrawPayments = createLuckyDrawPaymentView(user);
        return paymentResult;
    }

    private ViewPaymentResult payInCityWarSuccess(PaymentOrder order) {
        UserInfo user = AccountService.instance.getUserInfo(order.getUserId());
        InCityWarActivityConf activityConf = InCityWarActivityManager.instance.getCurrentActivityConf();
        Assertion.notNull(activityConf, RPCErrorType.ErrorActivityEnded, "user %d InCityWarActivityConf is null.", user.getId());
        InCityWarPayConf payConf = PaymentConfManager.instance.getInCityWarPayConfMap().get(order.getConfKey());
        List<Reward> rewards = Lists.newArrayList(payConf.getRewards());
        RewardService.getInstance().giveRewards(user, rewards);
        PaymentRecord record = buildCommonPaymentRecord(order);
        // 为了不影响payment_record表的审计，mojo和free_mojo字段都置为0
        record.setMojo(0);
        record.setFreeMojo(0);
        record.setActName("城内战礼包");
        record.setPackageActivityId(activityConf.id());
        record.setIp(AccountExtService.instance.getUserIp(user.getId()));
        record.setDeviceId(user.getDeviceId());
        createPaymentRecord(record);
        ViewPaymentResult paymentResult = buildPaymentResult(user, record);
        paymentResult.rewards.addAll(RewardUtil.toList(rewards));
        Mails.sendPaymentRecordMail(PaymentType.inCityWar, record, "");
        CommonResponse.getUpdate(user.getId()).inCityWarPayments = createInCityWarPaymentView(user);
        CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
        return paymentResult;
    }

    private ViewPaymentResult payConstructSuccess(PaymentOrder order) {
        UserInfo user = AccountService.instance.getUserInfo(order.getUserId());
        BuildAct act = BuildActivityDataManager.instance.getCurAct();
        Assertion.isTrue(act != null, RPCErrorType.ErrorActivityEnded, "build activity closed");
        BuildActivityConf activityConf = act.getActConf();
        Assertion.isTrue(activityConf != null, RPCErrorType.ErrorActivityEnded, "build activity closed");
        ConstructPayConf payConf = PaymentConfManager.instance.getConstructPayConfMap().get(order.getConfKey());
        List<Reward> rewards = Lists.newArrayList(new Reward(GlobalType.buildActivityCoin.id(), payConf.getCoin()));
        RewardService.getInstance().giveRewards(user, rewards);
        BuildActivityService.instance.recordTask(user.getId(), TaskTypeEnum.GET_ITEM, payConf.getCoin(), GlobalType.buildActivityCoin.id());
        PaymentRecord record = buildCommonPaymentRecord(order);
        // 为了不影响payment_record表的审计，mojo和free_mojo字段都置为0
        record.setMojo(0);
        record.setFreeMojo(0);
        record.setActName("盖楼代币礼包");
        record.setPackageActivityId(act.getActId());
        record.setIp(AccountExtService.instance.getUserIp(user.getId()));
        record.setDeviceId(user.getDeviceId());
        createPaymentRecord(record);
        ViewPaymentResult paymentResult = buildPaymentResult(user, record);
        paymentResult.rewards.addAll(RewardUtil.toList(rewards));
        Mails.sendPaymentRecordMail(PaymentType.buildActivity, record, "");
        CommonResponse.getUpdate(user.getId()).constructPay = createConstructPaymentView(user);
        return paymentResult;
    }

    private ViewPaymentResult paySTWarHospitalSuccess(PaymentOrder order) {
        UserInfo user = AccountService.instance.getUserInfo(order.getUserId());
        STWarHospitalPayConf payConf = PaymentConfManager.instance.getSTWarHospitalPayConfMap().get(order.getConfKey());
        List<Reward> rewards = Lists.newArrayList(new Reward(GlobalType.spaceWarHospitalItem.id(), payConf.getCoin()));
        RewardService.getInstance().giveRewards(user, rewards);
        PaymentRecord record = buildCommonPaymentRecord(order);
        // 为了不影响payment_record表的审计，mojo和free_mojo字段都置为0
        record.setMojo(0);
        record.setFreeMojo(0);
        record.setActName("时空医院代币礼包");
        record.setIp(AccountExtService.instance.getUserIp(user.getId()));
        record.setDeviceId(user.getDeviceId());
        createPaymentRecord(record);
        ViewPaymentResult paymentResult = buildPaymentResult(user, record);
        paymentResult.rewards.addAll(RewardUtil.toList(rewards));
        Mails.sendPaymentRecordMail(PaymentType.stWarHospital, record, "");
        CommonResponse.getUpdate(user.getId()).stWarHospitalPay = createSTWarHospitalPaymentView(user);
        return paymentResult;
    }

    private ViewPaymentResult payFifthAnniversaryGiveFlowerSuccess(PaymentOrder order) {
        UserInfo user = AccountService.instance.getUserInfo(order.getUserId());
        FifthAnniversaryGiveFlowerConf conf = FifthAnniversaryGiveFlowerActivityManager.instance.getCurrentActConf();
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "give flower activity closed");
        FifthAnniversaryGiveFlowerPayConf payConf = PaymentConfManager.instance.getFifthAnniversaryGiveFlowerMap().get(order.getConfKey());
        List<Reward> rewards = payConf.getRewards();
        rewards.addAll(payConf.getSpecialRewards());
        RewardService.getInstance().giveRewards(user, rewards);
        FifthAnniversaryGiveFlowerService.instance.addBuyNum(user.getId(), payConf.getFlower(), payConf.getGid());
        PaymentRecord record = buildCommonPaymentRecord(order);
        // 为了不影响payment_record表的审计，mojo和free_mojo字段都置为0
        record.setMojo(0);
        record.setFreeMojo(0);
        record.setActName("五周年送花");
        record.setIp(AccountExtService.instance.getUserIp(user.getId()));
        record.setDeviceId(user.getDeviceId());
        record.setPackageActivityId(conf.id());
        createPaymentRecord(record);
        ViewPaymentResult paymentResult = buildPaymentResult(user, record);
        paymentResult.rewards.addAll(RewardUtil.toList(rewards));
        Mails.sendPaymentRecordMail(PaymentType.fifthAnniversaryGiveFlower, record, "");
        CommonResponse.getUpdate(user.getId()).viewFifthAnniversaryGiveFlowerPayment = PaymentService.instance.createFifthAnniversaryPaymentView(user);
        return paymentResult;
    }

    private ViewPaymentResult payFifthAnniversaryBpSuccess(PaymentOrder order) {
        UserInfo user = AccountService.instance.getUserInfo(order.getUserId());
        FifthAnniversaryBpConf conf = FifthAnniversaryBpActivityManager.instance.getCurrentActConf();
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "fifth anniversary bp activity closed");
        SignBattlePassPayConf payConf = PaymentConfManager.instance.getSignBattlePassPayConfMap().get(order.getConfKey());
        List<Reward> rewards = payConf.getRewards();
        rewards.addAll(payConf.getRewards());
        RewardService.getInstance().giveRewards(user, rewards);
        FifthAnniversaryBpActivityService.getInstance().processPayment(order.getUserId());
        PaymentRecord record = buildCommonPaymentRecord(order);
        // 为了不影响payment_record表的审计，mojo和free_mojo字段都置为0
        record.setMojo(0);
        record.setFreeMojo(0);
        record.setActName("五周年签到");
        record.setIp(AccountExtService.instance.getUserIp(user.getId()));
        record.setDeviceId(user.getDeviceId());
        record.setPackageActivityId(conf.id());
        createPaymentRecord(record);
        ViewPaymentResult paymentResult = buildPaymentResult(user, record);
        paymentResult.rewards.addAll(RewardUtil.toList(rewards));
        Mails.sendPaymentRecordMail(PaymentType.fifthAnniversaryBp, record, "");
        CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
        CommonResponse.getUpdate(user.getId()).viewSignBattlePassPayment = PaymentService.instance.createSignBattlePassPaymentView(user);
        return paymentResult;
    }

    private ViewPaymentResult buildNewLotteryResult(UserInfo user, PaymentRecord record) {
        ViewPaymentResult paymentResult = new ViewPaymentResult();
        paymentResult.createTime = record.getCreateTime();
        paymentResult.currencyAmount = record.getCurrencyAmmount();
        paymentResult.freeMojo = record.getFreeMojo();
        paymentResult.gameOrderId = record.getGameOrderId();
        paymentResult.gid = record.getGid();
        paymentResult.level = user.getLevel();
        paymentResult.cityLevel = CityService.instance.getCityLevel(user.getId());
        paymentResult.mojo = record.getMojo();
        paymentResult.paymentChannel = record.getPaymentChannel();

        List<Reward> rewards = Lists.newArrayList();
        if (record.getLuckyCoins() + record.getFreeLuckyCoins() > 0) {
            NewLotteryActivityConf activityConf = NewLotteryActivityManager.instance.getRecentConf();
            Assertion.isTrue(activityConf != null, RPCErrorType.ErrorActivityEnded, "NewLottery activity closed");
            rewards.add(new Reward(activityConf.getCostGid(), record.getLuckyCoins() + record.getFreeLuckyCoins()));
        }
        if (record.getPackageRewards() != null) {
            rewards.addAll(record.getPackageRewards());
        }
        rewards = RewardUtil.combine(rewards);
        paymentResult.rewards = RewardUtil.toList(rewards);
        paymentResult.serverId = ConstantConfig.server_id;
        paymentResult.sourceOrderId = record.getSourceOrderId();
        paymentResult.totalFreeMojo = user.getFreeMojo();
        paymentResult.totalMojo = user.getMojo();
        paymentResult.userChannel = user.getRegisterChannel();
        paymentResult.userId = user.getId();
        paymentResult.userName = user.getName();
        paymentResult.redeem = record.isRedeemOrder();
        paymentResult.itemMojo = record.getItemMojo();
        paymentResult.countryCode = user.getCountryCode();
        paymentResult.recordAOZCoin = record.getAozCoins();
        paymentResult.recordFreeAOZCoin = record.getFreeAOZCoin();
        paymentResult.recordGmAOZCoin = record.getGmAOZCoin();
        paymentResult.userAOZCoin = user.getAozCoin();
        paymentResult.userFreeAOZCoin = user.getFreeAozCoin();
        paymentResult.userGmAOZCoin = user.getGmAozCoin();
        paymentResult.currencyAmountNew = record.getCurrencyAmmountNew();
        if (!Strings.isNullOrEmpty(record.getSource())) {
            if (AOZCoinPayService.isAOZPay(record.getSource())) {
                paymentResult.source = record.getSource();
            }
        }
        return paymentResult;
    }
    
    private ViewPaymentResult buildPaymentResult(UserInfo user, PaymentRecord record) {
        ViewPaymentResult paymentResult = new ViewPaymentResult();
        paymentResult.createTime = record.getCreateTime();
        paymentResult.currencyAmount = record.getCurrencyAmmount();
        paymentResult.freeMojo = record.getFreeMojo();
        paymentResult.gameOrderId = record.getGameOrderId();
        paymentResult.gid = record.getGid();
        paymentResult.level = user.getLevel();
        paymentResult.cityLevel = CityService.instance.getCityLevel(user.getId());
        paymentResult.mojo = record.getMojo();
        paymentResult.paymentChannel = record.getPaymentChannel();

        List<Reward> rewards = Lists.newArrayList();
        if (record.getFreeMojo() + record.getMojo() > 0) {
            rewards.add(new Reward(GlobalType.mojo.id(), record.getFreeMojo() + record.getMojo()));
        }
        if (record.getPackageRewards() != null) {
            rewards.addAll(record.getPackageRewards());
        }
        rewards = RewardUtil.combine(rewards);
        paymentResult.rewards = RewardUtil.toList(rewards);
        paymentResult.serverId = ConstantConfig.server_id;
        paymentResult.sourceOrderId = record.getSourceOrderId();
        paymentResult.totalFreeMojo = user.getFreeMojo();
        paymentResult.totalMojo = user.getMojo();
        paymentResult.userChannel = user.getRegisterChannel();
        paymentResult.userId = user.getId();
        paymentResult.userName = user.getName();
        paymentResult.redeem = record.isRedeemOrder();
        paymentResult.itemMojo = record.getItemMojo();
        paymentResult.countryCode = user.getCountryCode();
        paymentResult.recordAOZCoin = record.getAozCoins();
        paymentResult.recordFreeAOZCoin = record.getFreeAOZCoin();
        paymentResult.recordGmAOZCoin = record.getGmAOZCoin();
        paymentResult.userAOZCoin = user.getAozCoin();
        paymentResult.userFreeAOZCoin = user.getFreeAozCoin();
        paymentResult.userGmAOZCoin = user.getGmAozCoin();
        paymentResult.displayCurrency = record.getDisplayCurrency();
        paymentResult.currencyAmountNew = record.getCurrencyAmmountNew();
        paymentResult.displayCurrencyType = record.getLocalCurrencyType();
        paymentResult.displayCurrencyAmount = record.getLocalCurrencyAmount();
        if (!Strings.isNullOrEmpty(record.getSource())) {
            if (AOZCoinPayService.isAOZPay(record.getSource()) || PaymentConfManager.instance.isWebPay(record.getSource())) {
                paymentResult.source = record.getSource();
            }
        }
        return paymentResult;
    }

    public PaymentRecord buildCommonPaymentRecord(PaymentOrder order) {
        return buildCommonPaymentRecord(order, null);
    }

    private PaymentRecord buildCommonPaymentRecord(PaymentOrder order, String resolvedChannel) {
        PaymentRecord record = new PaymentRecord();
        PaymentConf conf = PaymentConfManager.instance.getPaymentConf(order.getConfKey());
        record.setGameOrderId(order.getOrderId());
        record.setCreateTime(Time.nowLong());
        record.setSource(order.getSource());
        record.setPaymentChannel(conf.getPaymentChannel());
        record.setSourceOrderId(order.getSourceOrderId());
//        record.setCurrencyAmmount(conf.getPrice(), AOZCoinPayService.isAOZPay(order.getSource()));
        {
            float usd = conf.getPrice();
            if (AOZCoinPayService.isAOZPay(order.getSource()) || PaymentConfManager.instance.isWebPay(order.getSource())) {
                record.setCurrencyAmmount(0);
                record.setCurrencyAmmountNew(usd);
            } else {
                record.setCurrencyAmmount(usd);
                record.setCurrencyAmmountNew(0);
            }
            PaymentType type = PaymentConfManager.instance.getPaymentType(order.getConfKey());
            if (type == PaymentType.aozCoin || type == PaymentType.aozCoinEx || type == PaymentType.webPay) {
                record.setCurrencyAmmount(usd);
                record.setCurrencyAmmountNew(usd);
            }
            if (order.getRecordAmount() != null && order.getRecordAmount() > 0) {
                record.setCurrencyAmmount(order.getRecordAmount().floatValue());
                record.setCurrencyAmmountNew(order.getRecordAmount().floatValue());
            }
        }
        record.setUserId(order.getUserId());
        record.setGid(order.getGid());
        record.setOrderCreateTime(order.getCreateTime());
        record.setServerId(ConstantConfig.server_id);
        record.setRedeemOrder(order.isRedeemOrder());
        record.setType(conf.getType());
        record.setCityLevel(CityService.instance.getCityLevel(order.getUserId()));
        UserInfo user = AccountService.instance.getUserInfo(order.getUserId());
        //添加cn服渠道支持
        if (resolvedChannel != null) {
            record.setPaymentChannel(resolvedChannel);
        } else if (ChannelUtil.isMaJiaChannel(order.getPaymentChannel())) {
            record.setPaymentChannel(user.getLoginChannel());
        }
        record.setUserLevel(user.getLevel());
        record.setDisplayCurrency(order.getDisplayCurrency());
        record.setLocalCurrencyType(order.getLocalCurrencyType());
        record.setLocalCurrencyAmount(order.getLocalCurrencyAmount());

        int aozCoinChange = user.getAozCoin()- order.getOldAOZCoinMap().get(GlobalType.aozCoin);
        int freeAozCoinChange = user.getFreeAozCoin() - order.getOldAOZCoinMap().get(GlobalType.freeAozCoin);
        int gmAozCoinChange = user.getGmAozCoin() - order.getOldAOZCoinMap().get(GlobalType.gmAozCoin);
        record.setAozCoins(aozCoinChange);
        record.setFreeAOZCoin(freeAozCoinChange);
        record.setGmAOZCoin(gmAozCoinChange);

        addUserAOZCoinLog(user, record.getGameOrderId(), order.getOldAOZCoinMap());
        
        return record;
    }

    private ViewPaymentResult payVnUpayMojoSuccess(PaymentOrder order, int vnAmount) {
        UserInfo user = AccountService.instance.getUserInfo(order.getUserId());

        //TODO:确认是不是需要也转成美元
        double exchangedMojo = vnAmount / GlobalConf.instance.getVnUPayExcahangeRate();
        //兑换金额向下取整
        RewardService.getInstance().giveReward(user, GlobalType.mojo.id(), (int) exchangedMojo);

        PaymentRecord record = buildVnUpayCommonPaymentRecord(order);
        record.setMojo((int) exchangedMojo);

        //充值记录里面记录的数额是越南的货币金额
        record.setActName("越南卡充");
        record.setIp(AccountExtService.instance.getUserIp(user.getId()));
        record.setDeviceId(user.getDeviceId());

        createPaymentRecord(record);
        ContinuePayService.instance.recordPay(record);
        UserDiligenceService.instance.record(user.getId(), DiligenceType.PayGetMojo, (int) exchangedMojo);

        Mails.sendPaymentRecordMail(PaymentType.mojo, record, "");

        InviteService.instance.paymentSuccess(user.getId(), record.getMojo() + record.getFreeMojo());
        ViewPaymentResult paymentResult = buildPaymentResult(user, record);
        UserPromoteTaskActivityManager.instance.addUserPromoteTaskActivityScore(user, UserPromoteActiveTaskType.buyMojo, paymentResult.mojo + paymentResult.freeMojo);
        AllianceBountyActivityManager.instance.recordBounty(user.getId(), GameEnums.allianceBountyTaskType.purchasePack.id(), paymentResult.mojo);
        EmergencyTrainingActivityService.instance.recordTask(user.getId(), GameEnums.EmergencyTrainingTaskType.purchasePack, paymentResult.mojo);
        ConnectLineActivityService.instance.recordTaskProgress(paymentResult.userId, TaskTypeEnum.PURCHASE_PACK.id(), paymentResult.mojo);
        BuildActivityService.instance.recordTask(paymentResult.userId, TaskTypeEnum.PURCHASE_PACK, paymentResult.mojo);
        UserRealmTaskService.instance.recordLog(paymentResult.userId, RealmTaskType.PurchasePack, paymentResult.mojo);
        MonopolyService.instance.recordTask(paymentResult.userId, TaskTypeEnum.PURCHASE_PACK, paymentResult.mojo);
        UraniumWishCardActivityService.instance.recordTask(paymentResult.userId, TaskTypeEnum.PURCHASE_PACK, paymentResult.mojo);
        ExpeditionWarPrepareService.instance.recordPrepareTask(paymentResult.userId, TaskTypeEnum.PURCHASE_PACK, paymentResult.mojo);
        return paymentResult;
    }

    public PaymentRecord buildVnUpayCommonPaymentRecord(PaymentOrder order) {
        PaymentRecord record = new PaymentRecord();
        record.setGameOrderId(order.getOrderId());
        record.setCreateTime(Time.nowLong());
        record.setSource(order.getSource());
        record.setPaymentChannel(order.getPaymentChannel());
        record.setSourceOrderId(order.getSourceOrderId());
        record.setCurrencyAmmount(order.getAmmount());
        record.setUserId(order.getUserId());
        record.setGid(order.getGid());
        record.setOrderCreateTime(order.getCreateTime());
        record.setServerId(ConstantConfig.server_id);
        record.setRedeemOrder(order.isRedeemOrder());
        record.setType(PaymentType.vn_upay_mojo.id());
        record.setCityLevel(CityService.instance.getCityLevel(order.getUserId()));
        UserInfo user = AccountService.instance.getUserInfo(order.getUserId());
        record.setUserLevel(user.getLevel());
        return record;
    }
    
    private RPCPaymentReceipt.Response giftCardPayment(RPCPaymentReceipt.Request request) {
        RPCPaymentReceipt.Response resp = new RPCPaymentReceipt.Response();
        ViewReceiptResult result = new ViewReceiptResult();
        resp.result = result;
        long userId = request.uid;
        String source = request.source;
        String gameOrderId = request.receipt;
        PaymentOrder order = PaymentService.instance.findPaymentOrder(gameOrderId);
        if (order == null) {
            result.status = 0;
            return resp;
        }
        String sourceOrderId = source + "_" + gameOrderId;
        if (PaymentService.instance.isPaymentExist(source, sourceOrderId)) {
            result.status = 4; // 重复订单
            return resp;
        }
        
        Assertion.isTrue(order.getUserId()==userId, RPCErrorType.ErrorDataError,"Invalid card order owner");
        result.gameOrderId = gameOrderId;
        result.sourceOrderId = sourceOrderId;
        PaymentConf conf = PaymentConfManager.instance.getPaymentConf(order.getConfKey());
        result.itemId = conf.getProductId();
        result.status = 3;
        return resp;
    }

    public <T extends BaseResponseMessage> T callPaymentServer(BaseRequestMessage request, Class<T> responseClass) {
        com.camelgames.PaymentDelivery.requireExternal();
        T result = GameUtility.call(ConstantConfig.payment_server_url, request, responseClass);
        return result;
    }

    private <T extends BaseResponseMessage> T callOnestorePaymentServer(BaseRequestMessage request, Class<T> responseClass) {
        T result = GameUtility.call(ConstantConfig.onestore_payment_server_url, request, responseClass);
        return result;
    }

    public int paymentServerLog(ViewPaymentResult paymentResult) {
        com.camelgames.PaymentDelivery.requireExternal();
        Assertion.notNull(paymentResult,RPCErrorType.ErrorDataError,"Missing payment result");
        if (paymentResult.verifyFundOnly==null) {
            paymentResult.verifyFundOnly=false;
            paymentResult.purchaseKind=Integer.valueOf(-1).equals(paymentResult.freeMojo) ? "store-test" : "store";
        }
        RPCPaymentAddPaymentResult.Request request = new RPCPaymentAddPaymentResult.Request();
        request.paymentVersion = RPCPaymentAddPaymentResult.VERSION;
        request.probe=true;
        RPCPaymentAddPaymentResult.Response ready = callPaymentServer(request, RPCPaymentAddPaymentResult.Response.class);
        requireCompatible(ready,RPCPaymentAddPaymentResult.READY);
        request.probe=false;
        request.paymentResult = paymentResult;
        RPCPaymentAddPaymentResult.Response result = callPaymentServer(request, RPCPaymentAddPaymentResult.Response.class);
        requireCompatible(result,1);
        return result.status;
    }

    private void requireCompatible(RPCPaymentAddPaymentResult.Response response,int expected) {
        Assertion.isTrue(response != null && response.success && Integer.valueOf(expected).equals(response.status)
                && Integer.valueOf(RPCPaymentAddPaymentResult.VERSION).equals(response.paymentVersion),
                RPCErrorType.ErrorDataError, "Payment protocol or confirmation mismatch");
    }

    public void reserveChannel(PaymentOrder order,String source,String receipt) {
        Assertion.isTrue(order != null && order.getStatus()==0 && StringUtils.isNotBlank(source)
                && StringUtils.isNotBlank(receipt) && receipt.equals(receipt.trim()) && source.equals(source.trim()),
                RPCErrorType.ErrorDataError,"Unverified channel receipt");
        com.camelgames.doomsdayserver.gameplay13885.OpeningEventLedger.transaction(order.getUserId()).update(
                "INSERT INTO opening_channel_receipt(source_order,source,order_pk) VALUES(?,?,?)",
                new Object[]{receipt,source,order.getId()});
    }

    public boolean confirmedLocally(PaymentOrder order) {
        return getDbTool().getJdbcTemplate().queryForInt(
                "SELECT COUNT(*) FROM payment_record WHERE user_id=? AND gid=? AND BINARY game_order_id=BINARY ?"
                + " AND BINARY source=BINARY ? AND BINARY source_order_id=BINARY ?",
                new Object[]{order.getUserId(),order.getGid(),order.getOrderId(),order.getSource(),order.getSourceOrderId()})==1;
    }

    /** Caller-supplied order numbers can veto a mismatch but never identify a purchase. */
    public PaymentOrder verifiedOrder(UserInfo user, ViewReceiptResult verified, String supplied) {
        return verifiedOrder(user, verified, supplied, null);
    }

    private PaymentOrder verifiedOrder(UserInfo user, ViewReceiptResult verified, String supplied, String[] resolvedFundChannel) {
        if (verified == null || StringUtils.isBlank(verified.sourceOrderId) || StringUtils.isBlank(verified.itemId)
                || (verified.status != 1 && verified.status != 2 && verified.status != 3)) return null;
        boolean byId = !StringUtils.isBlank(verified.gameOrderId);
        boolean byUuid = !StringUtils.isBlank(verified.appAccountToken);
        if (!byId && !byUuid) return null;
        com.camelgames.doomsdayserver.gameplay13885.OpeningEventLedger.transaction(user.getId());
        String column = byId ? "order_id" : "game_uuid";
        List<PaymentOrder> matches = getDbTool().queryList("SELECT * FROM payment_order WHERE " + column + "=? FOR UPDATE",
                PaymentOrder.class, new Object[]{byId ? verified.gameOrderId : verified.appAccountToken});
        if (matches.size() != 1) return null;
        PaymentOrder order = matches.get(0);
        if (order.getUserId() != user.getId() || StringUtils.isBlank(order.getOrderId())
                || (byId && !verified.gameOrderId.equals(order.getOrderId()))
                || (byUuid && !verified.appAccountToken.equals(order.getGameUUID()))
                || (!StringUtils.isBlank(supplied) && !supplied.equals(order.getOrderId()))) return null;
        PaymentConf product = PaymentConfManager.instance.getPaymentConf(order.getConfKey());
        if (product == null || product.getGid() != order.getGid() || !verified.itemId.equals(product.getProductId())) return null;
        if (order.getPaymentType() == PaymentType.fund && order.getStatus()==0) {
            if (verified.purchaseTime != null && verified.purchaseTime > 0 && verified.purchaseTime < order.getCreateTime()) return null;
            String recordChannel = OpenFundActivityService.resolveRecordChannel(user, order);
            if (recordChannel == null || !OpenFundActivityService.instance.matchesOrder(user, order, recordChannel)) return null;
            if (resolvedFundChannel != null) resolvedFundChannel[0] = recordChannel;
        }
        return order;
    }

    // result = 2 代表失败但客户端会consume这个支付，不会重发， result = 1代表支付成功，并consume支付， result
    // =0 代表支付失败，客户端不会consume支付，后面会重发
    // source=giftcard 福利卡绑定用户
    public Response pay3PartyReceipt(UserInfo user, String source, String receipt, String gameOrderId, String iosTransactionId) {
        com.camelgames.PaymentDelivery.requireSource(source);
        if (com.camelgames.doomsdayserver.gameplay13885.SandboxPayment13885Service.SANDBOX_SOURCE.equals(source)) {
            Assertion.isTrue(com.camelgames.doomsdayserver.gameplay13885.SandboxPayment13885Service.isEnabled(),
                    RPCErrorType.ErrorDataError, "Sandbox unavailable");
        }
        Assertion.isFalse(PaymentConfManager.instance.isWebPay(source), RPCErrorType.ErrorDataError, "user {} pay web conf error", user.getId());
        Map<GlobalType, Integer> aozCoinMap = user.getAOZCoinMap();
        if (source.equals("appgallery")) {
            boolean checkSucc = HuaWeiPayService.doCheck(user, receipt);
            if (!checkSucc) {
                LoggerService.payError("payment receipt ProductId not match. user_id {} gameorder {}", user.getId(), gameOrderId);
                RPCPay3PartyReceipt.Response response = new RPCPay3PartyReceipt.Response();
                response.status = 0;
                return response;
            }
        }
        if (source.equals("google")) {
            Map m = JsonUtils.fromStringToMap(receipt);
            String originalJson = m.get("d_rep").toString();
            /*
             * 支付服务器有单独的校验，而且要支持多个google包的代码比较复杂，在游戏服把这个日志去掉
            String signature = m.get("d_sig").toString();
            LoggerService.payError("google checkout verify! result=" + verifyGooglePurchase(originalJson, signature) + ", signature=" + signature
                    + ", orginalJson=" + originalJson);
                    */
            receipt = Base64.encodeWebSafe(receipt.getBytes(StandardCharsets.UTF_8), true);

            try {
                Map checkoutMap = JsonUtils.fromStringToMap(originalJson);
                if (checkoutMap.containsKey("developerPayload") && checkoutMap.get("developerPayload") != null) {
                    String productId = (String) JsonUtils.fromStringToMap(originalJson).get("productId");
                    if (!checkGooglePaymentPackageProductId(user.getId(), productId, gameOrderId)) {
                        RPCPay3PartyReceipt.Response response = new RPCPay3PartyReceipt.Response();
                        response.status = 0;
                        response.productId = productId;
                        return response;
                    }
                } else {
                    LoggerService.payError("find google bill 3.0 pay record!user={}, source={}, receipt={}, gameOrderId={}", user.getId(), source, receipt,
                            gameOrderId);
                    gameOrderId = null; //对于google bill 3.0的支付返回数据，没有developerPayload, 这个gameOrderId不需要设置
                }
            } catch (Exception e) {
                LoggerService.error("check google payment package product error. receipt:" + receipt, e);
            }
        } else if (source.equals("onestore")) {
            //数据中包含 purchaseId/productId/orderId 3个字段
            Map m = JsonUtils.fromStringToMap(receipt);

            String productId = m.get("productId").toString();
            String developerPayload = m.get("developerPayload").toString();
            try {//后面onestore的服务器同时校验purchaseId和productId两个参数是否匹配，所以黑客无法通过伪造receipt的数据来进行攻击
                if (!checkGooglePaymentPackageProductId(user.getId(), productId, developerPayload)) {
                    RPCPay3PartyReceipt.Response response = new RPCPay3PartyReceipt.Response();
                    response.status = 0;
                    response.productId = productId;
                    response.receipt = receipt;
                    return response;
                }
            } catch (Exception e) {
                LoggerService.error("check onestore payment package product error. receipt:" + receipt, e);
            }
        }
        if (source.equals("app_store")) {
            gameOrderId = null; // ios的这个不靠谱
        }
        if (source.equals("taiqi") || source.equals("cnalipay") || source.equals("wxpay")) {
            throw RPCExceptions.error(RPCErrorType.ErrorDropRequest);
        }
        RPCPaymentReceipt.Request receiptRequest = new RPCPaymentReceipt.Request();
        receiptRequest.receipt = receipt;
        receiptRequest.paymentVersion = RPCPaymentReceipt.VERSION;
        receiptRequest.probe=false;
        receiptRequest.source = source;
        receiptRequest.uid = user.getId();
        receiptRequest.channel = user.getLoginChannel();

        RPCPaymentReceipt.Response receiptResult = null;
        if (source.equals("onestore")) {
            receiptResult = verifiedChannelRequest(receiptRequest,true);
            requireReceiptVersion(receiptResult);
        } else if (com.camelgames.doomsdayserver.gameplay13885.SandboxPayment13885Service.SANDBOX_SOURCE.equals(source)) {
            if (StringUtil.isNullOrTrimEmpty(receiptRequest.receipt)) {
                receiptRequest.receipt = gameOrderId;
            }
            RPCPay3PartyReceipt.Response sandboxResp = com.camelgames.doomsdayserver.gameplay13885.SandboxPayment13885Service.instance
                    .tryFulfill13885SandboxOrder(user, gameOrderId);
            if (sandboxResp != null) {
                return sandboxResp;
            }
            receiptResult = com.camelgames.doomsdayserver.gameplay13885.SandboxPayment13885Service.instance
                    .buildLegacySandboxReceipt(user, gameOrderId);
        } else if (source.equals("giftcard")) {
            if (StringUtil.isNullOrTrimEmpty(receiptRequest.receipt)) {
                receiptRequest.receipt = gameOrderId;
            }
            receiptResult = giftCardPayment(receiptRequest);
        } else if (AOZCoinPayService.isAOZPay(source)) {
            if (StringUtil.isNullOrTrimEmpty(receiptRequest.receipt)) {
                receiptRequest.receipt = gameOrderId;
            }
            receiptResult = aozCoinPayment(receiptRequest);
        } else {
            if (source.equals("app_store")) {
                receiptRequest.iosTransactionId = iosTransactionId;
                if (ChannelUtil.isCNIOSClient(user.getLoginChannel())) {
                    receiptRequest.iosType = 2;
                } else if (ChannelUtil.isVNIOSChannel(user.getLoginChannel())) {
                    receiptRequest.iosType = 3;
                } else {
                    receiptRequest.iosType = 1;
                }
            }
            receiptResult = verifiedChannelRequest(receiptRequest,false);
            requireReceiptVersion(receiptResult);
        }
        LoggerService.payError("payment receipt return result! userId=" + user.getId() + ", result=" + receiptResult);
        if (source.startsWith("amazon")) {
            if (!checkGooglePaymentPackageProductId(user.getId(), receiptResult.result.itemId, gameOrderId)) {
                RPCPay3PartyReceipt.Response response = new RPCPay3PartyReceipt.Response();
                response.status = 0;
                response.productId = receiptResult.result.itemId;
                return response;
            }

        }

        RPCPay3PartyReceipt.Response response = processReceiptResult(user, source, receipt, receiptResult, gameOrderId, aozCoinMap, null);
        if ("giftcard".equals(source) || AOZCoinPayService.isAOZPay(source)) {
            Assertion.isTrue(response.status==1,RPCErrorType.ErrorDataError,"Unconfirmed local purchase");
        }
        if (source.equals("onestore")) {
            response.receipt = receipt;
        }
        if (receiptResult.result.alreadyConsume != null) {
            response.alreadyConsume = receiptResult.result.alreadyConsume;
        }
        return response;
    }
    
    private RPCPaymentReceipt.Response verifiedChannelRequest(RPCPaymentReceipt.Request body,boolean onestore) {
        com.camelgames.PaymentDelivery.requireExternal();
        RPCPaymentReceipt.Request probe=new RPCPaymentReceipt.Request();
        probe.paymentVersion=RPCPaymentReceipt.VERSION;
        probe.probe=true;
        RPCPaymentReceipt.Response ready=onestore ? callOnestorePaymentServer(probe,RPCPaymentReceipt.Response.class)
                : callPaymentServer(probe,RPCPaymentReceipt.Response.class);
        Assertion.isTrue(ready!=null && ready.success && ready.result==null
                && Integer.valueOf(RPCPaymentReceipt.VERSION).equals(ready.paymentVersion)
                && Integer.valueOf(RPCPaymentReceipt.READY).equals(ready.probeStatus),
                RPCErrorType.ErrorDataError,"Unsupported payment receipt protocol");
        return onestore ? callOnestorePaymentServer(body,RPCPaymentReceipt.Response.class)
                : callPaymentServer(body,RPCPaymentReceipt.Response.class);
    }

    private void requireReceiptVersion(RPCPaymentReceipt.Response response) {
        Assertion.isTrue(response!=null && response.success && response.result!=null && response.probeStatus==null
                && Integer.valueOf(RPCPaymentReceipt.VERSION).equals(response.paymentVersion),
                RPCErrorType.ErrorDataError, "Unsupported payment receipt protocol");
    }

    private RPCPaymentReceipt.Response aozCoinPayment(RPCPaymentReceipt.Request request) {
        RPCPaymentReceipt.Response resp = new RPCPaymentReceipt.Response();
        ViewReceiptResult result = new ViewReceiptResult();
        resp.result = result;
        long userId = request.uid;
        String source = request.source;
        String gameOrderId = request.receipt;
        PaymentOrder order = PaymentService.instance.findPaymentOrder(gameOrderId);
        if (order == null) {
            result.status = 0;
            return resp;
        }

        PaymentConf conf = PaymentConfManager.instance.getPaymentConf(order.getConfKey());
        Assertion.isTrue(conf.getType() != PaymentType.aozCoin.id() && conf.getType() != PaymentType.aozCoinEx.id(),
                RPCErrorType.ErrorDataError, "user {} not allow use flame to pay flame package", userId);
        
        String sourceOrderId = source + "_" + gameOrderId;
        if (PaymentService.instance.isPaymentExist(source, sourceOrderId)) {
            result.status = 4; // 重复订单
            return resp;
        }

        Assertion.isTrue(order.getUserId()==userId, RPCErrorType.ErrorDataError,"Invalid token order owner");
        UserInfo user = AccountService.instance.getUserInfo(userId);
        result.coinBuy = user.getGmAozCoin()>0 ? AOZCoinBuyType.GmCoin : AOZCoinBuyType.CoinOrFreeCoin;
        result.status = user.getGmAozCoin()>0 ? 3 : 1;
        result.gameOrderId = gameOrderId;
        result.sourceOrderId = sourceOrderId;
        result.itemId = conf.getProductId();
        return resp;
    }

    public boolean checkGooglePaymentPackageProductId(long userId, String productId, String gameOrderId) {
        PaymentOrder order = null;
        if (gameOrderId != null) {
            order = PaymentService.instance.findPaymentOrder(gameOrderId);
            if (order != null) {
                if (order.getPaymentType() == PaymentType.mojo) {
                    MojoPaymentConf mojoConf = PaymentConfManager.instance.getMojoPaymentConf(order.getConfKey());
                    if (!StringUtils.equals(productId, mojoConf.getProductId())) {
                        LoggerService.payError("payment receipt ProductId not match. user_id {} gameorder {}   serverPId {} clientPId {} ", userId, gameOrderId,
                                mojoConf.getProductId(), productId);
                        return false;
                    } else {
                        LoggerService.payError("payment receipt ProductId matched. user_id {} gameorder {}   serverPId {} clientPId {} ", userId, gameOrderId,
                                mojoConf.getProductId(), productId);
                    }
                } else if (order.getPaymentType() == PaymentType.newLotteryTicket) {
                    NewLotteryTicketPaymentConf lotteryConf = PaymentConfManager.instance.getNewLotteryPaymentConf(order.getConfKey());
                    if (!StringUtils.equals(productId, lotteryConf.getProductId())) {
                        LoggerService.payError("payment receipt ProductId not match. user_id {} gameorder {}   serverPId {} clientPId {} ", userId, gameOrderId,
                                lotteryConf.getProductId(), productId);
                        return false;
                    }
                } else if (order.getPaymentType() == PaymentType.pack) {
                    PackagePaymentConf conf = PaymentConfManager.instance.getPackagePaymentConf(order.getConfKey());
                    if (!StringUtils.equals(productId, conf.getProductId())) {
                        LoggerService.payError("payment receipt ProductId not match. user_id {} gameorder {}   serverPId {} clientPId {} ", userId, gameOrderId,
                                conf.getProductId(), productId);
                        return false;
                    } else {
                        LoggerService.payError("payment receipt ProductId matched. user_id {} gameorder {}   serverPId {} clientPId {} ", userId, gameOrderId,
                                conf.getProductId(), productId);
                    }
                } else if (order.getPaymentType() == PaymentType.monthcard) {
                    if (!PaymentConfManager.instance.isValidMonthCardProductId(productId)) {
                        LoggerService.payError("payment receipt ProductId not match. user_id {} gameorder {}   clientPId {} ", userId, gameOrderId, productId);
                        return false;
                    }
                } else if (order.getPaymentType() == PaymentType.fund) {
                    PaymentConf fundProduct = PaymentConfManager.instance.getPaymentConf(order.getConfKey());
                    if (userId != order.getUserId() || fundProduct == null || !StringUtils.equals(fundProduct.getProductId(), productId)) {
                        LoggerService.payError("payment receipt ProductId not match. user_id {} gameorder {}   clientPId {} ", userId, gameOrderId, productId);
                        return false;
                    }
                } else if (order.getPaymentType() == PaymentType.custom) {
                    if (!OpenCustomActivityManager.instance.isValidOpenCustomProductId(productId, order.getGid())) {
                        LoggerService.payError("payment receipt ProductId not match. user_id {} gameorder {}   clientPId {} ", userId, gameOrderId, productId);
                        return false;
                    }
                } else if (order.getPaymentType() == PaymentType.weekcard) {
                    if (!PaymentConfManager.instance.isValidWeekCardProductId(productId)) {
                        LoggerService.payError("payment receipt ProductId not match. user_id {} gameorder {}   clientPId {} ", userId, gameOrderId, productId);
                        return false;
                    }
                } else if (order.getPaymentType() == PaymentType.titanActive) {
                    if (!PaymentConfManager.instance.isValidTitanActiveProductId(productId)) {
                        LoggerService.payError("payment receipt ProductId not match. user_id {} gameorder {}   clientPId {} ", userId, gameOrderId, productId);
                        return false;
                    }
                } else if (order.getPaymentType() == PaymentType.aozCoin) {
                    AOZCoinPaymentConf mojoConf = PaymentConfManager.instance.getAOZCoinConfByConfKey(order.getConfKey());
                    if (!StringUtils.equals(productId, mojoConf.getProductId())) {
                        LoggerService.payError("payment receipt ProductId not match. user_id {} gameorder {}   serverPId {} clientPId {} ", userId, gameOrderId, mojoConf.getProductId(), productId);
                        return false;
                    } else {
                        LoggerService.payError("payment receipt ProductId matched. user_id {} gameorder {}   serverPId {} clientPId {} ", userId, gameOrderId, mojoConf.getProductId(), productId);
                    }
                } else if (order.getPaymentType() == PaymentType.aozCoinEx) {
                    AOZCoinExPaymentConf conf = PaymentConfManager.instance.getAOZCoinExConfByConfKey(order.getConfKey());
                    if (!StringUtils.equals(productId, conf.getProductId())) {
                        LoggerService.payError("payment receipt ProductId not match. user_id {} gameorder {}   serverPId {} clientPId {} ", userId, gameOrderId, conf.getProductId(), productId);
                        return false;
                    } else {
                        LoggerService.payError("payment receipt ProductId matched. user_id {} gameorder {}   serverPId {} clientPId {} ", userId, gameOrderId, conf.getProductId(), productId);
                    }
                } else if (order.getPaymentType() == PaymentType.uraniumcard) {
                    if (!PaymentConfManager.instance.isValidUraniumCardProductId(productId)) {
                        LoggerService.payError("payment receipt ProductId not match. user_id {} gameorder {}   clientPId {} ", userId, gameOrderId, productId);
                        return false;
                    } 
                } else if (order.getPaymentType() == PaymentType.valleyWar) {
                    if (!PaymentConfManager.instance.isValidValleyWarPaymentProductId(productId)) {
                        LoggerService.payError("payment receipt ProductId not match. user_id {} gameorder {}   clientPId {} ", userId, gameOrderId, productId);
                        return false;
                    }
                }  else if (order.getPaymentType() == PaymentType.tkHuntTreasure) {
                    if (!PaymentConfManager.instance.isValidTkHuntTreasurePaymentProductId(productId)) {
                        LoggerService.payError("payment receipt ProductId not match. user_id {} gameorder {}   clientPId {} ", userId, gameOrderId, productId);
                        return false;
                    }
                } else if (order.getPaymentType() == PaymentType.groupPurchasingAlliance) {
                    if (!PaymentConfManager.instance.isValidGroupPurchasingAlliancePaymentProductId(productId)) {
                        LoggerService.payError("payment receipt ProductId not match. user_id {} gameorder {}   clientPId {} ", userId, gameOrderId, productId);
                        return false;
                    }
                } else if (order.getPaymentType() == PaymentType.groupPurchasingServer) {
                    if (!PaymentConfManager.instance.isValidGroupPurchasingServerPaymentProductId(productId)) {
                        LoggerService.payError("payment receipt ProductId not match. user_id {} gameorder {}   clientPId {} ", userId, gameOrderId, productId);
                        return false;
                    }
                } else if (order.getPaymentType() == PaymentType.catchFish) {
                    if (!PaymentConfManager.instance.isValidCatchFishPaymentProductId(productId)) {
                        LoggerService.payError("payment receipt ProductId not match. user_id {} gameorder {}   clientPId {} ", userId, gameOrderId, productId);
                        return false;
                    }
                } else if (order.getPaymentType() == PaymentType.catchFishFood) {
                    if (!PaymentConfManager.instance.isValidCatchFishFoodPaymentProductId(productId)) {
                        LoggerService.payError("payment receipt ProductId not match. user_id {} gameorder {}   clientPId {} ", userId, gameOrderId, productId);
                        return false;
                    }
                } else if (order.getPaymentType() == PaymentType.buildActivity) {
                    if (!PaymentConfManager.instance.isValidConstructPaymentProductId(productId)) {
                        LoggerService.payError("payment receipt ProductId not match. user_id {} gameorder {}   clientPId {} ", userId, gameOrderId, productId);
                        return false;
                    }
                } else if (order.getPaymentType() == PaymentType.stWarHospital) {
                    if (!PaymentConfManager.instance.isValidSTWarHospitalPaymentProductId(productId)) {
                        LoggerService.payError("payment receipt ProductId not match. user_id {} gameorder {}   clientPId {} ", userId, gameOrderId, productId);
                        return false;
                    }
                } else if (order.getPaymentType() == PaymentType.fourthAnniversaryBP) {
                    if (!PaymentConfManager.instance.isValidFourthAnniPaymentProductId(productId)) {
                        LoggerService.payError("payment receipt ProductId not match. user_id {} gameorder {}   clientPId {} ", userId, gameOrderId, productId);
                        return false;
                    }
                } else if (order.getPaymentType() == PaymentType.monopoly) {
                    if (!PaymentConfManager.instance.isValidMonopolyPaymentProductId(productId)) {
                        LoggerService.payError("payment receipt ProductId not match. user_id {} gameorder {}   clientPId {} ", userId, gameOrderId, productId);
                        return false;
                    }
                } else if (order.getPaymentType() == PaymentType.mainCityBP) {
                    if (!PaymentConfManager.instance.isValidMainCityBPPaymentProductId(productId)) {
                        LoggerService.payError("payment receipt ProductId not match. user_id {} gameorder {}   clientPId {} ", userId, gameOrderId, productId);
                        return false;
                    }
                } else if (order.getPaymentType() == PaymentType.collectHero) {
                    if (!PaymentConfManager.instance.isValidCollectHeroPaymentProductId(productId)) {
                        LoggerService.payError("payment receipt ProductId not match. user_id {} gameorder {}   clientPId {} ", userId, gameOrderId, productId);
                        return false;
                    }
                } else if (order.getPaymentType() == PaymentType.royalWar) {
                    if (!PaymentConfManager.instance.isValidRoyalWarPaymentProductId(productId)) {
                        LoggerService.payError("payment receipt ProductId not match. user_id {} gameorder {}   clientPId {} ", userId, gameOrderId, productId);
                        return false;
                    }
                } else if (order.getPaymentType() == PaymentType.inCityWar) {
                    if (!PaymentConfManager.instance.isValidInCityWarPaymentProductId(productId)) {
                        LoggerService.payError("payment receipt ProductId not match. user_id {} gameorder {}   clientPId {} ", userId, gameOrderId, productId);
                        return false;
                    }
                } else if (order.getPaymentType() == PaymentType.luckyDraw) {
                    if (!PaymentConfManager.instance.isValidLuckyDrawPaymentProductId(productId)) {
                        LoggerService.payError("payment receipt ProductId not match. user_id {} gameorder {}   clientPId {} ", userId, gameOrderId, productId);
                        return false;
                    }
                } else if (order.getPaymentType() == PaymentType.unrivaledTalent) {
                    if (!PaymentConfManager.instance.isValidUnrivaledTalentPaymentProductId(productId)) {
                        LoggerService.payError("payment receipt ProductId not match. user_id {} gameorder {}   clientPId {} ", userId, gameOrderId, productId);
                        return false;
                    }
                } else if (order.getPaymentType() == PaymentType.emergencyTraining) {
                    if (!PaymentConfManager.instance.isValidTrialPaymentProductId(productId)) {
                        LoggerService.payError("payment receipt ProductId not match. user_id {} gameorder {}   clientPId {} ", userId, gameOrderId, productId);
                        return false;
                    }
                } else if (order.getPaymentType() == PaymentType.uraniumWishCard) {
                    if (!PaymentConfManager.instance.isValidUraniumWishCardPaymentProductId(productId)) {
                        LoggerService.payError("payment receipt ProductId not match. user_id {} gameorder {}   clientPId {} ", userId, gameOrderId, productId);
                        return false;
                    }
                } else if (order.getPaymentType() == PaymentType.fifthAnniversaryGiveFlower) {
                    if (!PaymentConfManager.instance.isValidFifthAnniversaryGiveFlowerPaymentProductId(productId)) {
                        LoggerService.payError("payment receipt ProductId not match. user_id {} gameorder {}   clientPId {} ", userId, gameOrderId, productId);
                        return false;
                    }
                } else if (order.getPaymentType() == PaymentType.heroLottery) {
                    if (!PaymentConfManager.instance.isValidHeroLotteryPaymentProductId(productId)) {
                        LoggerService.payError("payment receipt ProductId not match. user_id {} gameorder {}   clientPId {} ", userId, gameOrderId, productId);
                        return false;
                    }
                } else if (order.getPaymentType() == PaymentType.fifthAnniversaryBp) {
                    if (!PaymentConfManager.instance.isValidSignBattlePassPaymentProductId(productId)) {
                        LoggerService.payError("payment receipt ProductId not match. user_id {} gameorder {}   clientPId {} ", userId, gameOrderId, productId);
                        return false;
                    }
                } else if (order.getPaymentType() == PaymentType.survivalWar) {
                    if (!PaymentConfManager.instance.isValidSurvivalWarPaymentProductId(productId)) {
                        LoggerService.payError("payment receipt ProductId not match. user_id {} gameorder {}   clientPId {} ", userId, gameOrderId, productId);
                        return false;
                    }
                } else if (order.getPaymentType() == PaymentType.unrivaledMonthly) {
                    if (!PaymentConfManager.instance.isValidUnrivaledMonthlyPaymentProductId(productId)) {
                        LoggerService.payError("payment receipt ProductId not match. user_id {} gameorder {}   clientPId {} ", userId, gameOrderId, productId);
                        return false;
                    }
                } else if (order.getPaymentType() == PaymentType.expeditionPrepare) {
                    if (!PaymentConfManager.instance.isValidExpeditionWarPreparePaymentProductId(productId)) {
                        LoggerService.payError("payment receipt ProductId not match. user_id {} gameorder {}   clientPId {} ", userId, gameOrderId, productId);
                        return false;
                    }
                }
                //                else if (order.getPaymentType() == PaymentType.customPack) {
                //                    if (!CustomPackActivityManager.instance.isValidCustomPackProductId(productId, order.getGid())) {
                //                        LoggerService.payError("payment receipt ProductId not match. user_id {} gameorder {}   clientPId {} ", userId, gameOrderId, productId);
                //                        return false;
                //                    }
                //                }
            }
        }
        return true;

    }

    private void createExceptionOrder(int type, long userId, String orderUser, String sourceOrderId, long purchaseTime) {
        PaymentExceptionOrder order = new PaymentExceptionOrder();
        order.setUserId(userId);
        order.setOrderUser(orderUser);
        order.setSourceOrderId(sourceOrderId);
        order.setTimestamp(Time.nowLong());
        order.setExceptionType(type);
        order.setPurchaseTime(purchaseTime);
        this.storageManager.create(order);
    }

    public Response processReceiptResult(UserInfo user, String source, String receipt, RPCPaymentReceipt.Response receiptResult, String gameOrderId, Map<GlobalType, Integer> oldAOZCoinMap, String invitationCode) {
        com.camelgames.PaymentDelivery.requireSource(source);
        RPCPay3PartyReceipt.Response response = new RPCPay3PartyReceipt.Response();
        Assertion.isTrue(!com.camelgames.doomsdayserver.gameplay13885.SandboxPayment13885Service.SANDBOX_SOURCE.equals(source)
                || com.camelgames.doomsdayserver.gameplay13885.SandboxPayment13885Service.isEnabled(),
                RPCErrorType.ErrorDataError, "Sandbox unavailable");
        if (receiptResult == null || receiptResult.result == null) {
            response.status = 0;
            return response;
        }
        int status = receiptResult.result.status;
        String productId = receiptResult.result.itemId;
        if (status == 12) {
            // 收到的订单是苹果的临时订单，可能是Ask-To-Buy功能等待正式支付完成的消息
            response.status = 3; // 订单还在等待正式回应
            return response;
        }
        if (status == 13) {
            response.status = 4; // 苹果支付收到了过期的订单信息
            response.productId = productId;
            return response;
        }
        String sourceOrderId = receiptResult.result.sourceOrderId;
        String kind = receiptResult.result.purchaseKind;
        if ("giftcard".equals(source)) kind="gift";
        else if ("sandbox_test".equals(source)) kind="local";
        else if (receiptResult.result.coinBuy==AOZCoinBuyType.GmCoin) kind="gm";
        else if (status!=2) kind=status==3 ? "store-test" : "store";
        boolean sandbox = "store-test".equals(kind) || "local".equals(kind) || "gift".equals(kind) || "gm".equals(kind);
        // 20:订单source_order_id已经被其他请求占用
        if (status == 20) { // 订单source_order_id已经被其他请求占用
            LoggerService.payError("payment user {} source {} sourceOrderId {} gameOrderId {} produceId {} sourceOrderId is busy", user.getId(), source, sourceOrderId, gameOrderId, productId);
            RewardLog rewardLog = new RewardLog(status, user.getLevel(), source, sourceOrderId, gameOrderId != null ? gameOrderId : "", productId);
            rewardLog.setLogName("busyTransactionID");
            RequestContext.addRewardLog(user.getId(), rewardLog);

            response.status = 9;
            response.productId = productId;
            return response;
        }

        Assertion.isTrue(status==1 || status==2 || status==3, RPCErrorType.ErrorDataError, "Receipt not approved");
        Assertion.isTrue(!StringUtils.isBlank(kind),RPCErrorType.ErrorDataError,"Missing receipt origin");

        if (!StringUtils.isEmpty(receiptResult.result.userIdSha256)) {
            try {
                String sha = HexUtil.toHexString(Coder.encryptSHA256(String.valueOf(user.getId()).getBytes(StandardCharsets.UTF_8)));
                if (!sha.equals(receiptResult.result.userIdSha256)) {
                    createExceptionOrder(0, user.getId(), receiptResult.result.userIdSha256, sourceOrderId, 0);
                    response.status = 0;
                    response.productId = productId;
                    return response;
                }
            } catch (Exception e) {
                response.status = 0;
                return response;
            }
        }

        String[] resolvedFundChannel = new String[1];
        PaymentOrder order = verifiedOrder(user, receiptResult.result, gameOrderId, resolvedFundChannel);
        Assertion.isTrue(order != null && !StringUtils.isBlank(source), RPCErrorType.ErrorDataError, "Receipt needs reconciliation");
        gameOrderId = order.getOrderId();
        if (order.getStatus()==2 || order.getStatus()==3 || order.getStatus()==-3) {
            Assertion.isTrue(source.equals(order.getSource()) && sourceOrderId.equals(order.getSourceOrderId())
                    && confirmedLocally(order),RPCErrorType.ErrorDataError,"Receipt conflict");
            if (!"sandbox_test".equals(source)) {
                ViewPaymentResult proof=new ViewPaymentResult();
                proof.userId=user.getId();
                proof.gid=order.getGid();
                proof.paymentChannel=order.getPaymentChannel();
                proof.sourceOrderId=sourceOrderId;
                proof.source=source;
                proof.gameOrderId=gameOrderId;
                proof.serverId=ConstantConfig.server_id;
                proof.purchaseKind=order.getStatus()==-3?"gm":order.getStatus()==2?"store":
                        "giftcard".equals(source)?"gift":"store-test";
                proof.freeMojo=order.getStatus()==-3?-3:order.getStatus()==2?0:"giftcard".equals(source)?-2:-1;
                proof.verifyFundOnly=true;
                paymentServerLog(proof);
            }
            response.status=1;
            response.gameOrderId=gameOrderId;
            response.gid=order.getGid();
            response.productId=productId;
            return response;
        }
        Assertion.isTrue(order.getStatus()==0 && !isPaymentExist(source,sourceOrderId),
                RPCErrorType.ErrorDataError, "Receipt already used");

        if (order != null) {
            if (SyncUserJailBreakLogToPaymentEvent.inJailBreak(user, sourceOrderId, order, receipt, productId, receiptResult.result.uuid)) {
                response.status = 999;
                return response;
            }
        }

        boolean duplicate = false;
        int duplicateConvertCoin = 0;
        if (order.getPaymentType() == PaymentType.pack) {
            PackagePaymentConf conf = PaymentConfManager.instance.getPackagePaymentConf(order.getConfKey());
            if (this.getPackagePaidCount(order.getUserId(), conf) > 0) {
                LoggerService.payError("order {} user_id {} duplication payment request user {}, source {}, receipt {}", gameOrderId, order.getUserId(),
                        user.getId(), source, receipt);
                duplicate = true;
                duplicateConvertCoin = AOZCoinPayService.getAOZCoinFromUsd(conf.getPrice());
            }
        } else if (order.getPaymentType() == PaymentType.handOfMidas1 || order.getPaymentType() == PaymentType.handOfMidas2) {
            if (this.getPaidCount(order.getUserId(), order.getGid(), Time.startOfDay(Time.nowLong())) > 0) {
                LoggerService.payError("order {} user_id {} duplication payment request user {}, source {}, receipt {}", gameOrderId, order.getUserId(),
                        user.getId(), source, receipt);
                duplicate = true;
                HandOfMidasConf conf = PaymentConfManager.instance.getHandOfMidasConfGidKeyMap().get(order.getGid());
                duplicateConvertCoin = AOZCoinPayService.getAOZCoinFromUsd(conf.getPrice());
            }
        } else if (order.getPaymentType() == PaymentType.groupPurchasingAlliance) {
            GroupPurchasingAct act = GroupPurchasingDataManager.instance.getCurAct();
            if (act != null) {
                GroupPurchasingUserScore score = GroupPurchasingService.instance.findUserScore(act.getActId(), user.getId());
                if (score != null && score.isAlliancePay()) {
                    LoggerService.payError("order {} user_id {} duplication payment request user {}, source {}, receipt {}", gameOrderId, order.getUserId(),
                            user.getId(), source, receipt);
                    GroupPurchasingAlliancePaymentConf payConf = PaymentConfManager.instance.getGroupPurchasingAlliancePaymentConf(order.getConfKey());
                    duplicate = true;
                    duplicateConvertCoin = AOZCoinPayService.getAOZCoinFromUsd(payConf.getPrice());
                }
            }
        } else if (order.getPaymentType() == PaymentType.groupPurchasingServer) {
            GroupPurchasingAct act = GroupPurchasingDataManager.instance.getCurAct();
            if (act != null) {
                GroupPurchasingUserScore score = GroupPurchasingService.instance.findUserScore(act.getActId(), user.getId());
                if (score != null && score.isServerPay()) {
                    LoggerService.payError("order {} user_id {} duplication payment request user {}, source {}, receipt {}", gameOrderId, order.getUserId(),
                            user.getId(), source, receipt);
                    GroupPurchasingServerPaymentConf payConf = PaymentConfManager.instance.getGroupPurchasingServerPaymentConf(order.getConfKey());
                    duplicate = true;
                    duplicateConvertCoin = AOZCoinPayService.getAOZCoinFromUsd(payConf.getPrice());
                }
            }
        } else if (order.getPaymentType() == PaymentType.tkHuntTreasure) {
            ThreeKingdomAct act = ThreeKingdomDataManager.instance.getCurAct();
            if (act != null) {
                TkHuntTreasureUser tkHuntTreasureUser = ThreeKingdomService.instance.findHuntTreasureUser(order.getUserId(), act.getActId());
                if (tkHuntTreasureUser != null && tkHuntTreasureUser.getBuiedNum() > 0) {
                    LoggerService.payError("order {} user_id {} duplication payment request user {}, source {}, receipt {}", gameOrderId, order.getUserId(), user.getId(), source, receipt);
                    TkHuntTreasurePaymentConf tkHuntTreasurePaymentConf = PaymentConfManager.instance.getTkHuntTreasurePaymentConf(order.getConfKey());
                    duplicate = true;
                    duplicateConvertCoin = AOZCoinPayService.getAOZCoinFromUsd(tkHuntTreasurePaymentConf.getPrice());
                }
            }
        }else if (order.getPaymentType() == PaymentType.cumuLoginForNu) {
            UserAcCumuLoginAct userAcCumuLoginAct = AcCumuLoginActivityService.instance.getUserActByUserId(order.getUserId());
            if (userAcCumuLoginAct!=null && userAcCumuLoginAct.getBuyStatus() >0) {
                LoggerService.payError("order {} user_id {} duplication payment request user {}, source {}, receipt {}", gameOrderId, order.getUserId(), user.getId(), source, receipt);

                AcCumuLoginPaymentConf conf = PaymentConfManager.instance.getAcCumuLoginPaymentConfMap().get(order.getConfKey());
                if(conf!=null){
                    duplicate = true;
                    duplicateConvertCoin = AOZCoinPayService.getAOZCoinFromUsd(conf.getPrice());
                }else {
                    LoggerService.debug("cumuloginForNewUser pay duplication, userId:{},gid:{} ", order.getUserId(), order.getGid());
                }
            }
        }else if(order.getPaymentType() == PaymentType.blackFridayCumuLogin){
            CumuLoginActivityConf cumuLoginActivityConf = CumuLoginActivityManager.instance.getCurrentActivity();
            if(cumuLoginActivityConf!=null) {
                UserCumuLoginAct userCumuLoginAct = CumuLoginActivityService.instance.getUserAct(order.getUserId(), cumuLoginActivityConf);
                if (userCumuLoginAct!=null && userCumuLoginAct.getBuyStatus() > 0) {
                    LoggerService.payError("order {} user_id {} duplication payment request user {}, source {}, receipt {}", gameOrderId, order.getUserId(), user.getId(), source, receipt);

                    CumuLoginPaymentConf conf = PaymentConfManager.instance.getCumuLoginPaymentConfMap().get(order.getConfKey());
                    if (conf != null) {
                        duplicate = true;
                        duplicateConvertCoin = AOZCoinPayService.getAOZCoinFromUsd(conf.getPrice());
                    } else {
                        LoggerService.debug("CumuLoginPayment pay duplication, userId:{},gid:{} ", order.getUserId(), order.getGid());
                    }
                }
            }
        }else if(order.getPaymentType() == PaymentType.blackFridayBigHit){
            BigHitActivityConf bigHitActivityConf = BigHitActivityManager.instance.getCurrentActivity();
            if(bigHitActivityConf!=null) {
                UserBigHitAct userBigHitAct = BigHitActivityService.instance.getUserAct(order.getUserId(), bigHitActivityConf);
                if (userBigHitAct!=null && userBigHitAct.getBuyStatus()>0) {
                    LoggerService.payError("order {} user_id {} duplication payment request user {}, source {}, receipt {}", gameOrderId, order.getUserId(), user.getId(), source, receipt);

                    BigHitPaymentConf conf = PaymentConfManager.instance.getBigHitPaymentConfMap().get(order.getConfKey());
                    if (conf != null) {
                        duplicate = true;
                        duplicateConvertCoin = AOZCoinPayService.getAOZCoinFromUsd(conf.getPrice());
                    } else {
                        LoggerService.debug("BigHitPayment pay duplication, userId:{},gid:{} ", order.getUserId(), order.getGid());
                    }
                }
            }
        } else if (order.getPaymentType() == PaymentType.catchFish) {
            CatchFishActivityConf actConf = CatchFishActivityManager.instance.getCurrentActConf();
            if (actConf != null) {
                UserCatchFishAct userAct = CatchFishActivityService.instance.getUserCatchFishAct(order.getUserId(), actConf.getBase().getId());
                if (userAct != null && userAct.getFishMapType() > 0) {
                    LoggerService.payError("order {} user_id {} duplication payment request user {}, source {}, receipt {}", gameOrderId, order.getUserId(), user.getId(), source, receipt);
                    CatchFishPayConf catchFishPayConf = PaymentConfManager.instance.getCatchFishPayConfMap().get(order.getConfKey());
                    duplicate = true;
                    duplicateConvertCoin = AOZCoinPayService.getAOZCoinFromUsd(catchFishPayConf.getPrice());
                }
            }
        } else if (order.getPaymentType() == PaymentType.fourthAnniversaryBP) {
            FourthAnniversaryBpConf actConf = FourthAnniversaryBpActivityManager.instance.getCurrentActConf();
            if (actConf != null) {
                UserFourthAnniversaryBpAct userAct = FourthAnniversaryBpActivityService.instance.getUserForthAnniversaryBpAct(order.getUserId(), actConf.id());
                if (userAct != null && userAct.isUnlockSenior()) {
                    LoggerService.payError("order {} user_id {} duplication payment request user {}, source {}, receipt {}", gameOrderId, order.getUserId(), user.getId(), source, receipt);
                    FourthAnniversaryBpPayConf bpPayConf = PaymentConfManager.instance.getFourthAnniversaryBpPayConfMap().get(order.getConfKey());
                    duplicate = true;
                    duplicateConvertCoin = AOZCoinPayService.getAOZCoinFromUsd(bpPayConf.getPrice());
                }
            }
        } else if (order.getPaymentType() == PaymentType.mainCityBP) {
            MainCityBPActivityConf actConf = MainCityBPActivityManager.instance.getCurrentActivityConf();
            if (actConf != null) {
                UserMainCityBPActInfo userInfo = MainCityBPActivityService.instance.findActInfo(user.getId());
                if (userInfo != null && userInfo.isPaid()) {
                    LoggerService.payError("order {} user_id {} duplication payment request user {}, source {}, receipt {}", gameOrderId, order.getUserId(), user.getId(), source, receipt);
                    MainCityBPPayConf bpPayConf = PaymentConfManager.instance.getMainCityBPPayConfMap().get(order.getConfKey());
                    if (bpPayConf != null) {
                        duplicate = true;
                        duplicateConvertCoin = AOZCoinPayService.getAOZCoinFromUsd(bpPayConf.getPrice());
                    } else {
                        LoggerService.debug("MainCityBP pay duplication, userId: {}, gid: {}, confKey: {} ", order.getUserId(), order.getGid(), order.getConfKey());
                    }
                }
            }
        } else if (order.getPaymentType() == PaymentType.fund) {
            PaymentConf product = PaymentConfManager.instance.getPaymentConf(order.getConfKey());
            Assertion.isTrue(product != null && !StringUtils.isEmpty(productId) && productId.equals(product.getProductId())
                    && order.getGid() == product.getGid(), RPCErrorType.ErrorDataError, "Wrong fund product");
            if (order.getStatus() == 2 || order.getStatus() == 3 || order.getStatus() == -3) {
                response.status = 4;
                return response;
            }
        } else if (order.getPaymentType() == PaymentType.uraniumWishCard) {
            UraniumWishCardActivityConf activityConf = UraniumWishCardActivityManager.instance.getCurrentConf();
            if (activityConf != null) {
                UserUraniumWishCard userWishCar = UraniumWishCardActivityService.instance.getUserUraniumWishCard(order.getUserId(), activityConf.id());
                if (userWishCar != null && userWishCar.isPaid()) {
                    LoggerService.payError("order {} user_id {} duplication payment request user {}, source {}, receipt {}", gameOrderId, order.getUserId(), user.getId(), source, receipt);
                    UraniumWishCardPayConf catchFishPayConf = PaymentConfManager.instance.getUraniumWishCardPayConfMap().get(order.getConfKey());
                    duplicate = true;
                    duplicateConvertCoin = AOZCoinPayService.getAOZCoinFromUsd(catchFishPayConf.getPrice());
                }
            }
        } else if (order.getPaymentType() == PaymentType.fifthAnniversaryBp) {
            FifthAnniversaryBpConf activityConf = FifthAnniversaryBpActivityManager.instance.getCurrentActConf();
            if (activityConf != null) {
                UserFifthAnniversaryBpAct userActivity = FifthAnniversaryBpActivityService.instance.getUserFifthAnniversaryBpAct(order.getUserId(), activityConf);
                if (userActivity != null && userActivity.isUnlockPayment()) {
                    LoggerService.payError("order {} user_id {} duplication payment request user {}, source {}, receipt {}", gameOrderId, order.getUserId(), user.getId(), source, receipt);
                    SignBattlePassPayConf payConf = PaymentConfManager.instance.getSignBattlePassPayConfMap().get(order.getConfKey());
                    duplicate = true;
                    duplicateConvertCoin = AOZCoinPayService.getAOZCoinFromUsd(payConf.getPrice());
                }
            }
        }
        if (receiptResult.result.purchaseTime != null && receiptResult.result.purchaseTime > 0 && order.getCreateTime() > receiptResult.result.purchaseTime) {
            createExceptionOrder(1, user.getId(), null, sourceOrderId, receiptResult.result.purchaseTime);
            if (ValveManager.instance.isCheckPurchaseTime()) {
                response.status = 4;
                response.productId = productId;
                return response;
            }
        }

        String fundRecordChannel = resolvedFundChannel[0];
        if (order.getPaymentType() == PaymentType.fund) {
            Assertion.isTrue(OpenFundActivityService.matchesFundChannel(order.getGid(), order.getPaymentChannel(), fundRecordChannel),
                    RPCErrorType.ErrorDataError, "Invalid fund channel");
        }
        reserveChannel(order,source,sourceOrderId);
        if (order.getPaymentType() == PaymentType.fund) {
            OpenFundActivityService.instance.reserveReceipt(user,order,source,sourceOrderId,kind,fundRecordChannel);
        }
        if ("giftcard".equals(source)) {
            UserBindGiftcardService.instance.debit(order,AccountExtService.instance.findUserInfoExt(user.getId()).getCurrentDeviceId());
        } else if (AOZCoinPayService.isAOZPay(source)) {
            // A second JVM may have spent this user's tokens since loading UserInfo.
            Map balances=getDbTool().getJdbcTemplate().queryForMap(
                    "SELECT flame,free_flame,gm_flame FROM user_info WHERE id=? FOR UPDATE",new Object[]{user.getId()});
            Assertion.isTrue(((Number)balances.get("flame")).intValue()==user.getAozCoin()
                    && ((Number)balances.get("free_flame")).intValue()==user.getFreeAozCoin()
                    && ((Number)balances.get("gm_flame")).intValue()==user.getGmAozCoin(),
                    RPCErrorType.ErrorDataError,"Token balance changed, retry");
            int amount=AOZCoinPayService.getAOZCoinFromUsd(order.getAmmount());
            Assertion.isTrue(amount>0 && user.getAOZCoinAndFreeAOZCoin()>=amount,RPCErrorType.ErrorDataError,"Insufficient tokens");
            RewardService.getInstance().pay(user, receiptResult.result.coinBuy==AOZCoinBuyType.GmCoin ?
                    GlobalType.gmAozCoin.id() : GlobalType.freeAozCoin.id(), amount);
        }
        order.setSource(source);
        PaymentService.instance.updatePaymentOrder(order);

        response.gid = order.getGid();
        if (order.getStatus() == 2) {
            response.status = 0;
            response.productId = productId;
            return response;
        } else {
            order.setStatus(1);
            order.setSourceOrderId(sourceOrderId);
            PaymentService.instance.updatePaymentOrder(order);
        }
        order.setCoinBuy(receiptResult.result.coinBuy);
        if (receiptResult.result.recordAmount != null && receiptResult.result.recordAmount > 0) {
            order.setRecordAmount(receiptResult.result.recordAmount);
        }
        PaymentConf conf = PaymentConfManager.instance.getPaymentConf(order.getConfKey());
        if (conf.getPayType() == 1) {
            if (order.getCoinBuy() == AOZCoinBuyType.None) {
                throw new UnknownException("payment gid conf can only use aozCoin.");
            }
        }
        ViewPaymentResult paymentResult = null;
        if (duplicate) {
            paymentResult = convertDuplicatePayment(user, order, duplicateConvertCoin, oldAOZCoinMap);
        } else {
            paymentResult = paySuccess(order, oldAOZCoinMap, invitationCode, fundRecordChannel);
        }
       
        if (sandbox) {
            paymentResult.freeMojo = -1; // 标记为沙盒充值
            if (source.equals("giftcard")) {
                paymentResult.freeMojo = -2; // 标记为礼包卡模拟支付
            }
        }
        if (receiptResult.result.coinBuy == AOZCoinBuyType.GmCoin) {
            paymentResult.freeMojo = -3; // 标记为代币支付
        }
        
        //增加国内包充值渠道替换,换位当前用户的登录渠道
        if (order.getPaymentType() == PaymentType.fund) {
            paymentResult.paymentChannel = fundRecordChannel;
            paymentResult.source = order.getSource();
        } else if (ChannelUtil.isMaJiaChannel(order.getPaymentChannel())) {
            paymentResult.paymentChannel = user.getLoginChannel();
            paymentResult.source = order.getSource();
        }

        paymentResult.source = order.getSource();
        paymentResult.purchaseKind=kind;
        paymentResult.verifyFundOnly = status == 2;
        int newStatus = com.camelgames.doomsdayserver.gameplay13885.SandboxPayment13885Service.SANDBOX_SOURCE.equals(source)
                ? 1 : paymentServerLog(paymentResult);
        if (newStatus != 1) {
            Assertion.isTrue(order.getPaymentType() != PaymentType.fund, RPCErrorType.ErrorDataError, "Fund receipt not confirmed");
            LoggerService.payError("3rd receipt, payment server logerror!userid {}, sourceOrderId {}, receipt {}, gid {}", user.getId(), sourceOrderId, receipt, order.getGid());
            response.status = 0;
            response.productId = productId;

            RewardLog rewardLog = new RewardLog(order.getGid(), ConstantConfig.server_id, sourceOrderId, order.getOrderId(), source, productId);
            rewardLog.setLogName("dupliacateSourceOrderId");
            RequestContext.addRewardLog(user.getId(), rewardLog);
            
            return response;
        }
        response.status = 1;
        response.firstPay = isFirstPay(user.getId());
        if (user.isRMBClient()) {
            response.price = conf.getRmbPrice();
        } else {
            response.price = conf.getPrice();
        }
        response.payType = PaymentConfManager.instance.getPaymentType(order.getConfKey());
        response.mojo = paymentResult.mojo + paymentResult.freeMojo;
        response.productId = conf.getProductId();
        response.rewards = paymentResult.rewards;
        response.newRewards = RewardUtil.fromList(paymentResult.rewards);
        response.gameOrderId = order.getOrderId();
        response.aozCoin = paymentResult.recordAOZCoin + paymentResult.recordFreeAOZCoin + paymentResult.recordGmAOZCoin;
        if (sandbox) {
            order.setStatus(3);
            response.sandBox = true;
        } else {
            order.setStatus(2);
        }
        if (receiptResult.result.coinBuy == AOZCoinBuyType.GmCoin) {
            order.setStatus(-3);
            response.sandBox = true;
        }
        PaymentService.instance.updatePaymentOrder(order);
        return response;
    }

    private PaymentOrder createRedeemCodeOrder(UserInfo user) {
        PaymentConf conf = PaymentConfManager.instance.getMojoPaymentConfByProductId(google_redeem_product_id);
        if (conf != null) {
            PaymentOrder order = this.createOrder(user.getId(), conf.getGid());
            order.setRedeemOrder(true);
            this.updatePaymentOrder(order);
            return order;
        } else {
            return null;
        }
    }

    private boolean isRedeemPay(String productId) {
        return StringUtils.equals(productId, google_redeem_product_id);
    }

    public boolean isFirstPay(long userId) {
        return getDbTool().getJdbcTemplate().queryForInt("select count(1) from payment_record where user_id = ? ", new Object[] { userId }) == 1;
    }

    public boolean isMojoPaymentPaid(long userId, int gid) {
        return getDbTool().getJdbcTemplate().queryForInt("select count(1) from payment_record where user_id = ? and gid = ? ", new Object[] { userId, gid }) > 0;
    }
    
    public boolean isNewLotteryPaymentPaid(long userId, int gid) {
        return getDbTool().getJdbcTemplate().queryForInt("select count(1) from payment_record where user_id = ? and gid = ? ", new Object[] { userId, gid }) > 0;
    }
    
    public int getMojoPaymentPaidMojo(long userId) {
        try {
            return getDbTool().getJdbcTemplate().queryForInt("select sum(currency_ammount) from payment_record where user_id = ? and package_rewards is null", new Object[] { userId });
        } catch (Exception e) {
            return 0;
        }
    }
    
    public int getNewLotteryPaymentPaidMojo(long userId) {
        try {
            return getDbTool().getJdbcTemplate().queryForInt("select sum(currency_ammount) from payment_record where user_id = ? and package_rewards is null", new Object[] { userId });
        } catch (Exception e) {
            return 0;
        }
    }
    
    public int getMaxPaidPackagePaymentOrder(long userId, long activityId, int groupGid, boolean hasFreeConf) {
        int subIndex = (Integer) getDbTool().getJdbcTemplate().query(
                "select max(mod(gid, ?)) as o from payment_record where user_id = ? and package_activity = ? and floor(gid/10) = ?",
                new Object[] { groupGid, userId, activityId, groupGid }, new ResultSetExtractor() {
                    @Override
                    public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                        if (rs.next()) {
                            return rs.getInt("o");
                        } else {
                            return 0;
                        }
                    }
                });
        if (hasFreeConf) {
            int freeSubIndex = (Integer) getDbTool().getJdbcTemplate().query(
                    "select max(mod(gid, ?)) as o from payment_package_free_record where user_id = ? and package_activity = ? and floor(gid/10) = ?",
                    new Object[] { groupGid, userId, activityId, groupGid }, new ResultSetExtractor() {
                        @Override
                        public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                            if (rs.next()) {
                                return rs.getInt("o");
                            } else {
                                return 0;
                            }
                        }
                    });
            subIndex = Math.max(subIndex, freeSubIndex);
        }
        return subIndex;
    }

    private boolean isGroupPay(long userId, String groupId) {
        if (groupId == null || StringUtils.isEmpty(groupId.trim())) {
            return false;
        }
        return getDbTool().getJdbcTemplate().queryForInt("select count(1) from payment_record where user_id = ?  and group_id=?",
                new Object[] { userId, groupId }) >= 1;
    }

    public List<ViewMojoPaymentItem> getUserMojoPaymentConfs(UserInfo user) {
        List<ViewMojoPaymentItem> confs = new ArrayList<ViewMojoPaymentItem>();
        if (confs != null) {
            int paidMojo = getMojoPaymentPaidMojo(user.getId());
            for (MojoPaymentConf conf : PaymentConfManager.instance.getMojoPaymentConfsByChannel(user.getLoginChannel())) {
                if (conf.getVisibleMojo() <= paidMojo) {
                    boolean paid = isMojoPaymentPaid(user.getId(), conf.getGid());
                    ViewMojoPaymentItem userConf = new ViewMojoPaymentItem();
                    userConf.setPaid(paid);
                    userConf.setConf(conf);
                    if (user.isRMBClient()) {
                        userConf.setPrice(conf.getRmbPrice());
                    } else {
                        userConf.setPrice(conf.getPrice());
                    }
                    userConf.setAOZCoinPrice(AOZCoinPayService.getAOZCoinFromUsd(conf.getPrice()));
                    confs.add(userConf);
                }
            }
        }
        return confs;
    }
    
    public List<ViewAOZCoinPaymentItem> getUserAOZCoinPaymentConfs(UserInfo user) {
        List<ViewAOZCoinPaymentItem> confs = new ArrayList<ViewAOZCoinPaymentItem>();
        if (confs != null) {
            int paidMojo = getMojoPaymentPaidMojo(user.getId());
            for (AOZCoinPaymentConf conf : PaymentConfManager.instance.getUserFlamePaymentConfs(user.getId())) {
                if (conf != null && conf.getVisibleMojo() <= paidMojo) {
                    boolean paid = hasPaidMojo(user.getId(), conf.getGid());
                    ViewAOZCoinPaymentItem userConf = new ViewAOZCoinPaymentItem();
                    userConf.setPaid(paid);
                    userConf.setConf(conf);
                    if (user.isRMBClient()) {
                        userConf.setPrice(conf.getRmbPrice());
                    } else {
                        userConf.setPrice(conf.getPrice());
                    }
                    confs.add(userConf);
                }
            }
        }
        return confs;
    }

    public List<ViewAOZCoinExPaymentItem> getUserAOZCoinExPaymentConfs(UserInfo user) {
        if (!AccountService.instance.pushAOZCoinExPayment(user)) {
            return null;
        }
        List<AOZCoinExPaymentConf> confList = PaymentConfManager.instance.getAOZCoinExPayConfChannelList(user.getLoginChannel());
        int paidMojo = getMojoPaymentPaidMojo(user.getId());
        List<ViewAOZCoinExPaymentItem> confs = Lists.newArrayList();
        for (AOZCoinExPaymentConf conf : confList) {
            if (conf.getVisibleMojo() <= paidMojo && conf.getWeekCount() > 0) {
                boolean paid = hasPaidMojo(user.getId(), conf.getGid());
                ViewAOZCoinExPaymentItem userConf = new ViewAOZCoinExPaymentItem();
                userConf.setPaid(paid);
                userConf.setConf(conf);
                if (user.isRMBClient()) {
                    userConf.setPrice(conf.getRmbPrice());
                } else {
                    userConf.setPrice(conf.getPrice());
                }
                userConf.setPayCount(getWeeklyPaidCount(user.getId(), conf.getGid(), Time.nowLong()));
                confs.add(userConf);
            }
        }
        return confs;
    }
    
    public List<ViewNewLotteryPaymentConf> getUserNewLotteryPaymentConfs(UserInfo user) {
        List<ViewNewLotteryPaymentConf> confs = new ArrayList<ViewNewLotteryPaymentConf>();
        if (confs != null) {
            int paidMojo = getNewLotteryPaymentPaidMojo(user.getId());
            for (NewLotteryTicketPaymentConf conf : PaymentConfManager.instance.getNewLotteryPaymentConfsByChannel(user.getLoginChannel())) {
                if (conf.getVisible() <= paidMojo) {
                    boolean paid = isNewLotteryPaymentPaid(user.getId(), conf.getGid());
                    ViewNewLotteryPaymentConf userConf = new ViewNewLotteryPaymentConf();
                    userConf.setPaid(paid);
                    userConf.setConf(conf);
                    if (user.isRMBClient()) {
                        userConf.setPrice(conf.getRmbPrice());
                    } else {
                        userConf.setPrice(conf.getPrice());
                    }
                    userConf.setAOZCoinPrice(AOZCoinPayService.getAOZCoinFromUsd(conf.getPrice()));
                    confs.add(userConf);
                }
            }
        }
        return confs;
    }

    public List<PaymentRecordOptimize> queryPaymentRecordsWithSqlOptimize(UserInfo user) {
        List<Map> list = this.getDbTool().getList("select gid,currency_ammount,package_activity,create_time,type,currency_ammount_new,group_id from " + PaymentRecord.EntryTableName + " where user_id="
                + user.getId(), new Object[] {});
        return list.stream().map(l -> PaymentRecordOptimize.of(l)).collect(Collectors.toList());
    }

    private float getTotalPayWithSql(List<PaymentRecordOptimize> paymentRecordSqlList) {
        float totalPay = 0;
        for (PaymentRecordOptimize p : paymentRecordSqlList) {
            totalPay += p.getCurrencyAmmount();
        }
        return totalPay;
    }

    private float getMonthTotalPayWithSql(List<PaymentRecordOptimize> paymentRecordSqlList, UserInfo user) {
        float totalPay = 0;
        for (PaymentRecordOptimize p : paymentRecordSqlList) {
            if (p.getCreateTime() / 1000 > user.getLastSyncTime() - 30 * Time.DailyTime) {
                totalPay += p.getCurrencyAmmount();
            }
        }
        return totalPay;
    }


    
    public List<List<ViewPackagePaymentItem>> getUserPackagePaymentConf(UserInfo user, Map<String, Object> extraInfoMap) {

        List<PaymentRecordOptimize> paymentRecordSqlList = queryPaymentRecordsWithSqlOptimize(user);
        if (extraInfoMap != null) {
            // 拼AiHelp挡位
            float totalPay = this.getTotalPayWithSql(paymentRecordSqlList);
            String aiHelp = GlobalConf.instance.getAiHelpLabel(totalPay);

            float monthPay = this.getMonthTotalPayWithSql(paymentRecordSqlList, user);
            String aiHelpPay30 = GlobalConf.instance.getAiHelpPay30Label(monthPay);
            int openDay = Math.max(0, ActivityConfManager.instance.getServerLoopOpenDay());
            String aiHelpServer = GlobalConf.instance.getAiHelpServerLabel(openDay);
            extraInfoMap.put("AiHelpLabel", aiHelp + aiHelpPay30 + "," + aiHelpServer);
            extraInfoMap.put("payAmount", totalPay);
            extraInfoMap.put("pay30Amount", monthPay);
        }

        List<List<ViewPackagePaymentItem>> ret = new ArrayList<List<ViewPackagePaymentItem>>();
        Map<Integer, PackagePaymentConfGroup> confs = PaymentConfManager.instance.getPackagePaymentConfsByChannel(user.getLoginChannel());
        if (confs != null) {
            for (PackagePaymentConfGroup group : confs.values()) {
                if (group.isValid()) {
                    int currentIndex = 0;
                    int[] groupLiveTimes = group.getLiveTimes();
                    int groupLiveStartTime = groupLiveTimes[0];
                    int groupLiveEndTime = groupLiveTimes[1];
                    if (group.isLoopGroup()) {
                        currentIndex = getMaxPaidPackagePaymentOrderInCurrentValidTime(user.getId(), group.getActivityId(), group.getGid(), groupLiveStartTime,
                                groupLiveEndTime, group.hasFreeItem());
                    } else {
                        currentIndex = getMaxPaidPackagePaymentOrder(user.getId(), group.getActivityId(), group.getGid(), group.hasFreeItem());
                    }

                    List<ViewPackagePaymentItem> list = new ArrayList<ViewPackagePaymentItem>();
                    for (PackagePaymentConf conf : group.getItems()) {
                        if (conf.isCyclePackage() || conf.getSubIndex() > currentIndex) {
                            if (!checkConfigItemValid(user, conf)) {
                                continue;
                            }
                            ViewPackagePaymentItem userConf = new ViewPackagePaymentItem();
                            if (groupLiveEndTime - Time.nowInt() > 31 * 24 * 3600) {
                                userConf.setLeftTime((groupLiveEndTime - Time.nowInt()) % (4 * 24 * 3600));
                            } else if (groupLiveEndTime - Time.nowInt() > 0) {
                                userConf.setLeftTime(groupLiveEndTime - Time.nowInt());
                            } else {
                                userConf.setLeftTime(0);
                            }
                            userConf.setConf(conf);
                            userConf.setText(PaymentConfManager.instance.getText(group.getActivityId(), conf.getTextId(), user.getLanguage()));
                            userConf.setSaleText(PaymentConfManager.instance.getText(group.getActivityId(), conf.getSaleTextId(), user.getLanguage()));
                            userConf.setPackText(PaymentConfManager.instance.getText(group.getActivityId(), conf.getPackTextId(), user.getLanguage()));
                            if (user.isRMBClient()) {
                                userConf.setPrice(conf.getRmbPrice());
                            } else {
                                userConf.setPrice(conf.getPrice());
                            }
                            userConf.setHeroImageGid(conf.getHeroImageGid());
                            userConf.setAOZCoinPrice(AOZCoinPayService.getAOZCoinFromUsd(conf.getPrice()));
                            list.add(userConf);
                        }
                    }
                    if (list.size() > 0) {
                        ret.add(list);
                    }
                }
            }
        }
        Collections.sort(ret, new Comparator<List<ViewPackagePaymentItem>>() {
            @Override
            public int compare(List<ViewPackagePaymentItem> o1, List<ViewPackagePaymentItem> o2) {
                return Integer.compare(o1.get(0).getGid(), o2.get(0).getGid());
            }
        });
        return ret;
    }

    public boolean checkConfigItemValid(UserInfo user, PackagePaymentConf conf) {
        // 打点数据
        int pointCityLevel = 0;
        int pointBuildingGid = 0;
        int pointBuildingLevel = 0;
        if (conf.isCastlePackage()) {
            int cityLevel = CityService.instance.getCityLevel(user.getId());
            pointCityLevel = cityLevel;
            if (!(cityLevel >= ConfUtil.getDataLevel(conf.getCastleLevel()[0]) && cityLevel <= ConfUtil.getDataLevel(conf.getCastleLevel()[1]))) {
                return false;
            }
        }
        //验证Odd_show显示规则，填1时只对奇数gid玩家显示礼包
        if(conf.getOddShow() == 1 && (user.getId()&1) == 0){
            return false;
        }
        // 验证资源数量是否合法
        Integer[] resourceCondition = conf.getResourceLimit();
        if (resourceCondition != null) {
            if ((resourceCondition[0] > 0 && user.getTotalRes(GlobalType.food) >= resourceCondition[0]) || (resourceCondition[1] > 0 && user.getTotalRes(GlobalType.oil) >= resourceCondition[1])
                    || (resourceCondition[2] > 0 && user.getTotalRes(GlobalType.rareEarth) >= resourceCondition[2]) || (resourceCondition[3] > 0 && user.getTotalRes(GlobalType.iron) >= resourceCondition[3])) {
                return false;
            }

        }

        // 验证资源数量是否大于合法值，大于合法
        Integer[] resourceUpCondition = conf.getResourceUpLimit();
        if (resourceUpCondition != null) {
            if ((resourceUpCondition[0] > 0 && user.getTotalRes(GlobalType.food) < resourceUpCondition[0]) || (resourceUpCondition[1] > 0 && user.getTotalRes(GlobalType.oil) < resourceUpCondition[1])
                    || (resourceUpCondition[2] > 0 && user.getTotalRes(GlobalType.rareEarth) < resourceUpCondition[2]) || (resourceUpCondition[3] > 0 && user.getTotalRes(GlobalType.iron) < resourceUpCondition[3])) {
                return false;
            }

        }
        // 验证建筑级别合法
        if (conf.isNeedIdleBuildQueue() && BuildQueueService.instance.getIdleBuildQueue(user) == BuildQueueType.None) {
            return false;
        }
        // 判断特定建筑级别限制
        Integer[] buildingLimit = conf.getBuildingLevel();
        if (buildingLimit != null) {
            pointBuildingGid = buildingLimit[0];
            List<Building> buildings = CityService.instance.getBuildings(user, buildingLimit[0]);
            boolean status = false;
            for (Building building : buildings) {
                if (ConfUtil.getDataLevel(buildingLimit[1]) <= building.getLevel() && building.getLevel() <= ConfUtil.getDataLevel(buildingLimit[2])) {
                    status = true;
                    pointBuildingLevel = building.getLevel();
                    break;
                }
            }
            if (!status) {
                return false;
            }
        }
        if (conf.getOpenServerLimit() != null) {
            int serverOpenTime = ActivityConfManager.instance.getServerLoopOpenTime();
            if (serverOpenTime <= 0) {
                return false;
            }
            if (conf.getOpenServerLimit().length == 2) {
                if ((user.getCreateTime() < serverOpenTime) || (user.getCreateTime() - serverOpenTime) / (3600 * 24) > conf.getOpenServerLimit()[0]
                        || (Time.nowInt() - user.getCreateTime()) / (3600 * 24) > conf.getOpenServerLimit()[1]) {
                    return false;
                }
            } else if (conf.getOpenServerLimit().length == 3) {
                int createDay = (user.getCreateTime() - serverOpenTime) / (3600 * 24) + 1;
                if ((user.getCreateTime() < serverOpenTime) || (createDay < conf.getOpenServerLimit()[0] || createDay > conf.getOpenServerLimit()[1])
                        || (Time.nowInt() - user.getCreateTime()) / (3600 * 24) > conf.getOpenServerLimit()[2]) {
                    return false;
                }

            }
        }
        // 判断支付条件限制
        Integer[] paycondition = conf.getLastBuy();
        if (paycondition != null) {
            List<PaymentRecord> payments = getPaymentOrders(user);

            if (paycondition[0] == 0 && payments.size() > 0) {
                return false;
            } else if (paycondition[0] > 0) {
                float total = 0;
                int days = 365;
                for (PaymentRecord record : payments) {
                    if ((System.currentTimeMillis() - record.getCreateTime()) / (24 * 3600 * 1000) < days) {
                        days = (int) ((System.currentTimeMillis() - record.getCreateTime()) / (24 * 3600 * 1000));
                    }
                    total = total + record.getCurrencyAmmount();
                }
                // 判断最后支付天数限制
                if (paycondition[1] > 0 && days < paycondition[1]) {
                    return false;
                }
                // 判断支付总额限制
                if (paycondition[2] > 0 && total < paycondition[2]) {
                    return false;
                }
            }
        }

        if (conf.getPowerLose() > 0 && clearPackageAccumulatePowerLevel.length > 0) {
            UserPaymentPackageAccumulatePower packageActData = getAndCheckUserPaymentPackageAccumulatePower(user.getId());
            if (packageActData.getAccumulatePowerLose() < conf.getPowerLose()) {
                return false;
            }
        }
        float[] maxAmmounts = conf.getBuyMaxAmmountPackage();
        if (maxAmmounts != null) {
            float maxAmmount = getBuyMaxPackage(user.getId());
            if (maxAmmount < maxAmmounts[0] || maxAmmount > maxAmmounts[1]) {
                return false;
            }
        }
        // 大循环活动礼包
        if (conf.isCyclePackage()) {
            int cycleSubTaskId = CycleGroupRankActManager.instance.getCurrentSubTaskId();
            // 没有大循环
            if (cycleSubTaskId == 0) {
                return false;
            }
            // 不是一个阶段
            if (conf.getCycleActSubTaskId() != cycleSubTaskId) {
                return false;
            }
            // 本次大循环已经买过
            long lastByTime = getLastByPackageTime(user.getId(), conf.getGid(), conf.getSubIndex());
            if (Time.isSameWeek(lastByTime * 1000, Time.nowLong())) {
                return false;
            }
        }
        // pointCityLevel>0认为是智能推送礼包，增加打点
        if (pointCityLevel > 0 || conf.getType() == 4) {
            PaymentService.instance.checkAndcreatePaymentPoint(user.getId(), conf.getGid(), conf.getSubIndex(), pointCityLevel, pointBuildingGid, pointBuildingLevel);
        }

        if (conf.getDayofweek() > 0 && conf.getWeekofmonth() > 0
                && (Calendar.getInstance().get(Calendar.WEEK_OF_MONTH) != conf.getWeekofmonth() || GameUtility.getCNDayOfWeek() != conf.getDayofweek())) {
            return false;
        }
        //        if (conf.getEvent() > 0 && conf.getOffset() != null && !timeIsInActivity(conf.getEvent(), conf.getOffset()[0], conf.getOffset()[1])) {
        //            return false;
        //        }
        if (!StringUtils.isEmpty(conf.getGroupId()) && isGroupPay(user.getId(), conf.getGroupId())) {
            return false;
        }

        if (conf.getTotalPayCurrency() != null && conf.getTotalPayCurrency().length == 2) {
            int totalPay = this.getTotalPay(user);
            if (totalPay < conf.getTotalPayCurrency()[0] || totalPay > conf.getTotalPayCurrency()[1]) {
                return false;
            }
        }
        
        if (conf.getStartServer() != null) {
            if (ActivityConfManager.instance.getServerLoopOpenTime() == 0) {
                return false;
            }
            //int currentTime = Time.nowInt();
//            if (conf.getLockStartServer() == 1) {
//                currentTime = group.getStartTime();
//            }
            //mantis 0078205: 礼包配置字段中关于Start_server字段的判断逻辑调整。23:00开服，当时间到第二天00：00后即为2天。@ChenYongcun 2020.09.15
            int day = Time.getServerOpenDaysToNow(ActivityConfManager.instance.getServerLoopOpenTime() * 1000L);
            //(currentTime - ActivityConfManager.instance.getServerLoopOpenTime()) / (3600 * 24);
            return day >= conf.getStartServer()[0] && day <= conf.getStartServer()[1];
        }

        return true;
    }

    public boolean needCheckConfigItem(PackagePaymentConf conf) {
        return conf.isCastlePackage() || conf.isNeedIdleBuildQueue() || conf.getBuildingLevel() != null || conf.getOpenServerLimit() != null || conf.getStartServer() != null || conf.getTitanQualities() != null || conf.getFighterQualities() != null;
    }

    public int getTotalPay(UserInfo user) {
        int totalPay = 0;
        try {
            totalPay = GameStorageManager.getInstance().getDbToolByServerId(user.getFromServerId()).getJdbcTemplate()
                    .queryForInt("select sum(currency_ammount) from payment_record where user_id = ?", new Object[] { user.getId() });
        } catch (Exception e) {
            LoggerService.error("getTotalPay error happened", e);
        }
        return totalPay;
    }

    public RPCGMAddPayment.Response gmAddPaymend(UserInfo user, String source, float currencyAmount, String sourceOrderId, String gameOrderId) {
        com.camelgames.PaymentDelivery.requireExternal();
        Map<GlobalType, Integer> aozCoinMap = user.getAOZCoinMap();
        Assertion.isTrue(!com.camelgames.doomsdayserver.gameplay13885.SandboxPayment13885Service.SANDBOX_SOURCE.equals(source)
                || com.camelgames.doomsdayserver.gameplay13885.SandboxPayment13885Service.isEnabled(),
                RPCErrorType.ErrorDataError, "Sandbox unavailable");
        RPCGMAddPayment.Response response = new RPCGMAddPayment.Response();
        PaymentOrder order = PaymentService.instance.findPaymentOrder(gameOrderId);
        if (!StringUtils.isEmpty(sourceOrderId) && PaymentService.instance.isPaymentExist(source, sourceOrderId)) {
            LoggerService.payError("gm add payment, order record is exist, order_id {}, user {}, source {}, sourceOrderId {}", gameOrderId, user.getId(), source, sourceOrderId);
            response.message = "gm add payment, order record is exist";
            response.status = 2;
            return response;
        }

        if (order == null) {
            LoggerService.payError("gm add payment, order not found, order_id {}, user {}, source {}, sourceOrderId {}", gameOrderId, user.getId(), source, sourceOrderId);
            response.message = "gm add payment, game order not exist";
            response.status = 0;
            return response;
        } else if (order.getUserId() != user.getId()) {
            LoggerService.payError("gm add payment, order {} user_id {} not payment request user {}, source {}, sourceOrderId {}", gameOrderId, order.getUserId(), user.getId(), source, sourceOrderId);
            response.message = "gm add payment, game order user not match";
            response.status = 0;
            return response;
        }
        Assertion.isTrue(order.getPaymentType()!=PaymentType.fund && order.getPaymentType().id()!=133,
                RPCErrorType.ErrorDataError,"Manual orders do not verify opening purchases");
        reserveChannel(order,source,sourceOrderId);
        order.setSource(source);
        PaymentService.instance.updatePaymentOrder(order);

        if (order.getStatus() == 2) {
            response.message = "gm add payment, order record is exist";
            response.status = 2;
            return response;
        } else {
            order.setStatus(1);
            order.setSourceOrderId(sourceOrderId);
            PaymentService.instance.updatePaymentOrder(order);
        }

        ViewPaymentResult paymentResult = paySuccess(order, aozCoinMap, null);
        paymentResult.source=order.getSource();
        int newStatus = com.camelgames.doomsdayserver.gameplay13885.SandboxPayment13885Service.SANDBOX_SOURCE.equals(source)
                ? 1 : paymentServerLog(paymentResult);
        if (newStatus != 1) {
            Assertion.isTrue(order.getPaymentType() != PaymentType.fund, RPCErrorType.ErrorDataError, "Fund receipt not confirmed");
            LoggerService.payError("gm add payment, payment server logerror!userid {}, sourceOrderId {}, orderid {}, gid {},  status {}", user.getId(), sourceOrderId, gameOrderId, order.getGid(),
                    newStatus);
            switch (newStatus) {
            case 2:
                response.message = "gm add payment, payment server logerror,is exist";
                break;
            case 3:
                response.message = "gm add payment, payment server logerror,sadbox";
                break;
            case 4:
                response.message = "gm add payment, payment server logerror,exist and user not same";
                break;
            default:
                response.message = "gm add payment, payment server logerror";
            }
            if (newStatus == 2) {
                response.status = 2;
            }
            return response;
        }
        response.status = 1;
        order.setStatus(2);
        PaymentService.instance.updatePaymentOrder(order);
        return response;
    }

    public boolean hasPaid(long userId) {
        return getDbTool().findBy(PaymentRecord.class, new String[] { "user_id" }, new Object[] { userId }).size() > 0;
    }

    public List<PaymentRecord> getPaymentOrders(UserInfo user) {
        List<PaymentRecord> records = getDbTool().findBy(PaymentRecord.class, new String[] { "user_id" }, new Object[] { user.getId() });
        return records;
    }

    public float getPaidAmount(long userId) {
        float amount = (Float) getDbTool().getJdbcTemplate().query("select sum(currency_ammount) as amount from payment_record where user_id = ?", new Object[] { userId }, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                if (rs.next()) {
                    return rs.getFloat("amount");
                } else {
                    return 0;
                }
            }
        });
        return amount;
    }

    public int getPaymentLevel(long userId) {
        float[] conf = new float[] { 0, 100, 200, 1000, 5000 };
        float amount = getPaidAmount(userId);
        int level = 0;
        for (float value : conf) {
            if (amount > value) {
                level++;
            } else {
                break;
            }
        }
        return level;
    }

    public void checkSendPaymentExhibition(UserInfo user) {
        List<List<ViewPackagePaymentItem>> allList = PaymentService.instance.getUserPackagePaymentConf(user, null);
        Integer sendItem = getPaymentExhibition(user, allList);
        CommonResponse.getMessage(user.getId()).getAll().packageExhibition = sendItem;
    }

    public Integer getPaymentExhibition(UserInfo user, List<List<ViewPackagePaymentItem>> allList) {
        if (allList == null || allList.size() == 0) {
            return null;
        }
        ViewPackagePaymentItem sendItem = null;
        UserPackagePaymentActivity sendupa = null;
        for (List<ViewPackagePaymentItem> list : allList) {
            ViewPackagePaymentItem item = list.get(0);
            String key = item.getGid() + item.getPaymentChannel();
            PackagePaymentConf paymentConf = PaymentConfManager.instance.getPackagePaymentConf(key);
            if (paymentConf == null || !paymentConf.isIntelligentPack()) {
                continue;
            }
            UserPackagePaymentActivity upa = ActivityService.instance.getUserActivityByActivityId(UserPackagePaymentActivity.class, user.getId(), paymentConf.getActivityId());
            if (upa == null) {
                upa = new UserPackagePaymentActivity();
                upa.setActivityId(paymentConf.getActivityId());
                upa.setUserId(user.getId());
                ActivityService.instance.create(upa);
            }
            if (upa.isSend(item.getGid())) {
                continue;
            }
            if (sendItem == null || (sendItem.getDiscount() != null && item.getDiscount() != null && sendItem.getDiscount() < item.getDiscount())) {
                sendItem = item;
                sendupa = upa;
            }
        }
        if (sendItem != null) {
            sendupa.addSendId(sendItem.getGid());
            ActivityService.instance.update(sendupa);
            return sendItem.getGid();
        } else {
            return null;
        }
    }

    private boolean isClearPowerLoseByCityLevel(int cityLevel) {
        for (int level : clearPackageAccumulatePowerLevel) {
            if (cityLevel == level) {
                return true;
            }
        }
        return false;
    }

    public void AddAccumulatePowerLose(long userId, int power) {
        if (clearPackageAccumulatePowerLevel.length == 0) {
            return;
        }
        UserPaymentPackageAccumulatePower data = getAndCheckUserPaymentPackageAccumulatePower(userId);
        if (power > data.getAccumulatePowerLose()) {
            data.setAccumulatePowerLose(power);
            updateUserPaymentPackageAccumulatePower(data);
        }
    }

    public void AddAccumulatePowerLose(Map<Long, Integer> powerLoseMap) {
        if (clearPackageAccumulatePowerLevel.length == 0) {
            return;
        }
        if (powerLoseMap != null) {
            for (Entry<Long, Integer> entry : powerLoseMap.entrySet()) {
                UserInfo user = AccountService.instance.getUserInfo(entry.getKey());
                if (user != null) {
                    AddAccumulatePowerLose(entry.getKey(), entry.getValue());
                }
            }

        }

    }

    public UserPaymentPackageAccumulatePower getAndCheckUserPaymentPackageAccumulatePower(long userId) {
        UserPaymentPackageAccumulatePower ppad = getUserPaymentPackageAccumulatePower(userId);
        int cityLevel = CityService.instance.getCityLevel(userId);
        if (ppad == null) {
            ppad = new UserPaymentPackageAccumulatePower();
            ppad.setAccumulatePowerLose(0);
            ppad.setUserId(userId);
            ppad.setCityLevel(cityLevel);
            createUserPaymentPackageAccumulatePower(ppad);
        } else {
            if (ppad.getCityLevel() < cityLevel) {
                ppad.setCityLevel(cityLevel);
                if (isClearPowerLoseByCityLevel(cityLevel)) {
                    ppad.setAccumulatePowerLose(0);
                }
                this.updateUserPaymentPackageAccumulatePower(ppad);
            }
        }
        return ppad;
    }

    public UserPaymentPackageAccumulatePower getUserPaymentPackageAccumulatePower(long userId) {
        return this.storageManager.get(UserPaymentPackageAccumulatePower.class, userId, userId);
    }

    public void createUserPaymentPackageAccumulatePower(UserPaymentPackageAccumulatePower paymentPackageData) {
        storageManager.create(paymentPackageData);
    }

    public void updateUserPaymentPackageAccumulatePower(UserPaymentPackageAccumulatePower data) {
        storageManager.update(data);
    }

    public UserPaymentPoint queryUserPaymentPoint(long userId, int gid, int order) {
        List<UserPaymentPoint> list = this.queryUserPaymentPoint(userId);
        for (UserPaymentPoint point : list) {
            if (point.getGid() == gid && point.getOrder() == order) {
                return point;
            }
        }
        return null;
    }

    public List<UserPaymentPoint> queryUserPaymentPoint(long userId) {
        return this.storageManager.query(UserPaymentPoint.class, userId);
    }

    public void createUserPaymentPoint(UserPaymentPoint point) {
        storageManager.create(point);
    }

    public void updateUserPaymentPoint(UserPaymentPoint point) {
        storageManager.update(point);
    }

    public void checkAndcreatePaymentPoint(long userId, int gid, int order, int cityLevel, int buildingGid, int buildingLevel) {
        try {
            UserPaymentPoint point = queryUserPaymentPoint(userId, gid, order);
            if (point == null) {
                point = new UserPaymentPoint();
                point.setUserId(userId);
                point.setGid(gid);
                point.setOrder(order);
                point.setCastleLevel(cityLevel);
                point.setBuildingGid(buildingGid);
                point.setBuildingLevel(buildingLevel);
                point.setTime(Time.nowInt());
                this.createUserPaymentPoint(point);
            }
        } catch (Exception e) {
            LoggerService.error("check create payment point error", e);
        }
    }

    public void checkPaymentBuyPoint(long userId, int gid, int order) {
        try {
            UserPaymentPoint point = queryUserPaymentPoint(userId, gid, order);
            if (point == null) {
                point = new UserPaymentPoint();
                point.setUserId(userId);
                point.setGid(gid);
                point.setOrder(order);
                int cityLevel = CityService.instance.getCityLevel(userId);
                point.setCastleLevel(cityLevel);
                point.setTime(0);
                point.setBuyTime(Time.nowInt());
                point.setStatus(true);
                this.createUserPaymentPoint(point);
            } else {
                point.setBuyTime(Time.nowInt());
                point.setStatus(true);
                this.updateUserPaymentPoint(point);
            }
        } catch (Exception e) {
            LoggerService.error("check create payment buy point error", e);
        }
    }

    public float getBuyMaxPackage(long userId) {
        float amount = (Float) getDbTool().getJdbcTemplate().query("select max(currency_ammount) as amount from payment_record where user_id = ? and package_activity is not null",
                new Object[] { userId }, new ResultSetExtractor() {
                    @Override
                    public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                        if (rs.next()) {
                            return rs.getFloat("amount");
                        } else {
                            return 0;
                        }
                    }
                });
        return amount;
    }

    public String getAlipaySignData2019(PaymentOrder order) {
        com.camelgames.PaymentDelivery.requireExternal();
        AlipayTradeAppPayRequest request = new AlipayTradeAppPayRequest();
        PaymentConf conf = PaymentConfManager.instance.getPaymentConf(order.getConfKey());
        AlipayTradeAppPayModel model = new AlipayTradeAppPayModel();
        String body = getAlipayBodyText(conf, order);
        if (body == null) {
            throw new RuntimeException("can not find body text!conf gid=" + conf.getGid() + " conf type=" + conf.getClass().toString());
        }
        String subject = body;
        model.setBody(body);
        model.setSubject(subject);
        model.setOutTradeNo(order.getOrderId());
        model.setTimeoutExpress("30m");
        model.setTotalAmount(new Float(conf.getRmbPrice()).toString());
        model.setProductCode("QUICK_MSECURITY_PAY");
        UserInfo userInfo = AccountService.instance.getUserInfo(order.getUserId());
        try {
            String passbackParamsStr = URLEncoder.encode(userInfo != null ? userInfo.getLoginChannel() : "", "UTF-8");
            model.setPassbackParams(passbackParamsStr);
            LoggerService.debug("getAlipaySignData2019 URLEncoder.encode : {}, encoded :{}", userInfo != null ? userInfo.getLoginChannel() : "", passbackParamsStr);
        } catch (UnsupportedEncodingException e) {
            LoggerService.error("getAlipaySignData2019 URLEncoder.encode error happened -", e);
        }
        request.setBizModel(model);

        ViewServerInfo serverInfo = GSService.instance.getServerInfo(ConstantConfig.server_id);
        String hostUrl = serverInfo.getHttpUrl();

        if (ConstantConfig.server_id == 0) {//不知道为什么阿里云的回调无法支持审核服的域名地址，可能是域名解析问题？
            String ipName = serverInfo.ip;
            try {
                InetAddress addr = Inet4Address.getByName(ipName);
                hostUrl = addr.getHostAddress() + ":" + serverInfo.httpPort;
            } catch (Exception e) {
                LoggerService.error("alipay get ip from server {} host {} failed!", serverInfo.serverId, ipName);
            }
        }
        String notify_url = "http://" + hostUrl + "/alipay_notify";
        request.setNotifyUrl(notify_url);

        try {

            UserInfo user = AccountService.instance.getUserInfo(order.getUserId());
            if (user == null) {
                LoggerService.debug("Cur paymentorder:{} not find user:{}", order.getId(), order.getUserId());
                return null;
            }
            //此处为适应中文马甲包代码
            if (ChannelUtil.isMaJiaChannel(user.getLoginChannel())) {

                LoggerService.debug("zhaoz alipayTrade request: {}", JsonUtils.toString(request));
                //这里和普通的接口调用不同，使用的是sdkExecute
                AlipayTradeAppPayResponse response = zhaozAlipayClient.sdkExecute(request);
                String info = response.getBody();
                LoggerService.debug("zhaoz alipayTrade info:" + info);
                return info;
            } else {
                //只有cn中文包会调起支付宝支付
                if (user.getLoginChannel().equalsIgnoreCase(ChannelUtil.camel_google_cn_tiktok)) {
                    LoggerService.debug("douyin alipayTrade alipay request: {}", JsonUtils.toString(request));
                    AlipayTradeAppPayResponse response = dyAlipayClient.sdkExecute(request);
                    String info = response.getBody();
                    LoggerService.debug("douyin client alipayTrade info:" + info);
                    return info;
                } else if (user.getLoginChannel().equalsIgnoreCase(ChannelUtil.camel_google_yuyitt)) {
                    //这里和普通的接口调用不同，使用的是sdkExecute
                    LoggerService.debug("yuyi alipayTrade alipay request: {}", JsonUtils.toString(request));
                    AlipayTradeAppPayResponse response = yuyiAlipayClient.sdkExecute(request);
                    String info = response.getBody();
                    LoggerService.debug("yuyi client alipayTrade info:" + info);
                    return info;
                } else if (user.isCNClient()) {
                    //这里和普通的接口调用不同，使用的是sdkExecute
                    LoggerService.debug("cn alipayTrade alipay request: {}", JsonUtils.toString(request));
                    AlipayTradeAppPayResponse response = cnAlipayClient.sdkExecute(request);
                    String info = response.getBody();
                    LoggerService.debug("cn client alipayTrade info:" + info);
                    return info;
                }
                return null;
            }
        } catch (AlipayApiException e) {
            LoggerService.error("alipay error!", e);
            return null;
        }
    }

    private String getAlipayBodyText(PaymentConf conf, PaymentOrder order) {
        String body = null;
        UserInfo user = AccountService.instance.getUserInfo(order.getUserId());
        if (conf instanceof PackagePaymentConf) {
            int groupId = order.getGid() / 10;
            PackagePaymentConfGroup confGroup = PaymentConfManager.instance.getPackagePaymentConfsByChannel(conf.getPaymentChannel()).get(groupId);
            String packageText = PaymentConfManager.instance.getText(confGroup.getActivityId(), ((PackagePaymentConf) conf).getTextId(), user.getLanguage());
            body = String.format(GameUtility.getTextResource("alipay_body1"), packageText);
        }
        if (conf instanceof MojoPaymentConf) {
            boolean firstPay = !this.hasPaidMojo(order.getUserId(), order.getGid());
            int mojo = ((MojoPaymentConf) conf).getMojo();
            if (firstPay) {
                mojo += ((MojoPaymentConf) conf).getFirstTimeMojo();
            }
            body = String.format(GameUtility.getTextResource("alipay_body2"), mojo);
        }
        if (conf instanceof NewLotteryTicketPaymentConf) {
            boolean firstPay = !this.hasPaidMojo(order.getUserId(), order.getGid());
            int ticket = ((NewLotteryTicketPaymentConf) conf).getTicket();
            if (firstPay) {
                ticket += ((NewLotteryTicketPaymentConf) conf).getFirstTimeTicket();
            }
            body = String.format(GameUtility.getTextResource("alipay_body10"), ticket);
        }
        if (conf instanceof MonthCardConf) {
            body = GameUtility.getTextResource("alipay_body3");
        }

        if (PaymentConfManager.instance.getFundGids().contains(conf.getGid())) {
            body = GameUtility.getTextResource("alipay_body4");
        }

        if (OpenCustomActivityManager.instance.getCustomGids().contains(conf.getGid())) {
            body = GameUtility.getTextResource("alipay_body5");
        }

        if (conf instanceof WeekCardConf) {
            body = GameUtility.getTextResource("alipay_body6");
        }

        if (conf instanceof BattlePassCardConf) {
            body = GameUtility.getTextResource("alipay_body7");
        }

        if (conf instanceof NewBattlePassCardConf) {
            body = GameUtility.getTextResource("alipay_body8");
        }

        if (conf instanceof HandOfMidasConf) {
            body = GameUtility.getTextResource("alipay_body9");
        }
        
        if(conf instanceof AllianceBountyPaymentConf) {
            body = GameUtility.getTextResource("alipay_body11");
        }

        if (conf instanceof TitanActivePaymentConf) {
            body = GameUtility.getTextResource("alipay_body12");
        }
        if (conf instanceof AOZCoinPaymentConf) {
            body = GameUtility.getTextResource("alipay_body13");
        }
        if (conf instanceof UraniumCardConf) {
            body = GameUtility.getTextResource("alipay_body14");
        }
        if (conf instanceof CumuLoginPaymentConf) {
            body = GameUtility.getTextResource("alipay_body15");
        }
        if (conf instanceof BigHitPaymentConf) {
            body = GameUtility.getTextResource("alipay_body16");
        }
        if (conf instanceof ValleyWarPaymentConf) {
            body = GameUtility.getTextResource("alipay_body17");
        }
        if (conf instanceof GroupPurchasingAlliancePaymentConf) {
            body = GameUtility.getTextResource("alipay_body18");
        }
        if (conf instanceof GroupPurchasingServerPaymentConf) {
            body = GameUtility.getTextResource("alipay_body18");
        }
        if (conf instanceof TkHuntTreasurePaymentConf) {
            body = GameUtility.getTextResource("alipay_body20");
        }
        if (conf instanceof TkWarPaymentConf) {
            body = GameUtility.getTextResource("alipay_body21");
        }
        if (conf instanceof AcCumuLoginPaymentConf) {
            body = GameUtility.getTextResource("alipay_body22");
        }
        if (conf instanceof ConstructPayConf) {
            body = GameUtility.getTextResource("alipay_body23");
        }
        if (conf instanceof CatchFishPayConf) {
            body = GameUtility.getTextResource("alipay_body24");
        }
        if (conf instanceof CatchFishFoodPayConf) {
            body = GameUtility.getTextResource("alipay_body25");
        }
        if (conf instanceof STWarHospitalPayConf) {
            body = GameUtility.getTextResource("alipay_body26");
        }
        if (conf instanceof FourthAnniversaryBpPayConf) {
            body = GameUtility.getTextResource("alipay_body27");
        }
        if (conf instanceof MonopolyPayConf) {
            body = GameUtility.getTextResource("alipay_body28");
        }
        if (conf instanceof AOZCoinExPaymentConf) {
            body = GameUtility.getTextResource("alipay_body29");
        }
        if (conf instanceof MainCityBPPayConf) {
            body = GameUtility.getTextResource("alipay_body30");
        }
        if (conf instanceof CollectHeroPayConf) {
            body = GameUtility.getTextResource("alipay_body31");
        }
        if (conf instanceof RoyalWarPayConf) {
            body = GameUtility.getTextResource("alipay_body32");
        }
        if (conf instanceof InCityWarPayConf) {
            body = GameUtility.getTextResource("alipay_body33");
        }
        if (conf instanceof LuckyDrawPayConf) {
            body = GameUtility.getTextResource("alipay_body34");
        }
        if (conf instanceof UnrivaledTalentPayConf) {
            body = GameUtility.getTextResource("alipay_body35");
        }
        if (conf instanceof TrialPaymentConf) {
            body = GameUtility.getTextResource("alipay_body36");
        }
        if (conf instanceof UraniumWishCardPayConf) {
            body = GameUtility.getTextResource("alipay_body37");
        }
        if (conf instanceof HeroLotteryPayConf) {
            body = GameUtility.getTextResource("alipay_body38");
        }
        if (conf instanceof FifthAnniversaryGiveFlowerPayConf) {
            body = GameUtility.getTextResource("alipay_body39");
        }
        if (conf instanceof SignBattlePassPayConf) {
            body = GameUtility.getTextResource("alipay_body40");
        }
        if (conf instanceof SurvivalWarPayConf) {
            body = GameUtility.getTextResource("alipay_body41");
        }
        if (conf instanceof UnrivaledMonthlyPayConf) {
            body = GameUtility.getTextResource("alipay_body42");
        }
        if (body == null) {
            body = "礼包";
        }
        return body;
    }

    public boolean hasMonthCard(long userId) {
        MonthCardInfo monthCardInfo = PaymentService.instance.getMonthCardInfo(userId);
        return monthCardInfo != null && monthCardInfo.getEndTime() > Time.nowLong();
    }

    private ViewPaymentResult payFundSuccess(PaymentOrder order, String recordChannel) {
        Assertion.isTrue(OpenFundActivityService.matchesFundChannel(order.getGid(), order.getPaymentChannel(), recordChannel),
                RPCErrorType.ErrorDataError, "Invalid fund channel");
        UserInfo user = AccountService.instance.getUserInfo(order.getUserId());

        PaymentRecord record = buildCommonPaymentRecord(order, recordChannel);
        ViewPaymentResult paymentResult = buildPaymentResult(user, record);


        record.setPackageActivityId(OpenFundActivityService.instance.settle(user, order, recordChannel));
        record.setActName("成长基金");
        record.setIp(AccountExtService.instance.getUserIp(user.getId()));
        record.setDeviceId(user.getDeviceId());
        createPaymentRecord(record);
        paymentResult.rewards = Lists.newArrayList();
        publishFund(order,record);
        return paymentResult;
    }

    protected void publishFund(PaymentOrder order,PaymentRecord record) {
        ContinuePayService.instance.recordPay(record);
        Mails.sendPaymentRecordMail(PaymentType.fund, record, "");

        ActCollectionService.instance.recordProgress(order.getUserId(), ActCollectionType.OpenFund.id());

    }

    private ViewPaymentResult payCustomSuccess(PaymentOrder order) {
        UserInfo user = AccountService.instance.getUserInfo(order.getUserId());

        List<Reward> rewards = Lists.newArrayList();
        List<UserOpenCustomActivity> customList = OpenCustomActivityService.instance.findCustoms(order.getUserId(), order.getGid());
        for (UserOpenCustomActivity custom : customList) {
            if (custom.hasRewarded() || custom.getCur() == 0)
                continue;
            rewards.add(custom.getReward());
            custom.setRewardTime(Time.nowInt());
            OpenCustomActivityService.instance.updateCustom(custom);
        }
        RewardService.getInstance().giveRewards(user, rewards);
        LoopMojoActivityService.instance.recordCustomPaymentToLoop(user.getId(), rewards);
        PaymentRecord record = buildCommonPaymentRecord(order);
        ViewPaymentResult paymentResult = buildPaymentResult(user, record);
        record.setPackageRewards(rewards);
        record.setActName("定制礼包");
        record.setIp(AccountExtService.instance.getUserIp(user.getId()));
        record.setDeviceId(user.getDeviceId());
        createPaymentRecord(record);
        ContinuePayService.instance.recordPay(record);
        paymentResult.rewards = RewardUtil.toList(rewards);
        Mails.sendPaymentRecordMail(PaymentType.custom, record, "");
        OpenCustomActivityService.instance.tryUpdateAct(order.getUserId());
        return paymentResult;
    }

    private int getLastByPackageTime(long userId, int packageGid, int order) {
        UserPaymentPoint point = queryUserPaymentPoint(userId, packageGid, order);
        if (point == null) {
            return 0;
        } else {
            return point.getBuyTime();
        }
    }

    public int getMaxPaidPackagePaymentOrderInCurrentValidTime(long userId, long activityId, int groupGid, int startTime, int endTime, boolean hasFreeConf) {
        int subIndex = (Integer) getDbTool().getJdbcTemplate().query(
                "select max(mod(gid, ?)) as o from payment_record where user_id = ? and package_activity = ? and floor(gid/10) = ? and create_time/1000 >= ? and create_time/1000 <= ?",
                new Object[] { groupGid, userId, activityId, groupGid, startTime, endTime }, new ResultSetExtractor() {
                    @Override
                    public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                        if (rs.next()) {
                            return rs.getInt("o");
                        } else {
                            return 0;
                        }
                    }
                });
        if (hasFreeConf) {
            int freeSubIndex = (Integer) getDbTool().getJdbcTemplate().query(
                    "select max(mod(gid, ?)) as o from payment_package_free_record where user_id = ? and package_activity = ? and floor(gid/10) = ? and create_time/1000 >= ? and create_time/1000 <= ?",
                    new Object[] { groupGid, userId, activityId, groupGid, startTime, endTime }, new ResultSetExtractor() {
                        @Override
                        public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                            if (rs.next()) {
                                return rs.getInt("o");
                            } else {
                                return 0;
                            }
                        }
                    });
            subIndex = Math.max(subIndex, freeSubIndex);
        }
        return subIndex;
    }

    public boolean verifyGooglePurchase(String originalJson, String signature) {
        if (originalJson.contains("camel_google_arab")) {
            GooglePayInfoConf info = GooglePayInfoConf.getPayInfo("camel_google_arab");
            PublicKey key = Security.generatePublicKey(info.getSecurity3vKey());
            return Security3v.verifyPurchase(key, originalJson, signature);
        } else {
            return Security3v.verifyPurchase(originalJson, signature);
        }

    }

    public void addVNpaymentLog(RPCVnPayment.Request request, int status) {
        getDbTool().getJdbcTemplate().update(
                "insert into  vn_payment_log (time,user_id,gid,order_id,amount,vn_amount,currency,payment_type,merchant,request_time,trace_id,status) values (?,?,?,?,?,?,?,?,?,?,?,?)",
                new Object[]{System.currentTimeMillis(), request.userId, request.gId, request.orderId, request.amount, request.vnAmount, request.currency,
                        request.paymentType, request.merchant, request.timestamp, request.traceId, status});
    }

    public void addVNUPayPaymentLog(RPCVnUPayToGame.Request request, int status) {
        getDbTool().getJdbcTemplate().update(
                "insert into  vn_payment_log (time,user_id,gid,order_id,amount,vn_amount,currency,payment_type,merchant,request_time,trace_id,status) values (?,?,?,?,?,?,?,?,?,?,?,?)",
                new Object[]{System.currentTimeMillis(), request.userId, request.gId, request.orderId, request.amount, request.vnAmount, request.currency,
                        request.paymentType, request.merchant, request.timestamp, request.traceId, status});
    }

    public ViewBattlePassCard createBattlePassCardView(UserInfo user) {
        BattlePassCardConf conf = PaymentConfManager.instance.getBattlePassConfByChannel(user.getLoginChannel());
        if (conf != null) {
            ViewBattlePassCard view = new ViewBattlePassCard();
            view.setConf(conf);
            if (user.isRMBClient()) {
                view.setPrice(conf.getRmbPrice());
            } else {
                view.setPrice(conf.getPrice());
            }
            view.setAOZCoinPrice(AOZCoinPayService.getAOZCoinFromUsd(conf.getPrice()));
            return view;
        } else {
            return null;
        }
    }
    public ViewNewBattlePassCard createNewBattlePassCardView(UserInfo user) {
        NewBattlePassCardConf conf = PaymentConfManager.instance.getNewBattlePassConfByChannel(user.getLoginChannel());
        if (conf != null) {
            ViewNewBattlePassCard view = new ViewNewBattlePassCard();
            view.setConf(conf);
            if (user.isRMBClient()) {
                view.setPrice(conf.getRmbPrice());
            } else {
                view.setPrice(conf.getPrice());
            }
            view.setAOZCoinPrice(AOZCoinPayService.getAOZCoinFromUsd(conf.getPrice()));
            return view;
        } else {
            return null;
        }
    }

    public ViewFourthAnniversaryBpPayment createFourthAnniversaryBpView(UserInfo user) {
        FourthAnniversaryBpPayConf bpPayConf = PaymentConfManager.instance.getFourthAnniversaryBpPayConf(user.getLoginChannel());
        if (bpPayConf != null) {
            ViewFourthAnniversaryBpPayment view = new ViewFourthAnniversaryBpPayment();
            view.setConf(bpPayConf);
            if (user.isRMBClient()) {
                view.setPrice(bpPayConf.getRmbPrice());
            } else {
                view.setPrice(bpPayConf.getPrice());
            }
            view.setAOZCoinPrice(AOZCoinPayService.getAOZCoinFromUsd(bpPayConf.getPrice()));
            return view;
        }
        return null;
    }

    public ViewTitanActivePayment createTitanActivePaymentView(UserInfo user) {
        TitanActivePaymentConf conf = PaymentConfManager.instance.getTitanActivePaymentConfByChannel(user.getLoginChannel());
        if (conf != null) {
            ViewTitanActivePayment view = new ViewTitanActivePayment();
            view.setConf(conf);
            if (user.isRMBClient()) {
                view.setPrice(conf.getRmbPrice());
            } else {
                view.setPrice(conf.getPrice());
            }
            view.setAOZCoinPrice(AOZCoinPayService.getAOZCoinFromUsd(conf.getPrice()));
            return view;
        }
        return null;
    }
    
    public List<ViewValleyWarPayment> createValleyWarPaymentView(UserInfo user) {
        List<ViewValleyWarPayment> confs = new ArrayList<ViewValleyWarPayment>();
        if (confs != null) {
            for (ValleyWarPaymentConf conf : PaymentConfManager.instance.getValleyWarPaymentConfByChannel(user.getLoginChannel())) {
                ViewValleyWarPayment userConf = new ViewValleyWarPayment();
                userConf.setConf(conf);
                if (user.isRMBClient()) {
                    userConf.setPrice(conf.getRmbPrice());
                } else {
                    userConf.setPrice(conf.getPrice());
                }
                userConf.setAOZCoinPrice(AOZCoinPayService.getAOZCoinFromUsd(conf.getPrice()));
                confs.add(userConf);
            }
        }
        return confs;
    }

    public List<ViewRoyalWarPayment> createRoyalWarPaymentView(UserInfo user) {
        List<ViewRoyalWarPayment> confs = new ArrayList<ViewRoyalWarPayment>();
        if (confs != null) {
            for (RoyalWarPayConf conf : PaymentConfManager.instance.getRoyalWarPayConfByChannel(user.getLoginChannel())) {
                ViewRoyalWarPayment userConf = new ViewRoyalWarPayment();
                userConf.setConf(conf);
                if (user.isRMBClient()) {
                    userConf.setPrice(conf.getRmbPrice());
                } else {
                    userConf.setPrice(conf.getPrice());
                }
                userConf.setAOZCoinPrice(AOZCoinPayService.getAOZCoinFromUsd(conf.getPrice()));
                confs.add(userConf);
            }
        }
        return confs;
    }

    public List<ViewSurvivalWarPayment> createSurvivalWarPaymentView(UserInfo user) {
        List<ViewSurvivalWarPayment> confs = new ArrayList<>();
        if (confs != null) {
            for (SurvivalWarPayConf conf : PaymentConfManager.instance.getSurvivalWarPayConfByChannel(user.getLoginChannel())) {
                ViewSurvivalWarPayment userConf = new ViewSurvivalWarPayment();
                userConf.setConf(conf);
                if (user.isRMBClient()) {
                    userConf.setPrice(conf.getRmbPrice());
                } else {
                    userConf.setPrice(conf.getPrice());
                }
                userConf.setAOZCoinPrice(AOZCoinPayService.getAOZCoinFromUsd(conf.getPrice()));
                confs.add(userConf);
            }
        }
        return confs;
    }

    public List<ViewTkWarPayment> createTkPaymentView(UserInfo user) {
        List<ViewTkWarPayment> confs = new ArrayList<>();
        if (confs != null) {
            for (TkWarPaymentConf conf : PaymentConfManager.instance.getTkWarPaymentConfByChannel(user.getLoginChannel())) {
                ViewTkWarPayment userConf = new ViewTkWarPayment();
                    userConf.setConf(conf);
                    if (user.isRMBClient()) {
                        userConf.setPrice(conf.getRmbPrice());
                    } else {
                        userConf.setPrice(conf.getPrice());
                    }
                    userConf.setAOZCoinPrice(AOZCoinPayService.getAOZCoinFromUsd(conf.getPrice()));
                    confs.add(userConf);
                }
        }
        return confs;
    }

    public List<ViewTkHuntTreasurePayment> createTkHuntTreasurePaymentView(UserInfo user) {
        List<ViewTkHuntTreasurePayment> confs = new ArrayList<>();
        if (confs != null) {
            for (TkHuntTreasurePaymentConf conf : PaymentConfManager.instance.getTkHuntTreasurePaymentConfByChannel(user.getLoginChannel())) {
                ViewTkHuntTreasurePayment userConf = new ViewTkHuntTreasurePayment();
                userConf.setConf(conf);
                if (user.isRMBClient()) {
                    userConf.setPrice(conf.getRmbPrice());
                } else {
                    userConf.setPrice(conf.getPrice());
                }
                userConf.setAOZCoinPrice(AOZCoinPayService.getAOZCoinFromUsd(conf.getPrice()));
                confs.add(userConf);

            }
        }
        return confs;
    }
    
    public List<ViewGroupPurchasingAlliancePayment> createGroupPurchasingAlliancePaymentView(UserInfo user) {
        List<ViewGroupPurchasingAlliancePayment> confs = Lists.newArrayList();
        for (GroupPurchasingAlliancePaymentConf conf : PaymentConfManager.instance.getGroupPurchasingAlliancePaymentConfByChannel(user.getLoginChannel())) {
            ViewGroupPurchasingAlliancePayment userConf = new ViewGroupPurchasingAlliancePayment();
            userConf.setConf(conf);
            if (user.isRMBClient()) {
                userConf.setPrice(conf.getRmbPrice());
            } else {
                userConf.setPrice(conf.getPrice());
            }
            userConf.setAOZCoinPrice(AOZCoinPayService.getAOZCoinFromUsd(conf.getPrice()));
            confs.add(userConf);
        }
        return confs;
    }
    
    public List<ViewGroupPurchasingServerPayment> createGroupPurchasingServerPaymentView(UserInfo user) {
        List<ViewGroupPurchasingServerPayment> confs = Lists.newArrayList();
        for (GroupPurchasingServerPaymentConf conf : PaymentConfManager.instance.getGroupPurchasingServerPaymentConfByChannel(user.getLoginChannel())) {
            ViewGroupPurchasingServerPayment userConf = new ViewGroupPurchasingServerPayment();
            userConf.setConf(conf);
            if (user.isRMBClient()) {
                userConf.setPrice(conf.getRmbPrice());
            } else {
                userConf.setPrice(conf.getPrice());
            }
            userConf.setAOZCoinPrice(AOZCoinPayService.getAOZCoinFromUsd(conf.getPrice()));
            confs.add(userConf);
        }
        return confs;
    } 
    
    public ViewAllianceBountyPayment createAllianceBountyPaymentView(UserInfo user) {
        AllianceBountyPaymentConf conf = PaymentConfManager.instance.getAllianceBountyPaymentConfByChannel(user.getLoginChannel());
        if (conf != null) {
            ViewAllianceBountyPayment view = new ViewAllianceBountyPayment();
            view.setConf(conf);
            if (user.isRMBClient()) {
                view.setPrice(conf.getRmbPrice());
            } else {
                view.setPrice(conf.getPrice());
            }
            view.setAOZCoinPrice(AOZCoinPayService.getAOZCoinFromUsd(conf.getPrice()));
            return view;
        }
        return null;
    }

    public ViewCumuLoginBuyItem createCumuLoginPaymentView(UserInfo user) {
        String paymentChannel = PaymentConfManager.instance.getPaymentChannel(user.getLoginChannel());
        CumuLoginPaymentConf paymentConf = PaymentConfManager.instance.getCumuLoginPaymentChannelMap().get(paymentChannel);
        if (paymentConf != null) {
            ViewCumuLoginBuyItem buyView = new ViewCumuLoginBuyItem();
            buyView.setConf(paymentConf);
            buyView.setAOZCoinPrice(AOZCoinPayService.getAOZCoinFromUsd(paymentConf.getPrice()));
            if (user.isRMBClient()) {
                buyView.setPrice(paymentConf.getRmbPrice());
            } else {
                buyView.setPrice(paymentConf.getPrice());
            }
            buyView.setType(paymentConf.getType());
            buyView.setUniqueId(user.getId() * 1000 + paymentConf.getType());
            return buyView;
        }
        return null;
    }

    public ViewAcCumuLoginBuyItem createAcCumuLoginPaymentView(UserInfo user) {
        String paymentChannel = PaymentConfManager.instance.getPaymentChannel(user.getLoginChannel());
        AcCumuLoginPaymentConf paymentConf = PaymentConfManager.instance.getAcCumuLoginPaymentChannelMap().get(paymentChannel);
        if (paymentConf != null) {
            ViewAcCumuLoginBuyItem buyView = new ViewAcCumuLoginBuyItem();
            buyView.setConf(paymentConf);
            buyView.setAOZCoinPrice(AOZCoinPayService.getAOZCoinFromUsd(paymentConf.getPrice()));
            if (user.isRMBClient()) {
                buyView.setPrice(paymentConf.getRmbPrice());
            } else {
                buyView.setPrice(paymentConf.getPrice());
            }
            buyView.setType(paymentConf.getType());
            buyView.setUniqueId(user.getId() * 1000 + paymentConf.getType());
            return buyView;
        }
        return null;
    }

    public ViewBigHitBuyItem createBigHitPaymentView(UserInfo user) {
        String paymentChannel = PaymentConfManager.instance.getPaymentChannel(user.getLoginChannel());
        BigHitPaymentConf paymentConf = PaymentConfManager.instance.getBigHitPaymentChannelMap().get(paymentChannel);
        if (paymentConf != null) {
            ViewBigHitBuyItem buyView = new ViewBigHitBuyItem();
            buyView.setConf(paymentConf);
            buyView.setAOZCoinPrice(AOZCoinPayService.getAOZCoinFromUsd(paymentConf.getPrice()));
            if (user.isRMBClient()) {
                buyView.setPrice(paymentConf.getRmbPrice());
            } else {
                buyView.setPrice(paymentConf.getPrice());
            }
            buyView.setType(paymentConf.getType());
            buyView.setUniqueId(user.getId() * 1000 + paymentConf.getType());
            return buyView;
        }
        return null;
    }

    public List<ViewConstructPayment> createConstructPaymentView(UserInfo user) {
        List<ConstructPayConf> confList = PaymentConfManager.instance.getConstructPayConfChannelList(user.getLoginChannel());
        List<ViewConstructPayment> views = Lists.newArrayList();
        BuildAct act = BuildActivityDataManager.instance.getCurAct();
        BuildActivityConf activityConf = null;
        if (act != null) {
            activityConf = act.getActConf();
        }
        for (ConstructPayConf conf : confList) {
            ViewConstructPayment view = new ViewConstructPayment();
            view.setConf(conf);
            view.setAozPrice(AOZCoinPayService.getAOZCoinFromUsd(conf.getPrice()));
            if (user.isRMBClient()) {
                view.setPrice(conf.getRmbPrice());
            } else {
                view.setPrice(conf.getPrice());
            }
            views.add(view);
            if (activityConf != null) {
                view.setPayCount(getActivityPaidCount(user.getId(), activityConf.getBase().getId(), conf.getGid()));
            }
        }
        return views;
    }

    public List<ViewTrialPayment> createTrialPaymentView(UserInfo user) {
        List<TrialPaymentConf> confList = PaymentConfManager.instance.getTrialPaymentConfChannelList(user.getLoginChannel());
        EmergencyTrainingActivityConf activityConf = EmergencyTrainingActivityManager.instance.getCurrentConf();
        List<ViewTrialPayment> views = Lists.newArrayList();
        for (TrialPaymentConf conf : confList) {
            ViewTrialPayment view = new ViewTrialPayment();
            view.setConf(conf);
            view.setAozPrice(AOZCoinPayService.getAOZCoinFromUsd(conf.getPrice()));
            if (user.isRMBClient()) {
                view.setPrice(conf.getRmbPrice());
            } else {
                view.setPrice(conf.getPrice());
            }
            views.add(view);
            if (activityConf != null) {
                view.setPayCount(getActivityPaidCount(user.getId(), activityConf.id(), conf.getGid()));
            }
        }
        return views;
    }

    public ViewUraniumWishCardPayment createUraniumWishCardPaymentView(UserInfo user) {
        UraniumWishCardPayConf conf = PaymentConfManager.instance.getUraniumWishCardPayConf(user.getLoginChannel());
        if (conf == null) {
            return null;
        }
        ViewUraniumWishCardPayment view = new ViewUraniumWishCardPayment();
        view.setConf(conf);
        view.setAozPrice(AOZCoinPayService.getAOZCoinFromUsd(conf.getPrice()));
        UraniumWishCardActivityConf currentConf = UraniumWishCardActivityManager.instance.getCurrentConf();
        if (currentConf != null) {
            view.setRewards(Lists.newArrayList(currentConf.getPayRewards()));
        }
        if (user.isRMBClient()) {
            view.setPrice(conf.getRmbPrice());
        } else {
            view.setPrice(conf.getPrice());
        }
        return view;
    }

    public List<ViewHeroLotteryPayment> createHeroLotteryPaymentView(UserInfo user) {
        List<HeroLotteryPayConf> payConfs = PaymentConfManager.instance.getHeroLotteryPayConfs(user.getLoginChannel());
        List<ViewHeroLotteryPayment> views = Lists.newArrayList();
        HeroLotteryActivityConf activityConf = HeroLotteryActivityManager.instance.getCurrentConf();
        for (HeroLotteryPayConf conf : payConfs) {
            ViewHeroLotteryPayment view = new ViewHeroLotteryPayment();
            view.setConf(conf);
            view.setAozPrice(AOZCoinPayService.getAOZCoinFromUsd(conf.getPrice()));
            if (user.isRMBClient()) {
                view.setPrice(conf.getRmbPrice());
            } else {
                view.setPrice(conf.getPrice());
            }
            views.add(view);
            if (activityConf != null) {
                view.setPaidCount(getActivityPaidCount(user.getId(), activityConf.id(), conf.getGid()));
            }
        }
        return views;
    }

    public List<ViewLuckyDrawPayment> createLuckyDrawPaymentView(UserInfo user) {
        List<LuckyDrawPayConf> confList = PaymentConfManager.instance.getLuckyDrawPayConfChannelList(user.getLoginChannel());
        List<ViewLuckyDrawPayment> views = Lists.newArrayList();
        LuckyDrawActivityConf activityConf = LuckyDrawActivityManager.instance.getCurrentActivity();
        for (LuckyDrawPayConf conf : confList) {
            ViewLuckyDrawPayment view = new ViewLuckyDrawPayment();
            view.setConf(conf);
            view.setAozPrice(AOZCoinPayService.getAOZCoinFromUsd(conf.getPrice()));
            if (user.isRMBClient()) {
                view.setPrice(conf.getRmbPrice());
            } else {
                view.setPrice(conf.getPrice());
            }
            views.add(view);
            if (activityConf != null) {
                view.setPayCount(getActivityPaidCount(user.getId(), activityConf.getId(), conf.getGid()));
            }
        }
        return views;
    }

    public List<ViewSTWarHospitalPayment> createSTWarHospitalPaymentView(UserInfo user) {
        List<STWarHospitalPayConf> confList = PaymentConfManager.instance.getSTWarHospitalPayConfChannelList(user.getLoginChannel());
        List<ViewSTWarHospitalPayment> views = Lists.newArrayList();

        for (STWarHospitalPayConf conf : confList) {
            ViewSTWarHospitalPayment view = new ViewSTWarHospitalPayment();
            view.setConf(conf);
            view.setAozPrice(AOZCoinPayService.getAOZCoinFromUsd(conf.getPrice()));
            if (user.isRMBClient()) {
                view.setPrice(conf.getRmbPrice());
            } else {
                view.setPrice(conf.getPrice());
            }
            views.add(view);
            view.setPayCount(getDailyPaidCount(user.getId(), conf.getGid(), Time.nowInt()));
        }
        return views;
    }

    public List<ViewMainCityBPPayment> createMainCityBPPaymentView(UserInfo user) {
        List<MainCityBPPayConf> confList = PaymentConfManager.instance.getMainCityBPPayConfChannelList(user.getLoginChannel());
        List<ViewMainCityBPPayment> views = Lists.newArrayList();
        for (MainCityBPPayConf conf : confList) {
            ViewMainCityBPPayment view = new ViewMainCityBPPayment();
            view.setConf(conf);
            view.setAozPrice(AOZCoinPayService.getAOZCoinFromUsd(conf.getPrice()));
            if (user.isRMBClient()) {
                view.setPrice(conf.getRmbPrice());
            } else {
                view.setPrice(conf.getPrice());
            }
            views.add(view);
        }
        return views;
    }

    public List<ViewMonopolyPayment> createMonopolyPaymentView(UserInfo user) {
        List<MonopolyPayConf> confList = PaymentConfManager.instance.getMonopolyPayConfChannelList(user.getLoginChannel());
        List<ViewMonopolyPayment> views = Lists.newArrayList();
        MonopolyConf activityConf = MonopolyManager.instance.getCurrentActivityConf();
        for (MonopolyPayConf conf : confList) {
            ViewMonopolyPayment view = new ViewMonopolyPayment();
            view.setConf(conf);
            view.setAozPrice(AOZCoinPayService.getAOZCoinFromUsd(conf.getPrice()));
            if (user.isRMBClient()) {
                view.setPrice(conf.getRmbPrice());
            } else {
                view.setPrice(conf.getPrice());
            }
            views.add(view);
            if (activityConf != null) {
                view.setPayCount(getActivityPaidCount(user.getId(), activityConf.getBase().getId(), conf.getGid()));
            } else {
                view.setPayCount(0);
            }
        }
        return views;
    }

    public List<ViewUnrivaledTalentPayment> createUnrivaledTalentPaymentView(UserInfo user) {
        List<UnrivaledTalentPayConf> confList = PaymentConfManager.instance.getUnrivaledTalentPayConfChannelList(user.getLoginChannel());
        List<ViewUnrivaledTalentPayment> views = Lists.newArrayList();
        if (confList != null && !confList.isEmpty()) {
            for (UnrivaledTalentPayConf conf : confList) {
                ViewUnrivaledTalentPayment view = new ViewUnrivaledTalentPayment();
                view.setConf(conf);
                view.setAozPrice(AOZCoinPayService.getAOZCoinFromUsd(conf.getPrice()));
                if (user.isRMBClient()) {
                    view.setPrice(conf.getRmbPrice());
                } else {
                    view.setPrice(conf.getPrice());
                }
                views.add(view);
            }
        } else {
            // Safe fallback for channels without XML entries (e.g., local sandbox/dev): map super talents 3001..3005
            float[] prices = new float[] { 2.99f, 4.99f, 9.99f, 14.99f, 19.99f };
            String ch = user.getLoginChannel() != null ? user.getLoginChannel() : "sandbox";
            for (int i = 0; i < prices.length; i++) {
                int gid = com.camelgames.doomsdayserver.gameplay13885.Phase5MinigameService.UNCHARTED_TALENT_PAY_GID_BASE + i;
                int tid = com.camelgames.doomsdayserver.gameplay13885.Phase5MinigameService.UNCHARTED_TALENT_SUPER_ID_BASE + i;
                ViewUnrivaledTalentPayment view = new ViewUnrivaledTalentPayment();
                view.setFallback(gid, ch, "com.camelgames.aoz.uncharted.talent" + (i + 1), tid);
                view.setPrice(prices[i]);
                view.setAozPrice(AOZCoinPayService.getAOZCoinFromUsd(prices[i]));
                views.add(view);
            }
        }
        return views;
    }

    public List<ViewInCityWarPayment> createInCityWarPaymentView(UserInfo user) {
        List<InCityWarPayConf> confList = PaymentConfManager.instance.getInCityWarPayConfChannelList(user.getLoginChannel());
        if (confList == null) {
            LoggerService.debug("user {} createInCityWarPaymentView channel {} is null.", user.getId(), user.getLoginChannel());
            confList = Lists.newArrayList();
        }
        List<ViewInCityWarPayment> views = Lists.newArrayList();
        InCityWarActivityConf activityConf = InCityWarActivityManager.instance.getCurrentActivityConf();
        for (InCityWarPayConf conf : confList) {
            ViewInCityWarPayment view = new ViewInCityWarPayment();
            view.setConf(conf);
            view.setAozPrice(AOZCoinPayService.getAOZCoinFromUsd(conf.getPrice()));
            if (user.isRMBClient()) {
                view.setPrice(conf.getRmbPrice());
            } else {
                view.setPrice(conf.getPrice());
            }
            views.add(view);
            if (activityConf != null) {
                view.setPayCount(getActivityPaidCount(user.getId(), activityConf.id(), conf.getGid()));
            } else {
                view.setPayCount(0);
            }
        }
        return views;
    }

    // 捕鱼的高级渔网
    public ViewCatchFishPayment createCatchFishPaymentView(UserInfo user) {
        CatchFishPayConf conf = PaymentConfManager.instance.getCatchFishPayConf(user.getLoginChannel());
        if (conf == null) {
            return null;
        }
        ViewCatchFishPayment view = new ViewCatchFishPayment();
        view.setConf(conf);
        view.setAozPrice(AOZCoinPayService.getAOZCoinFromUsd(conf.getPrice()));
        if (user.isRMBClient()) {
            view.setPrice(conf.getRmbPrice());
        } else {
            view.setPrice(conf.getPrice());
        }
        return view;
    }
    
    // 捕鱼的饵料
    public List<ViewCatchFishFoodPayment> createCatchFishFoodPaymentView(UserInfo user) {
        List<CatchFishFoodPayConf> confList = PaymentConfManager.instance.getCatchFishFoodPayConfChannelList(user.getLoginChannel());
        List<ViewCatchFishFoodPayment> viewList = Lists.newArrayList();
        for (CatchFishFoodPayConf conf : confList) {
            ViewCatchFishFoodPayment view = new ViewCatchFishFoodPayment();
            view.setConf(conf);
            view.setAozCoinPrice(AOZCoinPayService.getAOZCoinFromUsd(conf.getPrice()));
            if (user.isRMBClient()) {
                view.setPrice(conf.getRmbPrice());
            } else {
                view.setPrice(conf.getPrice());
            }
            viewList.add(view);
        }
        return viewList;
    }

    public List<ViewCollectHeroPayment> createCollectHeroPaymentView(UserInfo user) {
        List<CollectHeroPayConf> confList = PaymentConfManager.instance.getCollectHeroPayConfList(user.getLoginChannel());
        List<ViewCollectHeroPayment> viewList = Lists.newArrayList();
        CollectHeroActivityConf actConf = CollectHeroActivityManager.instance.getCurrentActConf();
        for (CollectHeroPayConf conf : confList) {
            ViewCollectHeroPayment view = new ViewCollectHeroPayment();
            view.setConf(conf);
            view.setAOZCoinPrice(AOZCoinPayService.getAOZCoinFromUsd(conf.getPrice()));
            if (user.isRMBClient()) {
                view.setPrice(conf.getRmbPrice());
            } else {
                view.setPrice(conf.getPrice());
            }
            if (actConf != null) {
                view.setPayCount(getActivityPaidCount(user.getId(), actConf.id(), conf.getGid()));
            }
            viewList.add(view);
        }
        return viewList;
    }

    public ViewSignBattlePassPayment createSignBattlePassPaymentView(UserInfo user) {
        SignBattlePassPayConf conf = PaymentConfManager.instance.getSignBattlePassPayConf(user.getLoginChannel());
        if (conf == null) {
            return null;
        }
        FifthAnniversaryBpConf bpConf = FifthAnniversaryBpActivityManager.instance.getCurrentActConf();
        if (bpConf == null) {
            return null;
        }
        int paidCount = PaymentService.instance.getActivityPaidCount(user.getId(), bpConf.id(), conf.getGid());
        if (paidCount == 0) {
            ViewSignBattlePassPayment view = new ViewSignBattlePassPayment();
            view.setConf(conf);
            view.setAozPrice(AOZCoinPayService.getAOZCoinFromUsd(conf.getPrice()));
            if (user.isRMBClient()) {
                view.setPrice(conf.getRmbPrice());
            } else {
                view.setPrice(conf.getPrice());
            }
            return view;
        }
        return null;
    }

    public List<ViewFifthAnniversaryGiveFlowerPayment> createFifthAnniversaryPaymentView(UserInfo user) {
        List<ViewFifthAnniversaryGiveFlowerPayment> views = Lists.newArrayList();
        FifthAnniversaryGiveFlowerConf conf = FifthAnniversaryGiveFlowerActivityManager.instance.getCurrentActConf();
        if (conf != null) {
            List<FifthAnniversaryGiveFlowerPayConf> payConfs = PaymentConfManager.instance.getFifthAnniversaryGiveFlowerPayConfList(user.getLoginChannel());
            UserFifthAnniversaryGiveFlowerActivity activity = FifthAnniversaryGiveFlowerService.getInstance().getUserFifthAnniversaryGiveFlowerActivity(user.getId(), conf.id());
            for (FifthAnniversaryGiveFlowerPayConf payConf : payConfs) {
                if (payConf.getDailyCount() > activity.payCount(payConf.getGid())) {
                    ViewFifthAnniversaryGiveFlowerPayment view = new ViewFifthAnniversaryGiveFlowerPayment();
                    view.setConf(payConf);
                    view.setAOZCoinPrice(AOZCoinPayService.getAOZCoinFromUsd(payConf.getPrice()));
                    if (user.isRMBClient()) {
                        view.setPrice(payConf.getRmbPrice());
                    } else {
                        view.setPrice(payConf.getPrice());
                    }
                    view.setPayCount(payConf.getDailyCount() - getActivityPaidCount(user.getId(), conf.id(), payConf.getGid()));
                    views.add(view);
                }
            }
        }
        return views;
    }

    public List<ViewUnrivaledMonthlyPayment> createUnrivaledMonthlyPaymentView(UserInfo user) {
        List<ViewUnrivaledMonthlyPayment> views = Lists.newArrayList();
        UnrivaledMonthlyActivityConf conf = UnrivaledMonthlyActivityManager.instance.getCurAct();
        if (conf != null) {
            List<UnrivaledMonthlyPayConf> payConfs = PaymentConfManager.instance.getUnrivaledMonthlyPayConfList(user.getLoginChannel());
            UserUnrivaledMonthlyActivity activity = UnrivaledMonthlyActivityService.instance.queryUserUnrivaledMonthlyActivity(user.getId(), conf.getId());
            for (UnrivaledMonthlyPayConf payConf : payConfs) {
                if (activity == null || payConf.getDailyCount() > activity.payCount(payConf.getGid())) {
                    ViewUnrivaledMonthlyPayment view = new ViewUnrivaledMonthlyPayment();
                    view.setConf(payConf);
                    view.setAOZCoinPrice(AOZCoinPayService.getAOZCoinFromUsd(payConf.getPrice()));
                    if (user.isRMBClient()) {
                        view.setPrice(payConf.getRmbPrice());
                    } else {
                        view.setPrice(payConf.getPrice());
                    }
                    views.add(view);
                }
            }
        }
        return views;
    }

    public List<ViewExpeditionWarPreparePayment> createExpeditionWarPaymentView(UserInfo user) {
        List<ViewExpeditionWarPreparePayment> views = Lists.newArrayList();
        ExpeditionWar war = ExpeditionWarService.instance.getCurrentWar();
        if (Objects.nonNull(war)) {
            ExpeditionWarActivityConf conf = ExpeditionWarActivityManager.instance.getActById(war.getActivityId());
            if (Objects.nonNull(conf) && conf.isPrepareValid(war.getFight1()) && user.hasAlliance()) {
                ExpeditionWarPrepareGameUser gameUser = ExpeditionWarPrepareService.instance.getExpeditionWarUser(user.getId(), war.getId());
                if (Objects.isNull(gameUser)) {
                    gameUser = ExpeditionWarPrepareService.instance.createPrepareUser(user.getId(), war, conf);
                }
                List<ExpeditionWarPreparePaymentConf> payConfs = PaymentConfManager.instance.getExpeditionWarPreparePayConfList(user.getLoginChannel());
                List<ExpeditionWarActivityConf.PrepareTaskConf> payTask = conf.getPaidTasks();
                for (ExpeditionWarPreparePaymentConf payConf : payConfs) {
                    for (ExpeditionWarActivityConf.PrepareTaskConf taskConf : payTask) {
                        if (payConf.getTaskType() == taskConf.getTargetCount()) {
                            int leftCount = payConf.getCount() - gameUser.getPayGids().getOrDefault(payConf.getGid(), 0);
                            ViewExpeditionWarPreparePayment view = new ViewExpeditionWarPreparePayment();
                            view.setConf(payConf);
                            view.setAOZCoinPrice(AOZCoinPayService.getAOZCoinFromUsd(payConf.getPrice()));
                            view.setLeftCount(leftCount);
                            if (user.isRMBClient()) {
                                view.setPrice(payConf.getRmbPrice());
                            } else {
                                view.setPrice(payConf.getPrice());
                            }
                            views.add(view);
                        }
                    }
                }
            }
        }
        return views;
    }

    public RPCGetFreePackage.Response getFreePackage(UserInfo user, PackagePaymentConf conf) {
        int groupId = conf.getGid() / 10;
        PackagePaymentConfGroup confGroup = PaymentConfManager.instance.getPackagePaymentConfsByChannel(conf.getPaymentChannel()).get(groupId);

        int currentIndex = 0;
        int[] groupLiveTimes = confGroup.getLiveTimes();
        int groupLiveStartTime = groupLiveTimes[0];
        int groupLiveEndTime = groupLiveTimes[1];
        if (confGroup.isLoopGroup()) {
            currentIndex = getMaxPaidPackagePaymentOrderInCurrentValidTime(user.getId(), confGroup.getActivityId(), confGroup.getGid(), groupLiveStartTime,
                    groupLiveEndTime, confGroup.hasFreeItem());
        } else {
            currentIndex = getMaxPaidPackagePaymentOrder(user.getId(), confGroup.getActivityId(), confGroup.getGid(), confGroup.hasFreeItem());
        }

        Assertion.isTrue(conf.getSubIndex() > currentIndex, RPCErrorType.ErrorDataError,
                "free package already get!user=%d, groupId=%d, conf=%d, confSubIndex=%d, crrentIndex=%d!", user.getId(), groupId, conf.getGid(),
                conf.getSubIndex(), currentIndex);

        RewardService.getInstance().giveReward(user, GlobalType.mojo.id(), conf.getMojo());
        RequestContext.closeRewardLog();
        RewardService.getInstance().giveRewards(user, conf.getRewards());
        RequestContext.openRewardLog();
        int itemMojo = addPackageRewardLogs(user, conf.getRewards());

        PaymentPackageFreeRecord record = new PaymentPackageFreeRecord();
        record.setCreateTime(Time.nowLong());
        record.setPaymentChannel(conf.getPaymentChannel());
        record.setUserId(user.getId());
        record.setGid(conf.getGid());
        record.setServerId(ConstantConfig.server_id);
        record.setPackageType(conf.getType());
        record.setCityLevel(CityService.instance.getCityLevel(user.getId()));
        record.setUserLevel(user.getLevel());
        record.setMojo(conf.getMojo());
        record.setPackageActivityId(confGroup.getActivityId());
        record.setPackageRewards(conf.getRewards());
        record.setItemMojo(itemMojo);

        ActivityBaseConf baseConf = ActivityConfManager.instance.getActivityBaseConf(confGroup.getActivityId());
        if (baseConf != null) {
            record.setActName(baseConf.getName());
        }
        record.setIp(AccountExtService.instance.getUserIp(user.getId()));
        record.setDeviceId(user.getDeviceId());
        getDbTool().save(record);

        CommonResponse.addDeleteView(user.getId(), ViewPackagePaymentItem.class, conf.getGid());

        RPCGetFreePackage.Response response = new RPCGetFreePackage.Response();
        response.mojo = conf.getMojo();
        response.rewards = conf.getRewards();
        return response;
    }
    
    
    public void updateUserPackagePaymentConfs(long userId) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        if (user != null && user.isLocalUser()) {
            CommonResponse.getMessage(user.getId()).getAll().pacakgePaymentConfs = PaymentService.instance.getUserPackagePaymentConf(user, null);
        }
    }

    private ViewPaymentResult payValleyWarSuccess(PaymentOrder order) {
        UserInfo user = AccountService.instance.getUserInfo(order.getUserId());
        ValleyWarActivityConf activityConf = ValleyWarActivityManager.instance.getRecentConf();
        Assertion.isTrue(activityConf != null, RPCErrorType.ErrorActivityEnded, "Valley war activity closed");
        long activityId = activityConf.getBase().getId();
        ValleyWarPaymentConf conf = PaymentConfManager.instance.getValleyWarPaymentConf(order.getConfKey());
        List<Reward> rewards = Lists.newArrayList();
        RewardService.getInstance().giveReward(user, GlobalType.ValleyWarShopCoin.id(), conf.getCoin());
        ValleyWarService.instance.addUserScore(user.getId(), conf.getCoin());
        RewardUtil.combine(rewards, new Reward(GlobalType.ValleyWarShopCoin.id(), conf.getCoin()));
        if (conf.getRewards().size() > 0) {
            RewardService.getInstance().giveRewards(user, conf.getRewards());
            rewards = RewardUtil.combine(rewards, conf.getRewards());
        }
        PaymentRecord record = buildCommonPaymentRecord(order);
        record.setActName("主宰荣誉");
        record.setPackageActivityId(activityId);
        record.setIp(AccountExtService.instance.getUserIp(user.getId()));
        record.setDeviceId(user.getDeviceId());
        createPaymentRecord(record);
        ContinuePayService.instance.recordPay(record);
        Mails.sendPaymentRecordMail(PaymentType.valleyWar, record, "");
        ViewPaymentResult paymentResult = buildPaymentResult(user, record);
        paymentResult.rewards = RewardUtil.toList(rewards);
        ValleyWarService.instance.log(order.getUserId(), OperateValleyWarLogType.Pay, conf.getCoin());
        return paymentResult;
    }

    private ViewPaymentResult payRoyalWarSuccess(PaymentOrder order) {
        UserInfo user = AccountService.instance.getUserInfo(order.getUserId());
        RoyalWarActivityConf activityConf = RoyalWarActivityManager.instance.getRecentConf();
        Assertion.isTrue(activityConf != null, RPCErrorType.ErrorActivityEnded, "Royal war activity closed");
        long activityId = activityConf.getBase().getId();
        RoyalWarPayConf conf = PaymentConfManager.instance.getRoyalWarPaymentConf(order.getConfKey());
        List<Reward> rewards = Lists.newArrayList();
        RewardService.getInstance().giveReward(user, GlobalType.itemRWCoin.id(), conf.getCoin());
        RoyalWarService.instance.paySuccess(user.getId(), conf.getCoin());
        RewardUtil.combine(rewards, new Reward(GlobalType.itemRWCoin.id(), conf.getCoin()));
        if (conf.getRewards().size() > 0) {
            RewardService.getInstance().giveRewards(user, conf.getRewards());
            rewards = RewardUtil.combine(rewards, conf.getRewards());
        }
        PaymentRecord record = buildCommonPaymentRecord(order);
        record.setActName("吃鸡行动");
        record.setPackageActivityId(activityId);
        record.setIp(AccountExtService.instance.getUserIp(user.getId()));
        record.setDeviceId(user.getDeviceId());
        createPaymentRecord(record);
        ContinuePayService.instance.recordPay(record);
        Mails.sendPaymentRecordMail(PaymentType.royalWar, record, "");
        ViewPaymentResult paymentResult = buildPaymentResult(user, record);
        paymentResult.rewards = RewardUtil.toList(rewards);
        return paymentResult;
    }

    private ViewPaymentResult payTkWarSuccess(PaymentOrder order) {
        UserInfo user = AccountService.instance.getUserInfo(order.getUserId());
        ThreeKingdomActivityConf activityConf = ThreeKingdomActivityManager.instance.getRecentConf();
        Assertion.isTrue(activityConf != null, RPCErrorType.ErrorActivityEnded, "Valley war activity closed");
        long activityId = activityConf.getBase().getId();
        TkWarPaymentConf conf = PaymentConfManager.instance.getTkWarPaymentConf(order.getConfKey());
        List<Reward> rewards = Lists.newArrayList();
        RewardService.getInstance().giveReward(user, GlobalType.tkWarShopCoin.id(), conf.getCoin());
        ThreeKingdomService.instance.addUserCoinScore(user.getId(), conf.getCoin());
        RewardUtil.combine(rewards, new Reward(GlobalType.tkWarShopCoin.id(), conf.getCoin()));
        if (conf.getRewards().size() > 0) {
            RewardService.getInstance().giveRewards(user, conf.getRewards());
            rewards = RewardUtil.combine(rewards, conf.getRewards());
        }
        PaymentRecord record = buildCommonPaymentRecord(order);
        record.setActName("三国争霸");
        record.setPackageActivityId(activityId);
        record.setIp(AccountExtService.instance.getUserIp(user.getId()));
        record.setDeviceId(user.getDeviceId());
        createPaymentRecord(record);
        ContinuePayService.instance.recordPay(record);
        Mails.sendPaymentRecordMail(PaymentType.threeKingdomWar, record, "");
        ViewPaymentResult paymentResult = buildPaymentResult(user, record);
        paymentResult.rewards = RewardUtil.toList(rewards);
        ThreeKingdomService.instance.log(order.getUserId(), OperateTkWarLogType.Pay, conf.getCoin());
        return paymentResult;
    }

    private ViewPaymentResult payTkHuntTreasureSuccess(PaymentOrder order) {
        UserInfo user = AccountService.instance.getUserInfo(order.getUserId());
        ThreeKingdomActivityConf activityConf = ThreeKingdomActivityManager.instance.getRecentConf();
        Assertion.isTrue(activityConf != null, RPCErrorType.ErrorActivityEnded, "tk  activity closed");
        long activityId = activityConf.getBase().getId();
        TkHuntTreasurePaymentConf conf = PaymentConfManager.instance.getTkHuntTreasurePaymentConf(order.getConfKey());

        ThreeKingdomService.instance.addUserScore(user, conf.getRewards().get(0).getCount());

        PaymentRecord record = buildCommonPaymentRecord(order);
        record.setActName("三国探宝购买");
        record.setPackageActivityId(activityId);
        record.setIp(AccountExtService.instance.getUserIp(user.getId()));
        record.setDeviceId(user.getDeviceId());
        createPaymentRecord(record);
        ContinuePayService.instance.recordPay(record);
        Mails.sendPaymentRecordMail(PaymentType.tkHuntTreasure, record, "");
        ViewPaymentResult paymentResult = buildPaymentResult(user, record);
        paymentResult.rewards = RewardUtil.toList(conf.getRewards());
        ThreeKingdomService.instance.log(order.getUserId(), OperateTkWarLogType.HuntTreasure, conf.getRewards().get(0).getCount());
        return paymentResult;
    }
    
    private ViewPaymentResult payGroupPurchasingAllianceSuccess(PaymentOrder order) {
        UserInfo user = AccountService.instance.getUserInfo(order.getUserId());
        GroupPurchasingAct act = GroupPurchasingDataManager.instance.getCurAct();
        Assertion.isTrue(act != null, RPCErrorType.ErrorActivityEnded, "group purchasing activity closed");
        GroupPurchasingActivityConf activityConf = act.getActConf();
        Assertion.isTrue(activityConf != null, RPCErrorType.ErrorActivityEnded, "group purchasing activity closed");
        long activityId = activityConf.getBase().getId();
        GroupPurchasingAlliancePaymentConf conf = PaymentConfManager.instance.getGroupPurchasingAlliancePaymentConf(order.getConfKey());
        List<Reward> rewards = conf.getRewards();
        RewardService.getInstance().giveRewards(user, rewards);
        GroupPurchasingUserScore score = GroupPurchasingService.instance.findUserScore(activityId, user.getId());
        score.setAlliancePay(true);
        GroupPurchasingService.instance.update(score);
        PaymentRecord record = buildCommonPaymentRecord(order);
        record.setActName("团购联盟");
        record.setPackageActivityId(activityId);
        record.setIp(AccountExtService.instance.getUserIp(user.getId()));
        record.setDeviceId(user.getDeviceId());
        createPaymentRecord(record);
        ContinuePayService.instance.recordPay(record);
        Mails.sendPaymentRecordMail(PaymentType.groupPurchasingAlliance, record, "");
        ViewPaymentResult paymentResult = buildPaymentResult(user, record);
        paymentResult.rewards = RewardUtil.toList(rewards);
        return paymentResult;
    }
    
    private ViewPaymentResult payGroupPurchasingServerSuccess(PaymentOrder order) {
        UserInfo user = AccountService.instance.getUserInfo(order.getUserId());
        GroupPurchasingAct act = GroupPurchasingDataManager.instance.getCurAct();
        Assertion.isTrue(act != null, RPCErrorType.ErrorActivityEnded, "group purchasing activity closed");
        GroupPurchasingActivityConf activityConf = act.getActConf();
        Assertion.isTrue(activityConf != null, RPCErrorType.ErrorActivityEnded, "group purchasing activity closed");
        long activityId = activityConf.getBase().getId();
        GroupPurchasingServerPaymentConf conf = PaymentConfManager.instance.getGroupPurchasingServerPaymentConf(order.getConfKey());
        List<Reward> rewards = conf.getRewards();
        RewardService.getInstance().giveRewards(user, rewards);
        GroupPurchasingUserScore score = GroupPurchasingService.instance.findUserScore(activityId, user.getId());
        score.setServerPay(true);
        GroupPurchasingService.instance.update(score);
        PaymentRecord record = buildCommonPaymentRecord(order);
        record.setActName("团购服务器");
        record.setPackageActivityId(activityId);
        record.setIp(AccountExtService.instance.getUserIp(user.getId()));
        record.setDeviceId(user.getDeviceId());
        createPaymentRecord(record);
        ContinuePayService.instance.recordPay(record);
        Mails.sendPaymentRecordMail(PaymentType.groupPurchasingServer, record, "");
        ViewPaymentResult paymentResult = buildPaymentResult(user, record);
        paymentResult.rewards = RewardUtil.toList(rewards);
        return paymentResult;
    }

    private ViewPaymentResult payCatchFishFoodSuccess(PaymentOrder order) {
        UserInfo user = AccountService.instance.getUserInfo(order.getUserId());
        CatchFishActivityConf actConf = CatchFishActivityManager.instance.getCurrentActConf();
        Assertion.isTrue(actConf != null, RPCErrorType.ErrorActivityEnded, "catch fish activity end.");
        long aid = actConf.getBase().getId();
        CatchFishFoodPayConf conf = PaymentConfManager.instance.getCatchFishFoodPayConfMap().get(order.getConfKey());
        
        List<Reward> rewards = Lists.newArrayList(new Reward(GlobalType.itemCatchFishFood.id(), conf.getFishFoodNum()));
        RewardService.getInstance().giveRewards(user, rewards);
        UserCatchFishAct userAct = CatchFishActivityService.instance.getOrCreateUserCatchFishAct(user, aid);
        userAct.addCatchExp(conf.getFishFoodNum() * actConf.getExpCnt(), actConf);
        CatchFishActivityService.instance.update(userAct);
        ConnectLineActivityService.instance.recordTaskProgress(user.getId(), TaskTypeEnum.CatchFishBuyFishFood.id(), conf.getFishFoodNum());
        
        PaymentRecord record = buildCommonPaymentRecord(order);
        record.setActName("捕鱼活动饵料");
        record.setPackageActivityId(aid);
        record.setIp(AccountExtService.instance.getUserIp(user.getId()));
        record.setDeviceId(user.getDeviceId());
        createPaymentRecord(record);
        ContinuePayService.instance.recordPay(record);
        Mails.sendPaymentRecordMail(PaymentType.catchFishFood, record, "");
        ViewPaymentResult paymentResult = buildPaymentResult(user, record);
        paymentResult.rewards = RewardUtil.toList(rewards);
        return paymentResult;
    }

    private ViewPaymentResult payCatchFishSuccess(PaymentOrder order) {
        UserInfo user = AccountService.instance.getUserInfo(order.getUserId());
        CatchFishActivityConf actConf = CatchFishActivityManager.instance.getCurrentActConf();
        Assertion.isTrue(actConf != null, RPCErrorType.ErrorActivityEnded, "catch fish activity end.");
        long aid = actConf.getBase().getId();
        CatchFishPayConf conf = PaymentConfManager.instance.getCatchFishPayConfMap().get(order.getConfKey());
        
        UserCatchFishAct userAct = CatchFishActivityService.instance.getOrCreateUserCatchFishAct(user, aid);
        Assertion.isTrue(userAct.getFishMapType() < conf.getBuyCount(), RPCErrorType.ErrorPackageExist, "user %d already buy catch fish map.", user.getId());
        userAct.setFishMapType(1);
        CatchFishActivityService.instance.update(userAct);
        ConnectLineActivityService.instance.recordTaskProgress(user.getId(), TaskTypeEnum.CatchFishBuyFishMap.id(), 1);
        
        PaymentRecord record = buildCommonPaymentRecord(order);
        record.setActName("捕鱼活动高级渔网");
        record.setPackageActivityId(aid);
        record.setIp(AccountExtService.instance.getUserIp(user.getId()));
        record.setDeviceId(user.getDeviceId());
        createPaymentRecord(record);
        ContinuePayService.instance.recordPay(record);
        Mails.sendPaymentRecordMail(PaymentType.catchFish, record, "");
        ViewPaymentResult paymentResult = buildPaymentResult(user, record);
        //paymentResult.rewards = RewardUtil.toList(rewards);
        return paymentResult;
    }

    private ViewPaymentResult payForthAnniversaryBpSuccess(PaymentOrder order) {
        UserInfo user = AccountService.instance.getUserInfo(order.getUserId());
        FourthAnniversaryBpConf actConf = FourthAnniversaryBpActivityManager.instance.getCurrentActConf();
        Assertion.notNull(actConf, RPCErrorType.ErrorActivityEnded, "user {} 4th anniversary BP is end.", user.getId());
        UserFourthAnniversaryBpAct userAct = FourthAnniversaryBpActivityService.instance.getOrCreateUserForthAnniversaryBpAct(user.getId(), actConf.id());
        userAct.setUnlockSenior(true);
        userAct.addTips(1);
        FourthAnniversaryBpActivityService.instance.update(userAct);

        PaymentRecord record = buildCommonPaymentRecord(order);
        record.setActName("4周年限定BP");
        record.setIp(AccountExtService.instance.getUserIp(user.getId()));
        record.setDeviceId(user.getDeviceId());
        record.setPackageActivityId(actConf.id());
        createPaymentRecord(record);
        ViewPaymentResult paymentResult = buildPaymentResult(user, record);
        return paymentResult;
    }

    private ViewPaymentResult payCollectHeroSuccess(PaymentOrder order) {
        UserInfo user = AccountService.instance.getUserInfo(order.getUserId());
        CollectHeroActivityConf actConf = CollectHeroActivityManager.instance.getCurrentActConf();
        Assertion.isTrue(actConf != null, RPCErrorType.ErrorActivityEnded, "catch fish activity end.");
        long aid = actConf.getBase().getId();
        CollectHeroPayConf conf = PaymentConfManager.instance.getCollectHeroPayConfMap().get(order.getConfKey());

        RewardService.getInstance().giveRewards(user, conf.getRewards());

        PaymentRecord record = buildCommonPaymentRecord(order);
        record.setActName("特别行动礼包");
        record.setPackageActivityId(aid);
        record.setIp(AccountExtService.instance.getUserIp(user.getId()));
        record.setDeviceId(user.getDeviceId());
        createPaymentRecord(record);
        ContinuePayService.instance.recordPay(record);
        CommonResponse.getUpdate(user.getId()).collectHeroPayments = createCollectHeroPaymentView(user);
        CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
        Mails.sendPaymentRecordMail(PaymentType.collectHero, record, "");
        ViewPaymentResult paymentResult = buildPaymentResult(user, record);
        paymentResult.rewards = RewardUtil.toList(conf.getRewards());
        return paymentResult;
    }
    
    private ViewPaymentResult convertDuplicatePayment(UserInfo user, PaymentOrder order, int coin, Map<GlobalType, Integer> oldAOZCoinMap) {
        RewardService.getInstance().giveReward(user, GlobalType.aozCoin.id(), coin);
        order.setOldAOZCoinMap(oldAOZCoinMap);
        PaymentRecord record = buildCommonPaymentRecord(order);
        record.setGid(AOZCoinPayService.payDuplicateGid); // 重复购买特殊礼包id
        record.setAozCoins(coin);
        record.setActName(AOZCoinPayService.payDuplicate);
        record.setIp(AccountExtService.instance.getUserIp(user.getId()));
        record.setDeviceId(user.getDeviceId());
        createPaymentRecord(record);
        ContinuePayService.instance.recordPay(record);
        Mails.sendDuplicatePaymentMail(user, coin);
        ViewPaymentResult paymentResult = buildPaymentResult(user, record);
        return paymentResult;
    }
    
    private ViewPaymentResult payAOZCoinSuccess(PaymentOrder order) {
        UserInfo user = AccountService.instance.getUserInfo(order.getUserId());
        AOZCoinPaymentConf conf = PaymentConfManager.instance.getAOZCoinConfByConfKey(order.getConfKey());
        RewardService.getInstance().giveReward(user, GlobalType.aozCoin.id(), conf.getCoin());
        PaymentRecord record = buildCommonPaymentRecord(order);
        record.setAozCoins(conf.getCoin());
        record.setActName("代币礼包");
        record.setIp(AccountExtService.instance.getUserIp(user.getId()));
        record.setDeviceId(user.getDeviceId());
        createPaymentRecord(record);
        ContinuePayService.instance.recordPay(record);
        Mails.sendPaymentRecordMail(PaymentType.aozCoin, record, "");

        ViewPaymentResult paymentResult = buildPaymentResult(user, record);
        return paymentResult;
    }

    private ViewPaymentResult payAOZCoinExSuccess(PaymentOrder order) {
        UserInfo user = AccountService.instance.getUserInfo(order.getUserId());
        AOZCoinExPaymentConf conf = PaymentConfManager.instance.getAOZCoinExConfByConfKey(order.getConfKey());
        List<Reward> rewards = Lists.newArrayList();
        RewardUtil.combine(rewards, new Reward(GlobalType.aozCoin.id(), conf.getCoin()));
        if (conf.getRewards() != null && conf.getRewards().size() > 0) {
            rewards = RewardUtil.combine(rewards, conf.getRewards());
        }
        RewardService.getInstance().giveRewards(user, rewards);
        PaymentRecord record = buildCommonPaymentRecord(order);
        record.setActName("代币活动礼包");
        record.setIp(AccountExtService.instance.getUserIp(user.getId()));
        record.setDeviceId(user.getDeviceId());
        List<Reward> packageReward = Lists.newArrayList();
        for (Reward reward : rewards) {
            if (!GlobalType.isAOZCoin(reward.getId())) {
                packageReward.add(reward);
            }
        }
        if (packageReward.size() > 0) {
            record.setPackageRewards(packageReward);
        }
        createPaymentRecord(record);
        ContinuePayService.instance.recordPay(record);
        Mails.sendPaymentRecordMail(PaymentType.aozCoinEx, record, "");
        CommonResponse.getUpdate(user.getId()).aozCoinExPaymentConfs = PaymentService.instance.getUserAOZCoinExPaymentConfs(user);
        ViewPaymentResult paymentResult = buildPaymentResult(user, record);
        return paymentResult;
    }
    
    public void addUserAOZCoinLog(long userId, String gameOrderId, int aozCoinChange, int freeAozCoinChange, int gmAozCoinChange) {
        if (aozCoinChange == 0 && freeAozCoinChange == 0 && gmAozCoinChange == 0) {
            return;
        }
        UserAOZCoinLog log = new UserAOZCoinLog();
        log.setUserId(userId);
        log.setGameOrderId(gameOrderId);
        log.setAozCoin(aozCoinChange);
        log.setFreeAOZCoin(freeAozCoinChange);
        log.setGmAOZCoin(gmAozCoinChange);
        log.setDateId(Time.getDateId(Time.nowLong()));
        log.setServerId(ConstantConfig.server_id);
        log.setUuidStr(UUID.randomUUID().toString().replace("-", ""));
        log.setSyncState(false);
        this.getStorageManager().create(log);
    }
    
    public void addUserFlameRefundLog(long userId, String gameOrderId, int refundFlame, int refundFreeFlame, int refundGmFlame) {
        if (refundGmFlame == 0 && refundFreeFlame == 0 && refundFlame == 0) {
            return;
        }
        UserAOZCoinLog log = new UserAOZCoinLog();
        log.setUserId(userId);
        log.setGameOrderId(gameOrderId);
        log.setAozCoin(0);
        log.setFreeAOZCoin(0);
        log.setGmAOZCoin(0);
        log.setDateId(Time.getDateId(Time.nowLong()));
        log.setServerId(ConstantConfig.server_id);
        log.setUuidStr(UUID.randomUUID().toString().replace("-", ""));
        log.setSyncState(false);
        log.setRefundAOZCoin(refundFlame);
        log.setRefundFreeAOZCoin(refundFreeFlame);
        log.setRefundGmAOZCoin(refundGmFlame);
        this.getStorageManager().create(log);
    }
    
    public void addUserAOZCoinLog(UserInfo user, String gameOrderId, Map<GlobalType, Integer> oldAOZCoinMap) {
        int aozCoinChange = user.getAozCoin() - oldAOZCoinMap.get(GlobalType.aozCoin);
        int freeAozCoinChange = user.getFreeAozCoin() - oldAOZCoinMap.get(GlobalType.freeAozCoin);
        int gmAozCoinChange = user.getGmAozCoin() - oldAOZCoinMap.get(GlobalType.gmAozCoin);
        addUserAOZCoinLog(user.getId(), gameOrderId, aozCoinChange, freeAozCoinChange, gmAozCoinChange);
    }
    
    public void updateUserFlamgLogSyncState(List<Long> ids) {
        if (ids.isEmpty()) {
            return;
        }
        this.storageManager.getDbTool().executeUpdate("update " + UserAOZCoinLog.EntryTableName + " set sync_state=true where id in (" + GameUtility.convertListToString(ids) + ")", new Object[] {});
    }

    public List<UserAOZCoinLog> findUserFlameLogs(long userId) {
        return this.storageManager.query(UserAOZCoinLog.class, userId);
    }
    
    /**
     * 这个方法调用要特别注意:不走缓存,循环内调用,对于大R来说有上万比订单,耗CPU和内存
     */
    public List<PaymentRecord> queryPaymentRecordsWithSql(UserInfo user) {
        return this.getDbTool().queryList("select * from " + PaymentRecord.EntryTableName + " where user_id=" + user.getId(), PaymentRecord.class, new Object[] {});
    }
    
    private ViewPaymentResult payWebPay(PaymentOrder order, String invitationCode) {
        UserInfo user = AccountService.instance.getUserInfo(order.getUserId());

        WebPayConf conf = PaymentConfManager.instance.getWebPayConfMap().get(order.getGid());
        int payAmount = 0;
        if (conf.getFlame() > 0) {
            RewardService.getInstance().giveReward(user, GlobalType.aozCoin.id(), conf.getFlame());
            payAmount += conf.getFlame();
        }
        if (conf.getFreeflame() > 0) {
            RewardService.getInstance().giveReward(user, GlobalType.freeAozCoin.id(), conf.getFreeflame());
            payAmount += conf.getFreeflame();
        }

        WebPayBonusActivityConf actConf = WebPayBonusActivityManager.instance.getCurrentActivityConf();
        if (actConf != null) {
            if (actConf.getBonuses().containsKey(order.getGid())) {
                UserWebPayBonusLog log = WebPayBonusActivityService.instance.getOrCreateLog(order.getUserId(), actConf.getBase().getId());
                if (!log.getPaid().contains(order.getGid())) {
                    BonusConf bonusConf = actConf.getBonuses().get(order.getGid());
                    RewardService.getInstance().giveReward(user, GlobalType.freeAozCoin.id(), bonusConf.getBonus());
//                    payAmount += bonusConf.getBonus(); // AOZ-14558 【网页累充】首充返利赠送的币不计入累充-服务器
                    log.addPaid(order.getGid());
                    ActivityService.instance.update(log);
                }
            }
        }
        AccumulateWebActivityManager.instance.processWebPay(user, payAmount, order.getPaymentChannel());
        WebPaymentMonthlyActivityManager.instance.processWebPay(user, false, order.getPaymentChannel());
        WebPaymentInvitationActivityManager.instance.processInvitation(user, invitationCode);
        WebPaymentLotteryActivityService.instance.processWebPayment(user.getId(), payAmount);

        PaymentRecord record = buildCommonPaymentRecord(order);
        record.setActName("代币礼包");
        record.setIp(AccountExtService.instance.getUserIp(user.getId()));
        record.setDeviceId(user.getDeviceId());
        createPaymentRecord(record);

        Mails.sendPaymentRecordMail(PaymentType.aozCoin, record, "");

        ViewPaymentResult paymentResult = buildPaymentResult(user, record);
        return paymentResult;
    }

    private ViewPaymentResult payWebPackSuccess(PaymentOrder order) {
        UserInfo user = AccountService.instance.getUserInfo(order.getUserId());

        WebGiftPayConf payConf = PaymentConfManager.instance.getWebGiftPayConfMap().get(order.getGid());
        List<Reward> giveRewards = Lists.newArrayList(payConf.getRewards());
        if (payConf.getFreeflame() > 0) {
            giveRewards.add(new Reward(GlobalType.freeAozCoin.id(), 0, payConf.getFreeflame()));
        }
        RewardService.getInstance().giveRewards(user, payConf.getRewards());

        WebPaymentPackActivityConf activityConf = WebPaymentPackActivityManager.instance.getCurrentActConf();
        Assertion.notNull(activityConf, RPCErrorType.ErrorActivityEnded, "web payment pack activity end. userId: %d", user.getId());
        UserWebPaymentPackActivity userActivity = WebPaymentPackActivityService.instance.getUserWebPaymentPackActivity(user.getId(), activityConf.getBase().getId());
        if (userActivity == null) {
            userActivity = WebPaymentPackActivityService.instance.createUserWebPaymentPackActivity(user.getId(), activityConf.getBase().getId());
        }
        Map<Integer, Integer> buyCount = userActivity.getBuyCount();
        buyCount.put(order.getGid(), buyCount.getOrDefault(order.getGid(), 0) + 1);
        WebPaymentPackActivityService.instance.updateUserWebPaymentPackActivity(userActivity);

        PaymentRecord record = buildCommonPaymentRecord(order);
        record.setActName("网页礼包");
        record.setPackageActivityId(activityConf.getBase().getId());
        record.setPackageRewards(giveRewards);
        record.setIp(AccountExtService.instance.getUserIp(user.getId()));
        record.setDeviceId(user.getDeviceId());
        createPaymentRecord(record);

        Mails.sendPaymentRecordMail(PaymentType.webPayPack, record, "");
        ViewPaymentResult paymentResult = buildPaymentResult(user, record);
        return paymentResult;
    }

    private ViewPaymentResult payExpeditionWarPrepareSuccess(PaymentOrder order) {
        UserInfo user = AccountService.instance.getUserInfo(order.getUserId());
        ExpeditionWar war = ExpeditionWarService.instance.getCurrentWar();
        Assertion.notNull(war, RPCErrorType.ErrorDataError, "no expedition war can not pay.");
        ExpeditionWarActivityConf activityConf = ExpeditionWarActivityManager.instance.getActById(war.getActivityId());
        Assertion.notNull(activityConf, RPCErrorType.ErrorDataError, "no expedition war activity conf can not pay.");
        ExpeditionWarPreparePaymentConf payConf = PaymentConfManager.instance.getExpeditionWarPreparePayConfMap().get(order.getConfKey());
        List<Reward> rewards = payConf.getRewards();
        RewardService.getInstance().giveRewards(user, rewards);
        ExpeditionWarPrepareService.instance.processPay(user.getId(), payConf.getGid(), war, activityConf);
        PaymentRecord record = buildCommonPaymentRecord(order);
        // 为了不影响payment_record表的审计，mojo和free_mojo字段都置为0
        record.setMojo(0);
        record.setFreeMojo(0);
        record.setActName("远征备战");
        record.setIp(AccountExtService.instance.getUserIp(user.getId()));
        record.setDeviceId(user.getDeviceId());
        record.setPackageActivityId(war.getActivityId());
        createPaymentRecord(record);
        ViewPaymentResult paymentResult = buildPaymentResult(user, record);
        paymentResult.rewards.addAll(RewardUtil.toList(rewards));
        // 增加活动奖励的积分展示
        List<Reward> showReward = ExpeditionWarPrepareService.instance.recordPrepareTask(user.getId(), TaskTypeEnum.PayExpeditionPrepare, payConf.getTaskType());
        paymentResult.rewards.addAll(RewardUtil.toList(showReward));
        Mails.sendPaymentRecordMail(PaymentType.expeditionPrepare, record, "");
        CommonResponse.getUpdate(user.getId()).viewExpeditionWarPreparePayment = createExpeditionWarPaymentView(user);
        return paymentResult;
    }

}
