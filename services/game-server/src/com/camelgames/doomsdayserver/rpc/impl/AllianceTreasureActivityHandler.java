package com.camelgames.doomsdayserver.rpc.impl;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.alliance.AllianceTreasureActivity;
import com.camelgames.doomsdayserver.bean.activity.alliance.AllianceTreasureThumb;
import com.camelgames.doomsdayserver.bean.activity.common.AllianceTreasureActivityConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserAllianceTreasureActivity;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCAllianceTreasureRankThumb;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetCommonRankInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCQueryAllianceTreasureActivity;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCQueryAllianceTreasureContributeRank;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCQueryAllianceTreasureMission;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCTakeAllianceTreasureReward;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.ActivityTipService;
import com.camelgames.doomsdayserver.service.AllianceTreasureActivityService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.activity.common.AllianceTreasureActivityManager;
import com.camelgames.rpc.RPCErrorType;
import com.google.common.collect.Lists;

import java.util.List;

@RPCAnnotation
public class AllianceTreasureActivityHandler {
    // 活动主界面接口
    @RPCMethodAnnotation
    public RPCQueryAllianceTreasureActivity.Response queryAllianceTreasureActivity(RequestContext context, RPCQueryAllianceTreasureActivity.Request request) {
        // return milestone process and personal reward process
        RPCQueryAllianceTreasureActivity.Response response = new RPCQueryAllianceTreasureActivity.Response();
        UserInfo userInfo = context.getUser();
        AllianceTreasureActivityManager manager = AllianceTreasureActivityManager.instance;
        AllianceTreasureActivityService service = AllianceTreasureActivityService.instance;
        AllianceTreasureActivityConf conf = manager.getCurrentActivityConf();
        Assertion.isTrue(manager.isActivityValid(), RPCErrorType.ErrorAllianceTreasureOverdue, "alliance treasure activity is closed or not view valid.");
        
        response.leftTime = manager.getActivityLeftTime();
        response.hallBoostGid = conf.getHallBoostGid();
        response.flagBoostGid = conf.getFlagBoostGid();
        if (response.leftTime < 0) return response; // 小于0时活动还未开始，处于预告阶段，不进行玩家的联盟绑定，仅展示预告界面
        
        UserAllianceTreasureActivity userEntry = service.findOrCreateUserAllianceTreasureActivity(userInfo.getId(), conf.getBase().getId());
        AllianceTreasureActivity allianceEntry = service.findAllianceTreasureActivity(userEntry.getBoundAllianceId(), conf.getBase().getId());
        response.status = userEntry.getBoundStatus();
        response.allianceName = service.getAllianceNameWithBoundStatus(userEntry);
        response.allianceShortName = service.getAllianceShortNameWithBoundStatus(userEntry);
        response.personalStage = userEntry.getPersonalRewardLevel();
        response.personalScore = userEntry.getMojoTotal();
        response.personalRewards = manager.putPersonalRewardConfToList(conf, userEntry, userInfo.getId());
        response.milestoneRewards = manager.putMilestoneRewardConfToList(conf.getAllMilstoneRewards(), userEntry);
        response.firstAppear = service.checkUserFirstAppear(userEntry);
        if  (allianceEntry != null ) {
            response.allianceStage = allianceEntry.getTreasureLevel();
            response.bonus = manager.getAllianceScoreBonus(conf, allianceEntry.getBoundMojoMembers());
            response.score = allianceEntry.getTotalScore();
            response.members = allianceEntry.getBoundMojoMembers();
        }
        else {
            response.allianceStage = 0;
            response.bonus = 0.0;
            response.score = 0L;
            response.members = 0;
        }
        return response;
    }
    
    // 联盟贡献排行榜接口
    @RPCMethodAnnotation
    public RPCQueryAllianceTreasureContributeRank.Response queryAllianceTreasureContributeRank(RequestContext context, RPCQueryAllianceTreasureContributeRank.Request request) {
        RPCQueryAllianceTreasureContributeRank.Response response = new RPCQueryAllianceTreasureContributeRank.Response();
        UserInfo userInfo = context.getUser();  
        AllianceTreasureActivityManager manager = AllianceTreasureActivityManager.instance;
        AllianceTreasureActivityService service = AllianceTreasureActivityService.instance;
        AllianceTreasureActivityConf conf = manager.getCurrentActivityConf();
        Assertion.isTrue(manager.isDuringActivity(), RPCErrorType.ErrorAllianceTreasureOverdue, "alliance treasure activity is closed or not valid.");
        
        UserAllianceTreasureActivity userEntry = service.findOrCreateUserAllianceTreasureActivity(userInfo.getId(), conf.getBase().getId());
        AllianceTreasureActivity allianceEntry = service.findAllianceTreasureActivity(userEntry.getBoundAllianceId(), conf.getBase().getId());  
        if (allianceEntry == null || userEntry.getBoundAllianceId() == 0) {
            response.bonus = 0.0;
            response.numbers = 0;
            return response;
        }
        RPCGetCommonRankInfo.Response rankResponse = RankBoardHandler.getAllianceTreasureActivityRank(userInfo.getId(), userEntry.getBoundAllianceId(), conf.getBase().getId());
        response.ranks = rankResponse.ranks;
        response.selfRank = rankResponse.selfRank;
        response.bonus = manager.getAllianceScoreBonus(conf, allianceEntry.getBoundMojoMembers());
        response.numbers = allianceEntry.getBoundMojoMembers();
        return response;
    }
    
