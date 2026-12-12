package com.camelgames.doomsdayserver.rpc.impl;


import java.util.List;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.common.InCityWarActivityConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserInCityWarActivityBattleData;
import com.camelgames.doomsdayserver.bean.activity.user.UserIncityWarActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserIncityWarCoreChip;
import com.camelgames.doomsdayserver.bean.activity.user.UserIncityWarEnhanceChip;
import com.camelgames.doomsdayserver.bean.noviceguidance.UserNoviceGuidanceStatusData;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.InCityWarActivityLevelRewardConf;
import com.camelgames.doomsdayserver.configs.InCityWarActivityStageConf;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBuyInCityWarActivityCount;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCCheckInCityWarActivityData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCEnhanceInCityWarEnhanceChip;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCFinishInCityWarActivityBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetInCityWarActivityRank;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetInCityWarLevelReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCQueryInCityWarActivity;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCRefundInCityWarActivity;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCResetnCityWarEnhanceChip;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCStartInCityWarActivityBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUpgradeInCityWarActivityWeapon;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUpgradeInCityWarCoreChip;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewEnhanceChip;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewInCityWarActivityLevelReward;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.ActivityTipService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.InCityWarActivityService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.ValveManager;
import com.camelgames.doomsdayserver.service.activity.common.InCityWarActivityManager;
import com.camelgames.doomsdayserver.service.noviceguidance.NoviceGuidanceStatusService;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

@RPCAnnotation
public class InCityWarActivityHandler {

    @RPCMethodAnnotation
    public RPCQueryInCityWarActivity.Response queryInCityWarActivity(RequestContext context, RPCQueryInCityWarActivity.Request request) {
        InCityWarActivityConf conf = InCityWarActivityManager.instance.getCurrentActivityConf();
        Assertion.isTrue(conf != null, RPCErrorType.ErrorDataError, "can not find InCityWarActivity!");

        UserInfo user = context.getUser();
        RPCQueryInCityWarActivity.Response response = new RPCQueryInCityWarActivity.Response();
        response.leftTime = Math.max(0, conf.getBase().getEndTime() - Time.nowInt());
        response.cityLevel = conf.getUserMinCityLevel();
        int userCityLevel = CityService.instance.getCityLevel(user.getId());
        if (userCityLevel < conf.getUserMinCityLevel()) {
            response.remainFightCount = 0;
            response.weaponLevel = 0;
            response.weaponExp = 0;
            response.bestScore = 0;
            //response.todayBestScore = 0;
            response.selfRank = null;
            response.remainBuyCount = 0;
            response.levelRewardConfList = InCityWarActivityService.instance.levelRewardState(null, conf);
        } else {
            UserIncityWarActivity userActivity = InCityWarActivityService.instance.findOrCreateUserIncityWarActivity(user.getId(), conf.getBase().getId(), true);
            response.remainFightCount = InCityWarActivityService.instance.getRemainFightCount(userActivity);
            response.weaponLevel = userActivity.getWeaponLevel();
            response.weaponExp = userActivity.getWeaponExp();
            response.bestScore = userActivity.getBestScore();
            //response.todayBestScore = userActivity.getTodayBestScore();
            if (userActivity.getBestScore() >= conf.getRankScoreLimit()) {
                response.selfRank = InCityWarActivityService.instance.queryUserRank(userActivity, conf);
            }
            //if (userActivity.getTodayBestScore() > 0) {
            //    response.todayBestScoreRewards = conf.computeScoreReward(userActivity.getTodayBestScore(), userActivity.getEnterCityLevel());
            //} else {
            //    response.todayBestScoreRewards = conf.getDisplayScoreReward(userActivity.getEnterCityLevel());
            //}

            //核心芯片部分
            UserIncityWarCoreChip coreChip = InCityWarActivityService.instance.findOrCreateUserIncityWarCoreChip(user.getId(), true);
            List<UserIncityWarEnhanceChip> enhanceChipList = InCityWarActivityService.instance.findOrInitUserIncityWarEnhanceChipList(user.getId(), true);
            List<ViewEnhanceChip> viewEnhanceChipList = Lists.newArrayList();
            ViewEnhanceChip view = null;
            for (UserIncityWarEnhanceChip chip : enhanceChipList) {
                view = new ViewEnhanceChip();
                view.id = chip.getId();
                view.gid = chip.getGid();
                view.level = chip.getLevel();
                viewEnhanceChipList.add(view);
            }

            response.exp = coreChip.getExp();
            response.level = coreChip.getLevel();
            response.point = coreChip.getPoint();
            response.enhanceChipList = viewEnhanceChipList;

            if (!userActivity.isRefund()) {
                response.refundCount = InCityWarActivityService.instance.getAndRefreshRefundCount(userActivity);
            }
            response.remainBuyCount = Math.max(0, InCityWarActivityManager.USER_BUY_MAX_COUNT - userActivity.getBuyCount());
            response.levelRewardConfList = InCityWarActivityService.instance.levelRewardState(userActivity, conf);
        }
        response.subTasks = conf.getSubTask1(user.getLanguage());
        response.subTasks2 = conf.getSubTask2(user.getLanguage());
        response.subTasks3 = conf.getSubTask3(user.getLanguage());
        response.subTasks4 = conf.getSubTask4(user.getLanguage());
        response.ranks = InCityWarActivityService.instance.queryRankList(conf.getBase().getId(), InCityWarActivityManager.QUERY_PANEL_RANK_COUNT);
        response.rankConfs = conf.getRankConfs();
        response.etRemainSeconds =
                InCityWarActivityService.instance.getActivityFinalCdTime(conf, ConfigManager.getInstance().getInCityWarActivityStageConfMap().get(2));

        //是否完成了新手引导教学
        UserNoviceGuidanceStatusData userData = NoviceGuidanceStatusService.instance.getUserNoviceGuidanceStatusDataByActType(user.getId(), conf.getBase().getType().id());
        response.isFinishNoviceGuidance = userData != null && userData.getStatus() == 1;

        return response;
    }

