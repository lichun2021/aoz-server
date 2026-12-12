package com.camelgames.doomsdayserver.rpc.impl;

import java.util.List;
import java.util.Map;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.bean.*;
import com.camelgames.doomsdayserver.configs.DecorateChrisTreeActivityConf;
import com.camelgames.doomsdayserver.configs.DecorateChrisTreeActivityConf.ActivityItemConf;
import com.camelgames.doomsdayserver.configs.DecorateChrisTreeActivityConf.ShopItemConf;
import com.camelgames.doomsdayserver.messagepack.messages.activity.PageShowShopExMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.newPortfolioActivities.*;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.schedule.ShowDecorateChriTreeEvent;
import com.camelgames.doomsdayserver.service.ActivityTipService;
import com.camelgames.doomsdayserver.service.FourthAnniversaryBpActivityService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.PopPanelSuitActivityService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.SystemConfigService;
import com.camelgames.doomsdayserver.service.ValveManager;
import com.camelgames.doomsdayserver.service.activity.common.DecorateChrisTreeActivityManager;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.service.newPortfolioActivities.DecorateChrisTreeService;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

@RPCAnnotation
public class DecorateChrisTreeHandler {

    @RPCMethodAnnotation
    public RPCDecorateChrisTreeConf.Response decorateChrisTreeConf(RequestContext context, RPCDecorateChrisTreeConf.Request request) {

        UserInfo user = context.getUser();
        Assertion.notNull(request.activityId, RPCErrorType.ErrorActivityNoExists, "client param activityId is null!, uid = %d", user.getId());
        DecorateChrisTreeActivityConf conf = DecorateChrisTreeActivityManager.instance.getActivityByIdSpecial(request.activityId);
        Assertion.notNull(conf, RPCErrorType.ErrorActivityNoExists, "can not find activity!");

        RPCDecorateChrisTreeConf.Response response = new RPCDecorateChrisTreeConf.Response();
        response.icon1 = conf.getIcon1();
        response.bg1 = conf.getBackGround1();
        response.bg2 = conf.getBackGround2();
        response.bg3 = conf.getBackGround3();
        response.theme = conf.getTheme();
        response.perRankRewarList = conf.getPerRankRewars();
        response.alliRankRewarList = conf.getAlliRankRewars();
        response.shopList = conf.getActivityItemViewConf(user.getLanguage());
        response.jumpIds = conf.getJumpIds(user.getLanguage());
        response.exShopList = conf.getShopItemViewConf();
        response.content = conf.getBase().getContent(user.getLanguage());
        response.rankScoreLimit = conf.getRankScoreLimit();
        response.showRatioList = ValveManager.instance.isShowActItemRate(user.getLanguage()) ? conf.getShowRatioList() : Lists.newArrayList();;
        return response;
    }

    @RPCMethodAnnotation
    public RPCDecorateChrisTreeOpenPanel.Response openPanel(RequestContext context, RPCDecorateChrisTreeOpenPanel.Request request) {

        UserInfo user = context.getUser();
        DecorateChrisTreeService.instance.checkCommentFrequency(user.getId());
        DecorateChrisTreeService.instance.recordCommentFrequency(user.getId());
        Assertion.notNull(request.activityId, RPCErrorType.ErrorActivityNoExists, "client param activityId is null!, uid = %d", user.getId());
        DecorateChrisTreeActivityConf conf = DecorateChrisTreeActivityManager.instance.getActivityByIdSpecial(request.activityId);
        Assertion.notNull(conf, RPCErrorType.ErrorActivityNoExists, "can not find activity!");

        RPCDecorateChrisTreeOpenPanel.Response response = new RPCDecorateChrisTreeOpenPanel.Response();
        response.userInfo = DecorateChrisTreeService.instance.viewUserRankInfo(user.getId(), request.activityId, 10, conf.getGroupId(),conf.getRankScoreLimit());
        DecorateChrisTreeUser userDecorateChrisTree = DecorateChrisTreeService.instance.getUserDecorateChrisTree(user.getId(), request.activityId);
        userDecorateChrisTree = DecorateChrisTreeService.instance.refShopTime(userDecorateChrisTree);
        response.haveBuy = userDecorateChrisTree.getHaveBuyShop();
        response.shopRefTime = (int) (Time.startOfDay(Time.nowLong() + Time.Day) / 1000);
        response.haveBuyEx = userDecorateChrisTree.getHaveBuyExShop();
        userDecorateChrisTree.getShopGoodsMap(conf).forEach((k,v)->{
            PageShowShopExMessage m = new PageShowShopExMessage();
            m.pageShow = k;
            m.rewards = v;
            response.pageShowShopExMessages.add(m);
        });
        return response;
    }

