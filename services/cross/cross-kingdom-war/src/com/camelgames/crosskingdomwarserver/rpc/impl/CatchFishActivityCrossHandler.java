package com.camelgames.crosskingdomwarserver.rpc.impl;

import java.util.List;
import java.util.Map;

import com.camelgames.Assertion;
import com.camelgames.crosskingdomwarserver.activity.CatchFishActivityCrossManager;
import com.camelgames.crosskingdomwarserver.rpc.RPCAnnotation;
import com.camelgames.crosskingdomwarserver.rpc.RPCMethodAnnotation;
import com.camelgames.crosskingdomwarserver.rpc.RequestContext;
import com.camelgames.crosskingdomwarserver.service.CatchFishActivityCrossService;
import com.camelgames.crosskingdomwarserver.service.LoggerService;
import com.camelgames.crosskingdomwarserver.world.WorldCatchFishManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.CatchFishActivityConf;
import com.camelgames.doomsdayserver.cross.bean.CatchFishCrossUserInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCCatchFishCatchGetReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCCatchFishChUserInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCCatchFishPrintRankCache;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCCatchFishQueryStealRank;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCCatchFishSteal;
import com.camelgames.doomsdayserver.service.rank.RankUnit;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

@RPCAnnotation
public class CatchFishActivityCrossHandler {
    
    @RPCMethodAnnotation
    public RPCCatchFishCatchGetReward.Response catchFish(RequestContext context, RPCCatchFishCatchGetReward.Request request) {
        if (request.test) {
            // 游戏服批量插入数据等待时间
            try {
                Thread.sleep(1000L);
            } catch (InterruptedException e) {
                LoggerService.debug("catchFish wait game insert data error.", e);
            }
        }
        long now = Time.nowLong();
        // Game服抽到的结果先在此更新，然后传回Game去更新
        CatchFishActivityConf actConf = CatchFishActivityCrossManager.instance.getActConfById(request.aid);
        Assertion.isTrue(actConf.timeIsInActivity(Time.nowInt()), RPCErrorType.ErrorActivityEnded, "user %d activity id %d Activity end.", request.userId, request.aid);
        Map<Integer, Integer> fishIdMap = GameUtility.convertIntListToMap(request.fishIdList);
        int score = actConf.calcCatchFishScore(fishIdMap);
        WorldCatchFishManager.instance.getWorldCatchFishWrite(request.userId);
        CatchFishCrossUserInfo userInfo = CatchFishActivityCrossService.instance.getOrCreateFishCrossUserInfo(request.aid, request.userId, request.groupId, request.fromServerId);
        //if (userInfo.getCatchFishCount() != request.count) {
        //    LoggerService.debug("user {} catchFishCount {} not match with (GameServer)count {}.", request.userId, userInfo.getCatchFishCount(), request.count);
        //}
        userInfo.addFish(fishIdMap);
        userInfo.addScore(score);
        userInfo.setUpdateTime(now);
        userInfo.setCatchFishCount(userInfo.getCatchFishCount() + request.type);
        userInfo.setAllianceShortName(request.viewUserInfo.allianceShortName);
        userInfo.setAllianceName(request.viewUserInfo.allianceName);
        userInfo.setUserName(request.viewUserInfo.name);
        userInfo.setIcon(request.viewUserInfo.icon);
        userInfo.setIconBox(request.viewUserInfo.iconBox);
        userInfo.setCustomIcon(request.viewUserInfo.customIcon);
        CatchFishActivityCrossService.instance.update(userInfo);
        CatchFishActivityCrossService.instance.updateRankCache(request.aid, request.groupId, request.userId, userInfo.getScore(), now, userInfo.getStolenTimes());
        RPCCatchFishCatchGetReward.Response response = new RPCCatchFishCatchGetReward.Response();
        response.score = userInfo.getScore();
        response.totalFishList = GameUtility.convertMapToIntList(userInfo.getFishMap());
        response.request = request;
        // 在此服进行钓鱼操作
        return response;
    }
    
    @RPCMethodAnnotation
    public RPCCatchFishQueryStealRank.Response queryStealRank(RequestContext context, RPCCatchFishQueryStealRank.Request request) {
        // 在中心服查一下本次偷鱼的目标玩家
        RPCCatchFishQueryStealRank.Response response = new RPCCatchFishQueryStealRank.Response();
        response.request = request;
        CatchFishActivityConf actConf = CatchFishActivityCrossManager.instance.getActConfById(request.aid);
        if (!request.refresh && request.stealIdList != null && !request.stealIdList.isEmpty()) {
            // 游戏服不刷新偷鱼榜单界面.非首次打开，需更新一下榜单上玩家的信息
            response.stealUserIdList = CatchFishActivityCrossService.instance.updateStealRankState(request.refresh, actConf, request.groupId, request.stealIdList);
            return response;
        }
        List<RankUnit> queryUserIdList = CatchFishActivityCrossService.instance.queryStealRank(actConf, request.groupId, request.userId);
        response.stealUserIdList = CatchFishActivityCrossService.instance.stealRankInfo(actConf, queryUserIdList, false);
        return response;
    }

