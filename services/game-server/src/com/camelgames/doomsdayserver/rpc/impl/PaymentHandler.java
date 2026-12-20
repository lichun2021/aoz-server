package com.camelgames.doomsdayserver.rpc.impl;

import com.camelgames.Assertion;
import com.camelgames.ChannelUtil;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.PaymentType;
import com.camelgames.doomsdayserver.GameEnums.TitanStatus;
import com.camelgames.doomsdayserver.bean.FadeCardInfo;
import com.camelgames.doomsdayserver.bean.GameErrorLog;
import com.camelgames.doomsdayserver.bean.MonthCardInfo;
import com.camelgames.doomsdayserver.bean.PaymentOrder;
import com.camelgames.doomsdayserver.bean.Titan;
import com.camelgames.doomsdayserver.bean.UraniumCardInfo;
import com.camelgames.doomsdayserver.bean.UserCityCode;
import com.camelgames.doomsdayserver.bean.UserDevice;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserInfoExt;
import com.camelgames.doomsdayserver.bean.WeekCardInfo;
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
import com.camelgames.doomsdayserver.bean.activity.common.NewLotteryActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.RoyalWarActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.SurvivalWarActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.UnrivaledMonthlyActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.ValleyWarActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.WebPaymentPackActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.threekingdom.ThreeKingdomActivityConf;
import com.camelgames.doomsdayserver.bean.activity.dungeonexplorer.UserDungeonPayDetail;
import com.camelgames.doomsdayserver.bean.activity.user.UserAllianceBountyActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserBattlePassActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserCatchFishAct;
import com.camelgames.doomsdayserver.bean.activity.user.UserFifthAnniversaryGiveFlowerActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserFourthAnniversaryBpAct;
import com.camelgames.doomsdayserver.bean.activity.user.UserMainCityBPActInfo;
import com.camelgames.doomsdayserver.bean.activity.user.UserUraniumWishCard;
import com.camelgames.doomsdayserver.bean.activity.user.UserWebPaymentPackActivity;
import com.camelgames.doomsdayserver.bean.newminigame.UserUnrivaledMonthlyActivity;
import com.camelgames.doomsdayserver.bean.newminigame.UserUnrivaledTalent;
import com.camelgames.doomsdayserver.buildActivity.BuildActivityDataManager;
import com.camelgames.doomsdayserver.buildActivity.bean.centerdb.BuildAct;
import com.camelgames.doomsdayserver.configs.AOZCoinExPaymentConf;
import com.camelgames.doomsdayserver.configs.AOZCoinPaymentConf;
import com.camelgames.doomsdayserver.configs.CatchFishActivityConf;
import com.camelgames.doomsdayserver.configs.CatchFishFoodPayConf;
import com.camelgames.doomsdayserver.configs.CatchFishPayConf;
import com.camelgames.doomsdayserver.configs.CollectHeroActivityConf;
import com.camelgames.doomsdayserver.configs.CollectHeroPayConf;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.ConstructPayConf;
import com.camelgames.doomsdayserver.configs.EmergencyTrainingActivityConf;
import com.camelgames.doomsdayserver.configs.ExpeditionWarPreparePaymentConf;
import com.camelgames.doomsdayserver.configs.FadeCardConf;
import com.camelgames.doomsdayserver.configs.FifthAnniversaryGiveFlowerPayConf;
import com.camelgames.doomsdayserver.configs.FourthAnniversaryBpPayConf;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GroupPurchasingAlliancePaymentConf;
import com.camelgames.doomsdayserver.configs.GroupPurchasingServerPaymentConf;
import com.camelgames.doomsdayserver.configs.HandOfMidasConf;
import com.camelgames.doomsdayserver.configs.HeroLotteryActivityConf;
import com.camelgames.doomsdayserver.configs.HeroLotteryPayConf;
import com.camelgames.doomsdayserver.configs.InCityWarPayConf;
import com.camelgames.doomsdayserver.configs.LuckyDrawPayConf;
import com.camelgames.doomsdayserver.configs.MojoPaymentConf;
import com.camelgames.doomsdayserver.configs.MonopolyPayConf;
import com.camelgames.doomsdayserver.configs.NewLotteryTicketPaymentConf;
import com.camelgames.doomsdayserver.configs.PackagePaymentConf;
import com.camelgames.doomsdayserver.configs.PaymentConf;
import com.camelgames.doomsdayserver.configs.PaymentConfManager;
import com.camelgames.doomsdayserver.configs.RoyalWarPayConf;
import com.camelgames.doomsdayserver.configs.STWarHospitalPayConf;
import com.camelgames.doomsdayserver.configs.SignBattlePassPayConf;
import com.camelgames.doomsdayserver.configs.SurvivalWarPayConf;
import com.camelgames.doomsdayserver.configs.TitanActivePaymentConf;
import com.camelgames.doomsdayserver.configs.TkWarPaymentConf;
import com.camelgames.doomsdayserver.configs.TrialPaymentConf;
import com.camelgames.doomsdayserver.configs.UnrivaledMonthlyPayConf;
import com.camelgames.doomsdayserver.configs.UnrivaledTalentPayConf;
import com.camelgames.doomsdayserver.configs.UraniumWishCardActivityConf;
import com.camelgames.doomsdayserver.configs.UraniumWishCardPayConf;
import com.camelgames.doomsdayserver.configs.ValleyWarPaymentConf;
import com.camelgames.doomsdayserver.configs.WebGiftPayConf;
import com.camelgames.doomsdayserver.configs.WebPayConf;
import com.camelgames.doomsdayserver.configs.WeekCardConf;
import com.camelgames.doomsdayserver.configs.actcollectionfornewuser.AcCumuLoginActivityConf;
import com.camelgames.doomsdayserver.configs.actcollectionfornewuser.AcCumuLoginPaymentConf;
import com.camelgames.doomsdayserver.configs.blackfriday.BigHitActivityConf;
import com.camelgames.doomsdayserver.configs.blackfriday.BigHitPaymentConf;
import com.camelgames.doomsdayserver.configs.blackfriday.CumuLoginActivityConf;
import com.camelgames.doomsdayserver.configs.blackfriday.CumuLoginPaymentConf;
import com.camelgames.doomsdayserver.configs.fifthanniversary.FifthAnniversaryBpConf;
import com.camelgames.doomsdayserver.configs.fifthanniversary.FifthAnniversaryGiveFlowerConf;
import com.camelgames.doomsdayserver.configs.fourthanniversary.FourthAnniversaryBpConf;
import com.camelgames.doomsdayserver.configs.newminigame.UnrivaledGameTalentConf;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionWarService;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWar;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWarPrepareGameUser;
import com.camelgames.doomsdayserver.grouppurchasing.GroupPurchasingDataManager;
import com.camelgames.doomsdayserver.grouppurchasing.GroupPurchasingService;
import com.camelgames.doomsdayserver.grouppurchasing.bean.centerdb.GroupPurchasingAct;
import com.camelgames.doomsdayserver.grouppurchasing.bean.gamedb.GroupPurchasingAllianceScore;
import com.camelgames.doomsdayserver.grouppurchasing.bean.gamedb.GroupPurchasingUserScore;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCCamelPaymentReceipt;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCDouyinPaymentReceipt;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCCreatePaymentOrder;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetFreePackage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGiveMonthCardReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGiveWeekCardReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPay3PartyReceipt;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCRecordErrorPayment;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCVnUpayCreatePaymentOrder;
import com.camelgames.doomsdayserver.royalwar.RoyalWarService;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalWar;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.AOZCoinPayService;
import com.camelgames.doomsdayserver.service.AccountExtService;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.AllianceBountyActivityService;
import com.camelgames.doomsdayserver.service.BattlePassService;
import com.camelgames.doomsdayserver.service.CatchFishActivityService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.ExpeditionWarPrepareService;
import com.camelgames.doomsdayserver.service.FadeCardService;
import com.camelgames.doomsdayserver.service.FifthAnniversaryGiveFlowerService;
import com.camelgames.doomsdayserver.service.FourthAnniversaryBpActivityService;
import com.camelgames.doomsdayserver.service.GSService;
import com.camelgames.doomsdayserver.service.MainCityBPActivityService;
import com.camelgames.doomsdayserver.service.OpenCustomActivityService;
import com.camelgames.doomsdayserver.service.OpenFundActivityService;
import com.camelgames.doomsdayserver.service.PaymentService;
import com.camelgames.doomsdayserver.service.SystemConfigService;
import com.camelgames.doomsdayserver.service.TitanService;
import com.camelgames.doomsdayserver.service.UraniumCardService;
import com.camelgames.doomsdayserver.service.UraniumWishCardActivityService;
import com.camelgames.doomsdayserver.service.UserCityCodeService;
import com.camelgames.doomsdayserver.service.UserDeviceService;
import com.camelgames.doomsdayserver.service.ValveManager;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.service.WeChatPayService;
import com.camelgames.doomsdayserver.service.WebPaymentPackActivityService;
import com.camelgames.doomsdayserver.service.WeekCardService;
import com.camelgames.doomsdayserver.service.actcollectionfornewuser.AcCumuLoginActivityService;
import com.camelgames.doomsdayserver.service.activity.common.AllianceBountyActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.BattlePassActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.CatchFishActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.CollectHeroActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.EmergencyTrainingActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.ExpeditionWarActivityConf;
import com.camelgames.doomsdayserver.service.activity.common.ExpeditionWarActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.FifthAnniversaryBpActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.FifthAnniversaryGiveFlowerActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.FourthAnniversaryBpActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.HeroLotteryActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.InCityWarActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.LuckyDrawActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.MainCityBPActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.MonopolyManager;
import com.camelgames.doomsdayserver.service.activity.common.NewLotteryActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.RoyalWarActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.SurvivalWarActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.UnrivaledMonthlyActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.UraniumWishCardActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.ValleyWarActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.WebPaymentPackActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.actcollectionfornewuser.AcCumuLoginActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.blackfriday.BigHitActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.blackfriday.CumuLoginActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.threekingdom.ThreeKingdomActivityManager;
import com.camelgames.doomsdayserver.service.blackfriday.BigHitActivityService;
import com.camelgames.doomsdayserver.service.blackfriday.CumuLoginActivityService;
import com.camelgames.doomsdayserver.service.dungeonexplorer.DungeonExplorerService;
import com.camelgames.doomsdayserver.service.newminigame.UnrivaledMonthlyActivityService;
import com.camelgames.doomsdayserver.service.newminigame.UserNewMiniGameService;
import com.camelgames.doomsdayserver.survivalwar.SurvivalWarDataManager;
import com.camelgames.doomsdayserver.survivalwar.SurvivalWarService;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalAct;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWar;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.WorldMessageManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.internalrpc.RPCPaymentReceipt;
import com.camelgames.messages.view.ViewReceiptResult;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.tools.LoggerService;
import com.camelgames.tools.Time;
import com.google.common.collect.Interner;
import com.google.common.collect.Interners;
import org.apache.commons.lang.StringUtils;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

@RPCAnnotation
public class PaymentHandler {

