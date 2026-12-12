package com.camelgames.doomsdayserver.service;

import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameEnums.RankInfoType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.alliance.AllianceTreasureActivity;
import com.camelgames.doomsdayserver.bean.activity.alliance.AllianceTreasureEventStatus;
import com.camelgames.doomsdayserver.bean.activity.alliance.AllianceTreasureThumb;
import com.camelgames.doomsdayserver.bean.activity.common.AllianceTreasureActivityConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserAllianceTreasureActivity;
import com.camelgames.doomsdayserver.schedule.AllianceTreasureActivityRecordEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.activity.ActivityService;
import com.camelgames.doomsdayserver.service.activity.common.AllianceTreasureActivityManager;
import com.camelgames.doomsdayserver.service.rank.RankUnit;
import com.camelgames.doomsdayserver.service.rank.Ranking;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class AllianceTreasureActivityService {
    public static AllianceTreasureActivityService instance;
    public GameStorageManager storageManager;
    
    public AllianceTreasureActivityService() {
        instance = this;
    }
    
    public GameStorageManager getStorageManager() {
        return storageManager;
    }
    
    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }
    
    public void onBootstrap() {
        ScheduleEventManager.instance.submitWithFixedDelay(new AllianceTreasureActivityRecordEvent(), 0, Time.Second);
    }
    
    public UserAllianceTreasureActivity findUserAllianceTreasureActivity(long userId, long activityId) {
        UserAllianceTreasureActivity entry = ActivityService.instance.getUserActivityByActivityId(UserAllianceTreasureActivity.class, userId, activityId);
        return entry;
    }
    
    public UserAllianceTreasureActivity createUserAllianceTreasureActivity(long userId, long activityId, long allianceId) {
        UserAllianceTreasureActivity entry = new UserAllianceTreasureActivity();
        // long allianceId = WorldUserManager.getInstance().getAllianceId(userId); // boundUserToAlliance方法在加盟的代码前，所以这时候得到的id是0
        entry.setUserId(userId);
        entry.setBoundAllianceId(allianceId); // 0代表没有联盟
        entry.setActivityId(activityId);
        entry.setEnterTime(Time.nowLong());
        entry.setBoundStatus(allianceId == 0 ? 2 : 0); // 玩家的绑定状态 0：已正常绑定联盟 1：已有联盟但人数已满 2：未加入联盟且未绑定联盟 3：已绑定联盟，但身处非绑定的其他盟中
        entry.setMojoTotal(0);
        entry.setMojoAlliance(0);
        entry.setQuestOneProcess(0);
        entry.setQuestTwoProcess(0);
        entry.setQuestOneRewardStatus(0);
        entry.setQuestTwoRewardStatus(0);
        entry.setLatestQuestTime(0);
        entry.setPersonalRewardLevel(0);
        entry.setAllianceRewardLevel(allianceId == 0 ? 0 : getAllianceTreasureLevel(allianceId, activityId));
        entry.setPersonalRewardStatus("0"); // 领取个人奖励的状态,0：未完成不可领 1:可以领取 2：已领取,个人奖励分12级
        entry.setAllianceRewardStatus(allianceId == 0 ? "0" : initAllianceTreasureStatus(allianceId, activityId)); // 领取联盟奖励的状态,0：未完成不可领 1:可以领取 2：已领取,联盟奖励分6级
        entry.setFirstAppear(true);
        ActivityService.instance.createUserActivity(entry);
        return entry;
    }
    
    public UserAllianceTreasureActivity findOrCreateUserAllianceTreasureActivity(long userId, long activityId) {
        UserAllianceTreasureActivity entry = ActivityService.instance.getUserActivityByActivityId(UserAllianceTreasureActivity.class, userId, activityId);
        long allianceId = WorldUserManager.getInstance().getAllianceId(userId);
        if (entry == null) {
            entry = new UserAllianceTreasureActivity();
            entry.setUserId(userId);
            entry.setBoundAllianceId(allianceId); // 0代表没有联盟
            entry.setActivityId(activityId);
            entry.setEnterTime(Time.nowLong());
            entry.setBoundStatus(allianceId == 0 ? 2 : 0); // 玩家的绑定状态 0：已正常绑定联盟 1：已有联盟但人数已满 2：未加入联盟且未绑定联盟 3：已绑定联盟，但身处非绑定的其他盟中
            entry.setMojoTotal(0);
            entry.setMojoAlliance(0);
            entry.setQuestOneProcess(0);
            entry.setQuestTwoProcess(0);
            entry.setQuestOneRewardStatus(0);
            entry.setQuestTwoRewardStatus(0);
            entry.setLatestQuestTime(0);
            entry.setPersonalRewardLevel(0);
            entry.setAllianceRewardLevel(allianceId == 0 ? 0 : getAllianceTreasureLevel(allianceId, activityId));
            entry.setPersonalRewardStatus("0"); // 领取个人奖励的状态,0：未完成不可领 1:可以领取 2：已领取,个人奖励分12级
            entry.setAllianceRewardStatus(allianceId == 0 ? "0" : initAllianceTreasureStatus(allianceId, activityId)); // 领取联盟奖励的状态,0：未完成不可领 1:可以领取 2：已领取,联盟奖励分6级
            entry.setFirstAppear(true);
            ActivityService.instance.createUserActivity(entry);
        }
        return entry;
    }
    
    public AllianceTreasureActivity findAllianceTreasureActivity(long allianceId, long activityId) {
        if (allianceId == 0) return null;
        List<AllianceTreasureActivity> list = storageManager.query(AllianceTreasureActivity.class, allianceId);
        AllianceTreasureActivity allianceEntry = null;
        for (AllianceTreasureActivity a :list) {
            if (a.getActivityId() == activityId) {
                allianceEntry = a;
                break;
            }
        }
        return allianceEntry;
    }
    
    public AllianceTreasureEventStatus findOrCreateAllianceTreasureEventStatus(long activityId, int beginTime, int endTime) {
        AllianceTreasureEventStatus entry = storageManager.get(AllianceTreasureEventStatus.class, activityId);
        if (entry == null) {
            entry = new AllianceTreasureEventStatus();
            entry.setActivityId(activityId);
            entry.setBeginTime(beginTime);
            entry.setEndTime(endTime);
            entry.setPreviewMailStatus(false);
            entry.setDayOneRewardStatus(false);
            entry.setDayTwoRewardStatus(false);
            entry.setFinalRewardStatus(false);
            storageManager.create(entry);
        }
        return entry;
    }
    
    public AllianceTreasureEventStatus findAllianceTreasureEventStatus(long activityId) {
        AllianceTreasureEventStatus entry = storageManager.get(AllianceTreasureEventStatus.class, activityId);
        return entry;
    }
    
    public String getAllianceNameWithBoundStatus(UserAllianceTreasureActivity userEntry) { // 玩家的绑定状态 0：已正常绑定联盟 1：已有联盟但人数已满 2：未加入联盟且未绑定联盟 3：已绑定联盟，但身处非绑定的其他盟中
        if (userEntry == null) return "";
        int status = userEntry.getBoundStatus();
        if (status == 0 || status == 3) {
            WorldAlliance alliance = WorldAllianceManager.getInstance().getAllianceRead(userEntry.getBoundAllianceId());
            return alliance == null ? "" : alliance.getName();
        }
        return "";
    }
    
    public String getAllianceShortNameWithBoundStatus(UserAllianceTreasureActivity userEntry) { // 玩家的绑定状态 0：已正常绑定联盟 1：已有联盟但人数已满 2：未加入联盟且未绑定联盟 3：已绑定联盟，但身处非绑定的其他盟中
        if (userEntry == null) return "";
        int status = userEntry.getBoundStatus();
        if (status == 0 || status == 3) {
            WorldAlliance alliance = WorldAllianceManager.getInstance().getAllianceRead(userEntry.getBoundAllianceId());
            return alliance == null ? "" : alliance.getShortName();
        }
        return "";
    }
    
    public boolean checkUserFirstAppear(UserAllianceTreasureActivity userEntry) { // 是否第一次点进主界面
        boolean storedFirstAppear = userEntry.getFirstAppear();
        if (storedFirstAppear) { // 数据库中的值是第一次，说明之前未更新过该值
            userEntry.setFirstAppear(false);
            ActivityService.instance.update(userEntry);
            return true; // 返回给客户端，告知是第一次进主界面
        }
        return false;
    }
    
    public boolean updateAllianceTreasureThumb(UserAllianceTreasureActivity userEntry, AllianceTreasureThumb thumbEntry) {
        long now = Time.nowLong();
        userEntry.setThumbNumber(userEntry.getThumbNumber() + 1);
        thumbEntry.setLastThumbTime(now); // 单位是毫秒
        thumbEntry.setThumbNumber(thumbEntry.getThumbNumber() + 1);
        boolean userRet = storageManager.update(userEntry);
        boolean thumbRet = storageManager.update(thumbEntry);
        return userRet && thumbRet;
    }
    
    public Set<Long> getQualifiedUsers(int minCityLevel, int minTimestamp) {
        Set<Long> userIds = new HashSet<>();
        String sql = "select id from "+UserInfo.EntryTableName+" where last_sync_time > ?";
        List<Map> resultMap = storageManager.getDbTool().getList(sql, new Object[] {minTimestamp});
        LoggerService.debug("getQualifiedUsers minCityLevel="+minCityLevel+" minTimestamp="+minTimestamp);
        for (Map row : resultMap) {
            long userId = ((Number) row.get("id")).longValue();
            int cityLevel = CityService.instance.getCityLevel(userId); // 得到的值为显示的城市等级-1
            if (cityLevel+1 >= minCityLevel) {
                userIds.add(userId);
            }
        }
        return userIds;
    }
    
    public Set<Long> getDailyRewardUnreceivedUser(long activityId, int day) {
        Set<Long> userIdSet = new HashSet<>();
        // quest_reward_status, 领取任务奖励的状态, 0：未完成不可领 1:可以领取 2：已领取
        String status = (day == 1 ? "quest_1_reward_status" : "quest_2_reward_status"); // 活动只进行2天，目前写死，取对应天数的奖励状态字段
        String sql = "select user_id from "+UserAllianceTreasureActivity.EntryTableName+" where activity_id="+activityId+" and "+status+"=1";  
        // LoggerService.debug("getDailyRewardUnreceivedUser day="+day+", sql="+sql);
        List<Map> resultMap = storageManager.getDbTool().getList(sql, new Object[] {});
        for (Map row : resultMap) {
            long userId = ((Number) row.get("user_id")).longValue();
            userIdSet.add(userId);
        }
        return userIdSet;
    }
    
    public Map<Long, List<Integer>> getUnreceivedPersonalRewardMap(long activityId) { // userId -> unreceived personal reward level (level is 1-indexed)
        Map<Long, List<Integer>> res = new HashMap<>();
        String sql = "select user_id, personal_reward_status, personal_reward_level from "+UserAllianceTreasureActivity.EntryTableName+" where activity_id=?";
        List<Map> resultMap = storageManager.getDbTool().getList(sql, new Object[] {activityId});
        for (Map row : resultMap) {
            long userId = ((Number) row.get("user_id")).longValue();
            String rewardStatus = row.get("personal_reward_status").toString();
            int rewardLevel = ((Number) row.get("personal_reward_level")).intValue();
            List<Integer> unreceived = getUnreceivedPersonalRewardLevels(rewardStatus, rewardLevel);
            if (unreceived.size() > 0) {
                res.put(userId, unreceived);
                LoggerService.debug("getUnreceivedPersonalRewardMap activityId="+activityId+", userId="+userId+" unreceived added.");
            }
        }
        return res;
    }
    
    public Map<Long, List<Integer>> getUnreceivedMilestoneRewardMap(long activityId, int paidLevel) { // userId -> unreceived alliance reward level (level is 1-indexed)
        Map<Long, List<Integer>> res = new HashMap<>();
        String sql = "select user_id, alliance_reward_status, personal_reward_level, alliance_reward_level from "+UserAllianceTreasureActivity.EntryTableName+" where activity_id=? and mojo_total+quest_score > 0"; // 有贡献的玩家才发奖
        List<Map> resultMap = storageManager.getDbTool().getList(sql, new Object[] {activityId});
        for (Map row : resultMap) {
            long userId = ((Number) row.get("user_id")).longValue();
            String rewardStatus = row.get("alliance_reward_status").toString();
            int personalRewardLevel = ((Number) row.get("personal_reward_level")).intValue();
            int allianceRewardLevel = ((Number) row.get("alliance_reward_level")).intValue();
            List<Integer> unreceived = getUnreceivedMilestoneRewardLevels(rewardStatus, personalRewardLevel, allianceRewardLevel, paidLevel);
            if (unreceived.size() > 0) {
                res.put(userId, unreceived);
                LoggerService.debug("getUnreceivedMilestoneRewardMap activityId="+activityId+", userId="+userId+" unreceived added.");
            }
        }
        return res;
    }
    
    public void openAllianceRewardForUsers(long allianceId, long activityId, int level) { // 更新玩家的联盟奖励的可领取状态
        List<Map> resultMap = storageManager.getDbTool().getList(
                "select user_id from "+UserAllianceTreasureActivity.EntryTableName+" where bound_alliance_id=? and activity_id=?",
                new Object[] { allianceId, activityId });
        for (Map row : resultMap) {
            long userId = ((Number) row.get("user_id")).longValue();
            UserAllianceTreasureActivity entry = findOrCreateUserAllianceTreasureActivity(userId, activityId);
            entry.setAllianceRewardLevel(level);
            entry.setAimMilestoneRewardStatusOne(level);
            storageManager.update(entry);
        }
    }
    
    public Map<Long, GameLanguage> getAllianceUsersWithLanguage(long allianceId, long activityId) {
        Map<Long, GameLanguage> userMap = new HashMap<>(); // 返回发大奖邮件所需的信息
        List<Map> resultMap = storageManager.getDbTool().getList(
                "select user_id from "+UserAllianceTreasureActivity.EntryTableName+" where bound_alliance_id=? and activity_id=?",
                new Object[] { allianceId, activityId });
        for (Map row : resultMap) {
            long userId = ((Number) row.get("user_id")).longValue();
            UserInfo userInfo = AccountService.instance.getUserInfo(userId);
            userMap.put(userId, userInfo.getLanguage());
        }
        return userMap;
    }
    
    public Set<Long> getAllUsersBoundedToAlliance(long allianceId, long activityId) {
        Set<Long> users = new HashSet<>();
        String sql = "select user_id from "+UserAllianceTreasureActivity.EntryTableName+" where bound_alliance_id=? and activity_id=?";
        List<Map> resultMap = storageManager.getDbTool().getList(sql, new Object[] {allianceId, activityId});
        for (Map row : resultMap) {
            long userId = ((Number) row.get("user_id")).longValue();
            users.add(userId);
        }
        return users;
    }
    
    public synchronized Ranking loadAndGetRankData(long allianceId, long activityId) {
        Ranking ranking = new Ranking(RankInfoType.AllianceTreasureRank);
        List<Map> resultMap = storageManager.getDbTool().getList(
                "select user_id, mojo_alliance+quest_score as score, thumb_number from "+UserAllianceTreasureActivity.EntryTableName+" where bound_alliance_id=? and activity_id=? and mojo_alliance+quest_score > 0",
                new Object[] { allianceId, activityId}); // 有积分贡献的均上榜
        for (Map row : resultMap) {
            long userId = ((Number) row.get("user_id")).longValue();
            long score = ((Number) row.get("score")).longValue();
            int thumb_number = ((Number) row.get("thumb_number")).intValue();
            ranking.recordRanking(userId, score, thumb_number);
        }
        return ranking;
    }
    
    public List<Boolean> getRankThumbStatus(Ranking ranking, long owerUserId, long allianceId, long activityId) {
        List<Boolean> ret = Lists.newArrayList();
        for (RankUnit ru : ranking.topN(100)) {
            List<Map> map = storageManager.getDbTool().getList(
                    "select user_id, thumb_user_id, last_thumb_time from "+AllianceTreasureThumb.EntryTableName+" where user_id=? and thumb_user_id=? and activity_id=?",
                    new Object[] {owerUserId, ru.getId(), activityId});
            if (map.size() == 0) { // 之前没有点赞记录
                ret.add(true);
                continue;
            }
            for (Map row : map) {
                long lastThumbTime = ((Number) row.get("last_thumb_time")).longValue();
                long now = Time.nowLong();
                ret.add(Time.isSameDay(lastThumbTime, now) ? false : true);
                break;
            }
        }
        return ret;
    }

    public AllianceTreasureThumb findAllianceTreasureThumb(long userId, long thumbUserId, long activityId) {
        List<AllianceTreasureThumb> list = storageManager.query(AllianceTreasureThumb.class, userId);
        AllianceTreasureThumb entry = null;
        for (AllianceTreasureThumb a : list) {
            if (a.getActivityId() == activityId && a.getThumbUserId() == thumbUserId) {
                entry = a;
                break;
            }
        }
        return entry;
    }
    
    public AllianceTreasureThumb findOrCreateAllianceTreasureThumb(long userId, long thumbUserId, long activityId) {
        AllianceTreasureThumb thumbEntry = findAllianceTreasureThumb(userId, thumbUserId, activityId);
        if (thumbEntry == null) {
            thumbEntry = new AllianceTreasureThumb();
            thumbEntry.setUserId(userId);
            thumbEntry.setThumbUserId(thumbUserId);
            thumbEntry.setActivityId(activityId);
            thumbEntry.setLastThumbTime(0);
            thumbEntry.setThumbNumber(0);
            storageManager.create(thumbEntry);
        }
        return thumbEntry;
    }
    
    public boolean canThumb(long userId, long thumbUserId, long activityId) {
        if (userId == 0 || thumbUserId == 0) return false;
        String sql = "select last_thumb_time from "+AllianceTreasureThumb.EntryTableName+" where user_id=? and thumb_user_id=? and activity_id=?";
        List<Map> resultMap = storageManager.getDbTool().getList(sql, new Object[] {userId, thumbUserId, activityId});
        for (Map row : resultMap) {
            long lastThumbTime = ((Number) row.get("last_thumb_time")).longValue();
            long now = Time.nowLong();
            return !Time.isSameDay(lastThumbTime, now);
        }
        return true; // 没有找到点赞记录，之前没有点赞过，可以点赞
    }
    
    public void updateMojoRewardStatus(long userId, long activityId, int type, int level) {
        List<UserAllianceTreasureActivity> list = storageManager.query(UserAllianceTreasureActivity.class, userId);
        UserAllianceTreasureActivity entry = null;
        for (UserAllianceTreasureActivity a : list) {
            if (a.getActivityId() == activityId) {
                entry = a;
                break;
            }
        }
        if (entry == null) {
            LoggerService.error("AllianceTreasureActivityService updateMojoRewardStatus entry == null");
            return;
        }
        if (type == 1) { // 个人奖励
            entry.setAimPersonalRewardStatusOne(level);
            storageManager.update(entry);
        }
        else if (type == 2) { // 联盟奖励
            entry.setAimMilestoneRewardStatusOne(level);
            storageManager.update(entry);
        }
    }
    
    private List<Integer> getUnreceivedPersonalRewardLevels(String rewardStatus, int rewardLevel) { // 0：未完成不可领 1:可以领取 2：已领取
        List<Integer> res = Lists.newArrayList();
        for (int pos = 0; pos < rewardLevel; pos++) {
            if (pos >= rewardStatus.length()) break;// 保险起见，其实传进来的参数rewardLevel不会大于rewardStatus的长度
            if (rewardStatus.charAt(pos) == '1') {
                if (pos == 0) continue; // 第一档藏宝图不发放
                res.add(pos+1);
                LoggerService.debug("getUnreceivedPersonalRewardLevels level-1="+pos+" added.");
            }
        }
        return res;
    }
    
    private List<Integer> getUnreceivedMilestoneRewardLevels(String rewardStatus, int personalRewardLevel, int allianceRewardLevel, int paidLevel) { // 0：未完成不可领 1:可以领取 2：已领取
        List<Integer> res = Lists.newArrayList();
        for (int pos = 0; pos < allianceRewardLevel; pos++) {
            if (pos >= rewardStatus.length()) break;// 保险起见，其实传进来的参数rewardLevel不会大于rewardStatus的长度
            if (rewardStatus.charAt(pos) == '1') {
                if (personalRewardLevel == 0 && pos+1 >= paidLevel) break; // 免费玩家不发放付费档的联盟奖励
                res.add(pos+1);
                LoggerService.debug("getUnreceivedMilestoneRewardLevels level-1="+pos+" added.");
            }
        }
        return res;
    }
    
    public int getBoundMojoMembers(long allianceId, long activityId) { // 绑定该联盟的付费玩家数
        String sql = "select count(user_id) from "+UserAllianceTreasureActivity.EntryTableName+" where activity_id=? and bound_alliance_id=? and personal_reward_level>=1";
        List<Map> resultMap = storageManager.getDbTool().getList(sql, new Object[] {activityId, allianceId});
        for (Map row : resultMap) {
            int members = ((Number) row.get("count(user_id)")).intValue();
            return members;
        }
        return 0;
    }
    
    public int getAllianceTreasureLevel(long allianceId, long activityId) {
        if (allianceId == 0) return 0;
        AllianceTreasureActivity allianceEntry = findAllianceTreasureActivity(allianceId, activityId);
        if (allianceEntry == null) return 0;
        return allianceEntry.getTreasureLevel();
    }
    public String initAllianceTreasureStatus(long allianceId, long activityId) {
        if (allianceId == 0) return "0";
        AllianceTreasureActivity allianceEntry = findAllianceTreasureActivity(allianceId, activityId);
        if (allianceEntry == null || allianceEntry.getTreasureLevel() == 0) return "0";
        char[] padding = new char[allianceEntry.getTreasureLevel()];
        Arrays.fill(padding, '1'); // 0：未完成不可领 1:可以领取 2：已领取
        return new String(padding);
    }
    
    public void resetAll(long userId, long allianceId, long activityId) {
        //删除个人
        List<UserAllianceTreasureActivity> userList = storageManager.query(UserAllianceTreasureActivity.class, userId);
        for (UserAllianceTreasureActivity entry : userList) {
            if (entry.getActivityId() == activityId) {
                storageManager.delete(entry);
                break;
            }
        }
        if (allianceId == 0) return;
        //删除盟友
        String sql = "select user_id from "+UserAllianceTreasureActivity.EntryTableName+" where bound_alliance_id=? and activity_id=?";
        List<Map> resultMap = storageManager.getDbTool().getList(sql, new Object[] {allianceId, activityId});
        for (Map row : resultMap) {
            long uid = ((Number) row.get("user_id")).longValue();
            List<UserAllianceTreasureActivity> ulist = storageManager.query(UserAllianceTreasureActivity.class, uid);
            for (UserAllianceTreasureActivity entry : ulist) {
                if (entry.getActivityId() == activityId) {
                    storageManager.delete(entry);
                    break;
                }
            }
        }
        //删除联盟表的条目
        List<AllianceTreasureActivity> alist = storageManager.query(AllianceTreasureActivity.class, allianceId);
        for (AllianceTreasureActivity entry : alist) {
            if (entry.getActivityId() == activityId) {
                storageManager.delete(entry);
                break;
            }
        }
    }

    public void removeNewTips(long userId, List<Integer> removeIds) {
        AllianceTreasureActivityConf conf = AllianceTreasureActivityManager.instance.getCurrentActivityConf();
        if (conf != null && conf.isShowNewTip()) {
            UserAllianceTreasureActivity userAct = findUserAllianceTreasureActivity(userId, conf.id());
            if (userAct != null) {
                Set<Integer> newTipsSet = conf.getNewTipsSet();
                Set<Integer> finishNewTips = userAct.getFinishNewTips();
                for (Integer removeId : removeIds) {
                    if (newTipsSet.contains(removeId)) {
                        finishNewTips.add(removeId);
                    }
                }
                ActivityService.instance.update(userAct);
            }
        }
    }
}
