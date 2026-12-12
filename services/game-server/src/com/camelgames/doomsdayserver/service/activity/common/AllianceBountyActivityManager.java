package com.camelgames.doomsdayserver.service.activity.common;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.AllianceBountyActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.AllianceBountyEventStatus;
import com.camelgames.doomsdayserver.bean.activity.common.AllianceBountyPersonalRewardConf;
import com.camelgames.doomsdayserver.bean.activity.common.AllianceBountyProbDecay;
import com.camelgames.doomsdayserver.bean.activity.common.AllianceBountyTaskConf;
import com.camelgames.doomsdayserver.bean.activity.common.CommonActivityConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserAllianceBountyActivity;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.cross.bean.CrossAllianceBounty;
import com.camelgames.doomsdayserver.cross.bean.CrossAllianceBountyMatch;
import com.camelgames.doomsdayserver.cross.bean.CrossAllianceBountyServer;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCAllianceBountyMatchGroup;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCAllianceBountyMemberContribution;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCAllianceBountyProcessMission;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCAllianceBountyPurchaseBounty;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCAllianceBountyPurchaseMission;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCAllianceBountyShowReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCAllianceBountyTakeAllReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCAllianceBountyTakeReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCAllianceBountyThumbUp;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAllianceBountyAlliance;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAllianceBountyMemberContribution;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAllianceBountyMission;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAllianceBountyPersonalMilestone;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.schedule.AllianceBountyActivityMatchServerEvent;
import com.camelgames.doomsdayserver.schedule.AllianceBountyPreviewEvent;
import com.camelgames.doomsdayserver.schedule.AllianceBountySettleAllianceRewardEvent;
import com.camelgames.doomsdayserver.schedule.AllianceBountySettlePersonalRewardEvent;
import com.camelgames.doomsdayserver.schedule.AllianceBountySettleStarRankRewardEvent;
import com.camelgames.doomsdayserver.schedule.CheckAllianceBountyActivityEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.ActivityTipService;
import com.camelgames.doomsdayserver.service.AllianceBountyActivityService;
import com.camelgames.doomsdayserver.service.GSService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.Mails;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.utils.StringUtil;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.view.ViewServerInfo;
import com.camelgames.rpc.RPCAction;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.ResultSetExtractor;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

public class AllianceBountyActivityManager extends CommonActivityManager {
    public static AllianceBountyActivityManager instance;

    private Map<Long, List<Integer>> serverIds = Maps.newHashMap(); // 活动参与服务器
    private Map<Long, Map<Integer, Integer>> serverGroups = Maps.newHashMap(); // 排行榜服务器分组
    
    private Map<Long ,List<CrossAllianceBountyMatch>> crossMatch = Maps.newHashMap(); // 联盟竞赛联盟分组缓存
    
    public void updateCrossMatch(long activityId, List<CrossAllianceBountyMatch> matches) {
        crossMatch.put(activityId, matches);
    }
    
    public List<CrossAllianceBountyMatch> getCrossMatch(long activityId) {
        return crossMatch.get(activityId);
    }

    public AllianceBountyActivityManager() {
        instance = this;
    }

    @Override
    public ActivityType getType() {
        return ActivityType.AllianceBounty;
    }
    
    @Override
    public int getActivityLeftProcess(long userId, long activityId) {
        UserAllianceBountyActivity entry = AllianceBountyActivityService.instance.findUserAllianceBountyActivity(userId, activityId);
        AllianceBountyActivityConf conf = this.getActivityConf(activityId);
        if (conf == null) {
            return GameEnums.ActivityLeftProcessValue.ActNoOpenOrNoExist.id();
        }
        if (entry == null) {
            return conf.getDailyMissionCount();
        } else {
            int remain = checkAndGetMissionRemainCount(entry, conf);
            return remain > 0 ? remain : GameEnums.ActivityLeftProcessValue.NoLeft.id();
        }
    }

    @Override
    protected CommonActivityConf createConf(ActivityBaseConf newConf) {
        return new AllianceBountyActivityConf();
    }

    @Override
    public List<ActivityExhibitionItem> getValidActivityExhibitionItems(GameLanguage language) {
        AllianceBountyActivityConf currentConf = getCurrentViewConf();
        List<ActivityExhibitionItem> retList = new ArrayList<ActivityExhibitionItem>();
        if (currentConf != null) {
            ActivityExhibitionItem item = currentConf.getBase().toExhibitonItem(language);
            if (item != null) {
                retList.add(item);
            }
        }
        return retList;
    }
    
    public List<ActivityExhibitionItem> getValidActivityExhibitionItems(long userId) {
        List<ActivityExhibitionItem> result = new ArrayList<>();
        AllianceBountyActivityConf currentConf = getPreviewConf();
        if (currentConf != null) {
            ActivityExhibitionItem item = currentConf.toExhibitonItem(userId);
            if (item != null) {
                result.add(item);
            }
        }
        return result;
    }
    
    public AllianceBountyActivityConf getCurrentConf() {
        for (CommonActivityConf conf : activityList) {
            if (conf.getBase().isValid()) {
                return (AllianceBountyActivityConf) conf;
            }
        }
        return null;
    }
    
    public AllianceBountyActivityConf getCurrentViewConf() {
        for (CommonActivityConf conf : activityList) {
            if (conf.getBase().isViewValid()) { // 包括了预览和结束后保留的时间
                return (AllianceBountyActivityConf) conf;
            }
        }
        return null;
    }
    
    public AllianceBountyActivityConf getPreviewConf() {
        for (CommonActivityConf conf : activityList) {
            AllianceBountyActivityConf c = (AllianceBountyActivityConf) conf;
            if (c.duringPreview() || c.isValid()) { // 活动预告或者活动期间，不包括活动结束保留的时间
                return c;
            }
        }
        return null;
    }
    
    public List<AllianceBountyActivityConf> getActiveConf() {
        List<AllianceBountyActivityConf> ret = Lists.newArrayList();
        for (CommonActivityConf conf : activityList) {
            if (conf.getBase().isValid()) {
                ret.add((AllianceBountyActivityConf) conf);
            }
        }
        return ret;
    }

    public AllianceBountyActivityConf getActivityConf(long activityId) {
        if (activityConfMap.containsKey(activityId)) {
            return (AllianceBountyActivityConf) activityConfMap.get(activityId);
        }
        return null;
    }
    
    public boolean isDuringActivity() {
        AllianceBountyActivityConf conf = getCurrentViewConf();
        if (conf == null) {
            return false;
        }
        return conf.isValid();
    }
    
    public int getNextRefreshInterval(UserAllianceBountyActivity userEntry, AllianceBountyActivityConf conf) {
        int now = Time.nowInt();
        int next = conf.getMissionBoardNextRefreshTimestamp(now);
        return next - now <= 0 ? conf.getBountyBoardRefreshInterval() : next - now;
    }
    
    public boolean canThumbToday(Map<Long, Integer> thumbMap, long userId) {
        if (!thumbMap.containsKey(userId)) {
            return true;
        }
        int lastTimestamp = thumbMap.get(userId);
        if (Time.isSameDay(lastTimestamp * Time.Second, Time.nowLong())) {
            return false;
        }
        return true;
    }
    
    public void getAllianceBountyAlliance(UserAllianceBountyActivity userEntry, AllianceBountyActivityConf conf, RPCAllianceBountyMatchGroup.Response response) {
        response.rewards = conf.getAllianceRewardListConfs();
        response.totalScore = 0;
        response.alliances = new ArrayList<>();
        if (!AllianceBountyActivityManager.instance.isStartActivity(conf.getBase().getId())) {
            return;
        }
        CrossAllianceBountyMatch match = AllianceBountyActivityService.instance.findCrossAllianceBountyMatch(userEntry.getAllianceId(), conf.getBase().getId());
        if (match == null) {
            return;
        }
        
        List<ViewAllianceBountyAlliance> alliances = Lists.newArrayList();
        for (long allianceId : match.getAlliGroup()) {
            AllianceInfo ali = AllianceService.instance.getAllianceInfo(allianceId); 
            if (ali != null) {
                ViewAllianceBountyAlliance view = new ViewAllianceBountyAlliance();
                view.serverId = GameUtility.transferServerIdStrByDataServerId(ali.getFromServerId());
                view.allianceId = allianceId;
                view.allianceName = ali != null ? ali.getName() : "";
                view.allianceShortName = ali != null ? ali.getShortName() : "";
                view.allianceFlag = ali != null ? ali.getApproveAllianceFlag() : "1,1,1";
                view.chiefName = AllianceBountyActivityService.instance.getAllianceChiefName(ali.getFromServerId(), allianceId);
                CrossAllianceBounty alliance = AllianceBountyActivityService.instance.findCrossAllianceBounty(conf.getBase().getId(), allianceId);
                if (alliance != null) {
                    view.bounty = alliance.getBounty();
                    view.lastUpdateTime = alliance.getLastUpdateTime();
                    response.totalScore += alliance.getBounty();
                } else {
                    view.bounty = 0;
                    view.lastUpdateTime = 0;
                }
                alliances.add(view);
            }
        }
        alliances.sort(new Comparator<ViewAllianceBountyAlliance>() {
            @Override
            public int compare(ViewAllianceBountyAlliance o1, ViewAllianceBountyAlliance o2) {
                if (o1.bounty == o2.bounty && o1.lastUpdateTime == o2.lastUpdateTime) {
                    return 0;
                }
                return o1.bounty > o2.bounty ? -1 :
                    o1.bounty < o2.bounty ? 1 : 
                        (o1.lastUpdateTime < o2.lastUpdateTime ? -1 : 1);
            }
        });
        response.alliances = alliances;
        response.level = conf.getAllianceRewardLevel(response.totalScore);
    }
    
