package com.camelgames.doomsdayserver.rpc.impl;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.common.AllianceBountyActivityConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserAllianceBountyActivity;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCAllianceBountyActivity;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCAllianceBountyGuide;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCAllianceBountyMatchGroup;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCAllianceBountyMemberContribution;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCAllianceBountyMissionBoard;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCAllianceBountyProcessMission;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCAllianceBountyPurchaseBounty;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCAllianceBountyPurchaseMission;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCAllianceBountyRefreshBountyBoard;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCAllianceBountyShowReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCAllianceBountyTakeAllReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCAllianceBountyTakeReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCAllianceBountyThumbUp;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCAllianceBountyUserCrossRank;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.AllianceBountyActivityService;
import com.camelgames.doomsdayserver.service.activity.common.AllianceBountyActivityManager;
import com.camelgames.doomsdayserver.utils.StringUtil;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.rpc.RPCErrorType;

@RPCAnnotation
public class AllianceBountyHandler {
    
    // 活动主界面
    @RPCMethodAnnotation
    public RPCAllianceBountyActivity.Response alianceBountyActivity(RequestContext context, RPCAllianceBountyActivity.Request request) {
        AllianceBountyActivityConf conf = AllianceBountyActivityManager.instance.getCurrentViewConf();
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "alliance bounty activity ended.");
        
