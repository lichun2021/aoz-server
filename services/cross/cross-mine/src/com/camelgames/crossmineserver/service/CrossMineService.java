package com.camelgames.crossmineserver.service;

import com.camelgames.Assertion;
import com.camelgames.crossmineserver.GameStorageManager;
import com.camelgames.crossmineserver.bean.CrossMineBattleLog;
import com.camelgames.crossmineserver.bean.CrossMineFarmLog;
import com.camelgames.crossmineserver.bean.CrossMineNodeInfo;
import com.camelgames.crossmineserver.bean.CrossMineServerUserBattle;
import com.camelgames.crossmineserver.configs.MineOpenConf;
import com.camelgames.crossmineserver.configs.MineOpenConfManager;
import com.camelgames.crossmineserver.configs.MineOutputConf;
import com.camelgames.crossmineserver.configs.MineOutputConfManager;
import com.camelgames.crossmineserver.schedule.CrossMineScheduleEvent;
import com.camelgames.crossmineserver.schedule.CrossMineScheduleEventManager;
import com.camelgames.crossmineserver.schedule.FinishFarmCrossMineNodeEvent;
import com.camelgames.crossmineserver.world.CrossMineNode;
import com.camelgames.crossmineserver.world.CrossMineNodeManager;
import com.camelgames.crossmineserver.world.WorldCrossMineUserBattle;
import com.camelgames.crossmineserver.world.WorldCrossMineUserBattleManager;
import com.camelgames.doomsdayserver.GameEnums.BattleFieldPosition;
import com.camelgames.doomsdayserver.GameEnums.CrossMineActionFailedType;
import com.camelgames.doomsdayserver.GameEnums.CrossMineBattleResult;
import com.camelgames.doomsdayserver.GameEnums.EngineBattleType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.CrossMineGlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.crosslaba.bean.CrossLabaActInfo;
import com.camelgames.doomsdayserver.crosslaba.bean.CrossLabaActUser;
import com.camelgames.doomsdayserver.crosslaba.bean.CrossLabaAlliInfo;
import com.camelgames.doomsdayserver.crosslaba.bean.CrossLabaUserInfo;
import com.camelgames.doomsdayserver.crossmine.bean.CrossMineNewsFeed;
import com.camelgames.doomsdayserver.crossmine.bean.CrossMineServerAlliance;
import com.camelgames.doomsdayserver.crossmine.bean.CrossMineServerUserBase;
import com.camelgames.doomsdayserver.crossmine.bean.CrossMineServerUserEffect;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleData;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleTroopData;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCBattleFight;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.crossmine.RPCAdjustMineNode;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.crossmine.RPCHarvestMineNode;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.crossmine.RPCListMineNodes;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.crossmine.RPCOccupyMineNode;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.crossmine.RPCRobMineNode;
import com.camelgames.doomsdayserver.messagepack.messages.view.crossmine.ViewCrossMineNode;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.battle.TroopFormation;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.RamCache;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import org.apache.commons.lang.StringUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class CrossMineService {

    public static CrossMineService instance;

    protected GameStorageManager storageManager;

    protected JdbcDBTool dbTool;

    protected JdbcDBTool crossMineReadDbTool;
    /**
     * 游戏服务器ID和内部GroupId的对应关系
     * 
     * key: serverId
     * 
     * value: groupId
     * 
     */
    protected ConcurrentHashMap<Integer, Integer> serverGroupMapping = new ConcurrentHashMap<>();

    /**
     * groupId和List<Integer> server列表的对应关系
     */
    protected ConcurrentHashMap<Integer, List<Integer>> groupServerMapping = new ConcurrentHashMap<Integer, List<Integer>>();

    /**
     * 服务器和合并以后的服务器对应关系
     * 
     * key: 原始的服务器ID,注意，如果一个服务器没有被合并过，那么在这个map里面不会有记录
     * 
     * value： 合服以后的服务器ID
     * 
     */
    protected ConcurrentHashMap<Integer, Integer> serverMergeMapping = new ConcurrentHashMap<Integer, Integer>();

    /**
     * 记录一个服务器是由哪些服务器合并的
     * 
     * key: 当前服务器ID, 注意如果，当前服务器没有被合并过，那么在map里面不会有记录
     * 
     * value: 被合并的服务器列表，注意不包括自己
     * 
     */
    protected ConcurrentHashMap<Integer, List<Integer>> mergeServerListMapping = new ConcurrentHashMap<Integer, List<Integer>>();

    protected RamCache commonCache;

    public class ServerCountInfo {
        int serverId;
        int userCount;
        long updateTime = 0;

        public int getUserCount() {
            return userCount;
        }

        public long getUpdateTime() {
            return updateTime;
        }

    }

    /**
     * 记录每个服务器符合条件的用户数
     */
    protected ConcurrentHashMap<Integer, ServerCountInfo> serverCountMap = new ConcurrentHashMap<Integer, CrossMineService.ServerCountInfo>();

    protected long lastRefreshCacheTime;


    public CrossMineService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public JdbcDBTool getDbTool() {
        return dbTool;
    }

    public void setDbTool(JdbcDBTool dbTool) {
        this.dbTool = dbTool;
    }

    public JdbcDBTool getCrossMineReadDbTool() {
        return crossMineReadDbTool;
    }

    public void setCrossMineReadDbTool(JdbcDBTool crossMineReadDbTool) {
        this.crossMineReadDbTool = crossMineReadDbTool;
    }

    public void create(CrossMineNodeInfo nodeInfo) {
        this.storageManager.create(nodeInfo);
    }

    public CrossMineNodeInfo getMineNode(long nodeId) {
        return this.storageManager.get(CrossMineNodeInfo.class, nodeId);
    }

    public void update(CrossMineNodeInfo nodeInfo) {
        this.storageManager.update(nodeInfo);
    }

    public void onBootstrap() {
        refreshMapping();
        refreshServerMergeMapping();
        this.commonCache = new RamCache("common_cache");
        this.commonCache.setMaxCapacity(200000);
        CrossMineScheduleEventManager.instance.submitWithFixedDelay(new CrossMineScheduleEvent() {

            @Override
            public void exec() {
                try {
                    refreshMapping();
                    refreshServerMergeMapping();
                } catch (Exception e) {
                    CrossMineLoggerService.error("refreshMapping error!", e);
                }
            }
        }, 5 * Time.Minute, Time.Minute);

        this.lastRefreshCacheTime = Time.nowLong();
        CrossMineScheduleEventManager.instance.submitWithFixedDelay(new CrossMineScheduleEvent() {

            @Override
            public void exec() {
                try {
                    refreshUserAndAllianceInfo();
                } catch (Exception e) {
                    CrossMineLoggerService.error("refreshUserAndAllianceInfo error!", e);
                }
            }
        }, 2 * Time.Minute, 2 * Time.Minute);

    }

    @SuppressWarnings("unchecked")
    private void refreshUserAndAllianceInfo() {
        List<Integer> serverIds = this.findAllServerIdsWithMerge();
        if (serverIds.size() == 0) {
            CrossMineLoggerService.debug("refreshUserAndAllianceInfo, can not find any servers!");
            return;
        } else {
            CrossMineLoggerService.debug("refreshUserAndAllianceInfo, server with merge={}", JsonUtils.toString(serverIds));
        }
        long refreshCacheTime = Time.nowLong() - 500; //稍微比当前时刻早一点，可以补偿读写库的同步延迟
        List<Long> userIds = (List<Long>) this.crossMineReadDbTool.getJdbcTemplate().queryForList(
                "select user_id from " + CrossMineServerUserBase.EntryTableName + " where update_time>=? and server_id in (" + StringUtils.join(serverIds, ",")
                        + ")",
                new Object[] { this.lastRefreshCacheTime }, Long.class);

        for (long userId : userIds) {
            this.clearUserBaseCache(userId);
        }

        List<Long> allianceIds = (List<Long>) this.crossMineReadDbTool.getJdbcTemplate().queryForList(
                "select alliance_id from " + CrossMineServerAlliance.EntryTableName + " where update_time>=? and server_id in ("
                        + StringUtils.join(serverIds, ",") + ")",
                new Object[] { this.lastRefreshCacheTime }, Long.class);
        for (long allianceId : allianceIds) {
            this.clearAllianceCache(allianceId);
        }
        this.lastRefreshCacheTime = refreshCacheTime;
    }

    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void refreshMapping() {
        ConcurrentHashMap<Integer, Integer> serverGroup = new ConcurrentHashMap<Integer, Integer>();
        ConcurrentHashMap<Integer, List<Integer>> groupServer = new ConcurrentHashMap<Integer, List<Integer>>();
        List<Map> list = dbTool.getJdbcTemplate().queryForList(
                "SELECT a.group_id as 'groupid', game_server_id FROM cross_mine_group_config a, cross_mine_game_group_mapping b where a.group_id=b.group_id and a.mine_server_id=?",
                new Object[] { ConstantConfig.server_id });
        for (Map m : list) {
            int groupId = (Integer) m.get("groupid");
            int serverId = (Integer) m.get("game_server_id");
            serverGroup.put(serverId, groupId);
            List<Integer> servers = groupServer.get(groupId);
            if (servers == null) {
                servers = Lists.newArrayList();
                groupServer.put(groupId, servers);
            }
            servers.add(serverId);
        }
        CrossMineLoggerService.debug("refresh server mapping! min_server_id={}, mapping={}", ConstantConfig.server_id, JsonUtils.toString(groupServer));
        serverGroupMapping = serverGroup;
        groupServerMapping = groupServer;
    }

    @SuppressWarnings({ "rawtypes", "unchecked" })
    public void refreshServerMergeMapping() {
        ConcurrentHashMap<Integer, Integer> serverMerge = new ConcurrentHashMap<Integer, Integer>();
        ConcurrentHashMap<Integer, List<Integer>> mergeServerList = new ConcurrentHashMap<Integer, List<Integer>>();

        List<Map> list = this.storageManager.getSsoReadDbTool().getJdbcTemplate().queryForList("select id, merge_server_id from server_info");
        Map<Integer, Integer> serverMergeTemp = new HashMap<>();
        for (Map m : list) {
            int serverId = (Integer) m.get("id");
            int mergeServerId = (Integer) m.get("merge_server_id");
            if (mergeServerId > 0) {
                serverMergeTemp.put(serverId, mergeServerId);
            }
        }
        for (Entry<Integer, Integer> entry : serverMergeTemp.entrySet()) {
            Integer finalMergeTargetId = findFinalMergeTargetId(entry.getKey(), serverMergeTemp);
            if (finalMergeTargetId != null) {
                serverMerge.put(entry.getKey(), finalMergeTargetId);
            }
        }

        for (Entry<Integer, Integer> entry : serverMerge.entrySet()) {
            int serverId = entry.getKey();
            int mergeTargetServerId = entry.getValue();
            List<Integer> serverList = mergeServerList.get(mergeTargetServerId);
            if (serverList == null) {
                serverList = Lists.newArrayList();
                mergeServerList.put(mergeTargetServerId, serverList);
            }
            serverList.add(serverId);
        }

        this.serverMergeMapping = serverMerge;
        this.mergeServerListMapping = mergeServerList;
        CrossMineLoggerService.debug("find server merge mapping {}", JsonUtils.toString(serverMerge));
        CrossMineLoggerService.debug("find merge server list mapping {}", JsonUtils.toString(mergeServerList));
    }

    private Integer findFinalMergeTargetId(int serverId, Map<Integer, Integer> serverMergeTemp) {
        Set<Integer> sets = new HashSet<>(); //本质上说是一个森林找根的算法，这个sets防止数据结构里面有循环
        sets.add(serverId);
        int currentTargetId = serverId;
        do {
            if (serverMergeTemp.containsKey(currentTargetId)) {
                int newTargetId = serverMergeTemp.get(currentTargetId);
                if (sets.contains(newTargetId)) {
                    CrossMineLoggerService.error("merge server mapping find error! serverId=" + serverId + ", mapping=" + JsonUtils.toString(serverMergeTemp),
                            new RuntimeException());
                    return null;
                } else {
                    sets.add(newTargetId);
                    currentTargetId = newTargetId;
                }
            } else {
                return currentTargetId;
            }
        } while (true);
    }

    synchronized public void refreshMineCount() {
        Map<Integer, List<Integer>> groupServer = new HashMap<Integer, List<Integer>>(this.groupServerMapping);
        for (Entry<Integer, List<Integer>> entry : groupServer.entrySet()) {
            int groupId = entry.getKey();
            List<Integer> servers = entry.getValue();
            refreshMineCount(groupId, servers);
        }
    }

    public List<Integer> getGroupServers(int groupId) {
        if (groupServerMapping.containsKey(groupId)) {
            return Collections.unmodifiableList(groupServerMapping.get(groupId));
        } else {
            return null;
        }
    }

    public int computeServerUserCount(List<Integer> servers) {
        int userCount = 0;
        for (int serverId : servers) {
            ServerCountInfo info = this.serverCountMap.get(serverId);
            if (info != null) {
                userCount += info.userCount;
            }
        }
        return userCount;
    }

    synchronized public void refreshMineCount(final int groupId, List<Integer> servers) {
        if (servers.size() == 0) {
            return;
        }
        int userCount = computeServerUserCount(servers);
        CrossMineLoggerService.debug("refresh mine count ! groupid={}, servers={}, userCount={}", groupId, JsonUtils.toString(servers), userCount);
        List<MineOpenConf> confs = MineOpenConfManager.instance.getMineOpenConfs(userCount);
        if (confs == null) {
            return;
        }

        Map<Integer, Integer> maxIndexMap = getMaxIndexMap(groupId);

        final Set<Integer> changedRegionSet = new HashSet<>();
        for (MineOpenConf conf : confs) {
            Integer maxIndexObject = maxIndexMap.get(generateRegionLevelKey(conf.getRegionId(), conf.getLevel()));
            int maxIndex = maxIndexObject != null ? maxIndexObject.intValue() : 0;
            if (maxIndex < conf.getCount()) {
                for (int index = maxIndex + 1; index <= conf.getCount(); index++) {
                    createMineNode(groupId, conf.getRegionId(), conf.getLevel(), index);
                    CrossMineLoggerService.debug("create mine node group {} region {} level {} index {}", groupId, conf.getRegionId(), conf.getLevel(), index);
                }
                changedRegionSet.add(conf.getRegionId());
            }
        }
        if (changedRegionSet.size() > 0) {
            CrossMineScheduleEventManager.instance.submit(new CrossMineScheduleEvent() {
                @Override
                public void exec() {
                    try {
                        updateMapNodeIdInfo(groupId, changedRegionSet);
                    } catch (Exception e) {
                        CrossMineLoggerService.error("update map nodeid info error!", e);
                    }
                }
            });
        }
    }

    @SuppressWarnings({ "unchecked" })
    public void updateMapNodeIdInfo(int groupId, Set<Integer> changedRegionSet) {
        for (int regionId : changedRegionSet) {
            List<Long> ids = (List<Long>) this.dbTool.getJdbcTemplate().queryForList(
                    "select id from " + CrossMineNodeInfo.EntryTableName + " where group_id = ? and region_id = ?", new Object[] { groupId, regionId },
                    Long.class);
            TreeSet<Long> idSet = new TreeSet<>(ids);
            CrossMineNodeManager.getIntance().updateMineNodeInfo(groupId, regionId, idSet);
        }
    }

    private void createMineNode(int groupId, int regionId, int level, int index) {
        CrossMineNodeInfo nodeInfo = new CrossMineNodeInfo();
        nodeInfo.setGroupId(groupId);
        nodeInfo.setRegionId(regionId);
        nodeInfo.setLevel(level);
        nodeInfo.setNodeIndex(index);
        nodeInfo.createId();
        this.create(nodeInfo);

        CrossMineNodeManager.getIntance().createMineNode(nodeInfo.getId());
    }

    public int getGroupId(int gameServerId) {
        Integer groupId = this.serverGroupMapping.get(gameServerId);
        return groupId != null ? groupId.intValue() : 0;
    }

    @SuppressWarnings("rawtypes")
    private Map<Integer, Integer> getMaxIndexMap(int groupId) {
        List<Map> list = this.dbTool.getList(
                "select region_id, level, max(node_index) as maxIndex from cross_mine_node where group_id=? group by region_id, level",
                new Object[] { groupId });
        Map<Integer, Integer> resultMap = new HashMap<>();
        for (Map m : list) {
            int regionId = ((Number) m.get("region_id")).intValue();
            int level = ((Number) m.get("level")).intValue();
            int maxIndex = ((Number) m.get("maxIndex")).intValue();
            resultMap.put(generateRegionLevelKey(regionId, level), maxIndex);
        }
        return resultMap;
    }

    private static int generateRegionLevelKey(int regionId, int level) {
        return regionId * 1000 + level;
    }



    public void createUser(CrossLabaUserInfo user) {
        this.storageManager.create(user);
    }

    public void updateUser(CrossLabaUserInfo user) {
        this.storageManager.update(user);
    }

    public CrossLabaUserInfo findUser(long userId) {
        return this.storageManager.get(CrossLabaUserInfo.class, userId);
    }

    public void createAlli(CrossLabaAlliInfo alli) {
        this.storageManager.create(alli);
    }

    public void updateAlli(CrossLabaAlliInfo alli) {
        this.storageManager.update(alli);
    }

    public CrossLabaAlliInfo findAlli(long userId) {
        return this.storageManager.get(CrossLabaAlliInfo.class, userId);
    }

    public void createActInfo(CrossLabaActInfo act) {
        this.storageManager.create(act);
    }

    public void updateActInfo(CrossLabaActInfo act) {
        this.storageManager.update(act);
    }

    public CrossLabaActInfo findActInfo(long activityId, long groupId) {
        List<CrossLabaActInfo> list = this.storageManager.query(CrossLabaActInfo.class, activityId);
        for (CrossLabaActInfo l : list) {
            if (l.getGroupId() == groupId) {
                return l;
            }
        }
        return null;
    }

    public void createActUser(CrossLabaActUser act) {
        this.storageManager.create(act);
    }

    public void updateActUser(CrossLabaActUser act) {
        this.storageManager.update(act);
    }

    public CrossLabaActUser findActUser(long userId, long activityId, long groupId) {
        List<CrossLabaActUser> list = this.storageManager.query(CrossLabaActUser.class, userId);
        for (CrossLabaActUser l : list) {
            if (l.getActivityId() == activityId && l.getGroupId() == groupId) {
                return l;
            }
        }
        return null;
    }

    /**
     * 
     * @param groupId
     * @param userId
     * @param startId
     *            搜索的开始节点，如果startId未空，那么会以userId上一次节点为中心进行搜索
     * @param direction
     *            搜索的方向， 0表示由小到大，1表示由大到小
     * @param count
     * @param filter
     * @return
     */
    public RPCListMineNodes.Response listMineNodes(int groupId, long userId, int regionId, Long startIdObject, boolean includeStart, Integer directionObject,
            int count,
            List<Integer> filter) {
        RPCListMineNodes.Response response = new RPCListMineNodes.Response();
        long startId = startIdObject != null ? startIdObject.longValue() : 0L;
        //TODO: 还需要处理根据玩家历史记录来
        int direction = directionObject != null ? directionObject.intValue() : 0;
        
        List<Integer> sortedFilter = null;
        if (filter != null && filter.size() > 0) {
            sortedFilter = new ArrayList<Integer>(filter);
            Collections.sort(sortedFilter);
        }
        List<CrossMineNode> nodes;
        WorldCrossMineUserBattle userBattle = WorldCrossMineUserBattleManager.getInstance().getUserBattleRead(userId);
        long historyNodeId = userBattle.getHistoryNode(regionId);
        if (startId > 0 || historyNodeId == 0) {
            nodes = CrossMineNodeManager.getIntance().listMineNodes(groupId, regionId, startId, direction, includeStart, count, sortedFilter);
        } else {
            nodes = Lists.newArrayList();
            int upCount = count / 2;
            int downCount = count - upCount;
            //取upCount + 1是故意的，在矿点数量不足的时候确定是向上扩展还是向下扩展，downCount+1同样道理
            List<CrossMineNode> upNodes = CrossMineNodeManager.getIntance().listMineNodes(groupId, regionId, historyNodeId, 1, false, upCount + 1,
                    sortedFilter);
            List<CrossMineNode> downNodes = CrossMineNodeManager.getIntance().listMineNodes(groupId, regionId, historyNodeId, 0, true, downCount + 1,
                    sortedFilter);
            if (upNodes.size() >= upCount && downNodes.size() >= downCount) { //向上向下都能取到足够的数据
                nodes.addAll(upNodes.subList(upNodes.size() - upCount, upNodes.size()));
                nodes.addAll(downNodes.subList(0, downCount));
            } else {
                nodes.addAll(upNodes);
                nodes.addAll(downNodes);
                if (nodes.size() < upCount + downCount && nodes.size() > 0) {
                    int additionCount = upCount + downCount - nodes.size();
                    if (upNodes.size() > upCount) { //可以向上扩展
                        List<CrossMineNode> additionUpNodes = CrossMineNodeManager.getIntance().listMineNodes(groupId, regionId, nodes.get(0).getId(), 1, false,
                                additionCount, sortedFilter);
                        nodes.addAll(0, additionUpNodes);
                    } else if (downNodes.size() > downCount) { //可以向下扩展
                        List<CrossMineNode> additionUpNodes = CrossMineNodeManager.getIntance().listMineNodes(groupId, regionId,
                                nodes.get(nodes.size() - 1).getId(), 0, false, additionCount, sortedFilter);
                        nodes.addAll(additionUpNodes);
                    }
                }
            }
        }

        response.nodes = Lists.newArrayList();
        for (CrossMineNode node : nodes) {
            response.nodes.add(createViewNode(node, false));
        }

        if (userBattle.getNodeId() > 0) {
            CrossMineNode node = CrossMineNodeManager.getIntance().getMineNodeRead(userBattle.getNodeId());
            if (node != null && node.getRegionId() == regionId) {
                response.selfNode = createViewNode(node, false);
            }
        }
        return response;
    }

    public ViewUserSimple createUserSimple(long userId, boolean withAlliance) {
        ViewUserSimple view = new ViewUserSimple();
        view.id = userId;
        CrossMineServerUserBase userBase = this.getUserBaseWithCache(userId);
        view.name = userBase.getName();
        view.customIcon = userBase.getCusIcon();
        view.icon = userBase.getSysIcon();
        view.serverId = userBase.getServerId();

        if (withAlliance && userBase.getAllianceId() > 0) {
            CrossMineServerAlliance alliance = this.getAllianceWithCache(userBase.getAllianceId());
            if (alliance != null) {
                view.allianceId = alliance.getAllianceId();
                view.allianceFullName = alliance.getName();
                view.allianceShortName = alliance.getShortName();
            }
        }
        return view;
    }

    public ViewCrossMineNode createViewNode(CrossMineNode node, boolean detail) {
        if (node == null) {
            return null;
        }
        ViewCrossMineNode viewNode = new ViewCrossMineNode();
        viewNode.id = node.getId();
        viewNode.level = node.getLevel();
        viewNode.regionId = node.getRegionId();

        MineOutputConf conf = MineOutputConfManager.instance.getOutputConf(node.getRegionId(), node.getLevel());
        if (conf != null && detail) {
            viewNode.output = conf.getOutputCount();
        }
        if (node.getUserId() > 0) {
            long now = Time.nowLong();
            viewNode.miningTime = Math.max(0, (int) (now - node.getStartTime()) / 1000);
            viewNode.protectTime = Math.max(0, (int) (node.getProtectTime() - Time.nowLong()) / 1000);
            viewNode.user = createUserSimple(node.getUserId(), detail);
            
            if (conf != null) {
                viewNode.miningCount = node.getCurrentResourceCount(now);
            }

            if (detail) {
                viewNode.power = node.getPower();
                viewNode.troopPop = node.getPop();
            }
        } else {
            viewNode.user = null;
        }
        if (node.getId() == CrossMineNodeManager.getIntance().getRegionMaxId(node.getGroupId(), node.getRegionId())) {
            viewNode.maxNode = true;
        }
        return viewNode;
    }

    public void updateServerUserCount(int fromServerId, int count) {
        int groupId = this.getGroupId(fromServerId);
        if (groupId == 0) {
            CrossMineLoggerService.error("update server count info! can not find group! server={}", fromServerId);
            return;
        }

        boolean hasOldData = false;
        ServerCountInfo info = this.serverCountMap.computeIfAbsent(fromServerId, k -> new ServerCountInfo());
        if (info.updateTime > 0) {
            hasOldData = true;
        }
        info.serverId = fromServerId;
        info.userCount = count;
        info.updateTime = Time.nowLong();
        CrossMineLoggerService.debug("update server count info! serverid = {}, count={}", fromServerId, count);

        if (!hasOldData) {
            hasOldData = this.dbTool.getJdbcTemplate().queryForInt("select count(*) from cross_mine_server_user_count where server_id=?",
                    new Object[] { fromServerId }) > 0;
        }
        if (hasOldData) {
            this.dbTool.getJdbcTemplate().update("update cross_mine_server_user_count set count=?, update_time=? where server_id=?",
                    new Object[] { info.userCount, info.updateTime, info.serverId });
        } else {
            this.dbTool.getJdbcTemplate().update("INSERT INTO cross_mine_server_user_count (`server_id`, `count`, `update_time`) VALUES (?, ?, ?)",
                    new Object[] { info.serverId, info.userCount, info.updateTime });
            CrossMineLoggerService.debug("find new server! refresh mine count! server={}", fromServerId);
            this.refreshMineCount(groupId, this.getGroupServers(groupId));
        }
    }

    public Map<Integer, List<Integer>> testGetServerGroupMapping() {
        return Collections.unmodifiableMap(new TreeMap<>(groupServerMapping));
    }

    public ServerCountInfo getServerUserCountInfo(int serverId) {
        return this.serverCountMap.get(serverId);
    }

    @SuppressWarnings("unchecked")
    private <T extends EntryObject> T getWithCache(Class<? extends EntryObject> clazz, long entryObjectId) {
        if (entryObjectId == -1) {
            return null;
        }
        String key = com.camelgames.storage.Entry.getEntryCachePrefix(clazz) + entryObjectId;
        EntryObject entry = (EntryObject) commonCache.get(key);
        if (entry != null) {
            return (T) entry;
        }
        entry = this.storageManager.get(clazz, entryObjectId);
        if (entry != null) {
            this.commonCache.set(key, entry, 24 * Time.Hour);
        }
        return (T) entry;
    }

    public CrossMineServerUserBase getUserBaseWithCache(long userId) {
        return getWithCache(CrossMineServerUserBase.class, userId);
    }

    public int getUserServerId(long userId) {
        CrossMineServerUserBase userBase = getWithCache(CrossMineServerUserBase.class, userId);
        return userBase != null ? userBase.getServerId() : -1;
    }

    public void clearUserBaseCache(long userId) {
        String key = com.camelgames.storage.Entry.getEntryCachePrefix(CrossMineServerUserBase.class) + userId;
        this.commonCache.remove(key);
    }

    public CrossMineServerAlliance getAllianceWithCache(long allianceId) {
        return getWithCache(CrossMineServerAlliance.class, allianceId);
    }

    public void clearAllianceCache(long allianceId) {
        String key = com.camelgames.storage.Entry.getEntryCachePrefix(CrossMineServerAlliance.class) + allianceId;
        this.commonCache.remove(key);
    }

    public CrossMineServerUserBattle getOrCreateUserBattle(long userId) {
        CrossMineServerUserBattle userBattle = this.storageManager.get(CrossMineServerUserBattle.class, userId);
        if (userBattle == null) {
            userBattle = new CrossMineServerUserBattle();
            userBattle.setUserId(userId);
            userBattle.setRefreshTime(Time.nowLong());
            this.storageManager.create(userBattle);
        } else {
            long now = Time.nowLong();
            if (!Time.isSameDay(now, userBattle.getRefreshTime())) {
                userBattle.setRefreshTime(now);
                userBattle.clear();
                this.updateAndRefreshWorld(userBattle);
            }
        }
        return userBattle;
    }

    public void updateAndRefreshWorld(CrossMineServerUserBattle userBattle) {
        this.storageManager.update(userBattle);
        WorldCrossMineUserBattleManager.getInstance().refreshUserBattle(userBattle);
    }

    public void updateUserEffects(long userId, List<Integer> effects) {
        CrossMineServerUserEffect userEffect = this.storageManager.get(CrossMineServerUserEffect.class, userId);
        if (userEffect == null) {
            userEffect = new CrossMineServerUserEffect();
            userEffect.setUserId(userId);
            userEffect.setEffects(effects);
            this.storageManager.create(userEffect);
        } else {
            userEffect.setEffects(effects);
            this.storageManager.update(userEffect);
        }
    }

    public void updateUserAndAllianceInfo(ViewUserSimple user) {
        CrossMineServerUserBase userBase = this.storageManager.get(CrossMineServerUserBase.class, user.id);
        if (userBase == null) {
            userBase = new CrossMineServerUserBase();
            userBase.setUserId(user.id);
            userBase.setAllianceId(user.allianceId != null ? user.allianceId.longValue() : 0L);
            userBase.setCusIcon(user.customIcon);
            userBase.setSysIcon(user.icon);
            userBase.setName(user.name);
            userBase.setServerId(user.serverId);
            if (user.cityLevel != null) {
                userBase.setCityLevel(user.cityLevel);
            }
            storageManager.create(userBase);
        } else {
            userBase.setAllianceId(user.allianceId);
            userBase.setCusIcon(user.customIcon);
            userBase.setSysIcon(user.icon);
            userBase.setName(user.name);
            userBase.setServerId(user.serverId);
            if (user.cityLevel != null) {
                userBase.setCityLevel(user.cityLevel);
            }
            storageManager.update(userBase);
        }
        this.clearUserBaseCache(user.id);
        if (user.allianceId != null) {
            CrossMineServerAlliance alliance = this.storageManager.get(CrossMineServerAlliance.class, user.allianceId);
            if (alliance == null) {
                alliance = new CrossMineServerAlliance();
                alliance.setAllianceId(user.allianceId);
                alliance.setName(user.allianceFullName);
                alliance.setShortName(user.allianceShortName);
                alliance.setServerId(user.serverId);
                this.storageManager.create(alliance);
            } else {
                alliance.setName(user.allianceFullName);
                alliance.setShortName(user.allianceShortName);
                alliance.setServerId(user.serverId);
                this.storageManager.update(alliance);
            }
            this.clearAllianceCache(user.allianceId);
        }
    }

    private boolean containsFighter(Map<Integer, Integer> soldiers) {
        for(Integer gid : soldiers.keySet()) {
            if(GlobalType.isFighter(gid)) {
                return true;
            }
        }
        return false;
    }

    private double calcKillCount(Map<Long, Map<Integer, List<Double>>> scores, long userId) {
        double count = 0;
        for (Entry<Integer, List<Double>> entry : scores.getOrDefault(userId, new HashMap<>()).entrySet()) {
            List<Double> lst = entry.getValue();
            count += lst.get(2);
        }
        return count;
    }

    public RPCOccupyMineNode.Response occupyMineNode(int groupId, long attackUserId, long attackAllianceId, long nodeId, long targetUserId,
            List<Integer> soldiers, List<Integer> effect, List<Integer> titanBattleInfo, List<Integer> titanSkinInfo,List<Integer> armamentBattleInfo,
            List<Integer> fighterTech, List<Integer> fighterBattleInfo, int power, int pop, boolean uraniumCardTakeEffect, Integer fighterAdvanceLevel, Integer fighterSkinGid, Long fighterId) {
        RPCOccupyMineNode.Response response = new RPCOccupyMineNode.Response();

        CrossMineServerUserBattle attackUserBattle = this.getOrCreateUserBattle(attackUserId);
        Assertion.isTrue(attackUserBattle.getNodeId() != nodeId, "can not attack self mine!");
        boolean tryLock = attackUserBattle.getNodeId() > 0 ? CrossMineNodeManager.getIntance().tryLock(attackUserBattle.getNodeId(), nodeId)
                : CrossMineNodeManager.getIntance().tryLock(nodeId);
        if (!tryLock) {
            response.battleResult = CrossMineBattleResult.BattleFailed.id();
            response.battleFaildedType = CrossMineActionFailedType.TargetFighting.id();
            CrossMineLoggerService.error(RPCExceptions.error(RPCErrorType.ErrorCustomCommon, "node in battle"));
            return response;
        }

        CrossMineNode targetNode = CrossMineNodeManager.getIntance().getMineNodeWrite(nodeId);
        if (targetNode.getGroupId() != groupId) {
            response.battleResult = CrossMineBattleResult.BattleFailed.id();
            response.battleFaildedType = CrossMineActionFailedType.Unknown.id();
            CrossMineLoggerService.error(RPCExceptions.error(RPCErrorType.ErrorCustomCommon, "unknown error, user group <> node group!attack user=%d, user group=%d, node group=%d",
                            attackUserId, groupId, targetNode.getGroupId()));
        } else if (targetNode.getUserId() != targetUserId) {
            response.battleResult = CrossMineBattleResult.BattleFailed.id();
            response.battleFaildedType = CrossMineActionFailedType.TargetChange.id();
            CrossMineLoggerService.error(RPCExceptions.error(RPCErrorType.ErrorCustomCommon, "target change!attack target user=%d, node real user=%d",
                    targetUserId, targetNode.getUserId()));
        } else if (targetNode.getUserId() > 0) {
            CrossMineServerUserBase targetUserBase = this.getUserBaseWithCache(targetNode.getUserId());
            if (targetUserBase.getAllianceId() == attackAllianceId && attackAllianceId != 0) {
                response.battleResult = CrossMineBattleResult.BattleFailed.id();
                response.battleFaildedType = CrossMineActionFailedType.TargetSameAlliance.id();
                CrossMineLoggerService.error(RPCExceptions.error(RPCErrorType.ErrorCustomCommon, "target same alliance!attack=%d, attackAlliance=%d, target=%d, targetAlliance=%d",
                                attackUserId, attackAllianceId, targetUserBase.getUserId(), targetUserBase.getAllianceId()));
                
            } else if (Time.nowLong() < targetNode.getProtectTime()) {
                response.battleResult = CrossMineBattleResult.BattleFailed.id();
                response.battleFaildedType = CrossMineActionFailedType.TargetProtect.id();
                CrossMineLoggerService.error(RPCExceptions.error(RPCErrorType.ErrorCustomCommon, "target node in protect time!current=%d, protectTime=%d",
                                Time.nowLong(), targetNode.getProtectTime()));
            } else {
                CrossMineServerUserBattle targetUserBattle = this.getOrCreateUserBattle(targetNode.getUserId());
                boolean canRob = true;
                canRob = targetUserBattle.getTotalDefenceCount() < CrossMineGlobalConf.instance.getSnatchMaxCount()
                        && targetUserBattle.getUserAttackCount(attackUserId) < CrossMineGlobalConf.instance.getSnatchRepeatCount();
                CrossMineNodeInfo targetNodeInfo = this.getMineNode(targetNode.getId());
                CrossMineServerUserEffect targetUserEffect = storageManager.get(CrossMineServerUserEffect.class, targetNode.getUserId());
                Map<Integer, Integer> soldierMap = GameUtility.convertIntListToMap(soldiers);
                BattleData battleData = this.createBattle(attackUserId, soldierMap, effect, titanBattleInfo, titanSkinInfo,armamentBattleInfo, fighterTech, fighterBattleInfo,
                        targetNode.getUserId(), targetNodeInfo.getSoldierMap(), targetUserEffect.getEffects(), targetNodeInfo.getTitanBattleInfo(),
                        targetNodeInfo.getTitanSkinInfo(),targetNodeInfo.getArmamentBattleInfo(), targetNodeInfo.getFighterTech(), targetNodeInfo.getFighterBattleInfo(),
                        fighterAdvanceLevel, fighterSkinGid, fighterId, targetNodeInfo.getFighterAdvanceLevel(), targetNodeInfo.getFighterSkinGid(), targetNodeInfo.getFighterId());
                RPCBattleFight.Response battleFightResponse = null;
                boolean battleOptimizer = ServerMaintainceService.instance.enableBattleResultOptimizer();
                if (battleOptimizer && containsFighter(soldierMap)) {
                    double deadCount = Double.MAX_VALUE;
                    double killCount = 0;
                    RPCBattleFight.Response winResponse = null;
                    RPCBattleFight.Response loseResponse = null;
                    int winSeed = 0;
                    int loseSeed = 0;
                    for (int seed : BattleData.randomSeeds) {
                        BattleData copy = battleData.copy();
                        copy.setRandomSeed(seed);
                        RPCBattleFight.Response tempResponse = CrossMineBattleEngineWrapper.getInstance().fight(copy, 0);
                        if (tempResponse.finalBattleData.attackerWin) {
                            double dead = calcKillCount(tempResponse.finalBattleData.scores, targetUserId);
                            if (dead < deadCount) {
                                deadCount = dead;
                                winResponse = tempResponse;
                                winSeed = seed;
                            }
                        } else {
                            double kill = calcKillCount(tempResponse.finalBattleData.scores, attackUserId);
                            if (kill > killCount) {
                                killCount = kill;
                                loseResponse = tempResponse;
                                loseSeed = seed;
                            }
                        }
                    }
                    if (winResponse != null) {
                        battleFightResponse = winResponse;
                        battleData.setRandomSeed(winSeed);
                    } else {
                        battleFightResponse = loseResponse;
                        battleData.setRandomSeed(loseSeed);
                    }
                } else {
                    battleFightResponse = CrossMineBattleEngineWrapper.getInstance().fight(battleData, 0);
                }
                BattleData finalBattleData = battleFightResponse.finalBattleData;
                long attackPreNodeId = attackUserBattle.getNodeId();
                battleData.scores = BattleData.getScoreMapCopyForBattleEngine(finalBattleData.scores);
                if (finalBattleData.attackerWin) {
                    if (attackPreNodeId > 0) {
                        finishFarmCrossMineNode(attackUserId, attackPreNodeId, false);
                    }
                    int robResource = 0;
                    if (canRob) {
                        robResource = (int) (targetNode.getCurrentResourceCount(Time.nowLong()) * CrossMineGlobalConf.instance.getSnatchRatio());
                        targetNodeInfo.setRobbedResource(targetNodeInfo.getRobbedResource() + robResource);
                        this.update(targetNodeInfo);
                        CrossMineNodeManager.getIntance().fillData(targetNode, targetNodeInfo);
                        targetNode.update();
                        addTargetUserBattle(attackUserId, targetUserId);
                    }
                    finishFarmCrossMineNode(targetUserId, targetNode.getId(), true);
                    startFarmingNode(attackUserId, soldiers, power, pop, attackUserBattle, targetNode, targetNodeInfo, titanBattleInfo, titanSkinInfo, fighterTech, fighterBattleInfo, fighterAdvanceLevel, fighterSkinGid, fighterId, uraniumCardTakeEffect);
                    response.battleResult = CrossMineBattleResult.AttackWin.id();
                    response.robResource = robResource;
                    response.attackPreNodeId = attackPreNodeId;
                    response.battle = battleData;

                } else {
                    response.battleResult = CrossMineBattleResult.AttackLose.id();
                    response.robResource = 0;
                    response.attackPreNodeId = attackPreNodeId;
                    response.battle = battleData;
                }
                this.addBattleLog(CrossMineBattleLog.Battle_TYPE_OCCUPY, nodeId, response.robResource, finalBattleData.attackerWin, attackUserId, targetUserId);
                this.addNewsFeed(CrossMineNewsFeed.NEWS_TYPE_OCCUPY, groupId, nodeId, finalBattleData.attackerWin, attackUserId, targetUserId);
                CrossMineLoggerService.logBattleStat(0L, battleFightResponse.totalTime, finalBattleData);
            }
        } else {
            if (attackUserBattle.getNodeId() > 0) {
                finishFarmCrossMineNode(attackUserId, attackUserBattle.getNodeId(), false);
            }
            CrossMineNodeInfo targetNodeInfo = this.getMineNode(targetNode.getId());
            startFarmingNode(attackUserId, soldiers, power, pop, attackUserBattle, targetNode, targetNodeInfo, titanBattleInfo, titanSkinInfo, fighterTech, fighterBattleInfo, fighterAdvanceLevel, fighterSkinGid, fighterId, uraniumCardTakeEffect);
            response.battleResult = CrossMineBattleResult.AttackWin.id();
            this.addBattleLog(CrossMineBattleLog.Battle_TYPE_OCCUPY, nodeId, 0, true, attackUserId, 0);
        }
        response.node = this.createViewNode(targetNode, true);

        if (response.battle != null && targetUserId > 0) {
            RPCOccupyMineNode.Response targetUserResponse = response.copy();
            targetUserResponse.userId = targetUserId;
            targetUserResponse.defenderMessage = true;
            targetUserResponse.msgUUID = UUID.randomUUID().toString();
            ServerConnectionManager.instance.sendToUser(targetUserId, targetUserResponse);
        }
        return response;
    }

    public RPCRobMineNode.Response robMineNode(int groupId, long attackUserId, long attackAllianceId, long nodeId, long targetUserId, List<Integer> soldiers,
            List<Integer> effect, List<Integer> titanBattleInfo, List<Integer> titanSkinInfo, List<Integer> armamentBattleInfo, List<Integer> fighterTech,
            List<Integer> fighterBattleInfo, Integer fighterAdvanceLevel, Integer fighterSkinGid, Long fighterId, int power, int pop) {
        RPCRobMineNode.Response response = new RPCRobMineNode.Response();

        boolean tryLock = CrossMineNodeManager.getIntance().tryLock(nodeId);
        if (!tryLock) {
            response.battleResult = CrossMineBattleResult.BattleFailed.id();
            response.battleFaildedType = CrossMineActionFailedType.TargetFighting.id();
            CrossMineLoggerService.error(RPCExceptions.error(RPCErrorType.ErrorCustomCommon, "node in battle"));
            return response;
        }

        CrossMineNode targetNode = CrossMineNodeManager.getIntance().getMineNodeWrite(nodeId);

        if (targetNode.getGroupId() != groupId) {
            response.battleResult = CrossMineBattleResult.BattleFailed.id();
            response.battleFaildedType = CrossMineActionFailedType.Unknown.id();
            CrossMineLoggerService.error(RPCExceptions.error(RPCErrorType.ErrorCustomCommon,
                    "unknown error, user group <> node group!attack user=%d, user group=%d, node group=%d", attackUserId, groupId, targetNode.getGroupId()));
        } else if (targetNode.getUserId() != targetUserId || targetNode.getUserId() == 0) {
            response.battleResult = CrossMineBattleResult.BattleFailed.id();
            response.battleFaildedType = CrossMineActionFailedType.TargetChange.id();
            CrossMineLoggerService.error(RPCExceptions.error(RPCErrorType.ErrorCustomCommon, "target change!attack target user=%d, node real user=%d",
                    targetUserId, targetNode.getUserId()));
        } else if (Time.nowLong() < targetNode.getProtectTime()) {
            response.battleResult = CrossMineBattleResult.BattleFailed.id();
            response.battleFaildedType = CrossMineActionFailedType.TargetProtect.id();
            CrossMineLoggerService.error(RPCExceptions.error(RPCErrorType.ErrorCustomCommon, "target node in protect time!current=%d, protectTime=%d",
                    Time.nowLong(), targetNode.getProtectTime()));
        } else {
            CrossMineServerUserBase targetUserBase = this.getUserBaseWithCache(targetNode.getUserId());
            if (targetUserBase.getAllianceId() == attackAllianceId && attackAllianceId != 0) {
                response.battleResult = CrossMineBattleResult.BattleFailed.id();
                response.battleFaildedType = CrossMineActionFailedType.TargetSameAlliance.id();
                CrossMineLoggerService.error(
                        RPCExceptions.error(RPCErrorType.ErrorCustomCommon, "target same alliance!attack=%d, attackAlliance=%d, target=%d, targetAlliance=%d",
                                attackUserId, attackAllianceId, targetUserBase.getUserId(), targetUserBase.getAllianceId()));
            } else {
                CrossMineServerUserBattle targetUserBattle = this.getOrCreateUserBattle(targetNode.getUserId());
                if (targetUserBattle.getTotalDefenceCount() >= CrossMineGlobalConf.instance.getSnatchMaxCount()) {
                    response.battleResult = CrossMineBattleResult.BattleFailed.id();
                    response.battleFaildedType = CrossMineActionFailedType.TargetAttackCountLimit.id();
                    CrossMineLoggerService.error(RPCExceptions.error(RPCErrorType.ErrorCustomCommon,
                            "can not rob, totoal defence count! defence count=" + targetUserBattle.getTotalDefenceCount()));
                } else if (targetUserBattle.getUserAttackCount(attackUserId) >= CrossMineGlobalConf.instance.getSnatchRepeatCount()) {
                    response.battleResult = CrossMineBattleResult.BattleFailed.id();
                    response.battleFaildedType = CrossMineActionFailedType.TargetAttackUserLimit.id();
                    CrossMineLoggerService.error(RPCExceptions.error(RPCErrorType.ErrorCustomCommon,
                            "can not rob, user attack count = " + targetUserBattle.getUserAttackCount(attackUserId)));
                } else {
                    CrossMineNodeInfo targetNodeInfo = this.getMineNode(targetNode.getId());
                    CrossMineServerUserEffect targetUserEffect = storageManager.get(CrossMineServerUserEffect.class, targetNode.getUserId());
                    Map<Integer, Integer> soldierMap = GameUtility.convertIntListToMap(soldiers);
                    BattleData battleData = this.createBattle(attackUserId, soldierMap, effect, titanBattleInfo, titanSkinInfo,armamentBattleInfo, fighterTech, fighterBattleInfo,
                            targetNode.getUserId(), targetNodeInfo.getSoldierMap(), targetUserEffect.getEffects(), targetNodeInfo.getTitanBattleInfo(),
                            targetNodeInfo.getTitanSkinInfo(), targetNodeInfo.getArmamentBattleInfo(), targetNodeInfo.getFighterTech(), targetNodeInfo.getFighterBattleInfo(),
                            fighterAdvanceLevel, fighterSkinGid,  fighterId, targetNodeInfo.getFighterAdvanceLevel(), targetNodeInfo.getFighterSkinGid(), targetNodeInfo.getFighterId());
                    RPCBattleFight.Response battleFightResponse = null;
                    boolean battleOptimizer = ServerMaintainceService.instance.enableBattleResultOptimizer();
                    if (battleOptimizer && containsFighter(soldierMap)) {
                        double deadCount = Double.MAX_VALUE;
                        double killCount = 0;
                        RPCBattleFight.Response winResponse = null;
                        RPCBattleFight.Response loseResponse = null;
                        int winSeed = 0;
                        int loseSeed = 0;
                        for (int seed : BattleData.randomSeeds) {
                            BattleData copy = battleData.copy();
                            copy.setRandomSeed(seed);
                            RPCBattleFight.Response tempResponse = CrossMineBattleEngineWrapper.getInstance().fight(copy, 0);
                            if (tempResponse.finalBattleData.attackerWin) {
                                double dead = calcKillCount(tempResponse.finalBattleData.scores, targetUserId);
                                if (dead < deadCount) {
                                    deadCount = dead;
                                    winResponse = tempResponse;
                                    winSeed = seed;
                                }
                            } else {
                                double kill = calcKillCount(tempResponse.finalBattleData.scores, attackUserId);
                                if (kill > killCount) {
                                    killCount = kill;
                                    loseResponse = tempResponse;
                                    loseSeed = seed;
                                }
                            }
                        }
                        if (winResponse != null) {
                            battleFightResponse = winResponse;
                            battleData.setRandomSeed(winSeed);
                        } else {
                            battleFightResponse = loseResponse;
                            battleData.setRandomSeed(loseSeed);
                        }
                    } else {
                        battleFightResponse = CrossMineBattleEngineWrapper.getInstance().fight(battleData, 0);
                    }

                    BattleData finalBattleData = battleFightResponse.finalBattleData;
                    WorldCrossMineUserBattle attackUserBattle = WorldCrossMineUserBattleManager.getInstance().getUserBattleRead(attackUserId);
                    long attackPreNodeId = attackUserBattle.getNodeId();
                    battleData.scores = BattleData.getScoreMapCopyForBattleEngine(finalBattleData.scores);
                    if (finalBattleData.attackerWin) {
                        int robResource = 0;
                        robResource = (int) (targetNode.getCurrentResourceCount(Time.nowLong()) * CrossMineGlobalConf.instance.getSnatchRatio());
                        targetNodeInfo.setRobbedResource(targetNodeInfo.getRobbedResource() + robResource);
                        this.update(targetNodeInfo);
                        CrossMineNodeManager.getIntance().fillData(targetNode, targetNodeInfo);
                        targetNode.update();
                        addTargetUserBattle(attackUserId, targetUserId);
                        response.battleResult = CrossMineBattleResult.AttackWin.id();
                        response.robResource = robResource;
                        response.attackPreNodeId = attackPreNodeId;
                        response.battle = battleData;
                    } else {
                        response.battleResult = CrossMineBattleResult.AttackLose.id();
                        response.robResource = 0;
                        response.attackPreNodeId = attackPreNodeId;
                        response.battle = battleData;
                    }
                    this.addBattleLog(CrossMineBattleLog.BATTLE_TYPE_ROB, nodeId, response.robResource, finalBattleData.attackerWin, attackUserId,
                            targetUserId);
                    this.addNewsFeed(CrossMineNewsFeed.NEWS_TYPE_ROB, groupId, nodeId, finalBattleData.attackerWin, attackUserId, targetUserId);
                    CrossMineLoggerService.logBattleStat(0L, battleFightResponse.totalTime, finalBattleData);
                }
            }
        }
        response.node = this.createViewNode(targetNode, true);

        if (response.battleResult > 0) {
            RPCRobMineNode.Response targetUserResponse = response.copy();
            targetUserResponse.userId = targetUserId;
            targetUserResponse.defenderMessage = true;
            targetUserResponse.msgUUID = UUID.randomUUID().toString();
            ServerConnectionManager.instance.sendToUser(targetUserId, targetUserResponse);
        }
        return response;
    }

    private void startFarmingNode(long attackUserId, List<Integer> soldiers, int power, int pop, CrossMineServerUserBattle userBattle, CrossMineNode targetNode,
            CrossMineNodeInfo targetNodeInfo, List<Integer> titanBattleInfo, List<Integer> titanSkinInfo, List<Integer> fighterTech,
            List<Integer> fighterBattleInfo, Integer fighterAdvanceLevel, Integer fighterSkinGid, Long fighterId, boolean uraniumCardTakeEffect) {
        targetNodeInfo.setUserId(attackUserId);
        targetNodeInfo.setStartTime(Time.nowLong());
        long protectTime = CrossMineGlobalConf.instance.getMiningProtectTimeInMills();
        if (uraniumCardTakeEffect) {
            protectTime += CrossMineGlobalConf.instance.getMiningProtectExtraTimeInMills();
        }
        LoggerService.debug("CrossMineService startFarmingNode user {} uraniumCardTakeEffect {} protectTime {}", attackUserId, uraniumCardTakeEffect, protectTime);
        targetNodeInfo.setProtectTime(targetNodeInfo.getStartTime() + protectTime);
        targetNodeInfo.setFinishTime(targetNodeInfo.getStartTime() + CrossMineGlobalConf.instance.getMiningTimeInMills());
        targetNodeInfo.setRobbedResource(0);
        targetNodeInfo.setSoldierMap(GameUtility.convertIntListToMap(soldiers));
        targetNodeInfo.setPop(pop);
        targetNodeInfo.setPower(power);
        targetNodeInfo.setTitanBattleInfo(titanBattleInfo);
        targetNodeInfo.setTitanSkinInfo(titanSkinInfo);
        targetNodeInfo.setFighterTech(fighterTech);
        targetNodeInfo.setFighterBattleInfo(fighterBattleInfo);
        targetNodeInfo.setFighterAdvanceLevel(fighterAdvanceLevel);
        targetNodeInfo.setFighterSkinGid(fighterSkinGid);
        targetNodeInfo.setFighterId(fighterId);
        this.update(targetNodeInfo);
        CrossMineNodeManager.getIntance().fillData(targetNode, targetNodeInfo);
        targetNode.update();

        userBattle.setNodeId(targetNode.getId());
        userBattle.putHistoryNode(targetNode.getRegionId(), targetNode.getId());
        this.updateAndRefreshWorld(userBattle);
        CrossMineScheduleEventManager.instance
                .submit(new FinishFarmCrossMineNodeEvent(targetNodeInfo.getUserId(), targetNodeInfo.getId(), targetNodeInfo.getFinishTime()));
    }

    private BattleData createBattle(long attackUserId, Map<Integer, Integer> attackSoldiers, List<Integer> attackBattleEffect,
            List<Integer> attackTitanBattleInfo, List<Integer> attackTitanSkinInfo, List<Integer> attackArmamentBattleInfo,
            List<Integer> attackFighterTech, List<Integer> attackFighterBattleInfo, long defenceUserId, Map<Integer, Integer> defenceSoldiers,
            List<Integer> defenceBattleEffect, List<Integer> defenceTitanBattleInfo, List<Integer> defenceTitanSkinInfo,
            List<Integer> defenceArmamentBattleInfo, List<Integer> defenceFighterTech, List<Integer> defenceFighterBattleInfo, Integer atkFighterAdvanceLevel, Integer atkFighterSkinGid, Long atkFighterId,
                                    Integer defFighterAdvanceLevel, Integer defFighterSkinGid, Long defFighterId) {
        BattleData battleData = new BattleData();
        battleData.attacker = attackUserId;
        battleData.defender = defenceUserId;
        battleData.marchingTroops
                .add(createUserTroop(attackUserId, attackSoldiers, attackBattleEffect, attackTitanBattleInfo, attackTitanSkinInfo, attackArmamentBattleInfo, attackFighterTech, attackFighterBattleInfo, BattleFieldPosition.top, atkFighterAdvanceLevel, atkFighterSkinGid, atkFighterId));
        battleData.marchingTroops.add(
                createUserTroop(defenceUserId, defenceSoldiers, defenceBattleEffect, defenceTitanBattleInfo, defenceTitanSkinInfo,defenceArmamentBattleInfo, defenceFighterTech, defenceFighterBattleInfo, BattleFieldPosition.bottom, defFighterAdvanceLevel, defFighterSkinGid, defFighterId));

        for (BattleTroopData troopData : battleData.marchingTroops) {
            battleData.users.put(troopData.userId, troopData.userView);
        }
        battleData.setArmySourceId();
        battleData.id = attackUserId;
        battleData.battleType = EngineBattleType.crossMine.id();
        if (GlobalConf.instance.getPvpDamageRate() != 0) {
            battleData.pvpDamageRate = GlobalConf.instance.getPvpDamageRate();
        }
        return battleData;
    }

    private BattleTroopData createUserTroop(long userId, Map<Integer, Integer> soldiers, List<Integer> battleEffect,
            List<Integer> titanBattleInfo, List<Integer> titanSkinInfo,List<Integer> armamentBattleInfo, List<Integer> fighterTech,
            List<Integer> fighterBattleInfo, BattleFieldPosition fieldPosition, Integer fighterAdvanceLevel, Integer fighterSkinGid, Long fighterId) {
        TroopFormation formation = new TroopFormation(userId, soldiers);
        BattleTroopData troopData = new BattleTroopData();
        troopData.troopId = userId;
        troopData.userId = userId;
        troopData.armyId = -1;
        troopData.arriveTime = 0;
        troopData.arriveFrame = 0;
        troopData.userView = createUserSimple(userId, battleEffect, titanBattleInfo, titanSkinInfo,armamentBattleInfo, fighterTech, fighterBattleInfo, fighterAdvanceLevel, fighterSkinGid, fighterId);
        troopData.armySourceId = troopData.userView.armySourceId;
        formation.buildData(troopData, fieldPosition);
        return troopData;
    }

    private ViewUserSimple createUserSimple(long userId, List<Integer> battleTech, List<Integer> titanBattleInfo,
                                            List<Integer> titanSkinInfo,List<Integer> armamentBattleInfo, List<Integer> fighterTech,
                                            List<Integer> fighterBattleInfo, Integer fighterAdvanceLevel, Integer fighterSkinGid, Long fighterId) {
        ViewUserSimple userView = new ViewUserSimple();
        userView.id = userId;
        CrossMineServerUserBase userBase = this.getUserBaseWithCache(userId);
        userView.icon = userBase.getSysIcon();
        userView.customIcon = userBase.getCusIcon();
        userView.level = 0;
        userView.cityLevel = userBase.getCityLevel();
        userView.name = userBase.getName();

        if (userBase.getAllianceId() > 0) {
            CrossMineServerAlliance alliance = this.getAllianceWithCache(userBase.getAllianceId());
            if (alliance != null) {
                userView.allianceShortName = alliance.getShortName();
            }
        }
        userView.armySourceId = userBase.getAllianceId() > 0 ? userBase.getAllianceId() : -userId;
        userView.x = 0;
        userView.y = 0;
        Map<Integer, Integer> battleTechs = GameUtility.convertIntListToMap(battleTech != null ? battleTech : new ArrayList<>());
        Map<Integer, Integer> fighterTechMap = GameUtility.convertIntListToMap(fighterTech != null ? fighterTech : new ArrayList<>());
        userView.battleTechs = GameUtility.convertMapToIntList(GameUtility.add(battleTechs, fighterTechMap));
        userView.serverId = userBase.getServerId();
        userView.titanBattleInfo = titanBattleInfo != null ? titanBattleInfo : new ArrayList<>();
        userView.titanSkinInfo = titanSkinInfo != null ? titanSkinInfo : new ArrayList<>();
        userView.armamentSkillBattleInfo = armamentBattleInfo != null ? armamentBattleInfo : new ArrayList<>();
        userView.fighterBattleInfo = fighterBattleInfo != null ? fighterBattleInfo : new ArrayList<>();
        userView.fighterAdvanceLevel = fighterAdvanceLevel;
        userView.fighterSkinGid = fighterSkinGid;
        userView.fighterId = fighterId;
        return userView;
    }

    public RPCAdjustMineNode.Response adjustMineNode(long userId, long nodeId, List<Integer> soldiers, List<Integer> titanBattleInfo,
            List<Integer> titanSkinInfo,List<Integer> armamentBattleInfo, List<Integer> fighterTech, List<Integer> fighterBattleInfo,
                                                     int power, int pop, int fighterAdvanceLevel, int fighterSkinGid, Long fighterId) {
        CrossMineNode node = CrossMineNodeManager.getIntance().getMineNodeWrite(nodeId);
        RPCAdjustMineNode.Response response = new RPCAdjustMineNode.Response();
        if (node == null || node.getUserId() != userId) {
            response.adjustResult = 0;
            response.adjustFaildedType = CrossMineActionFailedType.TargetChange.id();
        } else {
            CrossMineNodeInfo nodeInfo = this.getMineNode(node.getId());
            nodeInfo.setSoldierMap(GameUtility.convertIntListToMap(soldiers));
            nodeInfo.setPop(pop);
            nodeInfo.setPower(power);
            nodeInfo.setTitanBattleInfo(titanBattleInfo);
            nodeInfo.setTitanSkinInfo(titanSkinInfo);
            nodeInfo.setArmamentBattleInfo(armamentBattleInfo);
            nodeInfo.setFighterTech(fighterTech);
            nodeInfo.setFighterBattleInfo(fighterBattleInfo);
            nodeInfo.setFighterAdvanceLevel(fighterAdvanceLevel);
            nodeInfo.setFighterSkinGid(fighterSkinGid);
            nodeInfo.setFighterId(fighterId);
            this.update(nodeInfo);

            CrossMineNodeManager.getIntance().fillData(node, nodeInfo);
            node.update();
            response.adjustResult = 1;
        }
        response.node = this.createViewNode(node, true);
        {
            CrossMineNodeInfo nodeInfo = CrossMineService.instance.getMineNode(node.getId());
            if (nodeInfo.getUserId() == userId) {
                response.node.soldiers = GameUtility.convertMapToIntList(nodeInfo.getSoldierMap());
                response.node.fighterId = nodeInfo.getFighterId();
            }
        }

        return response;
    }

    public RPCHarvestMineNode.Response harvestMineNode(Long userId, long nodeId) {
        CrossMineNode node = CrossMineNodeManager.getIntance().getMineNodeWrite(nodeId);
        RPCHarvestMineNode.Response response = new RPCHarvestMineNode.Response();
        if (node == null || node.getUserId() != userId) {
            response.harvestResult = 0;
            response.harvestFaildedType = CrossMineActionFailedType.TargetChange.id();
        } else {
            CrossMineNodeInfo nodeInfo = this.getMineNode(node.getId());
            Assertion.isTrue(nodeInfo.getUserId() == node.getUserId(),
                    "something wrong! CrossMineNode's userId not match CrossMineNodeInfo's userId! node=%d, crossMineNode userid=%d, crossMineNodeInfo userid=%d",
                    nodeId, userId, nodeInfo.getUserId());
            long now = Time.nowLong();
            response.farmTime = (int) ((now - node.getStartTime()) / 1000);
            response.harvestResource = node.getCurrentResourceCount(now);
            response.needNotifyClient = true;
            nodeInfo.clear();
            this.update(nodeInfo);
            
            CrossMineNodeManager.getIntance().fillData(node, nodeInfo);
            node.update();
            response.harvestResult = 1;
            
            changeUserBattleMineNode(userId, 0);
            this.addFarmLog(userId, nodeId, response.harvestResource);
        }
        response.node = this.createViewNode(node, true);
        response.needRefreshMineNode = true;
        return response;
    }

    private void changeUserBattleMineNode(long userId, long nodeId) {
        CrossMineServerUserBattle userBattle = this.getOrCreateUserBattle(userId);
        userBattle.setNodeId(0);
        this.updateAndRefreshWorld(userBattle);
    }

    private void addTargetUserBattle(long attackUserId, long targetUserId) {
        CrossMineServerUserBattle userBattle = this.getOrCreateUserBattle(targetUserId);
        userBattle.addDefenceRecord(attackUserId);
        this.updateAndRefreshWorld(userBattle);
    }

    public void finishFarmCrossMineNode(long userId, long nodeId, boolean needRefreshMineNode) {
        CrossMineNode node = CrossMineNodeManager.getIntance().getMineNodeWrite(nodeId);
        if (node == null || node.getUserId() != userId) {
            CrossMineLoggerService.debug("finish farm cross mine node and node changed! user={} targetNodeId={} targetCurrentUser={}", userId, nodeId,
                    node != null ? node.getUserId() : 0);
            return;
        }
        CrossMineNodeInfo nodeInfo = this.getMineNode(node.getId());
        Assertion.isTrue(nodeInfo.getUserId() == node.getUserId(),
                "something wrong! CrossMineNode's userId not match CrossMineNodeInfo's userId! node=%d, crossMineNode userid=%d, crossMineNodeInfo userid=%d",
                nodeId, userId, nodeInfo.getUserId());

        long now = Time.nowLong();
        int farmTime = (int) ((now - node.getStartTime()) / 1000);
        int harvestResource = node.getCurrentResourceCount(now);
        nodeInfo.clear();
        this.update(nodeInfo);
        CrossMineNodeManager.getIntance().fillData(node, nodeInfo);
        node.update();
        changeUserBattleMineNode(userId, 0);
        CrossMineLoggerService.debug("success finish farm cross mine node! user={}, nodeId={}, time={}, resource={}", userId, nodeId, farmTime, harvestResource);

        RPCHarvestMineNode.Response response = new RPCHarvestMineNode.Response();
        response.harvestResult = 1;
        response.farmTime = farmTime;
        response.harvestResource = harvestResource;
        response.needNotifyClient = false;
        response.node = this.createViewNode(node, true);
        response.needRefreshMineNode = needRefreshMineNode;
        response.msgUUID = UUID.randomUUID().toString();
        ServerConnectionManager.instance.sendToUser(userId, response);

        this.addFarmLog(userId, nodeId, harvestResource);
    }

    public List<Integer> findAllOnlineServerIdsWithMerge() {
        List<Integer> serverIds = new ArrayList<>(serverGroupMapping.keySet());
        List<Integer> resultServerIds = new ArrayList<>();
        for (int serverId : serverIds) {
            ServerConnection conn = ServerConnectionManager.instance.getServerConnection(serverId);
            if (conn != null && conn.isOnline()) {
                resultServerIds.add(serverId);
            }
        }
        return findServerIdsWithMerge(resultServerIds);
    }

    public List<Integer> findAllServerIdsWithMerge() {
        return findServerIdsWithMerge(new ArrayList<>(serverGroupMapping.keySet()));
    }

    public List<Integer> findAllServerIds() {
        return new ArrayList<>(serverGroupMapping.keySet());
    }

    public List<Integer> findServerIdsWithMerge(int serverId) {
        List<Integer> servers = new ArrayList<>();
        servers.add(serverId);
        return findServerIdsWithMerge(servers);
    }

    private List<Integer> findServerIdsWithMerge(List<Integer> originalServers) {
        List<Integer> result = new ArrayList<>();
        Map<Integer, List<Integer>> mergeServerList = mergeServerListMapping;
        for (Integer serverId : originalServers) {
            result.add(serverId);
            List<Integer> servers = mergeServerList.get(serverId);
            if (servers != null) {
                result.addAll(servers);
            }
        }
        return result;
    }

    public Integer getServerIdAfterMerge(int serverId) {
        Integer targetServerId = serverMergeMapping.get(serverId);
        return targetServerId != null ? targetServerId.intValue() : serverId;
    }


    public void addFarmLog(long userId, long nodeId, int farmCount) {
        CrossMineFarmLog log = new CrossMineFarmLog();
        log.setUserId(userId);
        log.setServerId(getUserServerId(userId));
        log.setNodeId(nodeId);
        log.setFarmCount(farmCount);
        log.setCreateTime(Time.nowLong());
        this.dbTool.save(log);
    }

    private void addNewsFeed(int newsType, int groupId, long nodeId, boolean attackWin, long attackUserId, long targetUserId) {
        CrossMineNewsFeed news = new CrossMineNewsFeed();
        news.setNewsType(newsType);
        news.setNodeId(nodeId);
        news.setAttackWin(attackWin);
        news.setGroupId(groupId);
        news.setCreateTime(Time.nowLong());

        CrossMineServerUserBase attackUserBase = this.getUserBaseWithCache(attackUserId);
        CrossMineServerUserBase targetUserBase = this.getUserBaseWithCache(targetUserId);
        CrossMineServerAlliance attackAlliance = attackUserBase.getAllianceId() > 0 ? this.getAllianceWithCache(attackUserBase.getAllianceId()) : null;
        CrossMineServerAlliance targetAlliance = targetUserBase.getAllianceId() > 0 ? this.getAllianceWithCache(targetUserBase.getAllianceId()) : null;
        news.fillUserInfo(attackUserBase, targetUserBase, attackAlliance, targetAlliance);
        this.dbTool.save(news);
    }

    public void addBattleLog(String battleType, long nodeId, int robCount, boolean attackWin, long attackUserId, long defenceUserId) {
        CrossMineBattleLog log = new CrossMineBattleLog();
        log.setBattleType(battleType);
        log.setNodeId(nodeId);
        log.setRobCount(robCount);
        log.setAttackWin(attackWin);
        log.setAttackUserId(attackUserId);
        log.setAttackServerId(getUserServerId(attackUserId));
        if (defenceUserId == 0) {
            log.setDefenceUserId(0);
            log.setDefenceServerId(-1);
        } else {
            log.setDefenceUserId(defenceUserId);
            log.setDefenceServerId(getUserServerId(defenceUserId));
        }
        log.setCreateTime(Time.nowLong());
        this.dbTool.save(log);
    }

    public List<Integer> getAllGroupIds() {
        return new ArrayList<>(this.groupServerMapping.keySet());
    }
}