    public void getAllianceBountyMemberContribution(WorldUser userInfo, AllianceBountyActivityConf conf, long allianceId, RPCAllianceBountyMemberContribution.Response response) {
        response.ranks = new ArrayList<>();
        response.selfRank = null;
        List<UserAllianceBountyActivity> users = AllianceBountyActivityService.instance.getAllianceBountyMembers(conf.getBase().getId(), allianceId);
        for (int i = 0; i < users.size(); i++) {
            ViewAllianceBountyMemberContribution view = new ViewAllianceBountyMemberContribution();
            view.userId = users.get(i).getUserId();
            WorldUser user = WorldUserManager.getInstance().getUserRead(view.userId);
            if (user == null || users.get(i).getBountyTotal() == 0) {
                continue;
            }
            view.name = user.getName();
            view.index = i;
            view.bounty = users.get(i).getBountyTotal();
            view.thumbs = users.get(i).getThumbCount();
            view.canThumb = canThumbToday(users.get(i).getThumbFromUsers(), userInfo.getId());
            response.ranks.add(view);
            if (userInfo.getId() == view.userId) {
                response.selfRank = view;
            }
        }
    }
    
    public void thumbUpUser(long activityId, long fromUserId, long toUserId, RPCAllianceBountyThumbUp.Response response) {
       int numbers = AllianceBountyActivityService.instance.thumbUpUser(activityId, fromUserId, toUserId);
       response.uid = toUserId;
       response.thumbNumbers = numbers;
       response.status = numbers == 0 ? false : true;
    }
    
    public void getPersonalMilestone(UserAllianceBountyActivity userEntry, AllianceBountyActivityConf conf, RPCAllianceBountyShowReward.Response response) {
        response.bounty = userEntry.getBountyTotal();
        response.level = conf.getPersonalRewardsLevel(userEntry.getBountyTotal());
        response.isPaid = userEntry.getBuyAdvancedReward();
        response.rewards = new ArrayList<>();
        response.goldRation = conf.getBountyGoldExchange();
        response.rewardShow = conf.getSpecialShowIcon();
        List<Integer> freeStatus = userEntry.getFreeRewards();
        List<Integer> paidStatus = userEntry.getPaidRewards();
        for (int i = 0; i < conf.getPersonalRewardConfs().size(); i++) {
            AllianceBountyPersonalRewardConf personalConf = conf.getPersonalRewardConfs().get(i);
            ViewAllianceBountyPersonalMilestone view = new ViewAllianceBountyPersonalMilestone();
            view.level = personalConf.getLevel();
            view.bounty = personalConf.getBounty();
            view.freeRewards = personalConf.getFreeRewards();
            view.paidRewards = personalConf.getPaidRewards();
            view.freeRewardsStatus = freeStatus.get(i);
            view.paidRewardsStatus = paidStatus.get(i);
            response.rewards.add(view);
        }
    }
    
    public void takeReward(UserInfo user, UserAllianceBountyActivity userEntry, AllianceBountyActivityConf conf, boolean paidReward, int level, RPCAllianceBountyTakeReward.Response response) {
        if (paidReward && !userEntry.getBuyAdvancedReward()) {
            response.status = GameEnums.AllianceBountyTakeRewardReturnType.unpaid.id();
            response.rewards = null;
            return;
        }
        if (paidReward) {
            int status = userEntry.getPaidRewardStatus(level);
            if (status == GameEnums.RewardStatus.locked.id()) {
                response.status = GameEnums.AllianceBountyTakeRewardReturnType.unavailable.id();
                return;
            }
            else if (status == GameEnums.RewardStatus.received.id()) {
                response.status = GameEnums.AllianceBountyTakeRewardReturnType.took.id();
                return;
            }
            userEntry.setPaidRewardStatus(level, GameEnums.RewardStatus.received.id());
            AllianceBountyPersonalRewardConf rewardConf = conf.getPersonalRewardConf(level);
            Assertion.notNull(rewardConf, RPCErrorType.ErrorDataError, "takeReward paid reward level="+level+", reward conf == null");
            response.rewards = rewardConf.getPaidRewards();
            response.status = GameEnums.AllianceBountyTakeRewardReturnType.success.id();
            RewardService.getInstance().giveRewards(user, response.rewards, false);
            AllianceBountyActivityService.instance.update(userEntry);
            CommonResponse.getUpdate(userEntry.getUserId()).actTips = ActivityTipService.getTips(userEntry.getUserId());
        }
        else {
            int status = userEntry.getFreeRewardStatus(level);
            if (status == GameEnums.RewardStatus.locked.id()) {
                response.status = GameEnums.AllianceBountyTakeRewardReturnType.unavailable.id();
                return;
            }
            else if (status == GameEnums.RewardStatus.received.id()) {
                response.status = GameEnums.AllianceBountyTakeRewardReturnType.took.id();
                return;
            }
            userEntry.setFreeRewardStatus(level, GameEnums.RewardStatus.received.id());
            AllianceBountyPersonalRewardConf rewardConf = conf.getPersonalRewardConf(level);
            Assertion.notNull(rewardConf, RPCErrorType.ErrorDataError, "takeReward free reward level="+level+", reward conf == null");
            response.rewards = rewardConf.getFreeRewards();
            response.status = GameEnums.AllianceBountyTakeRewardReturnType.success.id();
            RewardService.getInstance().giveRewards(user, response.rewards, false);
            AllianceBountyActivityService.instance.update(userEntry);
            CommonResponse.getUpdate(userEntry.getUserId()).actTips = ActivityTipService.getTips(userEntry.getUserId());
        }
    }

    public void takeAllReward(UserInfo user, UserAllianceBountyActivity userEntry, AllianceBountyActivityConf conf, RPCAllianceBountyTakeAllReward.Response response) {
        List<Reward> rewards = Lists.newArrayList();
        List<ViewAllianceBountyPersonalMilestone> viewRewards = Lists.newArrayList();
        for (AllianceBountyPersonalRewardConf rewardConf : conf.getPersonalRewardConfs()) {
            int level = rewardConf.getLevel();
            ViewAllianceBountyPersonalMilestone view = new ViewAllianceBountyPersonalMilestone();
            view.level = rewardConf.getLevel();
            view.bounty = rewardConf.getBounty();
            view.freeRewards = rewardConf.getFreeRewards();
            view.paidRewards = rewardConf.getPaidRewards();
            if (userEntry.getBuyAdvancedReward()) {
                if (userEntry.getPaidRewardStatus(level) == GameEnums.RewardStatus.notReceived.id()) {
                    userEntry.setPaidRewardStatus(level, GameEnums.RewardStatus.received.id());
                    Assertion.notNull(rewardConf, RPCErrorType.ErrorDataError, "user %d takeReward paid reward level=" + level + ", reward conf == null.", user.getId(), level);
                    rewards = RewardUtil.combine(rewards, rewardConf.getPaidRewards());
                }
            }
            if (userEntry.getFreeRewardStatus(level) == GameEnums.RewardStatus.notReceived.id()) {
                userEntry.setFreeRewardStatus(level, GameEnums.RewardStatus.received.id());
                Assertion.notNull(rewardConf, RPCErrorType.ErrorDataError, "user %d takeReward free reward level=" + level + ", reward conf == null.", user.getId(), level);
                rewards = RewardUtil.combine(rewards, rewardConf.getFreeRewards());
            }
            view.freeRewardsStatus = userEntry.getFreeRewardStatus(level);
            view.paidRewardsStatus = userEntry.getPaidRewardStatus(level);
            viewRewards.add(view);
        }
        AllianceBountyActivityService.instance.update(userEntry);
        RewardService.getInstance().giveRewards(user, rewards);
        CommonResponse.getUpdate(userEntry.getUserId()).actTips = ActivityTipService.getTips(userEntry.getUserId());
        response.allRewards = rewards;
        response.rewards = viewRewards;
    }

