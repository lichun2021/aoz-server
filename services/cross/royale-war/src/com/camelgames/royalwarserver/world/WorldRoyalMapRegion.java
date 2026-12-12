package com.camelgames.royalwarserver.world;

import com.camelgames.doomsdayserver.GameEnums.RoyalWarStatus;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.Rect;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalWar;
import com.camelgames.royalwarserver.bean.RoyalWarNodeAct;
import com.camelgames.royalwarserver.rpc.RequestContext;
import com.camelgames.royalwarserver.service.LoggerService;
import com.camelgames.royalwarserver.service.RoyalNpcService;
import com.camelgames.royalwarserver.service.RoyalService;
import com.camelgames.tools.RandomElementFactory;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.lang.StringUtils;

import java.util.List;
import java.util.Map;

public class WorldRoyalMapRegion {

    long warId;
    int battleField;
    List<Integer> refreshInterval = Lists.newArrayList();
    int refreshIdx = -1;
    long centerPos;
    int minRange;
    int maxRange;

    private int npcActCount;
    private String npcPool;
    private List<Long> npcActNodeIds = Lists.newArrayList();

    private Map<Integer, Integer> mapBuildingCountMap = Maps.newHashMap();
    private List<Long> checkDistanceMBIds = Lists.newArrayList();

    public WorldRoyalMapRegion(long warId, int battleField, List<Integer> refreshInterval) {
        this.warId = warId;
        this.battleField = battleField;
        for (int time : refreshInterval) {
            this.refreshInterval.add(time * 60);
        }
        centerPos = RoyalMapNode.toId(WorldRoyalMapManager.instance.getMapWidth() / 2, WorldRoyalMapManager.instance.getMapHeight() / 2);
        minRange = 1;
        maxRange = WorldRoyalMapManager.instance.getMapWidth() / 2;
    }

    public void clearRegion() {
        LoggerService.debug("WorldRoyalMapRegion clearRegion warId {} battleField {}", warId, battleField);
        this.refreshIdx = -1;
        int delete = 0;
        for (long nodeId : npcActNodeIds) {
            RoyalMapNode node = RoyalMapNodeManager.getInstance(this.warId, this.battleField).getMapNodeWrite(nodeId);
            if (node.isRoyalMonster()) {
                RoyalNpcService.instance.deleteNpcAct((RoyalActNode) node);
                delete++;
            }
        }
        LoggerService.debug("WorldRoyalMapRegion clearRegion warId {} battleField {} delete node act {}", warId, battleField, delete);
        this.npcActNodeIds.clear();
    }

    public void addPool(int npcCnt, String npcPool) {
        this.npcActCount = npcCnt;
        this.npcPool = npcPool;
    }

    private long getEmptyNodeId(int gid, int level) {
        long nodeId = 0;
        for (int j = 0; j < 1000; j++) {
            nodeId = getRandomNodeId();
            Rect rect = WorldRoyalMapManager.instance.getRectInt(gid, level, nodeId);
            if (WorldRoyalMapManager.instance.isClearRect(rect, this.warId, this.battleField)) {
                break;
            } else {
                nodeId = 0;
            }
        }
        return nodeId;
    }

    private long getEmptyNodeId(int gid, int level, List<Long> nodeIds, int distance) {
        long nodeId = 0;
        for (int j = 0; j < 1000; j++) {
            nodeId = getRandomNodeId();
            Rect rect = WorldRoyalMapManager.instance.getRectInt(gid, level, nodeId);
            if (WorldRoyalMapManager.instance.isClearRect(rect, this.warId, this.battleField)) {
                for (long nid : nodeIds) {
                    if (!WorldRoyalMapManager.instance.checkDistance(nodeId, nid, distance)) {
                        nodeId = 0;
                        break;
                    }
                }
                if (nodeId > 0) {
                    break;
                }
            } else {
                nodeId = 0;
            }
        }
        return nodeId;
    }

    private RandomElementFactory<Reward> createFac() {
        RandomElementFactory<Reward> fac = new RandomElementFactory<Reward>();
        if (StringUtils.isEmpty(npcPool)) {
            return fac;
        }
        List<Integer> pool = GameUtility.convertStringToList(npcPool.trim().replace(";", ","), Integer.class);
        for (int idx = 0; idx < pool.size(); idx += 3) {
            int gid = pool.get(idx);
            int level = ConfUtil.getDataLevel(pool.get(idx + 1));
            int prob = pool.get(idx + 2);
            fac.add(new Reward(gid, level, 1), prob);
        }
        return fac;
    }

//    public void refreshMapBuilding() {
//        Map<Integer, RoyalWarMapBuildingConf> mapBuildingConfs = ConfigManager.getInstance().getRoyalWarMapBuildingConfs();
//        for (int gid : mapBuildingConfs.keySet()) {
//            RoyalWarMapBuildingConf conf = mapBuildingConfs.get(gid);
//            int count = 0;
//            if (battleField <= 4) {
//                count = conf.getCount().get(0);
//            } else if (battleField <= 6) {
//                count = conf.getCount().get(1);
//            } else if (battleField == 7) {
//                count = conf.getCount().get(2);
//            }
//            int distance = conf.getDistance();
//            int addCount = count - mapBuildingCountMap.getOrDefault(gid, 0);
//            for (int i = 0; i < addCount; i++) {
//                long nodeId = 0;
//                if (distance == 0) {
//                    nodeId = getEmptyNodeId(gid, 0);
//                } else {
//                    nodeId = getEmptyNodeId(gid, 0, checkDistanceMBIds, distance);
//                }
//                if (nodeId == 0)
//                    continue;
//                RoyalMapNode node = RoyalMapNodeManager.getInstance(this.warId, this.battleField).createMapBuildingNode(nodeId,
//                        warId, battleField, gid);
//                node.unSync();
//                node.commit();
//                mapBuildingCountMap.put(gid, mapBuildingCountMap.getOrDefault(gid, 0) + 1);
//                if (conf.getDistance() > 0) {
//                    checkDistanceMBIds.add(nodeId);
//                }
//            }
//        }
//    }

