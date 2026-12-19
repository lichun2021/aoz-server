package com.camelgames.doomsdayserver.rpc.impl;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.Lottery;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.cycle.ActivityRankRewardConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserCatchFishAct;
import com.camelgames.doomsdayserver.bean.activity.user.UserCatchFishHistoryAct;
import com.camelgames.doomsdayserver.catchfish.CatchFishRouter;
import com.camelgames.doomsdayserver.catchfish.RankTable;
import com.camelgames.doomsdayserver.configs.CatchFishActivityConf;
import com.camelgames.doomsdayserver.configs.CatchFishActivityConf.CatchFishAchieveConf;
import com.camelgames.doomsdayserver.configs.CatchFishActivityConf.CatchFishLevelConf;
import com.camelgames.doomsdayserver.configs.CatchFishActivityConf.FishConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityRankReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCCatchFishAchieveReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCCatchFishCatchGetReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCCatchFishDraw;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCCatchFishLevelReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCCatchFishQueryAchieve;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCCatchFishQueryCollection;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCCatchFishQueryInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCCatchFishQueryLevel;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCCatchFishQueryRank;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCCatchFishQueryStealRank;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCCatchFishRecordGuide;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCCatchFishRemTips;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCCatchFishStart;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCCatchFishSteal;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCCatchFishStealRecord;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCCatchFishSynInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewCatchFishAchieve;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewCatchFishRank;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewFishCollectionTab;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewFishInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewFishLevelReward;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.ActivityTipService;
import com.camelgames.doomsdayserver.service.CatchFishActivityService;
import com.camelgames.doomsdayserver.service.CatchFishHistoryService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.service.activity.common.CatchFishActivityManager;
import com.camelgames.doomsdayserver.service.items.ItemService;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.TreeSet;

@RPCAnnotation
public class CatchFishActivityHandler {
    @RPCMethodAnnotation
    public RPCCatchFishQueryInfo.Response queryInfo(RequestContext context, RPCCatchFishQueryInfo.Request request) {
        // 查询主界面
        UserInfo user = context.getUser();
        CatchFishActivityConf actConf = CatchFishActivityManager.instance.getCurrentActConf();
        Assertion.notNull(actConf, RPCErrorType.ErrorActivityEnded, "user %d catch fish act is end", user.getId());
        UserCatchFishAct userAct = CatchFishActivityService.instance.getUserCatchFishAct(user.getId(), actConf.getBase().getId());
        UserCatchFishHistoryAct userHistory = CatchFishHistoryService.instance.getUserCatchFishHistoryAct(user.getId());
        RPCCatchFishQueryInfo.Response response = new RPCCatchFishQueryInfo.Response();
        response.guide = userHistory == null ? 0 : userHistory.getFishCollectionMap().size();
        response.foodNum = actConf.getFoodNum();
        response.buySuperMap = userAct != null && userAct.getFishMapType() > 0;
        response.tipList = CatchFishActivityService.instance.tip(user, userAct, actConf);
        response.operationScoreList = actConf.getOperationScoreList();
        response.expCnt = actConf.getExpCnt();
        response.guide2 = userAct == null ? 0 : userAct.getPanelGuideState();
        response.scoreConf = actConf.showFishStarScore();
        response.autoCatchIntervalSec = actConf.getAutoCatchIntervalSec();
        response.autoCatchScore = actConf.getAutoCatchScore();
        CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
        return response;
    }
    
    @RPCMethodAnnotation
    public RPCCatchFishStart.Response start(RequestContext context, RPCCatchFishStart.Request request) {
        // 点'开始'按钮
        UserInfo user = context.getUser();
        CatchFishActivityConf actConf = CatchFishActivityManager.instance.getCurrentActConf();
        Assertion.notNull(actConf, RPCErrorType.ErrorActivityEnded, "user %d catch fish act is end", user.getId());
        UserCatchFishAct userAct = CatchFishActivityService.instance.getOrCreateUserCatchFishAct(user, actConf.getBase().getId());
        RPCCatchFishStart.Response response = new RPCCatchFishStart.Response();
        response.level = userAct.getCatchLevel();
        response.exp = userAct.getCatchExp();
        response.maxExp = actConf.showMaxExp(response.level);
        response.score = userAct.getScore();
        response.buySuperMap = userAct.getFishMapType() > 0;
        response.args = actConf.catch3StarFishTip(userAct);
        return response;
    }