    @RPCMethodAnnotation
    public RPCDecorateChrisTreeUseItem.Response useItem(RequestContext context, RPCDecorateChrisTreeUseItem.Request request) {

        UserInfo user = context.getUser();
        Assertion.notNull(request.activityId, RPCErrorType.ErrorActivityNoExists, "client param activityId is null!, uid = %d", user.getId());
        DecorateChrisTreeActivityConf conf = DecorateChrisTreeActivityManager.instance.getActivityById(request.activityId);
        Assertion.notNull(conf, RPCErrorType.ErrorActivityNoExists, "can not find activity!");

        Map<Integer, ActivityItemConf> activityItemConfMap = conf.getActivityItemConfs();
        Assertion.isTrue(activityItemConfMap.containsKey(request.gid), RPCErrorType.ErrorDataError, "can not find gid!");
        ActivityItemConf activityItemConf = activityItemConfMap.get(request.gid);
        Assertion.isTrue(request.count > 0 && request.count < 10000, RPCErrorType.ErrorDataError, "request.count>0");

        RewardService.getInstance().pay(user, activityItemConf.getGid(), request.count);
        int addScore = activityItemConf.getActiveScore() * request.count;
        DecorateChrisTreeUser tree = DecorateChrisTreeService.instance.getUserDecorateChrisTree(user.getId(), request.activityId);
        tree.setScore(tree.getScore() + addScore);
        tree.setLastUpdateTimeInt(Time.nowInt());
        DecorateChrisTreeService.instance.update(tree);
        FourthAnniversaryBpActivityService.instance.recordBpTask(user.getId(), GameEnums.FourthAnniversaryBpTask.Act1088Score, addScore);
        RPCDecorateChrisTreeUseItem.Response response = new RPCDecorateChrisTreeUseItem.Response();
        
//        if (user.getAllianceId() > 0) {
//            DecorateChrisTreeAlli alliTree = DecorateChrisTreeService.instance.getAlliDecorateChrisTree(user.getAllianceId(), request.activityId);
//            alliTree.setScore(alliTree.getScore() + activityItemConf.getActiveScore() * request.count);
//            DecorateChrisTreeService.instance.update(alliTree);
//            response.alliScore = alliTree.getScore();
//        }

        response.score = tree.getScore();

        List<Reward> rewardList = Lists.newArrayList();
        for (int i = 0; i < request.count; i++) {
            Reward lootItem = activityItemConf.getLootItem();
            rewardList.add(lootItem);
            rewardList.addAll(activityItemConf.getActivePoints());
            response.reward.add(lootItem);

            DecorateChrisTreeUserLog log = new DecorateChrisTreeUserLog();
            Reward costReward = new Reward(activityItemConf.getGid(), 0, 1);
            log.getCostReward().add(costReward);
            log.getRandomReward().add(lootItem);
            log.getReward().addAll(activityItemConf.getActivePoints());
            log.setActivityId(request.activityId);
            log.setUserId(user.getId());
            log.setUseType(0);
            log.setStartTime(Time.nowInt());
            log.setScore(activityItemConf.getActiveScore());
            DecorateChrisTreeService.instance.create(log);
            if(i<3) {
                ScheduleEventManager.instance.submit(new ShowDecorateChriTreeEvent(activityItemConf.getGid(), lootItem.getId(),lootItem.getLevel(), user.getId(), user.getName()));
            }     
        }
        
        String allianceName = "";
        String allianceShortName = "";
        if(user.hasAlliance()) {
        	AllianceInfo allianceInfo = AllianceService.instance.getAllianceInfo(user.getAllianceId());
        	if(allianceInfo != null) {
        		allianceName = allianceInfo.getName();
        		allianceShortName = allianceInfo.getShortName();
        	}
        }
        LoggerService.debug("RPCDecorateChrisTreeUseItem creatOperation");
        DecorateChrisTreeService.instance.creatOperation(user.getId(), request.activityId, conf.getGroupId(), allianceName, allianceShortName);

        RewardService.getInstance().giveRewards(user, RewardUtil.combine(rewardList));
        return response;

    }