    public void buyMissionCount(UserInfo user, UserAllianceBountyActivity userEntry, AllianceBountyActivityConf conf, RPCAllianceBountyPurchaseMission.Response response) {
        if (userEntry.getBuyMissionCount() >= conf.getDailyMissionPay()) {
            response.status = GameEnums.AllianceBountyPurchaseType.maxCount.id();
            return;
        }
        checkAndGetMissionRemainCount(userEntry, conf);
        int costMojo = conf.getBuyMissionCost(userEntry.getBuyMissionCount() + 1);
        RewardService.getInstance().pay(user, GlobalType.mojo.id(), costMojo);
        userEntry.setDailyMissionRemain(userEntry.getDailyMissionRemain() + 1);
        userEntry.setLastUpdateMissionRemain(Time.nowInt());
        userEntry.setBuyMissionCount(userEntry.getBuyMissionCount() + 1);
        userEntry.setLastUpdateBuyMissionCount(Time.nowInt());
        
        response.status = GameEnums.AllianceBountyPurchaseType.success.id();
        response.missionRemainCount = userEntry.getDailyMissionRemain();
        response.buyMissionCount = userEntry.getBuyMissionCount();
        response.nextMojoCost = conf.getBuyMissionCost(userEntry.getBuyMissionCount() + 1);
        if (userEntry.getCurrentStatus() != GameEnums.AllianceBountyMissionStatus.waiting.id()) {
            AllianceBountyTaskConf c = conf.getTaskConf(userEntry.getCurrentMission());
            Assertion.notNull(c, RPCErrorType.ErrorDataError, "current mission "+userEntry.getCurrentMission()+" conf == null");
            response.currentMission = getMissionViewFromConf(conf, c, userEntry.getCurrentMissionIndex(), user.getLanguage());
            response.currentMission.status = userEntry.getCurrentStatus();
            response.currentMission.currentValue = userEntry.getCurrentValue();
            response.currentMission.missionLeftTime = Math.max(0, userEntry.getMissionDeadline() - Time.nowInt());
        }
        AllianceBountyActivityService.instance.update(userEntry);
    }
    
    public void buyBountyWithGold(UserInfo user, UserAllianceBountyActivity userEntry, AllianceBountyActivityConf conf, int bounty, int mojo, RPCAllianceBountyPurchaseBounty.Response response) {
        if (!conf.isValid()) {
            response.status = GameEnums.AllianceBountyPurchaseType.activityClosed.id();
            return;
        }
        int costMojo = bounty * conf.getBountyGoldExchange();
        Assertion.isTrue(costMojo == mojo, RPCErrorType.ErrorDataError, "buyBountyWithGold costMojo="+costMojo+", mojo="+mojo);
        RewardService.getInstance().pay(user, GlobalType.mojo.id(), costMojo);
        userEntry.setBountyMojo(userEntry.getBountyMojo() + bounty);
        userEntry.setBountyTotal(userEntry.getBountyTotal() + bounty);
        updateRewardStatus(userEntry, conf);
        
        response.status = GameEnums.AllianceBountyPurchaseType.success.id();
        response.bounty = userEntry.getBountyTotal();
        response.level = conf.getPersonalRewardsLevel(userEntry.getBountyTotal());
        response.rewards = new ArrayList<>();
        List<Integer> freeStatus = userEntry.getFreeRewards();
        List<Integer> paidStatus = userEntry.getPaidRewards();
        for (int i = 0; i < conf.getPersonalRewardConfs().size(); i++) {
            AllianceBountyPersonalRewardConf personalConf = conf.getPersonalRewardConfs().get(i);
            ViewAllianceBountyPersonalMilestone view = new ViewAllianceBountyPersonalMilestone();
            view.level = personalConf.getLevel();
            view.bounty = personalConf.getBounty();
            view.freeRewards = personalConf.getFreeRewards();
            view.paidRewards = personalConf.getPaidRewards();
            view.freeRewardsStatus = freeStatus.get(i);
            view.paidRewardsStatus = paidStatus.get(i);
            response.rewards.add(view);
        }
        AllianceBountyActivityService.instance.update(userEntry);
        AllianceBountyActivityService.instance.recordCrossAllianceBounty(userEntry.getUserId(),
                userEntry.getAllianceId(), (long) bounty);
        CommonResponse.getUpdate(userEntry.getUserId()).actTips = ActivityTipService.getTips(userEntry.getUserId());
    }
    
    public void updateRewardStatus(UserAllianceBountyActivity userEntry, AllianceBountyActivityConf conf) {
        List<Integer> freeStatus = userEntry.getFreeRewards();
        int bounty = userEntry.getBountyTotal();
        for (int i = 0; i <  conf.getPersonalRewardConfs().size(); i++) {
            AllianceBountyPersonalRewardConf c = conf.getPersonalRewardConfs().get(i);
            if (c.getBounty() <= bounty && freeStatus.get(i) == GameEnums.RewardStatus.locked.id()) {
                freeStatus.set(i, GameEnums.RewardStatus.notReceived.id());
            }
        }
        userEntry.setFreeRewards(freeStatus);
        if (userEntry.getBuyAdvancedReward()) {
            List<Integer> paidStatus = userEntry.getPaidRewards();
            for (int i = 0; i <  conf.getPersonalRewardConfs().size(); i++) {
                AllianceBountyPersonalRewardConf c = conf.getPersonalRewardConfs().get(i);
                if (c.getBounty() <= bounty && paidStatus.get(i) == GameEnums.RewardStatus.locked.id()) {
                    paidStatus.set(i, GameEnums.RewardStatus.notReceived.id());
                }
            }
            userEntry.setPaidRewards(paidStatus);
        }
    }
    
