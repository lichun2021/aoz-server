package com.camelgames.doomsdayserver.service;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.CatchFishAch;
import com.camelgames.doomsdayserver.GameEnums.CatchFishTip;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameEnums.TipShape;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.ServerEnums;
import com.camelgames.doomsdayserver.ServerEnums.MailTextType;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.cycle.ActivityRankRewardConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserCatchFishAct;
import com.camelgames.doomsdayserver.bean.activity.user.UserCatchFishActSteal;
import com.camelgames.doomsdayserver.bean.activity.user.UserCatchFishHistoryAct;
import com.camelgames.doomsdayserver.bean.mail.BroadcastMail;
import com.camelgames.doomsdayserver.bean.mail.CatchFishActRewardMail;
import com.camelgames.doomsdayserver.bean.mail.MailText;
import com.camelgames.doomsdayserver.catchfish.CatchFishDataManager;
import com.camelgames.doomsdayserver.catchfish.LoadCatchFishInitDataEvent;
import com.camelgames.doomsdayserver.catchfish.RankTable;
import com.camelgames.doomsdayserver.configs.CatchFishActivityConf;
import com.camelgames.doomsdayserver.configs.CatchFishActivityConf.CatchFishAchieveConf;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.cross.bean.CatchFishCrossUserInfo;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCCatchFishSteal;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewCatchFishRank;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewCatchFishStealRecord;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.schedule.CheckCatchFishActivityEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.activity.common.CatchFishActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.blackfriday.ConnectLineActivityManager;
import com.camelgames.doomsdayserver.service.items.ItemService;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.lang.StringUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;

/**
 * 捕鱼活动
 * 
 * 
 * @author liming
 * @date   2022-05-26 17:33
 */
public class CatchFishActivityService {

    public static CatchFishActivityService instance;
    private GameStorageManager storageManager;
    
    private ConcurrentHashMap<Long, RankTable<ViewCatchFishRank>> rankCache = new ConcurrentHashMap<>();
    // 排行榜缓存
    private static final int KEY_RANK = 1;
    private static final int TOP_10 = 10;
    private static final int BROADCAST_VALID_TIME = 3600 * 24;
    // 日志-捕鱼
    private static final int LOG_CATCH_BEFORE = 1;
    private static final int LOG_CATCH_AFTER = 2;
    // 日志-偷鱼
    private static final int LOG_STEAL = 3;
    // 日志-被偷
    private static final int LOG_STOLE = 4;
    // 日志
    private static final String LOG_NAME_LEVEL_REWARD = "levelRewardLog";
    private static final String LOG_NAME_ACHIEVE_REWARD = "achieveRewardLog";

    public CatchFishActivityService() {
        instance = this;
    }
    
    public void processLogin(UserInfo user) {
        CatchFishActivityConf actConf = CatchFishActivityManager.instance.getCurrentActConf();
        if (actConf == null) {
            return;
        }
        UserCatchFishAct userAct = getOrCreateUserCatchFishAct(user, actConf.id());
        Optional<Entry<Integer, Integer>> anyAch1006 = userAct.getAchieveMap().entrySet().stream().filter(ent -> {
            return ent.getKey() / 10 == CatchFishAch.Total1006.id();
        }).findAny();
        if (anyAch1006.isPresent()) {
            // 已经有数据，不需要在活动首次登录时计算历史捕鱼成就
            return;
        }
        Map<Integer, Integer> historyAchieve = updateHistoryAchieve(userAct, actConf);
        if (historyAchieve.isEmpty()) {
            return;
        }
        userAct.getAchieveMap().putAll(historyAchieve);
        update(userAct);
    }
    
    public void onBootstrap() {
        CatchFishDataManager.instance.loadInitData();
        ScheduleEventManager.instance.submitWithFixedDelay(new LoadCatchFishInitDataEvent(), Time.Minute, Time.Minute);
        ScheduleEventManager.instance.submitWithFixedDelay(new CheckCatchFishActivityEvent(), Time.Minute, Time.Minute);
    }
    