    @RPCMethodAnnotation
    public RPCCatchFishDraw.Response draw(RequestContext context, RPCCatchFishDraw.Request request) {
        // 抽一次\抽十次,此协议检查鱼饵是否够数
        UserInfo user = context.getUser();
        CatchFishActivityConf actConf = CatchFishActivityManager.instance.getCurrentActConf();
        Assertion.notNull(actConf, RPCErrorType.ErrorActivityEnded, "user %d catch fish act is end", user.getId());
        int type = request.type;
        Assertion.isTrue(type == Lottery.NUM_1.id() || type == Lottery.NUM_10.id(), RPCErrorType.ErrorDataError,
                "user %d catchFishType %d error.", user.getId(), type);
        UserCatchFishAct userAct = CatchFishActivityService.instance.getUserCatchFishAct(user.getId(), actConf.getBase().getId());
        Assertion.notNull(userAct, RPCErrorType.ErrorDataError, "user %d UserCatchFishAct is null.", user.getId());
        CatchFishActivityService.instance.checkFishFoodCount(userAct, user.getId(), actConf, type);
        
        RPCCatchFishDraw.Response response = new RPCCatchFishDraw.Response();
        response.level = userAct.getCatchLevel();
        response.exp = userAct.getCatchExp();
        response.maxExp = actConf.showMaxExp(response.level);
        response.score = userAct.getScore();
        response.fishRange = actConf.randomFishRange();
        
        return response;
    }

    @RPCMethodAnnotation
    public RPCCatchFishCatchGetReward.Response catchGetReward(RequestContext context, RPCCatchFishCatchGetReward.Request request) {
        // 蓄力捕鱼
        UserInfo user = context.getUser();
        int type = request.type;
        Assertion.isTrue(type == Lottery.NUM_1.id() || type == Lottery.NUM_10.id(), RPCErrorType.ErrorDataError,
                "user %d catchFishType %d error.", user.getId(), type);
        CatchFishActivityConf actConf = CatchFishActivityManager.instance.getCurrentActConf();
        Assertion.notNull(actConf, RPCErrorType.ErrorActivityEnded, "user %d catch fish act is end", user.getId());
        // 按住蓄力按钮开始捕鱼
        int distance = request.distance;
        Assertion.isTrue(distance >= 0, RPCErrorType.ErrorDataError, "user %d distance %d.", user.getId(), distance);
        long aid = actConf.getBase().getId();
        UserCatchFishAct userAct = CatchFishActivityService.instance.getUserCatchFishAct(user.getId(), aid);
        Assertion.notNull(userAct, RPCErrorType.ErrorDataError, "user %d UserCatchFishAct is null.", user.getId());
        CatchFishActivityService.instance.checkFishFoodCount(userAct, user.getId(), actConf, type);

        // 游戏服捕鱼，先把结果发到中心服做记录（用于跨服偷鱼和排行榜），然后再把中心服的数据带回来去同步游戏服的数据
        Set<Integer> catchCntTotalSet = Sets.newTreeSet(userAct.getCatchCntTotalSet());
        Map<Integer, TreeSet<Integer>> logs = Maps.newHashMap();
        Map<Integer, Integer> fishIdMap = actConf.catchFish(type, distance, userAct, catchCntTotalSet, logs);
        CatchFishActivityService.instance.logCatchBefore(userAct, distance, type, fishIdMap, 0, logs);
        request.aid = aid;
        request.groupId = actConf.getGroupId();
        request.viewUserInfo = ViewService.instance.createViewCatchFishRank(user.getId());
        request.fishIdList = GameUtility.convertMapToIntList(fishIdMap);
        request.catchCntTotalList = Lists.newArrayList(catchCntTotalSet);
        CatchFishRouter.toMinServer(user.getId(), request, null);
        
        RPCCatchFishCatchGetReward.Response response = new RPCCatchFishCatchGetReward.Response();
        response.dropResp = true;
        return response;
    }
    
