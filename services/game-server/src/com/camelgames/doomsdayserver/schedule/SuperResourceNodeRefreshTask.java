package com.camelgames.doomsdayserver.schedule;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang.StringUtils;

import com.camelgames.doomsdayserver.bean.ResourceNodeInfo;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.service.FarmService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.WorldMapRegionManager;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.ApplicationBeanFactory;
import com.camelgames.tools.Time;

/**
 * 这个类被设计用来刷新所有地图上的超级矿资源节点 这个类只能用做测试
 * 
 * @author ocean
 *
 */
public class SuperResourceNodeRefreshTask extends ScheduleEvent {
    private long refreshStartTime;

    public SuperResourceNodeRefreshTask(long refreshStartTime, long delay) {
        super(delay);
        LoggerService.debug("create super resource node refresh task delay:{}", delay);
        this.refreshStartTime = refreshStartTime;
    }

    @Override
    public void exec() {
        long startTime = Time.nowLong();
        JdbcDBTool tool = (JdbcDBTool) ApplicationBeanFactory.getBean("dbTool");

        List<Integer> normalResourceGids = GlobalType.getAllSuperResourceGids();
        String sql = "select * from " + new ResourceNodeInfo().getEntryTableName() + " where gid in (" + StringUtils.join(normalResourceGids, ",")
                + ")  and create_time <= ?";
        List<ResourceNodeInfo> nodes = tool.queryList(sql, ResourceNodeInfo.class, new Object[] { refreshStartTime });

        List<Long> nodeList = new ArrayList<Long>();
        for (ResourceNodeInfo nodeInfo : nodes) {
            nodeList.add(nodeInfo.getNodeId());
        }
        MapNodeManager.getInstance().lockNodes(nodeList.toArray(new Long[0]));
        List<Long> nodesInBattle = new ArrayList<Long>();
        for (ResourceNodeInfo nodeInfo : nodes) {
            MapNode node = MapNodeManager.getInstance().getMapNodeWrite(nodeInfo.getNodeId());
            // 战斗中的节点不做处理
            if (node.isInBattle()) {
                nodesInBattle.add(node.getId());
                LoggerService.debug("refresh node:{} is in battle:{}", node.getId(), node.getBattleId());
                continue;
            }
            node.delete();
            FarmService.instance.getStorageManager().delete(nodeInfo);
        }
        ScheduleEventManager.instance.submit(new ScheduleEvent() {
            @Override
            public void exec() {
                WorldMapRegionManager.instance.refreshRandomNode();
            }
        });


        LoggerService.debug("SuperResourceNodeRefreshTask userTime:{},node:{}", Time.nowLong() - startTime, nodes.size());
    }
}
