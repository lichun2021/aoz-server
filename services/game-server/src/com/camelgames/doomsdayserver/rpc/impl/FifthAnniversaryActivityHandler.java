package com.camelgames.doomsdayserver.rpc.impl;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.user.UserFifthAnniversaryBpAct;
import com.camelgames.doomsdayserver.bean.activity.user.UserFifthAnniversaryGiveFlowerActivity;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.fifthanniversary.FifthAnniversaryBpConf;
import com.camelgames.doomsdayserver.configs.fifthanniversary.FifthAnniversaryGiveFlowerConf;
import com.camelgames.doomsdayserver.gameplay13885.Stage1GameplayService;
import com.camelgames.doomsdayserver.gameplay13885.Stage1GameplayService.GiveFlowerMilestoneView;
import com.camelgames.doomsdayserver.gameplay13885.Stage1GameplayService.GiveFlowerRankRow;
import com.camelgames.doomsdayserver.gameplay13885.Stage1GameplayService.GiveFlowerRecordRow;
import com.camelgames.doomsdayserver.gameplay13885.Stage1GameplayService.GiveFlowerResult;
import com.camelgames.doomsdayserver.gameplay13885.Stage1GameplayService.GiveFlowerSearchRow;
import com.camelgames.doomsdayserver.gameplay13885.Stage1GameplayService.SignInBpDayView;
import com.camelgames.doomsdayserver.gameplay13885.Stage1GameplayService.SignInBpResult;
import com.camelgames.doomsdayserver.messagepack.messages.view.fifthAnniversary.ViewFifthAnniversaryMileStone;
import com.camelgames.doomsdayserver.messagepack.messages.view.fifthAnniversary.ViewFifthAnniversaryMileStoneTask;
import com.camelgames.doomsdayserver.messagepack.messages.view.fifthAnniversary.ViewGiveFlowerItem;
import com.camelgames.doomsdayserver.messagepack.messages.view.fifthAnniversary.ViewGiveFlowerRankReward;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.giveflower.GiveFlowerDBToolManager;
import com.camelgames.doomsdayserver.giveflower.GiveFlowerService;
import com.camelgames.doomsdayserver.giveflower.GiveFlowerTickerService;
import com.camelgames.doomsdayserver.giveflower.centerdb.GiveFlowerRecord;
import com.camelgames.doomsdayserver.giveflower.centerdb.GiveFlowerUserScore;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.fifthAnniversary.RPCFifthAnniversaryBp;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.fifthAnniversary.RPCFifthAnniversaryBpTakeReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.fifthAnniversary.RPCFifthAnniversaryGiveFlowerCharmReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.fifthAnniversary.RPCFifthAnniversaryGiveFlowerCheerRank;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.fifthAnniversary.RPCFifthAnniversaryGiveFlowerClearRecord;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.fifthAnniversary.RPCFifthAnniversaryGiveFlowerGive;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.fifthAnniversary.RPCFifthAnniversaryGiveFlowerGuide;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.fifthAnniversary.RPCFifthAnniversaryGiveFlowerItemInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.fifthAnniversary.RPCFifthAnniversaryGiveFlowerMilestoneReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.fifthAnniversary.RPCFifthAnniversaryGiveFlowerMyRecord;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.fifthAnniversary.RPCFifthAnniversaryGiveFlowerPreSearch;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.fifthAnniversary.RPCFifthAnniversaryGiveFlowerQuery;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.fifthAnniversary.RPCFifthAnniversaryGiveFlowerSearch;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.fifthAnniversary.RPCGsGiveFlowerMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTicker;
import com.camelgames.doomsdayserver.messagepack.messages.view.fifthAnniversary.ViewFifthAnniversaryBpReward;
import com.camelgames.doomsdayserver.messagepack.messages.view.fifthAnniversary.ViewGiveFlowerCharmReward;
import com.camelgames.doomsdayserver.messagepack.messages.view.fifthAnniversary.ViewGiveFlowerCharmRewardTask;
import com.camelgames.doomsdayserver.messagepack.messages.view.fifthAnniversary.ViewGiveFlowerRecord;
import com.camelgames.doomsdayserver.messagepack.messages.view.fifthAnniversary.ViewGiveFlowerTicker;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.ActivityTipService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.FifthAnniversaryBpActivityService;
import com.camelgames.doomsdayserver.service.FifthAnniversaryGiveFlowerService;
import com.camelgames.doomsdayserver.service.GSService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.TickerNoticeService;
import com.camelgames.doomsdayserver.service.activity.common.FifthAnniversaryBpActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.FifthAnniversaryGiveFlowerActivityManager;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

import java.util.List;
import java.util.Map;

@RPCAnnotation
public class FifthAnniversaryActivityHandler {

    private List<ViewFifthAnniversaryBpReward> toFallbackBpViews(SignInBpResult res) {
        List<ViewFifthAnniversaryBpReward> views = Lists.newArrayList();
        for (SignInBpDayView dv : res.days) {
            ViewFifthAnniversaryBpReward view = new ViewFifthAnniversaryBpReward();
            view.day = dv.day;
            view.rewards = dv.freeRewards;
            view.rewardState = dv.freeClaimed
                    ? GameEnums.ActivityTaskStatus.rewarded.id()
                    : (dv.canClaimFree ? GameEnums.ActivityTaskStatus.finished.id() : GameEnums.ActivityTaskStatus.unfinished.id());
            view.paymentRewards = dv.paidRewards;
            view.paymentRewardState = dv.paidClaimed
                    ? GameEnums.ActivityTaskStatus.rewarded.id()
                    : (dv.canClaimPaid ? GameEnums.ActivityTaskStatus.finished.id() : GameEnums.ActivityTaskStatus.unfinished.id());
            views.add(view);
        }
        return views;
    }

