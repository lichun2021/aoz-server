package com.camelgames.crosskingdomwarserver.service;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import com.camelgames.crosskingdomwarserver.GameStorageManager;
import com.camelgames.crosskingdomwarserver.activity.CatchFishActivityCrossManager;
import com.camelgames.doomsdayserver.GameEnums.RankInfoType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.catchfish.beans.centerdb.CatchFishAct;
import com.camelgames.doomsdayserver.catchfish.beans.centerdb.CatchFishActServer;
import com.camelgames.doomsdayserver.configs.CatchFishActivityConf;
import com.camelgames.doomsdayserver.configs.CatchFishActivityConf.FishConf;
import com.camelgames.doomsdayserver.configs.CatchFishActivityConf.PoolStealConf;
import com.camelgames.doomsdayserver.cross.bean.CatchFishCrossUserInfo;
import com.camelgames.doomsdayserver.grouppurchasing.bean.centerdb.GroupPurchasingActServer;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewCatchFishRank;
import com.camelgames.doomsdayserver.service.activity.common.CatchFishActivityManager;
import com.camelgames.doomsdayserver.service.rank.RankUnit;
import com.camelgames.doomsdayserver.service.rank.Ranking;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.ApplicationBeanFactory;
import com.camelgames.tools.RandomElementFactory;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

public class CatchFishActivityCrossService {

    public static CatchFishActivityCrossService instance;
    protected GameStorageManager storageManager;
    //protected JdbcDBTool dbTool = (JdbcDBTool) ApplicationBeanFactory.getBean("dbTool");
    
    public CatchFishActivityCrossService() {
        instance = this;
    }
    
    // 为减少查询数据库次数，用于偷鱼的排行榜，启服务器需要加载，需要过期，需要实时更新
    // 上榜的玩家需要限制积分，启动服务器加载时sql中限制，玩家积分改变时，积分低于上榜积分则移除，被偷的次数到上限也移除
    // key1:activityId key2:groupId value:Ranking
    private Map<Long, ConcurrentHashMap<Integer, Ranking>> rankCache = new ConcurrentHashMap<>();
    private Map<Long, ConcurrentHashMap<Integer, Ranking>> rankAllCache = new ConcurrentHashMap<>();
    
    public void onBootstrap() {
        
    }
    
    /**
     * 更新偷鱼专用的排行榜
     * 
     * @param aid
     * @param groupId
     * @param userId
     * @param score
     * @param time
     * @param stealTimes userId被偷的次数
     */
    public void updateRankCache(long aid, int groupId, long userId, long score, long time, int stealTimes) {
        CatchFishActivityConf actConf = CatchFishActivityCrossManager.instance.getActConfById(aid);
        if (stealTimes >= actConf.getStealTimes() || score < actConf.getStealScoreLimit()) {
            rankAllCache.get(aid).get(groupId).recordRanking(userId, score, Long.MAX_VALUE - time);
            rankCache.get(aid).get(groupId).remove(userId);
            LoggerService.debug("remove aid {} user {} rank from cache, score {} times {}.", aid, userId, score, stealTimes);
        } else {
            updateRankCache(aid, groupId, userId, score, time);
        }
    }
    
    /**
     * 更新偷鱼专用的排行榜
     * 
     * @param aid
     * @param groupId
     * @param userId
     * @param score
     * @param time
     */
    public void updateRankCache(long aid, int groupId, long userId, long score, long time) {
        rankAllCache.get(aid).get(groupId).recordRanking(userId, score, Long.MAX_VALUE - time);
        CatchFishActivityConf actConf = CatchFishActivityCrossManager.instance.getActConfById(aid);
        if (score < actConf.getStealScoreLimit()) {
            return;
        }
        rankCache.get(aid).get(groupId).recordRanking(userId, score, Long.MAX_VALUE - time);
        LoggerService.debug("update aid {} user {} rank cache, score {}.", aid, userId, score);
    }
    