    public void processMissionStatus(UserAllianceBountyActivity userEntry, AllianceBountyActivityConf conf,
            String taskId, int processType, RPCAllianceBountyProcessMission.Response response, GameLanguage language) {
        if (processType == userEntry.getCurrentStatus()) {
            if (!conf.isValid()) {
                response.mission = null;
                response.status = GameEnums.AllianceBountyMissionProcessType.activityClosed.id();
            }
            if (processType == GameEnums.AllianceBountyMissionStatus.waiting.id()) { // 接取
                int remainCount = checkAndGetMissionRemainCount(userEntry, conf);
                if (remainCount <= 0) {
                    response.mission = null;
                    response.status = GameEnums.AllianceBountyMissionProcessType.countExceeded.id();
                    return;
                }
                if (userEntry.getAllianceBoundStatus() != GameEnums.AllianceBountyBoundStatus.success.id()) {
                    response.boundStatus = userEntry.getAllianceBoundStatus();
                    response.status = GameEnums.AllianceBountyMissionProcessType.success.id();
                    response.mission = null;
                    response.bounty = userEntry.getBountyTotal();
                    response.count = userEntry.getDailyMissionRemain();
                    return;
                }
                AllianceBountyTaskConf c = conf.getTaskConf(taskId);
                Assertion.notNull(c, RPCErrorType.ErrorDataError, "processMissionStatus no task conf for taskId="+taskId);
                response.mission = getMissionViewFromConf(conf, c, userEntry.getMissionIndex(taskId), language);
                response.mission.status = GameEnums.AllianceBountyMissionStatus.accepted.id();
                response.status = GameEnums.AllianceBountyMissionProcessType.success.id();
                userEntry.setDailyMissionRemain(userEntry.getDailyMissionRemain() - 1);
                userEntry.setLastUpdateMissionRemain(Time.nowInt());
                userEntry.setCurrentMission(taskId);
                userEntry.setCurrentValue(0);
                userEntry.setCurrentStatus(GameEnums.AllianceBountyMissionStatus.accepted.id());
                userEntry.setMissionDeadline(Time.nowInt() + c.getTaskTime());
                userEntry.setMissionAccepted(userEntry.getMissionAccepted() + 1);
                AllianceBountyActivityService.instance.update(userEntry);
            } else if (processType == GameEnums.AllianceBountyMissionStatus.accepted.id()) { // 放弃已接取的任务
                Assertion.isTrue(!StringUtil.isNullOrTrimEmpty(userEntry.getCurrentMission()) && userEntry.getCurrentMission().equals(taskId), 
                        RPCErrorType.ErrorDataError, "user current mission="+userEntry.getCurrentMission()+" request taskId="+taskId);
                AllianceBountyActivityService.instance.recordTaskStatisticToRewardLog(userEntry, conf, GameEnums.AllianceBountyMissionStatus.waived.id());
                response.mission = refreshOneMission(userEntry, conf, language);
                response.mission.status = GameEnums.AllianceBountyMissionStatus.waiting.id();
                response.status = GameEnums.AllianceBountyMissionProcessType.success.id();
                userEntry.setCurrentMission("");
                userEntry.setCurrentValue(0);
                userEntry.setCurrentStatus(GameEnums.AllianceBountyMissionStatus.waiting.id());
                userEntry.setMissionWaived(userEntry.getMissionWaived() + 1);
                AllianceBountyActivityService.instance.update(userEntry);
            } else if (processType == GameEnums.AllianceBountyMissionStatus.completed.id()) { // 确认已完成的任务
                Assertion.isTrue(!StringUtil.isNullOrTrimEmpty(userEntry.getCurrentMission()) && userEntry.getCurrentMission().equals(taskId), 
                        RPCErrorType.ErrorDataError, "user current mission="+userEntry.getCurrentMission()+" request taskId="+taskId);
                Assertion.notNull(conf.getTaskConf(userEntry.getCurrentMission()), RPCErrorType.ErrorDataError, "current mission="+userEntry.getCurrentMission()+" conf==null");
                Assertion.isTrue(userEntry.getCurrentStatus() == GameEnums.AllianceBountyMissionStatus.completed.id() &&
                        userEntry.getCurrentValue() == conf.getTaskConf(userEntry.getCurrentMission()).getRequirement(),
                        RPCErrorType.ErrorDataError, "currentValue="+userEntry.getCurrentValue()+" requirement="+conf.getTaskConf(userEntry.getCurrentMission()).getRequirement());
                AllianceBountyActivityService.instance.recordTaskStatisticToRewardLog(userEntry, conf, GameEnums.AllianceBountyMissionStatus.completed.id());
                AllianceBountyActivityService.instance.createAllianceBountyProbDecay(userEntry, GameEnums.AllianceBountyTaskDecayType.remove.id(), userEntry.getCurrentMission());
                response.mission = refreshOneMission(userEntry, conf, language);
                response.mission.status = GameEnums.AllianceBountyMissionStatus.waiting.id();
                response.status = GameEnums.AllianceBountyMissionProcessType.success.id();
                userEntry.setCurrentMission("");
                userEntry.setCurrentValue(0);
                userEntry.setCurrentStatus(GameEnums.AllianceBountyMissionStatus.waiting.id());
                AllianceBountyTaskConf c = conf.getTaskConf(taskId);
                Assertion.notNull(c, RPCErrorType.ErrorDataError, "AllianceBountyTaskConf no such taskId=" + taskId);
                userEntry.setBountyTotal(userEntry.getBountyTotal() + c.getBounty());
                userEntry.setMissionCompleted(userEntry.getMissionCompleted() + 1);
                updateRewardStatus(userEntry, conf);
                AllianceBountyActivityService.instance.update(userEntry);
                AllianceBountyActivityService.instance.recordCrossAllianceBounty(userEntry.getUserId(),
                        userEntry.getAllianceId(), (long) c.getBounty());
                CommonResponse.getUpdate(userEntry.getUserId()).actTips = ActivityTipService.getTips(userEntry.getUserId());
            } else if (processType == GameEnums.AllianceBountyMissionStatus.overtime.id()) { // 确认已逾期的任务
                Assertion.isTrue(!StringUtil.isNullOrTrimEmpty(userEntry.getCurrentMission()) && userEntry.getCurrentMission().equals(taskId), 
                        RPCErrorType.ErrorDataError, "user current mission="+userEntry.getCurrentMission()+" request taskId="+taskId);
                Assertion.notNull(conf.getTaskConf(userEntry.getCurrentMission()), RPCErrorType.ErrorDataError, "current mission="+userEntry.getCurrentMission()+" conf==null");
                Assertion.isTrue(userEntry.getCurrentStatus() == GameEnums.AllianceBountyMissionStatus.overtime.id() &&
                        userEntry.getMissionDeadline() < Time.nowInt(),
                        RPCErrorType.ErrorDataError, "current mission="+userEntry.getCurrentMission()+" not overtime yet");
                AllianceBountyActivityService.instance.recordTaskStatisticToRewardLog(userEntry, conf, GameEnums.AllianceBountyMissionStatus.overtime.id());
                response.mission = refreshOneMission(userEntry, conf, language);
                response.mission.status = GameEnums.AllianceBountyMissionStatus.waiting.id();
                response.status = GameEnums.AllianceBountyMissionProcessType.success.id();
                userEntry.setCurrentMission("");
                userEntry.setCurrentValue(0);
                userEntry.setCurrentStatus(GameEnums.AllianceBountyMissionStatus.waiting.id());
                userEntry.setMissionOvertime(userEntry.getMissionOvertime() + 1);
                AllianceBountyActivityService.instance.update(userEntry);
            } else {
                response.mission = null;
                response.status = GameEnums.AllianceBountyMissionProcessType.missionError.id();
            }
        } else {
            response.mission = null;
            response.status = GameEnums.AllianceBountyMissionProcessType.missionError.id();
        }
        response.boundStatus = userEntry.getAllianceBoundStatus();
        response.bounty = userEntry.getBountyTotal();
        response.count = userEntry.getDailyMissionRemain();
    }

    public int checkAndGetMissionRemainCount(UserAllianceBountyActivity userEntry, AllianceBountyActivityConf conf) {
        long last = userEntry.getLastUpdateMissionRemain() * Time.Second;
        if (Time.isSameDay(last, Time.nowLong())) {
            return userEntry.getDailyMissionRemain();
        } else {
            int now = Time.nowInt();
            userEntry.setDailyMissionRemain(conf.getDailyMissionCount());
            userEntry.setLastUpdateMissionRemain(now);
            userEntry.setBuyMissionCount(0);
            userEntry.setLastUpdateBuyMissionCount(now);
            userEntry.setRefreshMissionCount(0);
            userEntry.setLastUpdateRefreshMissionCount(now);
            AllianceBountyActivityService.instance.update(userEntry);
            return conf.getDailyMissionCount();
        }
    }
    
    //用黄金刷新时，可能正在进行消耗黄金的任务
    public List<ViewAllianceBountyMission> refreshMissionBoard(UserInfo user, UserAllianceBountyActivity userEntry,
            AllianceBountyActivityConf conf, boolean paidMojo) {
        List<ViewAllianceBountyMission> res = new ArrayList<>();
        List<String> taskIds = new ArrayList<>();
        checkAndGetMissionRemainCount(userEntry, conf);
        
        Map<Integer, Map<String, Integer>> decayMap = AllianceBountyActivityService.instance.getUserDecayTaskMap(userEntry, conf);
        if (paidMojo) {
            int costMojo = conf.getRefreshBoardCost(userEntry.getRefreshMissionCount() + 1);
            RewardService.getInstance().pay(user, GlobalType.mojo.id(), costMojo);
            userEntry.setRefreshMissionCount(userEntry.getRefreshMissionCount() + 1);
            userEntry.setTotalRefreshCount(userEntry.getTotalRefreshCount() + 1);
            userEntry.setTotalRefreshMojo(userEntry.getTotalRefreshMojo() + costMojo);
            if (StringUtil.isNullOrTrimEmpty(userEntry.getCurrentMission())) {
                res = refreshMissionBoard(conf, user.getLanguage(), decayMap);
            } else {
                res = refreshMissionBoardExceptOne(userEntry, conf, user.getLanguage(), decayMap);
            }
        } else {
            userEntry.setLastUpdateMissionBoard(Time.nowInt());
            if (StringUtil.isNullOrTrimEmpty(userEntry.getCurrentMission())) {
                res = refreshMissionBoard(conf, user.getLanguage(), decayMap);
            } else {
                res = refreshMissionBoardExceptOne(userEntry, conf, user.getLanguage(), decayMap);
            }
        }
        for (ViewAllianceBountyMission view : res) {
            taskIds.add(view.bountyTaskId);
        }
        userEntry.setBoardMissions(taskIds);
        LoggerService.debug("AllianceBountyActivityManager refreshMissionBoard userId {} mission board: {}",
                userEntry.getUserId(), userEntry.getBoardMissions());
        AllianceBountyActivityService.instance.update(userEntry);
        return res;
    }

    public List<ViewAllianceBountyMission> refreshMissionBoard(AllianceBountyActivityConf conf, GameLanguage language, Map<Integer, Map<String, Integer>> decayMap) {
        List<ViewAllianceBountyMission> res = new ArrayList<>();
        List<String> ids = conf.refreshMissionBoardIds(decayMap);
        for (int i = 0; i < ids.size(); i++) {
            AllianceBountyTaskConf c = conf.getTaskConf(ids.get(i));
            if (c != null) {
                ViewAllianceBountyMission view = getMissionViewFromConf(conf, c, i, language);
                res.add(view);
            }
        }
        return res;
    }

    public List<String> refreshMissionBoardIds(AllianceBountyActivityConf conf, GameLanguage language, Map<Integer, Map<String, Integer>> decayMap) {
        List<String> res = new ArrayList<>();
        List<ViewAllianceBountyMission> missions = refreshMissionBoard(conf, language, decayMap);
        for (ViewAllianceBountyMission view : missions) {
            res.add(view.bountyTaskId);
        }
        return res;
    }
    