    // 排行榜点赞接口
    @RPCMethodAnnotation
    public RPCAllianceTreasureRankThumb.Response thumbUpUser(RequestContext context, RPCAllianceTreasureRankThumb.Request request) {
        RPCAllianceTreasureRankThumb.Response response = new RPCAllianceTreasureRankThumb.Response();
        UserInfo userInfo = context.getUser();
        AllianceTreasureActivityManager manager = AllianceTreasureActivityManager.instance;
        AllianceTreasureActivityService service = AllianceTreasureActivityService.instance;
        AllianceTreasureActivityConf conf = manager.getCurrentActivityConf();
        Assertion.isTrue(manager.isDuringActivity(), RPCErrorType.ErrorAllianceTreasureOverdue, "alliance treasure activity is closed or not valid.");
        Assertion.isTrue(service.canThumb(userInfo.getId(), request.thumbUserId, conf.getBase().getId()), 
                RPCErrorType.ErrorDataError, userInfo.getId()+" cannot thumb "+request.thumbUserId);
        
        UserAllianceTreasureActivity userEntry = service.findOrCreateUserAllianceTreasureActivity(request.thumbUserId, conf.getBase().getId());
        AllianceTreasureThumb thumbEntry = service.findOrCreateAllianceTreasureThumb(userInfo.getId(), request.thumbUserId, conf.getBase().getId());
        response.thumbNumbers = userEntry.getThumbNumber()+1;
        response.userId = request.thumbUserId;
        response.status = service.updateAllianceTreasureThumb(userEntry, thumbEntry);
        return response;
    }
    
    // 每日任务接口
    @RPCMethodAnnotation
    public RPCQueryAllianceTreasureMission.Response queryAllianceTreasureMission(RequestContext context, RPCQueryAllianceTreasureMission.Request request) {
        // return daily mission process
        RPCQueryAllianceTreasureMission.Response response = new RPCQueryAllianceTreasureMission.Response();
        UserInfo userInfo = context.getUser();
        AllianceTreasureActivityManager manager = AllianceTreasureActivityManager.instance;
        AllianceTreasureActivityService service = AllianceTreasureActivityService.instance;
        AllianceTreasureActivityConf conf = manager.getCurrentActivityConf();
        Assertion.isTrue(conf != null, RPCErrorType.ErrorAllianceTreasureOverdue, "alliance treasure activity is closed or not valid.");
        UserAllianceTreasureActivity userEntry = service.findOrCreateUserAllianceTreasureActivity(userInfo.getId(), conf.getBase().getId());
        Assertion.isTrue(userInfo != null, RPCErrorType.ErrorDataError, "userInfo == null");
        Assertion.isTrue(manager.isDuringActivity(), RPCErrorType.ErrorAllianceTreasureOverdue, "alliance treasure activity is closed or not valid.");
        
        int day = manager.getActivityDay(); // 1-indexed
        Assertion.isTrue(day != 0, RPCErrorType.ErrorDataError, "alliance treasure activity activityId="+conf.getBase().getId()+", day == 0");
        response.leftTime = manager.getDailyQuestLeftTime();
        response.day = day;
        response.score = conf.getAllQuestRewards().get(day-1).getScoreReward();
        response.description = manager.getDailyQuestDesc(userInfo.getLanguage(), day);
        response.questType = conf.getQuestType(day);
        response.total = conf.getQuestTarget(day);
        response.cur = userEntry.getQuestProcess(day);
        response.status = userEntry.getQuestRewardStatus(day);
        response.rewards = conf.getQuestRewards(day);
        return response;
    }
    