    @RPCMethodAnnotation
    public RPCCreatePaymentOrder.Response createPaymentOrder(RequestContext context, RPCCreatePaymentOrder.Request request) {
        if (!com.camelgames.PaymentDelivery.external() &&
                (!com.camelgames.PaymentDelivery.local() || request==null || request.payType!=null))
            throw RPCExceptions.error(RPCErrorType.ErrorDataError,"Only local purchases are available");
        PaymentService.checkOrderCurrency(request.displayCurrency, request.currencyType);
        UserInfo user = context.getUser();
        if (GSService.instance.isCNGroup(ConstantConfig.server_id)) {
            if (user.isCNIOSClientRegister() || user.isCNGoogleClientRegister()) {
                Assertion.isTrue(user.isCNIOSClient() || user.isCNGoogleClient(),
                        "user register cn & current channel not cn!user=%d, register channel=%s, current channel=%s", user.getId(), user.getRegisterChannel(),
                        user.getLoginChannel());
            }
        }
        // 马甲包注册用户只能在国服主包登录后支付
        if (StringUtils.equals(user.getRegisterChannel(), ChannelUtil.camel_google_zhaoz)) {
            Assertion.isTrue(StringUtils.equals(user.getLoginChannel(), ChannelUtil.camel_google_cn), 
                    "user register zhaoz & current channel not google cn!user=%d, register channel=%s, current channel=%s", user.getId(), user.getRegisterChannel(),
                    user.getLoginChannel());
        }
        // 新马甲包注册用户只能在新包登录或者中文包登录后支付
        if (StringUtils.equals(user.getRegisterChannel(), ChannelUtil.camel_google_cn_wenming)) {
            Assertion.isTrue(StringUtils.equals(user.getLoginChannel(), ChannelUtil.camel_google_cn_wenming) || ChannelUtil.isCNIOSClient(user.getLoginChannel()) || ChannelUtil.isCNGoogleClient(user.getLoginChannel()), 
                    "user register cn_wenming & current channel not cn!user=%d, register channel=%s, current channel=%s", user.getId(), user.getRegisterChannel(),
                    user.getLoginChannel());
        }
        String confKey = PaymentService.instance.getUserPaymentConfKey(user.getId(), request.gid);
        if (PaymentConfManager.instance.getPaymentConf(confKey) == null
                && com.camelgames.doomsdayserver.gameplay13885.SandboxPayment13885Service.isEnabled()) {
            return com.camelgames.doomsdayserver.gameplay13885.SandboxPayment13885Service.instance.createSandboxOrder(user, request);
        }
        PaymentType payType = PaymentConfManager.instance.getPaymentType(confKey);
        if (ValveManager.instance.isOpenCamelAppGalleryDaiChong()) {
            if (payType != PaymentType.aozCoin) {
                PaymentConf conf = PaymentConfManager.instance.getPaymentConf(confKey);
                int coin = AOZCoinPayService.getAOZCoinFromUsd(conf.getPrice());
                if (coin > user.getAOZCoinAndFreeAOZCoin()) {
                    if (user.isCamelAppgalleryLogin()) {
                        Assertion.isTrue(user.isCamelAppgalleryRegister(),
                                "user register not camel_appgallery & current channel camel_appgallery!user=%d, register channel=%s, current channel=%s",
                                user.getId(), user.getRegisterChannel(), user.getLoginChannel());
                    }
                }
            }
        }

        UserInfoExt ext = AccountExtService.instance.findById(UserInfoExt.class, user.getId());
        if (ValveManager.instance.needCheckTrustDevice(user.getLoginChannel())) { // 登录渠道是否需要检查信任设备和ip
            if (ValveManager.instance.getTrustDeviceTime() > 0) { // 设置了信任设备时长
                UserDevice userDevice = UserDeviceService.instance.findUserDevice(user.getId());
                UserDeviceService.instance.checkTrustDevice(user.getId()); // 刷新信任设备
                if (userDevice != null) {
                    if (!StringUtils.equals(userDevice.getRegisterDevice(), ext.getCurrentDeviceId())) { // 用户注册设备和当前设备不一致 需要检查
                        if (!userDevice.isTrustDevice(ext.getCurrentDeviceId()) && !UserDeviceService.instance.isInTrustDevicePool(user.getId(), ext.getCurrentDeviceId())) {
                            // 当前设备不是信任设备且不在信任设备池中 需要进一步判断ip区域
                            if (!UserCityCodeService.instance.checkTrustCity(user.getId()) && !UserCityCodeService.instance.isInTrustCityCodePool(user.getId())) {
                                // 用户当前所在城市不是信任城市并且不在信任城市池中
                                if (ValveManager.instance.getCheckPaymentOrder() == 1) {
                                    // 只记录当前有问题的用户
                                    WorldUser wu = WorldUserManager.getInstance().getUserRead(user.getId());
                                    UserCityCode userCity = UserCityCodeService.instance.findUserCity(user.getId());
                                    Set<String> trustCityCode = UserCityCodeService.instance.getTrustCityCode(user.getId());
                                    String param =
                                            "current code:" + (userCity != null ? userCity.getCurrentCityCode() : "null") + " trust code:[" + StringUtils.join(trustCityCode,
                                                    ",") + "]";
                                    RewardLog log = new RewardLog(wu.getCityLevel(), 0, param);
                                    log.setLogName("exception_payment_order");
                                    RequestContext.addRewardLog(user.getId(), log);
                                } else if (ValveManager.instance.getCheckPaymentOrder() == 2) {
                                    // 拦截
                                    throw RPCExceptions.error(RPCErrorType.ErrorTrustDevice1);
                                }
                            }

                        }
                    }
                }
            }
        }

        switch (PaymentConfManager.instance.getPaymentType(confKey)) {
        case monthcard:
            MonthCardInfo monthCardInfo = PaymentService.instance.getMonthCardInfo(user.getId());
            if (monthCardInfo != null && monthCardInfo.getLeftDays() > 0) {
                throw RPCExceptions.error(RPCErrorType.ErrorMonthCardExist);
            }
            break;
        case uraniumcard:
            UraniumCardInfo uraniumCardInfo = UraniumCardService.instance.getUraniumCardInfo(user.getId());
            if (uraniumCardInfo != null && uraniumCardInfo.getLeftDays() > 0) {
                throw RPCExceptions.error(RPCErrorType.ErrorMonthCardExist);
            }
            WorldUser wu = WorldUserManager.getInstance().getUserRead(user.getId());
            Assertion.isTrue(wu.getCityLevel() >= GlobalConf.instance.getUraniumMineCardShowlv(), RPCErrorType.ErrorBuyUraniumCardCityLevelLimit, 
                    "user city level %d can't buy uraniumcard", wu.getCityLevel());
            break;
        case pack:
            PackagePaymentConf packageConf = PaymentConfManager.instance.getPackagePaymentConf(confKey);
            Assertion.isTrue(!packageConf.isFree(), RPCErrorType.ErrorDataError, "package payment is free!gid=%d", packageConf.getGid());
            if (!packageConf.isCyclePackage() && PaymentService.instance.isPackagePaid(user.getId(), packageConf)) {
                throw RPCExceptions.error(RPCErrorType.ErrorPackageExist);
            }
            if (packageConf.getShowTab() == 2 && !PaymentService.instance.needCheckConfigItem(packageConf)) {
                PackagePaymentConf.PackagePaymentConfGroup group = PaymentConfManager.instance.getPackagePaymentConfGroup(packageConf.getPaymentChannel(), packageConf.getGid() / 10);
                if (group != null && group.isLoopGroup()) {
                    int currentIndex = 0;
                    int[] groupLiveTimes = group.getLiveTimes();
                    int groupLiveStartTime = groupLiveTimes[0];
                    int groupLiveEndTime = groupLiveTimes[1];
                    currentIndex = PaymentService.instance.getMaxPaidPackagePaymentOrderInCurrentValidTime(user.getId(), group.getActivityId(), group.getGid(), groupLiveStartTime,
                            groupLiveEndTime, group.hasFreeItem());
                    if (packageConf.getSubIndex() != currentIndex + 1) {
                        CommonResponse.getMessage(user.getId()).getAll().pacakgePaymentConfs = PaymentService.instance.getUserPackagePaymentConf(user, null);
                        Assertion.isTrue(false, RPCErrorType.ErrorDataError, "package paid error. need to pay previous pack. packageGid: %d, currentIndex: %d, subIndex: %d", packageConf.getGid(), currentIndex, packageConf.getSubIndex());
                    }
                }
            }
            break;
        case mojo:
            MojoPaymentConf conf = PaymentConfManager.instance.getMojoPaymentConf(confKey);
            if (conf.getDailyCount() > 0 && PaymentService.instance.getDailyPaidCount(user.getId(), request.gid, Time.nowInt()) >= conf.getDailyCount()) {
                throw RPCExceptions.error(RPCErrorType.ErrorPaidTooMuchMojoPack);
            }
            break;
        case newLotteryTicket:
            NewLotteryTicketPaymentConf lotteryConf = PaymentConfManager.instance.getNewLotteryPaymentConf(confKey);
            NewLotteryActivityConf actConf = NewLotteryActivityManager.instance.getRecentConf();
            Assertion.isTrue(actConf != null, RPCErrorType.ErrorActivityEnded, "new lottery activity closed");
            if (lotteryConf.getDailyCount() > 0 && PaymentService.instance.getActivityPaidCount(user.getId(), actConf.getBase().getId(), request.gid) >= lotteryConf.getDailyCount()) {
                throw RPCExceptions.error(RPCErrorType.ErrorPaidTooMuchNewLotteryPack);
            }
            break;
        case custom:
            if (OpenCustomActivityService.instance.hasExistCustomPack(user.getId(), request.gid)) {
                throw RPCExceptions.error(RPCErrorType.ErrorCustomPackExists);
            }
            break;
        case weekcard: {
            WeekCardConf weekCardConf = PaymentConfManager.instance.getWeekCardConfByGid(request.gid);
            Assertion.notNull(weekCardConf, RPCErrorType.ErrorDataError, "user %d weekcard conf %d is null", user.getId(), request.gid);
            int cityLevel = CityService.instance.getCityLevel(user.getId());
            Assertion.isTrue(weekCardConf.getCityLevel() <= cityLevel, RPCErrorType.ErrorDataError, "user %d weekcard need level %d current level %d",
                    user.getId(), request.gid, weekCardConf.getCityLevel(), cityLevel);
            WeekCardInfo info = WeekCardService.instance.getWeekCardInfo(user.getId(), request.gid);
            if (info != null && info.getLeftDays() > GlobalConf.instance.getWeekCardLeftDay()) {
                throw RPCExceptions.error(RPCErrorType.ErrorWeekCardExist);
            }
            
        }
            break;
        case fadeCard: {
            FadeCardConf fadeCardConf = PaymentConfManager.instance.getFadeCardConfByGid(request.gid);
            Assertion.notNull(fadeCardConf, RPCErrorType.ErrorDataError, "user %d fadecard conf %d is null", user.getId(), request.gid);
            FadeCardInfo info = FadeCardService.instance.getFadeCardInfo(user.getId(), request.gid);
            if (info != null && info.getLeftDays() > 0) {
                throw RPCExceptions.error(RPCErrorType.ErrorPackageExist);
            }
        }
            break;
        case battlePass: {
            BattlePassActivityConf activityConf = BattlePassActivityManager.instance.getCurrentActivity();
            Assertion.isTrue(activityConf != null, "no batlte pass activity!");
            UserBattlePassActivity userBattlePass = BattlePassService.instance.findUserBattlePass(user.getId(), activityConf.getId());
            Assertion.isTrue(!userBattlePass.isBuyBattlePass(), RPCErrorType.ErrorBattlePassCardExist, "user %d already buy battle pass", user.getId());

            PaymentConf cardConf = PaymentConfManager.instance.getPaymentConf(confKey);
            Assertion.notNull(cardConf, "user %d battlepass conf %s is null!", user.getId(), confKey);

            break;
        }
        case allianceBounty: {
            AllianceBountyActivityConf currentConf = AllianceBountyActivityManager.instance.getCurrentConf();
            Assertion.notNull(currentConf, RPCErrorType.ErrorActivityEnded, "AllianceBounty activity ended, userId="+user.getId()+" bought advanced pass");
            UserAllianceBountyActivity userEntry = AllianceBountyActivityService.instance.findUserAllianceBountyActivity(user.getId(), currentConf.getBase().getId());
            Assertion.isTrue(userEntry != null && !userEntry.getBuyAdvancedReward(), RPCErrorType.ErrorAllianceBountyAdvancedPassExist, "AllianceBounty userId="+user.getId()+" activityId="+currentConf.getBase().getId()+" already bought advanced pass");
            PaymentConf paymentConf = PaymentConfManager.instance.getPaymentConf(confKey);
            Assertion.notNull(paymentConf, RPCErrorType.ErrorDataError, "do not exist AllianceBounty paymentconf confKey="+confKey+" userId="+user.getId()+" activityId="+currentConf.getBase().getId());
            break;
        }
        case titanActive: {
            TitanActivePaymentConf paymentConf = PaymentConfManager.instance.getTitanActivePaymentConf(confKey);
            Assertion.notNull(paymentConf, RPCErrorType.ErrorDataError, "do not exist TitanActive paymentconf confKey=" + confKey + " userId=" + user.getId());
            Titan titan = TitanService.instance.getTitan(user.getId(), paymentConf.getWType());
            Assertion.notNull(titan, RPCErrorType.ErrorDataError, "Titan not init userId %d", user.getId());
            Assertion.isTrue(titan.getStatus() == TitanStatus.inactive, RPCErrorType.ErrorTitanActived, "Titan already active userId %d type %d", user.getId(), titan.getType());
            Assertion.isTrue(titan.getFinishTime() > 0, RPCErrorType.ErrorTitanNotInActive, "Titan not in active userId %d type %d", user.getId(), titan.getType());
            break;
        }
        case handOfMidas1:
        case handOfMidas2:
            HandOfMidasConf handOfMidasConf = PaymentConfManager.instance.getHandOfMidasConfGidKeyMap().get(request.gid);
            Assertion.isTrue(handOfMidasConf != null, "no handOfMidasConf pass activity!");
            UserDungeonPayDetail userDungeonPayDetail = DungeonExplorerService.instance.getUserDungeonPayByGid(user.getId(), request.gid);
            Assertion.isTrue(userDungeonPayDetail != null, RPCErrorType.ErrorDataError, "user %d not find the UserDungeonPayDetail, gid = {} ",
                    user.getId(), request.gid);
            PaymentConf cardConf = PaymentConfManager.instance.getPaymentConf(confKey);
            Assertion.notNull(cardConf, "user %d HandOfMidasConf conf %s is null!", user.getId(), confKey);
            break;
        case aozCoin:
            AOZCoinPaymentConf aozCoinConf = PaymentConfManager.instance.getAOZCoinConfByConfKey(confKey);
            Assertion.notNull(aozCoinConf, RPCErrorType.ErrorDataError, "do not exist aoz coin paymentconf confKey=" + confKey + " userId=" + user.getId());
            break;

        case blackFridayBigHit:
            BigHitPaymentConf paymentConf = PaymentConfManager.instance.getBigHitPaymentConfMap().get(confKey);
            Assertion.notNull(paymentConf, RPCErrorType.ErrorDataError, "do not exist big hit confKey=" + confKey + " userId=" + user.getId());
            BigHitActivityConf bigHitActivityConf = BigHitActivityManager.instance.getCurrentActivity();
            Assertion.notNull(bigHitActivityConf, RPCErrorType.ErrorDataError, "black friday big hit  not exsits confKey=" + confKey + " userId=" + user.getId());
            UserBigHitAct userBigHitAct = BigHitActivityService.instance.getUserAct(user.getId(), bigHitActivityConf);
            Assertion.notNull(userBigHitAct, RPCErrorType.ErrorDataError,
                    "user black friday  big hit data not exsits confKey=" + confKey + " userId=" + user.getId());
            Assertion.isTrue(userBigHitAct.getBuyStatus() == GameEnums.BlackFridayBuyState.notBuy.id(), RPCErrorType.ErrorDataError,
                    "user black friday  big hit data not can buy status confKey=" + confKey + " userId=" + user.getId());
            break;
        case blackFridayCumuLogin:
            CumuLoginPaymentConf cumuLoginPaymentConf = PaymentConfManager.instance.getCumuLoginPaymentConfMap().get(confKey);
            Assertion.notNull(cumuLoginPaymentConf, RPCErrorType.ErrorDataError,
                    "do not exist cumu login paymentconf confKey=" + confKey + " userId=" + user.getId());
            CumuLoginActivityConf cumuLoginActivityConf = CumuLoginActivityManager.instance.getCurrentActivity();
            Assertion.notNull(cumuLoginActivityConf, RPCErrorType.ErrorDataError,
                    "black friday cumu login not exsits confKey=" + confKey + " userId=" + user.getId());
            UserCumuLoginAct userCumuLoginAct = CumuLoginActivityService.instance.getUserAct(user.getId(), cumuLoginActivityConf);
            Assertion.notNull(userCumuLoginAct, RPCErrorType.ErrorDataError,
                    "user black friday cumu login  data not exsits confKey=" + confKey + " userId=" + user.getId());
            Assertion.isTrue(userCumuLoginAct.getBuyStatus() == GameEnums.BlackFridayBuyState.notBuy.id(), RPCErrorType.ErrorDataError,
                    "user black friday  cumu login data not can buy status confKey=" + confKey + " userId=" + user.getId());
            break;
            case cumuLoginForNu:
            AcCumuLoginPaymentConf acCumuLoginPaymentConf = PaymentConfManager.instance.getAcCumuLoginPaymentConfMap().get(confKey);
            Assertion.notNull(acCumuLoginPaymentConf, RPCErrorType.ErrorDataError,
                    "do not exist cumu login paymentconf confKey=" + confKey + " userId=" + user.getId());
            AcCumuLoginActivityConf acCumuLoginActivityConf = AcCumuLoginActivityManager.instance.getCurrConf();
            Assertion.notNull(acCumuLoginActivityConf, RPCErrorType.ErrorDataError,
                    " cumu login not exsits confKey=" + confKey + " userId=" + user.getId());
            UserAcCumuLoginAct userAcCumuLoginAct = AcCumuLoginActivityService.instance.getUserAct(user.getId(), acCumuLoginActivityConf);
            Assertion.notNull(userAcCumuLoginAct, RPCErrorType.ErrorDataError,
                    "user  cumu login  data not exsits confKey=" + confKey + " userId=" + user.getId());
            Assertion.isTrue(userAcCumuLoginAct.getBuyStatus() == GameEnums.BlackFridayBuyState.notBuy.id(), RPCErrorType.ErrorDataError,
                    "user black friday  cumu login data not can buy status confKey=" + confKey + " userId=" + user.getId());
            break;
        case valleyWar:
            ValleyWarPaymentConf valleyWarPaymentConf = PaymentConfManager.instance.getValleyWarPaymentConf(confKey);
            ValleyWarActivityConf valleyWarActivityConf = ValleyWarActivityManager.instance.getRecentConf();
            if(valleyWarActivityConf==null) {
                Assertion.isTrue(false, RPCErrorType.ErrorActivityEnded, "activity closed");
            }
            if (valleyWarPaymentConf.getDailyCount() > 0 && PaymentService.instance.getDailyPaidCount(user.getId(), request.gid, Time.nowInt()) >= valleyWarPaymentConf.getDailyCount()) {
                throw RPCExceptions.error(RPCErrorType.ErrorPaidTooMuchValleyWarPack);
            }
            break;
        case threeKingdomWar:
            TkWarPaymentConf tkWarPaymentConf = PaymentConfManager.instance.getTkWarPaymentConf(confKey);
            ThreeKingdomActivityConf tkActivityConf = ThreeKingdomActivityManager.instance.getRecentConf();
            if(tkActivityConf == null) {
                Assertion.isTrue(false, RPCErrorType.ErrorActivityEnded, "activity closed");
            }
            if (tkWarPaymentConf.getDailyCount() > 0 && PaymentService.instance.getDailyPaidCount(user.getId(), request.gid, Time.nowInt()) >= tkWarPaymentConf.getDailyCount()) {
                throw RPCExceptions.error(RPCErrorType.ErrorPaidTooMuchValleyWarPack);
            }
            break;
        case tkHuntTreasure:
            ThreeKingdomActivityConf tkActConf = ThreeKingdomActivityManager.instance.getRecentConf();
            Assertion.isTrue(tkActConf != null, RPCErrorType.ErrorActivityEnded, "activity closed");
            if (PaymentService.instance.getDailyPaidCount(user.getId(), request.gid, Time.nowInt()) >= tkActConf.getHuntTreasureBuyNum()) {
                throw RPCExceptions.error(RPCErrorType.ErrorPaidTooMuchValleyWarPack);
            }
            break;
        case groupPurchasingAlliance:
        {
            GroupPurchasingAlliancePaymentConf gpAlliPaymentConf = PaymentConfManager.instance.getGroupPurchasingAlliancePaymentConf(confKey);
            GroupPurchasingAct gpAct = GroupPurchasingDataManager.instance.getCurAct();
            Assertion.isTrue(gpAct != null && gpAct.isInPurchasing(), RPCErrorType.ErrorActivityEnded, "activity closed");
            GroupPurchasingActivityConf gpaConf = gpAct.getActConf();
            Assertion.isTrue(gpaConf != null, RPCErrorType.ErrorActivityEnded, "activity closed");
            GroupPurchasingUserScore score = GroupPurchasingService.instance.findUserScore(gpaConf.getBase().getId(), user.getId());
            Assertion.isTrue(score != null && score.getAllianceId() > 0, RPCErrorType.ErrorGroupPurchasingNotInBindAlliance, "user not in bind alliance");
            Assertion.isFalse(score.isAlliancePay(), RPCErrorType.ErrorGroupPurchasingAlreadyPaid, "alliance package already paid");
            GroupPurchasingAllianceScore alliScore = GroupPurchasingService.instance.findAllianceScore(gpaConf.getBase().getId(), score.getAllianceId());
            int stage = gpaConf.getAllianceMileStoneStage(alliScore != null ? alliScore.getScore() : 0);
            Assertion.isTrue(gpAlliPaymentConf.getStage() == stage, RPCErrorType.ErrorGroupPurchasingStageError, "group purchasing stage error");
        }
            break;
        case groupPurchasingServer:
        {
            GroupPurchasingServerPaymentConf gpSvrPaymentConf = PaymentConfManager.instance.getGroupPurchasingServerPaymentConf(confKey);
            GroupPurchasingAct gpAct = GroupPurchasingDataManager.instance.getCurAct();
            Assertion.isTrue(gpAct != null && gpAct.isInPurchasing(), RPCErrorType.ErrorActivityEnded, "activity closed");
            GroupPurchasingActivityConf gpaConf = gpAct.getActConf();
            Assertion.isTrue(gpaConf != null, RPCErrorType.ErrorActivityEnded, "activity closed");
            List<GroupPurchasingUserScore> scores = GroupPurchasingService.instance.getUserScores(gpAct.getActId());
            GroupPurchasingUserScore userScore = GroupPurchasingService.instance.findUserScore(gpaConf.getBase().getId(), user.getId());
            Assertion.isFalse(userScore.isServerPay(), RPCErrorType.ErrorGroupPurchasingAlreadyPaid, "server package already paid");
            int score = 0;
            if (scores != null) {
                score = scores.stream().mapToInt(GroupPurchasingUserScore::getScore).sum();
            }
            int stage = gpaConf.getServerMileStoneStage(score);
            Assertion.isTrue(gpSvrPaymentConf.getStage() == stage, RPCErrorType.ErrorGroupPurchasingStageError, "group purchasing stage error");
        }
            break;
        case fourthAnniversaryBP: {
            FourthAnniversaryBpPayConf bpPayConf = PaymentConfManager.instance.getFourthAnniversaryBpPayConfMap().get(confKey);
            Assertion.notNull(bpPayConf, RPCErrorType.ErrorDataError, "user %d FourthAnniversaryBp payment conf error key: %s", user.getId(), confKey);
            FourthAnniversaryBpConf bpActConf = FourthAnniversaryBpActivityManager.instance.getCurrentActConf();
            Assertion.notNull(bpActConf, RPCErrorType.ErrorActivityEnded, "user {} 4th anniversary BP is end.", user.getId());
            UserFourthAnniversaryBpAct userBpAct = FourthAnniversaryBpActivityService.instance.getUserForthAnniversaryBpAct(user.getId(), bpActConf.id());
            if (userBpAct != null && userBpAct.isUnlockSenior()) {
                throw RPCExceptions.error(RPCErrorType.ErrorPackageExist);
            }
            break;
        }
        case catchFish: {
            CatchFishPayConf catchFishConf = PaymentConfManager.instance.getCatchFishPayConfMap().get(confKey);
            CatchFishActivityConf catchFishActConf = CatchFishActivityManager.instance.getCurrentActConf();
            Assertion.notNull(catchFishActConf, RPCErrorType.ErrorActivityEnded, "new lottery activity closed");
            if (catchFishConf.getBuyCount() > 0) {
                UserCatchFishAct userAct = CatchFishActivityService.instance.getUserCatchFishAct(user.getId(), catchFishActConf.getBase().getId());
                int paidCount = PaymentService.instance.getDailyPaidCount(user.getId(), request.gid, Time.nowInt());
                if (userAct != null && userAct.getFishMapType() > 0 &&  paidCount >= catchFishConf.getBuyCount()) {
                    throw RPCExceptions.error(RPCErrorType.ErrorPackageExist);
                }
            }
            break;
        }
        case catchFishFood: {
            CatchFishFoodPayConf fishFoodConf = PaymentConfManager.instance.getCatchFishFoodPayConfMap().get(confKey);
            Assertion.notNull(fishFoodConf, RPCErrorType.ErrorDataError, "user %d CatchFishFoodPayConf error key: %s.", user.getId(), confKey);
            CatchFishActivityConf catchFishActConf = CatchFishActivityManager.instance.getCurrentActConf();
            Assertion.notNull(catchFishActConf, RPCErrorType.ErrorActivityEnded, "user %d CatchFish activity closed.", user.getId());
            int paidCount = PaymentService.instance.getDailyPaidCount(user.getId(), request.gid, Time.nowInt());
            if (fishFoodConf.getDailyCount() > 0 && paidCount >= fishFoodConf.getDailyCount()) {
                throw RPCExceptions.error(RPCErrorType.ErrorFrequentPay);
            }
            break;
        }
        case collectHero: {
            CollectHeroPayConf collectHeroPayConf = PaymentConfManager.instance.getCollectHeroPayConfMap().get(confKey);
            Assertion.notNull(collectHeroPayConf, RPCErrorType.ErrorDataError, "user %d CollectHeroPayConf error key: %s.", user.getId(), confKey);
            CollectHeroActivityConf collectHeroActConf = CollectHeroActivityManager.instance.getCurrentActConf();
            Assertion.notNull(collectHeroActConf, RPCErrorType.ErrorActivityEnded, "user %d CollectHero activity closed.", user.getId());
            int paidCount = PaymentService.instance.getActivityPaidCount(user.getId(), collectHeroActConf.id(), request.gid);
            if (collectHeroPayConf.getCount() > 0 && paidCount >= collectHeroPayConf.getCount()) {
                throw RPCExceptions.error(RPCErrorType.ErrorFrequentPay);
            }
            break;
        }
        case buildActivity:
            {
                ConstructPayConf payConf = PaymentConfManager.instance.getConstructPayConfMap().get(confKey);
                Assertion.notNull(payConf, RPCErrorType.ErrorDataError, "user %d build activity payment conf error key: %s", user.getId(), confKey);
                BuildAct act = BuildActivityDataManager.instance.getCurAct();
                Assertion.notNull(act, RPCErrorType.ErrorDataError, "build activity closed");
                BuildActivityConf activityConf = act.getActConf();
                Assertion.notNull(activityConf, RPCErrorType.ErrorDataError, "build activity closed");
                if (payConf.getDailyCount() > 0 && PaymentService.instance.getActivityPaidCount(user.getId(), activityConf.getBase().getId(), request.gid) >= payConf.getDailyCount()) {
                    throw RPCExceptions.error(RPCErrorType.ErrorPaidTooMuchBuildActivityPack);
                }
            }
            break;
        case stWarHospital:
            {
                STWarHospitalPayConf payConf = PaymentConfManager.instance.getSTWarHospitalPayConfMap().get(confKey);
                Assertion.notNull(payConf, RPCErrorType.ErrorDataError, "user %d stwar hospital payment conf error key: %s", user.getId(), confKey);
                if (payConf.getDailyCount() > 0 && PaymentService.instance.getDailyPaidCount(user.getId(), request.gid, Time.nowInt()) >= payConf.getDailyCount()) {
                    throw RPCExceptions.error(RPCErrorType.ErrorPaidTooMuchValleyWarPack);
                }
            }
            break;
        case monopoly:
            {
                MonopolyPayConf payConf = PaymentConfManager.instance.getMonopolyPayConfMap().get(confKey);
                Assertion.notNull(payConf, RPCErrorType.ErrorDataError, "user %d monopoly payment conf error key: %s", user.getId(), confKey);
                MonopolyConf activityConf = MonopolyManager.instance.getCurrentActivityConf();
                if (payConf.getDailyCount() > 0 && PaymentService.instance.getActivityPaidCount(user.getId(),
                        activityConf.getBase().getId(), request.gid) >= payConf.getDailyCount()) {
                    throw RPCExceptions.error(RPCErrorType.ErrorPaidTooMuchValleyWarPack);
                }
            }
            break;
        case aozCoinEx:
            {
                AOZCoinExPaymentConf payConf = PaymentConfManager.instance.getAOZCoinExConfByConfKey(confKey);
                Assertion.notNull(payConf, RPCErrorType.ErrorDataError, "do not exist aoz coin ex paymentconf confKey=" + confKey + " userId=" + user.getId());
                Assertion.isTrue(payConf.getWeekCount() > 0, RPCErrorType.ErrorDataError, "error aoz coin ex payment conf %s user %d", confKey, user.getId());
                if (PaymentService.instance.getWeeklyPaidCount(user.getId(), request.gid, Time.nowLong()) >= payConf.getWeekCount()) {
                    throw RPCExceptions.error(RPCErrorType.ErrorPaidTooMuchValleyWarPack);
                }
            }
            break;
        case mainCityBP:
            {
                MainCityBPActivityConf activityConf = MainCityBPActivityManager.instance.getCurrentActivityConf();
                Assertion.notNull(activityConf, RPCErrorType.ErrorActivityEnded, "user %d maincity bp activity end", user.getId());
                UserMainCityBPActInfo info = MainCityBPActivityService.instance.findActInfo(user.getId());
                Assertion.notNull(info, RPCErrorType.ErrorActivityEnded, "user %d maincity bp activity end", user.getId());
                Assertion.isTrue(Time.nowLong() < info.getEnterTime() + activityConf.getDuration() * Time.Day, RPCErrorType.ErrorActivityEnded,
                        "user %d maincity bp activity end", user.getId());
                Assertion.isFalse(info.isPaid(), RPCErrorType.ErrorDataError, "user &d maincity bp already paid", user.getId());
            }
            break;
        case royalWar:
            RoyalWarPayConf royalWarPayConf = PaymentConfManager.instance.getRoyalWarPaymentConf(confKey);
            RoyalWarActivityConf royalWarActivityConf = RoyalWarActivityManager.instance.getRecentConf();
            if(royalWarActivityConf == null) {
                Assertion.isTrue(false, RPCErrorType.ErrorActivityEnded, "activity closed");
            }
            RoyalWar war = RoyalWarService.instance.getCurrentWar();
            if (war == null || Time.nowInt() >= war.getEndviewTime()) {
                Assertion.isTrue(false, RPCErrorType.ErrorActivityEnded, "activity closed");
            }
            if (royalWarPayConf.getDailyCount() > 0 && PaymentService.instance.getDailyPaidCount(user.getId(), request.gid, Time.nowInt()) >= royalWarPayConf.getDailyCount()) {
                throw RPCExceptions.error(RPCErrorType.ErrorPaidTooMuchValleyWarPack);
            }
            break;
        case fund: {
            Assertion.isTrue(OpenFundActivityService.instance.canBuy(user, request.gid),
                    RPCErrorType.ErrorDataError, "Fund unavailable");
            break;
        }
        case inCityWar: {
            InCityWarPayConf payConf = PaymentConfManager.instance.getInCityWarPayConfMap().get(confKey);
            Assertion.notNull(payConf, RPCErrorType.ErrorDataError, "user %d inCityWar payment conf error key: %s", user.getId(), confKey);
            InCityWarActivityConf activityConf = InCityWarActivityManager.instance.getCurrentActivityConf();
            if (payConf.getDailyCount() > 0 && PaymentService.instance.getActivityPaidCount(user.getId(), activityConf.id(), request.gid) >= payConf.getDailyCount()) {
                throw RPCExceptions.error(RPCErrorType.ErrorFrequentPay);
            }
            break;
        }
        case luckyDraw:{
            LuckyDrawPayConf payConf = PaymentConfManager.instance.getLuckyDrawPayConfMap().get(confKey);
            Assertion.notNull(payConf, RPCErrorType.ErrorDataError, "user %d lucky draw activity payment conf error key: %s", user.getId(), confKey);
            LuckyDrawActivityConf activityConf = LuckyDrawActivityManager.instance.getCurrentActivity();
            Assertion.notNull(activityConf, RPCErrorType.ErrorActivityEnded, "user % lucky draw activity is end.", user.getId());
            if (payConf.getCount() > 0 && PaymentService.instance.getActivityPaidCount(user.getId(), activityConf.getId(), request.gid) >= payConf.getCount()) {
                throw RPCExceptions.error(RPCErrorType.ErrorFrequentPay);
            }
            break;
        }
        case unrivaledTalent: {
            UnrivaledTalentPayConf payConf = PaymentConfManager.instance.getUnrivaledTalentPayConfMap().get(confKey);
            Assertion.notNull(payConf, RPCErrorType.ErrorDataError, "user %d unrivaled talent payment conf error key: %s", user.getId(), confKey);
            int talentId = payConf.getTalentId();
            UnrivaledGameTalentConf talentConf = ConfigManager.getInstance().getUnrivaledGameTalentConf(talentId);
            Assertion.notNull(talentConf, RPCErrorType.ErrorDataError, "user %d pay unrivaled talent %d error", user.getId(), talentId);
            UserUnrivaledTalent talent = UserNewMiniGameService.instance.findUserUnrivaledTalent(user.getId(), talentConf.getGroup());
            if (talent != null) {
                Assertion.isFalse(talent.getLevels().containsKey(talentId), RPCErrorType.ErrorDataError, "user %d unrivaled talent %d already paid", user.getId(), talentId);
            }
            break;
        }
        case emergencyTraining: {
            TrialPaymentConf trialPaymentConf = PaymentConfManager.instance.getTrialPaymentConfMap().get(confKey);
            Assertion.notNull(trialPaymentConf, RPCErrorType.ErrorDataError, "user %d TrialPaymentConf error key: %s", user.getId(), confKey);
            EmergencyTrainingActivityConf activityConf = EmergencyTrainingActivityManager.instance.getCurrentConf();
            Assertion.notNull(activityConf, RPCErrorType.ErrorActivityEnded, "user % emergency training activity is end.", user.getId());
            int paidCount = PaymentService.instance.getActivityPaidCount(user.getId(), activityConf.id(), request.gid);
            if (trialPaymentConf.getCount() > 0 && paidCount >= trialPaymentConf.getCount()) {
                throw RPCExceptions.error(RPCErrorType.ErrorFrequentPay);
            }
            break;
        }
        case uraniumWishCard: {
            UraniumWishCardPayConf uraniumWishCardPayConf = PaymentConfManager.instance.getUraniumWishCardPayConfMap().get(confKey);
            Assertion.notNull(uraniumWishCardPayConf, RPCErrorType.ErrorDataError, "user %d UraniumWishCardPayConf error key: %s", user.getId(), confKey);
            UraniumWishCardActivityConf activityConf = UraniumWishCardActivityManager.instance.getCurrentConf();
            Assertion.isTrue(activityConf != null && activityConf.isDayValid(), RPCErrorType.ErrorActivityEnded, "user % UraniumWishCardActivityConf is null.", user.getId());
            if (uraniumWishCardPayConf.getBuyCount() > 0) {
                UserUraniumWishCard userWishCard = UraniumWishCardActivityService.instance.getUserUraniumWishCard(user.getId(), activityConf.id());
                int paidCount = PaymentService.instance.getActivityPaidCount(user.getId(), activityConf.id(), request.gid);
                if (userWishCard != null && userWishCard.isPaid() && paidCount >= uraniumWishCardPayConf.getBuyCount()) {
                    throw RPCExceptions.error(RPCErrorType.ErrorFrequentPay);
                }
            }
            break;
        }
        case fifthAnniversaryGiveFlower: {
            FifthAnniversaryGiveFlowerPayConf fifthAnniversaryGiveFlowerPayConf = PaymentConfManager.instance.getFifthAnniversaryGiveFlowerMap().get(confKey);
            Assertion.notNull(fifthAnniversaryGiveFlowerPayConf, RPCErrorType.ErrorDataError, "user %d fifthAnniversarygiveflowerpayconf error key: %s", user.getId(), confKey);
            FifthAnniversaryGiveFlowerConf giveFlowerConf = FifthAnniversaryGiveFlowerActivityManager.instance.getCurrentActConf();
            Assertion.notNull(giveFlowerConf, RPCErrorType.ErrorDataError, "no valid gameserver givefloweractivity");
            UserFifthAnniversaryGiveFlowerActivity userActivity = FifthAnniversaryGiveFlowerService.getInstance().getUserFifthAnniversaryGiveFlowerActivity(user.getId(), giveFlowerConf.id());
            int payCount = userActivity.payCount(fifthAnniversaryGiveFlowerPayConf.getGid());
            Assertion.isTrue(payCount < fifthAnniversaryGiveFlowerPayConf.getDailyCount(), RPCErrorType.ErrorDataError, "reach give flower activity pay limit");
            break;
        }
        case heroLottery: {
            HeroLotteryPayConf heroLotteryPayConf = PaymentConfManager.instance.getHeroLotteryPayConfMap().get(confKey);
            Assertion.notNull(heroLotteryPayConf, RPCErrorType.ErrorDataError, "user %d HeroLotteryPayConf error key: %s", user.getId(), confKey);
            HeroLotteryActivityConf activityConf = HeroLotteryActivityManager.instance.getCurrentConf();
            Assertion.notNull(activityConf, RPCErrorType.ErrorActivityEnded, "user % HeroLotteryActivityConf is null.", user.getId());
            if (heroLotteryPayConf.getCount() > 0) {
                int paidCount = PaymentService.instance.getActivityPaidCount(user.getId(), activityConf.id(), request.gid);
                if (paidCount >= heroLotteryPayConf.getCount()) {
                    throw RPCExceptions.error(RPCErrorType.ErrorFrequentPay);
                }
            }
            break;
        }
        case fifthAnniversaryBp: {
            SignBattlePassPayConf signBattlePassPayConf = PaymentConfManager.instance.getSignBattlePassPayConfMap().get(confKey);
            Assertion.notNull(signBattlePassPayConf, RPCErrorType.ErrorDataError, "user %d signBattlePassPayConf error key: %s", user.getId(), confKey);
            FifthAnniversaryBpConf activityConf = FifthAnniversaryBpActivityManager.instance.getCurrentActConf();
            Assertion.notNull(activityConf, RPCErrorType.ErrorActivityEnded, "user % signBattlePassPayConf is null.", user.getId());
            int paidCount = PaymentService.instance.getActivityPaidCount(user.getId(), activityConf.id(), request.gid);
            if (paidCount > 0) {
                throw RPCExceptions.error(RPCErrorType.ErrorFrequentPay);
            }
            break;
        }
        case survivalWar: {
            SurvivalWarPayConf survivalWarPayConf = PaymentConfManager.instance.getSurvivalWarPaymentConf(confKey);
            Assertion.notNull(survivalWarPayConf, RPCErrorType.ErrorDataError, "user %d SurvivalWarPayConf error. key: %s", user.getId(), confKey);
            SurvivalWarActivityConf survivalWarActivityConf = SurvivalWarActivityManager.instance.getCurAct();
            Assertion.notNull(survivalWarActivityConf, RPCErrorType.ErrorActivityEnded, "activity closed");
            SurvivalAct survivalAct = SurvivalWarDataManager.instance.getCurAct();
            Assertion.notNull(survivalAct, RPCErrorType.ErrorActivityEnded, "activity closed");
            if (survivalWarPayConf.getDailyCount() > 0 && PaymentService.instance.getDailyPaidCount(user.getId(), request.gid, Time.nowInt()) >= survivalWarPayConf.getDailyCount()) {
                throw RPCExceptions.error(RPCErrorType.ErrorPaidTooMuchValleyWarPack);
            }
            break;
        }
        case unrivaledMonthly:{
            UnrivaledMonthlyPayConf payConf = PaymentConfManager.instance.getUnrivaledMonthlyPayConfMap().get(confKey);
            Assertion.notNull(payConf, RPCErrorType.ErrorDataError, "user %d unrivaledMonthlyPayConf error key: %s", user.getId(), confKey);
            UnrivaledMonthlyActivityConf activityConf = UnrivaledMonthlyActivityManager.instance.getCurAct();
            Assertion.notNull(activityConf, RPCErrorType.ErrorDataError, "no valid gameserver unrivaledMonthly conf");
            UserUnrivaledMonthlyActivity userActivity = UnrivaledMonthlyActivityService.instance.queryOrCreateUserUnrivaledMonthlyActivity(user.getId(), activityConf.getId());
            int payCount = userActivity.payCount(payConf.getGid());
            Assertion.isTrue(payCount < payConf.getDailyCount(), RPCErrorType.ErrorDataError, "reach give flower activity pay limit");
            break;
        }
        case expeditionPrepare:
            ExpeditionWarPreparePaymentConf payConf = PaymentConfManager.instance.getExpeditionWarPreparePayConfMap().get(confKey);
            Assertion.notNull(payConf, RPCErrorType.ErrorDataError, "user %d expeditionWarPreparePayConf error key: %s", user.getId(), confKey);
            ExpeditionWar expeditionWar = ExpeditionWarService.instance.getCurrentWar();
            Assertion.notNull(expeditionWar, RPCErrorType.ErrorDataError, "no expedition war can not pay.");
            ExpeditionWarActivityConf activityConf = ExpeditionWarActivityManager.instance.getActById(expeditionWar.getActivityId());
            Assertion.isTrue(Objects.nonNull(activityConf) && activityConf.isPrepareValid(expeditionWar.getFight1()), RPCErrorType.ErrorDataError, "expedition war prepare pay not valid.");
            ExpeditionWarPrepareGameUser gameUser = ExpeditionWarPrepareService.instance.getExpeditionWarUser(user.getId(), expeditionWar.getId());
            Assertion.isTrue(gameUser.getPayGids().getOrDefault(payConf.getGid(), 0) < payConf.getCount(), RPCErrorType.ErrorDataError, "user pay expedition war prepare conf duplicate.");
            break;
        default:
            break;
        }
        

        if (isCreatedOrder(user, request.gid, 5)) {
            throw RPCExceptions.error(RPCErrorType.ErrorFrequentPay);
        }

        boolean wechatpay = false;
        boolean alipay = false;

        if (com.camelgames.PaymentDelivery.external() && (user.isCNGoogleClient() || ChannelUtil.isMaJiaChannel(user.getLoginChannel()))/* aoz 先注释掉 || CNChannelManager.instance.isCN(user.getLoginChannel())
         */) {
            if (request.payType != null) {
                if (request.payType == 1) {
                    wechatpay = true;
                } else {
                    alipay = true;
                }
            } else {
                alipay = true;
            }
        }

        PaymentOrder order = PaymentService.instance.createOrder(user.getId(), request.gid, wechatpay, request.displayCurrency, request.currencyType, request.currencyAmount);
        RPCCreatePaymentOrder.Response response = new RPCCreatePaymentOrder.Response();
        response.gameOrderId = order.getOrderId();
        response.gameUUID = order.getGameUUID();
        if (wechatpay) {
            WeChatPayService.instance.getWechatPaySignData(order, response);
        }
        if (alipay) {
            response.ext = PaymentService.instance.getAlipaySignData2019(order);
        }
        return response;
    }