    // 需要保证不刷新的那条，在list中的index和原先一样
    public List<ViewAllianceBountyMission> refreshMissionBoardExceptOne(UserAllianceBountyActivity userEntry, 
            AllianceBountyActivityConf conf, GameLanguage language, Map<Integer, Map<String, Integer>> decayMap) {
        List<ViewAllianceBountyMission> res = new ArrayList<>();
        
        AllianceBountyTaskConf except = conf.getTaskConf(userEntry.getCurrentMission());
        int currentIndex = userEntry.getCurrentMissionIndex();
        Assertion.isTrue(currentIndex != -1, RPCErrorType.ErrorDataError, "currentMission index == -1");
        String level = conf.getTaskLevel(except.getStar());
        List<String> ids = conf.refreshMissionBoardIds(decayMap);
        if (ids.contains(userEntry.getCurrentMission())) {
            ids.remove(userEntry.getCurrentMission());
        }
        else {
            if (level.compareTo(conf.low) == 0)
                ids.remove(0);
            else if (level.compareTo(conf.mid) == 0)
                ids.remove(1);
            else if (level.compareTo(conf.high) == 0) {
                if (except.getStar() == Integer.valueOf(conf.fourStar))
                    ids.remove(3);
                else
                    ids.remove(5);
            }
        }
        ids.add(currentIndex, userEntry.getCurrentMission());
        for (int i = 0; i < ids.size(); i++) {
            String id = ids.get(i);
            AllianceBountyTaskConf c = conf.getTaskConf(id);
            if (c != null) {
                ViewAllianceBountyMission view = getMissionViewFromConf(conf, c, i, language);
                if (id.compareTo(userEntry.getCurrentMission()) == 0) {
                    view.status = userEntry.getCurrentStatus();
                    view.currentValue = userEntry.getCurrentValue();
                    view.missionLeftTime = Math.max(0, userEntry.getMissionDeadline() - Time.nowInt());
                }
                res.add(view);
            }
        }
        return res;
    }

    public List<String> refreshMissionBoardIdsExceptOne(UserAllianceBountyActivity userEntry, 
            AllianceBountyActivityConf conf, GameLanguage language, Map<Integer, Map<String, Integer>> decayMap) {
        List<String> res = new ArrayList<>();
        List<ViewAllianceBountyMission> missions = refreshMissionBoardExceptOne(userEntry, conf, language, decayMap);
        for (ViewAllianceBountyMission view : missions) {
            res.add(view.bountyTaskId);
        }
        return res;
    }

    public ViewAllianceBountyMission refreshOneMission(UserAllianceBountyActivity userEntry,
            AllianceBountyActivityConf conf, GameLanguage language) {
        
        AllianceBountyTaskConf c = conf.getTaskConf(userEntry.getCurrentMission());
        Assertion.notNull(c, RPCErrorType.ErrorDataError, "refreshOneMission userId=" + userEntry.getUserId()
                + " currentMission=" + userEntry.getCurrentMission() + " does not have conf");
        
        String level = conf.getTaskLevel(c.getStar());
        Assertion.notNull(level, RPCErrorType.ErrorDataError,
                "refreshOneMission userId=" + userEntry.getUserId() + " star=" + c.getStar() + " does not have level");
        
        Map<Integer, Map<String, Integer>> decayMap = AllianceBountyActivityService.instance.getUserDecayTaskMap(userEntry, conf);
        AllianceBountyTaskConf newMission = conf.refreshOneMission(userEntry.getBoardMissions(), level, decayMap);
        Assertion.notNull(newMission, RPCErrorType.ErrorDataError,
                "refreshOneMission userId=" + userEntry.getUserId() + " does not have newMission");

        ViewAllianceBountyMission view = getMissionViewFromConf(conf, newMission, userEntry.getCurrentMissionIndex(), language);
        List<String> currentBoard = userEntry.getBoardMissions();
        for (int i = 0; i < currentBoard.size(); i++) {
            if (currentBoard.get(i).compareTo(userEntry.getCurrentMission()) == 0) {
                currentBoard.set(i, newMission.bountyTaskId);
            }
        }
        userEntry.setBoardMissions(currentBoard);
        LoggerService.debug("AllianceBountyActivityManager refreshOneMission userId {} mission board: {}",
                userEntry.getUserId(), userEntry.getBoardMissions());
        return view;
    }

    public List<ViewAllianceBountyMission> getCurrentMissionBoard(UserAllianceBountyActivity userEntry,
            AllianceBountyActivityConf conf, GameLanguage language) {
        
        checkMissionBoardShow(userEntry, conf, language);
        List<ViewAllianceBountyMission> tasks = new ArrayList<>();
        List<String> taskIds = userEntry.getBoardMissions();
        for (int i = 0; i < taskIds.size(); i++) {
            String id = taskIds.get(i);
            AllianceBountyTaskConf c = conf.getTaskConf(id);
            ViewAllianceBountyMission view = getMissionViewFromConf(conf, c, i, language);
            if (id.compareTo(userEntry.getCurrentMission()) == 0) {
                view.status = userEntry.getCurrentStatus();
                view.currentValue = userEntry.getCurrentValue();
                view.missionLeftTime = Math.max(0, userEntry.getMissionDeadline() - Time.nowInt());
            }
            tasks.add(view);
        }
        return tasks;
    }

    public void checkMissionBoardShow(UserAllianceBountyActivity userEntry, AllianceBountyActivityConf conf, GameLanguage language) {
        if (StringUtil.isNullOrTrimEmpty(userEntry.getCurrentMission()) && userEntry.getCurrentStatus() != GameEnums.AllianceBountyMissionStatus.waiting.id()) {
            userEntry.setCurrentStatus(GameEnums.AllianceBountyMissionStatus.waiting.id());
        }
        if (!StringUtil.isNullOrTrimEmpty(userEntry.getCurrentMission()) && userEntry.getCurrentMissionIndex() == -1) {
            LoggerService.debug("AllianceBountyActivityManager checkMissionBoardShow userId {} wrong current mission board: currentMission {} boardMssions {}",
                    userEntry.getUserId(), userEntry.getCurrentMission(), userEntry.getBoardMissions());
            String currentTaskId = userEntry.getCurrentMission();
            List<String> missions = userEntry.getBoardMissions();
            AllianceBountyTaskConf current = conf.getTaskConf(currentTaskId);
            Assertion.notNull(current, RPCErrorType.ErrorDataError,
                    "userId="+userEntry.getUserId()+" current mission="+userEntry.getCurrentMission()+" task conf == null");
            for (int i = 0; i < missions.size(); i++) {
                String taskId = missions.get(i);
                AllianceBountyTaskConf c = conf.getTaskConf(taskId);
                Assertion.notNull(c, RPCErrorType.ErrorDataError, "userId="+userEntry.getUserId()+" mission="+taskId+" task conf == null");
                if ( conf.getTaskLevel(current.getStar()).equals(conf.getTaskLevel(c.getStar())) ) {
                    missions.set(i, currentTaskId);
                    userEntry.setBoardMissions(missions);
                    LoggerService.debug("AllianceBountyActivityManager checkMissionBoardShow userId {} remove mission {} set mission board to: {}",
                            userEntry.getUserId(), taskId, userEntry.getBoardMissions());
                    break;
                }
            }
        }
        int now = Time.nowInt();
        if (needAutoRefreshBoard(userEntry, conf, now)) { // 自动刷新
            Map<Integer, Map<String, Integer>> decayMap = AllianceBountyActivityService.instance.getUserDecayTaskMap(userEntry, conf);
            if (StringUtil.isNullOrTrimEmpty(userEntry.getCurrentMission())) {
                userEntry.setBoardMissions(refreshMissionBoardIds(conf, language, decayMap));
                LoggerService.debug("AllianceBountyActivityManager checkMissionBoardShow userId {} auto refresh mission board to: {}",
                        userEntry.getUserId(), userEntry.getBoardMissions());
            } else {
                userEntry.setBoardMissions(refreshMissionBoardIdsExceptOne(userEntry, conf, language, decayMap));
                LoggerService.debug("AllianceBountyActivityManager checkMissionBoardShow userId {} auto refresh mission board to: {}",
                        userEntry.getUserId(), userEntry.getBoardMissions());
            }
            userEntry.setLastUpdateMissionBoard(now);
        }
        int taskRequirement = conf.getTaskRequirement(userEntry.getCurrentMission());
        if (taskRequirement > 0
                && userEntry.getCurrentStatus() == GameEnums.AllianceBountyMissionStatus.accepted.id()) {
            if (userEntry.getMissionDeadline() < now || now > conf.getBase().getEndTime()) {
                userEntry.setCurrentStatus(GameEnums.AllianceBountyMissionStatus.overtime.id());
            }   
        }
        AllianceBountyActivityService.instance.update(userEntry);
    }
    
    private boolean needAutoRefreshBoard(UserAllianceBountyActivity userEntry, AllianceBountyActivityConf conf, int now) {
        int lastAutoUpdate = userEntry.getLastUpdateMissionBoard();
        int lastNext = conf.getMissionBoardNextRefreshTimestamp(lastAutoUpdate);
        if (now >= lastNext && now < conf.getBase().getEndTime()) {
            return true;
        }
        return false;
    }
    
