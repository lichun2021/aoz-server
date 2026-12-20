package com.camelgames.doomsdayserver.rpc.impl;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.ServerEnums.MailTextType;
import com.camelgames.doomsdayserver.bean.CityBuff;
import com.camelgames.doomsdayserver.bean.FadeCardInfo;
import com.camelgames.doomsdayserver.bean.MonthCardInfo;
import com.camelgames.doomsdayserver.bean.PaymentRecord;
import com.camelgames.doomsdayserver.bean.PaymentRefund;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.TkWarItem;
import com.camelgames.doomsdayserver.bean.UraniumCardInfo;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.ValleyWarItem;
import com.camelgames.doomsdayserver.bean.WeekCardInfo;
import com.camelgames.doomsdayserver.bean.activity.actcollectionfornewuser.UserAcCumuLoginAct;
import com.camelgames.doomsdayserver.bean.activity.blackfriday.UserBigHitAct;
import com.camelgames.doomsdayserver.bean.activity.blackfriday.UserCumuLoginAct;
import com.camelgames.doomsdayserver.bean.activity.common.AllianceBountyActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.MainCityBPActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.MainCityBPActivityConf.MainCityBPReward;
import com.camelgames.doomsdayserver.bean.activity.common.NewLotteryActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.threekingdom.ThreeKingdomActivityConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserAllianceBountyActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserCatchFishAct;
import com.camelgames.doomsdayserver.bean.activity.user.UserCollectHeroAct;
import com.camelgames.doomsdayserver.bean.activity.user.UserCollectHeroActTask;
import com.camelgames.doomsdayserver.bean.activity.user.UserEmergencyTrainingItem;
import com.camelgames.doomsdayserver.bean.activity.user.UserFifthAnniversaryBpAct;
import com.camelgames.doomsdayserver.bean.activity.user.UserFifthAnniversaryGiveFlowerActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserFourthAnniversaryBpAct;
import com.camelgames.doomsdayserver.bean.activity.user.UserHeroLotteryActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserMainCityBPActInfo;
import com.camelgames.doomsdayserver.bean.activity.user.UserUraniumWishCard;
import com.camelgames.doomsdayserver.bean.items.ItemInfo;
import com.camelgames.doomsdayserver.bean.mail.ActivityMail;
import com.camelgames.doomsdayserver.bean.mail.MailText;
import com.camelgames.doomsdayserver.bean.royalwar.RoyalWarItem;
import com.camelgames.doomsdayserver.configs.CatchFishActivityConf;
import com.camelgames.doomsdayserver.configs.CatchFishFoodPayConf;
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
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.GroupPurchasingAlliancePaymentConf;
import com.camelgames.doomsdayserver.configs.GroupPurchasingServerPaymentConf;
import com.camelgames.doomsdayserver.configs.HeroLotteryPayConf;
import com.camelgames.doomsdayserver.configs.InCityWarPayConf;
import com.camelgames.doomsdayserver.configs.ItemConf.ItemLevelConf;
import com.camelgames.doomsdayserver.configs.ItemConfManager;
import com.camelgames.doomsdayserver.configs.ItemMojoConfManager;
import com.camelgames.doomsdayserver.configs.LuckyDrawPayConf;
import com.camelgames.doomsdayserver.configs.MonopolyPayConf;
import com.camelgames.doomsdayserver.configs.MonthCardConf;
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
import com.camelgames.doomsdayserver.configs.WebGiftPayConf;
import com.camelgames.doomsdayserver.configs.WeekCardConf;
import com.camelgames.doomsdayserver.configs.actcollectionfornewuser.AcCumuLoginActivityConf;
import com.camelgames.doomsdayserver.configs.blackfriday.BigHitActivityConf;
import com.camelgames.doomsdayserver.configs.blackfriday.CumuLoginActivityConf;
import com.camelgames.doomsdayserver.configs.blackfriday.CumuLoginRuleConf;
import com.camelgames.doomsdayserver.configs.fifthanniversary.FifthAnniversaryBpConf;
import com.camelgames.doomsdayserver.configs.fourthanniversary.FourthAnniversaryBpConf;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.log.RewardLog.RewardLogRequestType;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCGmPaymentRefund;
import com.camelgames.doomsdayserver.royalwar.RoyalService;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.AOZCoinPayService;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.ActivityTipService;
import com.camelgames.doomsdayserver.service.AllianceBountyActivityService;
import com.camelgames.doomsdayserver.service.CatchFishActivityService;
import com.camelgames.doomsdayserver.service.CityBuffService;
import com.camelgames.doomsdayserver.service.CollectHeroActivityService;
import com.camelgames.doomsdayserver.service.EmergencyTrainingActivityService;
import com.camelgames.doomsdayserver.service.FadeCardService;
import com.camelgames.doomsdayserver.service.FifthAnniversaryBpActivityService;
import com.camelgames.doomsdayserver.service.FifthAnniversaryGiveFlowerService;
import com.camelgames.doomsdayserver.service.FourthAnniversaryBpActivityService;
import com.camelgames.doomsdayserver.service.HeroLotteryActivityService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.MailService;
import com.camelgames.doomsdayserver.service.MainCityBPActivityService;
import com.camelgames.doomsdayserver.service.PaymentRefundAOZCoinService;
import com.camelgames.doomsdayserver.service.PaymentRefundService;
import com.camelgames.doomsdayserver.service.PaymentService;
import com.camelgames.doomsdayserver.service.TextService;
import com.camelgames.doomsdayserver.service.UraniumCardService;
import com.camelgames.doomsdayserver.service.UraniumWishCardActivityService;
import com.camelgames.doomsdayserver.service.WeekCardService;
import com.camelgames.doomsdayserver.service.actcollectionfornewuser.AcCumuLoginActivityService;
import com.camelgames.doomsdayserver.service.activity.common.AllianceBountyActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.CatchFishActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.CollectHeroActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.EmergencyTrainingActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.FifthAnniversaryBpActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.FourthAnniversaryBpActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.MainCityBPActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.NewLotteryActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.UraniumWishCardActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.actcollectionfornewuser.AcCumuLoginActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.blackfriday.BigHitActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.blackfriday.CumuLoginActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.threekingdom.ThreeKingdomActivityManager;
import com.camelgames.doomsdayserver.service.blackfriday.BigHitActivityService;
import com.camelgames.doomsdayserver.service.blackfriday.CumuLoginActivityService;
import com.camelgames.doomsdayserver.service.items.ItemService;
import com.camelgames.doomsdayserver.service.newminigame.UserNewMiniGameService;
import com.camelgames.doomsdayserver.survivalwar.SurvivalWarService;
import com.camelgames.doomsdayserver.bean.SurvivalWarItem;
import com.camelgames.doomsdayserver.threekingdom.ThreeKingdomService;
import com.camelgames.doomsdayserver.threekingdom.bean.gamedb.TkHuntTreasureUser;
import com.camelgames.doomsdayserver.valleywar.ValleyWarService;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RPCAnnotation
public class PaymentRefundHandler {

