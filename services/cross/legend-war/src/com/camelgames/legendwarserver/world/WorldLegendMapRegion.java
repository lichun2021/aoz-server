package com.camelgames.legendwarserver.world;

import java.util.List;
import java.util.Map;

import com.camelgames.legendwarserver.bean.LegendWarNodeNpc1;
import com.camelgames.legendwarserver.bean.LegendWarNodeNpc9;
import com.camelgames.legendwarserver.bean.LegendWarNodeAct;
import com.camelgames.legendwarserver.rpc.RequestContext;
import com.camelgames.legendwarserver.service.LegendNpcService;
import com.camelgames.legendwarserver.service.LegendService;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.Rect;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.MapBuildingConf;
import com.camelgames.doomsdayserver.configs.MapBuildingConfManager;
import com.camelgames.doomsdayserver.configs.MapFixNodeConf;
import com.camelgames.doomsdayserver.configs.MapFixNodeConf.MapFixNodeConfPos;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.doomsdayserver.legendwar.bean.LegendWar;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.tools.RandomElementFactory;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

public class WorldLegendMapRegion {

    long warId;
    int zoneId;
    long centerPos;
    int minRange;
    int maxRange;
    int newCityWeight;
    int destroyMoveWeight;
    int randomMoveWeight;
    List<Long> npc9NodeIds = Lists.newArrayList();
    private int npc1Count;
    private String npc1Pool;
    List<Long> npc1NodeIds = Lists.newArrayList();
    private int npcActCount;
    private String npcActPool;
    List<Long> npcActNodeIds = Lists.newArrayList();

    public WorldLegendMapRegion(Row row, long warId) {
        this.warId = warId;
        zoneId = row.getCellByName("zoneId").getInt();
        String[] posStr = row.getCellByName("centerPos").getString().split(",");
        centerPos = LegendMapNode.toId(Integer.parseInt(posStr[0]), Integer.parseInt(posStr[1]));
        minRange = row.getCellByName("minRange").getInt();
        maxRange = row.getCellByName("maxRange").getInt();
        newCityWeight = row.getCellByName("newCityRate").getInt();
        destroyMoveWeight = row.getCellByName("destroyMoveRate").getInt();
        randomMoveWeight = row.getCellByName("randomMoveRate").getInt();
        npc9NodeIds = Lists.newArrayList();
    }

    public int getZoneId() {
        return zoneId;
    }

    private long getEmptyNodeId(int gid, int level) {
        long nodeId = 0;
        for (int j = 0; j < 1000; j++) {
            nodeId = getRandomNodeId();
            Rect rect = WorldLegendMapManager.instance.getRectInt(gid, level, nodeId);
            if (WorldLegendMapManager.instance.isClearRect(rect, this.warId)) {
                break;
            } else {
                nodeId = 0;
            }
        }
        return nodeId;
    }

    public void refreshRandomNode() {
        // refreshNpc9();
        // refreshNpc1();
        refreshActNode();
    }

    private void refreshActNode() {
        RandomElementFactory<Reward> fac = createFac(this.npcActPool);
        if (fac.isEmpty())
            return;
        int addedCount = 0;
        int addCount = this.npcActCount - this.npcActNodeIds.size();
        for (int i = 0; i < addCount; i++) {
            Reward reward = fac.get();

            int gid = reward.getId();
            int level = reward.getLevel();
            long nodeId = getEmptyNodeId(gid, level);
            if (nodeId == 0)
                continue;
            LegendWarNodeAct nodeInfo = null;
            try {
                nodeInfo = LegendNpcService.instance.createNpcAct(nodeId, warId, gid, level, 1.0);
            } catch (Exception e) {
                LoggerService.error("create random act node failed, message {}, nodeId {}, gid {}, level {}", e.getMessage(), nodeId, gid, level);
                continue;
            }
            LegendActNode node = LegendMapNodeManager.getInstance(this.warId).createNpcActNode(nodeId, warId, gid, level, nodeInfo.getId(), nodeInfo.getHp());
            node.unSync();
            node.commit();
            RequestContext.removeCacheWorldEntity(node);
            addedCount++;
        }
        if (addedCount > 0) {
            LoggerService.debug("created random act node, zone {} count {}", new Object[] { zoneId, addedCount });
        }
    }

