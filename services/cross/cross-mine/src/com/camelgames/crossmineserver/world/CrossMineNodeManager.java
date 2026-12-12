package com.camelgames.crossmineserver.world;

import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.NavigableSet;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.locks.ReentrantLock;

import org.apache.commons.lang.StringUtils;

import com.camelgames.Assertion;
import com.camelgames.crossmineserver.bean.CrossMineNodeInfo;
import com.camelgames.crossmineserver.configs.MineOpenConfManager;
import com.camelgames.crossmineserver.configs.MineOpenConfManager.RegionInfo;
import com.camelgames.crossmineserver.configs.MineOutputConf;
import com.camelgames.crossmineserver.configs.MineOutputConfManager;
import com.camelgames.crossmineserver.schedule.CrossMineScheduleEventManager;
import com.camelgames.crossmineserver.schedule.FinishFarmCrossMineNodeEvent;
import com.camelgames.crossmineserver.service.CrossMineLoggerService;
import com.camelgames.crossmineserver.service.CrossMineService;
import com.camelgames.doomsdayserver.messagepack.messages.view.crossmine.ViewMineRegion;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

public class CrossMineNodeManager extends WorldCrossMineEntityProcessor<CrossMineNode> {
    ConcurrentHashMap<Long, ReentrantLock> lockMap = new ConcurrentHashMap<Long, ReentrantLock>();
    ConcurrentHashMap<Long, CrossMineNode> mapNodes = new ConcurrentHashMap<Long, CrossMineNode>();

    /*
     * 矿点在内存中所有id的组织结构
     * key: groupId
     * 
     * Map 
     *     key: regionId
     *     value: TreeSet<Long> 属于这个region的所有节点排序，按照自然序从小到大
     */
    ConcurrentHashMap<Integer, Map<Integer, NavigableSet<Long>>> nodeIdInfo = new ConcurrentHashMap<Integer, Map<Integer, NavigableSet<Long>>>();

    private CrossMineNode getMineNode(long id, boolean readOnly) {
        CrossMineNode mineNode = WorldCrossMineEntityManager.instance.getEntity(CrossMineNode.class, id);
        if (mineNode == null) {
            return null;
        }
        return mineNode.begin(readOnly);
    }

    public CrossMineNode getMineNodeRead(long id) {
        return getMineNode(id, true);
    }

    public CrossMineNode getMineNodeWrite(long id) {
        return getMineNode(id, false);
    }

    /**
     * 快速锁定节点的代码实现，对ids列表有排序处理，保证锁定的有序性，避免死锁问题
     * 
     * @param ids
     * @return
     */
    public boolean tryLock(long... ids) {
        List<CrossMineNode> nodes = Lists.newArrayList();
        for (long id : ids) {
            CrossMineNode node = WorldCrossMineEntityManager.instance.getEntity(CrossMineNode.class, id);
            if (node == null) {
                return false;
            }
            nodes.add(node);
        }
        Collections.sort(nodes, new Comparator<CrossMineNode>() {
            @Override
            public int compare(CrossMineNode arg0, CrossMineNode arg1) {
                if (arg0.getId() < arg1.getId()) {
                    return -1;
                } else if (arg0.getId() > arg1.getId()) {
                    return 1;
                }
                return 0;
            }
        });

        for (int i = 0; i < nodes.size(); ++i) {
            boolean lock = nodes.get(i).tryLock();
            if (!lock) {
                for (int j = 0; j < i; ++j) {
                    nodes.get(j).unlock();
                }
                return false;
            }
        }
        return true;
    }

    public CrossMineNode createMineNode(long id) {
        CrossMineNodeInfo nodeInfo = CrossMineService.instance.getMineNode(id);
        CrossMineNode mineNode = new CrossMineNode(id);
        fillData(mineNode, nodeInfo);
        mineNode.create();
        return mineNode;
    }

    public void fillData(CrossMineNode mineNode, CrossMineNodeInfo nodeInfo) {
        mineNode.setGroupId(nodeInfo.getGroupId());
        mineNode.setRegionId(nodeInfo.getRegionId());
        mineNode.setLevel(nodeInfo.getLevel());
        mineNode.setUserId(nodeInfo.getUserId());
        if (nodeInfo.getUserId() > 0) {
            mineNode.setStartTime(nodeInfo.getStartTime());
            mineNode.setProtectTime(nodeInfo.getProtectTime());
            mineNode.setFinishTime(nodeInfo.getFinishTime());
            mineNode.setRobbedResource(nodeInfo.getRobbedResource());
            mineNode.setPop(nodeInfo.getPop());
            mineNode.setPower(nodeInfo.getPower());
        }
    }

    @Override
    protected CrossMineNode get(long id) {
        return mapNodes.get(id);
    }

    @Override
    protected void add(CrossMineNode t) {
        mapNodes.put(t.getId(), t);
    }

    @Override
    protected void update(CrossMineNode t) {
        t.getSource().copyFrom(t);
    }

    @Override
    protected void delete(CrossMineNode t) {
        mapNodes.remove(t.getId());
    }