    @RPCMethodAnnotation
    public RPCRefundInCityWarActivity.Response refundInCityWarActivity(RequestContext context, RPCRefundInCityWarActivity.Request request) {
        InCityWarActivityConf conf = InCityWarActivityManager.instance.getCurrentActivityConf();
        Assertion.isTrue(conf != null, RPCErrorType.ErrorDataError, "can not find InCityWarActivity!");
        UserInfo user = context.getUser();
        UserIncityWarActivity userActivity = InCityWarActivityService.instance.findOrCreateUserIncityWarActivity(user.getId(), conf.getBase().getId(), true);
        RPCRefundInCityWarActivity.Response r = new RPCRefundInCityWarActivity.Response();
        r.refundReward = InCityWarActivityService.instance.refundUserActivity(userActivity);
        return r;
    }

    @RPCMethodAnnotation
    public RPCBuyInCityWarActivityCount.Response buyInCityWarActivityCount(RequestContext context, RPCBuyInCityWarActivityCount.Request request) {
        InCityWarActivityConf conf = InCityWarActivityManager.instance.getCurrentActivityConf();
        Assertion.isTrue(conf != null, RPCErrorType.ErrorDataError, "can not find InCityWarActivity!");
        Assertion.isTrue(conf.getBase().getEndTime() * Time.Second - 10 * Time.Minute > Time.nowLong(), RPCErrorType.ErrorInCityWarActivityOverdue,
                "InCityWarActivityBattle will close soon!activityId=%d", conf.getBase().getId());

        UserInfo user = context.getUser();
        int userCityLevel = CityService.instance.getCityLevel(user.getId());
        Assertion.isTrue(userCityLevel >= conf.getUserMinCityLevel(), RPCErrorType.ErrorDataError,
                "city level too low!activity=%d, usercitylevel=%d, required level=%d", conf.getBase().getId(), userCityLevel, conf.getUserMinCityLevel());

        RPCBuyInCityWarActivityCount.Response response = new RPCBuyInCityWarActivityCount.Response();
        UserIncityWarActivity userActivity = InCityWarActivityService.instance.findOrCreateUserIncityWarActivity(user.getId(), conf.getBase().getId(), true);
        int remainFightCount = InCityWarActivityService.instance.getRemainFightCount(userActivity);
        if (remainFightCount == 0) {
            Assertion.isTrue(userActivity.getBuyCount() < InCityWarActivityManager.USER_BUY_MAX_COUNT, RPCErrorType.ErrorPaidTooMuchMojoPack, "reach max fightCount!user=%d, " +
                            "currentcount=%d",
                    user.getId(), InCityWarActivityManager.USER_BUY_MAX_COUNT); //这个errorcode的文本确认没有问题
            int buyCost = GlobalConf.instance.getInCityWarActivityBuyCost();
            RewardService.getInstance().pay(user, GlobalType.mojo.id(), buyCost);
            userActivity.setBuyCount(userActivity.getBuyCount() + 1);
            InCityWarActivityService.instance.update(userActivity);
        }
        response.remainBuyCount = Math.max(0, InCityWarActivityManager.USER_BUY_MAX_COUNT - userActivity.getBuyCount());
        response.reaminFightCount = InCityWarActivityService.instance.getRemainFightCount(userActivity);
        CommonResponse.getUpdate(user.getId()).inCityWarActivityRemind = response.reaminFightCount > 0;
        return response;
    }