    // 启动服务器时加载排行榜缓存
    @SuppressWarnings("rawtypes")
    public void loadRankCache() {
        CatchFishActivityConf actConf = CatchFishActivityCrossManager.instance.getCurrentActConf();
        if (actConf == null || !actConf.getBase().isValid()) {
            return;
        }
        long aid = actConf.getBase().getId();
        if (rankCache.containsKey(aid) && !rankCache.get(aid).isEmpty()
                && rankAllCache.containsKey(aid) && !rankAllCache.get(aid).isEmpty()) {
            return;
        }
        createEmptyRankMap(actConf);
        JdbcDBTool dbTool = (JdbcDBTool) ApplicationBeanFactory.getBean("dbTool");
        String sql = "SELECT user_id, group_id, score, update_time, stolen_times FROM "
                + CatchFishCrossUserInfo.EntryTableName
                + " WHERE act_id = ? AND score >= ? ORDER BY score DESC, update_time ASC";
                //+ " LIMIT ?";
        List<Map> resultMap = dbTool.getList(sql, new Object[] { aid, 0});
        for (Map row : resultMap) {
            int groupId = ((Number) row.get("group_id")).intValue();
            long userId = ((Number) row.get("user_id")).longValue();
            long score = ((Number) row.get("score")).intValue();
            long updateTime = ((Number) row.get("update_time")).longValue();
            int stolenTimes = ((Number) row.get("stolen_times")).intValue();
            updateRankCache(aid, groupId, userId, score, updateTime, stolenTimes);
        }
    }

    // 若活动开启，则创建排行榜缓存，避免多用户同时创建自己组的排行榜
    private void createEmptyRankMap(CatchFishActivityConf actConf) {
        ConcurrentHashMap<Integer, Ranking> groupMap = new ConcurrentHashMap<>();
        for (int groupId : actConf.getGroupMap().keySet()) {
            groupMap.put(groupId, new Ranking(RankInfoType.CatchFishRank));
        }
        rankCache.put(actConf.getBase().getId(), groupMap);
        LoggerService.debug("activity id {} createEmptyRankMap.", actConf.getBase().getId());
        createEmptyRankAllMap(actConf);
    }
    
    private void createEmptyRankAllMap(CatchFishActivityConf actConf) {
        ConcurrentHashMap<Integer, Ranking> groupMap = new ConcurrentHashMap<>();
        for (int groupId : actConf.getGroupMap().keySet()) {
            groupMap.put(groupId, new Ranking(RankInfoType.CatchFishRank));
        }
        rankAllCache.put(actConf.getBase().getId(), groupMap);
        LoggerService.debug("activity id {} createEmptyRankAllMap.", actConf.getBase().getId());
    }
    
    // 清理过期的排行缓存
    public void clearRankCache() {
        if (rankCache.isEmpty() && rankAllCache.isEmpty()) {
            return;
        }
        Set<Long> aidSet = Sets.newHashSet();
        aidSet.addAll(rankCache.keySet());
        aidSet.addAll(rankAllCache.keySet());
        long now = Time.nowLong();
        for (Long aid : aidSet) {
            CatchFishActivityConf actConf = CatchFishActivityCrossManager.instance.getActConfById(aid);
            if (actConf == null || now >= actConf.getBase().getEndTime() * 1000L + 10 * Time.Minute) {
                // 活动结束10分钟后清除排行榜缓存
                rankCache.remove(aid);
                rankAllCache.remove(aid);
                LoggerService.debug("clear catch fish rank cache, activity id {}.", aid);
            }
        }
    }
    
    public void create(CatchFishCrossUserInfo catchFishCrossUserInfo) {
        storageManager.create(catchFishCrossUserInfo);
    }
    
    public void delete(CatchFishCrossUserInfo catchFishCrossUserInfo) {
        storageManager.delete(catchFishCrossUserInfo);
    }
    
    public CatchFishCrossUserInfo getCatchFishCrossUserInfo(long aid, long userId) {
        List<CatchFishCrossUserInfo> entryList = storageManager.query(CatchFishCrossUserInfo.class, userId);
        for (CatchFishCrossUserInfo c : entryList) {
            if (c.getAid() == aid) {
                return c;
            }
        }
        return null;
    }
    