    // 领取奖励接口
    @RPCMethodAnnotation
    public RPCTakeAllianceTreasureReward.Response takeReward(RequestContext context, RPCTakeAllianceTreasureReward.Request request) {
        RPCTakeAllianceTreasureReward.Response response = new RPCTakeAllianceTreasureReward.Response();
        UserInfo userInfo = context.getUser();
        AllianceTreasureActivityManager manager = AllianceTreasureActivityManager.instance;
        AllianceTreasureActivityConf conf = manager.getCurrentActivityConf();
        UserAllianceTreasureActivity userEntry = AllianceTreasureActivityService.instance.findUserAllianceTreasureActivity(userInfo.getId(), conf.getBase().getId());
        List<Reward> rewards = Lists.newArrayList();
        Assertion.isTrue(manager.isDuringActivity(), RPCErrorType.ErrorAllianceTreasureOverdue, "AllianceTreasureActivity is closed or not valid.");
        Assertion.isTrue(userEntry != null,  RPCErrorType.ErrorDataError,  "no such AllianceTreasureActivity player:"+userInfo.getId());
        Assertion.isTrue(request.type == 1 || request.type == 2 || request.type == 3,
                RPCErrorType.ErrorDataError, "unknown request.type="+request.type);
        
        if (request.type == 1) { // 个人奖励
            Assertion.isTrue(userEntry.getPersonalRewardLevel() >= request.level && userEntry.getAimPersonalRewardStatus(request.level) == 1, // 0:未满足条件，1：满足条件，未领取 2：已领取
                    RPCErrorType.ErrorDataError, "AllianceTreasureActivity player:"+userInfo.getId()+" has personal reward level "+userEntry.getPersonalRewardLevel()+
            ", cannot take level "+request.level+" personal reward");       
            rewards = conf.getAllPersonalRewards().get(request.level - 1).getPersonalRewards();
        }
        else if (request.type == 2) { // 联盟奖励
            Assertion.isTrue(userEntry.getAllianceRewardLevel() >= request.level && userEntry.getAimMilestoneRewardStatus(request.level) == 1, // 0:未满足条件，1：满足条件，未领取 2：已领取
                    RPCErrorType.ErrorDataError, "AllianceTreasureActivity player:"+userInfo.getId()+" has alliance reward level "+userEntry.getAllianceRewardLevel()+
                    ", cannot take level "+request.level+" alliance reward");
            int rewardType = conf.getAllMilstoneRewards().get(request.level - 1).getMilestoneType();
            rewards = conf.getAllMilstoneRewards().get(request.level - 1).getMilestoneRewards();
            if (rewardType == 0 && !manager.isContributePlayer(userInfo.getId(), conf.getBase().getId())) { // 没有贡献积分（任务或充值），不能领免费档以及收费档
                rewards = null;
                response.status = 2; // 0:未付费，不能领付费档联盟奖励  1:可以领，领取成功  2：没有贡献积分，不能领取免费档
                return response;
                
            }
            if (rewardType == 1 && !manager.isPaidMojoPlayer(userInfo.getId(), conf.getBase().getId())) { // 免费玩家不能领付费玩家才能领的联盟奖励档
                rewards = null;
                response.status = 0; // 0:未付费，不能领付费档联盟奖励  1:可以领，领取成功  2：没有贡献积分，不能领取免费档
                return response;
            }
        }
        else if (request.type == 3) { // 任务奖励
            Assertion.isTrue(userEntry.getQuestRewardStatus(request.day) == 1,
                    RPCErrorType.ErrorDataError, "AllianceTreasureActivity player:"+userInfo.getId()+" has day "+request.day+" quest reward status:"+userEntry.getQuestRewardStatus(request.day)+
                    ", cannot take quest reward");
            Assertion.isTrue(manager.isSameQuestDay(request.day), RPCErrorType.ErrorAllianceTreasureDailyQuestOverdue, "AllianceTreasureActivity daily quest is overdue.");
            manager.addQuestScore(userInfo.getId(), conf.getBase().getId(), request.day); // 领奖的时候才把积分算入联盟积分
            rewards = conf.getQuestRewards(request.day);
        }
        for (Reward reward : rewards) { // 发放奖励
            RewardService.getInstance().giveReward(userInfo, reward);
        }
        int receiveType = 2; // 0:未满足条件，1：满足条件，未领取 2：已领取
        manager.updateRewardReceiveStatus(userInfo.getId(), conf.getBase().getId(), request.type, request.level, receiveType, request.day);
        response.status = 1; // 0:未付费，不能领付费档联盟奖励  1:可以领，领取成功  2：没有贡献积分，不能领取免费档
        CommonResponse.getUpdate(userInfo.getId()).actTips = ActivityTipService.getTips(userInfo.getId());
        return response;
    }
}
