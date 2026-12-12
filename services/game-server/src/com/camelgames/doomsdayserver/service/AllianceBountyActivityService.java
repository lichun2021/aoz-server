package com.camelgames.doomsdayserver.service;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.*;
import com.camelgames.doomsdayserver.bean.activity.common.*;
import com.camelgames.doomsdayserver.bean.activity.user.UserAllianceBountyActivity;
import com.camelgames.doomsdayserver.bean.mail.AllianceBountyActivityMail;
import com.camelgames.doomsdayserver.bean.mail.BroadcastMail;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.cross.bean.CrossAllianceBounty;
import com.camelgames.doomsdayserver.cross.bean.CrossAllianceBountyMatch;
import com.camelgames.doomsdayserver.cross.bean.CrossAllianceBountyServer;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCAllianceBountyUserCrossRank;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAllianceBountyAlliance;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAllianceBountyCrossStarUserRank;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAllianceBountyMemberContribution;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAllianceBountyMission;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.schedule.AllianceBountyActivityBatchRecordEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.activity.ActivityService;
import com.camelgames.doomsdayserver.service.activity.common.AllianceBountyActivityManager;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import java.util.*;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class AllianceBountyActivityService {
    public static AllianceBountyActivityService instance;
    private GameStorageManager storageManager;

    private ConcurrentHashMap<Long, List<ViewAllianceBountyCrossStarUserRank>> ranking = new ConcurrentHashMap<>();
    private long lastRefreshRankTime = 0;
    private static final int REFRESH_RANK_SECONDS = 10;
    private static final long REFRESH_RANK_INTERVAL = Time.Second * REFRESH_RANK_SECONDS;
    private static final String logName = "allianceBountyTaskStatistic";
    private static int broadcast_valid_time = 3600 * 24;
    
    public AllianceBountyActivityService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public JdbcDBTool getCrossWriteDbTool() {
        return GameStorageManager.getInstance().getCrossKingdomWarDbTool();
    }

    public JdbcDBTool getCrossReadDbTool() {
        return GameStorageManager.getInstance().getReadCrossKingdomWarDbTool();
    }

    public boolean update(EntryObject entry) {
        return storageManager.update(entry);
    }

    public boolean create(EntryObject entry) {
        return storageManager.create(entry);
    }

    public List<UserAllianceBountyActivity> getUserAllianceBounty(long activityId) {
        return storageManager.getDbTool().queryList(
                "select * from " + UserAllianceBountyActivity.EntryTableName + " where activity_id=?;",
                UserAllianceBountyActivity.class, new Object[] { activityId });
    }

    /**
     * 获取活动结束后未领取的个人赏金奖励
     * 
     * @param activityId
     * @return <userId, rewards>
     */
    public Map<Long, List<Reward>> getUnreceivePersonalReward(long activityId) {
        Map<Long, List<Reward>> rewards = Maps.newHashMap();
        AllianceBountyActivityConf conf = AllianceBountyActivityManager.instance.getActivityConf(activityId);
        if (conf == null) {
            LoggerService.debug("AllianceBountyActivityService getUnreceivePersonalReward activity {} null",
                    activityId);
            return rewards;
        }
        List<AllianceBountyPersonalRewardConf> rewardConfs = conf.getPersonalRewardConfs();
        List<UserAllianceBountyActivity> list = getUserAllianceBounty(activityId);
        for (UserAllianceBountyActivity entry : list) {
            if (!WorldUserManager.getInstance().isLocalUser(entry.getUserId())) {
                LoggerService.debug("AllianceBountyActivityService getUnreceivePersonalReward activity {} user {} not in local server", activityId, entry.getUserId());
                 continue;
            }
            List<Reward> reward = Lists.newArrayList();
            for (AllianceBountyPersonalRewardConf rewardConf : rewardConfs) {
                if (entry.getBountyTotal() >= rewardConf.getBounty()) {
                    if (entry.getFreeRewardStatus(rewardConf.getLevel()) == GameEnums.RewardStatus.notReceived.id()) {
                        reward = RewardUtil.combine(reward, rewardConf.getFreeRewards());
                    }
                    if (entry.getBuyAdvancedReward() &&
                            entry.getPaidRewardStatus(rewardConf.getLevel()) == GameEnums.RewardStatus.notReceived.id()) {
                        reward = RewardUtil.combine(reward, rewardConf.getPaidRewards());
                    }
                }
            }
            if (!reward.isEmpty()) {
                rewards.put(entry.getUserId(), reward);
            }
        }
        return rewards;
    }

    /**
     * 获取活动结束后联盟竞赛排名奖励
     * 
     * @param activityId
     * @return <allianceId, rewards>
     */
    private Map<Long, Map<Integer, List<Reward>>> getAllianceMatchReward(long activityId) {
        Map<Long, Map<Integer, List<Reward>>> rewards = Maps.newHashMap();
        AllianceBountyActivityConf conf = AllianceBountyActivityManager.instance.getActivityConf(activityId);
        if (conf == null) {
            LoggerService.debug("AllianceBountyActivityService getAllianceMatchReward activity {} null", activityId);
            return rewards;
        }
        List<CrossAllianceBounty> list = getCrossAllianceBounty(activityId);
        if (list == null || list.size() == 0) {
            LoggerService.debug(
                    "AllianceBountyActivityService getAllianceMatchReward getCrossAllianceBounty activity = {} error",
                    activityId);
            return rewards;
        }

        for (CrossAllianceBounty entry : list) {
            if (entry.getServerId() != ConstantConfig.server_id) {
                continue;
            }
            long matchGroupId = entry.getMatchGroupId();
            long totalBounty = 0l;
            List<CrossAllianceBounty> alliGroup = findCrossAllianceBountyByMatchGroupId(matchGroupId);
            if (alliGroup == null || alliGroup.size() == 0) {
                LoggerService.debug(
                        "AllianceBountyActivityService getAllianceMatchReward findCrossAllianceBountyByMatchGroupId match_group_id = {} error",
                        matchGroupId);
                continue;
            }

            alliGroup = alliGroup.stream().sorted(Comparator.comparingLong(CrossAllianceBounty::getBounty).reversed().thenComparing(CrossAllianceBounty::getLastUpdateTime)).collect(Collectors.toList());
            /*alliGroup.sort(new Comparator<CrossAllianceBounty>() {
                @Override
                public int compare(CrossAllianceBounty o1, CrossAllianceBounty o2) {
                    if (o1.getBounty() == o2.getBounty()) {
                        return o1.getLastUpdateTime()<o2.getLastUpdateTime()? -1 : 1;
                    }
                    return o1.getBounty() > o2.getBounty() ? -1 : 1;
                }
            });*/
            int rank = 0;
            for (int i = 0; i < alliGroup.size(); i++) {
                CrossAllianceBounty alli = alliGroup.get(i);
                if (alli.getAllianceId() == entry.getAllianceId()) {
                    rank = i;
                }
                totalBounty += alli.getBounty();
            }
            AllianceBountyAllianceRewardConf rewardConf = conf.getAllianceRewardConf(totalBounty, rank);
            if (rewardConf == null) {
                LoggerService.debug(
                        "AllianceBountyActivityService getAllianceMatchReward getAllianceRewardConf activity {} totalBounty {} rank {} error",
                        activityId, totalBounty, rank);
                continue;
            }
            Map<Integer, List<Reward>> record = Maps.newHashMap();
            record.put(rank+1, rewardConf.getRewards());
            rewards.put(entry.getAllianceId(), record);
        }
        return rewards;
    }

    /**
     * 获取活动结束后给玩家发放的联盟竞赛排名奖励
     * 
     * @param activityId
     * @return <userId, <rank, reward>>
     */
    public Map<Long, Map<Integer, List<Reward>>> getAllianceMatchUserReward(long activityId) {
        Map<Long, Map<Integer, List<Reward>>> userReward = Maps.newHashMap();
        Map<Long, Map<Integer, List<Reward>>> allianceMatchReward = getAllianceMatchReward(activityId);
        if (allianceMatchReward.size() == 0) {
            return userReward;
        }
        for (Entry<Long, Map<Integer, List<Reward>>> entry : allianceMatchReward.entrySet()) {
            long allianceId = entry.getKey();
            List<UserAllianceBountyActivity> users = storageManager.getDbTool().findBy(UserAllianceBountyActivity.class,
                    new String[] {"activity_id", "alliance_id"}, new Object[] {activityId, allianceId} );
            Map<Integer, List<Reward>> rankReward = entry.getValue();
            for (Entry<Integer, List<Reward>> record : rankReward.entrySet()) {
                int rank = record.getKey();
                List<Reward> reward = record.getValue();
                if (reward != null && !reward.isEmpty()) {
                    for (UserAllianceBountyActivity user : users) {
                        if (user.getBountyTotal() > 0) {
                            Map<Integer, List<Reward>> result = Maps.newHashMap();
                            result.put(rank, Collections.unmodifiableList(reward));
                            userReward.put(user.getUserId(), result);
                        }
                    }
                }
            }
        }
        return userReward;
    }
    
    /**
     * 获取星球排行个人奖励
     * @param activityId
     * @return
     */
    public Map<Long, Map<Integer, List<Reward>>> getStarRankUserReward(long activityId) {
        Map<Long, Map<Integer, List<Reward>>> userReward = Maps.newLinkedHashMap();
        AllianceBountyActivityConf conf = AllianceBountyActivityManager.instance.getActivityConf(activityId);
        if (conf == null) {
            LoggerService.debug("AllianceBountyActivityService getStarRankUserReward activity {} null", activityId);
            return userReward;
        }
        List<ViewAllianceBountyCrossStarUserRank> ranks = ranking.get(activityId);
        for (ViewAllianceBountyCrossStarUserRank rank : ranks) {
            if (rank.serverId.equals(GameUtility.transferServerIdStrByDataServerId(ConstantConfig.server_id))) {
                if (!WorldUserManager.getInstance().isLocalUser(rank.userId)) {
                    LoggerService.debug("AllianceBountActivityService getStarRankUserReward activity {} user {} not in local server", activityId, rank.userId);
                     continue;
                }
                AllianceBountyUserCrossRankConf rankConf = conf.getUserCrossRankConf(rank.commonRankIndex + 1);
                if (rankConf != null) {
                    Map<Integer, List<Reward>> record = Maps.newHashMap();
                    if (rankConf.getRewards() != null && !rankConf.getRewards().isEmpty()) {
                        record.put(rank.commonRankIndex + 1, rankConf.getRewards());
                        userReward.put(rank.userId, record);
                    }
                }
            }
        }
        return userReward;
    }

    public List<CrossAllianceBounty> getCrossAllianceBounty(long activityId) {
        return getCrossWriteDbTool().findBy(CrossAllianceBounty.class, new String[] { "activity_id" },
                new Object[] { activityId });
    }

    public UserAllianceBountyActivity findUserAllianceBountyActivity(long userId, long activityId) {
        return ActivityService.instance.getUserActivityByActivityId(UserAllianceBountyActivity.class, userId,
                activityId);

    }
    
    public UserAllianceBountyActivity findOrCreateUserAllianceBountyActivity(long userId, long currentAllianceId,
            AllianceBountyActivityConf conf) {
        UserAllianceBountyActivity userEntry = ActivityService.instance
                .getUserActivityByActivityId(UserAllianceBountyActivity.class, userId, conf.getBase().getId());
        if (userEntry == null) {
            removeOldProDecay(userId, conf.getBase().getId());
            
            int now = Time.nowInt();
            userEntry = new UserAllianceBountyActivity();
            userEntry.setUserId(userId);
            userEntry.setActivityId(conf.getBase().getId());
            userEntry.setEnterTime(Time.nowLong());
            
            int status = currentAllianceId == 0 ? GameEnums.AllianceBountyBoundStatus.noAlliance.id()
                    : isJoinAllianceAfterActivityBegin(userId, conf) ? GameEnums.AllianceBountyBoundStatus.noAlliance.id() :
                        GameEnums.AllianceBountyBoundStatus.success.id();
            userEntry.setAllianceBoundStatus(status);
            userEntry.setAllianceId(status == GameEnums.AllianceBountyBoundStatus.success.id() ? currentAllianceId : 0);
            userEntry.setBountyTotal(0);
            userEntry.setBountyMojo(0);
            userEntry.setBuyAdvancedReward(false);

            userEntry.setDailyMissionRemain(conf.getDailyMissionCount());
            userEntry.setLastUpdateMissionRemain(now);
            userEntry.setBuyMissionCount(0);
            userEntry.setLastUpdateBuyMissionCount(now);
            userEntry.setRefreshMissionCount(0);
            userEntry.setLastUpdateRefreshMissionCount(now);
            userEntry.setBoardMissions(conf.initMissionBoardIds(null));
            userEntry.setLastUpdateMissionBoard(now);

            userEntry.setCurrentMission("");
            userEntry.setCurrentValue(0);
            userEntry.setCurrentStatus(GameEnums.AllianceBountyMissionStatus.waiting.id());
            userEntry.setMissionDeadline(0);
            userEntry.setMissionAccepted(0);
            userEntry.setMissionCompleted(0);
            userEntry.setMissionOvertime(0);
            userEntry.setMissionWaived(0);

            userEntry.setFreeRewards(conf.initPersonalRewardStatus());
            userEntry.setPaidRewards(conf.initPersonalRewardStatus());
            userEntry.setThumbFromUsers(new LinkedHashMap<>());
            userEntry.setThumbCount(0);
            this.create(userEntry);
        }
        else {
            if (currentAllianceId == 0 && userEntry.getAllianceId() != 0) {
                userEntry.setAllianceBoundStatus(GameEnums.AllianceBountyBoundStatus.quitAlliance.id());
                this.update(userEntry);
            }
            else if (currentAllianceId != userEntry.getAllianceId() && userEntry.getAllianceId() != 0) {
                userEntry.setAllianceBoundStatus(GameEnums.AllianceBountyBoundStatus.notInBoundAlliance.id());
                this.update(userEntry);
            }
            else if (currentAllianceId == userEntry.getAllianceId() && 
                    userEntry.getAllianceId() != 0 && 
                    userEntry.getAllianceBoundStatus() != GameEnums.AllianceBountyBoundStatus.success.id()) {
                userEntry.setAllianceBoundStatus(GameEnums.AllianceBountyBoundStatus.success.id());
                this.update(userEntry);
            }
        }
        return userEntry;
    }
    
    private void removeOldProDecay(long userId, long activityId) {
        List<AllianceBountyProbDecay> entries = storageManager.query(AllianceBountyProbDecay.class, userId);
        for (AllianceBountyProbDecay entry : entries) {
            if (entry.getActivityId() != activityId) {
                storageManager.delete(entry);
            }
        }
    }
    
    public AllianceBountyProbDecay findOrCreateAllianceBountyProbDecay(long userId, long activityId, int decayType, String taskType) {
        Assertion.isTrue(GameEnums.AllianceBountyTaskDecayType.get(decayType) == GameEnums.AllianceBountyTaskDecayType.decay,
                RPCErrorType.ErrorDataError, "user "+userId+" activity "+activityId+" decayType="+decayType+" is null");
        List<AllianceBountyProbDecay> entries = storageManager.query(AllianceBountyProbDecay.class, userId);
        for (AllianceBountyProbDecay entry : entries) {
            if (entry.getActivityId() == activityId && taskType.trim().equalsIgnoreCase(entry.getTaskType().trim())) {
                return entry;
            }
        }
        AllianceBountyProbDecay result = new AllianceBountyProbDecay();
        result.setUserId(userId);
        result.setActivityId(activityId);
        result.setTaskType(taskType);
        result.setRequestCount(0);
        this.create(result);
        return result;
    }
    
    public void createAllianceBountyProbDecay(UserAllianceBountyActivity userEntry, int decayType, String taskId) {
        Assertion.isTrue(GameEnums.AllianceBountyTaskDecayType.get(decayType) == GameEnums.AllianceBountyTaskDecayType.remove,
                RPCErrorType.ErrorDataError, "user "+userEntry.getUserId()+" activity "+userEntry.getActivityId()+" decayType="+decayType+" is null");
        AllianceBountyProbDecay result = new AllianceBountyProbDecay();
        result.setUserId(userEntry.getUserId());
        result.setActivityId(userEntry.getActivityId());
        result.setDecayType(GameEnums.AllianceBountyTaskDecayType.remove.id());
        result.setTaskId(taskId);
        result.setWhenRefresh(userEntry.getTotalRefreshCount());
        this.create(result);
    }
    
    public Map<Integer, Map<String, Integer>> getUserDecayTaskMap(UserAllianceBountyActivity userEntry, AllianceBountyActivityConf conf) {
        Map<Integer, Map<String, Integer>> result = new HashMap<>();
        Map<String, Integer> decay = new HashMap<>();
        Map<String, Integer> remove = new HashMap<>();
        List<AllianceBountyProbDecay> entries = storageManager.query(AllianceBountyProbDecay.class, userEntry.getUserId());
        for (AllianceBountyProbDecay entry : entries) {
            if (entry.getActivityId() == userEntry.getActivityId()) {
                if (entry.getDecayType() == GameEnums.AllianceBountyTaskDecayType.decay.id()) {       
                    decay.put(entry.getTaskType(), entry.getRequestCount());
                }
                else if (entry.getDecayType() == GameEnums.AllianceBountyTaskDecayType.remove.id()) {
                    int interval = conf.getTaskConf(entry.getTaskId()).getRefreshInterval();
                    if (interval > 0 && userEntry.getTotalRefreshCount() - entry.getWhenRefresh() <= interval) {
                        remove.put(entry.getTaskId(), entry.getWhenRefresh());
                    }
                }
            }
        }
        if (!decay.isEmpty()) {
            result.put(GameEnums.AllianceBountyTaskDecayType.decay.id(), decay);
        }
        if (!remove.isEmpty()) {
            result.put(GameEnums.AllianceBountyTaskDecayType.remove.id(), remove);
        }
        return result;
    }
    
    public boolean isJoinAllianceAfterActivityBegin(long userId, AllianceBountyActivityConf conf) {
        int joinTime = AllianceService.instance.getJoinAllianceTime(userId);
        return joinTime >= conf.getBase().getBeginTime();
    }
    
    public List<CrossAllianceBountyMatch> findCrossAllianceBountyMatch(long activityId) {
        List<CrossAllianceBountyMatch> entries = getCrossWriteDbTool().findBy(CrossAllianceBountyMatch.class,
                "activity_id", activityId);
        return entries;
    }
    
    private List<CrossAllianceBountyMatch> cacheMatchList = new ArrayList<>();
    private long lastCacheMatchListTime = 0;

    public List<CrossAllianceBountyMatch> findCrossAllianceBountyRelatedMatchByRead(long activityId) {
        if (Time.nowLong() - lastCacheMatchListTime > 30 * Time.Minute + (int) (Math.random() * 5) * Time.Minute) {
            //reload
            List<CrossAllianceBountyMatch> entries = getCrossReadDbTool().findBy(CrossAllianceBountyMatch.class, "activity_id", activityId);
            CrossAllianceBountyServer server = this.findCrossAllianceBountyServer(activityId, ConstantConfig.server_id);
            List<CrossAllianceBountyMatch> newCacheMatchList = new ArrayList<>();
            if (server != null) {
                for (CrossAllianceBountyMatch m : entries) {
                    if (m.getServerGroupId() == server.getId()) {
                        newCacheMatchList.add(m);
                    }
                }
            }
            cacheMatchList = newCacheMatchList;
            lastCacheMatchListTime = Time.nowLong();
        }
        return cacheMatchList;
    }

    public List<CrossAllianceBountyMatch> findCrossAllianceBountyMatchByServerGroupId(long activityId, long serverGroupId) {
        List<CrossAllianceBountyMatch> entries = findCrossAllianceBountyMatch(activityId);
        List<CrossAllianceBountyMatch> ret = new ArrayList<>();
        if (entries == null || entries.size() == 0) {
            return ret;
        }
        for (CrossAllianceBountyMatch match : entries) {
            if (match.getServerGroupId() == serverGroupId) {
                ret.add(match);
            }
        }
        return ret;
    }
    
    private List<CrossAllianceBountyMatch> updateCrossMatchCache(long activityId) {
        LoggerService.debug("updateCrossMatchCache load cross alliance bounty match from db");
        List<CrossAllianceBountyMatch> matches = Lists.newArrayList();
        List<CrossAllianceBountyMatch> entries = getCrossWriteDbTool().findBy(CrossAllianceBountyMatch.class, "activity_id", activityId);
        CrossAllianceBountyServer server = this.findCrossAllianceBountyServer(activityId, ConstantConfig.server_id);
        if (server != null) {
            LoggerService.debug("updateCrossMatchCache load CrossAllianceBountyServer server group id=" + server.getId());
            for (CrossAllianceBountyMatch m : entries) {
                if (m.getServerGroupId() == server.getId()) {
                    matches.add(m);
                    LoggerService.debug("updateCrossMatchCache match group id=" + m.getId() + " added.");
                }
            }
            AllianceBountyActivityManager.instance.updateCrossMatch(activityId, matches);
        }
        return matches;
    }
    
    public CrossAllianceBountyMatch findCrossAllianceBountyMatch(long allianceId, long activityId) {
        CrossAllianceBountyMatch match = null;
        if (AllianceBountyActivityManager.instance.isStartActivity(activityId)) {
            if (Time.nowLong() - lastCacheMatchListTime > 30 * Time.Minute + (int) (Math.random() * 5) * Time.Minute) {
                updateCrossMatchCache(activityId);
                lastCacheMatchListTime = Time.nowLong();
            }
            List<CrossAllianceBountyMatch> matches = AllianceBountyActivityManager.instance.getCrossMatch(activityId);
            if (matches == null) {
                return match;
            }
            for (CrossAllianceBountyMatch entry : matches) {
                if (entry.getAlliGroup().contains(allianceId)) {
                    match = entry;
                    break;
                }
            }
        }
        return match;
    }

    public List<CrossAllianceBounty> findCrossAllianceBountyByMatchGroupId(long matchGroupId) {
        return getCrossWriteDbTool().findBy(CrossAllianceBounty.class, new String[] { "match_group_id" },
                new Object[] { matchGroupId });
    }

    public CrossAllianceBounty findCrossAllianceBounty(long activityId, long allianceId) {
        List<CrossAllianceBounty> entries = getCrossWriteDbTool().findBy(CrossAllianceBounty.class,
                new String[] { "activity_id", "alliance_id" }, new Object[] { activityId, allianceId });
        if (entries == null || entries.size() == 0) {
            return null;
        }
        CrossAllianceBounty entry = entries.get(0);
        if (entry != null && AllianceBountyActivityManager.instance.isStartActivity(activityId)) {
            if (entry.getServerGroupId() == 0 || entry.getMatchGroupId() == 0) {
                CrossAllianceBountyMatch match = findCrossAllianceBountyMatch(allianceId, activityId);
                if (match != null) {
                    entry.setMatchGroupId(match.getId());
                    entry.setServerGroupId(match.getServerGroupId());
                    updateCrossEntry(entry);
                }
            }
        }
        return entry;
    }

    public int getAllianceMatchStatus(long allianceId, AllianceBountyActivityConf conf) {
        if (allianceId == 0) {
            return GameEnums.AllianceBountyMatchStatus.failed.id();
        }
        if (AllianceBountyActivityManager.instance.isStartActivity(conf.getBase().getId())) {
            CrossAllianceBountyMatch match = findCrossAllianceBountyMatch(allianceId, conf.getBase().getId());
            return match != null ? GameEnums.AllianceBountyMatchStatus.matched.id() : GameEnums.AllianceBountyMatchStatus.failed.id();
        }
        else {
            List<AllianceMember> members = AllianceService.instance.getAllianceMembers(allianceId);
            if (members.size() < conf.getAllianceMinMembers())
                return GameEnums.AllianceBountyMatchStatus.failed.id();
        }
        return GameEnums.AllianceBountyMatchStatus.matching.id();
    }

    public CrossAllianceBountyServer findCrossAllianceBountyServer(long activityId, int serverId) {
        List<CrossAllianceBountyServer> entries = getCrossWriteDbTool().findBy(CrossAllianceBountyServer.class,
                "activity_id", activityId);
        CrossAllianceBountyServer server = null;
        if (entries == null || entries.size() == 0) {
            return server;
        }
        for (CrossAllianceBountyServer entry : entries) {
            if (entry.getServerGroup().contains(serverId)) {
                server = entry;
                break;
            }
        }
        return server;
    }

    public AllianceBountyEventStatus findOrCreateAllianceBountyEventStatus(long activityId, int beginTime,
            int endTime) {
        AllianceBountyEventStatus entry = storageManager.get(AllianceBountyEventStatus.class, activityId);
        if (entry == null) {
            entry = new AllianceBountyEventStatus();
            entry.setActivityId(activityId);
            entry.setBeginTime(beginTime);
            entry.setEndTime(endTime);
            entry.setPreviewMailStatus(false);
            entry.setPersonalRewardStatus(false);
            entry.setAllianceRewardStatus(false);
            entry.setStarRankRewardStatus(false);
            storageManager.create(entry);
        }
        return entry;
    }

    public AllianceBountyEventStatus findAllianceBountyEventStatus(long activityId) {
        AllianceBountyEventStatus entry = storageManager.get(AllianceBountyEventStatus.class, activityId);
        return entry;
    }
    
    public List<UserAllianceBountyActivity> getAllianceBountyMembers(long activityId, long allianceId) {
        List<UserAllianceBountyActivity> users = storageManager.getDbTool().findBy(UserAllianceBountyActivity.class,
                new String[] {"activity_id", "alliance_id"}, new Object[] {activityId, allianceId} );
        
        users.sort(new Comparator<UserAllianceBountyActivity>() {
            @Override
            public int compare(UserAllianceBountyActivity o1, UserAllianceBountyActivity o2) {
                if (o1.getBountyTotal() > o2.getBountyTotal()) {
                    return -1;
                }
                else if (o1.getBountyTotal() == o2.getBountyTotal()) {
                    if (o1.getBountyMojo() == o2.getBountyMojo()) {
                        return 0;
                    }
                    return o1.getBountyMojo() > o2.getBountyMojo() ? -1 : 1;
                }
                else return 1;
            }
        });
        return users;
    }
    
    public int thumbUpUser(long activityId, long fromUserId, long toUserId) {
        List<UserAllianceBountyActivity> entries = storageManager.query(UserAllianceBountyActivity.class, toUserId);
        for (UserAllianceBountyActivity toEntry : entries) {
            if (toEntry.getActivityId() == activityId) {
                Map<Long, Integer> thumbMap = toEntry.getThumbFromUsers();
                if (!thumbMap.containsKey(fromUserId)) {
                    thumbMap.put(fromUserId, Time.nowInt());
                    toEntry.setThumbFromUsers(thumbMap);
                    toEntry.setThumbCount(toEntry.getThumbCount() + 1);
                    update(toEntry);
                    return toEntry.getThumbCount();
                }
                else {
                    int lastTimestamp = thumbMap.get(fromUserId);
                    if (!Time.isSameDay(lastTimestamp * Time.Second, Time.nowLong())) {
                        thumbMap.put(fromUserId, Time.nowInt());
                        toEntry.setThumbFromUsers(thumbMap);
                        toEntry.setThumbCount(toEntry.getThumbCount() + 1);
                        update(toEntry);
                    }
                    return toEntry.getThumbCount();
                }
            }
        }
        return 0;
    }
    
    public List<ViewAllianceBountyAlliance> mockDataForMatchGroup() {
        List<ViewAllianceBountyAlliance> res = new ArrayList<>();
        for (int i = 0; i < 2; i++) {
            ViewAllianceBountyAlliance one = new ViewAllianceBountyAlliance();
            WorldUser user = WorldUserManager.getInstance().getUserRead(i == 0 ? 222335055L : 222333287L);
            WorldAlliance alliance = WorldAllianceManager.getInstance().getAllianceRead(user.getAllianceId());
            one.serverId = "1";
            one.allianceId = user.getAllianceId();
            one.allianceName = alliance.getName();
            one.allianceShortName = alliance.getShortName();
            one.allianceFlag = alliance.getFlag();
            one.chiefName = WorldUserManager.getInstance().getUserRead(alliance.getChiefId()).getName();
            one.bounty = 555;
            res.add(one);
        }
        return res;
    }

    public void createCrossEntry(EntryObject entry) {
        getCrossWriteDbTool().save(entry);
    }

    public void updateCrossEntry(EntryObject entry) {
        getCrossWriteDbTool().update(entry);
    }

    public List<ViewAllianceBountyMemberContribution> mockDataForMemberContribution() {
        List<ViewAllianceBountyMemberContribution> res = new ArrayList<>();
        for (int i = 0; i < 2; i++) {
            ViewAllianceBountyMemberContribution view = new ViewAllianceBountyMemberContribution();
            view.userId = i == 0 ? 222335055L : 222333287L;
            WorldUser user = WorldUserManager.getInstance().getUserRead(view.userId);
            view.name = user.getName();
            view.index = i;
            view.bounty = 222;
            view.thumbs = 111;
            res.add(view);
        }
        return res;
    }

    public List<ViewAllianceBountyMission> mockDataForMissionBoard() {
        List<ViewAllianceBountyMission> res = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            ViewAllianceBountyMission view = new ViewAllianceBountyMission();
            view.bountyTaskId = "star" + i + "BountyTask" + i;
            view.bountyTaskTypeId = "slayMonsters";
            view.star = i;
            view.requirement = 222;
            view.bounty = 200;
            view.status = GameEnums.AllianceBountyMissionStatus.waiting.id();
            res.add(view);
        }
        return res;
    }

    public List<ViewUserSimple> mockDataForUserCrossRank() {
        List<ViewUserSimple> res = new ArrayList<>();
        for (int i = 0; i < 2; i++) {
            ViewUserSimple view = new ViewUserSimple();
            view.id = i == 0 ? 222335055L : 222333287L;
            WorldUser user = WorldUserManager.getInstance().getUserRead(view.id);
            WorldAlliance alliance = WorldAllianceManager.getInstance().getAllianceRead(user.getAllianceId());
            view.name = user.getName();
            view.icon = user.getSystemIcon();
            view.customIcon = user.getCustomIcon();
            view.serverId = 1;
            view.iconBox = user.getIconBox();
            view.allianceFullName = alliance.getName();
            view.allianceShortName = alliance.getShortName();
            view.commnRankScore = 3333L;
            view.commonRankIndex = i;
            view.power = 22222;
            res.add(view);
        }
        return res;
    }

    public ViewAllianceBountyMission mockDataForOneMission() {
        ViewAllianceBountyMission view = new ViewAllianceBountyMission();
        view.bountyTaskId = "star4BountyTask5";
        view.bountyTaskTypeId = "meldMaterials";
        view.star = 4;
        view.requirement = 4;
        view.bounty = 200;
        view.status = GameEnums.AllianceBountyMissionStatus.waiting.id();
        return view;
    }

    public void recordCrossAllianceBounty(long userId, long allianceId, long bounty) {
        AllianceBountyActivityBatchRecordEvent.addOrder(userId, allianceId, bounty);
    }
    
    public void recordTaskStatisticToRewardLog(UserAllianceBountyActivity userEntry, AllianceBountyActivityConf conf, int MissionStatus) {
        AllianceBountyTaskConf taskConf = conf.getTaskConf(userEntry.getCurrentMission());
        Assertion.notNull(taskConf, RPCErrorType.ErrorDataError, "userId="+userEntry.getUserId()+" taskId="+userEntry.getCurrentMission()+" taskConf == null");
        
        int activityId = Integer.parseInt(String.valueOf(conf.getBase().getId()));
        RewardLog log = new RewardLog(activityId, taskConf.getStar(), MissionStatus, userEntry.getCurrentMission(), taskConf.getTaskTypeId());
        log.setLogName(logName);
        RequestContext.addRewardLog(userEntry.getUserId(), log);
    }
    
    public void onBootstrap() {
        ScheduleEventManager.instance.submitWithFixedDelay(new AllianceBountyActivityBatchRecordEvent(), 0,
                Time.Second);
    }

    private boolean checkRefreshInterval() {
        long now = Time.nowLong();
        if (now - lastRefreshRankTime > REFRESH_RANK_INTERVAL) {
            return true;
        }
        return false;
    }

    public List<Long> getPreviewUserIds(long activityId) {
        List<Long> userIds = Lists.newArrayList();
        AllianceBountyActivityConf conf = AllianceBountyActivityManager.instance.getActivityConf(activityId);
        if (conf == null) {
            return userIds;
        }
        int minCityLevel = conf.getPreviewMailCityLevel();
        int actDays = conf.getPreviewMailActiveDay();
        int previewTime = conf.getPreviewTime();
        String sql = "select u.id from user_info u, user_building b where u.id = b.user_id and b.gid=? and b.level+1>=? and last_sync_time > ?";
        List<Map> resultMap = GameStorageManager.getInstance().getDbTool().getList(sql,
                new Object[] { GlobalType.cityMajorCity.id(), minCityLevel, previewTime - Time.DailyTime * actDays });
        for (Map row : resultMap) {
            long userId = ((Number) row.get("id")).longValue();
            userIds.add(userId);
        }
        return userIds;
    }
    
    public String getAllianceChiefName(int serverId, long allianceId) {
        String result = "";
        String sql = "select u.name from user_info u, alliance_member a where a.alliance_id = ? and a.member_rank = ? and u.id = a.user_id";
        List<Map> resultMap = GameStorageManager.getInstance().getDbToolByServerId(serverId).getList(sql,
                new Object[] {allianceId, ConstantConfig.alliance_member_rank5});
        for (Map row : resultMap) {
            result = row.get("name").toString();
        }
        return result;
    }
    
    public void loadCrossRank(long activityId) {
        AllianceBountyActivityConf conf = AllianceBountyActivityManager.instance.getActivityConf(activityId);
        if (conf == null) {
            LoggerService.error("AllianceBountyActivity conf = null activityId {}", activityId);
            return;
        }
        List<Integer> serverGroup = AllianceBountyActivityManager.instance.getRankServerGroup(activityId,
                ConstantConfig.server_id);
        if (serverGroup == null) {
            LoggerService.error("AllianceBountyActivity server {} not join in activity {}", ConstantConfig.server_id,
                    activityId);
            return;
        }

        List<ViewAllianceBountyCrossStarUserRank> list = Lists.newArrayList();
        for (int serverId : serverGroup) {
            try {
                JdbcDBTool dbTool = GameStorageManager.getInstance().getDbToolByServerId(serverId);
                if (dbTool == null)
                    continue;
                List<Map> resultMap = dbTool.getList(
                        "select user_id, bounty_total, alliance_id,last_update_time_int from user_alliance_bounty where activity_id = ? and bounty_total >= ? order by bounty_total desc, last_update_time_int limit ?;",
                        new Object[] { activityId, conf.getCrossRankMinBounty(), conf.getCrossRankLimit() });
                for (Map row : resultMap) {
                    ViewAllianceBountyCrossStarUserRank view = new ViewAllianceBountyCrossStarUserRank();
                    long uid = ((Number) row.get("user_id")).longValue();
                    long bounty = ((Number) row.get("bounty_total")).longValue();
                    long allianceId = ((Number) row.get("alliance_id")).longValue();
                    view.userId = uid;
                    view.serverId = GameUtility.transferServerIdStrByDataServerId(serverId);
                    view.commnRankScore = bounty;
                    view.lastUpdateTime =  ((Number) row.get("last_update_time_int")).intValue();
                    UserInfo user = AccountService.instance.getUserInfo(uid);
                    UserIcon userIcon = UserIconService.instance.findById(uid);
                    AllianceInfo alliance = AllianceService.instance.getAllianceInfo(allianceId);
                    int iconBox = userIcon.getIconBox();
                    view.name = user.getName();
                    view.icon = userIcon.getSystemIcon();
                    view.customIcon = userIcon.getCustomIcon();
                    view.allianceName = alliance != null ? alliance.getName() : "";
                    view.allianceShortName = alliance != null ? alliance.getShortName() : "";
                    List<CityBuff> buffs = CityBuffService.instance.findByOwnerId(CityBuff.class, uid);
                    for (CityBuff buff : buffs) {
                        if (GlobalType.isIconBoxSkin(buff.getGid()) && buff.isTakeEffect() && buff.isDefaultSkin()) {
                            iconBox = buff.getGid();
                        }
                    }
                    view.iconBox = iconBox;
                    list.add(view);
                }
            } catch (Exception e) {
                LoggerService.error("AllianceBountyActivityService loadCrossRank serverId {} error activity {}",
                        serverId, activityId);
            }
        }


        list.sort(new Comparator<ViewAllianceBountyCrossStarUserRank>() {
            @Override
            public int compare(ViewAllianceBountyCrossStarUserRank o1, ViewAllianceBountyCrossStarUserRank o2) {
                if (o1.commnRankScore.longValue() == o2.commnRankScore.longValue()) {
                    return o1.lastUpdateTime.intValue() < o2.lastUpdateTime.intValue() ? -1:1;
                }
                return o1.commnRankScore.longValue() > o2.commnRankScore.longValue() ? -1 : 1;
            }
        });
        List<ViewAllianceBountyCrossStarUserRank> ranks = Lists.newArrayList();
        for (int i = 0; i < list.size(); i++) {
            ViewAllianceBountyCrossStarUserRank rank = list.get(i);
            rank.commonRankIndex = i;
            ranks.add(rank);
            if (ranks.size() == conf.getCrossRankLimit()) {
                break;
            }
        }
        ranking.put(activityId, ranks);
    }


    
    public RPCAllianceBountyUserCrossRank.Response getCrossRank(UserInfo user, long activityId) {
        AllianceBountyActivityConf conf = AllianceBountyActivityManager.instance.getActivityConf(activityId);
        Assertion.notNull(conf, RPCErrorType.ErrorDataError, "AllianceBountyActivity conf = null activityId %d",
                activityId);
        RPCAllianceBountyUserCrossRank.Response resp = new RPCAllianceBountyUserCrossRank.Response();
        Integer star = AllianceBountyActivityManager.instance.getRankServerGroupId(activityId,
                ConstantConfig.server_id);
        resp.star = star;
        Assertion.notNull(star, RPCErrorType.ErrorDataError, "AllianceBountyActivity server %d not join in activity %d",
                ConstantConfig.server_id, activityId);
        List<Integer> serverGroup = AllianceBountyActivityManager.instance.getRankServerGroup(activityId,
                ConstantConfig.server_id);
        Assertion.notNull(serverGroup, RPCErrorType.ErrorDataError,
                "AllianceBountyActivity server %d not join in activity %d", ConstantConfig.server_id, activityId);
        resp.serverGroup = serverGroup;

        if (checkRefreshInterval()) {
            loadCrossRank(activityId);
            lastRefreshRankTime = Time.nowLong();
        }
        List<ViewAllianceBountyCrossStarUserRank> ranks = ranking.get(activityId);
        resp.ranks = ranks;
        for (ViewAllianceBountyCrossStarUserRank rank : ranks) {
            if (rank.userId == user.getId()) {
                resp.selfRank = rank;
                break;
            }
        }
        return resp;
    }
    
    public void sendTop10Mail(UserInfo user, Map<String, String> extData) {
        Assertion.isTrue(extData.containsKey("aid"), RPCErrorType.ErrorDataError, "extData:"+extData.toString()+" does not contain key aid");
        long activityId = Long.parseLong(extData.get("aid"));
        AllianceBountyActivityConf conf = AllianceBountyActivityManager.instance.getActivityConf(activityId);
        if (conf == null) {
            LoggerService.debug("AllianceBountyActivityService sendTop10Mail userId="+user.getId()+" activityId="+activityId+" conf == null");
            return;
        }
        AllianceBountyActivityMail mail = new AllianceBountyActivityMail();
        mail.setReceiver(user.getId());
        mail.setUserId(user.getId());
        mail.setMailType(MailType.AllianceBountyTop10Mail);
        
        mail.setActivityId(activityId);
        mail.setTitleTextId(conf.getMailTitleTextId());
        mail.setContentTextId(conf.getMailTop10Broadcast());
        mail.setLeftColumn(conf.getMailLeftColumn());
        mail.setRightColumn(conf.getMailRightColumn());
        mail.setTitleText("");
        mail.setContentText("");
        mail.setExtValue(0);
        mail.setRanks(extData);

        MailService.instance.createNewMail(mail);
    }
    
    public void createTop10BroadcastMail(AllianceBountyActivityConf conf) {  
        String[] rankNames = new String[10];
        String[] scores = new String[10];
        List<ViewAllianceBountyCrossStarUserRank> allRanks = ranking.get(conf.getBase().getId());
        for (int i = 0; i < 10; i++) {
            if (allRanks != null && i < allRanks.size()) {
                ViewAllianceBountyCrossStarUserRank rank = allRanks.get(i);
                rankNames[i] = String.format("(%s) (%s)%s", rank.serverId, rank.allianceShortName, rank.name);
                scores[i] = String.format("%d", rank.commnRankScore);
            }
            else {
                rankNames[i] = "";
                scores[i] = "0";
            }
        }
        BroadcastMail broadcast = new BroadcastMail();
        broadcast.setSendTime(Time.nowInt());
        broadcast.setStart(Math.min(conf.getBase().getEndTime(), Time.nowInt()));
        broadcast.setEnd(Math.min(conf.getBase().getEndTime(), Time.nowInt()) + broadcast_valid_time - 300);
        broadcast.setMailType(MailType.AllianceBountyTop10Mail);
        Map<String, String> extData = new HashMap<>();
        extData.put("aid", String.valueOf(conf.getBase().getId()));
        extData.put("names", JsonUtils.toString(rankNames));
        extData.put("scores", JsonUtils.toString(scores));
        broadcast.setExtData(extData);
        MailService.instance.create(broadcast);
        LoggerService.debug("AllianceBountyActivityService createTop10BroadcastMail activityId="+conf.getBase().getId());
    }
}