        RPCAllianceBountyActivity.Response response = new RPCAllianceBountyActivity.Response();
        if (conf.duringPreview()) {
            response.minMembers = conf.getAllianceMinMembers();
            response.timeToStart = conf.getTimeToStart();
            response.rewards = conf.getUserCrossRankConfs();
            response.activeDays = conf.getActiveUserTime();
            response.activeUsers = conf.getActiveUserCount();
            response.theme = conf.getBase().getTheme();
            return response;
        }
        else {
            long userId = context.getUser().getId();
            WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
            Assertion.notNull(user, RPCErrorType.ErrorDataError, "no such user, userId="+userId);
            long allianceId = user.getAllianceId();
            WorldAlliance alliance = WorldAllianceManager.getInstance().getAllianceRead(allianceId);
            UserAllianceBountyActivity userEntry = AllianceBountyActivityService.instance.findOrCreateUserAllianceBountyActivity(userId, allianceId, conf);
            response.boundStatus = userEntry.getAllianceBoundStatus();
            response.matchStatus = AllianceBountyActivityService.instance.getAllianceMatchStatus(userEntry.getAllianceId(), conf);
            response.rewards = conf.getUserCrossRankConfs();
            response.minGroupRank = conf.getCrossRankLimit();
            response.minBounty = conf.getCrossRankMinBounty();
            response.minMembers = conf.getAllianceMinMembers();
            response.matchAllianceNumber = conf.getMatchAllianceNumber();
            response.activeDays = conf.getActiveUserTime();
            response.activeUsers = conf.getActiveUserCount();
            response.rewardTips = AllianceBountyActivityManager.instance.getRewardTips(userEntry, conf);
            response.guided = userEntry.isGuided();
            response.isCurrentMission = userEntry.getCurrentStatus() == GameEnums.AllianceBountyMissionStatus.accepted.id();
            response.count = AllianceBountyActivityManager.instance.checkAndGetMissionRemainCount(userEntry, conf);
            response.theme = conf.getBase().getTheme();
            if (allianceId != userEntry.getAllianceId() && userEntry.getAllianceId() != 0) { // 中途退盟后，仍然展示活动所绑定联盟的联盟名
                WorldAlliance boundAlliance = WorldAllianceManager.getInstance().getAllianceRead(userEntry.getAllianceId());
                response.allianceName = boundAlliance.getName();
                response.allianceShortName = boundAlliance.getShortName();
            }
            else { // 活动开始时就没有绑定联盟，或者现联盟就是绑定的联盟
                response.allianceName = userEntry.getAllianceId() == 0 ? "" : alliance.getName();
                response.allianceShortName = userEntry.getAllianceId() == 0 ? "" : alliance.getShortName();
            }
            return response;
        }
    }
    
    private void checkUserBoundingAlliance(UserAllianceBountyActivity userEntry, WorldUser user, AllianceBountyActivityConf conf) {
        long activityId = conf.getBase().getId();
        Assertion.isTrue(userEntry.getAllianceId() != 0, RPCErrorType.ErrorAllianceBountyActivityNotJoin, "user %d not join bounty activity %d", user.getId(), activityId);
        int matchStatus = AllianceBountyActivityService.instance.getAllianceMatchStatus(userEntry.getAllianceId(), conf);
        Assertion.isTrue(matchStatus != GameEnums.AllianceBountyMatchStatus.failed.id(), RPCErrorType.ErrorAllianceBountyActivityNotJoin, 
                "user %d alliance %d not join bounty activity %d", user.getId(), userEntry.getAllianceId(), activityId);
    }
    
    // 联盟匹配竞争
    @RPCMethodAnnotation
    public RPCAllianceBountyMatchGroup.Response allianceBountyMatchGroup(RequestContext context, RPCAllianceBountyMatchGroup.Request request) {
        AllianceBountyActivityConf conf = AllianceBountyActivityManager.instance.getCurrentViewConf();
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "alliance bounty activity ended.");
        
        long userId = context.getUser().getId();
        WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
        Assertion.notNull(user, RPCErrorType.ErrorDataError, "no such user, userId="+userId);
        UserAllianceBountyActivity userEntry = AllianceBountyActivityService.instance.findOrCreateUserAllianceBountyActivity(userId, user.getAllianceId(), conf);
        
        checkUserBoundingAlliance(userEntry, user, conf);
        
        RPCAllianceBountyMatchGroup.Response response = new RPCAllianceBountyMatchGroup.Response();
        AllianceBountyActivityManager.instance.getAllianceBountyAlliance(userEntry, conf, response);
        return response;
    }
    
    // 本盟成员贡献榜
    @RPCMethodAnnotation
    public RPCAllianceBountyMemberContribution.Response allianceMemberContribution(RequestContext context, RPCAllianceBountyMemberContribution.Request request) {
        AllianceBountyActivityConf conf = AllianceBountyActivityManager.instance.getCurrentViewConf();
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "alliance bounty activity ended.");
        
        long userId = context.getUser().getId();
        WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
        Assertion.notNull(user, RPCErrorType.ErrorDataError, "no such user, userId="+userId);
        
        RPCAllianceBountyMemberContribution.Response response = new RPCAllianceBountyMemberContribution.Response();
        AllianceBountyActivityManager.instance.getAllianceBountyMemberContribution(user, conf, request.allianceId, response);
        return response;
    }
    
    // 成员贡献榜点赞
    @RPCMethodAnnotation
    public RPCAllianceBountyThumbUp.Response thumbUpUser(RequestContext context, RPCAllianceBountyThumbUp.Request request) {
        AllianceBountyActivityConf conf = AllianceBountyActivityManager.instance.getCurrentViewConf();
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "alliance bounty activity ended.");
        Assertion.notNull(request.thumbToUserId, RPCErrorType.ErrorDataError, "thumbUpUser thumbToUserId == null");
        
        long userId = context.getUser().getId();
        WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
        Assertion.notNull(user, RPCErrorType.ErrorDataError, "no such user, userId="+userId);
        
        RPCAllianceBountyThumbUp.Response response = new RPCAllianceBountyThumbUp.Response();
        AllianceBountyActivityManager.instance.thumbUpUser(conf.getBase().getId(), userId, request.thumbToUserId, response);
        return response;
    }
    
    // 赏金任务
    @RPCMethodAnnotation
    public RPCAllianceBountyMissionBoard.Response allianceBountyShowMission(RequestContext context, RPCAllianceBountyMissionBoard.Request request) {
        AllianceBountyActivityConf conf = AllianceBountyActivityManager.instance.getCurrentViewConf();
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "alliance bounty activity ended.");
        
        RPCAllianceBountyMissionBoard.Response response = new RPCAllianceBountyMissionBoard.Response();
        long userId = context.getUser().getId();
        WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
        Assertion.notNull(user, RPCErrorType.ErrorDataError, "no such user, userId="+userId);
        UserAllianceBountyActivity userEntry = AllianceBountyActivityService.instance.findOrCreateUserAllianceBountyActivity(userId, user.getAllianceId(), conf);
        
        checkUserBoundingAlliance(userEntry, user, conf);
        
        response.bounty = userEntry.getBountyTotal();
        response.count = AllianceBountyActivityManager.instance.checkAndGetMissionRemainCount(userEntry, conf);
        response.buyMissionCount = userEntry.getBuyMissionCount();
        response.BuyMissionUpperBound = conf.getDailyMissionPay();
        response.buyMissionCostMojo = conf.getBuyMissionCost(userEntry.getBuyMissionCount() + 1);
        response.nextRefreshInterval = AllianceBountyActivityManager.instance.getNextRefreshInterval(userEntry, conf);
        response.refreshBoardCount = userEntry.getRefreshMissionCount();
        response.refreshBoardCostMojo = conf.getRefreshBoardCost(userEntry.getRefreshMissionCount() + 1);
        response.autoRefresh = conf.getBountyBoardRefreshInterval();
        response.missions = AllianceBountyActivityManager.instance.getCurrentMissionBoard(userEntry, conf, user.getLanguage());
        return response;
    }
    
    // 跨服个人榜
    @RPCMethodAnnotation
    public RPCAllianceBountyUserCrossRank.Response allianceBountyUserCrossRank(RequestContext context, RPCAllianceBountyUserCrossRank.Request request) {
        AllianceBountyActivityConf conf = AllianceBountyActivityManager.instance.getCurrentViewConf();
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "alliance bounty activity ended.");
        
        RPCAllianceBountyUserCrossRank.Response response = AllianceBountyActivityService.instance.getCrossRank(context.getUser(), request.activityId);
        return response;
    }
    
    // 个人里程碑奖励
    @RPCMethodAnnotation
    public RPCAllianceBountyShowReward.Response allianceBountyShowReward(RequestContext context, RPCAllianceBountyShowReward.Request request) {
        AllianceBountyActivityConf conf = AllianceBountyActivityManager.instance.getCurrentViewConf();
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "alliance bounty activity ended.");
        
        RPCAllianceBountyShowReward.Response response = new RPCAllianceBountyShowReward.Response();
        long userId = context.getUser().getId();
        WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
        Assertion.notNull(user, RPCErrorType.ErrorDataError, "no such user, userId="+userId);
        UserAllianceBountyActivity userEntry = AllianceBountyActivityService.instance.findOrCreateUserAllianceBountyActivity(userId, user.getAllianceId(), conf);
        AllianceBountyActivityManager.instance.getPersonalMilestone(userEntry, conf, response);
        return response;
    }
    
    // 领取奖励
    @RPCMethodAnnotation
    public RPCAllianceBountyTakeReward.Response takeReward(RequestContext context, RPCAllianceBountyTakeReward.Request request) {
        AllianceBountyActivityConf conf = AllianceBountyActivityManager.instance.getCurrentConf();
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "alliance bounty activity ended.");
        Assertion.isTrue(conf.isValid(), RPCErrorType.ErrorActivityEnded, "alliance bounty activity ended."); // 活动结束后，未领的奖励将通过邮件发送
        
        RPCAllianceBountyTakeReward.Response response = new RPCAllianceBountyTakeReward.Response();
        long userId = context.getUser().getId();
        WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
        Assertion.notNull(user, RPCErrorType.ErrorDataError, "no such user, userId="+userId);
        UserAllianceBountyActivity userEntry = AllianceBountyActivityService.instance.findOrCreateUserAllianceBountyActivity(userId, user.getAllianceId(), conf);
        AllianceBountyActivityManager.instance.takeReward(context.getUser(), userEntry, conf, request.isPaidReward, request.level, response);
        return response;
    }

    @RPCMethodAnnotation
    public RPCAllianceBountyTakeAllReward.Response takeAllReward(RequestContext context, RPCAllianceBountyTakeAllReward.Request request) {
        UserInfo user = context.getUser();
        AllianceBountyActivityConf conf = AllianceBountyActivityManager.instance.getCurrentConf();
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "user %d alliance bounty activity ended.", user.getId());
        Assertion.isTrue(conf.isValid(), RPCErrorType.ErrorActivityEnded, "user %d alliance bounty activity ended.", user.getId());
        UserAllianceBountyActivity userEntry = AllianceBountyActivityService.instance.findOrCreateUserAllianceBountyActivity(user.getId(), user.getAllianceId(), conf);
        RPCAllianceBountyTakeAllReward.Response response = new RPCAllianceBountyTakeAllReward.Response();
        AllianceBountyActivityManager.instance.takeAllReward(user, userEntry, conf, response);
        return response;
    }

    // 对任务的 接取/放弃/逾期确认/完成领奖 
    @RPCMethodAnnotation
    public RPCAllianceBountyProcessMission.Response processMission(RequestContext context, RPCAllianceBountyProcessMission.Request request) {
        AllianceBountyActivityConf conf = AllianceBountyActivityManager.instance.getCurrentConf();
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "alliance bounty activity ended.");
        
        long userId = context.getUser().getId();
        WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
        Assertion.notNull(user, RPCErrorType.ErrorDataError, "no such user, userId="+userId);
        UserAllianceBountyActivity userEntry = AllianceBountyActivityService.instance.findOrCreateUserAllianceBountyActivity(userId, user.getAllianceId(), conf);
        
        RPCAllianceBountyProcessMission.Response response = new RPCAllianceBountyProcessMission.Response();
        Assertion.isTrue(!StringUtil.isNullOrTrimEmpty(request.taskId), RPCErrorType.ErrorDataError, "AllianceBountyHandler processMission taskId == null");
        Assertion.notNull(request.processType, RPCErrorType.ErrorDataError, "AllianceBountyHandler processMission processType == null");
        AllianceBountyActivityManager.instance.processMissionStatus(userEntry, conf, request.taskId, request.processType, response, user.getLanguage());
        return response;
    }
    
    // 刷新赏金榜任务
    @RPCMethodAnnotation
    public RPCAllianceBountyRefreshBountyBoard.Response refreshUserBountyBoard(RequestContext context, RPCAllianceBountyRefreshBountyBoard.Request request) {
        AllianceBountyActivityConf conf = AllianceBountyActivityManager.instance.getCurrentViewConf();
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "alliance bounty activity ended.");
        Assertion.isTrue(conf.isValid(), RPCErrorType.ErrorActivityEnded, "alliance bounty activity ended.");
        
        long userId = context.getUser().getId();
        WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
        Assertion.notNull(user, RPCErrorType.ErrorDataError, "no such user, userId="+userId);
        UserAllianceBountyActivity userEntry = AllianceBountyActivityService.instance.findOrCreateUserAllianceBountyActivity(userId, user.getAllianceId(), conf);
        
        RPCAllianceBountyRefreshBountyBoard.Response response = new RPCAllianceBountyRefreshBountyBoard.Response();
        response.missions = AllianceBountyActivityManager.instance.refreshMissionBoard(context.getUser(), userEntry, conf, request.paidMojo); 
        response.nextRefreshInterval = AllianceBountyActivityManager.instance.getNextRefreshInterval(userEntry, conf);
        response.refreshBoardCount = userEntry.getRefreshMissionCount();
        response.refreshBoardCostMojo = conf.getRefreshBoardCost(userEntry.getRefreshMissionCount() + 1);
        return response;
    }
    
    // 购买每日任务次数
    @RPCMethodAnnotation
    public RPCAllianceBountyPurchaseMission.Response purchaseMissionCount(RequestContext context, RPCAllianceBountyPurchaseMission.Request request) {
        AllianceBountyActivityConf conf = AllianceBountyActivityManager.instance.getCurrentViewConf();
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "alliance bounty activity ended.");
        Assertion.isTrue(conf.isValid(), RPCErrorType.ErrorActivityEnded, "alliance bounty activity ended.");
        
        long userId = context.getUser().getId();
        WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
        Assertion.notNull(user, RPCErrorType.ErrorDataError, "no such user, userId="+userId);
        UserAllianceBountyActivity userEntry = AllianceBountyActivityService.instance.findOrCreateUserAllianceBountyActivity(userId, user.getAllianceId(), conf);
        
        RPCAllianceBountyPurchaseMission.Response response = new RPCAllianceBountyPurchaseMission.Response();
        AllianceBountyActivityManager.instance.buyMissionCount(context.getUser(), userEntry, conf, response);
        return response;
    }
    
    // 直接购买赏金
    @RPCMethodAnnotation
    public RPCAllianceBountyPurchaseBounty.Response directPurchaseBounty(RequestContext context, RPCAllianceBountyPurchaseBounty.Request request) {
        AllianceBountyActivityConf conf = AllianceBountyActivityManager.instance.getCurrentViewConf();
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "alliance bounty activity ended.");
        Assertion.isTrue(conf.isValid(), RPCErrorType.ErrorActivityEnded, "alliance bounty activity ended.");
        
        long userId = context.getUser().getId();
        WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
        Assertion.notNull(user, RPCErrorType.ErrorDataError, "no such user, userId="+userId);
        UserAllianceBountyActivity userEntry = AllianceBountyActivityService.instance.findOrCreateUserAllianceBountyActivity(userId, user.getAllianceId(), conf);
        
        RPCAllianceBountyPurchaseBounty.Response response = new RPCAllianceBountyPurchaseBounty.Response();
        AllianceBountyActivityManager.instance.buyBountyWithGold(context.getUser(), userEntry, conf, request.purchaseBounty, request.mojoCost, response);
        return response;
    }
    
    @RPCMethodAnnotation
    public void allianceBountyGuide(RequestContext context, RPCAllianceBountyGuide.Request request) {
        AllianceBountyActivityConf conf = AllianceBountyActivityManager.instance.getCurrentViewConf();
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "alliance bounty activity ended.");
        Assertion.isTrue(conf.isValid(), RPCErrorType.ErrorActivityEnded, "alliance bounty activity ended.");
        
        long userId = context.getUser().getId();
        WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
        Assertion.notNull(user, RPCErrorType.ErrorDataError, "no such user, userId="+userId);
        UserAllianceBountyActivity userEntry = AllianceBountyActivityService.instance.findOrCreateUserAllianceBountyActivity(userId, user.getAllianceId(), conf);
        
        userEntry.setGuided(true);
        AllianceBountyActivityService.instance.update(userEntry);
    }
}
