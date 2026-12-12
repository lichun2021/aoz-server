package com.camelgames.doomsdayserver.schedule;

import java.util.ArrayList;
import java.util.List;

import com.camelgames.doomsdayserver.bean.ActivityNpcNodeInfo;
import com.camelgames.doomsdayserver.service.FarmService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.WorldMapRegionManager;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.ApplicationBeanFactory;
import com.camelgames.tools.Time;

/**
 * 这个类被设计用来刷新所有地图上的活动怪物节点 这个类只能用做测试
 * 
 * @author ocean
 *
 */
public class ActMonsterNodeRefreshTask extends ScheduleEvent {
    private long refreshStartTime;

    public ActMonsterNodeRefreshTask(long refreshStartTime, long delay) {
        super(delay);
        LoggerService.debug("create act monster node refresh task delay:{}", delay);
        this.refreshStartTime = refreshStartTime;
    }

    @Override
    public void exec() {
        long startTime = Time.nowLong();
        JdbcDBTool tool = (JdbcDBTool) ApplicationBeanFactory.getBean("dbTool");

        List<ActivityNpcNodeInfo> nodes = tool.queryList("select * from " + new ActivityNpcNodeInfo().getEntryTableName(), ActivityNpcNodeInfo.class,
                new Object[] {});

        List<Long> nodeList = new ArrayList<Long>();
        for (ActivityNpcNodeInfo nodeInfo : nodes) {
            nodeList.add(nodeInfo.getNodeId());
        }
        MapNodeManager.getInstance().lockNodes(nodeList.toArray(new Long[0]));
        List<Long> nodesInBattle = new ArrayList<Long>();
        for (ActivityNpcNodeInfo nodeInfo : nodes) {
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

        LoggerService.debug("Act Monster NodeRefreshTask userTime:{},node:{}", Time.nowLong() - startTime, nodes.size());
    }
}
