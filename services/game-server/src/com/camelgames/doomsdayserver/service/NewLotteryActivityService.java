package com.camelgames.doomsdayserver.service;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameEnums.NewLotteryRankType;
import com.camelgames.doomsdayserver.GameEnums.RewardStatus;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.ServerEnums.MailTextType;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityNewLotteryState;
import com.camelgames.doomsdayserver.bean.activity.common.NewLotteryActivityConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserNewLotteryActivity;
import com.camelgames.doomsdayserver.bean.mail.BroadcastMail;
import com.camelgames.doomsdayserver.bean.mail.MailText;
import com.camelgames.doomsdayserver.bean.mail.NewLotteryTop10Mail;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.cross.bean.CrossNewLotteryRank;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCNewLotteryRank;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewNewLotteryRank;
import com.camelgames.doomsdayserver.schedule.FinishNewLotteryBoxRewardEvent;
import com.camelgames.doomsdayserver.schedule.FinishNewLotteryRankRewardEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.activity.ActivityService;
import com.camelgames.doomsdayserver.service.activity.common.NewLotteryActivityManager;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.MessageBase;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class NewLotteryActivityService {
    public static NewLotteryActivityService instance;
    public GameStorageManager storageManager;

    private ConcurrentHashMap<Integer, List<MessageBase>> record = new ConcurrentHashMap<>();
    private long lastRankRefreshTime = 0;
    private long lastRewardRecordRefreshTime = 0;
    private static int broadcast_valid_time = 3600 * 24;
    
    private long refreshInterval = Time.Second * 10;
    private static int rankKey = 1;
    private static int rewardRecordKey = 2;
    private static int latestBigRewardSize = 5;
    
    public NewLotteryActivityService() {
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
    
    private boolean checkRefreshInterval(int type) {
        long now = Time.nowLong();
        if (type == rankKey) {
            if (now - lastRankRefreshTime <= refreshInterval) return true;
            lastRankRefreshTime = now;
            return false;
        }
        else if (type == rewardRecordKey) {
            if (now - lastRewardRecordRefreshTime <= refreshInterval) return true;
            lastRewardRecordRefreshTime = now;
            return false;
        }
        return false;
    }
    
    private String initAllBoxStatus(int size) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < size-1; i++) {
            sb.append(RewardStatus.locked.id());
            sb.append(",");
        }
        sb.append(RewardStatus.locked.id());
        return sb.toString();
    }
    
    public UserNewLotteryActivity queryCurrentNewLotteryEntry(long userId) {
        List<UserNewLotteryActivity> entries = storageManager.query(UserNewLotteryActivity.class, userId);
        NewLotteryActivityConf currentConf = NewLotteryActivityManager.instance.getCurrentConf();
        if (currentConf == null) {
            return null;    
        }
        for (UserNewLotteryActivity entry : entries) {
            if (entry.getActivityId() == currentConf.getBase().getId()) {
                return entry;
            }
        }
        return null;
    }
    
    public CrossNewLotteryRank findCrossNewLotteryEntry(long userId, long activityId) {
        List<CrossNewLotteryRank> entries = getCrossWriteDbTool().findBy(CrossNewLotteryRank.class, "user_id", userId);
        for (CrossNewLotteryRank entry : entries) {
            if (entry.getActivityId() == activityId) {
                return entry;
            }
        }
        return null;
    }
    
    public UserNewLotteryActivity findUserNewLotteryActivity(long userId, long activityId) {
        UserNewLotteryActivity entry = ActivityService.instance.getUserActivityByActivityId(UserNewLotteryActivity.class, userId, activityId);
        return entry;
    }
    
    public UserNewLotteryActivity findOrCreateUserNewLotteryActivity(long userId, NewLotteryActivityConf conf) {
        long activityId = conf.getBase().getId();
        UserNewLotteryActivity entry = ActivityService.instance.getUserActivityByActivityId(UserNewLotteryActivity.class, userId, activityId);
        if (entry == null) {
            entry = new UserNewLotteryActivity();
            entry.setUserId(userId);
            entry.setActivityId(activityId);
            entry.setEnterTime(Time.nowLong());
            entry.setTotalTimes(0);
            entry.setLuckCount(0);
            entry.setAllBoxStatus(initAllBoxStatus(conf.getBoxNumber()));
            entry.setUnbox(false);
            entry.setDailyFreeTimes( Math.max(conf.getDayOneFree(), conf.getDailyFree()) );
            entry.setLastFreePlay(0);
            if (conf.getBonusMap().size() == 1) {
                for (int gid : conf.getBonusMap().keySet()) {
                    entry.setBigReward(gid);
                }
            }
            ActivityService.instance.createUserActivity(entry);
        }
        return entry;
    }
    
    public void processCrossNewLotteryRank(UserNewLotteryActivity userEntry, int groupId, long bigRewardTime, long lastUpdateRankTime) {
        CrossNewLotteryRank resultEntry = null;
        List<CrossNewLotteryRank> entries = getCrossWriteDbTool().findBy(CrossNewLotteryRank.class, "user_id", userEntry.getUserId());
        for (CrossNewLotteryRank entry : entries) {
            if (entry.getActivityId() == userEntry.getActivityId()) {
                resultEntry = entry;
                break;
            }
        }
        if (resultEntry == null) {
            CrossNewLotteryRank crossEntry = new CrossNewLotteryRank();
            crossEntry.setUserId(userEntry.getUserId());
            crossEntry.setActivityId(userEntry.getActivityId());
            crossEntry.setServerId(ConstantConfig.server_id);
            crossEntry.setGroupId(groupId);
            WorldUser user = WorldUserManager.getInstance().getUserRead(userEntry.getUserId());
            Assertion.isTrue(user != null, RPCErrorType.ErrorDataError, "no such user, userId="+userEntry.getUserId());
            WorldAlliance alliance = WorldAllianceManager.getInstance().getAllianceRead(user.getAllianceId());
            crossEntry.setName(user.getName());
            crossEntry.setAllianceShortName(alliance != null ? alliance.getShortName() : "");
            crossEntry.setLastBigRewardTime(bigRewardTime);
            crossEntry.setTotalTimes(userEntry.getTotalTimes());
            crossEntry.setLastUpdateRankTime(lastUpdateRankTime);
            getCrossWriteDbTool().save(crossEntry);
        }
        else {
            WorldUser user = WorldUserManager.getInstance().getUserRead(userEntry.getUserId());
            Assertion.isTrue(user != null, RPCErrorType.ErrorDataError, "no such user, userId="+userEntry.getUserId());
            WorldAlliance alliance = WorldAllianceManager.getInstance().getAllianceRead(user.getAllianceId());
            resultEntry.setName(user.getName());
            resultEntry.setAllianceShortName(alliance != null ? alliance.getShortName() : "");
            long lastBigRewardTime = resultEntry.getLastBigRewardTime();
            resultEntry.setTotalTimes(userEntry.getTotalTimes());
            resultEntry.setLastBigRewardTime(bigRewardTime > lastBigRewardTime ? bigRewardTime : lastBigRewardTime);
            resultEntry.setLastUpdateRankTime(lastUpdateRankTime);
            getCrossWriteDbTool().update(resultEntry);
        }
    }
    
    public ActivityNewLotteryState findOrCreateNewLotteryState(long activityId) {
        ActivityNewLotteryState entry = storageManager.get(ActivityNewLotteryState.class, activityId);
        if (entry == null) {
            entry = new ActivityNewLotteryState();
            entry.setActivityId(activityId);
            entry.setBoxRewardSent(false);
            entry.setLocalRankSent(false);
            entry.setCrossRankSent(false);
            storageManager.create(entry);
        }
        return entry;
    }
    
    public List<Integer> getBoxRewardStatus(UserNewLotteryActivity entry) {
        List<Integer> status = entry.getStatusList();
        List<Integer> result = new ArrayList<>();
        for (int st : status) {
            if (st == RewardStatus.locked.id()) result.add(RewardStatus.locked.id());
            else if (st == RewardStatus.notReceived.id()) result.add(RewardStatus.notReceived.id());
            else if (st == RewardStatus.received.id()) result.add(RewardStatus.received.id());
        }
        return result;
    }
    
    public void getLocalRank(long userId, NewLotteryActivityConf conf, RPCNewLotteryRank.Response response) {
        List<MessageBase> result = new ArrayList<>();
        String sql = "select user_id, total_times from "+UserNewLotteryActivity.EntryTableName+
                " where activity_id = ? and total_times >= ?  order by total_times desc, last_update_rank_time asc"+
                " limit ?";
        List<Map> resultMap = storageManager.getDbTool().getList(sql, new Object[] {conf.getBase().getId(), conf.getLocalBoardMin(), conf.getLocalRankSize()});
        int index = 0;
        for (Map row : resultMap) {
            long uid = ((Number) row.get("user_id")).longValue();
            long times = ((Number) row.get("total_times")).intValue();
            WorldUser user = WorldUserManager.getInstance().getUserRead(uid);
            if (user == null) continue;
            WorldAlliance alliance = WorldAllianceManager.getInstance().getAllianceRead(user.getAllianceId());
            ViewNewLotteryRank view = new ViewNewLotteryRank();
            view.userId = uid;
            view.serverId = ConstantConfig.server_id;
            int cnServerId = GameUtility.transferServerIdByDataServerId(ConstantConfig.server_id);
            view.cnServerId = cnServerId > 0 ? cnServerId : null;
            view.name = user.getName();
            if (alliance != null)
                view.allianceShortName = alliance.getShortName();
            else
                view.allianceShortName = "";
            view.commnRankScore = times;
            view.commonRankIndex = index;
            index++;
            result.add(view);
            if (userId == uid) response.selfLocalRank = view;
        }
        response.localRanks = result;
    }
    
    public void getCrossRank(long userId, NewLotteryActivityConf conf, RPCNewLotteryRank.Response response) {
        if (checkRefreshInterval(rankKey)) {
            response.crossRanks = record.get(rankKey);
            for (MessageBase message : response.crossRanks) {
                ViewNewLotteryRank view = (ViewNewLotteryRank) message;
                if (view.userId == userId) {
                    response.selfCrossRank = view;
                }
            }
            response.refreshTime = lastRankRefreshTime;
            return;
        }
        List<MessageBase> result = new ArrayList<>();
        String sql = "select user_id, server_id, name, alliance_short_name, total_times from "+CrossNewLotteryRank.EntryTableName+
                " where activity_id = ? and group_id = ? and total_times >= ? order by total_times desc, last_update_rank_time asc"+
                " limit ?";
        List<Map> resultMap = getCrossWriteDbTool().getList(sql, new Object[] {conf.getBase().getId(), conf.getGroupId(), conf.getCrossBoardMin(), conf.getCrossRankSize()});
        int index = 0;
        for (Map row : resultMap) {
            long uid = ((Number) row.get("user_id")).longValue();
            int serverId = ((Number) row.get("server_id")).intValue();
            long times = ((Number) row.get("total_times")).intValue();
            String name = row.get("name").toString();
            String allianceShortName = row.get("alliance_short_name").toString();
            ViewNewLotteryRank view = new ViewNewLotteryRank();
            view.userId = uid;
            view.serverId = serverId;

            int cnServerId = GameUtility.transferServerIdByDataServerId(ConstantConfig.server_id);
            view.cnServerId = cnServerId > 0 ? cnServerId : null;
            view.name = name;
            view.allianceShortName = allianceShortName;
            view.commnRankScore = times;
            view.commonRankIndex = index;
            index++;
            result.add(view);
            if (userId == uid) {
                response.selfCrossRank = view;
            }
        }
        record.put(rankKey, result);
        response.crossRanks = result;
        response.refreshTime = Time.nowLong();
    }
    
    public List<MessageBase> getLatestBigRewardRecords(long activityId, int groupId) {
        if (checkRefreshInterval(rewardRecordKey)) {
            return record.get(rewardRecordKey);
        }
        List<MessageBase> result = new ArrayList<>();
        String sql = "select user_id, server_id, name, alliance_short_name, total_times from "+CrossNewLotteryRank.EntryTableName+
                " where activity_id=? and group_id=? and last_big_reward_time > 0"+
                " order by last_big_reward_time desc"+
                " limit "+latestBigRewardSize;
        List<Map> resultMap = getCrossWriteDbTool().getList(sql, new Object[] {activityId, groupId});
        int index = 0;
        for (Map row : resultMap) {
            long userId = ((Number) row.get("user_id")).longValue();
            int serverId = ((Number) row.get("server_id")).intValue();
            long times = ((Number) row.get("total_times")).intValue();
            String name = row.get("name").toString();
            String allianceShortName = row.get("alliance_short_name").toString();
            ViewNewLotteryRank view = new ViewNewLotteryRank();
            view.userId = userId;
            view.serverId = serverId;
            int cnServerId = GameUtility.transferServerIdByDataServerId(serverId);
            view.cnServerId = cnServerId > 0 ? cnServerId : null;
            view.name = name;
            view.allianceShortName = allianceShortName;
            view.commnRankScore = times;
            view.commonRankIndex = index;
            index++;
            result.add(view);
        }
        record.put(rewardRecordKey, result);
        return result;
    }
    
    public void addBoxRewardEvent(NewLotteryActivityConf conf) {
        Map<Long, List<Integer>> boxRecord = new LinkedHashMap<Long, List<Integer>>();
        String sql = "select user_id, box_status from "+UserNewLotteryActivity.EntryTableName+
                " where activity_id=? and unbox=?";
        long rewardTime = Time.nowLong();
        List<Map> resultMap = storageManager.getDbTool().getList(sql, new Object[] {conf.getBase().getId(), RewardStatus.notReceived.id()});
        for (Map row : resultMap) {
            List<Integer> unbox = new ArrayList<>();
            long userId = ((Number) row.get("user_id")).longValue();
            String[] status = row.get("box_status").toString().split(",");
            for (int i = 0; i < status.length; i++) {
                if (Integer.parseInt(status[i]) == RewardStatus.notReceived.id()) 
                    unbox.add(i);
            }
            boxRecord.put(userId, unbox);
        }
        LoggerService.debug("NewLotteryActivityService addBoxRewardEvent acitvityId="+conf.getBase().getId());
        ScheduleEventManager.instance.submit(new FinishNewLotteryBoxRewardEvent(conf, rewardTime, boxRecord));
    }
    
    public void addLocalRankRewardEvent(NewLotteryActivityConf conf) {
        Map<Long, Integer> record = new LinkedHashMap<>();
        String sql = "select user_id from "+UserNewLotteryActivity.EntryTableName+
                " where activity_id = ? and total_times >= ? order by total_times desc, last_update_rank_time asc"+
                " limit ?";
        long rewardTime = Time.nowLong();
        int category = NewLotteryRankType.local.id();
        List<Map> resultMap = storageManager.getDbTool().getList(sql, new Object[] {conf.getBase().getId(), conf.getLocalBoardMin(), conf.getLocalRankSize()});
        int rank = 1;
        for (Map row : resultMap) {
            long userId = ((Number) row.get("user_id")).longValue();
            record.put(userId, rank);
            rank++;
        }
        LoggerService.debug("NewLotteryActivityService addLocalRankRewardEvent acitvityId="+conf.getBase().getId());
        ScheduleEventManager.instance.submit(new FinishNewLotteryRankRewardEvent(conf, rewardTime, category, record));
    }
    
    public void top10BroadcastMail(NewLotteryActivityConf conf, String[] rankNames) {
        MailText titleText = new MailText();
        titleText.setType(MailTextType.Title);
        titleText.setDefaultLan(GameLanguage.en_US);
        TextService.instance.create(titleText);
        
        MailText contentText = new MailText();
        contentText.setType(MailTextType.Content);
        contentText.setDefaultLan(GameLanguage.en_US);
        TextService.instance.create(contentText);
        
        for (GameLanguage lan : GameLanguage.values()) {
            String title = conf.getBase().getl10nTextNull(NewLotteryActivityConf.top10TitleId, lan);
            String content = conf.getBase().getl10nTextNull(NewLotteryActivityConf.top10ContentId, lan, rankNames[0], rankNames[0], rankNames[1], rankNames[2], rankNames[3],
                    rankNames[4], rankNames[5], rankNames[6], rankNames[7], rankNames[8], rankNames[9]);
            if (content != null) {
                TextService.instance.addMailLanguageText(contentText, lan, content);
            }
            if (title != null) {
                TextService.instance.addMailLanguageText(titleText, lan, title);
            }
        }
        TextService.instance.loadMailLanguageTextList(UserInfo.ADMIN_USER, titleText);
        TextService.instance.loadMailLanguageTextList(UserInfo.ADMIN_USER, contentText);
        BroadcastMail broadcast = new BroadcastMail();
        broadcast.setActivityId(conf.getBase().getId());
        broadcast.setTitleId(titleText.getId());
        broadcast.setContentId(contentText.getId());
        broadcast.setSendTime(Time.nowInt());
        broadcast.setStart(Time.nowInt());
        broadcast.setEnd(Time.nowInt() + broadcast_valid_time);
        broadcast.setMailType(MailType.newLotteryTop10Mail);
        MailService.instance.create(broadcast);
    }
    
    public void sendTop10Mail(UserInfo user, BroadcastMail broadcast) {
        NewLotteryTop10Mail mail = new NewLotteryTop10Mail();
        mail.setMailType(broadcast.getMailType());
        mail.setSender(UserInfo.ADMIN_USER);
        mail.setReceiver(user.getId());
        mail.setUserId(user.getId());
        mail.setTitle(broadcast.getTitleId());
        mail.setContent(broadcast.getContentId());
        mail.setActivityId(broadcast.getActivityId());
        MailService.instance.createNewMail(mail);
    }
    
    public void addCrossRankRewardEvent(NewLotteryActivityConf conf) {
        Map<Long, Integer> record = new LinkedHashMap <>();
        String[] rankNames = new String[10];
        String sql = "select user_id, server_id, alliance_short_name, name from "+CrossNewLotteryRank.EntryTableName+
                " where activity_id = ? and group_id = ? and total_times >= ? order by total_times desc, last_update_rank_time asc"+
                " limit ?";
        long rewardTime = Time.nowLong();
        int category = NewLotteryRankType.cross.id();
        List<Map> resultMap = getCrossWriteDbTool().getList(sql, new Object[] {conf.getBase().getId(), conf.getGroupId(), conf.getCrossBoardMin(), conf.getCrossRankSize()});
        int rank = 1;
        for (Map row : resultMap) {

            int serverId = ((Number) row.get("server_id")).intValue();
            String allianceShortName = row.get("alliance_short_name").toString();
            String name = row.get("name").toString();
            long userId = ((Number) row.get("user_id")).longValue();
            if (serverId == ConstantConfig.server_id) {
                record.put(userId, rank);
            }
            String serverIdStr = GameUtility.transferServerIdStrByDataServerId(serverId);

            if (rank <= 10) {
                if (!allianceShortName.isEmpty())
                    rankNames[rank - 1] = String.format("(%s) (%s)%s", serverIdStr, allianceShortName, name);
                else
                    rankNames[rank - 1] = String.format("(%s) %s", serverIdStr, name);
            }
            rank++;
        }
        LoggerService.debug("NewLotteryActivityService addCrossRankRewardEvent acitvityId="+conf.getBase().getId());
        top10BroadcastMail(conf, rankNames);
        ScheduleEventManager.instance.submit(new FinishNewLotteryRankRewardEvent(conf, rewardTime, category, record));
    }

    public void removeNewTips(long userId, List<Integer> removeIds) {
        NewLotteryActivityConf conf = NewLotteryActivityManager.instance.getCurrentConf();
        if (conf != null && conf.isShowNewTip()) {
            UserNewLotteryActivity userAct = findUserNewLotteryActivity(userId, conf.id());
            Set<Integer> newTipsSet = conf.getNewTipsSet();
            Set<Integer> finishNewTips = userAct.getFinishNewTips();
            for (Integer removeId : removeIds) {
                if (newTipsSet.contains(removeId)) {
                    finishNewTips.add(removeId);
                }
            }
            getStorageManager().update(userAct);
        }
    }
}