    public static CrossMineNodeManager getIntance() {
        return WorldCrossMineEntityManager.instance.getProcessor(CrossMineNode.class);
    }

    public ReentrantLock getMapLock(long id) {
        ReentrantLock lock = this.lockMap.get(id);
        if (lock == null) {
            lock = new ReentrantLock(true);
            this.lockMap.put(id, lock);
        }
        return lock;
    }

    public void load() {
        List<Integer> groups = CrossMineService.instance.getAllGroupIds();
        Assertion.isTrue(groups.size() > 0, "can not find any group !");
        String sql = MessageFormat.format("select * from {0} where group_id in ({1}) ", CrossMineNodeInfo.EntryTableName, StringUtils.join(groups, ","));
        List<CrossMineNodeInfo> nodes = CrossMineService.instance.getDbTool().getList(sql, new Object[] {}, CrossMineNodeInfo.class);
        ConcurrentHashMap<Integer, Map<Integer, NavigableSet<Long>>> nodeIdMap = new ConcurrentHashMap<Integer, Map<Integer, NavigableSet<Long>>>();
        for (CrossMineNodeInfo n : nodes) {
            CrossMineNode node = new CrossMineNode(n.getId());
            this.fillData(node, n);
            node.create();
            nodeIdMap.computeIfAbsent(n.getGroupId(), key -> new ConcurrentSkipListMap<>()).computeIfAbsent(n.getRegionId(), key -> new TreeSet<Long>())
                    .add(n.getId());
            if (n.getUserId() > 0) {
                CrossMineScheduleEventManager.instance.submit(new FinishFarmCrossMineNodeEvent(n.getUserId(), n.getId(), n.getFinishTime()));
            }
        }
        for (Map<Integer, NavigableSet<Long>> groupMap : nodeIdMap.values()) {
            Set<Integer> allRegionSet = new TreeSet<>(MineOpenConfManager.instance.getRegionSet());
            allRegionSet.removeAll(groupMap.keySet());
            for (int regionId : allRegionSet) { //对于因为玩家人数不到而没有开放的区域，增加一个空的对象，这样在获取区域列表的时候能够返回0
                groupMap.put(regionId, new TreeSet<Long>());
            }
        }
        this.nodeIdInfo = nodeIdMap;
    }

    public synchronized void updateMineNodeInfo(int groupId, int regionId, NavigableSet<Long> idSet) {
        this.nodeIdInfo.computeIfAbsent(groupId, key -> new ConcurrentSkipListMap<>()).put(regionId, idSet);
    }

    public long getRegionMaxId(int groupId, int regionId) {
        Map<Integer, NavigableSet<Long>> m = this.nodeIdInfo.get(groupId);
        if (m != null) {
            NavigableSet<Long> set = m.get(regionId);
            if (set != null) {
                return set.last();
            }
        }
        return 0;
    }

    /**
     * 纯内存计算，为了速度也没有走任何copy之类的流程，直接使用内部数据结构
     * 
     * @param groupId
     * @return
     */
    public List<ViewMineRegion> queryMineRegion(int groupId, long userId) {
        List<ViewMineRegion> regions = Lists.newArrayList();
        Map<Integer, NavigableSet<Long>> m = this.nodeIdInfo.get(groupId);
        if (m != null) {
            WorldCrossMineUserBattle userBattle = WorldCrossMineUserBattleManager.getInstance().getUserBattleRead(userId);
            CrossMineNode userMineNode = null;
            if (userBattle.getNodeId() > 0) {
                userMineNode = this.getMineNodeRead(userBattle.getNodeId());
                if (userMineNode != null && userMineNode.getGroupId() != groupId) {
                    CrossMineLoggerService.error("query mine region error!user={}, mine node={}, mine group={}, query group={}", userId, userMineNode.getId(),
                            userMineNode.getGroupId(), groupId);

                    //自动收获不属于自己分区的矿点资源，出现这种问题一般是因为合服或者其他bug引起的
                    //现在的实现，会导致在多服务器环境下(每一个抢矿服务器负责不同分区)提前收获可能失效
                    CrossMineScheduleEventManager.instance.submit(new FinishFarmCrossMineNodeEvent(userId, userMineNode.getId(), System.currentTimeMillis()));
                    userMineNode = null;
                }
            }
            for (Entry<Integer, NavigableSet<Long>> entry : m.entrySet()) {
                ViewMineRegion view = new ViewMineRegion();
                int maxOpenMineLevel = 0;
                view.regionId = entry.getKey();
                view.totalCount = entry.getValue().size();
                int miningCount = 0;
                for (long nodeId : entry.getValue()) {
                    CrossMineNode node = this.mapNodes.get(nodeId);
                    if (node != null) {
                        if (node.getUserId() > 0) {
                            miningCount++;
                        }
                        if (maxOpenMineLevel < node.getLevel()) {
                            maxOpenMineLevel = node.getLevel();
                        }
                    }
                }

                if (entry.getValue().size() > 0) {
                    long lastId = entry.getValue().last();
                    CrossMineNode maxIdNode = this.mapNodes.get(lastId);
                    if (maxIdNode != null && maxIdNode.getUserId() > 0) {
                        view.maxNodeUser = CrossMineService.instance.createUserSimple(maxIdNode.getUserId(), true);
                    }
                }

                view.miningCount = miningCount;
                view.openMineLevel = maxOpenMineLevel;
                int regionId = entry.getKey();
                RegionInfo regionInfo = MineOpenConfManager.instance.getRegionInfo(regionId);
                view.maxMineLevel = regionInfo.getMaxOpenLevel();
                view.minMineLevel = regionInfo.getMinOpenLevel();
                view.mineOutput = Lists.newArrayList();
                for (int level = regionInfo.getMinOpenLevel(); level <= regionInfo.getMaxOpenLevel(); level++) {
                    MineOutputConf conf = MineOutputConfManager.instance.getOutputConf(regionId, level);
                    view.mineOutput.add(conf.getOutputCount());
                }
                if (userMineNode != null && regionId == userMineNode.getRegionId()) {
                    view.selfResourceCount = userMineNode.getCurrentResourceCount(Time.nowLong());
                    view.selfNodeLevel = userMineNode.getLevel();
                }
                regions.add(view);
            }
        }
        return regions;
    }