    @RPCMethodAnnotation
    public RPCCatchFishQueryStealRank.Response queryStealRank(RequestContext context, RPCCatchFishQueryStealRank.Request request) {
        UserInfo user = context.getUser();
        CatchFishActivityConf actConf = CatchFishActivityManager.instance.getCurrentActConf();
        Assertion.notNull(actConf, RPCErrorType.ErrorActivityEnded, "user %d catch fish act is end", user.getId());
        Assertion.isTrue(Time.nowInt() >= actConf.getOpenStealTime(), RPCErrorType.ErrorCatchFishStealOpenTime, "user %d steal not open.", user.getId());
        request.aid = actConf.getBase().getId();
        request.groupId = actConf.getGroupId();
        
        UserCatchFishAct userAct = CatchFishActivityService.instance.getOrCreateUserCatchFishAct(user, actConf.getBase().getId());
        if (userAct.resetDailyStealRefresh()) {
            CatchFishActivityService.instance.update(userAct);
        }
        if (!request.refresh && !userAct.getStealRankUserMap().isEmpty()) {
            request.stealIdList = Lists.newArrayList(userAct.getStealRankUserMap().keySet());
        }
        // 去中心服查一下本次偷鱼的列表
        CatchFishRouter.toMinServer(user.getId(), request, null);
        
        RPCCatchFishQueryStealRank.Response response = new RPCCatchFishQueryStealRank.Response();
        response.dropResp = true;
        return response;
    }

    @RPCMethodAnnotation
    public RPCCatchFishSteal.Response steal(RequestContext context, RPCCatchFishSteal.Request request) {
        // 偷鱼
        UserInfo user = context.getUser();
        Assertion.isTrue(user.getId() != request.stealUserId, RPCErrorType.ErrorDataError, "user %d steal self fish.", user.getId());
        CatchFishActivityConf actConf = CatchFishActivityManager.instance.getCurrentActConf();
        Assertion.notNull(actConf, RPCErrorType.ErrorActivityEnded, "user %d catch fish act is end", user.getId());
        Assertion.isTrue(Time.nowInt() >= actConf.getOpenStealTime(), RPCErrorType.ErrorCatchFishStealOpenTime, "user %d steal fish not open.", user.getId());
        Assertion.isTrue(ItemService.instance.getItemCount(user.getId(), GlobalType.itemCatchFishStealMap.id(), 0) > 0, RPCErrorType.ErrorDataError, "user %d steal-map is 0.", user.getId());
        UserCatchFishAct userAct = CatchFishActivityService.instance.getUserCatchFishAct(user.getId(), actConf.getBase().getId());
        if (userAct.resetDailyStealRefresh()) {
            CatchFishActivityService.instance.update(userAct);
        }
        Long state = userAct.getStealRankUserMap().get(request.stealUserId);
        Assertion.isTrue(state != null && state == 0L, RPCErrorType.ErrorDataError, "user %d cannot steal %d.", user.getId(), request.stealUserId);
        request.aid = actConf.getBase().getId();
        request.groupId = actConf.getGroupId();
        request.viewUserInfo = ViewService.instance.createViewCatchFishRank(user.getId());
        CatchFishRouter.toMinServer(user.getId(), request, null);
        
        RPCCatchFishSteal.Response response = new RPCCatchFishSteal.Response();
        response.dropResp = true;
        return response;
    }