    public GameStorageManager getStorageManager() {
        return storageManager;
    }
    
    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }
    
    public void create(UserCatchFishActSteal userCatchFishActSteal) {
        storageManager.create(userCatchFishActSteal);
    }
    
    public void create(UserCatchFishAct userCatchFishAct) {
        storageManager.create(userCatchFishAct);
    }
    
    public void delete(UserCatchFishActSteal userCatchFishActSteal) {
        storageManager.delete(userCatchFishActSteal);
    }
    
    public void delete(UserCatchFishAct userCatchFishAct) {
        storageManager.delete(userCatchFishAct);
    }
    
    // 偷鱼记录，按照时间从小到大排序，发给客户端需要倒序
    public Map<Long, UserCatchFishActSteal> getUserCatchFishActSteal(long userId, long actId) {
        List<UserCatchFishActSteal> entryList = storageManager.query(UserCatchFishActSteal.class, userId);
        Map<Long, UserCatchFishActSteal> recordMap = new TreeMap<>(Comparator.reverseOrder());
        for (UserCatchFishActSteal ent : entryList) {
            if (ent.getActivityId() == actId) {
                recordMap.put(ent.getStealTime(), ent);
            }
        }
        return recordMap;
    }
    
    public List<ViewCatchFishStealRecord> stealRecordList(long userId, long actId) {
        Map<Long, UserCatchFishActSteal> userRecord = getUserCatchFishActSteal(userId, actId);
        List<ViewCatchFishStealRecord> recordList = Lists.newArrayList();
        for (UserCatchFishActSteal rec : userRecord.values()) {
            recordList.add(rec.toView());
        }
        return recordList;
    }
    
    /**
     * 活动结束后补发mailType对应的奖励
     */
    public List<UserCatchFishAct> getUserCatchFishActList(long aid, MailType mailType) {
        String sql = "SELECT * FROM " + UserCatchFishAct.EntryTableName + " WHERE activity_id = ? AND score > 0 AND LOCATE(?,mail_type) = 0";
        List<UserCatchFishAct> userList = storageManager.getDbTool().queryList(sql, UserCatchFishAct.class, new Object[] { aid, mailType.id()});
        return userList;
    }
    
    public UserCatchFishAct getUserCatchFishAct(long userId, long actId) {
        List<UserCatchFishAct> entryList = storageManager.query(UserCatchFishAct.class, userId);
        for (UserCatchFishAct ent : entryList) {
            if (ent.getActivityId() == actId) {
                return ent;
            }
        }
        return null;
    }

    public UserCatchFishAct getOrCreateUserCatchFishAct(UserInfo userInfo, long actId) {
        UserCatchFishAct userAct = getUserCatchFishAct(userInfo.getId(), actId);
        if (userAct == null) {
            userAct = new UserCatchFishAct();
            userAct.setUserId(userInfo.getId());
            userAct.setActivityId(actId);
            userAct.setCatchLevel(1);
            userAct.setEnterTime(Time.nowLong());
            create(userAct);
            // 每次活动开始都送一个饵料
            RewardService.getInstance().giveReward(userInfo, GlobalType.itemCatchFishFood.id(), 1);
        }
        return userAct;
    }
    
    public void update(UserCatchFishActSteal userCatchFishActSteal) {
        storageManager.update(userCatchFishActSteal);
    }
    
    public void update(UserCatchFishAct userCatchFishAct) {
        storageManager.update(userCatchFishAct);
    }

    // 捕鱼日志
    public void logCatchBefore(UserCatchFishAct userAct, int distance, int lottCount, Map<Integer, Integer> fishMap, int addScore, Map<Integer, TreeSet<Integer>> pools) {
        try {
            String logParams = GameUtility.convertListToString(Arrays.asList(userAct.getActivityId(), addScore, userAct.getScore(), userAct.getCatchFishCount()));
            String logPools = convertPoolsMapToStr(pools);
            RewardLog catchBeforeLog = new RewardLog(distance, userAct.getFishMapType(), lottCount,
                    logParams + "," + logPools, GameUtility.convertIntMapToStr(fishMap), GameUtility.convertIntMapToStr(userAct.getFishCollectionMap()), GameUtility.convertIntMapToStr(userAct.calcFishCollectionLog()));
            catchBeforeLog.setLogName("CatchFishBeforeLog");
            RequestContext.addRewardLog(userAct.getUserId(), catchBeforeLog);
        } catch (Exception e) {
            LoggerService.error("add CatchFishBeforeLog user {} actId {}, distance {}, lottCount {}, addScore {}, score {}.",
                    userAct.getUserId(), userAct.getActivityId(), distance, lottCount, addScore, userAct.getScore());
        }
    }
    
    public void logCatchAfter(UserCatchFishAct userAct, int distance, int lottCount, Map<Integer, Integer> fishMap, int addScore, int cost) {
        try {
            String logParams = GameUtility.convertListToString(Arrays.asList(userAct.getActivityId(), addScore, userAct.getScore(), userAct.getCatchFishCount(), cost));
            RewardLog catchAfterLog = new RewardLog(distance, userAct.getFishMapType(), lottCount,
                    logParams, GameUtility.convertIntMapToStr(fishMap), GameUtility.convertIntMapToStr(userAct.getFishCollectionMap()), GameUtility.convertIntMapToStr(userAct.calcFishCollectionLog()));
            catchAfterLog.setLogName("CatchFishAfterLog");
            RequestContext.addRewardLog(userAct.getUserId(), catchAfterLog);
        } catch (Exception e) {
            LoggerService.error("add CatchFishAfterLog user {} actId {}, distance {}, lottCount {}, cost {}, addScore {}, score {}.",
                    userAct.getUserId(), userAct.getActivityId(), distance, lottCount, -cost, addScore, userAct.getScore());
        }
    }

    // 偷鱼
    public void logStealOther(UserCatchFishAct userAct, Map<Integer, Integer> stealFishMap, int addScore, int cost) {
        try {
            RewardLog stealLog = new RewardLog(addScore, userAct.getScore(), -cost, userAct.getActivityId() + "", GameUtility.convertIntMapToStr(stealFishMap), GameUtility.convertIntMapToStr(userAct.getFishCollectionMap()));
            stealLog.setLogName("CatchFishStealLog");
            RequestContext.addRewardLog(userAct.getUserId(), stealLog);
        } catch (Exception e) {
            LoggerService.error("add CatchFishStealLog user {} actId {} addScore {}, score {}, cost {}.",
                    userAct.getUserId(), userAct.getActivityId(), addScore, userAct.getScore(), -cost);
        }
    }

    /**
     * 被偷
     *
     * @param score 被偷的积分
     */
    public void logStolen(UserCatchFishAct userAct, int score) {
        try {
            RewardLog stolenLog = new RewardLog(-score, userAct.getScore(), 0, userAct.getActivityId() + "");
            stolenLog.setLogName("CatchFishStolenLog");
            RequestContext.addRewardLog(userAct.getUserId(), stolenLog);
        } catch (Exception e) {
            LoggerService.error("add CatchFishStolenLog user {} actId {} addScore {}, score {}.",
                    userAct.getUserId(), userAct.getActivityId(), score, userAct.getScore());
        }
    }

    private void log(String logName, long userId, long aid, List<Integer> ids) {
        if (ids == null || ids.isEmpty()) {
            return;
        }
        try {
            RewardLog log = new RewardLog(0, 0, 0, aid + "", GameUtility.convertListToString(ids));
            log.setLogName(logName);
            RequestContext.addRewardLog(userId, log);
        } catch (Exception e) {
            LoggerService.error("add {} user {} actId {} ids {}.", logName, userId, aid, GameUtility.convertListToString(ids));
        }
    }

    private String convertPoolsMapToStr(Map<Integer, TreeSet<Integer>> pools) {
        if (pools == null || pools.isEmpty()) {
            return "";
        }
        Map<Integer, String> tmpLog = Maps.newHashMap();
        pools.forEach((k, v) -> {
            tmpLog.put(k, GameUtility.convertListToString(v));
        });
        return JsonUtils.toString(tmpLog);
    }
    
    public JdbcDBTool getCrossWriteDbTool() {
        return GameStorageManager.getInstance().getCrossKingdomWarDbTool();
    }
    
    public JdbcDBTool getCrossReadDbTool() {
        return GameStorageManager.getInstance().getReadCrossKingdomWarDbTool();
    }
    
    /**
     * 查询排行榜
     */
    public RankTable<ViewCatchFishRank> queryRank(UserInfo user, CatchFishActivityConf actConf) {
        return queryRank(user, actConf, false);
    }
    
    public RankTable<ViewCatchFishRank> queryRank(UserInfo user, CatchFishActivityConf actConf, boolean forceUpdate) {
        long now = Time.nowLong();
        RankTable<ViewCatchFishRank> rankTable = rankCache.get(actConf.id());
        if (rankTable != null && !rankTable.timeout(now) && !forceUpdate) {
            return rankTable;
        }
        rankTable = new RankTable<>();
        rankCache.put(actConf.id(), rankTable);
        List<ViewCatchFishRank> result = new ArrayList<>();
        String sql = "SELECT user_id, server_id, user_name, alliance_short_name, alliance_name, icon, custom_icon, icon_box, score FROM "
                + CatchFishCrossUserInfo.EntryTableName
                + " WHERE act_id = ? AND group_id = ? AND score >= ? ORDER BY score DESC, update_time ASC"
                + " LIMIT ?";
        @SuppressWarnings("rawtypes")
        List<Map> resultMap = getCrossReadDbTool().getList(sql, new Object[] { actConf.getBase().getId(), actConf.getGroupId(), actConf.getRankScoreLimit(), actConf.getMaxRank() });
        int rank = 1;
        for (@SuppressWarnings("rawtypes") Map row : resultMap) {
            long uid = ((Number) row.get("user_id")).longValue();
            ViewCatchFishRank view = new ViewCatchFishRank();
            view.userId = uid;
            //int cnServerId = GameUtility.transferServerIdByDataServerId(ConstantConfig.server_id);
            //view.serverId = cnServerId > 0 ? cnServerId : serverId;
            view.serverId = ((Number) row.get("server_id")).intValue();
            view.name = row.get("user_name").toString();
            view.allianceShortName = row.get("alliance_short_name") == null ? "" : row.get("alliance_short_name").toString();
            view.allianceName = row.get("alliance_name") == null ? "" : row.get("alliance_name").toString();
            view.icon = ((Number) row.get("icon")).longValue();
            view.customIcon = ((Number) row.get("custom_icon")).longValue();
            view.iconBox = ((Number) row.get("icon_box")).intValue();
            view.score = ((Number) row.get("score")).intValue();
            view.rankIndex = rank;
            rank++;
            result.add(view);
            //if (user != null && user.getId() == uid) {
            //    rankTable.setMyCrossRank(view);
            //}
        }
        rankTable.setCrossRankList(result);
        rankTable.setRefreshTime(now);
        return rankTable;
    }
    
    // 更新捕鱼成就
    public void updateAchieve(long aid, long userId, List<Integer> totalFishList, List<Integer> singleFishList) {
        updateAchieve(aid, userId, false, GameUtility.convertIntListToMap(totalFishList), GameUtility.convertIntListToMap(singleFishList));
    }
    
    // 更新偷鱼成就
    public void updateStealAchieve(long aid, long userId, List<Integer> totalFishList, List<Integer> singleFishList) {
        updateAchieve(aid, userId, true, GameUtility.convertIntListToMap(totalFishList), GameUtility.convertIntListToMap(singleFishList));
    }
    
    /**
     * 更新玩家成就, 同时更新捕鱼\偷鱼记录
     * 
     * @param steal true:处理偷鱼成就的记录
     * @param totalFishMap 活动期间捕的所有的鱼
     * @param singleFishMap 新捕的鱼(单次补到的鱼)(可能是偷来的)
     */
    private void updateAchieve(long aid, long userId, boolean steal, Map<Integer, Integer> totalFishMap, Map<Integer, Integer> singleFishMap) {
        CatchFishActivityConf actConf = CatchFishActivityManager.instance.getActConfById(aid);
        UserCatchFishAct userAct = getUserCatchFishAct(userId, aid);
        if (userAct == null) {
            return;
        }
        if (totalFishMap != null) {
            if (steal) {
                userAct.setStealFishMap(totalFishMap);
            } else {
                userAct.setFishMap(totalFishMap);
            }
        }
        Map<Integer, Integer> historyMap = null;
        if (singleFishMap != null) {
            historyMap = CatchFishHistoryService.instance.recordHistory(userId, singleFishMap, actConf.getFishConfMap());
        }
        userAct.setAchieveMap(achieve(userAct, actConf, steal, singleFishMap, historyMap));
        update(userAct);
    }

    public Map<Integer, Integer> updateHistoryAchieve(UserCatchFishAct userAct, CatchFishActivityConf actConf) {
        if (userAct == null || actConf == null) {
            return Maps.newHashMap();
        }
        UserCatchFishHistoryAct userHistoryAct = CatchFishHistoryService.instance.getUserCatchFishHistoryAct(userAct.getUserId());
        if (userHistoryAct == null || userHistoryAct.getFishCollectionMap().isEmpty()) {
            return Maps.newHashMap();
        }
        Map<Integer, Integer> achieve = achieve(userAct, actConf, false, Maps.newHashMap(), userHistoryAct.getFishCollectionMap());
        if (achieve == null || achieve.isEmpty()) {
            return Maps.newHashMap();
        }
        Map<Integer, Integer> ach1006 = Maps.newHashMap();
        for (Entry<Integer, Integer> ach : achieve.entrySet()) {
            if (ach.getKey() / 10 == CatchFishAch.Total1006.id()) {
                ach1006.put(ach.getKey(), ach.getValue());
            }
        }
        return ach1006;
    }

    /**
     * 计算成就
     * <p>
     * 正常捕到的鱼和偷到的鱼分开记录，分开算
     *
     * @param steal true:处理偷鱼成就的记录
     * @param singleFishMap 新捕的鱼(单次补到的鱼)(可能是偷来的)
     * @param historyFishMap 历史捕鱼记录
     */
    private Map<Integer, Integer> achieve(UserCatchFishAct userAct, CatchFishActivityConf actConf, boolean steal, Map<Integer, Integer> singleFishMap, Map<Integer, Integer> historyFishMap) {
        
        Map<Integer, Integer> userAch = Maps.newHashMap();
        // 累计捕获$0种鱼
        List<CatchFishAchieveConf> ach1001List = actConf.getAchTypeConfList(CatchFishAch.Total1001);
        if (ach1001List != null) {
            for (CatchFishAchieveConf conf : ach1001List) {
                userAch.put(conf.getId(), Math.min(conf.getCheckNum(), userAct.getFishMap().size()));
            }
        }
        // 累计捕获$0条鱼
        List<CatchFishAchieveConf> ach1002List = actConf.getAchTypeConfList(CatchFishAch.Total1002);
        if (ach1002List != null) {
            int count1002 = (int) userAct.getFishMap().values().stream().collect(Collectors.summarizingInt(Integer::intValue)).getSum();
            for (CatchFishAchieveConf conf : ach1002List) {
                userAch.put(conf.getId(), Math.min(conf.getCheckNum(), count1002));
            }
        }
        // 累计捕获$0星的鱼$1条
        List<CatchFishAchieveConf> ach1003List = actConf.getAchTypeConfList(CatchFishAch.Total1003);
        if (ach1003List != null) {
            for (CatchFishAchieveConf conf : ach1003List) {
                int condStar = conf.getCondList().get(0);
                int condCount= conf.getCondList().get(1);
                int count = 0;
                for (Entry<Integer, Integer> fish : userAct.getFishMap().entrySet()) {
                    if (actConf.getFishStar(fish.getKey()) == condStar) {
                        count += fish.getValue();
                    }
                }
                userAch.put(conf.getId(), Math.min(condCount, count));
            }
        }
        // 累计偷鱼$0条
        List<CatchFishAchieveConf> ach1005List = actConf.getAchTypeConfList(CatchFishAch.Total1005);
        if (ach1005List != null) {
            int count1005 = (int) userAct.getStealFishMap().values().stream().collect(Collectors.summarizingInt(Integer::intValue)).getSum();
            for (CatchFishAchieveConf conf : ach1005List) {
                userAch.put(conf.getId(), Math.min(conf.getCheckNum(), count1005));
            }
        }
        // 单次捕鱼$0条
        List<CatchFishAchieveConf> ach1004List = actConf.getAchTypeConfList(CatchFishAch.Single1004);
        if (ach1004List != null) {
            int count1004 = (int) singleFishMap.values().stream().collect(Collectors.summarizingInt(Integer::intValue)).getSum();
            for (CatchFishAchieveConf conf : ach1004List) {
                if (userAct.getAchieveMap().containsKey(conf.getId()) && userAct.getAchieveMap().get(conf.getId()) >= conf.getCheckNum()) {
                    // 已经完成过了直接跳过
                    userAch.put(conf.getId(), conf.getCheckNum());
                    continue;
                }
                if (count1004 >= conf.getCheckNum()) {
                    userAch.put(conf.getId(), conf.getCheckNum());
                }
            }
        }
        List<CatchFishAchieveConf> ach1006List = actConf.getAchTypeConfList(CatchFishAch.Total1006);
        if (ach1006List != null) {
            //long count = historyFishMap.keySet().stream().filter(actConf::isRareFish).count();
            Map<Integer, Integer> allFishMap = Maps.newHashMap();
            allFishMap.putAll(userAct.getFishMap());
            allFishMap.putAll(userAct.getStealFishMap());
            long count = allFishMap.keySet().stream().filter(actConf::isRareFishById).count();
            for (CatchFishAchieveConf conf : ach1006List) {
                userAch.put(conf.getId(), Math.min(conf.getCheckNum(), (int) count));
            }
        }
        return userAch;
    }

    // 活动icon上的tip
    public List<Long> getTips(UserInfo user) {
        List<Long> tipList = Lists.newArrayList();
        CatchFishActivityConf actConf = CatchFishActivityManager.instance.getCurrentActConf();
        if (actConf == null) {
            return tipList;
        }
        WorldUser u = WorldUserManager.getInstance().getUserRead(user.getId());
        if (u.getCityLevel() + 1 < actConf.getCityLvLimit()) {
            return tipList;
        }
        UserCatchFishAct userAct = CatchFishActivityService.instance.getOrCreateUserCatchFishAct(user, actConf.getBase().getId());
        if (achieveRewardTip(userAct, actConf)
                || levelRewardTip(userAct)
                || challengeTip(user.getId())) {
            tipList.add(actConf.id());
            tipList.add((long) TipShape.box.id());
            return tipList;
        }
        if (dailyFirstLogin(userAct)
                || stealMapNotUseTip(userAct, actConf)
                || fishFoodNotUseTip(user.getId())
                || collectionTip(userAct)) {
            tipList.add(actConf.id());
            tipList.add((long) TipShape.excPoint.id());
        }
        return tipList;
    }

    // 主界面查询协议里的红点
    public List<Integer> tip(UserInfo user, UserCatchFishAct userAct, CatchFishActivityConf actConf) {
        Map<Integer, Integer> tipMap = Maps.newHashMap();
        if (achieveRewardTip(userAct, actConf)) {
            tipMap.put(CatchFishTip.achieveReward.id(), TipShape.box.id());
        }
        if (levelRewardTip(userAct)) {
            tipMap.put(CatchFishTip.levelReward.id(), TipShape.box.id());
        }
        if (challengeTip(user.getId())) {
            tipMap.put(CatchFishTip.challengeReward.id(), TipShape.point.id());
        }
        if (fishFoodNotUseTip(user.getId())) {
            tipMap.put(CatchFishTip.fishFoodNotUse.id(), TipShape.point.id());
        }
        if (stealMapNotUseTip(userAct, actConf)) {
            tipMap.put(CatchFishTip.stealMapNotUse.id(), TipShape.point.id());
        }
        if (collectionTip(userAct)) {
            tipMap.put(CatchFishTip.collection.id(), TipShape.point.id());
        }
        return GameUtility.convertMapToIntList(tipMap);
    }
    
    // 每日首次登录
    private boolean dailyFirstLogin(UserCatchFishAct userAct) {
        long now = Time.nowLong();
        if (Time.isSameDay(now, userAct.getDailyFirstLoginTime())) {
            return false;
        }
        userAct.setDailyFirstLoginTime(now);
        update(userAct);
        return true;
    }

    // 有新捕获的鱼
    private boolean collectionTip(UserCatchFishAct userAct) {
        if (userAct == null || userAct.getTipList() == null) {
            return false;
        }
        return !userAct.getTipList().isEmpty();
    }

    // 当有新完成的挑战任务时，挑战icon显示红点，活动icon上显示叹号，点击一次挑战icon后叹号和红点消失
    private boolean challengeTip(long userId) {
        List<Long> connectLineTipsData = ConnectLineActivityManager.instance.getActTips(userId);
        return connectLineTipsData.size() == 2 && connectLineTipsData.get(1) > 0;
    }

    // "开始捕鱼"按钮上显示红点
    private boolean fishFoodNotUseTip(long userId) {
        return ItemService.instance.getItemCount(userId, GlobalType.itemCatchFishFood.id(), 0) > 0;
    }

    // 排行榜icon上显示红点
    private boolean stealMapNotUseTip(UserCatchFishAct userAct, CatchFishActivityConf actConf) {
        if (userAct == null) {
            return false;
        }
        // 两种偷鱼榜为"空"的情况
        boolean isEmpty = userAct.getStealRankUserMap().isEmpty()
                || userAct.getStealRankUserMap().values().stream().mapToLong(Long::longValue).sum() == userAct.getStealRankUserMap().size();
        return ItemService.instance.getItemCount(userAct.getUserId(), GlobalType.itemCatchFishStealMap.id(), 0) > 0
                && !isEmpty
                && Time.nowInt() >= actConf.getOpenStealTime();
    }

    private boolean levelRewardTip(UserCatchFishAct userAct) {
        if (userAct == null || userAct.getCatchLevelRewardMap() == null) {
            return false;
        }
        return userAct.getCatchLevelRewardMap().containsValue(1);
    }

    private boolean achieveRewardTip(UserCatchFishAct userAct, CatchFishActivityConf actConf) {
        if (userAct == null || userAct.getAchieveMap() == null) {
            return false;
        }
        for (Entry<Integer, Integer> u : userAct.getAchieveMap().entrySet()) {
            CatchFishAchieveConf achieveConf = actConf.getAchConfMap().get(u.getKey());
            if (achieveConf == null) {
                continue;
            }
            if (u.getValue() < achieveConf.getCheckNum() || userAct.getAchieveRewardSet().contains(u.getKey())) {
                continue;
            }
            return true;
        }
        return false;
    }

    /**
     * 更新偷鱼记录
     */
    public void recordSteal(RPCCatchFishSteal.Response r) {
        long now = Time.nowLong();
        Map<Integer, Integer> fishCountMap = GameUtility.convertIntListToMap(r.fishIdCountList);
        UserCatchFishActSteal userRec = new UserCatchFishActSteal();
        userRec.setActivityId(r.request.aid);
        userRec.setUserId(r.request.stealUserId);
        userRec.setEnterTime(now);
        userRec.setStealServerId(r.request.fromServerId);
        userRec.setStealAlliShortName(r.request.viewUserInfo.allianceShortName);
        userRec.setStealAlliName(r.request.viewUserInfo.allianceName);
        userRec.setStealName(r.request.viewUserInfo.name);
        userRec.setScore(r.addScore);
        userRec.setFishNum((int) fishCountMap.values().stream().collect(Collectors.summarizingInt(Integer::intValue)).getSum());
        userRec.setStealTime(now);
        create(userRec);
    }

    // 检查抽N次的饵料够不够
    public void checkFishFoodCount(UserCatchFishAct userAct, long userId, CatchFishActivityConf actConf, int type) {
        int foodCount = ItemService.instance.getItemCount(userId, GlobalType.itemCatchFishFood.id(), 0);
        int needFood = actConf.getFoodNum() * type;
        Assertion.isTrue(foodCount >= needFood, RPCErrorType.ErrorDataError,
                "user %d fish food num %d, need num %d.",
                userId, foodCount, needFood);
    }
    
    public void testSendMail(Long aid, Long userId, Integer mailType) {
        try {
            if (mailType ==  MailType.CatchFishLevelReward.id()) {
                sendLevelReward(aid);
            }
        } catch (Exception e) {
            LoggerService.debug("activity id " + aid + " sendLevelReward failed.", e);
        }
        try {
            if (mailType ==  MailType.CatchFishAchieveReward.id()) {
                sendAchieveReward(aid);
            }
        } catch (Exception e) {
            LoggerService.debug("activity id " + aid + " sendAchieveReward failed.", e);
        }
        try {
            if (mailType ==  MailType.CatchFishRankReward.id()) {
                sendRankReward(aid);
            }
            CopyOnWriteArrayList<BroadcastMail> broadcasts = SystemMailManager.instance.broadcasts;
            if (userId != null) {
                UserInfo userInfo = AccountService.instance.getUserInfo(userId);
                if (userInfo != null) {
                    for (BroadcastMail c : broadcasts) {
                        if (c.getMailType() != MailType.CatchFishTop10) {
                            continue;
                        }
                        sendTop10Mail(userInfo, c);
                    }
                }
            }
        } catch (Exception e) {
            LoggerService.error("activity id " + aid + " sendRankReward failed.", e);
        }
        try {
            if (mailType == MailType.CatchFishConnectLineAutoGetReward.id()) {
                ConnectLineActivityManager.instance.checkRewardUnTake(aid, true);
            }
        } catch (Exception e) {
            LoggerService.error("activity id " + aid + " ConnectLine checkRewardUnTake failed.", e);
        }
    }
    
    public void sendLevelReward(long aid) {
        CatchFishActivityConf actConf = CatchFishActivityManager.instance.getActConfById(aid);
        if (actConf == null) {
            LoggerService.debug("activity id error {}", aid);
            return;
        }
        MailType type = MailType.CatchFishLevelReward;
        List<UserCatchFishAct> userActList = getUserCatchFishActList(aid, type);
        for (UserCatchFishAct userAct : userActList) {
            if (userAct.getRewardMailSet().contains(type.id())) {
                continue;
            }
            List<Integer> logs = Lists.newArrayList();
            List<Reward> rewardList = Lists.newArrayList();
            for (Entry<Integer, Integer> u : userAct.getCatchLevelRewardMap().entrySet()) {
                if (u.getValue() != 1) {
                    continue;
                }
                logs.add(u.getKey());
                rewardList = RewardUtil.combine(rewardList, actConf.getLevelConfMap().get(u.getKey()).getRewardList());
            }
            userAct.getRewardMailSet().add(type.id());
            update(userAct);
            if (rewardList.isEmpty()) {
                continue;
            }
            sendMail(MailType.CatchFishLevelReward, userAct.getUserId(), actConf, CatchFishActivityConf.mail_title_level, CatchFishActivityConf.mail_content_level, rewardList);
            log(LOG_NAME_LEVEL_REWARD, userAct.getUserId(), userAct.getActivityId(), logs);
        }
    }
    
    public void sendAchieveReward(long aid) {
        CatchFishActivityConf actConf = CatchFishActivityManager.instance.getActConfById(aid);
        if (actConf == null) {
            LoggerService.debug("activity id error {}", aid);
            return;
        }
        MailType type = MailType.CatchFishAchieveReward;
        List<UserCatchFishAct> userActList = getUserCatchFishActList(aid, type);
        for (UserCatchFishAct userAct : userActList) {
            if (userAct.getRewardMailSet().contains(type.id())) {
                continue;
            }
            List<Integer> logs = Lists.newArrayList();
            List<Reward> rewardList = Lists.newArrayList();
            for (Entry<Integer, Integer> u : userAct.getAchieveMap().entrySet()) {
                CatchFishAchieveConf conf = actConf.getAchConfMap().get(u.getKey());
                if (u.getValue() >= conf.getCheckNum() && !userAct.getAchieveRewardSet().contains(u.getKey())) {
                    rewardList = RewardUtil.combine(rewardList, conf.getRewardList());
                    userAct.getAchieveRewardSet().add(u.getKey());
                    logs.add(u.getKey());
                }
            }
            userAct.getRewardMailSet().add(type.id());
            update(userAct);
            if (rewardList.isEmpty()) {
                continue;
            }
            sendMail(MailType.CatchFishAchieveReward, userAct.getUserId(), actConf, CatchFishActivityConf.mail_title_achieve, CatchFishActivityConf.mail_content_achieve, rewardList);
            log(LOG_NAME_ACHIEVE_REWARD, userAct.getUserId(), userAct.getActivityId(), logs);
        }
    }
    
    
    /**
     * 可用于测试接口
     */
    public void sendRankReward(long aid) {
        CatchFishActivityConf actConf = CatchFishActivityManager.instance.getActConfById(aid);
        if (actConf == null) {
            LoggerService.debug("activity id error {}", aid);
            return;
        }
        RankTable<ViewCatchFishRank> queryRank = queryRank(null, actConf, true);
        String[] top10Names = new String[TOP_10];
        int idx = 0;
        for (ViewCatchFishRank user : queryRank.getCrossRankList()) {
            if (user.rankIndex <= TOP_10) {
                String serverIdStr = GameUtility.transferServerIdStrByDataServerId(user.serverId);
                if (!StringUtils.isEmpty(user.allianceShortName)) {
                    top10Names[idx++] = String.format("(%s) (%s)%s", serverIdStr, user.allianceShortName, user.name);
                } else {
                    top10Names[idx++] = String.format("(%s) %s", serverIdStr, user.name);
                }
            }
            if (user.serverId != ConstantConfig.server_id) {
                continue;
            }
            UserCatchFishAct userAct = getUserCatchFishAct(user.userId, aid);
            if (userAct == null) {
                LoggerService.debug("user {} UserCatchFishAct is null.", user.userId);
                continue;
            }
            if (userAct.getRewardMailSet().contains(MailType.CatchFishRankReward.id())) {
                continue;
            }
            userAct.getRewardMailSet().add(MailType.CatchFishRankReward.id());
            update(userAct);
            ActivityRankRewardConf rankRewardConf = actConf.getRankReward(user.rankIndex);
            sendMail(MailType.CatchFishRankReward, user.userId, actConf, CatchFishActivityConf.mail_title_rank, CatchFishActivityConf.mail_content_rank, rankRewardConf.getRewards(), user.rankIndex);
        }
        top10BroadcastMail(actConf, top10Names);
    }

    private void top10BroadcastMail(CatchFishActivityConf actConf, String[] top10Names) {
        int now = Time.nowInt();
        BroadcastMail broadcast = new BroadcastMail();
        broadcast.setActivityId(actConf.id());
        broadcast.setTitleId(-1L);
        broadcast.setContentId(-1L);
        broadcast.setSendTime(now);
        broadcast.setStart(now);
        broadcast.setEnd(actConf.getBase().getEndTime() + BROADCAST_VALID_TIME);
        broadcast.setMailType(MailType.CatchFishTop10);
        Map<String, String> extData = Maps.newHashMap();
        extData.put("top10Names", JsonUtils.toString(top10Names));
        broadcast.setExtData(extData);
        MailService.instance.create(broadcast);
    }

    public void sendTop10Mail(UserInfo user, BroadcastMail broadcast) {
        CatchFishActivityConf actConf = CatchFishActivityManager.instance.getActConfById(broadcast.getActivityId());
        if (actConf == null) {
            LoggerService.debug("user {} aid {} actConf is null.", user.getId(), broadcast.getActivityId());
            return;
        }
        List<String> top10Names = (List<String>) JsonUtils.fromStringToList(broadcast.getExtData().get("top10Names"));
        String title = actConf.getBase().getl10nTextNull(CatchFishActivityConf.mail_title_top10, user.getLanguage());
        String content = actConf.getBase().getl10nTextNull(CatchFishActivityConf.mail_content_top10, user.getLanguage(),
                top10Names.get(0), top10Names.get(1), top10Names.get(2), top10Names.get(3), top10Names.get(4),
                top10Names.get(5), top10Names.get(6), top10Names.get(7), top10Names.get(8), top10Names.get(9));

        CatchFishActRewardMail mail = new CatchFishActRewardMail();
        mail.setMailType(broadcast.getMailType());
        mail.setSender(UserInfo.ADMIN_USER);
        mail.setReceiver(user.getId());
        mail.setUserId(user.getId());
        mail.setActivityId(broadcast.getActivityId());
        if (StringUtils.isNotBlank(title)) {
            MailText titleText = new MailText();
            titleText.setDefaultLan(user.getLanguage());
            titleText.setText(user.getLanguage(), title);
            titleText.setType(MailTextType.Title);
            TextService.instance.create(titleText);
            mail.setTitle(titleText.getId());
        }
        if (StringUtils.isNotBlank(content)) {
            MailText contentText = new MailText();
            contentText.setDefaultLan(user.getLanguage());
            contentText.setText(user.getLanguage(), content);
            contentText.setType(MailTextType.Content);
            TextService.instance.create(contentText);
            mail.setContent(contentText.getId());
        }
        MailService.instance.createNewMail(mail);
    }
    
    public void sendMail(MailType mailType, long userId, CatchFishActivityConf conf, String titleId, String contentId, List<Reward> rewards, Object...params) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        if (user == null || !user.isLocalUser()) {
            return;
        }
        CatchFishActRewardMail mail = new CatchFishActRewardMail();
        mail.setReceiver(userId);
        mail.setUserId(userId);
        mail.setMailType(mailType);
        mail.setActivityId(conf.getBase().getId());
        mailText(mail, conf.getBase(), titleId, user.getLanguage(), ServerEnums.MailTextType.Title);
        mailText(mail, conf.getBase(), contentId, user.getLanguage(), ServerEnums.MailTextType.Content, params);
        mail.setReward(RewardUtil.toList(rewards));
        MailService.instance.createRewardMail(mail);
    }

    private void mailText(CatchFishActRewardMail mail, ActivityBaseConf base, String textId, GameLanguage language, MailTextType type, Object...params) {
        String str = base.getl10nTextNull(textId, language, params);
        if (str == null) {
            return;
        }
        MailText contentText = new MailText();
        contentText.setDefaultLan(language);
        contentText.setText(language, str);
        contentText.setType(type);
        TextService.instance.create(contentText);
        if (MailTextType.Title.id() == type.id()) {
            mail.setTitle(contentText.getId());
        } else if (MailTextType.Content.id() == type.id()) {
            mail.setContent(contentText.getId());
        }
    }

    public void removeNewTips(long userId, List<Integer> removeIds) {
        CatchFishActivityConf conf = CatchFishActivityManager.instance.getCurrentActConf();
        if (conf != null && conf.isShowNewTip()) {
            UserCatchFishAct userAct = getUserCatchFishAct(userId, conf.id());
            if (userAct != null) {
                Set<Integer> newTipsSet = conf.getNewTipsSet();
                Set<Integer> finishNewTips = userAct.getFinishNewTips();
                for (Integer removeId : removeIds) {
                    if (newTipsSet.contains(removeId)) {
                        finishNewTips.add(removeId);
                    }
                }
                update(userAct);
            }
        }
    }

}