    /**
     * 
     * @param groupId
     * @param regionId
     * @param startId
     * @param direction
     * @param includeStart
     * @param count
     * @param sortedFilter
     *            ：经过排序的等级filter列表
     * @return
     */
    public List<CrossMineNode> listMineNodes(int groupId, int regionId, long startId, int direction, boolean includeStart, int count,
            List<Integer> sortedFilter) {
        Map<Integer, NavigableSet<Long>> map = nodeIdInfo.get(groupId);
        List<CrossMineNode> returnNodes = Lists.newArrayList();
        if (map == null) {
            return returnNodes;
        }
        NavigableSet<Long> idSet = map.get(regionId);
        if (idSet == null) {
            return returnNodes;
        }
        if (count <= 0) {
            return new ArrayList<CrossMineNode>();
        }

        Iterator<Long> iterator = null;
        if (direction == 0) { //从小到大，按照自然顺序
            NavigableSet<Long> tailIdSet = idSet.tailSet(startId, includeStart);
            iterator = tailIdSet.iterator();
        } else {
            NavigableSet<Long> headIdSet = idSet.headSet(startId, includeStart);
            iterator = headIdSet.descendingIterator();
        }
        while (iterator.hasNext() && returnNodes.size() < count) {
            long nodeId = iterator.next();
            CrossMineNode node = this.mapNodes.get(nodeId);
            if (node != null) {
                if (sortedFilter == null || sortedFilter.size() == 0) {
                    returnNodes.add(node);
                } else {
                    if (sortedFilter.contains(node.getLevel())) {
                        returnNodes.add(node);
                    } else {
                        if (direction == 0 && node.getLevel() > sortedFilter.get(sortedFilter.size() - 1)) {
                            break;//性能优化的考虑，如果节点等级已经超过了filter的等级，那么后面的节点不需要搜索了
                        } else if (direction != 0 && node.getLevel() < sortedFilter.get(0)) {
                            break;
                        }
                    }
                }
            }
        }
        Collections.sort(returnNodes, new Comparator<CrossMineNode>() {
            @Override
            public int compare(CrossMineNode arg0, CrossMineNode arg1) {
                if (arg0.getId() < arg1.getId()) {
                    return -1;
                } else {
                    return arg0.getId() > arg1.getId() ? 1 : 0;
                }
            }
        });
        return returnNodes;
    }

    public List<String> testQueryGroupInfo(int groupId) {
        List<String> result = Lists.newArrayList();
        Map<Integer, NavigableSet<Long>> groupNodeMap = this.nodeIdInfo.get(groupId);
        if (groupNodeMap == null) {
            result.add("在本服务器上找不到" + groupId + "的节点信息!");
        } else {
            for (Entry<Integer, NavigableSet<Long>> entry : groupNodeMap.entrySet()) {
                int regionId = entry.getKey();
                NavigableSet<Long> nodeIds = entry.getValue();
                Map<Integer, Integer> levelCountMap = new TreeMap<Integer, Integer>();
                for (long nodeId : nodeIds) {
                    CrossMineNode node = this.mapNodes.get(nodeId);
                    if (node == null) {
                        result.add(String.format("无法找到 节点 %d的信息", nodeId));
                    } else {
                        int oldCount = levelCountMap.containsKey(node.getLevel()) ? levelCountMap.get(node.getLevel()) : 0;
                        levelCountMap.put(node.getLevel(), oldCount + 1);
                    }
                }

                for (Entry<Integer, Integer> levelCountEntry : levelCountMap.entrySet()) {
                    int level = levelCountEntry.getKey() + 1;
                    int count = levelCountEntry.getValue();
                    result.add(String.format("region %d 包含 level %d 的节点 %d 个", regionId, level, count));
                }
            }
        }
        return result;
    }
}