    public ViewAllianceBountyMission getMissionViewFromConf(AllianceBountyActivityConf conf, AllianceBountyTaskConf c, int index, GameLanguage language) {
        ViewAllianceBountyMission view = new ViewAllianceBountyMission();
        view.bountyTaskId = c.bountyTaskId;
        view.bountyTaskTypeId = c.bountyTaskTypeId;
        view.star = c.star;
        view.requirement = c.requirement;
        view.bounty = c.bounty;
        view.taskTime = c.taskTime;
        view.currentValue = 0;
        view.missionLeftTime = c.getTaskTime();
        view.jumpId = c.getTaskJumpId();
        view.index= index;
        view.status = GameEnums.AllianceBountyMissionStatus.waiting.id();
        view.title = conf.getTaskDescByTypeId(c.bountyTaskTypeId, language);
        view.content = conf.getTaskDetailByTypeId(c.bountyTaskTypeId, language);
        view.pic = conf.getTaskPicByTypeId(c.bountyTaskTypeId);
        return view;
    }
    
    public void recordBounty(long userId, int type, int addValue) {
        AllianceBountyActivityConf conf = getCurrentViewConf();
        if (conf == null || !conf.isValid()) {
            return;
        }
        WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
        Assertion.notNull(user, RPCErrorType.ErrorDataError, "no such user, userId=" + userId);
        UserAllianceBountyActivity userEntry = AllianceBountyActivityService.instance
                .findUserAllianceBountyActivity(userId, conf.getBase().getId());
        
        if (userEntry == null || 
                userEntry.getAllianceBoundStatus() != GameEnums.AllianceBountyBoundStatus.success.id() ||
                StringUtil.isNullOrTrimEmpty(userEntry.getCurrentMission()) ||
                conf.getTaskConf(userEntry.getCurrentMission()) == null) {
            return;
        }
        
        String currentTaskTypeId = conf.getTaskConf(userEntry.getCurrentMission()).getTaskTypeId();
        String taskTypeId = conf.getTaskTypeById(type);
        LoggerService.debug("AllianceBountyActivityManager record task:taskTypeId:{},currentTaskTypeId:{}",taskTypeId,  currentTaskTypeId);
        if (!StringUtil.isNullOrTrimEmpty(taskTypeId) && org.apache.commons.lang.StringUtils.equalsIgnoreCase(currentTaskTypeId.trim(), taskTypeId.trim())) {
            int taskRequirement = conf.getTaskRequirement(userEntry.getCurrentMission());
            if (taskRequirement > 0
                    && userEntry.getCurrentStatus() == GameEnums.AllianceBountyMissionStatus.accepted.id()) {
                
                if (userEntry.getMissionDeadline() < Time.nowInt()) {
                    userEntry.setCurrentStatus(GameEnums.AllianceBountyMissionStatus.overtime.id());
                }
                else {
                    userEntry.setCurrentValue(Math.min(userEntry.getCurrentValue() + addValue, taskRequirement));
                    if (userEntry.getCurrentValue() == taskRequirement) {
                        userEntry.setCurrentStatus(GameEnums.AllianceBountyMissionStatus.completed.id());
                        CommonResponse.getUpdate(userId).actTips = ActivityTipService.getTips(userId);
                    }
                }
                AllianceBountyActivityService.instance.update(userEntry);
            }
        }
    }
    
    public void recordTaskDecay(long userId, RPCAction rpc) {
        AllianceBountyActivityConf conf = getCurrentViewConf();
        if (conf == null || !conf.isValid()) {
            return;
        }
        Set<String> decayTaskTypes = conf.getDecayTaskTypes(rpc);
        for (String taskType : decayTaskTypes) {
            AllianceBountyProbDecay entry = AllianceBountyActivityService.instance.findOrCreateAllianceBountyProbDecay(userId, conf.getBase().getId(), GameEnums.AllianceBountyTaskDecayType.decay.id(), taskType);
            entry.setRequestCount(entry.getRequestCount() + 1);
            AllianceBountyActivityService.instance.update(entry);
            LoggerService.debug("recordTaskDecay userId="+userId+" activityId="+conf.getBase().getId()+" taskType="+taskType+" count="+entry.getRequestCount());
        }
    }
    
    public void updateMissionStatusWhenQuitAlliance(long userId, long allianceId) {
        AllianceBountyActivityConf conf = getCurrentViewConf();
        if (conf == null || !conf.isValid()) {
            return;
        }
        UserAllianceBountyActivity userEntry = AllianceBountyActivityService.instance
                .findUserAllianceBountyActivity(userId, conf.getBase().getId());
        
        if (userEntry != null && userEntry.getAllianceId() == allianceId && 
                userEntry.getCurrentStatus() == GameEnums.AllianceBountyMissionStatus.accepted.id()) {
            userEntry.setCurrentMission("");
            userEntry.setCurrentValue(0);
            userEntry.setCurrentStatus(GameEnums.AllianceBountyMissionStatus.waiting.id());
            userEntry.setAllianceBoundStatus(GameEnums.AllianceBountyBoundStatus.quitAlliance.id());
            AllianceBountyActivityService.instance.update(userEntry);
        }
    }
    
    public Integer getRankServerGroupId(long activityId, int serverId) {
        Map<Integer, Integer> servers = serverGroups.get(activityId);
        if (servers == null) {
            return null;
        }
        if (servers.containsKey(serverId)) {
            return servers.get(serverId);
        }
        return null;
    }

    public List<Integer> getRankServerGroup(long activityId, int serverId) {
        Map<Integer, Integer> servers = serverGroups.get(activityId);
        if (servers == null) {
            return null;
        }
        Integer groupId = getRankServerGroupId(activityId, serverId);
        if (groupId == null) {
            return null;
        }
        List<Integer> groups = Lists.newArrayList();
        for (Entry<Integer, Integer> entry : servers.entrySet()) {
            if (entry.getValue().equals(groupId)) {
                groups.add(entry.getKey());
            }
        }
        return groups;
    }