    public boolean isCreatedOrder(UserInfo user, int gid, int seconds) {
       if(user.isTaiqiClient()){
           String confKey = PaymentService.instance.getUserPaymentConfKey(user.getId(), gid);
           PaymentType type = PaymentConfManager.instance.getPaymentType(confKey);
           if(type == PaymentType.pack){
               int count = PaymentService.instance.getDbTool().getJdbcTemplate().queryForInt("select count(1) from payment_order where gid =? and user_id =? and create_time >?",
                       new Object[] { gid, user.getId(), Time.nowLong() - 10 * Time.Minute });
               seconds = seconds + Math.max(count-1,0)*300;
              
           }
       }
       {
           // 如果指定订单是代币支付,创建该订单CD改为1s
           List<Map> rows = PaymentService.instance.getDbTool().getList("select source from payment_order where gid =" + gid + " and user_id =" + user.getId() + " order by id desc limit 1",
                   new Object[] {});
           if (rows.size() > 0) {
               Object obj = rows.get(0).get("source");
               if (obj != null && AOZCoinPayService.isAOZPay(obj.toString())) {
                   seconds = 1;
               }
           }
       }
       boolean created = PaymentService.instance.getDbTool().getJdbcTemplate().queryForInt("select count(1) from payment_order where gid =? and user_id =? and create_time >?",
               new Object[] { gid, user.getId(), Time.nowLong() - seconds * Time.Second }) > 0;
       return created;
       
    }