    @RPCMethodAnnotation
    public RPCFifthAnniversaryBp.Response fifthAnniversaryBp(RequestContext context, RPCFifthAnniversaryBp.Request request) {
        UserInfo user = context.getUser();
        int cityLevel = CityService.instance.getCityLevel(user.getId());
        FifthAnniversaryBpConf conf = FifthAnniversaryBpActivityManager.instance.getCurrentActConf();
        if (conf == null) {
            SignInBpResult res = Stage1GameplayService.instance.querySignInBp(user, 0L);
            RPCFifthAnniversaryBp.Response fallback = new RPCFifthAnniversaryBp.Response();
            fallback.viewBpLists = toFallbackBpViews(res);
            fallback.currentDay = res.currentDay;
            fallback.signCurrentDay = res.signDay;
            fallback.signCost = Stage1GameplayService.SIGNIN_RESIGN_COST_MOJO;
            fallback.unlockPayment = res.bpUnlocked;
            fallback.refund = Boolean.FALSE;
            fallback.showRewards = res.days.isEmpty() ? Lists.newArrayList() : res.days.get(res.days.size() - 1).paidRewards;
            return fallback;
        }
        Assertion.isTrue(conf.getUnlockLevel() <= cityLevel, RPCErrorType.ErrorDataError,
                "user not reach fifthAnniversary unlock level. unlockLevel: %d, user: %d, user city level:%d", conf.getUnlockLevel(), user.getId(), cityLevel);
        UserFifthAnniversaryBpAct userAct = FifthAnniversaryBpActivityService.getInstance().getUserFifthAnniversaryBpAct(user.getId(), conf);
        List<ViewFifthAnniversaryBpReward> views = Lists.newArrayList();
        Map<Integer, FifthAnniversaryBpConf.SubRewardConf> rewardConfMap = conf.getRewardConfMap();
        rewardConfMap.entrySet().stream().forEach((entry) -> {
            FifthAnniversaryBpConf.SubRewardConf subRewardConf = entry.getValue();
            ViewFifthAnniversaryBpReward view = new ViewFifthAnniversaryBpReward();
            view.day = subRewardConf.getDay();
            view.rewards = subRewardConf.getFreeReward();
            view.rewardState = userAct.getRewardState(subRewardConf.getDay());
            view.paymentRewards = subRewardConf.getCostReward();
            view.paymentRewardState = userAct.getPaymentRewardState(subRewardConf.getDay());
            views.add(view);
        });
        RPCFifthAnniversaryBp.Response response = new RPCFifthAnniversaryBp.Response();
        response.viewBpLists = views;
        response.currentDay = ((Time.nowInt() - conf.getBase().getBeginTime()) / Time.DailyTime) + 1;
        response.signCurrentDay = userAct.getCurrentDay();
        response.signCost = conf.getSignCost();
        response.unlockPayment = userAct.isUnlockPayment();
        response.refund = userAct.isRefund();
        response.showRewards = conf.getShowRewards();
        return response;
    }