    @RPCMethodAnnotation
    public RPCCatchFishQueryAchieve.Response queryAchieve(RequestContext context, RPCCatchFishQueryAchieve.Request request) {
        // 查询成就\奇遇界面
        UserInfo user = context.getUser();
        CatchFishActivityConf actConf = CatchFishActivityManager.instance.getCurrentActConf();
        Assertion.notNull(actConf, RPCErrorType.ErrorActivityEnded, "user %d catch fish act is end", user.getId());
        List<ViewCatchFishAchieve> achieveViewList = Lists.newArrayList();
        for(CatchFishAchieveConf conf : actConf.getAchConfMap().values()) {
            achieveViewList.add(conf.toView(actConf.getBase(), user.getLanguage(), actConf.getAchieveOrder(conf.getType())));
        }
        UserCatchFishAct userAct = CatchFishActivityService.instance.getUserCatchFishAct(user.getId(), actConf.getBase().getId());
        if (userAct != null) {
            Map<Integer, Integer> achieveMap = userAct.getAchieveMap();
            Set<Integer> rewardSet = userAct.getAchieveRewardSet();
            for (ViewCatchFishAchieve view : achieveViewList) {
                view.state = 0;
                Integer userCount = achieveMap.get(view.id);
                if (userCount == null) {
                    continue;
                }
                view.progress = userCount;
                if (userCount >= view.progressMax) {
                    view.state = 1;
                }
                if (rewardSet.contains(view.id)) {
                    view.state = 2;
                }
            }
        }
        RPCCatchFishQueryAchieve.Response response = new RPCCatchFishQueryAchieve.Response();
        response.achieveViewList = achieveViewList;
        return response;
    }

    @RPCMethodAnnotation
    public RPCCatchFishAchieveReward.Response achieveReward(RequestContext context, RPCCatchFishAchieveReward.Request request) {
        // 成就\奇遇领奖
        int id = request.id;
        UserInfo user = context.getUser();
        CatchFishActivityConf actConf = CatchFishActivityManager.instance.getCurrentActConf();
        Assertion.notNull(actConf, RPCErrorType.ErrorActivityEnded, "user %d catch fish act is end", user.getId());
        CatchFishAchieveConf achieveConf = actConf.getAchConfMap().get(id);
        Assertion.notNull(achieveConf, RPCErrorType.ErrorActivityEnded, "user %d CatchFishAchieveConf id %d error", user.getId(), id);
        UserCatchFishAct userAct = CatchFishActivityService.instance.getUserCatchFishAct(user.getId(), actConf.getBase().getId());
        Assertion.notNull(userAct, RPCErrorType.ErrorDataError, "user %d UserCatchFishAct is null", user.getId());
        Integer userCount = userAct.getAchieveMap().get(id);
        boolean canReward = userCount != null && userCount >= achieveConf.getCheckNum() && !userAct.getAchieveRewardSet().contains(id);
        Assertion.isTrue(canReward, RPCErrorType.ErrorActivityGotReward, "user %d can not take reward, id %d.", user.getId(), id);
        userAct.getAchieveRewardSet().add(id);
        CatchFishActivityService.instance.update(userAct);
        RewardService.getInstance().giveRewards(user, achieveConf.getRewardList());
        CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
        RPCCatchFishAchieveReward.Response response = new RPCCatchFishAchieveReward.Response();
        response.rewardList = achieveConf.getRewardList();
        return response;
    }