    @RPCMethodAnnotation(internal = true)
    public RPCGmPaymentRefund.Response gmPaymentRefund(RequestContext context, RPCGmPaymentRefund.Request request) {
        com.camelgames.PaymentDelivery.requireExternal();
        StringBuilder sb = new StringBuilder();

        long userId = request.refundUid;
        String sourceOrderId = request.sourceOrderId;
        long refundTime = request.refundTime;
        Assertion.isFalse(Strings.isNullOrEmpty(sourceOrderId), RPCErrorType.ErrorDataError, "user: %d source:%s is empty", userId, sourceOrderId);
        if(PaymentRefundService.instance.hasRefunded(request.refundUid, request.sourceOrderId) || PaymentRefundAOZCoinService.instance.hasRefunded(request.refundUid, request.sourceOrderId)) {
            RPCGmPaymentRefund.Response resp = new RPCGmPaymentRefund.Response();
            resp.punishStr = "user " + userId + " source " + sourceOrderId + " refund again";
            return resp;
        }
        MapNodeManager.getInstance().lockUser(userId);
        UserInfo user = AccountService.instance.getUserInfo(userId);
        Assertion.isTrue(user != null && user.isLocalUser(), RPCErrorType.ErrorDataError, "user:%d source:%s wrong server:%d", userId, sourceOrderId, ConstantConfig.server_id);
        PaymentRecord record = PaymentRefundService.instance.findRefundRecord(userId, sourceOrderId);
        Assertion.notNull(record, RPCErrorType.ErrorDataError, "user:%d source:%s null payment_record", userId, sourceOrderId);

        if (PaymentConfManager.instance.isAOZCoinPaymentGid(record.getGid()) || PaymentConfManager.instance.isAOZCoinExPaymentGid(record.getGid())
                || PaymentConfManager.instance.isWebPayGid(record.getGid()) || record.getGid() == AOZCoinPayService.payDuplicateGid) {
            /**
             * 新增处理美金/人民币买代币的退款逻辑
             *
             * 一个退款PaymentRecord对应多个PaymentRefund是个不好的设计,建议后面项目最好是改成1对1
             */
            RPCGmPaymentRefund.Response resp = PaymentRefundAOZCoinService.instance.refundAOZCoin(user, record, refundTime);

            processMail(user);

            return resp;
        }

        List<Reward> realTake = Lists.newArrayList();
        if (PaymentConfManager.instance.isFadeCardGid(record.getGid())) {
            FadeCardConf conf = PaymentConfManager.instance.getFadeCardConfByGid(record.getGid());
            FadeCardInfo info = FadeCardService.instance.getFadeCardInfo(user.getId(), record.getGid());
            if (info != null && conf != null) {
                PaymentRefundAOZCoinService.logToDb(user.getId(), info.getGid(), info.getStartTime(), info.getEndTime(), info.getLastRewardTime(), "fade_card");

                int maxDay = (int) Math.max(1, (Math.min(30, (Time.nowLong() - info.getStartTime()) / Time.Day)));
                for (int i = 0; i < maxDay; i++) {
                    realTake.addAll(conf.getRewards());
                }

                info.doRefund();
                FadeCardService.instance.update(info);
            }
        } else if (PaymentConfManager.instance.isMonthCardGid(record.getGid())) {
            MonthCardConf conf = PaymentConfManager.instance.getMonthCardConfByGid(record.getGid());
            MonthCardInfo info = PaymentService.instance.getMonthCardInfo(user.getId());
            if (info != null && conf != null) {
                PaymentRefundAOZCoinService.logToDb(user.getId(), 0, info.getStartTime(), info.getEndTime(), info.getLastRewardTime(), "month_card");

                int maxDay = (int) Math.max(1, (Math.min(30, (Time.nowLong() - info.getStartTime()) / Time.Day))); // 购买当天自动领取
                for (int i = 0; i < maxDay; i++) {
                    realTake.addAll(conf.getRewards());
                }

                info.doRefund();
                PaymentService.instance.updateMonthCardInfo(info);
            }
        } else if (PaymentConfManager.instance.isUraniumCardGid(record.getGid())) {
            UraniumCardConf conf = PaymentConfManager.instance.getUraniumCardConfByGid(record.getGid());
            UraniumCardInfo info = UraniumCardService.instance.getUraniumCardInfo(user.getId());
            if (info != null && conf != null) {
                PaymentRefundAOZCoinService.logToDb(user.getId(), 0, info.getStartTime(), info.getEndTime(), info.getLastRewardTime(), "uranium_card");
                int maxDay = (int) Math.max(1, (Math.min(30, (Time.nowLong() - info.getStartTime()) / Time.Day)));
                for (int i = 0; i < maxDay; i++) {
                    realTake.addAll(conf.getRewards());
                }

                info.doRefund();
                UraniumCardService.instance.update(info);
            }
        } else if (PaymentConfManager.instance.isWeekCardGid(record.getGid())) {
            WeekCardConf conf = PaymentConfManager.instance.getWeekCardConfByGid(record.getGid());
            WeekCardInfo info = WeekCardService.instance.getWeekCardInfo(user.getId(), record.getGid());
            if (info != null && conf != null) {
                PaymentRefundAOZCoinService.logToDb(user.getId(), info.getGid(), info.getStartTime(), info.getEndTime(), info.getLastRewardTime(), "week_card");

                int maxDay = (int) (Math.min(7, (Time.nowLong() - info.getStartTime()) / Time.Day));
                for (int i = 0; i < maxDay; i++) {
                    realTake.addAll(conf.getRewards());
                }

                info.doRefund();
                WeekCardService.instance.update(info);
            }
        } else if (PaymentConfManager.instance.isNewLotteryGid(record.getGid())) {
            NewLotteryActivityConf conf = NewLotteryActivityManager.instance.getActivityConf(record.getPackageActivityId());
            if (conf == null) {
                LoggerService.error("NewLotteryActivityConf activityId="+record.getPackageActivityId()+", conf == null");
            }
            if (record.getLuckyCoins() > 0) {
                if (conf != null) {
                    realTake.add(new Reward(conf.getCostGid(), 0, record.getLuckyCoins()));
                }
            }
            if (record.getFreeLuckyCoins() > 0) {
                if (conf != null) {
                    realTake.add(new Reward(conf.getCostGid(), 0, record.getFreeLuckyCoins()));
                }
            }
        } else if (PaymentConfManager.instance.isCatchFishPaymentGid(record.getGid())) {
            //TODO 运营待定
            CatchFishActivityConf actConf = CatchFishActivityManager.instance.getActConfById(record.getPackageActivityId());
            if (actConf == null) {
                LoggerService.error("user {} actId {} error.", user.getId(), record.getPackageActivityId());
            } else {
                UserCatchFishAct userAct = CatchFishActivityService.instance.getUserCatchFishAct(user.getId(), record.getPackageActivityId());
                if (userAct != null) {
                    userAct.setFishMapType(0);
                    CatchFishActivityService.instance.update(userAct);
                    // CatchFishFoodPayConf conf = PaymentConfManager.instance.getCatchFishFoodPayConfByGid(record.getGid());
                    //realTake.add(new Reward(GlobalType.mojo.id(), 0, ???));
                }
            }
        } else if (PaymentConfManager.instance.isCatchFishFoodPaymentGid(record.getGid())) {
            CatchFishFoodPayConf conf = PaymentConfManager.instance.getCatchFishFoodPayConfByGid(record.getGid());
            if (conf != null) {
                realTake.add(new Reward(GlobalType.itemCatchFishFood.id(), conf.getFishFoodNum()));
            }
        } else if (PaymentConfManager.instance.isTitanActiveGid(record.getGid())) {
            TitanActivePaymentConf conf = PaymentConfManager.instance.getTitanActivePaymentConfByGid(record.getGid());
            if (conf != null) {
                realTake.addAll(conf.getRewards());
            }
        } else if (PaymentConfManager.instance.isAllianceBountyPaymentGid(record.getGid())) {
            AllianceBountyActivityConf conf = AllianceBountyActivityManager.instance.getActivityConf(record.getPackageActivityId());
            if (conf == null) {
                LoggerService.error("AllianceBountyActivityConf activityId="+record.getPackageActivityId()+", conf == null");
            }
            UserAllianceBountyActivity userEntry = AllianceBountyActivityService.instance.findUserAllianceBountyActivity(record.getUserId(), record.getPackageActivityId());
            if (conf != null && userEntry != null) {
                userEntry.setBuyAdvancedReward(false);
                int totalMojo = 0;
                int currentLevel = conf.getPersonalRewardsLevel(userEntry.getBountyTotal());
                for (int level = 1; level <= currentLevel; level++) {
                    userEntry.setPaidRewardStatus(level, GameEnums.RewardStatus.locked.id());
                    int refundMojo = conf.getPersonalRewardConf(level).getRefundMojo();
                    totalMojo += refundMojo;
                }
                realTake.add(new Reward(GlobalType.mojo.id(), 0, totalMojo));
                AllianceBountyActivityService.instance.update(userEntry);
            }
        } else if (PaymentConfManager.instance.isBigHitPaymentGid(record.getGid())) {
            BigHitActivityConf actConf = BigHitActivityManager.instance.getActivity(record.getPackageActivityId());
            if (actConf == null) {
                LoggerService.error("BigHitActivityConf activityId=" + record.getPackageActivityId() + ", conf == null");
            } else {
                UserBigHitAct userAct = BigHitActivityService.instance.getUserAct(record.getUserId(), actConf);
                if (userAct != null) {
                    if (userAct.getTakeRewardStatus() == GameEnums.BigHitTakeState.taked.id()) {
                        realTake.add(new Reward(GlobalType.mojo.id(), 0, userAct.getHitMojo()));
                    } else {
                        userAct.setTakeRewardStatus(GameEnums.BigHitTakeState.taked.id());
                    }
                    BigHitActivityService.instance.updateUserAct(userAct);
                }
            }
        } else if (PaymentConfManager.instance.isCumuLoginPaymentGid(record.getGid())) {
            CumuLoginActivityConf actConf = CumuLoginActivityManager.instance.getActivity(record.getPackageActivityId());
            if (actConf == null) {
                LoggerService.error("CumuLogin activityId=" + record.getPackageActivityId() + ", conf == null");
            } else {
                UserCumuLoginAct userAct = CumuLoginActivityService.instance.getUserAct(record.getUserId(), actConf);
                if (userAct != null) {
                    for (CumuLoginRuleConf ruleConf : actConf.getRuleConfList()) {
                        //仅处理购买领到的奖励内容
                        if (ruleConf.getDay() > 0 && userAct.getCumuDays() >= ruleConf.getDay()) {
                            realTake.addAll(ruleConf.getRewards());
                        }
                    }

                    userAct.setBuyStatus(GameEnums.BlackFridayBuyState.refund.id());
                    // userAct.setPaiedLoginTime(0);
                    // userAct.setTakePaidRewardStaus(GameEnums.BlackFridayTaskStateEnum.GET_REWARD.id());
                    // userAct.setCumuDays(0);

                    CumuLoginActivityService.instance.getStorageManager().update(userAct);
                }
            }
        } else if (PaymentConfManager.instance.isAcCumuLoginPaymentGid(record.getGid())) {
            AcCumuLoginActivityConf acCumuLoginActivityConf = AcCumuLoginActivityManager.instance.getActivity(record.getPackageActivityId());
            if (acCumuLoginActivityConf == null) {
                LoggerService.error("CumuLogin activityId=" + record.getPackageActivityId() + ", conf == null");
            } else {
                UserAcCumuLoginAct userAcCumuLoginAct = AcCumuLoginActivityService.instance.getUserAct(record.getUserId(), acCumuLoginActivityConf);
                if (userAcCumuLoginAct != null) {
                    for (CumuLoginRuleConf ruleConf : acCumuLoginActivityConf.getRuleConfList()) {
                        //仅处理购买领到的奖励内容
                        if (ruleConf.getDay() > 0 && userAcCumuLoginAct.getCumuDays() >= ruleConf.getDay()) {
                            realTake.addAll(ruleConf.getRewards());
                        }
                    }

                    userAcCumuLoginAct.setBuyStatus(GameEnums.BlackFridayBuyState.notBuy.id());
                    userAcCumuLoginAct.setPaiedLoginTime(0);
                    userAcCumuLoginAct.setTakePaidRewardStaus(GameEnums.BlackFridayTaskStateEnum.UN_FINISH.id());
                    userAcCumuLoginAct.setCumuDays(0);

                    CumuLoginActivityService.instance.getStorageManager().update(userAcCumuLoginAct);
                }
            }
        }else if (PaymentConfManager.instance.isValleyWarPaymentGid(record.getGid())) {
            ValleyWarPaymentConf conf = PaymentConfManager.instance.getValleyWarPaymentConfByGid(record.getGid());
            if (conf != null) {
                if (conf.getRewards() != null && conf.getRewards().size() > 0) {
                    realTake.addAll(conf.getRewards());
                }
                realTake.add(new Reward(GlobalType.ValleyWarShopCoin.id(), 0, conf.getCoin()));
            }
        }else if (PaymentConfManager.instance.isTkWarPaymentGid(record.getGid())) {
            TkWarPaymentConf conf = PaymentConfManager.instance.getTkWarPaymentConfByGid(record.getGid());
            if (conf != null) {
                if (conf.getRewards() != null && conf.getRewards().size() > 0) {
                    realTake.addAll(conf.getRewards());
                }
                realTake.add(new Reward(GlobalType.tkWarShopCoin.id(), 0, conf.getCoin()));
            }
        } else if (PaymentConfManager.instance.isTkHurtTreasurePaymentGid(record.getGid())) {
            TkHuntTreasurePaymentConf conf = PaymentConfManager.instance.getTkHuntTreasurePaymentConfByGid(record.getGid());
            if (conf != null) {
                if (conf.getRewards() != null && conf.getRewards().size() > 0) {
                    realTake.addAll(conf.getRewards());
                }
                ThreeKingdomActivityConf activityConf = ThreeKingdomActivityManager.instance.getRecentConf();
                if(activityConf!=null) {
                    TkHuntTreasureUser tkHuntTreasureUser = ThreeKingdomService.instance.findHuntTreasureUser(userId, activityConf.getBase().getId());
                    if(tkHuntTreasureUser!= null && tkHuntTreasureUser.getBuiedNum()>0){
                        tkHuntTreasureUser.setBuiedNum(tkHuntTreasureUser.getBuiedNum()-1);
                        ThreeKingdomService.instance.updateLocalDBEntry(tkHuntTreasureUser);
                    }
                }
            }
        }else if (PaymentConfManager.instance.isGroupPurchasingAlliancePaymentGid(record.getGid())) {
            GroupPurchasingAlliancePaymentConf conf = PaymentConfManager.instance.getGroupPurchasingAlliancePaymentConfByGid(record.getGid());
            if (conf != null) {
                if (conf.getRewards() != null && conf.getRewards().size() > 0) {
                    realTake.addAll(conf.getRewards());
                }
            }
        } else if (PaymentConfManager.instance.isGroupPurchasingServerPaymentGid(record.getGid())) {
            GroupPurchasingServerPaymentConf conf = PaymentConfManager.instance.getGroupPurchasingServerPaymentConfByGid(record.getGid());
            if (conf != null) {
                if (conf.getRewards() != null && conf.getRewards().size() > 0) {
                    realTake.addAll(conf.getRewards());
                }
            }
        } else if (PaymentConfManager.instance.isConstructPaymentGid(record.getGid())) {
            ConstructPayConf conf = PaymentConfManager.instance.getConstructPayConfGidMap().get(record.getGid());
            if (conf != null) {
                realTake.add(new Reward(GlobalType.buildActivityCoin.id(), conf.getCoin()));
            }
        } else if (PaymentConfManager.instance.isSTWarHospitalPaymentGid(record.getGid())) {
            STWarHospitalPayConf conf = PaymentConfManager.instance.getSTWarHospitalPayConfGidMap().get(record.getGid());
            if (conf != null) {
                realTake.add(new Reward(GlobalType.spaceWarHospitalItem.id(), conf.getCoin()));
            }
        } else if (PaymentConfManager.instance.isValidMonopolyPaymentGid(record.getGid())) {
            MonopolyPayConf conf = PaymentConfManager.instance.getMonopolyPayConfGidMap().get(record.getGid());
            if (conf != null && conf.getRewards() != null && conf.getRewards().size() > 0) {
                realTake.addAll(conf.getRewards());
            }
        } else if (PaymentConfManager.instance.isValidFourthAnniPaymentGid(record.getGid())) {
            FourthAnniversaryBpConf actConf = FourthAnniversaryBpActivityManager.instance.getActConfById(record.getPackageActivityId());
            if (actConf == null) {
                LoggerService.error("user %d actId % FourthAnniversaryBpConf is null.", user.getId(), record.getPackageActivityId());
            } else {
                FourthAnniversaryBpPayConf conf = PaymentConfManager.instance.getFourthAnniversaryBpPayConf(record.getGid());
                if (conf != null) {
                    UserFourthAnniversaryBpAct userBpAct = FourthAnniversaryBpActivityService.instance.getUserForthAnniversaryBpAct(user.getId(), actConf.id());
                    if (userBpAct != null && !userBpAct.getLayerSeniorSet().isEmpty()) {
                        userBpAct.setUnlockSenior(false);
                        FourthAnniversaryBpActivityService.instance.update(userBpAct);
                        for (FourthAnniversaryBpConf.ScoreRewardConf layerConf : actConf.getScoreRewardMap().values()) {
                            if (userBpAct.hasLayerSenior(layerConf.getLevel())) {
                                realTake.addAll(layerConf.getPaidReward());
                            }
                        }
                    }
                }
            }
        } else if (PaymentConfManager.instance.isValidMainCityBPPaymentGid(record.getGid())) {
            MainCityBPActivityConf conf = MainCityBPActivityManager.instance.getCurrentActivityConf();
            if (conf != null) {
                UserMainCityBPActInfo info = MainCityBPActivityService.instance.findActInfo(record.getUserId());
                if (info != null) {
                    info.setPaid(false);
                    MainCityBPActivityService.instance.update(info);
                    int cityLevel = info.getPaidRewardLevel();
                    for (int i = cityLevel; i >= 1; i--) {
                        MainCityBPReward rewardConf = conf.getRewards().get(i);
                        realTake.addAll(rewardConf.getPayRewards());
                    }
                }
            }
        } else if (PaymentConfManager.instance.isValidInCityWarPaymentGid(record.getGid())) {
            InCityWarPayConf conf = PaymentConfManager.instance.getInCityWarPayConfGidMap().get(record.getGid());
            if (conf != null && conf.getRewards() != null && conf.getRewards().size() > 0) {
                realTake.addAll(conf.getRewards());
            }
        } else if (PaymentConfManager.instance.isValidCollectHeroPaymentGid(record.getGid())) {
            CollectHeroActivityConf actConf = CollectHeroActivityManager.instance.getActConfById(record.getPackageActivityId());
            if (actConf != null) {
                CollectHeroPayConf conf = PaymentConfManager.instance.getCollectHeroPayConf(record.getGid());
                realTake.addAll(conf.getRewards());
                UserCollectHeroAct userAct = CollectHeroActivityService.instance.getUserCollectHeroAct(user.getId());
                if (userAct != null) {
                    boolean userActChange = false;
                    Optional<CollectHeroActivityConf.HeroGroupConf> groupConfOpt = actConf.getHeroGroupMap().values().stream().filter(group -> {
                        return group.getGidList().contains(conf.getHeroGid());
                    }).findFirst();
                    if (groupConfOpt.isPresent()) {
                        CollectHeroActivityConf.HeroGroupConf groupConf = groupConfOpt.get();
                        int idx = userAct.getGroupRewardList().indexOf(groupConf.getId());
                        if (idx >= 0) {
                            userAct.getGroupRewardList().remove(idx);
                            userAct.getComplete().remove(groupConf.getId());
                            userActChange = true;
                            realTake.addAll(groupConf.getRewards());
                        }
                        int index = userAct.getRewardList().indexOf(GameEnums.CollectHeroTask.RECORD.id());
                        if (index >= 0) {
                            userAct.getRewardList().remove(index);
                            userActChange = true;
                            realTake.addAll(actConf.getCollectReward());
                        }
                    }
                    CollectHeroActivityConf.TaskConf taskConf = actConf.getTaskConfByHeroGid(conf.getHeroGid());
                    if (taskConf != null) {
                        UserCollectHeroActTask userTask = CollectHeroActivityService.instance.getUserCollectHeroActTasks(user.getId()).get(taskConf.getId());
                        if (userTask != null) {
                            List<Integer> removeIds = Lists.newArrayList();
                            if (userTask.haveHero(conf.getHeroGid())) {
                                // 假设玩家完成任务所用的碎片都是从活动礼包里买的，则退单以后，任务无法达成
                                int c = 0;
                                if (!userTask.getReward().isEmpty()) {
                                    c = Collections.max(userTask.getReward()) - (userTask.getGidList().size() - 1);
                                }
                                if (c > 0) {
                                    // 退单后，相当于多领了n个阶段的奖励
                                    ArrayList<Integer> progressCountList = Lists.newArrayList(userTask.getReward());
                                    Collections.sort(progressCountList);
                                    Collections.reverse(progressCountList);
                                    for (; c > 0; c--) {
                                        Integer removeRewardCount = progressCountList.remove(0);
                                        List<Reward> reward = taskConf.getReward(removeRewardCount);
                                        if (reward != null) {
                                            realTake.addAll(reward);
                                            removeIds.add(removeRewardCount);
                                        }
                                    }
                                    if (!removeIds.isEmpty()) {
                                        userTask.getReward().removeAll(removeIds);
                                        int index = userTask.getGidList().indexOf(conf.getHeroGid());
                                        if (index >= 0) {
                                            userTask.getGidList().remove(index);
                                        }
                                        CollectHeroActivityService.instance.update(userTask);
                                    }
                                }
                            }
                            int index = userAct.getRewardList().indexOf(GameEnums.CollectHeroTask.ACTION.id());
                            if (index >= 0) {
                                userAct.getRewardList().remove(index);
                                userActChange = true;
                                realTake.addAll(actConf.getTaskReward());
                            }
                        }
                    }
                    if (userActChange) {
                        CollectHeroActivityService.instance.update(userAct);
                    }
                }
                CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
            } else {
                LoggerService.error("user %d actId % CollectHeroActivityConf is null.", user.getId(), record.getPackageActivityId());
            }
        } else if (PaymentConfManager.instance.isLuckDrawPaymentGid(record.getGid())) {
            LuckyDrawPayConf conf = PaymentConfManager.instance.getLuckyDrawPayConfGidMap().get(record.getGid());
            if (conf != null) {
                realTake.add(new Reward(GlobalType.itemLuckyDraw.id(), conf.getNum()));
            }
        } else if (PaymentConfManager.instance.isValidUnrivaledTalentPaymentGid(record.getGid())) {
            UnrivaledTalentPayConf conf = PaymentConfManager.instance.getUnrivaledTalentPayConfGidMap().get(record.getGid());
            if (conf != null) {
                UserNewMiniGameService.instance.refundTalent(user.getId(), conf.getTalentId());
            }
        } else if (PaymentConfManager.instance.isValidTrialPaymentGid(record.getGid())) {
            TrialPaymentConf conf = PaymentConfManager.instance.getTrialPaymentConfGidMap().get(record.getGid());
            if (conf != null) {
                realTake.addAll(conf.getRewards());
            }
        } else if (PaymentConfManager.instance.isValidUraniumWishCardPaymentGid(record.getGid())) {
            UraniumWishCardPayConf conf = PaymentConfManager.instance.getUraniumWishCardPayConf(record.getGid());
            if (conf != null) {
                UserUraniumWishCard userWishCard = UraniumWishCardActivityService.instance.getUserUraniumWishCard(user.getId(), record.getPackageActivityId());
                if (userWishCard != null && userWishCard.isPaid()) {
                    realTake.add(new Reward(GlobalType.itemMagicCrystal, userWishCard.getItemCount() + userWishCard.getMailCount()));
                    // userWishCard.setDailyCountUsed(userWishCard.getDailyCount());
                    userWishCard.setExtraCountUsed(userWishCard.getExtraCount());
                    // userWishCard.setEndTime(Time.nowLong());
                    userWishCard.setMail(true);
                    UraniumWishCardActivityService.instance.update(userWishCard);
                    UraniumWishCardActivityConf activityConf = UraniumWishCardActivityManager.instance.getConfById(record.getPackageActivityId());
                    if (activityConf != null) {
                        CommonResponse.addDeleteView(user.getId(), ActivityExhibitionItem.class, activityConf.id());
                    }
                }
            }
        } else if (PaymentConfManager.instance.isValidHeroLotteryPaymentGid(record.getGid())) {
            HeroLotteryPayConf conf = PaymentConfManager.instance.getHeroLotteryPayConf(record.getGid());
            if (conf != null) {
                realTake.add(new Reward(GlobalType.itemHeroLotteryCoin, conf.getCoin()));
            }
        } else if (PaymentConfManager.instance.isValidFifthAnniversaryGiveFlowerPaymentGid(record.getGid())) {
            FifthAnniversaryGiveFlowerPayConf conf = PaymentConfManager.instance.getFifthAnniversaryGiveFlowerPayConf(record.getGid());
            if (conf != null) {
                UserFifthAnniversaryGiveFlowerActivity userActivity = FifthAnniversaryGiveFlowerService.getInstance().getUserFifthAnniversaryGiveFlowerActivity(userId, record.getPackageActivityId());
                userActivity.refundCount(record.getGid());
                FifthAnniversaryGiveFlowerService.instance.update(userActivity);
                realTake.addAll(conf.getSpecialRewards());
                realTake.addAll(conf.getRewards());
            }
        } else if (PaymentConfManager.instance.isValidSignBattlePassPaymentGid(record.getGid())) {
            SignBattlePassPayConf payConf = PaymentConfManager.instance.getSignBattlePassPayConf(record.getGid());
            if (payConf != null) {
                List<Reward> rewards = Lists.newArrayList();
                FifthAnniversaryBpConf conf = FifthAnniversaryBpActivityManager.instance.getActById(record.getPackageActivityId());
                UserFifthAnniversaryBpAct userActivity = FifthAnniversaryBpActivityService.getInstance().getUserFifthAnniversaryBpAct(user.getId(), conf);
                if (conf != null) {
                    Map<Integer, FifthAnniversaryBpConf.SubRewardConf> rewardConfMap = conf.getRewardConfMap();
                    userActivity.getPaymentBpState().forEach((k, v) -> {
                        if (v == GameEnums.ActivityTaskStatus.rewarded.id()) {
                            rewards.addAll(rewardConfMap.get(k).getCostReward());
                        }
                    });
                }
                rewards.addAll(payConf.getRewards());
                userActivity.refund();
                FifthAnniversaryBpActivityService.getInstance().updateUserFifthAnniversaryBpAct(userActivity);
                realTake.addAll(rewards);
            }
        } else if (PaymentConfManager.instance.isRoyalWarPaymentGid(record.getGid())) {
            RoyalWarPayConf conf = PaymentConfManager.instance.getRoyalWarPaymentConfByGid(record.getGid());
            if (conf != null) {
                if (conf.getRewards() != null && conf.getRewards().size() > 0) {
                    realTake.addAll(conf.getRewards());
                }
                realTake.add(new Reward(GlobalType.itemRWCoin.id(), 0, conf.getCoin()));
            }
        } else if (PaymentConfManager.instance.isSurvivalWarPaymentGid(record.getGid())) {
            SurvivalWarPayConf conf = PaymentConfManager.instance.getSurvivalWarPaymentConfByGid(record.getGid());
            if (conf != null) {
                if (conf.getRewards() != null && !conf.getRewards().isEmpty()) {
                    realTake.addAll(conf.getRewards());
                }
                realTake.add(new Reward(GlobalType.survivalCoupons.id(), 0, conf.getCoin()));
            }
        } else if (PaymentConfManager.instance.isValidUnrivaledMonthlyPaymentGid(record.getGid())) {
            UnrivaledMonthlyPayConf conf = PaymentConfManager.instance.getUnrivaledMonthlyPayConf(record.getGid());
            if (conf != null) {
                if (conf.getRewards() != null && !conf.getRewards().isEmpty()) {
                    realTake.addAll(conf.getRewards());
                }
                realTake.add(new Reward(GlobalType.itemUnrialedMonthlyCoin.id(), 0, conf.getCoin()));
            }
        } else if (PaymentConfManager.instance.getWebGiftPayConfMap().containsKey(record.getGid())) {
            WebGiftPayConf payConf = PaymentConfManager.instance.getWebGiftPayConfMap().get(record.getGid());
            realTake.addAll(payConf.getRewards());
            if (payConf.getFreeflame() > 0) {
                realTake.add(new Reward(GlobalType.freeAozCoin.id(), 0, payConf.getFreeflame()));
            }
        } else if (PaymentConfManager.instance.isValidExpeditionWarPreparePaymentGid(record.getGid())) {
            ExpeditionWarPreparePaymentConf conf = PaymentConfManager.instance.getExpeditionWarPreparePayConf(record.getGid());
            if (conf != null) {
                if (conf.getRewards() != null && !conf.getRewards().isEmpty()) {
                    realTake.addAll(conf.getRewards());
                }
            }
        } else {
            if (record.getMojo() > 0) {
                realTake.add(new Reward(GlobalType.mojo.id(), 0, record.getMojo()));
            }
            if (record.getFreeMojo() > 0) {
                realTake.add(new Reward(GlobalType.freeMojo.id(), 0, record.getFreeMojo()));
            }
            if (record.getPackageRewards() != null) {
                realTake.addAll(record.getPackageRewards());
            }
        }

        if (realTake.isEmpty()) {
            PaymentRefund extra = new PaymentRefund();
            extra.setUserId(user.getId());
            extra.setSourceOrderId(record.getSourceOrderId());
            extra.setRefundTime(refundTime);
            extra.setCurrencyAmmount(record.getCurrencyAmmount());
            extra.setPaymentChannel(record.getPaymentChannel());
            PaymentRefundService.instance.createRefund(extra);
        } else {
            for (Reward reward : realTake) {
                if (reward.getId() == GlobalType.mojo.id() || reward.getId() == GlobalType.freeMojo.id()) {
                    processMojo(user, reward, sourceOrderId, refundTime, record.getCurrencyAmmount(), record.getPaymentChannel());
                } else if (reward.getId() == GlobalType.itemHeroLotteryCoin.id()) {
                    processHeroLotteryCoin(user, reward, sourceOrderId, refundTime, record);
                } else if (ConfigManager.getInstance().getItemConfMap().containsKey(reward.getId()) || GlobalType.isActivityItem(reward.getId())) {
                    processItem(user, reward, sourceOrderId, refundTime, record.getCurrencyAmmount(), record.getPaymentChannel());
                } else if (reward.getId() == GlobalType.itemMagicCrystal.id()) {
                    processUraniumMine(user, reward, sourceOrderId, refundTime, record.getCurrencyAmmount(), record.getPaymentChannel());
                } else if (ConfigManager.getInstance().getGvgItemConfMap().containsKey(reward.getId())) {
                    processValleyWarItem(user, reward, sourceOrderId, refundTime, record.getCurrencyAmmount(), record.getPaymentChannel());
                }else if (ConfigManager.getInstance().getTKItemConfMap().containsKey(reward.getId())) {
                    processTkWarItem(user, reward, sourceOrderId, refundTime, record.getCurrencyAmmount(), record.getPaymentChannel());
                } else if (ConfigManager.getInstance().getTrailItemConfMap().containsKey(reward.getId())) {
                    processTrialItem(user, reward, sourceOrderId, refundTime, record.getCurrencyAmmount(), record.getPaymentChannel());
                } else if (ConfigManager.getInstance().getRoyalWarItemConfs().containsKey(reward.getId())) {
                    processRoyalItem(user, reward, sourceOrderId, refundTime, record.getCurrencyAmmount(), record.getPaymentChannel());
                } else if (ConfigManager.getInstance().getSurvivalWarItemConfMap().containsKey(reward.getId())) {
                    processSurvivalItem(user, reward, sourceOrderId, refundTime, record.getCurrencyAmmount(), record.getPaymentChannel());
                }
//                else if (ArtifactConfManager.isArtifactItem(reward.getId())) {
//                    processArtifactItem(user, reward, sourceOrderId, refundTime, record.getCurrencyAmmount(), record.getPaymentChannel());
//                } 
                else {
                    processOther(user, reward, sourceOrderId, refundTime, record.getCurrencyAmmount(), record.getPaymentChannel());
                }
            }
            processGoogle(user, record, refundTime);
        }
        AccountService.instance.update(user);

        processMail(user);

        RPCGmPaymentRefund.Response resp = new RPCGmPaymentRefund.Response();
        resp.punishStr = sb.toString();
        return resp;
    }