    @RPCMethodAnnotation
    public RPCFifthAnniversaryBpTakeReward.Response fifthAnniversaryBpTakeReward(RequestContext context, RPCFifthAnniversaryBpTakeReward.Request request) {
        UserInfo user = context.getUser();
        int cityLevel = CityService.instance.getCityLevel(user.getId());
        FifthAnniversaryBpConf conf = FifthAnniversaryBpActivityManager.instance.getCurrentActConf();
        if (conf == null) {
            int reqDay = (request != null) ? request.day : 0;
            SignInBpResult res = Stage1GameplayService.instance.claimNewServerSignRpc(user, reqDay);
            Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);
            RPCFifthAnniversaryBpTakeReward.Response fallback = new RPCFifthAnniversaryBpTakeReward.Response();
            fallback.viewBpLists = toFallbackBpViews(res);
            fallback.showReceiveRewards = res.grantedRewards;
            fallback.signCurrentDay = res.signDay;
            return fallback;
        }
        Assertion.isTrue(conf.getUnlockLevel() <= cityLevel, RPCErrorType.ErrorDataError,
                "fifthAnniversary user not reach unlock level. unlockLevel: %d, user: %d, user city level: %d", conf.getUnlockLevel(), user.getId(), cityLevel);
        FifthAnniversaryBpConf.SubRewardConf rewardConf = conf.getRewardConfMap().get(request.day);
        Assertion.notNull(rewardConf, RPCErrorType.ErrorDataError, "fifthAnniversary no this day reward. activityId: %d, day: %d", conf.id(), request.day);
        int currentDay = (Time.nowInt() - conf.getBase().getBeginTime()) / Time.DailyTime + 1;
        UserFifthAnniversaryBpAct userAct = FifthAnniversaryBpActivityService.getInstance().getUserFifthAnniversaryBpAct(user.getId(), conf);
        Assertion.isTrue(request.day <= currentDay && request.day <= (userAct.getCurrentDay() + 1), RPCErrorType.ErrorDataError
                , "fifthAnniversary can not reward, overflow day. currentday: %d, requestday: %d", currentDay, request.day);
        boolean costSign = request.day == userAct.getCurrentDay() + 1;
        List<Reward> giveRewards = Lists.newArrayList();
        List<Reward> costRewards = Lists.newArrayList();
        if (costSign) {
            userAct.rewardDay(request.day);
            giveRewards.addAll(rewardConf.getFreeReward());
            costRewards.add(new Reward(GlobalType.freeMojo.id(),0, conf.getSignCost()));
            if (userAct.isUnlockPayment()) {
                userAct.rewardPaymentDay(request.day);
                giveRewards.addAll(rewardConf.getCostReward());
            }
            userAct.setCurrentDay(request.day);
            userAct.addCostSignDay();
        } else {
            int iteratorDay = userAct.getCurrentDay();
            while (iteratorDay > 0) {
                FifthAnniversaryBpConf.SubRewardConf subRewardConf = conf.getRewardConfMap().get(iteratorDay);
                if (userAct.getRewardState(iteratorDay) == GameEnums.ActivityTaskStatus.finished.id()) {
                    userAct.rewardDay(iteratorDay);
                    giveRewards.addAll(subRewardConf.getFreeReward());
                }
                if (userAct.isUnlockPayment() && userAct.getPaymentRewardState(iteratorDay) == GameEnums.ActivityTaskStatus.finished.id()) {
                    userAct.rewardPaymentDay(iteratorDay);
                    giveRewards.addAll(subRewardConf.getCostReward());
                }
                iteratorDay--;
            }
        }
        FifthAnniversaryBpActivityService.instance.updateUserFifthAnniversaryBpAct(userAct);
        RewardService.getInstance().pay(user, costRewards);
        RewardService.getInstance().giveRewards(user, giveRewards);
        List<ViewFifthAnniversaryBpReward> views = Lists.newArrayList();
        Map<Integer, FifthAnniversaryBpConf.SubRewardConf> rewardConfMap = conf.getRewardConfMap();
        rewardConfMap.entrySet().stream().forEach((entry) -> {
            FifthAnniversaryBpConf.SubRewardConf subRewardConf = entry.getValue();
            ViewFifthAnniversaryBpReward view = new ViewFifthAnniversaryBpReward();
            view.day = subRewardConf.getDay();
            view.rewards = subRewardConf.getFreeReward();
            view.rewardState = userAct.getRewardState(subRewardConf.getDay());
            view.paymentRewards = subRewardConf.getCostReward();
            view.paymentRewardState = userAct.getPaymentRewardState(subRewardConf.getDay());
            views.add(view);
        });
        CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
        RPCFifthAnniversaryBpTakeReward.Response response = new RPCFifthAnniversaryBpTakeReward.Response();
        response.viewBpLists = views;
        response.showReceiveRewards = giveRewards;
        response.signCurrentDay = userAct.getCurrentDay();
        return response;
    }

    private List<ViewGiveFlowerItem> buildFallbackGiveFlowerItems() {
        List<ViewGiveFlowerItem> items = Lists.newArrayList();
        int[][] defs = new int[][] {
            { 486539266, 1, 67502354, 10, 0 },   // 跃动爱心 (爱心礼物)
            { 486539267, 10, 67502349, 10, 0 },  // 魔力棒棒糖 (鲜花币)
            { 486539268, 50, 67502349, 50, 0 },  // 甜心巧克力 (鲜花币)
            { 486539269, 200, 67502349, 200, 0 },// 紫罗兰小熊 (鲜花币)
            { 486539270, 500, 67502349, 500, 1 },// 华贵皇冠 (鲜花币)
            { 67502352, 1, 67502352, 1000, 2 }   // 超级火箭 (超级火箭礼物)
        };
        for (int[] d : defs) {
            ViewGiveFlowerItem it = new ViewGiveFlowerItem();
            it.gid = Integer.valueOf(d[0]);
            it.iconName = "icon_" + d[0];
            it.cost = Integer.valueOf(d[1]);
            it.costItemGid = Integer.valueOf(d[2]);
            it.charm = Integer.valueOf(d[3]);
            it.notice = Integer.valueOf(d[4]);
            items.add(it);
        }
        return items;
    }

    private List<ViewGiveFlowerRankReward> buildFallbackGiveFlowerRankRewards() {
        List<ViewGiveFlowerRankReward> list = Lists.newArrayList();
        int[][] tiers = new int[][] {
            { 1, 1, 5000, 20 },
            { 2, 2, 3000, 12 },
            { 3, 3, 2000, 8 },
            { 4, 10, 1000, 5 },
            { 11, 50, 500, 2 }
        };
        for (int[] t : tiers) {
            ViewGiveFlowerRankReward rr = new ViewGiveFlowerRankReward();
            rr.startIndex = t[0];
            rr.endIndex = t[1];
            List<Reward> rwds = Lists.newArrayList();
            if (t[0] == 1) {
                rwds.add(new Reward(68485123, 1, 1)); // 超级火箭挂饰
            }
            rwds.add(new Reward(GlobalType.freeMojo, t[2]));
            rwds.add(new Reward(67240179, 0, t[3])); // 高级招募令
            rr.rewardList = rwds;
            list.add(rr);
        }
        return list;
    }

    private ViewUserSimple buildFallbackViewUser(long uid, String fallbackName, int rankIndex, long score) {
        ViewUserSimple v = new ViewUserSimple();
        v.id = uid;
        WorldUser wu = WorldUserManager.getInstance().getUserRead(uid);
        if (wu != null) {
            v.name = wu.getName();
            v.icon = wu.getSystemIcon();
            v.customIcon = wu.getCustomIcon();
            v.iconBox = wu.getIconBox();
            v.serverId = wu.getFromServerId() > 0 ? wu.getFromServerId() : ConstantConfig.server_id;
            if (wu.hasAlliance()) {
                WorldAlliance wa = WorldAllianceManager.getInstance().getAllianceRead(wu.getAllianceId());
                if (wa != null) {
                    v.allianceFullName = wa.getName();
                    v.allianceShortName = wa.getShortName();
                }
            }
        } else {
            v.name = (fallbackName != null && !fallbackName.isEmpty()) ? fallbackName : ("Commander" + uid);
            v.icon = Long.valueOf(1L);
            v.serverId = ConstantConfig.server_id;
        }
        v.commonRankIndex = Integer.valueOf(rankIndex);
        v.commnRankScore = Long.valueOf(score);
        return v;
    }

    private List<ViewUserSimple> toFallbackRankViews(List<GiveFlowerRankRow> rows) {
        List<ViewUserSimple> out = Lists.newArrayList();
        if (rows != null) {
            for (GiveFlowerRankRow r : rows) {
                out.add(buildFallbackViewUser(r.uid, r.name, r.rank, r.score));
            }
        }
        return out;
    }

    private ViewUserSimple toFallbackSelfRankView(UserInfo user, List<GiveFlowerRankRow> rows, int selfScore) {
        int rank = 0;
        if (rows != null) {
            for (GiveFlowerRankRow r : rows) {
                if (r.uid == user.getId()) {
                    rank = r.rank;
                    break;
                }
            }
        }
        return buildFallbackViewUser(user.getId(), user.getName(), rank, selfScore);
    }

    private int calcNextMilestoneTarget(GiveFlowerResult res) {
        if (res != null && res.milestones != null) {
            for (GiveFlowerMilestoneView mv : res.milestones) {
                if (res.sendScore < mv.threshold) {
                    return mv.threshold;
                }
            }
            if (!res.milestones.isEmpty()) {
                return res.milestones.get(res.milestones.size() - 1).threshold;
            }
        }
        return 100;
    }

    private ViewFifthAnniversaryMileStone buildFallbackMileStone(GiveFlowerResult res) {
        ViewFifthAnniversaryMileStone ms = new ViewFifthAnniversaryMileStone();
        int unlockedLv = 0;
        List<ViewFifthAnniversaryMileStoneTask> tasks = Lists.newArrayList();
        if (res != null && res.milestones != null) {
            for (GiveFlowerMilestoneView mv : res.milestones) {
                if (res.sendScore >= mv.threshold) {
                    unlockedLv = mv.level;
                }
                ViewFifthAnniversaryMileStoneTask t = new ViewFifthAnniversaryMileStoneTask();
                t.level = mv.level;
                t.levelRewards = mv.rewards != null ? mv.rewards : Lists.<Reward>newArrayList();
                t.status = mv.claimed ? 3 : (mv.canClaim ? 2 : 1);
                t.isNew = mv.canClaim;
                t.shineRewards = Lists.newArrayList();
                tasks.add(t);
            }
        }
        ms.currentLevel = Integer.valueOf(unlockedLv);
        ms.currentNum = Integer.valueOf(res != null ? res.sendScore : 0);
        ms.buyNum = calcNextMilestoneTarget(res);
        ms.viewTasks = tasks;
        return ms;
    }

    private List<Integer> buildFallbackGiveFlowerTips(GiveFlowerResult res) {
        List<Integer> tips = Lists.newArrayList();
        if (res != null) {
            if (res.milestones != null) {
                for (GiveFlowerMilestoneView mv : res.milestones) {
                    if (mv.canClaim) { tips.add(1); break; }
                }
            }
            if (res.charmRewards != null) {
                for (GiveFlowerMilestoneView mv : res.charmRewards) {
                    if (mv.canClaim) { tips.add(3); break; }
                }
            }
        }
        return tips;
    }

    @RPCMethodAnnotation
    public RPCFifthAnniversaryGiveFlowerQuery.Response fifthAnniversaryGiveFlowerQuery(RequestContext context, RPCFifthAnniversaryGiveFlowerQuery.Request request) {
        UserInfo user = context.getUser();
        FifthAnniversaryGiveFlowerConf conf = FifthAnniversaryGiveFlowerActivityManager.instance.getCurrentViewActConf();
        if (conf == null) {
            GiveFlowerResult res = Stage1GameplayService.instance.queryGiveFlower(user, 0L);
            RPCFifthAnniversaryGiveFlowerQuery.Response fallback = new RPCFifthAnniversaryGiveFlowerQuery.Response();
            fallback.flowerRank = toFallbackRankViews(res.charmRank);
            fallback.giveFlowerRank = toFallbackRankViews(res.sendRank);
            fallback.flowerUserRank = toFallbackSelfRankView(user, res.charmRank, res.charmScore);
            fallback.giveFlowerUserRank = toFallbackSelfRankView(user, res.sendRank, res.sendScore);
            fallback.giveFlowerItems = buildFallbackGiveFlowerItems();
            fallback.showRankRewards = buildFallbackGiveFlowerRankRewards();
            fallback.showGiveRankRewards = buildFallbackGiveFlowerRankRewards();
            fallback.tips = buildFallbackGiveFlowerTips(res);
            fallback.sendPoint = 10;
            fallback.receivePoint = 10;
            fallback.currentMileStoneLevel = res.sendScore;
            fallback.totalMileStoneLevel = calcNextMilestoneTarget(res);
            fallback.needGuide = false;
            return fallback;
        }
        UserFifthAnniversaryGiveFlowerActivity activity = FifthAnniversaryGiveFlowerService.getInstance().getUserFifthAnniversaryGiveFlowerActivity(user.getId(), conf.id());
        RPCFifthAnniversaryGiveFlowerQuery.Response response = new RPCFifthAnniversaryGiveFlowerQuery.Response();
        List<ViewUserSimple> flowerRank = GiveFlowerDBToolManager.instance.queryFlowerRank(conf.getSendPoint(), conf.getPersonalRankMax());
        List<ViewUserSimple> giveFlowerRank = GiveFlowerDBToolManager.instance.queryGiveFlowerRank(conf.getSendPoint(), conf.getPersonalRankMax());
        response.flowerRank = flowerRank;
        response.giveFlowerRank = giveFlowerRank;
        response.flowerUserRank = GiveFlowerDBToolManager.instance.createUserRank(flowerRank, user.getId(), true);
        response.giveFlowerUserRank = GiveFlowerDBToolManager.instance.createUserRank(giveFlowerRank, user.getId(), false);
        response.giveFlowerItems = FifthAnniversaryGiveFlowerService.getInstance().getViewGiveFlowerItem(conf);
        response.showRankRewards = conf.toShowReward();
        response.showGiveRankRewards = conf.toGiveShowReward();
        response.tips = FifthAnniversaryGiveFlowerService.getInstance().getTips(user.getId(), conf);
        response.sendPoint = conf.getSendPoint();
        response.receivePoint = conf.getReceivePoint();
        response.currentMileStoneLevel = activity.getTaskLevel();
        response.totalMileStoneLevel = conf.getNextRewardLevel(activity.getTaskLevel());
        response.needGuide = !activity.isGuide();
        ViewUserSimple viewUser = GiveFlowerService.instance.getUserView(user.getId(), conf.id());
        activity.setEnter(true);
        FifthAnniversaryGiveFlowerService.getInstance().update(activity);
        GiveFlowerService.instance.updateCrossUserInfo(conf, viewUser);
        return response;
    }

    @RPCMethodAnnotation
    public RPCFifthAnniversaryGiveFlowerSearch.Response fifthAnniversaryGiveFlowerSearch(RequestContext context, RPCFifthAnniversaryGiveFlowerSearch.Request request) {
        UserInfo user = context.getUser();
        FifthAnniversaryGiveFlowerConf conf = FifthAnniversaryGiveFlowerActivityManager.instance.getCurrentActConf();
        if (conf == null) {
            String q = (request != null && request.queryNickName != null) ? request.queryNickName : "";
            GiveFlowerResult res = Stage1GameplayService.instance.searchGiveFlowerUsers(user, 0L, q);
            RPCFifthAnniversaryGiveFlowerSearch.Response fallback = new RPCFifthAnniversaryGiveFlowerSearch.Response();
            if (res.searchResults != null) {
                for (GiveFlowerSearchRow sr : res.searchResults) {
                    fallback.result.add(buildFallbackViewUser(sr.uid, sr.name, 0, 0L));
                }
            }
            return fallback;
        }
        Assertion.isTrue(conf.isSameGroup(ConstantConfig.server_id, request.queryServerId), RPCErrorType.ErrorActivityGiveFlowerSearch, "query user server Id is not in same group.");
        Assertion.isTrue(request.queryNickName != null && !request.queryNickName.isEmpty(), RPCErrorType.ErrorDataError, "invalid give flower query nickname");
        List<ViewUserSimple> viewUserSimples = GiveFlowerService.instance.searchUser(user.getId(), request.queryNickName, request.queryServerId, conf.id());
        Assertion.isTrue(!viewUserSimples.isEmpty(), RPCErrorType.ErrorActivityGiveFlowerSearch, "give flower query user no result.");
        RPCFifthAnniversaryGiveFlowerSearch.Response response = new RPCFifthAnniversaryGiveFlowerSearch.Response();
        response.result.addAll(viewUserSimples);
        return response;
    }

    @RPCMethodAnnotation
    public RPCFifthAnniversaryGiveFlowerGive.Response fifthAnniversaryGiveFlowerGive(RequestContext context, RPCFifthAnniversaryGiveFlowerGive.Request request) {
        int effectId = request.effectId;
        int count = request.count;
        UserInfo user = context.getUser();
        FifthAnniversaryGiveFlowerConf conf = FifthAnniversaryGiveFlowerActivityManager.instance.getCurrentActConf();
        if (conf == null) {
            ViewGiveFlowerItem matched = null;
            for (ViewGiveFlowerItem it : buildFallbackGiveFlowerItems()) {
                if (it.gid != null && it.gid.intValue() == effectId) {
                    matched = it;
                    break;
                }
            }
            Assertion.isTrue(matched != null && count > 0, RPCErrorType.ErrorDataError, "invalid give flower gift.");
            GiveFlowerResult res = Stage1GameplayService.instance.sendGiveFlowerWithBagItem(
                    user, 0L, request.giveUserId, effectId,
                    matched.costItemGid.intValue(), 1, matched.cost.intValue(), matched.charm.intValue(), count);
            Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);
            RPCFifthAnniversaryGiveFlowerGive.Response fallback = new RPCFifthAnniversaryGiveFlowerGive.Response();
            fallback.giveFlowerItems = buildFallbackGiveFlowerItems();
            fallback.giveFlowerUserRank = toFallbackSelfRankView(user, res.sendRank, res.sendScore);
            return fallback;
        }
        FifthAnniversaryGiveFlowerConf.GiftConf giftConf = conf.getGiftConf(effectId);
        Assertion.isTrue(giftConf != null && count > 0, RPCErrorType.ErrorDataError, "give flower illegal error.");
        Assertion.isTrue(request.giveUserId != user.getId(), RPCErrorType.ErrorDataError, "can not give flower to self");
        UserInfo giveUser = AccountService.instance.getUserInfo(request.giveUserId);
        Assertion.isTrue(conf.isSameGroup(ConstantConfig.server_id, giveUser.getFromServerId()), RPCErrorType.ErrorActivityGiveFlowerSearch, "give user server Id is not in same group.");
        if (conf.isLoveEffectId(effectId)) {
            int totalCount = GiveFlowerDBToolManager.instance.getUserLoveTotalCount(conf, giveUser.getId());
            Assertion.isTrue(totalCount < conf.getLoveLimit(), RPCErrorType.ErrorActivityGiveFlowerSendFlower, "user %d reach love limit.", giveUser.getId());
            Assertion.isTrue(totalCount + count <= conf.getLoveLimit(), RPCErrorType.ErrorActivityGiveFlowerSendFlowerShowLeftCount, "%d", conf.getLoveLimit() - totalCount);
        }
        ViewUserSimple viewGiveUser = GiveFlowerService.instance.getUserView(request.giveUserId, conf.id());
        ViewUserSimple viewUser = GiveFlowerService.instance.getUserView(user.getId(), conf.id());
        GiveFlowerService.instance.updateCrossUserInfo(conf, viewGiveUser);
        GiveFlowerService.instance.updateCrossUserInfo(conf, viewUser);
        Reward reward = new Reward(giftConf.getCostItemGid(), count * giftConf.getCost());
        RewardService.getInstance().pay(user, reward);

        GiveFlowerRecord record = new GiveFlowerRecord();
        record.setSender(user.getId());
        record.setGroupId(conf.getGroupId());
        record.setReceiver(request.giveUserId);
        record.setActivityId(conf.id());
        record.setEffectId(effectId);
        record.setCount(count);
        record.setGiveScore(conf.toScore(effectId, count));
        record.setNoticeType(giftConf.getNotice());
        record.setSendTime(Time.nowLong());
        record.setProcessed(false);
        record.setNew(true);
        GiveFlowerDBToolManager.instance.createGiveFlowerRecord(record);
        if (giftConf.getNotice() == GameEnums.GiveFlowerNoticeType.Special.id()) {
            String sender = createTickerString(viewUser);
            String receiver = createTickerString(viewGiveUser);
            RPCGsGiveFlowerMessage.Request gsRequest = new RPCGsGiveFlowerMessage.Request();
            gsRequest.showTicker = createViewTicker(sender, receiver, request.effectId, count);
            gsRequest.fromServerId = ConstantConfig.server_id;
            gsRequest.giveUserId = giveUser.getId();
            gsRequest.giveServerId = giveUser.getFromServerId();
            TickerNoticeService.instance.addGiveFlowerNotice(gsRequest.showTicker);
            for (Integer groupServer : conf.getGroupServers(conf.getGroupId())) {
                if (groupServer != ConstantConfig.server_id) {
                    try {
                        GSService.instance.tryForwardRequest(groupServer, gsRequest, RPCGsGiveFlowerMessage.Response.class);
                    } catch (Exception e) {
                        LoggerService.error("fifthAnniversaryGiveFlower forward message error. {}", e.getMessage());
                    }
                }
            }
        } else if (giftConf.getNotice() == GameEnums.GiveFlowerNoticeType.SuperSpecial.id()) {
            ViewGiveFlowerTicker viewTicker = new ViewGiveFlowerTicker();
            viewTicker.effectId = effectId;
            viewTicker.count = count;
            viewTicker.sender = GiveFlowerService.instance.getUserView(user.getId(), conf.id());
            viewTicker.receiver = GiveFlowerService.instance.getUserView(request.giveUserId, conf.id());
            RPCGsGiveFlowerMessage.Request gsRequest = new RPCGsGiveFlowerMessage.Request();
            gsRequest.showViewTicker = viewTicker;
            gsRequest.fromServerId = ConstantConfig.server_id;
            gsRequest.giveUserId = giveUser.getId();
            gsRequest.giveServerId = giveUser.getFromServerId();
            GiveFlowerTickerService.instance.sendGiveFlowerTicker(viewTicker);
            if (giveUser.getFromServerId() != ConstantConfig.server_id) {
                try {
                    GSService.instance.tryForwardRequest(giveUser.getFromServerId(), gsRequest, RPCGsGiveFlowerMessage.Response.class);
                } catch (Exception e) {
                    LoggerService.error("fifthAnniversaryGiveFlower forward message error. {}", e.getMessage());
                }
            }
        }

        if (request.giveServerId == ConstantConfig.server_id) {
            if (WorldUserManager.getInstance().getAllOnlineLocalUserIdList().contains(request.giveUserId)) {
                List<Long> tips = ActivityTipService.getTips(request.giveUserId);
                tips.addAll(FifthAnniversaryGiveFlowerActivityManager.instance.getNewNoticeTips());
                LoggerService.debug("update give flower tip. tips: %s", tips);
                CommonResponse.getUpdate(request.giveUserId).actTips = tips;
            }
        } else {
            RPCGsGiveFlowerMessage.Request gsRequest = new RPCGsGiveFlowerMessage.Request();
            gsRequest.giveUserId = giveUser.getId();
            gsRequest.giveServerId = giveUser.getFromServerId();
            try {
                GSService.instance.tryForwardRequest(giveUser.getFromServerId(), gsRequest, RPCGsGiveFlowerMessage.Response.class);
            } catch (Exception e) {
                LoggerService.error("fifthAnniversaryGiveFlower forward message error. {}", e.getMessage());
            }
        }
        FifthAnniversaryGiveFlowerService.getInstance().addGiveFlowerLog(conf.id(), viewUser, viewGiveUser, effectId, count, conf.toScore(effectId, count));
        List<ViewUserSimple> giveFlowerRank = GiveFlowerDBToolManager.instance.queryGiveFlowerRank(conf.getSendPoint(), conf.getPersonalRankMax());
        GiveFlowerDBToolManager.instance.processGiveView(user.getId(), giveUser, conf.id(), Time.nowInt());
        RPCFifthAnniversaryGiveFlowerGive.Response response = new RPCFifthAnniversaryGiveFlowerGive.Response();
        response.giveFlowerItems = FifthAnniversaryGiveFlowerService.getInstance().getViewGiveFlowerItem(conf);
        response.giveFlowerUserRank = GiveFlowerDBToolManager.instance.createUserRank(giveFlowerRank, user.getId(), false);
        return response;
    }

    private ViewTicker createViewTicker(String sender, String receiver, int effectId, int count) {
        ViewTicker ticker = new ViewTicker();
        ticker.type = GameEnums.TickerNoticeType.GiveFlower.id();
        ticker.value1 = sender;
        ticker.value2 = receiver;
        ticker.value3 = String.valueOf(effectId);
        ticker.value4 = String.valueOf(count);
        return ticker;
    }

    private String createTickerString(ViewUserSimple viewUserSimple) {
        StringBuilder sb = new StringBuilder();
        sb.append("#");
        sb.append(viewUserSimple.serverId);
        if (viewUserSimple.allianceShortName != null) {
            sb.append("(").append(viewUserSimple.allianceShortName).append(")");
        }
        sb.append(viewUserSimple.name);
        return sb.toString();
    }

    @RPCMethodAnnotation
    public RPCFifthAnniversaryGiveFlowerCheerRank.Response fifthAnniversaryGiveFlowerCheerRank(RequestContext context, RPCFifthAnniversaryGiveFlowerCheerRank.Request request) {
        UserInfo user = context.getUser();
        FifthAnniversaryGiveFlowerConf conf = FifthAnniversaryGiveFlowerActivityManager.instance.getCurrentActConf();
        if (conf == null) {
            GiveFlowerResult res = Stage1GameplayService.instance.queryGiveFlower(user, 0L);
            RPCFifthAnniversaryGiveFlowerCheerRank.Response fallback = new RPCFifthAnniversaryGiveFlowerCheerRank.Response();
            fallback.cheerRank = toFallbackRankViews(res.sendRank);
            return fallback;
        }
        Assertion.notNull(GiveFlowerDBToolManager.instance.getGiveFlowerCrossUser(request.giveUserId), RPCErrorType.ErrorDataError, "no this cross give flower user");
        List<ViewUserSimple> cheerRank = GiveFlowerDBToolManager.instance.queryCheerRank(conf.id(), request.giveUserId);
        RPCFifthAnniversaryGiveFlowerCheerRank.Response response = new RPCFifthAnniversaryGiveFlowerCheerRank.Response();
        response.cheerRank = cheerRank;
        return response;
    }

    @RPCMethodAnnotation
    public RPCFifthAnniversaryGiveFlowerMilestoneReward.Response fifthAnniversaryGiveFlowerMileStoneReward(RequestContext context, RPCFifthAnniversaryGiveFlowerMilestoneReward.Request request) {
        UserInfo user = context.getUser();
        FifthAnniversaryGiveFlowerConf conf = FifthAnniversaryGiveFlowerActivityManager.instance.getCurrentActConf();
        if (conf == null) {
            GiveFlowerResult res;
            if (request != null && request.level != null && request.level.intValue() > 0) {
                res = Stage1GameplayService.instance.claimGiveFlowerMilestone(user, 0L, request.level.intValue());
                Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);
            } else {
                res = Stage1GameplayService.instance.queryGiveFlower(user, 0L);
            }
            RPCFifthAnniversaryGiveFlowerMilestoneReward.Response fallback = new RPCFifthAnniversaryGiveFlowerMilestoneReward.Response();
            fallback.viewMileStone = buildFallbackMileStone(res);
            if (res.grantedRewards != null && !res.grantedRewards.isEmpty()) {
                fallback.showRewards = res.grantedRewards;
            }
            fallback.currentMileStoneLevel = res.sendScore;
            fallback.totalMileStoneLevel = calcNextMilestoneTarget(res);
            fallback.tips = buildFallbackGiveFlowerTips(res);
            return fallback;
        }
        List<Reward> showRewards = Lists.newArrayList();
        if (request.level != null) {
            showRewards.addAll(FifthAnniversaryGiveFlowerService.getInstance().takeMileStoneReward(user, conf, request.level));
        }
        RPCFifthAnniversaryGiveFlowerMilestoneReward.Response response = new RPCFifthAnniversaryGiveFlowerMilestoneReward.Response();
        response.viewMileStone = FifthAnniversaryGiveFlowerService.getInstance().createViewMileStone(user.getId(), conf);
        if (!showRewards.isEmpty()) {
            response.showRewards = showRewards;
        }
        UserFifthAnniversaryGiveFlowerActivity activity = FifthAnniversaryGiveFlowerService.getInstance().getUserFifthAnniversaryGiveFlowerActivity(user.getId(), conf.id());
        response.currentMileStoneLevel = activity.getTaskLevel();
        response.totalMileStoneLevel = conf.getNextRewardLevel(activity.getTaskLevel());
        response.tips = FifthAnniversaryGiveFlowerService.getInstance().getTips(user.getId(), conf);
        CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
        return response;
    }

    @RPCMethodAnnotation
    public RPCFifthAnniversaryGiveFlowerMyRecord.Response fifthAnniversaryGiveFlowerMyRecord(RequestContext context, RPCFifthAnniversaryGiveFlowerMyRecord.Request request) {
        UserInfo user = context.getUser();
        FifthAnniversaryGiveFlowerConf conf = FifthAnniversaryGiveFlowerActivityManager.instance.getCurrentActConf();
        if (conf == null) {
            GiveFlowerResult res = Stage1GameplayService.instance.queryGiveFlowerRecords(user, 0L);
            RPCFifthAnniversaryGiveFlowerMyRecord.Response fallback = new RPCFifthAnniversaryGiveFlowerMyRecord.Response();
            List<ViewGiveFlowerRecord> specialList = Lists.newArrayList();
            List<ViewGiveFlowerRecord> normalList = Lists.newArrayList();
            if (res.records != null) {
                for (GiveFlowerRecordRow rr : res.records) {
                    ViewGiveFlowerRecord vr = new ViewGiveFlowerRecord();
                    vr.id = rr.id;
                    vr.sendTime = Time.nowLong();
                    vr.effectId = rr.effectId;
                    vr.count = rr.count;
                    vr.isNew = Boolean.FALSE;
                    long otherUid = (rr.senderUid == user.getId()) ? rr.receiverUid : rr.senderUid;
                    String otherName = (rr.senderUid == user.getId()) ? rr.receiverName : rr.senderName;
                    vr.viewUserSimple = buildFallbackViewUser(otherUid, otherName, 0, rr.score);
                    if (rr.effectId == 67502352 || rr.effectId == 486539270) {
                        specialList.add(vr);
                    } else {
                        normalList.add(vr);
                    }
                }
            }
            fallback.specialRecord = specialList;
            fallback.normalRecord = normalList;
            return fallback;
        }
        RPCFifthAnniversaryGiveFlowerMyRecord.Response response = new RPCFifthAnniversaryGiveFlowerMyRecord.Response();
        List<ViewGiveFlowerRecord> specialRecords = Lists.newArrayList();
        specialRecords.addAll(GiveFlowerDBToolManager.instance.queryUserGiveFlowerRecord(conf.id(), user.getId(), GameEnums.GiveFlowerNoticeType.Special.id()));
        specialRecords.addAll(GiveFlowerDBToolManager.instance.queryUserGiveFlowerRecord(conf.id(), user.getId(), GameEnums.GiveFlowerNoticeType.SuperSpecial.id()));
        response.specialRecord = specialRecords;
        response.normalRecord = GiveFlowerDBToolManager.instance.queryUserGiveFlowerRecord(conf.id(), user.getId(), GameEnums.GiveFlowerNoticeType.Normal.id());
        return response;
    }

    @RPCMethodAnnotation
    public RPCFifthAnniversaryGiveFlowerPreSearch.Response fifthAnniversaryGiveFlowerPreSearch(RequestContext context, RPCFifthAnniversaryGiveFlowerPreSearch.Request request) {
        UserInfo user = context.getUser();
        FifthAnniversaryGiveFlowerConf conf = FifthAnniversaryGiveFlowerActivityManager.instance.getCurrentActConf();
        if (conf == null) {
            GiveFlowerResult res = Stage1GameplayService.instance.searchGiveFlowerUsers(user, 0L, "");
            RPCFifthAnniversaryGiveFlowerPreSearch.Response fallback = new RPCFifthAnniversaryGiveFlowerPreSearch.Response();
            fallback.serverGroups = Lists.newArrayList(Integer.valueOf(ConstantConfig.server_id));
            if (res.searchResults != null) {
                for (GiveFlowerSearchRow sr : res.searchResults) {
                    fallback.result.add(buildFallbackViewUser(sr.uid, sr.name, 0, 0L));
                }
            }
            fallback.recentResult = Lists.newArrayList();
            return fallback;
        }
        RPCFifthAnniversaryGiveFlowerPreSearch.Response response = new RPCFifthAnniversaryGiveFlowerPreSearch.Response();
        if (user.hasAlliance()) {
            response.result = GiveFlowerDBToolManager.instance.searchAllianceMember(user.getId(), user.getAllianceId());
        }
        response.recentResult = GiveFlowerDBToolManager.instance.searchRecentGiveUser(user.getId(), conf.id());
        response.serverGroups = conf.getGroupServers(conf.getGroupId());
        return response;
    }

    @RPCMethodAnnotation
    public RPCFifthAnniversaryGiveFlowerClearRecord.Response fifthAnniversaryGiveFlowerClearRecord(RequestContext context, RPCFifthAnniversaryGiveFlowerClearRecord.Request request) {
        UserInfo user = context.getUser();
        FifthAnniversaryGiveFlowerConf conf = FifthAnniversaryGiveFlowerActivityManager.instance.getCurrentActConf();
        if (conf == null) {
            GiveFlowerResult res = Stage1GameplayService.instance.queryGiveFlower(user, 0L);
            RPCFifthAnniversaryGiveFlowerClearRecord.Response fallback = new RPCFifthAnniversaryGiveFlowerClearRecord.Response();
            fallback.tips = buildFallbackGiveFlowerTips(res);
            return fallback;
        }
        boolean showTip = GiveFlowerDBToolManager.instance.clearRecordTip(conf.id(), user.getId(), request.ids);
        List<Long> actTips = ActivityTipService.getTips(user.getId());
        if (!showTip) {
            if (!FifthAnniversaryGiveFlowerService.getInstance().canReward(user.getId(), conf) &&
                !FifthAnniversaryGiveFlowerService.getInstance().canCharmReward(user.getId(), conf)) {
                if (actTips.contains(conf.id())) {
                    int index = actTips.indexOf(conf.id());
                    long activityId = actTips.remove(index);
                    long tips = actTips.remove(index);
                    LoggerService.debug("give flower remove activityId: " + activityId + " tip: " + tips);
                }
                CommonResponse.getUpdate(user.getId()).actTips = actTips;
            }
        }
        RPCFifthAnniversaryGiveFlowerClearRecord.Response response = new RPCFifthAnniversaryGiveFlowerClearRecord.Response();
        response.tips = FifthAnniversaryGiveFlowerService.getInstance().getTips(user.getId(), conf);
        return response;
    }

    @RPCMethodAnnotation
    public RPCFifthAnniversaryGiveFlowerItemInfo.Response fifthAnniversaryGiveFlowerItemInfo(RequestContext context, RPCFifthAnniversaryGiveFlowerItemInfo.Request request) {
        UserInfo user = context.getUser();
        FifthAnniversaryGiveFlowerConf conf = FifthAnniversaryGiveFlowerActivityManager.instance.getCurrentActConf();
        if (conf == null) {
            GiveFlowerResult res = Stage1GameplayService.instance.queryGiveFlower(user, 0L);
            RPCFifthAnniversaryGiveFlowerItemInfo.Response fallback = new RPCFifthAnniversaryGiveFlowerItemInfo.Response();
            fallback.giveFlowerItems = buildFallbackGiveFlowerItems();
            fallback.tips = buildFallbackGiveFlowerTips(res);
            fallback.currentMileStoneLevel = res.sendScore;
            fallback.totalMileStoneLevel = calcNextMilestoneTarget(res);
            return fallback;
        }
        UserFifthAnniversaryGiveFlowerActivity activity = FifthAnniversaryGiveFlowerService.getInstance().getUserFifthAnniversaryGiveFlowerActivity(user.getId(), conf.id());
        RPCFifthAnniversaryGiveFlowerItemInfo.Response response = new RPCFifthAnniversaryGiveFlowerItemInfo.Response();
        response.giveFlowerItems = FifthAnniversaryGiveFlowerService.getInstance().getViewGiveFlowerItem(conf);
        response.tips = FifthAnniversaryGiveFlowerService.getInstance().getTips(user.getId(), conf);
        response.currentMileStoneLevel = activity.getTaskLevel();
        response.totalMileStoneLevel = conf.getNextRewardLevel(activity.getTaskLevel());
        return response;
    }

    @RPCMethodAnnotation
    public RPCGsGiveFlowerMessage.Response gsGiveFlowerMessage(RequestContext context, RPCGsGiveFlowerMessage.Request request) {
        if (request.showTicker != null) {
            TickerNoticeService.instance.addGiveFlowerNotice(request.showTicker);
        } else if (request.showViewTicker != null) {
            GiveFlowerTickerService.instance.sendGiveFlowerTicker(request.showViewTicker);
        }
        if (request.giveServerId == ConstantConfig.server_id) {
            if (WorldUserManager.getInstance().getAllOnlineLocalUserIdList().contains(request.giveUserId)) {
                List<Long> tips = ActivityTipService.getTips(request.giveUserId);
                tips.addAll(FifthAnniversaryGiveFlowerActivityManager.instance.getNewNoticeTips());
                CommonResponse.getUpdate(request.giveUserId).actTips = tips;
            }
        }
        return new RPCGsGiveFlowerMessage.Response();
    }

    @RPCMethodAnnotation
    public RPCFifthAnniversaryGiveFlowerCharmReward.Response fifthAnniversaryGiveFlowerCharmReward(RequestContext context, RPCFifthAnniversaryGiveFlowerCharmReward.Request request) {
        UserInfo user = context.getUser();
        FifthAnniversaryGiveFlowerConf conf = FifthAnniversaryGiveFlowerActivityManager.instance.getCurrentActConf();
        if (conf == null) {
            GiveFlowerResult res;
            if (request != null && request.level != null && request.level.intValue() > 0) {
                res = Stage1GameplayService.instance.claimGiveFlowerCharm(user, 0L, request.level.intValue());
                Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);
            } else {
                res = Stage1GameplayService.instance.queryGiveFlower(user, 0L);
            }
            ViewGiveFlowerCharmReward vcr = new ViewGiveFlowerCharmReward();
            vcr.currentScore = res.charmScore;
            vcr.viewTasks = Lists.newArrayList();
            for (GiveFlowerMilestoneView mv : res.charmRewards) {
                ViewGiveFlowerCharmRewardTask vt = new ViewGiveFlowerCharmRewardTask();
                vt.level = mv.level;
                vt.charmNum = mv.threshold;
                vt.levelRewards = mv.rewards;
                vt.status = mv.claimed ? 1 : 0;
                vt.isNew = mv.canClaim;
                vcr.viewTasks.add(vt);
            }
            RPCFifthAnniversaryGiveFlowerCharmReward.Response fallback = new RPCFifthAnniversaryGiveFlowerCharmReward.Response();
            fallback.viewCharmReward = vcr;
            if (res.grantedRewards != null && !res.grantedRewards.isEmpty()) {
                fallback.showRewards = res.grantedRewards;
            }
            fallback.tips = Lists.newArrayList();
            return fallback;
        }
        List<Reward> showRewards = Lists.newArrayList();
        GiveFlowerUserScore giveFlowerUserScore = GiveFlowerDBToolManager.instance.getGiveFlowerUserScore(user.getId(), conf.id());
        if (request.level != null) {
            showRewards.addAll(FifthAnniversaryGiveFlowerService.getInstance().takeCharmReward(user, conf, giveFlowerUserScore, request.level));
        }
        RPCFifthAnniversaryGiveFlowerCharmReward.Response response = new RPCFifthAnniversaryGiveFlowerCharmReward.Response();
        response.viewCharmReward = FifthAnniversaryGiveFlowerService.getInstance().createViewCharmReward(user.getId(), giveFlowerUserScore, conf);
        if (!showRewards.isEmpty()) {
            response.showRewards = showRewards;
        }
        response.tips = FifthAnniversaryGiveFlowerService.getInstance().getTips(user.getId(), conf);
        CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
        return response;
    }

    @RPCMethodAnnotation
    public RPCFifthAnniversaryGiveFlowerGuide.Response fifthAnniversaryGiveFlowerGuide(RequestContext context, RPCFifthAnniversaryGiveFlowerGuide.Request request) {
        UserInfo user = context.getUser();
        FifthAnniversaryGiveFlowerConf conf = FifthAnniversaryGiveFlowerActivityManager.instance.getCurrentActConf();
        if (conf == null) {
            return new RPCFifthAnniversaryGiveFlowerGuide.Response();
        }
        UserFifthAnniversaryGiveFlowerActivity activity = FifthAnniversaryGiveFlowerService.getInstance().getUserFifthAnniversaryGiveFlowerActivity(user.getId(), conf.id());
        activity.setGuide(true);
        FifthAnniversaryGiveFlowerService.getInstance().update(activity);
        return new RPCFifthAnniversaryGiveFlowerGuide.Response();
    }

}