    @RPCMethodAnnotation
    public RPCDecorateChrisTreeShop.Response shop(RequestContext context, RPCDecorateChrisTreeShop.Request request) {

        UserInfo user = context.getUser();
        Assertion.notNull(request.activityId, RPCErrorType.ErrorActivityNoExists, "client param activityId is null!, uid = %d", user.getId());
        DecorateChrisTreeActivityConf conf = DecorateChrisTreeActivityManager.instance.getActivityById(request.activityId);
        Assertion.notNull(conf, RPCErrorType.ErrorActivityNoExists, "can not find activity!");

        Map<Integer, ActivityItemConf> activityItemConfMap = conf.getActivityItemConfs();
        Assertion.isTrue(activityItemConfMap.containsKey(request.gid), RPCErrorType.ErrorDataError, "can not find gid!");
        ActivityItemConf shopConf = activityItemConfMap.get(request.gid);

        DecorateChrisTreeUser tree = DecorateChrisTreeService.instance.getUserDecorateChrisTree(user.getId(), request.activityId);

        tree = DecorateChrisTreeService.instance.refShopTime(tree);
        DecorateChrisTreeUserLog log = new DecorateChrisTreeUserLog();
        int count = 0;
        List<Reward> haveBuyShop = tree.getHaveBuyShop();
        for (Reward r : haveBuyShop) {
            if (r.getId() == shopConf.getGid()) {
                count = r.getCount();
                break;
            }
        }
        Assertion.isTrue(count + request.count <= shopConf.getLimitBuy(), RPCErrorType.ErrorDataError, "conf limit  count {}  request.count {} shopConf.getLimitBuy() {} ", count, request.count,
                shopConf.getLimitBuy());
        Reward r = new Reward(shopConf.getGid(), 0, request.count);
        Reward.combine(haveBuyShop, r);
        tree.setHaveBuyShop(haveBuyShop);

        for (int i = 0; i < request.count; i++) {
            RewardService.getInstance().pay(user, shopConf.getItemBuy());
            log.getCostReward().addAll(shopConf.getItemBuy());
        }
        RewardService.getInstance().giveReward(user, shopConf.getGid(), request.count, 0);
        Reward costReward = new Reward(shopConf.getGid(), 0, request.count);
        log.getReward().add(costReward);
        DecorateChrisTreeService.instance.update(tree);

        log.setActivityId(request.activityId);
        log.setUserId(user.getId());
        log.setUseType(1);
        log.setStartTime(Time.nowInt());
        DecorateChrisTreeService.instance.create(log);

        RPCDecorateChrisTreeShop.Response response = new RPCDecorateChrisTreeShop.Response();
        response.haveBuy = tree.getHaveBuyShop();
        
        String allianceName = "";
        String allianceShortName = "";
        if(user.hasAlliance()) {
        	AllianceInfo allianceInfo = AllianceService.instance.getAllianceInfo(user.getAllianceId());
        	if(allianceInfo != null) {
        		allianceName = allianceInfo.getName();
        		allianceShortName = allianceInfo.getShortName();
        	}
        }
        CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
        DecorateChrisTreeService.instance.creatOperation(user.getId(), request.activityId, conf.getGroupId(), allianceName, allianceShortName);
        return response;

    }