    private void processUraniumMine(UserInfo user, Reward realTake, String sourceOrderId, long refundTime, float currencyAmmount, String paymentChannel) {
        PaymentRefund umRefund = PaymentRefundService.instance.findRefund(user.getId(), sourceOrderId, GlobalType.itemMagicCrystal.id(), 0);
        if (umRefund == null) {
            umRefund = new PaymentRefund();
            umRefund.setUserId(user.getId());
            umRefund.setSourceOrderId(sourceOrderId);
            umRefund.setRefundTime(refundTime);
            umRefund.setGid(GlobalType.itemMagicCrystal.id());
            umRefund.setLvl(0);
            umRefund.setOldCnt(user.getMagicCrystal());
            umRefund.setCurrencyAmmount(currencyAmmount);
            umRefund.setPaymentChannel(paymentChannel);
            PaymentRefundService.instance.createRefund(umRefund);
        }
        PaymentRefundService.instance.updateRefund(umRefund);
        int before = user.getMagicCrystal();
        int newRemoveCnt = realTake.getCount();
        if (user.getMagicCrystal() >= newRemoveCnt) {
            user.setMagicCrystal(user.getMagicCrystal() - newRemoveCnt);
            newRemoveCnt = 0;
        } else {
            newRemoveCnt = newRemoveCnt - user.getMagicCrystal();
            user.setMagicCrystal(0);
        }
        AccountService.instance.update(user);
        CommonResponse.getUpdate(user.getId()).magicCrystal = user.getMagicCrystal();

        RequestContext.addRewardLog(user.getId(), new RewardLog(GlobalType.itemMagicCrystal.getId(), user.getMagicCrystal() - before, RewardLogRequestType.PaymentRefund, String.valueOf(user.getMagicCrystal())));

        if (realTake.getId() == GlobalType.itemMagicCrystal.id()) {
            umRefund.setNeedSubCnt(umRefund.getNeedSubCnt() + realTake.getCount());
        }
        umRefund.setNewCnt(user.getMagicCrystal());
        umRefund.setRealSubCnt(umRefund.getOldCnt() - umRefund.getNewCnt());
        PaymentRefundService.instance.updateRefund(umRefund);
    }