    @RPCMethodAnnotation
    public RPCCatchFishQueryCollection.Response queryCollection(RequestContext context, RPCCatchFishQueryCollection.Request request) {
        // 查询图鉴信息
        UserInfo user = context.getUser();
        CatchFishActivityConf actConf = CatchFishActivityManager.instance.getCurrentActConf();
        Assertion.notNull(actConf, RPCErrorType.ErrorActivityEnded, "user %d catch fish act is end", user.getId());
        UserCatchFishAct userAct = CatchFishActivityService.instance.getUserCatchFishAct(user.getId(), actConf.getBase().getId());
        Map<Integer, FishConf> fishConfMap = actConf.getFishConfMap();
        Assertion.notNull(userAct, RPCErrorType.ErrorDataError, "user %d UserCatchFishAct is null.", user.getId());
        List<ViewFishInfo> viewList = Lists.newArrayList();
        UserCatchFishHistoryAct userHistoryAct = CatchFishHistoryService.instance.getUserCatchFishHistoryAct(user.getId());
        Map<Integer, Integer> userCollectionMap = userAct.getFishCollectionMap();
        // 已收集的数量
        Map<Integer, Integer> starCountMap = Maps.newHashMap();
        for (Entry<Integer, FishConf> conf : fishConfMap.entrySet()) {
            ViewFishInfo view = conf.getValue().toView();
            viewList.add(view);
            Integer userCount = userCollectionMap.get(conf.getKey());
            if (userCount == null) {
                if (userHistoryAct != null && userHistoryAct.getFishCollectionMap().containsKey(view.gid)) {
                    view.isOld = true;
                }
                continue;
            }
            if (userAct.getTipList().contains(view.gid)) {
                view.isNew = true;
            }
            view.count = userCount;
            if (!com.camelgames.doomsdayserver.gameplay13885.Phase2SocialAndCityService.instance.hasClaimedFishStarReward(user.getId(), view.id)) {
                view.starRewardTip = Integer.valueOf(1);
            } else {
                view.starRewardTip = Integer.valueOf(0);
            }
            Integer starCount = starCountMap.get(view.star);
            starCountMap.put(view.star, starCount == null ? 1 : ++starCount);
        }
        // 星级,已收集数量,总数,...
        List<ViewFishCollectionTab> viewStarCountList = Lists.newArrayList();
        for (Entry<Integer, List<FishConf>> star : actConf.getFishStarConfMap().entrySet()) {
            ViewFishCollectionTab view = new ViewFishCollectionTab();
            Integer starCnt = starCountMap.get(star.getKey());
            view.star = star.getKey();
            view.count = starCnt == null ? 0 : starCnt;
            view.total = star.getValue().size();
            viewStarCountList.add(view);
        }
        RPCCatchFishQueryCollection.Response response = new RPCCatchFishQueryCollection.Response();
        response.fishInfoList = viewList;
        response.viewStarCountList = viewStarCountList;
        response.starAchRewards = com.camelgames.doomsdayserver.gameplay13885.Phase2SocialAndCityService.instance.getFishStarAchListForCollection(user.getId());
        response.totalStars = Integer.valueOf(com.camelgames.doomsdayserver.gameplay13885.Phase2SocialAndCityService.instance.computeUserFishTotalStars(user.getId()));
        int maxS = 0;
        for (FishConf fc : fishConfMap.values()) {
            maxS += Math.max(1, fc.getStar());
        }
        response.maxStars = Integer.valueOf(Math.max(120, maxS));
        response.rankMinStars = Integer.valueOf(5);
        return response;
    }