    @RPCMethodAnnotation
    public RPCUpgradeInCityWarActivityWeapon.Response upgradeInCityWarActivityWeapon(RequestContext context,
                                                                                     RPCUpgradeInCityWarActivityWeapon.Request request) {
        InCityWarActivityConf conf = InCityWarActivityManager.instance.getCurrentActivityConf();
        Assertion.isTrue(conf != null, RPCErrorType.ErrorDataError, "can not find InCityWarActivity!");

        UserInfo user = context.getUser();
        int userCityLevel = CityService.instance.getCityLevel(user.getId());
        Assertion.isTrue(userCityLevel >= conf.getUserMinCityLevel(), RPCErrorType.ErrorDataError,
                "city level too low!activity=%d, usercitylevel=%d, required level=%d", conf.getBase().getId(), userCityLevel, conf.getUserMinCityLevel());
        RPCUpgradeInCityWarActivityWeapon.Response response = new RPCUpgradeInCityWarActivityWeapon.Response();
        UserIncityWarActivity userActivity = InCityWarActivityService.instance.findOrCreateUserIncityWarActivity(user.getId(), conf.getBase().getId(), true);
        InCityWarActivityService.instance.upgradeWeapon(userActivity, request.weaponExp);
        CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
        response.weaponExp = userActivity.getWeaponExp();
        response.weaponLevel = userActivity.getWeaponLevel();
        response.levelRewardConfList = InCityWarActivityService.instance.levelRewardState(userActivity, conf);
        return response;
    }

    @RPCMethodAnnotation
    public RPCStartInCityWarActivityBattle.Response startInCityWarActivityBattle(RequestContext context, RPCStartInCityWarActivityBattle.Request request) {
        InCityWarActivityConf conf = InCityWarActivityManager.instance.getCurrentActivityConf();
        Assertion.isTrue(conf != null, RPCErrorType.ErrorDataError, "can not find InCityWarActivity!");
        Assertion.isTrue(conf.getBase().getEndTime() * Time.Second - 10 * Time.Minute > Time.nowLong(), RPCErrorType.ErrorInCityWarActivityOverdue,
                "InCityWarActivityBattle will close soon!activityId=%d", conf.getBase().getId());
        UserInfo user = context.getUser();
        int userCityLevel = CityService.instance.getCityLevel(user.getId());
        Assertion.isTrue(userCityLevel >= conf.getUserMinCityLevel(), RPCErrorType.ErrorDataError,
                "city level too low!activity=%d, usercitylevel=%d, required level=%d", conf.getBase().getId(), userCityLevel, conf.getUserMinCityLevel());

        int stageLevel = request.level;
        InCityWarActivityStageConf stageConf = ConfigManager.getInstance().getInCityWarActivityStageConfMap().get(stageLevel);
        Assertion.isTrue(stageConf != null, RPCErrorType.ErrorDataError, "IncityWar stage conf not exists : %d", stageLevel);

        if (stageConf.getCdTime() > 0) {
            int remainSeconds = InCityWarActivityService.instance.getActivityFinalCdTime(conf, stageConf);
            Assertion.isTrue(remainSeconds <= 0, RPCErrorType.ErrorDataError,
                    "user join the war too early!activity=%d, interval time=%d,need time smaller than zero", conf.getBase().getId(), remainSeconds);
        }

        UserIncityWarActivity userIncityWarActivity = InCityWarActivityService.instance.findOrCreateUserIncityWarActivity(user.getId(),
                conf.getBase().getId(), false);
        if (stageConf.getNeedPoints() > 0) {
            Assertion.isTrue(userIncityWarActivity.getBestScore() >= stageConf.getNeedPoints(), RPCErrorType.ErrorDataError, "user %d join the war needpoint too" +
                    "small, need %d, now is %d", user.getId(), stageConf.getNeedPoints(), userIncityWarActivity.getBestScore());
        }
        
        if (stageConf.getNeedWeaponLv() > 0) {
            Assertion.isTrue(userIncityWarActivity.getWeaponLevel() + 1 >= stageConf.getNeedWeaponLv(), RPCErrorType.ErrorDataError,
                    "user %d weapon level %d, need level %d.", user.getId(), userIncityWarActivity.getWeaponLevel(), stageConf.getNeedWeaponLv());
        }

        userIncityWarActivity.setCurStage(stageLevel);
        InCityWarActivityService.instance.update(userIncityWarActivity);

        RPCStartInCityWarActivityBattle.Response response = new RPCStartInCityWarActivityBattle.Response();
        response.key = InCityWarActivityService.instance.createFightKey(user.getId(), conf.getBase().getId());

        UserInCityWarActivityBattleData battleData = InCityWarActivityService.instance.generateBattleData(user.getId(), stageLevel);
        response.data = battleData.getData();
        return response;
    }