    private void processMojo(UserInfo user, Reward realTake, String sourceOrderId, long refundTime, float currencyAmmount, String paymentChannel) {
        PaymentRefund mojoRefund = PaymentRefundService.instance.findRefund(user.getId(), sourceOrderId, GlobalType.mojo.id(), 0);
        if (mojoRefund == null) {
            mojoRefund = new PaymentRefund();
            mojoRefund.setUserId(user.getId());
            mojoRefund.setSourceOrderId(sourceOrderId);
            mojoRefund.setRefundTime(refundTime);
            mojoRefund.setGid(GlobalType.mojo.id());
            mojoRefund.setLvl(0);
            mojoRefund.setOldCnt(user.getMojo());
            mojoRefund.setCurrencyAmmount(currencyAmmount);
            mojoRefund.setPaymentChannel(paymentChannel);
            PaymentRefundService.instance.createRefund(mojoRefund);
        }
        PaymentRefundService.instance.updateRefund(mojoRefund);

        PaymentRefund freeRefund = PaymentRefundService.instance.findRefund(user.getId(), sourceOrderId, GlobalType.freeMojo.id(), 0);
        if (freeRefund == null) {
            freeRefund = new PaymentRefund();
            freeRefund.setUserId(user.getId());
            freeRefund.setSourceOrderId(sourceOrderId);
            freeRefund.setRefundTime(refundTime);
            freeRefund.setGid(GlobalType.freeMojo.id());
            freeRefund.setLvl(0);
            freeRefund.setOldCnt(user.getFreeMojo());
            freeRefund.setCurrencyAmmount(currencyAmmount);
            freeRefund.setPaymentChannel(paymentChannel);
            PaymentRefundService.instance.createRefund(freeRefund);
        }

        int beforeMojo = user.getMojo();
        int beforeFreeMojo = user.getFreeMojo();

        int newRemoveCnt = realTake.getCount();
        if (user.getMojo() >= newRemoveCnt) {
            user.setMojo(user.getMojo() - newRemoveCnt);
            newRemoveCnt = 0;
        } else {
            newRemoveCnt = newRemoveCnt - user.getMojo();
            user.setMojo(0);
        }
        if (user.getFreeMojo() >= newRemoveCnt) {
            user.setFreeMojo(user.getFreeMojo() - newRemoveCnt);
        } else {
            user.setFreeMojo(0);
        }
        AccountService.instance.update(user);
        CommonResponse.getUpdate(user.getId()).mojo = user.getMojoAndFreeMojo();

        RequestContext.addRewardLog(user.getId(), new RewardLog(GlobalType.mojo.getId(), user.getMojo() - beforeMojo, RewardLogRequestType.PaymentRefund, String.valueOf(user.getMojo())));
        RequestContext.addRewardLog(user.getId(), new RewardLog(GlobalType.freeMojo.getId(), user.getFreeMojo() - beforeFreeMojo, RewardLogRequestType.PaymentRefund, String.valueOf(user.getFreeMojo())));

        if (realTake.getId() == GlobalType.mojo.id()) {
            mojoRefund.setNeedSubCnt(mojoRefund.getNeedSubCnt() + realTake.getCount());
        }
        mojoRefund.setNewCnt(user.getMojo());
        mojoRefund.setRealSubCnt(mojoRefund.getOldCnt() - mojoRefund.getNewCnt());
        PaymentRefundService.instance.updateRefund(mojoRefund);

        if (realTake.getId() == GlobalType.freeMojo.id()) {
            freeRefund.setNeedSubCnt(freeRefund.getNeedSubCnt() + realTake.getCount());
        }
        freeRefund.setNewCnt(user.getFreeMojo());
        freeRefund.setRealSubCnt(freeRefund.getOldCnt() - freeRefund.getNewCnt());
        PaymentRefundService.instance.updateRefund(freeRefund);
    }