    public CatchFishCrossUserInfo getOrCreateFishCrossUserInfo(long aid, long userId, int groupId, int serverId) {
        CatchFishCrossUserInfo userInfo = getCatchFishCrossUserInfo(aid, userId);
        if (userInfo == null) {
            userInfo = new CatchFishCrossUserInfo();
            userInfo.setAid(aid);
            userInfo.setUserId(userId);
            userInfo.setGroupId(groupId);
            userInfo.setServerId(serverId);
            create(userInfo);
        }
        return userInfo;
    }
    
    public void update(CatchFishCrossUserInfo catchFishCrossUserInfo) {
        storageManager.update(catchFishCrossUserInfo);
    }
    
    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }
    
    /**
     * 
     * @param actConf
     * @param groupId
     * @param userId
     * @return List: userId
     */
    public List<RankUnit> queryStealRank(CatchFishActivityConf actConf, int groupId, long userId) {
        long aid = actConf.getBase().getId();
        Ranking ranking = rankCache.get(aid).get(groupId);
        int forward = 25;
        int backward = 25;
        List<RankUnit> intervalList = ranking.interval(userId, forward, backward);
        if (intervalList == null) {
            return null;
        }
        if (intervalList.size() <= 5) {
            return intervalList;
        }
        RandomElementFactory<RankUnit> random = new RandomElementFactory<>();
        for (RankUnit u : intervalList) {
            random.add(u, 1);
        }
        List<RankUnit> randomList = Lists.newArrayList();
        int end = 0;
        while (randomList.size() < 5) {
            RankUnit rankUnit = random.get();
            if (randomList.contains(rankUnit)) {
                continue;
            }
            randomList.add(rankUnit);
            if (end++ > (forward + backward) * 2) {
                break;
            }
        }
        return randomList;
    }

    /**
     * 偷鱼
     * 
     * @param actConf
     * @param userId 偷鱼
     * @param stealUserId 被偷
     * @return
     */
    public Map<Integer, Integer> stealFish(CatchFishActivityConf actConf, long userId, long stealUserId) {
        
        long aid = actConf.getBase().getId();
        PoolStealConf stealConf = actConf.getPoolStealConf();
        Integer count = stealConf.getStealCountWeight().get();
        CatchFishCrossUserInfo stealUserInfo = getCatchFishCrossUserInfo(aid, stealUserId);
        RandomElementFactory<Integer> fishIdRandom = new RandomElementFactory<>();
        Set<Integer> fishIds = Sets.newHashSet();
        if (!stealUserInfo.getFishMap().isEmpty()) {
            fishIds.addAll(stealUserInfo.getFishMap().keySet());
        } else {
            fishIds.addAll(stealUserInfo.getFishStealMap().keySet());
        }
        for (Integer id : fishIds) {
            if (actConf.getPoolStealConf().getFishWeightMap().containsKey(id)) {
                fishIdRandom.add(id, actConf.getPoolStealConf().getFishWeightMap().get(id));
            }
        }
        Set<Integer> fishSet = Sets.newHashSet();
        // 偷鱼只能偷到CatchIdCount种
        int loop = 0;
        while (fishSet.size() < actConf.getStealIdCount()) {
            fishSet.add(fishIdRandom.get());
            if (loop++ > 100) {
                break;
            }
        }
        RandomElementFactory<Integer> fishRandom = new RandomElementFactory<>();
        for (Integer fishId : fishSet) {
            fishRandom.add(fishId, stealConf.getFishWeightMap().get(fishId));
        }
        Map<Integer, Integer> fishMap = Maps.newHashMap();
        for (int i = 0; i < count; i++) {
            Integer id = fishRandom.get();
            Integer cnt = fishMap.get(id);
            fishMap.put(id, cnt == null ? 1 : cnt + 1);
        }
        return fishMap;
    }

    /**
     * 查询被偷玩家的排行榜信息
     * 
     * @param actConf
     * @param queryUserIdList 被偷的5个玩家
     * @param refresh 只用于刷新状态，不用于刷新偷鱼排行榜
     * @return
     */
    public List<ViewCatchFishRank> stealRankInfo(CatchFishActivityConf actConf, List<RankUnit> queryUserIdList, boolean refresh) {
        List<ViewCatchFishRank> viewList = Lists.newArrayList();
        if (queryUserIdList == null) {
            return viewList;
        }
        Ranking ranking = null;
        for (RankUnit unit : queryUserIdList) {
            CatchFishCrossUserInfo userInfo = getCatchFishCrossUserInfo(actConf.getBase().getId(), unit.getId());
            if (userInfo == null) {
                // 理论上这里不会空指针，但是防止开发服删数据
                LoggerService.debug("stealRankInfo userId {} has been deleted.", unit.getId());
                continue;
            }
            if (!rankAllCache.containsKey(actConf.id())) {
                LoggerService.debug("aid {} rankAllCache not have userId {}.", actConf.id(), unit.getId());
                continue;
            }
            ranking = rankAllCache.get(actConf.id()).get(userInfo.getGroupId());
            if (!ranking.hasRanking(userInfo.getUserId())) {
                LoggerService.debug("aid {} rankAllCache not have userId {} group id {}.", actConf.id(), unit.getId(), userInfo.getGroupId());
                continue;
            }
            ViewCatchFishRank view = new ViewCatchFishRank();
            view.userId = userInfo.getUserId();
            view.serverId = userInfo.getServerId();
            view.name = userInfo.getUserName();
            view.allianceShortName = userInfo.getAllianceShortName();
            view.allianceName = userInfo.getAllianceName();
            view.customIcon = userInfo.getCustomIcon();
            view.icon = userInfo.getIcon();
            view.iconBox = userInfo.getIconBox();
            view.rankIndex = ranking.findById(userInfo.getUserId()).getIndex() + 1;
            view.score = (int) unit.getScore();
            if (refresh) {
                view.isSteal = userInfo.getStolenTimes() > actConf.getStealTimes();
            }
            viewList.add(view);
        }
        return viewList;
    }

    /**
     * 更新一下未刷新的信息
     * 
     * @param actConf
     * @param stealIdList
     * @return
     */
    public List<ViewCatchFishRank> updateStealRankState(boolean refresh, CatchFishActivityConf actConf, int groupId, List<Long> stealIdList) {
        List<RankUnit> rankList = Lists.newArrayList();
        Map<Integer, Ranking> groupMap = rankAllCache.get(actConf.getBase().getId());
        if (groupMap != null && groupMap.containsKey(groupId)) {
            Ranking ranking = groupMap.get(groupId);
            if (ranking != null) {
                for (long userId : stealIdList) {
                    if (ranking.hasRanking(userId)) {
                        rankList.add(ranking.findById(userId));
                    }
                }
            }
        }
        return stealRankInfo(actConf, rankList, refresh);
    }

    public CatchFishActServer findCatchFishActServer(long aid, int serverId) {
        List<CatchFishActServer> servers = this.storageManager.query(CatchFishActServer.class, aid);
        for (CatchFishActServer actServer : servers) {
            if (actServer.getServerId() == serverId) {
                return actServer;
            }
        }
        return null;
    }

    public void createActServer(CatchFishActivityConf actConf) {
        JdbcDBTool activityDBTool = (JdbcDBTool) ApplicationBeanFactory.getBean("activityDBTool");
        JdbcDBTool ssoDBTool = (JdbcDBTool) ApplicationBeanFactory.getBean("ssoDbTool");
        String sql1 = "select distinct server_id from activity_server where activity_id=" + actConf.id() + " and enable=1 and server_id>=0";
        List<Integer> serverIds = activityDBTool.getJdbcTemplate().queryForList(sql1, Integer.class);
        String sql2 = "select host_id from server_info where host_id>=0";
        List<Integer> notMergeServerIds = ssoDBTool.getJdbcTemplate().queryForList(sql2, Integer.class);
        if (!new HashSet<>(notMergeServerIds).containsAll(serverIds)) {
            LoggerService.debug("act {} server merge error", actConf.id());
            return;
        }
        for (int serverId : serverIds) {
            CatchFishActServer svr = this.findCatchFishActServer(actConf.id(), serverId);
            if (svr == null) {
                svr = new CatchFishActServer();
                svr.setActivityId(actConf.id());
                svr.setServerId(serverId);
                this.storageManager.create(svr);
            }
        }
    }

    public void create(CatchFishAct catchFishAct) {
        this.storageManager.create(catchFishAct);
    }

    public CatchFishAct findCatchFishAct(long activityId) {
        return this.storageManager.get(CatchFishAct.class, activityId);
    }

    public void update(CatchFishAct catchFishAct) {
        this.storageManager.update(catchFishAct);
    }

    public void createCatchFishAct(CatchFishActivityConf catchFishActivityConf) {
        CatchFishAct act = findCatchFishAct(catchFishActivityConf.id());
        if (act == null) {
            act = new CatchFishAct();
            act.setActId(catchFishActivityConf.id());
            act.setStartTime(catchFishActivityConf.getBase().getBeginTime());
            act.setEndTime(catchFishActivityConf.getBase().getEndTime());
            create(act);
            return;
        }
        if (act.getStartTime() != catchFishActivityConf.getBase().getBeginTime()
                || act.getEndTime() != catchFishActivityConf.getBase().getEndTime()) {
            act.setStartTime(catchFishActivityConf.getBase().getBeginTime());
            act.setEndTime(catchFishActivityConf.getBase().getEndTime());
            update(act);
        }
    }

    public void testPrintRankCache(long aid, int group, int topN) {
        CatchFishActivityConf actConf = CatchFishActivityCrossManager.instance.getActConfById(aid);
        if (actConf == null) {
            LoggerService.debug("testPrintRankCache actConf is null, actId {}.", aid);
            return;
        }
        ConcurrentHashMap<Integer, Ranking> groupMap = rankAllCache.get(aid);
        if (groupMap == null || groupMap.isEmpty()) {
            return;
        }
        Ranking ranking = groupMap.get(group);
        if (ranking == null) {
            return;
        }
        StringBuilder logs = new StringBuilder();
        List<RankUnit> topNList = ranking.topN(topN);
        int len = topNList.size();
        for (int i = 0; i < len; i++) {
            RankUnit unit = topNList.get(i);
            logs.append(GameUtility.convertListToString(Arrays.asList(unit.getId(), unit.getIndex(), unit.getScore(), unit.getScore2())));
            if (i == len - 1) {
                continue;
            }
            logs.append("\n");
        }
        if (logs.length() > 0) {
            LoggerService.debug(logs.toString());
        } else {
            LoggerService.debug("print empty rank-all-cache, aid {} group {} topN {}.", aid, group, topN);
        }
        ConcurrentHashMap<Integer, Ranking> groupRankCache = rankCache.get(aid);
        if (groupRankCache == null || groupRankCache.isEmpty()) {
            return;
        }
        Ranking rankCache = groupRankCache.get(group);
        if (rankCache == null) {
            return;
        }
        StringBuilder logs2 = new StringBuilder();
        List<RankUnit> rankCacheTopN = rankCache.topN(topN);
        int len2 = rankCacheTopN.size();
        for (int i = 0; i < len2; i++) {
            RankUnit unit = rankCacheTopN.get(i);
            logs2.append(GameUtility.convertListToString(Arrays.asList(unit.getId(), unit.getIndex(), unit.getScore(), unit.getScore2())));
            if (i == len2 - 1) {
                continue;
            }
            logs2.append("\n");
        }
        if (logs2.length() > 0) {
            LoggerService.debug(logs2.toString());
        } else {
            LoggerService.debug("print empty rank-cache, aid {} group {} topN {}.", aid, group, topN);
        }
    }
}