    @RPCMethodAnnotation
    public void checkInCityWarActivityData(RequestContext context, RPCCheckInCityWarActivityData.Request request) {
        InCityWarActivityConf activityConf = InCityWarActivityManager.instance.getCurrentActivityConf();
        UserInfo user = context.getUser();
        Assertion.notNull(activityConf, RPCErrorType.ErrorActivityEnded, "user %d InCityWarActivityConf is null.", user.getId());
        if (ValveManager.instance.checkInCityWarStep()) {
            InCityWarActivityService.instance.checkData(user, activityConf, request.key, request.summary, request.checksum);
        }
    }

    @RPCMethodAnnotation
    public RPCFinishInCityWarActivityBattle.Response finishInCityWarActivityBattle(RequestContext context, RPCFinishInCityWarActivityBattle.Request request) {
        InCityWarActivityConf conf = InCityWarActivityManager.instance.getCurrentActivityConf();
        Assertion.isTrue(conf != null, RPCErrorType.ErrorDataError, "can not find InCityWarActivity!");
        UserInfo user = context.getUser();
        int userCityLevel = CityService.instance.getCityLevel(user.getId());
        Assertion.isTrue(userCityLevel >= conf.getUserMinCityLevel(), RPCErrorType.ErrorDataError,
                "city level too low!activity=%d, usercitylevel=%d, required level=%d", conf.getBase().getId(), userCityLevel, conf.getUserMinCityLevel());
        RPCFinishInCityWarActivityBattle.Response response = InCityWarActivityService.instance.finishBattle(user, conf, request.key, request.summary,
                request.checksum);
        return response;
    }

    @RPCMethodAnnotation
    public RPCGetInCityWarActivityRank.Response getInCityWarActivityRank(RequestContext context, RPCGetInCityWarActivityRank.Request request) {
        InCityWarActivityConf conf = InCityWarActivityManager.instance.getCurrentActivityConf();
        if (conf == null) {
            conf = InCityWarActivityManager.instance.getActivity(request.activityId);
        }
        Assertion.isTrue(conf != null, RPCErrorType.ErrorDataError, "can not find InCityWarActivity!");
        return InCityWarActivityService.instance.getInCitywarActivityRank(context.getUser().getId(), conf);
    }