    private void refreshNpc1() {
        RandomElementFactory<Reward> fac = createFac(this.npc1Pool);
        if (fac.isEmpty())
            return;
        int addedCount = 0;
        int addCount = this.npc1Count - npc1NodeIds.size();
        for (int i = 0; i < addCount; i++) {
            Reward reward = fac.get();
            int gid = reward.getId();
            int level = reward.getLevel();
            long nodeId = getEmptyNodeId(gid, level);
            if (nodeId == 0)
                continue;
            LegendWarNodeNpc1 nodeInfo = null;
            try {
                nodeInfo = LegendNpcService.instance.createNpc1(nodeId, this.warId, gid, level);
            } catch (Exception e) {
                LoggerService.error("create random npc9 node failed, message {}, nodeId {}, gid {}, level {}", e.getMessage(), nodeId, gid, level);
                continue;
            }
            LegendNpc1Node node = LegendMapNodeManager.getInstance(this.warId).createNpc1Node(nodeId, warId, gid, level, nodeInfo.getId());
            node.unSync();
            node.commit();
            RequestContext.removeCacheWorldEntity(node);
            addedCount++;
        }
        if (addedCount > 0) {
            LoggerService.debug("created random npc1 node, zone {} count {}", new Object[] { zoneId, addedCount });
        }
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

    private void refreshNpc9() {
        long shield = 0;
        LegendWar legendWar = LegendService.instance.findLegendWar(warId);
        switch (legendWar.getStatus()) {
        case Wait1:
        case Fight1:
            shield = legendWar.getFight1();
            break;
        case Wait2:
        case Fight2:
            shield = legendWar.getFight2();
            break;
        case Wait3:
        case Fight3:
            shield = legendWar.getFight3();
            break;
        case Wait4:
        case Fight4:
            shield = legendWar.getFight4();
            break;
        }

        if (shield == 0)
            return;
        shield = (shield + GlobalConf.instance.getLegendWarTowerProtectTime()) * Time.Second;

        int addedCount = 0;
        Map<Integer, MapFixNodeConf> confs = ConfigManager.getInstance().getLegendWarMapFixNodeConfigs();
        for (MapFixNodeConf conf : confs.values()) {
            if (conf.getGid() != GlobalType.mapNpc9.id())
                continue;
            MapBuildingConf mapNodeConf = MapBuildingConfManager.getInstance().getMapBuildingConf(conf.getGid(), 0);
            for (MapFixNodeConfPos pos : conf.getPosConfs()) {
                long nodeId = LegendMapNode.toId(pos.getX() - mapNodeConf.getWidth() / 2, pos.getY() - mapNodeConf.getHeight() / 2);

                LegendMapNode node = LegendMapNodeManager.getInstance(this.warId).getMapNodeRead(nodeId);
                if (node.isNpc9())
                    continue;
                LegendWarNodeNpc9 nodeInfo = null;
                try {
                    nodeInfo = LegendNpcService.instance.createNpc9(nodeId, this.warId, conf.getGid(), 0, shield);
                } catch (Exception e) {
                    LoggerService.error("create random npc9 node failed, message {}, nodeId {}, gid {}, level {}", e.getMessage(), nodeId, conf.getGid(), 0);
                    continue;
                }
                LegendNpc9Node node2 = LegendMapNodeManager.getInstance(this.warId).createNpc9Node(nodeId, warId, conf.getGid(), 0, nodeInfo.getId(), shield);
                node2.unSync();
                node2.commit();
                RequestContext.removeCacheWorldEntity(node2);
                addedCount++;
            }
        }
        if (addedCount > 0) {
            LoggerService.debug("created random npc9 node, zone {} count {}", new Object[] { zoneId, addedCount });
        }
    }

    public long getRandomNodeId() {
        int x = LegendMapNode.idToX(centerPos);
        int y = LegendMapNode.idToY(centerPos);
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
            retX = Math.min(Math.max(0, 2 * x - retX), WorldLegendMapManager.instance.getMapWidth() - 1);
        }
        if (Math.random() > 0.5f) {
            retY = Math.min(Math.max(0, 2 * y - retY), WorldLegendMapManager.instance.getMapHeight() - 1);
        }

        return LegendMapNode.toId(retX, retY);
    }

    public boolean isNodeContained(long nodeId) {
        int x = LegendMapNode.idToX(nodeId);
        int y = LegendMapNode.idToY(nodeId);

        int centerX = LegendMapNode.idToX(centerPos);
        int centerY = LegendMapNode.idToY(centerPos);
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

    public void addNpc9Node(long nodeId) {
        this.npc9NodeIds.add(nodeId);
    }

    public void removeNpc9Node(long nodeId) {
        this.npc9NodeIds.remove(nodeId);
    }

    public List<Long> getNpc9Nodes() {
        return Lists.newArrayList(this.npc9NodeIds);
    }

    public void setNpc1Count(int npc1Count) {
        this.npc1Count = npc1Count;
    }

    public void setNpc1Pool(String npc1Pool) {
        this.npc1Pool = npc1Pool;
    }

    public void addNpc1Node(long nodeId) {
        this.npc1NodeIds.add(nodeId);
    }

    public void removeNpc1Node(long nodeId) {
        this.npc1NodeIds.remove(nodeId);
    }

    public List<Long> getNpc1Nodes() {
        return Lists.newArrayList(this.npc1NodeIds);
    }

    public void setNpcActCount(int npcActCount) {
        this.npcActCount = npcActCount;
    }

    public void setNpcActPool(String npcActPool) {
        this.npcActPool = npcActPool;
    }

    public void addNpcActNode(long nodeId) {
        this.npcActNodeIds.add(nodeId);
    }

    public void removeNpcActNode(long nodeId) {
        this.npcActNodeIds.remove(nodeId);
    }

}