    private void processValleyWarItem(UserInfo user, Reward realTake, String sourceOrderId, long refundTime, float currencyAmmount, String paymentChannel) {
        ValleyWarItem item = ValleyWarService.instance.findValleyWarItem(user.getId(), realTake.getId());

        int oldItemCnt = item == null ? 0 : item.getCount();

        PaymentRefund refund = PaymentRefundService.instance.findRefund(user.getId(), sourceOrderId, realTake.getId(), realTake.getLevel());
        if (refund == null) {
            refund = new PaymentRefund();
            refund.setUserId(user.getId());
            refund.setSourceOrderId(sourceOrderId);
            refund.setRefundTime(refundTime);
            refund.setGid(realTake.getId());
            refund.setLvl(realTake.getLevel());
            refund.setOldCnt(oldItemCnt);
            refund.setCurrencyAmmount(currencyAmmount);
            refund.setPaymentChannel(paymentChannel);
            PaymentRefundService.instance.createRefund(refund);
        }

        if (item != null) {
            item.setCount(Math.max(0, item.getCount() - realTake.getCount()));
            if (item.getCount() == 0) {
                ValleyWarService.instance.deleteValleyWarItem(item);
            } else {
                ValleyWarService.instance.updateValleyWarItem(item);
            }
        }

        int newItemCnt = item == null ? 0 : item.getCount();

        refund.setNewCnt(newItemCnt);
        refund.setNeedSubCnt(refund.getNeedSubCnt() + realTake.getCount());
        refund.setRealSubCnt(refund.getOldCnt() - refund.getNewCnt());
        PaymentRefundService.instance.updateRefund(refund);

        RequestContext.addRewardLog(user.getId(), new RewardLog(realTake.getId(), realTake.getLevel(), newItemCnt - oldItemCnt, RewardLogRequestType.PaymentRefund));
    }