    private static Interner<String> pool = Interners.newWeakInterner();

    @RPCMethodAnnotation
    public RPCPay3PartyReceipt.Response pay3PartyReceipt(RequestContext context, RPCPay3PartyReceipt.Request request) {
        com.camelgames.PaymentDelivery.requireSource(request==null?null:request.source);
        UserInfo user = context.getUser();
        String source = request.source;
        String receipt = request.receipt;
        String gameOrderId = request.gameOrderId;
        if (!StringUtils.isEmpty(receipt) && SystemConfigService.instance.isOpenPay3PartyReceiptCheck()) {
        	synchronized (PaymentHandler.pool.intern(receipt)) {
                RPCPay3PartyReceipt.Response response = PaymentService.instance.pay3PartyReceipt(user, source, receipt, gameOrderId, request.iosTransactionId);
                return response;
            }
        }else {
            RPCPay3PartyReceipt.Response response = PaymentService.instance.pay3PartyReceipt(user, source, receipt, gameOrderId, request.iosTransactionId);
            return response;
        }
        
    }

    @RPCMethodAnnotation
    public void giveMonthCardReward(RequestContext context, RPCGiveMonthCardReward.Request request) {
        UserInfo user = context.getUser();
        if (request.gid == null) { // 线上老版本兼容
            PaymentService.instance.giveMonthCardReward(user.getId());
        } else {
            if (PaymentConfManager.instance.isMonthCardGid(request.gid)) {
                PaymentService.instance.giveMonthCardReward(user.getId());
            } else if (PaymentConfManager.instance.isFadeCardGid(request.gid)) {
                FadeCardService.instance.giveFadeCardReward(user, request.gid);
            } else if (PaymentConfManager.instance.isUraniumCardGid(request.gid)) {
                UraniumCardService.instance.giveMonthCardReward(user.getId());
            }
        }
    }