    private void updateServerGroup(AllianceBountyActivityConf conf) {
        if (serverGroups.containsKey(conf.getBase().getId())) {
            serverGroups.remove(conf.getBase().getId());
        }
        if (serverIds.containsKey(conf.getBase().getId())) {
            serverIds.remove(conf.getBase().getId());
        }

        JdbcDBTool activityDBTool = GameStorageManager.getInstance().getActivityDBTool();
        String sql = "select s.server_id from activity_server s, server_loop_open_time t where s.enable=1 and s.server_id=t.server_id and s.activity_id=? ORDER BY s.server_id;";
        List<Integer> ids = Lists.newArrayList();
        activityDBTool.getJdbcTemplate().query(sql, new Object[] { conf.getBase().getId() }, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                while (rs.next()) {
                    ids.add(rs.getInt("server_id"));
                }
                return null;
            }
        });
        serverIds.put(conf.getBase().getId(), ids);
        int lastGroupId = conf.getLastGroupId();
        Map<Integer, Integer> groupMap = new HashMap<>(conf.getServerGroupMap());
        for (int serverId : ids) {
            if (!groupMap.containsKey(serverId)) {
                groupMap.put(serverId, lastGroupId);
            }
        }
        serverGroups.put(conf.getBase().getId(), groupMap);
    }

    @Override
    protected void onAddOrUpdateConf(CommonActivityConf conf) {
        if (conf.getBase().getType() != ActivityType.AllianceBounty) {
            return;
        }
        LoggerService.debug("AllianceBountyActivityManager onAddOrUpdateConf activityId=" + conf.getBase().getId());
        updateServerGroup((AllianceBountyActivityConf) conf);
        long beginTime = conf.getBase().getBeginTime() * Time.Second;
        long preview = conf.getBase().getPreviewTime() * Time.Second; // activity表的preview_time是时间差，不是时间戳
        long previewTime = beginTime - preview;
        long delay = Math.max(0, previewTime - Time.nowLong());
        ScheduleEventManager.instance.submit(new CheckAllianceBountyActivityEvent(conf.getBase().getId(), delay));
    }

    private AllianceBountyEventStatus getEventStatusEntry(long activityId) {
        AllianceBountyActivityConf conf = getActivityConf(activityId);
        if (conf == null) {
            return null;
        }

        int beginTime = conf.getBase().getBeginTime();
        int endTime = conf.getBase().getEndTime();
        AllianceBountyEventStatus statusEntry = AllianceBountyActivityService.instance
                .findOrCreateAllianceBountyEventStatus(activityId, beginTime, endTime);
        return statusEntry;
    }

    public boolean isPreviewMailSent(long activityId) {
        AllianceBountyEventStatus statusEntry = getEventStatusEntry(activityId);
        if (statusEntry == null)
            return true; // 视为已发送过
        return statusEntry.getPreviewMailStatus();
    }

    public void setPreviewMailSent(long activityId) {
        AllianceBountyEventStatus statusEntry = AllianceBountyActivityService.instance
                .findAllianceBountyEventStatus(activityId);
        if (statusEntry == null)
            return;
        statusEntry.setPreviewMailStatus(true);
        AllianceBountyActivityService.instance.getStorageManager().update(statusEntry);
    }

    public boolean isPersonalRewardSent(long activityId) {
        AllianceBountyEventStatus statusEntry = getEventStatusEntry(activityId);
        if (statusEntry == null)
            return true; // 视为已发送过
        return statusEntry.getPersonalRewardStatus();
    }

    public void setPersonalRewardSent(long activityId) {
        AllianceBountyEventStatus statusEntry = AllianceBountyActivityService.instance
                .findAllianceBountyEventStatus(activityId);
        if (statusEntry == null)
            return;
        statusEntry.setPersonalRewardStatus(true);
        AllianceBountyActivityService.instance.getStorageManager().update(statusEntry);
    }
    
    public void setUserPersonalRewardSent(long userId, long activityId) {
        UserAllianceBountyActivity userEntry = AllianceBountyActivityService.instance.findUserAllianceBountyActivity(userId, activityId);
        List<Integer> freeRewards = userEntry.getFreeRewards();
        List<Integer> paidRewards = userEntry.getPaidRewards();
        for (int i = 0; i < freeRewards.size(); i++) {
            if (freeRewards.get(i) == GameEnums.RewardStatus.notReceived.id())
                userEntry.setFreeRewardStatus(i+1, GameEnums.RewardStatus.received.id());
        }
        for (int i = 0; i < paidRewards.size(); i++) {
            if (paidRewards.get(i) == GameEnums.RewardStatus.notReceived.id())
                userEntry.setPaidRewardStatus(i+1, GameEnums.RewardStatus.received.id());
        }
        AllianceBountyActivityService.instance.update(userEntry);
    }
    
    public boolean isAllianceRewardSent(long activityId) {
        AllianceBountyEventStatus statusEntry = getEventStatusEntry(activityId);
        if (statusEntry == null)
            return true; // 视为已发送过
        return statusEntry.getAllianceRewardStatus();
    }

    public void setAllianceRewardSent(long activityId) {
        AllianceBountyEventStatus statusEntry = AllianceBountyActivityService.instance
                .findAllianceBountyEventStatus(activityId);
        if (statusEntry == null)
            return;
        statusEntry.setAllianceRewardStatus(true);
        AllianceBountyActivityService.instance.getStorageManager().update(statusEntry);
    }

    public boolean isStarRankRewardSent(long activityId) {
        AllianceBountyEventStatus statusEntry = getEventStatusEntry(activityId);
        if (statusEntry == null)
            return true; // 视为已发送过
        return statusEntry.getStarRankRewardStatus();
    }

    public void setStarRankRewardSent(long activityId) {
        AllianceBountyEventStatus statusEntry = AllianceBountyActivityService.instance
                .findAllianceBountyEventStatus(activityId);
        if (statusEntry == null)
            return;
        statusEntry.setStarRankRewardStatus(true);
        AllianceBountyActivityService.instance.getStorageManager().update(statusEntry);
    }

    public boolean isStartActivity(long activityId) {
        AllianceBountyEventStatus statusEntry = getEventStatusEntry(activityId);
        if (statusEntry == null)
            return true;
        return statusEntry.getStartStatus();
    }

    public void addPersonalRewardEvent(AllianceBountyActivityConf conf, long delay) {
        if (conf == null) {
            return;
        }
        ScheduleEventManager.instance
                .submit(new AllianceBountySettlePersonalRewardEvent(conf, null, delay, true));
    }

    public void sendPersonalRewardMail(long userId, AllianceBountyActivityConf conf, List<Reward> rewards) {
        long activityId = conf.getBase().getId();
        String mailTitleId = conf.getMailTitleTextId();
        String mailContentId = conf.getMailUnboxContentTextId();
        Mails.sendAllianceBountyActivityMail(MailType.AllianceBountyPersonalReward, userId, activityId, mailTitleId, mailContentId, 0, rewards);
        LoggerService.debug("AllianceBountyActivityManager sendPersonalRewardMail userId {} activity {} reward {}",
                userId, activityId, rewards);
    }

    public void addAllianceRewardEvent(AllianceBountyActivityConf conf, long delay) {
        if (conf == null) {
            return;
        }
        ScheduleEventManager.instance
                .submit(new AllianceBountySettleAllianceRewardEvent(conf, null, delay, true));
    }

    public void sendAllianceRewardMail(long userId, AllianceBountyActivityConf conf, int rank, List<Reward> rewards) {
        long activityId = conf.getBase().getId();
        String mailTitleId = conf.getMailTitleTextId();
        String mailContentId = conf.getMailAllianceContentTextId();
        Mails.sendAllianceBountyActivityMail(MailType.AllianceBountyAllianceReward, userId, activityId, mailTitleId, mailContentId, rank, rewards);
        LoggerService.debug("AllianceBountyActivityManager sendAllianceRewardMail userId {} activity {} reward {}",
                userId, activityId, rewards);
    }

    public void addStarRankRewardEvent(AllianceBountyActivityConf conf, long delay) {
        if (conf == null) {
            return;
        }
        ScheduleEventManager.instance
                .submit(new AllianceBountySettleStarRankRewardEvent(conf, null, delay, true));
    }
    
    public void sendStarRankRewardMail(long userId, AllianceBountyActivityConf conf, int rank, List<Reward> rewards) {
        long activityId = conf.getBase().getId();
        String mailTitleId = conf.getMailTitleTextId();
        String mailContentId = conf.getMailCrossContentTextId();
        Mails.sendAllianceBountyActivityMail(MailType.AllianceBountyStarRankReward, userId, activityId, mailTitleId, mailContentId, rank, rewards);
        LoggerService.debug("AllianceBountyActivityManager sendStarRankRewardMail userId {} activity {} rank {} reward {}",
                userId, activityId, rank, rewards);
    }

    public void addPreviewMailEvent(AllianceBountyActivityConf conf, long delay) {
        if (conf == null) {
            return;
        }
        ScheduleEventManager.instance.submit(new AllianceBountyPreviewEvent(conf, delay, null, true));
    }

    public void sendPreviewMail(long userId, AllianceBountyActivityConf conf) {
        if (conf == null) {
            return;
        }
        String mailTitleId = conf.getMailTitleTextId();
        String mailContentId = conf.getMailPreviewContentTextId();
        int mainMembers = conf.getAllianceMinMembers();
        List<Reward> rewards = conf.getPreviewMailRewards();
        Mails.sendAllianceBountyActivityMail(MailType.AllianceBountyPreview, userId, conf.getBase().getId(), mailTitleId, mailContentId, mainMembers, rewards);
    }
    
    public void matchActivityEvent(long activityId, long delay) {
        ScheduleEventManager.instance.submit(new AllianceBountyActivityMatchServerEvent(activityId, delay));
    }

    private CrossAllianceBountyServer initServerMatch(long activityId, List<Integer> serverGroup) {
        CrossAllianceBountyServer server = new CrossAllianceBountyServer();
        server.setActivityId(activityId);
        server.setServerGroup(serverGroup);
        AllianceBountyActivityService.instance.createCrossEntry(server);

        // 重新获取server记录
        server = AllianceBountyActivityService.instance.findCrossAllianceBountyServer(activityId, serverGroup.get(0));
        return server;
    }
    
    public void matchServer(AllianceBountyActivityConf conf, CrossAllianceBountyServer server) {
        long activityId = conf.getBase().getId();
//        CrossAllianceBountyServer server = AllianceBountyActivityService.instance
//                .findCrossAllianceBountyServer(activityId, serverGroup.get(0));
//        if (server == null) {
//            server = initServerMatch(activityId, serverGroup);
//        }
        List<Integer> serverGroup = server.getServerGroup();
        Map<Long, CrossAllianceInfo> allianceMap = Maps.newHashMap();
        int activeTime = Time.nowInt() - conf.getActiveUserTime() * Time.DailyTime;
        int activeCount = conf.getActiveUserCount();
        for (int serverId : serverGroup) {
            try {
                LoggerService.debug("AllianceBountyActivityManager activityId="+activityId+" try match serverId="+serverId);
                JdbcDBTool dbTool = GameStorageManager.getInstance().getDbToolByServerId(serverId);
                if (dbTool == null) {
                    LoggerService.error("AllianceBountyActivityManager activityId="+activityId+" matchServer serverId="+serverId+" dbTool == null");
                    continue;
                }
                dbTool.getJdbcTemplate().query(
                        "select m.alliance_id, count(m.alliance_id) cnt, SUM(u.troop+u.building+u.academy_tech+u.defence+u.equip+u.pure+u.pet+u.badge+u.hero+u.zombie_gene) power "
                        + "from alliance_member m, user_power_stat u, "
                        + "(select alliance_id, count(alliance_id) cnt from user_info where last_sync_time >= ? GROUP BY alliance_id HAVING cnt >= ?) a "
                        + "where a.alliance_id > 0 and a.alliance_id = m.alliance_id and m.user_id=u.user_id GROUP BY m.alliance_id HAVING cnt >= ?;",
                        new Object[] { activeTime, activeCount, conf.getAllianceMinMembers() }, new ResultSetExtractor() {
//                dbTool.getJdbcTemplate().query(
//                        "select m.alliance_id, count(m.alliance_id) cnt, SUM(u.troop+u.building+u.academy_tech+u.defence+u.equip+u.pure+u.pet+u" +
//                                ".badge+u.hero+u.zombie_gene) power "
//                                + "from alliance_member m, user_power_stat u where m.user_id=u.user_id GROUP BY m.alliance_id HAVING cnt >= ?;",
//                        new Object[] { conf.getAllianceMinMembers() }, new ResultSetExtractor() {
                            
                            @Override
                            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                                while (rs.next()) {
                                    CrossAllianceInfo alliance = new CrossAllianceInfo();
                                    alliance.setId(rs.getLong("alliance_id"));
                                    alliance.setServerId(serverId);
                                    alliance.setPower(rs.getLong("power"));
                                    allianceMap.put(alliance.getId(), alliance);
                                }
                                return null;
                            }

                        });

            } catch (Exception e) {
                e.printStackTrace();
                LoggerService.error("AllianceBountyActivityManager matchServer {} error", serverId);
            }
        }   
        List<CrossAllianceBountyMatch> matches = AllianceBountyActivityService.instance.findCrossAllianceBountyMatchByServerGroupId(activityId, server.getId());
        for (CrossAllianceBountyMatch match : matches) {
            for (long allianceId : match.getAlliGroup()) {
                allianceMap.remove(allianceId);
            }
        }
        List<CrossAllianceInfo> alliances = Lists.newArrayList(allianceMap.values());
        alliances.sort(new Comparator<CrossAllianceInfo>() {

            @Override
            public int compare(CrossAllianceInfo o1, CrossAllianceInfo o2) {
                if (o1.getPower() == o2.getPower()) {
                    if (o1.getServerId() == o2.getServerId()) {
                        return o2.getId() >= o1.getId() ? -1 : 1;
                    }
                    return o2.getServerId() >= o1.getServerId() ? -1 : 1;
                }
                return o1.getPower() >= o2.getPower() ? -1 : 1;
            }
        });   
        int matchAllianceNumber = conf.getMatchAllianceNumber();
        for (int i = 0; i < alliances.size(); i = i + matchAllianceNumber) {
            List<Long> alliGroup = Lists.newArrayList();
            List<Long> alliPower = Lists.newArrayList();
            for (int j = 0; j < matchAllianceNumber; j++) {
                if (i + j >= alliances.size()) {
                    break;
                }
                alliGroup.add(alliances.get(i + j).getId());
                alliPower.add(alliances.get(i + j).getPower());
            }
            CrossAllianceBountyMatch match = new CrossAllianceBountyMatch();
            match.setActivityId(conf.getBase().getId());
            match.setServerGroupId(server.getId());
            match.setAlliGroup(alliGroup);
            match.setAlliPower(alliPower);
            AllianceBountyActivityService.instance.createCrossEntry(match);
        }
        for (int serverId : serverGroup) {
            LoggerService.debug("AllianceBountyActivityManager activityId="+activityId+" try get dbTool serverId="+serverId);
            JdbcDBTool dbTool = GameStorageManager.getInstance().getDbToolByServerId(serverId);
            if (dbTool == null) {
                LoggerService.error("AllianceBountyActivityManager activityId="+activityId+" try get serverId="+serverId+" dbTool == null");
                continue;
            }
            AllianceBountyEventStatus statusEntry = dbTool.findUniqueBy(AllianceBountyEventStatus.class, "activity_id", activityId);
            if (statusEntry == null || statusEntry.getStartStatus()) {
                LoggerService.debug("AllianceBountyActivityManager activityId="+activityId+" matchServer serverId="+serverId+" statusEntry == null or already started.");
                continue;
            }
            statusEntry.setStartStatus(true);
            dbTool.update(statusEntry);
            LoggerService.debug("AllianceBountyActivityManager activityId="+activityId+" serverId="+serverId+" startStatus=true");
        } 
    }
    
    public void matchServer(long activityId) {
        AllianceBountyActivityConf conf = getActivityConf(activityId);
        if (conf == null) {
            return;
        }
        CrossAllianceBountyServer server = AllianceBountyActivityService.instance
                .findCrossAllianceBountyServer(activityId, ConstantConfig.server_id);
        if (server == null) {
            return;
        }
        int matchServerId = 0;
        for (int serverId : server.getServerGroup()) {
            ViewServerInfo view = GSService.instance.getServerInfo(serverId);
            if (view != null && GSService.instance.serverIsValid(serverId)) {
                matchServerId = serverId;
                break;
            }
        }
        if (matchServerId == ConstantConfig.server_id) {
            matchServer(conf, server);
        }
    }
    
    public int getRewardTips(UserAllianceBountyActivity userEntry, AllianceBountyActivityConf conf) {
        if (!conf.isValid()) {
            return GameEnums.AllianceBountyRewardTips.noReward.id();
        }
        boolean mission = false;
        boolean personal = false;
        if (userEntry.getCurrentStatus() == GameEnums.AllianceBountyMissionStatus.completed.id()) {
            mission = true;
        }
        int level = conf.getPersonalRewardsLevel(userEntry.getBountyTotal());
        for (int i = 1; i <= level; i++) {
            if (userEntry.getFreeRewardStatus(i) == GameEnums.RewardStatus.notReceived.id() ||
                    userEntry.getPaidRewardStatus(i) == GameEnums.RewardStatus.notReceived.id()) {
                personal = true;
                break;
            }
        }
        if (mission && personal) return GameEnums.AllianceBountyRewardTips.both.id();
        if (mission) return GameEnums.AllianceBountyRewardTips.missionReward.id();
        if (personal) return GameEnums.AllianceBountyRewardTips.personalReward.id();
        return GameEnums.AllianceBountyRewardTips.noReward.id();
    }
    
    public List<Long> getActTips(long userId) {
        List<Long> result = new ArrayList<>();
        AllianceBountyActivityConf conf = getCurrentConf();
        if (conf == null || !conf.isValid()) {
            return result;
        }
        UserAllianceBountyActivity userEntry = AllianceBountyActivityService.instance.findUserAllianceBountyActivity(userId, conf.getBase().getId());
        if (userEntry == null) {
            return result;
        }
        int level = conf.getPersonalRewardsLevel(userEntry.getBountyTotal());
        boolean unbox = false;
        for (int i = 1; i <= level; i++) {
            if (userEntry.getFreeRewardStatus(i) == GameEnums.RewardStatus.notReceived.id() ||
                    userEntry.getPaidRewardStatus(i) == GameEnums.RewardStatus.notReceived.id()) {
                unbox = true;
                break;
            }
        }
        if (userEntry.getCurrentStatus() == GameEnums.AllianceBountyMissionStatus.completed.id() || unbox) {
            result.add(conf.getBase().getId());
            result.add(1L);
        }
        return result;
    }
    
    public String gmtAddScore(long userId, int addScore) {
        AllianceBountyActivityConf conf = getCurrentConf();
        if (conf == null || !conf.isValid()) {
            return "目前没有正在进行的联盟赏金活动， conf == null";
        }
        long activityId = conf.getBase().getId();
        UserAllianceBountyActivity userEntry = AllianceBountyActivityService.instance.findUserAllianceBountyActivity(userId, activityId);
        if (userEntry == null) {
            return "没有找到userId="+userId+"的玩家信息，玩家目前未参加联盟赏金活动";
        }
        if (userEntry.getAllianceId() == 0) {
            return "userId="+userId+"的玩家没有绑定的联盟，不能参加本次联盟赏金活动";
        }
        userEntry.setBountyTotal(userEntry.getBountyTotal() + addScore);
        AllianceBountyActivityManager.instance.updateRewardStatus(userEntry, conf);
        AllianceBountyActivityService.instance.update(userEntry);
        AllianceBountyActivityService.instance.recordCrossAllianceBounty(userId, userEntry.getAllianceId(), (long) addScore);
        LoggerService.debug("AllianceBountyActivityManager gmtAddScore userId="+userId+" addScore="+addScore);
        return "succeed";
    }
    
    class CrossAllianceInfo {
        long id;
        int serverId;
        long power;

        public CrossAllianceInfo() {
        }

        public void setId(long id) {
            this.id = id;
        }

        public long getId() {
            return id;
        }

        public void setServerId(int serverId) {
            this.serverId = serverId;
        }

        public int getServerId() {
            return serverId;
        }

        public void setPower(long power) {
            this.power = power;
        }

        public long getPower() {
            return power;
        }
    }
}