    @RPCMethodAnnotation
    public RPCUpgradeInCityWarCoreChip.Response upgradeCoreChip(RequestContext context, RPCUpgradeInCityWarCoreChip.Request request) {
        UserInfo user = context.getUser();

        UserIncityWarCoreChip userCoreChip = InCityWarActivityService.instance.findOrCreateUserIncityWarCoreChip(user.getId(), false);
        Assertion.isTrue(userCoreChip != null, RPCErrorType.ErrorDataError, " user %d core chip data is null! ", user.getId());
        Assertion.isTrue(!InCityWarActivityService.instance.isCoreChipLevelFull(userCoreChip),
                RPCErrorType.ErrorInCityWarActivityCoreChipLevelFull, "user %d core chip level full,level %d", user.getId(), userCoreChip.getLevel());

        RewardService.getInstance().pay(user, GlobalType.itemInCityWarActivityItem2.id(), request.num);
        UserIncityWarCoreChip coreChip = InCityWarActivityService.instance.upgradeCoreChip(userCoreChip, request.num);

        RPCUpgradeInCityWarCoreChip.Response response = new RPCUpgradeInCityWarCoreChip.Response();
        response.exp = coreChip.getExp();
        response.level = coreChip.getLevel();
        response.point = coreChip.getPoint();
        return response;
    }

    @RPCMethodAnnotation
    public RPCResetnCityWarEnhanceChip.Response resetCoreChipPoint(RequestContext context, RPCResetnCityWarEnhanceChip.Request request) {
        UserInfo user = context.getUser();

        RewardService.getInstance().pay(user, GlobalType.mojo.id(), GlobalConf.instance.getIncityWarResetEnhanceLevelCostMojo());
        InCityWarActivityService.instance.resetCoreChipPoint(user.getId());

        RPCResetnCityWarEnhanceChip.Response response = new RPCResetnCityWarEnhanceChip.Response();
        return response;
    }

    @RPCMethodAnnotation
    public RPCEnhanceInCityWarEnhanceChip.Response enhanceChip(RequestContext context, RPCEnhanceInCityWarEnhanceChip.Request request) {
        UserInfo user = context.getUser();
        UserIncityWarCoreChip userCoreChip = InCityWarActivityService.instance.findOrCreateUserIncityWarCoreChip(user.getId(), false);
        Assertion.isTrue(userCoreChip != null, RPCErrorType.ErrorDataError, " user %d core chip data is null! ", user.getId());
        List<ViewEnhanceChip> enhanceChipViews = InCityWarActivityService.instance.enhanceChip(userCoreChip, request.gid);
        RPCEnhanceInCityWarEnhanceChip.Response response = new RPCEnhanceInCityWarEnhanceChip.Response();
        response.enhanceChipList = enhanceChipViews;
        response.leftPoint = userCoreChip.getPoint();

        return response;
    }

    @RPCMethodAnnotation
    public RPCGetInCityWarLevelReward.Response levelReward(RequestContext context, RPCGetInCityWarLevelReward.Request request) {
        UserInfo user = context.getUser();
        int index = request.level;
        InCityWarActivityConf conf = InCityWarActivityManager.instance.getCurrentActivityConf();
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "user %d can not find InCityWarActivity!", user.getId());
        InCityWarActivityLevelRewardConf levelRewardConf = conf.getLevelRewardConf(index);
        Assertion.notNull(levelRewardConf, RPCErrorType.ErrorDataError, "user %d can not find conf-index %d InCityWarActivityLevelRewardConf.", user.getId(), index);
        List<Reward> rewards = levelRewardConf.getRewards();
        Assertion.isTrue(rewards != null && !rewards.isEmpty(), RPCErrorType.ErrorDataError, "user %d level %d reward is null.", user.getId(), index);
        UserIncityWarActivity userActivity = InCityWarActivityService.instance.findOrCreateUserIncityWarActivity(user.getId(), conf.id(), true);
        Assertion.isTrue(userActivity.getWeaponLevel() + 1 >= levelRewardConf.getLevel(), RPCErrorType.ErrorDataError, "user %d weapon level %d lower than request index %d.", user.getId(), userActivity.getWeaponLevel(), index);
        Assertion.isFalse(userActivity.hasLevelReward(levelRewardConf.getLevel()), RPCErrorType.ErrorDataError, "user %d already have level %d reward. index %d.", user.getId(), levelRewardConf.getLevel(), index);
        userActivity.addLevelReward(levelRewardConf.getLevel());
        InCityWarActivityService.instance.update(userActivity);
        RewardService.getInstance().giveRewards(user, rewards);
        CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
        RPCGetInCityWarLevelReward.Response response = new RPCGetInCityWarLevelReward.Response();
        response.rewards = rewards;
        return response;
    }
}