    @RPCMethodAnnotation
    public RPCCatchFishQueryLevel.Response queryLevel(RequestContext context, RPCCatchFishQueryLevel.Request request) {
        // 查询捕鱼等级及奖励列表界面
        UserInfo user = context.getUser();
        CatchFishActivityConf actConf = CatchFishActivityManager.instance.getCurrentActConf();
        Assertion.notNull(actConf, RPCErrorType.ErrorActivityEnded, "user %d catch fish act is end", user.getId());
        UserCatchFishAct userAct = CatchFishActivityService.instance.getUserCatchFishAct(user.getId(), actConf.getBase().getId());
        Assertion.notNull(userAct, RPCErrorType.ErrorDataError, "user %d UserCatchFishAct is null.", user.getId());
        Set<Integer> newTipsSet = actConf.getNewTipsSet();
        Set<Integer> finishNewTips = userAct.getFinishNewTips();
        Map<Integer, Integer> userRewardStateMap = userAct.getCatchLevelRewardMap();
        List<ViewFishLevelReward> viewFishLevelRewardList = Lists.newArrayList();
        for (CatchFishLevelConf levelConf : actConf.getLevelConfMap().values()) {
            if (levelConf.getRewardList() == null || levelConf.getRewardList().isEmpty()) {
                continue;
            }
            ViewFishLevelReward view = levelConf.toView();
            if (actConf.isShowNewTip() && newTipsSet.contains(levelConf.getLevel())) {
                view.isNew = !finishNewTips.contains(levelConf.getLevel());
            } else {
                view.isNew = false;
            }
            view.exp = null; // 此界面不需要这个字段
            viewFishLevelRewardList.add(view);
            Integer state = userRewardStateMap.get(levelConf.getLevel());
            if (state == null) {
                continue;
            }
            view.state = state;
        }
        RPCCatchFishQueryLevel.Response response = new RPCCatchFishQueryLevel.Response();
        response.level = userAct.getCatchLevel();
        response.exp = userAct.getCatchExp();
        response.maxExp = actConf.showMaxExp(response.level);
        response.levelRewardList = viewFishLevelRewardList;
        return response;
    }

    @RPCMethodAnnotation
    public RPCCatchFishLevelReward.Response levelReward(RequestContext context, RPCCatchFishLevelReward.Request request) {
        // 领取捕鱼等级的奖励
        UserInfo user = context.getUser();
        CatchFishActivityConf actConf = CatchFishActivityManager.instance.getCurrentActConf();
        Assertion.notNull(actConf, RPCErrorType.ErrorActivityEnded, "user %d catch fish act is end", user.getId());
        CatchFishLevelConf levelConf = actConf.getLevelConfMap().get(request.level);
        Assertion.notNull(levelConf.getRewardList(), RPCErrorType.ErrorDataError, "user %d error level %d CatchFishLevelConf.RewardList is null.", user.getId(), request.level);
        UserCatchFishAct userAct = CatchFishActivityService.instance.getUserCatchFishAct(user.getId(), actConf.getBase().getId());
        Assertion.notNull(userAct, RPCErrorType.ErrorDataError, "user %d UserCatchFishAct is null.", user.getId());
        Assertion.isTrue(userAct.getCatchLevel() >= levelConf.getLevel(), RPCErrorType.ErrorDataError,
                "user %d level %d, need level %d.", user.getId(), userAct.getCatchLevel(), levelConf.getLevel());
        Map<Integer, Integer> userRewardStateMap = userAct.getCatchLevelRewardMap();
        // 0或null:不可领奖,1:可领奖,2:已领奖
        Integer state = userRewardStateMap.get(request.level);
        Assertion.isTrue(state != null && state == 1, RPCErrorType.ErrorActivityGotReward, "user %d state %d.", user.getId(), state);
        userRewardStateMap.put(request.level, 2);
        CatchFishActivityService.instance.update(userAct);
        RewardService.getInstance().giveRewards(user, levelConf.getRewardList(), true);
        CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
        RPCCatchFishLevelReward.Response response = new RPCCatchFishLevelReward.Response();
        response.rewardList = levelConf.getRewardList();
        return response;
    }
    
    @RPCMethodAnnotation
    public RPCCatchFishQueryRank.Response queryRank(RequestContext context, RPCCatchFishQueryRank.Request request) {
        UserInfo user = context.getUser();
        CatchFishActivityConf actConf = CatchFishActivityManager.instance.getCurrentActConf();
        Assertion.notNull(actConf, RPCErrorType.ErrorActivityEnded, "user %d catch fish act is end", user.getId());
        RankTable<ViewCatchFishRank> rankTable = CatchFishActivityService.instance.queryRank(user, actConf);
        ViewCatchFishRank myRankView = null;
        for (ViewCatchFishRank rankView : rankTable.getCrossRankList()) {
            if (rankView.userId == user.getId()) {
                myRankView = rankView;
            }
        }
        List<ActivityRankReward> rewardList = Lists.newArrayList();
        for (ActivityRankRewardConf r : actConf.getRankRewardConfList()) {
            rewardList.add(r.toMessage());
        }
        UserCatchFishAct userAct = CatchFishActivityService.instance.getUserCatchFishAct(user.getId(), actConf.getBase().getId());
        RPCCatchFishQueryRank.Response response = new RPCCatchFishQueryRank.Response();
        response.crossRanks = rankTable.getCrossRankList();
        response.selfCrossRank = myRankView;
        response.score = userAct == null ? 0 : userAct.getScore();
        response.scoreLimit = actConf.getRankScoreLimit();
        response.rewardList = rewardList;
        response.stealFishOpenTime = Math.max(0, actConf.getOpenStealTime() - Time.nowInt());
        return response;
    }
    