    public void refreshRandomNode(RoyalWarStatus status) {
    	LoggerService.debug("WorldRoyalMapRegion refreshRandomNode refreshIdx:{},size:{}",refreshIdx,this.refreshInterval.size());
        if (refreshIdx == this.refreshInterval.size() -1) {
            return;
        }
        RoyalWar war = RoyalService.instance.findRoyalWar(warId);
        int startTime = war.getCurRWStartTime(war.getStatus());
        int time = this.refreshInterval.get(refreshIdx + 1);
        if (Time.nowInt() < startTime + time) {
        	LoggerService.debug("WorldRoyalMapRegion return startTime:{},time:{}",startTime,time);
            return;
        }
        refreshIdx++;
        RandomElementFactory<Reward> fac = createFac();
        if (fac.isEmpty())
            return;

        int newAddCount = 0;
        int addedCount = npcActCount - this.npcActNodeIds.size();
        LoggerService.debug("WorldRoyalMapRegion npcActCount :{}, size:{}",npcActCount,this.npcActNodeIds.size());
        for (int i = 0; i < addedCount; i++) {
            Reward reward = fac.get();
            if (reward == null) {
                continue;
            }

            int gid = reward.getId();
            int level = reward.getLevel();
            long nodeId = getEmptyNodeId(gid, level);
            if (nodeId == 0)
                continue;
            RoyalWarNodeAct nodeInfo = null;
            try {
                int expireTime = war.getCurRWEndtime(status);
                nodeInfo = RoyalNpcService.instance.createNpcAct(nodeId, warId, battleField, gid, level, 1, expireTime, status);
            } catch (Exception e) {
                LoggerService.error("create RoyaleWarRandomActNode failed, message {}, nodeId {}, gid {}, level {}", e.getMessage(), nodeId, gid, level);
                continue;
            }
            RoyalActNode node = RoyalMapNodeManager.getInstance(this.warId, this.battleField).createNpcActNode(nodeId, warId, battleField, gid, level, nodeInfo.getId(), nodeInfo.getHp(), nodeInfo.getExpireTime(), status);
            node.unSync();
            node.commit();
            RequestContext.removeCacheWorldEntity(node);
            newAddCount++;
        }
        if (newAddCount > 0) {
            LoggerService.debug("created random act node count {}", newAddCount);
        }
    }

    public long getRandomNodeId() {
        int x = RoyalMapNode.idToX(centerPos);
        int y = RoyalMapNode.idToY(centerPos);
        int left1 = Math.max(x - maxRange, 0);
        int left2 = Math.max(x - minRange, left1);
        int top1 = Math.max(y - maxRange, 0);
        int top2 = Math.max(y - minRange, top1);
        Rect rect1 = new Rect(left1, top1, left2, y);
        Rect rect2 = new Rect(left2, top1, x, top2);
        RandomElementFactory<Rect> randomElements = new RandomElementFactory<Rect>();
        randomElements.add(rect1, (int) rect1.getArea());
        randomElements.add(rect2, (int) rect2.getArea());
        Rect rect = randomElements.get();

        int retX = (int) (rect.left + (int) (Math.random() * (rect.right - rect.left)));
        int retY = (int) (rect.top + (int) (Math.random() * (rect.bottom - rect.top)));

        if (Math.random() > 0.5f) {
            retX = Math.min(Math.max(0, 2 * x - retX), WorldRoyalMapManager.instance.getMapWidth() - 1);
        }
        if (Math.random() > 0.5f) {
            retY = Math.min(Math.max(0, 2 * y - retY), WorldRoyalMapManager.instance.getMapHeight() - 1);
        }

        return RoyalMapNode.toId(retX, retY);
    }


    public boolean isNodeContained(long nodeId) {
        int x = RoyalMapNode.idToX(nodeId);
        int y = RoyalMapNode.idToY(nodeId);

        int centerX = RoyalMapNode.idToX(centerPos);
        int centerY = RoyalMapNode.idToY(centerPos);
        if (x > centerX) {
            x = 2 * centerX - x;
        }
        if (y > centerY) {
            y = 2 * centerY - y;
        }

        int left1 = Math.max(centerX - maxRange, 0);
        int left2 = Math.max(centerX - minRange, left1);
        int top1 = Math.max(centerY - maxRange, 0);
        int top2 = Math.max(centerY - minRange, top1);

        Rect rect1 = new Rect(left1, top1, left2, centerY);
        Rect rect2 = new Rect(left2, top1, centerX, top2);
        return (rect1.isIntersect(x, y) || rect2.isIntersect(x, y));
    }

    public void addNpcActNode(int stage, long nodeId) {
        this.npcActNodeIds.add(nodeId);
    }

    public void removeNpcActNode(int stage, long nodeId) {
        this.npcActNodeIds.remove(nodeId);
    }

    public int getMinRegion() {
        return minRange;
    }

    public int getMaxRegion() {
        return maxRange;
    }

}