    @RPCMethodAnnotation
    public RPCCatchFishSteal.Response steal(RequestContext context, RPCCatchFishSteal.Request request) {
        long now = Time.nowLong();
        // 偷鱼，将结果返回给游戏服
        CatchFishActivityConf actConf = CatchFishActivityCrossManager.instance.getActConfById(request.aid);
        long aid = actConf.getBase().getId();
        long stealUserId = request.stealUserId;
        CatchFishActivityCrossService service = CatchFishActivityCrossService.instance;
        WorldCatchFishManager.instance.lockCatchFishUsers(request.userId, request.stealUserId);
        CatchFishCrossUserInfo userInfo = service.getOrCreateFishCrossUserInfo(aid, request.userId, request.groupId, request.fromServerId);
        Assertion.isTrue(userInfo != null, RPCErrorType.ErrorDataError,
                "aid %d user %d CatchFishCrossUserInfo is null.", aid, request.userId);
        CatchFishCrossUserInfo stealUserInfo = service.getCatchFishCrossUserInfo(aid, stealUserId);
        Assertion.isTrue(stealUserInfo != null && stealUserInfo.getScore() > 0, RPCErrorType.ErrorDataError,
                "aid %d user %d target-user %d score is 0, can be stolen.", aid, request.userId, stealUserId);
        Map<Integer, Integer> fishMap = service.stealFish(actConf, request.userId, stealUserId);
        int addScore = actConf.calcCatchFishScore(fishMap);
        // 更新玩家数据
        int stealScore = stealUserInfo.addScore(-addScore);
        stealUserInfo.setUpdateTime(now);
        stealUserInfo.setStolenTimes(stealUserInfo.getStolenTimes() + 1);
        service.update(stealUserInfo);
        userInfo.addScore(stealScore);
        userInfo.setUpdateTime(now);
        userInfo.addStealFish(fishMap);
        userInfo.setAllianceShortName(request.viewUserInfo.allianceShortName);
        userInfo.setAllianceName(request.viewUserInfo.allianceName);
        userInfo.setUserName(request.viewUserInfo.name);
        userInfo.setIcon(request.viewUserInfo.icon);
        userInfo.setIconBox(request.viewUserInfo.iconBox);
        userInfo.setCustomIcon(request.viewUserInfo.customIcon);
        service.update(userInfo);
        // 更新排行榜
        service.updateRankCache(aid, request.groupId, request.userId, userInfo.getScore(), now, userInfo.getStolenTimes());
        service.updateRankCache(aid, request.groupId, stealUserId, stealUserInfo.getScore(), now, stealUserInfo.getStolenTimes());
        
        RPCCatchFishSteal.Response response = new RPCCatchFishSteal.Response();
        response.fishIdCountList = GameUtility.convertMapToIntList(fishMap);
        response.addScore = stealScore;
        // 游戏服需计算成就、同步所有的图鉴、同步总积分
        response.fishList = GameUtility.convertMapToIntList(userInfo.getFishStealMap());
        response.score = userInfo.getScore();
        response.stealUserScore = stealUserInfo.getScore();
        response.request = request;
        return response;
    }

    @RPCMethodAnnotation
    public void printRankCatchTest(RequestContext context, RPCCatchFishPrintRankCache.Request request) {
        CatchFishActivityCrossService.instance.testPrintRankCache(request.aid, request.group, request.topN);
    }

    @RPCMethodAnnotation
    public void chUserInfo(RequestContext context, RPCCatchFishChUserInfo.Request request) {
        long aid = request.aid;
        int stolen = request.stolenTimes;
        CatchFishActivityConf actConf = CatchFishActivityCrossManager.instance.getActConfById(aid);
        if (actConf == null) {
            LoggerService.debug("aid {} actConf is null.", aid);
            return;
        }
        List<Long> ids = Lists.newArrayList();
        Long userId = request.userId;
        if (userId != null && userId > 0) {
            ids.add(userId);
        } else {
            ids.addAll(request.userIds);
        }
        if (ids.isEmpty()) {
            LoggerService.debug("chUserInfo userIds is empty.");
            return;
        }
        for (Long id : ids) {
            long now = Time.nowLong();
            CatchFishCrossUserInfo userInfo = CatchFishActivityCrossService.instance.getCatchFishCrossUserInfo(aid, id);
            if (userInfo == null) {
                LoggerService.debug("user {} CatchFishCrossUserInfo is null.", id);
                continue;
            }
            userInfo.addScore(request.score);
            if (stolen >= 0) {
                userInfo.setStolenTimes(stolen);
            }
            userInfo.setUpdateTime(now);
            CatchFishActivityCrossService.instance.update(userInfo);
            CatchFishActivityCrossService.instance.updateRankCache(request.aid, request.group, id, userInfo.getScore(), now, userInfo.getStolenTimes());
        }
    }
}
