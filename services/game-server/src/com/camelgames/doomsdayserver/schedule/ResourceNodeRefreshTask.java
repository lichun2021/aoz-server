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
 * 这个类被设计用来刷新所有地图上的普通矿资源节点 这个类主要用做测试，正式版的需求暂时用不上
 * 
 * @author ocean
 *
 */
public class ResourceNodeRefreshTask extends ScheduleEvent {
    private long refreshStartTime;

    public ResourceNodeRefreshTask(long refreshStartTime, long delay) {
        super(delay);
        LoggerService.debug("create resource node refresh task delay:{}", delay);
        this.refreshStartTime = refreshStartTime;
    }

    @Override
    public void exec() {
        // 删除所有的空闲资源节点
        // 将所有空闲资源节点1000个一组,分成n个任务
        long startTime = Time.nowLong();
        JdbcDBTool tool = (JdbcDBTool) ApplicationBeanFactory.getBean("dbTool");

        List<Integer> normalResourceGids = GlobalType.getAllNormalResourceGids();
        String sql = "select * from " + new ResourceNodeInfo().getEntryTableName() + " where gid in (" + StringUtils.join(normalResourceGids, ",")
                + ")  and create_time <= ? limit 1000";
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
        // 然后执行增加操作,否则会有10分钟大地图是空的
        WorldMapRegionManager.instance.refreshRandomNode();

        if (nodes.size() == 0) {
            LoggerService.debug("resource node refresh complete useTime:{}", Time.nowLong() - refreshStartTime);
        } else {
            long delay = nodes.size() > nodesInBattle.size() ? Time.Second : 10 * Time.Second;
            ScheduleEventManager.instance.submit(new ResourceNodeRefreshTask(refreshStartTime, delay));
        }
        LoggerService.debug("ResourceNodeRefreshTask userTime:{},node:{}", Time.nowLong() - startTime, nodes.size());
    }

    @Override
    public void onFailed(Throwable e) {
        ScheduleEventManager.instance.submit(new ResourceNodeRefreshTask(refreshStartTime, Time.Second * 30));
    }
}