    private void processTkWarItem(UserInfo user, Reward realTake, String sourceOrderId, long refundTime, float currencyAmmount, String paymentChannel) {
        TkWarItem item = ThreeKingdomService.instance.findTkWarItem(user.getId(), realTake.getId());

        int oldItemCnt = item == null ? 0 : item.getCount();

        PaymentRefund refund = PaymentRefundService.instance.findRefund(user.getId(), sourceOrderId, realTake.getId(), realTake.getLevel());
        if (refund == null) {
            refund = new PaymentRefund();
            refund.setUserId(user.getId());
            refund.setSourceOrderId(sourceOrderId);
            refund.setRefundTime(refundTime);
            refund.setGid(realTake.getId());
            refund.setLvl(realTake.getLevel());
            refund.setOldCnt(oldItemCnt);
            refund.setCurrencyAmmount(currencyAmmount);
            refund.setPaymentChannel(paymentChannel);
            PaymentRefundService.instance.createRefund(refund);
        }

        if (item != null) {
            item.setCount(Math.max(0, item.getCount() - realTake.getCount()));
            if (item.getCount() == 0) {
                ThreeKingdomService.instance.deleteTkWarItem(item);
            } else {
                ThreeKingdomService.instance.updateTkWarItem(item);
            }
        }

        int newItemCnt = item == null ? 0 : item.getCount();

        refund.setNewCnt(newItemCnt);
        refund.setNeedSubCnt(refund.getNeedSubCnt() + realTake.getCount());
        refund.setRealSubCnt(refund.getOldCnt() - refund.getNewCnt());
        PaymentRefundService.instance.updateRefund(refund);

        RequestContext.addRewardLog(user.getId(), new RewardLog(realTake.getId(), realTake.getLevel(), newItemCnt - oldItemCnt, RewardLogRequestType.PaymentRefund));
    }

