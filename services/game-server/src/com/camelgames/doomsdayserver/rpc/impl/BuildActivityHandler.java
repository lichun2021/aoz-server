package com.camelgames.doomsdayserver.rpc.impl;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.common.BuildActUserShop;
import com.camelgames.doomsdayserver.bean.activity.common.BuildActUserTask;
import com.camelgames.doomsdayserver.bean.activity.common.BuildActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.BuildActivityConf.BuildActivityShop;
import com.camelgames.doomsdayserver.bean.activity.common.BuildActivityConf.BuildActivityTask;
import com.camelgames.doomsdayserver.bean.activity.common.BuildActivityConf.PageStatus;
import com.camelgames.doomsdayserver.bean.activity.common.BuildActivityConf.RankRewardConf;
import com.camelgames.doomsdayserver.buildActivity.BuildActivityDataManager;
import com.camelgames.doomsdayserver.buildActivity.BuildActivityDbToolManager;
import com.camelgames.doomsdayserver.buildActivity.BuildActivityService;
import com.camelgames.doomsdayserver.buildActivity.bean.centerdb.BuildAct;
import com.camelgames.doomsdayserver.buildActivity.bean.centerdb.BuildActBuilding;
import com.camelgames.doomsdayserver.buildActivity.bean.centerdb.BuildActUserScore;
import com.camelgames.doomsdayserver.buildActivity.view.ViewBuildActivityShopItem;
import com.camelgames.doomsdayserver.buildActivity.view.ViewBuildActivityTaskItem;
import com.camelgames.doomsdayserver.buildActivity.view.ViewBuildActivityTaskPage;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.grouppurchasing.GroupPurchasingRouter;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.buildActivity.RPCBuildActivityBuild;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.buildActivity.RPCBuildActivityExchange;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.buildActivity.RPCBuildActivityGetStageReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.buildActivity.RPCBuildActivityQuery;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.buildActivity.RPCBuildActivityQueryRank;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.buildActivity.RPCBuildActivityShopShow;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.buildActivity.RPCBuildActivityTaskPageReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.buildActivity.RPCBuildActivityTaskReward;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.ActivityTipService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.activity.ActivityService;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCErrorType;
import com.google.common.collect.Lists;

import java.util.List;
import java.util.Map;

@RPCAnnotation
public class BuildActivityHandler {

