package com.camelgames.doomsdayserver.service;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.CityBuff;
import com.camelgames.doomsdayserver.bean.FadeCardInfo;
import com.camelgames.doomsdayserver.bean.MonthCardInfo;
import com.camelgames.doomsdayserver.bean.PaymentRecord;
import com.camelgames.doomsdayserver.bean.PaymentRefundAOZCoin;
import com.camelgames.doomsdayserver.bean.PaymentRefundAOZCoin.PaymentRefundDetail;
import com.camelgames.doomsdayserver.bean.PaymentRefundAOZCoin.PaymentRefundOrder;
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
import com.camelgames.doomsdayserver.bean.activity.user.UserHeroLotteryActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserMainCityBPActInfo;
import com.camelgames.doomsdayserver.bean.activity.user.UserUraniumWishCard;
import com.camelgames.doomsdayserver.bean.items.ItemInfo;
import com.camelgames.doomsdayserver.bean.royalwar.RoyalWarItem;
import com.camelgames.doomsdayserver.configs.CatchFishActivityConf;
import com.camelgames.doomsdayserver.configs.CatchFishFoodPayConf;
import com.camelgames.doomsdayserver.configs.CollectHeroActivityConf;
import com.camelgames.doomsdayserver.configs.CollectHeroPayConf;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstructPayConf;
import com.camelgames.doomsdayserver.configs.EmergencyTrainingActivityConf;
import com.camelgames.doomsdayserver.configs.ExpeditionWarPreparePaymentConf;
import com.camelgames.doomsdayserver.configs.FadeCardConf;
import com.camelgames.doomsdayserver.configs.FifthAnniversaryGiveFlowerPayConf;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.GroupPurchasingAlliancePaymentConf;
import com.camelgames.doomsdayserver.configs.GroupPurchasingServerPaymentConf;
import com.camelgames.doomsdayserver.configs.HeroLotteryPayConf;
import com.camelgames.doomsdayserver.configs.InCityWarPayConf;
import com.camelgames.doomsdayserver.configs.ItemConf.ItemLevelConf;
import com.camelgames.doomsdayserver.configs.ItemConfManager;
import com.camelgames.doomsdayserver.configs.ItemMojoConfManager;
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
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.log.RewardLog.RewardLogRequestType;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCGmPaymentRefund;
import com.camelgames.doomsdayserver.royalwar.RoyalService;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.actcollectionfornewuser.AcCumuLoginActivityService;
import com.camelgames.doomsdayserver.service.activity.common.AllianceBountyActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.CatchFishActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.CollectHeroActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.EmergencyTrainingActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.FifthAnniversaryBpActivityManager;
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
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.valleywar.ValleyWarService;
import com.camelgames.messages.internalrpc.RPCSuccessRecordFlameRefund;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public class PaymentRefundAOZCoinService {
    public static PaymentRefundAOZCoinService instance = new PaymentRefundAOZCoinService();

    public GameStorageManager getStorageManager() {
        return AccountService.instance.getStorageManager();
    }

    public void createRefund(PaymentRefundAOZCoin refund) {
        this.getStorageManager().create(refund);
    }

    public void updateRefund(PaymentRefundAOZCoin refund) {
        this.getStorageManager().update(refund);
    }

    public List<PaymentRefundAOZCoin> findRefundList(long userId) {
        return this.getStorageManager().query(PaymentRefundAOZCoin.class, userId);
    }

    public PaymentRefundAOZCoin findRefund(long userId, String sourceOrderId) {
        Optional<PaymentRefundAOZCoin> o = this.findRefundList(userId).stream().filter(l -> l.isSameOrder(sourceOrderId)).findAny();
        return o.isPresent() ? o.get() : null;
    }

    public boolean hasRefunded(long userId, String sourceOrderId) {
        return this.findRefund(userId, sourceOrderId) != null;
    }

    public RPCGmPaymentRefund.Response refundAOZCoin(UserInfo user, PaymentRecord record, long refundTime) {
        StringBuilder sb = new StringBuilder();

        Set<String> refundedGameOrderId = Sets.newHashSet();
        {
            List<PaymentRefundAOZCoin> coins = this.findRefundList(user.getId());
            for (PaymentRefundAOZCoin l : coins) {
                for (PaymentRefundOrder t : l.getOrderInfo()) {
                    refundedGameOrderId.add(t.getGameOrderId());
                }
            }
        }

        int needSub = getTotalAozCoin(record);

        // 第一步:先处理user_info gmflame, freeFlame, flame
        int oldGmAOZCoin = user.getGmAozCoin();
        int oldFreeAOZCoin = user.getFreeAozCoin();
        int oldAOZCoin = user.getAozCoin();

        if (needSub >= user.getGmAozCoin()) {
            needSub -= user.getGmAozCoin();
            user.setGmAozCoin(0);
        } else {
            user.setGmAozCoin(user.getGmAozCoin() - needSub);
            needSub = 0;
        }

        if (needSub >= user.getFreeAozCoin()) {
            needSub -= user.getFreeAozCoin();
            user.setFreeAozCoin(0);
        } else {
            user.setFreeAozCoin(user.getFreeAozCoin() - needSub);
            needSub = 0;
        }

        if (needSub >= user.getAozCoin()) {
            needSub -= user.getAozCoin();
            user.setAozCoin(0);
        } else {
            user.setAozCoin(user.getAozCoin() - needSub);
            needSub = 0;
        }

        // 第二步:根据totalFlame找到所有要扣除的代币购买礼包的订单
        List<PaymentRecord> needSubRecords = Lists.newArrayList();
        if (needSub > 0) {
            List<PaymentRecord> aozCoinRecords = PaymentService.instance.queryPaymentRecordsWithSql(user).stream().filter(l -> AOZCoinPayService.isAOZPay(l.getSource()) && !refundedGameOrderId.contains(
                    l.getGameOrderId())).collect(Collectors.toList());
            Collections.reverse(aozCoinRecords);
            for (PaymentRecord l : aozCoinRecords) {
                long totalAozCoin = getTotalAozCoin(l);
                if (needSub >= totalAozCoin) {
                    needSubRecords.add(l);
                    needSub -= totalAozCoin;
                }
                if (needSub == 0) {
                    break;
                }
            }
            aozCoinRecords.removeAll(needSubRecords);
            if (needSub > 0 && aozCoinRecords.size() > 0) {
                // 按照代币总价升序,支付时间降序,判断第一个订单是否满足要求
                Collections.sort(aozCoinRecords, new Comparator<PaymentRecord>() {
                    @Override
                    public int compare(PaymentRecord o1, PaymentRecord o2) {
                        long totalAozCoin1 = getTotalAozCoin(o1);
                        long totalAozCoin2 = getTotalAozCoin(o2);
                        if (totalAozCoin1 == totalAozCoin2) {
                            return Long.compare(o2.getCreateTime(), o1.getCreateTime());
                        }
                        return Long.compare(totalAozCoin1, totalAozCoin2);
                    }
                });

                final int MIN_AOZ_COIN = 100;
                long tempSubCnt = getTotalAozCoin(aozCoinRecords.get(0));
                if (needSub + MIN_AOZ_COIN > tempSubCnt) {
                    needSubRecords.add(aozCoinRecords.get(0));
                }
            }
        }

        // 执行扣东西的逻辑
        PaymentRefundAOZCoin f = new PaymentRefundAOZCoin();
        f.setUserId(user.getId());
        f.setSourceOrderId(record.getSourceOrderId());
        f.setRefundTime(refundTime);
        f.setPaymentChannel(record.getPaymentChannel());
        for (PaymentRecord l : needSubRecords) {
            PaymentRefundOrder o = new PaymentRefundOrder();
            o.setGameOrderId(l.getGameOrderId());
            o.setSourceOrderId(l.getSourceOrderId());
            f.getOrderInfo().add(o);
        }

        // 第三步:取除代币外所有需要扣除的物品
        List<Reward> realTake = realTake(user, needSubRecords);
        if (record.getPackageRewards() != null && record.getPackageRewards().size() > 0) {
            realTake.addAll(record.getPackageRewards());
        }

        for (Reward reward : realTake) {
            if (reward.getId() == GlobalType.mojo.id() || reward.getId() == GlobalType.freeMojo.id()) {
                processMojo(user, reward, f);
            } else if (reward.getId() == GlobalType.itemHeroLotteryCoin.id()) {
                processHeroLotteryCoin(user, reward, f, record);
            } else if (ConfigManager.getInstance().getItemConfMap().containsKey(reward.getId()) || GlobalType.isActivityItem(reward.getId())) {
                processItem(user, reward, f);
            } else if (reward.getId() == GlobalType.itemMagicCrystal.id()) {
                processUraniumMine(user, reward, f);
            } else if (ConfigManager.getInstance().getGvgItemConfMap().containsKey(reward.getId())) {
                processValleyWarItem(user, reward, f);
            } else if (ConfigManager.getInstance().getTKItemConfMap().containsKey(reward.getId())) {
                processTkWarItem(user, reward, f);
            } else if (ConfigManager.getInstance().getTrailItemConfMap().containsKey(reward.getId())) {
                processTrialItem(user, reward, f);
            } else if (ConfigManager.getInstance().getRoyalWarItemConfs().containsKey(reward.getId())) {
                processRoyalItem(user, reward, f);
            } else if (ConfigManager.getInstance().getSurvivalWarItemConfMap().containsKey(reward.getId())) {
                processSurvivalItem(user, reward, f);
            } else {
                processOther(user, reward, f);
            }
        }
        processGoogle(user, f);

        int aozCoinChange = user.getAozCoin() - oldAOZCoin;
        int freeAOZCoinChange = user.getFreeAozCoin() - oldFreeAOZCoin;
        int gmAOZCoinChange = user.getGmAozCoin() - oldGmAOZCoin;
       
        f.setRefundAOZCoin(aozCoinChange);
        f.setRefundFreeAOZCoin(freeAOZCoinChange);
        f.setRefundGmAOZCoin(gmAOZCoinChange);
        
        PaymentRefundAOZCoinService.instance.createRefund(f);

        AccountService.instance.update(user);
        
        CommonResponse.getUpdate(user.getId()).aozCoin = user.getAOZCoinAndFreeAOZCoin();

        RequestContext.addRewardLog(user.getId(), new RewardLog(GlobalType.gmAozCoin.getId(), gmAOZCoinChange, RewardLogRequestType.PaymentRefund, String.valueOf(user.getGmAozCoin())));
        RequestContext.addRewardLog(user.getId(), new RewardLog(GlobalType.freeAozCoin.getId(), freeAOZCoinChange, RewardLogRequestType.PaymentRefund, String.valueOf(user.getFreeAozCoin())));
        RequestContext.addRewardLog(user.getId(), new RewardLog(GlobalType.aozCoin.getId(), aozCoinChange, RewardLogRequestType.PaymentRefund, String.valueOf(user.getAozCoin())));

        PaymentService.instance.addUserFlameRefundLog(user.getId(), record.getGameOrderId(), aozCoinChange, freeAOZCoinChange, gmAOZCoinChange);
        
        try { // 通知支付服记录数据到success_record_flame_refund
            RPCSuccessRecordFlameRefund.Request refundLogReq = new RPCSuccessRecordFlameRefund.Request();
            refundLogReq.refundOrder = record.toViewSuccessRecordFlameRefund(user, refundTime, aozCoinChange + freeAOZCoinChange + gmAOZCoinChange);

            refundLogReq.realOrders.add(record.toViewSuccessRecordFlameRefund(user, refundTime, aozCoinChange + freeAOZCoinChange + gmAOZCoinChange));
            needSubRecords.stream().forEach(l -> refundLogReq.realOrders.add(l.toViewSuccessRecordFlameRefund(user, refundTime, null)));

            RPCSuccessRecordFlameRefund.Response refundLogRsp = PaymentService.instance.callPaymentServer(refundLogReq, RPCSuccessRecordFlameRefund.Response.class);
            LoggerService.debug("PaymentRefund user:{} source_order_id:{} status:{}", user.getId(), record.getSourceOrderId(), refundLogRsp.status);
        } catch (Exception e) {
            LoggerService.debug("PaymentRefund user:{} source_order_id:{} status:{}", user.getId(), record.getSourceOrderId(), 0);
        }
        
        RPCGmPaymentRefund.Response resp = new RPCGmPaymentRefund.Response();
        resp.punishStr = sb.toString();
        return resp;
    }

    private List<Reward> realTake(UserInfo user, List<PaymentRecord> needSubRecords) {
        List<Reward> realTake = Lists.newArrayList();
        boolean hasFadeCard = false;
        boolean hasMonthCard = false;
        boolean hasWeekCard = false;
        boolean hasSeasonCard = false;

        for (PaymentRecord record : needSubRecords) {
            if (PaymentConfManager.instance.isFadeCardGid(record.getGid()) && !hasFadeCard) {
                FadeCardConf conf = PaymentConfManager.instance.getFadeCardConfByGid(record.getGid());
                FadeCardInfo info = FadeCardService.instance.getFadeCardInfo(user.getId(), record.getGid());
                if (info != null && conf != null) {
                    logToDb(user.getId(), info.getGid(), info.getStartTime(), info.getEndTime(), info.getLastRewardTime(), "fade_card");

                    int maxDay = (int) (Math.min(30, (Time.nowLong() - info.getStartTime()) / Time.Day));
                    for (int i = 0; i < maxDay; i++) {
                        realTake.addAll(conf.getRewards());
                    }

                    info.doRefund();
                    FadeCardService.instance.update(info);

                    hasFadeCard = true;
                }
            } else if (PaymentConfManager.instance.isMonthCardGid(record.getGid()) && !hasMonthCard) {
                MonthCardConf conf = PaymentConfManager.instance.getMonthCardConfByGid(record.getGid());
                MonthCardInfo info = PaymentService.instance.getMonthCardInfo(user.getId());
                if (info != null && conf != null) {
                    logToDb(user.getId(), 0, info.getStartTime(), info.getEndTime(), info.getLastRewardTime(), "month_card");

                    int maxDay = (int) (Math.min(30, (Time.nowLong() - info.getStartTime()) / Time.Day));
                    for (int i = 0; i < maxDay; i++) {
                        realTake.addAll(conf.getRewards());
                    }

                    info.doRefund();
                    PaymentService.instance.updateMonthCardInfo(info);

                    hasMonthCard = true;
                }
            } else if (PaymentConfManager.instance.isUraniumCardGid(record.getGid())) {
                UraniumCardConf conf = PaymentConfManager.instance.getUraniumCardConfByGid(record.getGid());
                UraniumCardInfo info = UraniumCardService.instance.getUraniumCardInfo(user.getId());
                if (info != null && conf != null) {
                    logToDb(user.getId(), 0, info.getStartTime(), info.getEndTime(), info.getLastRewardTime(), "uranium_card");
                    int maxDay = (int) (Math.min(30, (Time.nowLong() - info.getStartTime()) / Time.Day));
                    for (int i = 0; i < maxDay; i++) {
                        realTake.addAll(conf.getRewards());
                    }

                    info.doRefund();
                    UraniumCardService.instance.update(info);
                }
            } else if (PaymentConfManager.instance.isWeekCardGid(record.getGid()) && !hasWeekCard) {
                WeekCardConf conf = PaymentConfManager.instance.getWeekCardConfByGid(record.getGid());
                WeekCardInfo info = WeekCardService.instance.getWeekCardInfo(user.getId(), record.getGid());
                if (info != null && conf != null) {
                    logToDb(user.getId(), info.getGid(), info.getStartTime(), info.getEndTime(), info.getLastRewardTime(), "week_card");

                    int maxDay = (int) (Math.min(7, (Time.nowLong() - info.getStartTime()) / Time.Day));
                    for (int i = 0; i < maxDay; i++) {
                        realTake.addAll(conf.getRewards());
                    }

                    info.doRefund();
                    WeekCardService.instance.update(info);

                    hasWeekCard = true;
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
                        // userAct.setTakePaidRewardStaus(GameEnums.BlackFridayTaskStateEnum.UN_FINISH.id());
                        // userAct.setCumuDays(0);

                        CumuLoginActivityService.instance.getStorageManager().update(userAct);
                    }
                }
            } else if (PaymentConfManager.instance.isAcCumuLoginPaymentGid(record.getGid())) {
                AcCumuLoginActivityConf acCumuLoginActivityConf = AcCumuLoginActivityManager.instance.getActivity(record.getPackageActivityId());
                if (acCumuLoginActivityConf == null) {
                    LoggerService.error("CumuLogin activityId=" + record.getPackageActivityId() + ", conf == null");
                } else {
                    UserAcCumuLoginAct userAcAct = AcCumuLoginActivityService.instance.getUserAct(record.getUserId(), acCumuLoginActivityConf);
                    if (userAcAct != null) {
                        for (CumuLoginRuleConf ruleConf : acCumuLoginActivityConf.getRuleConfList()) {
                            //仅处理购买领到的奖励内容
                            if (ruleConf.getDay() > 0 && userAcAct.getCumuDays() >= ruleConf.getDay()) {
                                realTake.addAll(ruleConf.getRewards());
                            }
                        }

                        userAcAct.setBuyStatus(GameEnums.BlackFridayBuyState.notBuy.id());
                        userAcAct.setPaiedLoginTime(0);
                        userAcAct.setTakePaidRewardStaus(GameEnums.BlackFridayTaskStateEnum.UN_FINISH.id());
                        userAcAct.setCumuDays(0);

                        CumuLoginActivityService.instance.getStorageManager().update(userAcAct);
                    }
                }
            } else if (PaymentConfManager.instance.isValleyWarPaymentGid(record.getGid())) {
                ValleyWarPaymentConf conf = PaymentConfManager.instance.getValleyWarPaymentConfByGid(record.getGid());
                if (conf != null) {
                    if (conf.getRewards() != null && conf.getRewards().size() > 0) {
                        realTake.addAll(conf.getRewards());
                    }
                    realTake.add(new Reward(GlobalType.ValleyWarShopCoin.id(), 0, conf.getCoin()));
                }
            } else if (PaymentConfManager.instance.isTkWarPaymentGid(record.getGid())) {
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
                        TkHuntTreasureUser tkHuntTreasureUser = ThreeKingdomService.instance.findHuntTreasureUser(record.getUserId(), activityConf.getBase().getId());
                        if(tkHuntTreasureUser!= null && tkHuntTreasureUser.getBuiedNum()>0){
                            tkHuntTreasureUser.setBuiedNum(tkHuntTreasureUser.getBuiedNum()-1);
                            ThreeKingdomService.instance.updateLocalDBEntry(tkHuntTreasureUser);
                        }
                    }
                }
            } else if (PaymentConfManager.instance.isGroupPurchasingAlliancePaymentGid(record.getGid())) {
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
                        //realTake.add(new Reward(GlobalType.mojo.id(), 0, ???));
                    }
                }
            } else if (PaymentConfManager.instance.isCatchFishFoodPaymentGid(record.getGid())) {
                CatchFishFoodPayConf conf = PaymentConfManager.instance.getCatchFishFoodPayConfByGid(record.getGid());
                if (conf != null) {
                    realTake.add(new Reward(GlobalType.itemCatchFishFood.id(), conf.getFishFoodNum()));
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
            } else if (PaymentConfManager.instance.isRoyalWarPaymentGid(record.getGid())) {
                RoyalWarPayConf conf = PaymentConfManager.instance.getRoyalWarPaymentConfByGid(record.getGid());
                if (conf != null) {
                    if (conf.getRewards() != null && conf.getRewards().size() > 0) {
                        realTake.addAll(conf.getRewards());
                    }
                    realTake.add(new Reward(GlobalType.itemRWCoin.id(), 0, conf.getCoin()));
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
            } else if (PaymentConfManager.instance.isValidFifthAnniversaryGiveFlowerPaymentGid(record.getGid())) {
                FifthAnniversaryGiveFlowerPayConf conf = PaymentConfManager.instance.getFifthAnniversaryGiveFlowerPayConf(record.getGid());
                if (conf != null) {
                    UserFifthAnniversaryGiveFlowerActivity userActivity = FifthAnniversaryGiveFlowerService.getInstance().getUserFifthAnniversaryGiveFlowerActivity(user.getId(), record.getPackageActivityId());
                    userActivity.refundCount(record.getGid());
                    FifthAnniversaryGiveFlowerService.instance.update(userActivity);
                    realTake.addAll(conf.getSpecialRewards());
                    realTake.addAll(conf.getRewards());
                }
            } else if (PaymentConfManager.instance.isValidHeroLotteryPaymentGid(record.getGid())) {
                HeroLotteryPayConf conf = PaymentConfManager.instance.getHeroLotteryPayConf(record.getGid());
                if (conf != null) {
                    realTake.add(new Reward(GlobalType.itemHeroLotteryCoin, conf.getCoin()));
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
        }

        realTake = RewardUtil.combine(realTake);
        return realTake;
    }
    
    private void processUraniumMine(UserInfo user, Reward realTake, PaymentRefundAOZCoin f) {
        int oldItemCnt = user.getMagicCrystal();
        PaymentRefundDetail refund = f.getDetail(realTake.getId(), realTake.getLevel());
        if (refund == null) {
            refund = new PaymentRefundDetail();
            refund.setGid(realTake.getId());
            refund.setLvl(realTake.getLevel());
            refund.setOldCnt(oldItemCnt);
            f.getDetailInfo().add(refund);
        }

        int newRemoveCnt = realTake.getCount();
        if (user.getMagicCrystal() >= newRemoveCnt) {
            user.setMagicCrystal(user.getMagicCrystal() - newRemoveCnt);
            newRemoveCnt = 0;
        } else {
            newRemoveCnt = newRemoveCnt - user.getMagicCrystal();
            user.setMagicCrystal(0);
        }
        
        int newItemCnt = user.getMagicCrystal();

        refund.setNewCnt(newItemCnt);
        refund.setNeedSubCnt(refund.getNeedSubCnt() + realTake.getCount());
        refund.setRealSubCnt(refund.getOldCnt() - refund.getNewCnt());

        RequestContext.addRewardLog(user.getId(), new RewardLog(realTake.getId(), realTake.getLevel(), newItemCnt - oldItemCnt, RewardLogRequestType.PaymentRefund));
    }

    private void processMojo(UserInfo user, Reward realTake, PaymentRefundAOZCoin f) {
        PaymentRefundDetail mojoRefund = f.getDetail(GlobalType.mojo.id(), 0);
        if (mojoRefund == null) {
            mojoRefund = new PaymentRefundDetail();
            mojoRefund.setGid(GlobalType.mojo.id());
            mojoRefund.setLvl(0);
            mojoRefund.setOldCnt(user.getMojo());
            f.getDetailInfo().add(mojoRefund);
        }
        PaymentRefundDetail freeRefund = f.getDetail(GlobalType.freeMojo.id(), 0);
        if (freeRefund == null) {
            freeRefund = new PaymentRefundDetail();
            freeRefund.setGid(GlobalType.freeMojo.id());
            freeRefund.setLvl(0);
            freeRefund.setOldCnt(user.getFreeMojo());
            f.getDetailInfo().add(freeRefund);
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

        if (realTake.getId() == GlobalType.freeMojo.id()) {
            freeRefund.setNeedSubCnt(freeRefund.getNeedSubCnt() + realTake.getCount());
        }
        freeRefund.setNewCnt(user.getFreeMojo());
        freeRefund.setRealSubCnt(freeRefund.getOldCnt() - freeRefund.getNewCnt());
    }
    
    private void processValleyWarItem(UserInfo user, Reward realTake, PaymentRefundAOZCoin f) {
        ValleyWarItem item = ValleyWarService.instance.findValleyWarItem(user.getId(), realTake.getId());
        
        int oldItemCnt = item == null ? 0 : item.getCount();

        PaymentRefundDetail refund = f.getDetail(realTake.getId(), realTake.getLevel());
        if (refund == null) {
            refund = new PaymentRefundDetail();
            refund.setGid(realTake.getId());
            refund.setLvl(realTake.getLevel());
            refund.setOldCnt(oldItemCnt);
            f.getDetailInfo().add(refund);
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

        RequestContext.addRewardLog(user.getId(), new RewardLog(realTake.getId(), realTake.getLevel(), newItemCnt - oldItemCnt, RewardLogRequestType.PaymentRefund));
    }

    private void processTkWarItem(UserInfo user, Reward realTake, PaymentRefundAOZCoin f) {
        TkWarItem item = ThreeKingdomService.instance.findTkWarItem(user.getId(), realTake.getId());

        int oldItemCnt = item == null ? 0 : item.getCount();

        PaymentRefundDetail refund = f.getDetail(realTake.getId(), realTake.getLevel());
        if (refund == null) {
            refund = new PaymentRefundDetail();
            refund.setGid(realTake.getId());
            refund.setLvl(realTake.getLevel());
            refund.setOldCnt(oldItemCnt);
            f.getDetailInfo().add(refund);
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

        RequestContext.addRewardLog(user.getId(), new RewardLog(realTake.getId(), realTake.getLevel(), newItemCnt - oldItemCnt, RewardLogRequestType.PaymentRefund));

    }

    private void processHeroLotteryCoin(UserInfo user, Reward realTake, PaymentRefundAOZCoin refundAOZCoin, PaymentRecord record) {
        UserHeroLotteryActivity userLottery = HeroLotteryActivityService.instance.getUserHeroLotteryActivity(user.getId(), record.getPackageActivityId());
        int oldItemCnt = userLottery == null ? 0 : userLottery.getCoin();
        PaymentRefundDetail refund = refundAOZCoin.getDetail(realTake.getId(), realTake.getLevel());
        if (refund == null) {
            refund = new PaymentRefundDetail();
            refund.setGid(realTake.getId());
            refund.setLvl(realTake.getLevel());
            refund.setOldCnt(oldItemCnt);
            refundAOZCoin.getDetailInfo().add(refund);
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
        RequestContext.addRewardLog(user.getId(), new RewardLog(realTake.getId(), realTake.getLevel(), newItemCnt - oldItemCnt, RewardLogRequestType.PaymentRefund));
    }

    private void processSurvivalItem(UserInfo user, Reward realTake, PaymentRefundAOZCoin f) {
        SurvivalWarItem item = SurvivalWarService.instance.findItem(user.getId(), realTake.getId());
        int oldItemCnt = item == null ? 0 : item.getCount();
        PaymentRefundDetail refund = f.getDetail(realTake.getId(), realTake.getLevel());
        if (refund == null) {
            refund = new PaymentRefundDetail();
            refund.setGid(realTake.getId());
            refund.setLvl(realTake.getLevel());
            refund.setOldCnt(oldItemCnt);
            f.getDetailInfo().add(refund);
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
        RequestContext.addRewardLog(user.getId(), new RewardLog(realTake.getId(), realTake.getLevel(), newItemCnt - oldItemCnt, RewardLogRequestType.PaymentRefund));
    }

    private void processRoyalItem(UserInfo user, Reward realTake, PaymentRefundAOZCoin f) {
        RoyalWarItem item = RoyalService.instance.findItem(user.getId(), realTake.getId());
        int oldItemCnt = item == null ? 0 : item.getCount();

        PaymentRefundDetail refund = f.getDetail(realTake.getId(), realTake.getLevel());
        if (refund == null) {
            refund = new PaymentRefundDetail();
            refund.setGid(realTake.getId());
            refund.setLvl(realTake.getLevel());
            refund.setOldCnt(oldItemCnt);
            f.getDetailInfo().add(refund);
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

        RequestContext.addRewardLog(user.getId(), new RewardLog(realTake.getId(), realTake.getLevel(), newItemCnt - oldItemCnt, RewardLogRequestType.PaymentRefund));
    }

    private void processTrialItem(UserInfo user, Reward realTake, PaymentRefundAOZCoin f) {
        EmergencyTrainingActivityConf conf = EmergencyTrainingActivityManager.instance.getCurrentConf();
        PaymentRefundDetail refund = f.getDetail(realTake.getId(), realTake.getLevel());
        if (refund == null) {
            refund = new PaymentRefundDetail();
            refund.setGid(realTake.getId());
            refund.setLvl(realTake.getLevel());
            f.getDetailInfo().add(refund);
        }

        if (conf == null) {
            refund.setOldCnt(0);
            refund.setNeedSubCnt(0);
            refund.setNeedSubCnt(refund.getNeedSubCnt() + realTake.getCount());
            refund.setRealSubCnt(0);
        } else {
            UserEmergencyTrainingItem item = EmergencyTrainingActivityService.instance.findItem(user.getId(), conf.id(), realTake.getId(), realTake.getLevel());
            int oldItemCnt = item == null ? 0 : item.getCount();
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
            RequestContext.addRewardLog(user.getId(), new RewardLog(realTake.getId(), realTake.getLevel(), newItemCnt - oldItemCnt, RewardLogRequestType.PaymentRefund));
        }
    }


    private void processItem(UserInfo user, Reward realTake, PaymentRefundAOZCoin f) {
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

        PaymentRefundDetail refund = f.getDetail(realTake.getId(), realTake.getLevel());
        if (refund == null) {
            refund = new PaymentRefundDetail();
            refund.setGid(realTake.getId());
            refund.setLvl(realTake.getLevel());
            refund.setOldCnt(oldItemCnt);
            f.getDetailInfo().add(refund);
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

        RequestContext.addRewardLog(user.getId(), new RewardLog(realTake.getId(), realTake.getLevel(), newItemCnt - oldItemCnt, RewardLogRequestType.PaymentRefund));
    }

    private void processOther(UserInfo user, Reward realTake, PaymentRefundAOZCoin f) {
        PaymentRefundDetail refund = f.getDetail(realTake.getId(), realTake.getLevel());
        if (refund == null) {
            refund = new PaymentRefundDetail();
            refund.setGid(realTake.getId());
            refund.setLvl(realTake.getLevel());
            refund.setNeedSubCnt(realTake.getCount());
        } else {
            refund.setNeedSubCnt(refund.getNeedSubCnt() + realTake.getCount());
        }
    }

    private void processGoogle(UserInfo user, PaymentRefundAOZCoin extra) {
        // if (!record.getPaymentChannel().contains("google")) {
        // return;
        // }
        int camelGoogleMojo = 0;
        for (PaymentRefundDetail refund : extra.getDetailInfo()) {
            if (refund.getGid() == GlobalType.mojo.id() || refund.getGid() == GlobalType.freeMojo.id()) {
                camelGoogleMojo += (refund.getNeedSubCnt() - refund.getRealSubCnt());
            } else {
                camelGoogleMojo += (int) Math.ceil(ItemMojoConfManager.instance.getMojo(refund.getGid(), refund.getLvl()) * (refund.getNeedSubCnt() - refund.getRealSubCnt()));
            }
        }

        extra.setExtraGoogle(camelGoogleMojo);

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
    }

    private int getTotalAozCoin(PaymentRecord l) {
        return Math.abs(l.getFreeAOZCoin() + l.getAozCoins() + l.getGmAOZCoin());
    }

    public static void logToDb(long userId, int gid, long startTime, long endTime, long lastRewardTime, String desc) {
        try {
            RewardLog log = new RewardLog(gid, 0, 0, "" + startTime, "" + endTime, "" + lastRewardTime, desc);
            log.setLogName("payment_refund");
            RequestContext.addRewardLog(userId, log);
        } catch (Exception e) {
            LoggerService.error("add building timeleft log error");
        }
    }

}