    private void processHeroLotteryCoin(UserInfo user, Reward realTake, String sourceOrderId, long refundTime, PaymentRecord record) {
        UserHeroLotteryActivity userLottery = HeroLotteryActivityService.instance.getUserHeroLotteryActivity(user.getId(), record.getPackageActivityId());
        int oldItemCnt = userLottery == null ? 0 : userLottery.getCoin();
        PaymentRefund refund = PaymentRefundService.instance.findRefund(user.getId(), sourceOrderId, realTake.getId(), realTake.getLevel());
        if (refund == null) {
            refund = new PaymentRefund();
            refund.setUserId(user.getId());
            refund.setSourceOrderId(sourceOrderId);
            refund.setRefundTime(refundTime);
            refund.setGid(realTake.getId());
            refund.setLvl(realTake.getLevel());
            refund.setOldCnt(oldItemCnt);
            refund.setCurrencyAmmount(record.getCurrencyAmmount());
            refund.setPaymentChannel(record.getPaymentChannel());
            PaymentRefundService.instance.createRefund(refund);
        }
        int newItemCnt = 0;
        if (userLottery != null) {
            if (oldItemCnt > realTake.getCount()) {
                userLottery.setCoin(userLottery.getCoin() - realTake.getCount());
            } else {
                userLottery.setCoin(0);
            }
            HeroLotteryActivityService.instance.update(userLottery);
            newItemCnt = userLottery.getCoin();
        }
        refund.setNewCnt(newItemCnt);
        refund.setNeedSubCnt(refund.getNeedSubCnt() + realTake.getCount());
        refund.setRealSubCnt(refund.getOldCnt() - refund.getNewCnt());
        PaymentRefundService.instance.updateRefund(refund);
        RequestContext.addRewardLog(user.getId(), new RewardLog(realTake.getId(), realTake.getLevel(), newItemCnt - oldItemCnt, RewardLogRequestType.PaymentRefund));
    }

    private void processSurvivalItem(UserInfo user, Reward realTake, String sourceOrderId, long refundTime, float currencyAmount, String paymentChannel) {
        SurvivalWarItem item = SurvivalWarService.instance.findItem(user.getId(), realTake.getId());
        int oldItemCnt = item == null ? 0 : item.getCount();
        PaymentRefund refund = PaymentRefundService.instance.findRefund(user.getId(), sourceOrderId, realTake.getId(), realTake.getLevel());
        if (refund == null) {
            refund = new PaymentRefund();
            refund.setUserId(user.getId());
            refund.setGid(realTake.getId());
            refund.setOldCnt(oldItemCnt);
            refund.setLvl(realTake.getLevel());
            refund.setRefundTime(refundTime);
            refund.setSourceOrderId(sourceOrderId);
            refund.setPaymentChannel(paymentChannel);
            refund.setCurrencyAmmount(currencyAmount);
            PaymentRefundService.instance.createRefund(refund);
        }
        if (item != null) {
            item.setCount(Math.max(0, item.getCount() - realTake.getCount()));
            if (item.getCount() == 0) {
                SurvivalWarService.instance.delete(item);
            } else {
                SurvivalWarService.instance.update(item);
            }
        }
        int newItemCnt = item == null ? 0 : item.getCount();
        refund.setNewCnt(newItemCnt);
        refund.setNeedSubCnt(refund.getNeedSubCnt() + realTake.getCount());
        refund.setRealSubCnt(refund.getOldCnt() - refund.getNewCnt());
        PaymentRefundService.instance.updateRefund(refund);
        RequestContext.addRewardLog(user.getId(), new RewardLog(realTake.getId(), realTake.getLevel(), newItemCnt - oldItemCnt, RewardLogRequestType.PaymentRefund));
     }

    private void processRoyalItem(UserInfo user, Reward realTake, String sourceOrderId, long refundTime, float currencyAmmount, String paymentChannel) {
        RoyalWarItem item = RoyalService.instance.findItem(user.getId(), realTake.getId());

        int oldItemCnt = item == null ? 0 : item.getCount();

        PaymentRefund refund = PaymentRefundService.instance.findRefund(user.getId(), sourceOrderId, realTake.getId(), realTake.getLevel());
        if (refund == null) {
            refund = new PaymentRefund();
            refund.setUserId(user.getId());
            refund.setSourceOrderId(sourceOrderId);
            refund.setRefundTime(refundTime);
            refund.setGid(realTake.getId());
            refund.setLvl(realTake.getLevel());
            refund.setOldCnt(oldItemCnt);
            refund.setCurrencyAmmount(currencyAmmount);
            refund.setPaymentChannel(paymentChannel);
            PaymentRefundService.instance.createRefund(refund);
        }

        if (item != null) {
            item.setCount(Math.max(0, item.getCount() - realTake.getCount()));
            if (item.getCount() == 0) {
                RoyalService.instance.delete(item);
            } else {
                RoyalService.instance.update(item);
            }
        }

        int newItemCnt = item == null ? 0 : item.getCount();

        refund.setNewCnt(newItemCnt);
        refund.setNeedSubCnt(refund.getNeedSubCnt() + realTake.getCount());
        refund.setRealSubCnt(refund.getOldCnt() - refund.getNewCnt());
        PaymentRefundService.instance.updateRefund(refund);

        RequestContext.addRewardLog(user.getId(), new RewardLog(realTake.getId(), realTake.getLevel(), newItemCnt - oldItemCnt, RewardLogRequestType.PaymentRefund));

    }

    private void processTrialItem(UserInfo user, Reward realTake, String sourceOrderId, long refundTime, float currencyAmmount, String paymentChannel) {
        EmergencyTrainingActivityConf conf = EmergencyTrainingActivityManager.instance.getCurrentConf();
        UserEmergencyTrainingItem item = null;
        if (conf != null) {
            item = EmergencyTrainingActivityService.instance.findItem(user.getId(), conf.id(), realTake.getId(), realTake.getLevel());
        }
        int oldItemCnt = item == null ? 0 : item.getCount();
        PaymentRefund refund = PaymentRefundService.instance.findRefund(user.getId(), sourceOrderId, realTake.getId(), realTake.getLevel());
        if (refund == null) {
            refund = new PaymentRefund();
            refund.setUserId(user.getId());
            refund.setSourceOrderId(sourceOrderId);
            refund.setRefundTime(refundTime);
            refund.setGid(realTake.getId());
            refund.setLvl(realTake.getLevel());
            refund.setOldCnt(oldItemCnt);
            refund.setCurrencyAmmount(currencyAmmount);
            refund.setPaymentChannel(paymentChannel);
            PaymentRefundService.instance.createRefund(refund);
        }

        if (item != null) {
            item.setCount(Math.max(0, item.getCount() - realTake.getCount()));
            if (item.getCount() == 0) {
                EmergencyTrainingActivityService.instance.delete(item);
            } else {
                EmergencyTrainingActivityService.instance.update(item);
            }
        }

        int newItemCnt = item == null ? 0 : item.getCount();

        refund.setNewCnt(newItemCnt);
        refund.setNeedSubCnt(refund.getNeedSubCnt() + realTake.getCount());
        refund.setRealSubCnt(refund.getOldCnt() - refund.getNewCnt());
        PaymentRefundService.instance.updateRefund(refund);

        RequestContext.addRewardLog(user.getId(), new RewardLog(realTake.getId(), realTake.getLevel(), newItemCnt - oldItemCnt, RewardLogRequestType.PaymentRefund));
    }