    @RPCMethodAnnotation
    public RPCCatchFishStealRecord.Response queryStealRecord(RequestContext context, RPCCatchFishStealRecord.Request request) {
        UserInfo user = context.getUser();
        CatchFishActivityConf actConf = CatchFishActivityManager.instance.getCurrentActConf();
        Assertion.notNull(actConf, RPCErrorType.ErrorActivityEnded, "user %d catch fish act is end", user.getId());
        RPCCatchFishStealRecord.Response response = new RPCCatchFishStealRecord.Response();
        response.recordList = CatchFishActivityService.instance.stealRecordList(user.getId(), actConf.getBase().getId());
        return response;
    }
    
    @RPCMethodAnnotation
    public void remTips(RequestContext context, RPCCatchFishRemTips.Request request) {
        UserInfo user = context.getUser();
        CatchFishActivityConf actConf = CatchFishActivityManager.instance.getCurrentActConf();
        Assertion.notNull(actConf, RPCErrorType.ErrorActivityEnded, "user %d catch fish act is end.", user.getId());
        long aid = actConf.id();
        UserCatchFishAct userAct = CatchFishActivityService.instance.getUserCatchFishAct(user.getId(), aid);
        Assertion.notNull(userAct, RPCErrorType.ErrorActivityEnded, "user %d aid %d UserCatchFishAct is null.", user.getId(), aid);
        userAct.getTipList().removeAll(request.gidList);
        CatchFishActivityService.instance.update(userAct);
        CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
    }
    
    @RPCMethodAnnotation(auth = false)
    public void synInfo(RequestContext context, RPCCatchFishSynInfo.Request request) {
        // 扣除被偷的玩家的积分
        //WorldUserManager.getInstance().getUserWrite(userId);
        UserCatchFishAct userAct = CatchFishActivityService.instance.getUserCatchFishAct(request.userId, request.aid);
        if (userAct == null) {
            return;
        }
        userAct.setScore(request.score);
        userAct.setScoreTime(Time.nowLong());
        CatchFishActivityService.instance.update(userAct);
        CatchFishActivityService.instance.recordSteal(request.response);
        CatchFishActivityService.instance.logStolen(userAct, request.response.addScore);
    }

    @RPCMethodAnnotation
    public void recordGuide(RequestContext context, RPCCatchFishRecordGuide.Request request) {
        UserInfo user = context.getUser();
        int guide = request.guide;
        Assertion.isTrue(guide > 0, RPCErrorType.ErrorDataError, "user %d invalid catch-fish guide type %d.", user.getId(), guide);
        CatchFishActivityConf actConf = CatchFishActivityManager.instance.getCurrentActConf();
        Assertion.notNull(actConf, RPCErrorType.ErrorActivityEnded, "user %d catch fish act is end.", user.getId());
        long aid = actConf.id();
        UserCatchFishAct userAct = CatchFishActivityService.instance.getUserCatchFishAct(user.getId(), aid);
        Assertion.notNull(userAct, RPCErrorType.ErrorActivityEnded, "user %d aid %d UserCatchFishAct is null.", user.getId(), aid);
        userAct.setGuideState(guide, 1);
        CatchFishActivityService.instance.update(userAct);
    }
    
}