    @RPCMethodAnnotation
    public RPCBuildActivityBuild.Response build(RequestContext context, RPCBuildActivityBuild.Request request) {
        UserInfo user = context.getUser();
        MapNodeManager.getInstance().lockUser(user.getId());
        BuildAct act = BuildActivityDataManager.instance.getCurAct();
        Assertion.notNull(act, RPCErrorType.ErrorActivityEnded, "build act end");
        BuildActivityConf conf = act.getActConf();
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "build activity not exists");
        BuildActivityService.instance.updateCrossUserInfo(user);
        request.actId = act.getActId();
        RewardService.getInstance().pay(user, GlobalType.buildActivityCoin.id(), request.count);
        String token = BuildActivityService.instance.logBuild(user.getId(), request.count);
        request.logToken = token;
        GroupPurchasingRouter.routeToMinSvr(user.getId(), request, null);
        RPCBuildActivityBuild.Response resp = new RPCBuildActivityBuild.Response();
        resp.dropResp = true;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBuildActivityQuery.Response query(RequestContext context, RPCBuildActivityQuery.Request request) {
        UserInfo user = context.getUser();
        RPCBuildActivityQuery.Response response = new RPCBuildActivityQuery.Response();
        BuildAct act = BuildActivityDataManager.instance.getCurViewAct();
        Assertion.notNull(act, RPCErrorType.ErrorActivityEnded, "build act end");
        BuildActivityConf conf = act.getActConf();
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "build activity not exists");
        BuildActivityService.instance.checkBuildLog(user);
        int groupId = conf.getServerGroupMap().get(ConstantConfig.server_id);
        response.floors = BuildActivityDbToolManager.instance.findLog(act.getActId(), groupId, false);
        BuildActBuilding building = BuildActivityDbToolManager.instance.findBuilding(act.getActId(), groupId);
        response.floor = building != null ? building.getFloor() : 0;
        BuildActUserShop shop = BuildActivityService.instance.getOrCreateUserShop(user.getId(), act.getActId());
        response.score = shop.getScore();
        response.userBuild = shop.getFloor();
        response.shop = BuildActivityService.instance.getShopViews(conf, shop);
        response.stages = BuildActivityService.instance.getStageViews(conf, shop);
        BuildActUserTask task = BuildActivityService.instance.getOrCreateUserTask(user.getId(), act.getActId());
        response.task = BuildActivityService.instance.getTaskViews(user, conf, task);
        response.ratio = conf.getRatio();
        response.rankLimit = conf.getRankLimit();
        response.bannerShop = conf.getBannerShop();
        response.bannerPurchasing = conf.getBannerPurchasing();
        return response;
    }



    @RPCMethodAnnotation
    public RPCBuildActivityQueryRank.Response queryRank(RequestContext context, RPCBuildActivityQueryRank.Request request) {
        RPCBuildActivityQueryRank.Response response = new RPCBuildActivityQueryRank.Response();
        UserInfo user = context.getUser();
        BuildAct act = BuildActivityDataManager.instance.getCurViewAct();
        Assertion.notNull(act, RPCErrorType.ErrorActivityEnded, "build act end");
        BuildActivityConf conf = act.getActConf();
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "build activity not exists");
        BuildActivityService.instance.checkBuildLog(user);
        int groupId = conf.getServerGroupMap().get(ConstantConfig.server_id);
        int rankMax = conf.getPersonalRankMax();
        int myselfRankMax = 100;
        List<ViewUserSimple> userRanks = BuildActivityDbToolManager.instance.queryRank(act.getActId(), groupId, Math.max(rankMax, myselfRankMax), conf.getRankLimit(), false);
        List<ViewUserSimple> ranks = Lists.newArrayList();
        for (int i = 0; i < userRanks.size(); i++) {
            ViewUserSimple userView = userRanks.get(i);
            if (i < rankMax) {
                ranks.add(userView);
            }
            if (userView.id == user.getId()) {
                response.myRank = userView.commonRankIndex;
            }
        }
        response.ranks = ranks;
        BuildActUserScore score = BuildActivityDbToolManager.instance.findUserScore(act.getActId(), user.getId());
        if (score != null) {
            ViewUserSimple userView = new ViewUserSimple();
            userView.id = user.getId();
            WorldUser wu = WorldUserManager.getInstance().getUserRead(user.getId());
            userView.name = wu.getName();
            userView.icon = wu.getSystemIcon();
            userView.customIcon = wu.getCustomIcon();
            userView.iconBox = wu.getIconBox();
            userView.commnRankScore = (long) score.getScore();
            userView.serverId = ConstantConfig.server_id;
            if (wu.hasAlliance()) {
                userView.allianceId = wu.getAllianceId();
                WorldAlliance wa = WorldAllianceManager.getInstance().getAllianceRead(wu.getAllianceId());
                userView.allianceFullName = wa.getName();
                userView.allianceShortName = wa.getShortName();
            }
            response.selfRank = userView;
        }
        for (RankRewardConf rankConf : conf.getPersonalRankRewards()) {
            response.rewards.add(rankConf.toMessage());
        }
        return response;
    }

    @RPCMethodAnnotation
    public RPCBuildActivityTaskReward.Response taskReward(RequestContext context, RPCBuildActivityTaskReward.Request request) {
        UserInfo user = context.getUser();
        BuildAct act = BuildActivityDataManager.instance.getCurAct();
        Assertion.notNull(act, RPCErrorType.ErrorActivityEnded, "build act end");
        BuildActivityConf conf = act.getActConf();
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "build activity not exists");
        BuildActUserTask userTask = BuildActivityService.instance.getOrCreateUserTask(user.getId(), act.getActId());
        BuildActivityTask taskConf = conf.getTaskGidConfs().get(request.taskId);
        Assertion.isTrue(userTask.getTasks().containsKey(request.taskId) && userTask.getTasks().get(request.taskId) == taskConf.getTarget(),
                RPCErrorType.ErrorDataError, "user %d taskId %d not finish", user.getId(), request.taskId);
        Assertion.isTrue(!userTask.getTaskReward().containsKey(request.taskId) || userTask.getTaskReward().get(request.taskId) == 1,
                RPCErrorType.ErrorDataError, "user %d taskId %d already reward", user.getId(), request.taskId);
        RewardService.getInstance().giveRewards(user, taskConf.getRewards());
        userTask.getTaskReward().put(taskConf.getId(), 1);
        BuildActivityService.instance.update(userTask);
        ViewBuildActivityTaskItem itemView = new ViewBuildActivityTaskItem();
        itemView.id = taskConf.getId();
        itemView.detail = conf.getBase().getl10nText(taskConf.getType() + "_d", user.getLanguage());
        itemView.count = taskConf.getTarget();
        itemView.target = taskConf.getTarget();
        itemView.jump = taskConf.getJump();
        itemView.rewards = taskConf.getRewards();
        itemView.status = 2;
        RPCBuildActivityTaskReward.Response response = new RPCBuildActivityTaskReward.Response();
        response.task = itemView;
        CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
        return response;
    }

    @RPCMethodAnnotation
    public RPCBuildActivityTaskPageReward.Response taskPageReward(RequestContext context, RPCBuildActivityTaskPageReward.Request request) {
        UserInfo user = context.getUser();
        BuildAct act = BuildActivityDataManager.instance.getCurAct();
        Assertion.notNull(act, RPCErrorType.ErrorActivityEnded, "build act end");
        BuildActivityConf conf = act.getActConf();
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "build activity not exists");
        BuildActUserTask userTask = BuildActivityService.instance.getOrCreateUserTask(user.getId(), act.getActId());
        Assertion.isTrue(userTask.getPageReward().getOrDefault(request.page, PageStatus.close.id()) == PageStatus.reward.id(),
                RPCErrorType.ErrorDataError, "user %d page %d can not reward", user.getId(), request.page);
        userTask.getPageReward().put(request.page, PageStatus.finish.id());
        RewardService.getInstance().giveRewards(user, conf.getTaskPageRewards().get(request.page));
        BuildActivityService.instance.update(userTask);

        List<BuildActivityTask> confs = conf.getTaskConfs().get(request.page);
        ViewBuildActivityTaskPage view = new ViewBuildActivityTaskPage();
        view.page = request.page;
        view.status = PageStatus.finish.id();
        view.rewards = conf.getTaskPageRewards().get(request.page);
        List<ViewBuildActivityTaskItem> items = Lists.newArrayList();
        for (BuildActivityTask taskConf : confs) {
            ViewBuildActivityTaskItem itemView = new ViewBuildActivityTaskItem();
            itemView.id = taskConf.getId();
            itemView.detail = conf.getBase().getl10nText(taskConf.getType() + "_d", user.getLanguage());
            itemView.count = userTask.getTasks().getOrDefault(taskConf.getId(), 0);
            itemView.target = taskConf.getTarget();
            itemView.jump = taskConf.getJump();
            itemView.rewards = taskConf.getRewards();
            itemView.status = itemView.count < itemView.target ? 0 : (userTask.getTaskReward().getOrDefault(taskConf.getId(), 0) == 0 ? 1 : 2);
            items.add(itemView);
        }
        view.tasks = items;
        CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
        RPCBuildActivityTaskPageReward.Response response = new RPCBuildActivityTaskPageReward.Response();
        response.page = view;
        return response;
    }

    @RPCMethodAnnotation
    public RPCBuildActivityExchange.Response exchange(RequestContext context, RPCBuildActivityExchange.Request request) {
        UserInfo user = context.getUser();
        BuildAct act = BuildActivityDataManager.instance.getCurViewAct();
        Assertion.notNull(act, RPCErrorType.ErrorActivityEnded, "build act end");
        BuildActivityConf conf = act.getActConf();
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "build activity not exists");
        BuildActivityShop shopConf = conf.getShopGidConfs().get(request.id);
        BuildActUserShop shop = BuildActivityService.instance.getOrCreateUserShop(user.getId(), act.getActId());
        Assertion.isTrue(shop.getScore() >= shopConf.getUnlockPage() && shop.getScore() >= shopConf.getUnlockBuy(),
                RPCErrorType.ErrorDataError, "user %d shop item %d unlockBuy %d unlockPage %d", user.getId(), request.id, shopConf.getUnlockBuy(), shopConf.getUnlockPage());
        int buyCount = shop.getBuyCount().getOrDefault(request.id, 0);
        int count = request.count;
        Assertion.isTrue(buyCount + count <= shopConf.getLimit(),
                RPCErrorType.ErrorDataError, "user %d shop item %d item buy count %d now %d limit %d",
                user.getId(), request.id, count, buyCount, shopConf.getLimit());
        shop.getBuyCount().put(request.id, buyCount + count);
        BuildActivityService.instance.update(shop);
        Reward wares = shopConf.getWares();
        if (shopConf.getCost() != null) {
            RewardService.getInstance().pay(user, RewardService.multiRewardCount(shopConf.getCost(), count));
        }
        RewardService.getInstance().giveReward(user, RewardService.multiRewardCount(wares, count));
        ViewBuildActivityShopItem itemView = new ViewBuildActivityShopItem();
        itemView.id = shopConf.getId();
        itemView.wares = wares;
        itemView.cost = shopConf.getCost();
        itemView.left = Math.max(0, shopConf.getLimit() - shop.getBuyCount().getOrDefault(shopConf.getId(), 0));
        itemView.unlockBuy = shopConf.getUnlockBuy();
        itemView.isNew = false;
        RPCBuildActivityExchange.Response response = new RPCBuildActivityExchange.Response();
        response.item = itemView;
        BuildActivityService.instance.logReward(user.getId(), wares.getId(), wares.getLevel(), wares.getCount(),
                "build_activity_exchange", String.valueOf(shopConf.getId()), String.valueOf(shopConf.getUnlockPage()),
                String.valueOf(count));
        CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
        return response;
    }

    @RPCMethodAnnotation
    public void pageShow(RequestContext context, RPCBuildActivityShopShow.Request request) {
        UserInfo user = context.getUser();
        BuildAct act = BuildActivityDataManager.instance.getCurViewAct();
        Assertion.notNull(act, RPCErrorType.ErrorActivityEnded, "build act end");
        BuildActivityConf conf = act.getActConf();
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "build activity not exists");
        BuildActUserShop shop = BuildActivityService.instance.getOrCreateUserShop(user.getId(), act.getActId());
        shop.getPageShow().put(request.page, true);
        BuildActivityService.instance.update(shop);
    }

    @RPCMethodAnnotation
    public RPCBuildActivityGetStageReward.Response getStageReward(RequestContext context, RPCBuildActivityGetStageReward.Request request) {
        RPCBuildActivityGetStageReward.Response resp = new RPCBuildActivityGetStageReward.Response();
        UserInfo user = context.getUser();
        BuildAct act = BuildActivityDataManager.instance.getCurViewAct();
        Assertion.notNull(act, RPCErrorType.ErrorActivityEnded, "build act end");
        BuildActivityConf conf = act.getActConf();
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "build activity not exists");
        BuildActUserShop shop = BuildActivityService.instance.getOrCreateUserShop(user.getId(), act.getActId());
        Map<Integer, List<Reward>> stageRewards = conf.getScoreRewards();
        Assertion.isTrue(stageRewards.containsKey(request.score), RPCErrorType.ErrorDataError,
                "user %d stage reward point %d conf is null", user.getId(), request.score);
        Assertion.isTrue(shop.getStageStatus().getOrDefault(request.score, 0) == 0, RPCErrorType.ErrorDataError,
                "user %d stage reward %d already get", user.getId(), request.score);
        shop.getStageStatus().put(request.score, 1);
        ActivityService.instance.update(shop);
        List<Reward> rewards = stageRewards.get(request.score);
        RewardService.getInstance().giveRewards(user, rewards);
        resp.stages = BuildActivityService.instance.getStageViews(conf, shop);
        resp.rewards = rewards;
        CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
        return resp;
    }
}
