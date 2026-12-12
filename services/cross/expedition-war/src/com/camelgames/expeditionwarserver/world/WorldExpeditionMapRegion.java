package com.camelgames.expeditionwarserver.world;

import java.util.List;

import com.camelgames.expeditionwarserver.bean.ExpeditionWarNodeMine;
import com.camelgames.expeditionwarserver.rpc.RequestContext;
import com.camelgames.expeditionwarserver.service.ExpeditionMineNodeService;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.Rect;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.tools.RandomElementFactory;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

public class WorldExpeditionMapRegion {

    long warId;
    int zoneId;
    long centerPos;
    int minRange;
    int maxRange;
    int newCityWeight;
    int destroyMoveWeight;
    int randomMoveWeight;
    List<Long> baseNodeIds = Lists.newArrayList();
    private int mineCount;
    private String minePool;
    private List<Long> mineNodeIds = Lists.newArrayList();

    public WorldExpeditionMapRegion(Row row, long warId) {
        this.warId = warId;
        zoneId = row.getCellByName("zoneId").getInt();
        String[] posStr = row.getCellByName("centerPos").getString().split(",");
        centerPos = ExpeditionMapNode.toId(Integer.parseInt(posStr[0]), Integer.parseInt(posStr[1]));
        minRange = row.getCellByName("minRange").getInt();
        maxRange = row.getCellByName("maxRange").getInt();
        newCityWeight = row.getCellByName("newCityRate").getInt();
        destroyMoveWeight = row.getCellByName("destroyMoveRate").getInt();
        randomMoveWeight = row.getCellByName("randomMoveRate").getInt();
        mineNodeIds = Lists.newArrayList();
    }

    public int getZoneId() {
        return zoneId;
    }

    private long getEmptyNodeId(int gid, int level) {
        long nodeId = 0;
        for (int j = 0; j < 1000; j++) {
            nodeId = getRandomNodeId();
            Rect rect = WorldExpeditionMapManager.instance.getRectInt(gid, level, nodeId);
            if (WorldExpeditionMapManager.instance.isClearRect(rect, this.warId)) {
                break;
            } else {
                nodeId = 0;
            }
        }
        return nodeId;
    }

    public int refreshRandomNode() {
        return refreshMineNode();
    }

    private int refreshMineNode() {
        RandomElementFactory<Reward> fac = createFac(this.minePool);
        if (fac.isEmpty())
            return 0;
        int addedCount = 0;
        int addCount = this.mineCount - this.mineNodeIds.size();
        for (int i = 0; i < addCount; i++) {
            Reward reward = fac.get();

            int gid = reward.getId();
            int level = reward.getLevel();
            long nodeId = getEmptyNodeId(gid, level);
            if (nodeId == 0)
                continue;
            ExpeditionWarNodeMine nodeInfo = null;
            try {
                nodeInfo = ExpeditionMineNodeService.instance.createMine(nodeId, warId, gid, level);
            } catch (Exception e) {
                LoggerService.error("create random mine node failed, message {}, nodeId {}, gid {}, level {}", e.getMessage(), nodeId, gid, level);
                continue;
            }
            long recreateTime = GlobalConf.instance.getExpeditionWarPointRefreshTime() * Time.Second;
            ExpeditionMineNode node = ExpeditionMapNodeManager.getInstance(this.warId).createMineNode(nodeId, warId, gid, level, nodeInfo.getId(), nodeInfo.getCreateTime(),nodeInfo.getCreateTime() + recreateTime);
            node.unSync();
            node.commit();
            RequestContext.removeCacheWorldEntity(node);
            addedCount++;
        }
        if (addedCount > 0) {
            LoggerService.debug("created random mine node, zone {} count {}", new Object[] { zoneId, addedCount });
        }
        return addedCount;
    }

    private RandomElementFactory<Reward> createFac(String poolStr) {
        List<Integer> pool = GameUtility.convertStringToList(poolStr.trim().replace(";", ","), Integer.class);
        RandomElementFactory<Reward> fac = new RandomElementFactory<Reward>();
        for (int idx = 0; idx < pool.size(); idx += 3) {
            int gid = pool.get(idx);
            int level = ConfUtil.getDataLevel(pool.get(idx + 1));
            int prob = pool.get(idx + 2);
            fac.add(new Reward(gid, level, 1), prob);
        }
        return fac;
    }

    public long getRandomNodeId() {
        int x = ExpeditionMapNode.idToX(centerPos);
        int y = ExpeditionMapNode.idToY(centerPos);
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
            retX = Math.min(Math.max(0, 2 * x - retX), WorldExpeditionMapManager.instance.getMapWidth() - 1);
        }
        if (Math.random() > 0.5f) {
            retY = Math.min(Math.max(0, 2 * y - retY), WorldExpeditionMapManager.instance.getMapHeight() - 1);
        }

        return ExpeditionMapNode.toId(retX, retY);
    }

    public boolean isNodeContained(long nodeId) {
        int x = ExpeditionMapNode.idToX(nodeId);
        int y = ExpeditionMapNode.idToY(nodeId);

        int centerX = ExpeditionMapNode.idToX(centerPos);
        int centerY = ExpeditionMapNode.idToY(centerPos);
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

    public void setMineCount(int mineCount) {
        this.mineCount = mineCount;
    }

    public void setMinePool(String minePool) {
        this.minePool = minePool;
    }

    public void addBaseNode(long nodeId) {
        this.baseNodeIds.add(nodeId);
    }

    public void removeBaseNode(long nodeId) {
        this.baseNodeIds.remove(nodeId);
    }

    public void addMineNode(long nodeId) {
        this.mineNodeIds.add(nodeId);
    }

    public void removeMineNode(long nodeId) {
        this.mineNodeIds.remove(nodeId);
    }

    public List<Long> getBaseNodeIds() {
        return baseNodeIds;
    }

    public List<Long> getMineNodeIds() {
        return mineNodeIds;
    }

}