    @RPCMethodAnnotation
    public RPCDecorateChrisTreeExchange.Response exShop(RequestContext context, RPCDecorateChrisTreeExchange.Request request) {

        UserInfo user = context.getUser();
        Assertion.notNull(request.activityId, RPCErrorType.ErrorActivityNoExists, "client param activityId is null!, uid = %d", user.getId());
        DecorateChrisTreeActivityConf conf = DecorateChrisTreeActivityManager.instance.getActivityByIdSpecial(request.activityId);
        Assertion.notNull(conf, RPCErrorType.ErrorActivityNoExists, "can not find activity!");

        Assertion.isTrue(conf.containsShopItem(request.gid, request.level), RPCErrorType.ErrorDataError, "can not find gid!");
        ShopItemConf shopConf = conf.getShopItemConfByPageShow(request.gid, request.level,request.pageShow);

        Assertion.isTrue(conf.getPageShowList().contains(request.pageShow), RPCErrorType.ErrorDataError, "can not find page show activity!%d, page:%d", user.getId(), request.pageShow);



        DecorateChrisTreeUser tree = DecorateChrisTreeService.instance.getUserDecorateChrisTree(user.getId(), request.activityId);
        int count = 0;

        Map<Integer, List<Reward>> shopGoodsMap = tree.getShopGoodsMap(conf);

        List<Reward> rewards = shopGoodsMap.get(request.pageShow);
        for (Reward r :rewards) {
            if (r.getId() == shopConf.getGid() && r.getLevel() == shopConf.getLv()) {
                count = r.getCount();
                break;
            }
        }
        Assertion.isTrue(count + request.count <= shopConf.getLimitBuy(), RPCErrorType.ErrorDataError, "conf limit,cnt:%d,request.count:%d,limit buy:%d", count , request.count,shopConf.getLimitBuy());
        Reward r = new Reward(shopConf.getGid(), shopConf.getLv(), request.count);
        Reward.combine(rewards, r);
        shopGoodsMap.put(request.pageShow, rewards);


        tree.setHaveBuyExShops(tree.genStrShopEx(shopGoodsMap));
        DecorateChrisTreeUserLog log = new DecorateChrisTreeUserLog();
        for (Reward reward : shopConf.getPrice()) {
            reward = new Reward(reward.getId(), reward.getLevel(), reward.getCount() * request.count);
            RewardService.getInstance().pay(user, reward);
            log.getCostReward().add(reward);
        }
        Reward reward = new Reward(shopConf.getGid(), shopConf.getLv(), request.count * shopConf.getNum());
        RewardService.getInstance().giveReward(user, reward);

        Reward costReward = new Reward(shopConf.getGid(), shopConf.getLv(), request.count);
        log.setActivityId(request.activityId);
        log.setUserId(user.getId());
        log.getReward().add(costReward);
        log.setUseType(2);
        log.setStartTime(Time.nowInt());
        DecorateChrisTreeService.instance.create(log);

        DecorateChrisTreeService.instance.update(tree);
        
        String allianceName = "";
        String allianceShortName = "";
        if(user.hasAlliance()) {
        	AllianceInfo allianceInfo = AllianceService.instance.getAllianceInfo(user.getAllianceId());
        	if(allianceInfo != null) {
        		allianceName = allianceInfo.getName();
        		allianceShortName = allianceInfo.getShortName();
        	}
        }
        
        DecorateChrisTreeService.instance.creatOperation(user.getId(), request.activityId, conf.getGroupId(), allianceName, allianceShortName);
        PopPanelSuitActivityService.instance.addSuitPart(user.getId(), Lists.newArrayList(reward));
        RPCDecorateChrisTreeExchange.Response response = new RPCDecorateChrisTreeExchange.Response();

        shopGoodsMap.forEach((k,v)->{
            PageShowShopExMessage m = new PageShowShopExMessage();
            m.pageShow = k;
            m.rewards = v;
            response.pageShowShopExMessages.add(m);
        });
        return response;

    }

    @RPCMethodAnnotation
    public RPCDecorateChrisTreeRank.Response rank(RequestContext context, RPCDecorateChrisTreeRank.Request request) {
        UserInfo user = context.getUser();
        RPCDecorateChrisTreeRank.Response response = new RPCDecorateChrisTreeRank.Response();
        DecorateChrisTreeActivityConf conf = DecorateChrisTreeActivityManager.instance.getActivityByIdSpecial(request.activityId);
        Assertion.notNull(conf, RPCErrorType.ErrorActivityNoExists, "can not find activity!");
        if (request.type == 1) {
        } else {
            response.info = DecorateChrisTreeService.instance.viewUserRankInfo(user.getId(), request.activityId, 100, conf.getGroupId(),conf.getRankScoreLimit());
        }
        return response;
    }

}