    @RPCMethodAnnotation
    public RPCGiveWeekCardReward.Response giveWeekCardReward(RequestContext context, RPCGiveWeekCardReward.Request request) {
        RPCGiveWeekCardReward.Response resp = new RPCGiveWeekCardReward.Response();
        resp.harvestData = WeekCardService.instance.giveWeekCardReward(context.getUser(), request.gid);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCGetFreePackage.Response getFreePackage(RequestContext context, RPCGetFreePackage.Request request) {
        UserInfo user = context.getUser();
        String confKey = PaymentService.instance.getUserPaymentConfKey(user.getId(), request.gid);
        PaymentType paymentType = PaymentConfManager.instance.getPaymentType(confKey);
        Assertion.isTrue(paymentType == PaymentType.pack, "GetFreePackage only support package!");
        PackagePaymentConf packageConf = PaymentConfManager.instance.getPackagePaymentConf(confKey);
        Assertion.isTrue(packageConf.isFree(), "package must be free!");

        RPCGetFreePackage.Response resp = PaymentService.instance.getFreePackage(user, packageConf);
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public void recordPaymentErrorMsg(RequestContext context, RPCRecordErrorPayment.Request request) {
        long userId = 0;
        try {
            UserInfo currentUser = context.getUser();
            if (currentUser != null) {
                userId = currentUser.getId();
            }

            GameErrorLog errorLog = new GameErrorLog();
            errorLog.setUserId(userId);
            errorLog.setCreateTime(Time.nowLong());
            errorLog.setData(request.productId);
            errorLog.setMsg(request.msg + " state:" + request.purchaseState);
            errorLog.setName(context.getName());
            PaymentService.instance.getStorageManager().create(errorLog);
        } catch (Exception e) {
            LoggerService.error("record payment error exception!user=" + userId + " msg:" + request.msg, e);
        }
    }

    @RPCMethodAnnotation
    public RPCVnUpayCreatePaymentOrder.Response createVnUpayPaymentOrder(RequestContext context, RPCVnUpayCreatePaymentOrder.Request request) {
        com.camelgames.PaymentDelivery.requireExternal();
        UserInfo user = context.getUser();
        String confKey = PaymentService.instance.getUserPaymentConfKey(user.getId(), request.gid);
        switch (PaymentConfManager.instance.getPaymentType(confKey)) {
            case monthcard:
                MonthCardInfo monthCardInfo = PaymentService.instance.getMonthCardInfo(user.getId());
                if (monthCardInfo != null && monthCardInfo.getLeftDays() > 0) {
                    throw RPCExceptions.error(RPCErrorType.ErrorMonthCardExist);
                }
                break;
            case uraniumcard:
                UraniumCardInfo uraniumCardInfo = UraniumCardService.instance.getUraniumCardInfo(user.getId());
                if (uraniumCardInfo != null && uraniumCardInfo.getLeftDays() > 0) {
                    throw RPCExceptions.error(RPCErrorType.ErrorMonthCardExist);
                }
                break;
            case pack:
                PackagePaymentConf packageConf = PaymentConfManager.instance.getPackagePaymentConf(confKey);
                Assertion.isTrue(!packageConf.isFree(), RPCErrorType.ErrorDataError, "package payment is free!gid=%d", packageConf.getGid());
                if (!packageConf.isCyclePackage() && PaymentService.instance.isPackagePaid(user.getId(), packageConf)) {
                    throw RPCExceptions.error(RPCErrorType.ErrorPackageExist);
                }
                break;
            case mojo:
                MojoPaymentConf conf = PaymentConfManager.instance.getMojoPaymentConf(confKey);
                if (conf.getDailyCount() > 0 && PaymentService.instance.getDailyPaidCount(user.getId(), request.gid, Time.nowInt()) >= conf.getDailyCount()) {
                    throw RPCExceptions.error(RPCErrorType.ErrorPaidTooMuchMojoPack);
                }
                break;
            case custom:
                if (OpenCustomActivityService.instance.hasExistCustomPack(user.getId(), request.gid)) {
                    throw RPCExceptions.error(RPCErrorType.ErrorCustomPackExists);
                }
                break;
            case weekcard: {
                WeekCardConf weekCardConf = PaymentConfManager.instance.getWeekCardConfByGid(request.gid);
                Assertion.notNull(weekCardConf, RPCErrorType.ErrorDataError, "user %d weekcard conf %d is null", user.getId(), request.gid);
                int cityLevel = CityService.instance.getCityLevel(user.getId());
                Assertion.isTrue(weekCardConf.getCityLevel() <= cityLevel, RPCErrorType.ErrorDataError, "user %d weekcard need level %d current level %d",
                        user.getId(), request.gid, weekCardConf.getCityLevel(), cityLevel);
                WeekCardInfo info = WeekCardService.instance.getWeekCardInfo(user.getId(), request.gid);
                if (info != null && info.getLeftDays() > GlobalConf.instance.getWeekCardLeftDay()) {
                    throw RPCExceptions.error(RPCErrorType.ErrorWeekCardExist);
                }

            }
            break;
            case fadeCard: {
                FadeCardConf fadeCardConf = PaymentConfManager.instance.getFadeCardConfByGid(request.gid);
                Assertion.notNull(fadeCardConf, RPCErrorType.ErrorDataError, "user %d fadecard conf %d is null", user.getId(), request.gid);
                FadeCardInfo info = FadeCardService.instance.getFadeCardInfo(user.getId(), request.gid);
                if (info != null && info.getLeftDays() > 0) {
                    throw RPCExceptions.error(RPCErrorType.ErrorPackageExist);
                }
            }
            break;
            case battlePass: {
                BattlePassActivityConf activityConf = BattlePassActivityManager.instance.getCurrentActivity();
                Assertion.isTrue(activityConf != null, "no batlte pass activity!");
                UserBattlePassActivity userBattlePass = BattlePassService.instance.findUserBattlePass(user.getId(), activityConf.getId());
                Assertion.isTrue(!userBattlePass.isBuyBattlePass(), RPCErrorType.ErrorBattlePassCardExist, "user %d already buy battle pass", user.getId());

                PaymentConf cardConf = PaymentConfManager.instance.getPaymentConf(confKey);
                Assertion.notNull(cardConf, "user %d battlepass conf %s is null!", user.getId(), confKey);

                break;
            }
            case allianceBounty: {
                AllianceBountyActivityConf currentConf = AllianceBountyActivityManager.instance.getCurrentConf();
                Assertion.notNull(currentConf, RPCErrorType.ErrorActivityEnded, "AllianceBounty activity ended, userId="+user.getId()+" bought advanced pass");
                UserAllianceBountyActivity userEntry = AllianceBountyActivityService.instance.findUserAllianceBountyActivity(user.getId(), currentConf.getBase().getId());
                Assertion.isTrue(userEntry != null && !userEntry.getBuyAdvancedReward(), RPCErrorType.ErrorAllianceBountyAdvancedPassExist, "AllianceBounty userId="+user.getId()+" activityId="+currentConf.getBase().getId()+" already bought advanced pass");
                PaymentConf paymentConf = PaymentConfManager.instance.getPaymentConf(confKey);
                Assertion.notNull(paymentConf, RPCErrorType.ErrorDataError, "do not exist AllianceBounty paymentconf confKey="+confKey+" userId="+user.getId()+" activityId="+currentConf.getBase().getId());
                break;
            }
            case titanActive: {
                TitanActivePaymentConf paymentConf = PaymentConfManager.instance.getTitanActivePaymentConf(confKey);
                Assertion.notNull(paymentConf, RPCErrorType.ErrorDataError, "do not exist TitanActive paymentconf confKey=" + confKey + " userId=" + user.getId());
                Titan titan = TitanService.instance.getTitan(user.getId(), paymentConf.getWType());
                Assertion.notNull(titan, RPCErrorType.ErrorDataError, "Titan not init userId %d", user.getId());
                Assertion.isTrue(titan.getStatus() == TitanStatus.inactive, RPCErrorType.ErrorTitanActived, "Titan already active userId %d type %d", user.getId(), titan.getType());
                Assertion.isTrue(titan.getFinishTime() > 0, RPCErrorType.ErrorTitanNotInActive, "Titan not in active userId %d type %d", user.getId(), titan.getType());
                break;
            }
            case handOfMidas1:
            case handOfMidas2:
                HandOfMidasConf handOfMidasConf = PaymentConfManager.instance.getHandOfMidasConfGidKeyMap().get(request.gid);
                Assertion.isTrue(handOfMidasConf != null, "no handOfMidasConf pass activity!");
                UserDungeonPayDetail userDungeonPayDetail = DungeonExplorerService.instance.getUserDungeonPayByGid(user.getId(), request.gid);
                Assertion.isTrue(userDungeonPayDetail != null, RPCErrorType.ErrorDataError, "user %d not find the UserDungeonPayDetail, gid = {} ",
                        user.getId(), request.gid);
                PaymentConf cardConf = PaymentConfManager.instance.getPaymentConf(confKey);
                Assertion.notNull(cardConf, "user %d HandOfMidasConf conf %s is null!", user.getId(), confKey);
                break;
            case blackFridayBigHit:
                BigHitPaymentConf paymentConf = PaymentConfManager.instance.getBigHitPaymentConfMap().get(confKey);
                Assertion.notNull(paymentConf, RPCErrorType.ErrorDataError, "do not exist big hit confKey=" + confKey + " userId=" + user.getId());
                BigHitActivityConf bigHitActivityConf = BigHitActivityManager.instance.getCurrentActivity();
                Assertion.notNull(bigHitActivityConf, RPCErrorType.ErrorDataError, "black friday big hit  not exsits confKey=" + confKey + " userId=" + user.getId());
                UserBigHitAct userBigHitAct = BigHitActivityService.instance.getUserAct(user.getId(), bigHitActivityConf);
                Assertion.notNull(userBigHitAct, RPCErrorType.ErrorDataError,
                        "user black friday  big hit data not exsits confKey=" + confKey + " userId=" + user.getId());
                Assertion.isTrue(userBigHitAct.getBuyStatus() == GameEnums.BlackFridayBuyState.notBuy.id(), RPCErrorType.ErrorDataError,
                        "user black friday  big hit data not can buy status confKey=" + confKey + " userId=" + user.getId());
                break;
            case blackFridayCumuLogin:
                CumuLoginPaymentConf cumuLoginPaymentConf = PaymentConfManager.instance.getCumuLoginPaymentConfMap().get(confKey);
                Assertion.notNull(cumuLoginPaymentConf, RPCErrorType.ErrorDataError,
                        "do not exist cumu login paymentconf confKey=" + confKey + " userId=" + user.getId());
                CumuLoginActivityConf cumuLoginActivityConf = CumuLoginActivityManager.instance.getCurrentActivity();
                Assertion.notNull(cumuLoginActivityConf, RPCErrorType.ErrorDataError,
                        "black friday cumu login not exsits confKey=" + confKey + " userId=" + user.getId());
                UserCumuLoginAct userCumuLoginAct = CumuLoginActivityService.instance.getUserAct(user.getId(), cumuLoginActivityConf);
                Assertion.notNull(userCumuLoginAct, RPCErrorType.ErrorDataError,
                        "user black friday cumu login  data not exsits confKey=" + confKey + " userId=" + user.getId());
                Assertion.isTrue(userCumuLoginAct.getBuyStatus() == GameEnums.BlackFridayBuyState.notBuy.id(), RPCErrorType.ErrorDataError,
                        "user black friday  cumu login data not can buy status confKey=" + confKey + " userId=" + user.getId());
                break;
            case cumuLoginForNu:
                AcCumuLoginPaymentConf acCumuLoginPaymentConf = PaymentConfManager.instance.getAcCumuLoginPaymentConfMap().get(confKey);
                Assertion.notNull(acCumuLoginPaymentConf, RPCErrorType.ErrorDataError,
                        "do not exist cumu login paymentconf confKey=" + confKey + " userId=" + user.getId());
                AcCumuLoginActivityConf acCumuLoginActivityConf = AcCumuLoginActivityManager.instance.getCurrConf();
                Assertion.notNull(acCumuLoginActivityConf, RPCErrorType.ErrorDataError,
                        " cumu login not exsits confKey=" + confKey + " userId=" + user.getId());
                UserAcCumuLoginAct userAcCumuLoginAct = AcCumuLoginActivityService.instance.getUserAct(user.getId(), acCumuLoginActivityConf);
                Assertion.notNull(userAcCumuLoginAct, RPCErrorType.ErrorDataError,
                        "user  cumu login  data not exsits confKey=" + confKey + " userId=" + user.getId());
                Assertion.isTrue(userAcCumuLoginAct.getBuyStatus() == GameEnums.BlackFridayBuyState.notBuy.id(), RPCErrorType.ErrorDataError,
                        "user  cumu login data not can buy status confKey=" + confKey + " userId=" + user.getId());
                break;
            case buildActivity:
                ConstructPayConf constructPayConf = PaymentConfManager.instance.getConstructPayConfMap().get(confKey);
                Assertion.notNull(constructPayConf, RPCErrorType.ErrorDataError,
                        "do not exist build activity paymentconf confKey = " + confKey + " userId=" + user.getId());
                BuildAct act = BuildActivityDataManager.instance.getCurAct();
                Assertion.notNull(act, RPCErrorType.ErrorDataError, "build activity not exist!");
                BuildActivityConf buildActivityConf = act.getActConf();
                Assertion.notNull(buildActivityConf, RPCErrorType.ErrorDataError, "build activity config not exist");
                if (constructPayConf.getDailyCount() > 0 && PaymentService.instance.getActivityPaidCount(user.getId(),
                        buildActivityConf.getBase().getId(), request.gid) >= constructPayConf.getDailyCount()) {
                    throw RPCExceptions.error(RPCErrorType.ErrorPaidTooMuchBuildActivityPack);
                }
                break;
            case stWarHospital:
            {
                STWarHospitalPayConf payConf = PaymentConfManager.instance.getSTWarHospitalPayConfMap().get(confKey);
                Assertion.notNull(payConf, RPCErrorType.ErrorDataError, "user %d stwar hospital payment conf error key: %s", user.getId(), confKey);
                if (payConf.getDailyCount() > 0 && PaymentService.instance.getDailyPaidCount(user.getId(), request.gid, Time.nowInt()) >= payConf.getDailyCount()) {
                    throw RPCExceptions.error(RPCErrorType.ErrorPaidTooMuchValleyWarPack);
                }
            }
                break;
            case monopoly:
            {
                MonopolyPayConf payConf = PaymentConfManager.instance.getMonopolyPayConfMap().get(confKey);
                Assertion.notNull(payConf, RPCErrorType.ErrorDataError,
                        "do not exist monopoly activity paymentconf confKey = " + confKey + " userId=" + user.getId());
                MonopolyConf activityConf = MonopolyManager.instance.getCurrentActivityConf();
                if (payConf.getDailyCount() > 0 && PaymentService.instance.getActivityPaidCount(user.getId(),
                        activityConf.getBase().getId(), request.gid) >= payConf.getDailyCount()) {
                    throw RPCExceptions.error(RPCErrorType.ErrorPaidTooMuchValleyWarPack);
                }
            }
            break;
            case fourthAnniversaryBP: {
                FourthAnniversaryBpPayConf bpPayConf = PaymentConfManager.instance.getFourthAnniversaryBpPayConfMap().get(confKey);
                Assertion.notNull(bpPayConf, RPCErrorType.ErrorDataError, "user %d FourthAnniversaryBp payment conf error key: %s", user.getId(), confKey);
                FourthAnniversaryBpConf bpActConf = FourthAnniversaryBpActivityManager.instance.getCurrentActConf();
                Assertion.notNull(bpActConf, RPCErrorType.ErrorActivityEnded, "user {} 4th anniversary BP is end.", user.getId());
                UserFourthAnniversaryBpAct userBpAct = FourthAnniversaryBpActivityService.instance.getUserForthAnniversaryBpAct(user.getId(), bpActConf.id());
                if (userBpAct != null && userBpAct.isUnlockSenior()) {
                    throw RPCExceptions.error(RPCErrorType.ErrorPackageExist);
                }
                break;
            }
            case mainCityBP: {
                MainCityBPActivityConf actConf = MainCityBPActivityManager.instance.getCurrentActivityConf();
                Assertion.notNull(actConf, RPCErrorType.ErrorActivityEnded, "user %d maincity bp activity end", user.getId());
                UserMainCityBPActInfo info = MainCityBPActivityService.instance.findActInfo(user.getId());
                Assertion.notNull(info, RPCErrorType.ErrorActivityEnded, "user %d maincity bp activity end", user.getId());
                Assertion.isTrue(Time.nowLong() < info.getEnterTime() + actConf.getDuration() * Time.Day, RPCErrorType.ErrorActivityEnded,
                        "user %d maincity bp activity end", user.getId());
                Assertion.isFalse(info.isPaid(), RPCErrorType.ErrorDataError, "user &d maincity bp already paid", user.getId());
            }
            break;
            case fund: {
                Assertion.isTrue(OpenFundActivityService.instance.canBuy(user, request.gid),
                        RPCErrorType.ErrorDataError, "Fund unavailable");
                break;
            }
            case inCityWar: {
                InCityWarPayConf payConf = PaymentConfManager.instance.getInCityWarPayConfMap().get(confKey);
                Assertion.notNull(payConf, RPCErrorType.ErrorDataError, "user %d inCityWar payment conf error key: %s", user.getId(), confKey);
                InCityWarActivityConf activityConf = InCityWarActivityManager.instance.getCurrentActivityConf();
                if (payConf.getDailyCount() > 0 && PaymentService.instance.getActivityPaidCount(user.getId(), activityConf.id(), request.gid) >= payConf.getDailyCount()) {
                    throw RPCExceptions.error(RPCErrorType.ErrorFrequentPay);
                }
                break;
            }
            case luckyDraw:{
                LuckyDrawPayConf payConf = PaymentConfManager.instance.getLuckyDrawPayConfMap().get(confKey);
                Assertion.notNull(payConf, RPCErrorType.ErrorDataError, "user %d lucky draw activity payment conf error key: %s", user.getId(), confKey);
                LuckyDrawActivityConf activityConf = LuckyDrawActivityManager.instance.getCurrentActivity();
                Assertion.notNull(activityConf, RPCErrorType.ErrorActivityEnded, "user %d lucky draw activity is end.", user.getId());
                if (payConf.getCount() > 0 && PaymentService.instance.getActivityPaidCount(user.getId(), activityConf.getId(), request.gid) >= payConf.getCount()) {
                    throw RPCExceptions.error(RPCErrorType.ErrorFrequentPay);
                }
                break;
            }
            case unrivaledTalent: {
                UnrivaledTalentPayConf payConf = PaymentConfManager.instance.getUnrivaledTalentPayConfMap().get(confKey);
                Assertion.notNull(payConf, RPCErrorType.ErrorDataError, "user %d unrivaled talent payment conf error key: %s", user.getId(), confKey);
                int talentId = payConf.getTalentId();
                UnrivaledGameTalentConf talentConf = ConfigManager.getInstance().getUnrivaledGameTalentConf(talentId);
                Assertion.notNull(talentConf, RPCErrorType.ErrorDataError, "user %d pay unrivaled talent %d error", user.getId(), talentId);
                UserUnrivaledTalent talent = UserNewMiniGameService.instance.findUserUnrivaledTalent(user.getId(), talentConf.getGroup());
                if (talent != null) {
                    Assertion.isFalse(talent.getLevels().containsKey(talentId), RPCErrorType.ErrorDataError, "user %d unrivaled talent %d already paid", user.getId(), talentId);
                }
                break;
            }
            case emergencyTraining: {
                TrialPaymentConf trialPaymentConf = PaymentConfManager.instance.getTrialPaymentConfMap().get(confKey);
                Assertion.notNull(trialPaymentConf, RPCErrorType.ErrorDataError, "user %d TrialPaymentConf error key: %s", user.getId(), confKey);
                EmergencyTrainingActivityConf activityConf = EmergencyTrainingActivityManager.instance.getCurrentConf();
                Assertion.notNull(activityConf, RPCErrorType.ErrorActivityEnded, "user % emergency training activity is end.", user.getId());
                if (trialPaymentConf.getCount() > 0 && PaymentService.instance.getActivityPaidCount(user.getId(), activityConf.id(), request.gid) >= trialPaymentConf.getCount()) {
                    throw RPCExceptions.error(RPCErrorType.ErrorFrequentPay);
                }
                break;
            }
            case uraniumWishCard: {
                UraniumWishCardPayConf uraniumWishCardPayConf = PaymentConfManager.instance.getUraniumWishCardPayConfMap().get(confKey);
                Assertion.notNull(uraniumWishCardPayConf, RPCErrorType.ErrorDataError, "user %d UraniumWishCardPayConf error key: %s", user.getId(), confKey);
                UraniumWishCardActivityConf activityConf = UraniumWishCardActivityManager.instance.getCurrentConf();
                Assertion.isTrue(activityConf != null && activityConf.isDayValid(), RPCErrorType.ErrorActivityEnded, "user % UraniumWishCardActivityConf is null.", user.getId());
                if (uraniumWishCardPayConf.getBuyCount() > 0) {
                    UserUraniumWishCard userWishCard = UraniumWishCardActivityService.instance.getUserUraniumWishCard(user.getId(), activityConf.id());
                    int paidCount = PaymentService.instance.getActivityPaidCount(user.getId(), activityConf.id(), request.gid);
                    if (userWishCard != null && userWishCard.isPaid() && paidCount >= uraniumWishCardPayConf.getBuyCount()) {
                        throw RPCExceptions.error(RPCErrorType.ErrorFrequentPay);
                    }
                }
                break;
            }
            case heroLottery: {
                HeroLotteryPayConf heroLotteryPayConf = PaymentConfManager.instance.getHeroLotteryPayConfMap().get(confKey);
                Assertion.notNull(heroLotteryPayConf, RPCErrorType.ErrorDataError, "user %d HeroLotteryPayConf error key: %s", user.getId(), confKey);
                HeroLotteryActivityConf activityConf = HeroLotteryActivityManager.instance.getCurrentConf();
                Assertion.notNull(activityConf, RPCErrorType.ErrorActivityEnded, "user % HeroLotteryActivityConf is null.", user.getId());
                if (heroLotteryPayConf.getCount() > 0) {
                    int paidCount = PaymentService.instance.getActivityPaidCount(user.getId(), activityConf.id(), request.gid);
                    if (paidCount >= heroLotteryPayConf.getCount()) {
                        throw RPCExceptions.error(RPCErrorType.ErrorFrequentPay);
                    }
                }
                break;
            }
            case fifthAnniversaryGiveFlower: {
                FifthAnniversaryGiveFlowerPayConf fifthAnniversaryGiveFlowerPayConf = PaymentConfManager.instance.getFifthAnniversaryGiveFlowerMap().get(confKey);
                Assertion.notNull(fifthAnniversaryGiveFlowerPayConf, RPCErrorType.ErrorDataError, "user %d fifthAnniversarygiveflowerpayconf error key: %s", user.getId(), confKey);
                FifthAnniversaryGiveFlowerConf actConf = FifthAnniversaryGiveFlowerActivityManager.instance.getCurrentActConf();
                Assertion.notNull(actConf, RPCErrorType.ErrorDataError, "no valid gameserver givefloweractivity");
                UserFifthAnniversaryGiveFlowerActivity userActivity = FifthAnniversaryGiveFlowerService.getInstance().getUserFifthAnniversaryGiveFlowerActivity(user.getId(), actConf.id());
                int payCount = userActivity.payCount(fifthAnniversaryGiveFlowerPayConf.getGid());
                Assertion.isTrue(payCount < fifthAnniversaryGiveFlowerPayConf.getDailyCount(), RPCErrorType.ErrorDataError, "reach give flower activity pay limit");
                break;
            }
            case fifthAnniversaryBp: {
                SignBattlePassPayConf signBattlePassPayConf = PaymentConfManager.instance.getSignBattlePassPayConfMap().get(confKey);
                Assertion.notNull(signBattlePassPayConf, RPCErrorType.ErrorDataError, "user %d HeroLotteryPayConf error key: %s", user.getId(), confKey);
                FifthAnniversaryBpConf activityConf = FifthAnniversaryBpActivityManager.instance.getCurrentActConf();
                Assertion.notNull(activityConf, RPCErrorType.ErrorActivityEnded, "user % HeroLotteryActivityConf is null.", user.getId());
                int paidCount = PaymentService.instance.getActivityPaidCount(user.getId(), activityConf.id(), request.gid);
                if (paidCount > 0) {
                    throw RPCExceptions.error(RPCErrorType.ErrorFrequentPay);
                }
                break;
            }
            case survivalWar: {
                SurvivalWarPayConf survivalWarPayConf = PaymentConfManager.instance.getSurvivalWarPaymentConf(confKey);
                SurvivalWarActivityConf survivalWarActivityConf = SurvivalWarActivityManager.instance.getCurAct();
                Assertion.notNull(survivalWarActivityConf, RPCErrorType.ErrorActivityEnded, "activity closed");
                SurvivalWar survivalWar = SurvivalWarService.instance.getCurrentWar(user.getId());
                Assertion.notNull(survivalWar, RPCErrorType.ErrorActivityEnded, "activity closed");
                if (survivalWarPayConf.getDailyCount() > 0 && PaymentService.instance.getDailyPaidCount(user.getId(), request.gid, Time.nowInt()) >= survivalWarPayConf.getDailyCount()) {
                    throw RPCExceptions.error(RPCErrorType.ErrorPaidTooMuchValleyWarPack);
                }
                break;
            }
            case unrivaledMonthly:{
                UnrivaledMonthlyPayConf payConf = PaymentConfManager.instance.getUnrivaledMonthlyPayConfMap().get(confKey);
                Assertion.notNull(payConf, RPCErrorType.ErrorDataError, "user %d unrivaledMonthlyPayConf error key: %s", user.getId(), confKey);
                UnrivaledMonthlyActivityConf activityConf = UnrivaledMonthlyActivityManager.instance.getCurAct();
                Assertion.notNull(activityConf, RPCErrorType.ErrorDataError, "no valid gameserver unrivaledMonthly conf");
                UserUnrivaledMonthlyActivity userActivity = UnrivaledMonthlyActivityService.instance.queryOrCreateUserUnrivaledMonthlyActivity(user.getId(), activityConf.getId());
                int payCount = userActivity.payCount(payConf.getGid());
                Assertion.isTrue(payCount < payConf.getDailyCount(), RPCErrorType.ErrorDataError, "reach give flower activity pay limit");
                break;
            }
            case expeditionPrepare:
                ExpeditionWarPreparePaymentConf payConf = PaymentConfManager.instance.getExpeditionWarPreparePayConfMap().get(confKey);
                Assertion.notNull(payConf, RPCErrorType.ErrorDataError, "user %d expeditionWarPreparePayConf error key: %s", user.getId(), confKey);
                ExpeditionWar expeditionWar = ExpeditionWarService.instance.getCurrentWar();
                Assertion.notNull(expeditionWar, RPCErrorType.ErrorDataError, "no expedition war can not pay.");
                ExpeditionWarActivityConf activityConf = ExpeditionWarActivityManager.instance.getActById(expeditionWar.getActivityId());
                Assertion.isTrue(Objects.nonNull(activityConf) && activityConf.isPrepareValid(expeditionWar.getFight1()), RPCErrorType.ErrorDataError, "expedition war prepare pay not valid.");
                ExpeditionWarPrepareGameUser gameUser = ExpeditionWarPrepareService.instance.getExpeditionWarUser(user.getId(), expeditionWar.getId());
                Assertion.isFalse(gameUser.getPayGids().getOrDefault(payConf.getGid(), 0) < payConf.getCount(), RPCErrorType.ErrorDataError, "user pay expedition war prepare conf duplicate.");
                break;
        }

        if (isCreatedOrder(user, request.gid, 5)) {
            throw RPCExceptions.error(RPCErrorType.ErrorFrequentPay);
        }

        PaymentOrder order = PaymentService.instance.createVnUpayOrder(user.getId(), request.gid, request.upayOrderId);
        RPCVnUpayCreatePaymentOrder.Response response = new RPCVnUpayCreatePaymentOrder.Response();
        response.gameOrderId = order.getOrderId();
        if (ChannelUtil.isMaJiaChannel(user.getLoginChannel())) {
            response.ext = PaymentService.instance.getAlipaySignData2019(order);
        }
        return response;
    }

    @RPCMethodAnnotation(internal = true)
    public RPCDouyinPaymentReceipt.Response douyinPayReceipt(RequestContext context, RPCDouyinPaymentReceipt.Request request) {
        com.camelgames.PaymentDelivery.requireExternal();
        UserInfo user = AccountService.instance.getUserInfo(request.userId);
        Assertion.notNull(user, RPCErrorType.ErrorDataError, "user %d is null", request.userId);
        Assertion.isTrue(user.isLocalUser(), RPCErrorType.ErrorDataError, "user %d not local user", request.userId);
        MapNodeManager.getInstance().lockUser(user.getId());

        PaymentOrder order = PaymentService.instance.findPaymentOrder(request.gameOrderId);
        Assertion.notNull(order, RPCErrorType.ErrorDataError, "order %d not fount", request.gameOrderId);
        Assertion.isTrue(order.getUserId() == request.userId, RPCErrorType.ErrorDataError, "order %s not for user %d", request.gameOrderId, request.userId);

        RPCPaymentReceipt.Response receiptResult = new RPCPaymentReceipt.Response();
        receiptResult.result = new ViewReceiptResult();
        receiptResult.result.status = 1;
        receiptResult.result.sourceOrderId = request.sourceOrderId;
        PaymentConf verifiedProduct=PaymentConfManager.instance.getPaymentConf(order.getConfKey());
        Assertion.isTrue(verifiedProduct!=null && "douyin_pay".equals(request.source)
                && verifiedProduct.getRmbPrice()>0 && Math.abs(verifiedProduct.getRmbPrice()-request.currencyAmount)<0.005,
                RPCErrorType.ErrorDataError,"Invalid signed product or amount");
        receiptResult.result.gameOrderId=order.getOrderId();
        receiptResult.result.itemId=verifiedProduct.getProductId();
        receiptResult.result.status=Boolean.TRUE.equals(request.sandBox) ? 3 : 1;
        receiptResult.result.recordAmount = request.currencyAmount;
        RPCPay3PartyReceipt.Response pay3Resp = PaymentService.instance.processReceiptResult(user, request.source, "", receiptResult, order.getOrderId(), user.getAOZCoinMap(),
                null);
        Assertion.isTrue(pay3Resp.status==1,RPCErrorType.ErrorDataError,"Payment not settled");
        ViewService.instance.fillResponseMessage(pay3Resp);
        pay3Resp.commonResponse = context.getDefaultCommonResponse().getMessage();
        WorldMessageManager.instance.send(user.getId(), pay3Resp);

        RPCDouyinPaymentReceipt.Response response = new RPCDouyinPaymentReceipt.Response();
        response.status = pay3Resp.status;
        return response;
    }
    
    @RPCMethodAnnotation(internal = true)
    public RPCCamelPaymentReceipt.Response camelPayReceipt(RequestContext context, RPCCamelPaymentReceipt.Request request) {
        com.camelgames.PaymentDelivery.requireExternal();
        UserInfo user = AccountService.instance.getUserInfo(request.userId);
        Assertion.notNull(user, RPCErrorType.ErrorDataError, "user %d is null", request.userId);
        Assertion.isTrue(user.isLocalUser(), RPCErrorType.ErrorDataError, "user %d not local user", request.userId);

        MapNodeManager.getInstance().lockUser(user.getId());
        Assertion.isTrue(request.status == 0, RPCErrorType.ErrorDataError, "user %d webpay status error", user.getId());
        if (request.paymentType == PaymentType.webPay.id()) {
            WebPayConf conf = PaymentConfManager.instance.getWebPayConfMap().get(request.gId);
            Assertion.notNull(conf, RPCErrorType.ErrorDataError, "user %d webpay conf %d not exists", user.getId(), request.gId);

            Assertion.isTrue(PaymentConfManager.instance.isWebPay(request.source), RPCErrorType.ErrorDataError, "user %d pay web conf error", user.getId());
            Assertion.isTrue(conf.getType() == request.paymentType, RPCErrorType.ErrorDataError, "user %d pay type not same", user.getId());
        } else if (request.paymentType == PaymentType.webPayPack.id()) {
            WebGiftPayConf conf = PaymentConfManager.instance.getWebGiftPayConfMap().get(request.gId);
            Assertion.notNull(conf, RPCErrorType.ErrorDataError, "user %d webpaypack conf %d not exists", user.getId(), request.gId);

            WebPaymentPackActivityConf activityConf = WebPaymentPackActivityManager.instance.getCurrentActConf();
            Assertion.notNull(activityConf, RPCErrorType.ErrorDataError, "web pack activity not exist.");
            WebPaymentPackActivityConf.SubRewardConf subRewardConf = activityConf.getSubRewardConfMap().get(request.gId);
            Assertion.notNull(subRewardConf, RPCErrorType.ErrorDataError, "web pack activity paymentGid not exist.");
            UserWebPaymentPackActivity userActivity = WebPaymentPackActivityService.instance.getUserWebPaymentPackActivity(user.getId(), activityConf.getBase().getId());
            if (userActivity != null) {
                if (userActivity.getBuyCount().containsKey(request.gId)) {
                    Assertion.isTrue(subRewardConf.getLimit() > userActivity.getBuyCount().get(request.gId), RPCErrorType.ErrorDataError, "web pack reach buy limit.");
                }
            }

            Assertion.isTrue(request.source.startsWith(conf.getPaymentChannel()), RPCErrorType.ErrorDataError, "user %d pay web pack conf error", user.getId());
            Assertion.isTrue(conf.getType() == request.paymentType, RPCErrorType.ErrorDataError, "user %d pay type not same", user.getId());
        } else {
            Assertion.isTrue(false, RPCErrorType.ErrorDataError, "web pay type error not exist.");
        }

        PaymentOrder order = PaymentService.instance.createOrder(user.getId(), request.gId);

        RPCPaymentReceipt.Response receiptResult = new RPCPaymentReceipt.Response();
        receiptResult.result = new ViewReceiptResult();
        receiptResult.result.status = 1;
        receiptResult.result.sourceOrderId = request.sourceOrderId;
        PaymentConf verifiedProduct=PaymentConfManager.instance.getPaymentConf(order.getConfKey());
        Assertion.notNull(verifiedProduct,RPCErrorType.ErrorDataError,"Missing channel product");
        receiptResult.result.gameOrderId=order.getOrderId();
        receiptResult.result.itemId=verifiedProduct.getProductId();
        receiptResult.result.status=Boolean.TRUE.equals(request.sandBox) ? 3 : 1;
        receiptResult.result.recordAmount = request.recordAmount;

        RPCPay3PartyReceipt.Response pay3Resp = PaymentService.instance.processReceiptResult(user, request.source, "", receiptResult, order.getOrderId(), user.getAOZCoinMap(), request.invitationCode);
        Assertion.isTrue(pay3Resp.status==1,RPCErrorType.ErrorDataError,"Payment not settled");
        ViewService.instance.fillResponseMessage(pay3Resp);
        pay3Resp.commonResponse = context.getDefaultCommonResponse().getMessage();
        WorldMessageManager.instance.send(user.getId(), pay3Resp);

        RPCCamelPaymentReceipt.Response response = new RPCCamelPaymentReceipt.Response();
        response.status = pay3Resp.status;
        return response;
    }

}