    private void processItem(UserInfo user, Reward realTake, String sourceOrderId, long refundTime, float currencyAmmount, String paymentChannel) {
        if (realTake.getId() == GlobalType.itemWarHorn.id() && realTake.getLevel() != ItemInfo.DefaultLevel) {
            ItemLevelConf conf = ItemConfManager.getInstance().getItemLevelConf(realTake.getId(), realTake.getLevel());
            int subCnt = realTake.getCount() * GameUtility.convertStringToList(conf.getEffectValue2(), Integer.class).get(1);
            realTake = new Reward(GlobalType.itemWarHorn.id(), ItemInfo.DefaultLevel, subCnt);
        }
        if (realTake.getId() == GlobalType.itemBuildPermanentQueue.id()) {
            CityBuff buff = CityBuffService.instance.findBuff(user.getId(), GlobalType.itemBuildQueue);
            if (buff != null && buff.isPermanentSkin()) {
                CityBuffService.instance.delete(buff);
            }
        }
        ItemInfo item = ItemService.instance.getItem(user.getId(), realTake.getId(), realTake.getLevel());

        int oldItemCnt = item == null ? 0 : item.getCount();

        PaymentRefund refund = PaymentRefundService.instance.findRefund(user.getId(), sourceOrderId, realTake.getId(), realTake.getLevel());
        if (refund == null) {
            refund = new PaymentRefund();
            refund.setUserId(user.getId());
            refund.setSourceOrderId(sourceOrderId);
            refund.setRefundTime(refundTime);
            refund.setGid(realTake.getId());
            refund.setLvl(realTake.getLevel());
            refund.setOldCnt(oldItemCnt);
            refund.setCurrencyAmmount(currencyAmmount);
            refund.setPaymentChannel(paymentChannel);
            PaymentRefundService.instance.createRefund(refund);
        }

        if (item != null) {
            item.setCount(Math.max(0, item.getCount() - realTake.getCount()));
            if (item.getCount() == 0) {
                ItemService.instance.delete(item);
            } else {
                ItemService.instance.update(item);
            }
        }

        int newItemCnt = item == null ? 0 : item.getCount();

        refund.setNewCnt(newItemCnt);
        refund.setNeedSubCnt(refund.getNeedSubCnt() + realTake.getCount());
        refund.setRealSubCnt(refund.getOldCnt() - refund.getNewCnt());
        PaymentRefundService.instance.updateRefund(refund);

        RequestContext.addRewardLog(user.getId(), new RewardLog(realTake.getId(), realTake.getLevel(), newItemCnt - oldItemCnt, RewardLogRequestType.PaymentRefund));
    }


    private void processOther(UserInfo user, Reward realTake, String sourceOrderId, long refundTime, float currencyAmmount, String paymentChannel) {
        PaymentRefund refund = PaymentRefundService.instance.findRefund(user.getId(), sourceOrderId, realTake.getId(), realTake.getLevel());
        if (refund == null) {
            refund = new PaymentRefund();
            refund.setUserId(user.getId());
            refund.setSourceOrderId(sourceOrderId);
            refund.setRefundTime(refundTime);
            refund.setGid(realTake.getId());
            refund.setLvl(realTake.getLevel());
            refund.setCurrencyAmmount(currencyAmmount);
            refund.setNeedSubCnt(realTake.getCount());
            refund.setPaymentChannel(paymentChannel);
            PaymentRefundService.instance.createRefund(refund);
        } else {
            refund.setNeedSubCnt(refund.getNeedSubCnt() + realTake.getCount());
            PaymentRefundService.instance.updateRefund(refund);
        }
    }

    private void processMail(UserInfo user) {
        String title = ConfigManager.getInstance().getMultiLangTextConfMap().get("refund_title").getText(user.getLanguage());
        String content = ConfigManager.getInstance().getMultiLangTextConfMap().get("refund_content").getText(user.getLanguage());

        ActivityMail mail = new ActivityMail();
        mail.setReceiver(user.getId());
        mail.setUserId(user.getId());
        mail.setMailType(MailType.ActivityAnno);
        mail.setActivityId(0);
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

    private void processGoogle(UserInfo user, PaymentRecord record, long refundTime) {
//        if (!record.getPaymentChannel().contains("google")) {
//            return;
//        }
        int camelGoogleMojo = 0;
        List<PaymentRefund> refunds = PaymentRefundService.instance.findRefundList(user.getId(), record.getSourceOrderId());
        for (PaymentRefund refund : refunds) {
            if (refund.getGid() == GlobalType.mojo.id() || refund.getGid() == GlobalType.freeMojo.id()) {
                camelGoogleMojo += (refund.getNeedSubCnt() - refund.getRealSubCnt());
            } else {
                camelGoogleMojo += (int) Math.ceil(ItemMojoConfManager.instance.getMojo(refund.getGid(), refund.getLvl()) * (refund.getNeedSubCnt() - refund.getRealSubCnt()));
            }
        }

        PaymentRefund extra = new PaymentRefund();
        extra.setUserId(user.getId());
        extra.setSourceOrderId(record.getSourceOrderId());
        extra.setRefundTime(refundTime);
        extra.setCurrencyAmmount(record.getCurrencyAmmount());
        extra.setNeedSubCnt(camelGoogleMojo);
        extra.setPaymentChannel(record.getPaymentChannel());

        // 按照 付费钻石, 免费, 铁, 石头, 木头, 粮食 扣除
        {
            long oldCnt = user.getMojo();
            if (user.getMojo() >= camelGoogleMojo) {
                user.setMojo(user.getMojo() - camelGoogleMojo);
                camelGoogleMojo = 0;
            } else {
                camelGoogleMojo -= user.getMojo();
                user.setMojo(0);
            }
            extra.setExtra(GlobalType.mojo, oldCnt - user.getMojo());
            RequestContext.addRewardLog(user.getId(), new RewardLog(GlobalType.mojo.getId(), (int) (user.getMojo() - oldCnt), RewardLogRequestType.PaymentRefund, String.valueOf(user.getMojo())));
        }
        {
            long oldCnt = user.getFreeMojo();
            if (user.getFreeMojo() >= camelGoogleMojo) {
                user.setFreeMojo(user.getFreeMojo() - camelGoogleMojo);
                camelGoogleMojo = 0;
            } else {
                camelGoogleMojo -= user.getFreeMojo();
                user.setFreeMojo(0);
            }
            extra.setExtra(GlobalType.freeMojo, oldCnt - user.getFreeMojo());
            RequestContext.addRewardLog(user.getId(), new RewardLog(GlobalType.freeMojo.getId(), (int) (user.getFreeMojo() - oldCnt), RewardLogRequestType.PaymentRefund, String.valueOf(user.getFreeMojo())));
        }
        {
            long camelGoogleRss = camelGoogleMojo * GlobalConf.instance.getResChangeRateMap().get(GlobalType.mojo.id());
            List<GlobalType> rssTypes = Lists.newArrayList(GlobalType.iron, GlobalType.oil, GlobalType.rareEarth, GlobalType.food);
            for (GlobalType rssType : rssTypes) {
                long oldCnt = user.getTotalRes(rssType);

                long rssCount = user.getTotalRes(rssType);
                long rssRate = GlobalConf.instance.getResChangeRateMap().get(rssType.id());
                if (rssCount >= camelGoogleRss / rssRate) {
                    user.setRes(rssType, rssCount - camelGoogleRss / rssRate);
                    camelGoogleRss = 0;
                } else {
                    camelGoogleRss -= rssCount * rssRate;
                    user.setRes(rssType, 0);
                }
                extra.setExtra(rssType, oldCnt - user.getTotalRes(rssType));
                RequestContext.addRewardLog(user.getId(), new RewardLog(rssType.id(), 0, (int) (user.getTotalRes(rssType) - oldCnt), RewardLogRequestType.PaymentRefund, String.valueOf(user.getTotalRes(rssType))));
            }
        }
        PaymentRefundService.instance.createRefund(extra);
    }

}
